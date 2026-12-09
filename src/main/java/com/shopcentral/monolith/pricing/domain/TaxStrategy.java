package com.shopcentral.monolith.pricing.domain;

import com.shopcentral.monolith.shared.domain.Money;

/**
 * The strategy pattern: one interface, one implementation per country, chosen at run time by the tax country.
 * Callers ask "how much tax is in this amount?" and never see which country's rules answered.
 *
 * <p>ShopCentral's prices include tax (contract §15.6). For an amount {@code A} and a rate in permyriad
 * {@code r}, the tax inside it is {@code A − round(A × 10000 / (10000 + r))}, rounded half-even.
 */
public interface TaxStrategy {

    /** The ISO country code this strategy taxes for. */
    String country();

    /** The rate for a category, in permyriad: 1800 is 18 %. */
    int ratePermyriad(TaxCategory category);

    // TODO(lab-4.1): write the default method once, for every country. net = gross × 10000 / (10000 + rate),
    //  divided at the amount's scale with RoundingMode.HALF_EVEN, in a private static helper netOf(gross,
    //  ratePermyriad); the tax is gross minus net.

    /** The tax included in {@code gross}. */
    default Money taxIncludedIn(Money gross, TaxCategory category) {
        throw new UnsupportedOperationException("TODO(lab-4.1)");
    }
}
