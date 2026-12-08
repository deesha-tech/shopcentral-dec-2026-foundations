package com.shopcentral.monolith.pricing.domain;

/** German MwSt. as a class: 19 %, with the reduced 7 % for food and books. */
public final class GermanMwSt implements TaxStrategy {

    // TODO(lab-4.3): the country and the rates: "DE"; 1900, but 700 for FOOD and BOOKS.

    @Override
    public String country() {
        throw new UnsupportedOperationException("TODO(lab-4.3)");
    }

    @Override
    public int ratePermyriad(TaxCategory category) {
        throw new UnsupportedOperationException("TODO(lab-4.3)");
    }
}
