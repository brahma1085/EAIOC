package com.eaioc.controlplane.accounting.producer;

import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import com.eaioc.controlplane.accounting.measurement.ExecutionEntryIdentity;
import com.eaioc.controlplane.accounting.measurement.Measurement;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.profiles.PricingResolution;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the {@link CostLedgerEntry} and the measurement-record map from resolved members; pure.
 *
 * <p><b>DB-1 member placeholders appear only where a member is not evidenced.</b> A ledger field takes a
 * value only when its member is {@code DIRECTLY_MEASURED} or {@code DERIVED}; for a not-measured or
 * {@code ESTIMATED} member the non-nullable field holds its DB-1 placeholder ({@code 0} / {@code 0.0} /
 * {@code false} / {@code "unknown"}) and the two HD-4 nullable members stay {@code null}. An estimate is
 * <b>never</b> written into a ledger field — it lives only in the measurement record. Because a member
 * placeholder can occur only for an unevidenced non-nullable member, any entry holding one is
 * {@code verified = false} by construction. (The attribution fields {@code currency} and
 * {@code pricing_version} are not members; see below.)
 *
 * <p><b>{@code verified}</b> is {@code true} only when every non-nullable canonical member <em>and</em>
 * every retained measurement-bearing member (stricter than the registered row, so a placeholder
 * {@code baseline_cost} can never ride a verified entry to the baseline reader) is evidenced. The two
 * HD-4 nullable members never affect it. No applicability semantic is invented.
 *
 * <p><b>Attribution fields</b> ({@code currency}, {@code pricing_version}, {@code model_id},
 * {@code provider_id}) record which configured pricing and which model/provider the entry concerns; they
 * are not measurements. {@code currency} is the found pricing's own currency, else {@code "unknown"} —
 * never an assumed {@code USD}. {@code savings_by_stage} is an empty map: no stage attribution exists.
 */
final class EntryAssembler {

    private static final String UNKNOWN = "unknown";

    private EntryAssembler() {
    }

    static boolean verified(EnumMap<LedgerMember, ResolvedMember> resolved) {
        return unevidenced(resolved).isEmpty();
    }

    /** Paths of every non-nullable member that is not evidenced (the reason an entry is unverified). */
    static List<String> unevidenced(EnumMap<LedgerMember, ResolvedMember> resolved) {
        List<String> out = new ArrayList<>();
        for (LedgerMember m : LedgerMember.values()) {
            if (!m.nullable() && !resolved.get(m).evidenced()) {
                out.add(m.path());
            }
        }
        return out;
    }

