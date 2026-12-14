package com.agrilink.domain.exception;

public class DuplicateEmailException extends DomainException {
    public DuplicateEmailException() {
        super(409, "DUPLICATE_EMAIL", "An account with this email already exists.");
    }
}
