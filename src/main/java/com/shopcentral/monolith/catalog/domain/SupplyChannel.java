package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;

/**
 * Where a store's stock sits: a warehouse that ships, or a pickup store where shoppers collect.
 *
 * <p>Composition, not inheritance. A pickup store is not "a warehouse that cannot ship"; a subclass that
 * overrode {@code ship()} to throw would break every caller written against the warehouse (the Liskov
 * substitution principle). Instead every supply channel <i>has</i> a {@link Fulfilment}, and asks it.
 */
public final class SupplyChannel extends AbstractChannel {

    // TODO(lab-5.2): keep the fulfilment in a private final field (refuse null in the constructor), return it
    //  from fulfilment(), and answer the three questions below by asking it: shipsToCustomers(),
    //  isPickup() and role().

    public SupplyChannel(String key, String storeKey, LocalizedString name, Fulfilment fulfilment) {
        super(key, storeKey, name);
    }

    public Fulfilment fulfilment() {
        throw new UnsupportedOperationException("TODO(lab-5.2)");
    }

    public boolean shipsToCustomers() {
        throw new UnsupportedOperationException("TODO(lab-5.2)");
    }

    public boolean isPickup() {
        throw new UnsupportedOperationException("TODO(lab-5.2)");
    }

    /** What kind of channel this is, for {@code toString()}: "warehouse" or "pickup store". */
    protected String role() {
        throw new UnsupportedOperationException("TODO(lab-5.2)");
    }
}
