# EAIOC S4-46 — C-05 D-38 Recovery Procedure Decision Package

**Status of this document: PREPARATION ONLY. D-38 is OPEN. Nothing in this file is a decision, an approval, an authorization or an amendment of any authoritative record.** The only operative-looking text is §8, which is labelled `PROPOSED — PENDING PRODUCT OWNER DECISION — NOT EFFECTIVE`.

Date: 2026-12-28. Continuation 36 (S4-46). Documentation only; read-only investigation. No code, test, build, package, CLI run, network, credential or provider activity occurred.

**Provenance labels used throughout:** SOURCE-STATED (a repository or evidence-backup document says it); REPORTED (an AI report says it; not reproduced here); VERIFIED FROM ARTIFACT (I read the artifact or ran a read-only git/hash command in this session); DERIVED (my inference from labelled facts); INFERRED (weaker than derived); PROPOSED; UNRESOLVED.

---

## 1. Executive recommendation

1. **Recommended option: B, narrowed — a bounded, prospective, evidence-only recovery procedure.** It does not use or revive V2 as written. It is a short sequence: (R1) read-only evidence recovery, (R2) a *separately registered and separately commanded* targeted verification of P2-1, P2-2 and P3-3 at a pinned current HEAD, (R3) independent read-only review of that evidence, (R4) a Product Owner D-40 decision made with that evidence. D-38 itself authorizes none of R2.
2. **Why not A (no procedure) or C (go straight to D-40):** D-39 — already decided — says *"current-code verification remains necessary before D-40"* and records P2-1, P2-2 and P3-3 as UNVERIFIED at the current HEAD (plan v1.1.57, D-39 record). A D-40 taken without it would rest on evidence the Product Owner has already said is missing. Option A is valid as a decision but its honest consequence is that D-40 can then only be "reject" or "defer"; it cannot be an evidence-based acceptance.
3. **Why not D (amend V2):** the Verifier's `NOT CONFORMANT` verdict is structural, not wording (§4). V2 also pins a target (`a573c54`) that is no longer HEAD, and two of its largest decision areas (its D-0 authorization-classification question and its D-6/D-12 historical-exception register) were answered later by D-37 and D-39. A clean, much smaller proposal is safer than patching 22 findings.
4. **Findings from the current-HEAD source inspection (inspection only, nothing run):** by reading, P2-1 and P2-2 appear *unchanged in mechanism* since the old audit baseline (the files that carry them are byte-unchanged since `a573c54`); P3-3 is *ambiguous as originally worded* because the adapter does honor the default when no per-request cap is given, so the original claim can only be a statement about the CLI path. None is verified, fixed or closed (§5).
5. **Three points the Product Owner must decide inside D-38 itself** (§8, Q1–Q3): how carried-in historical findings relate to the verdict rules of any later verification unit (the exact V-01 trap); whether the later verification may run build/tests (offline, no CLI, no network, no provider); and whether V2 is to be formally retired.
6. **Authority limit:** D-38 can decide only *whether a recovery procedure exists and what it is*. Acceptance or rejection of C-05 is D-40 and is not touched.

---

## 2. Repository provenance and preflight

| Item | Value | Label |
|---|---|---|
| Repository root | `D:/GenAI/Practice/Tok_Agent` | VERIFIED FROM ARTIFACT |
| Branch | `main` | VERIFIED |
| `HEAD` at start | `680d28fbb2d77b8fa5e5f426aab1eb410e83f6c2` | VERIFIED |
| `origin/main` after `git fetch origin` | `680d28fbb2d77b8fa5e5f426aab1eb410e83f6c2` (equal) | VERIFIED |
| Working tree at start | clean (`git status --short` empty) | VERIFIED |
| Plan version | `docs/execution-plan.md` v1.1.61 (header line 5) | VERIFIED |
| Latest continuation | S4-45 / Continuation 35 (commit `680d28f`); this work is Continuation 36 | VERIFIED |
| §18.14.12 milestone | recorded as roadmap only: NOT STARTED, NOT COMPLETE, NOT IMPLEMENTED, NOT EXECUTION-AUTHORIZED (plan header and S4-45 entry) | SOURCE-STATED |
| D-37 / D-39 | decided, records in plan v1.1.55 / v1.1.57 and `docs/EAIOC_Master_Plan_Human_Approval_Record.md` §10, §11 | SOURCE-STATED |
| D-38 / D-40 | OPEN in plan, approval record §12.5 and S4-45 | SOURCE-STATED |
| Pre-existing modified or untracked files | none | VERIFIED |

