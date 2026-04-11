package com.example.integration;

import com.example.MainVerticle;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.HttpResponse;
import io.vertx.ext.web.client.WebClient;
import io.vertx.ext.web.codec.BodyCodec;
import io.vertx.junit5.VertxTestContext;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Reusable helper for integration tests across all handlers.
 * Provides common setup, HTTP client operations, and assertion utilities.
 */
public class IntegrationTestHelper {

    private final int port;
    private WebClient client;
    private String deploymentId;

    public IntegrationTestHelper(int port) {
        this.port = port;
    }

    /**
     * Deploy the main verticle with test configuration
     */
    public void deploy(Vertx vertx, VertxTestContext testContext) throws Exception {
        deploy(vertx, testContext, createDefaultConfig());
    }

    /**
     * Deploy with custom configuration
     */
    public void deploy(Vertx vertx, VertxTestContext testContext, JsonObject config) throws Exception {
        client = WebClient.create(vertx);

        vertx.deployVerticle(new MainVerticle(),
            new io.vertx.core.DeploymentOptions().setConfig(config))
            .onComplete(testContext.succeeding(id -> {
                deploymentId = id;
                testContext.completeNow();
            }));

        testContext.awaitCompletion(10, TimeUnit.SECONDS);
    }

    /**
     * Cleanup after test
     */
    public void cleanup(Vertx vertx, VertxTestContext testContext) {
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

    /**
     * Create default test configuration
     */
    public JsonObject createDefaultConfig() {
        return new JsonObject()
            .put("http.port", port)
            .put("db.host", "localhost")
            .put("db.port", 5432)
            .put("db.database", "vertx_db")
            .put("db.user", "doadmin")
            .put("db.password", "");
    }

    // ============== HTTP Request Helpers ==============

    /**
     * Make a GET request
     */
    public Future<HttpResponse<JsonObject>> get(String path) {
        return client.get(port, "localhost", path)
            .as(BodyCodec.jsonObject())
            .send();
    }

    /**
     * Make a POST request with JSON body
     */
    public Future<HttpResponse<JsonObject>> post(String path, JsonObject body) {
        return client.post(port, "localhost", path)
            .as(BodyCodec.jsonObject())
            .sendJsonObject(body);
    }

    /**
     * Make a PUT request with JSON body
     */
    public Future<HttpResponse<JsonObject>> put(String path, JsonObject body) {
        return client.put(port, "localhost", path)
            .as(BodyCodec.jsonObject())
            .sendJsonObject(body);
    }

    /**
     * Make a DELETE request
     */
    public Future<HttpResponse<JsonObject>> delete(String path) {
        return client.delete(port, "localhost", path)
            .as(BodyCodec.jsonObject())
            .send();
    }

    // ============== Response Assertion Helpers ==============

    /**
     * Assert successful response with expected status code
     */
    public void assertSuccess(HttpResponse<JsonObject> response, int expectedStatusCode) {
        assertThat(response.statusCode()).isEqualTo(expectedStatusCode);
    }

    /**
     * Assert error response with expected status code and error code
     */
    public void assertError(HttpResponse<JsonObject> response, int expectedStatusCode, String expectedErrorCode) {
        assertThat(response.statusCode()).isEqualTo(expectedStatusCode);
        JsonObject body = response.body();
        assertThat(body.getBoolean("success")).isFalse();
        if (expectedErrorCode != null) {
            assertThat(body.getString("error_code")).isEqualTo(expectedErrorCode);
        }
    }

    /**
     * Assert response contains expected fields
     */
    public void assertFieldEquals(JsonObject body, String field, Object expectedValue) {
        if (expectedValue instanceof String) {
            assertThat(body.getString(field)).isEqualTo(expectedValue);
        } else if (expectedValue instanceof Integer) {
            assertThat(body.getInteger(field)).isEqualTo(expectedValue);
        } else if (expectedValue instanceof Boolean) {
            assertThat(body.getBoolean(field)).isEqualTo(expectedValue);
        }
    }

    /**
     * Assert field is not null
     */
    public void assertFieldNotNull(JsonObject body, String field) {
        assertThat(body.getValue(field)).isNotNull();
    }

    /**
     * Assert pagination metadata
     */
    public void assertPaginationMeta(JsonObject meta, int expectedPage, int expectedPerPage) {
        assertThat(meta.getInteger("page")).isEqualTo(expectedPage);
        assertThat(meta.getInteger("per_page")).isEqualTo(expectedPerPage);
        assertThat(meta.getInteger("total")).isNotNull();
    }

    // ============== Test Data Helpers ==============

    /**
     * Create a test item and return the created response
     */
    public Future<HttpResponse<JsonObject>> createTestItem(String title, String description) {
        JsonObject item = new JsonObject()
            .put("title", title)
            .put("description", description);
        return post("/api/items", item);
    }

    /**
     * Create a test item and return its ID
     */
    public Future<Integer> createTestItemAndGetId(String title, String description) {
        return createTestItem(title, description)
            .map(response -> response.body().getInteger("id"));
    }

    // ============== Getters ==============

    public WebClient getClient() {
        return client;
    }

    public int getPort() {
        return port;
    }

    public String getDeploymentId() {
        return deploymentId;
    }
}
