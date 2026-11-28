package com.eaioc.controlplane.providers.adapters.anthropic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.eaioc.controlplane.providers.adapters.ExecutionProviderException;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionTimeoutException;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

/**
 * Adapter tests. No test makes a real provider call: a scripted transport and a loopback
 * {@link HttpServer} stand in for the provider. The API key used here is a fixed fake.
 */
class AnthropicMessagesExecutionPortTest {

    static final String KEY = "sk-test-FAKE-KEY-0123456789";
    static final String PROMPT = "super secret prompt text 98765";
    static final String OK_BODY = """
        {"id":"msg_1","type":"message","role":"assistant","model":"claude-alias",
         "content":[{"type":"text","text":"Hello "},{"type":"text","text":"world"}],
         "stop_reason":"end_turn",
         "usage":{"input_tokens":12,"output_tokens":7,"cache_read_input_tokens":3,"cache_creation_input_tokens":0}}""";

    private static AnthropicConfig config() {
        return new AnthropicConfig(URI.create("https://api.example.test"), KEY, "2023-06-01", 256, 1000);
    }

    private static ExecutionRequest request(Integer maxOut) {
        return new ExecutionRequest("req-1", "tenant-a", "model-x", AnthropicMessagesExecutionPort.PROVIDER_ID,
            PROMPT, maxOut, 2000, "req-1", Map.of());
    }

    private static AnthropicMessagesExecutionPort port(HttpTransport t) {
        return new AnthropicMessagesExecutionPort(config(), t);
    }

    private static HttpTransport respond(int status, String body) {
        return (uri, headers, b, timeout) -> new HttpTransport.Response(status, body);
    }

    // ---------------------------------------------------------------- valid response

    @Test
    void validResponse_mapsContentIdentityAndProviderReportedUsage() {
        AtomicReference<String> sentBody = new AtomicReference<>();
        AtomicReference<Map<String, String>> sentHeaders = new AtomicReference<>();
        AtomicReference<URI> sentUri = new AtomicReference<>();
        ExecutionResult r = port((uri, h, b, t) -> {
            sentUri.set(uri);
            sentHeaders.set(h);
            sentBody.set(b);
            return new HttpTransport.Response(200, OK_BODY);
        }).invoke(request(100));

        assertThat(r.content()).isEqualTo("Hello world");
        assertThat(r.requestId()).isEqualTo("req-1");
        assertThat(r.providerId()).isEqualTo("anthropic");
        assertThat(r.modelId()).isEqualTo("model-x");
        assertThat(r.finishReason()).isEqualTo(ExecutionResult.FinishReason.STOP);
        assertThat(r.usage().inputTokens()).isEqualTo(12);
        assertThat(r.usage().outputTokens()).isEqualTo(7);
        assertThat(r.usage().cachedInputTokens()).isEqualTo(3L);
        assertThat(r.cacheReadTokens()).isEqualTo(3L);
        assertThat(r.cacheWriteTokens()).isEqualTo(0L);
        assertThat(r.usage().reasoningTokens()).isNull();
        assertThat(r.timeToFirstTokenMs()).isNull();
        assertThat(sentUri.get()).isEqualTo(URI.create("https://api.example.test/v1/messages"));
        assertThat(sentHeaders.get()).containsEntry("x-api-key", KEY).containsEntry("anthropic-version", "2023-06-01");
        assertThat(sentBody.get()).contains("\"model\":\"model-x\"").contains("\"max_tokens\":100")
            .contains("\"role\":\"user\"").contains(PROMPT);
    }

    @Test
    void nullMaxOutputTokens_usesTheOperatorConfiguredDefault_neverAnInventedNumber() {
        AtomicReference<String> sent = new AtomicReference<>();
        port((u, h, b, t) -> {
            sent.set(b);
            return new HttpTransport.Response(200, OK_BODY);
        }).invoke(request(null));
        assertThat(sent.get()).contains("\"max_tokens\":256");
    }

