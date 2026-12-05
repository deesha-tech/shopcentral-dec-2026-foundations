package com.shopcentral.monolith.catalog.api;

import java.util.List;

/** The JSON body of a store in {@code GET /api/stores} and {@code /api/stores/{key}}: the bff-java shape. */
public record StoreView(String key, String name, List<String> languages, List<String> countries,
                        List<String> channelKeys) {
}
