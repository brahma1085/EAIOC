# EAIOC S4-47 — C-05 D-38 Evidence-Completeness Supplement

**Status: PREPARATION ONLY. D-38 is OPEN. Nothing here is a decision, an approval or an authorization.** This supplements, and does not rewrite, `EAIOC-C05-D38-Recovery-Procedure-Decision-Package-S4-46.md` (commit `0cfb1d2`). Date 2026-12-28. Documentation only; no code, test, build, CLI, network or provider activity.

## 1. Scope and non-repetition boundary

Exactly three gaps disclosed in S4-46 §13 are addressed: **(A)** V2's own text was not read end to end; **(B)** `AnthropicObservationTest` was not opened (P2-1); **(C)** E-11's Reviewer reports 2, 4 and 5 were not searched for exhaustively. Not repeated: the S4-46 preflight, the P2-2 and P3-3 inspections (carried forward unchanged), the 18-finding set, the Architect/Verifier reports, and any recomputation of Section S.

## 2. Minimal provenance

| Item | Value | Label |
|---|---|---|
| Repo / branch | `D:/GenAI/Practice/Tok_Agent`, `main` | VERIFIED |
| `HEAD` = `origin/main` at start | `eb01bac53b293865be748a0c074b33e653aecee0` (after fetch); tree clean | VERIFIED |
| Plan | `docs/execution-plan.md` v1.1.61 | carried from S4-46 |
| S4-46 artifacts | package `0cfb1d2`; Continuation 36 entry `eb01bac` | VERIFIED |
| Cumulative report ends at | S4-46 / Continuation 36, so this is Continuation 37 | VERIFIED |
| V2 artifact | `D:\GenAI\Practice\Tok_Agent_evidence_backup\REM-P0.6.C-05-INDEPENDENT-AUDIT\C05_Post_Commit_Recovery_Amendment_PROPOSED_v2.md`, 656 lines, SHA-256 `f98c5b881508079c54bdd010223e46dff6e097f2d4a9410cfdb8e44669fcd62c` (unchanged since S4-46 and since both reviews pinned it) | VERIFIED |

## 3. Work item A — V2 read in full

I read all 656 lines. **Conclusion: S4-46's central conclusion stands — V2 has structural defects and must stay unapproved. Two S4-46 statements need nuance and one new fact is material (below).** Line numbers refer to the V2 file. "Accurate" means S4-46's interpretation matches V2's text.

### 3.1 Clause map for the 22 Verifier findings

Classes: **SB** structural blocker; **MV** missing evidence; **AM** ambiguity; **IC** ineffective control; **SL** stale baseline; **NB** non-blocking. "Fix route": **D38** = a corrected D-38 text can address it; **AUTH** = needs separate authority; **EVID** = needs technical evidence from a later unit; **MOOT** = arises only from V2's own mechanism and disappears if that mechanism is not adopted.

