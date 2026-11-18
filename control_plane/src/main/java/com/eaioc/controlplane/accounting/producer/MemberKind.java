package com.eaioc.controlplane.accounting.producer;

/** The value kind of a ledger member; drives unit naming and validation of caller evidence. */
enum MemberKind {

    /** Non-negative integer token count. */
    TOKENS("tokens"),
    /** Non-negative integer event/step count (HD-1). */
    COUNT("count"),
    /** Non-negative monetary amount in the entry's currency. */
    MONEY("money"),
    /** A percentage with no currency. */
    PERCENT("percent"),
    /** A score in {@code [0.0, 1.0]}. */
    SCORE("score"),
    /** Non-negative integer milliseconds. */
    MILLIS("ms"),
    /** A boolean outcome, recorded as 1 (true) or 0 (false) with unit {@code boolean}. */
    FLAG("boolean"),
    /** A provider-neutral string label; never held in the numeric measurement record. */
    LABEL("label");

    private final String unit;

    MemberKind(String unit) {
        this.unit = unit;
    }

    String unit() {
        return unit;
    }

    boolean integral() {
        return this == TOKENS || this == COUNT || this == MILLIS || this == FLAG;
    }
}
