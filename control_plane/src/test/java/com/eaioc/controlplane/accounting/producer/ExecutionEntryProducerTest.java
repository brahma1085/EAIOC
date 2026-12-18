package com.eaioc.controlplane.accounting.producer;

import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.TS;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.evidence;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.foundPricing;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.fullyEvidenced;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.fullyReportedResult;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.maximallyFavourableReal;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.request;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.result;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import com.eaioc.controlplane.accounting.ledger.CostLedgerStore;
import com.eaioc.controlplane.accounting.ledger.DuplicateLedgerEntryException;
import com.eaioc.controlplane.accounting.ledger.LedgerCostReporter;
import com.eaioc.controlplane.accounting.measurement.ExecutionEntryIdentity;
import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementRecord;
import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementStore;
import com.eaioc.controlplane.accounting.measurement.Measurement;
import com.eaioc.controlplane.accounting.measurement.Measurement.Provenance;
import com.eaioc.controlplane.accounting.measurement.MeasurementAttempt;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionResult.FinishReason;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.eaioc.controlplane.providers.profiles.PricingResolution;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * {@code REM-P0.1.B-04} end to end, against the <b>real</b> ledger store, sanctioned writer and
 * measurement store (no mocks): entries produced from real P0 inputs are {@code verified = false} and the
 * matrix says why; a fully evidenced fixture is the only {@code verified = true} path; placeholders are
 * never counted as measurements; estimates and actuals stay distinguishable; missing pricing or usage
 * yields not-measured cost, not zero; tenants stay isolated; a duplicate is rejected and the attempt is
 * still recorded.
 */
class ExecutionEntryProducerTest {

    private final CostLedgerStore ledger = new CostLedgerStore();
    private final ExecutionLedgerWriter writer = new ExecutionLedgerWriter(ledger);
    private final ExecutionMeasurementStore measurements = new ExecutionMeasurementStore();
    private final ExecutionEntryProducer producer = new ExecutionEntryProducer(writer, measurements);

    private static Measurement recorded(ProducedEntry p, String path) {
        return p.measurementRecord().attempts().get(p.measurementRecord().attemptCount() - 1).measurements().get(path);
    }

    // ----- real inputs -> verified = false ------------------------------------------------------

    @Test
    void realInputs_produceAnUnverifiedEntry_writtenOnlyThroughTheSanctionedPath() {
        ProducedEntry p = producer.produce(maximallyFavourableReal("tenant-a", "r1"));
        CostLedgerEntry e = p.entry();

        assertThat(e.verified()).as("real P0 inputs can never be verified").isFalse();
        assertThat(e.entryId()).isEqualTo(ExecutionEntryIdentity.entryIdFor("tenant-a", "r1"));
        assertThat(ledger.read("tenant-a", e.entryId())).contains(e);
        assertThat(e.timestamp()).isEqualTo(TS);
        // measured and derived values are present
        assertThat(e.actualInputTokens()).isEqualTo(1000L);
        assertThat(e.actualOutputTokens()).isEqualTo(200L);
        assertThat(e.actualCost()).isEqualTo(0.8);
        assertThat(e.cost().input()).isEqualTo(0.5);
        assertThat(e.cost().output()).isEqualTo(0.3);
        assertThat(e.cost().cache()).isZero();
        assertThat(e.model().selected()).isEqualTo("model-x");
        assertThat(e.model().reasoningTokens()).isEqualTo(0L); // reported as zero: a measured zero
        assertThat(e.performance().modelLatencyMs()).isEqualTo(321L);
        assertThat(e.performance().ttftMs()).isEqualTo(120L);
        assertThat(e.performance().e2eLatencyMs()).isEqualTo(450L);
        // attribution only through existing approved fields; currency is the pricing's, never an assumed USD
        assertThat(e.currency()).isEqualTo("EUR");
        assertThat(e.pricingVersion()).isEqualTo("v1");
        assertThat(e.modelId()).isEqualTo("model-x");
        assertThat(e.providerId()).isEqualTo("provider-x");
        assertThat(e.savingsByStage()).isEmpty();
        // HD-4: the unavailable where-available member is null, never zero
        assertThat(e.cost().tool()).isNull();
    }

