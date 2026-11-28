package com.eaioc.controlplane.providers.adapters.anthropic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eaioc.controlplane.providers.adapters.ExecutionProviderException;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionTimeoutException;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicMessagesExecutionPort.Observation;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * {@code REM-P0.6.C-04C}: the per-attempt {@link Observation}. Offline only: a scripted transport and a
 * loopback server; the API key is a fixed fake and no test reaches any real provider. Nothing here asserts a
 * timing threshold (latency is only required to be present and non-negative).
 */
class AnthropicObservationTest {

    private static final String KEY = "sk-test-FAKE-KEY-0123456789";
    private static final String PROMPT = "super secret prompt text 98765";
    private static final String BODY = """
        {"content":[{"type":"text","text":"RESPONSE-CONTENT-MARKER"}],"stop_reason":"end_turn",
         "usage":{"input_tokens":23,"output_tokens":5,"cache_read_input_tokens":3,"cache_creation_input_tokens":0}}""";

    private static final AnthropicConfig CFG =
        new AnthropicConfig(URI.create("https://api.example.test"), KEY, "2023-06-01", 256, 1000);

    private static ExecutionRequest request(String provider) {
        return new ExecutionRequest("req-1", "tenant-a", "model-x", provider, PROMPT, 100, 2000, "req-1", Map.of());
    }

    private static AnthropicMessagesExecutionPort port(HttpTransport t, List<Observation> sink) {
        return new AnthropicMessagesExecutionPort(CFG, t, sink::add);
    }

    @Test
    void success_exposesStatusRequestIdStopReasonCacheAndLatency_andNothingElse() {
        List<Observation> seen = new ArrayList<>();
        ExecutionResult r = port((u, h, b, t) -> new HttpTransport.Response(200, BODY, "req_01ABCdef-123"), seen)
            .invoke(request("anthropic"));

        assertThat(seen).hasSize(1);
        Observation o = seen.get(0);
        assertThat(o.outcome()).isEqualTo("SUCCESS");
        assertThat(o.httpStatus()).isEqualTo(200);
        assertThat(o.providerRequestId()).isEqualTo("req_01ABCdef-123");
        assertThat(o.providerStopReason()).isEqualTo("end_turn");
        assertThat(o.cacheReadInputTokens()).isEqualTo(3L);
        assertThat(o.cacheCreationInputTokens()).isEqualTo(0L);
        assertThat(o.latencyMs()).isNotNull().isGreaterThanOrEqualTo(0L);
        assertThat(o.latencyMs()).isEqualTo(r.latencyMs());
        assertThat(o.toString()).doesNotContain(PROMPT).doesNotContain(KEY).doesNotContain("RESPONSE-CONTENT-MARKER");
    }

    @Test
    void absentOrUnsafeProviderText_isNotCaptured_neverInventedOrEchoed() {
        String noCache = "{\"content\":[],\"stop_reason\":\"line1\\nline2 with spaces\","
            + "\"usage\":{\"input_tokens\":1,\"output_tokens\":1}}";
        List<Observation> seen = new ArrayList<>();
        port((u, h, b, t) -> new HttpTransport.Response(200, noCache, "bad id with spaces\r\nx-evil: 1"), seen)
            .invoke(request("anthropic"));
        Observation o = seen.get(0);
        assertThat(o.providerRequestId()).isNull();
        assertThat(o.providerStopReason()).isNull();
        assertThat(o.cacheReadInputTokens()).as("absent usage member stays null, not zero").isNull();
        assertThat(o.cacheCreationInputTokens()).isNull();

        List<Observation> none = new ArrayList<>();
        port((u, h, b, t) -> new HttpTransport.Response(200, BODY), none).invoke(request("anthropic"));
        assertThat(none.get(0).providerRequestId()).as("no header means no id").isNull();

        List<Observation> longId = new ArrayList<>();
        port((u, h, b, t) -> new HttpTransport.Response(200, BODY, "a".repeat(129)), longId).invoke(request("anthropic"));
        assertThat(longId.get(0).providerRequestId()).isNull();
    }

