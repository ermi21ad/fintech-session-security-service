package com.fintech.security.otp.controller;

import com.fintech.security.otp.dto.OtpGenerateRequest;
import com.fintech.security.otp.dto.OtpGenerateResponse;
import com.fintech.security.otp.dto.OtpVerifyRequest;
import com.fintech.security.otp.dto.OtpVerifyResponse;
import com.fintech.security.otp.service.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth/otp")
@RequiredArgsConstructor
public class OtpController {

    private final OtpService otpService;

    @PostMapping("/generate")
    public ResponseEntity<OtpGenerateResponse> generateOtp(@Valid @RequestBody OtpGenerateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(otpService.generateOtp(request));
    }

    @PostMapping("/verify")
    public ResponseEntity<OtpVerifyResponse> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        OtpVerifyResponse response = otpService.verifyOtp(request);
        return response.isVerified()
                ? ResponseEntity.ok(response)
                : ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
}