package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Lab 1: classes or records. Variant and Category are values; Product has an identity. */
@Disabled("enable in Lab 1")
class CatalogModelTest {

    private static final LocalizedString FASHION = LocalizedString.of("en", "Fashion");
    private static final LocalizedString FASHION_SLUG = LocalizedString.of("en", "fashion");

    @Test
    void variantAndCategoryAreRecordsAndProductIsAClass() {
        assertThat(Variant.class.isRecord()).as("Variant is a value: a record").isTrue();
        assertThat(Category.class.isRecord()).as("Category is a value: a record").isTrue();
        assertThat(Product.class.isRecord()).as("Product has an identity: a class").isFalse();
    }

    @Test
    void variantExposesItsComponents() {
        Variant variant = Variant.of("kurta-cot-ind-m", Map.of("colour", "indigo", "size", "M"));

        assertThat(variant.sku().value()).isEqualTo("KURTA-COT-IND-M");
        assertThat(variant.attributes()).containsEntry("size", "M").hasSize(2);
    }

    @Test
    void variantCopiesItsAttributes() {
        Map<String, String> attributes = new HashMap<>(Map.of("weight", "5kg"));
        Variant variant = Variant.of("RICE-BASMATI-5KG", attributes);

        attributes.put("weight", "10kg");

        assertThat(variant.attributes()).containsEntry("weight", "5kg");
        assertThatThrownBy(() -> variant.attributes().put("weight", "1kg"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void variantRefusesNulls() {
        assertThatNullPointerException().isThrownBy(() -> new Variant(null, Map.of())).withMessage("sku");
        assertThatNullPointerException().isThrownBy(() -> new Variant(Sku.of("PHONE-128"), null))
                .withMessage("attributes");
    }

    @Test
    void aCategoryWithoutAParentIsARoot() {
        Category fashion = Category.root("fashion", FASHION, FASHION_SLUG);
        Category ethnicWear = new Category("ethnic-wear", LocalizedString.of("en", "Ethnic wear"),
                LocalizedString.of("en", "ethnic-wear"), "fashion");

        assertThat(fashion.isRoot()).isTrue();
        assertThat(ethnicWear.isRoot()).isFalse();
        assertThat(ethnicWear.parentKey()).isEqualTo("fashion");
    }

    @Test
    void aCategoryCannotBeItsOwnParent() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Category("fashion", FASHION, FASHION_SLUG, "fashion"))
                .withMessageContaining("own parent");
    }
}
