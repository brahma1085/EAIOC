package com.eaioc.controlplane.accounting.producer;

import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.evidence;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.foundPricing;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.fullyReportedResult;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.pricingFor;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.request;
import static com.eaioc.controlplane.accounting.producer.ProducerFixtures.result;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eaioc.controlplane.accounting.measurement.Measurement;
import com.eaioc.controlplane.accounting.measurement.Measurement.Provenance;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.eaioc.controlplane.providers.profiles.PricingResolution;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Each classification rule of {@code REM-P0.1.B-04}: members are measured or derived only when their
 * inputs are reported and unambiguous, otherwise they are <em>not measured</em> (no value, never zero).
 * Failure paths: missing usage members; missing pricing; null ttft; unmeasured quality fields.
 */
class MemberResolverTest {

    private static EnumMap<LedgerMember, ResolvedMember> resolve(ExecutionResult result, PricingResolution pricing) {
        return MemberResolver.resolve(evidence(request("tenant-a", "r1"), result, pricing, LocalMeasurements.none()), 0);
    }

    private static void assertNotMeasured(EnumMap<LedgerMember, ResolvedMember> r, LedgerMember m) {
        assertThat(r.get(m).provenance()).as(m.path()).isEqualTo(Provenance.NOT_MEASURED);
        assertThat(r.get(m).number()).as(m.path() + " holds no value").isNull();
        assertThat(r.get(m).label()).isNull();
    }

    @Test
    void fullyReportedUsage_derivesInputOutputAndCacheCost_exactly() {
        EnumMap<LedgerMember, ResolvedMember> r = resolve(fullyReportedResult("r1"), foundPricing());

        // 1000 tokens x 0.50 / 1000 = 0.5 ; 200 x 1.50 / 1000 = 0.3 ; cache = 0 ; total = 0.8
        assertThat(r.get(LedgerMember.COST_INPUT).number()).isEqualByComparingTo("0.5");
        assertThat(r.get(LedgerMember.COST_OUTPUT).number()).isEqualByComparingTo("0.3");
        assertThat(r.get(LedgerMember.COST_CACHE).number()).isEqualByComparingTo("0");
        assertThat(r.get(LedgerMember.R_ACTUAL_COST).number()).isEqualByComparingTo("0.8");
        for (LedgerMember m : List.of(LedgerMember.COST_INPUT, LedgerMember.COST_OUTPUT, LedgerMember.COST_CACHE,
                LedgerMember.R_ACTUAL_COST)) {
            assertThat(r.get(m).provenance()).isEqualTo(Provenance.DERIVED);
            assertThat(r.get(m).derivedFrom()).isNotEmpty();
            assertThat(r.get(m).derivedFrom()).allMatch(s -> s.length() <= 40); // short fixed tokens
        }
    }

    @Test
    void providerUsage_isMeasuredDirectly_andUncachedInputIsDerivedOnlyWhenCachedIsZero() {
        EnumMap<LedgerMember, ResolvedMember> r = resolve(fullyReportedResult("r1"), foundPricing());

        assertThat(r.get(LedgerMember.R_ACTUAL_INPUT_TOKENS).number()).isEqualByComparingTo("1000");
        assertThat(r.get(LedgerMember.R_ACTUAL_OUTPUT_TOKENS).number()).isEqualByComparingTo("200");
        assertThat(r.get(LedgerMember.INPUT_CACHED_INPUT).number()).isEqualByComparingTo("0");
        assertThat(r.get(LedgerMember.INPUT_CACHED_INPUT).provenance()).isEqualTo(Provenance.DIRECTLY_MEASURED);
        assertThat(r.get(LedgerMember.INPUT_UNCACHED_INPUT).provenance()).isEqualTo(Provenance.DERIVED);
        assertThat(r.get(LedgerMember.INPUT_UNCACHED_INPUT).number()).isEqualByComparingTo("1000");
        assertThat(r.get(LedgerMember.MODEL_SELECTED).label()).isEqualTo("model-x");
        assertThat(r.get(LedgerMember.PERF_MODEL_LATENCY_MS).number()).isEqualByComparingTo("321");
        assertThat(r.get(LedgerMember.PERF_TTFT_MS).number()).isEqualByComparingTo("120");
    }

