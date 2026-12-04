package com.eaioc.controlplane.providers.adapters;

import java.util.Objects;

/**
 * Refusal to select or create a provider ({@code REM-P0.6.C-05}). Carries a reason code only: no
 * message, no cause and no stack trace, so nothing read from the environment or from a registered
 * class can reach a log or a report through it.
 */
public final class ProviderSelectionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public enum Reason {
        NO_PROVIDER_SELECTED,
        UNKNOWN_PROVIDER,
        DUPLICATE_PROVIDER_ID,
        REGISTRATION_BROKEN,
        CREATION_FAILED
    }

    private final Reason reason;

    public ProviderSelectionException(Reason reason) {
        super(null, null, false, false);
        this.reason = Objects.requireNonNull(reason, "reason");
    }

    public Reason reason() {
        return reason;
    }

    @Override
    public String toString() {
        return "ProviderSelectionException[reason=" + reason + "]";
    }
}
