package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.Store;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code GET /api/store-context}: the active store. Never fails on a bad key; an absent or unknown key falls back
 * to the default store.
 */
public final class StoreContextService {

    public static final String DEFAULT_STORE_KEY = "shopcentral-in";

    private final StoreService storeService;
    private final ChannelService channelService;

    public StoreContextService(StoreService storeService, ChannelService channelService) {
        this.storeService = storeService;
        this.channelService = channelService;
    }

    public StoreContext contextFor(String requestedStoreKey) {
        Store active = null;
        List<String> keys = new ArrayList<>();
        for (Store store : storeService.listStores()) {
            keys.add(store.key());
            if (store.key().equals(requestedStoreKey)) {
                active = store;
            }
        }
        if (active == null) {
            active = defaultStore();
        }
        return new StoreContext(active, keys, channelService.distributionChannelsOf(active),
                channelService.supplyChannelsOf(active));
    }

    private Store defaultStore() {
        for (Store store : storeService.listStores()) {
            if (store.key().equals(DEFAULT_STORE_KEY)) {
                return store;
            }
        }
        throw new IllegalStateException("The default store " + DEFAULT_STORE_KEY + " is not seeded");
    }
}
