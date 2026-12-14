package com.agrilink.domain.exception;

public class InsufficientStockException extends DomainException {
    public InsufficientStockException(String message) {
        super(409, "INSUFFICIENT_STOCK", message);
    }
}
