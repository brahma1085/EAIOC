# EAIOC First-Slice Candidate Comparison — S4-35

Status: **assessment, not a decision.** One 12-point rubric for every candidate (C complete, P partial, M missing). Ratings are the analysts' (read-only, nothing run); each cites file and line in the appendices. A candidate cannot be READY while a mandatory security or correctness contract is missing.

## 1. Rubric result

| # | Criterion | S1 governed no-op + decision record | S2 trusted identity | S3 duplicate-block elimination (interim) | S4 idempotent execution | S5 exact cache |
|---|---|---|---|---|---|---|
| 1 | User outcome, demoability | P | P | P | P | M (no code) |
| 2 | Fit with core objective | P | P | P | P | C |
| 3 | Requirements / source completeness | C (AC-052 unsatisfiable by S1) | P | P | P (request-level idempotency requirement is INFERRED) | P |
| 4 | Architecture / interface completeness | P | P | P (interim stage has no INTF contract) | P | P |
| 5 | Identity / tenant / authorization | **M** | **M** | P (single request, no cross-request state) | P | **M** |
| 6 | Security / privacy / audit | P | **M** | P | P | **M** |
| 7 | State / idempotency / recovery | C (existing path only) | P | C (pure, stateless) | P (in-process only) | **M** |
| 8 | Error / fallback | P | P | C (fails open) | C (in-process) | P |
| 9 | Scenario / edge-case coverage | P | P | P | P | P |
| 10 | Dependencies | P | **M** | C | C | **M** |
| 11 | Implementation size (repository evidence) | P (decision record has no real decider) | P (no identity code) | C (mostly built) | C (built) | **M** |
| 12 | Verifiability | C for pass-through, P for the decision claim | P | P (structural only, no semantic equivalence, no cost saving) | P | P |

No additional candidate is justified: a baseline-versus-optimized comparison slice would need `run_optimized()`/`compare()` and `RegressionReport`, which are undeclared (SOURCE-GAP-EVAL-01), and governed single-provider execution with honest accounting already exists as the base the slices sit on.

## 2. Blockers by exact ID and owner

| Candidate | Architect | Product Owner | External evidence | Implementation prerequisite | Unrelated debt |
|---|---|---|---|---|---|
| S1 | A1 decision-record contract, A2 outcome-verification record without VCL, H1 (no component decides applicability), H6, enum collision (interfaces §5178 with §43.14 and quality-gates), INTF-045 is plan-keyed (needs `plan_id` and non-null cost/quality/routing fields S1 cannot fill), existing TECH-004 record ignored | P1 caller-asserted identity, P2 scope, P3 Q9 (partly decided in-process by an operator exception) | none | H3 change to approved `ExecutionOutcome`/`CentralExecutionLayer`; H4 retrievable explanation (SOURCE-GAP-EXECPLAN-01/-49); AuditRecord needs validated tenant (interfaces 2306), so no AuditRecord under caller-asserted identity | rows 105-107 beyond the decision record |
| S2 | -46 owner/carrier, -43 SecurityContext/AuthorizationContext, -47/-48/-49/-50, TS-1..TS-9 realization | D10-03 authentication mechanism, rows 33 (threat model) and 34 (credential lifecycle), D10-01/D10-04 if scope touches cache/policy-store/XEC | none | EXE-P1.1.A unapproved, EXE-P1.1.B blocked by -45; DC-5, N-5 (probably not needed for admission only: INFERRED) | cache, memory |
| S3 | S3-A1 interim vs canonical shape, S3-A2 structural-only gate vs per-optimization checkpoint, S3-A3 TS-5 applicability, S3-A4 EC-016/EC-017/SCN-OPT-001 scope | P1 caller-asserted identity, S3-P2 scope acceptance (interim, default-off, token-count-only) | any real saving or quality impact needs measurement (not authorized here) | none new for the existing stage; CVM versioning and the canonical `ContextItem[]` contract are future work | plan line 4847 notes the final reviewer edits as not re-reviewed (verification item) |
| S4 | whether request-level idempotency is a source-stated requirement; cross-process/durable semantics (ADR-0002/0006 only if distributed) | P3 consequences; P1 | none | distributed state | SCN-CONC-002 missing contract |
| S5 | AQ-CACHE-01..05, EC-034 hash-name inconsistency, SCN-CACHE-001 transition contradiction | D10-01, D10-05, D10-06, D10-07 | benchmark evidence for ADR-0001 | S2, DGE, CIS, ADR-0001 | none |

## 3. Ranking (DERIVED; the Product Owner decides)

1. **S3** is the leading candidate, **conditionally** (Outcome B): it is the only slice whose decision logic is real. Its APPLIED, NO_DUPLICATES, REJECTED_STRUCTURE, REJECTED_NO_SAVING, REJECTED_COUNTER_MISMATCH and FAILED_OPEN outcomes come from actual checks, so it avoids H1 (a manufactured no-optimization decision); it is default-off and fail-open; it has no cross-request state or cross-tenant comparison. No mandatory security contract was found missing for the interim stage as built, but that depends on S3-A3 and on P1. Its value is real token reduction only; no verified saving or semantic-equivalence claim is possible.
2. **S4** is mostly built and protective only; its source basis is thin and its cross-process behaviour is open.
3. **S1** is not ready: the headline claim (a recorded decision not to optimize) has no deciding component in documentation-to-code form, and several blockers stand.
4. **S2** is the prerequisite for any isolation claim and for S5, but it is blocked by Product Owner and Architect decisions that no analysis can close; it is the next package if P1 is declined.
5. **S5** is blocked on the most decisions and has no code.

## 4. S1 and DO_NOT_OPTIMIZE (design analysis only)

Documented owners of the applicability decision: OI-001 (`architecture.md` 1265-1289), OI-002 (1293-1314) and each module's `applicability()` (interfaces 485, 510-516); quality-gates Algorithm H (467-472) also selects DO_NOT_OPTIMIZE on risk. **No code owns it:** there is no `intelligence/` package, no `ApplicabilityResult`, no `OptimizationModule`; `OptimizationPlan.java` 19-22 and `P0JourneyTest` 145-147 and implementation-plan.md 281 say OI-001 is P4. DO_NOT_OPTIMIZE exists as a `SkippedStage.Reason` value (interfaces 465, in Java) and as a member of `OptimizationDecisionOutcome` (interfaces 5136, no field carries it) and as a quality outcome (quality-gates 91); the enums collide (interfaces 5178) and the corpus disagrees on the skip reason (SCN-NOPT-001 says NOT_APPLICABLE, SCN-OPT-005 says COST_EXCEEDS_BENEFIT). It does not appear in the request, policy, `ExecutionOutcome`, ledger or `AuditRecord` contracts. No component was synthesized.

## 5. S2 and trusted identity (contract-level alternatives, PROPOSED - NOT APPROVED)

Today identity is caller-asserted: `ControlPlaneRequest` carries `tenantId`/`organizationId` as plain strings checked only for non-blank; no `AuthenticationContext`, `TenantIsolationContext`, `SecurityContext` or `AuthorizationContext` Java type exists; the only tenant comparison (`PreExecutionBudgetGate` 81-83) compares two caller-supplied values; `CLI.md` 13-14 and `EaiocCli` 27-29 say no authentication and no tenant isolation. The sources require a trusted pair from an authenticated identity supplied as a separate input, compared by exact equality, fail-closed (`architecture.md` §49.2, `interfaces.md` §27.3 TS-1/2/8). Alternatives: **A** an injected resolver port with a deterministic fixture (no resolver configured means every request is rejected; proves comparison logic, not authentication; changes `CentralExecutionLayer`, `ExecutionCommand`, `ControlPlaneConfiguration`, the CLI classes); **B** defer authentication to a caller gateway under a documented trust assertion (smallest change; needs a Product Owner security decision); **C** document the first-slice limit and prepare the trusted-identity decision set. Caller-asserted identity is not endorsed as authoritative.

---

# Appendix A — S1 and DO_NOT_OPTIMIZE analysis (analyst output, verbatim)

# S4-35 analyst note: S1 (governed no-op execution) and the DO_NOT_OPTIMIZE trace

Read-only analysis. Repo HEAD a3f7e1f, tree clean at start. Labels: SOURCE-STATED (S), DERIVED (D), INFERRED (I), PROPOSED (P, not approved). Line numbers are from the live files read in this session. Nothing here decides for the Product Owner or Architect.

Paths: docs = D:\GenAI\Practice\Tok_Agent\docs ; code = D:\GenAI\Practice\Tok_Agent\control_plane\src\main\java\com\eaioc\controlplane (abbreviated cp/).

## 0. Headline findings

