package com.eaioc.controlplane.providers.adapters.anthropic;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Evidence boundary for {@code DEFINITELY_NOT_EXECUTED} at the real JDK transport (loopback only, no provider).
 * Closes the Reviewer's follow-up: the claim "nothing was transmitted" must hold only for a connection that was
 * never established, never for a request that was written to a reused (keep-alive) connection and then lost.
 */
class JdkHttpTransportEvidenceTest {

    private static final String PATH = "/v1/messages";

    /** Reads one HTTP/1.1 request (headers plus Content-Length body) from the socket; false at end of stream. */
    private static boolean readRequest(InputStream in) throws IOException {
        ByteArrayOutputStream head = new ByteArrayOutputStream();
        int matched = 0;
        int b;
        while (matched < 4 && (b = in.read()) != -1) {
            head.write(b);
            matched = (b == '\r' && (matched == 0 || matched == 2)) || (b == '\n' && (matched == 1 || matched == 3))
                ? matched + 1 : (b == '\r' ? 1 : 0);
        }
        if (matched < 4) {
            return false;
        }
        String headers = head.toString(StandardCharsets.ISO_8859_1).toLowerCase();
        int i = headers.indexOf("content-length:");
        int length = i < 0 ? 0 : Integer.parseInt(headers.substring(i + 15, headers.indexOf("\r\n", i)).trim());
        in.readNBytes(length);
        return true;
    }

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void aReusedKeepAliveConnectionDroppedAfterTheRequestWasWritten_isNeverClassifiedNotEstablished() throws Exception {
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread acceptor = new Thread(() -> {
                try (Socket s = server.accept()) {
                    s.setSoTimeout(15_000);
                    InputStream in = s.getInputStream();
                    OutputStream out = s.getOutputStream();
                    if (readRequest(in)) {   // first request: a normal keep-alive answer
                        out.write(("HTTP/1.1 200 OK\r\nContent-Length: 2\r\n\r\n{}").getBytes(StandardCharsets.ISO_8859_1));
                        out.flush();
                    }
                    readRequest(in);          // second request: fully read (it WAS transmitted) ...
                } catch (IOException ignored) {
                    // ... then the socket closes without any reply
                }
            });
            acceptor.setDaemon(true);
            acceptor.start();
            JdkHttpTransport transport = new JdkHttpTransport(1000);
            URI uri = URI.create("http://127.0.0.1:" + server.getLocalPort() + PATH);

            HttpTransport.Response first = transport.post(uri, Map.of("content-type", "application/json"), "{}", 5000);
            assertThat(first.status()).isEqualTo(200);

            Throwable second = org.assertj.core.api.Assertions.catchThrowable(
                () -> transport.post(uri, Map.of("content-type", "application/json"), "{}", 5000));

            assertThat(second).as("the second request reached the server and got no reply").isNotNull();
            assertThat(second).isNotInstanceOf(HttpTransport.ConnectionNotEstablishedException.class);
        }
    }

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void aFreshConnectionWhoseRequestWasFullyReadThenClosedWithoutReply_isNeverClassifiedNotEstablished() throws Exception {
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread acceptor = new Thread(() -> {
                try (Socket s = server.accept()) {
                    s.setSoTimeout(15_000);
                    readRequest(s.getInputStream());   // the request WAS transmitted and read in full ...
                } catch (IOException ignored) {
                    // ... then the socket closes with no reply
                }
            });
            acceptor.setDaemon(true);
            acceptor.start();
            JdkHttpTransport transport = new JdkHttpTransport(1000);

            Throwable t = org.assertj.core.api.Assertions.catchThrowable(() -> transport.post(
                URI.create("http://127.0.0.1:" + server.getLocalPort() + PATH), Map.of(), "{}", 5000));

            assertThat(t).isNotNull().isNotInstanceOf(HttpTransport.ConnectionNotEstablishedException.class);
        }
    }

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void aResponsePhaseTimeout_staysTheUncertainTransportTimeout() throws Exception {
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread acceptor = new Thread(() -> {
                try (Socket s = server.accept()) {
                    s.setSoTimeout(15_000);
                    readRequest(s.getInputStream());   // request fully received, never answered
                    Thread.sleep(10_000);
                } catch (IOException | InterruptedException ignored) {
                    // teardown
                }
            });
            acceptor.setDaemon(true);
            acceptor.start();
            JdkHttpTransport transport = new JdkHttpTransport(1000);

            Throwable t = org.assertj.core.api.Assertions.catchThrowable(() -> transport.post(
                URI.create("http://127.0.0.1:" + server.getLocalPort() + PATH), Map.of(), "{}", 600));

            assertThat(t).isInstanceOf(HttpTransport.TransportTimeoutException.class);
        }
    }

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void aConnectTimeoutToAnUnroutableAddress_isNotEstablished_whenTheEnvironmentProducesOne() {
        JdkHttpTransport transport = new JdkHttpTransport(300);

        Throwable t = org.assertj.core.api.Assertions.catchThrowable(() -> transport.post(
            URI.create("http://10.255.255.1:81" + PATH), Map.of(), "{}", 5000));

        // The outcome depends on the network (a timeout, or an immediate "unreachable" that the JDK may report
        // as a different exception). Only a connect-phase timeout/refusal proves non-transmission, so anything
        // else is not asserted; what must never happen is a connect failure reported as the uncertain timeout.
        Assumptions.assumeTrue(t instanceof HttpTransport.ConnectionNotEstablishedException
                || t instanceof HttpTransport.TransportTimeoutException,
            "environment produced neither a connect timeout nor a timeout: " + t);
        assertThat(t).isInstanceOf(HttpTransport.ConnectionNotEstablishedException.class);
    }
}
