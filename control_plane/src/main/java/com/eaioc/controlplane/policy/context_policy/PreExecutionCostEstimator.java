package com.eaioc.controlplane.policy.context_policy;

import com.eaioc.controlplane.providers.profiles.ConversionResolution;
import com.eaioc.controlplane.providers.profiles.ConversionSource;
import com.eaioc.controlplane.providers.profiles.CurrencyConversion;
import com.eaioc.controlplane.providers.profiles.ModelPricing;
import com.eaioc.controlplane.providers.profiles.ModelTokenizer;
import com.eaioc.controlplane.providers.profiles.PricingResolution;
import com.eaioc.controlplane.providers.profiles.PricingSource;
import com.eaioc.controlplane.providers.profiles.ProviderBoundInput;
import com.eaioc.controlplane.providers.profiles.TokenMeasurement;
import com.eaioc.controlplane.providers.profiles.TokenizerSource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Computes a worst-case, pre-execution {@link CostEstimate} (REM-P0.4.B-01, plan §18.14.9; Q1–Q5,
 * Q11 interface). It needs no ledger entry: a first request is estimated from the provider-bound
 * input, a model-appropriate token measurement, the resolved output cap, the reasoning allowance
 * and a configured, versioned price.
 *
 * <p>Worst case = input tokens × input rate + resolved output cap × output rate + reasoning
 * allowance × reasoning rate (each per 1,000 tokens), in exact {@link BigDecimal} arithmetic with no
 * rounding, then converted to USD (the canonical comparison currency) only through an explicitly
 * configured, versioned conversion.
 *
 * <p>Nothing here guesses, and nothing here throws on a faulty collaborator. A missing, invalid or
 * ambiguous price, a missing tokenizer, a tokenizer or any source that fails (including by returning
 * {@code null} or throwing), a measurement for another provider/model, an unresolved output cap and
 * an unresolved reasoning allowance each leave the figure unestablished with the reason recorded;
 * none is treated as zero. An approximate token count yields at most an {@code ADVISORY} figure.
 *
 * <p>This class reads no ledger, invokes no provider and holds no provider type.
 */
public final class PreExecutionCostEstimator {

    static final String USD = "USD";

    private final PricingSource pricingSource;
    private final ConversionSource conversionSource;
    private final TokenizerSource tokenizerSource;

    public PreExecutionCostEstimator(
            PricingSource pricingSource, ConversionSource conversionSource, TokenizerSource tokenizerSource) {
        this.pricingSource = Objects.requireNonNull(pricingSource, "pricingSource");
        this.conversionSource = Objects.requireNonNull(conversionSource, "conversionSource");
        this.tokenizerSource = Objects.requireNonNull(tokenizerSource, "tokenizerSource");
    }

