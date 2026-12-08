package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.Money;

import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * What a bundle product contains (contract §15.4): component SKUs with quantities, in declared order, and the
 * saving per currency.
 */
public record Bundle(List<Component> components, Map<Currency, Money> savings) {

    public Bundle {
        components = List.copyOf(components);
        savings = Map.copyOf(savings);
        if (components.isEmpty()) {
            throw new IllegalArgumentException("A bundle has at least one component");
        }
    }

    /** The saving in {@code currency}, or {@code null} when the bundle has none there. */
    public Money savingIn(Currency currency) {
        return savings.get(currency);
    }

    /** One line of a bundle: {@code quantity} units of {@code sku}, a variant of {@code productKey}. */
    public record Component(String productKey, Sku sku, int quantity) {

        public Component {
            Objects.requireNonNull(productKey, "productKey");
            Objects.requireNonNull(sku, "sku");
            if (quantity < 1) {
                throw new IllegalArgumentException("A bundle component has at least one unit, not " + quantity);
            }
        }
    }
}
