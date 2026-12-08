package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.catalog.infrastructure.CatalogSeed;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.assertj.core.api.Assertions.assertThat;

/** Lab 1: pick the collection by the access pattern. One index, one structure per question it answers. */
@Disabled("enable in Lab 1")
class AccessPatternTest {

    private static final ProductIndex INDEX = new ProductIndex(CatalogSeed.products(), List.of("en-IN", "de-DE"));

    @Test
    void aListKeepsSeedOrderForTheWholeCatalogue() {
        List<Product> all = INDEX.all();

        assertThat(all).hasSize(41);
        assertThat(all.get(0).key()).isEqualTo("cotton-kurta");
        assertThat(all.get(40).key()).isEqualTo("yoga-starter-bundle");
    }

    @Test
    void hashMapsAnswerByKeyAndBySkuDirectly() {
        assertThat(INDEX.byKey("wireless-earbuds").masterVariant().sku().value()).isEqualTo("EARBUDS-BLK");
        assertThat(INDEX.bySku(Sku.of("TEA-MASALA-250G")).key()).isEqualTo("masala-chai");
        assertThat(INDEX.byKey("unicorn")).isNull();
    }

    @Test
    void eachMapPromisesADifferentIterationOrder() {
        Map<String, Integer> inserted = new LinkedHashMap<>();
        Map<String, Integer> sorted = new TreeMap<>();
        for (String key : List.of("women", "fashion", "men")) {
            inserted.put(key, key.length());
            sorted.put(key, key.length());
        }

        assertThat(new ArrayList<>(inserted.keySet())).containsExactly("women", "fashion", "men");
        assertThat(new ArrayList<>(sorted.keySet())).containsExactly("fashion", "men", "women");
    }

    @Disabled("enable in Lab 2")
    @ParameterizedTest(name = "{0} entries need a capacity of {1}")
    @CsvSource({"3, 4", "12, 16", "41, 55", "90, 120"})
    void indexesAreSizedSoTheyNeverResize(int expected, int capacity) {
        assertThat(ProductIndex.capacityFor(expected)).isEqualTo(capacity);
        assertThat(expected).isLessThanOrEqualTo((int) (capacity * ProductIndex.LOAD_FACTOR));
    }
}
