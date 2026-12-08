package com.shopcentral.monolith.catalog.domain;

import com.shopcentral.monolith.catalog.infrastructure.CatalogSeed;
import com.shopcentral.monolith.shared.domain.LocalizedString;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Lab 4: the category tree on a TreeMap, and subtree queries as ranges of a NavigableMap. */
@Disabled("enable in Lab 4")
class CategoryTreeTest {

    private static final CategoryTree TREE = CategoryTree.of(CatalogSeed.categories());

    @Test
    void holdsThirtyCategoriesUnderEightRootsInOrderHintOrder() {
        assertThat(TREE.size()).isEqualTo(30);
        assertThat(TREE.roots()).extracting(Category::key).containsExactly("fashion", "electronics",
                "home-kitchen", "beauty", "grocery", "books", "sports-fitness", "bundles");
    }

    @Test
    void listsDirectChildrenInOrder() {
        assertThat(TREE.children("fashion")).extracting(Category::key).containsExactly("men", "women", "footwear");
        assertThat(TREE.children("men-ethnic-wear")).isEmpty();
    }

    @Test
    void aSubtreeIsTheNodeAndEverythingBelowItParentsFirst() {
        assertThat(TREE.subtree("fashion")).extracting(Category::key)
                .containsExactly("fashion", "men", "men-ethnic-wear", "women", "footwear");
        assertThat(TREE.subtreeKeys("men")).containsExactly("men", "men-ethnic-wear");
        assertThat(TREE.subtree("bundles")).extracting(Category::key).containsExactly("bundles");
    }

    @Test
    void collectsAncestorsForCategoryTargetedDiscounts() {
        assertThat(TREE.withAncestors(List.of("men-ethnic-wear"))).containsExactly("men-ethnic-wear", "men",
                "fashion");
        assertThat(TREE.withAncestors(List.of("home-decor", "bedding"))).containsExactly("home-decor",
                "home-kitchen", "bedding");
    }

    @Test
    void siblingsWithSimilarHintsDoNotLeakIntoEachOthersSubtrees() {
        CategoryTree tree = CategoryTree.of(List.of(category("a", null, "0.1"), category("b", null, "0.10"),
                category("a-child", "a", "0.1"), category("b-child", "b", "0.1")));

        assertThat(tree.subtreeKeys("a")).containsExactly("a", "a-child");
        assertThat(tree.subtreeKeys("b")).containsExactly("b", "b-child");
    }

    @Test
    void refusesAnUnknownParentAndACycle() {
        assertThatIllegalArgumentException().isThrownBy(() -> CategoryTree.of(List.of(category("men", "fashion",
                "0.11")))).withMessage("Category men has unknown parent fashion");
        assertThatIllegalArgumentException().isThrownBy(() -> CategoryTree.of(List.of(category("a", "b", "0.1"),
                category("b", "a", "0.2")))).withMessageContaining("is its own ancestor");
    }

    private static Category category(String key, String parent, String orderHint) {
        return new Category(key, LocalizedString.of("en", key), LocalizedString.of("en", key), parent, orderHint);
    }
}
