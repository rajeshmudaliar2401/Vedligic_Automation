package com.saucedemo.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.ToString;

/**
 * UserData — the nested {@code data} object inside ReqRes user responses.
 *
 * @JsonIgnoreProperties(ignoreUnknown = true) makes the model forward-compatible:
 * new fields added by the API will not cause deserialisation failures.
 */
@Getter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserData {
    private int    id;
    private String email;

    @JsonProperty("first_name")
    private String firstName;

    @JsonProperty("last_name")
    private String lastName;

    private String avatar;
}