1. S: The only documented owners of the applicability / net-value decision are OI-001 (Optimization Decision Engine, architecture.md 1265-1289) and OI-002 (Cost-of-Optimization Controller, 1293-1314), and, per technique, each module's `applicability()` (interfaces.md 485, ApplicabilityResult 510-516; SCN-NOPT-001 cites INTF-003 §4.1). NO code exists for any of them: no `intelligence/` package, no `ApplicabilityResult`, no `OptimizationModule` in cp/ (ls of cp/ = accounting, application, benchmarking, core, evaluation, output_controls, pipeline, policy, prompt_assembler, providers; grep for ApplicabilityResult returns nothing).
2. S: The repo itself says so. `core/schemas/OptimizationPlan.java` lines 19-22: "no P0 capability produces an OptimizationPlan (the decision engine, OI-001, is P4)". `journey/P0JourneyTest.java` 145-147: "Eligibility/benefit evaluation and strategy selection (including DO_NOT_OPTIMIZE) have no P0 implementation: the only P0 path is the unoptimized pass-through." The build sequence places "Optimization Decision Engine, Adaptive Optimization Depth" in P4 with prerequisite "Every P1-P3 validated technique it can choose to enable/disable" (implementation-plan.md 281).
3. S: `OptimizationDecisionOutcome` (interfaces.md 5136) is an enum with no field anywhere that carries it (grep over interfaces.md/architecture.md/observability/security/PS/spec returns only the definition at 5136 and the qualifying note at 5178; code has zero references). It is referenced as a behavioural rule by conventions.md 677 and EC-154, plus a metric name `optimization.outcome_distribution` (EC-154, edge-cases.md 5773). So DO_NOT_OPTIMIZE exists as an enum value, a skip reason, a quality-gate outcome and a scenario label, but there is no contract field in which a request-level "decision outcome" is recorded.
4. D (new vs S4-34): the repo already contains an unrelated, unit-local "decision" record: `cp/prompt_assembler/DuplicateBlockDecision` (statuses APPLIED, NO_DUPLICATES, REJECTED_COUNTER_MISMATCH, REJECTED_STRUCTURE, REJECTED_NO_SAVING, FAILED_OPEN) published to `DuplicateBlockDecisionSink`, enabled by a default-off flag `eaioc.optimization.duplicate-block-elimination.enabled` (ControlPlaneConfiguration.java 85-100). It is an interim, non-canonical TECH-004 stage (execution-plan.md 4847), NOT an OI-001 decision and it never emits `DO_NOT_OPTIMIZE`. Its `NO_DUPLICATES`/`REJECTED_*` are per-stage self-gating, not a net-value decision. A record saying "DO_NOT_OPTIMIZE" over S1 would still have no decider behind it (H1 stands). S4-34 section 3 does not mention this existing record; S1 design must decide whether to reuse or ignore it.
5. D: A real Anthropic adapter exists (`cp/providers/adapters/anthropic/`, `ProviderFactory`, `RealProviderAdapterIntegrationTest`, CLI `EaiocCli`). S4-34's S1 text assumes `ScriptedExecutionPort` fixture and "no real provider call"; this is a scoping choice, not a code limitation. Not verified here whether any of it is approved (plan state not re-read); flag for S4-35 evidence reconciliation.

## 1. Where DO_NOT_OPTIMIZE and the applicability decision live (end to end)

### 1.1 Documented owners (S)

| Role | Owner | Where | What it outputs |
|---|---|---|---|
| Per-request "which stages run, whether to call the model at all" | OI-001 Optimization Decision Engine | architecture.md 220, 1265-1289; conventions.md 166-167 (`intelligence/decision_engine/`), 269 (must get RE `CONSISTENT` first) | `OptimizationPlan` (interfaces.md 350-403): `selected_stages`, `skipped_stages`, `optimization_depth`, boolean decisions, `decision_rationale` |
| "Skip when expected net value is not positive" | OI-002 Cost-of-Optimization Controller | architecture.md 221, 1293-1314; EC-065 (edge-cases.md 2532-2560); EC-154 Detection (5759) | skip decision with `Expected Net Value`; skip reason COST_EXCEEDS_BENEFIT (SCN-OPT-005, scenario-matrix.md 5037-5078) |
| Per-technique applicability | each `OptimizationModule.applicability()` | interfaces.md 485, 510-516 | `ApplicabilityResult{applicable, confidence, reason, prerequisites_met, missing_prerequisites}`; SCN-NOPT-001 (5286-5330) says `applicable:false` is "a proactive DO_NOT_OPTIMIZE selection" |
| Quality-risk-driven DO_NOT_OPTIMIZE | Quality Gates Algorithm H | quality-gates.md 467-472; table 394; failure rows 787-793 | outcome DO_NOT_OPTIMIZE (quality enumeration, line 91) |
| Cache-layer variant | cache lookup economics | cache-strategy.md 198, 419; SCN-CACHE-004 | skip recorded as SkippedStage `COST_EXCEEDS_BENEFIT` |
| Depth shedding under overload | OI-003 / SPC | architecture.md 1316-1329, 3724-3729 | LOW tier |

Conclusion (S/D): the corpus names OI-001/OI-002 plus per-module `applicability()` as the deciders. They are three components and a contract method, all unimplemented. Only the P4 plan row (implementation-plan.md 281) schedules OI-001/OI-002.

### 1.2 How DO_NOT_OPTIMIZE appears in each contract (S)

| Contract | Appearance | Evidence |
|---|---|---|
| Request (`ControlPlaneRequest`) | none; `optimization_hints` are best-effort, non-binding (interfaces.md 326) | cp/core/schemas has no such flag |
| Policy (`OptimizationPolicy`) | no DO_NOT_OPTIMIZE field; only enable/disable-style fields | cp/policy/context_policy/OptimizationPolicy.java |
| Plan / decision (`OptimizationPlan`) | indirect only: `SkippedStage.reason` gains `DO_NOT_OPTIMIZE` ("net-negative expected value") via §3.4 | interfaces.md 465; cp/core/schemas/SkippedStage.java 24-33 (all 8 values realized) |
| Decision outcome enum | `OptimizationDecisionOutcome {APPLY, SKIP, DO_NOT_OPTIMIZE, FALLBACK, REJECT, REQUIRE_REVALIDATION}`; no carrying field | interfaces.md 5136; conventions.md 677 |
| Quality outcome enum | `ALLOW/ALLOW_WITH_MONITORING/REQUIRE_REVALIDATION/ESCALATE/DO_NOT_OPTIMIZE`; "no source maps one to the other" | quality-gates.md 91; interfaces.md 5178 |
| Execution (`ExecutionOutcome`/`CentralExecutionLayer`) | none; statuses COMPLETED, BLOCKED_BY_POLICY_GATE, REJECTED_DUPLICATE, NO_PROVIDER, PROVIDER_FAILED, OUTPUT_REJECTED, FAILED_CLOSED | cp/application/ExecutionOutcome.java 112-131; CentralExecutionLayer.java 168-325 (no OptimizationPlan, no skip record) |
| Explanation (`ExplanationRecord` INTF-045) | `stages_skipped: SkippedStage[]`, `decision_rationale`, requires `plan_id`, `cost_breakdown: CostLedgerEntry`, `quality_impact_summary`, `model_routing_rationale` | interfaces.md 3187-3234; no Java |
| Audit (`AuditRecord` INTF-034) | generic: `event_type` must be a "registered event identifier (§23.5 E-4)", `action` a "registered decision-kind code"; no DO_NOT_OPTIMIZE code registered | interfaces.md 2289-2303; no Java |
| Ledger (`CostLedgerEntry`) | no outcome field. `NetOptimizationValue.verification_status` (5133) is the only place that treats "no savings" | interfaces.md 5118-5139 |
| Metrics | `optimization.outcome_distribution` | edge-cases.md 5773; unimplemented |
| Scenario audit text | SCN-NOPT-001 records skip reason `NOT_APPLICABLE` (5319) while its decision text calls it DO_NOT_OPTIMIZE (5309); SCN-OPT-005 records `COST_EXCEEDS_BENEFIT` | internal inconsistency in the corpus on which `reason` value is recorded for a "do not optimize" decision (D) |

### 1.3 Statement on code ownership

NO component in `control_plane/src/main` or in the contracts-as-code owns the applicability decision or emits DO_NOT_OPTIMIZE. The only code that evaluates anything resembling applicability is the TECH-004 interim stage inside `PromptAssembler.decide()` (PromptAssembler.java 203-244), which is narrow (exact duplicate blocks in user input), default-off, and decides by structure and local token count, not by OI-002 net value. `SkippedStage.Reason.DO_NOT_OPTIMIZE` and `DecisionOwnership/OperatingMode` exist only as realized schema types with no producers or consumers outside `core/schemas` (grep: only core/schemas references DecisionOwnership/OperatingMode; nothing references DecisionRationale outside the record and OptimizationPlan).

## 2. What S1 would demonstrate on current components, and what it could not claim

Current path (D, from CentralExecutionLayer.java 168-325): duplicate check, port present, Sanitizer, declared overhead, pre-assembly gate, PromptAssembler, post-assembly gate, `ExecutionPort.invoke`, OutputController schema+length, producer/ledger write, cost reconciliation.

S1 would demonstrate (D): a request is admitted, passes a budget gate, is assembled, executed against a deterministic fixture port, its output is schema/length checked, and exactly one honest (`verified=false`) ledger entry is written; no savings are claimed; resubmission is handled per Q9. All of that already exists and is tested (CentralExecutionLayerTest, ConcurrentResubmissionTest, ProviderFailureAdmissionTest, TokenAccountingTraceTest).

S1 could NOT claim (D/S):
- That an optimization decision was made. No evaluation of applicability or net value occurs; "no optimization" is the absence of a stage, not a decision. A record `DO_NOT_OPTIMIZE` would be synthetic (repo rule 5 and root CLAUDE.md "never fabricate").
- Task-success or quality verification. Only schema/length (QG-005 deterministic subset); QG-002/009/010 and VCL are not evidenced (quality-gates; ExecutionOutcome has no quality result).
- AC-037/AC-052 (retrievable decision explanation, audit-grade): no durable sink (SOURCE-GAP-EXECPLAN-01, 49); in-process/log only.
- Tenant isolation, authentication, authorization: tenant/organization are caller-asserted strings (ExecutionOutcome.java 16-18 says gate ALLOW is "never an authorization decision"; SOURCE-GAP-EXECPLAN-46 open).
- Net savings or verified cost (every real-input ledger entry is `verified=false`; Requests A/B).
- That the product's central claim ("decide the cheapest safe way, up to deciding no LLM call is needed", architecture.md 220) is exercised: S1 never decides anything; it passes through.
- Comparison caution (D): the already-built TECH-004 path (S3) is the only existing code that actually makes and records a per-request optimize/not-optimize outcome with a structural gate and fail-open fallback (PromptAssembler.java 203-244). S1 as defined in S4-34 does not use it.

## 3. Re-assessment of A1/A2, P1/P2/P3, H1..H5

