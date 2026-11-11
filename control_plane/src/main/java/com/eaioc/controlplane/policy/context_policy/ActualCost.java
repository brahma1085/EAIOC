package com.eaioc.controlplane.policy.context_policy;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * An <b>actual</b> cost, supplied by the caller from its trusted in-process execution measurement
 * (Q11, plan §18.14.9). It is a different type from {@link CostEstimate}: an estimate cannot be
 * passed or stored as an actual cost. An actual that was not measured is {@link #unavailable()} and
 * stays unavailable; it is never zero.
 */
public record ActualCost(BigDecimal amount, String currency, String measurementSource) {

    public ActualCost {
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(measurementSource, "measurementSource");
        if (amount != null && amount.signum() < 0) {
            throw new IllegalArgumentException("an actual cost must not be negative");
        }
    }

    public static ActualCost usd(BigDecimal amount, String measurementSource) {
        return new ActualCost(Objects.requireNonNull(amount, "amount"), "USD", measurementSource);
    }

    public static ActualCost unavailable() {
        return new ActualCost(null, "USD", "unavailable");
    }

    public boolean isAvailable() {
        return amount != null;
    }
}
