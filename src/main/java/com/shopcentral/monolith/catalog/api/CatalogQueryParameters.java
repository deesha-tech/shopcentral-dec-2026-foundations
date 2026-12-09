package com.shopcentral.monolith.catalog.api;

import com.shopcentral.monolith.catalog.application.ProductQuery;
import com.shopcentral.monolith.catalog.application.ProductSort;
import com.shopcentral.monolith.pricing.domain.PriceContext;
import com.shopcentral.monolith.shared.http.HttpProblem;
import com.shopcentral.monolith.shared.http.Request;

import java.util.Set;

/**
 * Reads {@code page}, {@code size} and {@code sort} (contract §1.7) into a {@link ProductQuery}. Pre-built. Text
 * that is not a number cannot be parsed: {@code 400}. A number out of range, or a sort nobody offers, parses but
 * is invalid: {@code 422}.
 */
final class CatalogQueryParameters {

    private CatalogQueryParameters() {
    }

    static ProductQuery query(Request request, PriceContext context, String locale, Set<String> categoryKeys) {
        int page = intParam(request, "page", 0);
        int size = intParam(request, "size", ProductQuery.DEFAULT_SIZE);
        if (page < 0) {
            throw invalid("Invalid paging", "page is 0 or more, not " + page + ".");
        }
        if (size < 1 || size > ProductQuery.MAX_SIZE) {
            throw invalid("Invalid paging", "size is 1 to " + ProductQuery.MAX_SIZE + ", not " + size + ".");
        }
        return new ProductQuery(context.storeKey(), categoryKeys, sort(request), page, size, context, locale);
    }

    private static ProductSort sort(Request request) {
        try {
            return ProductSort.parse(request.queryParam("sort").orElse(null));
        } catch (IllegalArgumentException e) {
            throw invalid("Invalid sort", e.getMessage());
        }
    }

    private static int intParam(Request request, String name, int defaultValue) {
        String value = request.queryParam(name).orElse(null);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.strip());
        } catch (NumberFormatException e) {
            throw HttpProblem.badRequest("Query parameter '" + name + "' must be a whole number, not '" + value
                    + "'.");
        }
    }

    private static HttpProblem invalid(String title, String detail) {
        return new HttpProblem(422, title, detail);
    }
}
