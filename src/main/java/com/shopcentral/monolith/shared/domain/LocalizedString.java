package com.shopcentral.monolith.shared.domain;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Text in several languages, keyed by locale: a product name, a slug, a store name.
 *
 * <p>{@link #resolve(Locale)} never fails. It falls back from the exact locale ({@code en-IN}) to the bare language
 * ({@code en}), then to the same language in another region ({@code en-GB}), then to the first entry, which is the
 * text's source language.
 */
public record LocalizedString(Map<Locale, String> values) {

    public LocalizedString {
        Objects.requireNonNull(values, "values");
        if (values.isEmpty()) {
            throw new IllegalArgumentException("A localized string needs at least one translation");
        }
        Map<Locale, String> copy = new LinkedHashMap<>();
        values.forEach((locale, text) -> {
            Objects.requireNonNull(locale, "locale");
            if (text == null || text.isBlank()) {
                throw new IllegalArgumentException("The " + locale.toLanguageTag() + " text is blank");
            }
            copy.put(locale, text);
        });
        values = Collections.unmodifiableMap(copy);
    }

    /** One translation. */
    public static LocalizedString of(String languageTag, String text) {
        return new LocalizedString(Map.of(Locale.forLanguageTag(languageTag), text));
    }

    /** Several translations, in order. The first is the source language. Use a {@code LinkedHashMap} to keep order. */
    public static LocalizedString of(Map<String, String> byLanguageTag) {
        Map<Locale, String> values = new LinkedHashMap<>();
        byLanguageTag.forEach((tag, text) -> values.put(Locale.forLanguageTag(tag), text));
        return new LocalizedString(values);
    }

    /** The best text for {@code requested}. Never null. */
    public String resolve(Locale requested) {
        Objects.requireNonNull(requested, "requested");
        String exact = values.get(requested);
        if (exact != null) {
            return exact;
        }
        String bareLanguage = values.get(Locale.forLanguageTag(requested.getLanguage()));
        if (bareLanguage != null) {
            return bareLanguage;
        }
        for (Map.Entry<Locale, String> entry : values.entrySet()) {
            if (entry.getKey().getLanguage().equals(requested.getLanguage())) {
                return entry.getValue();
            }
        }
        return values.values().iterator().next();
    }

    /** {@link #resolve(Locale)} for a language tag such as {@code "en-IN"}. */
    public String resolve(String languageTag) {
        return resolve(Locale.forLanguageTag(languageTag));
    }
}