    @Test
    void cachedInputNotReported_leavesInputAndCacheCostAndActualCostNotMeasured_neverZero() {
        ExecutionResult res = result("r1", new ExecutionUsage(1000L, 200L, null, 0L), 5L, 0L, 0L);

        EnumMap<LedgerMember, ResolvedMember> r = resolve(res, foundPricing());

        assertNotMeasured(r, LedgerMember.INPUT_CACHED_INPUT);
        assertNotMeasured(r, LedgerMember.INPUT_UNCACHED_INPUT);
        assertNotMeasured(r, LedgerMember.COST_INPUT);
        assertNotMeasured(r, LedgerMember.COST_CACHE);
        assertNotMeasured(r, LedgerMember.R_ACTUAL_COST);
        assertThat(r.get(LedgerMember.COST_OUTPUT).provenance()).isEqualTo(Provenance.DERIVED); // reasoning is 0
    }

    @Test
    void cachedInputGreaterThanZero_leavesInputCostNotMeasured_theInclusionSemanticsAreUndefined() {
        ExecutionResult res = result("r1", new ExecutionUsage(1000L, 200L, 300L, 0L), 5L, 0L, 0L);

        EnumMap<LedgerMember, ResolvedMember> r = resolve(res, foundPricing());

        assertThat(r.get(LedgerMember.INPUT_CACHED_INPUT).number()).isEqualByComparingTo("300");
        assertNotMeasured(r, LedgerMember.INPUT_UNCACHED_INPUT); // not input - cached: inclusion is undefined
        assertNotMeasured(r, LedgerMember.COST_INPUT);
        assertNotMeasured(r, LedgerMember.COST_CACHE);
        assertThat(r.get(LedgerMember.COST_INPUT).note()).contains("inclusion");
    }

    @Test
    void actualInputTokens_isNotPresentedAsTotalInput_whenAnyCacheTokenCountIsAboveZero_neverSummedNeverDoubleCounted() {
        // provider input_tokens may exclude cache tokens: 1000 is then not "total input", and no total is defined
        for (ExecutionResult res : List.of(
                result("r1", new ExecutionUsage(1000L, 200L, 300L, 0L), 5L, 300L, 0L),    // cache read > 0 (adapter shape)
                result("r1", new ExecutionUsage(1000L, 200L, 0L, 0L), 5L, 0L, 40L),       // cache write > 0 only
                result("r1", new ExecutionUsage(1000L, 200L, 300L, 0L), 5L, 0L, 0L))) {   // cached input > 0 only
            EnumMap<LedgerMember, ResolvedMember> r = resolve(res, foundPricing());
            assertNotMeasured(r, LedgerMember.R_ACTUAL_INPUT_TOKENS);
            assertThat(r.get(LedgerMember.R_ACTUAL_INPUT_TOKENS).note()).contains("cache tokens");
        }
        // provider-reported values are preserved where the schema has a place for them, not summed into a total
        EnumMap<LedgerMember, ResolvedMember> r =
            resolve(result("r1", new ExecutionUsage(1000L, 200L, 300L, 0L), 5L, 300L, 0L), foundPricing());
        assertThat(r.get(LedgerMember.INPUT_CACHED_INPUT).number()).isEqualByComparingTo("300");
        assertThat(r.get(LedgerMember.R_ACTUAL_OUTPUT_TOKENS).number()).isEqualByComparingTo("200");
        // zero or unreported cache activity keeps the existing behavior (measured as reported)
        assertThat(resolve(result("r1", new ExecutionUsage(1000L, 200L, 0L, 0L), 5L, 0L, 0L), foundPricing())
            .get(LedgerMember.R_ACTUAL_INPUT_TOKENS).number()).isEqualByComparingTo("1000");
        assertThat(resolve(result("r1", new ExecutionUsage(1000L, 200L, null, 0L), 5L, null, null), foundPricing())
            .get(LedgerMember.R_ACTUAL_INPUT_TOKENS).number()).isEqualByComparingTo("1000");
    }

