package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.catalog.domain.ProductIndex;
import com.shopcentral.monolith.pricing.application.ProductPriceService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Listings, contract §1.7, §3.7 and §3.8: the published products in scope, each once, sorted, then cut into a page.
 *
 * <p>Sorting is a {@link Comparator} built from parts: {@code Comparator.comparing(key, order)} for the field, then
 * {@code thenComparing} the product's natural order (its key) to break ties, so equal prices or names always come
 * out in the same order.
 */
public final class ProductListingService {

    private final ProductIndex products;
    private final ProductPriceService priceService;

    public ProductListingService(ProductIndex products, ProductPriceService priceService) {
        this.products = products;
        this.priceService = priceService;
    }

    public ListingPage list(ProductQuery query) {
        Set<Product> inScope = new LinkedHashSet<>();
        for (Product product : products.all()) {
            if (isInScope(product, query)) {
                inScope.add(product);
            }
        }
        List<ListedProduct> listed = new ArrayList<>(inScope.size());
        for (Product product : inScope) {
            listed.add(new ListedProduct(product, priceService.cardPrice(product, query.currency())));
        }
        listed.sort(comparatorFor(query.sort(), query.locale()));
        return pageOf(listed, query);
    }

    /** The order of a listing: the sort field, then the key ascending for ties. */
    static Comparator<ListedProduct> comparatorFor(ProductSort sort, String locale) {
        // TODO(lab-5.2): a byKey comparator from the product's natural order. PRICE: compare cardAmount(), with
        //  products that have no price last in both directions; then thenComparing(byKey).
        // TODO(lab-5.3): NAME: the product's name resolved in the locale, compared by a Collator for that locale at
        //  SECONDARY strength (case does not matter, accents do); then byKey.
        // TODO(lab-5.4): CREATED_AT (and default): createdAt, unknown dates last; RELEVANCE sorts like NEWEST_FIRST.
        // Until then every product compares equal, and List.sort, which is stable, keeps the seed order.
        return (a, b) -> 0;
    }

    // TODO(lab-5.2): private static <T> Comparator<T> direction(Comparator<T> ascending, ProductSort sort), which
    //  returns ascending.reversed() when the sort is descending.

    /**
     * The page the query asks for, cut out of the sorted list. {@code subList} is a view of {@code sorted}; the
     * page copies it, so the page does not keep the whole listing alive. A page past the end is empty.
     */
    private static ListingPage pageOf(List<ListedProduct> sorted, ProductQuery query) {
        int from = Math.min(query.offset(), sorted.size());
        int to = Math.min(from + query.size(), sorted.size());
        return new ListingPage(sorted.subList(from, to), sorted.size(), query.offset(), query.size());
    }

    private static boolean isInScope(Product product, ProductQuery query) {
        if (!product.status().isVisibleInStorefront()) {
            return false;
        }
        if (query.storeKey() != null && !product.isSoldIn(query.storeKey())) {
            return false;
        }
        if (query.categoryKeys() == null) {
            return true;
        }
        for (String categoryKey : product.categoryKeys()) {
            if (query.categoryKeys().contains(categoryKey)) {
                return true;
            }
        }
        return false;
    }
}
