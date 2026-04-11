package com.example.handler;

import com.example.dto.CollectionResponse;
import com.example.dto.CreateItemRequest;
import com.example.dto.PaginationLinks;
import com.example.dto.PaginationMeta;
import com.example.dto.PaginationRequest;
import com.example.dto.UpdateItemRequest;
import com.example.exception.InvalidRequestException;
import com.example.exception.NotFoundException;
import com.example.exception.ValidationException;
import com.example.repository.ItemRepository;
import com.example.util.ResponseUtil;
import com.example.validation.BeanValidator;
import com.example.validation.ItemValidator;
import com.example.validation.ValidationResult;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class ItemHandler {
    private final ItemRepository repository;

    public ItemHandler(ItemRepository repository) {
        this.repository = repository;
    }

    public void createItem(RoutingContext context) {
        JsonObject body = context.body().asJsonObject();

        if (body == null) {
            throw new InvalidRequestException("Request body is required");
        }

        CreateItemRequest request = new CreateItemRequest(
            body.getString("title"),
            body.getString("description")
        );

        ValidationResult validation = BeanValidator.validate(request);
        if (!validation.isValid()) {
            throw new ValidationException(validation.getErrorMessage());
        }

        repository.create(request.getTitle(), request.getDescription())
            .onSuccess(item -> ResponseUtil.sendJsonResponse(context, 201, item))
            .onFailure(context::fail);
    }

    public void getAllItems(RoutingContext context) {
        // Check for pagination parameters
        String pageParam = context.request().getParam("page");
        String perPageParam = context.request().getParam("per_page");

        if (pageParam != null || perPageParam != null) {
            // Pagination requested
            getAllItemsPaginated(context);
        } else {
            // No pagination - return all items with metadata
            repository.findAll()
                .onSuccess(items -> {
                    CollectionResponse<JsonObject> response = new CollectionResponse<>(items);
                    ResponseUtil.sendJsonResponse(context, 200, response.toJson());
                })
                .onFailure(context::fail);
        }
    }

    private void getAllItemsPaginated(RoutingContext context) {
        try {
            Integer page = parseIntParam(context.request().getParam("page"));
            Integer perPage = parseIntParam(context.request().getParam("per_page"));

            PaginationRequest pagination = new PaginationRequest(page, perPage);

            // Get total count and paginated items
            repository.count()
                .compose(total ->
                    repository.findPaginated(pagination.getOffset(), pagination.getPerPage())
                        .map(items -> {
                            // Build pagination links
                            String basePath = "/api/items";
                            int totalPages = (int) Math.ceil((double) total / pagination.getPerPage());

                            String nextLink = pagination.getPage() < totalPages
                                ? basePath + "?page=" + (pagination.getPage() + 1) + "&per_page=" + pagination.getPerPage()
                                : null;

                            String prevLink = pagination.getPage() > 1
                                ? basePath + "?page=" + (pagination.getPage() - 1) + "&per_page=" + pagination.getPerPage()
                                : null;

                            PaginationLinks links = new PaginationLinks(nextLink, prevLink);
                            PaginationMeta meta = new PaginationMeta(
                                total,
                                items.size(),
                                pagination.getPage(),
                                pagination.getPerPage(),
                                links
                            );

                            return new CollectionResponse<>(items, meta);
                        })
                )
                .onSuccess(response -> ResponseUtil.sendJsonResponse(context, 200, response.toJson()))
                .onFailure(context::fail);
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid pagination parameters: page and per_page must be numbers");
        }
    }

    private Integer parseIntParam(String param) {
        if (param == null || param.isEmpty()) {
            return null;
        }
        return Integer.parseInt(param);
    }

    public void getItemById(RoutingContext context) {
        ValidationResult validation = ItemValidator.validateId(context.pathParam("id"));

        if (!validation.isValid()) {
            throw new ValidationException(validation.getErrorMessage());
        }

        int id = Integer.parseInt(context.pathParam("id"));

        repository.findById(id)
            .onSuccess(item -> {
                if (item == null) {
                    context.fail(new NotFoundException("Item", id));
                    return;
                }
                ResponseUtil.sendJsonResponse(context, 200, item);
            })
            .onFailure(context::fail);
    }

    public void updateItem(RoutingContext context) {
        ValidationResult idValidation = ItemValidator.validateId(context.pathParam("id"));

        if (!idValidation.isValid()) {
            throw new ValidationException(idValidation.getErrorMessage());
        }

        JsonObject body = context.body().asJsonObject();

        if (body == null) {
            throw new InvalidRequestException("Request body is required");
        }

        UpdateItemRequest request = new UpdateItemRequest(
            body.getString("title"),
            body.getString("description")
        );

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
                    context.fail(new NotFoundException("Item", id));
                    return;
                }
                ResponseUtil.sendJsonResponse(context, 200, item);
            })
            .onFailure(context::fail);
    }

    public void deleteItem(RoutingContext context) {
        ValidationResult validation = ItemValidator.validateId(context.pathParam("id"));

        if (!validation.isValid()) {
            throw new ValidationException(validation.getErrorMessage());
        }

        int id = Integer.parseInt(context.pathParam("id"));

        repository.delete(id)
            .onSuccess(deleted -> {
                if (!deleted) {
                    context.fail(new NotFoundException("Item", id));
                    return;
                }
                ResponseUtil.sendSuccess(context, 200, "Item deleted successfully");
            })
            .onFailure(context::fail);
    }
}
