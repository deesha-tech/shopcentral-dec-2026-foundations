package com.shopcentral.monolith;

import com.shopcentral.monolith.catalog.api.ProjectRoutes;
import com.shopcentral.monolith.catalog.api.StoreRoutes;
import com.shopcentral.monolith.catalog.application.ProjectService;
import com.shopcentral.monolith.catalog.application.StoreService;
import com.shopcentral.monolith.catalog.infrastructure.HardCodedProjectSettings;
import com.shopcentral.monolith.catalog.infrastructure.SeedStores;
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
        // TODO(lab-1.6): create a ChannelService from SeedChannels.all(), and a StoreContextService from the
        //  store service and the channel service.
        // TODO(lab-2.6): create a PriceContextParameters from the store, channel and project services.

        HttpApi api = HttpApi.create(port);
        api.register(new ProjectRoutes(projectService));
        api.register(new StoreRoutes(storeService));
        // TODO(lab-1.6): register new StoreContextRoutes(storeContextService).
        // TODO(lab-2.6): register new PriceContextRoutes(priceContextParameters).
        api.start();
        return api;
    }
}
