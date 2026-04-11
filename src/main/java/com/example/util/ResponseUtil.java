package com.example.util;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class ResponseUtil {

    private ResponseUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * Send a JSON response with the given status code and body
     */
    public static void sendJsonResponse(RoutingContext context, int statusCode, Object body) {
        String jsonBody = body instanceof JsonObject
            ? ((JsonObject) body).encode()
            : (body instanceof JsonArray ? ((JsonArray) body).encode() : body.toString());

        context.response()
            .setStatusCode(statusCode)
            .putHeader("content-type", "application/json")
            .end(jsonBody);
    }

    /**
     * Send an error response with the given status code and message
     */
    public static void sendError(RoutingContext context, int statusCode, String message) {
        sendJsonResponse(context, statusCode, new JsonObject().put("error", message));
    }

    /**
     * Send a success response with the given status code and message
     * Matches error format with success field and timestamp
     */
    public static void sendSuccess(RoutingContext context, int statusCode, String message) {
        JsonObject response = new JsonObject()
            .put("success", true)
            .put("message", message)
            .put("timestamp", java.time.Instant.now().toString());
        sendJsonResponse(context, statusCode, response);
    }
}
