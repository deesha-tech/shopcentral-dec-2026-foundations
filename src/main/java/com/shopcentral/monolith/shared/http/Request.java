package com.shopcentral.monolith.shared.http;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** What a handler can read about the request. Path parameters come from the route template. */
public final class Request {

    private final String method;
    private final String path;
    private final Map<String, String> pathParams;
    private final Map<String, List<String>> query;
    private final Map<String, List<String>> headers;
    private final byte[] body;

    Request(String method, String path, Map<String, String> pathParams, Map<String, List<String>> query,
            Map<String, List<String>> headers, byte[] body) {
        this.method = method;
        this.path = path;
        this.pathParams = Map.copyOf(pathParams);
        this.query = Map.copyOf(query);
        this.headers = headers;
        this.body = body.clone();
    }

    public String method() {
        return method;
    }

    public String path() {
        return path;
    }

    /** The value of {@code {name}} in the route template. */
    public String pathParam(String name) {
        String value = pathParams.get(name);
        if (value == null) {
            throw new IllegalArgumentException("The route has no path parameter {" + name + "}");
        }
        return value;
    }

    /** The first value of a query parameter, if present. */
    public Optional<String> queryParam(String name) {
        List<String> values = query.get(name);
        return values == null || values.isEmpty() ? Optional.empty() : Optional.of(values.get(0));
    }

    public Optional<String> header(String name) {
        return headers.entrySet().stream()
                .filter(e -> e.getKey().equalsIgnoreCase(name))
                .flatMap(e -> e.getValue().stream())
                .findFirst();
    }

    /** The JSON body read into a record or class. */
    public <T> T body(Class<T> type) {
        if (body.length == 0) {
            throw HttpProblem.badRequest("malformed-body", "Malformed request body", "A JSON body is required.");
        }
        try {
            return Json.read(body, type);
        } catch (RuntimeException e) {
            throw HttpProblem.badRequest("malformed-body", "Malformed request body",
                    "The body is not valid JSON for " + type.getSimpleName() + ".");
        }
    }
}
