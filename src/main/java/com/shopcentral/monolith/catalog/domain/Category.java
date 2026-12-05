package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;

/**
 * A node in the category tree: Fashion, Fashion › Ethnic wear, Grocery › Rice and grains. CJ-06 builds the tree.
 */
// TODO(lab-1.2): rewrite this class as a record (String key, LocalizedString name, LocalizedString slug,
//  String parentKey). parentKey is null for a top-level category. The compact constructor refuses a null key,
//  name or slug, a blank key, and a category that is its own parent. Keep root(...) and isRoot().
public final class Category {

    public Category(String key, LocalizedString name, LocalizedString slug, String parentKey) {
        throw new UnsupportedOperationException("TODO(lab-1.2)");
    }

    public static Category root(String key, LocalizedString name, LocalizedString slug) {
        return new Category(key, name, slug, null);
    }

    public String key() {
        throw new UnsupportedOperationException("TODO(lab-1.2)");
    }

    public LocalizedString name() {
        throw new UnsupportedOperationException("TODO(lab-1.2)");
    }

    public LocalizedString slug() {
        throw new UnsupportedOperationException("TODO(lab-1.2)");
    }

    public String parentKey() {
        throw new UnsupportedOperationException("TODO(lab-1.2)");
    }

    public boolean isRoot() {
        throw new UnsupportedOperationException("TODO(lab-1.2)");
    }
}
