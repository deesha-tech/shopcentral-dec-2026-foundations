package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.catalog.application.StoreContext;
import com.shopcentral.monolith.catalog.application.StoreContextService;
import com.shopcentral.monolith.catalog.domain.DistributionChannel;
import com.shopcentral.monolith.catalog.domain.Store;
import com.shopcentral.monolith.catalog.domain.SupplyChannel;
import com.shopcentral.monolith.shared.http.HttpApi;
import com.shopcentral.monolith.shared.http.Routes;

import java.util.ArrayList;
import java.util.List;

/** {@code GET /api/store-context?store=}: the active store, its region and its channels. */
public final class StoreContextRoutes implements Routes {

    private final StoreContextService storeContextService;

    public StoreContextRoutes(StoreContextService storeContextService) {
        this.storeContextService = storeContextService;
    }

    @Override
    public void register(HttpApi api) {
        api.get("/api/store-context", request ->
                toView(storeContextService.contextFor(request.queryParam("store").orElse(null))));
    }

    private static StoreContextView toView(StoreContext context) {
        Store store = context.activeStore();
        return new StoreContextView(store.key(), store.name().resolve(store.defaultLanguage()),
                context.availableStoreKeys(), store.languages(), store.countries(),
                distributionKeys(context), store.currency().getCurrencyCode(), store.timeZone(), supplyKeys(context));
    }

    private static List<String> distributionKeys(StoreContext context) {
        List<String> keys = new ArrayList<>();
        for (DistributionChannel channel : context.distributionChannels()) {
            keys.add(channel.key());
        }
        return keys;
    }

    private static List<String> supplyKeys(StoreContext context) {
        List<String> keys = new ArrayList<>();
        for (SupplyChannel channel : context.supplyChannels()) {
            keys.add(channel.key());
        }
        return keys;
    }
}
