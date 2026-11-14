package com.eaioc.controlplane.accounting.measurement;

import com.eaioc.controlplane.accounting.ledger.MissingTenantIdException;

/**
 * The deterministic {@code entry_id} convention for the <em>actual execution</em> ledger entry of the
 * P0 unoptimized path ({@code REM-P0.1.B-03}, {@code docs/execution-plan.md} §18.14.9, decision Q9).
 *
 * <p>{@code interfaces.md} §28.1 declares {@code entry_id} a free-form {@code string}; this class
 * fixes one convention inside that freedom so that the same {@code (tenant_id, request_id)} always
 * yields the same identity and a resubmission therefore collides with the first write through the
 * existing {@code CostLedgerStore} duplicate rejection, without any change to the store.
 *
 * <p><b>Format.</b> {@code exec-v1:<len(tenantId)>:<tenantId>:<requestId>}. The tenant is the first
 * namespace component (root {@code CLAUDE.md} rule 4), and its length prefix makes the mapping
 * <em>injective</em>: two different {@code (tenant_id, request_id)} pairs can never produce the same
 * identity, even when the identifiers themselves contain {@code ':'} (for example {@code ("a:b","c")}
 * versus {@code ("a","b:c")}). Different tenants therefore never collide, even for an identical
 * {@code request_id}. The prefix carries a version so a future convention cannot be mistaken for this
 * one.
 *
 * <p><b>Not execution truth, not the Execution State Manager.</b> This package is the P0 accounting
 * substrate for one logical execution; it is unrelated to the top-level {@code execution/} package
 * (ESM and related components, {@code conventions.md} §2.1) and owns no execution truth
 * ({@code docs/execution-plan.md} §18.14.9, common constraint 4).
 */
public final class ExecutionEntryIdentity {

    private static final String PREFIX = "exec-v1:";

    private ExecutionEntryIdentity() {
    }

    /**
     * Returns the deterministic ledger {@code entry_id} for {@code (tenantId, requestId)}.
     *
     * @throws MissingTenantIdException if {@code tenantId} is null or blank (never defaulted)
     * @throws IllegalArgumentException if {@code requestId} is null or blank (never defaulted)
     */
    public static String entryIdFor(String tenantId, String requestId) {
        requireIdentityPair(tenantId, requestId);
        return PREFIX + tenantId.length() + ":" + tenantId + ":" + requestId;
    }

    /** Validates the identity pair exactly as {@link #entryIdFor} does, without building the id. */
    static void requireIdentityPair(String tenantId, String requestId) {
        if (tenantId == null || tenantId.isBlank()) {
            throw new MissingTenantIdException(
                "A non-blank tenantId is required for an execution ledger identity (tenant isolation is absolute)");
        }
        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException("A non-blank requestId is required for an execution ledger identity");
        }
    }
}
