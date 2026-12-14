package com.agrilink.domain.exception;

import com.agrilink.common.error.ApiError.FieldErrorDetail;
import java.util.List;

public class ValidationException extends DomainException {
    public ValidationException(String message) {
        super(400, "VALIDATION_ERROR", message);
    }

    public ValidationException(String message, List<FieldErrorDetail> fieldErrors) {
        super(400, "VALIDATION_ERROR", message, fieldErrors);
    }
}
