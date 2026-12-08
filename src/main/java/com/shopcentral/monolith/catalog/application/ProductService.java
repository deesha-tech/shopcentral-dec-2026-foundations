package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.catalog.domain.ProductIndex;

import java.util.Optional;

/**
 * The catalogue's read use cases. Shoppers see published products only: a draft or an archived product is "not
 * found", whatever the index holds. Pre-built; CJ-05 turns "not found" into exceptions, CJ-06 puts the index
 * behind a repository port.
 */
public final class ProductService {

    private final ProductIndex products;

    public ProductService(ProductIndex products) {
        this.products = products;
    }

    /** The published product with this key, if there is one. */
    public Optional<Product> findPublished(String key) {
        Product product = products.byKey(key);
        if (product == null || !product.status().isVisibleInStorefront()) {
            return Optional.empty();
        }
        return Optional.of(product);
    }

    /**
     * Resolves a PDP slug (contract §15.9): the product whose slug in {@code locale} matches, else any product
     * with that slug in another language. Never a different product: no match is empty.
     */
    public Optional<Product> findPublishedBySlug(String slug, String locale) {
        for (Product product : products.findBySlug(slug, locale)) {
            if (product.status().isVisibleInStorefront()) {
                return Optional.of(product);
            }
        }
        return Optional.empty();
    }
}
