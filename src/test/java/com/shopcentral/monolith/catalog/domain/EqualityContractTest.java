package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.Money;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.shopcentral.monolith.catalog.domain.ProductFixtures.castIronPan;
import static com.shopcentral.monolith.catalog.domain.ProductFixtures.kurta;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lab 5: the equals, hashCode and toString contract, proved. Values are equal when their data is; an entity is
 * equal when its identity is.
 */
@Disabled("enable in Lab 5")
class EqualityContractTest {

    @Test
    void skusWithTheSameValueAreEqual() {
        assertEqualityContract(Sku.of("tshirt-blk-m"), Sku.of("TSHIRT-BLK-M"), Sku.of(" TSHIRT-BLK-M "),
                Sku.of("TSHIRT-BLK-L"));
    }

    @Test
    void variantsWithEqualPartsAreEqual() {
        assertEqualityContract(
                Variant.of("PHONE-128", Map.of("storage", "128GB")),
                Variant.of("phone-128", Map.of("storage", "128GB")),
                Variant.of("PHONE-128 ", Map.of("storage", "128GB")),
                Variant.of("PHONE-128", Map.of("storage", "256GB")));
    }

    @Test
    void moneyIsEqualByValueWhateverTheScaleItWasTypedWith() {
        assertEqualityContract(Money.of("10", "INR"), Money.of("10.00", "INR"), Money.of("10.0", "INR"),
                Money.of("10", "GBP"));
    }

    @Test
    void productsAreEqualWhenTheyAreTheSameProduct() {
        Product draft = kurta().build();
        Product published = draft.withStatus(ProductStatus.PUBLISHED);
        Product archived = published.withStatus(ProductStatus.ARCHIVED);

        assertEqualityContract(draft, published, archived, castIronPan().build());
    }

    @Test
    void aSetHoldsOneOfEachValue() {
        Set<Sku> skus = new HashSet<>();
        skus.add(Sku.of("RICE-BASMATI-5KG"));
        skus.add(Sku.of("rice-basmati-5kg"));

        assertThat(skus).hasSize(1).contains(Sku.of("Rice-Basmati-5kg"));
    }

    @Test
    void toStringIsShortAndUseful() {
        assertThat(kurta().build()).hasToString("Product[key=cotton-kurta, status=DRAFT, variants=2]");
        assertThat(Variant.of("PAN-CAST-IRON-26", Map.of("diameter", "26cm")))
                .hasToString("Variant[sku=PAN-CAST-IRON-26, attributes={diameter=26cm}]");
    }

    /** a, b and c are equal to each other; different is not equal to any of them. */
    private static void assertEqualityContract(Object a, Object b, Object c, Object different) {
        assertThat(a).as("reflexive").isEqualTo(a);
        assertThat(a.equals(b) && b.equals(a)).as("symmetric").isTrue();
        assertThat(a.equals(b) && b.equals(c) && a.equals(c)).as("transitive").isTrue();
        assertThat(a.equals(b)).as("consistent").isEqualTo(a.equals(b));
        assertThat(a.equals(null)).as("never equal to null").isFalse();
        assertThat(a.hashCode()).as("equal objects have equal hash codes").isEqualTo(b.hashCode()).isEqualTo(c.hashCode());
        assertThat(a).as("different").isNotEqualTo(different);
        assertThat(a).as("never equal to another type").isNotEqualTo("a string");
    }
}
