package com.eaioc.controlplane.accounting.producer;

import com.eaioc.controlplane.accounting.measurement.Measurement;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.eaioc.controlplane.providers.profiles.ModelPricing;
import com.eaioc.controlplane.providers.profiles.PricingResolution;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The pure rules that resolve every {@link LedgerMember} of one execution ({@code REM-P0.1.B-04}
 * Deliverables (2), (4), (6)). No I/O, no clock, no randomness.
 *
 * <p><b>Honesty rules, none inventing semantics.</b> A member is measured or derived only when its
 * inputs are reported and unambiguous; otherwise it is <em>not measured</em> (no value, never zero).
 * Specifically:
 * <ul>
 *   <li>The corpus does not say whether provider {@code input_tokens} includes cached tokens or
 *       {@code output_tokens} includes reasoning tokens, and {@code ModelPricing} carries no cache-write
 *       rate. So {@code cost.input} is computed only when cached-input tokens are reported as
 *       <b>zero</b>; {@code cost.output} only when reasoning tokens are reported as zero, or are unreported
 *       and the model has no reasoning at all, or ({@code REM-P0.6.C-06}) the reporting adapter declares
 *       them included in {@code output_tokens} and the reasoning rate is absent or numerically equal to the
 *       output rate (charged once, never added); {@code cost.cache} is zero only when cached-input, cache-read and
 *       cache-write tokens are <b>all reported as zero</b>. Cache-read or cache-write tokens reported
 *       <b>above zero</b> leave {@code cost.input} (the same inclusion question), {@code cost.cache}
 *       (no cache-write rate exists) and the actual cost not measured; {@code cost.output} is unaffected.
 *       A non-null {@code cacheWriteTokens > 0} also invalidates the {@code REM-P0.4.B-01} upper-bound claim.</li>
 *   <li>A provider that reports {@code null} for those members leaves cost not measured: {@code null}
 *       is "not reported", not zero.</li>
 *   <li>Cost is computed only when pricing was found <em>and</em> is for the result's provider and
 *       model, in the pricing's own currency (no conversion, no assumed currency).</li>
 *   <li>If the measurement store already holds an earlier attempt for the same execution, earlier usage
 *       is not in this evidence, so every execution-total member that rests on usage is not measured.</li>
 *   <li>Exact {@code tokens * rate / 1000} arithmetic that falls outside the measurement record's
 *       supported magnitude or precision is not measured, with a note, never an exception.</li>
 *   <li>{@code ESTIMATED} local counts are kept as estimates and never count as evidence.</li>
 * </ul>
 */
final class MemberResolver {

    /** Same bounds as {@code Measurement}: 24 integer digits, scale 24. */
    private static final int MAX_DIGITS = 24;
    private static final int MAX_SCALE = 24;

    private static final String PRIOR = "earlier attempts are recorded for this execution; their usage is not in this evidence";

    private MemberResolver() {
    }

    static EnumMap<LedgerMember, ResolvedMember> resolve(ExecutionEvidence evidence, int priorAttempts) {
        EnumMap<LedgerMember, ResolvedMember> out = new EnumMap<>(LedgerMember.class);
        for (LedgerMember m : LedgerMember.values()) {
            out.put(m, ResolvedMember.notMeasured(m.note()));
        }
        resolveLocal(evidence, out);
        ExecutionResult result = evidence.result();
        if (result != null) {
            if (priorAttempts > 0) {
                markPrior(out);
            } else {
                resolveUsage(result, out);
                resolveCost(result, evidence.pricing(), out);
            }
        }
        mergeExplicit(evidence, out);
        return out;
    }

    private static void resolveLocal(ExecutionEvidence evidence, EnumMap<LedgerMember, ResolvedMember> out) {
        LocalMeasurements l = evidence.local();
        if (l.e2eLatencyMs() != null) {
            out.put(LedgerMember.PERF_E2E_LATENCY_MS, ResolvedMember.measured(l.e2eLatencyMs()));
        }
        estimate(out, LedgerMember.INPUT_RAW_INPUT, l.sanitizerRawInputTokens());
        estimate(out, LedgerMember.INPUT_SANITIZED, l.sanitizerSanitizedTokens());
        estimate(out, LedgerMember.OUTPUT_RAW_OUTPUT, l.outputRawTokens());
        estimate(out, LedgerMember.OUTPUT_OPTIMIZED_OUTPUT, l.outputOptimizedTokens());
    }

    private static void estimate(EnumMap<LedgerMember, ResolvedMember> out, LedgerMember member, Long value) {
        if (value != null) {
            out.put(member, ResolvedMember.estimated(value));
        }
    }

