package com.folkbridge.common.dto;

import java.util.List;

/**
 * Standard API error response shape:
 * {timestamp, status, error, message, path, fieldErrors[]}
 */
public record ApiError(
        long timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldError> fieldErrors
) {

    public record FieldError(String field, String message) {
    }
}
