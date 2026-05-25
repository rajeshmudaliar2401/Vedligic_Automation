package com.saucedemo.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.ToString;

/**
 * CreateUserResponse — body returned by POST /api/users (HTTP 201).
 *
 * ReqRes echoes name + job and adds a server-generated id and createdAt timestamp.
 */
@Getter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateUserResponse {
    private String name;
    private String job;
    private String id;
    private String createdAt;
}
