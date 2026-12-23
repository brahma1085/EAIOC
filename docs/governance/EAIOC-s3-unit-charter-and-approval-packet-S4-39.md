# EAIOC S3 Candidate Execution-Unit Charter, Classification Rationale and Product Owner Approval Packet — S4-39

**PROPOSED — NOT REGISTERED — NOT EXECUTION-AUTHORIZED.** A proposed identifier is not a registered unit. `docs/execution-plan.md` (v1.1.57) is unchanged; the amendment is the separate, unapplied patch `EAIOC-s3-proposed-execution-plan-patch-S4-39.diff` (supersedes the S4-38 patch of the same family). Supersedes `EAIOC-s3-proposed-execution-unit-S4-38.md` for scope and class; that file is kept as history.

## 1. Classification (what the plan actually says)

| Fact | Source | Effect |
|---|---|---|
| The only remediation grammar is `REM-P0.<n>.<letter>-<NN>`; `<n>.<letter>` is a numbering anchor on an existing registered unit; no new grammar may be invented | plan Q13 ID rule (~line 1588); §18.14.7 | `REM` is a closed grammar |
| `REM` units correct a `RECONCILED: GAP FOUND` on an executed unit, and §18.14.7 extended the mechanism once to a contract/design remediation of a blocking gap | plan §18.14.1-§18.14.4, §18.14.7 | the stage's defects (bypass non-conformance, a misleading log field, a seeding rule that can alter user intent) are conformance defects in code that lives in Capability 5's approved class |
| `REM-P0.6.C-02` (a measurement experiment, not a defect fix) was accepted **provisionally**, for that registration only, with no blanket naming precedent | plan line ~1787 (H-R1) | REM has been stretched once, by Product Owner acceptance |
| The only defined P1 units are `EXE-P1.1.A` and `EXE-P1.1.B`; every other `EXE-P1.*` identifier "is not a valid command" until atomized; P1 is otherwise un-atomized | plan §19, §19.2.1 | `EXE-P1.*` is not available for S3 without a plan amendment that atomizes a new P1 group |
| `EXE-P0.*` units: all six P0 capabilities are Gate-approved; no P0 unit remains | plan §18.14-§18.20; `CLAUDE.md` | `EXE-P0.*` is not available |
| Context deduplication (TECH-004) is a P1-tier technique; P1 features pass the validation matrix before default enablement; the stage is default-off | `conventions.md` §25 (~line 1572, 1582) | no default-on claim is made; the P1 gate applies before any default |
| The stage code was recorded in plan v1.1.30 as interim, non-canonical, unregistered, "NOT retroactive authorization" | plan ~line 4847 | no executed unit exists to remediate in the strict §18.14 sense |

**Conclusion (not a decision).** The plan does not decide the class. The work is, by purpose, **remediation and conformance of an existing, unregistered interim stage**, not delivery of the canonical T1.10 product capability; that makes the REM grammar the closest existing fit, but only by the same provisional acceptance the plan used for `REM-P0.6.C-02`. The alternative (`EXE-P1.*`) would require a plan amendment atomizing a new P1 group and engaging the `conventions.md` §25 validation-matrix gate, which is a larger decision than this slice needs. **This is a Product Owner governance decision.** Options: **(A)** accept `REM-P0.5.B-01` provisionally for this registration only, stating that it is a conformance remediation and not a capability delivery (recommended; fewest new governance claims; keeps the interim label of S3-P2); **(B)** atomize a new P1 group and use an `EXE-P1.<g>.<letter>` identifier (not recommended now: blocked by `EXE-P1.1.A` being unapproved for any `ContextItem` foundation, and it implies a capability delivery the approved boundary does not claim); **(C)** another identifier chosen by the Product Owner. Candidate ID under (A): **`REM-P0.5.B-01`**, anchor `EXE-P0.5.B` (Capability 5 Prompt Assembler minimal implementation, commit `f197fc7`); re-checked in S4-39: no `REM-P0.5.B` identifier exists in `docs/`, `CLAUDE.md`, `control_plane/` or `.claude/` other than the S4-38/S4-39 proposal files; the only `REM-P0.5.*` is `REM-P0.5.C-01`. The anchor reopens nothing and is not a finding that `EXE-P0.5.B` was defective.

## 2. Unit charter (under option A; carries over to B or C by changing only the identifier)

