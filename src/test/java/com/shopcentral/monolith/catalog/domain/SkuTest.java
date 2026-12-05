package com.shopcentral.monolith.catalog.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Lab 4: a SKU that exists is valid. */
class SkuTest {

    @Test
    void keepsAValidSku() {
        assertThat(Sku.of("TSHIRT-BLK-M").value()).isEqualTo("TSHIRT-BLK-M");
    }

    @Test
    void trimsAndUpperCases() {
        assertThat(Sku.of("  rice-basmati-5kg ").value()).isEqualTo("RICE-BASMATI-5KG");
    }

    @Test
    void printsAsItsValue() {
        assertThat(Sku.of("phone-128").toString()).isEqualTo("PHONE-128");
    }

    @Test
    void refusesNull() {
        assertThatThrownBy(() -> Sku.of(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("sku");
    }

    @Test
    void refusesBlank() {
        assertThatThrownBy(() -> Sku.of("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void refusesTooShort() {
        assertThatThrownBy(() -> Sku.of("AB"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("3 to 40");
    }

    @Test
    void refusesTooLong() {
        assertThatThrownBy(() -> Sku.of("A".repeat(41)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("has 41");
    }

    @Test
    void refusesSpacesInside() {
        assertThatThrownBy(() -> Sku.of("TSHIRT BLK"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("'TSHIRT BLK'");
    }
}