    @Test
    void reasoningTokens_areUnambiguousOnlyWhenZeroOrTheModelHasNoReasoning() {
        PricingResolution noReasoningModel = foundPricing();
        PricingResolution reasoningModel = PricingResolution.found(pricingFor("provider-x", "model-x",
            new BigDecimal("0.50"), new BigDecimal("1.50"), new BigDecimal("2.00"), true));

        // null reasoning + model without reasoning -> unambiguous
        assertThat(resolve(result("r1", new ExecutionUsage(10L, 10L, 0L, null), null, 0L, 0L), noReasoningModel)
            .get(LedgerMember.COST_OUTPUT).provenance()).isEqualTo(Provenance.DERIVED);
        // null reasoning + a model that has reasoning -> unknown
        assertNotMeasured(resolve(result("r1", new ExecutionUsage(10L, 10L, 0L, null), null, 0L, 0L), reasoningModel),
            LedgerMember.COST_OUTPUT);
        // reasoning reported as zero -> unambiguous even for a reasoning model
        assertThat(resolve(result("r1", new ExecutionUsage(10L, 10L, 0L, 0L), null, 0L, 0L), reasoningModel)
            .get(LedgerMember.COST_OUTPUT).provenance()).isEqualTo(Provenance.DERIVED);
        // reasoning > 0 -> inclusion semantics undefined
        EnumMap<LedgerMember, ResolvedMember> positive =
            resolve(result("r1", new ExecutionUsage(10L, 10L, 0L, 5L), null, 0L, 0L), reasoningModel);
        assertNotMeasured(positive, LedgerMember.COST_OUTPUT);
        assertThat(positive.get(LedgerMember.MODEL_REASONING_TOKENS).number()).isEqualByComparingTo("5");
    }

    @Test
    void reasoningTokensNotReported_stayNotMeasured_whichTheEntryRendersAsNull_notZero() {
        EnumMap<LedgerMember, ResolvedMember> r =
            resolve(result("r1", new ExecutionUsage(10L, 10L, 0L, null), null, 0L, 0L), foundPricing());

        assertNotMeasured(r, LedgerMember.MODEL_REASONING_TOKENS);
    }

    @Test
    void cacheCost_isZeroOnlyWhenEveryCacheMemberIsReportedAsZero() {
        // cache read/write not reported -> unknown, not zero
        assertNotMeasured(resolve(result("r1", new ExecutionUsage(10L, 10L, 0L, 0L), null, null, null), foundPricing()),
            LedgerMember.COST_CACHE);
        assertNotMeasured(resolve(result("r1", new ExecutionUsage(10L, 10L, 0L, 0L), null, 0L, null), foundPricing()),
            LedgerMember.COST_CACHE);
        // a measured read
        assertNotMeasured(resolve(result("r1", new ExecutionUsage(10L, 10L, 0L, 0L), null, 4L, 0L), foundPricing()),
            LedgerMember.COST_CACHE);
    }

    @Test
    void aNonNullCacheWrite_leavesInputCostCacheCostAndActualCostNotMeasured_butNotOutputCost() {
        EnumMap<LedgerMember, ResolvedMember> r =
            resolve(result("r1", new ExecutionUsage(10L, 10L, 0L, 0L), null, 0L, 7L), foundPricing());

        assertNotMeasured(r, LedgerMember.COST_CACHE);
        assertThat(r.get(LedgerMember.COST_CACHE).note()).contains("cache-write");
        assertNotMeasured(r, LedgerMember.R_ACTUAL_COST);
        // whether input_tokens includes cache-write tokens is undefined, so input cost is not computed either
        assertNotMeasured(r, LedgerMember.COST_INPUT);
        assertThat(r.get(LedgerMember.COST_INPUT).note()).contains("cache read/write").contains("inclusion");
        // output cost does not depend on cache tokens and is still computable on its own
        assertThat(r.get(LedgerMember.COST_OUTPUT).provenance()).isEqualTo(Provenance.DERIVED);
    }

    @Test
    void aCacheReadAboveZero_leavesInputCostCacheCostAndActualCostNotMeasured_theSameInclusionQuestion() {
        EnumMap<LedgerMember, ResolvedMember> r =
            resolve(result("r1", new ExecutionUsage(10L, 10L, 0L, 0L), null, 4L, 0L), foundPricing());

        assertNotMeasured(r, LedgerMember.COST_INPUT);
        assertNotMeasured(r, LedgerMember.COST_CACHE);
        assertNotMeasured(r, LedgerMember.R_ACTUAL_COST);
        assertThat(r.get(LedgerMember.COST_OUTPUT).provenance()).isEqualTo(Provenance.DERIVED);
    }

