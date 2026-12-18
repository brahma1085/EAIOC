package com.eaioc.controlplane.accounting.producer;

import static com.eaioc.controlplane.accounting.producer.FieldSourceClass.DERIVED;
import static com.eaioc.controlplane.accounting.producer.FieldSourceClass.DIRECTLY_MEASURED;
import static com.eaioc.controlplane.accounting.producer.FieldSourceClass.INAPPLICABLE_CONTRACT_AUTHORIZED;
import static com.eaioc.controlplane.accounting.producer.FieldSourceClass.NOT_YET_MEASURED;
import static com.eaioc.controlplane.accounting.producer.FieldSourceClass.REQUIRES_FUTURE_SOURCE_OR_DECISION;
import static com.eaioc.controlplane.accounting.producer.MemberKind.COUNT;
import static com.eaioc.controlplane.accounting.producer.MemberKind.FLAG;
import static com.eaioc.controlplane.accounting.producer.MemberKind.LABEL;
import static com.eaioc.controlplane.accounting.producer.MemberKind.MILLIS;
import static com.eaioc.controlplane.accounting.producer.MemberKind.MONEY;
import static com.eaioc.controlplane.accounting.producer.MemberKind.PERCENT;
import static com.eaioc.controlplane.accounting.producer.MemberKind.SCORE;
import static com.eaioc.controlplane.accounting.producer.MemberKind.TOKENS;

/**
 * The data-driven field-source table behind {@code FieldSourceMatrix.md} ({@code REM-P0.1.B-04}
 * Deliverable (3)): the <b>58 canonical members</b> of {@code interfaces.md} §28.1 (the nine nested
 * groups) plus the <b>16 retained measurement-bearing members</b> (9 token-economy, 7 cost) that a
 * {@code verified = true} entry must not rest on a placeholder for (stricter than the row, disclosed in
 * the matrix; Architect pre-flight Q3).
 *
 * <p>The retained members carry the path prefix {@code retained.}; they are <b>non-canonical</b> and are
 * never declared an alias of, or equivalent to, a canonical member (D-2). A test proves, by reflection,
 * that the 58 canonical paths equal the components of the nine {@code CostLedgerEntry} group records.
 *
 * <p>Notes are short, fixed text; they describe the source rule and never contain request content.
 */
enum LedgerMember {

    // ---- INPUT (10) ----
    INPUT_RAW_INPUT("input.raw_input", TOKENS, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "local counter estimate only; no certified token-counting source (Request B)"),
    INPUT_SANITIZED("input.sanitized", TOKENS, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "local counter estimate only; no certified token-counting source (Request B)"),
    INPUT_QUERY_COMPRESSED("input.query_compressed", TOKENS, false, NOT_YET_MEASURED,
        "no query compression stage exists in P0"),
    INPUT_CONTEXT("input.context", TOKENS, false, NOT_YET_MEASURED, "no context-assembly count source in P0"),
    INPUT_RETRIEVED("input.retrieved", TOKENS, false, NOT_YET_MEASURED, "no retrieval layer exists in P0"),
    INPUT_PRUNED("input.pruned", TOKENS, false, NOT_YET_MEASURED, "no pruning stage exists in P0"),
    INPUT_DEDUPLICATED("input.deduplicated", TOKENS, false, NOT_YET_MEASURED,
        "no deduplication stage exists in P0"),
    INPUT_CONTEXT_COMPRESSED("input.context_compressed", TOKENS, false, NOT_YET_MEASURED,
        "no context compression stage exists in P0"),
    INPUT_CACHED_INPUT("input.cached_input", TOKENS, false, DIRECTLY_MEASURED,
        "provider-reported cached-input tokens, only when the provider reports the member"),
    INPUT_UNCACHED_INPUT("input.uncached_input", TOKENS, false, DERIVED,
        "provider input tokens, only when cached-input tokens are reported as zero (inclusion semantics undefined)"),

    // ---- OUTPUT (4) ----
    OUTPUT_RAW_OUTPUT("output.raw_output", TOKENS, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "local counter estimate only; no certified token-counting source (Request B)"),
    OUTPUT_OPTIMIZED_OUTPUT("output.optimized_output", TOKENS, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "local counter estimate only; no certified token-counting source (Request B)"),
    OUTPUT_TRUNCATED("output.truncated", TOKENS, false, NOT_YET_MEASURED,
        "output controls report a boolean, not a token count; no count source"),
    OUTPUT_EXPANDED_RETRY("output.expanded_retry", TOKENS, false, NOT_YET_MEASURED,
        "no expanded-retry mechanism exists in P0"),

