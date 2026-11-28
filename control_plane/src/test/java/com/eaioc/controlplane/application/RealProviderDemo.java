package com.eaioc.controlplane.application;

import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.output_controls.OutputSchema;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicConfig;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicMessagesExecutionPort;
import com.eaioc.controlplane.providers.profiles.ConfiguredPricingSource;
import com.eaioc.controlplane.providers.profiles.PricingDefinition;
import com.eaioc.controlplane.providers.profiles.PricingSource;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * <b>Operator-run real-provider demonstration (billable).</b> Skipped in every default build: it runs only
 * with {@code -Deaioc.demo=true}, and never in automated tests. It drives the REAL production composition
 * root and {@link CentralExecutionLayer} through the REAL {@link AnthropicMessagesExecutionPort}; there is no
 * shortcut path around the layer.
 *
 * <p>Required environment: {@code EAIOC_ANTHROPIC_API_KEY}, {@code EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS},
 * {@code EAIOC_DEMO_MODEL}, {@code EAIOC_ASSEMBLY_OVERHEAD_TOKENS} (an operator declaration of the provider
 * framing allowance; EAIOC has no sourced figure). Optional pricing (without it, cost is reported as NOT
 * MEASURED, never invented): {@code EAIOC_PRICE_INPUT_PER_1K}, {@code EAIOC_PRICE_OUTPUT_PER_1K},
 * {@code EAIOC_PRICE_CURRENCY}, {@code EAIOC_PRICING_VERSION}. The prompt is {@code -Deaioc.demo.prompt=...}.
 *
 * <p>The request carries no cost cap and no input limit: the production tokenizer defaults to "none"
 * (Request B is open), so a hard-constrained request would fail closed. Every real P0 ledger entry is
 * {@code verified = false} by design; the demo prints that plainly.
 */
@EnabledIfSystemProperty(named = "eaioc.demo", matches = "true")
class RealProviderDemo {

    @Test
    void runOneRealProviderExecution() {
        Map<String, String> env = System.getenv();
        AnthropicConfig config = AnthropicConfig.fromEnvironment(env);
        String model = required(env, "EAIOC_DEMO_MODEL");
        long overhead = Long.parseLong(required(env, "EAIOC_ASSEMBLY_OVERHEAD_TOKENS").trim());
        String prompt = System.getProperty("eaioc.demo.prompt", "Reply with the single word: pong");
        PricingSource pricing = pricingFrom(env, model);
        String requestId = "demo-" + UUID.randomUUID();

        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
        ctx.register(EaiocApplication.class);
        AtomicReference<AnthropicMessagesExecutionPort.Observation> observed = new AtomicReference<>();
        ctx.registerBean("demoPort", ExecutionPort.class,
            () -> AnthropicMessagesExecutionPort.withJdkTransport(config, observed::set));
        ctx.registerBean("demoOverhead", AssemblyOverhead.class, () -> new AssemblyOverhead(overhead));
        ctx.registerBean("demoPricing", PricingSource.class, () -> pricing);
        ctx.refresh();
        try (ctx) {
            ControlPlaneRequest request = ExecutionTestSupport.request(requestId, "demo-tenant", prompt, null);
            ExecutionCommand command = new ExecutionCommand(request, AnthropicMessagesExecutionPort.PROVIDER_ID, model,
                30_000, ExecutionTestSupport.policy("demo-tenant"), new OutputSchema(List.of()), null);
            ExecutionOutcome o = ctx.getBean(CentralExecutionLayer.class).execute(command);
            print(o, observed.get(), model, config.apiVersion());
        }
    }

    /** Labelled evidence lines (see {@link DemoEvidenceReport}); a placeholder is never printed as a measurement. */
    private static void print(ExecutionOutcome o, AnthropicMessagesExecutionPort.Observation obs, String model, String apiVersion) {
        System.out.println("=== EAIOC real-provider demo ===");
        DemoEvidenceReport.render(o, obs, AnthropicMessagesExecutionPort.PROVIDER_ID, model, apiVersion)
            .forEach(System.out::println);
        if (o.output() != null) {
            System.out.println("response (operator console only)    : " + o.output().content());
        }
    }

    private static PricingSource pricingFrom(Map<String, String> env, String model) {
        String in = env.get("EAIOC_PRICE_INPUT_PER_1K");
        String out = env.get("EAIOC_PRICE_OUTPUT_PER_1K");
        if (in == null || out == null) {
            return new ConfiguredPricingSource(List.of());
        }
        return new ConfiguredPricingSource(List.of(new PricingDefinition(
            AnthropicMessagesExecutionPort.PROVIDER_ID, model,
            env.getOrDefault("EAIOC_PRICING_VERSION", "operator-configured"),
            required(env, "EAIOC_PRICE_CURRENCY"), in, out, null, false, null, "operator-supplied via environment")));
    }

    private static String required(Map<String, String> env, String name) {
        String v = env.get(name);
        if (v == null || v.isBlank()) {
            throw new IllegalArgumentException(name + " is not set");
        }
        return v;
    }
}
