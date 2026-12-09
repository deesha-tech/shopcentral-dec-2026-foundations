package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.pricing.application.ProductPrice;
import com.shopcentral.monolith.pricing.application.ProductPriceService;
import com.shopcentral.monolith.pricing.domain.PriceContext;
import com.shopcentral.monolith.shared.api.MoneyView;

/** Builds a {@link ProductView}: the product resolved in a locale, priced in a price context. */
final class ProductViewAssembler {

    private final ProductPriceService priceService;

    ProductViewAssembler(ProductPriceService priceService) {
        this.priceService = priceService;
    }

    /** The view with the product's card price: a bundle's roll-up, else the master variant's price. */
    ProductView toView(Product product, PriceContext context, String locale) {
        return toView(product, priceService.cardPrice(product, context), context, locale);
    }

    /** The view with a card price computed earlier, such as by a listing. */
    ProductView toView(Product product, ProductPrice cardPrice, PriceContext context, String locale) {
        ProductPrice recurring = priceService.recurringPrice(product, context);
        return new ProductView(
                product.key(),
                product.name().resolve(locale),
                product.slug().resolve(locale),
                MoneyView.of(cardPrice.price()),
                MoneyView.of(cardPrice.originalPrice()),
                MoneyView.of(recurring.price()),
                MoneyView.of(recurring.originalPrice()),
                product.masterVariant().firstImage(),
                product.description() == null ? null : product.description().resolve(locale),
                product.masterVariant().sku().value(),
                product.isBundle(),
                product.isSubscribable());
    }
}
