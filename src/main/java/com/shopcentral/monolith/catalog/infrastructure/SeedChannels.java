package com.shopcentral.monolith.catalog.infrastructure;

import com.shopcentral.monolith.catalog.domain.Channel;
import com.shopcentral.monolith.catalog.domain.DistributionChannel;
import com.shopcentral.monolith.catalog.domain.Fulfilment;
import com.shopcentral.monolith.catalog.domain.SupplyChannel;
import com.shopcentral.monolith.shared.domain.LocalizedString;

import java.util.List;

/**
 * The seeded channels: per store, its web shop, its warehouse and its pickup stores, in seed order. Like
 * {@link SeedStores}, hard-coded until CJ-06 loads the seed files into in-memory repositories.
 */
public final class SeedChannels {

    private SeedChannels() {
    }

    // TODO(lab-1.6): once the static factories of step 1.2 work, build the same ten channels with them:
    //  Channel.distribution(key, storeKey, englishName), Channel.warehouse(...) and Channel.pickupStore(...).
    //  Then delete the four imports the constructors needed and the helper en(...).
    public static List<Channel> all() {
        return List.of(
                new DistributionChannel("in-web", "shopcentral-in", en("ShopCentral India Online")),
                new SupplyChannel("in-mumbai-dc", "shopcentral-in", en("Mumbai Distribution Centre"),
                        Fulfilment.DELIVERY),
                new SupplyChannel("in-mumbai-store", "shopcentral-in", en("ShopCentral Store, Bandra"),
                        Fulfilment.PICKUP),
                new SupplyChannel("in-bengaluru-store", "shopcentral-in", en("ShopCentral Store, Indiranagar"),
                        Fulfilment.PICKUP),
                new DistributionChannel("uk-web", "shopcentral-uk", en("ShopCentral UK Online")),
                new SupplyChannel("uk-manchester-dc", "shopcentral-uk", en("Manchester Distribution Centre"),
                        Fulfilment.DELIVERY),
                new SupplyChannel("uk-london-store", "shopcentral-uk", en("ShopCentral Store, London"),
                        Fulfilment.PICKUP),
                new DistributionChannel("de-web", "shopcentral-de", en("ShopCentral Germany Online")),
                new SupplyChannel("de-berlin-dc", "shopcentral-de", en("Berlin Distribution Centre"),
                        Fulfilment.DELIVERY),
                new SupplyChannel("de-berlin-store", "shopcentral-de", en("ShopCentral Store, Berlin"),
                        Fulfilment.PICKUP));
    }

    private static LocalizedString en(String name) {
        return LocalizedString.of("en", name);
    }
}
