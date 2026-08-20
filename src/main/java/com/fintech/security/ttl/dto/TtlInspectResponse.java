package com.fintech.security.ttl.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TtlInspectResponse {
    private String key;
    private Object value;
    private Long remainingTtlSeconds;
    private String status;
}