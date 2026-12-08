package com.shopcentral.monolith.pricing.infrastructure;

import com.shopcentral.monolith.catalog.domain.Sku;
import com.shopcentral.monolith.pricing.domain.BasePrice;
import com.shopcentral.monolith.shared.infrastructure.SeedFile;
import com.shopcentral.monolith.shared.infrastructure.SeedMoney;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads {@code prices.json}. Pre-built. Today only the base prices: the rows with no country, channel, customer
 * group, validity or recurrence policy. CJ-04 reads every row.
 */
public final class PricingSeed {

    record PriceRow(String key, String sku, String currencyCode, long centAmount, String country,
                    String channelKey, String customerGroupKey, String validFrom, String validUntil,
                    String recurrencePolicyKey) {

        boolean isBase() {
            return country == null && channelKey == null && customerGroupKey == null && validFrom == null
                    && validUntil == null && recurrencePolicyKey == null;
        }
    }

    private PricingSeed() {
    }

    /** The 237 base prices of the seed. */
    public static List<BasePrice> basePrices() {
        List<BasePrice> prices = new ArrayList<>();
        for (PriceRow row : SeedFile.readAll("prices.json", PriceRow.class)) {
            if (row.isBase()) {
                prices.add(new BasePrice(Sku.of(row.sku()), SeedMoney.of(row.centAmount(), row.currencyCode())));
            }
        }
        return prices;
    }
}
