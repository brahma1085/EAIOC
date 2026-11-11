package com.eaioc.controlplane.policy.context_policy;

import com.eaioc.controlplane.providers.profiles.AssemblyPhase;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * The pre-execution <b>budget</b> decision (REM-P0.4.B-01). It is a budget decision only: it does not
 * evaluate model allow/deny lists or authorization, and a budget result never substitutes for a
 * policy or authorization result ({@code conventions.md} §2.2, SEC-011). {@link Outcome#ALLOW} is a
 * pre-assembly decision when {@link #phase()} is {@link AssemblyPhase#PRE_ASSEMBLY}; the assembled
 * prompt is verified against the bound later ({@code REM-P0.6.C-01}).
 *
 * <p>BLOCK dominates: the outcome is {@code BLOCK} exactly when at least one finding is a BLOCK; a
 * decision with warnings only is {@code ALLOW} with the warnings present. The decision exposes no
 * provider handle, callback or continuation, and enforces nothing itself: the central execution layer
 * owns enforcement.
 */
public record PreExecutionBudgetDecision(
    Outcome outcome,
    AssemblyPhase phase,
    List<Finding> findings,
    CostEstimate estimate,           // nullable: absent when the policy failed before any estimate was made
    EffectiveLimits limits
) {

    public enum Outcome {
        ALLOW,
        BLOCK
    }

    public enum Severity {
        BLOCK,
        WARNING
    }

    /**
     * One reason for, or note on, the decision. {@code policyId} is present only when a validated
     * same-tenant policy governs the finding; a missing policy and a tenant-mismatched policy carry
     * none (a mismatched policy belongs to another tenant, so its id is never exposed).
     */
    public record Finding(String ruleId, Severity severity, String message, String policyId) {

        public Finding {
            Objects.requireNonNull(ruleId, "ruleId");
            Objects.requireNonNull(severity, "severity");
            Objects.requireNonNull(message, "message");
        }
    }

    /** The limits that were resolved (the stricter applicable limit); {@code null} means none applies. */
    public record EffectiveLimits(Long inputTokenLimit, Long outputCapTokens, BigDecimal costCapUsd) {

        static EffectiveLimits none() {
            return new EffectiveLimits(null, null, null);
        }
    }

    public PreExecutionBudgetDecision {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(phase, "phase");
        findings = List.copyOf(Objects.requireNonNull(findings, "findings"));
        Objects.requireNonNull(limits, "limits");
        boolean anyBlock = findings.stream().anyMatch(f -> f.severity() == Severity.BLOCK);
        if (anyBlock != (outcome == Outcome.BLOCK)) {
            throw new IllegalArgumentException("BLOCK dominates: outcome is BLOCK exactly when a finding is a BLOCK");
        }
    }

    public boolean blocked() {
        return outcome == Outcome.BLOCK;
    }

    public List<Finding> blockingFindings() {
        return findings.stream().filter(f -> f.severity() == Severity.BLOCK).toList();
    }

    public List<Finding> warnings() {
        return findings.stream().filter(f -> f.severity() == Severity.WARNING).toList();
    }

    /**
     * {@link PolicyViolation}s derived from the findings that carry a policy id. A finding without a
     * governing policy (missing policy, tenant mismatch, request-level problems) yields no violation,
     * because {@code PolicyViolation.policy_id} is required ({@code interfaces.md} §20.2) and a
     * violation is never fabricated ({@code HD-CG-P0.4-03}).
     */
    public List<PolicyViolation> violations() {
        return findings.stream()
            .filter(f -> f.policyId() != null)
            .map(f -> new PolicyViolation(
                f.policyId(),
                f.ruleId(),
                f.severity() == Severity.BLOCK ? PolicyViolation.Severity.BLOCK : PolicyViolation.Severity.WARNING,
                f.message(),
                "correct the request or policy, or supply the missing configuration, and re-evaluate"))
            .toList();
    }

    /**
     * True only for an ALLOW over the assembled (post-assembly) input whose estimate is fully
     * {@code ESTABLISHED}: a defensible input bound, a resolved output cap, reasoning allowance, price
     * and USD basis. An ALLOW that rests on an unavailable or advisory estimate (an unconstrained
     * request, or one constrained only on input tokens with no price) is a valid ALLOW but is never
     * reported as a complete bound, so a downstream consumer cannot mistake it for one.
     */
    public boolean completeBoundEstablished() {
        return outcome == Outcome.ALLOW && phase == AssemblyPhase.POST_ASSEMBLY
            && estimate != null && estimate.status() == CostEstimate.Status.ESTABLISHED
            && estimate.inputBoundDefensible();
    }
}
