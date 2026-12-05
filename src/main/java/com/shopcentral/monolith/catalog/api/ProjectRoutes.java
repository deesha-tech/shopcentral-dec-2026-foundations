package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.catalog.application.ProjectService;
import com.shopcentral.monolith.shared.http.HttpApi;
import com.shopcentral.monolith.shared.http.Routes;

/** {@code GET /api/project}: the shop's currencies, languages and countries. */
public final class ProjectRoutes implements Routes {

    private final ProjectService projectService;

    public ProjectRoutes(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void register(HttpApi api) {
        api.get("/api/project", request -> ProjectViewMapper.toView(projectService.current()));
    }
}
