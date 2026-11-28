package com.eaioc.controlplane.providers.adapters;

import java.util.Objects;

/**
 * Base of the unit-local typed failures of {@link ExecutionPort#invoke} ({@code REM-P0.5.C-01}
 * Deliverable (2)): a provider attempt that obtained <em>no result</em>.
 *
 * <p><b>Unit-local, no new {@code ControlPlaneError} code</b> ({@code HD-CG-P0.6-04} precedent,
 * {@code output_controls.MalformedOutputException}). {@code interfaces.md} §25.2 maps provider failures
 * ({@code OPT-4xxx}) and timeouts ({@code OPT-5xxx}) onto {@code ControlPlaneError}; that mapping is
 * deferred to the composing layer ({@code REM-P0.6.C-01}) and is not done here.
 *
 * <p><b>No free-text or cause path is offered.</b> The constructors accept identifiers and numbers only
 * and compose a fixed message themselves, so no message or cause parameter exists through which prompt
 * or response content could be passed. This is a structural limit on the API, not a proof about the
 * identifier strings a caller supplies: {@code requestId} and {@code tenantId} are caller-supplied
 * strings, expected to be identifiers. There is deliberately <b>no cause parameter</b>: a vendor
 * exception, its type or its message must not cross the provider-neutral boundary into core. A real
 * adapter keeps its own diagnostics on its side of the boundary.
 *
 * <p><b>Classification (operator-authorized U1).</b> Each failure carries a {@link Classification}
 * describing what the adapter can <em>establish</em> about whether the provider executed. It is
 * evidence for the composing layer, not a retry policy: no retry is performed or implied anywhere, and
 * no retry policy exists at this stage. The default is {@link Classification#OUTCOME_UNCERTAIN}: an
 * adapter that does not classify a failure, and every failure whose cause it cannot prove, is uncertain.
 */
public abstract sealed class ExecutionFailureException extends RuntimeException
        permits ExecutionProviderException, ExecutionTimeoutException {

    private static final long serialVersionUID = 1L;

    /**
     * What the adapter can establish about whether the provider executed the request. These are three
     * distinct claims, deliberately not interchangeable: {@code NON_RETRYABLE} says nothing about whether
     * execution (and cost) occurred.
     */
    public enum Classification {
        /**
         * Evidence establishes the request was never accepted by the provider (for example a connection
         * that was never established, or a request refused locally before transmission). No provider
         * execution and no provider cost can have occurred. Never inferred from convenience.
         */
        DEFINITELY_NOT_EXECUTED,
        /**
         * The provider may have executed the request but the final outcome cannot be established
         * (timeout, lost or invalid response, ambiguous provider error, any unproven cause). Usage and
         * cost are unknown, never zero. This is the conservative default.
         */
        OUTCOME_UNCERTAIN,
        /**
         * The provider answered with a definitive rejection that resubmitting the identical request is
         * not expected to change. Says nothing about whether execution or cost occurred.
         */
        NON_RETRYABLE
    }

    private final String requestId;
    private final String tenantId;
    private final Classification classification;

    // Package-private and the class is sealed: only the two permitted failures can exist, and only they
    // compose a message, so no free-text (content) path is open to any other code.
    ExecutionFailureException(String requestId, String tenantId, String message) {
        this(requestId, tenantId, message, Classification.OUTCOME_UNCERTAIN);
    }

    ExecutionFailureException(String requestId, String tenantId, String message, Classification classification) {
        super(message);
        this.requestId = Objects.requireNonNull(requestId, "requestId");
        this.tenantId = Objects.requireNonNull(tenantId, "tenantId");
        this.classification = Objects.requireNonNull(classification, "classification");
    }

    /** What the adapter could establish about execution; {@code OUTCOME_UNCERTAIN} unless proven otherwise. */
    public Classification classification() {
        return classification;
    }

    /** The logical request id of the failed attempt (an identifier, never content). */
    public String requestId() {
        return requestId;
    }

    /** The tenant of the failed attempt (an identifier, never content). */
    public String tenantId() {
        return tenantId;
    }
}
