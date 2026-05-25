package com.saucedemo.api.client;

import com.saucedemo.config.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * ApiClient — the single HTTP gateway for the entire API layer.
 *
 * All outbound HTTP traffic flows through this class. No service or test
 * class ever touches RestAssured's static API directly.
 *
 * Design decisions:
 *  - Base URI is read once from ConfigReader (system-property-overridable for CI).
 *  - A shared RequestSpecification is built lazily and cloned per request, making
 *    this safe for parallel TestNG execution.
 *  - Returns raw RestAssured Response so callers retain full flexibility.
 *  - Logging is toggled via config so CI pipelines can suppress noise.
 */
public final class ApiClient {

    private static final Logger log = LogManager.getLogger(ApiClient.class);

    private static volatile RequestSpecification sharedSpec;
    private static final Object LOCK = new Object();

    // ReqRes API Key
    private static final String API_KEY = "free_user_3E7Xm8JPNSK6nLAuyo4fiMIkph8";

    // Utility — no instantiation
    private ApiClient() {}

    // -------------------------------------------------------------------------
    // Specification bootstrap (thread-safe lazy init)
    // -------------------------------------------------------------------------

    /**
     * Builds (or returns the cached) base spec.
     * Uses double-checked locking; safe for concurrent test threads.
     */
    private static RequestSpecification baseSpec() {
        if (sharedSpec == null) {
            synchronized (LOCK) {
                if (sharedSpec == null) {

                    ConfigReader cfg = ConfigReader.getInstance();
                    String baseUri = cfg.getApiBaseUri();
                    boolean logging = cfg.isApiLoggingEnabled();

                    RequestSpecBuilder builder = new RequestSpecBuilder()
                            .setBaseUri(baseUri)
                            .setContentType(ContentType.JSON)
                            .setAccept(ContentType.JSON)
                            .addHeader("x-api-key", API_KEY);

                    if (logging) {
                        builder.addFilter(new RequestLoggingFilter())
                                .addFilter(new ResponseLoggingFilter());
                    }

                    sharedSpec = builder.build();

                    log.info("ApiClient initialised — base URI: {}", baseUri);
                    log.info("ReqRes API key configured successfully");
                }
            }
        }
        return sharedSpec;
    }

    // -------------------------------------------------------------------------
    // RequestSpecification factory (cloned per request)
    // -------------------------------------------------------------------------

    /** Returns a fresh spec inheriting the shared base config. */
    public static RequestSpecification given() {
        return RestAssured.given().spec(baseSpec());
    }

    /** Returns a fresh spec with extra headers merged in (e.g. auth tokens). */
    public static RequestSpecification given(Map<String, String> headers) {
        return RestAssured.given().spec(baseSpec()).headers(headers);
    }

    // -------------------------------------------------------------------------
    // GET
    // -------------------------------------------------------------------------

    public static Response get(String path) {
        log.debug("GET {}", path);
        return given().get(path);
    }

    public static Response get(String path, Map<String, ?> queryParams) {
        log.debug("GET {} params={}", path, queryParams);
        return given().queryParams(queryParams).get(path);
    }

    // -------------------------------------------------------------------------
    // POST
    // -------------------------------------------------------------------------

    public static Response post(String path, Object body) {
        log.debug("POST {} body={}", body);
        return given().body(body).post(path);
    }

    // -------------------------------------------------------------------------
    // PUT
    // -------------------------------------------------------------------------

    public static Response put(String path, Object body) {
        log.debug("PUT {} body={}", body);
        return given().body(body).put(path);
    }

    // -------------------------------------------------------------------------
    // PATCH
    // -------------------------------------------------------------------------

    public static Response patch(String path, Object body) {
        log.debug("PATCH {} body={}", body);
        return given().body(body).patch(path);
    }

    // -------------------------------------------------------------------------
    // DELETE
    // -------------------------------------------------------------------------

    public static Response delete(String path) {
        log.debug("DELETE {}", path);
        return given().delete(path);
    }

    // -------------------------------------------------------------------------
    // Internal — used by service classes for path-param requests
    // -------------------------------------------------------------------------

    public static RequestSpecification specWithPathParam(String name, Object value) {
        return given().pathParam(name, value);
    }
}