package com.eaioc.controlplane.policy.context_policy;

import com.eaioc.controlplane.providers.profiles.AssemblyPhase;
import com.eaioc.controlplane.providers.profiles.TokenMeasurement;
import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * A pre-execution cost <b>estimate</b> (REM-P0.4.B-01, plan §18.14.9). It is always an estimate: the
 * type has no path to the ledger and is a different type from {@link ActualCost}, so an estimated
 * figure can never be presented as an actual cost.
 *
 * <p>{@link Status#ESTABLISHED} means a defensible upper bound exists (a defensible token bound, a
 * resolved output cap and reasoning allowance, a valid price, and a USD figure). {@link
 * Status#ADVISORY} means a figure was computed from an approximate token count and is for labelled
 * advisory analytics only; it is never accepted for a hard constraint. {@link Status#NOT_ESTABLISHED}
 * means no usable figure exists, and {@link #reasons()} says why. Missing inputs are never
 * represented as zero: every unresolved quantity is {@code null}.
 *
 * <p>{@link #toString()} prints no input content.
 */
public record CostEstimate(
    Status status,
    AssemblyPhase phase,                  // the phase of the input that was measured
    String providerId,
    String modelId,
    List<Reason> reasons,
    TokenMeasurement tokenMeasurement,    // nullable
    Long inputTokens,                     // nullable: measurement plus declared assembly overhead
    Long outputCapTokens,                 // nullable: effective output cap (minimum of valid limits)
    Long reasoningAllowanceTokens,        // nullable
    String pricingVersion,                // nullable
    String pricingProvenance,             // nullable
    String pricingCurrency,               // nullable
    String conversionVersion,             // nullable: null when pricing is already USD
    BigDecimal inputCost,                 // nullable, in the pricing currency
    BigDecimal outputCost,                // nullable, in the pricing currency
    BigDecimal reasoningCost,             // nullable, in the pricing currency
    BigDecimal totalInPricingCurrency,    // nullable
    BigDecimal totalUsd                   // nullable
) {

    public enum Status {
        ESTABLISHED,
        ADVISORY,
        NOT_ESTABLISHED
    }

    /** Why a figure is not (or not defensibly) established. */
    public enum Reason {
        PRICING_NOT_FOUND,
        PRICING_INVALID,
        PRICING_AMBIGUOUS,
        CONVERSION_UNAVAILABLE,
        TOKENIZER_UNRESOLVED,
        TOKENIZER_FAILED,
        TOKEN_BOUND_NOT_DEFENSIBLE,
        INPUT_TOKEN_OVERFLOW,
        OUTPUT_CAP_UNRESOLVED,
        REASONING_ALLOWANCE_UNRESOLVED
    }

    /** The kind of figure this is. There is exactly one kind: an estimate. */
    public enum Kind {
        ESTIMATED
    }

    private static final Set<Reason> TOKEN_REASONS = EnumSet.of(
        Reason.TOKENIZER_UNRESOLVED, Reason.TOKENIZER_FAILED,
        Reason.TOKEN_BOUND_NOT_DEFENSIBLE, Reason.INPUT_TOKEN_OVERFLOW);

    public CostEstimate {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(phase, "phase");
        Objects.requireNonNull(providerId, "providerId");
        Objects.requireNonNull(modelId, "modelId");
        reasons = List.copyOf(Objects.requireNonNull(reasons, "reasons"));
        if (status == Status.ESTABLISHED && (totalUsd == null || !reasons.isEmpty())) {
            throw new IllegalArgumentException("an ESTABLISHED estimate needs a USD total and no reasons");
        }
        if (status == Status.ADVISORY && totalUsd == null) {
            throw new IllegalArgumentException("an ADVISORY estimate needs a USD figure");
        }
        if (status == Status.NOT_ESTABLISHED && totalUsd != null) {
            throw new IllegalArgumentException("a NOT_ESTABLISHED estimate carries no figure");
        }
    }

    public Kind kind() {
        return Kind.ESTIMATED;
    }

    /** True when the input-token figure rests on a defensible bound (a certified or exact class). */
    public boolean inputBoundDefensible() {
        return inputTokens != null && tokenMeasurement != null
            && tokenMeasurement.boundClass().isDefensibleBound();
    }

    /** The reasons that concern the input-token measurement only. */
    public List<Reason> tokenReasons() {
        return reasons.stream().filter(TOKEN_REASONS::contains).toList();
    }

    @Override
    public String toString() {
        return "CostEstimate[kind=ESTIMATED, status=" + status + ", phase=" + phase + ", provider=" + providerId
            + ", model=" + modelId + ", reasons=" + reasons + ", inputTokens=" + inputTokens
            + ", outputCapTokens=" + outputCapTokens + ", reasoningAllowanceTokens=" + reasoningAllowanceTokens
            + ", pricingVersion=" + pricingVersion + ", totalUsd=" + totalUsd + "]";
    }
}
