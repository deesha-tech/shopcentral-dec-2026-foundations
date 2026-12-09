package com.shopcentral.monolith.pricing.domain;

import com.shopcentral.monolith.catalog.domain.Sku;
import com.shopcentral.monolith.shared.domain.Money;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Lab 2: a sealed PriceScope and the most-specific-wins rule of contract §15.1. */
@Disabled("enable in Lab 2")
class PriceSelectionTest {

    private static final Sku EARBUDS = Sku.of("EARBUDS-BLK");

    /** The five INR rows the seed has for EARBUDS-BLK, one per level of precedence. */
    private static final List<Price> EARBUDS_ROWS = List.of(
            Price.of("EARBUDS-BLK-INR", "EARBUDS-BLK", inr("2999")),
            Price.of("EARBUDS-BLK-INR-IN", "EARBUDS-BLK", inr("2899"), new PriceScope.Country("IN")),
            Price.of("EARBUDS-BLK-INR-CH-IN-WEB", "EARBUDS-BLK", inr("2799"), new PriceScope.Channel("in-web")),
            Price.of("EARBUDS-BLK-INR-CG-VIP", "EARBUDS-BLK", inr("2699"), new PriceScope.CustomerGroup("vip")),
            Price.of("EARBUDS-BLK-INR-CG-VIP-CH-IN-WEB", "EARBUDS-BLK", inr("2599"),
                    new PriceScope.CustomerGroup("vip"), new PriceScope.Channel("in-web")),
            Price.of("EARBUDS-BLK-GBP", "EARBUDS-BLK", Money.of("34.99", "GBP")));

    @ParameterizedTest(name = "country={0} channel={1} group={2} selects {3}")
    @CsvSource(nullValues = "-", value = {
            "-,  -,      -,   EARBUDS-BLK-INR,                  2999",
            "IN, -,      -,   EARBUDS-BLK-INR-IN,               2899",
            "IN, in-web, -,   EARBUDS-BLK-INR-CH-IN-WEB,        2799",
            "-,  -,      vip, EARBUDS-BLK-INR-CG-VIP,           2699",
            "IN, in-web, vip, EARBUDS-BLK-INR-CG-VIP-CH-IN-WEB, 2599",
            "GB, uk-web, -,   EARBUDS-BLK-INR,                  2999"
    })
    void theMostSpecificCandidateWins(String country, String channel, String group, String expectedKey,
                                      String expectedAmount) {
        PriceContext context = PriceContext.of("INR").withCountry(country).withChannel(channel)
                .withCustomerGroup(group);

        Price selected = PriceSelector.select(EARBUDS_ROWS, EARBUDS, context);

        assertThat(selected.key()).isEqualTo(expectedKey);
        assertThat(selected.value()).isEqualTo(inr(expectedAmount));
    }

    @Test
    void aCustomerGroupBeatsAChannelAndACountryTogether() {
        Price groupOnly = Price.of("G", "EARBUDS-BLK", inr("1"), new PriceScope.CustomerGroup("vip"));
        Price channelAndCountry = Price.of("CC", "EARBUDS-BLK", inr("1"), new PriceScope.Channel("in-web"),
                new PriceScope.Country("IN"));

        assertThat(groupOnly.specificity()).isGreaterThan(channelAndCountry.specificity());
    }

    @Test
    void selectsByCurrencyAndAnswersNullWhenNothingApplies() {
        assertThat(PriceSelector.select(EARBUDS_ROWS, EARBUDS, PriceContext.of("GBP")).key())
                .isEqualTo("EARBUDS-BLK-GBP");
        assertThat(PriceSelector.select(EARBUDS_ROWS, EARBUDS, PriceContext.of("EUR"))).isNull();
        assertThat(PriceSelector.select(EARBUDS_ROWS, Sku.of("KURTA-COT-IND-M"), PriceContext.of("INR"))).isNull();
    }

    @Test
    void keepsRecurringAndOneTimePricesApart() {
        Price oneTime = Price.of("TEA-INR", "TEA-ASM-250G", inr("249"));
        Price monthly = new Price("TEA-INR-MONTHLY", Sku.of("TEA-ASM-250G"), inr("229"),
                List.of(), "monthly", false);
        List<Price> rows = List.of(oneTime, monthly);

        assertThat(PriceSelector.select(rows, Sku.of("TEA-ASM-250G"), PriceContext.of("INR"))).isEqualTo(oneTime);
        assertThat(PriceSelector.select(rows, Sku.of("TEA-ASM-250G"), PriceContext.of("INR"), "monthly"))
                .isEqualTo(monthly);
        assertThat(PriceSelector.select(rows, Sku.of("TEA-ASM-250G"), PriceContext.of("INR"), "fortnightly"))
                .isNull();
    }

    @Test
    void skipsTimeLimitedRowsUntilTheClockArrivesInCj11() {
        Price base = Price.of("DIYA-BRASS-4-INR", "DIYA-BRASS-4", inr("699"));
        Price sale = new Price("DIYA-BRASS-4-INR-SALE-FESTIVE", Sku.of("DIYA-BRASS-4"), inr("599"),
                List.of(), null, true);

        assertThat(PriceSelector.select(List.of(base, sale), Sku.of("DIYA-BRASS-4"), PriceContext.of("INR")))
                .isEqualTo(base);
    }

    @Test
    void aRowWithoutScopesIsABasePriceAndCannotAlsoBeScoped() {
        assertThat(Price.of("B", "EARBUDS-BLK", inr("1")).scopes()).containsExactly(new PriceScope.Base());
        assertThatIllegalArgumentException().isThrownBy(() -> Price.of("X", "EARBUDS-BLK", inr("1"),
                new PriceScope.Base(), new PriceScope.Country("IN"))).withMessageContaining("base price and scoped");
    }

    @Test
    void theScopeHierarchyIsSealed() {
        assertThat(PriceScope.class.isSealed()).isTrue();
        assertThat(PriceScope.class.getPermittedSubclasses()).hasSize(4);
    }

    private static Money inr(String amount) {
        return Money.of(amount, "INR");
    }
}
