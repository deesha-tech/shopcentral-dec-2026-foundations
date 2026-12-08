package com.shopcentral.monolith.catalog.application;

import java.util.List;

/**
 * One page of a listing (contract §1.7): the products on it, the number of matches across all pages, how many
 * come before this page, and the page size asked for. Pre-built; CJ-06 replaces it with a generic {@code Page<T>}.
 */
public record ListingPage(List<ListedProduct> products, long total, int offset, int limit) {

    public ListingPage {
        products = List.copyOf(products);
    }
}
