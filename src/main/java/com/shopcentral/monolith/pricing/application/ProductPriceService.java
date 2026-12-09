package com.shopcentral.monolith.pricing.application;

import com.shopcentral.monolith.catalog.domain.Bundle;
import com.shopcentral.monolith.catalog.domain.CategoryTree;
import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.catalog.domain.ProductIndex;
import com.shopcentral.monolith.catalog.domain.Sku;
import com.shopcentral.monolith.pricing.domain.DiscountCalculator;
import com.shopcentral.monolith.pricing.domain.Price;
import com.shopcentral.monolith.pricing.domain.PriceContext;
import com.shopcentral.monolith.pricing.domain.PriceSelector;
import com.shopcentral.monolith.pricing.domain.ProductDiscount;
import com.shopcentral.monolith.shared.domain.Money;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Prices a product for the catalogue: the selected price row (§15.1), then at most one product discount, the
 * matching one with the highest sort order (§15.2). A category discount covers the category's subtree. Bundles
 * roll up their components (§15.4). Pre-built: the selection and the discount arithmetic it calls are the labs.
 *
 * <p>The price rows are grouped by SKU once, here; CJ-06 puts them behind a repository port.
 */
public final class ProductPriceService {

    /** The recurrence policy the catalogue shows a Subscribe &amp; Save price for. */
    public static final String CATALOG_RECURRENCE_POLICY = "monthly";

    private final Map<Sku, List<Price>> pricesBySku = new HashMap<>();
    private final List<ProductDiscount> discounts;
    private final ProductIndex products;
    private final CategoryTree categories;

    public ProductPriceService(List<Price> prices, List<ProductDiscount> discounts, ProductIndex products,
                               CategoryTree categories) {
        for (Price price : prices) {
            List<Price> rows = pricesBySku.get(price.sku());
            if (rows == null) {
                rows = new ArrayList<>();
                pricesBySku.put(price.sku(), rows);
            }
            rows.add(price);
        }
        this.discounts = List.copyOf(discounts);
        this.products = products;
        this.categories = categories;
    }

    /** The price on a card: a bundle's roll-up (struck through at its components' total), else the one-time price. */
    public ProductPrice cardPrice(Product product, PriceContext context) {
        if (!product.isBundle()) {
            return oneTimePrice(product, context);
        }
        BundlePrice rollUp = bundlePrice(product, context);
        if (rollUp.totalPrice() == null) {
            return ProductPrice.none();
        }
        boolean saves = rollUp.totalPrice().compareTo(rollUp.componentsTotal()) < 0;
        return new ProductPrice(rollUp.totalPrice(), saves ? rollUp.componentsTotal() : null);
    }

    /** The roll-up of a bundle; for an ordinary product, no components and no prices. */
    public BundlePrice bundlePrice(Product product, PriceContext context) {
        Bundle bundle = product.bundle();
        if (bundle == null) {
            return new BundlePrice(null, null, null, List.of());
        }
        List<BundlePrice.ComponentPrice> components = new ArrayList<>();
        Money componentsTotal = Money.zero(context.currency());
        boolean complete = true;
        for (Bundle.Component component : bundle.components()) {
            Product componentProduct = products.bySku(component.sku());
            ProductPrice price = priceOf(componentProduct, component.sku(), context, null);
            components.add(new BundlePrice.ComponentPrice(component, componentProduct, price));
            if (price.exists()) {
                componentsTotal = componentsTotal.plus(price.price().times(component.quantity()));
            } else {
                complete = false;
            }
        }
        if (!complete) {
            return new BundlePrice(null, null, null, components);
        }
        Money savings = bundle.savingIn(context.currency());
        if (savings == null) {
            savings = Money.zero(context.currency());
        }
        Money total = componentsTotal.minus(savings);
        if (total.isNegative()) {
            total = Money.zero(context.currency());
        }
        return new BundlePrice(total, componentsTotal, savings, components);
    }

    /** The one-time price of the master variant. */
    public ProductPrice oneTimePrice(Product product, PriceContext context) {
        return priceOf(product, product.masterVariant().sku(), context, null);
    }

    /** The monthly Subscribe &amp; Save price of the master variant, when the product is subscribable. */
    public ProductPrice recurringPrice(Product product, PriceContext context) {
        if (!product.isSubscribable()) {
            return ProductPrice.none();
        }
        return priceOf(product, product.masterVariant().sku(), context, CATALOG_RECURRENCE_POLICY);
    }

    /** The price of one SKU of {@code product}: one-time when {@code recurrencePolicy} is {@code null}. */
    public ProductPrice priceOf(Product product, Sku sku, PriceContext context, String recurrencePolicy) {
        List<Price> rows = pricesBySku.getOrDefault(sku, List.of());
        Price selected = PriceSelector.select(rows, sku, context, recurrencePolicy);
        if (selected == null) {
            return ProductPrice.none();
        }
        Money value = selected.value();
        ProductDiscount discount = bestDiscountFor(product, sku);
        if (discount == null) {
            return new ProductPrice(value, null);
        }
        Money discounted = DiscountCalculator.applyTo(discount.rule(), value);
        return discounted.compareTo(value) < 0 ? new ProductPrice(discounted, value) : new ProductPrice(value, null);
    }

    private ProductDiscount bestDiscountFor(Product product, Sku sku) {
        Set<String> categoryKeys = categories.withAncestors(product.categoryKeys());
        ProductDiscount best = null;
        for (ProductDiscount discount : discounts) {
            if (discount.isApplicable() && discount.targets(product.key(), sku.value(), categoryKeys)
                    && (best == null || discount.sortOrder().compareTo(best.sortOrder()) > 0)) {
                best = discount;
            }
        }
        return best;
    }
}
