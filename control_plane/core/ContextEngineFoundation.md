# `EXE-P1.1.A` — Context-Engine Typed Foundation: Contract & Design

> **REVISED A ARTIFACT — NOT YET APPROVED.** This is the revision of the note first committed at `9fa58f8`, rewritten against the corrected contracts committed at `a432a32` (`interfaces.md` v1.4.0, `conventions.md` 1.2.0, `architecture.md` Rev 1.4 §49, plan v1.1.19). **It has not received a fresh human approval.** The human approval recorded at `9fa58f8` was given against the *pre-correction* closure (a 24-member `ContextItem`) and **does not carry over**: this note's closure (26 members) and several of its decisions differ from the approved version (see §0). The decisions DC-5, the AP-1 extension, the DC-1 extension and the test-set extension are recorded here as **human-directed owner decisions of 2026-10-26**, and AP-3 and AP-5 are reaffirmed by owner direction (§0.3); **none of that approves the revised note as a whole**. A fresh, full `Approve EXE-P1.1.A` is required before this revision can be treated as approved (plan §19.2.9, decision G9). This revision does not authorize `EXE-P1.1.B`, records no approval on the human's behalf, and closes no source gap.

Per `docs/execution-plan.md` §19.2.3 (unit `EXE-P1.1.A`; human decisions D1–D4, §19.2.2; tenant-scope decisions G1–G7 and G9, §19.2.9). The contract-correction text is that of plan **v1.1.19**; the note was refreshed on 2026-12-02 against plan **v1.1.30** (§0.4); the governing version is now **v1.1.36**; v1.1.31 recorded the N-6 and DC-5 decisions, v1.1.32 reconciled that record, v1.1.33 made it more precise, v1.1.34 is a documentation consistency correction of it and v1.1.35 cleans up low findings on that correction. v1.1.36 records the human-approved R2 acceptance standard for criterion (2) of `SOURCE-GAP-EXECPLAN-45` (plan §19.2.9); the standard satisfies nothing, and criterion (2) stays NOT SATISFIED. In that history, v1.1.17 withdrew an unsupported tenant-isolation assertion and registered `SOURCE-GAP-EXECPLAN-45`; v1.1.18 explicitly authorized, for `EXE-P1.1.B`, the fixed redacted `ContextItem.toString()` of AP-5; v1.1.19 recorded Option E and corrected the authoritative contracts so that `ContextItem` carries `tenant_id` and `organization_id`. This is a **design and contract-closure note only**. It creates no Java source and no test. It decides no open human question: where the sources leave a material ambiguity it records the ambiguity, and where this revision proposes something the sources do not state it labels it as requiring human approval (§0.3). It is not an approval, and it does not authorize `EXE-P1.1.B`, which requires a genuine human `Approve EXE-P1.1.A` on **this revised** closure, a fresh passing `mvn clean test`, a working tree clean apart from `.vscode/settings.json`, and a separate explicit `Execute EXE-P1.1.B` (plan §19.2.9, "Conditions before `EXE-P1.1.B` is eligible"). `SOURCE-GAP-EXECPLAN-45` also remains open (narrowed), and plan §19.2.2 and §38 record that it keeps `EXE-P1.1.B` blocked; the §19.2.9 conditions list does not name its closure, and this note does not resolve that (§12). B also may not implement `ContextItem` identity-pair creation or blank-value validation before the platform-wide validation-alignment decision is recorded (§10.2.2; whether this makes `Execute EXE-P1.1.B` itself invalid, or lets B start and end `BLOCKED`, is not decided: plan §19.2.12). This summary is not the complete list of open items; that is §12.

Every schema block in §3 was extracted by line range from the live `docs/interfaces.md` v1.4.0, never retyped. Line numbers are those of the repository at commit `a432a32` (the unchanged contracts moved by a few lines because the correction inserted text above them). For the refresh, the five schema blocks, `SecurityClassification` and §1.12 were re-checked verbatim at `80d0952`: no authoritative contract document changed between the two commits.

**Decisions recorded (2026-12-02, plan §19.2.10–§19.2.14):** finding **N-6** is decided as a partial adoption: the tenant-scope contract is adopted in part, forward-looking and unimplemented (§8.8); some questions about what that adoption covers remain open (§12). **DC-5** is separately retained as the target definition, with a platform-wide alignment decision still required before any implementation unit creates or verifies `ContextItem` identity pairs (§10.2.2; DC-5 timing is undecided, plan §19.2.12). Neither approves this note.

---

## 0. Revision record

### 0.1 Approval status

| Item | Status |
|---|---|
| Note as committed at `9fa58f8` | Human-approved against the **24-field** `ContextItem` closure. Superseded by this revision for every purpose except history |
| This revised note | **Revised 2026-10-26, refreshed 2026-12-02; not approved.** Committing it is not approval. Needs a fresh full `Approve EXE-P1.1.A` |
| `EXE-P1.1.B` | Not executed; remains **blocked** (plan §19.2.9); the DC-5 alignment prerequisite also applies to it (§10.2.2; timing undecided, plan §19.2.12). This table states statuses only; conditions are in §11, open items in §12 |
| `SOURCE-GAP-EXECPLAN-45` | **Open (narrowed)** — not closed by this revision (closure criteria 2, 3 and 4 of plan §19.2.9 are unmet; criterion 2 is **NOT SATISFIED** since v1.1.20) |
| Finding N-6 | **Partial adoption decided** 2026-12-02: forward-looking; not implemented (§8.8). Coverage questions remain open (§12) |
| DC-5 | Retained as the target definition (separate decision); platform-wide alignment decision **not yet made**; it is a prerequisite of `EXE-P1.1.B`'s identity-pair creation and validation (§10.2.2) |

### 0.2 What changed against the version approved at `9fa58f8`

| Area | Approved at `9fa58f8` | This revision | Cause |
|---|---|---|---|
| `ContextItem` closure | 24 members | **26 members**: `tenant_id`, `organization_id` appended after `requires_authorization` (`interfaces.md` §5.1 L646–647) | `interfaces.md` v1.4.0, plan §19.2.9 |
| Members of the five new types | 44 | **46** (26 + 7 + 7 + 3 + 3) | the above |
| Tenant section (§8) and OPEN-1 | A recorded conflict; "no tenant field is added" | A recorded **contract** (`interfaces.md` §1.12, §27.3; `architecture.md` §49); carriage of the pair is distinguished from every enforcement role, none of which is implemented | G1–G7 |
| AP-1 | No blank-string validation | Unchanged for every other member. For the two new members only, "non-blank" is a **source** requirement (`interfaces.md` L646–647) and its validation is added as a **human-directed** extension; the meaning of blank is the human-directed DC-5 definition (§10.1 AP-1, §10.2 DC-5) | `interfaces.md` L646–647; owner decision 2026-10-26 |
| `ReversibilityRecord`, `ContentRange`, `ContextSource`, `CompressionInvariant`, `SecurityClassification` | Closure as approved | **Unchanged** — the live source did not change any of them (verified by diff of `9fa58f8..a432a32`) | plan §19.2.9 |
| Gap register (§12) | `-44`, `-45` | Adds `-40` (as a dependency) and `-46`–`-53` where their recorded definitions apply | plan §38 |
| Redaction (AP-5), AP-3, AP-2, AP-4, AP-6 to AP-8, DC-2 to DC-4, `compression_ratio` | As approved | **Preserved unchanged.** AP-3 and AP-5 are additionally **reaffirmed by owner direction (2026-10-26)** and were compared against the text at `9fa58f8` (§10.1). The only consequence for AP-5 is that its guarantee and test sentinels expressly cover the two new members (§11), which follows from AP-5's existing "no identifier" rule | G9; owner direction |

### 0.3 Decisions resolved in this revision (owner direction, 2026-10-26)

Every row below is a **human-directed design decision** or reaffirmation recorded by owner direction on 2026-10-26. None is a source requirement unless a source is cited next to it. They specify the **future** `EXE-P1.1.B` and are implemented nowhere. Recording them is **not** an approval of the revised note as a whole, which remains pending (§0.1).

| ID | Decision | Authority / status |
|---|---|---|
| **DC-5** (§10.2; the single authoritative definition, including the complete Unicode White_Space set and the examples of §10.2.1) | Meaning of "blank" for `tenantId` and `organizationId`: empty or entirely White_Space code points of the fixed set (U+00A0-only is blank); accepted values are preserved exactly. Language-neutral; **not** Java `String.isBlank()` | **Human-directed.** The source says "non-null, non-blank" (`interfaces.md` L646–647) but defines neither "blank" nor a whitespace set |
| **AP-1 extension** (§10.1) | Constructor rejection of null or blank `tenantId`/`organizationId` per DC-5, `IllegalArgumentException` whose message identifies the Java component name; no other field is affected | **Human-directed** extension; the non-null, non-blank requirement itself is **source** (L646–647) |
| **DC-1 extension** (§10.2) | `tenant_id` → `String tenantId` (component 25) and `organization_id` → `String organizationId` (component 26), appended after the unchanged first 24 components; 26 components in total | **Human-directed**, following the type-mapping convention (`conventions.md` §3.6) |
| **Test-set extension** (§11) | Future-B acceptance requirements for null/blank/NBSP/other-whitespace rejection, component-named messages, exact value preservation, identity sentinels in the redaction test, and the 26-component structure test; codes `BL` and `PV` | **Human-directed** acceptance requirements; no test is written or run by this revision |
| **AP-5 reaffirmed** (§10.1) | `ContextItem.toString()` returns exactly `ContextItem [REDACTED-CUSTOM]`; the guarantee covers the two identity components | **Human-directed**, reaffirmed; text compared with `9fa58f8` (unchanged except the explicit identity-component coverage) |
| **AP-3 reaffirmed** (§10.1, §10.3) | The approved field classifications are unchanged | **Human-directed**, reaffirmed; the AP-3 row and the §10.3 table are identical to `9fa58f8` apart from re-pointed line citations |

Every other previously approved decision (AP-2, AP-4, AP-6 to AP-8, DC-2 to DC-4, `compression_ratio` unenforced) stands exactly as approved at `9fa58f8`, subject to the fresh approval of this revised note.

### 0.4 Revision history after the 2026-10-26 revision

The entries below are of different kinds: one refresh, one set of targeted corrections, later records of the N-6 and DC-5 decisions with their corrections, and one correction of the §11 acceptance wording. Each entry summarizes its edits and is not an exhaustive edit list.

**Refresh (2026-12-02; committed in `23c660e`).** The operator authorized refreshing and committing this revision within the existing `EXE-P1.1.A` scope. This is not an `Execute` and not an approval. No member, type, nullability, AP/DC decision or range rule was changed. Review follow-ups (last row below) made four small clarifications in §5, §10.3 and §11.

| Refreshed | Why |
|---|---|
| Plan references: governing version v1.1.30 | The plan advanced from v1.1.19. §19.2 differs from its `a432a32` text only by the v1.1.20 consistency-check records and the `-45` criterion-2 status; the §19.2.3 unit rows, D1–D4 and the G-decisions are unchanged |
| `SOURCE-GAP-EXECPLAN-40` description (§12) | A composition root now exists; the gap is still open |
| `SOURCE-GAP-EXECPLAN-45` and `-52` states (§0.1, §8.1, §12) | v1.1.20 status updates |
| Pending findings N-6 (new §8.8), N-5 and S-5 (§8.3, §8.4, §12) | Recorded by the plan at v1.1.20, after this revision was written |
| `SecurityClassification` call-site count (§7) | More tests exist |
| `SOURCE-GAP-EXECPLAN-44` wording (§9) and the interim TECH-004 work (new §13.1) | Context for later units only; no behavior is defined |
| §27.3 status banner quoted in §3.7 | Needed for N-6; the schema blocks of §3 are unchanged |
| Review follow-ups: §5.1 rows 25–26 now list the `NPD` code already required by §11; `ReversibilityRecord.confidence` citation corrected to L558 (§10.3); §11 diff-scope wording admits only `.vscode/settings.json` and states the A note stays unchanged; §11 `STRUCT` says which part reflection proves; §2, §8.3, §8.4, §12 and §14 wording | Architect and Reviewer findings of 2026-12-02 |

**Targeted corrections after commit `23c660e` (2026-12-02; documentation correction only; not an `Execute` or an approval).** Two corrections were made:
(1) the opening summary of the `EXE-P1.1.B` conditions now states that `SOURCE-GAP-EXECPLAN-45` remains open and that plan §19.2.2 and §38 record that it keeps B blocked, while the §19.2.9 conditions list does not name its closure;
(2) §8.4 now describes the tenant scope of `CompressionInvariant` separately: it inherits the enclosing request's pair, with the register's mechanism "Request-pair equality".
An independent Verifier assessed these two corrections: PASS WITH DOCUMENTED LIMITATIONS (§14). This paragraph and the §14 evidence wording were added after that assessment.

**Decision recording after commit `a1957e2` (2026-12-02, as recorded in plan v1.1.31 §19.2.10; documentation only; not an `Execute` or an approval of this note).** On the human owner's instruction:
(1) the N-6 decision is recorded (§8.8) and the places that described it as open are updated;
(2) the DC-5 decision and its difference from P0 validation are recorded (§10.2.2);
(3) the false statement in the DC-5 row that no existing P0 type has a non-blank rule is corrected (§10.2);
(4) the §8.8 statement of where the 2026-10-26 decisions are recorded is made accurate: the plan records part of them.
Review follow-ups of the same day removed two additions the human decision did not contain (a reading of "corresponding" and a condition before `Execute EXE-P1.1.B`), added an adoption-status sentence to §8 and narrowed the validator statement.

**Reconciliation (2026-12-02, plan v1.1.32 §19.2.11; documentation only; not an `Execute` or an approval).** On the human owner's further instruction:
(1) the restore rule is recorded as subject to N-5, replacing the earlier open question about the §49.7 `RESTORE_ORIGINAL` clause;
(2) the TS-5 source timing, which the v1.1.31 record omitted, is recorded with the invariant;
(3) the relationship of TS-1 to the still-proposed TS-8 is explained more fully;
(4) the DC-5 prerequisite is applied to `EXE-P1.1.B` (§10.2.2, §11);
(5) §8, §12 and §14 are aligned and list the cross-document finding.
Review follow-ups then recorded the DC-5 prerequisite in plan §19.2.5, marked a superseded sentence in plan §19.2.10, made the restore wording and one §8.8 sentence more exact, and added to §14 that the §49 statements are not enumerated.

**Precision correction (2026-12-02, plan v1.1.33 §19.2.12; documentation only; not an `Execute` or an approval).** The restore-rule wording now includes `security.md` `SC-016` and the other unqualified forms; the §49.7 "every other optimization fallback" wording and the DC-5 timing question are recorded as undecided (§8.8, §10.2.2, §12, §14); lagging version references are updated.

**Consistency correction (2026-12-02, plan v1.1.34 §19.2.13; documentation only; not an `Execute` or an approval).** The N-5 comparison gains the second sentence of the TS-8 generated-item row and the fallback-only-after-checks wordings; the `conventions.md` §13.11 fallback wording is recorded; the N-6 status wording of §14 and the open-item and blocker summaries are aligned with §12; DC-5 timing cross-references are added; two TS-5 source sentences and the status of `SOURCE-GAP-EXECPLAN-45` criterion (2) for `EXE-P1.1.B` are recorded as open human decisions; this history and the §1 source list are corrected. *[Added at v1.1.35:]* The v1.1.34 text had two rounds: an initial correction pass, assessed by the Reviewer and Verifier subagents (moderate and low findings), then further corrections within the same version, assessed again by both (no material or moderate finding; low findings remained). Verdicts and fingerprints of both rounds are in plan §19.2.13; neither assessment covers later text.

