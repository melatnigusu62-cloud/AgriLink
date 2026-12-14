package com.agrilink.domain.exception;

public class UnsupportedFileTypeException extends DomainException {
    public UnsupportedFileTypeException(String message) {
        super(415, "UNSUPPORTED_FILE_TYPE", message);
    }
}
