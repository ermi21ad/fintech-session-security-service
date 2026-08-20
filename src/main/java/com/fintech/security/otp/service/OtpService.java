package com.fintech.security.otp.service;

import com.fintech.security.common.exception.ApiException;
import com.fintech.security.otp.dto.OtpGenerateRequest;
import com.fintech.security.otp.dto.OtpGenerateResponse;
import com.fintech.security.otp.dto.OtpVerifyRequest;
import com.fintech.security.otp.dto.OtpVerifyResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpService {

    private final StringRedisTemplate stringRedisTemplate;

    private static final String OTP_SECRET_PREFIX = "app:otp:secret:";
    private static final String OTP_ATTEMPTS_PREFIX = "app:otp:attempts:";
    private static final long OTP_TTL_SECONDS = 120; // 2 minutes
    private static final int MAX_ATTEMPTS = 3;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public OtpGenerateResponse generateOtp(OtpGenerateRequest request) {
        String userId = request.getUserId();
        String secretKey = OTP_SECRET_PREFIX + userId;
        String attemptsKey = OTP_ATTEMPTS_PREFIX + userId;

        // Cryptographically secure 6-digit OTP (100000 - 999999)
        String generatedOtp = String.valueOf(100_000 + SECURE_RANDOM.nextInt(900_000));

        try {
            // Save OTP with TTL
            stringRedisTemplate.opsForValue().set(secretKey, generatedOtp, OTP_TTL_SECONDS, TimeUnit.SECONDS);

            // Reset attempts counter with identical TTL
            stringRedisTemplate.opsForValue().set(attemptsKey, "0", OTP_TTL_SECONDS, TimeUnit.SECONDS);

            log.info("Generated 6-digit OTP for user [{}] with TTL {}s", userId, OTP_TTL_SECONDS);

            return OtpGenerateResponse.builder()
                    .userId(userId)
                    .otp(generatedOtp)
                    .expiresInSeconds(OTP_TTL_SECONDS)
                    .build();

        } catch (RedisConnectionFailureException e) {
            log.error("Redis down while writing OTP for user: {}", userId, e);
            throw new ApiException("Redis cluster connection failure", "REDIS_UNAVAILABLE");
        }
    }

    public OtpVerifyResponse verifyOtp(OtpVerifyRequest request) {
        String userId = request.getUserId();
        String secretKey = OTP_SECRET_PREFIX + userId;
        String attemptsKey = OTP_ATTEMPTS_PREFIX + userId;

        try {
            // Step 1: Check if OTP key exists
            String storedOtp = stringRedisTemplate.opsForValue().get(secretKey);
            if (storedOtp == null) {
                return OtpVerifyResponse.builder()
                        .verified(false)
                        .message("OTP has expired or does not exist.")
                        .remainingAttempts(0)
                        .build();
            }

            // Step 2: Atomic Increment for attempts
            Long currentAttempts = stringRedisTemplate.opsForValue().increment(attemptsKey);
            int attempts = (currentAttempts != null) ? currentAttempts.intValue() : 1;

            // Step 3: Check if max attempts breached
            if (attempts > MAX_ATTEMPTS) {
                // Invalidate secret immediately to stop further attacks
                stringRedisTemplate.delete(secretKey);
                stringRedisTemplate.delete(attemptsKey);
                log.warn("User [{}] breached maximum OTP attempts. Secret revoked.", userId);

                return OtpVerifyResponse.builder()
                        .verified(false)
                        .message("Maximum verification attempts exceeded. Please request a new OTP.")
                        .remainingAttempts(0)
                        .build();
            }

            // Step 4: Validate OTP
            if (storedOtp.equals(request.getOtp())) {
                // Burn OTP on successful verification
                stringRedisTemplate.delete(secretKey);
                stringRedisTemplate.delete(attemptsKey);
                log.info("User [{}] successfully verified OTP.", userId);

                return OtpVerifyResponse.builder()
                        .verified(true)
                        .message("OTP verified successfully.")
                        .remainingAttempts(MAX_ATTEMPTS - attempts)
                        .build();
            }

            // Step 5: Wrong OTP handling
            int remaining = MAX_ATTEMPTS - attempts;
            if (remaining == 0) {
                stringRedisTemplate.delete(secretKey);
                stringRedisTemplate.delete(attemptsKey);
            }

            log.warn("User [{}] provided invalid OTP. Attempts used: {}/{}", userId, attempts, MAX_ATTEMPTS);

            return OtpVerifyResponse.builder()
                    .verified(false)
                    .message("Invalid OTP code.")
                    .remainingAttempts(Math.max(remaining, 0))
                    .build();

        } catch (RedisConnectionFailureException e) {
            log.error("Redis down while verifying OTP for user: {}", userId, e);
            throw new ApiException("Redis cluster connection failure", "REDIS_UNAVAILABLE");
        }
    }
}