package com.eaioc.controlplane.providers.adapters;

/**
 * The provider failed and <em>no result was obtained</em> ({@code REM-P0.5.C-01} Deliverable (2)).
 *
 * <p>Distinct from a returned {@link ExecutionResult} whose finish reason is {@code ERROR} (billable
 * usage was reported) and from {@link ExecutionTimeoutException}. The message is fixed and content-free;
 * there is no cause path (see {@link ExecutionFailureException}). It carries no usage: usage that was
 * not reported is never invented, so an adapter that cannot report input or output tokens throws this
 * rather than returning a result with zeros.
 */
public final class ExecutionProviderException extends ExecutionFailureException {

    private static final long serialVersionUID = 1L;

    /** An unclassified provider failure: {@link Classification#OUTCOME_UNCERTAIN} (the conservative default). */
    public ExecutionProviderException(String requestId, String tenantId) {
        this(requestId, tenantId, Classification.OUTCOME_UNCERTAIN);
    }

    /** A provider failure whose execution status the adapter can establish as {@code classification}. */
    public ExecutionProviderException(String requestId, String tenantId, Classification classification) {
        super(requestId, tenantId,
            "provider execution failed; no result obtained (request_id=" + requestId + ", tenant_id=" + tenantId + ")",
            classification);
    }
}
