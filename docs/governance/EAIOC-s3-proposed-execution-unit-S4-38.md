# EAIOC S3 Proposed Execution Unit — `REM-P0.5.B-01` (S4-38)

**PROPOSED — NOT REGISTERED — NOT EXECUTION-AUTHORIZED.** This file is a proposal for the Product Owner. It is not part of `docs/execution-plan.md`, registers nothing, authorizes no `Execute`, and applies no decision. The authoritative plan (v1.1.57) is unchanged; the reviewable amendment is the separate patch `EAIOC-s3-proposed-execution-plan-patch-S4-38.diff`.

## 1. Identifier (pending confirmation)

* **Grammar in force (SOURCE-STATED, plan §18.14.7 and the Q13 ID rule at plan line ~1588):** the only remediation grammar is `REM-P0.<n>.<letter>-<NN>`; `<n>.<letter>` names an existing registered unit and is a numbering anchor only; `<NN>` continues that anchor's sequence. No new grammar is invented.
* **Proposed ID: `REM-P0.5.B-01`.** Anchor: `EXE-P0.5.B` (Capability 5 Prompt Assembler minimal implementation, commit `f197fc7`), the unit whose delivered class `PromptAssembler` this work extends. Uniqueness: a search of `docs/`, `CLAUDE.md`, `control_plane/` and `.claude/` found no `REM-P0.5.B` identifier; the only `REM-P0.5.*` ID is `REM-P0.5.C-01`. The next free `<NN>` for anchor `P0.5.B` is `-01`.
* **Caveat (UNRESOLVED, a Product Owner governance decision, not an Architect one):** the REM grammar is a post-P0 remediation grammar, while context deduplication is a P1-tier technique (`conventions.md` §25; TECH-004). No source says whether a P1-tier interim stage may be registered under a `REM-` identifier. The plan used the same device once, provisionally, for `REM-P0.6.C-02` ("the REM prefix accepted provisionally for this registration only, no precedent", plan v1.1.26). Alternatives: (a) accept `REM-P0.5.B-01` provisionally on the same terms; (b) wait for a P1 `EXE-P1.*` unit (blocked: `EXE-P1.1.A` unapproved, `SOURCE-GAP-EXECPLAN-45`); (c) the Product Owner assigns another identifier. Allocation without editing the plan is safe only as a proposal, so the ID is **pending confirmation**.

## 2. Unit definition

