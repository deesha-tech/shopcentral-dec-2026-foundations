package com.shopcentral.monolith.pricing.domain;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * A discount on a product's price before it reaches the cart (contract §15.2), such as 15 % off women's fashion.
 * Its target names product keys, SKUs or category keys; any match is enough.
 *
 * @param sortOrder   the highest matching discount is the one that applies
 * @param timeLimited whether it has a validity window; CJ-11 evaluates windows, until then it never applies
 */
public record ProductDiscount(String key, boolean active, BigDecimal sortOrder, DiscountRule rule,
                              List<String> productKeys, List<String> skus, List<String> categoryKeys,
                              boolean timeLimited) {

    public ProductDiscount {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(sortOrder, "sortOrder");
        Objects.requireNonNull(rule, "rule");
        productKeys = List.copyOf(productKeys);
        skus = List.copyOf(skus);
        categoryKeys = List.copyOf(categoryKeys);
        if (rule instanceof DiscountRule.BuyXGetY || rule instanceof DiscountRule.BasketThreshold) {
            throw new IllegalArgumentException("Product discount " + key + " must be a percentage or an amount");
        }
    }

    /** Whether it may apply now: active and, until CJ-11, without a validity window. */
    public boolean isApplicable() {
        return active && !timeLimited;
    }

    /** Whether the target names this product, this SKU or one of these categories (with their ancestors). */
    public boolean targets(String productKey, String sku, Collection<String> productCategoryKeys) {
        if (productKeys.contains(productKey) || skus.contains(sku)) {
            return true;
        }
        for (String categoryKey : productCategoryKeys) {
            if (categoryKeys.contains(categoryKey)) {
                return true;
            }
        }
        return false;
    }
}