    @Test
    void failures_areClassifiedAndObservedExactlyOnce_withNoContent() {
        List<Observation> http = new ArrayList<>();
        assertThatThrownBy(() -> port((u, h, b, t) ->
            new HttpTransport.Response(429, "{\"error\":\"" + PROMPT + "\"}", "req_rate"), http).invoke(request("anthropic")))
            .isInstanceOf(ExecutionProviderException.class);
        assertThat(http).hasSize(1);
        assertThat(http.get(0).outcome()).isEqualTo("HTTP_ERROR");
        assertThat(http.get(0).httpStatus()).isEqualTo(429);
        assertThat(http.get(0).providerRequestId()).isEqualTo("req_rate");
        assertThat(http.get(0).providerStopReason()).isNull();
        assertThat(http.get(0).toString()).doesNotContain(PROMPT);

        List<Observation> invalid = new ArrayList<>();
        assertThatThrownBy(() -> port((u, h, b, t) -> new HttpTransport.Response(200, "not json", "req_x"), invalid)
            .invoke(request("anthropic"))).isInstanceOf(ExecutionProviderException.class);
        assertThat(invalid).hasSize(1);
        assertThat(invalid.get(0).outcome()).isEqualTo("RESPONSE_INVALID");
        assertThat(invalid.get(0).httpStatus()).isEqualTo(200);

        List<Observation> timeout = new ArrayList<>();
        assertThatThrownBy(() -> port((u, h, b, t) -> {
            throw new HttpTransport.TransportTimeoutException();
        }, timeout).invoke(request("anthropic"))).isInstanceOf(ExecutionTimeoutException.class);
        assertThat(timeout).hasSize(1);
        assertThat(timeout.get(0).outcome()).isEqualTo("TIMEOUT");
        assertThat(timeout.get(0).httpStatus()).isNull();

        List<Observation> conn = new ArrayList<>();
        assertThatThrownBy(() -> port((u, h, b, t) -> {
            throw new IOException("boom " + KEY);
        }, conn).invoke(request("anthropic"))).isInstanceOf(ExecutionProviderException.class);
        assertThat(conn.get(0).outcome()).isEqualTo("CONNECTION_FAILED");
        assertThat(conn.get(0).toString()).doesNotContain(KEY);

        List<Observation> big = new ArrayList<>();
        assertThatThrownBy(() -> port((u, h, b, t) -> {
            throw new HttpTransport.ResponseTooLargeException();
        }, big).invoke(request("anthropic"))).isInstanceOf(ExecutionProviderException.class);
        assertThat(big.get(0).outcome()).isEqualTo("RESPONSE_TOO_LARGE");

        List<Observation> defect = new ArrayList<>();
        assertThatThrownBy(() -> port((u, h, b, t) -> {
            throw new IllegalStateException(KEY);
        }, defect).invoke(request("anthropic"))).isInstanceOf(ExecutionProviderException.class);
        assertThat(defect.get(0).outcome()).isEqualTo("TRANSPORT_DEFECT");
        assertThat(defect.get(0).toString()).doesNotContain(KEY);

        List<Observation> mismatch = new ArrayList<>();
        assertThatThrownBy(() -> port((u, h, b, t) -> new HttpTransport.Response(200, BODY), mismatch)
            .invoke(request("some-other-provider"))).isInstanceOf(ExecutionProviderException.class);
        assertThat(mismatch.get(0).outcome()).isEqualTo("PROVIDER_ID_MISMATCH");
    }

    @Test
    void anObserverThatThrows_neverChangesTheResultOrTheFailure() {
        AnthropicMessagesExecutionPort throwing = new AnthropicMessagesExecutionPort(CFG,
            (u, h, b, t) -> new HttpTransport.Response(200, BODY, "req_1"), o -> {
                throw new IllegalStateException("observer defect");
            });
        assertThat(throwing.invoke(request("anthropic")).content()).isEqualTo("RESPONSE-CONTENT-MARKER");

        AnthropicMessagesExecutionPort failing = new AnthropicMessagesExecutionPort(CFG,
            (u, h, b, t) -> new HttpTransport.Response(500, "{}"), o -> {
                throw new IllegalStateException("observer defect");
            });
        assertThatThrownBy(() -> failing.invoke(request("anthropic"))).isInstanceOf(ExecutionProviderException.class);
    }

    @Test
    void noObserver_isTheDefault_andBehaviorIsUnchanged() {
        AnthropicMessagesExecutionPort plain = new AnthropicMessagesExecutionPort(CFG,
            (u, h, b, t) -> new HttpTransport.Response(200, BODY));
        assertThat(plain.invoke(request("anthropic")).usage().inputTokens()).isEqualTo(23L);
    }

    @Test
    void theJdkTransport_readsTheRequestIdHeader_caseInsensitively_andTreatsAnAbsentHeaderAsNull() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/with", ex -> reply(ex, 200, "Request-Id", "req_loop_1"));
        server.createContext("/without", ex -> reply(ex, 200, null, null));
        server.start();
        try {
            JdkHttpTransport transport = new JdkHttpTransport(500);
            int port = server.getAddress().getPort();
            HttpTransport.Response with = transport.post(
                URI.create("http://127.0.0.1:" + port + "/with"), Map.of(), "{}", 2000);
            assertThat(with.status()).isEqualTo(200);
            assertThat(with.providerRequestId()).isEqualTo("req_loop_1");
            HttpTransport.Response without = transport.post(
                URI.create("http://127.0.0.1:" + port + "/without"), Map.of(), "{}", 2000);
            assertThat(without.providerRequestId()).isNull();
            assertThat(with.toString()).doesNotContain("RESPONSE-CONTENT-MARKER");
        } finally {
            server.stop(0);
        }
    }

    private static void reply(com.sun.net.httpserver.HttpExchange ex, int status, String header, String value) throws IOException {
        byte[] out = BODY.getBytes(StandardCharsets.UTF_8);
        if (header != null) {
            ex.getResponseHeaders().add(header, value);
        }
        ex.sendResponseHeaders(status, out.length);
        ex.getResponseBody().write(out);
        ex.close();
    }
}
