package com.eaioc.controlplane.accounting.measurement;

import java.util.List;
import java.util.Objects;

/**
 * The in-process <b>execution measurement record</b> of one logical execution
 * ({@code REM-P0.1.B-03} Deliverable (3), decisions Q9/Q11): the values observed or computed for the
 * execution, each with its provenance class, and the ordered provider attempts made inside it.
 *
 * <p><b>Non-canonical and in-memory only.</b> It is not a {@code CostLedgerEntry}, adds no canonical
 * ledger field and changes no persistence contract (Q11): pricing provenance reaches the ledger only
 * through the existing approved fields ({@code pricing_version}, {@code currency}, {@code model_id},
 * {@code provider_id}). It lives for the process lifetime only (durable storage stays ADR-gated:
 * {@code ADR-0001}/{@code ADR-0002}). It is tenant-only ({@code organization_id} co-scoping,
 * {@code SOURCE-GAP-EXECPLAN-46}, is not addressed). It is not execution truth owned by the
 * Execution State Manager and not the Reconciliation Engine ({@code docs/execution-plan.md}
 * §18.14.9, common constraint 4). Its shape may be revised by {@code REM-P0.1.B-04}, which will consume
 * it to build an honest ledger entry.
 *
 * <p><b>Retries.</b> A retry is a further {@link MeasurementAttempt} inside this one record — never an
 * extra ledger entry. A concurrent <em>duplicate</em> submission also appears here only as a further
 * attempt (this record cannot tell a retry from a duplicate); callers must not describe it as a retry.
 *
 * <p>Immutable; {@link ExecutionMeasurementStore} hands out snapshots. {@code tenantId} is the first
 * component. The ledger identity of the execution is {@link #entryId()}.
 */
public record ExecutionMeasurementRecord(String tenantId, String requestId, List<MeasurementAttempt> attempts) {

    public ExecutionMeasurementRecord {
        ExecutionEntryIdentity.requireIdentityPair(tenantId, requestId);
        Objects.requireNonNull(attempts, "attempts must not be null");
        attempts = List.copyOf(attempts);
        if (attempts.isEmpty()) {
            throw new IllegalArgumentException("a record holds at least one attempt");
        }
        for (int i = 0; i < attempts.size(); i++) {
            if (attempts.get(i).attemptNumber() != i + 1) {
                throw new IllegalArgumentException("attempts must be numbered 1..N in order");
            }
        }
    }

    /** The deterministic ledger identity this execution's one entry is written under. */
    public String entryId() {
        return ExecutionEntryIdentity.entryIdFor(tenantId, requestId);
    }

    /** The number of provider attempts recorded inside this one execution. */
    public int attemptCount() {
        return attempts.size();
    }
}
