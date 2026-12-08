package com.shopcentral.monolith.catalog.domain;

import java.util.Map;
import java.util.Objects;

/**
 * One sellable version of a product: a size, a colour, a pack weight.
 *
 * @param sku        the stock-keeping unit
 * @param attributes what tells this variant apart, such as {@code colour=indigo}, {@code size=M} or
 *                   {@code weight=5kg}
 */
public record Variant(Sku sku, Map<String, String> attributes) {

    public Variant {
        Objects.requireNonNull(sku, "sku");
        attributes = Map.copyOf(Objects.requireNonNull(attributes, "attributes"));
    }

    public static Variant of(String sku, Map<String, String> attributes) {
        return new Variant(Sku.of(sku), attributes);
    }
}