    @Test
    void cacheMembersReportedAsZero_doNotBlockInputCost() {
        EnumMap<LedgerMember, ResolvedMember> r =
            resolve(result("r1", new ExecutionUsage(10L, 10L, 0L, 0L), null, 0L, 0L), foundPricing());

        assertThat(r.get(LedgerMember.COST_INPUT).provenance()).isEqualTo(Provenance.DERIVED);
        assertThat(r.get(LedgerMember.COST_CACHE).provenance()).isEqualTo(Provenance.DERIVED);
    }

    @Test
    void missingPricing_leavesEveryCostMemberNotMeasured_butUsageIsStillMeasured() {
        for (PricingResolution missing : List.of(
                PricingResolution.notFound(), PricingResolution.invalid("bad"), PricingResolution.ambiguous())) {
            EnumMap<LedgerMember, ResolvedMember> r = resolve(fullyReportedResult("r1"), missing);

            for (LedgerMember m : List.of(LedgerMember.COST_INPUT, LedgerMember.COST_OUTPUT,
                    LedgerMember.COST_CACHE, LedgerMember.R_ACTUAL_COST)) {
                assertNotMeasured(r, m);
                assertThat(r.get(m).note()).contains("pricing not usable");
            }
            assertThat(r.get(LedgerMember.R_ACTUAL_INPUT_TOKENS).number()).isEqualByComparingTo("1000");
        }
    }

    @Test
    void pricingForAnotherModelOrProvider_isNeverUsed() {
        PricingResolution otherModel = PricingResolution.found(pricingFor("provider-x", "model-y",
            new BigDecimal("9"), new BigDecimal("9"), null, false));
        PricingResolution otherProvider = PricingResolution.found(pricingFor("provider-y", "model-x",
            new BigDecimal("9"), new BigDecimal("9"), null, false));

        for (PricingResolution wrong : List.of(otherModel, otherProvider)) {
            EnumMap<LedgerMember, ResolvedMember> r = resolve(fullyReportedResult("r1"), wrong);

            assertNotMeasured(r, LedgerMember.COST_INPUT);
            assertNotMeasured(r, LedgerMember.R_ACTUAL_COST);
            assertThat(r.get(LedgerMember.COST_INPUT).note()).contains("not for the provider/model");
        }
    }

    @Test
    void noResult_leavesEveryProviderDerivedMemberNotMeasured() {
        EnumMap<LedgerMember, ResolvedMember> r = resolve(null, foundPricing());

        for (LedgerMember m : List.of(LedgerMember.R_ACTUAL_INPUT_TOKENS, LedgerMember.R_ACTUAL_OUTPUT_TOKENS,
                LedgerMember.INPUT_CACHED_INPUT, LedgerMember.MODEL_SELECTED, LedgerMember.PERF_MODEL_LATENCY_MS,
                LedgerMember.PERF_TTFT_MS, LedgerMember.COST_INPUT, LedgerMember.R_ACTUAL_COST)) {
            assertNotMeasured(r, m);
        }
    }

    @Test
    void priorAttempts_makeEveryUsageBasedExecutionTotalNotMeasured() {
        EnumMap<LedgerMember, ResolvedMember> r = MemberResolver.resolve(
            evidence(request("tenant-a", "r1"), fullyReportedResult("r1"), foundPricing(), LocalMeasurements.none()), 1);

        for (LedgerMember m : List.of(LedgerMember.R_ACTUAL_INPUT_TOKENS, LedgerMember.R_ACTUAL_OUTPUT_TOKENS,
                LedgerMember.INPUT_CACHED_INPUT, LedgerMember.INPUT_UNCACHED_INPUT, LedgerMember.MODEL_REASONING_TOKENS,
                LedgerMember.PERF_MODEL_LATENCY_MS, LedgerMember.COST_INPUT, LedgerMember.COST_OUTPUT,
                LedgerMember.COST_CACHE, LedgerMember.R_ACTUAL_COST)) {
            assertNotMeasured(r, m);
            assertThat(r.get(m).note()).contains("earlier attempts");
        }
    }

    @Test
    void ttft_isMeasuredOnlyWhenTheProviderReportsIt_aNonStreamingInvocationLeavesItNotMeasured() {
        assertNotMeasured(resolve(result("r1", new ExecutionUsage(1L, 1L, 0L, 0L), null, 0L, 0L), foundPricing()),
            LedgerMember.PERF_TTFT_MS);
        assertThat(resolve(result("r1", new ExecutionUsage(1L, 1L, 0L, 0L), 0L, 0L, 0L), foundPricing())
            .get(LedgerMember.PERF_TTFT_MS).number()).isEqualByComparingTo("0"); // a measured zero is legitimate
    }

