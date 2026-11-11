package com.eaioc.controlplane.policy.context_policy;

import com.eaioc.controlplane.providers.profiles.AssemblyPhase;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * The result of reconciling a {@link CostEstimate} with an {@link ActualCost}. Quantities that
 * cannot honestly be compared are {@code null}, never zero.
 */
public record CostReconciliation(
    Status status,
    AssemblyPhase estimatePhase,   // the phase of the input the estimate bounded; a PRE_ASSEMBLY estimate is not a complete bound
    BigDecimal estimatedUsd,       // nullable: present only for an ESTABLISHED estimate
    BigDecimal actualUsd,          // nullable
    BigDecimal overrunUsd,         // nullable; present only when the actual exceeds the estimate
    BigDecimal costCapUsd,         // nullable
    Boolean exceededCap,           // nullable: unknown when there is no cap or no actual
    String pricingVersion          // nullable
) {

    public enum Status {
        WITHIN_ESTIMATE,
        EXCEEDED_ESTIMATE,
        ESTIMATE_NOT_ESTABLISHED,
        ACTUAL_UNAVAILABLE,
        CURRENCY_NOT_COMPARABLE
    }

    public CostReconciliation {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(estimatePhase, "estimatePhase");
    }
}