    @Test
    void theMatrixsReasons_showUpAsNotMeasuredProvenance_notOnlyAsPlaceholders() {
        ProducedEntry p = producer.produce(maximallyFavourableReal("tenant-a", "r1"));

        for (String path : List.of("quality.correctness_score", "quality.relevance_score",
                "quality.semantic_preservation", "quality.user_task_score", "quality.schema_compliance",
                "quality.safety_validation", "cost.baseline_estimated", "cost.net_savings", "cost.savings_pct",
                "cost.total_optimized", "retained.baseline_cost", "retained.net_savings", "workflow.retries",
                "cache.reads", "cache.writes", "tools.calls_attempted", "model.routing_decision")) {
            assertThat(p.fieldProvenance().get(path)).as(path).isEqualTo(Provenance.NOT_MEASURED);
            assertThat(p.unmeasuredMembers()).contains(path);
        }
        assertThat(p.fieldProvenance()).hasSize(74);
        // the placeholders sit only inside the unverified entry and are not counted as measured
        assertThat(p.entry().quality().correctnessScore()).isZero();
        assertThat(p.entry().baselineCost()).isZero();
        assertThat(p.entry().verified()).isFalse();
    }

    @Test
    void theProvenance_isPreservedInTheMeasurementRecord_57Members_oneAttempt() {
        ProducedEntry p = producer.produce(maximallyFavourableReal("tenant-a", "r1"));

        ExecutionMeasurementRecord record = p.measurementRecord();
        assertThat(record.attemptCount()).isEqualTo(1);
        assertThat(record.attempts().get(0).outcome()).isEqualTo(MeasurementAttempt.Outcome.SUCCEEDED);
        assertThat(record.attempts().get(0).measurements()).hasSize(57);
        assertThat(recorded(p, "performance.e2e_latency_ms").provenance()).isEqualTo(Provenance.DIRECTLY_MEASURED);
        assertThat(recorded(p, "performance.e2e_latency_ms").value()).isEqualByComparingTo("450");
        assertThat(recorded(p, "cost.input").provenance()).isEqualTo(Provenance.DERIVED);
        assertThat(recorded(p, "cost.input").unit()).isEqualTo("EUR");
        assertThat(recorded(p, "cost.input").derivedFrom()).containsExactly("usage.input_tokens", "pricing.input_rate");
        assertThat(recorded(p, "quality.correctness_score").provenance()).isEqualTo(Provenance.NOT_MEASURED);
        assertThat(recorded(p, "quality.correctness_score").value()).as("not measured holds no value").isNull();
        // the four string members and 13 retained members are NOT in the numeric record, only in ProducedEntry
        assertThat(record.attempts().get(0).measurements()).doesNotContainKeys(
            "model.selected", "model.candidate", "model.routing_decision", "model.reasoning_budget",
            "retained.baseline_cost");
    }

    @Test
    void estimatesAndActuals_areDistinguishable_andAnEstimateIsNeverWrittenIntoALedgerField() {
        ProducedEntry p = producer.produce(maximallyFavourableReal("tenant-a", "r1"));

        assertThat(recorded(p, "input.raw_input").provenance()).isEqualTo(Provenance.ESTIMATED);
        assertThat(recorded(p, "input.raw_input").value()).isEqualByComparingTo("900");
        assertThat(p.fieldProvenance().get("input.raw_input")).isEqualTo(Provenance.ESTIMATED);
        // ...yet the ledger field holds the DB-1 placeholder, not the estimate
        assertThat(p.entry().input().rawInput()).isZero();
        assertThat(p.entry().input().sanitized()).isZero();
        assertThat(p.entry().output().rawOutput()).isZero();
        assertThat(p.entry().output().optimizedOutput()).isZero();
        // actual cost fields are derived from provider usage and configured pricing only
        assertThat(p.fieldProvenance().get("retained.actual_cost")).isEqualTo(Provenance.DERIVED);
        assertThat(p.fieldProvenance().get("cost.input")).isEqualTo(Provenance.DERIVED);
    }