| Field | Content |
|---|---|
| Purpose | bring the existing default-off duplicate-block stage into conformance with EC-003 (bypass), SEC-001, the approved S3-P2 boundary and the S4-39 design requirements (instruction integrity and quoted protected text; no pre-admission saved claim), and add the guard tests that make the approved P1 limit checkable |
| Scope (backlog) | S3-B-23 (remove saved-named pre-gate fields), S3-B-22 and S3-B-02 (seed none and tests), S3-B-17 (bypass), S3-B-18 and S3-B-07 (documented lifecycle; content-free record), S3-B-24 (no-ingress guards), S3-B-01, S3-B-12a, S3-B-20; S3-B-21 as the unit's design-record statement; S3-B-08 optional |
| Exclusions | everything in the contract's out-of-scope list: near-duplicates, `ContextItem[]`/INTF-007, cache, batch or asynchronous mode, ledger changes, durable audit, default-on, trusted identity, tokenizer approval, any savings, quality, latency or cost claim, provider calls, network ingress |
| Prerequisites | P1 and S3-P2 approved (done, with limits); **human Architect rulings S3-A1, A2, A3, A5, A6, A7 recorded**; Product Owner approval of the plan amendment and of the class; the unit's own `Execute`; a clean tree apart from `.vscode/settings.json`; a passing baseline `mvn clean test` before the first change |
| Allowed code areas | M `prompt_assembler/PromptAssembler.java`, `DuplicateBlockDecision.java`, `DuplicateBlockDecisionSink.java`, and `DuplicateBlockEliminator.java` only if B-11 is kept; T the test classes named in the backlog and test specification; `control_plane/prompt_assembler/ContextDeduplicationExperiment.md`. Only if the Architect rules publication-after-gate: `AssembledPrompt.java`, `CentralExecutionLayer.java`, `ControlPlaneConfiguration.java` and their tests, declared before `Execute` |
| Prohibited | `pom.xml`; `core/` types; ledger, producer, gate, output controls and provider adapters; `interfaces.md`, `architecture.md`, `conventions.md`, ADRs, the Problem Statement, the Engineering Specification, the plan; any new enum value, event type or interface member not in an approved ruling; `.vscode/settings.json`; any network listener |
| Implementation steps | as the backlog's minimum build sequence; tests first; one logically complete commit per step, each pushed and verified |
| Test, build and run expectations (for the later run) | the 48-row specification; run the touched test classes, then a full `mvn clean test` from `control_plane/`; report the exact counts and, if untracked tests exist, the committed-tree count separately; no benchmark, no provider call, no network |
| Acceptance criteria | every ADD and MODIFY row passes; EXISTING rows still pass; default-off preserved; CLI cannot enable the stage; bypass suppresses the stage; protected text byte-identical and un-reordered; no field named for savings before admission; no request text in any log or default record; no ingress added; ledger entries stay `verified=false`; no savings claim anywhere |
| Evidence | commit hashes; test output; AI Verification report; Architect, Reviewer and Verifier reports as evidence only |
| Independent review | Architect: conformance to the human rulings; Reviewer: correctness, no leak, no scope creep; Verifier: requirement-to-test trace and a scope check that no prohibited file changed; the earlier final Reviewer-requested edits of the original stage were never re-reviewed (plan ~4847) and are in scope for this review |
| Rollback and recovery | unset the property (instant disable); revert by new commits (no history rewrite); no persisted state |
| Safety constraints | the slice statement carries two non-claims: egress is neither guarded nor claimed, and user text of a security-classified request is not protected from deduplication (root rule 6 not claimed for user content); fail-open only for `RuntimeException` in the stage; no mandatory-stage failure downgraded; protected text never an input to removal; no claim beyond a local candidate count |
| Stop conditions | a missing ruling or approval; a needed change outside the allowed areas; a contradiction between a ruling and the approved P1 or S3-P2 boundary; evidence that the launch path has network ingress (P1 stop: report the blocker, do not broaden P1); a protected instruction found removable or reorderable; an `Error`-class handling ruling absent |
| Registration state | **PROPOSED — NOT REGISTERED — NOT EXECUTION-AUTHORIZED** |

## 3. Product Owner approval packet for the plan amendment

**Decision requested (one choice, one document):** approve, change or reject the amendment in `EAIOC-s3-proposed-execution-plan-patch-S4-39.diff`, and choose the class: (A) `REM-P0.5.B-01` provisional (recommended), (B) atomize a P1 group, (C) other identifier.

**What approval would do:** adopt the patch as plan text in a separate, version-bumped plan revision (the bump is not made by the patch); register the unit as **REGISTERED / NOT EXECUTED** with this charter's scope, exclusions, prerequisites, stop conditions and acceptance criteria.

**What approval would not do:** it would not authorize execution (a separate explicit `Execute <id>` is required and nothing chains); would not record any Architect ruling; would not approve a tokenizer, an ADR or a gate; would not make the stage default-on, canonical or production-ready; would not close any register row or source gap; would not establish a naming precedent (if option A: same H-R1 terms as `REM-P0.6.C-02`); would not widen P1 or S3-P2.

**What still has to happen afterwards:** the human Architect rulings; then the unit-specific `Execute`.

PRODUCT OWNER DECISIONS: P1 AND S3-P2 APPROVED WITHIN RECORDED LIMITS; PLAN-AMENDMENT AND UNIT-CLASS DECISIONS PENDING.
