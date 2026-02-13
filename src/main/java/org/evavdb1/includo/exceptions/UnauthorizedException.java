package org.evavdb1.includo.exceptions;

/**
 * Exception thrown when user is not authenticated
 * HTTP Status: 401 UNAUTHORIZED
 */

public class UnauthorizedException extends RuntimeException {

    private String reason;

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, String reason) {
        super(message);
        this.reason = reason;
    }

    public String getReason() {        return reason;    }
}