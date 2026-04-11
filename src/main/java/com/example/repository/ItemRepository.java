package com.example.repository;

import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;

import java.util.List;

public interface ItemRepository {

    /**
     * Create a new item
     * @param title Item title
     * @param description Item description
     * @return Future with the created item as JsonObject
     */
    Future<JsonObject> create(String title, String description);

    /**
     * Find all items
     * @return Future with list of items as JsonObjects
     */
    Future<List<JsonObject>> findAll();

    /**
     * Find items with pagination
     * @param offset Number of items to skip
     * @param limit Maximum number of items to return
     * @return Future with list of items as JsonObjects
     */
    Future<List<JsonObject>> findPaginated(int offset, int limit);

    /**
     * Count total number of items
     * @return Future with total count
     */
    Future<Integer> count();

    /**
     * Find item by ID
     * @param id Item ID
     * @return Future with the item as JsonObject, or null if not found
     */
    Future<JsonObject> findById(int id);

    /**
     * Update an item
     * @param id Item ID
     * @param title New title (can be null to skip update)
     * @param description New description (can be null to skip update)
     * @return Future with the updated item as JsonObject, or null if not found
     */
    Future<JsonObject> update(int id, String title, String description);

    /**
     * Delete an item
     * @param id Item ID
     * @return Future with boolean indicating if item was deleted
     */
    Future<Boolean> delete(int id);
}
