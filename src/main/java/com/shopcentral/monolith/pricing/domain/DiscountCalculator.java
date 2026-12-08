package com.shopcentral.monolith.pricing.domain;

import com.shopcentral.monolith.shared.domain.Money;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Applies a {@link DiscountRule} to a line. The rules are data; the behaviour lives here, chosen with
 * {@code instanceof} patterns (Java 16), one branch per permitted record.
 */
public final class DiscountCalculator {

    private DiscountCalculator() {
    }

    /**
     * How much {@code rule} takes off a line of {@code quantity} units at {@code unitPrice}, in a basket whose
     * subtotal is {@code basketSubtotal}. Never more than the line, never negative.
     */
    public static Money amountOff(DiscountRule rule, Money unitPrice, int quantity, Money basketSubtotal) {
        Objects.requireNonNull(rule, "rule");
        Objects.requireNonNull(unitPrice, "unitPrice");
        Objects.requireNonNull(basketSubtotal, "basketSubtotal");
        if (quantity < 1) {
            throw new IllegalArgumentException("A line has at least one unit, not " + quantity);
        }
        Money line = unitPrice.times(quantity);
        Money off;
        if (rule instanceof DiscountRule.PercentageOff percentage) {
            off = line.percent(percentOf(percentage.permyriad()));
        } else {
            // TODO(lab-3.3): one branch per permitted record, each with an instanceof pattern, as above.
            //  AmountOff: the amount in the line's currency, or zero when the rule has none there.
            //  BuyXGetY: quantity / (buy + get) * get units, each at getPermyriad off.
            //  BasketThreshold: the reward's amountOff when the basket subtotal reaches the minimum, else zero.
            //  Keep a final else that throws IllegalStateException("Unknown discount rule " + rule).
            throw new UnsupportedOperationException("TODO(lab-3.3)");
        }
        return off.compareTo(line) > 0 ? line : off;
    }

    /** What remains of {@code price} after {@code rule}: the product-discount formula of contract §15.2. */
    public static Money applyTo(DiscountRule rule, Money price) {
        return price.minus(amountOff(rule, price, 1, price));
    }

    /**
     * A short label for the rule's kind. A switch <i>expression</i> over an enum: it yields a value, has no
     * fall-through, and must cover every constant, so adding a kind without a label does not compile.
     */
    public static String label(DiscountRule rule) {
        // TODO(lab-3.4): a switch expression over rule.kind() with one arrow case per constant and no default:
        //  "Percentage off", "Amount off", "Buy more, pay less", "Spend and save".
        throw new UnsupportedOperationException("TODO(lab-3.4)");
    }

    private static BigDecimal percentOf(int permyriad) {
        return BigDecimal.valueOf(permyriad, 2);
    }
}