    /** Execution-total members that rest on usage, when earlier attempts make this evidence incomplete. */
    private static void markPrior(EnumMap<LedgerMember, ResolvedMember> out) {
        for (LedgerMember m : List.of(
                LedgerMember.R_ACTUAL_INPUT_TOKENS, LedgerMember.R_ACTUAL_OUTPUT_TOKENS,
                LedgerMember.INPUT_CACHED_INPUT, LedgerMember.INPUT_UNCACHED_INPUT,
                LedgerMember.MODEL_REASONING_TOKENS, LedgerMember.PERF_MODEL_LATENCY_MS,
                LedgerMember.COST_INPUT, LedgerMember.COST_OUTPUT, LedgerMember.COST_CACHE,
                LedgerMember.R_ACTUAL_COST)) {
            out.put(m, ResolvedMember.notMeasured(PRIOR));
        }
    }

    private static void resolveUsage(ExecutionResult result, EnumMap<LedgerMember, ResolvedMember> out) {
        ExecutionUsage u = result.usage();
        // retained.actual_input_tokens is read as "total input tokens". A provider's input_tokens may exclude
        // cache read/creation tokens (an adapter may document that it does), so when any cache token
        // count is reported above zero the provider's input_tokens is NOT that total. The corpus defines no
        // total, so none is computed (no fabrication, no double counting): the member is not measured then.
        // The provider-reported values remain intact in input.cached_input and the usage record itself.
        if (positive(u.cachedInputTokens()) || positive(result.cacheReadTokens()) || positive(result.cacheWriteTokens())) {
            out.put(LedgerMember.R_ACTUAL_INPUT_TOKENS, ResolvedMember.notMeasured(
                "cache tokens were reported above zero; provider input_tokens may exclude them, and no total is defined"));
        } else {
            out.put(LedgerMember.R_ACTUAL_INPUT_TOKENS, ResolvedMember.measured(u.inputTokens()));
        }
        out.put(LedgerMember.R_ACTUAL_OUTPUT_TOKENS, ResolvedMember.measured(u.outputTokens()));
        if (u.cachedInputTokens() != null) {
            out.put(LedgerMember.INPUT_CACHED_INPUT, ResolvedMember.measured(u.cachedInputTokens()));
            if (u.cachedInputTokens() == 0L) {
                out.put(LedgerMember.INPUT_UNCACHED_INPUT, ResolvedMember.derived(
                    BigDecimal.valueOf(u.inputTokens()),
                    List.of("usage.input_tokens", "usage.cached_input_tokens")));
            }
        }
        if (u.reasoningTokens() != null) {
            out.put(LedgerMember.MODEL_REASONING_TOKENS, ResolvedMember.measured(u.reasoningTokens()));
        }
        out.put(LedgerMember.MODEL_SELECTED, ResolvedMember.measuredLabel(result.modelId()));
        out.put(LedgerMember.PERF_MODEL_LATENCY_MS, ResolvedMember.measured(result.latencyMs()));
        if (result.timeToFirstTokenMs() != null) {
            out.put(LedgerMember.PERF_TTFT_MS, ResolvedMember.measured(result.timeToFirstTokenMs()));
        }
    }

