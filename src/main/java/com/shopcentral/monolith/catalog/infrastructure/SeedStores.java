package com.shopcentral.monolith.catalog.infrastructure;

import com.shopcentral.monolith.catalog.domain.Store;
import com.shopcentral.monolith.shared.domain.LocalizedString;

import java.util.Arrays;
import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The seeded stores: the same three markets in every stage of the pathway. An enum, because the set is fixed
 * at compile time and each constant carries its own data and builds its own {@link Store}.
 *
 * <p>Seed data is infrastructure: it is one more place data comes from. CJ-13 moves it into a Flyway migration.
 */
public enum SeedStores {

    INDIA("shopcentral-in", names("en-IN", "ShopCentral India", "hi-IN", "शॉपसेंट्रल इंडिया"),
            List.of("en-IN", "hi-IN"), List.of("IN"), "INR", List.of("in-web", "in-mumbai-dc")),

    UNITED_KINGDOM("shopcentral-uk", names("en-GB", "ShopCentral UK"),
            List.of("en-GB"), List.of("GB"), "GBP", List.of("uk-web", "uk-manchester-dc"));

    // TODO(lab-6.3): add GERMANY: key shopcentral-de, named "ShopCentral Deutschland" in de-DE and
    //  "ShopCentral Germany" in en-GB, languages de-DE then en-GB, country DE, currency EUR, channels de-web
    //  and de-berlin-dc. Mind the separators: a comma between constants, a semicolon after the last.

    private final String key;
    private final LocalizedString name;
    private final List<String> languages;
    private final List<String> countries;
    private final Currency currency;
    private final List<String> channelKeys;

    SeedStores(String key, LocalizedString name, List<String> languages, List<String> countries, String currency,
               List<String> channelKeys) {
        this.key = key;
        this.name = name;
        this.languages = languages;
        this.countries = countries;
        this.currency = Currency.getInstance(currency);
        this.channelKeys = channelKeys;
    }

    public String key() {
        return key;
    }

    public Store toStore() {
        return new Store(key, name, languages, countries, currency, channelKeys);
    }

    /** Every seeded store, in declaration order. */
    public static List<Store> all() {
        return Arrays.stream(values()).map(SeedStores::toStore).collect(Collectors.toList());
    }

    private static LocalizedString names(String... tagsAndTexts) {
        Map<String, String> byTag = new LinkedHashMap<>();
        for (int i = 0; i < tagsAndTexts.length; i += 2) {
            byTag.put(tagsAndTexts[i], tagsAndTexts[i + 1]);
        }
        return LocalizedString.of(byTag);
    }
}
