package com.example;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MainVerticle extends AbstractVerticle {

  // In-memory data store
  private Map<String, JsonObject> items = new HashMap<>();

  @Override
  public void start(Promise<Void> startPromise) {
    Router router = Router.router(vertx);

    // Enable body handler for parsing JSON
    router.route().handler(BodyHandler.create());

    // CRUD endpoints
    router.post("/items").handler(this::createItem);
    router.get("/items").handler(this::getAllItems);
    router.get("/items/:id").handler(this::getItem);
    router.put("/items/:id").handler(this::updateItem);
    router.delete("/items/:id").handler(this::deleteItem);

    // Create HTTP server
    vertx.createHttpServer()
      .requestHandler(router)
      .listen(8080, http -> {
        if (http.succeeded()) {
          startPromise.complete();
          System.out.println("HTTP server started on port 8080");
        } else {
          startPromise.fail(http.cause());
        }
      });
  }

  // CREATE - Add new item
  private void createItem(RoutingContext context) {
    JsonObject body = context.body().asJsonObject();

    if (body == null || !body.containsKey("name")) {
      context.response()
        .setStatusCode(400)
        .putHeader("content-type", "application/json")
        .end(new JsonObject().put("error", "Name is required").encode());
      return;
    }

    String id = UUID.randomUUID().toString();
    JsonObject item = new JsonObject()
      .put("id", id)
      .put("name", body.getString("name"))
      .put("description", body.getString("description", ""));

    items.put(id, item);

    context.response()
      .setStatusCode(201)
      .putHeader("content-type", "application/json")
      .end(item.encode());
  }

  // READ - Get all items
  private void getAllItems(RoutingContext context) {
    JsonArray itemsArray = new JsonArray();
    items.values().forEach(itemsArray::add);

    context.response()
      .putHeader("content-type", "application/json")
      .end(itemsArray.encode());
  }

  // READ - Get single item by ID
  private void getItem(RoutingContext context) {
    String id = context.pathParam("id");
    JsonObject item = items.get(id);

    if (item == null) {
      context.response()
        .setStatusCode(404)
        .putHeader("content-type", "application/json")
        .end(new JsonObject().put("error", "Item not found").encode());
      return;
    }

    context.response()
      .putHeader("content-type", "application/json")
      .end(item.encode());
  }

  // UPDATE - Update item by ID
  private void updateItem(RoutingContext context) {
    String id = context.pathParam("id");
    JsonObject body = context.body().asJsonObject();

    if (!items.containsKey(id)) {
      context.response()
        .setStatusCode(404)
        .putHeader("content-type", "application/json")
        .end(new JsonObject().put("error", "Item not found").encode());
      return;
    }

    JsonObject item = items.get(id);
    if (body.containsKey("name")) {
      item.put("name", body.getString("name"));
    }
    if (body.containsKey("description")) {
      item.put("description", body.getString("description"));
    }

    context.response()
      .putHeader("content-type", "application/json")
      .end(item.encode());
  }

  // DELETE - Delete item by ID
  private void deleteItem(RoutingContext context) {
    String id = context.pathParam("id");

    if (!items.containsKey(id)) {
      context.response()
        .setStatusCode(404)
        .putHeader("content-type", "application/json")
        .end(new JsonObject().put("error", "Item not found").encode());
      return;
    }

    items.remove(id);

    context.response()
      .setStatusCode(204)
      .end();
  }
}
