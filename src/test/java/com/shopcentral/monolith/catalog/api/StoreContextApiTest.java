package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.ShopCentralApplication;
import com.shopcentral.monolith.shared.http.HttpApi;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

/** Lab 1: the store context, built from the store and its channels, in the contract's shape (§3.5). */
@Disabled("enable in Lab 1")
class StoreContextApiTest {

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
    void describesTheRequestedStoreWithItsChannels() throws Exception {
        HttpResponse<String> response = get("/api/store-context?store=shopcentral-de");

        assertThat(response.statusCode()).isEqualTo(200);
        JsonNode body = JSON.readTree(response.body());
        assertThat(body.get("activeStoreKey").asString()).isEqualTo("shopcentral-de");
        assertThat(body.get("activeStoreName").asString()).isEqualTo("ShopCentral Deutschland");
        assertThat(strings(body.get("availableStoreKeys")))
                .containsExactly("shopcentral-in", "shopcentral-uk", "shopcentral-de");
        assertThat(strings(body.get("languages"))).containsExactly("de-DE", "en-GB");
        assertThat(strings(body.get("countries"))).containsExactly("DE");
        assertThat(strings(body.get("distributionChannelKeys"))).containsExactly("de-web");
        assertThat(body.get("currency").asString()).isEqualTo("EUR");
        assertThat(body.get("timeZone").asString()).isEqualTo("Europe/Berlin");
        assertThat(strings(body.get("supplyChannelKeys"))).containsExactly("de-berlin-dc", "de-berlin-store");
    }

    @Test
    void listsWarehouseThenPickupStoresInSeedOrder() throws Exception {
        JsonNode body = JSON.readTree(get("/api/store-context?store=shopcentral-in").body());

        assertThat(strings(body.get("supplyChannelKeys")))
                .containsExactly("in-mumbai-dc", "in-mumbai-store", "in-bengaluru-store");
    }

    @Test
    void fallsBackToTheDefaultStoreInsteadOfFailing() throws Exception {
        HttpResponse<String> absent = get("/api/store-context");
        HttpResponse<String> unknown = get("/api/store-context?store=shopcentral-mars");

        assertThat(absent.statusCode()).isEqualTo(200);
        assertThat(unknown.statusCode()).isEqualTo(200);
        assertThat(JSON.readTree(absent.body()).get("activeStoreKey").asString()).isEqualTo("shopcentral-in");
        assertThat(JSON.readTree(unknown.body()).get("activeStoreKey").asString()).isEqualTo("shopcentral-in");
    }

    private static java.util.List<String> strings(JsonNode array) {
        java.util.List<String> values = new java.util.ArrayList<>();
        for (JsonNode node : array.values()) {
            values.add(node.asString());
        }
        return values;
    }

    private static HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + api.port() + path)).GET().build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
