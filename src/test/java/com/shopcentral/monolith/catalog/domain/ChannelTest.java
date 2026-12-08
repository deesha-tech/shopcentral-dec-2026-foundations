package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.catalog.infrastructure.SeedStores;
import com.shopcentral.monolith.shared.domain.LocalizedString;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Lab 1: an interface with default, static and private methods, and an abstract class that holds the state. */
@Disabled("enable in Lab 1")
class ChannelTest {

    private static final Store INDIA = SeedStores.INDIA.toStore();
    private static final Store UK = SeedStores.UNITED_KINGDOM.toStore();

    @Test
    @Disabled("enable in Lab 5")
    void staticFactoriesOnTheInterfaceBuildEachKindOfChannel() {
        Channel web = Channel.distribution("in-web", "shopcentral-in", "ShopCentral India Online");
        Channel warehouse = Channel.warehouse("in-mumbai-dc", "shopcentral-in", "Mumbai Distribution Centre");
        Channel shop = Channel.pickupStore("in-mumbai-store", "shopcentral-in", "ShopCentral Store, Bandra");

        assertThat(web).isInstanceOf(DistributionChannel.class);
        assertThat(warehouse).isInstanceOf(SupplyChannel.class);
        assertThat(((SupplyChannel) shop).isPickup()).isTrue();
        assertThat(((SupplyChannel) warehouse).shipsToCustomers()).isTrue();
    }

    @Test
    void everyChannelInheritsTheDefaultMethods() {
        Channel web = Channel.distribution("in-web", "shopcentral-in", "ShopCentral India Online");

        assertThat(web.belongsTo(INDIA)).isTrue();
        assertThat(web.belongsTo(UK)).isFalse();
        assertThat(web.displayName("hi-IN")).isEqualTo("ShopCentral India Online");
    }

    @Test
    void thePrivateHelperRefusesABlankName() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Channel.distribution("in-web", "shopcentral-in", " "))
                .withMessage("A channel's name cannot be blank");
        assertThatNullPointerException()
                .isThrownBy(() -> Channel.distribution("in-web", "shopcentral-in", "Online").displayName(null))
                .withMessage("languageTag");
    }

    @Test
    void theAbstractClassValidatesOnceForEverySubclass() {
        LocalizedString name = LocalizedString.of("en", "Web");

        assertThatIllegalArgumentException().isThrownBy(() -> new DistributionChannel("", "shopcentral-in", name))
                .withMessage("A channel key cannot be blank");
        assertThatNullPointerException()
                .isThrownBy(() -> new SupplyChannel("in-dc", null, name, Fulfilment.DELIVERY))
                .withMessage("storeKey");
        assertThat(Modifier.isAbstract(AbstractChannel.class.getModifiers())).isTrue();
    }

    @Test
    @Disabled("enable in Lab 5")
    void theAbstractClassFixesEqualityAndTheToStringTemplate() {
        Channel web = Channel.distribution("in-web", "shopcentral-in", "ShopCentral India Online");
        Channel sameKey = Channel.distribution("in-web", "shopcentral-in", "Renamed");
        Channel shop = Channel.pickupStore("in-mumbai-store", "shopcentral-in", "Bandra");

        assertThat(web).isEqualTo(sameKey).hasSameHashCodeAs(sameKey);
        assertThat(web).hasToString("distribution in-web of shopcentral-in");
        assertThat(shop).hasToString("pickup store in-mumbai-store of shopcentral-in");
    }
}
