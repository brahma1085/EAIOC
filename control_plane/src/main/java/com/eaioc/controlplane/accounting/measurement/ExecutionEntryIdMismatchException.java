package com.eaioc.controlplane.accounting.measurement;

/**
 * Thrown by {@link ExecutionLedgerWriter#write} when a {@code CostLedgerEntry}'s {@code entry_id} is
 * not the deterministic execution identity of its own {@code (tenant_id, request_id)} (see
 * {@link ExecutionEntryIdentity}).
 *
 * <p>A unit-local unchecked exception: {@code interfaces.md} §25's {@code ControlPlaneError}
 * taxonomy is a broader contract this unit does not extend, and no new error code is created
 * ({@code docs/execution-plan.md} §18.14.9, common constraint 4).
 */
public final class ExecutionEntryIdMismatchException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public ExecutionEntryIdMismatchException(String message) {
        super(message);
    }
}
