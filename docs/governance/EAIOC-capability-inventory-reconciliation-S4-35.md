# EAIOC Capability Inventory Reconciliation — S4-35

Adds the five areas recorded NOT ASSESSED in S4-34 (CAP-M to CAP-Q) to the 12-capability matrix `EAIOC-product-capability-readiness-matrix-S4-34.md`, using the same record format. Analyst output below is verbatim, read-only, nothing run; it has **not** been independently reviewed in S4-35. Areas still uncovered after this addition (S4-35 closeout): integration modes and common representation (§5.2, §5.3), Batch/Asynchronous Optimizer (§13.5), §47.5, §47.6, §47.7, §47.11, §47.13, §40, §42 (see the closeout ledger). Status labels keep "exists in documentation", "implemented", "tests exist", "tests executed = NOT RUN", "design-ready" and "execution-authorized" separate.

# S4-35 capability readiness, Part 3 (CAP-M to CAP-Q) and taxonomy-coverage check

Read-only assessment at `main` = `a3f7e1f` (clean). Nothing was built, run, tested or edited. Label key: SOURCE-STATED = text in a source file at the cited line; DERIVED = a conclusion I drew from cited text; INFERRED = keyword/ID-mention based or a reading not stated by a source.
Format follows the S4-34 matrix CAP-A..L records (`docs/governance/EAIOC-product-capability-readiness-matrix-S4-34.md` lines 56-100 and 530-556).

## 0. Method limits and corrections to S4-34 text (read first)

1. **Entry counts are INFERRED.** The review-events file (`EAIOC-scenario-edge-case-review-events-S4-33.jsonl`, 495 ids, no titles) carries ids and per-event classes only. I joined it to the live catalogue (222 `### EC-` headings in `docs/edge-cases.md`, 273 `### SCN-` headings in `docs/scenario-matrix.md`; 495 = 222 + 273, all ids matched) and counted by **explicit ID or fixed-phrase mention inside each entry body** (not by title keyword). Per area the pattern is stated below. Counts overlap between areas and are mentions, not proof of coverage. "Class" = the **last class recorded in each entry's events list** (INFERRED proxy for the S4-33 final class; the five source conflicts and 23 S4-33 corrections are not separately re-derived). "fp:" = first-pass exception class with no later class recorded. Union of the five areas' mention sets = 127 entries (of 495).
2. **Correction: "T1.4" does not exist.** `grep "T1\.4"` over `docs/` (md and txt) finds only the S4-34 matrix line 24 itself. Architecture §11 numbers T1.1, T1.2, T1.3, T1.6, T1.7, T1.9, T1.10, T1.12, T1.8, T1.11, T1.5 (no T1.4; `architecture.md` lines 721-1046 headings). The retrieval component is **T1.12 Adaptive Retrieval / Top-K** (`architecture.md` §11.9 line 946; PS §6.12 line 816; ES §7.12 line 902) and the interface is `ContextRetriever`, INTF-005 (`interfaces.md` §5.2 line 654). CAP-P below uses T1.12.
3. **Correction: CL-007 exists.** The task names CL-001..006; `architecture.md` §15.7 line 1491 and ES §9.7 line 1475 define **CL-007 Session Phase Management** (seven CL entries). CL-006 Hierarchical Memory is already inside CAP-G (S4-34 matrix lines 390-414); CL-003 invalidation is already a CAP-C topic; CAP-P owns CL-001, -002, -004, -005, -007 and retrieval, and cross-references the rest.
4. **Correction (material to S1): a decision component IS named in the sources, but not as an implementable contract.** The S4-34 slice recommendation hidden blocker H1 says the documentation identifies no component that makes the applicability/DO_NOT_OPTIMIZE decision. The sources say:
   - `docs/edge-cases.md` EC-154 line 5759 (Detection): "OI-002's Cost-of-Optimization Controller (ARCH §14) evaluates `OptimizationDecisionOutcome` candidates before applying a technique; `DO_NOT_OPTIMIZE` is a distinct decision path" (SOURCE-STATED).
   - `docs/interfaces.md` §4.1 lines 475-494: every optimization module implements `applicability(ModuleContext) -> ApplicabilityResult` and `estimate(ModuleContext) -> ModuleEstimate`; §4.3 lines 573-586 lifecycle: EVALUATE (module `applicability()` + `estimate()`) then DECIDE ("OI-001 decides whether to include in OptimizationPlan") (SOURCE-STATED).
   - `docs/conventions.md` line 677: `DO_NOT_OPTIMIZE` is used "when expected net value is negative or the quality/security risk exceeds expected benefit" (SOURCE-STATED); package homes `intelligence/decision_engine/` (OI-001) and `intelligence/cost_controller/` (OI-002) at lines 166-168; `conventions.md` line 269: OI-001 "must invoke RE and receive a CONSISTENT result before issuing any optimization decision".
   - So the **owner is named** (OI-001/OI-002, with per-module `applicability()`), but: OI-001..005 have **no operation signature** anywhere (INTF-002 is schema-only: `interfaces.md` §3 lines 331-467; `interfaces.md` §37.1 row "OI.x" has no INTF id of its own), architecture §36 places them in **P4** (`architecture.md` §36, P4 block "Optimization Decision Engine, Cost-of-Optimization Controller, ..."), and the repo's own `OptimizationPlan.java` Javadoc says "the decision engine, OI-001, is P4" (`control_plane/src/main/java/com/eaioc/controlplane/core/schemas/OptimizationPlan.java` lines 19-25). The honest statement for S1 is therefore: "the decision owner is documented but un-contracted and sequenced after P1-P3; a per-module `applicability()`/`estimate()` is the only P1-era contract in the sources" — not "no component exists". Do not record a decision as made by OI-001 in S1; at most a module-local applicability result.
   - **Source tension found:** PS §33 OI-002 (`...problemstatement.txt` lines 2173-2188) and `architecture.md` §14.2 say an *optimization* is skipped; ES lines 2663-2664 say OI-001 "decides whether inference should occur at all" and OI-002 "skips inference when expected net value is negative". `DO_NOT_OPTIMIZE` (EC-154, conventions line 677) means "proceed on the **unoptimized** path", not "make no LLM call" (EC-154 Fallback: "proceed with the unoptimized path by design"). The two readings are different outcomes; no source reconciles them (DERIVED; Architect question).
   - **Vocabulary mismatch (DERIVED):** three depth vocabularies with no stated mapping: `OptimizationDepth {MINIMAL, STANDARD, DEEP}` (`interfaces.md` §3.2), `OptimizationDepthTier {LOW, MEDIUM, HIGH}` (SPC, §43.8 line 4951), and OI-003 complexity LOW/MEDIUM/HIGH (`architecture.md` §14.3 line 1316).
   - `OptimizationDecisionOutcome` (6 values, `interfaces.md` line 5136) and `quality-gates.md` §6.2 outcomes share two member names with no mapping (already recorded, `interfaces.md` line 5178 note).
5. Footprint is by listing and targeted grep of `control_plane/src` (main 123 Java files, test 96, re-counted by directory today: accounting/ledger 6+10, measurement 8+7, producer 11+6, application 9+23, benchmarking 3+7, core errors 3+1, core interfaces 1+0, core schemas 17+3, evaluation 3+0, journey 0+2, output_controls 5+3+1, sanitizer 6+1+2, policy/context_policy 13+6+2, prompt_assembler 6+3+1, providers/adapters 10+12, anthropic 5+5, profiles 17+1). Tests were **not run** ("tests executed" = NOT RUN for every area below).

---

## CAP-M — Optimization Intelligence Layer (OI-001..005) with SPC, net optimization economics, operating model/decision ownership and decision explanation

**Canonical name and source refs (SOURCE-STATED).** Optimization Intelligence Layer: OI-001 Optimization Decision Engine, OI-002 Cost-of-Optimization Controller, OI-003 Adaptive Optimization Depth Controller, OI-004 Context Utility / ROI Scorer, OI-005 Outcome-Based Optimization Engine. PS §33 (`docs/Ent_Agent_LLM_Inference_Opt_Control_Plane_problemstatement.txt` lines 2141-2258; OI-002 text 2173-2188); ES §8 (`...Engineering_Spec.md` lines 1244-1357; OI-001 table 1248-1275); `architecture.md` §14 (lines 1261-1377), §47.4.1 SPC (line 3722), §47.4.2 net economics (line 3739), §47.5/47.6 operating model and decision ownership (lines 3772, 3794), §47.16 explainability (line 3923); `interfaces.md` §3 INTF-002 (331-467), §4 INTF-003 OptimizationModule (469-604), §29 INTF-045 ExplanationRecord (3183), §43.8 INTF-070 SPC (4914), §43.10 shared enums (5018), §43.14 `NetOptimizationValue` / `OptimizationDecisionOutcome` (5111-5136); `conventions.md` §2.1 `intelligence/` (lines 166-172), §7.8 (line 677), §7.9 SPC (line 681).

**User problem / outcome.** SOURCE-STATED: the optimizer must not spend more than it saves (PS OI-002 line 2188: "This prevents the optimizer from spending more money than it saves"); optimize for successful outcomes, not token reduction (`architecture.md` §14.5 line 1361-1377: "A token reduction that lowers task success must not be considered a win"); the optimizer may conclude "the best LLM call is no LLM call at all" (ES line 2652-2654, Sec 1.3). DERIVED user outcome: per request, a governed, explainable, measurable choice of which stages run, including none, with the overhead of making that choice counted.

