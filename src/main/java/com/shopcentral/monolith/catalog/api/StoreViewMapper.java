package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.catalog.domain.Store;

/** Domain to view. The name is resolved in the store's default language, so the view carries plain text. */
final class StoreViewMapper {

    private StoreViewMapper() {
    }

    static StoreView toView(Store store) {
        return new StoreView(store.key(), store.name().resolve(store.defaultLanguage()), store.languages(),
                store.countries(), store.channelKeys());
    }
}
