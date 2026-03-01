package org.evavdb1.includo.exceptions;

import java.util.HashMap;
import java.util.Map;


public class ValidationException extends RuntimeException {

    private Map<String, String> errors = new HashMap<>();

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String field, String error) {
        super("Validation failed");
        this.errors.put(field, error);
    }

    public ValidationException(Map<String, String> errors) {
        super("Validation failed");
        this.errors = errors;
    }


    public Map<String, String> getErrors() {        return errors;    }

    public void addError(String field, String error) {
        this.errors.put(field, error);
    }
}