**Governing IDs.** OBJ-005 and OBJ-009 (ES traceability lines 2561, 2565; OI-001/OI-002 listed as "no LLM call" mechanisms, ES lines 2663-2664), OBJ-012, OBJ-023 (operating modes), OBJ-024 (advisory/enforcement/ownership), OBJ-025 (self-protection), OBJ-026 (verified net value, INTF §43.14 line 5111); NFR-006, NFR-009 (low overhead), NFR-010 (explainability), NFR-011 (determinism), NFR-014; AC-002, AC-019 ("skip an optimization when expected benefit does not exceed overhead"), AC-020, AC-021 (utility-per-token = OI-004), AC-033 (cost per successful outcome = OI-005), AC-037, AC-038, AC-039/040/041/042, AC-052. SEC: SEC-001..016 act as a precedence constraint (SPC and ROI never override a security check).

**Architecture components.** OI-001..005; SPC (extends OI-003, `architecture.md` lines 3722-3737; plane table line 3586 lists SPC under "Optimization Intelligence"); `NetOptimizationValue` accounting extension (not a component); Decision Explainability (§47.16). Upstream dependency: RE reconciliation must return CONSISTENT before OI-001 decides (`conventions.md` line 269; `architecture.md` §46.4). Sequencing: **P4** (`architecture.md` §36; `docs/implementation-plan.md` cites it).

**Interfaces/types.** INTF-002 types only: `OptimizationDecisionRequest` (§3.1), `OptimizationPlan` (§3.2 lines 350-419), `OptimizationStage`, `SkippedStage` (reason enum incl. `DO_NOT_OPTIMIZE`, line 465), `DecisionRationale`; INTF-003 `OptimizationModule` with `applicability()`/`estimate()`/`optimize()`/`validate()`/`rollback()`/`explain()`/`measure()`/`health_check()`; INTF-045 `ExplanationRecord`; INTF-070 SPC (the **only** OI-plane component with an operation signature: `check_latency_budget`, `check_compute_budget`, `report_overload_signal`, `get_current_depth_tier`); `NetOptimizationValue` and the 6-value `OptimizationDecisionOutcome` (§43.14). Gaps (SOURCE-STATED/DERIVED): no operation signature for OI-001..005; `OptimizationPlan` has **no tenant_id/organization_id field** (§3.2, and the Java record has none either; `OptimizationPlan.java` lines 36-88); `context.roi` for OI-004 has "NO HOME" (`interfaces.md` line 3127); `EscalationPolicy` undefined (`CORE-GAP-03`) and `FallbackStrategy` deferred (`CORE-GAP-04` resolved for `FallbackAction` by ADR-0007, but `OptimizationPlan.fallback_strategy` still deferred per `CORE-GAP-03`).

**Security/tenant boundaries.** SPC `security_stages_preserved` must always be true (`interfaces.md` line 4955-4959); a favorable cost/ROI signal never authorizes anything (EC-174, EC-148, SCN-TOOL-007 "Favorable Tool ROI Does Not Substitute for a Trust Decision"); OI decisions fail open to the unoptimized path unless that would skip a security check (`architecture.md` line 3735); `DO_NOT_OPTIMIZE` is not a security outcome. Tenant scope for decisions is carried only indirectly through `request_id`/`ControlPlaneRequest` (DERIVED from the absent field).

**Scenario / edge-case coverage (INFERRED, explicit-ID/phrase mentions).** Pattern: `OI-00[1-5]`, `OI.n`, "Cost-of-Optimization", "Decision Engine", "Depth Controller", "Outcome-Based Optimization", `DO_NOT_OPTIMIZE`, `OptimizationDecisionOutcome`. 35 entries (16 EC, 19 SCN): EC-019, 053, 065, 077, 080, 083, 091, 093, 127, 128, 135, 149, 152, 154, 155, 203; SCN-AUDIT-001, SCN-CACHE-004, SCN-CMP-014, 031, 043, 053, 054, 061, 067, 070, 073, 079, SCN-COST-004/005, SCN-NOPT-001/003, SCN-OPT-001/005, SCN-QUAL-003. Class: NO_DEFECT 14, DEFECT_FIXABLE 10, AMBIGUOUS 5, fp:SOURCE_CONFLICT 2 (EC-135, SCN-CMP-073), fp:AMBIGUOUS 1, fp:MISSING 1, fp:DUPLICATE 1, CONSISTENT 1. Open-class (not clean): EC-135, SCN-CACHE-004, SCN-CMP-031, 043, 070, 073, 079, SCN-COST-004, SCN-OPT-001, SCN-QUAL-003 (10). Anchors: EC-154 (`edge-cases.md` 5743-5776), SCN-NOPT-001, SCN-OPT-005 (optimizer skips every optimization), SCN-COST-004 (overhead inversion), SCN-CMP-067 (dynamic depth vs mid-task complexity change). Dedicated domains: SCN-OPT 9, SCN-NOPT 4 (domain counts re-derived from IDs). No SCN domain is dedicated to OI-003/OI-004/OI-005 specifically.

**Quality dimensions.** QG-010 Cost and QG-009 Latency (overhead and net value), QG-002 Task completion (OI-005 outcome), QG-001 Accuracy (quality-risk term). No QG-NNN governs the decision itself. `quality-gates.md` §6.2 outcome enum overlap unresolved (see 0.4).

**Dependencies.** CAP-A (complexity input to OI-003), CAP-H (quality term), CAP-J (verified costs: because every real ledger entry is `verified=false`, `NetOptimizationValue.verification_status` can never be VERIFIED from real P0 inputs; DERIVED from the S4-34 CAP-J finding), CAP-E/K (RE precondition; `REQUIRE_REVALIDATION`), CAP-I (SPC precedence over SGE/DGE/TMG/HAG/CIS), CAP-D (routing decisions it orchestrates), CAP-C (cache decisions). OI sits above every optimizing capability; none of those exist beyond P0 + one interim dedup.

**Related register / Architect questions / ADR / PO.** Register: SOURCE-GAP-EXECPLAN-40 (composition), row 105-107 (`CAT-*`), `CORE-GAP-03`, row 44 `AUD-A4` (three conflicting pipeline orderings, PO), D10-09 (shared metric definitions: OI-005 "successful outcome" and OI-004 "Context ROI" have concept-level definitions only, `EAIOC-documentation-decision-packet-20261218.md` lines 75, 146-150), `INTF-LEDGER-EXT` (`context.roi` NO HOME). S4-34 slice questions A1 (decision-record contract for a no-op / DO_NOT_OPTIMIZE and its relation to `OptimizationPlan`), A2. No ADR covers OI (ADR-0001..0006 PROPOSED, 0007 ACCEPTED, none OI-related). No dedicated PO decision row for OI exists (DERIVED: a PO question on "skip optimization vs skip inference" meaning would be new and is not registered by me).

**Implementation footprint (by read-only inspection).**
- Exists in documentation: yes (PS §33, ES §8, arch §14, INTF-002/003/045/070, §43.14, conventions §7.8-7.9).
- Partially specified: yes (types and lifecycle, no OI operation signatures, no formulas beyond the stated Expected Net Value).
- Implemented in repository: **only passive data types**. `core/schemas/OptimizationPlan.java` (explicitly "incomplete realization", Javadoc lines 10-25), `OptimizationStage.java`, `SkippedStage.java` (reason enum includes `DO_NOT_OPTIMIZE`, lines 21-33), `DecisionRationale.java`, `OperatingMode.java` (SYNC/ASYNC/HYBRID), `DecisionOwnership.java` (ADVISORY/ENFORCEMENT/EXECUTION_OWNERSHIP), `policy/context_policy/OptimizationPolicy.java` (field `optimizationDepth`, line 45). A unit-local decision-record carrier for one technique exists: `prompt_assembler/DuplicateBlockDecision.java`, `DuplicateBlockDecisionSink.java`, `DuplicateBlockEliminator.java`, `DuplicateBlockQualityGate.java` (TECH-004 interim, Javadoc says it is not INTF-007/ReversibilityRecord). **Not present:** any `intelligence/` package, OI-001..005 class, SPC, `NetOptimizationValue`, `OptimizationDecisionOutcome` enum, `OptimizationModule` interface (grep of `applicab|OptimizationModule|ModuleEstimate` in `main` hits only unrelated "not applicable" comments in `accounting/measurement` and `accounting/producer`).
- Tests exist: `core/schemas/OptimizationPlanTest.java`, `CoreSchemaEnumFidelityTest.java` (type shape only), `prompt_assembler/*` dedupe tests (`DuplicateBlockEliminationTest`, `application/DuplicateBlockActivationTest`, `DuplicateBlockIntegrationTest`). **Tests executed: NOT RUN.**
- Design-ready: **no** (no operation contract, P4, `CORE-GAP-03` open). Execution-authorized: **no**; no unit is authorized and none is registered for OI.

**Missing evidence.** Operation signatures for OI-001/002 (inputs: `OptimizationModule.applicability/estimate` outputs; outputs: `OptimizationDecisionOutcome` + `NetOptimizationValue`); a statement of which of "skip optimization" or "skip inference" OI-002 means; a depth-vocabulary mapping; tenant-scoped decision record; where P1-era modules record applicability before OI-001 exists; whether SPC is built with OI-003 or earlier.

