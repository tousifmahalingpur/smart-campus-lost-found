package com.smartcampus.exception;

/**
 * Exception thrown when server-side input validation fails.
 */
public class ValidationException extends AppException {
    public ValidationException(String message) {
        super(message);
    }
}
