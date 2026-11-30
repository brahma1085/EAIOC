package com.eaioc.controlplane.prompt_assembler;

import com.eaioc.controlplane.pipeline.t1_context.sanitizer.TokenCounterIdentity;
import java.util.Objects;

/**
 * The inspectable outcome of one duplicate-block elimination attempt (TECH-004, interim in-assembler stage).
 * It records whether the optimization was applied or why it was not, and keeps the original text so the
 * unoptimized input is always recoverable.
 *
 * <p>Unit-local: it is <b>not</b> {@code interfaces.md} {@code DeduplicationResult} (INTF-007) or
 * {@code ReversibilityRecord}, whose types (and the {@code ContextItem} they operate on) do not exist in
 * {@code core/} yet. Token counts are local tokenizer counts of the user input (never provider-billed);
 * {@code counter} names that tokenizer. {@code reason} is a fixed code, never request content.
 *
 * <p>{@code originalText}/{@code appliedText} are request content: a consumer must keep them scoped to
 * {@code tenantId}/{@code requestId}. {@code removedBlocks} counts blocks removed from {@code appliedText},
 * so it is 0 unless {@code APPLIED}.
 *
 * @param appliedText the user text actually used downstream: the optimized text when {@code APPLIED},
 *     otherwise exactly {@code originalText}
 * @param tokensAfter the count of {@code appliedText} (equal to {@code tokensBefore} unless {@code APPLIED})
 */
public record DuplicateBlockDecision(
        Status status,
        String reason,
        String originalText,
        String appliedText,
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
        Objects.requireNonNull(originalText, "originalText");
        Objects.requireNonNull(appliedText, "appliedText");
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
