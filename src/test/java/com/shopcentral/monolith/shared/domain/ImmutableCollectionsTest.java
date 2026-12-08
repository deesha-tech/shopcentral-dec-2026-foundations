package com.shopcentral.monolith.shared.domain;

import com.shopcentral.monolith.catalog.domain.CategoryTree;
import com.shopcentral.monolith.catalog.domain.ProductIndex;
import com.shopcentral.monolith.catalog.infrastructure.CatalogSeed;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Lab 6: immutable collections. {@code List.of} and {@code copyOf} are copies; {@code unmodifiableList} is a view. */
@Disabled("enable in Lab 6")
class ImmutableCollectionsTest {

    @Test
    void listOfCannotChangeAndRefusesNulls() {
        List<String> skus = List.of("KURTA-COT-IND-M", "EARBUDS-BLK");

        assertThatThrownBy(() -> skus.add("TEA-ASM-250G")).isInstanceOf(UnsupportedOperationException.class);
        assertThatNullPointerException().isThrownBy(() -> List.of("KURTA-COT-IND-M", null));
    }

    @Test
    void copyOfIsASnapshotTheSourceCannotChange() {
        List<String> source = new ArrayList<>(List.of("in-web"));
        List<String> copy = List.copyOf(source);

        source.add("uk-web");

        assertThat(copy).containsExactly("in-web");
        assertThat(List.copyOf(copy)).isSameAs(copy); // copying an immutable list is free
    }

    @Test
    void unmodifiableListIsAReadOnlyViewThatShowsLaterChanges() {
        List<String> source = new ArrayList<>(List.of("in-web"));
        List<String> view = Collections.unmodifiableList(source);

        source.add("uk-web");

        assertThat(view).containsExactly("in-web", "uk-web");
        assertThatThrownBy(() -> view.add("de-web")).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void theIndexAndTheTreeHandOutListsNobodyCanChange() {
        ProductIndex index = new ProductIndex(CatalogSeed.products(), List.of("en-IN"));
        assertThatThrownBy(() -> index.all().clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> index.bySlugAnyTag("cotton-kurta").clear())
                .isInstanceOf(UnsupportedOperationException.class);
        assertThat(index.all()).hasSize(41);

        CategoryTree tree = CategoryTree.of(CatalogSeed.categories());
        assertThatThrownBy(() -> tree.roots().clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> tree.children("fashion").clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> tree.subtree("fashion").clear()).isInstanceOf(UnsupportedOperationException.class);
    }
}