    @Test
    void absentOptionalCacheMembers_stayNull_notZero() {
        String body = """
            {"content":[{"type":"text","text":"x"}],"stop_reason":"end_turn","usage":{"input_tokens":1,"output_tokens":2}}""";
        ExecutionResult r = port(respond(200, body)).invoke(request(10));
        assertThat(r.usage().cachedInputTokens()).isNull();
        assertThat(r.cacheReadTokens()).isNull();
        assertThat(r.cacheWriteTokens()).isNull();
    }

    @Test
    void emptyContentArray_isPreservedAsEmptyContent_withUsage() {
        String body = """
            {"content":[],"stop_reason":"end_turn","usage":{"input_tokens":5,"output_tokens":0}}""";
        ExecutionResult r = port(respond(200, body)).invoke(request(10));
        assertThat(r.content()).isEmpty();
        assertThat(r.usage().outputTokens()).isZero();
    }

    @Test
    void nonTextBlocksAreIgnored_andStopReasonsMapToTheClosedEnum() {
        assertThat(finish("max_tokens")).isEqualTo(ExecutionResult.FinishReason.MAX_TOKENS);
        assertThat(finish("tool_use")).isEqualTo(ExecutionResult.FinishReason.TOOL_CALLS);
        assertThat(finish("refusal")).isEqualTo(ExecutionResult.FinishReason.CONTENT_FILTER);
        assertThat(finish("stop_sequence")).isEqualTo(ExecutionResult.FinishReason.STOP);
        assertThat(finish("something_new")).isEqualTo(ExecutionResult.FinishReason.ERROR);
        String body = """
            {"content":[{"type":"tool_use","id":"t","name":"n","input":{}},{"type":"text","text":"ok"}],
             "stop_reason":"end_turn","usage":{"input_tokens":1,"output_tokens":1}}""";
        assertThat(port(respond(200, body)).invoke(request(10)).content()).isEqualTo("ok");
    }

    private static ExecutionResult.FinishReason finish(String reason) {
        String body = "{\"content\":[{\"type\":\"text\",\"text\":\"x\"}],\"stop_reason\":\"" + reason
            + "\",\"usage\":{\"input_tokens\":1,\"output_tokens\":1}}";
        return port(respond(200, body)).invoke(request(10)).finishReason();
    }

    // ---------------------------------------------------------------- usage failures (never fabricated)

    @Test
    void missingOrInvalidUsage_isAProviderFailure_neverZeroUsage() {
        for (String usage : List.of(
                "", ",\"usage\":{}", ",\"usage\":{\"input_tokens\":1}", ",\"usage\":{\"output_tokens\":1}",
                ",\"usage\":{\"input_tokens\":-1,\"output_tokens\":1}",
                ",\"usage\":{\"input_tokens\":\"12\",\"output_tokens\":1}",
                ",\"usage\":{\"input_tokens\":1.5,\"output_tokens\":1}",
                ",\"usage\":{\"input_tokens\":1,\"output_tokens\":null}",
                ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1,\"cache_read_input_tokens\":-2}",
                ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1,\"cache_read_input_tokens\":\"x\"}",
                ",\"usage\":[1,2]")) {
            String body = "{\"content\":[{\"type\":\"text\",\"text\":\"x\"}],\"stop_reason\":\"end_turn\"" + usage + "}";
            assertThatThrownBy(() -> port(respond(200, body)).invoke(request(10)))
                .as(usage).isInstanceOf(ExecutionProviderException.class);
        }
    }

    // ---------------------------------------------------------------- malformed and error responses

    @Test
    void malformedOrUnexpectedBodies_areProviderFailures() {
        for (String body : List.of("", "not json", "{", "[]", "null", "\"s\"", "{}", "{\"content\":\"text\"}",
                "{\"content\":{},\"usage\":{\"input_tokens\":1,\"output_tokens\":1}}")) {
            assertThatThrownBy(() -> port(respond(200, body)).invoke(request(10)))
                .as(body).isInstanceOf(ExecutionProviderException.class);
        }
        assertThatThrownBy(() -> port(respond(200, null)).invoke(request(10)))
            .isInstanceOf(ExecutionProviderException.class);
    }