**Exact next smallest action (DERIVED).** Architect answer to one narrow question: may a P1-era module's `applicability()/estimate()` result (INTF-003 types only) be recorded as a module-local decision record carrying `OptimizationDecisionOutcome` and a `SkippedStage`-shaped explanation, tenant-scoped, **without** OI-001 and without inventing OI-002's formula; plus resolution of the skip-optimization vs skip-inference meaning. No PO decision is needed for that question.

**12 dimensions.**

| Dimension | Status | One-line evidence |
|---|---|---|
| Product outcome | PARTIAL | Stated as "not spend more than it saves" (PS line 2188) and "no LLM call" principle (ES 2652), but "skip optimization" vs "skip inference" diverges (ES 2664 vs arch 14.2). |
| Requirements | COMPLETE | OBJ-005/009/023-026, AC-019/020/021/033/039-042 trace OI (ES 2561-2565, 2663-2664). Direct cite = existence only. |
| Architecture | PARTIAL | arch §14 and §47.4-47.6 specify purposes; sequencing P4; OI-003 vs SPC relation stated (line 3724) but depth vocabularies unmapped. |
| Interfaces | PARTIAL | INTF-002/003/045/070 and §43.14 exist; no OI-001..005 operation signature; `context.roi` NO HOME; `EscalationPolicy` undefined (`CORE-GAP-03`). |
| Security/governance | PARTIAL | SPC security-preservation invariant and EC-148/174 stated; `OptimizationPlan` has no tenant field; §49 identity owner unassigned. |
| Behavior (scenarios/ECs) | PARTIAL | 35 mentioned (INFERRED); 10 open-class, 10 DEFECT_FIXABLE; EC-135 and SCN-CMP-073 SOURCE_CONFLICT. |
| Evaluation | MISSING | No OI formula validation, no corpus, `NetOptimizationValue` cannot be VERIFIED from real entries. |
| Dependencies | MISSING | Needs CAP-A/H/J/E/K and an optimization to decide about; all absent or limited. |
| Decisions | PARTIAL | Register rows exist for adjacent items (44, D10-09, `CORE-GAP-03`); no decision on the skip-meaning tension. |
| Implementation footprint | PARTIAL | Only passive schema records plus a unit-local TECH-004 decision record; no OI class. |
| Operational readiness | NOT_APPLICABLE | Nothing to operate; the layer is a P4 design. |
| Verification plan | PARTIAL | EC-154 test line 5776, SCN-NOPT-001, SCN-OPT-005 text; no fixtures or formulas. |

**Classification: BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY.** Blocking rule applied: the mandatory contract for the layer (operation signatures, `EscalationPolicy`, tenant-scoped decision record, depth mapping) is unresolved and cannot be supplied without inventing content; OI-001..005 are P4 by source. A narrow sub-scope (module-local decision record) is a candidate "READY WITH EXPLICIT LIMITS" only after the question above is answered; it is not claimed now.

---

## CAP-N — Developer / coding-agent optimization (DA-001..025, integration feasibility tiers)

**Canonical name and source refs (SOURCE-STATED).** Developer-Agent Optimization Modules DA-001..025 (`architecture.md` §22 lines 1914-1946, "All 25 DA modules are mandatory first-class requirements"); Developer-Agent Model-Bound Pipeline (`architecture.md` §9 lines 585-631, runs "for every model-bound iteration, not only the first user request"); first-class status (`architecture.md` §5.1 line 330: "FIRST-CLASS PRODUCT REQUIREMENT"); Integration Feasibility Tiers FTR (`architecture.md` §47.10 line 3841; INTF-068, `interfaces.md` §43.6 line 4830); PS developer-agent module list (`...problemstatement.txt` from line 258); ES §4C and traceability; catalogue entries `docs/optimization-catalog.md` lines 717-1466 (schema-level); full algorithms for 7 of 25 in `docs/agent-optimization.md` (DA-009 line 291, DA-010 308, DA-013 325, DA-014 342, DA-018 359, DA-020 376, DA-021 393); priority dispositions `docs/implementation-plan.md` lines 302-330 (20 P1-equivalent, 3 P2, 1 P3, 1 P4; DA-007 P4; each tagged PROPOSED DEFAULT, itself "this catalog's own inference").

**User problem / outcome.** SOURCE-STATED: coding agents (Cursor, Claude Code, Copilot, Codex...) burn tokens on repository, terminal, diff and tool context; success only when cost/latency fall "without materially degrading patch correctness, test success, task completion, security, or developer experience" (`architecture.md` §9 caution, lines 625-628); success metrics listed (lines 617-624). DERIVED: a coding agent's every iteration is optimized without breaking patches or leaking repo content across tenants.

**Governing IDs.** OBJ-001..014 broadly (OBJ-004, -006, -007, -010 especially), OBJ-030 (feasibility tier), OBJ-034 (content integrity), OBJ-031/032 (execution truth, concurrent mutation), OBJ-035 (anti-scope: Control Plane is not the IDE or the agent); AC-046 (declare tier), AC-047, AC-049, AC-051; NFR-002, -004, -007, -009, -011. SEC-011..016 for CIS/TMG on repo and tool content.

**Architecture components.** DA-001..025 (each maps onto a generic technique or component: DA-001 TECH-003, DA-005 TECH-011, DA-011 TECH-004, DA-013 TECH-020, DA-014/021 TECH-016/AL-006, DA-015 TECH-008, DA-022 CACHE types, DA-023 -> CL-004, DA-024 -> CL-003; `implementation-plan.md` 306-330); FTR; Context Dependency Graph CL-001; CIG/CIS/TMG/XEC for repo mutation. Common optimization core with adapters, not an optimizer per product (`architecture.md` §5.1 line 338).

**Interfaces/types.** INTF-024 `DeveloperAgentRequest extends ControlPlaneRequest` (`interfaces.md` §13.1 line 1709), INTF-025 `CodingAgentLoopController` (§13.3 line 1855), §13.2 priorities, INTF-068 FTR (`declare_tier/get_tier/redeclare_tier`, `reachable_modules` bounds populated request fields; "silently continuing to claim the stale tier is prohibited", lines 4830-4862), INTF-026 MCP adapter. No module-specific interface per DA beyond INTF-003 `OptimizationModule`. `RequestType.DEVELOPER_CODING` is the only DA-related Java element.

**Security/tenant boundaries.** Repository, file and terminal content are externally sourced: CIS screening and TMG apply (`conventions.md` line 275); tenant-scoped repository map and caches; DA-024 invalidation is a "prerequisite for every coding-agent cache's correctness" (`implementation-plan.md` 329); EC-190 (module invoked outside declared `reachable_modules`), EC-136/137 (repository changes mid-execution), EC-073 (repo map stale after branch switch), SCN-CODE-011/012 (tier declaration, runtime degrade). The tenant/org scope contract for `ContextItem` is open (SOURCE-GAP-EXECPLAN-45; `-46..-53`).

**Scenario / edge-case coverage (INFERRED).** Pattern: `DA-0nn`, `reachable_modules`, "Feasibility Tier", `FTR`. 41 entries (15 EC, 26 SCN): EC-010, 073, 074, 075, 083, 097, 099, 135, 136, 137, 175, 187, 188, 189, 190; SCN-AGENT-004/005, SCN-CMP-002, 017, 020, 025, 037, 041, 046, 063, 074, SCN-CODE-001..007, 010, 011, 012, SCN-CTX-004, SCN-FILE-003, SCN-MEM-002, SCN-OPT-004, SCN-REQ-011. Class: NO_DEFECT 14, DEFECT_FIXABLE 9, AMBIGUOUS 5, CONSISTENT 5, fp:MISSING 3, fp:AMBIGUOUS 3, fp:SOURCE_CONFLICT 1, MISSING 1. Open-class (13): EC-010, 097, 135, 189, SCN-AGENT-004/005, SCN-CMP-020, 063, SCN-CODE-003, 006, 007, SCN-OPT-004, SCN-REQ-011. Dedicated domain SCN-CODE has 12 scenarios (SCN-CODE-008/009 are not matched by the ID pattern; they may concern the loop/edit topics, not checked). Register row 97 `AGENTOPT-DA-CONTRACTS` RESOLVED (three DA contract defects corrected; catalogue-only DA entries "not overclaimed").

**Quality dimensions.** QG-001 Accuracy/patch correctness, QG-002 Task completion, QG-005 Schema compliance (patches), QG-008 User satisfaction (developer acceptance), QG-009/010. Developer metrics: patch correctness, test pass rate, regression rate (`architecture.md` lines 617-624). No coding-specific QG exists.

**Dependencies.** CAP-B (pruner/dedupe/compression, DA-001/011/015), CAP-C (DA-022/024), CAP-E (DA-009/014/018/021, loop economics), CAP-F (DA-005..008, tools/MCP), CAP-G (DA-010), CAP-I (CIS/TMG/tier), CAP-P (CL-001/004), CAP-M (budgeting decisions); ADR-0005 (adapter pattern) PROPOSED; `ContextItem` contract (-45). The integration surface per platform "remains an architecture decision, not a problem-statement commitment" (PS lines 252-260).

