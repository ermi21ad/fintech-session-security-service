package com.fintech.security.token.controller;

import com.fintech.security.token.dto.LoginRequest;
import com.fintech.security.token.dto.RefreshRequest;
import com.fintech.security.token.dto.TokenResponse;
import com.fintech.security.token.service.TokenFamilyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth/tokens")
@RequiredArgsConstructor
public class AuthTokenController {

    private final TokenFamilyService tokenFamilyService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(tokenFamilyService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(tokenFamilyService.rotateRefreshToken(request));
    }

    @DeleteMapping("/families/{familyId}")
    public ResponseEntity<Void> revokeFamily(@PathVariable String familyId) {
        tokenFamilyService.revokeFamily(familyId);
        return ResponseEntity.noContent().build();
    }
}