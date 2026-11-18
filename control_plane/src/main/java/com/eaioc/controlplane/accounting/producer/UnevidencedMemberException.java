package com.eaioc.controlplane.accounting.producer;

import java.util.List;

/**
 * Thrown when a {@code verified = true} entry was demanded ({@link ExecutionEvidence#requiringVerified})
 * but at least one non-nullable member is not evidenced ({@code REM-P0.1.B-04} Failure-Path: "attempt to
 * build {@code verified = true} with any unevidenced field (rejected)"). Nothing is written to the ledger;
 * the provider attempt itself is still recorded in the measurement record, because the call happened.
 *
 * <p>Unit-local, no new {@code ControlPlaneError} code. The message and the member list carry ledger
 * member paths only — never request or response content.
 */
public final class UnevidencedMemberException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final List<String> members;

    UnevidencedMemberException(List<String> members) {
        super("a verified entry was demanded but " + members.size() + " non-nullable member(s) are not evidenced");
        this.members = List.copyOf(members);
    }

    /** The ledger member paths that are not evidenced. */
    public List<String> members() {
        return members;
    }
}
