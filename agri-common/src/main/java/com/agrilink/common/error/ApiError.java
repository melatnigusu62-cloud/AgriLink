package com.agrilink.common.error;

import java.time.Instant;
import java.util.List;

/**
 * Standardized REST error payload shared across all failure categories.
 */
public record ApiError(
        Instant timestamp,
        int status,
        String code,
        String message,
        List<FieldErrorDetail> fieldErrors,
        String requestId
) {
    public record FieldErrorDetail(String field, String message) {}
}
