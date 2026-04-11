package com.example.dto;

import io.vertx.core.json.JsonObject;

/**
 * Pagination links for navigation
 */
public class PaginationLinks {
    private final String next;
    private final String prev;

    public PaginationLinks(String next, String prev) {
        this.next = next;
        this.prev = prev;
    }

    public JsonObject toJson() {
        return new JsonObject()
            .put("next", next)
            .put("prev", prev);
    }

    public String getNext() {
        return next;
    }

    public String getPrev() {
        return prev;
    }
}
