package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;

/**
 * What every channel shares: its fields, their validation, equality by key and {@code toString}. An abstract
 * class can hold state and constructors; an interface cannot. Subclasses add only what is different about them.
 *
 * <p>{@link #toString()} is a template method: the abstract class fixes the format and asks the subclass for
 * one part of it, {@code role()}.
 */
public abstract class AbstractChannel implements Channel {

    private final String key;
    private final String storeKey;
    private final LocalizedString name;

    protected AbstractChannel(String key, String storeKey, LocalizedString name) {
        // TODO(lab-1.3): validate once, for every subclass. Refuse a null key, storeKey or name with
        //  Objects.requireNonNull (the message is the field's name), and a blank key with an
        //  IllegalArgumentException, "A channel key cannot be blank".
        this.key = key;
        this.storeKey = storeKey;
        this.name = name;
    }

    // TODO(lab-1.4): the template method. Declare  protected abstract String role();  the one part a subclass
    //  must supply ("distribution", "warehouse", "pickup store"). Then override toString, final, to return
    //  role() + " " + key + " of " + storeKey.

    @Override
    public final String key() {
        return key;
    }

    @Override
    public final String storeKey() {
        return storeKey;
    }

    @Override
    public final LocalizedString name() {
        return name;
    }

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        return key.equals(((AbstractChannel) other).key);
    }

    @Override
    public final int hashCode() {
        return key.hashCode();
    }
}