    static CostLedgerEntry assemble(ExecutionEvidence e, EnumMap<LedgerMember, ResolvedMember> r) {
        ExecutionRequest request = e.request();
        ExecutionResult result = e.result();
        PricingResolution resolution = e.pricing();
        boolean found = resolution.status() == PricingResolution.Status.FOUND;
        String currency = found ? resolution.pricing().currency() : UNKNOWN;
        String pricingVersion = found ? resolution.pricing().pricingVersion() : UNKNOWN;
        String modelId = result != null ? result.modelId() : request.modelId();
        String providerId = result != null ? result.providerId() : request.providerId();

        CostLedgerEntry.Input input = new CostLedgerEntry.Input(
            lng(r, LedgerMember.INPUT_RAW_INPUT), lng(r, LedgerMember.INPUT_SANITIZED),
            lng(r, LedgerMember.INPUT_QUERY_COMPRESSED), lng(r, LedgerMember.INPUT_CONTEXT),
            lng(r, LedgerMember.INPUT_RETRIEVED), lng(r, LedgerMember.INPUT_PRUNED),
            lng(r, LedgerMember.INPUT_DEDUPLICATED), lng(r, LedgerMember.INPUT_CONTEXT_COMPRESSED),
            lng(r, LedgerMember.INPUT_CACHED_INPUT), lng(r, LedgerMember.INPUT_UNCACHED_INPUT));
        CostLedgerEntry.Output output = new CostLedgerEntry.Output(
            lng(r, LedgerMember.OUTPUT_RAW_OUTPUT), lng(r, LedgerMember.OUTPUT_OPTIMIZED_OUTPUT),
            lng(r, LedgerMember.OUTPUT_TRUNCATED), lng(r, LedgerMember.OUTPUT_EXPANDED_RETRY));
        CostLedgerEntry.Cache cache = new CostLedgerEntry.Cache(
            lng(r, LedgerMember.CACHE_EXACT_HITS), lng(r, LedgerMember.CACHE_SEMANTIC_HITS),
            lng(r, LedgerMember.CACHE_MISSES), lng(r, LedgerMember.CACHE_WRITES),
            lng(r, LedgerMember.CACHE_READS), lng(r, LedgerMember.CACHE_CACHEABLE_TOKENS),
            lng(r, LedgerMember.CACHE_REUSED_TOKENS));
        CostLedgerEntry.Model model = new CostLedgerEntry.Model(
            label(r, LedgerMember.MODEL_SELECTED), label(r, LedgerMember.MODEL_CANDIDATE),
            label(r, LedgerMember.MODEL_ROUTING_DECISION), flag(r, LedgerMember.MODEL_ESCALATION),
            label(r, LedgerMember.MODEL_REASONING_BUDGET), nullableLong(r, LedgerMember.MODEL_REASONING_TOKENS));
        CostLedgerEntry.Tools tools = new CostLedgerEntry.Tools(
            lng(r, LedgerMember.TOOLS_CALLS_ATTEMPTED), lng(r, LedgerMember.TOOLS_CALLS_AVOIDED),
            lng(r, LedgerMember.TOOLS_OUTPUT_TOKENS), lng(r, LedgerMember.TOOLS_FILTERED_TOKENS),
            lng(r, LedgerMember.TOOLS_CACHED_CALLS));
        CostLedgerEntry.Workflow workflow = new CostLedgerEntry.Workflow(
            lng(r, LedgerMember.WORKFLOW_STEPS_PLANNED), lng(r, LedgerMember.WORKFLOW_STEPS_EXECUTED),
            lng(r, LedgerMember.WORKFLOW_STEPS_SKIPPED), lng(r, LedgerMember.WORKFLOW_EARLY_EXITS),
            lng(r, LedgerMember.WORKFLOW_RETRIES));
        CostLedgerEntry.Cost cost = new CostLedgerEntry.Cost(
            dbl(r, LedgerMember.COST_INPUT), dbl(r, LedgerMember.COST_OUTPUT), dbl(r, LedgerMember.COST_CACHE),
            dbl(r, LedgerMember.COST_COMPRESSION), nullableDouble(r, LedgerMember.COST_TOOL),
            dbl(r, LedgerMember.COST_TOTAL_OPTIMIZED), dbl(r, LedgerMember.COST_BASELINE_ESTIMATED),
            dbl(r, LedgerMember.COST_NET_SAVINGS), dbl(r, LedgerMember.COST_SAVINGS_PCT));
        CostLedgerEntry.Performance performance = new CostLedgerEntry.Performance(
            lng(r, LedgerMember.PERF_E2E_LATENCY_MS), lng(r, LedgerMember.PERF_TTFT_MS),
            lng(r, LedgerMember.PERF_MODEL_LATENCY_MS), lng(r, LedgerMember.PERF_COMPRESSION_LATENCY_MS),
            lng(r, LedgerMember.PERF_CACHE_LATENCY_MS), lng(r, LedgerMember.PERF_TOOL_LATENCY_MS));
        CostLedgerEntry.Quality quality = new CostLedgerEntry.Quality(
            dbl(r, LedgerMember.QUALITY_CORRECTNESS_SCORE), dbl(r, LedgerMember.QUALITY_RELEVANCE_SCORE),
            flag(r, LedgerMember.QUALITY_SCHEMA_COMPLIANCE), dbl(r, LedgerMember.QUALITY_SEMANTIC_PRESERVATION),
            dbl(r, LedgerMember.QUALITY_USER_TASK_SCORE), flag(r, LedgerMember.QUALITY_SAFETY_VALIDATION));

        return new CostLedgerEntry(
            ExecutionEntryIdentity.entryIdFor(request.tenantId(), request.requestId()),
            request.requestId(), request.tenantId(), e.organizationId(), e.agentId(), e.sessionId(),
            e.taskId(), e.timestamp(),
            lng(r, LedgerMember.R_BASELINE_INPUT_TOKENS), lng(r, LedgerMember.R_BASELINE_OUTPUT_TOKENS),
            lng(r, LedgerMember.R_ACTUAL_INPUT_TOKENS), lng(r, LedgerMember.R_ACTUAL_OUTPUT_TOKENS),
            lng(r, LedgerMember.R_CACHED_TOKENS), lng(r, LedgerMember.R_TOKENS_AVOIDED_BY_PRUNING),
            lng(r, LedgerMember.R_TOKENS_AVOIDED_BY_CACHE), lng(r, LedgerMember.R_TOKENS_AVOIDED_BY_EARLY_EXIT),
            lng(r, LedgerMember.R_OPTIMIZER_OVERHEAD_TOKENS),
            dbl(r, LedgerMember.R_BASELINE_COST), dbl(r, LedgerMember.R_ACTUAL_COST),
            dbl(r, LedgerMember.R_CACHED_COST_SAVED), dbl(r, LedgerMember.R_OPTIMIZER_COST),
            dbl(r, LedgerMember.R_GROSS_SAVINGS), dbl(r, LedgerMember.R_NET_SAVINGS),
            dbl(r, LedgerMember.R_NET_SAVINGS_PCT),
            Map.of(), currency, pricingVersion, modelId, providerId,
            input, output, cache, model, tools, workflow, cost, performance, quality,
            verified(r));
    }

