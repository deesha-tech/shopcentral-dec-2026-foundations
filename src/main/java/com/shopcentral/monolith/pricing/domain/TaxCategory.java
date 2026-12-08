package com.shopcentral.monolith.pricing.domain;

/** The seed's tax categories. A product names one; each country taxes each category at its own rate. */
public enum TaxCategory {

    STANDARD("standard"), APPAREL("apparel"), FOOD("food"), BOOKS("books");

    private final String key;

    TaxCategory(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }

    public static TaxCategory fromKey(String key) {
        for (TaxCategory category : values()) {
            if (category.key.equals(key)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Unknown tax category '" + key + "'");
    }
}
