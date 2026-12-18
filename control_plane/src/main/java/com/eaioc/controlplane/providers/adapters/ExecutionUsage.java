package com.eaioc.controlplane.providers.adapters;

import java.util.Objects;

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
 *
 * <p><b>{@code reasoningInclusion} ({@code REM-P0.6.C-06})</b> says how {@code reasoningTokens} relate to
 * {@code outputTokens}. It is a unit-local addition beyond the §7.2 subset, never null.
 * {@link ReasoningInclusion#INCLUDED_IN_OUTPUT} means the reporting adapter declares that reasoning tokens
 * are part of {@code outputTokens} (never to be added to them); {@link ReasoningInclusion#UNKNOWN} means no
 * such declaration, and is what the four-argument constructor yields.
 */
public record ExecutionUsage(
    long inputTokens,
    long outputTokens,
    Long cachedInputTokens,
    Long reasoningTokens,
    ReasoningInclusion reasoningInclusion
) {

    /** Whether reported reasoning tokens are part of {@code outputTokens}. */
    public enum ReasoningInclusion {
        INCLUDED_IN_OUTPUT,
        UNKNOWN
    }

    /** Usage with no declaration about reasoning inclusion ({@link ReasoningInclusion#UNKNOWN}). */
    public ExecutionUsage(long inputTokens, long outputTokens, Long cachedInputTokens, Long reasoningTokens) {
        this(inputTokens, outputTokens, cachedInputTokens, reasoningTokens, ReasoningInclusion.UNKNOWN);
    }

    public ExecutionUsage {
        Objects.requireNonNull(reasoningInclusion, "reasoningInclusion");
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
