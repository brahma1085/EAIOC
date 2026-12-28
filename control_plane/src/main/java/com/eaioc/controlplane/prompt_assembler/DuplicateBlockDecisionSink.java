package com.eaioc.controlplane.prompt_assembler;

/**
 * Receives every {@link DuplicateBlockDecision}. A dedicated type (not a bare {@code Consumer}) so that an
 * unrelated bean can never become the sink by generic matching. The decision is content-free (no request
 * text); it is scoped by its caller-asserted {@code tenantId}/{@code requestId} labels. It is published before
 * the post-assembly budget gate, so {@code APPLIED} means "applied to the assembled prompt", never admitted,
 * sent or saved: correlate with the {@code ExecutionOutcome} before counting anything.
 */
@FunctionalInterface
public interface DuplicateBlockDecisionSink {

    void accept(DuplicateBlockDecision decision);
}
