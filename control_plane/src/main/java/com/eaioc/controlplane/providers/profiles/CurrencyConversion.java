package com.eaioc.controlplane.providers.profiles;

import java.math.BigDecimal;
import java.util.Objects;

/** A validated, versioned conversion: {@code amount in fromCurrency × rate = amount in toCurrency}. */
public record CurrencyConversion(
    String fromCurrency,
    String toCurrency,
    BigDecimal rate,
    String conversionVersion,
    String provenance
) {

    public CurrencyConversion {
        requireCurrency(fromCurrency, "fromCurrency");
        requireCurrency(toCurrency, "toCurrency");
        Objects.requireNonNull(rate, "rate");
        if (rate.signum() <= 0) {
            throw new IllegalArgumentException("rate must be positive");
        }
        ModelPricing.requireBoundedMagnitude(rate, "rate");
        requireText(conversionVersion, "conversionVersion");
        requireText(provenance, "provenance");
    }

    private static void requireCurrency(String value, String name) {
        requireText(value, name);
        if (!value.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException(name + " must be three upper-case letters");
        }
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must be non-blank");
        }
    }
}
