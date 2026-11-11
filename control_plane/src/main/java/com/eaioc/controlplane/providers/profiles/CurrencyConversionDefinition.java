package com.eaioc.controlplane.providers.profiles;

/**
 * Raw configuration for one explicit, versioned currency conversion (plan §18.14.9, Q3). Only a
 * conversion that is configured and versioned may be used; an undocumented or unversioned conversion
 * is prohibited. The rate is decimal text so an invalid value can be represented and refused.
 */
public record CurrencyConversionDefinition(
    String fromCurrency,
    String toCurrency,
    String rate,
    String conversionVersion,
    String provenance
) {
}
