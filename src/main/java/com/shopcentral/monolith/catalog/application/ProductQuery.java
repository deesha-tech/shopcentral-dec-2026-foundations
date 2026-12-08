package com.shopcentral.monolith.catalog.application;

import java.util.Currency;
import java.util.Objects;
import java.util.Set;

/**
 * What a listing asks for: an optional store, an optional set of category keys (a subtree), the sort, the page
 * ({@code page} from 0, {@code size} items), the currency prices are shown in and the locale names are compared
 * in. Contract §1.7: {@code size} is 1 to 100, 24 by default.
 */
public record ProductQuery(String storeKey, Set<String> categoryKeys, ProductSort sort, int page, int size,
                           Currency currency, String locale) {

    public static final int DEFAULT_SIZE = 24;
    public static final int MAX_SIZE = 100;

    public ProductQuery {
        Objects.requireNonNull(sort, "sort");
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(locale, "locale");
        if (page < 0) {
            throw new IllegalArgumentException("page is 0 or more, not " + page + ".");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException("size is 1 to " + MAX_SIZE + ", not " + size + ".");
        }
        categoryKeys = categoryKeys == null ? null : Set.copyOf(categoryKeys);
    }

    /** How many products come before this page: {@code page × size}. */
    public int offset() {
        return page * size;
    }
}
