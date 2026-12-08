package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;

import java.util.List;
import java.util.Objects;

/**
 * A product attribute from {@code product-types.json}: its localised label, whether it is a variant axis, and for
 * an enum its values with their labels. The key is the attribute name, such as {@code colour}.
 */
public record AttributeDefinition(String key, String type, LocalizedString label, boolean variantAxis,
                                  List<Value> values) {

    public AttributeDefinition {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(label, "label");
        values = List.copyOf(values);
    }

    /** The value with this key, or {@code null}. */
    public Value value(String valueKey) {
        for (Value value : values) {
            if (value.key().equals(valueKey)) {
                return value;
            }
        }
        return null;
    }

    /** One enum value: {@code indigo}, labelled "Indigo" or "नील", with a swatch colour for colours. */
    public record Value(String key, LocalizedString label, String hex) {

        public Value {
            Objects.requireNonNull(key, "key");
            Objects.requireNonNull(label, "label");
        }
    }
}
