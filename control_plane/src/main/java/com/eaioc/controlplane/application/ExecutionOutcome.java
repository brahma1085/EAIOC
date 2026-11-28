package com.eaioc.controlplane.application;

import com.eaioc.controlplane.accounting.producer.ProducedEntry;
import com.eaioc.controlplane.output_controls.ValidatedOutput;
import com.eaioc.controlplane.policy.context_policy.CostReconciliation;
import com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetDecision;
import com.eaioc.controlplane.providers.adapters.ExecutionFailureException;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import java.util.List;
import java.util.Objects;

/**
 * Unit-local, structured result of one central execution ({@code REM-P0.6.C-01}). Not a public API
 * contract and no {@code ControlPlaneError} mapping (no existing code fits; statuses are unit-local).
 *
 * <p><b>A gate ALLOW is a budget decision only, never an authorization decision</b> (SEC-011;
 * {@code conventions.md} §2.2): this layer evaluates no model allow/deny list and resolves no
 * identity or tenant scope ({@code SOURCE-GAP-EXECPLAN-46}).
 *
 * <p>{@code output} is present only for {@link Status#COMPLETED}; a rejected or failed execution
 * never returns a response. {@code producedEntry} is present whenever accounting was recorded
 * (including provider failure and output rejection); it is {@code verified = false} for every real
 * P0 input. Warnings are never silently discarded (Q7).
 */
public record ExecutionOutcome(
    Status status,
    String requestId,
    String tenantId,
    List<String> reasonCodes,
    List<PreExecutionBudgetDecision.Finding> warnings,
    ValidatedOutput output,
    ProducedEntry producedEntry,
    CostReconciliation reconciliation,
    boolean providerInvoked,
    ExecutionResult.FinishReason providerFinishReason,
    ExecutionFailureException.Classification providerFailureClassification
) {

    /**
     * Compatibility constructor for outcomes with no provider result (blocked, refused, provider
     * failure, accounting failure): {@code providerFinishReason} is {@code null}, meaning "no provider
     * finish reason was obtained", never "completed normally".
     */
    public ExecutionOutcome(
            Status status, String requestId, String tenantId, List<String> reasonCodes,
            List<PreExecutionBudgetDecision.Finding> warnings, ValidatedOutput output,
            ProducedEntry producedEntry, CostReconciliation reconciliation, boolean providerInvoked) {
        this(status, requestId, tenantId, reasonCodes, warnings, output, producedEntry, reconciliation,
            providerInvoked, null, null);
    }

    /** Compatibility constructor: no provider failure classification ({@code null}: not a classified provider failure). */
    public ExecutionOutcome(
            Status status, String requestId, String tenantId, List<String> reasonCodes,
            List<PreExecutionBudgetDecision.Finding> warnings, ValidatedOutput output,
            ProducedEntry producedEntry, CostReconciliation reconciliation, boolean providerInvoked,
            ExecutionResult.FinishReason providerFinishReason) {
        this(status, requestId, tenantId, reasonCodes, warnings, output, producedEntry, reconciliation,
            providerInvoked, providerFinishReason, null);
    }

    /**
     * {@code true} only when a provider failure was classified {@code DEFINITELY_NOT_EXECUTED}: the
     * provider provably did not execute, <em>this call</em> wrote no ledger entry, and the same
     * {@code (tenant_id, request_id)} may be resubmitted. This is information for the caller, never an
     * automatic retry: nothing here retries.
     *
     * <p><b>True as of this call only.</b> Within one process a concurrent same-id
     * submission is rejected while this one is in flight (atomic reservation in {@code CentralExecutionLayer}),
     * so it cannot consume the id; another process or a later caller still can after this call returned, in
     * which case a resubmission is {@code REJECTED_DUPLICATE}. It is never a double execution by this path (nothing was written here),
     * and never an authorization to bypass admission. On this path {@link #providerInvoked()} is
     * {@code false} although the execution port was called: it means "the provider did not execute", not
     * "no call was attempted".
     */
    public boolean resubmittable() {
        return providerFailureClassification == ExecutionFailureException.Classification.DEFINITELY_NOT_EXECUTED;
    }

    /**
     * {@code true} when the provider may have executed but the outcome cannot be established. The request
     * id stays consumed (an unverified entry with no usage was recorded) so it is never blindly replayed;
     * usage and cost are unknown, never zero. A caller must verify out of band before any new execution.
     */
    public boolean outcomeUncertain() {
        return providerFailureClassification == ExecutionFailureException.Classification.OUTCOME_UNCERTAIN;
    }

    /**
     * {@code true} when the provider was invoked (it may have executed) but the ledger entry could not be
     * written ({@code ACCOUNTING_RECORD_FAILED}). No response is returned, no usage or cost is known (never
     * zero), and the id is consumed by a process-local tombstone, not by a ledger entry: do not resubmit it.
     * Reconcile with the provider out of band and use a new request id. A process restart clears the
     * tombstone and would silently re-admit the id; this is a documented limit, not a recovery path.
     */
    public boolean identityConsumedWithoutLedgerEntry() {
        return providerInvoked && reasonCodes.contains("ACCOUNTING_RECORD_FAILED");
    }

    /**
     * {@code true} only when the provider itself reported that generation stopped at the output-token
     * limit ({@link ExecutionResult.FinishReason#MAX_TOKENS}). This is the <em>provider's</em> report and
     * is distinct from {@link ValidatedOutput#truncated()}, which says EAIOC shortened the content. It is
     * evidence, not a policy: it does not change {@link #status()} (the corpus defines no rule that a
     * provider-truncated response is unusable) and a consumer decides what it means for its use.
     */
    public boolean providerOutputTruncated() {
        return providerFinishReason == ExecutionResult.FinishReason.MAX_TOKENS;
    }


    public enum Status {
        COMPLETED,
        /** The pre-execution gate (either phase) blocked; the provider was not invoked; no ledger entry. */
        BLOCKED_BY_POLICY_GATE,
        /** A ledger entry already exists for this (tenant, request); rejected before any work. */
        REJECTED_DUPLICATE,
        /** No execution port is configured; refused fail closed. */
        NO_PROVIDER,
        /**
         * The provider failed or timed out. Read {@code providerFailureClassification}: for
         * {@code DEFINITELY_NOT_EXECUTED} no entry was written and the id is resubmittable; otherwise an
         * unverified entry was recorded and the id is consumed (unless that record failed: then the id is
         * consumed without an entry, see {@link #identityConsumedWithoutLedgerEntry()}).
         */
        PROVIDER_FAILED,
        /** The provider output was refused by output controls; incurred cost was still recorded. */
        OUTPUT_REJECTED,
        /** A mandatory stage failed or could not be established; fail closed, no response. */
        FAILED_CLOSED
    }

    public ExecutionOutcome {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(requestId, "requestId");
        Objects.requireNonNull(tenantId, "tenantId");
        reasonCodes = List.copyOf(Objects.requireNonNull(reasonCodes, "reasonCodes"));
        warnings = List.copyOf(Objects.requireNonNull(warnings, "warnings"));
        if ((status == Status.COMPLETED) != (output != null)) {
            throw new IllegalArgumentException("output is present exactly when the status is COMPLETED");
        }
    }

    @Override
    public String toString() {
        return "ExecutionOutcome[status=" + status + ", requestId=" + requestId + ", tenantId=" + tenantId
            + ", reasonCodes=" + reasonCodes + ", warnings=" + warnings.size()
            + ", output=" + (output == null ? "none" : "<redacted>")
            + ", providerInvoked=" + providerInvoked + "]";
    }
}
