package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.Variant;

import java.util.List;
import java.util.Map;

/**
 * The PDP variant matrix (contract §3.11) in one locale: the axes a shopper chooses along, with their options, and
 * each variant's choice on every axis. A combination without a variant is simply absent.
 */
public record VariantMatrix(String defaultSku, List<Axis> axes, List<Row> rows) {

    public VariantMatrix {
        axes = List.copyOf(axes);
        rows = List.copyOf(rows);
    }

    /** An axis: its localised name and option labels, in the attribute definition's value order. */
    public record Axis(String name, List<String> options) {

        public Axis {
            options = List.copyOf(options);
        }
    }

    /** One variant and its selection on each axis: axis name to option label, in axis order. */
    public record Row(Variant variant, Map<String, String> selections) {
    }
}
