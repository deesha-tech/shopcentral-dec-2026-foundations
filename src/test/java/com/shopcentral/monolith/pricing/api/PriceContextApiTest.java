package com.shopcentral.monolith.pricing.api;

import com.shopcentral.monolith.ShopCentralApplication;
import com.shopcentral.monolith.shared.http.HttpApi;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

/** Lab 2: the price context a shopper's prices are selected in (contract §4.1), and its 422s (§1.4). */
@Disabled("enable in Lab 2")
class PriceContextApiTest {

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
    void takesCurrencyCountryAndChannelFromTheStore() throws Exception {
        HttpResponse<String> response = get("/api/price-context?store=shopcentral-in");

        assertThat(response.statusCode()).isEqualTo(200);
        JsonNode body = JSON.readTree(response.body());
        assertThat(body.get("currency").asString()).isEqualTo("INR");
        assertThat(body.get("country").asString()).isEqualTo("IN");
        assertThat(body.get("channel").asString()).isEqualTo("in-web");
        assertThat(body.get("customerGroupId").isNull()).isTrue();
        assertThat(body.get("customerGroupKey").isNull()).isTrue();
        assertThat(body.get("signedIn").asBoolean()).isFalse();
        assertThat(body.get("storeKey").asString()).isEqualTo("shopcentral-in");
    }

    @Test
    void withoutAStoreHasTheDefaultCurrencyAndNoScopes() throws Exception {
        JsonNode body = JSON.readTree(get("/api/price-context").body());

        assertThat(body.get("currency").asString()).isEqualTo("INR");
        assertThat(body.get("country").isNull()).isTrue();
        assertThat(body.get("channel").isNull()).isTrue();
        assertThat(body.get("storeKey").isNull()).isTrue();
    }

    @Test
    void explicitParametersWinOverTheStoreDefaults() throws Exception {
        JsonNode body = JSON.readTree(
                get("/api/price-context?store=shopcentral-uk&priceCurrency=EUR&priceCountry=DE&priceChannel=de-web")
                        .body());

        assertThat(body.get("currency").asString()).isEqualTo("EUR");
        assertThat(body.get("country").asString()).isEqualTo("DE");
        assertThat(body.get("channel").asString()).isEqualTo("de-web");
        assertThat(body.get("storeKey").asString()).isEqualTo("shopcentral-uk");
    }

    @ParameterizedTest(name = "{0} is 422 {1}")
    @CsvSource({
            "store=shopcentral-mars,     unknown-store",
            "priceCurrency=USD,          unsupported-currency",
            "priceCountry=US,            unsupported-country",
            "priceChannel=mars-web,      unknown-channel",
            "priceChannel=in-mumbai-dc,  unknown-channel"
    })
    void refusesAnInvalidContextWithAProblemDetail(String query, String code) throws Exception {
        HttpResponse<String> response = get("/api/price-context?" + query);

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.headers().firstValue("Content-Type")).hasValue("application/problem+json");
        JsonNode problem = JSON.readTree(response.body());
        assertThat(problem.get("code").asString()).isEqualTo(code);
        assertThat(problem.get("type").asString()).isEqualTo("https://shopcentral.test/problems/" + code);
        assertThat(problem.get("instance").asString()).isEqualTo("/api/price-context");
        assertThat(problem.get("requestId").asString())
                .isEqualTo(response.headers().firstValue("X-Request-Id").orElseThrow());
    }

    private static HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + api.port() + path)).GET().build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
