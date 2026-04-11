package com.example.dto;

import io.vertx.core.json.JsonObject;

/**
 * Metadata for collection responses
 */
public class CollectionMeta {
    private final int total;
    private final int count;

    public CollectionMeta(int total, int count) {
        this.total = total;
        this.count = count;
    }

    public JsonObject toJson() {
        return new JsonObject()
            .put("total", total)
            .put("count", count);
    }

    public int getTotal() {
        return total;
    }

    public int getCount() {
        return count;
    }
}
