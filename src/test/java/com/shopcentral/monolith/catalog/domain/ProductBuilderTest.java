package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static com.shopcentral.monolith.catalog.domain.ProductFixtures.castIronPan;
import static com.shopcentral.monolith.catalog.domain.ProductFixtures.kurta;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Lab 4: a product is built once, checked once, and never changes afterwards. */
@Disabled("enable in Lab 4")
class ProductBuilderTest {

    @Test
    void buildsAProductFromItsParts() {
        Product kurta = kurta().build();

        assertThat(kurta.key()).isEqualTo("cotton-kurta");
        assertThat(kurta.variants()).hasSize(2);
        assertThat(kurta.masterVariant().sku().value()).isEqualTo("KURTA-COT-IND-M");
        assertThat(kurta.categoryKeys()).containsExactly("ethnic-wear");
    }

    @Test
    void startsAsADraft() {
        assertThat(castIronPan().build().status()).isEqualTo(ProductStatus.DRAFT);
    }

    @Test
    void requiresAKeyANameAndASlug() {
        assertThatNullPointerException().isThrownBy(() -> kurta().key(null).build()).withMessage("key");
        assertThatNullPointerException().isThrownBy(() -> kurta().name(null).build()).withMessage("name");
        assertThatIllegalArgumentException().isThrownBy(() -> kurta().key(" ").build());
    }

    @Test
    void requiresAtLeastOneVariant() {
        Product.Builder noVariants = Product.builder()
                .key("phone")
                .name(LocalizedString.of("en", "Phone"))
                .slug(LocalizedString.of("en", "phone"));

        assertThatIllegalArgumentException().isThrownBy(noVariants::build).withMessageContaining("at least one variant");
    }

    @Test
    void refusesTheSameSkuTwice() {
        Product.Builder twice = castIronPan().variant(Variant.of("pan-cast-iron-26", Map.of("diameter", "26cm")));

        assertThatIllegalArgumentException().isThrownBy(twice::build).withMessageContaining("PAN-CAST-IRON-26 twice");
    }

    @Test
    void doesNotChangeWhenTheBuilderDoes() {
        Product.Builder builder = castIronPan();
        Product pan = builder.build();

        builder.variant(Variant.of("PAN-CAST-IRON-30", Map.of("diameter", "30cm")));

        assertThat(pan.variants()).hasSize(1);
    }

    @Test
    void handsOutListsThatCannotBeChanged() {
        Product kurta = kurta().build();

        assertThatThrownBy(() -> kurta.variants().clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> kurta.categoryKeys().add("sale")).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void changesByReturningANewProduct() {
        Product draft = kurta().build();

        Product published = draft.withStatus(ProductStatus.PUBLISHED);

        assertThat(published).isNotSameAs(draft);
        assertThat(published.status()).isEqualTo(ProductStatus.PUBLISHED);
        assertThat(draft.status()).isEqualTo(ProductStatus.DRAFT);
        assertThat(published.variants()).isEqualTo(draft.variants());
    }
}
