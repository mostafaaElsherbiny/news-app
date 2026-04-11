package com.example.exception;

/**
 * Exception thrown when validation fails.
 * Returns HTTP 400 status code.
 */
public class ValidationException extends AppException {

    public ValidationException(String message) {
        super(message, 400, "VALIDATION_FAILED");
    }

    public ValidationException(String field, String reason) {
        super(field + ": " + reason, 400, "VALIDATION_FAILED");
    }
}
