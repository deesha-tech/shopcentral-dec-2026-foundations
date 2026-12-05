package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;

import java.util.Map;

/** Products from different categories, for the tests. */
final class ProductFixtures {

    private ProductFixtures() {
    }

    static Product.Builder kurta() {
        return Product.builder()
                .key("cotton-kurta")
                .name(LocalizedString.of("en-IN", "Cotton kurta"))
                .slug(LocalizedString.of("en-IN", "cotton-kurta"))
                .categoryKey("ethnic-wear")
                .variant(Variant.of("KURTA-COT-IND-M", Map.of("colour", "indigo", "size", "M")))
                .variant(Variant.of("KURTA-COT-IND-L", Map.of("colour", "indigo", "size", "L")));
    }

    static Product.Builder castIronPan() {
        return Product.builder()
                .key("cast-iron-pan")
                .name(LocalizedString.of("en-GB", "Cast-iron pan"))
                .slug(LocalizedString.of("en-GB", "cast-iron-pan"))
                .categoryKey("cookware")
                .variant(Variant.of("PAN-CAST-IRON-26", Map.of("diameter", "26cm")));
    }
}
