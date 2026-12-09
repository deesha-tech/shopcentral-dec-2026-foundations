package com.shopcentral.monolith.pricing.domain;

import com.shopcentral.monolith.shared.domain.Money;

import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * How much a discount takes off. Sealed: these four records are every kind of rule ShopCentral has, so
 * {@link DiscountCalculator} can handle each one and the compiler checks the {@link Kind} switch is complete.
 *
 * <p>Amounts in a rule are given per currency, because ₹500 off is not £500 off.
 */
// TODO(lab-3.1): seal the interface, and return each record's own Kind from kind().
public interface DiscountRule {

    /** The kind of rule, for exhaustive {@code switch} expressions. Java 21 can switch on the sealed type itself. */
    enum Kind { PERCENTAGE, AMOUNT, BUY_X_GET_Y, BASKET_THRESHOLD }

    Kind kind();

    /** {@code permyriad} parts in ten thousand off: 1500 is 15 %. */
    record PercentageOff(int permyriad) implements DiscountRule {

        public PercentageOff {
            // TODO(lab-3.2): refuse a permyriad below 1 or above 10_000.
        }

        @Override
        public Kind kind() {
            throw new UnsupportedOperationException("TODO(lab-3.1)");
        }
    }

    /** A fixed amount off, per currency: ₹500, £6 or €7 off the Boom speaker. */
    record AmountOff(Map<Currency, Money> amounts) implements DiscountRule {

        public AmountOff {
            amounts = Map.copyOf(amounts);
            if (amounts.isEmpty()) {
                throw new IllegalArgumentException("An amount discount needs an amount in at least one currency");
            }
        }

        public static AmountOff of(Money... amounts) {
            return new AmountOff(byCurrency(List.of(amounts)));
        }

        /** The amount in {@code currency}, or {@code null} when the rule has none there. */
        public Money in(Currency currency) {
            return amounts.get(currency);
        }

        @Override
        public Kind kind() {
            throw new UnsupportedOperationException("TODO(lab-3.1)");
        }
    }

    /** Buy {@code buy}, get {@code get} at {@code getPermyriad} off: socks are buy 2, get 1 at 10000 (free). */
    record BuyXGetY(int buy, int get, int getPermyriad) implements DiscountRule {

        public BuyXGetY {
            // TODO(lab-3.2): refuse buy or get below 1, and a getPermyriad below 1 or above 10_000.
        }

        @Override
        public Kind kind() {
            throw new UnsupportedOperationException("TODO(lab-3.1)");
        }
    }

    /** {@code reward} applies only when the basket reaches {@code minimum} in its currency. */
    record BasketThreshold(Map<Currency, Money> minimum, DiscountRule reward) implements DiscountRule {

        public BasketThreshold {
            minimum = Map.copyOf(minimum);
            Objects.requireNonNull(reward, "reward");
            // TODO(lab-3.2): refuse a reward that is itself a BasketThreshold: a type test with instanceof.
        }

        public static BasketThreshold of(DiscountRule reward, Money... minimum) {
            return new BasketThreshold(byCurrency(List.of(minimum)), reward);
        }

        /** The minimum in {@code currency}, or {@code null}: a basket in that currency never qualifies. */
        public Money minimumIn(Currency currency) {
            return minimum.get(currency);
        }

        @Override
        public Kind kind() {
            throw new UnsupportedOperationException("TODO(lab-3.1)");
        }
    }

    private static Map<Currency, Money> byCurrency(List<Money> amounts) {
        Map<Currency, Money> map = new LinkedHashMap<>();
        for (Money amount : amounts) {
            if (map.put(amount.currency(), amount) != null) {
                throw new IllegalArgumentException("Two amounts in " + amount.currency());
            }
        }
        return map;
    }
}
