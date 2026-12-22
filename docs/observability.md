# Observability, Telemetry Pipeline, Metrics, Logs, Distributed Tracing, Events, Audit/Explainability, Dashboards, SLO/SLI, Alerting, Telemetry Governance, and Measurement-Integrity Reference

**Document ID:** EAIOC-OBS-001
**Status:** PRE-IMPLEMENTATION — Level 0 (RESEARCH)

> **Implementation status (added 2026-12-21, Stage 4; targeted check of the `control_plane/src` package contents, not a semantic audit).** Observability in `control_plane/src` is limited to per-component structured log lines (for example `LedgerObservability`, `BaselineObservability`) and cost-ledger entries held in memory. There is no telemetry pipeline, event bus, metric registry, dashboard, alerting or audit-retrieval layer, and the telemetry backend ADR (`ADR-0004`) is `PROPOSED`. The dashboards, metrics and SLOs below are design targets. This document is DESIGNED/INTENDED only, not IMPLEMENTED, TESTED, INTEGRATED or PRODUCTION-READY for these capabilities; the six P0 capabilities are implemented and offline-tested but are not production-ready.

> **Gap note, tenant-scope security events (added 2026-12-21, Stage 4; new gap `OBS-TSC-EVENTS`).** This document was generated before the 2026-10-26 tenant-scope amendment. It routes telemetry by tenant (its pipeline filters by tenant and security, and its dashboards group by `tenant_id`) and does not mention the platform security audit capability (`interfaces.md` §27.4) or the proposed tenant-scope event types (§23.4). `interfaces.md` §27.3 TS-9 requires that a security event whose identity cannot be validated (for example an unresolved identity) is recorded only in that platform capability and never in any tenant's event stream, and that a failure to record it never turns a rejection into an admission. A telemetry pipeline built from this document alone would have no destination for such events and would risk writing them to a tenant stream. No metric, event or dashboard is added here: the capability is itself `PROPOSED` with no allocated `INTF` identifier (`SOURCE-GAP-EXECPLAN-49`), and the metric names are proposed, not registered. Registered, not resolved.
**Version:** 1.0.0
**Generated:** 2026-09-18 (per repository date)
**Generation prompt:** `docs/prompts/generate-observability.prompt.md` (V2 Consolidated Master Prompt)

**Position in the documentation chain:** Eighth generated downstream document, following `optimization-catalog.md` → `provider-matrix.md` → `cache-strategy.md` → `agent-optimization.md` → `inference-optimization.md` → `quality-gates.md` → `security.md`. Gated by each of those seven documents' own passing readiness verdict. Next in chain: `eval.md` (not generated here, not cascaded into).

**Sources read in full or by targeted section/ID lookup:** `Ent_Agent_LLM_Inference_Opt_Control_Plane_problemstatement.txt` (PS §12, §52.15); `Ent_Agent_LLM_Inference_Opt_Control_Plane_Engineering_Spec.md` (ES §42.15); `architecture.md` (§27, §28, §29, §31, §47.16, NFR-006/009/010/014, OBJ-011, AC-052); `interfaces.md` (§4.2 `explain()`/`ExplanationRecord`, §19, §23, §29); `conventions.md` (§17); `edge-cases.md` (§36 and the H15 hardening entries; EC-066, EC-067, EC-070, EC-076, EC-198, EC-199 verified directly); `scenario-matrix.md` (Domain AC — verified directly, see §38); `optimization-catalog.md`, `provider-matrix.md`, `cache-strategy.md`, `agent-optimization.md`, `inference-optimization.md`, `quality-gates.md`, `security.md` (each consumed for its own already-named metrics, not redefined). Root `CLAUDE.md` re-read for scope/ID/process discipline.

**Scope boundary reminder:** This document owns the telemetry pipeline architecture, metric-to-dashboard mapping, alerting architecture/thresholds, SLO/SLI model, audit/explanation retrieval layer, and cardinality/sampling/retention governance implementation. It does **not** redefine `interfaces.md` §19/§23/§29's schemas, `architecture.md` §31's abstract dashboard-tier/dimension/governance-question lists, `security.md`'s GSP mechanisms, `quality-gates.md`'s methodology, or any other document's already-named metrics — those are cited throughout, never restated as if newly defined here.

---

## 1. Status and Maturity

This document is **Level 0 — RESEARCH / PRE-IMPLEMENTATION**, consistent with every other document in this chain. There is no local production traffic, no deployed telemetry backend, and no measured SLO/SLI history. Accordingly:

- No threshold, retention value, cardinality limit, refresh interval, or SLO in this document is presented as validated, industry-standard, or production-proven unless a specific upstream source is cited for it.
- Every number this document proposes that is not directly stated in an upstream source is tagged `PROPOSED DEFAULT — VALIDATE LOCALLY`.
- Every procedure/methodology this document proposes that is not directly stated in an upstream source is tagged `PROPOSED METHODOLOGY`.
- Where an upstream source already states a concrete rule (e.g., "AUDIT and POLICY_VIOLATION events must be durably written" — `conventions.md` §17.4), that rule is cited as `SOURCE-DEFINED`, not re-derived.

## 2. How to Read This Document

Every numeric or procedural claim carries one of four labels: `SOURCE-DEFINED` (an upstream document states this exactly), `SOURCE-DERIVED` (directly implied by combining multiple source requirements, formulation synthesized here), `PROPOSED METHODOLOGY` (a technique/procedure this document introduces because no source specifies one), or `PROPOSED DEFAULT — VALIDATE LOCALLY` (a specific number this document proposes for the same reason). Do not read any `PROPOSED` label as authoritative — it is a starting point for local validation once an implementation exists.

## 3. Scope Boundary

| Concern | Owner |
|---|---|
| Observability interface schemas (`ControlPlaneLogEntry`, Standard Metrics, `OptimizationSpan`, `AuditRecord`, `ControlPlaneEvent`, `ExplanationRecord`) | `interfaces.md` §19/§23/§29 (cited, not redefined) |
| Dashboard-tier definitions, required dimensions, governance questions (abstract lists) | `architecture.md` §31 / `conventions.md` §17 (cited, not redefined) |
| Token/cost ledger fields and cost model | `architecture.md` §27 (cited, not redefined) |
| Quality methodology | `quality-gates.md` (cited, not redefined) |
| Security/governance mechanisms (SGE/DGE/TMG/HAG/CIS) | `security.md` (cited, not redefined) |
| Provider-specific facts | `provider-matrix.md` (cited, not redefined) |
| Cache-specific metrics/mechanics | `cache-strategy.md` (cited, not redefined) |
| Agent-specific metrics/mechanics | `agent-optimization.md` (cited, not redefined) |
| P5 inference-serving metrics/mechanics | `inference-optimization.md` (cited, not redefined) |
| Benchmark/evaluation methodology | `eval.md` (not yet generated) |
| Capacity/throughput targets | `SCALING.md` (not yet generated) |
| Canonical cross-document requirements traceability | `requirements-traceability.md` (not yet generated) |
| **Telemetry pipeline architecture, metric-to-dashboard mapping, log/trace/event/audit operational integration, aggregation/query model, telemetry enrichment, cardinality governance, metric freshness, telemetry reliability, dashboard implementation model, alerting architecture/thresholds, observability SLO/SLI implementation, telemetry quality checks, observability failure detection, audit/explanation retrieval layer, observability data-governance implementation, dashboard access model, tenant-isolated observability views, measurement-integrity controls, operational observability validation** | **This document** |

Where an upstream document already defines an exact metric name (e.g., `control_plane.cache.hit_rate`, `verifier.pass_rate`, `tmg.schema_staleness_event.count`, the `inference_serving.*` namespace), this document consumes that name. No competing metric name is introduced for a concept that already has one.

## 4. Central Observability Invariant

> **Every optimization decision must be measurable, and every governed decision must produce a retrievable explanation** (`architecture.md` §31/NFR-006, §47.16/NFR-010/H15).

This invariant decomposes into ten preserved distinctions, restated here because every section below depends on them:

