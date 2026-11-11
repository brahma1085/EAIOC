package com.eaioc.controlplane.providers.profiles;

import java.util.Optional;

/** Resolves the tokenizer for a provider/model, or nothing when none is approved. */
public interface TokenizerSource {

    Optional<ModelTokenizer> resolve(String providerId, String modelId);
}
