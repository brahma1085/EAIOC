package com.eaioc.controlplane.providers.profiles;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Validated pricing and limits for one provider/model, as read from versioned configuration (plan
 * §18.14.9, Q3). Constructing one with an invalid value throws; {@link ConfiguredPricingSource}
 * converts that into an {@code INVALID} resolution so a bad definition fails closed per request and
 * never as zero cost.
 *
 * <p>Rates are per 1,000 tokens in {@link #currency()}. Zero is a valid configured rate (an explicit
 * free tier), a missing or negative rate is not. The currency check is format only (three upper-case
 * letters), not an ISO 4217 membership check.
 *
 * <p>{@code cachedInputPricePer1k} is optional configuration ({@code interfaces.md} §8.1
 * {@code cached_input_price_per_1k}). It is validated like every other rate (non-negative, bounded
 * magnitude and precision) but <strong>the pre-execution worst-case bound never uses it</strong>: a
 * cache hit is not guaranteed, so the bound always prices input at {@link #inputPricePer1k()}. It may
 * lower an estimate only under a future contract that establishes the cache-hit quantity and pricing
 * semantics from trusted evidence; no such contract exists in P0.
 */
public record ModelPricing(
    String providerId,
    String modelId,
    String pricingVersion,
    String currency,
    BigDecimal inputPricePer1k,
    BigDecimal outputPricePer1k,
    BigDecimal cachedInputPricePer1k,     // nullable; never used for the worst-case bound
    BigDecimal reasoningPricePer1k,       // nullable
    boolean supportsReasoningControls,
    Long outputLimitTokens,               // nullable; at least 1 when present
    String provenance
) {

    /** Pricing that supplies no cached-input rate. */
    public ModelPricing(
            String providerId,
            String modelId,
            String pricingVersion,
            String currency,
            BigDecimal inputPricePer1k,
            BigDecimal outputPricePer1k,
            BigDecimal reasoningPricePer1k,
            boolean supportsReasoningControls,
            Long outputLimitTokens,
            String provenance) {
        this(providerId, modelId, pricingVersion, currency, inputPricePer1k, outputPricePer1k, null,
            reasoningPricePer1k, supportsReasoningControls, outputLimitTokens, provenance);
    }

    public ModelPricing {
        requireText(providerId, "providerId");
        requireText(modelId, "modelId");
        requireText(pricingVersion, "pricingVersion");
        requireText(provenance, "provenance");
        requireText(currency, "currency");
        if (!currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("currency must be three upper-case letters");
        }
        requireRate(inputPricePer1k, "inputPricePer1k");
        requireRate(outputPricePer1k, "outputPricePer1k");
        if (cachedInputPricePer1k != null) {
            requireRate(cachedInputPricePer1k, "cachedInputPricePer1k");
        }
        if (reasoningPricePer1k != null) {
            requireRate(reasoningPricePer1k, "reasoningPricePer1k");
        }
        if (supportsReasoningControls && reasoningPricePer1k == null) {
            throw new IllegalArgumentException(
                "a model that supports reasoning controls requires a reasoning rate");
        }
        if (outputLimitTokens != null && outputLimitTokens < 1) {
            throw new IllegalArgumentException("outputLimitTokens must be at least 1 when present");
        }
    }

    /**
     * Reasoning tokens are applicable when the model supports reasoning controls <em>or</em> has a
     * reasoning rate. Only when neither holds is the reasoning allowance zero by definition.
     */
    public boolean reasoningApplicable() {
        return supportsReasoningControls || reasoningPricePer1k != null;
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must be non-blank");
        }
    }

    /** Largest supported count of digits before the decimal point and of digits after it. */
    static final int MAX_INTEGER_DIGITS = 24;
    static final int MAX_SCALE = 24;

    /**
     * Rejects a decimal whose magnitude or precision is outside the supported bounds (as an extreme
     * exponent such as {@code 1E999999999} produces), so exact arithmetic on a validated value can never
     * be made to exhaust memory or time. Enforced here, in the value type, so that every
     * {@link PricingSource} / {@link ConversionSource} implementation is bound by it, not only the
     * configured ones.
     */
    static void requireBoundedMagnitude(BigDecimal value, String name) {
        if (value.scale() > MAX_SCALE || (long) value.precision() - value.scale() > MAX_INTEGER_DIGITS) {
            throw new IllegalArgumentException(name + " is outside the supported magnitude and precision bounds");
        }
    }

    private static void requireRate(BigDecimal rate, String name) {
        Objects.requireNonNull(rate, name);
        if (rate.signum() < 0) {
            throw new IllegalArgumentException(name + " must not be negative");
        }
        requireBoundedMagnitude(rate, name);
    }
}
