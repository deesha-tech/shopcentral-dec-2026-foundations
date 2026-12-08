package com.shopcentral.monolith.pricing.application;

import com.shopcentral.monolith.shared.domain.Money;

/**
 * A price as the catalogue shows it: the effective {@code price}, and the {@code originalPrice} to strike through
 * when a discount lowered it. Both {@code null} when there is no price.
 */
public record ProductPrice(Money price, Money originalPrice) {

    private static final ProductPrice NONE = new ProductPrice(null, null);

    public static ProductPrice none() {
        return NONE;
    }

    public boolean exists() {
        return price != null;
    }
}
