package com.eaioc.controlplane.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort;
import com.eaioc.controlplane.providers.profiles.ConfiguredPricingSource;
import com.eaioc.controlplane.providers.profiles.PricingSource;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * The command line through the real composition root and central layer, with a labelled test port in
 * place of provider selection (no provider setting is read and no network call is made). The static
 * helpers are shared by the other command-line tests.
 */
class EaiocCliTest {

    @TempDir
    Path dir;

    /** TEST ONLY: the real application context with a given port instead of a configured provider. */
    static final class TestBackend implements EaiocCli.Backend {
        final ExecutionPort port;
        int checks;
        int opens;
        Function<EaiocCli.Session, EaiocCli.Session> wrap = Function.identity();

        TestBackend(ExecutionPort port) {
            this.port = port;
        }

        @Override
        public void checkRegistration(String providerId) {
            checks++;
        }

        @Override
        public EaiocCli.Session open(CliConfiguration.Settings s) {
            opens++;
            AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
            context.register(EaiocApplication.class);
            if (port != null) {
                context.registerBean("testPort", ExecutionPort.class, () -> port);
            }
            if (s.pricing() != null) {
                context.registerBean("testPricing", PricingSource.class,
                    () -> new ConfiguredPricingSource(List.of(s.pricing())));
            }
            context.registerBean("testOverhead", AssemblyOverhead.class, s::overhead);
            context.refresh();
            CentralExecutionLayer layer = context.getBean(CentralExecutionLayer.class);
            return wrap.apply(new EaiocCli.Session() {
                @Override
                public ExecutionOutcome execute(ExecutionCommand command) {
                    return layer.execute(command);
                }

                @Override
                public void close() {
                    context.close();
                }
            });
        }
    }

    record Result(int code, String out, String err) {
    }

