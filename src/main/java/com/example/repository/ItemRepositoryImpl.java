package com.example.repository;

import com.example.exception.DatabaseException;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonObject;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.Tuple;

import java.util.ArrayList;
import java.util.List;

public class ItemRepositoryImpl implements ItemRepository {

    private final Pool pool;

    public ItemRepositoryImpl(Pool pool) {
        this.pool = pool;
    }

    @Override
    public Future<JsonObject> create(String title, String description) {
        Promise<JsonObject> promise = Promise.promise();

        String sql = "INSERT INTO items (title, description) VALUES ($1, $2) " +
                     "RETURNING id, title, description, created_at";

        pool.preparedQuery(sql)
            .execute(Tuple.of(title, description))
            .onSuccess(rows -> {
                Row row = rows.iterator().next();
                JsonObject item = rowToJson(row);
                promise.complete(item);
            })
            .onFailure(err -> {
                System.err.println("Failed to create item: " + err.getMessage());
                promise.fail(new DatabaseException("creating item", err));
            });

        return promise.future();
    }

    @Override
    public Future<List<JsonObject>> findAll() {
        Promise<List<JsonObject>> promise = Promise.promise();

        String sql = "SELECT id, title, description, created_at FROM items ORDER BY created_at DESC";

        pool.query(sql)
            .execute()
            .onSuccess(rows -> {
                List<JsonObject> items = new ArrayList<>();
                rows.forEach(row -> items.add(rowToJson(row)));
                promise.complete(items);
            })
            .onFailure(err -> {
                System.err.println("Failed to fetch items: " + err.getMessage());
                promise.fail(new DatabaseException("fetching items", err));
            });

        return promise.future();
    }

    @Override
    public Future<JsonObject> findById(int id) {
        Promise<JsonObject> promise = Promise.promise();

        String sql = "SELECT id, title, description, created_at FROM items WHERE id = $1";

        pool.preparedQuery(sql)
            .execute(Tuple.of(id))
            .onSuccess(rows -> {
                if (rows.size() == 0) {
                    promise.complete(null);
                } else {
                    Row row = rows.iterator().next();
                    JsonObject item = rowToJson(row);
                    promise.complete(item);
                }
            })
            .onFailure(err -> {
                System.err.println("Failed to fetch item: " + err.getMessage());
                promise.fail(new DatabaseException("fetching item by id", err));
            });

        return promise.future();
    }

    @Override
    public Future<JsonObject> update(int id, String title, String description) {
        Promise<JsonObject> promise = Promise.promise();

        // Build dynamic update query
        StringBuilder sql = new StringBuilder("UPDATE items SET ");
        Tuple tuple = Tuple.tuple();
        int paramIndex = 1;

        if (title != null) {
            sql.append("title = $").append(paramIndex++);
            tuple.addString(title);
        }

        if (description != null) {
            if (paramIndex > 1) sql.append(", ");
            sql.append("description = $").append(paramIndex++);
            tuple.addString(description);
        }

        sql.append(" WHERE id = $").append(paramIndex);
        tuple.addInteger(id);
        sql.append(" RETURNING id, title, description, created_at");

        pool.preparedQuery(sql.toString())
            .execute(tuple)
            .onSuccess(rows -> {
                if (rows.size() == 0) {
                    promise.complete(null);
                } else {
                    Row row = rows.iterator().next();
                    JsonObject item = rowToJson(row);
                    promise.complete(item);
                }
            })
            .onFailure(err -> {
                System.err.println("Failed to update item: " + err.getMessage());
                promise.fail(new DatabaseException("updating item", err));
            });

        return promise.future();
    }

    @Override
    public Future<Boolean> delete(int id) {
        Promise<Boolean> promise = Promise.promise();

        String sql = "DELETE FROM items WHERE id = $1 RETURNING id";

        pool.preparedQuery(sql)
            .execute(Tuple.of(id))
            .onSuccess(rows -> {
                boolean deleted = rows.size() > 0;
                promise.complete(deleted);
            })
            .onFailure(err -> {
                System.err.println("Failed to delete item: " + err.getMessage());
                promise.fail(new DatabaseException("deleting item", err));
            });

        return promise.future();
    }

    @Override
    public Future<List<JsonObject>> findPaginated(int offset, int limit) {
        Promise<List<JsonObject>> promise = Promise.promise();

        String sql = "SELECT id, title, description, created_at FROM items " +
                     "ORDER BY created_at DESC LIMIT $1 OFFSET $2";

        pool.preparedQuery(sql)
            .execute(Tuple.of(limit, offset))
            .onSuccess(rows -> {
                List<JsonObject> items = new ArrayList<>();
                rows.forEach(row -> items.add(rowToJson(row)));
                promise.complete(items);
            })
            .onFailure(err -> {
                System.err.println("Failed to fetch paginated items: " + err.getMessage());
                promise.fail(new DatabaseException("fetching paginated items", err));
            });

        return promise.future();
    }

    @Override
    public Future<Integer> count() {
        Promise<Integer> promise = Promise.promise();

        String sql = "SELECT COUNT(*) as total FROM items";

        pool.query(sql)
            .execute()
            .onSuccess(rows -> {
                Row row = rows.iterator().next();
                Integer total = row.getInteger("total");
                promise.complete(total);
            })
            .onFailure(err -> {
                System.err.println("Failed to count items: " + err.getMessage());
                promise.fail(new DatabaseException("counting items", err));
            });

        return promise.future();
    }

    /**
     * Convert database row to JsonObject
     */
    private JsonObject rowToJson(Row row) {
        return new JsonObject()
            .put("id", row.getInteger("id"))
            .put("title", row.getString("title"))
            .put("description", row.getString("description"))
            .put("created_at", row.getLocalDateTime("created_at").toString());
    }
}
