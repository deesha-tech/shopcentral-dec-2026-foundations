package com.shopcentral.monolith.catalog.domain;

/** How goods leave a supply channel. The part of a channel that varies, held by composition. */
public enum Fulfilment {

    // TODO(lab-5.1): give each constant its data through the constructor, as ProductStatus has in CJ-02:
    //  DELIVERY(true, false, "warehouse") and PICKUP(false, true, "pickup store"), kept in three private final
    //  fields, and return them from the three methods below.

    /** A warehouse: ships to the customer's address. */
    DELIVERY,

    /** A shop: the customer collects in person. */
    PICKUP;

    public boolean shipsToCustomers() {
        throw new UnsupportedOperationException("TODO(lab-5.1)");
    }

    public boolean allowsCollection() {
        throw new UnsupportedOperationException("TODO(lab-5.1)");
    }

    String label() {
        throw new UnsupportedOperationException("TODO(lab-5.1)");
    }
}
