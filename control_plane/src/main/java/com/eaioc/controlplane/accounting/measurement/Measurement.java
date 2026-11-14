package com.eaioc.controlplane.accounting.measurement;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * One value observed or computed for one provider attempt of one logical execution, with its
 * <b>provenance class</b> ({@code REM-P0.1.B-03} Deliverable (3), decision Q10).
 *
 * <p><b>Honesty invariants, enforced at construction</b> (root {@code CLAUDE.md} rule 5):
 * <ul>
 *   <li>{@link Provenance#NOT_MEASURED} holds <em>no value at all</em> ({@code value()} is
 *       {@code null}) — never zero, never a placeholder, never a default. A <em>measured</em> zero is
 *       a different thing: it is a {@code DIRECTLY_MEASURED} value of {@code 0} and is legitimate.</li>
 *   <li>Every other provenance requires a value; {@link Provenance#DERIVED} additionally names the
 *       inputs it was derived from ({@code derivedFrom}, non-empty); the other provenances name none.</li>
 *   <li>Every measurement carries a {@code unit} (for example {@code tokens}, {@code USD},
 *       {@code ms}), so a count and an amount are never confused; it is documentation of the
 *       quantity, not a currency decision (no currency is assumed anywhere in this unit).</li>
 * </ul>
 * Observed quantities are non-negative (a unit-local restriction: a negative token count, cost or
 * latency is not a valid observation), and the decimal magnitude/precision is bounded (24 integer
 * digits, scale 24 — the same exact-arithmetic hazard bound used by {@code REM-P0.4.B-01}).
 *
 * <p>This type is <b>non-canonical</b>: it is not a ledger field, adds none, and maps to none of the
 * 58 canonical fields (that mapping is {@code REM-P0.1.B-04}). {@code NOT_MEASURED} is not a
 * "not applicable" semantic and must not be presented as one ({@code SOURCE-GAP-EXECPLAN-12} stays
 * open).
 */
public record Measurement(Provenance provenance, BigDecimal value, String unit, List<String> derivedFrom) {

    /** The four provenance classes named by {@code docs/execution-plan.md} §18.14.9 Deliverable (3). */
    public enum Provenance {
        /** Observed directly (for example usage reported for an attempt). */
        DIRECTLY_MEASURED,
        /** Computed from named inputs that were themselves measured. */
        DERIVED,
        /** An estimate; never to be presented as, or mixed into, a measured actual. */
        ESTIMATED,
        /** Not measured. Holds no value; never zero. */
        NOT_MEASURED
    }

    static final int MAX_INTEGER_DIGITS = 24;
    static final int MAX_SCALE = 24;
    static final int MAX_DERIVED_FROM = 16;

    public Measurement {
        Objects.requireNonNull(provenance, "provenance must not be null");
        unit = MeasurementNames.requireName(unit, "unit", MeasurementNames.MAX_UNIT_LENGTH);
        derivedFrom = derivedFrom == null ? List.of() : List.copyOf(derivedFrom);

        if (provenance == Provenance.NOT_MEASURED) {
            if (value != null) {
                throw new IllegalArgumentException("a NOT_MEASURED measurement must hold no value (never zero)");
            }
            if (!derivedFrom.isEmpty()) {
                throw new IllegalArgumentException("a NOT_MEASURED measurement must not name derivedFrom inputs");
            }
        } else {
            requireValueAndInputs(provenance, value, derivedFrom);
        }
    }

    private static void requireValueAndInputs(Provenance provenance, BigDecimal value, List<String> derivedFrom) {
        if (value == null) {
            throw new IllegalArgumentException(provenance + " requires a value; use NOT_MEASURED for an unmeasured value");
        }
        if (value.signum() < 0) {
            throw new IllegalArgumentException("an observed quantity must not be negative");
        }
        if (value.scale() > MAX_SCALE || (long) value.precision() - value.scale() > MAX_INTEGER_DIGITS) {
            throw new IllegalArgumentException("value is outside the supported magnitude and precision bounds");
        }
        if (provenance == Provenance.DERIVED) {
            if (derivedFrom.isEmpty()) {
                throw new IllegalArgumentException("a DERIVED measurement must name the inputs it was derived from");
            }
            if (derivedFrom.size() > MAX_DERIVED_FROM) {
                throw new IllegalArgumentException("derivedFrom names at most " + MAX_DERIVED_FROM + " inputs");
            }
            Set<String> seen = new HashSet<>();
            for (String input : derivedFrom) {
                MeasurementNames.requireName(input, "derivedFrom input name", MeasurementNames.MAX_NAME_LENGTH);
                if (!seen.add(input)) {
                    throw new IllegalArgumentException("derivedFrom names an input more than once");
                }
            }
        } else if (!derivedFrom.isEmpty()) {
            throw new IllegalArgumentException(provenance + " must not name derivedFrom inputs");
        }
    }

    /** A directly measured value (a measured zero is legitimate). */
    public static Measurement measured(BigDecimal value, String unit) {
        return new Measurement(Provenance.DIRECTLY_MEASURED, value, unit, List.of());
    }

    /** A value computed from the named inputs. */
    public static Measurement derived(BigDecimal value, String unit, List<String> derivedFrom) {
        return new Measurement(Provenance.DERIVED, value, unit, derivedFrom);
    }

    /** An estimate; never an actual. */
    public static Measurement estimated(BigDecimal value, String unit) {
        return new Measurement(Provenance.ESTIMATED, value, unit, List.of());
    }

    /** An unmeasured value: no value, never zero. */
    public static Measurement notMeasured(String unit) {
        return new Measurement(Provenance.NOT_MEASURED, null, unit, List.of());
    }

    /** {@code true} when this measurement holds a value (anything other than {@code NOT_MEASURED}). */
    public boolean hasValue() {
        return provenance != Provenance.NOT_MEASURED;
    }
}
