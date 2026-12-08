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
 * The CJ-03 routes over HTTP: the paged and sorted catalogue, categories, by-slug, variants and bundles
 * (contract §3.6 to §3.12), priced at base prices.
 */
@Disabled("enable in Lab 6")
class CatalogApiTest {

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
    void pagesNewestFirstByDefault() throws Exception {
        JsonNode page = json("/api/products?store=shopcentral-in&" + IN_WEB + "&size=3");

        assertThat(keys(page.get("products"))).containsExactly("steel-water-bottle", "cricket-bat", "yoga-mat");
        assertThat(page.get("total").asLong()).isEqualTo(38);
        assertThat(page.get("offset").asInt()).isZero();
        assertThat(page.get("limit").asInt()).isEqualTo(3);
    }

    @Test
    void theSecondPageStartsAtItsOffsetAndAPagePastTheEndIsEmpty() throws Exception {
        JsonNode second = json("/api/products?store=shopcentral-in&size=3&page=1");
        JsonNode past = json("/api/products?page=9");

        assertThat(second.get("offset").asInt()).isEqualTo(3);
        assertThat(keys(second.get("products"))).hasSize(3).doesNotContain("steel-water-bottle");
        assertThat(past.get("products").size()).isZero();
        assertThat(past.get("total").asLong()).isEqualTo(39);
    }

    @Test
    void sortsByPriceWithUnpricedProductsLast() throws Exception {
        JsonNode up = json("/api/products?" + IN_WEB + "&sort=price,asc&size=100").get("products");
        JsonNode down = json("/api/products?" + IN_WEB + "&sort=price%20desc&size=100").get("products");
        List<Long> descending = prices(down);

        assertThat(prices(up)).isSorted();
        assertThat(descending).isSortedAccordingTo((a, b) -> Long.compare(b, a));
        // der-lange-sommer is sold only in Germany and has no INR price: last in both directions
        assertThat(up.get(up.size() - 1).get("key").asString()).isEqualTo("der-lange-sommer");
        assertThat(down.get(down.size() - 1).get("key").asString()).isEqualTo("der-lange-sommer");
    }

