package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.catalog.domain.ProjectSettings;

/** Domain to view. It lives in {@code api} because only {@code api} knows the view exists. */
final class ProjectViewMapper {

    private ProjectViewMapper() {
    }

    static ProjectView toView(ProjectSettings settings) {
        return new ProjectView(settings.key(), settings.name(), settings.currencies(), settings.languages(),
                settings.countries());
    }
}
