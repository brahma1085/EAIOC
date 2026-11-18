package com.eaioc.controlplane.accounting.producer;

import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementRecord;
import com.eaioc.controlplane.accounting.measurement.Measurement.Provenance;
import java.util.List;
import java.util.Map;

/**
 * The outcome of one successful {@link ExecutionEntryProducer#produce}: the entry that was written, the
 * measurement-record snapshot after the attempt was recorded, and the provenance of every ledger member.
 *
 * <p><b>Where provenance lives.</b> The measurement record holds the 54 numeric/boolean canonical members
 * and three retained members (57 of its 64-measurement cap). The four string-valued members and the other
 * 13 retained measurement-bearing members cannot be held there (a measurement needs a number, and 74
 * exceeds the cap), so their provenance is carried here, in {@link #fieldProvenance()}, which covers all
 * 74 members.
 */
public final class ProducedEntry {

    private final CostLedgerEntry entry;
    private final ExecutionMeasurementRecord record;
    private final Map<String, Provenance> fieldProvenance;
    private final List<String> unmeasuredMembers;

    ProducedEntry(
            CostLedgerEntry entry, ExecutionMeasurementRecord record,
            Map<String, Provenance> fieldProvenance, List<String> unmeasuredMembers) {
        this.entry = entry;
        this.record = record;
        this.fieldProvenance = Map.copyOf(fieldProvenance);
        this.unmeasuredMembers = List.copyOf(unmeasuredMembers);
    }

    /** The entry written through the sanctioned write path. */
    public CostLedgerEntry entry() {
        return entry;
    }

    /** The one record for this execution, as it stood after this attempt was appended. */
    public ExecutionMeasurementRecord measurementRecord() {
        return record;
    }

    /** Provenance of every ledger member, keyed by member path (58 canonical + 16 retained). */
    public Map<String, Provenance> fieldProvenance() {
        return fieldProvenance;
    }

    /** Member paths whose provenance is {@code NOT_MEASURED}. */
    public List<String> unmeasuredMembers() {
        return unmeasuredMembers;
    }
}
