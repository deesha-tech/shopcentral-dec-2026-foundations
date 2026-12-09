package com.shopcentral.monolith.pricing.domain;

/**
 * The tax strategy as an enum: one constant per country, each with its own body. Compact, and the set of
 * countries is closed: adding one is a code change. Compare {@link TaxStrategies}, the same rules as classes.
 */
public enum CountryTax implements TaxStrategy {

    INDIA("IN") {
        @Override
        public int ratePermyriad(TaxCategory category) {
            return switch (category) {
                case STANDARD -> 1800;
                case APPAREL -> 1200;
                case FOOD -> 500;
                case BOOKS -> 0;
            };
        }
    },

    // TODO(lab-4.2): the same for the other two countries, as switch expressions without a default.
    //  GB: STANDARD and APPAREL 2000, FOOD and BOOKS 0. DE: STANDARD and APPAREL 1900, FOOD and BOOKS 700.

    UNITED_KINGDOM("GB") {
        @Override
        public int ratePermyriad(TaxCategory category) {
            throw new UnsupportedOperationException("TODO(lab-4.2)");
        }
    },

    GERMANY("DE") {
        @Override
        public int ratePermyriad(TaxCategory category) {
            throw new UnsupportedOperationException("TODO(lab-4.2)");
        }
    };

    private final String country;

    CountryTax(String country) {
        this.country = country;
    }

    @Override
    public String country() {
        return country;
    }

    public static CountryTax forCountry(String country) {
        for (CountryTax tax : values()) {
            if (tax.country.equals(country)) {
                return tax;
            }
        }
        throw new IllegalArgumentException("No tax rules for country '" + country + "'");
    }
}
