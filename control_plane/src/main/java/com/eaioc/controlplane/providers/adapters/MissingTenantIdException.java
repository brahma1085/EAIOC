package com.eaioc.controlplane.providers.adapters;

/**
 * Thrown when an {@link ExecutionRequest} would be constructed without a non-blank {@code tenantId}
 * (root {@code CLAUDE.md} rule 4: tenant isolation is absolute; {@code tenant_id} is carried on every
 * request).
 *
 * <p>Package-local on purpose: this repository's established pattern is one small exception per package
 * that constructs a tenant-scoped value (see the same-named types in {@code core.schemas},
 * {@code accounting.ledger} and {@code evaluation}), so the provider boundary does not couple itself to
 * the ledger or to the evaluation package ({@code conventions.md} §2.2 dependency discipline; Architect
 * pre-flight of {@code REM-P0.5.C-01}, condition 3). No {@code core/} type is created or imported.
 */
public class MissingTenantIdException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public MissingTenantIdException(String message) {
        super(message);
    }
}
