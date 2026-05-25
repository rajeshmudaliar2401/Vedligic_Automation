package com.saucedemo.api.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

/**
 * UpdateUserRequest — payload for PUT /api/users/{id} and PATCH /api/users/{id}.
 *
 * Both fields are nullable:
 *  - PUT  callers should set both name and job (full replacement semantics).
 *  - PATCH callers may set only one field; @JsonInclude(NON_NULL) omits the rest.
 */
@Getter
@Builder
@ToString
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UpdateUserRequest {

    private final String name;
    private final String job;
}
