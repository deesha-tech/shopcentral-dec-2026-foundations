package com.shopcentral.monolith.pricing.domain;

import com.shopcentral.monolith.catalog.domain.Sku;

import java.util.List;

/**
 * Contract §15.1: from a SKU's price rows, the one that applies in a context. Candidates match the currency,
 * the recurrence policy and every one of their scopes; the most specific candidate wins.
 */
public final class PriceSelector {

    private PriceSelector() {
    }

    /** The selected one-time price, or {@code null} when no row applies. */
    public static Price select(List<Price> rows, Sku sku, PriceContext context) {
        return select(rows, sku, context, null);
    }

    /** The selected price for a recurrence policy ({@code null} for one-time), or {@code null}. */
    public static Price select(List<Price> rows, Sku sku, PriceContext context, String recurrencePolicy) {
        // TODO(lab-2.5): most specific wins. Walk the rows, skip those for another SKU and those that are not
        //  candidates, and keep the one with the highest specificity. No candidate: null.
        throw new UnsupportedOperationException("TODO(lab-2.5)");
    }
}
