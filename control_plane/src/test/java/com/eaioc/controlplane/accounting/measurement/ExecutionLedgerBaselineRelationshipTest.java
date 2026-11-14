package com.eaioc.controlplane.accounting.measurement;

import static com.eaioc.controlplane.accounting.measurement.MeasurementTestFixtures.entryWithId;
import static com.eaioc.controlplane.accounting.measurement.MeasurementTestFixtures.executionEntry;
import static com.eaioc.controlplane.accounting.measurement.MeasurementTestFixtures.request;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import com.eaioc.controlplane.accounting.ledger.CostLedgerStore;
import com.eaioc.controlplane.accounting.ledger.DuplicateLedgerEntryException;
import com.eaioc.controlplane.accounting.ledger.LedgerCostReporter;
import com.eaioc.controlplane.benchmarking.BaselineRunner;
import com.eaioc.controlplane.benchmarking.NoBaselineMeasurementException;
import com.eaioc.controlplane.evaluation.BaselineEvaluationRecord;
import org.junit.jupiter.api.Test;

/**
 * {@code REM-P0.1.B-03} Deliverable (4) and acceptance: "After one sanctioned write of a
 * {@code verified = true} entry, {@code LedgerCostReporter} and {@code BaselineRunner} still yield the
 * measurement", {@code BaselineRunner} "continues to read exactly one entry", and
 * {@code BaselineEvaluationRecord.source_entry_id} "is that entry's identity".
 *
 * <p>These tests only <em>exercise</em> {@code LedgerCostReporter} and {@code BaselineRunner}, which are
 * unchanged. They run no baseline of their own, build no counterfactual and never claim a live Path A
 * measurement; the entries are labelled test fixtures. The relationship between a counterfactual
 * baseline and an optimized run stays the deferred contract dependency of
 * {@code SOURCE-GAP-EXECPLAN-15}.
 */
class ExecutionLedgerBaselineRelationshipTest {

    private final CostLedgerStore store = new CostLedgerStore();
    private final ExecutionLedgerWriter writer = new ExecutionLedgerWriter(store);
    private final LedgerCostReporter reporter = new LedgerCostReporter(store);
    private final BaselineRunner runner = new BaselineRunner(reporter);

    @Test
    void afterOneSanctionedWriteOfAVerifiedEntry_reporterAndBaselineRunnerStillYieldTheMeasurement() {
        CostLedgerEntry entry = executionEntry("tenant-a", "request-1", true, 1000L);
        writer.write(entry);

        assertThat(reporter.getRequestCost("request-1", "tenant-a")).contains(entry);
        BaselineEvaluationRecord record = runner.runBaseline(request("tenant-a", "request-1"));

        assertThat(record.tenantId()).isEqualTo("tenant-a");
        assertThat(record.requestId()).isEqualTo("request-1");
        assertThat(record.baselineCost()).isEqualTo(entry.baselineCost());
    }

    @Test
    void sourceEntryId_isTheDeterministicIdentityOfTheSanctionedEntry() {
        writer.write(executionEntry("tenant-a", "request-1", true, 1000L));

        BaselineEvaluationRecord record = runner.runBaseline(request("tenant-a", "request-1"));

        assertThat(record.sourceEntryId()).isEqualTo(ExecutionEntryIdentity.entryIdFor("tenant-a", "request-1"));
        assertThat(record.sourceEntryId()).isEqualTo(writer.findExisting("tenant-a", "request-1").orElseThrow().entryId());
    }

    @Test
    void aRejectedDuplicate_leavesExactlyOneEntry_soTheBaselineStillReadsTheFirstUnchanged() {
        CostLedgerEntry first = executionEntry("tenant-a", "request-1", true, 1000L);
        writer.write(first);
        assertThatThrownBy(() -> writer.write(executionEntry("tenant-a", "request-1", true, 7777L)))
            .isInstanceOf(DuplicateLedgerEntryException.class);

        assertThat(reporter.getRequestCost("request-1", "tenant-a")).contains(first);
        BaselineEvaluationRecord record = runner.runBaseline(request("tenant-a", "request-1"));
        assertThat(record.sourceEntryId()).isEqualTo(first.entryId());
    }

    @Test
    void anUnverifiedEntry_writtenThroughTheSanctionedPath_yieldsNoMeasurement_neverAFabricatedOne() {
        writer.write(executionEntry("tenant-a", "request-1", false, 0L));

        assertThat(reporter.getRequestCost("request-1", "tenant-a")).isEmpty();
        assertThatThrownBy(() -> runner.runBaseline(request("tenant-a", "request-1")))
            .isInstanceOf(NoBaselineMeasurementException.class);
    }

    @Test
    void anotherTenantsBaseline_neverSeesTheEntry() {
        writer.write(executionEntry("tenant-a", "request-1", true, 1000L));

        assertThat(reporter.getRequestCost("request-1", "tenant-b")).isEmpty();
        assertThatThrownBy(() -> runner.runBaseline(request("tenant-b", "request-1")))
            .isInstanceOf(NoBaselineMeasurementException.class);
    }

    /**
     * CHARACTERIZATION of the disclosed residual (Definition of Done (5)) — not an endorsement and not
     * a behavior this unit adds: the sanctioned path is convention-enforced because
     * {@code CostLedgerStore.write} stays public. A direct write under a different {@code entry_id}
     * still creates a second entry for the same {@code (tenant_id, request_id)}, which
     * count-all-then-verify treats as invalidating the measurement. {@code REM-P0.6.C-01} must route
     * every execution-entry write through {@link ExecutionLedgerWriter}.
     */
    @Test
    void characterization_aDirectWriteUnderAnotherEntryId_invalidatesTheMeasurement_disclosedResidual() {
        writer.write(executionEntry("tenant-a", "request-1", true, 1000L));
        store.write(entryWithId("bypass-entry-id", "tenant-a", "request-1", true));

        assertThat(reporter.getRequestCost("request-1", "tenant-a")).isEmpty();
        assertThatThrownBy(() -> runner.runBaseline(request("tenant-a", "request-1")))
            .isInstanceOf(NoBaselineMeasurementException.class);
        // the sanctioned existence check still reports the first (deterministic) entry: it sees only
        // entries written under the deterministic identity, which is why it is best-effort
        assertThat(writer.findExisting("tenant-a", "request-1")).isPresent();
    }
}
