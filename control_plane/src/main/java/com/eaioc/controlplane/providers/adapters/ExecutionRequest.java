package com.eaioc.controlplane.providers.adapters;

import java.util.Map;
import java.util.Objects;

/**
 * One provider-neutral execution request ({@code REM-P0.5.C-01} Deliverable (1); a deliberately
 * minimal subset of {@code interfaces.md} §7.2 {@code LLMInvocationRequest}).
 *
 * <p><b>Members and their source.</b> {@code requestId}, {@code tenantId}, {@code modelId},
 * {@code providerId}, {@code maxOutputTokens} ({@code integer | null}), {@code timeoutMs},
 * {@code costTrackingId} and {@code providerHints} are §7.2 members. {@code promptContent} is the
 * <em>assembled prompt content</em> the row names: a single string projected from §7.2's
 * {@code messages} / {@code system_prompt}. The corpus defines no rule for joining the Prompt
 * Assembler's three regions, so flattening is the caller's job and no join rule is invented here; role
 * structure and {@code stable_prefix_end} are deferred. Everything else in §7.2 (schema version,
 * idempotency key, output schema, stop sequences, reasoning, tools, cancellation, retry policy, prompt
 * cache policy) is intentionally absent: the row's member list is exhaustive.
 *
 * <p><b>Unit-local plausibility guards, not sourced rules.</b> Identifiers must be non-blank,
 * {@code timeoutMs} must be positive, {@code maxOutputTokens} when present must be at least 1, and a
 * blank {@code promptContent} is rejected (nothing to execute). A null or blank {@code tenantId} is
 * rejected with {@link MissingTenantIdException} and never defaulted. {@code maxOutputTokens} is
 * {@code null} for a request constrained only by an input limit; it is never defaulted to a number.
 *
 * <p><b>{@code providerHints} is opaque.</b> It is the only place provider-specific data may travel
 * (root {@code CLAUDE.md} rule 1); it is never promoted to a first-class member. It is copied into an
 * immutable map at construction (shallow: the map is copied, the values are not; keys and values must
 * be non-null).
 *
 * <p><b>No content in logs.</b> {@link #toString()} redacts {@code promptContent} and the hint values,
 * so an accidental log of this record cannot leak prompt content.
 */
public record ExecutionRequest(
    String requestId,
    String tenantId,
    String modelId,
    String providerId,
    String promptContent,
    Integer maxOutputTokens,
    int timeoutMs,
    String costTrackingId,
    Map<String, Object> providerHints
) {

    public ExecutionRequest {
        if (tenantId == null || tenantId.isBlank()) {
            throw new MissingTenantIdException(
                "A non-blank tenantId is required on every execution request (tenant isolation is absolute)");
        }
        requireNonBlank(requestId, "requestId");
        requireNonBlank(modelId, "modelId");
        requireNonBlank(providerId, "providerId");
        requireNonBlank(costTrackingId, "costTrackingId");
        requireNonBlank(promptContent, "promptContent");
        if (maxOutputTokens != null && maxOutputTokens < 1) {
            throw new IllegalArgumentException("maxOutputTokens, when present, must be at least 1");
        }
        if (timeoutMs < 1) {
            throw new IllegalArgumentException("timeoutMs must be positive");
        }
        Objects.requireNonNull(providerHints, "providerHints must not be null (use an empty map)");
        providerHints = Map.copyOf(providerHints);
    }

    private static void requireNonBlank(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must be non-blank");
        }
    }

    /** Redacted: identifiers and limits only; never the prompt content or the hint values. */
    @Override
    public String toString() {
        return "ExecutionRequest[requestId=" + requestId
            + ", tenantId=" + tenantId
            + ", modelId=" + modelId
            + ", providerId=" + providerId
            + ", promptContent=<redacted " + promptContent.length() + " chars>"
            + ", maxOutputTokens=" + maxOutputTokens
            + ", timeoutMs=" + timeoutMs
            + ", costTrackingId=" + costTrackingId
            + ", providerHints=<redacted " + providerHints.size() + " entries>]";
    }
}
