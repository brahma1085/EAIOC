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

    /** Status and raw body. The body may contain provider content and is never logged. */
    record Response(int status, String body) {
        @Override
        public String toString() {
            return "Response[status=" + status + ", body=<redacted>]";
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