    private static void resolveCost(
            ExecutionResult result, PricingResolution resolution, EnumMap<LedgerMember, ResolvedMember> out) {
        if (resolution.status() != PricingResolution.Status.FOUND) {
            note(out, "pricing not usable: " + resolution.status());
            return;
        }
        ModelPricing pricing = resolution.pricing();
        if (!pricing.providerId().equals(result.providerId()) || !pricing.modelId().equals(result.modelId())) {
            note(out, "pricing is not for the provider/model the result reports");
            return;
        }
        ExecutionUsage u = result.usage();
        Long cached = u.cachedInputTokens();

        // Cache read/write tokens reported above zero raise the same undefined-inclusion question as cached
        // input does (does the provider's input_tokens include them?), so cost.input is not computed then.
        boolean cacheActivity = positive(result.cacheReadTokens()) || positive(result.cacheWriteTokens());
        if (cached != null && cached == 0L && !cacheActivity) {
            BigDecimal input = cost(u.inputTokens(), pricing.inputPricePer1k());
            if (input != null) {
                out.put(LedgerMember.COST_INPUT,
                    ResolvedMember.derived(input, List.of("usage.input_tokens", "pricing.input_rate")));
            } else {
                out.put(LedgerMember.COST_INPUT, ResolvedMember.notMeasured("cost outside the supported magnitude/precision"));
            }
        } else {
            out.put(LedgerMember.COST_INPUT, ResolvedMember.notMeasured(cacheActivity
                ? "cache read/write tokens were reported; input inclusion semantics are undefined"
                : "cached-input tokens are not reported as zero; input inclusion semantics are undefined"));
        }

        Long reasoning = u.reasoningTokens();
        // REM-P0.6.C-06: reasoning declared part of output_tokens is billed once, at the output rate, when no
        // differing reasoning rate is configured. With a differing rate no allocation rule exists.
        boolean included = u.reasoningInclusion() == ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT;
        boolean reasoningUnambiguous = (reasoning != null && reasoning == 0L)
            || (reasoning == null && !pricing.reasoningApplicable())
            || (included && (pricing.reasoningPricePer1k() == null
                || pricing.reasoningPricePer1k().compareTo(pricing.outputPricePer1k()) == 0));
        if (reasoningUnambiguous) {
            BigDecimal output = cost(u.outputTokens(), pricing.outputPricePer1k());
            if (output != null) {
                out.put(LedgerMember.COST_OUTPUT,
                    ResolvedMember.derived(output, List.of("usage.output_tokens", "pricing.output_rate")));
            } else {
                out.put(LedgerMember.COST_OUTPUT, ResolvedMember.notMeasured("cost outside the supported magnitude/precision"));
            }
        } else {
            out.put(LedgerMember.COST_OUTPUT, ResolvedMember.notMeasured(included
                ? "reasoning tokens are part of output tokens, the reasoning rate differs, and no allocation rule exists"
                : "reasoning tokens are not reported as zero; output inclusion semantics are undefined"));
        }

        if (cached != null && cached == 0L
                && result.cacheReadTokens() != null && result.cacheReadTokens() == 0L
                && result.cacheWriteTokens() != null && result.cacheWriteTokens() == 0L) {
            out.put(LedgerMember.COST_CACHE, ResolvedMember.derived(BigDecimal.ZERO,
                List.of("usage.cached_input_tokens", "usage.cache_read_tokens", "usage.cache_write_tokens")));
        } else {
            boolean writes = result.cacheWriteTokens() != null && result.cacheWriteTokens() > 0L;
            out.put(LedgerMember.COST_CACHE, ResolvedMember.notMeasured(writes
                ? "cache-write tokens were reported and no cache-write rate exists"
                : "cache activity is not reported as zero"));
        }

        ResolvedMember ci = out.get(LedgerMember.COST_INPUT);
        ResolvedMember co = out.get(LedgerMember.COST_OUTPUT);
        ResolvedMember cc = out.get(LedgerMember.COST_CACHE);
        if (ci.evidenced() && co.evidenced() && cc.evidenced()) {
            BigDecimal total = bounded(ci.number().add(co.number()).add(cc.number()));
            out.put(LedgerMember.R_ACTUAL_COST, total == null
                ? ResolvedMember.notMeasured("cost outside the supported magnitude/precision")
                : ResolvedMember.derived(total, List.of("cost.input", "cost.output", "cost.cache")));
        } else {
            out.put(LedgerMember.R_ACTUAL_COST, ResolvedMember.notMeasured(
                "actual cost needs input, output and cache cost all evidenced"));
        }
    }

    private static boolean positive(Long value) {
        return value != null && value > 0L;
    }

    private static void note(EnumMap<LedgerMember, ResolvedMember> out, String why) {
        for (LedgerMember m : List.of(
                LedgerMember.COST_INPUT, LedgerMember.COST_OUTPUT, LedgerMember.COST_CACHE, LedgerMember.R_ACTUAL_COST)) {
            out.put(m, ResolvedMember.notMeasured(why));
        }
    }

    /** {@code tokens * rate / 1000}, exact; {@code null} when outside the measurement record's bounds. */
    static BigDecimal cost(long tokens, BigDecimal ratePer1k) {
        return bounded(BigDecimal.valueOf(tokens).multiply(ratePer1k).movePointLeft(3));
    }

    /** The normalized value, or {@code null} when it is outside the supported magnitude/precision. */
    static BigDecimal bounded(BigDecimal value) {
        BigDecimal v = value.signum() == 0 ? BigDecimal.ZERO : value.stripTrailingZeros();
        if (v.scale() > MAX_SCALE || (long) v.precision() - v.scale() > MAX_DIGITS) {
            return null;
        }
        return v;
    }

    private static void mergeExplicit(ExecutionEvidence evidence, EnumMap<LedgerMember, ResolvedMember> out) {
        for (Map.Entry<String, Measurement> e : evidence.explicitEvidence().entrySet()) {
            LedgerMember member = LedgerMember.byPath(e.getKey());
            requireNoConflict(member, out.get(member));
            Measurement m = e.getValue();
            out.put(member, switch (m.provenance()) {
                case DIRECTLY_MEASURED -> ResolvedMember.measured(m.value());
                case DERIVED -> ResolvedMember.derived(m.value(), m.derivedFrom());
                case ESTIMATED -> new ResolvedMember(Measurement.Provenance.ESTIMATED, m.value(), null, List.of(), "estimate");
                case NOT_MEASURED -> throw new IllegalArgumentException("explicit evidence must hold a value");
            });
        }
        for (Map.Entry<String, String> e : evidence.explicitLabels().entrySet()) {
            LedgerMember member = LedgerMember.byPath(e.getKey());
            requireNoConflict(member, out.get(member));
            out.put(member, ResolvedMember.measuredLabel(e.getValue()));
        }
    }

    private static void requireNoConflict(LedgerMember member, ResolvedMember current) {
        if (current.evidenced()) {
            throw new IllegalArgumentException(
                "explicit evidence conflicts with a producer-derived value for " + member.path());
        }
    }
}
