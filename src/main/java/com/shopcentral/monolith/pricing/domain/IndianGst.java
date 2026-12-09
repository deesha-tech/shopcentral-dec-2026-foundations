package com.shopcentral.monolith.pricing.domain;

/** India's GST as a class: 18 % standard, 12 % apparel, 5 % food, books exempt. */
public final class IndianGst implements TaxStrategy {

    @Override
    public String country() {
        return "IN";
    }

    @Override
    public int ratePermyriad(TaxCategory category) {
        switch (category) {
            case APPAREL:
                return 1200;
            case FOOD:
                return 500;
            case BOOKS:
                return 0;
            default:
                return 1800;
        }
    }
}