    // ---- CACHE (7) ----
    CACHE_EXACT_HITS("cache.exact_hits", COUNT, false, NOT_YET_MEASURED, "no cache layer exists in P0"),
    CACHE_SEMANTIC_HITS("cache.semantic_hits", COUNT, false, NOT_YET_MEASURED, "no cache layer exists in P0"),
    CACHE_MISSES("cache.misses", COUNT, false, NOT_YET_MEASURED, "no cache layer exists in P0"),
    CACHE_WRITES("cache.writes", COUNT, false, NOT_YET_MEASURED,
        "an event count; the provider reports cache-write tokens, not events"),
    CACHE_READS("cache.reads", COUNT, false, NOT_YET_MEASURED,
        "an event count; the provider reports cache-read tokens, not events"),
    CACHE_CACHEABLE_TOKENS("cache.cacheable_tokens", TOKENS, false, NOT_YET_MEASURED,
        "no cache layer exists in P0"),
    CACHE_REUSED_TOKENS("cache.reused_tokens", TOKENS, false, NOT_YET_MEASURED, "no cache layer exists in P0"),

    // ---- MODEL (6) ----
    MODEL_SELECTED("model.selected", LABEL, false, DIRECTLY_MEASURED,
        "the model identifier the provider result reports"),
    MODEL_CANDIDATE("model.candidate", LABEL, false, NOT_YET_MEASURED, "no model router exists in P0"),
    MODEL_ROUTING_DECISION("model.routing_decision", LABEL, false, NOT_YET_MEASURED,
        "no model router exists in P0"),
    MODEL_ESCALATION("model.escalation", FLAG, false, NOT_YET_MEASURED, "no model router exists in P0"),
    MODEL_REASONING_BUDGET("model.reasoning_budget", LABEL, false, NOT_YET_MEASURED,
        "no reasoning-budget control exists in P0"),
    MODEL_REASONING_TOKENS("model.reasoning_tokens", TOKENS, true, DIRECTLY_MEASURED,
        "provider-reported reasoning tokens; null when unreported (HD-4, where available)"),

    // ---- TOOLS (5) ----
    TOOLS_CALLS_ATTEMPTED("tools.calls_attempted", COUNT, false, NOT_YET_MEASURED,
        "no tool layer exists in P0"),
    TOOLS_CALLS_AVOIDED("tools.calls_avoided", COUNT, false, NOT_YET_MEASURED, "no tool layer exists in P0"),
    TOOLS_OUTPUT_TOKENS("tools.output_tokens", TOKENS, false, NOT_YET_MEASURED, "no tool layer exists in P0"),
    TOOLS_FILTERED_TOKENS("tools.filtered_tokens", TOKENS, false, NOT_YET_MEASURED,
        "no tool layer exists in P0"),
    TOOLS_CACHED_CALLS("tools.cached_calls", COUNT, false, NOT_YET_MEASURED, "no tool layer exists in P0"),

    // ---- WORKFLOW (5) ----
    WORKFLOW_STEPS_PLANNED("workflow.steps_planned", COUNT, false, NOT_YET_MEASURED,
        "no workflow planner exists in P0"),
    WORKFLOW_STEPS_EXECUTED("workflow.steps_executed", COUNT, false, NOT_YET_MEASURED,
        "no workflow layer exists in P0"),
    WORKFLOW_STEPS_SKIPPED("workflow.steps_skipped", COUNT, false, NOT_YET_MEASURED,
        "no workflow layer exists in P0"),
    WORKFLOW_EARLY_EXITS("workflow.early_exits", COUNT, false, NOT_YET_MEASURED,
        "no early-exit mechanism exists in P0"),
    WORKFLOW_RETRIES("workflow.retries", COUNT, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "a record cannot tell a retry from a duplicate attempt and Q9 is undecided; not derived"),

