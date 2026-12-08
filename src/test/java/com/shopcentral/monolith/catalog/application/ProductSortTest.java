package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.catalog.domain.Variant;
import com.shopcentral.monolith.pricing.application.ProductPrice;
import com.shopcentral.monolith.shared.domain.LocalizedString;
import com.shopcentral.monolith.shared.domain.Money;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Lab 5: Comparable for the natural order, Comparator.comparing().thenComparing() for every other one. */
@Disabled("enable in Lab 5")
class ProductSortTest {

    private static final ListedProduct TAWA = listed("cast-iron-tawa", "Cast-Iron Tawa", "2026-07-20", "1299");
    private static final ListedProduct BAT = listed("cricket-bat", "Cricket Bat", "2026-10-27", "6999");
    private static final ListedProduct BOTTLE = listed("steel-water-bottle", "steel bottle", "2026-10-28", "899");
    private static final ListedProduct BUNDLE = listed("chai-lovers-bundle", "Chai Lovers", "2026-10-02", null);
    private static final ListedProduct TWIN = listed("aaa-twin", "Twin", "2026-10-28", "899");

    @ParameterizedTest(name = "{0} sorts by {1}, descending {2}")
    @CsvSource(delimiter = '|', value = {
            "price,asc       | PRICE      | false",
            "price desc      | PRICE      | true",
            "price,DESC      | PRICE      | true",
            "name.en         | NAME       | false",
            "name.de-DE,desc | NAME       | true",
            "createdAt       | CREATED_AT | false",
            "relevance       | RELEVANCE  | false"
    })
    void parsesTheSpringFormAndTheStorefrontForm(String sort, ProductSort.Field field, boolean descending) {
        assertThat(ProductSort.parse(sort)).isEqualTo(new ProductSort(field, descending));
    }

    @Test
    void defaultsToNewestFirst() {
        assertThat(ProductSort.parse(null)).isEqualTo(new ProductSort(ProductSort.Field.CREATED_AT, true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"popularity", "price,up", "Price", "price,asc,extra"})
    void refusesAnythingElse(String sort) {
        assertThatThrownBy(() -> ProductSort.parse(sort)).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cannot sort by '" + sort + "'");
    }

    @Test
    void sortsByPriceWithUnpricedProductsLastInBothDirections() {
        assertThat(sorted("price,asc")).containsExactly("aaa-twin", "steel-water-bottle", "cast-iron-tawa",
                "cricket-bat", "chai-lovers-bundle");
        assertThat(sorted("price,desc")).containsExactly("cricket-bat", "cast-iron-tawa", "aaa-twin",
                "steel-water-bottle", "chai-lovers-bundle");
    }

    @Test
    void sortsByNameIgnoringCase() {
        assertThat(sorted("name")).containsExactly("cast-iron-tawa", "chai-lovers-bundle", "cricket-bat",
                "steel-water-bottle", "aaa-twin");
    }

    @Test
    void sortsNewestFirstAndBreaksTiesByKey() {
        assertThat(sorted(null)).containsExactly("aaa-twin", "steel-water-bottle", "cricket-bat",
                "chai-lovers-bundle", "cast-iron-tawa");
    }

    @Test
    void theNaturalOrderOfProductsIsTheirKeyAndAgreesWithEquals() {
        TreeSet<Product> sorted = new TreeSet<>(List.of(BAT.product(), TAWA.product(), BAT.product()));

        assertThat(sorted).extracting(Product::key).containsExactly("cast-iron-tawa", "cricket-bat");
        assertThat(TAWA.product().compareTo(TAWA.product().toBuilder().build())).isZero();
    }

    private static List<String> sorted(String sort) {
        List<ListedProduct> products = new ArrayList<>(List.of(TAWA, BAT, BOTTLE, BUNDLE, TWIN));
        products.sort(ProductListingService.comparatorFor(ProductSort.parse(sort), "en-IN"));
        List<String> keys = new ArrayList<>();
        for (ListedProduct product : products) {
            keys.add(product.product().key());
        }
        return keys;
    }

    private static ListedProduct listed(String key, String name, String createdOn, String price) {
        Product product = Product.builder().key(key).name(LocalizedString.of("en", name))
                .slug(LocalizedString.of("en", key)).createdAt(Instant.parse(createdOn + "T06:00:00Z"))
                .variant(Variant.of(key.toUpperCase().replace("-", "") + "-1", Map.of())).build();
        return new ListedProduct(product, price == null ? ProductPrice.none()
                : new ProductPrice(Money.of(price, "INR"), null));
    }
}
