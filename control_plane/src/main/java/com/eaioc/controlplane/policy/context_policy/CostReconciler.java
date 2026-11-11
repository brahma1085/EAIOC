package com.eaioc.controlplane.policy.context_policy;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Post-execution cost reconciliation (REM-P0.4.B-01, Q1 and Q11): compares a pre-execution {@link
 * CostEstimate} with a caller-supplied {@link ActualCost} taken from the caller's trusted in-process
 * measurement. It is pure computation: it reads no ledger, writes no ledger and invokes no provider.
 *
 * <p>An unavailable actual stays unavailable ({@code ACTUAL_UNAVAILABLE}); a non-USD actual is not
 * compared ({@code CURRENCY_NOT_COMPARABLE}); an estimate that was never established (or is only
 * advisory) is reported as such rather than compared, and its figure is never surfaced as an
 * estimate. Nothing is ever converted to zero. The result records the {@link
 * com.eaioc.controlplane.providers.profiles.AssemblyPhase} of the estimate: reconciliation should use
 * the estimate of the {@code POST_ASSEMBLY} gate call, because a pre-assembly estimate does not bound
 * the assembled prompt.
 *
 * <p>Observability: exactly one structured line per call, carrying {@code tenant_id} and
 * {@code request_id} and never request content. The overload without a correlation identifier logs
 * the request id as the correlation id, the same default {@link PolicyBudgetEnforcer} uses when it
 * has no separate correlation identifier.
 */
public final class CostReconciler {

    private static final Logger LOG = LoggerFactory.getLogger(CostReconciler.class);

    /**
     * Reconciles with the request id as the correlation id (see the class comment).
     *
     * @param costCapUsd the effective USD cost cap that applied to the request, or {@code null} if none
     */
    public CostReconciliation reconcile(
            String tenantId, String requestId, CostEstimate estimate, ActualCost actual, BigDecimal costCapUsd) {
        return reconcile(tenantId, requestId, requestId, estimate, actual, costCapUsd);
    }

    /** Reconciles, logging the caller's own correlation identifier. */
    public CostReconciliation reconcile(
            String tenantId, String requestId, String correlationId,
            CostEstimate estimate, ActualCost actual, BigDecimal costCapUsd) {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(requestId, "requestId");
        Objects.requireNonNull(correlationId, "correlationId");
        Objects.requireNonNull(estimate, "estimate");
        Objects.requireNonNull(actual, "actual");

        CostReconciliation result = compute(estimate, actual, costCapUsd);
        log(tenantId, requestId, correlationId, estimate, result);
        return result;
    }

    private static CostReconciliation compute(CostEstimate estimate, ActualCost actual, BigDecimal costCapUsd) {
        // Only an ESTABLISHED estimate's figure is ever surfaced as an estimate; an advisory (approximate)
        // figure is never presented as one.
        BigDecimal establishedUsd = estimate.status() == CostEstimate.Status.ESTABLISHED ? estimate.totalUsd() : null;

        if (!actual.isAvailable()) {
            return new CostReconciliation(CostReconciliation.Status.ACTUAL_UNAVAILABLE, estimate.phase(),
                establishedUsd, null, null, costCapUsd, null, estimate.pricingVersion());
        }
        if (!PreExecutionCostEstimator.USD.equals(actual.currency())) {
            return new CostReconciliation(CostReconciliation.Status.CURRENCY_NOT_COMPARABLE, estimate.phase(),
                establishedUsd, null, null, costCapUsd, null, estimate.pricingVersion());
        }
        BigDecimal actualUsd = actual.amount();
        Boolean exceededCap = costCapUsd == null ? null : actualUsd.compareTo(costCapUsd) > 0;

        if (establishedUsd == null) {
            return new CostReconciliation(CostReconciliation.Status.ESTIMATE_NOT_ESTABLISHED, estimate.phase(),
                null, actualUsd, null, costCapUsd, exceededCap, estimate.pricingVersion());
        }
        if (actualUsd.compareTo(establishedUsd) > 0) {
            return new CostReconciliation(CostReconciliation.Status.EXCEEDED_ESTIMATE, estimate.phase(),
                establishedUsd, actualUsd, actualUsd.subtract(establishedUsd), costCapUsd, exceededCap,
                estimate.pricingVersion());
        }
        return new CostReconciliation(CostReconciliation.Status.WITHIN_ESTIMATE, estimate.phase(),
            establishedUsd, actualUsd, null, costCapUsd, exceededCap, estimate.pricingVersion());
    }

    private static void log(
            String tenantId, String requestId, String correlationId, CostEstimate estimate, CostReconciliation r) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("reconciliation_status", r.status());
        fields.put("estimate_status", estimate.status());
        fields.put("estimate_phase", r.estimatePhase());
        fields.put("estimated_usd", r.estimatedUsd());
        fields.put("actual_usd", r.actualUsd());
        fields.put("overrun_usd", r.overrunUsd());
        fields.put("exceeded_cap", r.exceededCap());
        fields.put("pricing_version", r.pricingVersion());
        String line = "event_type=COST_RECONCILED component_id=PRE-EXECUTION-BUDGET-GATE "
            + "message=\"estimated cost reconciled with actual cost\" "
            + "tenant_id={} request_id={} correlation_id={} span_id={} parent_span_id=null fields={}";
        boolean problem = r.status() == CostReconciliation.Status.EXCEEDED_ESTIMATE
            || Boolean.TRUE.equals(r.exceededCap());
        if (problem) {
            LOG.warn(line, tenantId, requestId, correlationId, UUID.randomUUID(), fields);
        } else {
            LOG.info(line, tenantId, requestId, correlationId, UUID.randomUUID(), fields);
        }
    }
}
