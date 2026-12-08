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

/** Lab 6: the seeded stores, over HTTP, in the bff-java shape. */
class StoreApiTest {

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
    void listsTheThreeSeededStores() throws Exception {
        HttpResponse<String> response = get("/api/stores");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(JSON.readTree(response.body()).values()).extracting(store -> store.get("key").asString())
                .containsExactly("shopcentral-in", "shopcentral-uk", "shopcentral-de");
    }

    @Test
    void servesOneStoreWithItsNameInItsDefaultLanguage() throws Exception {
        HttpResponse<String> response = get("/api/stores/shopcentral-de");

        assertThat(response.statusCode()).isEqualTo(200);
        JsonNode store = JSON.readTree(response.body());
        assertThat(store.get("name").asString()).isEqualTo("ShopCentral Deutschland");
        assertThat(store.get("languages").values()).extracting(JsonNode::asString).containsExactly("de-DE", "en-GB");
        assertThat(store.get("countries").values()).extracting(JsonNode::asString).containsExactly("DE");
        assertThat(store.get("channelKeys").values()).extracting(JsonNode::asString).contains("de-web");
    }

    @Test
    void answersAnUnknownStoreWithA404ProblemDetail() throws Exception {
        HttpResponse<String> response = get("/api/stores/shopcentral-mars");

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.headers().firstValue("Content-Type")).hasValue("application/problem+json");
        JsonNode problem = JSON.readTree(response.body());
        assertThat(problem.get("detail").asString()).isEqualTo("No store with key 'shopcentral-mars'.");
        assertThat(problem.get("code").asString()).isEqualTo("store-not-found");
        assertThat(problem.get("type").asString()).isEqualTo("https://shopcentral.test/problems/store-not-found");
    }

    private static HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + api.port() + path)).GET().build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
