package com.shopcentral.monolith.catalog.domain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;

/**
 * The category tree, built once from the flat list of categories. Two maps, each chosen for an access pattern:
 * <ul>
 *   <li>a {@code HashMap} from key to category, for "find this category": O(1);</li>
 *   <li>a {@code TreeMap} from <i>path</i> to category, for "this category and everything under it". The path is
 *       the order hints from the root down, {@code "0.10/0.11/0.111"} for Men's Ethnic Wear. A sorted map keeps
 *       a subtree together as one contiguous range of keys, so {@link NavigableMap#subMap} returns it in
 *       O(log n + size of the subtree), already in display order (parents before children, siblings by
 *       order hint).</li>
 * </ul>
 */
public final class CategoryTree {

    /** Sorts after every character an order-hint path uses, so {@code path + "/" + END} closes a subtree range. */
    private static final char END = Character.MAX_VALUE;

    private final Map<String, Category> byKey;
    private final Map<String, String> pathByKey;
    private final NavigableMap<String, Category> byPath = new TreeMap<>();

    private CategoryTree(Map<String, Category> byKey) {
        this.byKey = byKey;
        this.pathByKey = new HashMap<>();
        for (Category category : byKey.values()) {
            String path = pathOf(category, new HashSet<>());
            if (byPath.put(path, category) != null) {
                throw new IllegalArgumentException("Two sibling categories share the order hint of " + category.key());
            }
            pathByKey.put(category.key(), path);
        }
    }

    /** The tree of {@code categories}. Refuses an unknown parent, a cycle and duplicate keys. */
    public static CategoryTree of(Collection<Category> categories) {
        Map<String, Category> byKey = new HashMap<>();
        for (Category category : categories) {
            if (byKey.put(category.key(), category) != null) {
                throw new IllegalArgumentException("Category " + category.key() + " appears twice");
            }
        }
        return new CategoryTree(byKey);
    }

    public boolean contains(String key) {
        return byKey.containsKey(key);
    }

    /** The category with this key, or {@code null}. */
    public Category find(String key) {
        return byKey.get(key);
    }

    public int size() {
        return byKey.size();
    }

    /** The roots, ordered by order hint. */
    public List<Category> roots() {
        List<Category> roots = new ArrayList<>();
        for (Category category : byPath.values()) {
            if (category.isRoot()) {
                roots.add(category);
            }
        }
        return Collections.unmodifiableList(roots);
    }

    /** The direct children of {@code key}, ordered by order hint; empty for a leaf. */
    public List<Category> children(String key) {
        List<Category> children = new ArrayList<>();
        for (Category category : subtreeRange(key).values()) {
            if (key.equals(category.parentKey())) {
                children.add(category);
            }
        }
        return Collections.unmodifiableList(children);
    }

    /** {@code key} and every category below it, parents before children. */
    public List<Category> subtree(String key) {
        return List.copyOf(subtreeRange(key).values());
    }

    /** The keys of {@link #subtree}, as a set for fast "is this category in the subtree?" checks. */
    public Set<String> subtreeKeys(String key) {
        Set<String> keys = new LinkedHashSet<>();
        for (Category category : subtreeRange(key).values()) {
            keys.add(category.key());
        }
        return keys;
    }

    /** {@code keys} plus all their ancestors: what a category-targeted discount matches against. */
    public Set<String> withAncestors(Collection<String> keys) {
        Set<String> result = new LinkedHashSet<>();
        for (String key : keys) {
            String current = key;
            while (current != null && result.add(current)) {
                Category category = byKey.get(current);
                current = category == null ? null : category.parentKey();
            }
        }
        return result;
    }

    private NavigableMap<String, Category> subtreeRange(String key) {
        String path = pathByKey.get(key);
        if (path == null) {
            throw new IllegalArgumentException("No category " + key + " in the tree");
        }
        return byPath.subMap(path, true, path + "/" + END, true);
    }

    private String pathOf(Category category, Set<String> visiting) {
        String known = pathByKey.get(category.key());
        if (known != null) {
            return known;
        }
        if (!visiting.add(category.key())) {
            throw new IllegalArgumentException("Category " + category.key() + " is its own ancestor");
        }
        if (category.isRoot()) {
            return category.orderHint();
        }
        Category parent = byKey.get(category.parentKey());
        if (parent == null) {
            throw new IllegalArgumentException("Category " + category.key() + " has unknown parent "
                    + category.parentKey());
        }
        return pathOf(parent, visiting) + "/" + category.orderHint();
    }
}
