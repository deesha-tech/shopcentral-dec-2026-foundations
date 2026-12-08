package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;

import java.util.Objects;

/**
 * A node in the category tree: Fashion, Fashion › Ethnic wear, Grocery › Rice and grains. CJ-06 builds the tree.
 */
public record Category(String key, LocalizedString name, LocalizedString slug, String parentKey) {

    public Category {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(slug, "slug");
        if (key.isBlank()) {
            throw new IllegalArgumentException("A category key cannot be blank");
        }
        if (key.equals(parentKey)) {
            throw new IllegalArgumentException("Category " + key + " cannot be its own parent");
        }
    }

    public static Category root(String key, LocalizedString name, LocalizedString slug) {
        return new Category(key, name, slug, null);
    }

    public boolean isRoot() {
        return parentKey == null;
    }
}
