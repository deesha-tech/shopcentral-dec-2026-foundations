package com.shopcentral.monolith.shared.http;

/**
 * An error the client should see, written as an RFC 9457 problem detail with
 * {@code Content-Type: application/problem+json}. CJ-04 designs the domain exceptions that map to these.
 *
 * <p>Every problem has a stable, kebab-case {@code code}. ShopCentral errors get the type
 * {@code https://shopcentral.test/problems/<code>}; the router's own errors ({@code route-not-found},
 * {@code method-not-allowed}, {@code internal-error}) keep {@code about:blank}.
 */
public class HttpProblem extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private static final String TYPE_BASE = "https://shopcentral.test/problems/";

    private final int status;
    private final String code;
    private final String title;

    public HttpProblem(int status, String code, String title, String detail) {
        super(detail);
        this.status = status;
        this.code = code;
        this.title = title;
    }

    public static HttpProblem notFound(String code, String title, String detail) {
        return new HttpProblem(404, code, title, detail);
    }

    public static HttpProblem badRequest(String code, String title, String detail) {
        return new HttpProblem(400, code, title, detail);
    }

    public static HttpProblem unprocessable(String code, String title, String detail) {
        return new HttpProblem(422, code, title, detail);
    }

    static HttpProblem routeNotFound(String detail) {
        return new HttpProblem(404, "route-not-found", "Not Found", detail);
    }

    static HttpProblem methodNotAllowed(String detail) {
        return new HttpProblem(405, "method-not-allowed", "Method Not Allowed", detail);
    }

    static HttpProblem internalError(String detail) {
        return new HttpProblem(500, "internal-error", "Internal Server Error", detail);
    }

    public int status() {
        return status;
    }

    public String code() {
        return code;
    }

    public String title() {
        return title;
    }

    /** {@code about:blank} for the router's generic errors, otherwise the ShopCentral problem type. */
    public String type() {
        switch (code) {
            case "route-not-found":
            case "method-not-allowed":
            case "internal-error":
                return "about:blank";
            default:
                return TYPE_BASE + code;
        }
    }

    /** The JSON body: the RFC 9457 members plus the {@code code} and {@code requestId} extensions. */
    record Body(String type, String title, int status, String detail, String instance, String code,
                String requestId) {
    }
}
