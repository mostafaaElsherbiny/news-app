package com.example.config;

import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.pgclient.PgBuilder;
import io.vertx.pgclient.PgConnectOptions;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.PoolOptions;

public class DatabaseService {

    private final Vertx vertx;
    private final JsonObject config;
    private Pool pool;

    public DatabaseService(Vertx vertx, JsonObject config) {
        this.vertx = vertx;
        this.config = config;
    }

    /**
     * Initialize database connection and schema
     * @return Future with the database pool
     */
    public Future<Pool> initialize() {
        Promise<Pool> promise = Promise.promise();

        try {
            // Create connection pool
            pool = createPool();

            // Initialize schema
            initializeSchema()
                .onSuccess(v -> {
                    System.out.println("Database initialized successfully");
                    promise.complete(pool);
                })
                .onFailure(err -> {
                    System.err.println("Failed to initialize database: " + err.getMessage());
                    promise.fail(err);
                });
        } catch (Exception e) {
            promise.fail(e);
        }

        return promise.future();
    }

    /**
     * Create database connection pool
     */
    private Pool createPool() {
        PgConnectOptions connectOptions = new PgConnectOptions()
            .setPort(config.getInteger("db.port", 5432))
            .setHost(config.getString("db.host", "localhost"))
            .setDatabase(config.getString("db.database", "glasshub"))
            .setUser(config.getString("db.user", "doadmin"))
            .setPassword(config.getString("db.password", ""));

        PoolOptions poolOptions = new PoolOptions()
            .setMaxSize(config.getInteger("db.pool.size", 5));

        return PgBuilder
            .pool()
            .with(poolOptions)
            .connectingTo(connectOptions)
            .using(vertx)
            .build();
    }

    /**
     * Initialize database schema (create tables)
     */
    private Future<Void> initializeSchema() {
        Promise<Void> promise = Promise.promise();

        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS items (
                id SERIAL PRIMARY KEY,
                title VARCHAR(255) NOT NULL,
                description TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        pool.query(createTableSQL)
            .execute()
            .onSuccess(rows -> {
                System.out.println("Items table created or already exists");
                promise.complete();
            })
            .onFailure(err -> {
                System.err.println("Failed to create items table: " + err.getMessage());
                promise.fail(err);
            });

        return promise.future();
    }

    /**
     * Get the database pool
     */
    public Pool getPool() {
        return pool;
    }

    /**
     * Close the database connection pool
     */
    public Future<Void> close() {
        if (pool != null) {
            return pool.close();
        }
        return Future.succeededFuture();
    }
}
