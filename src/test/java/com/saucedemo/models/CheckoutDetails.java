package com.saucedemo.models;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

/**
 * CheckoutDetails — value object for shipping/checkout form data.
 */
@Getter
@Builder
@ToString
public class CheckoutDetails {

    private final String firstName;
    private final String lastName;
    private final String postalCode;

    // -------------------------------------------------------------------------
    // Convenient factory methods
    // -------------------------------------------------------------------------

    public static CheckoutDetails valid() {
        return CheckoutDetails.builder()
                .firstName("John")
                .lastName("Doe")
                .postalCode("411001")
                .build();
    }

    public static CheckoutDetails withMissingPostalCode() {
        return CheckoutDetails.builder()
                .firstName("Jane")
                .lastName("Doe")
                .postalCode("")
                .build();
    }
}
