package com.saucedemo.api.utils;

/**
 * ApiConstants — central registry of HTTP status codes and ReqRes test data.
 *
 * Keeps "magic numbers" and "magic strings" out of service and test classes.
 * Adding a new API resource means adding its constants here; nothing else changes.
 */
public final class ApiConstants {

    private ApiConstants() {}

    // -------------------------------------------------------------------------
    // HTTP Status Codes
    // -------------------------------------------------------------------------

    public static final int HTTP_OK            = 200;
    public static final int HTTP_CREATED       = 201;
    public static final int HTTP_NO_CONTENT    = 204;
    public static final int HTTP_BAD_REQUEST   = 400;
    public static final int HTTP_UNAUTHORIZED  = 401;
    public static final int HTTP_NOT_FOUND     = 404;
    public static final int HTTP_SERVER_ERROR  = 500;

    // -------------------------------------------------------------------------
    // ReqRes resource — /api/users
    // -------------------------------------------------------------------------

    /** A user ID known to exist on ReqRes (IDs 1–12 across pages 1 and 2). */
    public static final int EXISTING_USER_ID      = 2;

    /** A user ID guaranteed not to exist on ReqRes. */
    public static final int NON_EXISTENT_USER_ID  = 9999;

    /** Supported page numbers for GET /api/users?page=N */
    public static final int PAGE_ONE              = 1;
    public static final int PAGE_TWO              = 2;

    /** Users returned per page by ReqRes. */
    public static final int USERS_PER_PAGE        = 6;

    // -------------------------------------------------------------------------
    // Performance thresholds (milliseconds)
    // -------------------------------------------------------------------------

    /** Maximum acceptable response time for any ReqRes endpoint. */
    public static final long MAX_RESPONSE_TIME_MS = 3000L;
}
