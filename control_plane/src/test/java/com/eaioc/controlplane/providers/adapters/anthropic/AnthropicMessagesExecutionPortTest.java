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
}