**Related register / AQ / ADR / PO.** Rows 97 (RESOLVED), 105-107, `SOURCE-GAP-ARCH-02` (CIS/FTR mechanism narrowed, not closed, row 32 BLOCKED), D10-13 (provider roster), `SOURCE-GAP-EXECPLAN-45`, `-46..-53`, row 73 `RES-NATIVE-APPLICABILITY` (PO). No ADR for the coding-agent integration pattern (ADR-0005 covers providers only). No registered PO decision names which coding platforms to support first (DERIVED: such a choice is unmade and not in the register).

**Implementation footprint.** Exists in documentation: yes (25/25 catalogue entries, 7 algorithms). Partially specified: yes (18 of 25 DA modules have schema-level entries only; algorithms for DA-001..008, 011, 012, 015..017, 019, 022..025 are not in `agent-optimization.md`). Implemented in repository: **none** (grep `DeveloperAgent|developer_agent|CodingAgent|FeasibilityTier|DA-0` in `control_plane/src` returns no file; only the enum constant `DEVELOPER_CODING` in `core/schemas/RequestType.java`). Tests exist: none for DA/FTR (`RequestTypeTest` is not present; enum fidelity is in `CoreSchemaEnumFidelityTest`). Tests executed: NOT RUN. Design-ready: **no**. Execution-authorized: **no**.

**Missing evidence.** Per-platform integration surface evidence (research-gated, outside this task); contracts for the 18 catalogue-only DA modules; a repository/symbol `ContextItem` type; FTR placement decision.

**Exact next smallest action (DERIVED).** None before CAP-B/-P prerequisites: first obtain the `ContextItem`/tenant-scope approval (`EXE-P1.1.A` revision, N-5, DC-5), then design one DA module that is also its generic technique's P1 exemplar (`implementation-plan.md` §9.1 pairs TECH-003 with DA-001). Do not start with FTR or DA-007 (P4).

**12 dimensions.**

| Dimension | Status | One-line evidence |
|---|---|---|
| Product outcome | COMPLETE | First-class requirement and success caution stated (`architecture.md` lines 330, 625-628). |
| Requirements | PARTIAL | OBJ-001..014 and OBJ-030 apply; no DA-specific OBJ/AC except AC-046. |
| Architecture | PARTIAL | §9 pipeline and §22 table exist; per-platform mechanism is "an architecture decision" (PS 252-260). |
| Interfaces | PARTIAL | INTF-024/025/068 defined; no per-DA contract; `ContextItem` scope contract open. |
| Security/governance | PARTIAL | EC-190, SCN-CODE-011/012 and CIS/TMG rules exist; no runtime owner for tenant scope (§49). |
| Behavior (scenarios/ECs) | PARTIAL | 41 mentioned (INFERRED); 13 open-class. |
| Evaluation | PARTIAL | Metrics listed; no coding benchmark corpus, no local evidence. |
| Dependencies | MISSING | Needs CAP-B/C/E/F/G/I/P; nearly all absent. |
| Decisions | PARTIAL | Row 97 resolved; platform-priority and integration-pattern decisions unregistered. |
| Implementation footprint | MISSING | Only the `DEVELOPER_CODING` enum constant. |
| Operational readiness | NOT_APPLICABLE | Nothing implemented to operate. |
| Verification plan | PARTIAL | SCN-CODE-001..012 and EC text; no fixtures. |

**Classification: BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY.** Blocking rule applied: the shared context contract (`ContextItem` tenant scope, -45..-53) and the integration-surface architecture decision are unresolved; every DA module rides on capabilities that are themselves blocked (CAP-B, -C, -E, -F, -G, -I). No sub-scope is claimed ready.

---

## CAP-O — Layer 3 / P5 inference-serving optimization (INFOPT-001..011)

**Canonical name and source refs (SOURCE-STATED).** Inference / Serving Optimization Layer, P5 optional (`architecture.md` §26 lines 2336-2363; PS §42 line 2815; ES §17 line 1936; hardening H17/H18); catalogue index entries `docs/optimization-catalog.md` lines 1468-1540; elaboration `docs/inference-optimization.md` (INFOPT-001..011 in §6 lines 85-310, algorithms A-H §28 line 413, matrices §29-§31, gaps §35 line 704, readiness line 742). Eleven capabilities: prefix/KV-cache reuse, KV-cache compression, continuous batching, request scheduling, prefill optimization, decode optimization, speculative decoding, quantization, model replica selection, GPU utilization, inference queue management. P5 tier: `architecture.md` §36 P5 block.

**User problem / outcome.** SOURCE-STATED boundary: the Control Plane's role is "awareness, integration, routing, policy, and capability negotiation"; it "must NOT implement its own KV-cache engine, continuous-batching scheduler, speculative-decoding m[echanism]..." (`architecture.md` line 2342, H17). DERIVED outcome: when a provider or self-hosted stack exposes such features and they are net-beneficial and policy-compliant, EAIOC selects/negotiates them and measures their effect separately from its own context savings.

**Governing IDs.** AC-036 (distinguish context optimization from inference-serving optimization), OBJ-008, OBJ-013, OBJ-026, OBJ-035 (anti-scope), NFR-005 (provider independence), NFR-008; H17, H18 (six-category measurement ownership, `inference-optimization.md` §4 line 45, §19 line 334).

**Architecture components.** CAR (`architecture.md` §46.2.10) for capability detection; T0.1 Model Router (decision upstream); `ModelProfile` registry (INTF-014); provider adapters; `provider_hints` opaque map for negotiation; measurement namespace `inference_serving.*` (`inference-optimization.md` INFOPT-001 row, "Measurement Separation Requirement"). Control-plane algorithms A-H (capability detection, eligibility, net-value decision, adapter negotiation, measurement attribution, revalidation, fallback, DO_NOT_OPTIMIZE) in `inference-optimization.md` §28.

**Interfaces/types.** `ModelProfile` (`interfaces.md` §8.1 lines 1184-1233) carries only two P5-related flags: `supports_prefix_caching` and `supports_batch` (DERIVED: 2 of 11 capabilities have a profile field); everything else rides in `provider_hints: map<string, any>` (`SOURCE-GAP-INFOPT-01`: no negotiation-parameter schema). `interfaces.md` §32.4/§33 data flows. No INFOPT-specific interface.

**Security/tenant boundaries.** Replica/queue/batch capabilities create cross-tenant co-scheduling risk; `inference-optimization.md` §25 line 382 states governance precedence; tenant isolation applies to cache keys and to any shared queue (`conventions.md` §13.2). Stale capability metadata must produce a rejected dispatch, not silent degradation (SCN-MODEL-005, AMBIGUOUS).

**Scenario / edge-case coverage (INFERRED).** Pattern: `INFOPT-0nn`, `\bP5\b`, "Layer 3", speculative decoding, KV cache, quantization. 6 entries (1 EC, 5 SCN): EC-076, SCN-CMP-054, 055, 070, SCN-OPT-009, SCN-PROV-004. Class: NO_DEFECT 1, DEFECT_FIXABLE 3 (SCN-CMP-054, SCN-OPT-009, SCN-PROV-004), CONSISTENT 1, AMBIGUOUS 1 (SCN-CMP-070). `inference-optimization.md` §31 line 623 states 9 of 11 capabilities have "NOT AVAILABLE - collective validation only"; no capability-specific scenario exists. Dedicated domain: none.

**Quality dimensions.** QG-009 Latency, QG-010 Cost, QG-001 (quantization/speculative-decoding quality effect via the provider, not EAIOC), net-value rungs `PROPOSED METHODOLOGY` (`inference-optimization.md` §18 line 311).

**Dependencies.** CAP-D (router, `ModelProfile` registry, CAR, adapters; none exist beyond one `ExecutionPort` and an Anthropic adapter), CAP-J (separate measurement namespace), CAP-C (provider-native cache `CACHE-005` for INFOPT-001), CAP-M (net-value decision). Provider exposure facts: 9 of 11 capabilities are Unknown/Not exposed per `provider-matrix.md` §8 (cited by `inference-optimization.md` line 742 area, "Limitations"); evidence is a single 2026-09-17 fetch (`SOURCE-GAP-INFOPT-02`).

**Related register / AQ / ADR / PO.** Row 95 `INFOPT-P5-ALGO-CONSISTENCY` RESOLVED; rows 21-26 provider-evidence rows (BLOCKED, research-gated, row 22 `SOURCE-GAP-PROVMTX-02/-03/-04`); D10-13 provider roster/scope and native-alternative applicability (PO); ADR-0005 PROPOSED (adapter pattern). `SOURCE-GAP-INFOPT-01/-02` non-blocking. No Architect question specific to P5.

**Implementation footprint.** Exists in documentation: yes, thoroughly (11/11 entries, 8 algorithms, matrices). Partially specified: schema level only (no negotiation parameters). Implemented in repository: **none** (grep `INFOPT|speculative|KV|quantiz|replica|prefix_cache` over `control_plane/src` hits only a "speculatively" comment in `output_controls/ValidatedOutput.java` line 36). Adjacent but not P5: `providers/profiles/ModelPricing.java` etc. (pricing, tokenizer sources) and `providers/adapters/ExecutionPort.java` (a minimal single-attempt invoke; it carries opaque `provider_hints`). Tests exist: none for P5. Tests executed: NOT RUN. Design-ready: **no**. Execution-authorized: **no**.

