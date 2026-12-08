package com.shopcentral.monolith.pricing.domain;

import java.util.Objects;

/**
 * Who a price is for. A sealed interface: these four records are the only scopes there are, and the compiler
 * knows it, so code that handles all four is complete.
 *
 * <p>Precedence (contract §15.1): a customer-group price beats one without, then a channel price beats one
 * without, then a country price beats one without. Giving the scopes the weights 4, 2 and 1 and adding them up
 * per price compares exactly in that order: group alone (4) beats channel and country together (3).
 */
// TODO(lab-2.1): seal the interface. The four records are nested in this file, so no permits clause is needed.
public interface PriceScope {

    /** This scope's weight in the precedence sum. */
    int weight();

    /** Whether a price with this scope may be used in {@code context}. */
    boolean appliesTo(PriceContext context);

    // TODO(lab-2.2): the weights. Base 0, Country 1, Channel 2, CustomerGroup 4.
    // TODO(lab-2.3): appliesTo. Base applies everywhere; each of the others applies when its own value equals
    //  the context's, with the scope's value on the left of equals, because the context's may be null.

    /** No scope: the fallback price every context may use. */
    record Base() implements PriceScope {

        @Override
        public int weight() {
            throw new UnsupportedOperationException("TODO(lab-2.2)");
        }

        @Override
        public boolean appliesTo(PriceContext context) {
            throw new UnsupportedOperationException("TODO(lab-2.3)");
        }
    }

    /** A price for one country, such as {@code IN}. */
    record Country(String code) implements PriceScope {

        public Country {
            Objects.requireNonNull(code, "code");
        }

        @Override
        public int weight() {
            throw new UnsupportedOperationException("TODO(lab-2.2)");
        }

        @Override
        public boolean appliesTo(PriceContext context) {
            throw new UnsupportedOperationException("TODO(lab-2.3)");
        }
    }

    /** A web-only price, for one distribution channel such as {@code in-web}. */
    record Channel(String channelKey) implements PriceScope {

        public Channel {
            Objects.requireNonNull(channelKey, "channelKey");
        }

        @Override
        public int weight() {
            throw new UnsupportedOperationException("TODO(lab-2.2)");
        }

        @Override
        public boolean appliesTo(PriceContext context) {
            throw new UnsupportedOperationException("TODO(lab-2.3)");
        }
    }

    /** A member price, for one customer group such as {@code vip}. */
    record CustomerGroup(String groupKey) implements PriceScope {

        public CustomerGroup {
            Objects.requireNonNull(groupKey, "groupKey");
        }

        @Override
        public int weight() {
            throw new UnsupportedOperationException("TODO(lab-2.2)");
        }

        @Override
        public boolean appliesTo(PriceContext context) {
            throw new UnsupportedOperationException("TODO(lab-2.3)");
        }
    }
}
