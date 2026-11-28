package com.eaioc.controlplane.providers.adapters.anthropic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eaioc.controlplane.providers.adapters.ExecutionFailureException;
import com.eaioc.controlplane.providers.adapters.ExecutionFailureException.Classification;
import com.eaioc.controlplane.providers.adapters.ExecutionProviderException;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionTimeoutException;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicMessagesExecutionPort.Observation;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Operator-authorized U1: what the Anthropic adapter can <em>establish</em> about whether the provider executed.
 * Only two things are proven not-executed (a locally refused mis-routed request and a connection that was never
 * established); a narrow set of HTTP client-error statuses is non-retryable; everything else is uncertain.
 * Offline only (scripted transports and a loopback socket); no provider is contacted.
 */
class AnthropicFailureClassificationTest {

    private static final String KEY = "sk-test-FAKE-KEY-0123456789";
    private static final String PROMPT = "super secret prompt text 98765";
    private static final String OK_BODY = "{\"content\":[{\"type\":\"text\",\"text\":\"hi\"}],\"stop_reason\":\"end_turn\","
        + "\"usage\":{\"input_tokens\":3,\"output_tokens\":2}}";
    private static final AnthropicConfig CFG =
        new AnthropicConfig(URI.create("https://api.example.test"), KEY, "2023-06-01", 256, 1000);

    private static ExecutionRequest request(String provider) {
        return new ExecutionRequest("req-1", "tenant-a", "model-x", provider, PROMPT, 100, 2000, "req-1", Map.of());
    }

    private static ExecutionFailureException fail(HttpTransport transport, String provider, List<Observation> seen) {
        AnthropicMessagesExecutionPort port = new AnthropicMessagesExecutionPort(CFG, transport, seen::add);
        Throwable t = org.assertj.core.api.Assertions.catchThrowable(() -> port.invoke(request(provider)));
        assertThat(t).isInstanceOf(ExecutionFailureException.class);
        return (ExecutionFailureException) t;
    }

    private static Classification classOf(HttpTransport transport) {
        return fail(transport, "anthropic", new ArrayList<>()).classification();
    }

    // ------------------------------------------------------------------ the two proven not-executed cases

    @Test
    void aMisRoutedProviderId_isRefusedLocally_andIsDefinitelyNotExecuted() {
        boolean[] transportTouched = {false};
        ExecutionFailureException e = fail((u, h, b, t) -> {
            transportTouched[0] = true;
            return new HttpTransport.Response(200, OK_BODY);
        }, "some-other-provider", new ArrayList<>());

        assertThat(e.classification()).isEqualTo(Classification.DEFINITELY_NOT_EXECUTED);
        assertThat(transportTouched[0]).as("nothing was transmitted").isFalse();
    }

    @Test
    void aConnectionThatWasNeverEstablished_isDefinitelyNotExecuted_andObservedAsSuch() {
        List<Observation> seen = new ArrayList<>();
        ExecutionFailureException e = fail((u, h, b, t) -> {
            throw new HttpTransport.ConnectionNotEstablishedException();
        }, "anthropic", seen);

        assertThat(e).isInstanceOf(ExecutionProviderException.class);
        assertThat(e.classification()).isEqualTo(Classification.DEFINITELY_NOT_EXECUTED);
        assertThat(seen).hasSize(1);
        assertThat(seen.get(0).outcome()).isEqualTo("CONNECTION_NOT_ESTABLISHED");
        assertThat(seen.get(0).httpStatus()).isNull();
    }

    // ------------------------------------------------------------------ everything else the adapter cannot prove

    @Test
    void aTimeout_aGenericIoFailure_anOversizeResponse_andAnUncheckedDefect_areAllOutcomeUncertain() {
        ExecutionFailureException timeout = fail((u, h, b, t) -> {
            throw new HttpTransport.TransportTimeoutException();
        }, "anthropic", new ArrayList<>());
        assertThat(timeout).isInstanceOf(ExecutionTimeoutException.class);
        assertThat(timeout.classification()).isEqualTo(Classification.OUTCOME_UNCERTAIN);

        assertThat(classOf((u, h, b, t) -> {
            throw new IOException("connection reset");
        })).isEqualTo(Classification.OUTCOME_UNCERTAIN);
        assertThat(classOf((u, h, b, t) -> {
            throw new HttpTransport.ResponseTooLargeException();
        })).isEqualTo(Classification.OUTCOME_UNCERTAIN);
        assertThat(classOf((u, h, b, t) -> {
            throw new IllegalStateException("transport defect");
        })).isEqualTo(Classification.OUTCOME_UNCERTAIN);
    }

    @Test
    void aSuccessStatusWithAnUnusableBody_isOutcomeUncertain_theProviderMayHaveExecuted() {
        assertThat(classOf((u, h, b, t) -> new HttpTransport.Response(200, "not json")))
            .isEqualTo(Classification.OUTCOME_UNCERTAIN);
        assertThat(classOf((u, h, b, t) -> new HttpTransport.Response(200, "{\"content\":[],\"usage\":{}}")))
            .isEqualTo(Classification.OUTCOME_UNCERTAIN);
    }

