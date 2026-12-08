package com.shopcentral.monolith.catalog.api;

import java.util.List;

/** One page of the catalogue (contract §3.1): the products, the total across pages, the offset and the limit. */
public record ProductPageView(List<ProductView> products, long total, int offset, int limit) {
}
