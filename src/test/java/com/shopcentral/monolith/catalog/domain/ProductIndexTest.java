package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.catalog.infrastructure.CatalogSeed;
import com.shopcentral.monolith.shared.domain.LocalizedString;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Lab 3: indexes by key, by SKU and by slug per locale. */
@Disabled("enable in Lab 3")
class ProductIndexTest {

    private static final ProductIndex INDEX = new ProductIndex(CatalogSeed.products(),
            List.of("en-IN", "hi-IN", "en-GB", "de-DE"));

    @Test
    void findsTheProductOfAnySku() {
        assertThat(INDEX.bySku(Sku.of("KURTA-COT-WHT-L")).key()).isEqualTo("cotton-kurta");
        assertThat(INDEX.bySku(Sku.of("BUNDLE-CHAI-LOVERS")).key()).isEqualTo("chai-lovers-bundle");
        assertThat(INDEX.bySku(Sku.of("NO-SUCH-SKU"))).isNull();
    }

    @Test
    void resolvesASlugInTheRequestedLocaleFirst() {
        assertThat(INDEX.findBySlug("baumwoll-kurta", "de-DE")).extracting(Product::key)
                .containsExactly("cotton-kurta");
        assertThat(INDEX.findBySlug("cotton-kurta", "en-IN")).extracting(Product::key)
                .containsExactly("cotton-kurta");
    }

    @Test
    void fallsBackToTheSlugOfAnotherLanguage() {
        assertThat(INDEX.findBySlug("baumwoll-kurta", "en-IN")).extracting(Product::key)
                .containsExactly("cotton-kurta");
        assertThat(INDEX.findBySlug("cotton-kurta", "fr-FR")).extracting(Product::key)
                .containsExactly("cotton-kurta");
        assertThat(INDEX.findBySlug("kurta-xyz", "en-IN")).isEmpty();
    }

    @Test
    void theSameSlugInTwoLanguagesListsTheOldestProductFirst() {
        Product older = product("older", "2026-01-01T00:00:00Z", Map.of("en", "shared-slug"));
        Map<String, String> newerSlugs = new LinkedHashMap<>();
        newerSlugs.put("en", "newer");
        newerSlugs.put("de-DE", "shared-slug");
        Product newer = product("newer", "2026-06-01T00:00:00Z", newerSlugs);

        ProductIndex index = new ProductIndex(List.of(newer, older), List.of("en-IN"));

        assertThat(index.findBySlug("shared-slug", "en-IN")).extracting(Product::key)
                .containsExactly("older", "newer");
        assertThat(index.findBySlug("shared-slug", "de-DE")).extracting(Product::key)
                .containsExactly("newer", "older");
    }

    @Test
    void refusesTheSameSkuInTwoProducts() {
        Product one = product("one", "2026-01-01T00:00:00Z", Map.of("en", "one"));
        Product two = one.toBuilder().key("two").slug(LocalizedString.of("en", "two")).build();

        assertThatIllegalArgumentException().isThrownBy(() -> new ProductIndex(List.of(one, two), List.of()))
                .withMessageContaining("is in one and two");
    }

    private static Product product(String key, String createdAt, Map<String, String> slugs) {
        return Product.builder().key(key).name(LocalizedString.of("en", key)).slug(LocalizedString.of(slugs))
                .createdAt(Instant.parse(createdAt))
                .variant(Variant.of(key.toUpperCase() + "-SKU", Map.of())).build();
    }
}
