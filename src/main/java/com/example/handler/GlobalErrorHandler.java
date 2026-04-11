package com.example.handler;

import com.example.exception.AppException;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

/**
 * Centralized error handler for all application exceptions.
 * This replaces try-catch blocks scattered throughout the codebase.
 *
 * Usage: Register this as a failure handler in your router.
 */
public class GlobalErrorHandler {

    /**
     * Handle all failures in a centralized way.
     * This is the Vert.x equivalent of Spring's @ControllerAdvice.
     */
    public static void handle(RoutingContext context) {
        Throwable failure = context.failure();
        int statusCode = context.statusCode();

        // If it's our custom AppException, use its details
        if (failure instanceof AppException) {
            AppException appException = (AppException) failure;
            sendErrorResponse(
                context,
                appException.getStatusCode(),
                appException.getErrorCode(),
                appException.getMessage()
            );
            return;
        }

        // If status code was set by Vert.x (e.g., 404 for no route)
        if (statusCode != -1) {
            sendErrorResponse(
                context,
                statusCode,
                "HTTP_ERROR",
                getDefaultMessage(statusCode)
            );
            return;
        }

        // Unexpected error - log it and return generic message
        System.err.println("Unexpected error: " + failure.getMessage());
        failure.printStackTrace();

        sendErrorResponse(
            context,
            500,
            "INTERNAL_ERROR",
            "An unexpected error occurred"
        );
    }

    /**
     * Send a structured error response.
     */
    private static void sendErrorResponse(RoutingContext context, int statusCode, String errorCode, String message) {
        JsonObject error = new JsonObject()
            .put("error", true)
            .put("errorCode", errorCode)
            .put("message", message)
            .put("status", statusCode);

        context.response()
            .setStatusCode(statusCode)
            .putHeader("content-type", "application/json")
            .end(error.encode());
    }

    /**
     * Get default message for common HTTP status codes.
     */
    private static String getDefaultMessage(int statusCode) {
        return switch (statusCode) {
            case 400 -> "Bad Request";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 500 -> "Internal Server Error";
            default -> "Error";
        };
    }
}
