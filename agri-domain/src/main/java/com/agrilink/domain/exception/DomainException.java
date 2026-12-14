package com.agrilink.domain.exception;

import com.agrilink.common.error.ApiError.FieldErrorDetail;
import java.util.Collections;
import java.util.List;

/**
 * Base exception for all domain and business-rule failures.
 */
public abstract class DomainException extends RuntimeException {
    private final int httpStatus;
    private final String code;
    private final List<FieldErrorDetail> fieldErrors;

    protected DomainException(int httpStatus, String code, String message) {
        this(httpStatus, code, message, Collections.emptyList());
    }

    protected DomainException(int httpStatus, String code, String message, List<FieldErrorDetail> fieldErrors) {
        super(message);
        this.httpStatus = httpStatus;
        this.code = code;
        this.fieldErrors = List.copyOf(fieldErrors);
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public String getCode() {
        return code;
    }

    public List<FieldErrorDetail> getFieldErrors() {
        return fieldErrors;
    }
}
