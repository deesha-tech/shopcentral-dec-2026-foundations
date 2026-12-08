package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.catalog.application.StoreService;
import com.shopcentral.monolith.shared.http.HttpApi;
import com.shopcentral.monolith.shared.http.HttpProblem;
import com.shopcentral.monolith.shared.http.Routes;

import java.util.stream.Collectors;

/** {@code GET /api/stores} and {@code GET /api/stores/{key}}. */
public final class StoreRoutes implements Routes {

    private final StoreService storeService;

    public StoreRoutes(StoreService storeService) {
        this.storeService = storeService;
    }

    @Override
    public void register(HttpApi api) {
        api.get("/api/stores", request -> storeService.listStores().stream()
                .map(StoreViewMapper::toView)
                .collect(Collectors.toList()));
        api.get("/api/stores/{key}", request -> {
            String key = request.pathParam("key");
            return storeService.findByKey(key)
                    .map(StoreViewMapper::toView)
                    .orElseThrow(() -> HttpProblem.notFound("store-not-found", "Store not found",
                            "No store with key '" + key + "'."));
        });
    }
}
