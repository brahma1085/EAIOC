package com.eaioc.controlplane.policy.context_policy;

import com.eaioc.controlplane.core.schemas.BudgetConstraints;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetDecision.EffectiveLimits;
import com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetDecision.Finding;
import com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetDecision.Outcome;
import com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetDecision.Severity;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The pre-execution <b>budget</b> gate (REM-P0.4.B-01, plan §18.14.9; Q1–Q5, Q7 gate violations, Q8).
 * It lets a first request be gated without any prior ledger entry, using a defensible upper-bound
 * {@link CostEstimate}, and fails closed when one cannot be established.
 *
 * <p><b>Scope.</b> A budget decision only: no model allow/deny, no authorization (a budget result never
 * substitutes for a policy or authorization result, SEC-011). It invokes no provider, reads and writes
 * no ledger, and enforces nothing itself — the central execution layer ({@code REM-P0.6.C-01}) owns
 * enforcement and must not let a caller or adapter bypass this gate. It does not change
 * {@link PolicyBudgetEnforcer}, which remains the ledger-based check of an already-recorded cost.
 *
 * <p><b>Policy (Q8).</b> A missing policy BLOCKs without a fabricated {@link PolicyViolation} (HD-CG-P0.4-03).
 * A tenant-mismatched policy BLOCKs and its id is never exposed (it belongs to another tenant). An
 * expired policy, a policy not yet effective (a unit-local fail-closed reading of the window
 * {@code [effective_from, effective_until)}) and a structurally invalid policy BLOCK. After any policy
 * failure the policy's limits are not used. Only the tenant is compared; {@code organization_id} is
 * not a security boundary here and is ignored.
 *
 * <p><b>Limits (Q4).</b> The stricter of request and policy limit wins; a request may tighten a policy
 * limit and never loosen it. The effective output cap is the minimum of the valid applicable limits.
 *
 * <p><b>Hard constraints (approved interpretation A).</b> A non-null cost cap or a non-null input-token
 * limit is a hard constraint. For a cost cap a defensible estimate is required; for an input limit a
 * defensible token measurement is required. An approximate count is never a defensible bound. A
 * request with no hard cost or input constraint is not blocked merely because an optional estimate is
 * unavailable: it gets WARNING findings and ALLOW.
 *
 * <p><b>Request A.</b> {@code OptimizationPolicy.max_cost_per_request} has no stated currency
 * (interfaces.md §20.1) and Q3 approves USD only for {@code max_cost_usd}. Until the human decides, a
 * non-null policy cost cap BLOCKs ({@code POLICY_COST_CAP_CURRENCY_UNESTABLISHED}); it is neither
 * assumed to be USD nor ignored. {@link #policyCostCapInUsd} is the single place the decision will
 * change.
 *
 * <p><b>Observability.</b> Exactly one structured line per call with {@code tenant_id} and
 * {@code request_id}; never request content and never a mismatched policy's id.
 */
public final class PreExecutionBudgetGate {

    private static final Logger LOG = LoggerFactory.getLogger(PreExecutionBudgetGate.class);

    private final PreExecutionCostEstimator estimator;
    private final Clock clock;

    public PreExecutionBudgetGate(PreExecutionCostEstimator estimator, Clock clock) {
        this.estimator = Objects.requireNonNull(estimator, "estimator");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public PreExecutionBudgetDecision evaluate(PreExecutionBudgetRequest r) {
        Objects.requireNonNull(r, "request");
        ControlPlaneRequest req = r.request();
        OptimizationPolicy policy = r.policy();
        List<Finding> findings = new ArrayList<>();

        // ---- 1. the policy: mandatory, same tenant, in force, structurally valid --------------
        if (policy == null) {
            findings.add(block("POLICY_MISSING", "no policy was supplied; a mandatory policy is absent", null));
            return finish(r, findings, null, EffectiveLimits.none(), null);
        }
        if (!req.tenantId().equals(policy.tenantId())) {
            // No policy id: the policy belongs to another tenant (root rule 4); it is neither used nor exposed.
            findings.add(block("POLICY_TENANT_MISMATCH", "the supplied policy does not belong to the request's tenant", null));
            return finish(r, findings, null, EffectiveLimits.none(), null);
        }
        String policyId = policy.policyId();
        Instant now = clock.instant();
        if (policy.effectiveUntil() != null && policy.effectiveUntil().isBefore(policy.effectiveFrom())) {
            findings.add(block("POLICY_INVALID", "policy effective_until precedes effective_from", policyId));
        } else if (now.isBefore(policy.effectiveFrom())) {
            findings.add(block("POLICY_NOT_YET_EFFECTIVE", "the policy is not yet in force", policyId));
        } else if (policy.effectiveUntil() != null && !now.isBefore(policy.effectiveUntil())) {
            findings.add(block("POLICY_EXPIRED", "the policy has expired", policyId));
        }
        String invalidPolicyValue = invalidPolicyValue(policy);
        if (invalidPolicyValue != null) {
            findings.add(block("POLICY_INVALID", invalidPolicyValue, policyId));
        }
        if (!findings.isEmpty()) {
            return finish(r, findings, null, EffectiveLimits.none(), policyId);
        }

        // ---- 2. the request's own constraints must be well formed ------------------------------
        BudgetConstraints budget = req.budgetConstraints();
        String invalidRequestValue = invalidRequestValue(budget);
        if (invalidRequestValue != null) {
            findings.add(block("INVALID_REQUEST_LIMIT", invalidRequestValue, null));
            return finish(r, findings, null, EffectiveLimits.none(), policyId);
        }

        // ---- 3. effective limits: the stricter of request and policy -----------------------------
        Integer requestInputLimit = budget == null ? null : budget.maxInputTokens();
        Integer requestOutputLimit = budget == null ? null : budget.maxOutputTokens();
        Integer requestReasoningLimit = budget == null ? null : budget.maxReasoningTokens();
        Double requestCostCap = budget == null ? null : budget.maxCostUsd();

        Long inputLimit = minOf(requestInputLimit, policy.maxInputTokens());
        // The policy is the governing source of the input limit only when it actually imposes it.
        String inputLimitPolicyId = policyImposes(policy.maxInputTokens(), requestInputLimit) ? policyId : null;
        BigDecimal costCapUsd = requestCostCap == null ? null : BigDecimal.valueOf(requestCostCap);

        boolean policyHasCostCap = policy.maxCostPerRequest() != null;
        if (policyHasCostCap) {
            Optional<BigDecimal> policyCapUsd = policyCostCapInUsd(policy);
            if (policyCapUsd.isEmpty()) {
                findings.add(block("POLICY_COST_CAP_CURRENCY_UNESTABLISHED",
                    "the policy sets max_cost_per_request but its currency is not established; it is neither "
                        + "assumed to be USD nor ignored", policyId));
            } else {
                costCapUsd = costCapUsd == null ? policyCapUsd.get() : costCapUsd.min(policyCapUsd.get());
            }
        }

        // ---- 4. the estimate (needs no ledger entry) -------------------------------------------
        CostEstimate estimate = estimator.estimate(
            r.providerId(), r.modelId(), r.input(), requestOutputLimit, policy.maxOutputTokens(), requestReasoningLimit);

        boolean costConstrained = costCapUsd != null || policyHasCostCap;
        boolean inputConstrained = inputLimit != null;

        // ---- 5. hard cost constraint --------------------------------------------------------------
        if (costCapUsd != null) {
            if (estimate.status() != CostEstimate.Status.ESTABLISHED) {
                // Pricing, tokenizer, conversion and limit-resolution problems come from configuration or the
                // request, not from the policy, so they carry no policy id.
                for (CostEstimate.Reason reason : estimate.reasons()) {
                    blockOnce(findings, reason.name(), describe(reason), null);
                }
                if (estimate.reasons().isEmpty()) {
                    blockOnce(findings, "ESTIMATE_NOT_ESTABLISHED", "no defensible cost estimate could be established", null);
                }
            } else if (estimate.totalUsd().compareTo(costCapUsd) > 0) {
                // At this point the only cost cap in force is the request's own USD cap: a policy cost cap
                // BLOCKs earlier (Request A) and is never compared.
                findings.add(block("COST_CAP_EXCEEDED",
                    "the worst-case estimated cost exceeds the stricter applicable cost cap", null));
            }
        }

        // ---- 6. hard input-token constraint ---------------------------------------------------------
        if (inputConstrained) {
            if (!estimate.inputBoundDefensible()) {
                List<CostEstimate.Reason> tokenReasons = estimate.tokenReasons();
                if (tokenReasons.isEmpty()) {
                    blockOnce(findings, CostEstimate.Reason.TOKEN_BOUND_NOT_DEFENSIBLE.name(),
                        describe(CostEstimate.Reason.TOKEN_BOUND_NOT_DEFENSIBLE), null);
                }
                for (CostEstimate.Reason reason : tokenReasons) {
                    blockOnce(findings, reason.name(), describe(reason), null);
                }
            } else if (estimate.inputTokens() > inputLimit) {
                findings.add(block("INPUT_TOKEN_LIMIT_EXCEEDED",
                    "the provider-bound input exceeds the stricter applicable input-token limit", inputLimitPolicyId));
            }
        }

        // ---- 7. unconstrained: advisory notes only ------------------------------------------------------
        if (!costConstrained && !inputConstrained) {
            if (estimate.status() == CostEstimate.Status.NOT_ESTABLISHED) {
                findings.add(warn("ADVISORY_ESTIMATE_NOT_ESTABLISHED",
                    "no cost estimate could be established; the request has no hard cost or input-token constraint", null));
            } else if (estimate.status() == CostEstimate.Status.ADVISORY) {
                findings.add(warn("ADVISORY_ESTIMATE_APPROXIMATE",
                    "the cost figure rests on an approximate token count and is advisory only", null));
            }
        }

        EffectiveLimits limits = new EffectiveLimits(inputLimit, estimate.outputCapTokens(), costCapUsd);
        return finish(r, findings, estimate, limits, policyId);
    }

    /**
     * The USD value of the policy's {@code max_cost_per_request}, or empty when its currency basis is
     * not established. Empty until the human resolves Request A (see {@code PreExecutionBudgetGate.md});
     * the decision, once made, is a change to this method only.
     */
    private static Optional<BigDecimal> policyCostCapInUsd(OptimizationPolicy policy) {
        return Optional.empty();
    }

    // ------------------------------------------------------------------------------------------------
    // validation
    // ------------------------------------------------------------------------------------------------

    private static String invalidPolicyValue(OptimizationPolicy p) {
        if (p.maxInputTokens() != null && p.maxInputTokens() < 0) {
            return "policy max_input_tokens is negative";
        }
        if (p.maxOutputTokens() != null && p.maxOutputTokens() < 1) {
            return "policy max_output_tokens is below one";
        }
        if (p.maxCostPerRequest() != null
                && (Double.isNaN(p.maxCostPerRequest()) || Double.isInfinite(p.maxCostPerRequest())
                    || p.maxCostPerRequest() < 0)) {
            return "policy max_cost_per_request is not a finite non-negative number";
        }
        return null;
    }

    private static String invalidRequestValue(BudgetConstraints b) {
        if (b == null) {
            return null;
        }
        if (b.maxInputTokens() != null && b.maxInputTokens() < 0) {
            return "request max_input_tokens is negative";
        }
        if (b.maxOutputTokens() != null && b.maxOutputTokens() < 1) {
            return "request max_output_tokens is below one";
        }
        if (b.maxReasoningTokens() != null && b.maxReasoningTokens() < 0) {
            return "request max_reasoning_tokens is negative";
        }
        if (b.maxCostUsd() != null
                && (Double.isNaN(b.maxCostUsd()) || Double.isInfinite(b.maxCostUsd()) || b.maxCostUsd() < 0)) {
            return "request max_cost_usd is not a finite non-negative number";
        }
        return null;
    }

    /** True when the policy limit is present and is at least as strict as the request's (so it is a source of the limit). */
    private static boolean policyImposes(Integer policyLimit, Integer requestLimit) {
        return policyLimit != null && (requestLimit == null || policyLimit <= requestLimit);
    }

    private static Long minOf(Integer a, Integer b) {
        if (a == null && b == null) {
            return null;
        }
        if (a == null) {
            return b.longValue();
        }
        if (b == null) {
            return a.longValue();
        }
        return (long) Math.min(a, b);
    }

    // ------------------------------------------------------------------------------------------------
    // findings and result
    // ------------------------------------------------------------------------------------------------

    private static Finding block(String ruleId, String message, String policyId) {
        return new Finding(ruleId, Severity.BLOCK, message, policyId);
    }

    private static Finding warn(String ruleId, String message, String policyId) {
        return new Finding(ruleId, Severity.WARNING, message, policyId);
    }

    private static void blockOnce(List<Finding> findings, String ruleId, String message, String policyId) {
        boolean present = findings.stream().anyMatch(f -> f.ruleId().equals(ruleId));
        if (!present) {
            findings.add(block(ruleId, message, policyId));
        }
    }

    private static String describe(CostEstimate.Reason reason) {
        return switch (reason) {
            case PRICING_NOT_FOUND -> "no pricing is configured for the provider/model";
            case PRICING_INVALID -> "the configured pricing for the provider/model is invalid";
            case PRICING_AMBIGUOUS -> "more than one pricing definition is configured for the provider/model";
            case CONVERSION_UNAVAILABLE -> "pricing is not in USD and no explicit, versioned USD conversion is configured";
            case TOKENIZER_UNRESOLVED -> "no provider/model tokenizer is available to bound the input";
            case TOKENIZER_FAILED -> "the tokenizer failed or measured a different provider/model";
            case TOKEN_BOUND_NOT_DEFENSIBLE -> "the token count is approximate and is not a defensible upper bound";
            case INPUT_TOKEN_OVERFLOW -> "the input-token total overflowed";
            case OUTPUT_CAP_UNRESOLVED -> "no valid output cap could be resolved";
            case REASONING_ALLOWANCE_UNRESOLVED -> "the model uses reasoning tokens and no reasoning allowance is set";
        };
    }

    private PreExecutionBudgetDecision finish(
            PreExecutionBudgetRequest r,
            List<Finding> findings,
            CostEstimate estimate,
            EffectiveLimits limits,
            String policyIdForLog) {
        boolean blocked = findings.stream().anyMatch(f -> f.severity() == Severity.BLOCK);
        PreExecutionBudgetDecision decision = new PreExecutionBudgetDecision(
            blocked ? Outcome.BLOCK : Outcome.ALLOW, r.input().phase(), findings, estimate, limits);
        log(r.request(), decision, policyIdForLog);
        return decision;
    }

    private static void log(ControlPlaneRequest req, PreExecutionBudgetDecision d, String policyIdForLog) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("outcome", d.outcome());
        fields.put("phase", d.phase());
        fields.put("blocking_rules", d.blockingFindings().stream().map(Finding::ruleId).toList());
        fields.put("warning_rules", d.warnings().stream().map(Finding::ruleId).toList());
        CostEstimate e = d.estimate();
        if (e != null) {
            fields.put("estimate_kind", e.kind());
            fields.put("estimate_status", e.status());
            fields.put("pricing_version", e.pricingVersion());
            fields.put("tokenizer_id", e.tokenMeasurement() == null ? null : e.tokenMeasurement().tokenizerId());
            fields.put("tokenizer_version", e.tokenMeasurement() == null ? null : e.tokenMeasurement().tokenizerVersion());
            fields.put("token_bound_class", e.tokenMeasurement() == null ? null : e.tokenMeasurement().boundClass());
            fields.put("input_tokens", e.inputTokens());
            fields.put("output_cap_tokens", e.outputCapTokens());
            // An approximate (ADVISORY) figure is never reported under the estimate key (root rule 5).
            fields.put(e.status() == CostEstimate.Status.ESTABLISHED ? "estimated_usd" : "advisory_usd",
                e.totalUsd());
        }
        String blockedLine = "event_type=PRE_EXECUTION_BUDGET_BLOCKED component_id=PRE-EXECUTION-BUDGET-GATE "
            + "message=\"pre-execution budget gate blocked the request\" "
            + "tenant_id={} request_id={} correlation_id={} span_id={} parent_span_id=null policy_id={} fields={}";
        String allowedLine = "event_type=PRE_EXECUTION_BUDGET_ALLOWED component_id=PRE-EXECUTION-BUDGET-GATE "
            + "message=\"pre-execution budget gate allowed the request\" "
            + "tenant_id={} request_id={} correlation_id={} span_id={} parent_span_id=null policy_id={} fields={}";
        if (d.blocked()) {
            LOG.error(blockedLine, req.tenantId(), req.requestId(), req.correlationId(), UUID.randomUUID(),
                policyIdForLog, fields);
        } else if (!d.warnings().isEmpty()) {
            LOG.warn(allowedLine, req.tenantId(), req.requestId(), req.correlationId(), UUID.randomUUID(),
                policyIdForLog, fields);
        } else {
            LOG.info(allowedLine, req.tenantId(), req.requestId(), req.correlationId(), UUID.randomUUID(),
                policyIdForLog, fields);
        }
    }
}
