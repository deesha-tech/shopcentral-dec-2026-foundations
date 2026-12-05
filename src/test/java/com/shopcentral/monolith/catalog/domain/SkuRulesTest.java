package com.shopcentral.monolith.catalog.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Lab 5: the SKU rules as a specification, one row per case. */
@DisplayName("A SKU")
class SkuRulesTest {

    @Test
    @DisplayName("is the same SKU however the shopper typed it")
    void isNormalisedOnTheWayIn() {
        // given a SKU typed in lower case with spaces around it
        String typed = "  kurta-cot-ind-m  ";

        // when it is made
        Sku sku = Sku.of(typed);

        // then it is stored trimmed and in upper case
        assertThat(sku.value()).isEqualTo("KURTA-COT-IND-M");
    }

    @ParameterizedTest(name = "\"{0}\" becomes {1}")
    @DisplayName("is normalised")
    @CsvSource({
            "tshirt-blk-m,        TSHIRT-BLK-M",
            "'  PAN-CAST-IRON  ', PAN-CAST-IRON",
            "Rice-Basmati-5kg,    RICE-BASMATI-5KG",
            "abc,                 ABC",
            "istanbul-tea,        ISTANBUL-TEA"
    })
    void isNormalised(String typed, String expected) {
        assertThat(Sku.of(typed).value()).isEqualTo(expected);
    }

    @ParameterizedTest(name = "\"{0}\" is rejected")
    @DisplayName("rejects bad input")
    @ValueSource(strings = {"", "  ", "AB", "TSHIRT BLK", "-TSHIRT", "TSHIRT-", "TSHIRT--BLK", "T_SHIRT", "KURTA/M", "ÉCHARPE"})
    void rejectsBadInput(String typed) {
        assertThatIllegalArgumentException().isThrownBy(() -> Sku.of(typed));
    }

    @Test
    @DisplayName("accepts exactly 40 characters and rejects 41")
    void hasAnInclusiveMaximum() {
        assertThat(Sku.of("A".repeat(Sku.MAX_LENGTH)).value()).hasSize(40);
        assertThatIllegalArgumentException().isThrownBy(() -> Sku.of("A".repeat(Sku.MAX_LENGTH + 1)));
    }
}
