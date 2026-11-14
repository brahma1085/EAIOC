package com.eaioc.controlplane.accounting.measurement;

import java.util.Map;
import java.util.Objects;

/**
 * One provider attempt inside the one logical execution ({@code REM-P0.1.B-03} Deliverable (3)): its
 * number, its outcome and the {@link Measurement}s observed for that attempt, each with provenance.
 *
 * <p>{@link Outcome} is a flat two-valued label, not a lifecycle state machine: nothing interprets it,
 * orders attempts by it or derives an execution-level status or "final" flag from it. Attempts are
 * numbered {@code 1..N} by {@link ExecutionMeasurementStore}.
 *
 * <p><b>DERIVED integrity</b> (so provenance cannot be laundered): where a {@code DERIVED}
 * measurement names an input that is also a measurement of <em>this same attempt</em>, that input
 * must not be the measurement itself, must not be {@code NOT_MEASURED}, and must not be
 * {@code ESTIMATED} (a value computed from an estimate is an estimate and must be recorded as
 * {@code ESTIMATED}, never relabelled {@code DERIVED}). A named input that is not a measurement of
 * this attempt (for example raw provider usage held elsewhere) is allowed: derivation may name
 * inputs outside the record.
 *
 * <p>Names are bounded (see {@link MeasurementNames}); at most {@value #MAX_MEASUREMENTS} measurements
 * are held per attempt. The returned map is immutable.
 */
public record MeasurementAttempt(int attemptNumber, Outcome outcome, Map<String, Measurement> measurements) {

    /** Whether the provider attempt succeeded or failed. */
    public enum Outcome {
        SUCCEEDED,
        FAILED
    }

    static final int MAX_MEASUREMENTS = 64;

    public MeasurementAttempt {
        if (attemptNumber < 1) {
            throw new IllegalArgumentException("attemptNumber must be at least 1");
        }
        Objects.requireNonNull(outcome, "outcome must not be null");
        Objects.requireNonNull(measurements, "measurements must not be null");
        // Copy FIRST: the caller's map is read exactly once (Map.copyOf rejects a null key or value),
        // and every check below runs on the immutable copy, so a caller that mutates its own map
        // concurrently cannot smuggle an unvalidated name or value past validation.
        measurements = Map.copyOf(measurements);
        if (measurements.size() > MAX_MEASUREMENTS) {
            throw new IllegalArgumentException("at most " + MAX_MEASUREMENTS + " measurements per attempt");
        }
        for (Map.Entry<String, Measurement> e : measurements.entrySet()) {
            MeasurementNames.requireName(e.getKey(), "measurement name", MeasurementNames.MAX_NAME_LENGTH);
        }

        for (Map.Entry<String, Measurement> e : measurements.entrySet()) {
            Measurement m = e.getValue();
            if (m.provenance() != Measurement.Provenance.DERIVED) {
                continue;
            }
            for (String input : m.derivedFrom()) {
                if (input.equals(e.getKey())) {
                    throw new IllegalArgumentException("a measurement must not be derived from itself: " + input);
                }
                Measurement source = measurements.get(input);
                if (source == null) {
                    continue; // derivation may name inputs held outside this attempt's measurements
                }
                if (source.provenance() == Measurement.Provenance.NOT_MEASURED) {
                    throw new IllegalArgumentException(
                        "a DERIVED measurement must not be derived from a NOT_MEASURED input: " + input);
                }
                if (source.provenance() == Measurement.Provenance.ESTIMATED) {
                    throw new IllegalArgumentException(
                        "a value derived from an ESTIMATED input must itself be recorded as ESTIMATED: " + input);
                }
            }
        }
    }
}