    @Test
    void localCounts_areEstimates_neverEvidence_andE2eLatencyIsMeasured() {
        EnumMap<LedgerMember, ResolvedMember> r = MemberResolver.resolve(
            evidence(request("tenant-a", "r1"), fullyReportedResult("r1"), foundPricing(),
                new LocalMeasurements(900L, 880L, 210L, 200L, 450L)), 0);

        for (LedgerMember m : List.of(LedgerMember.INPUT_RAW_INPUT, LedgerMember.INPUT_SANITIZED,
                LedgerMember.OUTPUT_RAW_OUTPUT, LedgerMember.OUTPUT_OPTIMIZED_OUTPUT)) {
            assertThat(r.get(m).provenance()).isEqualTo(Provenance.ESTIMATED);
            assertThat(r.get(m).evidenced()).as(m.path() + " an estimate is not evidence").isFalse();
        }
        assertThat(r.get(LedgerMember.PERF_E2E_LATENCY_MS).provenance()).isEqualTo(Provenance.DIRECTLY_MEASURED);
        assertThat(r.get(LedgerMember.PERF_E2E_LATENCY_MS).number()).isEqualByComparingTo("450");
    }

    @Test
    void noMemberOutsideTheDerivableSetIsEverEvidencedFromRealInputs_qualityFieldsAreUnmeasured() {
        EnumMap<LedgerMember, ResolvedMember> r = MemberResolver.resolve(ProducerFixtures.maximallyFavourableReal("t", "r1"), 0);

        for (LedgerMember m : List.of(LedgerMember.QUALITY_CORRECTNESS_SCORE, LedgerMember.QUALITY_RELEVANCE_SCORE,
                LedgerMember.QUALITY_SEMANTIC_PRESERVATION, LedgerMember.QUALITY_USER_TASK_SCORE,
                LedgerMember.QUALITY_SCHEMA_COMPLIANCE, LedgerMember.QUALITY_SAFETY_VALIDATION,
                LedgerMember.COST_BASELINE_ESTIMATED, LedgerMember.COST_NET_SAVINGS, LedgerMember.COST_SAVINGS_PCT,
                LedgerMember.COST_TOTAL_OPTIMIZED, LedgerMember.R_BASELINE_COST, LedgerMember.WORKFLOW_RETRIES,
                LedgerMember.CACHE_WRITES, LedgerMember.CACHE_READS, LedgerMember.COST_COMPRESSION)) {
            assertNotMeasured(r, m);
        }
        // the exact set of members evidenced from the most favourable real inputs (Reviewer: pin it, do not bound it)
        assertThat(java.util.Arrays.stream(LedgerMember.values()).filter(m -> r.get(m).evidenced())
            .map(LedgerMember::path).toList()).containsExactlyInAnyOrder(
                "input.cached_input", "input.uncached_input", "model.selected", "model.reasoning_tokens",
                "cost.input", "cost.output", "cost.cache",
                "performance.e2e_latency_ms", "performance.ttft_ms", "performance.model_latency_ms",
                "retained.actual_input_tokens", "retained.actual_output_tokens", "retained.actual_cost");
    }

    @Test
    void aCostOutsideTheMeasurementBounds_isNotMeasured_neverAnException() {
        // 1 token x a scale-24 rate / 1000 -> an exact value of scale 27 > 24 (1000 tokens would normalize back to 24)
        BigDecimal wide = new BigDecimal("0.123456789012345678901234");
        PricingResolution widePricing = PricingResolution.found(pricingFor("provider-x", "model-x",
            wide, new BigDecimal("1.50"), null, false));

        EnumMap<LedgerMember, ResolvedMember> r = resolve(
            result("r1", new ExecutionUsage(1L, 1L, 0L, 0L), null, 0L, 0L), widePricing);

        assertNotMeasured(r, LedgerMember.COST_INPUT);
        assertThat(r.get(LedgerMember.COST_INPUT).note()).contains("outside the supported magnitude");
        assertNotMeasured(r, LedgerMember.R_ACTUAL_COST);
        assertThat(MemberResolver.bounded(new BigDecimal("1.000"))).isEqualByComparingTo("1");
        assertThat(MemberResolver.bounded(new BigDecimal("1E+30"))).as("integer digits over 24").isNull();
    }