| ID | V2 clause(s) / omission | S4-46 reading | Class | Fix route |
|---|---|---|---|---|
| V-01 | l.140 (X-3), l.321 ("Verdict thresholds apply"), l.328 (B-3), l.399–400, l.480–483 (P-1..P-4), l.571 (T9 after T8b) | Accurate, but see nuance N1 | SB | D38 (Q1) |
| V-02 | l.311–312 (J3 = FAILED), l.214, l.444–447 (12.3, closing sentence) | Accurate with nuance N2 | AM / SB for the correction path | AUTH + MOOT |
| V-03 | l.363, l.365 (10.4), l.372, l.339–343, l.591 | Accurate | IC | MOOT / D38 |
| V-04 | l.487–496, l.503 (13.1 checks only a missing line or premature message) | Accurate | IC | D38 |
| V-05 | l.215 (`git ls-tree a573c54`, an immutable commit), l.237–239, l.218 | Accurate. **New confirmation:** `git ls-tree a573c54 -- .claude/settings.json .vscode/settings.json` returns both as tracked, contradicting l.218 | IC | D38 |
| V-06 | l.49, l.113–121, l.125, l.264 (`boundary item 2` is undefined; operator statements are session messages) | Accurate | MV / AM | D38 |
| V-07 | l.537 (`NOT APPROVAL-ELIGIBLE`), l.549 (runbook), l.63 (2.2) | Accurate | SB (plan inconsistency) | D38 |
| V-08 | l.326–331 (B-1..B-6), l.369–376 (events) | Accurate; B-6 vs l.376 (`STOPPED`) confirmed | AM | MOOT |
| V-09 | l.288 (fixed 3 skips) | Accurate; environment cause verified in test source (S4-46) | AM | EVID |
| V-10 | l.285–286 (no revision, path filter or format given) | Accurate | AM | MOOT |
| V-11 | l.290 ("exit code alone is not a pass", no machine check) | Accurate | IC | EVID |
| V-12 | l.418–432 (no committed-record-behind finding; carried findings use `TD-n`), l.453–466 | Accurate. **New:** see N3 | AM / SL | D38 |
| V-13 | l.293 (Verifier marks criterion 11), l.141 (X-4) | Accurate | AM | MOOT |
| V-14 | l.294, l.384, l.610 | Accurate | AM | D38 (later-unit brief) |
| V-15 | l.243–266, l.262 | Accurate | AM | AUTH |
| V-16 | l.296 (report saved before an approval request only) | Accurate | MV | D38 |
| V-17 | l.214 (manifest recipe) | Accurate | NB | MOOT |
| V-18 | l.297 (`git status` before/after) | Accurate | NB | MOOT |
| V-19 | l.298 (SHOULD retain output) | Accurate | NB | MOOT |
| V-20 | l.571, l.581 (T8a `FAILED` to T9, status `AWAITING HUMAN APPROVAL`) | Accurate | NB (but the Architect rated it HIGH) | MOOT |
| V-21 | l.41 (`### PCR-n` headings) | Accurate | NB | MOOT |
| V-22 | l.598–641 (answers live outside the proposed plan language, l.38–553) | Accurate | NB | MOOT |

### 3.2 Nuances and the one new material fact

- **N1 (V-01).** V2 contradicts itself: l.321 says the C-05 "Verdict thresholds" apply (no unresolved material finding), while l.328 lists only P0/P1 as `BLOCKED` conditions and l.399 lets a P2 be dispositioned only at approval, after a PASS-class verdict (l.480). So "a pass is unreachable" is the Verifier's reading; the text does not fix one reading. That is still disqualifying (an adoptable text cannot leave a verdict rule contradictory), and it is why Q1 must be answered explicitly. S4-46 §4.2's wording ("could never reach a pass") should be read as the Verifier's reading of an internal contradiction.
- **N2 (V-02).** l.444–447 does say a plan correction records "the new target commit, tree and inventories" after a correction unit is approved. Inventory C (l.208–214) contains the preserved JAR and its manifest, so re-pinning is arguably implied. What V2 still does not say is who builds and preserves the new JAR or how J1–J3 compare. The finding is a real gap but less absolute than "nothing says".
- **N3 (new, material).** V2's PCR-12A (l.449–467) records **eleven exceptions as confirmed**, calls E-02, E-03 and E-09 "explicit violations", and states E-12 and E-01 as established (l.466). **D-39, decided later, is narrower:** E-01 breach not established, E-07 not a confirmed exception, E-12 candidate only, E-11 unconfirmed, E-02/E-03 linked to D-37. V2's register is therefore superseded by D-39 and cannot be reused as written. Likewise V2 l.56 asserts the 14:34 instruction was "not a fresh `Execute`", where D-37 says only that "the available evidence does not establish" it. Both strengthen the S4-46 reasons for not patching V2.
- No S4-46 finding was found to be wrong in substance. P2-4's omission (V-12) is confirmed from the V2 table (l.418–432).

**Effect on S4-46:** none on the recommendation; N1–N3 sharpen it.

## 4. Work item B — `AnthropicObservationTest` (inspection only; not run)

File read in full: `control_plane/src/test/java/com/eaioc/controlplane/providers/adapters/anthropic/AnthropicObservationTest.java` (193 lines). Collaborators read: `AnthropicMessagesExecutionPort` constructors and `withJdkTransport` overloads, `AnthropicProviderFactory`.

