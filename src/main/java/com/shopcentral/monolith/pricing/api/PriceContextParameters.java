package com.shopcentral.monolith.pricing.api;

import com.shopcentral.monolith.catalog.application.ChannelService;
import com.shopcentral.monolith.catalog.application.ProjectService;
import com.shopcentral.monolith.catalog.application.StoreContextService;
import com.shopcentral.monolith.catalog.application.StoreService;
import com.shopcentral.monolith.catalog.domain.Channel;
import com.shopcentral.monolith.catalog.domain.DistributionChannel;
import com.shopcentral.monolith.catalog.domain.Store;
import com.shopcentral.monolith.pricing.domain.PriceContext;
import com.shopcentral.monolith.shared.http.HttpProblem;
import com.shopcentral.monolith.shared.http.Request;

import java.util.Currency;
import java.util.List;

/**
 * Reads the price context from the query (contract §1.4): {@code store}, {@code priceCurrency},
 * {@code priceCountry}, {@code priceChannel}. Absent values default from the store; invalid ones are {@code 422}.
 *
 * <p>For now the checks throw HTTP problems directly. CJ-04 moves them into the application layer as domain
 * exceptions and translates them here, at the boundary.
 */
public final class PriceContextParameters {

    private final StoreService storeService;
    private final ChannelService channelService;
    private final ProjectService projectService;

    public PriceContextParameters(StoreService storeService, ChannelService channelService,
                                  ProjectService projectService) {
        this.storeService = storeService;
        this.channelService = channelService;
        this.projectService = projectService;
    }

    public PriceContext read(Request request) {
        Store store = null;
        String storeKey = param(request, "store");
        if (storeKey != null) {
            store = storeService.findByKey(storeKey).orElseThrow(() -> HttpProblem.unprocessable(
                    "unknown-store", "Unknown store", "No store with key '" + storeKey + "'."));
        }
        Store defaults = store != null ? store
                : storeService.findByKey(StoreContextService.DEFAULT_STORE_KEY).orElseThrow();

        String currency = param(request, "priceCurrency");
        if (currency == null) {
            currency = defaults.currency().getCurrencyCode();
        }
        if (!projectService.current().currencies().contains(currency)) {
            throw HttpProblem.unprocessable("unsupported-currency", "Unsupported currency",
                    "Currency '" + currency + "' is not one of " + projectService.current().currencies() + ".");
        }

        String country = param(request, "priceCountry");
        if (country == null && store != null) {
            country = store.countries().get(0);
        }
        if (country != null && !projectService.current().countries().contains(country)) {
            throw HttpProblem.unprocessable("unsupported-country", "Unsupported country",
                    "Country '" + country + "' is not one of " + projectService.current().countries() + ".");
        }

        String channel = param(request, "priceChannel");
        if (channel == null && store != null) {
            List<DistributionChannel> webShops = channelService.distributionChannelsOf(store);
            channel = webShops.isEmpty() ? null : webShops.get(0).key();
        }
        if (channel != null && !(channelService.findByKey(channel) instanceof DistributionChannel)) {
            Channel found = channelService.findByKey(channel);
            throw HttpProblem.unprocessable("unknown-channel", "Unknown channel", found == null
                    ? "No channel with key '" + channel + "'."
                    : "Channel '" + channel + "' is a supply channel, not a distribution channel.");
        }

        return new PriceContext(Currency.getInstance(currency), country, channel, null,
                store == null ? null : store.key());
    }

    private static String param(Request request, String name) {
        String value = request.queryParam(name).orElse(null);
        return value == null || value.isBlank() ? null : value;
    }
}
