package com.eaioc.controlplane.application;

/**
 * Declared provider-framing overhead, in tokens, added to every provider-bound input measurement
 * ({@code ProviderBoundInput.assemblyOverheadTokens}). No sourced figure exists anywhere in the
 * corpus, so production supplies <b>none</b>: with no {@code AssemblyOverhead} bean the central layer
 * treats the overhead as unestablished and fails closed (Q5/Q7), rather than defaulting to zero.
 * A configuration unit, or a test (clearly labelled), supplies a value.
 */
public record AssemblyOverhead(long tokens) {

    public AssemblyOverhead {
        if (tokens < 0) {
            throw new IllegalArgumentException("tokens must not be negative");
        }
    }
}
