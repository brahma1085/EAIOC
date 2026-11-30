package com.eaioc.controlplane.prompt_assembler;

/**
 * Receives every {@link DuplicateBlockDecision}. A dedicated type (not a bare {@code Consumer}) so that an
 * unrelated bean can never become the sink by generic matching. <b>The decision carries the request's
 * original and applied user text:</b> an implementation must treat it as request content, scoped by the
 * decision's {@code tenantId}/{@code requestId}, and must not log or persist it unscoped.
 */
@FunctionalInterface
public interface DuplicateBlockDecisionSink {

    void accept(DuplicateBlockDecision decision);
}
