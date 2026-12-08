package com.shopcentral.monolith.pricing.domain;

import java.util.Currency;
import java.util.Objects;

/**
 * The context a price is selected in: the currency, and optionally a country, a distribution channel and a
 * customer group. {@code null} means "not given": a price scoped to a country never matches a context without one.
 *
 * @param storeKey the store the context was taken from, or {@code null}; reported, not used for selection
 */
public record PriceContext(Currency currency, String country, String channelKey, String customerGroupKey,
                           String storeKey) {

    public PriceContext {
        Objects.requireNonNull(currency, "currency");
    }

    /** Only a currency: the base price. */
    public static PriceContext of(String currencyCode) {
        return new PriceContext(Currency.getInstance(currencyCode), null, null, null, null);
    }

    public PriceContext withCountry(String country) {
        return new PriceContext(currency, country, channelKey, customerGroupKey, storeKey);
    }

    public PriceContext withChannel(String channelKey) {
        return new PriceContext(currency, country, channelKey, customerGroupKey, storeKey);
    }

    public PriceContext withCustomerGroup(String customerGroupKey) {
        return new PriceContext(currency, country, channelKey, customerGroupKey, storeKey);
    }
}
