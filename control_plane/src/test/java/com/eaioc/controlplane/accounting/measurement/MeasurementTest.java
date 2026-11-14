package com.eaioc.controlplane.accounting.measurement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eaioc.controlplane.accounting.measurement.Measurement.Provenance;
import com.eaioc.controlplane.accounting.measurement.MeasurementAttempt.Outcome;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * {@code REM-P0.1.B-03} acceptance: "Every value in the record carries provenance; an unmeasured value
 * is represented as unmeasured, never as zero" (decision Q10, root {@code CLAUDE.md} rule 5), plus the
 * Architect pre-flight conditions on DERIVED integrity, units and bounds.
 */
class MeasurementTest {

    // ------------------------------------------------------------------ never zero (Q10)

    @Test
    void notMeasured_holdsNoValueAtAll_neverZero() {
        Measurement m = Measurement.notMeasured("tokens");

        assertThat(m.provenance()).isEqualTo(Provenance.NOT_MEASURED);
        assertThat(m.value()).isNull();
        assertThat(m.hasValue()).isFalse();
        assertThat(m.derivedFrom()).isEmpty();
    }

    @Test
    void notMeasured_cannotBeBuiltWithAZeroOrAnyOtherValue() {
        assertThatThrownBy(() -> new Measurement(Provenance.NOT_MEASURED, BigDecimal.ZERO, "tokens", List.of()))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("never zero");
        assertThatThrownBy(() -> new Measurement(Provenance.NOT_MEASURED, BigDecimal.ONE, "tokens", List.of()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aMeasuredZero_isLegitimate_andDistinctFromNotMeasured() {
        Measurement measuredZero = Measurement.measured(BigDecimal.ZERO, "tokens");

        assertThat(measuredZero.hasValue()).isTrue();
        assertThat(measuredZero.value()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(measuredZero).isNotEqualTo(Measurement.notMeasured("tokens"));
        assertThat(measuredZero.provenance()).isEqualTo(Provenance.DIRECTLY_MEASURED);
    }

    @Test
    void everyProvenanceOtherThanNotMeasured_requiresAValue() {
        for (Provenance p : new Provenance[] {Provenance.DIRECTLY_MEASURED, Provenance.ESTIMATED}) {
            assertThatThrownBy(() -> new Measurement(p, null, "tokens", List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("NOT_MEASURED");
        }
        assertThatThrownBy(() -> new Measurement(Provenance.DERIVED, null, "tokens", List.of("a")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void thereIsNoFactoryThatFabricatesAZeroOrDefaultMeasurement() {
        List<String> factoryNames = new ArrayList<>();
        for (var method : Measurement.class.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isPublic(method.getModifiers())
                    && java.lang.reflect.Modifier.isStatic(method.getModifiers())) {
                factoryNames.add(method.getName());
            }
        }
        assertThat(factoryNames).containsExactlyInAnyOrder("measured", "derived", "estimated", "notMeasured");
    }

    // ------------------------------------------------------------------ provenance classes and values

    @Test
    void provenanceClassesAreExactlyTheFourOfTheRow() {
        assertThat(Provenance.values()).containsExactly(
            Provenance.DIRECTLY_MEASURED, Provenance.DERIVED, Provenance.ESTIMATED, Provenance.NOT_MEASURED);
    }

    @Test
    void derived_requiresNamedInputs_andNoOtherProvenanceMayNameThem() {
        assertThatThrownBy(() -> Measurement.derived(BigDecimal.TEN, "USD", List.of()))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("derived from");
        assertThatThrownBy(() -> new Measurement(Provenance.DIRECTLY_MEASURED, BigDecimal.TEN, "USD", List.of("x")))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Measurement(Provenance.ESTIMATED, BigDecimal.TEN, "USD", List.of("x")))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Measurement(Provenance.NOT_MEASURED, null, "USD", List.of("x")))
            .isInstanceOf(IllegalArgumentException.class);
        assertThat(Measurement.derived(BigDecimal.TEN, "USD", List.of("input_tokens", "rate")).derivedFrom())
            .containsExactly("input_tokens", "rate");
    }

    @Test
    void derivedFrom_rejectsDuplicates_blankNames_andTooManyInputs() {
        assertThatThrownBy(() -> Measurement.derived(BigDecimal.TEN, "USD", List.of("a", "a")))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Measurement.derived(BigDecimal.TEN, "USD", List.of(" ")))
            .isInstanceOf(IllegalArgumentException.class);
        List<String> seventeen = new ArrayList<>();
        for (int i = 0; i < 17; i++) {
            seventeen.add("input-" + i);
        }
        assertThatThrownBy(() -> Measurement.derived(BigDecimal.TEN, "USD", seventeen))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void derivedFrom_isDefensivelyCopied() {
        List<String> inputs = new ArrayList<>(List.of("a", "b"));
        Measurement m = Measurement.derived(BigDecimal.TEN, "USD", inputs);

        inputs.add("c");

        assertThat(m.derivedFrom()).containsExactly("a", "b");
        assertThatThrownBy(() -> m.derivedFrom().add("z")).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void negativeValues_areNotValidObservations() {
        assertThatThrownBy(() -> Measurement.measured(new BigDecimal("-1"), "tokens"))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Measurement.estimated(new BigDecimal("-0.0001"), "USD"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void decimalMagnitudeAndPrecision_areBounded_soExactArithmeticCannotBeAHazard() {
        for (String bad : new String[] {"1E999999999", "1E-999999999", "1E100", "1E-25", "123456789012345678901234567890"}) {
            assertThatThrownBy(() -> Measurement.measured(new BigDecimal(bad), "USD"))
                .as(bad)
                .isInstanceOf(IllegalArgumentException.class);
        }
        for (String ok : new String[] {"0", "123456789012345678901234", "0.000000000000000000000001", "12.5"}) {
            assertThat(Measurement.measured(new BigDecimal(ok), "USD").value()).isEqualByComparingTo(new BigDecimal(ok));
        }
    }

    @Test
    void unit_isRequiredAndHygienic() {
        assertThatThrownBy(() -> Measurement.measured(BigDecimal.ONE, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Measurement.measured(BigDecimal.ONE, " ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Measurement.measured(BigDecimal.ONE, " tokens")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Measurement.measured(BigDecimal.ONE, "to\nkens")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Measurement.measured(BigDecimal.ONE, "x".repeat(33))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Measurement.notMeasured(null)).isInstanceOf(IllegalArgumentException.class);
        assertThat(Measurement.measured(BigDecimal.ONE, "x".repeat(32)).unit()).hasSize(32);
    }

    // ------------------------------------------------------------------ attempt: shape, names, immutability

    @Test
    void attempt_requiresAPositiveNumberAndAnOutcome() {
        assertThatThrownBy(() -> new MeasurementAttempt(0, Outcome.SUCCEEDED, Map.of()))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new MeasurementAttempt(-1, Outcome.SUCCEEDED, Map.of()))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new MeasurementAttempt(1, null, Map.of())).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new MeasurementAttempt(1, Outcome.FAILED, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void anAttemptMayLegitimatelyHoldNoMeasurements_nothingIsDefaultedIn() {
        MeasurementAttempt failed = new MeasurementAttempt(1, Outcome.FAILED, Map.of());

        assertThat(failed.measurements()).isEmpty();
    }

    @Test
    void measurementNames_areTrimmedNonBlankBoundedAndFreeOfControlCharacters() {
        Measurement m = Measurement.measured(BigDecimal.ONE, "tokens");
        for (String bad : new String[] {"", " ", " leading", "trailing ", "a\nb", "a\tb", "x".repeat(129)}) {
            assertThatThrownBy(() -> new MeasurementAttempt(1, Outcome.SUCCEEDED, Map.of(bad, m)))
                .as("'%s'", bad)
                .isInstanceOf(IllegalArgumentException.class);
        }
        assertThat(new MeasurementAttempt(1, Outcome.SUCCEEDED, Map.of("x".repeat(128), m)).measurements()).hasSize(1);
    }

    @Test
    void anAttempt_holdsAtMost64Measurements() {
        Map<String, Measurement> sixtyFour = new HashMap<>();
        Map<String, Measurement> sixtyFive = new HashMap<>();
        for (int i = 0; i < 65; i++) {
            Measurement m = Measurement.measured(BigDecimal.valueOf(i), "tokens");
            if (i < 64) {
                sixtyFour.put("m" + i, m);
            }
            sixtyFive.put("m" + i, m);
        }

        assertThat(new MeasurementAttempt(1, Outcome.SUCCEEDED, sixtyFour).measurements()).hasSize(64);
        assertThatThrownBy(() -> new MeasurementAttempt(1, Outcome.SUCCEEDED, sixtyFive))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void attemptMeasurements_areImmutable_andACallersLaterMutationCannotAlterTheAttempt() {
        Map<String, Measurement> callers = new HashMap<>();
        callers.put("input_tokens", Measurement.measured(BigDecimal.valueOf(10), "tokens"));
        MeasurementAttempt attempt = new MeasurementAttempt(1, Outcome.SUCCEEDED, callers);

        callers.put("output_tokens", Measurement.measured(BigDecimal.valueOf(20), "tokens"));
        callers.remove("input_tokens");

        assertThat(attempt.measurements()).containsOnlyKeys("input_tokens");
        assertThatThrownBy(() -> attempt.measurements().put("x", Measurement.notMeasured("tokens")))
            .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void aCallersMapIsReadOnce_soAConcurrentMutationCannotBypassValidation() {
        // A map whose view changes after its first two reads: the first two views are valid and a
        // LATER view holds a name that validation must reject. A constructor that validated the caller's
        // map and only then copied it would pass validation on the early views and store the later,
        // invalid view. The attempt copies the caller's map first (one read) and validates the copy, so
        // only the valid view can ever be stored.
        Map<String, Measurement> unstable = new java.util.AbstractMap<>() {
            private int reads;

            @Override
            public java.util.Set<Map.Entry<String, Measurement>> entrySet() {
                reads++;
                Map<String, Measurement> view = reads <= 2
                    ? Map.of("input_tokens", Measurement.measured(BigDecimal.ONE, "tokens"))
                    : Map.of("bad\nname", Measurement.measured(BigDecimal.ONE, "tokens"));
                return view.entrySet();
            }
        };

        MeasurementAttempt attempt = new MeasurementAttempt(1, Outcome.SUCCEEDED, unstable);

        assertThat(attempt.measurements()).containsOnlyKeys("input_tokens");
    }

    @Test
    void aNullMeasurementValue_isRejected() {
        Map<String, Measurement> withNull = new HashMap<>();
        withNull.put("input_tokens", null);

        assertThatThrownBy(() -> new MeasurementAttempt(1, Outcome.SUCCEEDED, withNull))
            .isInstanceOf(NullPointerException.class);
    }

    // ------------------------------------------------------------------ DERIVED integrity (Architect C3)

    @Test
    void derived_cannotBeDerivedFromItself() {
        Map<String, Measurement> m = Map.of("cost", Measurement.derived(BigDecimal.TEN, "USD", List.of("cost")));

        assertThatThrownBy(() -> new MeasurementAttempt(1, Outcome.SUCCEEDED, m))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("itself");
    }

    @Test
    void derived_cannotBeDerivedFromANotMeasuredInputOfTheSameAttempt() {
        Map<String, Measurement> m = Map.of(
            "input_tokens", Measurement.notMeasured("tokens"),
            "cost", Measurement.derived(BigDecimal.TEN, "USD", List.of("input_tokens")));

        assertThatThrownBy(() -> new MeasurementAttempt(1, Outcome.SUCCEEDED, m))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("NOT_MEASURED");
    }

    @Test
    void derived_cannotLaunderAnEstimatedInputIntoADerivedValue() {
        Map<String, Measurement> m = Map.of(
            "input_tokens", Measurement.estimated(BigDecimal.valueOf(100), "tokens"),
            "cost", Measurement.derived(BigDecimal.TEN, "USD", List.of("input_tokens")));

        assertThatThrownBy(() -> new MeasurementAttempt(1, Outcome.SUCCEEDED, m))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("ESTIMATED");
    }

    @Test
    void anEstimateDerivedFromAnEstimate_isRecordedAsEstimated_whichIsAccepted() {
        Map<String, Measurement> m = Map.of(
            "input_tokens", Measurement.estimated(BigDecimal.valueOf(100), "tokens"),
            "cost", Measurement.estimated(BigDecimal.TEN, "USD"));

        assertThat(new MeasurementAttempt(1, Outcome.SUCCEEDED, m).measurements()).hasSize(2);
    }

    @Test
    void derived_fromADirectlyMeasuredSibling_orFromAnInputHeldOutsideTheAttempt_isAccepted() {
        Map<String, Measurement> m = Map.of(
            "input_tokens", Measurement.measured(BigDecimal.valueOf(100), "tokens"),
            "cost", Measurement.derived(BigDecimal.TEN, "USD", List.of("input_tokens", "provider_usage_report")));

        assertThat(new MeasurementAttempt(1, Outcome.SUCCEEDED, m).measurements().get("cost").provenance())
            .isEqualTo(Provenance.DERIVED);
    }
}
