package com.saucedemo.api.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

/**
 * CreateUserRequest — payload for POST /api/users.
 *
 * Builder pattern (Lombok @Builder + @Jacksonized) gives callers a fluent,
 * null-safe way to construct the request without a constructor wall.
 *
 * @JsonInclude(NON_NULL) ensures optional fields that were not set
 * are omitted from the serialised JSON rather than appearing as "null".
 */
@Getter
@Builder
@ToString
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateUserRequest {

    /** The user's display name. Required by ReqRes POST. */
    private final String name;

    /** The user's job title. Required by ReqRes POST. */
    private final String job;
}
