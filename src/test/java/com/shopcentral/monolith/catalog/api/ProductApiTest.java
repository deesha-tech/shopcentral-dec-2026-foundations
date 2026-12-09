package com.shopcentral.monolith.catalog.api;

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
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The catalogue from memory over HTTP (contract §3.1, §3.8, §3.9), each product with the price selected for the
 * shopper's price context (§15.1) and at most one product discount (§15.2).
 */
class ProductApiTest {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String IN_WEB = "locale=en-IN&priceCurrency=INR&priceCountry=IN&priceChannel=in-web";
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
    void servesOneProductInTheContractShape() throws Exception {
        HttpResponse<String> response = get("/api/products/wireless-earbuds?" + IN_WEB);

        assertThat(response.statusCode()).isEqualTo(200);
        JsonNode product = JSON.readTree(response.body());
        assertThat(fieldNames(product)).containsExactly("key", "name", "slug", "price", "originalPrice",
                "recurringPrice", "recurringOriginalPrice", "imageUrl", "description", "masterSku", "isBundle",
                "subscribable");
        assertThat(product.get("name").asString()).isEqualTo("Voltix Buds Wireless Earbuds");
        assertThat(product.get("price").get("currencyCode").asString()).isEqualTo("INR");
        assertThat(product.get("price").get("fractionDigits").asInt()).isEqualTo(2);
        assertThat(product.get("originalPrice").isNull()).isTrue();
        assertThat(product.get("recurringPrice").isNull()).isTrue();
        assertThat(product.get("imageUrl").asString()).isEqualTo(
                "https://placehold.co/800x800/222222/FFFFFF/png?text=Voltix%20Buds%20Wireless%20Earbuds%0ABlack");
        assertThat(product.get("masterSku").asString()).isEqualTo("EARBUDS-BLK");
        assertThat(product.get("isBundle").asBoolean()).isFalse();
    }

    @Test
    @Disabled("enable in Lab 2")
    void selectsThePriceForTheShoppersCountryAndChannel() throws Exception {
        assertThat(priceOf("/api/products/wireless-earbuds?priceCurrency=INR")).isEqualTo(299900);
        assertThat(priceOf("/api/products/wireless-earbuds?priceCurrency=INR&priceCountry=IN")).isEqualTo(289900);
        assertThat(priceOf("/api/products/wireless-earbuds?" + IN_WEB)).isEqualTo(279900);
    }

    @Test
    @Disabled("enable in Lab 2")
    void theCustomerGroupLeverSelectsTheMemberPrice() throws Exception {
        assertThat(priceOf("/api/products/wireless-earbuds?" + IN_WEB + "&priceCustomerGroup=vip")).isEqualTo(259900);
    }

    @Test
    @Disabled("enable in Lab 2")
    void aSubscribableProductHasARecurringPrice() throws Exception {
        JsonNode faceWash = JSON.readTree(get("/api/products/aloe-face-wash?" + IN_WEB).body());

        assertThat(faceWash.get("subscribable").asBoolean()).isTrue();
        assertThat(faceWash.get("recurringPrice").get("centAmount").asLong())
                .isLessThan(faceWash.get("price").get("centAmount").asLong());
    }

    @Test
    @Disabled("enable in Lab 3")
    void aProductDiscountShowsTheStruckThroughPrice() throws Exception {
        JsonNode saree = JSON.readTree(get("/api/products/silk-saree?" + IN_WEB).body());

        assertThat(saree.get("price").get("centAmount").asLong()).isEqualTo(764915);
        assertThat(saree.get("originalPrice").get("centAmount").asLong()).isEqualTo(899900);
    }

    @Test
    void pricesInTheStoresCurrencyOrTheOneAskedFor() throws Exception {
        JsonNode german = JSON.readTree(get("/api/products/cotton-kurta?store=shopcentral-de").body());
        JsonNode pounds = JSON.readTree(get("/api/products/cotton-kurta?priceCurrency=GBP").body());

        assertThat(german.get("price").get("currencyCode").asString()).isEqualTo("EUR");
        assertThat(german.get("price").get("centAmount").asLong()).isEqualTo(2700);
        assertThat(pounds.get("price").get("centAmount").asLong()).isEqualTo(2400);
    }

    @Test
    void resolvesTextInTheRequestedLocale() throws Exception {
        JsonNode hindi = JSON.readTree(get("/api/products/cotton-kurta?locale=hi-IN").body());
        JsonNode german = JSON.readTree(get("/api/products/cotton-kurta?store=shopcentral-de").body());

        assertThat(hindi.get("name").asString()).isEqualTo("सूती कुर्ता");
        assertThat(german.get("slug").asString()).isEqualTo("baumwoll-kurta");
    }

    @Test
    void listsTheFirstPageOfPublishedProductsNewestFirst() throws Exception {
        HttpResponse<String> response = get("/api/products?" + IN_WEB);

        assertThat(response.statusCode()).isEqualTo(200);
        JsonNode page = JSON.readTree(response.body());
        assertThat(page.get("products").size()).isEqualTo(24);
        assertThat(page.get("total").asLong()).isEqualTo(39);
        assertThat(page.get("offset").asInt()).isZero();
        assertThat(page.get("limit").asInt()).isEqualTo(24);
        assertThat(page.get("products").get(0).get("key").asString()).isEqualTo("steel-water-bottle");
    }

    @Test
    void aStoreListsOnlyWhatItSells() throws Exception {
        assertThat(JSON.readTree(get("/api/products?store=shopcentral-in").body()).get("total").asLong())
                .isEqualTo(38);
        assertThat(JSON.readTree(get("/api/products?store=shopcentral-de").body()).get("total").asLong())
                .isEqualTo(33);
    }

    @ParameterizedTest(name = "{0} is 404")
    @CsvSource({"monsoon-raincoat", "festive-lantern-2025", "cotton-kurta-xl"})
    void hidesUnknownDraftAndArchivedProducts(String key) throws Exception {
        HttpResponse<String> response = get("/api/products/" + key);

        assertThat(response.statusCode()).isEqualTo(404);
        JsonNode problem = JSON.readTree(response.body());
        assertThat(problem.get("detail").asString()).isEqualTo("No published product with key '" + key + "'.");
        assertThat(problem.get("instance").asString()).isEqualTo("/api/products/" + key);
    }

    @ParameterizedTest(name = "{0} is 422")
    @CsvSource(delimiter = '|', value = {
            "/api/products?priceCurrency=USD      | Currency 'USD' is not one of [INR, GBP, EUR].",
            "/api/products?store=shopcentral-mars | No store with key 'shopcentral-mars'."
    })
    void refusesAnUnknownStoreOrCurrency(String path, String detail) throws Exception {
        HttpResponse<String> response = get(path);

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(JSON.readTree(response.body()).get("detail").asString()).isEqualTo(detail);
    }

    private static long priceOf(String path) throws Exception {
        return JSON.readTree(get(path).body()).get("price").get("centAmount").asLong();
    }

    private static List<String> fieldNames(JsonNode node) {
        List<String> names = new ArrayList<>();
        for (String name : node.propertyNames()) {
            names.add(name);
        }
        return names;
    }

    private static HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + api.port() + path)).GET().build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
