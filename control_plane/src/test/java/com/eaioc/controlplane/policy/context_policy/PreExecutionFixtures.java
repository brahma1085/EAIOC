package com.eaioc.controlplane.policy.context_policy;

import com.eaioc.controlplane.core.schemas.BudgetConstraints;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.core.schemas.InstructionContext;
import com.eaioc.controlplane.core.schemas.LatencyRequirements;
import com.eaioc.controlplane.core.schemas.QualityRequirements;
import com.eaioc.controlplane.core.schemas.RequestType;
import com.eaioc.controlplane.core.schemas.SecurityClassification;
import com.eaioc.controlplane.providers.profiles.AssemblyPhase;
import com.eaioc.controlplane.providers.profiles.ConversionSource;
import com.eaioc.controlplane.providers.profiles.ConfiguredConversionSource;
import com.eaioc.controlplane.providers.profiles.ConfiguredPricingSource;
import com.eaioc.controlplane.providers.profiles.CurrencyConversionDefinition;
import com.eaioc.controlplane.providers.profiles.ModelTokenizer;
import com.eaioc.controlplane.providers.profiles.PricingDefinition;
import com.eaioc.controlplane.providers.profiles.ProviderBoundInput;
import com.eaioc.controlplane.providers.profiles.TokenBoundClass;
import com.eaioc.controlplane.providers.profiles.TokenMeasurement;
import com.eaioc.controlplane.providers.profiles.TokenizerSource;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * TEST-ONLY fixtures for the REM-P0.4.B-01 tests. Every tokenizer here is a deterministic test
 * double declared in {@code src/test}; there is no production tokenizer, and nothing here is a
 * measurement of any real provider or model. Prices are made-up test numbers.
 */
final class PreExecutionFixtures {

    static final String PROVIDER = "test-provider";
    static final String MODEL = "test-model";
    static final String TENANT = "tenant-a";
    static final String SECRET = "SECRET-CONTENT-4f2a91";
    static final Instant NOW = Instant.parse("2026-11-06T12:00:00Z");

    private PreExecutionFixtures() {
    }

    static Clock clock() {
        return Clock.fixed(NOW, ZoneOffset.UTC);
    }

    // ---------------------------------------------------------------- pricing

    /** USD pricing: input 0.003 and output 0.015 per 1k tokens, optional reasoning rate. */
    static PricingDefinition pricing(String reasoningRate, boolean supportsReasoning, Long outputLimit) {
        return new PricingDefinition(PROVIDER, MODEL, "pv-1", "USD", "0.003", "0.015", reasoningRate,
            supportsReasoning, outputLimit, "test-config-v1");
    }

    static PricingDefinition plainPricing() {
        return pricing(null, false, null);
    }

    static ConfiguredPricingSource pricingSource(PricingDefinition... definitions) {
        return new ConfiguredPricingSource(List.of(definitions));
    }

    static ConversionSource eurToUsd(String rate) {
        return new ConfiguredConversionSource(List.of(
            new CurrencyConversionDefinition("EUR", "USD", rate, "fx-2026-11-06", "test-fx-config")));
    }

    // ---------------------------------------------------------------- tokenizers (test doubles)

    static ModelTokenizer fixedTokenizer(long count, TokenBoundClass boundClass) {
        return input -> new TokenMeasurement("test-tokenizer", "1.0", PROVIDER, MODEL, count, boundClass);
    }

    /** Counts characters of every provider-bound part, so inclusion of each part is observable. */
    static ModelTokenizer charTokenizer() {
        return input -> {
            long chars = input.systemInstructions().length()
                + input.developerInstructions().length()
                + input.sanitizedUserInput().length()
                + input.assembledContext().length()
                + input.otherProviderBoundContent().stream().mapToLong(String::length).sum();
            return new TokenMeasurement("char-tokenizer", "1.0", PROVIDER, MODEL, chars,
                TokenBoundClass.CERTIFIED_UPPER_BOUND);
        };
    }

    static TokenizerSource tokenizers(ModelTokenizer tokenizer) {
        return (providerId, modelId) ->
            PROVIDER.equals(providerId) && MODEL.equals(modelId) ? Optional.of(tokenizer) : Optional.empty();
    }

    static PreExecutionCostEstimator estimator(ConfiguredPricingSource pricing, ModelTokenizer tokenizer) {
        return new PreExecutionCostEstimator(pricing, ConversionSource.none(), tokenizers(tokenizer));
    }

    static PreExecutionBudgetGate gate(ConfiguredPricingSource pricing, ModelTokenizer tokenizer) {
        return new PreExecutionBudgetGate(estimator(pricing, tokenizer), clock());
    }

    // ---------------------------------------------------------------- request, input, policy

    static BudgetConstraints budget(Integer maxInput, Integer maxOutput, Double maxCostUsd, Integer maxReasoning) {
        return new BudgetConstraints(maxInput, maxOutput, maxCostUsd, maxReasoning);
    }

    static ControlPlaneRequest request(String tenantId, String requestId, BudgetConstraints budget,
            String systemInstruction, String developerInstruction) {
        InstructionContext system = systemInstruction == null ? null : new InstructionContext(
            systemInstruction, InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE, 8, null);
        InstructionContext developer = developerInstruction == null ? null : new InstructionContext(
            developerInstruction, InstructionContext.Type.DEVELOPER, InstructionContext.Stability.STABLE, 8, null);
        return new ControlPlaneRequest(
            "1.0.0", requestId, "corr-" + requestId, tenantId, "org-1",
            "app-test", null, null, null, "task-test", null, 0,
            RequestType.GENERIC_LLM,
            "the original user message", system, developer, null,
            new QualityRequirements(0.9, QualityRequirements.QualityTier.STANDARD, false, true),
            new LatencyRequirements(2000, 500, true),
            budget,
            new SecurityClassification(SecurityClassification.Level.INTERNAL, false, null, null),
            null, null,
            false,
            Map.of(), NOW, null);
    }

    static ControlPlaneRequest request(BudgetConstraints budget) {
        return request(TENANT, "request-1", budget, null, null);
    }

    static ProviderBoundInput input() {
        return new ProviderBoundInput(AssemblyPhase.PRE_ASSEMBLY, "", "", "hello", "", List.of(), 0L);
    }

    static PreExecutionBudgetRequest gateRequest(ControlPlaneRequest request, OptimizationPolicy policy) {
        return new PreExecutionBudgetRequest(request, PROVIDER, MODEL, input(), policy);
    }

    static OptimizationPolicy policy(String tenantId, String policyId, Integer maxInput, Integer maxOutput,
            Double maxCost, Instant from, Instant until) {
        return new OptimizationPolicy(
            policyId, "1.0.0", "1.0.0", tenantId, "org-1",
            from, until,
            List.of(), List.of(), OptimizationPolicy.OptimizationDepth.STANDARD, false,
            List.of(), List.of(), "model-1", false,
            maxInput, maxOutput, maxCost, null,
            null, null,
            0.8, 0.8, 0.1,
            false, false, 0.9, false,
            OptimizationPolicy.PiiHandling.SCRUB, null,
            List.of(), 1.0, false,
            "test-author", null, "test fixture — REM-P0.4.B-01");
    }

    /** A policy for TENANT in force at NOW, with the given limits. */
    static OptimizationPolicy policy(Integer maxInput, Integer maxOutput, Double maxCost) {
        return policy(TENANT, "policy-1", maxInput, maxOutput, maxCost,
            NOW.minusSeconds(3600), NOW.plusSeconds(3600));
    }
}
