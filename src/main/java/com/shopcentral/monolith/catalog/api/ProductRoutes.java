package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.catalog.application.CategoryService;
import com.shopcentral.monolith.catalog.application.ListedProduct;
import com.shopcentral.monolith.catalog.application.ListingPage;
import com.shopcentral.monolith.catalog.application.ProductListingService;
import com.shopcentral.monolith.catalog.application.ProductService;
import com.shopcentral.monolith.catalog.application.StoreService;
import com.shopcentral.monolith.catalog.application.VariantMatrix;
import com.shopcentral.monolith.catalog.application.VariantMatrixService;
import com.shopcentral.monolith.catalog.domain.Product;
import com.shopcentral.monolith.catalog.domain.Variant;
import com.shopcentral.monolith.pricing.api.PriceContextParameters;
import com.shopcentral.monolith.pricing.application.BundlePrice;
import com.shopcentral.monolith.pricing.application.ProductPrice;
import com.shopcentral.monolith.pricing.application.ProductPriceService;
import com.shopcentral.monolith.pricing.domain.PriceContext;
import com.shopcentral.monolith.shared.api.MoneyView;
import com.shopcentral.monolith.shared.http.HttpApi;
import com.shopcentral.monolith.shared.http.HttpProblem;
import com.shopcentral.monolith.shared.http.Request;
import com.shopcentral.monolith.shared.http.Routes;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The product routes (contract §3.8 to §3.12): the paged and sorted catalogue, one product by key (optionally in
 * a store), by slug, its variant matrix and a bundle's contents. Pre-built.
 */
public final class ProductRoutes implements Routes {

    private final ProductService productService;
    private final ProductListingService listingService;
    private final CategoryService categoryService;
    private final VariantMatrixService variantMatrixService;
    private final ProductPriceService priceService;
    private final PriceContextParameters priceContext;
    private final CatalogLocale catalogLocale;
    private final ProductViewAssembler assembler;

    public ProductRoutes(ProductService productService, ProductListingService listingService,
                         CategoryService categoryService, VariantMatrixService variantMatrixService,
                         StoreService storeService, PriceContextParameters priceContext,
                         ProductPriceService priceService) {
        this.productService = productService;
        this.listingService = listingService;
        this.categoryService = categoryService;
        this.variantMatrixService = variantMatrixService;
        this.priceService = priceService;
        this.priceContext = priceContext;
        this.catalogLocale = new CatalogLocale(storeService);
        this.assembler = new ProductViewAssembler(priceService);
    }

    @Override
    public void register(HttpApi api) {
        api.get("/api/products", this::list);
        api.get("/api/products/by-slug/{slug}", this::bySlug);
        api.get("/api/products/{key}", this::one);
        api.get("/api/products/{key}/variants", this::variants);
        api.get("/api/products/{key}/bundle", this::bundle);
    }

    private ProductPageView list(Request request) {
        PriceContext context = priceContext.forCatalogRead(request);
        String category = request.queryParam("category").orElse(null);
        Set<String> subtree = null;
        if (category != null && !category.isBlank()) {
            subtree = categoryService.subtreeOf(category).orElseThrow(() ->
                    new HttpProblem(422, "Unknown category", "No category with key '" + category + "'."));
        }
        return page(request, context, subtree);
    }

    /** One page of a listing in the contract's envelope; shared with the category listing. */
    ProductPageView page(Request request, PriceContext context, Set<String> categoryKeys) {
        String locale = catalogLocale.of(request, context);
        ListingPage page = listingService.list(CatalogQueryParameters.query(request, context, locale, categoryKeys));
        List<ProductView> views = new ArrayList<>();
        for (ListedProduct listed : page.products()) {
            views.add(assembler.toView(listed.product(), listed.price(), context, locale));
        }
        return new ProductPageView(views, page.total(), page.offset(), page.limit());
    }

    private ProductView one(Request request) {
        PriceContext context = priceContext.forCatalogRead(request);
        Product product = published(request.pathParam("key"), context);
        return assembler.toView(product, context, catalogLocale.of(request, context));
    }

    private ProductView bySlug(Request request) {
        PriceContext context = priceContext.forCatalogRead(request);
        String locale = catalogLocale.of(request, context);
        String slug = request.pathParam("slug");
        Product product = productService.findPublishedBySlug(slug, locale).orElseThrow(() ->
                HttpProblem.notFound("No product found for slug '" + slug + "'."));
        return assembler.toView(product, context, locale);
    }

    private VariantsView variants(Request request) {
        PriceContext context = priceContext.forCatalogRead(request);
        Product product = published(request.pathParam("key"), context);
        VariantMatrix matrix = variantMatrixService.matrixOf(product, catalogLocale.of(request, context));
        List<VariantsView.Axis> axes = new ArrayList<>();
        for (VariantMatrix.Axis axis : matrix.axes()) {
            axes.add(new VariantsView.Axis(axis.name(), axis.options()));
        }
        List<VariantsView.Variant> variants = new ArrayList<>();
        for (VariantMatrix.Row row : matrix.rows()) {
            Variant variant = row.variant();
            ProductPrice price = product.isBundle() ? priceService.cardPrice(product, context)
                    : priceService.priceOf(product, variant.sku(), context, null);
            variants.add(new VariantsView.Variant(variant.sku().value(), row.selections(),
                    MoneyView.of(price.price()), variant.firstImage(), null));
        }
        return new VariantsView(product.key(), matrix.defaultSku(), axes, variants);
    }

    private BundleView bundle(Request request) {
        PriceContext context = priceContext.forCatalogRead(request);
        Product product = published(request.pathParam("key"), context);
        String locale = catalogLocale.of(request, context);
        BundlePrice rollUp = priceService.bundlePrice(product, context);
        List<BundleView.Component> components = new ArrayList<>();
        for (BundlePrice.ComponentPrice component : rollUp.components()) {
            ProductView view = assembler.toView(component.product(), component.price(), context, locale);
            components.add(new BundleView.Component(view.key(), view.name(), view.slug(),
                    component.component().sku().value(), component.component().quantity(), view.price(),
                    view.originalPrice(), view.recurringPrice(), view.recurringOriginalPrice(), view.imageUrl(),
                    view.description(), view.masterSku(), view.isBundle(), view.subscribable()));
        }
        return new BundleView(product.key(), product.name().resolve(locale), product.isBundle(),
                MoneyView.of(rollUp.totalPrice()), MoneyView.of(rollUp.componentsTotal()),
                MoneyView.of(rollUp.savings()), components);
    }

    /**
     * The published product with this key; with a {@code store}, one that store sells (an in-store read,
     * contract §3.9). Anything else is {@code 404}.
     */
    private Product published(String key, PriceContext context) {
        Product product = productService.findPublished(key).orElseThrow(() ->
                HttpProblem.notFound("No published product with key '" + key + "'."));
        if (context.storeKey() != null && !product.isSoldIn(context.storeKey())) {
            throw HttpProblem.notFound("Product '" + key + "' is not sold in store '" + context.storeKey() + "'.");
        }
        return product;
    }
}