    @Test
    void httpErrorStatuses_includingRateLimit_areProviderFailures_andNeverRetried() {
        for (int status : new int[] {400, 401, 403, 404, 429, 500, 502, 503, 529}) {
            AtomicInteger calls = new AtomicInteger();
            AnthropicMessagesExecutionPort p = port((u, h, b, t) -> {
                calls.incrementAndGet();
                return new HttpTransport.Response(status, "{\"error\":{\"message\":\"" + PROMPT + "\"}}");
            });
            assertThatThrownBy(() -> p.invoke(request(10))).as("status " + status)
                .isInstanceOf(ExecutionProviderException.class);
            assertThat(calls.get()).as("no retry for " + status).isEqualTo(1);
        }
    }

    @Test
    void timeoutAndConnectionFailure_mapToTheirDistinctFailures() {
        assertThatThrownBy(() -> port((u, h, b, t) -> {
            throw new HttpTransport.TransportTimeoutException();
        }).invoke(request(10))).isInstanceOf(ExecutionTimeoutException.class);
        assertThatThrownBy(() -> port((u, h, b, t) -> {
            throw new IOException("connection refused with " + KEY);
        }).invoke(request(10))).isInstanceOf(ExecutionProviderException.class)
            .satisfies(e -> assertThat(String.valueOf(e.getMessage())).doesNotContain(KEY));
    }

    // ---------------------------------------------------------------- secrets and content never leak

    @Test
    void credentialAndPromptNeverAppearInLogsExceptionsOrToStrings() {
        Logger adapterLog = (Logger) LoggerFactory.getLogger(AnthropicMessagesExecutionPort.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        adapterLog.addAppender(appender);
        try {
            for (HttpTransport t : List.<HttpTransport>of(
                    respond(500, PROMPT + KEY), respond(200, "garbage " + PROMPT),
                    (u, h, b, x) -> {
                        throw new HttpTransport.TransportTimeoutException();
                    })) {
                try {
                    port(t).invoke(request(10));
                } catch (RuntimeException e) {
                    assertThat(e.toString() + e.getMessage()).doesNotContain(KEY).doesNotContain(PROMPT);
                }
            }
        } finally {
            adapterLog.detachAppender(appender);
        }
        assertThat(appender.list).isNotEmpty();
        for (ILoggingEvent e : appender.list) {
            assertThat(e.getFormattedMessage()).doesNotContain(KEY).doesNotContain(PROMPT);
        }
        assertThat(config().toString()).doesNotContain(KEY).contains("<redacted>");
        assertThat(request(10).toString()).doesNotContain(PROMPT);
        assertThat(new HttpTransport.Response(200, PROMPT).toString()).doesNotContain(PROMPT);
    }

    // ---------------------------------------------------------------- configuration

    @Test
    void configuration_failsClosedAndKeepsTheCredentialOutOfSource() {
        assertThatThrownBy(() -> new AnthropicConfig(URI.create("http://api.example.test"), KEY, "v", 1, 1))
            .isInstanceOf(IllegalArgumentException.class);
        assertThat(new AnthropicConfig(URI.create("http://127.0.0.1:1"), KEY, "v", 1, 1)).isNotNull();
        assertThatThrownBy(() -> new AnthropicConfig(URI.create("https://h"), " ", "v", 1, 1))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AnthropicConfig.fromEnvironment(Map.of("EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS", "5")))
            .hasMessageContaining("EAIOC_ANTHROPIC_API_KEY");
        assertThatThrownBy(() -> AnthropicConfig.fromEnvironment(Map.of("EAIOC_ANTHROPIC_API_KEY", KEY)))
            .hasMessageContaining("EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS");
        assertThatThrownBy(() -> AnthropicConfig.fromEnvironment(
            Map.of("EAIOC_ANTHROPIC_API_KEY", KEY, "EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS", "abc")))
            .isInstanceOf(IllegalArgumentException.class).satisfies(e -> assertThat(e.getMessage()).doesNotContain(KEY));
        AnthropicConfig ok = AnthropicConfig.fromEnvironment(
            Map.of("EAIOC_ANTHROPIC_API_KEY", KEY, "EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS", "64"));
        assertThat(ok.baseUrl()).isEqualTo(URI.create("https://api.anthropic.com"));
        assertThat(ok.defaultMaxTokens()).isEqualTo(64);
    }

