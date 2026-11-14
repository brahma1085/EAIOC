package com.eaioc.controlplane.accounting.measurement;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Tenant-scoped, in-memory, process-lifetime store of {@link ExecutionMeasurementRecord}s
 * ({@code REM-P0.1.B-03} Deliverable (3)).
 *
 * <p><b>Tenant isolation.</b> The outer map key is {@code tenantId} — the first namespace component
 * (root {@code CLAUDE.md} rule 4, {@code conventions.md} §13.2). Every method takes {@code tenantId}
 * first and only ever reads inside that tenant's partition; there is no list-all and no method that
 * returns data without a caller-supplied tenant, so another tenant's record is never observable. The
 * same {@code requestId} under two tenants yields two independent records.
 *
 * <p><b>One record per logical execution, retries inside it.</b> {@link #recordAttempt} appends exactly
 * one attempt to the one record for {@code (tenantId, requestId)} (creating it on the first attempt),
 * atomically, numbering attempts {@code 1..N}. The store never reads or writes the ledger and never
 * interprets outcomes, so a retry can never create an extra ledger entry or an extra record.
 *
 * <p><b>Limits.</b> No eviction and no cap on attempts per execution (the same as
 * {@code CostLedgerStore}); process-lifetime only, so a restart loses all records and multi-instance
 * coordination is not addressed (ADR-gated).
 */
@Component
public class ExecutionMeasurementStore {

    private final ConcurrentHashMap<String, ConcurrentHashMap<String, ExecutionMeasurementRecord>> byTenant =
        new ConcurrentHashMap<>();

    /**
     * Records one provider attempt inside the one logical execution for {@code (tenantId, requestId)}.
     *
     * @return the immutable record <em>after</em> the attempt was appended
     * @throws com.eaioc.controlplane.accounting.ledger.MissingTenantIdException if {@code tenantId} is
     *     null or blank
     * @throws IllegalArgumentException if {@code requestId}, {@code outcome} or {@code measurements}
     *     are invalid; the store is left unchanged
     */
    public ExecutionMeasurementRecord recordAttempt(
            String tenantId,
            String requestId,
            MeasurementAttempt.Outcome outcome,
            Map<String, Measurement> measurements) {
        ExecutionEntryIdentity.requireIdentityPair(tenantId, requestId);
        ConcurrentHashMap<String, ExecutionMeasurementRecord> tenantRecords =
            byTenant.computeIfAbsent(tenantId, t -> new ConcurrentHashMap<>());
        // compute() is atomic per key: concurrent attempts for one execution get distinct numbers.
        // An exception thrown while building the attempt leaves the mapping unchanged.
        return tenantRecords.compute(requestId, (r, existing) -> {
            int next = existing == null ? 1 : existing.attemptCount() + 1;
            MeasurementAttempt attempt = new MeasurementAttempt(next, outcome, measurements);
            List<MeasurementAttempt> attempts =
                existing == null ? new ArrayList<>() : new ArrayList<>(existing.attempts());
            attempts.add(attempt);
            return new ExecutionMeasurementRecord(tenantId, requestId, attempts);
        });
    }

    /**
     * Returns the record for {@code (tenantId, requestId)}, scoped to {@code tenantId}. Empty both when
     * none exists and when one exists only under another tenant (indistinguishable from outside).
     */
    public Optional<ExecutionMeasurementRecord> find(String tenantId, String requestId) {
        ExecutionEntryIdentity.requireIdentityPair(tenantId, requestId);
        Map<String, ExecutionMeasurementRecord> tenantRecords = byTenant.get(tenantId);
        if (tenantRecords == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(tenantRecords.get(requestId));
    }
}
