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
 * <p>No retry hint is carried: no retry policy exists at this stage, and none is invented.
 */
public abstract sealed class ExecutionFailureException extends RuntimeException
        permits ExecutionProviderException, ExecutionTimeoutException {

    private static final long serialVersionUID = 1L;

    private final String requestId;
    private final String tenantId;

    // Package-private and the class is sealed: only the two permitted failures can exist, and only they
    // compose a message, so no free-text (content) path is open to any other code.
    ExecutionFailureException(String requestId, String tenantId, String message) {
        super(message);
        this.requestId = Objects.requireNonNull(requestId, "requestId");
        this.tenantId = Objects.requireNonNull(tenantId, "tenantId");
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
