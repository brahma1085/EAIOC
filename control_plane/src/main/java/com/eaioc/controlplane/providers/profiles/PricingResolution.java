package com.eaioc.controlplane.providers.profiles;

import java.util.Objects;

/**
 * The outcome of looking up pricing for a provider/model. Only {@link Status#FOUND} carries pricing;
 * every other status is a reason the price is not usable, and none of them is ever read as zero.
 */
public record PricingResolution(Status status, ModelPricing pricing, String detail) {

    public enum Status {
        FOUND,
        NOT_FOUND,
        INVALID,
        AMBIGUOUS
    }

    public PricingResolution {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(detail, "detail");
        if ((status == Status.FOUND) != (pricing != null)) {
            throw new IllegalArgumentException("pricing is present exactly when status is FOUND");
        }
    }

    public static PricingResolution found(ModelPricing pricing) {
        return new PricingResolution(Status.FOUND, Objects.requireNonNull(pricing, "pricing"), "found");
    }

    public static PricingResolution notFound() {
        return new PricingResolution(Status.NOT_FOUND, null, "no pricing configured for provider/model");
    }

    public static PricingResolution invalid(String reason) {
        return new PricingResolution(Status.INVALID, null, reason);
    }

    public static PricingResolution ambiguous() {
        return new PricingResolution(Status.AMBIGUOUS, null,
            "more than one pricing definition configured for provider/model");
    }
}
