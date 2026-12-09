package com.shopcentral.monolith.pricing.api;

import com.shopcentral.monolith.pricing.domain.PriceContext;
import com.shopcentral.monolith.shared.http.HttpApi;
import com.shopcentral.monolith.shared.http.Routes;

/**
 * {@code GET /api/price-context}: the price-selection tuple the catalogue applies, so the storefront can show why
 * a price changed. Until sign-in exists (CJ-14) every shopper is a guest: no customer group, not signed in.
 */
public final class PriceContextRoutes implements Routes {

    private final PriceContextParameters parameters;

    public PriceContextRoutes(PriceContextParameters parameters) {
        this.parameters = parameters;
    }

    @Override
    public void register(HttpApi api) {
        api.get("/api/price-context", request -> toView(parameters.forPriceContextRoute(request)));
    }

    private static PriceContextView toView(PriceContext context) {
        return new PriceContextView(context.currency().getCurrencyCode(), context.country(), context.channelKey(),
                context.customerGroupKey(), context.customerGroupKey(), false, context.storeKey());
    }
}
