package com.shopcentral.monolith.catalog.application;

import com.shopcentral.monolith.catalog.domain.Channel;
import com.shopcentral.monolith.catalog.domain.DistributionChannel;
import com.shopcentral.monolith.catalog.domain.Store;
import com.shopcentral.monolith.catalog.domain.SupplyChannel;

import java.util.ArrayList;
import java.util.List;

/** The channels use case: a store's web shops and stock locations. CJ-06 replaces the list with a repository. */
public final class ChannelService {

    private final List<Channel> channels;

    public ChannelService(List<Channel> channels) {
        this.channels = List.copyOf(channels);
    }

    /** The channel with this key, or {@code null} when there is none. */
    public Channel findByKey(String key) {
        for (Channel channel : channels) {
            if (channel.key().equals(key)) {
                return channel;
            }
        }
        return null;
    }

    public List<DistributionChannel> distributionChannelsOf(Store store) {
        List<DistributionChannel> result = new ArrayList<>();
        for (Channel channel : channels) {
            if (channel.belongsTo(store) && channel instanceof DistributionChannel distribution) {
                result.add(distribution);
            }
        }
        return result;
    }

    public List<SupplyChannel> supplyChannelsOf(Store store) {
        List<SupplyChannel> result = new ArrayList<>();
        for (Channel channel : channels) {
            if (channel.belongsTo(store) && channel instanceof SupplyChannel supply) {
                result.add(supply);
            }
        }
        return result;
    }
}
