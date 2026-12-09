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
        //  Until you do, this body answers as CJ-03 did, so the catalogue keeps working: the base price (the row
        //  with no scope, no validity window and no recurrence) in the context's currency, and never a
        //  recurring price. Replace the whole body.
        if (recurrencePolicy != null) {
            return null;
        }
        for (Price row : rows) {
            if (row.sku().equals(sku) && row.scopes().equals(List.of(new PriceScope.Base()))
                    && row.recurrencePolicyKey() == null && !row.timeLimited()
                    && row.value().currency().equals(context.currency())) {
                return row;
            }
        }
        return null;
    }
}
