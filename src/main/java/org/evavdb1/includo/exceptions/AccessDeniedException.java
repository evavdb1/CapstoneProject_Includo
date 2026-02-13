package org.evavdb1.includo.exceptions;

/**
 * Exception thrown when user tries to access a resource they don't have permission for
 * HTTP Status: 403 FORBIDDEN
 */

public class AccessDeniedException extends RuntimeException {

    private String resource;
    private String reason;

    public AccessDeniedException(String message) {
        super(message);
    }

    public AccessDeniedException(String resource, String reason) {
        super(String.format("Access denied to %s: %s", resource, reason));
        this.resource = resource;
        this.reason = reason;
    }

    public String getResource() {        return resource;    }
    public String getReason() {        return reason;    }
}