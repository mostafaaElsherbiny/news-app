package com.example.service;

import com.example.config.DatabaseService;
import com.example.handler.ItemHandler;
import com.example.repository.ItemRepository;
import com.example.repository.ItemRepositoryImpl;
import com.example.router.ApiRouter;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.sqlclient.Pool;

public class ApplicationService {

    private final Vertx vertx;
    private final JsonObject config;

    private DatabaseService databaseService;
    private ItemRepository itemRepository;
    private ItemHandler itemHandler;
    private Router router;

    public ApplicationService(Vertx vertx, JsonObject config) {
        this.vertx = vertx;
        this.config = config;
    }

    /**
     * Initialize all application services
     * @return Future that completes when all services are ready
     */
    public Future<Void> start() {
        Promise<Void> promise = Promise.promise();

        // Initialize database service
        initializeDatabaseService()
            .compose(pool -> {
                // Initialize repository layer
                initializeRepository(pool);

                // Initialize handler layer
                initializeHandlers();

                // Initialize router
                initializeRouter();

                return Future.succeededFuture();
            })
            .onSuccess(v -> {
                System.out.println("All application services started successfully");
                promise.complete();
            })
            .onFailure(err -> {
                System.err.println("Failed to start application services: " + err.getMessage());
                promise.fail(err);
            });

        return promise.future();
    }

    /**
     * Initialize database service
     */
    private Future<Pool> initializeDatabaseService() {
        databaseService = new DatabaseService(vertx, config);
        return databaseService.initialize();
    }

    /**
     * Initialize repository layer
     */
    private void initializeRepository(Pool pool) {
        itemRepository = new ItemRepositoryImpl(pool);
        System.out.println("Repository layer initialized");
    }

    /**
     * Initialize handlers
     */
    private void initializeHandlers() {
        itemHandler = new ItemHandler(itemRepository);
        System.out.println("Handler layer initialized");
    }

    /**
     * Initialize router with all routes
     */
    private void initializeRouter() {
        ApiRouter apiRouter = new ApiRouter(vertx, itemHandler);
        router = apiRouter.createRouter();
        System.out.println("Router initialized");
    }

    /**
     * Get the configured router
     */
    public Router getRouter() {
        return router;
    }

    /**
     * Get the database service
     */
    public DatabaseService getDatabaseService() {
        return databaseService;
    }

    /**
     * Stop all services gracefully
     */
    public Future<Void> stop() {
        Promise<Void> promise = Promise.promise();

        if (databaseService != null) {
            databaseService.close()
                .onSuccess(v -> {
                    System.out.println("All services stopped successfully");
                    promise.complete();
                })
                .onFailure(promise::fail);
        } else {
            promise.complete();
        }

        return promise.future();
    }
}
