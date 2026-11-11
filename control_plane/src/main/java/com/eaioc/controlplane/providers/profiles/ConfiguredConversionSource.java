package com.eaioc.controlplane.providers.profiles;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A {@link ConversionSource} built from configuration-supplied {@link CurrencyConversionDefinition}s.
 * Two definitions for one currency pair are {@code AMBIGUOUS}; an invalid one is {@code INVALID} with
 * its reason. A definition that cannot name its currency pair is rejected at construction.
 */
public final class ConfiguredConversionSource implements ConversionSource {

    private final Map<String, ConversionResolution> byPair;

    public ConfiguredConversionSource(Collection<CurrencyConversionDefinition> definitions) {
        Objects.requireNonNull(definitions, "definitions");
        Map<String, ConversionResolution> index = new HashMap<>();
        for (CurrencyConversionDefinition d : definitions) {
            Objects.requireNonNull(d, "definition");
            if (d.fromCurrency() == null || d.fromCurrency().isBlank()
                || d.toCurrency() == null || d.toCurrency().isBlank()) {
                throw new IllegalArgumentException("a conversion definition must name its currency pair");
            }
            String key = key(d.fromCurrency(), d.toCurrency());
            index.put(key, index.containsKey(key) ? ConversionResolution.ambiguous() : validate(d));
        }
        this.byPair = Map.copyOf(index);
    }

    @Override
    public ConversionResolution resolve(String fromCurrency, String toCurrency) {
        if (fromCurrency == null || toCurrency == null) {
            return ConversionResolution.notFound();
        }
        return byPair.getOrDefault(key(fromCurrency, toCurrency), ConversionResolution.notFound());
    }

    private static ConversionResolution validate(CurrencyConversionDefinition d) {
        try {
            BigDecimal rate = ConfiguredPricingSource.parseRate(d.rate(), "rate");
            return ConversionResolution.found(new CurrencyConversion(
                d.fromCurrency(), d.toCurrency(), rate, d.conversionVersion(), d.provenance()));
        } catch (IllegalArgumentException | NullPointerException invalid) {
            return ConversionResolution.invalid(String.valueOf(invalid.getMessage()));
        }
    }

    private static String key(String from, String to) {
        return from + "->" + to;
    }
}
