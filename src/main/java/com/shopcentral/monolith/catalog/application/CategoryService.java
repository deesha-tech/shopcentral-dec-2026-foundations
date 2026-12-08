package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.Category;
import com.shopcentral.monolith.catalog.domain.CategoryTree;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** The category use cases: the tree, and the subtree a listing covers. The tree is built once. Pre-built. */
public final class CategoryService {

    private final CategoryTree tree;

    public CategoryService(List<Category> categories) {
        this.tree = CategoryTree.of(categories);
    }

    public CategoryTree tree() {
        return tree;
    }

    /** The keys of {@code key} and every category below it; empty when the tree has no such category. */
    public Optional<Set<String>> subtreeOf(String key) {
        if (!tree.contains(key)) {
            return Optional.empty();
        }
        return Optional.of(tree.subtreeKeys(key));
    }
}
