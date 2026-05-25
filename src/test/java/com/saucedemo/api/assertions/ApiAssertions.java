package com.saucedemo.api.assertions;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.assertj.core.api.Assertions;

/**
 * ApiAssertions — centralised, reusable assertion helpers for API responses.
 *
 * Design goals:
 *  1. ALL assertion logic lives here. Test classes and service classes never
 *     call assertThat() on response fields directly.
 *  2. Every method produces a meaningful failure message that includes the raw
 *     response body, so failures are self-diagnosing.
 *  3. Method names read as English sentences to keep test code readable.
 *  4. Based on AssertJ for fluent, descriptive failures (matches existing
 *     framework dependency — no new test library required).
 *
 * Usage in tests:
 * <pre>
 *     ApiAssertions.assertStatusCode(response, HTTP_OK);
 *     ApiAssertions.assertFieldEquals(response, "data.first_name", "Janet");
 *     ApiAssertions.assertResponseTimeWithin(response, MAX_RESPONSE_TIME_MS);
 * </pre>
 */
public final class ApiAssertions {

    private static final Logger log = LogManager.getLogger(ApiAssertions.class);

    private ApiAssertions() {}

    // -------------------------------------------------------------------------
    // Status code
    // -------------------------------------------------------------------------

    /**
     * Asserts the HTTP response status code matches the expected value.
     */
    public static void assertStatusCode(Response response, int expected) {
        int actual = response.getStatusCode();
        log.debug("Status assertion — expected: {} actual: {}", expected, actual);
        Assertions.assertThat(actual)
                .as("HTTP status mismatch. Body: %s", response.getBody().asString())
                .isEqualTo(expected);
    }

    /**
     * Asserts the response carries a 2xx success status code.
     */
    public static void assertSuccessStatus(Response response) {
        int actual = response.getStatusCode();
        log.debug("2xx assertion — actual: {}", actual);
        Assertions.assertThat(actual)
                .as("Expected 2xx but got %d. Body: %s", actual, response.getBody().asString())
                .isBetween(200, 299);
    }

    // -------------------------------------------------------------------------
    // Content-Type
    // -------------------------------------------------------------------------

    /**
     * Asserts the Content-Type header indicates JSON.
     */
    public static void assertJsonContentType(Response response) {
        String ct = response.getContentType();
        log.debug("Content-Type assertion — actual: {}", ct);
        Assertions.assertThat(ct)
                .as("Expected JSON Content-Type but got: %s", ct)
                .contains("application/json");
    }

    // -------------------------------------------------------------------------
    // Body field assertions (JSON path based)
    // -------------------------------------------------------------------------

    /**
     * Asserts a JSON path field equals the expected value.
     *
     * @param jsonPath  dot-notation path, e.g. {@code "data.email"}
     * @param expected  value to compare against (type must match JSON field)
     */
    public static void assertFieldEquals(Response response, String jsonPath, Object expected) {
        Object actual = response.jsonPath().get(jsonPath);
        log.debug("Field '{}' assertion — expected: '{}' actual: '{}'", jsonPath, expected, actual);
        Assertions.assertThat(actual)
                .as("JSON field '%s' mismatch. Body: %s", jsonPath, response.getBody().asString())
                .isEqualTo(expected);
    }

    /**
     * Asserts a JSON path field is neither null nor blank.
     */
    public static void assertFieldNotEmpty(Response response, String jsonPath) {
        Object actual = response.jsonPath().get(jsonPath);
        log.debug("Non-empty assertion for field '{}': actual='{}'", jsonPath, actual);
        Assertions.assertThat(actual)
                .as("Field '%s' should not be null. Body: %s", jsonPath, response.getBody().asString())
                .isNotNull();
        if (actual instanceof String) {
            Assertions.assertThat((String) actual)
                    .as("String field '%s' should not be blank.", jsonPath)
                    .isNotBlank();
        }
    }

    /**
     * Asserts a JSON array field has exactly {@code expectedSize} elements.
     */
    public static void assertArraySize(Response response, String jsonPath, int expectedSize) {
        int actual = response.jsonPath().getList(jsonPath).size();
        log.debug("Array '{}' size — expected: {} actual: {}", jsonPath, expectedSize, actual);
        Assertions.assertThat(actual)
                .as("Array '%s': expected %d elements but got %d. Body: %s",
                    jsonPath, expectedSize, actual, response.getBody().asString())
                .isEqualTo(expectedSize);
    }

    /**
     * Asserts a JSON array field has at least one element.
     */
    public static void assertArrayNotEmpty(Response response, String jsonPath) {
        int actual = response.jsonPath().getList(jsonPath).size();
        log.debug("Array '{}' not-empty check — size: {}", jsonPath, actual);
        Assertions.assertThat(actual)
                .as("Array '%s' should not be empty. Body: %s", jsonPath, response.getBody().asString())
                .isGreaterThan(0);
    }

    /**
     * Asserts the raw response body string contains the given substring.
     */
    public static void assertBodyContains(Response response, String substring) {
        String body = response.getBody().asString();
        log.debug("Body contains assertion for: '{}'", substring);
        Assertions.assertThat(body)
                .as("Response body should contain '%s'", substring)
                .contains(substring);
    }

    // -------------------------------------------------------------------------
    // Performance
    // -------------------------------------------------------------------------

    /**
     * Asserts the total response time is within {@code maxMs} milliseconds.
     */
    public static void assertResponseTimeWithin(Response response, long maxMs) {
        long actual = response.getTime();
        log.debug("Response time — actual: {}ms max: {}ms", actual, maxMs);
        Assertions.assertThat(actual)
                .as("Response time %dms exceeded threshold of %dms", actual, maxMs)
                .isLessThanOrEqualTo(maxMs);
    }
}