    // ------------------------------------------------------------------ HTTP statuses

    @Test
    void onlyTheNarrowClientErrorSet_isNonRetryable() {
        for (int status : new int[] {400, 401, 403, 404, 413}) {
            assertThat(classOf((u, h, b, t) -> new HttpTransport.Response(status, "{}")))
                .as("status %d", status).isEqualTo(Classification.NON_RETRYABLE);
        }
    }

    @Test
    void transientAmbiguousAndUnlistedStatuses_stayOutcomeUncertain() {
        for (int status : new int[] {204, 301, 408, 409, 422, 429, 500, 502, 503, 504, 529, 599}) {
            assertThat(classOf((u, h, b, t) -> new HttpTransport.Response(status, "{}")))
                .as("status %d", status).isEqualTo(Classification.OUTCOME_UNCERTAIN);
        }
        assertThat(classOf((u, h, b, t) -> null)).as("no response at all").isEqualTo(Classification.OUTCOME_UNCERTAIN);
        assertThat(classOf((u, h, b, t) -> new HttpTransport.Response(200, null)))
            .as("a 200 with no body").isEqualTo(Classification.OUTCOME_UNCERTAIN);
    }

    // ------------------------------------------------------------------ hygiene and compatibility

    @Test
    void classifiedFailures_leakNeitherThePromptNorTheKeyNorAnyCause() {
        for (HttpTransport t : List.<HttpTransport>of(
                (u, h, b, x) -> {
                    throw new HttpTransport.ConnectionNotEstablishedException();
                },
                (u, h, b, x) -> new HttpTransport.Response(401, "{\"error\":\"" + KEY + " " + PROMPT + "\"}"))) {
            ExecutionFailureException e = fail(t, "anthropic", new ArrayList<>());
            assertThat(e.getCause()).isNull();
            assertThat(e.getMessage()).doesNotContain(KEY).doesNotContain(PROMPT);
            assertThat(e.toString()).doesNotContain(KEY).doesNotContain(PROMPT);
        }
    }

    @Test
    void anObserverThatThrows_neverChangesTheClassification() {
        AnthropicMessagesExecutionPort port = new AnthropicMessagesExecutionPort(CFG, (u, h, b, t) -> {
            throw new HttpTransport.ConnectionNotEstablishedException();
        }, o -> {
            throw new IllegalStateException("observer defect");
        });
        assertThatThrownBy(() -> port.invoke(request("anthropic")))
            .isInstanceOfSatisfying(ExecutionFailureException.class,
                e -> assertThat(e.classification()).isEqualTo(Classification.DEFINITELY_NOT_EXECUTED));
    }

    @Test
    void theOriginalTwoArgConstructor_staysOutcomeUncertain_theConservativeDefault() {
        assertThat(new ExecutionProviderException("r", "t").classification()).isEqualTo(Classification.OUTCOME_UNCERTAIN);
        assertThat(new ExecutionTimeoutException("r", "t", 5).classification()).isEqualTo(Classification.OUTCOME_UNCERTAIN);
        assertThatThrownBy(() -> new ExecutionProviderException("r", "t", null)).isInstanceOf(NullPointerException.class);
    }

    // ------------------------------------------------------------------ the real JDK transport (loopback only)

    @Test
    void theJdkTransport_mapsARefusedConnectionToConnectionNotEstablished() throws Exception {
        int closedPort;
        try (ServerSocket s = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            closedPort = s.getLocalPort();
        } // closed again: nothing listens there now
        JdkHttpTransport transport = new JdkHttpTransport(1000);

        assertThatThrownBy(() -> transport.post(
            URI.create("http://127.0.0.1:" + closedPort + "/v1/messages"), Map.of(), "{}", 2000))
            .isInstanceOf(HttpTransport.ConnectionNotEstablishedException.class);
    }

    @Test
    void theJdkTransport_doesNotClaimNotExecuted_whenTheConnectionWasAcceptedThenDropped() throws Exception {
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread acceptor = new Thread(() -> {
                try {
                    server.accept().close();   // the connection WAS established, then dropped before any reply
                } catch (IOException ignored) {
                    // test teardown
                }
            });
            acceptor.setDaemon(true);
            acceptor.start();
            JdkHttpTransport transport = new JdkHttpTransport(1000);

            Throwable t = org.assertj.core.api.Assertions.catchThrowable(() -> transport.post(
                URI.create("http://127.0.0.1:" + server.getLocalPort() + "/v1/messages"), Map.of(), "{}", 2000));

            assertThat(t).isInstanceOf(IOException.class)
                .isNotInstanceOf(HttpTransport.ConnectionNotEstablishedException.class);
        }
    }
}
