package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;

import java.util.Currency;
import java.util.List;
import java.util.Objects;

/**
 * A market ShopCentral sells in: India, the United Kingdom, Germany. A store scopes the languages, countries,
 * currency and channels a shopper sees.
 *
 * @param languages   language tags, the store's default first
 * @param channelKeys the distribution and supply channels: the web shop and the warehouses
 */
public record Store(String key, LocalizedString name, List<String> languages, List<String> countries,
                    Currency currency, List<String> channelKeys) {

    public Store {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(currency, "currency");
        languages = List.copyOf(languages);
        countries = List.copyOf(countries);
        channelKeys = List.copyOf(channelKeys);
        if (languages.isEmpty()) {
            throw new IllegalArgumentException("Store " + key + " needs at least one language");
        }
    }

    public String defaultLanguage() {
        return languages.get(0);
    }
}
