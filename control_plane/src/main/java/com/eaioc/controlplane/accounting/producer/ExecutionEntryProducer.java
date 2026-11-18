package com.eaioc.controlplane.accounting.producer;

import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementRecord;
import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementStore;
import com.eaioc.controlplane.accounting.measurement.Measurement;
import com.eaioc.controlplane.accounting.measurement.MeasurementAttempt;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The <b>honest canonical measurement producer</b> ({@code REM-P0.1.B-04}, {@code docs/execution-plan.md}
 * §18.14.9; decisions Q3, Q10, Q11): turns one execution's real provider usage, local measurements and
 * configured pricing into an actual-cost computation and a ledger entry that is {@code verified = false}
 * unless every required member is genuinely evidenced, writes it <b>only</b> through the sanctioned
 * {@link ExecutionLedgerWriter}, and keeps provenance in the {@link ExecutionMeasurementStore} record.
 *
 * <p><b>Order (Architect pre-flight condition C2/C3).</b> (1) validate and resolve, entirely pure: the
 * members, the {@link CostLedgerEntry}, the measurement map and a dry validation of the attempt — invalid
 * evidence throws here with <b>no side effects</b>; (2) record the one attempt in the measurement store
 * (the provider call happened, so its usage is never lost, even if the write is then rejected); (3) if a
 * verified entry was demanded and is not fully evidenced, throw {@link UnevidencedMemberException} and
 * write nothing; (4) write through {@link ExecutionLedgerWriter#write}. A duplicate resubmission of the
 * same {@code (tenant_id, request_id)} is rejected by the writer's existing duplicate rejection and the
 * exception propagates (Q9: reject; the same-result alternative stays undecided, not implemented here).
 *
 * <p><b>Limits, disclosed.</b> The producer is a plain class: it creates no composition root and no
 * {@code @Component} ({@code REM-P0.6.C-01}, {@code SOURCE-GAP-EXECPLAN-40}). The prior-attempt read and
 * the later write are not atomic (the {@code REM-P0.1.B-03} limitation: in-memory, best-effort, caller-
 * asserted provenance). It logs nothing (a disclosed limitation). It decides nothing under the
 * applicability or attainability items of {@code REM-P0.2.B-03}, opens no Path A capture and asserts no
 * savings.
 */
public final class ExecutionEntryProducer {

    private final ExecutionLedgerWriter writer;
    private final ExecutionMeasurementStore store;

    public ExecutionEntryProducer(ExecutionLedgerWriter writer, ExecutionMeasurementStore store) {
        this.writer = Objects.requireNonNull(writer, "writer");
        this.store = Objects.requireNonNull(store, "store");
    }

    /**
     * Produces, records and writes the one ledger entry of this execution.
     *
     * @throws IllegalArgumentException if the evidence is invalid (nothing was recorded or written)
     * @throws UnevidencedMemberException if a verified entry was demanded and is not fully evidenced
     *     (the attempt is recorded; nothing is written)
     * @throws com.eaioc.controlplane.accounting.ledger.DuplicateLedgerEntryException if an entry for this
     *     {@code (tenant_id, request_id)} already exists (the attempt is recorded; the first entry is
     *     unchanged)
     */
    public ProducedEntry produce(ExecutionEvidence evidence) {
        Objects.requireNonNull(evidence, "evidence");
        String tenantId = evidence.request().tenantId();
        String requestId = evidence.request().requestId();

        // ---- (1) pure: nothing below this line until (2) has a side effect ----
        int priorAttempts = store.find(tenantId, requestId).map(ExecutionMeasurementRecord::attemptCount).orElse(0);
        EnumMap<LedgerMember, ResolvedMember> resolved = MemberResolver.resolve(evidence, priorAttempts);
        CostLedgerEntry entry = EntryAssembler.assemble(evidence, resolved);
        Map<String, Measurement> measurements = EntryAssembler.measurementMap(evidence, resolved);
        MeasurementAttempt.Outcome outcome = outcome(evidence.result());
        new MeasurementAttempt(1, outcome, measurements); // dry validation: rejects invalid evidence, no state

        // ---- (2) record the attempt: the provider call happened ----
        ExecutionMeasurementRecord record = store.recordAttempt(tenantId, requestId, outcome, measurements);

        // ---- (3) a demanded verified entry must be fully evidenced; nothing is written otherwise ----
        if (evidence.requiresVerified() && !entry.verified()) {
            throw new UnevidencedMemberException(EntryAssembler.unevidenced(resolved));
        }

        // ---- (4) the sanctioned write path only; a duplicate propagates ----
        writer.write(entry);

        Map<String, Measurement.Provenance> provenance = new LinkedHashMap<>();
        List<String> unmeasured = new ArrayList<>();
        for (LedgerMember m : LedgerMember.values()) {
            Measurement.Provenance p = resolved.get(m).provenance();
            provenance.put(m.path(), p);
            if (p == Measurement.Provenance.NOT_MEASURED) {
                unmeasured.add(m.path());
            }
        }
        return new ProducedEntry(entry, record, provenance, unmeasured);
    }

    /** A returned result with finish reason {@code ERROR} is a failed attempt, but its usage is still measured. */
    private static MeasurementAttempt.Outcome outcome(ExecutionResult result) {
        return result != null && result.finishReason() != ExecutionResult.FinishReason.ERROR
            ? MeasurementAttempt.Outcome.SUCCEEDED : MeasurementAttempt.Outcome.FAILED;
    }
}