    @Test
    void groupsWithNoSourceInP0_holdExactlyTheDb1Placeholders_andTheEntryIsUnverified() {
        ProducedEntry p = producer.produce(maximallyFavourableReal("tenant-a", "r1"));

        // untouched groups hold exactly the DB-1 placeholders of the recovery-path factory
        CostLedgerEntry fallback = CostLedgerEntry.unverifiedFallback("e", "r", "tenant-a", "org-1", "task-1", TS);
        assertThat(p.entry().tools()).isEqualTo(fallback.tools());
        assertThat(p.entry().workflow()).isEqualTo(fallback.workflow());
        assertThat(p.entry().cache()).isEqualTo(fallback.cache());
        assertThat(p.entry().quality()).isEqualTo(fallback.quality());
        assertThat(p.unmeasuredMembers()).isNotEmpty();
        assertThat(p.entry().verified()).isFalse();
    }

    // ----- failure paths ------------------------------------------------------------------------

    @Test
    void missingPricing_yieldsNotMeasuredCost_notZeroCost_andUnverified() {
        ProducedEntry p = producer.produce(evidence(request("tenant-a", "r1"), fullyReportedResult("r1"),
            PricingResolution.notFound(), com.eaioc.controlplane.accounting.producer.LocalMeasurements.none()));

        assertThat(p.entry().verified()).isFalse();
        assertThat(p.entry().currency()).isEqualTo("unknown"); // never an assumed USD
        assertThat(p.entry().pricingVersion()).isEqualTo("unknown");
        for (String path : List.of("cost.input", "cost.output", "cost.cache", "retained.actual_cost")) {
            assertThat(p.fieldProvenance().get(path)).as(path).isEqualTo(Provenance.NOT_MEASURED);
        }
        assertThat(recorded(p, "cost.input").provenance()).isEqualTo(Provenance.NOT_MEASURED);
        assertThat(recorded(p, "cost.input").unit()).isEqualTo("money");
        assertThat(p.entry().actualInputTokens()).isEqualTo(1000L); // usage is still measured
        assertThat(ledger.read("tenant-a", p.entry().entryId())).isPresent();
    }

    @Test
    void missingUsage_noResultObtained_recordsAFailedAttempt_andNotMeasuredUsage() {
        ProducedEntry p = producer.produce(evidence(request("tenant-a", "r1"), null, foundPricing(),
            LocalMeasurements.none()));

        assertThat(p.entry().verified()).isFalse();
        assertThat(p.measurementRecord().attempts().get(0).outcome()).isEqualTo(MeasurementAttempt.Outcome.FAILED);
        assertThat(p.fieldProvenance().get("retained.actual_input_tokens")).isEqualTo(Provenance.NOT_MEASURED);
        assertThat(p.fieldProvenance().get("model.selected")).isEqualTo(Provenance.NOT_MEASURED);
        assertThat(p.entry().actualInputTokens()).isZero(); // DB-1 placeholder inside the unverified entry
        assertThat(p.entry().model().selected()).isEqualTo("unknown");
        assertThat(p.entry().modelId()).isEqualTo("model-x"); // the requested model, as attribution only
        assertThat(ledger.read("tenant-a", p.entry().entryId())).isPresent();
    }

    @Test
    void nullUsageMembers_stayNotMeasured_neverZero() {
        ExecutionResult res = result("r1", new ExecutionUsage(1000L, 200L, null, null), null, null, null);

        ProducedEntry p = producer.produce(evidence(request("tenant-a", "r1"), res, foundPricing(),
            LocalMeasurements.none()));

        for (String path : List.of("input.cached_input", "input.uncached_input", "model.reasoning_tokens",
                "performance.ttft_ms", "cost.input", "cost.cache", "retained.actual_cost")) {
            assertThat(p.fieldProvenance().get(path)).as(path).isEqualTo(Provenance.NOT_MEASURED);
        }
        assertThat(p.entry().model().reasoningTokens()).as("HD-4 null, not zero").isNull();
        assertThat(p.entry().performance().ttftMs()).isZero(); // placeholder; provenance says not measured
        assertThat(p.entry().verified()).isFalse();
    }