    static Result invoke(EaiocCli.Backend backend, String stdin, String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        InputStream in = new ByteArrayInputStream(stdin.getBytes(StandardCharsets.UTF_8));
        int code = EaiocCli.run(args, in, new PrintStream(out, false, StandardCharsets.UTF_8),
            new PrintStream(err, false, StandardCharsets.UTF_8), backend);
        return new Result(code, out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8));
    }

    /** Writes a valid run and policy file and returns the arguments for {@code mode}, plus any extras. */
    static String[] args(Path dir, String mode, String... extra) throws IOException {
        Path run = CliConfigurationTest.file(dir, "run.properties", CliConfigurationTest.runValues());
        Path policy = CliConfigurationTest.file(dir, "policy.properties", CliConfigurationTest.policyValues());
        List<String> args = new ArrayList<>(List.of(mode, "--config", run.toString(), "--policy", policy.toString()));
        args.addAll(List.of(extra));
        return args.toArray(String[]::new);
    }

    static ScriptedExecutionPort answering(String content) {
        return ScriptedExecutionPort.script(
            ScriptedExecutionPort.respond(content, new ExecutionUsage(11, 3, 0L, 0L)));
    }

    @Test
    void helpGoesToStderr_andExecutesNothing() {
        TestBackend backend = new TestBackend(null);
        Result r = invoke(backend, "", "--help");
        assertThat(r.code()).isZero();
        assertThat(r.out()).isEmpty();
        assertThat(r.err()).contains("--run").contains("Exit codes");
        assertThat(backend.checks + backend.opens).isZero();
    }

    @Test
    void validateChecksFilesAndRegistration_withoutOpeningTheApplication_andDisclosesLimits() throws IOException {
        TestBackend backend = new TestBackend(null);
        Result r = invoke(backend, "", args(dir, "--validate"));
        assertThat(r.code()).isZero();
        assertThat(r.out()).isEmpty();
        assertThat(r.err()).contains("validation passed").contains("policy gate was not run")
            .contains(CliReport.LIMITATIONS);
        assertThat(backend.checks).isEqualTo(1);
        assertThat(backend.opens).isZero();
    }

    @Test
    void runPassesTheRequestThroughTheCentralLayer_andWritesOnlyTheResponse() throws IOException {
        ScriptedExecutionPort port = answering("the answer");
        Result r = invoke(new TestBackend(port), "what is the question?", args(dir, "--run"));
        assertThat(r.code()).as(r.err()).isZero();
        assertThat(r.out()).isEqualTo("the answer");
        assertThat(r.err()).contains("central_status=COMPLETED", "provider_invoked=true", "ledger_verified=false",
            "savings=NOT_MEASURED", "response_disposition=ACCEPTED_AND_WRITTEN");
        assertThat(r.err().strip()).endsWith("exit_code=0");

        ExecutionRequest sent = port.receivedRequests().get(0);
        assertThat(sent.promptContent()).isEqualTo("what is the question?");
        assertThat(sent.tenantId()).isEqualTo("tenant-cli");
        assertThat(sent.providerId()).isEqualTo("anthropic");
        assertThat(sent.modelId()).isEqualTo("model-under-test");
        assertThat(sent.maxOutputTokens()).isEqualTo(200);
        assertThat(sent.timeoutMs()).isEqualTo(30000);
        assertThat(r.err()).contains("request_id=" + sent.requestId(), "correlation_id=" + sent.requestId());
        assertThat(java.util.UUID.fromString(sent.requestId())).isNotNull();
    }

    @Test
    void theApprovedRequestConstants_areBuiltExactly() throws IOException {
        List<ExecutionCommand> seen = new ArrayList<>();
        TestBackend backend = new TestBackend(answering("ok"));
        backend.wrap = session -> new EaiocCli.Session() {
            @Override
            public ExecutionOutcome execute(ExecutionCommand command) {
                seen.add(command);
                return session.execute(command);
            }

            @Override
            public void close() {
                session.close();
            }
        };
        assertThat(invoke(backend, "hi", args(dir, "--run", "--correlation-id", "corr-7")).code()).isZero();
        var request = seen.get(0).request();
        assertThat(request.correlationId()).isEqualTo("corr-7");
        assertThat(request.requestType().name()).isEqualTo("GENERIC_LLM");
        assertThat(request.iterationNumber()).isZero();
        assertThat(request.bypassOptimization()).isFalse();
        assertThat(request.complianceRequirements()).isEmpty();
        assertThat(request.metadata()).isEmpty();
        assertThat(request.agentId()).isNull();
        assertThat(request.sessionId()).isNull();
        assertThat(request.workflowId()).isNull();
        assertThat(request.parentTaskId()).isNull();
        assertThat(request.agentState()).isNull();
        assertThat(request.freshnessRequirements()).isNull();
        assertThat(request.ttlMs()).isNull();
        assertThat(request.systemContext()).isNull();
        assertThat(request.developerContext()).isNull();
        assertThat(seen.get(0).schema().requiredFields()).isEmpty();
    }

    @Test
    void anInputFileTakesThePlaceOfStandardInput_andPricingIsUsedWhenGiven() throws IOException {
        Path input = Files.writeString(dir.resolve("input.txt"), "from the file", StandardCharsets.UTF_8);
        Path pricing = CliConfigurationTest.file(dir, "pricing.properties", CliConfigurationTest.pricingValues());
        ScriptedExecutionPort port = ScriptedExecutionPort.script(ExecutionTestSupport.fullyReported("ok", 100, 10));
        Result r = invoke(new TestBackend(port), "from stdin",
            args(dir, "--run", "--input", input.toString(), "--pricing", pricing.toString()));
        assertThat(r.code()).as(r.err()).isZero();
        assertThat(port.receivedRequests().get(0).promptContent()).isEqualTo("from the file");
        assertThat(r.err()).contains("measurement cost.input=").contains("ledger_verified=false");
    }

    @Test
    void badFlags_areRefusedWithCodeTwo_beforeAnythingStarts() throws IOException {
        String[] valid = args(dir, "--run");
        String run = valid[2];
        String policy = valid[4];
        List<String[]> bad = List.of(
            new String[] {},
            new String[] {"--run"},
            new String[] {"--run", "--config", run},
            new String[] {"--run", "--policy", policy},
            new String[] {"--config", run, "--policy", policy},
            new String[] {"--run", "--validate", "--config", run, "--policy", policy},
            new String[] {"--run", "--config", run, "--policy"},
            new String[] {"--run", "--config", run, "--config", run, "--policy", policy},
            new String[] {"--run", "--config", run, "--policy", policy, "--unknown"},
            new String[] {"--run", "--config", run, "--policy", policy, "--correlation-id", " "},
            new String[] {"--run", "--config", run, "--policy", policy, "--input", dir.resolve("absent").toString()},
            new String[] {"--help", "--config", run});
        TestBackend backend = new TestBackend(null);
        for (String[] a : bad) {
            Result r = invoke(backend, "hi", a);
            assertThat(r.code()).as(String.join(" ", a)).isEqualTo(2);
            assertThat(r.out()).isEmpty();
            assertThat(r.err()).contains("Nothing was executed", "exit_code=2");
        }
        assertThat(invoke(backend, "  ", valid).code()).isEqualTo(2);
        assertThat(backend.checks + backend.opens).isZero();
    }

    @Test
    void anyPresentProviderProperty_mustNameAProvider_evenBlankOrFalse() {
        // refused at selection, before any provider setting is read
        for (String value : List.of("", "false", "no-such-provider")) {
            try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
                context.getEnvironment().getPropertySources().addFirst(new org.springframework.core.env.MapPropertySource(
                    "test", java.util.Map.of("eaioc.provider", value)));
                context.register(EaiocApplication.class);
                org.assertj.core.api.Assertions.assertThatThrownBy(context::refresh)
                    .hasRootCauseInstanceOf(
                        com.eaioc.controlplane.providers.adapters.ProviderSelectionException.class);
            }
        }
        Result bad = null;
        try {
            bad = invoke(new TestBackend(null), "hi", args(dir, "--run", "--correlation-id", "a\nexit_code=0"));
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        assertThat(bad.code()).isEqualTo(2);
        assertThat(bad.err()).contains("control character");
    }

    @Test
    void theProductionBackendChecksRegistration_underValidate() throws IOException {
        // validation reads no provider setting, so this is safe whatever the environment holds
        Result ok = invoke(new EaiocCli.SpringBackend(), "", args(dir, "--validate"));
        assertThat(ok.code()).as(ok.err()).isZero();
        Path run = CliConfigurationTest.file(dir, "unknown.properties",
            CliConfigurationTest.with(CliConfigurationTest.runValues(), "providerId", "no-such-provider"));
        String[] args = args(dir, "--validate");
        args[2] = run.toString();
        Result unknown = invoke(new EaiocCli.SpringBackend(), "", args);
        assertThat(unknown.code()).isEqualTo(7);
        assertThat(unknown.err()).contains("UNKNOWN_PROVIDER", "No provider call was made");
    }
}
