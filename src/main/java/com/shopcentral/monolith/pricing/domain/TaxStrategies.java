package com.shopcentral.monolith.pricing.domain;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The tax strategy as classes: one class per country, registered by country code. Open for extension: a new
 * country is a new class and one line here, and each class can grow its own state and tests. This is the form
 * the cart uses from CJ-07.
 */
public final class TaxStrategies {

    private final Map<String, TaxStrategy> byCountry = new LinkedHashMap<>();

    public TaxStrategies(List<TaxStrategy> strategies) {
        for (TaxStrategy strategy : strategies) {
            if (byCountry.put(strategy.country(), strategy) != null) {
                throw new IllegalArgumentException("Two tax strategies for " + strategy.country());
            }
        }
    }

    public static TaxStrategies shopCentral() {
        // TODO(lab-4.4): register UkVat and GermanMwSt beside IndianGst.
        return new TaxStrategies(List.of(new IndianGst()));
    }

    public TaxStrategy forCountry(String country) {
        TaxStrategy strategy = byCountry.get(country);
        if (strategy == null) {
            throw new IllegalArgumentException("No tax rules for country '" + country + "'");
        }
        return strategy;
    }
}
