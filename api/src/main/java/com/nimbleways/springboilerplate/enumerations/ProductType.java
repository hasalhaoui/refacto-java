package com.nimbleways.springboilerplate.enumerations;

import java.util.Optional;

public enum ProductType {
    NORMAL,
    SEASONAL,
    EXPIRABLE;

    public static Optional<ProductType> from(String value) {
        if (value == null) {
            return Optional.empty();
        }

        try {
            return Optional.of(ProductType.valueOf(value));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }
}