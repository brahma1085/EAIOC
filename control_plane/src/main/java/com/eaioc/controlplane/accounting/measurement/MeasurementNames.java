package com.eaioc.controlplane.accounting.measurement;

/**
 * Mechanical hygiene for the caller-chosen names and units used by the measurement record: trimmed,
 * non-blank, bounded length, no ISO control characters. This keeps names safe to display and compare;
 * it is not a log-sanitization mechanism (no name or unit is logged by this package). Names are
 * deliberately <em>not</em> a fixed vocabulary — fixing one would pre-empt the mapping into the 58 canonical ledger fields, which belongs to
 * {@code REM-P0.1.B-04}.
 */
final class MeasurementNames {

    static final int MAX_NAME_LENGTH = 128;
    static final int MAX_UNIT_LENGTH = 32;

    private MeasurementNames() {
    }

    static String requireName(String value, String what, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(what + " must be non-blank");
        }
        if (!value.equals(value.strip())) {
            throw new IllegalArgumentException(what + " must not have leading or trailing whitespace");
        }
        if (value.length() > maxLength) {
            throw new IllegalArgumentException(what + " must be at most " + maxLength + " characters");
        }
        for (int i = 0; i < value.length(); i++) {
            if (Character.isISOControl(value.charAt(i))) {
                throw new IllegalArgumentException(what + " must not contain control characters");
            }
        }
        return value;
    }
}
