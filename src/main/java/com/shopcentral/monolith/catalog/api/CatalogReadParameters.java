package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.catalog.application.ProjectService;
import com.shopcentral.monolith.catalog.application.StoreService;
import com.shopcentral.monolith.catalog.domain.Store;
import com.shopcentral.monolith.shared.http.HttpProblem;
import com.shopcentral.monolith.shared.http.Request;

import java.util.Currency;
import java.util.List;

/**
 * Reads {@code store}, {@code priceCurrency} and {@code locale} (contract §1.4). Pre-built.
 *
 * <ul>
 *   <li>{@code store}: none by default; an unknown key is {@code 422}.</li>
 *   <li>{@code priceCurrency}: the store's currency, else the default store's ({@code INR}); one the project does
 *       not trade in is {@code 422}.</li>
 *   <li>{@code locale}: the store's first language, else {@code en-IN}; never an error, text resolves by
 *       fallback.</li>
 * </ul>
 *
 * <p>{@code priceCountry}, {@code priceChannel} and {@code priceCustomerGroup} are accepted and ignored until CJ-04
 * selects the price a shopper pays.
 */
final class CatalogReadParameters {

    static final String DEFAULT_LOCALE = "en-IN";
    static final String DEFAULT_CURRENCY = "INR";

    private final StoreService storeService;
    private final ProjectService projectService;

    CatalogReadParameters(StoreService storeService, ProjectService projectService) {
        this.storeService = storeService;
        this.projectService = projectService;
    }

    CatalogRead read(Request request) {
        Store store = null;
        String storeKey = request.queryParam("store").orElse(null);
        if (storeKey != null && !storeKey.isBlank()) {
            store = storeService.findByKey(storeKey).orElseThrow(() ->
                    new HttpProblem(422, "Unknown store", "No store with key '" + storeKey + "'."));
        }
        String locale = request.queryParam("locale").orElse(null);
        if (locale == null || locale.isBlank()) {
            locale = store == null ? DEFAULT_LOCALE : store.defaultLanguage();
        }
        return new CatalogRead(store == null ? null : store.key(), currency(request, store), locale);
    }

    private Currency currency(Request request, Store store) {
        String code = request.queryParam("priceCurrency").orElse(null);
        if (code == null || code.isBlank()) {
            return store == null ? Currency.getInstance(DEFAULT_CURRENCY) : store.currency();
        }
        List<String> allowed = projectService.current().currencies();
        if (!allowed.contains(code)) {
            throw new HttpProblem(422, "Unsupported currency",
                    "Currency '" + code + "' is not one of " + allowed + ".");
        }
        return Currency.getInstance(code);
    }
}