    // ---- explicit (package-private, fixture-only) evidence ----

    @Test
    void explicitEvidence_cannotOverrideAProducerDerivedValue() {
        ExecutionEvidence real = ProducerFixtures.maximallyFavourableReal("t", "r1");
        ExecutionEvidence withConflict = real.withExplicit(
            Map.of("cost.input", Measurement.measured(new BigDecimal("999"), "money")), Map.of());

        assertThatThrownBy(() -> MemberResolver.resolve(withConflict, 0))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("conflicts").hasMessageContaining("cost.input");
        ExecutionEvidence labelConflict = real.withExplicit(Map.of(), Map.of("model.selected", "other"));
        assertThatThrownBy(() -> MemberResolver.resolve(labelConflict, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void explicitEvidence_isValidatedPerMemberKind() {
        ExecutionEvidence real = ProducerFixtures.maximallyFavourableReal("t", "r1");

        assertThatThrownBy(() -> real.withExplicit(Map.of("quality.correctness_score",
            Measurement.measured(new BigDecimal("1.5"), "score")), Map.of())).hasMessageContaining("score");
        assertThatThrownBy(() -> real.withExplicit(Map.of("quality.safety_validation",
            Measurement.measured(new BigDecimal("2"), "boolean")), Map.of())).hasMessageContaining("boolean");
        assertThatThrownBy(() -> real.withExplicit(Map.of("tools.calls_attempted",
            Measurement.measured(new BigDecimal("1.5"), "count")), Map.of())).hasMessageContaining("integer");
        assertThatThrownBy(() -> real.withExplicit(Map.of("model.candidate",
            Measurement.measured(BigDecimal.ONE, "label")), Map.of())).hasMessageContaining("label member");
        assertThatThrownBy(() -> real.withExplicit(Map.of("tools.calls_attempted",
            Measurement.notMeasured("count")), Map.of())).hasMessageContaining("must hold a value");
        assertThatThrownBy(() -> real.withExplicit(Map.of("no.such.member",
            Measurement.measured(BigDecimal.ONE, "count")), Map.of())).hasMessageContaining("unknown ledger member");
        assertThatThrownBy(() -> real.withExplicit(Map.of(), Map.of("tools.calls_attempted", "x")))
            .hasMessageContaining("not a label member");
        assertThatThrownBy(() -> real.withExplicit(Map.of(), Map.of("model.candidate", " ")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void explicitEstimate_staysAnEstimate_andIsNeverEvidence() {
        ExecutionEvidence real = ProducerFixtures.maximallyFavourableReal("t", "r1");
        ExecutionEvidence withEstimate = real.withExplicit(
            Map.of("quality.correctness_score", Measurement.estimated(new BigDecimal("0.9"), "score")), Map.of());

        EnumMap<LedgerMember, ResolvedMember> r = MemberResolver.resolve(withEstimate, 0);

        assertThat(r.get(LedgerMember.QUALITY_CORRECTNESS_SCORE).provenance()).isEqualTo(Provenance.ESTIMATED);
        assertThat(r.get(LedgerMember.QUALITY_CORRECTNESS_SCORE).evidenced()).isFalse();
    }

    @Test
    void aResolvedMember_holdsNoValueWhenNotMeasured_andExactlyOneKindOfValueOtherwise() {
        assertThatThrownBy(() -> new ResolvedMember(Provenance.NOT_MEASURED, BigDecimal.ZERO, null, List.of(), "x"))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ResolvedMember(Provenance.DIRECTLY_MEASURED, null, null, List.of(), "x"))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ResolvedMember(Provenance.DIRECTLY_MEASURED, BigDecimal.ONE, "a", List.of(), "x"))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ResolvedMember(Provenance.DERIVED, BigDecimal.ONE, null, List.of(), "x"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    // ---------------------------------------------------------------- inclusive reasoning (REM-P0.6.C-06)

    private static PricingResolution reasoningPricing(String reasoningRate, boolean supportsReasoning) {
        return PricingResolution.found(pricingFor("provider-x", "model-x", new BigDecimal("0.50"),
            new BigDecimal("1.50"), reasoningRate == null ? null : new BigDecimal(reasoningRate), supportsReasoning));
    }

    private static EnumMap<LedgerMember, ResolvedMember> reasoned(
            Long reasoning, ExecutionUsage.ReasoningInclusion inclusion, PricingResolution pricing) {
        ExecutionUsage usage = new ExecutionUsage(1000L, 200L, 0L, reasoning, inclusion);
        return resolve(result("r1", usage, null, 0L, 0L), pricing);
    }

    /** 200 output tokens x 1.50 / 1000, charged once; actual = 0.5 input + 0.3 output + 0 cache. */
    private static void assertChargedOnce(EnumMap<LedgerMember, ResolvedMember> r) {
        assertThat(r.get(LedgerMember.COST_OUTPUT).number()).isEqualByComparingTo("0.3");
        assertThat(r.get(LedgerMember.R_ACTUAL_COST).number()).isEqualByComparingTo("0.8");
        assertThat(r.get(LedgerMember.R_ACTUAL_OUTPUT_TOKENS).number()).isEqualByComparingTo("200");
    }

    private static void assertOutputAndActualNotMeasured(EnumMap<LedgerMember, ResolvedMember> r) {
        assertNotMeasured(r, LedgerMember.COST_OUTPUT);
        assertNotMeasured(r, LedgerMember.R_ACTUAL_COST);
        assertThat(r.get(LedgerMember.COST_INPUT).number()).isEqualByComparingTo("0.5");
    }

    @Test
    void includedReasoning_withNoReasoningRate_chargesTheOutputTokensOnce() {
        for (Long reasoning : new Long[] {null, 0L, 50L, 200L}) {
            assertChargedOnce(reasoned(reasoning,
                ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT, reasoningPricing(null, false)));
        }
    }

    @Test
    void includedReasoning_withARateEqualByValueAtAnotherScale_chargesTheOutputTokensOnce() {
        assertThat(new BigDecimal("1.5000")).isNotEqualTo(new BigDecimal("1.50")); // the scales really differ
        for (Long reasoning : new Long[] {null, 50L}) {
            assertChargedOnce(reasoned(reasoning,
                ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT, reasoningPricing("1.5000", true)));
        }
    }

    @Test
    void includedReasoning_withADistinctRate_isNotMeasured_unlessReasoningIsExplicitlyZero() {
        for (Long reasoning : new Long[] {null, 50L}) {
            EnumMap<LedgerMember, ResolvedMember> r = reasoned(reasoning,
                ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT, reasoningPricing("3.00", true));

            assertOutputAndActualNotMeasured(r);
            assertThat(r.get(LedgerMember.COST_OUTPUT).note()).contains("no allocation rule");
        }
        assertChargedOnce(reasoned(0L,
            ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT, reasoningPricing("3.00", true)));
    }

    @Test
    void unknownInclusion_keepsTheExistingRule() {
        ExecutionUsage.ReasoningInclusion unknown = ExecutionUsage.ReasoningInclusion.UNKNOWN;

        assertOutputAndActualNotMeasured(reasoned(50L, unknown, reasoningPricing(null, false)));
        assertOutputAndActualNotMeasured(reasoned(50L, unknown, reasoningPricing("1.50", true)));
        assertOutputAndActualNotMeasured(reasoned(null, unknown, reasoningPricing("1.50", true)));
        assertChargedOnce(reasoned(null, unknown, reasoningPricing(null, false)));
        assertChargedOnce(reasoned(0L, unknown, reasoningPricing("3.00", true)));
    }

    @Test
    void includedReasoning_isStillMeasuredAsReported_andACacheWriteStillBlocksActualCostOnly() {
        ExecutionUsage usage = new ExecutionUsage(1000L, 200L, 0L, 50L,
            ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT);

        EnumMap<LedgerMember, ResolvedMember> r = resolve(result("r1", usage, null, 0L, 40L), foundPricing());

        assertThat(r.get(LedgerMember.MODEL_REASONING_TOKENS).number()).isEqualByComparingTo("50");
        assertThat(r.get(LedgerMember.COST_OUTPUT).number()).isEqualByComparingTo("0.3");
        assertNotMeasured(r, LedgerMember.COST_INPUT);
        assertNotMeasured(r, LedgerMember.R_ACTUAL_COST);
    }
}
