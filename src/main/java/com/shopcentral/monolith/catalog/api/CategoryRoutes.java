package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.catalog.application.CategoryService;
import com.shopcentral.monolith.catalog.application.StoreService;
import com.shopcentral.monolith.catalog.domain.Category;
import com.shopcentral.monolith.catalog.domain.CategoryTree;
import com.shopcentral.monolith.pricing.api.PriceContextParameters;
import com.shopcentral.monolith.pricing.domain.PriceContext;
import com.shopcentral.monolith.shared.http.HttpApi;
import com.shopcentral.monolith.shared.http.HttpProblem;
import com.shopcentral.monolith.shared.http.Request;
import com.shopcentral.monolith.shared.http.Routes;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** {@code GET /api/categories} and {@code GET /api/categories/{key}/products} (contract §3.6, §3.7). Pre-built. */
public final class CategoryRoutes implements Routes {

    private final CategoryService categoryService;
    private final PriceContextParameters priceContext;
    private final CatalogLocale catalogLocale;
    private final ProductRoutes productRoutes;

    public CategoryRoutes(CategoryService categoryService, PriceContextParameters priceContext,
                          StoreService storeService,
                          ProductRoutes productRoutes) {
        this.categoryService = categoryService;
        this.priceContext = priceContext;
        this.catalogLocale = new CatalogLocale(storeService);
        this.productRoutes = productRoutes;
    }

    @Override
    public void register(HttpApi api) {
        api.get("/api/categories", this::tree);
        api.get("/api/categories/{key}/products", this::products);
    }

    private List<CategoryView> tree(Request request) {
        PriceContext context = priceContext.forCatalogRead(request);
        String locale = catalogLocale.of(request, context);
        CategoryTree tree = categoryService.tree();
        List<CategoryView> roots = new ArrayList<>();
        for (Category root : tree.roots()) {
            roots.add(toView(tree, root, locale));
        }
        return roots;
    }

    private ProductPageView products(Request request) {
        PriceContext context = priceContext.forCatalogRead(request);
        String key = request.pathParam("key");
        Set<String> subtree = categoryService.subtreeOf(key).orElseThrow(() ->
                HttpProblem.notFound("No category with key '" + key + "'."));
        return productRoutes.page(request, context, subtree);
    }

    private static CategoryView toView(CategoryTree tree, Category category, String locale) {
        List<CategoryView> children = new ArrayList<>();
        for (Category child : tree.children(category.key())) {
            children.add(toView(tree, child, locale));
        }
        return new CategoryView(category.key(), category.name().resolve(locale), category.slug().resolve(locale),
                children);
    }
}