**Missing evidence.** Provider exposure facts from capability/API pages (not pricing pages); the `ModelProfile` registry and CAR; negotiation parameter schema; a dedicated scenario per capability.

**Exact next smallest action (DERIVED).** None needed now. P5 is last-tier, optional and infrastructure-dependent; it should not be scheduled before CAP-D exists. If a handoff is wanted, the smallest item is registering a no-P5 default (INFOPT all treated DO_NOT_OPTIMIZE when capability unknown, which `inference-optimization.md` line 454 already states for UNKNOWN), i.e. documentation exists; no action.

**12 dimensions.**

| Dimension | Status | One-line evidence |
|---|---|---|
| Product outcome | COMPLETE | Role and non-goals stated (`architecture.md` 2336-2350, H17/H18). |
| Requirements | PARTIAL | AC-036 and OBJ-035 only; no dedicated OBJ per capability. |
| Architecture | COMPLETE | §26 plus `inference-optimization.md` §4-§28 detail boundary and algorithms. |
| Interfaces | PARTIAL | Only two profile flags; negotiation schema absent (`SOURCE-GAP-INFOPT-01`). |
| Security/governance | PARTIAL | Precedence stated (§25); no capability-specific tenancy design for shared queues. |
| Behavior (scenarios/ECs) | PARTIAL | 6 mentioned; 9 of 11 capabilities have only collective validation. |
| Evaluation | PARTIAL | Net-value ladder `PROPOSED METHODOLOGY`; no local data. |
| Dependencies | MISSING | CAP-D registry/router/CAR absent; provider evidence research-gated. |
| Decisions | PARTIAL | D10-13 open; P5 optional status itself is source-stated. |
| Implementation footprint | MISSING | No P5 code. |
| Operational readiness | NOT_APPLICABLE | Optional, infrastructure-dependent, nothing to operate. |
| Verification plan | PARTIAL | `inference-optimization.md` §31 coverage matrix; no fixtures. |

**Classification: BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY.** Blocking rule applied: prerequisite capability CAP-D (model profile registry, CAR, router) is absent and the negotiation-parameter schema is undefined; provider evidence is research-gated. Per source, P5 is optional and last; "not ready" is the expected state, not a defect.

---

## CAP-P — Retrieval (T1.12 / INTF-005, RAG) and Context Lifecycle Intelligence (CL-001, -002, -004, -005, -007; CL-003/-006 cross-referenced)

**Canonical name and source refs (SOURCE-STATED; T1.4 corrected to T1.12, see 0.2).** T1.12 Adaptive Retrieval / Top-K (`architecture.md` §11.9 line 946; PS §6.12 line 816; ES §7.12 line 902); Token-Aware Ranker (arch §11.8); RAG Interface INTF-027 (`interfaces.md` §15 line 1918); `ContextRetriever` INTF-005 (§5.2 line 654); Dependency Graph interface (§5.8 line 885); Context Lifecycle Intelligence (`architecture.md` §15 lines 1378-1507: CL-001 Context Dependency Graph 1380, CL-002 Freshness Scoring 1401, CL-003 Dependency-Aware Cache Invalidation 1419, CL-004 Reversible Optimization 1433, CL-005 Progressive Context Compaction 1450, CL-006 Hierarchical Memory 1468, CL-007 Session Phase Management 1491; PS §34 line 2259; ES §9 lines 1358-1491); catalogue TECH-005 Adaptive Top-K, TECH-006 Token-Aware Ranking (`optimization-catalog.md` lines 240, 270); session-phase values `agent-optimization.md` §8 line 465 (PROPOSED).

**User problem / outcome.** SOURCE-STATED: retrieve only what the task needs (adaptive Top-K, never fixed K for every query, `conventions.md` §24 anti-pattern; SCN-NOPT-002 "Fixed Top-K Never Applied Regardless of Query Complexity"); treat context as a dependency graph, not a flat list (`architecture.md` line 1380-1399); prefer freshness-aware selection and reversible, progressive compaction. DERIVED outcome: the right, fresh, authorized context at lowest token cost, with removed context recoverable.

**Governing IDs.** OBJ-001, OBJ-003, OBJ-004, OBJ-007, OBJ-014; AC-008 (adaptive retrieval), AC-021 (utility-per-token), AC-022 (freshness/version-aware selection), AC-023 (dependency-aware invalidation), AC-024 (reversible transformations), AC-025 (progressive compaction), AC-035 (session phase policies), AC-014; NFR-004; SEC-002/003 (tenant, deletion), SEC-001 (security-classified context never pruned); OBJ-015..022 for versioning (CVM).

**Architecture components.** T1.12, Token-Aware Ranker, T1.9 Pruner, T1.10 Deduplicator, T1.8 Compressor, T1.5 Soft Reset/Budgeter, CL-001..007, CVM, CIG, CEC, CIS (retrieved content is externally sourced: `conventions.md` line 275), DGE (deletion), `DA-003/012/017/024` for coding retrieval.

**Interfaces/types.** `ContextRetriever.retrieve/rerank/estimate_retrieval` with explicit `scope: TenantIsolationContext` and request fields `tenant_id`, `organization_id`, `security_context: SecurityContext`, `freshness_requirement` (`interfaces.md` lines 654-692); `ContextRetrievalResult` echoes tenant scope; INTF-027 `RAGPipeline` (7 operations, all scope-first) with `validate_freshness`, `FreshnessValidationResult` (action PROCEED/WARN/REJECT/REFETCH); `ContextItem` (§5.1 line 610; v1.4.0 gains `tenant_id`/`organization_id`); §5.8 dependency graph; `ReversibilityRecord` (§4.2; §22.3 line 2551). Gaps: `SecurityContext`/`AuthorizationContext` undefined (`SOURCE-GAP-EXECPLAN-43`, SOURCE-STATED in plan §38); `Entity` schema undefined (-42; the request carries `query_entities: Entity[]`); `ContextItem` tenant contract open (-45..-53).

**Security/tenant boundaries.** Retrieval is the principal cross-tenant leak surface: TS-5 "Retrieved items" rule (`interfaces.md` line 2863: the pair identifies the processing scope, "not a claim that the external source itself belongs to that tenant"); `check_data_access` authorization precedes retrieval (§21.2); EC-001/EC-214..222 and SCN-TSC-001..010; SCN-TEN-001 (cross-tenant retrieval blocked, NO_DEFECT); SCN-CMP-035 (retrieval set mixing authorized and unauthorized items, AMBIGUOUS). CIS screening before admission.

**Scenario / edge-case coverage (INFERRED).** Pattern: `CL-00n`, `T1.4`(none), `INTF-005`, "Adaptive Top-K", Dependency Graph, Freshness Scoring, Progressive Compaction, Hierarchical Memory, Session Phase. 35 entries (10 EC, 25 SCN): EC-011, 013, 022, 023, 024, 054, 120, 145, 173, 176; SCN-ADM-003, SCN-CMP-011, 017, 018, 035, 039, 048, 050, 059, 064, 069, SCN-CODE-001/002, SCN-CTX-002/004/005/006/010, SCN-FILE-003/004, SCN-MEM-003, SCN-NOPT-002, SCN-TEN-001, SCN-TOOL-003/006. Class: NO_DEFECT 16, DEFECT_FIXABLE 7, AMBIGUOUS 4, CONSISTENT 2, MISSING 2, fp:AMBIGUOUS 2, fp:MISSING 2. Open-class (10): EC-011, EC-120, SCN-ADM-003, SCN-CMP-011, 018, 035, 059, 064, 069, SCN-MEM-003. Dedicated domains: SCN-CTX 10, SCN-FILE 5, SCN-MEM 5 (domain C = RAG in the matrix traceability per `interfaces.md` line 1920 "Domain C").

**Quality dimensions.** QG-003 Retrieval quality (recall/relevance), QG-004 Factuality, QG-001, QG-002; freshness is a constraint not a QG dimension pending PO decision D10-11 (`QG-FRESHNESS-GATE`, row 78).

**Dependencies.** CAP-I (tenant/org scope, authorization), CAP-G (memory, CL-006, ESM/CVM versioning), CAP-B (budget, pruning, compression), CAP-A (entities/intent for query_entities), CAP-C (CL-003/DA-024 invalidation), CAP-N (coding retrieval). `ContextItem` contract is the shared blocker with CAP-B.

**Related register / AQ / ADR / PO.** SOURCE-GAP-EXECPLAN-43, -45, -46..-53, -41/-42; N-5 and DC-5 open (plan §19.2.13); D10-01 (scope for caches and remaining stores), D11-01 (memory operations scope, TS-3), D10-11 (freshness); rows 105-107; ADR-0002 PROPOSED (state store), ADR-0001 PROPOSED (cache store). `EXE-P1.1.A` revised note unapproved; `EXE-P1.1.B` blocked.

**Implementation footprint.** Exists in documentation: yes. Partially specified: yes (interface level; algorithms in `agent-optimization.md` for session phase; TECH-005/006 schema level). Implemented in repository: **none**. Grep over `control_plane/src/main` for `ContextRetriever|Retriev|RAG|DependencyGraph|compaction|ReversibilityRecord` hits only: `FreshnessRequirements.java` and `ControlPlaneRequest.freshnessRequirements`, `RequestType.RAG`, `OptimizationPlan.executeRetrieval`, and Javadoc comments in `LedgerCostReporter`, `BaselineRunner`, `DuplicateBlockDecision` (which states `ContextItem`/`ReversibilityRecord` "do not exist in `core/` yet"). No `ContextItem` Java type. Tests: none for retrieval/lifecycle. Tests executed: NOT RUN. Design-ready: **no**. Execution-authorized: **no** (no P1.x unit is authorized; `EXE-P1.1.A` needs a fresh human approval).

