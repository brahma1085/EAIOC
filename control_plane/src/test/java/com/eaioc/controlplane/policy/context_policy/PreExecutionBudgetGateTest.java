package com.eaioc.controlplane.policy.context_policy;

import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.MODEL;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.NOW;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.PROVIDER;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.SECRET;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.TENANT;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.budget;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.clock;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.eurToUsd;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.fixedTokenizer;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.gate;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.gateRequest;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.plainPricing;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.policy;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.pricing;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.pricingSource;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.request;
import static com.eaioc.controlplane.policy.context_policy.PreExecutionFixtures.tokenizers;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.providers.profiles.AssemblyPhase;
import com.eaioc.controlplane.providers.profiles.ConversionSource;
import com.eaioc.controlplane.providers.profiles.PricingDefinition;
import com.eaioc.controlplane.providers.profiles.ProviderBoundInput;
import com.eaioc.controlplane.providers.profiles.TokenBoundClass;
import com.eaioc.controlplane.providers.profiles.TokenizerSources;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

/**
 * REM-P0.4.B-01 tests for {@link PreExecutionBudgetGate}: first-request gating with no ledger,
 * request/policy precedence, input-token and cost enforcement, and fail-closed handling of every
 * unresolved hard-budget input. Tokenizers are {@code src/test} doubles; prices are made-up.
 *
 * <p>With a 1000-token certified bound, a 500-token output cap and the fixture prices, the worst-case
 * estimate is exactly 0.0105 USD.
 */
class PreExecutionBudgetGateTest {

    private ListAppender<ILoggingEvent> logs;
    private Logger gateLog;

    @BeforeEach
    void attachLogCapture() {
        gateLog = (Logger) LoggerFactory.getLogger(PreExecutionBudgetGate.class);
        logs = new ListAppender<>();
        logs.start();
        gateLog.addAppender(logs);
    }

    @AfterEach
    void detachLogCapture() {
        gateLog.detachAppender(logs);
    }

