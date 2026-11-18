package com.eaioc.controlplane.providers.adapters;

import java.util.Objects;

/**
 * The provider-neutral result of one successful provider attempt ({@code REM-P0.5.C-01}
 * Deliverable (1); a deliberately minimal subset of {@code interfaces.md} §7.2
 * {@code LLMInvocationResult}).
 *
 * <p><b>Members.</b> Identifiers ({@code requestId}, {@code providerId}, {@code modelId}), the
 * {@code content}, the {@link FinishReason}, an {@link ExecutionUsage}, {@code latencyMs} and the
 * nullable {@code timeToFirstTokenMs}, {@code cacheReadTokens} and {@code cacheWriteTokens}. The row's
 * member list is exhaustive: {@code estimated_cost}, {@code currency} and {@code pricing_version} are
 * <b>not</b> carried (they are not trusted inputs; EAIOC computes actual cost from usage and configured
 * pricing, decision Q3), and {@code model_version}, {@code cache_hit}, {@code tool_calls} are absent.
 *
 * <p><b>Honesty.</b> Nullable members stay {@code null} and are never defaulted to zero (root
 * {@code CLAUDE.md} rule 5). {@code content} must be non-null but may be the empty string, which is
 * preserved exactly: the corpus defines no empty-content rule, and rejecting it would discard a billed
 * response and its usage (Architect pre-flight Q4). Whether an empty response is acceptable is a
 * decision of the consuming layer, informed by {@link #finishReason()}. A non-null
 * {@code cacheWriteTokens} is <em>data only</em>: this port never requests a provider-native cache
 * write, and a consumer must treat a non-null value as invalidating the conservative upper-bound claim
 * of the {@code REM-P0.4.B-01} cache-write limitation. {@code cachedInputTokens} (usage) and
 * {@code cacheReadTokens} are kept separate with no cross-invariant.
 *
 * <p>A result with {@link FinishReason#ERROR} is a <em>returned</em> result (billable usage was
 * reported) and is distinct from a thrown {@link ExecutionFailureException} (no result obtained).
 * Latency is provider-attempt latency as reported or measured by the adapter; it is data here, never
 * computed by this type.
 *
 * <p><b>No content in logs.</b> {@link #toString()} redacts {@code content}.
 */
public record ExecutionResult(
    String requestId,
    String providerId,
    String modelId,
    String content,
    FinishReason finishReason,
    ExecutionUsage usage,
    long latencyMs,
    Long timeToFirstTokenMs,
    Long cacheReadTokens,
    Long cacheWriteTokens
) {

    /**
     * The {@code interfaces.md} §7.2 {@code finish_reason} enum, verbatim. It is treated as closed:
     * {@code conventions.md} §5.3's {@code OTHER} value is deliberately not added, because a member
     * the source does not declare cannot be justified from §7.
     */
    public enum FinishReason {
        STOP,
        MAX_TOKENS,
        TOOL_CALLS,
        CONTENT_FILTER,
        ERROR
    }

    public ExecutionResult {
        requireNonBlank(requestId, "requestId");
        requireNonBlank(providerId, "providerId");
        requireNonBlank(modelId, "modelId");
        Objects.requireNonNull(content, "content must not be null (an empty string is allowed)");
        Objects.requireNonNull(finishReason, "finishReason must not be null");
        Objects.requireNonNull(usage, "usage must not be null");
        if (latencyMs < 0) {
            throw new IllegalArgumentException("latencyMs must not be negative");
        }
        requireNullableNonNegative(timeToFirstTokenMs, "timeToFirstTokenMs");
        requireNullableNonNegative(cacheReadTokens, "cacheReadTokens");
        requireNullableNonNegative(cacheWriteTokens, "cacheWriteTokens");
    }

    private static void requireNonBlank(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must be non-blank");
        }
    }

    private static void requireNullableNonNegative(Long value, String name) {
        if (value != null && value < 0) {
            throw new IllegalArgumentException(name + " must not be negative when present");
        }
    }

    /** Redacted: never the response content. */
    @Override
    public String toString() {
        return "ExecutionResult[requestId=" + requestId
            + ", providerId=" + providerId
            + ", modelId=" + modelId
            + ", content=<redacted " + content.length() + " chars>"
            + ", finishReason=" + finishReason
            + ", usage=" + usage
            + ", latencyMs=" + latencyMs
            + ", timeToFirstTokenMs=" + timeToFirstTokenMs
            + ", cacheReadTokens=" + cacheReadTokens
            + ", cacheWriteTokens=" + cacheWriteTokens + "]";
    }
}
