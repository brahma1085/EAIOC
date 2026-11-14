package com.eaioc.controlplane.policy.context_policy;

import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.MODEL;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.PROVIDER;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.SECRET;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.charTokenizer;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.eurToUsd;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.fixedTokenizer;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.input;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.plainPricing;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.pricing;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.pricingSource;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.tokenizers;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eaioc.controlplane.providers.profiles.AssemblyPhase;
import com.eaioc.controlplane.providers.profiles.ConversionResolution;
import com.eaioc.controlplane.providers.profiles.ConversionSource;
import com.eaioc.controlplane.providers.profiles.CurrencyConversion;
import com.eaioc.controlplane.providers.profiles.ModelPricing;
import com.eaioc.controlplane.providers.profiles.ModelTokenizer;
import com.eaioc.controlplane.providers.profiles.PricingDefinition;
import com.eaioc.controlplane.providers.profiles.PricingResolution;
import com.eaioc.controlplane.providers.profiles.ProviderBoundInput;
import com.eaioc.controlplane.providers.profiles.TokenBoundClass;
import com.eaioc.controlplane.providers.profiles.TokenMeasurement;
import com.eaioc.controlplane.providers.profiles.TokenizerSources;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * REM-P0.4.B-01 tests for {@link PreExecutionCostEstimator}: worst-case, ledger-free estimation with
 * exact arithmetic, and fail-closed handling of every unresolved input. All tokenizers are
 * {@code src/test} doubles; all prices are made-up test numbers.
 */
class PreExecutionCostEstimatorTest {

    private static PreExecutionCostEstimator estimator(PricingDefinition pricing, ModelTokenizer tokenizer) {
        return PreExecutionFixtures.estimator(pricingSource(pricing), tokenizer);
    }

    private static CostEstimate estimate(PreExecutionCostEstimator e, Integer reqOut, Integer polOut, Integer reasoning) {
        return e.estimate(PROVIDER, MODEL, input(), reqOut, polOut, reasoning);
    }

    private static void assertCost(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }

    // ------------------------------------------------------------------ worst-case cost

    @Test
    void firstRequestIsEstimatedWithNoLedgerAtAll() {
        // 1000 input tokens x 0.003/1k + 500 output cap x 0.015/1k = 0.003 + 0.0075
        CostEstimate est = estimate(
            estimator(plainPricing(), fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND)), 500, null, null);

