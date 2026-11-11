package com.eaioc.controlplane.policy.context_policy;

import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.core.schemas.InstructionContext;
import com.eaioc.controlplane.providers.profiles.AssemblyPhase;
import com.eaioc.controlplane.providers.profiles.ProviderBoundInput;
import java.util.List;
import java.util.Objects;

/**
 * Builds a {@link ProviderBoundInput} from a {@link ControlPlaneRequest} and the already-sanitized
 * user text (approved interpretation B, plan §18.14.9): the request's system and developer
 * instructions are included, not only the user's message. The sanitized text is passed as a
 * {@code String}; adapting {@code SanitizerOutput} is the central layer's job, and no sanitizer
 * counter or token field is read here.
 *
 * <p>The request carries no assembled context and no agent-state content that will be transmitted; a
 * caller that sends additional content (retrieved context, tool definitions, extra instructions)
 * must pass it explicitly through the post-assembly factory so it is bounded too.
 */
public final class ProviderBoundInputs {

    private ProviderBoundInputs() {
    }

    /** Pre-assembly input: system and developer instructions, sanitized user text, declared overhead. */
    public static ProviderBoundInput forPreAssembly(
            ControlPlaneRequest request, String sanitizedUserInput, long assemblyOverheadTokens) {
        Objects.requireNonNull(request, "request");
        return new ProviderBoundInput(
            AssemblyPhase.PRE_ASSEMBLY,
            contentOf(request.systemContext()),
            contentOf(request.developerContext()),
            Objects.requireNonNull(sanitizedUserInput, "sanitizedUserInput"),
            "",
            List.of(),
            assemblyOverheadTokens);
    }

    /** Post-assembly input: as above plus the assembled context and any other transmitted content. */
    public static ProviderBoundInput forPostAssembly(
            ControlPlaneRequest request,
            String sanitizedUserInput,
            String assembledContext,
            List<String> otherProviderBoundContent,
            long assemblyOverheadTokens) {
        Objects.requireNonNull(request, "request");
        return new ProviderBoundInput(
            AssemblyPhase.POST_ASSEMBLY,
            contentOf(request.systemContext()),
            contentOf(request.developerContext()),
            Objects.requireNonNull(sanitizedUserInput, "sanitizedUserInput"),
            Objects.requireNonNull(assembledContext, "assembledContext"),
            Objects.requireNonNull(otherProviderBoundContent, "otherProviderBoundContent"),
            assemblyOverheadTokens);
    }

    private static String contentOf(InstructionContext context) {
        return context == null || context.content() == null ? "" : context.content();
    }
}
