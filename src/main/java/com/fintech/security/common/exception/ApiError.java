package com.fintech.security.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiError {
    private int code;
    private String message;
    private String errorCode;

    public ApiError(int code, String message) {
        this.code = code;
        this.message = message;
        this.errorCode = "GENERAL_ERROR";
    }
}