package com.fintech.security.ttl.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TtlCreateRequest {
    @NotBlank(message = "Key cannot be blank")
    private String key;

    @NotNull(message = "Payload value is required")
    private Object value;

    @NotNull(message = "TTL seconds is required")
    @Min(value = 1, message = "TTL must be at least 1 second")
    private Long ttlSeconds;
}