**V2 source artifacts (all outside the repository, in `D:\GenAI\Practice\Tok_Agent_evidence_backup\REM-P0.6.C-05-INDEPENDENT-AUDIT\`):**

| Artifact | SHA-256 (prefix) | Notes |
|---|---|---|
| `C05_Post_Commit_Recovery_Amendment_PROPOSED_v2.md` | `f98c5b88…fd62c` | Matches the hash both reviewers pinned. 656 lines per the Verifier. I did not re-read its full text; I read both review reports in full. |
| `C05_Recovery_Amendment_V2_Verifier_Review.md` | `1f231757…fa82` | Agent `eaioc-code-verifier`, 2026-12-05. Verdict **NOT CONFORMANT**. |
| `C05_Recovery_Amendment_V2_Architect_Review.md` | `604b9b7c…43d9` | Agent `eaioc-code-architect`, 2026-12-05. Verdict **APPROVE WITH CONDITIONS**. |
| `C05_Human_Acceptance_Readiness_and_Findings_Disposition.md` | `28ad6575…c6967` | The readiness register (the D-39 evidence basis). |

Both reports carry the provenance note that they are AI reviews started and briefed by the session that wrote V2: *not approval, not independent external assurance* (SOURCE-STATED, report headers). The evidence backup is outside version control; none of this evidence is durable in git.

---

## 3. Authority and decision-boundary table

| Decision | State | What it decided | What it did **not** decide | Source |
|---|---|---|---|---|
| **D-37** | DECIDED 2026-12-18 | Classification of the original authorization procedure: **"AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED."** | Not the reasoning or confidence; not acceptance; no waiver. | Plan v1.1.55; approval record §10 |
| **D-38** | **OPEN** | — (this package prepares it) | — | Master Plan v0.5 §15.1 row: "C-05 recovery procedure, if any" |
| **D-39** | DECIDED 2026-12-20 | **Bounded historical disposition** of the 18 findings and E-01..E-12; E-01 breach not established, E-11 unconfirmed, E-12 candidate only. | Not risk acceptance, not "fixed", not acceptance of the CLI/package, not a waiver, not authorization to implement or extend. States "current-code verification remains necessary before D-40." | Plan v1.1.57; approval record §11 |
| **D-40** | **OPEN** | — | — | Master Plan v0.5 §15.1 |
| `REM-P0.6.C-05` | IMPLEMENTED, TESTED, COMMITTED (`bb9832c`, `b2809d5`, `a573c54`), AI-VERIFIED, **HUMAN APPROVAL PENDING**; no `Approve` or `Reject` exists | | | Plan §18.14.9 |
| V2 amendment | PROPOSED / NOT APPROVED / NOT EFFECTIVE | | | Approval record §12.5 |

**Character of the Master Plan text (needs care).**

- **SOURCE-STATED:** the file is `docs/EAIOC_Master_Product_Architecture_Governance_Delivery_Plan_v0.5_PROPOSED.md`; its own label table defines `PLAN PROPOSAL` as *"New in this document; has no effect until a human approves it"* (line 48). The approval record adopted v0.5 through **MPD-01** ("Adopt EAIOC Master Plan v0.5 and its authority rules"), plus MPD-02, MPD-10, MPD-13 only, and states "No other decision is approved" and that D-37 to D-40 "remain open" (approval record §3, §5).
- **§10.3 containment** ("treat the CLI and packaged application as not accepted. Do not use it as acceptance evidence for a milestone, and do not extend it, until D-37 to D-40 are decided") is **explicitly labelled `PLAN PROPOSAL`** (v0.5 line 686).
- **§15.3** (v0.5 line 1332) lists D-37, D-38, D-39, D-40 as what blocks "Specific work: C-05 acceptance, CAP-012 and any CLI extension." The §15.3 table is not itself labelled `PLAN PROPOSAL`, but the approval record's own Part B §6 reads the adoption as covering "the plan's other rules that depend on no open decision" and excludes "any rule the plan marks as awaiting a decision" — and Part B is the recording session's interpretation, not an operator-approved statement.
- **UNRESOLVED:** whether MPD-01's adoption gives the §10.3 `PLAN PROPOSAL` containment operative force. Part A does not say; Part B does not address §10.3 specifically. **DERIVED:** the safe reading is that the containment is a *proposal that the operator has not separately approved*, but that the same restrictions are independently in force from other records (D-37 and D-39 both state that no extension of the CLI or package is authorized; the plan's authorization model requires an explicit command for any unit). I therefore treat the containment as binding in practice for this work without claiming it is separately adopted, and I do not upgrade it.
- **What D-38 can decide on its own:** whether to adopt a recovery procedure and its content, scope, owners and stop conditions. **What stays D-40:** acceptance or rejection of `REM-P0.6.C-05` and any resulting consequence for CAP-012, the CLI, or MS-01 exit.
- **Also relevant (SOURCE-STATED):** MS-01's exit criteria exclude CAP-012 "unless D-37 to D-40 have accepted C-05" (v0.5 line 883); MS-00 acceptance needs D-37 to D-40 dispositioned, and §15.3 allows that disposition to be "a deferral with owner."

---

## 4. Exact V2 Architect-versus-Verifier reconciliation

### 4.1 What V2 was

V2 was a ~44 KB proposed plan amendment (written 2026-12-05 against HEAD `a573c54`, plan v1.1.42 committed with v1.1.43/44 uncommitted) that defined: a new `Execute … RE-VERIFY <hash>` command; a pinned target (commit, tree, a 245-file inventory, a preserved JAR and its 375-entry manifest); a numbered re-verification procedure (cited as 9.1 to 9.16 in the reviews); an attempt ledger kept outside version control with a hash chain; a `Reject` command; an `ACCEPT-LIMITATION` / `DEFER` / `CORRECT` / `REFUTED` disposition scheme for findings; and a replacement of the unit's "Authorization state" cell. (SOURCE-STATED via the two review reports; I did not re-read V2's full text.)

### 4.2 Why it was `NOT CONFORMANT` — the failure mechanism

The Verifier's own summary (§3): *"The pinned identities and hashes are accurate. The procedure built on them is not adoptable as written: a PASS-class verdict appears unreachable while any carried-in P2 stands, the correction route appears unsatisfiable, and several safeguards can be bypassed or cannot be checked."* **It was not a wording defect.** Three structural mechanisms:

1. **The procedure could never reach a pass (V-01, BLOCKER).** V2 imported C-05's verdict thresholds ("no unresolved critical, high or material finding") while also carrying in P2 findings TD-1..TD-4 and P2-6 as "material"; P2s could be settled only by an `ACCEPT-LIMITATION` message that V2 allowed *only after* a PASS-class verdict. Circular: no pass without dispositions, no dispositions without a pass. The Architect found the same defect independently (H-1) and called it "a contradiction" rather than the challenge's "ambiguity".
2. **The only remedy path was broken (V-02, BLOCKER).** Any code or packaged-resource correction changes the JAR, so the comparison against the preserved JAR yields `J3` (FAILED); V2 gave no rule for who builds, preserves, hashes or re-bases a new baseline.
3. **The safeguards did not safeguard (V-03..V-08, HIGH).** Failed attempts could be relabelled `INTERRUPTED` and retried or erased with the external ledger (V-03); approval hashes and finding lists were never verified by the session (V-04); the harness-change check read an immutable commit and could never detect a change (V-05); required operator statements were session text with no durable location (V-06); the state cell would keep reading `NOT APPROVAL-ELIGIBLE` after a pass (V-07; Architect H-4); verdict-to-result mapping was incomplete (V-08; Architect M-5).

### 4.3 Verifier findings classified (all 22)

Classes: **BN** blocking non-conformance; **MP** missing prerequisite/evidence; **PI** contract or plan inconsistency; **AI** ambiguity or incomplete recovery control; **LO** recommendation/low observation; **NV** not independently verifiable from available artifacts. Evidence status of every row: REPORTED (the Verifier's report, SOURCE-STATED here; I did not reproduce its checks). *Authority* says who could correct it.

| ID | Class | Exact finding (label) | Why it matters | V2 treatment | Minimum correction for a conformant D-38 | Authority |
|---|---|---|---|---|---|---|
| V-01 | **BN** | PASS-class verdict conflicts with carried-in P2s | Procedure cannot succeed; dead end | Imports verdict thresholds; dispositions only after a pass | State explicitly how historical/carried findings interact with any later unit's verdict rules, naming each displaced provision, or avoid a PASS-class verdict (evidence-only outputs) | Product Owner (D-38 Q1) |
| V-02 | **BN** | Correction route cannot reach PASS (JAR baseline) | Remedy path unusable | JAR compared with preserved `a573c54` JAR | Do not hinge on JAR identity; any correction is a separate unit with its own verification | Later unit; Architect |
| V-03 | AI (HIGH) | Failed attempts can be laundered/erased (ledger) | Retry-until-green; no durable record | `INTERRUPTED` classification, external hash chain | Do not create a ledger; every outcome saved as a repository document | D-38 text |
| V-04 | AI (HIGH) | Approval hashes/lists never checked | Wrong hash accepted | Format stops only missing lines | Require the recording session to check commit, hashes and finding coverage against artifacts | D-38 text |
| V-05 | MP/AI (HIGH) | Harness-change detection verifies nothing | Cannot detect a changed agent/skill set | `git ls-tree` of immutable commit | Do not rely on it; state the harness caveat as a disclosed limit | D-38 text |
| V-06 | MP (HIGH) | Required evidence not durable/identifiable | Operator statements, `REVALIDATE` results not checkable by a new session | Session messages, no location or hash | Record verbatim with hash in the repository or the approval record | Product Owner records; session transcribes |
| V-07 | PI (HIGH) | State text contradicts approval path | `Approve` issued while row says not eligible | Replaced wording `NOT APPROVAL-ELIGIBLE` | No wording change in this D-38; D-38 changes no row state | D-38 text |
| V-08 | PI (HIGH) | Verdict→attempt-result mapping incomplete | Retry permission undefined | B-1..B-6 | Avoid attempt-state machinery | D-38 text |
| V-09 | AI (MED) | Test criterion can fail for non-source reasons | 3 skips unidentified; `JdkHttpTransportEvidenceTest` connects to `10.255.255.1:81` (VERIFIED in this session at test line 136) | 9.4 fixed count | A later verification unit must name test classes, not a count, and exclude or disclose that connect | Later unit |
| V-10 | AI (MED) | Export procedure incomplete | Cannot execute as written | `git archive` description | Not needed; no export | n/a |
| V-11 | AI (MED) | Demonstration oracle weaker than implied | No machine check | Script reading | No demo in D-38; any later CLI demonstration is its own decision | Later unit |
| V-12 | PI (MED) | Findings disposition gaps (P2-4 omitted) | Silent omission | Dispositions table | Keep all 18 findings and E-01..E-12 visible; D-39 already preserves them (SOURCE-STATED) | D-39 (done) |
| V-13 | AI (MED) | Circular/baseline-less criteria | Verifier marks its own criterion | 9.9 (1) and (11) | Evidence outputs, not a self-marking checklist | Later unit |
| V-14 | AI (MED) | Agents not told how to treat historical exceptions | Agent may BLOCK on E-02/E-03/E-09 | D-6 separates registers only | D-39 now records the exceptions; a later unit's brief must say they are historical, not current defects | Later unit |
| V-15 | PI (MED) | Command grammar/scope (`Execute … RE-VERIFY`) | Skills read `Execute` as full lifecycle | Adds a mode | Use only existing canonical `Execute <unit>`; propose no new verb | Product Owner |
| V-16 | AI (MED) | Failed verification leaves no durable record | `BLOCKED` run has no report | Report saved only before approval | Every outcome saved as a repository document | D-38 text |
| V-17..V-22 | LO | Manifest precision; `git status` weakness; 9.14 empty; §3 `AWAITING HUMAN APPROVAL` after FAILED; heading structure; D-0..D-13 answers not recorded | Editorial/precision | | None needed under Option B (they attach to V2's mechanism) | n/a |

### 4.4 Architect versus Verifier

| Topic | Architect (APPROVE WITH CONDITIONS) | Verifier (NOT CONFORMANT) | Reconciliation |
|---|---|---|---|
| Overall | "Structure is sound"; V2 may be shown to the operator for decisions only with the report | "As an adoptable text: no" | Both say V2 is not adoptable now. The Architect's conditional approval is a *design-level* opinion with 15 conditions (C-1..C-15) before any plan diff; it is not an approval and does not override the Verifier. |
| Verdict deadlock | H-1: contradiction | V-01: BLOCKER, structural | Agree on mechanism. |
| State cell after pass | H-4 | V-07 | Agree. |
| JAR baseline | Not raised | V-02 BLOCKER | **Only the Verifier found it.** |
| Ledger/finality, hash verification, harness check, evidence durability | Partly (M-4, L-1) | V-03, V-04, V-05, V-06 HIGH | The Verifier is materially stricter. |
| Failed unit reaching `AWAITING HUMAN APPROVAL` | H-2 | V-20 (low) | The Architect rated it HIGH; the Verifier LOW. Both agree it contradicts §18.12.4/§18.17. |
| History inaccuracies, SCI/DEFER, missing clause `8.7` | H-3, H-5, M-1 | Not raised | **Only the Architect found these.** |

**Which conditions are satisfiable by correcting the package alone** (D-38 text) versus needing more authority or evidence:

- *Satisfiable in the text:* V-01 (if the PO answers Q1), V-03/V-04/V-06/V-07/V-08/V-12/V-16 (by not building the V2 mechanism and by requiring repository-durable records), V-15, Architect C-1/C-2 (history statements, dangling reference), C-5 (no failed→approval transition), C-9, C-12/C-13.
- *Needs separate authority:* anything that changes plan/runbook/skills (Architect C-6, C-13), any new command (`Reject`, `RE-VERIFY`) — not proposed here.
- *Needs technical evidence:* V-09 and V-11 (test and demonstration identity) — only a later authorized unit can produce it; V-02 disappears only if no correction is attempted inside that unit.
- *Arises from V2's own mechanism and falls away if the mechanism is not adopted:* V-02..V-05, V-10, V-13, V-17..V-19 (**DERIVED**).

### 4.5 What has changed since V2 was written (VERIFIED FROM ARTIFACT)

- HEAD moved from `a573c54` to `680d28f`; plan from v1.1.42/44 (uncommitted working text) to committed v1.1.61. V2's pinned inventories, JAR hash and manifest therefore describe a code state that is not HEAD. Production code changed since: seven files under `control_plane/src/main` (`git diff --name-only a573c54 HEAD`): `LedgerMember`, `MemberResolver`, `ExecutionUsage`, `AnthropicMessagesExecutionPort` (commit `86447b5`, 2026-12-18), and `DuplicateBlockDecision`, `DuplicateBlockDecisionSink`, `PromptAssembler` (`REM-P0.5.B-01`, 2026-12-28).
- D-37 and D-39 were decided; V2's own "D-0" (was the unit BLOCKED) and "D-6/D-12" (historical-exception register) are therefore partly answered by D-37 and D-39 (**DERIVED**; V2 itself could not have anticipated their final wording).

---

## 5. Current-HEAD source-inspection matrix (inspection only)

**Method and limits.** I read source and test files at HEAD `680d28f` and compared with `a573c54` using `git diff --name-only` / `git diff`. I ran **no** test, Maven, build, CLI, jar or network operation. Therefore **nothing below is behavioral verification and no finding is marked VERIFIED, FIXED or CLOSED.** "Test appears to cover" means the test source asserts it; I did not run it.

**Files changed in production since the old audit baseline (VERIFIED FROM ARTIFACT):** only the seven listed in §4.5. **Unchanged since the baseline (not in that diff):** `AnthropicProviderFactory`, `CliReport`, `CentralExecutionLayer`, `CliConfiguration`, `LedgerObservability`, `EntryAssembler`, `JdkHttpTransport`.

### P2-1 — provider request ID not surfaced

| # | Required item | Result |
|---|---|---|
| 1 | Original finding and evidence | Register §8: `JdkHttpTransport` captures the `request-id` header; the port's `Observation` carries `providerRequestId`; it is delivered only if an observer exists; the factory builds the port without an observer; `CliReport.render` prints only EAIOC ids. Severity P2; "Before C-05 acceptance: not required by the registered contract." (SOURCE-STATED) |
| 2 | Governing production code / tests | `JdkHttpTransport.java:83` (header read); `AnthropicMessagesExecutionPort.java` `Observation` record (~l.139), `observe()` (~l.178–192, early `return` when `observer == null`); `AnthropicProviderFactory.java:43` calls `AnthropicMessagesExecutionPort.withJdkTransport(AnthropicConfig.fromEnvironment(environment))`; one-argument overload at port l.201 builds `new AnthropicMessagesExecutionPort(config, new JdkHttpTransport(...))` (two-argument constructor, no observer argument; the constructor body was not read). Tests: `AnthropicObservationTest` (located by name and grep for `providerRequestId`; not opened) |
| 3 | What changed after baseline | Commit `86447b5` changed the port by +241 lines. The `observe(...)`/`providerRequestId` handling still passes `response.providerRequestId()` (diff shows only `rawStopReason(response.body())`→`rawStopReason(root)` for that line). The factory, `CliReport` and `CentralExecutionLayer` are **unchanged** |
| 4 | Current inspection observation | By reading, the production CLI construction path still creates the port with **no observer**, so a provider request id is captured by the transport but not delivered to any consumer on that path, and `CliReport` has no provider-request-id field (grep of `application/*.java` found none). **Inspection suggests the P2-1 mechanism persists** |
| 5 | Existing test coverage | `AnthropicObservationTest` presumably targets observation delivery at port level (file not opened); no test I located asserts the CLI path surfaces the id. Not run |
| 6 | Behavioral verification still needed? | Yes, if the Product Owner wants current evidence. Safe narrow form: run the one named test class and a source assertion; no CLI, no network |
| 7 | Code correction needed? | **Cannot be determined without executing a separately authorized unit.** The register itself says a fix would not help timeouts and that the item is "not required by the registered contract" |

### P2-2 — unmeasured tokens logged as zero

| # | Required item | Result |
|---|---|---|
| 1 | Original finding | Register §9: `EntryAssembler.lng` writes `0L` for non-evidenced members; `LedgerObservability` logs `tokens.input/output/avoided` as numbers; `ledger.verified=false` cannot separate a real value from a placeholder `0`; `placeholder_fields` lists only the two cost fields. Scope: `LedgerObservability` is an approved P0 class outside C-05's files |
| 2 | Governing code/tests | `LedgerObservability.java` l.61–63 (`control_plane.tokens.input/output/avoided`), l.66 (`ledger.unverified_estimate.count`), l.69–74 (`ledger.verified`; `ledger.placeholder_fields` = only `control_plane.cost.estimated` and `control_plane.cost.saved`); `EntryAssembler.java` `lng(...)` calls; test `LedgerObservabilityTest` |
| 3 | What changed after baseline | **None to those files** (not in the diff list). `86447b5` changed `MemberResolver`/`LedgerMember`/`ExecutionUsage`: the diff concerns reasoning-token inclusion and `cost.output` resolution (`REM-P0.6.C-06`), not token-count placeholders. Commit `1a7a525` (2026-11-28, which labelled the cost placeholders) is an ancestor of `a573c54`, i.e. already in the baseline the audit saw |
| 4 | Current inspection observation | `tokens.input/output` still log the entry's numeric fields directly with no per-field placeholder label; the label list still names only the two cost fields. **Inspection suggests the P2-2 mechanism persists.** Whether a given run's value is a real zero or a placeholder cannot be told from the log line alone (inspection of the code path) |
| 5 | Test coverage | `LedgerObservabilityTest` covers the cost-placeholder labelling added in `1a7a525`; I located no test asserting token-field labelling. Not run |
| 6 | Verification needed | Yes: a narrow read-only check of the log field set for an unverified entry |
| 7 | Correction needed? | **Cannot be determined without executing a separately authorized unit.** A fix would touch an approved P0.1 class — a plan/authority question (the Architect already flagged this as M-11 in V2 review) |

### P3-3 — default-max-tokens variable has no effect

| # | Required item | Result |
|---|---|---|
| 1 | Original finding | Register: "Required default-max-tokens variable has no effect"; disposition "Accept; document"; source row `AnthropicMessagesExecutionPort.buildBody` — "No wrong behavior" |
| 2 | Governing code/tests | `AnthropicConfig.java` l.83–104 (`EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS` required, ≥1); `AnthropicMessagesExecutionPort.java:310` `root.put("max_tokens", request.maxOutputTokens() != null ? request.maxOutputTokens() : config.defaultMaxTokens())`; `CentralExecutionLayer.java:272–278` (`maxOutputTokens` = gate's `outputCapTokens`, null if no cap); `CliConfiguration.java` l.58 lists `maxOutputTokens` among run keys and l.100 builds `BudgetConstraints` from `run.integer("maxOutputTokens")`. Tests: `AnthropicMessagesExecutionPortTest` l.101–107 `nullMaxOutputTokens_usesTheOperatorConfiguredDefault_neverAnInventedNumber` (asserts `"max_tokens":256`) |
| 3 | What changed after baseline | The `max_tokens` line is textually the same at `a573c54` (l.271) and HEAD (l.310); only its position moved. `CliConfiguration` and `CentralExecutionLayer` unchanged |
| 4 | Current inspection observation | **The adapter does honor the default whenever the request carries no `maxOutputTokens`** (source and test agree). The original "no effect" claim therefore cannot be about the adapter in isolation; it can only mean that on the CLI path a per-request cap is always supplied (the run configuration appears to require `maxOutputTokens`) so the environment default is never selected. I did **not** trace whether `post.limits().outputCapTokens()` can still be `null` for a CLI run; that is UNDETERMINED |
| 5 | Test coverage | Adapter-level behavior appears covered (above). No test I located asserts the CLI-path claim. Not run |
| 6 | Verification needed | Low-value, narrow: confirm by reading plus one targeted test whether the default is reachable from the CLI path |
| 7 | Correction needed? | **Cannot be determined** without that trace; the register had already classed it "no wrong behavior" |

### Evidence-recovery findings (E-11, E-12, and carried items)

- **E-11 (UNCONFIRMED).** SOURCE-STATED (plan v1.1.57 D-39 record): the original Reviewer reports 2, 4 and 5 that underpin it were not located. In this session I listed the evidence backup's `REM-P0.6.C-05-2026-12-04/**review**` paths and found demo/build artifacts and `reviews/registration/amendment-v1.1.40-code-review-1.md`, but I did **not** run an exhaustive search and make **no claim** that the reports are absent. Status: remains UNRESOLVED; a read-only recovery pass (R1) is the correct next step.
- **E-12 (CANDIDATE ONLY).** The open point is a requirement/provenance question (was the `Governance-*` trailer convention mandatory for C-05?), not a missing artifact. No code or evidence search changes it. Needs an Architect/Product Owner reading of the plan hierarchy.
- **P1-1 / P1-2 / P2-7 / P3-9 and E-02..E-10** are historical per D-39 and cannot be cured retroactively by any procedure; D-38 should not pretend to.
- **I did not expand into the other 15 findings** (instruction §6); their recorded states stand.

**Summary of inspection:** P2-1: mechanism appears to persist. P2-2: mechanism appears to persist. P3-3: claim ambiguous; adapter honors the default. **All three: behavioral verification remains necessary and has not been performed.**

---

## 6. Options A–D compared

| | **A — No recovery procedure** | **B — Bounded prospective procedure (narrowed)** | **C — Direct D-40, D-38 undecided or deferred** | **D — Adopt or amend V2** |
|---|---|---|---|---|
| What it is | D-38 decided as "no recovery procedure adopted"; C-05 stays HUMAN APPROVAL PENDING | Sequence R1–R4 of §7, evidence-only, nothing authorized by D-38 itself | Product Owner decides D-40 on existing evidence | Correct V2's 22+ findings and adopt it |
| Fit with Master Plan §15.3 | Consistent: D-38 is *decided* (as "none") | Consistent | **Procedurally inconsistent.** §15.3 lists D-37–D-40 together as blockers for "C-05 acceptance, CAP-012 and any CLI extension"; D-38 undecided leaves that blocker standing. A deferral-with-owner is permitted only for MS-00 acceptance, not for C-05 acceptance | Consistent in form |
| Evidence sufficiency for D-40 | **Insufficient**: D-39 itself says current-code verification is necessary before D-40; A provides no route to it | Provides the route | **Insufficient** for the same reason | Provides a route, but a defective one |
| Effect on D-40 | D-40 becomes a "reject or defer" decision in substance | D-40 informed by R2/R3 evidence | D-40 cannot be evidence-based | Delayed by a re-review cycle |
| Effect on CAP-012, MS-01, milestone | CAP-012 excluded from MS-01 acceptance (v0.5 l.883); milestone's reuse path stays blocked; independent work (anything not depending on the CLI) is unaffected | Same until D-40; R2 may inform it | Same | Same |
| Independent work still permissible? | Yes — v0.5 §10.3: "Work that does not depend on the CLI is not blocked by C-05" (a `PLAN PROPOSAL` statement; consistent with D-37/D-39 records) | Yes | Yes | Yes |
| Risk | Locks C-05 into unaccepted limbo; wastes the existing implementation | Scope creep into a new governance regime; requires a later registered unit | Acceptance on unverified evidence; breaks D-39's stated precondition | The Verifier's structural defects; pins a stale target; large new governance mechanism for a documentation-scoped decision |
| Circularity | none | handled in §7 (technical evidence for D-40 ≠ milestone acceptance evidence) | none | V-01 circularity is its core defect |

**Preferred: B (narrowed).** Rationale: it is the only option that is consistent with §15.3, with D-39's stated precondition, and with the evidence actually available, while adding no new command, ledger, JAR-identity regime or state machine. Its honest limits: it only *prepares* D-40; it depends on a later, separately registered and commanded unit (R2) that does not exist; and the Product Owner must answer Q1–Q3. If the Product Owner prefers not to authorize any future unit, the coherent alternative is **A**, with D-40 then expected to be "reject or defer" — not C.

**On circularity (instruction §7).** Two evidentiary purposes must not be collapsed: (a) *technical verification evidence about C-05 itself* — read-only checks of the three open items at a pinned HEAD, informing D-40; and (b) *milestone acceptance evidence* — using the CLI/packaged path to show the Single-Provider End-to-End Vertical Slice works. The containment text bars (b) until D-37–D-40 are decided and bars *extending* the CLI; it does not bar (a), because verification about C-05 is neither milestone acceptance nor extension. D-38 therefore permits (a) only through a later authorized unit, and forbids (b) until D-40 is decided and a separate milestone authorization exists.

---

## 7. Recommended recovery sequence, stop conditions and non-decisions

**Sequence (each stage a separate evidence/authority stage; none implies the next):**

| Stage | Content | Authority needed | Output | Not allowed |
|---|---|---|---|---|
| **R0** | Product Owner decides D-38 (this package) | Product Owner | Record in the approval record (a later documentation commit, **not made now**) | Anything operative before the PO decides |
| **R1 — Evidence recovery (read-only, documentation)** | Search the evidence backup and repository for E-11's Reviewer reports 2/4/5 and any E-12 provenance; record found/not found with paths and SHA-256; state search scope | Operator instruction in session; no code or tests | A repository document listing what was found and what was not; no inference from absence | Reconstructing a report's content from other reports |
| **R2 — Targeted current-HEAD verification** | **A future unit, proposed only, not registered:** verify P2-1, P2-2, P3-3 at a pinned HEAD by (i) source reading and (ii) named, offline, targeted test classes; no packaging, no CLI/jar run unless the authorizing command explicitly says so, no network, no provider, no credentials | A new unit registered by the Product Owner (identifier **not** reserved here) and an explicit canonical `Execute <id>` | Per-finding status: `PRESENT`, `ABSENT`, or `UNDETERMINED`, with the exact HEAD, commands and outputs | Code changes; counting a pass as C-05 acceptance; the V-09 non-loopback connect in `JdkHttpTransportEvidenceTest` must be excluded or disclosed |
| **R3 — Independent read-only review** | Fresh Architect and Verifier sessions review R1/R2 outputs; reports saved as repository documents even if `BLOCKED` | Same session authority; agents never approve | Review reports (evidence only) | Using the sessions that wrote R2 |
| **R4 — D-40** | Product Owner decides acceptance or rejection (or defers) knowing R1–R3 | Product Owner | Decision record | Treating R1–R3 as acceptance |
| **R5 — Corrections, if any** | Any code change for a confirmed finding is its own unit proposal | Product Owner + explicit `Execute` | — | Retroactive authorization |

**Stop conditions (stop and report, do not continue):** any current-code finding rated P0 or P1; R2 would need a provider call, credential, spend or network; HEAD moves in a file covered by R2 before R3 completes (re-pin); a reviewer returns `BLOCKED` or `PENDING`; any attempt to use the C-05 CLI/package as milestone acceptance evidence; any instruction being read as an approval it is not; a source conflict between two authoritative records that has no documented resolution.

**Explicit non-decisions of the procedure:** no recovery of the historical authorization defect (E-02/E-03 cannot be cured); no waiver, risk acceptance, "fixed" or "closed" for any of the 18 findings or E-01..E-12; no new command, ledger or state; no change to plan rows, runbook, skills or agents; no registration or reservation of `REM-P0.6.C-07` or any identifier.

**Preserved controls (SOURCE-STATED):** fail-closed and default-off behavior of the existing path — the CLI forces the duplicate-block stage off at highest property precedence (`REM-P0.5.B-01`, `EaiocCliForcedOffTest`) and all real-provider paths fail closed without pricing, tokenizer and overhead settings (S4-45). The procedure must not weaken them.

---

## 8. Proposed D-38 decision text

> **PROPOSED — PENDING PRODUCT OWNER DECISION — NOT EFFECTIVE. This text has no force until the Product Owner decides it and a later documentation commit records that decision. It is not recorded in `docs/EAIOC_Master_Plan_Human_Approval_Record.md`, `docs/execution-plan.md` or any other authoritative record.**
>
> **Decision D-38** (Master Plan v0.5 §15.1: "C-05 recovery procedure, if any"). The Product Owner decides that, for `REM-P0.6.C-05` only, a bounded, prospective, evidence-only recovery procedure exists, as follows. **Recommended option: B (narrowed).**
>
> **1. Scope.** The procedure concerns only `REM-P0.6.C-05` (the local CLI and packaged application). It gives no authority over any other unit, capability, gate, milestone, ADR or source gap, and sets no product-wide rule.
>
> **2. Preserved decisions.** D-37 stands exactly as decided ("AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED"). D-39 stands exactly as decided (bounded historical disposition; not risk acceptance, not "fixed", not acceptance of the CLI or package, not a waiver, not authorization). All 18 findings and exceptions E-01 to E-12 keep their D-39 statuses, including E-01 breach not established, E-11 unconfirmed and E-12 candidate only. Nothing in this decision reclassifies, waives, closes or accepts any of them.
>
> **3. D-40 stays open.** Acceptance or rejection of `REM-P0.6.C-05` is not decided here and is reserved to D-40. `REM-P0.6.C-05` remains HUMAN APPROVAL PENDING; no `Approve` or `Reject` exists.
>
> **4. Procedure.** (R1) A read-only documentation pass recovers the E-11 Reviewer reports and any E-12 provenance, recording found and not found with paths and hashes; absence is reported, never inferred around. (R2) A later, separately proposed unit — not registered by this decision and with no identifier reserved — may verify P2-1 (provider request id), P2-2 (unmeasured tokens logged as zero) and P3-3 (default max-tokens) at a pinned HEAD, by source reading and named offline targeted tests, producing per-finding status `PRESENT`, `ABSENT` or `UNDETERMINED`. (R3) Fresh, independent read-only Architect and Verifier reviews examine that evidence; their reports are saved as repository documents whatever their verdict. (R4) The Product Owner decides D-40 with that evidence. (R5) Any code correction is a separate unit.
>
> **5. Evidence distinction.** Verification evidence about `REM-P0.6.C-05` (for D-40) is distinct from milestone acceptance evidence. The C-05 CLI and packaged application are not used as acceptance evidence for the Single-Provider End-to-End Vertical Slice or any milestone, and are not extended, until D-37 to D-40 are decided and a separate authorization exists.
>
> **6. Decision points (Product Owner to choose):**
> - **Q1 — verdict handling.** *(Recommended: yes.)* The R2 unit produces an evidence report only; carried-in findings P2-1, P2-2, P3-3 and the other historical findings are inputs to it, not conditions that make it `BLOCKED`, and it issues no pass/fail verdict on C-05 as a whole. Dispositions occur only at D-40. [This displaces the C-05 "verdict thresholds" for R2 only; if the Product Owner declines Q1, R2 cannot be framed and the coherent choice is Option A.]
> - **Q2 — execution scope of R2.** *(Recommended: yes.)* R2 may run offline, targeted tests (no packaging, no CLI or jar run, no network, no provider, no credentials, no spend). Any broader run, including `PackagedCliIT`, needs its own explicit authorization.
> - **Q3 — V2.** *(Recommended: leave unchanged.)* V2 remains PROPOSED, NOT APPROVED, NOT EFFECTIVE and is not the D-38 procedure; formal retirement of V2 is not decided here.
>
> **7. Stop conditions.** Stop and report if: a current-code P0 or P1 finding appears; R2 would need a provider call, credential, spend or network; HEAD changes in a covered file before R3 ends; a reviewer returns `BLOCKED` or `PENDING`; the C-05 CLI or package is proposed as milestone acceptance evidence; or any instruction is read as an approval it is not.
>
> **8. What this decision does not do.** It authorizes no implementation, no test, no build, no packaging, no CLI extension or demonstration, no provider call, credential use or spend, and no execution of any unit. It does not register, reserve or approve any unit or identifier (including `REM-P0.6.C-07`). It approves no Capability Gate, ADR, tokenizer, source gap or milestone, does not authorize the Single-Provider End-to-End Vertical Slice, and does not accept residual technical risk. It changes no row state, plan text, runbook, skill or agent.
>
> **Status after this decision (if approved as written):** D-38 DECIDED (bounded recovery procedure); D-40 OPEN; `REM-P0.6.C-05` HUMAN APPROVAL PENDING — NOT ACCEPTED.

---

## 9. What remains blocked after adopting the proposed procedure

| Item | Status after D-38 (if approved) | Needs |
|---|---|---|
| C-05 acceptance / rejection | Still blocked | D-40, after R1–R3 |
| CAP-012 and any CLI extension | Still blocked (§15.3) | D-40 accepting C-05 |
| MS-01 exit (CAP-012 excluded unless C-05 accepted) | Still blocked | D-40 |
| R2 verification | Not authorized | New unit registered by the PO and an explicit `Execute` |
| Any code correction for P2-1/P2-2/P3-3 | Not authorized | Separate unit proposal |
| Single-Provider End-to-End Vertical Slice | Not started, not authorized | Separate authorization after D-40 or a different named harness |
| Requests A and B, ADR-0005, `SOURCE-GAP-EXECPLAN-40`/`-45`/etc. | Unchanged, open | Their own decisions |
| Live provider run | Not authorized | Credentials, spend and currency (Request A), tokenizer (Request B), D-34 pricing freshness, MPD-14 |

---

## 10. Product milestone impact

The **Single-Provider End-to-End Vertical Slice** remains `APPROVED FOR ROADMAP RECORDING — NOT STARTED — NOT COMPLETE — NOT EXECUTION-AUTHORIZED` (plan v1.1.61 §18.14.12, unchanged). No C-05 CLI/packaged-application evidence was used, run or extended in this work. The S4-45 "Option A" idea (reuse the existing local/loopback path) still waits on D-38 and D-40; this package neither advances nor blocks it beyond what §15.3 already states.

---

## 11. Whole-product dashboard (recomputed from live Section S)

Section S of `docs/governance/EAIOC-master-documentation-gap-register-20261218.md` was parsed from the repository file (VERIFIED FROM ARTIFACT, scratch parse, not committed): **107 rows.**

| Total | Resolved | Partial | Open | Blocked | Product Owner decisions | Not applicable | Unresolved/partial (partial + open + blocked + PO) | Closure |
|---|---|---|---|---|---|---|---|---|
| 107 | 53 | 12 | 6 | 11 | 24 | 1 | 53 | 53/107 = **49.53%** (half-up, two decimals); 53/106 = 50.00% with the N/A row excluded |

No row moved. No row was created or changed by this preparation (D-38 is a decision on an existing C-05 matter, not a new gap row).

---

## 12. Exact next human decision request

**Review the proposed D-38 text in §8 and explicitly approve it, amend it, or reject it** — including your answers to Q1 (verdict handling), Q2 (R2 execution scope) and Q3 (V2). Do not decide D-40 at the same time. No command is issued by this package.

---

## 13. Disclosed limits of this preparation

- I read both V2 review reports in full, the Master Plan §10.3 / §12.6 / §15, the approval record's Parts A/B and §10–§12, and plan §18.14.9's C-05 chronology and D-37/D-39 records. I did **not** re-read V2's own 656-line text, the full readiness register (only §8, §9 and the disposition rows), or every C-05 finding; the Verifier's and Architect's findings are cited as REPORTED.
- Source inspection is not behavioral verification; no test result is cited as current.
- The evidence backup lives outside git; hashes above are of files as they exist now, not of any committed copy.
- No independent reviewer examined this package.
- No claim is made about whether Master Plan §10.3 has force; §3 records the question as UNRESOLVED.
- No authoritative record was edited.

**Terminal status:**

`D-38: OPEN — PROPOSED DECISION PACKAGE PREPARED — AWAITING PRODUCT OWNER`
`D-37: DECIDED — PRESERVED`
`D-39: DECIDED AS BOUNDED HISTORICAL DISPOSITION — PRESERVED`
`D-40: OPEN — NOT DECIDED`
`REM-P0.6.C-05: HUMAN APPROVAL PENDING — NOT ACCEPTED`
`PRODUCT MILESTONE: APPROVED FOR ROADMAP RECORDING — NOT STARTED — NOT EXECUTION-AUTHORIZED`
`IMPLEMENTATION / TEST / PROVIDER / SPEND AUTHORIZATION: NOT GRANTED`
