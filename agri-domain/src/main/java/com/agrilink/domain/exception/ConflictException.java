package com.agrilink.domain.exception;

public class ConflictException extends DomainException {
    public ConflictException(String code, String message) {
        super(409, code, message);
    }
}
