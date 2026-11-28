package com.eaioc.controlplane.application;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.accounting.measurement.Measurement;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicConfig;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicMessagesExecutionPort;
import com.eaioc.controlplane.providers.profiles.ConfiguredPricingSource;
import com.eaioc.controlplane.providers.profiles.PricingDefinition;
import com.eaioc.controlplane.providers.profiles.PricingSource;
import com.eaioc.controlplane.providers.profiles.TokenizerSource;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * The REAL production composition root and central layer driven through the REAL provider adapter and a
 * loopback HTTP server that imitates the provider wire format. <b>No external call is made</b>: the only
 * network peer is an in-process server bound to 127.0.0.1, and the API key is a fixed fake. Pricing and the
 * character-counter tokenizer are labelled test stand-ins (they resolve neither Request A nor Request B);
 * the overhead is an arbitrary test declaration.
 */
class RealProviderAdapterIntegrationTest {

    private static final String KEY = "sk-test-FAKE-KEY-integration-4242";
    private static final String PROVIDER = AnthropicMessagesExecutionPort.PROVIDER_ID;
    private static final String MODEL = "model-under-test";

    private static final String OK_BODY = """
        {"id":"msg_1","type":"message","model":"alias","content":[{"type":"text","text":"{answer}"}],
         "stop_reason":"end_turn",
         "usage":{"input_tokens":12,"output_tokens":7,"cache_read_input_tokens":0,"cache_creation_input_tokens":0}}""";

    /** A loopback server whose behaviour is a function of the request body; counts hits and keeps the last body. */
    private static final class Fake implements AutoCloseable {
        final HttpServer server;
        final AtomicInteger hits = new AtomicInteger();
        final AtomicReference<String> lastBody = new AtomicReference<>();

        Fake(Function<String, Object[]> behaviour) throws IOException {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/v1/messages", ex -> {
                hits.incrementAndGet();
                String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                lastBody.set(body);
                Object[] r = behaviour.apply(body);       // {status, responseBody, sleepMs}
                if ((int) r[2] > 0) {
                    try {
                        Thread.sleep((int) r[2]);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                }
                byte[] out = ((String) r[1]).getBytes(StandardCharsets.UTF_8);
                try {
                    ex.sendResponseHeaders((int) r[0], out.length);
                    ex.getResponseBody().write(out);
                } catch (IOException ignored) {
                    // client gave up
                } finally {
                    ex.close();
                }
            });
            server.start();
        }

        AnthropicMessagesExecutionPort port() {
            AnthropicConfig cfg = new AnthropicConfig(
                URI.create("http://127.0.0.1:" + server.getAddress().getPort()), KEY, "2023-06-01", 64, 1000);
            return AnthropicMessagesExecutionPort.withJdkTransport(cfg);
        }

