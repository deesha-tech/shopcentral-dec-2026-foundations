package com.shopcentral.monolith.pricing.application;

import com.shopcentral.monolith.catalog.domain.Bundle;
import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.shared.domain.Money;

import java.util.List;

/**
 * A bundle's roll-up (contract §15.4): Σ component price × quantity, less the bundle's saving. All three amounts
 * are {@code null} when a component has no price in the currency.
 */
public record BundlePrice(Money totalPrice, Money componentsTotal, Money savings, List<ComponentPrice> components) {

    public BundlePrice {
        components = List.copyOf(components);
    }

    /** One component with its product and the effective price of its SKU. */
    public record ComponentPrice(Bundle.Component component, Product product, ProductPrice price) {
    }
}
