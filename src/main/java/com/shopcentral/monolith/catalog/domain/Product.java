package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * A product: a kurta, a cast-iron pan, a phone, a bag of rice. A class, not a record, because a product has an
 * identity that outlives its data: rename it, add a variant, publish it, and it is still the same product. Its
 * identity is its key, so {@link #equals} compares keys only.
 *
 * <p>Immutable. Build one with {@link #builder()}; change one with {@link #withStatus} or {@link #toBuilder()},
 * which return a new product.
 */
public final class Product {

    private final String key;
    private final LocalizedString name;
    private final LocalizedString slug;
    private final List<String> categoryKeys;
    private final List<Variant> variants;
    private final ProductStatus status;

    private Product(Builder builder) {
        this.key = builder.key;
        this.name = builder.name;
        this.slug = builder.slug;
        this.categoryKeys = List.copyOf(builder.categoryKeys);
        this.variants = List.copyOf(builder.variants);
        this.status = builder.status;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** A builder pre-filled with this product, for building a changed copy. */
    public Builder toBuilder() {
        Builder builder = new Builder().key(key).name(name).slug(slug).status(status);
        categoryKeys.forEach(builder::categoryKey);
        variants.forEach(builder::variant);
        return builder;
    }

    /** The same product in another status. Refuses a move the status does not allow. */
    public Product withStatus(ProductStatus next) {
        Objects.requireNonNull(next, "status");
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Product " + key + " cannot move from " + status + " to " + next);
        }
        return toBuilder().status(next).build();
    }

    public String key() {
        return key;
    }

    public LocalizedString name() {
        return name;
    }

    public LocalizedString slug() {
        return slug;
    }

    /** Unmodifiable. */
    public List<String> categoryKeys() {
        return categoryKeys;
    }

    /** Unmodifiable, never empty. The first is the master variant. */
    public List<Variant> variants() {
        return variants;
    }

    public Variant masterVariant() {
        return variants.get(0);
    }

    public ProductStatus status() {
        return status;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Product)) {
            return false;
        }
        return key.equals(((Product) other).key);
    }

    @Override
    public int hashCode() {
        return key.hashCode();
    }

    @Override
    public String toString() {
        return "Product[key=" + key + ", status=" + status + ", variants=" + variants.size() + "]";
    }

    /** Builds a {@link Product}, checking every rule once, in {@link #build()}. */
    public static final class Builder {

        private String key;
        private LocalizedString name;
        private LocalizedString slug;
        private final List<String> categoryKeys = new ArrayList<>();
        private final List<Variant> variants = new ArrayList<>();
        private ProductStatus status = ProductStatus.DRAFT;

        private Builder() {
        }

        public Builder key(String key) {
            this.key = key;
            return this;
        }

        public Builder name(LocalizedString name) {
            this.name = name;
            return this;
        }

        public Builder slug(LocalizedString slug) {
            this.slug = slug;
            return this;
        }

        public Builder categoryKey(String categoryKey) {
            this.categoryKeys.add(Objects.requireNonNull(categoryKey, "categoryKey"));
            return this;
        }

        public Builder variant(Variant variant) {
            this.variants.add(Objects.requireNonNull(variant, "variant"));
            return this;
        }

        public Builder status(ProductStatus status) {
            this.status = Objects.requireNonNull(status, "status");
            return this;
        }

        public Product build() {
            Objects.requireNonNull(key, "key");
            Objects.requireNonNull(name, "name");
            Objects.requireNonNull(slug, "slug");
            if (key.isBlank()) {
                throw new IllegalArgumentException("A product key cannot be blank");
            }
            if (variants.isEmpty()) {
                throw new IllegalArgumentException("Product " + key + " needs at least one variant");
            }
            Set<String> skus = new HashSet<>();
            for (Variant variant : variants) {
                if (!skus.add(variant.sku().value())) {
                    throw new IllegalArgumentException("Product " + key + " has SKU " + variant.sku() + " twice");
                }
            }
            return new Product(this);
        }
    }
}
