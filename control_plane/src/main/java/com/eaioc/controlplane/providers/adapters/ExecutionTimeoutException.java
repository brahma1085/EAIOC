package com.eaioc.controlplane.providers.adapters;

/**
 * The request's {@code timeoutMs} elapsed before a result was obtained ({@code REM-P0.5.C-01}
 * Deliverable (2)). No result exists and none is fabricated. The message is fixed and content-free; there
 * is no cause path (see {@link ExecutionFailureException}). No retry is implied or performed.
 */
public final class ExecutionTimeoutException extends ExecutionFailureException {

    private static final long serialVersionUID = 1L;

    private final int timeoutMs;

    public ExecutionTimeoutException(String requestId, String tenantId, int timeoutMs) {
        super(requestId, tenantId,
            "provider execution timed out after " + timeoutMs + " ms; no result obtained (request_id="
                + requestId + ", tenant_id=" + tenantId + ")");
        this.timeoutMs = timeoutMs;
    }

    /** The configured timeout of the request that elapsed, in milliseconds. */
    public int timeoutMs() {
        return timeoutMs;
    }
}
