package com.eaioc.controlplane.providers.adapters;

import java.util.Map;

/**
 * Shared, clearly-synthetic fixtures for the {@code REM-P0.5.C-01} tests. All identifiers are neutral
 * placeholders; none names a real provider, model or tenant.
 */
final class ExecutionFixtures {

    static final String SECRET_PROMPT = "PROMPT-CONTENT-THAT-MUST-NEVER-BE-LOGGED";
    static final String SECRET_RESPONSE = "RESPONSE-CONTENT-THAT-MUST-NEVER-BE-LOGGED";
    static final String SECRET_HINT = "HINT-VALUE-THAT-MUST-NEVER-BE-LOGGED";

    private ExecutionFixtures() {
    }

    static ExecutionRequest request() {
        return request("tenant-a", "request-1");
    }

    static ExecutionRequest request(String tenantId, String requestId) {
        return new ExecutionRequest(
            requestId, tenantId, "model-x", "provider-x", SECRET_PROMPT, 256, 5_000,
            "cost-track-1", Map.of("hint-key", SECRET_HINT));
    }

    static ExecutionUsage usage(long in, long out) {
        return new ExecutionUsage(in, out, null, null);
    }
}
