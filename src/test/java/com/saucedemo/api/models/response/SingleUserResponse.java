package com.saucedemo.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.ToString;

/**
 * SingleUserResponse — top-level wrapper for GET /api/users/{id}.
 *
 * ReqRes shape: { "data": {...}, "support": {...} }
 */
@Getter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class SingleUserResponse {
    private UserData    data;
    private SupportInfo support;
}
