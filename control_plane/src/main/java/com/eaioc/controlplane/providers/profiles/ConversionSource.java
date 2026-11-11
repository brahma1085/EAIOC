package com.eaioc.controlplane.providers.profiles;

/** Source of explicit, versioned currency conversions. There is no implicit or default conversion. */
public interface ConversionSource {

    ConversionResolution resolve(String fromCurrency, String toCurrency);

    /** The production default: no conversion is configured, so non-USD pricing cannot be compared to USD. */
    static ConversionSource none() {
        return (fromCurrency, toCurrency) -> ConversionResolution.notFound();
    }
}