| Item | Still a blocker? | Reasoning and evidence |
|---|---|---|
| A1 minimal decision-record contract for no-op/DO_NOT_OPTIMIZE and relation to OptimizationPlan | YES, Architect decision, and it has a prior question: whether a record may exist without a decider | OptimizationPlan is explicitly incomplete (OptimizationPlan.java 10-24; `escalation_policy` type undefined, CORE-GAP-03; CORE-GAP-04 resolved by ADR-0007, execution-plan.md 3904). INTF-045 requires fields S1 cannot fill (`plan_id`, `cost_breakdown: CostLedgerEntry` non-null, `quality_impact_summary`, `model_routing_rationale`: interfaces.md 3190-3205). `OptimizationDecisionOutcome` has no carrying field (5136). Three DO_NOT_OPTIMIZE-bearing enums collide (5136, SkippedStage.Reason 465, quality outcomes quality-gates.md 91; note 5178). Corpus is inconsistent on which skip reason is recorded (NOT_APPLICABLE 5319 vs COST_EXCEEDS_BENEFIT). |
| A2 may deterministic QG-005/009/010 result be recorded as outcome-verification record without VCL | YES, Architect decision, but narrower than stated | Quality-gates Algorithm H and failure rows (787-793) say evidence-insufficient leads to DO_NOT_OPTIMIZE and "do not default to PASS"; VCL "never exposes passed as unconditional ground truth" (interfaces.md 5164, S). The slice would record only a deterministic check, which OutputController already performs; the question is naming (must not be called "quality validated"). D: QG-009/QG-010 are not what OutputController checks (it checks schema+length, QG-005 only); the S4-34 phrase "QG-005/009/010" overstates the evidence (I: not verified against quality-gates.md dimension names in this pass; check before S4-35 relies on it). |
| P1 caller-asserted identity acceptable for first slice | YES, Product Owner | AuditRecord must be attributed to a validated (tenant, organization) and "a claimed identifier is never used as attribution" (interfaces.md 2306, TS-9). So an AuditRecord for S1 cannot be produced truthfully under caller-asserted identity; only the platform security audit capability (§27.4, undesigned, SOURCE-GAP-EXECPLAN-49) fits unresolved identity. This sharpens P1: accepting caller-asserted identity also means accepting that S1 writes no AuditRecord, only a labelled, non-audit decision record. (S for the rule, D for the consequence.) |
| P2 exclude cost caps / input limits | YES in principle, Product Owner; but likely an acceptable scoping | ExecutionOutcome/gate behaviour: Requests A/B BLOCK any request with a cost cap or input limit (CLAUDE.md REM-P0.4.B-01 paragraph; S4-34 H2). This is slice scope, not a source defect. |
| P3 Q9 request-id consumption consequence | Not a blocker for design; Product Owner acceptance remains | CentralExecutionLayer.java 78-102 documents it; DEFINITELY_NOT_EXECUTED exception exists (operator-authorized). Fixture S1 paths never hit it except in failure tests. D: acceptance can be recorded as "inherited, unchanged". |
| H1 DO_NOT_OPTIMIZE synthetic without OI-001/002 | YES, confirmed and strengthened | See 1.3. Code and journey test both state the decision does not exist (OptimizationPlan.java 19-22; P0JourneyTest.java 145-147). OI-001 is P4 and depends on "every P1-P3 validated technique" (implementation-plan.md 281). No option labelled DO_NOT_OPTIMIZE is honest unless produced by a decider. Rename (e.g. no-optimization-configured) is an Architect call (A1). |
| H2 BLOCKED unless AssemblyOverhead etc.; fixture hides it | YES for any non-fixture claim | CentralExecutionLayer.java 226-230 (overhead null leads to BLOCKED ASSEMBLY_OVERHEAD_UNESTABLISHED), 213-216 (no port leads NO_PROVIDER). Fixture path supplies them via ExecutionTestSupport. Slice must say "fixture-configured". |
| H3 decision record changes approved classes | YES, but design choice can avoid it | `ExecutionOutcome` is a record with a fixed constructor family (ExecutionOutcome.java 25-60); adding a field changes approved REM-P0.6.C-01 class and every constructor call (CentralExecutionLayer.stop/blocked/recordAndFinish plus tests). Alternatives in section 4 show a non-invasive sink variant, mirroring the existing `DuplicateBlockDecisionSink` pattern (PromptAssembler.java 116-155). |
| H4 AC-052 retrievability not satisfiable | YES (S1 cannot claim AC-052/AC-037 in full) | architecture.md 3934 (47.16: retrievability, fail-closed on audit-write failure); EC-198 (edge-cases.md 7406-7440); no sink (SOURCE-GAP-EXECPLAN-01/49, ADR-0004 PROPOSED). Nuance (D): EC-198's fail-closed consequence is "block the optimization stage and use unoptimized content"; in a no-optimization slice that consequence is vacuous, so S1 cannot even test EC-198 meaningfully. |
| H5 OutputController needs a caller-resolved schema; verified outcome only schema+length | YES as a limit statement, not a blocker | SOURCE-GAP-EXECPLAN-37 (execution-plan.md 3911: no intent field; schema supplied by caller), -39 EC-050/051 open (3927). Existing, accepted and honest. |

Additional hidden blockers/observations found (D/I):
- H6 (S/D): three-way enum collision plus the NOT_APPLICABLE-vs-COST_EXCEEDS_BENEFIT inconsistency (above); a decision needed before any record carries "DO_NOT_OPTIMIZE".
- H7 (S/D): INTF-045 `ExplanationRecord` is plan-keyed (`plan_id`) and ties to an `OptimizationPlan`; S1 has no plan. Any "explanation" for S1 is not an INTF-045 instance unless a placeholder plan is invented.
- H8 (D): The S4-34 S1 path text omits the existing TECH-004 decision record; either S1 coexists with it (decision record shape duplication risk) or is blocked from reusing it (it carries request text, DuplicateBlockDecisionSink Javadoc: "must treat as request content").

## 4. Design alternatives for the minimal decision record (PROPOSED - NOT APPROVED)

### Alt-1: reuse core/schemas types as the carrier (PROPOSED - NOT APPROVED)
Shape: a `SkippedStage(stageId=<named candidate>, reason=DO_NOT_OPTIMIZE|NOT_APPLICABLE|..., savings/cost/net=?, explanation, operatingMode, decisionOwnership)` plus `DecisionRationale(summary, keySignals, policyReferences, ...)`, possibly inside a partial `OptimizationPlan`.
- Advantages: types exist, field-for-field with interfaces.md 415-434; fidelity-tested (CoreSchemaEnumFidelityTest); aligns to `ExplanationRecord.stages_skipped` and `decision_rationale`.
- Risks: SkippedStage's `expectedSavings`/`optimizationCost`/`netValue` are non-nullable doubles: filling them for a no-decider slice fabricates numbers (0.0 would read as a computed net value). `OptimizationPlan` needs `escalation_policy`/`fallback_strategy` which are not realizable (CORE-GAP-03). `stageId` must name a real stage that was considered; none exists. `OperatingMode/DecisionOwnership` values would be invented unless Architect assigns them (ADVISORY vs ENFORCEMENT, interfaces.md 5024). Strongest fabrication risk (H1).
- Security/audit: record could be mistaken for an INTF-045/INTF-034-conformant audit artifact; identity caller-asserted (2306).
- Approved classes changed: none in core (already realized). To carry it: ExecutionOutcome (approved REM-P0.6.C-01) or a new sink; plus CentralExecutionLayer if emitted there.
- Source rule relied on: interfaces.md 3.2/3.4 (415-434, 465); conventions.md 677; EC-154 expected behaviour 1 ("recorded explicitly, with net-value/risk basis" which S1 cannot supply).

### Alt-2: honest "passthrough / no optimization configured" outcome that makes no applicability claim (PROPOSED - NOT APPROVED)
Shape: a unit-local, content-free record (tenant, request, outcome code such as NO_OPTIMIZATION_STAGE_CONFIGURED, list of optimization stages configured = empty, the feature flag state, pointer to ledger entry id, and the fact `verified=false`), deliberately not named DO_NOT_OPTIMIZE and not typed as SkippedStage/OptimizationDecisionOutcome. Delivered via a sink interface like `DuplicateBlockDecisionSink` rather than by changing ExecutionOutcome.
- Advantages: truthful (states only what the code did); needs no OI-001; no change to approved classes if delivered by an additional sink/log event; reuses an established repo pattern; can be turned into SkippedStage/INTF-045 later without rewriting history.
- Risks: it is not the product's DO_NOT_OPTIMIZE (the central claim is not demonstrated); could look like gold-plating a log line; a new unit-local type is a further drift from interfaces.md (cf. SOURCE-GAP-EXECPLAN-29/35 disclosures); still needs an Architect ruling on event naming (no registered event type; AuditRecord `event_type` must be registered per §23.5 E-4).
- Security/audit: no AuditRecord claim; must be labelled non-audit; must carry no prompt/response content.
- Approved classes changed: none required if emitted as a log/sink from CentralExecutionLayer (CentralExecutionLayer itself would still change by one call; it is an approved REM-P0.6.C-01 class, so a registered modification unit is needed). A truly zero-touch variant is a test-side observer only.
- Source rule relied on: root CLAUDE.md rules 5 and "Honesty" (no fabrication; distinguish designed/implemented/tested); EC-154 Expected Behaviour 3 ("zero token reduction is a successful outcome") only partially; architecture.md 220 not satisfied.

### Alt-3: defer the record until an OI-001/OI-002 stage exists (PROPOSED - NOT APPROVED)
Shape: S1 stays a pure governed pass-through (existing statuses, ledger entry, logs); the decision/explanation record is not built; first real DO_NOT_OPTIMIZE comes with the first producer (e.g. an OI-002 net-value check around a real technique).
- Advantages: zero fabrication; zero change to approved classes; no new contract; keeps INTF-045/AuditRecord work for when `plan_id`, cost and quality inputs exist; honours implementation-plan.md 281 ordering.
- Risks: S1 becomes only a repackaging of existing capability (little new value, "demoability" weak); user-value claim (accountability, explanation) not delivered; may stall the first-slice objective.
- Security/audit: nothing new; inherits P1/H4 limits unchanged.
- Approved classes changed: none.
- Source rule relied on: implementation-plan.md 281 (OI-001 after validated techniques), OptimizationPlan.java 19-22, P0JourneyTest 145-147.

D (not a recommendation): Alt-2 is the only variant that adds a record without inventing a decider, but it does not demonstrate the DO_NOT_OPTIMIZE outcome; Alt-1 demonstrates the outcome only by fabricating decision inputs; Alt-3 adds nothing. A decider-bearing path (OI-002 net-value check over the existing TECH-004 stage) would be a different candidate, not an S1 variant. Which direction is acceptable is an Architect (A1) and Product Owner decision.

