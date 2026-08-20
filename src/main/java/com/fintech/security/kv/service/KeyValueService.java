package com.fintech.security.kv.service;

import com.fintech.security.common.exception.ApiException;
import com.fintech.security.kv.dto.KeyValueRequest;
import com.fintech.security.kv.dto.KeyValueResponse;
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
public class KeyValueService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String KEY_PREFIX = "app:kv:";
    private static final long DEFAULT_TTL_SECONDS = 3600; // 1 hour

    public void setValue(KeyValueRequest request) {
        long ttl = (request.getTtlSeconds() != null && request.getTtlSeconds() > 0)
                ? request.getTtlSeconds()
                : DEFAULT_TTL_SECONDS;
        setValueWithTTL(request.getKey(), request.getValue(), ttl);
    }

    public void setValueWithTTL(String rawKey, Object value, long ttlSeconds) {
        try {
            String prefixedKey = KEY_PREFIX + rawKey;
            redisTemplate.opsForValue().set(prefixedKey, value, ttlSeconds, TimeUnit.SECONDS);
            log.info("Persisted key [{}] with TTL of {} seconds", prefixedKey, ttlSeconds);
        } catch (RedisConnectionFailureException e) {
            log.error("Redis down while attempting to write key: {}", rawKey, e);
            throw new ApiException("Redis cluster connection failure", "REDIS_UNAVAILABLE");
        } catch (Exception e) {
            log.error("Internal serialization failure on key: {}", rawKey, e);
            throw new ApiException("Failed to store value in key store", "STORE_OPERATION_FAILED");
        }
    }

    public KeyValueResponse getValue(String rawKey) {
        try {
            String prefixedKey = KEY_PREFIX + rawKey;
            Object value = redisTemplate.opsForValue().get(prefixedKey);

            if (value == null) {
                log.warn("Lookup failed: Key [{}] does not exist or has expired", prefixedKey);
                throw new NoSuchElementException("Key not found or expired: " + rawKey);
            }

            return KeyValueResponse.builder()
                    .key(rawKey)
                    .value(value)
                    .build();
        } catch (RedisConnectionFailureException e) {
            log.error("Redis unreachable while reading key: {}", rawKey, e);
            throw new ApiException("Redis cluster connection failure", "REDIS_UNAVAILABLE");
        }
    }

    public boolean deleteValue(String rawKey) {
        try {
            String prefixedKey = KEY_PREFIX + rawKey;
            Boolean deleted = redisTemplate.delete(prefixedKey);
            boolean isDeleted = Boolean.TRUE.equals(deleted);
            log.info("Eviction operation on key: {} - Evicted: {}", prefixedKey, isDeleted);
            return isDeleted;
        } catch (RedisConnectionFailureException e) {
            log.error("Redis connection failed during eviction of: {}", rawKey, e);
            throw new ApiException("Redis cluster connection failure", "REDIS_UNAVAILABLE");
        }
    }
}