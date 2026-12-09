package com.shopcentral.monolith.pricing.infrastructure;

import com.shopcentral.monolith.catalog.domain.Sku;
import com.shopcentral.monolith.pricing.domain.DiscountRule;
import com.shopcentral.monolith.pricing.domain.Price;
import com.shopcentral.monolith.pricing.domain.PriceScope;
import com.shopcentral.monolith.pricing.domain.ProductDiscount;
import com.shopcentral.monolith.shared.domain.Money;
import com.shopcentral.monolith.shared.infrastructure.SeedFile;
import com.shopcentral.monolith.shared.infrastructure.SeedMoney;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Reads {@code prices.json} and the product discounts of {@code discounts.json}. Pre-built. */
public final class PricingSeed {

    record PriceRow(String key, String sku, String currencyCode, long centAmount, String country,
                    String channelKey, String customerGroupKey, String validFrom, String validUntil,
                    String recurrencePolicyKey) {
    }

    record MoneyRow(String currencyCode, long centAmount) {
    }

    record ValueRow(String type, Integer permyriad, List<MoneyRow> money) {
    }

    record TargetRow(List<String> categoryKeys, List<String> productKeys, List<String> skus) {
    }

    record ProductDiscountRow(String key, boolean isActive, String sortOrder, ValueRow value, TargetRow target,
                              String validFrom, String validUntil) {
    }

    record DiscountsFile(List<ProductDiscountRow> productDiscounts) {
    }

    private PricingSeed() {
    }

    /** The 307 price rows of the seed, each with its scopes. */
    public static List<Price> prices() {
        List<Price> prices = new ArrayList<>();
        for (PriceRow row : SeedFile.readAll("prices.json", PriceRow.class)) {
            List<PriceScope> scopes = new ArrayList<>();
            if (row.customerGroupKey() != null) {
                scopes.add(new PriceScope.CustomerGroup(row.customerGroupKey()));
            }
            if (row.channelKey() != null) {
                scopes.add(new PriceScope.Channel(row.channelKey()));
            }
            if (row.country() != null) {
                scopes.add(new PriceScope.Country(row.country()));
            }
            prices.add(new Price(row.key(), Sku.of(row.sku()), SeedMoney.of(row.centAmount(), row.currencyCode()),
                    scopes, row.recurrencePolicyKey(), row.validFrom() != null || row.validUntil() != null));
        }
        return prices;
    }

    /** The product discounts of the seed: a percentage or an amount off, before the cart. */
    public static List<ProductDiscount> productDiscounts() {
        DiscountsFile file = SeedFile.readObject("discounts.json", DiscountsFile.class);
        List<ProductDiscount> discounts = new ArrayList<>();
        for (ProductDiscountRow row : file.productDiscounts()) {
            TargetRow target = row.target();
            discounts.add(new ProductDiscount(row.key(), row.isActive(), new BigDecimal(row.sortOrder()),
                    ruleOf(row), orEmpty(target.productKeys()), orEmpty(target.skus()),
                    orEmpty(target.categoryKeys()), row.validFrom() != null || row.validUntil() != null));
        }
        return discounts;
    }

    private static DiscountRule ruleOf(ProductDiscountRow row) {
        switch (row.value().type()) {
            case "relative":
                return new DiscountRule.PercentageOff(row.value().permyriad());
            case "absolute":
                List<Money> amounts = new ArrayList<>();
                for (MoneyRow money : row.value().money()) {
                    amounts.add(SeedMoney.of(money.centAmount(), money.currencyCode()));
                }
                return DiscountRule.AmountOff.of(amounts.toArray(new Money[0]));
            default:
                throw new IllegalStateException("Product discount " + row.key() + " has value type "
                        + row.value().type());
        }
    }

    private static List<String> orEmpty(List<String> values) {
        return values == null ? List.of() : values;
    }
}
