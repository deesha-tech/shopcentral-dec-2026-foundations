package com.shopcentral.monolith.catalog.domain;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lab 2: inside {@code HashMap}. A key's {@code hashCode} picks the bucket and {@code equals} searches it, so a
 * poor hash costs speed and a key that changes after insertion is lost.
 */
class HashMapInternalsTest {

    /** A SKU-like key whose value can change: the bug. */
    static final class MutableSku {
        String value;

        MutableSku(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof MutableSku sku && sku.value.equals(value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    /** A key with a legal but useless hash: every instance lands in the same bucket. */
    static final class ConstantHashKey {
        static int equalsCalls;
        final String value;

        ConstantHashKey(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object other) {
            equalsCalls++;
            return other instanceof ConstantHashKey key && key.value.equals(value);
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    @Test
    void aKeyThatChangesAfterInsertionIsLost() {
        Map<MutableSku, Integer> stock = new HashMap<>();
        MutableSku sku = new MutableSku("KURTA-COT-IND-M");
        stock.put(sku, 12);

        sku.value = "KURTA-COT-IND-L"; // the hash changes, the entry stays in the old bucket

        assertThat(stock.get(sku)).isNull();
        assertThat(stock.get(new MutableSku("KURTA-COT-IND-M"))).isNull();
        assertThat(stock).hasSize(1);
        assertThat(stock.containsKey(sku)).isFalse();
    }

    @Test
    void anImmutableKeyCannotBeLost() {
        Map<Sku, Integer> stock = new HashMap<>();
        stock.put(Sku.of("KURTA-COT-IND-M"), 12);

        assertThat(stock.get(Sku.of(" kurta-cot-ind-m "))).isEqualTo(12);
    }

    @Test
    void aConstantHashStillWorksButEveryLookupWalksOneBucket() {
        Set<ConstantHashKey> keys = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            keys.add(new ConstantHashKey("SKU-" + i));
        }
        ConstantHashKey.equalsCalls = 0;

        assertThat(keys.contains(new ConstantHashKey("SKU-99"))).isTrue();
        // With a good hash this takes about one equals call; here it compares against the colliding entries.
        assertThat(ConstantHashKey.equalsCalls).isGreaterThan(1);
    }

    @Test
    void equalObjectsMustHaveEqualHashes() {
        Product a = Product.builder().key("cotton-kurta").name(name()).slug(name())
                .variant(Variant.of("KURTA-1", Map.of())).build();
        Product renamed = a.toBuilder().name(com.shopcentral.monolith.shared.domain.LocalizedString.of("en", "New"))
                .build();

        assertThat(a).isEqualTo(renamed);
        assertThat(a.hashCode()).isEqualTo(renamed.hashCode());
        assertThat(Objects.hash("KURTA-1")).isEqualTo(Objects.hash("KURTA-1"));
    }

    private static com.shopcentral.monolith.shared.domain.LocalizedString name() {
        return com.shopcentral.monolith.shared.domain.LocalizedString.of("en", "Cotton kurta");
    }
}
