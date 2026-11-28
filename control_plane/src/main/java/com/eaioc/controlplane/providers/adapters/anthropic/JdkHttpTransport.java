package com.eaioc.controlplane.providers.adapters.anthropic;

import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The JDK {@link HttpClient} transport (no third-party HTTP dependency). Single attempt, no retry, no
 * redirect following (a 3xx is returned as a non-200 status, so the credential header is never re-sent to
 * a redirect target). {@code timeoutMs} bounds the wait for the response; the connect timeout comes
 * from the configuration. The credential is passed only as a request header and is never logged here.
 *
 * <p><b>Resource behavior on timeout (bounded, evidenced, not guaranteed by the JDK).</b> The body is read
 * inside the async chain, on a JDK client executor thread. On timeout this class (a) cancels the
 * in-flight request future and (b) <em>closes the response body stream</em> if one was already handed
 * over, which unblocks a reader stuck in {@code read()} and closes that HTTP/1.1 connection. The JDK does
 * not document that cancelling a dependent future interrupts the reader, so closing the stream is the
 * actual mechanism; the loopback stall test observes the server side seeing the connection drop. The
 * {@link HttpClient} itself is shared for the life of this transport and is not closed per call: its
 * executor threads are daemon threads managed by the JDK and are reused, so a caller timeout is
 * <em>not</em> a proof of immediate thread release in every JDK state (for example while still connecting).
 */
public final class JdkHttpTransport implements HttpTransport {

    /** Upper bound on the response body read into memory (a 200 body larger than this is a failure). */
    static final int MAX_BODY_BYTES = 4 * 1024 * 1024;

    private final HttpClient client;
    private final int maxBodyBytes;

    public JdkHttpTransport(int connectTimeoutMs) {
        this(connectTimeoutMs, MAX_BODY_BYTES);
    }

    /** Package-private so a test can exercise the size cap with a small limit; production uses the default. */
    JdkHttpTransport(int connectTimeoutMs, int maxBodyBytes) {
        if (maxBodyBytes < 1) {
            throw new IllegalArgumentException("maxBodyBytes must be positive");
        }
        this.maxBodyBytes = maxBodyBytes;
        this.client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(connectTimeoutMs))
            .followRedirects(HttpClient.Redirect.NEVER)
            .version(HttpClient.Version.HTTP_1_1)
            .build();
    }

    @Override
    public Response post(URI uri, Map<String, String> headers, String body, int timeoutMs) throws IOException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
            .timeout(Duration.ofMillis(timeoutMs))
            .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));
        headers.forEach(builder::header);
        AtomicReference<InputStream> openBody = new AtomicReference<>();
        // The whole exchange (headers AND body) is bounded by timeoutMs: the body is read inside the async chain,
        // so a stalled or drip-fed body cannot outlive the deadline, and its size is capped.
        CompletableFuture<HttpResponse<InputStream>> send =
            client.sendAsync(builder.build(), HttpResponse.BodyHandlers.ofInputStream());
        CompletableFuture<Response> exchange = send.thenApply(response -> {
            InputStream in = response.body();
            openBody.set(in);
            try (in) {
                byte[] bytes = in.readNBytes(maxBodyBytes + 1);
                if (bytes.length > maxBodyBytes) {
                    throw new CompletionException(new ResponseTooLargeException());
                }
                return new Response(response.statusCode(), new String(bytes, StandardCharsets.UTF_8),
                    response.headers().firstValue("request-id").orElse(null));
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        });
        try {
            return exchange.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            abandon(send, exchange, openBody);
            throw new TransportTimeoutException();
        } catch (InterruptedException e) {
            abandon(send, exchange, openBody);
            Thread.currentThread().interrupt();
            throw new IOException("interrupted");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() instanceof CompletionException ce && ce.getCause() != null ? ce.getCause() : e.getCause();
            // Connection never established => nothing was transmitted. Evidence: the JDK Javadoc defines
            // java.net.ConnectException as an error "while attempting to connect a socket to a remote address and
            // port" and java.net.http.HttpConnectTimeoutException as a connection "not successfully established
            // within a specified time period". Tested on this JDK against a refused port, a connect timeout, and
            // (negatively) a reused keep-alive connection dropped after the request was written, which is NOT
            // reported this way (JdkHttpTransportEvidenceTest). A different JDK could behave differently; that
            // residual is disclosed in RealProviderExecution.md. Checked before the generic timeout branch because
            // HttpConnectTimeoutException is an HttpTimeoutException.
            if (cause instanceof HttpConnectTimeoutException || cause instanceof ConnectException) {
                throw new ConnectionNotEstablishedException();
            }
            if (cause instanceof HttpTimeoutException) {
                throw new TransportTimeoutException();
            }
            if (cause instanceof ResponseTooLargeException tooLarge) {
                throw tooLarge;
            }
            throw new IOException("transport failure");
        }
    }

    /** Cancels the request and closes the body stream so a blocked reader is released and the connection closes. */
    private static void abandon(
            CompletableFuture<?> send, CompletableFuture<?> exchange, AtomicReference<InputStream> openBody) {
        send.cancel(true);
        exchange.cancel(true);
        InputStream in = openBody.get();
        if (in != null) {
            try {
                in.close();
            } catch (IOException ignored) {
                // best effort: the connection is being abandoned anyway
            }
        }
    }
}
