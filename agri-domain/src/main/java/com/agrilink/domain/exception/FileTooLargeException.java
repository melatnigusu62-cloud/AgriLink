package com.agrilink.domain.exception;

public class FileTooLargeException extends DomainException {
    public FileTooLargeException(String message) {
        super(413, "FILE_TOO_LARGE", message);
    }
}
