package com.shopcentral.monolith.shared.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.System.Logger.Level;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The pre-built HTTP server: routes with path templates such as {@code /api/stores/{key}}, JSON responses,
 * problem details for errors, a request id on every response, and CORS for the storefront on port 3000.
 *
 * <pre>{@code
 * HttpApi api = HttpApi.create(8080);
 * api.get("/api/project", request -> projectView);
 * api.start();
 * }</pre>
 */
public final class HttpApi implements AutoCloseable {

    private static final System.Logger LOG = System.getLogger(HttpApi.class.getName());
    private static final Set<String> ALLOWED_ORIGINS = Set.of("http://localhost:3000", "http://127.0.0.1:3000");
    private static final String JSON = "application/json";
    private static final String PROBLEM_JSON = "application/problem+json";
    private static final Pattern VALID_REQUEST_ID = Pattern.compile("[A-Za-z0-9._-]{1,128}");

    private final HttpServer server;
    private final ExecutorService executor;
    private final List<Route> routes = new CopyOnWriteArrayList<>();

    private HttpApi(HttpServer server, ExecutorService executor) {
        this.server = server;
        this.executor = executor;
    }

    /** A server bound to {@code port}, not yet started. Port 0 picks a free port, which tests use. */
    public static HttpApi create(int port) throws IOException {
        // Port 0 means "any free port", which only tests ask for. Bind those to the loopback address, so the
        // port is free on the very address the tests call. A configured port listens on every address.
        InetSocketAddress address = port == 0
                ? new InetSocketAddress(InetAddress.getLoopbackAddress(), 0)
                : new InetSocketAddress(port);
        HttpServer server = HttpServer.create(address, 0);
        AtomicInteger threads = new AtomicInteger();
        ExecutorService executor = Executors.newFixedThreadPool(16, runnable -> {
            Thread thread = new Thread(runnable, "http-" + threads.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        });
        HttpApi api = new HttpApi(server, executor);
        server.createContext("/", api::dispatch);
        server.setExecutor(executor);
        return api;
    }

    public HttpApi register(Routes feature) {
        feature.register(this);
        return this;
    }

    public HttpApi get(String template, Handler handler) {
        return route("GET", template, handler);
    }

    public HttpApi post(String template, Handler handler) {
        return route("POST", template, handler);
    }

    public HttpApi put(String template, Handler handler) {
        return route("PUT", template, handler);
    }

    public HttpApi patch(String template, Handler handler) {
        return route("PATCH", template, handler);
    }

    public HttpApi delete(String template, Handler handler) {
        return route("DELETE", template, handler);
    }

    public HttpApi route(String method, String template, Handler handler) {
        routes.add(new Route(method, template, handler));
        return this;
    }

    public void start() {
        server.start();
        LOG.log(Level.INFO, "ShopCentral is listening on http://localhost:{0,number,#}", port());
    }

    /** The bound port, which is the real one when the server was created with port 0. */
    public int port() {
        return server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private void dispatch(HttpExchange exchange) throws IOException {
        String requestId = requestIdOf(exchange.getRequestHeaders().getFirst("X-Request-Id"));
        exchange.getResponseHeaders().set("X-Request-Id", requestId);
        addCorsHeaders(exchange);
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        try {
            byte[] body;
            try (InputStream in = exchange.getRequestBody()) {
                body = in.readAllBytes();
            }
            if ("OPTIONS".equals(method)) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            List<Route> matchingPath = new ArrayList<>();
            for (Route route : routes) {
                Optional<Map<String, String>> params = route.match(path);
                if (params.isEmpty()) {
                    continue;
                }
                matchingPath.add(route);
                if (route.method.equals(method)) {
                    Request request = new Request(method, path, params.get(),
                            parseQuery(exchange.getRequestURI().getRawQuery()), exchange.getRequestHeaders(), body);
                    respond(exchange, route.handler.handle(request));
                    return;
                }
            }
            if (matchingPath.isEmpty()) {
                throw HttpProblem.routeNotFound("No route for " + method + " " + path + ".");
            }
            String allowed = matchingPath.stream().map(r -> r.method).distinct().collect(Collectors.joining(", "));
            exchange.getResponseHeaders().set("Allow", allowed);
            throw HttpProblem.methodNotAllowed(method + " is not supported on " + path + ".");
        } catch (HttpProblem problem) {
            writeProblem(exchange, problem, path, requestId);
        } catch (Exception e) {
            LOG.log(Level.ERROR, "Unhandled error on " + method + " " + path + " [" + requestId + "]", e);
            writeProblem(exchange, HttpProblem.internalError(
                    "Something went wrong. Quote request id " + requestId + " when you report it."), path, requestId);
        } finally {
            exchange.close();
        }
    }

    private static void respond(HttpExchange exchange, Object result) throws IOException {
        int status = 200;
        Object body = result;
        if (result instanceof Response) {
            Response response = (Response) result;
            status = response.status();
            body = response.body();
        }
        if (body == null) {
            exchange.sendResponseHeaders(status == 200 ? 204 : status, -1);
            return;
        }
        write(exchange, status, JSON, Json.write(body));
    }

    private static void writeProblem(HttpExchange exchange, HttpProblem problem, String path, String requestId) {
        try {
            byte[] json = Json.write(new HttpProblem.Body(problem.type(), problem.title(), problem.status(),
                    problem.getMessage(), path, problem.code(), requestId));
            write(exchange, problem.status(), PROBLEM_JSON, json);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Could not write the error response for " + path, e);
        }
    }

    private static void write(HttpExchange exchange, int status, String contentType, byte[] json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, json.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(json);
        }
    }

    private static void addCorsHeaders(HttpExchange exchange) {
        String origin = exchange.getRequestHeaders().getFirst("Origin");
        if (origin != null && ALLOWED_ORIGINS.contains(origin)) {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", origin);
            exchange.getResponseHeaders().set("Access-Control-Allow-Credentials", "true");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers",
                    "Content-Type, X-Request-Id, X-XSRF-TOKEN, Idempotency-Key, If-Match");
            exchange.getResponseHeaders().set("Access-Control-Expose-Headers", "X-Request-Id, ETag, Location");
            exchange.getResponseHeaders().set("Vary", "Origin");
        }
    }

