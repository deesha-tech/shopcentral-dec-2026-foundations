package com.shopcentral.monolith.shared.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * An amount in one currency. Never a {@code double}: {@code 0.1 + 0.2} is not {@code 0.3} in binary floating
 * point, and a shop that loses a paisa per line loses real money.
 *
 * <p>Three invariants make it safe in every category, from a 5 kg bag of rice to a phone:
 * <ul>
 *   <li>the scale is always the currency's: two places for INR, GBP and EUR, none for JPY, three for KWD;</li>
 *   <li>it is never rounded by accident. {@link #of} refuses more decimals than the currency has, and only the
 *       operations that must round ({@link #times(BigDecimal)}, {@link #percent}) do, with {@code HALF_EVEN};</li>
 *   <li>two currencies are never mixed.</li>
 * </ul>
 */
public record Money(BigDecimal amount, Currency currency) implements Comparable<Money> {

    /** Banker's rounding: halves go to the even neighbour, so rounding errors do not drift in one direction. */
    public static final RoundingMode ROUNDING = RoundingMode.HALF_EVEN;

    public Money {
        // TODO(lab-2.1): refuse a null amount or currency. Then refuse an amount with more decimal places than
        //  currency.getDefaultFractionDigits() (compare amount.stripTrailingZeros().scale()), and set the scale
        //  with amount = amount.setScale(digits, RoundingMode.UNNECESSARY).
    }

    public static Money of(String amount, String currencyCode) {
        return new Money(new BigDecimal(amount), Currency.getInstance(currencyCode));
    }

    public static Money of(BigDecimal amount, Currency currency) {
        return new Money(amount, currency);
    }

    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    // TODO(lab-2.2): plus and minus. Call requireSameCurrency(other) first, then return a new Money.
    public Money plus(Money other) {
        throw new UnsupportedOperationException("TODO(lab-2.2)");
    }

    public Money minus(Money other) {
        throw new UnsupportedOperationException("TODO(lab-2.2)");
    }

    /** A line of {@code quantity} units. Exact, so it never rounds. */
    public Money times(int quantity) {
        // TODO(lab-2.3): multiply by BigDecimal.valueOf(quantity). An integer quantity never needs rounding.
        throw new UnsupportedOperationException("TODO(lab-2.3)");
    }

    /** A weighed or measured quantity, such as 1.250 kg at a price per kg. Rounded to the currency. */
    public Money times(BigDecimal quantity) {
        Objects.requireNonNull(quantity, "quantity");
        // TODO(lab-2.3): multiply, then round explicitly with setScale(scale(), ROUNDING).
        throw new UnsupportedOperationException("TODO(lab-2.3)");
    }

    /** {@code percent} per cent of this amount, such as 18 for GST at 18% or 12.5 for a discount. Rounded. */
    public Money percent(BigDecimal percent) {
        Objects.requireNonNull(percent, "percent");
        // TODO(lab-2.4): multiply by percent, then divide by 100 with a scale and a rounding mode. A divide
        //  without both throws ArithmeticException on a result such as 1/3.
        throw new UnsupportedOperationException("TODO(lab-2.4)");
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    public boolean isNegative() {
        return amount.signum() < 0;
    }

    @Override
    public int compareTo(Money other) {
        // TODO(lab-2.5): refuse another currency, then compare the amounts with BigDecimal.compareTo.
        throw new UnsupportedOperationException("TODO(lab-2.5)");
    }

    // TODO(lab-2.5): override toString() to read "INR 2499.00": the currency code, a space, amount.toPlainString().

    private int scale() {
        return currency.getDefaultFractionDigits();
    }

    private void requireSameCurrency(Money other) {
        Objects.requireNonNull(other, "other");
        if (!currency.equals(other.currency)) {
            throw new CurrencyMismatchException(this, other);
        }
    }
}
