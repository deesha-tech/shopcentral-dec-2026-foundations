package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.pricing.application.ProductPrice;
import com.shopcentral.monolith.pricing.application.ProductPriceService;
import com.shopcentral.monolith.shared.api.MoneyView;

import java.util.Currency;

/** Builds a {@link ProductView}: the product resolved in a locale, priced in a currency. */
final class ProductViewAssembler {

    private final ProductPriceService priceService;

    ProductViewAssembler(ProductPriceService priceService) {
        this.priceService = priceService;
    }

    /** The view with the product's card price: a bundle's roll-up, else the master variant's base price. */
    ProductView toView(Product product, Currency currency, String locale) {
        return toView(product, priceService.cardPrice(product, currency), locale);
    }

    /** The view with a card price computed earlier, such as by a listing. Recurring prices arrive in CJ-04. */
    ProductView toView(Product product, ProductPrice cardPrice, String locale) {
        return new ProductView(
                product.key(),
                product.name().resolve(locale),
                product.slug().resolve(locale),
                MoneyView.of(cardPrice.price()),
                MoneyView.of(cardPrice.originalPrice()),
                null,
                null,
                product.masterVariant().firstImage(),
                product.description() == null ? null : product.description().resolve(locale),
                product.masterVariant().sku().value(),
                product.isBundle(),
                product.isSubscribable());
    }
}
