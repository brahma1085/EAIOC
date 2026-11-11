package com.eaioc.controlplane.policy.context_policy;

import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.providers.profiles.ProviderBoundInput;
import java.util.Objects;

/**
 * Everything the pre-execution budget gate needs about one request (REM-P0.4.B-01).
 *
 * <p>{@code providerId} and {@code modelId} are explicit caller input: {@link ControlPlaneRequest}
 * carries no model field ({@code CORE-GAP-01}), and model selection is not this unit's concern. The
 * {@code policy} is an already-resolved policy supplied by the caller ({@code HD-CG-P0.4-02}); no
 * lookup exists, and {@code null} means no policy was supplied.
 */
public record PreExecutionBudgetRequest(
    ControlPlaneRequest request,
    String providerId,
    String modelId,
    ProviderBoundInput input,
    OptimizationPolicy policy          // nullable: a missing policy is a BLOCK, not an exception
) {

    public PreExecutionBudgetRequest {
        Objects.requireNonNull(request, "request");
        Objects.requireNonNull(input, "input");
        if (providerId == null || providerId.isBlank()) {
            throw new IllegalArgumentException("providerId must be non-blank");
        }
        if (modelId == null || modelId.isBlank()) {
            throw new IllegalArgumentException("modelId must be non-blank");
        }
    }
}
