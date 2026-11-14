package com.eaioc.controlplane.providers.profiles;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A {@link PricingSource} built from configuration-supplied {@link PricingDefinition}s (plan
 * §18.14.9, Q3). No price lives in code; this class only validates and indexes what it is given.
 *
 * <p>One active pricing version per provider/model is supported. Two definitions for the same
 * provider/model are {@code AMBIGUOUS} (never resolved by picking one). A definition that fails
 * validation is {@code INVALID} with its reason. Selecting a historical version is not implemented.
 * A definition whose provider or model id is blank cannot be addressed at all and is rejected at
 * construction, so a malformed configuration fails at startup rather than quietly vanishing.
 */
public final class ConfiguredPricingSource implements PricingSource {

    private final Map<String, PricingResolution> byKey;

    public ConfiguredPricingSource(Collection<PricingDefinition> definitions) {
        Objects.requireNonNull(definitions, "definitions");
        Map<String, PricingResolution> index = new HashMap<>();
        for (PricingDefinition definition : definitions) {
            Objects.requireNonNull(definition, "definition");
            if (isBlank(definition.providerId()) || isBlank(definition.modelId())) {
                throw new IllegalArgumentException(
                    "a pricing definition must name its provider and model");
            }
            String key = key(definition.providerId(), definition.modelId());
            if (index.containsKey(key)) {
                index.put(key, PricingResolution.ambiguous());
            } else {
                index.put(key, validate(definition));
            }
        }
        this.byKey = Map.copyOf(index);
    }

    @Override
    public PricingResolution resolve(String providerId, String modelId) {
        if (isBlank(providerId) || isBlank(modelId)) {
            return PricingResolution.notFound();
        }
        return byKey.getOrDefault(key(providerId, modelId), PricingResolution.notFound());
    }

    private static PricingResolution validate(PricingDefinition d) {
        try {
            BigDecimal input = parseRate(d.inputPricePer1k(), "inputPricePer1k");
            BigDecimal output = parseRate(d.outputPricePer1k(), "outputPricePer1k");
            BigDecimal cachedInput = d.cachedInputPricePer1k() == null
                ? null : parseRate(d.cachedInputPricePer1k(), "cachedInputPricePer1k");
            BigDecimal reasoning = d.reasoningPricePer1k() == null
                ? null : parseRate(d.reasoningPricePer1k(), "reasoningPricePer1k");
            return PricingResolution.found(new ModelPricing(
                d.providerId(), d.modelId(), d.pricingVersion(), d.currency(),
                input, output, cachedInput, reasoning, d.supportsReasoningControls(),
                d.outputLimitTokens(), d.provenance()));
        } catch (IllegalArgumentException | NullPointerException invalid) {
            return PricingResolution.invalid(String.valueOf(invalid.getMessage()));
        }
    }

    /**
     * Decimal text only. Blanks, {@code NaN}, {@code Infinity} and anything {@link BigDecimal} cannot
     * parse are invalid. A parsed value whose magnitude or precision is outside the supported bounds
     * (more than {@value ModelPricing#MAX_INTEGER_DIGITS} integer digits or more than
     * {@value ModelPricing#MAX_SCALE} fractional digits, as an extreme exponent such as
     * {@code 1E999999999} produces) is also invalid. The bound itself is enforced by
     * {@link ModelPricing#requireBoundedMagnitude}, which the value types apply too.
     */
    static BigDecimal parseRate(String text, String name) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(name + " is missing");
        }
        BigDecimal value;
        try {
            value = new BigDecimal(text.trim());
        } catch (NumberFormatException notANumber) {
            throw new IllegalArgumentException(name + " is not a finite decimal number");
        }
        ModelPricing.requireBoundedMagnitude(value, name);
        return value;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String key(String providerId, String modelId) {
        return providerId + '\u0000' + modelId;
    }
}
