package com.eaioc.controlplane.providers.adapters;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * <b>TEST DOUBLE — not a provider, not production code, calls nothing.</b> A deterministic, scriptable
 * {@link ExecutionPort} for {@code REM-P0.5.C-01} (Deliverable (3), decision Q12). It lives in
 * {@code src/test} so it can never be mistaken for, or shipped as, a production adapter; it is
 * {@code public} so the later units that need a provider stand-in ({@code REM-P0.1.B-04},
 * {@code REM-P0.6.C-01}) can reuse it instead of inventing another.
 *
 * <p>Behavior is exactly the script, in FIFO order: each {@link #invoke} consumes the next
 * {@link Step}. There is no clock, no randomness, no network, no background threads and no I/O (the
 * methods are {@code synchronized} so a concurrent caller sees a consistent script). A malformed
 * {@link Respond} (for example a null usage) is rejected only when its step is invoked, after the call
 * has been counted. Scripted usage,
 * latency and the nullable members are returned <em>exactly as scripted</em> — a {@code null} stays
 * {@code null}, never defaulted. The result echoes the request's {@code requestId}, {@code providerId}
 * and {@code modelId}, as the port contract requires. Every call is counted and its request captured, so
 * a test can assert tenant and request carriage. A call beyond the script fails loudly with an
 * {@link IllegalStateException} that names only the call number, never request content.
 */
public final class ScriptedExecutionPort implements ExecutionPort {

    /** One scripted behavior of one call. */
    public sealed interface Step permits Respond, FailProvider, FailTimeout, FailClassified {
    }

    /** Throw {@link ExecutionProviderException} carrying exactly this classification. */
    public record FailClassified(ExecutionFailureException.Classification classification) implements Step {
    }

    /** Return a result built from exactly these scripted values. */
    public record Respond(
        String content,
        ExecutionResult.FinishReason finishReason,
        ExecutionUsage usage,
        long latencyMs,
        Long timeToFirstTokenMs,
        Long cacheReadTokens,
        Long cacheWriteTokens) implements Step {
    }

    /** Throw {@link ExecutionProviderException}. */
    public record FailProvider() implements Step {
    }

    /** Throw {@link ExecutionTimeoutException} carrying the request's own {@code timeoutMs}. */
    public record FailTimeout() implements Step {
    }

    private final Deque<Step> script;
    private final List<ExecutionRequest> received = new ArrayList<>();
    private int calls;

    private ScriptedExecutionPort(List<Step> steps) {
        this.script = new ArrayDeque<>(steps);
    }

    /** A port that will perform exactly the given steps, in order. */
    public static ScriptedExecutionPort script(Step... steps) {
        return new ScriptedExecutionPort(List.of(steps));
    }

    /** A successful step with the nullable members left {@code null}. */
    public static Respond respond(String content, ExecutionUsage usage) {
        return new Respond(content, ExecutionResult.FinishReason.STOP, usage, 10L, null, null, null);
    }

    public static FailProvider failProvider() {
        return new FailProvider();
    }

    public static FailTimeout failTimeout() {
        return new FailTimeout();
    }

    public static FailClassified failClassified(ExecutionFailureException.Classification classification) {
        return new FailClassified(classification);
    }

    @Override
    public synchronized ExecutionResult invoke(ExecutionRequest request) {
        calls++;
        received.add(request);
        Step step = script.pollFirst();
        if (step == null) {
            throw new IllegalStateException("ScriptedExecutionPort exhausted: unscripted call #" + calls);
        }
        return switch (step) {
            case Respond r -> new ExecutionResult(
                request.requestId(), request.providerId(), request.modelId(),
                r.content(), r.finishReason(), r.usage(), r.latencyMs(),
                r.timeToFirstTokenMs(), r.cacheReadTokens(), r.cacheWriteTokens());
            case FailProvider f -> throw new ExecutionProviderException(request.requestId(), request.tenantId());
            case FailClassified c -> throw new ExecutionProviderException(
                request.requestId(), request.tenantId(), c.classification());
            case FailTimeout t -> throw new ExecutionTimeoutException(
                request.requestId(), request.tenantId(), request.timeoutMs());
        };
    }

    /** The number of calls made so far, including a call that failed or found the script exhausted. */
    public synchronized int callCount() {
        return calls;
    }

    /** The requests received, in call order (an unmodifiable snapshot). */
    public synchronized List<ExecutionRequest> receivedRequests() {
        return Collections.unmodifiableList(new ArrayList<>(received));
    }

    /** The number of scripted steps not yet consumed. */
    public synchronized int remainingSteps() {
        return script.size();
    }
}