    // ---- COST (9) ----
    COST_INPUT("cost.input", MONEY, false, DERIVED,
        "input tokens x configured input rate, only when cached-input, cache-read and cache-write tokens are reported as zero"),
    COST_OUTPUT("cost.output", MONEY, false, DERIVED,
        "output tokens x configured output rate, only when reasoning tokens are unambiguous or are declared "
            + "included in output tokens with no differing reasoning rate"),
    COST_CACHE("cost.cache", MONEY, false, DERIVED,
        "zero only when cached-input, cache-read and cache-write tokens are all reported as zero; no cache-write rate exists"),
    COST_COMPRESSION("cost.compression", MONEY, false, NOT_YET_MEASURED,
        "no compression stage exists in P0"),
    COST_TOOL("cost.tool", MONEY, true, INAPPLICABLE_CONTRACT_AUTHORIZED,
        "no tool layer exists in P0; null per HD-4 (where available); no other applicability is authorized"),
    COST_TOTAL_OPTIMIZED("cost.total_optimized", MONEY, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "needs compression, tool, routing and other charges; no source; no savings claim"),
    COST_BASELINE_ESTIMATED("cost.baseline_estimated", MONEY, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "needs a comparable baseline (SOURCE-GAP-EXECPLAN-15)"),
    COST_NET_SAVINGS("cost.net_savings", MONEY, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "needs comparable baseline and actual cost evidence; no savings assertion"),
    COST_SAVINGS_PCT("cost.savings_pct", PERCENT, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "needs comparable baseline and actual cost evidence; no savings assertion"),

    // ---- PERFORMANCE (6) ----
    PERF_E2E_LATENCY_MS("performance.e2e_latency_ms", MILLIS, false, DIRECTLY_MEASURED,
        "caller-supplied wall-clock milliseconds"),
    PERF_TTFT_MS("performance.ttft_ms", MILLIS, false, DIRECTLY_MEASURED,
        "provider-reported time to first token; null for a non-streaming invocation, then not measured"),
    PERF_MODEL_LATENCY_MS("performance.model_latency_ms", MILLIS, false, DIRECTLY_MEASURED,
        "provider-attempt latency the result reports"),
    PERF_COMPRESSION_LATENCY_MS("performance.compression_latency_ms", MILLIS, false, NOT_YET_MEASURED,
        "no compression stage exists in P0"),
    PERF_CACHE_LATENCY_MS("performance.cache_latency_ms", MILLIS, false, NOT_YET_MEASURED,
        "no cache layer exists in P0"),
    PERF_TOOL_LATENCY_MS("performance.tool_latency_ms", MILLIS, false, NOT_YET_MEASURED,
        "no tool layer exists in P0"),

    // ---- QUALITY (6) ----
    QUALITY_CORRECTNESS_SCORE("quality.correctness_score", SCORE, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "no quality/task-success evaluator exists (SOURCE-GAP-EXECPLAN-11)"),
    QUALITY_RELEVANCE_SCORE("quality.relevance_score", SCORE, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "no quality/task-success evaluator exists (SOURCE-GAP-EXECPLAN-11)"),
    QUALITY_SCHEMA_COMPLIANCE("quality.schema_compliance", FLAG, false, NOT_YET_MEASURED,
        "not derived from an output-controls outcome in this unit"),
    QUALITY_SEMANTIC_PRESERVATION("quality.semantic_preservation", SCORE, false,
        REQUIRES_FUTURE_SOURCE_OR_DECISION, "no quality/task-success evaluator exists (SOURCE-GAP-EXECPLAN-11)"),
    QUALITY_USER_TASK_SCORE("quality.user_task_score", SCORE, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "no quality/task-success evaluator exists (SOURCE-GAP-EXECPLAN-11)"),
    QUALITY_SAFETY_VALIDATION("quality.safety_validation", FLAG, false, NOT_YET_MEASURED,
        "no safety-validation outcome source exists in P0"),

