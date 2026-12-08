package com.shopcentral.monolith.pricing.domain;

import com.shopcentral.monolith.catalog.domain.Sku;
import com.shopcentral.monolith.shared.domain.Money;

import java.util.Collection;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;

/**
 * The base price list: SKU, then currency, to price. A map of maps, because a price is found by two keys.
 * Built once from the seed; refuses two base prices for the same SKU and currency.
 */
public final class BasePrices {

    private final Map<Sku, Map<Currency, Money>> bySku = new HashMap<>();

    public BasePrices(Collection<BasePrice> prices) {
        for (BasePrice price : prices) {
            Map<Currency, Money> byCurrency = bySku.get(price.sku());
            if (byCurrency == null) {
                byCurrency = new HashMap<>();
                bySku.put(price.sku(), byCurrency);
            }
            Currency currency = price.value().currency();
            if (byCurrency.put(currency, price.value()) != null) {
                throw new IllegalArgumentException("Two base prices for " + price.sku() + " in " + currency);
            }
        }
    }

    /** The base price of {@code sku} in {@code currency}, or {@code null} when it is not sold in that currency. */
    public Money find(Sku sku, Currency currency) {
        Map<Currency, Money> byCurrency = bySku.get(sku);
        return byCurrency == null ? null : byCurrency.get(currency);
    }
}
