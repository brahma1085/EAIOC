package com.eaioc.controlplane.providers.profiles;

import java.util.List;
import java.util.Objects;

/**
 * Everything that will be transmitted to the provider, as explicit, required parts (Q2 and approved
 * interpretation B, plan §18.14.9): system instructions, developer instructions, sanitized user
 * input, assembled context, any other provider-bound content, and a declared, non-negative
 * assembly overhead in tokens.
 *
 * <p>Every part is required. An absent part is the explicit empty string (or empty list), never
 * {@code null}, so an implementer cannot silently omit provider-bound content. This type cannot
 * itself detect a caller that leaves content out; completeness is the caller's duty and is
 * re-checked against the assembled prompt by {@code REM-P0.6.C-01}.
 *
 * <p>{@link #toString()} never prints the content (it may be security-classified or sensitive).
 */
public record ProviderBoundInput(
    AssemblyPhase phase,
    String systemInstructions,
    String developerInstructions,
    String sanitizedUserInput,
    String assembledContext,
    List<String> otherProviderBoundContent,
    long assemblyOverheadTokens
) {

    public ProviderBoundInput {
        Objects.requireNonNull(phase, "phase");
        Objects.requireNonNull(systemInstructions, "systemInstructions (use \"\" for none)");
        Objects.requireNonNull(developerInstructions, "developerInstructions (use \"\" for none)");
        Objects.requireNonNull(sanitizedUserInput, "sanitizedUserInput (use \"\" for none)");
        Objects.requireNonNull(assembledContext, "assembledContext (use \"\" for none)");
        Objects.requireNonNull(otherProviderBoundContent, "otherProviderBoundContent (use an empty list for none)");
        otherProviderBoundContent = List.copyOf(otherProviderBoundContent);
        if (assemblyOverheadTokens < 0) {
            throw new IllegalArgumentException("assemblyOverheadTokens must not be negative");
        }
    }

    @Override
    public String toString() {
        return "ProviderBoundInput[phase=" + phase
            + ", systemChars=" + systemInstructions.length()
            + ", developerChars=" + developerInstructions.length()
            + ", userChars=" + sanitizedUserInput.length()
            + ", contextChars=" + assembledContext.length()
            + ", otherParts=" + otherProviderBoundContent.size()
            + ", assemblyOverheadTokens=" + assemblyOverheadTokens + "]";
    }
}
