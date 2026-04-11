package com.example.dto;

import io.vertx.core.json.JsonObject;

public class ApiResponse<T> {
    private final boolean success;
    private final T data;
    private final String message;
    private final String timestamp;

    private ApiResponse(boolean success, T data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
        this.timestamp = java.time.Instant.now().toString();
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, data, message);
    }

    public static <T> ApiResponse<T> successMessage(String message) {
        return new ApiResponse<>(true, null, message);
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject()
            .put("success", success)
            .put("timestamp", timestamp);

        if (data != null) {
            json.put("data", data);
        }
        if (message != null) {
            json.put("message", message);
        }

        return json;
    }
}
