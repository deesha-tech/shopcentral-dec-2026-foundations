package com.shopcentral.monolith.shared.http;

/**
 * An error the client should see, written as an RFC 9457 problem detail with
 * {@code Content-Type: application/problem+json}. CJ-05 designs the domain exceptions that map to these.
 */
public class HttpProblem extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int status;
    private final String title;

    public HttpProblem(int status, String title, String detail) {
        super(detail);
        this.status = status;
        this.title = title;
    }

    public static HttpProblem notFound(String detail) {
        return new HttpProblem(404, "Not Found", detail);
    }

    public static HttpProblem badRequest(String detail) {
        return new HttpProblem(400, "Bad Request", detail);
    }

    public int status() {
        return status;
    }

    public String title() {
        return title;
    }

    /** The JSON body: the RFC 9457 members ShopCentral uses everywhere. */
    record Body(String type, String title, int status, String detail, String instance) {
    }
}
