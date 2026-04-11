package com.example.dto;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import java.util.List;

/**
 * Wraps collection responses with metadata
 */
public class CollectionResponse<T> {
    private final List<T> data;
    private final CollectionMeta meta;

    public CollectionResponse(List<T> data) {
        this.data = data;
        this.meta = new CollectionMeta(data.size(), data.size());
    }

    public CollectionResponse(List<T> data, int total) {
        this.data = data;
        this.meta = new CollectionMeta(total, data.size());
    }

    public CollectionResponse(List<T> data, PaginationMeta paginationMeta) {
        this.data = data;
        this.meta = paginationMeta;
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.put("data", new JsonArray(data));
        json.put("meta", meta.toJson());
        return json;
    }

    public List<T> getData() {
        return data;
    }

    public CollectionMeta getMeta() {
        return meta;
    }
}
