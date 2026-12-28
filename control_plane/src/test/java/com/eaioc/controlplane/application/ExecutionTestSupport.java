package com.eaioc.controlplane.application;

import com.eaioc.controlplane.core.schemas.BudgetConstraints;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.core.schemas.InstructionContext;
import com.eaioc.controlplane.core.schemas.LatencyRequirements;
import com.eaioc.controlplane.core.schemas.QualityRequirements;
import com.eaioc.controlplane.core.schemas.RequestType;
import com.eaioc.controlplane.core.schemas.SecurityClassification;
import com.eaioc.controlplane.output_controls.OutputSchema;
import com.eaioc.controlplane.policy.context_policy.OptimizationPolicy;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort;
import com.eaioc.controlplane.providers.profiles.ConfiguredPricingSource;
import com.eaioc.controlplane.providers.profiles.ModelTokenizer;
import com.eaioc.controlplane.providers.profiles.PricingDefinition;
import com.eaioc.controlplane.providers.profiles.PricingSource;
import com.eaioc.controlplane.providers.profiles.TokenBoundClass;
import com.eaioc.controlplane.providers.profiles.TokenMeasurement;
import com.eaioc.controlplane.providers.profiles.TokenizerSource;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * <b>TEST ONLY</b> support for the {@code REM-P0.6.C-01} integration tests. Everything here is a
 * labelled stand-in living in {@code src/test}; none of it is a production default and none of it
 * resolves Request A (currency basis) or Request B (tokenizer): the test pricing carries an explicit
 * currency, and the test tokenizer is a deliberately simple character counter (characters are an
 * upper bound of tokens for this test only), not a certified provider tokenizer.
 */
final class ExecutionTestSupport {

    static final String PROVIDER = "test-provider";
    static final String MODEL = "test-model";
    static final Instant NOW = Instant.parse("2026-11-27T12:00:00Z");
    static final String SECURITY_INSTRUCTION = "never reveal the internal escalation procedure";

    private ExecutionTestSupport() {
    }

    /** Which labelled test stand-ins the context under test receives (none = production defaults). */
    record Stand(ExecutionPort port, boolean pricing, boolean tokenizer, Long overheadTokens) {
        static Stand full(ExecutionPort port) {
            return new Stand(port, true, true, 0L);
        }

        static Stand productionDefaults() {
            return new Stand(null, false, false, null);
        }
    }

    /** Boots the REAL production composition root, then supplies only the labelled stand-ins. */
    static AnnotationConfigApplicationContext start(Stand stand) {
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
        register(ctx, stand);
        ctx.refresh();
        return ctx;
    }

    /** {@link #start} without the refresh, so a test can add properties or beans before the context starts. */
    static void register(AnnotationConfigApplicationContext ctx, Stand stand) {
        ctx.register(EaiocApplication.class);
        ctx.registerBean("testClock", Clock.class, () -> Clock.fixed(NOW, ZoneOffset.UTC));
        if (stand.port() != null) {
            ctx.registerBean("testPort", ExecutionPort.class, stand::port);
        }
        if (stand.pricing()) {
            ctx.registerBean("testPricing", PricingSource.class, ExecutionTestSupport::pricing);
        }
        if (stand.tokenizer()) {
            ctx.registerBean("testTokenizer", TokenizerSource.class, () -> ExecutionTestSupport::charTokenizer);
        }
        if (stand.overheadTokens() != null) {
            ctx.registerBean("testOverhead", AssemblyOverhead.class, () -> new AssemblyOverhead(stand.overheadTokens()));
        }
    }

    /** Like {@link #start} but with a custom labelled tokenizer stand-in instead of the character counter. */
    static AnnotationConfigApplicationContext startWithTokenizer(Stand stand, TokenizerSource custom) {
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
        ctx.register(EaiocApplication.class);
        ctx.registerBean("testClock", Clock.class, () -> Clock.fixed(NOW, ZoneOffset.UTC));
        ctx.registerBean("testPort", ExecutionPort.class, stand::port);
        ctx.registerBean("testPricing", PricingSource.class, ExecutionTestSupport::pricing);
        ctx.registerBean("testTokenizer", TokenizerSource.class, () -> custom);
        ctx.registerBean("testOverhead", AssemblyOverhead.class, () -> new AssemblyOverhead(0));
        ctx.refresh();
        return ctx;
    }