    private static PreExecutionBudgetGate certifiedGate() {
        return gate(pricingSource(plainPricing()), fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND));
    }

    private static PreExecutionBudgetDecision evaluate(PreExecutionBudgetGate g, ControlPlaneRequest req, OptimizationPolicy p) {
        return g.evaluate(gateRequest(req, p));
    }

    private static boolean hasBlock(PreExecutionBudgetDecision d, String ruleId) {
        return d.blockingFindings().stream().anyMatch(f -> f.ruleId().equals(ruleId));
    }

    private static boolean hasWarning(PreExecutionBudgetDecision d, String ruleId) {
        return d.warnings().stream().anyMatch(f -> f.ruleId().equals(ruleId));
    }

    // ------------------------------------------------------------------ first request, no ledger

    @Test
    void aFirstRequestWithNoLedgerEntryIsGatedAndAllowed() {
        // No ledger, store or reporter exists anywhere in this test: the gate has no such dependency.
        PreExecutionBudgetDecision d = evaluate(certifiedGate(),
            request(budget(null, 500, 1.0, null)), policy(null, null, null));

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, d.outcome());
        assertTrue(d.findings().isEmpty());
        assertEquals(CostEstimate.Status.ESTABLISHED, d.estimate().status());
        assertEquals(CostEstimate.Kind.ESTIMATED, d.estimate().kind());
        assertEquals(0, new BigDecimal("0.0105").compareTo(d.estimate().totalUsd()));
        assertEquals(0, new BigDecimal("1.0").compareTo(d.limits().costCapUsd()));
        assertEquals(500L, d.limits().outputCapTokens());
        assertFalse(d.completeBoundEstablished(), "a pre-assembly ALLOW is not a complete bound");
    }

    // ------------------------------------------------------------------ cost cap

    @Test
    void costBelowAtAndAboveTheCap() {
        PreExecutionBudgetGate g = certifiedGate();

        PreExecutionBudgetDecision below = evaluate(g, request(budget(null, 500, 0.0106, null)), policy(null, null, null));
        PreExecutionBudgetDecision exactly = evaluate(g, request(budget(null, 500, 0.0105, null)), policy(null, null, null));
        PreExecutionBudgetDecision above = evaluate(g, request(budget(null, 500, 0.0104, null)), policy(null, null, null));

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, below.outcome());
        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, exactly.outcome(), "cost equal to the cap is allowed");
        assertEquals(PreExecutionBudgetDecision.Outcome.BLOCK, above.outcome());
        assertTrue(hasBlock(above, "COST_CAP_EXCEEDED"));
    }

    @Test
    void aZeroCostCapBlocksAnyNonZeroEstimate() {
        PreExecutionBudgetDecision d = evaluate(certifiedGate(),
            request(budget(null, 500, 0.0, null)), policy(null, null, null));

        assertTrue(hasBlock(d, "COST_CAP_EXCEEDED"));
    }

    // ------------------------------------------------------------------ precedence

    @Test
    void theStricterInputLimitWinsInBothDirections() {
        PreExecutionBudgetGate g = certifiedGate(); // measured input = 1000 tokens

        // request tighter than policy
        PreExecutionBudgetDecision requestTighter = evaluate(g, request(budget(900, 500, null, null)), policy(5000, null, null));
        // request looser than policy: the request cannot loosen the policy
        PreExecutionBudgetDecision requestLooser = evaluate(g, request(budget(5000, 500, null, null)), policy(900, null, null));
        PreExecutionBudgetDecision bothLoose = evaluate(g, request(budget(5000, 500, null, null)), policy(4000, null, null));

        assertTrue(hasBlock(requestTighter, "INPUT_TOKEN_LIMIT_EXCEEDED"));
        assertEquals(900L, requestTighter.limits().inputTokenLimit());
        assertTrue(hasBlock(requestLooser, "INPUT_TOKEN_LIMIT_EXCEEDED"));
        assertEquals(900L, requestLooser.limits().inputTokenLimit());
        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, bothLoose.outcome());
        assertEquals(4000L, bothLoose.limits().inputTokenLimit());
    }

    @Test
    void theEffectiveOutputCapIsTheMinimumOfRequestPolicyAndModel() {
        PreExecutionBudgetGate g = gate(pricingSource(pricing(null, false, 800L)),
            fixedTokenizer(10, TokenBoundClass.CERTIFIED_UPPER_BOUND));

        assertEquals(300L, evaluate(g, request(budget(null, 300, null, null)), policy(null, 500, null)).limits().outputCapTokens());
        assertEquals(300L, evaluate(g, request(budget(null, 500, null, null)), policy(null, 300, null)).limits().outputCapTokens());
        assertEquals(800L, evaluate(g, request(budget(null, 5000, null, null)), policy(null, 4000, null)).limits().outputCapTokens());
        assertEquals(800L, evaluate(g, request(budget(null, null, null, null)), policy(null, null, null)).limits().outputCapTokens());
    }

    // ------------------------------------------------------------------ input-token limit

    @Test
    void inputTokenLimitBoundaries() {
        PreExecutionBudgetGate g = certifiedGate(); // 1000 tokens

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW,
            evaluate(g, request(budget(1000, 500, null, null)), policy(null, null, null)).outcome(), "count equal to the limit");
        assertTrue(hasBlock(evaluate(g, request(budget(999, 500, null, null)), policy(null, null, null)),
            "INPUT_TOKEN_LIMIT_EXCEEDED"));
    }

    @Test
    void aZeroInputLimitIsValidAndBlocksAnyNonEmptyInput() {
        PreExecutionBudgetGate zeroTokens = gate(pricingSource(plainPricing()), fixedTokenizer(0, TokenBoundClass.EXACT_FOR_MODEL));
        PreExecutionBudgetGate oneToken = gate(pricingSource(plainPricing()), fixedTokenizer(1, TokenBoundClass.EXACT_FOR_MODEL));

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW,
            evaluate(zeroTokens, request(budget(0, 100, null, null)), policy(null, null, null)).outcome());
        assertTrue(hasBlock(evaluate(oneToken, request(budget(0, 100, null, null)), policy(null, null, null)),
            "INPUT_TOKEN_LIMIT_EXCEEDED"));
    }

    @Test
    void anInputLimitWithoutAnyTokenizerFailsClosedEvenWithNoCostCap() {
        PreExecutionBudgetGate g = new PreExecutionBudgetGate(new PreExecutionCostEstimator(
            pricingSource(plainPricing()), ConversionSource.none(), TokenizerSources.none()), clock());

        PreExecutionBudgetDecision d = evaluate(g, request(budget(1000, 500, null, null)), policy(null, null, null));

        assertTrue(d.blocked());
        assertTrue(hasBlock(d, "TOKENIZER_UNRESOLVED"));
    }

    // ------------------------------------------------------------------ unresolved hard-budget inputs

    @Test
    void missingPricingBlocksACostConstrainedRequest() {
        PreExecutionBudgetGate g = gate(pricingSource(), fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND));

        PreExecutionBudgetDecision d = evaluate(g, request(budget(null, 500, 1.0, null)), policy(null, null, null));

        assertTrue(d.blocked());
        assertTrue(hasBlock(d, "PRICING_NOT_FOUND"));
        assertNull(d.estimate().totalUsd(), "an unpriced request is never treated as zero cost");
    }

    @Test
    void invalidPricingBlocksACostConstrainedRequest() {
        PricingDefinition negative = new PricingDefinition(PROVIDER, MODEL, "pv-1", "USD", "-0.003", "0.015", null, false, null, "cfg");
        PricingDefinition nan = new PricingDefinition(PROVIDER, MODEL, "pv-1", "USD", "NaN", "0.015", null, false, null, "cfg");
        PricingDefinition blankVersion = new PricingDefinition(PROVIDER, MODEL, " ", "USD", "0.003", "0.015", null, false, null, "cfg");

        for (PricingDefinition bad : List.of(negative, nan, blankVersion)) {
            PreExecutionBudgetGate g = gate(pricingSource(bad), fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND));
            PreExecutionBudgetDecision d = evaluate(g, request(budget(null, 500, 1.0, null)), policy(null, null, null));
            assertTrue(hasBlock(d, "PRICING_INVALID"), String.valueOf(bad));
        }
    }

    @Test
    void anUnresolvedOutputCapBlocksACostConstrainedRequest() {
        PreExecutionBudgetDecision d = evaluate(certifiedGate(),
            request(budget(null, null, 1.0, null)), policy(null, null, null));

        assertTrue(hasBlock(d, "OUTPUT_CAP_UNRESOLVED"));
        assertNull(d.limits().outputCapTokens());
    }

    @Test
    void aReasoningModelWithoutAnAllowanceBlocksACostConstrainedRequest() {
        PreExecutionBudgetGate g = gate(pricingSource(pricing("0.012", true, null)),
            fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND));

        PreExecutionBudgetDecision blocked = evaluate(g, request(budget(null, 500, 1.0, null)), policy(null, null, null));
        PreExecutionBudgetDecision allowed = evaluate(g, request(budget(null, 500, 1.0, 200)), policy(null, null, null));

        assertTrue(hasBlock(blocked, "REASONING_ALLOWANCE_UNRESOLVED"));
        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, allowed.outcome());
        assertEquals(0, new BigDecimal("0.0129").compareTo(allowed.estimate().totalUsd()));
    }

    @Test
    void anApproximateCountIsNeverAcceptedAsAHardBound() {
        PreExecutionBudgetGate g = gate(pricingSource(plainPricing()), fixedTokenizer(1, TokenBoundClass.APPROXIMATE));

        PreExecutionBudgetDecision costCap = evaluate(g, request(budget(null, 500, 100.0, null)), policy(null, null, null));
        PreExecutionBudgetDecision inputCap = evaluate(g, request(budget(100000, 500, null, null)), policy(null, null, null));

        assertTrue(hasBlock(costCap, "TOKEN_BOUND_NOT_DEFENSIBLE"));
        assertTrue(hasBlock(inputCap, "TOKEN_BOUND_NOT_DEFENSIBLE"));
    }

    @Test
    void productionDefaultHasNoTokenizerSoEveryHardConstrainedRequestFailsClosed() {
        PreExecutionBudgetGate g = new PreExecutionBudgetGate(new PreExecutionCostEstimator(
            pricingSource(plainPricing()), ConversionSource.none(), TokenizerSources.none()), clock());

        assertTrue(hasBlock(evaluate(g, request(budget(null, 500, 100.0, null)), policy(null, null, null)), "TOKENIZER_UNRESOLVED"));
        assertTrue(hasBlock(evaluate(g, request(budget(100000, 500, null, null)), policy(null, null, null)), "TOKENIZER_UNRESOLVED"));
    }

    @Test
    void nonUsdPricingNeedsAVersionedConversionOrTheCostConstrainedRequestIsBlocked() {
        PricingDefinition eur = new PricingDefinition(PROVIDER, MODEL, "pv-eur", "EUR", "0.003", "0.015", null, false, null, "cfg");
        var tokenizer = tokenizers(fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND));
        PreExecutionBudgetGate none = new PreExecutionBudgetGate(
            new PreExecutionCostEstimator(pricingSource(eur), ConversionSource.none(), tokenizer), clock());
        PreExecutionBudgetGate converted = new PreExecutionBudgetGate(
            new PreExecutionCostEstimator(pricingSource(eur), eurToUsd("1.1"), tokenizer), clock());

        assertTrue(hasBlock(evaluate(none, request(budget(null, 500, 1.0, null)), policy(null, null, null)), "CONVERSION_UNAVAILABLE"));
        PreExecutionBudgetDecision d = evaluate(converted, request(budget(null, 500, 1.0, null)), policy(null, null, null));
        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, d.outcome());
        assertEquals("fx-2026-11-06", d.estimate().conversionVersion());
    }

    // ------------------------------------------------------------------ unconstrained requests

    @Test
    void anUnconstrainedRequestIsNotBlockedBecauseTheOptionalEstimateIsUnavailable() {
        PreExecutionBudgetGate noPricing = gate(pricingSource(), fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND));

        PreExecutionBudgetDecision d = evaluate(noPricing, request(budget(null, null, null, null)), policy(null, null, null));

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, d.outcome());
        assertTrue(hasWarning(d, "ADVISORY_ESTIMATE_NOT_ESTABLISHED"), "WARNING-only ALLOWs with the warning present");
        assertTrue(d.blockingFindings().isEmpty());
        assertEquals(Level.WARN, logs.list.get(0).getLevel());
    }

    @Test
    void anUnconstrainedRequestWithAnApproximateCountIsAllowedWithALabelledAdvisoryWarning() {
        PreExecutionBudgetGate g = gate(pricingSource(plainPricing()), fixedTokenizer(1000, TokenBoundClass.APPROXIMATE));

        PreExecutionBudgetDecision d = evaluate(g, request(budget(null, 500, null, null)), policy(null, null, null));

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, d.outcome());
        assertTrue(hasWarning(d, "ADVISORY_ESTIMATE_APPROXIMATE"));
        assertEquals(CostEstimate.Status.ADVISORY, d.estimate().status());
    }

    @Test
    void anUnconstrainedRequestWithAnEstablishedEstimateAllowsWithNoFindings() {
        PreExecutionBudgetDecision d = evaluate(certifiedGate(), request(budget(null, 500, null, null)), policy(null, null, null));

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, d.outcome());
        assertTrue(d.findings().isEmpty());
        assertEquals(Level.INFO, logs.list.get(0).getLevel());
    }

    @Test
    void aNullBudgetConstraintsRequestIsUnconstrained() {
        PreExecutionBudgetDecision d = evaluate(certifiedGate(), request(null), policy(null, null, null));

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, d.outcome());
    }

    // ------------------------------------------------------------------ the policy

    @Test
    void aMissingPolicyBlocksWithoutAFabricatedViolation() {
        PreExecutionBudgetDecision d = evaluate(certifiedGate(), request(budget(null, 500, 1.0, null)), null);

        assertTrue(d.blocked());
        assertTrue(hasBlock(d, "POLICY_MISSING"));
        assertTrue(d.violations().isEmpty(), "HD-CG-P0.4-03: a missing policy is never a PolicyViolation");
        assertNull(d.estimate());
    }

    @Test
    void anExpiredPolicyBlocksAndTheBoundaryIsExclusive() {
        PreExecutionBudgetGate g = certifiedGate();
        ControlPlaneRequest req = request(budget(null, 500, null, null));

        PreExecutionBudgetDecision expired = evaluate(g, req,
            policy(TENANT, "policy-1", null, null, null, NOW.minusSeconds(7200), NOW.minusSeconds(1)));
        PreExecutionBudgetDecision atUntil = evaluate(g, req,
            policy(TENANT, "policy-1", null, null, null, NOW.minusSeconds(7200), NOW));
        PreExecutionBudgetDecision beforeUntil = evaluate(g, req,
            policy(TENANT, "policy-1", null, null, null, NOW.minusSeconds(7200), NOW.plusSeconds(1)));
        PreExecutionBudgetDecision noEnd = evaluate(g, req,
            policy(TENANT, "policy-1", null, null, null, NOW.minusSeconds(7200), null));

        assertTrue(hasBlock(expired, "POLICY_EXPIRED"));
        assertTrue(hasBlock(atUntil, "POLICY_EXPIRED"), "now at effective_until is expired");
        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, beforeUntil.outcome());
        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, noEnd.outcome());
        assertEquals("policy-1", expired.violations().get(0).policyId());
        assertEquals(PolicyViolation.Severity.BLOCK, expired.violations().get(0).severity());
    }

    @Test
    void aPolicyNotYetInForceBlocksAndTheStartBoundaryIsInclusive() {
        PreExecutionBudgetGate g = certifiedGate();
        ControlPlaneRequest req = request(budget(null, 500, null, null));

        PreExecutionBudgetDecision future = evaluate(g, req,
            policy(TENANT, "policy-1", null, null, null, NOW.plusSeconds(1), null));
        PreExecutionBudgetDecision exactlyNow = evaluate(g, req,
            policy(TENANT, "policy-1", null, null, null, NOW, null));

        assertTrue(hasBlock(future, "POLICY_NOT_YET_EFFECTIVE"));
        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, exactlyNow.outcome());
    }

    @Test
    void aPolicyWhoseWindowEndsBeforeItStartsIsInvalid() {
        PreExecutionBudgetDecision d = evaluate(certifiedGate(), request(budget(null, 500, null, null)),
            policy(TENANT, "policy-1", null, null, null, NOW.plusSeconds(10), NOW.minusSeconds(10)));

        assertTrue(hasBlock(d, "POLICY_INVALID"));
    }

    @Test
    void aTenantMismatchedPolicyBlocksAndItsIdIsNeverExposed() {
        String foreignPolicyId = "FOREIGN-POLICY-ID-9c1";
        OptimizationPolicy foreign = policy("tenant-b", foreignPolicyId, 5000, 800, null,
            NOW.minusSeconds(60), NOW.plusSeconds(60));

        PreExecutionBudgetDecision d = evaluate(certifiedGate(), request(budget(null, 500, 1.0, null)), foreign);

        assertTrue(d.blocked());
        assertTrue(hasBlock(d, "POLICY_TENANT_MISMATCH"));
        assertTrue(d.violations().isEmpty());
        assertNull(d.estimate());
        for (var finding : d.findings()) {
            assertNull(finding.policyId());
            assertFalse(finding.message().contains(foreignPolicyId));
        }
        assertFalse(d.toString().contains(foreignPolicyId));
        for (ILoggingEvent event : logs.list) {
            assertFalse(event.getFormattedMessage().contains(foreignPolicyId), "a foreign policy id must never be logged");
        }
    }

    @Test
    void thePolicyOfTheRequestsOwnTenantApplies() {
        OptimizationPolicy own = policy(TENANT, "policy-own", 5000, null, null, NOW.minusSeconds(60), NOW.plusSeconds(60));
        OptimizationPolicy other = policy("tenant-b", "policy-other", 5000, null, null, NOW.minusSeconds(60), NOW.plusSeconds(60));
        PreExecutionBudgetGate g = certifiedGate();
        ControlPlaneRequest req = request(budget(null, 500, null, null));

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, evaluate(g, req, own).outcome());
        assertEquals(PreExecutionBudgetDecision.Outcome.BLOCK, evaluate(g, req, other).outcome());
    }

    @Test
    void organizationIsNeitherComparedNorABoundary() {
        // The fixture policy and request both use org-1; a different organization on the policy is
        // ignored: only the tenant is compared and no organization semantics are applied.
        OptimizationPolicy p = policy(TENANT, "policy-1", null, null, null, NOW.minusSeconds(60), NOW.plusSeconds(60));
        OptimizationPolicy otherOrg = new OptimizationPolicy(
            p.policyId(), p.policyVersion(), p.schemaVersion(), p.tenantId(), "some-other-org",
            p.effectiveFrom(), p.effectiveUntil(), p.enabledStages(), p.disabledStages(), p.optimizationDepth(),
            p.requireNetSavings(), p.modelAllowlist(), p.modelDenylist(), p.defaultModelId(), p.cascadeEnabled(),
            p.maxInputTokens(), p.maxOutputTokens(), p.maxCostPerRequest(), p.maxMonthlyCost(),
            p.maxE2eLatencyMs(), p.maxOptimizationOverheadMs(), p.minQualityScore(), p.minTaskSuccessRate(),
            p.maxRegressionDelta(), p.exactCacheEnabled(), p.semanticCacheEnabled(), p.semanticSimilarityThreshold(),
            p.cachePiiProhibited(), p.piiHandling(), p.dataResidency(), p.complianceFrameworks(), p.rolloutPct(),
            p.shadowMode(), p.createdBy(), p.approvedBy(), p.changeReason());

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW,
            evaluate(certifiedGate(), request(budget(null, 500, null, null)), otherOrg).outcome());
    }

    @Test
    void structurallyInvalidPolicyValuesBlock() {
        PreExecutionBudgetGate g = certifiedGate();
        ControlPlaneRequest req = request(budget(null, 500, null, null));

        assertTrue(hasBlock(evaluate(g, req, policy(-1, null, null)), "POLICY_INVALID"));
        assertTrue(hasBlock(evaluate(g, req, policy(null, 0, null)), "POLICY_INVALID"));
        assertTrue(hasBlock(evaluate(g, req, policy(null, -3, null)), "POLICY_INVALID"));
        assertTrue(hasBlock(evaluate(g, req, policy(null, null, Double.NaN)), "POLICY_INVALID"));
        assertTrue(hasBlock(evaluate(g, req, policy(null, null, Double.POSITIVE_INFINITY)), "POLICY_INVALID"));
        assertTrue(hasBlock(evaluate(g, req, policy(null, null, -0.5)), "POLICY_INVALID"));
    }

    @Test
    void afterAPolicyFailureItsLimitsAreNotUsed() {
        PreExecutionBudgetDecision d = evaluate(certifiedGate(), request(budget(null, 500, 1.0, null)),
            policy(TENANT, "policy-1", 99999, 99999, null, NOW.minusSeconds(7200), NOW.minusSeconds(1)));

        assertTrue(d.blocked());
        assertNull(d.limits().inputTokenLimit());
        assertNull(d.limits().outputCapTokens());
        assertNull(d.estimate());
    }

    // ------------------------------------------------------------------ Request A: policy cost cap currency

    @Test
    void aPolicyCostCapWithNoEstablishedCurrencyBlocksAndIsNeverAssumedUsdOrIgnored() {
        // The estimate (0.0105 USD) is far below the cap value, yet the cap must not be compared or ignored.
        PreExecutionBudgetDecision d = evaluate(certifiedGate(), request(budget(null, 500, null, null)),
            policy(null, null, 1000000.0));

        assertTrue(d.blocked());
        assertTrue(hasBlock(d, "POLICY_COST_CAP_CURRENCY_UNESTABLISHED"));
        assertEquals("policy-1", d.violations().get(0).policyId());
        assertNull(d.limits().costCapUsd(), "no cap value was adopted from the policy");
    }

    @Test
    void aPolicyCostCapDoesNotLoosenOrReplaceTheRequestsUsdCap() {
        PreExecutionBudgetDecision d = evaluate(certifiedGate(), request(budget(null, 500, 1.0, null)),
            policy(null, null, 1000000.0));

        assertTrue(hasBlock(d, "POLICY_COST_CAP_CURRENCY_UNESTABLISHED"));
        assertEquals(0, new BigDecimal("1.0").compareTo(d.limits().costCapUsd()), "only the request's USD cap is a comparison value");
    }

    // ------------------------------------------------------------------ the request's own limits

    @Test
    void malformedRequestLimitsBlock() {
        PreExecutionBudgetGate g = certifiedGate();
        OptimizationPolicy p = policy(null, null, null);

        for (var bad : List.of(
                budget(-1, null, null, null), budget(null, 0, null, null), budget(null, -4, null, null),
                budget(null, null, Double.NaN, null), budget(null, null, -1.0, null),
                budget(null, null, Double.NEGATIVE_INFINITY, null), budget(null, null, null, -1))) {
            PreExecutionBudgetDecision d = evaluate(g, request(bad), p);
            assertTrue(hasBlock(d, "INVALID_REQUEST_LIMIT"), String.valueOf(bad));
            assertTrue(d.violations().isEmpty(), "a request-level problem has no governing policy id");
        }
    }

    // ------------------------------------------------------------------ BLOCK dominates

    @Test
    void blockDominatesWarningInTheDecisionType() {
        var block = new PreExecutionBudgetDecision.Finding("B", PreExecutionBudgetDecision.Severity.BLOCK, "m", null);
        var warn = new PreExecutionBudgetDecision.Finding("W", PreExecutionBudgetDecision.Severity.WARNING, "m", null);
        var none = PreExecutionBudgetDecision.EffectiveLimits.none();

        PreExecutionBudgetDecision both = new PreExecutionBudgetDecision(
            PreExecutionBudgetDecision.Outcome.BLOCK, AssemblyPhase.PRE_ASSEMBLY, List.of(warn, block), null, none);
        PreExecutionBudgetDecision warnOnly = new PreExecutionBudgetDecision(
            PreExecutionBudgetDecision.Outcome.ALLOW, AssemblyPhase.PRE_ASSEMBLY, List.of(warn), null, none);

        assertTrue(both.blocked());
        assertEquals(1, both.warnings().size());
        assertFalse(warnOnly.blocked());
        assertThrows(IllegalArgumentException.class, () -> new PreExecutionBudgetDecision(
            PreExecutionBudgetDecision.Outcome.ALLOW, AssemblyPhase.PRE_ASSEMBLY, List.of(warn, block), null, none));
        assertThrows(IllegalArgumentException.class, () -> new PreExecutionBudgetDecision(
            PreExecutionBudgetDecision.Outcome.BLOCK, AssemblyPhase.PRE_ASSEMBLY, List.of(warn), null, none));
    }

    // ------------------------------------------------------------------ assembly phase

    @Test
    void onlyAPostAssemblyDefensibleAllowIsACompleteBound() {
        PreExecutionBudgetGate g = certifiedGate();
        ControlPlaneRequest req = request(budget(null, 500, 1.0, null));
        ProviderBoundInput post = new ProviderBoundInput(AssemblyPhase.POST_ASSEMBLY, "", "", "hello", "context", List.of(), 0);

        PreExecutionBudgetDecision pre = g.evaluate(new PreExecutionBudgetRequest(req, PROVIDER, MODEL, PreExecutionFixtures.input(), policy(null, null, null)));
        PreExecutionBudgetDecision postDecision = g.evaluate(new PreExecutionBudgetRequest(req, PROVIDER, MODEL, post, policy(null, null, null)));

        assertEquals(AssemblyPhase.PRE_ASSEMBLY, pre.phase());
        assertFalse(pre.completeBoundEstablished());
        assertEquals(AssemblyPhase.POST_ASSEMBLY, postDecision.phase());
        assertTrue(postDecision.completeBoundEstablished());
    }

    @Test
    void providerAndModelAreExplicitCallerInput() {
        assertThrows(IllegalArgumentException.class, () -> new PreExecutionBudgetRequest(
            request(budget(null, null, null, null)), " ", MODEL, PreExecutionFixtures.input(), null));
        assertThrows(IllegalArgumentException.class, () -> new PreExecutionBudgetRequest(
            request(budget(null, null, null, null)), PROVIDER, null, PreExecutionFixtures.input(), null));
    }

    // ------------------------------------------------------------------ observability

    @Test
    void everyCallLogsExactlyOneLineWithIdentifiersAndNeverContent() {
        ControlPlaneRequest req = request("tenant-a", "request-77", budget(null, 500, 1.0, null), SECRET, SECRET);
        ProviderBoundInput secretInput = new ProviderBoundInput(AssemblyPhase.PRE_ASSEMBLY, SECRET, SECRET, SECRET, "", List.of(SECRET), 0);
        PreExecutionBudgetGate g = certifiedGate();

        g.evaluate(new PreExecutionBudgetRequest(req, PROVIDER, MODEL, secretInput, policy(null, null, null)));
        g.evaluate(new PreExecutionBudgetRequest(req, PROVIDER, MODEL, secretInput, null));
        g.evaluate(new PreExecutionBudgetRequest(req, PROVIDER, MODEL, secretInput, policy(null, null, 5.0)));

        assertEquals(3, logs.list.size());
        for (ILoggingEvent event : logs.list) {
            String line = event.getFormattedMessage();
            assertTrue(line.contains("tenant_id=tenant-a"), line);
            assertTrue(line.contains("request_id=request-77"), line);
            assertTrue(line.contains("component_id=PRE-EXECUTION-BUDGET-GATE"), line);
            assertFalse(line.contains(SECRET), "log lines must never carry request content");
        }
        assertEquals(Level.INFO, logs.list.get(0).getLevel());
        assertEquals(Level.ERROR, logs.list.get(1).getLevel());
        assertEquals(Level.ERROR, logs.list.get(2).getLevel());
        assertTrue(logs.list.get(1).getFormattedMessage().contains("event_type=PRE_EXECUTION_BUDGET_BLOCKED"));
        assertTrue(logs.list.get(0).getFormattedMessage().contains("event_type=PRE_EXECUTION_BUDGET_ALLOWED"));
    }

    @Test
    void theSanitizedUserTextAndSystemAndDeveloperInstructionsReachTheTokenizer() {
        ControlPlaneRequest req = request(TENANT, "request-2", budget(null, 10, null, null), "SYSTEM!", "DEV");
        ProviderBoundInput built = ProviderBoundInputs.forPreAssembly(req, "sanitized text", 7);

        assertEquals(AssemblyPhase.PRE_ASSEMBLY, built.phase());
        assertEquals("SYSTEM!", built.systemInstructions());
        assertEquals("DEV", built.developerInstructions());
        assertEquals("sanitized text", built.sanitizedUserInput());
        assertEquals("", built.assembledContext());
        assertEquals(7L, built.assemblyOverheadTokens());

        ControlPlaneRequest noInstructions = request(TENANT, "request-3", null, null, null);
        assertEquals("", ProviderBoundInputs.forPreAssembly(noInstructions, "x", 0).systemInstructions());
        ProviderBoundInput post = ProviderBoundInputs.forPostAssembly(req, "sanitized text", "ctx", List.of("extra"), 0);
        assertEquals(AssemblyPhase.POST_ASSEMBLY, post.phase());
        assertEquals("ctx", post.assembledContext());
        assertEquals(List.of("extra"), post.otherProviderBoundContent());
    }

    @Test
    void theGateIsDeterministicAndHoldsNoStateBetweenCalls() {
        PreExecutionBudgetGate g = certifiedGate();
        ControlPlaneRequest req = request(budget(null, 500, 0.0105, null));
        OptimizationPolicy p = policy(null, null, null);

        PreExecutionBudgetDecision first = evaluate(g, req, p);
        PreExecutionBudgetDecision second = evaluate(g, req, p);

        assertNotNull(first.estimate());
        assertEquals(first.outcome(), second.outcome());
        assertEquals(first.estimate().totalUsd(), second.estimate().totalUsd());
    }

    @Test
    void theClockIsInjectedAndNotAmbient() {
        PreExecutionBudgetGate later = new PreExecutionBudgetGate(
            PreExecutionFixtures.estimator(pricingSource(plainPricing()), fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL)),
            java.time.Clock.fixed(Instant.parse("2030-01-01T00:00:00Z"), java.time.ZoneOffset.UTC));

        // the fixture policy expires at NOW + 1h, so at the injected 2030 clock it is expired
        PreExecutionBudgetDecision d = evaluate(later, request(budget(null, 500, null, null)), policy(null, null, null));

        assertTrue(hasBlock(d, "POLICY_EXPIRED"));
    }

    // ------------------------------------------------------------------ faulty collaborators fail closed at the gate

    @Test
    void aFailingPricingOrTokenizerOrConversionSourceYieldsABlockWithOneLogLineNotAnException() {
        PricingDefinition eur = new PricingDefinition(PROVIDER, MODEL, "pv-eur", "EUR", "0.003", "0.015", null, false, null, "cfg");
        var goodTokenizers = tokenizers(fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND));

        PreExecutionBudgetGate pricingDown = new PreExecutionBudgetGate(new PreExecutionCostEstimator(
            (p, m) -> { throw new IllegalStateException("pricing down"); }, ConversionSource.none(), goodTokenizers), clock());
        PreExecutionBudgetGate tokenizerDown = new PreExecutionBudgetGate(new PreExecutionCostEstimator(
            pricingSource(plainPricing()), ConversionSource.none(),
            (p, m) -> { throw new IllegalStateException("tokenizers down"); }), clock());
        PreExecutionBudgetGate conversionDown = new PreExecutionBudgetGate(new PreExecutionCostEstimator(
            pricingSource(eur), (f, t) -> { throw new IllegalStateException("fx down"); }, goodTokenizers), clock());

        assertTrue(hasBlock(evaluate(pricingDown, request(budget(null, 500, 1.0, null)), policy(null, null, null)), "PRICING_INVALID"));
        assertTrue(hasBlock(evaluate(tokenizerDown, request(budget(1000, 500, null, null)), policy(null, null, null)), "TOKENIZER_FAILED"));
        assertTrue(hasBlock(evaluate(conversionDown, request(budget(null, 500, 1.0, null)), policy(null, null, null)), "CONVERSION_UNAVAILABLE"));
        assertEquals(3, logs.list.size(), "each failed call still logs exactly one line");
    }

    @Test
    void aTokenizerMeasuringTheWrongProviderBlocksAHardConstrainedRequest() {
        var wrong = (com.eaioc.controlplane.providers.profiles.ModelTokenizer) in ->
            new com.eaioc.controlplane.providers.profiles.TokenMeasurement(
                "t", "1", "some-other-provider", MODEL, 10, TokenBoundClass.EXACT_FOR_MODEL);
        PreExecutionBudgetGate g = gate(pricingSource(plainPricing()), wrong);

        assertTrue(hasBlock(evaluate(g, request(budget(null, 500, 1.0, null)), policy(null, null, null)), "TOKENIZER_FAILED"));
    }

    @Test
    void anInvalidConversionBlocksThroughTheGate() {
        PricingDefinition eur = new PricingDefinition(PROVIDER, MODEL, "pv-eur", "EUR", "0.003", "0.015", null, false, null, "cfg");
        PreExecutionBudgetGate g = new PreExecutionBudgetGate(new PreExecutionCostEstimator(
            pricingSource(eur), eurToUsd("0"), tokenizers(fixedTokenizer(10, TokenBoundClass.EXACT_FOR_MODEL))), clock());

        assertTrue(hasBlock(evaluate(g, request(budget(null, 500, 1.0, null)), policy(null, null, null)), "CONVERSION_UNAVAILABLE"));
    }

    // ------------------------------------------------------------------ overhead boundary and deduplication

    @Test
    void theDeclaredAssemblyOverheadCountsTowardTheInputLimitBoundary() {
        PreExecutionBudgetGate g = gate(pricingSource(plainPricing()), fixedTokenizer(950, TokenBoundClass.CERTIFIED_UPPER_BOUND));
        ProviderBoundInput withOverhead = new ProviderBoundInput(AssemblyPhase.PRE_ASSEMBLY, "", "", "hello", "", List.of(), 50);

        PreExecutionBudgetDecision atLimit = g.evaluate(new PreExecutionBudgetRequest(
            request(budget(1000, 500, null, null)), PROVIDER, MODEL, withOverhead, policy(null, null, null)));
        PreExecutionBudgetDecision overLimit = g.evaluate(new PreExecutionBudgetRequest(
            request(budget(999, 500, null, null)), PROVIDER, MODEL, withOverhead, policy(null, null, null)));

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, atLimit.outcome(), "950 measured + 50 overhead == 1000");
        assertTrue(hasBlock(overLimit, "INPUT_TOKEN_LIMIT_EXCEEDED"));
    }

    @Test
    void aRequestBreakingBothTheCostCapAndTheInputLimitReportsBothWithoutDuplicates() {
        PreExecutionBudgetGate g = certifiedGate(); // 1000 tokens, estimate 0.0105

        PreExecutionBudgetDecision d = evaluate(g, request(budget(500, 500, 0.001, null)), policy(null, null, null));

        assertTrue(hasBlock(d, "COST_CAP_EXCEEDED"));
        assertTrue(hasBlock(d, "INPUT_TOKEN_LIMIT_EXCEEDED"));
        assertEquals(2, d.blockingFindings().size());
    }

    @Test
    void sharedTokenReasonsAreReportedOnceWhenBothConstraintsNeedTheSameBound() {
        PreExecutionBudgetGate g = gate(pricingSource(plainPricing()), fixedTokenizer(1, TokenBoundClass.APPROXIMATE));

        PreExecutionBudgetDecision d = evaluate(g, request(budget(100, 500, 1.0, null)), policy(null, null, null));

        long count = d.blockingFindings().stream().filter(f -> f.ruleId().equals("TOKEN_BOUND_NOT_DEFENSIBLE")).count();
        assertEquals(1, count);
    }

    // ------------------------------------------------------------------ a finding is attributed to a policy only when the policy imposes it

    @Test
    void aBreachOfTheRequestOwnCapIsNotAttributedToThePolicy() {
        PreExecutionBudgetDecision d = evaluate(certifiedGate(), request(budget(null, 500, 0.001, null)), policy(null, null, null));

        assertTrue(hasBlock(d, "COST_CAP_EXCEEDED"));
        assertTrue(d.violations().isEmpty(), "the request USD cap is not a policy violation");
    }

    @Test
    void configurationProblemsAreNotAttributedToThePolicy() {
        PreExecutionBudgetGate noPricing = gate(pricingSource(), fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND));
        PreExecutionBudgetGate noTokenizer = new PreExecutionBudgetGate(new PreExecutionCostEstimator(
            pricingSource(plainPricing()), ConversionSource.none(), TokenizerSources.none()), clock());

        PreExecutionBudgetDecision missingPrice = evaluate(noPricing, request(budget(null, 500, 1.0, null)), policy(null, null, null));
        PreExecutionBudgetDecision missingTokenizer = evaluate(noTokenizer, request(budget(1000, 500, null, null)), policy(null, null, null));

        assertTrue(missingPrice.blocked());
        assertTrue(missingPrice.violations().isEmpty());
        assertTrue(missingTokenizer.blocked());
        assertTrue(missingTokenizer.violations().isEmpty());
    }

    @Test
    void anInputLimitIsAttributedToThePolicyOnlyWhenThePolicyImposesIt() {
        PreExecutionBudgetGate g = certifiedGate(); // 1000 tokens

        PreExecutionBudgetDecision policyLimit = evaluate(g, request(budget(null, 500, null, null)), policy(900, null, null));
        PreExecutionBudgetDecision requestLimit = evaluate(g, request(budget(900, 500, null, null)), policy(5000, null, null));

        assertTrue(hasBlock(policyLimit, "INPUT_TOKEN_LIMIT_EXCEEDED"));
        assertEquals(1, policyLimit.violations().size());
        assertEquals("policy-1", policyLimit.violations().get(0).policyId());
        assertEquals("INPUT_TOKEN_LIMIT_EXCEEDED", policyLimit.violations().get(0).ruleId());
        assertTrue(hasBlock(requestLimit, "INPUT_TOKEN_LIMIT_EXCEEDED"));
        assertTrue(requestLimit.violations().isEmpty(), "the stricter limit here is the request own");
    }

    @Test
    void advisoryWarningsCarryNoPolicyAttribution() {
        PreExecutionBudgetGate noPricing = gate(pricingSource(), fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND));

        PreExecutionBudgetDecision d = evaluate(noPricing, request(budget(null, null, null, null)), policy(null, null, null));

        assertTrue(hasWarning(d, "ADVISORY_ESTIMATE_NOT_ESTABLISHED"));
        assertTrue(d.violations().isEmpty());
    }

    @Test
    void anInputOnlyConstraintWithNoPricingIsAllowedWithoutAnAdvisoryFinding() {
        PreExecutionBudgetGate noPricing = gate(pricingSource(), fixedTokenizer(100, TokenBoundClass.CERTIFIED_UPPER_BOUND));

        PreExecutionBudgetDecision d = evaluate(noPricing, request(budget(1000, 500, null, null)), policy(null, null, null));

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, d.outcome());
        assertTrue(d.findings().isEmpty(), "no cost cap applies, so an unavailable price is not a finding");
    }

    @Test
    void aCostCapBetweenTheCachedAndUncachedFiguresStillBlocksBecauseNoCacheHitIsAssumed() {
        PricingDefinition withCached = new PricingDefinition(PROVIDER, MODEL, "pv-1", "USD", "0.003", "0.015",
            "0.0003", null, false, null, "test-config-v1");
        PreExecutionBudgetGate g = gate(pricingSource(withCached), fixedTokenizer(1000, TokenBoundClass.CERTIFIED_UPPER_BOUND));

        // uncached worst case 0.0105; a (forbidden) cache-hit assumption would give 0.0078
        PreExecutionBudgetDecision d = evaluate(g, request(budget(null, 500, 0.009, null)), policy(null, null, null));

        assertEquals(PreExecutionBudgetDecision.Outcome.BLOCK, d.outcome());
        assertTrue(hasBlock(d, "COST_CAP_EXCEEDED"));
        assertEquals(0, new BigDecimal("0.0105").compareTo(d.estimate().totalUsd()));
    }

    @Test
    void anAllowWithoutAnEstablishedEstimateIsNeverReportedAsACompleteBound() {
        PreExecutionBudgetGate noPricing = gate(pricingSource(), fixedTokenizer(100, TokenBoundClass.CERTIFIED_UPPER_BOUND));
        ProviderBoundInput post = new ProviderBoundInput(AssemblyPhase.POST_ASSEMBLY, "", "", "hello", "ctx", List.of(), 0);

        PreExecutionBudgetDecision d = noPricing.evaluate(new PreExecutionBudgetRequest(
            request(budget(1000, 500, null, null)), PROVIDER, MODEL, post, policy(null, null, null)));

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, d.outcome());
        assertEquals(AssemblyPhase.POST_ASSEMBLY, d.phase());
        assertFalse(d.completeBoundEstablished(), "no established estimate, so no complete bound");
    }

    @Test
    void anAdvisoryFigureIsNeverLoggedUnderTheEstimateKey() {
        PreExecutionBudgetGate approximate = gate(pricingSource(plainPricing()), fixedTokenizer(100, TokenBoundClass.APPROXIMATE));

        PreExecutionBudgetDecision d = evaluate(approximate, request(budget(null, 500, null, null)), policy(null, null, null));

        assertEquals(PreExecutionBudgetDecision.Outcome.ALLOW, d.outcome());
        assertEquals(CostEstimate.Status.ADVISORY, d.estimate().status());
        String line = logs.list.get(logs.list.size() - 1).getFormattedMessage();
        assertTrue(line.contains("advisory_usd"), line);
        assertFalse(line.contains("estimated_usd"), line);
    }

    @Test
    void anEstablishedFigureIsLoggedUnderTheEstimateKey() {
        evaluate(certifiedGate(), request(budget(null, 500, 1.0, null)), policy(null, null, null));

        String line = logs.list.get(logs.list.size() - 1).getFormattedMessage();
        assertTrue(line.contains("estimated_usd"), line);
        assertFalse(line.contains("advisory_usd"), line);
    }

    @Test
    void theDecisionRecordsTheEstimatePhase() {
        ProviderBoundInput post = new ProviderBoundInput(AssemblyPhase.POST_ASSEMBLY, "", "", "hello", "ctx", List.of(), 0);

        PreExecutionBudgetDecision d = certifiedGate().evaluate(new PreExecutionBudgetRequest(
            request(budget(null, 500, 1.0, null)), PROVIDER, MODEL, post, policy(null, null, null)));

        assertEquals(AssemblyPhase.POST_ASSEMBLY, d.estimate().phase());
        assertEquals(AssemblyPhase.POST_ASSEMBLY, d.phase());
    }

}
