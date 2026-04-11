package com.example.validation;

import io.vertx.core.json.JsonObject;

public class ItemValidator {

    public static ValidationResult validateCreateItem(JsonObject body) {
        ValidationResult result = new ValidationResult();

        if (body == null) {
            result.addError("Request body is required");
            return result;
        }

        if (!body.containsKey("title") || body.getString("title") == null || body.getString("title").isBlank()) {
            result.addError("Title is required and cannot be empty");
        }

        if (!body.containsKey("description") || body.getString("description") == null || body.getString("description").isBlank()) {
            result.addError("Description is required and cannot be empty");
        }

        if (body.containsKey("title") && body.getString("title") != null && body.getString("title").length() > 100) {
            result.addError("Title must not exceed 100 characters");
        }

        return result;
    }

    public static ValidationResult validateUpdateItem(JsonObject body) {
        ValidationResult result = new ValidationResult();

        if (body == null) {
            result.addError("Request body is required");
            return result;
        }

        if (!body.containsKey("title") && !body.containsKey("description")) {
            result.addError("At least one field (title or description) is required");
            return result;
        }

        if (body.containsKey("title")) {
            String title = body.getString("title");
            if (title == null || title.isBlank()) {
                result.addError("Title cannot be empty");
            } else if (title.length() > 100) {
                result.addError("Title must not exceed 100 characters");
            }
        }

        if (body.containsKey("description")) {
            String description = body.getString("description");
            if (description == null || description.isBlank()) {
                result.addError("Description cannot be empty");
            }
        }

        return result;
    }

    public static ValidationResult validateId(String idParam) {
        ValidationResult result = new ValidationResult();

        if (idParam == null || idParam.isBlank()) {
            result.addError("ID is required");
            return result;
        }

        if (!isValidInteger(idParam)) {
            result.addError("Invalid ID format");
            return result;
        }

        int id = Integer.parseInt(idParam);
        if (id <= 0) {
            result.addError("ID must be a positive number");
        }

        return result;
    }

    private static boolean isValidInteger(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            if (i == 0 && str.charAt(i) == '-') {
                if (str.length() == 1) return false;
                continue;
            }
            if (!Character.isDigit(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
