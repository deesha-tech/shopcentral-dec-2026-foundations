package com.shopcentral.monolith.shared.api;

import com.shopcentral.monolith.shared.domain.Money;

/**
 * Money on the wire (contract §1.5): the amount in minor units, the currency and its fraction digits.
 * {@code ₹2,799.00} is {@code {"centAmount": 279900, "currencyCode": "INR", "fractionDigits": 2}}.
 */
public record MoneyView(long centAmount, String currencyCode, int fractionDigits) {

    /** The view of {@code money}, or {@code null} for no money. */
    public static MoneyView of(Money money) {
        if (money == null) {
            return null;
        }
        int digits = money.currency().getDefaultFractionDigits();
        return new MoneyView(money.amount().movePointRight(digits).longValueExact(),
                money.currency().getCurrencyCode(), digits);
    }
}
