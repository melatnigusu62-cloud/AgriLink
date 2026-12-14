package com.agrilink.domain.exception;

public class InvalidCredentialsException extends DomainException {
    public InvalidCredentialsException() {
        super(401, "UNAUTHENTICATED", "Email or password is incorrect.");
    }
}
