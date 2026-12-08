package com.shopcentral.monolith.pricing.domain;

import com.shopcentral.monolith.catalog.domain.Sku;
import com.shopcentral.monolith.shared.domain.Money;

import java.util.Objects;

/**
 * The base price of one SKU in one currency: a seed price row with no country, channel, customer group,
 * validity or recurrence. Every sellable SKU has one per currency it is sold in. CJ-04 adds the scoped prices
 * and the rule that picks the right one for a shopper.
 */
public record BasePrice(Sku sku, Money value) {

    public BasePrice {
        Objects.requireNonNull(sku, "sku");
        Objects.requireNonNull(value, "value");
    }
}
