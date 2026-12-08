package com.shopcentral.monolith.pricing.application;

import com.shopcentral.monolith.catalog.domain.Bundle;
import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.catalog.domain.ProductIndex;
import com.shopcentral.monolith.catalog.domain.Sku;
import com.shopcentral.monolith.pricing.domain.BasePrices;
import com.shopcentral.monolith.shared.domain.Money;

import java.util.ArrayList;
import java.util.Currency;
import java.util.List;

/**
 * Prices a product for the catalogue from its base prices in one currency. Bundles roll up their components
 * (contract §15.4). Pre-built.
 *
 * <p>CJ-04 replaces the base price with the price selected for the shopper (country, channel, customer group,
 * contract §15.1) and adds product discounts; the method names stay.
 */
public final class ProductPriceService {

    private final BasePrices prices;
    private final ProductIndex products;

    public ProductPriceService(BasePrices prices, ProductIndex products) {
        this.prices = prices;
        this.products = products;
    }

    /** The price on a card: a bundle's roll-up (struck through at its components' total), else the base price. */
    public ProductPrice cardPrice(Product product, Currency currency) {
        if (!product.isBundle()) {
            return oneTimePrice(product, currency);
        }
        BundlePrice rollUp = bundlePrice(product, currency);
        if (rollUp.totalPrice() == null) {
            return ProductPrice.none();
        }
        boolean saves = rollUp.totalPrice().compareTo(rollUp.componentsTotal()) < 0;
        return new ProductPrice(rollUp.totalPrice(), saves ? rollUp.componentsTotal() : null);
    }

    /** The roll-up of a bundle; for an ordinary product, no components and no prices. */
    public BundlePrice bundlePrice(Product product, Currency currency) {
        Bundle bundle = product.bundle();
        if (bundle == null) {
            return new BundlePrice(null, null, null, List.of());
        }
        List<BundlePrice.ComponentPrice> components = new ArrayList<>();
        Money componentsTotal = Money.zero(currency);
        boolean complete = true;
        for (Bundle.Component component : bundle.components()) {
            Product componentProduct = products.bySku(component.sku());
            ProductPrice price = priceOf(componentProduct, component.sku(), currency);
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
        Money savings = bundle.savingIn(currency);
        if (savings == null) {
            savings = Money.zero(currency);
        }
        Money total = componentsTotal.minus(savings);
        if (total.isNegative()) {
            total = Money.zero(currency);
        }
        return new BundlePrice(total, componentsTotal, savings, components);
    }

    /** The one-time price of the master variant. */
    public ProductPrice oneTimePrice(Product product, Currency currency) {
        return priceOf(product, product.masterVariant().sku(), currency);
    }

    /** The base price of one SKU of {@code product}, or none when it has no price in {@code currency}. */
    public ProductPrice priceOf(Product product, Sku sku, Currency currency) {
        Money base = prices.find(sku, currency);
        return base == null ? ProductPrice.none() : new ProductPrice(base, null);
    }
}
