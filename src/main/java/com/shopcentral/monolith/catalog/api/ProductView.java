package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.shared.api.MoneyView;

/**
 * The card and PDP headline of every product route (contract §3.1). Localised fields are resolved for the
 * request's locale. Until CJ-04, {@code price} is the base price in the request's currency, {@code originalPrice}
 * is set only for a bundle, and the recurring prices are {@code null}. {@code priceValidUntil} arrives with
 * limited-time prices in CJ-11.
 */
public record ProductView(String key, String name, String slug, MoneyView price, MoneyView originalPrice,
                          MoneyView recurringPrice, MoneyView recurringOriginalPrice, String imageUrl,
                          String description, String masterSku, boolean isBundle, boolean subscribable) {
}