## 5. S1 readiness by the 12-point rubric

| # | Dimension | Rating | One-line evidence |
|---|---|---|---|
| 1 | Outcome / demoability | PARTIAL | A fixture demo of governed pass-through works today (CentralExecutionLayerTest etc.), but the headline "decision/explanation record stating DO_NOT_OPTIMIZE" cannot be honestly produced (section 1.3). |
| 2 | Fit with core objective | PARTIAL | Core objective is cheapest safe path incl. deciding no LLM call needed (architecture.md 220); S1 exercises governance/accounting, not the decision. Value must be labelled accountability only. |
| 3 | Requirements completeness | COMPLETE for stating them, PARTIAL for satisfiability | OBJ-011, NFR-010, AC-037, AC-052 are stated (spec 210, 2185, 2306, 2326); AC-052 not satisfiable by S1 (no retrievable store). |
| 4 | Architecture / interface completeness | PARTIAL | OI-001/OI-002 specified conceptually (architecture 1265-1314) but no component ID in code, no carrier for `OptimizationDecisionOutcome` (5136), OptimizationPlan incomplete (CORE-GAP-03), INTF-045/034 have no Java. |
| 5 | Identity / tenant / authorization | MISSING | Caller-asserted only (ExecutionOutcome.java 16-18; SOURCE-GAP-EXECPLAN-46); AuditRecord requires validated attribution (interfaces.md 2306). |
| 6 | Security / privacy / audit | PARTIAL | Content-free logging and redaction exist (ExecutionOutcome.toString, log lines); no durable immutable audit store (SOURCE-GAP-EXECPLAN-01/49, ADR-0004 PROPOSED); EC-198 fail-closed behaviour untestable. |
| 7 | State / idempotency / recovery | COMPLETE for the existing path (limits disclosed) | CentralExecutionLayer.java 78-102, 168-199: in-process atomic admission, tombstone, Q9 consumption; not distributed, not durable. |
| 8 | Error / fallback | PARTIAL | Existing fail-closed/fail-open handling is explicit (CentralExecutionLayer 201-325); fallback for a decision-record write failure is undefined (EC-198 would make it fail-closed/vacuous). |
| 9 | Scenario / edge coverage | PARTIAL | SCN-NOPT-001, SCN-OPT-005, EC-154, EC-065 describe the behaviour but all presuppose a decider; SCN-NOPT-001 vs SCN-OPT-005 disagree on the recorded reason; none is testable without OI-001/002 or an invented stand-in. |
| 10 | Dependencies | PARTIAL | Existing components approved; depends on A1/A2/P1-P3 plus new naming ruling (H6) and, for any honest DO_NOT_OPTIMIZE, a decider that is P4 per implementation-plan.md 281. |
| 11 | Implementation size (repository evidence) | PARTIAL | Alt-2/3 small (one record plus emission; reuses sink pattern, PromptAssembler.java 116-155); Alt-1 larger and touches approved ExecutionOutcome/CentralExecutionLayer (H3); an honest decider (OI-002 over TECH-004) would be materially larger and is not an S1 item. |
| 12 | Verifiability | COMPLETE for pass-through behaviour, PARTIAL for the decision claim | Deterministic fixtures exist (ScriptedExecutionPort, ExecutionTestSupport); verifying DO_NOT_OPTIMIZE correctness has no oracle because no decision rule is implemented or specified numerically. |

Verdict (D): S1 is NOT READY, and this analysis does not move it closer on its headline claim. The "governed no-op execution" part is already implemented and tested; the "DO_NOT_OPTIMIZE decision/explanation record" part has no decider in code or contracts, no carrier field, a naming/enum collision, and an unavailable audit sink. S1 can be made ready only as one of: (a) a renamed Alt-2-style passthrough record that explicitly claims no decision (needs A1, A2, P1-P3 answers), or (b) a candidate that includes a real decider (not S1 as defined). No decision is made here.

## 6. Items to verify or not verified in this pass
- Not re-read: execution-plan unit states and whether the Anthropic adapter and CLI units are human-approved (only seen in code and git log subject lines `P0-6.C-REM-05`).
- Not verified: the exact quality-gate dimension IDs for the S4-34 "QG-005/009/010" phrase; PS (.txt) text for DO_NOT_OPTIMIZE (grep found no match in .txt files under docs; the term originates in the spec-derived documents).
- Did not read: scenario-matrix SCN-NOPT-004 beyond title (batching, not on the path), EC-199 tail, security.md, observability.md §47.16 layer.
- No repository file was modified; only this scratchpad file was written.


---

# Appendix B — S2 trusted identity analysis (analyst output, verbatim)

# S4-35 candidate S2 - Trusted identity and tenant-scope admission (read-only analysis)

Labels: SOURCE-STATED (quoted/located in a document), DERIVED (direct consequence of stated sources), INFERRED (my reading; not stated). Nothing here is approved. All S2 design alternatives are PROPOSED - NOT APPROVED.

## 1. How identity enters the system today

