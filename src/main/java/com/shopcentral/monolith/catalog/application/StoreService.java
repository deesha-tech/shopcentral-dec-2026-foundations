package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.Store;

import java.util.List;
import java.util.Optional;

/** The stores use case: list them, find one by key. CJ-05 replaces the list with a repository port. */
public final class StoreService {

    private final List<Store> stores;

    public StoreService(List<Store> stores) {
        this.stores = List.copyOf(stores);
    }

    public List<Store> listStores() {
        return stores;
    }

    public Optional<Store> findByKey(String key) {
        return stores.stream().filter(store -> store.key().equals(key)).findFirst();
    }
}
