package com.eaioc.controlplane.providers.profiles;

import java.util.Objects;

/** The outcome of looking up a currency conversion. Only {@link Status#FOUND} carries a conversion. */
public record ConversionResolution(Status status, CurrencyConversion conversion, String detail) {

    public enum Status {
        FOUND,
        NOT_FOUND,
        INVALID,
        AMBIGUOUS
    }

    public ConversionResolution {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(detail, "detail");
        if ((status == Status.FOUND) != (conversion != null)) {
            throw new IllegalArgumentException("conversion is present exactly when status is FOUND");
        }
    }

    public static ConversionResolution found(CurrencyConversion conversion) {
        return new ConversionResolution(Status.FOUND, Objects.requireNonNull(conversion, "conversion"), "found");
    }

    public static ConversionResolution notFound() {
        return new ConversionResolution(Status.NOT_FOUND, null, "no conversion configured");
    }

    public static ConversionResolution invalid(String reason) {
        return new ConversionResolution(Status.INVALID, null, reason);
    }

    public static ConversionResolution ambiguous() {
        return new ConversionResolution(Status.AMBIGUOUS, null, "more than one conversion configured");
    }
}
