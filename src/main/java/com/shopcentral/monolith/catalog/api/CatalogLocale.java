package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.catalog.application.StoreService;
import com.shopcentral.monolith.catalog.domain.Store;
import com.shopcentral.monolith.pricing.domain.PriceContext;
import com.shopcentral.monolith.shared.http.Request;

/**
 * The {@code locale} of a catalog read (contract §1.4): the parameter when given, else the store's first language,
 * else the project default {@code en-IN}. Never an error: text resolves by fallback.
 */
final class CatalogLocale {

    static final String DEFAULT_LOCALE = "en-IN";

    private final StoreService storeService;

    CatalogLocale(StoreService storeService) {
        this.storeService = storeService;
    }

    String of(Request request, PriceContext context) {
        String locale = request.queryParam("locale").orElse(null);
        if (locale != null && !locale.isBlank()) {
            return locale;
        }
        if (context.storeKey() != null) {
            Store store = storeService.findByKey(context.storeKey()).orElse(null);
            if (store != null) {
                return store.defaultLanguage();
            }
        }
        return DEFAULT_LOCALE;
    }
}