    // ---- RETAINED, NON-CANONICAL, measurement-bearing (16): token economy (9) ----
    R_BASELINE_INPUT_TOKENS("retained.baseline_input_tokens", TOKENS, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "needs a comparable baseline (SOURCE-GAP-EXECPLAN-15)"),
    R_BASELINE_OUTPUT_TOKENS("retained.baseline_output_tokens", TOKENS, false,
        REQUIRES_FUTURE_SOURCE_OR_DECISION, "needs a comparable baseline (SOURCE-GAP-EXECPLAN-15)"),
    R_ACTUAL_INPUT_TOKENS("retained.actual_input_tokens", TOKENS, false, DIRECTLY_MEASURED,
        "provider-reported input tokens (mapping inferred from the field name); not measured when cache tokens "
            + "above zero are reported, because provider input_tokens may then exclude them"),
    R_ACTUAL_OUTPUT_TOKENS("retained.actual_output_tokens", TOKENS, false, DIRECTLY_MEASURED,
        "provider-reported output tokens (mapping inferred from the field name)"),
    R_CACHED_TOKENS("retained.cached_tokens", TOKENS, false, NOT_YET_MEASURED,
        "not declared equivalent to input.cached_input (D-2); no separate source"),
    R_TOKENS_AVOIDED_BY_PRUNING("retained.tokens_avoided_by_pruning", TOKENS, false, NOT_YET_MEASURED,
        "no pruning stage exists in P0"),
    R_TOKENS_AVOIDED_BY_CACHE("retained.tokens_avoided_by_cache", TOKENS, false, NOT_YET_MEASURED,
        "no cache layer exists in P0"),
    R_TOKENS_AVOIDED_BY_EARLY_EXIT("retained.tokens_avoided_by_early_exit", TOKENS, false, NOT_YET_MEASURED,
        "no early-exit mechanism exists in P0"),
    R_OPTIMIZER_OVERHEAD_TOKENS("retained.optimizer_overhead_tokens", TOKENS, false, NOT_YET_MEASURED,
        "no optimizer stage exists in P0"),

    // ---- RETAINED cost (7) ----
    R_BASELINE_COST("retained.baseline_cost", MONEY, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "needs a comparable baseline (SOURCE-GAP-EXECPLAN-15); a placeholder here would feed the baseline reader"),
    R_ACTUAL_COST("retained.actual_cost", MONEY, false, DERIVED,
        "cost.input + cost.output + cost.cache, only when all three are evidenced"),
    R_CACHED_COST_SAVED("retained.cached_cost_saved", MONEY, false, NOT_YET_MEASURED,
        "no cache-savings source; no savings assertion"),
    R_OPTIMIZER_COST("retained.optimizer_cost", MONEY, false, NOT_YET_MEASURED,
        "no optimizer stage exists in P0"),
    R_GROSS_SAVINGS("retained.gross_savings", MONEY, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "needs comparable baseline and actual cost evidence; no savings assertion"),
    R_NET_SAVINGS("retained.net_savings", MONEY, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "needs comparable baseline and actual cost evidence; no savings assertion"),
    R_NET_SAVINGS_PCT("retained.net_savings_pct", PERCENT, false, REQUIRES_FUTURE_SOURCE_OR_DECISION,
        "needs comparable baseline and actual cost evidence; no savings assertion");

    static final String RETAINED_PREFIX = "retained.";

    private final String path;
    private final MemberKind kind;
    private final boolean nullable;
    private final FieldSourceClass sourceClass;
    private final String note;

    LedgerMember(String path, MemberKind kind, boolean nullable, FieldSourceClass sourceClass, String note) {
        this.path = path;
        this.kind = kind;
        this.nullable = nullable;
        this.sourceClass = sourceClass;
        this.note = note;
    }

    String path() {
        return path;
    }

    MemberKind kind() {
        return kind;
    }

    /** Only {@code model.reasoning_tokens} and {@code cost.tool} are nullable (HD-4). */
    boolean nullable() {
        return nullable;
    }

    FieldSourceClass sourceClass() {
        return sourceClass;
    }

    String note() {
        return note;
    }

    /** {@code true} for the 58 members of {@code interfaces.md} §28.1's nine groups. */
    boolean canonical() {
        return !path.startsWith(RETAINED_PREFIX);
    }

    /**
     * Whether this member is held in the numeric measurement record: the 54 canonical non-label members
     * plus the three retained members the producer derives itself (57 of the record's 64-measurement
     * cap). The four string-valued members and the other 13 retained members have their provenance only
     * in {@link ProducedEntry}.
     */
    boolean inMeasurementRecord() {
        if (canonical()) {
            return kind != LABEL;
        }
        return this == R_ACTUAL_INPUT_TOKENS || this == R_ACTUAL_OUTPUT_TOKENS || this == R_ACTUAL_COST;
    }

    static LedgerMember byPath(String path) {
        for (LedgerMember m : values()) {
            if (m.path.equals(path)) {
                return m;
            }
        }
        throw new IllegalArgumentException("unknown ledger member: " + path);
    }
}
