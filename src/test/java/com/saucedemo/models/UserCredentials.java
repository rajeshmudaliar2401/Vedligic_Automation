package com.saucedemo.models;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

/**
 * UserCredentials — immutable value object representing a test user.
 *
 * Using Lombok @Builder keeps test code readable:
 *
 *   UserCredentials user = UserCredentials.builder()
 *       .username("standard_user")
 *       .password("secret_sauce")
 *       .build();
 */
@Getter
@Builder
@ToString(exclude = "password")
public class UserCredentials {

    private final String username;
    private final String password;
    private final String userType;

    // -------------------------------------------------------------------------
    // Convenient factory methods
    // -------------------------------------------------------------------------

    public static UserCredentials standardUser(String username, String password) {
        return UserCredentials.builder()
                .username(username)
                .password(password)
                .userType("STANDARD")
                .build();
    }

    public static UserCredentials lockedUser(String username, String password) {
        return UserCredentials.builder()
                .username(username)
                .password(password)
                .userType("LOCKED")
                .build();
    }
}
