package com.ecommerce.order_service.exception;

import lombok.Getter;

@Getter
public class ResourceNotAvailableException extends RuntimeException {
    private final String resourceName;
    private final String fieldName;
    private final String fieldValue;
    private final String action;

    public ResourceNotAvailableException(String resourceName, String fieldName, String fieldValue) {
        super(String.format("%s with %s: '%s' is not available", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
        this.action = null;
    }

    public ResourceNotAvailableException(String resourceName, String action) {
        super(String.format("%s %s is not available", resourceName, action));
        this.resourceName = resourceName;
        this.fieldName = null;
        this.fieldValue = null;
        this.action = action;
    }

    public ResourceNotAvailableException(String message) {
        super(message);
        this.resourceName = null;
        this.fieldName = null;
        this.fieldValue = null;
        this.action = null;
    }
}
