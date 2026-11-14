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
 * {@code output_price_per_1k}, {@code cached_input_price_per_1k}, {@code reasoning_price_per_1k},
 * {@code output_limit_tokens}, {@code supports_reasoning_controls} and {@code version} (as
 * {@code pricingVersion}), plus the currency and configuration provenance that {@code ModelProfile}
 * does not carry. This is not a {@code ModelProfile} and not a {@code ModelProfileRegistry}.
 *
 * <p>{@code cachedInputPricePer1k} is optional ("where supplied", plan §18.14.9 Deliverable (1)). It
 * is carried and validated as configuration only; the pre-execution worst-case bound never uses it
 * (see {@link ModelPricing}).
 */
public record PricingDefinition(
    String providerId,
    String modelId,
    String pricingVersion,
    String currency,
    String inputPricePer1k,
    String outputPricePer1k,
    String cachedInputPricePer1k,         // nullable: absent when the provider supplies no cached-input rate
    String reasoningPricePer1k,           // nullable: absent when the model has no reasoning rate
    boolean supportsReasoningControls,
    Long outputLimitTokens,               // nullable: model output restriction, when known
    String provenance
) {

    /** A definition that supplies no cached-input rate. */
    public PricingDefinition(
            String providerId,
            String modelId,
            String pricingVersion,
            String currency,
            String inputPricePer1k,
            String outputPricePer1k,
            String reasoningPricePer1k,
            boolean supportsReasoningControls,
            Long outputLimitTokens,
            String provenance) {
        this(providerId, modelId, pricingVersion, currency, inputPricePer1k, outputPricePer1k, null,
            reasoningPricePer1k, supportsReasoningControls, outputLimitTokens, provenance);
    }
}
