package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.shared.api.MoneyView;

import java.util.List;
import java.util.Map;

/** {@code GET /api/products/{key}/variants} (contract §3.11). {@code available} is {@code null} until CJ-15. */
public record VariantsView(String key, String defaultSku, List<Axis> axes, List<Variant> variants) {

    public record Axis(String name, List<String> options) {
    }

    public record Variant(String sku, Map<String, String> selections, MoneyView price, String imageUrl,
                          Boolean available) {
    }
}
