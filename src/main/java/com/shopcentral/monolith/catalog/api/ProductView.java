package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.shared.api.MoneyView;

/**
 * The card and PDP headline of every product route (contract §3.1). Localised fields are resolved for the
 * request's locale. {@code priceValidUntil} arrives with limited-time prices in CJ-11.
 */
public record ProductView(String key, String name, String slug, MoneyView price, MoneyView originalPrice,
                          MoneyView recurringPrice, MoneyView recurringOriginalPrice, String imageUrl,
                          String description, String masterSku, boolean isBundle, boolean subscribable) {
}