    // ---------------------------------------------------------------- real HTTP over loopback (no external call)

    @Test
    void realHttpOverLoopback_success_error_timeout_connectionRefused_noRetry() throws Exception {
        AtomicInteger hits = new AtomicInteger();
        AtomicReference<String> authHeader = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/messages", ex -> {
            hits.incrementAndGet();
            authHeader.set(ex.getRequestHeaders().getFirst("x-api-key"));
            String mode = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] out;
            int status = 200;
            if (mode.contains("SLOW")) {
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
            if (mode.contains("FAIL500")) {
                status = 500;
                out = "{}".getBytes(StandardCharsets.UTF_8);
            } else {
                out = OK_BODY.getBytes(StandardCharsets.UTF_8);
            }
            try {
                ex.sendResponseHeaders(status, out.length);
                ex.getResponseBody().write(out);
            } catch (IOException ignored) {
                // client already gave up (timeout case)
            } finally {
                ex.close();
            }
        });
        server.start();
        try {
            int portNo = server.getAddress().getPort();
            AnthropicConfig cfg = new AnthropicConfig(URI.create("http://127.0.0.1:" + portNo), KEY, "2023-06-01", 64, 1000);
            AnthropicMessagesExecutionPort p = AnthropicMessagesExecutionPort.withJdkTransport(cfg);

            ExecutionResult ok = p.invoke(req("hello"));
            assertThat(ok.content()).isEqualTo("Hello world");
            assertThat(authHeader.get()).isEqualTo(KEY);
            assertThat(hits.get()).isEqualTo(1);

            hits.set(0);
            assertThatThrownBy(() -> p.invoke(req("FAIL500"))).isInstanceOf(ExecutionProviderException.class);
            assertThat(hits.get()).as("a 5xx is never retried").isEqualTo(1);

            assertThatThrownBy(() -> p.invoke(new ExecutionRequest("req-s", "tenant-a", "m", "anthropic", "SLOW",
                10, 300, "req-s", Map.of()))).isInstanceOf(ExecutionTimeoutException.class);
        } finally {
            server.stop(0);
        }
        // the server is now closed: a connection failure, not a timeout
        AnthropicConfig dead = new AnthropicConfig(URI.create("http://127.0.0.1:" + server.getAddress().getPort()),
            KEY, "2023-06-01", 64, 500);
        assertThatThrownBy(() -> AnthropicMessagesExecutionPort.withJdkTransport(dead).invoke(req("x")))
            .isInstanceOf(ExecutionProviderException.class);
    }

    // ---------------------------------------------------------------- review follow-ups

    @Test
    void headerInjectionAndNonRootBaseUrls_areRejectedByTheConfiguration() {
        for (String bad : List.of("k\r\nx-evil: 1", "has space", "tab\tkey", "ключ")) {
            assertThatThrownBy(() -> new AnthropicConfig(URI.create("https://h.test"), bad, "v", 1, 1))
                .as(bad).isInstanceOf(IllegalArgumentException.class);
        }
        assertThatThrownBy(() -> new AnthropicConfig(URI.create("https://h.test"), KEY, "v\n1", 1, 1))
            .isInstanceOf(IllegalArgumentException.class);
        for (String url : List.of("https://h.test/gateway", "https://u:p@h.test", "https://h.test?x=1", "https://h.test#f")) {
            assertThatThrownBy(() -> new AnthropicConfig(URI.create(url), KEY, "v", 1, 1))
                .as(url).isInstanceOf(IllegalArgumentException.class);
        }
        assertThat(new AnthropicConfig(URI.create("https://h.test/"), KEY, "v", 1, 1)).isNotNull();
    }

    @Test
    void anUncheckedTransportFailure_isStillATypedProviderFailure_withoutEchoingAnything() {
        assertThatThrownBy(() -> port((u, h, b, t) -> {
            throw new IllegalStateException("boom " + KEY + PROMPT);
        }).invoke(request(10))).isInstanceOf(ExecutionProviderException.class)
            .satisfies(e -> assertThat(String.valueOf(e.getMessage()) + e).doesNotContain(KEY).doesNotContain(PROMPT));
    }

    @Test
    void aRequestForAnotherProvider_isNeverServedOrAttributedToThisOne() {
        AtomicInteger calls = new AtomicInteger();
        ExecutionRequest other = new ExecutionRequest("req-x", "tenant-a", "m", "some-other-provider", "p", 10, 1000, "req-x", Map.of());
        assertThatThrownBy(() -> port((u, h, b, t) -> {
            calls.incrementAndGet();
            return new HttpTransport.Response(200, OK_BODY);
        }).invoke(other)).isInstanceOf(ExecutionProviderException.class);
        assertThat(calls.get()).isZero();
    }

    @Test
    void duplicateJsonKeysAndHugeNumbers_areRejected_notSilentlyResolved() {
        String dup = "{\"content\":[],\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":1,\"input_tokens\":999,\"output_tokens\":1}}";
        assertThatThrownBy(() -> port(respond(200, dup)).invoke(request(10))).isInstanceOf(ExecutionProviderException.class);
        String huge = "{\"content\":[],\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":123456789012345678901234567890,\"output_tokens\":1}}";
        assertThatThrownBy(() -> port(respond(200, huge)).invoke(request(10))).isInstanceOf(ExecutionProviderException.class);
        String five = "{\"content\":[],\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":5.0,\"output_tokens\":1}}";
        assertThatThrownBy(() -> port(respond(200, five)).invoke(request(10))).isInstanceOf(ExecutionProviderException.class);
    }

    @Test
    void aBodyThatStallsAfterTheHeaders_isBoundedByTheTimeout_andAnOversizedBodyIsRejected() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/messages", ex -> {
            String mode = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            try {
                if (mode.contains("STALL")) {
                    ex.sendResponseHeaders(200, 1000);           // promises 1000 bytes, then writes nothing
                    ex.getResponseBody().flush();
                    Thread.sleep(3000);
                } else {
                    long size = 5L * 1024 * 1024;                // over the 4 MiB cap
                    ex.sendResponseHeaders(200, size);
                    byte[] chunk = new byte[64 * 1024];
                    java.util.Arrays.fill(chunk, (byte) ' ');
                    for (long sent = 0; sent < size; sent += chunk.length) {
                        ex.getResponseBody().write(chunk);
                    }
                }
            } catch (IOException | InterruptedException ignored) {
                // client gave up
            } finally {
                ex.close();
            }
        });
        server.start();
        try {
            AnthropicConfig cfg = new AnthropicConfig(
                URI.create("http://127.0.0.1:" + server.getAddress().getPort()), KEY, "2023-06-01", 64, 1000);
            AnthropicMessagesExecutionPort p = AnthropicMessagesExecutionPort.withJdkTransport(cfg);
            long t0 = System.nanoTime();
            assertThatThrownBy(() -> p.invoke(new ExecutionRequest("r", "tenant-a", "m", "anthropic", "STALL", 10, 400, "r", Map.of())))
                .isInstanceOf(ExecutionTimeoutException.class);
            assertThat((System.nanoTime() - t0) / 1_000_000L).as("returned near the deadline, not after the stall").isLessThan(2500L);
            assertThatThrownBy(() -> p.invoke(new ExecutionRequest("r2", "tenant-a", "m", "anthropic", "BIG", 10, 5000, "r2", Map.of())))
                .isInstanceOf(ExecutionProviderException.class);
        } finally {
            server.stop(0);
        }
    }

    private static ExecutionRequest req(String prompt) {
        return new ExecutionRequest("req-h", "tenant-a", "m", "anthropic", prompt, 10, 2000, "req-h", Map.of());
    }
}
