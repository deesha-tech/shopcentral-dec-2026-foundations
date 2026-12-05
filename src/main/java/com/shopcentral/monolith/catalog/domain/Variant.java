package com.shopcentral.monolith.catalog.domain;

import java.util.Map;

/**
 * One sellable version of a product: a size, a colour, a pack weight.
 *
 * @param sku        the stock-keeping unit
 * @param attributes what tells this variant apart, such as {@code colour=indigo}, {@code size=M} or
 *                   {@code weight=5kg}
 */
// TODO(lab-1.1): a variant is defined by its data. Rewrite this class as a record with the components
//  (Sku sku, Map<String, String> attributes). Its compact constructor refuses a null sku and null attributes,
//  and copies the attributes with Map.copyOf. Keep the static factory of(...).
public final class Variant {

    public Variant(Sku sku, Map<String, String> attributes) {
        throw new UnsupportedOperationException("TODO(lab-1.1)");
    }

    public static Variant of(String sku, Map<String, String> attributes) {
        return new Variant(Sku.of(sku), attributes);
    }

    public Sku sku() {
        throw new UnsupportedOperationException("TODO(lab-1.1)");
    }

    public Map<String, String> attributes() {
        throw new UnsupportedOperationException("TODO(lab-1.1)");
    }
}
