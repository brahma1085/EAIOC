package com.eaioc.controlplane.providers.profiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * REM-P0.4.B-01 tests for the provider-neutral pricing, currency-conversion and token-measurement
 * abstractions (plan §18.14.9, Q3, Q5). Every price here is a made-up test number supplied as data;
 * there is no production tokenizer and no provider name in main code.
 */
class PricingAndTokenizationTest {

    private static PricingDefinition def(String in, String out, String reasoning, boolean flag) {
        return new PricingDefinition("p", "m", "pv-1", "USD", in, out, reasoning, flag, null, "cfg");
    }

    private static PricingResolution resolve(PricingDefinition d) {
        return new ConfiguredPricingSource(List.of(d)).resolve("p", "m");
    }

    // ------------------------------------------------------------------ pricing resolution

    @Test
    void validPricingResolvesWithVersionCurrencyAndProvenance() {
        PricingResolution r = resolve(new PricingDefinition("p", "m", "pv-7", "USD", "0.003", "0.015", "0.012", true, 4096L, "cfg-A"));

        assertEquals(PricingResolution.Status.FOUND, r.status());
        ModelPricing p = r.pricing();
        assertEquals("pv-7", p.pricingVersion());
        assertEquals("USD", p.currency());
        assertEquals("cfg-A", p.provenance());
        assertEquals(0, new BigDecimal("0.003").compareTo(p.inputPricePer1k()));
        assertEquals(0, new BigDecimal("0.015").compareTo(p.outputPricePer1k()));
        assertEquals(0, new BigDecimal("0.012").compareTo(p.reasoningPricePer1k()));
        assertEquals(4096L, p.outputLimitTokens());
        assertTrue(p.reasoningApplicable());
    }

    @Test
    void unknownModelIsNotFoundAndNeverZero() {
        PricingSource source = new ConfiguredPricingSource(List.of(def("0.003", "0.015", null, false)));

        assertEquals(PricingResolution.Status.NOT_FOUND, source.resolve("p", "other-model").status());
        assertEquals(PricingResolution.Status.NOT_FOUND, source.resolve("other-provider", "m").status());
        assertNull(source.resolve("p", "other-model").pricing());
        assertEquals(PricingResolution.Status.NOT_FOUND, source.resolve(null, "m").status());
        assertEquals(PricingResolution.Status.NOT_FOUND, source.resolve("p", " ").status());
    }

    @Test
    void missingInputOrOutputRateIsInvalid() {
        assertEquals(PricingResolution.Status.INVALID, resolve(def(null, "0.015", null, false)).status());
        assertEquals(PricingResolution.Status.INVALID, resolve(def("0.003", null, null, false)).status());
        assertEquals(PricingResolution.Status.INVALID, resolve(def(" ", "0.015", null, false)).status());
    }

    @Test
    void modelThatSupportsReasoningControlsNeedsAReasoningRate() {
        assertEquals(PricingResolution.Status.INVALID, resolve(def("0.003", "0.015", null, true)).status());
    }

    @Test
    void negativeNaNInfiniteAndGarbageRatesAreInvalid() {
        for (String bad : new String[] {"-0.001", "NaN", "Infinity", "-Infinity", "abc", "1,5", "0x10"}) {
            assertEquals(PricingResolution.Status.INVALID, resolve(def(bad, "0.015", null, false)).status(), bad);
            assertEquals(PricingResolution.Status.INVALID, resolve(def("0.003", bad, null, false)).status(), bad);
            assertEquals(PricingResolution.Status.INVALID, resolve(def("0.003", "0.015", bad, false)).status(), bad);
        }
    }

    @Test
    void blankVersionProvenanceAndBadCurrencyAreInvalid() {
        assertEquals(PricingResolution.Status.INVALID, resolve(
            new PricingDefinition("p", "m", " ", "USD", "0.003", "0.015", null, false, null, "cfg")).status());
        assertEquals(PricingResolution.Status.INVALID, resolve(
            new PricingDefinition("p", "m", "pv-1", "USD", "0.003", "0.015", null, false, null, "")).status());
        for (String badCurrency : new String[] {"usd", "US", "USDX", "", null, "U5D"}) {
            assertEquals(PricingResolution.Status.INVALID, resolve(
                new PricingDefinition("p", "m", "pv-1", badCurrency, "0.003", "0.015", null, false, null, "cfg")).status(),
                String.valueOf(badCurrency));
        }
    }

    @Test
    void outputLimitBelowOneIsInvalid() {
        assertEquals(PricingResolution.Status.INVALID, resolve(
            new PricingDefinition("p", "m", "pv-1", "USD", "0.003", "0.015", null, false, 0L, "cfg")).status());
        assertEquals(PricingResolution.Status.INVALID, resolve(
            new PricingDefinition("p", "m", "pv-1", "USD", "0.003", "0.015", null, false, -5L, "cfg")).status());
    }