### 1.1 Current implementation (SOURCE-STATED, code): caller-asserted strings only
- `ControlPlaneRequest` is a Java record with `String tenantId`, `String organizationId`, `requestId` etc. (`control_plane/src/main/java/com/eaioc/controlplane/core/schemas/ControlPlaneRequest.java` ~lines 28-45). The compact constructor (line ~76-80) only rejects a null/blank `tenantId` with `MissingTenantIdException` and blank `organizationId`/`taskId` with `IllegalArgumentException`. That is a presence check, not authentication. DERIVED: any caller that can construct the record can claim any tenant.
- No `AuthenticationContext`, `TenantIsolationContext`, `SecurityContext` or `AuthorizationContext` Java type exists. Grep of `control_plane/src` finds only one comment mention (`policy/context_policy/PolicyBudgetEnforcer.java:25`, explaining `check_tool_allowed` is not realized because `AuthorizationContext` is undefined). execution-plan.md section 38 (line ~3196, `-46`/`-53`) states the Java types for `TenantIsolationContext` and `AuthenticationContext` are not implemented.
- `ExecutionCommand(request, providerId, modelId, timeoutMs, policy, schema, extractor)` (`application/ExecutionCommand.java:26-34`) takes the request and the policy together; no identity input exists. `CentralExecutionLayer` keys everything by `request.tenantId()` + `requestId` (identityKey, line ~139-140; ledger lookup line ~206). So the claimed tenant becomes the ledger namespace and the in-flight reservation key.
- The only "tenant check" is consistency between two caller-supplied values: `policy.tenantId()` vs `req.tenantId()` (`policy/context_policy/PreExecutionBudgetGate.java:81-83`, BLOCK `POLICY_TENANT_MISMATCH`); `PolicyBudgetEnforcer` uses the caller-supplied tenantId parameter and does not cross-check the policy's own tenant (class Javadoc lines ~40-44; organization co-scoping explicitly out of scope).
- Ledger is tenant-first (`entry_id` `exec-v1:<len(tenant)>:<tenant>:<request>`, CLAUDE.md B-03 record): namespace correctness, but the tenant string is whatever the caller claimed.
- `control_plane/CLI.md` lines 13-14 (SOURCE-STATED): "`tenantId` and `organizationId` are labels you type. There is no authentication, authorization or tenant isolation." Line ~117: different tenantIds are blocked by the policy gate, "a consistency check, not authentication."
- No ADR mentions authentication (grep of docs/adr/*.md returned nothing).

### 1.2 What the sources REQUIRE (SOURCE-STATED)
- PS: OBJ-014 (line 163), SEC-002 (authorization boundaries preserved through cache/retrieval/compression/routing/tool exec), SEC-003 (cache keys tenant/user/workspace aware), PS section 10 lines 1300-1375. Spec: NFR-004 (line 2179), AC-014 (line 2283), OBJ-014 (line 213).
- `interfaces.md` section 2.1 note (line 230): `tenant_id`/`organization_id` in the request are a **claimed pair**, compared with the resolved scope produced from an authenticated `AuthenticationContext` (section 21.1) "supplied as a separate input"; ControlPlaneRequest carries no authentication member and none is added.
- `architecture.md` section 49.2 (lines 4065-4083): pre-pipeline responsibility, before T0.1; inputs = authenticated identity context + request; resolve trusted pair; exact case-sensitive equality, nothing trimmed/defaulted/inferred, organization never inferred from tenant; reject missing/unresolvable/mismatched before content processing; emit `TenantIsolationContext`; fail-closed, not sheddable by SPC; "Not an authorization decision"; **Owner and implementation: not defined** (`-46`).
- `interfaces.md` section 27.3 TS-1..TS-10 (lines 2839-2929); section 27.4 platform security audit (2931-2937); section 21.1 `AuthenticationContext {auth_method enum{API_KEY,OAUTH2,SERVICE_ACCOUNT,MUTUAL_TLS}, identity_id, tenant_id, organization_id, scopes[], issued_at, expires_at|null}`, raw credentials never in interfaces, referenced by handle only (lines 2402-2415); section 21.3 `TenantIsolationContext {tenant_id, organization_id, user_id|null, agent_id|null, session_id|null}` (2444-2467).
- Authentication CAPTION: the section 21.1 schema exists as a data shape, but no source defines HOW an identity is authenticated, which provider issues it, token/credential format, validation or revocation (derived from absence; SEC-AUD-02 "credential/identity lifecycle absent" is register row 34).
- `security.md` Algorithm A "Resolve Security Context" (line ~509) and SC-017 (line ~500, "never sheddable", mechanism PROPOSED METHODOLOGY), failure row line ~595 "Identity unresolved or mismatched -> Reject before content processing; no fallback"; SOURCE-GAP-SECURITY-05 (line ~728) says the tenant-scope mechanisms have no owner, runtime design or implementation.
- `edge-cases.md` EC-001 (line 146, missing tenant_id: reject; DETECTED at schema validation), EC-214..222 (identity/tenant/audit), EC-028 amendment.

### 1.3 Caller-asserted vs trusted (explicit)
| Property | Today | Required |
|---|---|---|
| tenant_id / organization_id on request | caller-asserted string (labels) | a CLAIM compared against a trusted pair |
| Trusted pair | none exists | derived only from an authenticated identity supplied as separate input (TS-1) |
| Who/what authenticates | nobody in EAIOC; CLI.md says labels you type | undefined: no component owner (`-46`), no mechanism, no provider, no token format |
| Scope propagation | tenantId strings passed ad hoc | explicit `scope: TenantIsolationContext` input to every context operation (TS-3) |
| Audit of unresolved identity | none | platform security audit capability (section 27.4) - undesigned (`-49`) |
So: the P0 code enforces presence and internal consistency of claims only. Nothing in the repository establishes that a claim is true.

## 2. Documented identity/authN/authZ contracts and what is missing

| Contract | Where | State |
|---|---|---|
| `AuthenticationContext` schema | interfaces s21.1 | Defined as data shape only; no Java type (`-46`,`-53`); no issuer/validation semantics; no `user_id` in it (TenantIsolationContext has it) - INFERRED mapping gap |
| `AuthorizationService` / `AuthorizationRequest`/`AuthorizationDecision` (INTF-037/039 family, s21.2) | interfaces s21.2 | Defined; not implemented; `check_cache_access(tenant_id, cache_key, identity: string)` takes a bare string identity and tenant only (no org) - D10-01 lists it as to change |
| `TenantIsolationContext` | s21.3 | Defined; not implemented |
| Trusted Identity and Tenant Scope Resolution | architecture s49.2; interfaces TS-1/2/8 | Responsibility defined, **no owner, no component ID, no carrier** (`SOURCE-GAP-EXECPLAN-46`) |
| `SecurityContext`, `AuthorizationContext` | referenced in s5.2 (line 672), s6.2, s16 (2026), s10.2/10.3 (1404,1423), s20.2 (2378) | **Undefined types** (`SOURCE-GAP-EXECPLAN-43`, HDR-7; missing-design gap, no concept anywhere). Note: HDR-7 decision in plan 19.1: mandatory fail-closed condition recorded |
| Item creation owners | arch s49.4, TS-7 | Not established (`-47`) |
| Memory organization identity | s16, TS-7 | Contract amended; nothing implemented/migrated (`-48`) |
| Platform security audit | s27.4, arch s49.8 | Required properties only; no design/INTF id (`-49`); event types PROPOSED, not registered (s23.4) |
| Execution-managed containers | s42.1 `ExecutionHandle` tenant-only | NONCONFORMANT for organization (`-50`), blocked paths; depends on `-40` |
| Context-family schema conformance | TS-10 | Partial (`-51`): schema_version/timestamp/tracing absent |
| Doc alignment | Spec, scenario-matrix, req-trace, p1-steps | Not done (`-52`) |
| Enforcement units | - | Not designed/atomized (`-53`) |
| Threat model | register row 33 SEC-AUD-01 | Absent; PO decision (D10-03) |
| Credential/identity lifecycle | row 34 SEC-AUD-02 | Absent; PO decision (D10-03) |
| Tenant scope for caches/stores | D10-01, row 43 `EXECPLAN-51` | PO decision pending (recommendation Option B recorded, not approved) |
| Platform-wide revocation/quarantine, TMG/XEC tenant keys | D10-04, row 75 | PO decision pending |
| Permission-aware keys, residency in keys | D10-05 | Depends on D10-01 |
| Blank-value / validation alignment | DC-5 (plan 19.2.11-19.2.13; line ~1981 says not a platform-wide rule: DC-5 stays open) | Open; blocks EXE-P1.1.B identity-pair creation/validation |
| Restore rule strength | N-5 (plan line 3240) | PENDING FINDING, human decision |
| Criterion (2) of `-45` | plan 19.2.13 | NOT SATISFIED; `-45` open |
| Composition root | `-40` | Delivered only as deterministic-test-adapter wiring (`REM-P0.6.C-01`); gap not closed |
Missing outright (no source exists): authentication mechanism and identity provider; credential format; session/token lifetime and revocation semantics; mapping from an authenticated subject to (tenant, organization, user); organization hierarchy (explicitly "none defined or assumed"); the carrier of the separate identity input; error codes/event types for isolation events (proposed, unregistered).
State of EXE-P1.1.A/B (SOURCE-STATED, plan 19.2.9/19.2.12-13; CLAUDE.md): A's design note revised, NOT approved; B blocked (needs fresh `Approve EXE-P1.1.A`, `-45`, DC-5 etc.). Those are context-item typing units, not an authentication slice.

## 3. Minimal S2 slice at CONTRACT level (all PROPOSED - NOT APPROVED)

### 3.1 Source-stated fixed points (cannot be varied by the slice)
1. The trusted pair derives only from an authenticated identity supplied as a SEPARATE input; `ControlPlaneRequest` gets no authentication member (TS-1, s2.1 note).
2. Comparison is exact, case-sensitive, no trim/normalize/default/infer; organization never inferred from tenant; pair atomic; no hierarchy (TS-2).
3. Missing/unresolvable/mismatched -> reject BEFORE content processing; fail-closed; never an optimization fallback; not sheddable by SPC (TS-8, arch 49.2/49.7).
4. Authentication is not authorization; neither substitutes for the other (arch 49.2).
5. Output is a `TenantIsolationContext` (s21.3) passed explicitly (TS-3).
6. Unattributed events go only to the platform security audit capability, never a tenant stream; claimed identifiers not used as attribution; failure to record never turns a rejection into an admission (TS-9, s27.4).
7. Raw credentials never appear in interfaces; handles only (s21.1).
8. Provider neutrality and no invented technology (CLAUDE.md rule 1; s49.9 selects no technology, assigns no owner, allocates no component ID).

### 3.2 Open choices (not decided by any source)
Component name/owner/package (`-46`); carrier of the identity input; what "authenticated" means and who vouches; whether `AuthenticationContext` is produced inside EAIOC or handed in by a gateway; how `user_id`/`agent_id`/`session_id` of `TenantIsolationContext` are sourced; error code and event names (proposed, unregistered); where platform audit goes (`-49`); whether cache/policy/telemetry scope is tenant-only or pair (D10-01); blank-value rule (DC-5); N-5 restore wording; handling of execution-managed containers (`-50`).

### 3.3 Alternative A - injected `TrustedIdentityResolver` port + deterministic test fixture (PROPOSED - NOT APPROVED)
Shape (names illustrative only; the name `TrustedIdentityResolver` is not in any source): a pre-pipeline admission step in `application` taking `(AuthenticationContext-shaped input, ControlPlaneRequest)` and returning a resolved scope or a typed rejection; production default = no resolver configured => every request rejected (fail-closed, mirroring the existing "empty pricing => BLOCK" posture); a labelled `src/test` fixture supplies deterministic identities.
- Advantages: honors TS-1 literally; keeps EAIOC provider/IdP-neutral; tests rejection paths (SCN-TSC-001/002/003) deterministically; demoable as "wrong-tenant claim is refused"; mirrors the proven port-plus-test-double pattern (`ExecutionPort`/`ScriptedExecutionPort`).
- Risks: it only moves trust to whoever implements the port; INFERRED: without a real authenticator the demo proves comparison logic, not authentication; requires a Java `AuthenticationContext`/`TenantIsolationContext` (new types; `-46`/`-53`); needs a decision where the type lives (`core/` is created only by core-owner units); audit sink for unresolved identity does not exist (`-49`) so rejection can only be returned/logged locally, which would differ from TS-9 unless a human accepts an interim local-only record; SOURCE-GAP-EXECPLAN-43 types not needed for this alternative.
- Approved classes that would change: `CentralExecutionLayer` (new admission step before gate; currently starts from `ExecutionCommand`), `ExecutionCommand` or `ControlPlaneConfiguration` (carry/wire the identity input), `ControlPlaneConfiguration`, `EaiocCli`/`CliConfiguration` (CLI.md claims no authentication; the CLI would need a documented fixture-identity input), `CliReport`/`ExecutionOutcome` (new rejection reason), and the `ApplicationScopeTest`/`CompositionRootWiringTest` structural tests (they pin package contents). `ControlPlaneRequest`, ledger, policy gate stay byte-unchanged under TS-1 (no member added). Unit-local exception use only; no new `ControlPlaneError` code without a decision.
- Decisions needed: component-owner/placement (Architect `-46`); carrier; D10-03 (credential/identity lifecycle, SEC-AUD-02, and threat model SEC-AUD-01); interim audit disposition for unattributed events (`-49`/D10-04); DC-5 only if blank-value checks on the pair are added (alternatively reuse the existing non-blank guards); acceptance that a fixture-only authenticator is a first-slice limit.

### 3.4 Alternative B - defer authentication to the caller's gateway with a documented trust assertion (PROPOSED - NOT APPROVED)
Shape: EAIOC accepts an authenticated-context input produced by an upstream gateway the operator declares trusted; EAIOC performs the TS-1 equality check and fails closed on absence; the trust assertion is documented as an explicit boundary condition (security.md/deployment docs).
- Advantages: smallest code change; matches how TS-1 words the input ("supplied as a separate input"); avoids inventing an identity provider; keeps the S4-34 P1 option honest (caller-asserted identity declared as a limit).
- Risks: INFERRED: if "the gateway asserts" is itself just a caller-supplied value, nothing changes versus today except an extra comparison against another caller-supplied value; the trust assertion is a Product Owner security decision (not derivable); no document establishes a gateway concept (none exists in architecture); would be a documented limit, not enforcement - risk of overclaiming isolation (CLAUDE.md rule 7: do not claim implementation from a field/DTO).
- Approved classes that would change: as A but without a resolver port; mostly `CentralExecutionLayer`/`ExecutionCommand`/`ControlPlaneConfiguration`.
- Decisions needed: PO acceptance of the trust assertion and its wording (this is the S4-34 P1 limit in another form); D10-03; `-46` carrier.

### 3.5 Alternative C (INFERRED, for completeness) - document-only: declare S2 not first; record caller-asserted identity as an explicit first-slice limit for S1/S3/S4 (S4-34 P1) and produce the trusted-identity decision set as the next package. No code change.

None of A/B/C is approved; choice among them is a Product Owner (and for placement, Architect) decision.

## 4. Threat boundary
S2 (A or B) WOULD protect, if correctly implemented and if the authenticator is genuinely trustworthy: rejection of a request whose claimed (tenant, organization) differs from the authenticated pair, before content processing (EC-214); rejection of missing/unresolvable identity (EC-215); a single trusted source for the namespace used by ledger/policy keys; no silent defaulting (TS-2).
S2 would NOT protect (SOURCE-STATED or DERIVED):
- Authorization (what the caller may access; s21.2 separate, `-43` types undefined). SEC-002 is not delivered by S2.
- Authenticity of the identity itself: depends on the not-yet-chosen authentication mechanism (D10-03, SEC-AUD-02). With a test fixture or an asserted gateway, it proves logic only.
- Cache isolation, memory org identity, context-item verification (TS-4..TS-7: `-47`,`-48`, D10-01, no cache component built), execution-managed container organization (`-50`), checkpoint restore (EC-218), dependency-graph collisions (EC-220), handoff (EC-221): all separate, unimplemented.
- Platform audit of unresolved events (`-49`) unless that capability is also designed; EC-222 behavior needs it.
- PII/DLP, prompt injection (CIS), tool trust (TMG), spend governance (SGE), credential theft, provider-side isolation, side channels, insider/operator misuse, denial of service.
- No threat model exists (SEC-AUD-01), so the boundary cannot be stated against a baseline; this list is derived from the interface documents only.

## 5. S2 readiness by the 12-point rubric (COMPLETE / PARTIAL / MISSING)

| # | Criterion | Rating | Evidence |
|---|---|---|---|
| 1 | Outcome / demoability | PARTIAL | A rejection demo ("claimed tenant != authenticated tenant is refused before content processing") is statable; but with a fixture/asserted authenticator it demonstrates comparison, not authentication; no real value without a trusted source (A/B risks above). |
| 2 | Fit with core objective (minimize safe inference cost) | PARTIAL | Security precondition of every slice (S4-34 slice doc line 30, "precondition of every other slice"; OBJ-014); itself saves no cost and produces no optimization. |
| 3 | Requirements completeness | PARTIAL | OBJ-014, SEC-002/003, NFR-004, AC-014 exist; AC/NFR for authentication mechanism, identity lifecycle, threat model do not (SEC-AUD-01/02 rows 33/34). arch s49 states it adds no new requirement. |
| 4 | Architecture/interface completeness | PARTIAL | s49.2 and TS-1/2/8 and s21.1/21.3 schemas exist; no owner/component ID/carrier (`-46`); `SecurityContext`/`AuthorizationContext` undefined (`-43`); `-51`,`-53` open. |
| 5 | Identity/tenant/authorization | MISSING | This is the capability that is missing: no trusted resolution, only caller-asserted labels (CLI.md 13-14); authorization not implemented; org binding for containers undefined (`-50`); D10-01 scope form undecided. |
| 6 | Security/privacy/audit | MISSING | Threat model and credential lifecycle absent (rows 33/34, D10-03); platform security audit undesigned (`-49`); event types unregistered; interim handling of unresolved-identity events not decided. |
| 7 | State/idempotency/recovery | PARTIAL | Admission is stateless per request (INFERRED); idempotency of the downstream execution exists (CentralExecutionLayer); N-5 restore rule undecided; session/token expiry (`expires_at`) semantics not defined. |
| 8 | Error/fallback | PARTIAL | Outcomes fully stated (TS-8: reject, never RESTORE_ORIGINAL; arch 49.7); no error codes or event names registered (proposed s23.4/s25.2); mapping to `ControlPlaneError` undecided; unit-local exceptions would be a human choice. |
| 9 | Scenario/edge coverage | PARTIAL | EC-214..222 and EC-028 amendment exist; SCN-TSC-001..010 authored 2026-12-21 (`unreviewed` for TSC-009; scenario-matrix lines 13845-13854); S4-34 notes SCN-TSC-004 AMBIGUOUS, -009/-010 fixable; baseline SCN-TEN-001 is not a claim-vs-identity check; SCN-ADM-003/005, SCN-PERM-007 open. Only 001-003 plausibly cover the minimal slice. |
| 10 | Dependencies | MISSING | Blocked by `-46`,`-45`,`-53`,`-49`(for audit), D10-01/03/04, rows 33/34/43/75, `-43` only for authorization extension; DC-5 and N-5 if item-level; EXE-P1.1.A unapproved. |
| 11 | Implementation size from repository evidence | PARTIAL | Admission-only minimal slice (A/B) is small: one resolver/admission step, two new Java types, wiring edits to ~5 approved classes and scope tests (DERIVED from classes listed in 3.3); full TS-1..TS-9 enforcement across context operations is large and not atomized (`-53`). S4-34 rated footprint "none"/size "Medium". |
| 12 | Verifiability | PARTIAL | Deterministic rejection/equality tests feasible with fixtures (same pattern as `ScriptedExecutionPort`); cannot verify authentication correctness or isolation end-to-end (no store, no real authenticator); `-45` criterion (2) NOT SATISFIED. |

Tally: COMPLETE 0, PARTIAL 8, MISSING 3 (items 5, 6, 10) plus none COMPLETE; (item counts: PARTIAL = 1,2,3,4,7,8,9,11,12 = 9; MISSING = 5,6,10 = 3; total 12).

Verdict: S2 is NOT design-ready and NOT implementation-ready. Consistent with S4-34 (`EAIOC-first-vertical-slice-recommendation-S4-34.md` lines 27-38, 66, 84: BLOCKED BY PRODUCT OWNER DECISION plus Architect).

### Could any decision make S2 design-ready without Product Owner approval?
No. (a) Authentication mechanism, credential lifecycle and threat model are Product Owner decisions (rows 33/34, D10-03, assigned PO); (b) D10-01 and D10-04 scope forms are PO decisions with recommendations only; (c) component ownership of the responsibility is an Architect decision (`-46`) that the architecture explicitly left unassigned; (d) the interim treatment of unattributed audit events and acceptance of a fixture-only or gateway-asserted trust boundary are security-policy choices the sources do not make. I (an analyst) can prepare the decision packet and a DERIVED contract-level design for Alternative A or B, and can state recommendation text, but cannot decide, and nothing may be recorded as approved. A contract-only design document for A/B can be written now as PROPOSED (it invents no technology), but it would remain PROPOSED until those answers are recorded.

### Minimum decisions that would unlock S2 (INFERRED ordering)
1. Architect: owner/placement and carrier of the Trusted Identity responsibility (`-46`), and whether the minimal slice may defer `-49` with a documented local-only rejection record.
2. PO: choose A vs B vs C (the S4-34 P1 question restated); D10-03 (threat model + credential lifecycle) at least to the level "first slice authenticator = X, limits = Y"; D10-01 only if cache/policy scope is touched (not needed for admission-only); D10-04 only if TMG/XEC/quarantine scope is touched (not needed).
3. Human decisions DC-5 and N-5 are NOT needed for admission-only S2 (they govern ContextItem identity creation/restore), so they need not block a request-level slice; INFERRED, to be confirmed by the Architect.

Evidence sources read: PS lines 163, 1300-1375; Spec lines 213, 2062-2078, 2179, 2283; architecture.md 4056-4141; interfaces.md 230, 2398-2467, 2839-2937; conventions.md 15-16 header; security.md 500-595, 728; execution-plan.md 3161-3240, 3896-3925; decision packet lines 87-126; gap register rows 33,34,43,75; S4-34 recommendation lines 27-38, 66, 82-84; CLI.md 8-16, 117; Java sources named above. Not read in full: conventions.md section 13, security.md algorithm text beyond line citations, architect question register (only grep for identity/auth/credential found no identity items; its entries concern cache AQ-CACHE-xx), ADRs (none mention authentication).


---

# Appendix C — S3, S4, S5 analysis (analyst output, verbatim)

# S4-35 independent assessment: S3, S4, S5 and one additional candidate (read-only)

Labels: SS = SOURCE-STATED, D = DERIVED, I = INFERRED. Ratings: C complete, P partial, M missing, NA not applicable. Paths relative to repo root. Nothing was built, run or executed. A class existing is not proof of behaviour; I read class Javadoc and listings only, and no test was run.
Reuse: S4-34 recommendation (`docs/governance/EAIOC-first-vertical-slice-recommendation-S4-34.md`), S4-31..33 jsonl classes, architect register, decision packet.

## 0. Findings that differ from, or sharpen, S4-34

F1 (S3 is further along than S4-34 states). S4-34 lists S3 as "code exists". The live tree shows it is wired in: `PromptAssembler.decide()` (`control_plane/src/main/java/com/eaioc/controlplane/prompt_assembler/PromptAssembler.java` ~203-258) runs eliminator, then `DuplicateBlockQualityGate.violation`, then a token-saving and counter-identity check, and emits a `DuplicateBlockDecision` with statuses APPLIED, NO_DUPLICATES, REJECTED_STRUCTURE, REJECTED_NO_SAVING, REJECTED_COUNTER_MISMATCH and FAILED_OPEN. `ControlPlaneConfiguration.java:86-93` enables it only by `eaioc.optimization.duplicate-block-elimination.enabled` (default false). Four test classes exist: `DuplicateBlockEliminationTest`, `DuplicateBlockQualityGateTest`, `DuplicateBlockActivationTest`, `DuplicateBlockIntegrationTest` (the last drives the real composition root with a scripted port). It is the ONLY optimization stage that exists in `control_plane`. (D, from file reads.) This means S3 is the one candidate that already produces a real "a decision was made and recorded, with a fail-open fallback" behaviour. The S4-34 hidden blocker H1 (no component makes an applicability decision) is partly answered for TECH-004: the eliminator + gate + token-saving check is a deterministic applicability/net-value check. Whether it counts as the "applicability decision" the architecture means is an Architect question (see S3 blockers).

F2 (S4 retry semantics are no longer "absent"). S4-34 says "no retry semantics defined anywhere". `CentralExecutionLayer.java` Javadoc lines ~76-102 record an operator-authorized "U1+U2" exception: a provider failure classified DEFINITELY_NOT_EXECUTED writes no entry, leaves the id unconsumed and is `resubmittable()`; unclassified failure is OUTCOME_UNCERTAIN and consumes the id; admission is atomic in-process via an in-flight reservation; a process-local tombstone covers ACCOUNTING_RECORD_FAILED. Still not distributed; tombstone lost on restart; `Error` bypasses the tombstone. So Q9/P3 is partly decided by the operator for the in-process case; what stays open is the cross-process/durable case (ADR-0002/0006 PROPOSED). (D.) Note: the plan's own record of this authorization was not located in a bounded search; the evidence here is code Javadoc only. Treat the authorization record as UNVERIFIED by me.

F3 (a real provider path and CLI exist). `application/EaiocCli.java`, `CliConfiguration`, `CliReport`, `providers/adapters/anthropic/*`, `RealProviderAdapterIntegrationTest`, `RealProviderDemo`, `DemoEvidenceReport` exist. `EaiocCli.java:27-29` states "local development tool ... no authentication, no durable state, no tenant isolation". So demoability of S3/S4 does not require a scripted port (D). S4-34's "no real provider" statement is stale for the demo path; credentials and provider calls remain outside this task.

F4 (S4: the source basis is thin). Searching PS/Spec/architecture for "idempot": the Problem Statement mentions idempotency only for non-idempotent side effects and resume/replay (PS lines 206, 3619, 4136-4141, 4424), and Spec OBJ-032 / AC-049 / §41 cover concurrent mutation across agents (Spec lines 231, 2323, 3288-3296). I found no source-stated requirement for request-level idempotency of an LLM provider call keyed on `(tenant_id, request_id)`. "Q9 one ledger entry per (tenant, request)" is a design decision of the REM-P0.1.B-03 unit (CLAUDE.md, plan §18.14.9), not a PS/Spec requirement. So S4's requirement rating is INFERRED, not SOURCE-STATED. (I, bounded search; a wider search could change this.)

F5 (additional candidate). See section 4: no independent additional candidate is justified; one composition is noted.

## 1. S3 - Duplicate-block elimination (TECH-004, interim stage)

| # | Criterion | Rating | Evidence (file:line, label) |
|---|---|---|---|
| 1 | User outcome, demoability | P | Visible outcome: a prompt with repeated exact blocks is sent shorter, with a recorded decision and local before/after token counts (`DuplicateBlockDecision.java`, `PromptAssembler.java` ~258 "never content"). Demoable offline (`DuplicateBlockIntegrationTest.java` 25-40) and, via the CLI, against a provider. No verified dollar saving can be claimed: ledger entries are `verified=false` for real inputs (S4-34, CLAUDE.md REM-P0.1.B-04). D |
| 2 | Fit with core objective | P | Directly serves OBJ-004 "reduce redundant context" (Spec line 203) and TECH-004 (`optimization-catalog.md:211-232`). Expected benefit "5-40%" is architecture-stated, no cited source, unvalidated (`optimization-catalog.md` TECH-004 Expected Benefit row). Net Savings = avoided cost minus overhead is NOT implemented (grep "Net Savings" in `control_plane/src/main`: no hit); only token-count saving is. SS/D |
| 3 | Requirements and source completeness | P | TECH-004 row, ARCH §11.7 (`architecture.md:889`), ARCH §23 (line 1948), INTF-007 (`interfaces.md:3553`) exist. The implementation is explicitly NOT that contract: "operates on user-input text only, not `ContextItem[]`" (`DuplicateBlockEliminator.java` class Javadoc; plan line 4847 "interim, non-canonical, research-maturity, default-OFF, user-input-only"). SS |
| 4 | Architecture/interface contract | P | Canonical T1.10 takes `ContextItem[]` under a scope; `ContextItem` types are not in `core/` and `EXE-P1.1.A` is unapproved, `EXE-P1.1.B` blocked by `SOURCE-GAP-EXECPLAN-45` (CLAUDE.md; S4-34 section 2 S3). The interim stage has no INTF contract of its own. SS |
| 5 | Identity/tenant/org, authorization | P | Single-request, no cross-request state, no cache, so no cross-tenant comparison can occur inside the stage (D, from the class design). The canonical TS-5 per-item `(tenant_id, organization_id)` verification (`optimization-catalog.md` TECH-004 Data Governance row; `interfaces.md` §27.3) is PROPOSED and is not exercised because there are no items. Tenant/org remain caller-asserted (`EaiocCli.java:27-29`). Whether TS-5 binds an interim user-text-only stage is an unanswered Architect question. |
| 6 | Security/privacy/audit | P | Protected text (system/developer instructions) is never modified; only user-input blocks are removed and they are compared against protected text (`DuplicateBlockEliminator` Javadoc), consistent with root rule 6 (SS: CLAUDE.md rule 6; TECH-004 Security row). Decision record carries no content. No durable audit sink (`SOURCE-GAP-EXECPLAN-01/-35` open). Known limit: intentional repetition (counting, emphasis, legal wording) cannot be distinguished (class Javadoc). |
| 7 | State/idempotency/recovery/concurrency | C for the stage | Pure and stateless, deterministic. Catalog Invalidation row ("stage outcomes are not all-or-nothing", `SCN-OPT-003`) is satisfied trivially because only one stage exists. CVM `context_version` increments (TECH-004 State Dependencies row) are not implemented. Mark the CVM part M. |
| 8 | Error/fallback/failure containment | C | FAILED_OPEN status exists; the stage fails open (TECH-004 Fallback row "retain all context"; `PromptAssembler.java` ~240). `DuplicateBlockIntegrationTest` header: "an optimization failure never rejects an authorized request" (test intent, not run by me). |
| 9 | Scenario/edge-case coverage | P | EC-016 (near-duplicate with different constraint) is S4-31 AMBIGUOUS; EC-017 (newer version vs stale copy) DEFECT_FIXABLE; SCN-CTX-002 DEFECT_FIXABLE; SCN-OPT-001 AMBIGUOUS (S4-31 jsonl; S4-34 section 2). SCN-OPT-003 not re-read by me. Exact-match-only design avoids EC-016 by construction (D); EC-017 is about versions and is out of scope for exact blocks but is not declared so in a source. |
| 10 | Dependencies | C | Sanitizer counter (same tokenizer for before/after), Prompt Assembler, central layer, decision sink. No dependency on Requests A/B if no cost cap or input limit is declared (D, from S4-34 S1 reasoning applied to the gate). No dependency on identity/cache. |
| 11 | Implementation size/complexity | C (mostly built) | `DuplicateBlockEliminator` 280 lines, `DuplicateBlockQualityGate` 140, `DuplicateBlockDecision` 70, plus the `PromptAssembler.decide` branch; four test classes. Remaining work is evidence and contract work, not new code, unless the Architect requires a canonical re-shaping (large). |
| 12 | Verifiability | P | A fixed-fixture demo can prove: blocks removed, protected text intact, result passes the structural gate, rejected/failed-open paths leave the prompt unchanged, saving counted in one tokenizer. It cannot prove quality/semantic equivalence (the gate is structural only: `DuplicateBlockQualityGate` Javadoc "not a semantic-equivalence claim"), cost saving, or the 5-40% claim. Plan 4847: "final Reviewer-requested edits NOT re-reviewed", 752 tests reported, not re-run. |

Blockers by ID:
- Architect: (a) is the interim exact-block stage an acceptable slice, or must it be re-shaped onto `ContextItem[]`/INTF-007 first (this is a design choice about `SOURCE-GAP-EXECPLAN-45` dependency; no ID registered for it, I propose a new question rather than assert one exists); (b) does QG-005/009 style structural-only gating satisfy the "per-optimization quality checkpoint" invariant (`quality-gates.md`, AC-016) for a slice, or is a semantic-equivalence check (QG-006) mandatory; (c) whether TS-5 applies to a user-text-only stage; (d) EC-016/EC-017/SCN-OPT-001 ambiguity classes.
- Product Owner: whether an interim, default-off, token-count-only optimization is a worthwhile "first working capability", given it cannot claim verified savings; whether intentional-repetition risk is acceptable (default-off, explicit opt-in).
- External evidence: any real saving percentage or quality impact (validation target only, PS/CLAUDE.md rule 7); needs measurement, outside this task.
- Implementation prerequisite: none new for the stage as it exists; CVM versioning and canonical contract are future work.
- Unrelated documentation debt: plan line 4847's own unreviewed edits are a verification item, not a design blocker; AQ-CACHE-*, D10-* are not S3 blockers.

Can S3 be READY? CONDITIONAL, DERIVED: no mandatory security contract is missing for the interim stage as designed (no cross-item or cross-tenant operation exists), but that conclusion depends on the Architect answer (c) and on the caller-asserted-identity limit being accepted as an explicit slice limit. It is the only candidate whose behaviour is already built, so the minimum unlocking package is two Architect answers plus one PO scope acceptance. I do not decide these.

## 2. S4 - Request-level idempotent execution with failure classification

| # | Criterion | Rating | Evidence |
|---|---|---|---|
| 1 | User outcome, demoability | P | Outcome: a resubmitted or concurrent request id never reaches the provider twice; operator-visible `ExecutionOutcome` names resubmittable vs consumed (`ExecutionOutcome.java` ~71, 117; `CentralExecutionLayer.java` 76-102). Demoable offline with `ProviderFailureAdmissionTest` and `ConcurrentResubmissionTest` classes. Value is protective, invisible when it works; no cost-reduction value. D |
| 2 | Fit with core objective | P | Supports "safe" and spend safety (SEC-011 spend governance; NFR-007 is "optimization failures have safe fallbacks", Spec line 2182, which is about optimization fallbacks, not provider idempotency). Reduces wasted spend only on duplicates. Does not minimize inference cost per request. I |
| 3 | Requirements/source completeness | P | See F4. Idempotency in sources concerns non-idempotent side effects and resume (PS 4136-4141, 4424; Spec 3288-3296; OBJ-032/AC-049). Request-level provider-call idempotency and the "one entry per (tenant, request)" rule are unit-level design (Q9). I |
| 4 | Architecture/interface contract | P | `ExecutionPort`, typed failures and `ExecutionOutcome` are unit-local; no `interfaces.md` INTF defines a request-admission / idempotency-key contract (not found in bounded search). ADR-0002 (state store) and ADR-0006 (XEC coordination) are PROPOSED (`docs/adr/`). I |
| 5 | Identity/tenant/org | P | Keyed on `(tenant, request)` tenant-first (`exec-v1:<len>:<tenant>:<request>`, CLAUDE.md B-03), tenant caller-asserted. Cross-tenant collision is structurally prevented by the key; a spoofed tenant is not detected (identity block, S2). |
| 6 | Security/privacy/audit | P | No content logged; no durable audit sink; tombstone loss on restart silently re-admits the id (`CentralExecutionLayer.java` ~100). A re-admission after restart is a double-spend path, so any "no double spend" claim must be scoped to one process. |
| 7 | State/idempotency/recovery/concurrency | P | In-process atomic admission; not distributed; failed first execution can permanently consume the id; no reset/recovery path ("operator must use a new request id"). `SCN-CONC-002` is S4-31 MISSING_SOURCE_CONTRACT; `SCN-IDEM-001/003` DEFECT_FIXABLE (corrected). |
| 8 | Error/fallback/failure containment | C for in-process | Fail-closed on accounting failure, three-way classification (definitely-not-executed / uncertain / non-retryable). Classification depends on the adapter asserting DEFINITELY_NOT_EXECUTED; unclassified defaults to uncertain, the safe direction. |
| 9 | Scenario/edge-case coverage | P | SCN-IDEM-001/003 (fixed), SCN-CONC-002 (missing contract), others not re-read. No EC id verified by me. |
| 10 | Dependencies | C | Ledger writer, measurement store, composition root (all approved). Distributed/durable form depends on ADR-0002/0006 and `SOURCE-GAP-EXECPLAN-40` closure. |
| 11 | Size/complexity | C (built) | `CentralExecutionLayer.java` 469 lines plus tests. The remaining work is a decision, not code. |
| 12 | Verifiability | P | Tests can prove in-process single-flight, tombstone, classification and no provider call on rejected duplicates. Cannot prove cross-process, restart or real provider idempotency. |

Blockers by ID:
- Product Owner: P3 (Q9 consequence acceptable as-is, now partly answered by the in-process U1+U2 behaviour; cross-process behaviour still open); whether protective-only value suffices as a first slice.
- Architect: whether request-level idempotency is a stated requirement or an internal design (F4); ADR-0002 and ADR-0006 if distributed; what a non-source-stated "resubmittable" signal contract is; SCN-CONC-002 missing contract.
- External evidence: provider-side behaviour on retries (adapter classification of DEFINITELY_NOT_EXECUTED is only as good as the adapter evidence).
- Implementation prerequisite: none for in-process; durable store for anything beyond.
- Unrelated documentation debt: `SOURCE-GAP-EXECPLAN-01/-29/-35`.

Can S4 be READY? As an in-process, caller-asserted-tenant slice it is largely implemented, so "ready" mostly means "needs a decision to accept its limits". It is a reliability hardening of what exists, not a first user-facing capability. D. Not decided here.

## 3. S5 - Exact cache (CACHE-001)

| # | Criterion | Rating | Evidence |
|---|---|---|---|
| 1 | User outcome, demoability | M (no code) | Outcome would be "identical request served with no model call" (SCN-CACHE-001, `cache-strategy.md:177`; OBJ-005 Spec line 204). No cache package exists under `control_plane/src` (file-name search for "*cache*" found nothing). High user value if built. |
| 2 | Fit | C | Highest-ranked in ARCH §16.1 decision order; OBJ-005/OBJ-007. SS. |
| 3 | Requirements/source completeness | P | CACHE-001 entry is full (`cache-strategy.md:152-178`) but its TTL (24h) is a "PROPOSED DEFAULT"; permission-aware key undecided (PS §6.7 asks for permission-aware keys; CACHE-001 key `{tenant_id}:EXACT:{namespace}:{content_hash}:{model_id}:{provider_id}` has no permission dimension; `cache-strategy.md:864` addition). SS. |
| 4 | Architecture/interface | P | AQ-CACHE-01 (T1.6 identity, policy_version for provider-native hits), -02 (serve-time authorization caller), -03 (residency field), -04 (DataSurface coverage), -05 (permission-aware key) all OPEN Architect (`EAIOC-architect-question-register-20261222.md` lines 13, 46, 60, 72, 84). `CacheEntry` has no residency field. |
| 5 | Identity/tenant/org | M | D10-01 (tenant and organization scope for caches) is OPEN PO (decision packet line 87/102). A cache is the component where caller-asserted tenant is a data-leak path, so identity is blocking here rather than a labelled limit. |
| 6 | Security/privacy/audit | M | D10-05 (permission-aware keys, residency), D10-06 (deletion surface across all cache types), D10-07 (lifecycle: write concurrency, max lifetime, TTL, store protection) all OPEN; PII-before-write and CIS ordering (`cache-strategy.md` §13) require DGE/CIS components that do not exist in `control_plane`. EC-031/EC-034 AMBIGUOUS (S4-32). |
| 7 | State/idempotency/concurrency | M | Write concurrency is in D10-07. Backing store ADR-0001 PROPOSED. SRP/policy_version revalidation on every hit (CACHE-001 Revalidation row) needs a policy version source. |
| 8 | Error/fallback | P | Fail-open to a miss is the natural fallback; stated in cache-strategy but unimplemented. |
| 9 | Scenario/EC coverage | P | SCN-CACHE-001 S4-32 DEFECT_FIXABLE (ADMITTED to COMPLETED transition contradicts arch §46.3); SCN-CACHE-004 AMBIGUOUS/Architect; EC-028 AMBIGUOUS; EC-031 AMBIGUOUS; EC-034 AMBIGUOUS/Architect; SCN-CACHE-002/003/005 NO_DEFECT_FOUND (S4-32 jsonl). |
| 10 | Dependencies | M | Trusted tenant scope (S2), DGE classification, CIS, ADR-0001, policy version source, cache-aware ledger accounting for a zero-call hit (AC-036 measurement separation, `cache-strategy.md:634`). |
| 11 | Size/complexity | M | Greenfield: store, key builder, four-check gate, invalidation, deletion propagation. Largest of the candidates. |
| 12 | Verifiability | P | A fixture demo could prove a hit skips the port and a cross-tenant lookup misses; it could not prove authorization or deletion correctness until the decisions exist. Hit-rate or saving claims are not provable offline. |

Blockers by ID:
- Architect: AQ-CACHE-01, -02, -03, -04, -05; EC-034 hash naming; SCN-CACHE-001 transition contradiction.
- Product Owner: D10-01, D10-05 (DP-2, DP-7), D10-06 (DP-4), D10-07, and the DP-1/DP-3 sub-decisions.
- External evidence: ADR-0001 store choice needs local benchmark evidence (none exists).
- Implementation prerequisite: trusted identity (S2); DGE/CIS components.
- Unrelated documentation debt: semantic-cache items (CACHE-002) are outside an exact-only slice.

Can S5 be READY? No (D): missing mandatory security/correctness contracts (permission-aware key, tenant scope, deletion surface, serve-time authorization). Under the stated rule it is BLOCKED, and these contracts are not optional extras for a cache.

## 4. Additional candidate

Considered A: "baseline-vs-optimized measured comparison" on `benchmarking/`/`evaluation/`. `BaselineRunner` exists (127 lines) but `run_optimized()`, `compare()` and `report_regression()` are explicitly not declared and `RegressionReport` is undefined (`interfaces.md` ~2192, 2204; `SOURCE-GAP-EVAL-01`). It needs an optimization to compare, and the only existing one is S3. Verdict: not an independent slice. It is an evidence extension of S3 (a before/after pair on the same fixture, both measured with one tokenizer). Introducing `compare()` would create a contract whose types are undefined: that would be inventing a contract. Not recommended as separate.

Considered B: "governed single-provider execution with honest accounting". This already exists (central layer, one real adapter, CLI, `DemoEvidenceReport` labelling PROVIDER_REPORTED / NOT_MEASURED, `TokenAccountingTraceTest`). It is the baseline S1/S3/S4 would sit on, not a new slice. Remaining gaps are Requests A/B and 10 of 58 canonical members measurable.

Result: no additional candidate justified. One composition note: "S3 + before/after evidence record" is the only combination that gives a user-visible optimization with measurable (token-count, not cost) evidence.

## 5. Summary comparison (DERIVED, not a decision)

| Candidate | Built | User-visible value | Security contracts missing for the slice | Smallest unlocking package |
|---|---|---|---|---|
| S3 | Yes (interim, default-off, wired) | Medium: real token reduction, unverified cost | None identified for the interim stage, pending Architect (c) | 2-4 Architect answers + 1 PO scope acceptance + evidence run |
| S4 | Yes (in-process) | Protective only | Cross-process/restart double-execution; identity limit | PO acceptance of limits; Architect on requirement status |
| S5 | No | High | Yes: key, scope, deletion, serve-time authorization | AQ-CACHE-01..05 + D10-01/05/06/07 + S2 + ADR-0001 |

Relative to S4-34's S1: S3 competes with S1 because its decision logic is real, not synthetic, which sidesteps H1 (a record of "no optimization" would be a manufactured decision, while S3's APPLIED/NO_DUPLICATES/REJECTED_* statuses are produced by actual checks). That is an observation for the Architect/Product Owner; I do not select.

## 6. Limits and unverified items
- No tests, builds or git history checks were run; test counts quoted are plan statements. Plan line 4847 says reviewer edits were not re-reviewed.
- Line numbers for `PromptAssembler` (~203-258) and `CentralExecutionLayer` (76-102) are approximate from partial reads.
- The plan's authorization record for U1+U2 and the Q9 text were not located; I relied on class Javadoc.
- Search for request-level idempotency requirements was bounded (PS, Spec, architecture only); `interfaces.md`, `edge-cases.md` and `scenario-matrix.md` were not exhaustively searched for it.
- The statement "no cache package exists" rests on a filename search under `control_plane/src`.
- Scenario/EC classes are from S4-31/32 jsonl lines read in this run; SCN-OPT-003, SCN-NOPT-*, EC-050/051 were not re-read.

