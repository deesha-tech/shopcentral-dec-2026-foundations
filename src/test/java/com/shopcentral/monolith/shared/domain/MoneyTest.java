package com.shopcentral.monolith.shared.domain;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Lab 2: money that cannot be wrong. */
@Disabled("enable in Lab 2")
class MoneyTest {

    @ParameterizedTest(name = "{0} {1} is stored as {2}")
    @CsvSource({
            "INR, 10,    10.00",
            "GBP, 9.5,   9.50",
            "EUR, 0,     0.00",
            "JPY, 1500,  1500",
            "KWD, 1.25,  1.250"
    })
    void scaleFollowsTheCurrency(String currency, String typed, String stored) {
        assertThat(Money.of(typed, currency).amount()).isEqualByComparingTo(stored);
        assertThat(Money.of(typed, currency).amount().toPlainString()).isEqualTo(stored);
    }

    @Test
    void refusesMoreDecimalsThanTheCurrencyHas() {
        assertThatIllegalArgumentException().isThrownBy(() -> Money.of("10.005", "INR"))
                .withMessageContaining("INR has 2 decimal places");
        assertThatIllegalArgumentException().isThrownBy(() -> Money.of("1500.5", "JPY"));
    }

    @Test
    void acceptsTrailingZerosBeyondTheScale() {
        assertThat(Money.of("10.5000", "INR")).isEqualTo(Money.of("10.50", "INR"));
    }

    @Test
    void refusesNulls() {
        assertThatNullPointerException().isThrownBy(() -> new Money(null, Currency.getInstance("INR")))
                .withMessage("amount");
        assertThatNullPointerException().isThrownBy(() -> new Money(BigDecimal.ONE, null)).withMessage("currency");
    }

    @Test
    void addsAndSubtractsInOneCurrency() {
        Money kurta = Money.of("1499.00", "INR");
        Money pan = Money.of("2250.50", "INR");

        assertThat(kurta.plus(pan)).isEqualTo(Money.of("3749.50", "INR"));
        assertThat(pan.minus(kurta)).isEqualTo(Money.of("751.50", "INR"));
        assertThat(kurta.minus(pan).isNegative()).isTrue();
    }

    @Test
    void refusesToMixCurrencies() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Money.of("10", "INR").plus(Money.of("10", "GBP")))
                .isInstanceOf(CurrencyMismatchException.class)
                .withMessageContaining("INR").withMessageContaining("GBP");
    }

    @Test
    void multipliesByAWholeQuantityExactly() {
        assertThat(Money.of("349.99", "INR").times(3)).isEqualTo(Money.of("1049.97", "INR"));
    }

    @Test
    void multipliesByAWeightAndRoundsHalfEven() {
        // 1.25 kg of cashews at INR 999.90 per kg is INR 1249.875, which rounds to the even neighbour, 1249.88.
        assertThat(Money.of("999.90", "INR").times(new BigDecimal("1.25"))).isEqualTo(Money.of("1249.88", "INR"));
        // 0.5 kg at INR 0.25 is 0.125, and the even neighbour is 0.12, not 0.13.
        assertThat(Money.of("0.25", "INR").times(new BigDecimal("0.5"))).isEqualTo(Money.of("0.12", "INR"));
    }

    @Test
    void takesAPercentage() {
        assertThat(Money.of("1499.00", "INR").percent(new BigDecimal("18"))).isEqualTo(Money.of("269.82", "INR"));
        assertThat(Money.of("19.99", "GBP").percent(new BigDecimal("12.5"))).isEqualTo(Money.of("2.50", "GBP"));
    }

    @Test
    void comparesWithinOneCurrency() {
        assertThat(Money.of("10", "EUR")).isLessThan(Money.of("10.01", "EUR"));
        assertThat(Money.zero(Currency.getInstance("EUR")).isZero()).isTrue();
    }

    @Test
    void printsCurrencyThenAmount() {
        assertThat(Money.of("2499", "INR")).hasToString("INR 2499.00");
        assertThat(Money.of("1500", "JPY")).hasToString("JPY 1500");
    }
}
