package com.example.dto;

import io.vertx.core.json.JsonObject;

/**
 * Extended metadata for paginated collection responses
 */
public class PaginationMeta extends CollectionMeta {
    private final int page;
    private final int perPage;
    private final PaginationLinks links;

    public PaginationMeta(int total, int count, int page, int perPage, PaginationLinks links) {
        super(total, count);
        this.page = page;
        this.perPage = perPage;
        this.links = links;
    }

    @Override
    public JsonObject toJson() {
        JsonObject json = super.toJson();
        json.put("page", page);
        json.put("per_page", perPage);

        if (links != null) {
            json.put("links", links.toJson());
        }

        return json;
    }

    public int getPage() {
        return page;
    }

    public int getPerPage() {
        return perPage;
    }

    public PaginationLinks getLinks() {
        return links;
    }
}
