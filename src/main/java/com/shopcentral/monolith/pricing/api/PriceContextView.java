package com.shopcentral.monolith.pricing.api;

/**
 * The JSON body of {@code GET /api/price-context}. {@code customerGroupId} repeats the key (bff-java returned a
 * commercetools id). {@code at} and {@code limitedTimePrices} arrive with the clock in CJ-11.
 */
public record PriceContextView(String currency, String country, String channel, String customerGroupId,
                               String customerGroupKey, boolean signedIn, String storeKey) {
}
