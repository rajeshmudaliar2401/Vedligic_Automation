package com.saucedemo.api.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * ResponseDeserializer — converts RestAssured {@link Response} bodies into
 * strongly-typed Java objects.
 *
 * Design:
 *  - Wraps a single, shared (thread-safe) Jackson ObjectMapper.
 *  - All parsing failures surface as RuntimeException with the raw body
 *    included in the message, making test failures easy to diagnose.
 *  - Tests and assertion helpers call this instead of mixing parsing
 *    logic inline — single responsibility.
 */
public final class ResponseDeserializer {

    private static final Logger log = LogManager.getLogger(ResponseDeserializer.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private ResponseDeserializer() {}

    /**
     * Deserialises the response body to the specified type.
     *
     * @param response  RestAssured response (JSON body assumed)
     * @param clazz     target class
     * @param <T>       inferred type
     * @return          populated object
     */
    public static <T> T as(Response response, Class<T> clazz) {
        String body = response.getBody().asString();
        log.debug("Deserialising → {} | body: {}", clazz.getSimpleName(), body);
        try {
            return MAPPER.readValue(body, clazz);
        } catch (Exception e) {
            throw new RuntimeException(
                "Failed to deserialise response to " + clazz.getSimpleName()
                + ". Raw body: " + body, e);
        }
    }

    /**
     * Extracts a single typed value using a RestAssured JSON path expression.
     *
     * Example: {@code ResponseDeserializer.extractField(resp, "data.first_name")}
     *
     * @param response  the response to inspect
     * @param jsonPath  dot-notation path
     * @param <T>       inferred return type
     */
    public static <T> T extractField(Response response, String jsonPath) {
        return response.jsonPath().get(jsonPath);
    }
}
