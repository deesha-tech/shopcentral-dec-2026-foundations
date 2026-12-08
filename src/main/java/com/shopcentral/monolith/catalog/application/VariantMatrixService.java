package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.AttributeDefinition;
import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.catalog.domain.Variant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Builds a {@link VariantMatrix}. An attribute is an axis when its definition is a variant axis and the product's
 * variants take at least two distinct values of it; axes come in definition order.
 */
public final class VariantMatrixService {

    private final List<AttributeDefinition> definitions;

    /** @param definitions the attribute definitions of {@code product-types.json}, in their order */
    public VariantMatrixService(List<AttributeDefinition> definitions) {
        this.definitions = List.copyOf(definitions);
    }

    public VariantMatrix matrixOf(Product product, String locale) {
        List<AttributeDefinition> axisDefinitions = new ArrayList<>();
        List<VariantMatrix.Axis> axes = new ArrayList<>();
        for (AttributeDefinition definition : definitions) {
            Set<String> present = valuesOf(product, definition.key());
            if (definition.variantAxis() && present.size() >= 2) {
                axisDefinitions.add(definition);
                axes.add(new VariantMatrix.Axis(definition.label().resolve(locale),
                        optionLabels(definition, present, locale)));
            }
        }
        List<VariantMatrix.Row> rows = new ArrayList<>();
        for (Variant variant : product.variants()) {
            Map<String, String> selections = new LinkedHashMap<>();
            for (AttributeDefinition definition : axisDefinitions) {
                String value = variant.attributes().get(definition.key());
                if (value != null) {
                    selections.put(definition.label().resolve(locale), labelOf(definition, value, locale));
                }
            }
            rows.add(new VariantMatrix.Row(variant, Collections.unmodifiableMap(selections)));
        }
        return new VariantMatrix(product.masterVariant().sku().value(), axes, rows);
    }

    private static Set<String> valuesOf(Product product, String attribute) {
        Set<String> values = new HashSet<>();
        for (Variant variant : product.variants()) {
            String value = variant.attributes().get(attribute);
            if (value != null) {
                values.add(value);
            }
        }
        return values;
    }

    /** The labels of the values present, in the definition's order; values the definition lacks come last. */
    private static List<String> optionLabels(AttributeDefinition definition, Set<String> present, String locale) {
        List<String> labels = new ArrayList<>();
        Set<String> placed = new HashSet<>();
        for (AttributeDefinition.Value value : definition.values()) {
            if (present.contains(value.key())) {
                labels.add(value.label().resolve(locale));
                placed.add(value.key());
            }
        }
        for (String value : present) {
            if (!placed.contains(value)) {
                labels.add(value);
            }
        }
        return labels;
    }

    private static String labelOf(AttributeDefinition definition, String value, String locale) {
        AttributeDefinition.Value known = definition.value(value);
        return known == null ? value : known.label().resolve(locale);
    }
}
