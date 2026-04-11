package com.example.exception;

/**
 * Exception thrown when a request is malformed or invalid.
 * Returns HTTP 400 status code.
 */
public class InvalidRequestException extends AppException {

    public InvalidRequestException(String message) {
        super(message, 400, "INVALID_REQUEST");
    }

    public InvalidRequestException(String message, Throwable cause) {
        super(message, 400, "INVALID_REQUEST", cause);
    }
}
