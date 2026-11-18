package com.eaioc.controlplane.providers.adapters;

/**
 * Provider-reported token usage of one attempt ({@code REM-P0.5.C-01} Deliverable (1); a subset of
 * {@code interfaces.md} §7.2 {@code LLMUsage}).
 *
 * <p><b>Nullability is exactly the source's</b> (Architect pre-flight Q2, resolvable from §7.2 with no
 * human decision): {@code input_tokens} and {@code output_tokens} are declared {@code integer}
 * (non-nullable) and {@code cached_input_tokens} / {@code reasoning_tokens} are declared
 * {@code integer | null}. Accordingly {@code inputTokens} and {@code outputTokens} are primitives and
 * the other two are {@link Long} and stay {@code null} end to end — a member the provider did not report
 * is never defaulted to zero (root {@code CLAUDE.md} rule 5; a measured zero is a different thing and is
 * legitimate). Consequence: an adapter that cannot report input or output tokens cannot return a result
 * and must throw {@link ExecutionProviderException}; zeros are never fabricated.
 *
 * <p>{@code total_tokens} is omitted (the row does not list it, and it is derivable). No consistency
 * rule between members is invented (for example none between {@code cachedInputTokens} and a result's
 * {@code cacheReadTokens}). Values are non-negative: a unit-local plausibility guard, not a sourced
 * rule. This is provider-reported <em>data</em>; it is never a pre-execution bound (decision Q5) and
 * carries no cost (decision Q3).
 */
public record ExecutionUsage(
    long inputTokens,
    long outputTokens,
    Long cachedInputTokens,
    Long reasoningTokens
) {

    public ExecutionUsage {
        requireNonNegative(inputTokens, "inputTokens");
        requireNonNegative(outputTokens, "outputTokens");
        if (cachedInputTokens != null) {
            requireNonNegative(cachedInputTokens, "cachedInputTokens");
        }
        if (reasoningTokens != null) {
            requireNonNegative(reasoningTokens, "reasoningTokens");
        }
    }

    private static void requireNonNegative(long value, String name) {
        if (value < 0) {
            throw new IllegalArgumentException(name + " must not be negative");
        }
    }
}
