package com.eaioc.controlplane.application;

import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.output_controls.OutputSchema;
import com.eaioc.controlplane.policy.context_policy.OptimizationPolicy;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * Unit-local input of {@link CentralExecutionLayer#execute} ({@code REM-P0.6.C-01}). <b>Not a public
 * API or REST contract</b> (plan row, explicit exclusions): the repository has no approved execution
 * input type, so this record carries exactly what the connected components already require.
 *
 * <ul>
 *   <li>{@code providerId}/{@code modelId} are supplied by the caller: no model/provider selection
 *       source exists in P0 and none is invented here (no routing).
 *   <li>{@code policy} is an already-resolved policy (HD-CG-P0.4-02: no storage or lookup
 *       component). {@code null} is a BLOCK at the gate, never an implicit allow.
 *   <li>{@code responseFieldExtractor} turns the raw provider text into the {@code CandidateOutput}
 *       fields the {@code OutputSchema} is checked against. No extractor or response-schema contract
 *       exists (HDR-5, {@code SOURCE-GAP-EXECPLAN-37}/{@code -38}), so none is invented: the default
 *       extracts nothing, which makes any schema with required fields reject the output (fail closed).
 * </ul>
 */
public record ExecutionCommand(
    ControlPlaneRequest request,
    String providerId,
    String modelId,
    int timeoutMs,
    OptimizationPolicy policy,
    OutputSchema schema,
    Function<String, Map<String, Object>> responseFieldExtractor
) {

    public ExecutionCommand {
        Objects.requireNonNull(request, "request");
        Objects.requireNonNull(schema, "schema");
        if (providerId == null || providerId.isBlank()) {
            throw new IllegalArgumentException("providerId must be non-blank");
        }
        if (modelId == null || modelId.isBlank()) {
            throw new IllegalArgumentException("modelId must be non-blank");
        }
        if (timeoutMs < 1) {
            throw new IllegalArgumentException("timeoutMs must be positive");
        }
        if (responseFieldExtractor == null) {
            responseFieldExtractor = content -> Map.of();
        }
    }

    /** A command whose response extractor extracts nothing (see class comment). */
    public static ExecutionCommand of(
            ControlPlaneRequest request, String providerId, String modelId, int timeoutMs,
            OptimizationPolicy policy, OutputSchema schema) {
        return new ExecutionCommand(request, providerId, modelId, timeoutMs, policy, schema, null);
    }

    @Override
    public String toString() {
        return "ExecutionCommand[requestId=" + request.requestId() + ", tenantId=" + request.tenantId()
            + ", providerId=" + providerId + ", modelId=" + modelId + ", timeoutMs=" + timeoutMs
            + ", policy=" + (policy == null ? "absent" : "present") + ", request=<redacted>]";
    }
}