    @Test
    void sortsByNameInTheLocale() throws Exception {
        List<String> names = new ArrayList<>();
        for (JsonNode product : json("/api/products?sort=name.en&size=5").get("products")) {
            names.add(product.get("name").asString());
        }

        assertThat(names).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER);
    }

    @Test
    void filtersByACategoryAndItsSubtree() throws Exception {
        JsonNode fashion = json("/api/products?category=fashion&size=100");

        assertThat(keys(fashion.get("products"))).contains("cotton-kurta", "silk-saree", "running-shoes")
                .doesNotContain("wireless-earbuds");
    }

    @ParameterizedTest(name = "{0} is {1}")
    @CsvSource(delimiter = '|', value = {
            "/api/products?size=0                    | 422 | size is 1 to 100, not 0.",
            "/api/products?size=101                  | 422 | size is 1 to 100, not 101.",
            "/api/products?page=-1                   | 422 | page is 0 or more, not -1.",
            "/api/products?page=two                  | 400 | Query parameter 'page' must be a whole number, not 'two'.",
            "/api/products?sort=popularity           | 422 | Cannot sort by 'popularity'. Sort by price, name, createdAt or relevance, optionally followed by ,asc or ,desc.",
            "/api/products?category=garden           | 422 | No category with key 'garden'.",
            "/api/categories/garden/products         | 404 | No category with key 'garden'.",
            "/api/products/by-slug/kurta-xyz         | 404 | No product found for slug 'kurta-xyz'.",
            "/api/products/monsoon-raincoat/variants | 404 | No published product with key 'monsoon-raincoat'.",
            "/api/products/unicorn/bundle            | 404 | No published product with key 'unicorn'."
    })
    void answersInvalidQueriesWithProblemDetails(String path, int status, String detail) throws Exception {
        HttpResponse<String> response = get(path);

        assertThat(response.statusCode()).isEqualTo(status);
        assertThat(response.headers().firstValue("Content-Type")).hasValue("application/problem+json");
        assertThat(JSON.readTree(response.body()).get("detail").asString()).isEqualTo(detail);
    }

    @Test
    void anInStoreReadServesWhatTheStoreSells() throws Exception {
        assertThat(get("/api/products/der-lange-sommer?store=shopcentral-de").statusCode()).isEqualTo(200);
        assertThat(JSON.readTree(get("/api/products/der-lange-sommer?store=shopcentral-in").body())
                .get("detail").asString())
                .isEqualTo("Product 'der-lange-sommer' is not sold in store 'shopcentral-in'.");
    }

    @Test
    void resolvesASlugFromAnyLanguageToTheCanonicalSlugOfTheLocale() throws Exception {
        JsonNode kurta = json("/api/products/by-slug/baumwoll-kurta?locale=en-IN");
        JsonNode german = json("/api/products/by-slug/baumwoll-kurta?locale=de-DE");

        assertThat(kurta.get("key").asString()).isEqualTo("cotton-kurta");
        assertThat(kurta.get("slug").asString()).isEqualTo("cotton-kurta");
        assertThat(german.get("name").asString()).isEqualTo("Baumwoll-Kurta");
        assertThat(JSON.readTree(get("/api/products/by-slug/kurta-xyz").body()).get("detail").asString())
                .isEqualTo("No product found for slug 'kurta-xyz'.");
    }

    @Test
    void servesTheVariantMatrixWithLocalisedAxes() throws Exception {
        JsonNode matrix = json("/api/products/cotton-kurta/variants?" + IN_WEB);

        assertThat(matrix.get("defaultSku").asString()).isEqualTo("KURTA-COT-IND-S");
        assertThat(matrix.get("axes").get(0).get("name").asString()).isEqualTo("Colour");
        assertThat(strings(matrix.get("axes").get(0).get("options"))).containsExactly("Indigo", "White");
        assertThat(strings(matrix.get("axes").get(1).get("options"))).containsExactly("S", "M", "L");
        assertThat(matrix.get("variants").size()).isEqualTo(5);
        JsonNode whiteM = matrix.get("variants").get(3);
        assertThat(whiteM.get("sku").asString()).isEqualTo("KURTA-COT-WHT-M");
        assertThat(whiteM.get("selections").get("Colour").asString()).isEqualTo("White");
        assertThat(whiteM.get("price").get("centAmount").asLong()).isEqualTo(149900);
        assertThat(whiteM.get("available").isNull()).isTrue();

        JsonNode hindi = json("/api/products/cotton-kurta/variants?locale=hi-IN");
        assertThat(hindi.get("axes").get(0).get("name").asString()).isEqualTo("रंग");
    }

    @Test
    void aSingleVariantProductHasNoAxes() throws Exception {
        JsonNode charger = json("/api/products/usb-c-charger/variants");

        assertThat(charger.get("axes").size()).isZero();
        assertThat(charger.get("variants").size()).isEqualTo(1);
    }

    @Test
    void rollsUpABundle() throws Exception {
        JsonNode bundle = json("/api/products/chai-lovers-bundle/bundle?" + IN_WEB);

        assertThat(bundle.get("isBundle").asBoolean()).isTrue();
        assertThat(bundle.get("savings").get("centAmount").asLong()).isEqualTo(10000);
        assertThat(bundle.get("totalPrice").get("centAmount").asLong())
                .isEqualTo(bundle.get("componentsTotal").get("centAmount").asLong() - 10000);
        JsonNode masala = bundle.get("components").get(1);
        assertThat(masala.get("key").asString()).isEqualTo("masala-chai");
        assertThat(masala.get("sku").asString()).isEqualTo("TEA-MASALA-250G");
        assertThat(masala.get("quantity").asInt()).isEqualTo(2);
        // base prices: ₹449 + 2 × ₹299 = ₹1,047, less the ₹100 saving
        assertThat(bundle.get("componentsTotal").get("centAmount").asLong()).isEqualTo(104700);
        assertThat(bundle.get("totalPrice").get("centAmount").asLong()).isEqualTo(94700);

        JsonNode card = json("/api/products/chai-lovers-bundle?" + IN_WEB);
        assertThat(card.get("price")).isEqualTo(bundle.get("totalPrice"));
        assertThat(card.get("originalPrice")).isEqualTo(bundle.get("componentsTotal"));
    }

    @Test
    void anOrdinaryProductHasAnEmptyBundle() throws Exception {
        JsonNode kurta = json("/api/products/cotton-kurta/bundle");

        assertThat(kurta.get("isBundle").asBoolean()).isFalse();
        assertThat(kurta.get("components").size()).isZero();
        assertThat(kurta.get("totalPrice").isNull()).isTrue();
    }

    @Test
    void servesTheCategoryTreeInTheLocale() throws Exception {
        JsonNode roots = json("/api/categories?locale=de-DE");

        assertThat(roots.size()).isEqualTo(8);
        JsonNode home = roots.get(2);
        assertThat(home.get("name").asString()).isEqualTo("Haus & Küche");
        assertThat(home.get("slug").asString()).isEqualTo("haus-kueche");
        assertThat(keys(home.get("children"))).containsExactly("cookware", "kitchen-appliances", "bedding",
                "home-decor");
        assertThat(home.get("children").get(0).get("children").size()).isZero();
    }

    @Test
    void aCategoryListingCoversTheSubtreeAndListsEachProductOnce() throws Exception {
        JsonNode fashion = json("/api/categories/fashion/products?size=100");
        JsonNode home = json("/api/categories/home-kitchen/products?size=100");

        assertThat(keys(fashion.get("products"))).contains("cotton-kurta");
        List<String> homeKeys = keys(home.get("products"));
        assertThat(homeKeys).doesNotHaveDuplicates().contains("cushion-cover-set");
        assertThat(home.get("total").asLong()).isEqualTo(homeKeys.size());
    }

    private static List<String> keys(JsonNode array) {
        List<String> keys = new ArrayList<>();
        for (JsonNode node : array) {
            keys.add(node.get("key").asString());
        }
        return keys;
    }

    private static List<String> strings(JsonNode array) {
        List<String> values = new ArrayList<>();
        for (JsonNode node : array) {
            values.add(node.asString());
        }
        return values;
    }

    private static List<Long> prices(JsonNode products) {
        List<Long> prices = new ArrayList<>();
        for (JsonNode product : products) {
            if (!product.get("price").isNull()) {
                prices.add(product.get("price").get("centAmount").asLong());
            }
        }
        return prices;
    }

    private static JsonNode json(String path) throws Exception {
        HttpResponse<String> response = get(path);
        assertThat(response.statusCode()).as("%s: %s", path, response.body()).isEqualTo(200);
        return JSON.readTree(response.body());
    }

    private static HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + api.port() + path)).GET().build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