1. **What it is intended to establish.** Its own Javadoc: "`REM-P0.6.C-04C`: the per-attempt `Observation`. Offline only." It checks, for a port **constructed with an observer**, that the `Observation` carries outcome, HTTP status, provider request id, stop reason, cache counts and latency, drops unsafe or absent provider text, never embeds prompt/key/response, is delivered exactly once per failure class, and that a throwing observer never changes the result. One test (l.163–182) checks `JdkHttpTransport` reads the `request-id` header case-insensitively against a `127.0.0.1` loopback `HttpServer`.
2. **Captured and surfaced through the production path?** **No — it is port-level and transport-level only.** It constructs `new AnthropicMessagesExecutionPort(CFG, transport, sink::add)` (l.41–43). It never touches `AnthropicProviderFactory`, `CentralExecutionLayer`, `CliReport` or the CLI.
3. **Does production wiring install that observer?** **No, by source reading.** `AnthropicProviderFactory.java:43` calls the one-argument `withJdkTransport(config)` (port l.201), which builds the port with no observer. A repository-wide grep shows the observer-taking `withJdkTransport(config, observer)` is called only from the test tree (`RealProviderDemo.java:52`); `main` has no caller. The test itself pins this default (`noObserver_isTheDefault_andBehaviorIsUnchanged`, l.155–160).
4. **Gap between tested and production path?** **Yes.** The capability (capture and sanitize the id, deliver it to a consumer) exists and is tested at port level; the production CLI path neither supplies a consumer nor prints a provider request id (S4-46 grep of `application/*.java`).
5. **Evidence value at current HEAD.** **Partial/structural.** Source inspection of the test supports "the mechanism exists and is designed to be content-free"; it provides **no** evidence that a provider request id reaches an operator on the CLI path. It does not change the S4-46 P2-1 assessment ("mechanism appears to persist"); it makes the reason sharper: the gap is wiring, not capture. The test has not been run in S4-47, so no pass/fail or runtime claim is made. P2-1 is **not** VERIFIED, FIXED or CLOSED.
6. **Smallest separately authorized verification, if wanted.** (a) Run only `AnthropicObservationTest` offline — this would show port-level behavior only. (b) The production-path claim is already established by source reading; **no existing test covers it**, so a behavioral test of it would be a new test, i.e. a code change, which is a separate unit decision. Also note for the test-safety review: this class opens a **loopback HTTP listener** (`127.0.0.1`, ephemeral port); it is local, not public, but any authorizing command should name it.

## 5. Work item C — bounded E-11 search

