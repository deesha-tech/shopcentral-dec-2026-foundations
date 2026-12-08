package com.shopcentral.monolith.catalog.infrastructure;

import com.shopcentral.monolith.catalog.domain.AttributeDefinition;
import com.shopcentral.monolith.catalog.domain.Bundle;
import com.shopcentral.monolith.catalog.domain.Category;
import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.catalog.domain.ProductStatus;
import com.shopcentral.monolith.catalog.domain.Sku;
import com.shopcentral.monolith.catalog.domain.Variant;
import com.shopcentral.monolith.shared.domain.LocalizedString;
import com.shopcentral.monolith.shared.domain.Money;
import com.shopcentral.monolith.shared.infrastructure.SeedFile;
import com.shopcentral.monolith.shared.infrastructure.SeedMoney;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads the catalogue's seed files ({@code products.json}, {@code categories.json}, {@code product-types.json})
 * and maps each row to the domain. The row records mirror the JSON; they never leave this class.
 *
 * <p>Pre-built: reading JSON is not this course's lesson until CJ-16.
 */
public final class CatalogSeed {

    record VariantRow(String sku, Map<String, Object> attributes, List<String> images) {
    }

    record ComponentRow(String productKey, String sku, int quantity) {
    }

    record MoneyRow(String currencyCode, long centAmount) {
    }

    record BundleRow(List<ComponentRow> components, List<MoneyRow> savings) {
    }

    record ProductRow(String key, String productTypeKey, String status, Map<String, String> name,
                      Map<String, String> slug, Map<String, String> description, List<String> categoryKeys,
                      List<String> storeKeys, String createdAt, boolean subscribable, List<VariantRow> variants,
                      BundleRow bundle) {
    }

    record CategoryRow(String key, String parentKey, Map<String, String> name, Map<String, String> slug,
                       String orderHint) {
    }

    record ValueRow(String key, Map<String, String> label, String hex) {
    }

    record AttributeRow(String name, String type, Map<String, String> label, boolean variantAxis,
                        List<ValueRow> values) {
    }

    record ProductTypesFile(List<AttributeRow> attributeDefinitions) {
    }

    private CatalogSeed() {
    }

    /** The 41 seeded products, in seed order: every status, so the application decides what shoppers see. */
    public static List<Product> products() {
        List<Product> products = new ArrayList<>();
        for (ProductRow row : SeedFile.readAll("products.json", ProductRow.class)) {
            products.add(toProduct(row));
        }
        return products;
    }

    /** The 30 seeded categories, a flat list: each names its parent and an order hint. */
    public static List<Category> categories() {
        List<Category> categories = new ArrayList<>();
        for (CategoryRow row : SeedFile.readAll("categories.json", CategoryRow.class)) {
            categories.add(new Category(row.key(), LocalizedString.of(row.name()), LocalizedString.of(row.slug()),
                    row.parentKey(), row.orderHint()));
        }
        return categories;
    }

    /** The 14 seeded attribute definitions, in file order: the order of the variant axes. */
    public static List<AttributeDefinition> attributeDefinitions() {
        ProductTypesFile file = SeedFile.readObject("product-types.json", ProductTypesFile.class);
        List<AttributeDefinition> definitions = new ArrayList<>();
        for (AttributeRow row : file.attributeDefinitions()) {
            List<AttributeDefinition.Value> values = new ArrayList<>();
            if (row.values() != null) {
                for (ValueRow value : row.values()) {
                    values.add(new AttributeDefinition.Value(value.key(), LocalizedString.of(value.label()),
                            value.hex()));
                }
            }
            definitions.add(new AttributeDefinition(row.name(), row.type(), LocalizedString.of(row.label()),
                    row.variantAxis(), values));
        }
        return definitions;
    }

    private static Product toProduct(ProductRow row) {
        Product.Builder builder = Product.builder()
                .key(row.key())
                .name(LocalizedString.of(row.name()))
                .slug(LocalizedString.of(row.slug()))
                .description(row.description() == null ? null : LocalizedString.of(row.description()))
                .productTypeKey(row.productTypeKey())
                .status(ProductStatus.valueOf(row.status()))
                .subscribable(row.subscribable())
                .createdAt(row.createdAt() == null ? null : Instant.parse(row.createdAt()))
                .bundle(row.bundle() == null ? null : toBundle(row.bundle()));
        for (String categoryKey : row.categoryKeys()) {
            builder.categoryKey(categoryKey);
        }
        for (String storeKey : row.storeKeys()) {
            builder.storeKey(storeKey);
        }
        for (VariantRow variant : row.variants()) {
            builder.variant(Variant.of(variant.sku(), attributesAsText(variant.attributes()), variant.images()));
        }
        return builder.build();
    }

    private static Bundle toBundle(BundleRow row) {
        List<Bundle.Component> components = new ArrayList<>();
        for (ComponentRow component : row.components()) {
            components.add(new Bundle.Component(component.productKey(), Sku.of(component.sku()),
                    component.quantity()));
        }
        Map<Currency, Money> savings = new LinkedHashMap<>();
        for (MoneyRow saving : row.savings()) {
            Money money = SeedMoney.of(saving.centAmount(), saving.currencyCode());
            savings.put(money.currency(), money);
        }
        return new Bundle(components, savings);
    }

    /** Attribute values are enum keys, text, numbers or booleans in the seed; the domain keeps them as text. */
    private static Map<String, String> attributesAsText(Map<String, Object> attributes) {
        Map<String, String> text = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : attributes.entrySet()) {
            text.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        return text;
    }
}