    @Test
    void twoDefinitionsForOneModelAreAmbiguousNeverPicked() {
        PricingSource source = new ConfiguredPricingSource(List.of(
            def("0.003", "0.015", null, false),
            new PricingDefinition("p", "m", "pv-2", "USD", "0.001", "0.002", null, false, null, "cfg")));

        PricingResolution r = source.resolve("p", "m");
        assertEquals(PricingResolution.Status.AMBIGUOUS, r.status());
        assertNull(r.pricing());
    }

    @Test
    void definitionThatCannotNameItsModelIsRejectedAtConstruction() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguredPricingSource(List.of(
            new PricingDefinition(" ", "m", "pv-1", "USD", "0.003", "0.015", null, false, null, "cfg"))));
        assertThrows(IllegalArgumentException.class, () -> new ConfiguredPricingSource(List.of(
            new PricingDefinition("p", null, "pv-1", "USD", "0.003", "0.015", null, false, null, "cfg"))));
    }

    @Test
    void decimalPrecisionIsPreservedExactly() {
        ModelPricing p = resolve(def("0.0000000123", "12345678901234567890.123456789", null, false)).pricing();

        assertEquals(new BigDecimal("0.0000000123"), p.inputPricePer1k());
        assertEquals(new BigDecimal("12345678901234567890.123456789"), p.outputPricePer1k());
    }

    @Test
    void anExplicitlyConfiguredZeroRateIsValidButNotAssumed() {
        ModelPricing p = resolve(def("0", "0.0", null, false)).pricing();

        assertEquals(0, p.inputPricePer1k().signum());
        // absence is a different state from zero:
        assertEquals(PricingResolution.Status.INVALID, resolve(def(null, "0.0", null, false)).status());
    }

    @Test
    void reasoningIsApplicableWithAFlagOrARateAndOtherwiseNot() {
        assertFalse(resolve(def("0.003", "0.015", null, false)).pricing().reasoningApplicable());
        assertTrue(resolve(def("0.003", "0.015", "0.01", false)).pricing().reasoningApplicable());
        assertTrue(resolve(def("0.003", "0.015", "0.01", true)).pricing().reasoningApplicable());
    }

    @Test
    void pricingResolutionRejectsAnInconsistentStatus() {
        assertThrows(IllegalArgumentException.class,
            () -> new PricingResolution(PricingResolution.Status.FOUND, null, "x"));
        ModelPricing p = resolve(def("0.003", "0.015", null, false)).pricing();
        assertThrows(IllegalArgumentException.class,
            () -> new PricingResolution(PricingResolution.Status.NOT_FOUND, p, "x"));
    }

    // ------------------------------------------------------------------ currency conversion

    @Test
    void validVersionedConversionResolves() {
        ConversionSource source = new ConfiguredConversionSource(List.of(
            new CurrencyConversionDefinition("EUR", "USD", "1.0850", "fx-1", "cfg")));

        ConversionResolution r = source.resolve("EUR", "USD");
        assertEquals(ConversionResolution.Status.FOUND, r.status());
        assertEquals("fx-1", r.conversion().conversionVersion());
        assertEquals(0, new BigDecimal("1.0850").compareTo(r.conversion().rate()));
    }

    @Test
    void absentOrInvalidConversionIsNeverAnImplicitRate() {
        assertEquals(ConversionResolution.Status.NOT_FOUND, ConversionSource.none().resolve("EUR", "USD").status());
        ConversionSource source = new ConfiguredConversionSource(List.of(
            new CurrencyConversionDefinition("EUR", "USD", "1.1", "fx-1", "cfg"),
            new CurrencyConversionDefinition("GBP", "USD", "0", "fx-1", "cfg"),
            new CurrencyConversionDefinition("JPY", "USD", "NaN", "fx-1", "cfg"),
            new CurrencyConversionDefinition("CHF", "USD", "1.2", " ", "cfg"),
            new CurrencyConversionDefinition("CAD", "USD", "-1", "fx-1", "cfg")));

        assertEquals(ConversionResolution.Status.NOT_FOUND, source.resolve("SEK", "USD").status());
        assertEquals(ConversionResolution.Status.INVALID, source.resolve("GBP", "USD").status());
        assertEquals(ConversionResolution.Status.INVALID, source.resolve("JPY", "USD").status());
        assertEquals(ConversionResolution.Status.INVALID, source.resolve("CHF", "USD").status());
        assertEquals(ConversionResolution.Status.INVALID, source.resolve("CAD", "USD").status());
    }

    @Test
    void twoConversionsForOnePairAreAmbiguous() {
        ConversionSource source = new ConfiguredConversionSource(List.of(
            new CurrencyConversionDefinition("EUR", "USD", "1.1", "fx-1", "cfg"),
            new CurrencyConversionDefinition("EUR", "USD", "1.2", "fx-2", "cfg")));

        assertEquals(ConversionResolution.Status.AMBIGUOUS, source.resolve("EUR", "USD").status());
    }

    // ------------------------------------------------------------------ provider-bound input

    @Test
    void everyProviderBoundPartIsRequiredAndExplicit() {
        assertThrows(NullPointerException.class, () -> new ProviderBoundInput(
            AssemblyPhase.PRE_ASSEMBLY, null, "", "u", "", List.of(), 0));
        assertThrows(NullPointerException.class, () -> new ProviderBoundInput(
            AssemblyPhase.PRE_ASSEMBLY, "", null, "u", "", List.of(), 0));
        assertThrows(NullPointerException.class, () -> new ProviderBoundInput(
            AssemblyPhase.PRE_ASSEMBLY, "", "", null, "", List.of(), 0));
        assertThrows(NullPointerException.class, () -> new ProviderBoundInput(
            AssemblyPhase.PRE_ASSEMBLY, "", "", "u", null, List.of(), 0));
        assertThrows(NullPointerException.class, () -> new ProviderBoundInput(
            AssemblyPhase.PRE_ASSEMBLY, "", "", "u", "", null, 0));
        assertThrows(NullPointerException.class, () -> new ProviderBoundInput(
            null, "", "", "u", "", List.of(), 0));
        assertThrows(IllegalArgumentException.class, () -> new ProviderBoundInput(
            AssemblyPhase.PRE_ASSEMBLY, "", "", "u", "", List.of(), -1));
    }

    @Test
    void emptyInputIsExplicitlyRepresentable() {
        ProviderBoundInput empty = new ProviderBoundInput(AssemblyPhase.PRE_ASSEMBLY, "", "", "", "", List.of(), 0);

        assertNotNull(empty);
        assertEquals(0, empty.otherProviderBoundContent().size());
    }

    @Test
    void providerBoundInputNeverPrintsItsContent() {
        String secret = "TOP-SECRET-PAYLOAD";
        ProviderBoundInput input = new ProviderBoundInput(
            AssemblyPhase.POST_ASSEMBLY, secret, secret, secret, secret, List.of(secret), 3);

        assertFalse(input.toString().contains(secret));
    }

    // ------------------------------------------------------------------ token measurement

    @Test
    void measurementMustNameTokenizerProviderModelAndClass() {
        assertThrows(IllegalArgumentException.class,
            () -> new TokenMeasurement(" ", "1", "p", "m", 1, TokenBoundClass.EXACT_FOR_MODEL));
        assertThrows(IllegalArgumentException.class,
            () -> new TokenMeasurement("t", "", "p", "m", 1, TokenBoundClass.EXACT_FOR_MODEL));
        assertThrows(IllegalArgumentException.class,
            () -> new TokenMeasurement("t", "1", null, "m", 1, TokenBoundClass.EXACT_FOR_MODEL));
        assertThrows(IllegalArgumentException.class,
            () -> new TokenMeasurement("t", "1", "p", "m", -1, TokenBoundClass.EXACT_FOR_MODEL));
        assertThrows(NullPointerException.class,
            () -> new TokenMeasurement("t", "1", "p", "m", 1, null));
    }

    @Test
    void onlyCertifiedOrExactClassesAreDefensibleBounds() {
        assertTrue(TokenBoundClass.CERTIFIED_UPPER_BOUND.isDefensibleBound());
        assertTrue(TokenBoundClass.EXACT_FOR_MODEL.isDefensibleBound());
        assertFalse(TokenBoundClass.APPROXIMATE.isDefensibleBound());
    }

    @Test
    void productionDefaultTokenizerSourceResolvesNothing() {
        assertTrue(TokenizerSources.none().resolve("p", "m").isEmpty());
        assertTrue(TokenizerSources.none().resolve(null, null).isEmpty());
    }

    // ------------------------------------------------------------------ magnitude bounds (exponent hazards)

    @Test
    void extremeExponentsAndMagnitudesAreInvalidRatherThanAHazardForExactArithmetic() {
        for (String bad : new String[] {"1E999999999", "1e-999999999", "1E100", "1e-25", "0E-100",
                "123456789012345678901234567890", "1E2147483648"}) {
            assertEquals(PricingResolution.Status.INVALID, resolve(def(bad, "0.015", null, false)).status(), bad);
            ConversionSource source = new ConfiguredConversionSource(List.of(
                new CurrencyConversionDefinition("EUR", "USD", bad, "fx-1", "cfg")));
            assertEquals(ConversionResolution.Status.INVALID, source.resolve("EUR", "USD").status(), bad);
        }
    }

    @Test
    void theValueTypesThemselvesRejectUnboundedRatesSoAnyCustomSourceIsBoundToo() {
        java.math.BigDecimal huge = new java.math.BigDecimal("1E999999999");
        java.math.BigDecimal tiny = new java.math.BigDecimal("1E-999999999");
        for (java.math.BigDecimal bad : java.util.List.of(huge, tiny)) {
            org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> new ModelPricing(
                "p", "m", "pv-1", "USD", bad, java.math.BigDecimal.ONE, null, false, null, "cfg"));
            org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> new ModelPricing(
                "p", "m", "pv-1", "USD", java.math.BigDecimal.ONE, bad, null, false, null, "cfg"));
            org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> new ModelPricing(
                "p", "m", "pv-1", "USD", java.math.BigDecimal.ONE, java.math.BigDecimal.ONE, bad, true, null, "cfg"));
            org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> new CurrencyConversion("EUR", "USD", bad, "fx-1", "cfg"));
        }
    }

    // ------------------------------------------------------------------ cached-input rate (optional)

    private static PricingDefinition withCached(String cached) {
        return new PricingDefinition("p", "m", "pv-9", "USD", "0.003", "0.015", cached, null, false, null, "cfg-C");
    }

    @Test
    void aSuppliedCachedInputRateIsCarriedWithIdentityVersionCurrencyAndProvenance() {
        PricingResolution r = resolve(withCached("0.0003"));

        assertEquals(PricingResolution.Status.FOUND, r.status());
        ModelPricing p = r.pricing();
        assertEquals(0, new BigDecimal("0.0003").compareTo(p.cachedInputPricePer1k()));
        assertEquals("p", p.providerId());
        assertEquals("m", p.modelId());
        assertEquals("pv-9", p.pricingVersion());
        assertEquals("USD", p.currency());
        assertEquals("cfg-C", p.provenance());
        // the other rates are untouched by the new field
        assertEquals(0, new BigDecimal("0.003").compareTo(p.inputPricePer1k()));
        assertEquals(0, new BigDecimal("0.015").compareTo(p.outputPricePer1k()));
        assertNull(p.reasoningPricePer1k());
    }

    @Test
    void anOmittedCachedInputRateStaysAbsentAndIsNeverZero() {
        ModelPricing viaNull = resolve(withCached(null)).pricing();
        ModelPricing viaCompatibilityConstructor = resolve(def("0.003", "0.015", null, false)).pricing();

        assertNull(viaNull.cachedInputPricePer1k());
        assertNull(viaCompatibilityConstructor.cachedInputPricePer1k());
    }

    @Test
    void aValidCachedInputRateIncludingAnExplicitZeroIsAccepted() {
        for (String ok : new String[] {"0", "0.0003", "1e-3", "1E-24", "12345678901234567890.123456789"}) {
            assertEquals(PricingResolution.Status.FOUND, resolve(withCached(ok)).status(), ok);
        }
    }

    @Test
    void anInvalidOrNegativeCachedInputRateMakesThePricingInvalidNotZero() {
        for (String bad : new String[] {"-0.0003", "-1", "NaN", "Infinity", "-Infinity", "abc", "", "  "}) {
            PricingResolution r = resolve(withCached(bad));
            assertEquals(PricingResolution.Status.INVALID, r.status(), "'" + bad + "'");
            assertNull(r.pricing(), "'" + bad + "'");
        }
    }

    @Test
    void theCachedInputRateIsBoundByTheSameMagnitudeAndPrecisionLimits() {
        for (String bad : new String[] {"1E999999999", "1e-999999999", "1E100", "1e-25",
                "123456789012345678901234567890", "1E2147483648"}) {
            assertEquals(PricingResolution.Status.INVALID, resolve(withCached(bad)).status(), bad);
        }
        for (BigDecimal bad : List.of(new BigDecimal("1E999999999"), new BigDecimal("1E-999999999"), new BigDecimal("-0.1"))) {
            assertThrows(IllegalArgumentException.class, () -> new ModelPricing(
                "p", "m", "pv-1", "USD", BigDecimal.ONE, BigDecimal.ONE, bad, null, false, null, "cfg"));
        }
    }

    @Test
    void ordinaryExponentNotationWithinTheBoundsIsStillAccepted() {
        for (String ok : new String[] {"1e3", "1E-3", "1E-24", "0.003", "12345678901234567890.123456789", "0"}) {
            assertEquals(PricingResolution.Status.FOUND, resolve(def(ok, "0.015", null, false)).status(), ok);
        }
    }

}
