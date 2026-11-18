package com.eaioc.controlplane.accounting.producer;

/**
 * The five source classes of the committed field-source matrix ({@code REM-P0.1.B-04} Deliverable (3),
 * {@code docs/execution-plan.md} §18.14.9). Every ledger member is assigned <b>exactly one</b>.
 *
 * <p>The class describes what the member's source can honestly be in this producer; it is not a
 * per-request outcome (the per-request outcome is the provenance in the measurement record). It never
 * claims an applicability semantic the contract does not authorize: the only contract-authorized
 * null/unavailable states are {@code model.reasoning_tokens} and {@code cost.tool} ({@code interfaces.md}
 * §28.1, HD-4).
 */
enum FieldSourceClass {

    /** Observed directly from a trustworthy source (for example a provider-reported usage member). */
    DIRECTLY_MEASURED,

    /** Computed from named, trustworthy, themselves-evidenced inputs. */
    DERIVED,

    /** No source exists in the P0 tree yet (the producing stage or layer is not built). */
    NOT_YET_MEASURED,

    /** Inapplicable, and only because the contract explicitly authorizes it (HD-4's two nullable members). */
    INAPPLICABLE_CONTRACT_AUTHORIZED,

    /** Needs a future source or a human decision that the corpus does not supply. */
    REQUIRES_FUTURE_SOURCE_OR_DECISION
}