**Missing evidence.** Approved `ContextItem` closure (26 members) and TS-1..TS-10 enforcement owner; `SecurityContext` and `Entity` definitions; freshness semantics (D10-11); a retrieval corpus.

**Exact next smallest action (DERIVED).** The same unlocking item as CAP-B: Product Owner/Architect closure of N-5, DC-5 and `SOURCE-GAP-EXECPLAN-45` criterion (2), then the `EXE-P1.1.A` revised-note approval. CAP-P adds nothing separate until then.

**12 dimensions.**

| Dimension | Status | One-line evidence |
|---|---|---|
| Product outcome | PARTIAL | Adaptive-K and graph/lifecycle purposes stated (`architecture.md` 1380-1399); no standalone user outcome statement. |
| Requirements | COMPLETE | AC-008/021-025/035 and OBJ-001/003/004 map to T1.12/CL (ES 2557-2565). Direct cite = existence only. |
| Architecture | COMPLETE | §11.9, §15 specify purpose, signals and behavior; CL-007 included. |
| Interfaces | PARTIAL | INTF-005/027 scope-first, but `SecurityContext`, `Entity` undefined and `ContextItem` contract open. |
| Security/governance | PARTIAL | TS-5 and `check_data_access` stated; enforcement owner unassigned (§49, -46). |
| Behavior (scenarios/ECs) | PARTIAL | 35 mentioned (INFERRED); 10 open-class (4 AMBIGUOUS, 2 MISSING). |
| Evaluation | PARTIAL | Retrieval recall/quality metrics named; no corpus, no threshold. |
| Dependencies | MISSING | Tenant-scope contract, CAP-G, CAP-I all unresolved. |
| Decisions | PARTIAL | N-5, DC-5, D10-01, D11-01, D10-11 open. |
| Implementation footprint | MISSING | No retriever, graph or `ContextItem` type. |
| Operational readiness | NOT_APPLICABLE | Nothing implemented. |
| Verification plan | PARTIAL | SCN-CTX/MEM/FILE and EC text exist; no fixtures. |

**Classification: BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY** (Product Owner co-dependency: D10-01, DC-5, D11-01). Blocking rule applied: tenant isolation for retrieved context is a mandatory security issue with an unresolved contract; same reasoning as CAP-B and CAP-G, so the whole capability is blocked.

---

## CAP-Q — Benchmarking, rollout, regression, experimentation; and scaling, capacity, enterprise deployment/configuration

Two sub-records, recorded separately so a block on one does not hide the state of the other. The capability-level classification is the most restrictive of the two for each affected scope; it is not averaged.

### CAP-Q1 — Benchmarking, shadow/rollout, A/B, learning, regression (EL-001..005)

**Canonical name and source refs (SOURCE-STATED).** Benchmarking Framework (`architecture.md` §32 line 2576; PS §13 line 1449; ES §23 line 2125); Experimental Validation Matrix (§32.3 line 2591; ES §24 2143); Rollout Strategy six phases (arch §34 line 2635; PS §21 line 1719; ES §28 2216); Regression Testing (arch §35 line 2648; PS §22 1754; ES §29 2229); Optimization Experimentation and Learning EL-001 Shadow, EL-002 Controlled Rollout, EL-003 A/B, EL-004 Continuous Policy Learning, EL-005 Regression Detector (`architecture.md` §21 line 1856; PS §40 line 2733; ES §15 line 1848); INTF-030 `EvaluationFramework` (`interfaces.md` §18 line 2097); `docs/eval.md` (EL-001 line 111, EL-002 131, EL-003 153, EL-004 171, EL-005 189, gaps §43 line 537, readiness 575).

**User problem / outcome.** SOURCE-STATED: "Provide organization-specific benchmark evidence before production rollout" (OBJ-012); "detect when an optimization that previously produced savings stops producing net savings" (`architecture.md` line 2656). DERIVED: no optimization is turned on, kept on, or reported as a saving without local, independently measured evidence.

**Governing IDs.** OBJ-012, OBJ-026; AC-001, AC-003, AC-015, AC-017, AC-018, AC-029 (shadow/controlled rollout), AC-030 (A/B), AC-031 (regression detection), AC-033; NFR-001, NFR-013 (testability); EC-071 (savings stop), EC-072 (corpus unrepresentative), SCN-CMP-051/052/056/057.

**Components.** EL-001..005; benchmark corpus (arch §32.1: 11 corpus types); EvaluationFramework; Verifier Calibration Layer (evaluator calibration, `eval.md` §27-§28); CI/CD or GitHub Action deployment mode F (`architecture.md` §33).

**Interfaces/types.** INTF-030: `run_baseline`, `run_optimized`, `compare`, `report_regression`; `EvaluationRun` (`run_type {BASELINE, OPTIMIZED, SHADOW}`), `EvaluationComparison` (recommendation APPROVE/REJECT/INVESTIGATE; `evidence` PROPOSED), `EvaluationEvidence` (PROPOSED), `BaselineEvaluationRecord` (v1.0.11); **`RegressionReport` undefined** (`SOURCE-GAP-EVAL-01`, `interfaces.md` line ~2100 and `eval.md` §43). `OptimizationPolicy` fields `rolloutPct`, `shadowMode`, `maxRegressionDelta`, `minTaskSuccessRate` (no semantics: `SOURCE-GAP-EVAL-06`, row 85 PO).

**Security/tenant boundaries.** Baseline record carries `tenant_id` (`interfaces.md` P0 notes); shadow runs must not take actions or leak data across tenants (SCN-CMP-052: A/B groups diverging in tenant composition, NO_DEFECT); contamination and evidence integrity (`eval.md` §30, §32); SCN-CMP-051 shadow alongside a live policy change (CONSISTENT).

**Scenario / edge-case coverage (INFERRED).** Pattern (Q1): `EL-00n`, "Shadow Optimization", "Regression Detector", "Controlled Rollout", "A/B test", "Continuous Policy Learning", "benchmark corpus", "Benchmarking Framework". 12 entries (6 EC, 6 SCN): EC-005, 035, 040, 071, 072, 163; SCN-CMP-051, 052, 056, 057, 060, SCN-COST-004. Class: NO_DEFECT 5, CONSISTENT 2, AMBIGUOUS 2, DEFECT_FIXABLE 1, fp:MISSING 1, fp:AMBIGUOUS 1. `SOURCE-GAP-EVAL-05`: `EL-002`'s 1%-5%-25%-50%-100% progression has no dedicated validating scenario (SOURCE-STATED, `eval.md` §43). No dedicated domain.

**Quality dimensions.** All ten QG-001..010 appear in the comparison dimensions (arch §35 regression dimensions line 2653); QG-009/010 for savings; calibration QG via VCL; PO-owned semantics for `max_regression_delta` / `min_task_success_rate` (row 85).

**Dependencies.** Needs an optimized path to compare against a baseline: **none exists** beyond the P0 baseline substrate and one interim dedupe stage (TECH-004). Also CAP-J (verified costs), CAP-H (evaluator), CAP-M (net value), CAP-D (model/provider change as regression trigger), ADR-0003 CI/CD platform PROPOSED (`docs/adr/0003-ci-cd-platform.md` line 7).

**Related register / AQ / ADR / PO.** Row 85 `SOURCE-GAP-EVAL-06` (PO), row 98 `EVAL-ALGO-CONTRACT` PARTIAL (PO for `EvaluationComparison.evidence`), row 78 `QG-FRESHNESS-GATE` (PO), D10-10, D10-11, `SOURCE-GAP-EVAL-01..06`, row 82 `CAT-UNSOURCED-RANGES` RESOLVED, row 29 `E1/C-02 raw evidence` RESOLVED, `SOURCE-GAP-QUALGATE-01/02` narrowed not closed.

**Implementation footprint.** Exists in documentation: yes (eval.md Algorithms A-L §38 line 438). Partially specified: contract partially (RegressionReport absent; evidence member PROPOSED). Implemented in repository: **`run_baseline` only** — `benchmarking/BaselineRunner.java`, `BaselineObservability.java`, `NoBaselineMeasurementException.java`; `evaluation/BaselineEvaluationRecord.java`, `RunType.java` (BASELINE/OPTIMIZED/SHADOW enum only), `evaluation/MissingTenantIdException.java`. `BaselineRunner` Javadoc: `run_optimized`, `compare`, `report_regression` are "neither declared nor implemented, no stub" (HQ-3). The shipped CLI **refuses** `shadowMode=true` and `rolloutPct != 1.0` (`application/CliConfiguration.java` lines 196-199) and its report states "Staged rollout is not implemented." (`application/CliReport.java` line 60). `OptimizationPolicy` carries `rolloutPct`, `shadowMode` as data only (lines 74-75). A test-tree local measurement exists: `src/test/.../application/LayerOverheadExperiment.java` (REM-P0.6.C-02, deterministic, non-provider). Tests exist: `benchmarking/BaselineRunnerTest`, `BaselineRunnerIntegrationTest`, `BaselineTenantScopingTest`, `BaselineFailureRecoveryTest`, `BaselineObservabilityTest`, `BaselineTestFixtures`, `StubTechniqueCaller` (7 files). Tests executed: NOT RUN. Design-ready: partially (baseline only); for EL-001..005 **no**. Execution-authorized: **no**.

