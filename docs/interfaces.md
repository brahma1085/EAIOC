# Interfaces Specification
# Enterprise Agent & LLM Inference Optimization Control Plane

---

**Document ID:** EAIOC-INTF-001
**Status:** PRE-IMPLEMENTATION — Pending stakeholder approval
**Source (authoritative):** `Ent_Agent_LLM_Inference_Opt_Control_Plane_problemstatement.txt` (as hardened 2026-09-15, PS §52; reconciled 2026-09-16, PS §51.13)
**Engineering Spec cross-reference:** `Ent_Agent_LLM_Inference_Opt_Control_Plane_Engineering_Spec.md` (EAIOC-SPEC-001 Rev 1.4)
**Architecture cross-reference:** `architecture.md` (EAIOC-ARCH-001 Rev 1.4)
**Date:** 2026-09-08
**Version:** 1.4.0
**Amendment history:**
- 1.0.0 (2026-09-08) — Baseline: INTF-001–049 across §1–41, drawn directly from the Problem Statement and an early draft of `architecture.md`.
- 1.1.0 (2026-09-10) — §42 added: Dynamic Execution Interfaces (INTF-050–062), propagating ARCH §46 / SPEC §41 / PS §51.
- 1.2.0 (2026-09-16) — §43 added: Hardening Interfaces (INTF-063–071), propagating ARCH §47 / SPEC §42 / PS §52 (H01–H20, OBJ-023–035, SEC-011–016, NFR-014, AC-039–053). TOC corrected (§42 was missing from the Table of Contents; §43 added). §41's "Recommended Next Documentation Artifact" corrected — it previously recommended generating the Engineering Specification, which already exists as EAIOC-SPEC-001 and precedes this document in the authoritative chain (PS → Engineering Spec → Architecture → Interfaces); it now correctly points to `conventions.md`.
- (no version change; document Version remains 1.2.0 by human versioning decision, 2026-09-25) 2026-09-25 — execution-plan v1.0.11 / DB-3 correction: §18 `run_baseline()` return type `EvaluationRun` → `BaselineEvaluationRecord` and the new schema `BaselineEvaluationRecord` (INTF-030 now lists 4 schemas), with the retrieval/consumption and no-measurement rules; §24 versioning note; §28.1, §28.2, §36 and §40.2 notes. Migration statement: see the §24 versioning note (inference: no implemented consumer exists; `eval.md` and `implementation-plan.md` are annotated). Human contract decisions of 2026-09-25 recorded by this correction (not source-derived): `BaselineEvaluationRecord.schema_version` `1.0.0`; the source-entry field `source_entry_id`; the record carries `run_type` (`BASELINE`); the count basis count-all-then-verify; a failed baseline measurement makes `run_baseline()` fail without a result; and the retention of Version 1.2.0 recorded by this entry.
- 1.3.0 (2026-10-05) — §44 added: T1.1 Sanitizer Contract (INTF-072), under human decisions HD-CG-P0.3-05 (input carrier `ControlPlaneRequest.user_input`; `ContextItem.content_type` reused only where a real `ContextItem` exists), HD-CG-P0.3-06 (deterministic token counting, with the counter's identity and version carried on every count) and HD-CG-P0.3-07 (interface ID INTF-072). Adds the §37.1 T1.1 row. The counter identity and version are recorded by HD-CG-P0.3-09 (`counter_id` `JTOKKIT_CL100K_BASE`, `counter_version` `1.1.0`; §44.2, §44.4). Version 1.3.0 is the MINOR bump for an additive section (interfaces §1.3, inference; no separate version decision is recorded): INTF-072 is a new T1.1-specific contract and INTF-001–071 are unchanged. No existing interface (INTF-001–071) is modified. Consistent with the frozen T1.1 normalization-failure behaviour: fail-open RESTORE_ORIGINAL (`architecture.md` §11.1, §30; `conventions.md` §16.2). This wording does not cover token-counter failure; that is governed by HD-CG-P0.3-18 and HD-CG-P0.3-19 (§44.4). CIS is not part of this contract.
- (no version change; document Version remains 1.3.0) 2026-10-06 — T1.1 Sanitizer Contract §44 amendment under human decisions HD-CG-P0.3-18 (counter-failure result at the contract layer: no `SanitizerOutput`, no fabricated/nullable/fallback/verified count, no new error code, never RESTORE_ORIGINAL) and HD-CG-P0.3-19 (layer reconciliation: pipeline recovery of a failed optional stage follows EC-114, with the pre-stage representation). Recorded in §44.4 and §44.5. SOURCE-GAP-EXECPLAN-27 and -28 resolved by those decisions. No interface INTF-001–071 changed.
- (no version change; document Version remains 1.3.0) 2026-10-08 — `FallbackAction` canonical-definition correction under `ADR-0007` (human decision HDR-3, EAIOC P0→P1 Architecture Readiness Review). Two conflicting `FallbackAction` definitions existed (§17, §22.1 — previously `CORE-GAP-04`). §22.1's definition (superset, includes `max_cost`, co-located with `FallbackStrategy`, its own actual consumer) is selected as canonical; §17's local duplicate is marked deprecated and now refers to §22.1. No enum value or field invented; no existing field removed. `OptimizationPlan.fallback_strategy`/`OptimizationStage.fallback_on_failure` (§3.2) remain deferred in the P0 core foundation for independent reasons (`CORE-GAP-03`, `EscalationPolicy` still undefined) — this correction removes the `CORE-GAP-04` half of that deferral's cause but does not itself realize either field in P0.
- 1.4.0 (2026-10-26) — Tenant-scope correction for `SOURCE-GAP-EXECPLAN-45`, human-authorized (decisions G1–G7 and G9; no G8 was issued, `docs/execution-plan.md` v1.1.19 §19.2.9), propagating `architecture.md` §49. §1.12 restated (conformance decided per usage); §2.1 note; §5.1 `ContextItem` gains `tenant_id` and `organization_id`; the context operations of §5.2–5.6, §5.8, §15, §42.2 and §42.11 gain an explicit `scope` input, and their request and result schemas carry or echo `request_id`, `tenant_id` and `organization_id`; §16 `MemoryEntry` and `MemoryRetrievalRequest` gain `organization_id`; §19.5, §21.3, §25.2, §27.1 and §27.2 aligned; §23.4 (proposed event types), §27.3 (Tenant Scope Contract and usage-specific conformance register) and §27.4 (platform security audit capability) added. **Versioning note:** §24.1 classes a required-field addition as MAJOR while §1.4 states additive fields are never breaking. The added fields are required, but no producer or consumer of these schemas exists in the repository (PRE-IMPLEMENTATION; no Java `ContextItem` and no context-operation implementation), so no migration exists. The document Version is raised to 1.4.0 and the per-schema `schema_version` question is recorded as open (`SOURCE-GAP-EXECPLAN-51`), not decided here. Nothing described is implemented.
- (no version change; document Version remains 1.4.0) 2026-12-08 — §1.7 correction: replaced wording that made security-critical failure handling optional and configurable. Security controls and mandatory audit-record obligations under Problem Statement §51.10 are stated as outside the ordinary optimization fallback, PII scrubbing required by policy as fail-closed under §22.2, and the optimization-stage rule now carries the required-by-policy exception of `conventions.md` §16.2. PII detector outcomes and the record types that count as mandatory audit records are not decided here. No interface or schema changed.

---

> **IMPORTANT:** This document defines **contracts and integration boundaries** between every major component of the Enterprise Agent & LLM Inference Optimization Control Plane. It does **not** contain implementation code.

> **CAUTION:** No interface defined here may introduce provider-specific assumptions into the core system. All provider differences must be encapsulated in adapter layers.

---

## Table of Contents

1. Interface Design Principles
2. External Entrypoint Interface
3. Optimization Decision Interface
4. Optimization Module Contract
5. Context Engine Interfaces
6. Cache Interfaces
7. LLM Provider Interface
8. Model Profile Interface
9. Model Routing Interface
10. Tool Interfaces
11. Agent Interface
12. Sub-Agent Interface
13. Developer / Coding Agent Interface
14. MCP / Tool Ecosystem Interface
15. RAG Interface
16. Memory Interface
17. Quality Validation Interface
18. Evaluation Interface
19. Observability Interface
20. Policy / Governance Interface
21. Security Interfaces
22. Fallback / Recovery Interface
23. Event Interface
24. Versioning and Compatibility
25. Failure Semantics
26. Idempotency / Retry / Cancellation
27. Tenancy and Isolation
28. Cost Accounting Interface
29. Decision Explanation Interface
30. Contract Testing
31. Non-Functional Interface Requirements
32. Reference Data Flows
33. Interface Anti-Patterns
34. Traceability
35. Implementation Boundary
36. Interface Inventory
37. Cross-Reference Matrix
38. Open Architectural Questions
39. Assumptions
40. Dependencies
41. Recommended Next Documentation Artifact
42. Dynamic Execution Interfaces
43. Hardening Interfaces — Operating Model, Governance, and Trust Boundaries (2026-09-15)
44. T1.1 Sanitizer Contract (INTF-072, 2026-10-05)


---

## 1. Interface Design Principles

*Traceability: PS §1, §24 (NFR-001–013); ARCH §1, §29*

### 1.1 Provider Neutrality

Every interface in the core system **must not** contain provider-specific logic or fields. Provider differences are encapsulated exclusively in adapter implementations.

**Rule:** If a field only applies to one provider, it belongs in a `provider_hints` opaque map, not in the core schema.

### 1.2 Agent / Framework Neutrality

The Control Plane must accept requests from any agent framework: LangChain, AutoGen, CrewAI, custom frameworks, Cursor, Claude Code, GitHub Copilot, Antigravity, and any future agent.

### 1.3 Versioned Contracts

Every interface carries a `schema_version` field. Breaking changes require a version increment. Format: `MAJOR.MINOR.PATCH`.

### 1.4 Backward Compatibility

A consumer compiled against `v1.x` must continue to work with any `v1.y` producer where `y >= x`. Additive fields are never breaking. Removed or renamed fields are always breaking.

### 1.5 Idempotency

Optimization decisions and cache writes must be idempotent with respect to the same `request_id`.

- `request_id`: top-level requests
- `task_id`: sub-tasks
- `tool_call_id`: tool invocations

### 1.6 Determinism Where Required

Policy-driven optimization must produce the same decision for the same input and the same policy version. Stochastic decisions must record their seed or similarity score for audit.

### 1.7 Fail-Open / Fail-Safe Behavior

Any optimization stage that fails must not block request completion, unless the optimization is explicitly required by policy (conventions.md §16.2). Every stage has an explicit fallback (see §22). The Control Plane is an accelerator, not a gatekeeper. This paragraph does not govern failures of security controls or mandatory audit-record obligations under Problem Statement §51.10.

Security controls and mandatory audit-record obligations identified by Problem Statement §51.10 are not optional optimization stages. Failures covered by that section must not be treated as ordinary optimization fallbacks. PII scrubbing required by policy also fails closed under §22.2. This section does not classify PII detector outcomes or determine which record types count as mandatory audit records.

### 1.8 Timeout and Cancellation

Every interface that performs I/O must support:
- `timeout_ms`: maximum time before abort
- `cancellation_token`: cooperative cancellation signal

### 1.9 Retry Semantics

Retries are permitted only for idempotent operations. Non-idempotent operations must not be retried automatically without explicit idempotency confirmation. Retry policy includes: `max_attempts`, `initial_delay_ms`, `backoff_multiplier`, `max_delay_ms`, `retryable_error_codes`.

### 1.10 Correlation IDs

Every interface request and response carries:
- `request_id`: globally unique identifier
- `correlation_id`: externally supplied trace anchor
- `span_id`: current span within the request
- `parent_span_id`: parent span for distributed tracing

### 1.11 Trace Propagation

The Control Plane propagates W3C Trace Context (`traceparent`, `tracestate`) across all internal and external calls.

### 1.12 Tenant Isolation

Every interface schema includes `tenant_id` and `organization_id`. No interface result may be shared across tenant boundaries.

A schema usage may omit the two fields only by **inheriting** a resolved scope from an enclosing schema or from an operation, and only when §27.3 records that usage with (a) the enclosing schema or operation, (b) its trusted scope source and (c) the enforcement mechanism of the inheritance. Conformance is decided per usage, never per type name. A usage that is not recorded, or whose inheritance is not enforceable, is **nonconformant**: a registered gap, not an exemption. A `tenant_id` or `organization_id` carried by a request or an item is a claim to be verified against the resolved scope (§27.3), never evidence of identity. The conformance register and the rules for context operations are in §27.3.

### 1.13 Security Boundaries

Interfaces do not transmit raw credentials. Credentials are referenced by secret handles. PII is classified at ingress and must not cross security boundaries without explicit policy authorization.

### 1.14 Policy Enforcement

Every interface that produces a decision must identify the policy version that governed it. Policy changes must be versioned and auditable.

### 1.15 Observability Requirements

Every interface call must produce: a structured log entry, a metric count, a latency measurement, and an event emission. No interface may fail silently.


---

## 2. External Entrypoint Interface

*Traceability: PS §2, §5, §32; ARCH §5, §8*

The `ControlPlaneRequest` is the canonical normalized representation of any request entering the Control Plane.

### 2.1 ControlPlaneRequest Schema

```
ControlPlaneRequest {

  // --- IDENTITY (all REQUIRED) ---
  schema_version:    string        // e.g., "1.0.0"
  request_id:        string        // UUID v4; globally unique; idempotency key
  correlation_id:    string        // External trace anchor
  tenant_id:         string        // REQUIRED; tenant isolation boundary
  organization_id:   string        // REQUIRED; organizational scope

  // --- ROUTING SCOPE ---
  application_id:    string
  agent_id:          string | null
  session_id:        string | null
  workflow_id:       string | null
  task_id:           string        // REQUIRED
  parent_task_id:    string | null
  iteration_number:  integer       // 0 for first call

  // --- REQUEST CLASSIFICATION (REQUIRED) ---
  request_type:      enum {
                       GENERIC_LLM, AGENTIC_WORKFLOW, DEVELOPER_CODING,
                       MULTI_AGENT, RAG, TOOL_ENABLED, BATCH, SUB_AGENT
                     }

  // --- CONTENT ---
  user_input:           string | null
  system_context:       InstructionContext | null
  developer_context:    InstructionContext | null
  conversation_history: ConversationContext | null
  retrieved_context:    RetrievalContext | null
  memory_references:    MemoryReference[] | null
  available_tools:      ToolContext | null
  agent_state:          AgentState | null

  // --- REQUIREMENTS ---
  model_preferences:    ModelPreferences | null
  quality_requirements: QualityRequirements       // REQUIRED
  latency_requirements: LatencyRequirements       // REQUIRED
  budget_constraints:   BudgetConstraints | null

  // --- GOVERNANCE ---
  security_classification:  SecurityClassification  // REQUIRED
  compliance_requirements:  string[]
  freshness_requirements:   FreshnessRequirements | null

  // --- OPTIMIZATION HINTS ---
  optimization_hints:   OptimizationHints | null
  bypass_optimization:  boolean                   // Default false

  // --- METADATA ---
  metadata:   map<string, string>
  timestamp:  ISO8601 string
  ttl_ms:     integer | null
}
```

> **Tenant-scope note (2026-10-26, §27.3).** `tenant_id` and `organization_id` in this schema are a **claimed pair**. Before any stage processes request content, the claimed pair is compared with the resolved scope produced by Trusted Identity and Tenant Scope Resolution (`architecture.md` §49.2) from an authenticated `AuthenticationContext` (§21.1) supplied as a separate input. This schema carries no authentication member and none is added. Missing, unresolvable or mismatched identity is rejected before content processing.

### 2.2 Sub-Type Schemas

```
InstructionContext {
  content:        string
  type:           enum { SYSTEM, DEVELOPER, USER }
  stability:      enum { STABLE, SEMI_STABLE, VOLATILE }
  token_estimate: integer
  version:        string | null
}

ConversationContext {
  turns:          ConversationTurn[]
  total_turns:    integer
  token_estimate: integer
  oldest_turn_at: ISO8601 string | null
}

ConversationTurn {
  turn_id:     string
  role:        enum { USER, ASSISTANT, TOOL, SYSTEM }
  content:     string
  timestamp:   ISO8601 string
  token_count: integer | null
  tool_calls:  ToolCall[] | null
}

ContextSource {
  source_id: string
  type:      enum { DOCUMENT, CODE_FILE, DATABASE, WEB, TOOL_RESULT, MEMORY, SUB_AGENT }
  uri:       string | null
  version:   string | null
  commit:    string | null
  branch:    string | null
  timestamp: ISO8601 string | null
}

QualityRequirements {
  min_quality_score:   float           // 0.0-1.0
  quality_tier:        enum { DRAFT, STANDARD, HIGH, CRITICAL }
  allow_degraded:      boolean
  validation_required: boolean
}

LatencyRequirements {
  max_e2e_latency_ms: integer | null
  max_ttft_ms:        integer | null
  interactive:        boolean
}

BudgetConstraints {
  max_input_tokens:     integer | null
  max_output_tokens:    integer | null
  max_cost_usd:         float | null
  max_reasoning_tokens: integer | null
}

SecurityClassification {
  level:          enum { PUBLIC, INTERNAL, CONFIDENTIAL, RESTRICTED }
  contains_pii:   boolean | null
  pii_categories: string[] | null
  data_residency: string[] | null
}

FreshnessRequirements {
  max_age_seconds:  integer | null
  require_live_data: boolean
  staleness_action:  enum { REJECT, WARN, ACCEPT }
}
```

### 2.3 Field Classification Table

| Field | Classification | Notes |
|---|---|---|
| `request_id` | REQUIRED | Idempotency key |
| `tenant_id` | REQUIRED | Isolation boundary |
| `organization_id` | REQUIRED | Policy scope |

> **Identity-pair clarification (R-i, `SOURCE-GAP-EXECPLAN-52`).** The notes "Isolation boundary" and "Policy scope" describe field roles; they do not define separate or substitutable isolation rules. For context operations, `tenant_id` and `organization_id` form the atomic pair defined by §27.3 TS-2 and are compared exactly against the resolved scope.
| `task_id` | REQUIRED | Unique per task |
| `request_type` | REQUIRED | Drives optimization path |
| `quality_requirements` | REQUIRED | Never omitted |
| `latency_requirements` | REQUIRED | Drives interactive vs. batch |
| `security_classification` | REQUIRED | Governs cache safety |
| `user_input` | REQUIRED (non-batch) | SENSITIVE if contains PII |
| `agent_id` | OPTIONAL | Null for non-agentic |
| `session_id` | OPTIONAL | Null for stateless |
| `parent_task_id` | OPTIONAL | Set for sub-agents |
| `conversation_history` | OPTIONAL | SENSITIVE |
| `available_tools` | OPTIONAL | Present for tool-enabled agents |
| `model_preferences` | OPTIONAL | Caller hints only |
| `budget_constraints` | OPTIONAL | Defaults from policy |
| `metadata` | OPTIONAL | Opaque extension |
| `optimization_hints` | OPTIONAL | Best-effort; not binding |


---

## 3. Optimization Decision Interface

*Traceability: PS §33 (OI-001–005); ARCH §14*

### 3.1 OptimizationDecisionRequest

```
OptimizationDecisionRequest {
  schema_version:    string
  request_id:        string
  request:           ControlPlaneRequest
  complexity_result: TaskComplexityResult | null
  available_stages:  string[]
  policy:            OptimizationPolicy
  provider_profiles: ModelProfile[]
  timestamp:         ISO8601 string
}
```

### 3.2 OptimizationPlan (Decision Output)

```
OptimizationPlan {
  schema_version: string
  request_id:     string
  plan_id:        string

  // EXECUTION PLAN
  selected_stages:    OptimizationStage[]
  skipped_stages:     SkippedStage[]
  optimization_depth: enum { MINIMAL, STANDARD, DEEP }

  // DECISIONS
  serve_from_exact_cache:    boolean
  serve_from_semantic_cache: boolean
  execute_retrieval:         boolean
  execute_compression:       boolean
  compression_depth:         enum { NONE, LIGHT, MODERATE, AGGRESSIVE } | null
  execute_deduplication:     boolean
  execute_pruning:           boolean
  execute_reordering:        boolean
  tool_selection_mode:       enum { ALL, SELECTIVE, NONE }
  allow_sub_agent_creation:  boolean
  model_routing_required:    boolean
  batch_eligible:            boolean

  // BUDGETS
  context_token_budget:   integer
  output_token_budget:    integer
  reasoning_budget:       enum { LOW, MEDIUM, HIGH, MAX }
  optimizer_cost_budget:  float | null

  // ECONOMICS
  expected_inference_cost_avoided: float
  expected_optimization_cost:      float
  expected_net_savings:            float
  expected_quality_impact:         float
  expected_latency_delta_ms:       integer
  optimization_confidence:         float

  // FALLBACK
  fallback_strategy: FallbackStrategy
  escalation_policy: EscalationPolicy

  // GOVERNANCE
  policy_version:              string
  policy_constraints_applied:  string[]
  decision_rationale:          DecisionRationale

  // TRACING
  span_id:   string
  timestamp: ISO8601 string
}

OptimizationStage {
  stage_id:          string
  stage_version:     string
  execution_order:   integer
  required:          boolean
  timeout_ms:        integer
  fallback_on_failure: FallbackAction
  config_overrides:  map<string, any>
}

SkippedStage {
  stage_id:          string
  reason:            enum {
                       COST_EXCEEDS_BENEFIT, POLICY_DISABLED, NOT_APPLICABLE,
                       PREREQUISITE_NOT_MET, CACHE_HIT, LATENCY_CONSTRAINT,
                       QUALITY_RISK_TOO_HIGH
                     }
  expected_savings:  float
  optimization_cost: float
  net_value:         float
  explanation:       string
}

DecisionRationale {
  summary:            string
  key_signals:        map<string, any>
  policy_references:  string[]
  model_references:   string[]
  history_references: string[]
}
```

### 3.3 Decision Types Supported

| Decision | When Applied |
|---|---|
| `serve_from_exact_cache` | Request matches exact cache entry; all checks pass |
| `serve_from_semantic_cache` | Semantically similar; freshness + auth checks pass |
| `execute_retrieval` | Retrieved context present or needed |
| `execute_compression` | Context exceeds budget after pruning |
| `execute_deduplication` | Multiple sources with potential overlap |
| `allow_sub_agent_creation` | Sub-agent expected value > cost |
| `model_routing_required` | Default model is not optimal for this task |
| `batch_eligible` | Non-interactive; can be deferred for batch pricing |
| `reasoning_budget` | Controls depth of model reasoning |
| `output_token_budget` | Caps generated output |
| `tool_selection_mode` | SELECTIVE = dynamic tool loading; NONE = no tools |

### 3.4 Hardening Extension (2026-09-15): Operating Mode and Decision Ownership

*Traceability: ARCH §47.5, §47.6; SPEC §42.1, §42.2; PS §52.1, §52.2; OBJ-023, OBJ-024; AC-039, AC-040*

`OptimizationPlan` (§3.2) and every per-stage decision it carries are extended with two additional fields, defined once here and reused by every interface in §43:

```
// Added to OptimizationPlan (§3.2), and to OptimizationStage / SkippedStage:
operating_mode:      OperatingMode          // See §43.10 for the shared enum definition
decision_ownership:  DecisionOwnership      // See §43.10 for the shared enum definition
```

A caller reading `OptimizationPlan.operating_mode` and `.decision_ownership` (or the per-stage equivalents on `OptimizationStage`) can always determine, for any decision, whether it was computed synchronously/asynchronously/hybrid and whether the Control Plane is advising, enforcing, or directly owning the resulting action — without inferring it from stage identity. `SkippedStage.reason` additionally accepts `DO_NOT_OPTIMIZE` (net-negative expected value; see §43's Verified Net Optimization Economics types) alongside the existing enum values — no existing value is removed or renumbered.

---

## 4. Optimization Module Contract

*Traceability: PS §7, §14; ARCH §23, §24*

Every optimization module (T0.x, T1.x, T2.x, T3.x, OI.x, CL.x, CE.x, TE.x, AL.x, AR.x, DA.x) must implement the following contract.

### 4.1 OptimizationModule Interface

```
interface OptimizationModule {
  module_id:      string
  module_version: string
  display_name:   string
  capability:     ModuleCapability
  schema_version: string

  applicability(context: ModuleContext) -> ApplicabilityResult
  estimate(context: ModuleContext)      -> ModuleEstimate
  optimize(context: ModuleContext)      -> OptimizationResult
  validate(original: ModuleContext, result: OptimizationResult) -> ValidationResult
  rollback(result: OptimizationResult) -> RollbackResult
  explain(result: OptimizationResult)  -> ExplanationRecord
  measure(result: OptimizationResult)  -> ModuleMeasurement
  health_check()                        -> HealthStatus
}
```

### 4.2 Supporting Types

```
ModuleCapability {
  type:                    enum { PRUNING, COMPRESSION, DEDUPLICATION, CACHING,
                                  ROUTING, RETRIEVAL, REORDERING, TOOL_OPTIMIZATION,
                                  AGENT_CONTROL, MEMORY, VALIDATION, EVALUATION }
  supported_request_types: RequestType[]
  requires_llm_call:       boolean
  is_reversible:           boolean
  is_deterministic:        boolean
  max_latency_ms:          integer
}

ApplicabilityResult {
  applicable:            boolean
  confidence:            float
  reason:                string
  prerequisites_met:     boolean
  missing_prerequisites: string[]
}

ModuleEstimate {
  applicable:              boolean
  expected_tokens_avoided: integer
  expected_cost_avoided:   float
  optimization_cost:       float
  expected_net_savings:    float
  expected_quality_impact: float
  expected_latency_ms:     integer
  confidence:              float
}

OptimizationResult {
  module_id:            string
  module_version:       string
  request_id:           string
  span_id:              string
  success:              boolean
  fallback_triggered:   boolean
  fallback_reason:      string | null
  output:               any
  measurement:          ModuleMeasurement
  reversibility_record: ReversibilityRecord | null
  timestamp:            ISO8601 string
}

ModuleMeasurement {
  input_tokens:                 integer
  output_tokens:                integer
  tokens_avoided:               integer
  optimization_overhead_tokens: integer
  latency_overhead_ms:          integer
  estimated_cost:               float
  actual_cost:                  float | null
  quality_impact:               float | null
  errors:                       ModuleError[]
  fallback_triggered:           boolean
}

ReversibilityRecord {
  original_content_ref: string
  transformation_type:  string
  removed_ranges:       ContentRange[]
  reason:               string
  confidence:           float
  recovery_pointer:     string
  expires_at:           ISO8601 string | null
}

ContentRange {
  start_token:  integer
  end_token:    integer
  content_hash: string
}
```

### 4.3 Module Lifecycle

```
DISCOVER  -> Module self-registers; declares capability, prerequisites, version
EVALUATE  -> applicability() + estimate() determine if module should run
DECIDE    -> OI-001 decides whether to include in OptimizationPlan
EXECUTE   -> optimize() runs against ModuleContext
VALIDATE  -> validate() runs quality gate
ACCEPT    -> measurement recorded; result passed to next stage
  OR
REJECT    -> rollback() called; fallback representation used
MEASURE   -> measure() records token/cost/quality delta
LEARN     -> Measurements feed EL-004 Continuous Policy Learning
```

### 4.4 Mandatory Module Reporting

| Field | Requirement |
|---|---|
| `input_tokens` | REQUIRED |
| `output_tokens` | REQUIRED |
| `tokens_avoided` | REQUIRED (0 if none) |
| `optimization_overhead_tokens` | REQUIRED |
| `latency_overhead_ms` | REQUIRED |
| `estimated_cost` | REQUIRED |
| `actual_cost` | REQUIRED when known; null otherwise |
| `quality_impact` | REQUIRED after validate() |
| `errors` | REQUIRED (empty array if none) |
| `fallback_triggered` | REQUIRED |


---

## 5. Context Engine Interfaces

*Traceability: PS §6.9–6.16, §34 (CL-001–007); ARCH §11, §15*

### 5.1 ContextItem — Universal Context Atom

```
ContextItem {
  item_id:             string
  content:             string
  content_type:        enum { TEXT, CODE, MARKDOWN, JSON, DIFF, LOG, TEST_OUTPUT,
                              TOOL_RESULT, MEMORY, SEARCH_RESULT, PLAN }
  token_count:         integer

  // PROVENANCE
  source:              ContextSource
  source_version:      string | null
  commit:              string | null
  branch:              string | null
  timestamp:           ISO8601 string | null
  last_verified_at:    ISO8601 string | null

  // SCORING
  freshness_score:     float | null    // 0.0-1.0
  relevance_score:     float | null    // 0.0-1.0
  utility_score:       float | null    // Composite: relevance x density x authority / cost
  information_density: float | null
  source_authority:    float | null

  // OPTIMIZATION STATE
  is_retained:         boolean
  is_compressed:       boolean
  is_deduplicated:     boolean
  compression_ratio:   float | null
  recovery_reference:  string | null   // CL-004: pointer for restoration
  dependency_refs:     string[]        // CL-001: IDs of dependencies
  confidence:          float

  // SECURITY
  security_classification: SecurityClassification
  requires_authorization:  boolean

  // TENANT SCOPE (§27.3)
  tenant_id:           string          // REQUIRED; non-null, non-blank; set once at creation from the resolved scope (§27.3 TS-4); never restamped
  organization_id:     string          // REQUIRED; non-null, non-blank; same rule; the pair is atomic and compared by exact, case-sensitive equality
}
```

### 5.2 Context Retrieval Interface

```
interface ContextRetriever {
  retrieve(scope: TenantIsolationContext, request: ContextRetrievalRequest) -> ContextRetrievalResult
  rerank(scope: TenantIsolationContext, items: ContextItem[], query: string, budget: integer) -> ContextItem[]
  estimate_retrieval(scope: TenantIsolationContext, request: ContextRetrievalRequest) -> RetrievalEstimate
}

ContextRetrievalRequest {
  request_id:            string
  query:                 string
  query_entities:        Entity[]
  retrieval_strategy:    enum { SEMANTIC, LEXICAL, HYBRID, DEPENDENCY_AWARE, ERROR_DRIVEN }
  max_tokens:            integer
  dynamic_k:             boolean     // Use adaptive Top-K (T1.12)
  max_k:                 integer
  freshness_requirement: FreshnessRequirements | null
  security_context:      SecurityContext
  tenant_id:             string
  organization_id:       string        // REQUIRED (§27.3); a claim that must equal the explicit `scope` input
  filters:               map<string, any>
}

ContextRetrievalResult {
  // TENANT SCOPE (§27.3) — echoes the verified request scope
  request_id:      string        // REQUIRED
  tenant_id:       string        // REQUIRED; equals the resolved scope
  organization_id: string        // REQUIRED; equals the resolved scope
  retrieval_id:     string
  items:            ContextItem[]
  total_tokens:     integer
  k_selected:       integer
  k_fixed_baseline: integer
  quality_score:    float | null
  latency_ms:       integer
}
```

### 5.3 Context Pruning Interface

```
interface ContextPruner {
  prune(scope: TenantIsolationContext, context: ContextItem[], request: PruningRequest) -> PruningResult
  estimate_pruning(scope: TenantIsolationContext, context: ContextItem[], request: PruningRequest) -> PruningEstimate
}

PruningRequest {
  // TENANT SCOPE (§27.3)
  request_id:      string        // REQUIRED; the originating ControlPlaneRequest.request_id, propagated unchanged
  tenant_id:       string        // REQUIRED; a claim that must equal the explicit `scope` input
  organization_id: string        // REQUIRED; a claim that must equal the explicit `scope` input
  query:               string
  entities:            Entity[]
  token_budget:        integer
  technique:           enum { SENTENCE, PARAGRAPH, EMBEDDING, LEXICAL,
                              METADATA, RECENCY, AUTHORITY, RULE_BASED, COMPOSITE }
  min_relevance_score: float
  preserve_invariants: CompressionInvariant[]
  reversible:          boolean
}

PruningResult {
  // TENANT SCOPE (§27.3) — echoes the verified request scope
  request_id:      string        // REQUIRED
  tenant_id:       string        // REQUIRED; equals the resolved scope
  organization_id: string        // REQUIRED; equals the resolved scope
  retained:                ContextItem[]
  removed:                 ContextItem[]
  tokens_before:           integer
  tokens_after:            integer
  tokens_removed:          integer
  false_pruning_risk:      float
  quality_impact_estimate: float
  reversibility_records:   ReversibilityRecord[]
}
```

### 5.4 Context Deduplication Interface

```
interface ContextDeduplicator {
  deduplicate(scope: TenantIsolationContext, context: ContextItem[], request: DeduplicationRequest) -> DeduplicationResult
}

DeduplicationRequest {
  // TENANT SCOPE (§27.3)
  request_id:      string        // REQUIRED; the originating ControlPlaneRequest.request_id, propagated unchanged
  tenant_id:       string        // REQUIRED; a claim that must equal the explicit `scope` input
  organization_id: string        // REQUIRED; a claim that must equal the explicit `scope` input
  technique:           enum { EXACT_HASH, NEAR_DUPLICATE, PARAGRAPH, CODE_AST, TOOL_OUTPUT }
  similarity_threshold: float
  preserve_canonical:  enum { FIRST, HIGHEST_AUTHORITY, MOST_RECENT }
}

DeduplicationResult {
  // TENANT SCOPE (§27.3) — echoes the verified request scope
  request_id:      string        // REQUIRED
  tenant_id:       string        // REQUIRED; equals the resolved scope
  organization_id: string        // REQUIRED; equals the resolved scope
  unique_items:    ContextItem[]
  removed_items:   ContextItem[]
  duplicate_pairs: DuplicatePair[]
  tokens_removed:  integer
}

DuplicatePair {
  original_item_id:  string
  duplicate_item_id: string
  similarity_score:  float
  technique_used:    string
}
```

### 5.5 Context Compression Interface

```
interface ContextCompressor {
  compress(scope: TenantIsolationContext, context: ContextItem[], request: CompressionRequest) -> CompressionResult
  estimate_compression(scope: TenantIsolationContext, context: ContextItem[], request: CompressionRequest) -> CompressionEstimate
}

CompressionRequest {
  // TENANT SCOPE (§27.3)
  request_id:      string        // REQUIRED; the originating ControlPlaneRequest.request_id, propagated unchanged
  tenant_id:       string        // REQUIRED; a claim that must equal the explicit `scope` input
  organization_id: string        // REQUIRED; a claim that must equal the explicit `scope` input
  query:                    string
  token_budget:             integer
  strategy:                 enum { EXTRACTIVE, MODEL_BASED, QUERY_AWARE,
                                   COARSE_TO_FINE, CODE_AWARE, ADAPTIVE }
  compression_ratio_target: float | null
  preserve_invariants:      CompressionInvariant[]
  quality_threshold:        float
  reversible:               boolean
}

CompressionResult {
  // TENANT SCOPE (§27.3) — echoes the verified request scope
  request_id:      string        // REQUIRED
  tenant_id:       string        // REQUIRED; equals the resolved scope
  organization_id: string        // REQUIRED; equals the resolved scope
  compressed_items:       ContextItem[]
  tokens_in:              integer
  tokens_out:             integer
  compression_ratio:      float
  quality_delta_estimate: float
  strategy_used:          string
  latency_ms:             integer
  reversibility_records:  ReversibilityRecord[]
  fallback_triggered:     boolean
}

CompressionInvariant {
  invariant_type: enum { ENTITY, CITATION, CODE_SIGNATURE, SECURITY_CONSTRAINT,
                         API_CONTRACT, ERROR_LOCATION, TEST_EXPECTATION }
  pattern:        string | null
  description:    string
}
```

### 5.6 Context Reordering Interface

```
interface ContextReorderer {
  reorder(scope: TenantIsolationContext, context: ContextItem[], request: ReorderingRequest) -> ReorderingResult
}

ReorderingRequest {
  // TENANT SCOPE (§27.3)
  request_id:      string        // REQUIRED; the originating ControlPlaneRequest.request_id, propagated unchanged
  tenant_id:       string        // REQUIRED; a claim that must equal the explicit `scope` input
  organization_id: string        // REQUIRED; a claim that must equal the explicit `scope` input
  query:                      string
  model_id:                   string
  strategy:                   enum { RECENCY, RELEVANCE, AUTHORITY, ANTI_LOST_IN_MIDDLE,
                                     CODE_DEPENDENCY, INSTRUCTION_PRECEDENCE }
  preserve_source_boundaries: boolean
}

ReorderingResult {
  // TENANT SCOPE (§27.3) — echoes the verified request scope
  request_id:      string        // REQUIRED
  tenant_id:       string        // REQUIRED; equals the resolved scope
  organization_id: string        // REQUIRED; equals the resolved scope
  reordered_items:        ContextItem[]
  original_order:         string[]
  position_bias_score:    float | null
  quality_delta_estimate: float
}
```

### 5.7 Context Budget Interface

```
interface ContextBudgeter {
  allocate(scope: TenantIsolationContext, request: BudgetAllocationRequest) -> BudgetAllocation
  check_overflow(scope: TenantIsolationContext, tokens_used: integer, budget: BudgetAllocation) -> OverflowAction
}

BudgetAllocationRequest {
  total_budget:     integer
  context_sections: ContextSection[]
  complexity:       TaskComplexity
  model_id:         string
  tenant_id:        string        // a claim that must equal the explicit `scope` input (§27.3); `organization_id` and `request_id` are absent (NONCONFORMANT, §27.3 register)
  workflow_id:      string | null
}

ContextSection {
  section_id:   string
  section_type: enum { SYSTEM, DEVELOPER, CONVERSATION, RETRIEVED,
                       TOOLS, MEMORY, AGENT_STATE, USER_INPUT }
  min_tokens:   integer
  max_tokens:   integer
  priority:     integer    // Lower = higher priority
}

BudgetAllocation {
  total_budget:      integer
  allocations:       map<string, integer>   // section_id -> token budget
  compaction_policy: CompactionPolicy
}

OverflowAction {
  action:                 enum { PROCEED, COMPACT, REJECT }
  compaction_steps:       string[]
  estimated_tokens_freed: integer
}
```

### 5.8 Dependency Graph Interface

```
interface ContextDependencyGraph {
  build(scope: TenantIsolationContext, items: ContextItem[])           -> DependencyGraph
  get_dependencies(scope: TenantIsolationContext, item_id: string)     -> string[]
  get_dependents(scope: TenantIsolationContext, item_id: string)       -> string[]
  impact_of_removal(scope: TenantIsolationContext, item_id: string)    -> ImpactAnalysis
  invalidate(scope: TenantIsolationContext, change_event: ChangeEvent) -> InvalidationResult
}

DependencyGraph {
  nodes:         map<string, GraphNode>
  edges:         GraphEdge[]
  graph_version: string
  tenant_id:       string        // REQUIRED (§27.3); the scope under which the graph was built; every graph operation must match it
  organization_id: string        // REQUIRED (§27.3)
}

GraphNode {
  item_id:   string
  node_type: enum { FILE, SYMBOL, FUNCTION, CLASS, IMPORT, TEST,
                    GIT_CHANGE, ERROR, TOOL, DECISION, MEMORY }
  metadata:  map<string, any>
}

GraphEdge {
  from_id:   string
  to_id:     string
  edge_type: enum { IMPORTS, CALLS, TESTS, CHANGES, DEPENDS_ON,
                    PRODUCES, REFERENCES, INVALIDATES }
}

ImpactAnalysis {
  affected_items:    string[]
  severity:          enum { LOW, MEDIUM, HIGH, CRITICAL }
  recovery_required: boolean
}
```


---

## 6. Cache Interfaces

*Traceability: PS §6.7, §6.8, §6.22, §10; ARCH §11.4, §11.5, §13.3, §16*

### 6.1 Provider-Neutral Cache Abstraction

```
interface CacheStore {
  lookup(request: CacheLookupRequest)           -> CacheLookupResult
  write(entry: CacheWriteRequest)               -> CacheWriteResult
  invalidate(request: CacheInvalidationRequest) -> CacheInvalidationResult
  refresh(key: string, namespace: string)       -> CacheRefreshResult
  warm(entries: CacheWarmRequest[])             -> CacheWarmResult
  inspect(key: string, namespace: string)       -> CacheEntry | null
  explain_miss(request: CacheLookupRequest)     -> CacheMissExplanation
}
```

### 6.2 Cache Lookup

```
CacheLookupRequest {
  cache_type:            enum { EXACT, SEMANTIC, TOOL_RESULT, EMBEDDING,
                                PROVIDER_NATIVE, APPLICATION, CONTEXT }
  key:                   string | null
  query_embedding:       float[] | null
  namespace:             string
  tenant_id:             string        // REQUIRED; isolation
  model_id:              string
  provider_id:           string
  security_context:      SecurityContext
  freshness_requirement: FreshnessRequirements | null
  similarity_threshold:  float | null
}

CacheLookupResult {
  hit:               boolean
  hit_type:          enum { EXACT, SEMANTIC, NONE }   // the match method, not the cache type (see the note below §6.5)
  entry:             CacheEntry | null
  similarity_score:  float | null
  freshness_valid:   boolean
  auth_check_passed: boolean
  miss_reason:       CacheMissReason | null
  latency_ms:        integer
}

CacheMissReason {
  reason:      enum { NOT_FOUND, EXPIRED, STALE, AUTH_FAILED, POLICY_PROHIBITED,
                      SIMILARITY_BELOW_THRESHOLD, MUTABLE_DATA, PROVIDER_UNAVAILABLE }
  explanation: string
}
```

### 6.3 Cache Entry

```
CacheEntry {
  key:                     string
  namespace:               string
  tenant_id:               string
  organization_id:         string
  version:                 string
  content:                 any
  content_type:            string
  token_count:             integer
  security_classification: SecurityClassification

  ttl_seconds:       integer
  created_at:        ISO8601 string
  expires_at:        ISO8601 string
  last_accessed_at:  ISO8601 string
  access_count:      integer
  reuse_probability: float
  write_cost:        float
  read_cost:         float

  freshness_score:  float
  source_version:   string | null
  source_commit:    string | null
  source_branch:    string | null
  data_timestamp:   ISO8601 string | null

  dependency_refs: string[]    // CL-003: invalidation triggers
  model_id:        string
  provider_id:     string
}
```

### 6.4 Cache Write / Invalidation

```
CacheWriteRequest {
  cache_type:      enum { EXACT, SEMANTIC, TOOL_RESULT, EMBEDDING, APPLICATION, CONTEXT }   // PROVIDER_NATIVE is deliberately absent (§6.5); APPLICATION added Stage 4 continuation 8
  key:             string
  namespace:       string
  tenant_id:       string
  entry:           CacheEntry
  idempotency_key: string
  write_policy:    enum { IF_ABSENT, ALWAYS, IF_FRESHER }
}

CacheInvalidationRequest {
  keys:      string[] | null
  namespace: string
  tenant_id: string
  pattern:   string | null
  reason:    enum { EXPLICIT, STALENESS, PERMISSION_CHANGE,
                    DEPENDENCY_CHANGE, BRANCH_CHANGE, POLICY_CHANGE,
                    TRUST_CHANGE }   // TRUST_CHANGE: a source tool or content was quarantined or flagged; derived entries are invalidated by provenance, not left to expire (SCN-CMP-092)
  cascade:   boolean    // Invalidate dependents via CL-003
}
```

### 6.5 Cache Safety Requirements

| Data Category | Cache Policy |
|---|---|
| Mutable data (live DB results) | Cache only with explicit freshness policy; TTL required |
| Permission-sensitive data | Cache key must include permission context hash |
| Tenant-specific data | Cache namespace must be tenant-scoped; no cross-tenant lookup |
| Branch-specific coding context | Cache key must include branch and commit |
| Provider-native cache | Provider adapter manages; core treats as opaque |
| PII-containing data | Cache prohibited unless explicitly permitted by tenant policy |
| Security instructions | Never serve from cache without auth check |

> **Cache-type enumerations reconciled (Stage 4 continuation 8, `CACHESTRAT-03`; Architect decision DP-5, derived where marked).** The seven cache types of §6.2 are the canonical set. (1) **Write enumeration (§6.4):** `APPLICATION` is added. `architecture.md` §16.1 lists application caching as an EAIOC strategy attempted by the same net-value comparison as the others and `cache-strategy.md` CACHE-006 states its contract as `CacheStore.lookup/write` with `cache_type: APPLICATION`, so omitting it from the write enum was a defect; widening an enum accepted by `write` breaks no producer. `PROVIDER_NATIVE` stays out of the write enum: this section's own row says the provider adapter manages it and core treats it as opaque, so core never writes it (stated). (2) **`hit_type`:** it names how the entry matched, not what kind of cache it came from: `EXACT` for a key match (`CacheLookupRequest.key`), `SEMANTIC` for a similarity match (`query_embedding` with `similarity_score`), `NONE` for a miss. It is therefore defined for all seven types, which closes the five "not stated" cells (derived from the request and result fields). (3) **Staleness (§42.11):** every cache hit of every type passes SRP (`EC-098` item 1, "regardless of cache type"), so `StaleRejectionReason.cache_type` lists all seven types plus `RESUME_ITEM` and `SUBAGENT_RESULT` (stated by `EC-098`). `RESUME_ITEM` and `SUBAGENT_RESULT` are staleness subjects, not cache types, and need no `CacheType` mapping. (4) **`conventions.md` §9.2** lists four rows; the other three types' TTL, authorization and freshness values are those of `cache-strategy.md` CACHE-004, CACHE-006 and CACHE-007, which that document labels as its own proposed extension for `APPLICATION`; no type is exempt from the tenant, authorization, freshness and policy checks (`EC-098`, `EC-125`, root rule 4). No interface other than the two enums above changed.

---

## 7. LLM Provider Interface

*Traceability: PS §13, §17; ARCH §25; OBJ-013*

### 7.1 LLMProvider Interface

```
interface LLMProvider {
  provider_id:     string
  adapter_version: string

  get_capability_profile(model_id: string) -> ModelProfile

  invoke(request: LLMInvocationRequest)          -> LLMInvocationResult
  invoke_streaming(request: LLMInvocationRequest) -> AsyncStream<LLMStreamChunk>
  invoke_batch(requests: LLMInvocationRequest[])  -> AsyncJob<LLMBatchResult>

  embed(request: EmbeddingRequest) -> EmbeddingResult
  health_check()                   -> ProviderHealthStatus
  get_availability()               -> ProviderAvailability
}
```

### 7.2 LLM Invocation

```
LLMInvocationRequest {
  schema_version:     string
  request_id:         string
  idempotency_key:    string
  model_id:           string
  provider_id:        string
  tenant_id:          string

  messages:           LLMMessage[]
  system_prompt:      string | null
  prompt_cache_policy: PromptCachePolicy | null

  max_output_tokens:  integer | null
  output_schema:      JSONSchema | null
  stop_sequences:     string[] | null

  reasoning_config:   ReasoningConfig | null

  tools:              ToolDefinition[] | null
  tool_choice:        enum { AUTO, REQUIRED, NONE } | string | null

  timeout_ms:         integer
  cancellation_token: string | null
  retry_policy:       RetryPolicy

  cost_tracking_id:   string
  provider_hints:     map<string, any>    // Opaque; adapter-specific
}

LLMMessage {
  role:        enum { SYSTEM, USER, ASSISTANT, TOOL }
  content:     string | ContentBlock[]
  tool_call_id: string | null
  tool_calls:   LLMToolCall[] | null
}

ContentBlock {
  type:          enum { TEXT, IMAGE, DOCUMENT }
  content:       any
  cache_control: CacheControl | null   // Provider abstracted
}

CacheControl {
  type: enum { EPHEMERAL, PERSISTENT }
}

PromptCachePolicy {
  enable_cache:      boolean
  stable_prefix_end: integer | null
  provider_hints:    map<string, any>
}

ReasoningConfig {
  budget_level: enum { LOW, MEDIUM, HIGH, MAX }
  // Adapter translates to provider-specific parameters
}

LLMInvocationResult {
  request_id:    string
  provider_id:   string
  model_id:      string
  model_version: string | null
  content:       string | ContentBlock[]
  tool_calls:    LLMToolCall[] | null
  finish_reason: enum { STOP, MAX_TOKENS, TOOL_CALLS, CONTENT_FILTER, ERROR }

  usage: LLMUsage

  latency_ms:             integer
  time_to_first_token_ms: integer | null

  cache_read_tokens:  integer | null
  cache_write_tokens: integer | null
  cache_hit:          boolean

  estimated_cost:  float
  currency:        string
  pricing_version: string
}

LLMUsage {
  input_tokens:        integer
  output_tokens:       integer
  cached_input_tokens: integer | null
  reasoning_tokens:    integer | null
  total_tokens:        integer
}

LLMToolCall {
  tool_call_id: string
  tool_name:    string
  arguments:    map<string, any>
}
```

---

## 8. Model Profile Interface

*Traceability: PS §18; ARCH §25; OBJ-008, OBJ-013*

### 8.1 ModelProfile Schema

```
ModelProfile {
  schema_version: string
  profile_id:     string
  model_id:       string        // e.g., "claude-sonnet-4-5"
  display_name:   string
  provider_id:    string        // e.g., "anthropic"
  model_family:   string

  context_limit_tokens: integer
  output_limit_tokens:  integer
  min_cacheable_tokens: integer | null

  input_price_per_1k:        float
  output_price_per_1k:       float
  cached_input_price_per_1k: float | null
  cache_write_price_per_1k:  float | null
  reasoning_price_per_1k:    float | null
  batch_input_discount:      float | null

  supports_tool_calling:       boolean
  supports_structured_output:  boolean
  supports_streaming:          boolean
  supports_batch:              boolean
  supports_reasoning_controls: boolean
  supports_embeddings:         boolean
  supports_vision:             boolean
  supports_prefix_caching:     boolean

  cache_ttl_seconds:       integer | null
  cache_semantics:         string | null
  known_cache_constraints: string[]

  typical_latency_p50_ms: integer | null
  typical_latency_p99_ms: integer | null
  typical_ttft_ms:        integer | null

  data_residency_regions:    string[]
  compliance_certifications: string[]
  is_enterprise_available:   boolean

  capability_tags: string[]    // e.g., ["long-context", "code", "reasoning"]

  version:          string
  effective_date:   ISO8601 string
  deprecation_date: ISO8601 string | null
}
```

### 8.2 Model Profile Registry Interface

```
interface ModelProfileRegistry {
  get_profile(model_id: string, provider_id: string) -> ModelProfile | null
  list_profiles(filters: ProfileFilters)             -> ModelProfile[]
  update_profile(profile: ModelProfile)              -> void
  get_profile_history(model_id: string)              -> ModelProfile[]
}

ProfileFilters {
  providers:            string[] | null
  min_context_window:   integer | null
  supports_tools:       boolean | null
  supports_batch:       boolean | null
  max_input_price:      float | null
  compliance_required:  string[] | null
  data_residency:       string[] | null
  capability_tags:      string[] | null
}
```


---

## 9. Model Routing Interface

*Traceability: PS §6.1, §6.23; ARCH §10.1, §13.4, §19.1; OBJ-008*

### 9.1 ModelRoutingRequest

```
ModelRoutingRequest {
  schema_version:       string
  request_id:           string
  tenant_id:            string

  task_complexity:      TaskComplexityResult
  quality_requirement:  QualityRequirements
  latency_requirement:  LatencyRequirements
  budget_constraint:    BudgetConstraints | null
  context_token_count:  integer
  tool_requirements:    ToolRequirements | null
  reasoning_requirement: ReasoningRequirement | null

  historical_quality:   map<string, float> | null   // model_id -> quality_score
  historical_cost:      map<string, float> | null   // model_id -> cost_per_request

  model_policy:          ModelPolicy
  provider_availability: map<string, ProviderAvailability>
}

TaskComplexityResult {
  complexity_class:             enum { LOW, MEDIUM, HIGH }
  intent:                       string
  input_size_tokens:            integer
  entity_count:                 integer
  tool_count_required:          integer
  retrieval_depth:              enum { SHALLOW, MEDIUM, DEEP }
  reasoning_required:           boolean
  confidence_requirement:       float
  recommended_model_tier:       string
  recommended_context_budget:   integer
  recommended_reasoning_budget: enum { LOW, MEDIUM, HIGH }
  recommended_output_budget:    integer
}

ModelPolicy {
  allowed_models:          string[] | null
  denied_models:           string[] | null
  allowed_providers:       string[] | null
  denied_providers:        string[] | null
  default_model_id:        string
  cascade_enabled:         boolean
  max_model_cost_per_1k:   float | null
  compliance_requirements: string[]
  data_residency:          string[] | null
}
```

### 9.2 ModelRoutingResult

```
ModelRoutingResult {
  selected_model_id:     string
  selected_provider_id:  string
  fallback_models:       FallbackModel[]
  routing_confidence:    float

  estimated_cost:         float
  estimated_latency_ms:   integer
  expected_quality_score: float

  routing_rationale:    RoutingRationale
  marginal_model_value: float         // AR-001: expected quality gain / additional cost
  cascade_plan:         CascadePlan | null

  routing_decision_id: string
  policy_version:      string
  signals_used:        map<string, any>
}

FallbackModel {
  model_id:        string
  provider_id:     string
  fallback_trigger: enum { QUALITY_FAILURE, AVAILABILITY_FAILURE,
                           ESCALATION_REQUIRED, COST_CONSTRAINT }
  priority:        integer
}

CascadePlan {
  first_tier_model:   string
  escalation_trigger: CascadeEscalationTrigger
  second_tier_model:  string
  max_escalations:    integer
}

CascadeEscalationTrigger {
  min_confidence_required: float
  schema_must_pass:        boolean
  validation_must_pass:    boolean
  custom_conditions:       string[]
}
```

---

## 10. Tool Interfaces

*Traceability: PS §6.21, §6.22; ARCH §17 (TE-001–007); OBJ-006*

### 10.1 ToolDefinition

```
ToolDefinition {
  tool_id:               string
  tool_name:             string
  version:               string
  description:           string
  input_schema:          JSONSchema
  output_schema:         JSONSchema
  authorization_required: boolean
  authorization_scopes:  string[]
  is_deterministic:      boolean
  supports_caching:      boolean
  estimated_latency_ms:  integer
  estimated_cost:        float | null
  side_effects:          boolean
  idempotent:            boolean
  capability_tags:       string[]
}
```

### 10.2 Tool Discovery Interface

```
interface ToolRegistry {
  discover_tools(request: ToolDiscoveryRequest)                     -> ToolDiscoveryResult
  get_tool(tool_id: string, version: string | null)                 -> ToolDefinition | null
  select_relevant(task_context: TaskContext, budget: ToolBudget)    -> ToolDefinition[]
  minimize_schema(tool: ToolDefinition, task_context: TaskContext)  -> ToolDefinition
  load_dynamic(tool_id: string, task_context: TaskContext)          -> ToolDefinition
}

ToolDiscoveryRequest {
  tenant_id:             string
  task_intent:           string
  capability_tags:       string[]
  max_tools:             integer
  authorization_context: AuthorizationContext
}
```

### 10.3 Tool Invocation Interface

```
interface ToolExecutor {
  invoke(request: ToolInvocationRequest)              -> ToolInvocationResult
  invoke_parallel(requests: ToolInvocationRequest[])  -> ToolInvocationResult[]
  estimate_invocation(request: ToolInvocationRequest) -> ToolInvocationEstimate
}

ToolInvocationRequest {
  schema_version:       string
  tool_call_id:         string         // Idempotency key
  tool_id:              string
  version:              string
  arguments:            map<string, any>
  authorization_context: AuthorizationContext
  timeout_ms:           integer
  retry_policy:         RetryPolicy
  idempotency_key:      string
  cache_policy:         ToolCachePolicy | null
  filter_policy:        ToolResultFilterPolicy | null   // type not defined in this document; see the note after this block (Stage 4)
  request_id:           string
  span_id:              string
  tenant_id:            string
}

ToolInvocationResult {
  tool_call_id:   string
  tool_id:        string
  success:        boolean
  result:         any
  filtered_result: any | null
  raw_tokens:     integer
  filtered_tokens: integer | null
  cache_hit:      boolean
  latency_ms:     integer
  estimated_cost: float
  error:          ToolError | null
  audit_fields:   map<string, any>    // Always preserved; never filtered
}

ToolInvocationEstimate {
  expected_information_gain: float
  expected_cost:             float
  expected_latency_ms:       integer
  roi:                       float    // gain / (cost + latency_cost)
  recommendation:            enum { EXECUTE, SKIP, DEFER }
  skip_reason:               string | null
}
```

> **Undefined referenced types — contract requirements established by existing sources (Stage 4, 2026-12-21; gap `ARCH38-TOOLFILTER-TYPE`).** `ToolCachePolicy` and `ToolResultFilterPolicy` are referenced by `ToolInvocationRequest` but have no definition anywhere in the corpus. This note records only what other sources already require of them; it defines no field, and the schemas stay undefined until a decision is taken.
>
> - `ToolResultFilterPolicy` must be able to express, per tool, the fields to retain: those required for task completion, relevant records and errors, evidence and provenance, and authorization/audit fields (`conventions.md` §11.3; `SEC-006`). The required-fields list is defined per tool **before** filtering runs (`conventions.md` §13, `SEC-006` row). Authorization, validation and audit fields can never be removed, and `ToolInvocationResult.audit_fields` is always preserved (§10.3 above).
> - `ToolCachePolicy` must be able to express, per tool: a per-tool TTL (no universal default; `conventions.md` §9.2, `cache-strategy.md` `CACHE-003`); a write policy (`IF_ABSENT` or `ALWAYS`); that only `idempotent: true`, side-effect-free calls are cacheable; and that a tool returning regulated data may be marked non-cacheable by policy.
>
> Whether either type is a standalone schema or part of the per-tool registration record is not stated by any source. Decision (consolidated, not yet taken): see `requirements-traceability.md`, Configuration requirement to interface-home map.

---

## 11. Agent Interface

*Traceability: PS §4, §6.20; ARCH §18 (AL-001–006); OBJ-010*

### 11.1 Agent Registration

```
AgentRegistration {
  agent_id:         string
  agent_type:       enum { GENERIC, CODING, MULTI_AGENT, RAG, TOOL_ENABLED }
  framework:        string
  framework_version: string | null
  capabilities:     AgentCapabilities
  tenant_id:        string
  registered_at:    ISO8601 string
}

AgentCapabilities {
  supports_tool_calling:   boolean
  supports_sub_agents:     boolean
  supports_checkpointing:  boolean
  supports_early_exit:     boolean
  supports_streaming:      boolean
  max_iterations:          integer | null
}
```

### 11.2 Agent Task Interface

```
AgentTaskSubmission {
  task_id:            string
  agent_id:           string
  parent_task_id:     string | null
  objective:          string
  initial_context:    ControlPlaneRequest
  max_iterations:     integer
  iteration_budget:   BudgetConstraints
  quality_threshold:  float
  early_exit_enabled: boolean
}

AgentIterationReport {
  task_id:                  string
  agent_id:                 string
  iteration:                integer
  objective:                string
  state:                    AgentState
  progress:                 AgentProgress
  tools_called:             ToolInvocationResult[]
  tokens_consumed:          LLMUsage
  cost_this_iteration:      float
  cumulative_cost:          float
  information_gained:       float
  state_change:             float
  failures_this_iteration:  AgentFailure[]
  next_action:              AgentNextAction
}

AgentState {
  status:               enum { RUNNING, PAUSED, WAITING_FOR_TOOL, COMPLETED, FAILED }
  current_objective:    string
  completed_actions:    string[]
  pending_actions:      string[]
  unresolved_questions: string[]
  key_decisions:        string[]
  checkpointed_at:      ISO8601 string | null
}

AgentProgress {
  objective_completion_pct: float
  steps_planned:       integer
  steps_executed:      integer
  steps_skipped:       integer
  early_exit_eligible: boolean
  early_exit_reason:   string | null
}

AgentNextAction {
  action_type:         enum { CONTINUE, STOP, ESCALATE, CHECKPOINT, SPAWN_SUBAGENT }
  reason:              string
  expected_value:      float
  stop_recommendation: boolean
}
```

### 11.3 Agent Early Exit Interface

```
interface AgentEarlyExitEvaluator {
  should_stop(report: AgentIterationReport, policy: EarlyExitPolicy) -> EarlyExitDecision
}

EarlyExitPolicy {
  min_quality_threshold:      float
  max_iterations:             integer
  min_information_gain:       float
  min_state_change:           float
  max_no_progress_iterations: integer
  max_cost:                   float | null
}

EarlyExitDecision {
  stop:                boolean
  reason:              enum { OBJECTIVE_SATISFIED, QUALITY_THRESHOLD_MET, NO_PROGRESS,
                              MAX_ITERATIONS, BUDGET_EXHAUSTED, LOOP_DETECTED, POLICY_REQUIRED }
  tokens_saved:        integer
  tool_calls_avoided:  integer
  model_calls_avoided: integer
  explanation:         string
}
```


---

## 12. Sub-Agent Interface

*Traceability: PS §4D; ARCH §18.3–18.5 (AL-003–AL-005)*

### 12.1 Sub-Agent Spawn Interface

```
SubAgentSpawnRequest {
  schema_version:      string
  spawn_id:            string          // Idempotency key
  parent_task_id:      string
  parent_agent_id:     string
  tenant_id:           string

  delegated_objective: string
  delegated_context:   SubAgentContextHandoff
  max_iterations:      integer
  quality_requirement: QualityRequirements
  latency_requirement: LatencyRequirements
  budget:              BudgetConstraints

  expected_value:  float    // AL-003: estimated value
  expected_cost:   float
  spawn_decision:  SubAgentSpawnDecision
}

SubAgentSpawnDecision {
  spawn:                  boolean
  reason:                 string
  value_estimate:         float
  cost_estimate:          float
  value_to_cost_ratio:    float
  alternatives_considered: string[]
}

SubAgentContextHandoff {
  objective:                 string
  key_findings:              string[]
  evidence:                  ContextItem[]
  files_and_symbols:         string[]
  confidence:                float
  decisions_made:            string[]
  unresolved_questions:      string[]
  recommended_next_actions:  string[]
  context_token_count:       integer
  full_transcript_excluded:  boolean    // Must be true; AL-005: no full replay
}
```

### 12.2 Sub-Agent Result Handoff

```
SubAgentResultHandoff {
  spawn_id:       string
  child_agent_id: string
  parent_task_id: string
  status:         enum { SUCCESS, PARTIAL, FAILED, CANCELLED }

  findings:             SubAgentFinding[]
  unresolved_questions: string[]
  recommended_actions:  string[]
  confidence:           float

  parent_cost:             float
  child_cost:              float
  duplicated_context_cost: float
  aggregation_cost:        float
  coordination_latency_ms: integer
  total_cost:              float
  roi:                     float

  child_tokens_consumed:  LLMUsage
  context_tokens_sent:    integer
  result_tokens_returned: integer
}

SubAgentFinding {
  finding_id:  string
  type:        enum { FACT, DECISION, CODE_CHANGE, ERROR, RECOMMENDATION }
  content:     string
  evidence_refs: string[]
  confidence:  float
  locations:   CodeLocation[] | null
}

CodeLocation {
  file:       string
  line_start: integer | null
  line_end:   integer | null
  symbol:     string | null
}
```

### 12.3 Sub-Agent Aggregation Interface

```
interface SubAgentAggregator {
  aggregate(results: SubAgentResultHandoff[]) -> AggregatedResult
  compress_for_parent(result: AggregatedResult, budget: integer) -> CompressedAgentResult
}

AggregatedResult {
  aggregation_id: string
  child_results:  SubAgentResultHandoff[]
  combined_findings: SubAgentFinding[]
  conflicts:      FindingConflict[]
  total_cost:     float
  aggregation_cost: float
  total_latency_ms: integer
}

FindingConflict {
  finding_a_id: string
  finding_b_id: string
  conflict_type: string
  resolution:   string | null
}
```

---

## 13. Developer / Coding Agent Interface

*Traceability: PS §4C, DA-001–DA-025; ARCH §9, §22; OBJ-001–014*

### 13.1 Developer Agent Request Extension

```
DeveloperAgentRequest extends ControlPlaneRequest {
  // request_type = DEVELOPER_CODING

  repository_context: RepositoryContext
  coding_task_type:   enum { IMPLEMENT, DEBUG, REFACTOR, EXPLAIN, TEST,
                             REVIEW, FIX_ERROR, PATCH, SEARCH }

  git_context:     GitContext | null
  compiler_output: CompilerOutput | null
  test_output:     TestOutput | null
  terminal_output: TerminalOutput | null
  build_output:    BuildOutput | null
  issue_context:   IssueContext | null
}

RepositoryContext {
  repository_id:   string
  repository_uri:  string | null
  branch:          string
  commit:          string | null
  language:        string[]
  build_system:    string | null
  test_framework:  string | null

  selected_files:   FileContext[]
  repository_map:   RepositoryMap | null
  selected_symbols: SymbolContext[]
  dependencies:     DependencyContext | null
}

FileContext {
  file_path:      string
  content_type:   enum { FULL, PARTIAL, SIGNATURE_ONLY, METADATA_ONLY }
  content:        string
  token_count:    integer
  relevance_score: float
  last_modified:  ISO8601 string | null
  commit:         string | null
  is_modified:    boolean
}

RepositoryMap {
  repository_id: string
  branch:        string
  commit:        string
  structure:     map<string, any>    // Compact tree; DA-003
  cached_at:     ISO8601 string
  cache_key:     string
}

SymbolContext {
  symbol_id:    string
  symbol_type:  enum { FUNCTION, CLASS, METHOD, INTERFACE, TYPE,
                       IMPORT, VARIABLE, CONSTANT }
  name:         string
  file_path:    string
  line_start:   integer
  line_end:     integer
  signature:    string
  body:         string | null    // null = signature-only mode
  callers:      string[]
  callees:      string[]
  dependencies: string[]
  token_count:  integer
}

GitContext {
  diff:           GitDiff | null
  changed_files:  string[]
  change_summary: string | null
  commit_message: string | null
  pr_description: string | null
}

GitDiff {
  raw_diff:             string | null
  optimized_diff:       string            // DA-004: selective exposure
  changed_symbols:      string[]
  token_count_raw:      integer
  token_count_optimized: integer
}

CompilerOutput {
  raw_output:       string | null
  extracted_errors: CompilerError[]    // DA-006: actionable failures only
  token_count_raw:  integer
  token_count_extracted: integer
}

CompilerError {
  error_code:      string | null
  message:         string
  file_path:       string | null
  line_number:     integer | null
  column:          integer | null
  stack_trace:     string | null
  expected_value:  string | null
  actual_value:    string | null
  relevant_context: string | null    // DA-012: error-driven retrieval
}

TestOutput {
  raw_output:   string | null
  test_summary: TestSummary
  failed_tests: TestFailure[]
  token_count_raw:      integer
  token_count_extracted: integer
}

TestSummary {
  total:   integer
  passed:  integer
  failed:  integer
  skipped: integer
}

TestFailure {
  test_name:       string
  file_path:       string | null
  line_number:     integer | null
  failure_message: string
  stack_trace:     string | null
}
```

### 13.2 Developer Agent Context Budget Priorities

| Section | Priority | Notes |
|---|---|---|
| `SYSTEM` | 1 (highest) | Security instructions; never pruned |
| `DEVELOPER_INSTRUCTIONS` | 2 | Coding-agent system prompt |
| `COMPILER_ERRORS` | 3 | DA-006: actionable failures |
| `SYMBOL_CONTEXT` | 4 | DA-002: relevant symbols |
| `GIT_DIFF` | 5 | DA-004: relevant changes |
| `FILE_CONTENT` | 6 | DA-016: lazy-loaded files |
| `CONVERSATION` | 7 | Pruned history |
| `REPOSITORY_MAP` | 8 | DA-003: compact map |
| `TERMINAL_OUTPUT` | 9 | DA-005: filtered output |
| `MCP_TOOLS` | 10 | DA-008: minimized schemas |
| `MEMORY` | 11 | DA-010: relevant memory |
| `TEST_OUTPUT` | 12 | Relevant failures only |
| `AGENT_STATE` | 13 | DA-018: active plan only |

### 13.3 Coding Agent Loop Controller

```
interface CodingAgentLoopController {
  track_iteration(report: AgentIterationReport) -> LoopDecision
}

LoopDecision {
  continue_loop:          boolean
  reason:                 enum { TASK_COMPLETE, QUALITY_ACHIEVED, NO_PROGRESS,
                                 BUDGET_EXHAUSTED, MAX_ITERATIONS, LOOP_DETECTED }
  cumulative_cost:        float
  cumulative_tokens:      LLMUsage
  information_gain_trend: float    // DA-014: trend over last N iterations
  recommendation:         string
  tokens_saved_by_exit:   integer
}
```

---

## 14. MCP / Tool Ecosystem Interface

*Traceability: PS §4 Integration Mode 3, DA-007, DA-008; ARCH §17.3*

```
interface MCPAdapter {
  discover_servers(config: MCPDiscoveryConfig)                         -> MCPServer[]
  get_server_capabilities(server_id: string)                           -> MCPServerCapabilities
  discover_tools(server_id: string, filter: MCPToolFilter)             -> ToolDefinition[]
  discover_resources(server_id: string, filter: MCPResourceFilter)     -> MCPResource[]
  invoke_tool(server_id: string, request: ToolInvocationRequest)       -> ToolInvocationResult
  apply_security_policy(server_id: string, policy: MCPSecurityPolicy)  -> void
}

MCPServer {
  server_id:        string
  server_name:      string
  protocol_version: string
  transport:        enum { STDIO, HTTP, WEBSOCKET }
  security_policy:  MCPSecurityPolicy
}

MCPToolFilter {
  task_context:          TaskContext
  max_tools:             integer
  max_schema_tokens:     integer       // DA-008: schema budget
  required_capabilities: string[]
}

MCPSecurityPolicy {
  allowed_operations: string[]
  denied_operations:  string[]
  require_authorization: boolean
  audit_all_calls:    boolean
}
```

> **IMPORTANT:** The core optimizer must never import or depend on a specific MCP library version. All MCP communication must go through the `MCPAdapter` interface.


---

## 15. RAG Interface

*Traceability: PS §6.9, §6.12; ARCH §11.6, §11.9; Domain C*

```
interface RAGPipeline {
  rewrite_query(scope: TenantIsolationContext, query: string, context: QueryRewriteContext)           -> RewrittenQuery
  retrieve(scope: TenantIsolationContext, request: ContextRetrievalRequest)                           -> ContextRetrievalResult
  rerank(scope: TenantIsolationContext, items: ContextItem[], query: string, budget: integer)         -> RerankResult
  select_chunks(scope: TenantIsolationContext, items: ContextItem[], policy: ChunkSelectionPolicy)    -> ContextItem[]
  assemble_context(scope: TenantIsolationContext, chunks: ContextItem[], policy: AssemblyPolicy)      -> AssembledContext
  validate_freshness(scope: TenantIsolationContext, items: ContextItem[], req: FreshnessRequirements) -> FreshnessValidationResult
  compress_context(scope: TenantIsolationContext, request: CompressionRequest)                        -> CompressionResult
}

RewrittenQuery {
  original_query:      string
  rewritten_query:     string
  semantic_equivalence: float
  rewrite_reason:      string
  tokens_saved:        integer
}

AssembledContext {
  // TENANT SCOPE (§27.3) — echoes the verified request scope
  request_id:      string        // REQUIRED
  tenant_id:       string        // REQUIRED; equals the resolved scope
  organization_id: string        // REQUIRED; equals the resolved scope
  items:                   ContextItem[]
  total_tokens:            integer
  cacheable_prefix_tokens: integer
  volatile_suffix_tokens:  integer
  provenance_map:          map<string, ContextSource>
  citation_map:            map<string, string>
}

FreshnessValidationResult {
  // TENANT SCOPE (§27.3) — echoes the verified request scope
  request_id:      string        // REQUIRED
  tenant_id:       string        // REQUIRED; equals the resolved scope
  organization_id: string        // REQUIRED; equals the resolved scope
  all_fresh:   boolean
  stale_items: FreshnessViolation[]
  action:      enum { PROCEED, WARN, REJECT, REFETCH }
}

FreshnessViolation {
  item_id:             string
  source:              ContextSource
  age_seconds:         integer
  max_allowed_seconds: integer
  action:              enum { EXCLUDE, WARN, REFETCH }
}
```

---

## 16. Memory Interface

*Traceability: PS §34 (CL-006); ARCH §15.6; DA-010*

```
interface MemoryStore {
  store(entry: MemoryEntry)                                      -> MemoryStoreResult
  retrieve(scope: TenantIsolationContext, request: MemoryRetrievalRequest) -> MemoryRetrievalResult  // scope added Stage 4 continuation 10 (DERIVED alignment, N-1); see the note after MemoryRetrievalRequest
  update(entry_id: string, updates: MemoryUpdate)                -> MemoryUpdateResult
  invalidate(request: MemoryInvalidationRequest)                 -> MemoryInvalidationResult
  compress(layer: MemoryLayer, policy: MemoryCompressionPolicy)  -> MemoryCompressionResult
  summarize(entries: MemoryEntry[], policy: SummarizationPolicy) -> MemorySummary
  expire(layer: MemoryLayer, before: ISO8601 string)             -> ExpireResult
  restore(entry_id: string)                                      -> MemoryEntry | null
}

MemoryEntry {
  entry_id:     string
  layer:        enum { TURN, TASK, SESSION, PROJECT, ORGANIZATION, HISTORICAL }
  tenant_id:    string
  organization_id: string        // REQUIRED (2026-10-26, §27.3 TS-7): a memory record without a verifiable organization identity is never eligible to enter the Context Engine; legacy records are never defaulted, inferred or restamped
  agent_id:     string | null
  session_id:   string | null
  task_id:      string | null
  content:      string
  content_type: enum { FACT, DECISION, CODE_FINDING, CONVERSATION_SUMMARY,
                       OBJECTIVE, PLAN, PREFERENCE, ERROR_PATTERN }
  tags:         string[]
  source_ids:   string[]
  created_at:   ISO8601 string
  updated_at:   ISO8601 string
  expires_at:   ISO8601 string | null
  token_count:  integer
  confidence:   float
  freshness_policy:    MemoryFreshnessPolicy
  compression_policy:  MemoryCompressionPolicy
  retention_policy:    MemoryRetentionPolicy
  invalidation_policy: MemoryInvalidationPolicy
}

MemoryRetrievalRequest {
  layer:                 enum { TURN, TASK, SESSION, PROJECT, ORGANIZATION, HISTORICAL }
  tenant_id:             string
  organization_id:       string        // REQUIRED (2026-10-26, §27.3 TS-7); must equal the explicit `scope` input
  agent_id:              string | null
  session_id:            string | null
  query:                 string
  max_tokens:            integer
  max_entries:           integer
  min_confidence:        float
  freshness_requirement: FreshnessRequirements | null
  security_context:      SecurityContext
}
```

**`retrieve` scope input (added Stage 4 continuation 10; DERIVED alignment of an internal inconsistency, finding N-1 of `docs/execution-plan.md` §19.2.9).** The human-authorized tenant-scope correction already states that `MemoryRetrievalRequest.organization_id` "must equal the explicit `scope` input" (above) and that `MemoryEntry`/`MemoryRetrievalRequest` carry the pair under §27.3 TS-7, but `retrieve` had no `scope` parameter for that sentence to refer to. `retrieve` now takes the resolved scope as its first parameter, in the same form as the other context-operation reads (§5, §15: `scope: TenantIsolationContext`, then the request). The claimed pair in the request is compared by exact equality with `scope` (§27.3 TS-2) and a mismatch follows §27.3 TS-8; a stored entry's own pair is verified against `scope` before any item is created from it (TS-7, memory-derived items). **What this does not decide:** whether the other `MemoryStore` operations (`store`, `update`, `invalidate`, `compress`, `summarize`, `expire`, `restore`) take an explicit `scope` input is not stated by any approved source and is not changed here; §27.3 TS-3's operation list names §5.2–5.8, §15 and the §42 operations and does not name §16, and that omission is left as recorded (it is the residual of N-1 and part of `SOURCE-GAP-EXECPLAN-48`/`-51`). No memory store is implemented and nothing here is evidence that isolation is enforced.

---

## 17. Quality Validation Interface

*Traceability: PS §9, §14; ARCH §20, §28; AC-003*

```
interface QualityValidator {
  validate(request: ValidationRequest)                 -> ValidationResult
  estimate_validation_cost(request: ValidationRequest) -> ValidationEstimate
}

ValidationRequest {
  schema_version:    string
  validation_id:     string
  request_id:        string
  original_content:  any
  optimized_content: any
  validators:        ValidatorSpec[]
  quality_threshold: float
  tenant_id:         string
}

ValidatorSpec {
  validator_id:   string
  validator_type: enum { SCHEMA, DETERMINISTIC_RULE, UNIT_TEST, INTEGRATION_TEST,
                         TYPE_CHECK, STATIC_ANALYSIS, CITATION_CHECK, BUSINESS_RULE,
                         SECURITY_CHECK, MODEL_BASED_EVAL, EMBEDDING_SIMILARITY }
  is_required:    boolean
  weight:         float
  config:         map<string, any>
}

ValidationResult {
  validation_id:       string
  request_id:          string
  pass:                boolean
  score:               float
  confidence:          float
  violations:          ValidationViolation[]
  evidence:            map<string, any>
  recommended_fallback: FallbackAction
  validators_run:      string[]
  latency_ms:          integer
}

ValidationViolation {
  validator_id: string
  severity:     enum { INFO, WARNING, ERROR, CRITICAL }
  message:      string
  location:     string | null
  recoverable:  boolean
}

FallbackAction {
  action:     enum { RESTORE_ORIGINAL, INCREASE_CONTEXT, INCREASE_REASONING,
                     ESCALATE_MODEL, DISABLE_OPTIMIZATION, RETRY }
  parameters: map<string, any>
}
```

> **DEPRECATED (2026-10-08, `ADR-0007`):** This local `FallbackAction` definition duplicated, and conflicted with, the one at §22.1 (different `action` enum values; no `max_cost` field) — previously recorded as `CORE-GAP-04`. `ADR-0007` selects §22.1's `FallbackAction` as the sole canonical definition. `ValidationResult.recommended_fallback` (above) now refers to the §22.1 type. This local block is retained only as historical record of the pre-correction text; it is not a second valid definition.

---

## 18. Evaluation Interface

*Traceability: PS §14; ARCH §21 (EL-001–005); AC-015, AC-017*

```
interface EvaluationFramework {
  run_baseline(request: ControlPlaneRequest)                              -> BaselineEvaluationRecord
  run_optimized(request: ControlPlaneRequest, plan: OptimizationPlan)    -> EvaluationRun
  compare(baseline: EvaluationRun, optimized: EvaluationRun)             -> EvaluationComparison
  report_regression(comparison: EvaluationComparison)                    -> RegressionReport
}

EvaluationRun {
  run_id:      string
  request_id:  string
  run_type:    enum { BASELINE, OPTIMIZED, SHADOW }
  timestamp:   ISO8601 string

  baseline_cost:      float
  optimized_cost:     float | null
  gross_savings:      float
  optimizer_overhead: float
  net_savings:        float
  net_savings_pct:    float

  quality_delta:           float
  quality_score_baseline:  float
  quality_score_optimized: float | null

  latency_delta_ms:     integer
  latency_ms_baseline:  integer
  latency_ms_optimized: integer | null

  cache_hit_rate:          float
  tokens_avoided_by_cache: integer

  task_success_baseline:   boolean
  task_success_optimized:  boolean | null

  regression_detected:   boolean
  regression_dimensions: string[]
}

EvaluationComparison {
  comparison_id:      string
  baseline_run_id:    string
  optimized_run_id:   string
  net_savings:        float
  quality_delta:      float
  latency_delta_ms:   integer
  task_success_delta: float
  recommendation:     enum { APPROVE, REJECT, INVESTIGATE }
  rejection_reasons:  string[]
  evidence:           EvaluationEvidence | null   // PROPOSED, additive (Stage 4 continuation 6, `EVAL-ALGO-CONTRACT`); null for a comparison with no statistical treatment
}

// PROPOSED. Carries what eval.md §15, §18-§20, §27-§28 and §32 require a comparison to report and the schema above cannot hold.
// No numeric default is implied by any field; eval.md owns the methodology.
EvaluationEvidence {
  design:                enum { PAIRED, UNPAIRED }          // eval.md §18
  sample_pairs:          integer | null                     // paired samples, or samples per arm when UNPAIRED
  confidence_level:      float | null                       // eval.md §19 (a PROPOSED DEFAULT, not a source value)
  net_savings_pct_ci:    ConfidenceInterval | null
  quality_delta_ci:      ConfidenceInterval | null
  statistically_significant: boolean | null                 // eval.md §20, kept separate from the next field
  practically_significant:   boolean | null
  confounders:           string[]                           // eval.md §15: identified, never absorbed into the delta
  evaluator_calibration: enum { CALIBRATED, UNCALIBRATED, NOT_APPLICABLE }   // eval.md §27-§28, algorithm D
  evidence_label:        enum { OBSERVED, ESTIMATED, INFERRED, SIMULATED, BENCHMARK_DERIVED,
                                PRODUCTION_DERIVED, VERIFIED, UNVERIFIED }   // eval.md §32
}

ConfidenceInterval {
  lower: float
  upper: float
}

// Added by execution-plan v1.0.11 / DB-3 (operator decision D-B): the baseline-only result of run_baseline().
// Carries identity and baseline-side fields only. It is not an EvaluationRun (see the P0 realization notes below).
BaselineEvaluationRecord {
  run_id:              string          // identifies each execution (§26.1)
  request_id:          string
  tenant_id:           string          // CONV §13.2
  run_type:            enum { BASELINE, OPTIMIZED, SHADOW }   // the existing EvaluationRun semantic (§18); always BASELINE for a BaselineEvaluationRecord
  timestamp:           ISO8601 string
  schema_version:      string          // CONV §4.3, MAJOR.MINOR.PATCH; initial value "1.0.0" (human contract decision, see the §24 note)
  currency:            string
  source_entry_id:     string          // entry_id of the exactly-one matching ledger entry, which satisfied verified = true, from which the measurement was constructed (§28.1)

  baseline_cost:       float           // <- CostLedgerEntry.baseline_cost (operator-declared mapping)
  latency_ms_baseline: integer         // <- CostLedgerEntry.performance.e2e_latency_ms (operator-declared mapping)
}
```

> **P0 realization notes** *(2026-09-24; explicit human-operator decisions HQ-1 to HQ-6 recorded in `execution-plan.md` v1.0.8 §18.14.6).* The contract text above is **unchanged**. These notes record how P0 realizes it and which gaps remain open. *[v1.0.11: superseded in part — the `run_baseline()` return type and the new `BaselineEvaluationRecord` schema change the contract text above; see the v1.0.11 notes below.]*
> - **Forward contract (HQ-3, HQ-4).** P0 has no optimization stage. `run_optimized()` and `compare()` remain part of this contract but are deferred: the P0 baseline path does not operationally exercise them, and no stub or invented runtime behavior stands in for them. They become active when a later capability provides an optimized execution path and both BASELINE and OPTIMIZED runs exist. `report_regression()` is deferred; `RegressionReport` remains undefined (`SOURCE-GAP-EVAL-01`, `eval.md` §43).
> - **Measurement sources (HQ-1).** *[v1.0.11: the statement below that no field mapping and no retrieval contract exist is superseded — see the v1.0.11 notes below.]* A baseline field may be populated from an existing authoritative measurement only where this corpus defines **both** an explicit field mapping to that `EvaluationRun` field **and** a request-to-measurement retrieval contract. Neither exists today: no mapping from `CostLedgerEntry` (INTF-047, §28.1) or from the Observability contracts (INTF-031–034) to any `EvaluationRun` field is defined, and a same-looking field name is not a mapping. Recorded as `SOURCE-GAP-EXECPLAN-07`.
> - **BASELINE-only runs (HQ-2).** *[v1.0.11: superseded in part — HQ-2's closing clause is revised; see the v1.0.11 notes below.]* Only the four `*_optimized` fields are nullable. No value is defined for a BASELINE-only run of the non-nullable comparison-dependent fields (`gross_savings`, `optimizer_overhead`, `net_savings`, `net_savings_pct`, `quality_delta`, `latency_delta_ms`, `regression_detected`, `regression_dimensions`), nor — while `SOURCE-GAP-EXECPLAN-07` is open — of the non-nullable baseline measurement fields. `EvaluationRun` has no `verified` representation, so §28.1's DB-1/HD-4 placeholder policy does not apply to it. No zero, placeholder, or sentinel may represent an unavailable value. Recorded as `SOURCE-GAP-EXECPLAN-08`.
> - **Ownership (HQ-5).** `EvaluationRun` and `EvaluationComparison` are evaluation-owned schemas (`control_plane/evaluation/`, matching `conventions.md` §2.1's `evaluation/  # ARCH §32; INTF §18` entry). This is a narrow clarification, not a change to §2.1's layout for any other schema.
> - **Idempotency (HQ-6).** `run_baseline()` is not idempotent by `request_id` — see §26.1.

> **P0 realization notes — v1.0.11 correction** *(2026-09-25; execution-plan v1.0.11, promotion label DB-3; the operator decisions D-A to D-D of `REM-P0.2.B-01` — `control_plane/evaluation/EvaluationMeasurementReconciliation.md`, commit `e4cf1f5` — and the operator's decisions of 2026-09-25).* These notes promote those decisions into the contract. Where the v1.0.8 notes above say a mapping or retrieval contract "does not exist", or that the contract text is unchanged, they describe the position before this correction. Nothing below states or implies that a live Path A measurement exists.
> - **Baseline-only result (D-B; revises HQ-2's closing clause "INTF-030 is not modified for P0 convenience").** `run_baseline()` returns a `BaselineEvaluationRecord`, defined above, not an `EvaluationRun`. `EvaluationRun` keeps its schema and comparison semantics, including the `run_type` value `BASELINE`; at P0 nothing produces an `EvaluationRun`. The rest of HQ-2 stands: no `verified` field on `EvaluationRun`, no nullability change, and no zero, placeholder or sentinel value; the ledger's DB-1/HD-4 placeholder policy is applied to neither record. Changing `run_baseline()`'s return type is a type change; §24.1 lists type changes among the MAJOR changes for schemas, and whether that classification applies to an operation's return type is an inference by analogy, not a documented rule (see the §24 note); the document Version is unchanged (1.2.0).
> - **Field provenance (operator decisions of 2026-09-25; execution-plan §18.14.8).** *Operator-declared mappings (human decisions, not source-derived):* `baseline_cost` <- `CostLedgerEntry.baseline_cost` (§28.1, retained COST-group field); `latency_ms_baseline` <- `CostLedgerEntry.performance.e2e_latency_ms` (§28.1). A mapping states where a value comes from; it does not declare two fields equivalent, and §28.1's rule that no retained field is an alias of a §27.1 field is unchanged. *Human contract decisions dated 2026-09-25 (not source-derived; the sources establish only the versioning rules and the `1.0.x` compatibility floor, §1.3, §24, `conventions.md` §4.3):* the record's initial `schema_version` is `1.0.0`; the source-entry field is named `source_entry_id` and typed `string`, and identifies the `CostLedgerEntry` (by its `entry_id`, §28.1) from which the measurement was constructed; the record carries `run_type`, using the existing `EvaluationRun` semantic (`BASELINE`, `OPTIMIZED`, `SHADOW`, §18) with the value `BASELINE` for every `BaselineEvaluationRecord` (the design note `EvaluationMeasurementReconciliation.md` §3, line 78, already lists `run_type` among the identity fields of the baseline record). *Fields whose names and types come from existing sources:* `run_id`, `request_id`, `run_type`, `timestamp`, `baseline_cost` and `latency_ms_baseline` from `EvaluationRun` (§18); `tenant_id`, `schema_version` and `currency` from `conventions.md` §5.1, §4.3 and §3.6 and §28.1. *Derived consequences:* `currency` is the source entry's `currency` (the copied `baseline_cost` is a monetary amount denominated in it: CONV §3.6, §5.2; §28.1); `tenant_id` and `request_id` are those of the `ControlPlaneRequest` and equal the source entry's, because the entry is retrieved by exactly that pair (rule below; CONV §4.4, §5.1); `run_id` and `timestamp` belong to the execution of `run_baseline()` (§26.1; CONV §5.1, "processing completion time").
> - **Retrieval and consumption rule (D-A).** A baseline measurement is obtained only from the CostLedger (INTF-047), through the request-to-entry retrieval that `CostReporter.get_request_cost(request_id, tenant_id)` (§28.2) names, scoped tenant-first (CONV §13.2). For one `(tenant_id, request_id)` the retrieval identifies **all** ledger entries matching the key and determines cardinality across all of them. Exactly one matching entry is consumed, and only when it has `verified = true`; zero matching entries mean **no measurement**; more than one matching entry mean **no measurement**. **Contract semantics — HUMAN CONTRACT DECISION dated 2026-09-25 (count-all-then-verify):** the count is taken over all matching ledger entries, whatever their `verified` value, and the `verified = true` test is applied afterwards to the single matching entry; a verified entry plus an unverified entry is therefore *several* and yields no measurement. This count basis is not established by any frozen source; it is an explicit human contract decision. It preserves fail-closed behaviour. The alternative reading (discard unverified entries, then count) was considered and is not adopted. *No matching entry*, *multiple matching entries* and *a single matching entry that is not `verified = true`* are three distinct situations, each of which yields no measurement (the operation failure below); this contract defines no public error, error code or schema that distinguishes them, and INTF-048's `CostLedgerEntry | null` signature is unchanged and does not itself carry the distinction. Whether and how the realization tells them apart internally is left to `REM-P0.2.B-02`, which is responsible for implementing the enforcement mechanism (execution-plan §18.14.8). The retrieval never chooses among several and never selects the most recent. Only an entry with `verified = true` is consumed (CONV §14.1 item 4, §14.4; §28.1 DB-1). *Consequences — INFERRED by the drafter from this rule and from the absence of a Path A / Path B discriminator in §28.1; not an operator decision; recorded under `SOURCE-GAP-EXECPLAN-15`:* under this rule a Path A entry and a Path B entry for one request cannot both be present under the same `(tenant_id, request_id)` and still yield a measurement; a later capability that ledgers a baseline run and an optimized run under one `request_id` (HQ-6, `eval.md` §15) would need a distinguishing field, which would be a required-field addition, a MAJOR change under §24.1. Several `run_baseline()` executions for the same request (HQ-6) each get a distinct `run_id` but read the same single entry.
> - **No measurement, no record — the operation fails (HUMAN CONTRACT DECISION dated 2026-09-25).** Success path: exactly one matching ledger entry with `verified = true` → `run_baseline()` returns a `BaselineEvaluationRecord`. Failure path: when a valid baseline measurement cannot be acquired (zero matching entries, more than one, or an unusable measurement such as an entry with `verified = false`), `run_baseline()` does **not** return a `BaselineEvaluationRecord`: the operation fails without returning a measurement result — never a partial record, and never a zero, placeholder or sentinel value (HQ-2; `eval.md` §37: comparison withheld, fail-closed on the evaluation verdict). The declared return type stays non-null. This decision introduces no nullable `BaselineEvaluationRecord`, no outcome wrapper type, no new `ControlPlaneError` code or `error_class` value, no `PartialSuccess` and no other error schema. The concrete failure mechanism (for example an exception) is a unit-level implementation concern until an authoritative error-transport contract exists, and a unit-local implementation mechanism that changes no public contract is handled within the unit: §25.1–§25.3 define `ControlPlaneError` as a data schema, §25.2 gives series-to-class mappings only, and no operation declares how an error is conveyed. That absence remains recorded as `SOURCE-GAP-EXECPLAN-13` (narrowed by this decision; open, non-blocking).
> - **Fields not carried (D-D, HQ-2).** `BaselineEvaluationRecord` does not carry `quality_score_baseline` or `task_success_baseline` (no producer is defined; `SOURCE-GAP-EXECPLAN-11`), `cache_hit_rate` or `tokens_avoided_by_cache` (D-D: cache effects are not applicable to a pure BASELINE run), or any `*_optimized` or comparison-derived field. Caveat recorded: `architecture.md` §32.2 lists "Cached tokens" among the compared items, and `eval.md` §15/§30 treat cache state as a comparability dimension; a Path A entry may carry provider-native cached input (`input.cached_input`), and `source_entry_id` keeps the source entry's cache state recoverable. Provider-native cache effects are never attributed to EAIOC (`eval.md` §24).
> - **Forward contract (HQ-3, HQ-4; narrows D-C).** `run_optimized()`, `compare()` and `report_regression()` stay documented in this section and are not declared or implemented at P0 (no stub, no exception, no second interface). `compare()` keeps the parameter types written above; reconciling its `baseline` parameter with `BaselineEvaluationRecord` is deferred to the capability that provides an optimized execution path (`SOURCE-GAP-EXECPLAN-10`). `RegressionReport` remains undefined (`SOURCE-GAP-EVAL-01`: OPEN, unchanged).
> - **Realization and placement (D-C, HQ-5).** The baseline interface and the schemas `BaselineEvaluationRecord`, `EvaluationRun` and `EvaluationComparison` are evaluation-owned (`control_plane/evaluation/`); the baseline runner is in `control_plane/benchmarking/`; the retrieval realization is in `control_plane/accounting/`. Interface placement is decided by the implementing unit (`control_plane/core/CoreFoundation.md`, D6).
> - **Producer and Observability (D-A, D-D).** No P0 unit produces a live `verified = true` Path A ledger entry; that is the scope of a separately registered design unit (execution-plan §18.14.8) and remains open (`SOURCE-GAP-EXECPLAN-12`, `-15`). "ALL requires ... Observability" (§40.2) is a slice-scope tension, not a conflict: no Observability read path is introduced (HQ-1). `SOURCE-GAP-IRG-02`: OPEN, unchanged.


---

## 19. Observability Interface

*Traceability: PS §12; ARCH §31; OBJ-011, NFR-006*

### 19.1 Standard Log Entry

```
ControlPlaneLogEntry {
  timestamp:      ISO8601 string
  level:          enum { DEBUG, INFO, WARNING, ERROR, CRITICAL }
  request_id:     string
  correlation_id: string
  span_id:        string
  parent_span_id: string | null
  tenant_id:      string
  component_id:   string     // e.g., "T1.9-CONTEXT-PRUNER"
  event_type:     string     // e.g., "OPTIMIZATION_APPLIED"
  message:        string
  fields:         map<string, any>
  // SENSITIVE fields are redacted; replaced with "[REDACTED]"
}
```

### 19.2 Standard Metrics

| Metric Name | Type | Labels |
|---|---|---|
| `control_plane.request.count` | Counter | `tenant_id`, `request_type`, `status` |
| `control_plane.request.latency_ms` | Histogram | `tenant_id`, `request_type`, `stage_id` |
| `control_plane.tokens.input` | Counter | `tenant_id`, `model_id`, `provider_id` |
| `control_plane.tokens.output` | Counter | `tenant_id`, `model_id`, `provider_id` |
| `control_plane.tokens.avoided` | Counter | `tenant_id`, `stage_id`, `technique` |
| `control_plane.cost.estimated` | Counter | `tenant_id`, `model_id`, `provider_id` |
| `control_plane.cost.saved` | Counter | `tenant_id`, `stage_id`, `technique` |
| `control_plane.cache.hit_rate` | Gauge | `tenant_id`, `cache_type` |
| `control_plane.stage.success_rate` | Gauge | `tenant_id`, `stage_id` |
| `control_plane.stage.fallback_rate` | Gauge | `tenant_id`, `stage_id` |
| `control_plane.quality.score` | Histogram | `tenant_id`, `stage_id` |
| `control_plane.agent.iterations` | Histogram | `tenant_id`, `agent_type` |
| `control_plane.tool.calls_avoided` | Counter | `tenant_id`, `tool_id` |

### 19.3 Distributed Trace Span

```
OptimizationSpan {
  trace_id:       string
  span_id:        string
  parent_span_id: string | null
  operation_name: string
  component_id:   string
  start_time:     ISO8601 string
  end_time:       ISO8601 string
  duration_ms:    integer
  status:         enum { OK, FALLBACK, ERROR }
  tags:           map<string, any>
  events:         SpanEvent[]
}
```

### 19.4 End-to-End Trace Correlation Chain

```
REQUEST_RECEIVED
  -> OPTIMIZATION_DECISION (plan_id)
    -> CONTEXT_OPERATION (prune / compress / dedup)
      -> CACHE_OPERATION (lookup / write / invalidate)
        -> TOOL_OPERATION (invoke / filter / cache)
          -> MODEL_ROUTING_DECISION (routing_decision_id)
            -> LLM_CALL (provider, model, usage)
              -> VALIDATION (validation_id)
                -> FINAL_OUTCOME (success / fallback / failure)
```

Every link must be navigable via `request_id` + `span_id`.

### 19.5 Audit Record

```
AuditRecord {
  audit_id:        string
  request_id:      string
  tenant_id:       string
  organization_id: string
  timestamp:       ISO8601 string
  event_type:      string         // a registered event identifier (§23.5 E-4)
  actor:           string         // component_id or user_id
  resource_id:     string
  action:          string         // a registered decision-kind code (§23.5 E-4)
  outcome:         enum { SUCCESS, FAILURE, FALLBACK }
  policy_version:  string
  details:         map<string, any>   // Non-sensitive; PII excluded
  // Audit records are immutable and may not be deleted
}
```

> **Attribution note (2026-10-26, §27.3 TS-9, §27.4).** An `AuditRecord` is attributed to a **validated** `(tenant_id, organization_id)`. A security event whose identity is unresolved is not written here, and a claimed (unverified) identifier is never used as attribution. Such events go only to the platform security audit capability (§27.4).

---

## 20. Policy / Governance Interface

*Traceability: PS §10, §23; ARCH §29; SEC-001–010*

### 20.1 Policy Schema

```
OptimizationPolicy {
  policy_id:       string
  policy_version:  string
  schema_version:  string
  tenant_id:       string
  organization_id: string
  effective_from:  ISO8601 string
  effective_until: ISO8601 string | null

  enabled_stages:      string[]
  disabled_stages:     string[]
  optimization_depth:  enum { MINIMAL, STANDARD, DEEP }
  require_net_savings: boolean

  model_allowlist:  string[]
  model_denylist:   string[]
  default_model_id: string
  cascade_enabled:  boolean

  max_input_tokens:     integer | null
  max_output_tokens:    integer | null
  max_cost_per_request: float | null
  max_monthly_cost:     float | null

  max_e2e_latency_ms:           integer | null
  max_optimization_overhead_ms: integer | null

  min_quality_score:     float
  min_task_success_rate: float
  max_regression_delta:  float

  exact_cache_enabled:           boolean
  semantic_cache_enabled:        boolean
  semantic_similarity_threshold: float
  cache_pii_prohibited:          boolean

  pii_handling:   enum { SCRUB, BLOCK, PASSTHROUGH_WITH_AUDIT }
  data_residency: string[] | null

  compliance_frameworks: string[]
  rollout_pct:           float
  shadow_mode:           boolean

  per_workflow_overrides: map<string, PolicyOverride>
  per_intent_overrides:   map<string, PolicyOverride>

  created_by:    string
  approved_by:   string | null
  change_reason: string
}
```

> **`PolicyOverride` (Stage 4, 2026-12-21; `SOURCE-GAP-EXECPLAN-33`).** `per_workflow_overrides` and `per_intent_overrides` reference a type that no source defines. What the sources establish is the requirement only: organizations must be able to tune policies per workflow (`NFR-012`) and set per-intent budgets (Problem Statement §38 list; `architecture.md` §38). No source states which `OptimizationPolicy` fields an override may change, whether an override may weaken a field, or how an override merges. Inferring "a sparse copy of `OptimizationPolicy`" would be a design choice, so no schema is added here. Security-relevant fields (`pii_handling`, `data_residency`, `cache_pii_prohibited`) must not become weakenable by an override without an explicit decision, per root rule 2 and `SEC-006`-style fail-closed conventions; that restriction is a recommendation, not a stated requirement.

### 20.2 Policy Enforcement Interface

```
interface PolicyEnforcer {
  enforce(plan: OptimizationPlan, policy: OptimizationPolicy) -> EnforcementResult
  check_model_allowed(model_id: string, policy: OptimizationPolicy) -> boolean
  check_cache_allowed(entry: CacheEntry, policy: OptimizationPolicy) -> boolean
  check_tool_allowed(tool_id: string, auth: AuthorizationContext, policy: OptimizationPolicy) -> boolean
}

EnforcementResult {
  compliant:     boolean
  violations:    PolicyViolation[]
  modified_plan: OptimizationPlan
}

PolicyViolation {
  policy_id:   string
  rule_id:     string
  severity:    enum { WARNING, BLOCK }
  message:     string
  remediation: string
}
```

---

## 21. Security Interfaces

*Traceability: PS §10 (SEC-001–010); ARCH §29; OBJ-014*

### 21.1 Authentication Context

```
AuthenticationContext {
  auth_method:     enum { API_KEY, OAUTH2, SERVICE_ACCOUNT, MUTUAL_TLS }
  identity_id:     string
  tenant_id:       string
  organization_id: string
  scopes:          string[]
  issued_at:       ISO8601 string
  expires_at:      ISO8601 string | null
  // Raw credentials NEVER appear in interfaces; referenced by handle only
}
```

### 21.2 Authorization Interface

```
interface AuthorizationService {
  authorize(request: AuthorizationRequest)                              -> AuthorizationDecision
  check_cache_access(tenant_id: string, cache_key: string, identity: string) -> boolean
  check_tool_access(tool_id: string, auth: AuthenticationContext)       -> ToolAccessDecision
  check_model_access(model_id: string, auth: AuthenticationContext)     -> boolean
  check_data_access(source: ContextSource, auth: AuthenticationContext) -> boolean
}

AuthorizationRequest {
  resource_type: enum { CACHE, TOOL, MODEL, DATA_SOURCE, MEMORY, AGENT }
  resource_id:   string
  action:        enum { READ, WRITE, EXECUTE, DELETE, ADMIN }
  auth_context:  AuthenticationContext
  tenant_id:     string
}

AuthorizationDecision {
  authorized:        boolean
  reason:            string | null
  applicable_policy: string | null
  audit_required:    boolean
}
```

### 21.3 Tenant Isolation Contract

```
TenantIsolationContext {
  tenant_id:       string
  organization_id: string
  user_id:         string | null
  agent_id:        string | null
  session_id:      string | null
}

// Guaranteed by ALL interfaces:
// 1. Cache entries never served cross-tenant
// 2. Memory entries never retrieved cross-tenant
// 3. Telemetry segmented by tenant_id; no cross-tenant aggregation
// 4. Cost accounting isolated per tenant
// 5. Policy lookup scoped to tenant
// 6. Provider credentials isolated per tenant where supported
// 7. Audit logs carry tenant_id; queries scoped to tenant
// 8. Context items, collections and context operations are processed, returned, persisted and cached
//    only within the resolved scope (§27.3)
// 9. Security events that cannot be attributed to a validated tenant are never written to any
//    tenant's audit stream or event stream (§27.4)
```

### 21.4 PII / Sensitive Data Interface

```
interface PIIClassifier {
  classify(content: string, context: ClassificationContext) -> PIIClassificationResult
  redact(content: string, result: PIIClassificationResult) -> RedactedContent
}

PIIClassificationResult {
  contains_pii:              boolean
  pii_categories:            PIICategory[]
  classification_confidence: float
}

PIICategory {
  category:   enum { NAME, EMAIL, PHONE, ADDRESS, SSN, CREDIT_CARD,
                     HEALTH_INFO, FINANCIAL_INFO, CREDENTIALS, CUSTOM }
  spans:      ContentSpan[]
  confidence: float
}

RedactedContent {
  content:          string    // PII replaced with [REDACTED-{CATEGORY}]
  redaction_map:    ContentSpan[]
  is_safe_to_cache: boolean
  is_safe_to_log:   boolean
}
```


---

## 22. Fallback / Recovery Interface

*Traceability: PS §11; ARCH §27; NFR-011, NFR-012*

### 22.1 Fallback Strategy

```
FallbackStrategy {
  strategy_id:     string
  default_action:  FallbackAction
  stage_fallbacks: map<string, FallbackAction>   // stage_id -> action
  max_fallbacks:   integer
  alert_on_fallback: boolean
}

FallbackAction {
  action:     enum { RESTORE_ORIGINAL, INCREASE_CONTEXT, INCREASE_REASONING,
                     ESCALATE_MODEL, DISABLE_STAGE, RETRY_WITH_PARAMS, REJECT }
  parameters: map<string, any>
  max_cost:   float | null
}
```

> **CANONICAL (2026-10-08, `ADR-0007`):** This is the sole canonical `FallbackAction` definition, confirmed by human decision (HDR-3, EAIOC P0→P1 Architecture Readiness Review). It supersedes the duplicate, conflicting local definition at §17, now marked deprecated there. `OptimizationPlan.fallback_strategy` and `OptimizationStage.fallback_on_failure` (§3.2) and `ValidationResult.recommended_fallback` (§17) all refer to this definition. Resolves `CORE-GAP-04`. No enum value or field was invented beyond what this pre-existing definition already specified.

### 22.2 Per-Stage Fallback Requirements

| Stage | Default Fallback | Fail-Safe? |
|---|---|---|
| Pre-pipeline request validation and Trusted Identity and Tenant Scope Resolution | REJECT before content processing | No — always required; fail-closed |
| Tenant-scope verification at context-operation boundaries | REJECT on missing, unresolved or mismatched identity; mismatched cache entry is rejected and execution continues without cached content (TS-8) | No — fail-closed; never `RESTORE_ORIGINAL` |
| Request schema validation (pre-pipeline; formerly labelled `T0.x — Request normalization`, relabelled by documented precedence: ARCH §10 defines T0.1–T0.3 as the Model Router, Task/Complexity Analyzer and Reasoning Budget Controller; `conventions.md` §16.2) | REJECT (always required) | No |
| T1.x — Context pruning | RESTORE_ORIGINAL | Yes (fail-open) |
| T1.x — Context compression | RESTORE_ORIGINAL | Yes (fail-open) |
| T1.x — Context deduplication | RESTORE_ORIGINAL | Yes (fail-open) |
| T1.6 Prompt Cache (exact-reuse cache; ARCH §11.4) — exact cache lookup (formerly labelled `T2.x`) | MISS (proceed) | Yes |
| T1.7 Semantic Cache (ARCH §11.5) — semantic cache lookup (formerly labelled `T2.x`) | MISS (proceed) | Yes |
| T0.1 Model Router (ARCH §10.1) — model routing (formerly labelled `T3.x`) | DEFAULT_MODEL | Yes |
| LLM invocation with model cascade (ARCH §13.4 defines the cascade and assigns it no T-identifier; formerly labelled `T3.x`, which ARCH §13 uses for the agent-loop and tool stages; mapping UNRESOLVED, label left generic) | Provider cascade | Yes |

> **Layer labels in this table and in the event, latency, availability, traceability and dependency tables below (Stage 4 continuation 11; `SOURCE-GAP-EXECPLAN-52` residual; DERIVED by documented precedence).** The legacy labels `T2.x` (cache) and `T3.x` (routing, invocation) conflicted with `architecture.md` §10–13: the exact and semantic caches are T1.6 and T1.7, the Model Router is T0.1, and T2.x/T3.x are the query-side and agent-loop/tool series. Architecture ranks above this document, so only the labels were corrected, as for `T0.x` and in `conventions.md` §3.1. Family-level `T1.x` rows that name a concrete component (pruner, deduplicator, compressor, reorderer) are valid generic references and are retained. The exact-to-T1.6 correspondence is DERIVED from §11.4's purpose and from `cache-strategy.md` §3, which maps `EXACT` to T1.6; `architecture.md` does not itself say whether T1.6 "Prompt Cache" is the EAIOC-owned exact cache or the provider-native prefix cache, and `conventions.md` §9.2 labels the provider-native row "Prompt cache (provider-native)". That mapping is therefore an open Architect question (recorded Stage 4 continuation 16), not a settled fact; no component, interface or behavior changed.
| OI.x — Optimization decision | PROCEED_WITHOUT_OPTIMIZATION | Yes |
| CE.x — Context Engine | PASSTHROUGH | Yes |
| TE.x — Tool executor | SKIP_TOOL | Yes |
| AL.x — Agent loop | EXIT_LOOP | Yes |
| QV.x — Quality validation | WARN_ONLY (configurable) | Configurable |
| SEC.x — PII scrubbing required | REJECT (fail-closed) | No |

> **Isolation precedence (TS-8; aligned with `conventions.md` §16.2).** The ordinary fallbacks in this table never override the fail-closed isolation rules. `RESTORE_ORIGINAL` is not available for an unverified or mixed-scope original. A mismatched cache entry is rejected, the critical security event is raised, and the request re-executes without the cached content; it is not treated as an ordinary cache miss.

### 22.3 ReversibilityRecord (Global)

When any optimization stage modifies or removes content, it MUST emit a `ReversibilityRecord` that allows the original content to be restored if subsequent quality validation fails.

```
// Already defined in §4 — referenced here for cross-cutting context
// ReversibilityRecord is the universal undo mechanism for optimization stages
// Recovery Pointer Protocol:
//   - recovery_pointer: URI or content hash identifying the original
//   - expires_at: How long the record is retained
//   - All reversibility records share a namespace keyed by request_id
```

---

## 23. Event Interface

*Traceability: ARCH §33 (Event Bus)*

### 23.1 ControlPlaneEvent

```
ControlPlaneEvent {
  event_id:     string
  event_type:   string     // a registered identifier (§23.5 E-4), e.g., "CACHE_INVALIDATED", "MODEL_SELECTED"
  event_source: string     // component_id
  timestamp:    ISO8601 string
  request_id:   string
  correlation_id:  string        // §1.10; the request's external trace anchor
  span_id:         string        // §1.10; the emitting span
  parent_span_id:  string | null // §1.10; null for a root span
  tenant_id:    string
  organization_id: string        // §1.12; the validated pair, never a claim (§23.5 E-1)
  payload:      map<string, any> // §23.5 E-2: codes, measures and opaque identifiers; no free text
  schema_version: string
}
```

### 23.2 Standard Event Types

| Event Type | Source Component | Payload (key fields) |
|---|---|---|
| `CACHE_HIT` | T1.6/T1.7 cache (was `T2.x-CACHE`) | `cache_type`, `similarity_score` |
| `CACHE_MISS` | T1.6/T1.7 cache (was `T2.x-CACHE`) | `miss_reason`, `cache_type` |
| `CACHE_INVALIDATED` | T1.6/T1.7 cache (was `T2.x-CACHE`) | `key`, `reason`, `cascade_count` |
| `CONTEXT_PRUNED` | T1.9 Context Pruner (was `T1.x-PRUNER`) | `tokens_removed`, `quality_impact` |
| `CONTEXT_COMPRESSED` | T1.8 Context Compressor (was `T1.x-COMPRESSOR`) | `tokens_before`, `tokens_after`, `ratio` |
| `MODEL_SELECTED` | T0.1 Model Router (was `T3.x-ROUTER`) | `model_id`, `reason`, `confidence` |
| `MODEL_ESCALATED` | Model cascade, ARCH §13.4 (no T-identifier; was `T3.x-CASCADE`) | `from_model`, `to_model`, `trigger` |
| `TOOL_INVOKED` | TE.x-EXECUTOR | `tool_id`, `cached`, `filtered` |
| `TOOL_SKIPPED` | TE.x-EXECUTOR | `tool_id`, `reason`, `expected_gain` |
| `AGENT_EARLY_EXIT` | AL.x-LOOP | `reason`, `tokens_saved`, `iteration` |
| `SUB_AGENT_SPAWNED` | AL.x-SPAWN | `spawn_id`, `objective`, `cost_estimate` |
| `QUALITY_VIOLATION` | QV.x-VALIDATOR | `violation_type`, `fallback_action` |
| `POLICY_VIOLATION` | POLICY-ENFORCER | `policy_id`, `rule_id`, `severity` |
| `PROVIDER_UNAVAILABLE` | T0.1 Model Router (was `T3.x-ROUTER`; CAR extends T0.1, ARCH §46.2.10) | `provider_id`, `fallback_triggered` |

### 23.3 Event Delivery Requirements

| Requirement | Specification |
|---|---|
| Ordering | Best-effort within `request_id` scope |
| Durability | Critical events (AUDIT, POLICY_VIOLATION) must be durably written |
| Fan-out | Multiple subscribers per event type |
| Replay | Audit events must be replayable (append-only store) |
| Cross-tenant | Events must not be delivered across tenant boundaries |
| PII | Event payloads must not include raw PII |

### 23.4 Proposed Tenant-Scope Event Types (PROPOSED — not registered)

The 2026-10-26 tenant-scope correction proposes the following event types, following the extension pattern of §42 and §43 ("added to the Standard Event Types table defined in §23.2"). Their status is **PROPOSED**: they are not part of the §23.2 table and are not registered production identifiers until an implementing unit adopts them under a documented identifier-allocation decision (`SOURCE-GAP-EXECPLAN-49`). `EC-028` requires a critical security event for a cross-tenant cache result, but no event type for it is registered in §23.2; `CACHE_ISOLATION_VIOLATION` is proposed for that purpose.

| Event Type (proposed) | Source | Payload (key fields) | Delivery |
|---|---|---|---|
| `IDENTITY_RESOLUTION_FAILED` | Trusted Identity and Tenant Scope Resolution | `failure_class`, well-formed `request_id` if available | Platform security audit capability only (§27.4); never a tenant event stream |
| `TENANT_SCOPE_MISMATCH` | Trusted Identity and Tenant Scope Resolution | mismatched identifier kind (`tenant`, `organization` or both), `request_id` | The validated authenticated tenant's audit stream only; the claimed values are not carried |
| `CONTEXT_SCOPE_VIOLATION` | The verifying operation boundary | `operation`, `violation_class` (`INPUT_ITEM`, `COLLECTION`, `OUTPUT_ITEM`, `HANDOFF`, `PERSISTED`), counts, opaque item references | The validated tenant's audit stream; foreign identifiers are never carried |
| `CACHE_ISOLATION_VIOLATION` | T1.6/T1.7 cache (was `T2.x-CACHE`) | `cache_type`, opaque key reference | The validated tenant's audit stream, CRITICAL severity (`EC-028`) |

Error semantics: a rejection for any of these conditions uses `error_class = SECURITY` (series `OPT-3xxx`, §25.2). No numeric code is allocated here (the position of `SOURCE-GAP-EXECPLAN-18`). The error returned to the caller names the failure class only; it never contains a foreign identifier or content. Metric names appear only in the edge-case entries (`EC-214` to `EC-222`) as proposed names.

### 23.5 Event Contract Rules (Stage 4 continuation 5, 2026-12-21; `OBS-EVENT-COVERAGE`)

*Traceability: §1.10, §1.12, §1.13, §19.5, §23.3, §27.3 TS-9, §31.4, §43.2; ARCH §47.16; PS §51.10; `security.md` Algorithm J and L; `observability.md` §10.1–10.3.* These rules complete the contract the mapping in `observability.md` §10.1–10.2 exposed as missing. They apply to all 47 event types (43 registered, 4 proposed in §23.4) and are derived from the cited existing rules, not from an owner choice; where a rule is derived rather than stated, it says so. Documented and designed only: no event bus, emitter or consumer exists in the repository beyond P0's logging.

**E-1 Correlation and scope.** Every `ControlPlaneEvent` attributed to a validated identity carries `correlation_id`, `span_id` and `parent_span_id` (§1.10: every interface request and response carries them; §1.15 requires an event emission per interface call, so the event inherits the call's span) and `organization_id` (§1.12), set from the validated pair (§27.3 TS-9), never from a claim. An event is joined to its execution through `request_id`, because `EXECUTION_ADMITTED` (§42.14) carries `execution_id` and `request_id` together; the envelope therefore does not duplicate `execution_id`. A security event whose identity is unresolved is not a tenant event at all and keeps the shape of §23.4 and §27.4 (permitted metadata only; no tenant or organization), unchanged.

**E-2 Payload privacy classes.** Each payload key belongs to exactly one class. `OPAQUE_ID`: an identifier with no embedded content (`item_id`, `execution_id`, `tool_id`, a cache-key reference). `MEASURE`: a count, ratio, duration or score. `CODE`: a value drawn from an enumeration or registry defined in this document. `PERSON_ID`: the principal identifier of a person or approver (`identity_id`, `approver_id`) — carried as the identifier only, never a name, address or other contact attribute. `TEXT`: a free-form string. A `TEXT` key may not carry raw content: its value must be a `CODE`, or, if no code exists, the value is classified by DGE (`classify`, §43.2) before emission and is emitted only when the result is `NON_SENSITIVE`; `SENSITIVE` and `UNKNOWN` are replaced by an opaque reference or omitted (fail-closed on the privacy question, root rule 2; §23.3 "no raw PII", §1.13). Keys whose names suggest free text in `observability.md` §10.2 (15 events: `reason`, `trigger`, `objective`, `violation_type`, `cause`, `action_blocked`) are `TEXT` until a registry assigns them a code vocabulary; `objective` (`SUB_AGENT_SPAWNED`) is natural-language task content and is the most exposed. No payload key is renamed or removed by this rule. *Derived:* no source classifies payload keys; the classes restate §23.3 and §1.13 as a testable partition.

**E-3 Durability, retention and erasure.** *Durability:* §23.3 requires durable, replayable storage for `AUDIT` and `POLICY_VIOLATION` only, and that stays the rule at event level; the other 45 types are non-durable notifications. The durable evidence of a governed decision is its `AuditRecord`, which is written synchronously with the decision (`architecture.md` §47.16; `security.md` Algorithm J: one record for every Algorithm C–I decision) and fails closed if it cannot be written (`EC-198`). Loss or delay of a non-durable event therefore never removes audit evidence, and a security event is never recorded *only* as an event (PS §51.10: security failures are logged as security events; the `AuditRecord` carries them). *Retention:* a durable event is held in the append-only audit store and takes the audit-record retention of §31.4 (7 years minimum); a non-durable event is assigned to the `LOG` surface (§43.2), whose retention is the tenant's `RetentionPolicy` (`get_retention_policy(LOG, tenant_id)`); no source fixes a minimum for it and none is set here. *Erasure:* events carry no raw content (E-2), so erasure propagation (`security.md` Algorithm L) clears the `LOG` surface by identifier; durable events and `AuditRecord`s keep the immutability reconciliation of `security.md` §26. Whether an erasure request may lower a minimum retention is the open owner decision `CONTRA-RETENTION-ERASURE` (§31.4), unchanged and not decided here. *Derived:* the LOG assignment and the audit-store retention for durable events.

**E-4 Controlled vocabularies.** `event_type` (in `ControlPlaneEvent` and `AuditRecord`) must be a registered identifier: the 14 of §23.2, the 14 of §42.14 and the 15 of §43.11, plus the four of §23.4 when adopted under `SOURCE-GAP-EXECPLAN-49`. An emitter may not invent an identifier; an unregistered value is rejected at emission and counted (a non-durable event dropped this way never removes audit evidence, E-3). `AuditRecord.action` names the kind of decision recorded and must be one of the codes below; the outcome stays in `outcome` and the case-specific detail in `details` (non-sensitive, E-2). A new code requires registration here, by the same allocation rule as §23.4.

| `action` code | Decision recorded | Derived from |
|---|---|---|
| `CONTEXT_ADMISSION` | admit, prune or re-admit a context item (including a refused CEC expansion, §42.7) | `architecture.md` §47.16 (context admitted or pruned) |
| `MODEL_SELECTION` | model or provider selected, escalated or failed over (including CAR `NO_ELIGIBLE_MODEL`, §42.10; provider eligibility) | §47.16; Algorithm F |
| `CACHE_REUSE` | cache entry reused or rejected (including stale rejection) | §47.16; Algorithm G; SRP |
| `STAGE_SKIP` | optimization stage skipped | §47.16 |
| `EXECUTION_TRANSITION` | execution blocked, suspended, recovered or superseded | §47.16; §46.3 |
| `FALLBACK` | fallback applied | `architecture.md` §47.16, §30 |
| `SECURITY_ADMISSION` | security admission and classification decision | Algorithm B, C |
| `CONTENT_INTEGRITY` | content screening decision | Algorithm D; CIS |
| `TOOL_TRUST` | tool or MCP trust decision | Algorithm E; TMG |
| `SECURITY_REVALIDATION` | revalidation after a state change | Algorithm H; PRV, DPE |
| `SECURITY_FAILURE` | deny, quarantine or recovery after a security failure | Algorithm I |
| `APPROVAL` | human approval requested or resolved | Algorithm K; HAG |
| `DATA_DELETION` | deletion or erasure propagation | Algorithm L; DGE |
| `SPEND_GOVERNANCE` | spend throttle or halt | `architecture.md` §47.2 SGE |

No `AuditRecord` type or writer exists in `control_plane/src`, so no producer is affected; P0's logging and ledger are not `AuditRecord`s.

---

## 24. Versioning and Compatibility

### 24.1 Schema Version Policy

```
MAJOR.MINOR.PATCH

MAJOR: Breaking change (field removal, type change, required field added)
MINOR: Additive change (new optional field, new enum value)
PATCH: Non-functional (description, documentation)
```

### 24.2 Version Compatibility Matrix

| Schema Version | Compatible With | Migration Required |
|---|---|---|
| 1.0.x | 1.0.y (y >= x) | No |
| 1.0.x | 2.0.x | Yes — major version migration |
| 1.0.x | 0.9.x | Not supported |

> **Versioning note — execution-plan v1.0.11 / DB-3 (2026-09-25).** (1) `EvaluationFramework.run_baseline()`'s return type changes from `EvaluationRun` to `BaselineEvaluationRecord` (§18), and a new schema is added to INTF-030's schema list. §24.1 lists "MAJOR: ... type change" among schema changes and §1.3 requires a version increment for breaking changes; whether a change to an operation's return type falls under §24.1 is **not established by the sources** — classifying it as breaking is an inference by analogy, not a documented rule. Neither INTF-030 nor `EvaluationRun` carries a `schema_version` in this document (execution-plan §18.14.6), so there is no INTF-030 version to increment and this note invents none. (2) The new schema `BaselineEvaluationRecord` carries `schema_version` (`conventions.md` §4.3). Its initial value is `1.0.0` — **a human contract decision dated 2026-09-25**, not established by the sources. The sources fix the format (`MAJOR.MINOR.PATCH`, §1.3, §24.1), the change classes and the compatibility floor (§24.2, `1.0.x`), but state no initial value for a newly introduced schema; the values in §2.1 and §24.3–§24.4 are examples. (3) **Human contract/versioning decision dated 2026-09-25: this document's Version stays 1.2.0.** This correction does not increment it because the authoritative corpus does not establish a mandatory document-version bump for this specific change (§1.3 and §24.1 are unchanged and were not found to require one for it; the amendment history records bumps only for added sections). No 1.3.0 or 2.0.0 is introduced, and no INTF-030 schema version is invented. The explicit amendment-history entry is in this document's header. The §28.1 corrections of 2026-09-23 also kept Version 1.2.0 without an amendment-history entry; the repository establishes only that fact, and it is offered neither as a rule nor as a precedent. *Migration statement (INFERENCE, not an authoritative exemption):* no implemented consumer of `run_baseline()` exists in the repository (`control_plane/` has none and `EXE-P0.2.B` is not executed), and the documents that treated its result as an `EvaluationRun` (`eval.md`, `implementation-plan.md`) now carry v1.0.11 correction notes; this reasoning is an inference and is not claimed to exempt the change from §1.3 or §24.1.

### 24.3 Deprecation Protocol

1. Field marked `deprecated_in: "1.2.0"` and `removal_planned: "2.0.0"`
2. Producer continues to emit deprecated field for one MAJOR version
3. Consumer must not rely on deprecated fields in new code
4. Breaking change in changelog with migration guide

### 24.4 API Version Negotiation

```
// Clients send: Accept-Version: "1.*"
// Control Plane responds: Schema-Version: "1.3.0"
// If version unsupported: HTTP 406 + {"min_version": "1.0.0", "max_version": "2.1.0"}
```

---

## 25. Failure Semantics

### 25.1 Error Schema

```
ControlPlaneError {
  error_id:         string
  error_code:       string   // e.g., "OPT-4001"
  error_class:      enum { VALIDATION, POLICY, PROVIDER, TIMEOUT, CAPACITY,
                            INTERNAL, SECURITY, CONFIGURATION }
  message:          string
  retryable:        boolean
  retry_after_ms:   integer | null
  fallback_applied: boolean
  fallback_action:  string | null
  request_id:       string
  span_id:          string
  timestamp:        ISO8601 string
  details:          map<string, any>
}
```

### 25.2 Error Code Taxonomy

| Code Series | Class | Notes |
|---|---|---|
| OPT-1xxx | VALIDATION | Request schema invalid |
| OPT-2xxx | POLICY | Request blocked by policy |
| OPT-3xxx | SECURITY | Auth/PII/tenant-scope failure (§27.3; numeric codes not allocated) |
| OPT-4xxx | PROVIDER | LLM provider unavailable |
| OPT-5xxx | TIMEOUT | Stage exceeded timeout |
| OPT-6xxx | CAPACITY | Throttling / rate limit |
| OPT-7xxx | INTERNAL | Unexpected internal error |
| OPT-8xxx | CONFIGURATION | Bad policy or config |

### 25.3 Partial Success

```
PartialSuccess {
  status:           enum { PARTIAL }
  successful_stages: string[]
  failed_stages:     string[]
  fallback_stages:   string[]
  result:            any         // Best available result
  quality_degraded:  boolean
  quality_delta:     float | null
  errors:            ControlPlaneError[]
  interruption:      InterruptionDetail | null   // non-null iff the result is partial because the execution was interrupted (below)
}

InterruptionDetail {
  cause:                enum { USER_CANCELLATION, TIMEOUT, PROVIDER_UNAVAILABLE, BUDGET_EXHAUSTED,
                               BUDGET_OVERFLOW, EXPANSION_BUDGET_EXCEEDED, AWAITING_APPROVAL }
  completion_pct:       float                 // measured progress, never an estimate of the remaining work
  completed_actions:    CompletedStep[]       // §42.3; as recorded by WVM, not the agent's own account
  unresolved_questions: UnresolvedQuestion[]  // §42.3
  checkpoint_id:        string | null         // §42.4; the checkpoint the execution can resume from; null only if none could be written
  remaining_budget:     float | null          // in the unit of the exhausted budget; 0 when cause = BUDGET_EXHAUSTED
  budget_breakdown:     map<string, integer> | null  // consumption by section; non-null for BUDGET_EXHAUSTED and BUDGET_OVERFLOW
}
```

> **Partial results of an interrupted execution: RESOLVED (Stage 4 continuation 5, 2026-12-21; `INTF-PARTIAL-RESULT`).** The Engineering Specification (§41.5, "Partial execution result requirements") requires an interrupted execution's PARTIAL result to carry a `status` that accurately reflects the interruption cause (never `COMPLETED`), `completion_pct` reflecting measured progress, `completed_actions`, `unresolved_questions`, and to be usable for resume; Problem Statement §51.4–§51.5 name the cause statuses (`PROVIDER_UNAVAILABLE`, `BUDGET_OVERFLOW` with a section-by-section breakdown, `EXPANSION_BUDGET_EXCEEDED`, `remaining-budget = 0`, a preserved checkpoint) and the Engineering Specification's governance section adds `AWAITING_APPROVAL`. `PartialSuccess` above carried none of these (only `status = PARTIAL`, stage lists and errors), so a conforming implementation had no place to put the cause or the resume state. `InterruptionDetail` carries them; every cause value is a name a source already uses, and every field is a source requirement or a type already defined here. The additive nullable member does not change any existing use of `PartialSuccess`. A security event is **not** a partial result (PS §51.10: fail-closed rejection), and a policy change suspends rather than returns (PS §51.5; `architecture.md` §46.2.9), so neither is a `cause`. Cause-to-`ControlPlaneError` class mapping and numeric `OPT-NNNN` allocation are not decided here (the named conditions are the stable identifiers). Documented and designed only; no `PartialSuccess` type exists in `control_plane/src`.

---

## 26. Idempotency / Retry / Cancellation

### 26.1 Idempotency Requirements

| Interface | Idempotency Key | Notes |
|---|---|---|
| `ControlPlaneRequest` | `request_id` | Same result for same key |
| `CacheWriteRequest` | `idempotency_key` | Deduped within TTL |
| `ToolInvocationRequest` | `tool_call_id` | Non-idempotent tools: `idempotent: false` flag must be set |
| `SubAgentSpawnRequest` | `spawn_id` | Duplicate spawn ignored |
| `MemoryEntry` write | `entry_id` | Upsert semantics |
| `OptimizationDecisionRequest` | `request_id` + `plan_id` | Same input = same plan |
| `EvaluationFramework.run_baseline` (INTF-030) | none — `run_id` identifies each execution | Not idempotent by `request_id`: `request_id` identifies the evaluated request, and multiple BASELINE runs for one `request_id` are permitted, each with a distinct `run_id` (HQ-6, `execution-plan.md` v1.0.8 §18.14.6). The `ControlPlaneRequest` row governs request processing, not evaluation runs |

### 26.2 Retry Policy

```
RetryPolicy {
  max_attempts:        integer    // Default: 3
  initial_delay_ms:    integer    // Default: 100
  backoff_multiplier:  float      // Default: 2.0
  max_delay_ms:        integer    // Default: 5000
  jitter:              boolean    // Default: true
  retryable_codes:     string[]   // e.g., ["OPT-4001", "OPT-5001", "OPT-6001"]
}
```

### 26.3 Cancellation

Every async operation accepts a `cancellation_token`. On cancellation:
1. Ongoing LLM call is cancelled at the provider (if provider supports it)
2. All stages in-flight are terminated
3. Reversibility records are retained until expiry
4. Partial cost is recorded
5. A `CANCELLED` event is emitted

---

## 27. Tenancy and Isolation

### 27.1 Isolation Boundaries

| Resource | Isolation Scope | Enforcement Method |
|---|---|---|
| Cache namespace | `tenant_id` | Cache key prefix; query filter |
| Memory store | `tenant_id` + `organization_id` | Row-level filter and namespace prefix on `tenant_id`; the stored and claimed pair is verified against the resolved scope (§16, §27.3 TS-7) |
| Cost accounting | `tenant_id` + `organization_id` | Per-tenant ledger |
| Policy store | `tenant_id` | Policy lookup always tenant-scoped |
| Audit log | `tenant_id` | Write path includes `tenant_id`; read requires `tenant_id` filter |
| Telemetry | `tenant_id` | Label on all metrics; no cross-tenant aggregation |
| Secrets / credentials | Provider contract | No cross-tenant credential sharing |
| Model access | Policy + auth | Model allowlist per tenant |
| Context items and collections | `tenant_id` + `organization_id` | Per-item pair verified against the resolved scope at every operation boundary (§27.3) |
| Security events that cannot be attributed to a validated tenant | Platform (not tenant-queryable) | Platform security audit capability (§27.4) |

**Note on the Memory, Policy store, Audit log and Telemetry rows (Stage 4 continuation 10; finding R-a of `docs/execution-plan.md` §19.2.9; DERIVED).** The Memory row now names the pair because `MemoryEntry` and `MemoryRetrievalRequest` carry and verify both identifiers (§16, §27.3 TS-7, TS-10 register); that is the only row changed. The **Policy store**, **Audit log** and **Telemetry** rows remain `tenant_id` only: no approved source defines an organization dimension for them, §27.3 TS-10 lists their schemas as NONCONFORMANT by omission and does not decide them, and nothing here adds one. Whether policy lookup, audit records or telemetry labels must also carry or verify `organization_id` is an open scope decision (the same question as the cache organization decision, `docs/governance/EAIOC-documentation-decision-packet-20261218.md`, DP-1 and the consolidated slate); until it is decided the table is read as `tenant_id`-scoped for those rows and the pair rule applies only where §27.3 states it.

### 27.2 Cross-Tenant Prohibition

The following operations are **unconditionally prohibited** at the interface level:

- Serving a cache entry where `entry.tenant_id != request.tenant_id`
- Serving a memory entry where `entry.tenant_id != request.tenant_id`
- Including cost from one tenant in another tenant's report
- Propagating events across `tenant_id` boundaries
- Sharing policy objects across `tenant_id` boundaries without explicit multi-tenant policy
- Admitting, returning, merging, deduplicating, compressing, reordering, caching, persisting or handing off a context item whose identity pair is missing or differs from the resolved scope (§27.3)
- Writing a security event to a tenant's audit or event stream when the identity is unresolved, or recording a foreign tenant's or organization's identifier in another tenant's audit stream (§27.4)

### 27.3 Tenant Scope Contract for Context Operations

> **Status — PROPOSED CONTRACT, human-authorized documentation correction (2026-10-26; decisions G1–G7 and G9 (no G8 was issued), recorded in `docs/execution-plan.md` v1.1.19 §19.2.9; `SOURCE-GAP-EXECPLAN-45`).** This section specifies what must hold. It implements nothing. The responsibilities it names have no runtime design or owner yet (`SOURCE-GAP-EXECPLAN-46` to `-53`), so nothing here is evidence that isolation is enforced anywhere.

**Terms.** *Claimed pair*: the `tenant_id` and `organization_id` carried by a request or an item; a claim, never evidence of identity. *Resolved scope*: the `TenantIsolationContext` (§21.3) produced by Trusted Identity and Tenant Scope Resolution (`architecture.md` §49.2) from an authenticated `AuthenticationContext` (§21.1). *Pair*: the two identifiers, treated as atomic. No organization hierarchy, mapping or delegation rule is defined or assumed.

| Rule | Requirement |
|---|---|
| **TS-1** Trusted resolution | Before any stage processes request content, a `ControlPlaneRequest`'s claimed pair is compared with the resolved scope. The resolved scope derives only from an authenticated identity supplied as a separate input; `ControlPlaneRequest` carries no authentication member (§2.1). A missing, unresolvable or unequal identity is rejected before content processing (TS-8). |
| **TS-2** Equality | Identifiers are compared by exact, case-sensitive equality. Nothing is trimmed, case-folded, normalized, defaulted or inferred, and the organization is never inferred from the tenant. Both identifiers are non-null and non-blank wherever this section requires them. |
| **TS-3** Explicit scope | Every context operation (§5.2–5.8, §15, and the §42 operations that read or mutate context) receives the resolved scope as an explicit `scope` input. A tenant or organization in a request schema is a claim that must equal `scope`. Where an execution handle (§42.1) exists, its `tenant_id` is an **additional tenant-only cross-check**. `ExecutionHandle` carries no `organization_id`, so it is never treated as proof of the pair. |
| **TS-4** Creation-only association | (a) A pair is set only when a new `ContextItem` is created, from the resolved scope or, for a derived item, from the common verified pair of its inputs. (b) The pair of an existing item is immutable: no component sets, replaces, repairs, defaults or restamps it to make it match the current request. (c) An item read from memory, cache, a checkpoint, a reversibility store or a handoff keeps the identity stored with it and is verified, not re-created. |
| **TS-5** Verification | Every input item is verified against the resolved scope before use. Every generated output item is verified before it is released or persisted. A collection containing one failing item fails as a whole. Merging items whose pairs differ is rejected. |
| **TS-6** Item identifiers | `item_id` is unique only within one resolved scope. Operations that address an item by `item_id` (§5.8) are scope-bound and never resolve an identifier across scopes. |
| **TS-7** Source-specific creation | See the table below. |
| **TS-8** Outcomes | See the table below. |
| **TS-9** Audit | See the table below. |
| **TS-10** Conformance by usage | See the register below. |

**TS-7 — creation and verification by origin**

| Origin | Creation of the item and its pair | Verification before the item enters an operation |
|---|---|---|
| Request-provided content (user input, system and developer context, conversation, `retrieved_context`, `memory_references`, `agent_state`) | A scope-aware context-materialization responsibility converts it into new `ContextItem`s after trusted identity resolution; the pair is the resolved scope | TS-5 entry verification |
| Retrieved items (INTF-005) | The retrieval responsibility creates them after the required scoped access authorization (`check_data_access`, §21.2). The pair identifies the context-processing scope. It is not a claim that the external source itself belongs to that tenant | TS-5 entry verification |
| Memory-derived items | Not eligible until the source `MemoryEntry` carries and verifies both identifiers (§16). A legacy record without a verifiable organization identity never enters the Context Engine; its identity is never defaulted, inferred or restamped | The record's stored pair is verified against the resolved scope before any item is created from it |
| Cache-derived items | Not created; the stored entry and its contained items keep their identity | The `CacheEntry` pair and each contained item's pair are verified; a mismatch follows TS-8 |
| Tool outputs | New `ContextItem`s are created only after the required tool authorization and security checks (TMG, CIS) | TS-5 entry verification |
| Handoff items | Existing items keep their identity | The receiving boundary verifies each item against the receiving scope; foreign items are never restamped |
| Derived items (compressor, pruner, deduplicator, reorderer) | The producer preserves the common verified pair of its inputs; inputs with different pairs are rejected | TS-5 output verification before release or persistence |
| Persisted context, checkpoints, reversibility records | Not re-created on restore | Stored identity is verified; execution-managed containers: see TS-3 and the register |

The concrete owners of the materialization, retrieval-creation and tool-result responsibilities are not established by any authoritative source (`SOURCE-GAP-EXECPLAN-47`).

**TS-8 — required outcomes**

| Condition | Required outcome | `RESTORE_ORIGINAL` / optimization fallback |
|---|---|---|
| Missing or unresolvable identity | Reject the request before content processing | Never |
| Request pair differs from the resolved scope | Reject the request | Never |
| Input item missing or with a mismatched pair, or a mixed-tenant collection | Reject the request; return no partial result | Never |
| Generated item missing or with a mismatched pair | Discard the invalid output and reject the request | Not by default. The original is not restored |
| Cache entry or contained item with a mismatched pair | `EC-028`: reject the entry, raise the critical security event, re-execute without the cached content (the request continues) | Not applicable |
| Execution-managed container whose organization cannot be verified | Behavior-bearing execution paths that require container-level organization verification stay blocked until a contractually valid organization binding is defined | Not applicable |
| Ordinary optimization failure that is not an isolation violation | The existing fallback of §22.2 may apply **only** when the context has already passed every applicable TS-5 check | Permitted under that condition only |

A security violation never uses `RESTORE_ORIGINAL` when the original context is unverified or mixed-tenant.

**TS-9 — audit by identity state**

| Identity state | Attribution | Recorded | Not recorded |
|---|---|---|---|
| Unresolved | None. Platform security audit capability (§27.4) only; never any tenant's stream | Permitted failure metadata, detecting responsibility, time, outcome, and a well-formed `request_id` if available | Claimed identifiers as identity, raw content, credentials, PII |
| Authenticated identity, mismatched request claim | The validated authenticated pair only | The above, plus which identifier kind mismatched (tenant, organization or both) | The claimed values; nothing is written to the claimed tenant's stream |
| Validated identity, offending item, collection, output, cache entry, handoff or persisted record | The validated pair | Operation, violation class, counts, safe opaque references (for example `item_id`) | Raw content, foreign tenant or organization identifiers, credentials, PII |

Whether a claimed identifier may be recorded as an explicitly untrusted, sanitized claim is not decided; the default is not to record it. Failure to record a mandatory security event never turns a rejected request into an admitted one: the request stays rejected, and no stage processes content. Event types, error codes and metric names are proposed in §23.4 and the edge-case entries and are not registered.

**TS-10 — conformance register by usage**

Status values: **CARRIES** (both identifiers present), **INHERITS** (scope inherited under §1.12, with enclosing contract, trusted source and enforcement stated), **NONCONFORMANT** (registered gap), **UNDEFINED** (schema referenced but not defined).

| Schema / usage | Status | Enclosing schema or operation | Trusted scope source | Enforcement mechanism | Gap / consequence / dependency |
|---|---|---|---|---|---|
| `ContextItem` (every usage) | CARRIES | — | Resolved scope at creation (TS-4a) | TS-5 | Producer owners per origin: `-47` |
| `ContextRetrievalRequest`, `PruningRequest`, `DeduplicationRequest`, `CompressionRequest`, `ReorderingRequest` | CARRIES (pair and `request_id`) | — | The claimed pair must equal the explicit `scope` input | Equality check at the operation boundary (TS-3, TS-5) | `schema_version`, `timestamp` and tracing fields absent: `-51` |
| `ContextRetrievalResult`, `PruningResult`, `DeduplicationResult`, `CompressionResult`, `ReorderingResult`, `AssembledContext`, `FreshnessValidationResult` | CARRIES (pair and `request_id`, echoed) | — | Echo of the verified request scope | Output verification before release (TS-5) | Same `-51` |
| `ContextSource` in `ContextItem.source` | INHERITS | `ContextItem` | The item's pair | Item verification (TS-5) | — |
| `ContextSource` in `AssembledContext.provenance_map` | INHERITS | `AssembledContext` | Its echoed pair | Output verification | — |
| `ContextSource` in `FreshnessViolation.source` | INHERITS | `FreshnessValidationResult` (`stale_items`) | Its echoed pair | Output verification | — |
| `ContextSource` argument of `check_data_access(source, auth)` (§21.2) | INHERITS | The operation call, accompanied by `auth: AuthenticationContext` | The `auth` pair | The access decision is made under the authenticated pair. It does not establish the source's own tenant ownership (TS-7) | — |
| `SecurityClassification` in `ControlPlaneRequest` | INHERITS | `ControlPlaneRequest` | The claimed pair, verified by TS-1 before content processing | TS-1 | — |
| `SecurityClassification` in `ContextItem` and in `CacheEntry` | INHERITS | Those schemas | Their pairs | TS-5 and cache identity check | — |
| `CompressionInvariant` in `PruningRequest` and `CompressionRequest` | INHERITS | The enclosing request | The request pair | Request-pair equality | — |
| `ContentRange` | INHERITS | `ReversibilityRecord.removed_ranges` | Per the enclosing `ReversibilityRecord` usage | Per that usage | Conformant only to the extent the enclosing usage is |
| `ReversibilityRecord` in `PruningResult` and `CompressionResult` | INHERITS | The enclosing result | The result pair | Output verification | — |
| `ReversibilityRecord` in `ContextMutation`, `ExecutionStateSnapshot`, `CheckpointRecord` | NONCONFORMANT (organization) | Execution-managed containers | None: `ExecutionHandle` carries tenant only | Tenant-only cross-check (TS-3) | `-50`; organization unverifiable at container level, so dependent behavior-bearing paths stay blocked; depends on `-40` |
| `ReversibilityRecord` in a standalone store (§22.3 recovery pointer) | NONCONFORMANT | None defined (§38 Q3 leaves persistence open) | None | None | `-51`; a persisted record read under another scope cannot be verified at record level; decision needed on whether the record itself carries the pair |
| `ContextExpansionRequest`, `ContextExpansionResponse` (§42.7) | INHERITS | The `request_expansion` operation | The explicit `scope` input (TS-3), with `auth` as the separate authenticated input | Item-pair verification and scope-bound `item_id` resolution before any content is read (TS-5, TS-6); mismatch returns `REFUSED(SCOPE_MISMATCH)` (TS-8) | Carries no pair of its own; the execution-managed-container organization limit of `-50` applies to the `ContextMutation` it records |
| `DependencyGraph` | CARRIES | — | The scope under which it was built | Scope input matched on every graph operation | — |
| `GraphNode`, `GraphEdge` | INHERITS | `DependencyGraph` | Its pair | Graph operations are scope-bound (TS-6) | — |
| `LogicalTaskContextSnapshot`, `ModelAdmittedContext`, `ContextMutation`, `ContextMutationResult`, `CheckpointRecord`, `ExecutionStateSnapshot` | NONCONFORMANT (organization; tenant by cross-check only) | Execution-managed containers | None | TS-3 tenant-only cross-check; items inside carry and are verified | `-50`; depends on `-40` |
| `MemoryEntry`, `MemoryRetrievalRequest` | CARRIES (after this correction) | — | Storage-time resolved scope | TS-7 | Legacy records, migration and storage implementation: `-48` |
| `CacheEntry` | CARRIES | — | Creation-time resolved scope | Identity check on every hit (`EC-028`) | — |
| `BudgetAllocationRequest`, `BudgetAllocation`, `OverflowAction`, `ImpactAnalysis`, `InvalidationResult`, `StaleCheckResult`, `SubAgentContextHandoff` | NONCONFORMANT | — | — | The operation's explicit `scope` input and per-item verification still apply | `-51` |
| `RetrievalEstimate`, `PruningEstimate`, `CompressionEstimate`, `RerankResult` | UNDEFINED | — | — | — | Pre-existing; not classified as conformant |
| Every other interface schema | NONCONFORMANT unless it carries the pair or is recorded above | — | — | — | `-51`; §1.12 is not narrowed by omission |

**Deferred universal fields.** The context-operation family remains nonconformant to `schema_version` (`conventions.md` §4.3, §5.1), `timestamp` (`conventions.md` §5.1) and `correlation_id`, `span_id` and `parent_span_id` (§1.10) while those fields are absent from its schemas (`SOURCE-GAP-EXECPLAN-51`). Carrying the identity pair and `request_id` is partial identity conformance. It is not full schema conformance, and no document or component may claim otherwise.

**Edge-case cross-reference (added Stage 4, 2026-12-21; reverse index only, no rule changed).** The rules above are exercised by `edge-cases.md` `EC-214`–`EC-222` and the `EC-028` amendment, and by the supplemental scenarios `SCN-TSC-001`–`010` (`scenario-matrix.md` §52): `EC-214` → TS-1, TS-2, TS-8, TS-9; `EC-215` → TS-1, TS-8, TS-9; §27.4; `EC-216` → TS-5, TS-8, TS-9; `EC-217` → TS-4, TS-5, TS-8, TS-9; `EC-218` → TS-3, TS-5, TS-7, TS-8, TS-10; `EC-219` → TS-7, TS-8; §16; `EC-220` → TS-3, TS-6, TS-8; `EC-221` → TS-4, TS-5, TS-7, TS-8; `EC-222` → TS-9; §27.4; EC-198; `EC-028 amendment` → TS-5, TS-7, TS-8, TS-10. The mapping is the one each scenario cites as its source requirements.

### 27.4 Platform Security Audit Capability (PROPOSED)

`AuditRecord` (§19.5) is attributed to a validated tenant and is queried per tenant (§21.3 item 7), and events must not cross tenant boundaries (§23.3). A security event whose identity cannot be validated therefore has no valid tenant destination. A platform-level security audit capability is required for such events.

Required properties (PROPOSED CONTRACT): durable; immutable (append-only, not deletable by tenants); access-controlled; **not tenant-queryable**; able to accept events that carry no tenant attribution; restricted to the permitted metadata of TS-9; never holding raw content, credentials or PII; replayable. Registry entries are proposed in §23.4.

Failure behavior: failure to record a mandatory security event never turns a rejection into an admission (TS-9).

Not defined here: the concrete mechanism, storage, access policy, retention and operator roles. No existing component is assumed to provide the capability, and no `INTF` identifier is allocated; allocation is deferred to the design and atomization of the capability (`SOURCE-GAP-EXECPLAN-49`).

---

## 28. Cost Accounting Interface

*Traceability: PS §8 (Token and Cost Accounting); PS §11 (AC-001–022, incl. AC-005); ARCH §27, §27.1; ARCH §32; CONV §14.1; OBJ-009; OBJ-011*

### 28.1 CostLedgerEntry

> **Correction (2026-09-23, AC-005 contract reconciliation):** `CostLedgerEntry` previously did not represent the complete ARCH §27.1 Standard Ledger Field model that PS §8 ("Required fields include"), SPEC §18.1 ("Required Ledger Fields") and CONV §14.1 ("carrying all standard ledger fields defined in ARCH §27.1") require. This was a frozen-source contract inconsistency, resolved by the documented precedence in CONV's header (Problem Statement > Engineering Specification > Architecture > Interfaces). The correction is additive:
> - **Canonical ledger representation:** the nine nested groups below (`input` … `quality`) are the canonical representation of the 58 ARCH §27.1 Standard Ledger Fields. Each group corresponds to one §27.1 group (INPUT, OUTPUT, CACHE, MODEL, TOOLS, WORKFLOW, COST, PERFORMANCE, QUALITY). Each member is the lower_snake_case suffix of its §27.1 `category.field` identifier; the logical §27.1 name is recorded beside every member.
> - **Existing fields retained unchanged:** all 29 pre-existing fields (identity, TOKEN ECONOMY, COST, ATTRIBUTION) are retained for interface compatibility. **None of them is declared equivalent to, an alias of, or a replacement for any §27.1 field**, because no authoritative source establishes such a correspondence. Similar names (e.g. `net_savings` / `cost.net_savings`) and ARCH §27.3 formula terms do not establish equivalence.
> - **Types:** CONV §3.6 (token counts `integer`; monetary amounts `float` in `currency`) and CONV §5.2 (`tokens_*` → `integer`; `cost_*`/`*_cost`/`*_savings` → `float` with `currency` context; `score` → `float` in `[0.0, 1.0]`; `latency_ms` → `integer` milliseconds) type 36 members. §5.2's rules are applied to the §27.1 logical name, and the `latency_ms` rule is read as applying to fields whose name ends in `latency_ms`. The other 22 members, originally `SOURCE-UNRESOLVED`, are typed by explicit human operator decisions **HD-1 to HD-3** (marked `[HD-n]` in the schema; see "Resolved decisions" below). No enum, object, or domain type is invented; in particular, `model.reasoning_budget` is a `string` and does **not** reuse `OptimizationPlan.reasoning_budget`'s enum.
> - **Availability and `unverified` (HD-4):** PS §8 and SPEC §18.1 qualify two fields as "where available": "Reasoning tokens where available" and "Tool cost where available". **Only** those two members, `model.reasoning_tokens` and `cost.tool`, are nullable (`| null`, per CONV §5.4: "`null` means the field is applicable but has no value in this context"). A `null` in either of them does **not**, by itself, make the entry `unverified`. Every other member is non-nullable and must carry a measured value. A non-nullable member that cannot be measured is a **measurement verification failure**: the entry is marked `unverified` (`verified = false`), alongside accounting failures under CONV §14.4. An unavailable measurement is never presented or counted as a measured value.

```
CostLedgerEntry {
  entry_id:        string
  request_id:      string
  tenant_id:       string
  organization_id: string
  agent_id:        string | null
  session_id:      string | null
  task_id:         string
  timestamp:       ISO8601 string

  // TOKEN ECONOMY
  baseline_input_tokens:      integer
  baseline_output_tokens:     integer
  actual_input_tokens:        integer
  actual_output_tokens:       integer
  cached_tokens:              integer
  tokens_avoided_by_pruning:  integer
  tokens_avoided_by_cache:    integer
  tokens_avoided_by_early_exit: integer
  optimizer_overhead_tokens:  integer

  // COST
  baseline_cost:      float
  actual_cost:        float
  cached_cost_saved:  float
  optimizer_cost:     float
  gross_savings:      float
  net_savings:        float
  net_savings_pct:    float

  // ATTRIBUTION
  savings_by_stage: map<string, float>    // stage_id -> savings
  currency:         string
  pricing_version:  string
  model_id:         string
  provider_id:      string

  // ---- CANONICAL ARCH §27.1 STANDARD LEDGER FIELDS (nested, category-preserving) ----
  // Member name = lower_snake_case suffix of the §27.1 identifier shown in each comment.

  input: {                                   // §27.1 INPUT
    raw_input:          integer              // tokens.raw_input
    sanitized:          integer              // tokens.sanitized
    query_compressed:   integer              // tokens.query_compressed      (AC-005: compressed)
    context:            integer              // tokens.context
    retrieved:          integer              // tokens.retrieved             (AC-005: retrieved)
    pruned:             integer              // tokens.pruned
    deduplicated:       integer              // tokens.deduplicated
    context_compressed: integer              // tokens.context_compressed    (AC-005: compressed)
    cached_input:       integer              // tokens.cached_input          (AC-005: cached)
    uncached_input:     integer              // tokens.uncached_input
  }

  output: {                                  // §27.1 OUTPUT
    raw_output:         integer              // tokens.raw_output
    optimized_output:   integer              // tokens.optimized_output
    truncated:          integer              // tokens.truncated
    expanded_retry:     integer              // tokens.expanded_retry
  }

  cache: {                                   // §27.1 CACHE
    exact_hits:         integer              // cache.exact_hits  [HD-1]
    semantic_hits:      integer              // cache.semantic_hits  [HD-1]
    misses:             integer              // cache.misses  [HD-1]
    writes:             integer              // cache.writes  [HD-1]
    reads:              integer              // cache.reads  [HD-1]
    cacheable_tokens:   integer              // cache.cacheable_tokens
    reused_tokens:      integer              // cache.reused_tokens          (AC-005: reused)
  }

  model: {                                   // §27.1 MODEL
    selected:           string               // model.selected  [HD-2]
    candidate:          string               // model.candidate  [HD-2]
    routing_decision:   string               // model.routing_decision  [HD-2]
    escalation:         boolean              // model.escalation  [HD-2]
    reasoning_budget:   string               // model.reasoning_budget  [HD-2]
    reasoning_tokens:   integer | null       // model.reasoning_tokens       (PS §8: "where available")
  }

  tools: {                                   // §27.1 TOOLS
    calls_attempted:    integer              // tools.calls_attempted  [HD-1]
    calls_avoided:      integer              // tools.calls_avoided  [HD-1]
    output_tokens:      integer              // tools.output_tokens
    filtered_tokens:    integer              // tools.filtered_tokens
    cached_calls:       integer              // tools.cached_calls  [HD-1]
  }

  workflow: {                                // §27.1 WORKFLOW
    steps_planned:      integer              // workflow.steps_planned  [HD-1]
    steps_executed:     integer              // workflow.steps_executed  [HD-1]
    steps_skipped:      integer              // workflow.steps_skipped  [HD-1]
    early_exits:        integer              // workflow.early_exits  [HD-1]
    retries:            integer              // workflow.retries  [HD-1]
  }

  cost: {                                    // §27.1 COST  (float amounts in `currency`, CONV §3.6/§5.2)
    input:              float                // cost.input
    output:             float                // cost.output
    cache:              float                // cost.cache
    compression:        float                // cost.compression
    tool:               float | null         // cost.tool                    (PS §8: "where available")
    total_optimized:    float                // cost.total_optimized
    baseline_estimated: float                // cost.baseline_estimated
    net_savings:        float                // cost.net_savings
    savings_pct:        float                // cost.savings_pct  (ARCH §27.3: Net Savings / Baseline Cost x 100 — a percentage, no currency)
  }

  performance: {                             // §27.1 PERFORMANCE
    e2e_latency_ms:         integer          // perf.e2e_latency_ms
    ttft_ms:                integer           // perf.ttft_ms  (milliseconds)  [HD-3]
    model_latency_ms:       integer          // perf.model_latency_ms
    compression_latency_ms: integer          // perf.compression_latency_ms
    cache_latency_ms:       integer          // perf.cache_latency_ms
    tool_latency_ms:        integer          // perf.tool_latency_ms
  }

  quality: {                                 // §27.1 QUALITY
    correctness_score:      float            // quality.correctness_score    ([0.0, 1.0], CONV §5.2)
    relevance_score:        float            // quality.relevance_score      ([0.0, 1.0], CONV §5.2)
    schema_compliance:      boolean           // quality.schema_compliance  [HD-3]
    semantic_preservation:  float             // quality.semantic_preservation  ([0.0, 1.0])  [HD-3]
    user_task_score:        float            // quality.user_task_score      ([0.0, 1.0], CONV §5.2)
    safety_validation:      boolean           // quality.safety_validation  [HD-3]
  }
}
```

**AC-005 coverage:** every AC-005 category is distinctly representable through the canonical groups.

| AC-005 category | Representation | Basis |
|---|---|---|
| cached | `input.cached_input` | Explicit — §27.1 `tokens.cached_input` |
| compressed | `input.query_compressed`, `input.context_compressed` | Explicit — §27.1 names contain "compressed" |
| retrieved | `input.retrieved` | Explicit — §27.1 `tokens.retrieved` |
| reused | `cache.reused_tokens` | Explicit — §27.1 `cache.reused_tokens` |
| removed | `input.pruned`, `input.deduplicated`, `output.truncated` | Semantic — no §27.1 field is named "removed" |
| generated | `output.raw_output`, `output.optimized_output` | Semantic — no §27.1 field is named "generated" |

**Resolved decisions** *(originally recorded as open decisions; resolved 2026-09-23 by explicit human operator decisions HD-1 to HD-4 during `REM-P0.1.B-01`, promoted into this contract as DB-2)*:
- **OD-28.1-A — unresolved types → CLOSED.** The 22 members no authoritative source typed are now typed as follows. CONV §3.6/§5.2 still cover only token counts, monetary/savings amounts, scores and `latency_ms`, and same-named fields in other schemas were not used as type evidence.
  - **HD-1:** the 13 counters are `integer` non-negative event/step counts — `cache`: `exact_hits`, `semantic_hits`, `misses`, `writes`, `reads`; `tools`: `calls_attempted`, `calls_avoided`, `cached_calls`; `workflow`: `steps_planned`, `steps_executed`, `steps_skipped`, `early_exits`, `retries`. A measured zero is a legitimate measured value.
  - **HD-2:** `model.selected`, `model.candidate`, `model.routing_decision` (a provider/model-neutral decision label; no routing enum) and `model.reasoning_budget` are `string`; `model.escalation` is `boolean` (whether escalation occurred). The `OptimizationPlan.reasoning_budget` enum `{LOW, MEDIUM, HIGH, MAX}` is **not** reused.
  - **HD-3:** `performance.ttft_ms` is `integer` milliseconds; `quality.semantic_preservation` is a `float` score in `[0.0, 1.0]`; `quality.schema_compliance` and `quality.safety_validation` are `boolean` validation outcomes, not scores.
- **OD-28.1-B — availability vs. `unverified` → CLOSED (HD-4).** Only `model.reasoning_tokens` and `cost.tool` are nullable, and a `null` there does not by itself make the entry `unverified` ("measurement not available for a where-available field" ≠ "accounting verification failed"). `unverified` / `verified = false` is reserved for an actual accounting failure (CONV §14.4) or a measurement verification failure, meaning a non-nullable member that cannot be measured.
- **Unmeasurable non-nullable members (DB-1, the approved `REM-P0.1.B-01` design).** Such a member may hold a placeholder (`0` / `0.0` / `false` / `"unknown"`) **only** in an entry marked `verified = false`. The placeholder is never presented, reported, or counted as a measured value (root rule 5; CONV §14.4).
- **Consumption by the evaluation layer (execution-plan v1.0.11 / DB-3; operator decision D-A).** `BaselineEvaluationRecord` (§18) consumes the retained `baseline_cost`, the PERFORMANCE-group `performance.e2e_latency_ms`, and `currency` and `entry_id`, under mappings declared by the operator (§18 notes). Only `verified = true` entries are consumable. This declares no retained field equivalent to, or an alias of, any §27.1 field (the rule above is unchanged), adds no field to `CostLedgerEntry`, and does not add `verified` to the schema block above: `verified` remains described in prose (this section; CONV §14.1 item 4) and is carried by the ledger entry record itself, although the INTF-047 schema block above does not declare it. That absence is recorded as `SOURCE-GAP-EXECPLAN-14` (open; adding it is not authorized here).

> **Extended ledger economics have no interface carrier (Stage 4, 2026-12-21; new gap `INTF-LEDGER-EXT`).** `CostLedgerEntry` (INTF-047) carries the 58 fields of `architecture.md` §27.1. `architecture.md` §27.2 names 38 further ledger fields (37 beyond §27.1; one repeats a §27.1 field; the per-field disposition is in §28.1.1) (optimization, outcome, context, agent and cache economics, for example `outcome.cost_per_successful_outcome`, `context.utility_per_token`, `agent.tool_call_roi`, `cache.miss_causes`), and `AC-020`, `OBJ-026` and the observability dashboards cite them. No schema in this document carries them: a search of `interfaces.md` finds none of those names. Whether they belong in `CostLedgerEntry` (a MAJOR change under §24.1), in a separate economics record, or are derived at report time is not stated by any source and is not decided here; no field is added. The metrics that depend on them are listed in `observability.md` §7.1. Registered, not resolved.

#### 28.1.1 Disposition of the `architecture.md` §27.2 extended ledger fields (Stage 4, 2026-12-21; refines `INTF-LEDGER-EXT`)

`architecture.md` §27.2 names 38 fields and gives no type, unit, optionality, provenance or formula for any of them; this table therefore cannot state those, and invents none. One of the 38 (`cache.cacheable_tokens`) repeats a §27.1 field, so 37 are extended. Codes: **HOME** means an existing schema carries a field of the same or evident meaning under another name or in another structure (no alias is declared, §28.1 D-2, and equivalence is stated only where the schema says so); **DERIVABLE** means the inputs are carried but no source states the formula; **NO HOME** means neither a field nor a derivation exists.

| §27.2 field | Code | Existing home or reason |
|---|---|---|
| `optim.compute_cost` | HOME elsewhere | `NetOptimizationValue.optimization_compute_cost` (§43.14) |
| `optim.latency_ms` | HOME elsewhere | `NetOptimizationValue.added_latency_ms` |
| `optim.token_usage` | NO HOME | none |
| `optim.calls` | NO HOME | none |
| `optim.gross_inference_savings` | HOME elsewhere | `NetOptimizationValue.inference_cost_saved` (that "gross" equals it is not stated) |
| `optim.net_inference_savings` | DERIVABLE | `NetOptimizationValue` fields with the `architecture.md` §27.3 Net Savings formula |
| `optim.net_savings_pct` | HOME elsewhere | `cost.savings_pct` (INTF-047), `EvaluationRun.net_savings_pct`, `SubAgentResultHandoff.net_savings_pct` (scope-specific; equivalence not declared) |
| `optim.breakeven_reuse_count` | NO HOME | none |
| `optim.breakeven_cache_hit_count` | NO HOME | none |
| `outcome.cost_per_successful_outcome` | NO HOME | none; needs a definition of "successful outcome" (QG-002 has no field) |
| `outcome.tokens_per_successful_outcome` | NO HOME | none; same prerequisite |
| `outcome.cost_per_coding_task` | NO HOME | none; same prerequisite and a task boundary |
| `outcome.cost_per_agent_workflow` | NO HOME | none; `workflow.*` counts steps, not cost per workflow |
| `outcome.cost_per_verified_answer` | NO HOME | none; needs a "verified" definition distinct from ledger `verified` |
| `context.utility_per_token` | HOME elsewhere | `ContextItem.utility_score` (composite relevance x density x authority / cost; per-token equivalence not stated) |
| `context.freshness_score` | HOME elsewhere | `ContextItem.freshness_score`, `CacheEntry.freshness_score` (same name) |
| `context.roi` | NO HOME | none (the OI-004 context ROI is defined conceptually in Problem Statement §33 as Context Utility / Context Cost, formula configurable; no schema carries it) |
| `context.cacheability_score` | NO HOME | none |
| `context.reuse_probability` | HOME elsewhere | `CacheEntry.reuse_probability` (cache level) |
| `context.compression_benefit` | DERIVABLE | `tokens.context` against `tokens.context_compressed`; formula not stated |
| `context.recovery_cost` | NO HOME | none |
| `agent.cost_per_iteration` | HOME elsewhere | `AgentIterationReport.cost_this_iteration` |
| `agent.info_gain_per_iteration` | HOME elsewhere | `AgentIterationReport.information_gained` |
| `agent.state_change_per_iteration` | HOME elsewhere | `AgentIterationReport.state_change` |
| `agent.progress_per_token` | DERIVABLE | `AgentProgress.objective_completion_pct` and `AgentIterationReport.tokens_consumed`; formula not stated |
| `agent.tool_call_roi` | HOME elsewhere | `ToolInvocationEstimate.roi` (a pre-call estimate; no realized-ROI field) |
| `agent.subagent_roi` | HOME elsewhere | the sub-agent cost block with `roi` in §12.2 (`SubAgentResultHandoff`) |
| `agent.avoided_model_calls` | NO HOME | none |
| `agent.avoided_tool_calls` | HOME elsewhere | `tools.calls_avoided` (INTF-047) |
| `cache.cacheable_tokens` | DUPLICATE | duplicate of the §27.1 field of the same name (INTF-047 carries it) |
| `cache.cached_tokens` | DERIVABLE | `tokens.cached_input`, `cache.reused_tokens` (relation not stated) |
| `cache.hit_rate` | HOME elsewhere | `control_plane.cache.hit_rate` (§19.2); derivable from `cache.exact_hits`, `cache.semantic_hits`, `cache.misses` |
| `cache.miss_causes` | HOME elsewhere | `CacheLookupResult.miss_reason` (`CacheMissReason`) per lookup; an aggregate breakdown is derived |
| `cache.write_cost` | HOME elsewhere | `CacheEntry.write_cost` |
| `cache.read_cost` | HOME elsewhere | `CacheEntry.read_cost` |
| `cache.break_rate` | NO HOME | none |
| `cache.reuse_count` | HOME elsewhere | `CacheEntry.access_count` (equivalence not stated) |
| `cache.roi` | NO HOME | none |

**Totals (38):** HOME 18, DERIVABLE 4, NO HOME 15, DUPLICATE 1. **Reading:** most extended fields are per-decision or aggregate quantities that already live in decision-level structures (`NetOptimizationValue`, `CacheEntry`, `AgentIterationReport`, `ContextItem`), not per-request ledger columns. Adding all 37 to `CostLedgerEntry` would be a MAJOR change (§24.1) and is **not** done. **Recommendation (one, not adopted):** keep `CostLedgerEntry` at the 58 §27.1 fields; treat §27.2 as a reporting catalogue computed by the cost reporter (§28.2) from carried inputs and decision-level records; and give the 15 NO HOME fields a definition (meaning, unit, producer) before any carrier is chosen, starting with the five `outcome.*` fields, which all depend on one undefined notion, "successful outcome". Producer/consumer note: `REM-P0.1.B-04` still evidences only 10 of the 58 §27.1 fields from real inputs, so none of these derived quantities can be produced as verified today.

**Recommended placement of the 15 NO HOME fields (Stage 4 continuation 3; Architect-level recommendation, not adopted; no field added).** A search of `cache-strategy.md`, `optimization-catalog.md`, `agent-optimization.md`, `quality-gates.md` and `eval.md` finds no definition of any of the 15 beyond the name in `architecture.md` §27.2 (the only mentions are in `observability.md`, which cites the names). Placement therefore follows the semantic owner, and every group is gated on a definition first:

| Group | Fields | Semantic owner and lifecycle | Recommended home | Prerequisite |
|---|---|---|---|---|
| Optimizer self-metering | `optim.token_usage`, `optim.calls` | Self-Protection Controller metering of the optimizer's own model calls (§43.8 `consumed_units`); per request | The per-execution measurement record (`REM-P0.1.B-03`, non-canonical, in-memory) feeding `cost.compression`; not a `CostLedgerEntry` column | A unit and a definition of "optimizer call" vs a pipeline stage |
| Cache economics | `optim.breakeven_reuse_count`, `optim.breakeven_cache_hit_count`, `cache.break_rate`, `cache.roi` | Cost reporter, computed over many requests from `CacheEntry.write_cost`/`read_cost`/`access_count`; not per request | A derived report from §28.2 `CostReporter`, never stored per entry | A formula for break-even and for ROI; what a cache "break" is (provider prefix invalidation or entry invalidation is unstated) |
| Outcome economics | `outcome.cost_per_successful_outcome`, `outcome.tokens_per_successful_outcome`, `outcome.cost_per_coding_task`, `outcome.cost_per_agent_workflow`, `outcome.cost_per_verified_answer` | Cost reporter, over a task or workflow that spans several requests; owner of the "outcome" notion is not named | A derived report keyed by a task or workflow identifier; a per-request ledger entry cannot hold a cross-request quantity | A definition of "successful outcome", "verified answer" and the task boundary; a grouping key on the request (§14 dimension) |
| Agent savings | `agent.avoided_model_calls` | Agent loop (`AL-006` early exit, `AL-002`) and cache hits; per execution | The `workflow` group (a new optional `INTF-047` field would be a MAJOR change under §24.1) or a derived count from `AGENT_EARLY_EXIT` and `CACHE_HIT` events | What counts as an avoided call (a counterfactual baseline) |
| Context economics | `context.roi`, `context.cacheability_score`, `context.recovery_cost` | Context optimization (OI-004 context ROI, cache-aware assembly, reversibility CL-004); per context item | Optional fields on `ContextItem` beside `utility_score` and `freshness_score` (an optional addition is MINOR under §24.1), not the ledger | Definitions and formulas; the tenant-scope pair already on `ContextItem` covers attribution |

**Cross-cutting checks applied.** Tenant attribution: every home above is tenant-first (`ContextItem`, the measurement record and the reporter all key by tenant). Retention: a derived report stores nothing, so it adds no retention class; a `ContextItem` field follows the item's lifecycle; a new ledger column would inherit the 3-year minimum retention and the erasure conflict (`CONTRA-RETENTION-ERASURE`). Idempotency: derived reports are recomputable; the per-request measurement record is idempotent by `(tenant_id, request_id)`. Privacy: none of the 15 is personal data by name, but grouping by task or workflow can become one. Conclusion: none of the 15 should be added to `CostLedgerEntry`; the row stays PARTIALLY CLOSED until the definitions exist.

### 28.2 Cost Reporting Interface

```
interface CostReporter {
  get_request_cost(request_id: string, tenant_id: string)           -> CostLedgerEntry | null
  get_session_cost(session_id: string, tenant_id: string)           -> SessionCostSummary
  get_tenant_cost(tenant_id: string, period: DateRange)             -> TenantCostSummary
  get_cost_breakdown_by_stage(request_id: string, tenant_id: string) -> map<string, float>

  // P0 realization (execution-plan v1.0.11 / DB-3): only get_request_cost is realized (control_plane/accounting/,
  // REM-P0.2.B-02); the consumption rule (all matching entries for the tenant+request are counted first, exactly one is required, and that entry must then be verified: a human contract decision of 2026-09-25) is in the §18 P0 realization notes.
  // SessionCostSummary, TenantCostSummary and DateRange are used above but are not defined in this document;
  // the methods that use them are not realized at P0.
}
```


---

## 29. Decision Explanation Interface

*Traceability: PS §33 (OI-001–005); ARCH §14; OBJ-012*

### 29.1 ExplanationRecord

```
ExplanationRecord {
  explanation_id: string
  request_id:     string
  plan_id:        string
  tenant_id:      string
  timestamp:      ISO8601 string

  optimization_summary:  string
  decision_rationale:    DecisionRationale
  stages_applied:        StageExplanation[]
  stages_skipped:        SkippedStage[]
  cost_breakdown:        CostLedgerEntry
  quality_impact_summary: QualityImpactSummary
  policy_constraints:    string[]
  model_routing_rationale: RoutingRationale
}

StageExplanation {
  stage_id:                string
  stage_display_name:      string
  technique:               string
  tokens_before:           integer
  tokens_after:            integer
  tokens_removed:          integer
  optimization_cost:       float
  quality_delta_estimate:  float
  confidence:              float
  fallback_triggered:      boolean
  fallback_reason:         string | null
  rationale:               string
}

QualityImpactSummary {
  overall_quality_delta:  float
  degradation_detected:   boolean
  degradation_stages:     string[]
  validation_passed:      boolean
  validators_run:         string[]
  confidence:             float
}

RoutingRationale {
  selected_model_id:       string
  selected_provider_id:    string
  evaluated_models:        ModelEvaluationSummary[]
  routing_signals_used:    map<string, any>
  estimated_cost_delta:    float
  estimated_quality_delta: float
}

ModelEvaluationSummary {
  model_id:           string
  provider_id:        string
  score:              float
  rejection_reason:   string | null
  estimated_cost:     float
  estimated_quality:  float
}
```

---

## 30. Contract Testing

*Traceability: PS §24 (NFR-010); ARCH §34*

### 30.1 Contract Test Requirements

Every interface defined in this document MUST have a corresponding contract test suite that:
1. Validates all REQUIRED fields
2. Validates type constraints
3. Validates enum values
4. Tests backward compatibility with previous MINOR version
5. Tests idempotency (same input = same output, or graceful dedup)
6. Tests fallback behavior (force stage failure; verify fallback)
7. Tests tenant isolation (cross-tenant access attempt must fail)
8. Tests policy enforcement (blocked operation returns OPT-2xxx)

### 30.2 Contract Test Interface

```
interface ContractTestRunner {
  run_schema_tests(interface_id: string, schema_version: string)    -> ContractTestResult
  run_compatibility_tests(from_version: string, to_version: string) -> CompatibilityTestResult
  run_isolation_tests(tenant_a: string, tenant_b: string)           -> IsolationTestResult
  run_idempotency_tests(interface_id: string)                       -> IdempotencyTestResult
  run_fallback_tests(stage_id: string)                              -> FallbackTestResult
}

ContractTestResult {
  interface_id:     string
  schema_version:   string
  tests_run:        integer
  tests_passed:     integer
  tests_failed:     integer
  failures:         ContractTestFailure[]
  timestamp:        ISO8601 string
}

ContractTestFailure {
  test_id:       string
  test_name:     string
  failure_type:  enum { SCHEMA, COMPATIBILITY, ISOLATION, IDEMPOTENCY, FALLBACK }
  message:       string
  expected:      any
  actual:        any
}
```

### 30.3 Consumer-Driven Contract Tests

Every consumer of an interface (e.g., adapter, optimizer module, agent framework adapter) MUST publish a pact describing its expectations. The producer MUST satisfy all published consumer pacts before a version is promoted.

---

## 31. Non-Functional Interface Requirements

*Traceability: PS §24 (NFR-001–013); ARCH §35*

### 31.1 Performance Budget per Stage

| Stage Class | Max Overhead Latency | Max Overhead Tokens | Notes |
|---|---|---|---|
| Request schema validation and identity/scope resolution (pre-pipeline; budget carried over unchanged from the former `T0.x — Normalization` label, not re-derived; `conventions.md` §16.2 latency table) | < 10 ms | 0 | Pure parsing; no LLM |
| T1.x — Context Ops | < 50 ms | < 500 | LLM-free by default |
| T1.6 exact cache lookup (formerly `T2.x — Cache Lookup`; budget carried over unchanged) | < 20 ms | 0 | Must not slow hot path |
| T1.7 Semantic Cache (formerly `T2.x — Semantic Cache`; budget carried over unchanged) | < 100 ms | 0 | Embedding lookup |
| OI.x — Decision | < 30 ms | < 200 | Policy evaluation |
| CE.x — Reordering | < 30 ms | 0 | Sort only |
| T0.1 Model Router (formerly `T3.x — Routing`; budget carried over unchanged) | < 20 ms | 0 | Profile lookup |
| TE.x — Tool Selection | < 50 ms | 0 | Registry lookup |
| QV.x — Validation | < 200 ms | < 1000 | Configurable |
| AL.x — Loop control | < 10 ms | 0 | Pure evaluation |
| Total budget | < 500 ms | < 2000 | End-to-end optimizer |

### 31.2 Availability Requirements

| Tier | Component | SLA |
|---|---|---|
| Critical | Core request path (T0.x → T3.x) | 99.9% |
| High | Cache (T1.6/T1.7; formerly `T2.x`), Memory (CL-006) | 99.5% |
| Standard | Evaluation (EL.x), Reporting (AC.x) | 99.0% |
| Best-effort | Policy Learning (EL-004) | 95.0% |

### 31.3 Throughput Requirements

| Workload | Minimum Throughput |
|---|---|
| Interactive single-tenant | 100 req/s |
| Batch multi-tenant | 1000 req/s |
| Telemetry event bus | 50,000 events/s |
| Audit log write | 10,000 records/s |

### 31.4 Data Retention

| Data Type | Minimum Retention | Maximum Retention |
|---|---|---|
| Audit records | 7 years | Unlimited |
| Cost ledger | 3 years | Unlimited |
| Optimization trace | 90 days | Configurable |
| Cache entries | Per TTL | Per policy |
| Memory (TURN layer) | Session lifetime | Configurable |
| Reversibility records | 24 hours | Configurable |
| Policy version history | 5 years | Unlimited |

> **Conventions Appendix C rows (Stage 4 continuation 8, `AUD-A12`).** `conventions.md` Appendix C repeats this table and adds three rows that it lacks: deletion propagation reports (DGE) 3 years minimum; approval records (HAG) 7 years minimum, audit-equivalent; checkpoint records (CPM) 24 hours default TTL, configurable per workflow criticality. The shared seven rows agree. The additions do not contradict this table: the checkpoint figure matches `CheckpointRecord.expires_at` (§42.4, default 24 hours, citing this section), and approval records are `AuditRecord`s (§19.5) and so already fall under its 7-year row. This table is the higher-precedence source (`conventions.md` header); it is a minimum list, not an exhaustive one, and the three rows are conventions-level additions. The checkpoint row is subject to the open decision below.

> **Retention versus erasure for the cost ledger and other `DataSurface` classes (Stage 4, 2026-12-21; new gap `CONTRA-RETENTION-ERASURE`).** `DataSurface` (§43.2) lists `LEDGER`, `TRACE` and `CHECKPOINT` among the seven surfaces that `SEC-013` erasure propagation must clear (`security.md` §26), yet this table sets minimum retention of 3 years for the cost ledger and 90 days for traces, and the ledger is append-only (`conventions.md` §14.1). `security.md` §26 reconciles the conflict **only for `AuditRecord`** (immutable, outside `DataSurface`) and says nothing about the ledger's minimum retention. The sources therefore do not say whether an erasure request overrides a minimum retention period, whether a ledger entry is deleted, anonymized in place (its tenant and user attribution removed) or exempt, or what a retained-but-erased record may contain; the ledger entry carries tenant, user and workflow attribution, so the question is not vacuous. This is a compliance-policy decision (`SOURCE-GAP-ARCH-01` already leaves the regulatory regime deployment-specific), left to the Product Owner. **Recommendation (not adopted):** treat a minimum retention as a floor that erasure cannot lower for records needed for financial or audit accountability, and satisfy erasure for those classes by irreversible removal of personal attribution fields while keeping the cost fields, with the choice per class recorded in policy; the capacity effect is in `SCALING.md` §46.1. Until decided, no implementation may delete or silently retain a ledger, trace or checkpoint record in response to an erasure request without surfacing it as pending (`security.md` Algorithm L reports `surfaces_pending`).

---

## 32. Reference Data Flows

### 32.1 Happy Path: Coding Agent Request

```
[Coding Agent]
    |-- DeveloperAgentRequest -->
[T0: Normalization]
    |-- ControlPlaneRequest -->
[OI: Optimization Decision]
    |-- OptimizationPlan -->
[T2: Cache Lookup]
    |-- CacheLookupResult (MISS) -->
[CE: Context Engine]
    |-- Dep Graph + Budget Allocation -->
[T1: Context Ops]
    |-- Prune(compiler errors, symbols) -->
    |-- Dedup(files, tool outputs) -->
    |-- Reorder(anti-lost-in-middle) -->
    |-- CompressionResult -->
[TE: Tool Selection]
    |-- relevant tools only (minimized schemas) -->
[T3: Model Routing]
    |-- ModelRoutingResult -->
[LLM Provider]
    |-- LLMInvocationResult -->
[QV: Validation]
    |-- ValidationResult (PASS) -->
[T2: Cache Write]
    |-- CacheWriteResult -->
[AC: Cost Accounting]
    |-- CostLedgerEntry -->
[OBS: Telemetry]
    |-- Spans + Metrics + Events -->
[Coding Agent]
    <-- OptimizedResponse
```

### 32.2 Semantic Cache Hit Flow

```
[Agent] --> ControlPlaneRequest
[T2: Semantic Cache] --> CacheLookupResult (HIT, similarity=0.97)
  AUTH CHECK: auth_check_passed=true
  FRESHNESS CHECK: freshness_valid=true
  TENANT CHECK: tenant_id matches
  POLICY CHECK: cache_allowed=true
[T2] --> CacheEntry.content returned directly
[AC] --> CostLedgerEntry (tokens_avoided_by_cache recorded)
[OBS] --> CACHE_HIT event emitted
[Agent] <-- cached response (no LLM call)
```

### 32.3 Sub-Agent Delegation Flow

```
[Parent Agent] --> AgentIterationReport (next_action = SPAWN_SUBAGENT)
[AL: Loop Controller]
  SubAgentSpawnDecision: value_to_cost_ratio > threshold
[AL] --> SubAgentSpawnRequest (delegated_context = SubAgentContextHandoff)
  // CRITICAL: full_transcript_excluded = true; only key findings passed
[Child Agent] --> optimize independently (new ControlPlaneRequest)
[Child Agent] --> SubAgentResultHandoff
[AL: Aggregator] --> AggregatedResult --> CompressedAgentResult
[Parent Agent] receives compressed findings; continues
[AC] records: parent_cost + child_cost + coordination_latency
```

### 32.4 Model Cascade Flow

```
[T3: Routing] --> first_tier_model (claude-haiku-3-5)
[LLM] --> LLMInvocationResult
[QV: Validation] --> confidence < cascade_trigger.min_confidence_required
[T3: Cascade] --> MODEL_ESCALATED event
  from_model: claude-haiku-3-5
  to_model: claude-sonnet-4-5
[LLM] --> LLMInvocationResult (second tier)
[QV: Validation] --> PASS
[AC] records marginal_model_value = quality_gain / additional_cost
```

---

## 33. Interface Anti-Patterns

The following patterns are **explicitly prohibited** in any interface implementation:

| Anti-Pattern | Prohibition | Correct Approach |
|---|---|---|
| Provider field in core schema | PROHIBITED | Use `provider_hints: map<string, any>` |
| Framework-specific import in optimizer | PROHIBITED | Use adapter interface |
| PII in log fields | PROHIBITED | Redact via `PIIClassifier` before logging |
| Cross-tenant cache key | PROHIBITED | Always include `tenant_id` in cache key |
| Blocking optimization stage | PROHIBITED | All stages must be fail-open (except security) |
| Non-idempotent cache write | PROHIBITED | Always use `idempotency_key` |
| Missing `tokens_avoided` metric | PROHIBITED | Always report 0 if none |
| Missing `request_id` in any response | PROHIBITED | Propagate from request |
| Hard-coded model name in optimizer | PROHIBITED | Read from `ModelProfileRegistry` |
| Serving memory cross-tenant | PROHIBITED | `tenant_id` filter enforced at storage |
| Deleting audit records | PROHIBITED | Audit records are immutable |
| Raw credentials in interface fields | PROHIBITED | Reference by secret handle only |
| Caching mutable data without TTL | PROHIBITED | TTL required for all cache entries |
| Full conversation replay to sub-agent | PROHIBITED | Use `SubAgentContextHandoff` |

---

## 34. Traceability

### 34.1 Problem Statement Traceability

| PS Section / Requirement | Interface Section(s) |
|---|---|
| PS §1 — Core objectives | §1, §31 |
| PS §2 — Optimization domains | §2, §4, §5 |
| PS §4 — Integration modes | §2.1, §11, §13, §14 |
| PS §4A — Generic LLM | §2, §3, §7 |
| PS §4B — Agentic / multi-agent | §11, §12 |
| PS §4C — Dev / coding agents | §13 |
| PS §4D — Sub-agents | §12 |
| PS §4E — RAG | §15 |
| PS §4F — MCP / tool-enabled | §10, §14 |
| PS §6.1 — Model routing | §9 |
| PS §6.7 — Exact cache | §6 |
| PS §6.8 — Semantic cache | §6 |
| PS §6.9 — Retrieval-augmented context | §5.2, §15 |
| PS §6.14 — Deduplication | §5.4 |
| PS §6.15 — Pruning | §5.3 |
| PS §6.16 — Compression | §5.5 |
| PS §6.20 — Agent loop control | §11.3 |
| PS §6.21 — Tool selection | §10 |
| PS §6.22 — Tool result caching | §6, §10.2 |
| PS §6.23 — Model cascade | §9.2 |
| PS §9 — Quality validation | §17 |
| PS §10 — Security / governance | §20, §21 |
| PS §11 — Cost accounting | §28 |
| PS §12 — Observability | §19 |
| PS §13 — Provider adapters | §7, §8 |
| PS §14 — Evaluation | §18 |
| PS §17 — Provider neutrality | §1.1, §7, §8 |
| PS §18 — Model profiles | §8 |
| PS §23 — Compliance | §20, §21, §27 |
| PS §24 — NFRs | §31 |
| PS §32 — Multi-tenancy | §27 |
| PS §33 — OI requirements | §3, §29 |
| PS §34 — CL requirements | §5, §16 |
| PS §51 — Dynamic execution state | §42 |
| PS §52 — Operating model, governance, and trust boundaries (H01–H20) | §43 |

### 34.2 Engineering Specification and Architecture Traceability (Hardening Pass)

*Added 2026-09-16. §1–§42 were drawn directly from the Problem Statement and an early draft of `architecture.md`, predating the three-tier PS → Engineering Spec → Architecture → Interfaces authority chain now established (see the foundational documents' Final Foundational Document Reconciliation, 2026-09-16); their PS-only traceability format in §34.1 is preserved as-is rather than retrofitted, since every PS section they cite is itself faithfully carried into EAIOC-SPEC-001 and `architecture.md` without renumbering. §43 (this amendment) is traced directly to all three:*

| Component | PS | EAIOC-SPEC-001 | architecture.md |
|---|---|---|---|
| SGE | §52.5 | §42.5 | §47.2.1 |
| DGE | §52.7 | §42.7 | §47.2.2 |
| TMG | §52.11 | §42.11 | §47.2.3 |
| HAG | §52.13 | §42.13 | §47.2.4 |
| CIS | §52.14 | §42.14 | §47.2.5 |
| FTR | §52.8 | §42.8 | §47.10 |
| XEC | §52.12 | §42.12 | §47.3.2 |
| SPC | §52.3 | §42.3 | §47.4.1 |
| VCL | §52.6 | §42.6 | §47.4.3 |

---

## 35. Implementation Boundary

This document defines **what** each component exposes and **what contracts** it guarantees. It does **not** define:

- Internal algorithms or data structures within components
- Specific storage engines, databases, or caching technologies
- Network transport protocols (HTTP/2, gRPC, NATS, etc.)
- Language-specific type bindings
- Deployment topology (containers, serverless, etc.)
- CI/CD pipelines or release processes

These concerns belong in downstream documents — primarily `conventions.md` (naming, module layout, package structure) and `implementation-plan.md` (deployment topology, CI/CD, sequencing) — not in this document or in the already-existing, deliberately implementation-neutral Engineering Specification (EAIOC-SPEC-001). *(Corrected 2026-09-16: this line previously cited a document ID, "EAIOC-ENGR-001," that does not exist; see §41 for the full correction.)*

---

## 36. Interface Inventory

| Interface ID | Interface Name | Section | Defined Types |
|---|---|---|---|
| INTF-001 | ControlPlaneRequest | §2 | 15 schemas |
| INTF-002 | OptimizationDecisionRequest / OptimizationPlan | §3 | 8 schemas |
| INTF-003 | OptimizationModule | §4 | 9 schemas |
| INTF-004 | ContextItem | §5.1 | 1 schema |
| INTF-005 | ContextRetriever | §5.2 | 3 schemas |
| INTF-006 | ContextPruner | §5.3 | 3 schemas |
| INTF-007 | ContextDeduplicator | §5.4 | 3 schemas |
| INTF-008 | ContextCompressor | §5.5 | 4 schemas |
| INTF-009 | ContextReorderer | §5.6 | 2 schemas |
| INTF-010 | ContextBudgeter | §5.7 | 4 schemas |
| INTF-011 | ContextDependencyGraph | §5.8 | 5 schemas |
| INTF-012 | CacheStore | §6 | 7 schemas |
| INTF-013 | LLMProvider | §7 | 12 schemas |
| INTF-014 | ModelProfile | §8.1 | 1 schema |
| INTF-015 | ModelProfileRegistry | §8.2 | 2 schemas |
| INTF-016 | ModelRoutingRequest / Result | §9 | 7 schemas |
| INTF-017 | ToolDefinition | §10.1 | 1 schema |
| INTF-018 | ToolRegistry | §10.2 | 2 schemas |
| INTF-019 | ToolExecutor | §10.3 | 4 schemas |
| INTF-020 | AgentRegistration | §11.1 | 2 schemas |
| INTF-021 | AgentTaskSubmission / Report | §11.2 | 5 schemas |
| INTF-022 | AgentEarlyExitEvaluator | §11.3 | 2 schemas |
| INTF-023 | SubAgentSpawnRequest / Handoff | §12 | 6 schemas |
| INTF-024 | DeveloperAgentRequest extension | §13.1 | 12 schemas |
| INTF-025 | CodingAgentLoopController | §13.3 | 2 schemas |
| INTF-026 | MCPAdapter | §14 | 4 schemas |
| INTF-027 | RAGPipeline | §15 | 4 schemas |
| INTF-028 | MemoryStore / MemoryEntry | §16 | 3 schemas |
| INTF-029 | QualityValidator | §17 | 5 schemas |
| INTF-030 | EvaluationFramework | §18 | 4 schemas (3 + `BaselineEvaluationRecord`, execution-plan v1.0.11 / DB-3) |
| INTF-031 | ControlPlaneLogEntry | §19.1 | 1 schema |
| INTF-032 | Standard Metrics | §19.2 | 13 metrics |
| INTF-033 | OptimizationSpan | §19.3 | 2 schemas |
| INTF-034 | AuditRecord | §19.5 | 1 schema |
| INTF-035 | OptimizationPolicy | §20 | 2 schemas |
| INTF-036 | PolicyEnforcer | §20.2 | 3 schemas |
| INTF-037 | AuthenticationContext | §21.1 | 1 schema |
| INTF-038 | AuthorizationService | §21.2 | 3 schemas |
| INTF-039 | TenantIsolationContext | §21.3 | 1 schema |
| INTF-040 | PIIClassifier | §21.4 | 4 schemas |
| INTF-041 | FallbackStrategy | §22 | 2 schemas |
| INTF-042 | ControlPlaneEvent | §23 | 1 schema |
| INTF-043 | ControlPlaneError / PartialSuccess | §25 | 3 schemas |
| INTF-044 | RetryPolicy | §26.2 | 1 schema |
| INTF-045 | ExplanationRecord | §29 | 5 schemas |
| INTF-046 | ContractTestRunner | §30 | 3 schemas |
| INTF-047 | CostLedgerEntry | §28 | 1 schema |
| INTF-048 | CostReporter | §28.2 | 1 schema |
| INTF-049 | TenantIsolationBoundary | §27 | Invariants |
| INTF-050 | ExecutionStateManager (ESM) | §42.1 | 6 schemas |
| INTF-051 | ContextVersionManager (CVM) | §42.2 | 6 schemas |
| INTF-052 | WorkflowVersionManager (WVM) | §42.3 | 7 schemas |
| INTF-053 | CheckpointManager (CPM) | §42.4 | 4 schemas |
| INTF-054 | ReconciliationEngine (RE) | §42.5 | 3 schemas |
| INTF-055 | ContextIntegrityGate (CIG) | §42.6 | 5 schemas |
| INTF-056 | ContextExpansionController (CEC) | §42.7 | 4 schemas |
| INTF-057 | PermissionRevalidation (PRV) | §42.8 | 3 schemas |
| INTF-058 | DynamicPolicyEvaluation (DPE) | §42.9 | 3 schemas |
| INTF-059 | CapabilityAvailabilityResolver (CAR) | §42.10 | 4 schemas |
| INTF-060 | StaleResultProtection (SRP) | §42.11 | 3 schemas |
| INTF-061 | SupersessionManager (SPM) | §42.12 | 2 schemas |
| INTF-062 | RecoveryCoordinator (RCO) | §42.13 | 3 schemas |
| INTF-063 | SpendGovernanceEngine (SGE) | §43.1 | 4 schemas |
| INTF-064 | DataGovernanceEngine (DGE) | §43.2 | 6 schemas |
| INTF-065 | ToolMCPTrustGate (TMG) | §43.3 | 4 schemas |
| INTF-066 | HumanApprovalGate (HAG) | §43.4 | 6 schemas |
| INTF-067 | ContentIntegrityScreen (CIS) | §43.5 | 3 schemas |
| INTF-068 | FeasibilityTierRegistry (FTR) | §43.6 | 2 schemas |
| INTF-069 | CrossExecutionCoordinator (XEC) | §43.7 | 4 schemas |
| INTF-070 | SelfProtectionController (SPC) | §43.8 | 5 schemas |
| INTF-071 | VerifierCalibrationLayer (VCL) | §43.9 | 5 schemas |
| INTF-072 | T1.1 Sanitizer Contract (`SanitizerOutput`, `TokenCounterIdentity`; input is `ControlPlaneRequest.user_input`) | §44 | 2 schemas |

**Total: 72 interface definitions, 260+ schema types** (INTF-072 added 2026-10-05, §44) (INTF-001–062 unchanged; INTF-063–071 added 2026-09-16. §43.10's `OperatingMode`/`DecisionOwnership` shared enums and §3.4's `OptimizationPlan` extension fields are counted within the above interfaces' schema counts, not as a separate INTF ID, since they are cross-cutting type extensions rather than a component-owned interface.)


---

## 37. Cross-Reference Matrix

### 37.1 Component → Interface Dependency

| Component (ARCH ID) | Consumes | Produces |
|---|---|---|
| Request Gateway (pre-pipeline; formerly labelled `T0.x — Request Gateway`, not an architecture T0.x stage: ARCH §10) | — | INTF-001 |
| T1.1 — Sanitizer (`T1.1-SANITIZER`) | INTF-001 (`user_input`, §2.1) | INTF-072 (§44) |
| OI.x — Optimization Intelligence | INTF-001, INTF-014, INTF-035 | INTF-002, INTF-045 |
| T1.x — Context Pruner | INTF-001, INTF-004 | INTF-006 result |
| T1.x — Context Deduplicator | INTF-004 | INTF-007 result |
| T1.x — Context Compressor | INTF-004 | INTF-008 result |
| T1.x — Context Reorderer | INTF-004 | INTF-009 result |
| CE.x — Context Engine | INTF-001, INTF-005–011 | AssembledContext |
| T1.6 Prompt Cache (exact; formerly `T2.x`) | INTF-001 | INTF-012 result |
| T1.7 Semantic Cache (formerly `T2.x`) | INTF-001, embeddings | INTF-012 result |
| T0.1 Model Router (formerly `T3.x`) | INTF-002, INTF-014–015 | INTF-016 |
| LLM Adapter (no architecture T-identifier; formerly `T3.x`; mapping UNRESOLVED) | INTF-016 | INTF-013 result |
| TE.x — Tool Registry | INTF-001 | INTF-017–018 |
| TE.x — Tool Executor | INTF-019 | INTF-019 result |
| AL.x — Agent Loop | INTF-021, INTF-022 | INTF-021 report |
| AL.x — Sub-agent Spawn | INTF-021 | INTF-023 |
| DA.x — Coding Adapter | INTF-001 | INTF-024 |
| MCP Adapter | INTF-019 | INTF-026 |
| RAG Pipeline | INTF-005, INTF-004 | INTF-027 |
| Memory Store | — | INTF-028 |
| QV.x — Validator | INTF-029 | INTF-029 result |
| EL.x — Evaluator | INTF-002, INTF-029 | INTF-030 |
| OBS — Observability | All | INTF-031–034 |
| POLICY — Enforcer | INTF-035 | INTF-036 result |
| SEC — Auth | — | INTF-037–040 |
| AC.x — Cost Accounting | All | INTF-047–048 |
| ESM — Execution State Manager | INTF-001, INTF-035 | INTF-050 |
| CVM — Context Version Manager | INTF-004, INTF-050 | INTF-051 |
| WVM — Workflow Version Manager | INTF-021, INTF-050 | INTF-052 |
| CPM — Checkpoint Manager | INTF-050, INTF-051, INTF-052 | INTF-053 |
| RE — Reconciliation Engine | INTF-050 | INTF-054 |
| CIG — Context Integrity Gate | INTF-051 | INTF-055 |
| CEC — Context Expansion Controller | INTF-051 | INTF-056 |
| PRV — Permission Revalidation | INTF-037, INTF-053 | INTF-057 |
| DPE — Dynamic Policy Evaluation | INTF-035, INTF-050 | INTF-058 |
| CAR — Capability/Availability Resolver | INTF-014–015, INTF-050 | INTF-059 |
| SRP — Stale Result Protection | INTF-012, INTF-053 | INTF-060 |
| SPM — Supersession Manager | INTF-050, INTF-052 | INTF-061 |
| RCO — Recovery Coordinator | INTF-053–060 | INTF-062 |
| SGE — Spend Governance Engine | INTF-047 (Cost Ledger) | INTF-063 |
| DGE — Data Governance Engine | INTF-040 (PIIClassifier) | INTF-064 |
| TMG — Tool/MCP Trust Gate | INTF-017–018, INTF-038 | INTF-065 |
| HAG — Human Approval Gate | INTF-052 (WVM), INTF-050 (ESM) | INTF-066 |
| CIS — Content Integrity Screen | INTF-004, INTF-023, INTF-026 | INTF-067 |
| FTR — Feasibility Tier Registry | INTF-024 (DeveloperAgentRequest) | INTF-068 |
| XEC — Cross-Execution Coordinator | INTF-054 (RE), INTF-061 (SPM) | INTF-069 |
| SPC — Self-Protection Controller | INTF-002 (OptimizationPlan) | INTF-070, `DepthSheddingDecision` |
| VCL — Verifier Calibration Layer | INTF-029 (QualityValidator) | INTF-071 |

### 37.2 Data Flow Dependencies

```
INTF-001 (Request)
  --> INTF-002 (Decision) needs INTF-014 (Model Profiles) + INTF-035 (Policy)
  --> INTF-004 (ContextItem) flows through INTF-005–011 (Context Engine)
  --> INTF-012 (Cache) consumes INTF-001 key fields
  --> INTF-016 (Routing) consumes INTF-002 + INTF-014
  --> INTF-013 (LLM Call) consumes INTF-016 output
  --> INTF-029 (Validation) consumes INTF-013 output
  --> INTF-047 (Cost Ledger) consumes all token counts
  --> INTF-031–034 (Telemetry) consumes all interface results
```

---

## 38. Open Architectural Questions

The following questions require resolution before the Engineering Specification can be finalized:

| Q# | Question | Impact | Recommended Default |
|---|---|---|---|
| Q1 | Should semantic cache similarity threshold be per-tenant or global? | Cache safety | Per-tenant; global floor = 0.92 |
| Q2 | Which embedding model is used for semantic cache and RAG? Must be provider-neutral | Cache hit rate, latency | Pluggable; adapter interface |
| Q3 | Is the `ReversibilityRecord` retained in-memory or persisted? | Recovery reliability | Persist with 24h TTL |
| Q4 | What is the canonical transport protocol for the event bus? | Telemetry architecture | Pluggable; default NATS |
| Q5 | Should the policy engine support real-time updates without restart? | Operations flexibility | Yes; hot-reload required |
| Q6 | Is `ContextDependencyGraph` built per-request or maintained as a persistent index? | Performance vs. freshness | Persistent with invalidation |
| Q7 | Should `EL-004 Policy Learning` auto-apply updates or require human approval? | Governance risk | Human approval required |
| Q8 | Is batch invocation (`invoke_batch`) synchronous or async-job based? | Client API design | Async-job; poll or webhook |
| Q9 | How is cross-region data residency enforced at the cache layer? | Compliance | Region-tagged cache namespace |
| Q10 | Should sub-agent cost be attributed to parent task or billed separately? | Cost accounting | Parent task attribution; breakout in ledger |

> **Status of Q1–Q10 (Stage 4 continuation 7, `AUD-A7`; status record only, no default is adopted or changed).** *Recommended Default* is a proposal, never a decision. Where the corpus already states the matter the status says where; otherwise the question stays open and no default is treated as decided. **Q1 ANSWERED:** a global floor of 0.92, tenant-configurable upward only (`conventions.md` §9.2; `cache-strategy.md` Similarity Threshold). **Q2 ANSWERED as a principle, selection OPEN by design:** the core never hard-codes an embedding model and the embedding model is a swappable adapter (`conventions.md` anti-patterns; §40.1 below); no model is chosen. **Q3 OPEN:** §31.4 sets a 24-hour minimum retention for reversibility records but no source decides in-memory versus persisted (also noted in the §27.3 register). **Q4 OPEN:** the event-bus transport is not decided; `ADR-0004` is `PROPOSED`. **Q5 ANSWERED:** hot-reload without restart is required, with in-flight requests completing under the policy at admission (`conventions.md` §18.3). **Q6 OPEN:** only the default is recorded; no section states per-request versus persistent. **Q7 ANSWERED:** learning may not silently change production behavior and governance approval bounds it (`architecture.md` §21.4; `conventions.md` §20.5; `eval.md` §10). **Q8 ANSWERED by the interface:** `invoke_batch` returns an `AsyncJob` (§7). **Q9 OPEN:** residency in the cache key is undecided (register row `AUD-A6`). **Q10 OPEN:** `SubAgentResultHandoff` carries `parent_cost` and `child_cost` separately with `parent_task_id`, but no source states the attribution rule.

---

## 39. Assumptions

The following assumptions underlie this specification. If any assumption is invalidated, affected interface sections must be reviewed:

| # | Assumption | Affected Sections |
|---|---|---|
| A1 | All LLM providers support request-level cancellation | §7, §26.3 |
| A2 | All providers expose token usage in their API response | §7.2, §28 |
| A3 | Semantic similarity search returns results in < 100 ms at p95 | §6.2, §31.1 |
| A4 | Reversibility records are sufficient for single-hop rollback; multi-hop not required | §22.3 |
| A5 | Tenant IDs are externally provisioned and immutable within a session | §27 |
| A6 | MCP servers are reachable within the same network boundary as the Control Plane | §14 |
| A7 | Policy versions are immutable once approved; only supersession allowed | §20, §24 |
| A8 | Cost pricing is fetched from provider APIs; the Control Plane does not hard-code prices | §8.1, §28 |
| A9 | Sub-agent coordination overhead is < 10% of child task cost on average | §12.3 |
| A10 | All interfaces will be implemented in the same runtime process (monolith first) before decomposition | §35 |

> **Status of A1–A10 (Stage 4 continuation 7, `AUD-A7`).** Every assumption is **UNVALIDATED** unless a line below says otherwise; none has been tested against a provider, a measurement or an implementation, and none is a guarantee. **A1** unvalidated per provider; the provider matrix does not profile cancellation. **A2** unvalidated; the P0 `ExecutionPort` treats provider input and output token counts as required and fails when an adapter cannot report them (`REM-P0.5.C-01`), which is a design response, not a validation. **A3** a performance assumption with no measurement; treat as a validation target, not a requirement. **A4** a design scope choice (single-hop rollback); no source requires multi-hop. **A5** stated as a rule in `conventions.md` (tenant ids are externally provisioned and immutable within a session) and strengthened by §27.3 TS-1 to TS-5; the guarantee that ids are externally provisioned rests on `SOURCE-GAP-EXECPLAN-45` and the unowned identity-resolution responsibility. **A6** a deployment assumption, not checkable from the corpus. **A7** stated as a rule (`conventions.md` §18.2), not merely an assumption. **A8** unvalidated and in tension with the repository's practice: pricing comes from operator-supplied profiles (Request A, Request B), not provider APIs. **A9** a target in the research-number class: re-measure locally, never hard-code. **A10** consistent with the one-module realization under `control_plane/` and recorded in the execution plan; a statement of build order, not an architecture rule.

---

## 40. Dependencies

### 40.1 External Dependencies (Interface Level)

| Dependency | Interface Boundary | Notes |
|---|---|---|
| LLM Provider APIs (Anthropic, OpenAI, Google, etc.) | INTF-013 (LLMProvider) | Never directly imported by optimizer core |
| Vector Database (for semantic cache + RAG) | INTF-012, INTF-005 | Accessed via adapter |
| Embedding Model | INTF-005.2 (ContextRetriever) | Pluggable; must be swappable |
| Secret Manager (cloud) | INTF-037 (Auth) | Credentials never in-process |
| Event Bus (NATS / Kafka / Pub/Sub) | INTF-042 | Pluggable transport |
| Persistent Store (for audit, cost, policy) | INTF-034, INTF-047 | Immutability required for audit |
| MCP Protocol | INTF-026 | Version-pinned per server |
| Agent Frameworks (LangChain, AutoGen, etc.) | INTF-020 (Agent Registration) | Adapter per framework |

### 40.2 Internal Component Dependencies

```
OI.x requires: ModelProfileRegistry (INTF-015), PolicyStore (INTF-035)
T1.6/T1.7 cache stages (formerly labelled T2.x) require: VectorDB adapter (INTF-012), PIIClassifier (INTF-040)
T0.1 Model Router (formerly labelled T3.x) requires: ModelProfileRegistry (INTF-015), ProviderAvailability (INTF-013)
CE.x requires: ContextRetriever (INTF-005), DependencyGraph (INTF-011)
TE.x requires: ToolRegistry (INTF-018), AuthorizationService (INTF-038)
AL.x requires: AgentEarlyExitEvaluator (INTF-022), SubAgentAggregator (INTF-023)
QV.x requires: ValidationSpec per stage (INTF-029)
EL.x requires: CostLedger (INTF-047), EvaluationRun (INTF-030)
ALL requires: PolicyEnforcer (INTF-036), Observability (INTF-031–034)
// v1.0.11 note (execution-plan DB-3): "EL.x" names the Experimentation/Learning components (CONV §3.1); it does not by itself make
// the EvaluationFramework provider depend on the ledger. At P0 that dependency exists by operator decision D-A (§18 notes).
// "ALL requires ... Observability" is a slice-scope tension, not a conflict: the Observability P0 item is outside the current
// execution slice (execution-plan §3; SOURCE-GAP-IRG-02, open) and no Observability read path is introduced (HQ-1).
```

---

## 41. Recommended Next Documentation Artifact

> [!NOTE]
> **Corrected 2026-09-16 (Final Foundational Document Reconciliation follow-through).** This section previously recommended generating "Engineering Specification — EAIOC-ENGR-001" as the next artifact. That recommendation predates the now-established authoritative document chain: the Engineering Specification (EAIOC-SPEC-001) and the Architecture document (EAIOC-ARCH-001) already exist and precede this document — **Problem Statement → Engineering Specification → Architecture → Interfaces** (see this document's own header, and CLAUDE.md's documented chain). The concrete technology choices, module layout, and conventions this section originally deferred to a not-yet-existing Engineering Specification are the responsibility of `conventions.md`, the next document in the chain, per the Engineering Specification's own scope statement (it is intentionally implementation-neutral) and `architecture.md` §1.6's build-vs-integrate boundary.

**Document:** `conventions.md`

**Contents (per `architecture.md` §1.6's downstream-ownership table):**
- Naming conventions, module/package layout mirroring the `<LAYER>.<SEQUENCE>-<NAME>` component ID scheme (`architecture.md` §1's conventions cross-reference)
- Language-neutral pseudo-structure for the interfaces defined here (§1–§43), not a specific language binding
- Fail-open/fail-closed enforcement mechanics implementing the precedence established in §25 and reaffirmed by §43.12
- Anti-pattern checklist (extending `architecture.md` §41)
- The dependency rules and package-layout constraints referenced by `architecture.md`'s component ID scheme

**Prerequisite for `conventions.md`:**
- Resolve Open Questions Q1–Q10 (§38)
- Confirm Assumptions A1–A10 (§39)
- Stakeholder review and sign-off on this interfaces document (EAIOC-INTF-001), including the §43 hardening amendment

Note: this document deliberately does **not** prescribe storage engines, transport protocols, database schemas, deployment topology, or a specific embedding model (§35, §37); those remain downstream, implementation-level decisions for `conventions.md` and later documents to make, consistent with §41's original intent even though its target document name was stale.

---

---

## 42. Dynamic Execution Interfaces

**Amendment:** EAIOC-INTF-001 Rev 1.1 — Hardening Pass, 2026-09-10
**Traceability:** PS §51; ARCH §46; SPEC §41

> [!IMPORTANT]
> This section is additive. All interfaces in §1–41 remain unchanged.
> These interfaces give concrete contract shape to the 13 components introduced in ARCH §46 and SPEC §41.
> All new interfaces follow the same schema conventions as §1–41: provider-neutral, tenant-scoped, fail-open for optimization, fail-closed for security.

---

### 42.1 Execution State Manager (ESM)

*Traceability: ARCH §46.2.1; SPEC §41.2.1; OBJ-015*

```
interface ExecutionStateManager {
  admit(request: ControlPlaneRequest)                            -> ExecutionHandle
  snapshot(execution_id: string)                                 -> ExecutionStateSnapshot
  apply_mutation(execution_id: string, mutation: StateMutation)  -> ExecutionStateSnapshot
  checkpoint(execution_id: string)                               -> CheckpointRecord
  reconcile(execution_id: string)                                -> ReconciliationResult
  terminal(execution_id: string, state: TerminalState,
           reason: string)                                       -> AuditRecord
  transition(execution_id: string,
             to_state: enum { PLANNING, EXECUTING, SUSPENDED, RESUMING },
             substate: SuspensionSubstate | null,
             cause: string)                                      -> ExecutionStateSnapshot   // only the transitions of ARCH 46.3
}

SuspensionSubstate: enum { WAITING_USER, PROVIDER_UNAVAILABLE, BUDGET_EXCEEDED, POLICY_REVALIDATION,
                           PERMISSION_BLOCKED, AWAITING_APPROVAL, TIMED_OUT, SECURITY_EVENT }   // the last three are derived, see the note below

ExecutionHandle {
  execution_id:    string    // Immutable UUID; issued at admit()
  tenant_id:       string
  request_id:      string
  admitted_at:     ISO8601 string
}

ExecutionStateSnapshot {
  execution_id:        string
  execution_version:   integer    // Monotonically increasing
  context_version:     integer    // Sourced from CVM
  workflow_version:    integer    // Sourced from WVM
  policy_version:      string     // Snapshotted at ingress; immutable mid-execution
  pipeline_stage_status: map<string, StageStatus>
  token_ledger:        TokenLedgerSnapshot
  reversibility_records: ReversibilityRecord[]
  quality_gate_results:  map<string, QualityGateResult>
  lifecycle_state:     enum { ADMITTED, PLANNING, EXECUTING, SUSPENDED, RESUMING, TERMINAL }
  suspension_substate: SuspensionSubstate | null   // non-null iff lifecycle_state = SUSPENDED
  terminal_state:      TerminalState | null
  snapshot_timestamp:  ISO8601 string
}

StageStatus {
  stage_id:    string
  status:      enum { PENDING, RUNNING, COMPLETED, FAILED, SKIPPED, FALLBACK }
  completed_at: ISO8601 string | null
  fallback_applied: boolean
}

StateMutation {
  mutation_type: enum { CONTEXT_CHANGED, WORKFLOW_CHANGED, PERMISSION_CHANGED,
                        POLICY_CHANGED, MODEL_CHANGED, BUDGET_CHANGED, STAGE_COMPLETED }
  affected_domain: string
  version_before:  integer
  version_after:   integer
  triggered_by:    string    // component_id
  timestamp:       ISO8601 string
}

TerminalState {
  state:  enum { COMPLETED, FAILED, CANCELLED, SUPERSEDED, EXPIRED }
  reason: string
  timestamp: ISO8601 string
}
```

> **Invariant:** No optimization decision may proceed without a prior successful `reconcile()` call on the current `execution_id`.
>
> **Lifecycle position (Stage 4 continuation 7, `INTF-ESM-LIFECYCLE`).** `architecture.md` §46.3 defines an execution state machine that ESM "enforces", and §46.2.1 says ESM owns all mutable execution state, but neither the state list nor this interface carried the machine's current position or a way to move it: only `terminal_state` existed, so `SUSPENDED_*`, `RESUMING` and the events `EXECUTION_SUSPENDED` and `EXECUTION_RESUMED` (§42.14, which carry `suspension_substate`) had nothing to read from or write to. `lifecycle_state`, `suspension_substate` and `transition()` carry it; `transition()` accepts only the transitions listed in §46.3 (`ADMITTED`→`PLANNING`→`EXECUTING`, `EXECUTING`→`SUSPENDED`, `SUSPENDED`→`RESUMING`→`EXECUTING`; `RESUMING`→`FAILED`/`CANCELLED` and every terminal entry go through `terminal()`) and rejects the rest; terminal states are final. The `SUSPENDED_*` substates of §46.3 are the enum above; `AWAITING_APPROVAL` is **derived**: `architecture.md` §47.2.4 says an action pending approval "follows the same suspension handling as Section 46.3's `SUSPENDED_*` states" and §46.3 has no substate for it, so one is added (additive). **Mapping of the three suspension vocabularies (derived from the cited sources):** `InterruptionDetail.cause` (§25.3) `USER_CANCELLATION` → `WAITING_USER`; `PROVIDER_UNAVAILABLE` → `PROVIDER_UNAVAILABLE`; `EXPANSION_BUDGET_EXCEEDED`, `BUDGET_OVERFLOW` and `BUDGET_EXHAUSTED` → `BUDGET_EXCEEDED` (`SCN` tier-violation scenario: "EXECUTING → SUSPENDED_BUDGET_EXCEEDED" for an overflow); `AWAITING_APPROVAL` → `AWAITING_APPROVAL`; a policy or permission change suspends with `POLICY_REVALIDATION` or `PERMISSION_BLOCKED` and has no caller-facing PARTIAL cause. `WorkflowState.suspension_markers[].cause` (§42.3: `USER_CANCELLATION`, `TIMEOUT`, `PROVIDER_OUTAGE`, `BUDGET_EXHAUSTION`, `SECURITY_EVENT`, `POLICY_REVALIDATION`) is the record of why a marker was written, not a second state. **Timeout classes and lifecycle (Stage 4 continuation 8, `ESM-TIMEOUT-LIFECYCLE`).** The sources use "timeout" for five different things, which do not share one lifecycle outcome. (1) **Execution deadline** (the request's end-to-end latency requirement, `max_e2e_latency_ms`, is exceeded): PS §51.5 and Engineering Spec §41.5 require a `TIMEOUT` checkpoint, a PARTIAL result and an accurate audit record, and never to report timed-out work as completed; `WorkflowState.suspension_markers` already has a `TIMEOUT` cause, so the execution is suspended and resumable: `SUSPENDED` with substate `TIMED_OUT` (added, derived), `InterruptionDetail.cause = TIMEOUT` (§25.3), checkpoint preserved. A suspended execution whose checkpoint lapses (`CheckpointRecord.expires_at`, 24 hours by default, §31.4) without resume goes to the terminal `EXPIRED` (derived: it is the only reading under which `EXPIRED` has a source-tied meaning; `EXPIRED` is not entered from `EXECUTING` by a timeout). (2) **Optimization stage timeout** (`OPT-5xxx`, §25.2): an optimization failure; the stage falls back and the request continues (fail-open, root rule 2); no lifecycle change. (3) **Provider call timeout:** handled as provider unavailability by CAR (§42.10, `SUSPENDED_PROVIDER_UNAVAILABLE` when no target remains); if a non-idempotent action was dispatched and no outcome arrived, it is an `InFlightAction` with status `OUTCOME_UNCERTAIN` (§42.3), never a failure that licenses a retry (`EC-131`). (4) **Approval wait timeout:** HAG returns `EXPIRED` (§43.4) and the gated action is not approved (fail-closed, `security.md`); the step is blocked, not retried around. (5) **Lock lease expiry:** XEC's `expires_at` (§43.7) releases the lock; it is a coordination event, not an execution timeout. Stated: the checkpoint, the PARTIAL result, the accurate audit, the never-completed rule, the fail-open stage timeout, the fail-closed approval default. Derived: the `TIMED_OUT` substate and the `EXPIRED` reading. **Security event (corrected from continuation 7, which said it is not a suspension; `SCN-CMP-091`, `EC-213`):** PS §51.10 and Engineering Spec §41.5 require a security event to fail closed immediately (the current action is rejected and logged), and `SCN-CMP-091` has the execution suspended with a checkpoint, resumable only after the event is resolved and full RCO reconciliation has run. Both hold: the action is rejected at once and the execution moves to `SUSPENDED` with substate `SECURITY_EVENT` (added, derived; the scenario's "RUNNING" is the `EXECUTING` state and its `SUSPENDED_SECURITY_EVENT` is this substate; `WorkflowState.suspension_markers` already has a `SECURITY_EVENT` cause). It has no caller-facing PARTIAL cause: the caller sees the rejection.

---

### 42.2 Context Version Manager (CVM)

*Traceability: ARCH §46.2.2; SPEC §41.2.2, §41.3; OBJ-018*

```
interface ContextVersionManager {
  // Every operation takes the explicit resolved scope (§27.3 TS-3). The execution's tenant_id is an
  // additional tenant-only cross-check; it is not proof of the pair.
  get_logical_context(scope: TenantIsolationContext, execution_id: string)  -> LogicalTaskContextSnapshot
  apply_context_mutation(scope: TenantIsolationContext,
                         execution_id: string,
                         mutation: ContextMutation)               -> ContextMutationResult
  assemble_model_admitted(scope: TenantIsolationContext,
                          execution_id: string,
                          budget: integer,
                          assembly_policy: AssemblyPolicy)        -> ModelAdmittedContext
  get_context_version(scope: TenantIsolationContext, execution_id: string)  -> integer
  check_eviction(scope: TenantIsolationContext,
                 execution_id: string, item_id: string)           -> EvictionCheckResult
}

ContextMutation {
  mutation_id:      string
  execution_id:     string
  mutation_type:    enum { ADD, REMOVE, COMPRESS, REORDER, PRUNE }
  affected_item_ids: string[]
  version_before:   integer
  version_after:    integer    // Incremented by CVM
  triggered_by:     string     // component_id
  reversibility_record: ReversibilityRecord | null    // Required for REMOVE and PRUNE
  timestamp:        ISO8601 string
}

ContextMutationResult {
  success:         boolean
  new_version:     integer
  reversibility_id: string | null
  rejection_reason: enum { EVICTION_PROHIBITED, TIER_VIOLATION, BUDGET_EXCEEDED } | null
}

LogicalTaskContextSnapshot {
  execution_id:    string
  context_version: integer
  items:           ContextItem[]
  total_tokens:    integer
  dependency_graph_version: string
  snapshot_timestamp: ISO8601 string
}

ModelAdmittedContext {
  execution_id:       string
  context_version:    integer    // Must match current CVM version at assembly time
  admitted_items:     ContextItem[]
  excluded_items:     string[]   // item_ids excluded for budget; non-destructive
  total_tokens:       integer
  budget_used_pct:    float
  assembly_timestamp: ISO8601 string
}

EvictionCheckResult {
  item_id:      string
  tier:         enum { TIER_0, TIER_1, TIER_2, TIER_3, TIER_4 }
  evictable:    boolean
  rejection_reason: enum { IMMUTABLE, ACTIVE_DEPENDENCY, TIER_PROTECTED } | null
  impact:       ImpactAnalysis | null
}
```

> **Tier Invariant (from SPEC §41.4):**
> - Tier 0 items (SEC instructions, audit-required fields): `evictable = false` unconditionally
> - Tier 1 items (developer instructions, decisions): `evictable = false` until terminal state
> - Any eviction attempt that violates these tiers returns `ContextMutationResult.rejection_reason = TIER_VIOLATION`

---

### 42.3 Workflow Version Manager (WVM)

*Traceability: ARCH §46.2.3; SPEC §41.2.3; OBJ-015, OBJ-016*

```
interface WorkflowVersionManager {
  get_workflow_state(execution_id: string)              -> WorkflowState
  record_step_completion(execution_id: string,
                         step: CompletedStep)           -> WorkflowVersionResult
  add_step(execution_id: string, step: WorkflowStep)   -> WorkflowVersionResult
  remove_step(execution_id: string, step_id: string)   -> WorkflowVersionResult
  reorder_steps(execution_id: string,
                ordered_step_ids: string[])             -> WorkflowVersionResult   // pending steps only; ARCH 46.2.3 input, EC-086
  mark_replan_superseded(execution_id: string,
                         step_id: string)               -> WorkflowVersionResult   // EC-086; never edits completed_actions
  record_in_flight_action(execution_id: string,
                          action: InFlightAction)       -> WorkflowVersionResult   // EC-087, EC-101, EC-131
  resolve_in_flight_action(execution_id: string,
                           action_id: string,
                           outcome: enum { COMPLETED, NOT_COMPLETED }) -> WorkflowVersionResult
  resolve_question(execution_id: string,
                   question_id: string,
                   resolution: string)                  -> WorkflowVersionResult
  get_workflow_version(execution_id: string)            -> integer
}

WorkflowState {
  execution_id:         string
  workflow_version:     integer
  completed_actions:    CompletedStep[]    // Append-only; never modified after entry
  pending_steps:        WorkflowStep[]
  unresolved_questions: UnresolvedQuestion[]
  suspension_markers:   SuspensionMarker[]
  sub_agent_registry:   SubAgentRecord[]
  replan_markers:       ReplanMarker[]     // completed steps no longer applicable under the current workflow_version
  in_flight_actions:    InFlightAction[]   // dispatched actions whose outcome is not yet recorded
}

ReplanMarker {
  step_id:          string      // a step in completed_actions
  marked_at:        ISO8601 string
  workflow_version: integer     // the version that made the step inapplicable (EC-086: SUPERSEDED_BY_REPLAN)
}

InFlightAction {
  action_id:     string
  step_id:       string
  idempotent:    boolean
  status:        enum { DISPATCHED, OUTCOME_UNCERTAIN }   // resolved actions leave the list and, if completed, enter completed_actions
  dispatched_at: ISO8601 string
}

CompletedStep {
  step_id:       string
  step_type:     string
  completed_at:  ISO8601 string
  result_summary: string | null
}

WorkflowStep {
  step_id:    string
  step_type:  string
  description: string
  depends_on:  string[]   // step_ids
}

UnresolvedQuestion {
  question_id: string
  description: string
  raised_at:   ISO8601 string
  raised_by:   string    // component_id
}

SuspensionMarker {
  suspended_at: ISO8601 string
  cause:        enum { USER_CANCELLATION, TIMEOUT, PROVIDER_OUTAGE,
                       BUDGET_EXHAUSTION, SECURITY_EVENT, POLICY_REVALIDATION }
  context:      string
}

WorkflowVersionResult {
  success:          boolean
  new_version:      integer
  conflict_detected: boolean    // True if step was already completed (idempotency)
}
```

> **Invariant:** `completed_actions` is append-only. A step_id that appears in `completed_actions` must never be re-executed. WVM must be consulted before every tool call and sub-agent spawn.
>
> **Edge-case representation (Stage 4 continuation 6, `INTF-EXEC-EC-REPRESENTATION`).** `reorder_steps` carries the "reorderings" input of `architecture.md` §46.2.3, which the interface lacked. `EC-086` requires a completed step made inapplicable by a re-plan to be marked `SUPERSEDED_BY_REPLAN` without being deleted or silently reused: `completed_actions` stays append-only, so the mark is a separate `ReplanMarker`, and re-running such a step needs a new step in the new workflow version. `EC-087`, `EC-101` and `EC-131` require in-flight non-idempotent actions to be tracked explicitly through mutation and supersession and an uncertain outcome to be recorded as `OUTCOME_UNCERTAIN`, neither failed (which would license a retry) nor succeeded (which would license dependent steps): `InFlightAction` is that record; an action leaves the list only through `resolve_in_flight_action` (out-of-band verification or explicit surfacing, `EC-131`). `OUTCOME_UNCERTAIN` is set when an interruption is recorded while an action is `DISPATCHED`. `reorder_steps` is rejected if it would place a step before one it `depends_on`. **Step order and authorization (`EC-140`, Stage 4 continuation 8, `WVM-ORDER-AUTH`; Architect decision, derived).** Authorization is a function of current state evaluated for each step immediately before its dispatch (`EC-106`, `EC-128`, stated), not a property carried by the sequence: PRV (§42.8) rechecks every step in whatever order steps run, after any reorder and after a checkpoint restore. The contract therefore gives step order no authorization meaning of its own. A prerequisite relationship ("B only after A has run and established a precondition") is a dependency and is expressed as `depends_on`, which WVM enforces; a precondition that A's effect changed what B may do is caught by B's own dispatch-time check against the changed state, in any order. This answers the question `EC-140` records as a source gap: the Problem Statement and Specification are silent on it and stay unedited; the contract does not add an order-based authorization semantic, and if the Product Owner wants one (for example, an approval that is valid only for a particular sequence) that is a new requirement for the owner to state, not a gap in this contract. A reorder that crosses a `depends_on` link is rejected, never assumed safe. Each of these is **stated** by the cited edge case; the field and operation names are **derived** (the edge cases name the states, not the schema). A checkpoint copies `in_flight_actions` (§42.4).

---

### 42.4 Checkpoint Manager (CPM)

*Traceability: ARCH §46.2.4; SPEC §41.6; OBJ-016, AC-016*

```
interface CheckpointManager {
  write_checkpoint(execution_id: string)           -> CheckpointRecord
  read_checkpoint(execution_id: string)            -> CheckpointRecord | null
  list_checkpoints(execution_id: string)           -> CheckpointSummary[]
  delete_checkpoint(execution_id: string,
                    checkpoint_id: string)          -> void    // TTL-based; not manual
}

CheckpointRecord {
  checkpoint_id:        string
  execution_id:         string    // Immutable; same across all checkpoints for an execution
  execution_version:    integer
  context_version:      integer
  workflow_version:     integer
  policy_version:       string
  model_selected:       string
  completed_actions:    CompletedStep[]
  unresolved_questions: UnresolvedQuestion[]
  in_flight_actions:    InFlightAction[]    // EC-131: an uncertain outcome survives the checkpoint (and supersession, EC-131 item 3)
  retention_classification: enum { SENSITIVE, NON_SENSITIVE, UNKNOWN }   // EC-134, SCN-CMP-071: the highest DGE sensitivity of any item held; UNKNOWN is treated as SENSITIVE (§43.2). The retention window per classification is not defined (see CONTRA-RETENTION-ERASURE)
  token_ledger_snapshot: TokenLedgerSnapshot
  reversibility_records: ReversibilityRecord[]
  checkpoint_timestamp:  ISO8601 string
  expires_at:            ISO8601 string    // Default: 24h TTL (§31.4)
}

CheckpointSummary {
  checkpoint_id:    string
  execution_version: integer
  checkpoint_timestamp: ISO8601 string
  steps_completed:  integer
}

TokenLedgerSnapshot {
  input_tokens_consumed:  integer
  output_tokens_consumed: integer
  tokens_avoided:         integer
  optimizer_overhead:     integer
  cost_accrued:           float
  snapshot_timestamp:     ISO8601 string
}
```

> **Trigger Policy:** CPM writes a checkpoint: after every 3 completed steps (configurable); before any potentially long-running tool call; on any interruption event; on explicit client `CheckpointRequest`. CPM does not resume executions — it supplies checkpoint records to RCO.

---

### 42.5 Reconciliation Engine (RE)

*Traceability: ARCH §46.2.5; SPEC §41.1; OBJ-017*

```
interface ReconciliationEngine {
  reconcile(snapshot: ExecutionStateSnapshot) -> ReconciliationResult
}

ReconciliationResult {
  status:          enum { CONSISTENT, MUTATION_DETECTED, STALE_DETECTED, PRECONDITION_FAILED }
  checks_run:      ReconciliationCheck[]
  blocking_checks: ReconciliationCheck[]    // Non-empty if status != CONSISTENT
  reconciled_at:   ISO8601 string
}

ReconciliationCheck {
  check_id:    string
  check_name:  enum { CONTEXT_VERSION, POLICY_VERSION, WORKFLOW_VERSION,
                      COMPLETED_ACTIONS_CONSISTENCY, TOKEN_BUDGET, MODEL_AVAILABLE }
  passed:      boolean
  detail:      string | null
}
```

> **Invariant:** All six checks must pass before any optimization decision proceeds. If any check fails, the next pipeline step is blocked and the specific failure is surfaced to the caller.
>
> **Status rule (Stage 4 continuation 6, `INTF-EXEC-EC-REPRESENTATION`).** The status enum had no rule tying it to the six checks. From `EC-091` to `EC-093`: a failed `CONTEXT_VERSION`, `POLICY_VERSION` or `WORKFLOW_VERSION` check is `MUTATION_DETECTED`; a failed `COMPLETED_ACTIONS_CONSISTENCY`, `TOKEN_BUDGET` or `MODEL_AVAILABLE` check is `PRECONDITION_FAILED` (`EC-093`: an over-budget ledger); `STALE_DETECTED` means the state is old relative to its freshness limits with no recorded conflicting mutation (`EC-092`), established at resume from SRP's `validate_resume_items` result, not by a seventh check. Every failing check is listed in `blocking_checks`. When several statuses apply, the one returned follows the resolution order of `EC-093` (policy and context before workflow before budget and availability): `MUTATION_DETECTED`, then `STALE_DETECTED`, then `PRECONDITION_FAILED`. Permission is **not** one of the six checks: it is revalidated by PRV, and `EC-093` item 2 puts permission and policy first in the order in which a multi-dimension change is *resolved*. Stated: the three outcomes, the blocking, the order of resolution. Derived: the check-to-status mapping and the precedence among returned statuses.

---

### 42.6 Context Integrity Gate (CIG)

*Traceability: ARCH §46.2.6; SPEC §41.4; OBJ-019*

```
interface ContextIntegrityGate {
  validate(assembled: ModelAdmittedContext,
           budget: integer,
           policy: ContextEvictionPolicy)  -> ContextIntegrityResult
}

ContextIntegrityResult {
  status:           enum { VALID, OVERFLOW_EVICTION_REQUIRED, TIER_VIOLATION }
  tokens_over_budget: integer | null
  eviction_candidates: EvictionCandidate[]
  compression_candidates: CompressionCandidate[]   // PS 51.4 steps 3-4: Tier 3 then Tier 2 compression before anything else
  tier_violations:   TierViolation[]
  budget_breakdown:  map<string, integer> | null   // consumption by section; non-null iff status = TIER_VIOLATION from overflow (PS 51.4 step 5)
}

CompressionCandidate {
  item_id:     string
  tier:        enum { TIER_2, TIER_3 }    // Tier 2 may be compressed but never evicted while the task is active
  token_count: integer
}

ContextEvictionPolicy {
  tier_0_immutable: boolean    // Always true; cannot be overridden
  tier_1_protected_until_terminal: boolean   // Always true
  tier_2_compressible_not_evictable: boolean
  tier_3_standard_pruning:  boolean
  tier_4_evict_first:       boolean
  require_reversibility_record: boolean    // Always true for Tier 3 and 4
}

EvictionCandidate {
  item_id:     string
  tier:        enum { TIER_3, TIER_4 }
  token_count: integer
  impact:      ImpactAnalysis
}

TierViolation {
  item_id:         string
  tier:            enum { TIER_0, TIER_1 }
  requested_action: string
  reason:          string
}
```

> **Invariant:** `TIER_VIOLATION` blocks inference unconditionally. The caller must either raise the budget or accept a `PARTIAL` result. Silent truncation is prohibited.
>
> **Overflow outcomes (Stage 4 continuation 7, `INTF-ESM-LIFECYCLE`).** PS §51.4's protocol evicts Tier 4, then compresses Tier 3, then compresses Tier 2 (never evicting it), and only then returns `BUDGET_OVERFLOW` with a section-by-section breakdown; the result carried only eviction candidates, so the two compression steps and the breakdown had no representation. `compression_candidates` and `budget_breakdown` carry them. The status that blocks inference when no tier-permitted action fits the budget is `TIER_VIOLATION` (the scenario for Tier 0 and Tier 1 alone exceeding the window: "CIG returns `TIER_VIOLATION`... otherwise return `BUDGET_OVERFLOW`"); `BUDGET_OVERFLOW` is the name of the outcome surfaced to the caller as `InterruptionDetail.cause` (§25.3) with that breakdown, and the execution moves to `SUSPENDED_BUDGET_EXCEEDED` (§42.1). A larger-window model, when CAR finds one that policy permits, is tried before the overflow is surfaced (same scenario). Derived: the field names and the status-to-outcome reading.

---

### 42.7 Context Expansion Controller (CEC)

*Traceability: ARCH §46.2.7; SPEC §41.4 (Context Expansion); OBJ-019*

```
interface ContextExpansionController {
  // TS-1/TS-3: scope is the resolved scope; auth is the authenticated identity it was resolved from
  // (a separate input). ContextExpansionRequest carries no pair of its own.
  request_expansion(scope: TenantIsolationContext,
                    auth: AuthenticationContext,
                    request: ContextExpansionRequest) -> ContextExpansionResponse
}

ContextExpansionRequest {
  execution_id:       string
  item_id:            string    // Item to re-admit
  required_by:        string    // component_id raising the request
  freshness_required: boolean
}

ContextExpansionResponse {
  status:          enum { ADMITTED, FRESHNESS_INVALID, BUDGET_EXCEEDED, SUSPENDED, REFUSED }
  refusal_cause:   enum { SCOPE_MISMATCH, NOT_AUTHORIZED, SCREENING_FAILED } | null   // non-null iff status = REFUSED; fail-closed, no item content
  new_token_cost:  integer | null
  new_context_version: integer | null    // Incremented on ADMITTED
  suspension_event: SuspensionEvent | null    // Populated on SUSPENDED
}

SuspensionEvent {
  execution_id:   string
  cause:          enum { EXPANSION_BUDGET_EXCEEDED }
  tokens_needed:  integer
  tokens_available: integer
  surfaced_to_caller_at: ISO8601 string
}
```

---

> **Re-admission authorization, integrity and scope: RESOLVED (Stage 4 continuation 5, 2026-12-21; `ARCH46-CEC-ADMISSION`).** The contract above now carries the resolved `scope` and the current `auth` (TS-1, TS-3; §21.2) and a fail-closed `REFUSED` status with a `refusal_cause`. The protocol and ordering are in `architecture.md` §46.2.7: scope (TS-5, TS-6, TS-8; `CONTEXT_SCOPE_VIOLATION`, class `INPUT_ITEM`), then authorization (`check_data_access`; PRV `BLOCKED`/`SCOPE_REDUCED` items are not admissible), then CIS screening of any content obtained anew (`SEC-016`; §43.5 invariant), then freshness, cost and budget. `REFUSED` returns no item content, is not an optimization failure (no fallback to the unoptimized path), and is recorded per TS-9 with the validated pair and opaque references only. **Basis and limits:** the three checks and the outcome are derived from TS-1..TS-9, `SEC-016` and PS §51.10, not stated for CEC by any source; whether a refusal is a MAJOR change under §24.1 is moot here (required-input and enum additions, no producer or consumer exists; same treatment as the §1.4/§24.1 note in the 1.4.0 history). A per-schema `schema_version` question stays `SOURCE-GAP-EXECPLAN-51`. A material choice is **not** open: nothing here depends on an organization hierarchy. **Not decided here (no owner choice needed, unrelated to admission):** `BUDGET_EXCEEDED` and `SUSPENDED` are both listed although one budget refusal produces a suspension; `architecture.md` §46.2.7 and §42.15 treat them as the condition and the resulting state. Documented and designed only; CEC has no implementation (`control_plane/` contains no CEC type).

### 42.8 Permission Revalidation (PRV)

*Traceability: ARCH §46.2.8; SPEC §41.8; SEC-002, SEC-007*

```
interface PermissionRevalidation {
  // TS-3: scope is the resolved scope; event.tenant_id and event.organization_id are claims that must equal it.
  revalidate(scope: TenantIsolationContext,
             execution_id: string,
             event: PermissionChangeEvent)    -> PermissionValidationResult
  revalidate_for_resume(scope: TenantIsolationContext,
                        execution_id: string,
                        checkpoint: CheckpointRecord) -> PermissionValidationResult
}

PermissionChangeEvent {
  event_id:       string
  identity_id:    string
  tenant_id:      string
  organization_id: string
  change_type:    enum { SCOPE_ADDED, SCOPE_REDUCED, TOKEN_REVOKED, ROLE_CHANGED }
  affected_scopes: string[]
  timestamp:      ISO8601 string
}

PermissionValidationResult {
  status:              enum { VALID, SCOPE_REDUCED, BLOCKED }
  invalidated_cache_keys: string[]    // Cache entries invalidated on SCOPE_REDUCED
  blocked_steps:       string[]       // step_ids blocked; non-empty whenever any step depends on now-inaccessible data (EC-107), whatever the status
  revalidation_timestamp: ISO8601 string
}
```

> **Fail-closed:** Any PRV failure that cannot be resolved blocks the affected steps. Blocked steps are never silently skipped.
>
> **Status rule and checks (Stage 4 continuation 6, `INTF-EXEC-EC-REPRESENTATION`).** `SCOPE_ADDED` and a `ROLE_CHANGED` that does not reduce effective scope return `VALID`. `SCOPE_REDUCED`, and a `ROLE_CHANGED` that reduces effective scope, return `SCOPE_REDUCED`: cache entries for the affected user or role are invalidated across all cache types (listed in `invalidated_cache_keys`, scoped precisely, `EC-133`) and every step that depends on now-inaccessible data is listed in `blocked_steps` (`EC-107`). `TOKEN_REVOKED`, and any revalidation that cannot be completed, return `BLOCKED`. Revalidation also runs at tool dispatch, independent of any earlier check (`EC-106`, `EC-128`), for a result arriving after dispatch before it is admitted (`EC-106`), and at every resume whether or not a change event was seen (`EC-107`). Cache reuse re-checks current permission regardless of the scope recorded at generation (`EC-108`); SRP records the outcome as `PERMISSION_REDUCED` (§42.11). Stated: the `SCOPE_REDUCED`, `BLOCKED` and `VALID` meanings, the invalidation, the blocking and the three revalidation points. Derived: the per-`change_type` mapping (`ROLE_CHANGED` depends on its effect) and the `organization_id` and `scope` inputs (TS-1, TS-3, TS-9). A `PermissionChangeEvent` governs every execution of the affected identity, including the sub-agent executions in `WorkflowState.sub_agent_registry`, which run under the same or narrower authority (`SCN-CMP-019`): the caller invokes PRV for each such execution, and the resulting blocks are correlated by the one `event_id` (derived).

---

### 42.9 Dynamic Policy Evaluation (DPE)

*Traceability: ARCH §46.2.9; SPEC §41.8 (Policy hot-reload); SEC-001*

```
interface DynamicPolicyEvaluation {
  evaluate(execution_id: string,
           event: PolicyChangeEvent,
           pinned_version: string)   -> PolicyEvaluationResult
}

PolicyChangeEvent {
  event_id:        string
  policy_id:       string
  from_version:    string
  to_version:      string
  change_type:     enum { ADDITIVE, RESTRICTIVE_OPTIMIZATION, RESTRICTIVE_SECURITY }
  effective_at:    ISO8601 string
}

PolicyEvaluationResult {
  action:            enum { NO_ACTION, SUSPEND_REQUIRED, CANCEL_REQUIRED }
  rationale:         string
  // NO_ACTION:          Additive change or restrictive optimization change;
  //                     pinned policy covers current execution.
  // SUSPEND_REQUIRED:   Restrictive security change; suspend + revalidate + resume-or-cancel.
  // CANCEL_REQUIRED:    Security change that makes current execution irreconcilable.
}
```

> **Policy Pinning Rule:** Optimization policy changes take effect on the NEXT admitted request — never mid-execution. The sole exception is security upgrades (increased restriction) to any security requirement, `SEC-001`–`SEC-016`, which may force `SUSPEND_REQUIRED` (range corrected in Stage 4; basis at `architecture.md` §46.2.9).

> **Security-requirement range in the pinning exception: RESOLVED (Stage 4 continuation 4, 2026-12-21; `ARCH46-DPE-SEC-RANGE`).** The exception, `architecture.md` §46.2.9 and `conventions.md` named `SEC-001`–`SEC-010` only, so a restrictive change to a `SEC-011`–`SEC-016` policy (spend, data governance, tool trust, approval, content integrity) would have been read as `NO_ACTION`, against `security.md` §5 and the §30 matrix. The three documents now read `SEC-001`–`SEC-016`. The basis is Problem Statement §51.5 (any in-flight security policy change that cannot be deferred suspends, with no range) and the fact that `SEC-011`–`SEC-016` were added to the same SEC series by the Problem Statement itself; the "(SEC-001–010 domain)" parenthetical in Problem Statement §51.8 and the Engineering Specification §41.8 exception are left unedited and read as the range current when written. The change only adds suspensions (strictly restrictive) and alters no optimization-policy rule. `EC-213` covers security events; this rule covers restrictive policy changes.

---

### 42.10 Capability/Availability Resolver (CAR)

*Traceability: ARCH §46.2.10; SPEC §41.5 (Provider outage); OBJ-017*

```
interface CapabilityAvailabilityResolver {
  check_availability(model_id: string, provider_id: string) -> ModelAvailabilityStatus
  on_availability_event(event: ModelAvailabilityEvent)      -> AvailabilityRoutingDecision
  activate_circuit_breaker(provider_id: string)             -> void
  reset_circuit_breaker(provider_id: string)                -> void
}

ModelAvailabilityEvent {
  event_id:     string
  provider_id:  string
  model_id:     string | null
  event_type:   enum { OUTAGE_DETECTED, RATE_LIMIT_ACTIVATED, CAPABILITY_DOWNGRADED,
                       RESTORED }
  detected_at:  ISO8601 string
}

ModelAvailabilityStatus {
  provider_id:     string
  model_id:        string
  available:       boolean
  circuit_open:    boolean
  degraded:        boolean
  degradation_reason: string | null
  checked_at:      ISO8601 string
}

AvailabilityRoutingDecision {
  outcome:              enum { MODEL_SELECTED, NO_ELIGIBLE_MODEL }
  selected_model_id:    string | null    // null iff outcome = NO_ELIGIBLE_MODEL
  selected_provider_id: string | null    // null iff outcome = NO_ELIGIBLE_MODEL
  failover_applied:     boolean          // false when NO_ELIGIBLE_MODEL
  failover_reason:      string | null
  // The three flags are null iff outcome = NO_ELIGIBLE_MODEL; true only when the check ran and passed.
  context_window_validated: boolean | null
  tool_support_validated:   boolean | null
  compliance_validated:     boolean | null   // see the note below the contract for the definition
  execution_version_bumped: boolean          // True when model changes mid-execution; false when NO_ELIGIBLE_MODEL
  exclusion_causes:     enum { UNAVAILABLE, INACCESSIBLE, UNAUTHORIZED, NOT_FEASIBLE_FOR_TIER, CONTEXT_WINDOW, TOOL_SUPPORT, COMPLIANCE }[]
                                             // distinct causes that excluded candidates; non-empty iff NO_ELIGIBLE_MODEL
}
```

---

> **CAR outcomes: RESOLVED (Stage 4 continuation 5, 2026-12-21; `ARCH46-CAR-OUTCOMES`).** `AvailabilityRoutingDecision` now has an explicit `outcome` (`MODEL_SELECTED` or `NO_ELIGIBLE_MODEL`); the selected identifiers and the three validation flags are null exactly when no model qualifies, and `exclusion_causes` records why candidates were excluded (`INACCESSIBLE` and `NOT_FEASIBLE_FOR_TIER` added Stage 4 continuation 8 from `SCN-CMP-074`: discovered, accessible, authorized, available and feasible under the platform's declared tier `reachable_modules` are independent dimensions, none substituting for another). `NO_ELIGIBLE_MODEL` is the condition Problem Statement §51.5 (provider outage: failover unavailable) answers with a PARTIAL result, `status = PROVIDER_UNAVAILABLE` (carried as `PartialSuccess.interruption.cause`, §25.3); the execution moves to `SUSPENDED_PROVIDER_UNAVAILABLE` with its checkpoint (PS §51.5; `architecture.md` §46.3; `EC-110`) in the same way cancellation returns PARTIAL while the execution stays resumable. `compliance_validated` is defined as: for the selected candidate, the **same** predicate the original routing applied (`EC-109`: "the same compliance constraints") holds against the current `ModelPolicy` and the candidate's `ModelProfile` (§8.1): `allowed_models`/`denied_models` and `allowed_providers`/`denied_providers` (§9.1), `compliance_requirements` against `compliance_certifications`, `data_residency` against `data_residency_regions`, and current authorization to use the model (`EC-110`: authorization is checked before availability). Producer: CAR, from the registry profile and policy in force for the execution (the pinned policy version, §42.9). A check that cannot be performed counts as failed; `true` is never produced for a check that did not run. Spend governance (SGE) is independent and is **not** part of `compliance_validated` (`architecture.md` §47: governance decisions are never inferred from one another). **Basis and limits:** the semantics of "satisfies" for residency and certifications are those of the original routing predicate and are not restated or decided here; the `NO_ELIGIBLE_MODEL` mapping is derived from PS §51.5 and `EC-110`; PS gives no separate status for "all candidates excluded by policy rather than by outage", so `PROVIDER_UNAVAILABLE` is reported with `exclusion_causes` distinguishing them. Initial routing by T0.1 (`ModelRoutingResult`, §9.2) is unchanged: with no eligible model it returns an error (`EC-037` expected behavior 3: "escalate (return error, do not route to an ineligible model)"), which is a request-time rejection, not the mid-execution PARTIAL above. Required-field/enum additions to a response with no producer or consumer in the repository; classification under §24.1 and the per-schema `schema_version` question follow the note under §42.7 and `SOURCE-GAP-EXECPLAN-51`. Documented and designed only; CAR has no implementation. ESM, CVM, CIG and RCO were read against the same questions in this pass and showed no further missing behavior that the sources substantiate (their failure classes are in §42.15).

### 42.11 Stale Result Protection (SRP)

*Traceability: ARCH §46.2.11; SPEC §41.9; OBJ-021; EC-027, EC-030, EC-031, EC-034*

```
interface StaleResultProtection {
  validate_cache_hit(scope: TenantIsolationContext,
                     hit: CacheLookupResult,
                     policy_version: string,
                     current: StaleCheckContext)  -> StaleCheckResult
  validate_resume_items(scope: TenantIsolationContext,
                        items: ContextItem[],
                        checkpoint: CheckpointRecord) -> StaleCheckResult
  validate_subagent_result(scope: TenantIsolationContext,
                            result: SubAgentResultHandoff,
                            invalidation_events: ChangeEvent[]) -> StaleCheckResult
}

StaleCheckContext {                      // supplied by the caller from ESM, CVM, WVM and PRV; SRP reads no execution state itself
  context_version:     integer
  workflow_version:    integer
  execution_active:    boolean           // false when the owning execution is cancelled, superseded or terminal (EC-100)
  permission_status:   enum { VALID, SCOPE_REDUCED, BLOCKED }   // PRV result for the requester at this moment (EC-108)
}

StaleCheckResult {
  status:          enum { FRESH, STALE_REJECTED, STALE_REFETCHED }
  stale_item_ids:  string[]
  rejection_reasons: StaleRejectionReason[]
  refetch_required: boolean
  action_taken:    enum { SERVED, REJECTED, REFETCHED }
}

StaleRejectionReason {
  item_id:     string
  cache_type:  enum { EXACT, SEMANTIC, TOOL_RESULT, EMBEDDING, PROVIDER_NATIVE, APPLICATION, CONTEXT, RESUME_ITEM, SUBAGENT_RESULT }
  reason:      enum { FRESHNESS_FLAG_FALSE, TTL_EXPIRED, POLICY_VERSION_MISMATCH,
                      DEPENDENCY_CHANGED, SOURCE_TIMESTAMP_NEWER,
                      CONTEXT_VERSION_MISMATCH, WORKFLOW_VERSION_MISMATCH,
                      PERMISSION_REDUCED, EXECUTION_NOT_ACTIVE }
}
```

> **Action on STALE:** Re-fetch or re-execute. Never serve stale silently. Always emit `StaleResultEvent` to observability (§23.2).
>
> **Edge-case representation (Stage 4 continuation 6, `INTF-EXEC-EC-REPRESENTATION`).** The reasons and inputs could not express four outcomes the edge cases require. `EC-125`: a hit whose stamped `context_version` or `workflow_version` differs from current is a miss unless the cache type's semantics explicitly make that dimension irrelevant (documented, not assumed): `CONTEXT_VERSION_MISMATCH`, `WORKFLOW_VERSION_MISMATCH`, compared against `StaleCheckContext`. `EC-108`, `EC-133`: reuse re-checks current permission: `PERMISSION_REDUCED` from `permission_status`. `EC-100`: a result whose execution is no longer active is discarded from the active path and kept for audit and cost accounting only, and the event distinguishes "terminal execution" from "authorization or context invalidated": `EXECUTION_NOT_ACTIVE` versus the others. `EC-098` and `ES §41.9` name the prompt cache (`policy_version` on every hit), which is the `PROVIDER_NATIVE` type of `cache-strategy.md`. Every cache lookup and every tenant-scoped validation takes the resolved `scope` (TS-3); the check runs in addition to the tenant, authorization, policy and freshness checks (`EC-125` item 2). `StaleResultEvent` in `architecture.md` §46.2.11 and the edge cases is the logical name of the registered event `STALE_RESULT_REJECTED` (§42.14, payload `execution_id`, `cache_type`, `item_ids`, `reason`); it is emitted for `STALE_REJECTED` and `STALE_REFETCHED` alike (`EC-098` item 3). A stale hit is a miss, never a serve (`EC-098`). Stated: the reasons' causes and the miss rule. Derived: the enum member and `StaleCheckContext` names. **Timing (`EC-202`, `EC-204`; Stage 4 continuation 7):** `StaleCheckContext` is captured at the serve decision, immediately before the content is served, not at lookup: a context-version mismatch or a permission change that lands between lookup and serve invalidates the hit, and the permission status is the current one. If a revocation and a serve still coincide so that stale content is served, the response is treated as compromised (`EC-202` item 2): the served content's provenance is logged as an `AuditRecord` (`action = CACHE_REUSE`, outcome `FAILURE`), and any follow-on action based on it is blocked through PRV (`blocked_steps`, §42.8) until re-authorized; the outcome is never a fallback to serving the cached content. A late `APPROVED` resolution for an execution that is already superseded or cancelled is recorded for audit and is not dispatched (`EC-180`; `action = APPROVAL`, the dispatch block of §42.12).

---

### 42.12 Supersession Manager (SPM)

*Traceability: ARCH §46.2.12; SPEC §41.7; OBJ-015*

```
interface SupersessionManager {
  supersede(scope: TenantIsolationContext,
            old_execution_id: string,
            new_request: ControlPlaneRequest)  -> SupersessionRecord
}

SupersessionRecord {
  supersession_id:      string
  old_execution_id:     string
  new_execution_id:     string
  superseded_at:        ISO8601 string
  final_token_ledger:   TokenLedgerSnapshot    // Old execution accounting closed
  completed_actions_transferred: CompletedStep[]    // After freshness validation
  audit_entry_old:      AuditRecord
  audit_entry_new:      AuditRecord
}
```

> **Protocol:** (1) Mark old execution `SUPERSEDED`; (2) Finalize old token/cost accounting; (3) Issue new `execution_id`; (4) SRP-validate any shared context before re-use; (5) Transfer freshness-validated `completed_actions` to new execution's WVM.
>
> **Edge-case representation (Stage 4 continuation 6, `INTF-EXEC-EC-REPRESENTATION`).** The order above is the Engineering Specification's (§41.7 items 1 to 5); `architecture.md` §46.2.12 had steps 4 and 5 reversed and is corrected to match. Both executions and the new request must lie in the one resolved `scope` (TS-3, TS-6): a request or execution of another scope is refused and nothing is superseded. Supersession does not orphan non-idempotent work: every `InFlightAction` (§42.3) of the old execution stays tracked to completion, its result is recorded against the old execution's audit trail, and the new execution checks it before repeating the action (`EC-101`); an uncertain outcome is carried, never dropped (`EC-131` item 3). `SCN-CMP-005` and `SCN-CMP-030` add that the new execution must not assume either success or failure of an `OUTCOME_UNCERTAIN` action: it is not transferred into the new execution's `completed_actions` and is not auto-retried until its actual outcome is verified, and only then does it count as completed. The scenario words this as supersession not proceeding "to a new execution" until then; `EC-101` and Engineering Specification §41.7 allow a new `execution_id` to be issued, so the compatible reading applied here (derived) is that the new execution is issued but every step that depends on or would repeat the uncertain action waits for the verification. From the moment of step 1, any dispatch by the old execution (model call, tool call, memory write, checkpoint write) is blocked at the dispatch point and recorded as an `AuditRecord` with `action = EXECUTION_TRANSITION` and `details.reason = SUPERSEDED_ACTION_BLOCKED` (`EC-102`; no separate event type is registered). Two executions addressing one logical task (same idempotency key or clear duplicate intent) are resolved by superseding one, never by letting both complete (`EC-103`). A superseded execution is never a valid contender in cross-execution reconciliation (`EC-210`, §43.12). Stated: the order, the in-flight tracking, the dispatch-point block, the single authoritative execution. Derived: the scope argument and the audit encoding of `SUPERSEDED_ACTION_BLOCKED`.

---

### 42.13 Recovery Coordinator (RCO)

*Traceability: ARCH §46.2.13; SPEC §41.6 (Resume Protocol); OBJ-016*

```
interface RecoveryCoordinator {
  resume(request: ResumeRequest) -> ResumeDecision
}

ResumeRequest {
  execution_id:  string
  tenant_id:     string
  requested_by:  string    // component_id or user_id
  requested_at:  ISO8601 string
}

ResumeDecision {
  status:             enum { RESUME, RESULT_ALREADY_AVAILABLE, PRECONDITION_FAILED }
  resume_from_step:   string | null        // First unresolved step; populated on RESUME
  available_result:   any | null           // Populated on RESULT_ALREADY_AVAILABLE
  failed_preconditions: ResumePreconditionFailure[]   // Non-empty iff PRECONDITION_FAILED; every failed step, not only the first (EC-138)
  steps_to_skip:      CompletedStep[]      // Completed actions; never re-executed
}

ResumePreconditionFailure {
  step:    enum { PERMISSION_REVALIDATION, POLICY_REVALIDATION, MODEL_AVAILABILITY,
                  CONTEXT_FRESHNESS, STATE_RECONCILIATION }
  detail:  string
}
```

> **Resume Protocol (SPEC §41.6):**
> 1. Load `CheckpointRecord` from CPM.
> 2. Run PRV — revalidate permissions against current authorization state.
> 3. Run DPE — revalidate policy; additive changes: `NO_ACTION`; restrictive security: suspend+revalidate.
> 4. Run CAR — revalidate model availability; activate failover if needed.
> 5. Consult WVM `completed_actions` — skip all completed steps.
> 6. Run SRP on all external context items.
> 7. Run RE — confirm full state consistency.
> 8. If objective already satisfied by `completed_actions`: `RESULT_ALREADY_AVAILABLE`.
> 9. If all pass: `RESUME` from the first unresolved step.
> 10. If any step 2–7 fails: `PRECONDITION_FAILED` with specific cause.
>
> **Invariant:** Resume NEVER blindly replays completed steps.
>
> **Compound outcomes (Stage 4 continuation 7, `INTF-RCO-COMPOUND`).** `EC-138` requires the permission finding (`EC-107`) and the stale-cache finding (`EC-098`) found in the same resume pass to be surfaced **together** in `RESUME_PRECONDITION_FAILED` (the `PRECONDITION_FAILED` status above), and requires that resolving one does not resume while the other stands. The single `failed_precondition` could not carry two findings, so it is now the list `failed_preconditions`; steps 2 to 7 all run and every failure is collected (the checks are independent, `EC-138` item 1; none is skipped because an earlier one failed). A resume that stands on a partial list never proceeds. `CHECKPOINT_INVALID` (`EC-090`, `EC-134`) is the edge-case name for a checkpoint that is missing, corrupt or purged on its retention schedule; at this interface it is `PRECONDITION_FAILED` with step `STATE_RECONCILIATION` (`SCN-WF-004`, `SCN-CMP-071`): no partial resume, an earlier valid checkpoint is offered if one exists, otherwise a fresh `execution_id` is required. `EC-205`: when CAR returns `NO_ELIGIBLE_MODEL` at step 4 (§42.10), the failure is `MODEL_AVAILABILITY`; the full reconciliation of steps 2 to 7 still runs against the selected model if CAR fails over, never against the unavailable original; with no eligible model the execution stays `SUSPENDED_PROVIDER_UNAVAILABLE` and the result is `PRECONDITION_FAILED` with a stated reason, not a retry loop. Stated: the simultaneous surfacing, the no-resume-while-any-fails rule, the fail-closed state. Derived: the list shape.

---

### 42.14 New Event Types (Extension to §23.2)

The following event types are added to the Standard Event Types table defined in §23.2:

| Event Type | Source Component | Payload (key fields) |
|---|---|---|
| `EXECUTION_ADMITTED` | ESM | `execution_id`, `request_id`, `tenant_id` |
| `EXECUTION_SUPERSEDED` | SPM | `old_execution_id`, `new_execution_id`, `reason` |
| `EXECUTION_SUSPENDED` | ESM | `execution_id`, `cause`, `suspension_substate` |
| `EXECUTION_RESUMED` | RCO | `execution_id`, `resume_from_step`, `steps_skipped` |
| `EXECUTION_TERMINAL` | ESM | `execution_id`, `terminal_state`, `reason` |
| `CONTEXT_TIER_VIOLATION` | CIG | `execution_id`, `item_id`, `tier`, `action_blocked` |
| `CONTEXT_EXPANDED` | CEC | `execution_id`, `item_id`, `new_token_cost` |
| `CONTEXT_EXPANSION_BLOCKED` | CEC | `execution_id`, `tokens_needed`, `tokens_available` |
| `PERMISSION_SCOPE_REDUCED` | PRV | `execution_id`, `identity_id`, `invalidated_cache_count` |
| `POLICY_REVALIDATION_REQUIRED` | DPE | `execution_id`, `from_version`, `to_version`, `action` |
| `MODEL_FAILOVER_ACTIVATED` | CAR | `execution_id`, `from_model`, `to_model`, `reason` |
| `STALE_RESULT_REJECTED` | SRP | `execution_id`, `cache_type`, `item_ids`, `reason` |
| `CHECKPOINT_WRITTEN` | CPM | `execution_id`, `checkpoint_id`, `steps_completed` |
| `RECONCILIATION_FAILED` | RE | `execution_id`, `failed_checks`, `stage_blocked` |

---

### 42.15 Fail-Safe Classification (Extension to §22.2)

The following rows extend the Per-Stage Fallback Requirements table in §22.2:

| Stage | Default Fallback | Fail-Safe? |
|---|---|---|
| ESM — `admit()` | REJECT (invalid request) | No |
| ESM — `reconcile()` | BLOCK next stage; surface failure | No |
| CVM — tier violation | EVICTION_PROHIBITED; block stage | No (fail-closed) |
| CIG — `TIER_VIOLATION` | Block inference; surface to caller | No (fail-closed) |
| CEC — `BUDGET_EXCEEDED` | Suspend workflow; surface event | Yes (structured partial) |
| CEC — authorization, screening or scope check fails on re-admission | Refuse the re-admission and fail closed: `REFUSED` with `refusal_cause` `NOT_AUTHORIZED`, `SCREENING_FAILED` or `SCOPE_MISMATCH` (§42.7; derived from the PRV row, the §43.5 invariant, `SEC-016` and TS-8; `ARCH46-CEC-ADMISSION` resolved) | No (fail-closed; derived) |
| WVM — cannot be consulted before a tool call or sub-agent spawn | Block that call or spawn (derived from the §42.3 invariant that WVM "must be consulted before every tool call and sub-agent spawn"; not stated as a failure rule) | No (fail-closed; derived) |
| RE — any of the six checks fails | Block the next pipeline step and surface the specific failure (§42.5 invariant, stated); check 6, model availability, defers to the CAR row | No (fail-closed) |
| SPM — the audit entry for the superseded or the new execution cannot be written | Fail closed: supersession is not completed and the new execution is not admitted; surface the failure (stated: Problem Statement §51.7 requires the SUPERSEDED mark in the audit record, and §51.10 fails a request whose mandatory audit write fails; `EC-198`) | No (fail-closed; stated) |
| SPM — freshness validation of shared context items or of completed actions fails | Do not admit the unvalidated context and do not hand over the unvalidated `completed_actions` (stated: §51.7 hands them over only after freshness validation); a non-idempotent action among them is reconciled, never re-executed blindly (derived from RCO's rule and `EC-101`, `EC-131`) | Hand-over: yes (fail-open to re-work); non-idempotent actions: no |
| SPM — finalizing the superseded execution's token and cost accounting fails | Close its ledger entry as unverified and never with estimated figures (derived: root rule 5; §51.7 requires finalization but states no failure rule); the new execution is not blocked | Yes (accounting only; derived) |
| PRV — authorization failure | Block affected steps; fail-closed | No |
| DPE — `SUSPEND_REQUIRED` | Suspend + revalidate; fail-closed | No |
| CAR — provider outage | Activate failover cascade | Yes (fail-open to next model) |
| CAR — no eligible model, or an eligibility check cannot be performed | `NO_ELIGIBLE_MODEL`: execution moves to `SUSPENDED_PROVIDER_UNAVAILABLE` with its checkpoint, and the caller receives PARTIAL, `status = PROVIDER_UNAVAILABLE` (PS §51.5; `EC-110`). Never return a candidate whose check did not run; never widen the authorization boundary | No (fail-closed on eligibility; derived mapping) |
| SRP — stale result | Reject; re-fetch or re-execute | Yes (fail-open) |
| CPM — checkpoint write failure, internal trigger (every 3 steps, before a long-running tool call, on interruption) | Warn; continue without checkpoint (stated by this row; resumability is reduced and the warning is the signal) | Yes (fail-open; stated) |
| CPM — checkpoint write failure on an explicit client `CheckpointRequest` | Return the failure to the requester as an error and never report a checkpoint that does not exist; the execution itself continues (derived: an explicit request is a client operation whose requested result was not achieved, not an optimization stage, and §51.10's fail-open covers optimization-stage failures; §51.6 requires checkpointing to be supported) | No for the request (surfaced); execution continues |
| CPM — checkpoint write failure before a non-idempotent action | The internal-trigger row applies; the action stays protected because WVM is consulted before every call (§42.3 invariant) and RCO never blindly replays; a stricter rule (block the action without a checkpoint) is not stated by any source and is not added | Yes (fail-open; stated) |
| RCO — `PRECONDITION_FAILED` | Surface specific failure; no resume | No |

---

> **Fail-safe classification completed (Stage 4 continuation 4, 2026-12-21; `ARCH46-FAILSAFE-ROWS` resolved).** The table had 11 rows for 13 components. It now classifies every component: RE, WVM and CEC refusals (earlier in Stage 4), and SPM and CPM above, each marked *stated* (a source says it) or *derived* (it follows from a cited invariant and no source states it). Sources: Problem Statement §51.6, §51.7, §51.10; `architecture.md` §46.2.4, §46.2.12; §42.3 and RCO invariants; root rules 2 and 5. Traceability to existing edge cases: CPM `EC-088`, `EC-090`, `EC-130`; SPM `EC-100`, `EC-101`, `EC-102`, `EC-103`, `EC-129`, `EC-131`. **Disclosed limitation:** no edge case or scenario exercises the *failure* of a supersession step or of an explicit-checkpoint write (the cited ones cover races, ownership and integrity), so the derived rows have no dedicated test requirement yet; adding edge cases would change the corpus-wide counts (`SOURCE-GAP-EXECPLAN-52`) and is not done here. The CEC refusal status is defined in §42.7 (`ARCH46-CEC-ADMISSION`, resolved in Stage 4 continuation 5).

### 42.16 Consistency Check (§42)

| Check | Status |
|---|---|
| All 13 new interfaces are additive — no existing interface modified | PASS |
| ESM `ExecutionStateSnapshot` fields consistent with SPEC §41.2.1 state table | PASS |
| CVM tier enforcement consistent with SPEC §41.4 Tier 0–4 definitions | PASS |
| WVM `completed_actions` append-only invariant consistent with SPEC §41.2.3 | PASS |
| CPM `CheckpointRecord` minimum fields consistent with SPEC §41.6 | PASS |
| RE six-check list consistent with ARCH §46.2.5 reconciliation checks | PASS |
| CIG `TIER_VIOLATION` fail-closed consistent with SPEC §41.10 and SEC-001–010 | PASS |
| CEC expansion protocol consistent with SPEC §41.4 Context Expansion section | PASS |
| PRV fail-closed consistent with SEC-002, SEC-007 | PASS |
| DPE policy pinning rule consistent with SPEC §41.8 | PASS |
| CAR failover requirements consistent with ARCH §46.2.10 | PASS |
| SRP detection methods consistent with SPEC §41.9 case table | PASS |
| SPM supersession protocol consistent with SPEC §41.7 | PASS |
| RCO 10-step resume protocol consistent with SPEC §41.6 | PASS |
| New event types do not conflict with §23.2 standard event types | PASS |
| New fallback rows do not conflict with §22.2 existing stage fallbacks | PASS |
| All new interfaces carry `tenant_id`; tenant isolation invariants maintained | PASS |
| No raw credentials in any new interface field | PASS |
| No provider-specific field in any new core schema | PASS |

> [!IMPORTANT]
> **SECTION 42 CONSISTENCY CHECK: PASSED (19/19)**
>
> All 13 Dynamic Execution interface definitions are internally consistent,
> fully traceable to ARCH §46, SPEC §41, and PS §51.
> No existing interface (INTF-001–049) has been modified.
> All security invariants are preserved or extended.

---

## 43. Hardening Interfaces — Operating Model, Governance, and Trust Boundaries (2026-09-15)

**Amendment:** EAIOC-INTF-001 v1.2.0 — Hardening Pass, 2026-09-15 (propagated 2026-09-16)
**Traceability:** PS §52 (H01–H20); ARCH §47; SPEC §42; OBJ-023–035; SEC-011–016; NFR-014; AC-039–053

> [!IMPORTANT]
> This section is additive. All interfaces in §1–42 remain unchanged. These interfaces give concrete contract shape to the 9 new/extended components introduced in ARCH §47 (SGE, DGE, TMG, HAG, CIS, FTR, XEC, SPC, VCL). All new interfaces follow the same schema conventions as §1–42: provider-neutral, tenant-scoped, fail-open for optimization, fail-closed for security. Where a new interface's responsibility overlaps an existing one (e.g., DGE and `PIIClassifier`, TMG and `AuthorizationService`), the new interface **extends and references** the existing one rather than duplicating its contract.

---

### 43.1 Spend Governance Engine (SGE)

*Traceability: ARCH §47.2.1; SPEC §42.5; PS §52.5; OBJ-027; SEC-011; AC-043*

```
interface SpendGovernanceEngine {
  evaluate_budget(execution_id: string, scope: BudgetScope,
                  projected_cost: float)                 -> BudgetEvaluationResult
  record_spend(execution_id: string, actual_cost: float)  -> SpendLedgerUpdate
  detect_runaway(scope: BudgetScope)                      -> RunawayDetectionResult
  activate_circuit_breaker(scope: BudgetScope)             -> void
  reset_circuit_breaker(scope: BudgetScope)                -> void
}

BudgetScope {
  scope_type: enum { TENANT, ORGANIZATION, USER, APPLICATION }
  scope_id:   string
}

BudgetEvaluationResult {
  status:                  enum { WITHIN_BUDGET, THROTTLED, HALTED }
  scope:                   BudgetScope
  remaining_budget:        float
  projected_cost:          float
  circuit_breaker_active:  boolean
  evaluated_at:            ISO8601 string
}

RunawayDetectionResult {
  detected:            boolean
  scope:               BudgetScope
  acceleration_factor: float    // vs. historical baseline
  action_recommended:  enum { NONE, THROTTLE, HALT }
}

SpendLedgerUpdate {
  scope:           BudgetScope
  cost_recorded:   float
  cumulative_spend: float
  recorded_at:     ISO8601 string
}
```

> **Invariant (SEC-011):** `BudgetEvaluationResult` is never consulted in place of `AuthorizationDecision` (INTF-038, §21.2) or `EnforcementResult` (INTF-036, §20.2). `WITHIN_BUDGET` never implies authorized; `HALTED` is never inferred from a failed authorization check. A caller that receives both must apply both independently.
>
> **Failure Behavior:** if `evaluate_budget()` cannot determine remaining budget, `status` defaults to the tenant's policy-configured safe default (`THROTTLED` or `HALTED`) — never `WITHIN_BUDGET` by default.

---

### 43.2 Data Governance Engine (DGE)

*Traceability: ARCH §47.2.2; SPEC §42.7; PS §52.7; OBJ-029; SEC-012, SEC-013; AC-045*

```
interface DataGovernanceEngine {
  classify(content_ref: string, context: ClassificationContext)  -> SensitivityClassificationResult
  get_retention_policy(surface: DataSurface, tenant_id: string)  -> RetentionPolicy
  request_deletion(subject_ref: string, tenant_id: string)       -> DeletionRequestRecord
  get_deletion_propagation_status(deletion_id: string)           -> DeletionPropagationReport
}

SensitivityClassificationResult {
  classification:        enum { SENSITIVE, NON_SENSITIVE, UNKNOWN }
  pii_result:             PIIClassificationResult | null    // INTF-040 (§21.4); reused, not duplicated
  encryption_required:    boolean
  caching_eligible:       boolean
  residency_constraint:   string | null
  classified_at:          ISO8601 string
}

DataSurface: enum { CACHE_EXACT, CACHE_SEMANTIC, MEMORY, LEDGER, LOG, TRACE, CHECKPOINT }

RetentionPolicy {
  surface:         DataSurface
  tenant_id:       string
  retention_days:  integer
}

DeletionRequestRecord {
  deletion_id:   string
  subject_ref:   string
  tenant_id:     string
  requested_at:  ISO8601 string
}

DeletionPropagationReport {
  deletion_id:          string
  surfaces_cleared:     DataSurface[]
  surfaces_pending:     DataSurface[]
  surfaces_holding_data: SurfaceHoldRecord[]    // Still holds data derived from the source
  verified:             boolean
}

SurfaceHoldRecord {
  surface:      DataSurface
  item_refs:    string[]
  reason:       string
}
```

> **Invariant (SEC-012):** `UNKNOWN` classification is treated as `SENSITIVE` for admission, caching, and retention purposes until resolved. This is a Tier 0 (SEC-protected) concern per ARCH §46's tier model and is never overridden by relevance score or budget pressure.
>
> **Failure Behavior:** a `classify()` failure defaults `classification` to `SENSITIVE` — never `NON_SENSITIVE`.

---

### 43.3 Tool/MCP Trust Gate (TMG)

*Traceability: ARCH §47.2.3; SPEC §42.11; PS §52.11; SEC-014; AC-048*

```
interface ToolMCPTrustGate {
  authenticate_identity(tool_id: string, mcp_server_id: string | null) -> IdentityVerificationResult
  validate_schema(tool_id: string, schema: ToolDefinition,
                  previous_schema_hash: string | null)                 -> SchemaValidationResult
  check_staleness(tool_id: string)                                     -> ToolFreshnessResult
  trust_decision(tool_id: string, call_context: ToolCallContext)       -> ToolTrustResult
}

IdentityVerificationResult {
  authenticated: boolean
  identity_id:   string
  verified_at:   ISO8601 string
}

SchemaValidationResult {
  valid:                     boolean
  schema_hash:               string
  changed_since_last_call:   boolean
  integrity_event_ref:       string | null
}

ToolFreshnessResult {
  fresh:                  boolean
  last_revalidated_at:    ISO8601 string
  revalidation_interval_s: integer
}

ToolTrustResult {
  status: enum { TRUSTED, SCHEMA_STALE, UNAUTHORIZED, QUARANTINED }
  reason: string | null
}
```

> **Note:** Authorization itself is delegated to `AuthorizationService.check_tool_access` (INTF-038, §21.2); TMG's trust decision is evaluated independently of TE-x's cost/ROI signal (INTF-019, §10.3) — efficiency never substitutes for a trust decision. TMG extends `ToolDefinition` (INTF-017, §10.1) and `CL-003`-style dependency invalidation (ARCH §15.3) to tool/MCP version changes specifically.
>
> **Failure Behavior:** an identity or schema-integrity failure returns `QUARANTINED` (fail-closed) — not an optimization fallback to using the untrusted tool anyway.

---

### 43.4 Human Approval Gate (HAG)

*Traceability: ARCH §47.2.4; SPEC §42.13; PS §52.13; SEC-015; OBJ-033; AC-050*

```
interface HumanApprovalGate {
  requires_approval(action: ProposedAction, policy: OptimizationPolicy) -> ApprovalRequirement
  request_approval(action: ProposedAction, risk: RiskClassification)    -> ApprovalRequest
  get_approval_status(approval_id: string)                              -> ApprovalStatus
  resolve_approval(approval_id: string, decision: enum { APPROVE, DENY },
                    approver_id: string)                                -> ApprovalResolution
}

ProposedAction {
  action_id:     string
  execution_id:  string
  action_type:   string
  reversible:    boolean
  description:   string
}

RiskClassification {
  risk_tier:              enum { LOW, MEDIUM, HIGH, CRITICAL }
  designated_for_approval: boolean
  policy_id:              string
}

ApprovalRequirement {
  required: boolean
  risk:     RiskClassification
}

ApprovalRequest {
  approval_id:    string
  action_id:      string
  requested_at:   ISO8601 string
  timeout_at:     ISO8601 string
  policy_version: string
}

ApprovalStatus {
  approval_id: string
  status:      enum { AWAITING_APPROVAL, APPROVED, DENIED, EXPIRED }
}

ApprovalResolution {
  approval_id:  string
  status:       enum { APPROVED, DENIED, EXPIRED }
  approver_id:  string | null
  resolved_at:  ISO8601 string
  audit_ref:    string
}
```

> **Note:** `requires_approval()` is policy/risk-driven per action — not every action routes through HAG. A non-designated action proceeds under the ownership model of §3.4/§43.10 without an approval gate. A pending approval follows the same suspension handling as any other interruption cause (`SuspensionMarker`, defined in §42.3 WVM; the HAG events `APPROVAL_REQUESTED` and `APPROVAL_RESOLVED` are in §43.11; reference corrected Stage 4 continuation 14).
>
> **Failure Behavior:** if the approval mechanism itself is unavailable, the gated action is blocked (fail-closed). On `timeout_at` expiry, the policy-defined default (deny, or escalate to a different approver) applies — never silent `APPROVED`.

---

### 43.5 Content Integrity Screen (CIS)

*Traceability: ARCH §47.2.5; SPEC §42.14; PS §52.14; SEC-016; OBJ-034; AC-051*

```
interface ContentIntegrityScreen {
  screen(content: ExternalContentItem) -> ScreeningResult
}

ExternalContentItem {
  item_id:      string
  execution_id: string
  source:       enum { RAG_CHUNK, SEARCH_RESULT, TOOL_RESULT, SUBAGENT_HANDOFF, MCP_RESULT }
  content_ref:  string
}

ScreeningResult {
  status:                enum { PASS, REJECT, QUARANTINE, SCREENING_UNAVAILABLE }
  injection_assessment:  InjectionAssessment | null
  confidence:            float | null
  security_event_ref:    string | null
  screened_at:           ISO8601 string
}

InjectionAssessment {
  technique_detected: string | null
  severity:           enum { NONE, LOW, MEDIUM, HIGH }
}
```

> **Invariant (SEC-016):** `screen()` MUST be called, and MUST return `PASS`, before an `ExternalContentItem` may be admitted, ranked, compressed, cached, or used to authorize a tool/action — for every `source` value, not only end-user input (already covered by the Sanitizer, §1's admission stage). This ordering requirement takes precedence over any Operating Mode preference (§43.10): precomputation may speed up the screening mechanism, but the screening step itself may not be skipped or deferred until after admission.
>
> **Failure Behavior:** `SCREENING_UNAVAILABLE` is fail-closed — the content is `REJECT`ed or `QUARANTINE`d, never silently admitted because the check itself failed.

---

### 43.6 Feasibility Tier Registry (FTR)

*Traceability: ARCH §47.10; SPEC §42.8; PS §52.8; OBJ-030; AC-046*

```
interface FeasibilityTierRegistry {
  declare_tier(platform_id: string, tier: FeasibilityTier,
               reachable_modules: string[])          -> TierDeclaration
  get_tier(platform_id: string)                       -> TierDeclaration | null
  redeclare_tier(platform_id: string, new_tier: FeasibilityTier,
                 reason: string)                      -> TierDeclaration
}

FeasibilityTier: enum {
  DEEP_NATIVE, GATEWAY_INTERCEPTION, PLUGIN_EXTENSION,
  PROTOCOL_TOOL_LEVEL, ADVISORY_OBSERVABILITY_ONLY
}

TierDeclaration {
  platform_id:               string    // e.g., "claude-code", "cursor", "github-copilot"
  tier:                      FeasibilityTier
  reachable_modules:         string[]    // Subset of DA-001–DA-025 module IDs (§13)
  unsupported_capabilities:  string[]
  declared_at:               ISO8601 string
}
```

> **Note:** `reachable_modules` bounds which fields of the `DeveloperAgentRequest` extension (INTF-024, §13.1) are actually populated for a given platform. A caller MUST NOT infer full-pipeline optimization coverage for a platform whose declared tier is `PROTOCOL_TOOL_LEVEL` or `ADVISORY_OBSERVABILITY_ONLY`.
>
> **Failure Behavior:** if actual platform access degrades below the declared tier at runtime (e.g., an extensibility API is deprecated), `redeclare_tier()` to a lower tier is required — silently continuing to claim the stale (higher) tier is prohibited.

---

### 43.7 Cross-Execution Coordinator (XEC)

*Traceability: ARCH §47.3.2; SPEC §42.12; PS §52.12; OBJ-032; AC-049*

```
interface CrossExecutionCoordinator {
  check_conflict(resource: SharedResourceRef, execution_id: string) -> ConcurrencyConflictResult
  reconcile(resource: SharedResourceRef,
            competing_execution_ids: string[])                      -> CrossExecutionReconciliationResult
  acquire_lock(resource: SharedResourceRef, execution_id: string,
               reason: string)                                       -> LockResult
  release_lock(resource: SharedResourceRef, execution_id: string)    -> void
}

SharedResourceRef {
  resource_type:    enum { FILE, TICKET, MEMORY_ENTRY, EXTERNAL_RESOURCE }
  resource_id:      string
  resource_version: string
}

ConcurrencyConflictResult {
  status:             enum { NO_CONFLICT, STALE_SNAPSHOT, VERSION_CONFLICT, LOCK_REQUIRED }
  current_version:    string
  requested_version:  string
}

CrossExecutionReconciliationResult {
  status:               enum { RECONCILED, BLOCKED }
  winning_execution_id: string | null   // null iff no contender may write (EC-210 item 2: both superseded or terminal)
  losing_execution_id:  string | null
  action:               string
}

LockResult {
  acquired:            boolean
  lock_id:             string | null
  holder_execution_id: string
  expires_at:          ISO8601 string | null
}
```

> **Note:** XEC extends `ReconciliationEngine` (INTF-054, §42.5) and `SupersessionManager` (INTF-061, §42.12) from single-execution to cross-execution scope; it does not replace either. Locking (`acquire_lock`) is required only where the shared resource/action is non-idempotent and concurrently reachable — not universally.
>
> **Failure Behavior:** an unresolvable conflict blocks the losing execution's write/action (`status = BLOCKED`) — never an unreconciled dual-write. Non-idempotent operations are never blindly replayed across executions, extending RCO's (INTF-062) resume-time invariant to cross-execution scope.
>
> **Nobody wins (Stage 4 continuation 7, `INTF-RCO-COMPOUND`).** `EC-210` item 2: a superseded execution's write is never a valid contender, regardless of arrival order (item 1), and when both contenders are found superseded the write is blocked entirely, applied for neither. `winning_execution_id` was non-nullable, so that outcome had no representation; it is now null exactly when `status = BLOCKED` and no execution may write. `RECONCILED` always names a winner.

---

> **Tenant-scope observation for §43.3 and §43.7 (Stage 4, 2026-12-21; new gap `INTF43-GOV-SCOPE`).** Read against §27.3, two governance interfaces take only unscoped identifiers. TMG's four operations take `tool_id` and `mcp_server_id` and no tenant or organization; XEC's `SharedResourceRef` is `(resource_type, resource_id, resource_version)` with no scope, and `LockResult.holder_execution_id` is returned to the caller. If `tool_id` or `resource_id` values are not globally unique across tenants, a trust decision, a staleness check, a conflict result or a lock could be shared or observed across tenants, the same class of failure as `EC-220`. The sources do not say whether these identifiers are globally unique, and `architecture.md` §47.3.2 does not mention tenant scope for XEC. §27.3's catch-all row (`NONCONFORMANT unless recorded`, `SOURCE-GAP-EXECPLAN-51`) already covers both implicitly; this note makes the two cases explicit and **adds no field** (adding a scope input is a contract change under the TS-3/TS-5 decisions, not made here). Separately, `architecture.md` §47.3.2 lists `RECONCILED` among the `ConcurrencyConflictResult` outputs while this section carries it in `CrossExecutionReconciliationResult`; the two are compatible if the architecture's output list is read as the union of the two interface results (architecture ranks above interfaces in the documented order, so no interface-side change is made, and none is needed unless a human decision says `ConcurrencyConflictResult` itself must carry `RECONCILED`). **Grounding and recommendation (Stage 4, second pass).** The same question runs through the whole tool surface: `ToolRegistry.get_tool(tool_id, version)` (§10.2) is also unscoped and only `discover_tools` carries `tenant_id`, so no source says whether a `tool_id` or `mcp_server_id` is global or per-tenant. The governing principle already exists in `EC-220` Expected Behavior 1 (an identifier is unique only within one resolved scope; an operation never resolves an identifier across scopes) and is not duplicated: this stays one gap, cross-referenced to `EC-220`, `SOURCE-GAP-EXECPLAN-51` and `-47`. **Recommended correction, not applied:** (1) key TMG identity, schema-hash, staleness and trust state by the resolved scope plus `tool_id`; (2) make `SharedResourceRef` carry the scope, so two scopes' identical `resource_id` values are distinct resources; (3) return `holder_execution_id` only to a caller in the same scope. These need a contract change (new required inputs are a MAJOR change under §24.1) and are not made here. **One security decision remains for the Product Owner:** whether a trust revocation or `QUARANTINED` result for a platform-wide MCP server may deliberately apply across tenants (a platform authority's act, strictly restrictive, but a cross-tenant effect that §27.3 does not currently permit or forbid). Until decided, an implementation must not assume these identifiers are globally unique, and must not share lock, trust or staleness state across tenants. **Recommended answer to the quarantine question (Stage 4; one option, not adopted).** Existing authority does not decide it: absolute tenant isolation (root rule 4, `conventions.md` §13.2) prohibits cross-tenant sharing of caches, memory, cost records and events, and `EC-220` forbids resolving an identifier across scopes, but a revocation of an MCP server identity is none of those and is not mentioned. The safest coherent behaviour is: (a) a tenant's own TMG state (schema hash, staleness, quarantine caused by that tenant's observations) stays strictly scoped and is never visible to or applied to another tenant; (b) a **platform-wide revocation** is allowed only as a record authored by a platform authority, containing the tool or server identity and the reason class and **no tenant data**, held in the platform security audit capability (§27.4, itself undesigned, `SOURCE-GAP-EXECPLAN-49`) and consumed read-only by each tenant's TMG as an additional reason to refuse; (c) no tenant's behaviour may trigger a revocation for other tenants without that authority, which would let one tenant deny service to the others or probe their use of a shared server. This is strictly restrictive (it can only add refusals), so it does not weaken fail-closed behaviour. **Unlocks:** the scoped TMG and XEC contracts above and the definition of the platform capability's inputs.

### 43.8 Self-Protection Controller (SPC)

*Traceability: ARCH §47.4.1; SPEC §42.3; PS §52.3; OBJ-025; NFR-014; AC-041*

```
interface SelfProtectionController {
  check_latency_budget(stage_id: string, elapsed_ms: integer)   -> LatencyBudgetStatus
  check_compute_budget(tenant_id: string, consumed_units: float) -> ComputeBudgetStatus
  report_overload_signal(signal: OverloadSignal)                 -> DepthSheddingDecision
  get_current_depth_tier(tenant_id: string)                      -> OptimizationDepthTier
}

LatencyBudgetStatus {
  within_budget: boolean
  elapsed_ms:    integer
  budget_ms:     integer
  action:        enum { CONTINUE, FAIL_OPEN }
}

ComputeBudgetStatus {
  within_budget:  boolean
  consumed_units: float
  budget_units:   float
}

OverloadSignal {
  queue_depth:     integer
  latency_p99_ms:  integer
  error_rate:      float
}

DepthSheddingDecision {
  new_depth_tier:              enum { LOW, MEDIUM, HIGH }
  shed_stages:                 string[]
  security_stages_preserved:   boolean    // MUST always be true
}

OptimizationDepthTier {
  tenant_id: string
  tier:      enum { LOW, MEDIUM, HIGH }
  reason:    string
}
```

> **Invariant (NFR-014):** `DepthSheddingDecision.security_stages_preserved` is always `true`. SPC may shed §5/§6-class optimization stages under backpressure but MUST NOT shed SGE (§43.1), DGE (§43.2), TMG (§43.3), HAG (§43.4), or CIS (§43.5) evaluation.
>
> **Failure Behavior:** on latency-budget exhaustion, `action = FAIL_OPEN` to the unoptimized path (never blocks the request) — *unless* doing so would skip a security/authorization/PII check, in which case the request fails closed per §25's precedence.

---

### 43.9 Verifier Calibration Layer (VCL)

*Traceability: ARCH §47.4.3; SPEC §42.6; PS §52.6; OBJ-028; AC-044*

```
interface VerifierCalibrationLayer {
  register_verifier(verifier: VerifierDescriptor)                        -> void
  verify(verifier_id: string, output: any, evidence: VerifierEvidence)   -> VerificationResult
  get_calibration(verifier_id: string)                                   -> CalibrationMetadata
  report_drift(verifier_id: string, observed_delta: float)               -> DriftEvent | null
}

VerifierDescriptor {
  verifier_id:    string
  verifier_type:  enum { UNIT_TEST, SCHEMA_VALIDATION, TYPE_CHECK, STATIC_ANALYSIS,
                         BUSINESS_RULE, CITATION_CHECK, FORMAT_VALIDATION,
                         LLM_JUDGE_SEMANTIC_EQUIVALENCE, TASK_SUCCESS_CHECK }
  deterministic:  boolean
}

VerifierEvidence {
  inputs_considered: map<string, any>
  method:            string
}

VerificationResult {
  passed:                boolean
  confidence:            float
  calibrated:            boolean
  acceptance_threshold:  float
  escalation_required:   boolean
}

CalibrationMetadata {
  verifier_id:        string
  benchmark_set_ref:  string
  calibrated_at:      ISO8601 string
  observed_accuracy:  float
}

DriftEvent {
  verifier_id:              string
  previous_acceptance_rate: float
  current_acceptance_rate:  float
  flagged_at:               ISO8601 string
}
```

> **Invariant (OBJ-028):** `VerificationResult.passed` is never exposed or consumed as unconditional ground truth. A deterministic verifier's `confidence` is definitionally `1.0`; a probabilistic verifier's `confidence` MUST be `< 1.0` unless `calibrated = true` against `CalibrationMetadata` from a benchmark set.
>
> **Failure Behavior:** below `acceptance_threshold`, `escalation_required = true` and the caller applies `FallbackStrategy` (INTF-041, §22.1) — restore the prior representation, escalate the model, or disable the technique. Silent acceptance is prohibited.

---

### 43.10 Shared Types: Operating Mode and Decision Ownership

*Traceability: ARCH §47.5, §47.6; SPEC §42.1, §42.2; PS §52.1, §52.2; OBJ-023, OBJ-024; AC-039, AC-040*

```
OperatingMode:     enum { SYNC, ASYNC, HYBRID }
DecisionOwnership: enum { ADVISORY, ENFORCEMENT, EXECUTION_OWNERSHIP }
```

These two enums are referenced — not redefined — by every interface in §1–§43 whose decision output carries the §3.4 extension fields (`OptimizationPlan.operating_mode` / `.decision_ownership`) or an equivalent per-decision field, including every interface newly defined in §43.1–43.9.

| Mode | Applies when | Example interfaces |
|---|---|---|
| `SYNC` | Decision depends on request-time-only information | INTF-002 (per-request stages), CIS (§43.5), HAG pending-decision path |
| `ASYNC` | Underlying information changes slowly relative to request volume | INTF-014/015 (Model Profiles), FTR (§43.6) declarations |
| `HYBRID` | A precomputed artifact is consulted synchronously with a freshness/confidence gate | INTF-012 (Cache), VCL (§43.9) |

> **Default rule:** an interface implementation that has not explicitly declared a `decision_ownership` value for a given decision defaults to `ADVISORY` (least authority) — never to `EXECUTION_OWNERSHIP` by omission.

---

### 43.11 New Event Types (Extension to §23.2)

The following event types are added to the Standard Event Types table defined in §23.2:

| Event Type | Source Component | Payload (key fields) |
|---|---|---|
| `BUDGET_THROTTLED` | SGE | `scope_type`, `scope_id`, `remaining_budget` |
| `BUDGET_HALTED` | SGE | `scope_type`, `scope_id`, `circuit_breaker_id` |
| `RUNAWAY_COST_DETECTED` | SGE | `scope_id`, `acceleration_factor` |
| `DATA_CLASSIFIED_SENSITIVE` | DGE | `item_id`, `classification` |
| `DELETION_PROPAGATED` | DGE | `deletion_id`, `surfaces_cleared` |
| `TOOL_TRUST_QUARANTINED` | TMG | `tool_id`, `reason` |
| `APPROVAL_REQUESTED` | HAG | `approval_id`, `action_id`, `risk_tier` |
| `APPROVAL_RESOLVED` | HAG | `approval_id`, `status`, `approver_id` |
| `CONTENT_SCREENING_REJECTED` | CIS | `item_id`, `source`, `severity` |
| `CONTENT_SCREENING_UNAVAILABLE` | CIS | `item_id`, `source` |
| `FEASIBILITY_TIER_DECLARED` | FTR | `platform_id`, `tier` |
| `FEASIBILITY_TIER_DOWNGRADED` | FTR | `platform_id`, `from_tier`, `to_tier` |
| `CROSS_EXECUTION_CONFLICT` | XEC | `resource_id`, `conflicting_execution_ids` |
| `OPTIMIZATION_DEPTH_SHED` | SPC | `tenant_id`, `from_tier`, `to_tier`, `cause` |
| `VERIFIER_DRIFT_DETECTED` | VCL | `verifier_id`, `delta` |

---

### 43.12 Fail-Safe Classification (Extension to §22.2)

The following rows extend the Per-Stage Fallback Requirements table in §22.2:

| Stage | Default Fallback | Fail-Safe? |
|---|---|---|
| SGE — budget evaluation unavailable | Policy-configured default (THROTTLED/HALTED) | No (conservative — never defaults to unconstrained spend) |
| SGE — spend vs. security independence | Budget decision never substitutes for a security/authorization/policy decision | No |
| DGE — classification unavailable | Treat as SENSITIVE | No (fail-closed) |
| TMG — identity/schema-integrity failure | QUARANTINED | No (fail-closed) |
| HAG — approval mechanism unavailable | Block gated action | No (fail-closed) |
| HAG — approval timeout | Policy default (deny/escalate) | No |
| CIS — screening unavailable | REJECT/QUARANTINE | No (fail-closed) |
| FTR — actual access degrades below declared tier | Redeclare lower tier | Yes (fail-open to reduced capability, never silent overclaim) |
| XEC — unresolvable conflict | Block losing execution's action | No |
| SPC — latency/compute budget exceeded | Fail open to unoptimized path | Yes — unless a security check would be skipped, then fail closed |
| VCL — result below acceptance threshold | Quality-aware fallback (escalate/restore/disable) | Yes (fail-open, conservative) |

---

### 43.13 Memory Authority (ESM Extension) (H09)

*Traceability: ARCH §47.3.1; SPEC §42.9; PS §52.9; OBJ-031; AC-047*

```
interface MemoryAuthorityCheck {   // Extension consumed by ESM (INTF-050); not a standalone store
  check_conflict(execution_id: string, memory_claim: MemoryClaim) -> MemoryConflictResult
}

MemoryClaim {
  entry_ref:      string    // References a MemoryEntry (INTF-028, §16)
  claimed_state:  map<string, any>
  memory_version: string    // Provenance tag on the agent-owned memory read
}

MemoryConflictResult {
  status:              enum { CONSISTENT, CONFLICT_DETECTED, UNRESOLVABLE }
  authoritative_source: enum { ESM, CVM, WVM, AUTHORIZATION }
  authoritative_value:  any
  claimed_value:        any
  surfaced_at:          ISO8601 string
}
```

> **Invariant (OBJ-031):** Agent-owned memory (INTF-028 `MemoryStore`, §16) is never authoritative over `ExecutionStateSnapshot` (INTF-050), `ContextVersionManager` state (INTF-051), `WorkflowVersionManager` state (INTF-052), or current authorization state (INTF-038). On `CONFLICT_DETECTED`, `authoritative_value` (from ESM/CVM/WVM/authorization) wins and the conflict is surfaced as an event — never silently resolved in the agent memory's favor. An `UNRESOLVABLE` conflict (ambiguous provenance) defaults to treating the memory claim as stale/untrusted for that decision.

---

### 43.14 Verified Net Optimization Economics (Accounting Extension) (H04)

*Traceability: ARCH §47.4.2; SPEC §42.4; PS §52.4; OBJ-026; AC-042*

This is an accounting extension to `OptimizationPlan` (INTF-002, §3.2) and `CostLedgerEntry` (INTF-047, §28), not a new component interface.

```
NetOptimizationValue {    // Extends OptimizationPlan's ECONOMICS block (§3.2)
  baseline_cost:              float
  optimized_cost:             float
  tokens_saved:                integer
  inference_cost_saved:        float
  optimization_compute_cost:   float    // From SPC (§43.8) budget metering
  retrieval_overhead:          float
  routing_overhead:            float
  cache_overhead:              float
  added_latency_ms:            integer
  retry_cost:                  float
  quality_degradation_cost:    float | null
  downstream_tool_cost:        float
  net_benefit:                 float
  net_benefit_confidence:      float
  verification_status:         enum { VERIFIED, UNVERIFIED }
}

OptimizationDecisionOutcome: enum { APPLY, SKIP, DO_NOT_OPTIMIZE, FALLBACK, REJECT, REQUIRE_REVALIDATION }
```

> **Invariant (OBJ-026, AC-002):** a technique is counted as a saving only when `NetOptimizationValue.net_benefit > 0` and applicable quality gates (§17) pass. Where any input term cannot be measured, `verification_status = UNVERIFIED` and the result is excluded from reported savings — never assumed favorable. `TOKEN REDUCTION != VERIFIED NET SAVINGS`: `tokens_saved` alone never sets `verification_status = VERIFIED`.

---

### 43.15 Anti-Scope Boundary (No Interface) (H20)

*Traceability: ARCH §47.13; SPEC §42.20; PS §52.20; OBJ-035*

No interface is defined for this requirement — it is a scope boundary, not a runtime contract, consistent with its treatment in `architecture.md` §47.13 (no component, no failure behavior, no observability). Per §35 (Implementation Boundary) and `architecture.md` §1.6: no interface in this document may be implemented in a way that makes the Control Plane itself the agent orchestrator, the IDE, the coding-agent UX, the model-training system, the provider, or the inference-runtime infrastructure. Any interface proposal that would require this is out of scope and must be flagged at design-review time, not built silently.

---

### 43.16 Consistency Check (§43)

| Check | Status |
|---|---|
| All 9 new interfaces are additive — no existing interface (INTF-001–062) modified | PASS |
| SGE independence from `AuthorizationService`/`PolicyEnforcer` (SEC-011) preserved — no shared mutable state | PASS |
| DGE `SensitivityClassificationResult` extends rather than duplicates `PIIClassificationResult` (INTF-040) | PASS |
| TMG trust decision independent of TE-x ROI signal (INTF-019) | PASS |
| HAG does not require approval for every action (policy/risk-driven only) | PASS |
| CIS ordering requirement (screen before admission) does not conflict with §43.10's HYBRID preference | PASS |
| FTR tier model consistent with ARCH §47.10's five declared tiers | PASS |
| XEC extends INTF-054/INTF-061 without altering single-execution reconciliation semantics | PASS |
| SPC `security_stages_preserved` invariant consistent with NFR-014 and the fail-open/fail-closed precedence in §25 | PASS |
| VCL never exposes `passed` as unconditional ground truth | PASS |
| New event types (§43.11) do not conflict with §23.2 or §42.14 existing event types | PASS |
| New fallback rows (§43.12) do not conflict with §22.2 or §42.15 existing stage fallbacks | PASS |
| All new interfaces carry `tenant_id` or `execution_id` sufficient for tenant scoping; tenant isolation invariants (§27) maintained | PASS |
| No raw credentials in any new interface field | PASS |
| No provider-specific field in any new core schema | PASS |
| §3.4 `OperatingMode`/`DecisionOwnership` extension fields correctly cross-referenced from §43.10 rather than redefined | PASS |
| Interface IDs INTF-063–071 do not collide with INTF-001–062 | PASS |
| Memory Authority (§43.13) references INTF-028/INTF-050–052/INTF-038 without redefining them | PASS |
| Net Optimization Economics (§43.14) extends INTF-002/INTF-047 rather than duplicating them | PASS |
| Anti-Scope Boundary (§43.15) correctly defines no interface, consistent with H20's nature as a scope boundary rather than a runtime contract | PASS |
| All of H01–H20 have an identifiable §43 representation (interface, extension, or explicit no-interface boundary statement) | PASS |
| OBJ-023–035 each traceable to a §43 subsection (§34.2 table plus §43.13/43.14) | PASS |

> **Qualification of this check (added Stage 4 continuation 14; no result re-derived).** This table is the author's generation-time self-check, not an independent assessment. Two statements no longer stand as written: the headline below says 20/20 while the table lists 22 rows, and the row "All new interfaces carry `tenant_id` or `execution_id` sufficient for tenant scoping" is contradicted for TMG and XEC by the observation after §43.7 (new gap `INTF43-GOV-SCOPE`, Product Owner decision D10-04): TMG's four operations take `tool_id` and `mcp_server_id` only, and XEC's `SharedResourceRef` carries no tenant or organization. The PASS values are retained as the historical record. Separately, `OptimizationDecisionOutcome` in §43.14 and the quality outcomes of `quality-gates.md` §6.2 are distinct enumerations that share two member names (`DO_NOT_OPTIMIZE`, `REQUIRE_REVALIDATION`); no source maps one to the other.

> [!IMPORTANT]
> **SECTION 43 CONSISTENCY CHECK: PASSED (20/20)**
>
> All 9 Hardening component interface definitions (INTF-063–071) plus the Memory Authority (§43.13), Net Optimization Economics (§43.14), and Anti-Scope (§43.15) extensions are internally consistent, fully traceable to ARCH §47, SPEC §42, and PS §52 (H01–H20). No existing interface (INTF-001–062) has been modified. All security invariants (fail-closed for security/authorization/PII, fail-open for optimization only) are preserved or extended.

## 44. T1.1 Sanitizer Contract (INTF-072) — added 2026-10-05

**Human decisions cited in this section:** HD-CG-P0.3-05, -06, -07 (2026-10-05, the INTF-072 contract shape), HD-CG-P0.3-08 (documentation-only correction), HD-CG-P0.3-09 (counter identity, applied below), HD-CG-P0.3-10 (null input, partially applied), HD-CG-P0.3-11 (EC-014 open gap), HD-CG-P0.3-18 (2026-10-06, counter-failure semantics at the T1.1 contract layer, applied in §44.4 and §44.5), HD-CG-P0.3-19 (2026-10-06, layer reconciliation with EC-114, applied in §44.4 and §44.5).

**Sources.** `architecture.md` §11.1 (purpose, capabilities, outputs, content-awareness caution); `architecture.md` §30 and the optimization fallback table (~line 1957); `conventions.md` §16.1 and §16.2 (T1.x fail-open RESTORE_ORIGINAL); `edge-cases.md` EC-014 (code-content routing) and EC-012 (local tokenizer estimates versus provider counts); `optimization-catalog.md` `TECH-001` (governing component, corrected to INTF-072 under this amendment). **Human decisions** (2026-10-05): HD-CG-P0.3-05 (input carrier), HD-CG-P0.3-06 (token counting), HD-CG-P0.3-07 (interface ID). Nothing in this section adds a field, enum, error code, validation rule or runtime behaviour beyond those decisions and the frozen text cited above.

**Scope.** T1.1 is the frozen-source normalization and token-counting stage. It is **not** a security-screening component. Screening of externally-sourced content is the Content Integrity Screen (CIS, §43.5, INTF-067), which is separate and fail-closed; nothing here implements or depends on CIS.

**Labelling.** The type and field names in §44 (`SanitizerOutput`, `TokenCounterIdentity`, `sanitized_input`, `token_count_pre`, `token_count_post`, `counter`, `counter_id`, `counter_version`) are author-chosen mappings of the §11.1 prose labels; they are not frozen text. Counting the pre-sanitization text over `user_input` and the post-sanitization text over `sanitized_input` is an INFERENCE from those labels. **T0.x normalization is unaffected:** the T1.1 fail-open rule does not alter the T0.x fail-closed REJECT rule (`conventions.md` §16.2; `interfaces.md` §22.2), which governs request canonicalization, a different component.

### 44.1 Input

The raw-input entry point is `ControlPlaneRequest.user_input` (`string | null`, INTF-001 §2.1), used directly as the input. No wrapper or input record type is introduced to bridge any gap (HD-CG-P0.3-05).

- `user_input` is `string | null` in INTF-001 and is REQUIRED only for non-batch requests (§2.1). Handling when it is null is decided by HD-CG-P0.3-10 (§44.4): T1.1 is not invoked. The current Java core (`ControlPlaneRequest`) already rejects a null `user_input` for non-batch requests, so the T1.1 rule matters for BATCH requests only; what a BATCH caller receives when T1.1 is not invoked is not yet defined (§44.4).
- `ContextItem.content_type` (§5.1) is **not** part of this input. It is reused only where an actual `ContextItem` exists and applies; at P0 the input is `user_input`, which is not a `ContextItem`.

### 44.2 Output

```
SanitizerOutput {
  sanitized_input:   string                  // §11.1 "Sanitized input"
  token_count_pre:   integer                 // §11.1 "Baseline token count (pre-sanitization)" — counted over the input text (INFERRED from the §11.1 label)
  token_count_post:  integer                 // §11.1 "Post-sanitization token count" — counted over sanitized_input (INFERRED from the §11.1 label)
  counter:           TokenCounterIdentity    // HD-CG-P0.3-06: identifies how both counts were produced
}

TokenCounterIdentity {
  counter_id:        string                  // = "JTOKKIT_CL100K_BASE" (HD-CG-P0.3-09): the EAIOC P0 local token estimator for T1.1; NOT the provider billing tokenizer (§44.4)
  counter_version:   string                  // = "1.1.0" (HD-CG-P0.3-09). Implementation basis: com.knuddels:jtokkit:1.1.0, encoding CL100K_BASE (documentation only; no encoding field is added to INTF-072)
}
```

### 44.3 Counting rule (HD-CG-P0.3-06)

1. `token_count_pre` and `token_count_post` **MUST** be produced by the same counter, identified by the same `counter_id` and `counter_version`, so that the two counts are comparable.
2. The counter is the EAIOC P0 local token estimator (HD-CG-P0.3-09). It is not the provider's billing tokenizer and is not described as the universal tokenizer for all providers. Provider-reported actual token usage remains a separate measurement used for provider, billing and cost reconciliation as already defined by the authoritative corpus; it is not a T1.1 counting input. No provider-specific counting semantics are added to T1.1. The counter is replaceable behind the T1.1 counting abstraction.
3. No alternate or fallback counter may be used without a separate human contract decision (HD-CG-P0.3-09, item 2). Any such counter must be identified in `TokenCounterIdentity` like the P0 counter.

### 44.4 Open items and decisions

- **Counter identity and version (RESOLVED by HD-CG-P0.3-09).** `counter_id = JTOKKIT_CL100K_BASE`, `counter_version = 1.1.0`. The implementation basis is `com.knuddels:jtokkit:1.1.0`, encoding `CL100K_BASE`. This counter is the EAIOC P0 local estimator used by T1.1 only; it is not the provider's billing tokenizer and is not described as universal. Implementation rules: keep the counter replaceable behind the T1.1 counting abstraction; no Python or Python-runtime dependency for T1.1; no tokenizer implemented from scratch. Earlier open wording, which said no frozen source names the counter, is superseded by this entry; EC-012 and `scenario-matrix.md` still refer to "the local tokenizer" generically and are not edited.
- **EC-014 applicability (OPEN — `SOURCE-GAP-EXECPLAN-19`; OUT OF SCOPE FOR `EXE-P0.3.B`, HD-CG-P0.3-11, -13).** `edge-cases.md` EC-014 routes items by `content_type = CODE`. The selected P0 input carrier, `user_input`, has no authoritative `content_type` field, so EC-014's routing condition has no P0 carrier. No `content_type` is added to `ControlPlaneRequest.user_input`, no wrapper is introduced, no routing semantics are invented, and `ControlPlaneRequest` is not modified for EC-014. The frozen code-preservation caution (`architecture.md` §11.1: the sanitizer "must not blindly remove syntax that is meaningful to the task") remains in force as stated there.
- **Null `user_input` (PARTIALLY RESOLVED by HD-CG-P0.3-10; `SOURCE-GAP-EXECPLAN-18`; NON-BLOCKING for `EXE-P0.3.B`, HD-CG-P0.3-12).** When `ControlPlaneRequest.user_input == null`: T1.1 is NOT invoked; T1.1 does NOT convert null to empty text; T1.1 does NOT define a new error code; the request is rejected or handled at the request-validation boundary before T1.1 (the T0.x boundary, `conventions.md` §16.2; `interfaces.md` §22.2). T0.x request canonicalization and T1.1 normalization remain distinct stages. [Label note, Stage 4 continuation 14: "T0.x" in this recorded decision text is the legacy label for the pre-pipeline request-validation boundary; `architecture.md` §10 defines T0.1–T0.3 as the Model Router, Task/Complexity Analyzer and Reasoning Budget Controller (`CONTRA-EXECPLAN-03`). The decision text is retained verbatim.] HD-CG-P0.3-10 fixes the non-invocation and no-conversion rules; the exact response at that boundary (which component, which existing error class, which response) is not specified and remains an open human decision.
  **Remaining sub-question (OPEN, `SOURCE-GAP-EXECPLAN-18`).** The numeric validation error code is not established. The corpus defines only the series `OPT-1xxx | VALIDATION | Request schema invalid` (§25.2), and §25.1 `ControlPlaneError` does not enumerate a specific code within it. No numeric code is invented here (HD-CG-P0.3-10, step 9). `OPT-1001`, which appears only in Java test code, is not an authoritative corpus code and is not used.
- **Token-counter failure (RESOLVED BY HD-CG-P0.3-18; `SOURCE-GAP-EXECPLAN-27`).** If the approved T1.1 counter fails while producing either `token_count_pre` or `token_count_post`, the counter failure propagates. T1.1 does NOT return a partial `SanitizerOutput`; does NOT return a `0`, `null`, stale, estimated or otherwise synthetic count; does NOT use a fallback counter; does NOT add a nullable count field or a `verified` field; does NOT add an error code or error schema; and does NOT map the failure to RESTORE_ORIGINAL. This applies only to failure of the token-counting operation. It does not modify the normalization-failure behaviour of §44.5. Consequence: if the counter fails while producing the RESTORE_ORIGINAL `token_count_post` (§44.5), that is still a counter failure and propagates; it is not a second RESTORE_ORIGINAL. Layer boundary (HD-CG-P0.3-19): HD-CG-P0.3-18 governs only the shape and result of the T1.1 stage contract. "Propagates" means the stage produces no result; it does NOT mean rejecting the user request. The surrounding pipeline's recovery of a failed optional optimization stage is governed by `edge-cases.md` EC-114, `architecture.md` §30 and `conventions.md` §16.1–§16.2 (T1.x fail-open), which are unchanged. `conventions.md` §14.4 governs only the unverified-accounting marking and is not the source of stage continuation. Sequence: T1.1 counter failure → no contract-valid `SanitizerOutput` → stage failure reaches the pipeline → EC-114 stage-level fallback: the failed T1.1 result is discarded, processing continues with the pre-stage (baseline) representation, the request is not rejected solely because T1.1 failed, the failure is logged, the failed optimization is excluded from savings and optimization-success reporting, and already-completed security, authorization and policy stages remain in effect. The `token_count_pre` / `token_count_post` fields are stage-local outputs of INTF-072, not the canonical `CostLedgerEntry` record; the canonical ledger's existing `unverified` rules are unchanged there, and no `verified` field is added to `SanitizerOutput`. The contract defines no fallback counter and no nullable count representation, so no contract-valid `SanitizerOutput` can exist without both counts. This is an intentional fail-without-result for the counting operation, not a new security policy and not a replacement for RESTORE_ORIGINAL. The counter identity above is unchanged: no downgrade to JTokkit 1.0.0 and no substitute counter without a new human decision.
- **Normalization transform set (OPEN, DEFERRED — `SOURCE-GAP-EXECPLAN-21` to `-26`; does not block the D0 no-op realization, HD-CG-P0.3-16).** `architecture.md` §11.1 lists the normalization operations only in prose (whitespace and formatting, irrelevant formatting, duplicated content, known UI noise, Unicode normalization) and defines no transform rule for any of them. This contract defines shapes and counting, not transforms, and no decision on record supplies the rules. Deferred by HD-CG-P0.3-16 (D0): no transform is implemented in P0.
- **RESTORE_ORIGINAL generic fallback recording (RESOLVED AT CONTRACT LEVEL FOR P0, HD-CG-P0.3-15; `SOURCE-GAP-EXECPLAN-20`).** No frozen source names a metric for the generic T1.1 RESTORE_ORIGINAL fallback. The only fallback counter cited, `sanitizer.code_sanitizer_fallback_count`, belongs to EC-014's code path, which is itself gated by `SOURCE-GAP-EXECPLAN-19`. The `EXE-P0.3.B` row's failure-path wording refers to "EC-014 (superseded: the authorized structured WARNING is used, HD-CG-P0.3-15)" for this fallback, so the gap should be re-checked when B is authorized. No metric name is invented to close it.

### 44.5 Fallback (frozen text; recording per HD-CG-P0.3-15)

If T1.1 normalization fails, `sanitized_input` is `user_input` returned verbatim (`architecture.md` §30, table row "Sanitization fails | Use original input"; `architecture.md` §23, "If sanitization fails: use original input verbatim"; `conventions.md` §16.1, "Sanitization fails | Use original input verbatim"; `conventions.md` §16.2, "T1.x — Context ops | Fail-open: RESTORE_ORIGINAL"). The count of the unchanged text, `token_count_post`, with the same counter (§44.3) is an INFERENCE from the §44.2 labels, not a frozen statement. This contract defines no failure code or failure-record type. This fallback covers normalization failure only. Token-counter failure is a different class: at the T1.1 contract boundary it propagates without a result (§44.4, HD-CG-P0.3-18), and the pipeline then applies EC-114 stage-level fallback to continue with the pre-stage representation (HD-CG-P0.3-19). Three distinct classes apply: (A) normalization failure → RESTORE_ORIGINAL (this section); (B) token-counter failure → no `SanitizerOutput` at the T1.1 contract boundary (§44.4); (C) pipeline handling of the failed optional T1.1 stage → EC-114 continuation with the pre-stage representation (§44.4). No fourth failure semantic exists. Recording (HD-CG-P0.3-15): when normalization fails and RESTORE_ORIGINAL applies, T1.1 emits exactly one structured WARNING log entry with `event_type = SANITIZER_FALLBACK_RESTORE_ORIGINAL` under the existing logging conventions (`conventions.md` §17.2, WARNING for a fallback). No dedicated metric is added, no persistent fallback record type is added, and the entry does not depend on EC-014. `SOURCE-GAP-EXECPLAN-20` is resolved at contract level for P0 on this basis. EC-014 continues to name only its code-path metric, which is not used here.

### 44.7 P0 realization: no-op normalization (HD-CG-P0.3-16, D0)

Human decision D0 (HD-CG-P0.3-16) fixes the P0 behaviour of T1.1 as follows. This is a **safe no-op normalization**, deterministic local token counting, and no content reduction. It is NOT a claim that the architecture's transforms have been implemented.

- `sanitized_input` = `user_input`, exactly and unchanged.
- `token_count_pre` = the deterministic count of the input text, using the approved P0 counter (`counter_id` `JTOKKIT_CL100K_BASE`, `counter_version` `1.1.0`, implemented with JTokkit).
- `token_count_post` = the deterministic count of the unchanged `sanitized_input`, with the same counter.
- Therefore, for P0, `token_count_pre == token_count_post`.

The five operations in `architecture.md` §11.1 are **DEFERRED** from P0 implementation and are registered individually: `SOURCE-GAP-EXECPLAN-21` (umbrella), `-22` (whitespace and formatting), `-23` (irrelevant formatting), `-24` (duplicated content), `-25` (known UI noise), `-26` (Unicode normalization form). They remain OPEN as implementation semantics. No heuristic, regex, normalization form, duplicate rule or content-sensitive behaviour is introduced for them. The 2–15% benefit stated in `architecture.md` §23 is neither realized nor validated by P0.

RESTORE_ORIGINAL (§44.5) and its structured WARNING are unchanged by D0.

### 44.6 Not in this contract

- No CIS behaviour (§43.5).
- No new error code, enum (beyond what is cited), validation rule, or runtime semantic.
- INTF-001 remains `ControlPlaneRequest`. It is referenced only for the `user_input` field and is not a T1.1 contract.

---

*Total interface definitions: 72 | Total schema types: 260+ | Total sections: 44*
*Authoritative source: `Ent_Agent_LLM_Inference_Opt_Control_Plane_problemstatement.txt` (as hardened 2026-09-15, PS §52; reconciled 2026-09-16, PS §51.13)*
*Architecture cross-reference: `architecture.md` (EAIOC-ARCH-001 Rev 1.3 at generation; the document header now reads Rev 1.4)*
*Engineering specification cross-reference: EAIOC-SPEC-001 Rev 1.4*
