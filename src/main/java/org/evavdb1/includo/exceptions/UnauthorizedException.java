package org.evavdb1.includo.exceptions;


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