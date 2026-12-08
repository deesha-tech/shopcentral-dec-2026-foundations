package com.shopcentral.monolith.catalog.api;

import java.util.List;

/** A node of {@code GET /api/categories} (contract §3.1): localised name and slug, and its direct children. */
public record CategoryView(String key, String name, String slug, List<CategoryView> children) {
}
