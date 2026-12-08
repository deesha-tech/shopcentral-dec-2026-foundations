package com.shopcentral.monolith.catalog.infrastructure;

import com.shopcentral.monolith.catalog.domain.Channel;

import java.util.List;

/**
 * The seeded channels: per store, its web shop, its warehouse and its pickup stores, in seed order. Like
 * {@link SeedStores}, hard-coded until CJ-05 loads the seed files into in-memory repositories.
 */
public final class SeedChannels {

    private SeedChannels() {
    }

    public static List<Channel> all() {
        return List.of(
                Channel.distribution("in-web", "shopcentral-in", "ShopCentral India Online"),
                Channel.warehouse("in-mumbai-dc", "shopcentral-in", "Mumbai Distribution Centre"),
                Channel.pickupStore("in-mumbai-store", "shopcentral-in", "ShopCentral Store, Bandra"),
                Channel.pickupStore("in-bengaluru-store", "shopcentral-in", "ShopCentral Store, Indiranagar"),
                Channel.distribution("uk-web", "shopcentral-uk", "ShopCentral UK Online"),
                Channel.warehouse("uk-manchester-dc", "shopcentral-uk", "Manchester Distribution Centre"),
                Channel.pickupStore("uk-london-store", "shopcentral-uk", "ShopCentral Store, London"),
                Channel.distribution("de-web", "shopcentral-de", "ShopCentral Germany Online"),
                Channel.warehouse("de-berlin-dc", "shopcentral-de", "Berlin Distribution Centre"),
                Channel.pickupStore("de-berlin-store", "shopcentral-de", "ShopCentral Store, Berlin"));
    }
}
