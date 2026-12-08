package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.shared.api.MoneyView;

import java.util.List;

/** {@code GET /api/products/{key}/bundle} (contract §3.12). */
public record BundleView(String key, String name, boolean isBundle, MoneyView totalPrice, MoneyView componentsTotal,
                         MoneyView savings, List<Component> components) {

    /** A component: the component product's view, its SKU and quantity, priced at that SKU. */
    public record Component(String key, String name, String slug, String sku, int quantity, MoneyView price,
                            MoneyView originalPrice, MoneyView recurringPrice, MoneyView recurringOriginalPrice,
                            String imageUrl, String description, String masterSku, boolean isBundle,
                            boolean subscribable) {
    }
}
