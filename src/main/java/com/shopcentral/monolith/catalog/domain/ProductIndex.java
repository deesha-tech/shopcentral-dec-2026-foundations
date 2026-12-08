package com.shopcentral.monolith.catalog.domain;

import java.util.Collection;
import java.util.List;

/**
 * The product catalogue in memory, indexed for each way it is read. Choose a collection by its access pattern:
 *
 * <table>
 *   <caption>The collections used here, and their costs</caption>
 *   <tr><th>Access pattern</th><th>Collection</th><th>Lookup</th><th>Iteration order</th></tr>
 *   <tr><td>list every product in seed order</td><td>TODO(lab-1.1)</td><td></td><td></td></tr>
 *   <tr><td>by key ({@code cotton-kurta})</td><td>TODO(lab-1.1)</td><td></td><td></td></tr>
 *   <tr><td>by SKU ({@code KURTA-COT-IND-M})</td><td>TODO(lab-1.1)</td><td></td><td></td></tr>
 *   <tr><td>by slug, per locale</td><td>TODO(lab-3.1)</td><td></td><td></td></tr>
 *   <tr><td>by slug under any tag, oldest first</td><td>TODO(lab-3.1)</td><td></td><td></td></tr>
 * </table>
 *
 * <p>Built once at start-up from the seed and never changed: every product, published or not. Which products a
 * shopper may see is the application's rule. CJ-06 moves this class behind a repository port, as the inside of
 * the in-memory adapter.
 */
public final class ProductIndex {

    /** {@code HashMap}'s default load factor: it resizes when more than 75 % of its buckets would be used. */
    static final float LOAD_FACTOR = 0.75f;

    // TODO(lab-1.1): one private final field per question in the table: the products in seed order, the products
    //  by key, and the products by SKU. Declare each by its interface (List, Map) and create it with the class
    //  the table names.
    // TODO(lab-3.1): two more fields: slug to product per locale, and slug to every product that uses it.

    /**
     * @param locales the locales to index slugs for, each resolved through the {@code LocalizedString} fallback;
     *                other locales are answered by a scan
     */
    public ProductIndex(Collection<Product> products, Collection<String> locales) {
        // TODO(lab-1.2): copy the products into the list, then index(product) each one.
        // TODO(lab-2.2): size every map with capacityFor, so none of them rehashes while it is filled. The SKU
        //  map holds one entry per variant: count them first.
        // TODO(lab-3.2): for each locale, the slug map resolved in it; then sort each same-slug list oldest first.
    }

    /**
     * The initial capacity a {@code HashMap} needs to hold {@code expected} entries without resizing.
     */
    static int capacityFor(int expected) {
        // TODO(lab-2.1): expected / LOAD_FACTOR, rounded up. Divide as a double, then Math.ceil.
        throw new UnsupportedOperationException("TODO(lab-2.1)");
    }

    /** Every product, in seed order. */
    public List<Product> all() {
        // TODO(lab-1.3): the list in seed order.
        // TODO(lab-6.1): hand out a read-only view, never the list itself.
        throw new UnsupportedOperationException("TODO(lab-1.3)");
    }

    /** The product with this key, or {@code null}. */
    public Product byKey(String key) {
        // TODO(lab-1.3): one map lookup; null when there is no such product.
        throw new UnsupportedOperationException("TODO(lab-1.3)");
    }

    /** The product that has a variant with this SKU, or {@code null}. */
    public Product bySku(Sku sku) {
        // TODO(lab-1.3): one map lookup. Sku is immutable and has equals and hashCode (CJ-02): a safe key.
        throw new UnsupportedOperationException("TODO(lab-1.3)");
    }

    /** The product whose slug, resolved for {@code locale}, is {@code slug}; or {@code null}. */
    public Product bySlug(String locale, String slug) {
        // TODO(lab-3.3): the map of this locale (lower-cased), or a scan for a locale that was not indexed.
        throw new UnsupportedOperationException("TODO(lab-3.3)");
    }

    /** Every product with this slug under any tag, oldest first. */
    public List<Product> bySlugAnyTag(String slug) {
        // TODO(lab-3.3): the list for this slug, or an empty list.
        // TODO(lab-6.1): a read-only view here too.
        throw new UnsupportedOperationException("TODO(lab-3.3)");
    }

    /**
     * The products a slug may name (contract §15.9), best first: the product whose slug resolved for
     * {@code locale} equals {@code slug}, then every product with that slug under any language tag, by creation
     * date and then key. Each once; empty when none matches.
     */
    public List<Product> findBySlug(String slug, String locale) {
        // TODO(lab-3.4): bySlug(locale, slug) first, if there is one, then bySlugAnyTag(slug), skipping a product
        //  already in the list.
        throw new UnsupportedOperationException("TODO(lab-3.4)");
    }

    // TODO(lab-1.2): private void index(Product product): put it in the key map and each of its variants' SKUs in
    //  the SKU map. A put that returns an old value means a duplicate: refuse it with an IllegalArgumentException
    //  naming both products ("SKU X is in one and two").
    // TODO(lab-3.2): index(product) also adds the product to the same-slug list of each of its slugs.
}
