package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.DistributionChannel;
import com.shopcentral.monolith.catalog.domain.Store;
import com.shopcentral.monolith.catalog.domain.SupplyChannel;

import java.util.List;

/** The active store and what the storefront needs around it: every store key, and the store's channels. */
public record StoreContext(Store activeStore, List<String> availableStoreKeys,
                           List<DistributionChannel> distributionChannels, List<SupplyChannel> supplyChannels) {

    public StoreContext {
        availableStoreKeys = List.copyOf(availableStoreKeys);
        distributionChannels = List.copyOf(distributionChannels);
        supplyChannels = List.copyOf(supplyChannels);
    }
}
