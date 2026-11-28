package com.eaioc.controlplane.providers.adapters.anthropic;

import java.io.IOException;
import java.net.URI;
import java.util.Map;

/**
 * One HTTP POST, abstracted so adapter tests need no network. A transport performs <b>no retry</b>.
 * It throws {@link TransportTimeoutException} when {@code timeoutMs} elapses and any other
 * {@link IOException} for a connection failure.
 */
public interface HttpTransport {

    Response post(URI uri, Map<String, String> headers, String body, int timeoutMs) throws IOException;

    /**
     * Status, raw body and the provider's own request identifier (the {@code request-id} response header),
     * or {@code null} when the header was absent. The body may contain provider content and is never logged;
     * the identifier is an opaque diagnostic id, not content or a credential, but it is still treated as
     * untrusted text by the adapter before it is surfaced.
     */
    record Response(int status, String body, String providerRequestId) {
        /** A response without a captured provider request id (the id is {@code null}, never invented). */
        public Response(int status, String body) {
            this(status, body, null);
        }

        @Override
        public String toString() {
            return "Response[status=" + status + ", body=<redacted>]";
        }
    }

    /** A response body exceeded the transport's size cap. Content-free by construction. */
    final class ResponseTooLargeException extends IOException {
        private static final long serialVersionUID = 1L;

        public ResponseTooLargeException() {
            super("response too large");
        }
    }

    /**
     * The connection to the server was never established (a refused or unreachable connection, or a
     * connect timeout), so no request was transmitted. Thrown only on documented JDK evidence of that
     * ({@link java.net.ConnectException}, {@link java.net.http.HttpConnectTimeoutException}); every other
     * failure stays a plain {@link IOException} (or {@link TransportTimeoutException}) and is treated as
     * outcome-uncertain by the adapter. Content-free by construction.
     */
    final class ConnectionNotEstablishedException extends IOException {
        private static final long serialVersionUID = 1L;

        public ConnectionNotEstablishedException() {
            super("connection not established");
        }
    }

    /** The request timeout elapsed. */
    final class TransportTimeoutException extends IOException {
        private static final long serialVersionUID = 1L;

        public TransportTimeoutException() {
            super("request timed out");
        }
    }
}
