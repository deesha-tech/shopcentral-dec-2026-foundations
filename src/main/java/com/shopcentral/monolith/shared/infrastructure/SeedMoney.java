package com.shopcentral.monolith.shared.infrastructure;

import com.shopcentral.monolith.shared.domain.Money;

import java.math.BigDecimal;
import java.util.Currency;

/** The seed stores amounts in minor units ({@code centAmount}); the domain uses {@link Money}. */
public final class SeedMoney {

    private SeedMoney() {
    }

    public static Money of(long centAmount, String currencyCode) {
        Currency currency = Currency.getInstance(currencyCode);
        return Money.of(BigDecimal.valueOf(centAmount, currency.getDefaultFractionDigits()), currency);
    }
}
