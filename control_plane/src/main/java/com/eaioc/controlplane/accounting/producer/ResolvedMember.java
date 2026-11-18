package com.eaioc.controlplane.accounting.producer;

import com.eaioc.controlplane.accounting.measurement.Measurement.Provenance;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * What the producer resolved for one {@link LedgerMember} of one execution: a provenance and either a
 * number or a label (never both), with the short fixed names a derived value came from and a short note
 * stating why a member is not measured. Nothing here is zero-assumed: a not-measured member holds
 * <b>no value</b>.
 *
 * <p>{@code derivedFrom} entries are short fixed tokens such as {@code usage.input_tokens} or
 * {@code pricing.input_rate}, never an unbounded string such as a pricing version (Architect condition 6).
 */
record ResolvedMember(Provenance provenance, BigDecimal number, String label, List<String> derivedFrom, String note) {

    ResolvedMember {
        Objects.requireNonNull(provenance, "provenance");
        Objects.requireNonNull(note, "note");
        derivedFrom = derivedFrom == null ? List.of() : List.copyOf(derivedFrom);
        boolean valueless = provenance == Provenance.NOT_MEASURED;
        if (valueless && (number != null || label != null)) {
            throw new IllegalArgumentException("a not-measured member holds no value (never zero)");
        }
        if (!valueless && (number == null) == (label == null)) {
            throw new IllegalArgumentException("a measured member holds exactly one of a number or a label");
        }
        if (provenance == Provenance.DERIVED && derivedFrom.isEmpty()) {
            throw new IllegalArgumentException("a derived member names its inputs");
        }
    }

    static ResolvedMember measured(BigDecimal number) {
        return new ResolvedMember(Provenance.DIRECTLY_MEASURED, number, null, List.of(), "measured");
    }

    static ResolvedMember measured(long number) {
        return measured(BigDecimal.valueOf(number));
    }

    static ResolvedMember measuredLabel(String label) {
        return new ResolvedMember(Provenance.DIRECTLY_MEASURED, null, label, List.of(), "measured");
    }

    static ResolvedMember derived(BigDecimal number, List<String> inputs) {
        return new ResolvedMember(Provenance.DERIVED, number, null, inputs, "derived");
    }

    static ResolvedMember estimated(long number) {
        return new ResolvedMember(Provenance.ESTIMATED, BigDecimal.valueOf(number), null, List.of(), "estimate");
    }

    static ResolvedMember notMeasured(String why) {
        return new ResolvedMember(Provenance.NOT_MEASURED, null, null, List.of(), why);
    }

    /** Trustworthy evidence: directly measured or derived. An estimate or a not-measured member is not. */
    boolean evidenced() {
        return provenance == Provenance.DIRECTLY_MEASURED || provenance == Provenance.DERIVED;
    }
}
