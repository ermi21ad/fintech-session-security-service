package com.fintech.security.otp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpVerifyRequest {
    @NotBlank(message = "User identifier cannot be blank")
    private String userId;

    @NotBlank(message = "OTP code cannot be blank")
    @Pattern(regexp = "^\\d{6}$", message = "OTP must be a valid 6-digit numeric string")
    private String otp;
}