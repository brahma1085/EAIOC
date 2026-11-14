package com.eaioc.controlplane.accounting.measurement;

import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.core.schemas.LatencyRequirements;
import com.eaioc.controlplane.core.schemas.QualityRequirements;
import com.eaioc.controlplane.core.schemas.RequestType;
import com.eaioc.controlplane.core.schemas.SecurityClassification;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

/**
 * <b>TEST FIXTURE — not a real measurement.</b> Every {@link CostLedgerEntry} built here is a
 * clearly-labelled, illustrative stand-in for tests of {@code REM-P0.1.B-03}; no live provider
 * measurement exists or is claimed. Lives only under {@code src/test/java}; no {@code src/main} code
 * constructs a {@code verified = true} entry. Group values are arbitrary but plausible and mirror the
 * existing fixtures of {@code accounting.ledger} / {@code benchmarking}, which are package-private in
 * their own packages.
 */
final class MeasurementTestFixtures {

    static final String SECRET = "SECRET-CONTENT-7c1e44";

    private static final CostLedgerEntry.Input INPUT =
        new CostLedgerEntry.Input(1200L, 1150L, 0L, 900L, 300L, 100L, 50L, 0L, 200L, 800L);
    private static final CostLedgerEntry.Output OUTPUT = new CostLedgerEntry.Output(220L, 200L, 20L, 0L);
    private static final CostLedgerEntry.Cache CACHE = new CostLedgerEntry.Cache(1L, 0L, 1L, 1L, 1L, 400L, 200L);
    private static final CostLedgerEntry.Model MODEL =
        new CostLedgerEntry.Model("model-x", "model-y", "route-default", false, "medium", 0L);
    private static final CostLedgerEntry.Tools TOOLS = new CostLedgerEntry.Tools(2L, 1L, 150L, 50L, 0L);
    private static final CostLedgerEntry.Workflow WORKFLOW = new CostLedgerEntry.Workflow(3L, 3L, 0L, 0L, 0L);
    private static final CostLedgerEntry.Cost COST =
        new CostLedgerEntry.Cost(0.04, 0.01, 0.002, 0.0, 0.0, 0.052, 0.06, 0.008, 13.3);
    private static final CostLedgerEntry.Performance PERFORMANCE =
        new CostLedgerEntry.Performance(900L, 250L, 700L, 0L, 5L, 40L);
    private static final CostLedgerEntry.Quality QUALITY =
        new CostLedgerEntry.Quality(0.95, 0.9, true, 0.97, 0.92, true);

    private MeasurementTestFixtures() {
    }

    /** TEST FIXTURE: an entry written under the deterministic execution identity of its own pair. */
    static CostLedgerEntry executionEntry(String tenantId, String requestId, boolean verified, long actualInputTokens) {
        return entry(ExecutionEntryIdentity.entryIdFor(tenantId, requestId), tenantId, requestId, verified,
            actualInputTokens, "task-1");
    }

    /** TEST FIXTURE: as {@link #executionEntry} but carrying {@link #SECRET} in free-text fields. */
    static CostLedgerEntry executionEntryWithSecretContent(String tenantId, String requestId) {
        return entry(ExecutionEntryIdentity.entryIdFor(tenantId, requestId), tenantId, requestId, true, 1000L, SECRET);
    }

    /** TEST FIXTURE: an entry under an arbitrary (possibly non-conforming) {@code entryId}. */
    static CostLedgerEntry entryWithId(String entryId, String tenantId, String requestId, boolean verified) {
        return entry(entryId, tenantId, requestId, verified, 1000L, "task-1");
    }

    private static CostLedgerEntry entry(
            String entryId, String tenantId, String requestId, boolean verified, long actualInputTokens, String taskId) {
        return new CostLedgerEntry(
            entryId, requestId, tenantId, "org-1", null, null, taskId,
            Instant.parse("2026-11-14T00:00:00Z"),
            1000L, 200L, actualInputTokens, 200L, 0L, 0L, 0L, 0L, 0L,
            0.05, 0.05, 0.0, 0.0, 0.0, 0.0, 0.0,
            Map.of(),
            "USD", "v1", "model-x", "provider-x",
            INPUT, OUTPUT, CACHE, MODEL, TOOLS, WORKFLOW, COST, PERFORMANCE, QUALITY,
            verified);
    }

    /** TEST FIXTURE: a minimal, valid request carrying the given identity pair. */
    static ControlPlaneRequest request(String tenantId, String requestId) {
        return new ControlPlaneRequest(
            "1.0.0", requestId, "corr-1", tenantId, "org-1",
            "app-1", null, null, null, "task-1", null, 0,
            RequestType.GENERIC_LLM,
            "hello", null, null, null,
            new QualityRequirements(0.9, QualityRequirements.QualityTier.STANDARD, false, true),
            new LatencyRequirements(2000, 500, true),
            null,
            new SecurityClassification(SecurityClassification.Level.INTERNAL, false, null, null),
            null, null,
            false,
            Map.of(), Instant.parse("2026-11-14T00:00:00Z"), null);
    }

    /** TEST FIXTURE: an observed token count for an attempt. */
    static Map<String, Measurement> tokens(long input, long output) {
        return Map.of(
            "input_tokens", Measurement.measured(BigDecimal.valueOf(input), "tokens"),
            "output_tokens", Measurement.measured(BigDecimal.valueOf(output), "tokens"));
    }
}
