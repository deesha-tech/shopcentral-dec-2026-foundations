package com.shopcentral.monolith.catalog.domain;

import java.util.List;
import java.util.Objects;

/**
 * The settings of the whole shop: the currencies, languages and countries it trades in. The storefront reads
 * them to build its currency and language switchers.
 *
 * <p>A record: a value defined entirely by its data. CJ-02 is about when to choose one.
 */
public record ProjectSettings(String key, String name, List<String> currencies, List<String> languages,
                              List<String> countries) {

    public ProjectSettings {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(name, "name");
        currencies = List.copyOf(currencies);
        languages = List.copyOf(languages);
        countries = List.copyOf(countries);
    }
}
