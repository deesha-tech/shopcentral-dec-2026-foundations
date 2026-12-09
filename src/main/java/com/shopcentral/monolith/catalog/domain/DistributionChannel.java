package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.shared.domain.LocalizedString;

/** Where a store sells: its web shop ({@code in-web}, {@code uk-web}, {@code de-web}). */
public final class DistributionChannel extends AbstractChannel {

    public DistributionChannel(String key, String storeKey, LocalizedString name) {
        super(key, storeKey, name);
    }

    // TODO(lab-1.5): override role() to return "distribution". Until you do, step 1.4 does not compile here.
}
