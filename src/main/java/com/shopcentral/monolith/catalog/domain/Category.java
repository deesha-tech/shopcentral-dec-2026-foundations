package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;

import java.util.Objects;

/**
 * A node in the category tree: Fashion, Fashion › Ethnic wear, Grocery › Rice and grains. {@link CategoryTree} links
 * the nodes.
 *
 * @param orderHint a decimal string such as {@code "0.111"}; siblings are ordered by it
 */
public record Category(String key, LocalizedString name, LocalizedString slug, String parentKey, String orderHint) {

    /** The order hint of a category created without one: it sorts before every seeded sibling. */
    public static final String NO_ORDER_HINT = "0";

    public Category {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(slug, "slug");
        Objects.requireNonNull(orderHint, "orderHint");
        if (key.isBlank()) {
            throw new IllegalArgumentException("A category key cannot be blank");
        }
        if (key.equals(parentKey)) {
            throw new IllegalArgumentException("Category " + key + " cannot be its own parent");
        }
    }

    /** A category without an order hint. */
    public Category(String key, LocalizedString name, LocalizedString slug, String parentKey) {
        this(key, name, slug, parentKey, NO_ORDER_HINT);
    }

    public static Category root(String key, LocalizedString name, LocalizedString slug) {
        return new Category(key, name, slug, null);
    }

    public boolean isRoot() {
        return parentKey == null;
    }
}