**Targets** (register `C05_Human_Acceptance_Readiness_and_Findings_Disposition.md` l.202: "S2 1829, 1909, 1936; Reviewer reports 2, 4, 5"; the E-11 sequence in `C05_Post_Commit_Governance_Recovery_Analysis.md` l.227–240: report 1 initial; report 2 round 1 (report 3 the same re-saved); report 4 round 2; report 5 third re-check). **Folders searched (only the known evidence-backup review folders):** `REM-P0.6.C-05-F02-2026-12-05\reviews\`, `REM-P0.6.C-05-corrective-2026-12-05\reviews\`, `REM-P0.6.C-05-2026-12-04\independent-review-bundle\reviews\`. No other location, no disk or profile crawl, and the session logs `S1`/`S2` were not opened.

**Result: the three reports were FOUND** in `REM-P0.6.C-05-F02-2026-12-05\reviews\` (S4-46 and D-39 had recorded them as "not located"; that was a search-scope limit, not absence).

| Report | File | Size (bytes) | Timestamp | SHA-256 | Matches folder `SHA256SUMS.txt` |
|---|---|---|---|---|---|
| 2 | `02-reviewer-report-2.md` | 5173 | 2026-12-05 03:21 | `a2995b36f53dfecf36ba15d3cea59eaaffa251710cfb55ef30b57abe8ed30d5a` | yes (l.763) |
| 4 | `02-reviewer-report-4.md` | 2248 | 2026-12-05 03:21 | `3068c548786f42ddbf2d6b238200ca6f55f80bda417e484ef3b5d44c684c6200` | yes (l.765) |
| 5 | `02-reviewer-report-5.md` | 1988 | 2026-12-05 03:21 | `bef3f3c02eb1a5592c7f2d59fb67298c22e79be2326e6046c37d72b85c4b56db` | yes (l.766) |
| (3, context) | `02-reviewer-report-3.md` | 5180 | same | `2c8be850…0153` | yes (l.764); differs from report 2 only in how two escape sequences are written (`diff`) |

(The 03:21 timestamps are the evidence-copy time, not review time. Report 1 is `02-reviewer-report-1.md`, not examined.)

**What each states (REPORTED, read in full):**
- **Report 2** — "DELTA REVIEW … final working tree on `b2809d5`": verdict **PASS WITH REQUIRED FOLLOW-UP**; "Required before commit": **R1 [LOW severity, must be corrected]** and **R2 [MEDIUM]** (unfilled `[[AI_STATE]]` / `[[VERDICTS]]` placeholders).
- **Report 4** — "RECHECK": **PASS WITH REQUIRED FOLLOW-UP**; R1 and R2 resolved; one "**Required follow-up before commit**": the AI-VERIFIED claim cites an implementing-session report that was not in the F-02 folder; **no severity label** is given for it.
- **Report 5** — "FINAL CHECK": verdict **PASS**; the follow-up is resolved (the report now exists, ten lines, one verdict).

**Provenance and authenticity.** Each file's identity is internally consistent (hashes match the folder's own `SHA256SUMS.txt`), but that manifest was written by the same session at the same time (03:21), so it proves integrity since that copy, not independent authorship. The artifacts carry no agent identifier or session id (unlike the V2 reviews, whose headers record agent type and id); authorship as "Reviewer" rests on the filename, the text's own role statements ("I modified nothing and ran no Maven") and the sibling `02-reviewer-requests.md`, which I did not open. **Authenticity beyond that: not established.**

**Effect on E-11.** The reports **confirm the factual sequence** the register described: three Reviewer re-checks after the initial review (reports 2, 4, 5), with report 2 labelling R1 `LOW` and R2 `MEDIUM`, report 4 calling the remaining item "Required follow-up before commit" with no severity, and report 5 a further check. They do **not** settle the open question the register itself named — whether the item left after round 2 was a "required finding" under the orchestration skill's §6a Stage C limit, and whether the F-01/F-02 cycles share one count with the original. That is a rule-interpretation question, not missing evidence. **E-11 therefore stays UNCONFIRMED as decided in D-39; this supplement does not reclassify it** (any change would be a Product Owner matter). The earlier statement "not located" should now read: **located in the F-02 folder; interpretation open**. E-12 was not searched, per scope.

## 6. Delta table (only statements materially affected)

| S4-46 statement | S4-47 result | Change to conclusion? | Consequence for D-38 wording |
|---|---|---|---|
| V2 has structural defects; stay unapproved (§1, §4) | Confirmed from the full text | NO CHANGE | none |
| V-01: "a pass could never be reached" (§4.2) | V2 is internally contradictory (l.321 vs l.328); the Verifier's is one reading | Refined | Q1 must be answered explicitly; strengthens it |
| V-02: nothing says what replaces the JAR baseline (§4.3) | l.444–447 implies re-pinning; builder/preservation/comparison still unspecified | Refined | none |
| V2's exception register is a usable input (implicit) | V2 PCR-12A conflicts with D-39 (N3) | New fact | D-38 must not import V2's register; D-39 governs |
| P2-1 "mechanism appears to persist" (§5) | Test is port-level; production factory uses the observer-less overload; observer-taking overload used only in test code | NO CHANGE (reason sharpened to wiring) | R2 scope for P2-1 is the wiring claim, not capture |
| Test has a loopback listener (not noted) | `AnthropicObservationTest` opens `127.0.0.1` `HttpServer` | New disclosure | Q2 test-safety review must name it |
| E-11: reports 2, 4, 5 "not located" (§5) | Located, hashes recorded; interpretation question remains | Evidence trail improved; status unchanged | R1 (evidence recovery) is largely satisfied for E-11; no reclassification |
| Q1 bracket: "displaces the C-05 verdict thresholds for R2 only" (§8) | Withdrawn wording; see §7 | Yes (wording) | §7 Q1 |

**Option B (bounded prospective, evidence-only) remains appropriate.** N1–N3 and the E-11 finding reinforce it: V2 cannot be patched, and E-11 evidence recovery shrinks to a recorded note. No wider recommendation is made.

## 7. Minimal wording deltas to S4-46 §8 (not a rewritten decision)

- **Q1 (replaces the Q1 bullet).** R2 is **evidence verification with no overall C-05 pass/fail verdict.** It reports each examined criterion as *observed*, *not observed*, *failed*, *unresolved* or *not tested*. It does not displace, waive, override or weaken any C-05 acceptance threshold; all failures and unresolved findings remain visible. D-40 remains the separate Product Owner decision against the applicable criteria. Evidence gathered to inform D-40 is distinct from acceptance evidence for the Single-Provider End-to-End Vertical Slice, which may not use the C-05 CLI or package while the applicable Master Plan decision dependencies are unresolved. *(Withdraws the S4-46 bracket that said Q1 "displaces the C-05 verdict thresholds".)*
- **Q2 (replaces the Q2 bullet).** This procedure authorizes no test execution. It may describe a **future**, narrowly scoped offline test unit, conditional on separate registration, a test-safety review and the Product Owner's explicit `Execute`. Any such unit must disclose and exclude or otherwise control `JdkHttpTransportEvidenceTest`'s connection to `10.255.255.1:81`, unless that behavior is separately reviewed and authorized, and must name any loopback listener (for example in `AnthropicObservationTest`). No implicit full-suite run, network access, CLI/package execution or provider call.
- **Q3 (replaces the Q3 bullet).** The V2 proposal is preserved unchanged as historical evidence of a PROPOSED / NOT APPROVED / NOT EFFECTIVE amendment and is not amended in place. If a successor approach is wanted, it is a new, clean, separately versioned procedure created only after the Product Owner so directs; none is created here.

## 8. Still unverified, unapproved, blocked or out of scope

- No test was run; P2-1, P2-2 and P3-3 are not VERIFIED, FIXED or CLOSED. P2-2 and P3-3 are carried forward from S4-46 unchanged.
- E-11 remains UNCONFIRMED; E-12 candidate only; no reclassification of any finding or exception. Authenticity of reports 2, 4, 5 beyond internal consistency is not established.
- D-38 and D-40 open; `REM-P0.6.C-05` HUMAN APPROVAL PENDING; V2 not adopted; no identifier registered or reserved; vertical slice not started; no code, test, build, CLI, provider, credential or spend authorization.
- I did not open `02-reviewer-requests.md`, report 1, the session logs, or any folder beyond the three listed.

## 9. Whole-product dashboard (S4-46 baseline reused; not recomputed)

107 canonical Section S rows: 53 resolved, 12 partial, 6 open, 11 blocked, 24 Product Owner decisions, 1 N/A; unresolved/partial 53; closure 53/107 = **49.53%** (half-up, two decimals); 53/106 = 50.00% excluding N/A. **Unchanged: this task modifies no gap-register row.**

## 10. Next Product Owner action

Review the S4-46 package together with this supplement, then explicitly **approve, amend or reject the proposed D-38 procedure** (including Q1–Q3 as worded in §7). No D-40 decision is requested.

**Terminal status:**
`S4-47: THREE-GAP EVIDENCE-COMPLETENESS SUPPLEMENT — COMPLETE (LIMITATIONS REPORTED IN §8)`
`WHOLE-PRODUCT REVIEW: NOT REPEATED — S4-46 DASHBOARD BASELINE REUSED`
`D-37: DECIDED — PRESERVED`
`D-38: OPEN — PROPOSED PROCEDURE AWAITS PRODUCT OWNER`
`D-39: DECIDED AS BOUNDED HISTORICAL DISPOSITION — PRESERVED`
`D-40: OPEN — NOT DECIDED`
`REM-P0.6.C-05: HUMAN APPROVAL PENDING — NOT ACCEPTED`
`PRODUCT MILESTONE: APPROVED FOR ROADMAP RECORDING — NOT STARTED — NOT EXECUTION-AUTHORIZED`
`CODE / TEST / BUILD / CLI / PROVIDER / SPEND AUTHORIZATION: NOT GRANTED`
