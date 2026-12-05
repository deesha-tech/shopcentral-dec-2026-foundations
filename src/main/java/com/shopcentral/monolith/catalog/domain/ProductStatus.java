package com.shopcentral.monolith.catalog.domain;

/**
 * Where a product is in its life. An enum with behaviour: each status knows whether shoppers can see it and
 * which statuses it may move to, so no {@code if} chain elsewhere has to know.
 */
public enum ProductStatus {

    // TODO(lab-6.1): give each constant its visibility through a constructor argument, DRAFT(false),
    //  PUBLISHED(true), ARCHIVED(false), stored in a final field. Then make canMoveTo abstract and give each
    //  constant a body: DRAFT may go to PUBLISHED or ARCHIVED, PUBLISHED to DRAFT or ARCHIVED, ARCHIVED to DRAFT.
    DRAFT,
    PUBLISHED,
    ARCHIVED;

    public boolean isVisibleInStorefront() {
        throw new UnsupportedOperationException("TODO(lab-6.1)");
    }

    public boolean canMoveTo(ProductStatus next) {
        throw new UnsupportedOperationException("TODO(lab-6.1)");
    }
}