1. Measurement is mandatory (NFR-006) — every optimization decision produces telemetry.
2. Audit/explanation retrievability is mandatory where governance requires it (NFR-010/H15/AC-052) — for the six §47.16 decision categories.
3. Default end-user UI presentation of an audit explanation is **not** universally mandatory (`EC-199`) — retrievability and presentation are separate interface decisions; do not conflate them.
4. A required audit/explanation write failure is a **governance failure** and fails closed per `architecture.md` §47.16/`EC-198` — this is the one deliberate exception to this whole chain's fail-open-for-optimization model (root `CLAUDE.md` rule 2). It does **not** generalize: an ordinary metrics/logging/dashboard failure is an operational reliability concern, not a governance fail-closed trigger (see §20).
5. Optimization failure and application failure must not be conflated — an optimization stage that falls back to baseline is not itself an application-level failure.
6. Telemetry failure itself must be observable (§20, §36) — an observability system that cannot report its own health is not trustworthy.
7. Tenant boundaries must never be crossed by observability data (`conventions.md` §13.2; `interfaces.md` §23.3's "Cross-tenant: Events must not be delivered across tenant boundaries").
8. P5 inference-serving measurements remain separable from Layer 1/2 optimization measurements (`inference-optimization.md`'s `inference_serving.*` namespace; `EC-076`/`AC-036`) — cited, not redefined, in §25.
9. Estimated savings must never be represented as verified savings (`EC-067`) — a structural requirement for `OBS-001`, not a UI nice-to-have.
10. Provider-native savings must never be silently attributed to EAIOC-owned optimization (cross-reference `provider-matrix.md`'s provider-native cache/prefix-cache facts and `cache-strategy.md`'s `PROVIDER_NATIVE` cache type boundary — cited, not redefined).

## 5. Observability Architecture (Telemetry Pipeline)

The logical pipeline, expressed as a Control-Plane-owned data flow — provider-agnostic; no specific vendor (OpenTelemetry, Prometheus, Grafana, Kafka, or any other) is mandated by any upstream source, so any vendor named below is an **illustrative implementation example**, not an authoritative requirement:

```
Request
  -> instrumentation (every component invocation, per conventions.md §17.1)
    -> identity/correlation enrichment (tenant_id, request_id, correlation_id, span_id — interfaces.md §19.1)
      -> telemetry generation (metrics + logs + traces + events + audit, produced at the point of decision)
        -> collection (PROPOSED METHODOLOGY: a collector layer local to each component, not source-specified)
          -> validation (§36: required-field/schema-version/tenant-ID checks)
            -> normalization (canonical metric/label naming, per §10)
              -> tenant/security filtering (§18; PII redaction per interfaces.md §19.1's "[REDACTED]" rule)
                -> aggregation (per §10's aggregation-type table)
                  -> durable storage (audit/policy-violation events per conventions.md §17.4; other telemetry per §19's retention rules)
                    -> query layer (PROPOSED METHODOLOGY: the audit/debug retrieval interface in §12)
                      -> dashboards (§26-29)
                        -> alert evaluation (§30-31)
                          -> notification/incident workflow (§30)
```

Five telemetry paths flow through this pipeline and must remain independently identifiable even where they share collection/storage infrastructure:

| Path | Canonical Schema | Converges With | Must Remain Separate From |
|---|---|---|---|
| Metrics | `interfaces.md` §19.2 Standard Metrics | Dashboards, alerting | Audit records (metrics are aggregatable/sampleable; audit records are not, per §16) |
| Logs | `ControlPlaneLogEntry` (§19.1) | Trace correlation (via `span_id`) | Audit records (a log entry is operational, an `AuditRecord` is a governance-tier immutable record — `security.md`'s Fix 3 reconciliation applies here too) |
| Traces | `OptimizationSpan` (§19.3), the End-to-End Trace Correlation Chain (§19.4) | Logs (shared `span_id`/`request_id`) | — |
| Events | `ControlPlaneEvent` (§23.1), Standard Event Types (§23.2) | Alerting (event-triggered alerts), Audit (AUDIT/POLICY_VIOLATION events are durably written per §23.3) | Ordinary metrics (events are discrete occurrences, metrics are continuous measures) |
| Audit/Explainability | `AuditRecord` (§19.5), `ExplanationRecord` (§29.1, INTF-045) | Governed-decision dashboards (§27's "Can we prove the result?" question) | Every other path, structurally — immutable, non-deletable (`interfaces.md` §19.5: "Audit records are immutable and may not be deleted"), never sampled away (§16) |

## 6. Telemetry Types and Responsibilities

Five distinct telemetry object types exist in this framework and must not be collapsed into one generic "telemetry event": **Operational Log** (`ControlPlaneLogEntry`, ephemeral/sampleable, §19.1), **Metric** (`interfaces.md` §19.2, aggregatable, labeled), **Trace Span** (`OptimizationSpan`, §19.3, hierarchical, request-scoped), **Event** (`ControlPlaneEvent`, §23.1, discrete, fan-out to subscribers), and **Audit Record / Explanation** (`AuditRecord` + `ExplanationRecord`, §19.5/§29.1, immutable, governance-tier, never sampled). Each has a distinct retention, durability, and query-access profile (§19, §32).

## 7. Metric Pipeline

`interfaces.md` §19.2's 13 standard metrics are this document's canonical metric contract — consumed here, not redefined:

| Metric Name | Type | Aggregation | Alerting Suitability | Freshness Expectation |
|---|---|---|---|---|
| `control_plane.request.count` | Counter | Sum | High (traffic-anomaly detection) | Near-real-time — `PROPOSED METHODOLOGY` |
| `control_plane.request.latency_ms` | Histogram | Percentile (p50/p95/p99) | High (latency SLO) | Near-real-time |
| `control_plane.tokens.input`/`.output` | Counter | Sum | Medium (cost-acceleration signal, cross-reference `security.md` `GSP-001` SGE) | Near-real-time |
| `control_plane.tokens.avoided` | Counter | Sum | Low (informational savings signal) | Batch acceptable |
| `control_plane.cost.estimated`/`.saved` | Counter | Sum | High (feeds `OBS-001`'s savings distinction — §27) | Near-real-time for `.estimated`; batch acceptable for `.saved` once verified |
| `control_plane.cache.hit_rate` | Gauge | Ratio | Medium (cache-degradation signal) | Near-real-time |
| `control_plane.stage.success_rate`/`.fallback_rate` | Gauge | Ratio | High (fallback-rate alert, §31) | Near-real-time |
| `control_plane.quality.score` | Histogram | Percentile | High (quality-regression signal, cross-reference `quality-gates.md`) | Near-real-time |
| `control_plane.agent.iterations` | Histogram | Percentile | Medium (loop-waste signal, cross-reference `agent-optimization.md` `AL-002`) | Near-real-time |
| `control_plane.tool.calls_avoided` | Counter | Sum | Low | Batch acceptable |

Where a **derived metric** is necessary (a KPI not directly one of the 13 above), it is explicitly marked `DERIVED METRIC` with its source metrics and formula shown, and its formula is classified `SOURCE-DEFINED` (e.g., `architecture.md` §27.3's `Savings % = Net Savings / Baseline Cost x 100`), `SOURCE-DERIVED`, or `PROPOSED METHODOLOGY`:

- **DERIVED METRIC — `governance.savings_report.verified_pct`** (`EC-067`'s own Observability field, `SOURCE-DEFINED`): `verified_savings / (verified_savings + estimated_savings)`, both terms drawn from `architecture.md` §27's `cost.net_savings` split by `verification_status` (`optimization-catalog.md` §27's `UNVERIFIED`/`VERIFIED` distinction — cited, not redefined here).
- **DERIVED METRIC — fallback-rate-by-tenant** (`PROPOSED METHODOLOGY`): `control_plane.stage.fallback_rate` grouped by `tenant_id`, to detect a tenant-scoped degradation the global rate would mask.

Existing per-document metrics already named upstream and consumed (not re-derived) here include: `tmg.schema_staleness_event.count` (`security.md` `GSP-003`), `verifier.pass_rate`/`verifier.escalations_triggered.count`/`verifier.acceptance_rate_drift` (`agent-optimization.md` `AR-004`), the `inference_serving.*` namespace (`inference-optimization.md`, all 11 `INFOPT-NNN` entries), `explainability.audit_write_failure.count`/`explainability.stage_blocked_due_to_audit_failure.count` (`EC-198`'s own Observability field), `audit.reversibility_write_failed.count` (`EC-066`'s own Observability field), `ledger.unverified_estimate.count` (`EC-067`'s own Observability field).

### 7.1 Success-metric carrier map (added Stage 4, 2026-12-21; `architecture.md` §40 against the interfaces)

`architecture.md` §40 lists 47 success metrics in seven categories. This table records, for each, what actually carries it. "CARRIED" means a field of `architecture.md` §27.1 (all of which `interfaces.md` INTF-047 holds, 58 fields) or a §19.2 metric or §23.2 event; "§27.2 ONLY" means the field is defined by `architecture.md` §27.2 but **no `interfaces.md` schema carries it** (INTF-047 holds the §27.1 fields only); "DERIVED" and "PARTIAL" are as stated. Nothing here defines a metric, a field or a formula, and no unit or aggregation window is asserted where the sources give none. Whether a metric is mandatory is governed by the cited source, not by this table.

| Category | §40 metric | Carrier (source names as read) | Status |
|---|---|---|---|
| Token efficiency | Input token reduction | `tokens.raw_input` against `tokens.sanitized`, `tokens.query_compressed`, `tokens.uncached_input` (§27.1) | CARRIED (INTF-047 `input` group; reduction is derived) |
| Token efficiency | Output token reduction | `tokens.raw_output` against `tokens.optimized_output` | CARRIED (`output` group; derived) |
| Token efficiency | Context token reduction | `tokens.context`, `tokens.pruned`, `tokens.context_compressed` | CARRIED (derived) |
| Token efficiency | Duplicate-token reduction | `tokens.deduplicated` | CARRIED |
| Token efficiency | Tool-output reduction | `tools.output_tokens`, `tools.filtered_tokens` | CARRIED |
| Token efficiency | Tokens reused through caching | `cache.reused_tokens`, `tokens.cached_input` | CARRIED |
| Inference efficiency | Model calls avoided | `agent.avoided_model_calls` (§27.2 only); §27.1 has no model-call-avoided counter | §27.2 ONLY (no interface carrier) |
| Inference efficiency | Tool calls avoided | `tools.calls_avoided`; `control_plane.tool.calls_avoided` (§19.2) | CARRIED |
| Inference efficiency | Agent steps avoided | `workflow.steps_skipped` | CARRIED |
| Inference efficiency | Early exits | `workflow.early_exits` | CARRIED |
| Inference efficiency | Routing to lower-cost models | `model.selected`, `model.candidate`, `model.routing_decision`; "lower-cost" needs a price comparison | CARRIED (derived) |
| Inference efficiency | Reasoning budget reduction | `model.reasoning_budget`, `model.reasoning_tokens`; reduction is against a baseline | CARRIED (derived) |
| Cost efficiency | Cost/request | `cost.total_optimized` | CARRIED |
| Cost efficiency | Cost/workflow | `outcome.cost_per_agent_workflow` (§27.2) | §27.2 ONLY |
| Cost efficiency | Cost/user/team | `cost.total_optimized` grouped by an authorization-gated dimension (§14) | DERIVED |
| Cost efficiency | Cost/business transaction | No field or dimension named in §27 or `interfaces.md` | NO CARRIER FOUND |
| Cost efficiency | Total monthly cost | Sum of `cost.total_optimized` over a window | DERIVED |
| Cost efficiency | Total annual cost | Sum of `cost.total_optimized` over a window | DERIVED |
| Cost efficiency | Net savings | `cost.net_savings` | CARRIED |
| Cost efficiency | ROI | No overall ROI definition; `cache.roi` and `context.roi` (§27.2) are narrower | NO CARRIER FOUND (overall) |
| Performance | Latency | `perf.e2e_latency_ms`; `control_plane.request.latency_ms` (§19.2) | CARRIED |
| Performance | TTFT | `perf.ttft_ms` | CARRIED |
| Performance | Throughput | No ledger field or §19.2 metric; a capacity measure (`SCALING.md`) | NO CARRIER FOUND |
| Quality | Accuracy | `quality.correctness_score` | CARRIED |
| Quality | Factuality | No distinct field (`QG-004` has none) | NO CARRIER FOUND |
| Quality | Relevance | `quality.relevance_score` | CARRIED |
| Quality | Task completion | `quality.user_task_score` approximates it; no named completion field | PARTIAL |
| Quality | Schema compliance | `quality.schema_compliance` | CARRIED |
| Quality | User satisfaction | `quality.user_task_score` is a task score, not a satisfaction measure | PARTIAL |
| Governance | Policy violations | `POLICY_VIOLATION` event (§23.2) | CARRIED (event) |
| Governance | Cache isolation failures | No event type or metric verified in this pass | NO CARRIER FOUND (not verified further) |
| Governance | Optimization failures | `control_plane.stage.success_rate` (§19.2) | CARRIED |
| Governance | Fallback rate | `control_plane.stage.fallback_rate` (§19.2) | CARRIED |
| Governance | Unverified accounting | INTF-047 `verified`; `governance.savings_report.verified_pct` (§7 above) | CARRIED |
| Governance | Regression rate | `RegressionReport` is undefined (`SOURCE-GAP-EVAL-01`) | NO CARRIER FOUND |
| Control-plane effectiveness | Optimization decision accuracy | None | NO CARRIER FOUND |
| Control-plane effectiveness | Optimization overhead | `optim.compute_cost`, `optim.latency_ms` (§27.2) | §27.2 ONLY |
| Control-plane effectiveness | Net optimization savings | `optim.net_inference_savings` (§27.2) | §27.2 ONLY |
| Control-plane effectiveness | Cost per successful outcome | `outcome.cost_per_successful_outcome` (§27.2) | §27.2 ONLY |
| Control-plane effectiveness | Context utility/token | `context.utility_per_token` (§27.2) | §27.2 ONLY |
| Control-plane effectiveness | Tool-call ROI | `agent.tool_call_roi` (§27.2); `ToolInvocationEstimate.roi` is a pre-call estimate (§10.3) | §27.2 ONLY |
| Control-plane effectiveness | Sub-agent ROI | `agent.subagent_roi` (§27.2) | §27.2 ONLY |
| Control-plane effectiveness | Cache ROI | `cache.roi` (§27.2) | §27.2 ONLY |
| Control-plane effectiveness | Cache miss diagnosis rate | `cache.miss_causes` (§27.2) | §27.2 ONLY |
| Control-plane effectiveness | Reversible-recovery success rate | `ReversibilityRecord` exists; no rate metric | NO CARRIER FOUND |
| Control-plane effectiveness | Policy adaptation success rate | None (`EL-004` is not wired to a metric) | NO CARRIER FOUND |
| Control-plane effectiveness | Quality-constrained cost frontier | `architecture.md` §4 requires exposing it; no field or formula | NO CARRIER FOUND |

**Totals (47):** CARRIED 22, DERIVED 3, PARTIAL 2, §27.2 ONLY 10, NO CARRIER FOUND 10. The ten §27.2-only metrics depend on 38 extended ledger fields (§27.2) that have no interface schema (gap `INTF-LEDGER-EXT`, `interfaces.md` §28.1); the ten with no carrier are open design questions (gap `OBS-SUCCESSMETRIC-CARRIERS`), not a claim that they are unnecessary. Where a metric is built from `architecture.md` §27 fields, the P0 producer (`REM-P0.1.B-04`, not integrated) can evidence only 10 of the 58 fields from real inputs and every real-input entry is `verified = false`, so none of these metrics is produced as a verified figure today.

### 7.2 Resolution of the metrics that §7.1 left without a carrier (Stage 4, 2026-12-21)

For the 22 metrics §7.1 marked "§27.2 only", "partial" or "no carrier", this table gives the resolution the sources support, using `interfaces.md` §28.1.1 for the extended fields. "CARRIER LOCATED" and "DERIVABLE" mean a field, event or formula already exists in a source; "NEEDS DEFINITION" means the metric is named by the architecture but its meaning, boundary or formula is stated nowhere, so none is invented here; the last column names who must supply it. None of these metrics is produced today (§7.1).

| §40 metric | §7.1 status | Resolution | Basis | Needs from |
|---|---|---|---|---|
| Model calls avoided | §27.2 only | NEEDS DEFINITION | `agent.avoided_model_calls` has no home (§28.1.1); cache hits and skipped steps are carried but no source states that they sum to it | Architect |
| Cost/workflow | §27.2 only | NEEDS DEFINITION | needs a workflow boundary and an outcome definition; `outcome.cost_per_agent_workflow` has no home | Architect |
| Optimization overhead | §27.2 only | CARRIER LOCATED | `NetOptimizationValue.optimization_compute_cost`, `added_latency_ms` (§43.14); decision-level, not a ledger column | — |
| Net optimization savings | §27.2 only | DERIVABLE | `NetOptimizationValue` fields with the §27.3 Net Savings formula (source-defined) | — |
| Cost per successful outcome | §27.2 only | NEEDS DEFINITION | depends on one undefined notion, "successful outcome" (shared with the other four `outcome.*` fields and with Task completion) | Product Owner / Architect |
| Context utility/token | §27.2 only | CARRIER LOCATED | `ContextItem.utility_score`; that it equals utility per token is not stated | — |
| Tool-call ROI | §27.2 only | PARTIAL CARRIER | `ToolInvocationEstimate.roi` is a pre-call estimate; a realized ROI has no field | Architect |
| Sub-agent ROI | §27.2 only | CARRIER LOCATED | sub-agent cost block with `roi` in §12.2 (`SubAgentResultHandoff`) | — |
| Cache ROI | §27.2 only | NEEDS DEFINITION | `cache.roi` has no home; `CacheEntry.write_cost`/`read_cost` are inputs, formula unstated | Architect |
| Cache miss diagnosis rate | §27.2 only | CARRIER LOCATED | `CacheLookupResult.miss_reason` and the `CACHE_MISS` event; the rate by reason is derived from them | — |
| Task completion | partial | NEEDS DEFINITION | `quality.user_task_score` approximates `QG-002`; no distinct completion field | Architect |
| User satisfaction | partial | NEEDS DEFINITION | `QG-008` takes an application-supplied signal that `ValidatorSpec.validator_type` has no value for (recorded in `quality-gates.md`); no ledger field | Architect |
| Cost/business transaction | no carrier | NEEDS DEFINITION | a product dashboard metric (`architecture.md` §31.1) with no grouping dimension in §14's required dimensions or in the request | Architect |
| ROI (overall) | no carrier | NEEDS DEFINITION | named for the Product/Operations dashboard; no overall formula in any source (only `cache.roi`, `context.roi`) | Product Owner |
| Throughput | no carrier | DERIVED | rate of `control_plane.request.count` (§19.2) over a window; the window is not specified by any source | — |
| Factuality | no carrier | NEEDS DEFINITION | `QG-004` has a methodology but `ValidationResult` returns one aggregate `score` and the ledger `quality` group has no factuality field | Architect |
| Cache isolation failures | no carrier | CARRIER LOCATED (PROPOSED) | `CACHE_ISOLATION_VIOLATION` event type (`interfaces.md` §23.4, proposed, not registered); corrects the §7.1 row | — |
| Regression rate | no carrier | BLOCKED | `RegressionReport` is undefined (`SOURCE-GAP-EVAL-01`) | — |
| Optimization decision accuracy | no carrier | NEEDS DEFINITION | needs a ground truth for "correct decision"; defined nowhere | Product Owner |
| Reversible-recovery success rate | no carrier | NEEDS DEFINITION | `ReversibilityRecord` exists, but none of the 14 events of §42.14 or the §23.2 events reports a restore outcome | Architect |
| Policy adaptation success rate | no carrier | NEEDS DEFINITION | `EL-004` produces policy updates; no event or definition of "success" | Architect |
| Quality-constrained cost frontier | no carrier | NEEDS DEFINITION | `architecture.md` §4 requires exposing it; per-request `quality.*`, `cost.*`, `perf.*` are carried but the aggregation (which points, which window) is unstated | Architect |

**Shared definitions the sources do support (Stage 4 continuation 3).** Reading the Problem Statement against the four shared causes named after the totals below changes two of them from undefined to defined at concept level, and leaves two undefined. (1) *Successful outcome*: Problem Statement `OI-005` (§33) requires the outcome metrics (cost per successful answer, workflow, resolved task and coding task; tokens, and model and tool calls, per successful outcome) and states that "a token reduction that lowers task success must not be considered a win"; `QG-002` (Task completion) supplies the measurable criterion, binary in most cases, that the task's stated completion criterion was satisfied. So an outcome is successful when its task-completion criterion is met. **Not defined:** the task boundary, the "verified" qualifier of `outcome.cost_per_verified_answer`, and how a partial completion counts. `OI-005` also names *model and tool calls per successful outcome*, which `architecture.md` §27.2 does not list. (3) *Context ROI*: `OI-004` defines it conceptually as `Context Utility / Context Cost`, with the formula "configurable and benchmark-driven"; this covers `context.roi`, not the overall or cache ROI. Still undefined by any source: (2) the business-transaction and workflow grouping dimension, and (4) a per-dimension quality result (`ValidationResult` returns one aggregate `score`). None of these is turned into a formula here.

**Totals (22):** CARRIER LOCATED 5 (one only proposed), PARTIAL CARRIER 1, DERIVABLE or DERIVED 2, BLOCKED 1, NEEDS DEFINITION 13. Combined with §7.1 (25 already carried or derived), 32 of the 47 §40 metrics now have a located or derivable source, 1 has a partial carrier, 13 need a definition and 1 is blocked (32+1+13+1 = 47). The definitions fall into four shared causes, so four decisions resolve most of them: (1) what a "successful outcome" is (five `outcome.*` fields, Cost per successful outcome, Task completion); (2) a grouping dimension for business transaction and workflow; (3) one ROI definition (overall, cache); (4) a per-dimension quality result (Factuality, User satisfaction) in place of the single `ValidationResult.score`.

### 7.3 Unit, attribution, denominator and prerequisite rules for the supported metrics (Stage 4 continuation 4, 2026-12-21)

These rules apply to the 32 metrics of §7.1 and §7.2 that have a located or derivable source. Each is taken from a cited source; where a source is silent the rule says so and no value is supplied.

| Aspect | Rule | Source |
|---|---|---|
| Token units | Integer token counts | `conventions.md` §3.6, §5.2 |
| Money units | Float in the entry's `currency`; amounts in different currencies are never summed; an entry whose `currency` is the placeholder `"unknown"` is excluded from money totals | `conventions.md` §3.6, §5.2; `interfaces.md` §28.1 |
| Time units | Milliseconds (`*_ms`); `ttft_ms` is an integer | `interfaces.md` §28.1 (HD-3) |
| Quality scores | Float; the [0, 1] scale is fixed only for `semantic_preservation`; the others have no stated scale | `interfaces.md` §28.1 (HD-3) |
| Measured versus estimated | A cost, token or savings figure is reported as measured only from a ledger entry with `verified = true`; everything else is reported as estimated or unverified, never merged into the measured figure | root rule 5; `conventions.md` §14.1 item 4; §7 derived metric `verified_pct` |
| Baseline | A reduction needs a baseline for the same request (`cost.baseline_estimated`, or a BASELINE run, `eval.md` §15); with no baseline the reduction is unmeasurable, not zero | `architecture.md` §27.3; `interfaces.md` §18 |
| Reduction and its denominator | Reduction is baseline minus optimized for one request. A percentage uses the baseline as denominator; only `Savings % = Net Savings / Baseline Cost x 100` is stated by a source (`architecture.md` §27.3); the token-reduction percentages quoted by the Problem Statement are baseline-denominated reference figures, not formulas | `architecture.md` §27.3; PS §16 |
| Aggregation | Counters aggregate by sum. A ratio over a window is the ratio of the window's sums, not the mean of per-request ratios (`PROPOSED METHODOLOGY`: it avoids weighting small requests equally); the window itself is specified by no source and is chosen per dashboard | §7 table; `PROPOSED METHODOLOGY` |
| Attribution | Tenant, application, model, provider and time are mandatory dimensions; workflow, agent, user or team, prompt type and intent are conditional query or grouping dimensions, with the label and cardinality rules of §14 and §15; a metric of §19.2 carries the labels listed in that table | §14, §15; `interfaces.md` §19.2 |
| Correlation | By `request_id` (ledger, events, spans); events have no span id (§10.2) | §10.2 |
| Not computed | A metric marked NEEDS DEFINITION or BLOCKED in §7.2 is not computed or displayed until its definition exists | §7.2 |

None of the 32 is produced as a verified figure today (§7.1). With these rules, the 32 supported metrics are specified to the extent the sources allow; the remaining 15 are 13 that depend on four shared definitions (task boundary and "verified" qualifier, business-transaction dimension, overall ROI, per-dimension quality result), 1 with only a partial carrier (realized tool-call ROI) and 1 blocked by `SOURCE-GAP-EVAL-01` (32+13+1+1 = 47). `OBS-SUCCESSMETRIC-CARRIERS` therefore stays PARTIALLY CLOSED for those 15 only.

## 8. Logging Pipeline

`conventions.md` §17.2's log-level table is `SOURCE-DEFINED` and consumed verbatim: DEBUG (internal state, off in production by default), INFO (normal decisions, cache hits, model selections), WARNING (fallback triggered, quality degraded, near-threshold), ERROR (stage failure, policy violation, security check failure), CRITICAL (security breach, irrecoverable failure, data integrity issue). Every log entry carries the 11 `ControlPlaneLogEntry` fields (§19.1) — this document adds no new required field. Sensitive fields are redacted to `[REDACTED]` at the point of log generation, per §19.1's own rule — this document does not redefine the redaction mechanism (owned by `security.md`'s DGE/`GSP-002`), only consumes its output.

## 9. Distributed Tracing Pipeline

`conventions.md` §17.1's mandatory-tracing rule is `SOURCE-DEFINED`: every component invocation emits an `OptimizationSpan`; the end-to-end chain (`interfaces.md` §19.4) is navigable via `request_id` + `span_id` with no gaps, and a break in the chain is a convention violation. This document's pipeline responsibility is the trace-continuity **monitoring** layer built on top of that mandatory contract (§14) — it does not redefine `OptimizationSpan`'s schema or the chain itself. Span lifecycle events this document's pipeline must handle: creation, propagation to child spans (sub-agent spawns, tool calls, provider calls — cross-reference `agent-optimization.md`'s `AL-004`/`AL-005`), asynchronous boundaries, retries, cancellations, fallbacks (`status: FALLBACK`), and terminal outcomes (`status: OK` / `ERROR`).

## 10. Event Pipeline

`interfaces.md` §23's 14 Standard Event Types and its Event Delivery Requirements table (§23.3) are `SOURCE-DEFINED` and consumed verbatim — this document does not add a new standard event type. `AUDIT` and `POLICY_VIOLATION` events are durably written and replayable (append-only store); events never cross `tenant_id` boundaries; event payloads never carry raw PII. This document's pipeline responsibility is fan-out delivery to dashboard/alert consumers, idempotent consumption (duplicate-delivery handling — `PROPOSED METHODOLOGY`, since no source specifies an exact idempotency-key scheme for event consumption), and a dead-letter/recovery path for undeliverable durable events (`PROPOSED METHODOLOGY`).

### 10.1 Event-to-interface map (Stage 4 continuation 3, 2026-12-21; new gap `OBS-EVENT-COVERAGE`)

The statement above was accurate for `interfaces.md` §23.2 at generation, but the interface set has since grown: 43 event types are registered (14 standard in §23.2, 14 execution-truth events in §42.14, 15 governance events in §43.11), and four more are proposed and unregistered in §23.4. This table lists each with its defining section and whether this document maps it to any dashboard, alert, audit or metric. It defines no event, payload or consumer; where the sources are silent the cell says so.

The event-source labels in the two event tables of this section follow the corrected `interfaces.md` §23.2 (Stage 4 continuation 12; DERIVED by documented precedence from `architecture.md` §10–13; labels only, no event added or changed; the original legacy label is kept in parentheses).

| Event type | Source component | Defined in | Status | In this document | Durability |
|---|---|---|---|---|---|
| `CACHE_HIT` | T1.6/T1.7 cache (was `T2.x-CACHE`) | §23.2 | registered | named in this document | not stated |
| `CACHE_MISS` | T1.6/T1.7 cache (was `T2.x-CACHE`) | §23.2 | registered | named in this document | not stated |
| `CACHE_INVALIDATED` | T1.6/T1.7 cache (was `T2.x-CACHE`) | §23.2 | registered | named in this document | not stated |
| `CONTEXT_PRUNED` | T1.9 Context Pruner (was `T1.x-PRUNER`) | §23.2 | registered | named in this document | not stated |
| `CONTEXT_COMPRESSED` | T1.8 Context Compressor (was `T1.x-COMPRESSOR`) | §23.2 | registered | no mapping stated | not stated |
| `MODEL_SELECTED` | T0.1 Model Router (was `T3.x-ROUTER`) | §23.2 | registered | named in this document | not stated |
| `MODEL_ESCALATED` | Model cascade, ARCH §13.4 (no T-identifier; was `T3.x-CASCADE`) | §23.2 | registered | named in this document | not stated |
| `TOOL_INVOKED` | TE.x-EXECUTOR | §23.2 | registered | named in this document | not stated |
| `TOOL_SKIPPED` | TE.x-EXECUTOR | §23.2 | registered | named in this document | not stated |
| `AGENT_EARLY_EXIT` | AL.x-LOOP | §23.2 | registered | no mapping stated | not stated |
| `SUB_AGENT_SPAWNED` | AL.x-SPAWN | §23.2 | registered | no mapping stated | not stated |
| `QUALITY_VIOLATION` | QV.x-VALIDATOR | §23.2 | registered | no mapping stated | not stated |
| `POLICY_VIOLATION` | POLICY-ENFORCER | §23.2 | registered | named in this document | durable (§23.3) |
| `PROVIDER_UNAVAILABLE` | T0.1 Model Router (was `T3.x-ROUTER`) | §23.2 | registered | no mapping stated | not stated |
| `EXECUTION_ADMITTED` | ESM | §42.14 | registered | no mapping stated | not stated |
| `EXECUTION_SUPERSEDED` | SPM | §42.14 | registered | no mapping stated | not stated |
| `EXECUTION_SUSPENDED` | ESM | §42.14 | registered | no mapping stated | not stated |
| `EXECUTION_RESUMED` | RCO | §42.14 | registered | no mapping stated | not stated |
| `EXECUTION_TERMINAL` | ESM | §42.14 | registered | no mapping stated | not stated |
| `CONTEXT_TIER_VIOLATION` | CIG | §42.14 | registered | no mapping stated | not stated |
| `CONTEXT_EXPANDED` | CEC | §42.14 | registered | no mapping stated | not stated |
| `CONTEXT_EXPANSION_BLOCKED` | CEC | §42.14 | registered | no mapping stated | not stated |
| `PERMISSION_SCOPE_REDUCED` | PRV | §42.14 | registered | no mapping stated | not stated |
| `POLICY_REVALIDATION_REQUIRED` | DPE | §42.14 | registered | no mapping stated | not stated |
| `MODEL_FAILOVER_ACTIVATED` | CAR | §42.14 | registered | no mapping stated | not stated |
| `STALE_RESULT_REJECTED` | SRP | §42.14 | registered | no mapping stated | not stated |
| `CHECKPOINT_WRITTEN` | CPM | §42.14 | registered | no mapping stated | not stated |
| `RECONCILIATION_FAILED` | RE | §42.14 | registered | no mapping stated | not stated |
| `BUDGET_THROTTLED` | SGE | §43.11 | registered | no mapping stated | not stated |
| `BUDGET_HALTED` | SGE | §43.11 | registered | no mapping stated | not stated |
| `RUNAWAY_COST_DETECTED` | SGE | §43.11 | registered | no mapping stated | not stated |
| `DATA_CLASSIFIED_SENSITIVE` | DGE | §43.11 | registered | no mapping stated | not stated |
| `DELETION_PROPAGATED` | DGE | §43.11 | registered | no mapping stated | not stated |
| `TOOL_TRUST_QUARANTINED` | TMG | §43.11 | registered | no mapping stated | not stated |
| `APPROVAL_REQUESTED` | HAG | §43.11 | registered | no mapping stated | not stated |
| `APPROVAL_RESOLVED` | HAG | §43.11 | registered | no mapping stated | not stated |
| `CONTENT_SCREENING_REJECTED` | CIS | §43.11 | registered | no mapping stated | not stated |
| `CONTENT_SCREENING_UNAVAILABLE` | CIS | §43.11 | registered | no mapping stated | not stated |
| `FEASIBILITY_TIER_DECLARED` | FTR | §43.11 | registered | no mapping stated | not stated |
| `FEASIBILITY_TIER_DOWNGRADED` | FTR | §43.11 | registered | no mapping stated | not stated |
| `CROSS_EXECUTION_CONFLICT` | XEC | §43.11 | registered | no mapping stated | not stated |
| `OPTIMIZATION_DEPTH_SHED` | SPC | §43.11 | registered | no mapping stated | not stated |
| `VERIFIER_DRIFT_DETECTED` | VCL | §43.11 | registered | no mapping stated | not stated |
| `IDENTITY_RESOLUTION_FAILED` | Trusted Identity and Tenant Scope Resolution | §23.4 | PROPOSED, not registered | no mapping stated | not stated |
| `TENANT_SCOPE_MISMATCH` | Trusted Identity and Tenant Scope Resolution | §23.4 | PROPOSED, not registered | no mapping stated | not stated |
| `CONTEXT_SCOPE_VIOLATION` | The verifying operation boundary | §23.4 | PROPOSED, not registered | no mapping stated | not stated |
| `CACHE_ISOLATION_VIOLATION` | T1.6/T1.7 cache (was `T2.x-CACHE`) | §23.4 | PROPOSED, not registered | named in this document | not stated |

**Result:** 10 of 47 event types are named anywhere in this document; **37 have no stated consumer** (no dashboard tile, alert, audit mapping or metric derivation), including every execution-truth and governance event (`EXECUTION_*`, `CONTEXT_*` beyond pruning, `BUDGET_*`, `DELETION_PROPAGATED`, `TOOL_TRUST_QUARANTINED`, `APPROVAL_*`, `CONTENT_SCREENING_*`, `CROSS_EXECUTION_CONFLICT`, `VERIFIER_DRIFT_DETECTED`) and the standard events `AGENT_EARLY_EXIT`, `SUB_AGENT_SPAWNED`, `QUALITY_VIOLATION`, `PROVIDER_UNAVAILABLE` and `CONTEXT_COMPRESSED`. Several have a metric in the governance documents instead (for example `tmg.schema_staleness_event.count` in `security.md`), which is consumed here at the metric level, so a missing event mapping is not a missing capability, but the event-to-metric derivation is stated nowhere. Only `POLICY_VIOLATION` and `AUDIT` events have a durability rule in §23.3; no source says whether the governance events (for example `BUDGET_HALTED`, `APPROVAL_RESOLVED`, `CONTENT_SCREENING_REJECTED`) must be durable, although several record security decisions. The four §23.4 events are unattributable or tenant-scope events whose destination is blocked by `SOURCE-GAP-EXECPLAN-49` (`OBS-TSC-EVENTS`) and are not mapped. Separately, the `AuditRecord.action` values cited in §27 (`CONTEXT_PRUNED`, `CONTEXT_ADMITTED`, `STAGE_SKIPPED`) are illustrative: `AuditRecord.action` and `event_type` are free strings with no registry, `CONTEXT_PRUNED` is an event type rather than an action, and `CONTEXT_ADMITTED` and `STAGE_SKIPPED` are defined nowhere. **Needs from the Architect:** which events each dashboard tier and alert consumes, which governance events are durable, and an action registry for `AuditRecord`; none is decided here.

### 10.2 Common event contract and per-event payloads (Stage 4 continuation 4, 2026-12-21; completes the `OBS-EVENT-COVERAGE` mapping)

**Common carrier and rules, which apply to all 47 events and are stated once.** Carrier: `ControlPlaneEvent` (`interfaces.md` §23.1: `event_id`, `event_type` as a free string, `event_source`, `timestamp`, `request_id`, `tenant_id`, `payload`, `schema_version`). *Tenant attribution:* every event carries `tenant_id`, and §23.3 forbids cross-tenant delivery; the four §23.4 events are unattributable or violation events with a destination blocked by `SOURCE-GAP-EXECPLAN-49`. *Correlation:* the carrier has `request_id` only; it has no `span_id`, `parent_span_id` or `correlation_id` (`interfaces.md` §1.10: every interface request and response carries them, so `ControlPlaneEvent` is nonconformant to §1.10; it also lacks `organization_id`, which §1.12 requires, and is covered only by the §27.3 catch-all, `SOURCE-GAP-EXECPLAN-51`), and `execution_id` appears only inside the payload of some events (column below), so an event cannot be joined to a trace span or an execution except through payload content. *Privacy:* §23.3 says payloads must not include raw PII; no source classifies any payload key, and the column "free text" flags keys whose names suggest free-form content that could carry sensitive text. *Retention and deletion:* §31.4's retention table has no row for events and `DataSurface` (§43.2) does not list events, so neither a retention period nor erasure behaviour is defined for them. *Durability, ordering, replay:* §23.3 states best-effort ordering within `request_id`, replay for audit events, and durability for `AUDIT` and `POLICY_VIOLATION` only; no other event type has a durability rule. *Delivery consumers:* fan-out to multiple subscribers (§23.3); which subscriber is a dashboard, alert or audit sink is not stated for any event, and §10.1 shows which events this document names.

| Event type | Producer (as registered) | Defined in | Payload keys as registered | `execution_id` in payload | Possible free text in payload |
|---|---|---|---|---|---|
| `CACHE_HIT` | T1.6/T1.7 cache (was `T2.x-CACHE`) | §23.2 (registered) | cache_type, similarity_score | no | no |
| `CACHE_MISS` | T1.6/T1.7 cache (was `T2.x-CACHE`) | §23.2 (registered) | miss_reason, cache_type | no | no |
| `CACHE_INVALIDATED` | T1.6/T1.7 cache (was `T2.x-CACHE`) | §23.2 (registered) | key, reason, cascade_count | no | yes: reason |
| `CONTEXT_PRUNED` | T1.9 Context Pruner (was `T1.x-PRUNER`) | §23.2 (registered) | tokens_removed, quality_impact | no | no |
| `CONTEXT_COMPRESSED` | T1.8 Context Compressor (was `T1.x-COMPRESSOR`) | §23.2 (registered) | tokens_before, tokens_after, ratio | no | no |
| `MODEL_SELECTED` | T0.1 Model Router (was `T3.x-ROUTER`) | §23.2 (registered) | model_id, reason, confidence | no | yes: reason |
| `MODEL_ESCALATED` | Model cascade, ARCH §13.4 (no T-identifier; was `T3.x-CASCADE`) | §23.2 (registered) | from_model, to_model, trigger | no | yes: trigger |
| `TOOL_INVOKED` | TE.x-EXECUTOR | §23.2 (registered) | tool_id, cached, filtered | no | no |
| `TOOL_SKIPPED` | TE.x-EXECUTOR | §23.2 (registered) | tool_id, reason, expected_gain | no | yes: reason |
| `AGENT_EARLY_EXIT` | AL.x-LOOP | §23.2 (registered) | reason, tokens_saved, iteration | no | yes: reason |
| `SUB_AGENT_SPAWNED` | AL.x-SPAWN | §23.2 (registered) | spawn_id, objective, cost_estimate | no | yes: objective |
| `QUALITY_VIOLATION` | QV.x-VALIDATOR | §23.2 (registered) | violation_type, fallback_action | no | yes: violation_type |
| `POLICY_VIOLATION` | POLICY-ENFORCER | §23.2 (registered) | policy_id, rule_id, severity | no | no |
| `PROVIDER_UNAVAILABLE` | T0.1 Model Router (was `T3.x-ROUTER`) | §23.2 (registered) | provider_id, fallback_triggered | no | no |
| `EXECUTION_ADMITTED` | ESM | §42.14 (registered) | execution_id, request_id, tenant_id | yes | no |
| `EXECUTION_SUPERSEDED` | SPM | §42.14 (registered) | old_execution_id, new_execution_id, reason | yes | yes: reason |
| `EXECUTION_SUSPENDED` | ESM | §42.14 (registered) | execution_id, cause, suspension_substate | yes | yes: cause |
| `EXECUTION_RESUMED` | RCO | §42.14 (registered) | execution_id, resume_from_step, steps_skipped | yes | no |
| `EXECUTION_TERMINAL` | ESM | §42.14 (registered) | execution_id, terminal_state, reason | yes | yes: reason |
| `CONTEXT_TIER_VIOLATION` | CIG | §42.14 (registered) | execution_id, item_id, tier, action_blocked | yes | yes: action_blocked |
| `CONTEXT_EXPANDED` | CEC | §42.14 (registered) | execution_id, item_id, new_token_cost | yes | no |
| `CONTEXT_EXPANSION_BLOCKED` | CEC | §42.14 (registered) | execution_id, tokens_needed, tokens_available | yes | no |
| `PERMISSION_SCOPE_REDUCED` | PRV | §42.14 (registered) | execution_id, identity_id, invalidated_cache_count | yes | no |
| `POLICY_REVALIDATION_REQUIRED` | DPE | §42.14 (registered) | execution_id, from_version, to_version, action | yes | no |
| `MODEL_FAILOVER_ACTIVATED` | CAR | §42.14 (registered) | execution_id, from_model, to_model, reason | yes | yes: reason |
| `STALE_RESULT_REJECTED` | SRP | §42.14 (registered) | execution_id, cache_type, item_ids, reason | yes | yes: reason |
| `CHECKPOINT_WRITTEN` | CPM | §42.14 (registered) | execution_id, checkpoint_id, steps_completed | yes | no |
| `RECONCILIATION_FAILED` | RE | §42.14 (registered) | execution_id, failed_checks, stage_blocked | yes | no |
| `BUDGET_THROTTLED` | SGE | §43.11 (registered) | scope_type, scope_id, remaining_budget | no | no |
| `BUDGET_HALTED` | SGE | §43.11 (registered) | scope_type, scope_id, circuit_breaker_id | no | no |
| `RUNAWAY_COST_DETECTED` | SGE | §43.11 (registered) | scope_id, acceleration_factor | no | no |
| `DATA_CLASSIFIED_SENSITIVE` | DGE | §43.11 (registered) | item_id, classification | no | no |
| `DELETION_PROPAGATED` | DGE | §43.11 (registered) | deletion_id, surfaces_cleared | no | no |
| `TOOL_TRUST_QUARANTINED` | TMG | §43.11 (registered) | tool_id, reason | no | yes: reason |
| `APPROVAL_REQUESTED` | HAG | §43.11 (registered) | approval_id, action_id, risk_tier | no | no |
| `APPROVAL_RESOLVED` | HAG | §43.11 (registered) | approval_id, status, approver_id | no | no |
| `CONTENT_SCREENING_REJECTED` | CIS | §43.11 (registered) | item_id, source, severity | no | no |
| `CONTENT_SCREENING_UNAVAILABLE` | CIS | §43.11 (registered) | item_id, source | no | no |
| `FEASIBILITY_TIER_DECLARED` | FTR | §43.11 (registered) | platform_id, tier | no | no |
| `FEASIBILITY_TIER_DOWNGRADED` | FTR | §43.11 (registered) | platform_id, from_tier, to_tier | no | no |
| `CROSS_EXECUTION_CONFLICT` | XEC | §43.11 (registered) | resource_id, conflicting_execution_ids | yes | no |
| `OPTIMIZATION_DEPTH_SHED` | SPC | §43.11 (registered) | tenant_id, from_tier, to_tier, cause | no | yes: cause |
| `VERIFIER_DRIFT_DETECTED` | VCL | §43.11 (registered) | verifier_id, delta | no | no |
| `IDENTITY_RESOLUTION_FAILED` | Trusted Identity and Tenant Scope Resolution | §23.4 (PROPOSED) | failure_class, well-formed request_id if available | no | no |
| `TENANT_SCOPE_MISMATCH` | Trusted Identity and Tenant Scope Resolution | §23.4 (PROPOSED) | mismatched identifier kind (tenant, organization or both), request_id | no | no |
| `CONTEXT_SCOPE_VIOLATION` | The verifying operation boundary | §23.4 (PROPOSED) | operation, violation_class (INPUT_ITEM, COLLECTION, OUTPUT_ITEM, HANDOFF, PERSISTED), coun | no | no |
| `CACHE_ISOLATION_VIOLATION` | T1.6/T1.7 cache (was `T2.x-CACHE`) | §23.4 (PROPOSED) | cache_type, opaque key reference | no | no |

**Result:** all 47 events are carried by one schema and share one attribution rule; the per-event content is the payload keys above. 15 of 47 carry `execution_id` in the payload; 15 have a key whose name suggests free text. **What the sources establish:** carrier, attribution, durability for two types, no raw PII. **What no source establishes, and therefore stays a recorded gap rather than an invented rule:** a span or correlation identifier on events; payload-key privacy classification; a retention period and erasure behaviour for events; durability for the other 45 types; the destination of each event; and a controlled vocabulary for `event_type` and `AuditRecord.action`, which are free strings. `OBS-EVENT-COVERAGE` therefore moves from open to PARTIALLY CLOSED: the full inventory and common contract are mapped; the five missing contract decisions above are listed for the Architect, none invented here.

### 10.3 Event contract decisions (Stage 4 continuation 5, 2026-12-21; closes the five contract decisions of `OBS-EVENT-COVERAGE`)

The five decisions listed above are made in `interfaces.md` §23.5 (E-1 to E-4) and are applied here to the 47 events. All five are Architect decisions derived from existing rules; none needed an owner choice, and the one owner decision they touch is `CONTRA-RETENTION-ERASURE`, which stays open and unchanged. No event type, payload key or consumer is added or removed, so the 47 count and the two tables above stand.

| Decision | Resolution (all 47 events) | Basis |
|---|---|---|
| Span or correlation identifier, and `organization_id`, on events | `ControlPlaneEvent` carries `correlation_id`, `span_id`, `parent_span_id` and `organization_id`; the join to an execution is by `request_id` (`EXECUTION_ADMITTED` carries both). The 4 §23.4 events with unresolved identity keep their own shape | `interfaces.md` §1.10, §1.12, §1.15, TS-9 |
| Payload-key privacy classification | Five classes (`OPAQUE_ID`, `MEASURE`, `CODE`, `PERSON_ID`, `TEXT`); a `TEXT` value is a code, or is DGE-classified and emitted only when `NON_SENSITIVE`. 15 events have `TEXT`-class keys (the "free text" column above); 2 carry `PERSON_ID` (`identity_id`, `approver_id`) | §23.3, §1.13, §43.2 |
| Retention and erasure of events | Durable events: audit-store retention (7 years minimum). Others: `LOG` surface, tenant `RetentionPolicy`, no invented minimum. Erasure-versus-minimum stays `CONTRA-RETENTION-ERASURE` | §31.4, §43.2, `security.md` §26, Algorithm L |
| Durability of the other 45 types | Not durable at event level; the `AuditRecord` written with each governed decision is the durable evidence and fails closed | §23.3, `architecture.md` §47.16, Algorithm J, `EC-198` |
| Controlled vocabulary for `event_type` and `AuditRecord.action` | `event_type`: the registered identifiers only. `action`: 14 decision-kind codes (§23.5 E-4) traced to §47.16 and Algorithms B–L | §23.1, §19.5, §47.16 |

**What this does not do.** The common contract is documented and designed, not implemented, tested or integrated: no event bus or emitter exists. Two observations stay as stated, not as new rows: only 10 of the 47 events are named in this document's dashboards and alerts (§10.1), and the destination of each event is a design choice of the telemetry pipeline (`ADR-0004`, `PROPOSED`), not of the event contract. Both are consumption questions about a contract that is now complete; neither is a contract defect.


## 11. Audit / Explainability Pipeline

See §27 (Decision Explainability, the dedicated major section) for the full six-category treatment. This section states the pipeline mechanics: every `AuditRecord` (§19.5) and `ExplanationRecord` (§29.1) write is synchronous with the decision it documents (not a best-effort side-channel, per `architecture.md` §47.16), is durably stored (never sampled away, §16), and is retrievable via the audit/debug query interface (§12 below) scoped by `request_id`/`tenant_id`. This document does not redefine either schema.

## 12. Audit/Debug Retrieval Interface (Retrievability Layer)

`EC-199`'s boundary case requires a retrieval mechanism to exist even though no source mandates a specific UI. This document proposes (`PROPOSED METHODOLOGY`, since no upstream interface defines this exact shape) a conceptual query capability: given a `request_id` (and, for a specific decision, a `plan_id` or `component_id`), return the full `ExplanationRecord` chain (`decision_rationale`, `stages_applied`, `stages_skipped`, `cost_breakdown`, `quality_impact_summary`, `policy_constraints`, `model_routing_rationale` — all fields cited from §29.1, not redefined) plus the associated `AuditRecord`s. This is an audit/debugging interface, not an end-user UI — `SCN-AUDIT-001`'s own text confirms the explanation must not leak information the requester isn't authorized to see (e.g., another tenant's routing signals), so this retrieval interface is itself subject to the tenant-isolation and access-control rules in §18/§31.

## 13. Telemetry Data Model

The five telemetry types (§6) share four common correlation fields — `request_id`, `tenant_id`, `span_id`/`correlation_id`, `timestamp` — which is what makes the End-to-End Trace Correlation Chain (§19.4) and the audit retrieval interface (§12) possible. No new shared schema is introduced here; this section only states the cross-cutting correlation contract that makes §5's pipeline diagram coherent.

## 14. Required Dimensions

`architecture.md` §31.2's 10 dimensions are `SOURCE-DEFINED`. This document classifies each for cardinality/labeling purposes (§15):

| Dimension | Mandatory/Conditional | Suitable as Metric Label? | Cardinality Note |
|---|---|---|---|
| Tenant | Mandatory (root `CLAUDE.md` rule 4) | Yes | Bounded by tenant count — safe |
| Application | Mandatory | Yes | Bounded — safe |
| Workflow | Conditional | Query/grouping dimension only | Potentially unbounded per-workflow-instance — do not label directly; label by `workflow_type` instead (`PROPOSED METHODOLOGY`) |
| Agent | Conditional | Yes, if bounded to `agent_type` | `agent_id` (unbounded) belongs in traces/logs, not metric labels |
| Model | Mandatory | Yes | Bounded — safe |
| Provider | Mandatory | Yes | Bounded — safe |
| User/team where permitted | Conditional (authorization-gated, per `security.md` `GSP-002` DGE classification) | Query/grouping dimension only, never a default label | High cardinality + privacy risk |
| Prompt type | Conditional | Yes, if bounded to a fixed taxonomy | Unbounded free-text prompt content must never become a label |
| Intent | Conditional | Yes, if bounded to a fixed taxonomy | Same caution as prompt type |
| Date/time | Mandatory | Yes (as a time-series axis, not a label) | N/A |

Not every dimension automatically becomes a high-cardinality metric label — several are query/grouping dimensions resolved at query time against logs/traces rather than baked into every metric's label set (§15).

## 15. Cardinality Governance

`PROPOSED METHODOLOGY` throughout, since no upstream source specifies cardinality limits. High-cardinality identifiers (`request_id`, `user_id`, `agent_id`, `workflow_id` instances) belong in trace attributes, logs, and audit records — never in metric labels, where they would cause label-cardinality explosion. `prompt type`/`intent` labels are restricted to a bounded, policy-configured taxonomy (cross-reference `interfaces.md` §20.1's `OptimizationPolicy`, cited not redefined) rather than free text. Detection: `PROPOSED DEFAULT — VALIDATE LOCALLY` — alert when a single metric's label-value cardinality exceeds a configured ceiling within a rolling window. Remediation: drop or re-bucket the offending label dimension; never silently drop the entire metric.

## 16. Sampling

Performance telemetry (traces, verbose DEBUG logs) may be sampled — `PROPOSED METHODOLOGY` for the exact sampling policy, since no source specifies one. Governance/audit telemetry (`AuditRecord`, `ExplanationRecord`, `AUDIT`/`POLICY_VIOLATION` events) is never sampled — this is `SOURCE-DERIVED` directly from `interfaces.md` §19.5's immutability rule and §23.3's mandatory-durability rule: a sampled-away audit record would violate both. This is the same distinction `security.md`'s reconciliation of `AuditRecord` immutability established for deletion (cited, not redefined) — sampling and deletion are both irreversible removals of a governance-tier record and are governed by the identical rule.

## 17. Telemetry Data Governance

Integrates `security.md`'s `GSP-002` (DGE) requirements — cited, not redefined. Sensitivity classification, PII/secrets handling, redaction, and encryption are DGE's mechanism; this document's responsibility is ensuring the telemetry pipeline actually invokes that classification before any content-bearing field (e.g., a log `message` or `fields` map, or an `ExplanationRecord.optimization_summary`) is persisted. No specific regulatory regime (GDPR/HIPAA/PCI-DSS) is asserted to apply — consistent with `architecture.md` §47.2.2's `SOURCE-GAP-ARCH-01` (deployment-specific), which this document does not attempt to close.

## 18. Tenant Isolation

`SOURCE-DEFINED` throughout: `interfaces.md` §21.3's `TenantIsolationContext` guarantees (cache/memory/telemetry/cost-accounting/policy/audit all tenant-scoped) apply identically to every telemetry type in this document. Observability-specific consequences: no dashboard query may aggregate across tenants without explicit, policy-authorized multi-tenant reporting; no alert may fire based on a cross-tenant aggregate unless that aggregate is itself an authorized platform-level (not customer-facing) view; the audit retrieval interface (§12) enforces the same `AuthorizationService` check (`interfaces.md` §21.2) that gates every other tenant-scoped resource.

## 19. Retention and Deletion

Retention is source-defined per surface, not invented here: `AuditRecord`s are immutable and never deleted (§19.5); `AUDIT`/`POLICY_VIOLATION` events are durably written and replayable (§23.3); every cache, memory layer, ledger, and log/trace carries a configurable retention period with no unbounded default (`architecture.md` §47.2.2, cited via `security.md` `GSP-002`). `SEC-013` deletion propagation (cited from `security.md`, not redefined) extends to log/trace surfaces this document's pipeline persists — a deletion/erasure request must reach the observability backend's log/trace store, not only the primary application store. `AuditRecord`s remain the one explicit exception (per `security.md`'s Fix 3 reconciliation, cited here) — deletion propagation applies to `DataSurface` values, and `AuditRecord` is deliberately not one of them.

## 20. Telemetry Reliability

Observability must observe its own health — a collector, exporter, storage, or query-layer failure is itself a telemetry-reliability event, distinct from the governance-tier fail-closed exception in §4/§27. Failure classes: collector failure, exporter failure, storage failure, event-bus failure, query failure, dashboard failure, metric-ingestion lag, log loss, trace loss, partial telemetry availability. **Only the specific case of a required audit/explanation write failing (§27, `EC-198`) follows the fail-closed rule** — an ordinary metrics-collector outage, a dashboard-query timeout, or a dropped DEBUG log does not block the request or force a fallback; it is logged/alerted as an operational degradation (§30) and the request proceeds normally. This document does not claim that every telemetry failure must block application execution — doing so would contradict root `CLAUDE.md` rule 2's fail-open-for-optimization model, and `EC-198`'s own text is explicit that its fail-closed behavior is "a deliberate exception," not the general rule.

## 21. Control-Plane Self-Observability

Integrates `NFR-014`/`security.md`'s Self-Protection Controller cross-reference (cited, not redefined). The Control Plane observes its own processing latency, telemetry-generation overhead, queue/backpressure, dropped work, optimization processing cost, stage failures, degradation level, safe-fallback activation, and capacity pressure — distinct from application-level observability (§4/§26-29). `NFR-009` ("optimization must not consume more cost than it saves") applies to the observability layer's own overhead too (§22): if telemetry generation/collection/storage cost approaches or exceeds the savings an optimization stage produces, that overhead must itself be visible in `optim.compute_cost` (`architecture.md` §27.2, cited not redefined) so the Net Optimization Value accounting can see it.

## 22. Token/Cost Measurement

`architecture.md` §27's ledger fields (§27.1: INPUT/OUTPUT/CACHE/MODEL/TOOLS/WORKFLOW/COST/PERFORMANCE/QUALITY categories; §27.2: OPTIMIZATION ECONOMICS/OUTCOME ECONOMICS/CONTEXT ECONOMICS/AGENT ECONOMICS/CACHE ECONOMICS categories; §27.3's cost-model formulas) are `SOURCE-DEFINED` and consumed, not restated as a competing model. This document's responsibility is how observability's dashboard/alerting layer *consumes* those fields — e.g., `OBS-001`'s Executive dashboard reads `cost.baseline_estimated`, `cost.total_optimized`, `cost.net_savings`, `cost.savings_pct` directly; `OBS-002`'s Engineering dashboard reads the PERFORMANCE and per-stage token fields; `optim.gross_inference_savings`/`optim.net_inference_savings` feed the gross-vs-net distinction in §23.

## 23. Optimization Measurement Integrity

Observability must never report `gross reduction = net savings` without accounting for optimization overhead (`architecture.md` §27.3's `Net Savings = Baseline Cost - Optimized Cost`, which already nets out `Compression Cost`/`Cache Read/Write Cost`/`Routing/Cascade Costs` — cited, not redefined). The pipeline distinguishes, per `EC-067` (`SOURCE-DEFINED`, the mandatory validation case for this section): **Baseline Cost**, **Optimized Cost**, **Optimization Overhead**, **Net Savings**, **Savings %**, and — critically — **Verified Savings** vs. **Estimated Savings** vs. **Unverified Savings** (`optimization-catalog.md`'s `verification_status` enum, cited not redefined). No dashboard may blend these categories into a single "savings" figure without the decomposition remaining queryable underneath it.

## 24. Quality Observability

Integrates `quality-gates.md`'s 10 `QG-NNN` dimensions (cited, not redefined) via the already-existing `control_plane.quality.score` metric (§19.2) and `ExplanationRecord.quality_impact_summary` (§29.1). This document's responsibility is turning quality signals into: metrics (the existing `control_plane.quality.score` histogram, sliced by `stage_id`), dashboard views (`OBS-001`'s "Quality impact" line, `OBS-003`'s "Quality trends" line — both `SOURCE-DEFINED` per §31.1), alerts (§31's quality-degradation alert class), regression signals (cross-reference `quality-gates.md`'s per-optimization validation invariant and `EL-005`/Optimization Regression Detector, cited not redefined), and governance evidence (feeding `architecture.md` §31.3's "Did quality remain acceptable?" question).

## 25. P5 Measurement Separation

`inference-optimization.md`'s `inference_serving.*` namespace discipline (`EC-076`/`AC-036`) is `SOURCE-DEFINED` and preserved without exception: this document's dashboards must never merge a Layer 3 (P5) effect into a Layer 1/2 optimization-savings KPI. A combined view may exist (e.g., a total-cost dashboard row) only if it preserves explicit decomposition by namespace underneath — mirroring the same principle §23 applies to gross-vs-net savings. Provider/infrastructure-owned savings (e.g., a provider's own continuous-batching improvement) are never attributed to EAIOC-owned optimization without evidence, consistent with `inference-optimization.md`'s H17/H18 integration-not-implementation boundary (cited, not redefined here).

## 26. Dashboard Model

`architecture.md` §31.1 (restated verbatim in `conventions.md` §17.3) defines exactly three mandatory dashboard tiers. This document elaborates each as `OBS-001`–`003` below (§28-30), and does not add a fourth tier or redefine the three.

## 27. Decision Explainability (H15, §47.16)

The six `architecture.md` §47.16 decision categories, each mapped to its audit/explanation mechanism (all schema fields cited from §19.5/§29.1, not redefined):

| # | Decision Category | `AuditRecord`/`OptimizationSpan` Mapping | Owning Upstream Component (cited, not redefined) |
|---|---|---|---|
| 1 | Context admitted/pruned | `AuditRecord.action="CONTEXT_PRUNED"`/`CONTEXT_ADMITTED`; `ExplanationRecord.stages_applied[].rationale` | T1.9/T1.10; `CL-004` provenance |
| 2 | Model/provider selected | `MODEL_SELECTED`/`MODEL_ESCALATED` event (§23.2); `ExplanationRecord.model_routing_rationale` | T0.1; `agent-optimization.md` `AR-001` |
| 3 | Cache entry reused/rejected | `CACHE_HIT`/`CACHE_MISS`/`CACHE_INVALIDATED` events; `AuditRecord` | T1.6/T1.7; `SRP` rejection (`architecture.md` §46.2.11) |
| 4 | Optimization stage skipped | `TOOL_SKIPPED` event (tool case) or `AuditRecord.action="STAGE_SKIPPED"` | OI-002/OI-003/SPC |
| 5 | Execution blocked/recovered/superseded | `AuditRecord`; `architecture.md` §46.3's suspend/resume state machine | ESM/RCO/RE (`architecture.md` §46) |
| 6 | Fallback occurred | `OptimizationSpan.status=FALLBACK`; `ExplanationRecord.stages_applied[].fallback_reason` | `architecture.md` §30's Failure and Fallback Model |

Each logged decision includes (per §47.16, `SOURCE-DEFINED`): the inputs considered, the rule/model/threshold applied, the resulting action, and the §47.6 ownership category — sufficient to reconstruct the reasoning during audit/debugging.

**The `EC-198` fail-closed exception, precisely:** if the required `AuditRecord`/`ExplanationRecord` write for one of the six categories above fails, the optimization stage is blocked and unoptimized content is used instead — a deliberate, narrow exception to the fail-open-for-optimization rule (§4 item 4, §20). The failure itself is escalated via `explainability.audit_write_failure.count` (P1 alert) and `explainability.stage_blocked_due_to_audit_failure.count` — both metric names cited verbatim from `EC-198`'s own Observability field, `SOURCE-DEFINED`.

**The `EC-199` boundary, precisely:** a correctly-written, retrievable explanation that is not proactively shown in an end-user UI is **not** a compliance gap — it is the expected default (§12). Do not treat "not surfaced in the UI" as equivalent to "not compliant."

## 28. `OBS-001` — Executive Dashboard

| Field | Value |
|---|---|
| **Dashboard Tier** | Executive |
| **Purpose** | Answer `architecture.md` §31.3's governance questions at the spend/savings/quality-outcome level for leadership audiences |
| **Primary Audience** | Executives, finance/FinOps stakeholders |
| **Restated Key Metrics** (`SOURCE-DEFINED`, `architecture.md` §31.1) | Total AI spend, Cost saved, Savings percentage, Model mix, Cache utilization, Token growth, Quality impact |
| **Metric-to-Pipeline Mapping** | Total AI spend ← `cost.total_optimized` + `cost.baseline_estimated` context; Cost saved ← `cost.net_savings`, split verified/estimated (§23); Savings % ← `cost.savings_pct` (`architecture.md` §27.3 formula); Model mix ← `control_plane.tokens.input`/`.output` grouped by `model_id`; Cache utilization ← `control_plane.cache.hit_rate`; Token growth ← `control_plane.tokens.input`/`.output` trend; Quality impact ← `control_plane.quality.score` trend |
| **Canonical Upstream Metric Names** | `cost.net_savings`, `cost.savings_pct`, `cost.total_optimized`, `cost.baseline_estimated` (`architecture.md` §27.1); `control_plane.cache.hit_rate`, `control_plane.quality.score` (`interfaces.md` §19.2) |
| **Required Dimensions Applied** | Tenant, Application, Date/time (mandatory per §14); Model, Provider (for model-mix breakdown) |
| **Aggregation Model** | Sum for spend/savings; ratio for savings %/cache utilization/hit rate; trend (time-series) for token growth/quality impact |
| **Refresh/Freshness Characteristics** | Batch/periodic acceptable for verified-savings figures (they depend on provider-usage reconciliation); `PROPOSED DEFAULT — VALIDATE LOCALLY`: daily refresh for executive reporting, unless a faster cadence is locally justified |
| **Alerting Requirements** | Savings-verification-percentage floor alert (§31); unexpected spend-acceleration alert (cross-reference `security.md` `GSP-001` SGE's runaway-cost detection, cited not redefined) |
| **Proposed Alert Thresholds** | `PROPOSED DEFAULT — VALIDATE LOCALLY`: alert if `governance.savings_report.verified_pct` drops below 70% of total reported savings for a tenant over a rolling 7-day window — an illustrative starting point, not a validated figure |
| **Governance Questions Answered** (`architecture.md` §31.3) | "How much did optimization cost?", "How much did it save?", "Did quality remain acceptable?", "Can we prove the result?" |
| **Data Sources** | Token/cost ledger (§27.1/§27.2), quality-score metric, cache-hit-rate metric |
| **Tenant-Isolation Requirements** | Per-tenant view by default; any cross-tenant executive rollup is an explicit, separately-authorized aggregate (§18) |
| **Security/Privacy Requirements** | No PII in any Executive-tier field; no raw prompt/response content |
| **Data Quality Requirements** | **Structural separation of `verified_savings` from `estimated_savings`, mandatory** (`EC-067`, `SOURCE-DEFINED`) — an unverified saving must never be presented as verified, and this is a dashboard-construction requirement, not an optional label |
| **Failure/Fallback Behavior** | If verified-savings reconciliation data is delayed/unavailable, the dashboard shows the estimated figure explicitly labeled as such, never silently substituting it for a verified figure |
| **Traceability** | PS §12; ARCH §31.1, §27; INTF §19.2; CONV §17.3 |
| **Validation Evidence** | `EC-067` (`SOURCE-DEFINED`, directly on point); `SCN-AUDIT-003` (Domain AC — verified in scenario-matrix.md, see §38) |
| **Source Gaps** | No source specifies a concrete verified-savings-percentage alert threshold — see `SOURCE-GAP-OBS-02` |

## 29. `OBS-002` — Engineering Dashboard

| Field | Value |
|---|---|
| **Dashboard Tier** | Engineering |
| **Purpose** | Operational visibility into per-stage optimization behavior and telemetry-pipeline health itself |
| **Primary Audience** | Engineers operating/debugging the Control Plane |
| **Restated Key Metrics** (`SOURCE-DEFINED`, `architecture.md` §31.1) | Tokens by stage, Context size, Compression ratio, Model routing, Tool usage, Cache hit rate, Latency, Failures, Fallbacks |
| **Metric-to-Pipeline Mapping** | Tokens by stage ← `tokens.pruned`/`.deduplicated`/`.context_compressed` etc. (§27.1) grouped by `stage_id`; Compression ratio ← derived from `tokens_before`/`tokens_after` (`ExplanationRecord.StageExplanation`, §29.1); Model routing ← `MODEL_SELECTED`/`MODEL_ESCALATED` events; Tool usage ← `TOOL_INVOKED`/`TOOL_SKIPPED` events, `control_plane.tool.calls_avoided`; Cache hit rate ← `control_plane.cache.hit_rate`; Latency ← `control_plane.request.latency_ms`; Failures/Fallbacks ← `control_plane.stage.success_rate`/`.fallback_rate` |
| **Canonical Upstream Metric Names** | `control_plane.request.latency_ms`, `control_plane.stage.success_rate`, `control_plane.stage.fallback_rate`, `control_plane.tool.calls_avoided` (`interfaces.md` §19.2) |
| **Required Dimensions Applied** | Tenant, Application, Workflow (by type, per §14), Agent (by type), Model, Provider, Prompt type, Intent, Date/time |
| **Aggregation Model** | Percentile (p50/p95/p99) for latency; ratio for hit-rate/success-rate/fallback-rate; sum for token/tool counts |
| **Refresh/Freshness Characteristics** | Near-real-time — `PROPOSED METHODOLOGY`: sub-minute refresh for latency/failure/fallback panels, since these are the primary operational-incident signals |
| **Alerting Requirements** | Fallback-rate alert; failure-rate alert; telemetry-health sub-views (see below) must themselves be alertable |
| **Proposed Alert Thresholds** | `PROPOSED DEFAULT — VALIDATE LOCALLY`: page on-call if `control_plane.stage.fallback_rate` exceeds 10% for any single `stage_id` over a rolling 15-minute window — illustrative, not validated |
| **Governance Questions Answered** | "What did we remove?", "What did we compress?", "What did we reuse?", "What did we cache?", "Which model did we use and why?", "How many tool/model calls did we avoid?" |
| **Data Sources** | Per-stage ledger fields, `OptimizationSpan`s, Standard Event Types |
| **Tenant-Isolation Requirements** | Per-tenant slicing available; aggregate platform-health views (below) may be cross-tenant only for infrastructure health, never for content |
| **Security/Privacy Requirements** | DEBUG-level detail excluded from default production view (per `conventions.md` §17.2) |
| **Data Quality Requirements** | Telemetry-health sub-views required alongside the seven `SOURCE-DEFINED` metrics, since this tier's audience is the one that diagnoses telemetry-pipeline problems: telemetry ingestion health, dropped-telemetry rate, trace continuity (§14), audit-write failures (`explainability.audit_write_failure.count`, §27), event-delivery failures, collector/exporter failures (§20) — `SOURCE-DERIVED` from §31.3's governance questions plus §20's reliability requirement, since no single source names "telemetry-health dashboard" as a line item |
| **Failure/Fallback Behavior** | A telemetry-pipeline-internal failure (collector/exporter/storage) degrades this dashboard's own completeness but does not block application execution (§20) — the degradation itself must be visible on this same dashboard |
| **Traceability** | PS §12; ARCH §31.1; INTF §19; CONV §17.3 |
| **Validation Evidence** | `EC-070` (module-reporting-integrity dependency, `PARTIALLY COVERED` by `SCN-AUDIT-002` per `scenario-matrix.md`'s own reconciliation table — see §39); no dedicated scenario isolates the telemetry-health sub-view specifically |
| **Source Gaps** | No source specifies concrete refresh-interval or fallback-rate-alert numbers — see `SOURCE-GAP-OBS-01`/`02` |

## 30. `OBS-003` — Product/Operations Dashboard

| Field | Value |
|---|---|
| **Dashboard Tier** | Product/Operations |
| **Purpose** | Connect optimization/cost/quality outcomes to business-facing units (workflow, user/team, transaction) |
| **Primary Audience** | Product managers, operations leads |
| **Restated Key Metrics** (`SOURCE-DEFINED`, `architecture.md` §31.1) | Cost per workflow, Cost per user/team, Cost per business transaction, Quality trends, Adoption, ROI |
| **Metric-to-Pipeline Mapping** | Cost per workflow ← `outcome.cost_per_agent_workflow` (`architecture.md` §27.2); Cost per user/team ← `cost.total_optimized` grouped by `user/team` dimension, gated by authorization (§14); Cost per business transaction ← `outcome.cost_per_successful_outcome`/`outcome.cost_per_verified_answer`; Quality trends ← `control_plane.quality.score` trend; Adoption ← `control_plane.request.count` trend by `application`/`workflow`; ROI ← derived from `cost.net_savings` vs. `optim.compute_cost` (§27.2) |
| **Canonical Upstream Metric Names** | `outcome.cost_per_agent_workflow`, `outcome.cost_per_successful_outcome`, `outcome.cost_per_verified_answer` (`architecture.md` §27.2) |
| **Required Dimensions Applied** | Application, Workflow (by type), User/team where permitted, Date/time |
| **Aggregation Model** | Sum/average for cost-per-unit metrics; trend for quality/adoption; ratio (derived) for ROI |
| **Refresh/Freshness Characteristics** | Batch/periodic — `PROPOSED METHODOLOGY`: weekly or monthly cadence typical for product/ops reporting, not source-specified |
| **Alerting Requirements** | Lower alerting need than `OBS-001`/`OBS-002` — primarily a reporting tier; `PROPOSED METHODOLOGY`: alert only on a sustained ROI regression |
| **Proposed Alert Thresholds** | `PROPOSED DEFAULT — VALIDATE LOCALLY`: flag a workflow whose `outcome.cost_per_agent_workflow` increases >25% month-over-month without a corresponding quality-trend change |
| **Governance Questions Answered** | "Did quality remain acceptable?" (trend view); indirectly, "How much did it save?" via ROI |
| **Data Sources** | Outcome-economics ledger fields, quality-score metric, request-count metric |
| **Tenant-Isolation Requirements** | User/team-level breakdown is strictly authorization-gated (`security.md` `GSP-002` DGE classification, cited not redefined) — "where permitted" in §31.2's own dimension name is load-bearing, not decorative |
| **Security/Privacy Requirements** | Same as `OBS-001` — no PII, no raw content; user/team identifiers shown only where policy explicitly permits |
| **Data Quality Requirements** | Same estimated-vs-verified discipline as `OBS-001` applies wherever this tier surfaces a cost/savings figure |
| **Failure/Fallback Behavior** | Stale data shown with an explicit staleness indicator rather than silently omitted (§34) |
| **Traceability** | PS §12; ARCH §31.1, §27.2; CONV §17.3 |
| **Validation Evidence** | No dedicated `EC-NNN`/`SCN-*` scenario isolates this tier specifically — `THIN COVERAGE`, honestly recorded |
| **Source Gaps** | No source specifies a "user/team" authorization-gating mechanism's exact implementation — cross-reference `security.md` `GSP-002`, cited not redefined; the gating *policy* itself is `security.md`'s to define, not this document's |

## 31. Alerting Architecture

A conceptual alert lifecycle: metric/event evaluation → threshold evaluation → severity assignment → deduplication → grouping → suppression (maintenance windows) → notification → acknowledgment → escalation → resolution → audit trail. `PROPOSED METHODOLOGY` throughout — no upstream source defines an alert lifecycle in this detail. Severity model (`PROPOSED METHODOLOGY`, aligned to but not identical with `conventions.md` §17.2's log levels): **informational** (below-threshold trend, no action needed), **warning** (near-threshold, matches `conventions.md`'s WARNING log level), **critical** (breach requiring action, matches ERROR/CRITICAL log levels). No specific incident-management vendor is mandated.

Proposed alert classes, each evidence-tagged, none presented as validated: error/failure rate (`OBS-002`), fallback rate (`OBS-002`), latency (`OBS-002`), telemetry ingestion delay (§20), trace continuity (§14), audit-write failure (`EC-198`, `SOURCE-DEFINED` metric name, `PROPOSED` threshold), unverified-savings ratio (`EC-067`, `OBS-001`), quality degradation (`OBS-001`/`OBS-002`), net-negative optimization (cross-reference `quality-gates.md`'s Net Optimization Value, cited not redefined), cost acceleration (`security.md` `GSP-001` SGE, cited not redefined), cache degradation (`OBS-002`), tool/provider failures (`OBS-002`), Control-Plane self-protection activation (§21, `NFR-014`).

## 32. Alert Threshold Discipline

Every numeric threshold proposed anywhere in this document (§28-31) is labeled `PROPOSED DEFAULT — VALIDATE LOCALLY` and none is described as "industry standard," "production-safe," "proven," or "recommended" without a cited source — none exists for any threshold in this document, since this repository has zero local production traffic. Where a threshold's *source* is a specific edge case's own Observability field (e.g., `EC-198`'s metric names), the metric name is `SOURCE-DEFINED` but the specific numeric alerting bound around it remains `PROPOSED`.

## 33. SLO/SLI Model

`PROPOSED METHODOLOGY` throughout — no source defines an SLI/SLO framework for this Control Plane's own observability layer. Proposed SLI candidates (each `PROPOSED DEFAULT — VALIDATE LOCALLY` where a number is attached): telemetry availability, telemetry freshness (§34), trace completeness (§14), audit durability (100% — this one is `SOURCE-DERIVED` from §19.5's immutability/non-deletion rule, since durability of an immutable record is a natural non-negotiable, but the *specific SLO percentage framing* is still proposed methodology), event durability (for `AUDIT`/`POLICY_VIOLATION` per §23.3, similarly `SOURCE-DERIVED` as 100%), metric correctness, dashboard availability, alert delivery. This document explicitly distinguishes source-defined availability *requirements* (e.g., "audit records are immutable," "critical events must be durably written") from the *proposed observability-specific SLO percentages/windows* wrapped around measuring compliance with them.

## 34. Dashboard Data Freshness

For each `OBS-NNN` tier, a freshness class is stated in §28-30's "Refresh/Freshness Characteristics" field. Late-arriving data (a delayed provider-usage reconciliation affecting `OBS-001`'s verified-savings figure, for instance) is handled by showing the best-available figure with an explicit staleness indicator, followed by a correction once the authoritative data arrives — never a silent retroactive rewrite without record of the correction (cross-reference §38's eventual-consistency treatment). Any concrete time interval here is `PROPOSED DEFAULT — VALIDATE LOCALLY`.

## 35. Baseline vs. Optimized Observability

`architecture.md` §32.2's BASELINE/OPTIMIZED comparison model (cited, not redefined — owned by the future `eval.md` for benchmark methodology, but the *observability* consequence belongs here) requires every optimization-effectiveness report to carry baseline context: tokens, cost, latency, quality, cache behavior, model calls, tool calls, agent steps, failures, fallbacks. `OBS-001`'s savings figures are meaningless without the baseline-cost denominator (`architecture.md` §27.3's `Savings % = Net Savings / Baseline Cost x 100`) — this document's dashboards never report an optimization effect without that baseline context remaining queryable underneath the headline figure.

## 36. Observability of Optimization Decisions

For each optimization-stage decision, the pipeline this document defines must be able to answer, per stage, per request (drawing on §27's `ExplanationRecord` mapping): did the stage execute; why did it execute or get skipped; what did it change (`tokens_before`/`tokens_after`); what did it cost (`optimization_cost`); what benefit did it produce; what quality impact occurred (`quality_delta_estimate`); did fallback occur (`fallback_triggered`); was the result verified (`verification_status`); can the decision be reconstructed (via the `ExplanationRecord` chain, §12). No new optimization stage identifier is invented here — every `stage_id` referenced is one already defined in `optimization-catalog.md`/`agent-optimization.md`/`cache-strategy.md`/`inference-optimization.md`.

## 37. Cross-Execution/Agent Observability

Supports parent-agent/sub-agent/workflow/execution correlation, shared-resource conflict visibility, supersession, cancellation, resume, and checkpoint events — all consumed from `architecture.md` §46's ESM/CPM/RCO/RE and `security.md`'s XEC (`GSP`-adjacent cross-execution coordination), cited not redefined. This document's responsibility is ensuring these execution-state transitions are themselves traceable via the same `request_id`/`span_id` correlation model (§9/§13), not a separate cross-execution telemetry scheme.

## 38. Telemetry Quality Controls

Automated checks the pipeline (§5's "validation" stage) should perform, each mapped to its motivating source: missing required fields (`ControlPlaneLogEntry`'s 11 mandatory fields, §19.1), invalid/missing `tenant_id` (root `CLAUDE.md` rule 4), broken correlation IDs (§14/`conventions.md` §17.1's "no gaps" rule), schema-version mismatch (`interfaces.md` §24.1), malformed timestamps, invalid metric types (§7's type column), missing/orphan spans (§14), duplicate events (§10), cross-tenant telemetry (§18), PII leakage (§17), stale dashboards (§34), metric cardinality explosion (§15), audit-write gaps (`EC-066`/`EC-198`). Every check here is `PROPOSED METHODOLOGY` unless the cited source already states the underlying rule the check enforces.

## 39. Observability Failure/Fallback Matrix

| Failure | Detection | Observable Signal | Application Impact | EAIOC Fallback | Governance Impact | Recovery |
|---|---|---|---|---|---|---|
| Metrics collector unavailable | Collector health-check timeout | Collector-health metric (self-referential, `PROPOSED METHODOLOGY`) | None — request proceeds | Fail-open (§20) | None — not a governance-tier failure | Reconnect/retry; backfill from local buffer if available |
| Logs unavailable | Log-exporter failure | Exporter-health metric | None | Fail-open | None | Reconnect/retry |
| Traces unavailable | Missing/orphan span detection (§14) | Trace-continuity gap count | None directly; degrades debuggability | Fail-open | None | Backfill where buffered; otherwise gap is recorded, not fabricated |
| Event bus unavailable | Delivery-failure detection | Event-delivery-failure count | Depends on event criticality — `AUDIT`/`POLICY_VIOLATION` durability requirement (§23.3, `SOURCE-DEFINED`) still applies | Non-durable events: fail-open; `AUDIT`/`POLICY_VIOLATION`: must still durably write (§23.3) even if delivery to subscribers is delayed | High for `AUDIT`/`POLICY_VIOLATION` specifically | Replay from durable store once available |
| **Audit/explanation write unavailable** | Synchronous write-failure detection (§27) | `explainability.audit_write_failure.count` (`SOURCE-DEFINED`, `EC-198`) | **The governed optimization stage is blocked; unoptimized path used** | **Fail-closed** (`EC-198`, the one deliberate exception) | High — escalated as operational incident | Resume normal writes once audit store recovers; no retroactive silent authorization of the blocked decision |
| Dashboard unavailable | Query-layer health-check | Dashboard-availability SLI (§33) | None to the optimization pipeline itself; operational visibility degraded | N/A — dashboards are a read layer | Low, unless it blocks a required compliance review | Restore query layer; underlying data was still recorded |
| Telemetry collector/storage unavailable | Storage health-check | Storage-health metric | None directly | Fail-open for non-audit telemetry; fail-closed still applies to audit writes specifically if audit storage is the affected surface | Depends on which surface | Reconnect; reconcile any buffered-but-unwritten telemetry |
| Malformed telemetry | Schema/field validation (§38) | Validation-rejection count | None | Reject/quarantine the malformed record, do not silently accept it | Low, unless the malformed record was itself an audit record (then treat as a write failure, §27) | Fix producer; do not retroactively fabricate a valid record |
| Tenant metadata missing | Required-field check (§38) | Missing-tenant-ID count | Record is rejected, not silently defaulted to a tenant (root `CLAUDE.md` rule 4) | N/A | Low | Fix producer instrumentation |
| Correlation failure | Trace-chain gap detection (§14) | Trace-continuity gap count | None directly; debuggability degraded | Fail-open | None | N/A — gap is recorded honestly |

No unsupported fail-closed claim is made for any row except the audit/explanation-write row, consistent with §20's discipline.

## 40. Cross-Document Coverage Matrix

| Requirement | Source | Observability Section | Evidence | Status |
|---|---|---|---|---|
| NFR-006 (Observability — every optimization decision measurable) | ARCH §37 | §5-10, §22-25 | `interfaces.md` §19; `conventions.md` §17 | Covered |
| NFR-010 (Explainability, strengthened by H15) | ARCH §37, §47.16 | §27 | `EC-198`/`EC-199`; `SCN-AUDIT-001/004` | Covered |
| NFR-014 (Control-Plane Self-Protection) | ARCH §37, §47.4 | §21 | Cited from `security.md`, not redefined | Covered (by citation) |
| OBJ-011 (Auditable token/cost ledger) | ARCH §3 | §22-23 | `architecture.md` §27 | Covered |
| AC-052 (Retrievable explanation for the six decision categories) | ARCH §39, §47.16 | §27, §12 | `EC-198`/`EC-199` | Covered |
| H15 (Decision Explainability and Audit) | PS §52.15; ARCH §47.16 | §27 | `SCN-AUDIT-001`, `SCN-AUDIT-004` | Covered |
| SEC-008 (auditability) | PS §10; ARCH §29 | §11, §27 | `SCN-AUDIT-001/002` | Covered |
| SEC-013 (deletion propagation, observability-relevant surfaces) | ARCH §29/§47.2.2 | §19 | Cited from `security.md`, not redefined | Covered (by citation) |
| Three dashboard tiers | ARCH §31.1; CONV §17.3 | §26, §28-30 | Direct | Covered |
| 10 required dimensions | ARCH §31.2 | §14-15 | Direct | Covered |
| 11 governance questions | ARCH §31.3 | §28-30 (per-tier mapping) | Direct | Covered |
| Standard Metrics (13) | INTF §19.2 | §7 | Direct | Covered |
| Standard Event Types (14) | INTF §23.2 | §10 | Direct | Covered |
| `AuditRecord`/`ExplanationRecord` schemas | INTF §19.5/§29.1 | §11-12, §27 | Direct | Covered |
| P5 measurement separation | `inference-optimization.md`; `EC-076`/`AC-036` | §25 | Direct | Covered |

## 41. Scenario Coverage

`scenario-matrix.md` was checked directly for a dedicated observability scenario domain. **Finding: a domain named `SCN-OBS-*` does not exist, but a functionally equivalent dedicated domain does exist under a different name** — **Domain AC: "Observability / Audit"** (`scenario-matrix.md` §30), containing exactly four scenarios: `SCN-AUDIT-001` (Every Optimization Decision Is Explainable After the Fact), `SCN-AUDIT-002` (Optimization Decision Made Without an Audit Record — Negative Control), `SCN-AUDIT-003` (UNVERIFIED Ledger Entry Never Surfaces as a Verified Saving), `SCN-AUDIT-004` (Required Decision-Explanation Audit Record Fails to Write; Fails Closed). This document cites `SCN-AUDIT-001`–`004` throughout (§28-29, §40) rather than fabricating a `SCN-OBS-*` reference that would not match the actual repository content. No dedicated scenario isolates the Engineering (`OBS-002`) telemetry-health sub-views or the Product/Operations (`OBS-003`) tier specifically — recorded honestly as `THIN COVERAGE` in §29/§30, not force-fit to `SCN-AUDIT-*`.

## 42. Edge-Case Coverage

All six candidate edge cases were verified directly against the current `edge-cases.md`:

- **`EC-066`** (Optimization Decision Made Without Audit Record) — a `ReversibilityRecord` write failure loses the audit trail for a pruning decision; expected behavior is retry-or-fall-back-to-unmodified-context. `DIRECTLY COVERED` by `SCN-AUDIT-002` per `scenario-matrix.md`'s own reconciliation table.
- **`EC-067`** (UNVERIFIED Ledger Entry Surfaced as Verified Saving) — governance dashboards must separate `verified_savings` from `estimated_savings`. `DIRECTLY COVERED` by `SCN-AUDIT-003`.
- **`EC-070`** (Module Reports Correct Status for a Hidden Internal Failure) — a module silently swallows an internal failure and reports `success=true`. `PARTIALLY COVERED` by `SCN-AUDIT-002` per `scenario-matrix.md`'s own table (that scenario covers an audit-write bug blocking the optimization, not a module falsely self-reporting healthy status while internally failed — a distinct, genuinely-unisolated concern, preserved honestly here, not upgraded).
- **`EC-076`** (P5 Inference Optimization Enabled Without Separate Measurement) — owned substantively by `inference-optimization.md`; cited here only for §25's measurement-separation discipline, not re-validated as this document's own finding.
- **`EC-198`** (Required Explanation/Audit Record Fails to Write) — the fail-closed exception detailed in §27. `DIRECTLY COVERED` by `SCN-AUDIT-004`.
- **`EC-199`** (Retrievable Explanation Not Surfaced to End User — Boundary Case) — the retrievability-vs-presentation boundary in §12/§27. `PARTIALLY COVERED` by `SCN-AUDIT-004` per `scenario-matrix.md`'s own table (that scenario covers the audit write *failing*; it does not address a write that *succeeds* but simply isn't shown in a UI — a distinct concern, preserved honestly, not upgraded).

## 43. Source Gaps

| ID | Gap | Affected Section | Blocking? | Disposition |
|---|---|---|---|---|
| `SOURCE-GAP-OBS-01` | No upstream source specifies concrete dashboard refresh intervals for any of the three tiers | §28-30, §34 | Non-blocking | Recorded; each proposed interval is `PROPOSED DEFAULT — VALIDATE LOCALLY` |
| `SOURCE-GAP-OBS-02` | No upstream source specifies concrete alert-threshold numbers (fallback-rate %, verified-savings-percentage floor, ROI-regression %, etc.) | §28-31 | Non-blocking | Recorded; every proposed threshold is `PROPOSED DEFAULT — VALIDATE LOCALLY` |
| `SOURCE-GAP-OBS-03` | No upstream source specifies a concrete cardinality ceiling, sampling policy, or SLI/SLO percentage/window for the observability layer itself | §15-16, §33 | Non-blocking | Recorded; treated as `PROPOSED METHODOLOGY` throughout |
| `SOURCE-GAP-OBS-04` | No dedicated scenario isolates the Engineering-tier telemetry-health sub-view or the Product/Operations tier specifically | §29-30, §41 | Non-blocking | Recorded as `THIN COVERAGE`, not force-fit to an existing scenario |

## 44. Source Contradictions

None found. No genuine conflict was identified between PS §12/§52.15, `architecture.md` §27/§31/§47.16, `interfaces.md` §19/§23/§29, `conventions.md` §17, or any of the seven already-generated downstream documents' own observability-adjacent statements.

---

## Final Report

- **Document status:** PRE-IMPLEMENTATION — Level 0 (RESEARCH), Version 1.0.0.
- **`OBS-NNN` entry count:** 3/3 (`OBS-001` Executive, `OBS-002` Engineering, `OBS-003` Product/Operations), in `architecture.md` §31.1's exact order.
- **Dashboard-tier coverage:** 3/3 tiers fully elaborated against the 20-field entry schema.
- **Metric coverage:** All 13 `interfaces.md` §19.2 Standard Metrics mapped to at least one `OBS-NNN` tier; 2 derived metrics identified and labeled; 4 already-named upstream metrics from other chain documents consumed (`tmg.schema_staleness_event.count`, `verifier.pass_rate`/`.escalations_triggered.count`/`.acceptance_rate_drift`, `inference_serving.*`, `explainability.audit_write_failure.count`/`.stage_blocked_due_to_audit_failure.count`) without redefinition.
- **Interface coverage:** `interfaces.md` §19 (Log/Metrics/Span/Trace-Chain/Audit), §23 (Events), §29.1 (`ExplanationRecord`) all cited, none redefined.
- **Event coverage:** All 14 Standard Event Types (§23.2) cited; no new event type introduced.
- **Audit/explainability coverage:** The full 6-category H15 mapping (§27) complete; the `EC-198` fail-closed exception stated precisely and **not** generalized to all observability failures (§20, §39); the `EC-199` retrievability-vs-presentation boundary preserved (§12, §27).
- **Edge-case coverage:** 6/6 candidate edge cases (`EC-066`, `EC-067`, `EC-070`, `EC-076`, `EC-198`, `EC-199`) verified directly against the current `edge-cases.md`; their real coverage status (2 `DIRECTLY COVERED`, 2 `PARTIALLY COVERED`, `EC-076` cited by reference only) preserved honestly, not upgraded.
- **Scenario coverage:** `scenario-matrix.md` was checked directly. **Finding: no `SCN-OBS-*` domain exists, but Domain AC ("Observability / Audit," `SCN-AUDIT-001`–`004`) does exist and is this document's actual dedicated scenario domain** — used throughout instead of a fabricated `SCN-OBS-*` reference. This corrects a preliminary assumption stated in the generation prompt itself.
- **Requirement coverage:** NFR-006, NFR-010, NFR-014 (by citation), OBJ-011, AC-052, H15, SEC-008, SEC-013 (by citation) all traced in §40's Cross-Document Coverage Matrix.
- **Source-gap count:** 4 (`SOURCE-GAP-OBS-01`–`04`), all non-blocking.
- **Contradiction count:** 0.
- **Proposed-threshold count:** 6 concrete numeric thresholds/intervals proposed across §28-33, all labeled `PROPOSED DEFAULT — VALIDATE LOCALLY`; several procedural sections labeled `PROPOSED METHODOLOGY` (collector-layer design, idempotent event consumption, dead-letter recovery, cardinality-ceiling detection, sampling policy, alert lifecycle, SLI/SLO framework, audit/debug retrieval interface shape).
- **Known limitations:** No local benchmark or production-traffic evidence exists for any proposed threshold; the audit/debug retrieval interface (§12) is a conceptual design, not a defined API.
- **Fail-open/fail-closed distinction confirmed:** Preserved throughout (§4 item 4, §20, §27, §39) — only the required-audit-write-failure case fails closed; every other observability failure fails open per root `CLAUDE.md` rule 2.
- **File-scope confirmation:** Only `docs/observability.md` was created. No upstream or sibling downstream document was modified. `eval.md`, `SCALING.md`, `implementation-plan.md`, `requirements-traceability.md`, and ADRs were not generated or cascaded into.

## Observability Readiness

READY FOR NEXT DOCUMENTATION PHASE