    /** The numeric/boolean members held in the measurement record (57 of its 64-measurement cap). */
    static Map<String, Measurement> measurementMap(
            ExecutionEvidence e, EnumMap<LedgerMember, ResolvedMember> r) {
        PricingResolution resolution = e.pricing();
        String currency = resolution.status() == PricingResolution.Status.FOUND
            ? resolution.pricing().currency() : MemberKind.MONEY.unit();
        Map<String, Measurement> out = new LinkedHashMap<>();
        for (LedgerMember m : LedgerMember.values()) {
            if (!m.inMeasurementRecord()) {
                continue;
            }
            String unit = m.kind() == MemberKind.MONEY ? currency : m.kind().unit();
            ResolvedMember v = r.get(m);
            out.put(m.path(), switch (v.provenance()) {
                case DIRECTLY_MEASURED -> Measurement.measured(v.number(), unit);
                case DERIVED -> Measurement.derived(v.number(), unit, v.derivedFrom());
                case ESTIMATED -> Measurement.estimated(v.number(), unit);
                case NOT_MEASURED -> Measurement.notMeasured(unit);
            });
        }
        return out;
    }

    // ---- value extraction: a value only for an evidenced member, a DB-1 placeholder otherwise ----

    private static long lng(EnumMap<LedgerMember, ResolvedMember> r, LedgerMember m) {
        ResolvedMember v = r.get(m);
        return v.evidenced() ? v.number().stripTrailingZeros().longValueExact() : 0L;
    }

    private static double dbl(EnumMap<LedgerMember, ResolvedMember> r, LedgerMember m) {
        ResolvedMember v = r.get(m);
        return v.evidenced() ? v.number().doubleValue() : 0.0;
    }

    private static boolean flag(EnumMap<LedgerMember, ResolvedMember> r, LedgerMember m) {
        ResolvedMember v = r.get(m);
        return v.evidenced() && v.number().compareTo(BigDecimal.ONE) == 0;
    }

    private static String label(EnumMap<LedgerMember, ResolvedMember> r, LedgerMember m) {
        ResolvedMember v = r.get(m);
        return v.evidenced() ? v.label() : UNKNOWN;
    }

    /** HD-4: {@code null} when unavailable, never zero. */
    private static Long nullableLong(EnumMap<LedgerMember, ResolvedMember> r, LedgerMember m) {
        ResolvedMember v = r.get(m);
        return v.evidenced() ? v.number().stripTrailingZeros().longValueExact() : null;
    }

    /** HD-4: {@code null} when unavailable, never zero. */
    private static Double nullableDouble(EnumMap<LedgerMember, ResolvedMember> r, LedgerMember m) {
        ResolvedMember v = r.get(m);
        return v.evidenced() ? v.number().doubleValue() : null;
    }
}
