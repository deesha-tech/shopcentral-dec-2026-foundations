package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.ShopCentralApplication;
import com.shopcentral.monolith.shared.http.HttpApi;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

/** Lab 6: the whole application answers its first request. Starts the real server on a free port. */
class ProjectApiTest {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static HttpApi api;

    @BeforeAll
    static void startShopCentral() throws Exception {
        api = ShopCentralApplication.start(0);
    }

    @AfterAll
    static void stopShopCentral() {
        api.close();
    }

    @Test
    void servesTheProjectSettings() throws Exception {
        HttpResponse<String> response = get("/api/project");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Content-Type")).hasValue("application/json");
        JsonNode body = JSON.readTree(response.body());
        assertThat(body.get("key").asString()).isEqualTo("shopcentral");
        assertThat(body.get("currencies").values()).extracting(JsonNode::asString).containsExactly("INR", "GBP", "EUR");
        assertThat(body.get("countries").values()).extracting(JsonNode::asString).contains("IN");
    }

    @Test
    void answersAnUnknownRouteWithAProblemDetail() throws Exception {
        HttpResponse<String> response = get("/api/nothing-here");

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.headers().firstValue("Content-Type")).hasValue("application/problem+json");
        JsonNode problem = JSON.readTree(response.body());
        assertThat(problem.get("status").asInt()).isEqualTo(404);
        assertThat(problem.get("type").asString()).isEqualTo("about:blank");
        assertThat(problem.get("code").asString()).isEqualTo("route-not-found");
        assertThat(problem.get("requestId").asString()).isNotBlank();
    }

    private static HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + api.port() + path)).GET().build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
