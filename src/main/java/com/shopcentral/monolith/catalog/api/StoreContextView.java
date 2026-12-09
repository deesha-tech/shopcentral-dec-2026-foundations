package com.shopcentral.monolith.catalog.api;

import java.util.List;

/** The JSON body of {@code GET /api/store-context}. {@code currency}, {@code timeZone} and the supply channels are
 * ShopCentral additions to the bff-java shape. */
public record StoreContextView(String activeStoreKey, String activeStoreName, List<String> availableStoreKeys,
                               List<String> languages, List<String> countries, List<String> distributionChannelKeys,
                               String currency, String timeZone, List<String> supplyChannelKeys) {
}
