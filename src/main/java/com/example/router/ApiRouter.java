package com.example.router;

import com.example.handler.GlobalErrorHandler;
import com.example.handler.ItemHandler;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.CorsHandler;

public class ApiRouter {

    private final Vertx vertx;
    private final ItemHandler itemHandler;

    public ApiRouter(Vertx vertx, ItemHandler itemHandler) {
        this.vertx = vertx;
        this.itemHandler = itemHandler;
    }

    /**
     * Create and configure the main router with all routes
     */
    public Router createRouter() {
        Router router = Router.router(vertx);

        // Apply global handlers
        applyGlobalHandlers(router);

        // Register routes
        registerHealthRoutes(router);
        registerItemRoutes(router);

        return router;
    }

    /**
     * Apply global handlers (CORS, body parsing)
     */
    private void applyGlobalHandlers(Router router) {
        // Enable CORS
        router.route().handler(CorsHandler.create()
            .allowedMethod(io.vertx.core.http.HttpMethod.GET)
            .allowedMethod(io.vertx.core.http.HttpMethod.POST)
            .allowedMethod(io.vertx.core.http.HttpMethod.PUT)
            .allowedMethod(io.vertx.core.http.HttpMethod.DELETE)
            .allowedHeader("Content-Type")
            .allowedHeader("Authorization"));

        // Enable body handler for POST/PUT requests
        router.route().handler(BodyHandler.create());

        // Register global error handler - catches all exceptions
        router.errorHandler(400, GlobalErrorHandler::handle);
        router.errorHandler(404, GlobalErrorHandler::handle);
        router.errorHandler(500, GlobalErrorHandler::handle);
    }

    /**
     * Register health check routes
     */
    private void registerHealthRoutes(Router router) {
        router.get("/").handler(ctx -> {
            ctx.response()
                .putHeader("content-type", "application/json")
                .end("{\"status\":\"running\",\"message\":\"Vert.x CRUD API with PostgreSQL\"}");
        });

        router.get("/health").handler(ctx -> {
            ctx.response()
                .putHeader("content-type", "application/json")
                .end("{\"status\":\"healthy\"}");
        });
    }

    /**
     * Register item CRUD routes
     */
    private void registerItemRoutes(Router router) {
        String basePath = "/api/items";

        // Create
        router.post(basePath).handler(itemHandler::createItem);

        // Read all
        router.get(basePath).handler(itemHandler::getAllItems);

        // Read one
        router.get(basePath + "/:id").handler(itemHandler::getItemById);

        // Update
        router.put(basePath + "/:id").handler(itemHandler::updateItem);

        // Delete
        router.delete(basePath + "/:id").handler(itemHandler::deleteItem);
    }
}
