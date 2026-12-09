package com.shopcentral.monolith.pricing.domain;

import com.shopcentral.monolith.catalog.domain.Sku;
import com.shopcentral.monolith.shared.domain.Money;

import java.util.List;
import java.util.Objects;

/**
 * One price row: a SKU's amount in one currency, for the scopes it names. A base price has the one scope
 * {@link PriceScope.Base}; {@code EARBUDS-BLK-INR-CG-VIP-CH-IN-WEB} has a customer group and a channel.
 *
 * @param recurrencePolicyKey {@code monthly} for a Subscribe &amp; Save price, {@code null} for a one-time price
 * @param timeLimited         whether the row has a validity window; CJ-11 evaluates windows, until then such
 *                            rows are never selected
 */
public record Price(String key, Sku sku, Money value, List<PriceScope> scopes, String recurrencePolicyKey,
                   boolean timeLimited) {

    public Price {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(sku, "sku");
        Objects.requireNonNull(value, "value");
        if (value.isNegative()) {
            throw new IllegalArgumentException("Price " + key + " is negative: " + value);
        }
        scopes = List.copyOf(scopes);
        if (scopes.isEmpty()) {
            scopes = List.of(new PriceScope.Base());
        }
        if (scopes.size() > 1 && scopes.contains(new PriceScope.Base())) {
            throw new IllegalArgumentException("Price " + key + " is a base price and scoped at once");
        }
    }

    /** A one-time, open-ended price with these scopes. */
    public static Price of(String key, String sku, Money value, PriceScope... scopes) {
        return new Price(key, Sku.of(sku), value, List.of(scopes), null, false);
    }

    // TODO(lab-2.4): two questions a price answers through its scopes, without knowing which scopes they are.

    /** The sum of the scope weights: the higher, the more specific. */
    public int specificity() {
        throw new UnsupportedOperationException("TODO(lab-2.4)");
    }

    /** Whether this row is a candidate in {@code context} for a one-time ({@code null}) or recurring price. */
    public boolean isCandidate(PriceContext context, String recurrencePolicy) {
        throw new UnsupportedOperationException("TODO(lab-2.4)");
    }
}
