package com.example.handler;

import com.example.dto.CreateItemRequest;
import com.example.dto.UpdateItemRequest;
import com.example.exception.InvalidRequestException;
import com.example.exception.NotFoundException;
import com.example.exception.ValidationException;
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
        JsonObject body = context.body().asJsonObject();

        if (body == null) {
            throw new InvalidRequestException("Request body is required");
        }

        // Create DTO - exceptions from parsing will be caught by global handler
        CreateItemRequest request;
        try {
            request = new CreateItemRequest(
                body.getString("title"),
                body.getString("description")
            );
        } catch (Exception e) {
            throw new InvalidRequestException("Invalid request data: " + e.getMessage());
        }

        // Validate - throw exception instead of returning error
        ValidationResult validation = BeanValidator.validate(request);
        if (!validation.isValid()) {
            throw new ValidationException(validation.getErrorMessage());
        }

        // Repository handles its own exceptions now
        repository.create(request.getTitle(), request.getDescription())
            .onSuccess(item -> ResponseUtil.sendJsonResponse(context, 201, item))
            .onFailure(context::fail);  // Pass to global error handler
    }

    // Get all items
    public void getAllItems(RoutingContext context) {
        repository.findAll()
            .onSuccess(items -> ResponseUtil.sendJsonResponse(context, 200, new JsonArray(items)))
            .onFailure(context::fail);  // Pass to global error handler
    }

    // Get a single item by ID
    public void getItemById(RoutingContext context) {
        ValidationResult validation = ItemValidator.validateId(context.pathParam("id"));

        if (!validation.isValid()) {
            throw new ValidationException(validation.getErrorMessage());
        }

        int id = Integer.parseInt(context.pathParam("id"));

        repository.findById(id)
            .onSuccess(item -> {
                if (item == null) {
                    throw new NotFoundException("Item", id);
                }
                ResponseUtil.sendJsonResponse(context, 200, item);
            })
            .onFailure(context::fail);  // Pass to global error handler
    }

    // Update an item
    public void updateItem(RoutingContext context) {
        ValidationResult idValidation = ItemValidator.validateId(context.pathParam("id"));

        if (!idValidation.isValid()) {
            throw new ValidationException(idValidation.getErrorMessage());
        }

        JsonObject body = context.body().asJsonObject();

        if (body == null) {
            throw new InvalidRequestException("Request body is required");
        }

        // Create DTO
        UpdateItemRequest request;
        try {
            request = new UpdateItemRequest(
                body.getString("title"),
                body.getString("description")
            );
        } catch (Exception e) {
            throw new InvalidRequestException("Invalid request data: " + e.getMessage());
        }

        if (!request.hasAnyField()) {
            throw new ValidationException("At least one field (title or description) is required");
        }

        ValidationResult validation = BeanValidator.validate(request);

        if (!validation.isValid()) {
            throw new ValidationException(validation.getErrorMessage());
        }

        int id = Integer.parseInt(context.pathParam("id"));

        repository.update(id, request.getTitle(), request.getDescription())
            .onSuccess(item -> {
                if (item == null) {
                    throw new NotFoundException("Item", id);
                }
                ResponseUtil.sendJsonResponse(context, 200, item);
            })
            .onFailure(context::fail);  // Pass to global error handler
    }

    // Delete an item
    public void deleteItem(RoutingContext context) {
        ValidationResult validation = ItemValidator.validateId(context.pathParam("id"));

        if (!validation.isValid()) {
            throw new ValidationException(validation.getErrorMessage());
        }

        int id = Integer.parseInt(context.pathParam("id"));

        repository.delete(id)
            .onSuccess(deleted -> {
                if (!deleted) {
                    throw new NotFoundException("Item", id);
                }
                ResponseUtil.sendSuccess(context, 200, "Item deleted successfully");
            })
            .onFailure(context::fail);  // Pass to global error handler
    }
}


