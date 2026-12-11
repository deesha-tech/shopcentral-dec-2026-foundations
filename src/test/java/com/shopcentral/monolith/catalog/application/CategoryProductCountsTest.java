package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.Category;
import com.shopcentral.monolith.catalog.domain.CategoryTree;
import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.catalog.domain.ProductIndex;
import com.shopcentral.monolith.catalog.domain.ProductStatus;
import com.shopcentral.monolith.catalog.domain.Variant;
import com.shopcentral.monolith.catalog.infrastructure.CatalogSeed;
import com.shopcentral.monolith.shared.domain.LocalizedString;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

/** CJ-03 HW 1: product counts for the category menu, each product once per subtree. */
class CategoryProductCountsTest {

    private static final CategoryTree SEED_TREE = CategoryTree.of(CatalogSeed.categories());
    private static final ProductIndex SEED_PRODUCTS = new ProductIndex(CatalogSeed.products(), List.of("en-IN"));

    @Test
    void returnsAllThirtySeedCategoriesInDisplayOrder() {
        CategoryProductCounts counts = new CategoryProductCounts(SEED_PRODUCTS, SEED_TREE);

        Map<String, Integer> result = counts.count(null);

        assertThat(result).hasSize(30);
        assertThat(result.keySet()).containsExactly(
                "fashion", "men", "men-ethnic-wear", "women", "footwear",
                "electronics", "mobiles", "audio", "computers", "wearables",
                "home-kitchen", "cookware", "kitchen-appliances", "bedding", "home-decor",
                "beauty", "skincare", "bath-body",
                "grocery", "tea-coffee", "staples",
                "books", "fiction", "non-fiction", "childrens-books",
                "sports-fitness", "yoga", "cricket", "fitness",
                "bundles");
    }

    @Test
    void countsWholeSubtreeForEachCategory() {
        CategoryProductCounts counts = new CategoryProductCounts(SEED_PRODUCTS, SEED_TREE);

        Map<String, Integer> result = counts.count(null);

        assertThat(result.get("men-ethnic-wear")).isEqualTo(1);
        assertThat(result.get("men")).isEqualTo(4);
        assertThat(result.get("fashion")).isEqualTo(8);
    }

    @Test
    void countsProductOncePerSubtreeEvenWhenInMultipleSubcategories() {
        CategoryProductCounts counts = new CategoryProductCounts(SEED_PRODUCTS, SEED_TREE);

        Map<String, Integer> result = counts.count(null);

        assertThat(SEED_PRODUCTS.byKey("cushion-cover-set").categoryKeys())
                .containsExactlyInAnyOrder("home-decor", "bedding");
        assertThat(result.get("home-decor")).isEqualTo(2);
        assertThat(result.get("bedding")).isEqualTo(2);
        assertThat(result.get("home-kitchen")).isEqualTo(6);
    }

    @Test
    void excludesDraftAndArchivedProducts() {
        CategoryProductCounts counts = new CategoryProductCounts(SEED_PRODUCTS, SEED_TREE);

        Map<String, Integer> result = counts.count(null);

        assertThat(SEED_PRODUCTS.byKey("monsoon-raincoat").status()).isEqualTo(ProductStatus.DRAFT);
        assertThat(SEED_PRODUCTS.byKey("festive-lantern-2025").status()).isEqualTo(ProductStatus.ARCHIVED);
        assertThat(result.get("men")).isEqualTo(4);
        assertThat(result.get("home-decor")).isEqualTo(2);
    }

    @Test
    void filtersByStoreKeyWhenProvided() {
        CategoryProductCounts counts = new CategoryProductCounts(SEED_PRODUCTS, SEED_TREE);

        Map<String, Integer> indiaCounts = counts.count("shopcentral-in");

        assertThat(indiaCounts.get("fiction")).isEqualTo(1);
        assertThat(indiaCounts.get("books")).isEqualTo(3);
    }

    @Test
    void includesEmptyCategoriesAsZeroAndIgnoresUnknownCategoryKeys() {
        CategoryTree tree = CategoryTree.of(List.of(
                category("clothing", null, "0.1"),
                category("shirts", "clothing", "0.11"),
                category("empty-shelf", "clothing", "0.12"),
                category("empty-root", null, "0.2")));
        Product shirt = Product.builder()
                .key("linen-shirt")
                .name(LocalizedString.of("en", "Linen Shirt"))
                .slug(LocalizedString.of("en", "linen-shirt"))
                .status(ProductStatus.PUBLISHED)
                .categoryKey("shirts")
                .categoryKey("no-such-category")
                .variant(Variant.of("SHIRT-LIN-M", Map.of()))
                .build();
        ProductIndex products = new ProductIndex(List.of(shirt), List.of("en"));
        CategoryProductCounts counts = new CategoryProductCounts(products, tree);

        Map<String, Integer> result = counts.count(null);

        assertThat(result).containsExactly(
                entry("clothing", 1),
                entry("shirts", 1),
                entry("empty-shelf", 0),
                entry("empty-root", 0));
        assertThat(result).doesNotContainKey("no-such-category");
    }

    @Test
    void returnedMapCannotBeModified() {
        CategoryTree tree = CategoryTree.of(List.of(category("clothing", null, "0.1")));
        ProductIndex products = new ProductIndex(List.of(), List.of("en"));
        CategoryProductCounts counts = new CategoryProductCounts(products, tree);

        Map<String, Integer> result = counts.count(null);

        assertThatThrownBy(() -> result.put("clothing", 99)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove("clothing")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(result::clear).isInstanceOf(UnsupportedOperationException.class);
    }

    private static Category category(String key, String parentKey, String orderHint) {
        return new Category(key, LocalizedString.of("en", key), LocalizedString.of("en", key), parentKey, orderHint);
    }
}
