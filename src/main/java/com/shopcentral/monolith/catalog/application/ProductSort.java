package com.shopcentral.monolith.catalog.application;

import java.util.Locale;

/**
 * One sort key, contract §1.7: {@code field,direction} ({@code price,asc}), with a space accepted for the comma
 * ({@code price asc}) and {@code name.<locale>} accepted as {@code name}. Direction is case-insensitive and
 * defaults to ascending. Anything else is refused with an {@link IllegalArgumentException} whose message the
 * route shows the shopper ({@code 422}); CJ-05 gives that failure its own exception type.
 */
public record ProductSort(Field field, boolean descending) {

    public enum Field { PRICE, NAME, CREATED_AT, RELEVANCE }

    /** {@code createdAt,desc}: the default without a search text. */
    public static final ProductSort NEWEST_FIRST = new ProductSort(Field.CREATED_AT, true);

    /** Parses a {@code sort} parameter; {@code null} or blank is {@link #NEWEST_FIRST}. */
    public static ProductSort parse(String sort) {
        if (sort == null || sort.isBlank()) {
            return NEWEST_FIRST;
        }
        String[] parts = sort.strip().split("[, ]", -1);
        if (parts.length > 2) {
            throw invalidSort(sort);
        }
        Field field = fieldOf(parts[0], sort);
        boolean descending = false;
        if (parts.length == 2) {
            String direction = parts[1].toLowerCase(Locale.ROOT);
            if (direction.equals("desc")) {
                descending = true;
            } else if (!direction.equals("asc")) {
                throw invalidSort(sort);
            }
        }
        return new ProductSort(field, descending);
    }

    private static Field fieldOf(String name, String sort) {
        if (name.equals("name") || name.startsWith("name.")) {
            return Field.NAME;
        }
        switch (name) {
            case "price":
                return Field.PRICE;
            case "createdAt":
                return Field.CREATED_AT;
            case "relevance":
                return Field.RELEVANCE;
            default:
                throw invalidSort(sort);
        }
    }

    private static IllegalArgumentException invalidSort(String sort) {
        return new IllegalArgumentException("Cannot sort by '" + sort
                + "'. Sort by price, name, createdAt or relevance, optionally followed by ,asc or ,desc.");
    }
}
