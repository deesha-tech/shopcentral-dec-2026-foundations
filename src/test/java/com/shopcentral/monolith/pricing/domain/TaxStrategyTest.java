package com.shopcentral.monolith.pricing.domain;

import com.shopcentral.monolith.shared.domain.Money;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Lab 4: tax per country as a strategy, once as an enum and once as classes. */
@Disabled("enable in Lab 4")
class TaxStrategyTest {

    private final TaxStrategies classes = TaxStrategies.shopCentral();

    @ParameterizedTest(name = "{0} {1}: {2} permyriad")
    @CsvSource({
            "IN, STANDARD, 1800", "IN, APPAREL, 1200", "IN, FOOD, 500", "IN, BOOKS, 0",
            "GB, STANDARD, 2000", "GB, APPAREL, 2000", "GB, FOOD, 0", "GB, BOOKS, 0",
            "DE, STANDARD, 1900", "DE, APPAREL, 1900", "DE, FOOD, 700", "DE, BOOKS, 700"
    })
    void theEnumAndTheClassesAgreeWithTheSeed(String country, TaxCategory category, int permyriad) {
        assertThat(CountryTax.forCountry(country).ratePermyriad(category)).isEqualTo(permyriad);
        assertThat(classes.forCountry(country).ratePermyriad(category)).isEqualTo(permyriad);
    }

    @ParameterizedTest(name = "{0} at {1} in IN carries {2} tax")
    @CsvSource({
            "1349.10, APPAREL, 144.55",
            "2519.10, STANDARD, 384.27",
            "448.20,  FOOD,     21.34",
            "849.00,  BOOKS,    0.00"
    })
    void computesTheTaxIncludedInAPrice(String gross, TaxCategory category, String tax) {
        // the worked cart of contract §15.7
        TaxStrategy india = classes.forCountry("IN");

        assertThat(india.taxIncludedIn(Money.of(gross, "INR"), category)).isEqualTo(Money.of(tax, "INR"));
    }

    @Test
    void callersDoNotKnowWhichStrategyAnswered() {
        Money price = Money.of("120.00", "GBP");

        assertThat(classes.forCountry("GB").taxIncludedIn(price, TaxCategory.STANDARD))
                .isEqualTo(Money.of("20.00", "GBP"));
        assertThat(CountryTax.UNITED_KINGDOM.taxIncludedIn(price, TaxCategory.STANDARD))
                .isEqualTo(Money.of("20.00", "GBP"));
    }

    @Test
    void refusesACountryWithoutRules() {
        assertThatIllegalArgumentException().isThrownBy(() -> classes.forCountry("US"))
                .withMessage("No tax rules for country 'US'");
        assertThatIllegalArgumentException().isThrownBy(() -> CountryTax.forCountry("US"));
        assertThat(TaxCategory.fromKey("food")).isEqualTo(TaxCategory.FOOD);
    }
}
