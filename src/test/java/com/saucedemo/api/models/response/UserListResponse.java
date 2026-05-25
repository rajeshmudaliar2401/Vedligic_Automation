package com.saucedemo.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.ToString;

import java.util.List;

/**
 * UserListResponse — top-level wrapper for GET /api/users?page={n}.
 *
 * Captures pagination metadata alongside the data array.
 */
@Getter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserListResponse {
    private int page;

    @JsonProperty("per_page")
    private int perPage;

    private int total;

    @JsonProperty("total_pages")
    private int totalPages;

    private List<UserData> data;
    private SupportInfo    support;
}
