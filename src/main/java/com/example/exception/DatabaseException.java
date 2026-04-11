package com.example.exception;

/**
 * Exception thrown when a database operation fails.
 * Returns HTTP 500 status code.
 */
public class DatabaseException extends AppException {

    public DatabaseException(String operation, Throwable cause) {
        super("Database error during " + operation, 500, "DATABASE_ERROR", cause);
    }

    public DatabaseException(String message) {
        super(message, 500, "DATABASE_ERROR");
    }
}
