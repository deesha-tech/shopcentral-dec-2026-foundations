package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.catalog.infrastructure.SeedChannels;
import com.shopcentral.monolith.catalog.infrastructure.SeedStores;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Lab 5: composition over inheritance. The first two tests show the inheritance design and the Liskov violation
 * a test catches; the last two show that the composed design keeps every supply channel substitutable.
 */
@Disabled("enable in Lab 5")
class ChannelSubstitutionTest {

    /** The tempting design: a pickup store is a warehouse that cannot ship. */
    static class Warehouse {
        String dispatch(String orderNumber) {
            return orderNumber + " dispatched";
        }
    }

    static class PickupStoreAsWarehouse extends Warehouse {
        @Override
        String dispatch(String orderNumber) {
            throw new UnsupportedOperationException("A pickup store does not ship");
        }
    }

    /** Code written against the base type, which must work for every subtype. */
    private static List<String> dispatchAll(List<Warehouse> warehouses, String orderNumber) {
        List<String> receipts = new ArrayList<>();
        for (Warehouse warehouse : warehouses) {
            receipts.add(warehouse.dispatch(orderNumber));
        }
        return receipts;
    }

    @Test
    void codeWrittenForTheBaseTypeWorksWithWarehouses() {
        assertThat(dispatchAll(List.of(new Warehouse(), new Warehouse()), "SC-000001")).hasSize(2);
    }

    @Test
    void theSubclassThatRefusesBreaksTheBaseTypesContract() {
        List<Warehouse> mixed = List.of(new Warehouse(), new PickupStoreAsWarehouse());

        assertThatThrownBy(() -> dispatchAll(mixed, "SC-000001"))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("A pickup store does not ship");
    }

    @Test
    void everySeededChannelHonoursTheChannelContract() {
        for (Channel channel : SeedChannels.all()) {
            assertThat(channel.key()).as("key of %s", channel).isNotBlank();
            assertThat(channel.displayName("de-DE")).as("name of %s", channel).isNotBlank();
            assertThat(channel.belongsTo(storeOf(channel))).as("store of %s", channel).isTrue();
        }
    }

    @Test
    void everySupplyChannelAnswersHowItFulfilsInsteadOfThrowing() {
        int warehouses = 0;
        int pickupStores = 0;
        for (Channel channel : SeedChannels.all()) {
            if (channel instanceof SupplyChannel supply) {
                assertThat(supply.shipsToCustomers()).isNotEqualTo(supply.isPickup());
                if (supply.shipsToCustomers()) {
                    warehouses++;
                } else {
                    pickupStores++;
                }
            }
        }
        assertThat(warehouses).isEqualTo(3);
        assertThat(pickupStores).isEqualTo(4);
    }

    private static Store storeOf(Channel channel) {
        for (SeedStores seed : SeedStores.values()) {
            if (seed.key().equals(channel.storeKey())) {
                return seed.toStore();
            }
        }
        throw new AssertionError("No seeded store " + channel.storeKey());
    }
}
