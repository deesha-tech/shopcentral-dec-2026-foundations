package com.shopcentral.monolith.pricing.domain;

import com.shopcentral.monolith.shared.domain.Money;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Lab 3: a sealed DiscountRule, instanceof patterns and an exhaustive switch expression. */
@Disabled("enable in Lab 3")
class DiscountRuleTest {

    private static final Money NOTHING = Money.zero(java.util.Currency.getInstance("INR"));

    @Test
    void aPercentageRoundsHalfEvenToThePaisa() {
        DiscountRule women15 = new DiscountRule.PercentageOff(1500);

        // contract §15.2: silk-saree ₹8,999.00 less 15 % is ₹7,649.15
        assertThat(DiscountCalculator.applyTo(women15, inr("8999.00"))).isEqualTo(inr("7649.15"));
    }

    @Test
    void anAmountIsTakenInTheLinesCurrencyAndNeverBelowZero() {
        DiscountRule speakerFestive = DiscountRule.AmountOff.of(inr("500"), Money.of("6", "GBP"),
                Money.of("7", "EUR"));

        assertThat(DiscountCalculator.applyTo(speakerFestive, inr("3499"))).isEqualTo(inr("2999"));
        assertThat(DiscountCalculator.applyTo(speakerFestive, Money.of("41.99", "GBP")))
                .isEqualTo(Money.of("35.99", "GBP"));
        assertThat(DiscountCalculator.applyTo(speakerFestive, inr("300"))).isEqualTo(inr("0"));
        assertThat(DiscountCalculator.applyTo(DiscountRule.AmountOff.of(inr("500")), Money.of("10", "EUR")))
                .isEqualTo(Money.of("10", "EUR"));
    }

    @Test
    void buyTwoGetOneTakesOneUnitInThree() {
        DiscountRule socks = new DiscountRule.BuyXGetY(2, 1, 10_000);

        assertThat(DiscountCalculator.amountOff(socks, inr("399"), 3, NOTHING)).isEqualTo(inr("399"));
        assertThat(DiscountCalculator.amountOff(socks, inr("399"), 2, NOTHING)).isEqualTo(inr("0"));
        assertThat(DiscountCalculator.amountOff(socks, inr("399"), 7, NOTHING)).isEqualTo(inr("798"));
    }

    @Test
    void aThresholdAppliesItsRewardOnlyFromTheMinimum() {
        DiscountRule save10 = DiscountRule.BasketThreshold.of(new DiscountRule.PercentageOff(1000),
                inr("2000"), Money.of("50", "GBP"), Money.of("60", "EUR"));

        assertThat(DiscountCalculator.amountOff(save10, inr("1499"), 1, inr("1999.99"))).isEqualTo(inr("0"));
        assertThat(DiscountCalculator.amountOff(save10, inr("1499"), 1, inr("2000"))).isEqualTo(inr("149.90"));
    }

    @Test
    void rulesRefuseNonsense() {
        assertThatIllegalArgumentException().isThrownBy(() -> new DiscountRule.PercentageOff(0));
        assertThatIllegalArgumentException().isThrownBy(() -> new DiscountRule.BuyXGetY(0, 1, 10_000));
        assertThatIllegalArgumentException().isThrownBy(() -> DiscountRule.BasketThreshold.of(
                DiscountRule.BasketThreshold.of(new DiscountRule.PercentageOff(500), inr("1")), inr("1")))
                .withMessageContaining("another threshold");
    }

    @Test
    void theSwitchExpressionLabelsEveryKind() {
        assertThat(DiscountCalculator.label(new DiscountRule.PercentageOff(1500))).isEqualTo("Percentage off");
        assertThat(DiscountCalculator.label(new DiscountRule.BuyXGetY(2, 1, 10_000))).isEqualTo("Buy more, pay less");
        assertThat(DiscountRule.class.getPermittedSubclasses()).hasSize(DiscountRule.Kind.values().length);
    }

    private static Money inr(String amount) {
        return Money.of(amount, "INR");
    }
}
