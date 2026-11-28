package com.eaioc.controlplane.providers.adapters.anthropic;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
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

/**
 * The JDK {@link HttpClient} transport (no third-party HTTP dependency). Single attempt, no retry, no
 * redirect following. {@code timeoutMs} bounds the wait for the response; the connect timeout comes
 * from the configuration. The credential is passed only as a request header and is never logged here.
 */
public final class JdkHttpTransport implements HttpTransport {

    private final HttpClient client;

    public JdkHttpTransport(int connectTimeoutMs) {
        this.client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(connectTimeoutMs))
            .followRedirects(HttpClient.Redirect.NEVER)
            .version(HttpClient.Version.HTTP_1_1)
            .build();
    }

    /** Upper bound on the response body read into memory (a 200 body larger than this is a failure). */
    static final int MAX_BODY_BYTES = 4 * 1024 * 1024;

    @Override
    public Response post(URI uri, Map<String, String> headers, String body, int timeoutMs) throws IOException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
            .timeout(Duration.ofMillis(timeoutMs))
            .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));
        headers.forEach(builder::header);
        // The whole exchange (headers AND body) is bounded by timeoutMs: the body is read inside the async chain,
        // so a stalled or drip-fed body cannot outlive the deadline, and its size is capped.
        CompletableFuture<Response> exchange = client
            .sendAsync(builder.build(), HttpResponse.BodyHandlers.ofInputStream())
            .thenApply(response -> {
                try (InputStream in = response.body()) {
                    byte[] bytes = in.readNBytes(MAX_BODY_BYTES + 1);
                    if (bytes.length > MAX_BODY_BYTES) {
                        throw new CompletionException(new IOException("response too large"));
                    }
                    return new Response(response.statusCode(), new String(bytes, StandardCharsets.UTF_8));
                } catch (IOException e) {
                    throw new CompletionException(e);
                }
            });
        try {
            return exchange.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            exchange.cancel(true);
            throw new TransportTimeoutException();
        } catch (InterruptedException e) {
            exchange.cancel(true);
            Thread.currentThread().interrupt();
            throw new IOException("interrupted");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() instanceof CompletionException ce && ce.getCause() != null ? ce.getCause() : e.getCause();
            if (cause instanceof HttpTimeoutException) {
                throw new TransportTimeoutException();
            }
            throw new IOException("transport failure");
        }
    }
}