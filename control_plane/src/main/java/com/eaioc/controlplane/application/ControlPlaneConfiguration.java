package com.eaioc.controlplane.application;

import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementStore;
import com.eaioc.controlplane.accounting.producer.ExecutionEntryProducer;
import com.eaioc.controlplane.output_controls.OutputController;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer;
import com.eaioc.controlplane.policy.context_policy.CostReconciler;
import com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetGate;
import com.eaioc.controlplane.policy.context_policy.PreExecutionCostEstimator;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.JTokkitTokenCounter;
import com.eaioc.controlplane.prompt_assembler.DuplicateBlockDecisionSink;
import com.eaioc.controlplane.prompt_assembler.DuplicateBlockEliminator;
import com.eaioc.controlplane.prompt_assembler.PromptAssembler;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ProviderFactory;
import com.eaioc.controlplane.providers.profiles.ConfiguredConversionSource;
import com.eaioc.controlplane.providers.profiles.ConfiguredPricingSource;
import com.eaioc.controlplane.providers.profiles.ConversionSource;
import com.eaioc.controlplane.providers.profiles.PricingSource;
import com.eaioc.controlplane.providers.profiles.TokenizerSource;
import com.eaioc.controlplane.providers.profiles.TokenizerSources;
import java.time.Clock;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * Explicit production wiring of the approved P0 components ({@code REM-P0.6.C-01}, Q6). Registers
 * the plain classes that carry no {@code @Component} as beans without modifying them. The six
 * {@code @Component} classes are imported by {@link EaiocApplication}.
 *
 * <p><b>Production defaults are honest, not convenient (Requests A and B stay OPEN).</b> No
 * production property schema, currency basis, tokenizer or overhead figure is invented:
 * <ul>
 *   <li>pricing and conversion default to <em>empty</em> configured sources (missing price fails
 *       closed);
 *   <li>the tokenizer defaults to {@link TokenizerSources#none()} (every hard-constrained request
 *       fails closed, Q5);
 *   <li>there is no {@link AssemblyOverhead} (unestablished, the layer fails closed);
 *   <li>there is no {@link ExecutionPort} unless {@code eaioc.provider} selects one (without it the
 *       application starts and refuses execution fail closed).
 * </ul>
 * Each is an override seam: a later configuration unit, or a labelled test configuration in
 * {@code src/test}, supplies a bean of the corresponding type; nothing test-only exists in
 * {@code src/main}.
 */
@Configuration(proxyBeanMethods = false)
public class ControlPlaneConfiguration {

    /** Stateless empty production default: no price is configured, so a missing price fails closed. */
    private static final PricingSource EMPTY_PRICING = new ConfiguredPricingSource(List.of());

    /**
     * A port exists only when {@code eaioc.provider} is set ({@code REM-P0.6.C-05}). Selection fails
     * closed: a blank or unknown id, a duplicate or broken registration, a creation failure or a null
     * port stops the context from starting; there is no default and no fallback.
     */
    @Bean
    @Conditional(ProviderPropertyPresent.class)
    ExecutionPort configuredExecutionPort(@Value("${eaioc.provider}") String providerId) {
        return ProviderFactory.open(providerId, System.getenv(), ProviderFactory.class.getClassLoader());
    }

    /** Presence alone: any value, blank or "false" included, goes to selection and must name a provider. */
    static final class ProviderPropertyPresent implements Condition {
        @Override
        public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
            return context.getEnvironment().containsProperty("eaioc.provider");
        }
    }

    @Bean
    Sanitizer sanitizer() {
        return new Sanitizer();
    }

    /**
     * Duplicate-block elimination of the user input is an <b>explicit opt-in</b>
     * ({@code eaioc.optimization.duplicate-block-elimination.enabled=true}; default {@code false}):
     * exact-match removal cannot tell intentional repetition (emphasis, "repeat this twice", counting
     * tasks) from redundancy, and no semantic quality checkpoint exists yet for it, so it is not on by
     * default. The counter is the sanitizer's own tokenizer, so the before/after counts are comparable.
     */
    @Bean
    PromptAssembler promptAssembler(
            @Value("${eaioc.optimization.duplicate-block-elimination.enabled:false}") boolean dedupEnabled,
            ObjectProvider<DuplicateBlockDecisionSink> decisionSink) {
        if (!dedupEnabled) {
            return new PromptAssembler();
        }
        // an optional DuplicateBlockDecisionSink bean receives every decision (applied, rejected, failed open)
        return new PromptAssembler(
            new DuplicateBlockEliminator(), new JTokkitTokenCounter(), decisionSink.getIfAvailable());
    }

    @Bean
    OutputController outputController() {
        return new OutputController();
    }

    @Bean
    CostReconciler costReconciler() {
        return new CostReconciler();
    }

    @Bean
    ExecutionEntryProducer executionEntryProducer(ExecutionLedgerWriter writer, ExecutionMeasurementStore store) {
        return new ExecutionEntryProducer(writer, store);
    }

    @Bean
    PreExecutionBudgetGate preExecutionBudgetGate(
            ObjectProvider<PricingSource> pricing,
            ObjectProvider<ConversionSource> conversion,
            ObjectProvider<TokenizerSource> tokenizer,
            ObjectProvider<Clock> clock) {
        PreExecutionCostEstimator estimator = new PreExecutionCostEstimator(
            pricing.getIfAvailable(() -> EMPTY_PRICING),
            conversion.getIfAvailable(() -> new ConfiguredConversionSource(List.of())),
            tokenizer.getIfAvailable(TokenizerSources::none));
        return new PreExecutionBudgetGate(estimator, clock.getIfAvailable(Clock::systemUTC));
    }

    @Bean
    CentralExecutionLayer centralExecutionLayer(
            Sanitizer sanitizer,
            PreExecutionBudgetGate gate,
            PromptAssembler assembler,
            OutputController outputController,
            ExecutionEntryProducer producer,
            ExecutionLedgerWriter ledgerWriter,
            CostReconciler reconciler,
            ObjectProvider<PricingSource> pricing,
            ObjectProvider<Clock> clock,
            ObjectProvider<AssemblyOverhead> overhead,
            ObjectProvider<ExecutionPort> port) {
        return new CentralExecutionLayer(sanitizer, gate, assembler, outputController, producer, ledgerWriter,
            reconciler, pricing.getIfAvailable(() -> EMPTY_PRICING), clock.getIfAvailable(Clock::systemUTC), overhead.getIfAvailable(), port.getIfAvailable());
    }
}
