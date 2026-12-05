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
// TODO(lab-1.3): compare this class with your Variant record. List what the record generates that this class
//  has to write by hand, then write one sentence on why Product stays a class. Keep the answer for the review.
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
        // TODO(lab-4.1): these two lines share the builder's lists, so a later builder.variant(...) changes this
        //  product. Take defensive copies with List.copyOf, which are also unmodifiable.
        this.categoryKeys = builder.categoryKeys;
        this.variants = builder.variants;
        this.status = builder.status;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** A builder pre-filled with this product, for building a changed copy. */
    public Builder toBuilder() {
        // TODO(lab-4.3): a new Builder with key, name, slug and status set, and every category key and variant added.
        throw new UnsupportedOperationException("TODO(lab-4.3)");
    }

    /** The same product in another status. Refuses a move the status does not allow. */
    public Product withStatus(ProductStatus next) {
        Objects.requireNonNull(next, "status");
        // TODO(lab-6.2): refuse a move that status.canMoveTo(next) does not allow, with an IllegalStateException
        //  reading "Product <key> cannot move from <status> to <next>".
        // TODO(lab-4.3): return toBuilder().status(next).build().
        throw new UnsupportedOperationException("TODO(lab-4.3)");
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

    // TODO(lab-5.2): equals and hashCode. A product is an entity: two products are equal when their keys are.
    // TODO(lab-5.3): toString, short and safe for logs: Product[key=cotton-kurta, status=DRAFT, variants=2].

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
            // TODO(lab-4.2): check every rule here, once: key, name and slug are not null, the key is not blank,
            //  there is at least one variant, and no SKU appears twice (collect sku().value() into a HashSet).
            return new Product(this);
        }
    }
}
