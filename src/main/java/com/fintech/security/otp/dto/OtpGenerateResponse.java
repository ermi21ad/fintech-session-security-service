package com.fintech.security.otp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpGenerateResponse {
    private String userId;
    private String otp; // For local/demo verification; in prod sent via SMS/Email
    private long expiresInSeconds;
}