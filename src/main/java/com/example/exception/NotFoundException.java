package com.example.exception;

/**
 * Exception thrown when a requested resource is not found.
 * Returns HTTP 404 status code.
 */
public class NotFoundException extends AppException {

    public NotFoundException(String resource, Object id) {
        super(resource + " not found with id: " + id, 404, "NOT_FOUND");
    }

    public NotFoundException(String message) {
        super(message, 404, "NOT_FOUND");
    }
}
