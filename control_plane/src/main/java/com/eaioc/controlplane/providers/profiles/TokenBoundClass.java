package com.eaioc.controlplane.providers.profiles;

/**
 * How far a token measurement can be trusted (Q5, plan §18.14.9). Only the first two classes are a
 * defensible bound on what the provider will count; {@link #APPROXIMATE} is advisory analytics only
 * and is never accepted for a hard constraint, however a margin might be added to it.
 *
 * <p>The class is declared by the tokenizer's implementer. This unit enforces that a class is
 * declared and that only a defensible one is accepted for a hard constraint; it cannot verify that
 * a {@link #CERTIFIED_UPPER_BOUND} claim is true.
 */
public enum TokenBoundClass {

    /** Certified not to under-count what the provider will count; envelope overhead included. */
    CERTIFIED_UPPER_BOUND(true),

    /** The target model's own tokenizer; envelope overhead included. */
    EXACT_FOR_MODEL(true),

    /** A generic or estimated count (for example a CL100K count); advisory only. */
    APPROXIMATE(false);

    private final boolean defensibleBound;

    TokenBoundClass(boolean defensibleBound) {
        this.defensibleBound = defensibleBound;
    }

    public boolean isDefensibleBound() {
        return defensibleBound;
    }
}
