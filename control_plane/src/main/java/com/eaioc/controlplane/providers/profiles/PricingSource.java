package com.eaioc.controlplane.providers.profiles;

/**
 * Provider-neutral source of versioned pricing (plan §18.14.9, Q3). Core code depends on this
 * interface only; the provider, the model and the prices are data supplied by configuration.
 */
public interface PricingSource {

    PricingResolution resolve(String providerId, String modelId);
}
