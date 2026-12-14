package com.agrilink.domain.exception;

public class ForbiddenException extends DomainException {
    public ForbiddenException(String message) {
        super(403, "FORBIDDEN", message);
    }
}
