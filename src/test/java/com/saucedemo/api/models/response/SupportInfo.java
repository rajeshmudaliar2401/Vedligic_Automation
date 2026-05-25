package com.saucedemo.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.ToString;

/**
 * SupportInfo — the {@code support} object present in all ReqRes responses.
 */
@Getter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class SupportInfo {
    private String url;
    private String text;
}
