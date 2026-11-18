package com.eaioc.controlplane.accounting.producer;

/**
 * Local measurements the producer accepts as <b>plain values</b> ({@code REM-P0.1.B-04} Deliverable (1);
 * Architect pre-flight Q4): the producer takes numbers, not the Sanitizer's or the Output Controller's
 * types, so {@code accounting} gains no dependency on those packages.
 *
 * <p>The four token counts are <b>local counter estimates</b>: they are not provider billing counts and
 * no token-counting source is certified (Request B stays open), so they are recorded with
 * <b>{@code ESTIMATED}</b> provenance, never count toward {@code verified}, and are never written into a
 * ledger field. {@code e2eLatencyMs} is a caller-measured wall-clock duration and is
 * {@code DIRECTLY_MEASURED}. Every member is nullable ("not supplied") and, when present, non-negative; a
 * missing member is not measured, never zero.
 */
public record LocalMeasurements(
    Long sanitizerRawInputTokens,
    Long sanitizerSanitizedTokens,
    Long outputRawTokens,
    Long outputOptimizedTokens,
    Long e2eLatencyMs
) {

    public LocalMeasurements {
        requireNullableNonNegative(sanitizerRawInputTokens, "sanitizerRawInputTokens");
        requireNullableNonNegative(sanitizerSanitizedTokens, "sanitizerSanitizedTokens");
        requireNullableNonNegative(outputRawTokens, "outputRawTokens");
        requireNullableNonNegative(outputOptimizedTokens, "outputOptimizedTokens");
        requireNullableNonNegative(e2eLatencyMs, "e2eLatencyMs");
    }

    /** No local measurement supplied. */
    public static LocalMeasurements none() {
        return new LocalMeasurements(null, null, null, null, null);
    }

    private static void requireNullableNonNegative(Long value, String name) {
        if (value != null && value < 0) {
            throw new IllegalArgumentException(name + " must not be negative when present");
        }
    }
}
