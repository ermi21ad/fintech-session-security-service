package com.fintech.security.ttl.controller;

import com.fintech.security.ttl.dto.TtlCreateRequest;
import com.fintech.security.ttl.dto.TtlInspectResponse;
import com.fintech.security.ttl.dto.TtlRenewRequest;
import com.fintech.security.ttl.service.TtlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ttl")
@RequiredArgsConstructor
public class TtlController {

    private final TtlService ttlService;

    @PostMapping
    public ResponseEntity<Void> createWithTtl(@Valid @RequestBody TtlCreateRequest request) {
        ttlService.createWithTtl(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{key}")
    public ResponseEntity<TtlInspectResponse> inspectTtl(@PathVariable String key) {
        return ResponseEntity.ok(ttlService.inspectTtl(key));
    }

    @PatchMapping("/{key}/renew")
    public ResponseEntity<Void> renewTtl(@PathVariable String key,
                                         @Valid @RequestBody TtlRenewRequest request) {
        ttlService.renewTtl(key, request);
        return ResponseEntity.noContent().build();
    }
}