        @Override
        public void close() {
            server.stop(0);
        }
    }

    private static PricingSource pricing() {
        return new ConfiguredPricingSource(List.of(new PricingDefinition(
            PROVIDER, MODEL, "test-pricing-v1", "USD", "0.003", "0.015", null, false, null,
            "TEST-ONLY configuration")));
    }

    private static AnnotationConfigApplicationContext ctx(ExecutionPort port, boolean withPricing) {
        AnnotationConfigApplicationContext c = new AnnotationConfigApplicationContext();
        c.register(EaiocApplication.class);
        c.registerBean("clock", Clock.class, () -> Clock.fixed(ExecutionTestSupport.NOW, ZoneOffset.UTC));
        c.registerBean("port", ExecutionPort.class, () -> port);
        if (withPricing) {
            c.registerBean("pricing", PricingSource.class, RealProviderAdapterIntegrationTest::pricing);
        }
        c.registerBean("tokenizer", TokenizerSource.class, () -> ExecutionTestSupport::charTokenizer);
        c.registerBean("overhead", AssemblyOverhead.class, () -> new AssemblyOverhead(0));
        c.refresh();
        return c;
    }

    private static ExecutionCommand command(String requestId, String userInput) {
        ControlPlaneRequest req = ExecutionTestSupport.request(requestId, "tenant-a", userInput, null);
        return new ExecutionCommand(req, PROVIDER, MODEL, 5000, ExecutionTestSupport.policy("tenant-a"),
            ExecutionTestSupport.schema(), ExecutionTestSupport::extract);
    }

    private static Object[] ok(String text) {
        return new Object[] {200, OK_BODY.replace("{answer}", text), 0};
    }

    // ------------------------------------------------------------------ success: request -> provider -> usage -> ledger

    @Test
    void request_throughCentralLayer_toRealAdapter_recordsProviderReportedUsageAndDerivedCost_unverified() throws Exception {
        try (Fake fake = new Fake(b -> ok("four")); AnnotationConfigApplicationContext c = ctx(fake.port(), true)) {
            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class).execute(command("req-ok", "what is 2+2?"));

            assertThat(o.status()).as(o.toString()).isEqualTo(ExecutionOutcome.Status.COMPLETED);
            assertThat(o.output().content()).isEqualTo("four");
            assertThat(fake.hits.get()).isEqualTo(1);
            // pre-execution controls ran and the provider-bound prompt carries the security instruction + user input
            assertThat(fake.lastBody.get()).contains(ExecutionTestSupport.SECURITY_INSTRUCTION).contains("what is 2+2?");

            CostLedgerEntry e = o.producedEntry().entry();
            assertThat(e.providerId()).isEqualTo(PROVIDER);
            assertThat(e.modelId()).isEqualTo(MODEL);
            assertThat(e.requestId()).isEqualTo("req-ok");
            assertThat(e.actualInputTokens()).isEqualTo(12);          // provider-reported, not estimated
            assertThat(e.actualOutputTokens()).isEqualTo(7);
            assertThat(e.currency()).isEqualTo("USD");               // from the operator-configured pricing only
            assertThat(e.pricingVersion()).isEqualTo("test-pricing-v1");
            assertThat(o.producedEntry().fieldProvenance().get("retained.actual_cost"))
                .isEqualTo(Measurement.Provenance.DERIVED);
            assertThat(e.actualCost()).isCloseTo(12 / 1000.0 * 0.003 + 7 / 1000.0 * 0.015, org.assertj.core.data.Offset.offset(1e-12));
            // a successful HTTP call does NOT make the entry verified (nothing in P0 measures all 58 members)
            assertThat(e.verified()).isFalse();
            assertThat(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-ok")).isPresent();
            assertThat(o.reconciliation()).isNotNull();
        }
    }

    @Test
    void noConfiguredPrice_neverProducesAFabricatedCost_andNeverCompletesSilently() throws Exception {
        try (Fake fake = new Fake(b -> ok("x")); AnnotationConfigApplicationContext c = ctx(fake.port(), false)) {
            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class).execute(command("req-np", "hello"));

            if (o.producedEntry() != null) {
                assertThat(o.producedEntry().fieldProvenance().get("retained.actual_cost"))
                    .isNotEqualTo(Measurement.Provenance.DERIVED);
                assertThat(o.producedEntry().entry().verified()).isFalse();
            } else {
                assertThat(o.status()).isNotEqualTo(ExecutionOutcome.Status.COMPLETED);
                assertThat(fake.hits.get()).as("fail closed before any provider call").isZero();
            }
        }
    }

    // ------------------------------------------------------------------ failure paths

    @Test
    void provider5xx_isNotASuccess_isRecordedUnverified_calledOnce_andConsumesTheRequestId() throws Exception {
        try (Fake fake = new Fake(b -> new Object[] {503, "{}", 0}); AnnotationConfigApplicationContext c = ctx(fake.port(), true)) {
            CentralExecutionLayer layer = c.getBean(CentralExecutionLayer.class);
            ExecutionOutcome o = layer.execute(command("req-5xx", "hello"));

            assertThat(o.status()).isEqualTo(ExecutionOutcome.Status.PROVIDER_FAILED);
            assertThat(o.reasonCodes()).containsExactly("PROVIDER_ERROR");
            assertThat(o.output()).isNull();
            assertThat(o.producedEntry().entry().verified()).isFalse();
            assertThat(fake.hits.get()).isEqualTo(1);
            // documented Q9 consequence (no retry/reset semantics exist): the failed first execution consumed the id
            assertThat(layer.execute(command("req-5xx", "hello")).status())
                .isEqualTo(ExecutionOutcome.Status.REJECTED_DUPLICATE);
            assertThat(fake.hits.get()).as("no duplicate billable provider call").isEqualTo(1);
        }
    }

    @Test
    void providerReturnsNoUsage_isAFailure_withNoFabricatedUsageInTheLedger() throws Exception {
        String noUsage = "{\"content\":[{\"type\":\"text\",\"text\":\"hi\"}],\"stop_reason\":\"end_turn\"}";
        try (Fake fake = new Fake(b -> new Object[] {200, noUsage, 0}); AnnotationConfigApplicationContext c = ctx(fake.port(), true)) {
            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class).execute(command("req-nu", "hello"));

            assertThat(o.status()).isEqualTo(ExecutionOutcome.Status.PROVIDER_FAILED);
            assertThat(o.output()).as("no response is returned without provider-reported usage").isNull();
            assertThat(o.producedEntry().entry().verified()).isFalse();
            assertThat(o.producedEntry().fieldProvenance().get("retained.actual_cost"))
                .isNotEqualTo(Measurement.Provenance.DERIVED);
        }
    }

    @Test
    void malformedJson_and_providerTimeout_areProviderFailures() throws Exception {
        try (Fake bad = new Fake(b -> new Object[] {200, "<<not json>>", 0});
             AnnotationConfigApplicationContext c = ctx(bad.port(), true)) {
            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class).execute(command("req-mj", "hello"));
            assertThat(o.status()).isEqualTo(ExecutionOutcome.Status.PROVIDER_FAILED);
            assertThat(o.reasonCodes()).containsExactly("PROVIDER_ERROR");
        }
        try (Fake slow = new Fake(b -> new Object[] {200, OK_BODY.replace("{answer}", "late"), 1500});
             AnnotationConfigApplicationContext c = ctx(slow.port(), true)) {
            ControlPlaneRequest req = ExecutionTestSupport.request("req-to", "tenant-a", "hello", null);
            ExecutionCommand cmd = new ExecutionCommand(req, PROVIDER, MODEL, 300, ExecutionTestSupport.policy("tenant-a"),
                ExecutionTestSupport.schema(), ExecutionTestSupport::extract);
            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class).execute(cmd);
            assertThat(o.status()).isEqualTo(ExecutionOutcome.Status.PROVIDER_FAILED);
            assertThat(o.reasonCodes()).containsExactly("PROVIDER_TIMEOUT");
        }
    }

    @Test
    void theCredentialAndPromptNeverReachAnyLogLine_acrossSuccessAndFailure() throws Exception {
        Logger root = (Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        root.addAppender(appender);
        try (Fake okFake = new Fake(b -> ok("fine")); Fake failFake = new Fake(b -> new Object[] {500, "{}", 0})) {
            try (AnnotationConfigApplicationContext c = ctx(okFake.port(), true)) {
                c.getBean(CentralExecutionLayer.class).execute(command("req-l1", "private user question zq93"));
            }
            try (AnnotationConfigApplicationContext c = ctx(failFake.port(), true)) {
                c.getBean(CentralExecutionLayer.class).execute(command("req-l2", "private user question zq93"));
            }
        } finally {
            root.detachAppender(appender);
        }
        assertThat(appender.list).isNotEmpty();
        for (ILoggingEvent e : appender.list) {
            String line = e.getFormattedMessage();
            assertThat(line).doesNotContain(KEY).doesNotContain("zq93").doesNotContain(ExecutionTestSupport.SECURITY_INSTRUCTION);
        }
    }
}
