package com.fintech.security.kv.dto;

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
public class KeyValueRequest {
    @NotBlank(message = "Key identifier must not be empty")
    private String key;

    @NotNull(message = "Payload value must not be null")
    private Object value;

    private Long ttlSeconds;
}