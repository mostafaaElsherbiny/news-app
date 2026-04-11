package com.example.config;

import com.example.exception.DatabaseException;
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

    public Future<Pool> initialize() {
        Promise<Pool> promise = Promise.promise();

        pool = createPool();

        initializeSchema()
            .onSuccess(v -> {
                System.out.println("Database initialized successfully");
                promise.complete(pool);
            })
            .onFailure(err -> {
                System.err.println("Failed to initialize database: " + err.getMessage());
                promise.fail(new DatabaseException("initializing database schema", err));
            });

        return promise.future();
    }

    private Pool createPool() {
        String host = config.getString("db.host", "localhost");
        String database = config.getString("db.database");
        String user = config.getString("db.user");
        String password = config.getString("db.password");

        if (database == null || database.isBlank()) {
            throw new DatabaseException("Database name is required in configuration");
        }
        if (user == null || user.isBlank()) {
            throw new DatabaseException("Database user is required in configuration");
        }

        PgConnectOptions connectOptions = new PgConnectOptions()
            .setPort(config.getInteger("db.port", 5432))
            .setHost(host)
            .setDatabase(database)
            .setUser(user)
            .setPassword(password != null ? password : "");

        PoolOptions poolOptions = new PoolOptions()
            .setMaxSize(config.getInteger("db.pool.size", 5));

        return PgBuilder
            .pool()
            .with(poolOptions)
            .connectingTo(connectOptions)
            .using(vertx)
            .build();
    }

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
                promise.fail(new DatabaseException("creating database schema", err));
            });

        return promise.future();
    }

    public Pool getPool() {
        return pool;
    }

    public Future<Void> close() {
        if (pool != null) {
            return pool.close();
        }
        return Future.succeededFuture();
    }
}
