package com.agrilink.domain.exception;

public class CategoryInUseException extends DomainException {
    public CategoryInUseException() {
        super(409, "CATEGORY_IN_USE", "The category is referenced by existing products and cannot be deleted.");
    }
}
