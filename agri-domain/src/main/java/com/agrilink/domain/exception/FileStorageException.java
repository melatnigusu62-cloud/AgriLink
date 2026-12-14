package com.agrilink.domain.exception;

public class FileStorageException extends DomainException {
    public FileStorageException(String message) {
        super(500, "FILE_STORAGE_ERROR", message);
    }
}
