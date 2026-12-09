package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.catalog.domain.ProductIndex;
import com.shopcentral.monolith.pricing.application.ProductPriceService;
import com.shopcentral.monolith.shared.domain.Money;

import java.text.Collator;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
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
            listed.add(new ListedProduct(product, priceService.cardPrice(product, query.priceContext())));
        }
        listed.sort(comparatorFor(query.sort(), query.locale()));
        return pageOf(listed, query);
    }

    /** The order of a listing: the sort field, then the key ascending for ties. */
    static Comparator<ListedProduct> comparatorFor(ProductSort sort, String locale) {
        Comparator<ListedProduct> byKey = Comparator.comparing(ListedProduct::product);
        switch (sort.field()) {
            case PRICE:
                return Comparator.comparing(ListedProduct::cardAmount,
                        Comparator.nullsLast(direction(Comparator.<Money>naturalOrder(), sort))).thenComparing(byKey);
            case NAME:
                Collator collator = Collator.getInstance(Locale.forLanguageTag(locale));
                collator.setStrength(Collator.SECONDARY);
                Comparator<String> byName = direction(collator::compare, sort);
                return Comparator.comparing((ListedProduct listed) -> listed.product().name().resolve(locale), byName)
                        .thenComparing(byKey);
            case RELEVANCE:
                return comparatorFor(ProductSort.NEWEST_FIRST, locale);
            case CREATED_AT:
            default:
                return Comparator.comparing((ListedProduct listed) -> listed.product().createdAt(),
                        Comparator.nullsLast(direction(Comparator.<Instant>naturalOrder(), sort)))
                        .thenComparing(byKey);
        }
    }

    private static <T> Comparator<T> direction(Comparator<T> ascending, ProductSort sort) {
        return sort.descending() ? ascending.reversed() : ascending;
    }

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