    @Test
    void aFinishReasonOfError_isRecordedAsAFailedAttempt_butItsUsageIsStillMeasured() {
        ExecutionResult res = new ExecutionResult("r1", "provider-x", "model-x", "partial", FinishReason.ERROR,
            new ExecutionUsage(50L, 2L, 0L, 0L), 40L, null, 0L, 0L);

        ProducedEntry p = producer.produce(evidence(request("tenant-a", "r1"), res, foundPricing(),
            LocalMeasurements.none()));

        assertThat(p.measurementRecord().attempts().get(0).outcome()).isEqualTo(MeasurementAttempt.Outcome.FAILED);
        assertThat(p.entry().actualInputTokens()).isEqualTo(50L);
        assertThat(p.fieldProvenance().get("cost.input")).isEqualTo(Provenance.DERIVED);
    }

    @Test
    void aResultForAnotherRequest_isRejectedBeforeAnythingIsRecordedOrWritten() {
        assertThatThrownBy(() -> evidence(request("tenant-a", "r1"), fullyReportedResult("OTHER"), foundPricing(),
            LocalMeasurements.none())).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("request_id");
        assertThat(measurements.find("tenant-a", "r1")).isEmpty();
    }

    @Test
    void identityInputs_areValidated() {
        assertThatThrownBy(() -> ExecutionEvidence.of(request("t", "r"), " ", "task", null, null, TS, null,
            foundPricing(), null)).hasMessageContaining("organizationId");
        assertThatThrownBy(() -> ExecutionEvidence.of(request("t", "r"), "org", "", null, null, TS, null,
            foundPricing(), null)).hasMessageContaining("taskId");
        assertThatThrownBy(() -> ExecutionEvidence.of(request("t", "r"), "org", "task", null, null, null, null,
            foundPricing(), null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> ExecutionEvidence.of(request("t", "r"), "org", "task", null, null, TS, null,
            null, null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ExecutionEntryProducer(null, measurements)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> producer.produce(null)).isInstanceOf(NullPointerException.class);
        // a null local-measurements argument means none supplied
        assertThat(ExecutionEvidence.of(request("t", "r"), "org", "task", null, null, TS, null, foundPricing(), null)
            .toString()).contains("requestId=r").doesNotContain("synthetic prompt");
    }

    // ----- duplicate, attempts, tenants ---------------------------------------------------------

    @Test
    void aDuplicateResubmission_isRejected_theFirstEntryIsUnchanged_andTheAttemptIsStillRecorded() {
        ProducedEntry first = producer.produce(maximallyFavourableReal("tenant-a", "r1"));

        assertThatThrownBy(() -> producer.produce(maximallyFavourableReal("tenant-a", "r1")))
            .isInstanceOf(DuplicateLedgerEntryException.class);

        assertThat(ledger.read("tenant-a", first.entry().entryId())).contains(first.entry()); // first unchanged
        ExecutionMeasurementRecord record = measurements.find("tenant-a", "r1").orElseThrow();
        assertThat(record.attemptCount()).as("the second provider call is not lost").isEqualTo(2);
        // earlier usage is not in the second evidence, so execution totals are not measured there
        Measurement secondActualInput = record.attempts().get(1).measurements().get("retained.actual_input_tokens");
        assertThat(secondActualInput.provenance()).isEqualTo(Provenance.NOT_MEASURED);
        assertThat(record.attempts().get(1).measurements().get("cost.input").provenance())
            .isEqualTo(Provenance.NOT_MEASURED);
    }

    @Test
    void theSameRequestIdUnderTwoTenants_staysTwoIndependentEntriesAndRecords() {
        ProducedEntry a = producer.produce(maximallyFavourableReal("tenant-a", "shared"));
        ProducedEntry b = producer.produce(maximallyFavourableReal("tenant-b", "shared"));

        assertThat(a.entry().tenantId()).isEqualTo("tenant-a");
        assertThat(b.entry().tenantId()).isEqualTo("tenant-b");
        assertThat(ledger.read("tenant-a", a.entry().entryId())).contains(a.entry());
        assertThat(ledger.read("tenant-b", b.entry().entryId())).contains(b.entry());
        assertThat(ledger.read("tenant-b", a.entry().entryId())).as("cross-tenant read returns nothing").isEmpty();
        assertThat(measurements.find("tenant-a", "shared").orElseThrow().attemptCount()).isEqualTo(1);
        assertThat(measurements.find("tenant-b", "shared").orElseThrow().attemptCount()).isEqualTo(1);
    }

    // ----- the verified = true path (a labelled src/test fixture only) --------------------------

    @Test
    void aFullyEvidencedFixture_isTheOnlyVerifiedEntry_andItIsWrittenAndConsumable() {
        ProducedEntry p = producer.produce(fullyEvidenced("tenant-a", "r1", null));

        assertThat(p.entry().verified()).isTrue();
        assertThat(ledger.read("tenant-a", p.entry().entryId())).contains(p.entry());
        assertThat(new LedgerCostReporter(ledger).getRequestCost("r1", "tenant-a")).contains(p.entry());
        // every non-nullable member is evidenced; only the unavailable HD-4 members are not
        for (Map.Entry<String, Provenance> e : p.fieldProvenance().entrySet()) {
            if (e.getKey().equals("cost.tool")) {
                assertThat(e.getValue()).isEqualTo(Provenance.NOT_MEASURED);
                assertThat(p.entry().cost().tool()).isNull();
            } else {
                assertThat(e.getValue()).as(e.getKey()).isIn(Provenance.DIRECTLY_MEASURED, Provenance.DERIVED);
            }
        }
        assertThat(p.entry().quality().correctnessScore()).isEqualTo(0.5); // the fixture's asserted evidence
    }

    @Test
    void withOneMemberUnevidenced_theFixtureIsUnverified_andRequireVerifiedRejectsExactlyThatMember() {
        ProducedEntry unverified = producer.produce(fullyEvidenced("tenant-a", "r1", "quality.safety_validation"));
        assertThat(unverified.entry().verified()).isFalse();
        assertThat(unverified.unmeasuredMembers()).contains("quality.safety_validation");

        assertThatThrownBy(() -> producer.produce(
                fullyEvidenced("tenant-a", "r2", "quality.safety_validation").requiringVerified()))
            .isInstanceOf(UnevidencedMemberException.class)
            .satisfies(t -> assertThat(((UnevidencedMemberException) t).members())
                .containsExactly("quality.safety_validation"));
        assertThat(ledger.read("tenant-a", ExecutionEntryIdentity.entryIdFor("tenant-a", "r2")))
            .as("nothing is written when a verified entry is demanded and not evidenced").isEmpty();
        assertThat(measurements.find("tenant-a", "r2")).as("the provider attempt is still recorded").isPresent();
    }

    @Test
    void requireVerified_withRealInputs_isRejected_nothingWritten_theAttemptIsRecorded() {
        assertThatThrownBy(() -> producer.produce(maximallyFavourableReal("tenant-a", "r1").requiringVerified()))
            .isInstanceOf(UnevidencedMemberException.class)
            .satisfies(t -> {
                List<String> members = ((UnevidencedMemberException) t).members();
                assertThat(members).contains("quality.correctness_score", "cost.total_optimized", "retained.baseline_cost");
                assertThat(members).doesNotContain("cost.tool", "model.reasoning_tokens"); // HD-4 nullables
                assertThat(t.getMessage()).doesNotContain("synthetic prompt");
            });
        assertThat(ledger.read("tenant-a", ExecutionEntryIdentity.entryIdFor("tenant-a", "r1"))).isEmpty();
        assertThat(measurements.find("tenant-a", "r1").orElseThrow().attemptCount()).isEqualTo(1);
    }

    @Test
    void invalidEvidence_isRejectedWithNoSideEffects() {
        ExecutionEvidence real = maximallyFavourableReal("tenant-a", "r1");
        // a derived explicit measurement that names an in-attempt input which is NOT_MEASURED is invalid
        ExecutionEvidence invalid = real.withExplicit(Map.of("tools.calls_attempted",
            Measurement.derived(BigDecimal.ONE, "count", List.of("quality.correctness_score"))), Map.of());

        assertThatThrownBy(() -> producer.produce(invalid)).isInstanceOf(IllegalArgumentException.class);

        assertThat(measurements.find("tenant-a", "r1")).as("nothing recorded").isEmpty();
        assertThat(ledger.read("tenant-a", ExecutionEntryIdentity.entryIdFor("tenant-a", "r1")))
            .as("nothing written").isEmpty();
    }

    @Test
    void theProducerLogsNothingAndNeverPrintsContent_inItsExceptionsOrToString() {
        ExecutionEvidence real = maximallyFavourableReal("tenant-a", "r1");

        assertThat(real.toString()).doesNotContain("synthetic prompt").doesNotContain("synthetic content");
        assertThat(new UnevidencedMemberException(List.of("quality.correctness_score")).getMessage())
            .contains("1 non-nullable member(s)").doesNotContain("synthetic");
    }

    // ---------------------------------------------------------------- inclusive reasoning (REM-P0.6.C-06)

    private ProducedEntry produceIncluded(String requestId, Long reasoning, String reasoningRate) {
        ExecutionUsage usage = new ExecutionUsage(1000L, 200L, 0L, reasoning,
            ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT);
        PricingResolution pricing = PricingResolution.found(ProducerFixtures.pricingFor("provider-x", "model-x",
            new BigDecimal("0.50"), new BigDecimal("1.50"),
            reasoningRate == null ? null : new BigDecimal(reasoningRate), reasoningRate != null));
        return producer.produce(evidence(request("tenant-a", requestId),
            result(requestId, usage, null, 0L, 0L), pricing, LocalMeasurements.none()));
    }

    @Test
    void includedReasoning_reachesTheEntry_isNotDoubleCharged_andStaysUnverified() {
        ProducedEntry p = produceIncluded("r-included", 50L, null);

        assertThat(p.entry().model().reasoningTokens()).isEqualTo(50L);
        assertThat(p.entry().actualOutputTokens()).isEqualTo(200L);
        assertThat(p.entry().cost().output()).isEqualTo(0.3);
        assertThat(p.entry().actualCost()).isEqualTo(0.8);
        assertThat(p.fieldProvenance().get("model.reasoning_tokens")).isEqualTo(Provenance.DIRECTLY_MEASURED);
        assertThat(p.fieldProvenance().get("cost.output")).isEqualTo(Provenance.DERIVED);
        assertThat(p.entry().verified()).isFalse();
    }

    @Test
    void anUnreportedDetail_orADistinctRate_isNotMeasured_neverShownAsAMeasuredZero() {
        ProducedEntry unreported = produceIncluded("r-unreported", null, null);
        ProducedEntry distinct = produceIncluded("r-distinct", 50L, "3.00");

        assertThat(unreported.fieldProvenance().get("model.reasoning_tokens")).isEqualTo(Provenance.NOT_MEASURED);
        assertThat(unreported.entry().model().reasoningTokens()).isNull();
        assertThat(distinct.fieldProvenance().get("cost.output")).isEqualTo(Provenance.NOT_MEASURED);
        assertThat(distinct.fieldProvenance().get("retained.actual_cost")).isEqualTo(Provenance.NOT_MEASURED);
        assertThat(distinct.entry().model().reasoningTokens()).isEqualTo(50L);
        assertThat(distinct.entry().verified()).isFalse();
    }
}
