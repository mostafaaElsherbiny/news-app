package com.example.model;

import io.vertx.core.json.JsonObject;
import java.util.UUID;

public class Item {
    private String id;
    private String title;
    private String description;

    public Item() {
        this.id = UUID.randomUUID().toString();
    }

    public Item(String title, String description) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
    }

    public Item(String id, String title, String description) {
        this.id = id;
        this.title = title;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public JsonObject toJson() {
        return new JsonObject()
            .put("id", id)
            .put("title", title)
            .put("description", description);
    }

    public static Item fromJson(JsonObject json) {
        Item item = new Item();
        item.setId(json.getString("id", UUID.randomUUID().toString()));
        item.setTitle(json.getString("title"));
        item.setDescription(json.getString("description"));
        return item;
    }
}
