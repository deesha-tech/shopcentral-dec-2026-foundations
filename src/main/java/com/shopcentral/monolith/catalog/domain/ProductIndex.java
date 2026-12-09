package com.shopcentral.monolith.catalog.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The product catalogue in memory, indexed for each way it is read. Choose a collection by its access pattern:
 *
 * <table>
 *   <caption>The collections used here, and their costs</caption>
 *   <tr><th>Access pattern</th><th>Collection</th><th>Lookup</th><th>Iteration order</th></tr>
 *   <tr><td>list every product in seed order</td><td>{@code ArrayList}</td><td>get(i) O(1), contains O(n)</td>
 *       <td>insertion</td></tr>
 *   <tr><td>by key ({@code cotton-kurta})</td><td>{@code HashMap}</td><td>O(1) average</td><td>none promised</td></tr>
 *   <tr><td>by SKU ({@code KURTA-COT-IND-M})</td><td>{@code HashMap<Sku, Product>}</td><td>O(1) average</td>
 *       <td>none promised</td></tr>
 *   <tr><td>by slug, per locale</td><td>{@code HashMap<String, Map<String, Product>>}</td><td>O(1) + O(1)</td>
 *       <td>none promised</td></tr>
 *   <tr><td>by slug under any tag, oldest first</td><td>{@code HashMap<String, List<Product>>}</td>
 *       <td>O(1), then the list</td><td>sorted once at build</td></tr>
 * </table>
 *
 * <p>A {@code TreeMap} would cost O(log n) per lookup and buy an order nobody asks for here; the category tree
 * is where sorted keys pay off. The maps are sized up front with {@link #capacityFor}, so they never rehash while
 * the index is built.
 *
 * <p>Built once at start-up from the seed and never changed: every product, published or not. Which products a
 * shopper may see is the application's rule. CJ-06 moves this class behind a repository port, as the inside of
 * the in-memory adapter.
 */
public final class ProductIndex {

    /** {@code HashMap}'s default load factor: it resizes when more than 75 % of its buckets would be used. */
    static final float LOAD_FACTOR = 0.75f;

    private final List<Product> inOrder;
    private final Map<String, Product> byKey;
    private final Map<Sku, Product> bySku;
    private final Map<String, Map<String, Product>> bySlugPerLocale;
    private final Map<String, List<Product>> bySlugAnyTag;

    /**
     * @param locales the locales to index slugs for, each resolved through the {@code LocalizedString} fallback;
     *                other locales are answered by a scan
     */
    public ProductIndex(Collection<Product> products, Collection<String> locales) {
        int variants = 0;
        for (Product product : products) {
            variants += product.variants().size();
        }
        this.inOrder = new ArrayList<>(products);
        this.byKey = new HashMap<>(capacityFor(products.size()));
        this.bySku = new HashMap<>(capacityFor(variants));
        this.bySlugPerLocale = new HashMap<>(capacityFor(locales.size()));
        this.bySlugAnyTag = new HashMap<>(capacityFor(products.size() * 2));
        for (Product product : products) {
            index(product);
        }
        for (String locale : locales) {
            bySlugPerLocale.put(normalise(locale), slugsResolvedIn(locale));
        }
        Comparator<Product> oldestFirst = Comparator.comparing(Product::createdAt,
                Comparator.nullsLast(Comparator.<Instant>naturalOrder())).thenComparing(Product::key);
        for (List<Product> sameSlug : bySlugAnyTag.values()) {
            sameSlug.sort(oldestFirst);
        }
    }

    /**
     * The initial capacity a {@code HashMap} needs to hold {@code expected} entries without resizing:
     * {@code expected / 0.75}, rounded up. {@code new HashMap<>(expected)} is too small; it resizes at 75 %.
     */
    static int capacityFor(int expected) {
        return (int) Math.ceil(expected / (double) LOAD_FACTOR);
    }

    /** Every product, in seed order. */
    public List<Product> all() {
        return Collections.unmodifiableList(inOrder);
    }

    /** The product with this key, or {@code null}. */
    public Product byKey(String key) {
        return byKey.get(key);
    }

    /** The product that has a variant with this SKU, or {@code null}. */
    public Product bySku(Sku sku) {
        return bySku.get(sku);
    }

    /** The product whose slug, resolved for {@code locale}, is {@code slug}; or {@code null}. */
    public Product bySlug(String locale, String slug) {
        Map<String, Product> slugs = bySlugPerLocale.get(normalise(locale));
        if (slugs == null) {
            slugs = slugsResolvedIn(locale);
        }
        return slugs.get(slug);
    }

    /** Every product with this slug under any tag, oldest first. */
    public List<Product> bySlugAnyTag(String slug) {
        List<Product> products = bySlugAnyTag.get(slug);
        return products == null ? List.of() : Collections.unmodifiableList(products);
    }

    /**
     * The products a slug may name (contract §15.9), best first: the product whose slug resolved for
     * {@code locale} equals {@code slug}, then every product with that slug under any language tag, by creation
     * date and then key. Each once; empty when none matches.
     */
    public List<Product> findBySlug(String slug, String locale) {
        List<Product> candidates = new ArrayList<>();
        Product inLocale = bySlug(locale, slug);
        if (inLocale != null) {
            candidates.add(inLocale);
        }
        for (Product product : bySlugAnyTag(slug)) {
            if (!candidates.contains(product)) {
                candidates.add(product);
            }
        }
        return candidates;
    }

    private void index(Product product) {
        if (byKey.put(product.key(), product) != null) {
            throw new IllegalArgumentException("Two products with key " + product.key());
        }
        for (Variant variant : product.variants()) {
            Product previous = bySku.put(variant.sku(), product);
            if (previous != null) {
                throw new IllegalArgumentException("SKU " + variant.sku() + " is in " + previous.key() + " and "
                        + product.key());
            }
        }
        for (String slug : product.slug().values().values()) {
            List<Product> sameSlug = bySlugAnyTag.get(slug);
            if (sameSlug == null) {
                sameSlug = new ArrayList<>();
                bySlugAnyTag.put(slug, sameSlug);
            }
            if (!sameSlug.contains(product)) {
                sameSlug.add(product);
            }
        }
    }

    /** Slug to product, each product's slug resolved for {@code locale}. The first product keeps a shared slug. */
    private Map<String, Product> slugsResolvedIn(String locale) {
        Map<String, Product> slugs = new LinkedHashMap<>(capacityFor(inOrder.size()));
        for (Product product : inOrder) {
            slugs.putIfAbsent(product.slug().resolve(locale), product);
        }
        return slugs;
    }

    private static String normalise(String locale) {
        return locale.toLowerCase(Locale.ROOT);
    }
}