**Missing evidence.** `RegressionReport` schema; adopted `EvaluationComparison.evidence`; PO semantics for the two policy fields; a benchmark corpus and a representative workload; at least one optimization that can be compared.

**Exact next smallest action (DERIVED).** PO decision D10-10 (units, direction, scope, aggregation, promotion rule for `max_regression_delta`/`min_task_success_rate` and the `evidence` member) is the unlock for `compare`/`report_regression`; no code step is meaningful before one real optimization stage exists to compare.

| Dimension | Status | One-line evidence |
|---|---|---|
| Product outcome | COMPLETE | OBJ-012 and arch line 2656 state it. |
| Requirements | COMPLETE | AC-017/029/030/031 trace EL (ES §15). Direct cite = existence only. |
| Architecture | COMPLETE | §21, §32-§35 and eval.md §5-§12. |
| Interfaces | PARTIAL | INTF-030 defined; `RegressionReport` undefined; `evidence` PROPOSED. |
| Security/governance | PARTIAL | Tenant-scoped baseline only; shadow/A-B isolation unbuilt. |
| Behavior (scenarios/ECs) | PARTIAL | 12 mentioned; EL-002 progression has no scenario (-05). |
| Evaluation | PARTIAL | Methodology `PROPOSED DEFAULT - VALIDATE LOCALLY`; no corpus. |
| Dependencies | MISSING | No optimization to compare; ADR-0003 PROPOSED. |
| Decisions | MISSING | D10-10, row 85, row 98, D10-11 open. |
| Implementation footprint | PARTIAL | `run_baseline` + `RunType` enum; CLI refuses shadow/rollout. |
| Operational readiness | MISSING | No regression detector, no rollout control. |
| Verification plan | PARTIAL | eval.md §39-§40 coverage and algorithm tests text; baseline tests exist. |

### CAP-Q2 — Scaling, capacity, throughput, enterprise deployment modes and configuration (SC-001..008)

**Canonical name and source refs (SOURCE-STATED).** Enterprise Deployment Model, modes A-F: Python SDK/library, CLI, API/middleware service, drop-in at prompt assembly, agent-orchestration middleware, CI/CD or GitHub Action (`architecture.md` §33 lines 2620-2633; PS §20 line 1694; ES §27 line 2201); Configuration Requirements (arch §38 line 2712; PS §23 line 1774; ES §26 line 2193); NFR-008 Scalability, NFR-014; `docs/SCALING.md` (EAIOC-SCALING-001; SC-001..008 §46 line 351, algorithms A-L §39 line 273, source gaps §48 line 458, readiness line 494). SCALING's `SC-NNN` catalog is "this document's own synthesis" (`SOURCE-GAP-SCALING-05`, SOURCE-STATED).

**User problem / outcome.** SOURCE-STATED: "The design shall minimize changes to existing applications" (arch line 2633); support "high-volume enterprise traffic" (NFR-008); the Control Plane enforces its own budgets and degrades safely (OBJ-025). DERIVED: the product can be deployed in the mode the customer's app needs and stay within capacity and fairness limits.

**Governing IDs.** NFR-008, NFR-012 (configurability), NFR-014, OBJ-025, OBJ-032, AC-041, AC-049; ES §37/§38 cost and performance model (lines 2501, 2507).

**Components.** SPC (INTF-070), XEC (INTF-069), SGE (INTF-063), cache/provider/agent/P5/evaluation/observability capacity surfaces (SC-001..008), per-deployment-mode scaling profiles (`SCALING.md` §25 line 192), capacity testing methodology §32 line 245.

**Interfaces/types.** INTF-070 SPC and INTF-069 XEC (`SharedResourceRef` carries no tenant/organization: D10-04 `INTF43-GOV-SCOPE`); `OptimizationPolicy` (INTF-035) as the configuration carrier; `PerformanceBudget` tables (`interfaces.md` §31.1 line 3309); no capacity/deployment schema.

