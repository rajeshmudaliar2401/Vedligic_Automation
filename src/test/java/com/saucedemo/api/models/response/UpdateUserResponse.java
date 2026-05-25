package com.saucedemo.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.ToString;

/**
 * UpdateUserResponse — body returned by PUT / PATCH /api/users/{id} (HTTP 200).
 *
 * ReqRes echoes the updated fields and adds an updatedAt timestamp.
 */
@Getter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateUserResponse {
    private String name;
    private String job;
    private String updatedAt;
}