**Low-finding cleanup (2026-12-02, plan v1.1.35 §19.2.14; documentation only; not an `Execute` or an approval).** This history records the two v1.1.34 rounds; the §12 cross-document row separates the consistency finding from the open `conventions.md` §13.11 fallback question; version references are updated. The first assessment of the v1.1.35 text returned low findings only; they were corrected within the same version (§0.4 wording, line 5, §14, the plan's navigation pointer and two edit markers). Its verdicts and fingerprints are in plan §19.2.14.

**Acceptance-wording correction (2026-12-03; documentation only; not an `Execute` or an approval).** The §11 acceptance wording was corrected to remove the assumption that B could pass while the plan records `SOURCE-GAP-EXECPLAN-45` as blocking it. No execution-plan policy, closure criterion, contract, type, test or execution authorization changed. This note remains unapproved.

**Review corrections (2026-12-03; documentation only; not an `Execute` or an approval).** Two passes answered independent review findings. The first recorded the R2 dependency of criterion (2) on N-5 (line 5, §1, §12), moved two version pointers to v1.1.36 and clarified §11 on a premature `Execute` and on how gaps `-45` to `-53` are reported. The second added the R2 §7(d) and §5A.4 conditions to the §12 rows, marked "readiness assessment" (§11) as this note's own terminology and clarified the R2 section references (§1). No contract, type, test, AP/DC decision or eligibility condition changed. This note remains unapproved, and nothing here authorizes execution.

No member, type, nullability, count or the substance of any AP/DC decision changed in any of these revisions. Assessments named in §14 cover only the text they state; for assessments of the edits made after commit `a1957e2`, verdicts and fingerprints are not recorded in this note. The verdicts of the two v1.1.34 rounds are in plan §19.2.13, and those of the first v1.1.35 assessment in plan §19.2.14.

---

## 1. Sources re-read for this unit

The rows above the last two record the source reads of the revision and its refresh. The last two rows record reads made for the later records of 2026-12-02 and 2026-12-03 (§0.4); they are not part of the unit's original source inspection.

| Source | Section / lines | Used for |
|---|---|---|
| `docs/interfaces.md` (header **v1.4.0**) | §1.12 (L143–147); §2.1 tenant-scope note (L229); §2.2 (`ContextSource` L258–266, `SecurityClassification` L288–293); §4.2 (`ReversibilityRecord` L553–561, `ContentRange` L563–567); §5.1 (`ContextItem` L610–648); §5.5 (`CompressionInvariant` L804–809); §21.3 (`TenantIsolationContext` L2408–2414, guarantees 8–9); §22.3 (L2506); §23.4 (proposed events, L2570); §24.1 / §1.4 (versioning tension); §27.2; **§27.3 (Tenant Scope Contract, TS-1 to TS-10, L2743)**; **§27.4 (platform security audit capability, L2832)**; §36 (INTF-004 row, L3386); §37.2 | The five contracts, the corrected tenant-scope contract and its conformance register |
| `docs/architecture.md` (**Rev 1.4**) | **§49** (Trusted Identity and Tenant Scope Resolution, §49.2–§49.9; L4036) | The pre-pipeline responsibility, its non-assignment to any component, and the fail-closed rule |
| `docs/conventions.md` (**1.2.0**) | §2.1 (`core/schemas/`), §2.2 (dependency rules), §3.6, §5.1 (including the context-operation extension), §5.2–§5.5, §13.2, §13.3, **§13.11 (tenant scope verification, item identity, isolation failures)**, §16.2 | Package placement, type, range and null conventions, tenant and sensitive-content rules, isolation-versus-optimization failure |
| `docs/security.md` (1.1.0), `docs/edge-cases.md` (1.3.0, `EC-001`, `EC-028`, `EC-214`–`EC-222`), `docs/optimization-catalog.md` (1.0.1), `docs/cache-strategy.md` | Tenant-scope alignment text added by `a432a32` | Read to confirm no document adds a requirement on the five types beyond `interfaces.md` |
| `docs/execution-plan.md` **v1.1.19** (revision); re-read at **v1.1.30** (refresh) | §19.2 (all, including §19.2.9 and its v1.1.20 records and findings table), §18.12.1.B/.I, §18.12.3, §18.13, §18.14.9 (`-40` remediation), §38 `SOURCE-GAP-EXECPLAN-40`, `-44`–`-53` and the v1.1.20 status updates | Unit scope, stop rules, AHD-X-2 classification, tenant-scope decisions, gap statuses and pending findings |
| `docs/implementation-readiness-gate.md` | §26 (P1–P5 readiness boundary) | Non-claim of P1 readiness |
| `docs/interfaces.md`, `docs/conventions.md`, `docs/architecture.md`, `docs/observability.md` (range and redaction evidence) | `interfaces.md` §19.1 L2193, §21.4 L2452 (`RedactedContent.content`), §23.2 L2548; `conventions.md` §5.2 L457, §5.5 L472, §7.4, §13.3 L971; `architecture.md` §14.4 (L1330); `observability.md` L268–269 | AP-3 field classification (§10.3) and the AP-5 redaction format |
| `docs/optimization-catalog.md` | `TECH-004` Data Governance Constraints (L226) | Statement on cross-tenant deduplication |
| `control_plane/core/CoreFoundation.md` | D1–D7 | Type-mapping precedent (P0 `REM-P0.1.A-01`) |
| `control_plane/src/main/java/com/eaioc/controlplane/core/schemas/*.java` and `src/test/.../core/schemas/*Test.java` | `SecurityClassification`, `ControlPlaneRequest`, `AgentState`, `InstructionContext`, `QualityRequirements`; enum-fidelity and request tests | Existing realization and conventions |
| `docs/execution-plan-p1-steps.md` (non-operative; scoped by plan §19.2.1) | `AHD-X-2`, `P1-RB-OBS-11`, `-18`, `-26` definitions only | Names of the open questions. **No rule of that runbook is adopted by this note** |
| Later records: `docs/interfaces.md`, `docs/architecture.md`, `docs/conventions.md`, `docs/security.md`, `docs/edge-cases.md`, `docs/execution-plan.md` | `interfaces.md` §27.3 TS-4, TS-5, TS-8; `architecture.md` §49.2–§49.4, §49.7, §49.8; `conventions.md` §13.11, §16.2; `security.md` §16, §28 `SC-016`, Matrix 5; `edge-cases.md` `EC-214`, `EC-216`, `EC-217`; plan §19.2.2, §19.2.4, §19.2.5, §19.2.9, §38. The records themselves added plan §19.2.10 (**v1.1.31**), §19.2.11 (**v1.1.32**, also a sentence in §19.2.5 and §19.2.9), §19.2.12 (**v1.1.33**), §19.2.13 (**v1.1.34**) and §19.2.14 (**v1.1.35**). Read 2026-12-03: the R2 decision recorded in plan §19.2.9 (**v1.1.36**), namely R2 §5, R2 §5A and R2 §7 | N-6, N-5, TS-5 and B-blocker records (§8.8, §12) |
| Later records: JDK 25.0.1 `Character` documentation (installed `src.zip`) and P0 main classes `ControlPlaneRequest`, `CostLedgerEntry`, `OptimizationPolicy`, `ExecutionEntryIdentity` | Blank-value checks | The DC-5 comparison of §10.2.2 (read, not executed) |

---

## 2. Preconditions (plan §19.2.5) and the regression baseline

| Precondition | Evidence (inspected, not assumed) | Result |
|---|---|---|
| Plan contains §19.2 with D1–D4 | Plan v1.1.16 at the original execution (blob `3105760b…`, commit `891db1e`); D1–D4 rows present. It has since been corrected to v1.1.17, v1.1.18 and **v1.1.19** (HEAD `a432a32`, verified for this revision), and later versions through v1.1.30 (§0.4) | Met |
| All six P0 Capability Gates approved | Root `CLAUDE.md` "Implementation status" records Gate P0.1–P0.6 human approvals (2026-09-23 to 2026-10-08); `docs/execution-plan-p0-steps.md` §20 lists each `Approve CAPABILITY-GATE P0.n` | Met |
| Reviewed runbook committed locally | `docs/execution-plan-p1-steps.md` blob `fb344b7e8b159e152ce44bed71b85defebe6eca2` at commit `4ae65fe` | Met |
| Working tree clean except `.vscode/settings.json` | `git status --short` listed only ` M .vscode/settings.json` before the original note was written, and again before this revision (branch `main`, HEAD `a432a32`, nothing staged) | Met |
| Local/remote divergence understood | At the original execution `main` at `891db1e` was 4 commits ahead of `origin/main` `2825c70da1d5e2f94c5b9d0515ec2b8d98e15619`, 0 behind (`git ls-remote`); documentation commits only; nothing pushed. Not re-queried for this revision | Met (historical) |
| Fresh `mvn clean test` green | Below | Met (historical) |

**Baseline run for the original `EXE-P1.1.A` (historical evidence; not re-run for the documentation-only corrections, for this revision or for its refresh — no Maven or test command was run for either; `EXE-P1.1.B` must run its own fresh baseline):**

| Item | Value |
|---|---|
| Command | `mvn clean test` |
| Working directory | `D:\GenAI\Practice\Tok_Agent\control_plane` |
| Environment | Java 25.0.1 (LTS), Apache Maven 3.9.9, Windows 11 |
| Run | 2026-10-26, 01:46:13 to 01:47:05 (+05:30); Maven reported total time 46.221 s |
| Result | `BUILD SUCCESS`, exit code 0 |
| Counts | Tests run: **193**, Failures: **0**, Errors: **0**, Skipped: **0** (27 test classes) |
| Environment/dependency failures | None. The log contains JVM `WARNING:` lines from Maven's own jansi/guava native-access use, and `ERROR`-level log lines emitted by `PolicyBudgetEnforcer` negative-path tests; both are expected test output, not failures |

At the time of the original A the count equalled the earlier recorded figure because the P0 test suite was then unchanged; it is recorded as a measurement of that session. The preconditions and baseline of this section were **not** re-verified at the refresh HEAD, and the suite has grown since.

---

## 3. Source contracts — verbatim from the live `interfaces.md`

### 3.1 `ContextItem` — §5.1 (INTF-004), L610–648 (26 members; the last two are new in v1.4.0)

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

### 3.2 `ContextSource` — §2.2, L258–266

```
ContextSource {
  source_id: string
  type:      enum { DOCUMENT, CODE_FILE, DATABASE, WEB, TOOL_RESULT, MEMORY, SUB_AGENT }
  uri:       string | null
  version:   string | null
  commit:    string | null
  branch:    string | null
  timestamp: ISO8601 string | null
}
```

### 3.3 `SecurityClassification` — §2.2, L288–293 (already realized in `core/schemas`; not re-created)

```
SecurityClassification {
  level:          enum { PUBLIC, INTERNAL, CONFIDENTIAL, RESTRICTED }
  contains_pii:   boolean | null
  pii_categories: string[] | null
  data_residency: string[] | null
}
```

### 3.4 `ReversibilityRecord` and `ContentRange` — §4.2, L553–567

```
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

### 3.5 `CompressionInvariant` — §5.5, L804–809

```
CompressionInvariant {
  invariant_type: enum { ENTITY, CITATION, CODE_SIGNATURE, SECURITY_CONSTRAINT,
                         API_CONTRACT, ERROR_LOCATION, TEST_EXPECTATION }
  pattern:        string | null
  description:    string
}
```

### 3.6 `interfaces.md` §1.12 — L143–147 (restated in v1.4.0; first paragraph unchanged)

```
### 1.12 Tenant Isolation

Every interface schema includes `tenant_id` and `organization_id`. No interface result may be shared across tenant boundaries.

A schema usage may omit the two fields only by **inheriting** a resolved scope from an enclosing schema or from an operation, and only when §27.3 records that usage with (a) the enclosing schema or operation, (b) its trusted scope source and (c) the enforcement mechanism of the inheritance. Conformance is decided per usage, never per type name. A usage that is not recorded, or whose inheritance is not enforceable, is **nonconformant**: a registered gap, not an exemption. A `tenant_id` or `organization_id` carried by a request or an item is a claim to be verified against the resolved scope (§27.3), never evidence of identity. The conformance register and the rules for context operations are in §27.3.
```

### 3.7 `interfaces.md` §27.3 — the rules that bear on the carried pair (TS-2, TS-4, TS-5), L2743 onward

These rows are the live text; the full section, including TS-1, TS-3 and TS-6 to TS-10, is read from the source and not duplicated here.

| Rule | Requirement (live text) |
|---|---|
| **TS-2** Equality | Identifiers are compared by exact, case-sensitive equality. Nothing is trimmed, case-folded, normalized, defaulted or inferred, and the organization is never inferred from the tenant. Both identifiers are non-null and non-blank wherever this section requires them. |
| **TS-4** Creation-only association | (a) A pair is set only when a new `ContextItem` is created, from the resolved scope or, for a derived item, from the common verified pair of its inputs. (b) The pair of an existing item is immutable: no component sets, replaces, repairs, defaults or restamps it to make it match the current request. (c) An item read from memory, cache, a checkpoint, a reversibility store or a handoff keeps the identity stored with it and is verified, not re-created. |
| **TS-5** Verification | Every input item is verified against the resolved scope before use. Every generated output item is verified before it is released or persisted. A collection containing one failing item fails as a whole. Merging items whose pairs differ is rejected. |

The status banner of §27.3 reads "**PROPOSED CONTRACT**, human-authorized documentation correction" and states: "This section specifies what must hold. It implements nothing." (the banner is unchanged; for the rules N-6 adopted, see §8.8; TS-10 is not among them). Its conformance register (TS-10) lists `ContextItem` (every usage) as **CARRIES**, with the verification mechanism TS-5.

---

## 4. Basis legend

Every row of §5 and every item of §10 carries one of these bases, so a source requirement is never confused with a convention or a human choice:

| Code | Meaning |
|---|---|
| **S** | Direct source requirement: stated by `interfaces.md` (field name, type, enum value, nullability, comment) |
| **C** | Established convention in a frozen document (`conventions.md`) |
| **P** | Type-mapping precedent in the existing, Gate-approved P0 realization (`core/schemas`, `CoreFoundation.md`) |
| **H** | Human-directed design choice (the owner's instruction of 2026-10-26). A choice, **not** a source fact, except where a source or convention is cited next to it. Approval of this revised note is still pending (§0.1) |
| **OPEN** | Undefined or contradictory in the sources; a human decision is required and this note does not make it (§12) |

Required-test codes (B, §11): **RT** round trip; **NR** null rejected; **BL** null or blank identity value rejected, per the DC-5 set, with a message naming the Java component (§10.2 DC-5); **PV** an accepted nonblank identity value is preserved exactly as received (§10.2 DC-5); **NA** null accepted; **RG** range check; **EF** enum fidelity; **DC** defensive copy and immutability; **NL** null `level` rejected; **NPD** no permissive default (structure check); **RD** redacted `toString`; **STRUCT** exact component list, no extra public member.

---

## 5. Field-by-field closure table

"Nullable in source" is exactly the presence of `| null` in the §3 block. A member without `| null` is non-nullable in the source (**S**). Directions **AP-n** and choices **DC-n** are defined in §10.

### 5.1 `ContextItem` (26 source fields; was 24 at `9fa58f8`) → record `ContextItem`

| # | Source field | Source type | Nullable in source | Basis | Proposed Java member | Required test |
|---|---|---|---|---|---|---|
| 1 | `item_id` | string | No | S; AP-1; DC-1 | `String itemId` | RT, NR |
| 2 | `content` | string | No | S; AP-1; AP-5 (never exposed by `toString`) | `String content` | RT, NR, RD |
| 3 | `content_type` | enum {TEXT, CODE, MARKDOWN, JSON, DIFF, LOG, TEST_OUTPUT, TOOL_RESULT, MEMORY, SEARCH_RESULT, PLAN} (11) | No | S; AP-1; DC-1; DC-4 | `ContentType contentType`, nested `enum ContentType` with exactly the 11 source constants in source order | RT, NR, EF |
| 4 | `token_count` | integer | No | S; C (§3.6, §5.2: integer, never float); DC-2 | `int tokenCount` | RT |
| 5 | `source` | `ContextSource` | No | S; AP-1 | `ContextSource source` | RT, NR |
| 6 | `source_version` | string | Yes | S; AP-1 | `String sourceVersion` | RT, NA |
| 7 | `commit` | string | Yes | S; AP-1 | `String commit` | RT, NA |
| 8 | `branch` | string | Yes | S; AP-1 | `String branch` | RT, NA |
| 9 | `timestamp` | ISO8601 string | Yes | S; C (§3.6); DC-3 | `Instant timestamp` | RT, NA |
| 10 | `last_verified_at` | ISO8601 string | Yes | S; C; DC-3 | `Instant lastVerifiedAt` | RT, NA |
| 11 | `freshness_score` | float | Yes | SOURCE-CONFIRMED RANGE (comment `0.0-1.0`, L626); C (§5.2); AP-3 | `Double freshnessScore`; when non-null must be within `[0.0, 1.0]` | RT, NA, RG |
| 12 | `relevance_score` | float | Yes | SOURCE-CONFIRMED RANGE (comment `0.0-1.0`, L627); C (§5.2); AP-3 | `Double relevanceScore`; when non-null must be within `[0.0, 1.0]` | RT, NA, RG |
| 13 | `utility_score` | float | Yes | SOURCE-DEFINED DIFFERENT SEMANTICS (L628 comment: "Composite: relevance x density x authority / cost"); no range enforced; **OPEN-2** (§10.3) | `Double utilityScore` | RT, NA |
| 14 | `information_density` | float | Yes | HUMAN DECISION REQUIRED (no source range; not a §5.2 category name); no range enforced; **OPEN-2** (§10.3) | `Double informationDensity` | RT, NA |
| 15 | `source_authority` | float | Yes | HUMAN DECISION REQUIRED (no source range; not a §5.2 category name); no range enforced; **OPEN-2** (§10.3) | `Double sourceAuthority` | RT, NA |
| 16 | `is_retained` | boolean | No | S; DC-1; DC-2 | `boolean isRetained` | RT |
| 17 | `is_compressed` | boolean | No | S; DC-1; DC-2 | `boolean isCompressed` | RT |
| 18 | `is_deduplicated` | boolean | No | S; DC-1; DC-2 | `boolean isDeduplicated` | RT |
| 19 | `compression_ratio` | float | Yes | HUMAN DECISION REQUIRED (§5.2 covers the "ratio" category, but the field's direction is undefined and a downstream document derives a before/after ratio; see §10.3); no range enforced by default; **OPEN-2** | `Double compressionRatio` | RT, NA |
| 20 | `recovery_reference` | string | Yes | S (comment: "CL-004: pointer for restoration"); AP-1 | `String recoveryReference` | RT, NA |
| 21 | `dependency_refs` | string[] | No | S (comment: "CL-001: IDs of dependencies"); AP-2; element nullability **OPEN-4** | `List<String> dependencyRefs` | RT, NR, DC |
| 22 | `confidence` | float | No | APPLICABLE CONVENTION (§5.2 "confidence" category; not documented otherwise in §5.1); AP-3 (AP-3c) | `double confidence`; must be within `[0.0, 1.0]` | RT, RG |
| 23 | `security_classification` | `SecurityClassification` | No | S; AP-4 | `SecurityClassification securityClassification` | RT, NR, NL, NPD |
| 24 | `requires_authorization` | boolean | No | S; AP-6 | `boolean requiresAuthorization` | RT, NPD |
| 25 | `tenant_id` | string | No (comment, L646: "REQUIRED; non-null, non-blank; set once at creation from the resolved scope (§27.3 TS-4); never restamped") | **S** (type and the stated non-null, non-blank requirement); **S** §27.3 TS-2 (exact, case-sensitive equality; no trimming, case-folding, normalization, defaulting or inference); AP-1 (extended); DC-5; DC-1 (extended). **New in v1.4.0** | `String tenantId` (component 25, after `requiresAuthorization`) | RT, NR, BL, PV, NPD |
| 26 | `organization_id` | string | No (comment, L647: "REQUIRED; non-null, non-blank; same rule; the pair is atomic and compared by exact, case-sensitive equality") | **S** (as row 25); the pair is atomic and the organization is never inferred from the tenant (TS-2). AP-1 (extended); DC-5; DC-1 (extended). **New in v1.4.0** | `String organizationId` (component 26, last) | RT, NR, BL, PV, NPD |

**Rows 25 and 26 carry the pair; they do not verify it.** The record type has no access to a resolved scope, so it cannot perform the TS-5 comparison. The constructor checks (null and DC-5-blank only) are presence validation of required data, in the same sense as AP-4's check of `securityClassification`. No row 25/26 member is compared against any scope, stamped, defaulted, derived, trimmed, case-folded or interpreted by the type (§8, §9). Nothing in `ContextItem` establishes that the pair it holds is the *correct* pair for the request being processed.

### 5.2 `ContextSource` (7 source fields) → record `ContextSource`

| # | Source field | Source type | Nullable in source | Basis | Proposed Java member | Required test |
|---|---|---|---|---|---|---|
| 1 | `source_id` | string | No | S; AP-1 | `String sourceId` | RT, NR |
| 2 | `type` | enum {DOCUMENT, CODE_FILE, DATABASE, WEB, TOOL_RESULT, MEMORY, SUB_AGENT} (7) | No | S; AP-1; DC-4 | `Type type`, nested `enum Type` with the 7 source constants in source order | RT, NR, EF |
| 3 | `uri` | string | Yes | S | `String uri` | RT, NA |
| 4 | `version` | string | Yes | S | `String version` | RT, NA |
| 5 | `commit` | string | Yes | S | `String commit` | RT, NA |
| 6 | `branch` | string | Yes | S | `String branch` | RT, NA |
| 7 | `timestamp` | ISO8601 string | Yes | S; C; DC-3 | `Instant timestamp` | RT, NA |

### 5.3 `ReversibilityRecord` (7 source fields) → record `ReversibilityRecord`

| # | Source field | Source type | Nullable in source | Basis | Proposed Java member | Required test |
|---|---|---|---|---|---|---|
| 1 | `original_content_ref` | string | No | S; AP-1 | `String originalContentRef` | RT, NR |
| 2 | `transformation_type` | string | No | S (a free string in the source; no enum); AP-1 | `String transformationType` | RT, NR |
| 3 | `removed_ranges` | `ContentRange[]` | No | S; AP-2; element nullability **OPEN-4** | `List<ContentRange> removedRanges` | RT, NR, DC |
| 4 | `reason` | string | No | S; AP-1 | `String reason` | RT, NR |
| 5 | `confidence` | float | No | APPLICABLE CONVENTION (§5.2 "confidence" category; not documented otherwise in §4.2); AP-3 (AP-3c) | `double confidence`; must be within `[0.0, 1.0]` | RT, RG |
| 6 | `recovery_pointer` | string | No | S (§22.3: "URI or content hash identifying the original"); AP-1 | `String recoveryPointer` | RT, NR |
| 7 | `expires_at` | ISO8601 string | Yes | S; C; DC-3 | `Instant expiresAt` | RT, NA |

### 5.4 `ContentRange` (3 source fields) → record `ContentRange`

| # | Source field | Source type | Nullable in source | Basis | Proposed Java member | Required test |
|---|---|---|---|---|---|---|
| 1 | `start_token` | integer | No | S; C; DC-2 | `int startToken` | RT |
| 2 | `end_token` | integer | No | S; C; DC-2 | `int endToken` | RT |
| 3 | `content_hash` | string | No | S; AP-1 | `String contentHash` | RT, NR |

### 5.5 `CompressionInvariant` (3 source fields) → record `CompressionInvariant`

| # | Source field | Source type | Nullable in source | Basis | Proposed Java member | Required test |
|---|---|---|---|---|---|---|
| 1 | `invariant_type` | enum {ENTITY, CITATION, CODE_SIGNATURE, SECURITY_CONSTRAINT, API_CONTRACT, ERROR_LOCATION, TEST_EXPECTATION} (7) | No | S; AP-1; DC-4 | `InvariantType invariantType`, nested `enum InvariantType` with the 7 source constants in source order | RT, NR, EF |
| 2 | `pattern` | string | Yes | S | `String pattern` | RT, NA |
| 3 | `description` | string | No | S; AP-1 | `String description` | RT, NR |

### 5.6 `SecurityClassification` (4 source fields) — existing, not modified, not re-created

| # | Source field | Source type | Nullable in source | Existing realization (read from the file) | Note |
|---|---|---|---|---|---|
| 1 | `level` | enum {PUBLIC, INTERNAL, CONFIDENTIAL, RESTRICTED} | **No** | `Level level`; **no null check** | See §7 |
| 2 | `contains_pii` | boolean | Yes | `Boolean containsPii` | Nullable, matches source |
| 3 | `pii_categories` | string[] | Yes | `List<String> piiCategories`; copied if non-null | Matches source |
| 4 | `data_residency` | string[] | Yes | `List<String> dataResidency`; copied if non-null | Matches source |

---

## 6. Closure result

- **Members:** 46 new source members (**26** + 7 + 7 + 3 + 3; was 44 at `9fa58f8`) in five new types, plus 4 members of the existing `SecurityClassification` (unchanged, not re-created). Recomputed from the live §3 blocks: `ContextItem` has 26 fields (the 24 previous ones plus `tenant_id`, `organization_id`); the other four new types and `SecurityClassification` are unchanged in the source.
- **Every member type is source-defined.** `ContextItem` depends on `ContextSource` and `SecurityClassification`; `ReversibilityRecord` on `ContentRange`; the remaining members are strings, integers, floats, booleans, ISO8601 strings and inline enums. **No member of the five contracts is undefined, and no member's definition is contradicted by another source**, so no deferral of a member is needed. The v1.4.0 correction removes the former inter-source tension about the *absence* of tenant members **for `ContextItem`**; it does not make the other four types carry the pair (§8.4) and does not make end-to-end isolation true (§8.3).
- **Enum values:** 11 + 7 + 7 reproduced exactly (the existing 4-value `SecurityClassification.Level` is referenced, not changed). No enum was added or changed by v1.4.0.
- **Not realized, deliberately:** no technique request or result type (`PruningRequest`, `DeduplicationResult`, `CompressionRequest`, …), no `TenantIsolationContext` or `AuthenticationContext` Java type (`SOURCE-GAP-EXECPLAN-53`), no `Entity`, `SecurityContext`, `AuthorizationContext`, `RetrievalContext`; none is authorized by plan §19.2.7.
- **Open items that remain open** (§12): **OPEN-1 / `SOURCE-GAP-EXECPLAN-45`** (narrowed, **open**; still blocks `EXE-P1.1.B`, does not block this note), **OPEN-2** (ranges of the remaining score-like members), **OPEN-3** (null-`level` permissiveness of the existing P0 class), **OPEN-4** (element nullability of the two list members), `SOURCE-GAP-EXECPLAN-44` (AHD-X-2), `SOURCE-GAP-EXECPLAN-40` (as a dependency), `SOURCE-GAP-EXECPLAN-46`–`-53` (unowned or undesigned enforcement work), the pending findings N-5 and S-5 and the cross-document finding, the DC-5 platform-wide alignment decision and DC-5 timing (§10.2.2), the §49 statement scope, the two TS-5 sentences and the `-45` criterion (2) questions. Finding N-6 is decided as a partial adoption (§8.8). §12 is the authoritative open-item register; this bullet only summarizes it.

---

## 7. `SecurityClassification` — inspection of the actual implementation

**Source:** `interfaces.md` §2.2 L288–293 declares `level` with no `| null` — non-nullable (**S**).

**Actual implementation (`core/schemas/SecurityClassification.java`, read in full):** a `record SecurityClassification(Level level, Boolean containsPii, List<String> piiCategories, List<String> dataResidency)`. Its compact constructor only copies the two nullable lists. **It performs no null check on `level`**, so `new SecurityClassification(null, …)` constructs successfully. All `new SecurityClassification(` call sites in the tree are in test code and pass a non-null `level` (re-checked at `80d0952`: 14 call sites in 13 test files; seven in six files when this unit was first written); no main-code site constructs it, and no test asserting behavior for a null `level` was found. The convention that "an unclassified item is treated as sensitive by default" (`conventions.md` §2.2, citing SEC-012) is consistent with refusing a classification with an absent level; it is cited as corroboration only, not as a mapping.

**Related existing behavior:** `ControlPlaneRequest` rejects a null `securityClassification` object but does not check its `level`; `AgentState`/`InstructionContext` likewise do not null-check their enum members (**P**).

**Can `ContextItem` enforce its own contract without modifying the P0 class? Yes (AP-4).**
- `ContextItem`'s compact constructor rejects (a) a null `securityClassification` and (b) a `securityClassification` whose `level()` is null, using only the public accessor of the existing type. The live contract confirms both are required (no `| null` on `ContextItem.security_classification` at §5.1 L642, nor on `SecurityClassification.level` at §2.2 L289). No existing P0 class is modified (plan §19.2.4 item 9).
- Checking only (a) would accept an item whose sensitivity level is absent, with no `UNKNOWN` value in the enum to represent it. That is a permissive representation of security classification and is not adopted.
- Modifying `SecurityClassification` is outside this unit's authority.
- This check validates **presence of required data**. It does not interpret the level, map it to authorization or retention, or take any decision from its value (§9).

**Kept as an unresolved issue (OPEN-3):** a `SecurityClassification` with a null `level` can still be constructed elsewhere in P0, including inside a `ControlPlaneRequest`. This note does not change that and does not claim to fix it. Whether a P1 unit may alter a Gate-approved P0 class is an open human question (plan §19.2.2).

`EXE-P1.1.A` is not blocked on this point. (`EXE-P1.1.B` has a separate block, `SOURCE-GAP-EXECPLAN-45` — still open, narrowed — plus the requirement of a fresh approval of this revised note and the other conditions of §11, including the DC-5 prerequisite; §0, §8 and §12.)

---

## 8. Tenant and isolation — the corrected contract, and what A and B do and do not do with it

**Adoption status of the rules cited below (see §8.8).** N-6 adopts only the §5.1 members, TS-1, TS-2, TS-4, the TS-5 verification invariant and the corresponding fail-closed requirements of `architecture.md` §49.2, §49.4 and §49.7. TS-3 and TS-6 to TS-10 remain proposed: where §8 cites those §27.3 rules, it reproduces proposed text. This says nothing about the standing of statements §8 cites from other documents (see the cross-document finding, §12).

### 8.1 Formal status

`SOURCE-GAP-EXECPLAN-45` (the conflict between `interfaces.md` §1.12 and the pre-correction §5.1) was addressed by a human-authorized contract correction — Option E, decisions G1–G7 and G9, plan §19.2.9 — committed at `a432a32`. The gap is **narrowed and remains OPEN** (plan §38): its closure criteria (2) the bounded consistency check of the correction (**NOT SATISFIED** at v1.1.20: two reports are recorded in plan §19.2.9 as evidence only, one ending UNABLE TO DETERMINE and one finding consistency gaps with an incomplete evidence record, and the human disposition is pending), (3) downstream alignment (`SOURCE-GAP-EXECPLAN-52`, "not complete") and (4) approval of this revised note ("not done") are unmet, and the specified enforcement is not implemented (`-46`–`-53`). It still **blocks `EXE-P1.1.B`**. It does **not** block revising this note. This note does not close, and does not claim to close, the gap.

### 8.2 What the live contract says about `ContextItem`

| Statement | Source |
|---|---|
| `ContextItem` carries two required members, `tenant_id` and `organization_id`: non-null, non-blank; "set once at creation from the resolved scope … never restamped"; the pair is atomic and "compared by exact, case-sensitive equality" | `interfaces.md` §5.1 L646–647; §27.3 TS-2, TS-4 |
| A schema may omit the two fields only by inheriting a resolved scope under a §27.3 register entry; conformance is decided per usage; a carried `tenant_id`/`organization_id` "is a claim to be verified against the resolved scope, never evidence of identity" | `interfaces.md` §1.12 (L143–147); §27.3 TS-10 |
| `ContextItem` (every usage) is registered **CARRIES**, with the mechanism TS-5 (verification), and "producer owners per origin: `-47`" | `interfaces.md` §27.3 TS-10 |
| Trusted Identity and Tenant Scope Resolution is a **logical, pre-pipeline** responsibility: not a `T0.x` stage, assigned to no existing component, fail-closed, never sheddable, and not an authorization decision. Its runtime form "must be separately designed and atomized" | `architecture.md` §49.2; `SOURCE-GAP-EXECPLAN-46` |
| No authentication field is added to `ControlPlaneRequest`; its `tenant_id`/`organization_id` are a *claimed* pair | `interfaces.md` §2.1 note (L229); plan G1 |
| Every context operation takes the resolved scope as an explicit `scope` input; an execution handle's `tenant_id` is only a tenant-only cross-check | `interfaces.md` §27.3 TS-3; plan G5 |

### 8.3 The roles are distinct — and none of them is realized by A or B

`conventions.md` §13.11 and `architecture.md` §49.3 keep five roles apart. This table keeps apart the roles that bear on this unit; propagation of the resolved scope has no row of its own and is covered with the context-operation scope checks (`architecture.md` §49.3; `-46`, dependency `-40`). "Realized by A/B?" is **No** for every enforcement role; the contract is specified, not implemented.

| Role | Contract source | Realized by A/B? | Owner / gap |
|---|---|---|---|
| **Trusted identity resolution** — resolve `(tenant_id, organization_id)` from authenticated identity and compare the request's claimed pair before content processing | `architecture.md` §49.2; TS-1, TS-2 | **No.** No resolver, no `AuthenticationContext` or `TenantIsolationContext` Java type | Unowned: `-46` |
| **Creation-time association of new items** — the pair is set once, from the resolved scope or the common verified pair of a derived item's inputs, by source-specific creators | TS-4(a), TS-7; `architecture.md` §49.4 | **No.** The record has no creation logic. Its constructor accepts whatever pair it is given; it does not "set" a pair | Owners not established: `-47` (memory-derived items additionally `-48`) |
| **Validation of existing items and records** — stored identity is verified, never re-created, repaired, defaulted or restamped | TS-4(b)(c), TS-5 | **No.** B's constructor checks presence and non-blankness only (AP-1, DC-5). It has no resolved scope to compare with | Unowned: `-53` |
| **Scope checks at context-operation boundaries** — explicit `scope` input; claimed pair equals scope; every input item verified before use | TS-3, TS-5; operation signatures in `interfaces.md` v1.4.0 | **No.** No context operation exists in Java | Unowned: `-53`, `-46`; composition dependency `-40` |
| **Validation of generated outputs before release or persistence** | TS-5, TS-8 | **No** | Unowned: `-53` |
| **Fail-closed handling of isolation violations** — reject; no partial result; discard an invalid generated output and reject; `EC-028` for cache; `RESTORE_ORIGINAL` never for an unverified or mixed original (the strength of this restore rule is worded differently across sources: pending finding **N-5**, open, human decision) | TS-8; `architecture.md` §49.7; `conventions.md` §13.11, §16.2; `EC-214`–`EC-222` | **No.** The only fail-closed behavior in B is the constructor's rejection of a malformed value of its own (an `IllegalArgumentException`); that is data validation, not an isolation outcome | Unowned: `-53` |
| **Audit** — by identity state; unresolved identity goes only to the platform security audit capability | TS-9; `interfaces.md` §27.4 | **No.** B emits no event and no log. The capability is specified, not designed | `-49` |
| **Ordinary optimization failure fallback** | TS-8 last row; `interfaces.md` §22.2 | **Not applicable** (no optimization exists in A or B). Contract: the fallback may apply **only** when the context has already passed every applicable TS-5 check; it is never a response to an isolation violation | — |

The four event types (`IDENTITY_RESOLUTION_FAILED`, `TENANT_SCOPE_MISMATCH`, `CONTEXT_SCOPE_VIOLATION`, `CACHE_ISOLATION_VIOLATION`) and the error semantics of `interfaces.md` §23.4 and §25.2 are **proposed and not registered** (`SOURCE-GAP-EXECPLAN-49`). This note does not treat any of them as an existing registered event, and B uses none.

### 8.4 Residual limitations — what the corrected contract does *not* give the five types

- **Only `ContextItem` carries the pair.** `ContextSource`, `ReversibilityRecord`, `ContentRange`, `CompressionInvariant` and `SecurityClassification` were **not changed** by v1.4.0, and this note adds no tenant member to any of them (plan §19.2.9 says they are unchanged; no source requires one). Per the §27.3 TS-10 register their status is usage-specific:
  - `ContextSource` in `ContextItem.source` and `SecurityClassification` in `ContextItem`: **INHERITS** from the enclosing item's pair, enforced only through that item's verification (TS-5) — which is not implemented.
  - `CompressionInvariant` in `PruningRequest` and `CompressionRequest`: **INHERITS** from the enclosing request's pair; the register's enforcement mechanism is "Request-pair equality" (for those requests, the claimed pair must equal the explicit `scope` input, TS-3 and TS-5) — which is not implemented.
  - `ContentRange`: **INHERITS** from `ReversibilityRecord.removed_ranges`; "conformant only to the extent the enclosing usage is".
  - `ReversibilityRecord` inside `PruningResult`/`CompressionResult`: **INHERITS** the result's pair. Inside `ContextMutation`, `ExecutionStateSnapshot`, `CheckpointRecord`: **NONCONFORMANT** for organization (execution-managed containers; `ExecutionHandle` carries tenant only; `-50`, which depends on `-40`). As a **standalone store** record (§22.3 recovery pointer): **NONCONFORMANT** — "a persisted record read under another scope cannot be verified at record level", and whether the record itself should carry the pair is an undecided question registered under `-51`.
  - **Consequence:** a standalone `ReversibilityRecord` or `ContentRange` realized by B carries no tenant or organization identity, and neither type has any verifiable tenant-isolation guarantee on its own. This note does not claim otherwise, and carrying the pair on `ContextItem` does not create such a guarantee for them. Execution-managed containers stay nonconformant for organization; behavior-bearing paths that need container-level organization verification stay blocked.
- **One further `ReversibilityRecord` usage is not in the register.** `OptimizationResult.reversibility_record` (`interfaces.md` §4.2 L536) is not named by the TS-10 `ReversibilityRecord` rows, and this note claims no conformance for it. §22.3 also speaks of a namespace keyed by `request_id`, while the record has no `request_id` member.
- **A carried pair is a claim, not a proof.** Even a well-formed, non-blank pair on a `ContextItem` says nothing about whether it is the *correct* pair. For retrieved items the pair "identifies the context-processing scope"; it "is not a claim that the external source itself belongs to that tenant" (TS-7). Memory-derived items are ineligible until `MemoryEntry` carries and verifies both identifiers (`-48`: migration and storage unimplemented). Per-item pair verification also could not detect a foreign item returned by a misconfigured store with the expected pair; isolation there would rest on `check_data_access` (pending finding **S-5**, a recorded coverage limit).
- **Partial identity conformance only.** The context-operation family still lacks `schema_version`, `timestamp` and the tracing fields (`SOURCE-GAP-EXECPLAN-51`); "carrying the identity pair and `request_id` is partial identity conformance. It is not full schema conformance, and no document or component may claim otherwise" (`interfaces.md` §27.3). Nothing in this note asserts full tenant-schema conformance of any type.
- **Versioning tension, kept visible and undecided.** `interfaces.md` §24.1 classes a required-field addition as MAJOR while §1.4 states additive fields are never breaking. The document version was raised to 1.4.0 and "the per-schema `schema_version` question is recorded as open (`SOURCE-GAP-EXECPLAN-51`), not decided". This note takes **no position** on whether the `ContextItem` change is breaking; no Java producer or consumer exists to migrate.
- **Item identifier scope.** `item_id` is unique only within one resolved scope (TS-6). B's `ContextItem` cannot enforce that uniqueness or any scope binding, so `item_id` has no scope meaning in B, and it keeps its approved source-only validation (AP-1: non-null, nothing more).

### 8.5 Consequence for this unit

A and B carry exactly the 26 §5.1 members. The two identity members get the same status as every other source-defined required member, plus the one source-stated validation (non-null, non-blank; DC-5). The types **compare nothing against a resolved scope, resolve no identity, stamp nothing, default nothing, trim or case-fold nothing, verify nothing and audit nothing**; B adds no constructor, factory, builder or default that would supply either value (the AP-6 structure test — exactly one canonical constructor, no static factory, no nested builder — already excludes any such supplier), no logging, and does not expose either value through `toString()` (AP-5). They therefore **claim no isolation property**. Plan §19.2.9 states the same boundary: "Fields and constructor checks do not deliver end-to-end isolation."

### 8.6 History carried forward

The v1.1.16 statement that isolation is "a caller and API-boundary concern for later units" (and the non-operative runbook's `TC-2`, `S-3`, `P1-RB-OBS-11` wording) remains **withdrawn**: no authoritative source established it, and this note does not adopt it. `docs/execution-plan-p1-steps.md` still carries that wording (drift tracked under `-52`) and was not edited.

### 8.7 Distinct from `AHD-X-2` / `SOURCE-GAP-EXECPLAN-44`

That gap concerns which items count as "security-classified" for root rule 6; the tenant-scope work concerns how items are associated with a tenant. They share no resolution; neither is closed or narrowed by the other, and `-44`, `-40` and `-43` are explicitly unchanged by plan §19.2.9.

### 8.8 Finding N-6 — DECIDED (2026-12-02): contract adopted in part, forward-looking; not implemented

**The finding (plan §19.2.9 findings table, recorded at v1.1.20, history):** "`ContextItem` §5.1 members "REQUIRED" versus §27.3 mechanisms "PROPOSED"" — class 4; disposition as then recorded, now superseded: "**PENDING FINDING** (human decision on contract adoption; no gap)". The human owner decided it on 2026-12-02; the plan records the decision at §19.2.10 (v1.1.31), reconciled at §19.2.11 (v1.1.32) and made more precise at §19.2.12 (v1.1.33) and corrected for consistency at §19.2.13 (v1.1.34), with low findings cleaned up at §19.2.14 (v1.1.35). This note records that decision; it did not make it. The partial adoption is approved; separate questions about its coverage and about related rules remain open (§12).

**What each source says.** `interfaces.md` §5.1 L646–647 marks both identity members "REQUIRED; non-null, non-blank; set once at creation from the resolved scope … never restamped". The §27.3 contract that gives those words their meaning (creation-only association, verification, equality) carries the status "PROPOSED CONTRACT", "implements nothing", and its responsibilities have no runtime design or owner (`-46` to `-53`).

**Four things kept apart (as they stood before the decision):**

| Kind | Content |
|---|---|
| **Stated by the contract text** (`interfaces.md` §5.1 L646–647) | The two members, their `string` type, "REQUIRED; non-null, non-blank", "set once at creation … never restamped", the atomic pair, exact case-sensitive equality |
| **Recorded decision and plan requirement** | Plan §19.2.9 **G7** (human decision, 2026-10-26): `ContextItem`'s two identity members are non-null and non-blank, equality is exact and case-sensitive. Those decisions "authorize documentation only", and N-6 was recorded afterwards (v1.1.20). The plan §19.2.3 `EXE-P1.1.B` row requires "rejection of a null, empty or blank `tenant_id` and `organization_id`, with no case-folding or trimming" |
| **Proposed mechanisms (the source's own status), not implemented** | The §27.3 mechanisms (TS-1 to TS-10) that resolve, assign and verify the pair; the §23.4 event types |
| **Proposed by this note (human-directed, pending approval)** | The meaning of "blank" (the DC-5 White_Space set), the exception type and component-naming message (AP-1 extension), the Java component names and order (DC-1 extension) and the test details |

The specifics of the 2026-10-26 owner decisions (§0.3), including the DC-5 code-point set, are recorded in this note; the plan records the blank-rejection requirement, the member order and the B tests (§19.2.3, §19.2.9). A fresh approval should cover them explicitly.

**N-6 — ADOPTED as binding, forward-looking target requirements:**

- the tenant identity members of `interfaces.md` §5.1;
- TS-1, TS-2 and TS-4;
- the TS-5 verification invariant only (below);
- the corresponding fail-closed requirements of `architecture.md` §49.2, §49.4 and §49.7. The rest of §49 is not adopted, and the decision does not enumerate the individual statements.

**Restore rule (N-5, open).** N-6 does not adopt the specific prohibition on restoring an unverified original, including the `RESTORE_ORIGINAL` part of the §49.7 sentence. The specific `RESTORE_ORIGINAL` rule remains subject to N-5. The source wording differs:
- "never", qualified to an unverified or mixed original: TS-8 closing sentence, `architecture.md` §49.7, `conventions.md` §13.11;
- "never" or "no", **without** that qualification: `security.md` `SC-016` (whose trigger covers every input and generated item), §16 and Matrix 5; `conventions.md` §16.2 and the §13.11 anti-patterns; `EC-214`, `EC-216`; the "Never" rows of TS-8, each for its stated condition;
- "not by default", followed in the same cell by a second sentence with no qualifier of its own: the TS-8 generated-item row reads "Not by default. The original is not restored". Whether the second sentence only restates the first or is an unqualified prohibition is not decided;
- restoration after an output violation only with an explicit human decision: `EC-217`;
- prerequisite for the fallback of an **ordinary** optimization failure (not an isolation violation), each in its own words: TS-8 last row, "may apply **only** when the context has already passed every applicable TS-5 check" ("Permitted under that condition only"); `architecture.md` §49.7, "only when the context has already passed every applicable isolation check"; `conventions.md` §13.11, "only to a context that has already passed every applicable scope check"; `conventions.md` §16.2 (T1.x row), "only on a context that has already passed tenant-scope verification". These four conditions are not treated here as equivalent. A text search found no wording in `security.md` or `edge-cases.md` that conditions a fallback on passing a TS-5, isolation or scope check; both do state other preconditions for fallback (`security.md` §3, "The request must already be authorized and policy-compliant"; `EC-114`, after security, authorization and policy are established);
- other related wording, not classified here: `security.md` §3 (fall back to the "unoptimized/original representation") and §29 Algorithm I ("restore to last known-safe state"); `interfaces.md` §22.2 (`RESTORE_ORIGINAL`, fail-open, for pruning, compression and deduplication, with no condition in those rows);
- recorded human decision, not a source contract: plan §19.2.9 **G6** says "no restoration of the original by default" for a discarded generated item, that `RESTORE_ORIGINAL` "never applies to an unverified or mixed original", and that an ordinary failure keeps its fallback "only on a context that already passed every applicable isolation check".

No formulation is chosen, the list is not claimed exhaustive, no source wording changed and no restoration behavior is implemented.

**`conventions.md` §13.11 on fallbacks (recorded, not decided).**
- On `RESTORE_ORIGINAL` it says, in its isolation paragraph, "`RESTORE_ORIGINAL` and every optimization fallback never apply when the original context is unverified or mixed-tenant", and separately lists "using `RESTORE_ORIGINAL` for an isolation violation" as an anti-pattern, without that qualification.
- On other optimization fallbacks: the same first sentence covers "every optimization fallback" under that condition, and the next sentence limits the ordinary-failure fallback to a context that has passed every applicable scope check.
- Independence: these are §13.11's own sentences, worded differently from §49.7 ("every optimization fallback", not "every other optimization fallback"), so what they say does not depend on how the §49.7 sentence is classified. Their origin is not independent: §13.11 cites ARCH §49 and INTF §27.3 as traceability, and states that none of it is implemented.
- Standing under the partial adoption: whether §13.11 is adopted, superseded, narrowed or excluded by N-6 is **not decided** (open decision 3 of plan §19.2.12). The cross-document finding (§12) stays pending, and its recorded examples do not name these fallback sentences. Plan §19.2.10 records that the N-6 decision does not withdraw or weaken any other statement of any document.

**§49.7, "every other optimization fallback" (unresolved).** The sentence "`RESTORE_ORIGINAL` and every other optimization fallback never apply to an unverified or mixed original context" follows the statement that an isolation violation fails closed. The decision did not enumerate individual statements, so whether the "every other optimization fallback" prohibition is among the adopted corresponding requirements is **neither adopted nor excluded** here and needs a human decision. It is a separate question from the approved partial adoption and from N-5.

**TS-5: invariant adopted, mechanism deferred.** Adopted: inputs and outputs used in `ContextItem` operations must not be accepted with missing, mixed or mismatched tenant identity pairs; identity verification fails closed when the applicable identity cannot be established; an operation must not silently infer, repair, normalize or substitute an identity pair. The TS-5 source timing is preserved: every input item is verified before use, and every generated output item before it is released or persisted. The operation-level mechanism, including how the resolved scope reaches an operation, depends on TS-3, which remains proposed: scope parameter propagation, operation coverage and signature-level enforcement must be resolved by the relevant design decisions before implementation. The invariant authorizes no invented scope-resolution mechanism. TS-5 is not fully executable or completely specified.

**TS-5: two source sentences, inclusion undecided.** The TS-5 row also says: "A collection containing one failing item fails as a whole. Merging items whose pairs differ is rejected." The adopted invariant does not restate either. Relationship, without inferring adoption:
- the invariant's "must not be accepted with missing, mixed or mismatched tenant identity pairs" bears on both, but does not say that the whole collection fails (rather than the failing item alone) and does not mention merging;
- adopted TS-4(a) sets a derived item's pair "from the common verified pair of its inputs", which bears on derived items but does not itself state that a merge is rejected;
- `architecture.md` §49.4 ("Inputs with different pairs are rejected") and §49.7 (a mixed-tenant collection "fails closed") are in subsections whose individual statements are not enumerated (below, §12);
- TS-8 ("return no partial result") and the TS-7 derived-items row ("inputs with different pairs are rejected") remain proposed; `EC-216` also says a valid subset is not processed;
- two recorded human decisions state these behaviors: plan §19.2.9 **G2** ("reject a merge of different pairs") and **G6** (a mixed collection "rejects the request with no partial result"). They authorize documentation only and are not adopted contract; how they bear on the 2026-12-02 partial adoption is part of the open decision below.

Whether the two behaviors are included in the adopted TS-5 invariant is an **open human decision**. No implementation may infer from the current wording that they are adopted. They are neither adopted nor excluded by this record.

**Remain proposed:** TS-3, TS-6, TS-7, TS-8, TS-9, TS-10, and `interfaces.md` §27.4 and §23.4. (The decision text attributes §27.4 and §23.4 to `architecture.md`, which has no such subsections; see plan §19.2.10, citation note.) TS-1 itself states that a missing, unresolvable or unequal identity is rejected before content processing. Its cross-reference to TS-8 remains in the source text; TS-8 remains proposed, the reference does not adopt it, and the adopted requirements are not a complete implementation of TS-8.

**§1.12 and TS-10.** `interfaces.md` §1.12 keeps its reference to the §27.3 register (TS-10). That reference does not mean TS-10 is adopted or implemented; the register statuses this note cites (§3.7, §8.2, §8.4) are reproduced from a proposed rule.

**Limits.** The decision is not retroactive to approved P0 code or the existing composition root. It does not establish that identity resolution, `ContextItem` creation, verification, audit, persistence or tenant isolation has been implemented. The §27.3 "PROPOSED CONTRACT" banner is unchanged. No source gap is closed, no unit is approved and no execution is authorized. DC-5 is a separate decision (§10.2.2).

**What it means for this note.** The two required, non-blank tenant members rest on adopted requirements; the other 24 `ContextItem` members and the other four types do not depend on N-6. This does not approve the note: `Approve EXE-P1.1.A` is still required.

---

## 9. `AHD-X-2` — scope preserved exactly (plan §19.2.6, `SOURCE-GAP-EXECPLAN-44`)

| Level | Within A and B? | What it means here |
|---|---|---|
| (i) **Carrying** the source-defined `security_classification` and `requires_authorization` fields verbatim | **Yes — the only thing in scope** | The records expose the two members exactly as supplied; nothing derives, defaults or reinterprets them |
| (ii) **Deciding** how root rule 6's "security-classified content" maps onto those fields | **No — open** | `SOURCE-GAP-EXECPLAN-44` stays open and blocks every later unit whose behavior depends on the mapping |
| (iii) **Implementing** authorization or security-enforcement behavior | **No** | No pruning, compression, deduplication, retention, eviction, authorization policy or any other semantic use |

The D3 non-blocking classification applies only while the units merely carry the fields. For B: **no method, constant or helper may interpret either field** (no `isProtected()`, no "classified" predicate, no threshold comparison on `level`), and **no authorization is inferred from field presence or from a boolean alone**. The presence check of AP-4 reads `level()` only to test for null; it is not an interpretation. A step that would require any interpretation ends the unit `BLOCKED` (plan §19.2.6). The redacted `toString` (AP-5) prints neither security field, nor either identity member (§8.5). The two identity members are likewise carried, not interpreted: no helper compares them with a scope or derives anything from their value. Downstream units must not assume the mapping is resolved or treat the existence of these carried fields as evidence of resolution.

**Dependency for later units (plan §19.2.6, verbatim in part):** `SOURCE-GAP-EXECPLAN-44` "blocks every later unit whose behavior depends on the mapping — in particular any unit that prunes, compresses, deduplicates, retains, evicts or otherwise treats items differently by security status. Such a unit ends `BLOCKED` until the mapping is recorded by an explicit human decision." It is therefore a prerequisite of any such later design. This note defines no pruning, deduplication or retention behavior.

`CompressionInvariant.invariant_type` includes a `SECURITY_CONSTRAINT` value (`interfaces.md` §5.5). It is recorded as relevant context for the open mapping; it is reproduced like the other values and implies no mapping and no behavior.

---

## 10. Design directions (AP-1 to AP-8) and design choices (DC-1 to DC-5)

**Authority.** AP-1 to AP-8 are **human-directed design choices (basis H)** supplied by the owner's instruction of 2026-10-26 and approved at `9fa58f8` against the 24-field closure; they are choices, not source facts, except where a source or convention is cited. **They are preserved unchanged in this revision** (plan §19.2.9, G9), except for the extension of AP-1 and DC-1 to the two new members and the new DC-5, which are **human-directed owner decisions of 2026-10-26** recorded in §0.3. **AP-3 and AP-5 are reaffirmed by owner direction (2026-10-26)**: their text was read from the note committed at `9fa58f8` and compared with this note; the AP-3 row and the whole §10.3 table are identical to the historical text once line citations are masked (the citations were re-pointed to `a432a32` line numbers), and the AP-5 row differs only by the added express coverage of `tenantId` and `organizationId`. DC-1 to DC-4 are the four previously unnumbered realization choices; their basis is stated in each row. The previous approval does not carry over; **formal approval of this revised note is pending**, and a fresh `Approve EXE-P1.1.A` covers the whole revised note.

### 10.1 AP-1 to AP-8

| ID | Direction | Source / convention basis | Practical effect on B | Compatibility and risk |
|---|---|---|---|---|
| **AP-1** | **Nullability.** Source-defined nullability is preserved: every member whose source type has no `\| null` rejects `null` (`IllegalArgumentException` naming the field); every `\| null` member accepts `null` unchanged. No blank-string, format or other validation is added by this direction **for any member except the two below**. **Extension (v1.4.0; human-directed, owner decision 2026-10-26): the Java components `tenantId` and `organizationId` are required. The constructor rejects a `null` or blank value of either (blank exactly as defined by DC-5) with `IllegalArgumentException`, whose message identifies the offending Java component name — `tenantId` or `organizationId` — consistently.** The requirement that these two members be non-null and non-blank is the live source's (`interfaces.md` §5.1 L646–647); the validation in the constructor and the DC-5 meaning of blank are human-directed. Three things stay distinct: *validation* (null, empty and whitespace-only values are rejected), *preservation* (an accepted value is never trimmed, Unicode-normalized, case-folded or rewritten) and *authorization/isolation* (constructor validation does not verify that an identity belongs to any trusted request scope and implements no isolation). No other validation rule is added for them (no format, length or charset rule; nothing is compared with any scope), and the extension reaches no unrelated field | **S** (declared nullability, mandatory; and, for the two identity members only, the source comment on `interfaces.md` §5.1 L646–647 "REQUIRED; non-null, non-blank" and §27.3 TS-2); **C** §5.4 ("Never omit a non-optional field"); **P** `ControlPlaneRequest`'s `requirePresent` (mechanism and exception type); **H** (enforcing it in the constructor) | A presence check for each non-nullable reference member; a DC-5 blank check for the two identity members; tests NR / NA per field, BL and PV for the two identity members | Stricter than several P0 sub-types, which do not null-check. An empty or blank string is still accepted for every other required string (for example `item_id`, `source_id`), so identity there is only "non-null"; **the asymmetry is source-driven** (only the two identity members are stated non-blank). Tightening later breaks callers; loosening later does not |
| **AP-2** | **Collections.** `dependency_refs` and `removed_ranges` are required non-null references (`null` rejected). B stores an **immutable defensive copy** and exposes it as unmodifiable. **Element nullability follows the source contract, which is silent (OPEN-4): no element rule is added.** B therefore must **not** use `List.copyOf` (which rejects `null` elements) and instead copies with a mechanism that adds no element rule, for example `Collections.unmodifiableList(new ArrayList<>(source))`. No test pins null-element behavior; the Javadoc states that element nullability is unspecified by the source | **S** (non-nullable); **P/C** `CoreFoundation.md` D3 (null becomes empty) is **not** followed; **H** | Tests RT, NR, DC (mutating the caller's list after construction does not alter the instance; the exposed list rejects mutation) | A null element can be carried through (for example a null `ContentRange` in `removed_ranges`); downstream consumers must not assume otherwise until OPEN-4 is decided. Differs from the D3 precedent used elsewhere in P0 |
| **AP-3** | **Validation.** Apply the `conventions.md` §5.2 `[0.0, 1.0]` requirement only where its category actually covers a field and no source documents a different range or meaning; the full field-by-field classification is §10.3. **Enforced (inclusive; `NaN`, ±infinity and any out-of-range value rejected with `IllegalArgumentException` naming the field):** AP-3a `freshness_score` and AP-3b `relevance_score` when non-null (SOURCE-CONFIRMED RANGE); AP-3c `confidence` on `ContextItem` and on `ReversibilityRecord` (APPLICABLE CONVENTION). **Not enforced by default:** `utility_score` (SOURCE-DEFINED DIFFERENT SEMANTICS); `compression_ratio`, `information_density`, `source_authority` (HUMAN DECISION REQUIRED). **No** non-negative token or range-order constraint, no blank-string or format constraint | **S** (comments on `freshness_score`, `relevance_score`); **C** `conventions.md` §5.2 L457 ("All `score`, `ratio`, `confidence`, `similarity` fields: float in [0.0, 1.0] unless documented otherwise"); **H**. Plan §19.2.3 allows a rule beyond nullability only if cited in A and approved with A | Range tests (RG) for the four enforced members: `0.0` and `1.0` accepted; a value just below `0.0` (for example `-Double.MIN_VALUE`), `Math.nextUp(1.0)`, `NaN` and ±`Infinity` rejected; `null` accepted for the two nullable ones | Stricter than the P0 `QualityRequirements.minQualityScore` precedent (comment only). AP-3c applies the convention by the field-name category because no source defines what the item or record confidence measures; the human may strike it. Tightening later can break callers; loosening cannot |
| **AP-4** | **SecurityClassification.** `ContextItem` rejects a null `securityClassification` and a null `securityClassification.level()`. The existing P0 `SecurityClassification` is not modified and its null-`level` behavior stays documented as unresolved (OPEN-3). The check validates presence of required data only; it interprets nothing and implements no authorization | **S** (both required: no `\| null` at §5.1 L642 `security_classification` and §2.2 L289 `level`); **P** `IllegalArgumentException`; **H**. Details in §7 | Two presence checks in the constructor; tests NR, NL | `ContextItem` is stricter than `ControlPlaneRequest`, which accepts a null-level classification. An item built from such a classification is rejected (fail-closed, not a mapping) |
| **AP-5** | **toString and sensitive content.** B overrides `ContextItem.toString()` so it returns exactly the fixed, instance-independent string `ContextItem [REDACTED-CUSTOM]`: the `conventions.md` §5.5 token `[REDACTED-{CATEGORY}]` with `CATEGORY` = `CUSTOM`. It prints **no** member value (not `content`, `itemId`, `tokenCount`, the source, the optional strings, the lists, either security field, **nor `tenantId` or `organizationId`**) and **nothing derived from any member** (no length, count, hash or prefix); the output is identical for every instance. B adds no logging. **Reaffirmed by owner direction (2026-10-26):** this is an intentional fixed redacted representation; its authority is the human-directed AP-5 decision, not an interface source requirement; it concerns `ContextItem` only and creates no mandate for any other type; the two identity components are covered by the same guarantee and no field value is ever interpolated | **H** (the human direction); format **C** `conventions.md` §5.5 (L472) and §13.3 (L971), and `interfaces.md` §21.4 L2452 (`RedactedContent.content`: "PII replaced with [REDACTED-{CATEGORY}]"). **Category choice (flagged):** the format's `CATEGORY` values are the `PIICategory` enum of §21.4 (`NAME`, `EMAIL`, `PHONE`, `ADDRESS`, `SSN`, `CREDIT_CARD`, `HEALTH_INFO`, `FINANCIAL_INFO`, `CREDENTIALS`, `CUSTOM`); none denotes raw context content, `CUSTOM` is the only generic value and is selected here, and no new category is invented. Alternative: the plain `[REDACTED]` used for sensitive log fields in `interfaces.md` §19.1 L2193. Neither §5.5 nor §13.3 tags `ContextItem.content` specifically. Explicitly authorized for `EXE-P1.1.B` in plan v1.1.18 (B row) | Test RD: (i) `toString()` equals `ContextItem [REDACTED-CUSTOM]` exactly for a fully populated instance; (ii) it equals the same string for a differently populated instance, including different security fields; (iii) it contains none of the sentinel values planted in `content`, `itemId`, `tokenCount`, **`tenantId`, `organizationId`** (test-set extension, §0.3 and §11: AP-5 already forbids revealing identifiers, and the two new members are identifiers; the sentinels let the test assert their absence explicitly), every optional string and the list elements. The expected string, the RD assertions, plan v1.1.18 and the acceptance criteria use this one string | A human-directed behavior beyond the source schema, authorized by plan v1.1.18, that changes no schema field. It names a PII category for content that is not PII-classified. Debug output no longer identifies the item. The other four new types keep the default `toString()` (observation O-2). Authorizes no broader logging or behavior |
| **AP-6** | **`requires_authorization`.** Preserve an explicitly supplied, non-defaulted required value. B adds no secondary constructor, static factory, builder or default, and no serialization annotation. The Java component is a primitive `boolean` (unchanged from the earlier draft; the instruction does not alter it). **Any future deserializer must reject an absent `requires_authorization` rather than interpreting it as `false`.** No deserializer is implemented in A or B | **P** (primitive booleans); plan §19.2.4/§19.2.6 (no permissive default); **H** | Reflection tests NPD / STRUCT: exactly one (canonical) constructor, no static factory returning `ContextItem`, no nested builder | Within in-scope code the value cannot silently default to `false`. A primitive makes absence unrepresentable inside Java, so the absent-value guard belongs to whichever unit adds a (de)serializer. Changing the component to `Boolean` later is an API-breaking change, so a stricter choice should be made before B if wanted |
| **AP-7** | **File and package scope.** New files only, under `core/schemas` and the matching test package. B modifies no existing P0 class and not `package-info.java` | **C** `conventions.md` §2.1, §2.2; plan §19.2.3, §19.2.4 item 9; **H** | Five new main files, eight new test files (§11); diff-scope proof (§11) | The `package-info.java` "Contents" Javadoc becomes stale, and the existing `CoreSchemaEnumFidelityTest` is not extended |
| **AP-8** | **Test scope.** Types-only tests (§11). No cache, concurrency, performance or optimization-quality test unless a source contract establishes relevant behavior | Plan §19.2.3; **H** | No such tests | Thread-safety rests on records plus immutable copies, not on tests |

### 10.2 DC-1 to DC-5 — realization choices (DC-1 to DC-4 previously unnumbered; DC-5 new in this revision)

| ID | Choice | Source contract | Convention / precedent | Human-directed choice (H) | Compatibility implications | Deferred behavior that must not be silently assumed |
|---|---|---|---|---|---|---|
| **DC-1** | **Representation** | `interfaces.md` §5.1, §2.2, §4.2, §5.5: `snake_case` field names; enums declared inline (S) | **C** §3.6 (`lower_snake_case`); **P** records in `core.schemas` (`ControlPlaneRequest`, `SecurityClassification`, `InstructionContext`, `AgentState`) with nested enums | `public record` in `com.eaioc.controlplane.core.schemas`; `snake_case` becomes `camelCase`; booleans `is_retained`/`is_compressed`/`is_deduplicated` become components `isRetained`/`isCompressed`/`isDeduplicated` (accessors `isRetained()` etc.); nested enums `ContextItem.ContentType`, `ContextSource.Type`, `CompressionInvariant.InvariantType`. **Extension (v1.4.0; human-directed, owner decision 2026-10-26):** the source members `tenant_id` and `organization_id` (names unchanged in the source contract) map to the Java record components `String tenantId` and `String organizationId` by the camelCase convention. They are the **final two** components of `ContextItem`, in that order, at positions **25 and 26**; the total is **26** record components. The first 24 components keep their approved order and meaning; the two new ones are **appended**, never inserted or substituted. No extra public member, helper, default, normalization rule or other feature is added by this extension | Record component and enum names are public API; renaming later breaks consumers. Java names are not wire names. **Equality consequence:** because record-generated `equals`/`hashCode` cover every component, two otherwise-identical `ContextItem`s whose `tenantId` or `organizationId` differ are unequal; this is a consequence of the representation, **not a security boundary**, and the new components do not by themselves enforce tenant isolation | No serialization annotations or infrastructure; the mapping to the source's `snake_case` wire names must be explicit at any future serialization boundary and must not rely on Java member names |
| **DC-2** | **Numeric mappings** | `integer` and `float` types as declared; `\| null` marks nullable floats (S) | **C** §3.6, §5.2 (integer, never float); **P** `InstructionContext.tokenEstimate` is `int`, `QualityRequirements.minQualityScore` is `double`, `BudgetConstraints.maxCostUsd` is `Double` | non-null `integer` → `int`; non-null `float` → `double`; nullable `float` → `Double`; `boolean` → `boolean`. A Java `float` is not used | `int` caps at about 2.1 billion (the ledger counters use `long`); widening later is API-breaking; `double` is not a bit-exact image of a wire decimal | No overflow, rounding or non-negative handling is invented (only AP-3's ranges); a future serializer must reject out-of-range integers explicitly |
| **DC-3** | **Timestamp mapping** | `ISO8601 string` (nullable for `timestamp`, `last_verified_at`, `ContextSource.timestamp`, `expires_at`) (S) | **C** §3.6 ("ISO 8601 UTC strings"); **P** `ControlPlaneRequest.timestamp`, `AgentState.checkpointedAt` are `java.time.Instant` | `ISO8601 string` → `java.time.Instant`, nullable where the source is | `Instant` is a UTC instant; the original textual form and any non-UTC offset are not retained | **Any future serialization boundary must preserve the source's ISO-8601 (UTC) wire semantics**: emit ISO-8601 text, parse only valid ISO-8601, and reject malformed input explicitly, with no lenient fallback and no defaulted value. No serialization infrastructure is built in A or B |
| **DC-4** | **Enum fidelity** | Exact constants and source order: `ContentType` (11), `ContextSource.Type` (7), `InvariantType` (7); `SecurityClassification.Level` (4, existing) (S) | **C** §5.3 asks for an `OTHER`/catch-all unless an enum is closed by design; the `conventions.md` header orders Interfaces above conventions, so **S** wins. **P** no existing P0 enum adds one (`CoreSchemaEnumFidelityTest`) | Exactly the source constants in source order; **no invented `OTHER`/`UNKNOWN`**; each enum may be documented as closed by design in its Javadoc | A new source value later is a MINOR change but can break exhaustive switches; a value from a newer producer cannot be represented | **No fallback for unknown values.** Any future parser must treat an unknown value as an explicit error and must never map it to a permissive default or to an existing constant |
| **DC-5** | **Blank identity values (human-directed; owner decision 2026-10-26)** | `interfaces.md` §5.1 L646–647: `tenant_id`/`organization_id` are "REQUIRED; non-null, non-blank"; §27.3 TS-2: compared by "exact, case-sensitive equality"; "Nothing is trimmed, case-folded, normalized, defaulted or inferred"; plan §19.2.3 (B row): "rejection of a null, empty or blank `tenant_id` and `organization_id`, with no case-folding or trimming". **No source defines "blank" or a whitespace set**, and no source contradicts the definition chosen here (searched `interfaces.md`, `conventions.md`, `architecture.md`, `security.md`, `edge-cases.md`). (S for the requirement; the definition is human-directed) | **C** none specific (§5.4 covers nullability only); **P** `ControlPlaneRequest` already rejects a blank `tenantId` and `organizationId`, using Java `String.isBlank()`, which is not equivalent to this definition; validation differs across P0 types and no platform-wide validator exists (§10.2.2) | **Language-neutral contract.** A value of `tenantId`/`organizationId` is *blank* iff it is empty or consists entirely of Unicode White_Space code points, fixed as exactly this set: U+0009 through U+000D; U+0020; U+0085; U+00A0; U+1680; U+2000 through U+200A; U+2028; U+2029; U+202F; U+205F; U+3000. A `null` or blank value is rejected with `IllegalArgumentException` whose message identifies the Java component name (`tenantId` or `organizationId`). **A value of only U+00A0 NO-BREAK SPACE is blank and is rejected.** A nonblank value is accepted and **preserved exactly as received**: never trimmed, Unicode-normalized, case-folded or otherwise rewritten, and exposed unchanged by the accessor. Examples: §10.2.1 | This is the contract, not an implementation technique, and it is **not** defined as Java `String.isBlank()`. By the documented definition of `Character.isWhitespace` (JDK documentation; **not executed**; see §10.2.2) `String.isBlank()` would treat U+00A0, U+2007, U+202F and U+0085 as non-blank and U+001C–U+001F as blank, so it does not match this set; no single Java API is claimed to provide this exact behavior. B must realize the set explicitly and prove it by tests over every member of the set. Code points outside the set — for example U+200B, U+FEFF, U+180E, U+001C–U+001F — are **not** blank under this contract and are accepted; that is a consequence of the fixed set, recorded openly. A padded (`" t1 "`) or case-different (`"T1"`) value is accepted and preserved, which says nothing about whether it matches a trusted scope | **Specified, not implemented. Constructor validation is not scope verification.** Exact comparison with the resolved scope (`EC-214`, `EC-216`: padded and case-different values do not match), trimming/normalization policy at any boundary, and all enforcement remain unimplemented and unowned (`SOURCE-GAP-EXECPLAN-46`, `-53`); no gap is closed by this decision. Any future deserializer must reject an absent or blank value rather than defaulting it |

### 10.2.1 DC-5 examples (specification of constructor validation and storage only)

These rows specify future constructor behavior for **each** of `tenantId` and `organizationId`. They do not establish that any accepted value matches, belongs to or is authorized for a trusted tenant scope.

| Input | Expected constructor behavior |
|---|---|
| `null` | Reject (`IllegalArgumentException`, message names the component) |
| `""` | Reject |
| `" "` | Reject |
| `"\t\n"` | Reject |
| A string consisting only of U+00A0 | Reject |
| A string consisting only of other code points in the DC-5 set (for example U+2003, U+3000, U+0085) | Reject |
| `"t1"` | Accept; stored exactly as `"t1"` |
| `" t1 "` | Accept; stored exactly as `" t1 "` (not trimmed) |
| `"T1"` | Accept; stored exactly as `"T1"` (not case-folded) |

### 10.2.2 DC-5 decision (2026-12-02) and its difference from P0 validation

**Decision (separate from N-6; plan v1.1.31 §19.2.10).** The human owner retained DC-5 as the target blank-value definition for the future `ContextItem` contract. Its substance (§10.2) is unchanged. P0 behavior is not changed. This approves neither this note nor any implementation, and authorizes no shared validator.

**Existing P0 behavior (read from source, not executed).** `ControlPlaneRequest` rejects a null or `String.isBlank()` value of `tenantId` and of `organizationId`. Other P0 types are not uniform: for example `CostLedgerEntry` tests `tenantId` with `isBlank()` and does not check `organizationId`, and `OptimizationPolicy` checks both for null only. No platform-wide validator for the tenant and organization pair exists (`ExecutionEntryIdentity.requireIdentityPair` is a package-level check of tenant and request identifiers only). No `ContextItem` implementation exists.

**The two rules are not equivalent.** `isBlank()` follows `Character.isWhitespace` (JDK 25.0.1 `Character` documentation, read from the installed `src.zip`). Compared with the §10.2 set, they differ on exactly eight code points:

| Value consisting only of | P0 `isBlank()` | DC-5 |
|---|---|---|
| nothing (empty) | blank | blank |
| U+0009–U+000D, U+0020, U+1680, U+2000–U+2006, U+2008–U+200A, U+2028, U+2029, U+205F, U+3000 | blank | blank |
| U+0085, U+00A0, U+2007, U+202F | **not blank** | blank |
| U+001C, U+001D, U+001E, U+001F | blank | **not blank** |
| U+180E, U+200B, U+FEFF | not blank | not blank |

A `null` value is rejected by both. A value mixing code points from both differing rows (for example U+00A0 followed by U+001C) is blank under neither rule. Both rules only test: neither trims or normalizes an accepted value.

**Prerequisite.** An explicit platform-wide validation-alignment decision is required before any implementation unit creates or verifies `ContextItem` identity pairs. It has not been made. Whether `EXE-P1.1.B`'s type carriage and constructor presence check fall under that wording was left open at v1.1.31 and is decided at v1.1.32 (plan §19.2.11): it applies. B may not implement `ContextItem` identity-pair creation or blank-value validation before that decision is recorded, and may not independently invent a different blank-value rule. This changes no P0 behavior, requires no immediate P0 change, and neither approves nor authorizes B. **Not decided:** whether `Execute EXE-P1.1.B` is invalid until the alignment decision is recorded, or B may start and must then end `BLOCKED` before the affected implementation (plan §19.2.12).

### 10.3 AP-3 field-by-field classification (every float member examined)

**Reaffirmed by owner direction (2026-10-26) without change:** the classifications, rationales and per-field behavior below are those approved at `9fa58f8` (verified identical after masking re-pointed line citations); appending `tenantId` and `organizationId` reclassifies nothing and adds no range rule. Classifications: **SOURCE-CONFIRMED RANGE** (the live interface states the range); **APPLICABLE CONVENTION** (`conventions.md` §5.2 covers the field's category and no source documents otherwise); **SOURCE-DEFINED DIFFERENT SEMANTICS** (a source defines the field so that `[0.0, 1.0]` does not apply); **HUMAN DECISION REQUIRED** (neither a convention nor a source settles it). The §5.2 rule (L457) reads: "All `score`, `ratio`, `confidence`, `similarity` fields: `float` in `[0.0, 1.0]` unless documented otherwise".

| Field | Source line | Classification | Basis and reasoning | B behavior | Blocks B? |
|---|---|---|---|---|---|
| `ContextItem.freshness_score` | `interfaces.md` §5.1 L626 | **SOURCE-CONFIRMED RANGE** | Comment `// 0.0-1.0`; also a "score" under §5.2 | Enforce `[0.0, 1.0]` when non-null (AP-3a) | No |
| `ContextItem.relevance_score` | §5.1 L627 | **SOURCE-CONFIRMED RANGE** | Comment `// 0.0-1.0`; also a "score" under §5.2 | Enforce `[0.0, 1.0]` when non-null (AP-3b) | No |
| `ContextItem.confidence` | §5.1 L639 | **APPLICABLE CONVENTION** | §5.2 names the "confidence" category; §5.1 gives no comment, range or alternative meaning. No source defines what is being measured, so the convention is applied by the category name (the human may strike AP-3c) | Enforce `[0.0, 1.0]` (AP-3c) | No |
| `ReversibilityRecord.confidence` | §4.2 L558 | **APPLICABLE CONVENTION** | Same reasoning; the CL-004 record list names "Confidence" without a range (`conventions.md` L705; Problem Statement CL-004) | Enforce `[0.0, 1.0]` (AP-3c) | No |
| `ContextItem.utility_score` | §5.1 L628 | **SOURCE-DEFINED DIFFERENT SEMANTICS** | The interface comment defines it as "Composite: relevance x density x authority / cost"; `conventions.md` §7.4 makes the formula "configurable and benchmark-driven" with "Context ROI = Context Utility / Context Cost (tokens)"; `architecture.md` §14.4 repeats the configurable formula. A quotient by cost is not bounded by 1, so §5.2's "unless documented otherwise" applies | No range check (nullability only) | No |
| `ContextItem.compression_ratio` | §5.1 L636 | **HUMAN DECISION REQUIRED** | §5.2 covers the "ratio" category and the interface supplies no different range, so the convention would apply by its terms. But no authoritative source defines this ratio's **direction** (output/input, input/output or a reduction fraction), and a downstream document derives the dashboard metric "Compression ratio" from `tokens_before`/`tokens_after` (`observability.md` L268–269), a quotient that exceeds 1 for any reduction; `interfaces.md` §23.2 L2548 carries a `ratio` beside `tokens_before`/`tokens_after` without defining it. Neither is an authoritative definition of this field, but together they leave its meaning genuinely unresolved: enforcing `[0.0, 1.0]` could reject legitimate values, and not enforcing leaves a convention-covered field unchecked. The value semantic is therefore **not** treated as settled | **Default: no range check** (rejects nothing). Options for the human: (a) enforce `[0.0, 1.0]` per §5.2, or (b) keep unenforced until the direction is defined | **No.** B has a defined, conservative default. If (a) is wanted in B it must be decided before B; adding a check after B is a tightening |
| `ContextItem.information_density` | §5.1 L629 | **HUMAN DECISION REQUIRED** | Not one of the §5.2 category names; no source range. `architecture.md` §14.4 lists it only as a utility signal | No range check | No |
| `ContextItem.source_authority` | §5.1 L630 | **HUMAN DECISION REQUIRED** | Not one of the §5.2 category names; no source range. Listed only as a utility signal | No range check | No |

No other numeric member receives a range check: `token_count`, `start_token` and `end_token` follow the `integer` rule of §5.2 and no sign or order rule is stated by any source.

---

## 11. What `EXE-P1.1.B` will deliver and prove (planned; not performed by A; B is currently BLOCKED)

**B is blocked.** Plan §19.2.9 ("Conditions before `EXE-P1.1.B` is eligible") requires: the §19.2.5 preconditions (i)–(iv); a **fresh full `Approve EXE-P1.1.A` of this revised note** (the approval at `9fa58f8` does not carry over); a fresh passing `mvn clean test` at B's start; a working tree clean apart from `.vscode/settings.json`; and a separate explicit `Execute EXE-P1.1.B`. `SOURCE-GAP-EXECPLAN-45` remains open (narrowed) and still blocks B. B is limited to the typed foundation and its approved tests; its constructor validation implements **no** tenant-isolation enforcement (§8.3, §8.5). The DC-5 alignment prerequisite applies to B (plan §19.2.11): B may not implement `ContextItem` identity-pair creation or blank-value validation before the platform-wide validation-alignment decision is recorded, and may not invent a different blank-value rule (§10.2.2). The DC-5-based blank rejection and tests described below are subject to that decision. Whether `Execute EXE-P1.1.B` is invalid before that decision, or may begin and then stop `BLOCKED`, is **not decided** (plan §19.2.12), and placing the prerequisite among B's conditions does not decide it. Whether closure of `SOURCE-GAP-EXECPLAN-45` criterion (2) is itself a condition of B is also open (§12); B stays blocked meanwhile. This section is a plan, not an authorization, and nothing in it is performed by this revision.

**New main files (5):** `ContextItem.java`, `ContextSource.java`, `ReversibilityRecord.java`, `ContentRange.java`, `CompressionInvariant.java` — all under `…/core/schemas/`.

**New test files (8), all under `src/test/java/com/eaioc/controlplane/core/schemas/`:** `ContextItemTest`, `ContextSourceTest`, `ReversibilityRecordTest`, `ContentRangeTest`, `CompressionInvariantTest`, `ContextEngineEnumFidelityTest` (new; the existing `CoreSchemaEnumFidelityTest` is not touched), `ContextItemSecurityFieldsTest`, `ContextItemRedactionTest`.

**Tests, traced to the closure table (§5) by the codes of §4:**
- **RT / NA / NR** for every row, parameterized per field: construction with every field round-trips unchanged; each `| null` member accepts `null`; each non-nullable reference member rejects `null` with `IllegalArgumentException` (AP-1, AP-2). For `ContextItem` this covers all **26** members, including `tenant_id` and `organization_id`.
- **BL (DC-5, AP-1 extension) — design and acceptance requirement for the future B unit; nothing is written or run now.** Independently for `tenantId` and for `organizationId`: `null` is rejected; `""` is rejected; a string of ordinary whitespace only (for example `"   "`) is rejected; a string consisting only of **U+00A0** is rejected; and at least one other whitespace-only input from the DC-5 set (for example U+2003 or U+3000) is rejected. Each rejection is an `IllegalArgumentException`, and the message of an invalid `tenantId` identifies `tenantId` while that of an invalid `organizationId` identifies `organizationId`. B must also evidence the whole DC-5 set (every listed code point) by test.
- **PV (DC-5 preservation):** nonblank values such as `"t1"`, `" t1 "` and `"T1"`, supplied for either component, are returned by the accessor exactly as supplied (no trimming, normalization or case conversion). These tests assert nothing about authorization or tenant membership, none compares an identity with any scope (unimplemented verification, `SOURCE-GAP-EXECPLAN-53`), and none pretends that trusted-scope resolution or isolation checks exist.
- **RG:** `freshness_score`, `relevance_score` (when non-null), `ContextItem.confidence`, `ReversibilityRecord.confidence`: `0.0` and `1.0` accepted; a value just below `0.0` (for example `-Double.MIN_VALUE`), a value just above `1.0` (`Math.nextUp(1.0)`), `NaN`, `Double.POSITIVE_INFINITY` and `Double.NEGATIVE_INFINITY` each rejected with `IllegalArgumentException`; `null` accepted for the two nullable members. No range test for `utility_score`, `compression_ratio`, `information_density` or `source_authority` unless the human decides otherwise (§10.3).
- **EF:** each of the three enums' constant names equal the §5 lists exactly, in order, plus `Level` unchanged at 4 values (DC-4).
- **DC:** after construction, mutating the caller's list does not change the instance; the exposed `dependencyRefs`/`removedRanges` list throws `UnsupportedOperationException` on mutation; a null list is rejected (AP-2). No test pins null-element behavior (OPEN-4).
- **NL / failure path:** a null `securityClassification` and a `securityClassification` with a null `level` are each rejected with `IllegalArgumentException`, never defaulted (AP-4).
- **NPD:** by reflection, `ContextItem` has exactly one constructor (the canonical one, taking `securityClassification` and `requiresAuthorization`), no static factory returning `ContextItem`, and no nested builder class (AP-6). The canonical constructor takes all 26 components in the §5.1 order, so no overload or default can supply `tenantId` or `organizationId`.
- **RD:** `toString()` equals exactly the constant `ContextItem [REDACTED-CUSTOM]` for a fully populated instance and for a differently populated instance (including different security fields and different identity values); it contains none of the sentinel strings planted in `content`, `itemId`, `tokenCount`, **both `tenantId` and `organizationId`** (a distinct sentinel for each, asserted absent), every optional string and the list elements (AP-5). Adding the two components must not weaken this guarantee. No other type's `toString()`, logging or token is introduced.
- **STRUCT:** by reflection, each new record has exactly the §5 components in order with the §5 Java types, and no declared method beyond the record accessors/`equals`/`hashCode`/`toString` (the `ContextItem.toString` override of AP-5 is the only intentional override), apart from **private static** presence/range-check helpers (permitted; not visible to callers). The only access to the value of `securityClassification.level()` is the null-presence check of AP-4, and the only access to the value of `tenantId`/`organizationId` is the null/blank check of DC-5 (no comparison, no derived value). Reflection proves the structure; that hand-written code makes no other explicit access to those three values is shown by code inspection in the AI Verification (the record's own `equals`/`hashCode` read every component, O-4). `ContextItem` has exactly **26** record components: the original 24 names in their approved order are intact, `tenantId` is component 25 and `organizationId` is component 26, both of type `String`, and no extra public member or component exists (AP-7).
- **Import restriction:** a reflection check that every component type is a JDK type or a type of `core.schemas`, plus import-line evidence from the AI Verification (`grep` of the new files). They evidence the delivered files only.

**Commands (run from `control_plane/`, fresh at execution time, never a recorded earlier count):**
1. `mvn clean test` before any change (baseline).
2. Targeted: `mvn test -Dtest='ContextItemTest,ContextSourceTest,ReversibilityRecordTest,ContentRangeTest,CompressionInvariantTest,ContextEngineEnumFidelityTest,ContextItemSecurityFieldsTest,ContextItemRedactionTest'`.
3. `mvn clean test` after: expected total is the fresh baseline plus the number of new tests, with 0 failures, 0 errors, 0 skipped.

**Diff-scope proof (no existing P0 class modified):** `git status --short` and `git diff --name-status HEAD` must show only added files in the paths above (nothing else, apart from the pre-existing `.vscode/settings.json`; the committed `EXE-P1.1.A` note unchanged), with **no `M` and no `D` entry** for any existing source or test file; `git diff --name-only` must not list `SecurityClassification.java`, `ControlPlaneRequest.java`, `package-info.java` or `CoreSchemaEnumFidelityTest.java`.

**Acceptance for B (human approval evidence).** Under the current execution plan, `SOURCE-GAP-EXECPLAN-45` blocks `EXE-P1.1.B` (plan §19.2.2, §38), and no `EXE-P1.1.B` execution is permitted while that block is in force. A readiness assessment made before execution stops as `BLOCKED`; it is not a B execution, completed or otherwise, and not an AI Verification Report produced by executing B. "Readiness assessment" is explanatory terminology used by this note, not a separately defined plan artifact. Neither `PASS` nor `PASS WITH DOCUMENTED NON-BLOCKING GAP` can be used to bypass the block, meeting the criteria below does not lift it, and this note establishes no release condition. The plan's stop rule (§19.2.4 item 6) is unchanged. A premature execution attempt differs from that assessment: an `Execute EXE-P1.1.B` issued while the block is in force is handled under that item, so it ends `AI VERIFICATION: BLOCKED`, with no commit and no approval request, and the blocker is reported, not worked around. This does not decide DC-5 timing (§10.2.2). The criteria below apply only to a B run that the plan permits: all new tests and the full suite pass on fresh runs; the closure table is satisfied row by row with no extra or missing member; no permissive default exists for `security_classification`, `requires_authorization`, `tenant_id` or `organization_id`; no method interprets any of them; the two identity members are rejected when null or blank per DC-5 (including NBSP-only), with a message naming the component, and accepted values are preserved exactly; `ContextItem.toString()` equals `ContextItem [REDACTED-CUSTOM]` for every instance and exposes no member value; range checks exist for exactly the members §10.3 classifies as enforced; the diff-scope proof holds; the fresh human approval of this revised note and the recorded G-decisions of plan §19.2.9 are cited; the report's Source-Gap Verification line (plan §18.12.3, §19.2.4 item 5) states the status of `SOURCE-GAP-EXECPLAN-45` and its effect on B as the plan then records them, and B does not close it; the diff shows no type, test or method that compares, stamps, resolves or verifies a tenant scope; the AI Verification Report is `PASS`, or `PASS WITH DOCUMENTED NON-BLOCKING GAP` naming `SOURCE-GAP-EXECPLAN-44` (plan §19.2.6); that same Source-Gap Verification line reports each of `-46` to `-53` with the status and specific effect the plan records for it (plan §38). For `-45` and `-46` to `-53` this note adds no blocking or non-blocking classification of its own: the plan's recorded status and effect for each gap apply.

---

## 12. Open items — not decided by this unit

This is the note's authoritative open-item register. Summaries elsewhere in the note (§0, §6, §8.8, §11, §14) are scoped and defer to it. The pending findings recorded only in plan §19.2.9 are referenced by the "other pending findings" row, not repeated.

| ID | Item | Status | What it affects |
|---|---|---|---|
| **OPEN-1 / `SOURCE-GAP-EXECPLAN-45`** | **Tenant association and isolation of `ContextItem`** (§8). The `interfaces.md` §1.12 / §5.1 conflict was addressed by the v1.4.0 contract correction (`ContextItem` carries the pair; §27.3, §27.4; `architecture.md` §49), which is a **proposed contract that implements nothing**; N-6 adopts selected rules of it as target requirements (§8.8), still unimplemented | **Open (narrowed)** per plan §38 and §19.2.9 (status update v1.1.20: "OPEN, unchanged"). Criterion (2), the bounded consistency check, is **NOT SATISFIED** with the human disposition pending; closure also needs downstream alignment (`-52`, not complete) and approval of this revised note (not done); the specified enforcement is not implemented (`-46`–`-53`). **Still blocks `EXE-P1.1.B`**; does not block revising A. Not closed here. **Question for the human before B:** plan §19.2.2 and §38 say the open gap keeps B blocked, but the §19.2.9 list "Conditions before `EXE-P1.1.B` is eligible" does not name its closure; this note does not resolve that | B; every unit whose behavior depends on the tenant of a `ContextItem` or collection |
| — | **`SOURCE-GAP-EXECPLAN-46`** — Trusted Identity and Tenant Scope Resolution has no runtime owner, design or implementation (`architecture.md` §49.2; the `AuthenticationContext` carrier is undesigned) | Open. Blocks any behavior-bearing isolation unit and any claim that the request pair is verified. Does not block revising A or B's type carriage | §8.3 |
| — | **`SOURCE-GAP-EXECPLAN-47`** — concrete owners of item creation (materialization, retrieval creation, tool-output materialization) are not established; `RetrievalContext` undefined | Open. Blocks units that create items | §8.3, §8.4 |
| — | **`SOURCE-GAP-EXECPLAN-48`** — memory organization identity: `MemoryEntry`/`MemoryRetrievalRequest` amended, nothing migrated or implemented; legacy records never enter the Context Engine | Open. Memory-derived `ContextItem`s stay ineligible | §8.4 |
| — | **`SOURCE-GAP-EXECPLAN-49`** — platform security audit capability specified, not designed; event types, error semantics and metrics in `interfaces.md` §23.4/§25.2 are **PROPOSED, not registered** | Open. Needs a design and an identifier-allocation decision | §8.3 |
| — | **`SOURCE-GAP-EXECPLAN-50`** — execution-managed containers (`ContextMutation`, `ExecutionStateSnapshot`, `CheckpointRecord`, …) are nonconformant for organization; `ExecutionHandle` carries tenant only. Depends on `-40` | Open. Dependent behavior-bearing paths stay blocked | §8.4 (`ReversibilityRecord` inside containers) |
| — | **`SOURCE-GAP-EXECPLAN-51`** — context-family schema conformance is partial (`schema_version`, `timestamp`, tracing fields absent); standalone `ReversibilityRecord` store nonconformant; **the `interfaces.md` §1.4 / §24.1 versioning tension is registered here and undecided** | Open. This note takes no position on the breaking-change classification | §8.4 |
| — | **`SOURCE-GAP-EXECPLAN-52`** — downstream documentation alignment not done (Engineering Spec, `scenario-matrix.md`, `requirements-traceability.md`, edge-case totals, the non-operative P1 runbook, `conventions.md` §3.1 example ids, `interfaces.md` §27.1 cache scope vs `EC-028`) | Open (status update v1.1.20: "OPEN, unchanged"; further consistency findings are associated with it in plan §19.2.9 and a human-directed alignment pass is still required). Not touched by this revision; a closure criterion of `-45` | §8.6 |
| — | **`SOURCE-GAP-EXECPLAN-53`** — isolation behavior specified but no enforcement unit is designed or atomized (identity comparison, scope propagation, per-item input/output verification, cache/persistence/graph/handoff verification, audit emission, `TenantIsolationContext`/`AuthenticationContext` Java types) | Open. "Fields and constructor checks do not deliver end-to-end isolation" | §8.3, §8.5 |
| — | **`SOURCE-GAP-EXECPLAN-40`** — registered as "no composition root" (v1.1.14). **A composition root now exists** (`REM-P0.6.C-01`, commit `158609a`, human-approved; proved there against a deterministic test adapter only) | **Still OPEN.** Implementing it does not close the gap: closure needs its own prescribed independent verification and a separate human approval (plan §18.14.9 Definition of Done (3); status update v1.1.20), neither of which is recorded. Remains a dependency wherever a party must hold the resolved scope inside an execution; the composition root carries no resolved scope | §8.4 |
| **N-6** | `ContextItem` §5.1 members "REQUIRED" versus §27.3 mechanisms "PROPOSED" | **DECIDED** 2026-12-02: adopted in part, forward-looking; not implemented. TS-5 adopted as an invariant only (source timing preserved); its mechanism depends on the still-proposed TS-3. Only the corresponding fail-closed requirements of §49.2, §49.4 and §49.7 are adopted, not all of §49; the specific restore rule is not settled (N-5). Coverage questions remain open in the rows below | §8.8 |
| **DC-5 alignment** | Platform-wide validation alignment between DC-5 and P0 `String.isBlank()` | **Open**: human decision required before any implementation creates or verifies `ContextItem` identity pairs, including `EXE-P1.1.B`'s identity-pair creation and blank-value validation. Timing is a separate open item ("DC-5 timing") | §10.2.2, §11; plan §19.2.12 |
| **Cross-document finding** | `conventions.md` §13.11 and `architecture.md` §49.3 and §49.8 state requirements related to mechanisms that remain proposed under N-6 | **PENDING FINDING** (no gap identifier). Wording unchanged; adopts nothing; the applicable owner and implementation contract must be reconciled before an implementation unit relies on them. Closes neither `-44` nor `-45`. A separate question stays open: how the `conventions.md` §13.11 fallback sentences stand under the partial adoption (§8.8; plan open decision 3). The finding's recorded examples do not name those sentences. Nothing further is adopted by either | §8.8; plan §19.2.11, §19.2.13 |
| **§49 statement scope** | Which statements of §49.2, §49.4 and §49.7 are corresponding fail-closed requirements, including "every other optimization fallback" | **Open**: human decision required; not classified | §8.8; plan §19.2.12 |
| **DC-5 timing** | Is `Execute EXE-P1.1.B` invalid until the alignment decision, or may B start and end `BLOCKED` before the affected implementation | **Open**: not decided | §10.2.2; plan §19.2.12 |
| **TS-5 sentences** | Are "A collection containing one failing item fails as a whole" and "Merging items whose pairs differ is rejected" included in the adopted TS-5 invariant | **Open**: human decision required; not to be inferred as adopted | §8.8; plan §19.2.13 |
| **`-45` criterion (2)** | Disposition of closure criterion (2), the bounded consistency check | **Open**: NOT SATISFIED, human disposition pending. R2 (plan §19.2.9, v1.1.36) sets the acceptance standard and satisfies nothing. Under R2 §5 item 5, N-5's restore rule must be decided, recorded, aligned and verified under R2 §5A before criterion (2) can pass. Under R2 §7(d), no open question may then be BLOCKING or UNABLE TO DETERMINE, and every BOUNDED one (evidence establishes that it does not undermine) must be explicitly accepted by the human owner; the N-5 row states these outcomes. This does not decide whether criterion (2) is an explicit `EXE-P1.1.B` eligibility condition, which stays open (plan §19.2.13) | §8.1; plan §19.2.9 |
| **B eligibility and criterion (2)** | Is closure of criterion (2) itself an explicit condition of `EXE-P1.1.B`. Plan §19.2.2, §19.2.11 and §38 say the open gap keeps B blocked (the §19.2.9 heading states both that it remains open and that B remains blocked); §19.2.4 item 6 ends B `BLOCKED` on an unmet §19.2.5 precondition or an unresolved blocking gap, naming the conditions tied to `-45`; the §19.2.5 conditions, the §19.2.9 conditions list and the §19.2.3 B row name neither gap closure nor criterion (2) | **Open**: inconsistency recorded; not decided. B stays blocked | §11; plan §19.2.13 |
| **N-5** | Strength of the "do not restore the original" rule differs between sources | **PENDING FINDING** (human decision; related `-53`). N-6 does not settle it. Under R2 §5 item 5 and §7(d) (plan §19.2.9), it must be decided, recorded, aligned and verified under R2 §5A before `-45` criterion (2) can pass, with no open question BLOCKING or UNABLE TO DETERMINE and every BOUNDED one accepted (§7(d)). Under R2 §5A.4, a question may remain open only if the human owner explicitly accepts that boundary **and** the evidence establishes that it does not undermine the chosen behavior or the safety or correctness of the contract. BOUNDED: the evidence establishes that it does not undermine; the owner's acceptance is still needed. BLOCKING: it contradicts, weakens, bypasses or undermines. UNABLE TO DETERMINE: its effect cannot be established. A BLOCKING or UNABLE TO DETERMINE item needs explicit human disposition; while it keeps that status, N-5 is not aligned or verified and criterion (2) cannot pass, and a disposition alone does not change the status (the question must be resolved or restricted, then re-assessed). This does not decide whether criterion (2) is an explicit `EXE-P1.1.B` eligibility condition (open, plan §19.2.13) | §8.3, §8.8 |
| **S-5** | Per-item pair verification cannot detect a foreign item returned by a misconfigured store | **PENDING FINDING** (coverage limit; nearest `-53`, `-47`) | §8.4 |
| — | Other pending findings of plan §19.2.9 (R-h, S-3, and the memory, policy and audit rows of R-a) | Not bearing on the closure of the five types; not engaged | — |
| **OPEN-2** | Ranges of `utility_score`, `compression_ratio`, `information_density`, `source_authority` (and any bound on `token_count`, `start_token`, `end_token`) | Open (recorded decision unchanged). AP-3 enforces `[0.0, 1.0]` only on `freshness_score`, `relevance_score` and the two `confidence` members; the per-field classification is §10.3 | Whether a later unit enforces more |
| **OPEN-3** | **Null-`level` permissiveness of the existing `SecurityClassification`** (§7) and the broader question whether a P1 unit may alter a Gate-approved P0 class | Open. Documented, not fixed | Other P0 objects can still hold a classification with no level |
| **OPEN-4** | **Element nullability of `string[]` and `ContentRange[]`** members: the source is silent | Open. AP-2 adds no element rule | Consumers of `dependency_refs` / `removed_ranges` must not assume non-null elements |
| — | **`SOURCE-GAP-EXECPLAN-44`** (`AHD-X-2`) | Open by plan; non-blocking for A and B only, on the D3 condition. Unchanged through plan v1.1.36. Blocks later units whose behavior depends on the mapping | §9 |
| — | All other open questions of plan §19.2.2 | Not engaged | — |

**Alignment observations for the human (not decided, not blocking A):**
- **O-1.** Plan §19.2.3's `EXE-P1.1.B` row originally limited B to "no … behavior the source does not support". Plan v1.1.18 explicitly authorized (and v1.1.19 retains) the one human-directed behavior addition (the fixed redacted `ContextItem.toString()` of AP-5, exact string `ContextItem [REDACTED-CUSTOM]`), aligns the row's tests and Definition of Done to it, and the range checks follow the row's "cited in A and approved with A" route (§10.3). The `CUSTOM` category token of AP-5 and the AP-3 field classifications are unchanged from `9fa58f8` and reaffirmed by owner direction (§10.1); the items of §0.3 are recorded owner decisions. What remains for the human is the approval decision on the revised note as a whole.
- **O-2.** The default `toString()` of `ContextSource`, `ReversibilityRecord`, `ContentRange` and `CompressionInvariant` prints their members, including free-text fields; not raw context content, and unchanged by this direction.
- **O-3.** The existing `core/schemas/package-info.java` "Contents" Javadoc will not list the new types because B may not modify it (AP-7).
- **O-4.** `ContextItem.equals`/`hashCode` (the record defaults) include the two identity members; two items differing only in their pair are unequal. This follows from the record representation (DC-1) and is a consequence of representation, not a security boundary and not an isolation mechanism.
- **O-5.** The versioning tension of `interfaces.md` §1.4 vs §24.1 and the `schema_version` question stay visible under `-51` (§8.4); this note does not decide the classification.

---

## 13. What this note does not establish

It establishes only that the five source-defined contracts (now 46 new members) have a reviewed closure table against `interfaces.md` v1.4.0, numbered design directions and a plan for B. It does **not** establish end-to-end tenant isolation, identity resolution, creation-time association, scope verification at any operation boundary, output validation, isolation fail-closed handling, audit capability, or full tenant-schema conformance of any type: those are specified in a contract whose banner still reads proposed, partly adopted as target requirements (§8.8), and are unimplemented, unowned or undesigned (`SOURCE-GAP-EXECPLAN-46`–`-53`), and carrying the pair on `ContextItem` is not enforcing it. It does not establish optimization quality, any saving, benchmark-substrate readiness, default-enable, production wiring or a composition root, readiness of any other P1 unit, or overall P1 readiness (`implementation-readiness-gate.md` §26 makes no finding about P1 and none is made here). It resolves no source gap, closes none (in particular not `SOURCE-GAP-EXECPLAN-45`), decides no open human question and records no approval. No file other than this note was created by `EXE-P1.1.A`; the contract corrections it cites are documentation edits committed separately at `a432a32`. **This revised note is awaiting human review and a fresh full `Approve EXE-P1.1.A`. Its being committed approves nothing and authorizes no execution.**

### 13.1 Relationship to the interim TECH-004 work (context only)

After this revision was written, an operator-directed, unregistered duplicate-block optimization was committed (`17bb05f`, `eda6c3c`, `a535ffe`; recorded in plan v1.1.30). It creates none of the five types and changes nothing in this closure. For the record only: it operates on user-input text, not on `ContextItem`s; it is non-canonical and is not the `T1.10` component; its unit-local decision record does not replace the `ReversibilityRecord` contract; its local tokenizer counts are not provider-billed savings; and it is disabled by default. This note defines no technique, request or result type for it or for `T1.10`.

---

## 14. Definition of Done — self-check (plan §19.2.3, `EXE-P1.1.A` row)

| Requirement | Met? | Where |
|---|---|---|
| Closure table complete and reproduced from the live files (26-member `ContextItem`, v1.4.0) | Yes | §3 (verbatim, by line range), §5 |
| No invented member, enum value, default or validation rule | Yes. Every row is **S**; the numbered directions AP-1 to AP-8 and choices DC-1 to DC-5 are human-directed and labelled **H**; range rules cite their source or convention; the non-blank requirement for the two identity members cites `interfaces.md` §5.1 L646–647, and the definition of blank (DC-5) is labelled human-directed, not sourced | §5, §10 |
| Deferrals disclosed | Yes | §6, §12 |
| Tenant-scope contract reproduced from the live source; carriage distinguished from every enforcement role; no isolation claim; residual gaps (`-40`, `-44`–`-53`) and the versioning tension kept visible | Yes. `SOURCE-GAP-EXECPLAN-45` reported open (narrowed, criterion 2 not satisfied); finding N-6 reported as decided in part (§8.8) with no implementation claim; the withdrawn caller/boundary assertion stays withdrawn | §0, §8, §12 |
| `SecurityClassification` inspected; no permissive representation accepted; no P0 class modified | Yes | §7 |
| §19.2.6 conditions stated; `AHD-X-2` kept open and unbroadened | Yes | §9 |
| Redacted `toString()`, range checks, tests and acceptance criteria agree with the plan's unit rows (v1.1.19 text, unchanged at v1.1.36) | Yes: one fixed string in §10.1 AP-5, §11 and the plan B row; ranges classified field by field; the B row's rejection of null/empty/blank identity members is reflected in DC-5 and tests BL and PV | §10.1, §10.2, §10.3, §11 |
| Fresh Maven baseline recorded accurately | Yes, as historical evidence of the original A; **no Maven or test command was run for this revision** | §2 |
| Revised-artifact status stated; fresh approval required; changes against `9fa58f8` and decisions needing approval listed | Yes | §0 |
| Evidence | This note, plus an Architect assessment (APPROVED WITH CONDITIONS) and a Reviewer assessment (PASS WITH REQUIRED FOLLOW-UP) of the refreshed 26-member closure, 2026-12-02, whose findings this text addresses, and a subsequent Verifier assessment (CONFORMANT WITH DOCUMENTED GAPS) reported with commit `23c660e`, made on SHA-256 `b8a97c81a14ec12d333a9e20fe99bae6d4752b995a8fd7550721820af4a7c918`; it does not cover later text. A separate, later Verifier assessment of the two targeted corrections (§0.4) returned PASS WITH DOCUMENTED LIMITATIONS on SHA-256 `8f2e5697704bbd518b0e646c7856bf380ce7c1897e9da92fd6e13430a63d2a46`; it does not cover the §0.4 paragraph on those corrections or this wording, both added afterwards. A file cannot state its own hash, so an assessment of the final text is recorded outside this note. None of the assessments named here covers the edits made after commit `a1957e2` (§0.4). All are evidence only, not approval | — |
| Blocker for B (summary; the full conditions are in §11 and plan §19.2.5 and §19.2.9) | **Yes:** `SOURCE-GAP-EXECPLAN-45` (open, narrowed) and the absence of a fresh `Approve EXE-P1.1.A` of this revised note; the DC-5 platform-wide validation-alignment decision, before B implements identity-pair creation or blank-value validation (timing undecided, plan §19.2.12); and, still to be met when B is started, the §19.2.5 preconditions, a fresh passing `mvn clean test`, a clean tree apart from `.vscode/settings.json` and a separate explicit `Execute EXE-P1.1.B`. Whether criterion (2) of `-45` is separately a B condition is open (§12). Not a blocker for revising A | §0, §8, §10.2.2, §11, §12 |
| Open at the time of this note (summary; register in §12). This note found no statement making any of these open items a condition of approving it | (1) The partial N-6 adoption is approved and unchanged. (2) Which statements of §49.2, §49.4 and §49.7 it covers, including "every other optimization fallback", is open; it does not extend to all of §49. (3) The restore rule (N-5) is a separate open decision. (4) The cross-document consistency finding is pending. (5) The DC-5 alignment decision and DC-5 timing are open (a prerequisite of B). Also open: how the `conventions.md` §13.11 fallback sentences stand under the partial adoption (a question separate from (4)), the two TS-5 sentences, and `-45` criterion (2) and whether it conditions B. A fresh full `Approve EXE-P1.1.A` is still required | §8.8, §10.2.2, §12 |
