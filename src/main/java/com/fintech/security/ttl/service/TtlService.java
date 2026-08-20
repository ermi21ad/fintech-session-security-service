package com.fintech.security.ttl.service;

import com.fintech.security.common.exception.ApiException;
import com.fintech.security.ttl.dto.TtlCreateRequest;
import com.fintech.security.ttl.dto.TtlInspectResponse;
import com.fintech.security.ttl.dto.TtlRenewRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class TtlService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String TTL_PREFIX = "app:ttl:";

    public void createWithTtl(TtlCreateRequest request) {
        try {
            String prefixedKey = TTL_PREFIX + request.getKey();
            redisTemplate.opsForValue().set(
                    prefixedKey,
                    request.getValue(),
                    request.getTtlSeconds(),
                    TimeUnit.SECONDS
            );
            log.info("Key [{}] created with TTL: {}s", prefixedKey, request.getTtlSeconds());
        } catch (RedisConnectionFailureException e) {
            log.error("Redis unreachable during TTL key write: {}", request.getKey(), e);
            throw new ApiException("Redis cluster connection failure", "REDIS_UNAVAILABLE");
        }
    }

    public TtlInspectResponse inspectTtl(String rawKey) {
        try {
            String prefixedKey = TTL_PREFIX + rawKey;

            // Check remaining TTL
            Long remainingTtl = redisTemplate.getExpire(prefixedKey, TimeUnit.SECONDS);

            if (remainingTtl == null || remainingTtl == -2) {
                log.warn("Key [{}] not found or already expired", prefixedKey);
                throw new NoSuchElementException("Key not found or expired: " + rawKey);
            }

            Object value = redisTemplate.opsForValue().get(prefixedKey);
            String status = (remainingTtl == -1) ? "PERSISTENT_NO_EXPIRY" : "EXPIRING_ACTIVE";

            return TtlInspectResponse.builder()
                    .key(rawKey)
                    .value(value)
                    .remainingTtlSeconds(remainingTtl)
                    .status(status)
                    .build();

        } catch (RedisConnectionFailureException e) {
            log.error("Redis unreachable during TTL inspection: {}", rawKey, e);
            throw new ApiException("Redis cluster connection failure", "REDIS_UNAVAILABLE");
        }
    }

    public void renewTtl(String rawKey, TtlRenewRequest request) {
        try {
            String prefixedKey = TTL_PREFIX + rawKey;
            Boolean extended = redisTemplate.expire(prefixedKey, request.getExtendBySeconds(), TimeUnit.SECONDS);

            if (Boolean.FALSE.equals(extended)) {
                log.warn("Cannot renew TTL. Key [{}] does not exist or expired", prefixedKey);
                throw new NoSuchElementException("Cannot extend TTL. Key expired or missing: " + rawKey);
            }

            log.info("Key [{}] TTL extended by {}s", prefixedKey, request.getExtendBySeconds());
        } catch (RedisConnectionFailureException e) {
            log.error("Redis unreachable during TTL renewal: {}", rawKey, e);
            throw new ApiException("Redis cluster connection failure", "REDIS_UNAVAILABLE");
        }
    }
}