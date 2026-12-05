package com.shopcentral.monolith.catalog.domain;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.shopcentral.monolith.catalog.domain.ProductFixtures.kurta;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/** Lab 6: an enum that knows its own rules. */
@Disabled("enable in Lab 6")
class ProductStatusTest {

    @Test
    void onlyPublishedProductsAreVisible() {
        assertThat(ProductStatus.PUBLISHED.isVisibleInStorefront()).isTrue();
        assertThat(ProductStatus.DRAFT.isVisibleInStorefront()).isFalse();
        assertThat(ProductStatus.ARCHIVED.isVisibleInStorefront()).isFalse();
    }

    @ParameterizedTest(name = "{0} to {1}: {2}")
    @CsvSource({
            "DRAFT,     PUBLISHED, true",
            "DRAFT,     ARCHIVED,  true",
            "DRAFT,     DRAFT,     false",
            "PUBLISHED, DRAFT,     true",
            "PUBLISHED, ARCHIVED,  true",
            "PUBLISHED, PUBLISHED, false",
            "ARCHIVED,  DRAFT,     true",
            "ARCHIVED,  PUBLISHED, false",
            "ARCHIVED,  ARCHIVED,  false"
    })
    void allowsOnlyTheseMoves(ProductStatus from, ProductStatus to, boolean allowed) {
        assertThat(from.canMoveTo(to)).isEqualTo(allowed);
    }

    @Test
    void aProductRefusesAMoveItsStatusDoesNotAllow() {
        Product archived = kurta().build().withStatus(ProductStatus.ARCHIVED);

        assertThatIllegalStateException().isThrownBy(() -> archived.withStatus(ProductStatus.PUBLISHED))
                .withMessage("Product cotton-kurta cannot move from ARCHIVED to PUBLISHED");
    }
}
