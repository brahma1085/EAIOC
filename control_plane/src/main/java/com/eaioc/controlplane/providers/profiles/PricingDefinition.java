package com.eaioc.controlplane.providers.profiles;

/**
 * Raw, unvalidated pricing configuration for one provider/model (plan §18.14.9, Q3). It is supplied
 * as data by configuration, never in code. Rates are decimal <em>text</em> (never {@code double}) so
 * that an invalid value such as {@code NaN}, {@code Infinity} or a negative number can be
 * represented, detected and failed closed instead of being silently coerced.
 *
 * <p>Pricing is platform-wide, non-tenant configuration: there is no tenant dimension, so no
 * tenant's price is ever blended with another's.
 *
 * <p>Read view of {@code ModelProfile} (interfaces.md §8.1): {@code input_price_per_1k},
 * {@code output_price_per_1k}, {@code reasoning_price_per_1k}, {@code output_limit_tokens},
 * {@code supports_reasoning_controls} and {@code version} (as {@code pricingVersion}), plus the
 * currency and configuration provenance that {@code ModelProfile} does not carry. This is not a
 * {@code ModelProfile} and not a {@code ModelProfileRegistry}.
 */
public record PricingDefinition(
    String providerId,
    String modelId,
    String pricingVersion,
    String currency,
    String inputPricePer1k,
    String outputPricePer1k,
    String reasoningPricePer1k,           // nullable: absent when the model has no reasoning rate
    boolean supportsReasoningControls,
    Long outputLimitTokens,               // nullable: model output restriction, when known
    String provenance
) {
}