    /**
     * @param requestMaxOutputTokens    request output limit, or {@code null}; a value below one is invalid
     * @param policyMaxOutputTokens     policy output limit, or {@code null}; a value below one is invalid
     * @param requestMaxReasoningTokens request reasoning allowance, or {@code null}
     */
    public CostEstimate estimate(
            String providerId,
            String modelId,
            ProviderBoundInput input,
            Integer requestMaxOutputTokens,
            Integer policyMaxOutputTokens,
            Integer requestMaxReasoningTokens) {
        Objects.requireNonNull(providerId, "providerId");
        Objects.requireNonNull(modelId, "modelId");
        Objects.requireNonNull(input, "input");

        List<CostEstimate.Reason> reasons = new ArrayList<>();

        // ---- pricing -------------------------------------------------------------------------
        ModelPricing pricing = null;
        PricingResolution pricingResolution = safePricing(providerId, modelId);
        if (pricingResolution == null) {
            reasons.add(CostEstimate.Reason.PRICING_INVALID);
        } else {
            switch (pricingResolution.status()) {
                case FOUND -> {
                    ModelPricing found = pricingResolution.pricing();
                    // Defense in depth: a source must return the price of the model asked for.
                    if (found != null && providerId.equals(found.providerId()) && modelId.equals(found.modelId())) {
                        pricing = found;
                    } else {
                        reasons.add(CostEstimate.Reason.PRICING_INVALID);
                    }
                }
                case NOT_FOUND -> reasons.add(CostEstimate.Reason.PRICING_NOT_FOUND);
                case INVALID -> reasons.add(CostEstimate.Reason.PRICING_INVALID);
                case AMBIGUOUS -> reasons.add(CostEstimate.Reason.PRICING_AMBIGUOUS);
            }
        }

        // ---- input tokens --------------------------------------------------------------------
        TokenMeasurement measurement = null;
        Long inputTokens = null;
        Optional<ModelTokenizer> tokenizer = safeTokenizer(providerId, modelId);
        if (tokenizer == null) {
            reasons.add(CostEstimate.Reason.TOKENIZER_FAILED);
        } else if (tokenizer.isEmpty()) {
            reasons.add(CostEstimate.Reason.TOKENIZER_UNRESOLVED);
        } else {
            TokenMeasurement measured = null;
            try {
                measured = tokenizer.get().measure(input);
            } catch (RuntimeException tokenizerFailure) {
                // fall through: measured stays null
            }
            if (measured == null
                    || !providerId.equals(measured.providerId())
                    || !modelId.equals(measured.modelId())) {
                reasons.add(CostEstimate.Reason.TOKENIZER_FAILED);
            } else {
                try {
                    inputTokens = Math.addExact(measured.tokenCount(), input.assemblyOverheadTokens());
                    measurement = measured;
                    if (!measured.boundClass().isDefensibleBound()) {
                        reasons.add(CostEstimate.Reason.TOKEN_BOUND_NOT_DEFENSIBLE);
                    }
                } catch (ArithmeticException overflow) {
                    reasons.add(CostEstimate.Reason.INPUT_TOKEN_OVERFLOW);
                }
            }
        }

        // ---- effective output cap: minimum of the valid applicable limits --------------------
        // A supplied limit below one is invalid and is never ignored (ignoring it would loosen the
        // constraint): the cap is then unresolved.
        boolean invalidLimit = isInvalidLimit(requestMaxOutputTokens) || isInvalidLimit(policyMaxOutputTokens);
        Long outputCap = null;
        if (!invalidLimit) {
            outputCap = minOf(outputCap, requestMaxOutputTokens);
            outputCap = minOf(outputCap, policyMaxOutputTokens);
            if (pricing != null) {
                outputCap = minOf(outputCap, pricing.outputLimitTokens());
            }
        }
        if (outputCap == null) {
            reasons.add(CostEstimate.Reason.OUTPUT_CAP_UNRESOLVED);
        }

        // ---- reasoning allowance ------------------------------------------------------------
        Long reasoningAllowance = null;
        if (pricing != null) {
            if (!pricing.reasoningApplicable()) {
                reasoningAllowance = 0L; // neither the controls flag nor a reasoning rate: none by definition
            } else if (requestMaxReasoningTokens != null && requestMaxReasoningTokens >= 0) {
                reasoningAllowance = requestMaxReasoningTokens.longValue();
            } else {
                reasons.add(CostEstimate.Reason.REASONING_ALLOWANCE_UNRESOLVED);
            }
        }

        // ---- conversion to USD --------------------------------------------------------------
        CurrencyConversion conversion = null;
        boolean conversionOk = false;
        if (pricing != null) {
            if (USD.equals(pricing.currency())) {
                conversionOk = true;
            } else {
                ConversionResolution resolution = safeConversion(pricing.currency());
                CurrencyConversion candidate = resolution != null
                        && resolution.status() == ConversionResolution.Status.FOUND
                    ? resolution.conversion() : null;
                // Defense in depth: the conversion must be exactly pricing currency -> USD.
                if (candidate != null && pricing.currency().equals(candidate.fromCurrency())
                        && USD.equals(candidate.toCurrency())) {
                    conversion = candidate;
                    conversionOk = true;
                } else {
                    reasons.add(CostEstimate.Reason.CONVERSION_UNAVAILABLE);
                }
            }
        }

        // ---- cost ----------------------------------------------------------------------------
        boolean complete = pricing != null && inputTokens != null && outputCap != null
            && reasoningAllowance != null && conversionOk;
        BigDecimal inputCost = null;
        BigDecimal outputCost = null;
        BigDecimal reasoningCost = null;
        BigDecimal total = null;
        BigDecimal totalUsd = null;
        if (complete) {
            // Worst case: every input token at the uncached rate. A cache hit is not guaranteed, so
            // pricing.cachedInputPricePer1k() is deliberately never used to lower this bound.
            inputCost = cost(inputTokens, pricing.inputPricePer1k());
            outputCost = cost(outputCap, pricing.outputPricePer1k());
            BigDecimal reasoningRate = pricing.reasoningPricePer1k();
            reasoningCost = reasoningAllowance == 0L || reasoningRate == null
                ? BigDecimal.ZERO : cost(reasoningAllowance, reasoningRate);
            total = inputCost.add(outputCost).add(reasoningCost);
            totalUsd = conversion == null ? total : total.multiply(conversion.rate());
        }

        CostEstimate.Status status;
        if (!complete) {
            status = CostEstimate.Status.NOT_ESTABLISHED;
        } else if (reasons.isEmpty()) {
            status = CostEstimate.Status.ESTABLISHED;
        } else {
            // complete, but only because the token count is not a defensible bound
            status = CostEstimate.Status.ADVISORY;
        }

        return new CostEstimate(
            status, input.phase(), providerId, modelId, reasons, measurement, inputTokens, outputCap,
            reasoningAllowance,
            pricing == null ? null : pricing.pricingVersion(),
            pricing == null ? null : pricing.provenance(),
            pricing == null ? null : pricing.currency(),
            conversion == null ? null : conversion.conversionVersion(),
            inputCost, outputCost, reasoningCost, total, totalUsd);
    }

    // ------------------------------------------------------------------------------------------------
    // faulty collaborators fail closed instead of escaping: a throwing source or a null resolution is a
    // reason recorded on the estimate, never an exception out of the gate
    // ------------------------------------------------------------------------------------------------

    private PricingResolution safePricing(String providerId, String modelId) {
        try {
            return pricingSource.resolve(providerId, modelId);
        } catch (RuntimeException sourceFailure) {
            return null;
        }
    }

    private Optional<ModelTokenizer> safeTokenizer(String providerId, String modelId) {
        try {
            return tokenizerSource.resolve(providerId, modelId);
        } catch (RuntimeException sourceFailure) {
            return null;
        }
    }

    private ConversionResolution safeConversion(String fromCurrency) {
        try {
            return conversionSource.resolve(fromCurrency, USD);
        } catch (RuntimeException sourceFailure) {
            return null;
        }
    }

    /** Tokens × price-per-1,000, exact. */
    private static BigDecimal cost(long tokens, BigDecimal pricePer1k) {
        return BigDecimal.valueOf(tokens).multiply(pricePer1k).movePointLeft(3);
    }

    private static boolean isInvalidLimit(Number limit) {
        return limit != null && limit.longValue() < 1;
    }

    /** Minimum of the current value and a non-null limit; unchanged when the limit is absent. */
    private static Long minOf(Long current, Number limit) {
        if (limit == null) {
            return current;
        }
        long candidate = limit.longValue();
        return current == null ? candidate : Math.min(current, candidate);
    }
}
