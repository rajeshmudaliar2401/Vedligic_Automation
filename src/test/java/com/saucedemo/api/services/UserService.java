package com.saucedemo.api.services;

import com.saucedemo.api.client.ApiClient;
import com.saucedemo.api.models.request.CreateUserRequest;
import com.saucedemo.api.models.request.UpdateUserRequest;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * UserService — owns every interaction with the {@code /api/users} resource.
 *
 * This is the only class that knows endpoint strings for the user resource.
 * No test class, no assertion helper, no util ever references a raw path string.
 *
 * Design:
 *  - Each method is named after the business operation, not the HTTP verb.
 *  - Methods return raw RestAssured {@link Response} — callers decide what
 *    to assert or deserialise. This keeps UserService as a pure transport layer.
 *  - Adding a new user endpoint = adding one method here. Zero other changes.
 *
 * Anti-patterns avoided:
 *  - No hardcoded base URI (delegated to ApiClient → ConfigReader).
 *  - No assertion logic inside this class.
 *  - No duplicated request setup code.
 */
public class UserService {

    private static final Logger log = LogManager.getLogger(UserService.class);

    // -------------------------------------------------------------------------
    // Endpoint constants — single source of truth for this resource
    // -------------------------------------------------------------------------

    private static final String USERS_BASE    = "/api/users";
    private static final String USER_BY_ID    = "/api/users/{id}";

    // -------------------------------------------------------------------------
    // GET
    // -------------------------------------------------------------------------

    /**
     * Returns a paginated list of users.
     *
     * @param page  1-based page number (ReqRes supports pages 1 and 2)
     */
    public Response getUsers(int page) {
        log.info("GET users — page {}", page);
        return ApiClient.get(USERS_BASE, Map.of("page", page));
    }

    /** Returns the default (first) page of users. */
    public Response getUsers() {
        log.info("GET users — default page");
        return ApiClient.get(USERS_BASE);
    }

    /**
     * Returns a single user by their numeric ID.
     * Returns a 404 response (not an exception) when the user does not exist.
     */
    public Response getUserById(int userId) {
        log.info("GET user by id={}", userId);
        return ApiClient.specWithPathParam("id", userId).get(USER_BY_ID);
    }

    // -------------------------------------------------------------------------
    // POST
    // -------------------------------------------------------------------------

    /**
     * Creates a new user resource.
     *
     * @param request  strongly-typed body — built with CreateUserRequest.builder()
     */
    public Response createUser(CreateUserRequest request) {
        log.info("POST create user: {}", request);
        return ApiClient.post(USERS_BASE, request);
    }

    // -------------------------------------------------------------------------
    // PUT (full replacement)
    // -------------------------------------------------------------------------

    /**
     * Fully replaces a user resource.
     *
     * @param userId   target user ID
     * @param request  replacement payload with both name and job set
     */
    public Response updateUser(int userId, UpdateUserRequest request) {
        log.info("PUT update user id={}: {}", userId, request);
        return ApiClient.specWithPathParam("id", userId)
                        .body(request)
                        .put(USER_BY_ID);
    }

    // -------------------------------------------------------------------------
    // PATCH (partial update)
    // -------------------------------------------------------------------------

    /**
     * Partially updates a user resource.
     * Only the fields set on the request object will be serialised into JSON.
     *
     * @param userId   target user ID
     * @param request  partial update payload
     */
    public Response patchUser(int userId, UpdateUserRequest request) {
        log.info("PATCH user id={}: {}", userId, request);
        return ApiClient.specWithPathParam("id", userId)
                        .body(request)
                        .patch(USER_BY_ID);
    }

    // -------------------------------------------------------------------------
    // DELETE
    // -------------------------------------------------------------------------

    /**
     * Deletes a user by ID.
     * ReqRes always returns 204 No Content for this operation.
     *
     * @param userId  numeric user ID
     */
    public Response deleteUser(int userId) {
        log.info("DELETE user id={}", userId);
        return ApiClient.specWithPathParam("id", userId).delete(USER_BY_ID);
    }
}
