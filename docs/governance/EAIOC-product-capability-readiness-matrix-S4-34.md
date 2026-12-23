# EAIOC Product Capability Readiness Matrix — S4-34

Documentation-only assessment at `main` = `3314a5e` (plan v1.1.57, register Section AG, 107 rows). **A classification here is an assessment, not an authorization, an approval or a Product Owner decision.** Method: two fresh read-only analysts read the live sources and inspected `control_plane/` by listing and reading (nothing was built, run or tested); the S4-34 author spot-checked that the commits the analysts cite exist (15 of 15 resolved) and that the application and Anthropic adapter packages exist. Evidence limits (disclosed): per-capability scenario/edge-case counts are INFERRED from title keywords over the S4-31/S4-32 data and overlap; `security.md`, `observability.md`, `eval.md`, `SCALING.md` and `optimization-catalog.md` were read through registers, the requirement matrix and targeted searches rather than line by line; test counts are quoted from plan/CLAUDE.md, not re-run; approval status of the real-provider and CLI-era commits was not located in the plan (NOT_VERIFIED); `CLAUDE.md` and plan status text are stale against the tree.

## Summary (12 capabilities, source-derived grouping; not averaged)

| Cap | Capability | Classification | Primary blockers |
|---|---|---|---|
| CAP-A | Request/task understanding, intent, entities | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | no T1.2/T1.3 interface contract (SOURCE-GAP-EXECPLAN-41/-42); §49 tenant-scope resolution has no runtime owner |
| CAP-B | Context integrity, selection, pruning, compression, budgeting | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY (selection/pruning/compression); READY WITH EXPLICIT LIMITS for the built sub-scope (Sanitizer, Prompt Assembler, OutputController, budget gate) | tenant-scoped ContextItem contract (SOURCE-GAP-EXECPLAN-45/-46..-53, DC-5, N-5, row 105); EXE-P1.1.A unapproved |
| CAP-C | Cache strategy, keys, lifecycle, freshness, invalidation | BLOCKED BY PRODUCT OWNER DECISION (Architect co-dependency) | D10-01, D10-05, D10-06, D10-07; AQ-CACHE-01..05; rows 103/104; ADR-0001 PROPOSED; no cache code |
| CAP-D | Model routing, cascade, fallback, provider abstraction | BLOCKED BY PRODUCT OWNER DECISION (routing, cascade, production use); the single-provider port and Anthropic adapter exist and have test files, but no test was run in S4-34 and approval of the real-provider commits is NOT_VERIFIED, so no ready sub-scope is claimed | Requests A and B, D10-13, provider-evidence rows 21-26, SCN-MODEL-003 vs PS §51.5, ADR-0005 PROPOSED |
| CAP-E | Agent execution, orchestration, workflow state | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | ADR-0002/0006 PROPOSED; conflicts EC-135, SCN-CMP-005, EC-203/SCN-CMP-073; platform audit undesigned (-49) |
| CAP-F | Tool/MCP execution and results | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | `AuthorizationContext` undefined (-43); D10-03, row 74 |
| CAP-G | Memory, retrieval, state consistency | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | memory scope owner/carrier (-47/-48), ADR-0002, D11-01, rows 105-107 |
| CAP-H | Quality evaluation, outcome verification, quality gates | READY WITH EXPLICIT LIMITS only for the existing baseline evaluation record and `OutputController` schema/length enforcement; a deterministic outcome-verification record type does not exist and whether it may exist without the verifier calibration layer is open Architect question A2 (S4-34 review: not ready beyond that); probabilistic gates and VCL BLOCKED BY PRODUCT OWNER DECISION | rows 78, 85, 98; D10-10/11 |
| CAP-I | Security, authorization, tenancy, residency, audit, policy | BLOCKED BY PRODUCT OWNER DECISION | D10-01/03/04, threat model, identity rows, trusted-identity owner (-46); tenant/organization are caller-asserted strings |
| CAP-J | Observability, telemetry, cost accounting, budget control | READY WITH EXPLICIT LIMITS (observation-only accounting; OBJ-011's verified-savings outcome is not met because no real entry can be `verified=true`) | Requests A and B block cost-cap and input-limit enforcement; telemetry/audit sink blocked on ADR-0004, -01/-29/-49; only 10 of 58 ledger members evidenceable, so every real entry is `verified=false` |
| CAP-K | Resilience, recovery, idempotency, concurrency | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY (checkpoint/resume/recovery/XEC) **and, after S4-34 independent review, request-level idempotency is also BLOCKED BY PRODUCT OWNER DECISION** for any outcome-integrity or non-idempotent-side-effect claim (a restart silently re-admits the id and may duplicate a provider call; a failed first execution consumes the id permanently; retry semantics and Q9 are undecided); what exists is an implemented, documented in-process limit, not a ready scope | ADR-0002/0006; conflicts EC-135, SCN-CMP-005, SCN-REC-003; Q9 |
| CAP-L | Central execution / composition layer | **READY WITH EXPLICIT LIMITS for local, fixture-driven use only; BLOCKED BY PRODUCT OWNER DECISION for any claim of tenant isolation, authentication or production use** (S4-34 review: it is the admission path for caller-asserted tenant identity, so the CAP-I block applies to its admission scope) | single-process, in-memory, caller-asserted identity (D10-01/03/04, -46); SOURCE-GAP-EXECPLAN-40 not closed |

**No capability is READY FOR DESIGN-TO-IMPLEMENTATION HANDOFF.**

**S4-34 independent review corrections.** (1) Taxonomy: the review found product areas the twelve capabilities do not cover. They are added below as capabilities that are **NOT ASSESSED / INSUFFICIENT EVIDENCE** (no analyst assessed them; none is scored): **CAP-M Optimization Intelligence Layer** (OI-001..005, `architecture.md` §14, `interfaces.md` §43.14 `OptimizationDecisionOutcome`; the capability behind a DO_NOT_OPTIMIZE decision); **CAP-N Developer/coding-agent optimization** (DA-001..025, `architecture.md` §9, §22; a first-class product requirement per `architecture.md` line 331); **CAP-O Layer 3 / P5 inference serving** (§26, INFOPT-001..011); **CAP-P Retrieval** (`architecture.md` §11.8 Token-Aware Ranker and §11.9 T1.12 Adaptive Retrieval/Top-K; INTF-005 ContextRetriever; the identifier T1.4 does not occur in the sources) and **Context Lifecycle Intelligence** (CL-001..007, §15, including CL-007 Session Phase Management) as separate from memory; **CAP-Q Benchmarking, rollout, regression and experimentation** (§32, §34, §35, EL-001..005) and **scaling, capacity and enterprise deployment/configuration** (SCALING.md SC-001..008, §33, §38). Further uncovered areas found by the S4-35 closeout review (also NOT ASSESSED): integration modes and the common representation layer (§5.2, §5.3; Problem Statement §4); the Batch/Asynchronous Optimizer (§13.5); the operating-model and boundary sections §47.5, §47.6, §47.7, §47.11 and §47.13; product-level §40 success metrics and §42 maturity model. (2) The headline classifications of CAP-D, CAP-H, CAP-J, CAP-K and CAP-L above were tightened after the review applied the stated blocking rule. (3) The INFERRED per-domain scenario counts in Part 1 are unreliable; five were checked and are wrong (SCN-REQ is 11 not 9, SCN-MODEL 5 not 4, SCN-PROV 4 not 3, SCN-TOOL 7 not 6, SCN-CONC 6 not 5); treat all Part 1 domain counts as approximate. (4) Each capability's dimension tables in the parts below keep the analyst's original sub-scope wording; the headline classification in this summary governs. The cross-cutting blockers are: (1) the tenant and organization scope contract (SOURCE-GAP-EXECPLAN-45; D10-01 and DC-5 are Product Owner decisions; EXE-P1.1.A unapproved); (2) Requests A and B and SOURCE-GAP-EXECPLAN-40; (3) ADR-0001, 0002, 0005, 0006 PROPOSED; (4) AQ-CACHE-01..05 and register rows 105-107.

Footprint note (assessed by listing, not execution): `control_plane/src/main` has 123 Java files and `src/test` 96 across `accounting`, `application` (composition root, central execution layer, CLI), `benchmarking`, `core`, `evaluation`, `output_controls`, `pipeline/t1_context/sanitizer`, `policy/context_policy`, `prompt_assembler`, `providers` (profiles, adapters incl. an Anthropic adapter). No package exists for ESM/CVM/WVM/CPM/RE/CIG/CEC/PRV/DPE/CAR/SRP/SPM/RCO, SGE/DGE/TMG/HAG/CIS/FTR/XEC/SPC/VCL, memory, a cache, a quality-gate framework, a telemetry sink or an authentication layer.

---

# Part 1 — CAP-A to CAP-F (analyst output, verbatim)

# EAIOC capability readiness, Part 1 (CAP-A to CAP-F) — read-only assessment

Basis: live files at `D:\GenAI\Practice\Tok_Agent`, HEAD per task (3314a5e), execution plan v1.1.57, register 107 rows (S4-33). Nothing was run, built, or edited. Labels: **SOURCE-STATED** (a source says it), **DERIVED** (a documentation edit or computation from sources), **INFERRED** (my reading; not stated).

## 0. Method limits (read first)

1. **Entry counts per capability are INFERRED, not authoritative.** No source maps the 495 EC/SCN entries to these six capabilities. I counted by title keyword over `EAIOC-scenario-edge-case-review-rows-S4-31.jsonl` (366 rows) and used `s32_class` from `EAIOC-scenario-edge-case-reconciliation-S4-32.jsonl` (495 rows) where present. Keyword sets overlap, so the counts are not additive, and the class used is the S4-31/S4-32 class, not necessarily the S4-33 final class (S4-33 corrected 23 more entries; the five source conflicts remain per `EAIOC-scenario-edge-case-assurance-ledger-S4-33.md` §4). "Exception" below = AMBIGUOUS / MISSING_SOURCE_CONTRACT / SOURCE_CONFLICT after the S4-32 second pass. Several of those were later reclassified or corrected; treat the lists as pointers for the Architect, not as a final set.
2. **Cache is the exception**: its entry universe is the reviewed S4-28 set, SOURCE-STATED in `EAIOC-cache-behavioral-review-ledger-S4-28.md` §1: 97 entries (44 EC, 53 SCN), 22 EC + 40 SCN as CORE and 22 EC + 13 SCN as CONSTRAINT.
3. Implementation footprint: a class existing is **not** proof of working behaviour. I read class names, Javadoc of a few classes and plan/CLAUDE.md status text only. I did not read method bodies, so "tested" below means "a test class of that name exists", with plan-recorded counts quoted as plan claims.
4. `docs/governance/EAIOC-requirement-traceability-matrix-S4-33.md` and `docs/execution-plan-p1-steps.md` were not opened. OBJ/SEC mappings below come from the Engineering Spec traceability tables (ES lines 2557-2570, 2588) and the OBJ-015..035 list (ES lines 216-234).
5. Tests in `control_plane/src/test`: 96 Java files, all packages listed; main packages listed in section 8 per capability.

Product-owner decisions are not invented: where I name a decision it is one already recorded as open in the register or packet.

## 1. Cross-cutting facts used by all six

- **Tenant-scope contract is not closed.** `SOURCE-GAP-EXECPLAN-45` (ContextItem lacked tenant/org; `interfaces.md` §1.12 vs §5.1) is narrowed, still OPEN; `-46..-53` record unowned/undesigned tenant-scope work (CLAUDE.md "EXE-P1.1 typed foundation"; plan §38 lines ~3917-3930). Register row 3 `EXECPLAN-51/R-c` PARTIAL (Architect), row 43 `EXECPLAN-51` PO, row 50 `EXECPLAN-52` PARTIAL. D10-01 (row 1 `EXECPLAN-52/R-d`, XG-07, XG-08, EXECPLAN-51) is a Product Owner decision (packet line 87). Open human decisions on `EXE-P1.1.A`: N-5, N-6 coverage, DC-5 (blank-value rule) (plan §19.2.13).
- **No production composition path to a real provider**: `SOURCE-GAP-EXECPLAN-40` implementation remediation delivered (`158609a`) but the gap is NOT closed; Requests A (currency of policy caps) and B (no approved production tokenizer; every request with a cost cap or input limit fails closed) OPEN (CLAUDE.md `REM-P0.4.B-01`, `REM-P0.6.C-01` paragraphs). Register row 62 PARTIAL (HD) names them.
- **ADRs**: ADR-0001..0006 `PROPOSED`, ADR-0007 `ACCEPTED` (each file line 7). No ADR is accepted for cache store (0001), execution-truth store (0002), telemetry (0004), provider adapter pattern (0005), XEC coordination (0006).
- **P-tiers (SOURCE-STATED, `architecture.md` §36 lines 2658-2688):** P0 = Token accounting, baseline harness, Sanitizer, Context policy, Prompt assembler, Output controls, Observability, Quality evaluation. P1 = exact prompt caching, dedup, pruning, adaptive Top-K, tool-output filtering, query compression, context compression, output schema/length, soft reset. P2 = model routing, cascade, semantic caching, tool-result caching, reasoning budget, agent early exit. P3 = token-aware ranking, reordering, etc. P4 = Decision Engine and OI items.
- **Current corpus state of catalogue assurance (S4-33):** 495 entries; 364 had two independent reads, 73 one read plus exception revalidation, 58 first-pass-only; 66 + 37 exception entries need Architect or PO answers (rows 105-107, AQ-CACHE-01..05, N-5, D10 items) (`...assurance-ledger-S4-33.md` §2, §8). Rows 105 `CAT-POLICYCHANGE-SCOPE`, 106 `CAT-SOURCE-CONFLICTS`, 107 `CAT-MISSING-CONTRACTS` are OPEN (Architect).

---

## CAP-A — Request/task understanding, intent and outcome constraints

**Canonical name and source refs (SOURCE-STATED).** T0.2 Task/Complexity Analyzer (`architecture.md` §10.2 line 666; PS §6.2; ES §7.2), T1.2 Intent Classifier (`architecture.md` §11.2 line 743; PS §6.5; ES §7.5), T1.3 Entity Extraction (`architecture.md` §11.3 line 777; PS §6.6; ES §7.6), the External Entrypoint contract (`interfaces.md` §2, INTF-001, line 165). T0.1 Model Router and T0.3 Reasoning Budget are in CAP-D.

**User problem/outcome.** SOURCE-STATED only as component roles (classify intent into an 11-intent taxonomy feeding 7 downstream policies; extract entities for 5 consumers, per plan gaps `-41`/`-42`). A single product-outcome sentence for "understanding a request" is **DERIVED**; no source states CAP-A as a standalone user outcome.

**Governing IDs.** OBJ-001 (via query compression, not CAP-A proper), OBJ-009 (dynamic budgets, ES 2565, §8.3 OI-003), NFR-011 (ES §7.25 per ES line 2604), NFR-005 (schema/version), OBJ-023..025 (operating mode, overhead) (INFERRED fit). Edge-case anchors: EC-002 (`schema_version` handling), EC-005 (low classification confidence), EC-007 (UNKNOWN intent), EC-008, EC-009, EC-010 (entity hallucination), EC-018, EC-056, EC-059, EC-096, EC-217.

**Architecture components.** T0.2, T1.2, T1.3 (above). No formal component IDs for T1.2/T1.3 in `interfaces.md` §37.1 (SOURCE-STATED, plan gap `-41`/`-42`).

**Interfaces/types.** `ControlPlaneRequest` INTF-001 (core subset exists in code; P0 subset only). `TaskComplexityResult` is defined (`interfaces.md` §9.1, per S4-31 row EC-005 anchors). **No `IntentClassificationRequest/Result`, no `Intent` enum, no `Entity{}` schema** (`SOURCE-GAP-EXECPLAN-41`, `-42`, plan lines 3913-3914). `ControlPlaneRequest` has no intent field (`SOURCE-GAP-EXECPLAN-37`; `requestType` is an 8-value environment enum).

**Security/tenant boundaries.** EC-001 (missing `tenant_id` rejects before any stage), TS-1 identity pair contract (`interfaces.md` §27.3), `architecture.md` §49 Trusted Identity and Tenant Scope Resolution (a logical responsibility with **no assigned runtime owner**). Untrusted caller hints (EC-006 request-type mismatch).

**Scenario/edge-case coverage (INFERRED counts).** Keyword set (intent|classif|entit|request|task|complexity|schema_version|…) matched 65 entries (29 EC, 36 SCN). By S4-31/32 class: NO_DEFECT 26, CONSISTENT 7, DEFECT_FIXABLE 13, AMBIGUOUS 6, MISSING_SOURCE_CONTRACT 12, SOURCE_CONFLICT 1. Domain SCN-REQ has 9 scenarios (SCN-REQ-007, -008, -010, -011 are exceptions per S4-32 second pass; -008 and -010 were later corrected). Owner ARCHITECT for all. Notable MISSING: EC-002 (error codes appear in no other doc), EC-007, EC-018 (root `SOURCE-GAP-EXECPLAN-41`), EC-003/-006/-021 ("fits row 107 class", S4-32 ledger §2). One SOURCE_CONFLICT in this set: SCN-CMP-005 (conflict list in S4-33 ledger §4).

**Quality dimensions.** QG-001 accuracy and QG-002 task completion apply to classification (INFERRED; classification confidence thresholds are source gaps, EC-005). No QG-NNN is dedicated to classification.

**Dependencies.** CAP-D (route needs complexity/intent), CAP-B (T1.3 entities feed ranking/retrieval), tenant scope (§49), `SOURCE-GAP-EXECPLAN-43` (SecurityContext). P1 execution units `TECH-002/003/017/018` consume a pre-resolved intent by human decision HDR-5/HDR-6 (2026-10-08): a mechanism is not implemented and the T1.2 interface contract is deferred (plan lines 3913-3914).

**Related register/AQ/ADR/PO.** Rows 105-107 (`CAT-*`), `SOURCE-GAP-EXECPLAN-41/-42/-43/-45`, HDR-5/-6/-7 (decided), CONTRA-EXECPLAN-03 (`T0.x` label conflict, resolved row 51). No ADR. No AQ-CACHE item.

**Implementation footprint.** `core/schemas/ControlPlaneRequest.java`, `RequestType.java` (and 17 `core/schemas` types), `core/errors`. Nothing for T0.2, T1.2, T1.3. Tests: `core/schemas`, `core/errors`. Missing: any classifier, entity extractor, complexity analyzer; the schemas for them.

**Missing evidence and exact next action (INFERRED).** (1) Architect design answer for T1.2/T1.3 contract rows (`interfaces.md` §37.1) and error-code allocation (EC-002 class). (2) Decide whether intent is an input field on `ControlPlaneRequest` (affects CORE-GAP-01/`-37`). (3) Only then a design/contract package. No product decision is needed for the minimum slice if HDR-5/-6 pre-resolved-intent stays the rule.

**12 dimensions.**

| Dimension | Status | One-line evidence |
|---|---|---|
| Product outcome | PARTIAL | Roles stated (PS §6.5/§6.6); no standalone outcome statement. |
| Requirements | PARTIAL | Indirect OBJ/NFR links only (ES lines 2565, 2604); no dedicated OBJ. |
| Architecture | COMPLETE | `architecture.md` §10.2, §11.2, §11.3 specify components. |
| Interfaces | MISSING | No T1.2/T1.3 contract (plan gaps `-41`/`-42`, lines 3913-3914). |
| Security/governance | PARTIAL | §49 has no runtime owner; EC-001 only fixes missing-tenant rejection. |
| Behavior (scenarios/ECs) | PARTIAL | 12 MISSING + 6 AMBIGUOUS + 1 CONFLICT of 65 keyword matches (INFERRED). |
| Evaluation | PARTIAL | Classifier accuracy thresholds undefined (EC-005 gap); QG-001 generic. |
| Dependencies | PARTIAL | HDR-5/-6 narrow P1 dependency but leave contract absent. |
| Decisions | PARTIAL | HDR-5/-6 recorded; N-5/DC-5 and the §49 owner still open. |
| Implementation footprint | MISSING | Only `ControlPlaneRequest` core types exist. |
| Operational readiness | NOT_VERIFIED | No code to operate; nothing assessed. |
| Verification plan | MISSING | No test plan beyond EC text; no classification benchmark. |

**Classification: BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY.** Basis: missing interface contracts (`-41`, `-42`, SOURCE-STATED), unowned identity/tenant scope resolution (§49), and 12 MISSING_SOURCE_CONTRACT entries owned by Architect. Not a Product Owner block.

---

## CAP-B — Context integrity, selection, pruning, compression, summarization and budgeting (incl. Sanitizer and Prompt Assembler)

**Canonical name and source refs.** Layer 2 Context Optimization (`architecture.md` §7; component specs §11: T1.1 Sanitizer 721, T1.5 Soft Reset/Budgeter 1014, T1.8 Compressor 973, T1.9 Pruner 864, T1.10 Deduplicator 889, T1.11 Reorderer 999, T1.12 Adaptive Top-K 946, T2.1 Query Compressor 1049; §12.2 Prompt Assembler; §15 Context Lifecycle Intelligence 1378; §46 Context Integrity Gate (CIG), Context Expansion Controller (CEC), Context Version Manager (CVM)); PS §6.4, §6.9-§6.17; ES §7.4, §7.9-§7.16. Techniques `TECH-001..008`, `TECH-020` (`optimization-catalog.md`).

**User problem/outcome.** SOURCE-STATED: reduce input tokens and bound context growth without dropping needed or security-classified content (OBJ-001, OBJ-003; `CLAUDE.md` rule 6 and SEC-001). The "summarization" capability is under T1.8/T1.5 (compaction); there is no separately named summarizer component (INFERRED).

**Governing IDs.** OBJ-001, OBJ-003, OBJ-004, OBJ-009 (ES 2557-2565); SEC-001 (Prompt Assembler preserves security instructions, ES 2588), SEC-005 (compression preserves safety/security), OBJ-016..022 hardening (logical vs model-admitted context, CIG, tiered eviction), OBJ-034 (CIS screening before optimization may admit content), OBJ-026; NFR-001 (latency). AC-nnn mapping not individually verified.

**Architecture components.** T1.1, T1.5, T1.8-T1.12, T2.1, Prompt Assembler, CIG, CEC, CVM, CIS (security.md GSP-005), context dependency graph (INTF-011).

**Interfaces/types.** INTF-004 ContextItem, INTF-005..011 (retriever, pruner, deduplicator, compressor, reorderer, budgeter, dependency graph), INTF-072 Sanitizer contract (`interfaces.md` §44, line 5185). `ContextItem` 24→26 members correction pending in design note (EXE-P1.1.A not approved).

**Security/tenant boundaries.** The correction pass added `tenant_id`/`organization_id` to `ContextItem` and explicit `scope` inputs (interfaces v1.4.0), but SOURCE-GAP-EXECPLAN-45 remains open and `-46..-53` are unowned (see section 1). Security-classified content is never pruned/compressed (CLAUDE.md rule 6). HDR-2/`-39`: no blanket exemption of security classification from output limits; the future TECH-017/018 design must define it.

**Scenario/edge-case coverage (INFERRED).** Keyword set matched 128 entries (58 EC, 70 SCN): NO_DEFECT 53, CONSISTENT 16, DEFECT_FIXABLE 21, AMBIGUOUS 23, MISSING 13, DUPLICATE 2. Notable exceptions: EC-011, -012, -018, -055, -062, -088, -095, -096, -117, -120, -124, -158, -159, -217; SCN-BUD-002/-004, SCN-ADM-005, SCN-AGENT-002/-005, SCN-MEM-001/-003, SCN-CMP-016/-018/-028/-036/-064 (row 105 family: SCN-CMP-016, -038, EC-105). Source conflicts affecting context: none named for this set specifically; row 105 `CAT-POLICYCHANGE-SCOPE` OPEN (Architect, PO approves normative change).

**Quality dimensions.** QG-001..QG-006 and QG-007 safety (`quality-gates.md`); mandatory per-optimization quality checkpoint (CLAUDE.md summary of quality-gates). `QG-FRESHNESS-GATE` row 78 PO (freshness as a binary constraint, D10-11).

**Dependencies.** Tenant scope (CAP prerequisite), T1.3 entities (CAP-A) for ranking, CAP-C (context cache), CAP-E (CVM/CIG state), CIS (security.md), ledger (Capability 1).

**Related register/AQ/ADR/PO.** Rows 3, 43, 50 (tenant scope), 74 `ARCH38-TOOLFILTER-TYPE` PO, 78 PO, 105, 107; D10-08; `SOURCE-GAP-EXECPLAN-29/-36/-45/-52`. ADR none specific.

**Implementation footprint (read from tree).**
- `pipeline/t1_context/sanitizer/`: `Sanitizer`, `Normalizer`, `SanitizerOutput`, `TokenCounter`, `JTokkitTokenCounter`, `TokenCounterIdentity`. Tests: `SanitizerTest`, `integration/SanitizerIntegrationTest`, `StubDownstreamConsumer`. Gate P0.3 approved (CLAUDE.md); no-op normalization, counter only; deferred transforms `-21..-26`.
- `prompt_assembler/`: `PromptAssembler`, `AssembledPrompt`, plus `DuplicateBlockEliminator`, `DuplicateBlockQualityGate`, `DuplicateBlockDecision`, `DuplicateBlockDecisionSink`. Tests: `PromptAssemblerTest`, `DuplicateBlockEliminationTest`, `DuplicateBlockQualityGateTest`, `integration/PromptAssemblerIntegrationTest`, `application/DuplicateBlock*Test`. Gate P0.5 approved for the assembler. The duplicate-block code is **interim, non-canonical, default OFF, user-input-only, research maturity**, not the canonical `T1.10`/INTF-007 and recorded as unregistered operator-directed work (plan line 4847 and line 2761).
- `output_controls/`: `OutputController`, `OutputSchema`, `CandidateOutput`, `ValidatedOutput`, `MalformedOutputException` (CAP-B-adjacent output side; Gate P0.6; length by JTokkit token boundary only, `-39`).
- `policy/context_policy/`: budget enforcement (`PolicyBudgetEnforcer`, `PreExecutionBudgetGate`, `PreExecutionCostEstimator`, `CostReconciler`).
- Not present: pruner, compressor, summarizer/compactor, reorderer, ranker, Top-K, budgeter, CIG/CEC/CVM, CIS, dependency graph, `ContextItem` and `ContextItem`-based operations.

**Missing evidence and exact next action (INFERRED).** The first context-selection slice needs a tenant-scoped `ContextItem` closure: approve the revised `EXE-P1.1.A` note, record the DC-5 decision and N-5/N-6, and resolve the owner of §49. The existing interim dedup is operating on plain text only and cannot be reused as the canonical operator.

**12 dimensions.**

| Dimension | Status | One-line evidence |
|---|---|---|
| Product outcome | COMPLETE | OBJ-001/003 + SEC-001 define outcome and safety constraint. |
| Requirements | COMPLETE | OBJ/SEC mapping to ES §7 sections (ES 2557-2565, 2588). |
| Architecture | COMPLETE | `architecture.md` §11/§12/§15/§46 specify each component. |
| Interfaces | PARTIAL | INTF-004..011 exist; `ContextItem` identity/scope correction not approved; `PolicyOverride` undefined (`-33`). |
| Security/governance | PARTIAL | Tenant scope open (`-45`, `-46..53`); CIS/CIG designed in docs, not in code. |
| Behavior (scenarios/ECs) | PARTIAL | 13 MISSING + 23 AMBIGUOUS of 128 keyword matches (INFERRED); row 105 open. |
| Evaluation | PARTIAL | `quality-gates.md` QG-001..007 define method; PROPOSED DEFAULT thresholds, no local evidence. |
| Dependencies | PARTIAL | Needs tenant scope, intent/entities, cache; none implemented. |
| Decisions | PARTIAL | Owner decisions on tenant scope/DC-5/N-5 unresolved; HDR-8..13 recorded. |
| Implementation footprint | PARTIAL | Sanitizer, Assembler, OutputController, budget gate exist; pruning/compression/summarization do not. |
| Operational readiness | PARTIAL | No composition-root-to-real-provider path is validated; interim dedup default OFF; Request A/B open. |
| Verification plan | PARTIAL | P0 tests exist; no benchmark corpus or per-technique quality validation in code. |

**Classification: BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY** for selection, pruning, compression, summarization and budgeting (the tenant-scoped ContextItem contract and the §49 owner are unresolved mandatory tenant issues, which block the affected scope). **READY WITH EXPLICIT LIMITS applies only to the already-implemented bounded sub-scope** (Sanitizer, Prompt Assembler, output-length budget). Not averaged; both facts are stated.

---

## CAP-C — Cache strategy (exact, semantic, tool-result, embedding, provider-native, application, context)

**Canonical name and source refs.** `docs/cache-strategy.md` CACHE-001..007 (EXACT, SEMANTIC, TOOL_RESULT, EMBEDDING, PROVIDER_NATIVE, APPLICATION, CONTEXT); T1.6 Prompt Cache (`architecture.md` §11.4 line 795), T1.7 Semantic Cache (§11.5 line 831), T3.3 Tool Result Cache (§13.3 line 1191), cache economics §16 line 1508, SRP (§46.2.11); PS §6.7, §6.8, §6.22; ES §7.7, §7.8, §7.22. Techniques `TECH-009`, `TECH-010`, `TECH-012`.

**User problem/outcome.** SOURCE-STATED: avoid repeatedly processing identical prompt prefixes and reuse results (OBJ-005, OBJ-007; "no LLM call" path in `architecture.md` §2). P1 contains "exact prompt caching"; P2 contains "semantic caching" and "tool-result caching" (`architecture.md` §36).

**Governing IDs.** OBJ-005, OBJ-007, OBJ-014 (security/tenant boundaries, ES 2570 "7.7/7.8 cache isolation/auth"); SEC-002 (authorization-aware keys), SEC-003 (tenant/workspace isolation), SEC-004 (retention, "no prohibited caching"), SEC-007 (authorization + freshness); SEC-013 (deletion across every surface including caches; quoted in the question register), OBJ-029 deletion/retention, OBJ-016..022 (SRP, version stamps), EC-141.

**Architecture components.** T1.6, T1.7, T3.3, SRP (Stale Result Protection), DGE deletion propagation, SPM supersession (§46/§47).

**Interfaces/types.** INTF-012 CacheStore (§6, 7 schemas), `CacheEntry`, `CacheLookupRequest/Result` (§6.2, §6.3, §6.5), `validate_cache_hit` and `StaleCheckContext` (§42.11), `DataSurface` enum with only CACHE_EXACT and CACHE_SEMANTIC among caches (§43.2).

**Security/tenant boundaries.** Tenant as first key component (CLAUDE.md rule 4; `conventions.md` §9.1/§13.2). Open: AQ-CACHE-05 (permission-aware key vs hit-time check), AQ-CACHE-02 (who calls `validate_cache_hit`, window, BLOCKED mapping), AQ-CACHE-03 (residency; `CacheEntry` has no residency field), AQ-CACHE-04 (DataSurface coverage). `cache-strategy.md` keys for CACHE-001/002 omit authorization while CACHE-003 includes `auth_context_hash` (AQ-CACHE-05 evidence).

**Scenario/edge-case coverage.** Reviewed universe 97 (44 EC, 53 SCN), SOURCE-STATED (S4-28 §1). By latest per-entry class parsed from S4-32/S4-31 data (INFERRED, pre-S4-33 corrections): NO_DEFECT 35, CONSISTENT 11, DEFECT_FIXABLE 30 (many since corrected), AMBIGUOUS 20, MISSING 1. Exception IDs in the set: EC-028, -031, -034, -098, -105, -141, -168, -169, -202, -212; SCN-CACHE-004, SCN-CMP-006, -011, -022, -063, -072, -090, SCN-CODE-007, SCN-OPT-001, -006, -007 (several since reclassified/corrected, e.g. SCN-CACHE-004, SCN-CMP-006). Anchor contradiction: SCN-OPT-007 vs CACHE-005's Revalidation cell (AQ-CACHE-01). Note the S4-28 ledger, not the S4-31 jsonl, owns cache relevance; the S4-31 `cache` field marked only 1 YES and 19 CONDITIONAL entries and is not a usable cache universe.

**Quality dimensions.** QG-004 factuality/freshness-related, QG-006 semantic equivalence (semantic cache), QG-007 safety; `QG-FRESHNESS-GATE` row 78 PO. Semantic-cache threshold/verifier calibration (VCL, OBJ-028) are PROPOSED DEFAULT (INFERRED from the chain-doc convention).

**Dependencies.** Tenant scope and key-namespace form (D10-01), ADR-0001 cache backing store (`PROPOSED`, no accepted store), CAP-D (provider-native cache accounting; cache write/read accounting in the ledger), CAP-E (ESM/CVM stamps for SRP), CAP-F (T3.3), DGE deletion (D10-06).

**Related register/AQ/ADR/PO decisions (SOURCE-STATED).** Register rows: 1 (`EXECPLAN-52/R-d`, PO), 2 `XG-05` PO, 3 PARTIAL Architect, 4 `XG-02` PO, 6 `XG-07` PO, 7 `XG-08` PO, 9 `AUD-A6` PO, 10 `CCH-AUD-06` PO, 11 `CCH-AUD-07` PO, 13 `CCH-AUD-09` PO, 17 `CCH-AUD-10` PO (10 PO rows in the cache block), 12 `CCH-AUD-08` BLOCKED, 15 `CCH-AUD-14` BLOCKED (research), 103 `AQ-CACHE-01` OPEN Architect, 104 `AQ-CACHE-02` OPEN Architect. Packet: D10-01 (scope), D10-05 (keys/residency, DP-2 A, DP-7 A), D10-06 (deletion surface, DP-4 B), D10-07 (lifecycle semantics: write concurrency, maximum lifetime, TTL rule, store protection, scope, pipeline order; `CCH-AUD-06/07/09/10`, `AUD-A4`, `AUD-A10/CONV2-04`). Architect questions AQ-CACHE-01..05 in `EAIOC-architect-question-register-20261222.md` (each states "PREPARED — AWAITING ARCHITECT"; none answered). ADR-0001 PROPOSED. `PROPOSED (not adopted)` recommendation for AQ-CACHE-01 is alternative A (T1.6 = EAIOC exact cache only), MEDIUM confidence.

**Implementation footprint.** **None.** No cache, key, store, lookup, SRP or invalidation class under `control_plane/src/main` (package list: accounting, application, benchmarking, core, evaluation, output_controls, pipeline/t1_context/sanitizer, policy/context_policy, prompt_assembler, providers/adapters, providers/profiles). The ledger carries cache token fields as part of `CostLedgerEntry.Cache` only (accounting, not a cache). Fully design-only.

**Missing evidence and exact next action (INFERRED).** Smallest unblock: (1) Architect answers AQ-CACHE-01 and AQ-CACHE-05 (the key contract), then AQ-CACHE-02; (2) Product Owner D10-01 and D10-05 decisions through their recorded approval phrases (I do not supply them); (3) choose the store (ADR-0001 stays PROPOSED; its own in-memory-first path may be used for an unproven slice per CLAUDE.md summary of ADR-0001). Evidence note: cache economics on provider-native caches remain unmeasured (CCH-AUD-08/-14 BLOCKED).

**12 dimensions.**

| Dimension | Status | One-line evidence |
|---|---|---|
| Product outcome | COMPLETE | OBJ-005/OBJ-007, `architecture.md` §2/§16. |
| Requirements | COMPLETE | SEC-002/003/004/007, OBJ-014 mapped (ES 2570, 2588). |
| Architecture | PARTIAL | T1.6 identity unresolved (AQ-CACHE-01). |
| Interfaces | PARTIAL | INTF-012 exists; serve-time caller, residency field, `DataSurface` coverage unresolved (AQ-CACHE-02/03/04). |
| Security/governance | PARTIAL | Key/authorization contract open (AQ-CACHE-05); tenant namespace form is PO D10-01. |
| Behavior (scenarios/ECs) | PARTIAL | 97 reviewed; 20 AMBIGUOUS + 1 MISSING in that set (INFERRED, pre-correction). |
| Evaluation | PARTIAL | `cache-strategy.md` economics are PROPOSED DEFAULT; provider cache evidence blocked (rows 12, 15). |
| Dependencies | PARTIAL | ADR-0001 PROPOSED, D10-01 open, CAP-E state stamps unbuilt. |
| Decisions | MISSING | 10 PO rows + AQ-CACHE-01..05 unanswered; none recorded as answered. |
| Implementation footprint | MISSING | No cache code in `src/main`. |
| Operational readiness | NOT_APPLICABLE | Nothing exists to operate; no cache store selected. |
| Verification plan | PARTIAL | Cache EC/SCN testing requirements exist; no test classes or fixtures. |

**Classification: BLOCKED BY PRODUCT OWNER DECISION** (tenant/organization scope in keys D10-01, permission-aware keys D10-05, deletion surface D10-06, lifecycle semantics D10-07 — ten rows with owner "Product Owner"), **with a co-equal Architect dependency** (AQ-CACHE-01, -02 rows 103/104). Unresolved mandatory tenant/authorization contract blocks the affected scope. Not averaged; "cache" is a candidate only after those decisions, not a ready slice. (The S4-34 instruction notes cache must not be chosen for review volume alone.)

---

## CAP-D — Inference/model selection, routing, cascade, fallback and provider abstraction

**Canonical name and source refs.** T0.1 Model Router (`architecture.md` §10.1 line 635; PS §6.1), Model Cascade/Escalation (PS §6.23), T0.3 Reasoning Budget Controller (§10.3 line 697), Provider/Model Optimization Profiles (§25 line 2307), Layer 3 / P5 (§26 line 2336), `provider-matrix.md` (PROV-NNN, six-state Provider Accessibility Model, FTR tiers), `inference-optimization.md` INFOPT-001..011 (P5; detection/routing/negotiation/measurement only), Fallback model (§30 line 2503). Techniques `TECH-013`, `TECH-014`, `TECH-015`. Provider interfaces `interfaces.md` §7 LLMProvider (INTF-013), §8 ModelProfile (INTF-014/015), §9 Routing (INTF-016), §22 Fallback (INTF-041).

**User problem/outcome.** SOURCE-STATED: route to the cheapest capable model, cascade/escalate, remain provider-neutral and multi-provider (OBJ-008, OBJ-013, OBJ-005). P2 tier (`architecture.md` §36). Provider neutrality is a structural rule (CLAUDE.md rule 1).

**Governing IDs.** OBJ-005, OBJ-008, OBJ-009, OBJ-013, OBJ-027 (spend governance), OBJ-030 (FTR tiers), NFR-005, NFR-009/010 (ES 2604: §8.2, §8.1), NFR-011; SEC-010 (provider profiles, ES 2588); SEC-011..016 (SGE etc.) where spend/limits apply (INFERRED fit).

**Architecture components.** T0.1, T0.3, Cascade, Provider adapters (`providers/adapters/`), Feasibility Tier Registry (FTR), Spend Governance Engine (SGE), Capability/Availability Resolver (CAR), `architecture.md` §47.

**Interfaces/types.** INTF-013/014/015/016/041; `ExecutionPort` is a **local, minimal single-attempt port, not `LLMProvider`** (CLAUDE.md `REM-P0.5.C-01`), a subset of `interfaces.md` §7.2. `FallbackAction` canonical per ADR-0007 (§22.1). `ModelProfile`/`ModelRoutingRequest` have no Java.

**Security/tenant boundaries.** Provider calls carry `tenant_id` (the port rejects blank tenant: `MissingTenantIdException` in `providers/adapters`). Governance decisions independent of cost signals (CLAUDE.md "Central invariant"; WITHIN_BUDGET never implies authorized). Residency is a provider/model profile property chosen at routing (AQ-CACHE-03 evidence; `SCN-TEN-004`, `SCN-CMP-062`). Credentials/provider selection are not source-defined for production (ADR-0005 PROPOSED; `SOURCE-GAP-SECURITY-*` credential lifecycle row 31/D10-03).

**Scenario/edge-case coverage (INFERRED).** Keyword set matched 73 (30 EC, 43 SCN): NO_DEFECT 33, CONSISTENT 8, DEFECT_FIXABLE 16, AMBIGUOUS 8, MISSING 7, SOURCE_CONFLICT 1. Exceptions: EC-011, -038, -039, -062, -124, -132, -189; SCN-BUD-002/-004, SCN-MODEL-003 (**SOURCE_CONFLICT with PS §51.5 name; PS controls by precedence but replacement behaviour is not decided; Architect queue Q23**, S4-33 §4), SCN-LAT-003, SCN-CMP-031/-032/-044/-058/-088. Domains: SCN-MODEL 4, SCN-PROV 3.

**Quality dimensions.** QG-001/QG-002 for cascade acceptance, QG-009 latency, QG-010 cost; verifier calibration (VCL/OBJ-028). Quality-aware cascade/routing thresholds are PROPOSED DEFAULT (INFERRED).

**Dependencies.** CAP-A (complexity/intent), CAP-B (budgets), CAP-C (provider-native cache accounting), Capability 1 ledger, Request A (currency of policy caps) and Request B (tokenizer), D-34 pricing freshness rules (30-day maximum age, plan v1.1.48), ADR-0005.

**Related register/AQ/ADR/PO.** Rows 20 `XG-03` PARTIAL, 21 `SOURCE-GAP-PROVMTX-01` PO, 22 `PROVMTX-02/-03/-04` BLOCKED (research), 23 `D-34 follow-ups` BLOCKED, 24 `E1-002B/E1-003B residual READ x1` BLOCKED, 25 `Vertex AI/Azure/AWS Bedrock` BLOCKED (research + human scope), 26 `OpenAI mapping/cached-input/failure billing` BLOCKED, 65 `F6-1..3, F7-3, F7-4, AUDIT-NINE-SIX` PARTIAL, 73 `RES-NATIVE-APPLICABILITY` PO, 62 (Requests A/B) PARTIAL; D10-13; `SOURCE-GAP-EXECPLAN-12`, `-15` OPEN (non-blocking P0.2.B; block a live producer). ADR-0005 PROPOSED (CLAUDE.md: approving `REM-P0.5.C-01` does not ratify it). S4-30 provider-matrix ledger (864-line matrix reviewed; no external verification performed; roster named three providers, Gemini Developer API added).

**Implementation footprint (read from tree).**
- `providers/adapters/`: `ExecutionPort`, `ExecutionRequest`, `ExecutionResult`, `ExecutionUsage`, `ExecutionFailureException` (sealed), `ExecutionProviderException`, `ExecutionTimeoutException`, `MissingTenantIdException`, `ProviderFactory`, `ProviderSelectionException`.
- `providers/adapters/anthropic/`: `AnthropicConfig`, `AnthropicMessagesExecutionPort`, `AnthropicProviderFactory`, `HttpTransport`, `JdkHttpTransport`. Plan: unregistered/operator-directed hardening (`REM-P0.6.C-03` pre-live hardening: offline tests only, no live call, no key) and `REM-P0.6.C-06` (reasoning-usage fidelity) approved as a unit; `REM-P0.6.C-05` (CLI) HUMAN APPROVAL PENDING with D-37/D-39 recorded and D-38/D-40 open. ADR-0005 not ratified.
- `providers/profiles/`: `ModelPricing`, `PricingDefinition`, `PricingResolution`, `PricingSource`, `ConfiguredPricingSource`, `CurrencyConversion`, `ConversionResolution`, `ModelTokenizer`, `TokenizerSource(s)`, `TokenMeasurement`, `TokenBoundClass`, `ProviderBoundInput`, `AssemblyPhase`.
- `policy/context_policy/`: `PreExecutionBudgetGate`, `PreExecutionCostEstimator`, `CostReconciler` (post-execution reconciliation), `ProviderBoundInputs`.
- `application/`: `CentralExecutionLayer`, `ControlPlaneConfiguration`, `EaiocApplication`, `EaiocCli` + `CliConfiguration`, `CliReport`.
- Tests (existence only): `AnthropicAdapterContractTest`, `ExecutionPortContractTest`, `ScriptedPortContractTest`, `ProviderSelectionTest`, `ExecutionFailureTest`, `AnthropicMessagesExecutionPortTest`, `AnthropicFailureClassificationTest`, `AnthropicServedModelObservationTest`, `JdkHttpTransportEvidenceTest`, `ProviderIndependenceBoundaryTest`, `ProviderFailureAdmissionTest`, `RealProviderAdapterIntegrationTest`, `PreExecutionBudgetGateTest`, `CostReconcilerTest`. I did not verify whether `RealProviderAdapterIntegrationTest` or `RealProviderDemo` perform live calls (plan says no live provider call was authorized for the hardening unit; any real-call evidence is separate and **NOT_VERIFIED here**).
- Not present: model router, `ModelProfile`/registry, cascade/escalation, reasoning-budget controller, fallback executor (`FallbackAction` use), SGE, FTR, CAR; no second provider adapter (ADR-0005's own acceptance prerequisite is a prototype for at least two providers spanning two integration modes, line 136).

**Missing evidence and exact next action (INFERRED).** For provider abstraction only: Product Owner decisions on Request A and B (currency semantics; tokenizer) and D10-13 roster/scope; the Architect to approve whether `ExecutionPort` is the long-term shape vs. INTF-013 (ADR-0005). Routing/cascade need `ModelProfile` + routing contracts translated into a design/contract package after CAP-A complexity input exists and provider facts (rows 22-26) are verified or explicitly waived by the PO.

**12 dimensions.**

| Dimension | Status | One-line evidence |
|---|---|---|
| Product outcome | COMPLETE | OBJ-008/OBJ-013; P2 tier stated. |
| Requirements | COMPLETE | OBJ-008/013, SEC-010, NFR-009/010 mapped (ES 2564, 2569, 2588, 2604). |
| Architecture | COMPLETE | `architecture.md` §10/§19/§25/§26; ADR-0007 resolves `FallbackAction`. |
| Interfaces | PARTIAL | INTF-013..016 defined; the implemented `ExecutionPort` is a subset; `PolicyOverride` undefined (`-33`). |
| Security/governance | PARTIAL | Credential/provider-selection policy undefined (D10-03 PO; ADR-0005 PROPOSED); no SGE code. |
| Behavior (scenarios/ECs) | PARTIAL | 7 MISSING + 8 AMBIGUOUS + SCN-MODEL-003 CONFLICT in 73 matches (INFERRED). |
| Evaluation | PARTIAL | Routing/cascade evaluation methods in `eval.md`/`quality-gates.md` but no local measurement; provider pricing rows blocked. |
| Dependencies | PARTIAL | Requests A/B, ADR-0005, provider evidence rows 22-26 unresolved. |
| Decisions | PARTIAL | Q1-Q13 technical decisions approved earlier; Requests A/B, D10-13, D-38/D-40 open. |
| Implementation footprint | PARTIAL | Port + one adapter + pricing/budget gate exist; no routing/cascade/profile registry. |
| Operational readiness | PARTIAL | Production defaults block every request with a cost cap or input limit (Request A/B); no credentials flow approved. |
| Verification plan | PARTIAL | Contract tests exist for port/adapter; no multi-provider or live-evidence plan accepted. |

**Classification: BLOCKED BY PRODUCT OWNER DECISION** for routing, cascade and any production provider use (Requests A/B, D10-13 roster, provider-evidence rows). Existing `ExecutionPort`/Anthropic adapter sub-scope is **READY WITH EXPLICIT LIMITS** only as an already-built, offline-verified, single-provider port (not production-ready, no live evidence). Both stated; not averaged.

---

## CAP-E — Agent execution, orchestration, sub-agents and workflow state

**Canonical name and source refs.** Layer 1 Agent/Workflow Optimization (`architecture.md` §7), Agent Loop and Multi-Agent Economics §18 (line 1665), T3.1 Agent Stop Controller (§13.1 line 1143), Dynamic Execution Architecture §46 (line 3178: ESM, CVM, WVM, CPM, RE, CIG, CEC, PRV, DPE, CAR, SRP, SPM, RCO), §47 (XEC, SPC, HAG), `agent-optimization.md` (AL-001..006, AR-001..004, seven agent-loop DA modules), `optimization-catalog.md` (DA-001..025; `TECH-016` early exit, `TECH-020` soft reset), `implementation-plan.md` dispositions. PS §6.20, §51 (dynamic execution), §52 (governance); ES §12, §41, §42.

**User problem/outcome.** SOURCE-STATED: stop agentic workflows early and economically (OBJ-010), reduce redundant propagation (OBJ-004), preserve execution truth over time (OBJ-015..022, OBJ-031), bound multi-agent contention (OBJ-032), human approval for consequential actions (OBJ-033, HAG), anti-scope: does not own agent planning/side effects (OBJ-024, OBJ-035).

**Governing IDs.** OBJ-004, OBJ-010, OBJ-015..022, OBJ-023..025, OBJ-030..033, OBJ-035; NFR-009, NFR-010, NFR-014; AC-039..053 (hardening); SEC-011..016 (INFERRED fit).

**Architecture components.** T3.1, ESM, CVM, WVM, CPM, RE, CIG, CEC, PRV, DPE, CAR, SRP, SPM, RCO, XEC, SPC, HAG, SGE (§46/§47), AL/AR/DA modules.

**Interfaces/types.** INTF-020 AgentRegistration, INTF-021 AgentTaskSubmission/Report, INTF-022 AgentEarlyExitEvaluator, INTF-023 SubAgentSpawnRequest/Handoff (`SubAgentContextHandoff`; full-history replay prohibited, `conventions.md` §12.4), INTF-024/025 developer-agent, INTF-050..062 (§42 dynamic execution), INTF-063..071 (§43 hardening), `ExecutionStateRecord` lifecycle (rows 96, 100 RESOLVED).

**Security/tenant boundaries.** Execution truth and authorization are authoritative (OBJ-031); PRV revalidation; platform-wide revocation/quarantine scope is **D10-04 / row 75 `INTF43-GOV-SCOPE` PO**; `SOURCE-GAP-EXECPLAN-49` (platform audit capability specified, not designed) Open; durable audit write failure fail-closed exception (EC-198). Sub-agent handoff must be compressed, never replay.

**Scenario/edge-case coverage (INFERRED).** Keyword set matched 107 (40 EC, 67 SCN): NO_DEFECT 35, CONSISTENT 12, DEFECT_FIXABLE 33, AMBIGUOUS 9, MISSING 15, SOURCE_CONFLICT 2, DUPLICATE 1. Exceptions: EC-051, -062, -081, -088, -120, -134, -135 (**SOURCE_CONFLICT, still unresolved**), -140 (reclassified clean, row 101 resolved); SCN-AGENT-002/-004/-005, SCN-WF-001/-003, SCN-WAIT-001, SCN-CONC-002, SCN-CMP-005 (**SOURCE_CONFLICT**), -020, -021, -028, -036, -038, -044, -082; the S4-33 unresolved conflicts include also EC-203/SCN-CMP-073 (policy replacement mid-execution; PS §51.8 forbids, replacement behaviour Architect-owned) and SCN-REC-003. Domain counts: SCN-AGENT 9, SCN-WF 4, SCN-STATE 5, SCN-SUPER 3, SCN-REC 4, SCN-CONC 5, SCN-WAIT 2. SCN-CONC validate correctness only, not throughput (`SCALING.md`).

**Quality dimensions.** QG-002 task completion (early exit must not end an unfinished task), QG-007 safety, QG-009 latency, QG-010 cost; `eval.md` EL-001..005 for experimentation.

**Dependencies.** ADR-0002 (execution-truth/versioned-state store, `PROPOSED`), ADR-0006 (XEC coordination, `PROPOSED`; its ADR-0002 open question is stated only in ADR-0006, `SOURCE-GAP-IRG-01`), CAP-B context versions, CAP-F tool results, CAP-D model calls.

**Related register/AQ/ADR/PO.** Rows 75 PO, 77 `OBS-TSC-EVENTS` BLOCKED (by `-49`), 86 `ARCH46-CEC-ADMISSION`, 88 `ARCH46-FAILSAFE-ROWS`, 90, 92 RESOLVED (Architect), 94 `AGENTOPT-AR004-VCL` RESOLVED, 97 `AGENTOPT-DA-CONTRACTS` RESOLVED, 99-102 RESOLVED (RCO compound, ESM lifecycle, WVM order, ESM timeout; rows 101-102 derived Architect decisions the PO may override), 49 `ARCH-AUD-07` BLOCKED (implementation), 32 `SOURCE-GAP-ARCH-02` BLOCKED (implementation + test evidence), rows 105-107.

**Implementation footprint.** **None** in `src/main` for agent loop, ESM/CVM/WVM, CPM, RE, XEC, HAG or sub-agent code. The only related items are the stateless `CentralExecutionLayer` (single-request execution + ledger) and its resubmission handling, with plan-recorded limits (duplicate admission best-effort and not atomic; a failed first execution permanently consumes its request id; no durable audit sink). Tests: `ConcurrentResubmissionTest`, `CentralExecutionLayerTest`, `P0JourneyTest`. Design-only otherwise.

**Missing evidence and exact next action (INFERRED).** There is no minimum-slice basis yet: durable state (ADR-0002) is unaccepted and in-process-only state would not give resumable/reconcilable execution truth. Next action: Architect decides the minimum viable state model (in-memory-first?) and answers SCN-WF/AGENT MISSING items before any contract package. SOURCE_CONFLICTs EC-135, SCN-CMP-005, EC-203/SCN-CMP-073 need Architect rulings first.

**12 dimensions.**

| Dimension | Status | One-line evidence |
|---|---|---|
| Product outcome | COMPLETE | OBJ-010, OBJ-015..022, OBJ-031 define outcome. |
| Requirements | COMPLETE | OBJ/SEC/NFR/AC-039..053 mapped (ES 2566, §41/§42). |
| Architecture | COMPLETE | `architecture.md` §18, §46, §47; rows 86-102 RESOLVED. |
| Interfaces | PARTIAL | INTF-020..025, 050..062 defined; `ExecutionStateRecord`, EC representation resolved; unowned `-46..-53`. |
| Security/governance | PARTIAL | D10-04 PO open; `-49` platform audit not designed; HAG/PRV not in code. |
| Behavior (scenarios/ECs) | PARTIAL | 15 MISSING + 9 AMBIGUOUS + 2 CONFLICT of 107 matches (INFERRED); EC-135, SCN-CMP-005 unresolved. |
| Evaluation | PARTIAL | `eval.md` and AL/AR algorithms exist; no local baseline (OBJ-012). |
| Dependencies | PARTIAL | ADR-0002/0006 PROPOSED; SOURCE-GAP-IRG-01 inconsistency in the ADR index. |
| Decisions | PARTIAL | Architect decisions recorded for ESM/WVM/RCO; D10-04 and conflict rulings open. |
| Implementation footprint | MISSING | No agent/state/orchestration code. |
| Operational readiness | NOT_APPLICABLE | Nothing exists to operate. |
| Verification plan | PARTIAL | EC/SCN testing requirements exist; no harness; SCN-CONC proves correctness only. |

**Classification: BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY** (unaccepted state-store ADR, unresolved source conflicts, undesigned platform audit). D10-04 is a PO item that additionally blocks revocation/quarantine scope.

---

## CAP-F — Tool/MCP execution and tool-result handling

**Canonical name and source refs.** T3.2 Tool Output Filter/Compressor (`architecture.md` §13.2 line 1167; PS §6.21; ES §7.21), T3.3 Tool Result Cache (§13.3; see CAP-C), Tool Execution Optimization §17 (line 1585; TE-001..007, TE-006 retains auth/audit fields), MCP/Tool Ecosystem Interface (§14, INTF-026), Tool interfaces §10 (INTF-017 ToolDefinition, INTF-018 ToolRegistry, INTF-019 ToolExecutor), Tool/MCP Trust Gate TMG (GSP-003, `security.md` line 95). Techniques `TECH-011` tool output filtering, `TECH-012` tool-result caching.

**User problem/outcome.** SOURCE-STATED: reduce tool calls and tool-output tokens (OBJ-006), reuse tool results (OBJ-007), keep tool/MCP trust independent of ROI (OBJ-034, TMG; `CLAUDE.md` second amendment invariant).

**Governing IDs.** OBJ-006, OBJ-007, OBJ-034, OBJ-033 (HAG for consequential actions); SEC-006 (retain auth/audit fields, ES 2588), SEC-007; SEC-011..016 (INFERRED); EC-034 (tool-result cache key + check), EC-097, EC-189 (INFERRED relevance).

**Architecture components.** T3.2, T3.3, TMG, HAG, CIS (screens tool outputs before optimization admits them), TE-001..007.

**Interfaces/types.** INTF-017/018/019/026. `ToolDiscoveryRequest`/`ToolInvocationRequest` require the **undefined** `AuthorizationContext` (`SOURCE-GAP-EXECPLAN-43`, plan line 3915; "missing-design gap", no conceptual elaboration exists). `ToolFilter` type is undefined for the filter policy (row 74 `ARCH38-TOOLFILTER-TYPE`, PO). `interfaces.md` §26 idempotency/retry/cancel governs side effects.

**Security/tenant boundaries.** TMG: identity, schema-staleness, authorization independent of ROI; fail-closed security. For the P1 wave, HDR-7 narrows `TECH-009`/`TECH-011` to accept explicit pre-established authorization/security evidence **with a mandatory fail-closed condition** (absence ≠ authorized; invalid/ambiguous fails closed; never a no-op; tenant isolation preserved; no caller boolean trusted merely for existing; the unit contract must state what counts as acceptable evidence, without inventing an authentication system). `SecurityContext`/`AuthorizationContext` full models explicitly NOT defined. D10-03: the TMG/CIS policy defaults (`revalidation_interval_s` default, ambiguous-transformation re-screen) are PO items (rows 33 `SEC-AUD-01`, 34 `SEC-AUD-02`, 36 `SEC-AUD-06/-07` all PO; row 31 `SOURCE-GAP-SECURITY-02..05` OPEN; row 30 `SOURCE-GAP-SECURITY-01` BLOCKED implementation+test).

**Scenario/edge-case coverage (INFERRED).** Keyword set matched 27 (7 EC, 20 SCN): NO_DEFECT 11, CONSISTENT 5, DEFECT_FIXABLE 6, MISSING 5. Exceptions: EC-097, SCN-TOOL-002, SCN-AGENT-004, SCN-CMP-020, SCN-CMP-065; SCN-TOOL 6 entries (3 DEFECT_FIXABLE, 1 MISSING, 2 NO_DEFECT). Set is small because titles rarely contain "tool"; keyword undercounts (INFERRED), and CAP-C's S4-28 set includes tool-result cache entries (EC-034). SCN-IDEM 3 entries apply to side-effecting tool retries (INFERRED). EC-032 (row 74 class) is MISSING per S4-32 §2.

**Quality dimensions.** QG-005 schema compliance, QG-007 safety, QG-003 retrieval-like fidelity for filtered tool output (INFERRED), QG-001; mandatory per-optimization quality checkpoint.

**Dependencies.** CAP-C (T3.3), CAP-E (agent loop invokes tools; HAG approval), security (CIS/TMG), CAP-B (filtered output re-enters context), tenant scope and `AuthorizationContext`.

**Related register/AQ/ADR/PO.** Rows 74 PO, 33/34/36 PO, 31 OPEN, 30 BLOCKED, 75 PO; D10-03, D10-08; `SOURCE-GAP-EXECPLAN-43` (HDR-7), `-33`; ADR none specific (HAG/TMG not ADR-gated; `BLOCKED BY ADR = 0` in the traceability doc).

**Implementation footprint.** **None.** No `ToolExecutor`, `ToolRegistry`, MCP adapter, TMG, CIS, HAG, output filter or tool-result handling in `src/main`. Design-only.

**Missing evidence and exact next action (INFERRED).** Define "acceptable pre-established evidence" and the `AuthorizationContext` design (Architect) and obtain the PO decisions D10-03 (TMG/CIS defaults) and row 74/D10-08 (ToolFilter type). A narrow tool-output-filter slice (TECH-011 only, no execution, no cache) is the least-coupled subset but still needs the evidence contract and the quality-validation rule; I did not verify that it is bounded enough to select.

**12 dimensions.**

| Dimension | Status | One-line evidence |
|---|---|---|
| Product outcome | COMPLETE | OBJ-006/007/034 define outcomes. |
| Requirements | COMPLETE | OBJ-006/007, SEC-006/007 mapped (ES 2562-2563, 2588). |
| Architecture | COMPLETE | `architecture.md` §13.2/§13.3/§17; `security.md` TMG GSP-003. |
| Interfaces | PARTIAL | INTF-017..019/026 defined; `AuthorizationContext` undefined (`-43`); `ToolFilter` undefined (row 74). |
| Security/governance | MISSING | TMG/CIS defaults are PO items; evidence contract undefined; implementation/test evidence rows 30/32 BLOCKED. |
| Behavior (scenarios/ECs) | PARTIAL | 5 MISSING of 27 keyword matches (INFERRED; set undercounts). |
| Evaluation | PARTIAL | Compression-contract tests (QO-001) described in `quality-gates.md`; no local data. |
| Dependencies | PARTIAL | CAP-C, CAP-E, TMG, tenant scope all unbuilt. |
| Decisions | PARTIAL | HDR-7 condition recorded; D10-03 and row 74 open. |
| Implementation footprint | MISSING | No tool/MCP code. |
| Operational readiness | NOT_APPLICABLE | Nothing exists to operate. |
| Verification plan | PARTIAL | EC/SCN testing text only; no harness. |

**Classification: BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY** (`AuthorizationContext` design missing, TMG evidence contract undefined; an unresolved authorization contract blocks the affected scope). Product Owner items (D10-03, row 74) additionally open.

---

## Summary table

| Cap | Classification | Primary blockers (IDs) |
|---|---|---|
| CAP-A | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | `SOURCE-GAP-EXECPLAN-41/-42` (no T1.2/T1.3 contract), §49 owner, 12 MISSING entries (EC-002, -007, -018, ...) |
| CAP-B | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY (selection/pruning/compression/summarization/budgeting); READY WITH EXPLICIT LIMITS for the already-built Sanitizer/Prompt Assembler/output budget | `SOURCE-GAP-EXECPLAN-45/-46..-53`, DC-5, N-5, row 105, `EXE-P1.1.A` unapproved |
| CAP-C | BLOCKED BY PRODUCT OWNER DECISION (with Architect co-dependency) | D10-01, D10-05, D10-06, D10-07 (10 PO rows), AQ-CACHE-01..05, rows 103/104, ADR-0001 PROPOSED |
| CAP-D | BLOCKED BY PRODUCT OWNER DECISION for routing/cascade/production use; READY WITH EXPLICIT LIMITS for the offline single-provider port | Requests A/B, D10-13, rows 21-26, SCN-MODEL-003 vs PS §51.5, ADR-0005 PROPOSED |
| CAP-E | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | ADR-0002/0006 PROPOSED, EC-135, SCN-CMP-005, EC-203/SCN-CMP-073 conflicts, `-49`, D10-04 |
| CAP-F | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | `SOURCE-GAP-EXECPLAN-43` (`AuthorizationContext`), D10-03, row 74, rows 30-36 |

No capability is classified READY FOR DESIGN-TO-IMPLEMENTATION HANDOFF. None was left NOT ASSESSED.


---

# Part 2 — CAP-G to CAP-L (analyst output, verbatim)

# EAIOC S4-34 capability readiness, part 2 (CAP-G to CAP-L) and first-slice candidates

Method: read-only. Live sources read at HEAD `3314a5e`: Engineering Spec (§40 coverage lists), `docs/architecture.md` (§15.6, §46, §47, §49), `docs/interfaces.md` (§16, §36 index lines 3566-3618, §42-44), `docs/quality-gates.md` (§5 line 151, QG-005 line 227, VCL §10 line 676), `docs/adr/*`, `docs/execution-plan.md` (header and gap table), `CLAUDE.md` status text, the register Section S snapshot (rows 1-107), the architect-question register, the decision packet, the S4-33 requirement matrix and S4-31/32/33 ledgers (per-ID classes recomputed from `EAIOC-scenario-edge-case-review-events-S4-33.jsonl`), and `control_plane/src/{main,test}` by file listing, greps and spot reads of `CentralExecutionLayer`, `ExecutionOutcome`, `DuplicateBlockQualityGate` and `ControlPlaneRequest`. Nothing was run, built or tested. Test counts quoted below are taken from `CLAUDE.md` or the plan and are NOT re-verified.

Labels: SOURCE-STATED = quoted/located in a frozen or governance document; DERIVED = a documented later edit or computation; INFERRED = my reading, unverified.

Rule applied throughout: a class existing is not proof of working behaviour. "Implemented" means code present; "tested" means test files present (not executed by me); "integrated" means called from the composition root.

---

## 0. Cross-cutting facts that every record depends on

0.1 Control-plane footprint (file counts, DERIVED from a listing of `control_plane/src`):
- main: `accounting/{ledger 6, measurement 8, producer 11}`, `application` (10 classes: `CentralExecutionLayer`, `ControlPlaneConfiguration`, `EaiocApplication`, `EaiocCli`, `CliConfiguration`, `CliReport`, `ExecutionCommand`, `ExecutionOutcome`, `AssemblyOverhead`), `benchmarking` 3, `core/{errors 3, interfaces 1 (package-info only), schemas 17}`, `evaluation` 3, `output_controls` 5, `pipeline/t1_context/sanitizer` 6, `policy/context_policy` 13, `prompt_assembler` 6, `providers/{adapters 15 incl. anthropic/, profiles 17}`.
- Packages that do NOT exist in `src/main`: anything for ESM/CVM/WVM/CPM/RE/CIG/CEC/PRV/DPE/CAR/SRP/SPM/RCO, SGE/DGE/TMG/HAG/CIS/FTR/XEC/SPC/VCL, memory (`MemoryStore`), a quality-gate framework, a telemetry sink, an authentication/authorization layer. A grep for `ExecutionStateManager|MemoryStore|RecoveryCoordinator|CheckpointManager|Supersession|CrossExecution|HumanApproval|SpendGovernance|DataGovernance|ToolTrust|ContentIntegrity|SecurityContext|AuthorizationContext|VerifierCalibration|QualityGate|ContextVersion` over `src/main` returns only `CostLedgerEntry`, `ExecutionMeasurementRecord`, `CentralExecutionLayer`, `ControlPlaneConfiguration`, `ExecutionOutcome`, `BaselineRunner`, `CostReconciler/Reconciliation`, `PolicyBudgetEnforcer`, `DuplicateBlockEliminator/QualityGate`, `PromptAssembler`; each of those matches is a word hit on cost "reconcile" or the local `DuplicateBlockQualityGate`, not an implementation of the named §46/§47 components (INFERRED from file names and spot reads).
- `CLAUDE.md` status text is stale relative to the tree. The tree also contains: a real Anthropic adapter (`providers/adapters/anthropic/*`, commits `6f534cd`, `abe7331`, `83b6c44`, `1a7a525`, `54e6251`), provider-outcome classification and safe resubmission (`b600470`, `166517b`), in-process atomic request admission (`425e894`, `c9e86e7`), a provider-independence boundary test (`a97d9a1`), a reusable adapter contract suite (`d1f7b00`), a CLI (`EaiocCli`, `REM-P0.6.C-05`, `bb9832c`, `b2809d5`, `a573c54`) and an interim TECH-004 duplicate-block eliminator with a structural gate (`17bb05f`, `eda6c3c`, `a535ffe`). The plan records TECH-004 as "interim, non-canonical, research-maturity, default-OFF, user-input-only ... NOT retroactive authorization; NOT the canonical T1.10/INTF-007 implementation" (`docs/execution-plan.md` line 4847, SOURCE-STATED). `grep` finds no plan row for the real-provider commits (`6f534cd` etc.): their plan registration/approval state is NOT_VERIFIED by me; the cumulative report says "Anthropic adapter implemented and offline-tested (C-06); live evidence only docs/evidence/live-provider/C-04B... (reported)" (report line 175) and register row 27 (AUD-05) records only a provenance limitation.
- Approval states (SOURCE-STATED, CLAUDE.md + plan): Gates P0.1-P0.6 human-approved; `REM-P0.4.B-01`, `-P0.1.B-03`, `-P0.5.C-01`, `-P0.1.B-04`, `-P0.6.C-01`, `-P0.6.C-02`, `-P0.6.C-06` human-approved (approval of a unit approves only it); `REM-P0.6.C-05` (CLI) approval PENDING per register row 59 (Product Owner). `SOURCE-GAP-EXECPLAN-40` (no production composition root) NOT closed although the root exists (closure needs independent verification plus human approval, plan §18.14.9 DoD (3)).
- Open Product Owner/Architect decision containers: register rows 105-107 (OPEN, Architect), AQ-CACHE-01/02 (rows 103/104), decision packet D10-01..D10-14 and D11-01 (all "AWAITING PRODUCT OWNER REVIEW - NOT APPROVED"), Requests A (currency of `max_cost_per_request`) and B (no approved production tokenizer), ADR-0001..0006 `PROPOSED`, ADR-0007 `ACCEPTED`.
- Catalogue assurance (S4-33 ledger section 2): 495 IDs (222 EC + 273 SCN); 364 two independent reads, 73 one read plus exception revalidation, 58 first-pass only. "Full-entry independent verification of all 495 is not established" (ledger section 2). Per-ID classes below are the latest recorded review-event class from the S4-33 events file, recomputed by me; DEFECT_FIXABLE rows were corrected in S4-31..S4-33 where a correction commit exists, so they are NOT live defects (DERIVED, by reading the ledger text).

---

## CAP-G Memory, retrieval and state consistency

**Name and source refs.** Hierarchical Memory CL-006 (`architecture.md` §15.6 line 1468); Execution Truth Plane: ESM, CVM, WVM (`architecture.md` §46.2, §46.3 state machine line 3458), Memory Authority extension (§47.3.1 line 3690; `interfaces.md` §43.13 line 5083); `MemoryStore`/`MemoryEntry` INTF-028 (`interfaces.md` §16 line 1975); INTF-050 ESM, -051 CVM, -052 WVM (`interfaces.md` lines 3596-3598); tenant/org identity for memory (`architecture.md` §49.5 line 4110).

**Outcome.** SOURCE-STATED (Spec §41, OBJ-015/031 lines 2963, 230): "a request is a versioned, resumable, reconcilable lifecycle, not a single atomic transaction" (quoted in `docs/adr/0002-execution-truth-state-store.md` line 20 as a summary of §46). DERIVED user outcome: an agent or workflow does not act on stale or conflicting state, and memory never leaks across tenants.

**Governing IDs.** OBJ-015, OBJ-017, OBJ-018, OBJ-019, OBJ-021, OBJ-031, OBJ-032; SEC-002/003/013 (memory is a deletion surface via `DataSurface.MEMORY`); NFR-004, NFR-007; AC-047, AC-049, AC-053; AC-014.

**Components.** ESM, CVM, WVM, CL-006, Memory Authority (ESM extension), XEC (touches memory, `architecture.md` line 3585).

**Interfaces/types.** INTF-028, -050, -051, -052 (6/6/7 schemas), §43.13; `MemoryEntry`/`MemoryRetrievalRequest` carry `organization_id` since `interfaces.md` v1.4.0 (G3). No Java type exists for any of them.

**Security/tenant boundaries.** Tenant plus organization on memory entries (`architecture.md` §49.5); legacy memory without `organization_id` "must never enter the Context Engine" (CLAUDE.md, `SOURCE-GAP-EXECPLAN-48`: migration not implemented). `SOURCE-GAP-EXECPLAN-47`: concrete owners of item creation not established. `SOURCE-GAP-EXECPLAN-50`: `ExecutionHandle` carries `tenant_id` only, nonconformant for organization. Product Owner D11-01: explicit scope for the other `MemoryStore` operations and TS-3's operation list (decision packet line 167; OPEN).

**Scenario/edge coverage (ledger).** Domains N (Memory, 5 SCN), U (State, 5 SCN), plus EC-080..EC-140 (first hardening). Non-clean (S4-33 events file): `SCN-MEM-001` MISSING_SOURCE_CONTRACT (owner Architect; "fits row 107"), `SCN-MEM-003` AMBIGUOUS (corrected in S4-33 `fcce024` with a fix-forward; a residual defect was found and re-fixed), `SCN-MEM-002` and `SCN-STATE-003` DEFECT_FIXABLE (corrected). Related exceptions: `EC-158` AMBIGUOUS (row-107 class, NONE existing coverage), `EC-124` MISSING (row 107), `EC-135` SOURCE_CONFLICT vs `interfaces.md` §42.5 "all six checks must pass" (row 106), `SCN-CMP-005` conflict, `SCN-REC-003` conflict, `SCN-WAIT-001` AMBIGUOUS, `SCN-STATE-004/005` clean. Row 105 `CAT-POLICYCHANGE-SCOPE` (policy change timing, PS §51.8) is OPEN (Architect).

**Quality dimensions.** None own a QG row; NFR-001 correctness and OBJ-031 "authorization state ... as authoritative" apply (DERIVED).

**Dependencies.** ADR-0002 (state store) `PROPOSED`, no interim path stated beyond in-memory first (ADR index); ADR-0006 (XEC mechanism) `PROPOSED`; CAP-I tenant-scope contract (`SOURCE-GAP-EXECPLAN-46/53`); CAP-K for RE/RCO; no CAP-L hook for state.

**Register/decision rows.** 72 `ARCH38-CONFIG-HOME` (PARTIAL), 75 `INTF43-GOV-SCOPE` (PO), 100 `INTF-ESM-LIFECYCLE`, 102 `ESM-TIMEOUT-LIFECYCLE`, 96, 99 (RESOLVED, document-level), 105-107 OPEN; D11-01 (PO); `SOURCE-GAP-EXECPLAN-47/48/50`.

**Implementation footprint.** NONE for memory/ESM/CVM/WVM (no package). The only state-like code is the process-local in-flight set and accounting tombstone inside `CentralExecutionLayer` (CAP-K). Status: documented (DERIVED: docs exist, "RESOLVED" register rows are document-level), NOT implemented, NOT tested, NOT integrated.

**Missing evidence / next action.** (1) Architect: fix owner, carrier and operation list for memory scope (D11-01, `SOURCE-GAP-EXECPLAN-47/48`); (2) Architect/PO: choose interim in-memory state design vs ADR-0002 and decide rows 105-107 items that touch ESM/RE; (3) before any code: an Architect-approved `ExecutionState` minimal contract (what ESM must persist for one request) that does not exist today. Do not start CL-006.

---

## CAP-H Quality evaluation, outcome verification and quality gates

**Name and source refs.** Quality Gates `QG-001..QG-010` (`quality-gates.md` §5, line 151; QG-001 line 155 ... QG-010 line 317); Verifier Calibration Layer VCL (`quality-gates.md` §10 line 676; `architecture.md` §47.4.3; INTF-071 §43.9); `QualityValidator` INTF-029 (`interfaces.md` §17); `EvaluationFramework` INTF-030 (§18) with `BaselineEvaluationRecord`; Optimization Experimentation and Learning `EL-001..005` (`eval.md`, `architecture.md` §21).

**Outcome.** SOURCE-STATED: central objective "MINIMIZE Total Safe Inference Cost SUBJECT TO Quality, Correctness, ..." (`architecture.md` §4; CLAUDE.md); every optimization needs its own quality checkpoint before admission to the next stage (`quality-gates.md` scope text, CLAUDE.md). DERIVED outcome: a result is accepted, retried or escalated only on evidence, and savings are never claimed without a verified baseline.

**Governing IDs.** OBJ-011, OBJ-012, OBJ-028, OBJ-026; SEC-005, SEC-006; NFR-001, NFR-009, NFR-011; AC-002, AC-003, AC-015, AC-017, AC-018, AC-031, AC-033, AC-042, AC-044; `S4-33 matrix`: OBJ-012 PARTIAL (no entry tests the evidence-before-rollout gate), AC-033 COMPLETE (thin, single entry `SCN-QUAL-003`), AC-001 PARTIAL.

**Components.** Quality Validator/gates, VCL, EL-001..005, Regression Detector, baseline harness (`benchmarking/BaselineRunner`).

**Interfaces/types.** INTF-029 (5 schemas), INTF-030 (4), INTF-071 (5); `RegressionReport` undefined (`SOURCE-GAP-EVAL-01`/`-06`); `OptimizationPolicy.max_regression_delta`/`min_task_success_rate` semantics undecided (register row 85, PO). Java: `evaluation/{BaselineEvaluationRecord,RunType,MissingTenantIdException}`, `benchmarking/{BaselineRunner,NoBaselineMeasurementException,BaselineObservability}`; design notes `evaluation/EvaluationFramework.md`, `EvaluationMeasurementReconciliation.md`, `QualityValidationReadiness.md` (the last explicitly says the harness implements none of QG-001..010: only QG-009 and QG-010 are "Partial" inputs).

**Security/tenant.** `BaselineRunner` is tenant-scoped through the ledger reader and rejects blank tenant (`BaselineTenantScopingTest`, `BaselineRunnerTest` exist). QG-007 Safety is a gate dimension with no implementation.

**Scenario/edge coverage.** Domain R (QUAL, 5 SCN): `SCN-QUAL-003` MISSING_SOURCE_CONTRACT (Architect), `SCN-QUAL-005` AMBIGUOUS (corrected S4-33), `SCN-QUAL-004` ties to OBJ-028; related `EC-162..165`, `EC-211` (verifier calibration), `EC-042/052/056/063/069` (quality), `EC-071/072` (regression/benchmark). `EC-069` AMBIGUOUS (NONE existing coverage), `EC-051` MISSING (`SOURCE-GAP-EXECPLAN-39`). Compound `SCN-CMP-051/052/056/057` stand in for eval (no dedicated eval domain, `eval.md`).

**Quality dimensions.** All ten QG rows. Deterministic subset (SOURCE-STATED `quality-gates.md` QG-005 "Deterministic only"): QG-005 schema compliance, plus the data-only QG-009 latency and QG-010 cost. Probabilistic dimensions (QG-001/004/006/007/008) require VCL-calibrated verifiers (`quality-gates.md` §10) that do not exist.

**Dependencies.** CAP-J ledger (verified entry) for baseline; QG-FRESHNESS-GATE (row 78, PO: binary constraint or dimension?); `SOURCE-GAP-QUALGATE-01/02` narrowed not closed; `SOURCE-GAP-EXECPLAN-12/15` (baseline vs optimized relationship; Path A capture never produced: "live Path A measurement is NOT DEMONSTRATED", CLAUDE.md).

**Register/decision rows.** 78 (PO), 85 (PO), 98 `EVAL-ALGO-CONTRACT` (PARTIAL), 94 (RESOLVED, doc), 29 `E1/C-02 raw evidence` (RESOLVED with limitation), D10-10, D10-11.

**Implementation footprint.** IMPLEMENTED and TESTED (file presence): baseline record + runner (Gate P0.2 approved 2026-10-05, 92/92 at that time per CLAUDE.md, not re-run); `OutputController` deterministic schema+length check (Gate P0.6 approved) = the only QG-005-shaped code; `DuplicateBlockQualityGate` = structural preservation check for one interim technique (`DuplicateBlockQualityGateTest`, not a semantic-equivalence claim per its own Javadoc). NOT implemented: QG-001..010 evaluator, VCL, regression detector, `QualityValidator`. NOT integrated: baseline runner is not called by `CentralExecutionLayer` (INFERRED from the import list at lines 1-40 of that class).

**Missing evidence / next action.** PO: rows 78, 85 and D10-10/11 before any gate threshold is coded. Architect: whether the deterministic QG-005/009/010 subset may be built as a "gate result record" without VCL. Evidence: no local benchmark exists; all numerics remain `PROPOSED DEFAULT - VALIDATE LOCALLY`.

---

## CAP-I Security, authorization, tenancy, residency, audit and policy enforcement

**Name and source refs.** Governance/Safety Plane GSP-001..005: SGE, DGE, TMG, HAG, CIS (`architecture.md` §47.2 line 3593; `security.md`); Tenant Scope Contract and Trusted Identity and Tenant Scope Resolution (`architecture.md` §49 lines 4056-4141; `interfaces.md` §27.3, §27.4); `AuthenticationContext` INTF-037, `AuthorizationService` INTF-038, `TenantIsolationContext` INTF-039, `PIIClassifier` INTF-040, `PolicyEnforcer` INTF-036, `OptimizationPolicy` INTF-035, `AuditRecord` INTF-034, INTF-063..068 (`interfaces.md` lines 3580-3585, 3609-3614); `SecurityContext`/`AuthorizationContext` undefined everywhere (`SOURCE-GAP-EXECPLAN-43`, hence `PolicyEnforcer.check_tool_allowed` unrealisable, CLAUDE.md Capability 4 note).

**Outcome.** SOURCE-STATED: "Tenant isolation is absolute" and "fail-closed on security" (CLAUDE.md rules 2 and 4; `conventions.md` §13.2, §16.2); governance decisions are independent of ROI (`architecture.md` §47). DERIVED outcome: no request is admitted, cached, retrieved, routed or executed outside the caller's verified tenant/org/authorization scope, and every consequential decision is auditable.

**Governing IDs.** SEC-001..016; NFR-002, NFR-003, NFR-004, NFR-014; OBJ-023..035 (OBJ-027, -029, -033, -034 directly); AC-014, AC-039..053 (AC-043 spend limits, AC-045 sensitivity, AC-048 tool identity, AC-050 human approval, AC-051 injection screening). Matrix status: all DIRECT except none PARTIAL in this group (S4-33 matrix); direct citation is existence evidence, not behavioural proof (matrix note).

**Components.** SGE, DGE, TMG, HAG, CIS, FTR; PRV/DPE (§46); T1.1 Sanitizer; `PolicyBudgetEnforcer` and `PreExecutionBudgetGate` as the only enforcement code.

**Interfaces/types.** INTF-035..040, -049 (`TenantIsolationBoundary`, "Invariants"), -063..068; Java: `core/schemas/{ControlPlaneRequest (tenantId, organizationId, securityClassification required), SecurityClassification, MissingTenantIdException}`, `policy/context_policy/{OptimizationPolicy, PolicyViolation, BudgetEnforcementResult, PolicyBudgetEnforcer, PreExecutionBudgetGate, PreExecutionBudgetRequest, PreExecutionBudgetDecision, PreExecutionCostEstimator, CostReconciler}`. No `TenantIsolationContext`, `AuthenticationContext` or `AuthorizationContext` class exists (`SOURCE-GAP-EXECPLAN-53`).

**Security/tenant boundaries (what holds, what does not).** Holds in code (INFERRED from Javadoc and test names): ledger and reader are tenant-first (`CostLedgerTenantIsolationTest`), policy gate BLOCKs a policy of another tenant and never exposes its id (`PreExecutionBudgetGate` Javadoc, lines 34-37 of that class), missing/expired/invalid policy fail-closed (HD-CG-P0.4-01, EC-060 corrected to fail-closed v1.2.1), `PromptAssembler` and `OutputController` never drop security-classified content (`PromptAssemblerTest`, `OutputControllerSecurityTest`). Does NOT hold: `tenantId`/`organizationId` are caller-supplied strings with no authentication; `CLI.md` states "There is no authentication, authorization or tenant isolation"; only `tenant_id` is compared (not `organization_id`, gate Javadoc line 37); no PII detection (`containsPii` is a declaration); no content-integrity screening (CIS), no human approval (HAG), no tool trust (TMG), no spend circuit breaker beyond a per-request cost cap (SGE), no deletion propagation (DGE), no durable audit sink (`SOURCE-GAP-EXECPLAN-01/-35/-49`).

**Scenario/edge coverage.** Domains Y (SEC, 9 SCN), Z (TEN, 4), I (PERM, 7), J (POL, 4), AC (AUDIT, 4), ADM (5), TSC (10 supplemental SCN-TSC-001..010), plus EC-141..213 and EC-214..222. Non-clean per events file: `SCN-SEC-001` AMBIGUOUS (corrected), `SCN-SEC-006` fixable (corrected); `SCN-TEN-002/003` fixable (corrected); `SCN-PERM-007` MISSING_SOURCE_CONTRACT (reuse of `EC-182` undefined approval revocation), `SCN-PERM-004/005` fixable; `SCN-POL-002/004`, `SCN-AUDIT-002/004` fixable; `SCN-ADM-001` AMBIGUOUS (reclassified clean), `SCN-ADM-003` AMBIGUOUS, `SCN-ADM-004` fixable, `SCN-ADM-005` MISSING; `SCN-TSC-004` AMBIGUOUS, `SCN-TSC-009/010` fixable. EC exceptions in this area: `EC-003`, `EC-006`, `EC-021`, `EC-032` (row 74), `EC-169` AMBIGUOUS (NONE), `EC-182` (undefined revocation) and `EC-203`/`SCN-CMP-073` (policy replacement mid-execution, PS §51.8, Architect-owned, unedited). Coverage of EC-215..221 was a 0-reference gap now RESOLVED at document level (register row 42).

**Quality dimensions.** QG-007 Safety (no implementation); NFR-002 security non-regression.

**Dependencies.** CAP-L must carry an authenticated identity (`SOURCE-GAP-EXECPLAN-46`: "no runtime owner, design or implementation", no component ID, carrier unspecified); `SOURCE-GAP-EXECPLAN-45` OPEN (blocks `EXE-P1.1.B`; criterion (2) NOT SATISFIED); `-53` isolation enforcement unatomized; ADR-0004 telemetry backend `PROPOSED` for audit.

**Register/decision rows.** 1 R-d, 2 XG-05, 4 XG-02, 6 XG-07, 7 XG-08, 9 AUD-A6 (all PO); 30 SECURITY-01 BLOCKED, 31 SECURITY-02..05 OPEN, 32 ARCH-02 BLOCKED, 33 SEC-AUD-01 threat model (PO), 34 SEC-AUD-02 credential/identity lifecycle absent (PO), 36 SEC-AUD-06/07 (PO), 43 EXECPLAN-51 (PO), 75 INTF43-GOV-SCOPE (PO), 87 CONTRA-RETENTION-ERASURE (PO), 105 policy-change scope (Architect). Decision packet D10-01 (tenant/org scope for caches and stores), D10-02 (retention vs erasure), D10-03 (security programme documents and two policy defaults), D10-04 (platform-wide revocation/quarantine). All "NOT APPROVED".

**Implementation footprint.** Local, in-process, single-tenant-per-call enforcement only: budget gate (approved REM-P0.4.B-01, human-approved 2026-11-14, INTEGRATED yes via CAP-L only against a test adapter or the CLI), `PolicyBudgetEnforcer` (Gate P0.4, but NOT called by `CentralExecutionLayer`, per its Javadoc "PolicyBudgetEnforcer is not called"). No authorization, SGE, DGE, TMG, HAG, CIS. Status: designed (extensively), partially implemented for budget only.

**Missing evidence / next action.** PO decisions D10-01, D10-03, D10-04 and the owner/carrier decision for Trusted Identity (`SOURCE-GAP-EXECPLAN-46`, Architect) are mandatory prerequisites for any slice that claims tenant or authorization enforcement. A slice may only proceed if it declares caller-asserted identity as an explicit limit, and that declaration is a Product Owner call (not made here).

---

## CAP-J Observability, telemetry, cost accounting and budget control

**Name and source refs.** `OBS-001..003` dashboard tiers (`observability.md`, `architecture.md` §31.1); Token Accounting and Cost Ledger (`architecture.md` §27.1 58 fields; `interfaces.md` §28 INTF-047 `CostLedgerEntry`, INTF-048 `CostReporter` §28.2); `ControlPlaneLogEntry` INTF-031, Standard Metrics INTF-032, `OptimizationSpan` INTF-033, `AuditRecord` INTF-034, `ControlPlaneEvent` INTF-042 (§23, 47 event types), `ExplanationRecord` INTF-045 (§29); SGE budget control (INTF-063); SPC (INTF-070).

**Outcome.** SOURCE-STATED: OBJ-011 "Produce an auditable token and cost ledger for every optimized request"; NFR-006 "Every optimization decision must be measurable"; CLAUDE.md rule 5 "Never fabricate savings". DERIVED: a Product Owner can see, per request, what was spent, what was verified and what was not.

**Governing IDs.** OBJ-011, OBJ-025, OBJ-026, OBJ-027; SEC-008, SEC-009, SEC-011; NFR-006, NFR-008, NFR-009, NFR-010, NFR-014; AC-001, AC-002, AC-004, AC-005, AC-015, AC-037, AC-041..043, AC-052. S4-33 matrix: AC-001 PARTIAL (no entry states an explicit expectation of both baseline and optimized token counts), NFR-010 DIRECT.

**Components.** Cost ledger, measurement producer, pre-execution estimator/gate, cost reconciler, telemetry pipeline (observability.md), SGE, SPC, explanation retrieval layer (§47.16).

**Interfaces/types.** INTF-047 (58 members as nine nested groups, HD-1..HD-4 promoted into `interfaces.md` §28.1), INTF-048 realised only as `get_request_cost`; Java: `accounting/ledger/{CostLedgerEntry, CostLedgerStore, LedgerCostReporter, LedgerObservability, MissingTenantIdException, DuplicateLedgerEntryException}`, `accounting/measurement/{ExecutionEntryIdentity, ExecutionLedgerWriter, ExecutionMeasurementRecord, ExecutionMeasurementStore, Measurement, MeasurementAttempt, MeasurementNames, ExecutionEntryIdMismatchException}`, `accounting/producer/{ExecutionEntryProducer, ExecutionEvidence, LocalMeasurements, ProducedEntry, FieldSourceMatrix.md (committed matrix), ...}`, `policy/context_policy/{CostEstimate, ActualCost, CostReconciliation, CostReconciler, PreExecutionCostEstimator, PreExecutionBudgetGate}`, `providers/profiles/*` (17, pricing).

**Security/tenant.** Ledger entry id is tenant-first (`exec-v1:<len(tenant)>:<tenant>:<request>`); cross-tenant read blocked structurally (`CostLedgerTenantIsolationTest`); prompt/response content never logged (Javadoc, `CliRedactionTest`, `ExecutionResult.toString` redaction).

**Scenario/edge coverage.** Domains S (COST, 9 SCN), T (LAT, 4), C (BUD, 5), AC (AUDIT, 4). Non-clean: `SCN-COST-002` MISSING_SOURCE_CONTRACT (Architect), `SCN-COST-004` AMBIGUOUS (corrected), `SCN-COST-006` fixable (corrected); `SCN-BUD-002` and `SCN-BUD-004` AMBIGUOUS (Architect, NONE existing coverage); `SCN-LAT-003` AMBIGUOUS; `SCN-AUDIT-002/004` fixable. Edge cases: `EC-152..161`, `EC-206/207` (declared restatements of `EC-161/186`, retained not merged), `EC-198/199` (audit write failure is the one deliberate fail-closed exception), `EC-070/071`, `EC-147..151`. `EC-158` AMBIGUOUS.

**Quality dimensions.** QG-009 Latency, QG-010 Cost (cost-per-outcome AC-033 via `SCN-QUAL-003`, thin).

**Dependencies.** CAP-H baseline reads this ledger; CAP-L is the only producer caller; ADR-0004 telemetry backend `PROPOSED` and `SOURCE-GAP-EXECPLAN-01` (no interim sink documented for any capability's Sub-phase D); `SOURCE-GAP-EXECPLAN-29` (no `OptimizationSpan`; `span_id` is a fresh UUID); `-35` (POLICY_VIOLATION durability unmet), `-49` (platform audit not designed), register row 77 `OBS-TSC-EVENTS` BLOCKED; row 84 `OBS-SUCCESSMETRIC-CARRIERS` PARTIAL (PO shared metric definitions); D10-09.

**Open decisions.** Request A (currency undefined for `max_cost_per_request`/`max_monthly_cost`: a non-null policy cap BLOCKs) and Request B (no approved production tokenizer; every request with a cost cap or input-token limit fails closed): both OPEN (CLAUDE.md `REM-P0.4.B-01` paragraph; register row 62 PARTIAL "HD"). `SOURCE-GAP-EXECPLAN-12` (inapplicable-member semantics in a verified entry) and `-15` (Path A capture) OPEN. Q9 one-entry-per-(tenant,request) accepted.

**Implementation footprint.** Most developed area. IMPLEMENTED and TESTED (files present): ledger, writer, measurement store, producer (field-source matrix classifies 58 members: 6 directly measured, 4 derived, 1 inapplicable, 34 not yet measured, 13 requiring a future source/decision; CLAUDE.md), pre-execution gate, reconciler, `TokenAccountingTraceTest`, `ProviderTruncationEvidenceTest`, `DemoEvidenceReportTest`. INTEGRATED: yes via `CentralExecutionLayer` and `ControlPlaneConfiguration`. HONEST LIMIT: only 10 canonical members can ever be evidenced from real P0 inputs, so every real-input entry is `verified=false` (CLAUDE.md, `REM-P0.1.B-04` paragraph) - which means no verified savings figure can be produced by the shipped code; the verified path exists only in a test-fixture channel. In-memory, process-lifetime only (durable store ADR-gated). No dashboards, no metrics sink, no OTel (`ADR-0004` PROPOSED).

**Missing evidence / next action.** PO: Request A, Request B (or an explicit "no cost cap / no input limit in the slice" scope), D10-09 metric carriers. Architect: an interim telemetry sink decision (`SOURCE-GAP-EXECPLAN-01`), `OptimizationSpan` carrier. Evidence: no live ledger artifact for the first live call (AUD-05 provenance limitation, register row 27).

---

## CAP-K Resilience, recovery, idempotency, concurrency and failure handling

**Name and source refs.** RCO, CPM, RE, SPM, CIG, SRP, XEC, SPC (`architecture.md` §46.2, §47.3/47.4; INTF-053 CPM, -054 RE, -060 SRP, -061 SPM, -062 RCO, -069 XEC, -070 SPC, -041 `FallbackStrategy` (§22), -044 `RetryPolicy` (§26.2), -043 `ControlPlaneError`/`PartialSuccess` (§25); fail-open/closed table `conventions.md` §16.2; ADR-0002, ADR-0006, ADR-0007.

**Outcome.** SOURCE-STATED: "Fail-open on optimization, fail-closed on security"; no blind replay of non-idempotent work (PS §51.6, cited in the S4-33 ledger for `EC-206`); interruption has six causes (OBJ-020). DERIVED: a failed or interrupted request ends in a defined, non-duplicating, auditable state.

**Governing IDs.** OBJ-016, OBJ-017, OBJ-020, OBJ-021, OBJ-024, OBJ-025, OBJ-032; NFR-005 (provider independence), NFR-007 reliability, NFR-014; AC-016, AC-038, AC-041, AC-049, AC-053. `PARTIAL` rows: OBJ-022 "scenario completeness as production gate" (S4-33 matrix).

**Components.** ESM, CPM, RE, SPM, RCO, SRP, XEC; Provider fallback; `CentralExecutionLayer` admission logic.

**Interfaces/types.** INTF-053/054/060/061/062/069/041/043/044; Java reality: `providers/adapters/{ExecutionPort, ExecutionFailureException (sealed), ExecutionProviderException, ExecutionTimeoutException, ExecutionResult, ExecutionUsage, ExecutionRequest}`, `core/errors/{ControlPlaneError, ErrorClass}`, `application/ExecutionOutcome` (Status enum plus `resubmittable()`, `outcomeUncertain()`, `identityConsumedWithoutLedgerEntry()`, `providerOutputTruncated()`), `FallbackAction` canonical per ADR-0007 (but `OptimizationPlan.fallback_strategy` deferred, `CORE-GAP-03`).

**Security/tenant.** Admission keys are length-prefixed `tenant:request` (`CentralExecutionLayer.identityKey`, line ~137). XEC/SPM would own cross-execution resource conflicts; none implemented.

**Scenario/edge coverage.** Domains W (REC, 4), X (IDEM, 3), AA (CONC, 6), AB (SUPER, 4), V (WAIT, 2), plus EC-080..EC-140, EC-191..195, EC-200..205, EC-209..210. Non-clean: `SCN-REC-003` SOURCE_CONFLICT (still unresolved by decision, S4-33 ledger section 4), `SCN-REC-004` fixable, `SCN-IDEM-001/003` fixable, `SCN-CONC-002` MISSING_SOURCE_CONTRACT, `SCN-SUPER-001/003/004` fixable (`SCN-SUPER-001` wording fix noted as unapplied in row 106), `SCN-WAIT-001` AMBIGUOUS; `EC-135` SOURCE_CONFLICT, `SCN-CMP-005` conflict, `EC-203`/`SCN-CMP-073` conflict (Architect-owned), `EC-124` MISSING. Domain AA scenarios "validate correctness only, not throughput/scale-out" (`SCALING.md` note, CLAUDE.md).

**Quality dimensions.** None (QG rows do not cover resilience); NFR-007 and OBJ-025 apply.

**Dependencies.** ADR-0002 (state store), ADR-0006 (XEC coordination) both `PROPOSED`; CAP-G for resumable state; CAP-I for permission revalidation (PRV/DPE) at resume; Q9 request-identity rule.

**Register/decision rows.** 99 `INTF-RCO-COMPOUND`, 100, 101 `WVM-ORDER-AUTH`, 102, 88 `ARCH46-FAILSAFE-ROWS`, 86 `ARCH46-CEC-ADMISSION` (all RESOLVED at document level, derived Architect decisions that a Product Owner "may override"); 105-107 OPEN; `SOURCE-GAP-EXECPLAN-15` OPEN.

**Implementation footprint.** Only request-level behaviour exists, inside `CentralExecutionLayer` (SOURCE-STATED in its own Javadoc, lines 50-130): duplicate check; in-flight reservation atomic within one process (`ConcurrentResubmissionTest`, commits `425e894`, `c9e86e7`); accounting-failure tombstone; provider failure classes `DEFINITELY_NOT_EXECUTED` (resubmittable, no ledger entry), `OUTCOME_UNCERTAIN`, non-retryable; a failed first execution consumes its request id (Q9 consequence); tombstone lost on restart; across processes the flag is "as of that call"; no retry, no checkpoint, no resume, no reconciliation, no supersession, no cross-execution lock, no recovery path ("the operator must reconcile out of band and use a new request id"). Tests: `ProviderFailureAdmissionTest`, `ConcurrentResubmissionTest`, `ProviderIndependenceBoundaryTest`, `RealProviderAdapterIntegrationTest`, `CentralExecutionLayerTest` (counts not re-verified). The fail-open-for-optimization path is only exercised by one default-OFF technique (`DuplicateBlockActivationTest`).

**Missing evidence / next action.** For the narrow request-level behaviour: a PO decision on the permanent-id-consumption consequence and retry semantics (CLAUDE.md lists it as carried-forward; no source defines it). For checkpoint/resume/recovery/XEC: Architect decisions on rows 105-107, `EC-135`/`SCN-CMP-005`/`SCN-REC-003` conflicts, ADR-0002/0006 or an explicit interim-in-memory decision; none is made.

---

## CAP-L Central execution and composition layer

**Name and source refs.** No canonical component ID exists; `CENTRAL-EXECUTION` and `CENTRAL_EXECUTION_COMPLETED` are local identifiers (`CentralExecutionLayer` Javadoc; `interfaces.md` §23.2 has no match). Relates to `architecture.md` §8 pipeline order, `conventions.md` §6.1 (24-stage default order), §7 package rules, `SOURCE-GAP-EXECPLAN-40` (plan §38 line 3905), `REM-P0.6.C-01` (plan §18.14.9), provider adapter boundary (`architecture.md` §15.3/§15.4 reference map, register row 66 RESOLVED), ADR-0005 `PROPOSED`.

**Outcome.** DERIVED: one callable path from request to governed result. SOURCE-STATED limit: "the composition root and central execution layer now exist ... proved against a deterministic test adapter only - there is no real provider, so this is not a runnable product" (CLAUDE.md, `REM-P0.6.C-01` paragraph, as of 2026-11-27); later commits add a real Anthropic adapter and a CLI (status above).

**Governing IDs.** OBJ-005 (no LLM call needed - none implemented), NFR-005 provider independence, NFR-007, NFR-009, AC-016/038 (fallback), AC-036; SEC-001, SEC-011.

**Components.** The T0-T3 pipeline (`conventions.md` §6.1) is realised as a fixed seven-step chain only: duplicate check, provider present?, sanitize, overhead established?, pre-assembly gate, assemble, post-assembly gate, provider port, output controls, producer/ledger, reconciliation (Javadoc diagram). No router, cache, retriever, pruner, compressor, agent controller, OI layer or `OptimizationPlan` production exists.

**Interfaces/types.** `ExecutionPort` (minimal single-attempt `invoke`, deliberately not `LLMProvider`; JDK-only; `provider_hints` opaque), `ExecutionCommand`, `ExecutionOutcome`, `AssemblyOverhead`, `ControlPlaneConfiguration`, `EaiocApplication`, `ProviderFactory`, `AnthropicMessagesExecutionPort` + `AnthropicConfig`, `HttpTransport/JdkHttpTransport`. `OptimizationPlan` is "explicitly incomplete" (`CORE-GAP-03`), so a DO_NOT_OPTIMIZE decision has no home type except `SkippedStage`/`DecisionRationale`/`DecisionOwnership` in `core/schemas` (INFERRED fit, not verified).

**Security/tenant.** As CAP-I: caller-asserted identity; production defaults (empty pricing, no tokenizer, no `AssemblyOverhead`, no `ExecutionPort`) make every request BLOCKed or refused (CLAUDE.md), so a real run needs operator configuration plus Request B for hard cost/input constraints.

**Scenario/edge coverage.** Domains A (REQ, 11), AD compound (CMP, 93), P (OPT, 9), Q (NOPT, 4), F (CODE, 12), E (AGENT, 9), K (MODEL, 5), L (PROV, 4), M (TOOL, 7). Non-clean (events file): `SCN-REQ-004` MISSING (`SOURCE-GAP-EXECPLAN-41`, T1.2 intent), `SCN-REQ-010` MISSING (row 107), `SCN-REQ-008` AMBIGUOUS (corrected); `SCN-NOPT-001` fixable (corrected); `SCN-OPT-001/004/006/007` AMBIGUOUS (AQ-CACHE-01 family for 006/007), `SCN-PROV-002/003/004` fixable, `SCN-MODEL-003` SOURCE_CONFLICT vs PS §51.5 (Architect, queue Q23), `SCN-MODEL-005` AMBIGUOUS (corrected), `SCN-TOOL-002` MISSING, `SCN-AGENT-002` MISSING (corrected S4-33 `2098d0c`), `SCN-CODE-003/007` AMBIGUOUS. 93 compound scenarios include 26 or more exception rows (S4-32 list; several `SCN-CMP-0xx` MISSING, "fits row 107").

**Quality dimensions.** QG-005 via `OutputController`, QG-009/QG-010 data only; no gate framework.

**Dependencies.** Every other capability: CAP-I for identity, CAP-J for accounting, CAP-H for outcome verification, CAP-K for failure semantics, CAP-G for state. ADR-0005 `PROPOSED` (interim limited internal port only, Q12).

**Register/decision rows.** `SOURCE-GAP-EXECPLAN-40` OPEN; 59 C-05 (PO, approval pending); 61 Master Plan v0.5 PARTIAL; 62 (D-07, D-37..D-40, D-44, D-35, MPD-11/14, Requests A/B) PARTIAL; 44 `AUD-A4` three conflicting pipeline orderings (PO); `SOURCE-GAP-EXECPLAN-41/42` (T1.2, T1.3 interface rows), `-43`.

**Implementation footprint.** IMPLEMENTED, TESTED (files: `CentralExecutionLayerTest`, `CompositionRootWiringTest`, `ApplicationScopeTest`, `ConcurrentResubmissionTest`, `P0JourneyTest`, `P0SpringWiringTest`, `EaiocCliTest`, `PackagedCliIT`, `RealProviderAdapterIntegrationTest`, `ProviderIndependenceBoundaryTest`), INTEGRATED within this one layer. Approval: `REM-P0.6.C-01` human-approved 2026-11-27 (`158609a`); later extensions (real adapter, atomic admission, resubmission, CLI, TECH-004) are committed but their approval status is not uniformly recorded (CLI: approval pending, row 59; TECH-004: unregistered historical record; real adapter: NOT_VERIFIED by me). `SOURCE-GAP-EXECPLAN-40` not closed. Single-process, in-memory.

**Missing evidence / next action.** Plan/CLAUDE.md synchronisation for the post-v1.1.30 code (documentation debt, not a blocker for design). Architect decision on `OptimizationPlan`/decision-record carrier (`CORE-GAP-03`). PO: closure approval route for `SOURCE-GAP-EXECPLAN-40`.

---

## 12-dimension grid (status plus one-line evidence)

Legend: C COMPLETE, P PARTIAL, M MISSING, NA NOT_APPLICABLE, NV NOT_VERIFIED. "Footprint" means implementation footprint relative to the capability's documented scope.

| Dimension | CAP-G Memory/state | CAP-H Quality/eval | CAP-I Security/tenancy | CAP-J Observability/cost | CAP-K Resilience | CAP-L Central execution |
|---|---|---|---|---|---|---|
| Product outcome | P: OBJ-015/031 stated; user outcome derived | P: central objective stated; gate outcomes derived | P: SEC-001..016 stated; end-to-end outcome derived | C: OBJ-011/NFR-006 stated | P: OBJ-016/020 stated; end state derived | P: no source states it; derived, local ID only |
| Requirements | P: DIRECT cited (matrix); direct cite = existence only | P: OBJ-012, AC-001 PARTIAL in matrix | P: all DIRECT but not behaviour-proved | P: AC-001 PARTIAL | P: OBJ-022 PARTIAL | P: no requirement names the layer |
| Architecture | P: §15.6, §46, §47.3.1, §49.5 exist; owners unassigned (`-47`) | P: §21, §47.4.3 exist; `RegressionReport` undefined | P: §47.2, §49 exist; no runtime owner (`-46`) | P: §27, §31 exist; telemetry backend ADR-0004 PROPOSED | P: §46 exists; 3 conflicts (EC-135, SCN-CMP-005, SCN-REC-003) | P: §8, `conventions` §6.1 order contested (row 44) |
| Interfaces | P: INTF-028/050-052 defined; `ExecutionHandle` lacks org (`-50`) | P: INTF-029/030/071 defined; eval semantics PO (rows 85/98) | P: INTF-035..040, 063..068 defined; `AuthorizationContext` undefined (`-43`) | P: INTF-047/048 realised; INTF-033 span absent (`-29`) | P: INTF-041/043/044/053-062 defined; `FallbackAction` fixed (ADR-0007) | P: `ExecutionPort` is a subset of §7.2; `OptimizationPlan` incomplete (`CORE-GAP-03`) |
| Security/governance | M: no memory isolation code; `-48` migration absent | P: tenant-scoped baseline only; QG-007 absent | M for authN/authZ/SGE/DGE/TMG/HAG/CIS; P for budget gate (tenant compare only) | P: tenant-first ledger; no durable audit (`-49`) | P: tenant-keyed admission; no PRV/DPE | P: fail-closed gates; identity caller-asserted (`CLI.md`) |
| Behaviour | M: no behaviour implemented | P: baseline + schema/length + structural dedupe check only | P: budget BLOCK/ALLOW, policy tenant mismatch | P: 10 of 58 members evidenceable; all real entries `verified=false` | P: one-process admission, failure classes; no recovery | P: seven-step chain works against test adapter; real adapter evidence "reported only" (AUD-05) |
| Evaluation | M | P: only structural/schema; no QG framework; no local benchmark | P: tests exist; no threat model (SEC-AUD-01, PO) | P: `TokenAccountingTraceTest`; no live artifact | P: `ConcurrentResubmissionTest` characterizes non-atomic cases | P: tests present, not re-run by me; live validation NV |
| Dependencies | M: ADR-0002/0006 PROPOSED, CAP-I prerequisite | P: needs CAP-J verified entries; VCL absent | M: Trusted Identity owner, PO D10-01/03/04 | P: ADR-0004 PROPOSED; Requests A/B open | M: ADR-0002/0006, CAP-G | P: everything above it |
| Decisions | M: D11-01 open; rows 105-107 | M: rows 78, 85, 98; D10-10/11 | M: D10-01..04, rows 33/34/36/43/75/87 | P: Requests A/B, D10-09 open | M: rows 105-107, Q9 consequence | P: row 59, 61, 62, `-40` closure route |
| Implementation footprint | M: no package | P: baseline + output controls + one interim gate | P: budget gate only | C for P0 scope (ledger, producer, gate, reconciler); P for scope | P: request-level only in one class | C for current scope; approval of later additions NV |
| Operational readiness | M | M: no regression detector, no thresholds | M: no auth, no audit sink, "not a production service" | M: no sink, no dashboard, in-memory | M: no durable state, no recovery | P: runnable CLI, loopback only, in-memory, "not a production service" |
| Verification plan | P: EC-080..140 and SCN-MEM/STATE listed; no test design | P: `QualityValidationReadiness.md`, `eval.md` test text; no fixtures | P: SCN-TSC-001..010 and EC-214..222 exist; no enforcement unit atomized (`-53`) | P: tests present; deterministic fixtures exist (`BaselineTestFixtures`, `ScriptedExecutionPort`) | P: `SCN-CONC`/`REC` exist; some conflicting | P: `DemoEvidenceReport`, `P0JourneyTest`; no negative-security test of identity |

## Classification (never averaged; unresolved mandatory issues block only the affected scope)

| Capability | Classification | Scope of the block or limit |
|---|---|---|
| CAP-G | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | Owner and carrier for memory/item scope (`SOURCE-GAP-EXECPLAN-47/48`), ADR-0002 state store, rows 105-107, D11-01 (PO). Memory tenant isolation is a mandatory security issue and blocks the whole capability. |
| CAP-H | READY WITH EXPLICIT LIMITS (scope: baseline record, deterministic QG-005/009/010 style result records) | Probabilistic gates (QG-001/004/006/007/008), VCL and thresholds are BLOCKED BY PRODUCT OWNER DECISION (rows 78, 85, D10-10/11) and have no evidence base. |
| CAP-I | BLOCKED BY PRODUCT OWNER DECISION | D10-01, D10-03, D10-04, row 33/34 (threat model, credential/identity lifecycle) plus Architect ownership of Trusted Identity (`-46`). Mandatory tenant/authorization contract unresolved; any slice that claims enforcement is blocked. Budget-gate-only subset READY WITH EXPLICIT LIMITS. |
| CAP-J | READY WITH EXPLICIT LIMITS (scope: observation-only accounting) | Cost-cap and input-limit enforcement BLOCKED BY PRODUCT OWNER DECISION (Requests A, B). Telemetry sink, dashboards, spans BLOCKED BY ARCHITECT (ADR-0004, `-01`, `-29`, `-49`, row 77). |
| CAP-K | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | Checkpoint/resume/recovery/XEC: ADR-0002/0006 and conflicts EC-135, SCN-CMP-005, SCN-REC-003, EC-203. Request-level idempotency in one process is READY WITH EXPLICIT LIMITS (limits listed in CAP-K). Retry and id-consumption semantics undecided. |
| CAP-L | READY WITH EXPLICIT LIMITS | Test adapter or operator-configured provider only; single process; caller-asserted identity; `-40` not closed; approval of post-`158609a` additions not uniformly recorded; CLAUDE.md/plan stale. |

---