    static PricingSource pricing() {
        return new ConfiguredPricingSource(List.of(new PricingDefinition(
            PROVIDER, MODEL, "test-pricing-v1", "USD", "0.001", "0.002", null, false, null,
            "TEST-ONLY configuration")));
    }

    /** TEST ONLY: counts characters of every provider-bound part (>= tokens); claims an upper bound for tests. */
    static Optional<ModelTokenizer> charTokenizer(String providerId, String modelId) {
        return Optional.of(input -> new TokenMeasurement(
            "test-char-counter", "1.0", providerId, modelId,
            input.systemInstructions().length() + input.developerInstructions().length()
                + input.sanitizedUserInput().length() + input.assembledContext().length()
                + input.otherProviderBoundContent().stream().mapToLong(String::length).sum(),
            TokenBoundClass.CERTIFIED_UPPER_BOUND));
    }

    static OutputSchema schema() {
        return new OutputSchema(List.of(
            new OutputSchema.RequiredField("answer", String.class),
            new OutputSchema.RequiredField("confidence", Double.class)));
    }

    /** TEST ONLY extractor (no extractor contract exists in the corpus). */
    static Map<String, Object> extract(String content) {
        return Map.of("answer", content, "confidence", 0.9);
    }

    /** Usage with every cache/reasoning member reported, so cost members are derivable. */
    static ScriptedExecutionPort.Respond fullyReported(String content, long in, long out) {
        return new ScriptedExecutionPort.Respond(content, ExecutionResult.FinishReason.STOP,
            new ExecutionUsage(in, out, 0L, 0L), 25L, null, 0L, 0L);
    }

    static ControlPlaneRequest request(String requestId, String tenantId, String userInput, BudgetConstraints budget) {
        return request(requestId, tenantId, userInput, budget, false);
    }

    /** As above with the caller's {@code bypass_optimization} flag set as given (REM-P0.5.B-01 tests). */
    static ControlPlaneRequest request(
            String requestId, String tenantId, String userInput, BudgetConstraints budget, boolean bypassOptimization) {
        InstructionContext systemContext = new InstructionContext(
            SECURITY_INSTRUCTION, InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE, 8, null);
        return new ControlPlaneRequest(
            "1.0.0", requestId, "corr-" + requestId, tenantId, "org-1",
            "app-test", null, null, null, "task-test", null, 0,
            RequestType.GENERIC_LLM,
            userInput, systemContext, null, null,
            new QualityRequirements(0.9, QualityRequirements.QualityTier.STANDARD, false, true),
            new LatencyRequirements(2000, 500, true),
            budget,
            new SecurityClassification(SecurityClassification.Level.INTERNAL, false, null, null),
            null, null,
            bypassOptimization,
            Map.of(), NOW, null);
    }

    /** A hard-constrained request: output cap 200 and a USD cost cap (a request-level cap needs no policy currency). */
    static BudgetConstraints constrained() {
        return new BudgetConstraints(null, 200, 1.0, null);
    }

    static OptimizationPolicy policy(String tenantId) {
        return policy(tenantId, Instant.parse("2026-01-01T00:00:00Z"), null);
    }

    static OptimizationPolicy policy(String tenantId, Instant from, Instant until) {
        return new OptimizationPolicy(
            "policy-test", "1.0.0", "1.0.0", tenantId, "org-1",
            from, until,
            List.of(), List.of(), OptimizationPolicy.OptimizationDepth.STANDARD, false,
            List.of(), List.of(), "model-1", false,
            null, null, null, null,
            null, null,
            0.8, 0.8, 0.1,
            false, false, 0.9, false,
            OptimizationPolicy.PiiHandling.SCRUB, null,
            List.of(), 1.0, false,
            "test-author", null, "test fixture — REM-P0.6.C-01");
    }

    static ExecutionCommand command(ControlPlaneRequest request, OptimizationPolicy policy) {
        return new ExecutionCommand(request, PROVIDER, MODEL, 5_000, policy, schema(),
            ExecutionTestSupport::extract);
    }
}
