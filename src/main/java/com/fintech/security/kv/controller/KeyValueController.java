package com.fintech.security.kv.controller;

import com.fintech.security.kv.dto.KeyValueRequest;
import com.fintech.security.kv.dto.KeyValueResponse;
import com.fintech.security.kv.service.KeyValueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/redis/values")
@RequiredArgsConstructor
public class KeyValueController {

    private final KeyValueService keyValueService;

    @PostMapping
    public ResponseEntity<Void> setValue(@Valid @RequestBody KeyValueRequest request) {
        keyValueService.setValue(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{key}")
    public ResponseEntity<KeyValueResponse> getValue(@PathVariable String key) {
        return ResponseEntity.ok(keyValueService.getValue(key));
    }

    @DeleteMapping("/{key}")
    public ResponseEntity<Void> deleteValue(@PathVariable String key) {
        boolean deleted = keyValueService.deleteValue(key);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}