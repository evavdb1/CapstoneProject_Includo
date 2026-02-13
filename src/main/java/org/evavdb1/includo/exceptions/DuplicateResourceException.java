package org.evavdb1.includo.exceptions;

/**
 * Exception thrown when trying to create a resource that already exists
 * HTTP Status: 409 CONFLICT
 */

public class DuplicateResourceException extends RuntimeException {

    private String resourceName;
    private String fieldName;
    private Object fieldValue;

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s already exists with %s: '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    public DuplicateResourceException(String message) {
        super(message);
    }

    public String getResourceName() {        return resourceName;    }
    public String getFieldName() {        return fieldName;    }
    public Object getFieldValue() {        return fieldValue;    }
}