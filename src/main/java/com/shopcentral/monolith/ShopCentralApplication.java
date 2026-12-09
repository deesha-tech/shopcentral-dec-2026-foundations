package com.shopcentral.monolith;

import com.shopcentral.monolith.catalog.api.CategoryRoutes;
import com.shopcentral.monolith.catalog.api.ProductRoutes;
import com.shopcentral.monolith.catalog.api.ProjectRoutes;
import com.shopcentral.monolith.catalog.api.StoreContextRoutes;
import com.shopcentral.monolith.catalog.api.StoreRoutes;
import com.shopcentral.monolith.catalog.application.CategoryService;
import com.shopcentral.monolith.catalog.application.ChannelService;
import com.shopcentral.monolith.catalog.application.ProductListingService;
import com.shopcentral.monolith.catalog.application.ProductService;
import com.shopcentral.monolith.catalog.application.ProjectService;
import com.shopcentral.monolith.catalog.application.StoreContextService;
import com.shopcentral.monolith.catalog.application.StoreService;
import com.shopcentral.monolith.catalog.application.VariantMatrixService;
import com.shopcentral.monolith.catalog.domain.ProductIndex;
import com.shopcentral.monolith.catalog.infrastructure.CatalogSeed;
import com.shopcentral.monolith.catalog.infrastructure.HardCodedProjectSettings;
import com.shopcentral.monolith.catalog.infrastructure.SeedChannels;
import com.shopcentral.monolith.catalog.infrastructure.SeedStores;
import com.shopcentral.monolith.pricing.api.PriceContextParameters;
import com.shopcentral.monolith.pricing.api.PriceContextRoutes;
import com.shopcentral.monolith.pricing.application.ProductPriceService;
import com.shopcentral.monolith.pricing.infrastructure.PricingSeed;
import com.shopcentral.monolith.shared.http.HttpApi;

import java.io.IOException;

/**
 * Starts ShopCentral. This class is the composition root: the one place where objects are created and
 * wired together. Every other class receives what it needs through its constructor.
 */
public final class ShopCentralApplication {

    public static final int DEFAULT_PORT = 8080;

    private ShopCentralApplication() {
    }

    public static void main(String[] args) throws IOException {
        HttpApi api = start(DEFAULT_PORT);
        Runtime.getRuntime().addShutdownHook(new Thread(api::close, "shutdown"));
    }

    /** Wires the application and starts the server. Tests call this with port 0. */
    public static HttpApi start(int port) throws IOException {
        ProjectService projectService = new ProjectService(HardCodedProjectSettings.shopCentral());
        StoreService storeService = new StoreService(SeedStores.all());
        ChannelService channelService = new ChannelService(SeedChannels.all());
        StoreContextService storeContextService = new StoreContextService(storeService, channelService);
        PriceContextParameters priceContextParameters =
                new PriceContextParameters(storeService, channelService, projectService);

        // The catalogue in memory, built once from the seed: every lookup a route makes is answered from it.
        ProductIndex products = new ProductIndex(CatalogSeed.products(), projectService.current().languages());
        CategoryService categoryService = new CategoryService(CatalogSeed.categories());
        ProductPriceService priceService = new ProductPriceService(PricingSeed.prices(),
                PricingSeed.productDiscounts(), products, categoryService.tree());
        ProductService productService = new ProductService(products);
        ProductListingService listingService = new ProductListingService(products, priceService);
        VariantMatrixService variantMatrixService = new VariantMatrixService(CatalogSeed.attributeDefinitions());

        HttpApi api = HttpApi.create(port);
        api.register(new ProjectRoutes(projectService));
        api.register(new StoreRoutes(storeService));
        api.register(new StoreContextRoutes(storeContextService));
        api.register(new PriceContextRoutes(priceContextParameters));
        ProductRoutes productRoutes = new ProductRoutes(productService, listingService, categoryService,
                variantMatrixService, storeService, priceContextParameters, priceService);
        api.register(productRoutes);
        api.register(new CategoryRoutes(categoryService, priceContextParameters, storeService, productRoutes));
        api.start();
        return api;
    }
}
