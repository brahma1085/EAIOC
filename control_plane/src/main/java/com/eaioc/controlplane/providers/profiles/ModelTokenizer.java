package com.eaioc.controlplane.providers.profiles;

/**
 * Measures the provider-bound input for one provider/model (plan §18.14.9, deliverable 3).
 *
 * <p>No production implementation exists in this unit: no provider/model tokenizer source is
 * approved (Request B of {@code PreExecutionBudgetGate.md}), so production resolution returns
 * nothing and a hard-constrained request fails closed. Implementations belong to whichever unit the
 * human approves for that source; this interface only fixes what such a source must report.
 */
public interface ModelTokenizer {

    /**
     * Measures the complete provider-bound input, including the envelope overhead the tokenizer
     * class declares. The returned measurement must name this provider and model.
     */
    TokenMeasurement measure(ProviderBoundInput input);
}