        assertEquals(CostEstimate.Status.ESTABLISHED, est.status());
        assertEquals(CostEstimate.Kind.ESTIMATED, est.kind());
        assertCost("0.003", est.inputCost());
        assertCost("0.0075", est.outputCost());
        assertCost("0", est.reasoningCost());
        assertCost("0.0105", est.totalUsd());
        assertEquals(1000L, est.inputTokens());
        assertEquals(500L, est.outputCapTokens());
        assertEquals(0L, est.reasoningAllowanceTokens());
        assertEquals("pv-1", est.pricingVersion());
        assertEquals("test-config-v1", est.pricingProvenance());
        assertEquals("USD", est.pricingCurrency());
        assertNull(est.conversionVersion());
        assertTrue(est.reasons().isEmpty());
        assertTrue(est.inputBoundDefensible());
    }

    @Test
    void reasoningAllowanceIsAddedAtItsOwnRate() {
        // + 200 reasoning x 0.012/1k = 0.0024
        CostEstimate est = estimate(
            estimator(pricing("0.012", true, null), fixedTokenizer(1000, TokenBoundClass.EXACT_FOR_MODEL)), 500, null, 200);

        assertEquals(CostEstimate.Status.ESTABLISHED, est.status());
        assertCost("0.0024", est.reasoningCost());
        assertCost("0.0129", est.totalUsd());
        assertEquals(200L, est.reasoningAllowanceTokens());
    }

    @Test
    void assemblyOverheadIsPartOfTheInputBound() {
        ProviderBoundInput withOverhead = new ProviderBoundInput(
            AssemblyPhase.PRE_ASSEMBLY, "", "", "hello", "", List.of(), 50);

        CostEstimate est = estimator(plainPricing(), fixedTokenizer(1000, TokenBoundClass.EXACT_FOR_MODEL))
            .estimate(PROVIDER, MODEL, withOverhead, 500, null, null);

        assertEquals(1050L, est.inputTokens());
    }

    @Test
    void everyProviderBoundPartIsMeasured() {
        ProviderBoundInput all = new ProviderBoundInput(AssemblyPhase.POST_ASSEMBLY,
            "sys", "devel", "user", "context!", List.of("o1", "o22"), 0);

        CostEstimate est = estimator(plainPricing(), charTokenizer()).estimate(PROVIDER, MODEL, all, 10, null, null);

        // 3 + 5 + 4 + 8 + 2 + 3 characters: system, developer, user, assembled context, other parts
        assertEquals(25L, est.inputTokens());
    }

    @Test
    void emptyInputIsMeasuredAsZeroNotSkipped() {
        ProviderBoundInput empty = new ProviderBoundInput(AssemblyPhase.PRE_ASSEMBLY, "", "", "", "", List.of(), 0);

        CostEstimate est = estimator(plainPricing(), charTokenizer()).estimate(PROVIDER, MODEL, empty, 100, null, null);

        assertEquals(CostEstimate.Status.ESTABLISHED, est.status());
        assertEquals(0L, est.inputTokens());
        assertCost("0.0015", est.totalUsd());
    }

    @Test
    void arithmeticIsExactAndHasNoOverflowForHugeTokenCounts() {
        long huge = Long.MAX_VALUE / 2;
        CostEstimate est = estimate(
            estimator(plainPricing(), fixedTokenizer(huge, TokenBoundClass.CERTIFIED_UPPER_BOUND)), 500, null, null);

        assertEquals(CostEstimate.Status.ESTABLISHED, est.status());
        BigDecimal expectedInput = BigDecimal.valueOf(huge).multiply(new BigDecimal("0.003")).movePointLeft(3);
        assertEquals(0, expectedInput.compareTo(est.inputCost()));
    }

    @Test
    void anInputTokenTotalThatOverflowsFailsClosed() {
        ProviderBoundInput overhead = new ProviderBoundInput(AssemblyPhase.PRE_ASSEMBLY, "", "", "x", "", List.of(), 5);

        CostEstimate est = estimator(plainPricing(), fixedTokenizer(Long.MAX_VALUE, TokenBoundClass.EXACT_FOR_MODEL))
            .estimate(PROVIDER, MODEL, overhead, 100, null, null);

        assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
        assertTrue(est.reasons().contains(CostEstimate.Reason.INPUT_TOKEN_OVERFLOW));
        assertNull(est.inputTokens());
        assertNull(est.totalUsd());
    }

    // ------------------------------------------------------------------ output cap

    @Test
    void effectiveOutputCapIsTheMinimumOfRequestPolicyAndModelLimits() {
        PreExecutionCostEstimator e = estimator(pricing(null, false, 800L), fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL));

        assertEquals(300L, estimate(e, 300, 500, null).outputCapTokens());
        assertEquals(300L, estimate(e, 500, 300, null).outputCapTokens());
        assertEquals(800L, estimate(e, 1000, 900, null).outputCapTokens());
        assertEquals(800L, estimate(e, null, null, null).outputCapTokens());
        assertEquals(500L, estimate(e, null, 500, null).outputCapTokens());
    }

    @Test
    void missingOutputCapIsUnresolvedNeverZero() {
        CostEstimate est = estimate(
            estimator(plainPricing(), fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL)), null, null, null);

        assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
        assertTrue(est.reasons().contains(CostEstimate.Reason.OUTPUT_CAP_UNRESOLVED));
        assertNull(est.outputCapTokens());
        assertNull(est.totalUsd());
    }

    @Test
    void anInvalidOutputLimitIsNeverIgnored() {
        PreExecutionCostEstimator e = estimator(pricing(null, false, 800L), fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL));

        for (int bad : new int[] {0, -1}) {
            CostEstimate viaRequest = estimate(e, bad, null, null);
            CostEstimate viaPolicy = estimate(e, 500, bad, null);
            assertEquals(CostEstimate.Status.NOT_ESTABLISHED, viaRequest.status());
            assertEquals(CostEstimate.Status.NOT_ESTABLISHED, viaPolicy.status());
            assertTrue(viaRequest.reasons().contains(CostEstimate.Reason.OUTPUT_CAP_UNRESOLVED));
            assertTrue(viaPolicy.reasons().contains(CostEstimate.Reason.OUTPUT_CAP_UNRESOLVED));
        }
    }

    // ------------------------------------------------------------------ reasoning

    @Test
    void reasoningModelWithoutAnAllowanceIsUnresolved() {
        PreExecutionCostEstimator e = estimator(pricing("0.012", true, null), fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL));

        CostEstimate est = estimate(e, 500, null, null);

        assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
        assertTrue(est.reasons().contains(CostEstimate.Reason.REASONING_ALLOWANCE_UNRESOLVED));
        assertNull(est.reasoningAllowanceTokens());
    }

    @Test
    void aReasoningRateAloneMakesReasoningApplicable() {
        // flag false but a reasoning rate present: reasoning tokens may still be billed
        PreExecutionCostEstimator e = estimator(pricing("0.012", false, null), fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL));

        assertTrue(estimate(e, 500, null, null).reasons().contains(CostEstimate.Reason.REASONING_ALLOWANCE_UNRESOLVED));
        assertEquals(CostEstimate.Status.ESTABLISHED, estimate(e, 500, null, 100).status());
    }

    @Test
    void zeroReasoningAllowanceIsValidAndMeansReasoningDisabled() {
        PreExecutionCostEstimator e = estimator(pricing("0.012", true, null), fixedTokenizer(1000, TokenBoundClass.EXACT_FOR_MODEL));

        CostEstimate est = estimate(e, 500, null, 0);

        assertEquals(CostEstimate.Status.ESTABLISHED, est.status());
        assertCost("0", est.reasoningCost());
    }

    @Test
    void aModelWithNeitherFlagNorRateHasNoReasoningAllowance() {
        CostEstimate est = estimate(
            estimator(plainPricing(), fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL)), 500, null, 9999);

        assertEquals(0L, est.reasoningAllowanceTokens());
    }

    // ------------------------------------------------------------------ tokenizer

    @Test
    void anApproximateCountIsAdvisoryNeverAnEstablishedBound() {
        CostEstimate est = estimate(
            estimator(plainPricing(), fixedTokenizer(1000, TokenBoundClass.APPROXIMATE)), 500, null, null);

        assertEquals(CostEstimate.Status.ADVISORY, est.status());
        assertTrue(est.reasons().contains(CostEstimate.Reason.TOKEN_BOUND_NOT_DEFENSIBLE));
        assertFalse(est.inputBoundDefensible());
        assertCost("0.0105", est.totalUsd());
    }

    @Test
    void noTokenizerMeansNoEstimate() {
        PreExecutionCostEstimator e = new PreExecutionCostEstimator(
            pricingSource(plainPricing()), ConversionSource.none(), TokenizerSources.none());

        CostEstimate est = e.estimate(PROVIDER, MODEL, input(), 500, null, null);

        assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
        assertTrue(est.reasons().contains(CostEstimate.Reason.TOKENIZER_UNRESOLVED));
        assertNull(est.inputTokens());
        assertNull(est.totalUsd());
    }

    @Test
    void aTokenizerForAnotherModelIsRejected() {
        ModelTokenizer wrong = in -> new TokenMeasurement("t", "1", PROVIDER, "some-other-model", 10, TokenBoundClass.EXACT_FOR_MODEL);

        CostEstimate est = estimate(estimator(plainPricing(), wrong), 500, null, null);

        assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
        assertTrue(est.reasons().contains(CostEstimate.Reason.TOKENIZER_FAILED));
    }

    @Test
    void aTokenizerThatFailsOrReturnsNothingFailsClosed() {
        ModelTokenizer throwing = in -> { throw new IllegalStateException("tokenizer exploded"); };
        ModelTokenizer nothing = in -> null;

        assertTrue(estimate(estimator(plainPricing(), throwing), 500, null, null)
            .reasons().contains(CostEstimate.Reason.TOKENIZER_FAILED));
        assertTrue(estimate(estimator(plainPricing(), nothing), 500, null, null)
            .reasons().contains(CostEstimate.Reason.TOKENIZER_FAILED));
    }

    @Test
    void theTokenizerIsSelectedByProviderAndModel() {
        PreExecutionCostEstimator e = new PreExecutionCostEstimator(
            pricingSource(plainPricing()), ConversionSource.none(), tokenizers(fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL)));

        assertEquals(CostEstimate.Status.ESTABLISHED, e.estimate(PROVIDER, MODEL, input(), 5, null, null).status());
        // a different model has no tokenizer and no price
        CostEstimate other = e.estimate(PROVIDER, "unsupported-model", input(), 5, null, null);
        assertEquals(CostEstimate.Status.NOT_ESTABLISHED, other.status());
        assertTrue(other.reasons().contains(CostEstimate.Reason.TOKENIZER_UNRESOLVED));
        assertTrue(other.reasons().contains(CostEstimate.Reason.PRICING_NOT_FOUND));
    }

    // ------------------------------------------------------------------ pricing and currency

    @Test
    void missingInvalidAndAmbiguousPricingAreUnresolvedNeverZero() {
        ModelTokenizer t = fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL);

        CostEstimate missing = PreExecutionFixtures.estimator(pricingSource(), t).estimate(PROVIDER, MODEL, input(), 5, null, null);
        CostEstimate invalid = estimator(new PricingDefinition(PROVIDER, MODEL, "pv-1", "USD", "-1", "0.015", null, false, null, "c"), t)
            .estimate(PROVIDER, MODEL, input(), 5, null, null);
        CostEstimate ambiguous = PreExecutionFixtures.estimator(pricingSource(plainPricing(), plainPricing()), t)
            .estimate(PROVIDER, MODEL, input(), 5, null, null);

        assertTrue(missing.reasons().contains(CostEstimate.Reason.PRICING_NOT_FOUND));
        assertTrue(invalid.reasons().contains(CostEstimate.Reason.PRICING_INVALID));
        assertTrue(ambiguous.reasons().contains(CostEstimate.Reason.PRICING_AMBIGUOUS));
        for (CostEstimate est : List.of(missing, invalid, ambiguous)) {
            assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
            assertNull(est.totalUsd());
            assertNull(est.pricingVersion());
        }
    }

    @Test
    void nonUsdPricingNeedsAnExplicitVersionedConversion() {
        PricingDefinition eur = new PricingDefinition(PROVIDER, MODEL, "pv-eur", "EUR", "0.003", "0.015", null, false, null, "cfg");
        ModelTokenizer t = fixedTokenizer(1000, TokenBoundClass.EXACT_FOR_MODEL);

        CostEstimate without = new PreExecutionCostEstimator(pricingSource(eur), ConversionSource.none(), tokenizers(t))
            .estimate(PROVIDER, MODEL, input(), 500, null, null);
        CostEstimate with = new PreExecutionCostEstimator(pricingSource(eur), eurToUsd("1.1"), tokenizers(t))
            .estimate(PROVIDER, MODEL, input(), 500, null, null);

        assertEquals(CostEstimate.Status.NOT_ESTABLISHED, without.status());
        assertTrue(without.reasons().contains(CostEstimate.Reason.CONVERSION_UNAVAILABLE));
        assertNull(without.totalUsd());

        assertEquals(CostEstimate.Status.ESTABLISHED, with.status());
        assertCost("0.0105", with.totalInPricingCurrency());
        assertCost("0.01155", with.totalUsd());          // 0.0105 EUR x 1.1
        assertEquals("fx-2026-11-06", with.conversionVersion());
        assertEquals("EUR", with.pricingCurrency());
    }

    @Test
    void anInvalidConversionIsNeverUsed() {
        PricingDefinition eur = new PricingDefinition(PROVIDER, MODEL, "pv-eur", "EUR", "0.003", "0.015", null, false, null, "cfg");

        CostEstimate est = new PreExecutionCostEstimator(pricingSource(eur), eurToUsd("0"), tokenizers(fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL)))
            .estimate(PROVIDER, MODEL, input(), 5, null, null);

        assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
        assertTrue(est.reasons().contains(CostEstimate.Reason.CONVERSION_UNAVAILABLE));
    }

    // ------------------------------------------------------------------ estimate versus actual

    @Test
    void anEstimateIsNeverRepresentableAsAnActualCost() {
        assertFalse(ActualCost.class.isAssignableFrom(CostEstimate.class));
        assertFalse(CostEstimate.class.isAssignableFrom(ActualCost.class));
        for (var method : CostEstimate.class.getMethods()) {
            String name = method.getName().toLowerCase();
            assertFalse(name.contains("actual"), name);
            assertFalse(name.contains("ledger"), name);
        }
    }

    @Test
    void toStringNeverPrintsInputContent() {
        ProviderBoundInput secret = new ProviderBoundInput(AssemblyPhase.PRE_ASSEMBLY, SECRET, SECRET, SECRET, "", List.of(SECRET), 0);

        CostEstimate est = estimator(plainPricing(), charTokenizer()).estimate(PROVIDER, MODEL, secret, 100, null, null);

        assertFalse(est.toString().contains(SECRET));
    }

    @Test
    void estimatedStatusMustCarryAFigureAndNoReasons() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> new CostEstimate(
            CostEstimate.Status.ESTABLISHED, AssemblyPhase.PRE_ASSEMBLY, PROVIDER, MODEL, List.of(), null, null, null, null,
            null, null, null, null, null, null, null, null, null));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> new CostEstimate(
            CostEstimate.Status.NOT_ESTABLISHED, AssemblyPhase.PRE_ASSEMBLY, PROVIDER, MODEL, List.of(CostEstimate.Reason.PRICING_NOT_FOUND),
            null, null, null, null, null, null, null, null, null, null, null, null, BigDecimal.ONE));
    }

    // ------------------------------------------------------------------ faulty collaborators fail closed

    @Test
    void aThrowingOrNullReturningPricingSourceIsAReasonNotAnException() {
        var tokenizers = tokenizers(fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL));
        PreExecutionCostEstimator throwing = new PreExecutionCostEstimator(
            (p, m) -> { throw new IllegalStateException("pricing store down"); }, ConversionSource.none(), tokenizers);
        PreExecutionCostEstimator nullReturning = new PreExecutionCostEstimator(
            (p, m) -> null, ConversionSource.none(), tokenizers);

        for (PreExecutionCostEstimator e : List.of(throwing, nullReturning)) {
            CostEstimate est = e.estimate(PROVIDER, MODEL, input(), 5, null, null);
            assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
            assertTrue(est.reasons().contains(CostEstimate.Reason.PRICING_INVALID));
            assertNull(est.totalUsd());
        }
    }

    @Test
    void aThrowingOrNullReturningTokenizerSourceIsAReasonNotAnException() {
        PreExecutionCostEstimator throwing = new PreExecutionCostEstimator(
            pricingSource(plainPricing()), ConversionSource.none(),
            (p, m) -> { throw new IllegalStateException("tokenizer registry down"); });
        PreExecutionCostEstimator nullReturning = new PreExecutionCostEstimator(
            pricingSource(plainPricing()), ConversionSource.none(), (p, m) -> null);

        for (PreExecutionCostEstimator e : List.of(throwing, nullReturning)) {
            CostEstimate est = e.estimate(PROVIDER, MODEL, input(), 5, null, null);
            assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
            assertTrue(est.reasons().contains(CostEstimate.Reason.TOKENIZER_FAILED));
            assertNull(est.inputTokens());
        }
    }

    @Test
    void aThrowingOrNullReturningConversionSourceIsAReasonNotAnException() {
        PricingDefinition eur = new PricingDefinition(PROVIDER, MODEL, "pv-eur", "EUR", "0.003", "0.015", null, false, null, "cfg");
        var tokenizers = tokenizers(fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL));
        PreExecutionCostEstimator throwing = new PreExecutionCostEstimator(
            pricingSource(eur), (f, t) -> { throw new IllegalStateException("fx down"); }, tokenizers);
        PreExecutionCostEstimator nullReturning = new PreExecutionCostEstimator(
            pricingSource(eur), (f, t) -> null, tokenizers);

        for (PreExecutionCostEstimator e : List.of(throwing, nullReturning)) {
            CostEstimate est = e.estimate(PROVIDER, MODEL, input(), 5, null, null);
            assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
            assertTrue(est.reasons().contains(CostEstimate.Reason.CONVERSION_UNAVAILABLE));
        }
    }

    @Test
    void aTokenizerForAnotherProviderIsRejected() {
        ModelTokenizer wrong = in -> new TokenMeasurement("t", "1", "some-other-provider", MODEL, 10, TokenBoundClass.EXACT_FOR_MODEL);

        CostEstimate est = estimate(estimator(plainPricing(), wrong), 500, null, null);

        assertTrue(est.reasons().contains(CostEstimate.Reason.TOKENIZER_FAILED));
        assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
    }

    @Test
    void theEstimateRecordsThePhaseOfTheMeasuredInput() {
        ProviderBoundInput post = new ProviderBoundInput(AssemblyPhase.POST_ASSEMBLY, "", "", "x", "ctx", List.of(), 0);
        PreExecutionCostEstimator e = estimator(plainPricing(), fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL));

        assertEquals(AssemblyPhase.PRE_ASSEMBLY, e.estimate(PROVIDER, MODEL, input(), 5, null, null).phase());
        assertEquals(AssemblyPhase.POST_ASSEMBLY, e.estimate(PROVIDER, MODEL, post, 5, null, null).phase());
    }

    // ------------------------------------------------------------------ cached-input rate never lowers the bound

    private static PricingDefinition pricingWithCached(String cachedRate) {
        return new PricingDefinition(PROVIDER, MODEL, "pv-1", "USD", "0.003", "0.015", cachedRate, null, false,
            null, "test-config-v1");
    }

    @Test
    void aCachedInputRateNeverLowersTheWorstCaseBound() {
        var tokenizer = fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND);
        // the cached rate is ten times lower than the uncached input rate
        CostEstimate withCached = estimate(estimator(pricingWithCached("0.0003"), tokenizer), 500, null, null);
        CostEstimate without = estimate(estimator(plainPricing(), tokenizer), 500, null, null);

        assertEquals(CostEstimate.Status.ESTABLISHED, withCached.status());
        assertCost("0.003", withCached.inputCost());   // 1000 x 0.003/1k, not 1000 x 0.0003/1k
        assertCost("0.0105", withCached.totalUsd());
        assertEquals(0, without.totalUsd().compareTo(withCached.totalUsd()), "a supplied cached rate must not change the estimate");
        assertEquals(0, without.inputCost().compareTo(withCached.inputCost()));
        assertEquals(0, without.outputCost().compareTo(withCached.outputCost()));
    }

    @Test
    void aCachedRateOfZeroOrAboveTheInputRateIsAlsoIgnoredByTheBound() {
        var tokenizer = fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND);
        for (String cached : new String[] {"0", "0.003", "0.5"}) {
            CostEstimate est = estimate(estimator(pricingWithCached(cached), tokenizer), 500, null, null);
            assertCost("0.0105", est.totalUsd());
        }
    }

    @Test
    void theEstimatorHasNoCacheHitInputAndTheEstimateCarriesNoCachedFigure() {
        // Pin the whole signature, so that adding any extra input (for example a cache-hit token count,
        // whose type name would not mention "cache") fails here and forces a conscious decision.
        java.lang.reflect.Method estimate = null;
        for (java.lang.reflect.Method m : PreExecutionCostEstimator.class.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isPublic(m.getModifiers()) && m.getName().equals("estimate")) {
                assertNull(estimate, "exactly one public estimate(...) overload is expected");
                estimate = m;
            }
        }
        org.junit.jupiter.api.Assertions.assertNotNull(estimate);
        assertEquals(
            List.of(String.class, String.class, ProviderBoundInput.class, Integer.class, Integer.class, Integer.class),
            List.of(estimate.getParameterTypes()),
            "estimate(provider, model, input, requestMaxOutput, policyMaxOutput, requestMaxReasoning) only");
        for (java.lang.reflect.RecordComponent c : CostEstimate.class.getRecordComponents()) {
            assertFalse(c.getName().toLowerCase().contains("cache"),
                "the estimate must not carry a cached figure: " + c.getName());
        }
    }

    @Test
    void aPriceReturnedForAnotherModelOrProviderIsRejectedNotUsed() {
        for (String[] ids : new String[][] {{PROVIDER, "some-other-model"}, {"some-other-provider", MODEL}}) {
            ModelPricing other = new ModelPricing(ids[0], ids[1], "pv-1", "USD",
                new BigDecimal("0.003"), new BigDecimal("0.015"), null, false, null, "cfg");
            PreExecutionCostEstimator e = new PreExecutionCostEstimator(
                (p, m) -> PricingResolution.found(other), ConversionSource.none(),
                tokenizers(fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL)));

            CostEstimate est = e.estimate(PROVIDER, MODEL, input(), 5, null, null);

            assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
            assertTrue(est.reasons().contains(CostEstimate.Reason.PRICING_INVALID));
            assertNull(est.totalUsd(), "a mis-attributed price must never produce a figure");
        }
    }

    @Test
    void aConversionForTheWrongCurrencyPairIsRejectedNotUsed() {
        PricingDefinition eur = new PricingDefinition(PROVIDER, MODEL, "pv-eur", "EUR", "0.003", "0.015", null, false, null, "cfg");
        var tokenizers = tokenizers(fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL));
        for (CurrencyConversion wrong : List.of(
                new CurrencyConversion("GBP", "USD", new BigDecimal("1.25"), "fx-1", "cfg"),
                new CurrencyConversion("EUR", "GBP", new BigDecimal("0.85"), "fx-1", "cfg"))) {
            PreExecutionCostEstimator e = new PreExecutionCostEstimator(
                pricingSource(eur), (f, t) -> ConversionResolution.found(wrong), tokenizers);

            CostEstimate est = e.estimate(PROVIDER, MODEL, input(), 5, null, null);

            assertEquals(CostEstimate.Status.NOT_ESTABLISHED, est.status());
            assertTrue(est.reasons().contains(CostEstimate.Reason.CONVERSION_UNAVAILABLE));
            assertNull(est.totalUsd());
        }
    }

    @Test
    void anAdvisoryEstimateMustCarryAFigure() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> new CostEstimate(
            CostEstimate.Status.ADVISORY, AssemblyPhase.PRE_ASSEMBLY, PROVIDER, MODEL,
            List.of(CostEstimate.Reason.TOKEN_BOUND_NOT_DEFENSIBLE),
            null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

}