| Field | Content |
|---|---|
| Title | Assembler-local duplicate-block stage: safety conformance (bypass, seed rule, truthful record) |
| Capability | Capability 5 (Prompt Assembler) extension; TECH-004 interim stage; not canonical T1.10; not INTF-007 |
| Bounded scope | make the existing default-off exact duplicate-block stage conform to: EC-003 bypass (S3-B-17), the instruction-integrity seed rule (S3-B-22, rule per S3-A5), a content-free decision record (S3-B-07; optional S3-B-08) and a truthful lifecycle wording (S3-B-18, documentation variant unless the Architect picks publication-after-gate); plus the tests and documentation items S3-B-01, -02, -11, -12a, -20, and the slice statement (S3-B-21) |
| Not in scope | everything under "Out of scope" in the narrow-slice design: near-duplicate, `ContextItem`, cache, batch, ledger changes, durable audit, default-on, trusted identity, tokenizer approval, any claim of savings |
| Decision prerequisites (all must be recorded before `Execute`) | Product Owner: P1 and S3-P2 decided; Product Owner approval of this registration and the plan amendment; the REM-prefix governance choice (section 1). Architect (human): S3-A1, A2, A3, A5, A6, A7 ruled (S3-A4 and A8 retained, not blocking). Governance: registration |
| Dependency on existing units | none unexecuted: depends only on approved `EXE-P0.5.B` code and the existing composition root (`REM-P0.6.C-01`); no prerequisite among the other registered units |
| Allowed code areas | M `prompt_assembler/PromptAssembler.java`, `DuplicateBlockDecision.java`, `DuplicateBlockDecisionSink.java`, `DuplicateBlockEliminator.java` (reason code only); T `prompt_assembler/*Test.java`, `application/DuplicateBlock*Test.java`, a new unit test for the CLI forced-off property map; docs `control_plane/prompt_assembler/ContextDeduplicationExperiment.md`. Only if the Architect chooses publication-after-gate: `AssembledPrompt.java`, `CentralExecutionLayer.java`, `ControlPlaneConfiguration.java` and their tests, and then the unit must say so before `Execute` |
| Prohibited changes | `pom.xml`; any other approved P0 class; `core/` types; the ledger, producer, gate or output controllers; `interfaces.md`, `architecture.md`, `conventions.md`, ADRs, the Problem Statement, the Engineering Specification; any enum value, event type or interface member not named in the approved design; `.vscode/settings.json` |
| Implementation sequence | 1. S3-B-01, S3-B-12a (tests; no behavior change). 2. S3-B-22 with S3-B-02 (seed rule, tests first then change). 3. S3-B-17 with BY tests. 4. S3-B-18 and S3-B-07 (and S3-B-08 if adopted). 5. S3-B-11, S3-B-20. 6. slice statement S3-B-21 in the unit's design record. One reviewable change per step. |
| Test, build and run requirements for the later authorized run | `mvn test` on the existing classes, then the new classes, then a full `mvn clean test` run from `control_plane/` (never delete `target/` by hand); record the exact counts; the full workspace count and the committed-tree count are reported separately if untracked tests exist; no benchmark, no provider call, no network |
| Acceptance criteria | the narrow-slice design matrix section 7 (BY-1..7, IP-1..10, LC-1..9, TS-A2..A4, TS-I1..I2, TS-K1..K3, TS-E1..E3, TS-F1) passes for the chosen rules; default-off preserved; CLI still cannot enable the stage; no log line, record `toString` or exception message contains request text; Sanitizer, admission, both budget gates and output controls unchanged; ledger entries stay `verified=false`; no savings claim anywhere |
| Evidence locations | the unit's commit and design record; test output; an AI Verification report; the Architect, Reviewer and Verifier roles per `eaioc-agent-orchestration` (evidence only, never approval) |
| Independent review criteria | Architect: conformance to the approved rulings; Reviewer: correctness, no content leak, no scope creep; Verifier: requirement-to-test trace for BY, IP, LC; a check that no frozen document or approved P0 class outside the allowed list changed |
| Rollback and recovery | unset the property (instant disable); revert the unit's commits by a new commit (no history rewrite); no persisted state exists to migrate |
| Security and failure obligations | fail-open on `RuntimeException` in the stage; fail-closed on identity, authorization, budget and assembler failures; never remove, reorder or modify protected text; bypass suppresses only this stage; no optimization claim without measurement |
| Stop conditions | any Architect or Product Owner prerequisite missing; a needed change outside the allowed areas; a test that cannot pass without changing a prohibited class; a finding that a protected instruction could be removed or reordered; a contradiction in the approved rulings; the stage found reachable from the CLI or a network surface |
| Registration state | **PROPOSED — NOT REGISTERED — NOT EXECUTION-AUTHORIZED** |

## 3. Human checkpoints that remain (this file supplies none)

(a) Product Owner decisions on P1 and S3-P2; (b) human Architect rulings on S3-A1, A2, A3, A5, A6, A7; (c) Product Owner approval of this registration and of the plan amendment (a separate plan version bump, which the patch does not make); (d) the exact unit-specific `Execute REM-P0.5.B-01` command. Approving the registration does not authorize execution; no chaining applies (plan §18.20.P).

## 4. Interaction with existing records

The stage's existing code was recorded in plan v1.1.30 as interim, non-canonical, research-maturity, default-OFF, unregistered and "NOT retroactive authorization". Registration under this unit would not make the earlier work approved; it would define the bounded change above. The final Reviewer-requested edits of the original work were never re-reviewed (plan line ~4847), which the unit's independent review must cover.

PRODUCT OWNER DECISIONS: AWAITING REVIEW — NONE APPROVED OR APPLIED.
