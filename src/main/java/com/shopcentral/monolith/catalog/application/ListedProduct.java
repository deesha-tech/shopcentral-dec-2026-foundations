package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.pricing.application.ProductPrice;
import com.shopcentral.monolith.shared.domain.Money;

/** A product on a listing with its card price in the request's price context, computed once per request. */
public record ListedProduct(Product product, ProductPrice price) {

    /** The card price, or {@code null} when the product has none in the currency. */
    public Money cardAmount() {
        return price.price();
    }
}
