package com.agrilink.domain.exception;

public class InvalidTransitionException extends DomainException {
    public InvalidTransitionException(String message) {
        super(409, "INVALID_STATE_TRANSITION", message);
    }
}
