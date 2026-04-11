package com.example.integration;

import com.example.MainVerticle;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;
import io.vertx.ext.web.codec.BodyCodec;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.concurrent.TimeUnit;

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
    private WebClient client;
    private static String deploymentId;

    @BeforeEach
    void setUp(Vertx vertx, VertxTestContext testContext) throws Exception {
        client = WebClient.create(vertx);

        // Configure the verticle with test database
        JsonObject config = new JsonObject()
            .put("http.port", TEST_PORT)
            .put("db.host", "localhost")
            .put("db.port", 5432)
            .put("db.database", "vertx_db")
            .put("db.user", "doadmin")
            .put("db.password", "");

        // Deploy the main verticle
        vertx.deployVerticle(new MainVerticle(),
            new io.vertx.core.DeploymentOptions().setConfig(config))
            .onComplete(testContext.succeeding(id -> {
                deploymentId = id;
                testContext.completeNow();
            }));

        // Wait for deployment
        testContext.awaitCompletion(10, TimeUnit.SECONDS);
    }

    @AfterEach
    void tearDown(Vertx vertx, VertxTestContext testContext) {
        if (client != null) {
            client.close();
        }
        if (deploymentId != null) {
            vertx.undeploy(deploymentId)
                .onComplete(testContext.succeedingThenComplete());
        } else {
            testContext.completeNow();
        }
    }

    @Test
    @Order(1)
    void shouldCreateItem(Vertx vertx, VertxTestContext testContext) {
        JsonObject requestBody = new JsonObject()
            .put("title", "Test Item")
            .put("description", "Test Description");

        client.post(TEST_PORT, "localhost", "/api/items")
            .as(BodyCodec.jsonObject())
            .sendJsonObject(requestBody)
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                assertThat(response.statusCode()).isEqualTo(201);

                JsonObject body = response.body();
                assertThat(body.getInteger("id")).isNotNull();
                assertThat(body.getString("title")).isEqualTo("Test Item");
                assertThat(body.getString("description")).isEqualTo("Test Description");
                assertThat(body.getString("created_at")).isNotNull();

                testContext.completeNow();
            })));
    }

    @Test
    @Order(2)
    void shouldRejectCreateItemWithBlankTitle(Vertx vertx, VertxTestContext testContext) {
        JsonObject requestBody = new JsonObject()
            .put("title", "  ")
            .put("description", "Test Description");

        client.post(TEST_PORT, "localhost", "/api/items")
            .as(BodyCodec.jsonObject())
            .sendJsonObject(requestBody)
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                assertThat(response.statusCode()).isEqualTo(400);

                JsonObject body = response.body();
                assertThat(body.getBoolean("success")).isFalse();
                assertThat(body.getString("message")).isNotNull();

                testContext.completeNow();
            })));
    }

    @Test
    @Order(3)
    void shouldGetAllItems(Vertx vertx, VertxTestContext testContext) {
        client.get(TEST_PORT, "localhost", "/api/items")
            .as(BodyCodec.jsonObject())
            .send()
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                assertThat(response.statusCode()).isEqualTo(200);

                JsonObject body = response.body();
                assertThat(body.getJsonArray("data")).isNotNull();
                assertThat(body.getJsonObject("meta").getInteger("total")).isNotNull();

                testContext.completeNow();
            })));
    }

    @Test
    @Order(4)
    void shouldGetItemById(Vertx vertx, VertxTestContext testContext) {
        // First create an item
        JsonObject item = new JsonObject()
            .put("title", "Item to Fetch")
            .put("description", "Fetch Description");

        client.post(TEST_PORT, "localhost", "/api/items")
            .as(BodyCodec.jsonObject())
            .sendJsonObject(item)
            .compose(createResponse -> {
                int itemId = createResponse.body().getInteger("id");

                // Then get it by ID
                return client.get(TEST_PORT, "localhost", "/api/items/" + itemId)
                    .as(BodyCodec.jsonObject())
                    .send();
            })
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                assertThat(response.statusCode()).isEqualTo(200);

                JsonObject body = response.body();
                assertThat(body.getString("title")).isEqualTo("Item to Fetch");
                assertThat(body.getString("description")).isEqualTo("Fetch Description");

                testContext.completeNow();
            })));
    }

    @Test
    @Order(5)
    void shouldReturn404ForNonExistentItem(Vertx vertx, VertxTestContext testContext) {
        client.get(TEST_PORT, "localhost", "/api/items/99999")
            .as(BodyCodec.jsonObject())
            .send()
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                assertThat(response.statusCode()).isEqualTo(404);

                JsonObject body = response.body();
                assertThat(body.getBoolean("success")).isFalse();
                assertThat(body.getString("error_code")).isEqualTo("NOT_FOUND");

                testContext.completeNow();
            })));
    }

    @Test
    @Order(6)
    void shouldUpdateItem(Vertx vertx, VertxTestContext testContext) {
        // First create an item
        JsonObject item = new JsonObject()
            .put("title", "Original Title")
            .put("description", "Original Description");

        client.post(TEST_PORT, "localhost", "/api/items")
            .as(BodyCodec.jsonObject())
            .sendJsonObject(item)
            .compose(createResponse -> {
                int itemId = createResponse.body().getInteger("id");

                JsonObject updateBody = new JsonObject()
                    .put("title", "Updated Title")
                    .put("description", "Updated Description");

                // Then update it
                return client.put(TEST_PORT, "localhost", "/api/items/" + itemId)
                    .as(BodyCodec.jsonObject())
                    .sendJsonObject(updateBody);
            })
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                assertThat(response.statusCode()).isEqualTo(200);

                JsonObject body = response.body();
                assertThat(body.getString("title")).isEqualTo("Updated Title");
                assertThat(body.getString("description")).isEqualTo("Updated Description");

                testContext.completeNow();
            })));
    }

    @Test
    @Order(7)
    void shouldUpdateItemPartially(Vertx vertx, VertxTestContext testContext) {
        // First create an item
        JsonObject item = new JsonObject()
            .put("title", "Original")
            .put("description", "Original Desc");

        client.post(TEST_PORT, "localhost", "/api/items")
            .as(BodyCodec.jsonObject())
            .sendJsonObject(item)
            .compose(createResponse -> {
                int itemId = createResponse.body().getInteger("id");

                JsonObject updateBody = new JsonObject()
                    .put("title", "Only Title Updated");

                // Update only title
                return client.put(TEST_PORT, "localhost", "/api/items/" + itemId)
                    .as(BodyCodec.jsonObject())
                    .sendJsonObject(updateBody);
            })
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                assertThat(response.statusCode()).isEqualTo(200);

                JsonObject body = response.body();
                assertThat(body.getString("title")).isEqualTo("Only Title Updated");
                assertThat(body.getString("description")).isEqualTo("Original Desc");

                testContext.completeNow();
            })));
    }

    @Test
    @Order(8)
    void shouldDeleteItem(Vertx vertx, VertxTestContext testContext) {
        // First create an item
        JsonObject item = new JsonObject()
            .put("title", "Item to Delete")
            .put("description", "Will be deleted");

        client.post(TEST_PORT, "localhost", "/api/items")
            .as(BodyCodec.jsonObject())
            .sendJsonObject(item)
            .compose(createResponse -> {
                int itemId = createResponse.body().getInteger("id");

                // Then delete it
                return client.delete(TEST_PORT, "localhost", "/api/items/" + itemId)
                    .as(BodyCodec.jsonObject())
                    .send();
            })
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                assertThat(response.statusCode()).isEqualTo(200);

                JsonObject body = response.body();
                assertThat(body.getBoolean("success")).isTrue();
                assertThat(body.getString("message")).contains("deleted");

                testContext.completeNow();
            })));
    }

    @Test
    @Order(9)
    void shouldGetItemsWithPagination(Vertx vertx, VertxTestContext testContext) {
        client.get(TEST_PORT, "localhost", "/api/items?page=1&per_page=5")
            .as(BodyCodec.jsonObject())
            .send()
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                assertThat(response.statusCode()).isEqualTo(200);

                JsonObject body = response.body();
                JsonArray data = body.getJsonArray("data");
                JsonObject meta = body.getJsonObject("meta");

                assertThat(data).isNotNull();
                assertThat(meta.getInteger("page")).isEqualTo(1);
                assertThat(meta.getInteger("per_page")).isEqualTo(5);
                assertThat(meta.getInteger("total")).isNotNull();

                testContext.completeNow();
            })));
    }

    @Test
    @Order(10)
    void shouldRejectInvalidId(Vertx vertx, VertxTestContext testContext) {
        client.get(TEST_PORT, "localhost", "/api/items/invalid")
            .as(BodyCodec.jsonObject())
            .send()
            .onComplete(testContext.succeeding(response -> testContext.verify(() -> {
                assertThat(response.statusCode()).isEqualTo(400);

                JsonObject body = response.body();
                assertThat(body.getBoolean("success")).isFalse();
                assertThat(body.getString("error_code")).isEqualTo("VALIDATION_FAILED");

                testContext.completeNow();
            })));
    }
}
