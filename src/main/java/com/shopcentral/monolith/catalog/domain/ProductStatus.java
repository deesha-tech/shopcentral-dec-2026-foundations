package com.shopcentral.monolith.catalog.domain;

/**
 * Where a product is in its life. An enum with behaviour: each status knows whether shoppers can see it and
 * which statuses it may move to, so no {@code if} chain elsewhere has to know.
 */
public enum ProductStatus {

    DRAFT(false) {
        @Override
        public boolean canMoveTo(ProductStatus next) {
            return next == PUBLISHED || next == ARCHIVED;
        }
    },

    PUBLISHED(true) {
        @Override
        public boolean canMoveTo(ProductStatus next) {
            return next == DRAFT || next == ARCHIVED;
        }
    },

    ARCHIVED(false) {
        @Override
        public boolean canMoveTo(ProductStatus next) {
            return next == DRAFT;
        }
    };

    private final boolean visibleInStorefront;

    ProductStatus(boolean visibleInStorefront) {
        this.visibleInStorefront = visibleInStorefront;
    }

    public boolean isVisibleInStorefront() {
        return visibleInStorefront;
    }

    public abstract boolean canMoveTo(ProductStatus next);
}