    /** The caller's request id when it is 1 to 128 characters of {@code [A-Za-z0-9._-]}, otherwise a new UUID. */
    private static String requestIdOf(String sent) {
        if (sent != null && VALID_REQUEST_ID.matcher(sent).matches()) {
            return sent;
        }
        return UUID.randomUUID().toString();
    }

    private static Map<String, List<String>> parseQuery(String rawQuery) {
        Map<String, List<String>> query = new LinkedHashMap<>();
        if (rawQuery == null || rawQuery.isEmpty()) {
            return query;
        }
        for (String pair : rawQuery.split("&")) {
            int eq = pair.indexOf('=');
            String name = decode(eq < 0 ? pair : pair.substring(0, eq));
            String value = eq < 0 ? "" : decode(pair.substring(eq + 1));
            query.computeIfAbsent(name, k -> new ArrayList<>()).add(value);
        }
        return query;
    }

    private static String decode(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    /** One registered route. {@code {name}} segments in the template capture path parameters. */
    private static final class Route {

        private final String method;
        private final String[] segments;
        private final Handler handler;

        Route(String method, String template, Handler handler) {
            this.method = method;
            this.segments = template.split("/");
            this.handler = handler;
        }

        Optional<Map<String, String>> match(String path) {
            String[] parts = path.split("/");
            if (parts.length != segments.length) {
                return Optional.empty();
            }
            Map<String, String> params = new LinkedHashMap<>();
            for (int i = 0; i < segments.length; i++) {
                String segment = segments[i];
                if (segment.startsWith("{") && segment.endsWith("}")) {
                    params.put(segment.substring(1, segment.length() - 1), parts[i]);
                } else if (!segment.equals(parts[i])) {
                    return Optional.empty();
                }
            }
            return Optional.of(params);
        }
    }
}