**Security/tenant boundaries.** Multi-tenant fairness and noisy-neighbor protection (`SCALING.md` §16 line 154); no multi-tenant fairness validation exists (`SOURCE-GAP-SCALING-04`); `INTF43-GOV-SCOPE` PO decision open; SCN-CMP-045 (one tenant's overhead spike must not affect another) fp:SOURCE_CONFLICT.

**Scenario / edge-case coverage (INFERRED).** Pattern (Q2): `SC-00n`, "SCALING.md", "horizontal scal", "scale-out", "Enterprise Deployment Model", `NFR-008`, `NFR-014`. 10 entries (7 EC, 3 SCN): EC-077, 146, 147, 148, 149, 150, 151; SCN-LAT-004, SCN-STATE-004, SCN-STATE-005. Class: NO_DEFECT 6, CONSISTENT 3, DEFECT_FIXABLE 1 (EC-146). No open-class. **SCALING.md states Domain AA concurrency scenarios (SCN-CONC-001, 003, 004, 005, 006) validate correctness only, not throughput or scale-out (`SOURCE-GAP-SCALING-01`).** Union with Q1: 22 entries (13 EC, 9 SCN; open-class 4: EC-005, SCN-CMP-057, SCN-CMP-060, SCN-COST-004).

**Quality dimensions.** QG-009 Latency, QG-010 Cost; QG-001/002 under degraded depth ("Scaling + Quality", `SCALING.md` §35 line 257).

**Dependencies.** CAP-K (XEC/ADR-0006), CAP-J (telemetry sink, ADR-0004), CAP-C (cache store ADR-0001), CAP-G (state store ADR-0002), CAP-I (tenancy), CAP-M (SPC/OI-003); ADR-0003 CI/CD platform PROPOSED.

**Related register / AQ / ADR / PO.** Row 76 `SOURCE-GAP-SCALING-06` RESOLVED ("scaling-document owner; measured figures remain separate": sizing model, formula, prerequisites defined, "quantities not definable"); `SOURCE-GAP-SCALING-01..05` non-blocking; row 59 C-05, row 61 Master Plan v0.5, row 62 (D-07, D-35..D-44, Requests A/B) PARTIAL; D10-04 (`INTF43-GOV-SCOPE`), D10-08/`ARCH38-CONFIG-HOME` (row 72 PARTIAL: configuration home needs Architect and PO policy defaults), ADR-0001/0002/0003/0004/0006 PROPOSED.

**Implementation footprint.** Exists in documentation: yes. Partially specified: sizing/methods yes, quantities no (`PROPOSED DEFAULT`). Implemented in repository: deployment **mode B (CLI)** only — `application/EaiocCli.java`, `CliConfiguration.java`, `CliReport.java` (loopback, in-memory, "not a production service" per the S4-34 CAP-L record), plus the Spring composition root `EaiocApplication`, `ControlPlaneConfiguration`. No SDK, no API service, no CI/CD action, no SPC, no capacity code, no autoscaling (grep `capacity|autoscal|horizontal|deployment` over `main` hits only `CliConfiguration`/`CliReport`, `OptimizationPolicy`, `BaselineRunner`, `OptimizationPlan` comment/Javadoc matches). Tests: `CliConfigurationTest`, `CliReportTest`, `CliExitCodeTest`, `CliRedactionTest`, `CliStreamTest`, `EaiocCliTest`, `PackagedCliIT`, `CompositionRootWiringTest`. Tests executed: NOT RUN. Design-ready: **no** (for anything beyond the existing CLI). Execution-authorized: **no**.

**Missing evidence.** Any measured throughput or capacity figure; a multi-tenant fairness validation; a decision on the configuration home (row 72); infrastructure ADRs.

**Exact next smallest action (DERIVED).** None for implementation. Register-level: close row 72 (configuration home) with D10-08 before any new configuration surface is added; scaling work waits on a second deployment mode existing.

| Dimension | Status | One-line evidence |
|---|---|---|
| Product outcome | PARTIAL | Deployment and scalability stated (arch line 2633, NFR-008) but no outcome beyond that. |
| Requirements | PARTIAL | NFR-008/012/014, OBJ-025; no throughput requirement value. |
| Architecture | PARTIAL | §33, §37, §38 and SCALING.md method; quantities `PROPOSED DEFAULT`. |
| Interfaces | MISSING | No capacity or deployment contract; INTF-069 lacks tenant scope. |
| Security/governance | PARTIAL | Fairness and precedence described; no validation (`-SCALING-04`). |
| Behavior (scenarios/ECs) | PARTIAL | 10 mentioned; no throughput scenario (`-SCALING-01`). |
| Evaluation | MISSING | No capacity test, no measurement. |
| Dependencies | MISSING | ADR-0001/0002/0003/0004/0006 PROPOSED. |
| Decisions | PARTIAL | Row 72, D10-04, D10-08 open. |
| Implementation footprint | PARTIAL | CLI mode B and a composition root only. |
| Operational readiness | MISSING | Single process, loopback, in-memory; no ops surface. |
| Verification plan | PARTIAL | SCALING §32 methodology and CLI tests; no load fixtures. |

**CAP-Q classification (most restrictive per affected scope, not averaged):**
- **Q1 experimentation, rollout, regression: BLOCKED BY PRODUCT OWNER DECISION** (D10-10/row 85, row 98 evidence member, D10-11) with an Architect co-dependency (`RegressionReport` undefined, `SOURCE-GAP-EVAL-01`). The existing P0 baseline-record scope is already assessed under CAP-H (READY WITH EXPLICIT LIMITS) and is not re-classified here.
- **Q2 scaling, capacity, enterprise deployment/configuration: BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY** (ADR-0001/0002/0003/0004/0006 PROPOSED, `INTF43-GOV-SCOPE`, row 72 configuration home). The existing CLI (deployment mode B) is READY WITH EXPLICIT LIMITS for local fixture use only, inherited from the S4-34 CAP-L record, not newly assessed.

---

## Summary table (for insertion beside the CAP-A..L summary)

| Cap | Capability | Classification | Primary blockers |
|---|---|---|---|
| CAP-M | Optimization Intelligence Layer (OI-001..005, SPC, net economics, decision explanation) | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | no operation contract for OI-001..005 (INTF-002 types only); P4; `CORE-GAP-03`; skip-optimization vs skip-inference tension (ES 2664 vs arch 14.2); no tenant field on `OptimizationPlan`; owner documented (EC-154 line 5759, `interfaces.md` §4.3), not contracted |
| CAP-N | Developer/coding-agent optimization (DA-001..025, FTR) | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | `ContextItem` tenant contract (-45..-53); per-platform integration surface undecided; 18 of 25 DA modules schema-level only; depends on CAP-B/C/E/F/G/I; no code beyond `RequestType.DEVELOPER_CODING` |
| CAP-O | Layer 3 / P5 inference serving (INFOPT-001..011) | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | CAP-D registry/router/CAR absent; negotiation schema undefined (`SOURCE-GAP-INFOPT-01`); 9 of 11 capabilities not exposed or unknown; research-gated evidence; optional last tier |
| CAP-P | Retrieval (T1.12, INTF-005/027) and Context Lifecycle (CL-001/002/004/005/007) | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY (PO co-dependency D10-01, DC-5, D11-01) | `ContextItem`/tenant scope; `SecurityContext`, `Entity` undefined; `EXE-P1.1.A` unapproved; no code |
| CAP-Q1 | Benchmarking beyond baseline, shadow, rollout, A/B, regression (EL-001..005) | BLOCKED BY PRODUCT OWNER DECISION | D10-10/row 85, row 98, `RegressionReport` undefined; no optimization to compare; CLI refuses shadow/rollout |
| CAP-Q2 | Scaling, capacity, deployment modes, configuration (SC-001..008) | BLOCKED BY ARCHITECT/TECHNICAL DEPENDENCY | ADR-0001/0002/0003/0004/0006 PROPOSED; `INTF43-GOV-SCOPE`; row 72; only CLI mode B exists |

None of the five is READY FOR DESIGN-TO-IMPLEMENTATION HANDOFF, and none was previously scored. Totals: with CAP-A..L, 12 classified + 5 now classified (CAP-Q split in two) = 17 records; 0 handoff-ready.

Implication for S1 (DERIVED): CAP-M confirms S1's central ambiguity is real but misstated. The owner of "should we optimize or not" is documented (OI-001/OI-002 with module `applicability()`), but un-contracted and P4; S1's no-op slice can only record a deterministic, caller- or policy-declared "no optimization applied" (no applicability decision made), unless the Architect answers the narrow question under CAP-M "next smallest action".

---

## Taxonomy coverage check: is any capability area still uncovered by CAP-A..Q?

Method: compared the section lists of PS (`...problemstatement.txt` headings, lines 9-3181 and the §32-§52 block), Engineering Spec (`##` list lines 77-3038) and `architecture.md` (`##` list lines 83-4056) against the CAP records, then grepped the S4-34 matrix for each candidate term.

**Uncovered (2 genuine gaps):**
1. **Batch / Asynchronous Optimizer.** `architecture.md` §13.5 (lines 1241-1259), PS §6.24 (line 1126), ES §7.24 (line 1188), catalogue TECH-019 (`optimization-catalog.md` line 658), P3 tier (`architecture.md` §36 "Batch optimization"), `batch_eligible` in `OptimizationPlan`, `supports_batch` in `ModelProfile`, EC-056 (interactive misclassified as batch-eligible), SCN-NOPT-004, SCN-CMP-047, SCN-OPT-004, `RequestType.BATCH`. The S4-34 matrix contains **zero** occurrences of "batch" (case-insensitive grep). CAP-O's "continuous batching" is a different thing (provider-side serving, INFOPT-003). Footprint: only the enum constant and a schema field (`OptimizationPlan.batchEligible`, `LatencyRequirements`/`ControlPlaneRequest`, `ExecutionPort` mention). Suggested home: a new CAP-R, or an explicit sub-record under CAP-D; classification not assessed here.
2. **Integration modes and Common Representation (adapter) layer.** `architecture.md` §5.2 (line 342: five modes: API/LLM gateway proxy, SDK/middleware, MCP-based optimization services, agent-harness integration, provider/platform integrations) and §5.3 (line 355: `AgentRequest`, `AgentContext`, `InstructionContext`, `RepositoryContext`, `ToolContext`, `RetrievalContext`, `ConversationContext`, `MemoryContext`, `AgentState`, `ModelPolicy`, `OptimizationPolicy`); PS lines 238-262 (product scope, one common optimization core with integration adapters, "not a separate optimizer for every agent product"). The matrix grep for "common representation", "integration mode", "AgentRequest" finds only an ADR-0005 reference (line 231). Partially touched by CAP-N (feasibility tiers) and CAP-L (CLI), but the product's entry surfaces (gateway proxy, SDK, MCP service) and the normalizing adapter layer have no record. This is the **ingress/adapter capability**: the layer that turns each agent product's traffic into the common request. Code footprint: `ControlPlaneRequest` and `AgentState`, `InstructionContext` in `core/schemas`; the CLI; nothing for gateway, SDK or MCP service.

**Considered and judged covered or intentionally not a capability (no new record needed):** Provider/Model Optimization Profiles (arch §25) -> CAP-D; reasoning/output control (§19) -> CAP-D/B; quality-constrained optimization (§20) -> CAP-H; cache economics (§16) -> CAP-C; tool execution optimization TE-001..006 (§17) -> CAP-F; agent loop/multi-agent AL/AR (§18) -> CAP-E; SGE/DGE/TMG/HAG/CIS/XEC/VCL -> CAP-I/J/K/H; SPC and operating model/decision ownership (§47.4-47.6) -> now CAP-M (SPC also touched in CAP-K/Q2); decision explanation (§47.16, INTF-045) -> CAP-M and CAP-J; success metrics (§40), cost/performance model (ES §37-§38), maturity model (§42), anti-patterns (§41), requirements traceability (§44), consistency checks (§45), reference research (§43) -> cross-cutting measurement and review inputs, not product capabilities (success-metric definitions are PO decision D10-09 inside CAP-J). Execution-state/dynamic execution (§46) -> CAP-E/G/K.

**Consistency note:** the S4-34 matrix's CAP-G title says "Memory, retrieval and state consistency" but its record covers memory and state only; retrieval proper is now CAP-P (T1.12/INTF-005/INTF-027). Recommend renaming CAP-G to "Memory and state consistency" when the matrix is next edited.

---

## S4-37 addendum: two late-found areas and a wording correction (documentation only)

Added after the S4-35 closeout review and the S4-36 analysis; nothing was run.

| Area | Sources | Assessment status | S3 dependency |
|---|---|---|---|
| **CAP-R Batch/Asynchronous Optimizer** | `architecture.md` §13.5 (interactive versus asynchronous separation; token, price, latency and throughput distinctions; caution against batching where freshness or latency is inappropriate); PS §6.24; ES §7.24; TECH-019; EC-056; `RequestType.BATCH` | **NOT ASSESSED for readiness** (no analyst readiness record). Assessed for S3 relevance only (S4-36 Part C.2, S4-37 handoff section 7) | **None.** TECH-004 and `architecture.md` §47.5 say SYNC; no source makes asynchronous deduplication mandatory |
| **CAP-S Integration modes and common representation layer** | `architecture.md` §5.2 (five modes plus the H08 feasibility-tier note) and §5.3 (eleven common types); PS lines ~238-262 | **NOT ASSESSED for readiness.** Assessed for S3 relevance only | **None.** Neither section says which mode carries S3. That S3 is reachable only through the in-process composition root is DERIVED from code (the CLI forces the stage off); it is not stated by §§5.2-5.3 |

Wording correction (H1): older text in this file and in the S4-34 matrix says no component owns the applicability decision. The accurate statement is: OI-001 and OI-002 are the documented owners of the decision whether an optimization runs (`architecture.md` §14.1-§14.2), but no implementable contract exists (`applicability()` is absent in code; no OI package). A stage-local applicability check is a proposal needing Architect acceptance (S3-A7, S3-A8); it does not replace the owners.

No capability in this inventory is READY FOR DESIGN-TO-IMPLEMENTATION HANDOFF; CAP-R and CAP-S add two NOT ASSESSED rows, so the NOT ASSESSED set is now CAP-R and CAP-S plus the other uncovered areas listed in the S4-34 matrix (§47.5-§47.7, §47.11, §47.13, §40, §42).

