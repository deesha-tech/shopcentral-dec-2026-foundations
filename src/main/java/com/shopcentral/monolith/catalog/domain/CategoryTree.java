package com.shopcentral.monolith.catalog.domain;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The category tree, built once from the flat list of categories. Two maps, each chosen for an access pattern:
 * <ul>
 *   <li>a {@code HashMap} from key to category, for "find this category": O(1). Pre-built, with
 *       {@link #withAncestors}, which pricing uses from CJ-04;</li>
 *   <li>TODO(lab-4.1): a {@code TreeMap} from <i>path</i> to category, for "this category and everything under
 *       it". The path is the order hints from the root down, {@code "0.10/0.11/0.111"} for Men's Ethnic Wear.</li>
 * </ul>
 */
public final class CategoryTree {

    // TODO(lab-4.1): a char constant END = Character.MAX_VALUE, which sorts after every character a path uses.

    private final Map<String, Category> byKey;

    // TODO(lab-4.1): two more fields: pathByKey, a HashMap from key to path, and byPath, a NavigableMap from path
    //  to category, created as a TreeMap.

    private CategoryTree(Map<String, Category> byKey) {
        this.byKey = byKey;
        // TODO(lab-4.2): for every category, compute its path with pathOf and put it in both maps. Two categories
        //  with the same path are siblings sharing an order hint: refuse them with an IllegalArgumentException.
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
        // TODO(lab-4.4): walk byPath.values() in key order and keep the roots.
        // TODO(lab-6.2): return a read-only view of the list you built.
        throw new UnsupportedOperationException("TODO(lab-4.4)");
    }

    /** The direct children of {@code key}, ordered by order hint; empty for a leaf. */
    public List<Category> children(String key) {
        // TODO(lab-4.4): walk the subtree range of key and keep the categories whose parent is key.
        // TODO(lab-6.2): return a read-only view of the list you built.
        throw new UnsupportedOperationException("TODO(lab-4.4)");
    }

    /** {@code key} and every category below it, parents before children. */
    public List<Category> subtree(String key) {
        // TODO(lab-4.3): the values of the subtree range, in a new list.
        // TODO(lab-6.3): the range's values() is a live view of the TreeMap: return an immutable copy instead.
        throw new UnsupportedOperationException("TODO(lab-4.3)");
    }

    /** The keys of {@link #subtree}, as a set for fast "is this category in the subtree?" checks. */
    public Set<String> subtreeKeys(String key) {
        // TODO(lab-4.3): the keys of the subtree range, in a LinkedHashSet so the display order is kept.
        throw new UnsupportedOperationException("TODO(lab-4.3)");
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

    // TODO(lab-4.3): private NavigableMap<String, Category> subtreeRange(String key): look up the path of key
    //  (refuse an unknown key with an IllegalArgumentException), then byPath.subMap(path, true, path + "/" + END,
    //  true).

    // TODO(lab-4.2): private String pathOf(Category category, Set<String> visiting): a root's path is its order
    //  hint; any other category's path is its parent's path + "/" + its order hint. Reuse a path already in
    //  pathByKey; refuse an unknown parent ("Category men has unknown parent fashion") and a category met twice on
    //  the way up ("Category a is its own ancestor").
}
