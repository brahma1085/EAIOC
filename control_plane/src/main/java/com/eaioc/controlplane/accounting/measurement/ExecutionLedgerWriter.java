package com.eaioc.controlplane.accounting.measurement;

import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import com.eaioc.controlplane.accounting.ledger.CostLedgerStore;
import com.eaioc.controlplane.accounting.ledger.DuplicateLedgerEntryException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * The <b>sanctioned execution-entry write path</b> and the <b>sanctioned existence check</b> for the
 * actual execution ledger entry of the P0 unoptimized path ({@code REM-P0.1.B-03},
 * {@code docs/execution-plan.md} §18.14.9, decision Q9).
 *
 * <p>It uses only {@link CostLedgerStore}'s existing public {@code write} and {@code read}; the
 * store, its uniqueness semantics ({@code (tenant_id, entry_id)}, append-only) and its Gate-P0.1
 * public-surface guard are unchanged, and no store-level {@code (tenant_id, request_id)} uniqueness
 * is added (that would be a contract decision).
 *
 * <ul>
 *   <li>{@link #write} requires the entry's {@code entry_id} to <em>equal</em>
 *       {@link ExecutionEntryIdentity#entryIdFor} of its own {@code (tenant_id, request_id)}. A
 *       non-conforming id is rejected with {@link ExecutionEntryIdMismatchException}; the immutable
 *       record is never silently rewritten. A second write for the same pair therefore collides with
 *       the first through the store's existing duplicate rejection, which leaves the first entry
 *       retrievable and unchanged.</li>
 *   <li>{@link #findExisting} reads that same identity through the store's tenant-scoped
 *       {@code read}, so a central layer can reject a resubmission <em>before any provider call</em>.</li>
 * </ul>
 *
 * <p><b>Disclosed limits (Definition of Done (5)).</b> (1) The path is <em>convention-enforced</em>:
 * {@code CostLedgerStore.write} stays public, so a direct write under another {@code entry_id} can
 * still create a second entry for one {@code (tenant_id, request_id)}, which count-all-then-verify
 * ({@code interfaces.md} §18) treats as invalidating the measurement; the production composition
 * ({@code REM-P0.6.C-01}) must use this path exclusively. (2) {@link #findExisting} is best-effort and
 * <em>not atomic</em>, and sees only entries written under the deterministic identity: under
 * concurrent resubmission two callers can both pass it and both reach the provider, and the second
 * {@link #write} is then rejected. That case is disposed of as follows: one structured WARNING line,
 * no savings claim, the first entry untouched, and the incurred-cost fact is not lost because the
 * caller records the second provider call in the {@link ExecutionMeasurementStore} (it appears there
 * as a further attempt, never as a second ledger entry). (3) In-memory and process-lifetime only:
 * durable uniqueness and multi-instance coordination are ADR-gated ({@code ADR-0001}, {@code ADR-0002},
 * {@code ADR-0006}). See {@code control_plane/accounting/measurement/ExecutionIdentityAndMeasurement.md}.
 *
 * <p><b>Observability.</b> The one duplicate-rejection WARNING follows {@code conventions.md} §17.2's
 * field shape and carries identifiers only, never request content. Its {@code event_type}
 * ({@code EXECUTION_ENTRY_DUPLICATE_REJECTED}) and {@code component_id} ({@code ACCOUNTING-LEDGER},
 * the ledger's own local id) are local choices: {@code interfaces.md} §23.2 defines no standard
 * duplicate event type and {@code conventions.md} §3.1 assigns this area no canonical component id.
 */
@Component
public class ExecutionLedgerWriter {

    private static final Logger LOG = LoggerFactory.getLogger(ExecutionLedgerWriter.class);

    private final CostLedgerStore store;

    public ExecutionLedgerWriter(CostLedgerStore store) {
        this.store = Objects.requireNonNull(store, "store must not be null");
    }

    /**
     * Writes the actual execution entry through the existing store.
     *
     * @throws ExecutionEntryIdMismatchException if {@code entry.entryId()} is not the deterministic
     *     execution identity of its {@code (tenant_id, request_id)}
     * @throws DuplicateLedgerEntryException if an entry with that identity already exists for the
     *     tenant (the first entry is left unchanged)
     */
    public void write(CostLedgerEntry entry) {
        Objects.requireNonNull(entry, "entry must not be null");
        String expectedEntryId = ExecutionEntryIdentity.entryIdFor(entry.tenantId(), entry.requestId());
        if (!expectedEntryId.equals(entry.entryId())) {
            throw new ExecutionEntryIdMismatchException(
                "entryId is not the deterministic execution identity of this entry's (tenantId, requestId);"
                    + " use ExecutionEntryIdentity.entryIdFor");
        }
        try {
            store.write(entry);
        } catch (DuplicateLedgerEntryException duplicate) {
            logDuplicateRejected(entry);
            throw duplicate;
        }
    }

    /**
     * The sanctioned existence check: returns the execution entry already written for
     * {@code (tenantId, requestId)}, scoped to {@code tenantId} (another tenant's entry is never
     * observable). Best-effort and not atomic — see the class documentation.
     *
     * @throws com.eaioc.controlplane.accounting.ledger.MissingTenantIdException if {@code tenantId}
     *     is null or blank
     * @throws IllegalArgumentException if {@code requestId} is null or blank
     */
    public Optional<CostLedgerEntry> findExisting(String tenantId, String requestId) {
        return store.read(tenantId, ExecutionEntryIdentity.entryIdFor(tenantId, requestId));
    }

    private static void logDuplicateRejected(CostLedgerEntry entry) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("rejected_write", "duplicate_execution_entry");
        fields.put("first_entry_unchanged", true);
        fields.put("savings_claim", "none");
        LOG.warn(
            "event_type=EXECUTION_ENTRY_DUPLICATE_REJECTED component_id=ACCOUNTING-LEDGER "
                + "message=\"duplicate execution ledger entry rejected; first entry unchanged\" "
                + "tenant_id={} request_id={} entry_id={} correlation_id={} span_id={} "
                + "parent_span_id=null fields={}",
            entry.tenantId(),
            entry.requestId(),
            entry.entryId(),
            entry.requestId(), // conventions.md §3.2: correlation_id defaults to request_id
            UUID.randomUUID(),
            fields);
    }
}
