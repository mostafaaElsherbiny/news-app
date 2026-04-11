package com.example.exception;

/**
 * Base exception for all application-specific exceptions.
 * All custom exceptions should extend this class.
 */
public class AppException extends RuntimeException {
    private final int statusCode;
    private final String errorCode;

    public AppException(String message, int statusCode, String errorCode) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }

    public AppException(String message, int statusCode, String errorCode, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
