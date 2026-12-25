package com.smartcampus.exception;

/**
 * Exception thrown when a user attempts an unauthorized action or accesses a restricted resource.
 */
public class UnauthorizedException extends AppException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
