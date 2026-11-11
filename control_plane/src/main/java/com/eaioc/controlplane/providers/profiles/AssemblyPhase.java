package com.eaioc.controlplane.providers.profiles;

/**
 * Where in the request path a {@link ProviderBoundInput} was captured (REM-P0.4.B-01, plan
 * §18.14.9). A {@link #PRE_ASSEMBLY} measurement bounds the components known before prompt
 * assembly (sanitized input, system and developer instructions, a declared assembly overhead) and is
 * therefore not, by itself, a complete bound on what the provider receives; the assembled prompt is
 * verified against it later ({@code REM-P0.6.C-01}). A {@link #POST_ASSEMBLY} input carries the
 * assembled context as well.
 */
public enum AssemblyPhase {
    PRE_ASSEMBLY,
    POST_ASSEMBLY
}
