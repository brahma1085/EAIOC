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
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import tools.jackson.core.StreamReadConstraints;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.core.TokenStreamFactory;
import tools.jackson.core.json.JsonFactory;
import tools.jackson.core.json.JsonReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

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
                    // A VALID, fully parseable provider response whose only defect is its size: if the size cap were
                    // removed this body would parse and the call would SUCCEED, so the test below fails. (An earlier
                    // version streamed whitespace, which fails to parse anyway and so proved nothing.)
                    long padding = mode.contains("UNDER") ? 1024L * 1024 : 5L * 1024 * 1024;
                    byte[] head = ("{\"content\":[{\"type\":\"text\",\"text\":\"").getBytes(StandardCharsets.UTF_8);
                    byte[] tail = ("\"}],\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":1,\"output_tokens\":1}}")
                        .getBytes(StandardCharsets.UTF_8);
                    ex.sendResponseHeaders(200, head.length + padding + tail.length);
                    ex.getResponseBody().write(head);
                    byte[] chunk = new byte[64 * 1024];
                    java.util.Arrays.fill(chunk, (byte) 'a');   // non-whitespace content
                    for (long sent = 0; sent < padding; sent += chunk.length) {
                        ex.getResponseBody().write(chunk);
                    }
                    ex.getResponseBody().write(tail);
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
            // control: a valid ~1 MiB body (under the cap) succeeds, so the size alone is what the 5 MiB case trips on
            ExecutionResult under = p.invoke(new ExecutionRequest("r3", "tenant-a", "m", "anthropic", "UNDER", 10, 5000, "r3", Map.of()));
            assertThat(under.content()).hasSize(1024 * 1024);
            assertThatThrownBy(() -> p.invoke(new ExecutionRequest("r2", "tenant-a", "m", "anthropic", "BIG", 10, 5000, "r2", Map.of())))
                .isInstanceOf(ExecutionProviderException.class);
        } finally {
            server.stop(0);
        }
    }

    // ---------------------------------------------------------------- pre-live hardening (REM-P0.6.C-03)

    private static final String VALID_TAIL = "\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":1,\"output_tokens\":1}}";

    @Test
    void theSizeCap_isTheDiscriminator_atTheTransportLevel_withASmallLimit() throws Exception {
        String valid = "{\"content\":[{\"type\":\"text\",\"text\":\"" + "a".repeat(2000) + "\"}]," + VALID_TAIL;
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/x", ex -> {
            byte[] out = valid.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        server.start();
        try {
            URI uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/x");
            // same body: accepted under a roomy limit, rejected (typed, content-free) under a limit it exceeds
            assertThat(new JdkHttpTransport(1000, 64 * 1024).post(uri, Map.of(), "{}", 2000).body()).isEqualTo(valid);
            assertThatThrownBy(() -> new JdkHttpTransport(1000, 1024).post(uri, Map.of(), "{}", 2000))
                .isInstanceOf(HttpTransport.ResponseTooLargeException.class)
                .hasMessageNotContaining("aaaa");
        } finally {
            server.stop(0);
        }
    }

    @Test
    void aStalledBody_afterTheTimeout_hasItsConnectionClosedByTheClient_notLeftOpen() throws Exception {
        java.util.concurrent.atomic.AtomicBoolean serverSawClose = new java.util.concurrent.atomic.AtomicBoolean(false);
        java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.atomic.AtomicInteger writes = new java.util.concurrent.atomic.AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/messages", ex -> {
            try {
                ex.getRequestBody().readAllBytes();
                ex.sendResponseHeaders(200, 0);   // chunked: no length can overflow, so a write IOException can only come from the peer closing
                ex.getResponseBody().flush();
                byte[] chunk = new byte[8 * 1024];
                for (int i = 0; i < 400; i++) {            // up to ~4 s of probing writes
                    writes.set(i);
                    Thread.sleep(10);
                    ex.getResponseBody().write(chunk);
                    ex.getResponseBody().flush();
                }
            } catch (IOException e) {
                serverSawClose.set(true);                  // the client tore the connection down
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                ex.close();
                done.countDown();
            }
        });
        server.start();
        try {
            AnthropicConfig cfg = new AnthropicConfig(
                URI.create("http://127.0.0.1:" + server.getAddress().getPort()), KEY, "2023-06-01", 64, 1000);
            AnthropicMessagesExecutionPort p = AnthropicMessagesExecutionPort.withJdkTransport(cfg);
            assertThatThrownBy(() -> p.invoke(new ExecutionRequest("r", "tenant-a", "m", "anthropic", "x", 10, 300, "r", Map.of())))
                .isInstanceOf(ExecutionTimeoutException.class);
            assertThat(done.await(12, java.util.concurrent.TimeUnit.SECONDS)).isTrue();
            assertThat(serverSawClose.get()).as("the abandoned connection was closed (server write failed)").isTrue();
            assertThat(writes.get()).as("the write failed well before the probe loop would have ended on its own").isLessThan(300);
        } finally {
            server.stop(0);
        }
    }

    @Test
    void aRedirect_isNeverFollowed_andTheCredentialIsNeverSentToTheRedirectTarget() throws Exception {
        AtomicInteger targetHits = new AtomicInteger();
        AtomicReference<String> targetKey = new AtomicReference<>();
        HttpServer target = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        target.createContext("/", ex -> {
            targetHits.incrementAndGet();
            targetKey.set(ex.getRequestHeaders().getFirst("x-api-key"));
            byte[] out = OK_BODY.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        target.start();
        HttpServer origin = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        origin.createContext("/v1/messages", ex -> {
            ex.getResponseHeaders().add("Location", "http://127.0.0.1:" + target.getAddress().getPort() + "/v1/messages");
            ex.sendResponseHeaders(307, -1);                // 307 would preserve method and body if followed
            ex.close();
        });
        origin.start();
        try {
            AnthropicConfig cfg = new AnthropicConfig(
                URI.create("http://127.0.0.1:" + origin.getAddress().getPort()), KEY, "2023-06-01", 64, 1000);
            assertThatThrownBy(() -> AnthropicMessagesExecutionPort.withJdkTransport(cfg).invoke(req("hello")))
                .isInstanceOf(ExecutionProviderException.class);
            assertThat(targetHits.get()).as("the redirect target was never contacted").isZero();
            assertThat(targetKey.get()).isNull();
        } finally {
            origin.stop(0);
            target.stop(0);
        }
    }

    @Test
    void aNonOfficialBaseUrlFromTheEnvironment_needsASecondDeliberateSetting_andNeverEchoesTheKeyOrUrl() {
        Map<String, String> base = Map.of("EAIOC_ANTHROPIC_API_KEY", KEY, "EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS", "64");
        for (String url : List.of("https://evil.example.test", "http://127.0.0.1:9", "https://api.anthropic.com.evil.test",
                "https://api.anthropic.com:8443")) {
            Map<String, String> env = new java.util.HashMap<>(base);
            env.put("EAIOC_ANTHROPIC_BASE_URL", url);
            assertThatThrownBy(() -> AnthropicConfig.fromEnvironment(env)).as(url)
                .isInstanceOf(IllegalArgumentException.class)
                .satisfies(e -> assertThat(e.getMessage()).doesNotContain(KEY).doesNotContain("evil").doesNotContain("127.0.0.1"));
            env.put("EAIOC_ANTHROPIC_ALLOW_NON_DEFAULT_BASE_URL", "true");
            // deliberate opt-in: the structural rules still apply (https, or loopback http)
            if (url.startsWith("https://") || url.contains("127.0.0.1")) {
                assertThat(AnthropicConfig.fromEnvironment(env).baseUrl()).isEqualTo(URI.create(url));
            }
        }
        Map<String, String> official = new java.util.HashMap<>(base);
        official.put("EAIOC_ANTHROPIC_BASE_URL", "https://api.anthropic.com/");
        assertThat(AnthropicConfig.fromEnvironment(official).baseUrl().getHost()).isEqualTo("api.anthropic.com");
        Map<String, String> badOptIn = new java.util.HashMap<>(base);
        badOptIn.put("EAIOC_ANTHROPIC_BASE_URL", "http://evil.example.test");
        badOptIn.put("EAIOC_ANTHROPIC_ALLOW_NON_DEFAULT_BASE_URL", "true");
        assertThatThrownBy(() -> AnthropicConfig.fromEnvironment(badOptIn)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void theRequestBody_usesNoParameterRemovedByApiVersion20261021_andTheVersionHeaderIsConfigurable() {
        AtomicReference<String> sent = new AtomicReference<>();
        AtomicReference<Map<String, String>> hdr = new AtomicReference<>();
        new AnthropicMessagesExecutionPort(
            new AnthropicConfig(URI.create("https://api.example.test"), KEY, "2026-10-21", 256, 1000),
            (u, h, b, t) -> {
                sent.set(b);
                hdr.set(h);
                return new HttpTransport.Response(200, OK_BODY);
            }).invoke(request(10));
        assertThat(sent.get()).doesNotContain("temperature").doesNotContain("top_p").doesNotContain("top_k")
            .doesNotContain("\"document\"").doesNotContain("citations");
        assertThat(hdr.get()).containsEntry("anthropic-version", "2026-10-21");
        assertThat(AnthropicConfig.fromEnvironment(Map.of("EAIOC_ANTHROPIC_API_KEY", KEY,
            "EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS", "1", "EAIOC_ANTHROPIC_VERSION", "2026-10-21")).apiVersion())
            .isEqualTo("2026-10-21");
        assertThat(AnthropicConfig.DEFAULT_API_VERSION).isEqualTo("2023-06-01");
    }

    @Test
    void anUncheckedTransportDefect_isLoggedUnderItsOwnEvent_notAsAConnectionFailure_andNeverLeaks() {
        Logger adapterLog = (Logger) LoggerFactory.getLogger(AnthropicMessagesExecutionPort.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        adapterLog.addAppender(appender);
        try {
            assertThatThrownBy(() -> port((u, h, b, t) -> {
                throw new IllegalStateException("boom " + KEY + PROMPT);
            }).invoke(request(10))).isInstanceOf(ExecutionProviderException.class);
            assertThatThrownBy(() -> port((u, h, b, t) -> {
                throw new IOException("refused " + KEY);
            }).invoke(request(10))).isInstanceOf(ExecutionProviderException.class);
            assertThatThrownBy(() -> port((u, h, b, t) -> {
                throw new HttpTransport.ResponseTooLargeException();
            }).invoke(request(10))).isInstanceOf(ExecutionProviderException.class);
        } finally {
            adapterLog.detachAppender(appender);
        }
        String all = appender.list.stream().map(ILoggingEvent::getFormattedMessage).reduce("", (a, b) -> a + "\n" + b);
        assertThat(all).contains("PROVIDER_TRANSPORT_DEFECT").contains("PROVIDER_CONNECTION_FAILED")
            .contains("PROVIDER_RESPONSE_TOO_LARGE").contains("IllegalStateException")
            .doesNotContain(KEY).doesNotContain(PROMPT);
    }

    @Test
    void jsonRobustness_trailingTokensNestedDuplicatesAndNonIntegralOrHugeUsage_areRejected() {
        String ok = "{\"content\":[{\"type\":\"text\",\"text\":\"x\"}]," + VALID_TAIL;
        assertThat(port(respond(200, ok)).invoke(request(10)).usage().inputTokens()).isEqualTo(1);
        for (String bad : List.of(
                ok + " {\"x\":1}",                                   // trailing second value
                ok + "garbage",                                      // trailing junk
                ok + ",",                                            // trailing comma token
                "{\"content\":[{\"type\":\"text\",\"text\":\"a\",\"text\":\"b\"}]," + VALID_TAIL,   // nested duplicate key
                "{\"content\":[],\"usage\":{\"input_tokens\":1,\"output_tokens\":1},\"usage\":{\"input_tokens\":2,\"output_tokens\":2}}",
                "{\"content\":[]," + "\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":1e2,\"output_tokens\":1}}",
                "{\"content\":[],\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":9223372036854775808,\"output_tokens\":1}}",
                "{\"content\":[],\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":1,\"output_tokens\":0.5}}",
                "{\"content\":[],\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":true,\"output_tokens\":1}}",
                "{\"content\":[],\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":1,\"output_tokens\":1,\"cache_read_input_tokens\":1.5}}")) {
            assertThatThrownBy(() -> port(respond(200, bad)).invoke(request(10))).as(bad)
                .isInstanceOf(ExecutionProviderException.class);
        }
        // a deeply nested document is a typed failure, not a stack overflow or an untyped exception
        String deep = "[".repeat(5000) + "]".repeat(5000);
        assertThatThrownBy(() -> port(respond(200, deep)).invoke(request(10))).isInstanceOf(ExecutionProviderException.class);
    }

    private static ExecutionRequest req(String prompt) {
        return new ExecutionRequest("req-h", "tenant-a", "m", "anthropic", prompt, 10, 2000, "req-h", Map.of());
    }

    // ---------------------------------------------------------------- reasoning usage (REM-P0.6.C-06)

    private static final String INVALID_DETAIL = "PROVIDER_USAGE_DETAIL_INVALID";

    private static String usageBody(String usageMembers) {
        return "{\"content\":[{\"type\":\"text\",\"text\":\"x\"}],\"stop_reason\":\"end_turn\",\"usage\":{"
            + usageMembers + "}}";
    }

    private static String withDetails(String details) {
        return "\"input_tokens\":1000,\"output_tokens\":200,\"output_tokens_details\":" + details;
    }

    /** Runs {@code action} and returns the adapter's invalid-detail log events. */
    private static List<ILoggingEvent> detailWarnings(Runnable action) {
        Logger adapterLog = (Logger) LoggerFactory.getLogger(AnthropicMessagesExecutionPort.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        adapterLog.addAppender(appender);
        try {
            action.run();
        } finally {
            adapterLog.detachAppender(appender);
        }
        return appender.list.stream().filter(e -> e.getFormattedMessage().contains(INVALID_DETAIL)).toList();
    }

    private static ExecutionUsage usageOf(String usageMembers, List<ILoggingEvent> warnings) {
        List<ExecutionUsage> out = new ArrayList<>();
        warnings.addAll(detailWarnings(
            () -> out.add(port(respond(200, usageBody(usageMembers))).invoke(request(10)).usage())));
        return out.get(0);
    }

    @Test
    void thinkingTokens_areReportedAsAPartOfOutputTokens_neverAddedToThem() {
        for (long thinking : new long[] {0, 50, 200}) { // zero stays zero; equal to output_tokens is valid
            List<ILoggingEvent> warnings = new ArrayList<>();

            ExecutionUsage u = usageOf(withDetails("{\"thinking_tokens\":" + thinking + "}"), warnings);

            assertThat(u.reasoningTokens()).isEqualTo(thinking);
            assertThat(u.outputTokens()).isEqualTo(200);
            assertThat(u.inputTokens()).isEqualTo(1000);
            assertThat(u.reasoningInclusion()).isEqualTo(ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT);
            assertThat(warnings).isEmpty();
        }
    }

    @Test
    void anAbsentOrNullDetail_staysNull_notZero_andIsNotWarnedAbout() {
        for (String members : List.of("\"input_tokens\":1000,\"output_tokens\":200", withDetails("null"),
                withDetails("{}"), withDetails("{\"thinking_tokens\":null}"))) {
            List<ILoggingEvent> warnings = new ArrayList<>();

            ExecutionUsage u = usageOf(members, warnings);

            assertThat(u.reasoningTokens()).as(members).isNull();
            assertThat(u.reasoningInclusion()).isEqualTo(ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT);
            assertThat(warnings).as(members).isEmpty();
        }
    }

    @Test
    void anUnusableDetail_isDroppedWithOneContentFreeWarning_andTheBilledResponseIsKept() {
        for (String details : List.of("{\"thinking_tokens\":-1}", "{\"thinking_tokens\":1.5}",
                "{\"thinking_tokens\":5.0}", "{\"thinking_tokens\":\"VALUE-MARKER\"}", "{\"thinking_tokens\":true}",
                "{\"thinking_tokens\":[1]}", "{\"thinking_tokens\":{}}", "{\"thinking_tokens\":201}",
                "{\"thinking_tokens\":987654321}", "{\"thinking_tokens\":123456789012345678901234567890}",
                "\"VALUE-MARKER\"", "[1]", "5", "true")) {
            List<ILoggingEvent> warnings = new ArrayList<>();

            ExecutionUsage u = usageOf(withDetails(details), warnings);

            assertThat(u.reasoningTokens()).as(details).isNull();
            assertThat(u.inputTokens()).isEqualTo(1000);
            assertThat(u.outputTokens()).isEqualTo(200);
            assertThat(u.reasoningInclusion()).isEqualTo(ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT);
            assertThat(warnings).as(details).hasSize(1);
            assertThat(warnings.get(0).getLevel().toString()).isEqualTo("WARN");
            assertThat(warnings.get(0).getFormattedMessage())
                .contains("tenant_id=tenant-a").contains("request_id=req-1").contains("component_id=PROVIDER-ADAPTER")
                .doesNotContain("VALUE-MARKER").doesNotContain("987654321").doesNotContain("123456789012345678901234567890")
                .doesNotContain(PROMPT).doesNotContain(KEY);
        }
    }

    @Test
    void theAcceptedRange_isZeroToLongMax_boundedByOutputTokens() {
        String max = Long.toString(Long.MAX_VALUE);
        String overMax = "9223372036854775808";
        String head = "\"input_tokens\":1,\"output_tokens\":" + max + ",\"output_tokens_details\":{\"thinking_tokens\":";
        List<ILoggingEvent> warnings = new ArrayList<>();

        assertThat(usageOf(head + max + "}", warnings).reasoningTokens()).isEqualTo(Long.MAX_VALUE);
        assertThat(warnings).isEmpty();
        assertThat(usageOf(head + overMax + "}", warnings).reasoningTokens()).isNull();
        assertThat(warnings).hasSize(1);
    }

    @Test
    void aRejectedResponse_logsNoDetailWarning_andMandatoryUsageFailuresAreUnchanged() {
        for (String members : List.of(
                "\"input_tokens\":1,\"output_tokens\":-1,\"output_tokens_details\":{\"thinking_tokens\":\"x\"}",
                "\"input_tokens\":1,\"output_tokens\":1,\"cache_read_input_tokens\":-2,"
                    + "\"output_tokens_details\":{\"thinking_tokens\":\"x\"}")) {
            List<ILoggingEvent> warnings = detailWarnings(() -> assertThatThrownBy(
                () -> port(respond(200, usageBody(members))).invoke(request(10)))
                    .isInstanceOf(ExecutionProviderException.class));

            assertThat(warnings).as(members).isEmpty();
        }
    }

    // ------------------------------------------------ bounded fallback for an unparsable optional detail

    /** Distinctive text before the target: escapes, an escaped brace, a surrogate pair, multibyte characters. */
    private static final String FB_TEXT_JSON = "h\\u00e9llo \\\"}\\\\ \uD83D\uDE00 \u65E5\u672C";
    private static final String FB_TEXT = "h\u00e9llo \"}\\ \uD83D\uDE00 \u65E5\u672C";
    private static final String FB_HEAD = "{\"id\":\"msg_1\",\"model\":\"claude-alias\",\"content\":[{\"type\":\"text\","
        + "\"text\":\"" + FB_TEXT_JSON + "\"}],\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":10,"
        + "\"output_tokens\":200,";
    /** Valid siblings after the target: a later usage member and a later root member. */
    private static final String FB_TAIL = ",\"cache_read_input_tokens\":3},\"zz\":{\"k\":[1,2,{\"q\":\"}\"}]}}";

    private static String digits(int n) {
        return "1".repeat(n);
    }

    private static String fallbackBody(String detailValue) {
        return FB_HEAD + "\"output_tokens_details\":" + detailValue + FB_TAIL;
    }

    private static ExecutionResult accepted(String body, List<ILoggingEvent> warnings) {
        List<ExecutionResult> out = new ArrayList<>();
        warnings.addAll(detailWarnings(() -> out.add(port(respond(200, body)).invoke(request(10)))));
        return out.get(0);
    }

    /** The billed response is kept, the detail is unknown (never zero) and exactly one content-free warning is logged. */
    private static void assertDroppedAndKept(String label, ExecutionResult r, List<ILoggingEvent> warnings) {
        assertThat(r.usage().inputTokens()).as(label).isEqualTo(10);
        assertThat(r.usage().outputTokens()).as(label).isEqualTo(200);
        assertThat(r.usage().reasoningTokens()).as(label).isNull();
        assertThat(r.usage().reasoningInclusion()).isEqualTo(ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT);
        assertThat(r.cacheReadTokens()).as(label).isEqualTo(3L);
        assertThat(r.content()).as(label).isEqualTo(FB_TEXT);
        assertThat(r.finishReason()).isEqualTo(ExecutionResult.FinishReason.STOP);
        assertThat(warnings).as(label).hasSize(1);
        assertThat(warnings.get(0).getFormattedMessage()).contains("tenant_id=tenant-a").contains("request_id=req-1")
            .doesNotContain("1111").doesNotContain(FB_TEXT).doesNotContain(PROMPT).doesNotContain(KEY);
    }

    private static void assertRejectedWithoutDetailWarning(String label, String body) {
        List<ILoggingEvent> warnings = detailWarnings(() -> assertThatThrownBy(
            () -> port(respond(200, body)).invoke(request(10))).as(label)
                .isInstanceOf(ExecutionProviderException.class));
        assertThat(warnings).as(label).isEmpty();
    }

    @Test
    void anOptionalDetailThatTheStrictParserRefuses_isDiscarded_andTheBilledResponseIsKept() {
        for (String detail : List.of(
                "{\"thinking_tokens\":" + digits(1001) + "}",                         // just over the strict limit
                "{\"thinking_tokens\":" + digits(1500) + "}",
                "{\"thinking_tokens\":1,\"thinking_tokens\":2}",                      // duplicate in the detail
                "{\"a\":{\"b\":1,\"b\":2},\"c\":[{\"d\":1,\"d\":2}]}",                // nested duplicates only inside it
                "{\"thinking_tokens\":" + digits(1001) + ",\"thinking_tokens\":" + digits(1001) + "}",
                "[" + digits(1001) + "]",                                              // array with an oversized number
                "[[{\"x\":" + digits(1200) + "}],{\"y\":1,\"y\":2}]",
                digits(1001),                                                          // the value is itself an oversized number
                "-" + digits(1001),
                "1." + digits(1001),
                "1e" + digits(1001))) {
            List<ILoggingEvent> warnings = new ArrayList<>();

            ExecutionResult r = accepted(fallbackBody(detail), warnings);

            assertDroppedAndKept(detail.length() > 40 ? detail.substring(0, 40) : detail, r, warnings);
        }
    }

    @Test
    void aStrictlyValidBody_neverEntersTheFallback_soAValidDetailIsNeverDiscarded() {
        // had the scanner run first, the valid detail would have been dropped to null with a warning
        List<ILoggingEvent> warnings = new ArrayList<>();

        ExecutionResult r = accepted(fallbackBody("{\"thinking_tokens\":50}"), warnings);

        assertThat(r.usage().reasoningTokens()).isEqualTo(50L);
        assertThat(r.content()).isEqualTo(FB_TEXT);
        assertThat(warnings).isEmpty();
        assertThat(new ExecutionUsage(1, 1, null, null).reasoningInclusion())
            .isEqualTo(ExecutionUsage.ReasoningInclusion.UNKNOWN);
    }

    @Test
    void aStringDetailWithNumericContent_isStrictlyValid_andTakesTheOrdinaryOneWarningPath() {
        List<ILoggingEvent> warnings = new ArrayList<>();

        ExecutionResult r = accepted(fallbackBody("\"" + digits(1500) + "\""), warnings);

        assertDroppedAndKept("string detail", r, warnings);
    }

    @Test
    void theFallback_keepsTheServedModelAndStopReasonOfTheAcceptedTree() {
        List<AnthropicMessagesExecutionPort.Observation> seen = new ArrayList<>();
        List<ILoggingEvent> warnings = detailWarnings(() -> new AnthropicMessagesExecutionPort(config(),
            respond(200, fallbackBody("{\"thinking_tokens\":" + digits(1001) + "}")), seen::add).invoke(request(10)));

        assertThat(warnings).hasSize(1);
        assertThat(seen).hasSize(1);
        assertThat(seen.get(0).outcome()).isEqualTo("SUCCESS");
        assertThat(seen.get(0).providerStopReason()).isEqualTo("end_turn");
        assertThat(seen.get(0).providerServedModel()).isEqualTo("claude-alias");
        assertThat(seen.get(0).cacheReadInputTokens()).isEqualTo(3L);
    }

    @Test
    void theFallback_acceptsNearTheTransportBodyCap_andDeclinesOneDigitBeyondTheScannerLimit() {
        int cap = 4 * 1024 * 1024;                 // JdkHttpTransport.MAX_BODY_BYTES; the number limit is aligned to it
        String shell = fallbackBody("{\"thinking_tokens\":}");
        String near = fallbackBody("{\"thinking_tokens\":" + digits(cap - shell.length()) + "}");
        assertThat(near.length()).isEqualTo(cap);
        List<ILoggingEvent> warnings = new ArrayList<>();

        ExecutionResult r = accepted(near, warnings);

        assertDroppedAndKept("near cap", r, warnings);
        String limit = fallbackBody("{\"thinking_tokens\":" + digits(4_194_304) + "}");
        warnings.clear();
        assertDroppedAndKept("at scanner limit", accepted(limit, warnings), warnings);
        assertRejectedWithoutDetailWarning("beyond scanner limit",
            fallbackBody("{\"thinking_tokens\":" + digits(4_194_305) + "}"));
    }

    @Test
    void theFallback_handlesLargeValuesAndDeepButPermittedNesting() {
        String bigString = "x".repeat(2_000_000);
        for (String detail : List.of(
                "{\"s\":\"" + bigString + "\",\"s\":1}",                                      // large string + duplicate
                "[".repeat(497) + digits(1001) + "]".repeat(497),                              // depth 2 + 497 + number
                "{\"a\":1".repeat(1) + ",\"a\":2}")) {
            List<ILoggingEvent> warnings = new ArrayList<>();

            assertDroppedAndKept("large/deep", accepted(fallbackBody(detail), warnings), warnings);
        }
        // one level beyond the nesting limit of 500 (root + usage + 499 arrays) is a rejection, never an acceptance
        assertRejectedWithoutDetailWarning("depth 501", fallbackBody("[".repeat(499) + digits(1001) + "]".repeat(499)));
    }

    @Test
    void layoutAndEncoding_areCarriedByExactUtf16Offsets_withWhitespaceAndCrlf() {
        String detail = "{\r\n  \"thinking_tokens\" :\r\n " + digits(1100) + " ,\r\n  \"t\\u00e9\":\"\uD83D\uDE00}\"\r\n}";
        String spaced = FB_HEAD + "\"output_tokens_details\"\r\n  :\r\n\t" + detail + "\r\n  " + FB_TAIL;
        List<ILoggingEvent> warnings = new ArrayList<>();

        assertDroppedAndKept("crlf", accepted(spaced, warnings), warnings);
        // member order: details first, then more members, then a late root sibling
        String first = "{\"usage\":{\"output_tokens_details\":{\"a\":" + digits(1100) + "},\"input_tokens\":10,"
            + "\"output_tokens\":200,\"cache_read_input_tokens\":3},\"content\":[{\"type\":\"text\",\"text\":\""
            + FB_TEXT_JSON + "\"}],\"stop_reason\":\"end_turn\",\"model\":\"claude-alias\"}";
        warnings.clear();
        assertDroppedAndKept("first", accepted(first, warnings), warnings);
    }

    @Test
    void theScannerRange_isTheExactValueText_forEveryTokenKind() throws Exception {
        for (String value : List.of("5", "-7", "1.5", "-2.5e+3", "1E9", "true", "false", "null", "\"\"", "\"a b\"",
                "\"esc \\\" \\\\ \\u00e9 } {\"", "\"\uD83D\uDE00 \u65E5\u672C\"", "{}", "[]", "{\"a\":[1,{\"b\":\"}\"}]}",
                "[[],{},[{}]]", "\"" + "z".repeat(300_000) + "\"")) {
            for (String layout : List.of("%s", " \r\n\t%s \r\n", "%s ")) {
                String v = layout.formatted(value);
                String body = "{\"a\":\"\uD83D\uDE00 {\\\"usage\\\":1}\",\"usage\":{\"x\":[1,2],\"output_tokens_details\":" + v
                    + ",\"y\":{\"output_tokens_details\":3}},\"z\":null}";

                int[] range = locate(body);

                assertThat(range).as(value.length() > 30 ? value.substring(0, 30) : value).isNotNull();
                assertThat(body.substring(range[0], range[1])).isEqualTo(value);
            }
        }
    }

    @Test
    void theScannerDeclines_whateverIsAmbiguousIncompleteOrNotThePath() throws Exception {
        String u = "\"usage\":{\"input_tokens\":1,\"output_tokens\":1,\"output_tokens_details\":5}";
        String ok = "{" + u + "}";
        assertThat(locate(ok)).isNotNull();
        for (String bad : List.of(
                "[" + u + "]", "\"x\"", "5", "", "{",                                               // not a root object
                "{" + u + ",\"usage\":{\"output_tokens_details\":6}}",                              // duplicate root usage
                "{\"usage\":{\"output_tokens_details\":5,\"output_tokens_details\":6}}",           // duplicate details
                "{\"usage\":{\"input_tokens\":1}}", "{\"x\":1}",                                    // missing member
                "{\"usage\":[{\"output_tokens_details\":5}]}", "{\"usage\":\"s\"}", "{\"usage\":null}",
                "{\"x\":{" + u + "}}",                                                              // usage not at the root
                "{\"x\":{\"output_tokens_details\":5}}",                                            // details not in usage
                "{\"usage\":{\"x\":{\"output_tokens_details\":5}}}",                                // details nested deeper
                "{\"s\":\"\\\"usage\\\":{\\\"output_tokens_details\\\":5}\"}",                      // names only inside a string
                "{\"usage\":{\"output_tokens_details\":}}", "{\"usage\":{\"output_tokens_details\":5,}}",
                // the four cases where skipChildren() returns normally although the document is not complete
                "{\"usage\":{\"input_tokens\":1,\"output_tokens_details\":{\"a\":1}}",              // root brace swallowed
                "{\"usage\":{\"output_tokens_details\":{\"a\":1}}",                                 // truncated
                ok + "garbage", ok + "}", ok + " {\"x\":1}", ok + ",", ok + "[")) {
            assertThat(locate(bad)).as(bad).isNull();
        }
    }

    @Test
    void theFallback_rejectsWhatIsMalformedInsideTheDetail_orOutsideIt() {
        String big = "{\"thinking_tokens\":" + digits(1001) + "}";
        List<String> malformed = List.of("{", "{\"a\"", "{\"a\":", "{\"a\":1", "{\"a\" 1}", "{\"a\":1,}", "{,}", "{\"a\":1 \"b\":2}",
            "[", "[1", "[1,,2]", "[1,]", "[1 2]", "[1}", "{\"a\":1]", "\"abc", "\"\\q\"", "\"\\u12\"", "\"a\nb\"",
            "tru", "nul", "01", "1.", "-", ".5", "+1", "{a:1}", "{'a':1}", "NaN", "Infinity", "1e", "0x1", "[}", "{]", "}",
            "]", ":", ",");
        for (String m : malformed) {
            // inside the target (the oversized number keeps the strict parser failing for a second reason too)
            assertRejectedWithoutDetailWarning("in target " + m, fallbackBody("[" + digits(1001) + "," + m + "]"));
            assertRejectedWithoutDetailWarning("target is " + m, fallbackBody(m));
            // elsewhere while the target is a perfectly discardable one
            assertRejectedWithoutDetailWarning("before " + m, FB_HEAD + "\"p\":" + m + ",\"output_tokens_details\":" + big + FB_TAIL);
            assertRejectedWithoutDetailWarning("after " + m, fallbackBody(big).replace("\"zz\":", "\"q\":" + m + ",\"zz\":"));
            assertRejectedWithoutDetailWarning("tail " + m, fallbackBody(big) + m);
        }
    }

    @Test
    void theFallback_rejectsTheFourIncompleteDocumentsThatSkipChildrenWouldNotRevealAlone() {
        String big = "{\"thinking_tokens\":" + digits(1001) + "}";
        String head = "{\"content\":[],\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":1,\"output_tokens\":1,"
            + "\"output_tokens_details\":";
        String ok = head + big + "}}";
        assertDroppedAndKept2(ok);                                                     // valid control, nothing after the target
        String withSiblings = head + big + ",\"cache_read_input_tokens\":2},\"extra\":{\"k\":[1]}}";
        assertDroppedAndKept2(withSiblings);                                           // valid control with later siblings
        assertRejectedWithoutDetailWarning("missing target brace",
            head + "{\"thinking_tokens\":" + digits(1001) + "}}");                     // target, usage swallow the root's close
        assertRejectedWithoutDetailWarning("truncated", head + big + ",\"cache_read_input_tokens\":2},\"extra\":{\"k\":[1");
        assertRejectedWithoutDetailWarning("trailing garbage", ok + "garbage");
        assertRejectedWithoutDetailWarning("extra closing brace", ok + "}");
        assertRejectedWithoutDetailWarning("second root", ok + ok);
    }

    private static void assertDroppedAndKept2(String body) {
        List<ILoggingEvent> warnings = new ArrayList<>();
        ExecutionResult r = accepted(body, warnings);
        assertThat(r.usage().inputTokens()).isEqualTo(1);
        assertThat(r.usage().reasoningTokens()).isNull();
        assertThat(warnings).hasSize(1);
    }

    @Test
    void theFallback_rejectsAmbiguityAndInvalidContentOutsideTheExactTarget() {
        String big = digits(1001);
        String d = "\"output_tokens_details\":{\"thinking_tokens\":" + big + "}";
        String content = "\"content\":[{\"type\":\"text\",\"text\":\"x\"}],\"stop_reason\":\"end_turn\"";
        for (String body : List.of(
                // duplicate root usage / duplicate direct details / duplicate mandatory / duplicate unrelated keys
                "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1," + d + "},\"usage\":{\"input_tokens\":1,\"output_tokens\":1}}",
                "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1," + d + "," + d + "}}",
                "{" + content + ",\"usage\":{\"input_tokens\":1,\"input_tokens\":2,\"output_tokens\":1," + d + "}}",
                "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1,\"output_tokens\":2," + d + "}}",
                "{" + content + ",\"k\":1,\"k\":2,\"usage\":{\"input_tokens\":1,\"output_tokens\":1," + d + "}}",
                "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1," + d + ",\"u\":{\"w\":1,\"w\":2}}}",
                // usage or details at the wrong place, or the names only inside strings
                "{\"x\":{\"usage\":{\"input_tokens\":1,\"output_tokens\":1," + d + "}}," + content + "}",
                "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1,\"n\":{" + d + "}}}",
                "{" + content + ",\"" + "output_tokens_details\":{\"thinking_tokens\":" + big + "},\"usage\":{\"input_tokens\":1,\"output_tokens\":1}}",
                "{\"content\":[{\"type\":\"text\",\"text\":\"\\\"usage\\\":{\\\"output_tokens_details\\\":1}\"}],"
                    + "\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":1,\"output_tokens\":1},\"n\":" + big + "}",
                // missing usage / missing details / wrong-shaped usage
                "{" + content + ",\"n\":" + big + "}",
                "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1},\"n\":" + big + "}",
                "{" + content + ",\"usage\":[{\"input_tokens\":1,\"output_tokens\":1," + d + "}]}",
                "{" + content + ",\"usage\":\"" + big + "\",\"n\":" + big + "}",
                // oversized numbers outside the target, in mandatory fields, or in siblings of the target
                "{" + content + ",\"usage\":{\"input_tokens\":" + big + ",\"output_tokens\":1," + d + "}}",
                "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":" + big + "," + d + "}}",
                "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1,\"cache_read_input_tokens\":" + big + "," + d + "}}",
                "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1," + d + ",\"s\":" + big + "}}",
                "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1," + d + "},\"s\":[" + big + "]}",
                // a complete JSON value at the wrong semantic place is never the one removed
                "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1,\"output_tokens_details\":null,\"n\":" + big + "}}",
                // not an object root
                "[" + big + "]", big, "\"" + big + "\"")) {
            assertRejectedWithoutDetailWarning(body.length() > 60 ? body.substring(0, 60) : body, body);
        }
        // a mandatory field that is invalid after a successful discard is still the ordinary rejection
        assertRejectedWithoutDetailWarning("invalid mandatory after discard",
            "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":-1," + d + "}}");
        assertRejectedWithoutDetailWarning("invalid cache after discard",
            "{" + content + ",\"usage\":{\"input_tokens\":1,\"output_tokens\":1,\"cache_read_input_tokens\":-3," + d + "}}");
        assertRejectedWithoutDetailWarning("no content after discard",
            "{\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":1,\"output_tokens\":1," + d + "}}");
    }

    @Test
    void theScannerFactory_matchesTheStrictOne_exceptTheNumberLengthLimit() throws Exception {
        Field m = AnthropicMessagesExecutionPort.class.getDeclaredField("MAPPER");
        Field l = AnthropicMessagesExecutionPort.class.getDeclaredField("LOCATOR_FACTORY");
        m.setAccessible(true);
        l.setAccessible(true);
        JsonMapper strict = (JsonMapper) m.get(null);
        JsonFactory strictFactory = (JsonFactory) strict.tokenStreamFactory();
        JsonFactory locator = (JsonFactory) l.get(null);

        for (StreamReadFeature f : StreamReadFeature.values()) {
            assertThat(locator.isEnabled(f)).as(f.name()).isEqualTo(strictFactory.isEnabled(f));
        }
        for (JsonReadFeature f : JsonReadFeature.values()) {
            assertThat(locator.isEnabled(f)).as(f.name()).isEqualTo(strictFactory.isEnabled(f)).isFalse();
        }
        for (TokenStreamFactory.Feature f : TokenStreamFactory.Feature.values()) {
            assertThat(locator.isEnabled(f)).as(f.name()).isEqualTo(strictFactory.isEnabled(f));
        }
        assertThat(strictFactory.isEnabled(StreamReadFeature.STRICT_DUPLICATE_DETECTION)).isFalse();   // factory level
        assertThat(locator.isEnabled(StreamReadFeature.STRICT_DUPLICATE_DETECTION)).isFalse();
        // the strict mapper still rejects duplicates and trailing tokens at read time
        assertThat(strict.isEnabled(StreamReadFeature.STRICT_DUPLICATE_DETECTION)).isTrue();
        assertThat(strict.isEnabled(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)).isTrue();

        StreamReadConstraints s = strictFactory.streamReadConstraints();
        StreamReadConstraints c = locator.streamReadConstraints();
        assertThat(c.getMaxNestingDepth()).isEqualTo(s.getMaxNestingDepth()).isEqualTo(500);
        assertThat(c.getMaxStringLength()).isEqualTo(s.getMaxStringLength()).isEqualTo(100_000_000);
        assertThat(c.getMaxNameLength()).isEqualTo(s.getMaxNameLength()).isEqualTo(50_000);
        assertThat(c.getMaxDocumentLength()).isEqualTo(s.getMaxDocumentLength()).isEqualTo(-1L);
        assertThat(c.getMaxTokenCount()).isEqualTo(s.getMaxTokenCount()).isEqualTo(-1L);
        assertThat(s.getMaxNumberLength()).isEqualTo(1000);
        assertThat(c.getMaxNumberLength()).isEqualTo(4_194_304);
    }

    private static int[] locate(String body) throws Exception {
        Method m = AnthropicMessagesExecutionPort.class.getDeclaredMethod("locateOptionalDetail", String.class);
        m.setAccessible(true);
        return (int[]) m.invoke(null, body);
    }
}
