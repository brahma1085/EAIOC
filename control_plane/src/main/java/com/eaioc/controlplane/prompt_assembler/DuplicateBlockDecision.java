package com.eaioc.controlplane.prompt_assembler;

import com.eaioc.controlplane.pipeline.t1_context.sanitizer.TokenCounterIdentity;
import java.util.Objects;

/**
 * The inspectable outcome of one duplicate-block elimination attempt (TECH-004, interim in-assembler stage).
 * It records whether the optimization was applied or why it was not. It is <b>content-free</b> (REM-P0.5.B-01,
 * Human Architect ruling S3-A6): it carries no request text, so a sink, a log or a {@code toString} can never
 * leak the user input. The unoptimized input remains recoverable from the {@code SanitizerOutput}.
 *
 * <p><b>Lifecycle (S3-A6; this is a statement, not a code guarantee):</b> {@code APPLIED} means "applied to the
 * assembled prompt" only. It never means admitted, sent, executed or saved: the post-assembly budget gate may
 * still block the request after the record is published. A consumer must correlate {@code (tenantId,
 * requestId)} with the {@code ExecutionOutcome} ({@code status}, {@code providerInvoked()}) before counting
 * anything. {@link #tokensSaved()} is a local candidate difference, not a realized saving.
 *
 * <p>Unit-local: it is <b>not</b> {@code interfaces.md} {@code DeduplicationResult} (INTF-007) or
 * {@code ReversibilityRecord}, whose types (and the {@code ContextItem} they operate on) do not exist in
 * {@code core/} yet. Token counts are local tokenizer counts of the user input (never provider-billed);
 * {@code counter} names that tokenizer. {@code reason} is a fixed code, never request content.
 * {@code tenantId}/{@code requestId} are caller-asserted labels (approved P1 limit): no isolation,
 * authentication or authorization claim. {@code removedBlocks} is 0 unless {@code APPLIED}.
 *
 * @param tokensAfter the local count of the text used downstream (equal to {@code tokensBefore} unless
 *     {@code APPLIED})
 */
public record DuplicateBlockDecision(
        Status status,
        String reason,
        int removedBlocks,
        int tokensBefore,
        int tokensAfter,
        TokenCounterIdentity counter,
        String tenantId,
        String requestId) {

    /** Why the attempt ended as it did. Only {@code APPLIED} changes the text. */
    public enum Status {
        APPLIED,
        NO_DUPLICATES,
        REJECTED_COUNTER_MISMATCH,
        REJECTED_STRUCTURE,
        REJECTED_NO_SAVING,
        FAILED_OPEN
    }

    public DuplicateBlockDecision {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(counter, "counter");
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(requestId, "requestId");
    }

    public boolean applied() {
        return status == Status.APPLIED;
    }

    /** Tokens saved on the user input; non-zero only when applied. */
    public int tokensSaved() {
        return tokensBefore - tokensAfter;
    }

    @Override
    public String toString() { // never print request content
        return "DuplicateBlockDecision[status=" + status + ", reason=" + reason + ", removedBlocks=" + removedBlocks
            + ", tokensBefore=" + tokensBefore + ", tokensAfter=" + tokensAfter + ", counter=" + counter + "]";
    }
}
