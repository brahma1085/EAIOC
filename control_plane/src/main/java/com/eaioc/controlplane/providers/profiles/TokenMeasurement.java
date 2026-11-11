package com.eaioc.controlplane.providers.profiles;

import java.util.Objects;

/**
 * An identified input-token measurement (plan §18.14.9, deliverable 3). A measurement always names
 * the tokenizer (id and version), the provider and model it was made for, and its
 * {@link TokenBoundClass}; a measurement that cannot say these things is not constructible.
 */
public record TokenMeasurement(
    String tokenizerId,
    String tokenizerVersion,
    String providerId,
    String modelId,
    long tokenCount,
    TokenBoundClass boundClass
) {

    public TokenMeasurement {
        requireText(tokenizerId, "tokenizerId");
        requireText(tokenizerVersion, "tokenizerVersion");
        requireText(providerId, "providerId");
        requireText(modelId, "modelId");
        Objects.requireNonNull(boundClass, "boundClass");
        if (tokenCount < 0) {
            throw new IllegalArgumentException("tokenCount must not be negative");
        }
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must be non-blank");
        }
    }
}
