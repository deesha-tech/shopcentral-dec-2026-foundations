package com.shopcentral.monolith.pricing.domain;

/** UK VAT as a class: 20 %, with food and books zero-rated. */
public final class UkVat implements TaxStrategy {

    // TODO(lab-4.3): the country and the rates: "GB"; 2000, but 0 for FOOD and BOOKS.

    @Override
    public String country() {
        throw new UnsupportedOperationException("TODO(lab-4.3)");
    }

    @Override
    public int ratePermyriad(TaxCategory category) {
        throw new UnsupportedOperationException("TODO(lab-4.3)");
    }
}
