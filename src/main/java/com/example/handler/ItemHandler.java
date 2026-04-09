package com.example.handler;

import com.example.dto.CreateItemRequest;
import com.example.dto.UpdateItemRequest;
import com.example.repository.ItemRepository;
import com.example.util.ResponseUtil;
import com.example.validation.BeanValidator;
import com.example.validation.ItemValidator;
import com.example.validation.ValidationResult;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class ItemHandler {
    private final ItemRepository repository;

    public ItemHandler(ItemRepository repository) {
        this.repository = repository;
    }

    // Create a new item
    public void createItem(RoutingContext context) {
        try {
            JsonObject body = context.body().asJsonObject();

            if (body == null) {
                ResponseUtil.sendError(context, 400, "Request body is required");
                return;
            }

            // Create DTO manually
            CreateItemRequest request = new CreateItemRequest(
                body.getString("title"),
                body.getString("description")
            );

            ValidationResult validation = BeanValidator.validate(request);

            if (!validation.isValid()) {
                ResponseUtil.sendError(context, 400, validation.getErrorMessage());
                return;
            }

            repository.create(request.getTitle(), request.getDescription())
                .onSuccess(item -> ResponseUtil.sendJsonResponse(context, 201, item))
                .onFailure(err -> ResponseUtil.sendError(context, 500, "Failed to create item"));
        } catch (Exception e) {
            ResponseUtil.sendError(context, 400, "Invalid request data: " + e.getMessage());
        }
    }

    // Get all items
    public void getAllItems(RoutingContext context) {
        repository.findAll()
            .onSuccess(items -> ResponseUtil.sendJsonResponse(context, 200, new JsonArray(items)))
            .onFailure(err -> ResponseUtil.sendError(context, 500, "Failed to fetch items"));
    }

    // Get a single item by ID
    public void getItemById(RoutingContext context) {
        ValidationResult validation = ItemValidator.validateId(context.pathParam("id"));

        if (!validation.isValid()) {
            ResponseUtil.sendError(context, 400, validation.getErrorMessage());
            return;
        }

        int id = Integer.parseInt(context.pathParam("id"));

        repository.findById(id)
            .onSuccess(item -> {
                if (item == null) {
                    ResponseUtil.sendError(context, 404, "Item not found");
                    return;
                }
                ResponseUtil.sendJsonResponse(context, 200, item);
            })
            .onFailure(err -> ResponseUtil.sendError(context, 500, "Failed to fetch item"));
    }

    // Update an item
    public void updateItem(RoutingContext context) {
        try {
            ValidationResult idValidation = ItemValidator.validateId(context.pathParam("id"));

            if (!idValidation.isValid()) {
                ResponseUtil.sendError(context, 400, idValidation.getErrorMessage());
                return;
            }

            JsonObject body = context.body().asJsonObject();

            if (body == null) {
                ResponseUtil.sendError(context, 400, "Request body is required");
                return;
            }

            // Create DTO manually
            UpdateItemRequest request = new UpdateItemRequest(
                body.getString("title"),
                body.getString("description")
            );

            if (!request.hasAnyField()) {
                ResponseUtil.sendError(context, 400, "At least one field (title or description) is required");
                return;
            }

            ValidationResult validation = BeanValidator.validate(request);

            if (!validation.isValid()) {
                ResponseUtil.sendError(context, 400, validation.getErrorMessage());
                return;
            }

            int id = Integer.parseInt(context.pathParam("id"));

            repository.update(id, request.getTitle(), request.getDescription())
                .onSuccess(item -> {
                    if (item == null) {
                        ResponseUtil.sendError(context, 404, "Item not found");
                        return;
                    }
                    ResponseUtil.sendJsonResponse(context, 200, item);
                })
                .onFailure(err -> ResponseUtil.sendError(context, 500, "Failed to update item"));
        } catch (Exception e) {
            ResponseUtil.sendError(context, 400, "Invalid request data: " + e.getMessage());
        }
    }

    // Delete an item
    public void deleteItem(RoutingContext context) {
        ValidationResult validation = ItemValidator.validateId(context.pathParam("id"));

        if (!validation.isValid()) {
            ResponseUtil.sendError(context, 400, validation.getErrorMessage());
            return;
        }

        int id = Integer.parseInt(context.pathParam("id"));

        repository.delete(id)
            .onSuccess(deleted -> {
                if (!deleted) {
                    ResponseUtil.sendError(context, 404, "Item not found");
                    return;
                }
                ResponseUtil.sendSuccess(context, 200, "Item deleted successfully");
            })
            .onFailure(err -> ResponseUtil.sendError(context, 500, "Failed to delete item"));
    }
}


