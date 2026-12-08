package com.shopcentral.monolith.catalog.domain;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * One sellable version of a product: a size, a colour, a pack weight.
 *
 * @param sku        the stock-keeping unit
 * @param attributes what tells this variant apart, such as {@code colour=indigo}, {@code size=M} or
 *                   {@code weight=5kg}
 * @param images     image URLs, the first is the one shown on cards
 */
public record Variant(Sku sku, Map<String, String> attributes, List<String> images) {

    public Variant {
        Objects.requireNonNull(sku, "sku");
        attributes = Map.copyOf(Objects.requireNonNull(attributes, "attributes"));
        images = List.copyOf(Objects.requireNonNull(images, "images"));
    }

    /** A variant without images. */
    public Variant(Sku sku, Map<String, String> attributes) {
        this(sku, attributes, List.of());
    }

    public static Variant of(String sku, Map<String, String> attributes) {
        return new Variant(Sku.of(sku), attributes);
    }

    public static Variant of(String sku, Map<String, String> attributes, List<String> images) {
        return new Variant(Sku.of(sku), attributes, images);
    }

    /** Short: the image URLs are long and say nothing a log reader needs. */
    @Override
    public String toString() {
        return "Variant[sku=" + sku + ", attributes=" + attributes + "]";
    }

    /** The first image, or {@code null} when the variant has none. */
    public String firstImage() {
        return images.isEmpty() ? null : images.get(0);
    }
}
