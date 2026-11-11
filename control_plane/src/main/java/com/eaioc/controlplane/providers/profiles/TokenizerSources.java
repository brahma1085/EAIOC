package com.eaioc.controlplane.providers.profiles;

import java.util.Optional;

/**
 * Factory for {@link TokenizerSource}s. {@link #none()} is the production default: no provider/model
 * tokenizer source is approved, so nothing resolves and every hard-constrained request fails
 * closed. It is deliberately not replaceable by a generic approximate counter.
 */
public final class TokenizerSources {

    private static final TokenizerSource NONE = (providerId, modelId) -> Optional.empty();

    private TokenizerSources() {
    }

    public static TokenizerSource none() {
        return NONE;
    }
}
