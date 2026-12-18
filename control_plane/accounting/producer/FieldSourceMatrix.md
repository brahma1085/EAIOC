# REM-P0.1.B-04 — Honest Canonical Measurement Producer — field-source matrix and design record

**Status of this note:** the committed **field-source matrix** (Deliverable (3)) and the design record of the unit. It binds this unit only and overrides no Tier 1–3 document. Authority for scope: `docs/execution-plan.md` v1.1.24 §18.14.9, row `REM-P0.1.B-04`; decisions Q3, Q10, Q11; `interfaces.md` §28.1 (58 members, HD-1 to HD-4, DB-1), §28.2; `architecture.md` §27.1, §27.3; `conventions.md` §14.1, §14.3, §14.4. Open and not worked around: `SOURCE-GAP-EXECPLAN-11` (no quality evaluator), `SOURCE-GAP-EXECPLAN-12` (applicability), `SOURCE-GAP-EXECPLAN-15` (counterfactual baseline).

## 1. What the unit does

`ExecutionEntryProducer` (package `com.eaioc.controlplane.accounting.producer`, a **new sibling** of `accounting.ledger` and `accounting.measurement`: the approved `MeasurementScopeTest` pins the latter's exact file list, so it is not extended) maps one execution's evidence to a `CostLedgerEntry` and writes it **only** through `ExecutionLedgerWriter`:

* provider usage and result (`REM-P0.5.C-01`: `ExecutionResult`, `ExecutionUsage`), configured pricing (`REM-P0.4.B-01`: `PricingResolution`, `ModelPricing`) and plain local measurements (`LocalMeasurements`) go in;
* provenance (`DIRECTLY_MEASURED`, `DERIVED`, `ESTIMATED`, `NOT_MEASURED`) is kept in the `REM-P0.1.B-03` measurement record, one attempt per call;
* an entry is `verified = true` only when every required member is evidenced; every entry produced from real P0 inputs is `verified = false`, and this document states why, member by member.

It is a plain class: no `@Component`, no composition root (`REM-P0.6.C-01`, `SOURCE-GAP-EXECPLAN-40`), no logging, no dependency on `policy.*`, `core/`, `benchmarking`, `evaluation`, the Sanitizer or the Output Controller (local measurements enter as plain numbers).

## 2. The five source classes

Each member is assigned **exactly one** class. A class says what the member's source can honestly be; the per-request outcome is the provenance in the measurement record.

| Class | Meaning |
|---|---|
| `DIRECTLY_MEASURED` | Observed directly from a trustworthy source (for example a provider-reported usage member) |
| `DERIVED` | Computed from named, trustworthy, themselves-evidenced inputs |
| `NOT_YET_MEASURED` | No source exists in the P0 tree yet (the producing stage or layer is not built) |
| `INAPPLICABLE_CONTRACT_AUTHORIZED` | Inapplicable only because the contract authorizes it: HD-4's two nullable members. **No other applicability is authorized and none is claimed** |
| `REQUIRES_FUTURE_SOURCE_OR_DECISION` | Needs a future source or a human decision the corpus does not supply |

`model.reasoning_tokens` is `DIRECTLY_MEASURED` (it is measured when the provider reports it) and is `null` when unreported (HD-4, "where available"); `cost.tool` is the only `INAPPLICABLE_CONTRACT_AUTHORIZED` member and is `null` only. A `null` in either does not by itself make the entry unverified (HD-4).

## 3. Canonical members — all 58 of `interfaces.md` §28.1

Coverage by class: 6 `DIRECTLY_MEASURED`, 4 `DERIVED`, 1 `INAPPLICABLE_CONTRACT_AUTHORIZED`, 34 `NOT_YET_MEASURED`, 13 `REQUIRES_FUTURE_SOURCE_OR_DECISION`. **The 58-field coverage gap is stated here, not concealed:** 10 members (6 directly measured + 4 derived) can ever be evidenced by this producer from real P0 inputs, and even they only under the conditions in the last column; the other 48 cannot be evidenced at all in P0 (`cost.tool` is `null` by HD-4). Hence every real-input entry is `verified = false`.

| Member | Kind | Source class | Source rule / why not measured |
|---|---|---|---|
| `input.raw_input` | TOKENS | REQUIRES_FUTURE_SOURCE_OR_DECISION | local counter estimate only; no certified token-counting source (Request B) |
| `input.sanitized` | TOKENS | REQUIRES_FUTURE_SOURCE_OR_DECISION | local counter estimate only; no certified token-counting source (Request B) |
| `input.query_compressed` | TOKENS | NOT_YET_MEASURED | no query compression stage exists in P0 |
| `input.context` | TOKENS | NOT_YET_MEASURED | no context-assembly count source in P0 |
| `input.retrieved` | TOKENS | NOT_YET_MEASURED | no retrieval layer exists in P0 |
| `input.pruned` | TOKENS | NOT_YET_MEASURED | no pruning stage exists in P0 |
| `input.deduplicated` | TOKENS | NOT_YET_MEASURED | no deduplication stage exists in P0 |
| `input.context_compressed` | TOKENS | NOT_YET_MEASURED | no context compression stage exists in P0 |
| `input.cached_input` | TOKENS | DIRECTLY_MEASURED | provider-reported cached-input tokens, only when the provider reports the member |
| `input.uncached_input` | TOKENS | DERIVED | provider input tokens, only when cached-input tokens are reported as zero (inclusion semantics undefined) |
| `output.raw_output` | TOKENS | REQUIRES_FUTURE_SOURCE_OR_DECISION | local counter estimate only; no certified token-counting source (Request B) |
| `output.optimized_output` | TOKENS | REQUIRES_FUTURE_SOURCE_OR_DECISION | local counter estimate only; no certified token-counting source (Request B) |
| `output.truncated` | TOKENS | NOT_YET_MEASURED | output controls report a boolean, not a token count; no count source |
| `output.expanded_retry` | TOKENS | NOT_YET_MEASURED | no expanded-retry mechanism exists in P0 |
| `cache.exact_hits` | COUNT | NOT_YET_MEASURED | no cache layer exists in P0 |
| `cache.semantic_hits` | COUNT | NOT_YET_MEASURED | no cache layer exists in P0 |
| `cache.misses` | COUNT | NOT_YET_MEASURED | no cache layer exists in P0 |
| `cache.writes` | COUNT | NOT_YET_MEASURED | an event count; the provider reports cache-write tokens, not events |
| `cache.reads` | COUNT | NOT_YET_MEASURED | an event count; the provider reports cache-read tokens, not events |
| `cache.cacheable_tokens` | TOKENS | NOT_YET_MEASURED | no cache layer exists in P0 |
| `cache.reused_tokens` | TOKENS | NOT_YET_MEASURED | no cache layer exists in P0 |
| `model.selected` | LABEL | DIRECTLY_MEASURED | the model identifier the provider result reports |
| `model.candidate` | LABEL | NOT_YET_MEASURED | no model router exists in P0 |
| `model.routing_decision` | LABEL | NOT_YET_MEASURED | no model router exists in P0 |
| `model.escalation` | FLAG | NOT_YET_MEASURED | no model router exists in P0 |
| `model.reasoning_budget` | LABEL | NOT_YET_MEASURED | no reasoning-budget control exists in P0 |
| `model.reasoning_tokens` | TOKENS | DIRECTLY_MEASURED | provider-reported reasoning tokens; null when unreported (HD-4, where available) |
| `tools.calls_attempted` | COUNT | NOT_YET_MEASURED | no tool layer exists in P0 |
| `tools.calls_avoided` | COUNT | NOT_YET_MEASURED | no tool layer exists in P0 |
| `tools.output_tokens` | TOKENS | NOT_YET_MEASURED | no tool layer exists in P0 |
| `tools.filtered_tokens` | TOKENS | NOT_YET_MEASURED | no tool layer exists in P0 |
| `tools.cached_calls` | COUNT | NOT_YET_MEASURED | no tool layer exists in P0 |
| `workflow.steps_planned` | COUNT | NOT_YET_MEASURED | no workflow planner exists in P0 |
| `workflow.steps_executed` | COUNT | NOT_YET_MEASURED | no workflow layer exists in P0 |
| `workflow.steps_skipped` | COUNT | NOT_YET_MEASURED | no workflow layer exists in P0 |
| `workflow.early_exits` | COUNT | NOT_YET_MEASURED | no early-exit mechanism exists in P0 |
| `workflow.retries` | COUNT | REQUIRES_FUTURE_SOURCE_OR_DECISION | a record cannot tell a retry from a duplicate attempt and Q9 is undecided; not derived |
| `cost.input` | MONEY | DERIVED | input tokens x configured input rate, only when cached-input, cache-read and cache-write tokens are reported as zero |
| `cost.output` | MONEY | DERIVED | output tokens x configured output rate, only when reasoning tokens are unambiguous or are declared included in output tokens with no differing reasoning rate |
| `cost.cache` | MONEY | DERIVED | zero only when cached-input, cache-read and cache-write tokens are all reported as zero; no cache-write rate exists |
| `cost.compression` | MONEY | NOT_YET_MEASURED | no compression stage exists in P0 |
| `cost.tool` | MONEY | INAPPLICABLE_CONTRACT_AUTHORIZED | no tool layer exists in P0; null per HD-4 (where available); no other applicability is authorized |
| `cost.total_optimized` | MONEY | REQUIRES_FUTURE_SOURCE_OR_DECISION | needs compression, tool, routing and other charges; no source; no savings claim |
| `cost.baseline_estimated` | MONEY | REQUIRES_FUTURE_SOURCE_OR_DECISION | needs a comparable baseline (SOURCE-GAP-EXECPLAN-15) |
| `cost.net_savings` | MONEY | REQUIRES_FUTURE_SOURCE_OR_DECISION | needs comparable baseline and actual cost evidence; no savings assertion |
| `cost.savings_pct` | PERCENT | REQUIRES_FUTURE_SOURCE_OR_DECISION | needs comparable baseline and actual cost evidence; no savings assertion |
| `performance.e2e_latency_ms` | MILLIS | DIRECTLY_MEASURED | caller-supplied wall-clock milliseconds |
| `performance.ttft_ms` | MILLIS | DIRECTLY_MEASURED | provider-reported time to first token; null for a non-streaming invocation, then not measured |
| `performance.model_latency_ms` | MILLIS | DIRECTLY_MEASURED | provider-attempt latency the result reports |
| `performance.compression_latency_ms` | MILLIS | NOT_YET_MEASURED | no compression stage exists in P0 |
| `performance.cache_latency_ms` | MILLIS | NOT_YET_MEASURED | no cache layer exists in P0 |
| `performance.tool_latency_ms` | MILLIS | NOT_YET_MEASURED | no tool layer exists in P0 |
| `quality.correctness_score` | SCORE | REQUIRES_FUTURE_SOURCE_OR_DECISION | no quality/task-success evaluator exists (SOURCE-GAP-EXECPLAN-11) |
| `quality.relevance_score` | SCORE | REQUIRES_FUTURE_SOURCE_OR_DECISION | no quality/task-success evaluator exists (SOURCE-GAP-EXECPLAN-11) |
| `quality.schema_compliance` | FLAG | NOT_YET_MEASURED | not derived from an output-controls outcome in this unit |
| `quality.semantic_preservation` | SCORE | REQUIRES_FUTURE_SOURCE_OR_DECISION | no quality/task-success evaluator exists (SOURCE-GAP-EXECPLAN-11) |
| `quality.user_task_score` | SCORE | REQUIRES_FUTURE_SOURCE_OR_DECISION | no quality/task-success evaluator exists (SOURCE-GAP-EXECPLAN-11) |
| `quality.safety_validation` | FLAG | NOT_YET_MEASURED | no safety-validation outcome source exists in P0 |

## 4. Retained, non-canonical, measurement-bearing members — 16

These are not among the 58. They are tracked because a `verified = true` entry must not rest on a placeholder in a field a consumer reads (`BaselineRunner` reads `baseline_cost`, `currency`, `performance.e2e_latency_ms` from a verified entry). **No retained member is declared equivalent to, or an alias of, a canonical member (D-2)**; the `retained.` prefix is this table's label, not a ledger name.

| Member | Kind | Source class | Source rule / why not measured |
|---|---|---|---|
| `retained.baseline_input_tokens` | TOKENS | REQUIRES_FUTURE_SOURCE_OR_DECISION | needs a comparable baseline (SOURCE-GAP-EXECPLAN-15) |
| `retained.baseline_output_tokens` | TOKENS | REQUIRES_FUTURE_SOURCE_OR_DECISION | needs a comparable baseline (SOURCE-GAP-EXECPLAN-15) |
| `retained.actual_input_tokens` | TOKENS | DIRECTLY_MEASURED | provider-reported input tokens (mapping inferred from the field name) |
| `retained.actual_output_tokens` | TOKENS | DIRECTLY_MEASURED | provider-reported output tokens (mapping inferred from the field name) |
| `retained.cached_tokens` | TOKENS | NOT_YET_MEASURED | not declared equivalent to input.cached_input (D-2); no separate source |
| `retained.tokens_avoided_by_pruning` | TOKENS | NOT_YET_MEASURED | no pruning stage exists in P0 |
| `retained.tokens_avoided_by_cache` | TOKENS | NOT_YET_MEASURED | no cache layer exists in P0 |
| `retained.tokens_avoided_by_early_exit` | TOKENS | NOT_YET_MEASURED | no early-exit mechanism exists in P0 |
| `retained.optimizer_overhead_tokens` | TOKENS | NOT_YET_MEASURED | no optimizer stage exists in P0 |
| `retained.baseline_cost` | MONEY | REQUIRES_FUTURE_SOURCE_OR_DECISION | needs a comparable baseline (SOURCE-GAP-EXECPLAN-15); a placeholder here would feed the baseline reader |
| `retained.actual_cost` | MONEY | DERIVED | cost.input + cost.output + cost.cache, only when all three are evidenced |
| `retained.cached_cost_saved` | MONEY | NOT_YET_MEASURED | no cache-savings source; no savings assertion |
| `retained.optimizer_cost` | MONEY | NOT_YET_MEASURED | no optimizer stage exists in P0 |
| `retained.gross_savings` | MONEY | REQUIRES_FUTURE_SOURCE_OR_DECISION | needs comparable baseline and actual cost evidence; no savings assertion |
| `retained.net_savings` | MONEY | REQUIRES_FUTURE_SOURCE_OR_DECISION | needs comparable baseline and actual cost evidence; no savings assertion |
| `retained.net_savings_pct` | PERCENT | REQUIRES_FUTURE_SOURCE_OR_DECISION | needs comparable baseline and actual cost evidence; no savings assertion |

## 5. How `verified` is decided

`verified = true` **only if** every non-nullable canonical member (56 of 58) **and** every one of the 16 retained members above is `DIRECTLY_MEASURED` or `DERIVED`. `ESTIMATED` and `NOT_MEASURED` never count; no placeholder is ever counted as a measurement; the two HD-4 nullable members never affect the flag. **This is stricter than the registered row** (which names only "every non-nullable canonical member") and is **disclosed as a deviation, not a silent addition** — without it a placeholder `baseline_cost = 0.0` could reach the baseline reader inside a verified entry (Architect pre-flight Q3).

A `DB-1` **member** placeholder (`0` / `0.0` / `false` / `"unknown"`) is written into a ledger field **only** for a non-evidenced non-nullable member, so any entry that holds one is `verified = false` by construction. The attribution fields `currency` and `pricing_version` are **not** members: they read `"unknown"` when pricing is unusable and do not affect `verified`, so a (test-fixture-only) entry with explicit evidence over unusable pricing could be verified with `currency = "unknown"`; this is unreachable from production and is carried to the `REM-P0.6.C-01` pre-flight. An `ESTIMATED` value is **never** written into a ledger field; it lives only in the measurement record. `ExecutionEvidence.requiringVerified()` turns an unevidenced member into `UnevidencedMemberException` (the attempt is recorded, nothing is written).

## 6. The honesty rules the producer applies (no new semantics)

* The corpus does **not** say whether provider `input_tokens` includes cached tokens or `output_tokens` includes reasoning tokens (`interfaces.md` §7.2 `LLMUsage` is silent; `conventions.md` §14.2 and `architecture.md` §27.3 use "Uncached Input Tokens" without a rule), and `ModelPricing` carries **no cache-write rate**. These are **a future source or decision** (no identifier is registered here). So: `cost.input` only when cached-input tokens are reported as **zero**; `cost.output` only when reasoning tokens are reported as zero, or are unreported and the model has no reasoning, or (`REM-P0.6.C-06`) the reporting adapter declares them included in `output_tokens` and the reasoning rate is absent or numerically equal to the output rate (the output tokens are then charged once, never with reasoning tokens added; with a differing rate and unreported or non-zero reasoning, `cost.output` and `retained.actual_cost` are not measured). The declaration is the adapter's, not a corpus rule; without it (`UNKNOWN`) the first two cases alone apply; `cost.cache` is zero only when cached-input, cache-read and cache-write tokens are **all reported as zero**; cache-read or cache-write tokens reported **above zero** leave `cost.input` (the same inclusion question: does `input_tokens` include them?), `cost.cache` (no cache-write rate) and `retained.actual_cost` not measured, while `cost.output` is unaffected; a non-null `cacheWriteTokens > 0` also invalidates the `REM-P0.4.B-01` upper-bound claim. A provider that reports `null` for those members leaves cost **not measured** — `null` is "not reported", not zero. **Disclosed consequence:** real adapters usually report `null` for some of these, so `retained.actual_cost` is mostly not measured.
* Cost is computed only when pricing was found **and** is for the result's provider and model, in the pricing's own currency; no conversion, no assumed currency (`currency` is `"unknown"` when pricing is unusable, never `USD`). Missing pricing or missing usage leaves cost fields not measured, not zero.
* If the measurement store already holds an earlier attempt for the same `(tenant_id, request_id)`, earlier usage is not in this evidence, so every usage-based execution total is **not measured**. The read is best-effort and not atomic (`REM-P0.1.B-03`).
* A result whose `request_id` differs from the request is rejected (nothing is recorded or written). A result whose `model_id` or `provider_id` differs from the request's is **allowed**: the entry's attribution and `model.selected` use what the result reports, and pricing must match the result, not the request. A result with `FinishReason.ERROR` is recorded as a `FAILED` attempt, but its billable usage is still measured.
* Exact `tokens × rate / 1000` arithmetic that falls outside the measurement record's bounds (24 integer digits, scale 24) is **not measured** with a note, never an exception.
* Local token counts (Sanitizer, Output Controls) are **local counter estimates**: `ESTIMATED`, never evidence, never written to a ledger field (Request B: no certified token-counting source).
* Explicit, caller-asserted evidence exists **only as a package-private channel** for a labelled `src/test` fixture; no public member accepts a measurement or a map. A production caller cannot assert evidence (Architect condition C1; reflection- and behavior-tested). Caller-asserted provenance is the `REM-P0.1.B-03` limitation.

## 7. Where provenance lives, and the retained-field disposition

* **Measurement record** (`ExecutionMeasurementStore`, one attempt per call, 57 of the 64-measurement cap): the 54 numeric/boolean canonical members plus `retained.actual_input_tokens`, `retained.actual_output_tokens`, `retained.actual_cost`. A boolean is recorded as 1/0, unit `boolean`.
* **`ProducedEntry.fieldProvenance()`** (all 74): the four string-valued members (`model.selected`, `model.candidate`, `model.routing_decision`, `model.reasoning_budget`) and the other 13 retained members, which cannot be held in the record (a measurement needs a number; 74 exceeds the cap). Row item (5) is therefore met in full only for the 57 recorded members; the rest is carried in `ProducedEntry`, and this is stated, not hidden.
* **The 29 retained fields:** identity (`entry_id` = `ExecutionEntryIdentity`, `request_id`, `tenant_id`) and caller pass-throughs (`organization_id` required non-blank — a unit-local guard, **no** tenant/organization semantics, `SOURCE-GAP-EXECPLAN-46` stays open — `task_id`, `agent_id`, `session_id`, `timestamp`; the producer reads no clock); attribution (`currency`, `pricing_version`, `model_id`, `provider_id`, which carry pricing provenance through existing approved fields only, Q11); `savings_by_stage` is an empty map (no stage attribution); the 16 measurement-bearing ones are table §4 above. No canonical field is added.

## 8. Disclosed limitations (carried, none closed)

* No logging is added by this unit (observability is outside the row); the unit is **not integrated** — nothing in production calls it (`REM-P0.6.C-01`, `SOURCE-GAP-EXECPLAN-40`).
* The sanctioned write path is convention-enforced (a public `CostLedgerStore.write` can bypass `ExecutionLedgerWriter`); the existence/prior-attempt check is best-effort and non-atomic; storage is in-memory and process-lifetime; provenance is caller-asserted. The Q9 reject-versus-same-result tension, recording every attempt including a rejected duplicate (the producer records its own attempt before writing; a duplicate propagates), and the failed-first-execution consequence stay undecided and are carried to `REM-P0.6.C-01`.
* This matrix is an **input to**, not a substitute for, `REM-P0.2.B-03`: it decides nothing under that unit's applicability (iii) or attainability of a `verified = true` entry (v). `workflow.retries` is deliberately not derived (a record cannot tell a retry from a duplicate attempt).
* Requests A (policy currency) and B (production tokenizer) are untouched and remain OPEN; no savings or net-savings is asserted; no Path A capture; no quality source is invented; `interfaces.md` §28.1, HD-4 and DB-1 are unchanged.
* Carried forward: `REM-P0.6.C-01` must use this producer and `ExecutionLedgerWriter` exclusively, supply `LocalMeasurements`/`PricingResolution`, decide prompt flattening and the `ControlPlaneError` mapping, and decide the Q9 items.
