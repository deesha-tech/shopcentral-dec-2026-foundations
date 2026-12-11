package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.Category;
import com.shopcentral.monolith.catalog.domain.CategoryTree;
import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.catalog.domain.ProductIndex;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Counts storefront-visible products per category, counting each product at most once per subtree.
 */
public final class CategoryProductCounts {

    private final ProductIndex products;
    private final CategoryTree tree;

    public CategoryProductCounts(ProductIndex products, CategoryTree tree) {
        this.products = Objects.requireNonNull(products, "products");
        this.tree = Objects.requireNonNull(tree, "tree");
    }

    /** Category key to product count, every category of the tree in display order, zeros included. */
    public Map<String, Integer> count(String storeKey) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Category root : tree.roots()) {
            for (Category category : tree.subtree(root.key())) {
                counts.put(category.key(), 0);
            }
        }
        for (Product product : products.all()) {
            if (!isCountable(product, storeKey)) {
                continue;
            }
            for (String categoryKey : tree.withAncestors(product.categoryKeys())) {
                counts.computeIfPresent(categoryKey, (key, n) -> n + 1);
            }
        }
        return Collections.unmodifiableMap(counts);
    }

    private static boolean isCountable(Product product, String storeKey) {
        if (!product.status().isVisibleInStorefront()) {
            return false;
        }
        return storeKey == null || product.isSoldIn(storeKey);
    }
}
