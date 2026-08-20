package com.fintech.security.ttl.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TtlRenewRequest {
    @NotNull(message = "Extension duration is required")
    @Min(value = 1, message = "Extension must be at least 1 second")
    private Long extendBySeconds;
}