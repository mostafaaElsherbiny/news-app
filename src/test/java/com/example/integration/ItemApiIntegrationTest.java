package com.example.integration;

import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests that test the full HTTP API with real database.
 * No mocking - tests actual request/response flow.
 *
 * Prerequisites: PostgreSQL must be running on localhost:5432
 * with a database named 'vertx_db' (or configure your database in config.json)
 */
@ExtendWith(VertxExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ItemApiIntegrationTest {

    private static final int TEST_PORT = 8889;
    private IntegrationTestHelper helper;

    @BeforeEach
    void setUp(Vertx vertx, VertxTestContext testContext) throws Exception {
        helper = new IntegrationTestHelper(TEST_PORT);
        helper.deploy(vertx, testContext);
    }

    @AfterEach
    void tearDown(Vertx vertx, VertxTestContext testContext) {
        helper.cleanup(vertx, testContext);
    }

    @Test
    @Order(1)
    void shouldCreateItem(Vertx vertx, VertxTestContext testContext) {
        JsonObject requestBody = new JsonObject()
            .put("title", "Test Item")
            .put("description", "Test Description");

        helper.post("/api/items", requestBody)
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                helper.assertSuccess(response, 201);

                JsonObject body = response.body();
                helper.assertFieldNotNull(body, "id");
                helper.assertFieldEquals(body, "title", "Test Item");
                helper.assertFieldEquals(body, "description", "Test Description");
                helper.assertFieldNotNull(body, "created_at");

                testContext.completeNow();
            })));
    }

    @Test
    @Order(2)
    void shouldRejectCreateItemWithBlankTitle(Vertx vertx, VertxTestContext testContext) {
        JsonObject requestBody = new JsonObject()
            .put("title", "  ")
            .put("description", "Test Description");

        helper.post("/api/items", requestBody)
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                helper.assertError(response, 400, null);
                helper.assertFieldNotNull(response.body(), "message");

                testContext.completeNow();
            })));
    }

    @Test
    @Order(3)
    void shouldGetAllItems(Vertx vertx, VertxTestContext testContext) {
        helper.get("/api/items")
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                helper.assertSuccess(response, 200);

                JsonObject body = response.body();
                helper.assertFieldNotNull(body, "data");
                helper.assertFieldNotNull(body.getJsonObject("meta"), "total");

                testContext.completeNow();
            })));
    }

    @Test
    @Order(4)
    void shouldGetItemById(Vertx vertx, VertxTestContext testContext) {
        helper.createTestItem("Item to Fetch", "Fetch Description")
            .compose(createResponse -> {
                int itemId = createResponse.body().getInteger("id");
                return helper.get("/api/items/" + itemId);
            })
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                helper.assertSuccess(response, 200);

                JsonObject body = response.body();
                helper.assertFieldEquals(body, "title", "Item to Fetch");
                helper.assertFieldEquals(body, "description", "Fetch Description");

                testContext.completeNow();
            })));
    }

    @Test
    @Order(5)
    void shouldReturn404ForNonExistentItem(Vertx vertx, VertxTestContext testContext) {
        helper.get("/api/items/99999")
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                helper.assertError(response, 404, "NOT_FOUND");
                testContext.completeNow();
            })));
    }

    @Test
    @Order(6)
    void shouldUpdateItem(Vertx vertx, VertxTestContext testContext) {
        helper.createTestItem("Original Title", "Original Description")
            .compose(createResponse -> {
                int itemId = createResponse.body().getInteger("id");

                JsonObject updateBody = new JsonObject()
                    .put("title", "Updated Title")
                    .put("description", "Updated Description");

                return helper.put("/api/items/" + itemId, updateBody);
            })
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                helper.assertSuccess(response, 200);

                JsonObject body = response.body();
                helper.assertFieldEquals(body, "title", "Updated Title");
                helper.assertFieldEquals(body, "description", "Updated Description");

                testContext.completeNow();
            })));
    }

    @Test
    @Order(7)
    void shouldUpdateItemPartially(Vertx vertx, VertxTestContext testContext) {
        helper.createTestItem("Original", "Original Desc")
            .compose(createResponse -> {
                int itemId = createResponse.body().getInteger("id");

                JsonObject updateBody = new JsonObject()
                    .put("title", "Only Title Updated");

                return helper.put("/api/items/" + itemId, updateBody);
            })
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                helper.assertSuccess(response, 200);

                JsonObject body = response.body();
                helper.assertFieldEquals(body, "title", "Only Title Updated");
                helper.assertFieldEquals(body, "description", "Original Desc");

                testContext.completeNow();
            })));
    }

    @Test
    @Order(8)
    void shouldDeleteItem(Vertx vertx, VertxTestContext testContext) {
        helper.createTestItem("Item to Delete", "Will be deleted")
            .compose(createResponse -> {
                int itemId = createResponse.body().getInteger("id");
                return helper.delete("/api/items/" + itemId);
            })
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                helper.assertSuccess(response, 200);

                JsonObject body = response.body();
                helper.assertFieldEquals(body, "success", true);
                assertThat(body.getString("message")).contains("deleted");

                testContext.completeNow();
            })));
    }

    @Test
    @Order(9)
    void shouldGetItemsWithPagination(Vertx vertx, VertxTestContext testContext) {
        helper.get("/api/items?page=1&per_page=5")
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                helper.assertSuccess(response, 200);

                JsonObject body = response.body();
                JsonObject meta = body.getJsonObject("meta");

                helper.assertFieldNotNull(body, "data");
                helper.assertPaginationMeta(meta, 1, 5);

                testContext.completeNow();
            })));
    }

    @Test
    @Order(10)
    void shouldRejectInvalidId(Vertx vertx, VertxTestContext testContext) {
        helper.get("/api/items/invalid")
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                helper.assertError(response, 400, "VALIDATION_FAILED");
                testContext.completeNow();
            })));
    }
}
