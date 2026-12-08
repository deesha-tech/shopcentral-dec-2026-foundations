package com.shopcentral.monolith.catalog.api;

import java.util.Currency;

/**
 * The shopper context of a catalog read (contract §1.4): the store, if one was named; the currency prices are
 * shown in; and the locale text is resolved in. Pre-built; CJ-04 replaces it with the full price context.
 */
record CatalogRead(String storeKey, Currency currency, String locale) {
}
