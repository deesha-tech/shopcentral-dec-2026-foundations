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
 * {@code priceCountry}, {@code priceChannel} and, on catalog reads, {@code priceCustomerGroup}. Absent values
 * default from the store; invalid ones are {@code 422}. Pre-built.
 *
 * <p>For now the checks throw HTTP problems straight from the api layer. CJ-05 moves them into the application
 * layer as domain exceptions and translates them at the boundary.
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

    /**
     * The context for {@code /api/price-context}: an absent channel defaults to the store's web shop (§4.1), and
     * the customer group comes only from the session (none until CJ-14).
     */
    public PriceContext forPriceContextRoute(Request request) {
        return read(request, null, true);
    }

    /**
     * The context for catalog reads: an absent channel stays absent (§1.4); {@code priceCustomerGroup} is the
     * testing lever for member prices. It is not checked: an unknown group simply matches no member price.
     */
    public PriceContext forCatalogRead(Request request) {
        return read(request, param(request, "priceCustomerGroup"), false);
    }

    private PriceContext read(Request request, String customerGroup, boolean channelFromStore) {
        String storeKey = param(request, "store");
        Store store = storeKey == null ? null : requireStore(storeKey);
        String currency = param(request, "priceCurrency");
        String resolvedCurrency = requireCurrency(currency != null ? currency : defaultCurrency(store));
        String country = param(request, "priceCountry");
        String resolvedCountry = country != null ? country : store != null ? store.countries().get(0) : null;
        if (resolvedCountry != null) {
            requireCountry(resolvedCountry);
        }
        String resolvedChannel = param(request, "priceChannel");
        if (resolvedChannel == null && channelFromStore && store != null) {
            resolvedChannel = webShopOf(store);
        }
        if (resolvedChannel != null) {
            requireDistributionChannel(resolvedChannel);
        }
        return new PriceContext(Currency.getInstance(resolvedCurrency), resolvedCountry, resolvedChannel,
                customerGroup, store == null ? null : store.key());
    }

    private Store requireStore(String storeKey) {
        return storeService.findByKey(storeKey).orElseThrow(() ->
                new HttpProblem(422, "Unknown store", "No store with key '" + storeKey + "'."));
    }

    private String defaultCurrency(Store store) {
        Store defaults = store != null ? store
                : storeService.findByKey(StoreContextService.DEFAULT_STORE_KEY).orElseThrow();
        return defaults.currency().getCurrencyCode();
    }

    private String requireCurrency(String currency) {
        List<String> allowed = projectService.current().currencies();
        if (!allowed.contains(currency)) {
            throw new HttpProblem(422, "Unsupported currency", "Currency '" + currency + "' is not one of "
                    + allowed + ".");
        }
        return currency;
    }

    private void requireCountry(String country) {
        List<String> allowed = projectService.current().countries();
        if (!allowed.contains(country)) {
            throw new HttpProblem(422, "Unsupported country", "Country '" + country + "' is not one of "
                    + allowed + ".");
        }
    }

    private void requireDistributionChannel(String channelKey) {
        Channel channel = channelService.findByKey(channelKey);
        if (channel == null) {
            throw new HttpProblem(422, "Unknown channel", "No channel with key '" + channelKey + "'.");
        }
        if (!(channel instanceof DistributionChannel)) {
            throw new HttpProblem(422, "Unknown channel",
                    "Channel '" + channelKey + "' is a supply channel, not a distribution channel.");
        }
    }

    private String webShopOf(Store store) {
        List<DistributionChannel> webShops = channelService.distributionChannelsOf(store);
        return webShops.isEmpty() ? null : webShops.get(0).key();
    }

    static String param(Request request, String name) {
        String value = request.queryParam(name).orElse(null);
        return value == null || value.isBlank() ? null : value;
    }
}
