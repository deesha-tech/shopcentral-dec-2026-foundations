package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;

/**
 * A channel of a store: where it sells ({@link DistributionChannel}, the web shop) or where its stock sits
 * ({@link SupplyChannel}, a warehouse or a pickup store).
 *
 * <p>An interface says what every channel can do. It has three kinds of method besides the abstract ones:
 * <ul>
 *   <li><b>default</b> methods, inherited by every implementation and built only on the abstract ones;</li>
 *   <li><b>static</b> methods, called on the interface itself: here the factories;</li>
 *   <li><b>private</b> methods, helpers the default and static methods share and nobody else sees.</li>
 * </ul>
 */
public interface Channel {

    String key();

    /** The key of the store the channel belongs to. */
    String storeKey();

    LocalizedString name();

    // TODO(lab-1.1): give the two default methods their bodies, built only on the abstract methods above.
    //  belongsTo compares storeKey() with the store's key (and refuses a null store). displayName resolves
    //  name() for the language tag, after a private static helper requireText(value, what) has refused a null
    //  or blank tag. Write that helper at the bottom of the interface; step 1.2 uses it too.

    /** Whether this channel belongs to {@code store}. Every channel gets this for free. */
    default boolean belongsTo(Store store) {
        throw new UnsupportedOperationException("TODO(lab-1.1)");
    }

    /** The channel's name in a language, through the {@link LocalizedString} fallback. */
    default String displayName(String languageTag) {
        throw new UnsupportedOperationException("TODO(lab-1.1)");
    }

    // TODO(lab-1.2): the three static factories. Each builds its class with an English name made by a second
    //  private static helper, englishName(name), which calls requireText(name, "name"). A warehouse is a
    //  SupplyChannel with Fulfilment.DELIVERY, a pickup store a SupplyChannel with Fulfilment.PICKUP.

    /** The web shop of a store. Prices scoped to it are web-only offers. */
    static DistributionChannel distribution(String key, String storeKey, String englishName) {
        throw new UnsupportedOperationException("TODO(lab-1.2)");
    }

    /** A warehouse that ships to customers. */
    static SupplyChannel warehouse(String key, String storeKey, String englishName) {
        throw new UnsupportedOperationException("TODO(lab-1.2)");
    }

    /** A shop where customers collect their order. */
    static SupplyChannel pickupStore(String key, String storeKey, String englishName) {
        throw new UnsupportedOperationException("TODO(lab-1.2)");
    }
}
