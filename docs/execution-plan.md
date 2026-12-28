# Enterprise Agent & LLM Inference Optimization Control Plane — Execution Plan

**Document ID:** EAIOC-EXECPLAN-001
**Status:** PRE-IMPLEMENTATION — Level 0 (RESEARCH). This document plans execution; it does not itself constitute implementation, and its existence does not change the repository's maturity level.
**Version:** 1.1.61 — records, additively in the new §18.14.12, the Product Owner-approved product-delivery milestone **Single-Provider End-to-End Vertical Slice** (approved 2026-12-28 as an additional roadmap milestone; relayed to this Claude Code session through the S4-45 prompt) as **NOT STARTED, NOT COMPLETE, NOT IMPLEMENTED and NOT EXECUTION-AUTHORIZED**, together with the blockers found by a read-only readiness pre-flight. Documentation recording only; no Java, test, build file, contract, ADR or gate changed; no Master Plan milestone entered and no `MS-*`, `EXE-*`, `REM-*`, ADR or source-gap identifier assigned; no unit registered; no source gap or Section S row closed; `REM-P0.6.C-05` stays HUMAN APPROVAL PENDING; the §18.14.10 MV-01/MV-02 interpretation is unchanged. **Previous (1.1.60):** records the Product Owner's human approval of `REM-P0.5.B-01` (duplicate-block stage conformance remediation): the operator's explicit `Approve REM-P0.5.B-01`, issued in the Claude Code session of 2026-12-28 after the AI Verification report (`PASS WITH DOCUMENTED NON-BLOCKING GAP`) that disclosed its limitations. The approval covers this unit and its commits (`75d8985`, `e2ea534`, `362272b`, `0e9e59e`, `48ad5ac`, with the reconciliation `1c0b214`) only. Documentation recording only; no Java, test, build file, contract or ADR changed by this revision; no capability gate approved or reopened; no source gap or Section S row closed; the stage remains explicitly opt-in and default-off, not canonical and not production-ready; nothing further is execution-authorized. **Previous (1.1.59):** records the execution and AI Verification of `REM-P0.5.B-01` (duplicate-block stage conformance remediation): IMPLEMENTED and COMMITTED (`75d8985`, `e2ea534`, `362272b`, `0e9e59e`, `48ad5ac`; reconciliation `1c0b214`), TESTED (full `mvn -o clean test` 884 run / 0 failures / 0 errors / 3 skipped on the final tree; pre-unit baseline 846 / 0 / 0 / 3), AI VERIFICATION `PASS WITH DOCUMENTED NON-BLOCKING GAP`; **HUMAN APPROVAL PENDING** (no `Approve REM-P0.5.B-01` has been issued). The `Execute REM-P0.5.B-01` command was issued by the operator in the Claude Code session of 2026-12-28 (session text). Documentation recording only in this revision; no Java, test, build file, contract, ADR or gate is changed by it; no capability gate approved or reopened; no source gap or Section S row closed; the stage remains explicitly opt-in and default-off. **Previous (1.1.58):** registers the unit `REM-P0.5.B-01` (duplicate-block stage conformance remediation) as **REGISTERED / NOT EXECUTED / NOT EXECUTION-AUTHORIZED** in the new §18.14.11, applying the corrected S3 plan amendment the Product Owner approved in S4-41 (2026-12-28, "Approve (record only)"; S4-41 applied nothing). The unit class (Option A, provisional, H-R1 terms for this registration only, `EXE-P0.5.B` a numbering anchor only) was decided on 2026-12-24 (S4-40). Documentation recording only; no Java, test, build file, contract, architecture, interface, ADR, agent or skill changed; no `Execute REM-P0.5.B-01` issued, no AI Verification run, no human unit approval given; no capability gate approved or reopened; no source gap or Section S row closed; D-37, D-38, D-39, D-40 and `REM-P0.6.C-05` (HUMAN APPROVAL PENDING) unchanged. **Previous (1.1.57):** records the operator's decision D-39 of 2026-12-20 (Master Plan v0.5 §15.1: "C-05 technical findings and exceptions"), approved as a **bounded historical disposition** of the `REM-P0.6.C-05` findings and exception record, per exception ID E-01 to E-12 with each qualification preserved, and the 18 technical findings (P0 0, P1 2, P2 7, P3 9) preserved with P2-1, P2-2 and P3-3 recorded UNVERIFIED at the current HEAD. Documentation recording only; no Java, test, build file, contract or ADR changed; the D-37 decision and record are unchanged. It does not accept or reject `REM-P0.6.C-05` (HUMAN APPROVAL PENDING; D-38 and D-40 stay OPEN), does not adopt the V2 amendment (PROPOSED, NOT APPROVED), waives, fixes or closes no finding or exception, accepts no residual technical risk, approves no gate, ADR, source gap or unit, and authorizes no implementation. **Previous (1.1.56):** corrects two record-consistency findings of the post-commit review of v1.1.55 (commit `4dd4941`): the `REM-P0.6.C-05` "Authorization state" row no longer presents D-37 as unresolved (it now cites the operator's 2026-12-18 decision, history preserved), and §10 of the Master Plan human approval record now separates the operator's decision text from the session-recorded evidence and context. Documentation recording only; no Java, test, build file, contract or ADR changed; the D-37 decision and its scope are unchanged. D-38, D-39 and D-40 stay OPEN; `REM-P0.6.C-05` stays HUMAN APPROVAL PENDING; the V2 amendment stays PROPOSED and NOT APPROVED; no finding or exception is waived, fixed or reclassified; no gate, ADR, source gap or unit is approved; no unit is execution-authorized. **Previous (1.1.55):** records the operator's decision D-37 of 2026-12-18 (classification of the `REM-P0.6.C-05` historical authorization procedure: "AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED"); documentation recording only; no Java, test, build file, contract or ADR changed. It adopts no recovery amendment, waives no exception or finding, accepts or rejects nothing (`REM-P0.6.C-05` HUMAN APPROVAL PENDING), approves no gate, source gap, ADR or unit; D-38, D-39 and D-40 stay OPEN; no unit is execution-authorized. **Previous (1.1.54):** records the Product Owner's human approval of `REM-P0.6.C-06` (the operator's own command `Approve REM-P0.6.C-06`, issued in the Claude Code session on 2026-12-18 after the v1.1.53 AI verification; documentation recording only; no Java, test, build file, contract or ADR changed). It approves this unit only: no capability gate, `REM-P0.6.C-05` (HUMAN APPROVAL PENDING), ADR (`ADR-0005` PROPOSED), Master Plan decision or other unit is approved, and no unit is execution-authorized. **Previous (1.1.53):** reconciles `REM-P0.6.C-06` with the repository: the implementation is already present in the general checkpoint commit `86447b5` (not a unit commit) and in `main`; records the recovered historical `Execute REM-P0.6.C-06` provenance (session text), the Product Owner's 2026-12-18 decisions (R-01 Option A; findings R-02..R-08 and X-01..X-12 classified), the fresh isolated verification run, the post-fallback Architect/Reviewer/Verifier results, the reconstructed governance record, and the §18.12.3 verdict `PASS WITH DOCUMENTED NON-BLOCKING GAP` (documentation recording only; no Java, test, build file, contract or ADR changed; no new implementation run occurred). **HUMAN ACCEPTANCE of `REM-P0.6.C-06` is PENDING** (`Approve REM-P0.6.C-06` not given); no capability gate approved; `REM-P0.6.C-05` HUMAN APPROVAL PENDING; `ADR-0005` PROPOSED; no unit execution-authorized. **Previous (1.1.52):** corrects the `REM-P0.6.C-06` registration on the operator's approval of 2026-12-16 (one sentence removed, acceptance criteria 2 and 6 clarified, the independence-from-`REM-P0.6.C-05` decision recorded; documentation recording only; no Java, test, build file, contract or ADR changed); the unit stays REGISTERED / NOT EXECUTED; no unit execution-authorized; no gate, source-gap, D-34 or `REM-P0.6.C-05` state changed; this record authorizes no commit and no push. **Previous (1.1.51):** registers `REM-P0.6.C-06` (Anthropic Reasoning-Usage Fidelity and Inclusive Output Accounting; REGISTERED / NOT EXECUTED; §18.14.9) on the operator's approval of 2026-12-16 and synchronizes the P0 runbook (documentation recording only; no Java, test, build file, contract or ADR changed); no unit execution-authorized; no gate, source-gap, D-34 or `REM-P0.6.C-05` state changed; this record authorizes no commit and no push. **Previous (1.1.50):** clarifies one sentence of the §18.18 "Status records" paragraph (the wording about records held in `docs/execution-plan-p0-steps.md` §20: it addresses gaps in this plan's own record only and does not imply that the plan holds no Gate records), with a matching historical-status clarification in `CLAUDE.md`, on the Product Owner's E1-016C authorization of 2026-12-12 (documentation recording only; no Java, test, build file, contract or ADR changed; the P0 runbook was not modified); no unit, gate, decision, authorization, milestone or source-gap state changed; no unit execution-authorized; this record authorizes no push. **Previous (1.1.49):** adds the status-records ownership clarification at the start of §18.18 and a historical note in §18.20, with matching historical-status wording in `CLAUDE.md` and the P0 runbook, on the Product Owner's E1-016B authorization of 2026-12-11 (documentation recording only; no Java, test, build file, contract or ADR changed); no unit, gate, decision, authorization, milestone or source-gap state changed; no unit execution-authorized; this record authorizes no push. **Previous (1.1.48):** records the Product Owner's approval of D-34 Option A, as stated in the Product Owner instruction of 2026-12-09 (official-source verification: a 30-calendar-day maximum age for provider pricing facts, verification status kept separate from freshness, and an independent second read before a fact is used in a verified cost calculation, economic comparison or product claim) and the Product Owner's interpretation of the MV-01/MV-02 milestone dependency (§18.14.10), and applies the bounded E1-001a correction of `docs/provider-matrix.md` (documentation recording only); D-34 is approved only as scoped in §18.14.10; MV-01 and MV-02 are not complete and no milestone was entered or approved; HUMAN APPROVAL PENDING (`REM-P0.6.C-05`); D-07, D-37, D-38, D-39, D-40 and D-44 remain OPEN and unresolved; Master Plan §6.7 is not adopted wholesale; MPD-14 and D-35 remain open; E1-001b and any schema change are not authorized; no unit execution-authorized; no additional capability gate approved; no source gap closed, reclassified or registered in this plan; this record authorizes no push. **Previous (1.1.47):** applies the Package D2 documentation corrections: adds the historical-position qualification to three notes, aligns the open-decision list, clarifies the push and capability-gate wording, adds a Master Plan working-tree status note and a `REM-P0.6.C-02` runbook correction (documentation recording only; no Java, test, build file, contract or ADR changed); HUMAN APPROVAL PENDING (`REM-P0.6.C-05`); D-07, D-37, D-38, D-39, D-40 and D-44 remain OPEN and unresolved; no unit execution-authorized; No additional capability gate was approved by this documentation correction. Previously approved capability gates remain unchanged. No source gap closed, reclassified or registered. This record authorizes no push. **Previous (1.1.46):** corrects stale current-state references and supplements the `REM-P0.6.C-05` record (documentation recording only); HUMAN APPROVAL PENDING; D-07, D-37 and D-44 unresolved; no gate newly approved; no source gap newly closed, reclassified or registered; no push authorized. **Previous (1.1.45):** supplements the `REM-P0.6.C-05` record with exceptions and provenance from the later AI assessment (documentation recording only); HUMAN APPROVAL PENDING; D-37 unresolved; no gate approved; no source gap closed, reclassified or registered. **Previous (1.1.44):** corrects and completes the `REM-P0.6.C-05` authorization chronology from timestamped session records and git (documentation recording only); HUMAN APPROVAL PENDING; no gate approved; no source gap closed, reclassified or registered. **Previous (1.1.43):** records the operator's confirmation of 2026-12-05 that the 2026-12-04 "continue" instruction was the authorization in substance for the original `REM-P0.6.C-05` implementation; HUMAN APPROVAL PENDING; documentation recording only; no gate approved; no source gap closed, reclassified or registered. **Previous (1.1.42):** amends the `REM-P0.6.C-05` response-acceptance rule on the operator's decision of 2026-12-05 (a `STOP` response with empty or whitespace-only text is withheld, exit 6) and records its implementation; HUMAN APPROVAL PENDING; no gate approved; no source gap closed, reclassified or registered. **Previous (1.1.41):** state synchronization for `REM-P0.6.C-05` (2026-12-05): IMPLEMENTED, TESTED, COMMITTED, AI-VERIFIED; HUMAN APPROVAL PENDING; corrective commit for one confirmed defect (`rolloutPct` precision); documentation recording only; no gate approved; no source gap closed, reclassified or registered. **Previous (1.1.40):** amends the `REM-P0.6.C-05` entry (§18.14.9) with the operator's decisions of 2026-12-04 after the H2 Architect pre-flight and follow-up: approved request inputs, fail-closed refusal of unsupported requirements, the complete exit-code contract, response acceptance rules and implementation boundaries; `Execute` was issued and is paused before implementation; no code written; implementation needs the operator's separate authorization; documentation/governance recording only; no gate approved; no source gap closed, reclassified or registered. **Previous (1.1.39):** corrects the `REM-P0.6.C-05` registration entry (§18.14.9) on the operator's authorization of 2026-12-04: reproduces the common execution governance exactly with its applicability, and records that low findings may be recorded with justification; REGISTERED / NOT EXECUTED unchanged and not execution-authorized; documentation/governance recording only; no gate approved; no source gap closed, reclassified or registered. **Previous (1.1.38):** corrects the `REM-P0.6.C-05` registration entry (§18.14.9) on the operator's authorization of 2026-12-04 (verification findings A–E); REGISTERED / NOT EXECUTED unchanged and not execution-authorized; documentation/governance recording only; no other document, source, test or build file changed; no gate approved; no source gap closed, reclassified or registered. **Previous (1.1.37):** registers `REM-P0.6.C-05` (local CLI and packaged application) on the operator's H1–H8 approval of 2026-12-03 as a one-time **Separately Authorized** exception (§18.14.9); REGISTERED / NOT EXECUTED and not execution-authorized; documentation/governance recording only; no Java, test, build file, contract, security, edge-case or ADR document changed; no gate approved; no source gap closed, reclassified or registered; `SOURCE-GAP-EXECPLAN-45` stays OPEN and `ADR-0005` stays `PROPOSED`. **Previous (1.1.36):** records the human-approved R2 decision (2026-12-03, §19.2.9): the criterion (2) correction and independent assessment standard for `SOURCE-GAP-EXECPLAN-45`, with its approval record, non-effects and verbatim text; documentation/governance recording only; no Java, test, build file, contract, security, edge-case or ADR document changed; criterion (2) stays NOT SATISFIED and `-45` stays OPEN; N-5 undecided; no gate, G9 or execution rule changed; no implementation, approval or execution authorization. **Previous (1.1.35):** documentation low-finding cleanup of the v1.1.34 record (2026-12-02, §19.2.14): records the two correction and assessment rounds of v1.1.34, clarifies one §49.7 reference and adds navigation pointers to the DC-5 prerequisite; no approved decision, authorization condition or open decision changed; documentation/governance recording only; no Java, test, build file, contract, security, edge-case or ADR document changed; no implementation, approval or execution authorization. **Previous (1.1.34):** documentation consistency correction of the N-5/N-6/DC-5 record (2026-12-02, §19.2.13): adds the second sentence of the TS-8 generated-item row and the fallback-only-after-checks wordings to the N-5 comparison; records the `conventions.md` §13.11 fallback wording; adds DC-5 timing cross-references; records as open human decisions the inclusion of two TS-5 source sentences and whether `SOURCE-GAP-EXECPLAN-45` criterion (2) conditions `EXE-P1.1.B`; no approved decision changed; documentation/governance recording only; no Java, test, build file, contract, security, edge-case or ADR document changed; no implementation, approval or execution authorization. **Previous (1.1.33):** documentation precision correction of the N-5/N-6/DC-5 record (2026-12-02, §19.2.12): completes the restore-rule wording comparison (including `security.md` `SC-016`), records the "every other optimization fallback" wording of `architecture.md` §49.7 as unresolved, states that DC-5 timing is undecided and lists the open decisions; no approved decision changed; no Java, test, build file, contract, security, edge-case or ADR document changed; no implementation, approval or execution authorization. **Previous (1.1.32):** reconciles the v1.1.31 N-6/DC-5 record (2026-12-02, §19.2.11): the `RESTORE_ORIGINAL` rule stays subject to N-5; TS-5 source timing preserved; the DC-5 alignment prerequisite applies to `EXE-P1.1.B`; a cross-document consistency finding recorded; documentation/governance recording only; no Java, test, build file, `interfaces.md`, `architecture.md`, `conventions.md` or ADR changed; not implemented; `EXE-P1.1.A` not approved; `EXE-P1.1.B` blocked; no source gap closed. **Previous (1.1.31):** records the human decisions on finding N-6 (tenant-scope contract adopted in part, forward-looking; TS-5 invariant only) and on DC-5 (separate target definition, with a platform-wide validation-alignment prerequisite), 2026-12-02, §19.2.10; documentation/governance recording only; no Java, test, build file, `interfaces.md`, `architecture.md` or ADR changed; not implemented; `EXE-P1.1.A` not approved; `EXE-P1.1.B` blocked; no source gap closed. **Previous (1.1.30):** historical record of the operator-directed, NOT-registered TECH-004 duplicate-block context-optimization work (commits `17bb05f`, `eda6c3c`, `a535ffe`, 2026-11-30); documentation/governance recording only; no Java, test, build file or ADR changed by this correction; this record is NOT retroactive authorization: no `EXE-P1.*` unit existed, was executed or was approved for this work, and TECH-004 is a P1-tier technique implemented outside any registered unit by operator direction (the same unregistered precedent as v1.1.27–v1.1.29). **What exists (all three commits pushed to `origin/main`):** (1) `17bb05f` — `DuplicateBlockEliminator` (deterministic exact removal of user-input blocks of at least 40 content characters; first occurrence kept; system/developer text only seeds the comparison) wired into `PromptAssembler` through an optional `(eliminator, TokenCounter)` constructor; a six-case synthetic experiment (local JTokkit `CL100K_BASE` counts of the final assembled text, 633 to 453 tokens, 28.4%, not provider-billed, no cost computed); 702 tests at that commit (0 failures, 3 skipped); it was initially wired ON by default in `ControlPlaneConfiguration`. (2) `eda6c3c` — remediation after an independent Architect/Reviewer/Verifier review that reproduced three defects (a user input equal to a system/developer block was emptied; indentation-only differences were treated as duplicates; blank lines inside a code fence split it into independently deduplicated fragments): fenced code is one block, the comparison key keeps line structure and indentation, only a removed block and its following separator are dropped, an input that would be reduced to nothing is returned unchanged, the optimization is applied only with the sanitizer's own tokenizer identity and a demonstrated token saving, any `RuntimeException` fails open with a WARN, and activation became an explicit opt-in (`eaioc.optimization.duplicate-block-elimination.enabled`, default false); 720 tests (0 failures, 3 skipped). (3) `a535ffe` — a deterministic structural quality gate and decision record: `DuplicateBlockQualityGate` re-checks the eliminator's output (request not emptied; no distinct line lost and lines an in-order subsequence, independent of the block splitter; kept blocks byte-identical and ordered; text before the first block, after the last block and each kept block's following separator unchanged; every removed block eligible with an earlier canonical copy; removal accounting matches) and rejects with a fixed reason code, keeping the original input; `DuplicateBlockDecision` (unit-local, carrying `tenantId`/`requestId`, status `APPLIED`/`NO_DUPLICATES`/`REJECTED_COUNTER_MISMATCH`/`REJECTED_STRUCTURE`/`REJECTED_NO_SAVING`/`FAILED_OPEN`, the original and applied text, and local tokenizer counts with the tokenizer identity); `DuplicateBlockDecisionSink` (optional, constructor or bean; a sink receives request content); measurement unchanged (local tokenizer estimates only); `PromptAssembler`'s single public `assemble` method (the Gate P0.5 guard) untouched; default stays OFF; integration tests through the real `EaiocApplication` and `CentralExecutionLayer` with a scripted provider. **Evidence (reported, not independently re-run by this correction):** at `a535ffe` the full offline `mvn -o clean test` was run by the implementing Claude Code session and reported 752 tests, 0 failures, 0 errors, 3 skipped, BUILD SUCCESS (the three skipped tests are pre-existing, in `ScriptedPortContractTest`); the independent Reviewer returned PASS WITH REQUIRED FOLLOW-UP (no Critical or High finding; Medium findings fixed) and the independent Verifier returned CONFORMANT WITH DOCUMENTED GAPS; neither the Reviewer nor the Verifier ran Maven, and **the final set of Reviewer-requested changes (the inter-block separator check, VT/FF line-break alignment, the dedicated `DuplicateBlockDecisionSink` type, the `tenantId`/`requestId` scoping, the additional gate tests and the report edits) was applied after those reports and was NOT re-reviewed by the Reviewer agent and NOT re-verified by the Verifier agent**; those edits are covered only by the tests that were added with them. **Classification:** interim, non-canonical, operator-directed, research maturity (optimization-catalog.md TECH-004 Maturity 0), default disabled, user-input-only exact duplicate-block optimization; it is NOT the canonical `T1.10-CONTEXT-DEDUPLICATOR` / INTF-007 and not a stage-11 realization. **Remaining gaps (no new gap ID registered; all follow from the cited sources):** no `ContextItem`-level integration and no canonical INTF-007 implementation (`ContextItem`, `DeduplicationRequest`, `DeduplicationResult` and `ReversibilityRecord` are not in `core/`); no `context_version` stamping; no tenant/organization pair verification (interfaces.md §27.3 TS-5); no near-duplicate handling (EC-016) or newer-version retention (EC-017); no recall@K measurement; no retrieved-document, tool-result or conversation-history deduplication; no `ReversibilityRecord` conformance (interfaces.md §22.3), no persistence, expiry or recovery pointer; no semantic-equivalence evaluation and no `QG-006` evaluation (structural preservation only); no provider-billed token evidence, no cost or net-savings claim, no ledger integration; not enabled by default; no production-readiness claim. The technical record is `control_plane/prompt_assembler/ContextDeduplicationExperiment.md`. **Authorization boundaries preserved:** `EXE-P1.1.A` remains unapproved (its design note must be revised against the corrected contracts and receive a fresh full human `Approve EXE-P1.1.A`) and `EXE-P1.1.B` remains blocked (plan §19.2.5, §19.2.9); canonical relocation of this optimization into `T1.10` depends on the core contracts owned by P1 foundation group 1 (`EXE-P1.1.B`) and on a future explicit human command, and is not authorized, designed or executed by this record; no stand-in core type exists; the P1 state is as last recorded in §19.2 and §38 and is unchanged by v1.1.22–v1.1.30; this version closes, narrows and registers no source gap (every `SOURCE-GAP-EXECPLAN-NN` state in §38 is unchanged: in particular `-40` is NOT closed, and `-45` and `-46`, which bear on the tenant-scope contract a canonical relocation would need, stay as recorded there), Requests A and B remain OPEN, `ADR-0005` stays PROPOSED, no Capability Gate is approved by this version and no unit is execution-authorized. The v1.1.29 text that follows is retained — 1.1.29 — `REM-P0.6.C-03` pre-live hardening of the Anthropic adapter (operator-directed bounded remediation, NOT a registered plan unit; no live provider call, no key; offline tests only; ADR-0005 PROPOSED, Requests A and B OPEN, `SOURCE-GAP-EXECPLAN-40` NOT closed, no gate approved, no unit execution-authorized; details in `control_plane/providers/adapters/RealProviderExecution.md`); the v1.1.28 text that follows is retained — 1.1.28 — first real provider vertical slice (operator-directed, NOT a registered unit): one Anthropic Messages adapter (`providers.adapters.anthropic`, JDK HTTP client + Jackson 3 JSON) behind the existing `ExecutionPort`, proven offline only (loopback server; 590/590 tests; independent reviewer PASS WITH REQUIRED FOLLOW-UP, MEDIUM findings fixed), no real provider call made, no API key available; operator decisions of 2026-11-28: a narrow `ExecutionPortScopeTest` exemption (JDK HTTP client only under `providers/adapters/anthropic/`) and a `pom.xml` JSON dependency; `ADR-0005` stays PROPOSED (not ratified), Requests A and B remain OPEN, `SOURCE-GAP-EXECPLAN-40` NOT closed, no gate approved, `EXE-P0.2.B` not authorized; operator guide `control_plane/providers/adapters/RealProviderExecution.md`. The v1.1.27 text that follows is retained. — 1.1.27 — `REM-P0.6.C-02` (E1 local layer-overhead measurement experiment) EXECUTED (original 2026-11-27, refined 2026-11-27/28), independently reviewed PASS WITH DOCUMENTED GAPS, and HUMAN-APPROVED as a bounded measurement unit on the operator's bounded authorization of 2026-11-28 (not a literal `Approve REM-P0.6.C-02` command); evidence committed as documentation/harness only; no gate approved, `EXE-P0.2.B` not authorized, no provider integration, no cost/savings claim; the v1.1.26 text that follows is retained and is superseded where it says `REM-P0.6.C-02` is REGISTERED / NOT EXECUTED — 1.1.26 — `REM-P0.6.C-01` EXECUTED (`158609a`), AI-VERIFIED and HUMAN-APPROVED 2026-11-27 (the operator's explicit approval authorization of that date; operator-directed state synchronization); the composition root and central execution layer exist and are proved against a deterministic test adapter only (no real provider); `SOURCE-GAP-EXECPLAN-40` implementation remediation delivered, gap NOT closed; `REM-P0.6.C-02` (E1 local layer-overhead measurement experiment) REGISTERED / NOT EXECUTED and NOT execution-authorized (H-R1 accepted provisionally for that registration only); `REM-P0.4.B-01` (v1.1.22), `REM-P0.1.B-03` (v1.1.23), `REM-P0.5.C-01` (v1.1.24) and `REM-P0.1.B-04` (v1.1.25) remain HUMAN-APPROVED; Requests A and B remain OPEN; `ADR-0005` remains PROPOSED; no unit is execution-authorized (parent `158609a`, the C-01 implementation commit, itself a child of v1.1.25 `ab32603`)
**Generated:** 2026-09-23 (per repository date)
**Generation prompt:** `docs/prompts/execute-p0-foundation.prompt.md` (Master Prompt — Execution Plan Generation + Gated Implementation Execution, Mode A)
**Mode executed:** MODE A — Execution-Plan Generation. No source code was written in producing this document.
**Correction history:** v1.0.0 → v1.0.1 — surgical correction pass per `docs/prompts/Execution_Plan_Surgical_Correction_Prompt_v1.0.1.md`: removed a Sub-phase A/B shared-commit contradiction (§18.4) and all wording that could be misread as permitting parallel *execution* of Capabilities 1–3 in Mode B (§18.3, §48, §H below), while preserving the true dependency-independence fact those capabilities share. No requirement, scope, technology-baseline, or source-gap content was altered — see this document's own version-1.0.1 self-check at the end. **v1.0.1 → v1.0.2** — surgical correction pass per `docs/prompts/Execution_Plan_Surgical_Correction_Prompt_v1.0.2.md`: reclassified the Capability Gate as a post-lifecycle review/promotion checkpoint rather than a ninth implementation sub-phase (§18.10) — it receives its own explicit human approval but no implementation commit and no `EXE-P0.<n>.<letter>` ID — and corrected every dependent count reference from "54 atomic execution units" to "48 atomic `EXE-P0.<n>.<letter>` execution units + 6 Capability Gates = 54 total gated checkpoints" (§18.2, §H, and this header). No scope, technology-baseline, source-gap, or sequential-execution content was altered — see this document's own version-1.0.2 self-check at the end. **v1.0.2 → v1.0.3** — surgical correction pass per `docs/prompts/Execution_Plan_Surgical_Correction_Prompt_v1.0.3.md`: added a new §18.11 "Claude Code Mode B Execution Command Protocol" — the canonical `Execute EXE-P0.<n>.<letter>`/`Approve EXE-P0.<n>.<letter>`/`Approve CAPABILITY-GATE P0.<n>` command syntax, the required per-unit response/reporting format, a command-state table, a prohibited-ambiguous-command list, and the full six-capability copy/paste operator reference sequence. No scope, architecture, technology-baseline, requirements, source-gap, ADR, or sequencing content was changed — see this document's own version-1.0.3 self-check at the end. **v1.0.3 → v1.0.4** — surgical correction pass per `docs/prompts/Execution_Plan_Surgical_Correction_Prompt_v1.0.4.md`, addressing the shared-core-foundation ownership gap exposed by `EXE-P0.2.B` and strengthening Mode B approval into a mandatory two-stage control: Claude Code AI verification first, followed by explicit human approval. The correction assigns the shared `core/interfaces`, `core/schemas`, and `core/errors` foundation ownership to Capability 1 / `EXE-P0.1.A`, adds a post-hoc reconciliation mechanism for already-executed P0.1.A, adds explicit precondition guards for P0.2.B, defines AI verification checklists/reporting/state transitions, separates AI verification from human approval, adds AI Capability Gate verification before human Gate approval, clarifies N/A sub-phase handling, and records the historical `c3d6ecf` out-of-band documentation/editor-settings commit as non-implementation history. No upstream architecture, requirements, ADR, technology-baseline, or P0 capability scope is changed by this correction. New/changed sections: §18.2 (N/A commit exception), §18.4/§18.5/§18.6 (Preconditions and the affected A/B rows), §18.10 (two-layer Gate), §18.11.3/§18.11.5–§18.11.8/§18.11.11 (revised), new §18.12–§18.18, §37, §38 (`SOURCE-GAP-EXECPLAN-04`), §52, and this document's version-1.0.4 self-check at the end. **v1.0.4 → v1.0.5** — surgical correction per `docs/prompts/Execution_Plan_Surgical_Correction_Prompt_v1.0.5.md`, to eliminate remaining internal inconsistencies after post-v1.0.4 verification. Corrected the architecture-to-implementation mapping so only A–H are lifecycle sub-phases; corrected the §18.2 field-compaction wording from nine entries to eight lifecycle entries plus a separate Gate; retired ambiguous capability-level shorthand execution semantics in favor of the mandatory canonical `Execute EXE-P0.<n>.<letter>` syntax; corrected final validation/readiness language to recognize `SOURCE-GAP-EXECPLAN-04` as the current implementation-side blocker; and aligned the companion operator runbook to v1.0.5. No scope, architecture, requirements, technology baseline, ADR status, P0 capability definition, execution counts, remediation mechanism, or implementation code was changed. Sections touched: §1 (Version row), §7, §18.2, §18.11.2, §18.11.9, §52, Summary K/U, Execution Plan Readiness, and the new version-1.0.5 self-check at the end. **v1.0.5 → v1.0.6** — surgical source-and-plan correction per `docs/prompts/AC005-Contract-Correction-Prompt.md`, applying the human-approved AC-005 / `CostLedgerEntry` contract decisions D-1 to D-4. It records `CONTRA-EXECPLAN-01`: `INTF-047` did not represent the complete `architecture.md` §27.1 ledger model, a frozen-source contract inconsistency resolved by the documented precedence in `conventions.md`'s header. `interfaces.md` §28.1 and `conventions.md` §14.1 were corrected in the same pass. The plan now corrects Capability 1's Sub-phase B Definition of Done (§18.4) without claiming it was met historically by `e353dcf`; adds the reconciliation of `EXE-P0.1.B` (`RECONCILED: GAP FOUND`) and formally assigns the remediation units `REM-P0.1.B-01` (Contract / Design Reconciliation) and `REM-P0.1.B-02` (Minimal Implementation Remediation) in §18.14.4; and records the G/H approval-evidence finding (§18.14.3). It also refreshes the stale current position (§18.18, §52, Readiness) and adds `SOURCE-GAP-EXECPLAN-05`/`-06` (§38). No upstream scope, architecture, technology baseline, ADR status, P0 capability definition, execution counts, or implementation code changed. **v1.0.6 → v1.0.7** — documentation-only decision-promotion correction, **DB-2**. It promotes the explicit human-operator decisions HD-1 to HD-4, made during the approved `REM-P0.1.B-01` (`34dd1f1`), into `interfaces.md` §28.1 (22 former `SOURCE-UNRESOLVED` types resolved; OD-28.1-A/B closed) and `conventions.md` §14.1 (null/`unverified` rule), as §18.14.4 requires before `REM-P0.1.B-02`. It resolves `SOURCE-GAP-EXECPLAN-05`/`-06`; records DB-1, the approved placeholder rule, as unchanged; adds §18.14.5; and refreshes the current position. `REM-P0.1.B-02` remains NOT EXECUTED; Capability 1 Gate and `EXE-P0.2.B` remain BLOCKED. No historical record, `CONTRA-EXECPLAN-01`, count, or implementation code changed. **v1.0.7 → v1.0.8** — documentation-only correction recording the human-operator decisions HQ-1 to HQ-6 and GS-1 (2026-09-24), made after `EXE-P0.2.B` returned `AI VERIFICATION: BLOCKED` on INTF-030 design gaps at P0. It records the decisions (§18.14.6), adds P0 realization notes to `interfaces.md` §18 and a `run_baseline` row to §26.1 (contract text unchanged), registers `SOURCE-GAP-EXECPLAN-07`/`SOURCE-GAP-EXECPLAN-08`/`-09` (§38), annotates the §18.5 B row, and synchronizes the stale Capability Gate P0.1 state with the operator's 2026-09-23 approvals (§1, §18.14.3, §18.14.5, §18.18, §52, Readiness). `SOURCE-GAP-EVAL-01` remains open. `EXE-P0.2.B` remains BLOCKED on `SOURCE-GAP-EXECPLAN-07`/`SOURCE-GAP-EXECPLAN-08`. No source code, test, or historical commit changed. **v1.0.8 → v1.0.9** — documentation-only correction per the operator-supplied v1.0.9 surgical-correction prompt (provided in session; no copy exists under `docs/prompts/`): adds the **Execution Assistance Layer** (§18.19) — the repository's Claude Code skills and subagents as development-workflow assistance inside an authorized unit, never an EAIOC runtime/architecture layer and never an authorization mechanism. It inventories the current `.claude/` agents and skills, adds a routing matrix by capability and sub-phase, a per-unit pre-flight and fast-fail rule, a minimum-sufficient-assistance rule, and the specialist-evidence-versus-verdict rule; adds AI Verification dimension **K** (§18.12.1; J stays the final verdict, so no reference is renumbered) and report line 10 (§18.12.3); annotates the §18.5 B row's no-op wording per HQ-3 and Summary K's gap list. P0 scope, sequencing, unit IDs, counts, Capability Gate semantics, approvals, and all historical evidence are unchanged. `EXE-P0.2.B` remains BLOCKED on `SOURCE-GAP-EXECPLAN-07`/`-08`. **v1.0.9 → v1.0.10** — documentation/governance-only correction per the operator-supplied v1.0.10 surgical-correction prompt (provided in session; no copy exists under `docs/prompts/`). It formally registers the `EXE-P0.2.B` blocker remediation as **`REM-P0.2.B-01`** (§18.14.7), under the existing `REM-P0.<n>.<letter>-<NN>` convention. That section defines the unit's scope (decision areas D-A to D-D, none pre-decided), prerequisites, Definition of Done, review and verification, approval, and its explicit relationship to `SOURCE-GAP-EXECPLAN-07`/`-08`. It extends §18.14's remediation mechanism to this one pre-execution contract/design case. It links the unit in §18.5, §18.14.6, §18.18, §18.19.7, §38, §52, Summary H/K and the readiness conclusion, and synchronizes the operator runbook. `REM-P0.2.B-01` is REGISTERED / NOT STARTED; `SOURCE-GAP-EXECPLAN-07`/`-08` remain OPEN; `EXE-P0.2.B` remains BLOCKED. No contract, source code, test, count, unit ID, or historical record changed. **v1.0.10 → v1.0.11** — source-contract correction **DB-3**, per the operator-directed instruction of 2026-09-25 (given in-session; no copy under `docs/prompts/`). It promotes the operator's `REM-P0.2.B-01` decisions (D-A to D-D and the operator's decisions of 2026-09-25) into `interfaces.md` §18 (new `BaselineEvaluationRecord`; field mappings; retrieval and verified-only rule; no-measurement principle), resolves `SOURCE-GAP-EXECPLAN-07`/`-08` at source and narrows `-09` (additive status updates in §38; the register rows are retained unmodified), records `REM-P0.2.B-01` as executed (`e4cf1f5`), AI-verified and human-approved, registers `REM-P0.2.B-02` (prerequisite of `EXE-P0.2.B`) and `REM-P0.2.B-03` (not a prerequisite) in the new §18.14.8 with an explicit extension of §18.14's pre-execution mechanism, records the explicit deferral of live Path A measurement at Capability Gate P0.2 (§18.10), redefines `EXE-P0.2.B` as contract-level and fixture-based (§18.5), and registers `SOURCE-GAP-EXECPLAN-10` to `-15` (§38). Six contract values and decisions are recorded as human contract decisions of 2026-09-25, not source-derived: the record's initial `schema_version` (`1.0.0`), the field name `source_entry_id`, the carrying of `run_type`, the retrieval count basis (count-all-then-verify), the no-measurement outcome (`run_baseline()` fails without returning a result), and the retention of the `interfaces.md` document Version 1.2.0 with an explicit amendment-history entry. Changed under the operator's file authorization: `docs/interfaces.md`, `docs/eval.md`, `docs/implementation-plan.md`, `docs/execution-plan.md`, `docs/execution-plan-p0-steps.md`, root `CLAUDE.md` (governance state only). `SOURCE-GAP-EVAL-01` and `SOURCE-GAP-IRG-02` remain open. No source code, test, count or existing unit ID changed. **v1.0.11 → v1.0.12** — documentation-only state-refresh correction, synchronizing this document with `REM-P0.2.B-02`'s already-completed execution. It records `REM-P0.2.B-02` as executed (`bf74ac3`), AI-verified (`PASS`), and human-approved (2026-09-27), which clears that named precondition of `EXE-P0.2.B` (§18.14.8, §18.15); `EXE-P0.2.B` remains **not yet executable**, pending its own pre-flight (§18.19.3), a fresh §18.15 guard check against the now-existing retrieval realization, and a Code Architect re-assessment — none of which has run. It refreshes every §18.14.8/§18.18/§52/Summary-K status, readiness and current-position block that referenced `REM-P0.2.B-02`'s prior `REGISTERED / NOT EXECUTED` status, using the established superseding-block pattern (no v1.0.11 text rewritten in place), and updates the next-executable-unit statement from `REM-P0.2.B-02` to `EXE-P0.2.B` (subject to that unit's own pre-flight). No contract, interface, schema, unit definition, count, source-gap definition, or governance semantic changed; `REM-P0.2.B-03` remains registered, not executed, not a prerequisite. **v1.0.12 → v1.0.13** — documentation-only state-refresh correction, synchronizing this document with `EXE-P0.2.B`'s already-completed execution. It records `EXE-P0.2.B` (Sub-phase B — Minimal Implementation) as executed (`a2d022f`), AI-verified (`PASS`), and human-approved (2026-09-27), with the full 92-test suite passing and all three governance agents' reviews (Architect `APPROVED FOR IMPLEMENTATION`, Reviewer `PASS WITH REQUIRED FOLLOW-UP` — one LOW finding, fixed in the same commit — Verifier `CONFORMANT WITH DOCUMENTED GAPS`) recorded, including the disclosed, not concealed, finding that the Architect/Reviewer/Verifier routing ran after implementation rather than before (a documented deviation from §18.19.4/§18.19.5's normal sequence that produced no required design change). It records `EXE-P0.2.C` as NOT EXECUTED and NOT AUTHORIZED, and Capability Gate P0.2 as NOT AUTHORIZED — `Approve EXE-P0.2.B` approved only that one sub-phase and does not chain to either. It refreshes every §18.14.8/§18.18/§52/Summary-K status, readiness and current-position block that referenced `EXE-P0.2.B`'s prior `NOT YET EXECUTABLE` status, using the established superseding-block pattern (no v1.0.12 text rewritten in place), and updates the next-executable-unit statement from `EXE-P0.2.B` to `EXE-P0.2.C`. No contract, interface, schema, unit definition, count, source-gap definition, or governance semantic changed; the documented Architect/Reviewer/Verifier ordering deviation is preserved as historical evidence, not rewritten or concealed. **v1.0.13 → v1.1.0** — **structural execution-authorization-model amendment, not a routine state refresh.** Adopted from the human decision register HD-CE-01 through HD-CE-16 (frozen 2026-09-28, following a dedicated read-only governance-redesign analysis and decision-collection process conducted outside this document). Adds new §18.20 "Continuous Phase-Driven Execution Model" — the authoritative source for continuous execution within an explicitly human-authorized Capability path: "phase" = Capability (§18.20.A); one `Execute <ID>` opens the path for the remaining sub-phases of that unit's Capability through its own Capability Gate, never another Capability (§18.20.B–C); path-internal units continue automatically after a PASS-class AI Verification and their own commit, reporting the new `### AI VERIFIED — CONTINUING` footer/state — never `HUMAN APPROVED`, never itself authorizing anything outside the path (§18.20.D–F, §18.12.4, §18.17); human `Approve …` is required only at the path's boundary, which must explicitly enumerate every unit it covers (§18.20.G); a resolved Human Decision Request auto-resumes the same path, never expanding it (§18.20.H); a prerequisite/remediation unit may execute automatically only when this plan explicitly designates that exact unit as path-internal — `REM-P0.2.B-03` is classified `Optional`, not path-internal (§18.20.I–J); eleven enumerated conditions unconditionally stop a path (§18.20.K); commit granularity is unchanged — one commit per changing unit, never merged (§18.20.L); the Capability boundary is absolute — no authorization ever crosses into the next Capability (§18.20.M); cross-session reconstruction uses repository evidence plus a runbook §20 authorized-path field to be added in a later, separate pass (§18.20.N); the model applies prospectively only, effective from `EXE-P0.2.C` — `EXE-P0.2.A`/`EXE-P0.2.B` remain historical under the prior per-unit model, never relabeled (§18.20.O); and "NO UNAUTHORIZED CHAINING" is established as the one authoritative replacement for the historical "no automatic chaining" principle (§18.20.P), which is retained verbatim at §18.11.12 and annotated `SUPERSEDED BY §18.20` rather than deleted. Cross-references qualifying, not rewriting, the pre-existing model are added at §18.2, §18.10, §18.11.1, §18.11.2, §18.11.3, §18.11.5, §18.11.6, §18.11.7, §18.11.12, §18.12.1, §18.12.4, §18.17, and §18.19.1. This amendment does not modify `.claude/agents/eaioc-p0-execution-orchestrator.md`, `.claude/skills/eaioc-execution-governance/SKILL.md`, `docs/execution-plan-p0-steps.md`, or root `CLAUDE.md` — those artifacts' own required amendments are explicitly deferred to separate, later, explicitly-directed correction passes (§18.20.Q), and until each is made, the orchestrator and skill continue to implement only the pre-existing per-unit model. No requirement, architecture, interface, schema, contract, unit definition, count (48 units + 6 Gates = 54 checkpoints, unchanged), source-gap definition, or historical execution record is changed by this amendment. **v1.1.0 → v1.1.1** — **structural governance correction, not a new decision round and not implementation or a state-changing execution.** Implements the human decision register HD-CE-17, HD-CE-18, and HD-CE-19 (frozen after v1.1.0, following a dedicated read-only follow-up audit and decision-collection process conducted outside this document), and fixes three drafting omissions in the v1.1.0 pass (§18.11.8, §18.12.5, §18.12.6 each lacked the qualifying cross-reference every other command-protocol section received). Adds the new canonical footer/state `### AI VERIFIED — CONTINUING (NOT APPLICABLE)` (§18.12.4) — distinct from ordinary `### AI VERIFIED — CONTINUING`, which remains PASS-class/committed-only — for a path-internal `NOT APPLICABLE` sub-phase: the AI Verification verdict stays `NOT APPLICABLE`; no implementation commit exists or is required; no individual human `Approve` is required; the unit counts as completed for path progression; it is never `HUMAN APPROVED`; it never authorizes anything outside the path; it is not a fifth AI Verification verdict (HD-CE-17). Corrects §18.2/§18.16's previously-unqualified N/A human-approval requirement to state the path-internal exception explicitly. Corrects §18.15's completion-guard semantics (the literal "Capability `<n>`.A has been approved" check): within the same §18.20 authorized path, that completion-only condition is now satisfied by `HUMAN APPROVED` (historical), `AI VERIFIED — CONTINUING` (continuous, PASS-class), or `AI VERIFIED — CONTINUING (NOT APPLICABLE)` (continuous, N/A) — explicitly, in every case, never satisfying human approval, human authorization, Capability Gate approval, boundary approval, or any guard whose purpose specifically requires human review/authorization (HD-CE-18, HD-CE-19); §18.15's existing generalization to later capabilities' own Sub-phase B (at minimum `EXE-P0.3.B`) is preserved and now carries the corrected semantics automatically, with no separate edit needed for Capability 3 onward, and no structurally equivalent guard was found elsewhere (Capabilities 4–6's own preconditions check Capability Gate closure only, already unaffected). Adds a parallel N/A-continuation branch to §18.17's state model, alongside the existing `CONTINUING` branch, both explicitly stated to never satisfy a `HUMAN APPROVED` condition while either may satisfy a completion-only guard within the same path. Corrects §18.18's v1.1.0 worked sequence, whose Sub-phase F step incorrectly resolved to ordinary `CONTINUING` despite Capability 2's F row being `NOT APPLICABLE` — it now resolves to `AI VERIFIED — CONTINUING (NOT APPLICABLE)`. Extends §18.20 with new subsections R (N/A continuation) and S (completion-guard semantics), and amends §18.20.G (boundary-approval enumeration must include N/A-continuation units, never retroactively read as their individual approval) and §18.20.N (cross-session reconstruction recognizes the new N/A state as valid path-completion evidence). This correction does not execute, verify, or approve any unit; `EXE-P0.2.C` remains, as a repository-state fact, `NOT EXECUTED, NOT AUTHORIZED`; the orchestrator, governance skill, `CLAUDE.md`, and runbook remain unmodified and unamended, so continuous execution — now including its corrected N/A and completion-guard semantics — is still not yet operative in practice (§18.20.Q, unchanged). **v1.1.1 → v1.1.2** — documentation-only correction under human decisions HD-CG-P0.3-01, -02 and -03 (2026-10-05). (a) **HD-CG-P0.3-01:** T1.1 Sanitizer is the frozen-source normalization/token-count component and remains **fail-open, RESTORE_ORIGINAL** (`architecture.md` §11.1, §30; `conventions.md` §16.1, §16.2); `EC-014` is directly applicable to code content; CIS (Content Integrity Screen) is a separate **fail-closed** security component (`architecture.md` §47.2.5, `SEC-016`) and is not merged into T1.1 or assigned to Capability 3. The previous Capability 3 fail-closed wording in §18.6 (the Security/Governance disposition and the A, B, E and H rows), in the tier summary and in §29 was corrected to this, and the withdrawn "None found directly" edge-case statement was replaced by `EC-014`. (b) **HD-CG-P0.3-02:** `SOURCE-GAP-EXECPLAN-16` (no authoritative T1.1 input/output interface contract; blocks `EXE-P0.3.B`) and `SOURCE-GAP-EXECPLAN-17` (`optimization-catalog.md` `TECH-001` cites `INTF-001`, which is `ControlPlaneRequest`, as the T1.1 interface) are registered in §38. Both remain OPEN; neither is resolved in this pass; `SOURCE-GAP-EXECPLAN-03` is not reused. (c) **HD-CG-P0.3-03:** this version bump, with this entry recorded. The T1.1 interface gap and the `TECH-001`/`INTF-001` mis-citation remain explicit gaps. No Java implementation was added by the Capability 3 A reconciliation. `EXE-P0.3.A` is recorded as `AI VERIFIED — CONTINUING` (commit `e4519d7`, after the plan correction commit `73ae247`), and is not individually approved. `EXE-P0.3.B` remains BLOCKED pending a human-approved T1.1 source contract (HD-CG-P0.3-04). Capability 4 has not started and the Capability 3 Gate has not been approved. **HD-CG-P0.3-04 to -08 (2026-10-05), recorded here because their decision text is otherwise not in the repository:** -04, no invented T1.1 types; `EXE-P0.3.B` stays BLOCKED until a source-level contract is recorded. -05, the T1.1 input is `ControlPlaneRequest.user_input` (INTF-001 §2.1), with no new wrapper; `ContextItem.content_type` only where a real `ContextItem` exists. -06, T1.1 token counting is deterministic, with the counter's identity and version carried, pre and post counted by the same counter, no provider-reported counts, and no fallback counter unless recorded as a decision. -07, the interface ID is `INTF-072` (`interfaces.md` §44, §37.1 row, index row). -08, documentation-only source-contract correction (`interfaces.md` v1.3.0 §44; `optimization-catalog.md` `TECH-001` citation; this register; runbook state block). Post-correction reviews (Architect BLOCKED; Verifier PASS WITH DOCUMENTED NON-BLOCKING GAP) raised: counter identity and version still undecided (blocks B); the null `user_input` contract gap (unregistered, awaiting a human ruling on its ID and decision); and the stale TOC, count and §36 total items, which were corrected in `interfaces.md`.
**v1.1.60 → v1.1.61 (2026-12-28, S4-45, product-delivery milestone record; documentation/governance recording only):** (a) New §18.14.12 records the Product Owner-approved milestone "Single-Provider End-to-End Vertical Slice": objective, target flow, local/non-production boundary, components to reuse, acceptance intent, two evidence tiers (A deterministic/loopback; B live provider, outside this record), exclusions, current dependencies and blockers, and the status NOT STARTED / NOT COMPLETE / NOT IMPLEMENTED / NOT EXECUTION-AUTHORIZED. (b) It is not a Master Plan v0.5 milestone entry: its objective overlaps MS-01's ("a request executes end to end") but MS-01's entry, exit and exclusion conditions (including the CAP-012 exclusion unless D-37 to D-40 accepted C-05) are untouched; MS-02/MS-03 entry conditions and the §18.14.10 MV-01/MV-02 interpretation are unchanged. (c) This header Version line, this entry and the terminal line. **Not done and not implied:** no unit registered or executed; no `Execute` or `Approve`; no live provider call, credential, spend, tokenizer approval, ADR or Request A/B decision; no source gap and no Section S row closed; no gate approved or reopened. The corresponding cumulative-report continuation is a separate commit.

**v1.1.59 → v1.1.60 (2026-12-28, human approval of `REM-P0.5.B-01`; documentation/governance recording only):** (a) §18.14.11 records `REM-P0.5.B-01` as **HUMAN-APPROVED** on the operator's explicit `Approve REM-P0.5.B-01` (session text, 2026-12-28), given after the AI Verification report that disclosed the documented gaps (T05 structural-only; T41 out of slice; T46 review item; T48 not applicable; the two out-of-area Javadoc inaccuracies; `tokensSaved()` and publication before the post-assembly gate; the open status-name and admitted-result gaps). The approval does not close any of them. (b) It approves this unit and its commits only: it approves no other unit, no capability gate, no ADR, no tokenizer, and does not make the stage default-on, canonical or production-ready. (c) This header Version line, this entry, the §18.14.11 update and the terminal line. **Not done and not implied:** no source gap and no Section S row is closed; Requests A and B remain open; `ADR-0005` stays PROPOSED; no gate is approved or reopened; no unit is execution-authorized. The runbook, root `CLAUDE.md` and the cumulative report are synchronized in separate commits.

**v1.1.58 → v1.1.59 (2026-12-28, S4-43, execution record and AI Verification of `REM-P0.5.B-01`; documentation/governance recording only):** (a) §18.14.11 records the actual state: the unit was executed under the operator's `Execute REM-P0.5.B-01` (session text) and committed as `75d8985` (stage conformance: bypass, seed none, content-free record), `e2ea534` (P1 local-only and CLI forced-off guard tests), `362272b` (design record), `0e9e59e` (the `bypassed` log field only when a configured stage was suppressed) and `48ad5ac` (the bypass flag read made the first statement of `PromptAssembler.assemble`, S3-A7, with the unchanged null validation after it; T05 supplementary test); the 49-row acceptance reconciliation is `1c0b214`. (b) Evidence: baseline 846 / 0 / 0 / 3; after the first commits 881; final tree 884 run / 0 failures / 0 errors / 3 skipped (the 3 skips are in `ScriptedPortContractTest`), reproduced by the final Verifier. (c) Final independent reviews on the exact final tree: Architect `APPROVED WITH CONDITIONS`, Reviewer `PASS` (re-reviewed `0e9e59e` and `48ad5ac`), Verifier `CONFORMANT WITH DOCUMENTED GAPS`; unit verdict `PASS WITH DOCUMENTED NON-BLOCKING GAP`. These are self-attested evidence of this session, not human approval. (d) The registered charter text's "48-row specification" is corrected to the live **49 numbered rows** (T01-T49; T49 was added in S4-40): 45 executable passes, T05 structural-only, T46 structural review item, T41 out of slice, T48 conditional and not applicable under S3-A5. **Not done and not implied:** no `Approve REM-P0.5.B-01`; no capability gate approved or reopened; no source gap or Section S row closed; Requests A and B open; `ADR-0005` PROPOSED; the stage is not default-on, not canonical and not production-ready; no savings, quality, latency or cost claim. The operator runbook is synchronized in a separate commit.

**v1.1.57 → v1.1.58 (2026-12-28, S4-42, application of the Product Owner-approved S3 plan amendment and registration of `REM-P0.5.B-01`; documentation/governance recording only):** (a) New §18.14.11 registers `REM-P0.5.B-01` as REGISTERED / NOT EXECUTED / NOT EXECUTION-AUTHORIZED, transcribing the S4-39 charter §2/§4 (scope, exclusions, prerequisites, allowed and prohibited areas, acceptance criteria, rollback, safety constraints, stop conditions, slice statement) and recording the approval provenance: unit class Option A decided 2026-12-24 (S4-40); plan amendment approved by the Product Owner in S4-41 ("Approve (record only)") and applied here. (b) One disclosed wording change against the charter: the first stop condition ("a missing approval of the plan amendment or an `Execute`") reads "a missing `Execute`" because the amendment approval is now recorded; the prerequisite row likewise records that approval as given. Further disclosed, non-substantive differences from the charter text: the Safety-constraints row omits the charter's lead-in "the slice statement carries two non-claims:" (both non-claims are kept); the Independent-review row omits the charter's "(plan ~4847)" pointer; two articles differ ("the exact counts" to "exact counts", "the plan" to "this plan"). Added by the amendment, not charter text: the statements that §18.14's remediation mechanism is extended only to this unit, that the unit is not counted among the 48 atomic units or 54 gated checkpoints, that Capability Gate P0.5 is not reopened, and that the REM identifier grammar is unchanged; each only restates existing plan rules and widens nothing. (c) This header Version line, this entry and the terminal line. **Not done and not implied:** no `Execute REM-P0.5.B-01`, no AI Verification, no human unit approval, no code, test or build; the REM prefix is accepted for this registration only on the H-R1 terms (no blanket naming precedent, grammar unchanged); `EXE-P0.5.B` is a numbering anchor only and Capability Gate P0.5 is not reopened; no other unit, gate, decision, source gap or Section S row changed. The operator runbook `docs/execution-plan-p0-steps.md` is synchronized in a separate commit. The next human action, not issued, is exactly `Execute REM-P0.5.B-01`.

**v1.1.25 → v1.1.26 (2026-11-27, operator-directed state synchronization and one registration; documentation/governance recording only; no Java, test, build file, contract (`interfaces.md`, `architecture.md`, `conventions.md`), ADR, agent or skill changed; no other unit executed, AI-verified or approved; no source gap closed, reclassified or registered; P0 Capability Gates P0.1–P0.6 and all historical evidence unchanged):** Approval: the operator's explicit instruction of 2026-11-27 headed "APPROVE REM-P0.6.C-01 + PLAN SYNC + E1 REGISTRATION" authorizing the "formal approval recording for REM-P0.6.C-01, based on commit 158609a7fb57a0df5763f794e4ce9a6547817ef6" (session text, not a repository file; the literal canonical command string `Approve REM-P0.6.C-01` was not used, and the instruction's own wording is the approval evidence recorded here). Commit `158609a7fb57a0df5763f794e4ce9a6547817ef6` (`158609a`, parent `ab32603`, committed locally 2026-11-27 on the operator's explicit staging-and-commit instruction for the reviewed 13-file candidate): 13 files, all added, 2,076 insertions — 6 production classes in the **new** package `com.eaioc.controlplane.application` (`AssemblyOverhead`, `CentralExecutionLayer`, `ControlPlaneConfiguration`, `EaiocApplication`, `ExecutionCommand`, `ExecutionOutcome`), 5 test classes in `src/test/.../application/` (`ApplicationScopeTest`, `CentralExecutionLayerTest`, `CompositionRootWiringTest`, `ConcurrentResubmissionTest`, `ExecutionTestSupport`) and the 2 previously untracked journey tests (`P0JourneyTest`, `P0SpringWiringTest`, absorbed by the operator's decision A; the only change to them is one Javadoc paragraph each). No `pom.xml`, `docs/`, ADR, `core/` type or approved P0 class changed; the operator's `.vscode/settings.json` and `control_plane/core/ContextEngineFoundation.md` modifications were not included. Tests: **567/567 in the full workspace** (0 failures, 0 errors, 0 skipped; Java 25.0.1, Maven 3.9.9, offline `-o`), 31 of them new in the `application` package (baseline 536, of which the 11 journey tests were then untracked); the run was made on the working tree whose 13 candidate files are identical to the commit (no source file was edited after it) and was **not re-run after the commit**. Verification (subagent verdicts recorded in-session, self-attested, not human approval): Architect pre-flight `APPROVED WITH CONDITIONS` (conditions applied); Reviewer `PASS WITH REQUIRED FOLLOW-UP` at the original review and at the delta re-review (all findings fixed; two final LOW follow-ups were test-only additions made after the delta report — the post-assembly test now also asserts both gate phases ran, and an `ExecutionCommand.toString` redaction test — and were **not independently re-reviewed**); Verifier `CONFORMANT WITH DOCUMENTED GAPS` at both reviews (it did not run Maven); unit verdict `PASS WITH DOCUMENTED NON-BLOCKING GAP`. Documented residuals (disclosed, none closed): duplicate admission is best-effort and **not atomic** (`ConcurrentResubmissionTest` characterizes it: both concurrent callers reach the provider, one response is returned, the loser fails closed with `ACCOUNTING_RECORD_FAILED`, one ledger entry remains, both attempts are kept in the measurement record); a failed first execution **permanently consumes its request id** (Q9 consequence; no retry or reset semantics exist in any source and none was built); **no durable audit sink** (gate WARNINGs are logged and carried in the outcome; `SOURCE-GAP-EXECPLAN-01`/`-35` open); the prompt-region flattening (newline-joined, empty regions skipped) is an **interim unit-local choice**; with production defaults (empty pricing, no tokenizer, no `AssemblyOverhead`, no `ExecutionPort`) every request is BLOCKed or refused, so a real execution still needs a provider adapter (a human decision beyond Q12; `ADR-0005` stays `PROPOSED`), an operator-supplied framing-allowance value and, for hard cost or input constraints, Request B; `CENTRAL_EXECUTION_COMPLETED`/`CENTRAL-EXECUTION` are local identifiers and `span_id` is a fresh UUID (`SOURCE-GAP-EXECPLAN-29`); there is no test for the reconciliation-skipped warning line and none asserting the writer's duplicate-rejected warning; no standalone design record exists for the unit (its limitations live in the class Javadoc); the journey-test content evidence is self-recorded (removing exactly the added Javadoc paragraph reproduces the SHA-256 recorded before the edit, `b48cdd9d…c4c5` and `2e9179ca…664a`; the files were untracked, so no independent baseline exists). State separation: IMPLEMENTED yes; TESTED yes; COMMITTED yes (`158609a`); AI-VERIFIED yes; HUMAN-APPROVED yes (this unit and that commit only); **the composition root and central execution layer now exist and are wired to the approved components, proved against a deterministic test adapter only — there is no real provider, so this is not a runnable product**; Capability Gate P0.6 is not reopened and **no gate is approved by this record**. `SOURCE-GAP-EXECPLAN-40`: the implementation remediation is delivered but the gap is **not closed** (its closure needs its own independent verification and a separate human approval, §18.14.9 Definition of Done (3)); `-12`, `-15`, `-45`, `-46`, `-52` and Requests A and B are unchanged and open. **Registration:** **`REM-P0.6.C-02` is REGISTERED / NOT EXECUTED (v1.1.26), registered on the operator's instruction of 2026-11-27; it is not execution-authorized.** **H-R1 disposition (accepted by the operator for this registration):** REM-P0.6.C-02 is accepted provisionally as the identifier for this bounded execution-overhead measurement experiment. The REM prefix is retained under the current plan grammar without introducing a new identifier class or changing the grammar. This decision applies to this registered experiment and does not establish a blanket naming precedent. The unit (§18.14.9, after the `REM-P0.6.C-01` row) is measurement-only, local, deterministic, non-network, non-provider and non-production-changing; its only prerequisite is `REM-P0.6.C-01` committed and formally approved (met by this version); Request A, Request B, provider selection, credentials, a provider adapter, real-provider execution, real pricing and a certified tokenizer are explicitly not prerequisites; it requires a separate explicit `Execute REM-P0.6.C-02`. The registration ID was verified unused by a repo-wide search before applying. Q1–Q13 are unchanged: this is a sixth registered unit added by the operator's instruction, not part of Q13's five.
**v1.1.24 → v1.1.25 (2026-11-19, EAIOC-DELIVERY-12, state synchronization after the human approval of `REM-P0.1.B-04`; documentation/governance recording only; no Java, test, build file, contract (`interfaces.md`, `architecture.md`, `conventions.md`), ADR, agent or skill changed; no other unit executed, AI-verified or approved; no source gap closed, reclassified or registered; P0 Capability Gates P0.1–P0.6 and all historical evidence unchanged):** On 2026-11-19 the human operator issued the explicit command `Approve REM-P0.1.B-04` in the Claude Code session (session text, not a repository file; it is the approval record, and its content was also recorded in `CLAUDE.md` and `docs/execution-plan-p0-steps.md` by the post-approval state synchronization of the same day). The unit had been executed on the operator's `Execute REM-P0.1.B-04` (after a pre-flight) and committed locally as `ac194a8` on 2026-11-18 (parent `ec507e7`, the v1.1.24 commit): one commit of 18 files, all added and all under `accounting/producer` — the field-source matrix and design record `control_plane/accounting/producer/FieldSourceMatrix.md`, 11 production classes in the **new** package `com.eaioc.controlplane.accounting.producer` (public: `ExecutionEntryProducer`, `ExecutionEvidence`, `LocalMeasurements`, `ProducedEntry`, `UnevidencedMemberException`; package-private: `EntryAssembler`, `MemberResolver`, `ResolvedMember`, `LedgerMember`, `MemberKind`, `FieldSourceClass`) and 6 test-tree files (the fixtures class `ProducerFixtures` and 5 test classes). The package is a new sibling of `accounting.ledger` and `accounting.measurement` because the approved `MeasurementScopeTest` pins `accounting.measurement`'s exact file list; `pom.xml`, `docs/`, `CostLedgerEntry`, `CostLedgerStore`, `LedgerCostReporter`, `BaselineRunner` and every approved P0 class are unchanged, no `core/` type was created, and there is no `@Component`, no logging and no `policy.*` dependency. **Test evidence, stated separately:** (a) before the unit, `mvn clean test` gave 471/471 in the full workspace and 460/460 on the committed tree; (b) after the unit, `mvn clean test` on 2026-11-18 (Java 25.0.1, Maven 3.9.9, no heap cap) gave **536 tests, 0 failures, 0 errors, 0 skipped, BUILD SUCCESS in the full workspace**; (c) 11 of those 536 are the user-owned **untracked** tests `journey/P0JourneyTest` (9) and `journey/P0SpringWiringTest` (2), which are not part of the committed tree, so 536 is **not** the committed-tree count; (d) the committed-tree-only run (the `journey` package excluded with `-Dtest="!com/eaioc/controlplane/journey/**"`) gave **525 tests, 0 failures, 0 errors, 0 skipped, BUILD SUCCESS**; (e) the 65 new tests (18 in `ExecutionEntryProducerTest`, 9 in `FieldSourceMatrixTest`, 22 in `MemberResolverTest`, 10 in `ProducerHonestyGuardTest`, 6 in `ProducerScopeTest`) reconcile as 471 + 65 = 536 and 460 + 65 = 525. Six mutation checks (an estimate written into a ledger field, reasoning ambiguity ignored, `requireVerified` ignored, the explicit-evidence channel made public, the retained members dropped from the `verified` rule, a wrong cache cost) each made tests fail and the files were restored. **Verification evidence, stated separately:** the Architect pre-flight returned `APPROVED WITH CONDITIONS` (conditions C1–C9 applied, no Human Decision Request needed); the Reviewer returned `PASS WITH REQUIRED FOLLOW-UP` (one MEDIUM — the Javadoc and matrix claimed more about cache read/write than the code did — and LOW items, all resolved) and then `PASS` on delta re-review round 1 of 2; the Verifier returned `CONFORMANT WITH DOCUMENTED GAPS` with no HIGH findings and, as instructed, **did not execute Maven** (recorded from the implementation session's Verifier report, not from the commit message) — the test evidence in (a)–(e), the delta-round count and the mutation-check restoration come from the implementation session's own runs and reports, not from the commit message; the unit's AI Verification verdict is `PASS WITH DOCUMENTED NON-BLOCKING GAP`; the commit message records the verdicts as prose (the exact verdict words) and its `Governance-*` trailers record only a coarse `PASS` per agent. This version (a) replaces the `REGISTERED / NOT EXECUTED` state of `REM-P0.1.B-04` with its actual state (the §18.14.9 "Authorization state" cell), using only the plan's existing states (executed, AI-verified, human-approved; §18.17); (b) adds an "Update in v1.1.25" paragraph, a "Status after v1.1.25" block and a v1.1.25 position block, retaining the v1.1.21 to v1.1.24 blocks as history; (c) records, without deciding, the limitations and open items below. **State separation:** IMPLEMENTED — yes; TESTED — yes; **INTEGRATED — NO**: no production code calls `ExecutionEntryProducer` (confirmed by search of `src/main` outside the package), so the producer is exercised only by tests; production composition remains assigned to the separately registered `REM-P0.6.C-01` and `SOURCE-GAP-EXECPLAN-40` stays open; AI-VERIFIED — yes, on the evidence above; HUMAN-APPROVED — yes, for this unit and commit `ac194a8` only. **In-place edits disclosed:** the header Version line, the §1 Version row, the `REM-P0.1.B-04` "Authorization state" cell (its v1.1.21 text is summarized as history inside the new cell; the original is recoverable from git) and a bracketed supersession note at the end of the §18.14.9 status paragraph were replaced or extended in place; every other change is additive, and the v1.1.21 to v1.1.24 paragraphs, status blocks and final lines are retained as history. The "Authorization state" and "Dependencies" cells of `REM-P0.6.C-01` are deliberately left unchanged as history (no unit definition is altered); where its "Dependencies" cell still lists `REM-P0.1.B-04` among the units that must first be executed, AI-verified and approved, the "Status after v1.1.25" block supersedes that eligibility wording (all four registered legs — `REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01`, `REM-P0.1.B-04` — are now met). **Limitations of the unit, disclosed and carried forward, none closed:** (1) **verified-rule restriction:** `verified = true` requires every non-nullable canonical member **and** every one of 16 retained measurement-bearing members to be directly measured or derived — stricter than the registered row, which names only the canonical members — so that a placeholder `baseline_cost` cannot reach the baseline reader inside a verified entry; (2) **split provenance:** provenance for 17 members (the 4 string-valued members and 13 retained members) is carried in `ProducedEntry`, not in the persisted `ExecutionMeasurementRecord`, because of its 64-measurement cap and numeric-only measurements (57 of 74 members are in the record); row item (5) is therefore met in full only for those 57; (3) **inferred retained mappings:** the retained `actual_input_tokens` and `actual_output_tokens` mappings are inferred from field names and `retained.actual_cost` is derived as input + output + cache cost; none is a newly ratified provider or ledger contract; (4) **attribution edge:** `currency` and `pricing_version` are not canonical members, so a fixture-only entry given explicit evidence over unusable pricing could be verified with `currency = "unknown"`; this is unreachable through the production evidence path and is carried into the `REM-P0.6.C-01` pre-flight; (5) **conservative cost semantics:** no cached-token inclusion semantics, cache-write rate or reasoning-token pricing is invented — `cost.input` requires cached-input, cache-read and cache-write tokens reported as zero (the final Reviewer correction: a cache read or write reported above zero leaves `cost.input`, `cost.cache` and actual cost not measured, while `cost.output` is unaffected), `cost.output` requires reasoning tokens reported as zero or absent, `cost.cache` is zero only when all three cache members are reported as zero, and every other uncertain cost member stays not measured (`null` is not zero); (6) **evidence-injection boundary:** the explicit-evidence channel is package-private so only a labelled `src/test` fixture can reach it, no public member accepts a measurement or a map, and reflection and behavior tests enforce this, so real P0 inputs can never yield `verified = true`; (7) **integration:** none — composition is `REM-P0.6.C-01`'s; (8) no logging is added; `organization_id` and `task_id` are required-non-blank pass-throughs (unit-local guards; `SOURCE-GAP-EXECPLAN-46` open); all `REM-P0.4.B-01`, `REM-P0.1.B-03` and `REM-P0.5.C-01` limitations stand unchanged (Requests A and B open; the cache-write limitation and the four LOW Architect observations; the sanctioned ledger writer must be used and a direct store write can bypass it; best-effort non-atomic checks; in-memory persistence; caller-asserted provenance; the Q9 reject-versus-same-result tension and the failed-first-execution consequence; non-nullable input/output usage with a typed failure instead of zeros; flattened `promptContent`; no `ControlPlaneError` mapping). **Not done and not implied:** the approval approves `REM-P0.1.B-04` and commit `ac194a8` only, does not reopen Capability Gate P0.1, approves no integration and ratifies nothing (`ADR-0005` stays `PROPOSED`); it resolves neither open human decision — *Request A* and *Request B* remain OPEN and unregistered — and it closes no source gap (`SOURCE-GAP-EXECPLAN-11`, `-12`, `-15`, `-40`, `-45`, `-46` and `-52` remain OPEN); no new remediation identifier is created; the 58-field canonical contract and the tenant/organization identity semantics are unchanged; `REM-P0.6.C-01` remains `REGISTERED / NOT EXECUTED` — not executed, not AI-verified, not human-approved and not execution-authorized — and is only a candidate for pre-flight, whose pre-flight must independently re-check every common §18.14.9 precondition and carry the outstanding items (use of the producer and `ExecutionLedgerWriter`; prompt-region flattening; the `ControlPlaneError` mapping; the Q9 duplicate/retry and failed-first-execution semantics; the attribution edge; Requests A and B; all `REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01` and `REM-P0.1.B-04` limitations) without resolving them by undocumented inference; no definition, dependency, acceptance criterion or common precondition of any unit is changed; no `Execute` is authorized by this version. **Review-round adjustments, disclosed (three adjustments made after the Architect and Verifier reviews of this amendment; none changes any unit's execution state, dependency, approval, count or authorization; no re-review was run for them):** (1) *wording precision* — the B-04 cell's v1.1.21 text is described as "summarized", not "quoted", because the clause "it may become eligible ... and it runs only after the human's own explicit `Execute`" was condensed; (2) *factual-scope clarification, not merely cosmetic* — the earlier wording "one registered unit" (in the §52 "v1.1.25 status" summary heading) and "the one remaining registered unit" (in its "PLAN READY" line) could be read as saying `REM-P0.6.C-01` is the only registered remediation unit in the repository, which is false: `REM-P0.2.B-03`, a separate Capability 2 remediation registered since v1.0.11, also remains registered, not executed, unchanged and not a prerequisite of anything. Both places now say "one registered post-Gate unit (`REM-P0.6.C-01`)" and state separately that `REM-P0.2.B-03` remains registered, not executed and unchanged. The correction narrows a claim to match what the plan already states elsewhere (the "Status after v1.1.25" Gates bullet); the underlying states — `REM-P0.6.C-01` REGISTERED / NOT EXECUTED and not execution-authorized, `REM-P0.2.B-03` registered and not executed, every dependency, approval and test count — are unchanged; (3) *formatting* — in the operator runbook only, a missing blank line before the new block's heading and a missing trailing newline were added. One pre-existing item was observed and **not** changed because it is a dated historical status row outside this amendment's scope: the `SOURCE-GAP-EXECPLAN-11` "Status update v1.1.20" row still says "the registered `REM-P0.1.B-04` is to record quality fields as not measurable", which is stale in tense only. Version bumped to 1.1.25.

**v1.1.23 → v1.1.24 (2026-11-18, EAIOC-DELIVERY-11, state synchronization after the human approval of `REM-P0.5.C-01`; documentation/governance recording only; no Java, test, build file, contract (`interfaces.md`, `architecture.md`, `conventions.md`), ADR, agent or skill changed; no other unit executed, AI-verified or approved; no source gap closed, reclassified or registered; P0 Capability Gates P0.1–P0.6 and all historical evidence unchanged):** On 2026-11-18 the human operator issued the explicit command `Approve REM-P0.5.C-01` in the Claude Code session (session text, not a repository file; it is the approval record, and its content was also recorded in `CLAUDE.md` and `docs/execution-plan-p0-steps.md` by the post-approval state synchronization of the same day). The unit had been executed on the operator's `Execute REM-P0.5.C-01` and committed locally as `f1b413e` on 2026-11-18 (parent `4885b78`, the v1.1.23 commit): one commit of 15 files — the design record `control_plane/providers/adapters/ExecutionPortDesign.md`, 8 production classes in `com.eaioc.controlplane.providers.adapters` (`ExecutionPort`, `ExecutionRequest`, `ExecutionUsage`, `ExecutionResult` with its `FinishReason` enum, the sealed `ExecutionFailureException` with `ExecutionProviderException` and `ExecutionTimeoutException`, and a package-local `MissingTenantIdException`) and 6 test-tree files (the public test double `ScriptedExecutionPort`, the fixtures class `ExecutionFixtures` and 4 test classes); `pom.xml`, `docs/adr` and every approved P0 class are unchanged, no `core/` type was created, no vendor SDK, HTTP client, credentials, model or provider names or logging exist in main code, and `ADR-0005` was not ratified. **Test evidence, stated separately:** (a) before the unit, `mvn clean test` gave 422/422 in the full workspace and 411/411 on the committed tree; (b) after the unit, `mvn clean test` on 2026-11-18 (Java 25.0.1, Maven 3.9.9, no heap cap) gave **471 tests, 0 failures, 0 errors, 0 skipped, BUILD SUCCESS in the full workspace**; (c) 11 of those 471 are the user-owned **untracked** tests `journey/P0JourneyTest` (9) and `journey/P0SpringWiringTest` (2), which are not part of the committed tree, so 471 is **not** the committed-tree count; (d) the committed-tree-only run (the `journey` package excluded with `-Dtest="!com/eaioc/controlplane/journey/**"`) gave **460 tests, 0 failures, 0 errors, 0 skipped, BUILD SUCCESS**; (e) the 49 new tests (15 in `ExecutionPortContractTest`, 17 in `ExecutionTypesTest`, 7 in `ExecutionFailureTest`, 10 in `ExecutionPortScopeTest`) reconcile as 422 + 49 = 471 and 411 + 49 = 460. Mutation checks (null defaulted to zero, prompt leaked by `toString`, a vendor name in main code) each made tests fail and the files were restored. **Verification evidence, stated separately:** the Architect pre-flight returned `APPROVED WITH CONDITIONS` (all seven conditions addressed); the Reviewer returned `PASS WITH REQUIRED FOLLOW-UP` (one MEDIUM scope-test comment-stripper defect and five LOW findings, all resolved) and then `PASS` on delta re-review round 1 of 2; the Verifier returned `CONFORMANT WITH DOCUMENTED GAPS` and, as instructed, **did not execute Maven** (recorded from the implementation session's Verifier report and the operator's DELIVERY-11 record, not from the commit message) — the test evidence in (a)–(e), the delta-round count and the mutation-check restoration come from the implementation session's own runs and reports, not from the commit message; the unit's AI Verification verdict is `PASS WITH DOCUMENTED NON-BLOCKING GAP`; the commit message records the verdicts as prose (the exact verdict words) and its `Governance-*` trailers record only a coarse `PASS` per agent. This version (a) replaces the `REGISTERED / NOT EXECUTED` state of `REM-P0.5.C-01` with its actual state (the §18.14.9 "Authorization state" cell), using only the plan's existing states (executed, AI-verified, human-approved; §18.17); (b) adds an "Update in v1.1.24" paragraph, a "Status after v1.1.24" block and a v1.1.24 position block, retaining the v1.1.21, v1.1.22 and v1.1.23 blocks as history; (c) records, without deciding, the limitations and open items below. **State separation:** IMPLEMENTED — yes; TESTED — yes; **INTEGRATED — NO**: no production code calls `ExecutionPort` (confirmed by search of `src/main` outside the package), so the port is exercised only by tests; production composition remains assigned to the separately registered `REM-P0.6.C-01` and `SOURCE-GAP-EXECPLAN-40` stays open; the port is a single-attempt, provider-neutral boundary, not a production provider integration and not the full `LLMProvider` of `interfaces.md` §7.1; `ScriptedExecutionPort` is a test double, not a provider; no real vendor adapter exists; AI-VERIFIED — yes, on the evidence above; HUMAN-APPROVED — yes, for this unit and commit `f1b413e` only. **In-place edits disclosed:** the header Version line, the §1 Version row, the `REM-P0.5.C-01` "Authorization state" cell (its v1.1.21 text is quoted as history inside the new cell) and a bracketed supersession note at the end of the §18.14.9 status paragraph were replaced or extended in place; every other change is additive, and the v1.1.21, v1.1.22 and v1.1.23 paragraphs, status blocks and final lines are retained as history. The "Authorization state" and "Dependencies" cells of `REM-P0.1.B-04` and `REM-P0.6.C-01` are deliberately left unchanged as history (no unit definition is altered); where their "Dependencies" cells still list `REM-P0.5.C-01` among the units that must first be executed, AI-verified and approved, the "Status after v1.1.24" block supersedes that eligibility wording (for `REM-P0.1.B-04` all three registered legs — `REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01` — are now met; for `REM-P0.6.C-01` the `REM-P0.1.B-04` leg is not). **Limitations of the unit, disclosed and carried forward, none closed:** (1) **provider integration:** the port is interim (`ADR-0005` stays `PROPOSED`; decision Q12 authorizes only this limited internal port and a test double, not any production vendor adapter); (2) **usage and request/result semantics:** `input_tokens` and `output_tokens` are non-nullable as `interfaces.md` §7.2 declares, so an adapter that cannot report them must fail with a typed provider failure and never return zeros; cached-input, reasoning, time-to-first-token and cache read/write values stay `null` when unavailable and are never defaulted to zero; `promptContent` is one flattened string pending the composing layer's decision (the corpus defines no rule for joining the Prompt Assembler's three regions); result `content` is narrowed to `String`; `maxOutputTokens` must be at least 1 when present (a unit-local plausibility guard, not a sourced rule); no reusable contract-test base exists for a future real adapter; (3) **errors:** the typed failures have no message or cause parameter and add no `ControlPlaneError` code; mapping them onto the §25.2 provider and timeout series belongs to `REM-P0.6.C-01`; no retry policy is invented; (4) **cache write:** a non-null `cacheWriteTokens` is data only, and a consumer must treat it as invalidating the `REM-P0.4.B-01` conservative upper-bound claim, which holds only while no provider-native cache write is requested or performed; (5) **measurement:** `REM-P0.1.B-04` must map a `null` usage value to `NOT_MEASURED`, never to zero. The `REM-P0.4.B-01` and `REM-P0.1.B-03` limitations stand unchanged: Requests A and B open; the cache-write pricing limitation and four LOW Architect documentation observations carried forward; the sanctioned ledger writer must be used and the public store write can bypass it; the existence check is best-effort and non-atomic; persistence is in-memory and process-lifetime only; provenance is caller-asserted; every provider attempt, including a rejected duplicate, must be recorded by the future integration layer; the Q9 reject-versus-same-result tension and the failed-first-execution resubmission consequence remain undecided. **Not done and not implied:** the approval approves `REM-P0.5.C-01` and commit `f1b413e` only and ratifies nothing (`ADR-0005` stays `PROPOSED`); it resolves neither open human decision — *Request A* and *Request B* remain OPEN and unregistered — and it closes no source gap (`SOURCE-GAP-EXECPLAN-12`, `-15`, `-40`, `-45`, `-46` and `-52` remain OPEN); no new remediation identifier is created; `REM-P0.1.B-04` and `REM-P0.6.C-01` remain `REGISTERED / NOT EXECUTED` and `REM-P0.1.B-04` is only a candidate for pre-flight; no definition, dependency, acceptance criterion or common precondition of any unit is changed; no `Execute` is authorized by this version. Version bumped to 1.1.24.

**v1.1.22 → v1.1.23 (2026-11-16, EAIOC-DELIVERY-10, state synchronization after the human approval of `REM-P0.1.B-03`; documentation/governance recording only; no Java, test, build file, contract (`interfaces.md`, `architecture.md`, `conventions.md`), ADR, agent or skill changed; no other unit executed, AI-verified or approved; no source gap closed, reclassified or registered; P0 Capability Gates P0.1–P0.6 and all historical evidence unchanged):** On 2026-11-16 the human operator issued the explicit command `Approve REM-P0.1.B-03` in the Claude Code session (session text, not a repository file; it is the approval record, and its content was also recorded in `CLAUDE.md` and `docs/execution-plan-p0-steps.md` by the post-approval state synchronization of the same day). The unit had been executed on the operator's `Execute REM-P0.1.B-03` and committed locally as `7393cb0` on 2026-11-14 (parent `464977b`, the v1.1.22 commit): one commit of 16 files, all under `accounting/measurement/` — the design record `control_plane/accounting/measurement/ExecutionIdentityAndMeasurement.md`, 8 production classes and 7 test classes (6 test classes plus the shared fixtures class `MeasurementTestFixtures`); `accounting.ledger`, `CostLedgerStore`, `LedgerCostReporter`, `CostLedgerEntry`, `BaselineRunner`, `CostLedgerTenantIsolationTest` and `pom.xml` are byte-unchanged. **Test evidence, stated separately:** (a) the full-workspace run `mvn clean test` on 2026-11-16 (Java 25.0.1, Maven 3.9.9, no heap cap) gave **422 tests, 0 failures, 0 errors, 0 skipped, BUILD SUCCESS**; (b) 11 of those 422 are the user-owned **untracked** tests `journey/P0JourneyTest` (9) and `journey/P0SpringWiringTest` (2), which are not part of the committed tree, so 422 is **not** the committed-tree count; (c) the committed-tree-only run (the `journey` package excluded with `-Dtest="!com/eaioc/controlplane/journey/**"`) gave **411 tests, 0 failures, 0 errors, 0 skipped, BUILD SUCCESS**; (d) the 76 new tests of the unit (8 + 6 + 13 + 18 + 7 + 24 in six new test classes) reconcile as 411 − 76 = 335 committed-tree tests before the unit, and 335 + 11 = 346, the pre-unit figure the commit message reports — an arithmetic reconciliation, not an independent re-run of the pre-unit tree. The commit message's mutation-check claims and its `-Xmx400m` heap setting are not independently evidenced and were not reproduced. **Verification evidence, stated separately:** the original Architect (`APPROVED WITH CONDITIONS`), Reviewer (`PASS WITH REQUIRED FOLLOW-UP`, then `PASS` on delta review) and Verifier (`CONFORMANT WITH DOCUMENTED GAPS`) verdicts exist only as prose in the commit message — no `Governance-*` trailers, and the reports themselves were not preserved — so they are **self-attested** and not independently available artifacts; the commit message states the unit was "AI-verified only; not human-approved" but does not state a §18.12 verdict word. The evidence that is independently re-derivable is a **post-commit verification on 2026-11-16**: a fresh, read-only Verifier pass on the committed tree returned `CONFORMANT WITH DOCUMENTED GAPS` (no HIGH finding), together with the test reproduction in (a)–(c). **Concurrency, as tested:** the writer test races 16 threads on one tenant and 8 on another, each tenant with one shared `request_id`, and shows exactly one winner per tenant, so same-tenant/same-request rejection is atomic at the writer through the store's `putIfAbsent`; no test races the existence check against a write (the check is disclosed as best-effort and not atomic). This version (a) replaces the `REGISTERED / NOT EXECUTED` state of `REM-P0.1.B-03` with its actual state (the §18.14.9 "Authorization state" cell), using only the plan's existing states (executed, AI-verified, human-approved; §18.17); (b) adds an "Update in v1.1.23" paragraph, a "Status after v1.1.23" block and a v1.1.23 position block, retaining the v1.1.21 and v1.1.22 blocks as history; (c) records, without deciding, the limitations and open items below. **State separation:** IMPLEMENTED — yes; TESTED — yes; **INTEGRATED — NO**: no production caller outside the `accounting/measurement` package invokes `ExecutionLedgerWriter`, `ExecutionMeasurementStore` or `ExecutionEntryIdentity`, so the capability is exercised only by tests; production composition remains assigned to the separately registered `REM-P0.6.C-01` (and the provider-neutral port to `REM-P0.5.C-01`), and `SOURCE-GAP-EXECPLAN-40` stays open; AI-VERIFIED — yes, on the evidence above; HUMAN-APPROVED — yes, for this unit and commit `7393cb0` only. **In-place edits disclosed:** the header Version line, the §1 Version row, the `REM-P0.1.B-03` "Authorization state" cell (its v1.1.21 text is quoted as history inside the new cell) and a bracketed supersession note at the end of the §18.14.9 status paragraph were replaced or extended in place; every other change is additive, and the v1.1.21 and v1.1.22 paragraphs, status blocks and final lines are retained as history. The "Authorization state" cells and "Dependencies" cells of `REM-P0.5.C-01`, `REM-P0.1.B-04` and `REM-P0.6.C-01` are deliberately left unchanged as history (no unit definition is altered); where `REM-P0.1.B-04`'s and `REM-P0.6.C-01`'s "Dependencies" cells still list `REM-P0.1.B-03` among the units that must first be executed, AI-verified and approved, the "Status after v1.1.23" block supersedes that eligibility wording (the `REM-P0.4.B-01` and `REM-P0.1.B-03` legs are met; the other legs are not). **Limitations of the unit, accepted by its registered Definition of Done (5) and carried forward, none closed:** (1) the sanctioned path is `ExecutionLedgerWriter` and is convention-enforced: `CostLedgerStore.write` stays public, so a direct write under another `entry_id` can still create a second entry for one `(tenant_id, request_id)`, which count-all-then-verify treats as invalidating the measurement (characterized by a test, not endorsed); `REM-P0.6.C-01` must use `ExecutionLedgerWriter` exclusively; (2) the pre-provider existence check is best-effort, is not atomic and sees only entries written under the deterministic identity; (3) the ledger and the measurement record are in-memory and process-lifetime only; durable, process-independent persistence and multi-instance coordination remain ADR-gated (`ADR-0001`, `ADR-0002`, `ADR-0006`, all `PROPOSED`); (4) measurement provenance is caller-asserted, not independently verified, and a `DERIVED` value may name an input held outside its attempt, so provenance of external inputs is not enforced (stronger enforcement is future work and is not claimed); (5) **duplicate and retry lifecycle, to be settled by governed decisions and not by this version:** every provider attempt must be recorded with `recordAttempt`, including a second provider call whose ledger write was rejected as a duplicate, and a duplicate must not be described as a retry; the Q9 tension between rejecting a duplicate resubmission and returning the same prior result (§18.14.9 note (e); `SCN-REQ-009`, `interfaces.md` §1.5/§26.1, `conventions.md` §4.5) is carried to the `REM-P0.6.C-01` pre-flight undecided; and a failed first execution whose `verified = false` fallback entry is written under the deterministic identity permanently blocks resubmission of that `(tenant_id, request_id)` (a consequence of Q9) — no new idempotency policy is invented here; (6) the non-blocking observations of the post-commit verification: `ExecutionMeasurementStore.recordAttempt`'s Javadoc names `IllegalArgumentException` where a null map or outcome gives `NullPointerException`, and the design record says measurement names are "trimmed" where the code rejects whitespace. **Not done and not implied:** the approval approves `REM-P0.1.B-03` and commit `7393cb0` only and does not reopen Gate P0.1; it resolves neither open human decision — *Request A* (the currency of `OptimizationPolicy.max_cost_per_request` and `max_monthly_cost` is unstated) and *Request B* (no approved production tokenizer source or certification) remain OPEN and unregistered — and it closes no source gap (`SOURCE-GAP-EXECPLAN-12`, `-15`, `-40`, `-45`, `-46` and `-52` remain OPEN; the future counterfactual baseline/optimized-run relationship remains the deferred dependency of `-15`); the `REM-P0.4.B-01` cache-write limitation (the conservative input estimate is an upper bound only while no provider-native cache write is requested or performed) and its four LOW Architect documentation observations stand and are carried into the `REM-P0.5.C-01` and `REM-P0.6.C-01` pre-flights; `REM-P0.5.C-01`, `REM-P0.1.B-04` and `REM-P0.6.C-01` remain `REGISTERED / NOT EXECUTED`; no definition, dependency, acceptance criterion or common precondition of any unit is changed; no `Execute` is authorized by this version. Version bumped to 1.1.23.

**v1.1.21 → v1.1.22 (2026-11-14, EAIOC-DELIVERY-08, state synchronization after the human approval of `REM-P0.4.B-01`; documentation/governance recording only; no Java, test, build file, contract (`interfaces.md`, `architecture.md`, `conventions.md`), ADR, agent or skill changed; no other unit executed, AI-verified or approved; no source gap closed, reclassified or registered; P0 Capability Gates P0.1–P0.6 and all historical evidence unchanged):** On 2026-11-14 the human operator issued the explicit command `Approve REM-P0.4.B-01` in the Claude Code session (session text, not a repository file; it is the approval record, and its content was also recorded in `CLAUDE.md` and `docs/execution-plan-p0-steps.md` by the post-approval state synchronization). The unit had been executed on the operator's `Execute REM-P0.4.B-01` and committed locally as `2abf4af` (26 production classes in `providers/profiles/` and `policy/context_policy/`, 5 test classes plus a shared test-fixtures class, design record `control_plane/policy/context_policy/PreExecutionBudgetGate.md`), then received one human-authorized corrective follow-up commit `db79362` (EAIOC-DELIVERY-07; an explicit, disclosed exception to the one-commit-per-unit rule of §18.14.9 common governance item 5, on the precedent of `f75d8f7` and `baccd17`, not a second unit: the optional cached-input rate is carried and validated and is never applied to the worst-case bound). AI Verification: `PASS WITH DOCUMENTED NON-BLOCKING GAP`; final bounded delta reviews: Architect `APPROVED WITH CONDITIONS`, Reviewer `PASS`, Verifier `CONFORMANT WITH DOCUMENTED GAPS`; registered Definition of Done met with documented limitations; full suite 346/346 passed, 0 failures, 0 errors, 0 skipped (Java 25.0.1, Maven 3.9.9; the `-Xmx400m` heap cap used for that run is not independently evidenced by any recorded artifact). This version (a) replaces the `REGISTERED / NOT EXECUTED` state of `REM-P0.4.B-01` with its actual state (the §18.14.9 status text and the unit row), using only the plan's existing states (executed, AI-verified, human-approved; §18.17); (b) adds a "Status after v1.1.22" block and a v1.1.22 position block, retaining the v1.1.21 blocks as history; (c) records, without deciding, the open items below. **In-place edits disclosed:** the header Version line, the §1 Version row, the `REM-P0.4.B-01` "Authorization state" cell (its v1.1.21 text is quoted as history inside the new cell) and a bracketed supersession note at the end of the §18.14.9 status paragraph were replaced or extended in place; every other change is additive, and the v1.1.21 paragraph, its status blocks and its final line are retained as history. The "Authorization state" cells of `REM-P0.1.B-03`, `REM-P0.5.C-01`, `REM-P0.1.B-04` and `REM-P0.6.C-01` are deliberately left unchanged as v1.1.21 history (no unit definition is altered); where `REM-P0.1.B-04`'s and `REM-P0.6.C-01`'s cells still list `REM-P0.4.B-01` among the units that must first be executed, AI-verified and human-approved, the "Status after v1.1.22" block supersedes that eligibility wording (the `REM-P0.4.B-01` leg is met; the other legs are not). **Not done and not implied:** the approval approves `REM-P0.4.B-01` and its two commits only; it resolves neither open human decision the unit raised — *Request A* (the currency of `OptimizationPolicy.max_cost_per_request` and `max_monthly_cost` is unstated; a non-null policy cost cap BLOCKs, never assumed USD, never ignored) and *Request B* (no approved production tokenizer source; nothing is certified; JTokkit remains only the T1.1 local estimator, `interfaces.md` §44.4; requests with a cost cap or input-token limit keep failing closed) — and no identifier was registered for either; it closes no source gap (`SOURCE-GAP-EXECPLAN-12`, `-15`, `-40`, `-45` and `-52` remain OPEN; criterion (2) of `-45` stays NOT SATISFIED); the unit is not integrated (no composition root or provider port; owned by `REM-P0.5.C-01` and `REM-P0.6.C-01`); the cache-write limitation stands (the conservative input estimate is an upper bound only while no provider-native cache write is requested or performed) and is carried into the pre-flights of `REM-P0.5.C-01` and `REM-P0.6.C-01`, as are four LOW Architect documentation observations of the final review (the Request A Option 2 versioning citation should be `conventions.md` §22.1; the cache-write limitation is not repeated in the design record's §10; "requested" should read "requested or performed"; the design record does not state that `max_monthly_cost` is not evaluated by this unit); `REM-P0.1.B-03`, `REM-P0.5.C-01`, `REM-P0.1.B-04` and `REM-P0.6.C-01` remain `REGISTERED / NOT EXECUTED`; no definition, dependency, acceptance criterion or common precondition of any unit is changed; no `Execute` is authorized by this version. Version bumped to 1.1.22.

**v1.1.20 → v1.1.21 (2026-11-06, EAIOC-DELIVERY-04, human approval of technical decisions Q1–Q13 and two interpretations; documentation/governance recording and unit registration only; no Java, test, build file, contract (`interfaces.md`, `architecture.md`, `conventions.md`), ADR, agent or skill changed; no unit executed, AI-verified or human-approved as an implementation; no source gap closed or reclassified; P0 Capability Gates P0.1–P0.6 and all historical evidence unchanged):** The human operator explicitly approved Q1–Q13, with the qualifications recorded in §18.14.9, and two additional interpretations (A: meaning of hard-constrained; B: provider-bound input) through the user-authored EAIOC-DELIVERY-04 prompt dated 2026-11-06, which is the authorization record (session text, not a repository file). This version (a) replaces each PENDING status in §18.14.9 with the approved decision, its date and source, the affected units, and the applicable constraints and unresolved dependencies, distinguishing the approved text from frozen-source text; (b) records the two interpretations as approved human decisions; (c) moves the five units from PROPOSED to **REGISTERED / NOT EXECUTED** (the §18.14.8 wording), keeping their definitions, dependencies, acceptance criteria and exclusions and adding only the constraints the approved text imposes (USD comparison currency and a versioned conversion source, Q3; the output limit as an independently enforced hard constraint and the unconstrained-advisory rule, Q5; non-bypassable policy gates and durable-evidence handling, Q6/Q7; no new canonical ledger field and no persistence-contract change, Q11); (d) updates the wording of §18.20.J, the §19.2.9 records label paragraph (the AWO-06-G and AWO-06-I records are unchanged), §38 and §52. **In-place edits disclosed:** the header Version line, the §1 Version row, the v1.1.20 §18.14.9 text (decision tables, banner, authorization rows, status), the §19.2.9 records label paragraph and the v1.1.20-added wording in §18.20.J and §38 were replaced rather than appended; the v1.1.20 history paragraph, its §52 status block, its "Status after v1.1.20" bullets and its final line are retained as history. The v1.1.20 paragraph and status blocks below are retained as history, and their PROPOSED/PENDING statements are superseded by this version for Q1–Q13 and the five units. **Not done and not implied:** the approval approves no implementation (each unit still needs its own explicit `Execute`, AI Verification and separate `Approve`); `SOURCE-GAP-EXECPLAN-12`, `-15`, `-40`, `-45` and `-52` remain OPEN (`-40` stays open although `REM-P0.6.C-01` owns its implementation remediation); criterion (2) of `-45` stays NOT SATISFIED; `EXE-P1.1.A` is unapproved and `EXE-P1.1.B` is blocked; `ADR-0005` and every other proposed contract remain unratified (Q12 authorizes only a limited interim port); the 58-field canonical schema and the tenant/organization identity semantics are unchanged; no `Execute` is authorized by this version. Version bumped to 1.1.21.

**v1.1.19 → v1.1.20 (2026-11-06, EAIOC-DELIVERY-03/03A, **PROPOSED — PENDING EXPLICIT HUMAN APPROVAL — NOT EXECUTION-AUTHORIZED**; proposed technical decisions Q1–Q13; documentation/governance proposal only; no Java, test, build file, contract (`interfaces.md`, `architecture.md`, `conventions.md`), ADR, agent or skill changed; no unit executed, AI-verified or approved; no source gap closed or reclassified; P0 Capability Gates P0.1–P0.6 and all historical P0 evidence unchanged):** Following the read-only first-execution investigations (EAIOC-DELIVERY-01/-02), the EAIOC-DELIVERY-03 request (session text, not a repository record) presented thirteen technical directions Q1–Q13 and requested the drafting of a plan amendment. **The human has since clarified (EAIOC-DELIVERY-03A, 2026-11-06) that no Git command has been run, the amendment has not been explicitly approved, Q1–Q13 have not been explicitly approved, and no implementation unit has been executed or approved.** This proposal therefore records all thirteen as **PROPOSED — PENDING EXPLICIT HUMAN APPROVAL** and attributes none of them to the human. It (a) records Q1–Q13 as proposals and proposes the registration of five post-Gate remediation units in new §18.14.9, proposing to extend §18.14's remediation mechanism explicitly and only to them: `REM-P0.4.B-01` (pre-execution cost estimator and budget gate), `REM-P0.1.B-03` (ledger identity and execution measurement lifecycle), `REM-P0.5.C-01` (provider-neutral execution port), `REM-P0.1.B-04` (honest canonical measurement producer) and `REM-P0.6.C-01` (production composition root and central execution layer, the owner of the implementation remediation for `SOURCE-GAP-EXECPLAN-40`), with the dependency graph, acceptance criteria and standalone per-unit execution rules; (b) records, separately and without averaging, the independent consistency-check reports AWO-06-G (PASS WITH DOCUMENTED GAPS on a six-document scope; criterion (2) UNABLE TO DETERMINE) and AWO-06-I (NOT CONFORMANT AS A WHOLE — CONSISTENCY GAPS FOUND; evidence INCOMPLETE; criterion (2) NOT SATISFIED) in §19.2.9, with their limits and a reconciliation of their findings against existing gaps (association only, no new gap ID; the R-d `EC-028` attribution is corrected to `EC-031`/`EC-034`); and (c) adds additive status updates in §38 and a v1.1.20 status block in §52. **In-place edits disclosed (everything else is additive):** three existing lines were changed rather than appended to — the header `Version` line; the §1 Document Control `Version` row, whose stale history note (the 1.1.2–1.1.4, 1.0.11 and HD-CE remarks, all superseded and recorded in the Correction History) was replaced by a pointer to the header; and the §19.2.9 closure-criteria paragraph, which keeps its five criteria verbatim and gains one appended status sentence for criterion (2). Nothing else of the existing text was rewritten. **Not done and not implied:** the parent committed version (v1.1.19) is unchanged by this proposal, and nothing in this proposal is in force until the human's explicit approval of it is recorded in the plan text (see "Status after v1.1.20" in §18.14.9); `SOURCE-GAP-EXECPLAN-12`, `-15`, `-40`, `-45` and `-52` all remain OPEN; criterion (2) of `-45` is not satisfied; `EXE-P1.1.A` is not approved (the revised note is unapproved and the `9fa58f8` approval does not carry over); `EXE-P1.1.B` remains blocked; `ADR-0005` and every proposed contract remain unratified; nothing in this pass authorizes any `Execute`. The operator runbooks `docs/execution-plan-p0-steps.md` and `docs/execution-plan-p1-steps.md`, root `CLAUDE.md` (which still names v1.1.19) and the `.claude` agents and skills were deliberately not edited; their synchronization is a separate, human-directed step. Version number 1.1.20 is proposed and pending explicit human approval; committing this text does not itself approve it.

**v1.1.18 → v1.1.19 (2026-10-26, human decisions G1–G7 and G9 on `SOURCE-GAP-EXECPLAN-45`, recorded in §19.2.9; documentation/governance-recording and authoritative-contract correction only; no Java, test or build file changed; no `EXE-P1.*` unit executed or approved; P0 execution state, approved P0 classes and all historical P0 evidence unchanged):** The human approved Option E for the tenant-isolation contract of `ContextItem` and decided the blocking questions of the Phase A decision gate. This pass records those decisions (§19.2.9) and applies one coordinated documentation correction: `architecture.md` Rev 1.4 (new §49, Trusted Identity and Tenant Scope Resolution, a logical pre-pipeline responsibility with no assigned runtime owner), `interfaces.md` v1.4.0 (§1.12 restated as conformance by usage; `ContextItem` gains `tenant_id` and `organization_id`; context operations gain an explicit `scope` input; `MemoryEntry` and `MemoryRetrievalRequest` gain `organization_id`; new §23.4, §27.3 and §27.4), `conventions.md` 1.2.0 (propagation, §13.11, §16.2, and the documentary correction of the conflicting `T0.x` labels, `CONTRA-EXECPLAN-03`), `security.md` 1.1.0, `edge-cases.md` 1.3.0 (`EC-001`/`EC-028` amended; `EC-214`–`EC-222` added), `optimization-catalog.md` 1.0.1 and `cache-strategy.md`. Eight gaps are registered (`SOURCE-GAP-EXECPLAN-46`–`-53`). **`SOURCE-GAP-EXECPLAN-45` is narrowed and remains open; `SOURCE-GAP-EXECPLAN-40` and `-44` are unchanged and open.** The `EXE-P1.1.A` approval recorded at `9fa58f8` was given against the pre-correction closure and does not cover the revised closure: the design note must be revised and receive a fresh full `Approve EXE-P1.1.A`. `EXE-P1.1.B` remains blocked. The specified isolation behavior is not implemented anywhere. `docs/execution-plan-p1-steps.md` was not edited. Version bumped to 1.1.19.

**v1.1.17 → v1.1.18 (2026-10-26, human directive on the pending `EXE-P1.1.A` design alignment; documentation/governance-recording only; no implementation; no `EXE-P1.*` unit executed or approved; P0 execution state and all historical P0 evidence unchanged):** The `EXE-P1.1.A` design note specifies a human-directed, privacy-safe `ContextItem.toString()` (AP-5) that the v1.1.17 text of the `EXE-P1.1.B` row did not list, although that row forbids "behavior the source does not support". This pass makes that one behavior explicitly in scope for `EXE-P1.1.B`: `ContextItem.toString()` returns exactly the fixed, instance-independent string `ContextItem [REDACTED-CUSTOM]` (the `conventions.md` §5.5 `[REDACTED-{CATEGORY}]` token), so no raw `content`, `itemId`, `tokenCount` or any other member value is printed; it adds no logging and grants no other behavior. The `EXE-P1.1.B` row's tests and Definition of Done are aligned to that string and to the range checks the approved note lists (AP-3), and its diff-scope wording is clarified (the committed `EXE-P1.1.A` note is unchanged and no existing file is modified). Nothing else changes: `SOURCE-GAP-EXECPLAN-45` still **blocks `EXE-P1.1.B`**, `SOURCE-GAP-EXECPLAN-44` and `AHD-X-2` keep their D3 scope, D1–D4 and every open question are unchanged, and no gap is closed. Version bumped to 1.1.18.

**v1.1.16 → v1.1.17 (2026-10-26, human directive on the pending `EXE-P1.1.A` design closure; documentation/governance-recording only; no implementation; no `EXE-P1.*` unit executed or approved; P0 execution state and all historical P0 evidence unchanged):** The `EXE-P1.1.A` design note and its Architect assessment found that the v1.1.16 text of §19.2.3 asserted, without any authoritative source, that tenant isolation for `ContextItem` is "a caller and API-boundary concern for later units". That assertion is withdrawn and is not replaced by another assignment. §19.2.9 now records that the tenant association and isolation ownership of `ContextItem` are unresolved, because `interfaces.md` §1.12 ("Every interface schema includes `tenant_id` and `organization_id`") and §5.1 (`ContextItem`, registered as INTF-004 in §36, defined with neither field) conflict and no source defines an isolation contract. The conflict is registered as `SOURCE-GAP-EXECPLAN-45` (§38) and **blocks `EXE-P1.1.B`** until an explicit human decision establishes the required contract or an exception; it does not block `EXE-P1.1.A`. No tenant field is added to `ContextItem`, §1.12 is not declared inapplicable, and no workaround is defined. D1–D4, §19.2.6 (`SOURCE-GAP-EXECPLAN-44`), the general applicability question for §18.20 and every other open question are unchanged. Version bumped to 1.1.17.

**v1.1.15 → v1.1.16 (2026-10-26, human decisions D1–D4, EAIOC P1 minimum execution-plan amendment; documentation/governance-recording only; no implementation; no `EXE-P1.*` unit executed; P0 execution state and all historical P0 evidence unchanged):** Following the committed, reviewed P1 planning runbook (`docs/execution-plan-p1-steps.md`, commit `4ae65fe`, a proposed and non-operative document) and a read-only P1 implementation-readiness analysis, the operator selected four narrow decisions and directed one plan amendment. This pass adds §19.2, which defines exactly two execution units, `EXE-P1.1.A` and `EXE-P1.1.B` (the Context-Engine typed foundation), and registers one new gap. Nothing else is atomized.
- **D1:** narrow atomization of only `EXE-P1.1.A` and `EXE-P1.1.B`, a deliberate and limited exception to §19's general benchmark-substrate prerequisite. It does not establish that the benchmark substrate exists, authorize an optimization, establish P1 readiness, or atomize any other P1 unit.
- **D2:** strict per-unit manual execution through the main session, with the existing specialist agents as read-only reviewers. No P1-capable orchestrator is built or assumed.
- **D3:** `AHD-X-2` (how root `CLAUDE.md` rule 6's "security-classified content" maps onto `ContextItem` fields) is classified non-blocking for `EXE-P1.1.A` and `EXE-P1.1.B` only, on the condition recorded in §19.2.6, and stays open and blocking for every later unit whose behavior depends on it. Registered as `SOURCE-GAP-EXECPLAN-44` (§38).
- **D4:** strict per-unit human approval, and the established P0 ten-line AI Verification Report (§18.12.3) with the P1 unit identifier substituted; no security requirement is weakened and the P0 reporting procedure is unchanged.

The general applicability of §18.20 to any other P1 unit, the adoption of Group Gates, and every other `GE-1` question recorded in the non-operative runbook remain unresolved by this pass, as do the open questions listed in §19.2.2. No P0 unit, Gate approval, commit, test, or historical evidence record is reopened or rewritten by this amendment. No `interfaces.md`, `architecture.md`, `conventions.md`, `optimization-catalog.md`, ADR, agent, skill, `CLAUDE.md` or code file is modified, and `docs/execution-plan-p1-steps.md` is not amended. Version bumped to 1.1.16.

**v1.1.14 → v1.1.15 (2026-10-08, human decisions HDR-5 to HDR-13, EAIOC P1 Human Decision Package; documentation/governance-recording only; no implementation; no `EXE-P1.*` unit created or executed; P0 execution state and all historical P0 evidence unchanged):** Following the read-only P1 Architecture Reconciliation and P1 Source/Contract Decision Reconciliation (both VERDICT B), the operator provided explicit human decisions for all nine items in the resulting P1 Human Decision Package, authorizing only documentation/governance recording — no Java, no test, no P1 capability, no `EXE-P1.*` unit, no ADR. Recorded in new §19.1 and three new `§38` gap rows (`SOURCE-GAP-EXECPLAN-41`/`-42`/`-43`), plus confirming status notes against the four already-open gaps these decisions directly confirm (`-37`/`-38`/`-39`/`-40`):
- **HDR-5 (T1.2 Intent Classifier, Option B):** affected items (`TECH-002`/`003`/`017`/`018`) may consume a pre-resolved intent value as explicit input this wave; no real intent-classification mechanism is built; the formal T1.2 `interfaces.md` contract is deferred. Registers `SOURCE-GAP-EXECPLAN-41`.
- **HDR-6 (T1.3 Entity Extraction, Option B):** same disposition for entity information, affecting `TECH-002`/`003` only. Registers `SOURCE-GAP-EXECPLAN-42`.
- **HDR-7 (`SecurityContext`/`AuthorizationContext`, Option B with a mandatory security condition):** affected items (`TECH-009`/`011`) may accept explicit pre-established authorization/security evidence from the caller instead of the full, undefined context models, subject to a mandatory condition recorded verbatim in §19.1: evidence must be explicit; absence is never treated as authorized; invalid/unavailable/ambiguous evidence fails closed; narrowing must never turn an authorization check into a no-op; tenant isolation is preserved; no caller-supplied boolean is trustworthy merely for existing. Registers `SOURCE-GAP-EXECPLAN-43`.
- **HDR-8 (`TaskContext`/`ToolBudget`/`ToolCachePolicy`/`ToolResultFilterPolicy`, Option B):** confirmed non-blocking for the current P1 wave; no contract created; not classified as a prerequisite unless an actual current item's own authoritative prerequisite requires it; carried forward for a future wave. No new gap ID — nothing is currently blocked.
- **HDR-9 (`TECH-017`/`018`, Option B):** continues the P0 narrowing pattern (whole-response control, pre-resolved schema) into P1; confirms `SOURCE-GAP-EXECPLAN-37`/`-38` remain open, unresolved by this decision.
- **HDR-10 (semantic-boundary truncation, Option B):** `EC-050`/`EC-051` remain explicitly open, deferred to a future dedicated design/contract decision; no algorithm invented; no ADR created. Confirms `SOURCE-GAP-EXECPLAN-39` remains open.
- **HDR-11 (`RegressionReport`, Option B):** confirms `SOURCE-GAP-EVAL-01` (`eval.md`'s own series, not this document's) remains non-blocking for P1 build/Shadow/A-B stages; the `EL-002`/`EL-004` structured regression path is not represented as complete.
- **HDR-12 (Composition Root, Option C — hybrid):** the P0 stub-test precedent remains sufficient where a technique's contract is a transform/function over already-produced typed inputs; where a technique's authoritative composition/ordering semantics require live, mutating, cross-stage state (confirmed for `TECH-003`/`TECH-020`), the future P1 plan must require stronger composition evidence and must not claim genuine integration from a trivial stub alone. No composition root is built now. `SOURCE-GAP-EXECPLAN-40` is preserved, not resolved.
- **HDR-13 (DA-module grouping, Option B):** genuine DA specializations are grouped under their parent `TECH`/`AR`/`AL` item rather than automatically creating a separate unit for each; grouping is not automatic — each DA module's actual source relationship must be verified individually before grouping; the "P1-equivalent" label (`implementation-plan.md` §14) is confirmed not source-defined tier authority (it narrows, but does not close, `SOURCE-GAP-OPTCAT-01`).

No P0 unit, Gate approval, commit, test, or historical evidence record is reopened or rewritten by this correction. No `interfaces.md`, `architecture.md`, `optimization-catalog.md`, or ADR document is modified — every decision above explicitly defers its own contract/implementation work. `docs/execution-plan-p1-steps.md` is not created. Version bumped to 1.1.15.

**v1.1.13 → v1.1.14 (2026-10-08, human decisions HDR-1 to HDR-4, EAIOC P0→P1 Architecture Readiness Review; documentation/ADR-only correction; no implementation; no `EXE-P1.*` unit created or executed; execution model unchanged; P0 execution state and all historical P0 evidence unchanged):** Following the read-only P0→P1 Architecture Readiness Review (which re-verified P0 CLOSED and surfaced four items requiring human decision, HDR-1 to HDR-4), the operator provided explicit human decisions for all four, authorizing only a documentation/ADR reconciliation pass — no Java, no test, no P1 capability, no `EXE-P1.*` unit. This correction records those four decisions:
- **HDR-1 (EC-060 vs. root rule 2):** Decision — policy-fetch/authorization-establishment failure is fail-closed; a permissive default must never be returned; tenant isolation (never another tenant's policy) is preserved. `docs/edge-cases.md` `EC-060` corrected at source (v1.2.0 → v1.2.1) to remove the "permissive" wording, replacing it with fail-closed/most-conservative language consistent with root rule 2. `CONTRA-EXECPLAN-02` (§38 below) is now RESOLVED AT SOURCE, corpus-wide — superseding its prior Capability-4-only local resolution (`HD-CG-P0.4-01`, which remains historically accurate for what it covered at the time).
- **HDR-2 (`SecurityClassification` and output truncation):** Decision — `SecurityClassification` creates no blanket exemption from output-token limits; restricted/confidential content remains subject to output controls; the future `TECH-017`/`TECH-018` P1 design must explicitly define how classification affects safe semantic/boundary-aware truncation. No implementation now. Recorded as a scope clarification within the existing `SOURCE-GAP-EXECPLAN-39` (§38 below); no new gap ID created, per the decision's own instruction.
- **HDR-3 (`FallbackAction` dual definition):** Decision — resolve via ADR before any implementation depends on `OptimizationPlan.fallback_strategy`/`FallbackAction` semantics; select one canonical form; mark the duplicate deprecated; invent no new semantics. `docs/adr/0007-fallback-action-canonical-definition.md` created (Status `ACCEPTED` — a documentation disambiguation between two already-fully-specified definitions, not an infrastructure/technology selection requiring benchmark evidence like `ADR-0001`–`0006`); selects `interfaces.md` §22.1's `FallbackAction` as canonical, deprecates §17's duplicate in place. `docs/adr/0000-index.md` updated to register it as a later, separate, additive seventh ADR (not a correction of the original six-candidate generation pass, which is preserved as historical fact). `CORE-GAP-04` (previously local to `control_plane/core/CoreFoundation.md` §6, anticipated there as "a candidate for the plan's §38 register in a future, user-directed correction pass") is now promoted into this register and marked RESOLVED (§38 below). `OptimizationPlan.fallback_strategy`/`OptimizationStage.fallback_on_failure` remain deferred in P0 for the separate, still-open reason `CORE-GAP-03` — this correction does not realize either field.
- **HDR-4 (Composition Root):** Decision — the absence of a production composition root (no `@SpringBootApplication`/`main()` anywhere in `control_plane/src/main`; all six P0 capabilities are independently callable but wired together only in test code) is NOT a retroactive P0 defect — every P0 capability's own Sub-phase C was consistently, honestly disclosed as "test-tree-only, no main-code change" and approved unopposed at all six Capability Gates. It is recorded as a **P1 architecture prerequisite**: any P1 technique assuming a live, running request path to instrument needs this built first. Registered as new `SOURCE-GAP-EXECPLAN-40` (§38 below). Not implemented now.

No P0 unit, capability, Gate approval, commit, test, or historical evidence record is reopened, rewritten, or reclassified by this correction. `docs/execution-plan-p0-steps.md` is not amended by this pass (none of its recorded P0 path-state entries are affected by a documentation-only, post-Gate-6 correction). Capability 7 does not exist; nothing here authorizes or creates one. No `EXE-P1.*` unit exists after this correction, exactly as before it. Version bumped to 1.1.14.

**v1.1.12 → v1.1.13 (2026-10-08, `EXE-P0.6.E` Architect pre-flight finding; patch-level documentation revision; execution model unchanged):** the Architect pre-flight for `EXE-P0.6.E` found an internal wording inconsistency in this row: the Deliverable/Tests/Definition-of-Done cells all use a qualified formulation ("without an explicit, auditable rule" / "never silently" / "drops... silently"), but the Failure-Path Test cell's own wording ("does not drop a security-classified segment") omits the qualifier. Resolved by the weight of the other three cells, `edge-cases.md` `EC-050`'s own Expected Behavior text, and `architecture.md` §12.4's own text permitting marked truncation — not by silent assumption. Also found and corrected: the row's "Edge Cases: None" cell was stale against the live `edge-cases.md` — `EC-050` (Output Schema Truncates Required Information) and `EC-051` (Output Length Control Cuts Code Mid-Statement) are both HIGH-severity and directly on point, mirroring the same class of row-citation staleness `CLAUDE.md` already warns about (e.g. `EXE-P0.1.G`'s corrected "NO DEDICATED SCENARIO" row). §18.9 E row updated with a scope note and the corrected Edge Cases cell. Version bumped to 1.1.13.

**v1.1.11 → v1.1.12 (2026-10-08, human decisions HD-CG-P0.6-06a/b/d; patch-level documentation revision; execution model unchanged):** `EXE-P0.6.D`'s Architect pre-flight found a genuine design fork, not merely under-elaboration: `OutputController.enforce()`'s already-committed signature (Sub-phase B, `ae92e97`) carries no `tenant_id`/`request_id`, but `conventions.md` §17.2 requires every log entry to carry both unconditionally. Two resolutions exist with different costs — reopening the already-committed B/C test files, or an additive overload leaving the legacy 3-arg path permanently unlogged — and the pre-flight returned `BLOCKED` pending a human choice, mirroring Capability 5's `HD-CG-P0.5-0N` pattern. Three human decisions resolve this: **HD-CG-P0.6-06a** — `enforce()`'s signature is changed (not an additive overload); `OutputControllerTest` and `OutputControllerIntegrationTest`'s call sites are updated accordingly, rather than accepting a permanently-unlogged legacy path. **HD-CG-P0.6-06b** — the new identity parameters are plain `String requestId, String tenantId`, matching `PolicyBudgetEnforcer.enforceRequestBudget`'s precedent, not a wrapper object. **HD-CG-P0.6-06d** — two distinct event types (`OUTPUT_VALIDATED` / `OUTPUT_TRUNCATED`) are used for the two distinguishable outcomes, matching `PolicyBudgetEnforcer`'s per-outcome-naming precedent, not one event type with a variable field. §18.9 D row updated with a scope note. Version bumped to 1.1.12.

**v1.1.10 → v1.1.11 (2026-10-08, `EXE-P0.6.B` Reviewer finding; patch-level documentation revision; execution model unchanged):** the Code Reviewer for `EXE-P0.6.B` found two HIGH findings in the implementation (not the plan) and one MEDIUM/one LOW: (1) `OutputController`'s length enforcement mis-handled a `maxOutputTokens` of zero or negative — `interfaces.md` §2.2 declares no minimum/positivity constraint on `BudgetConstraints.maxOutputTokens`, so this is a legitimately representable input; fixed before commit to truncate to empty content, marked truncated, rather than silently reporting false compliance. (2) The `EXE-P0.6.A` design note's own forward flag (§7 item 7) that `EC-050`/`EC-051` must be read directly by whichever sub-phase first implements truncation behavior was not discharged with an explicit, ID-cited disposition in the B implementation; fixed before commit by citing both IDs explicitly in `ValidatedOutput`'s Javadoc and registering the gap below as `SOURCE-GAP-EXECPLAN-39`. (3) `ValidatedOutput` does not carry `CandidateOutput.fields()` forward after validation — disclosed as an open item for Sub-phase C, not resolved here. (4) `OutputController` lacked the "Concurrency: NOT VERIFIED" disclosure `JTokkitTokenCounter` (Capability 3) carries for the identical shared-static-`Encoding`-instance mechanism — added for consistency. None of these findings reopen or contradict `HD-CG-P0.6-01` to `-05`; all are implementation-level corrections/disclosures within the already-decided scope. Version bumped to 1.1.11.

**v1.1.9 → v1.1.10 (2026-10-08, human decisions HD-CG-P0.6-01 to -05; patch-level documentation revision; execution model unchanged):** `EXE-P0.6.B`'s Architect pre-flight found the row's own deliverable text ("Schema validation + length enforcement on a response") genuinely undetermined by the frozen sources — no `interfaces.md`/`core/schemas/` type represents "a response" for this capability to operate on, and `architecture.md` §12.3's entire purpose (intent-keyed output-structure selection) has no realizable basis since `ControlPlaneRequest` carries no intent-classification field (only the unrelated `requestType` execution-environment enum) — and returned `BLOCKED` pending human decisions, mirroring Capability 5's `HD-CG-P0.5-01`-to-`04` pattern. Five human decisions resolve this: **HD-CG-P0.6-01** — B operates on a minimal, locally-scoped output-controls type (not `interfaces.md` §7.2's `LLMInvocationResult`, a provider-adapter-boundary type this capability does not adopt). **HD-CG-P0.6-02** — B accepts an already-resolved output-structure/schema choice as an input parameter; it never performs §12.3's intent-based selection itself, which is deferred and registered as `SOURCE-GAP-EXECPLAN-37`. **HD-CG-P0.6-03** — length enforcement is narrowed to whole-response truncation against the existing `BudgetConstraints.maxOutputTokens` field (a real, already-implemented request-level budget), not §12.4's field-level per-named-field budgets, for which no numeric values or field names exist anywhere in the corpus; the field-level granularity gap is registered as `SOURCE-GAP-EXECPLAN-38`. **HD-CG-P0.6-04** — a schema-fail/malformed-response result raises a new unit-local exception, never a new `core.errors.ControlPlaneError` code (mirrors the Sanitizer/Baseline-Harness precedent, `NoBaselineMeasurementException`). **HD-CG-P0.6-05** — the schema parameter accepted per HD-CG-P0.6-02 takes the smallest workable representation (a required-field-name + type-check list), explicitly disclosed as not a full JSON Schema validator (`JSONSchema` is referenced but never elaborated anywhere in `interfaces.md`). §18.9 B row updated with a scope note. Version bumped to 1.1.10.

**v1.1.8 → v1.1.9 (2026-10-07, human decisions HD-CG-P0.5-01 to -04; patch-level documentation revision; execution model unchanged):** `EXE-P0.5.B`'s Architect pre-flight found the row's own deliverable text ("policy-bounded context," "final prompt," "assembly ledger") genuinely undetermined by the frozen sources — not merely under-elaborated, per the pre-flight's own `BLOCKED` verdict — and returned `BLOCKED` pending human decisions, mirroring Capability 4's `HD-CG-P0.4-01`/`-02` pattern. Four human decisions resolve this: **HD-CG-P0.5-01** — B produces a minimal, locally-scoped `AssembledPrompt` type (three §12.2 regions + final token count); the undefined "assembly ledger" responsibility is deferred and registered as `SOURCE-GAP-EXECPLAN-36`. **HD-CG-P0.5-02** — B accepts an already-computed `BudgetEnforcementResult` as a parameter, never calling `PolicyBudgetEnforcer` itself (mirrors `HD-CG-P0.4-02`). **HD-CG-P0.5-03** — a non-compliant `BudgetEnforcementResult` is not enforced by this unit (that gate already exists at Capability 4); B's own failure-path text is narrowed from "Sanitizer or Context Policy" to Sanitizer-input failure only. **HD-CG-P0.5-04** — "include only approved context"/"policy-bounded context" is vacuously satisfied at P0 scope, since no retrieval/memory layer exists anywhere in P0 (`CORE-GAP-01`); the SEMI-STABLE REGION is always empty. §18.8 B row updated with a scope note and the narrowed failure-path text. Version bumped to 1.1.9.

**v1.1.7 → v1.1.8 (2026-10-07, `EXE-P0.5.A` Architect pre-flight finding; patch-level documentation revision; execution model unchanged):** §8's repository-structure ASCII diagram drew `prompt_assembler/` as a child of `policy/` ("nested here per §9's rationale"), directly contradicting §9's own table and the §18.8 Capability 5 row (both say top-level placement) and the realized `control_plane/` directory tree (`prompt_assembler/` is a top-level sibling of `policy/`, confirmed directly). §8's diagram corrected to match §9/§18.8/the realized tree; no table, row, or realized placement changed — only the stale diagram. Found and disclosed by the `EXE-P0.5.A` Architect pre-flight (not silently resolved by the design note itself). Version bumped to 1.1.8.

**v1.1.6 → v1.1.7 (2026-10-07, `EXE-P0.4.E`–`H` closure; patch-level documentation revision; execution model unchanged):** `EXE-P0.4.E` executed (`d728a08`, test-tree-only — `enforceRequestBudget`'s own signature accepts no optimization-signal parameter, confirmed behaviorally and by reflection; Architect pre-flight APPROVED WITH CONDITIONS, Reviewer PASS after one MEDIUM/two LOW follow-up fixes, Verifier CONFORMANT WITH DOCUMENTED GAPS). `EXE-P0.4.F` and `EXE-P0.4.G` re-verified `NOT APPLICABLE`/`NO DEDICATED SCENARIO` against the live `quality-gates.md` and `scenario-matrix.md` (no `QG-NNN` dimension or `SCN-*` entry targets Context Policy's budget-enforcement scope; the `SCN-POL-*` and `PolicyEnforcer`-citing scenarios found target either unrealized INTF-036 methods — `check_tool_allowed`, `enforce` with compression/routing — or the unrelated Dynamic Policy Evaluation (DPE) component, not this capability) — no commit, matching the Capability 3 F/G precedent. `EXE-P0.4.H`'s row corrected: Sub-phase E is now executed and the disposition (satisfied by B's own test, unaffected by E, which characterizes a different invariant) is confirmed unchanged — no commit, verification only. Full suite 145/145. All of Capability 4's A–H sub-phases are now complete; the Capability 4 Gate is not yet verified or approved. Version bumped to 1.1.7.

**v1.1.5 → v1.1.6 (2026-10-07, `EXE-P0.4.D`, Architect/Reviewer/Verifier convergent finding; patch-level documentation revision; execution model unchanged):** `SOURCE-GAP-EXECPLAN-35` registered — `interfaces.md` §23.2's Standard Event Types table already defines `POLICY_VIOLATION` (source `POLICY-ENFORCER`; payload `policy_id`, `rule_id`, `severity`), with a durability requirement at §23.3/`conventions.md` §17.4. `EXE-P0.4.D`'s `PolicyBudgetEnforcer` log line reuses that exact event name/shape (an accurate citation, not an invention) but does not satisfy the durability requirement — the same pre-existing `SOURCE-GAP-EXECPLAN-01` disposition every P0 capability's log-only interim sink carries, narrowed here to this one named event type. An in-progress Javadoc draft of this unit had incorrectly claimed `POLICY_VIOLATION` was "local to this unit" and cited the wrong `architecture.md` sections as checked; corrected before commit, along with the log line's `component_id` (`CONTEXT-POLICY`, not the execution-plan-numbered `P0.4-CONTEXT-POLICY`, following the `ACCOUNTING-LEDGER`/`EVALUATION-BASELINE` precedent for a capability with no dedicated architecture component). Version bumped to 1.1.6.

**v1.1.5 correction (2026-10-07, HD-CG-P0.4-03, same pass, no version bump):** Reviewer flagged `SOURCE-GAP-EXECPLAN-34` (`PolicyViolation.policyId` made nullable) as HIGH — a required-field contract deviation made unilaterally, not through the gated decision process this unit otherwise used. Human decision HD-CG-P0.4-03: redesign, not accept. `PolicyBudgetEnforcer`'s missing-policy path no longer constructs a `PolicyViolation`; it returns `compliant = false` with an empty `violations` list — the already-existing `BudgetEnforcementResult` shape, inventing nothing new. `PolicyViolation.policyId` is required again, exactly matching `interfaces.md` §20.2. `SOURCE-GAP-EXECPLAN-34` is RESOLVED by this redesign, not left open.
**v1.1.5 correction (2026-10-07, EXE-P0.4.B Verifier finding, same pass, no version bump):** `SOURCE-GAP-EXECPLAN-34` registered — `PolicyViolation.policyId` is nullable, a disclosed deviation from `interfaces.md` §20.2's plain `string`. §18.7 H row's "Tests: Same as E's test" cell corrected — the behavior is actually satisfied by B's own test, since Sub-phase E has not been executed.
**v1.1.4 → v1.1.5 (2026-10-07, EXE-P0.4.B implementation registration; patch-level; execution model unchanged):** `SOURCE-GAP-EXECPLAN-33` registered — `interfaces.md` §20.1's `per_workflow_overrides`/`per_intent_overrides` reference a `PolicyOverride` type defined nowhere in the corpus (verified by exhaustive grep). `control_plane.policy.context_policy.OptimizationPolicy` omits both fields, mirroring `core.schemas.OptimizationPlan`'s own `CORE-GAP-03`/`-04` disclosure pattern; registered by the implementing unit itself, the same way `REM-P0.1.A-01` registered `CORE-GAP-03`/`-04`, not as a prior separate human decision. Non-blocking: `EXE-P0.4.B`'s narrowed scope (HD-CG-P0.4-02) never reads either field. Version bumped to 1.1.5.
**v1.1.3 → v1.1.4 (2026-10-07, human decisions HD-CG-P0.4-01/-02; patch-level documentation revision; execution model and capability hierarchy unchanged):** Capability 4 (`EXE-P0.4.B`) pre-flight found two real blockers, resolved by human decision rather than invented: (a) `CONTRA-EXECPLAN-02` — frozen `edge-cases.md` EC-060 says a policy fetch failure defaults permissively; this capability's own B/H rows say conservative/fail-closed; HD-CG-P0.4-01 resolves this as conservative/fail-closed, consistent with root `CLAUDE.md` rule 2; EC-060 is NOT modified and is recorded as an accepted documented exception for Capability 4 only. (b) `SOURCE-GAP-EXECPLAN-32` — no source defines a policy storage/retrieval contract; HD-CG-P0.4-02 narrows `EXE-P0.4.B`'s scope to accept an already-resolved `OptimizationPolicy` as a parameter, with persistence/retrieval deferred. Version bumped to 1.1.4 because this document changed authoritatively after 1.1.3.
**v1.1.2 → v1.1.3 (2026-10-07, human decisions; patch-level documentation revision; the execution model and capability hierarchy are unchanged):** (a) `SOURCE-GAP-EXECPLAN-31` registered — the frozen `interfaces.md` §44.4 wording that EC-114 continuation logs failed optional-stage handling, versus the human-approved P0 T1.1 behaviour where a token-counter failure produces no SanitizerOutput and no T1.1 log; pipeline-level logging belongs to the future composition/EC-114 layer; DOCUMENTED NON-BLOCKING P0 GAP; `interfaces.md` §44.4 is NOT modified. (b) D-specific historical exception recorded (see the next line). (c) Version bumped to 1.1.3 because this document changed authoritatively after 1.1.2.
**D-specific historical exception (recorded v1.1.3, 2026-10-07; human-authorized):** `EXE-P0.3.D` has two commits: implementation `994b6f6` (`P0-3.D: Sanitizer — Observability`) and governance/documentation reconciliation follow-up `baccd17`, which was explicitly human-authorized after post-commit governance findings required reconciliation. `994b6f6` is not rewritten or amended; `baccd17` contains no D implementation changes; no further D implementation commit is created. This is a D-only documented exception. It does NOT establish a general permission for multiple implementation commits per execution unit: the one-changing-unit / one-implementation-commit rule remains in force for every other unit and for any future D change.

**Relationship to the documentation chain:** Not part of the originally-planned chain (2 authoritative sources + 5 baseline documents + 12 generated documents + ADR set + Implementation Readiness Gate). It is a downstream implementation-planning artifact consuming that completed chain — it does not replace `architecture.md`, `implementation-plan.md`, `requirements-traceability.md`, any ADR, `security.md`, `observability.md`, or any other approved authoritative source, and it does not modify any of them.

**Documents read in full or by targeted section for this generation:** root `CLAUDE.md`; `docs/implementation-plan.md` (full); `docs/implementation-readiness-gate.md` (full); `docs/requirements-traceability.md` (full); `docs/adr/0000-index.md` and `0001`–`0006` (full); `docs/conventions.md` §2.1/§2.2/§3.1/§3.2, §13, §16.2, §24, §25; `docs/security.md` (full); `docs/observability.md` (full); `docs/quality-gates.md` (full); `docs/eval.md` (full); `docs/SCALING.md` (full); `docs/provider-matrix.md` §1 (Provider Accessibility Model), §9.1 (FTR); `docs/cache-strategy.md` (key-construction templates, §1–2); `docs/architecture.md` §5, §11.1, §12.2–12.4, §27, §32, §36, §46, §47 (targeted sections, cross-referenced from the documents above); `docs/scratch/EAIOC_Tech_Stack_Brainstorming_Conversation.txt` (full — the technology-baseline source this document validates).

**Path corrections applied against the generation prompt's own file list (repository reorganized earlier in this session, after the prompt was originally drafted):** the ADR index is at `docs/adr/0000-index.md`, not `docs/adr/ADR-0000-index.md`; the tech-stack brainstorming transcript is at `docs/scratch/EAIOC_Tech_Stack_Brainstorming_Conversation.txt`, not at the repository root.

**Scope boundary reminder:** This document owns build-sequencing execution detail (atomic `EXE-P0.<n>.<letter>` units), technology-baseline validation, repository/module structure, request-critical-core classification, and release/deployment sequencing. It does not redefine `architecture.md`'s component contracts, `interfaces.md`'s schemas, `conventions.md`'s package layout (consumed as-is), any `TECH-NNN`/`DA-NNN`/`GSP-NNN`/`QG-NNN`/`SC-NNN` catalog entry, any ADR's decision content, or `implementation-plan.md`'s own P0–P5 sequencing logic (consumed, elaborated into atomic units for P0 only) — every one of those is cited, none is restated as if newly defined here.

---

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | `EAIOC-EXECPLAN-001` |
| Title | Enterprise Agent & LLM Inference Optimization Control Plane — Execution Plan |
| Level | LEVEL 0 — RESEARCH / PRE-IMPLEMENTATION |
| Status | Mode A (planning) output. Mode B had not begun when this document was first generated; as of v1.0.4 it has begun under the gated protocol (§18.11) — Capability 1 A–E/G/H committed (F `NOT APPLICABLE`, no commit), `EXE-P0.2.A` committed, `EXE-P0.2.B` stopped on an unmet precondition (§18.13–§18.15). **As of v1.0.6:** `REM-P0.1.A-01`/`-02` done and approved (`c05e3e7`, `93c1ba3`, `5e12148`); `EXE-P0.1.F` acknowledged as N/A; Capability Gate P0.1 **BLOCKED** on `CONTRA-EXECPLAN-01` (AC-005 / `INTF-047`), pending `REM-P0.1.B-01`/`-02` (§18.14.4, §18.18). **As of v1.0.8:** `REM-P0.1.B-02` done and approved (`c378dc9`); `EXE-P0.1.G`/`H` approved; Capability Gate P0.1 **APPROVED** (2026-09-23) — Capability 1 closed; `EXE-P0.2.B` **BLOCKED** on `SOURCE-GAP-EXECPLAN-07`/`SOURCE-GAP-EXECPLAN-08` (§18.14.6). **As of v1.0.9:** status unchanged; Execution Assistance Layer added (§18.19). **As of v1.0.10:** remediation unit `REM-P0.2.B-01` registered, not started (§18.14.7); `SOURCE-GAP-EXECPLAN-07`/`-08` open; `EXE-P0.2.B` **BLOCKED**. **As of v1.0.11:** `REM-P0.2.B-01` executed (`e4cf1f5`), AI-verified and human-approved (2026-09-24); its decisions are promoted (DB-3, §18.14.8); `SOURCE-GAP-EXECPLAN-07`/`-08` resolved at source, `-09` narrowed (§38 status updates); `REM-P0.2.B-02` and `REM-P0.2.B-03` registered, not executed; `EXE-P0.2.B` not yet executable (requires `REM-P0.2.B-02`). **As of v1.0.12:** `REM-P0.2.B-02` executed (`bf74ac3`), AI-verified (`PASS`) and human-approved (2026-09-27); `EXE-P0.2.B`'s named precondition is cleared. **As of v1.0.13:** `EXE-P0.2.B` executed (`a2d022f`), AI-verified (`PASS`) and human-approved (2026-09-27), 92/92 tests; `EXE-P0.2.C` and Capability Gate P0.2 **NOT AUTHORIZED**. **As of v1.1.0:** new §18.20 "Continuous Phase-Driven Execution Model" adopted — a **structural execution-authorization amendment**, not a state refresh (see Correction History above); effective prospectively from `EXE-P0.2.C` onward; `EXE-P0.2.A`/`EXE-P0.2.B` remain historical under the prior per-unit model. No unit executed, verified, or approved by this amendment itself; `EXE-P0.2.C` remains **NOT EXECUTED**. **As of v1.1.1:** HD-CE-17/18/19 implemented — the new `### AI VERIFIED — CONTINUING (NOT APPLICABLE)` footer/state (§18.12.4), corrected §18.15 completion-guard semantics, and the three v1.1.0 drafting omissions (§18.11.8, §18.12.5, §18.12.6) fixed — a **further structural governance correction, not a new decision round, not implementation, and not a state-changing execution**. `EXE-P0.2.C` remains **NOT EXECUTED, NOT AUTHORIZED**; the orchestrator, governance skill, `CLAUDE.md`, and runbook remain unmodified, so continuous execution (including its now-corrected N/A/completion-guard semantics) is still not yet operative in practice. *(2026-12-08: historical wording. See the header and "Position at v1.1.47", §18.18.)* |
| Version | 1.1.52 — see the header, "Status records" and "Position at v1.1.47" (§18.18) and the terminal line. *(Previous cells: 1.1.51, 1.1.50, 1.1.49, 1.1.48, 1.1.47 and 1.1.46; the 1.1.48 cell also pointed to §18.14.10.)* |
| Owning artifact class | Downstream implementation-planning document, outside the original chain, alongside the ADR set and the Implementation Readiness Gate |
| File-scope this generation | Only `docs/execution-plan.md` created. No upstream, sibling, or ADR document modified. Verified via `git status --short`/`git diff --stat` (§52). |

*(2026-12-08) Former Version cell, retained verbatim as history:* 1.1.26 — `REM-P0.6.C-01` executed (`158609a`), AI-verified and human-approved 2026-11-27; composition root exists, deterministic test adapter only, no real provider; `SOURCE-GAP-EXECPLAN-40` not closed; `REM-P0.6.C-02` (E1) registered, not executed, not execution-authorized; `REM-P0.4.B-01` (v1.1.22), `REM-P0.1.B-03` (v1.1.23), `REM-P0.5.C-01` (v1.1.24), `REM-P0.1.B-04` (v1.1.25) human-approved; Requests A and B open; `ADR-0005` PROPOSED; no unit execution-authorized; parent `158609a` (patch-level governance/documentation revision, 2026-11-27 — see Correction History above; the header Version line is authoritative)

## 2. Purpose

Answer, with evidence traced to the authoritative corpus rather than invented: **given that `docs/implementation-readiness-gate.md` found P0 startable (7 of 8 items unconditionally `READY`, Observability `READY WITH CONDITION`), what is the concrete, atomic, one-controlled-step-at-a-time execution sequence for actually building the six unconditionally-clear P0 capabilities — and does the brainstormed technology baseline actually fit that work without conflicting with the frozen architecture?** This document is the operational bridge between `implementation-plan.md`'s sequencing logic (which capability before which, and why) and an actual Claude Code session executing one `EXE-P0.<n>.<letter>` unit at a time under explicit human approval gates (Mode B, this document's companion execution mode, triggered separately by the user).

## 3. Scope

**In scope:** the six P0 Foundation capabilities `docs/implementation-readiness-gate.md` §10–§11 found unconditionally ready — Token Accounting and Cost Ledger, Baseline Benchmark Harness + Quality Evaluation, Sanitizer, Context Policy, Prompt Assembler, Output Controls — decomposed into atomic execution units; technology-baseline validation against the frozen architecture; repository/module structure; the first proving-lab measurement slice (Path A baseline vs. Path B EAIOC).

**Out of scope:** implementing Observability (the 8th P0 item — `READY WITH CONDITION`, blocked on a one-line interim-telemetry-path decision this document does not make, per `SOURCE-GAP-IRG-02`); accepting any ADR; selecting a final technology where an ADR remains open (ADR-0001/0002/0003/0004/0005/0006 all stay `PROPOSED`); writing production code beyond what Mode B's gated execution actually produces; declaring any capability production-ready, benchmark-validated, or enterprise-scale-ready.

## 4. Source Hierarchy

Per the generation prompt's §1, applied throughout this document, highest authority first:

1. Approved/frozen EAIOC product and engineering documents (`problemstatement.txt`, Engineering Spec, `architecture.md`, `interfaces.md`, `conventions.md`, `edge-cases.md`, `scenario-matrix.md`)
2. `requirements-traceability.md`
3. The ADR corpus (all six `PROPOSED` *at generation, 2026-09-23; as of 2026-12-09 `ADR-0001`–`ADR-0006` remain `PROPOSED` and `ADR-0007`, added 2026-10-08, is `ACCEPTED` — see `docs/adr/0000-index.md`*)
4. `implementation-readiness-gate.md`
5. `implementation-plan.md`
6. Current repository structure (at generation time: documentation only — no `control_plane/` tree exists yet; this document is the first artifact to propose one)
7. `docs/scratch/EAIOC_Tech_Stack_Brainstorming_Conversation.txt` (proposed technology baseline — validated in §6, never treated as equal-or-higher authority than items 1–5)
8. General engineering knowledge, used only where the authoritative corpus is silent (e.g., which specific test-runner idiom Java/Spring Boot conventionally uses)

*(2026-12-08) 'Approved/frozen' above is the generation prompt's wording. The approval status of these documents is Master Plan decision D-07, open. Precedence is unchanged.*

No conflict was found between the technology baseline (item 7) and any higher-authority source (§6). Where the baseline proposes something the architecture does not require yet (e.g., Kafka, Kubernetes, a UI), this document classifies it as deferred rather than treating the brainstorm as authorizing early adoption.

## 5. Product Baseline

Restated, not redefined, from root `CLAUDE.md` and `architecture.md` §1: EAIOC is an **AI execution control plane** — a policy-driven optimization/governance layer between AI applications/agents and LLM providers, whose job is to decide the cheapest **safe** way to satisfy every request, including deciding no LLM call is needed at all. It is explicitly **not** a chatbot, replacement agent, prompt-compression utility, general-purpose IDE, model-training system, model-runtime infrastructure platform, provider, or replacement agent orchestrator (`architecture.md` §47.13, H20 — restated, not reopened). Four first-class execution environments (generic LLM apps, autonomous/tool-using agents, developer/coding agents, multi-agent systems) share one optimization core — no per-surface optimizer is ever built. The central objective, unchanged: `MINIMIZE Total Safe Inference Cost SUBJECT TO Quality, Correctness, Security, Reliability, Latency, Freshness, Compliance, Task completion`.

## 6. Technology Baseline (Validation)

The brainstormed baseline (`docs/scratch/EAIOC_Tech_Stack_Brainstorming_Conversation.txt`, §21 "Final technology stack") was checked line-by-line against `architecture.md`'s component contracts, `conventions.md`'s package layout, and every open ADR. **Finding: no conflict was found between the proposed baseline and the frozen architecture** — the architecture is deliberately language/framework-neutral (root `CLAUDE.md`: "do not assume a language or framework... none is specified in these docs"), so a language/runtime choice cannot contradict it; it can only fail to satisfy a structural rule (provider neutrality, package-layout compatibility, fail-open/fail-closed discipline), and none of the choices below does.

Per the generation prompt's own required classification (§5 of that prompt):

| # | Technology | Classification | Rationale |
|---|---|---|---|
| 1 | Java 25 / Spring Boot 4.1.x / Maven — request-critical core | **A — P0 selected baseline** | No upstream document names a language; nothing in `architecture.md`/`conventions.md` conflicts with it; the brainstorm's own final diagram places exactly the six in-scope P0 capabilities (Token Accounting, Policy, Prompt Assembly, Output Controls, plus implicitly Sanitizer and Context Policy) inside this core. Not an ADR candidate — no ADR among the six covers language selection; this is a new, explicit decision this document records (§39) rather than silently assuming. |
| 2 | PostgreSQL 18.x + pgvector — durable store | **B/E — Enterprise target, gated by ADR-0001/0002** | Both PROPOSED, neither `ACCEPTED`. IRG §9 confirms ADR-0002 is moot for P0 (no P0 item depends on it); none of the six in-scope capabilities requires a durable multi-process store to reach their own Capability Gate. P0 build uses an in-memory/embedded reference store, mirroring ADR-0001's own stated interim-path pattern ("P1 can build the behavioral contract against an in-memory reference implementation first," `implementation-plan.md` §24). |
| 3 | Redis 8.x — fast cache/transient state | **B/E — Enterprise target, gated by ADR-0001** | Same reasoning as row 2. None of the six P0 capabilities is a caching capability (caching is P1, `TECH-009`/`010`). Not needed to reach any P0 Capability Gate. |
| 4 | Apache Kafka 4.3.x — eventing | **B — Enterprise target, deferred** | The brainstorm's own text states Kafka "is NOT a mandatory P0 prerequisite unless an authoritative P0 dependency requires it" — verified: none of the six in-scope capabilities is asynchronous/event-driven at the P0 minimal-implementation level. |
| 5 | Python 3.14.x / FastAPI — evaluation/intelligence | **B — Enterprise target, deferred past this P0 slice** | Relevant only to Capability 2 (Baseline Benchmark Harness + Quality Evaluation), whose P0 scope per `implementation-plan.md` §8.2 is deliberately minimal ("no optimization stage exists yet to compare against, so `run_optimized()` is a no-op until P1 ships") — it does not yet need Python's statistical/ML capability. Building it directly in the Java core for P0 avoids a premature two-runtime split, consistent with the brainstorm's own explicit warning: "Python should not enter the request-critical path merely to make the architecture polyglot," and its own Phase 1 (Java core) → Phase 2 (Python) sequencing. **Judgment call, not a source-mandated conclusion — recorded, open to revision at Capability 2's own Capability Gate if the harness's needs outgrow a single-runtime implementation.** |
| 6 | Go 1.27.x — extraction candidate | **C — Future extraction candidate** | Explicit in the brainstorm itself: "an extraction candidate, not a P0 requirement." No P0 capability needs it. |
| 7 | OpenTelemetry / Collector / Prometheus / Grafana / Tempo-Jaeger / Loki | **E — Requires ADR-0004** | PROPOSED, not accepted. Directly relevant only to the Observability P0 item, which is explicitly **out of scope** for this execution slice (§3). The six in-scope capabilities' own Sub-phase D ("cite `observability.md`'s already-named metrics") needs only a minimal interim sink (structured log output is sufficient) — this gap is recorded as `SOURCE-GAP-EXECPLAN-01` (§38), mirroring `SOURCE-GAP-IRG-02`'s own finding that no interim telemetry path is documented anywhere upstream. |
| 8 | OAuth 2.0 / OIDC / JWT / RBAC / Keycloak | **B/E — Enterprise target, deferred** | No in-scope P0 capability stands up authentication/identity; that is `AuthorizationService`/`security.md`'s TMG territory, not P0 build content. Keycloak is explicitly a reference implementation in the brainstorm itself, not an architectural dependency. |
| 9 | React / TypeScript UI | **C — Deferred indefinitely for this slice** | All six in-scope capabilities are backend-only; no UI surface is part of any of their Capability Gates. |
| 10 | Docker / Docker Compose | **A — P0 selected, for the proving-lab environment only** | Low-risk, no architecture conflict, directly supports §16's Path A/Path B proving-lab requirement. Not required by any individual capability's own Minimal Implementation. |
| 11 | Kubernetes / Helm | **B — Enterprise target, deferred** | Brainstorm's own Deployment Evolution places this at Stage 4, well past the reference-environment stage this execution slice targets (§31). |
| 12 | GitHub Actions | **A/E — Pragmatic interim CI runner, not an ADR acceptance** | ADR-0003 (CI/CD platform) is `PROPOSED`. Per that ADR's own finding, "every capability's Capability Gate implicitly depends on this ADR's eventual resolution to actually execute, though no capability's design depends on it" — a low-risk, reversible interim choice lets the §16 gate progression actually run now without prejudging ADR-0003's eventual acceptance. |
| 13 | Provider-neutral adapter layer | **E — Deferred; contract respected now regardless** | ADR-0005 (provider-adapter implementation pattern) is `PROPOSED`. No in-scope capability calls a live provider — Prompt Assembler (Capability 5) only needs to consume the already-fixed `provider_hints` opacity contract (`interfaces.md`, cited), never the adapter's internal structure. The **contract** (no provider-specific field in core schema) is binding now; the **pattern** (how `providers/adapters/` is internally built) is not needed until a real adapter is built, which is outside this slice. |
| 14 | MCP + agent-harness adapters | **C — Deferred to P1+** | No in-scope P0 capability performs tool/MCP work (that is P1's Tool-Output Filtering / P4's Dynamic Tool Loading territory). |

**No genuinely unresolved technology choice blocks this execution slice.** Per the generation prompt's own §14 instruction ("if validation finds a genuinely unresolved technology choice that only the user can decide, STOP and ask; otherwise proceed without unnecessary clarification"), row 1 (Java/Spring Boot as the language for the six in-scope capabilities) is the one choice this document treats as settled by the already-completed brainstorming session and the technology baseline the user supplied via this generation prompt — it is not re-asked here. Mode B's own execution prompt (the prior `execute-p0-foundation.prompt.md` draft's Step 0) is superseded by this validated baseline for the six in-scope capabilities; Mode B does not need to re-open the language question.

## 7. Architecture-to-Implementation Mapping

| Architecture Concept | Owning Document | Implementation Consequence (this document) |
|---|---|---|
| T0–T3 pipeline stages (`architecture.md` §7–§13) | `architecture.md` | Capabilities 3 (Sanitizer, T1.1), 5 (Prompt Assembler, §12.2), 6 (Output Controls, §12.3–12.4) map directly to named pipeline stages; Capabilities 1, 2, 4 (Token Accounting, Benchmark Harness, Context Policy) are cross-cutting substrate the pipeline stages consume, not pipeline stages themselves |
| `control_plane/` package layout (`conventions.md` §2.1) | `conventions.md` | §9 below maps each of the six capabilities to its exact subpackage |
| Module dependency rules (`conventions.md` §2.2) | `conventions.md` | `core/interfaces/`/`core/schemas/` built first, zero dependencies; no capability imports `providers/adapters/` |
| Capability Lifecycle Model (`implementation-plan.md` §6) | `implementation-plan.md` | Every `EXE-P0.<n>.<letter>` unit in §18 below maps 1:1 to one lifecycle sub-phase A–H. The Capability Gate is a separate post-lifecycle review/promotion checkpoint and is not an `EXE-P0.<n>.<letter>` execution unit. |
| Fail-open/fail-closed (root `CLAUDE.md` rule 2; `conventions.md` §16.2) | root `CLAUDE.md` | Every capability's Sub-phase H states its own disposition explicitly (§18) |
| Tenant isolation (root `CLAUDE.md` rule 4) | root `CLAUDE.md` | §25 |

## 8. Repository Structure

No `control_plane/` tree exists in the repository at this document's generation time — this is the first artifact to propose populating it. Per `conventions.md` §2.1, only the subpackages the six in-scope capabilities actually touch are created in Mode B; no P1+ subpackage is pre-scaffolded:

```
control_plane/
├── core/
│   ├── interfaces/     # zero-dependency contract layer — built first, shared by all six capabilities
│   ├── schemas/        # depends only on core/interfaces/
│   └── errors/         # ControlPlaneError taxonomy
├── accounting/         # Capability 1 — Token Accounting and Cost Ledger (ARCH §27; conventions.md §2.1)
├── benchmarking/        # Capability 2 (benchmark-harness half) (ARCH §32)
├── evaluation/          # Capability 2 (quality-evaluation half) (INTF §18)
├── pipeline/
│   └── t1_context/
│       └── sanitizer/  # Capability 3 — Sanitizer, T1.1 (ARCH §11.1)
├── policy/              # Capability 4 — Context Policy (INTF §20 — see §9's honest note below)
├── prompt_assembler/    # Capability 5 — Prompt Assembler, ARCH §12.2 (top-level, per §9's table; confirmed at EXE-P0.5.A)
└── (output controls)   # Capability 6 — see §9's honest note; no pre-existing conventions.md leaf matches "Output Controls" exactly
```

## 9. Module Boundaries

Per capability, verified against `conventions.md` §2.1 rather than assumed — two capabilities (Context Policy, Output Controls) have **no dedicated leaf directory named in the existing package tree**, and this document does not invent one that conflicts with the established layout; instead it records the honest finding and proposes the most structurally consistent placement, flagged for confirmation at that capability's own Sub-phase A (Contract & Design), not silently assumed as final:

| Capability | Package | Confidence |
|---|---|---|
| 1. Token Accounting and Cost Ledger | `control_plane/accounting/` | **Direct match** — `conventions.md` §2.1 names this exact leaf, cross-referenced from `architecture.md` §27 |
| 2. Baseline Benchmark Harness + Quality Evaluation | `control_plane/benchmarking/` + `control_plane/evaluation/` | **Direct match** — both leaves exist in `conventions.md` §2.1, cross-referenced from `architecture.md` §32/`interfaces.md` §18 |
| 3. Sanitizer | `control_plane/pipeline/t1_context/sanitizer/` | **Direct match** — `conventions.md` §2.1 names this exact leaf, cross-referenced from `architecture.md` §11.1 (T1.1) |
| 4. Context Policy | `control_plane/policy/` (proposed) | **No exact match found.** `conventions.md` §2.1 has a `policy/` top-level leaf citing `interfaces.md` §20 with no further subdivision; `architecture.md` has no dedicated subsection for "Context policy" beyond its §36 P0-list mention (verified directly, §6 of the companion execution prompt already recorded this). Proposed placement: `control_plane/policy/context_policy/`, to be confirmed (not assumed) at `EXE-P0.4.A`. |
| 5. Prompt Assembler | `control_plane/prompt_assembler/` (proposed) | **No exact match found.** Not listed as its own leaf in `conventions.md` §2.1's tree despite being a named, elaborated component (`architecture.md` §12.2). Proposed top-level placement mirroring `architecture.md` §12's pipeline-adjacent position, to be confirmed at `EXE-P0.5.A`. |
| 6. Output Controls | `control_plane/output_controls/` (proposed) | **No exact match found.** `architecture.md` §12.3 (Output Schema Selector) and §12.4 (Output Length Controller) are two named components; `conventions.md` §2.1 has no combined "Output Controls" leaf. Proposed placement groups both under one package since `architecture.md` §36's P0 item list treats them as one item ("Output controls"), to be confirmed at `EXE-P0.6.A`. |

This is recorded honestly rather than silently assumed, per this repository's own established discipline of not inventing a package location not present in its conventions.

## 10. Runtime Allocation

All six in-scope capabilities run in the Java 25 / Spring Boot 4.1.x request-critical core (§6, row 1; §11 below). No capability in this execution slice is allocated to Python, Go, or a separate service — that split is deferred past this slice (§32, Polyglot Evolution).

## 11. Request-Critical Core

Per the generation prompt's own required classification, independently checked against `implementation-plan.md`'s dependency model rather than assumed from the brainstorm's diagram alone:

| Capability | Hot/Warm/Cold | Sync/Async | Stateful/Stateless | Latency-Sensitive | Runtime | Reason | Future Extraction Candidacy |
|---|---|---|---|---|---|---|---|
| 1. Token Accounting | Hot | Sync (write path), async-tolerant (aggregation) | Stateful (ledger) | Yes — every request writes to it | Java core | Every T0–T3 stage and every later technique depends on it existing first (`implementation-plan.md` §8.1) | Low — foundational, unlikely to extract |
| 2. Benchmark Harness + Quality Evaluation | Warm | Mostly sync for the P0 minimal path (`run_optimized()` is a no-op) | Stateful (EvaluationRun records) | No — not on the live request's critical latency path at P0 scope | Java core (P0); Python candidate once statistical methodology (`eval.md` §17–20) actually activates in P1+ | P0 scope is minimal recording only | **High** — natural Python extraction point once P1's EL-NNN modules activate |
| 3. Sanitizer | Hot | Sync | Stateless | Yes — first content-safety touchpoint every later stage assumes ran | Java core | T1.1, first pipeline stage | Low |
| 4. Context Policy | Hot | Sync | Stateless (reads config) | Yes — every T1-series consumer reads it | Java core | Budget/policy substrate | Low |
| 5. Prompt Assembler | Hot | Sync | Stateless | Yes — final assembly before the model call | Java core | ARCH §12.2, directly on the request path | Low |
| 6. Output Controls | Hot | Sync | Stateless | Yes — post-response, before the response returns to the caller | Java core | ARCH §12.3–12.4 | Low |

No capability is placed in the hot path merely because it exists in the architecture — each row's Hot/Warm classification is independently justified above, per the generation prompt's own instruction (§15).

## 12. Data Architecture

`cache-strategy.md`'s key-construction template (cited, not redefined) is the pattern every capability's own keyed state follows: `{tenant_id}:{type}:{namespace}:{artifact_identity}[:{model_id}][:{provider_id}]`. None of the six in-scope capabilities is a cache type itself, but the tenant-first-namespace-component discipline (root `CLAUDE.md` rule 4) applies identically to Capability 1's ledger records and Capability 2's `EvaluationRun` records — both are the two stateful surfaces in this slice.

| Domain | Durable vs. Transient (this slice) | Tenant Scoping | Versioning | Notes |
|---|---|---|---|---|
| Token/cost ledger entries (Capability 1) | In-memory reference store for P0 (§6, row 2); durable store gated by ADR-0001/0002 | `tenant_id` first field, no exceptions | Append-only per request | `unverified` flag on any term that cannot be verified (root `CLAUDE.md` rule 5) |
| `EvaluationRun` / `BaselineEvaluationRecord` records (Capability 2) | In-memory reference store for P0 | `tenant_id`-scoped (`BaselineEvaluationRecord` carries `tenant_id`; `EvaluationRun` does not — `SOURCE-GAP-EXECPLAN-09`, narrowed) | `run_id`/`timestamp` per `interfaces.md` §18; `BaselineEvaluationRecord` carries `schema_version` (`1.0.0`, a human contract decision of 2026-09-25) | `run_optimized()` is a no-op at P0 scope |
| Context Policy configuration (Capability 4) | In-memory/config-file for P0 | Tenant-overridable, not itself keyed data | `policy_version` (`conventions.md` §3.2) | Read-only from the other five capabilities' perspective |
| Sanitizer, Prompt Assembler, Output Controls | Stateless — no persisted data model of their own at P0 scope | N/A | N/A | Pure transformation stages |

**Preserved distinction (root `CLAUDE.md`, `architecture.md` §46):** none of the state above is `ESM` execution state or a governance `AuditRecord` — this document does not conflate a capability-local ledger/evaluation record with execution truth or audit records, both of which remain owned by components explicitly out of this slice's scope (ESM/CVM/WVM, `security.md`'s GSP entries).

## 13. API/Contract Implementation

No external-facing API is built in this slice — all six capabilities are internal Java-core modules consumed by other in-process modules, not exposed as a standalone service endpoint yet (that begins at Deployment Evolution Stage 2, §31). Each capability's own contract is whatever `interfaces.md`/`architecture.md` schema it consumes (§7); no new contract is invented here beyond the package-boundary interfaces the six modules expose to each other (Token Accounting exposes a write API every other module calls; Context Policy exposes a read API Prompt Assembler and Output Controls consume; Sanitizer exposes a transform API upstream of Prompt Assembler).

## 14. Provider Adapter Strategy

No live provider adapter is built in this slice (§6, row 13). Prompt Assembler (Capability 5) is the one in-scope capability that touches provider-facing structure at all — it must consume the `provider_hints: map<string, any>` opacity contract (`interfaces.md`, cited) without importing or hard-coding any provider name, satisfying root `CLAUDE.md` rule 1 now even though ADR-0005's internal adapter pattern remains undecided. `EXE-P0.5.A` explicitly checks new Prompt Assembler code for provider-specific strings before every commit (Constraint, §18).

## 15. Agent Integration Strategy

Not applicable to this execution slice — none of the six in-scope P0 capabilities is agent-loop or multi-agent facing (that is `agent-optimization.md`'s domain, entirely P1+/P4). Recorded here only to confirm the scope boundary explicitly rather than silently omitting the section.

## 16. Proving Laboratory

Per the generation prompt's §4/§30, the first proving environment is a controlled reference agentic application with a tool-using agent, comparing:

```
Path A — Baseline:  Reference Application/Agent -> LLM
Path B — EAIOC:     Reference Application/Agent -> EAIOC -> LLM
```

This slice's six capabilities are exactly the substrate Path B needs before any optimization technique (P1+) can be meaningfully compared: Sanitizer/Context Policy/Prompt Assembler/Output Controls form the minimal request-transformation path; Token Accounting and the Benchmark Harness are what make Path A vs. Path B actually measurable (§17). Docker Compose (§6, row 10) is the proposed packaging for this reference environment — low-risk, reversible, no architecture conflict. *(v1.0.11: no P0 unit produces the Path A baseline measurement the ledger would hold; `REM-P0.2.B-03` (§18.14.8) is a registered design unit for it. `EXE-P0.2.B` proves only the acquisition contract against a labelled test fixture and claims no live measurement — see the Gate P0.2 deferral, §18.10.)*

## 17. Baseline-vs-EAIOC Measurement

Per `architecture.md` §32.2's required comparison (cited, not redefined): input tokens, output tokens, total tokens, cached tokens, model calls, tool calls, cost, latency, quality, failure rate — captured by Capability 1 (ledger) and Capability 2 (`EvaluationRun`) for both Path A and Path B. At this slice's scope, Path B has no optimization stage active yet (P1 is out of scope), so the first meaningful comparison is Path B's *own added overhead* (Sanitizer/Context Policy/Prompt Assembler/Output Controls latency and token cost) against Path A's baseline — establishing the overhead floor every future optimization must net-exceed (`architecture.md` §27.3's Net Savings formula, cited). No fabricated savings figure is produced at this stage — there is nothing to save yet, only overhead to measure honestly. *(v1.0.11: the Capability 2 baseline result is a `BaselineEvaluationRecord` (`interfaces.md` §18), not an `EvaluationRun`. The comparison of Path B's own overhead against Path A's baseline has no representation at P0 and is deferred (`SOURCE-GAP-EXECPLAN-15`); no overhead or savings figure is claimed.)*

---

## 18. P0 Execution Plan

### 18.1 Capability Lifecycle Model (cited, not redefined)

Per `implementation-plan.md` §6, restated for this document's atomic-unit numbering:

```
Capability
  A. Contract & Design
  B. Minimal Implementation
  C. Integration
  D. Observability
  E. Security/Governance
  F. Quality Validation
  G. Scenario Validation
  H. Failure/Recovery
  Capability Gate
```

Where a sub-phase is genuinely not applicable, this document states `NOT APPLICABLE — <reason>`, never a silent omission.

### 18.2 Atomic Unit Granularity — a compaction note, and the commit/approval boundary

**Every `EXE-P0.<n>.<letter>` unit below is a standalone, independently executable and independently reviewable step: one lifecycle sub-phase = one git commit = one explicit human-approval checkpoint, with no exception anywhere in this document, except the single D-specific historical exception recorded in the v1.1.3 correction-history entry (`EXE-P0.3.D`: implementation `994b6f6` plus the human-authorized documentation follow-up `baccd17`; no general permission).** Sub-phase A's design note is never committed together with Sub-phase B's implementation, nor is any pair of sub-phases ever combined into one commit or one approval round; `EXE-P0.<n>.B` (and every subsequent letter) does not begin until the prior sub-phase's own commit has been reviewed and explicitly approved. This applies uniformly across all six capabilities (§18.4–§18.9) and is restated, not weakened, by the field-compaction note below. Concretely: Mode B is driven only by the canonical `Execute EXE-P0.<n>.<letter>` command, which names exactly one unit (§18.11.2); no capability-level instruction is ever authorization to implement Sub-phases A through H (or the Capability Gate) of a capability in one uninterrupted turn. Claude Code implements exactly the requested unit, reports evidence, and waits; it does not infer permission to continue to the next sub-phase or the next capability from a closed gate, a passing test, or the absence of an objection.

**v1.0.4 clarifications to this boundary (§18.12, §18.16):** (1) every unit's checkpoint is now two-stage — Claude Code's own AI Verification (§18.12) must complete with an acceptable verdict before the human-approval checkpoint is presented, and human approval remains required afterwards; neither substitutes for the other. (2) The "one sub-phase = one git commit" rule applies to every sub-phase that **produces implementation changes**. A sub-phase whose row is genuinely `NOT APPLICABLE` (e.g. every capability's Sub-phase F at P0 scope, §28) produces no source change and therefore **no implementation commit** — it still receives its own AI Verification (verdict `NOT APPLICABLE`) and its own explicit human approval, and is never given a fake or empty commit merely to satisfy sequencing (§18.16). The 48-unit count is unchanged by this exception.

**v1.1.0 continuous-execution qualification (§18.20):** the per-unit commit rule above — "one lifecycle sub-phase = one git commit" — has no exception under §18.20 and is unchanged: continuous execution never merges multiple units into one commit (§18.20.L). The per-unit human-approval-checkpoint rule above is qualified, not repealed: within an execution path explicitly opened under §18.20 by a human `Execute` command, a path-internal unit's own checkpoint is `### AI VERIFIED — CONTINUING` (§18.12.4, §18.17), not an individual `Approve …` request; explicit human approval is required only at that path's boundary (§18.20.G). Outside a §18.20 path — including every unit executed before the migration point recorded at §18.20.O — this section's original per-unit approval-checkpoint rule governs unchanged, with no exception.

**v1.1.1 note on N/A sub-phases (§18.20.R, HD-CE-17):** the N/A commit exception two paragraphs below applies unchanged in every case — an N/A sub-phase never has an implementation commit, inside or outside a §18.20 path. Its *approval* treatment, however, follows the same historical/path-internal split as above: outside a §18.20 path, an N/A sub-phase still receives its own explicit human approval (§18.16, unchanged there). Inside a §18.20 authorized path, an N/A sub-phase instead emits the distinct `### AI VERIFIED — CONTINUING (NOT APPLICABLE)` footer/state (§18.12.4) — never ordinary `CONTINUING`, which remains defined for committed, PASS-class units only — and continues automatically, with no individual `Approve` and no change to `HUMAN APPROVED`'s meaning (§18.17).

**The Capability Gate that follows Sub-phase H (§18.10) is not one of these `EXE-P0.<n>.<letter>` units** — it is a separate post-lifecycle review/promotion checkpoint, not an implementation sub-phase, and receives no `EXE-P0` ID and no implementation commit of its own (§18.10). Across the six capabilities this document therefore defines exactly **48** `EXE-P0.<n>.<letter>` atomic execution units (8 lifecycle sub-phases, A–H, per capability) plus **6** Capability Gates — **54 total gated checkpoints**, never described as "54 atomic execution units" anywhere in this document.

Every field the generation prompt's §10 requires (Objective, Scope, Sources, Requirements, Architecture components, Interfaces, Dependencies, Preconditions, Files/modules, Package responsibility, Data-model impact, API impact, Event impact, Configuration impact, Security impact, Observability impact, Tests, Negative tests, Benchmark requirements, Edge cases, Acceptance criteria, Definition of Done, Evidence, Rollback, Downstream impact, Blocking status, Source gaps, ADR dependency) is present below — but fields that do not vary sub-phase-to-sub-phase (Requirements covered, Architecture components, Interfaces, Dependencies, Security disposition, ADR dependency) are stated once per capability in the capability header rather than repeated across all eight lifecycle sub-phase entries A–H. The Capability Gate is a separate post-lifecycle review/promotion checkpoint and is not one of the eight lifecycle sub-phase entries (its table row points to §18.10, not to per-sub-phase fields). Restating an identical field eight times per capability would pad this document's length without adding sequencing signal beyond what `implementation-plan.md` §8 already established — the same discipline that document itself applied to its own exemplar/sequencing-table split (§6, `implementation-plan.md`). Every sub-phase-varying field (deliverable, files, tests, benchmark requirement, edge cases, Definition of Done, evidence) is given individually, per sub-phase, below.

### 18.3 P0 Execution Order

Per `implementation-plan.md` §7/§8's dependency model, independently re-confirmed against `implementation-readiness-gate.md` §11's "First Implementable Slice":

```
Capability 1 — Token Accounting and Cost Ledger        (no prerequisite)
Capability 2 — Baseline Benchmark Harness + Quality Eval (no prerequisite)
Capability 3 — Sanitizer                                 (no prerequisite)
Capability 4 — Context Policy                             (requires Capability 1)
Capability 5 — Prompt Assembler                            (requires Capabilities 3, 4)
Capability 6 — Output Controls                             (requires Capability 1)
```

Capabilities 1, 2, and 3 have no cross-capability *prerequisite* — this is a dependency-model fact, not an execution-scheduling permission. Mode B's execution protocol is always strictly sequential regardless of dependency independence: one capability active at a time, one sub-phase active at a time, no parallel capability execution and no parallel sub-phase execution ever (§18.2). This document preserves `implementation-plan.md` §8's own listed order (1 → 2 → 3) as the deterministic sequence Mode B follows for these three capabilities, precisely because their dependency independence gives no other basis to pick an order — it does not authorize running them out of this order, interleaved, or concurrently.

*v1.0.11 note:* the statement above is about capability-level prerequisites and is unchanged. By operator decision D-A, `EXE-P0.2.B` additionally consumes a retrieval realization in Capability 1's `accounting/` package (`REM-P0.2.B-02`, §18.14.8). Capability 1 is already closed (Gate P0.1, 2026-09-23), so the order is unaffected; this is a data dependency of one unit, not a new capability prerequisite.

---

### 18.4 Capability 1 — Token Accounting and Cost Ledger

| Field | Value |
|---|---|
| **Working label** | `EXE-P0.1` (session-local; not a new authoritative ID series) |
| **Objective** | Establish per-request token/cost recording, tenant-scoped from the first line of code, that every other capability and every later optimization technique writes to |
| **Sources** | `implementation-plan.md` §8.1; `architecture.md` §27.1–27.3; `interfaces.md` (ledger fields, cited); `implementation-readiness-gate.md` §10 (`READY`, no prerequisite) |
| **Requirements covered** | `OBJ-011`, `AC-001`, `AC-002`, `AC-005` |
| **Architecture components** | Token and Cost Accounting Ledger, `architecture.md` §27 |
| **Interfaces/contracts** | §27.1's ledger field categories (INPUT/OUTPUT/CACHE/MODEL/TOOLS/WORKFLOW/COST/PERFORMANCE/QUALITY); §27.3's cost model formulas — consumed as-is, no new schema |
| **Dependencies** | None (P0, no prerequisite) |
| **Preconditions** | §6's technology baseline confirmed (Java core). **Shared-foundation ownership (v1.0.4, §18.13):** this capability — specifically `EXE-P0.1.A` — **owns** the design and minimal repository-scaffolding definition of the shared zero-dependency substrate `control_plane/core/interfaces/`, `control_plane/core/schemas/`, and `control_plane/core/errors/`, including the minimum shared types the already-defined P0 contracts reference (at minimum `ControlPlaneRequest` and `OptimizationPlan`, required by Capability 2's `INTF-030`, and the `ControlPlaneError` taxonomy, `interfaces.md` §25) — fields verified verbatim against the live `interfaces.md`, never invented. Every later capability *consumes* this foundation and never creates it opportunistically. The already-executed `EXE-P0.1.A` did not produce it; see §18.14's post-hoc reconciliation and remediation units `REM-P0.1.A-01`/`-02` |
| **Package/module responsibility** | `control_plane/accounting/` (§9, direct match) |
| **Security/Governance disposition** | Not directly gated by any `GSP-NNN`, but `security.md`'s SGE (`GSP-001`) consumes this ledger's output — the ledger must exist before SGE's spend-governance logic has anything to evaluate |
| **ADR dependency** | None |
| **Downstream impact** | Every other capability in this slice, and every P1+ technique, depends on this ledger existing first |
| **Blocking status (per IRG)** | Non-blocking — unconditionally `READY` |

#### Sub-phase table

| Sub-phase | Deliverable | Files/Modules | Tests | Failure-Path Test | Benchmark Requirement | Edge Cases | Definition of Done | Expected Evidence |
|---|---|---|---|---|---|---|---|---|
| **A — Contract & Design** | Consume §27.1's ledger field list and §27.3's cost model as-is. **v1.0.4 (§18.13):** additionally owns the shared-core-foundation contract — the design and minimal scaffolding definition of `control_plane/core/interfaces/`, `core/schemas/`, `core/errors/`, enumerating the minimum shared types P0 contracts reference (`ControlPlaneRequest` — `interfaces.md` §2.1; `OptimizationPlan` — §3.2; `ControlPlaneError` — §25.1) with every field re-verified against the live `interfaces.md` rather than this row's text | `control_plane/accounting/ledger/LedgerEntry` (schema note, not yet code); shared-core foundation design/scaffold definition under `control_plane/core/` | Schema-conformance review (ledger fields **and** shared-core types against `interfaces.md`) | N/A (design stage) | None yet | None directly | No new schema invented; every field traced to §27.1; shared-core ownership discharged — foundation contract defined, not deferred to a consumer capability | Design note citing §27.1/27.3 verbatim, committed on its own (`EXE-P0.1.A`, one sub-phase = one commit — §18.2, `EXE-P0.1.B` does not begin until this commit is AI-verified and explicitly approved). **Historical note:** the executed `EXE-P0.1.A` (commit `a345742`) predates this v1.0.4 requirement and did not produce the shared-core foundation — reconciled, not rewritten, per §18.14 |
| **B — Minimal Implementation** | Per-request token/cost recording, tenant-scoped from the first write. **v1.0.6:** the recorded entry conforms to the corrected `INTF-047` contract (`interfaces.md` §28.1) — the 29 retained fields plus the nine nested canonical §27.1 groups | `control_plane/accounting/ledger/` | Unit tests: write, read-back, tenant-scoping enforcement. **v1.0.6:** contract tests proving the canonical nested ledger structure (all nine groups, all 58 §27.1 fields) | Unit test: write with missing `tenant_id` is rejected, not silently defaulted | None yet | `EC-077` (adversarial optimization-cost input) — cross-cutting, cited not re-derived here | Ledger write/read round-trips correctly; every record has `tenant_id` as first namespace component. **v1.0.6 additions** (`CONTRA-EXECPLAN-01`, §18.14.4): (1) conforms to corrected `INTF-047`; (2) represents all 58 §27.1 fields; (3) represents the six AC-005 categories distinctly (`interfaces.md` §28.1 coverage table); (4) tenant isolation preserved; (5) verified/unverified behavior preserved (`conventions.md` §14.1, §14.4); (6) contract tests prove the canonical structure; (7) no retained `INTF-047` field is aliased to a §27.1 field (D-2). **The historical `EXE-P0.1.B` (`e353dcf`) predates these requirements and does not satisfy (1)–(3), (6); it is reconciled, not rewritten (§18.14.4)** | Passing unit-test suite; `git diff` scoped to `control_plane/accounting/` only |
| **C — Integration** | Wire the ledger as the substrate every T0–T3 stage/technique will eventually write to (no other in-scope capability's Sub-phase C depends on this yet, since none is a technique that spends tokens) | `control_plane/accounting/` public write API | Integration test: a second in-scope capability (once built) can call the write API | N/A | None yet | None | Write API is stable and documented for other capabilities to call | Integration test passing against at least a stub caller |
| **D — Observability** | Cite `observability.md`'s already-named ledger-consuming metrics (`cost.net_savings`, `cost.baseline_estimated`, etc.) — do not invent a competing metric name | `control_plane/accounting/` emits structured log lines (interim sink, `SOURCE-GAP-EXECPLAN-01`, §38) | Log-output format check | N/A | None | None | Every ledger write emits one structured log line citing the existing metric names | Sample log output reviewed against `observability.md` §7's metric table |
| **E — Security/Governance** | Tenant isolation enforced structurally, not by convention alone | Same as B | Unit test: cross-tenant read is rejected | Unit test: cross-tenant read attempt returns `NOT_FOUND`/`FORBIDDEN`, never another tenant's data | None | None | No code path can construct a cross-tenant read | Passing isolation test |
| **F — Quality Validation** | `NOT APPLICABLE — a ledger has no quality dimension in `quality-gates.md`'s sense (§8.1 of `implementation-plan.md`, restated); correctness is verified by B/E's own tests, not a `QG-NNN` gate | — | — | — | — | — | — | — |
| **G — Scenario Validation** | `NO DEDICATED SCENARIO` verified — no `SCN-*` scenario isolates ledger construction itself (`implementation-plan.md` §8.1, restated); `SCN-CONC-001` is related but not identical (context mutation serialization, cited from `SCALING.md`'s own scope disposition) | — | — | — | — | — | — | — |
| **H — Failure/Recovery** | A ledger-write failure must never silently under-report cost (root `CLAUDE.md` rule 5) | Same as B | Unit test: simulated write failure results in `unverified` flag, excluded from any savings computation | Unit test: unverified record is excluded from a savings-sum query | None | None | Failure path never silently succeeds or fabricates a value | Passing failure-injection test |
| **Capability Gate** | See §18.10 for the shared gate-question format, answered per capability | — | — | — | — | — | — | — |

---

### 18.5 Capability 2 — Baseline Benchmark Harness + Quality Evaluation

| Field | Value |
|---|---|
| **Working label** | `EXE-P0.2` |
| **Objective** | Wire a P0-only path that can run an unoptimized request and record its `EvaluationRun` baseline fields; `run_optimized()` remains a no-op until P1 ships a technique to compare against *(v1.0.11: the baseline result is a `BaselineEvaluationRecord` acquired from a verified ledger measurement of a baseline run that executes outside EAIOC; see the B row and §18.14.8)* |
| **Sources** | `implementation-plan.md` §8.2; `architecture.md` §32.1–32.3; `interfaces.md` §18 (`EvaluationFramework`, `EvaluationRun`, `EvaluationComparison`); `quality-gates.md` (`QG-NNN` methodology, cited); `eval.md` §16 (`EvaluationRun` required fields) |
| **Requirements covered** | `OBJ-012`, `AC-015`, `AC-017` |
| **Architecture components** | Benchmarking Framework (`architecture.md` §32), Quality Evaluation (folded in per `implementation-plan.md` §8.2's own rationale — two distinct §36 items, one shared implementation foundation) |
| **Interfaces/contracts** | `EvaluationFramework.run_baseline()`/`run_optimized()`/`compare()` (`interfaces.md` §18, `INTF-030`); `EvaluationRun`'s fields (`eval.md` §16, cited); **v1.0.11:** `BaselineEvaluationRecord` (`interfaces.md` §18) |
| **Dependencies — v1.0.11 addendum** | The row below ("None (P0, no prerequisite)") is the capability-level dependency-model fact and is unchanged. `EXE-P0.2.B` additionally requires `REM-P0.2.B-02` (accounting retrieval realization; §18.14.8, §18.15). It does **not** require `REM-P0.2.B-03` |
| **Requirements coverage — v1.0.11 note** | Coverage of `OBJ-012`, `AC-015`, `AC-017` at P0 is limited to a contract-level baseline result carrying cost and latency: quality and task-success baselines have no producer (`SOURCE-GAP-EXECPLAN-11`), and live Path A measurement is deferred (§18.10). Verification must not report more than that |
| **Dependencies** | None (P0, no prerequisite) |
| **Preconditions** | `core/interfaces/`/`core/schemas/`/`core/errors/` exist, created under Capability 1's ownership (`EXE-P0.1.A`, or — for this repository's actual history — remediation units `REM-P0.1.A-01`/`-02`, §18.14) and **consumed, never created**, here. `EXE-P0.2.B` carries a hard pre-execution guard on this precondition (§18.15) |
| **Package/module responsibility** | `control_plane/benchmarking/` + `control_plane/evaluation/` (§9, direct match) |
| **Security/Governance disposition** | The harness must run under the same tenant-isolation and authorization rules as a live request — a benchmark is not an exemption from governance (root `CLAUDE.md` rules 2/4) |
| **ADR dependency** | None |
| **Downstream impact** | Every P1–P4 technique's own validation-matrix gate (`conventions.md` §25) calls into this harness |
| **Blocking status (per IRG)** | Non-blocking — unconditionally `READY` (bundled treatment for both distinct §36 items) |

#### Sub-phase table

| Sub-phase | Deliverable | Files/Modules | Tests | Failure-Path Test | Benchmark Requirement | Edge Cases | Definition of Done | Expected Evidence |
|---|---|---|---|---|---|---|---|---|
| **A — Contract & Design** | Cite `EvaluationFramework`'s three defined schemas (`INTF-030`) and `quality-gates.md`'s methodology as-is; this capability is the first *consumer* of both, not a redefinition | `control_plane/evaluation/` schema notes | Schema-conformance review | N/A | None yet | None | No competing schema introduced; `RegressionReport`'s undefined status (`SOURCE-GAP-EVAL-01`) explicitly not resolved here — out of scope | Design note |
| **B — Minimal Implementation** | `run_baseline()` returns a `BaselineEvaluationRecord` (`interfaces.md` §18; v1.0.11 — earlier wording: "`run_baseline()` executes and records `EvaluationRun` baseline fields; `run_optimized()` is an explicit no-op, documented as such, not silently stubbed."); `run_optimized()` is documented forward contract, neither declared nor implemented in Java at P0 (HQ-3; no stub). **Consumes** the shared `ControlPlaneRequest`/`OptimizationPlan` types from `core/schemas/` — never defines its own or a harness-local stand-in. Subject to §18.15's hard pre-execution guard: if any shared-foundation prerequisite is missing, `AI VERIFICATION: BLOCKED` and no code is written. **v1.0.8 (§18.14.6, HQ-1 to HQ-6):** this unit implements the baseline operational path only. `run_optimized()`, `compare()` and `report_regression()` are deferred INTF-030 forward contract, not operationally exercised here, with no invented runtime behavior. `EvaluationRun`/`EvaluationComparison` are owned by `control_plane/evaluation/`. `run_baseline()` is not idempotent by `request_id`. **Currently BLOCKED** on `SOURCE-GAP-EXECPLAN-07`/`SOURCE-GAP-EXECPLAN-08`: no baseline measurement has both a field mapping and a retrieval contract, and the non-nullable comparison-dependent fields have no BASELINE-only representation, so this row's Definition of Done cannot be met honestly. **v1.0.10:** remediation unit `REM-P0.2.B-01` is registered to prepare closure of these gaps (§18.14.7). It is not started, and this row stays BLOCKED until `-07`/`-08` are closed at source and this unit is revalidated. **v1.0.11 (§18.14.8, DB-3) — supersedes the BLOCKED statements above, which describe the v1.0.8–v1.0.10 position:** `SOURCE-GAP-EXECPLAN-07`/`-08` are resolved at source (`interfaces.md` §18, §28.2; §38 status updates). `run_baseline()` returns a `BaselineEvaluationRecord` (`run_id`, `request_id`, `tenant_id`, `run_type` = `BASELINE`, `timestamp`, `schema_version` = `1.0.0` (a human contract decision of 2026-09-25), `currency`, `source_entry_id`, `baseline_cost`, `latency_ms_baseline`; `interfaces.md` §18) built from a `verified = true` ledger entry retrieved through the `REM-P0.2.B-02` contract, under the declared mappings; EAIOC makes no model call (§14) and the baseline run executes outside it (§16). **Prerequisite:** `REM-P0.2.B-02` executed, AI-verified and human-approved (§18.15). **Not a prerequisite:** `REM-P0.2.B-03` (operator decision; §18.14.8). **Contract-level, fixture-based:** this unit uses a clearly labelled test-fixture ledger entry — a `verified = true` `CostLedgerEntry` built only in test sources (never under `src/main`), in a class and with constants named and commented as a fixture; its member values are illustrative, are not measurements, and are never presented as such — and must not claim, in code, tests, commit message or AI Verification report, a live Path A measurement. **Live Path A end-to-end baseline measurement: NOT DEMONSTRATED — explicitly deferred (§18.14.8; Gate P0.2, §18.10).** **Decided (human contract decision of 2026-09-25, §18.14.8):** when a valid baseline measurement cannot be acquired, `run_baseline()` fails without returning a `BaselineEvaluationRecord` (declared return stays non-null; no nullable record, no outcome wrapper, no new `ControlPlaneError` code or `error_class` value, no `PartialSuccess`). **Left to this unit (unit-level, not decided here):** the concrete failure mechanism (`SOURCE-GAP-EXECPLAN-13`, narrowed) — the unit returns `AI VERIFICATION: BLOCKED` if it would need (a) a new public `ControlPlaneError` code or `error_class` contract (§25), or (b) a new schema or return-type contract, because those are frozen-contract changes; any unit-local implementation mechanism that changes no public contract is a unit-level decision and is not by itself a reason to block | `control_plane/benchmarking/`, `control_plane/evaluation/` (no file under `control_plane/core/`) and no file under `control_plane/accounting/` — the retrieval realization is `REM-P0.2.B-02`, §18.14.8 | Unit test (v1.0.11; earlier wording: "`run_baseline()` produces a complete, correctly-typed `EvaluationRun`"): given a labelled test-fixture `verified = true` ledger entry retrieved through the `REM-P0.2.B-02` contract, `run_baseline()` produces a complete, correctly-typed `BaselineEvaluationRecord` with the declared mappings, `tenant_id`, `currency`, `schema_version` (`1.0.0`, a human contract decision of 2026-09-25), `source_entry_id` and `run_type = BASELINE`; the fixture is test-only and no `src/main` code constructs a `verified = true` entry | Unit tests (v1.0.11; earlier wording: "a failed baseline run does not produce a partial/malformed record"): each of no entry, several entries for one `(tenant_id, request_id)`, an entry with `verified = false`, and an entry under another tenant makes `run_baseline()` fail without returning a `BaselineEvaluationRecord` (no partial, malformed, zero, placeholder or sentinel record); "several entries" are counted over all matching entries, so a verified entry plus an unverified one is several | None yet — this capability *is* the benchmark substrate, nothing to benchmark against yet | None | `run_baseline()` round-trips correctly; `run_optimized()`'s no-op status is explicit in code and docs *(v1.0.9, per HQ-3 §18.14.6: "explicit" is satisfied by documentation; no runtime no-op, stub, or exception is implemented for `run_optimized()` in P0 code)* **v1.0.11:** the DoD is contract-level. "Round-trips correctly" means a labelled test-fixture entry is retrieved and mapped into a complete, tenant-scoped (§12) `BaselineEvaluationRecord` and the failure paths hold. It is **not** evidence of a live Path A measurement, a live Path A vs Path B comparison or any savings; no test, commit message, AI Verification report or status document may say otherwise, and the §18.12.3 report must state the fixture-based, contract-level nature. **Live Path A end-to-end baseline measurement: NOT DEMONSTRATED — explicitly deferred (§18.14.8).** The wording "complete, correctly-typed `EvaluationRun`" in earlier versions of this row is superseded (§18.14.8). | Passing unit tests |
| **C — Integration** | Every future P1+ technique's validation-matrix gate will call into this harness — the shared substrate is built once | `control_plane/benchmarking/` public API | Integration test with a stub caller | N/A | None yet | None | Public API stable for future technique gates to call | Integration test passing |
| **D — Observability** | Cite `observability.md`'s existing quality/cost metrics — no competing name introduced | Structured log output (interim sink, `SOURCE-GAP-EXECPLAN-01`) | Log-format check | N/A | None | None | Every `run_baseline()` call emits one structured log line | Sample log output |
| **E — Security/Governance** | Harness runs under the same authorization/tenant rules as a live request | `control_plane/evaluation/` | Unit test: a benchmark run cannot bypass tenant scoping | Unit test: cross-tenant benchmark data leakage is impossible | None | None | No governance bypass path exists | Passing test |
| **F — Quality Validation** | This capability *is* the quality-validation substrate — cite `quality-gates.md`'s ten `QG-NNN` dimensions it must eventually be able to evaluate against, once P1+ techniques exist to measure | — | N/A at P0 scope — no technique exists yet to run a `QG-NNN` gate against | — | — | — | Documented readiness to accept `QG-NNN` evaluation calls once P1 ships | Design note cross-referencing `quality-gates.md` §5 |
| **G — Scenario Validation** | `NO DEDICATED SCENARIO` verified for harness construction itself (`implementation-plan.md` §8.2, restated); individual `SCN-QUAL-*`/`SCN-CMP-05x` scenarios validate specific *uses* of the harness once P1+ techniques exist | — | — | — | — | — | — | — |
| **H — Failure/Recovery** | A harness failure must never silently mark an unvalidated technique as validated — fail closed on the validation *claim*, even though the underlying optimization stage itself would fail open per root `CLAUDE.md` rule 2 | Same as B | Unit test: a harness failure results in "not validated," never a silent pass | Unit test: simulated `run_baseline()` failure does not produce a false-positive `EvaluationRun` *(v1.0.11: the baseline result is a `BaselineEvaluationRecord`, §18.14.8)* | None | None | Failure never masquerades as a valid result | Passing failure-injection test |
| **Capability Gate** | §18.10 | — | — | — | — | — | — | — |

---

### 18.6 Capability 3 — Sanitizer

| Field | Value |
|---|---|
| **Working label** | `EXE-P0.3` |
| **Objective** | First content-safety touchpoint; every later stage assumes sanitized input exists |
| **Sources** | `implementation-plan.md` §8.3 (sequencing table row); `architecture.md` §11.1 (T1.1); `conventions.md` §3.1 (component ID `T1.1-SANITIZER`); `optimization-catalog.md`'s `TECH-001` schema (cited) |
| **Requirements covered** | `TECH-001` (P0, per `architecture.md` §36) |
| **Architecture components** | T1.1 — Sanitizer, `architecture.md` §11.1 |
| **Interfaces/contracts** | T1.1's normalization/token-count contract (`architecture.md` §11.1, cited) |
| **Dependencies** | None (P0, no prerequisite) |
| **Preconditions** | `core/interfaces/`/`core/schemas/`/`core/errors/` exist under Capability 1's ownership (§18.13–§18.14) and are consumed, never created, here — the same pre-execution check §18.15 makes mandatory for `EXE-P0.2.B` applies to `EXE-P0.3.B` |
| **Package/module responsibility** | `control_plane/pipeline/t1_context/sanitizer/` (§9, direct match) |
| **Security/Governance disposition** | **HD-CG-P0.3-01 (human decision, 2026-10-05), Option 3 — split of T1.1 normalization from CIS.** T1.1 Sanitizer is the frozen-source normalization/token-count component (`architecture.md` §11.1). It follows the frozen T1.x failure convention, **fail-open, RESTORE_ORIGINAL**: "Sanitization fails → use original input verbatim" (`architecture.md` §30 and the fallback table at ~line 1957; `conventions.md` §16.1 and §16.2 — "T1.x — Context ops: Fail-open: RESTORE_ORIGINAL"). `edge-cases.md` EC-014 applies directly to code-content sanitization and requires the same fallback (original code passed verbatim). T1.1 is **not** a security-screening gate and this capability does not make it one. Security-screening of externally-sourced content is the **Content Integrity Screen (CIS)** (`architecture.md` §47.2.5; `SEC-016`; `security.md` GSP-005; `interfaces.md` §43.5), which is source-defined as fail-closed on screening-unavailable (`REJECT` or `QUARANTINE`, never silent admission). CIS is a separate component: it is **not** merged into T1.1 and its implementation is **not** assigned to `EXE-P0.3`. EC-014's P0 applicability to `content_type` routing is a documented gap under HD-CG-P0.3-11 (`interfaces.md` §44.4); the EC-014 cells in A, B, E and H describe code-content behaviour that applies only once a carrier is decided (`SOURCE-GAP-EXECPLAN-19`, OPEN). |
| **ADR dependency** | None |
| **Downstream impact** | Prompt Assembler (Capability 5) depends on Sanitizer having run |
| **Blocking status (per IRG)** | Non-blocking — unconditionally `READY` **— SUPERSEDED FOR STATUS by v1.1.2 reconciliation (HD-CG-P0.3-09/10/11): the T1.1 source-contract blockers for `SOURCE-GAP-EXECPLAN-16` are closed (counter values decided). `SOURCE-GAP-EXECPLAN-18` numeric validation code remains open. `EXE-P0.3.B` is NOT YET EXECUTABLE (source-level blockers closed by HD-CG-P0.3-12 to -15 for the D0 no-op realization (HD-CG-P0.3-16); `SOURCE-GAP-EXECPLAN-21` to `-26` are DEFERRED and do not block the D0 no-op realization, HD-CG-P0.3-16). `EXE-P0.3.B` is path-internal to the Capability 3 path opened by `Execute EXE-P0.3.A` and resumes automatically under §18.20.H after reconciliation (HD-CG-P0.3-17 Q1); no fresh Execute is required, and its own AI verification still applies; no execution is authorized by this reconciliation. `EXE-P0.3.A` is committed (`e4519d7`), `AI VERIFIED — CONTINUING`, not individually approved.** |

#### Sub-phase table

| Sub-phase | Deliverable | Files/Modules | Tests | Failure-Path Test | Benchmark Requirement | Edge Cases | Definition of Done | Expected Evidence |
|---|---|---|---|---|---|---|---|---|
| **A — Contract & Design** | Cite T1.1's normalization/token-count contract as-is | `control_plane/pipeline/t1_context/sanitizer/` schema notes | Schema-conformance review | N/A | None | `EC-014` (directly applicable: sanitizer/pruner stripping code indentation; fallback RESTORE_ORIGINAL, original code verbatim — HD-CG-P0.3-01; the earlier "None found directly" statement is withdrawn) | No new schema invented | Design note |
| **B — Minimal Implementation** | P0 no-op normalization (HD-CG-P0.3-16, D0): `sanitized_input` is exactly `user_input`, with no content-altering transform; deterministic token count with the approved local counter (`JTOKKIT_CL100K_BASE`, 1.1.0) | `control_plane/pipeline/t1_context/sanitizer/`; `control_plane/pom.xml` (dependency `com.knuddels:jtokkit:1.1.0` only, HD-CG-P0.3-14) | Unit tests: `sanitized_input` byte-for-byte equals `user_input`; `token_count_pre == token_count_post` for the same counter; counter identity carried on every count. No transform-correctness test: the five operations are DEFERRED (`SOURCE-GAP-EXECPLAN-21` to `-26`) | Unit test: a simulated token-counter failure yields no `SanitizerOutput` and no count, and is not converted to RESTORE_ORIGINAL (HD-CG-P0.3-18); Unit test: a simulated normalization failure falls back to RESTORE_ORIGINAL (original input returned verbatim, the fallback recorded as exactly one structured WARNING with `event_type = SANITIZER_FALLBACK_RESTORE_ORIGINAL` under the existing logging conventions, HD-CG-P0.3-15; `EC-014` is out of scope for B, HD-CG-P0.3-13), never a silently altered output (HD-CG-P0.3-01; `architecture.md` §30; `conventions.md` §16.2). A token-counter failure is a different class: it propagates, no `SanitizerOutput` is returned, and no fabricated, nullable, stale or fallback count is produced; it is never mapped to RESTORE_ORIGINAL (HD-CG-P0.3-18; `SOURCE-GAP-EXECPLAN-27`, resolved). Pipeline handling of the failed optional stage follows EC-114 (HD-CG-P0.3-19): continue with the pre-stage representation; no request rejection solely because T1.1 failed; failure logged; failed optimization excluded from savings reporting. **Scope note (2026-10-06):** that pipeline-level continuation is owned by the pipeline composition layer, which does not exist in P0; EXE-P0.3.B implements the T1.1 stage contract only and does not claim the pipeline continuation | None yet | `EC-014` — OUT OF SCOPE for B (HD-CG-P0.3-13; `SOURCE-GAP-EXECPLAN-19`) | No-op output (no content reduction and no transformation claim); token counts deterministic and equal; original input returned verbatim on fallback. The 2–15% benefit of `architecture.md` §23 is NOT claimed as realized or validated | Passing unit tests |
| **C — Integration** | Wired as the first T1-series stage Prompt Assembler (Capability 5) will consume. **Scope note (2026-10-07):** realized as "consumable through the public API, demonstrated by a test-tree stub downstream consumer in a separate package"; this is NOT pipeline wiring, and the Prompt Assembler itself is Capability 5 (HDR resolved in-session 2026-10-07: consumer contract = existing INTF-072 SanitizerOutput) | `control_plane/pipeline/t1_context/sanitizer/` public API | Integration test with a stub downstream consumer | N/A | None | None | Public API stable for Capability 5 to call | Integration test passing |
| **D — Observability** | Cite the `tokens.*` field names as named in `architecture.md` §23 (Sanitization row, line ~1959) and §27.1 (ledger field names) — NOT `observability.md`, which does not define them (its metric contract is `control_plane.tokens.*`, §7). Logged as **fields only, never emitted as metrics**: a P0 decision, INFERRED from `interfaces.md` §44.5, which adds no dedicated metric for the RESTORE_ORIGINAL fallback. **Human decisions (2026-10-07, in session):** success → exactly one INFO line, local event name `SANITIZER_COMPLETED` (a local implementation choice, not a frozen corpus event); normalization fallback → exactly one WARNING, `SANITIZER_FALLBACK_RESTORE_ORIGINAL`, and no INFO on that call; token-counter failure → **no T1.1 log** (T1.1 returns no result), accepted as a documented P0 exception with no counter-failure event invented; `tokens.removed_by_sanitizer` is NOT emitted (derivation undefined in the corpus). OptimizationSpan (`conventions.md` §17.1) is NOT implemented in P0 — `span_id` is a per-line UUID and must not be read as a real span; registered as `SOURCE-GAP-EXECPLAN-29` (documented non-blocking P0 gap). | Structured log output (interim sink, `SOURCE-GAP-EXECPLAN-01`) | Log-format check | N/A | None | None | Success → one INFO `SANITIZER_COMPLETED` (fields `tokens.raw_input`, `tokens.sanitized`, `counter_id`, `counter_version`); fallback → one WARNING only; counter failure → no T1.1 line (P0 exception); no user input text logged | Sample log output (recorded in the D commit report) |
| **E — Security/Governance** | T1.1 normalization failure is fail-open RESTORE_ORIGINAL (see capability-level disposition above, HD-CG-P0.3-01); a token-counter failure is not RESTORE_ORIGINAL and produces no `SanitizerOutput` at the contract boundary (HD-CG-P0.3-18); the pipeline continues under EC-114 with the pre-stage representation (HD-CG-P0.3-19); screening-unavailable CIS behavior is fail-closed but is **out of scope** for this capability and not implemented here | Same as B | Unit test: a sanitizer normalization failure returns the original input verbatim (RESTORE_ORIGINAL) and emits the authorized structured WARNING (`event_type = SANITIZER_FALLBACK_RESTORE_ORIGINAL`, HD-CG-P0.3-15); the original is never altered | Unit test: simulated internal failure returns the original input byte-for-byte unchanged, with no normalized or partially normalized output | None | `EC-014` — OUT OF SCOPE for B (HD-CG-P0.3-13; `SOURCE-GAP-EXECPLAN-19`) | No path exists where a failed normalization produces an altered output, and no path exists where CIS screening is implied to have run | Passing test |
| **F — Quality Validation** | `NOT APPLICABLE` at this sub-phase — no `QG-NNN` dimension gates raw normalization; correctness is verified by B's own tests | — | — | — | — | — | — | — |
| **G — Scenario Validation** | No dedicated `SCN-*` scenario was found isolating the Sanitizer specifically during this document's own targeted search of `edge-cases.md` — recorded as `NO DEDICATED SCENARIO`, honestly, not force-fit to `EC-057`/CIS-adjacent entries which govern *externally-sourced* content, a distinct concern from end-user input sanitization (`security.md` §12.2, cited: "already separately covered by the Sanitizer") | — | — | — | — | — | — | — |
| **H — Failure/Recovery** | Fail-open RESTORE_ORIGINAL for T1.1 normalization (capability-level disposition, restated; HD-CG-P0.3-01); token-counter failure produces no contract result (HD-CG-P0.3-18), and the pipeline continues under EC-114 with the pre-stage representation, not a request rejection (HD-CG-P0.3-19). CIS screening-unavailable fail-closed (`REJECT`/`QUARANTINE`, `architecture.md` §47.2.5) is a separate component and out of Capability 3 scope | Same as B | Unit test above (E) doubles as this test | — | None | `EC-014` — OUT OF SCOPE for B (HD-CG-P0.3-13; `SOURCE-GAP-EXECPLAN-19`) | Failure never produces an altered output; CIS is not implied by T1.1 | — |
| **Capability Gate** | §18.10 | — | — | — | — | — | — | — |

---

### 18.7 Capability 4 — Context Policy

| Field | Value |
|---|---|
| **Working label** | `EXE-P0.4` |
| **Objective** | Define the budget/policy substrate that T1-series consumers (and, in this slice, Prompt Assembler and Output Controls) read |
| **Sources** | `implementation-plan.md` §8.3 (sequencing table row); `architecture.md` §36 (named in the P0 list, no dedicated subsection — verified directly, §9's honest note); `conventions.md` §2.1's `policy/` package (INTF §20, cited) |
| **Requirements covered** | Cited only via the P0 item list (`architecture.md` §36) — no dedicated `OBJ`/`AC` traces to "Context Policy" by name in `requirements-traceability.md` beyond the general P0-substrate framing |
| **Architecture components** | None dedicated — this capability's shape is derived, not directly specified (§9's honest note, restated) |
| **Interfaces/contracts** | `interfaces.md` §20's `OptimizationPolicy` (cited, exact fields to be verified at Sub-phase A against the live file, not assumed here) |
| **Dependencies** | Token Accounting (Capability 1) — for budget enforcement |
| **Preconditions** | Capability 1's Capability Gate closed |
| **Package/module responsibility** | `control_plane/policy/context_policy/` (proposed, §9 — confirm at Sub-phase A) |
| **Security/Governance disposition** | Policy reads must never be overridden by an optimization decision — `security.md`'s precedence model (Security/Authorization/Policy above Optimization Benefit) applies even though this capability itself is not a `GSP-NNN` component |
| **ADR dependency** | None |
| **Downstream impact** | Prompt Assembler (Capability 5) depends on this capability |
| **Blocking status (per IRG)** | Non-blocking — unconditionally `READY` |

#### Sub-phase table

| Sub-phase | Deliverable | Files/Modules | Tests | Failure-Path Test | Benchmark Requirement | Edge Cases | Definition of Done | Expected Evidence |
|---|---|---|---|---|---|---|---|---|
| **A — Contract & Design** | Grep `interfaces.md` §20 directly for `OptimizationPolicy`'s exact fields before writing any code; confirm package placement (§9) | `control_plane/policy/context_policy/` schema notes | Schema-conformance review against the live `interfaces.md` file | N/A | None | None | Package location and schema fields verified, not assumed from this document's own citation | Design note quoting the verified `interfaces.md` §20 fields |
| **B — Minimal Implementation** | **Scope note (2026-10-07, human decision HD-CG-P0.4-02):** no `PolicyStore`/retrieval contract exists in any source (`interfaces.md` §20 defines only the `OptimizationPolicy` schema and the `PolicyEnforcer` interface, which takes a policy as a parameter and never fetches one; §39's persistent-store table names only audit/cost storage, not policy). B therefore accepts an already-resolved `OptimizationPolicy` as a parameter; no storage/lookup component is built. Persistence/retrieval is deferred to a future, explicitly out-of-scope decision (`SOURCE-GAP-EXECPLAN-32`). Budget-enforcement hook consuming Capability 1's ledger | `control_plane/policy/context_policy/` | Unit tests: enforcement correctness given a supplied policy, budget-limit enforcement | Unit test: an unreadable/missing policy defaults to the most conservative configured behavior, never an unconstrained default (HD-CG-P0.4-01; see the H row and `CONTRA-EXECPLAN-02`) | None yet | None | Policy substrate consumable and budget-aware, at the narrowed scope above | Passing unit tests |
| **C — Integration** | Wired for Prompt Assembler (Capability 5) and Output Controls (Capability 6) to consume | Public read API | Integration test with a stub consumer | N/A | None | None | Public API stable | Integration test passing |
| **D — Observability** | Cite existing policy-adjacent metrics where named; otherwise structured log output only | Structured log output (interim sink) | Log-format check | N/A | None | None | One log line per policy resolution | Sample log output |
| **E — Security/Governance** | Policy is never overridden by an optimization signal (capability-level disposition) | Same as B | Unit test: an optimization-favorable signal cannot alter a policy decision | Unit test: forcing a favorable optimization signal does not change the policy outcome | None | None | No override path exists | Passing test |
| **F — Quality Validation** | `NOT APPLICABLE` — policy resolution has no `QG-NNN` dimension at this sub-phase; correctness is B's own test scope | — | — | — | — | — | — | — |
| **G — Scenario Validation** | `NO DEDICATED SCENARIO` — no `SCN-*` entry isolates "Context Policy" as this document's own targeted search found; recorded honestly | — | — | — | — | — | — | — |
| **H — Failure/Recovery** | An unreadable policy defaults conservatively, never permissively (fail-closed for the policy-resolution decision, consistent with §3's precedence discipline). **Human decision HD-CG-P0.4-01 (2026-10-07):** `edge-cases.md` EC-060 ("Return default (permissive) policy on fetch failure") conflicts with this row; conservative/fail-closed governs for Capability 4, consistent with root `CLAUDE.md` rule 2 (fail-closed on security) and this row's own pre-existing text. EC-060 is not edited (frozen) and is recorded as an accepted documented exception, not silently overridden (`CONTRA-EXECPLAN-02`) | Same as B | **Correction (2026-10-07, Verifier finding):** satisfied by B's own `nullPolicy_isConservativelyDenied_notPermissive` test (`PolicyBudgetEnforcerTest`), not literally "E's test" — Sub-phase E has not been executed. **Further correction (2026-10-07, EXE-P0.4.H verification pass):** Sub-phase E is now executed (`d728a08`); this disposition is unaffected — E's tests characterize a different invariant (optimization-signal override-independence, `security.md` §4) from H's own (fail-closed on an unreadable policy, `edge-cases.md` EC-060/`CONTRA-EXECPLAN-02`), so B's test remains the correct, and only, evidence for this row. | — | None | `EC-060` (conflict recorded, not resolved by editing the frozen source; see `CONTRA-EXECPLAN-02`) | — | — |
| **Capability Gate** | §18.10 | — | — | — | — | — | — | — |

---

### 18.8 Capability 5 — Prompt Assembler

| Field | Value |
|---|---|
| **Working label** | `EXE-P0.5` |
| **Objective** | Assemble the final prompt other P1+ techniques will later modify/compress, with cache-stable prefixes and provider-neutral construction |
| **Sources** | `implementation-plan.md` §8.3 (sequencing table row); `architecture.md` §12.2 (Prompt Assembler); `security.md` (§2941-adjacent citation: "Section 12.2 Prompt Assembler preserves security instructions," `SEC-001`) |
| **Requirements covered** | `SEC-001` (preserve security instructions through assembly) |
| **Architecture components** | Prompt Assembler, `architecture.md` §12.2 |
| **Interfaces/contracts** | `provider_hints: map<string, any>` opacity contract (`interfaces.md`, cited); no provider-specific field permitted in any schema this capability touches (root `CLAUDE.md` rule 1) |
| **Dependencies** | Context Policy (Capability 4), Sanitizer (Capability 3) |
| **Preconditions** | Capabilities 3 and 4's Capability Gates closed |
| **Package/module responsibility** | `control_plane/prompt_assembler/` (proposed, §9 — confirm at Sub-phase A) |
| **Security/Governance disposition** | Must preserve security-classified instructions through assembly without exception (`SEC-001`, root `CLAUDE.md` rule 6) — this is a hard, non-negotiable invariant, not a configurable policy |
| **ADR dependency** | `ADR-0005` (provider-adapter pattern) cited only for the eventual internal adapter structure, not the fixed `provider_hints` contract this capability actually consumes — **moot for this capability's own build**, per `implementation-readiness-gate.md` §9's own finding |
| **Downstream impact** | None further in this slice (last request-path capability before the model call, which is out of scope) |
| **Blocking status (per IRG)** | Non-blocking — unconditionally `READY` |

#### Sub-phase table

| Sub-phase | Deliverable | Files/Modules | Tests | Failure-Path Test | Benchmark Requirement | Edge Cases | Definition of Done | Expected Evidence |
|---|---|---|---|---|---|---|---|---|
| **A — Contract & Design** | Cite §12.2's assembly contract and the `provider_hints` opacity rule as-is; confirm package placement (§9) | `control_plane/prompt_assembler/` schema notes | Schema-conformance review | N/A | None | None | No provider-specific field designed into any schema | Design note |
| **B — Minimal Implementation** | **Scope note (2026-10-07, human decisions HD-CG-P0.5-01 to -04):** no `interfaces.md` schema exists for a "final prompt"/"assembly ledger" (`architecture.md` §12.2's own stated responsibility); B produces a minimal, locally-scoped `AssembledPrompt` type carrying only the three §12.2 structural regions plus a final token count — the "assembly ledger" responsibility is deferred, disclosed (`SOURCE-GAP-EXECPLAN-36`), not invented. B accepts an already-computed `BudgetEnforcementResult` as a parameter (never calls `PolicyBudgetEnforcer` itself, mirroring HD-CG-P0.4-02's own pattern); a non-compliant result is not enforced by this unit (that gate already exists at Capability 4 — avoids duplicating it). "Include only approved context"/"policy-bounded context" is vacuously satisfied at P0 scope: no retrieval/memory layer exists anywhere in P0 (`CORE-GAP-01`), so the SEMI-STABLE REGION is always empty; B assembles only the sanitized user input (VOLATILE SUFFIX) and system/developer instructions (CACHEABLE PREFIX). **Correction (2026-10-07, Reviewer/Verifier/Architect convergent finding):** two further §12.2 responsibilities ("Select intent-specific instructions"; "tool definitions," one of CACHEABLE PREFIX's listed contents) were initially left undisclosed; both are vacuously satisfied for the same `CORE-GAP-01` reason as HD-CG-P0.5-04 (no intent-classification component or tool-schema type exists anywhere in P0) and are now disclosed explicitly in `PromptAssembler`'s own Javadoc, not registered under a new gap ID. A second, independently-found correction: an earlier draft appended VOLATILE-stability instruction content (e.g. "current task state") *before* the sanitized user input in the VOLATILE/DYNAMIC SUFFIX, contradicting §12.2's own listed order ("current user request, ..., current task state") and this unit's own stated ordering principle for the CACHEABLE PREFIX region; fixed before commit — the sanitized user input now always leads that region. Assemble sanitized input + policy-bounded context into a final prompt, cache-stable-prefix-first (`architecture.md` §12.2's own stated intent, cited) | `control_plane/prompt_assembler/` | Unit tests: assembly correctness, security-instruction preservation, cache-stable-prefix ordering | Unit test: a missing/failed upstream Sanitizer input blocks assembly rather than assembling with a silently-defaulted gap (narrowed from the original "Sanitizer or Context Policy" text by HD-CG-P0.5-03 — budget non-compliance is not this unit's failure path) | None yet | None | Assembled prompt correct for a representative input set; security instructions verifiably present in output | Passing unit tests |
| **C — Integration** | Wired to consume Capability 3's and Capability 4's public APIs | Integration test | Integration test with both real upstream capabilities (not stubs, since both already exist by this point in the sequence) | N/A | None | None | End-to-end assembly from sanitized input + policy through to final prompt | Integration test passing |
| **D — Observability** | Cite existing pipeline stage-level metrics | Structured log output (interim sink) | Log-format check | N/A | None | None | One log line per assembly call | Sample log output |
| **E — Security/Governance** | Security-classified content never dropped/reordered out of the assembled prompt (root `CLAUDE.md` rule 6, `SEC-001`) | Same as B | Unit test: a security-classified test fixture survives assembly verbatim, regardless of assembly-ordering optimization | Unit test: forcing a cache-stable-prefix reordering does not alter or drop the security-classified segment's content | None | None | No assembly path can drop or reorder-away a security-classified segment's content | Passing test |
| **F — Quality Validation** | `NOT APPLICABLE` at P0 scope — no `QG-NNN` dimension gates raw assembly yet (compression/semantic-equivalence concerns are P1+); correctness verified by B/E's own tests | — | — | — | — | — | — | — |
| **G — Scenario Validation** | `NO DEDICATED SCENARIO` for Prompt Assembler construction itself — this document's own targeted search found none; `SEC-001`'s own validating evidence (cited in `security.md`) concerns the general instruction-preservation invariant, not this capability's construction specifically | — | — | — | — | — | — | — |
| **H — Failure/Recovery** | An assembly failure falls back to the unoptimized/simplest correct assembly (ordering optimization is fail-open) but never drops a security-classified segment (fail-closed for that specific case, per E) | Same as B/E | Same tests as B/E cover this | — | None | None | — | — |
| **Capability Gate** | §18.10 | — | — | — | — | — | — | — |

---

### 18.9 Capability 6 — Output Controls

| Field | Value |
|---|---|
| **Working label** | `EXE-P0.6` |
| **Objective** | Symmetric to Prompt Assembler on the output side — enforce output schema/length controls before a response returns to the caller |
| **Sources** | `implementation-plan.md` §8.3 (sequencing table row); `architecture.md` §12.3 (Output Schema Selector), §12.4 (Output Length Controller) |
| **Requirements covered** | Cited via the P0 item list (`architecture.md` §36); `TECH-017`/`018` are the P1-tier full elaboration of output schema/length control — this capability's own P0 scope is the minimal enforcement substrate those later techniques build on |
| **Architecture components** | Output Schema Selector (§12.3), Output Length Controller (§12.4) |
| **Interfaces/contracts** | Output schema/length contract (`architecture.md` §12.3–12.4, cited) |
| **Dependencies** | Token Accounting (Capability 1) |
| **Preconditions** | Capability 1's Capability Gate closed |
| **Package/module responsibility** | `control_plane/output_controls/` (proposed, §9 — confirm at Sub-phase A) |
| **Security/Governance disposition** | Output validation is not itself a security gate, but malformed/unvalidated output must never be treated as if it passed schema validation (fail-closed on the *validation claim*, symmetric to Capability 2's Sub-phase H disposition) |
| **ADR dependency** | None |
| **Downstream impact** | None further in this slice |
| **Blocking status (per IRG)** | Non-blocking — unconditionally `READY` |

#### Sub-phase table

| Sub-phase | Deliverable | Files/Modules | Tests | Failure-Path Test | Benchmark Requirement | Edge Cases | Definition of Done | Expected Evidence |
|---|---|---|---|---|---|---|---|---|
| **A — Contract & Design** | Cite §12.3–12.4's output schema/length contract as-is; confirm package placement (§9) | `control_plane/output_controls/` schema notes | Schema-conformance review | N/A | None | None | No new schema invented | Design note |
| **B — Minimal Implementation** | **Scope note (2026-10-08, human decisions HD-CG-P0.6-01 to -05):** no `interfaces.md`/`core/schemas/` type represents "a response" for this capability; B operates on a minimal, locally-scoped output-controls type, not `interfaces.md` §7.2's `LLMInvocationResult` (a provider-adapter-boundary type, HD-CG-P0.6-01). B accepts an already-resolved output-structure/schema choice as an input parameter — §12.3's intent-based selection is not performed by this unit, since `ControlPlaneRequest` has no intent-classification field (`CORE-GAP-01`-shaped; deferred, `SOURCE-GAP-EXECPLAN-37`, HD-CG-P0.6-02). The accepted schema parameter takes the smallest workable representation — a required-field-name + type-check list, explicitly not a full JSON Schema validator (HD-CG-P0.6-05). Length enforcement is narrowed to whole-response truncation against the existing `BudgetConstraints.maxOutputTokens` field when present, not §12.4's undefined field-level per-named-field budgets (deferred, `SOURCE-GAP-EXECPLAN-38`, HD-CG-P0.6-03). A schema-fail/malformed-response result raises a new unit-local exception, never a new `core.errors.ControlPlaneError` code (HD-CG-P0.6-04). Schema validation + length enforcement on a response | `control_plane/output_controls/` | Unit tests: schema-pass case, schema-fail case, length-truncation case | Unit test: a malformed response is rejected/flagged, never silently passed through as valid | None yet | None | Correct pass/fail/truncation behavior for a representative response set | Passing unit tests |
| **C — Integration** | Wired to consume Capability 1's ledger for cost/length accounting | Integration test with a stub or real upstream ledger | N/A | None | None | Public API stable | Integration test passing |
| **D — Observability** | **Scope note (2026-10-08, human decisions HD-CG-P0.6-06a/b/d):** `OutputController.enforce()`'s signature is changed to add plain `String requestId, String tenantId` parameters (HD-CG-P0.6-06b), with `OutputControllerTest`/`OutputControllerIntegrationTest` updated accordingly (HD-CG-P0.6-06a) rather than an additive overload that would leave a legacy path permanently unlogged. Two distinct event types — `OUTPUT_VALIDATED` (INFO, not truncated) and `OUTPUT_TRUNCATED` (WARNING, truncated) — are emitted (HD-CG-P0.6-06d), `component_id=OUTPUT-CONTROLLER` (no canonical architecture ID exists for this capability, mirroring `PROMPT-ASSEMBLER`/`CONTEXT-POLICY`). Cite existing output-related metrics (token output fields, §27.1) | Structured log output (interim sink) | Log-format check | N/A | None | None | One log line per validation call | Sample log output |
| **E — Security/Governance** | **Scope note (2026-10-08, Architect pre-flight finding):** this row's own cells use a qualified formulation throughout ("without an explicit, auditable rule" / "never silently truncated away" / "no truncation path drops... silently") except the Failure-Path Test cell, whose isolated wording ("does not drop a security-classified segment") omits the qualifier. Resolved by the weight of the other three cells, `edge-cases.md` EC-050's own Expected Behavior item 1 ("Output schema truncation must be detected and logged," not "must never occur"), and `architecture.md` §12.4's own text (which permits marked truncation): a security-classified-shaped segment may be truncated away under budget pressure, but only through the already-built, already-logged (`OUTPUT_TRUNCATED`, `EXE-P0.6.D`), `truncated=true`-marked path — never silently. Full, unconditional preservation under any budget would need a presently-nonexistent per-content security-classification marker on `CandidateOutput` and remains out of scope, registered under the already-open `SOURCE-GAP-EXECPLAN-39`. No security-classified content is stripped by length truncation without an explicit, auditable rule (root `CLAUDE.md` rule 6, applied symmetrically to output as it is to input in Capability 5) | Same as B | Unit test: a security-classified segment in a test response is never silently truncated away | Unit test: forcing aggressive length control does not drop a security-classified segment | None | `EC-050` (Output Schema Truncates Required Information), `EC-051` (Output Length Control Cuts Code Mid-Statement) — corrected from "None"; both are HIGH-severity, both directly on point, and `EC-050`'s own worked scenario is literally "a critical security warning" removed by truncation | No truncation path drops security-classified content silently | Passing test |
| **F — Quality Validation** | `NOT APPLICABLE` at P0 scope — schema/length enforcement is deterministic, not a `QG-NNN`-gated judgment call at this sub-phase (full `QG-005` Schema Compliance elaboration is P1+'s `TECH-017`/`018` territory) | — | — | — | — | — | — | — |
| **G — Scenario Validation** | `NO DEDICATED SCENARIO` for this capability's P0 construction — `quality-gates.md` §5 itself records `QG-005` as having no dedicated `SCN-QUAL-*` scenario either, consistent with this finding | — | — | — | — | — | — | — |
| **H — Failure/Recovery** | A validation-infrastructure failure never defaults to "passed" (fail-closed on the validation claim, symmetric to Capability 2) | Same as B/E | Same tests cover this | — | None | None | — | — |
| **Capability Gate** | §18.10 | — | — | — | — | — | — | — |

---

### 18.10 Capability Gate Model (shared question set, answered per capability at Mode B execution time)

Per `implementation-plan.md` §18, restated as the exact question set every capability's Capability Gate must answer when Mode B reaches it — not pre-answered here, since the answers depend on actual Sub-phase B–H evidence Mode B produces:

| Question | Answered by |
|---|---|
| Entry Criteria — what must exist before implementation begins? | The capability's own Dependencies/Preconditions fields above |
| Implementation Completion — what must be built? | Sub-phase B |
| Integration Completion — what must integrate successfully? | Sub-phase C |
| Security/Governance Completion — what must be proven? | Sub-phase E |
| Quality Completion — what quality requirements must pass? | Sub-phase F |
| Scenario Completion — which scenarios validate it? | Sub-phase G |
| Failure/Recovery Completion — which failure modes must be validated? | Sub-phase H |
| Exit Criteria — what allows the next dependent capability to begin? | The next capability's own Dependencies field naming this one |
| Blocking Conditions — what prevents promotion? | Any Sub-phase E/F/G/H item stated but not yet satisfied at Mode B execution time |

A Capability Gate is a build/validation gate, never a claim of production readiness — restated here because it is the single most consequential distinction in this document, per `implementation-plan.md`'s own emphasis.

**The Capability Gate is a separate post-lifecycle review and promotion gate, not a lifecycle sub-phase.** Sub-phase H is the final implementation lifecycle sub-phase — it is independently verified, committed, and approved exactly like every other A–H sub-phase (§18.2). Only after that approval is the Capability Gate conducted: a review of the question set above against the evidence Sub-phases B–H actually produced. The Gate does not implement code, does not produce a new `EXE-P0.<n>.<letter>` unit, and receives no implementation commit of its own (§18.2, restated: 48 such units exist across the six capabilities, not 54). Explicit human approval of the Gate is nonetheless required, as its own distinct checkpoint, before Mode B may begin the next capability's Sub-phase A — passing H is necessary but not sufficient, and a closed gate is a promotion decision, not an automatic pass-through:

**v1.0.4 — three-stage model (§18.12, §18.11.6):** the Gate now has two layers of its own, on top of H's own two-stage checkpoint. The authoritative sequence is:

```
Sub-phase H
   ↓
AI Verification of H                 (§18.12 — verdict must be acceptable)
   ↓
Human Approval of H                  (Approve EXE-P0.n.H)
   ↓
Capability Gate Review               (the question set above, against B–H evidence)
   ↓
AI Gate Verification                 (AI CAPABILITY GATE VERIFICATION: PASS / BLOCKED)
   ↓
Human Gate Approval                  (Approve CAPABILITY-GATE P0.n — valid only after an AI PASS; no commit)
   ↓
Next Capability A                    (still requires its own explicit Execute EXE-P0.(n+1).A)
```

Units executed before v1.0.4 (single-stage human approval only) are not retroactively re-executed; the AI Gate Verification for their capability re-examines their evidence as part of the Gate review, and any unit whose evidence does not hold up is treated as a Blocking Condition (§18.14).

**v1.0.11 — Capability Gate P0.2: explicit deferral of live Path A measurement (§18.14.8).** `EXE-P0.2.B` is a contract-level unit that proves acquisition and failure paths against a labelled test-fixture ledger entry (§18.5 B row). No unit in the P0 plan produces a live, `verified = true` Path A ledger entry before Gate P0.2: `REM-P0.2.B-03` is a registered design unit and is not a prerequisite of `EXE-P0.2.B` (`SOURCE-GAP-EXECPLAN-11`, `-12`, `-15`). Therefore, at the Gate P0.2 review: (1) the Gate review and the `AI CAPABILITY GATE VERIFICATION` report must state, in these words, "Live Path A end-to-end baseline measurement: NOT DEMONSTRATED — explicitly deferred (§18.14.8)."; (2) a passing `EXE-P0.2.B`, `EXE-P0.2.H` or Gate P0.2 must not be described, in any report, commit message, runbook or status document, as evidence that a live baseline measurement, a live Path A vs Path B comparison or any savings figure exists; (3) the deferral is an explicit recorded item, not a Blocking Condition (the Blocking Conditions above concern Sub-phase E/F/G/H items): it neither blocks the Gate nor is satisfied by it; (4) only a later, user-directed correction that records a completed live producer, with its approved units, may lift it. Approval of Gate P0.2 therefore approves the contract-level substrate only.

If the Gate finds a Blocking Condition unmet, promotion to the next capability is denied until it is addressed — this is a promotion decision, not a code rollback (§37): every A–H commit remains individually revertible, but the Gate has no commit of its own to revert.

**v1.1.0 clarification (§18.20):** under continuous execution, the Capability Gate remains the sole human boundary separating one Capability from the next — this is unchanged. When a §18.20 authorized path runs through H, the path's boundary approval (§18.20.G) coincides with this Gate's Human Gate Approval, which then reviews every path-internal unit's evidence alongside H's own, extending this section's existing whole-capability review pattern rather than replacing it. Gate approval never itself authorizes the next Capability's Sub-phase A (§18.20.E, §18.20.M) — that still requires its own explicit `Execute EXE-P0.(n+1).A`, unchanged from §18.11.6 below.

### 18.11 Claude Code Mode B Execution Command Protocol

This section makes §18.2's and §18.10's approval discipline operational: the exact commands a human operator issues to a Claude Code session, the exact response format Claude Code returns, and the exact state transitions permitted between them. It adds no new scope, technology, requirement, or sequencing content — it is a command-syntax and reporting-format clarification of the model already established above.

#### 18.11.1 Mode B is strictly user-command-driven

Mode B never begins or advances on its own. The user explicitly issues the command for every atomic unit; Claude Code never infers authorization for the next unit from anything that happened during the current one. In particular, none of the following — individually or in combination — constitute authorization to proceed: all tests passing, a clean `git status`, a successful commit, a closed Capability Gate, or the absence of an objection from the user. The only thing that authorizes starting an execution unit is an explicit user command naming that unit (§18.11.2, §18.11.4).

**v1.1.0 qualification (§18.20):** the explicit human `Execute` command remains the sole event that opens authorization — this is unchanged. What one such command authorizes is redefined, not weakened: per §18.20, naming one unit opens a path-scoped authorization covering that unit and every remaining sub-phase of its Capability, through that Capability's own Gate, never a different Capability. Nothing in this subsection's list of non-authorizing signals (passing tests, clean status, successful commit, closed Gate, absence of objection) is altered — none of them ever expands what is authorized; only an explicit human `Execute` does, exactly as stated above.

#### 18.11.2 Canonical execution command syntax

```
Execute EXE-P0.<n>.<letter>
```

Examples for Capability 1:

```
Execute EXE-P0.1.A
Execute EXE-P0.1.B
Execute EXE-P0.1.C
Execute EXE-P0.1.D
Execute EXE-P0.1.E
Execute EXE-P0.1.F
Execute EXE-P0.1.G
Execute EXE-P0.1.H
```

The same pattern applies unchanged for Capabilities 2 through 6 (`EXE-P0.2.A`…`EXE-P0.6.H`).

For approvals:

```
Approve EXE-P0.<n>.<letter>
```

For Capability Gates:

```
Approve CAPABILITY-GATE P0.<n>
```

For Gate review:

```
Review CAPABILITY-GATE P0.<n>
```

(History-specific remediation units use the same pattern with their own IDs — `Execute REM-P0.1.A-0N` / `Approve REM-P0.1.A-0N`, §18.14.)

**The canonical `Execute EXE-P0.<n>.<letter>` syntax is mandatory for Mode B execution. Do not use `Execute P0.<n>` as an execution command.** No capability-only command resolves, dynamically or otherwise, to any sub-phase depending on execution history; Claude Code treats such a command as ambiguous under §18.11.9 and asks for the canonical unit ID instead of executing anything.

*Historical behavior superseded by the canonical command protocol (v1.0.3–v1.0.4 only; not an active rule):* earlier versions allowed a capability-level shorthand (`Execute P0.1`) that resolved to one sub-phase. It was retired in v1.0.5 because its resolution depended on execution history and was therefore ambiguous.

**v1.1.0 authorization-semantics note (§18.20):** the canonical syntax above is unchanged. What issuing one such command authorizes is redefined by §18.20: naming `EXE-P0.<n>.<letter>` opens the bounded execution path consisting of that unit and every remaining not-yet-approved sub-phase of Capability `<n>`, through that Capability's own Gate — never Capability `<n>+1`. This applies from the migration point recorded at §18.20.O onward (`EXE-P0.2.C`); units executed before that point were, and remain, governed by this subsection's original one-unit-per-command meaning.

#### 18.11.3 Per-unit execution lifecycle

**Replaced in v1.0.4** by the two-stage lifecycle below (the v1.0.3 single-stage diagram — execute → commit → `### AWAITING APPROVAL` — is superseded; nothing in it is weakened, AI Verification is inserted before the human checkpoint):

```
USER
  |
  | Execute EXE-P0.n.X
  v
CLAUDE CODE
  |
  |-- Re-read the authoritative source sections
  |-- Verify prerequisite approval state
  |-- Execute ONLY EXE-P0.n.X
  |-- Run required tests/checks
  |-- Perform AI verification against:
  |      - execution-plan row
  |      - authoritative source contracts
  |      - requirements
  |      - architecture
  |      - security/governance
  |      - failure/recovery expectations
  |      - file-scope rules
  |      - git-scope rules
  |-- Produce AI VERIFICATION verdict
  |-- If PASS: create required implementation commit
  |-- Report evidence
  v
### AI VERIFIED — AWAITING HUMAN APPROVAL
  |
  | Claude Code STOPS
  |
USER
  |
  | Approve EXE-P0.n.X
  v
HUMAN APPROVED
  |
  | Claude Code may acknowledge approval
  |
NEXT EXPLICIT Execute EXE-P0.n.next-letter
```

The AI verification is a prerequisite to human approval. "If PASS" includes `PASS WITH DOCUMENTED NON-BLOCKING GAP`; a `NOT APPLICABLE` verdict produces no commit (§18.16); a `BLOCKED` verdict produces no commit and **no approval request** — the report ends with `### AI VERIFICATION BLOCKED` instead (§18.12.4). Where the prerequisite check itself fails (e.g. §18.15's guard), Claude Code writes no code at all and reports `AI VERIFICATION: BLOCKED` naming exactly which prerequisite is missing.

Claude Code stops after exactly one atomic unit every time. It does not continue to the next letter automatically, and it does not perform the Capability Gate automatically after `H` is approved (§18.11.6).

**v1.1.0 note (§18.20):** the diagram above (`Approve EXE-P0.n.X` → `HUMAN APPROVED` → next explicit `Execute`) is this subsection's original, still-governing model for every unit outside a §18.20 authorized path. For a unit inside such a path, this diagram's `### AI VERIFIED — AWAITING HUMAN APPROVAL` / `Approve EXE-P0.n.X` / `HUMAN APPROVED` sequence is replaced, for that unit only, by `### AI VERIFIED — CONTINUING` and automatic continuation, per §18.12.4 and §18.20.D–G; the sequence above still governs the path's boundary unit unchanged.

#### 18.11.4 Canonical approval command syntax

```
Approve EXE-P0.<n>.<letter>
```

Examples: `Approve EXE-P0.1.A`, `Approve EXE-P0.1.B`, … `Approve EXE-P0.1.H`.

Approving `H` authorizes moving to that capability's Capability Gate review — it does **not** itself close the gate. The gate has its own separate approval command:

```
Approve CAPABILITY-GATE P0.<n>
```

Example: `Approve CAPABILITY-GATE P0.1`. This closes the promotion gate for Capability 1 and authorizes (but does not itself trigger) the next capability's Sub-phase A — the next implementation command is still the separate, explicit `Execute EXE-P0.2.A` (§18.11.6). Claude Code never infers this transition.

#### 18.11.5 Required Claude Code response format

For every executed `EXE-P0.n.<letter>` unit, Claude Code's report must contain:

**Execution Header**
```
EXECUTED: EXE-P0.n.X
CAPABILITY: <name>
SUB-PHASE: <name>
```

**Implementation / Design Summary** — what was changed for this atomic unit, and nothing beyond it.

**Source Traceability** — the exact source documents and section references consulted (drawn from that capability's Sources field, §18.4–18.9, plus this unit's own row).

**Verification** — the commands/tests/checks actually executed and their results (§18.4–18.9's Tests/Failure-Path Test/Benchmark Requirement columns for this sub-phase).

**Git Evidence** — changed files; `git diff --stat`; the relevant `git status --short`; the commit hash; the commit message.

**Scope Compliance** — an explicit confirmation that: only the requested atomic unit was executed; no later sub-phase was executed; no other capability was executed; no upstream document was modified.

**AI Verification Report (v1.0.4, mandatory)** — the full §18.12.3 report, covering all nine verification dimensions and ending in exactly one `AI VERIFICATION:` verdict. The Verification/Git Evidence/Scope Compliance blocks above feed this report; they do not replace it.

**Approval Checkpoint (v1.0.4 — supersedes the v1.0.3 `### AWAITING APPROVAL` ending)** — only after an acceptable AI verdict, the report ends with exactly:

For A–G:
```
### AI VERIFIED — AWAITING HUMAN APPROVAL

AI VERIFICATION: PASS

Approve EXE-P0.n.X to continue.
```
For H:
```
### AI VERIFIED — AWAITING HUMAN APPROVAL

AI VERIFICATION: PASS

Approve EXE-P0.n.H to proceed to the Capability Gate.
```
(`AI VERIFICATION: PASS` in these blocks is replaced by `PASS WITH DOCUMENTED NON-BLOCKING GAP` or `NOT APPLICABLE` when that is the actual verdict — §18.12.2, §18.16.) If AI verification is blocked, the report instead ends with the §18.12.4 blocked block and **no approval request**. Claude Code does not perform the Capability Gate automatically after any of these.

**v1.1.0 pointer (§18.20):** for a unit inside a §18.20 authorized path (other than the path's boundary unit), the block above is replaced by the `### AI VERIFIED — CONTINUING` block defined at §18.12.4 — this subsection's blocks above are not duplicated here; they remain the governing text for every unit outside a §18.20 path and for a path's boundary unit.

#### 18.11.6 Capability Gate command protocol

After the user issues `Approve EXE-P0.n.H`, Claude Code may prepare and present the Capability Gate review — evaluating the question set already defined in §18.10 (Entry/Implementation/Integration/Security-Governance/Quality/Scenario/Failure-Recovery Completion, Exit Criteria, Blocking Conditions) against the evidence Sub-phases B–H actually produced — but must never treat the gate as automatically approved. If the Gate review is resumed in a later session (i.e. not in the same turn that received `Approve EXE-P0.n.H`), the operator triggers it with `Review CAPABILITY-GATE P0.n` — a review-only trigger that authorizes no implementation and no approval.

**v1.0.4 — two layers (§18.10):** the review now produces an explicit **AI Gate Verification** — Claude Code re-examines Entry Criteria, Implementation Completion, Integration Completion, Security/Governance Completion, Quality Completion, Scenario Completion, Failure/Recovery Completion, Exit Criteria, and Blocking Conditions against the actual commits, tests, and live sources (including any pre-v1.0.4 unit's evidence and any open §18.14 reconciliation finding) — followed by **Human Gate Approval**. The human command is valid only after the AI Gate Verification is satisfactory. The review is reported as:

If AI Gate Verification passes:

```
CAPABILITY GATE REVIEW: P0.n
AI CAPABILITY GATE VERIFICATION: PASS
STATUS: AWAITING HUMAN APPROVAL

Approve CAPABILITY-GATE P0.n
```

If blocked:

```
### CAPABILITY GATE BLOCKED

AI CAPABILITY GATE VERIFICATION: BLOCKED

Reason:
Required remediation:
No next capability may begin.
Human Gate Approval is not requested.
```

If the user then issues `Approve CAPABILITY-GATE P0.n` (§18.11.4) after an AI PASS, Claude Code reports:

```
CAPABILITY GATE APPROVED: P0.n
NEXT AUTHORIZED UNIT: EXE-P0.(n+1).A
```

but still waits for the separate, explicit command `Execute EXE-P0.(n+1).A` before doing anything further — the gate-approval report is informational, not an execution trigger. An `Approve CAPABILITY-GATE P0.n` issued while the AI Gate Verification is `BLOCKED` or has not yet been performed is not acted on; Claude Code reports that the Gate's AI verification is outstanding.

**v1.1.0 note (§18.20):** unchanged, absolutely — this is the one invariant §18.20.M restates rather than qualifies. Where a §18.20 authorized path runs through H, `Approve CAPABILITY-GATE P0.n` is also the path's boundary approval (§18.20.C, §18.20.G) and must enumerate every path-internal unit it covers; it still, in every case, only authorizes the next capability's Sub-phase A informationally, never triggers it.

#### 18.11.7 Full P0 operator reference sequence

The following is a complete human/operator reference sequence covering every atomic unit and every Capability Gate across all six in-scope capabilities. **This sequence is a reference for what commands exist and in what order they become valid — it is not a script to paste into Claude Code as a batch.** Commands are issued one at a time, only after the preceding checkpoint has actually been reviewed and approved; nothing here overrides §18.11.1's user-command-driven rule.

```
Execute EXE-P0.1.A
Approve EXE-P0.1.A

Execute EXE-P0.1.B
Approve EXE-P0.1.B

Execute EXE-P0.1.C
Approve EXE-P0.1.C

Execute EXE-P0.1.D
Approve EXE-P0.1.D

Execute EXE-P0.1.E
Approve EXE-P0.1.E

Execute EXE-P0.1.F
Approve EXE-P0.1.F

Execute EXE-P0.1.G
Approve EXE-P0.1.G

Execute EXE-P0.1.H
Approve EXE-P0.1.H

Approve CAPABILITY-GATE P0.1

Execute EXE-P0.2.A
Approve EXE-P0.2.A
... (same A–H, Gate pattern through EXE-P0.2.H)
Approve CAPABILITY-GATE P0.2

Execute EXE-P0.3.A
... (same pattern through EXE-P0.3.H)
Approve CAPABILITY-GATE P0.3

Execute EXE-P0.4.A
... (same pattern through EXE-P0.4.H)
Approve CAPABILITY-GATE P0.4

Execute EXE-P0.5.A
... (same pattern through EXE-P0.5.H)
Approve CAPABILITY-GATE P0.5

Execute EXE-P0.6.A
... (same pattern through EXE-P0.6.H)
Approve CAPABILITY-GATE P0.6
```

**v1.0.4 reading of this sequence:** between every `Execute` and its `Approve`, Claude Code's AI Verification (§18.12) runs automatically and must return an acceptable verdict — the operator never issues a separate `Verify` command, and never issues `Approve …` in response to a `### AI VERIFICATION BLOCKED` report. Between `Approve EXE-P0.n.H` and `Approve CAPABILITY-GATE P0.n`, the AI Gate Verification (§18.11.6) runs and must return `PASS`. For **this repository's actual execution history**, the idealized sequence above does not describe where execution currently stands; §18.18 gives the authoritative remaining sequence, including the remediation units §18.14 requires before `EXE-P0.2.B`.

**v1.1.0 note (§18.20):** for `EXE-P0.2.C` onward, and for every Capability from Capability 3 forward, this reference sequence's individual per-sub-phase `Execute`/`Approve` pairs are superseded by §18.20's path-scoped model: one `Execute` at a Capability's authorized starting unit opens automatic continuation through that Capability's remaining sub-phases to its Gate (§18.20.C–D), with `Approve` required only at the boundary (§18.20.G). This listing is retained as a reference for canonical command syntax and unit ordering (its own framing above), not as the current authorization model for `EXE-P0.2.C` onward.

#### 18.11.8 Command-state table

| State | Allowed next action |
|---|---|
| No active unit | User may issue `Execute EXE-P0.n.X` if that unit's own prerequisites are approved |
| Unit executing | Claude Code executes only that unit |
| Unit executed, AI verifying (v1.0.4) | Claude Code performs AI Verification (§18.12) — automatic, part of the same `Execute` command; no user command involved |
| AI verification blocked (v1.0.4) | No approval request is made; remediation must occur, then the unit is re-executed/re-verified on a new explicit `Execute` command (§18.17) |
| AI verified, awaiting human approval | User must issue `Approve EXE-P0.n.X` before anything else can happen |
| `H` approved | Capability Gate review and AI Gate Verification may occur (§18.11.6) |
| Gate AI-verified (`PASS`), awaiting human approval | User must issue `Approve CAPABILITY-GATE P0.n` |
| Gate approved | User may issue the next capability's `Execute EXE-P0.(n+1).A` |
| Gate blocked (AI Gate Verification `BLOCKED`) | No next capability may start and no Gate approval is requested until the blocking condition is addressed and the gate is re-reviewed |

**v1.1.1 qualification (§18.20; fixes a v1.1.0 drafting omission — this table did not previously receive the same cross-reference every other command-protocol section did).** The rows above are this subsection's original, still-governing model for every unit outside a §18.20 authorized path. Inside such a path: a PASS-class path-internal unit reaching "AI verified" produces `### AI VERIFIED — CONTINUING` and continues automatically, no `Approve` required; an N/A path-internal unit produces `### AI VERIFIED — CONTINUING (NOT APPLICABLE)` (§18.12.4, §18.20.R) and likewise continues automatically, no `Approve` required. Neither changes what `HUMAN APPROVED` means — a genuine boundary unit (Gate, or a §18.20.K stop) still follows the "AI verified, awaiting human approval → must issue `Approve`" row above exactly as written.

Claude Code never self-authorizes any transition in this table — every row's "allowed next action" column names a user command, never an automatic Claude Code action. The only automatic Claude Code transition is performing AI Verification on the unit or Gate it was just asked to execute or review; AI Verification is evidence, never authorization. The full per-unit state model is §18.17.

#### 18.11.9 Prohibited command interpretation

Claude Code must reject or stop on ambiguous natural-language instructions rather than guessing which unit(s) they mean, including but not limited to:

```
Execute P0.1
Implement P0.1
Complete Capability 1
Continue with P0
Finish P0.1
Implement everything ready
Proceed with the remaining steps
```

unless the user explicitly maps the request to one canonical `EXE-P0.<n>.<letter>` unit in the same instruction. None of these phrasings, on their own, authorizes executing more than one unit. The preferred operator command is always the canonical form (§18.11.2): `Execute EXE-P0.n.X`.

#### 18.11.10 Counts (restated, unchanged from §18.2)

6 capabilities × 8 lifecycle sub-phases (A–H) = **48** atomic `EXE-P0.<n>.<letter>` execution units, plus **6** Capability Gates (review/promotion checkpoints, no ID, no commit) = **54** total gated checkpoints. The Capability Gates are never described as atomic execution units.

#### 18.11.11 Commit rule (restated from §18.2/§18.10, clarified in v1.0.4)

```
One executable A–H sub-phase = one isolated implementation change-set.
Where that sub-phase produces implementation changes: one sub-phase = one implementation commit.
Where a sub-phase is genuinely NOT APPLICABLE and produces no implementation changes: no implementation commit.
Capability Gate = no implementation commit (review/promotion checkpoint only).
Remediation unit (§18.14) = one remediation commit per remediation unit that produces changes — never counted among the 48.
```

An implementation commit contains only the files its unit's row names (§18.12.1 G). It never includes personal editor configuration (e.g. `.vscode/`), `CLAUDE.md`, or progress/status documentation unless a source-backed row explicitly authorizes it (§18.16). No N/A checkpoint is ever represented by a fake or empty commit.

#### 18.11.12 No-automatic-chaining rule

Claude Code must stop after the requested atomic unit even when all tests pass, the commit succeeds, no blocking condition is found, or the user previously approved the broader capability in general terms. No completion signal, passing gate, or successful command result is ever interpreted as permission to execute the next unit — the only valid authorization is the next explicit `Execute EXE-P0.<n>.<letter>` (or `Approve …`) command from the user (§18.11.1). **v1.0.4:** this explicitly includes Claude Code's own `AI VERIFICATION: PASS` and `AI CAPABILITY GATE VERIFICATION: PASS` — neither is ever permission to continue (§18.12.5). Approval and the next execution are never combined into one command.

**SUPERSEDED BY §18.20 (v1.1.0), prospectively from `EXE-P0.2.C` onward.** The rule above is retained verbatim as the historical rule and remains the fully governing rule for every unit outside a §18.20 authorized path. §18.20's "NO UNAUTHORIZED CHAINING" (§18.20.P) is the authoritative current statement of this principle: it does not weaken the rule above — no test result, commit, AI Verification PASS, or closed Gate ever expands what is authorized, exactly as required here — it restates that exact boundary in path-scoped terms. The one difference is that a path opened under §18.20 by an explicit human `Execute` permits automatic continuation to the next unit strictly *within* that same path, which this subsection's original wording (predating §18.20) did not contemplate. See §18.20 for the current rule; this subsection's text above is not deleted and governs unchanged everywhere §18.20 does not apply.

### 18.12 AI Verification Protocol (v1.0.4)

From v1.0.4 onward, every atomic execution unit follows:

```
EXECUTE
   ↓
AI VERIFICATION
   ↓
AI VERDICT
   ↓
HUMAN REVIEW
   ↓
HUMAN APPROVAL
   ↓
NEXT EXPLICIT EXECUTE COMMAND
```

Human approval alone is not sufficient. AI verification alone is not sufficient. Both are required. The rationale: the v1.0.3 model relied entirely on the human operator to detect a unit that silently fell short of its row — exactly the failure `EXE-P0.2.B` exposed, where a precondition the plan asserted as satisfied (§18.5) had never been produced by any executed unit. An explicit, checklist-driven AI verification makes such gaps surface as a `BLOCKED` verdict *before* approval is requested, rather than depending on the operator to notice.

#### 18.12.1 AI Verification Checklist

For **every** `EXE-P0.n.X` (and every §18.14 remediation unit), Claude Code verifies all applicable dimensions below.

**A. Scope verification.** Confirm:

```
Only requested EXE-P0.n.X executed.
No later sub-phase executed.
No other capability executed.
No unrelated source files changed.
No upstream documentation modified.
```

**B. Source verification.** Re-read the live authoritative source sections named by that capability's Sources field (§18.4–18.9). Do not rely solely on the execution-plan text — prior units have found row claims inaccurate against the live corpus (e.g. `EXE-P0.1.G`'s "no dedicated scenario" claim). Confirm:

```
Source section exists.
Referenced contract exists.
Implementation matches source.
No invented schema/requirement was introduced.
```

**C. Requirement verification.** Verify each requirement listed for the capability/sub-phase (the capability header's Requirements covered field, plus the row's own Definition of Done). Report:

```
Requirement ID → satisfied / not satisfied / not applicable
```

**D. Architecture verification.** Verify the implementation respects: component boundary; package/module boundary (§8–§9, `conventions.md` §2.1); dependency direction (`conventions.md` §2.2 — `core/` depends on nothing else in `control_plane/`); provider neutrality (root `CLAUDE.md` rule 1); state ownership; tenant isolation (root `CLAUDE.md` rule 4); fail-open/fail-closed disposition (root `CLAUDE.md` rule 2, `conventions.md` §16.2).

**E. Test verification.** Run the tests/checks actually required by the sub-phase's Tests column. Do not claim a test passed unless it actually ran in this session. Report:

```
Command
Result
Relevant evidence
```

**F. Negative/failure-path verification.** Run the failure-path or negative test explicitly identified by the row's Failure-Path Test column, where applicable; state `N/A` with the row's own reason where the row says N/A.

**G. Git verification.** Verify:

```
git status --short
git diff --stat
git diff --name-only
```

and confirm that changed files belong to the requested unit. Where a commit is required:

```
git log -1 --oneline
```

and verify the commit contains only the intended scope (no `.vscode/`, `CLAUDE.md`, or other out-of-unit file — §18.16).

**H. Dependency/precondition verification.** Confirm all prerequisites are actually satisfied — by inspecting the repository and the approval record, not by trusting the plan's Preconditions text. This is especially important for `EXE-P0.2.B`, which must verify the shared core foundation really exists before implementing against it (§18.15).

**I. Source-gap verification.** If an execution exposes a missing contract or source gap:

```
AI VERIFICATION: BLOCKED
```

unless the plan explicitly classifies the gap as non-blocking (e.g. `SOURCE-GAP-EXECPLAN-01`–`03`, §38; `SOURCE-GAP-EVAL-01` for Capability 2) and the unit can proceed without inventing content — in which case the verdict is `PASS WITH DOCUMENTED NON-BLOCKING GAP`, naming the gap ID.

**K. Execution-assistance verification (v1.0.9, §18.19).** Evaluated before the final verdict; lettered K so that J, the final verdict, keeps its letter and no existing reference is renumbered. Confirm:

```
Only applicable skills/agents were used (§18.19.4 routing; minimum sufficient assistance).
No skill/agent modified any file (all are read-only); no out-of-scope file changed.
Specialist output was treated as evidence, not authority (§18.19.6).
No skill/agent authorized progression, approved anything, or invented a requirement/contract.
Every specialist finding is reflected in the report and resolved, documented non-blocking, or BLOCKED.
The final verdict is independently supported by the required evidence (dimensions A–I).
```

**J. Final AI verdict.** Conclude with exactly one of:

```
AI VERIFICATION: PASS
```

```
AI VERIFICATION: BLOCKED
```

```
AI VERIFICATION: NOT APPLICABLE
```

```
AI VERIFICATION: PASS WITH DOCUMENTED NON-BLOCKING GAP
```

**v1.1.0 note (§18.20):** these four verdict values are exhaustive and unchanged — §18.20 adds no fifth verdict. A PASS-class verdict (`PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`) here produces one of two different footers depending on whether the unit lies inside a §18.20 authorized path (§18.12.4): `### AI VERIFIED — AWAITING HUMAN APPROVAL` (unchanged) or, for a path-internal unit short of the path's boundary, the new `### AI VERIFIED — CONTINUING`. The footer choice is downstream of the verdict; it never changes what the verdict itself means. **v1.1.1 note (§18.20.R):** the same downstream-of-the-verdict principle applies to `NOT APPLICABLE` — it remains this list's third value, unchanged; inside a §18.20 path short of the boundary it produces the distinct `### AI VERIFIED — CONTINUING (NOT APPLICABLE)` footer (§18.12.4) rather than either of the PASS-class footers. Still exactly four verdicts; still no fifth.

#### 18.12.2 AI Verification Is Not Human Approval

**AI Verification** — Claude Code answers: *"Based on the authoritative sources, the execution-plan row, the actual changes, tests, and Git evidence, did this atomic unit satisfy its defined requirements?"* Possible outcomes: `AI VERIFICATION: PASS`, `AI VERIFICATION: BLOCKED`, `AI VERIFICATION: NOT APPLICABLE`, `AI VERIFICATION: PASS WITH DOCUMENTED NON-BLOCKING GAP`.

**Human Approval** — the user answers: *"I reviewed the AI verification and the evidence and authorize progression."* Canonical command:

```
Approve EXE-P0.n.X
```

The human approval must never be simulated by the AI. The user issues `Approve EXE-P0.n.X` only after reviewing the AI verification and the actual implementation evidence. Claude Code must not interpret `AI VERIFICATION: PASS` as human approval, and must not interpret a human approval of a previous unit as approval of the next unit.

#### 18.12.3 Mandatory AI Verification Report

For every atomic unit, Claude Code uses:

```
AI VERIFICATION REPORT

Execution Unit: EXE-P0.n.X
Capability: <name>
Sub-phase: <name>

1. Scope Verification:
2. Source Verification:
3. Requirement Verification:
4. Architecture Verification:
5. Test Verification:
6. Negative/Failure-Path Verification:
7. Git Verification:
8. Dependency/Precondition Verification:
9. Source-Gap Verification:
10. Execution-Assistance Verification:   (v1.0.9 — dimension K; assistance used / not applicable, and why)

AI VERIFICATION: PASS / BLOCKED / NOT APPLICABLE / PASS WITH DOCUMENTED NON-BLOCKING GAP

Blocking Issues:
<none or explicit issues>
```

Only after the AI verdict is satisfactory (`PASS`, `PASS WITH DOCUMENTED NON-BLOCKING GAP`, or — for a genuinely N/A row — `NOT APPLICABLE`) may Claude Code present the human approval checkpoint.

#### 18.12.4 Revised Human Approval Checkpoint

For A–G:

```
### AI VERIFIED — AWAITING HUMAN APPROVAL

AI VERIFICATION: PASS

Approve EXE-P0.n.X to continue.
```

For H:

```
### AI VERIFIED — AWAITING HUMAN APPROVAL

AI VERIFICATION: PASS

Approve EXE-P0.n.H to proceed to the Capability Gate.
```

If AI verification is blocked:

```
### AI VERIFICATION BLOCKED

AI VERIFICATION: BLOCKED

Reason:
Required remediation:

Human approval is NOT requested.
The next execution unit is NOT authorized.
```

A blocked AI verification must not be followed by an approval request. An `Approve EXE-P0.n.X` issued for a unit whose AI verification is `BLOCKED` is not acted on as progression; Claude Code reports that the unit is blocked and restates the required remediation.

**v1.1.0 — path-internal continuation footer (§18.20).** For a unit inside an execution path already opened under §18.20 — and only when the next sub-phase remains within that same path, i.e. this is not the path's boundary unit (§18.20.C, §18.20.K) — a PASS-class verdict produces this footer instead of the A–G/H blocks above:

```
### AI VERIFIED — CONTINUING

AI VERIFICATION: PASS

This unit is committed. Continuation to EXE-P0.n.<next-letter> occurs
automatically because this unit lies within the execution path opened by
Execute EXE-P0.n.<start-letter> under §18.20. This is NOT human approval
and does not authorize any unit outside that path.
```

(`AI VERIFICATION: PASS` above is replaced by `PASS WITH DOCUMENTED NON-BLOCKING GAP` when that is the actual verdict, exactly as for the blocks above.) At the path's boundary unit — the last sub-phase before its Capability Gate, or any unit at which a §18.20.K blocking condition applies — the footer reverts to `### AI VERIFIED — AWAITING HUMAN APPROVAL` above, and that approval request explicitly enumerates every unit the path covers since it opened or last resumed (§18.20.G). Outside a §18.20 path, this subsection's A–G/H blocks above apply unchanged to every unit, with no exception.

**v1.1.1 — path-internal N/A continuation footer (§18.20.R, HD-CE-17).** The `### AI VERIFIED — CONTINUING` block above is defined for, and remains limited to, a PASS-class verdict on a *committed* unit. It is never emitted for a `NOT APPLICABLE` verdict. For a unit inside a §18.20 path whose verdict is `AI VERIFICATION: NOT APPLICABLE` — and only when it is not the path's boundary unit — this distinct footer is emitted instead:

```
### AI VERIFIED — CONTINUING (NOT APPLICABLE)

AI VERIFICATION: NOT APPLICABLE

No implementation commit exists or is required for this unit. Continuation
to EXE-P0.n.<next-letter> occurs automatically because this unit lies
within the execution path opened by Execute EXE-P0.n.<start-letter> under
§18.20. This is NOT human approval, does not claim the unit was committed,
and does not authorize any unit outside that path.
```

This is not a fifth AI Verification verdict — the four verdicts of §18.12.1.J are unchanged and exhaustive; this is a footer/state indicating the continuation disposition for an already-reached `NOT APPLICABLE` verdict, exactly as `### AI VERIFIED — CONTINUING` is a footer/state for an already-reached PASS-class verdict. The two footers are never interchangeable: `CONTINUING` always implies a commit exists; `CONTINUING (NOT APPLICABLE)` always implies no commit exists (§18.16, unchanged). At the path's boundary unit, or wherever a §18.20.K condition applies, an N/A unit's footer reverts to `### AI VERIFIED — AWAITING HUMAN APPROVAL` (§18.16) exactly as outside a §18.20 path. Per §18.20.S/HD-CE-18/HD-CE-19, this footer — like ordinary `CONTINUING` — may satisfy a downstream guard whose purpose is only to confirm the predecessor sub-phase completed, but it never satisfies `HUMAN APPROVED`, human authorization, Capability Gate approval, boundary approval, or any guard specifically requiring human review.

#### 18.12.5 Critical Safety Rule for Mode B

> **Claude Code MUST NOT request human approval until its own AI Verification has completed and returned an acceptable verdict. Human approval is a second, independent authorization layer. AI verification is evidence; human approval is authorization. Neither substitutes for the other.**

> **Claude Code MUST NOT treat its own AI Verification PASS as permission to execute the next unit. Only the explicit human `Approve ...` command authorizes progression, and only a subsequent explicit `Execute ...` command authorizes implementation.**

**v1.1.1 qualification (§18.20; fixes a v1.1.0 drafting omission).** Both blockquotes above remain fully true as stated: no signal other than an explicit human `Approve …` ever *authorizes* anything, and only an explicit human `Execute …` ever *opens* authorization to implement. What they do not by themselves describe is continuation already inside an authorization a human has already granted: once a path is opened under §18.20 by such an `Execute` command, a path-internal unit's PASS-class or `NOT APPLICABLE` continuation (`### AI VERIFIED — CONTINUING` / `### AI VERIFIED — CONTINUING (NOT APPLICABLE)`, §18.12.4) is not a new authorization event and is not what these two rules govern — it is the exercise of the authorization the triggering `Execute` already granted (§18.20.D). Neither an AI PASS nor a `NOT APPLICABLE` verdict ever itself grants authorization; only the path's own opening `Execute` did.

#### 18.12.6 Explicit Command Rules

| Step | Command | Issued by |
|---|---|---|
| Start | `Execute EXE-P0.n.X` | User |
| AI verification | *(none — performed by Claude Code automatically after the requested unit's work and tests; the human does not issue a separate `Verify` command)* | Claude Code |
| Human approval | `Approve EXE-P0.n.X` | User |
| Capability Gate review (resume trigger, §18.11.6) | `Review CAPABILITY-GATE P0.n` | User |
| Capability Gate approval | `Approve CAPABILITY-GATE P0.n` | User |
| Remediation (§18.14) | `Execute REM-P0.1.A-0N` / `Approve REM-P0.1.A-0N`; from v1.0.6 also `Execute REM-P0.1.B-0N` / `Approve REM-P0.1.B-0N` (§18.14.4) | User |

**v1.1.1 qualification (§18.20; fixes a v1.1.0 drafting omission).** The table above is this subsection's original, still-governing model for a unit outside a §18.20 path, and for a path's boundary unit. For a path-internal unit (PASS-class or N/A) short of the boundary, there is no "Human approval" step and no user-issued "Next execution" command — continuation is automatic (§18.12.4, §18.20.D). "Human approval" and "Capability Gate approval" remain exactly as shown for every genuine boundary; "Next execution" remains exactly as shown for opening a new path or a new Capability.
| Next execution | `Execute EXE-P0.(n+1).A` (or the next letter) | User |

Never combine the approval and next execution into one command.

#### 18.12.7 Revised Example (illustrative, normative)

```
USER:
Execute EXE-P0.2.B

CLAUDE CODE:
- verifies prerequisites
- executes only EXE-P0.2.B
- runs tests
- performs AI verification

If successful:

AI VERIFICATION: PASS

### AI VERIFIED — AWAITING HUMAN APPROVAL
Approve EXE-P0.2.B to continue.

CLAUDE CODE STOPS.

USER reviews evidence.

USER:
Approve EXE-P0.2.B

CLAUDE CODE:
P0.2.B human approval recorded.

CLAUDE CODE STOPS.

USER:
Execute EXE-P0.2.C
```

And if the unit is blocked:

```
USER:
Execute EXE-P0.2.B

CLAUDE CODE:
AI VERIFICATION: BLOCKED

Reason:
control_plane/core/interfaces/ is missing.
ControlPlaneRequest is missing.

### AI VERIFICATION BLOCKED
Human approval is not requested.
No code committed.
No next unit authorized.
```

The second example is not hypothetical: it is the actual outcome of this repository's first `Execute EXE-P0.2.B` (under v1.0.3, where the operator elected to stop and correct the plan first — §18.14).

### 18.13 Shared Core Foundation Ownership (v1.0.4)

**Problem corrected.** Through v1.0.3, Capability 1's header Preconditions field stated that `core/interfaces/`/`core/schemas/`/`core/errors/` were "scaffolded" and that "its Sub-phase A also establishes the shared zero-dependency substrate", while Capability 2's (§18.5) and Capability 3's (§18.6) Preconditions assumed those packages already existed. But no executable unit row — neither `EXE-P0.1.A`'s nor `EXE-P0.1.B`'s Files/Modules field — actually named the foundation as a deliverable. The ownership existed only in a header field, so the executed units reasonably did not produce it (§18.14), and `EXE-P0.2.B` then had no `ControlPlaneRequest` type for `INTF-030`'s `run_baseline(request: ControlPlaneRequest)` to take. Recorded as `SOURCE-GAP-EXECPLAN-04` (§38).

**Shared Foundation Owner:**

```
Capability 1 — Token Accounting and Cost Ledger
```

specifically:

```
EXE-P0.1.A — Contract & Design
```

**Required `EXE-P0.1.A` scope.** `EXE-P0.1.A` explicitly includes the **design and minimal repository scaffolding definition** for:

```
control_plane/core/interfaces/
control_plane/core/schemas/
control_plane/core/errors/
```

and identifies the minimum shared types required by the already-defined P0 contracts, without inventing unrelated schema. At minimum, the plan accounts for the types Capability 2's `INTF-030` references and which therefore must exist before `EXE-P0.2.B`:

```
ControlPlaneRequest     — interfaces.md §2.1 (INTF-001 entrypoint schema)
OptimizationPlan        — interfaces.md §3.2
```

plus the shared error taxonomy the `core/errors/` leaf exists for (`ControlPlaneError`, `interfaces.md` §25.1–25.2). **This plan deliberately does not reproduce or pre-decide their schemas.** Both `ControlPlaneRequest` and `OptimizationPlan` reference a sizeable transitive closure of sub-types (e.g. `InstructionContext`, `ConversationContext`, `QualityRequirements`, `SecurityClassification`, `OptimizationStage`, `FallbackStrategy`, `DecisionRationale`); Claude Code must enumerate that closure from the live `interfaces.md` at execution time and verify every field verbatim before implementation. Any decision to realize a subset of that closure at P0 (rather than the full closure) is a design decision the owning unit must make explicitly — listing every deferred field/type, why it is deferred, and which consuming capability will add it — and surface for human approval, never make silently.

**Java realization of the paths.** Consistent with Capability 1's existing realization (`conventions.md` §2.1's `accounting/` leaf → `com.eaioc.controlplane.accounting.ledger`), "`control_plane/core/<leaf>/` exists" means the Java package `control_plane/src/main/java/com/eaioc/controlplane/core/<leaf>/` exists with real content (at minimum a `package-info.java` documenting the leaf's contract role, plus the types assigned to it), while Contract & Design notes live beside the future package path under `control_plane/core/` (the same convention `control_plane/accounting/ledger/LedgerEntry.md` and `control_plane/evaluation/EvaluationFramework.md` follow).

**Important boundary.** `EXE-P0.1.A` owns the shared foundation. `EXE-P0.2.B` (and every later capability) must **consume** that foundation, never create it opportunistically — a consumer unit that finds the foundation missing stops with `AI VERIFICATION: BLOCKED` (§18.15), it does not fold the missing work into its own change-set:

```
EXE-P0.1.A
    ↓
shared core foundation contract + required scaffold/design
    ↓
EXE-P0.1.B and later Capability 1 work
    ↓
Capability 1 Gate
    ↓
EXE-P0.2.A
    ↓
EXE-P0.2.B may consume the already-created foundation
```

For a fresh execution of this plan, the above is the normative order. For this repository's actual history, where `EXE-P0.1.A` has already executed without producing the foundation, §18.14 defines how the ownership is discharged after the fact.

### 18.14 Post-Hoc Execution Reconciliation (v1.0.4)

The v1.0.4 correction must not silently pretend that already-completed checkpoints have not happened, and must not rewrite historical commits. Instead it introduces **POST-HOC EXECUTION RECONCILIATION**: for an already-executed unit whose requirement changed after the fact, Claude Code compares

```
HISTORICAL EXECUTION RESULT
vs.
CORRECTED EXECUTION-PLAN REQUIREMENT
```

and records exactly one of:

```
RECONCILED: PASS
```

```
RECONCILED: GAP FOUND
```

A `GAP FOUND` result is never folded into a later unit (in particular, never into `EXE-P0.2.B`). It is closed only by an explicitly identified, separately-committed **remediation unit** that runs before the dependent unit proceeds, follows the same two-stage AI-verification-then-human-approval checkpoint as any `EXE-P0` unit (§18.12), and leaves the historical commit untouched. Remediation units are history-specific corrective checkpoints: they carry a `REM-` ID, never an `EXE-P0` ID, and are **not** counted among the 48 atomic units or the 54 gated checkpoints (§18.11.10 is unchanged).

#### 18.14.1 Reconciliation of `EXE-P0.1.A` — recorded at v1.0.4 correction time from repository evidence

| Field | Finding |
|---|---|
| Unit | `EXE-P0.1.A` — Token Accounting and Cost Ledger, Contract & Design |
| Historical commit | `a345742` ("P0-1.A: Token Accounting and Cost Ledger — Contract & Design") — explicitly approved under v1.0.3 |
| HISTORICAL EXECUTION RESULT | Produced only `control_plane/accounting/ledger/LedgerEntry.md`. That note's own §5 ("Shared-substrate scaffolding — explicitly not performed in this commit") deliberately deferred `core/interfaces/`/`core/schemas/`/`core/errors/` and the Maven scaffold, and flagged the question for human approval. `EXE-P0.1.B` (`e353dcf`) then created `control_plane/pom.xml` and the Maven layout (discharging the Maven-scaffold part) but created no `core/` package — its local exceptions (`MissingTenantIdException`, `DuplicateLedgerEntryException`) were placed in `accounting/ledger/`, explicitly *not* in a shared `core/errors/` taxonomy. As of v1.0.4, no `core/` package exists anywhere under `control_plane/src/`. |
| CORRECTED EXECUTION-PLAN REQUIREMENT | §18.4 A row and §18.13: `EXE-P0.1.A` owns the shared-core-foundation contract and minimal scaffolding definition, including `ControlPlaneRequest`, `OptimizationPlan`, and `ControlPlaneError`. |
| Result | **RECONCILED: GAP FOUND** — the historical unit satisfied its v1.0.3 row, but not the corrected ownership boundary. |
| Disposition | Historical commit and its approval are preserved unchanged. The gap is closed by remediation units `REM-P0.1.A-01` and `REM-P0.1.A-02` (§18.14.2) before Capability 1's Gate review and before `EXE-P0.2.B`. The first remediation unit's own AI Verification re-confirms this finding against the live repository rather than trusting this table. |

#### 18.14.2 Remediation units for the `EXE-P0.1.A` gap

Split into two units for the same reason every capability separates Sub-phase A from Sub-phase B (§18.2): a design decision is never committed together with the implementation that depends on it.

| Field | `REM-P0.1.A-01` — Shared Core Foundation: Contract & Design (Remediation) | `REM-P0.1.A-02` — Shared Core Foundation: Minimal Scaffold (Remediation) |
|---|---|---|
| Commands | `Execute REM-P0.1.A-01` → AI verification → `Approve REM-P0.1.A-01` | `Execute REM-P0.1.A-02` → AI verification → `Approve REM-P0.1.A-02` |
| Precondition | v1.0.4 of this plan in effect | `REM-P0.1.A-01` AI-verified **and** human-approved |
| Deliverable | Design note enumerating, verbatim from the live `interfaces.md` §2.1, §3.2, §25.1–25.2, every field of `ControlPlaneRequest`, `OptimizationPlan`, and `ControlPlaneError` and their full transitive sub-type closure; for each type/field, an explicit disposition — *realized in the P0 foundation* or *deferred to <consuming capability>* with reason; the Java package mapping (`com.eaioc.controlplane.core.interfaces`/`.schemas`/`.errors`); the dependency rule (`core/` imports nothing else from `control_plane/`, `conventions.md` §2.2); how REQUIRED fields (notably `tenant_id`) are enforced structurally at construction (root `CLAUDE.md` rule 4, mirroring `CostLedgerEntry`'s compact-constructor precedent); and the explicit decision that Capability 1's existing local exceptions are **not** migrated by this remediation | Java types exactly as `REM-P0.1.A-01` approved them, under `core/interfaces/`, `core/schemas/`, `core/errors/` (each leaf with a `package-info.java`), plus their unit tests — nothing beyond the approved design |
| Files/Modules | `control_plane/core/CoreFoundation.md` (design note only) | `control_plane/src/main/java/com/eaioc/controlplane/core/**` and `control_plane/src/test/java/com/eaioc/controlplane/core/**` only — no change to `accounting/`, `evaluation/`, `pom.xml`, or any doc |
| Tests | Schema-conformance review: every listed field diffed against the live `interfaces.md` text (not reproduced from memory) | `mvn test` — new unit tests: construction with all REQUIRED fields round-trips; every enum matches `interfaces.md` verbatim; the full pre-existing suite still passes |
| Failure-Path Test | N/A (design stage) | Constructing `ControlPlaneRequest` with a missing/blank `tenant_id` (and each other REQUIRED identity field) is rejected, never silently defaulted |
| Architecture check | Dependency direction stated | `grep` confirms no file under `core/` imports any other `com.eaioc.controlplane.*` package |
| Definition of Done | No invented field or type; every deferral explicit; subset-vs-full-closure decision surfaced for human approval in the report; any sub-type referenced but not defined in `interfaces.md` recorded as a gap (→ `AI VERIFICATION: BLOCKED` unless it can be deferred without inventing content) | Types match the approved design exactly; foundation exists at every path §18.15's guard checks |
| Commit | One remediation commit, title `P0-1.A-REM-01: Shared Core Foundation — Contract & Design (Remediation)` | One remediation commit, title `P0-1.A-REM-02: Shared Core Foundation — Minimal Scaffold (Remediation)` |

#### 18.14.3 Other already-executed units

- **Capability 1, Sub-phases B–E, G, H** (`e353dcf`, `5d8640e`, `e1730ce`, `3987957`, `95a1267`, `0c18174`) — executed under v1.0.3's single-stage model. Their requirements did not change in v1.0.4, so they are not individually reconciled or re-executed; the AI Gate Verification for Capability 1 (§18.11.6) re-examines their evidence as part of the Gate review, and any evidence that does not hold up is a Blocking Condition for the Gate, not a silent pass. **v1.0.6:** Sub-phase B's requirements did change (§18.4 B row) — see §18.14.4.
- **G/H approval evidence (v1.0.6):** the repository does not prove that `Approve EXE-P0.1.G` or `Approve EXE-P0.1.H` were ever issued. The only occurrences of those strings are syntax examples in `docs/prompts/Execution_Plan_Surgical_Correction_Prompt_v1.0.3.md`; no commit, note, or record evidences either approval. They are **not assumed**. Explicit human confirmation — or fresh `Approve EXE-P0.1.G` / `Approve EXE-P0.1.H` commands after the operator reviews the retrospective AI verification of those units — is required before the Capability 1 Gate may pass (§18.18). **v1.0.8:** resolved — the operator issued `Approve EXE-P0.1.G` and `Approve EXE-P0.1.H` on 2026-09-23 after reviewing the retrospective AI verification (§18.14.6, GS-1).
- **Capability 1, Sub-phase F** — `NOT APPLICABLE` (§18.4 F row), no commit, correctly so (§18.16). Acknowledged: `Execute EXE-P0.1.F` returned `AI VERIFICATION: NOT APPLICABLE` (verified against `quality-gates.md` §2, §3 and the QG-010 entry), and `Approve EXE-P0.1.F` was issued.
- **Capability 2, Sub-phase A** (`0e92261`) — executed and approved. The repository contains no record of `Approve CAPABILITY-GATE P0.1` having been issued, so `EXE-P0.2.A` may have run before Capability 1's Gate closed, which §18.11.8 does not permit. Content reconciliation: **RECONCILED: PASS** — the design note is documentation-only, cites `INTF-030` verbatim (whitespace-insensitive diff against `interfaces.md` §18 shows no difference), and does not depend on the shared foundation existing. Its approval is preserved and it is not re-executed; the sequencing irregularity is instead neutralized by §18.15's guard, which requires the Capability 1 Gate to be approved before `EXE-P0.2.B` may proceed, and requires the remediated `ControlPlaneRequest`/`OptimizationPlan` types to match the parameter types that note cites. **v1.0.8:** `Approve CAPABILITY-GATE P0.1` has since been issued (2026-09-23, §18.14.6); the sequencing irregularity remains recorded as history.

#### 18.14.4 Reconciliation of `EXE-P0.1.B` and the B remediation sequence (v1.0.6)

**Source-contract resolution (recorded):**

```
AC-005 contract direction resolved.
INTF-047 must represent the complete §27.1 standard ledger field model.
Canonical representation: nested/category-preserving.
Unsupported field equivalence is prohibited.
Availability semantics are preserved.
Unresolved types are explicitly identified rather than invented.
```

Basis:
- **The requirement:** PS §8 ("Required fields include"), SPEC §18.1 ("Required Ledger Fields"), and `architecture.md` §27.1 (58 standard fields in nine groups).
- **The binding to the record:** `conventions.md` §14.1 ("Every request must produce a `CostLedgerEntry` carrying all standard ledger fields defined in ARCH §27.1").
- **Precedence:** `conventions.md`'s header — Problem Statement > Engineering Specification > Architecture > Interfaces.

Human-approved decisions applied in `interfaces.md` §28.1 and `conventions.md` §14.1:
- **D-1 — nested groups:** the nine §27.1 groups are nested and keep their categories.
- **D-2 — no inferred equivalence:** no existing `INTF-047` field is aliased or declared equivalent to a §27.1 field; all 29 existing fields are retained.
- **D-3 — availability:** "where available" members are `| null` per `conventions.md` §5.4; the availability/`unverified` interaction is an open decision (`SOURCE-GAP-EXECPLAN-06`).
- **D-4 — types:** types are stated only where `conventions.md` §3.6 / §5.2 establish them; 22 members are typed `SOURCE-UNRESOLVED` (`SOURCE-GAP-EXECPLAN-05`).

**Contradiction recorded — `CONTRA-EXECPLAN-01`:** `INTF-047` did not represent the full §27.1 ledger model. This is a frozen-source contract inconsistency between `interfaces.md` §28.1 and PS §8 / SPEC §18.1 / `architecture.md` §27.1 / `conventions.md` §14.1 — not merely an interface defect. It was resolved under the precedence documented in `conventions.md`'s header, by the v1.0.6 correction of `interfaces.md` §28.1 (§38).

| Field | Finding |
|---|---|
| Unit | `EXE-P0.1.B` — Token Accounting and Cost Ledger, Minimal Implementation |
| Historical commit | `e353dcf` — executed under v1.0.3; its evidence was re-examined retrospectively |
| HISTORICAL EXECUTION RESULT | `CostLedgerEntry` implements the pre-correction `INTF-047` (29 fields + `verified`). Tenant scoping, append-only store, round-trip and missing-tenant failure path all hold (`CostLedgerStoreTest` 7/7) |
| CORRECTED EXECUTION-PLAN REQUIREMENT | §18.4 B row v1.0.6 additions (1)–(7) |
| Result | **RECONCILED: GAP FOUND** — no §27.1 canonical group is represented, so AC-005's compressed, retrieved and reused categories have no field at all |
| Disposition | Historical commit and its evidence are preserved unchanged. The gap is closed only through the two remediation units below, before Capability 1's Gate. |

**Formally assigned remediation units.** These IDs follow the `REM-P0.<n>.<letter>-<NN>` convention of `REM-P0.1.A-01`/`-02`. Any earlier mention of `REM-P0.1.B-01` had no status; the IDs exist from this revision onward. They are outside the 48/54 counts (§18.11.10).

| Field | `REM-P0.1.B-01` — Contract / Design Reconciliation | `REM-P0.1.B-02` — Minimal Implementation Remediation |
|---|---|---|
| Commands | `Execute REM-P0.1.B-01` → AI Verification → `Approve REM-P0.1.B-01` | `Execute REM-P0.1.B-02` → AI Verification → `Approve REM-P0.1.B-02` |
| Precondition | v1.0.6 of this plan accepted; corrected `interfaces.md` §28.1 and `conventions.md` §14.1 committed | `REM-P0.1.B-01` AI-verified **and** human-approved |
| Deliverable | A design artifact based strictly on the corrected `INTF-047`. It specifies: the Java realization of the nine nested groups and all 58 members, with the 29 existing fields retained unchanged; how `verified`/`unverifiedFallback()` extend to the new groups without fabricating values; and the contract tests `REM-P0.1.B-02` must pass. **For each of the 22 `SOURCE-UNRESOLVED` members (`SOURCE-GAP-EXECPLAN-05`) and for `SOURCE-GAP-EXECPLAN-06`, it presents the open question for an explicit human decision and invents nothing.** Any type or behavior the human decides must also be applied to `interfaces.md` §28.1 through a user-directed source correction before `REM-P0.1.B-02` begins | Implement only the approved design: extend `CostLedgerEntry` with the nested groups; update every construction site; add the contract tests. Nothing beyond the approved design |
| Files/Modules | Design note under `control_plane/accounting/ledger/` only | `control_plane/src/main/java/com/eaioc/controlplane/accounting/ledger/**` and `control_plane/src/test/java/com/eaioc/controlplane/accounting/ledger/**` only |
| Tests | Contract-conformance review of every member against corrected `interfaces.md` §28.1 | `mvn test`: new contract tests (nine groups, 58 members, six AC-005 categories distinctly recorded, retained fields unchanged, no alias); all pre-existing tests pass |
| Failure-Path Test | N/A (design stage) | A missing/blank `tenant_id` is still rejected; an accounting-computation failure still yields a `verified=false` fallback entry without fabricated values; a "where available" member left `null` is not converted to zero |
| Blocking rule | `AI VERIFICATION: BLOCKED` if any `SOURCE-UNRESOLVED` type or `SOURCE-GAP-EXECPLAN-06` behavior would have to be assumed rather than decided | `AI VERIFICATION: BLOCKED` if the implementation departs from the approved design or the corrected contract |
| Commit | One remediation commit: `P0-1.B-REM-01: Token Accounting and Cost Ledger — Contract / Design Reconciliation (Remediation)` | One remediation commit: `P0-1.B-REM-02: Token Accounting and Cost Ledger — Minimal Implementation (Remediation)` |

No automatic chaining applies between these units, as everywhere (§18.11.12).

**Gate prerequisites preserved:** Capability 1 Gate = **BLOCKED** and `EXE-P0.2.B` = **BLOCKED** until `REM-P0.1.B-01` and `REM-P0.1.B-02` are AI-verified and human-approved, the G/H approval evidence is resolved (§18.14.3), and the Capability 1 AI Gate Verification passes followed by `Approve CAPABILITY-GATE P0.1`.

#### 18.14.5 Promotion of `REM-P0.1.B-01` decisions into the contract — DB-2 (v1.0.7)

**`REM-P0.1.B-01` status:** completed, AI-verified (`PASS WITH DOCUMENTED NON-BLOCKING GAP`), and human-approved — commit `34dd1f1`, design note `control_plane/accounting/ledger/LedgerContractReconciliation.md`.

**Human-operator decisions made in that unit** (explicit decisions, not source-derived):

| ID | Decision |
|---|---|
| HD-1 | 13 counters (`cache.exact_hits`/`semantic_hits`/`misses`/`writes`/`reads`, `tools.calls_attempted`/`calls_avoided`/`cached_calls`, `workflow.steps_planned`/`steps_executed`/`steps_skipped`/`early_exits`/`retries`) = `integer`; a measured zero is a legitimate measured value |
| HD-2 | `model.selected`, `model.candidate`, `model.routing_decision`, `model.reasoning_budget` = `string` (no enum invented; `OptimizationPlan.reasoning_budget`'s enum not reused); `model.escalation` = `boolean` |
| HD-3 | `performance.ttft_ms` = `integer` ms; `quality.semantic_preservation` = `float` in `[0.0, 1.0]`; `quality.schema_compliance`, `quality.safety_validation` = `boolean` |
| HD-4 | Only `model.reasoning_tokens` and `cost.tool` are nullable; a `null` there ≠ `unverified`. `unverified` is reserved for an accounting failure (`conventions.md` §14.4) or a measurement verification failure (a non-nullable member that cannot be measured) |

**Correction and design identifiers:**
- **DB-1** — the placeholder rule, from the approved design note §4, **unchanged**: an unmeasurable non-nullable member may hold `0`/`0.0`/`false`/`"unknown"` only in an entry marked `verified = false`, and is never presented or counted as a measured value.
- **DB-2** — the promotion of HD-1 to HD-4 (and the DB-1 rule) from `REM-P0.1.B-01` into `interfaces.md` §28.1 and `conventions.md` §14.1. This is the source-contract correction §18.14.4 requires before `REM-P0.1.B-02`.

DB-2 uses a new ID because DB-1 already names the approved placeholder policy (an operator decision in this correction).

**Status after DB-2:** `SOURCE-GAP-EXECPLAN-05` and `-06` are **resolved** (§38).
- **`REM-P0.1.B-02` remains NOT EXECUTED.** It becomes eligible to be re-issued (`Execute REM-P0.1.B-02`) once this correction is committed, subject to the normal protocol: AI verification, then explicit human approval, with no automatic chaining.
- **Capability 1 Gate remains BLOCKED** until `REM-P0.1.B-02` is executed, AI-verified and human-approved, the G/H approval evidence is resolved, and the Gate passes.
- **`EXE-P0.2.B` remains BLOCKED.**

*v1.0.8 note:* the three status bullets above describe the v1.0.7 position and are retained as history. `REM-P0.1.B-02` has since been executed (`c378dc9`), AI-verified and approved, and Capability Gate P0.1 approved (2026-09-23). `EXE-P0.2.B` is now blocked for a different reason: `SOURCE-GAP-EXECPLAN-07`/`SOURCE-GAP-EXECPLAN-08` (§18.14.6).

#### 18.14.6 `EXE-P0.2.B` design-gap reconciliation, HQ decisions, and gate-state synchronization (v1.0.8)

**Unit status.** `EXE-P0.2.B` was issued and returned `AI VERIFICATION: BLOCKED` each time, with no code and no commit. The §18.15 guard passed. The blocker is a design/contract gap in INTF-030 at P0, identified by the read-only Code Architect assessment (verdict `BLOCKED`) and a read-only design-gap analysis. The unit has not run and is not reconciled as executed.

**Human-operator decisions (2026-09-24; explicit decisions, not source-derived):**

| ID | Decision |
|---|---|
| HQ-1 | No new P0 measurement source is created. `run_baseline()` may consume an existing authoritative measurement only where the corpus already defines **both** an explicit field mapping to the `EvaluationRun` field **and** a request-to-measurement retrieval contract. CostLedger (INTF-047) is authoritative, but no field mapping and no request-to-ledger-entry lookup is invented. Observability is **not** a dependency of `EXE-P0.2.B`: the Observability P0 item is outside this execution slice (`SOURCE-GAP-IRG-02`; this document's scope statement). Missing mappings and retrieval contracts are recorded as `SOURCE-GAP-EXECPLAN-07`. |
| HQ-2 | A BASELINE-only P0 run populates only values the existing `EvaluationRun` contract can legitimately represent **and** that have an authoritative measurement source. No `verified` field is added; no field is made nullable for P0; no zero, placeholder, or sentinel stands in for an unavailable value; the ledger's DB-1/HD-4 policy is not projected onto `EvaluationRun`. A non-nullable field that cannot be honestly populated is a contract/design gap, recorded as `SOURCE-GAP-EXECPLAN-08`. INTF-030 is not modified for P0 convenience. |
| HQ-3 | P0 has no optimization stage. `run_optimized()` remains in INTF-030 as the forward contract and is deferred. `EXE-P0.2.B` implements the baseline operational path only and does not operationally exercise `run_optimized()`. No `UnsupportedOperationException` or other invented runtime behavior is added to satisfy the declaration. It becomes active when a later capability provides an optimized execution path. |
| HQ-4 | `compare()` is deferred until an actual optimized execution path exists and both BASELINE and OPTIMIZED runs are available; it is not part of `EXE-P0.2.B`. `report_regression()` is deferred; `RegressionReport` is not invented; `SOURCE-GAP-EVAL-01` remains open. |
| HQ-5 | Narrow ownership clarification: `EvaluationRun` and `EvaluationComparison` are evaluation-owned schemas under `control_plane/evaluation/`, consistent with `conventions.md` §2.1's `evaluation/  # ARCH §32; INTF §18` entry. This is not a global reinterpretation of §2.1 and moves no other capability-owned schema (`CostLedgerEntry` stays in `accounting`). |
| HQ-6 | `run_baseline()` is **not** idempotent by `request_id`. `request_id` identifies the evaluated request; `run_id` identifies an individual evaluation execution; multiple baseline executions for the same `request_id` are permitted and produce distinct `run_id` values. Recorded in `interfaces.md` §26.1, where the `ControlPlaneRequest` row governs request processing, not evaluation runs. |
| GS-1 | Synchronize the stale Capability Gate P0.1 records with the actual approved state from the 2026-09-23 session (below). Historical records are not rewritten. |

**Consequence (recorded, not resolved).** With HQ-1 and HQ-2 applied, none of `EvaluationRun`'s non-nullable baseline measurement fields (`baseline_cost`, `latency_ms_baseline`, `quality_score_baseline`, `task_success_baseline`, `cache_hit_rate`, `tokens_avoided_by_cache`) has both a mapping and a retrieval contract, and the non-nullable comparison-dependent fields (`gross_savings`, `optimizer_overhead`, `net_savings`, `net_savings_pct`, `quality_delta`, `latency_delta_ms`, `regression_detected`, `regression_dimensions`) have no BASELINE-only representation. Only the identity fields (`run_id`, `request_id`, `run_type = BASELINE`, `timestamp`) could be populated. A complete, correctly-typed `EvaluationRun` — the §18.5 B row's Definition of Done — therefore cannot be produced honestly at P0. **`EXE-P0.2.B` remains BLOCKED** on `SOURCE-GAP-EXECPLAN-07`/`SOURCE-GAP-EXECPLAN-08`. No unit is assigned here to close them. Closing them requires a further user-directed source-contract correction that defines the mappings and a retrieval contract, and a BASELINE representation for the non-nullable fields; `EXE-P0.2.B` may then be re-issued.

*v1.0.10 note:* the sentence "No unit is assigned here to close them" describes the v1.0.8 position and is retained as history. The remediation that prepares their closure is now registered as `REM-P0.2.B-01` (§18.14.7). The source-contract correction that actually closes them is still required after that unit.

*v1.0.11 note (DB-3, §18.14.8):* HQ-2's closing clause "INTF-030 is not modified for P0 convenience" is revised by operator decision D-B: `run_baseline()` returns a new `BaselineEvaluationRecord`, and INTF-030's text and inventory count change accordingly (`interfaces.md` §18, §36). The rest of HQ-2 stands. HQ-1 is not revised: the mapping and retrieval contract it requires are now declared by the operator and promoted. HQ-3/HQ-4 stand; the operator's 2026-09-25 decision not to declare `run_optimized()`/`compare()` in Java narrows D-C's "second interface" clause (recorded in `interfaces.md` §18). HQ-5 and HQ-6 stand. The v1.0.8 "Consequence" paragraph and the "No unit is assigned here" sentence above are retained as history.

**Settled by documented precedence (recorded, no decision needed).** `EvaluationRun` carries no `schema_version` or `currency` field, which `conventions.md` §4.3/§5.1/§5.2 would otherwise require. By `conventions.md`'s header precedence (Interfaces > Conventions), INTF-030 applies as written.

**Gate-state synchronization (GS-1).** On 2026-09-23 the operator issued, in order: `Approve REM-P0.1.B-02` (after `AI VERIFICATION: PASS`; commit `c378dc9`), `Approve EXE-P0.1.G`, `Approve EXE-P0.1.H`, `Review CAPABILITY-GATE P0.1` (`AI CAPABILITY GATE VERIFICATION: PASS`), and `Approve CAPABILITY-GATE P0.1`. **Capability 1 is closed.** The first repository record of these approvals was root `CLAUDE.md` (`4db5921`); this correction records them in the plan. Statements in §18.14.3–§18.14.5 and the v1.0.4–v1.0.7 self-checks that describe them as pending are historical and retained.

#### 18.14.7 `EXE-P0.2.B` blocker remediation — `REM-P0.2.B-01` (v1.0.10)

**Why a remediation unit, although `EXE-P0.2.B` never ran.** §18.14.1–§18.14.4 created remediation units to close a `RECONCILED: GAP FOUND` on an already-executed unit. `EXE-P0.2.B` has not run and is not reconciled (§18.14.6). v1.0.10 therefore extends §18.14's remediation mechanism to exactly one further case: a contract/design remediation that prepares closure of a registered **blocking** source gap before a not-yet-executed unit may proceed. Everything else in §18.14 applies unchanged:
- a `REM-` ID, never an `EXE-P0` ID;
- one separately committed change-set;
- the two-stage AI-verification-then-human-approval checkpoint (§18.12);
- no automatic chaining (§18.11.12);
- outside the 48 atomic units and the 54 gated checkpoints (§18.11.10).

This paragraph authorizes no other pre-execution remediation.

**Canonical ID.** The convention is `REM-P0.<n>.<letter>-<NN>` (§18.14.2, §18.14.4): capability `2`, blocked unit's sub-phase `B`, first remediation for that unit `01` → **`REM-P0.2.B-01`**. No `REM-P0.2.*` ID existed in the plan, the runbook, or any other document before this revision. The name `REM-P0.2.B-DESIGN-01`, used in the 2026-09-24 operator session and in the pre-decision record's heading, does not follow the convention and has no status. It is not a valid command (§18.11.9); `REM-P0.2.B-01` is its canonical registration.

**Design seed, not evidence.** `control_plane/evaluation/EvaluationMeasurementReconciliation.md` (commit `8b68239`, a `docs:` commit) is a pre-decision source-analysis record.
- It is not unit evidence (§18.16), and its content is not approved.
- This registration adopts none of its classifications, candidate mappings, or options.
- The unit re-verifies it against the live sources and may revise it. The unit's own commit, not `8b68239`, is its evidence.

| Field | `REM-P0.2.B-01` — Baseline Benchmark Harness + Quality Evaluation: Contract / Design Reconciliation (Remediation) |
|---|---|
| Commands | `Execute REM-P0.2.B-01` → AI Verification → `Approve REM-P0.2.B-01` |
| Precondition | (1) This v1.0.10 correction accepted and committed. (2) Capability Gate P0.1 approved (2026-09-23, §18.14.6 GS-1). (3) `EXE-P0.2.A` approved (`0e92261`, §18.14.3). (4) The operator decisions HQ-1 to HQ-6 recorded (§18.14.6). Each is re-verified in pre-flight (§18.19.3) against the repository and the approval record, not trusted from this row |
| Relationship to gaps | Exists to prepare closure of `SOURCE-GAP-EXECPLAN-07` (baseline measurement acquisition and retrieval) and `SOURCE-GAP-EXECPLAN-08` (BASELINE-only representation of `EvaluationRun`'s non-nullable fields), §38. **It does not close either gap by itself** (see the sequence below) |
| Deliverable | A design artifact that investigates four decision areas from the authoritative sources. **None is pre-decided by this registration.** For each area, the artifact states what the sources establish. Where they do not, it presents the options and the documents each option would change, for an explicit human decision. It invents nothing. Any option that would revise HQ-1 to HQ-6 is presented as a revision of that operator decision, never as a default. **D-A:** how baseline evaluation measurements are acquired, and who owns that responsibility. **D-B:** how `EvaluationRun` represents a BASELINE-only execution without fabricating comparison-derived values. **D-C:** how INTF-030 `EvaluationFramework` is realized in Java where the sources leave implementation ownership ambiguous. **D-D:** any remaining contract decision needed to close the blocking gaps, including the relationship to the current evaluation and observability contracts. The seed record's cache-applicability question belongs here |
| Files/Modules | `control_plane/evaluation/` design note only (the seed record, re-verified and revised). No change to `interfaces.md`, `conventions.md`, `eval.md`, this plan, the runbook, Java source, tests, or `pom.xml` |
| Tests | Contract-conformance review: every `EvaluationRun` field diffed against the live `interfaces.md` §18 (INTF-030) and `eval.md` §16, not reproduced from memory |
| Failure-Path Test | N/A (design stage), as for `REM-P0.1.B-01` |
| Review / verification | Full §18.12.1 checklist (A–K) and the §18.12.3 report. Routing per the `eaioc-agent-orchestration` skill: a remediation design note that defines contract semantics is AUTHORITATIVE-DOC (class 1a). `eaioc-code-architect` and `eaioc-code-verifier` are mandatory at STEP level before the verdict. `eaioc-code-reviewer` runs only if implementation files change, and none may. A GOVERNANCE RECORD annex is required (§18.19) |
| Definition of Done | (1) Every affected `EvaluationRun` field is classified, with a cited source. (2) Every proposed field mapping cites an authoritative source; one without a source stays `SOURCE-UNRESOLVED` and is not adopted. (3) No alias or equivalence is declared on name similarity (the §18.14.4 D-2 rule, applied here). (4) Baseline measurement acquisition responsibility (D-A) is source-defined, or marked `SOURCE-UNRESOLVED` and escalated as a human decision. (5) BASELINE-only `EvaluationRun` semantics (D-B) are source-defined or escalated. (6) `run_optimized()` semantics are identified from authoritative sources (e.g. HQ-3, `implementation-plan.md` §8.2) or escalated. (7) Java interface ownership and realization ambiguity (D-C) is resolved from sources or escalated. (8) No Observability dependency is invented (HQ-1; `SOURCE-GAP-IRG-02`). (9) No placeholder measurement value is invented: no zero, `false`, empty string, or sentinel (HQ-2). (10) `SOURCE-GAP-EVAL-01` stays open unless authoritative evidence independently closes it; `RegressionReport` is not invented. (11) Every human decision taken in the unit is listed with the authoritative documents and sections it requires to change. Those changes are promoted by a separate user-directed source-contract correction (the §18.14.5 DB-2 precedent), not by this unit's commit. (12) The Architect and Verifier reviews are completed, and their findings reflected. (13) AI Verification is `PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`. (14) Human approval is recorded (`Approve REM-P0.2.B-01`) |
| Blocking rule | `AI VERIFICATION: BLOCKED` in any of these cases: a decision would have to be assumed rather than made by the human; a mapping, value, or semantics would be invented; or any file outside the Files/Modules scope changes |
| Commit | One remediation commit: `P0-2.B-REM-01: Baseline Benchmark Harness + Quality Evaluation — Contract / Design Reconciliation (Remediation)` |
| Approval | Explicit `Approve REM-P0.2.B-01`, valid only after a satisfactory AI verdict. It approves this remediation only. It is **not** approval, eligibility, or authorization of `EXE-P0.2.B` |

**Dependency relationship (authoritative):**

```
v1.0.10 correction committed (this registration)
        ↓
Execute REM-P0.2.B-01 → AI Verification (Architect + Verifier) → Approve REM-P0.2.B-01
        ↓   (human decisions D-A..D-D are taken inside the unit, never by the AI)
user-directed source-contract correction promoting those decisions (DB-2 precedent)
        ↓   closes — or narrows and records — SOURCE-GAP-EXECPLAN-07/-08 (§38)
revalidation of EXE-P0.2.B: Execute EXE-P0.2.B → §18.15 guard → pre-flight
        (incl. -07/-08 status) → Code Architect re-assessment → AI Verification → Approve EXE-P0.2.B
```

`EXE-P0.2.B` becomes eligible only if `-07`/`-08` are closed at source **and** every other prerequisite passes at its own pre-flight. If the decisions require a further unit (for example, one that delivers a measurement producer), that unit must be registered by the source-contract correction before `EXE-P0.2.B`. This registration assigns no such unit.

**Status after v1.0.10:**
- `REM-P0.2.B-01`: **REGISTERED / NOT STARTED**. It is eligible to be issued once this correction is committed.
- `SOURCE-GAP-EXECPLAN-07`: **OPEN**.
- `SOURCE-GAP-EXECPLAN-08`: **OPEN**.
- `EXE-P0.2.B`: **BLOCKED**.

#### 18.14.8 Promotion of `REM-P0.2.B-01` decisions into the contract — DB-3; registration of `REM-P0.2.B-02` and `REM-P0.2.B-03` (v1.0.11)

**`REM-P0.2.B-01` status.** Executed and committed as `e4cf1f5` (one file: `control_plane/evaluation/EvaluationMeasurementReconciliation.md`; commit trailers `Governance-Agents: architect=PASS(conditions met) reviewer=NOT_REQUIRED verifier=PASS(documented gaps; F1-F4 resolved)`), AI-verified (`PASS WITH DOCUMENTED NON-BLOCKING GAP`, as recorded in the operator's session and root `CLAUDE.md`), and **human-approved by the operator in-session on 2026-09-24**. The first repository record of that approval was root `CLAUDE.md` (uncommitted at the time of this correction); this section records it in the plan (GS-1 precedent, §18.14.6). It approves the remediation only and does not approve or authorize `EXE-P0.2.B`. The design note is a Tier-5 unit artifact: it binds that unit's decisions, does not override Tier 1–3 documents, and is not rewritten here; two points where this correction differs from it are stated below. The "Status after v1.0.10" bullets in §18.14.7 are the v1.0.10 position, retained as history; "Status after v1.0.11" below supersedes them.

**Decisions recorded (explicit operator decisions; not source-derived).**

| Decision | Recorded decision | Where represented |
|---|---|---|
| D-A (2026-09-24, note §1) | Ledger mapping plus a producer: baseline measurements come from the CostLedger (INTF-047) through declared field mappings and a request-to-entry retrieval contract; only `verified = true` entries are consumed; `accounting/` owns the retrieval realization and a producer unit owns delivering Path A measurements into the ledger; both units are registered. Does not revise HQ-1 | `interfaces.md` §18, §28.1, §28.2, §40.2 notes; this section |
| D-B † (2026-09-24) | A distinct baseline-only record is returned by `run_baseline()`; `EvaluationRun` keeps comparison semantics; revises HQ-2's clause "INTF-030 is not modified for P0 convenience" only | `interfaces.md` §18 schema and notes, §24, §36; §18.14.6 note |
| D-C (2026-09-24) | Baseline interface and schemas in `evaluation/`, runner in `benchmarking/`; `report_regression()` undeclared. **Narrowed** by the 2026-09-25 decision below: no second interface is declared at P0 | `interfaces.md` §18 notes; §18.5 B row |
| D-D (2026-09-24) | Cache effects not applicable to a pure BASELINE run; the §40.2 Observability line is a slice-scope tension under HQ-1; quality/task producer and `SOURCE-GAP-EXECPLAN-09` carried forward | `interfaces.md` §18 notes and §40.2; `eval.md` notes |
| Operator decisions (2026-09-25) | (a) `EXE-P0.2.B` has a contract-level DoD with a clearly labelled test-fixture entry and claims no live measurement; the producer unit is not a prerequisite of it; live measurement is explicitly deferred at Gate P0.2. (b) For one `(tenant_id, request_id)`, exactly one ledger entry is a measurement; zero or several mean no measurement (the count basis is fixed by decision (i-1) below). (c) `baseline_cost` <- the retained ledger `baseline_cost` (human-declared mapping, not source-derived). (d) `latency_ms_baseline` <- `performance.e2e_latency_ms`. (e) Canonical name `BaselineEvaluationRecord`; it carries the identity fields `run_id`, `request_id`, `timestamp` and `run_type`, and `tenant_id`, `currency`, `schema_version`, `source_entry_id`, `baseline_cost` and `latency_ms_baseline`. (f) `run_optimized()`/`compare()` are not declared in Java at P0 and stay documented in INTF-030; the fallback `compare(baselineRecord, EvaluationRun)` was not chosen. (g) Authorized files for this correction: `docs/interfaces.md`, `docs/eval.md`, `docs/implementation-plan.md`, `docs/execution-plan.md`, `docs/execution-plan-p0-steps.md` (the operator runbook), root `CLAUDE.md` (governance state only). (h) **Human contract decisions dated 2026-09-25, not established by any source:** the initial `schema_version` of `BaselineEvaluationRecord` is `1.0.0`; the source-entry field is `source_entry_id: string`, identifying the `CostLedgerEntry` (its `entry_id`) from which the measurement was constructed; the record carries `run_type` with the existing `EvaluationRun` semantic (`BASELINE`, `OPTIMIZED`, `SHADOW`) and the value `BASELINE` for every record produced by `EXE-P0.2.B`. (i) **Human contract decisions dated 2026-09-25 (after the pre-commit review), not established by any source:** (i-1) *count basis, contract semantics — count-all-then-verify:* the retrieval identifies all ledger entries matching `(tenant_id, request_id)` and determines cardinality across all of them; exactly one matching entry is consumed, only when `verified = true`; zero or more than one means no measurement, so a verified entry plus an unverified one is *several* and yields no measurement (this count basis is not established by any frozen source; it is an explicit human contract decision; fail-closed behaviour preserved); (i-2) *no-measurement outcome — operation failure:* when a valid baseline measurement cannot be acquired, `run_baseline()` fails without returning a `BaselineEvaluationRecord` (declared return stays non-null; no nullable record, no outcome wrapper, no new `ControlPlaneError` code or `error_class` value, no `PartialSuccess`, no other error schema); the concrete failure mechanism is a unit-level concern until an authoritative error-transport contract exists; (i-3) *versioning:* the `interfaces.md` document Version stays 1.2.0 with an explicit amendment-history and migration statement; no 1.3.0 or 2.0.0; no INTF-030 schema version is invented; §1.3 and §24.1 are unchanged; "no existing consumer" is an inference, not an authoritative exemption | `interfaces.md` §18, §24; §18.5, §18.10; this section |

**Provenance of the `BaselineEvaluationRecord` fields.** *Authoritative source (name and type):* `run_id`, `request_id`, `run_type`, `timestamp`, `baseline_cost`, `latency_ms_baseline` (`EvaluationRun`, `interfaces.md` §18); `tenant_id` (`conventions.md` §5.1); `schema_version` (`conventions.md` §4.3, §5.1); `currency` (`interfaces.md` §28.1; `conventions.md` §3.6). *Operator decision (mapping or inclusion):* `baseline_cost` and `latency_ms_baseline` mappings; inclusion of the identity fields, `tenant_id`, `currency`, `schema_version` and a field identifying the source ledger entry (whose name, `source_entry_id`, is a human contract decision below). *Human contract decisions of 2026-09-25 (not source-derived):* the `schema_version` value `1.0.0` (the sources establish only the versioning rules, `conventions.md` §4.3/§4.4 and `interfaces.md` §1.3, §24.1–§24.4, and the `1.0.x` compatibility floor), the name and type `source_entry_id: string`, and the carrying of `run_type` (the design note `EvaluationMeasurementReconciliation.md` §3, line 78, already treats `run_type` as an identity field). *Derived consequences:* the record's `request_id`, `tenant_id` and `currency` follow from the retrieval by `(tenant_id, request_id)` and the `baseline_cost` mapping (`interfaces.md` §18 notes); `run_id` and `timestamp` belong to the execution of `run_baseline()` (§26.1; `conventions.md` §5.1).

**Not decided (recorded).** The error class, error code and concrete failure mechanism of the no-measurement outcome — the outcome itself is decided (decision (i-2): the operation fails without a result); the mechanism is a unit-level concern until an authoritative error-transport contract exists (`SOURCE-GAP-EXECPLAN-13`, narrowed); a `verified` field in the INTF-047 schema block (not authorized; `-14`); inapplicable-versus-unmeasurable non-nullable ledger members (`-12`); the quality/task-success producer (`-11`); the Path A capture mechanism and the plan §17 overhead comparison (`-15`); the reconciliation of `compare()`'s `baseline` parameter (`-10`).

**DB-3.** The promotion of the decisions above from `REM-P0.2.B-01` into `interfaces.md` (with notes in `eval.md` and `implementation-plan.md`). DB-1 (the placeholder rule) and DB-2 are unchanged; DB-3 is the next free label. Like DB-2, it is the source-contract correction that §18.14.7 required before `EXE-P0.2.B` (§18.14.7 dependency diagram).

**Extension of §18.14's pre-execution mechanism.** §18.14.7 states that it "authorizes no other pre-execution remediation" and that "that unit must be registered by the source-contract correction before `EXE-P0.2.B`. This registration assigns no such unit." Those sentences describe the v1.0.10 registration and are retained as history. This v1.0.11 correction is the source-contract correction they name, and it extends the §18.14 remediation mechanism, explicitly and only, to two further pre-execution units: `REM-P0.2.B-02` and `REM-P0.2.B-03`. Each is a `REM-` ID under the `REM-P0.<n>.<letter>-<NN>` convention (§18.14.7), outside the 48 units and 54 checkpoints (§18.11.10), with the two-stage AI-verification-then-human-approval checkpoint (§18.12) and no automatic chaining (§18.11.12). Registration is authorized; execution is not. `REM-P0.2.B-02` changes files under `control_plane/accounting/`, part of Capability 1, which closed at Gate P0.1 (2026-09-23). That Gate approval is not revoked or reopened: the unit is a pre-execution remediation for `EXE-P0.2.B`, and its verification must confirm that Capability 1's ledger contract and tests are unchanged and green. This paragraph authorizes no other unit.

**`REM-P0.2.B-02` — Cost Ledger Request-to-Measurement Retrieval — Minimal Implementation (Remediation)**

| Field | Value |
|---|---|
| Commands | `Execute REM-P0.2.B-02` → AI Verification → `Approve REM-P0.2.B-02` |
| Precondition | (1) This v1.0.11 correction committed. (2) `REM-P0.2.B-01` approved (`e4cf1f5`; recorded above). (3) Capability Gate P0.1 approved (2026-09-23). Each is re-verified at pre-flight (§18.19.3) |
| Relationship to gaps | Realizes the retrieval contract whose definition (`interfaces.md` §18, §28.2) resolves `SOURCE-GAP-EXECPLAN-07` at source. Closes no gap by itself |
| Deliverable | In `control_plane/accounting/`, a tenant-first request-to-entry retrieval that realizes only the `get_request_cost(request_id, tenant_id)` subset of INTF-048 (`interfaces.md` §28.2) under the rule in the `interfaces.md` §18 notes: exactly one entry for `(tenant_id, request_id)` is a measurement; none or several is no measurement (the unit never chooses among several and never selects the most recent); **the count is taken over all matching entries, whatever their `verified` value, and the `verified = true` test is applied afterwards to the single matching entry (count-all-then-verify — a human contract decision of 2026-09-25)**; only a single matching `verified = true` entry is yielded to a baseline consumer. The interface's placement and the enforcement point of the verified-only condition are decided in the unit's Architect step within these constraints, without changing INTF-048's `CostLedgerEntry \| null` signature. The other three `CostReporter` methods, and their undefined types (`SessionCostSummary`, `TenantCostSummary`, `DateRange`), are not realized. *No matching entry*, *multiple matching entries* and *a single matching entry that is not `verified = true`* are documented distinctions only: each yields no measurement, and no new public error, error code or schema is introduced; how the unit tells them apart internally is its own enforcement mechanism |
| Files/Modules | `control_plane/src/main/java/com/eaioc/controlplane/accounting/**` and its tests only. Additions only: the existing `CostLedgerStore.write`/`read(tenantId, entryId)` behavior (append-only, tenant-first, duplicate rejection) and every `CostLedgerEntry` component are unchanged. No change to `core/`, `evaluation/`, `benchmarking/`, `pom.xml` or any document |
| Tests | Unit tests: a single matching entry that is `verified = true` is returned; another tenant's key returns none; an entry belonging to another tenant with the same `request_id` does not contribute to the cardinality for the requested tenant (it neither makes one matching entry several nor counts as a match); zero entries return none; two entries for one `(tenant_id, request_id)` return none whatever their `verified` values and are never resolved by picking one, including a `verified = true` entry plus a `verified = false` one (several, so none); a single matching `verified = false` entry is not yielded as a measurement; every pre-existing Capability 1 test is unchanged and green (`mvn clean test`) |
| Failure-Path Test | The zero-entry, several-entry (count-all-then-verify: a verified entry plus an unverified one is several and returns none), single-unverified-entry and cross-tenant cases above |
| Review / verification | Full §18.12.1 checklist and §18.12.3 report. Routing per the `eaioc-agent-orchestration` skill: PRODUCTION-CODE + API/INTERFACE/CONTRACT + DATA/PERSISTENCE + SECURITY (tenant isolation): Architect (new public interface, cross-package dependency), Reviewer and Verifier at STEP level, with a GOVERNANCE RECORD annex |
| Definition of Done | (1) Retrieval exists per the rule. (2) Tenant isolation is structural. (3) No fabricated, placeholder or sentinel value. (4) INTF-048's signature semantics unchanged; no `verified` field added to INTF-047. (5) Existing tests unchanged and green. (6) No claim of a live measurement (the unit retrieves; nothing produces entries). (7) AI Verification `PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`. (8) Human approval |
| Blocking rule | `AI VERIFICATION: BLOCKED` if a representation of "several entries" would need a choice among entries; if `CostLedgerEntry`, INTF-047 or INTF-048 semantics would have to change; or if any file outside scope changes |
| Commit | One remediation commit: `P0-2.B-REM-02: Cost Ledger Request-to-Measurement Retrieval — Minimal Implementation (Remediation)` |
| Approval | Explicit `Approve REM-P0.2.B-02`, valid only after a satisfactory AI verdict. It approves this remediation only; it is not approval, eligibility or authorization of `EXE-P0.2.B` |

**`REM-P0.2.B-03` — Path A Baseline Measurement Producer — Contract / Design (Remediation)**

| Field | Value |
|---|---|
| Commands | `Execute REM-P0.2.B-03` → AI Verification → `Approve REM-P0.2.B-03` |
| Precondition | (1) This v1.0.11 correction committed. (2) `REM-P0.2.B-01` approved. Re-verified at pre-flight. It does not require `REM-P0.2.B-02` |
| Relationship to gaps | Investigates `SOURCE-GAP-EXECPLAN-11`, `-12` and `-15`; closes none by itself. **Not a prerequisite of `EXE-P0.2.B`** (operator decision). Its incompleteness is the explicit deferral recorded at Gate P0.2 (§18.10). It is registered as a design unit because §18.14.2 forbids committing a design decision together with the implementation that depends on it and `-11`, `-12`, `-15` leave a producer's scope unspecified |
| Deliverable | A design artifact that investigates, from the authoritative sources, how a Path A (baseline) measurement of a run executing outside EAIOC (§14, §16) would be delivered into the ledger as a genuine `verified = true` entry: (i) capture mechanism and proving-lab placement (§3, §16; no unit builds them today); (ii) the producer of each non-nullable INTF-047 member (§28.1); (iii) the semantics of an inapplicable-versus-unmeasurable non-nullable member on an unoptimized entry (`-12`); (iv) the quality/task-success producer question (`-11`); (v) whether a `verified = true` Path A entry is honestly attainable at P0, or a recorded finding that it is not. Any option that would change §28.1, HD-4/DB-1 or D-A is presented as a revision for explicit human decision, never a default. Nothing is pre-decided or invented |
| Files/Modules | A design note only, beside the future package path under `control_plane/` (location fixed at pre-flight); no `src/`, `interfaces.md`, plan or runbook change |
| Tests / Failure-Path Test | Contract-conformance review against the live `interfaces.md` §28.1; N/A (design stage) |
| Review / verification | AUTHORITATIVE-DOC: Architect and Verifier at STEP level; GOVERNANCE RECORD annex; Reviewer only if implementation files change (none may) |
| Definition of Done | (1) Each of (i)–(v) is answered from sources or escalated as a human decision. (2) No placeholder or fabricated measurement. (3) No live measurement claimed. (4) Any implementation unit needed is described only; it is registered by a later user-directed correction. (5) `SOURCE-GAP-EVAL-01` and `SOURCE-GAP-IRG-02` remain open unless independently closed. (6) AI Verification `PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`. (7) Human approval |
| Blocking rule | `AI VERIFICATION: BLOCKED` if a decision would have to be assumed, a value or semantics invented, or any file outside scope changed |
| Commit | One remediation commit: `P0-2.B-REM-03: Path A Baseline Measurement Producer — Contract / Design (Remediation)` |
| Approval | Explicit `Approve REM-P0.2.B-03`. It approves this remediation only; it does not authorize `EXE-P0.2.B` and does not lift the Gate P0.2 deferral |

**Prerequisite relationships (derivation).** `REM-P0.2.B-02` precedes `EXE-P0.2.B` as a derived consequence: D-A gives the retrieval realization to `accounting/` (note §1); HQ-1 forbids inventing a request-to-ledger-entry lookup (§18.14.6); `EXE-P0.2.B`'s authorized files exclude `accounting/` (§18.5); `CostLedgerStore` offers only `write` and `read(tenantId, entryId)`; so `EXE-P0.2.B` cannot obtain a measurement unless the realization exists, and §18.15 makes that a hard guard (§18.14.7 requires such a unit to be registered before `EXE-P0.2.B`). `REM-P0.2.B-03` is **not** a prerequisite of `EXE-P0.2.B`, by operator decision; §18.10 records the corresponding explicit deferral at Gate P0.2.

**Status after v1.0.11.**
- `REM-P0.2.B-01`: **EXECUTED (`e4cf1f5`), AI-VERIFIED, HUMAN-APPROVED (2026-09-24)**.
- `REM-P0.2.B-02`: **REGISTERED / NOT EXECUTED**. Eligible once this correction is committed.
- `REM-P0.2.B-03`: **REGISTERED / NOT EXECUTED**. Not a prerequisite of `EXE-P0.2.B`; not scheduled by this plan.
- `SOURCE-GAP-EXECPLAN-07`/`-08`: **RESOLVED AT SOURCE**; `-09`: **NARROWED, still open**; `-10` to `-15`: registered (§38; status updates are additive, the original rows are retained).
- `SOURCE-GAP-EVAL-01`: OPEN (unchanged) — `RegressionReport` remains undefined in `interfaces.md` §18 and `report_regression()` is not declared; not closed by v1.0.11. `SOURCE-GAP-IRG-02`: OPEN (unchanged) — no interim telemetry path is documented for the Observability P0 item; Observability stays outside this execution slice (§3) and no Observability read path is introduced (HQ-1); not closed by v1.0.11.
- `EXE-P0.2.B`: **NOT YET EXECUTABLE**. It requires `REM-P0.2.B-02` executed, AI-verified and approved; then pre-flight (§18.19.3), the §18.15 guard (with its v1.0.11 addition) and a Code Architect re-assessment. At that pre-flight only the concrete failure mechanism of the no-measurement outcome (`-13`, narrowed) is a unit-level matter; the outcome itself is decided. It is contract-level and fixture-based and claims no live measurement.

*(The "Status after v1.0.11" bullets above are the v1.0.11 position, retained as history; "Status after v1.0.12" below supersedes them.)*

**Status after v1.0.12.**
- `REM-P0.2.B-01`: **EXECUTED (`e4cf1f5`), AI-VERIFIED, HUMAN-APPROVED (2026-09-24)** — unchanged.
- `REM-P0.2.B-02`: **EXECUTED (`bf74ac3`), AI-VERIFIED (`PASS`), HUMAN-APPROVED (2026-09-27)**. This clears the named prerequisite of `EXE-P0.2.B` (below); it does not itself authorize, approve, or execute `EXE-P0.2.B`.
- `REM-P0.2.B-03`: **REGISTERED / NOT EXECUTED** — unchanged. Not a prerequisite of `EXE-P0.2.B`; not scheduled by this plan.
- `SOURCE-GAP-EXECPLAN-07`/`-08`/`-09`/`-10` to `-15`: unchanged from the v1.0.11 status above.
- `SOURCE-GAP-EVAL-01`/`SOURCE-GAP-IRG-02`: unchanged, OPEN.
- `EXE-P0.2.B`: **STILL NOT YET EXECUTABLE.** Its `REM-P0.2.B-02` precondition is now cleared, but its own pre-flight (§18.19.3), a fresh §18.15 guard check against the now-existing retrieval realization, and a Code Architect re-assessment have not run — none of those steps is performed by this correction. It remains contract-level and fixture-based and claims no live measurement; the Gate P0.2 deferral (§18.10) is unchanged.

*(The "Status after v1.0.12" bullets above are the v1.0.12 position, retained as history; "Status after v1.0.13" below supersedes them.)*

**Status after v1.0.13.**
- `REM-P0.2.B-01`/`REM-P0.2.B-02`: unchanged from the v1.0.12 status above.
- `REM-P0.2.B-03`: **REGISTERED / NOT EXECUTED** — unchanged. Not a prerequisite of `EXE-P0.2.B`; not scheduled by this plan.
- `SOURCE-GAP-EXECPLAN-07`/`-08`/`-09`/`-10` to `-15`, `SOURCE-GAP-EVAL-01`/`SOURCE-GAP-IRG-02`: unchanged.
- `EXE-P0.2.B`: **EXECUTED (`a2d022f`), AI-VERIFIED (`PASS`), HUMAN-APPROVED (2026-09-27).** Full 92-test suite passing. Reviewed by Architect (`APPROVED FOR IMPLEMENTATION`), Reviewer (`PASS WITH REQUIRED FOLLOW-UP` — one LOW finding, a missing `serialVersionUID`, fixed in the same commit) and Verifier (`CONFORMANT WITH DOCUMENTED GAPS`). **Disclosed, not concealed:** the Architect/Reviewer/Verifier routing ran after implementation rather than before, deviating from §18.19.4/§18.19.5's normal sequence; all three reviews found no required design change because of it. Still contract-level and fixture-based; live Path A end-to-end baseline measurement remains NOT DEMONSTRATED — explicitly deferred (Gate P0.2, §18.10).
- `EXE-P0.2.C`: **NOT EXECUTED, NOT AUTHORIZED.** `Approve EXE-P0.2.B` approved only that one sub-phase; it does not chain to `EXE-P0.2.C` (§18.11.12, no automatic chaining).
- **Capability Gate P0.2: NOT AUTHORIZED.** Not reachable until Sub-phases C–H are each separately executed and approved (§18.10).

```
v1.0.11 correction committed
        ↓
Execute REM-P0.2.B-02 → AI Verification (Architect + Reviewer + Verifier) → Approve REM-P0.2.B-02
        ↓
revalidation: Execute EXE-P0.2.B → §18.15 guard (+ v1.0.11 addition) → pre-flight → Code Architect re-assessment → AI Verification → Approve EXE-P0.2.B
        ↓
… EXE-P0.2.C–H … Capability Gate P0.2 (live Path A measurement: explicitly deferred, §18.10)

REM-P0.2.B-03: registered; run when the operator directs; not a prerequisite of any step above
```

#### 18.14.9 Post-Gate first-execution remediation units — registration of `REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01`, `REM-P0.1.B-04` and `REM-P0.6.C-01` (proposed in v1.1.20; approved and registered in v1.1.21, EAIOC-DELIVERY-04)

**Status of this subsection (v1.1.21): Q1–Q13 and the two additional interpretations are HUMAN-APPROVED (2026-11-06, EAIOC-DELIVERY-04); the five units are REGISTERED / NOT EXECUTED; no unit is execution-authorized.** This subsection was PROPOSED in v1.1.20 (`b4f1140`), whose parent committed version was v1.1.19. Status vocabulary used below is the plan's existing vocabulary, and no new state is introduced: *human-approved decision* (a Q decision or interpretation approved by the human and recorded in this plan with its date and source); *REGISTERED / NOT EXECUTED* (the §18.14.8 wording: the unit exists in the plan and has not been executed); *eligible* (the §18.17 "NEXT UNIT ELIGIBLE" sense: preconditions met); *explicitly executed* only on the human's own `Execute` command (§18.11, §18.11.12, §18.20.P); *AI-verified* and *human-approved* as applied to an implementation (§18.12, §18.17). None of the implementation states (executed, AI-verified, human-approved) has occurred for any of the five units, and a human-approved decision is never an executed, AI-verified or human-approved implementation. **[v1.1.22 note: the statements above that none of the implementation states has occurred for any of the five units, and that no unit has been executed, are superseded for `REM-P0.4.B-01` only by the v1.1.22 update below; they remain accurate for `REM-P0.1.B-03`, `REM-P0.5.C-01`, `REM-P0.1.B-04` and `REM-P0.6.C-01`.]** **[v1.1.23 note: those same statements are now also superseded for `REM-P0.1.B-03` by the v1.1.23 update below; they remain accurate for `REM-P0.5.C-01`, `REM-P0.1.B-04` and `REM-P0.6.C-01`.]** **[v1.1.24 note: those same statements are now also superseded for `REM-P0.5.C-01` by the v1.1.24 update below; they remain accurate for `REM-P0.1.B-04` and `REM-P0.6.C-01`.]** **[v1.1.25 note: those same statements are now also superseded for `REM-P0.1.B-04` by the v1.1.25 update below; they remain accurate for `REM-P0.6.C-01` only.]**

**Update in v1.1.22 (2026-11-14, EAIOC-DELIVERY-08): `REM-P0.4.B-01` is EXECUTED, AI-VERIFIED and HUMAN-APPROVED.** Approval: the operator's explicit `Approve REM-P0.4.B-01`, issued in the Claude Code session on 2026-11-14 (session text; also recorded in `CLAUDE.md` and the operator runbook). Commits: `2abf4af` (implementation) and `db79362` (human-authorized corrective follow-up, a disclosed exception to the one-commit-per-unit rule; not a second unit). AI Verification `PASS WITH DOCUMENTED NON-BLOCKING GAP`; full suite 346/346. The approval covers this unit and those two commits only. It does not approve any other unit, closes no source gap, and leaves two human decisions the unit raised OPEN, with no identifier registered for either: **Request A** (currency of `OptimizationPolicy.max_cost_per_request` and `max_monthly_cost`; Definition of Done (4) is met by escalation plus the interim BLOCK, not resolved) and **Request B** (no approved production tokenizer source or certification; hard-constrained requests fail closed). Production consequence until they are decided: every request carrying a cost cap or an input-token limit, and every request under a policy that sets `max_cost_per_request`, is BLOCKed. The unit is a plain, un-integrated class: no composition root and no provider port exist (`REM-P0.5.C-01`, `REM-P0.6.C-01`). **Carried into the pre-flights of `REM-P0.5.C-01` and `REM-P0.6.C-01`:** Requests A and B; the cache-write limitation (the conservative input estimate is an upper bound only while no provider-native cache write is requested or performed, and no cache-write rate is carried); and the four LOW Architect documentation observations recorded in the Correction History. No definition, dependency, acceptance criterion or common precondition of any unit is changed.

**Update in v1.1.23 (2026-11-16, EAIOC-DELIVERY-10): `REM-P0.1.B-03` is EXECUTED, AI-VERIFIED and HUMAN-APPROVED; INTEGRATED: NO.** Approval: the operator's explicit `Approve REM-P0.1.B-03`, issued in the Claude Code session on 2026-11-16 (session text; also recorded in `CLAUDE.md` and the operator runbook). Commit: `7393cb0` (parent `464977b`; executed 2026-11-14), one commit of 16 files under `accounting/measurement/` (design record, 8 production classes, 7 test classes); no other file, and no approved P0 class, changed. Tests: **422/422 in the full workspace** (0 failures, 0 errors, 0 skipped; Java 25.0.1, Maven 3.9.9, no heap cap) **of which 11 are user-owned untracked `journey/*` tests; 411/411 on the committed tree alone** (journey package excluded); 76 new tests. The original Architect/Reviewer/Verifier verdicts are self-attested prose in the commit message (reports not preserved); the independently re-derived evidence is the 2026-11-16 post-commit verification — a fresh read-only Verifier, `CONFORMANT WITH DOCUMENTED GAPS`, no HIGH finding — and the test reproduction. The approval covers this unit and that commit only, does not reopen Gate P0.1, closes no source gap, and leaves **Request A** and **Request B** OPEN. **Not integrated:** nothing outside the `accounting/measurement` package calls the writer or the store; composition is owned by `REM-P0.6.C-01` (`SOURCE-GAP-EXECPLAN-40` open). **Carried limitations (Definition of Done (5), disclosed, not closed):** convention-enforced sanctioned path (public `CostLedgerStore.write` can bypass it; `REM-P0.6.C-01` must use `ExecutionLedgerWriter` exclusively); best-effort, non-atomic existence check; in-memory and process-lifetime only (durable persistence ADR-gated); caller-asserted provenance with no enforcement for derivation inputs held outside an attempt. **Carried into the `REM-P0.6.C-01` pre-flight, undecided:** record every attempt including a rejected duplicate and never call a duplicate a retry; the Q9 reject-versus-same-result tension (note (e)); the permanent resubmission block after a failed first execution. No new idempotency policy is decided here. No definition, dependency, acceptance criterion or common precondition of any unit is changed.

**Update in v1.1.24 (2026-11-18, EAIOC-DELIVERY-11): `REM-P0.5.C-01` is EXECUTED, AI-VERIFIED and HUMAN-APPROVED; INTEGRATED: NO.** Approval: the operator's explicit `Approve REM-P0.5.C-01`, issued in the Claude Code session on 2026-11-18 (session text; also recorded in `CLAUDE.md` and the operator runbook). Commit: `f1b413e` (parent `4885b78`; executed 2026-11-18), one commit of 15 files (design record, 8 production classes in `providers.adapters`, 6 test-tree files incl. the public test double `ScriptedExecutionPort`); no other file, no `pom.xml` change, no approved P0 class and no `core/` type changed. Tests: **471/471 in the full workspace** (0 failures, 0 errors, 0 skipped; Java 25.0.1, Maven 3.9.9, no heap cap) **of which 11 are user-owned untracked `journey/*` tests; 460/460 on the committed tree alone** (journey package excluded); 49 new tests; before the unit 422 and 411 respectively. Verification: Architect pre-flight `APPROVED WITH CONDITIONS` (all seven applied); Reviewer `PASS WITH REQUIRED FOLLOW-UP` then `PASS` on delta round 1; Verifier `CONFORMANT WITH DOCUMENTED GAPS` (it did not run Maven; the test evidence is the implementation session's own); unit verdict `PASS WITH DOCUMENTED NON-BLOCKING GAP`. The approval covers this unit and that commit only, closes no source gap, ratifies nothing (`ADR-0005` stays `PROPOSED`) and leaves **Request A** and **Request B** OPEN. **Not integrated:** no production code calls `ExecutionPort`; composition is owned by `REM-P0.6.C-01` (`SOURCE-GAP-EXECPLAN-40` open); the port is a single-attempt provider-neutral boundary, not a production provider integration and not the full `LLMProvider`; `ScriptedExecutionPort` is a test double and no real vendor adapter exists. **Carried limitations (disclosed, not closed):** `input_tokens`/`output_tokens` non-nullable per `interfaces.md` §7.2 (an adapter that cannot report them must fail with a typed provider failure, never return zeros) while cached-input, reasoning and the other nullable values stay `null` when unavailable; `promptContent` is a flattened string pending the composing layer; result `content` is narrowed to `String`; `maxOutputTokens` ≥ 1 is a plausibility guard, not a sourced rule; no reusable contract-test base for a future real adapter; typed failures have no message or cause parameter, add no `ControlPlaneError` code (mapping belongs to `REM-P0.6.C-01`) and no retry policy is invented; a non-null `cacheWriteTokens` is data only and invalidates the `REM-P0.4.B-01` conservative upper-bound claim; `REM-P0.1.B-04` must map `null` usage to `NOT_MEASURED`, never zero. The `REM-P0.4.B-01` limitations (Requests A and B, the cache-write pricing limitation, four LOW observations) and the `REM-P0.1.B-03` limitations and undecided Q9 items stand unchanged. No definition, dependency, acceptance criterion or common precondition of any unit is changed.

**Update in v1.1.25 (2026-11-19, EAIOC-DELIVERY-12): `REM-P0.1.B-04` is EXECUTED, AI-VERIFIED and HUMAN-APPROVED; INTEGRATED: NO.** Approval: the operator's explicit `Approve REM-P0.1.B-04`, issued in the Claude Code session on 2026-11-19 (session text; also recorded in `CLAUDE.md` and the operator runbook). Commit: `ac194a8` (parent `ec507e7`; executed 2026-11-18), one commit of 18 files (the matrix and design record, 11 production classes in the new package `accounting.producer`, 6 test-tree files); no other file, no `pom.xml` change, no approved P0 class and no `core/` type changed. Tests: **536/536 in the full workspace** (0 failures, 0 errors, 0 skipped; Java 25.0.1, Maven 3.9.9, no heap cap) **of which 11 are user-owned untracked `journey/*` tests; 525/525 on the committed tree alone** (journey package excluded); 65 new tests; before the unit 471 and 460 respectively. Verification: Architect pre-flight `APPROVED WITH CONDITIONS` (C1–C9 applied); Reviewer `PASS WITH REQUIRED FOLLOW-UP` then `PASS` on delta round 1; Verifier `CONFORMANT WITH DOCUMENTED GAPS` (it did not run Maven; the test evidence is the implementation session's own); unit verdict `PASS WITH DOCUMENTED NON-BLOCKING GAP`. The approval covers this unit and that commit only, does not reopen Capability Gate P0.1, approves no integration, closes no source gap, ratifies nothing (`ADR-0005` stays `PROPOSED`) and leaves **Request A** and **Request B** OPEN. **Not integrated:** no production code calls `ExecutionEntryProducer`; composition is owned by `REM-P0.6.C-01` (`SOURCE-GAP-EXECPLAN-40` open). **What the unit establishes:** a producer that writes one ledger entry per execution only through `ExecutionLedgerWriter` and keeps provenance in the measurement record; a committed field-source matrix classifying all 58 canonical members, each in exactly one class (6 directly measured, 4 derived, 1 contract-authorized inapplicable, 34 not yet measured, 13 requiring a future source or decision) plus 16 retained non-canonical members; only 10 canonical members can be evidenced from real P0 inputs, so every real-input entry is `verified = false`; `verified = true` is reachable only from a labelled `src/test` fixture. **Carried limitations (disclosed, not closed):** the `verified` rule also requires the 16 retained members (stricter than the row); provenance for 17 members is in `ProducedEntry`, not the persisted record (64-measurement cap); the retained actual-token mappings and `retained.actual_cost` are inferred, not ratified; the `currency`/`pricing_version` attribution placeholders are not members (fixture-only edge, carried into the `REM-P0.6.C-01` pre-flight); cost is left not measured wherever the corpus does not define cached-token inclusion, cache-write pricing or reasoning-token pricing (a cache read or write reported above zero also blocks `cost.input`); the package-private evidence channel and its tests are the injection boundary; no logging; all `REM-P0.4.B-01`, `REM-P0.1.B-03` and `REM-P0.5.C-01` limitations stand. No definition, dependency, acceptance criterion or common precondition of any unit is changed.

**Update in v1.1.26 (2026-11-27, operator-directed): `REM-P0.6.C-01` is EXECUTED, AI-VERIFIED and HUMAN-APPROVED; the composition root exists (deterministic test adapter only); `REM-P0.6.C-02` is REGISTERED / NOT EXECUTED.** Approval: the operator's explicit instruction of 2026-11-27 headed "APPROVE REM-P0.6.C-01 + PLAN SYNC + E1 REGISTRATION" authorizing the "formal approval recording for REM-P0.6.C-01, based on commit 158609a7fb57a0df5763f794e4ce9a6547817ef6" (session text, not a repository file; the literal canonical command string `Approve REM-P0.6.C-01` was not used, and the instruction's own wording is the approval evidence recorded here). Commit `158609a7fb57a0df5763f794e4ce9a6547817ef6` (`158609a`, parent `ab32603`, committed locally 2026-11-27 on the operator's explicit staging-and-commit instruction for the reviewed 13-file candidate): 13 files, all added, 2,076 insertions — 6 production classes in the **new** package `com.eaioc.controlplane.application` (`AssemblyOverhead`, `CentralExecutionLayer`, `ControlPlaneConfiguration`, `EaiocApplication`, `ExecutionCommand`, `ExecutionOutcome`), 5 test classes in `src/test/.../application/` (`ApplicationScopeTest`, `CentralExecutionLayerTest`, `CompositionRootWiringTest`, `ConcurrentResubmissionTest`, `ExecutionTestSupport`) and the 2 previously untracked journey tests (`P0JourneyTest`, `P0SpringWiringTest`, absorbed by the operator's decision A; the only change to them is one Javadoc paragraph each). No `pom.xml`, `docs/`, ADR, `core/` type or approved P0 class changed; the operator's `.vscode/settings.json` and `control_plane/core/ContextEngineFoundation.md` modifications were not included. Tests: **567/567 in the full workspace** (0 failures, 0 errors, 0 skipped; Java 25.0.1, Maven 3.9.9, offline `-o`), 31 of them new in the `application` package (baseline 536, of which the 11 journey tests were then untracked); the run was made on the working tree whose 13 candidate files are identical to the commit (no source file was edited after it) and was **not re-run after the commit**. Verification (subagent verdicts recorded in-session, self-attested, not human approval): Architect pre-flight `APPROVED WITH CONDITIONS` (conditions applied); Reviewer `PASS WITH REQUIRED FOLLOW-UP` at the original review and at the delta re-review (all findings fixed; two final LOW follow-ups were test-only additions made after the delta report — the post-assembly test now also asserts both gate phases ran, and an `ExecutionCommand.toString` redaction test — and were **not independently re-reviewed**); Verifier `CONFORMANT WITH DOCUMENTED GAPS` at both reviews (it did not run Maven); unit verdict `PASS WITH DOCUMENTED NON-BLOCKING GAP`. State separation: IMPLEMENTED yes; TESTED yes; COMMITTED yes (`158609a`); AI-VERIFIED yes; HUMAN-APPROVED yes (this unit and that commit only); **the composition root and central execution layer now exist and are wired to the approved components, proved against a deterministic test adapter only — there is no real provider, so this is not a runnable product**; Capability Gate P0.6 is not reopened and **no gate is approved by this record**. `SOURCE-GAP-EXECPLAN-40`: the implementation remediation is delivered but the gap is **not closed** (its closure needs its own independent verification and a separate human approval, §18.14.9 Definition of Done (3)); `-12`, `-15`, `-45`, `-46`, `-52` and Requests A and B are unchanged and open. Documented residuals (disclosed, none closed): duplicate admission is best-effort and **not atomic** (`ConcurrentResubmissionTest` characterizes it: both concurrent callers reach the provider, one response is returned, the loser fails closed with `ACCOUNTING_RECORD_FAILED`, one ledger entry remains, both attempts are kept in the measurement record); a failed first execution **permanently consumes its request id** (Q9 consequence; no retry or reset semantics exist in any source and none was built); **no durable audit sink** (gate WARNINGs are logged and carried in the outcome; `SOURCE-GAP-EXECPLAN-01`/`-35` open); the prompt-region flattening (newline-joined, empty regions skipped) is an **interim unit-local choice**; with production defaults (empty pricing, no tokenizer, no `AssemblyOverhead`, no `ExecutionPort`) every request is BLOCKed or refused, so a real execution still needs a provider adapter (a human decision beyond Q12; `ADR-0005` stays `PROPOSED`), an operator-supplied framing-allowance value and, for hard cost or input constraints, Request B; `CENTRAL_EXECUTION_COMPLETED`/`CENTRAL-EXECUTION` are local identifiers and `span_id` is a fresh UUID (`SOURCE-GAP-EXECPLAN-29`); there is no test for the reconciliation-skipped warning line and none asserting the writer's duplicate-rejected warning; no standalone design record exists for the unit (its limitations live in the class Javadoc); the journey-test content evidence is self-recorded (removing exactly the added Javadoc paragraph reproduces the SHA-256 recorded before the edit, `b48cdd9d…c4c5` and `2e9179ca…664a`; the files were untracked, so no independent baseline exists). The approval covers this unit and commit `158609a` only, ratifies nothing and authorizes no execution. **`REM-P0.6.C-02` is REGISTERED / NOT EXECUTED (v1.1.26), registered on the operator's instruction of 2026-11-27; it is not execution-authorized.** **H-R1 disposition (accepted by the operator for this registration):** REM-P0.6.C-02 is accepted provisionally as the identifier for this bounded execution-overhead measurement experiment. The REM prefix is retained under the current plan grammar without introducing a new identifier class or changing the grammar. This decision applies to this registered experiment and does not establish a blanket naming precedent.

**Authority and scope.** Approval source: explicit operator instruction in EAIOC-DELIVERY-04, a user-authored prompt dated 2026-11-06 in the session, which is the authorization record and is not itself a repository file. The human approved Q1–Q13 and two interpretations, subject to the qualifications recorded below, and authorized this amendment, its independent reviews and its local Git commit. The approval applies only to the decisions explicitly covered. It approves no engineering implementation, which remains subject to its own execution, verification and human approval; it approves no unrelated proposed contract; it closes no source gap; and it executes, verifies and approves no unit. It modifies no Java, test, build file, contract (`interfaces.md`, `architecture.md`, `conventions.md`) or ADR. It does not ratify `ADR-0005` (it stays `PROPOSED`; Q12 authorizes only a limited interim port) or any other proposed contract, does not change the 58-field canonical schema, and does not settle tenant/organization identity semantics. Each unit needs its own explicit `Execute` command (§18.11), and the no-chaining rule (§18.11.12, §18.20.P) applies unchanged: registration, eligibility and execution authority remain separate.

**Why these units exist (HISTORICAL EVIDENCE, read-only investigation EAIOC-DELIVERY-01/-02).** The six P0 capabilities are independently approved, but no production request path can execute once: (PD-1) `PolicyBudgetEnforcer.enforceRequestBudget` retrieves the verified ledger entry of the very request it gates, and an entry for a new request does not exist before execution, so the first request is always blocked with `LEDGER_MEASUREMENT_UNAVAILABLE`; (PD-2) the count-all-then-verify rule (§18.14.8; `interfaces.md` §18) makes a second ledger entry for one `(tenant_id, request_id)` invalidate the measurement, with no lifecycle that says which single entry an execution produces; (B3) no component measures the 58 canonical fields, so every honest entry is `verified = false`; there is no provider-neutral execution port; and there is no production composition root (`SOURCE-GAP-EXECPLAN-40`). The investigation reports are session evidence, not repository records, and the two DELIVERY-01 test files are untracked test-tree files, neither `EXE-P0.*` evidence nor Gate evidence.

**Extension of §18.14's remediation mechanism.** Remediation units carry a `REM-` ID, not an `EXE-P0` ID, and are not counted among the 48 atomic units or the 54 gated checkpoints (§18.11.10 unchanged). §18.14.7 and §18.14.8 each extended the mechanism explicitly and only for named units. This subsection extends it, explicitly and only, to the five units below (approved with Q13), as **post-Gate** product-integration remediation. Like `REM-P0.2.B-02`, units that add files to an approved capability's package do not revoke or reopen that capability's Gate (Gate P0.1–P0.6 approvals are preserved unchanged); each such unit's verification must confirm the approved capability's contract and tests are unchanged and green. "Capability 7 does not exist" (Correction History, v1.1.13 → v1.1.14) is unchanged: nothing here creates a Capability.

**ID assignment rule (Q13).** The plan's only remediation grammar is `REM-P0.<n>.<letter>-<NN>` (§18.14.7), in which `<n>.<letter>` names an existing registered unit. The grammar has no slot for a cross-capability integration unit, and no new grammar is invented. Each unit is therefore anchored to the approved unit whose delivered scope it completes or whose consequence it addresses, and `<NN>` continues that anchor's existing sequence (`P0.1.B` already has `-01` and `-02`, so the next are `-03` and `-04`). The anchor is a numbering anchor only. It is not a finding that the anchored unit was defective, and it reopens nothing. For `REM-P0.5.C-01` and `REM-P0.6.C-01` the anchors are the Sub-phase C integration units of the stages adjacent to the missing stage (prompt assembly before provider invocation; output controls after it); `SOURCE-GAP-EXECPLAN-40` records that no P0 unit's scope ever owned the composition work. Uniqueness: a search of `docs/`, root `CLAUDE.md`, `control_plane/` and `.claude/` found none of the five IDs before this amendment, and the existing REM IDs (`REM-P0.1.A-01/-02`, `REM-P0.1.B-01/-02`, `REM-P0.2.B-01/-02/-03`) are unchanged. The EAIOC-DELIVERY-03 request's working labels B–F (session text, not a repository record) are retained as aliases only; the identifiers were approved by the human with Q13 on 2026-11-06, and the anchoring rule is the drafter's rationale for them, an interpretation of §18.14.7 that is not separately approved text.

| Working label | Registered ID | Anchor | Title |
|---|---|---|---|
| Unit B | `REM-P0.4.B-01` | `EXE-P0.4.B` | Pre-Execution Cost Estimator and Budget Gate |
| Unit C | `REM-P0.1.B-03` | `EXE-P0.1.B` | Ledger Identity and Execution Measurement Lifecycle |
| Unit D | `REM-P0.5.C-01` | `EXE-P0.5.C` | Provider-Neutral Execution Port |
| Unit E | `REM-P0.1.B-04` | `EXE-P0.1.B` | Honest Canonical Measurement Producer |
| Unit F | `REM-P0.6.C-01` | `EXE-P0.6.C` | Production Composition Root and Central Execution Layer |

##### Human-approved decisions Q1–Q13 (APPROVED 2026-11-06; source: explicit operator instruction in EAIOC-DELIVERY-04; not source-derived)

**Approval record.** Each decision below was approved by the human operator on 2026-11-06. The authorization source for every row is the explicit operator instruction in EAIOC-DELIVERY-04 (a user-authored prompt in the session, which is the authorization record and is not a repository file). The first table records the approved decision and the units it affects. The second records, for each decision, its approval, its classification (clarification or new substantive decision), its technical reasoning, and the constraints and unresolved dependencies that apply. An approved decision is a decision only: it is not an executed, AI-verified or human-approved implementation.

| Decision | Approved decision (EAIOC-DELIVERY-04, 2026-11-06) | Units affected |
|---|---|---|
| **Q1** First-request budget strategy | **APPROVED.** Adopt pre-execution cost estimation followed by post-execution reconciliation. A first-time request must be evaluable without a previous verified ledger entry. Historical execution measurements may supplement prediction and analytics but are not a mandatory prerequisite for first-request execution. The estimator operates on trustworthy request information, applicable model limits and configured pricing | `REM-P0.4.B-01` |
| **Q2** Defensible upper-bound estimation | **APPROVED.** Hard budget enforcement requires a defensible upper-bound estimate that accounts for all provider-bound input, maximum permitted output, model output restrictions, the applicable reasoning-token allowance where supported, and the applicable input, output and reasoning pricing. Provider-bound input includes system instructions, developer instructions, sanitized user input, assembled context and any other content actually included in the provider request. If the required output cap or another necessary bound cannot be resolved, a hard-constrained request is denied. An expected or average token count is not a worst-case bound | `REM-P0.4.B-01` |
| **Q3** Pricing source | **APPROVED.** A provider-neutral, configuration-supplied and versioned pricing source supporting provider identification, model identification, input token rate, output token rate, reasoning token rate where applicable, pricing version, currency and effective configuration provenance. No provider price is hard-coded in business logic. For cost-constrained requests, missing required pricing fails closed. For requests without a hard cost constraint, unavailable pricing may be represented as unavailable for advisory analytics but is never fabricated. USD is the canonical comparison currency for the existing USD-denominated cost constraints, including `maxCostUsd`; all monetary comparisons use consistent currency and units; no unversioned or undocumented currency conversion is performed, and if an external pricing source uses another currency an explicitly configured and versioned conversion source is required before comparing it against USD constraints | `REM-P0.4.B-01`, `REM-P0.1.B-04` |
| **Q4** Budget precedence | **APPROVED.** When request-level and policy-level limits both apply the stricter applicable limit wins; a request may tighten a policy limit and cannot relax it. Applicable input-token limits are enforced before provider execution. The maximum output constraints of the request, policy and model are respected, and the effective output limit is the minimum of all valid applicable limits. No organization-level budget or isolation semantics are invented | `REM-P0.4.B-01` |
| **Q5** Token estimation and hard-constrained requests | **APPROVED WITH EXPLICIT QUALIFICATION.** A generic CL100K count is not an exact measurement of every provider/model tokenizer and is not automatically a defensible upper bound; provider/model-specific tokenization is preferred; approximate counts may serve clearly labelled advisory analytics and are not presented as exact measurements or guaranteed bounds. A hard-constrained budget request is a request or applicable policy imposing a maximum monetary cost or a maximum input-token limit; a maximum output-token constraint is also a hard execution constraint and is independently enforced. For a hard cost constraint the estimator establishes a defensible bound covering provider-bound input and maximum output. If the required tokenizer, token bound or other essential estimation data is unavailable, the affected hard-constrained request fails closed. Unrelated unconstrained advisory use is not blocked merely because an optional estimate is unavailable, provided all other mandatory security and policy controls permit execution | `REM-P0.4.B-01`, `REM-P0.5.C-01` |
| **Q6** Central execution and composition ownership | **APPROVED.** The central EAIOC execution/orchestration layer owns production composition, dependency injection, pre-execution policy-result enforcement, provider invocation control, output-processing orchestration, execution-result construction and post-execution cost reconciliation, and prevents external callers and individual provider adapters from bypassing mandatory policy gates. The production composition root and central execution layer belong to `REM-P0.6.C-01`, which owns the implementation remediation for `SOURCE-GAP-EXECPLAN-40`; implementing it does not automatically close the gap, whose closure remains subject to its existing verification and human-approval procedure. The component name and package follow existing repository naming and architecture conventions, and no existing component identifier is invented | `REM-P0.6.C-01` |
| **Q7** Policy result handling | **APPROVED.** The central layer enforces: ALLOW proceeds; BLOCK denies with no provider invocation; WARNING-only proceeds with a structured warning and the required evidence; BLOCK plus WARNING: BLOCK takes precedence; mandatory policy missing: deny; mandatory policy invalid: deny; mandatory measurement unavailable: fail closed where the applicable policy requires it. Warning-only execution never silently discards warning evidence; approved structured observability/audit mechanisms are used, and where durable audit evidence is mandatory but unavailable the layer does not silently proceed contrary to the governance requirement. Approved P0 result contracts are not modified solely to achieve this behavior | `REM-P0.4.B-01`, `REM-P0.6.C-01` |
| **Q8** Invalid policy | **APPROVED.** A missing mandatory policy, an invalid policy, an expired policy and a tenant-mismatched policy fail closed; no invalid policy is interpreted as an implicit ALLOW. Existing approved tenant semantics are used; `organization_id` is not inferred to be an authenticated security boundary and no organization-level identity resolution is invented | `REM-P0.4.B-01`, `REM-P0.6.C-01` |
| **Q9** Ledger identity and P0 measurement lifecycle | **APPROVED.** For the initial P0 unoptimized path: one actual execution ledger entry per `(tenant_id, request_id)` under the existing approved contract; a deterministic entry identity where the existing schema supports it; duplicate protection is enforced and a duplicate resubmission is rejected rather than creating misleading duplicate accounting entries; provider retries stay within the same logical execution record where the existing workflow contract supports it; baseline evaluation evidence stays in its evaluation-owned `BaselineEvaluationRecord`, referencing the actual execution ledger entry. A future counterfactual baseline and optimized-execution comparison uses a separately governed run/evaluation relationship. The canonical §28.1 uniqueness semantics are not silently changed. `SOURCE-GAP-EXECPLAN-15` stays open for the future relationship decision | `REM-P0.1.B-03` |
| **Q10** Unmeasured and inapplicable canonical measurements | **APPROVED.** Numeric zero is not substituted for unknown measurements, unmeasured values, missing data, unavailable quality evidence, or inapplicable stages without explicitly approved applicability semantics. An entry is not marked `verified = true` merely because unavailable fields were populated with zero. DB-1 placeholders are used only where the existing contract allows them, inside `verified = false` entries. An entry is marked verified only when all required canonical measurement fields are supported by trustworthy evidence or explicitly contract-approved applicability semantics. `SOURCE-GAP-EXECPLAN-12` stays OPEN, and a separate contract decision is required before any new not-applicable semantic is introduced | `REM-P0.1.B-04` |
| **Q11** Cost reconciliation source | **APPROVED.** The trusted in-process execution measurement is the source for immediate actual-cost calculation and reconciliation; reading the newly persisted ledger entry back to reconstruct the same measurement is not required. The relationship between the execution, its provider usage and its pricing provenance is preserved using the approved available schema. No new canonical ledger field is invented and the persistence contract is not silently changed; any additional durable provenance field is handled through a future contract decision | `REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.1.B-04` |
| **Q12** Interim provider-neutral execution port | **APPROVED WITH LIMITED SCOPE.** A minimal internal provider-neutral execution interface and a deterministic test adapter are authorized: no vendor-specific SDK dependency in the core; no hard-coded provider logic in core business components; provider-neutral request, result and usage semantics; the test adapter remains in `src/test`; no real external provider calls during deterministic local tests; no credentials embedded in source; a future path to multiple providers and adapter implementations is maintained. This is a limited implementation authorization: `ADR-0005` remains PROPOSED and this decision does not ratify its contents or any unrelated proposed interface contract | `REM-P0.5.C-01` |
| **Q13** Engineering unit registration and sequencing | **APPROVED.** The five engineering-unit definitions and identifiers are approved: `REM-P0.4.B-01` (pre-execution estimator and budget gate), `REM-P0.1.B-03` (ledger identity and measurement lifecycle), `REM-P0.5.C-01` (provider-neutral execution port), `REM-P0.1.B-04` (honest canonical measurement producer), `REM-P0.6.C-01` (production composition root and central execution layer). Dependencies: `REM-P0.4.B-01`, `REM-P0.1.B-03` and `REM-P0.5.C-01` have no dependency on each other; `REM-P0.1.B-04` depends on all three; `REM-P0.6.C-01` depends on all preceding units. Recommended sequential order: `REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01`, `REM-P0.1.B-04`, `REM-P0.6.C-01`. Execute commands are not chained: every unit keeps its own explicit execution, implementation verification and separate human approval | All five |

| Decision | Final human decision | Classification | Technical reasoning | Constraints and unresolved dependencies |
|---|---|---|---|---|
| **Q1** | **APPROVED 2026-11-06** (EAIOC-DELIVERY-04) | New substantive decision | PD-1: `PolicyBudgetEnforcer` looks up the ledger entry of the very request it gates, which cannot exist before execution. SGE already separates a projected cost before execution from recorded spend after it (`interfaces.md` §43.1). Prior-measurement prediction needs period-aggregate queries with no defined types; post-execution-only enforcement permits overspend and conflicts with "never silent overspend" (`architecture.md` §47.2.1) | SGE is not implemented; the decision is a human decision, not a frozen-source change |
| **Q2** | **APPROVED 2026-11-06** | New substantive decision | A hard cap is only meaningful against an upper bound; an unestablished bound cannot honestly be called "within budget" | Source of the reasoning-token allowance and model output limit (`ModelProfile` fields exist, `interfaces.md` §8.1, but no data source is implemented) |
| **Q3** | **APPROVED 2026-11-06** | Clarification of an existing requirement (configurable pricing, `pricing_version`: `conventions.md` §14.3, `architecture.md` §27.3) plus a new substantive rule (fail closed when needed pricing is unavailable; USD comparison basis) | Prices change and differ by provider; hard-coding them breaks provider neutrality (root rule 1); assuming zero would fabricate cost (rule 5) | Who authors and owns the pricing configuration is unassigned; relation to `ModelProfile`/profile registry. USD is approved for existing USD-denominated constraints including `maxCostUsd`; `interfaces.md` §20.1 does not state the currency of `OptimizationPolicy.max_cost_per_request`, so `REM-P0.4.B-01` must establish that basis from the sources and, if they do not, stops with a Human Decision Request |
| **Q4** | **APPROVED 2026-11-06** | New substantive decision | A request may only tighten policy, matching the conservative fail-closed posture (root rule 2); the two cap sources previously had no stated precedence | Organization-level budgets still need an adopted identity/scope contract (`SOURCE-GAP-EXECPLAN-46`) and are not introduced |
| **Q5** | **APPROVED WITH QUALIFICATION 2026-11-06** | New substantive decision, building on existing statements that the T1.1 counter is a local estimator and not the provider billing tokenizer (`interfaces.md` §44.4, `HD-CG-P0.3-09`; `edge-cases.md` EC-012) | A CL100K count is neither exact nor a proven upper bound for every provider/model, and an arbitrary margin is not evidence | No approved contract provides a provider/model tokenizer abstraction (not found in `interfaces.md` by search; not an exhaustive claim). Until one exists every hard-constrained request fails closed, so the first real constrained execution needs a tokenizer source |
| **Q6** | **APPROVED 2026-11-06** | New substantive decision (ownership) | Without a named owner, enforcement depends on an external caller interpreting BLOCK; `PromptAssembler` does not enforce (`HD-CG-P0.5-03`) and moving enforcement into it would reopen Gate P0.5 | No component ID or approved owner existed; `SOURCE-GAP-EXECPLAN-40`/`HDR-12` (composition root built only if an approved unit owns it) is satisfied by this ownership but the gap stays open; no approved public API contract |
| **Q7** | **APPROVED 2026-11-06** | New substantive decision | `PolicyViolation.severity` already has `WARNING` and `BLOCK` (`interfaces.md` §20.2), but `BudgetEnforcementResult` does not distinguish them, so the meaning of a WARNING-only result is fixed in the central layer | No durable event bus exists in P0 (`SOURCE-GAP-EXECPLAN-01`, `-35`). Which evidence is mandatory for a WARNING-only execution is not established by approved text; if durable evidence is mandatory and unavailable, the central layer fails closed for that case rather than proceeding silently; whether durable evidence is mandatory for a WARNING-only execution is determined at `REM-P0.6.C-01`'s Architect pre-flight from the sources, with a Human Decision Request if they are silent (an assistant-added clarification of the approved Q7, not approved text) |
| **Q8** | **APPROVED 2026-11-06** | Largely a clarification of existing decisions (`HD-CG-P0.4-01`, `edge-cases.md` EC-060 v1.2.1, root rule 2) plus new expiry and tenant-mismatch checks | A missing or invalid policy must never become a permissive default | Organization ownership of a policy is not evaluated because no identity contract exists; EC-060 organization co-scoping remains open |
| **Q9** | **APPROVED 2026-11-06** | New substantive decision, built on the existing human contract decision of 2026-09-25 (count-all-then-verify, §18.14.8) | One entry per `(tenant_id, request_id)` keeps `BaselineRunner` and `LedgerCostReporter` working; a deterministic `entry_id` gives duplicate detection without changing store semantics. *Recorded residual (a disclosed limitation, not part of the approved text):* rejection of a duplicate resubmission is enforced through the sanctioned write path and deterministic entry identity, which is a convention, because `CostLedgerStore.write` stays public and a direct write under another `entry_id` can still create a second entry, and the pre-provider existence check is best-effort and not atomic; `REM-P0.6.C-01` must route every execution-entry write through the sanctioned path | Store-level `(tenant_id, request_id)` uniqueness is not enforced (a contract decision not made here); concurrent resubmission is best-effort; `SOURCE-GAP-EXECPLAN-15` (counterfactual baseline relationship) stays open |
| **Q10** | **APPROVED 2026-11-06** | Clarification of the existing contract (HD-4, DB-1): it declines an alternative and changes no contract | Substituting zero for an unmeasurable value would make an unverified entry look verified (root rule 5) | `SOURCE-GAP-EXECPLAN-11` and `-12` stay open; the consequence is that real entries stay `verified = false` and verified-only consumers never pass on real data |
| **Q11** | **APPROVED 2026-11-06** | New substantive decision | Reconstructing a just-produced measurement from the ledger is circular, and real entries are `verified = false` | No canonical provenance field exists and none is added; durable provenance fields and durable storage are left to a future contract decision (`ADR-0001`/`-0002` gate durable storage) |
| **Q12** | **APPROVED WITH LIMITED SCOPE 2026-11-06** | New substantive decision | The core needs a provider boundary to execute at all, and a deterministic adapter keeps tests offline | `ADR-0005` is PROPOSED and stays so; port placement versus `core/` ownership (§18.13) |
| **Q13** | **APPROVED 2026-11-06** | New substantive governance decision: extending §18.14's remediation mechanism to five post-Gate integration units needs an explicit human decision, as §18.14.7 and §18.14.8 each did; the ID anchoring rule is the procedural part | The existing REM grammar has no slot for cross-capability integration units | The anchoring rule is the drafter's rationale for the identifiers, not separately approved text; the row-level deliverables are plan scope bounded by Q1–Q12 and are re-validated at each unit's pre-flight |

**Approved additional interpretations (human decisions dated 2026-11-06, EAIOC-DELIVERY-04; not frozen-source text).** These two interpretations were drafted during the v1.1.20 proposal and are now explicitly approved by the human. They are human decisions, distinguished from the frozen sources.
- **Interpretation A: meaning of hard-constrained.** A request with a non-null cost cap or a maximum input-token limit is a hard-constrained budget request. Output-token limits remain independently enforceable hard execution constraints.
- **Interpretation B: provider-bound input.** Provider-bound input includes system instructions, developer instructions, sanitized user content, assembled context and all other content actually transmitted to the provider.

**Recorded notes (not further decisions).** (a) Q10 and the existing DB-1 rule are consistent: DB-1 (placeholders only inside `verified = false` entries, never counted as measurements) is existing contract text, unchanged; Q10 forbids using a placeholder or zero to obtain `verified = true` and forbids treating a placeholder as a measurement in any computation. (b) The currency of `OptimizationPolicy.max_cost_per_request` is not stated in `interfaces.md` §20.1; Q3 approves USD for the existing USD-denominated constraints including `maxCostUsd` only, so the basis for the policy cap remains to be established by `REM-P0.4.B-01` from the sources, or escalated as a Human Decision Request. (c) Differences between the v1.1.20 proposal and the approved text, applied to the unit rows in v1.1.21 (the approved text governs): Q2 (explicit provider-bound input; expected or average counts are not a worst-case bound); Q3 (USD comparison basis; versioned conversion source; reasoning rate; effective configuration provenance); Q5 (hard-constrained definition; output limit independently enforced; unconstrained advisory use not blocked); Q6 (no bypass by external callers or adapters; component naming); Q7 (outcome table; durable-audit handling); Q8 (`organization_id` is not a security boundary); Q11 (no new canonical ledger field and no persistence-contract change). (d) Q11 and `REM-P0.1.B-03`: the in-process execution measurement record is non-canonical, in-memory and process-lifetime only; it adds no canonical ledger field and changes no persistence contract, and pricing provenance reaches the ledger only through existing approved fields. (e) No authoritative frozen contract was found to contradict an approved decision for the ledger-level duplicate rejection that is internal to `REM-P0.1.B-03`. The following unresolved dependencies and one tension are recorded, none is worked around, no frozen text is changed and no gap ID is added: the Q3 policy-cap currency basis (b); the Q5 tokenizer-source consequence; the Q7 durable-evidence consequence; Q11 durable provenance and storage versus the in-memory `REM-P0.1.B-03` record (d); and a tension between Q9's rejection of a duplicate resubmission and the frozen idempotency text (`interfaces.md` §1.5 and §26.1, "same result for same key"; `conventions.md` §4.5, "same result or graceful dedup"), which bites `REM-P0.6.C-01`'s client-facing resubmission handling.

##### Execution governance common to all five units

1. **Standalone, per-unit.** `Execute REM-P0.<n>.<letter>-<NN>` runs exactly that unit, then AI Verification, then stops for its own `Approve REM-P0.<n>.<letter>-<NN>`. None is path-internal; each is "Separately Authorized" in the §18.20.J classification. None opens a §18.20 authorized path, none continues automatically, and no `CONTINUING` state applies. A passing test, an AI PASS, a commit or an approval of one unit never authorizes another (§18.11.12, §18.20.P). The recommended order below is advice, not a chain.
2. **Routing.** The main session runs the Architect pre-flight before implementation (the `EXE-P0.2.B` ordering deviation, §18.14.8, is not repeated), then the Reviewer and Verifier at STEP level, with a GOVERNANCE RECORD annex (§18.19; `eaioc-agent-orchestration`). Security-relevant units (`REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.1.B-04`, `REM-P0.6.C-01`) are SECURITY (tenant isolation, fail-closed) changes. A governance-agent `ESCALATED`/`PENDING` finding maps to `AI VERIFICATION: BLOCKED`.
3. **Common preconditions** (re-verified at pre-flight, §18.19.3, never trusted from this text): (1) plan v1.1.21 committed, with each Q decision the unit realizes recorded in §18.14.9 as human-approved (2026-11-06); (2) Capability Gates P0.1–P0.6 approved (git and plan); (3) no uncommitted change inside the unit's file scope, with the operator's pre-existing `.vscode/settings.json` and `control_plane/core/ContextEngineFoundation.md` modifications and the untracked DELIVERY-01 `journey/` files left untouched and excluded from every unit commit (unless `REM-P0.6.C-01` absorbs the latter); (4) the unit's dependencies executed, AI-verified **and** human-approved; (5) a green `mvn clean test` baseline recorded at the unit's start, with its exact result line; (6) no open blocker or unresolved Human Decision Request for the unit.
4. **Common constraints.** No change to `interfaces.md`, `architecture.md`, `conventions.md`, an ADR or the frozen canonical ledger schema without a separately approved contract decision. No type is created in `core/` (§18.13); a need for one ends the unit `BLOCKED`. No approved P0 class is modified except where a unit's row says so. `CostLedgerTenantIsolationTest` (Capability 1) is not modified. No provider name, model name, framework or credential appears in core code (root rule 1). Tenant isolation is first namespace component everywhere (rule 4). No fabricated savings, cost or verified data (rule 5). Security-classified content is never pruned or dropped (rule 6). No unit introduces a public REST/API contract, tenant/organization identity resolution (`SOURCE-GAP-EXECPLAN-46`) or organization-level budgets. Any need to invent a member, rule, default, ID or error code ends the unit `BLOCKED` with a Human Decision Request. The execution measurement record and the central layer's execution result are not execution truth owned by the Execution State Manager (`conventions.md` §2.2, `execution/state`), and "reconciliation" in these units means reconciling an estimated cost with an actual cost, not the Reconciliation Engine (`execution/reconciliation`).
5. **Reports and commits.** The §18.12.3 ten-line AI Verification Report with exactly one of the four verdicts; one commit per unit holding only the unit's own files (never `.vscode/`, `CLAUDE.md` or status documents); commit title `P0-<n>.<letter>-REM-<NN>: <Title> — Minimal Implementation (Remediation)`; no push.
6. **Units may surface new human decisions.** A unit never decides a legitimate alternative; the Architect pre-flight returns `BLOCKED` with a Human Decision Request where the sources do not establish an answer.

##### Dependency graph

```
                (v1.1.21 committed, with Q1–Q13 human-approved 2026-11-06)
                                     │
        ┌────────────────────────────┼────────────────────────────┐
        ▼                            ▼                            ▼
 REM-P0.4.B-01                REM-P0.1.B-03                REM-P0.5.C-01
 (estimator + gate)           (ledger identity +           (provider-neutral port)
        │                      measurement lifecycle)             │
        │                            │                            │
        └────────────────────────────┼────────────────────────────┘
                                     ▼
                              REM-P0.1.B-04
                       (honest measurement producer)
                       needs REM-P0.4.B-01 pricing, REM-P0.1.B-03 record,
                       REM-P0.5.C-01 usage
                                     ▼
                              REM-P0.6.C-01
                  (composition root + central execution layer)
                  needs REM-P0.4.B-01, REM-P0.1.B-03, REM-P0.5.C-01
                  and REM-P0.1.B-04 (direct dependencies; the prose below governs)
```

`REM-P0.4.B-01`, `REM-P0.1.B-03` and `REM-P0.5.C-01` are independent of one another in dependency terms. Dependency independence is not execution parallelism: Mode B stays strictly sequential (§18.3). Recommended order: `REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01`, `REM-P0.1.B-04`, `REM-P0.6.C-01`. `REM-P0.1.B-04` depends on all three of its predecessors because it consumes the pricing source and cost types of `REM-P0.4.B-01`, the measurement record and writer of `REM-P0.1.B-03`, and the usage types of `REM-P0.5.C-01`; the dependencies listed in the EAIOC-DELIVERY-03 request (session text, not a repository record) (B, C, D) are preserved and made explicit. `REM-P0.6.C-01` depends on `REM-P0.1.B-04` for the interfaces that turn a measurement into a ledger entry. `REM-P0.2.B-03` (Path A baseline producer design) is not a prerequisite of any unit here and is neither executed nor superseded: `REM-P0.1.B-04` produces the entry for an execution that ran inside EAIOC, whereas `REM-P0.2.B-03` investigates a baseline run executed outside EAIOC. `SOURCE-GAP-EXECPLAN-11`, `-12` and `-15` stay open.

**`REM-P0.4.B-01` — Pre-Execution Cost Estimator and Budget Gate — Minimal Implementation (Remediation)** *(PD-1; Q1–Q5, Q7 gate part, Q8, Q11 interface)*

| Field | Value |
|---|---|
| Commands | `Execute REM-P0.4.B-01` → AI Verification → `Approve REM-P0.4.B-01` |
| Authorization state | **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-14)** (v1.1.22). Executed on the operator's `Execute REM-P0.4.B-01`; commits `2abf4af` (implementation) and `db79362` (human-authorized corrective follow-up; a disclosed exception to the one-commit-per-unit rule, not a second unit); AI Verification `PASS WITH DOCUMENTED NON-BLOCKING GAP`; full suite 346/346; human approval: the explicit `Approve REM-P0.4.B-01`, 2026-11-14. The approval covers this unit and those two commits only: it does not resolve **Request A** (policy cost-cap currency) or **Request B** (production tokenizer and certification), which remain OPEN (Definition of Done (4) is met by escalation plus the interim BLOCK), and it closes no source gap. *History (v1.1.21): REGISTERED / NOT EXECUTED; the decisions it realizes (Q1–Q5, Q7 (gate violations), Q8, Q11 (interface)) human-approved 2026-11-06 (EAIOC-DELIVERY-04); no registered prerequisite among the five units.* |
| Dependencies | None among the five. Common preconditions (3) apply |
| Objective | Allow a first request to be budget-gated without any prior ledger entry, with a defensible upper-bound estimate, and fail closed when one cannot be established |
| Authoritative input contracts | `interfaces.md` §8.1 (price fields), §7.2 (`max_output_tokens`, usage), §20.1 (`OptimizationPolicy`), §20.2 (`PolicyViolation`), §43.1 (`projected_cost`, SGE failure behavior), §2.2 (`BudgetConstraints`); `conventions.md` §14.3 (configurable pricing, `pricing_version`), §16.2; `architecture.md` §27.3, §47.2.1; `edge-cases.md` EC-060 (v1.2.1); plan Q1–Q5, Q7, Q8, Q11; `HD-CG-P0.4-01`/`-03`; `HD-CG-P0.5-03` |
| Deliverable | (1) A provider-neutral pricing-source abstraction and a configuration-supplied implementation: versioned, traceable, per provider/model identifier supplied as data, carrying input/output rates, reasoning rates where applicable, cached-input rates where supplied, currency, `pricing_version` and the effective configuration provenance; no price in code. USD is the canonical comparison currency for the existing USD-denominated cost constraints, including `max_cost_usd` (Q3, approved); pricing in another currency is compared only through an explicitly configured and versioned conversion source, and an unversioned or undocumented conversion is prohibited (a hard cost constraint without such a source fails closed). (2) Model-limit resolution from the same supplied data. The unit states how this read view relates to `ModelProfile` (`interfaces.md` §8.1–§8.2; `providers/profiles/`, `conventions.md` §2.1): either a narrow read view over the same price and limit fields, or a recorded reason it cannot be. (3) An input-token measurement abstraction that identifies the tokenizer (name, version, and whether it is the target model's own); a measurement not so identified is `ESTIMATED` and is not accepted as a hard bound; the Sanitizer's T1.1-scoped counter is not reused as a hard bound (`interfaces.md` §44.4). (4) Output-cap resolution: the effective output limit is the minimum of all valid applicable limits (request cap, policy cap, model output limit); reasoning allowance resolved where the model supports reasoning. The effective output limit is itself a hard execution constraint, enforced independently of the cost estimate (applied through the port and Output Controls by `REM-P0.6.C-01`). (5) A worst-case projected-cost computation over the provider-bound input (approved interpretation B above) = input tokens × input rate + resolved output cap × output rate (+ reasoning allowance × reasoning rate where applicable), typed `ESTIMATED`, never representable as actual cost. Because the gate runs before prompt assembly (the assembler needs the gate result), it bounds the pre-assembly components (sanitized input, system and developer context, fixed assembly overhead); the assembled prompt is verified against that bound before the provider call (see `REM-P0.6.C-01`). (6) A pre-execution gate over request, sanitized-input measurement, policy and pricing, producing a new gate-result type that reuses `PolicyViolation` (`BLOCK`/`WARNING`; BLOCK dominates): BLOCK on missing, expired, or tenant-mismatched policy (tenant only, no organization comparison); BLOCK on an input-token count above the stricter applicable limit; BLOCK on a projected cost above the stricter applicable cost cap; BLOCK when pricing, tokenizer identity, output cap or required reasoning allowance cannot be resolved for a hard-constrained request. `PolicyViolation.policy_id` is required (`interfaces.md` §20.2), so a BLOCK reason that has no governing policy (a missing policy, or an unresolved input before any policy is identified) is carried without constructing a `PolicyViolation`, following `HD-CG-P0.4-03`; if that cannot be expressed without a new field the unit raises a Human Decision Request. Organization ownership of the policy is intentionally not evaluated (no adopted identity/scope contract; Q4, Q8). (7) A post-execution reconciliation interface and pure computation: ESTIMATED projection versus ACTUAL cost supplied by the caller from its in-process measurement, reporting within/over estimate and over cap; it reads no ledger. (8) One structured log line per gate call and per reconciliation, carrying `tenant_id` and `request_id`, never request content |
| Files/Modules | New classes under `control_plane/src/main/java/com/eaioc/controlplane/policy/context_policy/` (gate, estimate, reconciliation) and the pricing/token-measurement abstractions in a package the unit's Architect step fixes under `conventions.md` §2.1 (not `core/`) that neither `policy.*` nor `accounting.*` owns, so that `policy.context_policy` (which already imports `accounting.ledger`) and `REM-P0.1.B-04` can both depend on it without a dependency cycle; their tests; a short design record beside the package |
| Explicit exclusions | No change to `PolicyBudgetEnforcer`, `BudgetEnforcementResult`, `PolicyViolation`, `OptimizationPolicy`, `CostLedger*`, `PromptAssembler`, `OutputController` or `Sanitizer`. No provider invocation and no provider port. No ledger read or write. No vendor tokenizer dependency in core (a tokenizer is injected behind the abstraction). No tenant/organization budget (`maxMonthlyCost`) and no SGE implementation. No hard-coded price. No CL100K-as-bound |
| Acceptance criteria | A first request with no ledger entry is gated and can be ALLOWED. Missing price, invalid price (negative, NaN, infinite, blank `pricing_version`), unresolved output cap, unresolved tokenizer identity or unresolved reasoning allowance each BLOCK a hard-constrained request and are never treated as zero cost. The stricter of request and policy caps applies in both directions (a looser request cap never loosens; a tighter one tightens). An input-token count above the stricter limit BLOCKs. Missing/expired/tenant-mismatched policy BLOCKs; a missing policy is reported without a fabricated `PolicyViolation` (`HD-CG-P0.4-03`). WARNING-only ALLOWs with the warning present; BLOCK+WARNING yields BLOCK. An `ESTIMATED` projection is never accepted where an actual cost is required. A request with no hard cost or input-token constraint is not blocked merely because an optional estimate is unavailable; mandatory policy and security controls still apply (Q5). Gate and reconciliation carry no provider-invocation capability by construction, and a BLOCK result exposes no invocation handle or continuation. The end-to-end assertion that the provider is not called on BLOCK is owned by `REM-P0.6.C-01` (stated deviation from the request's wording: the provider port does not exist at this unit, so the criterion is met structurally here and end to end later) |
| Tests | Unit tests for every acceptance bullet; tenant-isolation test (another tenant's policy/pricing never applies); structural test that the gate and estimator reference no provider type and no ledger type, and that a BLOCK result carries no invocation handle or continuation; no-vendor-token scan of the new main sources; log-line tests (one line, identifiers present, no content); the full existing suite unchanged and green |
| Failure-Path Test | No price; invalid price; no output cap; no tokenizer identity; CL100K-labelled count presented as a hard bound; expired policy; wrong-tenant policy; null policy; arithmetic overflow/NaN; reconciliation over-run |
| Security/quality checks | Fail-closed on every unresolved hard-budget input; no fabricated cost; no permissive default (EC-060); tenant-first; no content in logs; estimate/actual type separation |
| Review / verification | Architect pre-flight (new public abstractions, cross-package dependency) before implementation; Reviewer and Verifier at STEP level; GOVERNANCE RECORD annex; full §18.12.1 checklist |
| Definition of Done | (1) Acceptance criteria met. (2) The enforcer and its Gate-approved tests are byte-for-byte unchanged and green. (3) No fabricated or zero-assumed cost. The gate's ALLOW is a pre-assembly decision only: the full provider-bound bound (approved interpretation B) is completed by `REM-P0.6.C-01`'s post-assembly verification, so a pass of this unit does not by itself deliver Q2 and interpretation B end to end. (4) The comparison-currency basis of `max_cost_per_request` is stated from the sources or escalated (Q3 approves USD only for the existing USD-denominated constraints including `max_cost_usd`). A Human Decision Request, if needed, is raised at the Architect pre-flight before any cap-comparison code is written; until it is decided, a non-null policy cost cap with no established currency basis yields BLOCK, never an assumed USD and never an ignored cap. (5) AI Verification `PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`. (6) Human approval |
| Blocking rule | `AI VERIFICATION: BLOCKED` if a defensible upper bound requires a rule the sources and these approved decisions do not supply; if a `core/` type, a changed approved contract or a new error code would be needed; or if any file outside scope changes |
| Commit | `P0-4.B-REM-01: Pre-Execution Cost Estimator and Budget Gate — Minimal Implementation (Remediation)` |
| Approval | Explicit `Approve REM-P0.4.B-01`, valid only after a satisfactory AI verdict. It approves this unit only |

**`REM-P0.1.B-03` — Ledger Identity and Execution Measurement Lifecycle — Minimal Implementation (Remediation)** *(PD-2; Q9, Q11 record)*

| Field | Value |
|---|---|
| Commands | `Execute REM-P0.1.B-03` → AI Verification → `Approve REM-P0.1.B-03` |
| Authorization state | **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-16); INTEGRATED: NO** (v1.1.23). Executed on the operator's `Execute REM-P0.1.B-03` and committed as `7393cb0` on 2026-11-14 (parent `464977b`; 16 files under `accounting/measurement/`: design record, 8 production classes, 7 test classes); tests 422/422 in the full workspace, of which 11 are user-owned untracked `journey/*` tests, and 411/411 on the committed tree alone (0 failures/errors/skipped; Java 25.0.1, Maven 3.9.9, no heap cap); the original Architect/Reviewer/Verifier verdicts are self-attested in the commit message, and the post-commit verification of 2026-11-16 (a fresh read-only Verifier) returned `CONFORMANT WITH DOCUMENTED GAPS`; human approval: the explicit `Approve REM-P0.1.B-03`, 2026-11-16. The approval covers this unit and that commit only and does not reopen Gate P0.1. The unit is not integrated (no production caller; `REM-P0.6.C-01`), its Definition of Done (5) limitations stand (convention-enforced path, best-effort non-atomic existence check, in-memory only, caller-asserted provenance), `SOURCE-GAP-EXECPLAN-15` stays visibly deferred, and Requests A and B remain OPEN. *History (v1.1.21): REGISTERED / NOT EXECUTED; the decisions it realizes (Q9, Q11 (record and persistence)) human-approved 2026-11-06 (EAIOC-DELIVERY-04); no registered prerequisite among the five units; not executed, not AI-verified, not human-approved as an implementation, not execution-authorized.* |
| Dependencies | None among the five. Common preconditions (3) apply |
| Objective | Define and enforce, for the P0 unoptimized path, which single ledger entry an execution produces, how a duplicate resubmission is handled, and how trustworthy measurement evidence with provenance is held |
| Authoritative input contracts | `interfaces.md` §18 (one-entry rule, count-all-then-verify, `BaselineEvaluationRecord`), §26.1 (idempotency), §28.1, §28.2; `conventions.md` §5.1, §13.2, §14.1, §14.4; `execution-plan.md` §18.14.8; plan Q9, Q11; `REM-P0.2.B-02` realization |
| Deliverable | (1) A deterministic entry-identity convention for the actual execution entry, derived from `(tenant_id, request_id)` and documented, using the existing free-form `entry_id`. (2) A sanctioned execution-entry write path, and a sanctioned existence check by deterministic identity that uses the existing tenant-scoped `read` (no new store method), so the central layer can reject a resubmission before any provider call; both always apply that identity, so a resubmission of the same `(tenant_id, request_id)` is rejected through the existing duplicate rejection and never produces a second, measurement-invalidating record. (3) An in-process **execution measurement record**, a non-canonical, clearly labelled type holding the values observed or computed for one execution, each with its provenance class (directly measured, derived from named inputs, estimated, not measured) and the attempt count/per-attempt provenance for provider retries inside the one execution; tenant-scoped, in-memory and process-lifetime only (durable storage stays ADR-gated). Per Q11 it adds no canonical ledger field and changes no persistence contract: the relationship between the execution, its provider usage and its pricing provenance is carried through the existing approved schema (for example `pricing_version`, `currency`, `model_id`, `provider_id`), and any additional durable provenance field is left to a future contract decision. (4) A verified relationship, by test and documentation, that `BaselineRunner` continues to read exactly one entry and that `BaselineEvaluationRecord.source_entry_id` is that entry's identity. (5) A recorded statement that the future counterfactual baseline/optimized relationship remains the deferred contract dependency of `SOURCE-GAP-EXECPLAN-15` |
| Files/Modules | `control_plane/src/main/java/com/eaioc/controlplane/accounting/**` additions and tests only. `CostLedgerStore.write` and `read(tenantId, entryId)` behavior, `LedgerCostReporter`, every `CostLedgerEntry` component and `BaselineRunner` are unchanged; the public-surface guard in `CostLedgerTenantIsolationTest` is unmodified and green |
| Explicit exclusions | No change to `CostLedgerEntry`/§28.1 or to the store's uniqueness semantics (no `(tenant_id, request_id)` uniqueness enforced inside the store: that would be a contract decision). No Path A/B discriminator. No baseline run and no counterfactual baseline. No field mapping into the 58 fields (that is `REM-P0.1.B-04`). No zero or placeholder for unknown values in the measurement record |
| Acceptance criteria | The same `(tenant_id, request_id)` always yields the same entry identity, and different tenants never collide. A second write through the sanctioned path is rejected and leaves the first entry retrievable and unchanged, and the existence check reports the first entry so a caller can reject a resubmission before executing. After one sanctioned write of a `verified = true` entry, `LedgerCostReporter` and `BaselineRunner` still yield the measurement. Retry attempts are recorded inside one record and never as extra entries. Every value in the record carries provenance; an unmeasured value is represented as unmeasured, never as zero. Tenant-first throughout |
| Tests | Identity determinism and cross-tenant non-collision; duplicate rejection; baseline path unaffected; provenance round-trip; retry attempts within one record; tenant isolation of the record store; the existing suite, including the Capability 1 guard test, unchanged and green |
| Failure-Path Test | Duplicate resubmission; null/blank tenant; unmeasured values never default to zero; attempt-count with a failed attempt; cross-tenant read returns nothing |
| Security/quality checks | Tenant isolation; no fabricated measurement; honest provenance; no widened public surface of `CostLedgerStore` |
| Review / verification | Architect pre-flight (new type in an approved package, persistence), Reviewer, Verifier at STEP level; GOVERNANCE RECORD annex |
| Definition of Done | (1) Acceptance criteria met. (2) No change to the canonical ledger schema or store semantics. (3) Existing tests unchanged and green. (4) `SOURCE-GAP-EXECPLAN-15` visibly deferred. (5) The design record discloses that the sanctioned write path is convention-enforced: `CostLedgerStore.write` stays public, so a direct write under another `entry_id` can still create a second entry for one `(tenant_id, request_id)`, which count-all-then-verify would treat as invalidating the measurement; `REM-P0.6.C-01` must use the sanctioned path exclusively. The pre-provider existence check is best-effort and not atomic: under concurrent resubmission both calls can pass it and reach the provider, and the second write is then rejected, so the design record states the disposition for that case (a structured warning, no savings claim, and no silent loss of the incurred-cost fact). (6) AI Verification `PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`. (7) Human approval |
| Blocking rule | `AI VERIFICATION: BLOCKED` if store-level `(tenant_id, request_id)` enforcement, a new canonical field or a discriminator would be required, or if the public-surface guard would have to change |
| Commit | `P0-1.B-REM-03: Ledger Identity and Execution Measurement Lifecycle — Minimal Implementation (Remediation)` |
| Approval | Explicit `Approve REM-P0.1.B-03`, valid only after a satisfactory AI verdict. It approves this unit only and does not reopen Gate P0.1 |

**`REM-P0.5.C-01` — Provider-Neutral Execution Port — Minimal Implementation (Remediation)** *(Q12)*

| Field | Value |
|---|---|
| Commands | `Execute REM-P0.5.C-01` → AI Verification → `Approve REM-P0.5.C-01` |
| Authorization state | **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-18); INTEGRATED: NO** (v1.1.24). Executed on the operator's `Execute REM-P0.5.C-01` and committed as `f1b413e` on 2026-11-18 (parent `4885b78`; 15 files: design record `control_plane/providers/adapters/ExecutionPortDesign.md`, 8 production classes in `providers.adapters`, 6 test-tree files incl. the public test double `ScriptedExecutionPort`); tests 471/471 in the full workspace, of which 11 are user-owned untracked `journey/*` tests, and 460/460 on the committed tree alone (0 failures/errors/skipped; Java 25.0.1, Maven 3.9.9, no heap cap; 49 new tests); Architect pre-flight `APPROVED WITH CONDITIONS` (all seven applied), Reviewer `PASS WITH REQUIRED FOLLOW-UP` then `PASS` on delta review, Verifier `CONFORMANT WITH DOCUMENTED GAPS` (did not run Maven), unit verdict `PASS WITH DOCUMENTED NON-BLOCKING GAP`; human approval: the explicit `Approve REM-P0.5.C-01`, 2026-11-18. The approval covers this unit and that commit only and does not ratify `ADR-0005`. The unit is not integrated (no production caller; `REM-P0.6.C-01`); the port is interim, single-attempt and provider-neutral, not the full `LLMProvider`, and `ScriptedExecutionPort` is a test double; its limitations stand (non-nullable input/output usage with a typed failure instead of zeros, flattened `promptContent`, `String`-narrowed result content, `maxOutputTokens` ≥ 1 plausibility guard, no contract-test base, no `ControlPlaneError` mapping, cache-write data only); Requests A and B remain OPEN. *History (v1.1.21): REGISTERED / NOT EXECUTED; the decisions it realizes (Q12 (and consumes Q3, Q5, Q11)) human-approved 2026-11-06 (EAIOC-DELIVERY-04); no registered prerequisite among the five units; not executed, not AI-verified, not human-approved as an implementation, not execution-authorized.* |
| Dependencies | None among the five. Common preconditions (3) apply |
| Objective | Provide the missing "LLM execution" stage boundary (`conventions.md` §6.1 stage 20) as a minimal, vendor-free port with a deterministic test adapter |
| Authoritative input contracts | `interfaces.md` §7.1–§7.2 (`LLMProvider.invoke`, `LLMInvocationRequest`, `LLMInvocationResult`, `LLMUsage`, `provider_hints`), §25 (`ControlPlaneError`; no enumerated transport); `conventions.md` §2.1 (`providers/adapters/`), §2.2; root `CLAUDE.md` rule 1; `ADR-0005` (`PROPOSED`, not ratified); plan Q12, Q3, Q11 |
| Deliverable | (1) A minimal port realizing only a single-attempt `invoke` and only the request/result/usage members the central layer needs, named so it does not claim to realize the full `LLMProvider` (the `PolicyBudgetEnforcer` precedent): request carries `request_id`, `tenant_id`, `model_id`, `provider_id`, the assembled prompt content, the resolved output-token cap (nullable, `max_output_tokens: integer or null`, `interfaces.md` §7.2, for a request constrained only by an input limit), `timeout_ms`, `cost_tracking_id` and an opaque `provider_hints` map; result carries identifiers, content, `finish_reason`, a usage object (input, output, cached-input and reasoning tokens kept nullable exactly as the source declares), `latency_ms`, nullable `time_to_first_token_ms` and nullable cache read/write tokens. The source's `estimated_cost`/`pricing_version` are not trusted inputs: EAIOC computes actual cost from usage and configured pricing (Q3). (2) Unit-local typed failures for provider error and timeout (no new `ControlPlaneError` code, per the `HD-CG-P0.6-04` precedent). (3) A deterministic, scriptable test adapter in `src/test` (scripted usage, latency, nullable usage members, errors, timeouts, call counting). (4) A design record stating that the port is interim, that `ADR-0005` stays `PROPOSED`, and how a future real adapter implements it |
| Files/Modules | Port and result/usage types in the package the unit's Architect step fixes under `conventions.md` §2.1 (`providers/adapters/` or its documented neighbor; not `core/`, §18.13); the test adapter and tests under `src/test`; a design record. `pom.xml` is unchanged |
| Explicit exclusions | No vendor SDK or HTTP client, no concrete provider, no model or provider name in main code, no credentials, no live network call, no retry policy engine, no streaming/batch/embedding, no ADR-0005 acceptance, no change to any approved P0 class. Q5 effect on the port: the port carries no tokenizer or token-bound logic, provider-reported usage is supplied as data and is never a pre-execution bound, and the tokenizer source for hard-constrained requests remains an unresolved dependency of `REM-P0.4.B-01` (Q5) |
| Acceptance criteria | The port is vendor-free and credential-free. Nullable usage members stay nullable end to end (never defaulted to zero). Errors and timeouts surface as typed failures. The deterministic adapter reproduces scripted behavior exactly and counts calls. `tenant_id` and `request_id` are carried. `provider_hints` is opaque and never a first-class field. No content is logged |
| Tests | Port contract tests through the adapter; nullable-usage preservation; error and timeout paths; determinism; a source-scan test that main sources contain no vendor/provider/model identifiers and no SDK imports; tenant carriage; the existing suite unchanged and green |
| Failure-Path Test | Provider error; timeout; usage with null members; empty content; adapter exhaustion (unscripted call fails loudly) |
| Security/quality checks | Provider neutrality (root rule 1); no secrets; no content in logs; tenant carried on every request |
| Review / verification | Architect pre-flight (new public boundary), Reviewer, Verifier at STEP level; GOVERNANCE RECORD annex |
| Definition of Done | (1) Acceptance criteria met. (2) `ADR-0005` still `PROPOSED` and the port recorded as interim. (3) No core type created. (4) Existing tests unchanged and green. (5) AI Verification `PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`. (6) Human approval |
| Blocking rule | `AI VERIFICATION: BLOCKED` if placement requires a `core/` type, if a vendor dependency or a new `ControlPlaneError` code would be needed, or if a member cannot be justified from `interfaces.md` §7 |
| Commit | `P0-5.C-REM-01: Provider-Neutral Execution Port — Minimal Implementation (Remediation)` |
| Approval | Explicit `Approve REM-P0.5.C-01`, valid only after a satisfactory AI verdict. It approves this unit only and does not ratify `ADR-0005` |

**`REM-P0.1.B-04` — Honest Canonical Measurement Producer — Minimal Implementation (Remediation)** *(B3; Q3, Q10, Q11)*

| Field | Value |
|---|---|
| Commands | `Execute REM-P0.1.B-04` → AI Verification → `Approve REM-P0.1.B-04` |
| Authorization state | **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-19); INTEGRATED: NO** (v1.1.25). Executed on the operator's `Execute REM-P0.1.B-04` and committed as `ac194a8` on 2026-11-18 (parent `ec507e7`; 18 files: the matrix and design record `control_plane/accounting/producer/FieldSourceMatrix.md`, 11 production classes in the new package `accounting.producer`, 6 test-tree files); tests 536/536 in the full workspace, of which 11 are user-owned untracked `journey/*` tests, and 525/525 on the committed tree alone (0 failures/errors/skipped; Java 25.0.1, Maven 3.9.9, no heap cap; 65 new tests); Architect pre-flight `APPROVED WITH CONDITIONS` (C1–C9 applied), Reviewer `PASS WITH REQUIRED FOLLOW-UP` then `PASS` on delta review, Verifier `CONFORMANT WITH DOCUMENTED GAPS` (did not run Maven), unit verdict `PASS WITH DOCUMENTED NON-BLOCKING GAP`; human approval: the explicit `Approve REM-P0.1.B-04`, 2026-11-19. The approval covers this unit and that commit only and does not reopen Gate P0.1. The unit is not integrated (no production caller; `REM-P0.6.C-01`); its limitations stand (the stricter `verified` rule over 16 retained members, provenance for 17 members held in `ProducedEntry` and not the persisted record, inferred retained mappings, the attribution-placeholder edge, conservative not-measured cost semantics, the package-private evidence boundary, no logging); Requests A and B remain OPEN; no source gap is closed. *History (v1.1.21): REGISTERED / NOT EXECUTED; the decisions it realizes (Q3, Q10, Q11) human-approved 2026-11-06 (EAIOC-DELIVERY-04); not eligible until `REM-P0.4.B-01`, `REM-P0.1.B-03` and `REM-P0.5.C-01` were executed, AI-verified and human-approved; not executed, not AI-verified, not human-approved as an implementation, not execution-authorized.* |
| Dependencies | `REM-P0.4.B-01`, `REM-P0.1.B-03` and `REM-P0.5.C-01` executed, AI-verified and approved |
| Objective | Turn one execution's real provider usage, local measurements and configured pricing into an actual-cost computation and a ledger entry that is `verified = false` unless every required canonical field is genuinely evidenced |
| Authoritative input contracts | `interfaces.md` §28.1 (58 canonical members, HD-1 to HD-4, DB-1), §28.2; `architecture.md` §27.1, §27.3; `conventions.md` §14.1, §14.3, §14.4; plan Q3, Q10, Q11; `SOURCE-GAP-EXECPLAN-11`, `-12`, `-15` |
| Deliverable | (1) A producer mapping the `REM-P0.1.B-03` measurement record, provider usage (`REM-P0.5.C-01`), local measurements (Sanitizer counts, Output Controls result, wall-clock) and configured pricing (`REM-P0.4.B-01`) to a `CostLedgerEntry`, written through the sanctioned write path. (2) Actual cost computed from usage and configured pricing only; an ESTIMATED projection is never written into an actual-cost field. (3) A committed **field-source matrix** covering all 58 canonical members, each classified as exactly one of: directly measured; derived from named trustworthy inputs; not yet measured; inapplicable only where explicitly contract-authorized (the only contract-authorized null/unavailable states today are HD-4's two nullable members, `model.reasoning_tokens` and `cost.tool`, `interfaces.md` §28.1; no other applicability is authorized, so none may be claimed); requires a future source or human decision. (4) Honest `verified` semantics: `verified = true` only when every non-nullable canonical member has trustworthy evidence or contract-approved applicability; otherwise `verified = false`, where DB-1 placeholders appear only inside the unverified entry, are never counted as measurements, and no savings-bearing field is presented as measured. (5) Provenance preserved in the measurement record. Pricing provenance reaches the ledger entry only through existing approved fields (`pricing_version`, `currency`, `model_id`, `provider_id`); no new canonical field is introduced (Q11). (6) Cost and priced fields left unmeasured (not zero-assumed) when pricing or usage is missing |
| Files/Modules | `control_plane/src/main/java/com/eaioc/controlplane/accounting/**` additions and tests, and the matrix document beside the package. `CostLedgerEntry`, `CostLedgerStore`, `LedgerCostReporter`, `BaselineRunner` unchanged. May depend on the `REM-P0.4.B-01` pricing abstractions and on the `REM-P0.5.C-01` port usage types (one-directional: `accounting.*` depends on them, never the reverse; their package is fixed at this unit's Architect step and is never `core/`), but never on `policy.*` |
| Explicit exclusions | No change to §28.1, HD-4 or DB-1. No not-applicable-to-zero mapping and no new applicability semantics. No savings or net-savings assertion without comparable baseline and actual cost evidence. No quality/task-success evaluator (`SOURCE-GAP-EXECPLAN-11`). No Path A capture (`REM-P0.2.B-03`, `-15`). The matrix is an input to, not a substitute for, `REM-P0.2.B-03`: this unit decides nothing under that unit's items (iii) applicability semantics or (v) attainability of a `verified = true` entry. No synthetic evidence in main code |
| Acceptance criteria | The matrix lists all 58 members and agrees with the entry type by reflection. Entries produced from real P0 inputs are `verified = false`, and the matrix states why (for example, quality scores, `ttft_ms` when only a non-streaming invocation exists, stage-dependent counters). A `verified = true` entry is produced only by a test fixture that supplies explicit evidence for every non-nullable member, and that fixture is labelled and confined to `src/test`. No placeholder is ever counted as measured or contributes to any computed value. Estimated and actual are distinguishable. Missing pricing yields unmeasured cost fields and `verified = false`, not zero cost. "Unmeasured" means provenance NOT_MEASURED in the measurement record plus, because every `CostLedgerEntry` member except `cost.tool` and `model.reasoning_tokens` is non-nullable, the DB-1 placeholder inside the `verified = false` entry; no computation consumes it, and the tests assert the provenance and the `verified` flag, not only the placeholder |
| Tests | Matrix completeness; each classification rule; real-input entries unverified; fully-evidenced fixture verified; placeholder exclusion from computation; estimate/actual separation; missing price/usage; tenant isolation; the existing suite unchanged and green |
| Failure-Path Test | Missing usage members; missing pricing; null `ttft`; unmeasured quality fields; attempt to build `verified = true` with any unevidenced field (rejected) |
| Security/quality checks | Never fabricate savings or verified data (root rule 5); tenant-first; provenance honest; absence of full 58-field coverage disclosed, not concealed |
| Review / verification | Architect pre-flight, Reviewer, Verifier at STEP level; GOVERNANCE RECORD annex |
| Definition of Done | (1) Acceptance criteria met. (2) The 58-field coverage gap is stated in the matrix. (3) `SOURCE-GAP-EXECPLAN-12` still open and not worked around. (4) Existing tests unchanged and green. (5) AI Verification `PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`. (6) Human approval |
| Blocking rule | `AI VERIFICATION: BLOCKED` if verification would require a new applicability/N-A semantic, a changed §28.1/HD-4/DB-1, a zero or placeholder standing in for a measurement, or an invented quality source |
| Commit | `P0-1.B-REM-04: Honest Canonical Measurement Producer — Minimal Implementation (Remediation)` |
| Approval | Explicit `Approve REM-P0.1.B-04`, valid only after a satisfactory AI verdict. It approves this unit only and does not reopen Gate P0.1 |

**`REM-P0.6.C-01` — Production Composition Root and Central Execution Layer — Minimal Implementation (Remediation)** *(B1; realizes Q6–Q8; consumes Q9, Q11, Q12)*

| Field | Value |
|---|---|
| Commands | `Execute REM-P0.6.C-01` → AI Verification → `Approve REM-P0.6.C-01` |
| Authorization state | **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-27); composition root exists, deterministic test adapter only; `SOURCE-GAP-EXECPLAN-40` NOT closed** (v1.1.26). Executed on the operator's `Execute REM-P0.6.C-01` of 2026-11-27 and committed as `158609a`. Approval: the operator's explicit instruction of 2026-11-27 headed "APPROVE REM-P0.6.C-01 + PLAN SYNC + E1 REGISTRATION" authorizing the "formal approval recording for REM-P0.6.C-01, based on commit 158609a7fb57a0df5763f794e4ce9a6547817ef6" (session text, not a repository file; the literal canonical command string `Approve REM-P0.6.C-01` was not used, and the instruction's own wording is the approval evidence recorded here). Commit `158609a7fb57a0df5763f794e4ce9a6547817ef6` (`158609a`, parent `ab32603`, committed locally 2026-11-27 on the operator's explicit staging-and-commit instruction for the reviewed 13-file candidate): 13 files, all added, 2,076 insertions — 6 production classes in the **new** package `com.eaioc.controlplane.application` (`AssemblyOverhead`, `CentralExecutionLayer`, `ControlPlaneConfiguration`, `EaiocApplication`, `ExecutionCommand`, `ExecutionOutcome`), 5 test classes in `src/test/.../application/` (`ApplicationScopeTest`, `CentralExecutionLayerTest`, `CompositionRootWiringTest`, `ConcurrentResubmissionTest`, `ExecutionTestSupport`) and the 2 previously untracked journey tests (`P0JourneyTest`, `P0SpringWiringTest`, absorbed by the operator's decision A; the only change to them is one Javadoc paragraph each). No `pom.xml`, `docs/`, ADR, `core/` type or approved P0 class changed; the operator's `.vscode/settings.json` and `control_plane/core/ContextEngineFoundation.md` modifications were not included. Tests: **567/567 in the full workspace** (0 failures, 0 errors, 0 skipped; Java 25.0.1, Maven 3.9.9, offline `-o`), 31 of them new in the `application` package (baseline 536, of which the 11 journey tests were then untracked); the run was made on the working tree whose 13 candidate files are identical to the commit (no source file was edited after it) and was **not re-run after the commit**. Verification (subagent verdicts recorded in-session, self-attested, not human approval): Architect pre-flight `APPROVED WITH CONDITIONS` (conditions applied); Reviewer `PASS WITH REQUIRED FOLLOW-UP` at the original review and at the delta re-review (all findings fixed; two final LOW follow-ups were test-only additions made after the delta report — the post-assembly test now also asserts both gate phases ran, and an `ExecutionCommand.toString` redaction test — and were **not independently re-reviewed**); Verifier `CONFORMANT WITH DOCUMENTED GAPS` at both reviews (it did not run Maven); unit verdict `PASS WITH DOCUMENTED NON-BLOCKING GAP`. State separation: IMPLEMENTED yes; TESTED yes; COMMITTED yes (`158609a`); AI-VERIFIED yes; HUMAN-APPROVED yes (this unit and that commit only); **the composition root and central execution layer now exist and are wired to the approved components, proved against a deterministic test adapter only — there is no real provider, so this is not a runnable product**; Capability Gate P0.6 is not reopened and **no gate is approved by this record**. `SOURCE-GAP-EXECPLAN-40`: the implementation remediation is delivered but the gap is **not closed** (its closure needs its own independent verification and a separate human approval, §18.14.9 Definition of Done (3)); `-12`, `-15`, `-45`, `-46`, `-52` and Requests A and B are unchanged and open. Documented residuals (disclosed, none closed): duplicate admission is best-effort and **not atomic** (`ConcurrentResubmissionTest` characterizes it: both concurrent callers reach the provider, one response is returned, the loser fails closed with `ACCOUNTING_RECORD_FAILED`, one ledger entry remains, both attempts are kept in the measurement record); a failed first execution **permanently consumes its request id** (Q9 consequence; no retry or reset semantics exist in any source and none was built); **no durable audit sink** (gate WARNINGs are logged and carried in the outcome; `SOURCE-GAP-EXECPLAN-01`/`-35` open); the prompt-region flattening (newline-joined, empty regions skipped) is an **interim unit-local choice**; with production defaults (empty pricing, no tokenizer, no `AssemblyOverhead`, no `ExecutionPort`) every request is BLOCKed or refused, so a real execution still needs a provider adapter (a human decision beyond Q12; `ADR-0005` stays `PROPOSED`), an operator-supplied framing-allowance value and, for hard cost or input constraints, Request B; `CENTRAL_EXECUTION_COMPLETED`/`CENTRAL-EXECUTION` are local identifiers and `span_id` is a fresh UUID (`SOURCE-GAP-EXECPLAN-29`); there is no test for the reconciliation-skipped warning line and none asserting the writer's duplicate-rejected warning; no standalone design record exists for the unit (its limitations live in the class Javadoc); the journey-test content evidence is self-recorded (removing exactly the added Javadoc paragraph reproduces the SHA-256 recorded before the edit, `b48cdd9d…c4c5` and `2e9179ca…664a`; the files were untracked, so no independent baseline exists). *History (v1.1.21): REGISTERED / NOT EXECUTED; the decisions it realizes (Q6, Q7 (interpretation), Q8) and consumes (Q9, Q11, Q12) human-approved 2026-11-06; not eligible until `REM-P0.1.B-04` and the three units before it were executed, AI-verified and human-approved (met at v1.1.25); candidate for pre-flight only at v1.1.25.* |
| Dependencies | `REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01` and `REM-P0.1.B-04` executed, AI-verified and approved |
| Objective | Build the first runnable EAIOC request path: one production application whose central execution layer owns composition, gate enforcement, provider-port invocation control, reconciliation and result assembly |
| Authoritative input contracts | `architecture.md` §8, §12.2–§12.4, §30, §47.6; `conventions.md` §2.2, §6.1–§6.3, §16.1–§16.2, §17; `interfaces.md` §2.1, §20, §43.1 (SEC-011); plan Q6, Q7, Q8, Q11, Q12; the `HD-CG-P0.4-01`/`-03`, `HD-CG-P0.5-01`–`-04` and `HD-CG-P0.6-01`–`-06` decisions; `SOURCE-GAP-EXECPLAN-40`, `HDR-4`, `HDR-12` |
| Deliverable | (1) A Spring Boot application entry point and `@Configuration` registering the P0 components as beans without modifying the approved classes. (2) A central execution layer that runs: sanitize → pre-execution gate (`REM-P0.4.B-01`) → prompt assembly → provider-port invocation (`REM-P0.5.C-01`) → output controls → in-process measurement → ledger write through the producer (`REM-P0.1.B-04`) → post-execution reconciliation → structured result. (3) Policy-result interpretation per Q7: ALLOW proceeds; BLOCK never reaches the provider; WARNING-only proceeds with a structured warning and the required evidence, which is never silently discarded; where durable audit evidence is mandatory but unavailable the layer does not silently proceed contrary to the governance requirement; BLOCK dominates. Missing or invalid policy, an unavailable pricing source and an unavailable provider fail closed. With no real tokenizer configured, every hard-constrained request fails closed (Q5). A gate ALLOW is a budget decision only, never an authorization decision (SEC-011; `conventions.md` §2.2). The `BudgetEnforcementResult` that `PromptAssembler.assemble` requires as its third argument is derived only by mapping the `REM-P0.4.B-01` gate result: it is never defaulted to `BudgetEnforcementResult.ok()` as a hollow pass, and if no faithful mapping is derivable the unit ends `BLOCKED` with a Human Decision Request. `PolicyBudgetEnforcer` is not called on the pre-execution path (its ledger-based check needs a prior verified entry); whether it has any post-execution role is decided at the Architect step. The ledger write uses the sanctioned `REM-P0.1.B-03` path exclusively. After assembly and before the provider call, the central layer verifies the assembled prompt against the bound the gate established; an overrun is a BLOCK, not a re-estimate, and any post-assembly count made with the Sanitizer's T1.1-scoped counter is advisory only (`interfaces.md` §44.4). A BLOCKed request writes no ledger entry and is therefore resubmittable. The rejection of a resubmitted `request_id` is defined at the Architect pre-flight as the `conventions.md` §4.5 "graceful dedup" outcome, or a Human Decision Request is raised (note (e) of the approved-decisions record). The central layer applies the effective output limit (the minimum of all valid limits, Q4/Q5) to the provider request and to Output Controls, independently of the cost estimate, and prevents external callers and individual provider adapters from bypassing mandatory policy gates: the provider port is reachable for execution only through the central layer. (4) Accounting evidence recorded for cost actually incurred even when output controls reject the response. (5) A structured, unit-local execution result type (not a public API contract). (6) Local configuration and startup behavior: the application starts with no concrete provider and then refuses execution fail-closed. (7) Review and absorption of the two DELIVERY-01 tests (`P0JourneyTest`, `P0SpringWiringTest`) into this unit's tests, updating the assertions that pin today's blocker behavior; they are test code of this unit, not retroactive `EXE-P0` evidence. (8) A statement of what the layer does not do: no trusted identity or tenant-scope resolution (`SOURCE-GAP-EXECPLAN-46`), no optimization stage, no routing, no cache |
| Files/Modules | A new production package for the application and central layer (placement fixed at the Architect step under `conventions.md` §2.1/§2.2; the component name follows existing naming conventions and no existing component identifier is invented, Q6), `pom.xml` only if a dependency is strictly required (no web starter), tests under `src/test` including the absorbed journey files |
| Explicit exclusions | No REST or other public API contract (a separate contract unit is required if one is wanted); no concrete vendor provider, credentials or live LLM call; no change to `PromptAssembler`, `OutputController`, `Sanitizer`, `PolicyBudgetEnforcer` or `CostLedger*` source; no gate enforcement moved into the assembler or output controls; no identity resolution; no organization-level budget semantics |
| Acceptance criteria | A first request with no prior ledger entry executes end to end against the deterministic adapter. BLOCK, missing policy, expired policy, tenant-mismatched policy, missing price and unavailable provider each end without a provider call (or, for provider failure, with recorded accounting and a structured failure). WARNING-only executes with the warning recorded, conditional on the Architect pre-flight establishing which evidence is mandatory for a WARNING-only execution (a Human Decision Request is raised if the sources are silent). Malformed provider output returns no response and still records the incurred cost. A sequentially resubmitted `request_id` is rejected before any provider call (provider call count 0 in the test); concurrent resubmission is the best-effort residual recorded under `REM-P0.1.B-03`. Entries are `verified = false` unless fully evidenced, and no savings are claimed. Tenant isolation holds throughout. The application starts without a provider and fails closed on execution. All pre-existing tests pass. No public path invokes the provider port without passing the gate (Q6) |
| Tests | End-to-end journey tests (absorbed and extended), using a labelled test-only identified tokenizer supplied from `src/test` (production code names none); policy-outcome matrix (ALLOW/BLOCK/WARN/dominance/missing/expired/mismatch); provider-not-called assertions; incurred-cost recording on output rejection; duplicate resubmission with provider call count 0; a source-scan test that the sanctioned path is the only production writer of execution ledger entries; startup-without-provider; wiring tests; the full suite green |
| Failure-Path Test | Every row of the policy-outcome matrix; provider error and timeout; malformed output; pricing unavailable; duplicate request; startup with no provider |
| Security/quality checks | Fail-open only for optimization failures, fail-closed for authorization/policy/pricing (root rule 2); tenant isolation; no content in logs; security-classified content never dropped (rule 6); no fabricated data; no identity or isolation claim beyond the existing tenant-scoped stores |
| Review / verification | Architect pre-flight (composition, ownership), Reviewer, Verifier at STEP level, with the Verifier explicitly checking that no approved class was modified; GOVERNANCE RECORD annex |
| Definition of Done | (1) Acceptance criteria met. (2) The implementation remediation for `SOURCE-GAP-EXECPLAN-40` is delivered. (3) `SOURCE-GAP-EXECPLAN-40` is **not** closed by this unit: closure needs its prescribed independent verification and a separate human approval. (4) No Gate reopened. (5) AI Verification `PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`. (6) Human approval |
| Blocking rule | `AI VERIFICATION: BLOCKED` if the execution input needs a model/provider selection source or any public contract the sources do not supply (a Human Decision Request is raised), if an approved class would have to change, or if a public API contract would be needed |
| Commit | `P0-6.C-REM-01: Production Composition Root and Central Execution Layer — Minimal Implementation (Remediation)` |
| Approval | Explicit `Approve REM-P0.6.C-01`, valid only after a satisfactory AI verdict. It approves this unit only, does not close `SOURCE-GAP-EXECPLAN-40`, and does not authorize any P1 unit |

**`REM-P0.6.C-02` — Layer Overhead Experiment E1 — Experiment Harness (measurement unit)** *(anchored to `P0.6.C`; registered v1.1.26 on the operator's instruction of 2026-11-27)*

**`REM-P0.6.C-02` is REGISTERED / NOT EXECUTED (v1.1.26), registered on the operator's instruction of 2026-11-27; it is not execution-authorized.** **H-R1 disposition (accepted by the operator for this registration):** REM-P0.6.C-02 is accepted provisionally as the identifier for this bounded execution-overhead measurement experiment. The REM prefix is retained under the current plan grammar without introducing a new identifier class or changing the grammar. This decision applies to this registered experiment and does not establish a blanket naming precedent. Q13's ID rule is applied as written: the grammar `REM-P0.<n>.<letter>-<NN>` is used with `P0.6.C` as the numbering anchor and `-02` continuing that anchor's sequence (verified unused by a repo-wide search before this entry); the anchor reopens nothing and is not a finding that `REM-P0.6.C-01` was defective.

| Field | Value |
|---|---|
| Commands | `Execute REM-P0.6.C-02` → AI Verification → `Approve REM-P0.6.C-02` |
| Authorization state | **EXECUTED, REVIEWED (PASS WITH DOCUMENTED GAPS) and HUMAN-APPROVED as a bounded measurement unit (v1.1.27, 2026-11-28; approval given through the operator's bounded authorization, not a literal `Approve REM-P0.6.C-02` command).** *Superseded text, retained as history:* "REGISTERED / NOT EXECUTED (v1.1.26) … runs only on the human's own explicit `Execute REM-P0.6.C-02`." Results: `control_plane/application/E1_LayerOverheadResults.md` (original record plus the E1-refined section and closure record); runbook `control_plane/application/E1_LayerOverheadExperiment.md`; harness `LayerOverheadExperiment.java` (test tree; skipped by default). Paired T−C p50 medians (µs), original / refined: 70.5/70.3 (1 KB off), 76.2/75.9 (1 KB fmt), 273.5/273.9 (8 KB off), 285.6/282.5 (8 KB fmt); the five-run medians are load-confounded, tails and run-to-run variability are large (two refined runs coincided with 78–99 % system load; cause not established), CPU time not measured, five runs only, no significance claim, no provider cost or savings claim; the runs 1–3 subset is exploratory only. Raw data stays in gitignored `control_plane/target/e1/` and `target/e1-refined/`. No further benchmark cycle is warranted at this stage. Approves this unit only; approves no capability gate, does not authorize `EXE-P0.2.B`, completes no provider integration and closes no source gap. |
| Dependencies | **Required prerequisite:** `REM-P0.6.C-01` executed, AI-verified, **committed** and human-approved (met at v1.1.26: `158609a`). **Not prerequisites:** Request A; Request B; provider selection; provider credentials; a provider adapter; real-provider execution; real pricing; provider usage reporting; a certified tokenizer. The common preconditions of §18.14.9 still apply at its pre-flight (a green full-workspace `mvn clean test` baseline recorded at the start with its exact result line; no uncommitted change inside the unit's file scope; the operator's pre-existing modifications excluded from any unit commit). |
| Objective | Produce reproducible evidence of the **absolute** in-process latency, allocation and (where measurable) CPU time that the current `CentralExecutionLayer.execute` adds over an equivalent direct `ExecutionPort.invoke`, under a local, deterministic, non-network, single-thread workload with a test-double port |
| Hypothesis | None about magnitude: the experiment measures and neither predicts nor targets a value. It does **not** establish provider cost or token savings, quality, production or real-provider latency, concurrency behavior, durable-store overhead, enterprise readiness, or any statistical significance. |
| Authoritative input contracts | §18.14.9 (`REM-P0.6.C-01` row; Q5, Q9, Q12); `architecture.md` OBJ-023/OBJ-026 and OI-002 (control-plane overhead is part of optimization value); `eval.md` net-savings framing; root `CLAUDE.md` rules 3–5 |
| Control | Build the `ExecutionRequest` the layer would build (same request and tenant ids, provider/model ids, prompt text, maximum output tokens, timeout) and call the same `port.invoke`; fold the response `content()` into a sink checked at the end of the run so the JIT cannot eliminate the control |
| Treatment | `CentralExecutionLayer.execute(command)`, constructed manually **without Spring** from the real collaborators (precedent: `CentralExecutionLayerTest.rebuild`), the same port, equivalent prompt text and request parameters. Two logging variants: **T-off** (root logger OFF) and **T-fmt** (INFO to a discarding appender that formats each message and does no console or file I/O), configured programmatically inside the harness |
| Workload | Two deterministic ASCII user-input sizes, **1 KB** and **8 KB**; one fixed system instruction; one fixed 200-character response; fully reported usage (cached, reasoning, cache read and write all 0) so the cost-derivation and reconciliation paths run; a request-level USD cost cap and output cap so the gate's established path runs; the labelled test pricing (explicit `USD`), the labelled test character-counter tokenizer and a labelled test `AssemblyOverhead` value, all from `src/test`; policy cost caps null. All workload objects and **unique** request ids are built before timing. The experiment exercises these test stand-ins but **must not produce any claim about real provider cost, price, tokenizer or bound** (the test counter is an upper-bound claim only inside test code). |
| Environment metadata | Repository commit and a dirty-flag summary; harness hash; Java version and vendor; Maven version; OS; CPU model, cores and RAM; JVM flags and a `PrintFlagsFinal` extract (tiered-compilation thresholds, GC); power plan and AC state; other observed load; timestamp; timer calibration; payload SHA-256 |
| Measurement procedure | Per JVM run: calibrate the timer (1,000,000 `nanoTime` pairs); per workload a fresh layer and fresh in-memory stores; **warm-up 10,000 invocations per arm**, discarded, alternating; **Pass 1 (latency):** **10,000 measured invocations per workload**, arm order alternating by iteration parity, per-call `System.nanoTime` deltas only, GC count/time deltas for the window; **Pass 2 (allocation/CPU, separate and never mixed into Pass 1):** 2,000 iterations with `getThreadAllocatedBytes` and, only if a resolution check passes, `getCurrentThreadCpuTime`, otherwise `NOT MEASURED` (never zero); integrity assertions run before results are written |
| Run order | **Five fresh JVM runs**, each a separate `mvn -o test -Dtest=LayerOverheadExperiment -Deaioc.e1=true -DargLine="-Xms512m -Xmx512m -XX:+UseSerialGC -XX:+AlwaysPreTouch"`; which logging variant runs first alternates across JVMs; AC power, high-performance power plan, no other heavy process (any observed load recorded). **No concurrency experiment in this unit.** These Maven commands are the procedure of the post-authorization run: they may be executed only after, and within the registered scope and stop conditions of, an explicit `Execute REM-P0.6.C-02`; they are not executable on the strength of this registration. |
| Metrics | Per arm and logging variant: p50, p95, p99, max and IQR of latency (mean secondary). Incremental latency is reported two ways, never merged: (a) the distribution of the paired difference `d_i = T_i − C_i` (p50/p95/p99 of `d`); (b) `p99(T) − p99(C)`. Allocation bytes per call for C and T; CPU time per call or `NOT MEASURED`; GC count and pause time per window; heap-after. **Absolute differences only** — no ratio and no percentage of any provider-call latency. |
| Outlier handling | None removed. Report the number of calls above 10× p50 and the GC events in the same window. |
| Raw samples | Per-call samples are written to `control_plane/target/e1/<run-id>/` (gitignored; running the experiment creates no tracked file); the operator copies out whatever is retained. |
| Results location | A committed results record `control_plane/application/E1_LayerOverheadResults.md` (summary, environment header, limitations); the specification and runbook `control_plane/application/E1_LayerOverheadExperiment.md` |
| Files/Modules | New files only: `control_plane/src/test/java/com/eaioc/controlplane/application/LayerOverheadExperiment.java` (same test package, to reach the package-private `ExecutionTestSupport`; named so that the default surefire includes skip it, and additionally gated by `@EnabledIfSystemProperty(named="eaioc.e1", matches="true")`), and the two `.md` files above. **No production file, no `pom.xml`, no existing test changes.** The surefire default-include behavior and the `-Dtest` override are inferences until one real invocation in the unit confirms them. |
| Explicit exclusions | **No production code change or instrumentation; no `pom.xml` change; no provider call, credential, network access or cost;** no tokenizer, pricing, currency, provider or model decision (Requests A and B stay open); no performance target; no component attribution (end-to-end timing is not attribution); no concurrency claim; no statistical-significance claim; no new benchmarking dependency or framework; no result presented as production, real-provider or percentage overhead. |
| Hard acceptance criteria | (1) All five runs complete without exceptions in any measured window. (2) Every treatment call returns `COMPLETED`. (3) Exactly one ledger entry per treatment request id, all `verified = false`. (4) Port call counts match between arms. (5) Prompt hashes match between arms. (6) Raw samples and the complete environment header (including timer calibration and the warm-up/measurement boundaries) are present. (7) The default build is unchanged: the harness is skipped without the system property and the suite count recorded at the unit's start is unchanged and green. (8) Production code, `pom.xml` and existing tests are byte-unchanged. |
| Repeatability criteria (observations, **not** pass/fail thresholds) | Report, per statistic: the per-run values, the median, the minimum, the maximum and the relative range `(max − min) / median`; the stationarity/drift figure per window (first-half versus second-half p50); the GC events next to the latencies they may explain; and a **second-execution comparison** (how many of a later or independent execution's per-run medians fall inside the first execution's min–max, and by how much any fall outside). A disagreement is reported, never explained away and never silently retried. No statistical-significance claim is made and no latency target is imposed. |
| Failure conditions | Any exception in a measured window; any treatment call not `COMPLETED`; a treatment ledger-entry count other than N or any `verified = true`; differing port call counts or prompt hashes between arms; a missing results or environment header; the default build changed. |
| Failure-Path Test | An exhausted or unscripted port must fail the integrity assertions and abort the run; a missing system property must skip the experiment. |
| Stop conditions | `AI VERIFICATION: BLOCKED` if production code or `pom.xml` must change; a provider call, credential or cost is needed; control and treatment cannot be made equivalent; the run cannot be repeated on the committed code; the unit's file scope contains an uncommitted change; or an unregistered human decision is needed. |
| Security/quality checks | Synthetic payloads and tenant ids only; no fabricated number (a metric that cannot be measured is `NOT MEASURED`, never zero); limitations stated verbatim in the results: instant test-double port (a real provider's latency is orders of magnitude larger, so absolute figures only), in-memory stores, a test tokenizer cheaper than a network count, a mixture of real JTokkit counting (Sanitizer, OutputController) with the test counter (gate), single thread, one power-managed laptop, JIT and GC effects remain, timer overhead, no component attribution, possible unavailability of CPU time. |
| Review / verification | Architect pre-flight (validity, bias, scope), Reviewer, Verifier at STEP level; GOVERNANCE RECORD annex. |
| Definition of Done | Acceptance criteria met; the limitations above present in the results; `SOURCE-GAP-EXECPLAN-29` and `-40` not closed; AI Verification `PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`; human approval. |
| Blocking rule | As Stop conditions. |
| Commit | `P0-6.C-REM-02: Layer overhead experiment E1 — Experiment Harness (Remediation)` (the title follows the plan's remediation convention under the provisional H-R1 disposition) |
| Approval | Explicit `Approve REM-P0.6.C-02`, valid only after a satisfactory AI verdict. It approves this unit only and authorizes no provider step. |
| Execution authorization | **A separate explicit `Execute REM-P0.6.C-02` instruction is required before any E1 experiment is run; this registration grants none.** Registration of REM-P0.6.C-02 does not authorize execution of the experiment, Maven commands associated with the experiment, or any experiment-specific build, test or measurement activity. These activities require a separate explicit Execute REM-P0.6.C-02 authorization. Following that authorization, Maven execution is permitted only within the registered experiment scope and its stated stop conditions. (This restricts E1 execution activities before authorization only; it does not prohibit Maven use elsewhere in the repository.) |

**`REM-P0.6.C-05` — Local Command-Line Interface and Packaged Application (Separately Authorized feature unit)** *(anchored to `P0.6.C` for numbering only; registered v1.1.37 on the operator's approval of H1–H8, 2026-12-03)*

**At registration (v1.1.37) `REM-P0.6.C-05` was REGISTERED / NOT EXECUTED and not execution-authorized; its current state is the "Authorization state" row below.** Classification: **Separately Authorized.** This is a new local feature, not a remediation of a defect. The operator authorized the `REM-` identifier for it as a **one-time exception**: it creates no precedent for registering later features, closes no gate and closes no source gap (including `SOURCE-GAP-EXECPLAN-40`). The anchor reopens nothing and is not a finding about any earlier unit. The number `-05` appeared in no tracked file before this entry; `-03` and the `-04` family appear in code or evidence records and are not registered by this entry.

**Approval record.** The operator's approval of H1–H8, supplied on 2026-12-03 as a **pasted approval block** in the Claude Code session (session text, not a repository file). It authorizes this registration and its dedicated documentation commit only. It does not authorize implementation, which requires a separate explicit `Execute REM-P0.6.C-05`. (That is the position at registration; the "Authorization state" row below states the current one.) The readiness proposal it approves is also session text; the parts that bind this unit are recorded here, and this entry governs.

| Decision | Recorded |
|---|---|
| H1 — Registration | One-time Separately Authorized exception for this local CLI feature; no precedent; closes no existing gate or source gap |
| H2 — Provider architecture | Interim provider-neutral `ServiceLoader` lookup, and packaging of the existing Anthropic adapter, approved for this unit. `ADR-0005` stays `PROPOSED` and undecided. A **fresh Architect pre-flight** must approve the exact interface placement, dependency direction, service registration and packaging **before implementation**; a material Architect objection stops implementation and returns to the operator |
| H3 — Guard tests | Only the three exact file-list updates below; every existing restriction, assertion and prohibition stays unchanged; explicit tests for provider discovery and for the packaged service registration are added |
| H4 — Configuration | Local properties files as an **interim single-operator** configuration source. Tenant and organization values are operator-supplied labels, **not** authenticated identity and not proof of isolation. Local policy properties are not an enterprise policy authority. Missing or blank required identity values fail closed. Provider credentials come from the environment only |
| H5 — CLI contract | CLI flags and exit codes are unit-local implementation details, not public API commitments |
| H6 — Registration commit | This plan registration and the operator runbook update, in one separate registration-only commit with no unrelated modification; no push |
| H7 — Implementation commit | After a separate `Execute`, **one** unit-scoped implementation commit, only if the complete required tests, the build, the packaged loopback demonstration, the AI verification report and the independent Reviewer and Verifier assessments **all** pass. A failed or incompletely verified implementation is not committed. No push. After the commit, wait for the operator's separate `Approve REM-P0.6.C-05` |
| H8 — Schedule | The 47-hour Sprint 1 planning baseline below at 15 focused hours per week. Quality is not negotiable: contingency is used before any scope reduction or weakened acceptance criterion. Slippage is reported and a revised target obtained where necessary |

**Registration correction (v1.1.38).** Authorized by the operator on 2026-12-04 (pasted authorization block, session text) after an independent read-only verification of v1.1.37. It corrects findings A–E: configuration sources and fields (A), common governance (B), packaged acceptance (C), verdict thresholds (D), logging initialization (E). It preserves the H1–H8 decisions, exclusions, guard restrictions and schedule targets, and authorizes no implementation. `Execute REM-P0.6.C-05` still needs the operator's separate instruction after this revision has been verified.

| Field | Value |
|---|---|
| Commands | `Execute REM-P0.6.C-05` → AI Verification → `Approve REM-P0.6.C-05` |
| Authorization state | **IMPLEMENTED, TESTED, COMMITTED, AI-VERIFIED; HUMAN APPROVAL PENDING** (v1.1.42, 2026-12-05; see "Amendment and state record (v1.1.42)" below, which covers the amended contract, "Authorization clarification (v1.1.43)" and "Authorization chronology correction (v1.1.44)"). Not approved. The v1.1.41 and v1.1.40 states are superseded; record supplements v1.1.45 and v1.1.46; authorization classification D-37 was disputed and unresolved through v1.1.54 and was decided by the operator on 2026-12-18 (plan v1.1.55, "D-37 decision record"): **"AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED"**; D-39 was decided by the operator on 2026-12-20 as a bounded historical disposition only (plan v1.1.57, "D-39 decision record"; it accepts no risk and waives nothing); D-38 and D-40 remain open; HUMAN APPROVAL PENDING is unchanged |
| Dependencies | `REM-P0.6.C-01` executed, committed and human-approved (met: `158609a`). The common preconditions of §18.14.9 apply at pre-flight, plus the H2 Architect approval before any implementation. Request A, Request B, provider credentials, real-provider execution, real pricing and a certified tokenizer are not prerequisites |
| Objective | A runnable local command-line application that processes one request per process through the existing central execution layer, selecting a provider by configuration, demonstrated offline against a loopback server |
| In scope | One-request-per-process CLI; provider selection; configuration loading; a content-safe report; an executable jar; offline tests; an operator guide |
| Explicit exclusions | Network endpoint; durable ledger or duplicate protection; retries; cost caps or input limits; system or developer prompts; new optimization; `ContextItem` or tenant-scope work; any `core/` or public contract change; live provider calls; API keys; paid usage; any production-readiness, multi-tenancy, verified-savings or live-provider claim |
| Provider extension point (subject to the H2 Architect pre-flight) | `providers/adapters`: `ProviderFactory` (provider id, create from the environment, static selection through `ServiceLoader`) and `ProviderSelectionException` (content-free reason code). `providers/adapters/anthropic`: `AnthropicProviderFactory` (public no-argument constructor without side effects; reads the credential only on creation). `ControlPlaneConfiguration` creates a port only when `eaioc.provider` is set |
| Provider selection (fail closed) | No selection or a blank id refuses, even with one provider present; unknown id or no implementation refuses; a duplicate id anywhere refuses; a registered class that is missing or broken refuses the whole selection; a creation failure or null result refuses, with no fallback |
| Configuration contract | Files `run.properties`, `policy.properties`, optional `pricing.properties`, and the environment; the exact fields are in the four rows below. **No hard-coded configuration default:** no configuration value is supplied by this unit's code or taken from a built-in default; a required value that is absent or blank fails closed. Missing, blank, unknown or duplicate file keys are rejected. A key is optional only where a row below says so, and an absent optional key means *absent* (no value), never a substituted value. Property key spellings are unit-local (H5) and are fixed in `CLI.md`. A tenant mismatch between the files blocks through the existing gate (exit 3; a consistency check, **not** authentication); an organization mismatch is refused by the CLI (exit 2). Blank identity values are rejected as the existing `ControlPlaneRequest` constructor already does; **no new platform-wide blank-value rule is introduced** and DC-5 stays open. Spring properties are set explicitly at highest precedence so a stray environment variable cannot select a provider or enable duplicate-block removal (which this unit keeps off: it is a fixed exclusion, not a configurable setting). Input text comes from a file or stdin. **The output-token cap is not a spend limit.** Every report states that the labels are operator-supplied, that there is no authentication, authorization or tenant isolation, and that the policy file is not an enterprise authority |
| Fields: `run.properties` | `schemaVersion`; `applicationId`; provider id; model id; request timeout (`timeoutMs`); output-token cap (`BudgetConstraints.maxOutputTokens`); assembly overhead tokens (`AssemblyOverhead.tokens`); classification (`SecurityClassification`: `level`; `containsPii`, required; optional `piiCategories`, `dataResidency`; accepted values are limited by "Unsupported requirements" below); quality requirements (`minQualityScore`, `qualityTier`, `allowDegraded`, `validationRequired`); latency requirements (`interactive`; optional `maxE2eLatencyMs`, `maxTtftMs`); task id (`taskId`); tenant (`tenantId`); organization (`organizationId`). The other `BudgetConstraints` members (`maxInputTokens`, `maxCostUsd`, `maxReasoningTokens`) get no key and are left absent |
| Fields: `policy.properties` | The existing `OptimizationPolicy` components. Required: `policyId`, `policyVersion`, `schemaVersion`, `tenantId`, `organizationId`, `effectiveFrom`, `enabledStages`, `disabledStages`, `optimizationDepth`, `requireNetSavings`, `modelAllowlist`, `modelDenylist`, `defaultModelId`, `cascadeEnabled`, `minQualityScore`, `minTaskSuccessRate`, `maxRegressionDelta`, `exactCacheEnabled`, `semanticCacheEnabled`, `semanticSimilarityThreshold`, `cachePiiProhibited`, `piiHandling`, `complianceFrameworks`, `rolloutPct`, `shadowMode`, `createdBy`, `changeReason` (a list may be written as an explicitly empty list in the form `CLI.md` defines; that is not a blank or missing value). Optional: `effectiveUntil`, `maxInputTokens`, `maxOutputTokens`, `maxCostPerRequest`, `maxMonthlyCost`, `maxE2eLatencyMs`, `maxOptimizationOverheadMs`, `dataResidency`, `approvedBy`. The existing gate's behavior is unchanged; before the gate, the CLI additionally refuses the values listed under "Unsupported requirements" |
| Fields: `pricing.properties` (optional file) | The existing `PricingDefinition` components. Required when the file is given: `providerId`, `modelId`, `pricingVersion`, `currency`, `inputPricePer1k`, `outputPricePer1k`, `supportsReasoningControls`, `provenance`. Optional: `cachedInputPricePer1k`, `reasoningPricePer1k`, `outputLimitTokens`. Without the file no pricing is configured; no rate or currency is ever assumed |
| Fields: environment (read by the provider factory) | Secret: `EAIOC_ANTHROPIC_API_KEY`. Required: `EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS`, `EAIOC_ANTHROPIC_BASE_URL`, `EAIOC_ANTHROPIC_VERSION`, `EAIOC_ANTHROPIC_CONNECT_TIMEOUT_MS`. The existing `AnthropicConfig` has built-in defaults for the last three; it is **not modified**, and the new `AnthropicProviderFactory` refuses creation when any of them is absent or blank, so no default is reached through this unit. Safety opt-in: `EAIOC_ANTHROPIC_ALLOW_NON_DEFAULT_BASE_URL=true` is required, as today, for any non-official base URL including a loopback one; absent means not allowed. The credential comes from the environment only |
| Approved request inputs (D1–D3) | `requestId` is a new random UUID per invocation; `correlationId` is the optional CLI flag value, otherwise `requestId`; `userInput` comes from the input file or stdin. **Unit-specific constants, not hidden configuration defaults:** `requestType` = `GENERIC_LLM`; `iterationNumber` = 0; `bypassOptimization` = false; empty `complianceRequirements` and `metadata`; absent `agentId`, `sessionId`, `workflowId`, `parentTaskId`, `agentState`, `freshnessRequirements`, `ttlMs`; `timestamp` is the instant the request is built; `systemContext` and `developerContext` are excluded and absent. The output schema has no required fields and the existing built-in extractor is used: **no schema validation and no structured-output conformance is provided**, and the report says so |
| Unsupported requirements (fail closed, D6 and C0–C7) | The CLI refuses with exit 2, **before the application context is created, any credential or provider environment setting is read, or any provider is invoked**, and also under `--validate`: `level` other than `PUBLIC`; `containsPii` missing or not `false`; non-empty `piiCategories`; any classification `dataResidency`; any policy `dataResidency` (an empty list included); non-empty `modelAllowlist`, `modelDenylist`, `enabledStages`, `disabledStages` or `complianceFrameworks` (an empty list means no restriction declared); `piiHandling` other than `BLOCK`; `shadowMode` = true; `rolloutPct` other than `1.0`; any `maxMonthlyCost`; `validationRequired` = true; organization mismatch between the files. `piiHandling` = `BLOCK` is accepted only together with an explicit `containsPii` = false and no PII category. The existing gate is unchanged and still decides tenant, effective window, structural validity, `maxInputTokens`, `maxOutputTokens` and `maxCostPerRequest` |
| PII and data statement (required in the report and `CLI.md`) | `containsPii` = false is an **operator declaration, not PII detection**. The CLI does not inspect input for PII and cannot guarantee that undeclared PII is absent. This local development CLI is restricted to **synthetic, non-sensitive input**. No PII detection, scrubbing or protection, and no new enterprise policy enforcement, is implemented or claimed |
| Rollout value (interpretation, C7) | Staged rollout is **not implemented**, and the report says so. `interfaces.md` types `rollout_pct` as a float and gives no default or unit; `conventions.md` §18.4 calls it the fraction of traffic covered. This unit therefore takes `1.0` (full coverage, as the existing test fixtures use) as the only neutral value. This is a unit-local interpretation, not a contract definition, and is subject to the operator's boundary review |
| Exit codes (unit-local, H5) | The complete contract is the "Exit-code contract" table below this table; it replaces the earlier short list |
| Response acceptance and report (D4, D5, C8–C11) | The report separates **central execution lifecycle** (`central_status`, verbatim, plus whether the provider was invoked, whether a result was received, the finish reason and the failure classification; after an accounting-record failure the central layer does not carry the finish reason, so whether a result was received is reported as unknown) from **CLI response acceptance** (`response_disposition`, whether the response was written to stdout, the exit code and the rerun guidance). A central status of `COMPLETED` is **not** proof of an accepted or usable response. A response is accepted only for finish reason `STOP` with no truncation and, **as amended in v1.1.42**, text that is not blank. Content-filtered, provider-error, tool-call, missing-reason, truncated and (v1.1.42) blank responses are withheld from stdout. Truncation means the provider reports `MAX_TOKENS` or the existing output controls shortened the text to the output-token limit; the report records which (both if both) and the partial text is never written. Treating output-controls truncation like the provider's `MAX_TOKENS` is a unit-local interpretation of C10 for the operator's boundary review: the output controls count with their own tokenizer, so a response the provider finished with `STOP` can still be shortened and then exits 6. Existing central-layer status values and log lines are unchanged and may still say `COMPLETED` for a response the CLI rejects; `CLI.md` and the runbook say so |
| Packaging | Spring Boot `repackage` with `start-class` `…application.EaiocCli` and a fixed `project.build.outputTimestamp`; a second Surefire execution of `*IT` in `integration-test`; CLI logging configuration `eaioc-cli-logback.xml`, which the CLI selects **before any logger is initialized** (the logging library's unconfigured default writes debug output to stdout). All log output goes to stderr; the application framework's startup banner is disabled; stdout carries no log or banner output. `pom.xml` must not contain the vendor name or HTTP library names, comments included (an existing guard scans the whole file). Maven runs offline; if an artifact is missing, ask before any online download |
| Files (paths under `control_plane/`) | New: `application/{EaiocCli, CliConfiguration, CliReport}.java`; the three provider files above; `src/main/resources/META-INF/services/` registration for `ProviderFactory`; `src/main/resources/eaioc-cli-logback.xml`; `CLI.md`; example `.properties` files; the tests below. Changed: `ControlPlaneConfiguration.java`, `pom.xml`, and the guard lists below |
| Authorized guard updates (H3; exact lists only) | `ApplicationScopeTest` application package files 6 → 9; `ExecutionPortScopeTest` adapter package files 8 → 10; `ExecutionPortScopeTest` vendor package files 4 → 5. The CLI must also respect the existing application guard against `.write(` and `.invoke(` |
| New tests | `ProviderSelectionTest` (every fail-closed case), `ServiceRegistrationTest` (exact registration contents), `EaiocCliTest`, `CliConfigurationTest`, `CliReportTest`, `CliRedactionTest`, `CliExitCodeTest`, `CliStreamTest`, `PackagedCliIT` (`java -jar` with a cleared environment, a fake key and a loopback server: manifest, packaged service registration, success, failures, exit codes, stream separation) |
| Acceptance criteria | (1) `mvn -o clean verify` passes: all existing and new tests, none weakened or newly skipped; `PackagedCliIT` executes a **non-zero** number of tests (zero executed fails this criterion). (2) `java -jar` runs; help and validation work. (3) An end-to-end request run through `java -jar` on the packaged jar, with a cleared environment holding only the listed settings and a fake key, against a loopback provider (the cleared environment may also keep operating-system variables the JVM needs to start and open sockets; none of them is a configuration setting, and the same applies to `PackagedCliIT`), passes through the central layer, gate, selected port, output controls and ledger. (4) Existing gate, duplicate and output controls behave unchanged; every unsupported-requirement refusal is tested and causes no provider call; no response that is not accepted reaches stdout (the only exceptions are the two write failures under exit code 5). (5) Provider selection fails closed in every listed case. (6) Unmeasured values show `NOT_MEASURED`; the ledger shows `verified=false`; no savings are claimed. (7) The report states that cost caps and input limits are unavailable and that the ledger and duplicate protection end with the process, and carries the PII and data statement, the no-schema-validation and no-staged-rollout statements and the limitations listed below. (8) A fake key and a marker prompt appear in no log, error or report; the response goes only to stdout. (9) Each exit code is tested against the exit-code contract; a trigger that cannot be produced through the packaged jar (for example duplicate rejection, accounting-record failure, a write failure or a missing provider) is tested directly. (10) The guide covers setup, failures, rerun risk, JVM debug flags that could expose headers, the PII and data statement, the listed limitations and the difference between central lifecycle status and response acceptance. (11) Independent Reviewer and Verifier assessments pass. (12) Human approval |
| Execution procedure | Check `git status`; copy existing Surefire reports outside the repository before `clean` removes them; baseline `mvn -o clean test` from `control_plane` (stop if it fails); H2 Architect pre-flight; Architect follow-up where decisions change the design; operator decisions recorded (v1.1.40); operator review of the implementation boundaries and separate implementation authorization (stop until given); implementation; `mvn -o clean verify`; packaged loopback demonstration with a fake key; independent Reviewer and Verifier; AI verification report; commit only under H7; wait for approval |
| Stop conditions | `AI VERIFICATION: BLOCKED` on a material Architect objection; a guard, assertion or prohibition needing any change beyond the three listed lists; an approved contract or `core/` type needing change; a credential, paid call or live provider call being needed; a needed unregistered human decision; or an uncommitted change inside the unit's file scope. The operator's existing modifications (including `.vscode/settings.json`) stay out of every unit commit |
| Review / verification | Architect pre-flight before implementation, then independent Reviewer and independent Verifier, at STEP level; GOVERNANCE RECORD annex. A governance-agent `ESCALATED` or `PENDING` finding maps to `AI VERIFICATION: BLOCKED` |
| Verdict thresholds (before any commit) | Reviewer: `PASS`, or `PASS WITH REQUIRED FOLLOW-UP` once every required follow-up is resolved and the resolution verified. Verifier: `CONFORMANT`, or `CONFORMANT WITH DOCUMENTED GAPS`. For both: no unresolved critical, high or material finding, every required follow-up resolved and verified, and no unmet acceptance criterion among (1)–(11). A low finding that is not a required follow-up may be recorded, with its justification, instead of being resolved. No unresolved material finding is silently accepted. `CHANGES REQUIRED`, `NON-CONFORMANT` or `BLOCKED BY SOURCE CONFLICT` never permits a commit |
| Common governance (explicit) | The six items of "Execution governance common to all five units" apply as reproduced exactly below this table, with the applicability stated there. In addition: classified "Separately Authorized" (§18.20.J); not counted among the 48 units or 54 checkpoints; it handles a credential and tenant labels, so it is routed as a SECURITY (tenant isolation, fail-closed) change; the commit title is the one registered in this table, not the "(Remediation)" pattern |
| Definition of Done | Acceptance criteria (1)–(11) met, including the packaged loopback demonstration of (3); the verdict thresholds above met; AI Verification `PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`; one commit under H7; human approval. No gate reopened; no source gap closed; `ADR-0005` not ratified |
| Commit | `P0-6.C-REM-05: Local CLI and Packaged Application — Minimal Implementation (Separately Authorized)` |
| Approval | Explicit `Approve REM-P0.6.C-05`, valid only after a satisfactory AI verdict. It approves this unit only |

**Registration correction (v1.1.39).** Authorized by the operator on 2026-12-04 (session text) after a comparison of v1.1.38 with the operator's correction request. It changes only the presentation of the common governance and the verdict-threshold row; scope, exclusions, decisions, guard restrictions and schedule targets are unchanged. It authorizes no implementation.

**`REM-P0.6.C-05` common execution governance — reproduced exactly from "Execution governance common to all five units" above.** The source text was written for five other units; the quotation is unaltered.

> 1. **Standalone, per-unit.** `Execute REM-P0.<n>.<letter>-<NN>` runs exactly that unit, then AI Verification, then stops for its own `Approve REM-P0.<n>.<letter>-<NN>`. None is path-internal; each is "Separately Authorized" in the §18.20.J classification. None opens a §18.20 authorized path, none continues automatically, and no `CONTINUING` state applies. A passing test, an AI PASS, a commit or an approval of one unit never authorizes another (§18.11.12, §18.20.P). The recommended order below is advice, not a chain.
> 2. **Routing.** The main session runs the Architect pre-flight before implementation (the `EXE-P0.2.B` ordering deviation, §18.14.8, is not repeated), then the Reviewer and Verifier at STEP level, with a GOVERNANCE RECORD annex (§18.19; `eaioc-agent-orchestration`). Security-relevant units (`REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.1.B-04`, `REM-P0.6.C-01`) are SECURITY (tenant isolation, fail-closed) changes. A governance-agent `ESCALATED`/`PENDING` finding maps to `AI VERIFICATION: BLOCKED`.
> 3. **Common preconditions** (re-verified at pre-flight, §18.19.3, never trusted from this text): (1) plan v1.1.21 committed, with each Q decision the unit realizes recorded in §18.14.9 as human-approved (2026-11-06); (2) Capability Gates P0.1–P0.6 approved (git and plan); (3) no uncommitted change inside the unit's file scope, with the operator's pre-existing `.vscode/settings.json` and `control_plane/core/ContextEngineFoundation.md` modifications and the untracked DELIVERY-01 `journey/` files left untouched and excluded from every unit commit (unless `REM-P0.6.C-01` absorbs the latter); (4) the unit's dependencies executed, AI-verified **and** human-approved; (5) a green `mvn clean test` baseline recorded at the unit's start, with its exact result line; (6) no open blocker or unresolved Human Decision Request for the unit.
> 4. **Common constraints.** No change to `interfaces.md`, `architecture.md`, `conventions.md`, an ADR or the frozen canonical ledger schema without a separately approved contract decision. No type is created in `core/` (§18.13); a need for one ends the unit `BLOCKED`. No approved P0 class is modified except where a unit's row says so. `CostLedgerTenantIsolationTest` (Capability 1) is not modified. No provider name, model name, framework or credential appears in core code (root rule 1). Tenant isolation is first namespace component everywhere (rule 4). No fabricated savings, cost or verified data (rule 5). Security-classified content is never pruned or dropped (rule 6). No unit introduces a public REST/API contract, tenant/organization identity resolution (`SOURCE-GAP-EXECPLAN-46`) or organization-level budgets. Any need to invent a member, rule, default, ID or error code ends the unit `BLOCKED` with a Human Decision Request. The execution measurement record and the central layer's execution result are not execution truth owned by the Execution State Manager (`conventions.md` §2.2, `execution/state`), and "reconciliation" in these units means reconciling an estimated cost with an actual cost, not the Reconciliation Engine (`execution/reconciliation`).
> 5. **Reports and commits.** The §18.12.3 ten-line AI Verification Report with exactly one of the four verdicts; one commit per unit holding only the unit's own files (never `.vscode/`, `CLAUDE.md` or status documents); commit title `P0-<n>.<letter>-REM-<NN>: <Title> — Minimal Implementation (Remediation)`; no push.
> 6. **Units may surface new human decisions.** A unit never decides a legitimate alternative; the Architect pre-flight returns `BLOCKED` with a Human Decision Request where the sources do not establish an answer.

**Applicability to `REM-P0.6.C-05`.** Wherever the quotation says "these units", "each" or "a unit", it includes this unit. The only departures:

- Item 1: the closing sentence about "the recommended order below" concerns the five units' ordering and does not apply.
- Item 2: the list of security-relevant units does not name this unit; this unit is also routed as a SECURITY change (table above).
- Item 3: precondition (1) (plan v1.1.21 and Q decisions) does not apply; this unit realizes H1–H8, recorded above. In precondition (3), the operator's pre-existing modifications now also include `CLAUDE.md`, left untouched and excluded from every unit commit; the `journey/` clause is historical.
- Item 4: for "except where a unit's row says so", this unit's row names `ControlPlaneConfiguration.java`.
- Item 5: the commit-title pattern does not apply; the registered title applies: `P0-6.C-REM-05: Local CLI and Packaged Application — Minimal Implementation (Separately Authorized)`.

**Registration amendment (v1.1.40) — decisions after the H2 Architect pre-flight.** On 2026-12-04 the operator issued `Execute REM-P0.6.C-05`. The offline baseline `mvn -o -B clean test` at `c3d394e` ran 752 tests with 0 failures, 0 errors and 3 skipped (`BUILD SUCCESS`; Java 25.0.1, Maven 3.9.9). The Architect pre-flight returned `APPROVED WITH CONDITIONS` with no material objection to interface placement, dependency direction, service registration or packaging. After the operator's decisions, its follow-up reported implementation blocked pending this amendment. No code was written. The operator's decisions are session text, not a repository file; what binds the unit is recorded here. The operator authorized this amendment as documentation only, with one commit, no push and no code, accepted the proposed boundaries subject to the refinements below, and reserved a separate review and authorization of the implementation boundaries before any code is written.

| Decision | Recorded |
|---|---|
| D1 | `schemaVersion` and `applicationId` from `run.properties`; new UUID `requestId` per invocation; `correlationId` defaults to `requestId`; `requestType` fixed `GENERIC_LLM` |
| D2 | Empty output schema and the existing extractor; disclose that schema validation and structured-output conformance are not provided |
| D3 | The fixed optional-field behavior, documented as unit-specific constants |
| D4 | Exit codes as in the contract below; 1 for unexpected errors before execution, 5 for uncertain outcomes after it starts, with an explicit do-not-rerun warning; transport completion is distinct from response acceptance |
| D5 | Every limitation disclosed; an error or content-filtered response is never represented as an ordinary success and gets a non-success exit |
| D6 | Disclosure-only handling not accepted; unsupported security-affecting requirements are refused, fail closed; classification and PII flags are not silently ignored; no scrubbing or new enforcement |
| C0 | `piiHandling` = `BLOCK` only with explicit `containsPii` = false and no PII category; declaration-based, with the statement above |
| C1 | A refusal under D6 exits 2 |
| C2 | Only `level` = `PUBLIC` |
| C3 | Any `maxMonthlyCost` refused |
| C4 | `validationRequired` = true refused |
| C5 | Empty model allow and deny lists mean no restriction declared |
| C6 | Organization mismatch between files refused |
| C7 | `shadowMode` = true refused; only the neutral `rolloutPct` accepted, non-default values refused, and staged rollout disclosed as not implemented |
| C8 | Provider finish reason `ERROR`: exit 6, text withheld |
| C9 | Finish reason `TOOL_CALLS`: exit 6, text withheld |
| C10 | A response truncated at the token limit is incomplete: exit 6, partial text withheld, truncation reason recorded (changes the earlier proposal) |
| C11 | Existing central-layer logs unchanged; no approved central-layer class modified; report, guide and runbook distinguish lifecycle status from acceptance |
| C12 | Any unexpected error after entry into central execution exits 5, even when the CLI cannot tell whether the provider was reached; the report says the outcome is unknown and the operation must not be rerun automatically |

**Exit-code contract.** Exactly one code per run. Phases are checked in this order, so no two rows overlap: (a) flags, files, input and the unsupported-requirement checks; (b) application context and provider selection; (c) building the request; (d) central execution; (e) classifying the outcome and writing the output. In phase (e) the first matching row in the order 5, 4, 3, 7, 6, 0 applies.

| Code | Exact trigger | Response text on stdout | Outcome known? |
|---|---|---|---|
| 0 | `--run`: central status `COMPLETED`, finish reason `STOP`, not truncated, response text not blank (v1.1.42), and the response written completely. Also: `--help` printed, or `--validate` passed (neither executes anything) | Only for a successful `--run`; help and validation text go to stderr | Known: accepted (or nothing executed) |
| 1 | Unexpected error in phases (a)–(c) that is not covered by code 2 or 7 | No | Known: central execution was not entered; no provider call |
| 2 | **Configuration refusal** in phase (a): bad or missing flag; unreadable or non-UTF-8 file or input; missing, blank, unknown, duplicate or unparseable key or value (including a missing provider id); a value that the CLI or an existing type's constructor rejects as invalid or out of range (the CLI checks these in phase (a)); any "Unsupported requirements" case. Values the existing gate judges, such as a non-positive output-token cap, remain code 3 | No | Known: nothing executed; no provider setting or credential read |
| 3 | **Execution refusal**: central status `BLOCKED_BY_POLICY_GATE` (for example tenant mismatch, effective window, cost-capped or input-limited policy) or `REJECTED_DUPLICATE` | No | Known: this invocation made no provider call |
| 4 | **Provider failure with a definite answer**: central status `PROVIDER_FAILED` with classification `DEFINITELY_NOT_EXECUTED` or `NON_RETRYABLE`, and no accounting-record failure | No | `DEFINITELY_NOT_EXECUTED`: known, not executed. `NON_RETRYABLE`: known rejection; whether execution or cost occurred is unknown |
| 5 | **Uncertain outcome**: accounting-record failure after the provider was invoked; `PROVIDER_FAILED` classified `OUTCOME_UNCERTAIN` or unclassified; any unexpected error from entry into central execution onward, including failure to write the response or report | No, except two write failures: a failed response write may leave partial text, and a report write that fails after the response was written leaves the full response on stdout. Neither is an accepted result | **Unknown.** The provider may have executed and billed. Do not rerun automatically |
| 6 | **Response rejected or withheld** after the provider returned: central status `OUTPUT_REJECTED`; or `COMPLETED` with finish reason `CONTENT_FILTER`, `ERROR`, `TOOL_CALLS`, `MAX_TOKENS` or none; or truncated by the output controls; or (v1.1.42) `COMPLETED` with finish reason `STOP`, not truncated, and response text that is empty or whitespace-only | No | Known: the provider executed and no response was accepted; a rerun is a new execution and may bill again |
| 7 | **Provider unavailable or other fail-closed result before the provider**: provider selection failure (unknown id, no or duplicate or broken registration, creation failure including a missing provider environment setting), also under `--validate` for registration failures; central status `NO_PROVIDER`; `FAILED_CLOSED` without an accounting-record failure | No | Known: no provider call |

**No exit path prints exception message content or a stack trace.** All of 0–7 are used. Codes 8 and above are not used by the CLI and are reserved. Codes produced by the Java runtime or the operating system (a JVM that cannot start may itself return 1; interruption or a forced kill returns other values) are outside this contract: if execution may have started, treat the outcome as unknown and do not rerun automatically.

**Limitations to disclose (D5).** No tokenizer; no pricing without a pricing file, and non-USD pricing yields no estimate; UTC clock; provider response body capped at 4 MiB; redirects not followed; latency limits accepted but not enforced (only the request timeout applies); request quality requirements (`minQualityScore`, `qualityTier`, `allowDegraded`) accepted but not enforced; `--validate` does not run the gate, so a configuration that validates can still exit 3; only the policy checks named above are enforced; the existing `EaiocApplication` entry point would also create a provider if `EAIOC_PROVIDER` is set; interruption leaves the outcome uncertain; an error or content-filtered provider response is not a success.

**Implementation boundaries (as of v1.1.40: for the operator's review; no code until separately authorized).**

- New: `EaiocCli`, `CliConfiguration`, `CliReport`; `ProviderFactory`, `ProviderSelectionException`, `AnthropicProviderFactory`; one service registration file; `eaioc-cli-logback.xml`; `CLI.md`; example properties; the nine registered tests.
- Changed: `ControlPlaneConfiguration`, `pom.xml` and the three authorized guard file lists. Nothing else.
- Not built: PII detection or scrubbing, model or residency enforcement, audit sink, schema validation, staged rollout, retries, durable state, cost caps, any `core/` type or contract change, any change to `CentralExecutionLayer`, the gate or output controls.
- Architect conditions: `ProviderSelectionException` carries a reason code only, with no message or cause; selection catches registration errors and refuses on any duplicate id; the service file holds exactly the one factory line; the factory refuses absent or blank settings before `AnthropicConfig.fromEnvironment`; no CLI class imports `ExecutionPort`, names `CostLedgerStore` or uses `.invoke(` or `.write(`; no vendor name outside the adapter package; context created without `SpringApplication.run`, with the two properties added at highest precedence; the logging file is selected in the first statement of `main`, with no static logger, a no-op status listener, output to stderr and framework logging off; the second Surefire execution fails if no test runs.
- Parsing and CLI behavior: strict `true`/`false`; non-finite numbers and duplicate keys rejected; errors never echo values or unknown key text; the request object is never printed; strict UTF-8 in and out, input and accepted response unaltered; report and logs on stderr; flags `--help`, `--validate`, `--run`, `--policy`, `--pricing`, `--input` (otherwise stdin), `--correlation-id`, and a run-file flag fixed in `CLI.md`; no default file locations; `--validate` checks files and provider registration and reads no provider setting or credential.
- Calls: offline and loopback only, fake credential; no live or paid call.

**State record (v1.1.41, 2026-12-05) — `REM-P0.6.C-05`.** Recorded on the operator's instruction of 2026-12-05 (session text). It records state and evidence; it approves nothing.

| State | Value |
|---|---|
| IMPLEMENTED | Yes — `bb9832cb97eee2b5a3071684f290ba63f601c931` (2026-12-04) and the corrective commit that carries this record |
| TESTED | Yes — offline `mvn -o -B -Dstyle.color=never clean verify`, exit 0: 814 unit tests (0 failures, 0 errors, 3 skipped, as at baseline) and 14 packaged tests (0 failures, 0 errors, 0 skipped); Java 25.0.1, Maven 3.9.9; 26 loopback scenarios with the same jar (SHA-256 `4682eea57afdefcb8ac5774c1dd40be5f36b294a6a3a05609c1a30abab223d3b`). No live provider |
| COMMITTED | Yes — not pushed |
| AI-VERIFIED | Yes — `PASS WITH DOCUMENTED NON-BLOCKING GAP` (the implementing session's own report, a self-assessment; the independent subagent verdicts are below). Gap: behavior against a live provider is not verified |
| HUMAN APPROVAL | **PENDING.** `Approve REM-P0.6.C-05` has not been issued |

**Implementation authorization evidence.** The operator did not issue a literal implementation command. The operator's instruction of 2026-12-04 (pasted session text) said: "Once the contract is unambiguous and the registered authorization conditions are satisfied, continue REM-P0.6.C-05 within its registered implementation boundaries." The implementing session treated this as the separate implementation authorization that v1.1.40 reserved. That reading is the session's, recorded here for the operator to confirm or reject at approval; the instruction does not itself state that the operator had reviewed the boundaries. **Confirmed by the operator on 2026-12-05; see "Authorization clarification (v1.1.43)" below.** (v1.1.44: "did not issue a literal implementation command" means no further command after the v1.1.40 amendment; `Execute REM-P0.6.C-05` had been issued. See "Authorization chronology correction (v1.1.44)".)

**Architect verdicts, in order.** (1) Pre-flight, 2026-12-04: `APPROVED WITH CONDITIONS`. (2) Follow-up, 2026-12-04: `BLOCKED for implementation` (interface, dependency, registration and packaging approval unchanged). v1.1.40 was written to answer it; the Architect did **not** re-assess before implementation, and the `bb9832c` commit message does not mention the `BLOCKED` follow-up. (3) Fresh assessment of the committed `bb9832c`, 2026-12-05 (after implementation, not a pre-flight): `APPROVED WITH CONDITIONS` — fix the `rolloutPct` precision defect; obtain authorization for the extra commit; make no empty-response change without an approved amendment.

**Corrective cycle.** An independent technical review found that `rolloutPct` was converted to `double` before comparison, so values next to one (for example `1.0000000000000000001`) were accepted, against acceptance criterion (4). The earlier AI verification of `bb9832c` (`PASS WITH DOCUMENTED NON-BLOCKING GAP`) missed it. Corrected by exact decimal comparison in `CliConfiguration`; `OptimizationPolicy` is unchanged. **H7 exception:** H7 registers one implementation commit; the operator's instruction of 2026-12-05 directed a separate corrective commit (not an amendment of `bb9832c`) holding the corrective files and this status synchronization. Because it holds status documents, it also departs from item 5 of the common execution governance (a unit commit holds no status document), on the same instruction. Neither departure creates a precedent.

**Open for the operator, no behavior changed.** A successful provider response with finish reason `STOP` and empty or whitespace-only text exits 0, which conforms to the registered exit-code contract. Refusing it would change exit rows 0 and 6 and therefore needs an amendment. **Answered 2026-12-05 by the v1.1.42 amendment below.**

**Recorded for a separately scoped future safeguard.** Configuration files and request input are read whole with no size limit. No size limit is registered or implemented for this unit (its exclusions list "cost caps or input limits"); none was added. No source-gap identifier is registered by this note.

**Verification (subagent verdicts, evidence only, not approval).** On the corrective changes, 2026-12-05: Reviewer `PASS WITH REQUIRED FOLLOW-UP` (no code or test change required; documentation wording follow-ups R-1 to R-3 applied; recheck: `PASS`). Verifier `CONFORMANT WITH DOCUMENTED GAPS`; its own offline build of an exported copy of tested tree `00c3861dc53ca4cde1103453c29df7a6ec4138c3` exited 0 with 814 and 14 tests and the same jar SHA-256. Neither re-ran the loopback scenarios. Session build and demonstration evidence, and the agents' reports (outside the repository): `D:\GenAI\Practice\Tok_Agent_evidence_backup\REM-P0.6.C-05-corrective-2026-12-05\`

**Unchanged.** No gate approved; no source gap closed (`SOURCE-GAP-EXECPLAN-40` and `-45` remain open); `ADR-0005` stays `PROPOSED`; no live provider, authentication, tenant isolation, PII detection, schema validation, retries, durable state, cost cap or savings claim.

**Amendment and state record (v1.1.42, 2026-12-05) — `REM-P0.6.C-05`, blank `STOP` response.** The operator's decision, verbatim (pasted session text): "Amend REM-P0.6.C-05: a STOP response whose text is empty or whitespace-only is rejected, withheld from stdout, and returns exit code 6." The same instruction explicitly authorizes this amendment, its implementation, its tests and one further commit. It is not `Approve REM-P0.6.C-05`.

The operator's follow-up instruction of the same date (pasted session text) states the decision as: "A STOP response whose extracted text is empty or whitespace-only, as defined by Java String.isBlank(), is rejected with exit code 6 and withheld from stdout." It confirms the definition, states that U+00A0 and U+200B are not blank under this rule and that a missing or null content field keeps its invalid-response handling, and directs one separate commit holding the code, tests, plan and runbook amendment and guide correction.

| Rule | Value |
|---|---|
| Applies when | Central status `COMPLETED`, finish reason `STOP`, not truncated by the provider or the output controls, and the text that would be written is blank |
| Blank | Java `String.isBlank()`: empty, or only code points for which `Character.isWhitespace` is true. **Not counted:** non-breaking spaces U+00A0, U+2007, U+202F; U+0085; zero-width characters (U+200B among them) and the byte-order mark. Text made only of those is accepted |
| Result | Exit 6; `response_disposition=WITHHELD`; fixed detail `response text is empty or whitespace-only`; nothing on standard output; no retry |
| Precedence | Unchanged order, with this check last: accounting failure, truncation, finish reason, blank. Other finish reasons, truncation, provider errors and uncertain outcomes behave as before |
| Unchanged | Central status stays `COMPLETED`; ledger and measurements as for any completed execution; central-layer logs; `ExecutionPort`, central layer, output controls, accounting, adapter |
| Missing or null text | `ExecutionResult.content` is non-null by contract, so null never reaches the command line. The existing adapter turns an empty content array, only non-text blocks, or a text block without a string value into empty text (now exit 6). A reply whose content array is missing or null is an invalid provider response, handled as before (exit 5, outcome unknown); this amendment does not change it |
| Scope | A unit-local response rule in `CliReport` only. It is not schema validation, and not a platform-wide blank-value rule: DC-5 stays open |

| State | Value |
|---|---|
| IMPLEMENTED | Yes — the commit that carries this record, on top of `b2809d5` |
| TESTED | Yes — offline `mvn -o -B -Dstyle.color=never clean verify`, exit 0: 819 unit tests (0 failures, 0 errors, 3 skipped, as before) and 17 packaged tests (0 failures, 0 errors, 0 skipped); Java 25.0.1, Maven 3.9.9; tested tree `3a232b996b93d0d5d1430e02f098a5849f060158`; 32 loopback scenarios with the same jar (SHA-256 `142c2f5866bdd81670384b620e7fa2e6ba72bb9ddfaf8065dd0e4b5d9848177d`). No live provider |
| COMMITTED | Yes — not pushed |
| AI-VERIFIED | Yes — `PASS WITH DOCUMENTED NON-BLOCKING GAP` (the implementing session's own report, a self-assessment; the subagent verdicts are below). Gap: behavior against a live provider is not verified |
| HUMAN APPROVAL | **PENDING.** `Approve REM-P0.6.C-05` has not been issued |

**Verification (subagent verdicts, evidence only, not approval).** On the final tested tree `3a232b996b93d0d5d1430e02f098a5849f060158`, 2026-12-05: Reviewer `PASS WITH REQUIRED FOLLOW-UP` (one inaccurate record sentence and these fields; both resolved; recheck: `PASS`, after the implementing session's report was saved). Verifier `CONFORMANT WITH DOCUMENTED GAPS`; its own offline build of an exported copy of that tree exited 0 with 819 and 17 tests and the same jar SHA-256, and its own loopback runs of seven response scenarios matched. Earlier verdicts of the same cycle, on tree `af031726c1fa93e072e995460465ab285eaddece`, were the same two classes. Neither re-ran the 32-scenario demonstration. Session build and demonstration evidence and the agents' reports are outside the repository: `D:\GenAI\Practice\Tok_Agent_evidence_backup\REM-P0.6.C-05-F02-2026-12-05\`.

**Architect assessment of this amendment.** A fresh Architect assessed the amendment on 2026-12-05, before the production code was changed (the new tests were written while it ran): `APPROVED WITH CONDITIONS`. It is a separate assessment from the 2026-12-04 follow-up (`BLOCKED for implementation`) and from the 2026-12-05 assessment of `bb9832c` recorded above; none of them replaces another. Conditions: define blank as `String.isBlank()` and disclose its exclusions (done above); update plan, runbook and guide; obtain authorization for the implementation and the further commit (the operator's instructions); the listed tests; redo build, AI verification, Reviewer and Verifier.

**Review follow-ups.** Applied: state fields and reports completed; Architect timing recorded; runbook steps extended; invisible characters in `CliExitCodeTest` literals replaced by escapes (two literal characters, U+00A0 and U+200B, remain as expected values in `PackagedCliIT`; accepted, since altering either fails its byte comparison); U+0085, blank text with output-controls truncation and with no finish reason, and a stronger accounting comparison added to the tests. Accepted as is: no test pairs blank text with an accounting failure (classified before this check). The three low wording notes left unrechecked after `b2809d5` (runbook step order, evidence-folder sentence, v1.1.41 terminal line) were checked by this cycle's Reviewer: all three resolved.

**Commit exception.** H7 registers one implementation commit. `b2809d5` was a first recorded exception; the commit carrying this record is a second, directed by the operator's instruction of 2026-12-05. It holds contract and status documents with the code, a departure from common-governance item 5 on the same instruction. The Definition of Done's "one commit under H7" is therefore not met literally. Neither creates a precedent.

**Still open.** (The 2026-12-04 authorization reading, unconfirmed when v1.1.42 was recorded, was confirmed afterwards; see v1.1.43 below.) No size limit on input or configuration files. No live-provider validation. No gate approved; no source gap closed; `ADR-0005` stays `PROPOSED`.

**Authorization clarification (v1.1.43, 2026-12-05) — `REM-P0.6.C-05`.** The operator's statement, verbatim (pasted session text):

> I confirm that my December 4 instruction to continue REM-P0.6.C-05 within its registered implementation boundaries was my explicit authorization in substance for the original C-05 implementation.
>
> This confirmation is limited to clarifying the original implementation authorization. It does not constitute `Approve REM-P0.6.C-05`, approve any capability gate, close any source gap, or waive the recorded H7 and subsequent corrective-commit exceptions.
>
> Please retain this clarification accurately in the governance record. C-05 remains pending final human acceptance.

**Effect.** It settles the reading recorded under "Implementation authorization evidence" (v1.1.41) for the original implementation, `bb9832c`: that implementation was authorized in substance. The confirmation (not the 4 December instruction, which preceded the implementation) was given after the implementation, and it does not change these historical facts: `Execute REM-P0.6.C-05` had been issued, but no further literal command followed the v1.1.40 amendment; the Architect follow-up verdict was `BLOCKED for implementation` and no re-assessment preceded `bb9832c`. (Wording corrected in v1.1.44.) It changes nothing else: the commit exceptions stand, no gate is approved, no source gap is closed, and the unit remains **HUMAN APPROVAL PENDING**.

**Authorization chronology correction (v1.1.44, 2026-12-05) — `REM-P0.6.C-05`.** Recorded on the operator's instruction of 2026-12-05 after the events were re-read from the local Claude Code session logs and git. Session logs are outside the repository. Times are UTC; local time and git commit times are UTC+05:30. This record approves nothing.

| UTC, 2026-12-04 | Event |
|---|---|
| 13:55:21 | `c3d394e` committed: plan v1.1.39, in force until 14:22:43 |
| 13:55:33 | The operator's message `Execute REM-P0.6.C-05` (logged as a human message; the log marks it as an accepted prompt suggestion, not typed). The only `Execute` for this unit |
| 14:03:23 | Architect pre-flight: `APPROVED WITH CONDITIONS`; the session stops for decisions |
| 14:09:11 | Operator decisions D1–D6; no code until the decisions and follow-up are recorded and the operator has reviewed the boundaries |
| 14:11:56 | Architect follow-up: `BLOCKED for implementation`. Reasons: registered text needed an amendment; the `piiHandling` choice was open; the operator's no-code-before-boundary-review instruction. H2 design approval unchanged |
| 14:15:29 | Operator approves a documentation-only amendment, accepts the proposed boundaries subject to refinements, and reserves a separate authorization of the implementation boundaries |
| 14:22:43 | `a9682cf` committed: plan v1.1.40 |
| 14:23:14 | The session asks for the sentence "I have reviewed the REM-P0.6.C-05 implementation boundaries in plan v1.1.40, including items 1–5, and I authorize implementation under the registered entry." |
| 14:34:00 | The operator's instruction in a new session, including: "Once the contract is unambiguous and the registered authorization conditions are satisfied, continue REM-P0.6.C-05 within its registered implementation boundaries." It asks the session to resolve the five items and to proceed unless a genuine human decision or scope boundary prevents it. It does not contain the requested sentence or state that the boundaries were reviewed |
| 14:38:33 | First write to production source |
| 15:16:42 | `bb9832c` committed (parent `a9682cf`) |

**What authorized the implementation.** Under v1.1.39, `Execute REM-P0.6.C-05` was the registered implementation authorization, subject to the H2 pre-flight and the operator's decisions. The operator's decisions and v1.1.40 then added a boundary review and a separate authorization before code. The 14:34:00 instruction preceded the first production write and is the instruction the implementation relied on; it added no scope. On 2026-12-05 at 06:28:20, after the implementation, the operator confirmed that it was the "explicit authorization in substance". The confirmation states what was meant; it is not the time of the authorization.

**Classification (the implementing session's assessment of its own conduct, for the independent reviewer to test; not an operator determination): `AUTHORIZED WITH DOCUMENTED PROCEDURAL EXCEPTIONS`.** Grounds: `Execute` was issued; the amendment answering the follow-up was committed and the open choice decided before code; the later instruction directed implementation within the registered boundaries before the first write and the operator has confirmed that meaning; the registered entry names no Architect re-assessment step. The weakest point: a stricter reading, under which an Architect `BLOCKED` verdict stops the unit until it is re-assessed or `Execute` is issued again (orchestration skill §6 step 3 and the governance skill's general re-run rule), would classify this as authorization present with a blocking prerequisite remaining.

**Procedural exceptions, retained:**

1. The boundary review required by v1.1.40 is not evidenced by any statement made before the code; the requested sentence was not given.
2. The Architect did not re-assess after `BLOCKED for implementation` before `bb9832c`. The later assessment of `bb9832c` (20:09 UTC on 4 December, which is 5 December local) was after implementation.
3. No new `Execute` was issued after the pause.
4. The session log shows no report of the five resolutions to the operator before the first write.
5. H7 registers one implementation commit; there are three (`bb9832c`, `b2809d5`, `a573c54`). The latter two also hold contract or status documents (common-governance item 5).
6. The `bb9832c` commit message does not mention the `BLOCKED` follow-up.

**Corrective work.** F-01: the operator's instruction of 20:04:15 UTC directed the fix and a separate commit; a fresh Architect assessed first (`APPROVED WITH CONDITIONS`), and the production change followed. F-02: the operator's instruction of 20:49:01 UTC authorized the amendment, implementation and tests, with the commit boundaries set in the same message and restated at 21:27:43; the Architect's `APPROVED WITH CONDITIONS` (20:51:10) preceded the production change (20:53:38).

**Unchanged.** No `Approve REM-P0.6.C-05` has been issued; the unit has no final human acceptance. No gate is approved, no other execution is authorized, and no source gap or blocker is closed.

**Record supplement (v1.1.45) — `REM-P0.6.C-05`.** Additive; the v1.1.41 to v1.1.44 records above are unchanged. It approves, authorizes and classifies nothing. Source: the AI assessment `C05_Human_Acceptance_Readiness_and_Findings_Disposition.md` (outside the repository, SHA-256 `28ad6575928c4ddef24ffe2699729097a032c66622962a0331116da5bc2c6967`), sections 5, 6 and 18.

**Further exceptions.** The six exceptions recorded in v1.1.44 are retained; they correspond to the assessment's E-01 to E-07 (E-05 and E-06 are v1.1.44 item 5). Added:

7. **E-09:** the AI verification report first appears at 15:16:58 UTC, after the `bb9832c` commit (H7 and the registered order of the execution procedure).
8. **E-10:** no `GOVERNANCE RECORD` annex was written in any of the three cycles (the unit's review requirement and common-governance item 2). The assessment reports finding none in the session text, evidence folders, review records or commit messages.
9. **E-08:** the `rolloutPct` precision defect (F-01) was present at `bb9832c`, so acceptance criterion (4) was not met by that commit; it was corrected in `b2809d5`.

The assessment also lists **E-11 as unconfirmed** (a third F-02 Reviewer pass after two delta rounds). It is not recorded here as an exception.

**Provenance of the two instructions** (from the session logs):

| UTC, 2026-12-04 | Text | Logged as | What this shows |
|---|---|---|---|
| 13:55:33 | `Execute REM-P0.6.C-05` | human origin, `suggestion_accepted` | The operator submitted a prompt the interface suggested; it was not logged as typed. The log does not show whether it was edited |
| 14:34:00 | The instruction containing "continue REM-P0.6.C-05" | human origin, `typed`, body inside a pasted block | The operator submitted it; the body was pasted. The log does not show who composed the pasted text |

The Architect follow-up verdict of 14:11 UTC remains `BLOCKED for implementation`. No `Execute` after 13:55:33 has been found, and this record does not establish that any later message was a fresh `Execute`.

**Disagreement (D-37; resolved by the operator's decision recorded at v1.1.55, see "D-37 decision record" below; the text that follows is the historical record).** An earlier AI review concluded `AUTHORIZED WITH DOCUMENTED PROCEDURAL EXCEPTIONS` (moderate confidence), and v1.1.44 records the implementing session's assessment to the same effect. The later assessment, which states that it changes that earlier audit, concludes `AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED` (moderate confidence): the 14:11 verdict made the unit blocked, which needed a fresh `Execute`; the 14:34 instruction was conditional and not a canonical command; the operator's confirmation shows intent and cannot create a command. It leaves one point of drafting intent open: whether the unit's stop condition was meant to cover a registered stop point. Only the operator can decide. The v1.1.43 confirmation is unchanged.

**Unchanged.** HUMAN APPROVAL PENDING. No `Approve REM-P0.6.C-05` exists. No execution is authorized, no gate approved, no source gap or blocker closed.

**Record supplement (v1.1.46) — `REM-P0.6.C-05`.** Additive; the v1.1.41 to v1.1.45 records above are unchanged. It approves, authorizes and classifies nothing. Times were re-read from the local session logs (`e9d8c80c…`, `857e1cee…`, outside the repository, unsigned) and git. Two AI assessments, both outside the repository, were used: `C05_Fresh_Independent_Technical_and_Governance_Review.md` (the earlier; SHA-256 `920493d0abe37008285855671a08b2a391fedc674a2153fab42db6b475b6cbfa`) and `C05_Human_Acceptance_Readiness_and_Findings_Disposition.md` (the later; SHA-256 `28ad6575928c4ddef24ffe2699729097a032c66622962a0331116da5bc2c6967`).

**E-09 chronology (UTC, 2026-12-04).**

| UTC | Event |
|---|---|
| 15:15:39 | Reviewer updated verdict `PASS` delivered to the session (reported by the session at 15:15:44) |
| 15:16:12 | Verifier verdict `CONFORMANT WITH DOCUMENTED GAPS` delivered (reported at 15:16:18) |
| 15:16:41 | Commit command; its message already states `Governance-AI-Verification: PASS WITH DOCUMENTED NON-BLOCKING GAP` |
| 15:16:42 | Git commit time of `bb9832c` |
| 15:16:58 | First appearance of the consolidated AI verification report |

The Reviewer and Verifier verdicts preceded the commit; the consolidated report followed it.

**Selected instructions** (all logged with human origin; local time is UTC+05:30; the two provenance rows of v1.1.45 stand):

| UTC | Local date and time | Instruction | Logged as |
|---|---|---|---|
| 12-04 13:55:33 | 12-04 19:25 | `Execute REM-P0.6.C-05` | suggestion accepted |
| 12-04 14:09:11 | 12-04 19:39 | C-05 decisions D1–D6 | typed, pasted block |
| 12-04 14:15:29 | 12-04 19:45 | Documentation amendment approved; boundaries accepted subject to refinements; implementation authorization reserved | typed, pasted block |
| 12-04 14:34:00 | 12-04 20:04 | Delivery instruction | typed, pasted block |
| 12-04 20:04:15 | 12-05 01:34 | Corrections | typed, pasted block |
| 12-04 20:49:01 | 12-05 02:19 | F-02 amendment | typed, pasted block |
| 12-04 21:27:43 | 12-05 02:57 | F-02 continuation | typed, pasted block |
| 12-05 06:28:20 | 12-05 11:58 | Authorization confirmation | typed, pasted block |

The logs do not show who composed pasted text. None of the later seven is recorded as an `Execute`. Where earlier records date the corrective instructions 2026-12-05, that is the local date.

**E-05.** The later assessment's E-05 also covers the titles of the corrective and amendment commits (`b2809d5`, `a573c54`) differing from the registered title. v1.1.44 item 5 does not state that part.

**E-10 search scope.** The later assessment reports finding no `GOVERNANCE RECORD` annex in session text up to line 2029 of log `857e1cee…`, the three evidence folders, the R1 review records and the commit messages. The three commits carry `Governance-*` trailers, which are not that annex. Sources outside that list were not examined, and nothing is claimed about them.

**The two AI assessments differ.** The earlier concludes `AUTHORIZED WITH DOCUMENTED PROCEDURAL EXCEPTIONS` and recommends acceptance with explicitly accepted limitations, conditionally, stating that the recommendation becomes do-not-accept if §18.17 required a new `Execute`. The later concludes `AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED` and recommends `DO NOT ACCEPT — GOVERNANCE PREREQUISITE UNRESOLVED`. Both are AI assessments, not human decisions.

**Decision relationship.** In Master Plan v0.5, D-37 is the C-05 authorization classification; D-38 to D-40 are recovery, findings and exceptions, and acceptance or rejection. *(Superseded in part by v1.1.55: D-37 is decided, see "D-37 decision record (v1.1.55)" below; D-38 to D-40 stay open. Superseded in part by v1.1.57 for D-39 only: D-39 is decided as a bounded historical disposition, see "D-39 decision record (v1.1.57)" below; D-38 and D-40 stay open.)*

**Unchanged.** The six v1.1.44 exceptions; E-08, E-09 and E-10; E-11 UNCONFIRMED; the 14:11 `BLOCKED for implementation` verdict; HUMAN APPROVAL PENDING. No `Approve REM-P0.6.C-05` exists.

**D-37 decision record (v1.1.55, 2026-12-18).** Additive; the records above are unchanged. D-37: the classification of the `REM-P0.6.C-05` historical authorization procedure is **"AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED"**. The operator's 2026-12-04 instruction gave authorization in substance and intent for the original C-05 work; the Architect verdict of 2026-12-04 14:11 UTC (`BLOCKED for implementation`) then stood; the available evidence does not establish that the later 14:34 UTC delivery instruction was a fresh canonical `Execute REM-P0.6.C-05` after that block. The procedure is therefore recorded as authorization present in substance with a blocking prerequisite unresolved: neither wholly unauthorized nor procedurally clean. The decided classification matches the wording of the later AI assessment above; the earlier assessment's classification ("authorized with documented procedural exceptions") was not the one decided. The operator's decision is the classification only, not the reasoning, confidence level or the open drafting-intent point recorded above. The authorization-in-substance confirmation of v1.1.43 is unchanged. This decision does not adopt or authorize any recovery amendment (the V2 amendment stays PROPOSED); does not waive any historical exception or finding; does not accept, approve or reject `REM-P0.6.C-05` (HUMAN APPROVAL PENDING; no `Approve` or `Reject` exists); approves no capability gate, source gap, ADR or other unit; and authorizes no implementation, extension of the CLI or package, test, provider call, credential use or spend. D-38, D-39 and D-40 remain OPEN. Source: the operator's reply "lets go ahead with your recommendations" in the ChatGPT conversation, relayed to this Claude Code session through the operator's execution prompt of 2026-12-18; no message ID, signature or typed Claude Code command exists and none is invented. The decision record is appended to `docs/EAIOC_Master_Plan_Human_Approval_Record.md` (§10).

**D-39 decision record (v1.1.57, 2026-12-20).** Additive; the records above, including the D-37 decision record, are unchanged. **Decision.** D-39 (Master Plan v0.5 §15.1, "C-05 technical findings and exceptions") is decided by the operator as a **bounded historical disposition**: it covers the historical findings and exception record of `REM-P0.6.C-05`, including evidence-based dispositions. It is **not** acceptance of remaining technical risks, **not** confirmation that any defect is fixed, **not** acceptance of the CLI or package, **not** a waiver, and **not** authorization to implement or extend C-05. Current-code verification remains necessary before D-40. **Source.** The operator replied "yes I approve" in the ChatGPT conversation to the proposed bounded D-39 disposition; the reply was relayed to this Claude Code session through the operator's execution prompt of 2026-12-20, and this session recorded it. No message ID, signature or typed Claude Code command exists and none is invented. **Evidence basis (not authority).** The readiness register `C05_Human_Acceptance_Readiness_and_Findings_Disposition.md` (outside the repository, `D:\GenAI\Practice\Tok_Agent_evidence_backup\REM-P0.6.C-05-INDEPENDENT-AUDIT\`, SHA-256 `28ad6575928c4ddef24ffe2699729097a032c66622962a0331116da5bc2c6967`, sections 3 and 12) and the AI analysis `C05_Post_Commit_Governance_Recovery_Analysis.md` (same folder, SHA-256 `fe65c5306e6eeafd4a1e905c608612836d4366cfc2dc601a4a9c0a4b1c291e28`) are AI-session documents, not independent external assurance; E-12 is not in the register (which lists E-01 to E-11); it appears only in the analysis (line 201) as a later candidate, so its recorded status rests on the operator-approved wording and the analysis, not on the register; the operator-facing packet prepared on 2026-12-20 is a non-authoritative scratchpad file kept outside the repository and is not a source of this record. The complete record of the decision, including all 18 finding IDs, is in `docs/EAIOC_Master_Plan_Human_Approval_Record.md` §11.

**Approved exception dispositions (D-39).** The counts below are exception IDs, not finding counts; no row is a waiver, a correction or a risk acceptance, and acknowledging a historical event does not make the unit compliant.

- **E-01:** INSUFFICIENT EVIDENCE; BREACH NOT ESTABLISHED. The governing boundary-review requirement is present, but the available record does not establish that no review occurred. No confirmed breach is stated.
- **E-02:** retained as supporting evidence for the D-37 procedural history; D-37 is neither duplicated nor re-decided. The recorded Architect `BLOCKED` event is kept distinct from any inference about a required reassessment. D-39 does not cure or waive the issue.
- **E-03:** linked to D-37; no separate re-decision. D-37 decided the historical authorization classification ("AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED"); E-03 is part of that factual history. D-37 is not reopened or overridden and is not claimed to have cured the prerequisite.
- **E-04:** recorded as an instruction-compliance concern, not a proven plan-rule breach. The cited requirement is an operator instruction; the evidence does not establish a plan-defined deadline.
- **E-05:** the historical three-commit deviation (`bb9832c`, `b2809d5`, `a573c54`) is acknowledged as operator-directed. The one-commit requirement (H7) is preserved. Acknowledgement records the historical event only; it is not a waiver or a precedent and does not make the unit compliant.
- **E-06:** the historical event of status and contract documents (including the execution plan and runbook) inside unit commits (`b2809d5`, `a573c54`) is acknowledged, with the source record's qualification: the plan records it as a departure from common-governance item 5 on the operator's instruction of 2026-12-05. No waiver is implied and the rule is not restated more strongly than that record.
- **E-07:** recorded as a commit-message accuracy and traceability note, **not** a confirmed exception. The omission (the `bb9832c` message shows only the Architect's `APPROVED WITH CONDITIONS` pre-flight) is visible in Git; no explicit governing requirement for this specific omission was found. It is not called a proven rule breach.
- **E-08:** the F-01 code correction is recorded in commit `b2809d5`, with AI-only verification and no human acceptance. Code changed: yes. AI review and recheck evidence: reported (Reviewer delta recheck, Verifier). Human acceptance: not recorded. It is not labelled "fixed" or closed.
- **E-09:** acknowledged as a historical verification-order exception. As recorded in this plan (v1.1.45), the main-session AI verification report first appears at 15:16:58 UTC, after the `bb9832c` commit. It is historical and cannot be cured retroactively. Linked to finding **P1-1**.
- **E-10:** retained as a governance-evidence gap and historical exception, with a search-scope qualification. The C-05 review/verification requirement calls for a `GOVERNANCE RECORD` annex. The checks establish its absence from the three commit messages; the broader absence claim is limited to the evidence locations actually searched (session text, the evidence folders and the review records named in the source record), and no exhaustive search is claimed. Linked to finding **P2-7**.
- **E-11:** KEPT UNCONFIRMED. The original Reviewer reports 2, 4 and 5 that underpin it were not located during the D-39 packet preparation. It is not acknowledged as a breach or exception without those reports and the severity or required-finding evidence. Linked to finding **P3-9**.
- **E-12:** KEPT AS CANDIDATE ONLY; not a confirmed exception, not waived, not closed. The three C-05 commit messages omit `Governance-Level` and `Governance-Classes` and do not use the `Governance-Agents` form. `eaioc-agent-orchestration` §9 contains a trailer convention, but the available evidence does not establish that it was mandatory for C-05 under the applicable plan hierarchy (the C-05 entry names a `GOVERNANCE RECORD` annex and no trailers), or that the omission carries an acceptance consequence. The requirement and provenance gap stays open.

**Technical findings preserved (all 18; counts P0 0, P1 2, P2 7, P3 9).** These are technical finding counts, not exception counts. The inventory and original descriptions are in the readiness register sections 3 and 12 (path and SHA-256 above) and are reproduced in the approval record §11; the register's disposition column holds AI recommendations, not operator decisions. Nothing is removed, downgraded, marked fixed, waived, closed or blanket-accepted. P1-1 remains a historical verification-order finding linked to E-09. P1-2 remains historical and linked to D-37 and E-01 to E-03; D-37 classified the authorization procedure and did not waive or close P1-2. **P2-1** (provider request ID), **P2-2** (unmeasured tokens logged as zero) and **P3-3** (default-max-tokens setting) are **UNVERIFIED at the current relevant HEAD**: commit `86447b5` (2026-12-18) changed production collaborators (`AnthropicMessagesExecutionPort`, `ExecutionUsage`, `MemberResolver`, `LedgerMember`) after the register's `a573c54` baseline, so they are described neither as still present nor as fixed pending a separately authorized targeted verification. P2-4 is only partly superseded by later documentation records and is not claimed closed. P2-7 remains linked to E-10. P3-9 remains linked to E-11 and unconfirmed. Every other finding keeps the register's recorded state and is unverified where the register did not re-check current code.

**What this record does not do.** It accepts no residual technical risk; waives no exception or finding; marks nothing fixed or closed; does not accept, approve or reject `REM-P0.6.C-05` (HUMAN APPROVAL PENDING; no `Approve` or `Reject` exists); does not decide D-38 (recovery procedure) or D-40 (acceptance or rejection), both OPEN; does not adopt, amend or authorize the V2 recovery amendment (PROPOSED, NOT APPROVED); approves no capability gate, source gap, ADR, milestone or other unit; and authorizes no implementation, extension, refactor, test, build, demonstration, provider call, credential use or spend. Open and unchanged: E-11's missing Reviewer reports, E-12's mandatory-rule gap, and current-code verification for P2-1, P2-2 and P3-3.

**`REM-P0.6.C-05` schedule baseline (H8; planning targets, not results).** 15 focused hours per week; availability against holidays and other workload is not verified.

| Milestone | Hours | Target date |
|---|---|---|
| M1 Decisions and registration | 4 | 2026-12-07 |
| M2 Implementation | 14 | 2026-12-14 |
| M3 Testing | 13 | 2026-12-18 |
| M4 Packaging and demonstration | 4 | 2026-12-22 |
| M5 Independent review and remediation | 6 | 2026-12-24 |
| Contingency | 6 | through 2026-12-31 |
| **Total** | **47** | |

Actual to date: registration recorded 2026-12-03 (target 2026-12-07). `Execute` was issued 2026-12-04; implemented and committed 2026-12-04; corrective cycle and blank-response amendment 2026-12-05; human approval pending. Actual hours were not measured. Approval waiting time is not in the hours.

**Unchanged by this registration:** `SOURCE-GAP-EXECPLAN-45` OPEN and blocking; criterion (2) NOT SATISFIED; R1 and N-5 unresolved; `EXE-P1.1.A` not approved; `EXE-P1.1.B` blocked and not authorized; `ADR-0005` `PROPOSED`; Requests A and B OPEN. No Claude API key, paid model API call or live provider call is authorized.

**`REM-P0.6.C-06` — Anthropic Reasoning-Usage Fidelity and Inclusive Output Accounting (Separately Authorized)** *(anchored to `P0.6.C` for numbering only; registered v1.1.51 on the operator's approval, 2026-12-16)*

**`REM-P0.6.C-06` — status as of v1.1.54: IMPLEMENTED and COMMITTED (not as a unit commit); AI VERIFICATION `PASS WITH DOCUMENTED NON-BLOCKING GAP` (retroactive); HUMAN-APPROVED 2026-12-18 (this unit only).** *(v1.1.53 text said "HUMAN ACCEPTANCE PENDING"; superseded by the approval record below.)* *(Historical text of v1.1.51/v1.1.52, retained: "REGISTERED / NOT EXECUTED. Registration is not execution authorization. Execution requires a separate explicit human instruction: `Execute REM-P0.6.C-06`." That instruction was given as session text before the implementation, so this wording is superseded; see "Update in v1.1.53" below.)*

**Approval record.** The operator's instructions of 2026-12-16 in the Claude Code session (session text, not a committed repository record) approve this identifier and title, this registration and the matching runbook synchronization, including the corrected paths of the three documents listed below. They authorize no implementation, execution, build, test, provider call, commit or push.

**Identifier and classification.** Separately Authorized (§18.20.J). The `REM-` identifier is approved for this unit only and creates no precedent. The anchor is not a finding that any earlier unit was defective, reopens nothing and closes no source gap. The unit is not counted among the 48 atomic units or the 54 gated checkpoints.

**Outcome.** Preserve Anthropic thinking-token detail as a subset of inclusive billed output usage, prevent double charging, and measure output cost only where the configured pricing semantics support it. Where a differing reasoning rate makes allocation unsupported, output cost and actual cost remain `NOT_MEASURED`, except when reasoning usage is explicitly zero, in which case the existing output-cost computation is preserved.

**Scope statement.** This is one provider-specific usage-normalization and cost-accounting fidelity increment. It is not completion of EAIOC usage accounting, cost intelligence, cache accounting, savings measurement, provider interoperability or the full EAIOC product.

**Adapter provenance.** This unit authorizes only the explicitly scoped changes described in this registration to the existing operator-directed Anthropic adapter. It does not retroactively approve the adapter's original introduction, does not regularize or approve that historical introduction, and does not approve `REM-P0.6.C-05`. `REM-P0.6.C-05` remains **HUMAN APPROVAL PENDING**.

**D-34 (§18.14.10).** This unit creates no `verified=true` entry, verified cost calculation, savings claim or cost comparison, and does not depend on D-34 item 7. D-34 is not waived, satisfied, amended, repealed or relaxed. Future verified cost calculations, comparisons and claims remain subject to D-34 as applicable.

**Deliverable**

1. `ExecutionUsage` gains a nested enum `ReasoningInclusion { INCLUDED_IN_OUTPUT, UNKNOWN }` and a fifth, non-null component `reasoningInclusion`. The existing four-argument constructor is preserved and yields `UNKNOWN`. This is a unit-local addition; `interfaces.md` §7.2 is not changed and no general public contract is broadened.
2. The Anthropic adapter declares `INCLUDED_IN_OUTPUT` and reads `usage.output_tokens_details.thinking_tokens`. Thinking tokens are a subset of inclusive billed `output_tokens`.

| Optional detail | Result |
|---|---|
| Absent or null | reasoning usage `null`, not zero; no warning |
| Explicit zero | preserved as zero |
| Non-negative integer not exceeding `output_tokens` | preserved |
| Negative, fractional, string, oversized, or details not an object | billed response kept; reasoning `null`; warning |
| Greater than `output_tokens` | detail dropped; warning; billed response and `INCLUDED_IN_OUTPUT` kept |

Invalid mandatory usage fields and invalid JSON keep their existing failure behaviour. *(v1.1.53, R-01 Option A, Product Owner 2026-12-18: the single exception is a duplicate key or an over-long numeric token inside the one uniquely located `usage.output_tokens_details` value, which is discarded and never decides the response; see "Update in v1.1.53".)*

3. At most one `WARN` per response for malformed optional reasoning detail, through the existing adapter logger, with `event_type=PROVIDER_USAGE_DETAIL_INVALID`. **That event type does not exist today**; this unit introduces it as a unit-local identifier following the existing logging conventions. Identifiers only: never prompts, content, response bodies or token values. No telemetry framework.
4. Actual `cost.output` in `MemberResolver`:

| Relation and reasoning usage | Rule |
|---|---|
| Reasoning usage explicitly `0` | existing behaviour preserved: `output_tokens × output rate`, even when a distinct reasoning rate is configured |
| `INCLUDED_IN_OUTPUT`, positive or unreported, reasoning rate absent or equal to the output rate | `output_tokens × output rate`, once |
| `INCLUDED_IN_OUTPUT`, positive or unreported, distinct reasoning rate | output cost and actual total cost `NOT_MEASURED` |
| `UNKNOWN` | existing resolver rule, unchanged |

Thinking tokens are never added to `output_tokens` and never charged separately when included in it. `PreExecutionCostEstimator` is not modified. *(v1.1.53, X-06: the `NOT_MEASURED` treatment where a distinct reasoning rate cannot be allocated, which also applies when the optional detail was dropped, is a conservative EAIOC accounting policy and inference, not a provider billing fact and not a separately approved pricing rule.)*

**Sources and limits.** Anthropic Messages API reference (`/docs/en/api/messages`, accessed 2026-12-15); "Steering thinking" (`/docs/en/build-with-claude/thinking-steering-and-cost`) and the release notes entry of May 27, 2026 (`/docs/en/release-notes/overview`), both accessed 2026-12-16. Effective date of the usage semantics: the release entry for the field; otherwise not stated. API-version compatibility (`2023-06-01`) is a documented derivation, not a live observation.

**Dependencies.** `REM-P0.5.C-01` and `REM-P0.1.B-04`, both executed and human-approved (§18.14.9). The adapter itself is the operator-directed code described above, not an approved unit.

**Files (expected scope of the later implementation).**

Production:
- `control_plane/src/main/java/com/eaioc/controlplane/providers/adapters/ExecutionUsage.java` (enum, fifth member, compatible constructor)
- `control_plane/src/main/java/com/eaioc/controlplane/providers/adapters/anthropic/AnthropicMessagesExecutionPort.java` (parsing, relation, warning, stale Javadoc)
- `control_plane/src/main/java/com/eaioc/controlplane/accounting/producer/MemberResolver.java` (the cost rule; no vendor name in this code)
- `control_plane/src/main/java/com/eaioc/controlplane/accounting/producer/LedgerMember.java` (`cost.output` note, only if needed)

Tests:
- `control_plane/src/test/java/com/eaioc/controlplane/providers/adapters/ExecutionTypesTest.java` (amend the four-member assertion to five; assert the new member type and constructor compatibility)
- `control_plane/src/test/java/com/eaioc/controlplane/providers/adapters/anthropic/AnthropicMessagesExecutionPortTest.java`
- `control_plane/src/test/java/com/eaioc/controlplane/accounting/producer/MemberResolverTest.java`
- `control_plane/src/test/java/com/eaioc/controlplane/accounting/producer/ExecutionEntryProducerTest.java`
- `control_plane/src/test/java/com/eaioc/controlplane/application/CliReportTest.java` (one not-measured-is-not-zero assertion, only if the test surface needs it)

Documents, updated by the implementation unit if still required:
- `control_plane/providers/adapters/ExecutionPortDesign.md`
- `control_plane/providers/adapters/RealProviderExecution.md`
- `control_plane/accounting/producer/FieldSourceMatrix.md`

**Scope guards.** `ExecutionPortScopeTest` stays effective: its allowlist is not broadened and no file is added under the provider adapter paths. `FieldSourceMatrixTest` stays effective and is amended only if an exact assertion genuinely requires it. No new production file without separate approval. A different path or an unavoidable scope change stops the unit for human approval.

**Explicit exclusions.** No cache or TTL accounting, estimator, pricing schema, ledger schema or field, API version, endpoint, request shape, beta header, streaming, persistence, OpenAI or Gemini change; no other provider authorized; no `pom.xml`, `interfaces.md`, `architecture.md`, `conventions.md` or ADR change; **no live provider or API call**. Existing in-memory, process-lifetime behaviour is preserved. Behaviour of non-Anthropic providers is unchanged.

**Acceptance criteria**

1. Backward compatibility: the four-argument constructor stays source-compatible and yields `UNKNOWN`; existing `UNKNOWN` callers keep current semantics.
2. Parsing: valid `thinking_tokens` preserved; absent or null stays null; explicit zero stays zero; malformed optional detail does not reject a valid billed response; a value over `output_tokens` drops only the detail and warns; mandatory-usage and invalid-JSON failures unchanged. "Oversized" means an integer outside the range accepted by the adapter's parser and the `ExecutionUsage` member type. The implementation pre-flight identifies and records that exact range (a pre-flight determination, not an open registration question), and tests cover its upper boundary and one out-of-range value. Independently of the range, any `thinking_tokens` greater than `output_tokens` is invalid optional detail. Invalid optional detail never rejects an otherwise valid billed response and is never converted to zero. *(v1.1.53 amendment, R-01 Option A: this includes, only when the strict parser first refuses the document, a duplicate key or an over-long numeric token inside the single uniquely located, wholly discarded `output_tokens_details` value; all other invalid JSON, duplicate or ambiguous `usage`/detail members, duplicates elsewhere, and invalid mandatory or cache fields still reject. The 4,194,304-character scanner limit is a local implementation guard, not a provider limit.)*
3. Inclusive accounting: the deliverable 4 table holds for every row, including explicit zero with a distinct reasoning rate; thinking tokens are never added or separately charged; pre-execution estimation is unchanged.
4. Diagnostics: at most one warning per response; the new event identifier follows current logging conventions; no prompt, content, response body or token value is logged.
5. Surfaces and scope: absent or invalid detail is never shown as zero in measurement or CLI surfaces, proven by tests; the exclusions hold; scope guards are amended only for exact approved changes.
6. Verification: targeted tests and full verification pass, with exact results recorded. Before implementation, the Architect pre-flight records the exact targeted-test and full-suite commands, working directory, environment and evidence-safe execution location.

**Preconditions (re-verified at pre-flight).** Capability Gates P0.1–P0.6 approved; the dependencies approved; no uncommitted change inside the file scope; Architect approval before implementation; a green baseline with its exact result line; no open Human Decision Request. The test strategy must protect gitignored E1 evidence: run the baseline and final verification in an isolated fresh copy of the working tree that excludes `control_plane/target/`, using a non-destructive command; do not run `mvn clean` in the original workspace. The strategy is revalidated at pre-flight.

**Review and verification.** Architect pre-flight, then Reviewer and Verifier at STEP level, with a GOVERNANCE RECORD annex and the §18.12.3 AI Verification report.

**Commit (human-approved exception for this unit only).** Changes remain local and uncommitted. No commit and no push are authorized. Any future commit requires a separate operator instruction. The verified state is recorded as the base commit plus a SHA-256 of each changed file. The general commit policy is unchanged. *(v1.1.53 disclosure: the implementation was committed within the general checkpoint commit `86447b5` on the operator's checkpoint instruction, not as a C-06 unit commit; it carries no C-06 trailer.)*

**Definition of Done and approval.** Acceptance criteria met; AI Verification `PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`; human approval through `Approve REM-P0.6.C-06`, which approves this unit only.

**Blocking rule.** `AI VERIFICATION: BLOCKED` if a file or guard outside the scope above must change, if a contract, pricing or ledger-schema change is needed, or if a live call would be required.

**Unchanged by this registration:** no unit is execution-authorized; no capability gate is reopened, approved or closed; no source gap is closed, reclassified or registered; `ADR-0005` stays `PROPOSED`; D-34 and D-37 are as before.

**Registration correction (v1.1.52).** Authorized by the operator on 2026-12-16 (session text, not a committed repository record) after a read-only review of v1.1.51 by the authoring session. It removes one sentence about the remediation mechanism, which was part of neither the operator's instructions nor the reviewed proposal, and clarifies acceptance criteria 2 and 6. It also records the operator's decision that this unit may proceed independently of human approval of `REM-P0.6.C-05` and of D-37 to D-40, subject to the governing text and this unit's scope: C-05 is not a dependency and stays HUMAN APPROVAL PENDING, D-37 to D-40 stay open, no CLI production code is in scope, and `CliReportTest.java` stays conditional. The technical scope is unchanged and no implementation is authorized.

**Update in v1.1.53 (2026-12-18; retroactive verification and governance reconciliation; documentation recording only).** This update records the repository's actual state and the Product Owner's decisions. It is not a new execution of the unit, authorizes no Java or test change, and does not rewrite the v1.1.51/v1.1.52 text above.

*State, kept separate.*
- **Authorization history.** `Execute REM-P0.6.C-06` was given as session text (session `6e37734e`, line 1442, 2026-12-16T17:55Z); the bounded parser-fallback implementation was authorized in the same session (line 2575, 2026-12-17T12:25Z), with a scope clarification in session `aa063c09` (line 89, 2026-12-17T12:36Z). These are transcript references, not a contemporaneous repository governance record.
- **Implementation present.** Yes, first in `86447b56a0e0f06ab58920461ef787d0b85d1601` (parent `a573c542`; nine `control_plane/src` files, +854/-33), a general checkpoint commit, and in `main` at `9b69f95`. The commit exception above said no commit was authorized without a separate operator instruction; the checkpoint was made on the operator's checkpoint instruction.
- **Retroactive verification.** Authorized by the Product Owner on 2026-12-18 ("I accept R-01 Option A and approve the recommended C-06 finding classifications and governance reconciliation package", recorded as an operator approval in the Claude Code session; no stable message ID exists). It does not re-run the unit.
- **Fresh test evidence (AC6).** `mvn -o -B clean verify`, working directory `control_plane` of a detached worktree at `9b69f95`, Java 25.0.1, Maven 3.9.9, offline, 2026-12-18T19:23:52 to 19:31:33 +05:30, exit 0, no provider call. Surefire XML: 78 suites, 846 tests, 0 failures, 0 errors, 3 skipped (attributed in the earlier manifest to `ScriptedPortContractTest`, not re-derived per method); packaged `PackagedCliIT` 17 tests, 0 failures/errors. The 834 baseline, 42 targeted, 381 regression, performance and mutation figures are recovered or reported, not reproduced. Accepted by the Product Owner as the current AC6 evidence; the original 2026-12-17 pre-flight command/environment record is missing.
- **Reviews.** Architect (post-fallback, read-only, 2026-12-18) `APPROVED WITH CONDITIONS` (record the R-01 decision; update the condition-7 disclosure: both done); Reviewer `PASS WITH REQUIRED FOLLOW-UP`; Verifier `CONFORMANT WITH DOCUMENTED GAPS`. The Reviewer and Verifier files are transcript-derived copies of agent hand-backs on the then-uncommitted tree at `a573c54`, tied to the committed content by line-ending-normalized comparison (X-11); the pre-fallback reports and the fallback design report exist only as session text.
- **Governance record.** The original `RECORD.md` was not located. A clearly labelled reconstructed record and a SHA-256 manifest are at `docs/evidence/REM-P0.6.C-06/RECONSTRUCTED-GOVERNANCE-RECORD.md` and `docs/evidence/REM-P0.6.C-06/MANIFEST-sha256.txt`; raw evidence stays outside Git.
- **Human acceptance.** *(v1.1.53: PENDING.)* Superseded in v1.1.54: see "Human approval record (v1.1.54)" below.

*R-01 — Option A (Product Owner, 2026-12-18).* The strict parser (duplicate-key detection on) runs first. Only if it refuses the document may a bounded locator find exactly one direct `output_tokens_details` member of exactly one root `usage` object; only that value's exact range is replaced by `null`; duplicate keys and over-long numeric tokens are tolerated only inside that value; the complete sanitized body is re-parsed by the unchanged strict mapper and all mandatory/cache validation runs again (one attempt). Rejected as before: duplicate root `usage`, duplicate direct detail member, duplicates outside the value, malformed/incomplete/trailing JSON (including broken text inside the value), invalid mandatory or cache fields, ambiguous candidates. Dropped reasoning is null/`UNKNOWN`, never zero; output is never double-charged; one content-free warning. The earlier Architect pre-flight condition 7 (as quoted by the Verifier) expected these cases to stay rejections; the Product Owner accepts the differing implemented behavior. The exception is not generalized.

*Finding dispositions (Product Owner, 2026-12-18).* R-02 non-blocking (direct `exactRange` negative tests absent; future hardening). R-03 non-blocking (only `mut.log` retained, mutation logs 2-6 not located; no six-log claim). R-04 informational (heap figures are a proxy). R-05 informational (four-run characterization; round 1 noisy; no SLO). R-06 informational (fallback use is not reported). R-07 informational (ordinary-path speedup is from removing two reparses). R-08 non-blocking (readability corrected). X-01 documentation corrected in `RealProviderExecution.md`. X-02 unexplained historical timeout (~15.2 s vs a 12 s await on 2026-12-16; no root cause; passed in all four post-fallback runs and in the fresh run). X-03 future hardening (depth-498 boundary, at-most-once attempt). X-04 clarified (4,194,304 is a local scanner guard aligned to the JDK 4 MiB cap, not a provider limit). X-05 informational (warning argument evaluated before result construction). X-06 documented accounting policy/inference. X-07 future hardening (no test asserts `PreExecutionCostEstimator` non-modification). X-08 provenance recorded above. X-09 reconstructed record created. X-10 provenance limitation preserved. X-11 mitigated by content tie-out. X-12 accepted with the historical limitation. No other classification was added and no new gap ID was registered.

*AI VERIFICATION REPORT (§18.12.3; retroactive; 2026-12-18).*
Execution Unit: `REM-P0.6.C-06`. Capability: P0.6 anchor (Separately Authorized). Sub-phase: not applicable (post-Gate remediation).
1. Scope Verification: three adapter/test/doc files plus `ExecutionUsage`, `MemberResolver`, `LedgerMember` and four test files, all inside the registered list; no new production file, `pom.xml` unchanged.
2. Source Verification: plan §18.14.9, `interfaces.md` §7.2 (unchanged; unit-local addition), source and tests read at `9b69f95`.
3. Requirement Verification: acceptance criteria 1-5 met by source and tests (Verifier matrix: 18 rows implemented and tested); criterion 2's parsing boundary and the R-01 exception recorded above.
4. Architecture Verification: provider neutrality holds (vendor name confined to the adapter package); fail-closed holds; strict mapper is the sole acceptor; Architect `APPROVED WITH CONDITIONS`, conditions met.
5. Test Verification: fresh full run 846/0/0/3 and 17/17 on the committed tree (above); targeted class ran inside the full suite.
6. Negative/Failure-Path Verification: negative tests exist for dropped/invalid detail, fallback ambiguity, duplicates outside the target and never-zero surfaces; gaps R-02, R-03, X-03, X-07 are accepted non-blocking.
7. Git Verification: code in `86447b5` (general checkpoint, no unit trailer); `main` = `origin/main` at `9b69f95` before this record; this documentation change is committed separately.
8. Dependency/Precondition Verification: dependencies `REM-P0.5.C-01` and `REM-P0.1.B-04` approved; Gates P0.1-P0.6 approved; the isolated-copy precondition is met by the fresh worktree run; the original pre-flight record is missing (X-12, accepted).
9. Source-Gap Verification: no source gap closed, reclassified or registered; the accepted findings above are documented non-blocking.
10. Execution-Assistance Verification: Architect, Reviewer and Verifier were used (read-only, evidence only); none authorized progression or approved anything.

`AI VERIFICATION: PASS WITH DOCUMENTED NON-BLOCKING GAP`

Blocking Issues: none. Documented non-blocking gaps: the findings above and the missing artifacts listed in the reconstructed record.

### AI VERIFIED — AWAITING HUMAN APPROVAL
This verdict is not human approval. `Approve REM-P0.6.C-06` had not been given at v1.1.53. No capability gate, `REM-P0.6.C-05`, ADR or other unit is approved by this update.

**Human approval record (v1.1.54, 2026-12-18).** The operator issued the command `Approve REM-P0.6.C-06` in the Claude Code session, after the v1.1.53 AI verification and the evidence it cites (approval evidence class: operator command this session; the session has no stable message ID and none is invented). It approves `REM-P0.6.C-06` only, with its documented non-blocking gaps (R-02..R-08, X-01..X-12; backlog R-02, R-03, X-03, X-07; X-02 unexplained). It does not approve or reopen any capability gate, does not approve `REM-P0.6.C-05` (HUMAN APPROVAL PENDING) or the adapter's original introduction, does not ratify `ADR-0005`, closes no source gap, and does not waive D-34. It authorizes no commit, no push and no next unit.

*(2026-12-08: historical as a position summary only; the limitations, open items and qualifications below stay in force unless a later record supersedes them. See "Position at v1.1.47", §18.18.)*

**Status after v1.1.26.**
- *Human-approved decisions (2026-11-06, EAIOC-DELIVERY-04):* Q1–Q13 and approved interpretations A and B, unchanged.
- *`REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01`, `REM-P0.1.B-04`:* **EXECUTED, AI-VERIFIED and HUMAN-APPROVED** (v1.1.22–v1.1.25), unchanged; their limitations stand.
- *`REM-P0.6.C-01`:* **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-27)** — `158609a` (parent `ab32603`), 13 files; 567/567 full workspace, last run before the commit on identical files; Architect `APPROVED WITH CONDITIONS`, Reviewer `PASS WITH REQUIRED FOLLOW-UP` (fixed; the final two test-only LOW fixes not independently re-reviewed), Verifier `CONFORMANT WITH DOCUMENTED GAPS`; unit verdict `PASS WITH DOCUMENTED NON-BLOCKING GAP`. The composition root exists and is proved against a deterministic test adapter only; there is no real provider. `SOURCE-GAP-EXECPLAN-40` is **not** closed. Residuals: non-atomic duplicate admission; a failed first execution consumes its request id; no durable audit sink; interim prompt flattening; production requests are BLOCKed or refused until a provider adapter, a framing-allowance value and (for hard constraints) Request B exist; no reconciliation-skipped test; self-recorded journey-hash evidence; no standalone design record.
- *`REM-P0.6.C-02`:* **(v1.1.27 update, supersedes the v1.1.26 wording that follows, retained as history)** EXECUTED, independently reviewed (PASS WITH DOCUMENTED GAPS) and HUMAN-APPROVED as a bounded measurement unit on 2026-11-28 through the operator's bounded authorization (not a literal `Approve` command); see the §18.14.9 row. *v1.1.26 wording:* REGISTERED / NOT EXECUTED; measurement-only, local, deterministic, non-network, non-provider; not execution-authorized; needs a separate explicit `Execute REM-P0.6.C-02`; H-R1 accepted provisionally for this registration only.
- Capability Gates P0.1–P0.6: approved, not reopened; **no gate is approved by this version**. `REM-P0.2.B-03`: registered, not executed, unchanged. `SOURCE-GAP-EXECPLAN-11`, `-12`, `-15`, `-40`, `-45`, `-46`, `-52`: OPEN. Requests A and B: OPEN. `EXE-P1.1.A`: unapproved. `EXE-P1.1.B`: blocked. `ADR-0005`: PROPOSED.

*(The "Status after v1.1.25" bullets below state the position at v1.1.25 and are retained as history; "Status after v1.1.26" above supersedes them for `REM-P0.6.C-01` and adds `REM-P0.6.C-02`.)*

**Status after v1.1.25.**
- *Human-approved decisions (2026-11-06, EAIOC-DELIVERY-04):* Q1–Q13 and approved interpretations A and B, unchanged.
- *`REM-P0.4.B-01`:* **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-14)** (v1.1.22), unchanged; Requests A and B remain OPEN; the cache-write limitation and four LOW Architect documentation observations stand.
- *`REM-P0.1.B-03`:* **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-16); INTEGRATED: NO** (v1.1.23), unchanged; its Definition of Done (5) limitations and the undecided Q9 items stand.
- *`REM-P0.5.C-01`:* **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-18); INTEGRATED: NO** (v1.1.24), unchanged; `ADR-0005` stays `PROPOSED`; its limitations stand.
- *`REM-P0.1.B-04`:* **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-19); INTEGRATED: NO** — `ac194a8` (parent `ec507e7`); tests 536/536 full workspace (11 are user-owned untracked `journey/*` tests) and 525/525 committed tree; Architect `APPROVED WITH CONDITIONS`, Reviewer `PASS` after one delta round, Verifier `CONFORMANT WITH DOCUMENTED GAPS` (did not run Maven); approval evidence: the operator's explicit `Approve REM-P0.1.B-04`. No source gap is closed; Requests A and B remain OPEN; `ADR-0005` stays `PROPOSED`.
- *Registered unit still `REGISTERED / NOT EXECUTED`:* **`REM-P0.6.C-01`** — the last registered post-Gate unit. It is not executed, not AI-verified, not human-approved and **not execution-authorized**.
- `REM-P0.6.C-01`: its "Dependencies" cell (`REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01` and `REM-P0.1.B-04` executed, AI-verified and approved) is now fully met. It is a **candidate for pre-flight only**: it may become eligible for its explicit `Execute` once the common preconditions of §18.14.9 (including a green full-workspace `mvn clean test` baseline recorded at the unit's start, and no uncommitted change inside the unit's file scope) are independently re-verified at its pre-flight, and it runs only on the human's own `Execute REM-P0.6.C-01`. That is advice, not an `Execute`.
- *Carried into the `REM-P0.6.C-01` pre-flight, undecided:* Requests A and B (open, unregistered); the cache-write limitation; the four LOW Architect documentation observations; the `REM-P0.1.B-03` items (use `ExecutionLedgerWriter` exclusively, record every provider attempt including a rejected duplicate, the Q9 reject-versus-same-result tension and the failed-first-execution consequence); the `REM-P0.5.C-01` items (a `null` usage value maps to `NOT_MEASURED`, never zero; a non-null `cacheWriteTokens` is data only; an adapter that cannot report input/output tokens must fail; the flattening of the Prompt Assembler regions into `promptContent` and the `ControlPlaneError` mapping belong to `REM-P0.6.C-01`); and the `REM-P0.1.B-04` items (use the producer exclusively; supply `LocalMeasurements` and `PricingResolution`; the attribution-placeholder edge; the stricter `verified` rule; split provenance; inferred retained mappings; no logging).
- Capability Gates P0.1–P0.6: approved, not reopened. `REM-P0.2.B-03`: registered, not executed, unchanged. `SOURCE-GAP-EXECPLAN-11`, `-12`, `-15`, `-40`, `-45`, `-46`, `-52`: OPEN. `EXE-P1.1.A`: unapproved. `EXE-P1.1.B`: blocked. `ADR-0005`: PROPOSED.

*(The "Status after v1.1.24" bullets below state the position at v1.1.24 and are retained as history; "Status after v1.1.25" above supersedes them for `REM-P0.1.B-04` and for the eligibility notes of `REM-P0.6.C-01`.)*

**Status after v1.1.24.**
- *Human-approved decisions (2026-11-06, EAIOC-DELIVERY-04):* Q1–Q13 and approved interpretations A and B, unchanged.
- *`REM-P0.4.B-01`:* **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-14)** (v1.1.22), unchanged; Requests A and B remain OPEN; the cache-write limitation and four LOW Architect documentation observations stand.
- *`REM-P0.1.B-03`:* **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-16); INTEGRATED: NO** (v1.1.23), unchanged; its Definition of Done (5) limitations and the undecided Q9 items stand.
- *`REM-P0.5.C-01`:* **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-18); INTEGRATED: NO** — `f1b413e` (parent `4885b78`); tests 471/471 full workspace (11 are user-owned untracked `journey/*` tests) and 460/460 committed tree; Architect `APPROVED WITH CONDITIONS`, Reviewer `PASS` after one delta round, Verifier `CONFORMANT WITH DOCUMENTED GAPS`; approval evidence: the operator's explicit `Approve REM-P0.5.C-01`. `ADR-0005` stays `PROPOSED`; no source gap is closed; Requests A and B remain OPEN.
- *Registered units still `REGISTERED / NOT EXECUTED`:* `REM-P0.1.B-04` and `REM-P0.6.C-01`. Neither is executed, AI-verified or human-approved, and neither is execution-authorized.
- `REM-P0.1.B-04`: its "Dependencies" cell (`REM-P0.4.B-01`, `REM-P0.1.B-03` and `REM-P0.5.C-01` executed, AI-verified and approved) is now fully met. It is a **candidate for pre-flight only**: it may become eligible for its explicit `Execute` once the common preconditions of §18.14.9 (including a green full-workspace `mvn clean test` baseline recorded at the unit's start, and no uncommitted change inside the unit's file scope) are re-verified at its pre-flight, and it runs only on the human's own `Execute REM-P0.1.B-04`. That is advice, not an `Execute`.
- `REM-P0.6.C-01`: not eligible until `REM-P0.1.B-04` is executed, AI-verified and human-approved (its `REM-P0.4.B-01`, `REM-P0.1.B-03` and `REM-P0.5.C-01` legs are met).
- *Carried into the `REM-P0.1.B-04` and `REM-P0.6.C-01` pre-flights:* Requests A and B (open, unregistered); the cache-write limitation; the four LOW Architect documentation observations; the `REM-P0.1.B-03` items (use `ExecutionLedgerWriter` exclusively, record every provider attempt including a rejected duplicate, the undecided Q9 reject-versus-same-result tension and the failed-first-execution consequence); and the `REM-P0.5.C-01` items (a `null` usage value maps to `NOT_MEASURED`, never zero; a non-null `cacheWriteTokens` is data only; an adapter that cannot report input/output tokens must fail; the flattening of the Prompt Assembler regions into `promptContent` and the `ControlPlaneError` mapping belong to `REM-P0.6.C-01`).
- Capability Gates P0.1–P0.6: approved, not reopened. `REM-P0.2.B-03`: registered, not executed, unchanged. `SOURCE-GAP-EXECPLAN-12`, `-15`, `-40`, `-45`, `-46`, `-52`: OPEN. `EXE-P1.1.A`: unapproved. `EXE-P1.1.B`: blocked. `ADR-0005`: PROPOSED.

*(The "Status after v1.1.23" bullets below state the position at v1.1.23 and are retained as history; "Status after v1.1.24" above supersedes them for `REM-P0.5.C-01` and for the eligibility notes of the other two units.)*

**Status after v1.1.23.**
- *Human-approved decisions (2026-11-06, EAIOC-DELIVERY-04):* Q1–Q13 and approved interpretations A and B, unchanged.
- *`REM-P0.4.B-01`:* **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-14)** (v1.1.22), unchanged; Requests A and B remain OPEN; the cache-write limitation and four LOW Architect documentation observations stand.
- *`REM-P0.1.B-03`:* **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-16); INTEGRATED: NO** — `7393cb0` (parent `464977b`); tests 422/422 full workspace (11 are user-owned untracked `journey/*` tests) and 411/411 committed tree; post-commit verification `CONFORMANT WITH DOCUMENTED GAPS`; approval evidence: the operator's explicit `Approve REM-P0.1.B-03`. No source gap is closed; Requests A and B remain OPEN.
- *Registered units still `REGISTERED / NOT EXECUTED`:* `REM-P0.5.C-01`, `REM-P0.1.B-04` and `REM-P0.6.C-01`. None is executed, AI-verified or human-approved, and none is execution-authorized.
- `REM-P0.5.C-01`: no registered prerequisite among the five units (its "Dependencies" cell reads "None among the five"); it is the only registered unit with no unmet registered dependency and is the **next candidate only**: it may become eligible for its explicit `Execute` once the common preconditions (including a green `mvn clean test` baseline recorded at the unit's start, and no uncommitted change inside the unit's file scope) are re-verified at its pre-flight, and runs only on the human's own `Execute REM-P0.5.C-01`. That is advice, not an `Execute`.
- `REM-P0.1.B-04`: its `REM-P0.4.B-01` and `REM-P0.1.B-03` prerequisites are now met (executed, AI-verified, human-approved); it remains not eligible until `REM-P0.5.C-01` is executed, AI-verified and human-approved.
- `REM-P0.6.C-01`: not eligible until `REM-P0.5.C-01` and `REM-P0.1.B-04` are executed, AI-verified and human-approved (its `REM-P0.4.B-01` and `REM-P0.1.B-03` legs are met).
- *Carried into the `REM-P0.5.C-01` and `REM-P0.6.C-01` pre-flights:* Requests A and B (open, unregistered); the cache-write limitation; the four LOW Architect documentation observations; and, for `REM-P0.6.C-01` specifically, the `REM-P0.1.B-03` items: use `ExecutionLedgerWriter` exclusively, record every provider attempt including a rejected duplicate, and the undecided Q9 reject-versus-same-result tension and failed-first-execution consequence (see the v1.1.23 Correction History entry).
- Capability Gates P0.1–P0.6: approved, not reopened. `REM-P0.2.B-03`: registered, not executed, unchanged. `SOURCE-GAP-EXECPLAN-12`, `-15`, `-40`, `-45`, `-46`, `-52`: OPEN. `EXE-P1.1.A`: unapproved. `EXE-P1.1.B`: blocked. `ADR-0005`: PROPOSED.

*(The "Status after v1.1.22" bullets below state the position at v1.1.22 and are retained as history; "Status after v1.1.23" above supersedes them for `REM-P0.1.B-03` and for the eligibility notes of the other three units.)*

**Status after v1.1.22.**
- *Human-approved decisions (2026-11-06, EAIOC-DELIVERY-04):* Q1–Q13 and approved interpretations A and B, unchanged.
- *`REM-P0.4.B-01`:* **EXECUTED, AI-VERIFIED and HUMAN-APPROVED (2026-11-14)** — `2abf4af` and the human-authorized corrective follow-up `db79362`; approval evidence: the operator's explicit `Approve REM-P0.4.B-01`. Requests A and B remain OPEN; no source gap is closed; the unit is not integrated.
- *Registered units still `REGISTERED / NOT EXECUTED`:* `REM-P0.1.B-03`, `REM-P0.5.C-01`, `REM-P0.1.B-04` and `REM-P0.6.C-01`. None is executed, AI-verified or human-approved, and none is execution-authorized.
- `REM-P0.1.B-03`, `REM-P0.5.C-01`: no registered prerequisite among the five units; each may become eligible for its explicit `Execute` once the common preconditions (including a green `mvn clean test` baseline recorded at the unit's start, and no uncommitted change inside the unit's file scope) are re-verified at its pre-flight, and runs only on the human's own `Execute`. The plan's recommended order makes `REM-P0.1.B-03` the next candidate; that is advice, not an `Execute`.
- `REM-P0.1.B-04`: its `REM-P0.4.B-01` prerequisite is now met (executed, AI-verified, human-approved); it remains not eligible until `REM-P0.1.B-03` and `REM-P0.5.C-01` are executed, AI-verified and human-approved.
- `REM-P0.6.C-01`: not eligible until `REM-P0.1.B-04` and the units before it (`REM-P0.1.B-03`, `REM-P0.5.C-01`) are executed, AI-verified and human-approved.
- *Carried into the `REM-P0.5.C-01` and `REM-P0.6.C-01` pre-flights:* Requests A and B (open, unregistered); the cache-write limitation; the four LOW Architect documentation observations (see the v1.1.22 Correction History entry).
- Capability Gates P0.1–P0.6: approved, not reopened. `REM-P0.2.B-03`: registered, not executed, unchanged. `SOURCE-GAP-EXECPLAN-12`, `-15`, `-40`, `-45`, `-52`: OPEN. `EXE-P1.1.A`: unapproved. `EXE-P1.1.B`: blocked. `ADR-0005`: PROPOSED.

*(The "Status after v1.1.21" bullets below state the position at v1.1.21 and are retained as history; "Status after v1.1.22" above supersedes them for `REM-P0.4.B-01` and for the eligibility notes of the other four units.)*

**Status after v1.1.21.**
- *Human-approved decisions (2026-11-06, EAIOC-DELIVERY-04):* Q1–Q13 and approved interpretations A and B, recorded above. An approved decision is not an implementation.
- *Registered units:* `REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01`, `REM-P0.1.B-04` and `REM-P0.6.C-01` are **REGISTERED / NOT EXECUTED**. None is executed, AI-verified or human-approved as an implementation, and none is execution-authorized.
- `REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01`: no registered prerequisite among the five units; each may become eligible for its explicit `Execute` once the common preconditions are re-verified at its pre-flight (including that v1.1.21 is committed), and runs only on the human's own `Execute`. The recommended first unit is `REM-P0.4.B-01`; that is advice, not an `Execute`.
- `REM-P0.1.B-04`: not eligible until `REM-P0.4.B-01`, `REM-P0.1.B-03` and `REM-P0.5.C-01` are executed, AI-verified and human-approved.
- `REM-P0.6.C-01`: not eligible until `REM-P0.1.B-04` and the three units before it are executed, AI-verified and human-approved.
- Capability Gates P0.1–P0.6: approved, not reopened. `REM-P0.2.B-03`: registered, not executed, unchanged. `SOURCE-GAP-EXECPLAN-12`, `-15`, `-40`, `-45`, `-52`: OPEN. `EXE-P1.1.A`: unapproved. `EXE-P1.1.B`: blocked. `ADR-0005`: PROPOSED.

*(The v1.1.20 status bullets below are the v1.1.20 proposal position, retained as history; "Status after v1.1.21" above supersedes them.)*

**Status after v1.1.20 (PROPOSED; not in force until the amendment is explicitly approved and committed). SUPERSEDED by "Status after v1.1.21" above; retained as history.**
- *Parent committed version (v1.1.19):* registers none of the five units; they do not exist as plan units there. Q1–Q13 do not exist in that version.
- *Proposed state if the amendment is approved and committed:* the five units become **REGISTERED / NOT EXECUTED** (the §18.14.8 wording). Committing v1.1.20 records the proposals only and is not itself the approval of any Q decision. A Q decision is recorded as approved only by plan text that replaces its PENDING status with the human's recorded decision and its date, made either in the approved amendment itself or in a later human-directed correction; until then every unit that realizes it fails common precondition (1) below. Any decision the human does not approve invalidates the units that realize it until the plan is corrected.
- `REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01`: would be eligible only once the common preconditions hold, including approval of the Q decisions they realize, and would run only on the human's explicit `Execute`.
- `REM-P0.1.B-04`: not eligible until `REM-P0.4.B-01`, `REM-P0.1.B-03` and `REM-P0.5.C-01` are executed, AI-verified and human-approved.
- `REM-P0.6.C-01`: not eligible until `REM-P0.1.B-04` and the three units before it are executed, AI-verified and human-approved.
- Capability Gates P0.1–P0.6: approved, not reopened. `REM-P0.2.B-03`: registered, not executed, unchanged.
- No unit is executed, verified or approved by this proposal, and no Q decision is approved by it.

#### 18.14.10 Programme decision record — D-34 (official-source verification), Option A, and the MV-01/MV-02 milestone interpretation (v1.1.48, 2026-12-09)

**Status.** Documentation recording only. It is a programme-level decision record, placed with the other decision-promotion records of §18.14 and not in §19.1, which holds the P1 human-decision package. This record authorizes no unit, no capability gate, no milestone entry, no live provider call, no interface or schema change, no Java change, no commit and no push.

**Source of the decision.** The instruction headed "E3 — D-34 Operationalization and E1-001a Provider Matrix Remediation", given in the Claude Code session on 2026-12-09 (session text, not a repository file), states that the Product Owner explicitly approved "D-34 — Official-source verification (NOV-H6): Option A", limited to the decision and boundaries below. This record relies on the instruction's own statement; the session logs do not by themselves show who composed pasted text.

**Where D-34 comes from.** D-34 is a carried decision of Master Plan v0.5 (§15.1, "Official-source verification (NOV-H6)", registered as blocking MS-03; §6.6 and verification actions MV-01 to MV-06). Master Plan v0.5 is adopted only as recorded in its approval record (MPD-01, MPD-02, MPD-10 and MPD-13). This record does not change that and does not edit the Master Plan file.

**Approved D-34 policy (Option A).**

1. Official provider pricing pages, API documentation and usage-field definitions are the primary sources.
2. For material provider facts, record the source title, URL and access date.
3. Record the source's effective date when stated; `Not stated` when the source gives none. No date or pricing version is invented.
4. Verification status and freshness status are kept separate.
5. The maximum age of provider pricing facts is **30 calendar days**, counted from the access date. A fact accessed on 2026-12-09 is within the window through 2027-01-08 inclusive and stale from 2027-01-09; a fact accessed on 2026-09-17 was within the window through 2026-10-17 and has been stale since 2026-10-18.
6. Provider pricing facts are refreshed when a provider announces a pricing or model change, when a milestone entry depends on them, or when the 30-day limit is reached.
7. A second independent read is required before a provider fact is used in a verified cost calculation, economic comparison or product claim.
8. Multipliers are recorded separately from absolute prices; the base-price source is identified whenever a multiplier is used; a dollar value computed from a multiplier is marked derived and is not presented as a provider-published price.
9. Unknown values are `Not stated`, `Unknown`, `Unverified` or an existing unambiguous equivalent. Zero is never substituted for missing information.
10. The existing provider-matrix structure is retained where practical, and verification and freshness are made independently understandable.

**Boundaries of the approval.**

- Master Plan §6.7 is **not** adopted wholesale. Its wider evidence-retention and approval provisions remain proposals, except the specific D-34 controls above.
- `MPD-14` is not approved generally. The 30-day rule applies to provider pricing facts under D-34 only.
- `D-35` is not closed and no evidence-retention policy is established.
- Master Plan v0.5 and its historical partial-approval position are unchanged. No other open Master Plan decision is approved.
- No capability gate and no milestone entry is approved.
- `E1-001b`, any interface-schema change, Java implementation and any product execution are not authorized.

**Milestone interpretation (approved).** Before MS-02 entry (Master Plan v0.5 milestone label), the required `MV-01` token-inclusion verification and the `MV-02` pricing verification must be completed **and evidenced**. MS-03 retains the explicit D-34 dependency. This resolves the timing tension between v0.5 §15.1 (D-34 registered as blocking MS-03) and the MS-02 entry conditions (MV-01 token inclusion, MV-02, MV-03 and the §6.7 pricing records) as the Product Owner's interpretation; v0.5 itself is not edited. v0.5's other MS-02 entry conditions (MV-03, the pricing records of §6.7 and the MPD-11 and MPD-13 items) remain as written and are not interpreted here; in particular the §6.7 pricing-records condition stays unresolved because §6.7 is not adopted.

**State after this record.**

| Item | State |
|---|---|
| D-34 | APPROVED, Option A, only as scoped above. The v0.5 register row is not edited; this record is the evidence |
| `MV-01`, `MV-02` | **NOT COMPLETE.** Reading the OpenAI and Anthropic caching documentation (E2, E3) does not satisfy their full scope: `MV-01` also covers compaction and tool-result-clearing behaviour, `MV-02` the full price set including batch rates, each independently evidenced. Completion needs its own evidence |
| MS-02, MS-03 and every other milestone | Not entered, not approved, not marked complete |
| `E1-001a` | Applied as a bounded documentation correction of `docs/provider-matrix.md` under this record |
| `E1-001b` and interface schema | Not authorized and not registered; `docs/interfaces.md` unchanged. `E1-001`, `E1-001a`, `E1-001b`, `E2` and `E3` are session work-package labels used in the assessments and instructions, not identifiers defined in a repository document. `E1-001b` is the label for a possible, separate follow-up on how `ModelProfile` and the usage fields could represent tiered cache pricing; no schema is proposed or adopted in this record |
| Master Plan §6.7, `MPD-14`, `D-35` | Not adopted / open / open |
| Units, capability gates, source gaps of this plan | Unchanged. No source-gap identifier was assigned anywhere; the matrix records its unresolved items in place, without identifiers |

**Documentation changes under this record.** (a) This record. (b) The header, Version cell, Position block and terminal line of this plan. (c) `docs/provider-matrix.md`: Anthropic and OpenAI cache-pricing and usage-accounting statements; the verification-status and freshness representation; stale marking of legacy 17-09-2026 pricing facts. No other file. The operator runbook (`docs/execution-plan-p0-steps.md`) and `CLAUDE.md` were deliberately not changed, because they are outside this package's authorized files; their references to v1.1.47 and to "Position at v1.1.47" remain, and this plan wins on any conflict. Documents that quote the matrix's earlier wording were not edited either and now disagree with the corrected matrix: `docs/inference-optimization.md` lines 98, 580 and 697 ("VERIFIED" 17-09-2026 cache-capability statements and a single-fetch-date gap description) and `docs/cache-strategy.md` line 257 (the matrix's "VERIFIED/ILLUSTRATIVE" tag vocabulary). This is a documented, not a fixed, inconsistency.

**Approval-record handling.** `docs/EAIOC_Master_Plan_Human_Approval_Record.md` was inspected and **not** modified. It is the evidence that adopts one named, hash-identified version of the Master Plan; its section 3 states that "No other decision is approved"; no procedure designates it as a register of later, separately scoped decisions; and its section 8 names this plan as the operational authorization control. Recording D-34 there would change what that record certifies. No parallel approval register was created.

**Limits of the evidence.** The OpenAI and Anthropic cache facts in the matrix were read from the official pages named there by separate read-only AI reader sessions on 2026-12-09 (two independent reads for the cache multipliers, usage fields and lifetimes). That is evidence of reading, not human verification, and not completion of `MV-01` or `MV-02`. Per-model dollar prices were not refreshed, the OpenAI base pricing page was not read, no Azure source was read, and the mapping of some matrix OpenAI model names to the guide's names is unresolved.

#### 18.14.11 `REM-P0.5.B-01` — Duplicate-block stage conformance remediation (REGISTERED; EXECUTED; AI-VERIFIED WITH DOCUMENTED NON-BLOCKING GAP; HUMAN-APPROVED)

**Registration (v1.1.58, 2026-12-28, S4-42; historical state, superseded by "Update in v1.1.59" below).** This subsection registers one post-Gate remediation unit. State at registration: **REGISTERED / NOT EXECUTED / NOT EXECUTION-AUTHORIZED.** No `Execute REM-P0.5.B-01` has been issued, no AI Verification has run, no human unit approval exists, and no Java, test or build was started. Registration is not execution authorization; the lifecycle is a separate explicit `Execute REM-P0.5.B-01`, then AI Verification, then a separate human `Approve REM-P0.5.B-01`, and nothing chains from one step to the next (§18.20.P).

**Approval provenance.** (1) *Unit class:* the Product Owner decided Option A on 2026-12-24 (S4-40), recorded in `docs/governance/EAIOC-documentation-decision-packet-20261218.md` ("Product Owner decision record — S3 execution-unit class"). (2) *Plan amendment:* the Product Owner selected "Approve (record only)" for the corrected proposed amendment `docs/governance/EAIOC-s3-proposed-execution-plan-patch-S4-40.diff` in S4-41 (2026-12-28), recorded in the same decision packet ("Product Owner decision record — S3 plan amendment") and in the cumulative report; S4-41 applied nothing. This subsection is the separate application step (S4-42). Neither decision authorizes execution.

**Identifier and class.** `REM-P0.5.B-01` under the §18.14.7 grammar and the Q13 ID rule, anchored to `EXE-P0.5.B` as a numbering anchor only (it reopens nothing and is not a finding that `EXE-P0.5.B` was defective). The unit is a conformance remediation of the interim, default-off, unregistered duplicate-block stage recorded in v1.1.30; it is not delivery of the canonical `T1.10` capability. The Product Owner accepted the REM prefix provisionally, for this registration only, on the H-R1 terms used for `REM-P0.6.C-02`; it does not establish a blanket naming precedent, and the REM identifier grammar is unchanged. This subsection extends §18.14's remediation mechanism explicitly and only to this unit; the unit is not counted among the 48 atomic units or the 54 gated checkpoints, and Capability Gate P0.5 is not reopened.

**Decisions on record.** P1 (caller-asserted identity as an unauthenticated descriptive label, local-only, no network ingress; approved with limitations) and S3-P2 (interim default-off token-count-only stage; conditionally approved) were approved by the Product Owner on 2026-12-24 within the limits recorded in the decision packet. The Human Architect rulings on S3-A1, S3-A2, S3-A3, S3-A5, S3-A6, S3-A7 and the `Error` matter are recorded in `docs/governance/EAIOC-s3-human-architect-rulings-S4-40.md`; S3-A4 and S3-A8 remain deferred. None of these authorizes execution.

**Unit charter** (transcribed from `docs/governance/EAIOC-s3-unit-charter-and-approval-packet-S4-39.md` §2 and §4; that charter governs on any difference, and nothing here widens it):

- **Purpose.** Bring the existing default-off duplicate-block stage into conformance with EC-003 (bypass), SEC-001, the approved S3-P2 boundary and the S4-39 design requirements (instruction integrity and quoted protected text; no pre-admission saved claim), and add the guard tests that make the approved P1 limit checkable.
- **Scope (backlog).** S3-B-23 (remove saved-named pre-gate fields), S3-B-22 and S3-B-02 (seed none and tests), S3-B-17 (bypass), S3-B-18 and S3-B-07 (documented lifecycle; content-free record), S3-B-24 (no-ingress guards), S3-B-01, S3-B-12a, S3-B-20; S3-B-21 as the unit's design-record statement; S3-B-08 optional.
- **Exclusions.** Everything in the contract's out-of-scope list: near-duplicates, `ContextItem[]`/INTF-007, cache, batch or asynchronous mode, ledger changes, durable audit, default-on, trusted identity, tokenizer approval, any savings, quality, latency or cost claim, provider calls, network ingress.
- **Prerequisites.** P1 and S3-P2 approved (done, with limits); Human Architect rulings S3-A1, A2, A3, A5, A6, A7 and the `Error` matter recorded (done, S4-40); class decision, Option A (done, 2026-12-24); Product Owner approval of the plan amendment (done, S4-41, applied by v1.1.58); the unit's own `Execute REM-P0.5.B-01` (**not issued**); a clean tree apart from `.vscode/settings.json`; a passing baseline `mvn clean test` before the first change (an execution-time preflight, not run by registration).
- **Allowed code areas.** `prompt_assembler/PromptAssembler.java`, `DuplicateBlockDecision.java`, `DuplicateBlockDecisionSink.java`, and `DuplicateBlockEliminator.java` only if B-11 is kept (modify); the test classes named in the backlog and test specification; `control_plane/prompt_assembler/ContextDeduplicationExperiment.md`. Only if the Architect rules publication-after-gate: `AssembledPrompt.java`, `CentralExecutionLayer.java`, `ControlPlaneConfiguration.java` and their tests, declared before `Execute`.
- **Prohibited.** `pom.xml`; `core/` types; ledger, producer, gate, output controls and provider adapters; `interfaces.md`, `architecture.md`, `conventions.md`, ADRs, the Problem Statement, the Engineering Specification, this plan; any new enum value, event type or interface member not in an approved ruling; `.vscode/settings.json`; any network listener.
- **Implementation steps.** As the backlog's minimum build sequence; tests first; one logically complete commit per step, each pushed and verified.
- **Test, build and run expectations (for the later run).** The acceptance specification (49 numbered rows, T01-T49; the "48-row" wording of the charter was stale, see the update below); run the touched test classes, then a full `mvn clean test` from `control_plane/`; report exact counts and, if untracked tests exist, the committed-tree count separately; no benchmark, no provider call, no network.
- **Acceptance criteria.** Every ADD and MODIFY row passes; EXISTING rows still pass; default-off preserved; CLI cannot enable the stage; bypass suppresses the stage; protected text byte-identical and un-reordered; no field named for savings before admission; no request text in any log or default record; no ingress added; ledger entries stay `verified=false`; no savings claim anywhere.
- **Evidence.** Commit hashes; test output; AI Verification report; Architect, Reviewer and Verifier reports as evidence only.
- **Independent review.** Architect: conformance to the human rulings; Reviewer: correctness, no leak, no scope creep; Verifier: requirement-to-test trace and a scope check that no prohibited file changed; the earlier final Reviewer-requested edits of the original stage were never re-reviewed and are in scope for this review.
- **Rollback and recovery.** Unset the property (instant disable); revert by new commits (no history rewrite); no persisted state.
- **Safety constraints.** Egress is neither guarded nor claimed; user text of a security-classified request is not protected from deduplication (root rule 6 not claimed for user content); fail-open only for `RuntimeException` in the stage; no mandatory-stage failure downgraded; protected text never an input to removal; no claim beyond a local candidate count.
- **Stop conditions.** A missing `Execute` (the plan-amendment approval is now recorded); a needed change outside the allowed areas; a contradiction between a ruling and the approved P1 or S3-P2 boundary; evidence that the launch path has network ingress (P1 stop: report the blocker, do not broaden P1); a protected instruction found removable or reorderable; an `Error`-class handling that differs from ruling 7.
- **Slice statement (to be placed in the unit's design record).** The stage is an interim, default-off, assembly-time exact-duplicate stage, not INTF-007 or canonical T1.10; it has no `ContextItem`, `scope` or `ReversibilityRecord`, no component ID and no integration mode; it does not meet `conventions.md` §6.2 obligations 1, 2, 4 and 6; its position differs from the default order without benchmark evidence; the structural gate is its only checkpoint (QG-001..004, -006, -008..-010 not evaluated, no QG-007 pass, partly independent of the eliminator, intentional repetition undetectable); identity is an unauthenticated label (no isolation, authentication or authorization claim; TS-1 reconciliation not implemented; TS-3/TS-5 neither claimed nor exempted); the slice is local-only with no inbound network ingress (guarded by tests T42-T44) while egress is neither guarded nor claimed; user text of a security-classified request is not protected from deduplication (root rule 6 not claimed for user content); comparison seeds no protected text; `bypass_optimization` suppresses only the stage; the Sanitizer, admission, both budget gates and output controls always run; the record is content-free and `APPLIED` means applied to the assembled prompt, never admitted, sent or saved, with admission observable only by correlating `(tenantId, requestId)` with `ExecutionOutcome`; no realized-savings field is emitted; token figures are local estimates, not provider usage, and no savings, quality, latency, cost or production claim is made (Request B open); an `Error` is never fail-open.

**Dependencies among registered units:** none. **Authorization state at v1.1.58 (historical): REGISTERED / NOT EXECUTED / NOT EXECUTION-AUTHORIZED.** The exact future command, not issued by this registration, is `Execute REM-P0.5.B-01`. This registration closes no source gap and no Section S row, approves no gate, ADR or tokenizer, and does not make the stage default-on, canonical or production-ready.

**Update in v1.1.59 (2026-12-28, S4-43): `REM-P0.5.B-01` is EXECUTED, COMMITTED and AI-VERIFIED; HUMAN APPROVAL PENDING (historical state, superseded by "Update in v1.1.60" below).**

- **Execution provenance.** The operator issued `Execute REM-P0.5.B-01` in the Claude Code session of 2026-12-28 (session text, after the v1.1.58 registration). No second Execute exists or was needed for the fix-forward of S4-43, which is completion work under that Execute.
- **Commits.** `75d8985` (stage conformance and tests: bypass honoured, seed none, content-free `DuplicateBlockDecision`, saved-named log fields removed, `Error` not fail-open), `e2ea534` (no-web-starter, no-listening-code, non-web-classpath and CLI forced-off guard tests), `362272b` (design record `ContextDeduplicationExperiment.md`), `0e9e59e` (`bypassed` log field only when a configured stage was suppressed), `48ad5ac` (bypass flag is the first statement of `PromptAssembler.assemble`; structural first-statement test; null validation retained; T05 supplementary test), `1c0b214` (49-row reconciliation note in the acceptance specification and a charter clarification). Production code changed only in `PromptAssembler`, `DuplicateBlockDecision` and `DuplicateBlockDecisionSink`; no prohibited file changed.
- **Test evidence.** Pre-unit baseline `mvn -o clean test` 846 run / 0 failures / 0 errors / 3 skipped; after the first implementation commits 881; final tree (`48ad5ac`, unchanged through `1c0b214`) **884 run / 0 failures / 0 errors / 3 skipped, BUILD SUCCESS**, reproduced independently by the final Verifier. Mutation checks (bypass ignored, protected text seeded, T05 precedence map removed) each made tests fail and were restored.
- **AI Verification.** Final independent reviews on the exact final tree: Architect `APPROVED WITH CONDITIONS`, Reviewer `PASS`, Verifier `CONFORMANT WITH DOCUMENTED GAPS`; unit verdict **`PASS WITH DOCUMENTED NON-BLOCKING GAP`**. An earlier Architect review ran after implementation rather than before (disclosed deviation). These reports are evidence, self-attested by this session, and are not human approval.
- **Acceptance rows (49).** 45 executable passes; **T05** structural-only (the runtime `SpringBackend` technique is impossible with existing seams: the only registered `ProviderFactory` is the real Anthropic adapter, `ProviderFactory.open` uses a fixed class loader, and `ServiceRegistrationTest` asserts exactly one factory; a supplementary in-process precedence test exists and is not the CLI path); **T46** structural review item; **T41** out of slice (S3-B-03; tokenizer thread-safety stays NOT VERIFIED); **T48** conditional and not applicable under S3-A5. The earlier report's "46 PASS / 2 NOT IMPLEMENTED" counted T05 among the passes; its not-implemented rows were T41 and T48.
- **Documented limitations, none closed.** T05 structural-only; `DuplicateBlockQualityGate`'s "independently re-parses" Javadoc overstates its independence and `DuplicateBlockEliminator`'s Javadoc still describes protected-text seeding (both files outside the unit's allowed areas, recorded in the design note only); `tokensSaved()` remains on the record and the record is published before the post-assembly gate (`APPLIED` means applied to the assembled prompt only); the status name for "applied but not admitted" and any admitted-result vehicle remain open source gaps; egress is neither guarded nor claimed; user text of a security-classified request is not protected from deduplication; identity is an unauthenticated label (P1); no savings, quality, latency, cost or provider-token claim (Request B open); the stage stays opt-in and default-off.
- **Authorization state: IMPLEMENTED; TESTED; COMMITTED; AI-VERIFIED (`PASS WITH DOCUMENTED NON-BLOCKING GAP`); HUMAN APPROVAL PENDING.** The unit is not integrated beyond the existing opt-in wiring, no gate is approved or reopened, and nothing further is execution-authorized. The next human action, not issued, is `Approve REM-P0.5.B-01` (or a decision to withhold it).

**Update in v1.1.60 (2026-12-28): `REM-P0.5.B-01` is HUMAN-APPROVED.**

- **Approval.** The operator's explicit `Approve REM-P0.5.B-01`, issued in the Claude Code session of 2026-12-28 (session text; approval evidence class: operator command this session), after the AI Verification report of v1.1.59 that stated the documented gaps. It approves this unit and its commits (`75d8985`, `e2ea534`, `362272b`, `0e9e59e`, `48ad5ac`, reconciliation `1c0b214`) only.
- **What stays open (none closed by the approval).** T05 structural-only (a runtime CLI proof needs a separately authorized test seam); the `DuplicateBlockQualityGate` and `DuplicateBlockEliminator` Javadoc inaccuracies (files outside the unit's allowed areas); `tokensSaved()` and publication before the post-assembly gate; the status name for "applied but not admitted" and any admitted-result vehicle; T41 tokenizer thread-safety NOT VERIFIED; egress unguarded; user text of a security-classified request not protected from deduplication; identity an unauthenticated label; Request B open.
- **Authorization state: IMPLEMENTED; TESTED; COMMITTED; AI-VERIFIED (`PASS WITH DOCUMENTED NON-BLOCKING GAP`); HUMAN-APPROVED.** The stage remains opt-in and default-off. No capability gate is approved or reopened, no source gap or Section S row is closed, and nothing further is execution-authorized.

#### 18.14.12 Product-delivery milestone — Single-Provider End-to-End Vertical Slice (APPROVED FOR ROADMAP RECORDING; NOT STARTED; NOT COMPLETE; NOT EXECUTION-AUTHORIZED) (v1.1.61, 2026-12-28)

**Status.** Documentation recording only. This subsection records a roadmap objective and the blockers found by a read-only pre-flight. It authorizes no unit, no capability gate, no Master Plan milestone entry, no implementation, no live provider call, no credential use, no spend, no ADR decision and no tokenizer approval; it registers nothing and assigns no `MS-*`, `EXE-*`, `REM-*`, ADR or source-gap identifier.

**Approval provenance.** The Product Owner approved adding this as an additional product-delivery milestone on 2026-12-28. The approval was given in the Product Owner's ChatGPT session and relayed to this Claude Code session through the S4-45 execution prompt (session text, not a repository file); this record relies on that statement and invents no message ID or signature. The approval covers roadmap recording and a bounded read-only readiness pre-flight only.

**Title.** Single-Provider End-to-End Vertical Slice.

**Objective.** Demonstrate a bounded, non-production EAIOC request path through the actual application and composition boundary, the existing policy and security controls, the optimization control plane and prompt assembly, one existing provider adapter, and truthful result, usage, accounting and audit evidence.

**Target flow.** Application request -> admission, policy and security validation -> existing optimization control plane and prompt assembly -> one selected provider execution path -> verified result and provenance-backed usage, accounting and audit evidence.

**Initial deployment boundary.** Local and non-production; synthetic, non-sensitive input only; one provider path only; no public REST or API contract; no enterprise, multi-tenant or authentication claim. This is not a production-launch milestone.

**Existing components to reuse (only to the extent current code and tests substantiate that they work together).** The Spring Boot application and composition root (`EaiocApplication`, `ControlPlaneConfiguration`), `CentralExecutionLayer`, the provider-neutral `ExecutionPort`, `ProviderFactory` service registration, the Anthropic Messages adapter, and the existing accounting and measurement path. Reuse is not a claim that they are integrated for this purpose; see "Readiness pre-flight findings" below.

**Acceptance intent.**
1. A request traverses the real application boundary and central orchestration path, not a test-only bypass.
2. Mandatory policy, security and budget checks stay in the path; an `ALLOW` is a budget decision, never an authorization grant.
3. Exactly one explicitly selected provider adapter is invoked; no implicit default, fallback or cascade.
4. Success and failure paths are observable; result acceptance is distinguished from central lifecycle completion.
5. Usage and accounting are provenance-backed; missing data remains null, unknown or `NOT_MEASURED`; no cost or savings claim without approved rates and valid source data.
6. No credential, prompt or response content leaks into logs or reports.
7. No blind retry or replay of a possibly billable or non-idempotent provider action; the existing request-id and failure-classification semantics apply.

**Evidence tiers (never conflated).** **Tier A:** deterministic or loopback end-to-end verification through the real application and the real adapter implementation, with no external call. **Tier B:** an actual external Anthropic provider call. Tier B is **outside this record** and needs its own explicit Product Owner authorization for credential use, the network call and any spend. Tier A does not prove Tier B, and neither proves production readiness.

**Explicit exclusions.** Production readiness; real customer traffic; multi-provider routing; a REST or API contract; authenticated identity; tenant isolation beyond existing evidenced controls; hard cost or input limits without approved sources; production tokenizer certification; durable audit guarantees not present in code; cache implementation; multi-agent execution; new optimization techniques.

**Relationship to the Master Plan (precise).** This is not a Master Plan v0.5 milestone entry and no `MS-*` label is assigned. Its objective overlaps `MS-01` ("a request executes end to end with declared security and policy enforced where it executes"); `MS-01`'s entry, exit and exclusion conditions are untouched, including the exclusion of CAP-012 from MS-01 acceptance unless D-37 to D-40 have accepted C-05, and its other recorded blockers (no unit registered for the remaining MS-01 corrections, D-06, `ADR-0003` and `ADR-0005` `PROPOSED`). `MS-02` and `MS-03` entry conditions and the §18.14.10 interpretation of `MV-01` and `MV-02` are unchanged and are not satisfied by this record.

**Readiness pre-flight findings (S4-45, read-only; code and tests inspected, nothing run).**
- The request path exists in code: `EaiocCli` (`SpringBackend`) -> `EaiocApplication` -> `CentralExecutionLayer` (duplicate check, provider present, Sanitizer, declared overhead, pre-assembly gate, assembly, post-assembly gate, port invoke, output controls, producer via `ExecutionLedgerWriter`, cost reconciliation) -> `ExecutionPort` -> `AnthropicProviderFactory`/Anthropic adapter. The central layer is the only production caller of `ExecutionPort.invoke`.
- The local CLI and packaged application already exist as `REM-P0.6.C-05` (IMPLEMENTED, TESTED, COMMITTED, AI-VERIFIED; **HUMAN APPROVAL PENDING**). Its packaged-jar loopback integration test (`PackagedCliIT`, run in `integration-test`, fake key, `127.0.0.1` stub server) is the existing Tier A evidence; it was last recorded in this plan at `9b69f95` (2026-12-18) and was not re-run for this record. No Tier B evidence exists and none is claimed.

**Current dependencies and blockers (none marked satisfied because code exists).**
1. `REM-P0.6.C-05` HUMAN APPROVAL PENDING: D-37 is decided as "AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED"; D-39 is a bounded historical disposition only; **D-38 and D-40 remain open**. No approval is inferred or recommended while the blocking prerequisite stands.
2. No unit is registered or execution-authorized for any new integration work; none is proposed by this record.
3. `SOURCE-GAP-EXECPLAN-40` is not closed (its closure needs independent verification and a separate human approval).
4. `ADR-0005` is `PROPOSED`; adapter evidence does not ratify it. Requests A (cost-cap currency) and B (no approved production tokenizer) are open: hard cost or input constraints stay fail-closed.
5. Production and default configuration stay fail-closed (no provider, no pricing, no tokenizer, no declared assembly overhead); no fallback value is invented. Caller-asserted tenant and organization labels are not authenticated identity; admission is atomic within one process only; the tombstone and request-id consumption are in memory only; there is no durable audit sink.
6. `REM-P0.5.B-01` is human-approved as a remediation only; its duplicate-block stage is interim, opt-in and default-off, and is not canonical T1.10.

**Authorization state: NOT STARTED as this milestone; NOT COMPLETE; NOT IMPLEMENTED by this record; NOT EXECUTION-AUTHORIZED.** No unit, gate, ADR or source gap is approved or closed by it. The next step belongs to the Product Owner: a decision on the existing `REM-P0.6.C-05` blockers (D-38, D-40) or an explicit instruction naming a new unit.

### 18.15 `EXE-P0.2.B` Pre-Execution Guard (v1.0.4)

Before implementing `EXE-P0.2.B`, Claude Code MUST verify:

```
control_plane/core/interfaces/ exists
control_plane/core/schemas/ exists
control_plane/core/errors/ exists
required shared request/plan types exist
those types match the authoritative interfaces
Capability 1's corrected shared-foundation ownership has been satisfied
Capability 1 Gate has been approved
Capability 2.A has been approved
```

Concretely: each `core/<leaf>/` check is against the Java realization defined in §18.13; "required shared request/plan types" means `ControlPlaneRequest` and `OptimizationPlan` in `core/schemas/`; "match the authoritative interfaces" means field-by-field against the live `interfaces.md` §2.1/§3.2, subject only to deferrals `REM-P0.1.A-01` explicitly recorded and the human approved; "ownership satisfied" means §18.14.1's `GAP FOUND` has been closed by `REM-P0.1.A-01` and `-02`, both AI-verified and human-approved; the two approval checks are against the operator's explicit `Approve CAPABILITY-GATE P0.1` and `Approve EXE-P0.2.A` commands.

**v1.1.1 completion-guard semantics (§18.20.S, HD-CE-18, HD-CE-19) — the most important correction in this pass.** The two checks above are two different kinds of condition, and this pass distinguishes them precisely for the first time:

- **"Capability 1 Gate has been approved"** is a Capability-boundary condition. It is satisfied *only* by a genuine `Approve CAPABILITY-GATE P0.1` — never by `AI VERIFIED — CONTINUING`, never by `AI VERIFIED — CONTINUING (NOT APPLICABLE)`, and never by anything else. This check is unaffected by §18.20 and remains exactly as originally written, with no exception.
- **"Capability `<n>`.A has been approved"** is a completion-only condition — its actual purpose, stated precisely for the first time here, is to confirm that predecessor Sub-phase A reached a valid terminal state, not specifically that a human reviewed it. Within the same §18.20 authorized path, this condition is satisfied by any of:
  1. `HUMAN APPROVED` — the historical per-unit model (this is how it was satisfied for `EXE-P0.2.B`, and remains how it is satisfied for any unit outside a §18.20 path);
  2. `AI VERIFIED — CONTINUING` — the continuous model, PASS-class predecessor, same authorized path as the unit whose guard is being checked;
  3. `AI VERIFIED — CONTINUING (NOT APPLICABLE)` — the continuous model, `NOT APPLICABLE` predecessor, same authorized path.

  Options 2 and 3 are valid *only* when the predecessor sub-phase is path-internal to the exact same §18.20 authorized path as the unit performing the check — never across a path boundary, never across a Capability, and never as a substitute for a genuine boundary approval. **None of the three options above ever satisfies:** human approval; human authorization; Capability Gate approval; boundary approval; or any guard whose purpose specifically requires human review, authorization, or approval (which is exactly why "Capability 1 Gate has been approved," above, is not rewritten — a Gate check is precisely such a guard, not a completion-only one). No new global "approval" state is introduced; options 2 and 3 are the same two states §18.12.4/§18.17 already define, merely recognized here as valid completion evidence for this one, already-named kind of check.

  This corrected semantics is preserved for the historical interpretation of every check already satisfied before the migration point (e.g. `EXE-P0.2.B`'s own already-recorded `Approve EXE-P0.2.A`, unaffected and unrelabeled) and carries forward automatically, with no separate edit, through this section's own existing generalization below ("the same guard applies... to every later capability's Sub-phase B, at minimum `EXE-P0.3.B`") — so Capability 3's `EXE-P0.3.B` guard is corrected by this same paragraph, and no structurally equivalent guard requiring a separate correction was found elsewhere in this document (Capabilities 4–6's own Preconditions fields, §18.7–§18.9, check Capability Gate closure only, which is unaffected exactly as "Capability 1 Gate has been approved" above is unaffected).

If any condition fails:

```
AI VERIFICATION: BLOCKED
```

and Claude Code must not write code. It must report exactly what prerequisite is missing, using the §18.12.4 blocked block. The same guard applies, with the capability number substituted, to every later capability's Sub-phase B that consumes `core/` (at minimum `EXE-P0.3.B`, §18.6).

**v1.0.11 addition (§18.14.8).** In addition to the checks above, before implementing `EXE-P0.2.B`: (i) `REM-P0.2.B-02` has been executed, AI-verified and human-approved, and the retrieval realization in `control_plane/accounting/` exists and matches `interfaces.md` §18/§28.2; (ii) the v1.0.11 contract promotion is committed (`SOURCE-GAP-EXECPLAN-07`/`-08` resolved at source, §38). `REM-P0.2.B-03` is not checked (it is not a prerequisite). If either check fails: `AI VERIFICATION: BLOCKED`, no code.

### 18.16 N/A Sub-phases, Commit Discipline, and Out-of-Band Commits (v1.0.4)

**N/A sub-phases.** Several rows are `NOT APPLICABLE` at P0 scope (every capability's Sub-phase F, §28; some G rows state `NO DEDICATED SCENARIO`). They are never silently converted into artificial implementation work. For an N/A unit, Claude Code verifies and reports

```
AI VERIFICATION: NOT APPLICABLE
```

with its evidence/reason (the row's own stated reason, re-checked against the live source it cites), then:

```
### AI VERIFIED — AWAITING HUMAN APPROVAL

AI VERIFICATION: NOT APPLICABLE

Approve EXE-P0.n.X to continue.
```

Human approval remains required so the operator explicitly acknowledges the N/A disposition. No fake implementation commit is created for an N/A sub-phase merely to satisfy sequencing. The plan's count remains **48 atomic `EXE-P0.<n>.<letter>` execution units**, but an N/A unit may have no source-code change and therefore no implementation commit — this document no longer claims every A–H unit necessarily has a code commit (§18.2, §18.11.11). A `NO DEDICATED SCENARIO` G row is *not* automatically N/A: Claude Code first re-verifies the claim against the live `scenario-matrix.md` (as `EXE-P0.1.G` did, finding `SCN-TEN-003`/`SCN-AUDIT-003`), and only a confirmed absence yields `NOT APPLICABLE`.

**v1.1.1 qualification (§18.20.R, HD-CE-17) — historical vs. path-internal.** The "human approval remains required" sentence above is this subsection's original, still-governing rule for every N/A unit outside a §18.20 authorized path, applying unchanged to every N/A unit executed before the migration point recorded at §18.20.O (e.g. `EXE-P0.1.F`, already individually approved). **Inside a §18.20 authorized path**, an N/A sub-phase does not follow the `### AI VERIFIED — AWAITING HUMAN APPROVAL` / `Approve EXE-P0.n.X` sequence above: it emits the distinct `### AI VERIFIED — CONTINUING (NOT APPLICABLE)` footer (§18.12.4) instead, requires no individual `Approve`, counts as completed for path progression, and continues automatically to the next path-internal unit — while still never producing a commit (unchanged, this section, above), never becoming `HUMAN APPROVED`, and never expanding authorization beyond the path (§18.20.R). All other protections in this subsection — no fake commit, the `NO DEDICATED SCENARIO` re-verification requirement, the unchanged 48-unit count — apply identically inside and outside a §18.20 path.

**Commit discipline clarification.** Preserved: `One executable A–H sub-phase = one isolated implementation change-set.` Where that sub-phase produces implementation changes: `one sub-phase = one implementation commit`. Where a sub-phase is genuinely `NOT APPLICABLE` and produces no implementation changes: `no implementation commit`. The Capability Gate remains: `no implementation commit`. An N/A checkpoint is never called, or represented by, a fake commit.

**Out-of-band commit `c3d6ecf`.** The repository contains an additional commit, `c3d6ecf` — "docs: sync CLAUDE.md with P0 implementation progress; add VS Code settings" — which modified `CLAUDE.md` and added `.vscode/settings.json`. This plan records that:

- it was **not** an `EXE-P0.n.X` implementation commit;
- it must **not** be counted as one of the 48 atomic implementation units' commits;
- it must **not** be used as evidence that any execution unit was completed;
- future sub-phase execution must not modify unrelated editor files;
- future progress/status documentation changes must remain outside implementation-unit commits unless explicitly authorized by the execution plan.

The historical commit is not retroactively altered.

**`.vscode/settings.json`.** Not modified by this correction; recorded as existing repository history. Future implementation commands must not add personal editor configuration to an atomic P0 implementation commit unless a future explicit source-backed requirement authorizes it. Whether `.vscode/` should ultimately be ignored is a separate repository-management decision outside this execution plan. It is never counted as a P0 implementation file.

### 18.17 Execution State Model (v1.0.4)

Per unit (and per remediation unit):

```
NOT STARTED
    ↓
EXECUTING
    ↓
EXECUTED
    ↓
AI VERIFYING
    ↓
AI VERIFIED
    ↓
AWAITING HUMAN APPROVAL
    ↓
HUMAN APPROVED
    ↓
NEXT UNIT ELIGIBLE
```

Failure state:

```
AI VERIFYING
    ↓
AI VERIFICATION BLOCKED
    ↓
REMEDIATION
    ↓
RE-EXECUTE / RE-VERIFY
```

No state may bypass AI verification. A precondition failure detected before any work begins (e.g. §18.15) moves the unit directly from `EXECUTING` to `AI VERIFICATION BLOCKED` with no change-set. `RE-EXECUTE / RE-VERIFY` always requires a fresh explicit `Execute` command from the user — Claude Code never re-executes on its own after remediation. `NEXT UNIT ELIGIBLE` means only that the user *may* issue the next `Execute`; it never triggers it.

**v1.1.0 path-internal continuation state (§18.20).** For a unit inside a §18.20-authorized path, when the next sub-phase remains within that same path (i.e. this is not the path's boundary unit), the model above branches after `AI VERIFIED`:

```
AI VERIFIED
    ↓
[within a §18.20 authorized path, not at its boundary]
    ↓
CONTINUING   (committed; NOT `HUMAN APPROVED`)
    ↓
NEXT UNIT ELIGIBLE   (automatic — no human command required)
```

`CONTINUING` is a distinct state from `HUMAN APPROVED` and never *is*, or is treated as, `HUMAN APPROVED` — no guard whose purpose specifically requires human review, human authorization, or human approval (e.g. a Capability Gate approval check, or a boundary-approval check) is ever satisfied by `CONTINUING`. **v1.1.1 correction (§18.20.S, HD-CE-18):** this is narrower than the v1.1.0 wording it replaces — a *completion-only* guard (one whose purpose is only to confirm a predecessor sub-phase reached a valid terminal state, such as the second check in §18.15's guard) may accept `CONTINUING` as valid evidence when the predecessor is path-internal to the same authorized path; see §18.20.S for the exact, narrow scope of this exception and the guards it never applies to. At the path's boundary unit, the model rejoins the original diagram above at `AWAITING HUMAN APPROVAL → HUMAN APPROVED`, and that approval names every unit the path covers since it opened or last resumed (§18.20.G). Outside a §18.20 path, the original diagram above applies unchanged, with `HUMAN APPROVED` required for every unit exactly as before.

**v1.1.1 path-internal N/A continuation state (§18.20.R, HD-CE-17).** For a unit inside a §18.20-authorized path whose verdict is `NOT APPLICABLE` — and, as with `CONTINUING` above, only when it is not the path's boundary unit — the model branches after `AI VERIFIED` along a distinct path:

```
AI VERIFIED   (verdict: NOT APPLICABLE)
    ↓
[within a §18.20 authorized path, not at its boundary]
    ↓
CONTINUING (NOT APPLICABLE)   (no commit; NOT `HUMAN APPROVED`; NOT ordinary `CONTINUING`)
    ↓
NEXT UNIT ELIGIBLE   (automatic — no human command required)
```

`CONTINUING (NOT APPLICABLE)` is a state distinct from both `HUMAN APPROVED` and ordinary `CONTINUING` — it is never substitutable for either, and it never implies a commit exists (§18.16). Like `CONTINUING`, it never satisfies a guard requiring human review/authorization/approval, but, per §18.20.S/HD-CE-19, it may satisfy a completion-only guard on the same narrow terms as `CONTINUING` does. At the path's boundary unit, an N/A unit's state likewise rejoins `AWAITING HUMAN APPROVAL → HUMAN APPROVED`, unchanged from §18.16. Outside a §18.20 path, the original diagram above (§18.16's N/A approval sequence) applies unchanged.

### 18.18 Updated P0 Sequence Semantics and Current Position (v1.0.4)

**Status records — applies to the whole plan.** This plan is the controlling record of the current operational state of execution: its own version, execution-unit and remediation-unit states, Capability Gate states, recorded execution authorizations, its `SOURCE-GAP-EXECPLAN-NN` register (§38), and open execution decisions. Milestone entry, acceptance and status are not execution states and are not controlled by this paragraph. Within this plan, unit records (§18.14, §19), §38 and later applicable records govern over position summaries. Other documents may retain dated history, execution evidence, technical content, their own gap registers and the state records used by §18.20.N; they do not independently control current operational execution status. A current-state statement elsewhere is a copy or evidence, not a competing status authority. Where this plan does not contain an applicable unit-level or Gate-level record of a particular event (for example, the detailed per-unit and Gate evidence for P0 units and Capability Gates held in `docs/execution-plan-p0-steps.md` §20), a contemporaneous record elsewhere remains evidence of that event. This addresses gaps in this plan's own record only: it does not imply that this plan holds no Gate records, and it does not displace, override or contradict a unit-level or Gate-level record already present in this plan. Where a current-state statement elsewhere disagrees with this plan, report a `DOCUMENTATION-GAP` and reconcile it from available evidence, including Git state, the operator's recorded commands and approvals, and relevant execution evidence. Do not silently choose the more permissive interpretation while a material discrepancy remains unresolved, and do not retroactively deny a separately evidenced approval or execution event merely because the plan has not yet recorded it. Until a material authorization or completion discrepancy is resolved, pause only the affected action where authorization, completion or eligibility cannot safely be established; do not re-run a unit that evidence indicates was already executed. This does not relax any existing stop, blocking or fail-closed condition (§18.12, §18.15, §18.20.K, §18.20.N), which apply as written. An event that occurred but is not yet recorded in this plan is not undone by this plan's silence; establish it from evidence and update this plan through the existing authorization and recording process. Approval and execution authorization arise only from the operator's existing commands and approval controls (§18.11–§18.20, §18.14.9, §19.2.4); recording an event is not itself approval. This clarification changes no command, technical precedence (§4), Product Owner decision, approval record, Master Plan authority or other register's ownership, and approves no execution, milestone or Capability Gate.

The overall P0 sequence becomes:

```
Environment Readiness
        ↓
Execute A
        ↓
AI Verification
        ↓
Human Approval
        ↓
Execute B
        ↓
AI Verification
        ↓
Human Approval
        ↓
...
Execute H
        ↓
AI Verification
        ↓
Human Approval
        ↓
AI Capability Gate Verification
        ↓
Human Capability Gate Approval
        ↓
Next Capability A
```

This is the authoritative operator model.

*Historical (at v1.0.4 correction time, superseded by the v1.0.6 position below):* Capability 1 A–E, G, H committed under v1.0.3; F `NOT APPLICABLE`; `REM-P0.1.A-01`/`-02` not started; `EXE-P0.2.B` stopped on a missing prerequisite.

*Historical (at v1.0.6 correction time; superseded by the v1.0.7 update):* `REM-P0.1.B-01`/`-02` not started.

*Historical (at v1.0.7 correction time; superseded by the v1.0.8 position below):* the bullets that follow, as written at v1.0.7 — `REM-P0.1.B-02` not executed, G/H approvals not evidenced, Gate P0.1 BLOCKED, `EXE-P0.2.B` blocked by the §18.15 guard.

**Position at v1.0.7 correction time (historical).**
- **Environment readiness:** passed.
- **Capability 1:**
  - A–E, G, H committed under v1.0.3.
  - F `NOT APPLICABLE`, acknowledged and approved.
  - `REM-P0.1.A-01` (+ Amendment 1) and `REM-P0.1.A-02` committed and approved: `c05e3e7`, `93c1ba3`, `5e12148`. `SOURCE-GAP-EXECPLAN-04` is closed on the implementation side, with the Capability 1 Gate still to confirm it.
  - `EXE-P0.1.B` reconciled `GAP FOUND` (`CONTRA-EXECPLAN-01`, §18.14.4). `REM-P0.1.B-01` is done, AI-verified and human-approved (`34dd1f1`). HD-1 to HD-4 are promoted into the contract (DB-2, §18.14.5; this correction). `REM-P0.1.B-02` is **not executed**; it is eligible once DB-2 is committed.
  - G/H approvals not evidenced (§18.14.3).
  - Gate P0.1 **BLOCKED**.
- **Capability 2:** A committed and approved; B **blocked** by the §18.15 guard until Gate P0.1 is approved.

The authoritative remaining sequence up to `EXE-P0.2.B` is:

```
(done) Execute / Approve REM-P0.1.B-01                    — 34dd1f1
(done at v1.0.7, once committed) DB-2 source-contract promotion of HD-1..HD-4
Execute REM-P0.1.B-02        → AI verification → Approve REM-P0.1.B-02
(G/H evidence) confirm, or issue Approve EXE-P0.1.G / Approve EXE-P0.1.H after review
Review CAPABILITY-GATE P0.1  → AI CAPABILITY GATE VERIFICATION → Approve CAPABILITY-GATE P0.1
Execute EXE-P0.2.B           → §18.15 guard → AI verification → Approve EXE-P0.2.B
```

Each line is issued one command at a time, with no automatic chaining between any of them. After `EXE-P0.2.B`, the idealized §18.11.7 sequence resumes unchanged from `Execute EXE-P0.2.C`.

**Position at v1.0.8 correction time (historical; superseded by the v1.0.10 position below).**
- **Environment readiness:** passed.
- **Capability 1 — CLOSED:**
  - A–E, G, H committed under v1.0.3; F `NOT APPLICABLE`, acknowledged and approved, no commit.
  - `REM-P0.1.A-01` (+ Amendment 1) and `REM-P0.1.A-02` approved (`c05e3e7`, `93c1ba3`, `5e12148`).
  - `REM-P0.1.B-01` approved (`34dd1f1`); DB-2 committed (`197da0a`); `REM-P0.1.B-02` executed, AI-verified (`PASS`) and approved (`c378dc9`).
  - `EXE-P0.1.G`/`H` approved (2026-09-23).
  - Capability Gate P0.1: `AI CAPABILITY GATE VERIFICATION: PASS`; `Approve CAPABILITY-GATE P0.1` issued (2026-09-23).
- **Capability 2:**
  - A committed and approved (`0e92261`).
  - B: the §18.15 guard passes. **BLOCKED** on `SOURCE-GAP-EXECPLAN-07`/`SOURCE-GAP-EXECPLAN-08` (§18.14.6); not executed, no code.

The authoritative remaining sequence up to `EXE-P0.2.B` is:

```
(needed) a user-directed source-contract correction closing SOURCE-GAP-EXECPLAN-07/-08
Execute EXE-P0.2.B           → §18.15 guard → Code Architect re-assessment → AI verification → Approve EXE-P0.2.B
```

No unit ID is assigned to that correction here. The v1.0.7 sequence block above is historical.

**Current position in this repository (updated at v1.0.10 correction time).**
- **Environment readiness:** passed.
- **Capability 1 — CLOSED:** unchanged from the v1.0.8 position above.
- **Capability 2:**
  - A committed and approved (`0e92261`).
  - `REM-P0.2.B-01`: **REGISTERED / NOT STARTED** (§18.14.7).
  - B: the §18.15 guard passes. **BLOCKED** on `SOURCE-GAP-EXECPLAN-07`/`SOURCE-GAP-EXECPLAN-08`, both **OPEN** (§18.14.6, §38). Not executed; no code.
- `control_plane/evaluation/EvaluationMeasurementReconciliation.md` (`8b68239`) is a pre-decision record, not unit evidence (§18.14.7).

The authoritative remaining sequence up to `EXE-P0.2.B` is:

```
(needed) commit this v1.0.10 correction
Execute REM-P0.2.B-01        → AI verification (Architect + Verifier) → Approve REM-P0.2.B-01
(needed) user-directed source-contract correction promoting the REM-P0.2.B-01 decisions, closing SOURCE-GAP-EXECPLAN-07/-08
Execute EXE-P0.2.B           → §18.15 guard → pre-flight → Code Architect re-assessment → AI verification → Approve EXE-P0.2.B
```

Each line is issued one command at a time, with no automatic chaining. `Approve REM-P0.2.B-01` does not authorize `EXE-P0.2.B`. The v1.0.8 sequence block above is historical.

*(The block headed "Current position in this repository (updated at v1.0.10 correction time)" and its sequence above are the v1.0.10 position, retained as history; the v1.0.11 position below supersedes them.)*

**Current position in this repository (updated at v1.0.11 correction time).**
- **Environment readiness:** passed.
- **Capability 1 — CLOSED:** unchanged (Gate P0.1 approved 2026-09-23).
- **Capability 2:**
  - A committed and approved (`0e92261`).
  - `REM-P0.2.B-01`: **executed (`e4cf1f5`), AI-verified, human-approved (2026-09-24)** (§18.14.8).
  - `REM-P0.2.B-02`: **REGISTERED / NOT EXECUTED**; `REM-P0.2.B-03`: **REGISTERED / NOT EXECUTED**, not a prerequisite (§18.14.8).
  - B: `SOURCE-GAP-EXECPLAN-07`/`-08` resolved at source; **not yet executable** until `REM-P0.2.B-02` is approved. Not executed; no code.
  - **Live Path A end-to-end baseline measurement: NOT DEMONSTRATED — explicitly deferred (§18.14.8; Gate P0.2, §18.10).**
- `control_plane/evaluation/EvaluationMeasurementReconciliation.md` (`e4cf1f5`) is the approved design artifact of `REM-P0.2.B-01`; the pre-decision seed `8b68239` remains a `docs:` commit, not unit evidence.

The authoritative remaining sequence up to `EXE-P0.2.B` is:

```
(needed) commit this v1.0.11 correction
Execute REM-P0.2.B-02        → AI verification (Architect + Reviewer + Verifier) → Approve REM-P0.2.B-02
Execute EXE-P0.2.B           → §18.15 guard (+ v1.0.11 addition) → pre-flight → Code Architect re-assessment → AI verification → Approve EXE-P0.2.B
(optional, when directed) Execute REM-P0.2.B-03 → AI verification (Architect + Verifier) → Approve REM-P0.2.B-03
```

Each line is issued one command at a time, with no automatic chaining. `Approve REM-P0.2.B-02` does not authorize `EXE-P0.2.B`. The v1.0.10 sequence block above is historical.

*(The block headed "Current position in this repository (updated at v1.0.11 correction time)" and its sequence above are the v1.0.11 position, retained as history; the v1.0.12 position below supersedes them.)*

**Current position in this repository (updated at v1.0.12 correction time).**
- **Environment readiness:** passed.
- **Capability 1 — CLOSED:** unchanged (Gate P0.1 approved 2026-09-23).
- **Capability 2:**
  - A committed and approved (`0e92261`).
  - `REM-P0.2.B-01`: **executed (`e4cf1f5`), AI-verified, human-approved (2026-09-24)** — unchanged (§18.14.8).
  - `REM-P0.2.B-02`: **executed (`bf74ac3`), AI-verified (`PASS`), human-approved (2026-09-27)** (§18.14.8). `REM-P0.2.B-03`: **REGISTERED / NOT EXECUTED**, not a prerequisite — unchanged.
  - B: `SOURCE-GAP-EXECPLAN-07`/`-08` resolved at source; `REM-P0.2.B-02` executed, AI-verified and approved. **Still not yet executable**: its own pre-flight, a fresh §18.15 guard check, and a Code Architect re-assessment have not run. Not executed; no code.
  - **Live Path A end-to-end baseline measurement: NOT DEMONSTRATED — explicitly deferred (§18.14.8; Gate P0.2, §18.10).** Unchanged.
- `control_plane/evaluation/EvaluationMeasurementReconciliation.md` (`e4cf1f5`) remains the approved design artifact of `REM-P0.2.B-01`; `control_plane/accounting/ledger/{CostLedgerStore.java, LedgerCostReporter.java}` plus their tests (`bf74ac3`) are `REM-P0.2.B-02`'s realization.

The authoritative remaining sequence up to `EXE-P0.2.B` is:

```
DONE: v1.0.11 correction committed (196e112)
DONE: Execute REM-P0.2.B-02 → AI verification (Architect + Reviewer + Verifier) → Approve REM-P0.2.B-02 (bf74ac3, approved 2026-09-27)

Execute EXE-P0.2.B           → §18.15 guard (+ v1.0.11 addition) → pre-flight → Code Architect re-assessment → AI verification → Approve EXE-P0.2.B
(optional, when directed) Execute REM-P0.2.B-03 → AI verification (Architect + Verifier) → Approve REM-P0.2.B-03
```

Each line is issued one command at a time, with no automatic chaining. `Approve REM-P0.2.B-02` did not authorize `EXE-P0.2.B`. The v1.0.11 sequence block above is historical.

*(The block headed "Current position in this repository (updated at v1.0.12 correction time)" and its sequence above are the v1.0.12 position, retained as history; the v1.0.13 position below supersedes them.)*

*(2026-12-08: historical position. See "Position at v1.1.47" at the end of §18.18. This is a historical position statement; its recorded limitations and applicable constraints remain in force unless superseded by an explicitly authorized decision.)*

**Current position in this repository (updated at v1.0.13 correction time).**
- **Environment readiness:** passed.
- **Capability 1 — CLOSED:** unchanged (Gate P0.1 approved 2026-09-23).
- **Capability 2:**
  - A committed and approved (`0e92261`). `REM-P0.2.B-01`/`REM-P0.2.B-02`: unchanged from the v1.0.12 position above.
  - B: **executed (`a2d022f`), AI-verified (`PASS`), human-approved (2026-09-27).** 92/92 tests passing. `run_baseline(request: ControlPlaneRequest) -> BaselineEvaluationRecord` realized in `control_plane/benchmarking/` (`BaselineRunner`) and `control_plane/evaluation/` (`BaselineEvaluationRecord`, `RunType`), per D-C/HQ-5 package placement. Contract-level and fixture-based; live Path A end-to-end baseline measurement remains NOT DEMONSTRATED — explicitly deferred (§18.14.8; Gate P0.2, §18.10).
  - C: **NOT EXECUTED, NOT AUTHORIZED.**
- `control_plane/benchmarking/{BaselineRunner.java, NoBaselineMeasurementException.java}`, `control_plane/evaluation/{BaselineEvaluationRecord.java, RunType.java, MissingTenantIdException.java}` (`a2d022f`) are `EXE-P0.2.B`'s realization, alongside their tests (`BaselineRunnerTest`, `BaselineTestFixtures`).
- **Capability Gate P0.2: NOT AUTHORIZED** — not reachable until Sub-phases C–H are each separately executed and approved.

The authoritative remaining sequence up to Capability Gate P0.2 is:

```
DONE: v1.0.12 correction committed (793ed7d)
DONE: Execute EXE-P0.2.B → AI verification (Architect + Reviewer + Verifier) → Approve EXE-P0.2.B (a2d022f, approved 2026-09-27)

Execute EXE-P0.2.C → AI verification → Approve EXE-P0.2.C
… EXE-P0.2.D–H … Capability Gate P0.2 (live Path A measurement: explicitly deferred, §18.10)

(optional, when directed) Execute REM-P0.2.B-03 → AI verification (Architect + Verifier) → Approve REM-P0.2.B-03
```

Each line is issued one command at a time, with no automatic chaining. `Approve EXE-P0.2.B` did not authorize `EXE-P0.2.C`. The v1.0.12 sequence block above is historical.

**v1.1.0 continuous-execution sequence (§18.20; supersedes the sequence above for `EXE-P0.2.C` onward, which is retained as history describing the pre-§18.20 model).**

```
DONE: v1.0.12 correction committed (793ed7d)
DONE: v1.0.13 correction committed — Execute EXE-P0.2.B → AI verification → Approve EXE-P0.2.B (a2d022f, approved 2026-09-27)
DONE: v1.1.0 correction — adopts §18.20; EXE-P0.2.C is the recorded migration point (§18.20.O); not itself an execution
DONE: v1.1.1 correction — implements HD-CE-17/18/19 (N/A continuation semantics, §18.15 completion-guard semantics); not itself an execution

Execute EXE-P0.2.C
  → opens the authorized path for Capability 2's remaining sub-phases (§18.20.B–C)
  → C: AI verification → PASS-class → commit → ### AI VERIFIED — CONTINUING (auto-continue)
  → D: AI verification → PASS-class → commit → ### AI VERIFIED — CONTINUING (auto-continue)
  → E: AI verification → PASS-class → commit → ### AI VERIFIED — CONTINUING (auto-continue)
  → F: AI verification → NOT APPLICABLE (no commit, §18.16) → ### AI VERIFIED — CONTINUING (NOT APPLICABLE) (auto-continue, §18.12.4/§18.20.R — corrected at v1.1.1; not ordinary CONTINUING)
  → G: AI verification → PASS-class → commit → ### AI VERIFIED — CONTINUING (auto-continue)
  → H: AI verification → PASS-class → commit → ### AI VERIFIED — CONTINUING (auto-continue)
  → Capability Gate P0.2 review → AI Capability Gate Verification
       PASS    → boundary approval requested, enumerating every unit C–H (including F's NOT APPLICABLE disposition, §18.20.G) → Approve CAPABILITY-GATE P0.2
       BLOCKED → path stops (§18.20.K); no boundary approval requested

(optional, when directed) Execute REM-P0.2.B-03 → AI verification → Approve REM-P0.2.B-03 (Optional, §18.20.J; not path-internal, not automatic)
```

This sequence does not itself execute, verify, approve, or commit anything — it is this document's authoritative description of what one `Execute EXE-P0.2.C` will do once issued. Any §18.20.K blocking condition encountered at C, D, E, G, or H stops the path at that unit and requests a normal `Approve EXE-P0.n.X` for the units completed so far (§18.20.G), not the Gate-level approval above. Capability Gate P0.2's live-Path-A-measurement deferral (§18.10, §18.14.8) is unaffected by this amendment.

**Position at v1.1.47 (2026-12-08; heading renamed 2026-12-09 from “Position at v1.1.46”, the title that earlier text in this plan and in CLAUDE.md cited; CLAUDE.md now cites the new title).** A summary for navigation. It creates no state; the unit records (§18.14, §19), the registers named below and later records win over it. *(v1.1.47, 2026-12-09: the Gate, push, §38 and Master Plan status lines below were clarified; the underlying records are unchanged.)* *(v1.1.48, 2026-12-09: the "Provider-fact verification (D-34)" bullet below was added; see §18.14.10.)* *(v1.1.49, 2026-12-11: the status-records rule at the start of §18.18 was added; no state below was changed.)*

*Unit and gate state*
- Capability Gates P0.1–P0.6: approved; not reopened. No additional capability gate was approved by this documentation correction. Previously approved capability gates remain unchanged.
- `REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01`, `REM-P0.1.B-04`, `REM-P0.6.C-01`: human-approved (v1.1.22–v1.1.26). `REM-P0.6.C-02`: human-approved as a bounded measurement unit (v1.1.27). The limitations in each unit record stand.
- Operator-directed, unregistered work is recorded at v1.1.28–v1.1.30 (Anthropic adapter, hardening, interim default-off TECH-004). Recording is not approval; the final v1.1.30 edits were not re-reviewed.
- `REM-P0.6.C-05`: implemented, tested, committed, AI-verified; **human approval pending**; authorization classification D-37 decided by the operator on 2026-12-18 ("AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED", v1.1.55); D-39 decided as a bounded historical disposition on 2026-12-20 (v1.1.57; accepts no risk, waives nothing); D-38 and D-40 open. This record authorizes no push.
- `EXE-P1.1.A`: the revised design note is not approved. `EXE-P1.1.B`: blocked. P1 decisions are recorded in §19.1 and §19.2.
- `REM-P0.2.B-03`: registered, not executed.
- `REM-P0.6.C-06`: IMPLEMENTED and COMMITTED (in checkpoint `86447b5`), AI-verified `PASS WITH DOCUMENTED NON-BLOCKING GAP` (v1.1.53, retroactive verification), **HUMAN-APPROVED 2026-12-18** (v1.1.54; this unit only; §18.14.9).
- No unit is execution-authorized.

*Open items — the authoritative registers*
- **Source gaps and contradictions:** §38 is this plan's register, complete for its own `SOURCE-GAP-EXECPLAN-NN` series, not for the whole corpus; a later update row there supersedes an earlier one for the same ID. Other documents' gaps are in their own registers and consolidated in `requirements-traceability.md` (generated before later gaps); `CORE-GAP-NN` items are in `control_plane/core/CoreFoundation.md`, with `CORE-GAP-03` still open; `CORE-GAP-04` is recorded as RESOLVED in the §38 register (`ADR-0007`, HDR-3). Among the open items, `SOURCE-GAP-EXECPLAN-45` blocks `EXE-P1.1.B` (criterion (2) NOT SATISFIED), and `-40` is not closed.
- **P1 open human decisions:** §19.2.12 and §19.2.13 (including DC-5 timing), the §19.2.9 findings table (including N-5) and design note §12.
- **Requests A and B:** open (§18.14.9).
- **ADRs:** `ADR-0001` to `ADR-0006` are `PROPOSED` (including `ADR-0005`); `ADR-0007` is `ACCEPTED`.
- **Programme decisions:** the Master Plan v0.5 decision list (§15), read with its approval record, which approves only MPD-01, MPD-02, MPD-10 and MPD-13. D-07, D-38, D-40 and D-44 are open; D-37 was decided by the operator on 2026-12-18 (v1.1.55); D-39 was decided by the operator on 2026-12-20 as a bounded historical disposition only (v1.1.57).

- **Provider-fact verification (D-34):** Option A was approved by the Product Owner, as stated in the instruction of 2026-12-09, within the limits of §18.14.10: official sources; a 30-calendar-day maximum age for provider pricing facts; verification status kept separate from freshness; an independent second read before a fact is used in a verified cost calculation, economic comparison or product claim. `MV-01` and `MV-02` are **not complete**: before MS-02 entry they must be completed and evidenced in full, and MS-03 retains the D-34 dependency. Master Plan §6.7 is not adopted wholesale; `MPD-14` and `D-35` are open; `E1-001b` and any schema change are not authorized.

- **Master Plan working-tree status (git status verified 2026-12-09; source-status note only):** The human approval record (`docs/EAIOC_Master_Plan_Human_Approval_Record.md`) records the adoption of Master Plan v0.5 through MPD-01, and also approves MPD-02, MPD-10 and MPD-13. Those four are the only decisions that record approves; every other Master Plan decision retains its existing status, so this must not be read as approval of every proposal or decision within v0.5. D-07 remains OPEN (as do D-37 to D-40 and D-44, above). The v0.5 document header still reads PROPOSED. Approval and adoption status is distinct from Git tracking status: v0.4, v0.5, the approval record and `.gitattributes` remain untracked in git, so they are not in a fresh clone. Their contents were not changed by this note. No commit or push has been authorized, and this note authorizes none.
- **Carried-forward qualifications:** the "Status after" bullets in §18.14.9 and the v1.1.26 status block stay in force except where a later record supersedes them. Live baseline measurement is not demonstrated (§18.10).

*Provider calls*
An operator-reported live Anthropic provider call is referenced under docs/evidence/live-provider/ (b8de59e). The primary request/response artifact is not preserved; the event is recorded as reported and is not independently verified. Statements at v1.1.28 and v1.1.29 that the adapter had not been run against the real provider describe the position at those versions.

### 18.19 Execution Assistance Layer (v1.0.9)

#### 18.19.1 Definition and boundary

The **Execution Assistance Layer** is the set of repository-defined Claude Code skills and specialized subagents under `.claude/` that may assist Claude Code **inside an atomic unit the operator has already authorized**. Its purpose is to reduce repeated source reading, improve source traceability, surface the governing contracts before implementation, route specialized verification, detect missing prerequisites early, strengthen test and failure-path coverage, and keep evidence reporting consistent — without weakening any governance control.

It exists only in the development/execution workflow. It is **not** an EAIOC runtime layer, not an EAIOC production component, not part of the three-layer EAIOC architecture (`architecture.md`), and adds no `EXE-P0` unit, ID, lifecycle sub-phase, or gate. **Skills and agents improve execution efficiency; they do not resolve source-contract blockers, and no skill or subagent may authorize execution progression.**

The governance state machine is unchanged (§18.10, §18.11, §18.12):

```
Human: Execute EXE-P0.n.X
  → Claude Code: pre-flight + routing (§18.19.3)
  → applicable skills / subagents (evidence only)
  → unit implementation (only the authorized unit and files)
  → tests + failure path
  → AI Verification (§18.12, incl. dimension K)
       BLOCKED → STOP (no approval request)
       PASS    → ### AI VERIFIED — AWAITING HUMAN APPROVAL
  → Human: Approve EXE-P0.n.X
  → next explicit Execute command (never automatic)
```

The Capability Gate sequence (Review → AI Capability Gate Verification → Human Gate Approval) is likewise unchanged.

**v1.1.0 note (§18.20):** the diagram above is this subsection's original, still-governing model for every unit outside a §18.20 authorized path. For a path-internal unit short of its path's boundary, the `AI Verification` → `PASS` → `### AI VERIFIED — AWAITING HUMAN APPROVAL` → `Human: Approve` step is replaced by `### AI VERIFIED — CONTINUING` and automatic continuation to the next unit's pre-flight and routing (§18.12.4, §18.20.D); the Capability Gate sequence itself is unchanged, and where a path runs through it, serves as that path's boundary approval (§18.20.C, §18.10).

#### 18.19.2 Current inventory (live `.claude/` tree at v1.0.9)

| Name | Path | Kind | Purpose | Tools / write access | Shell | Publishes | Consumes |
|---|---|---|---|---|---|---|---|
| `eaioc-code-architect` | `.claude/agents/eaioc-code-architect.md` | Subagent (verification) | "Is this the correct design?" — ARCHITECTURE ASSESSMENT; verdicts `APPROVED FOR IMPLEMENTATION` / `APPROVED WITH CONDITIONS` / `BLOCKED` / `SOURCE CONFLICT` | Read, Grep, Glob, Bash, PowerShell — **no Edit/Write** | Read-only git; `mvn` | No | Governance skill (preloaded), live docs, code, git |
| `eaioc-code-reviewer` | `.claude/agents/eaioc-code-reviewer.md` | Subagent (verification) | "Is this implementation well-engineered and compliant?" — CODE REVIEW REPORT; `PASS` / `PASS WITH REQUIRED FOLLOW-UP` / `CHANGES REQUIRED` / `BLOCKED BY SOURCE CONFLICT` | Same — **no Edit/Write** | Read-only git; `mvn test` | No | Actual diff, surrounding code, tests, governing docs |
| `eaioc-code-verifier` | `.claude/agents/eaioc-code-verifier.md` | Subagent (verification) | "Does the implementation match the complete documented system?" — traceability matrix; `CONFORMANT` / `CONFORMANT WITH DOCUMENTED GAPS` / `NON-CONFORMANT` / `BLOCKED BY SOURCE CONFLICT` | Same — **no Edit/Write** | Read-only git; `mvn test` | No | Full doc chain, code, tests; other reports as evidence only |
| `eaioc-guide` | `.claude/agents/eaioc-guide.md` | Subagent (advisory) | Conceptual/architectural/technology Q&A and external-claim verification; flags `SOURCE-GAP`/`CONTRA` | Read, Grep, Glob, WebFetch, WebSearch, Skill, Artifact — **no Edit/Write** | No | **Yes — always answers as a published HTML artifact** | Root `CLAUDE.md`, the cited docs, the web |
| `eaioc-governance` | `.claude/skills/eaioc-governance/SKILL.md` | Skill (shared contract) | Source hierarchy and documented precedence, no-fabrication rule, evidence labels, coding-standards sources, coverage chain, git/gated-execution awareness, self-check; preloaded by the three `eaioc-code-*` agents | None of its own | — | No | — |
| `eaioc-agent-orchestration` | `.claude/skills/eaioc-agent-orchestration/` (`SKILL.md` + `governance-matrix.yaml`) | Skill (routing, main session only) | WHEN the three `eaioc-code-*` agents participate: change classification, STEP vs CAPABILITY level, escalation, status consolidation, GOVERNANCE RECORD annex and `Governance-*` commit trailers | None of its own | — | No | Unit row, actual diff |
| `eaioc-dashboard` | `.claude/skills/eaioc-dashboard/SKILL.md` | Skill (reporting) | Adds a small dashboard to a published EAIOC report artifact when it has genuine quantitative content; skipped otherwise | None of its own | — | Only as part of an artifact | Figures the grounded answer already cites |

Not execution assistance: `.claude/rules/prompt-writing.md` (a prompt-authoring rule), `.claude/settings*.json`, `.claude/statusline.ps1`. All marketplace plugins are disabled in `.claude/settings.local.json`; built-in session skills are not repository-defined and are not routed by this plan. **No agent or skill has Write/Edit access, production-code authority, approval authority, or the ability to authorize the next unit.** Only the main Claude Code session writes files, and only within the authorized unit. No agent or skill definition is changed by this plan.

#### 18.19.3 Per-unit pre-flight and fast-fail rule

Before implementing any `EXE-P0.n.X` or remediation unit, Claude Code determines — as a routing decision, not an implementation decision:

1. the exact requested unit (canonical ID, §18.11.2);
2. the authoritative sources governing it (§18.4–§18.9 row, re-verified against the live documents);
3. the prerequisites required, 4. those actually present, and 5. those with explicit approval evidence;
6. applicable skills, 7. applicable subagents, 8. which are mandatory, 9. which optional, 10. which not applicable (§18.19.4–§18.19.5);
11. the evidence to be produced; 12. any unresolved source gap affecting the unit.

**Fast-fail.** If pre-flight finds a missing prerequisite, a missing authoritative contract, an unresolved source gap the unit needs, a contradictory source, a missing required approval, a wrong execution state, a wrong repository branch/state, unauthorized modified files, a skill/agent contract conflict, or a stale plan assumption, Claude Code **stops before writing code** and reports `AI VERIFICATION: BLOCKED`. Implementation never starts "to see if it works", and no skill or agent is used to invent a missing prerequisite.

#### 18.19.4 Routing matrix

The `eaioc-agent-orchestration` skill (with its `governance-matrix.yaml`) is the routing authority for the three `eaioc-code-*` agents; this table restates its sub-phase defaults and does not redefine it. The actual diff decides: a change that turns out bigger than planned escalates (never de-escalates) within the unit.

| Name | Applicable capabilities | Applicable sub-phases | Invocation | Mandatory / optional | Role | Write | Prod-code authority | Can approve | Can authorize next unit | Failure behavior | Evidence produced |
|---|---|---|---|---|---|---|---|---|---|---|---|
| `eaioc-code-architect` | 1–6 | A (design/contract); B and C before code; D, E, G, H when an escalation trigger fires (new package, public contract, dependency, fail-open/closed, tenant-isolation mechanism, metric name, persistence, ADR-worthy choice); Gate only if escalated or drift found | Automatic by Claude Code (Agent tool) | Mandatory when the orchestration matrix says `yes`, conditional when `cond` | Verification | No | No | No | No | `BLOCKED`/`SOURCE CONFLICT` → unit BLOCKED before code | ARCHITECTURE ASSESSMENT |
| `eaioc-code-reviewer` | 1–6 | B–E, G, H whenever code, tests, or behavioral config change; Gate for capability-level-deferred changes | Automatic | Mandatory at STEP level for any non-trivial code/test change | Verification | No | No | No | No | `CHANGES REQUIRED` → fix inside the unit's files and re-run, else BLOCKED; `BLOCKED BY SOURCE CONFLICT` → BLOCKED | CODE REVIEW REPORT |
| `eaioc-code-verifier` | 1–6 | A–E, G, H at STEP level; **every Capability Gate (always, whole capability)** | Automatic | Mandatory at STEP level and at every Gate | Verification | No | No | No | No | `NON-CONFORMANT` → fix inside scope or BLOCKED; `BLOCKED BY SOURCE CONFLICT` → BLOCKED | Traceability matrix + VERIFICATION REPORT |
| `eaioc-governance` | 1–6 | All (preloaded into the three agents) | Automatic (preload) | Mandatory whenever an `eaioc-code-*` agent runs | Execution assistance (shared rules) | No | No | No | No | n/a | Evidence labels used in reports |
| `eaioc-agent-orchestration` | 1–6 | All units and Gate reviews | Automatic, main session | Mandatory for routing | Execution assistance (routing) | No | No | No | No | Unresolved `FAIL`/`BLOCKED`/`PENDING`/`ESCALATED` → unit verdict BLOCKED | GOVERNANCE RECORD annex; `Governance-*` commit trailers |
| `eaioc-guide` | 1–6 | Any, **only on an operator question** | Operator-triggered (a question), never automatic inside a unit | Optional | Advisory | No | No | No | No | Its `SOURCE-GAP`/`CONTRA` findings must be respected; never converted into a contract | Published HTML artifact |
| `eaioc-dashboard` | 1–6 | Only when a report is published as an artifact | With `eaioc-guide` or another published artifact | Optional; skipping it is not a gap | Reporting | No | No | No | No | Never invents numbers; never changes a verdict; never replaces the textual AI Verification report | Dashboard section of an artifact |

**No skill or subagent may authorize execution progression.** No skill or subagent may approve a unit, approve or close a Capability Gate, bypass human approval, turn `BLOCKED` into `PASS`, declare a source gap resolved, invent or change a contract, or start another unit or remediation.

#### 18.19.5 Capability and sub-phase routing guidance

No capability-specific skill or subagent exists in the repository; the three `eaioc-code-*` agents are EAIOC-wide and are given a capability-specific focus in their prompts (scope, governing sections), never a changed role.

| Capability | Focus handed to the agents | Constraints that remain in force |
|---|---|---|
| 1 — Token Accounting and Cost Ledger | Ledger contract (`interfaces.md` §28.1, 58 canonical fields), HD-1–HD-4 / DB-1, tenant-first storage, `verified` handling, accounting tests, failure/recovery | **Closed** (Gate P0.1 approved). Assistance applies only to a future remediation the operator commands |
| 2 — Baseline Benchmark Harness + Quality Evaluation | INTF-030 contract, HQ-1–HQ-6 (§18.14.6), measurement acquisition, BASELINE semantics, tenant-scoped run store, failure path (`eval.md` §37) | Agents cannot close `SOURCE-GAP-EXECPLAN-07`/`-08` or `SOURCE-GAP-EVAL-01` (§18.19.7) |
| 3 — Sanitizer | Normalization under the T1.x fail-open RESTORE_ORIGINAL convention (`conventions.md` §16.2; HD-CG-P0.3-01); token-counter failure produces no `SanitizerOutput` at the contract boundary and is never RESTORE_ORIGINAL (HD-CG-P0.3-18); the pipeline continues under EC-114 (HD-CG-P0.3-19), code-content fallback (`EC-014`), negative paths, security traceability for SEC-protected content, `EC-077`. CIS screening is out of scope for this capability. | SEC-protected content never pruned/compressed (root `CLAUDE.md` rule 6) |
| 4 — Context Policy | Policy configuration, classification, prioritization, budget policy, policy validation | Placement per `SOURCE-GAP-EXECPLAN-02` (§38) |
| 5 — Prompt Assembler | Assembly correctness, context ordering, schema conformance, **provider neutrality and `provider_hints` opacity** (§14) | The `EXE-P0.5.A` provider-string check is unchanged |
| 6 — Output Controls | Output budget/constraints, schema compliance, safety validation, negative paths | Placement per `SOURCE-GAP-EXECPLAN-02` |

By sub-phase: **A** — source grounding, contract verification, dependency and gap detection (Architect + Verifier); inventing a contract, silently changing an interface, or writing production code is forbidden. **B** — package placement and contract conformance, then focused review (Architect before code + Reviewer + Verifier); only the requested unit and its authorized files. **C** — dependency/interface compatibility and call paths (all three). **D** — only where the unit's row includes observability; an agent never widens an explicit observability scope boundary (§1 scope; `SOURCE-GAP-IRG-02`). **E** — security/governance review against the authoritative security contracts. **F** — usually `NOT APPLICABLE` at P0 (no agents; the N/A evidence is recorded); tests stay traceable to the unit's Definition of Done. **G** — scenario checks; running an agent is never itself scenario coverage. **H** — failure-path/recovery review; the unit's negative-path test stays mandatory.

**Minimum sufficient assistance.** Use only the assistance the unit actually needs — mandatory, directly relevant, or needed for verification — not every available agent. Each AI Verification report states *Applicable assistance* and *Not applicable assistance (with reason)* on line 10 (§18.12.3).

#### 18.19.6 Specialist evidence is not a verdict

Agent output is evidence for the main session's §18.12 AI Verification, never a substitute for it. The agents report in their own vocabularies (§18.19.2), consolidated by the orchestration skill into `PASS` / `FAIL` / `BLOCKED` / `NOT_REQUIRED` / `ESCALATED` / `PENDING`; a finding of `SOURCE-GAP`, `CONTRA`, or `NOT APPLICABLE` keeps its meaning. No specialist `PASS` overrides a failed test, a missing prerequisite, a source contradiction, an architecture violation, an out-of-scope file change, or an unresolved contract the unit needs. Every specialist warning or finding is either resolved inside the unit's scope, documented as non-blocking with its reason, or turned into `AI VERIFICATION: BLOCKED`.

#### 18.19.7 `EXE-P0.2.B` protection

This correction does not move `EXE-P0.2.B` forward. It remains **BLOCKED** on `SOURCE-GAP-EXECPLAN-07` and `-08` (§18.14.6, §38), with `SOURCE-GAP-EVAL-01` open, until an authorized, user-directed source-contract correction independently closes them. Routing assistance does not make it READY. *(v1.0.10: the remediation that prepares that correction is registered as `REM-P0.2.B-01`, §18.14.7. Its routing is AUTHORITATIVE-DOC — Architect and Verifier at STEP level — and no agent may take its human decisions.)* *(v1.0.11: `SOURCE-GAP-EXECPLAN-07`/`-08` are resolved at source and `EXE-P0.2.B` is now conditioned on `REM-P0.2.B-02` (§18.14.8); `SOURCE-GAP-EVAL-01` stays open; routing assistance still does not make `EXE-P0.2.B` READY.)* *(This §18.19.7 note is unaffected by §18.20 below: `EXE-P0.2.B` is already executed and approved as of v1.0.13, and this paragraph is retained as history.)*

### 18.20 Continuous Phase-Driven Execution Model (v1.1.0)

This section is the authoritative source for continuous, phase-driven execution within an explicitly human-authorized Capability path. It is adopted as a formal amendment following the human decision register HD-CE-01 through HD-CE-16 (frozen 2026-09-28, in a dedicated read-only governance-redesign analysis and decision-collection process conducted outside this document) and does not weaken any invariant listed at §18.20.Q. **It applies prospectively only**, from the migration point recorded at §18.20.O (`EXE-P0.2.C`) onward; every unit executed before that point remains governed exclusively by this document's pre-existing model (§18.2, §18.11.1, §18.11.2, §18.11.12, §18.17), unchanged and never relabeled (§18.20.O, HD-CE-15).

#### A. Phase

"Phase" means **Capability**, exactly as Capability is already used throughout §18.1–§18.9. No new hierarchy level is introduced above or below Capability/Sub-phase (HD-CE-01).

#### B. Human authorization

The explicit human `Execute EXE-P0.<n>.<letter>` command remains the sole event that opens an authorized execution path — unchanged from §18.11.1. What one such command authorizes is redefined: naming a unit opens the path for the remaining sub-phases of that unit's Capability. For example, `Execute EXE-P0.2.C` opens the path for Capability 2's remaining sub-phases (C onward). Authorization is path-scoped, never global: it authorizes nothing in any other Capability, and nothing that precedes the named unit (HD-CE-02).

#### C. Authorized execution path

An authorized execution path:
- starts at the unit explicitly named in the triggering `Execute` command;
- consists of that unit and every remaining not-yet-approved sub-phase of that same Capability, in the existing A–H order;
- ends at that Capability's own Capability Gate (§18.10) — the path's boundary approval (§18.20.G) coincides with, and is satisfied by, that Gate's Human Gate Approval, reusing §18.10's existing pattern of reviewing the whole capability's evidence in one pass, now extended to cover every path-internal unit's evidence as well;
- never crosses into another Capability under any circumstance (§18.20.M).

If a path stops before reaching its Gate (any §18.20.K condition), its boundary is the stopped-at unit, and its boundary approval (once the stop is resolved and the path resumes to completion, or independently if the operator chooses to approve the completed portion) is a normal `Approve EXE-P0.n.X`, not a Gate approval.

#### D. Continuous continuation

After a path-internal unit's work completes:
1. Specialist governance routing (Architect/Reviewer/Verifier, §18.19.4–§18.19.5) occurs exactly as it would for any unit — unchanged.
2. Implementation, testing and evidence-gathering occur exactly as §18.4–§18.9 and §18.12.1 require — unchanged.
3. AI Verification (§18.12) occurs exactly as required — unchanged.
4. On a PASS-class verdict (`PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP`), the unit is committed — exactly one commit, unchanged (§18.20.L). *(v1.1.3: the only exception is the D-specific historical record in the correction history; it does not generalize.)*
5. If the next sub-phase remains within the same authorized path and no §18.20.K blocking condition applies, execution continues automatically to that next sub-phase, reporting `### AI VERIFIED — CONTINUING` (§18.12.4) rather than requesting an individual `Approve …`.

This continuation is not a new authorization event. It is the exercise of the authorization already granted by the triggering `Execute` command (§18.20.B), never an independent act of judgment beyond that grant.

#### E. No authorization expansion

None of the following ever expands what is authorized, under continuous execution or otherwise:
- a passing test;
- a successful commit;
- an `AI VERIFICATION: PASS` (or `PASS WITH DOCUMENTED NON-BLOCKING GAP`) verdict;
- a closed Capability Gate.

A Capability Gate approval never authorizes the next Capability's Sub-phase A. Only an explicit human `Execute EXE-P0.(n+1).A` does (unchanged from §18.11.6).

#### F. `AI VERIFIED — CONTINUING`

```
### AI VERIFIED — CONTINUING
```

means: the unit passed AI Verification; the unit was committed; continuation to the next unit is permitted only because this unit lies within an execution path already opened by an explicit human `Execute` command (§18.20.B–C); it is not, and must never be treated as, `HUMAN APPROVED`; it authorizes no work outside that path. It is never a fifth AI Verification verdict value (§18.12.1.J is unchanged) — it is a footer/state distinct from, and never substitutable for, `### AI VERIFIED — AWAITING HUMAN APPROVAL` (§18.12.4), which remains the footer for every unit outside a §18.20 path and for a path's own boundary unit.

#### G. Human approval

- No individual `Approve …` is required for a unit that transitions to `AI VERIFIED — CONTINUING`.
- Human `Approve …` is required at the path's boundary (§18.20.C) — ordinarily `Approve CAPABILITY-GATE P0.<n>`, following an `AI CAPABILITY GATE VERIFICATION: PASS` exactly as §18.10/§18.11.6 already require, now reviewing every path-internal unit's evidence alongside H's own.
- **The boundary approval request must explicitly enumerate exactly which units' evidence it covers** — it is never an implicit blanket approval of "everything up to here" (HD-CE-05). **v1.1.1 (HD-CE-17):** this enumeration must name every completed path-internal unit regardless of which continuation state it reached — `AI VERIFIED — CONTINUING` units and `AI VERIFIED — CONTINUING (NOT APPLICABLE)` units alike (§18.20.R) — so an N/A unit's disposition is always part of what the human reviews at the boundary. Naming an N/A unit in this enumeration is never itself, and must never be read as, that unit's own individual approval — the boundary approval is a single act covering the whole named set, not a retroactive collection of per-unit approvals (§18.20.G, above).
- `AI VERIFICATION: PASS` (in any form) is never human approval, under continuous execution or otherwise (unchanged from §18.12.2, §18.12.5).
- If a path stops before reaching its Gate (§18.20.C, §18.20.K), the boundary approval requested is a normal `Approve EXE-P0.n.X` for the stopped-at unit, likewise enumerating every path-internal unit committed since the path opened or last resumed.

#### H. Human Decision Requests (HDR)

- An HDR (a genuine ambiguity, source gap, or undecided contract question surfacing mid-path) causes an immediate stop, exactly as it always has.
- The human decision is recorded, exactly as it always has been (e.g. §18.14.5's HD-1–HD-4, §18.14.6's HQ-1–HQ-6).
- Reconciliation runs against the recorded decision.
- If the same authorized path (§18.20.C) remains valid after reconciliation, execution resumes automatically — no fresh `Execute` is required.
- If reconciliation surfaces a new HDR, or any §18.20.K blocking condition, the path stops again.
- Resolving an HDR never expands the authorized path (HD-CE-07). It never authorizes any unit or Capability outside the path that was already open when the HDR was raised.

#### I. Prerequisites

A prerequisite or remediation unit may execute automatically inside an authorized path **only when this execution plan itself explicitly designates that exact unit as path-internal for that exact path**. Being a "hard prerequisite" of another unit (in the sense already used at §18.15, §18.14.8) does not, by itself, authorize automatic execution — that status and this designation are independent; a unit can be a hard prerequisite without being plan-designated as path-internal (HD-CE-08).

**No currently registered prerequisite or remediation unit is newly designated path-internal by this amendment.** `REM-P0.2.B-01` and `REM-P0.2.B-02` are already executed and approved (historical, unaffected). `REM-P0.2.B-03` is classified at §18.20.J below.

#### J. Remediation classification

Every remediation unit is classified into exactly one of:

1. **Path-Internal** — explicitly designated by this plan as required within a specific authorized path; may execute automatically within that path (§18.20.I).
2. **Optional** — registered but not required by any path; never executes automatically.
3. **Separately Authorized** — requires its own independent human authorization regardless of any open path; never executes automatically.
4. **Unrelated** — out of scope of any current path entirely.

**`REM-P0.2.B-03` = Optional** (HD-CE-09). It remains registered, not executed, not a prerequisite of anything, and does not execute automatically under continuous execution.

*(v1.1.20 cross-reference.)* The five remediation units registered in §18.14.9 (`REM-P0.4.B-01`, `REM-P0.1.B-03`, `REM-P0.5.C-01`, `REM-P0.1.B-04`, `REM-P0.6.C-01`) are each classified **Separately Authorized** (class 3 above), as of v1.1.21. None is Path-Internal, none opens an authorized path, and none executes automatically.

#### K. Blocking conditions

Any one of the following unconditionally stops an authorized path (HD-CE-10):

1. `AI VERIFICATION: BLOCKED` on any unit.
2. An unresolved Human Decision Request or an unresolved BLOCKING `SOURCE-GAP` (narrowed by HD-CG-P0.3-17 item 2; see the note below).
3. A failure requiring human intervention.
4. A security/governance decision requiring human intervention.
5. Discovery of an out-of-scope file or change.
6. Discovery of an unrelated issue.
7. A pre-existing guard failure.
8. Reaching the path's own boundary (§18.20.C).
9. Reaching a Capability Gate.
10. An attempted crossing outside the authorized path (into another Capability, or into a unit the path does not name).
11. A governance-agent (Architect/Reviewer/Verifier) finding that `governance-matrix.yaml`'s escalation rules classify as requiring human escalation, independent of the unit's own AI Verification verdict.

Any one of these causes the path to stop; none is resolved by the orchestrator on its own.

**HD-CG-P0.3-17 interpretation of K.2 (human decision, 2026-10-05; clarifies and does not replace the literal wording above).** K.2 stops an authorized path on an unresolved Human Decision Request or on an unresolved BLOCKING `SOURCE-GAP`. A source gap that is OPEN but explicitly recorded as non-blocking for the unit in question does not stop the path. Example: `SOURCE-GAP-EXECPLAN-21` through `-26` are deferred implementation semantics and are non-blocking for the P0 D0 no-op realization of `EXE-P0.3.B` (HD-CG-P0.3-16). Such a gap is not marked RESOLVED merely because it is non-blocking.

#### L. Commit semantics

Unchanged, absolutely (HD-CE-11): exactly one commit per changing execution unit, scoped only to that unit's own files, carrying its own tests, its own governance-agent routing evidence where applicable, and its own AI Verification report; independently revertible without affecting any other unit's commit (§37). **Continuous execution never merges multiple execution units into one commit.**

#### M. Capability boundary

Absolute, unconditional (HD-CE-14): Capability N's authorization, however granted — including a Capability Gate approval — never automatically authorizes Capability N+1. Every Capability's own starting unit requires its own explicit human `Execute`, under both this document's pre-existing model and this section.

#### N. Cross-session reconstruction

An authorized path's state, after a session or context reset, is reconstructed from:
- git evidence (commit history, commit messages, commit trailers);
- this document's own status/position blocks (§18.14.8, §18.18, §52);
- the operator runbook's evidence (`docs/execution-plan-p0-steps.md` §20);
- root `CLAUDE.md`'s recorded state, as applicable;
- an explicit authorized-path field set in the runbook's §20, **to be added there in a separate, later correction pass** (this amendment does not itself edit the runbook — §18.20.Q), containing:
  - the Capability;
  - the authorized starting unit;
  - the authorized path boundary;
  - the completed units;
  - the current stopped unit, if any;
  - the stop reason, if any;
  - the HDR resolution status, if applicable;
  - a continuation-authorized flag.

Ambiguous reconstruction — where the evidence above does not unambiguously establish one of these eight facts — **fails closed**: it is reported as a `DOCUMENTATION-GAP`, and no automatic continuation occurs until a human resolves it. No separate state-tracking file is introduced anywhere in the repository (HD-CE-12).

**v1.1.1 note (§18.20.R):** "the completed units" above includes units that reached `AI VERIFIED — CONTINUING (NOT APPLICABLE)` on exactly the same footing as units that reached ordinary `AI VERIFIED — CONTINUING` — both are valid path-completion evidence for reconstruction purposes, and the deferred runbook §20 field (above) must be able to record either outcome per unit, once that later pass adds it.

#### O. Historical/non-retroactive rule and migration point

Every unit, remediation, and Gate approved before the migration point below was executed and approved under this document's pre-existing, per-unit model, in force at that time. No historical record is reinterpreted, relabeled, or retroactively described using continuous-execution terminology (HD-CE-15).

```
CONTINUOUS EXECUTION MODEL EFFECTIVE FROM: EXE-P0.2.C
```

- `EXE-P0.2.A` — prior (per-unit) model. Historical; unaffected.
- `EXE-P0.2.B` — prior (per-unit) model. Historical; unaffected.
- `EXE-P0.2.C` onward within Capability 2, and every sub-phase of every Capability from Capability 3 forward — this section's continuous model (HD-CE-03, Option B).

#### P. NO UNAUTHORIZED CHAINING

This is the authoritative current replacement for the historical "no automatic chaining" principle stated at §18.11.12 (retained there verbatim, annotated `SUPERSEDED BY §18.20` — not deleted, per HD-CE-16):

> **NO UNAUTHORIZED CHAINING:** Continuation from one execution unit to another may occur automatically only when the destination lies inside an execution path already opened by an explicit human `Execute` command under this section. Continuation outside that path is forbidden. No test result, commit, AI Verification PASS, or closed Gate ever expands the authorized path.

This restates, in path-scoped terms, the exact principle §18.11.12 has always required — that no success signal ever creates authorization — while additionally permitting automatic continuation strictly *within* an already-authorized path, which §18.11.12's original, pre-§18.20 wording did not contemplate.

#### Q. Preserved invariants

This amendment's only deliberate change is to **reduce the frequency of human-approval checkpoints within an already human-authorized Capability path.** It does not weaken, and this document continues to require in full:
- human authority over all authorization (§18.20.B, §18.20.E, §18.20.M);
- specialist governance-agent routing (§18.19, unchanged);
- Architect/Reviewer/Verifier requirements (§18.19.4–§18.19.5, unchanged);
- AI Verification for every unit (§18.12, unchanged);
- fail-closed behavior on any blocking condition (§18.20.K);
- Capability boundaries (§18.20.M);
- unit-level commit discipline (§18.20.L);
- evidence traceability (every path-internal unit's own AI Verification report and commit, unchanged);
- out-of-scope protections (§18.20.K.5–7);
- remediation/source-gap protections (§18.20.I–J);
- the no-invention/no-assumption rule (§18.19.6, unchanged);
- every existing governance gate (§18.10, §18.11, §18.12, §18.17).

This section does not itself amend `.claude/agents/eaioc-p0-execution-orchestrator.md`, `.claude/skills/eaioc-execution-governance/SKILL.md`, root `CLAUDE.md`, or `docs/execution-plan-p0-steps.md`. Those artifacts' own required amendments — orchestrator command semantics and lifecycle loop; skill eligibility/HDR-resume/§31-trigger wiring; `CLAUDE.md`'s "one rule that matters most" wording; the runbook's §20 authorized-path field (§18.20.N) — are deferred to separate, later, explicitly-directed correction passes. Until each of those passes is made, this document's continuous-execution model is authoritative but **not yet operative in practice**: the orchestrator and skill currently in the repository still implement only the pre-existing per-unit model, and continue to do so until they are separately amended to match this section.

*(Later note, v1.1.49, 2026-12-11: the amendments listed in the paragraph above have since been made: to the orchestrator (`896367a`, v1.1.1) and the execution-governance skill (`4491df1`, v1.2.0), to root `CLAUDE.md`'s wording of "the one rule that matters most", and to the runbook §20 ("Authorized Path State") (the last two in `114cb06`). The paragraph above records their earlier deferred position and is retained as historical context. This note authorizes nothing and changes no command, stop condition or rule of §18.20.)*

#### R. N/A continuation (v1.1.1, HD-CE-17)

A `NOT APPLICABLE` sub-phase that is path-internal (i.e. not the path's boundary unit, §18.20.C) continues automatically, on the same footing as a PASS-class path-internal unit, subject to all of the following:

- its AI Verification verdict remains exactly `NOT APPLICABLE` — this section introduces no new verdict value (§18.12.1.J is unchanged);
- it produces no implementation commit, and none is ever fabricated to represent it (§18.16, unchanged);
- no individual human `Approve …` is required for it;
- it counts as completed for the purpose of path progression;
- it emits the distinct footer/state `### AI VERIFIED — CONTINUING (NOT APPLICABLE)` (§18.12.4, §18.17) — never ordinary `### AI VERIFIED — CONTINUING`, which remains defined only for a committed, PASS-class unit;
- it is never `HUMAN APPROVED`, and this section grants it no exception from that;
- it never expands the authorized path or authorizes anything outside it.

Outside a §18.20 authorized path, and for every unit executed before the migration point recorded at §18.20.O, §18.2/§18.16's original rule governs unchanged: an N/A unit still receives its own explicit human approval.

#### S. Completion-only guards (v1.1.1, HD-CE-18, HD-CE-19)

A downstream guard whose purpose is **only** to establish that a predecessor sub-phase completed, or reached a valid terminal state — the clearest existing example being §18.15's "Capability `<n>`.A has been approved" check — is, within the same authorized execution path as the unit performing the check, satisfied by any of:

1. `HUMAN APPROVED` — the historical per-unit model;
2. `AI VERIFIED — CONTINUING` — the continuous model, PASS-class predecessor, same authorized path;
3. `AI VERIFIED — CONTINUING (NOT APPLICABLE)` — the continuous model, `NOT APPLICABLE` predecessor, same authorized path (§18.20.R).

Options 2 and 3 apply **only** when the predecessor is path-internal to the exact same authorized path as the unit whose guard is being checked — never across a path boundary, never across a Capability (§18.20.M is unaffected: the "same authorized path" qualifier structurally forecloses this, since no path ever spans two Capabilities). **None of the three options above ever satisfies:** human approval; human authorization; Capability Gate approval; boundary approval; or any guard whose purpose specifically requires human review, authorization, or approval — a guard of that kind (e.g. "Capability 1 Gate has been approved," the other check in §18.15) is never a completion-only guard and is never affected by this subsection. This introduces no new global "approval" state; options 2 and 3 are exactly the two states already defined at §18.12.4/§18.17/§18.20.F/R, merely recognized here as valid evidence for this one, already-existing kind of check.

---

## 19. P1 Execution Plan

Not atomized into `EXE-P1.<n>.<letter>` units in this document — `implementation-readiness-gate.md` §26 explicitly makes no finding about P1's readiness ("P0 being clear to begin does not unlock P1"), and `conventions.md` §25's validation-matrix gate requirement for P1 cannot be satisfied until P0's Benchmark Harness (Capability 2 above) actually exists and has run. This document instead cites `implementation-plan.md` §9's own P1 sequencing (exemplar: Context Pruning `TECH-003`+`DA-001`; sequencing table for the remaining eight generic techniques; `DA-NNN` P1-equivalent disposition, §14 of that document) as the authoritative P1 plan, unmodified. A future `execution-plan.md` revision — or a fresh Mode A regeneration once P0's six capabilities have cleared their Capability Gates — is the appropriate place to atomize P1 into `EXE-P1.*` units, once P0's benchmark substrate exists to validate against. **(v1.1.16 limited exception, §19.2: exactly two typed-foundation units, `EXE-P1.1.A` and `EXE-P1.1.B`, are defined by explicit human decision; every other P1 unit remains un-atomized by this document.)**

### 19.1 P1 Human Decision Package — HDR-5 to HDR-13 (human decisions, 2026-10-08)

Recorded here following the read-only P1 Architecture Reconciliation and P1 Source/Contract Decision Reconciliation (both concluded VERDICT B — P1 architecture partially ready, source/contract decisions required first). These nine decisions narrow scope for whichever future unit first atomizes P1; none authorizes `EXE-P1.*` creation or execution, and none implements, defines, or invents any contract.

| Decision | Scope narrowing (human-authorized) | Gap ID |
|---|---|---|
| HDR-5 | `TECH-002`/`003`/`017`/`018` consume a pre-resolved intent value as explicit input; no intent-classification mechanism built; formal T1.2 contract deferred | `SOURCE-GAP-EXECPLAN-41` (new) |
| HDR-6 | `TECH-002`/`003` consume pre-resolved entity information as explicit input; no entity-extraction mechanism built; formal T1.3 contract deferred | `SOURCE-GAP-EXECPLAN-42` (new) |
| HDR-7 | `TECH-009`/`011` accept explicit pre-established authorization/security evidence from the caller instead of the full `SecurityContext`/`AuthorizationContext` models — subject to the mandatory security condition below | `SOURCE-GAP-EXECPLAN-43` (new) |
| HDR-8 | `TaskContext`/`ToolBudget`/`ToolCachePolicy`/`ToolResultFilterPolicy` confirmed non-blocking for this wave; not classified as a prerequisite unless an actual current item's own authoritative prerequisite requires it; carried forward for a future wave | None — nothing is currently blocked |
| HDR-9 | `TECH-017`/`018` continue the P0 narrowing pattern (whole-response control, pre-resolved schema); no field-level budgets or intent-keyed selection invented | `SOURCE-GAP-EXECPLAN-37`/`-38` (confirmed open, unresolved by this decision) |
| HDR-10 | `EC-050`/`EC-051` semantic-boundary-aware truncation explicitly not attempted this wave; no algorithm invented; no ADR created | `SOURCE-GAP-EXECPLAN-39` (confirmed open) |
| HDR-11 | P1 items may proceed through build/Shadow/A-B without a `RegressionReport` schema; the `EL-002`/`EL-004` structured path is not represented as complete | `SOURCE-GAP-EVAL-01` (`eval.md`'s own series, confirmed non-blocking) |
| HDR-12 | Hybrid integration-evidence rule: the P0 stub-test precedent suffices for a transform/function over already-produced typed inputs; `TECH-003`/`TECH-020` (confirmed live cross-stage state dependencies) require stronger composition evidence and must not claim genuine integration from a trivial stub alone; the composition root is not built automatically now, **unless an approved P1 unit explicitly owns that work** | `SOURCE-GAP-EXECPLAN-40` (preserved, not resolved) |
| HDR-13 | Genuine DA specializations are grouped under their parent `TECH`/`AR`/`AL` item rather than automatically atomized separately; grouping is not automatic — each module's source relationship must be verified individually, and a module may remain independently atomized **only when its own source-defined behavior and lifecycle genuinely warrant** an independent execution unit; the "P1-equivalent" label is confirmed not source-defined tier authority | Narrows, does not close, `SOURCE-GAP-OPTCAT-01` (`optimization-catalog.md`'s own series) |

**HDR-7's mandatory security condition, verbatim from the human decision, binding on whichever future unit implements it:** "authorization/security evidence must be explicit; absence of required evidence is not treated as authorized; invalid, unavailable, or ambiguous evidence must fail closed; narrowing the interface must NEVER turn an authorization check into a no-op; tenant isolation must remain preserved; no caller-supplied boolean may be treated as trustworthy merely because the value exists; the future unit contract must state what constitutes acceptable pre-established evidence without inventing an authentication system."

*(Correction, 2026-10-08, caught by the Reviewer pass validating this record: the block above was not byte-for-byte verbatim on first commit — "is not treated" had been rendered "is never treated," and "the future unit contract" had an inserted "own." Both are corrected above to match the operator's actual words exactly; the substantive meaning was unchanged either way.)*

None of these nine decisions modifies `interfaces.md`, `architecture.md`, `optimization-catalog.md`, or any ADR — each explicitly defers its own contract/implementation work to a future, separately-authorized pass. None creates or authorizes any `EXE-P1.*` unit.

### 19.2 P1 Initial Atomization — Typed-Foundation Units `EXE-P1.1.A` and `EXE-P1.1.B` (v1.1.16)

#### 19.2.1 Scope and authority

This section defines **exactly two** execution units: `EXE-P1.1.A` and `EXE-P1.1.B`. Every other P1 unit remains un-atomized (§19) and is not executable: a command naming any other `EXE-P1.*` identifier is not a valid command and is treated as ambiguous under §18.11.9. `docs/execution-plan-p1-steps.md` (commit `4ae65fe`) is a proposed, non-operative planning runbook. This section adopts none of its other units, Group Gates, `GE-1` decisions, `P1-R`/`TC`/`S-n`/`CE-n` rule sets or labels, or its eleven-line verification report. Defining the two units authorizes no execution: nothing in this section is an `Execute` command (§18.11.1).

For P1, in `EXE-P1.<g>.<letter>`, `<g>` is the P1 foundation/technique group number and `<letter>` the lifecycle sub-phase. (In P0, `<n>` is a Capability; the two meanings are not interchangeable.) `EXE-P1.1` is the Context-Engine typed foundation.

#### 19.2.2 Human decisions D1–D4 (2026-10-26), recorded narrowly

| Decision | Recorded decision | Stated limit |
|---|---|---|
| **D1** | Narrow atomization of only `EXE-P1.1.A` and `EXE-P1.1.B`. A deliberate, limited exception to §19's general prerequisite that P1 is atomized "once P0's benchmark substrate exists to validate against" | Does not establish that the benchmark substrate exists; does not authorize any optimization; does not establish P1 readiness; does not atomize any other P1 unit. These units define value types and validate and enable nothing |
| **D2** | Strict per-unit manual execution through the main session, using the existing `eaioc-code-architect`, `eaioc-code-reviewer` and `eaioc-code-verifier` agents as read-only reviewers | No P1-capable orchestrator is built or assumed. The P0-scoped `eaioc-p0-execution-orchestrator` agent and `eaioc-execution-governance` skill are not extended to P1 by this section, and no claim is made that any skill resolves these units automatically |
| **D3** | `AHD-X-2` is classified non-blocking for `EXE-P1.1.A` and `EXE-P1.1.B` only, under the non-blocking-gap rule of §18.12.1.I | Conditional and narrow: §19.2.6. Not a resolution of `AHD-X-2` |
| **D4** | Strict per-unit human approval, and the established P0 ten-line AI Verification Report (§18.12.3) with the applicable P1 unit identifier | No security requirement is weakened; the P0 reporting procedure is unchanged (§19.2.4) |

**Still open, and not resolved or inferred from D1–D4:** whether and how §18.20 applies to any other P1 unit; whether the benchmark-substrate precondition is met for any other unit; whether Group Gates, a P1 approval-continuation model or a P1-capable orchestrator are adopted; the deferral of `DA-NNN` modules; the treatment of `AR-003`; ownership of the production composition root; the outcome semantics of absent or invalid authorization evidence; how `CL-005` relates to the `TECH-020` group; how `TECH-018`'s semantic-boundary rule applies to raw-token truncation; whether a P1 unit may alter a Gate-approved P0 class (these two units alter none, §19.2.4 item 9); and the closure of `SOURCE-GAP-EXECPLAN-45` (tenant association and isolation of `ContextItem`: the contract was corrected at source in v1.1.19, §19.2.9, but the gap stays open), which, together with the fresh approval of the revised `EXE-P1.1.A` note, keeps `EXE-P1.1.B` blocked. The first several are recorded as `GE-1` questions in the non-operative runbook, which this section does not adopt.

*Navigation (v1.1.35, §19.2.14; changes no condition):* for `EXE-P1.1.B`, the paragraph above is not the whole list. The DC-5 alignment prerequisite is recorded in §19.2.5, and its timing is undecided (§19.2.12).

#### 19.2.3 The two units

*Navigation (v1.1.35, §19.2.14; changes no condition):* read the `EXE-P1.1.B` row below with the DC-5 prerequisite of §19.2.5 and the undecided DC-5 timing of §19.2.12; `ContextItem` identity-pair creation and blank-value validation, and the tests it lists for them, are subject to that prerequisite. The row itself is not edited, consistent with §19.2.10, which left the unit rows unchanged when the prerequisite was recorded.

Both units cite and reproduce **only** the five source-defined contracts below and the already-realized `core.schemas.SecurityClassification`. Section references were verified against the live `docs/interfaces.md` when this amendment was written, and each unit re-verifies them against the live file (§18.12.1.B).

| Contract | Source |
|---|---|
| `ContextItem` | `interfaces.md` §5.1 |
| `ContextSource` | `interfaces.md` §2.2 |
| `ReversibilityRecord`, `ContentRange` | `interfaces.md` §4.2 |
| `CompressionInvariant` (and its `invariant_type` enum) | `interfaces.md` §5.5 |
| `SecurityClassification` (existing; not re-created) | `interfaces.md` §2.2; `control_plane/src/main/java/com/eaioc/controlplane/core/schemas/SecurityClassification.java` |

| Unit | Deliverable and scope | Files / modules | Tests (incl. negative/failure) | Quality / benchmark evidence | Edge cases / scenarios | Definition of done and evidence |
|---|---|---|---|---|---|---|
| **EXE-P1.1.A — Contract & Design** | A design and contract-closure note. For each contract above, a closure table reproduced from the live source (not retyped from this plan): every field and every enum value with its declared type and nullability, and every member type reported as either source-defined or undefined. The proposed Java type mapping with its precedent (`control_plane/core/CoreFoundation.md`), what is deliberately not realized, and from v1.1.19, the tenant-scope contract of the corrected `interfaces.md` v1.4.0 (`ContextItem` carries required, non-null, non-blank `tenant_id` and `organization_id`; §1.12, §27.3, §27.4; `architecture.md` §49): the note reproduces the corrected closure, states that carrying the pair is not enforcing it, and lists the behavior-bearing enforcement work as outside the unit (`SOURCE-GAP-EXECPLAN-46`–`-53`, §19.2.9). **The note committed at `9fa58f8` was approved against the pre-correction closure (a 24-member `ContextItem`) and must be revised against the corrected contracts and receive a fresh full human `Approve EXE-P1.1.A`.** States separately (i) carrying the source-defined security fields, (ii) the `AHD-X-2` mapping question and (iii) any enforcement behavior, and records that only (i) is within scope (§19.2.6). Writes no `src` code | `control_plane/core/ContextEngineFoundation.md` (placement confirmed in A) | Schema-conformance review: each field, enum value and nullability traced to a live source line | None | None (type-only) | Closure table complete and reproduced from the live files; no invented member, enum value, default or validation rule; deferrals disclosed and the corrected tenant-scope contract (§19.2.9) reproduced from the live source; the §19.2.6 conditions stated. Evidence: the note and an Architect assessment |
| **EXE-P1.1.B — Minimal Implementation** | Immutable Java types realizing exactly the closure approved in A, in `core/schemas`, with the source-defined field names, enum values and nullability. No member, enum value, constructor convenience, default, validation rule or behavior the source does not support: validation is limited to enforcing the schema's own declared nullability, and a rule beyond it must cite a source passage in A and be approved with A. The treatment of a null argument for a non-nullable collection is stated in A with its precedent and approved with A. `security_classification` and `requires_authorization` are carried verbatim: no constructor, factory, builder or default supplies either, a null `security_classification` is rejected rather than defaulted, and the types perform no classification mapping, authorization, pruning, retention or other semantic use of those fields. **Tenant scope (v1.1.19):** the closure includes `ContextItem.tenant_id` and `organization_id` as required, non-null, non-blank members (corrected `interfaces.md` §5.1, which itself states the non-blank requirement); the types carry them and enforce only that. They compare nothing against a resolved scope, resolve no identity, stamp nothing, verify nothing and audit nothing; those behaviors are not part of this unit (§19.2.9) and the unit makes no isolation claim. **One behavior beyond the source schema is explicitly authorized for `EXE-P1.1.B` by human direction (2026-10-26, v1.1.18):** `ContextItem.toString()` returns exactly the fixed, instance-independent string `ContextItem [REDACTED-CUSTOM]` (the `conventions.md` §5.5 `[REDACTED-{CATEGORY}]` token; `CUSTOM` is the `PIICategory` value of `interfaces.md` §21.4 selected in the approved note for non-PII-classified raw context), so that no raw `content`, `itemId`, `tokenCount` or other member value is ever printed. It adds no logging and grants no other behavior | New types under `control_plane/src/main/java/com/eaioc/controlplane/core/schemas/`; tests under `control_plane/src/test/java/com/eaioc/controlplane/core/schemas/`. No existing file is modified | Per the approved note: field round trip; nullability matrix against the source; enum-value fidelity; defensive copy and immutability for collection members the contract defines; absence of any permissive default for the two security fields (including a check of constructors and factories); rejection of a null, empty or blank `tenant_id` and `organization_id`, with no case-folding or trimming; range checks for exactly the members the approved note classifies as range-enforced (AP-3); the exact `toString()` output `ContextItem [REDACTED-CUSTOM]` for different instances, with no member value (including `content`, `itemId` and `tokenCount`) present (AP-5); import restriction (JDK and existing `core` types only, `conventions.md` §2.2). **Failure path:** a null `security_classification` is rejected, not defaulted. No cache, concurrency, performance or optimization-quality test unless the source contract requires it | None. No optimization-quality, benchmark or savings evidence is produced or claimed | None (type-only) | New tests pass on a fresh targeted run and a fresh full `mvn clean test` before and after (never a recorded earlier count); `git diff --name-status` shows only added files under `core/schemas` (main and test) and no modified or deleted existing file, the committed `EXE-P1.1.A` note being unchanged; no permissive default for the two security fields; the two identity members are rejected when null or blank; `ContextItem.toString()` equals `ContextItem [REDACTED-CUSTOM]` for every instance. Evidence: test output, diff-scope output, AI Verification Report |

#### 19.2.4 Execution, approval and stop rules for these two units

1. **Strict per-unit.** One `Execute EXE-P1.1.<letter>` runs exactly that unit, then stops for its own human `Approve`. No test result, AI Verification verdict, commit or clean working tree authorizes the next unit; only an explicit human command does (§18.11.12, §18.12.5).
2. **Scope of §18.20.** For these two units only, execution is strict per-unit. This section opens no §18.20 authorized path, allows no path-internal continuation and no `CONTINUING` state, and authorizes no chaining or continuous execution. **This section does not decide whether or how §18.20 applies to any other P1 unit; that question stays open.**
3. **Commands.** `Execute EXE-P1.1.A`, `Execute EXE-P1.1.B`, `Approve EXE-P1.1.A`, `Approve EXE-P1.1.B`. Vague forms ("continue", "go ahead", "next", "implement P1") are never commands (§18.11.9). `EXE-P1.1.B` requires a genuine human `Approve EXE-P1.1.A` for the revised note and the preconditions of §19.2.5 (including the corrected tenant-scope contract, §19.2.9).
4. **No Gate.** No Capability Gate and no P1 Group Gate applies or is adopted. The boundary after these units is `Approve EXE-P1.1.B`. No Group Gate model is implied or promoted into operative governance.
5. **AI Verification is evidence, not authorization** (§18.12.2). Before any approval request, each unit produces the ten-line AI VERIFICATION REPORT of §18.12.3 with `Execution Unit: EXE-P1.1.A` or `EXE-P1.1.B` substituted, the `Capability:` line stating the P1 group name ("Context-Engine Typed Foundation"), and the four verdicts (`PASS`, `BLOCKED`, `NOT APPLICABLE`, `PASS WITH DOCUMENTED NON-BLOCKING GAP`) unchanged. No line is added. Security-related evidence (the tenant-field limit; the §19.2.6 conditions; the no-permissive-default checks) is recorded in the existing lines — Source, Requirement, Architecture, Test, Negative/Failure-Path and Source-Gap Verification — and the report is not shortened to omit it.
6. **BLOCKED and stop.** A unit ends `AI VERIFICATION: BLOCKED` — no commit and no approval request — on: an unmet precondition (§19.2.5); a source contract member that is undefined or contradicted by the live source; any need to invent a member, value, default or rule; a need to modify an existing file outside the unit's own files; a failed required test or a red baseline; any breach of the §19.2.6 conditions; or any unresolved blocking gap (for `EXE-P1.1.B`, in particular the unmet §19.2.5 conditions tied to `SOURCE-GAP-EXECPLAN-45`, §19.2.9). The executor reports the blocker and stops; it does not work around it and does not leave unreported partial work.
7. **Commits.** At most one local commit per unit, titled `P1-1.A: Context-Engine Typed Foundation — Contract & Design` and `P1-1.B: Context-Engine Typed Foundation — Minimal Implementation`, holding only the unit's own files (never `.vscode/`, `CLAUDE.md` or status documents), and only after a non-blocked verdict. No push is authorized by this section.
8. **Execution assistance.** The main session may invoke the existing `eaioc-code-architect`, `eaioc-code-reviewer` and `eaioc-code-verifier` agents as read-only evidence reviewers of a unit's design note or diff, and reports their use in line 10 of the AI Verification Report. They approve nothing, authorize nothing and close no gap.
9. **P0 invariants preserved.** Capability Gates P0.1–P0.6 and every historical P0 record are not reopened or rewritten. Neither unit modifies an existing P0 class or file; a need to do so ends the unit `BLOCKED`. P0 governance (§18.11–§18.20) is unchanged for P0.

#### 19.2.5 Preconditions (verified by inspection of the repository, not assumed from this text)

All six P0 Capability Gates are approved; a fresh `mvn clean test` from `control_plane/` is green on the current HEAD; the working tree is clean except the pre-existing `.vscode/settings.json` modification; the divergence of the local branch from `origin/main` is understood; for `EXE-P1.1.B`, (i) the tenant-scope contract is corrected and committed in the authoritative documents (v1.1.19, §19.2.9); (ii) the revised `EXE-P1.1.A` note has received a fresh full human `Approve EXE-P1.1.A` (the approval recorded at `9fa58f8` does not cover the revised closure); (iii) the B Definition of Done in this plan matches the corrected closure; and (iv) B claims no behavior whose dependencies in §19.2.9 are unresolved. The unit that runs a Maven command reports its actual result; no earlier recorded count stands in for it. *Recorded at v1.1.32 (§19.2.11):* for `EXE-P1.1.B`, B may not implement `ContextItem` identity-pair creation or blank-value validation before the platform-wide validation-alignment decision (DC-5) is recorded. *[v1.1.34: the timing is not decided by this placement — see §19.2.12.]*

#### 19.2.6 `AHD-X-2` and `SOURCE-GAP-EXECPLAN-44`

Three things are distinct. (i) **Carrying** the source-defined `ContextItem.security_classification` and `requires_authorization` fields verbatim. (ii) **Deciding** how root `CLAUDE.md` rule 6's "security-classified content" (SEC-protected instructions, PII policies, auth rules) maps onto those fields. (iii) **Implementing** any authorization or security-enforcement behavior. Only (i) is within the scope of `EXE-P1.1.A` and `EXE-P1.1.B`.

**Classification (D3).** Under §18.12.1.I, this plan classifies `SOURCE-GAP-EXECPLAN-44` (the open mapping, (ii)) as **non-blocking for `EXE-P1.1.A` and `EXE-P1.1.B` only**, so that either may close `PASS WITH DOCUMENTED NON-BLOCKING GAP` naming that ID, **on condition that the unit merely carries the source-defined security fields verbatim and implements no security-classification mapping, authorization policy, pruning rule, retention decision or other semantic use of those fields.** If a unit would depart from that condition, the classification does not apply to it and the unit ends `BLOCKED`. No authorization is inferred from the presence of a field or from a boolean alone.

**What stays open.** `SOURCE-GAP-EXECPLAN-44` stays open, and it **blocks every later unit whose behavior depends on the mapping** — in particular any unit that prunes, compresses, deduplicates, retains, evicts or otherwise treats items differently by security status. Such a unit ends `BLOCKED` until the mapping is recorded by an explicit human decision. No later unit may assume the mapping is resolved, infer protected status from `security_classification.level`, `requires_authorization` or any other field, or treat the existence of the carried fields as evidence of resolution. Recording the gap is not a closure of any other gap, and does not duplicate `SOURCE-GAP-EXECPLAN-43` (undefined `SecurityContext`/`AuthorizationContext` models), which these units do not engage.

#### 19.2.7 Shared-type ownership

The types `EXE-P1.1.B` creates for the contracts in §19.2.3 are owned by P1 foundation group 1 (the §18.13 precedent). A later unit that needs a `core` type that does not exist reports `BLOCKED`; it does not create the type, create a stand-in, or extend these types. This section authorizes no technique request or result type and no type that the sources leave undefined (including `Entity`, `SecurityContext`, `AuthorizationContext` and `RetrievalContext`).

#### 19.2.8 What these units do not establish

Executing and approving `EXE-P1.1.A` and `EXE-P1.1.B` would establish only that the five source-defined contracts have a reviewed design note and immutable type realizations with tests. It would not establish optimization quality, any token or cost saving, benchmark-substrate readiness, shadow, rollout or default-enable status, production wiring or a composition root, readiness of any other P1 unit, or overall P1 readiness. No source gap is closed by this section, and `SOURCE-GAP-EXECPLAN-40` to `-43` are not engaged by these units. `CORE-GAP-01` (`control_plane/core/CoreFoundation.md`: types referenced but undefined) is context only, because neither unit realizes a type that depends on an undefined one. They would also establish **no tenant-isolation enforcement**: carrying the `(tenant_id, organization_id)` pair is not verifying or enforcing it (§19.2.9).

#### 19.2.9 Tenant-scope contract of `ContextItem` — corrected at source (v1.1.19); `SOURCE-GAP-EXECPLAN-45` remains open; `EXE-P1.1.B` remains blocked

**History.** v1.1.17 withdrew the unsupported statement that isolation is "a caller and API-boundary concern" and registered the conflict between `interfaces.md` §1.12 and §5.1 (`SOURCE-GAP-EXECPLAN-45`). v1.1.19 records the human decisions that resolve the blocking questions and the coordinated correction of the authoritative documents. The v1.1.17 text is superseded by this section; the gap record in §38 keeps its history.

**Human decisions recorded (2026-10-26).** Option E was approved as the architectural direction. No decision G8 was issued; the file list in the human decision record (the documents Phase B may edit) served as the edit authorization. The decisions authorize documentation only.

| Decision | Recorded decision |
|---|---|
| **G1** | A new **logical** responsibility, *Trusted Identity and Tenant Scope Resolution*, is defined in `architecture.md` §49.2. It runs before any stage processes request content, takes the authenticated identity context as a separate input, resolves the trusted `(tenant_id, organization_id)` pair, compares the request's claimed pair and rejects missing, unresolvable or mismatched identity. No authentication field is added to the approved P0 `ControlPlaneRequest`. It is assigned to no existing component; its runtime design is a separate dependency (`-46`). The documentary `T0.x` contradiction is resolved by retaining `architecture.md` §10's T0.1–T0.3 as authoritative and correcting `conventions.md` without renaming any component, directory or implementation path (`CONTRA-EXECPLAN-03`). |
| **G2** | Source-specific item creation: request-provided content is materialized after identity resolution; retrieved items are created after scoped access authorization (their pair identifies the processing scope, not the source's ownership); memory-derived items stay ineligible until their source records carry and verify both identifiers; tool outputs are materialized only after authorization and security checks; handoff items keep their identity and are verified, never restamped; derived-item producers preserve the common verified pair and reject a merge of different pairs. Logical responsibilities only; concrete owners are not established (`-47`). |
| **G3** | `organization_id` is added to `MemoryEntry` and `MemoryRetrievalRequest` in `interfaces.md`. Legacy records without a verifiable organization never enter the Context Engine and are never defaulted, inferred or restamped. Migration and storage work is a separate dependency (`-48`); no Java or storage implementation changed. |
| **G4** | A platform-level security audit capability is specified (durable, immutable, access-controlled, not tenant-queryable), with audit attribution by identity state (unresolved: none; authenticated with mismatched claim: the validated identity only; validated with an offending item: the validated scope, metadata and opaque references only). A failure to record a mandatory security event never turns a rejection into an admission. Event types, error semantics and metrics are **proposed, not registered** (`interfaces.md` §23.4). The mechanism is not designed (`-49`). |
| **G5** | `organization_id` is **not** added to `ExecutionHandle`. Every context operation receives the explicit resolved scope; the handle's `tenant_id` is only a tenant-only cross-check, never proof of the pair. Execution-managed containers are nonconformant for organization association (`-50`); affected behavior-bearing paths stay blocked; `SOURCE-GAP-EXECPLAN-40` remains a dependency. |
| **G6** | Fail-closed outcomes: missing or unresolvable identity and request/identity mismatch reject the request; a missing or mismatched input item, or a mixed collection, rejects the request with no partial result; a missing or mismatched generated item is discarded and the request is rejected, with no restoration of the original by default; a mismatched cache identity follows `EC-028`; an ordinary optimization failure keeps its fallback only on a context that already passed every applicable isolation check. `RESTORE_ORIGINAL` never applies to an unverified or mixed original. |
| **G7** | The conformance register is by schema **usage** (`interfaces.md` §27.3 TS-10), with enclosing schema or operation, trusted scope source and enforcement mechanism for every inheritance. The current context-family correction authorizes the identity pair and `request_id`. `ContextItem`'s two identity members are non-null and non-blank; equality is exact and case-sensitive with no trimming, normalization or inference; the pair is atomic with no organization hierarchy; `item_id` uniqueness is registered within the resolved scope. `schema_version`, `timestamp` and tracing fields remain absent and are registered (`-51`); partial identity conformance is not full schema conformance. `interfaces.md` §1.12 is not silently narrowed. |
| **G9** | If the approved closure or contract changes, the revised `EXE-P1.1.A` note needs a fresh full human approval. The previously approved AP-3–AP-8, DC-2–DC-4, confidence ranges, `compression_ratio` decision and the fixed `ContextItem [REDACTED-CUSTOM]` representation are preserved unless the human changes them. |

**Documents corrected in v1.1.19:** `architecture.md` Rev 1.4 (§49; §8 note); `interfaces.md` v1.4.0 (§1.12, §2.1 note, §5.1–5.8, §15, §16, §19.5, §21.3, §23.4, §25.2, §27.1–27.4, §42 context operations); `conventions.md` 1.2.0; `security.md` 1.1.0; `edge-cases.md` 1.3.0; `optimization-catalog.md` 1.0.1; `cache-strategy.md`; and root `CLAUDE.md` (synchronization only). Not edited: `docs/execution-plan-p1-steps.md` (drift tracked under `-52`), the A design note, any Java, test or build file, any approved P0 class.

**Specified versus implemented.** *Specified (documentation only):* identity resolution and request binding, explicit scope, creation-only association, per-item verification, fail-closed outcomes, audit by identity state, memory organization identity, usage-specific conformance. *Not implemented, not designed, not atomized:* every one of these behaviors, the platform security audit capability, the registry entries, the migration, and the Java types for `TenantIsolationContext` and `AuthenticationContext` (`SOURCE-GAP-EXECPLAN-46`–`-53`). No end-to-end tenant-isolation enforcement exists or is claimed.

**Revised `EXE-P1.1.A` note (Phase C, not started).** Against the corrected contracts the note's closure changes: `ContextItem` 24 to 26 members (`tenant_id`, `organization_id` appended after `requires_authorization`, required, non-null, non-blank); `ReversibilityRecord`, `ContentRange`, `ContextSource`, `CompressionInvariant` and `SecurityClassification` are unchanged; no existing P0 type changes. Sections to revise: sources, the verbatim `ContextItem` block, the closure table and counts, the tenant section (the conflict is now a recorded contract), AP-1 (nullability and blank rule for the two members), DC-1, the planned-deliverables and Definition-of-Done sections, and OPEN-1. A fresh full `Approve EXE-P1.1.A` is required; the approval at `9fa58f8` does not carry over.

**Closure criteria for `SOURCE-GAP-EXECPLAN-45`** (all must be verified; none is claimed): (1) the decisions are recorded (done, this section); (2) the authoritative corrections are committed (done by the v1.1.19 documentation commit, subject to its bounded consistency check); (3) downstream alignment is complete or explicitly registered (`-52`, not complete); (4) the revised A note is approved (not done); (5) the plan's A and B rows and Definition of Done match the corrected contract (done in v1.1.19). The gap therefore stays **open**. **Status of criterion (2) at v1.1.20: NOT SATISFIED** (the "done" in criterion (2) refers only to the commit of the corrections; the consistency check is not accepted). `architecture.md` §49.10 requires an independent bounded consistency check recorded in this section; two reports are recorded below as evidence only and the required human disposition is pending.

**Independent consistency-check records (recorded in v1.1.20, retained unchanged in v1.1.21; EAIOC-DELIVERY-03). The two reports are evidence only; recording them is not a disposition of criterion (2), which stays NOT SATISFIED pending the human disposition described below.** This is the record that `architecture.md` §49.10 refers to as "recorded in `docs/execution-plan.md` v1.1.19 §19.2.9": after a version bump that reference is intended to be read as this section as amended by v1.1.20 and v1.1.21; `architecture.md` itself still names v1.1.19 and is not edited. Two read-only reports on the v1.1.19 correction commit `a432a32ab6408c61186da3bd5feb84e033afd7d7` (parent `9fa58f8d91960fa85b42caf4599e5b131bc27bcf`; nine files, +833/−80, authored 2026-10-26, trailer `Co-Authored-By: Claude Sonnet 5.5`) are recorded separately below. They are evidence only. They are not averaged into one result, neither is a human acceptance, and neither is recorded as satisfying criterion (2). Both reports exist as session transcripts; their full text is not stored in the repository, so this record carries the verdicts, scope, limits and findings.

**AWO-06-G (recorded).**
- *Role and provenance:* `eaioc-code-verifier`, fresh subagent context started at the main session's direction (the task prompt in the session transcript carried an explicit authorization statement from the human; that authorization is not recorded in the repository); read-only; model setting `inherit` (taken from the agent definition, not stated in the report), which by inference resolves to the session model, the same identifier as the co-author trailer of `a432a32` (the resolved model was not independently verified); run 2026-11-01 (session date). The launching session supplied the candidate list R-a to R-j, drawn from earlier reports, and the Verifier tested those and found N-1 to N-6 on its own.
- *Basis:* HEAD `8913101575fdfe6a2832282416fe8beffc0a13b8`, plan v1.1.19, the `a432a32` content.
- *Evidence limitation:* a documentation-to-documentation consistency check of six documents (`architecture.md`, `interfaces.md`, `conventions.md`, `edge-cases.md`, `security.md`, `cache-strategy.md`) against claims (a)–(n). `optimization-catalog.md`, root `CLAUDE.md` and `execution-plan.md` were not checked to the same depth. No code or tests.
- *Technical verdict:* **PASS WITH DOCUMENTED GAPS.** No substantive contradiction was demonstrated; this is not a clean PASS and not a finding that the correction is correct.
- *Criterion (2) result:* **UNABLE TO DETERMINE.**

**AWO-06-I (recorded).**
- *Role and provenance:* `eaioc-code-verifier`, fresh subagent context started at the human's request as relayed in the session transcript (not recorded in the repository); read-only; self-reported model `claude-opus-5-5`, which differs from the Sonnet 5.5 credited on the `a432a32` trailer (the resolved model could not be verified independently); run 2026-11-04 (local 18:13–18:21). **Model-level independence only:** the agent was primed with the candidate list, had no memory of AWO-06-G, and the same model family authored the commit.
- *Coverage:* all 101 hunks of `a432a32` were read (architecture 7, interfaces 40, conventions 11, edge-cases 9, security 10, cache-strategy 3, optimization-catalog 3, execution-plan 13, `CLAUDE.md` 5). Four hunks (`CV1`, `CV6`, `E1`, `E9`) were read but not cross-checked. The depth AWO-06-G reached is unknown to this agent. §49.10 rows 1 and 5 were examined: both **SUPPORTED WITH QUALIFICATIONS** (upstream, "organization" appears only in spend-governance scopes, so whether the elaborations are new requirements is a human decision; the 80 deleted lines left every identifier present at HEAD, but no full semantic re-read of `architecture.md` §1–48 or `interfaces.md` §28–44 was done).
- *Technical verdict:* **NOT CONFORMANT AS A WHOLE — CONSISTENCY GAPS FOUND.** No `SOURCE-CONFLICT` and no contradiction with the Problem Statement or Engineering Specification was found.
- *Evidence verdict:* **INCOMPLETE.** Remaining limits: (1) "bounded" and "whole correction" are undefined in §49.10 and here; (2) AWO-06-G's depth is unverifiable; (3) the Engineering Specification, scenario matrix and traceability were examined only for row 1; (4) no full semantic re-read of unchanged architecture §1–48 or interfaces §28–44; (5) independence is model-level only; (6) no check record existed in the repository before this section (S-1).
- *Criterion (2) result:* **NOT SATISFIED.**

**Corrections AWO-06-I made to earlier reports.** R-d was mislabelled: the `edge-cases.md` lines earlier attributed to `EC-028` (around L1297/L1304 and L1411/L1418) belong to `EC-031` (Semantic Cache Authorization Bypass) and `EC-034` (Cached Tool Result Returned After Permission Change); the key omission is real but sits in edge cases `a432a32` did not touch, and `EC-028` item 1's key minimum is prompt-cache-specific. For R-e, the `T0.x` text is present at the parent commit, so it is pre-existing drift; what `a432a32` newly creates is a divergence between `conventions.md` §16.2 and `interfaces.md` §22.2. The stale `security.md` Final Report lines are L736 ("15 entries") and L742 ("Source-gap count: 4").

**Disposition of criterion (2) at v1.1.20.** **Criterion (2) remains OPEN and NOT SATISFIED.** AWO-06-G ended UNABLE TO DETERMINE on a six-document scope; AWO-06-I found consistency gaps over all hunks and an INCOMPLETE evidence record. The required human disposition is still pending: whether the two reports together can meet "bounded consistency check" (with "bounded" and "whole correction" defined), whether the independence standard is adopted, and whether the class-1 consistency issues must be corrected first. No human disposition is recorded, and criterion (2) is not treated as satisfied, partially satisfied or waived. `SOURCE-GAP-EXECPLAN-45` and `SOURCE-GAP-EXECPLAN-52` remain **OPEN**; nothing is closed, reclassified or declared non-blocking by this record, and `EXE-P1.1.A` (revised note unapproved; the `9fa58f8` approval does not carry over) and `EXE-P1.1.B` (blocked) are unchanged.

**Findings from the two reports, reconciled with existing gaps (association only).** No new gap ID is created and no finding is closed. "Association" records the existing gap the finding most clearly belongs to; where ownership is uncertain the finding is retained as **PENDING FINDING** and not forced into a gap. Classes are AWO-06-I's (1 direct inconsistency, 2 unresolved dependency, 3 pre-existing drift, 4 human decision, 5 covered by another gap). Whether any finding is corrected is a separate human-directed document pass, not part of this amendment.

| Finding | Content | AWO-06-I class | Association (recorded) | Origin and reports |
|---|---|---|---|---|
| R-a | `interfaces.md` §27.1 lists Memory and Audit (and policy) scope as `tenant_id` only versus the pair in TS-10; `-52` registers only the cache row | 1 (cache part 5) | `-52` for the cache row as registered; the memory, policy and audit rows are a **PENDING FINDING** (nearest `-48`, `-49`, `-51`) | Candidate supplied by the launching session; confirmed by AWO-06-G (not a demonstrated contradiction) and by AWO-06-I (class shown) |
| R-b | `CacheEntry` cited as `interfaces.md` §6.2 (`edge-cases.md`, `cache-strategy.md`); it is §6.3 | 1 | `-52` (alignment, informational) | Candidate supplied by the launching session; confirmed by AWO-06-G (not a demonstrated contradiction) and by AWO-06-I (class shown) |
| R-c | `CacheLookupRequest`/`CacheStore.lookup` carry no `organization_id` or scope | 2, 3 | `-51` (TS-10 catch-all) | Candidate supplied by the launching session; confirmed by AWO-06-G (not a demonstrated contradiction) and by AWO-06-I (class shown) |
| R-d | Semantic-cache and tool-result key omissions of organization, in `EC-031`/`EC-034` (**not** `EC-028`, corrected above), while `cache-strategy.md` L119 says the `EC-028` minimum includes organization but its templates do not | 3 (5 under `-52`) | `-52` | Candidate supplied by the launching session; confirmed by AWO-06-G (not a demonstrated contradiction) and by AWO-06-I (class shown); attribution corrected by AWO-06-I |
| R-e | Residual `T0.x` labels in `interfaces.md` and `optimization-catalog.md`; `CONTRA-EXECPLAN-03`'s "resolved at source" covers `conventions.md` only; `conventions.md` §16.2 now diverges from `interfaces.md` §22.2 | 3 (1 for the new divergence) | `-52`; the `CONTRA-EXECPLAN-03` status is unchanged | Candidate supplied by the launching session; confirmed by AWO-06-G (not a demonstrated contradiction) and by AWO-06-I (class shown) |
| R-f | "G1–G9" while no G8 was issued (§19.2.9) | 1, wording | `-52` (informational) | Candidate supplied by the launching session; confirmed by AWO-06-G (not a demonstrated contradiction) and by AWO-06-I (class shown) |
| R-g | Edge-case severity totals stated 52/130, counted 55/127/35/5; error pre-dates `a432a32` | 3 | `-52` | Candidate supplied by the launching session; confirmed by AWO-06-G (not a demonstrated contradiction) and by AWO-06-I (class shown) |
| R-h | `architecture.md` L17 "6/6 PASSED" counts a self-check | 1 | **PENDING FINDING** (relevant to criterion (2)) | Candidate supplied by the launching session; confirmed by AWO-06-G (not a demonstrated contradiction) and by AWO-06-I (class shown) |
| R-i | §2.3 "Isolation boundary" versus "Policy scope" wording | 3 | `-52` (informational) | Candidate supplied by the launching session; confirmed by AWO-06-G (not a demonstrated contradiction) and by AWO-06-I (class shown) |
| R-j | §22.2 table lacks the in-table isolation qualifier TS-8 states | 1, minor | `-52` (informational) | Candidate supplied by the launching session; confirmed by AWO-06-G (not a demonstrated contradiction) and by AWO-06-I (class shown) |
| N-1 | `MemoryRetrievalRequest.organization_id` "must equal the explicit `scope` input", but `MemoryStore.retrieve` takes no `scope` | 1, 2 (5 under `-48`) | `-51` (nearest `-48`) | Found by AWO-06-G; re-confirmed by AWO-06-I (class shown) |
| N-2 | TS-3 `scope` not propagated to `ContextIntegrityGate.validate`, `ContextExpansionController.request_expansion`, `StaleResultProtection` checks, `ExecutionStateManager.apply_mutation` | 2 (1 for §42.11) | `-51` | Found by AWO-06-G; re-confirmed by AWO-06-I (class shown) |
| N-3 | `security.md` Final Report stale ("15 entries", "4 gaps, all non-blocking") | 1 | `-52` | Found by AWO-06-G; re-confirmed by AWO-06-I (class shown) |
| N-4 | `conventions.md` §13.2 mirrors five of the seven §27.2 prohibitions | 1, minor | `-52` | Found by AWO-06-G; re-confirmed by AWO-06-I (class shown) |
| N-5 | Strength of the "do not restore the original" rule differs ("never" / "not by default" / "explicit human decision") | 1, 4 | **PENDING FINDING** (human decision; related `-53`). Fuller wording comparison: §19.2.11–§19.2.13 | Found by AWO-06-G; re-confirmed by AWO-06-I (class shown) |
| N-6 | `ContextItem` §5.1 members "REQUIRED" versus §27.3 mechanisms "PROPOSED" | 4 | **DECIDED (v1.1.31, 2026-12-02): contract adopted in part, forward-looking; not implemented (§19.2.10).** Coverage questions remain open (§19.2.13). History, superseded: the disposition recorded at v1.1.20 was "**PENDING FINDING** (human decision on contract adoption; no gap)" | Found by AWO-06-G; re-confirmed by AWO-06-I (class shown) |
| S-1 | The §49.10 pointer says the check is recorded in §19.2.9; no record existed | 1 | Addressed in form by this record; disposition still pending (criterion (2)) | Found by AWO-06-I |
| S-2 | `InvalidationResult` registered NONCONFORMANT but defined nowhere (and `ChangeEvent` undefined, unregistered) | 1 | `-51` | Found by AWO-06-I |
| S-3 | The `TECH-019` batching row "rejected as a whole" extends §27.3 beyond TS-3's operation list | 4 (inference) | **PENDING FINDING** (human decision; nearest `-53`) | Found by AWO-06-I |
| S-4 | `conventions.md` L169 points to §13.11, which does not mention the `t0_normalization` directory | 1, minor | `-52` | Found by AWO-06-I |
| S-5 | Per-item pair verification cannot detect a foreign item returned by a misconfigured store; isolation there rests on `check_data_access` | 2, 4 (inference) | **PENDING FINDING** (coverage limit; nearest `-53`, `-47`) | Found by AWO-06-I |
| S-6 | `observability.md` is affected by §27.4 and §23.4 but is not listed in `-52` | 5 | `-52` | Found by AWO-06-I |
| S-7 | The `interfaces.md` 1.4.0 changelog overstates which schemas carry the pair and omits §5.7 | 1, informational | `-52` | Found by AWO-06-I |
| S-8 | `EC-218`–`EC-221` and `security.md` name none of the proposed event types | 2 | `-49` (proposed event types) | Found by AWO-06-I |
| C5 | `security.md` Matrix 2 "Tenant leakage" maps only to `SC-014`, not updated for the pair | 1 | `-52` | Found by AWO-06-I |

**Conditions before `EXE-P1.1.B` is eligible:** §19.2.5 (i)–(iv); a fresh passing `mvn clean test` at B's start; a working tree clean apart from `.vscode/settings.json`; and a separate explicit `Execute EXE-P1.1.B`. B is limited to the typed foundation and its approved tests; its constructor validation implements no tenant-isolation enforcement. *Recorded at v1.1.32 (§19.2.11):* B may not implement `ContextItem` identity-pair creation or blank-value validation before the platform-wide validation-alignment decision (DC-5) is recorded. *[v1.1.34: whether `Execute EXE-P1.1.B` is invalid until then, or B may start and end `BLOCKED`, is not decided (§19.2.12). Whether closure of `SOURCE-GAP-EXECPLAN-45` criterion (2) is a further condition of this list is open (§19.2.13); B stays blocked.]*

**Unchanged.** `SOURCE-GAP-EXECPLAN-44` (the `AHD-X-2` mapping; D3 scope), `SOURCE-GAP-EXECPLAN-40` (composition root) and `-43` are not closed or narrowed by this section.

##### R2 — Criterion (2) correction and independent assessment standard: human-approved decision (2026-12-03; recorded at v1.1.36)

**Approval record.**

| Item | Recorded |
|---|---|
| Decision ID | R2 — SOURCE-GAP-EXECPLAN-45 Criterion 2 Correction and Independent Assessment Standard |
| Approved version | R2-AMENDMENT-06 |
| Approval status | **HUMAN-APPROVED** |
| Approval date | 2026-12-03 |
| Approval source | The human owner's approval, supplied as a **pasted approval block** in the Claude Code session `8f1ee304-f785-481b-81b3-d697d151ab94`. It was not a separately typed normal message. The drafting assistant had suggested a typed message and accepted the pasted block as the human owner's approval |
| Approved content SHA-256 | `bf8c66543bac29af505928260472f2b313a8f4d24c140abf0836f9f2e8209767` |
| Approval scope | The complete R2 text below, including C-2, C-3, all carried-forward defaults and all eight additional provisions |
| Recording authority | The human owner's separate instruction `RECORD-APPROVED-R2` of 2026-12-03 (also session text), for recording only |

**The approval block, as supplied:**

> I approve R2 — SOURCE-GAP-EXECPLAN-45 Criterion 2 Correction and Independent Assessment Standard, as presented in R2-AMENDMENT-06.
>
> I accept C-2 and C-3, the carried-forward defaults, the Class A/B/C/D classification rules, the G9 treatment, and the Phase 1/Phase 2 independent assessment procedure.
>
> This approval applies only to the R2 decision. It does not authorize repository recording, safe-mode validation, implementation, EXE-P1.1.A approval, or EXE-P1.1.B execution. Criterion 2 remains NOT SATISFIED until its stated acceptance conditions are independently met and explicitly accepted.

The block approves the text as presented and does not name the eight additional provisions one by one. The recording instruction states that the approval scope includes them.

**Provisions covered by the scope statement** (an index; the approved text governs):

- *Carried-forward defaults:* read but not checked is not assessed (§3.6.2); unrelated changes may be grouped (§3.5.6); dispositioned unexamined material can coexist with a pass as a stated limit (§7e); known non-frozen findings do not block automatically (§6.4); out-of-scope safety issues need a disposition (§6.6); the contract set is the seven documents (§3.3); the assessment waits for a safe-mode test (§2.3).
- *Eight additional provisions:* the definition of a finding in the original correction set (§3.5.1); "responds to" judged by effect (§3.5.3); candidate discovery (§3.5.6); assessor eligibility re-check (§2.1.5); Phase 1 context fixed at `a432a32` (§2.2.3); Phase 2 repository-history access (§2.4); screening of changes after the endpoint (§3.5.6); a disposition never excuses an omission (§7e).

**Explicit non-effects.**

| Item | Recorded state |
|---|---|
| Repository recording | This record records R2. No commit or push is authorized by it |
| Safe-mode validation | Not authorized |
| Implementation | Not authorized |
| `EXE-P1.1.A` | Not approved |
| `EXE-P1.1.B` | Blocked and not authorized |
| N-5 restore rule | Undecided |
| Criterion 2 | **NOT SATISFIED** |
| `SOURCE-GAP-EXECPLAN-45` | **OPEN** |

**Criterion 2 distinction.** R2 approval establishes the acceptance standard for Criterion 2. It does not satisfy Criterion 2. Criterion 2 remains NOT SATISFIED until every approved acceptance condition is independently established, evidenced and explicitly accepted by the human owner. R2 approval does not close `SOURCE-GAP-EXECPLAN-45` or any other source gap.

**Relation to earlier text (retained, not edited).** Earlier passages that record the criterion (2) standard or disposition as pending, including the v1.1.20 disposition paragraph above and open decision 6 of §19.2.12, are kept as written. R2 §1, §2 and §5 now answer, as to the standard only, the three matters that paragraph names. No result has been assessed or accepted, so the disposition of criterion (2) stays open and this record closes no open decision about it. The five closure criteria, decision G9, and the `EXE-P1.1.A` and `EXE-P1.1.B` rules and conditions are unchanged.

**Reading the approved text.** It is reproduced as approved. Its "PROPOSED — AWAITING EXPLICIT HUMAN APPROVAL" status line, its note that C-2 and C-3 were not yet approved, and the "repository recording" entry in its §10 describe the text as presented and the effect of the approval itself; the approval record above gives the approval status, and the separate instruction gives the recording authority. Section numbers inside the block are R2's own, except where they name this plan (§19.2.x) or another document.

**Approved text (verbatim).** The fence keeps the text's headings out of this plan's heading structure. The SHA-256 above is of the block content: UTF-8, LF line endings, one final newline, fence lines excluded.

~~~~markdown
# R2 — SOURCE-GAP-EXECPLAN-45 Criterion 2 Correction and Independent Assessment Standard

**Status:** PROPOSED — AWAITING EXPLICIT HUMAN APPROVAL
**Effect:** sets the evidence and acceptance standard for Criterion 2 only. It changes none of the five `-45` closure criteria and adds no sixth.
**Note:** C-2 and C-3 mark two recommended positions that are not yet approved. Approving this decision as written adopts them.

### 1. Historical reports
AWO-06-G and AWO-06-I are retained as historical evidence and are **not accepted** as satisfying Criterion 2. Criterion 2 remains **NOT SATISFIED**. Neither report is discarded or reclassified as passing.

### 2. Independent assessment

**2.1 Assessor**
1. Has not authored `a432a32` or any correction in scope.
2. Uses a model identifier different from every identifier used to author `a432a32` or any correction in scope.
3. Works in a separately launched session, not a subagent of a correction-authoring session.
4. Has its role, model identifier (checked against session metadata) and context recorded.
5. Items 1 and 2 are re-checked once later changes are classified. An assessor found to be ineligible against a class A change cannot verify it.

**2.2 Phase 1: independent contract examination**

*Supplied, and nothing else:*
1. The seven contract documents (§3.3) as they stand at `a432a32`.
2. The diff of those seven files from parent `9fa58f8` to `a432a32` (83 of the 101 hunks), as a plain file.
3. Only the technical context strictly necessary to understand them: their `9fa58f8` versions and, where a hunk cites them, the Problem Statement or Engineering Specification as at `a432a32`. Each item is listed with the reason.

*Not supplied:*

4. `docs/execution-plan.md` and `CLAUDE.md`, in any version.
5. AWO-06-G, AWO-06-I, the frozen baseline, finding IDs, classifications or descriptions, later check records and assessment conclusions.
6. Author explanations outside the seven documents, Git history and commit messages. Later correction diffs.

*Conduct:*

7. **(C-2)** Text inside the seven documents is supplied unredacted, including changelogs and statements about why the correction was made. The assessor records this exposure and treats those statements as claims to check, not as evidence.
8. The launch prompt names no candidate finding and states no expected conclusion. It includes neither §4 nor §5 of this decision.
9. The assessor has access to the supplied copy only. No repository, project instructions or memory is loaded.
10. A statement that depends on withheld material is recorded as deferred to Phase 2, not assumed.
11. All context and files supplied are recorded with fingerprints, including anything loaded automatically.
12. Findings are written, saved outside the repository and fixed by SHA-256 before Phase 2.
13. Any unavoidable exposure is disclosed with its effect on independence.

Phase 1 material is not the assessment scope. §3 governs scope.

**2.3 Isolation prerequisite**
Safe-mode options appear in the CLI help but **have not been tested**. The exact invocation and its context isolation must be validated in a separate, explicitly authorized task that is not an assessment, before this procedure is relied on.

**2.4 Phase 2: history-informed reconciliation**

*Supplied only after Phase 1 findings are fixed:* the complete nine-file `a432a32` correction set; `docs/execution-plan.md` and `CLAUDE.md` with their historical and later changes; AWO-06-G and AWO-06-I; the frozen baseline; the S-1 check record introduced by `b4f1140`; other later assessment and decision records; and read-only access to a copy of the repository history from `a432a32` to the assessment endpoint, with the included uncommitted changes. Any list of changes or candidates prepared by someone else is an aid only and does not replace the assessor's own discovery.

The assessor:
1. Verifies every frozen finding against the source documents.
2. Reconciles Phase 1 findings with historical findings.
3. Assesses governance and plan consistency, including the 18 hunks not supplied in Phase 1.
4. Discovers, classifies and assesses later changes (§3.5).
5. Verifies the N-5 record (§5A).
6. Records new findings, disagreements, limitations and exclusions.
7. States for each result whether it comes from independent examination or history-informed reconciliation. Phase 1 findings are not rewritten.

**2.5 General**
The assessment is described as **partially blind**, never blind. A different model or fresh context does not by itself establish independence. No earlier conclusion, author explanation or passing test replaces checking the source documents.

### 3. Scope

**3.1 Whole correction.** Every hunk of `a432a32` (against parent `9fa58f8`) and every later change made to correct a finding in that correction set. The `a432a32` set of 9 files and 101 hunks, counted with zero context lines (`git show -U0`), is the **fixed original baseline**. Later class A changes are **additional** to it; they never replace or narrow it. "Correction scope" elsewhere in this decision means this whole correction.

**3.2 Original correction files.** All nine files changed by `a432a32` are in scope, in three categories:

| Category | Files | Treatment |
|---|---|---|
| Contract documents | `docs/architecture.md`, `docs/interfaces.md`, `docs/conventions.md`, `docs/edge-cases.md`, `docs/security.md`, `docs/cache-strategy.md`, `docs/optimization-catalog.md` | Every hunk assessed, with relevant cross-document relationships |
| Plan and governance | `docs/execution-plan.md` | Every hunk assessed for correctness and consistency with the contract documents |
| Supporting and instruction | `CLAUDE.md` | Every hunk inspected for its effect on the correction and the governance process |

The last two are **not** contract documents. Their inclusion does not widen the contract set.

**3.3 Contract documents.** The seven files listed first. They are what correction hunks and cross-document relationships are assessed against. This list defines assessment scope; it does not define the reach of G9 (§8).

**3.4 Bounded assessment.** The whole correction, checked against the contract documents it touches and the relevant cross-document relationships, and, for a class A change, the contract or requirement it is verified against.

**3.5 Later changes**

**3.5.1 Effect, not location.** A later change is classified by what it actually does. Where it is located decides neither that it is a correction nor that it is not. Mentioning a finding, sitting near a correction or sharing its commit does not make a change a correction.

A **finding in the original correction set** means any identifiable finding about that correction: frozen, other historical, or new.

**3.5.2 Classes**

| Class | Meaning | Treatment |
|---|---|---|
| **A. Substantive correction** | All four conditions of 3.5.3 | In the whole correction (3.5.4) |
| **B. Governance or decision record** | Records a decision, status, approval, disposition, check or conclusion, states that an issue was addressed, or points to evidence, without itself making a substantive correction | Reconciled in Phase 2; checked against the contract and the actual human decision. It may be evidence for a correction; it is never proof that one occurred |
| **C. Supporting or administrative** | Updates pointers, versions, instructions or other supporting information without changing substantive behavior or requirements | Listed and assessed for actual effect; material impact is reported |
| **D. Uncertain** | Whether it substantively resolves a finding, or what its effect is, cannot be established | 3.5.7 |

**3.5.3 Conditions for class A**, in any file, inside or outside the original nine. All must be established:
1. It responds to an identifiable finding in the original correction set. It does so by acting on what the finding is about; a stated intention is neither required nor sufficient.
2. It substantively repairs, completes, replaces or resolves the content or behavior implicated by that finding. **(C-3)** This includes content other than contract content, such as a plan or governance requirement that the finding concerns.
3. The change itself makes the correction. Reporting, recording or asserting resolution is not enough.
4. The relationship between the change and the finding is evidenced.

A change outside the original nine files is not class A merely because it is later or related in subject.

**3.5.4 Treatment of class A.** For each:
1. Every specific relevant file and hunk is included in the whole-correction assessment.
2. The finding it addresses is identified.
3. Its substantive effect is explained.
4. The contract or requirement it is verified against is identified.
5. Commit and hunk are recorded, or file SHA-256 and location if uncommitted.
6. It is checked for any document or requirement that still contradicts it.
7. The assessor verifies that it actually resolves the finding, not merely that the status changed.

A class A change that does not fully resolve its finding stays in scope, and the finding stays open.

**3.5.5 Mixed changes.** Where one commit, file change or hunk contains different kinds of change, each separable unit is classified on its own. A class B or C part does not downgrade a class A part, and a class A part does not turn unrelated parts into corrections.

**3.5.6 Discovering candidates**

The aim is to find changes that address findings in the original correction set, not to review all later work. Finding IDs and keywords are aids only. A keyword match is not evidence of class A, and the absence of a keyword is not evidence that a change is unrelated.

1. **Fix the endpoint.** Record the assessment commit, branch, the uncommitted changes included with the SHA-256 of each such file, anything left out and why, and the exact comparison range from `a432a32`. Changes made after the endpoint and before acceptance are inventoried and screened the same way.
2. **Inventory every change.** List every file added, modified, deleted, renamed or moved, anywhere in the repository, with its change type. Use both the endpoint comparison and the commit-by-commit history, since a comparison of two points hides changes made and later reversed or moved.
3. **Inspect changes, not keywords.** Each inventory entry is examined by its changes or accounted for under item 6 or 7. Consider added lines, removed lines, moved or renamed content, interfaces and signatures, operations and data flow, validation, authorization and tenant-scope enforcement, requirements, prerequisites and dependencies, and behavior that could resolve or conceal an original finding.
4. **Trace each finding.** For each original finding, including one raised during the assessment, identify the affected requirement, contract section, interface or operation, expected behavior, failure or recovery condition and dependency. Then look through the inventory for changes that could address it, whether or not they name it and whatever their file name or wording. Record where was looked and what was found.
5. **Examine candidates.** For each, read the complete relevant change and enough surrounding source to establish its actual effect. Test the four conditions of 3.5.3 and classify it A to D with evidence. Every later change to the nine files is also classified, whether or not it is a candidate. Record any later change that supersedes or rewords it.
6. **Group unrelated changes.** Changes may be grouped only when they are demonstrably unrelated to every original finding they could reasonably affect. Each group lists its members, the property relied on and how it was checked. Outside the nine files they need no class, no full contract audit, and do not expand the scope. The inventory and rationale stay visible.
7. **Handle incomplete examination.** Where a file, change or behavior cannot be examined enough to rule out a substantive correction, it is not called unrelated. Identify it, explain why, and classify a potential candidate as D. A human disposition is required before any acceptance claim that depends on it or could be affected by it.
8. **Report coverage.** State totals by change type; files examined; groups with rationale; candidates; classes and evidence; changes not fully examined; search and tracing methods; coverage limits; and any claim the evidence cannot establish. Report "none identified", never "none exists", where the search does not establish absence.

**3.5.7 Class D.** The assessor reports **UNABLE TO DETERMINE** and states the missing evidence, without assuming A or B. A human disposition is required before any acceptance claim that depends on it or that it could affect.

**3.5.8 S-1.** The check record introduced by `b4f1140` is a specific reconciliation item. The record does not by itself show that the contract issue was corrected. The assessor reports separately: the original finding; any actual substantive correction; the record's "addressed in form" statement; and whether the underlying issue is demonstrably resolved. "Addressed in form" is not a verified correction.

**3.6 Inventory and acceptance.**
1. The assessor provides a file-level inventory with the complete list of files and hunks examined, and what each hunk was checked against. It shows the original baseline and the later class A changes separately.
2. A hunk that was only read, and not checked, is reported as not assessed.
3. Every hunk of `a432a32`, and every hunk or unit classified A, is relevant and may not be excluded.
4. Each material exclusion, such as an unchanged document section or a check not performed, is listed and explained.
5. **Criterion 2 cannot be established if any relevant correction hunk is omitted from the assessment.**

This clarifies the evidence standard for Criterion 2. It adds no closure criterion to `SOURCE-GAP-EXECPLAN-45`.

### 4. Frozen baseline

**4.1 Provenance**
- AWO-06-I's five-class labels used a key **supplied by its task prompt**. The report gives no test for "direct". This decision does not treat the key as an engineering definition.
- The baseline is **16 finding IDs that the current plan marks class 1, wholly or partly, selected by the human owner**. They are not all independently confirmed as class 1 by AWO-06-I.
- Historical labels are not changed.

These historical labels are unrelated to the A to D classes of §3.5.

**4.2 Baseline and frozen scope**

*Labelled class 1 by AWO-06-I, included whole (9):* R-b, R-f, R-h, R-j, N-3, N-4, S-1, S-4, S-7.

*Labelled partly class 1, included in part (4):*
- **R-a:** the `interfaces.md` §27.1 memory, policy and audit rows only. The cache row (class 5) is excluded.
- **R-e:** only the new divergence between `conventions.md` §16.2 and `interfaces.md` §22.2.
- **N-1:** only the missing `scope` input on `MemoryStore.retrieve`, although `MemoryRetrievalRequest.organization_id` must equal it.
- **N-2:** only the missing `scope` input on `validate_cache_hit` and `validate_subagent_result` (§42.11). `validate_resume_items` has `scope` and is excluded.

*Mixed labels, not separated by the report, included whole (2):*
- **N-5:** classes 1 and 4.
- **S-2:** classes 1 and 3.

*Class 1 in the plan only (1):*
- **C5:** AWO-06-I did not label it class 1. Its corresponding report row is classed "Omission".

**4.3 Associated observations outside the frozen scope**
These are kept in the historical record, are not classified class 1 by this decision, are not dismissed, and may be treated as resolved only once their ownership, classification and disposition are recorded:
- **N-1:** TS-3's operation list omits §16; the register's "Storage-time resolved scope" has no carrier; `store()` has no `scope` input. The report says "(5) under `-48`" without saying which observation it means. The plan's association with `-51` (nearest `-48`) does not settle this.
- **R-a:** the Telemetry row and the §27.2 memory bullet, which the report also mentions.
- **R-e:** the residual `T0.x` labels (class 3).
- **N-2:** the operations outside §42.11.

The baseline is a starting point, not a limit on what may be found.

### 5. Treatment of frozen findings
1. Each needs a **verified correction** or an **explicit human-approved disposition**.
2. A verified correction is one checked against the source documents by an assessor meeting §2.
3. A disposition names the finding, what is decided and where it is tracked.
4. "Addressed in form" is not a verified correction.
5. **N-5's restore rule must be decided, recorded, aligned and verified under §5A** before Criterion 2 can pass.

### 5A. N-5 restore-rule evidence

**5A.1 Question.** Which restoration formulation governs: after a context operation fails a tenant-scope or isolation check, may the original context ever be restored, for which originals, and on whose authority? The differing wordings are listed in plan §19.2.12 and §19.2.13; neither list claims to be exhaustive. This decision does not answer the question. **It is pending.**

**5A.2 The record must state:**
1. **Question:** the exact question decided, including any change to 5A.1.
2. **Behavior and rationale:** the chosen behavior and why.
3. **Contract and operations:** each affected document, section and operation. Every location in the §19.2.12 and §19.2.13 lists, and any further one found, is marked affected or unaffected with a reason.
4. **Failure, recovery and state:** what happens to the request, the invalid output and the original context; whether any human override exists, who may use it and how it is recorded; and any effect on resume or restore of persisted state, or a statement that there is none.
5. **Boundaries:** whether each of these is inside the decision or left open: the ordinary-failure fallback prerequisites (§19.2.13), the §49.7 "every other optimization fallback" wording (open decision 2), `conventions.md` §13.11 against N-6 (open decision 3), and any other related question found. Each one left open needs the entry in 5A.4.
6. **Consequence:** the resulting correction, or an explicit human-approved disposition that no correction is required, explaining how each differing wording reads consistently with the chosen behavior.
7. **Location:** one dated record in `docs/execution-plan.md` §19.2, linked from the N-5 row in §19.2.9, naming the human decision-maker and the source of the instruction.
8. **Evidence to inspect:** the record, every listed location in its current form, and the commit and hunks of any correction.

**5A.3 Four separate states.** Each needs its own evidence.

| State | Met when |
|---|---|
| Decided | The human owner has explicitly chosen a behavior, in their own instruction |
| Recorded | The record has all eight items of 5A.2 |
| Aligned | The correction is applied at every affected location, or the no-correction disposition accounts for each; and no open question is BLOCKING or UNABLE TO DETERMINE |
| Verified | An assessor meeting §2 has checked the sources against the record and reported the result per location and per open question |

A statement that N-5 was "discussed" or "decided" is not evidence of any later state. A correction made for N-5 is a later change under §3.5, and its G9 applicability is determined under §8.

**5A.4 Open questions**

For each question left open, the record states:
1. The exact unresolved question.
2. The affected contract wording and operations.
3. Why it is left open.
4. Whether the chosen restore behavior can be implemented and enforced without resolving it.
5. Whether it could contradict, weaken, bypass or undermine the chosen behavior.
6. Any interim restriction or fail-closed behavior needed while it is open.
7. The owner and where its resolution is tracked.

A question may remain open **only if both** hold: the human owner explicitly accepts that boundary, and the evidence establishes that it does not undermine the chosen behavior or the safety or correctness of the contract. The assessor reports each as:
- **BOUNDED:** evidence establishes that it does not undermine. It still needs the owner's acceptance.
- **BLOCKING:** it contradicts, weakens, bypasses or undermines.
- **UNABLE TO DETERMINE:** its effect cannot be established.

A BLOCKING or UNABLE TO DETERMINE item needs explicit human disposition. While it keeps that status, N-5 is not aligned or verified and Criterion 2 cannot pass. A disposition alone does not change the status; the question must be resolved or restricted, then re-assessed. "Left open" is not a disposition.

For N-5 and its related questions, this section prevails over §5.1, §6.4 and §6.5.

### 6. Other findings
*These are new rules of this decision, not AWO-06-I rules.*

1. A finding is **new** if it appears in neither AWO report nor in the plan's §19.2.9 record.
2. A new, unresolved inconsistency **within the correction scope** that affects contract correctness or cross-document consistency **blocks** Criterion 2 until it has a verified correction or approved disposition.
3. Other new findings are recorded and classified, or assigned to a gap or human decision. They do not block solely because they are class 4 or 5 or relate to another gap.
4. Known historical findings and observations outside the frozen scope (including R-c, R-d, R-g, R-i, N-6, S-3, S-5, S-6, S-8 and §4.3) do not block automatically. The assessor reports each one's current status. If it concludes that one affects contract correctness or consistency within scope, the human owner must disposition it before accepting the result.
5. Where scope, impact or ownership cannot be determined, the item is reported **UNABLE TO DETERMINE** and the human owner dispositions it before any acceptance claim that depends on it. §5A.4 is stricter for N-5.
6. An issue **outside** the correction scope that could affect the safety or correctness of the planned implementation is reported, not treated as irrelevant. It needs an explicit human disposition before the result is accepted, and the assessor must not claim broader contract completeness.
7. Earlier lists are kept; additions never replace or narrow them.

### 7. Pass condition
Criterion 2 is satisfied only when **all** hold:
- a. Every frozen finding has a verified correction or approved disposition.
- b. No blocking finding under §6 remains unresolved.
- c. Dispositions required by §6.4 to §6.6 are recorded.
- d. N-5's restore rule is decided, recorded, aligned and verified (§5A), with no open question BLOCKING or UNABLE TO DETERMINE and every BOUNDED one accepted.
- e. The assessment covers the **original nine-file, 101-hunk baseline** and **every qualifying later class A change, inside or outside those files**, with no relevant hunk omitted (§3.6). It provides the inventory, the later-change classification and its evidence (§3.5), states exclusions and search limits, and gives enough evidence to determine every frozen finding. **Discovery under §3.5.6 is complete:** every inventory entry is accounted for as examined, grouped with a rationale, or listed as not fully examined with its human disposition; the coverage report is provided; and no claim goes beyond the evidence. A disposition never turns unexamined material into examined material and never excuses an omission under §3.6. UNABLE TO DETERMINE on the assessment, on a frozen finding or on N-5's verification does not satisfy this. Every class D change that a claim depends on, or that could affect it, has a human disposition.
- f. The human owner explicitly accepts the result.
- g. The result, assessor, model identifier, scope, endpoint, inventory, classification, coverage report, findings, dispositions and evidence are recorded in `docs/execution-plan.md` §19.2.9.

No assessor verdict, including PASS, satisfies Criterion 2 by itself.

### 8. G9

**Decision G9, recorded in `docs/execution-plan.md` §19.2.9, controls.** Source quotation as inspected (plan 1.1.35, working tree); it identifies the provision and is not replacement wording:

> If the approved closure or contract changes, the revised `EXE-P1.1.A` note needs a fresh full human approval. The previously approved AP-3–AP-8, DC-2–DC-4, confidence ranges, `compression_ratio` decision and the fixed `ContextItem [REDACTED-CUSTOM]` representation are preserved unless the human changes them.

If this quotation and the plan differ, the plan governs.

1. This decision does not interpret, expand, narrow, replace or supersede G9.
2. **Applicability.** For any change assessed under §3.5, determine whether it changes or may change the approved closure or contract within the meaning of G9. Classification under §3.5 does not itself determine G9 applicability.
3. A class A change does not by that fact make its file a contract document.
4. That a change touches none of the seven documents of §3.3 does not by itself establish that G9 does not apply.
5. **Uncertainty.** Where G9 applicability cannot be established from the authoritative plan wording, report the issue as UNABLE TO DETERMINE and refer it for explicit human interpretation. Do not assume that G9 applies or does not apply. Any approval or execution decision must be made under the existing authoritative plan requirements, not under an assumed interpretation.
6. **Non-effects.** This decision establishes no `EXE-P1.1.A` eligibility or approval and creates no timing or sequencing requirement for it. All existing conditions and approval requirements in the authoritative execution plan remain applicable. This decision neither adds nor removes any such requirement.

### 9. Preserving the historical reports
This is a separate task needing a separate instruction.

### 10. Non-effects
Approving this decision does not: close or reclassify any source gap; satisfy Criterion 2 or 3; resolve the plan–note acceptance conflict (R1), downstream alignment (R3) or DC-5 alignment (R4); decide N-5; approve `EXE-P1.1.A`; make `EXE-P1.1.B` eligible or authorized; or authorize implementation, repository recording, commit or push. Other gates are unchanged.
~~~~

#### 19.2.10 N-6 and DC-5 — human decisions recorded (v1.1.31)

> Refined at v1.1.32 by §19.2.11. Where the two differ, §19.2.11 governs. The v1.1.31 text is kept as history.

**Provenance.** The human owner's instruction of 2026-12-02 approving the refined N-6 and DC-5 decision package (session text, not a repository file). It was preceded by read-only Reviewer and Verifier assessments held only as session reports. This subsection records the decision; it implements nothing.

**N-6 — adopted as binding, forward-looking target requirements:**

| Adopted item | Source |
|---|---|
| The two tenant members of `ContextItem` | `interfaces.md` §5.1 |
| TS-1 trusted resolution | `interfaces.md` §27.3 |
| TS-2 equality | `interfaces.md` §27.3 |
| TS-4 creation-only association | `interfaces.md` §27.3 |
| The TS-5 verification invariant only (below) | `interfaces.md` §27.3 |
| The corresponding fail-closed requirements | `architecture.md` §49.2, §49.4, §49.7 |

**TS-5 — invariant adopted, mechanism deferred.** Adopted:

- Inputs and outputs used in `ContextItem` operations must not be accepted with missing, mixed or mismatched tenant identity pairs.
- Identity verification must fail closed when the applicable identity cannot be established.
- An operation must not silently infer, repair, normalize or substitute an identity pair.

Not adopted or settled: TS-3's operation-level explicit-scope mechanism, which remains proposed. Scope parameter propagation, operation coverage and signature-level enforcement must be resolved through the relevant design decisions before implementation. The invariant authorizes no implementation to invent a scope-resolution mechanism. TS-5 is therefore **not** fully executable or completely specified.

**Remain proposed (not adopted):** TS-3, TS-6, TS-7, TS-8, TS-9 and TS-10; `interfaces.md` §27.4 (platform security audit capability) and §23.4 (proposed event types).

- *Citation note.* The decision text names "`architecture.md` §27.4" and "§23.4". `architecture.md` has no subsection of either number; the two subsections with those subjects are in `interfaces.md`, and they are recorded here on that reading. Both are exclusions, so the adopted set does not depend on it.
- *Extent of the `architecture.md` item.* The decision adopts "the corresponding fail-closed requirements" of §49.2, §49.4 and §49.7; the rest of §49 is not adopted. The decision does not enumerate the individual statements. Which statements of those subsections correspond, including whether §49.7's `RESTORE_ORIGINAL` clause is among them, is **not decided by this record** and needs the human's confirmation. N-5 (strength of the restore rule) stays open. *[v1.1.32: the `RESTORE_ORIGINAL` question is decided in §19.2.11.]*
- *Cross-reference.* TS-1 refers to TS-8 for rejection. That reference does not mean TS-8 is adopted.

**§1.12 and the TS-10 register.** `interfaces.md` §1.12 continues to refer to the §27.3 register (TS-10). The reference is kept; it does not mean TS-10 is adopted or implemented.

**Effect on documents.** `interfaces.md` and `architecture.md` are not edited; the "PROPOSED CONTRACT" banner of §27.3 is unchanged. This record states what is adopted. It does not withdraw or weaken any other statement of any document. Some content of the rules that remain proposed is also stated as a requirement elsewhere (for example `conventions.md` §13.11 and `architecture.md` §49.3 and §49.8); this decision does not dispose of those statements, and how they stand beside it is not decided here.

**Not retroactive.** The adoption does not apply to already approved P0 code or the existing approved composition root.

**DC-5 — separate decision, not part of N-6.**

- DC-5, as defined in `control_plane/core/ContextEngineFoundation.md` §10.2, is retained as the target blank-value definition for the future `ContextItem` contract.
- It is **not** equivalent to the existing P0 behavior. `ControlPlaneRequest` tests `tenantId` and `organizationId` with Java `String.isBlank()`. The two rules differ on exactly eight code points: U+0085, U+00A0, U+2007 and U+202F (blank under DC-5, not under `isBlank()`), and U+001C, U+001D, U+001E and U+001F (blank under `isBlank()`, not under DC-5). The comparison is recorded in the note §10.2.2.
- P0 validation behavior is not changed.
- **Prerequisite:** an explicit platform-wide validation-alignment decision is required before any implementation unit creates or verifies `ContextItem` identity pairs. That decision has not been made. *[v1.1.34: for the open timing question see §19.2.12.]*
- This record authorizes no implementation of DC-5 and no shared validator.
- *Not decided here:* whether `EXE-P1.1.B`'s type carriage and constructor presence check count as "creating or verifying" identity pairs under that prerequisite. *[v1.1.32: decided in §19.2.11; the prerequisite applies to `EXE-P1.1.B`.]*

**What stays separate.** Contract adoption, implementation, verification, design approval, execution authorization and gap closure are separate events; only the first happened here, and only for the items listed. No identity resolution, item creation, verification, audit, persistence or tenant isolation is implemented. `EXE-P1.1.A` is not approved; the revised note still needs a fresh full `Approve EXE-P1.1.A`. `EXE-P1.1.B` remains blocked, and the "Conditions before `EXE-P1.1.B` is eligible" of §19.2.9 and the unit rows of §19.2.3 are not changed. *[v1.1.32: §19.2.5 and the §19.2.9 conditions paragraph now also record the DC-5 prerequisite (§19.2.11).]* `SOURCE-GAP-EXECPLAN-44`, `-45` and `-46` to `-53` remain open; the criterion (2) disposition of `-45` is still pending.

#### 19.2.11 N-6 and DC-5 — reconciliation (v1.1.32)

**Provenance.** The human owner's further instruction of 2026-12-02 (session text, not a repository file). The N-6 adoption of §19.2.10 is unchanged. This subsection records clarifications; it implements nothing.

**Restore rule and N-5.** N-6 does not adopt, implicitly or otherwise, the specific prohibition on restoring an unverified original (including that clause of `architecture.md` §49.7). The specific `RESTORE_ORIGINAL` rule remains subject to N-5, which stays open. The sources word its strength differently, and none of the formulations is chosen here (*[v1.1.33: the comparison below is incomplete; §19.2.12 completes it and records the status of the rest of the §49.7 sentence.]* *[v1.1.34: §19.2.12 also places `conventions.md` §16.2 under the unqualified form; §19.2.13 adds further wording.]*):

| Formulation | Where |
|---|---|
| Never restore an unverified or mixed original | `interfaces.md` §27.3 TS-8 closing sentence; `architecture.md` §49.7; `conventions.md` §13.11 (related wording also in `conventions.md` §16.2) |
| Not restored by default | `interfaces.md` §27.3 TS-8 table, generated-item row |
| Restoration only with an explicit human decision | `edge-cases.md` `EC-217` |

The corresponding fail-closed requirements of §49.2, §49.4 and §49.7 stay adopted. The decision does not enumerate the individual statements, and no adoption of the rest of §49 is implied. No source wording is changed and no restoration behavior is implemented.

**TS-5 timing.** The source timing of TS-5 is preserved with the adopted invariant: every input item is verified before use, and every generated output item before it is released or persisted (`interfaces.md` §27.3 TS-5). The operation-level scope mechanism (TS-3), including how the resolved scope reaches an operation, remains deferred. TS-5 is still not fully executable or completely specified.

**TS-1 and TS-8.** TS-1 itself states that a missing, unresolvable or unequal identity is rejected before content processing. Its cross-reference to TS-8 remains in the source text. TS-8 remains proposed; the reference does not adopt it, and the adopted requirements are not a complete implementation of TS-8.

**DC-5 prerequisite applies to `EXE-P1.1.B`.** B is expected to construct `ContextItem` and enforce identity-member presence and blank-value validation, so:

- B may not implement `ContextItem` identity-pair creation or blank-value validation before the platform-wide validation-alignment decision is recorded *[v1.1.34: whether `Execute EXE-P1.1.B` is itself invalid until then is not decided, §19.2.12]*;
- B may not independently invent a different blank-value rule;
- P0 validation behavior is unchanged by this record, and nothing here requires P0 to be changed immediately;
- the prerequisite neither approves nor authorizes B. B stays blocked by `SOURCE-GAP-EXECPLAN-45` and every other applicable prerequisite, and still needs a separate human `Execute EXE-P1.1.B`.

**Documentation consistency finding (cross-document) — PENDING FINDING; no gap identifier; not forced into an existing gap.**

1. N-6 selectively adopts specified tenant identity requirements.
2. `conventions.md` §13.11 and `architecture.md` §49.3 and §49.8 contain normative statements related to mechanisms that remain proposed under N-6 (for example explicit scope propagation, `item_id` scoping, and audit).
3. The relationship between those statements and the selectively adopted contract is not yet fully reconciled.
4. Their normative wording is unchanged.
5. Before an implementation unit relies on those requirements, the applicable owner and implementation contract must be reconciled.
6. This finding does not adopt any related proposed mechanism.
7. This finding does not close `SOURCE-GAP-EXECPLAN-44` or `-45`.

**Status.** `EXE-P1.1.A` is not approved. `EXE-P1.1.B` is blocked. `SOURCE-GAP-EXECPLAN-44`, `-45` and `-46` to `-53` remain open. N-5 is unresolved. No implementation or execution authorization occurred.

#### 19.2.12 N-5 / N-6 / DC-5 — precision correction (v1.1.33)

**Provenance.** The human owner's instruction of 2026-12-02 for a documentation-only precision pass (session text, not a repository file). No approved decision of §19.2.10 or §19.2.11 changes.

**Restore-rule wording (N-5, open) — completes the §19.2.11 comparison.** The wording differs in strength and in scope. No formulation is chosen.

| Wording | Where |
|---|---|
| Never, qualified: an unverified or mixed (mixed-tenant) original | `interfaces.md` §27.3 TS-8 closing sentence; `architecture.md` §49.7; `conventions.md` §13.11 (isolation paragraph) |
| Never, or "no", without that qualification | `security.md` §28 `SC-016` ("`RESTORE_ORIGINAL` never applies"), §16 ("Tenant Isolation") and the Matrix 5 tenant-scope row; `conventions.md` §16.2 ("never applies to an isolation violation") and the §13.11 anti-pattern list; `edge-cases.md` `EC-214` and `EC-216`; the "Never" rows of the TS-8 table, each for its own stated condition |
| Not restored by default | `interfaces.md` §27.3 TS-8 table, generated-item row |
| Restoration after an output violation only with an explicit human decision | `edge-cases.md` `EC-217` |

`SC-016` concerns the same `RESTORE_ORIGINAL` behavior but does not carry the "unverified or mixed original" qualification. Its trigger covers every input item and every generated item, so it also reaches the generated-item case that the TS-8 row words as "not by default" and `EC-217` words as allowing an explicit human decision. The list records the places inspected and is not claimed to be exhaustive. No source document is changed.

**`architecture.md` §49.7, "every other optimization fallback".** The sentence, which follows the statement that an isolation violation "is a security failure and fails closed", reads: "`RESTORE_ORIGINAL` and every other optimization fallback never apply to an unverified or mixed original context." The N-6 decision adopts the corresponding fail-closed requirements of §49.2, §49.4 and §49.7 and did not enumerate individual statements. Three separate matters:

| Matter | Status |
|---|---|
| The partial N-6 adoption | Approved and unchanged |
| Whether "every other optimization fallback never appl[ies]" is among the corresponding requirements | **Unresolved**: neither adopted nor excluded by this record; a human decision is required |
| The `RESTORE_ORIGINAL` part of the same sentence | Not adopted through N-6; subject to N-5 (§19.2.11) |

The same non-enumeration applies to the other statements of those three subsections. N-6 is not extended to the rest of §49.

**Related wording and the cross-document finding.** `security.md` `SC-016` states a restoration prohibition and a per-item verification control. It is recorded in the N-5 comparison above; the §19.2.11 finding and its seven points are unchanged.

**DC-5 timing — not decided.** Whether `Execute EXE-P1.1.B` is invalid until the platform-wide alignment decision is recorded, or B may start and must then end `BLOCKED` before the affected implementation, is open. The placement of the prerequisite sentence under §19.2.5 and in the §19.2.9 conditions does not decide it.

**Open human decisions.**

| # | Decision |
|---|---|
| 1 | N-5: which restoration formulation governs |
| 2 | Which statements of `architecture.md` §49.2, §49.4 and §49.7 are "corresponding fail-closed requirements", including the "every other optimization fallback" wording |
| 3 | How `conventions.md` §13.11 and `architecture.md` §49.3 and §49.8 stand beside the partial N-6 adoption |
| 4 | DC-5 timing (above) |
| 5 | The platform-wide validation-alignment decision itself |
| 6 | The disposition of `SOURCE-GAP-EXECPLAN-45` criterion (2) |

*[v1.1.34: the list is extended by decisions 7 and 8 in §19.2.13.]*

**Status.** `EXE-P1.1.A` is not approved. `EXE-P1.1.B` is blocked. `SOURCE-GAP-EXECPLAN-44`, `-45` and `-46` to `-53` remain open. Nothing is implemented, no tenant isolation is claimed, and no approval or execution authorization occurred.

#### 19.2.13 N-5 / N-6 / DC-5 — consistency correction (v1.1.34)

**Provenance.** The human owner's instruction of 2026-12-02 for a final bounded documentation consistency pass (session text, not a repository file). It answers low findings of read-only Reviewer and Verifier subagent assessments of v1.1.33, held only as session reports. No approved decision of §19.2.10 or §19.2.11 changes. No source document is edited.

**Correction and assessment rounds within v1.1.34** *(added at v1.1.35)*. Both assessors were Claude subagents (`eaioc-code-reviewer`, `eaioc-code-verifier`), not external auditors; their reports are held only as session reports. In order:

1. *Initial correction pass* (the Provenance above). Fingerprints (SHA-256): design note `202510c92bf7047812f681d7cd851c3cf91a429fe4cf938f7ed7cf7ac28752d8`; this plan `0d3cd0233e4c662ad803f287c8274fc0f23a19b38b369877fcaf55a2d22820f9`; `CLAUDE.md` `01b0651ca3824daf0c06038220c3aa95c61548671433b2790c1492ece842f3fc`.
2. *First assessment*, of those fingerprints: Reviewer PASS WITH REQUIRED FOLLOW-UP (no material, 1 moderate, 5 low); Verifier CONFORMANT WITH DOCUMENTED GAPS (no material, 2 moderate, 6 low).
3. *Subsequent corrections*, still within version 1.1.34, answering the moderate findings and several low ones. Fingerprints: design note `91d09350432b815a3015542a7fb167888dce3e7b000e9915525ea14a86501408`; this plan `1452cb77cdfc83ef9ba7b86c860e9c50c11a8499ad6be0b1b050642e6f0d313b`; `CLAUDE.md` unchanged.
4. *Second assessment*, of the fingerprints of step 3: Reviewer PASS (no material or moderate; 2 low); Verifier CONFORMANT WITH DOCUMENTED GAPS (no material or moderate; low only).

Neither assessment covers any later text, including v1.1.35.

**N-5 comparison, additions to §19.2.12 (no formulation chosen, N-5 open, list not claimed exhaustive).**

| Kind | Wording | Source |
|---|---|---|
| Default-qualified, then a sentence with no qualifier of its own | "Not by default. The original is not restored" | `interfaces.md` §27.3 TS-8, generated-item row |
| Prerequisite for an ordinary-failure fallback | "may apply **only** when the context has already passed every applicable TS-5 check" ("Permitted under that condition only") | `interfaces.md` §27.3 TS-8, last row |
| Same kind | "only when the context has already passed every applicable isolation check" | `architecture.md` §49.7 |
| Same kind | "only to a context that has already passed every applicable scope check" | `conventions.md` §13.11 |
| Same kind | "only on a context that has already passed tenant-scope verification" | `conventions.md` §16.2, T1.x row |
| Recorded human decision (not a source contract) | "no restoration of the original by default"; `RESTORE_ORIGINAL` "never applies to an unverified or mixed original"; ordinary-failure fallback "only on a context that already passed every applicable isolation check" | §19.2.9, G6 |

Whether "The original is not restored" only restates "Not by default" or is an unqualified prohibition is not decided. The prerequisite wordings concern an ordinary optimization failure, not an isolation violation, and their four differently worded conditions are not treated as equivalent. A text search found no wording in `security.md` or `edge-cases.md` that conditions a fallback on passing a TS-5, isolation or scope check. Both do state other preconditions for fallback: `security.md` §3 ("The request must already be authorized and policy-compliant") and `EC-114` (failure after security, authorization and policy are established). Other related wording, not classified here: `security.md` §3 (fall back to the "unoptimized/original representation") and §29 Algorithm I ("restore to last known-safe state"); `interfaces.md` §22.2 (`RESTORE_ORIGINAL`, fail-open, for pruning, compression and deduplication, with no condition in those rows). The §49.7 prerequisite sentence quoted in the table ("only when the context has already passed every applicable isolation check") is subject to the same non-enumeration as the rest of §49.7 (§19.2.12). *[v1.1.35: this reference clarified.]*

**`conventions.md` §13.11.** Its isolation paragraph says "`RESTORE_ORIGINAL` and every optimization fallback never apply when the original context is unverified or mixed-tenant", followed by the ordinary-failure prerequisite above; its anti-pattern list separately names "using `RESTORE_ORIGINAL` for an isolation violation", unqualified. What these sentences say does not depend on how the differently worded §49.7 sentence ("every other optimization fallback") is classified, although §13.11 cites ARCH §49 and INTF §27.3 as traceability. Whether §13.11 is adopted, superseded, narrowed or excluded by N-6 is **not decided**; the §19.2.11 cross-document finding stays pending, and its recorded examples do not name these fallback sentences.

**TS-5, two source sentences.** The TS-5 row also reads: "A collection containing one failing item fails as a whole. Merging items whose pairs differ is rejected." The adopted invariant (§19.2.10) restates neither. Its "must not be accepted with missing, mixed or mismatched tenant identity pairs" bears on both but does not say that the whole collection fails or mention merging. Related wording exists in adopted TS-4(a) (a derived item's pair comes from the common verified pair of its inputs, which states no merge rejection), in `architecture.md` §49.4 and §49.7 (statements not enumerated), in TS-8 (proposed), in the TS-7 derived-items row (proposed: "inputs with different pairs are rejected") and in `EC-216`. Two recorded human decisions of §19.2.9 also state these behaviors: **G2** ("reject a merge of different pairs") and **G6** (a mixed collection "rejects the request with no partial result"). They authorize documentation only, are not adopted contract, and how they bear on the 2026-12-02 partial adoption is part of this open decision. Inclusion in the adopted invariant is an **open human decision**; no implementation may infer either behavior as adopted from the current wording, and neither is excluded by this record. The TS-5 timing of §19.2.11 and the deferred TS-3 mechanism are unchanged.

**`SOURCE-GAP-EXECPLAN-45` criterion (2) and `EXE-P1.1.B`.** The plan is not consistent in what it names:
- §19.2.2, §19.2.11 and §38 say the open gap keeps B blocked (the §19.2.9 heading states both that the gap remains open and that B remains blocked); criterion (2) is one of its closure criteria and is NOT SATISFIED;
- §19.2.4 item 6 ends a unit `BLOCKED` on an unmet §19.2.5 precondition or "any unresolved blocking gap (for `EXE-P1.1.B`, in particular the unmet §19.2.5 conditions tied to `SOURCE-GAP-EXECPLAN-45`, §19.2.9)";
- the §19.2.5 conditions (i)–(iv), the §19.2.9 list "Conditions before `EXE-P1.1.B` is eligible" and the §19.2.3 B row name neither closure of the gap nor criterion (2).

Whether closure of criterion (2) is itself an explicit condition of B is **not decided**. B's existing blocked status is unchanged.

**Item 6 and DC-5 timing.** The DC-5 prerequisite sentence is in §19.2.5, which §19.2.4 item 6 refers to. Neither that item nor the placement decides the DC-5 timing question of §19.2.12. The §19.2.3 `EXE-P1.1.B` row, which lists the blank-rejection tests, is left unchanged (unit rows are not edited by this record); read it with §19.2.5 and §19.2.12.

**§13.11 and §19.2.10.** §19.2.10 records that the decision does not withdraw or weaken any other statement of any document, and that how such statements stand beside the adoption is not decided.

**Open human decisions** (the six of §19.2.12, unchanged, plus):

| # | Decision |
|---|---|
| 7 | Whether closure of `SOURCE-GAP-EXECPLAN-45` criterion (2) is an explicit `EXE-P1.1.B` eligibility condition |
| 8 | Whether the two further TS-5 behaviors above are included in the adopted TS-5 invariant |

These eight concern this record; other open items stay where they are recorded (design note §12; §19.2.9 findings table; §38).

**Status.** `EXE-P1.1.A` is not approved. `EXE-P1.1.B` is blocked. `SOURCE-GAP-EXECPLAN-44`, `-45` and `-46` to `-53` remain open; no gap identifier is created and no status changed. Nothing is implemented, no tenant isolation is claimed, and no approval or execution authorization occurred.

#### 19.2.14 Low-finding cleanup (v1.1.35)

**Provenance.** The human owner's further instruction of 2026-12-02 for a final low-finding cleanup (session text, not a repository file), answering the low findings of the second v1.1.34 assessment (§19.2.13, step 4).

**Changes.** (1) §19.2.13 and design note §0.4 record the two v1.1.34 correction and assessment rounds. (2) The §49.7 reference in §19.2.13 now names the prerequisite sentence. (3) Design note §12 separates the cross-document consistency finding from the open question about the `conventions.md` §13.11 fallback sentences. (4) Navigation pointers to the DC-5 prerequisite are added beside §19.2.2 and §19.2.3; no unit row is edited. (5) Current version pointers are updated.

**Unchanged.** The partial N-6 adoption, the DC-5 definition and prerequisite, every authorization condition and the eight open decisions (1–6 of §19.2.12; 7–8 of §19.2.13) are unchanged and none is resolved. `EXE-P1.1.A` is not approved. `EXE-P1.1.B` is blocked. `SOURCE-GAP-EXECPLAN-44`, `-45` and `-46` to `-53` remain open. No implementation, approval or execution authorization occurred.

**Assessment rounds of v1.1.35.** Both assessors were Claude subagents (`eaioc-code-reviewer`, `eaioc-code-verifier`), not external auditors; their reports are held only as session reports.

1. *First assessment*, of: design note `ed94555032ecbdf94ee843f0f16c887b97a051ecfeec436c345873c3be07db58`; this plan `ad655aad2406e8710b3b490e297a65a077bf0873300c6df114ab064c3fd248c7`; `CLAUDE.md` `3d9c959d5ceab2fed51110c5847cab47bdd53aaf6db8d08d587efb6df80775d2`. Reviewer PASS (no material or moderate; 3 low); Verifier CONFORMANT WITH DOCUMENTED GAPS (no material or moderate; 3 low).
2. *Subsequent corrections*, within version 1.1.35: the §19.2.3 pointer now names identity-pair creation as well as blank-value validation; two earlier in-place edits are marked; the design note's line 5 punctuation, §0.4 wording and §14 open-item summary are corrected.

That assessment does not cover the step 2 text. Any assessment of it is recorded outside this document.

## 20. P2 Execution Plan

Same disposition as §19 — cites `implementation-plan.md` §10 (Model Routing exemplar, remaining P2 sequencing table) unmodified. P2's own gate (`conventions.md` §25: validation matrix + quality baseline per model) additionally requires a per-model quality baseline that cannot exist before P0's harness and at least one P1 technique are validated.

## 21. P3 Execution Plan

Same disposition — cites `implementation-plan.md` §11 (sequencing table only, no full-lifecycle exemplar in that document either) unmodified, including that document's own honestly-recorded `SOURCE-GAP-IMPL-01` (three §36 P3 item names with no dedicated `TECH-NNN` ID).

## 22. P4 Execution Plan

Same disposition — cites `implementation-plan.md` §12 (Shadow/A-B/Continuous-Learning and Adaptive-Depth exemplars, remaining P4 sequencing table grouped by dependency cluster) unmodified. P4 items require accumulated P1–P3 validation history, per that document's own stated tier objective — nothing in this execution slice produces that history.

## 23. P5 Execution Plan

Same disposition — cites `implementation-plan.md` §13's own explicit ownership-boundary statement unmodified: P5 capability elaboration remains `inference-optimization.md`'s (its 11 `INFOPT-NNN` entries, detection/routing/negotiation/measurement only, never infrastructure implementation per H17/H18). This document adds no P5 content beyond restating that P5 requires an actual inference-serving layer to exist and be negotiable first — external to the Control Plane, out of scope for any Mode B session this document's P0 plan could trigger.

---

## 24. Security Implementation

None of the six in-scope P0 capabilities implements a `GSP-NNN` governance component itself (SGE/DGE/TMG/HAG/CIS remain entirely out of this slice's build scope — they are cross-cutting infrastructure `implementation-plan.md` §5's own principle 2 places outside the P0–P5 tiering). What this slice *does* implement is each capability's own Sub-phase E disposition (§18.4–18.9) consistent with `security.md`'s central invariant (§2 of that document, cited): no optimization or execution decision may weaken, bypass, or silently reinterpret a security requirement. Fail-open/fail-closed is stated explicitly per capability, never left implicit.

## 25. Tenant Isolation

Mandatory from Capability 1's first line of code (root `CLAUDE.md` rule 4; `implementation-plan.md` §8.1, restated: "there is no add-tenant-scoping-later step"). Verified per capability: Capability 1's ledger and Capability 2's `EvaluationRun` records are the two stateful surfaces in this slice and both carry `tenant_id` as the first namespace component (§12); Capabilities 3, 4, 5, 6 are stateless transformation stages that do not themselves persist tenant-keyed data but must not leak one tenant's context into another's request path — validated by each capability's own Sub-phase E test.

## 26. Observability Implementation

No full telemetry backend is stood up in this slice (§6, row 7; `SOURCE-GAP-EXECPLAN-01`, §38). Every capability's Sub-phase D uses a minimal interim sink — structured log output citing `observability.md`'s already-named metrics/fields — sufficient to satisfy each capability's own "cite, do not invent a competing metric name" discipline without requiring ADR-0004's eventual backend selection.

## 27. Benchmarking

Owned substantively by Capability 2 (§18.5). No other in-scope capability performs benchmarking itself; each is a *subject* the harness will eventually measure once P1+ techniques exist to compare against.

## 28. Quality Evaluation

No `QG-NNN` dimension is actively gated by any of the six in-scope capabilities at P0 scope — each capability's own Sub-phase F states `NOT APPLICABLE` with a specific reason (§18.4–18.9), consistent with `quality-gates.md`'s own scope: the ten quality dimensions gate *optimization techniques*, and P0's six capabilities are foundational substrate, not optimization techniques themselves (`implementation-plan.md` §8, restated).

## 29. Failure/Recovery/Reconciliation

Per capability, per §18.4–18.9's Sub-phase H entries: fail-open for ordinary optimization-adjacent behavior (e.g., Prompt Assembler's cache-stable-prefix ordering), fail-closed where continuing would bypass a mandatory constraint (ledger unverifiable-cost exclusion, security-classified-content preservation in both Prompt Assembler and Output Controls, validation-claim integrity in Capabilities 2 and 6). **HD-CG-P0.3-01:** a Sanitizer *normalization* failure is *not* a fail-closed case — T1.1 normalization is fail-open RESTORE_ORIGINAL (`conventions.md` §16.2). A token-counter failure is neither fail-open RESTORE_ORIGINAL nor a request rejection: at the T1.1 contract boundary it produces no `SanitizerOutput` (HD-CG-P0.3-18, `interfaces.md` §44.4), and the pipeline then applies the EC-114 stage-level fallback, continuing with the pre-stage representation without rejecting the request (HD-CG-P0.3-19; three classes: normalization → RESTORE_ORIGINAL; counter → no contract result; pipeline → EC-114). **Scope note (2026-10-06):** the pipeline-level EC-114 continuation is owned by the pipeline composition layer, which does not exist in P0 yet; EXE-P0.3.B implements the T1.1 stage contract only and does not claim the pipeline continuation; screening-unavailable CIS behaviour is fail-closed but is a separate component outside this slice. No capability in this slice touches ESM/CVM/WVM reconciliation directly — that remains entirely out of scope (§46's Dynamic Execution components are not part of this execution slice).

## 30. Performance Engineering

No performance target is asserted as a production fact (root `CLAUDE.md` rule 5). §17's Baseline-vs-EAIOC measurement is the mechanism by which this slice's own added latency/token overhead becomes visible, once built — not before.

## 31. Testing Strategy

Per capability (§18.4–18.9): unit tests (correctness), failure-path/negative tests (the specific failure-mode column), and integration tests at Sub-phase C. No scenario-test or security-test infrastructure beyond each capability's own Sub-phase E/G entries exists in this slice — full scenario/security test suites (`scenario-matrix.md`-driven, `security.md`-driven) are P1+ territory once real optimization techniques exist to validate against. Contract validation against `interfaces.md`'s schemas happens at every capability's Sub-phase A. No CI platform is invented (ADR-0003 remains `PROPOSED`) — §6 row 12 records GitHub Actions as a pragmatic interim runner for these tests, not an ADR acceptance.

## 32. Docker/Compose

Proposed for the proving-lab reference environment (§16) only, not for any individual capability's own build — §6, row 10.

## 33. Kubernetes/Helm

Deferred past this execution slice — §6, row 11; Deployment Evolution Stage 4, restated from the brainstorm's own phasing (`docs/scratch/EAIOC_Tech_Stack_Brainstorming_Conversation.txt` §31).

## 34. CI/CD

Per §6 row 12 and §31: a pragmatic, low-risk, reversible interim GitHub Actions pipeline running each capability's own Sub-phase-level tests, explicitly not an ADR-0003 acceptance. `implementation-plan.md` §16's 8-step gate progression is cited as the eventual target shape; this slice's own six capabilities exercise steps 1–2 (static/contract validation, unit tests) fully, step 3 (security/governance tests) via each Sub-phase E, and steps 4–8 only partially or not at all (no `quality-gates.md`/`scenario-matrix.md`/`eval.md`-driven test suite exists yet for foundational, non-technique capabilities, consistent with §28's finding).

## 35. Configuration/Secrets

No secret-bearing configuration is introduced by any of the six in-scope capabilities — none calls a live provider, external service, or credential-bearing system in this slice (§6, rows 8/13; §14). Context Policy's configuration (Capability 4) is the one configuration-bearing surface in this slice and carries no secret material.

## 36. Data Migration/Versioning

Not applicable — no durable store exists yet in this slice (§6, rows 2–3; §12's in-memory reference stores). Migration/versioning becomes relevant only once ADR-0001/0002 are accepted and a real backing store is adopted, outside this document's scope to plan.

## 37. Rollback

Per capability, at the code level: each Sub-phase that produces implementation changes is one git commit (Mode B's own git discipline, cited from the companion execution prompt; a genuinely `NOT APPLICABLE` sub-phase has no commit and therefore nothing to revert — §18.16); remediation units (§18.14) are likewise one commit each and individually revertible; a failed sub-phase's changes are reverted via ordinary git revert of that single commit, never a broader rollback, since no sub-phase's commit depends on an uncommitted state from a later sub-phase. At the data level: no durable data exists yet to roll back (§36). The Capability Gate itself has no implementation commit and therefore nothing to revert (§18.10) — a failed or blocked Gate means promotion to the next capability is denied until the blocking condition is addressed, not a code rollback; no special "gate commit" or "gate rollback" mechanism exists or is needed.

## 38. Source-Gap Register

This document's own scoped gap series, `SOURCE-GAP-EXECPLAN-NN`, distinct from every upstream/sibling document's own series:

*(v1.0.11: the register rows below are retained unmodified as history. Where a "Status update v1.0.11" row exists for a gap ID in the "Status updates (v1.0.11)" table after the register, it governs that row's "Blocking?" column; search the gap ID to find both the original row and its current status.)*

| Gap ID | Description | Origin | Impact | Blocking? |
|---|---|---|---|---|
| `SOURCE-GAP-EXECPLAN-01` | No interim telemetry sink is documented anywhere upstream for any capability's Sub-phase D beyond "cite `observability.md`'s already-named metrics" — this mirrors `SOURCE-GAP-IRG-02`'s finding for the Observability P0 item itself, but applies to all six in-scope capabilities' own Sub-phase D, not only the Observability item | This document's own re-verification while writing §18/§26 | Non-blocking — this document proposes a minimal structured-log interim sink (§26) as a reasonable, low-risk default, consistent with `ADR-0001`'s own "interim reference implementation" pattern | No |
| `SOURCE-GAP-EXECPLAN-02` | Two of the six in-scope capabilities (Context Policy, Output Controls) have no exact package-leaf match in `conventions.md` §2.1's tree (§9) | This document's own module-boundary verification | Non-blocking — proposed placements given, explicitly flagged for confirmation at each capability's own Sub-phase A rather than assumed final | No |
| `SOURCE-GAP-EXECPLAN-03` | No dedicated `SCN-*` scenario was found isolating Sanitizer, Context Policy, Prompt Assembler, or Output Controls specifically, beyond the cross-cutting `EC-077`/security-adjacent citations already recorded elsewhere in the corpus | This document's own targeted search while writing §18 | Non-blocking — recorded honestly per capability (§18.6–18.9's Sub-phase G entries), not force-fit to an adjacent scenario | No |
| `SOURCE-GAP-EXECPLAN-04` | *(added v1.0.4)* Shared-core-foundation ownership gap: through v1.0.3, `core/interfaces/`/`core/schemas/`/`core/errors/` were assigned to Capability 1 only in a header Preconditions field, never in any executable unit row, while Capabilities 2 and 3 assumed they existed. No executed unit produced them, so `INTF-030`'s `ControlPlaneRequest`/`OptimizationPlan` parameter types had no realization when `EXE-P0.2.B` was invoked. This is an execution-plan ownership gap, not an upstream-corpus gap — `interfaces.md` defines all three types | Exposed by the first `Execute EXE-P0.2.B` (stopped on precondition, no code written) | **Plan side resolved in v1.0.4** — ownership assigned to `EXE-P0.1.A` (§18.13) and a hard guard added (§18.15). **Implementation side open** until remediation units `REM-P0.1.A-01`/`-02` (§18.14.2) are AI-verified and human-approved | **Yes** — for `EXE-P0.2.B` and `EXE-P0.3.B` only, until remediation closes; no other unit or capability gate is blocked by it beyond Capability 1's own Gate review, which must see the remediation complete. *(v1.0.6 status: implementation side closed by `REM-P0.1.A-01`/`-02`, approved; final confirmation at the Capability 1 Gate)* |
| `SOURCE-GAP-EXECPLAN-05` | *(added v1.0.6)* 22 canonical §27.1 members of `CostLedgerEntry` have no type established by any authoritative source (`interfaces.md` §28.1 OD-28.1-A): five `cache` counters, five `model` members, three `tools` call counters, all five `workflow` members, `performance.ttft_ms`, and three `quality` members. `conventions.md` §3.6/§5.2 cover only token counts, monetary/savings amounts, scores and `latency_ms` | Exposed by the AC-005 contract reconciliation (D-4) | Plan side resolved: typed `SOURCE-UNRESOLVED`, not invented. Each type needs an explicit human decision in `REM-P0.1.B-01`, followed by a user-directed `interfaces.md` correction | ~~Yes~~ → **RESOLVED (v1.0.7)** by the explicit human-operator decisions HD-1 to HD-4 in `REM-P0.1.B-01`, promoted into `interfaces.md` §28.1 / `conventions.md` §14.1 by DB-2 (§18.14.5); no longer blocks `REM-P0.1.B-02` |
| `SOURCE-GAP-EXECPLAN-06` | *(added v1.0.6)* No authoritative source states whether a `null` "where available" value (`model.reasoning_tokens`, `cost.tool`; PS §8, SPEC §18.1) makes a ledger entry "incomplete" for `conventions.md` §14.1's `unverified` rule (`interfaces.md` §28.1 OD-28.1-B) | Exposed by the AC-005 contract reconciliation (D-3) | Recorded as an open decision; neither behavior may be assumed | ~~Yes~~ → **RESOLVED (v1.0.7)** by the explicit human-operator decisions HD-1 to HD-4 in `REM-P0.1.B-01`, promoted into `interfaces.md` §28.1 / `conventions.md` §14.1 by DB-2 (§18.14.5); no longer blocks `REM-P0.1.B-02` |
| `SOURCE-GAP-EXECPLAN-07` | *(added v1.0.8)* No authoritative source maps any `EvaluationRun` baseline measurement field (`baseline_cost`, `latency_ms_baseline`, `quality_score_baseline`, `task_success_baseline`, `cache_hit_rate`, `tokens_avoided_by_cache`) to a field of an existing measurement source, and no request-to-measurement retrieval contract exists. `CostLedgerEntry` (INTF-047) has same-looking fields but no declared mapping; `CostLedgerStore` reads only by `(tenant_id, entry_id)`; the Observability P0 item and any latency read path are outside this slice (`SOURCE-GAP-IRG-02`) | `EXE-P0.2.B` design-gap analysis; HQ-1 (§18.14.6) | `run_baseline()` cannot obtain any baseline measurement at P0 | **Blocking** for `EXE-P0.2.B`. *(v1.0.10: remediation unit `REM-P0.2.B-01` assigned, §18.14.7 — not started; gap still **OPEN**. Closure requires a subsequent user-directed source-contract correction)* |
| `SOURCE-GAP-EXECPLAN-08` | *(added v1.0.8)* INTF-030 makes only the four `*_optimized` fields nullable. No source defines BASELINE-only values for the non-nullable comparison-dependent fields (`gross_savings`, `optimizer_overhead`, `net_savings`, `net_savings_pct`, `quality_delta`, `latency_delta_ms`, `regression_detected`, `regression_dimensions`). `EvaluationRun` has no `verified` representation, so the ledger's DB-1/HD-4 placeholder policy cannot apply (HQ-2) | `EXE-P0.2.B` design-gap analysis; HQ-2 (§18.14.6) | A complete, correctly-typed BASELINE `EvaluationRun` cannot be constructed honestly | **Blocking** for `EXE-P0.2.B`. *(v1.0.10: remediation unit `REM-P0.2.B-01` assigned, §18.14.7 — not started; gap still **OPEN**. Closure requires a subsequent user-directed source-contract correction)* |
| `SOURCE-GAP-EXECPLAN-09` | *(added v1.0.8)* A standalone `EvaluationRun` carries no `tenant_id`. Tenant scoping is by store key (§12), but `compare()` receiving two runs cannot itself verify they belong to the same tenant (`conventions.md` §13.2) | `EXE-P0.2.B` Code Architect assessment | Relevant only once `compare()` is realized (HQ-4) | Non-blocking for `EXE-P0.2.B` |
| `SOURCE-GAP-EXECPLAN-10` | *(added v1.0.11)* `interfaces.md` §18 keeps `compare(baseline: EvaluationRun, optimized: EvaluationRun)` as documented forward contract (the fallback `compare(baselineRecord, EvaluationRun)` was not chosen), while `run_baseline()` now returns `BaselineEvaluationRecord`. Reconciling the two is deferred until an optimized execution path exists | Operator decision (2026-09-25); `interfaces.md` §18 | None at P0 (`compare()` is not exercised, HQ-4) | Open — non-blocking |
| `SOURCE-GAP-EXECPLAN-11` | *(added v1.0.11)* No source defines a producer for `quality_score_baseline`/`task_success_baseline`; the ledger's six `quality.*` members are different measures and also have no producer (`quality-gates.md` has none; the names occur only in declarations). The P0 baseline record excludes both fields | Operator decision D-D; HQ-2; `eval.md` §16/§21/§25; design note §3 | No quality or task-success baseline exists at P0 | Open — non-blocking for `EXE-P0.2.B`; open for any live quality baseline |
| `SOURCE-GAP-EXECPLAN-12` | *(added v1.0.11)* No source defines what value, if any, a non-nullable §27.1 member may hold in a `verified = true` entry when it is inapplicable (rather than unmeasurable) on an unoptimized Path A run: HD-1 legitimizes a measured zero for counters only, and HD-4/DB-1 tie `verified = false` to unmeasurable members | `interfaces.md` §28.1 (HD-1, HD-4, DB-1) | A `verified = true` Path A entry may not be attainable at P0 | Open — non-blocking for `EXE-P0.2.B`; blocks a live producer (`REM-P0.2.B-03`) |
| `SOURCE-GAP-EXECPLAN-13` | *(added v1.0.11)* The representation and error class of `run_baseline()`'s no-measurement outcome are not defined: INTF-030's return type is non-null and `interfaces.md` §25.2 gives OPT series-to-class mappings but no enumerated codes | HQ-2; `eval.md` §37; `interfaces.md` §25 | The failure-path test of `EXE-P0.2.B` needs an observable outcome | Deferred decision — to be resolved or escalated at `EXE-P0.2.B`'s pre-flight; no error code may be invented |
| `SOURCE-GAP-EXECPLAN-14` | *(added v1.0.11)* `verified` is defined in prose (`interfaces.md` §28.1; `conventions.md` §14.1 item 4) and realized in the Java `CostLedgerEntry` ("One field beyond INTF-047's literal list"), but is absent from the INTF-047 schema block. Adding it is not authorized by this correction | `interfaces.md` §28.1; `CostLedgerEntry.java` | Consumers of the schema block see no carrier | Open — non-blocking |
| `SOURCE-GAP-EXECPLAN-15` | *(added v1.0.11)* No unit defines the Path A capture mechanism or proving-lab placement (§3, §16; §6 row 10: Docker Compose is "Not required by any individual capability's own Minimal Implementation"), and the plan §17 comparison of Path B's overhead against Path A's baseline has no representation at P0. Assigned to the design of `REM-P0.2.B-03`. Also recorded here (INFERRED by the drafter, not an operator decision): INTF-047 has no Path A / Path B discriminator, so under the one-entry rule (`interfaces.md` §18) a Path A and a Path B entry for one request cannot both be present under the same `(tenant_id, request_id)` and still yield a measurement, and a later capability that ledgers baseline and optimized runs under one `request_id` (HQ-6, `eval.md` §15) would need a distinguishing field (a required-field addition, a MAJOR change under §24.1) | Plan §3, §16, §17; design note §2 | No live Path A measurement exists (deferred at Gate P0.2, §18.10) | Open — non-blocking for `EXE-P0.2.B` |
| `SOURCE-GAP-EXECPLAN-16` | *(added v1.1.2, HD-CG-P0.3-02)* No authoritative source defines a T1.1-specific input/output interface contract for the Sanitizer. `interfaces.md` §37.1 has no T1.1 mapping, and `architecture.md` §11.1 states the outputs (sanitized input; pre- and post-sanitization token counts) in prose only. `EXE-P0.3.A` requires the T1.1 normalization/token-count contract to be consumed without invention. | `architecture.md` §11.1; `interfaces.md` §37.1; `control_plane/pipeline/t1_context/sanitizer/SanitizerContract.md` §2 and §8 | Blocks `EXE-P0.3.B`, which needs concrete input/output types. Non-blocking for `EXE-P0.3.A`, which is committed (`e4519d7`), `AI VERIFIED — CONTINUING`, and not individually approved | Open — BLOCKING for `EXE-P0.3.B` |
| `SOURCE-GAP-EXECPLAN-17` | *(added v1.1.2, HD-CG-P0.3-02)* `optimization-catalog.md` `TECH-001` cites `INTF-001` as the T1.1 interface, but `INTF-001` is `ControlPlaneRequest` (`interfaces.md` §2), not a T1.1-specific contract. | `optimization-catalog.md` `TECH-001` (Governing Component and Traceability rows); `interfaces.md` §2, §37.1 | Documentation/source-traceability gap. Does not authorize any invented semantics. Requires correction in its owning document (`optimization-catalog.md`); not corrected in this step | Open — non-blocking for `EXE-P0.3.A`; blocks `EXE-P0.3.B` only through `SOURCE-GAP-EXECPLAN-16` |
| `SOURCE-GAP-EXECPLAN-18` | *(added v1.1.2, HD-CG-P0.3-10)* No source defined T1.1 behaviour when `ControlPlaneRequest.user_input == null` (skip, reject, or empty input). `interfaces.md` §2.1 makes `user_input` `string | null`, REQUIRED only for non-batch requests; `architecture.md` §11.1 is silent. | `interfaces.md` §2.1, §44.4; `architecture.md` §11.1 | Previously blocked `EXE-P0.3.B`. **Partially resolved (HD-CG-P0.3-10):** T1.1 is not invoked for null input; it does not convert null to empty text or define a new error code; the request is rejected or handled at the request-validation boundary before T1.1 | Partially resolved: the non-invocation and no-conversion rules are decided; the exact response at the request-validation boundary is not specified by HD-CG-P0.3-10 and remains an open human decision (`interfaces.md` §44.4). Still counted as a gap for `EXE-P0.3.B` |
| `SOURCE-GAP-EXECPLAN-19` | *(added v1.1.2 reconciliation, HD-CG-P0.3-11)* EC-014 requires `content_type = CODE` for code routing. The selected P0 input carrier, `ControlPlaneRequest.user_input`, has no authoritative `content_type` field, so EC-014's routing condition has no P0 carrier. No field, wrapper or routing semantics is invented. | `edge-cases.md` EC-014; `interfaces.md` §2.1, §44.4 | Open. Non-blocking for T1.1 unless a specific implementation step requires EC-014 routing | Open — non-blocking |
| `SOURCE-GAP-EXECPLAN-20` | *(added v1.1.2 reconciliation, HD-CG-P0.3-10 and the RESTORE_ORIGINAL metric decision)* No frozen source names a metric for the generic T1.1 RESTORE_ORIGINAL fallback. The only cited fallback counter, `sanitizer.code_sanitizer_fallback_count`, is EC-014's code-path metric. | `architecture.md` §30; `conventions.md` §16.2; `edge-cases.md` EC-014; `optimization-catalog.md` TECH-001; `interfaces.md` §44.4 | Documented gap. No metric name is invented. The `EXE-P0.3.B` failure-path wording refers to "EC-014 (superseded: the authorized structured WARNING is used, HD-CG-P0.3-15)" and must be re-checked when B is authorized | Open — non-blocking |

**Status updates (v1.1.2).** *(Additive; the register rows above are history.)*

| Gap ID | Status update (v1.1.2, HD-CG-P0.3-08) |
|---|---|
| `SOURCE-GAP-EXECPLAN-16` | **NARROWED — still OPEN, BLOCKING for `EXE-P0.3.B`.** `interfaces.md` §44 (INTF-072, v1.3.0) now defines the T1.1 input (`ControlPlaneRequest.user_input`, HD-CG-P0.3-05), the output shape (`sanitized_input`, `token_count_pre`, `token_count_post`, `counter`), and the counting rule (HD-CG-P0.3-06). The remaining open item is the **values** of `TokenCounterIdentity.counter_id` and `counter_version`: no frozen source names the Control-Plane local tokenizer (`interfaces.md` §44.4). Also open, recorded as an implication: EC-014's `content_type` routing has no P0 carrier under HD-CG-P0.3-05. |
| `SOURCE-GAP-EXECPLAN-17` | **RESOLVED AT SOURCE (v1.1.2).** `optimization-catalog.md` `TECH-001` now cites INTF-072 (`interfaces.md` §44) for T1.1; the INTF-001 citation is retained only as the `user_input` carrier. Nothing was invented for T1.1 beyond the cited decisions. |
| `SOURCE-GAP-EXECPLAN-16` | **RESOLVED AT CONTRACT LEVEL (v1.1.2 reconciliation, HD-CG-P0.3-09). Supersedes the narrowed status above.** `interfaces.md` §44 (INTF-072) defines the T1.1 input, output and counting shape, and HD-CG-P0.3-09 supplies the concrete counter (`counter_id` `JTOKKIT_CL100K_BASE`, `counter_version` `1.1.0`). No counter value is left open. This does not authorize `EXE-P0.3.B`. |
| `SOURCE-GAP-EXECPLAN-18` | **PARTIALLY RESOLVED (v1.1.2 reconciliation, HD-CG-P0.3-10). Supersedes the partial status in the register row above.** Decided: T1.1 is not invoked for null input; no conversion to empty text; no new error code; rejection or handling happens at the request-validation boundary before T1.1. Open: the numeric validation error code. The corpus defines only `OPT-1xxx` (`interfaces.md` §25.2) and no specific code within it; no code is invented. |
| `SOURCE-GAP-EXECPLAN-18` | **NON-BLOCKING for `EXE-P0.3.B` (HD-CG-P0.3-12). Supersedes the blocking wording in the register row above.** The broader request-validation numeric code stays OPEN for future request-validation contract work. T1.1 does not emit the external validation response and does not define that code. No numeric code is invented, and the existing error taxonomy is not modified. |
| `SOURCE-GAP-EXECPLAN-19` | **OPEN and OUT OF SCOPE for `EXE-P0.3.B` (HD-CG-P0.3-13).** EC-014 `content_type` routing is not implemented for B. `ControlPlaneRequest.user_input` is not modified and no wrapper is added. The general T1.1 requirement to preserve code and meaningful syntax remains authoritative (`architecture.md` §11.1). Not resolved. |
| `SOURCE-GAP-EXECPLAN-20` | **RESOLVED AT CONTRACT LEVEL FOR P0 (HD-CG-P0.3-15). Supersedes the non-blocking-gap wording above.** RESTORE_ORIGINAL fallback is recorded as exactly one structured WARNING with `event_type = SANITIZER_FALLBACK_RESTORE_ORIGINAL` under the existing logging conventions (`interfaces.md` §44.5). No new metric and no new persistent record type. Does not depend on EC-014. |
| `SOURCE-GAP-EXECPLAN-21` | *(added v1.1.2 reconciliation, found by the Architect review of the pre-B authorization step)* The normalization transforms that `architecture.md` §11.1 lists in prose have no transform rule in any source: whitespace and formatting normalization, removal of "irrelevant formatting", removal of duplicated content within the input, stripping of "known UI noise" (the list is not enumerated), and Unicode normalization (no normalization form named, NFC or NFKC). A content-aware rule (code versus prose) depends on EC-014's `content_type`, which is out of scope for B (HD-CG-P0.3-13). `interfaces.md` §44 defines the shapes and counting, not the transforms. | `architecture.md` §11.1; `interfaces.md` §44; `execution-plan.md` §18.6 row B | Does not block the D0 no-op realization of `EXE-P0.3.B` (HD-CG-P0.3-16). Earlier text, kept as history: "Blocks `EXE-P0.3.B`: its acceptance ("normalized output ... for a representative input set") cannot be made deterministic without inventing transform semantics, which is forbidden. Not resolved by any decision on record, until HD-CG-P0.3-16 | Open — DEFERRED from P0 implementation (D0, HD-CG-P0.3-16); does not block the no-op realization of `EXE-P0.3.B` |
| `SOURCE-GAP-EXECPLAN-22` | *(added v1.1.2 reconciliation, HD-CG-P0.3-16)* Whitespace and formatting normalization (`architecture.md` §11.1, "Normalize whitespace and formatting") has no deterministic rule. HD-CG-P0.3-16 forbids generic whitespace collapsing and indentation changes. | `architecture.md` §11.1, §23 | Deferred. No transform implemented in P0 | Open — DEFERRED (not implemented) |
| `SOURCE-GAP-EXECPLAN-23` | *(added v1.1.2 reconciliation, HD-CG-P0.3-16)* "Remove irrelevant formatting" (`architecture.md` §11.1) is not defined. "Irrelevant" has no rule. | `architecture.md` §11.1 | Deferred. No transform implemented in P0 | Open — DEFERRED (not implemented) |
| `SOURCE-GAP-EXECPLAN-24` | *(added v1.1.2 reconciliation, HD-CG-P0.3-16)* "Remove duplicated content within the input" (`architecture.md` §11.1) has no T1.1 rule. The only "exact duplicate detection" in the corpus belongs to T1.10 Deduplicator (`architecture.md` §11.7), not T1.1. | `architecture.md` §11.1, §11.7 | Deferred. No transform implemented in P0 | Open — DEFERRED (not implemented) |
| `SOURCE-GAP-EXECPLAN-25` | *(added v1.1.2 reconciliation, HD-CG-P0.3-16)* "Strip known UI noise (timestamps, progress bars, decorative separators)" (`architecture.md` §11.1) has no enumerated "known" pattern set. Timestamps can be task-meaningful. | `architecture.md` §11.1, §23 | Deferred. No transform implemented in P0 | Open — DEFERRED (not implemented) |
| `SOURCE-GAP-EXECPLAN-26` | *(added v1.1.2 reconciliation, HD-CG-P0.3-16)* "Normalize equivalent representations (Unicode normalization)" (`architecture.md` §11.1) names no normalization form. NFC and NFKC give different results. | `architecture.md` §11.1 | Deferred. No transform implemented in P0 | Open — DEFERRED (not implemented) |
| `SOURCE-GAP-EXECPLAN-27` | *(added v1.1.2 reconciliation, HD-CG-P0.3-18, 2026-10-06)* T1.1 token-counter failure behaviour was not explicitly defined by frozen sources. | `interfaces.md` §44.2, §44.3 (counts are required integers from one counter) | **RESOLVED BY HUMAN DECISION — HD-CG-P0.3-18.** Counter failure propagates; no `SanitizerOutput` is returned; no fabricated, `0`, `null`, stale, estimated or fallback count; no fallback counter; no nullable count; no new `verified` field; no new error code or schema; not mapped to RESTORE_ORIGINAL. Recorded at `interfaces.md` §44.4. Normalization-failure semantics unchanged. | Resolved — human decision HD-CG-P0.3-18 (contract level). Subject to the open frozen-source question below (EC-114, conventions §14.4, architecture §30). |
| `SOURCE-GAP-EXECPLAN-28` | *(added v1.1.2 reconciliation, HD-CG-P0.3-19, 2026-10-06)* T1.1 stage-local counter failure versus pipeline-level optimization-stage fallback ownership was not explicitly distinguished in the frozen corpus. | `edge-cases.md` EC-114; `architecture.md` §30; `conventions.md` §16.1–§16.2; `interfaces.md` §44.4 | **RESOLVED BY HUMAN DECISION — HD-CG-P0.3-19.** T1.1 contract failure produces no `SanitizerOutput` (HD-CG-P0.3-18); surrounding optional optimization-stage recovery follows EC-114 and continues with the pre-stage representation. No request rejection is implied solely by the T1.1 stage failure. Layer/ownership clarification only; EC-114 and the frozen sources are not edited. | Resolved — human decision HD-CG-P0.3-19 (layer clarification) |
| `SOURCE-GAP-EXECPLAN-29` | *(added v1.1.2 reconciliation, EXE-P0.3.D, 2026-10-07)* OptimizationSpan is required per component invocation (`conventions.md` §17.1; `interfaces.md` §19.3, INTF-033) but is NOT implemented anywhere in P0 (Capabilities 1–3). The `span_id` written on every structured log line is a per-line UUID linked to no span and must not be read as a real OptimizationSpan. No span implementation is created here. | `conventions.md` §17.1; `interfaces.md` §19.3 | **DOCUMENTED NON-BLOCKING P0 GAP — not claimed as realized.** Historical Capability 1 and 2 log lines carry the same per-line UUID; no historical record is rewritten. | Open — documented non-blocking P0 gap |
| `SOURCE-GAP-EXECPLAN-30` | *(added v1.1.2 reconciliation, EXE-P0.3.D, 2026-10-07, human decision option A)* `architecture.md` §23 (Sanitization row, line ~1959) lists `tokens.raw_input`, `tokens.sanitized`, `tokens.removed_by_sanitizer` and `sanitizer.false_removal_rate` under "Observability Metrics"; `optimization-catalog.md` TECH-001 repeats this. §27.1 names `tokens.raw_input` and `tokens.sanitized` as ledger fields. EXE-P0.3.D logs the `tokens.*` names as log fields only, never as emitted metrics. | `architecture.md` §23, §27.1; `optimization-catalog.md` TECH-001 | **DOCUMENTED NON-BLOCKING P0 GAP (human decision 2026-10-07).** Fields-only emission stands for P0. The frozen §23 wording is NOT changed here; correcting it needs explicit human authority. | Open — documented non-blocking P0 gap |
| `SOURCE-GAP-EXECPLAN-31` | *(added v1.1.3, human decision 2026-10-07)* The frozen `interfaces.md` §44.4 (HD-CG-P0.3-19) states that EC-114 optional-stage continuation logs the failed handling. The human-approved P0 T1.1 behaviour (HD-CG-P0.3-18; D decision 2026-10-07) is: a token-counter failure produces no `SanitizerOutput`, no T1.1 log, and propagation at the T1.1 contract boundary. Pipeline-level logging belongs to the future pipeline composition / EC-114 recovery layer when that layer exists. Distinct from `SOURCE-GAP-EXECPLAN-28` (historical; not merged or rewritten). | `interfaces.md` §44.4; `edge-cases.md` EC-114; `execution-plan.md` §18.6 D row | **DOCUMENTED NON-BLOCKING P0 GAP (human decision 2026-10-07).** `interfaces.md` §44.4 is NOT modified; no counter-failure event is added; no T1.1 logging is added. | Open — documented non-blocking P0 gap |
| `CONTRA-EXECPLAN-02` | *(added v1.1.4, human decision HD-CG-P0.4-01, 2026-10-07; RESOLVED AT SOURCE v1.1.14, HDR-1, 2026-10-08)* `edge-cases.md` EC-060 (frozen, Tier 1) states "Return default (permissive) policy on fetch failure." This capability's own §18.6-equivalent B and H rows (§18.7) state the opposite: an unreadable/missing policy defaults to the most conservative configured behavior, never permissively — consistent with root `CLAUDE.md` rule 2 (fail-closed on security) and this capability's own pre-existing, internally consistent B/H text. A direct frozen-source-vs-plan-text conflict, not a same-tier conflict. | `edge-cases.md` EC-060; `execution-plan.md` §18.7 B and H rows; root `CLAUDE.md` rule 2 | **SUPERSEDED STATUS (v1.1.14, HDR-1, 2026-10-08): RESOLVED AT SOURCE, CORPUS-WIDE.** `edge-cases.md` EC-060 itself corrected (v1.2.0 → v1.2.1) to remove the "permissive" wording and state fail-closed/most-conservative behavior directly, consistent with root rule 2. This supersedes the prior local-only resolution below, which remains accurate as a historical record of what Capability 4 did before the source correction existed. *(Prior status, v1.1.4, retained as history:)* RESOLVED BY HUMAN DECISION — HD-CG-P0.4-01. Conservative/fail-closed governs for Capability 4. `edge-cases.md` EC-060 is NOT modified (frozen) and is recorded as an accepted documented exception for this capability, not silently overridden elsewhere in the corpus. | Resolved at source, corpus-wide (v1.1.14, HDR-1) — supersedes the prior Capability-4-only local exception (HD-CG-P0.4-01, v1.1.4) |
| `CORE-GAP-04` | *(discovered during `REM-P0.1.A-01`, 2026-09-23, recorded locally in `control_plane/core/CoreFoundation.md` §6; promoted into this register and RESOLVED v1.1.14, `ADR-0007`, HDR-3, 2026-10-08)* `interfaces.md` defines `FallbackAction` twice, contradictorily: §17 (`action` ∈ `{RESTORE_ORIGINAL, INCREASE_CONTEXT, INCREASE_REASONING, ESCALATE_MODEL, DISABLE_OPTIMIZATION, RETRY}`, no `max_cost`) and §22.1 (`action` ∈ `{RESTORE_ORIGINAL, INCREASE_CONTEXT, INCREASE_REASONING, ESCALATE_MODEL, DISABLE_STAGE, RETRY_WITH_PARAMS, REJECT}`, plus `max_cost`). `quality-gates.md` cites the §17 variant; `FallbackStrategy` (§22.1) is co-located with the §22.1 variant. No source stated which one `OptimizationStage.fallback_on_failure`/`OptimizationPlan.fallback_strategy` (§3.2) meant. This ID was local to `CoreFoundation.md` because that unit's scope did not include this document — explicitly anticipated there as "a candidate for the plan's §38 register in a future, user-directed correction pass." This is that pass. | `interfaces.md` §17, §22.1, §3.2; `control_plane/core/CoreFoundation.md` §3.1, §5, §6 | **RESOLVED BY HUMAN DECISION AND ADR — `ADR-0007` (`docs/adr/0007-fallback-action-canonical-definition.md`, Status `ACCEPTED`), HDR-3.** §22.1's `FallbackAction` selected as sole canonical definition (superset; co-located with, and consumed by, `FallbackStrategy`); §17's local duplicate marked deprecated in `interfaces.md`, now referring to §22.1. No semantics invented beyond the two pre-existing definitions. `OptimizationPlan.fallback_strategy`/`OptimizationStage.fallback_on_failure` remain deferred in the P0 core foundation (`control_plane/core/schemas/OptimizationPlan.java`) for the separate, still-open reason `CORE-GAP-03` (`EscalationPolicy` undefined) — this resolution does not itself realize either field; `CoreFoundation.md` §6 is not rewritten (historical P0 remediation-unit evidence preserved). | Resolved — `ADR-0007` / HDR-3 (v1.1.14); `CORE-GAP-03` remains separately open |
| `SOURCE-GAP-EXECPLAN-40` | *(added v1.1.14, HDR-4, EAIOC P0→P1 Architecture Readiness Review, 2026-10-08)* No composition root exists anywhere in `control_plane/src/main` (confirmed: no `@SpringBootApplication`, no `main()`). All six P0 capabilities are independently implemented and independently tested, but are wired together into one call chain only in test code (`StubDownstreamConsumer` pattern in each capability's own Sub-phase C integration test) — never in `src/main`. No P0 capability's own documented scope ever assigned building this to any sub-phase; every capability's Sub-phase C was consistently, honestly disclosed as "test-tree-only, no main-code change" and approved unopposed at all six Capability Gates. | Discovered by the EAIOC P0→P1 Architecture Readiness Review (architecture-pass finding, 2026-10-08), confirmed by direct grep of `control_plane/src/main` | **HUMAN DECISION — HDR-4 (2026-10-08): NOT a retroactive P0 defect.** Recorded as a **P1 architecture prerequisite**: any future P1 technique that assumes a live, running request path to instrument (e.g., inserting a compressor between Sanitizer and PromptAssembler) needs a real composition root built first. P0 remains CLOSED; this finding does not reopen any Capability Gate, unit, or commit. Not implemented by this correction. **HDR-12 decision (2026-10-08, EAIOC P1 Human Decision Package): hybrid integration-evidence rule adopted.** The P0 stub-test precedent (`StubDownstreamConsumer`, test-tree-only) remains sufficient where a technique's own contract is a transform/function over already-produced typed inputs. Where a technique's authoritative composition/ordering semantics require live, mutating, cross-stage state — confirmed for `TECH-003` (`CIG`/`CVM`/`CEC` dependencies) and `TECH-020` (same) — the future P1 plan must require stronger composition evidence for that technique and must not claim genuine integration from a trivial stub alone. The composition root is not built automatically now, **unless an approved P1 unit explicitly owns that work**; no new composition-root architecture is invented; this gap is preserved, not resolved. | Open — P1 architecture prerequisite (HDR-4); explicitly not a P0 limitation or defect; hybrid evidentiary standard adopted by HDR-12 |
| `SOURCE-GAP-EXECPLAN-32` | *(added v1.1.4, human decision HD-CG-P0.4-02, 2026-10-07)* No source defines a policy storage or retrieval contract: `interfaces.md` §20 defines only the `OptimizationPolicy` schema and the `PolicyEnforcer` interface (which takes a policy as a parameter and never fetches one); §39's persistent-store table names only audit (`INTF-034`) and cost (`INTF-047`) storage, not policy. Capability 4's own B row asks for a "Policy read API" with nothing defined to read from. | `interfaces.md` §20, §39 | **RESOLVED BY HUMAN DECISION — HD-CG-P0.4-02.** `EXE-P0.4.B` accepts an already-resolved `OptimizationPolicy` as a parameter; no storage/lookup component is built. Persistence/retrieval is deferred to a future, explicitly out-of-scope decision (likely ADR-level). | Open — documented non-blocking P0 gap (B's scope is narrowed, not the gap closed) |
| `SOURCE-GAP-EXECPLAN-33` | *(added v1.1.5, EXE-P0.4.B)* `interfaces.md` §20.1's `per_workflow_overrides`/`per_intent_overrides` reference a `PolicyOverride` type that is defined nowhere else in the corpus (exhaustive grep confirms zero definition sites). | `interfaces.md` §20.1 | **DOCUMENTED NON-BLOCKING P0 GAP.** `OptimizationPolicy` (`control_plane.policy.context_policy`) omits both fields, with a Javadoc disclosure mirroring `core.schemas.OptimizationPlan`'s `CORE-GAP-03`/`-04` pattern. `EXE-P0.4.B`'s narrowed scope (HD-CG-P0.4-02) never reads either field. | Open — documented non-blocking P0 gap |
| `SOURCE-GAP-EXECPLAN-34` | *(added v1.1.5, EXE-P0.4.B, Verifier finding; RESOLVED same pass, HD-CG-P0.4-03)* `interfaces.md` §20.2 `PolicyViolation.policy_id` is a plain, non-nullable `string`. An earlier draft of this unit made the Java field nullable to represent "no policy supplied." | `interfaces.md` §20.2 | **RESOLVED BY HUMAN DECISION — HD-CG-P0.4-03 (redesign, not accepted-deviation).** `PolicyViolation.policyId` stays required/non-null, exactly conformant. "No policy supplied" never produces a `PolicyViolation` — it is reported as `compliant = false` with an empty `violations` list, the already-existing `BudgetEnforcementResult` shape. No new field, type, or enum was invented to represent it. | Resolved — human decision HD-CG-P0.4-03 (redesign) |
| `SOURCE-GAP-EXECPLAN-35` | *(added v1.1.6, EXE-P0.4.D, Architect/Reviewer/Verifier convergent finding, 2026-10-07)* `interfaces.md` §23.2's Standard Event Types table already defines `POLICY_VIOLATION` (source component `POLICY-ENFORCER`; payload `policy_id`, `rule_id`, `severity`), and §23.3 / `conventions.md` §17.4 require it to be durably written. `EXE-P0.4.D`'s `PolicyBudgetEnforcer` log line reuses that exact event name and payload shape (an intentional, accurate citation, not an invention), but is a plain SLF4J log line through the interim sink, not a durably-written `ControlPlaneEvent` — the same pre-existing, already-disclosed P0-wide disposition every capability's log-only interim sink carries (`SOURCE-GAP-EXECPLAN-01`), narrowed here to the one event type the corpus names explicitly. An earlier Javadoc draft of this unit incorrectly described `POLICY_VIOLATION` as "local to this unit" and cited the wrong `architecture.md` sections as having been checked; corrected before commit. | `interfaces.md` §23.2, §23.3; `conventions.md` §17.4; `execution-plan.md` §18.7 D row | **DOCUMENTED NON-BLOCKING P0 GAP.** No event bus exists anywhere in P0 (pre-existing, `SOURCE-GAP-EXECPLAN-01`); durability is deferred with it, not newly introduced. `component_id` on this log line is `CONTEXT-POLICY` (not the documented `POLICY-ENFORCER`), since `PolicyBudgetEnforcer` is explicitly not a full `PolicyEnforcer` realization (already disclosed) and using that source component would misrepresent it. | Open — documented non-blocking P0 gap, narrows `SOURCE-GAP-EXECPLAN-01` |
| `SOURCE-GAP-EXECPLAN-36` | *(added v1.1.9, human decision HD-CG-P0.5-01, 2026-10-07)* `architecture.md` §12.2 lists "Produce a complete assembly ledger" as a Prompt Assembler responsibility, but no `interfaces.md` schema (`AssemblyLedger` or otherwise) represents it anywhere in the corpus (confirmed by exhaustive grep, independently repeated by the Architect pre-flight for `EXE-P0.5.B`). | `architecture.md` §12.2 | **RESOLVED BY HUMAN DECISION — HD-CG-P0.5-01.** `EXE-P0.5.B`'s `AssembledPrompt` carries only the three §12.2 structural regions and a final token count; the assembly-ledger responsibility is deferred, not invented. Persistence/representation is deferred to a future, explicitly out-of-scope decision. | Open — documented non-blocking P0 gap (B's own output type is narrowed, not the gap closed) |
| `SOURCE-GAP-EXECPLAN-37` | *(added v1.1.10, human decision HD-CG-P0.6-02, 2026-10-08)* `architecture.md` §12.3's entire purpose is intent-keyed output-structure selection ("Select output structure based on intent"), but `ControlPlaneRequest` carries no intent-classification field anywhere in the corpus (`requestType` is an 8-value execution-environment enum — `GENERIC_LLM`, `AGENTIC_WORKFLOW`, `DEVELOPER_CODING`, `MULTI_AGENT`, `RAG`, `TOOL_ENABLED`, `BATCH`, `SUB_AGENT` — not the Factual/Comparative/Procedural/Extraction/Coding/Agent-tool taxonomy §12.3's own table keys on); the same `CORE-GAP-01` shape that made Capability 5's "select intent-specific instructions" responsibility vacuously satisfied, confirmed independently by the Architect pre-flight for `EXE-P0.6.B`. | `architecture.md` §12.3; `core/schemas/ControlPlaneRequest.java`, `RequestType.java` | **RESOLVED BY HUMAN DECISION — HD-CG-P0.6-02.** `EXE-P0.6.B` accepts an already-resolved output-structure/schema choice as an input parameter; it never performs intent-based selection itself. No intent-classification field is added to `core/schemas/` (a consumer unit may not create `core/` types). Selection logic is deferred to a future, explicitly out-of-scope decision. **HDR-9 decision (2026-10-08, EAIOC P1 Human Decision Package):** confirmed this gap remains open and unresolved for the current P1 wave — `TECH-017`/`018` continue the same narrowing (pre-resolved schema as a parameter) into P1's own Minimal Implementation; intent-keyed selection is not implemented. | Open — documented non-blocking P0 gap (B's scope is narrowed, not the gap closed); P1-wave continuation confirmed by HDR-9 |
| `SOURCE-GAP-EXECPLAN-38` | *(added v1.1.10, human decision HD-CG-P0.6-03, 2026-10-08)* `architecture.md` §12.4 describes field-level token budgets (max explanation length, max summary length, max steps, max returned records, max justification length) with no numeric values or field names defined anywhere in the corpus; confirmed by the Architect pre-flight for `EXE-P0.6.B`. | `architecture.md` §12.4 | **RESOLVED BY HUMAN DECISION — HD-CG-P0.6-03.** `EXE-P0.6.B` narrows length enforcement to whole-response truncation against the existing, already-implemented `BudgetConstraints.maxOutputTokens` field (`interfaces.md` §2.2) when present — a real, non-fabricated input, not an invented per-field budget. Field-level granularity per §12.4 is deferred to a future, explicitly out-of-scope decision. **HDR-9 decision (2026-10-08, EAIOC P1 Human Decision Package):** confirmed this gap remains open and unresolved for the current P1 wave — `TECH-017`/`018` continue whole-response-only truncation into P1's own Minimal Implementation; no field-level budget values or field names are invented. | Open — documented non-blocking P0 gap (B's scope is narrowed, not the gap closed); P1-wave continuation confirmed by HDR-9 |
| `SOURCE-GAP-EXECPLAN-41` | *(added v1.1.15, human decision HDR-5, EAIOC P1 Human Decision Package, 2026-10-08)* `interfaces.md` §37.1's canonical Component→Interface table has no row for T1.2 Intent Classifier: no `IntentClassificationRequest`/`Result` schema, no `Intent` enum, no formal `T1.2-INTENT-CLASSIFIER` component ID — despite the concept itself being fully defined in PS §6.5, Engineering Spec §7.5, and `architecture.md` §11.2 (11-intent taxonomy, 7 downstream policies). This is a narrow interface-contract gap, not a missing design, directly analogous to T1.1 Sanitizer's pre-`INTF-072` state. | PS §6.5; Engineering Spec §7.5; `architecture.md` §11.2; `interfaces.md` §37.1 (no row) | **HUMAN DECISION — HDR-5 (2026-10-08).** For the current P1 wave, `TECH-002`/`003`/`017`/`018` consume a pre-resolved intent value as explicit input; no intent-classification mechanism is implemented; the formal T1.2 `interfaces.md` contract is deferred as a future correction. | Open — P1 contract gap, scope-narrowed (HDR-5), not resolved |
| `SOURCE-GAP-EXECPLAN-42` | *(added v1.1.15, human decision HDR-6, EAIOC P1 Human Decision Package, 2026-10-08)* Same shape as `-41` for T1.3 Entity Extraction: no `Entity{}` schema anywhere in `interfaces.md`, no formal `T1.3-ENTITY-EXTRACTION` component ID, despite PS §6.6/Engineering Spec §7.6/`architecture.md` §11.3 all defining the concept (entity-type catalog, 5 named consumers — retrieval, tool calls, ranking, prompt assembly, validation; corrected from an initial miscount of 4, caught by the Architect pass validating this record). Confirmed a genuine prerequisite only for `TECH-002`/`003` (not `TECH-017`/`018`, verified against each technique's own Prerequisites field verbatim). | PS §6.6; Engineering Spec §7.6; `architecture.md` §11.3; `interfaces.md` §37.1 (no row) | **HUMAN DECISION — HDR-6 (2026-10-08).** For the current P1 wave, `TECH-002`/`003` consume pre-resolved entity information as explicit input; no entity-extraction mechanism is implemented; the formal T1.3 `interfaces.md` contract is deferred as a future correction. | Open — P1 contract gap, scope-narrowed (HDR-6), not resolved |
| `SOURCE-GAP-EXECPLAN-43` | *(added v1.1.15, human decision HDR-7, EAIOC P1 Human Decision Package, 2026-10-08)* `SecurityContext` (`interfaces.md` §5.2 `ContextRetrievalRequest`, §6.2 `CacheLookupRequest`, and also §16 `MemoryRetrievalRequest` — a confirmed third reference site added on review) and `AuthorizationContext` (§10.2 `ToolDiscoveryRequest`, §10.3 `ToolInvocationRequest`, §20.2 `check_tool_allowed`) are both non-nullable, referenced-but-never-defined types — confirmed genuinely missing corpus-wide, including both primary sources, by exhaustive grep. Unlike `-41`/`-42` (T1.2/T1.3, where PS/Engineering Spec/`architecture.md` already define the concept and only the `interfaces.md` contract row is missing), **no conceptual elaboration exists anywhere for `SecurityContext` or `AuthorizationContext`** — this is a missing-design gap, not merely a missing-contract gap. | `interfaces.md` §5.2, §6.2, §10.2, §10.3, §16, §20.2 (referenced, never defined) | **HUMAN DECISION — HDR-7 (2026-10-08), WITH MANDATORY SECURITY CONDITION.** For the current P1 wave, `TECH-009`/`011` accept explicit pre-established authorization/security evidence from the caller instead of the full context models. Binding condition (see §19.1 for the verbatim text): evidence must be explicit; absence of required evidence is not treated as authorized; invalid/unavailable/ambiguous evidence fails closed; narrowing must never turn an authorization check into a no-op; tenant isolation remains preserved; no caller-supplied boolean is trustworthy merely for existing — the future unit contract must state what constitutes acceptable pre-established evidence, without inventing an authentication system. The full context models are NOT defined now. | Open — P1 contract gap, scope-narrowed under a mandatory fail-closed condition (HDR-7), not resolved |
| `SOURCE-GAP-EXECPLAN-44` | *(added v1.1.16, human decision D3, EAIOC P1 minimum execution-plan amendment, 2026-10-26)* Root `CLAUDE.md` rule 6 forbids pruning, compressing away or deduplicating out "security-classified content (SEC-protected instructions, PII policies, auth rules)". No source maps that concept onto a field of `ContextItem`: `security_classification.level` (`interfaces.md` §2.2: `PUBLIC`/`INTERNAL`/`CONFIDENTIAL`/`RESTRICTED`) is a data-sensitivity axis, `requires_authorization` is a boolean flag, and `ContextItem` (§5.1) has no tier field (tiers appear on CVM's `EvictionCheckResult` and CIG's `EvictionCandidate`, §42.2/§42.6). Read literally, "classified items are never removed" protects either every item or an undefined subset. Distinct from `-43` (undefined `SecurityContext`/`AuthorizationContext` models) and from `-40`. | Raised by the P1 readiness analysis of `ContextItem` (the runbook's `AHD-X-2`, `P1-RB-OBS-18`, `P1-RB-OBS-26`); `interfaces.md` §2.2, §5.1, §42.2, §42.6; root `CLAUDE.md` rule 6 | Any unit whose behavior depends on which items are "security-classified" (pruning, compression, deduplication, retention, eviction). Carrying the fields verbatim is unaffected | **Open.** **Non-blocking for `EXE-P1.1.A` and `EXE-P1.1.B` only**, by explicit human decision D3 (2026-10-26) under §18.12.1.I and §19.2.6, on the condition recorded there (the unit only carries the source-defined fields verbatim and implements no mapping, authorization, pruning, retention or other semantic use). **Blocking for every later unit whose behavior depends on the mapping** until an explicit human decision records it; no unit may assume it resolved. Not closed by this entry |
| `SOURCE-GAP-EXECPLAN-45` | *(added v1.1.17, human directive on the pending `EXE-P1.1.A` design closure, 2026-10-26)* Conflict within frozen `interfaces.md`, with no isolation contract: §1.12 says "Every interface schema includes `tenant_id` and `organization_id`", §36 registers `ContextItem` as INTF-004, and §5.1 defines `ContextItem` with neither field (a scripted scan found `tenant_id` in roughly 32 of 227 schema blocks and in none of the 39 `*Result` types, so the same tension is widespread; counts approximate). No authoritative source defines who owns tenant association or isolation for a list of `ContextItem`s; `conventions.md` §5.1 covers request/response schemas only, and `conventions.md` §13.2 / `interfaces.md` §27.2 do not name context items. The v1.1.16 statement that isolation is "a caller and API-boundary concern for later units" had no authoritative source and is withdrawn (§19.2.9). Recorded as a gap per the governing directive; whether a `CONTRA-EXECPLAN-NN` record is also wanted is for the human. | `EXE-P1.1.A` design note and Architect assessment (2026-10-26); `interfaces.md` §1.12, §5.1, §22.3, §27.2, §36; `conventions.md` §5.1, §13.2; `optimization-catalog.md` `TECH-004`; plan v1.1.16 §19.2.3 wording | `EXE-P1.1.B`, and every unit whose behavior depends on which tenant a `ContextItem` list belongs to (deduplication, pruning, compression, caching of items). Distinct from `-44` and `-43` | **Status update v1.1.19: contract corrected at source; the gap remains OPEN (narrowed).** Decisions G1–G9 are recorded (§19.2.9) and the authoritative documents were corrected (`architecture.md` §49, `interfaces.md` v1.4.0 §1.12/§5.1/§27.3–27.4, `conventions.md` 1.2.0, `security.md` 1.1.0, `edge-cases.md` 1.3.0). Not closed: closure also requires downstream alignment (`-52`) and the fresh approval of the revised `EXE-P1.1.A` note, and the specified enforcement is not implemented (`-46`–`-53`). Still **blocks `EXE-P1.1.B`**. The earlier v1.1.17 "no tenant field is added" statement is history and is superseded |
| `SOURCE-GAP-EXECPLAN-46` | *(added v1.1.19, G1, 2026-10-26)* **Trusted Identity and Tenant Scope Resolution has no runtime owner, design or implementation.** The responsibility and its contract requirements are defined (`architecture.md` §49.2; `interfaces.md` §27.3 TS-1/TS-2), but no component is assigned, no component identifier is allocated, and the carrier by which the authenticated identity context reaches it (a separate input, not a `ControlPlaneRequest` member) is not designed. Until it exists, `ControlPlaneRequest.tenant_id` and `organization_id` remain unverified claims. It is not a `T0.x` stage. | G1 decision record; `architecture.md` §49.2; `interfaces.md` §2.1, §21.1, §27.3 | Any unit that verifies the request pair, propagates a resolved scope or claims isolation | **Open.** Blocks any behavior-bearing isolation unit and any claim that the request pair is verified. Does not block revising `EXE-P1.1.A` or `EXE-P1.1.B`'s type carriage. Needs a separate design and atomization |
| `SOURCE-GAP-EXECPLAN-47` | *(added v1.1.19, G2)* **Concrete owners of item creation are not established.** The logical responsibilities are defined (context materialization of request-provided content; retrieval creation after scoped access authorization; tool-output materialization; handoff verification at the receiving boundary; derived-item pair preservation by the compressor, pruner, deduplicator and reorderer), but no authoritative source names the owners of materialization, retrieval creation or tool-result materialization, and `RetrievalContext` is undefined (§19.2.7). No registry or component was invented. | G2 decision record; `architecture.md` §49.4; `interfaces.md` §27.3 TS-7 | Every unit that creates `ContextItem`s | **Open.** Blocks units that create items. Needs later atomization |
| `SOURCE-GAP-EXECPLAN-48` | *(added v1.1.19, G3)* **Memory organization identity: contract amended, nothing migrated or implemented.** `MemoryEntry` and `MemoryRetrievalRequest` now carry `organization_id` in `interfaces.md` §16. Legacy memory records lack it and must never enter the Context Engine. The migration, storage change and verification are separate implementation dependencies; no Java or storage code changed. | G3 decision record; `interfaces.md` §16, §27.3 TS-7; `edge-cases.md` `EC-219` | Any memory-derived `ContextItem`; the memory store | **Open.** Memory-derived items remain ineligible until verified identity exists |
| `SOURCE-GAP-EXECPLAN-49` | *(added v1.1.19, G4)* **Platform security audit capability is specified but not designed.** Required properties are stated (durable, immutable, access-controlled, not tenant-queryable) in `interfaces.md` §27.4. No mechanism, storage, access policy, retention, operator roles or `INTF` identifier exists. The proposed event types, error semantics and metric names are **PROPOSED, not registered** (`interfaces.md` §23.4, §25.2; `edge-cases.md` §45), and their identifier allocation is deferred. | G4 decision record; `interfaces.md` §19.5, §23.4, §27.4 | Auditing of unresolved-identity and isolation-violation events | **Open.** Needs a design and a documented identifier-allocation decision |
| `SOURCE-GAP-EXECPLAN-50` | *(added v1.1.19, G5)* **Execution-managed containers are nonconformant for organization association.** `ExecutionHandle` carries `tenant_id` only and is not modified (a frozen `interfaces.md` §42.1 schema; no Java class exists). Snapshots, mutations, checkpoints and related containers cannot be verified for organization at container level; their `tenant_id` is only a cross-check. Items inside them carry and are verified against the pair. | G5 decision record; `interfaces.md` §27.3 TS-3/TS-10, §42.1; `edge-cases.md` `EC-218` | Behavior-bearing execution paths that need container-level organization verification | **Open.** Those paths stay blocked until a contractually valid organization binding is defined. Depends on `SOURCE-GAP-EXECPLAN-40` |
| `SOURCE-GAP-EXECPLAN-51` | *(added v1.1.19, G7)* **Context-family schema conformance is partial.** The identity pair and `request_id` were added; `schema_version`, `timestamp`, `correlation_id`, `span_id` and `parent_span_id` remain absent from the context-operation schemas (`conventions.md` §4.3, §5.1; `interfaces.md` §1.10). Usages recorded NONCONFORMANT in `interfaces.md` §27.3 (including `BudgetAllocationRequest`, `BudgetAllocation`, `OverflowAction`, `ImpactAnalysis`, `InvalidationResult`, `StaleCheckResult`, `SubAgentContextHandoff`, the standalone `ReversibilityRecord` store, and every other schema not carrying the pair) stay registered. `interfaces.md` §24.1 classes a required-field addition as MAJOR while §1.4 calls additive fields non-breaking; the document version was raised to 1.4.0 and the per-schema versioning question is not decided. | G7 decision record; `interfaces.md` §1.4, §24.1, §27.3 TS-10, §38 Q3 | Any claim of full schema conformance of the context family | **Open.** Partial identity conformance is not full schema conformance |
| `SOURCE-GAP-EXECPLAN-52` | *(added v1.1.19)* **Downstream documentation alignment not done.** Not edited in this pass: the Engineering Specification, `scenario-matrix.md` and `requirements-traceability.md` (the new `EC-214`–`EC-222` are unreconciled; edge-case totals and the coverage claims quoted in those documents and in root `CLAUDE.md` still read 213), `docs/execution-plan-p1-steps.md` (the withdrawn "caller / API boundary" wording in `TC-2`, `S-3` and `P1-RB-OBS-11` and other drift), and `conventions.md` §3.1 example identifiers that differ from `architecture.md` (for example `T3.1-MODEL-ROUTER`, `T1.3-CONTEXT-PRUNER`). Also unaligned: `interfaces.md` §27.1 lists cache scope as `tenant_id` while `EC-028`'s key minimum includes `organization_id`. | Authorized-file list of the G-decision record | Corpus-wide consistency; the closure of `SOURCE-GAP-EXECPLAN-45` | **Open.** A separately tracked alignment task |
| `SOURCE-GAP-EXECPLAN-53` | *(added v1.1.19, G6)* **Isolation behavior is specified but no enforcement unit is designed or atomized.** Identity resolution and comparison, scope propagation, per-item input and output verification at each operation boundary, the fail-closed outcomes, cache, persistence, graph and handoff verification, audit emission, and the Java types for `TenantIsolationContext` and `AuthenticationContext` are not implemented, and `EXE-P1.1.B` does not implement them. Fields and constructor checks do not deliver end-to-end isolation. | G6 decision record; `interfaces.md` §27.3; plan §19.2.7 | Any claim that tenant isolation of context is enforced | **Open.** No isolation enforcement exists or is claimed |
| `CONTRA-EXECPLAN-03` | *(added v1.1.19, G1; RESOLVED AT SOURCE v1.1.19)* `conventions.md` §2.1, §3.1, §16.2 and the latency-budget table described `T0.x` as "Request Normalization & Gateway" / "Normalization", while `architecture.md` §10 defines T0.1–T0.3 as the Model Router, Task/Complexity Analyzer and Reasoning Budget Controller, with request normalization at T1.1 Sanitizer (§8, §11.1). Resolved by the documented precedence (Architecture ranks above Conventions) and decision G1: the architecture definitions are retained and the `conventions.md` labels were corrected; no component, directory name or implementation path was renamed or changed. | `conventions.md` L168, L289, L1168, L1634 (pre-correction); `architecture.md` §8, §10, §11.1 | Documentation only | **Resolved at source (v1.1.19).** Other `conventions.md` example identifiers that also differ from the architecture are not corrected (`-52`) |
| `SOURCE-GAP-EXECPLAN-39` | *(added v1.1.11, `EXE-P0.6.B` Reviewer finding, 2026-10-08; scope clarified v1.1.14, HDR-2, 2026-10-08; P1-wave disposition confirmed v1.1.15, HDR-10, 2026-10-08)* `edge-cases.md` `EC-050` (Output Schema Truncates Required Information) and `EC-051` (Output Length Control Cuts Code Mid-Statement), both HIGH severity and both cited by `optimization-catalog.md` `TECH-017`/`TECH-018`, require semantic-boundary-aware truncation, a completeness gate, and a distinguishable truncation status. `EXE-P0.6.B`'s `OutputController` truncates at a raw JTokkit token boundary only — no semantic-boundary detection, no completeness scoring, no code-structure awareness, and (identified by the P0→P1 Architecture Readiness Review, 2026-10-08) no awareness of `ControlPlaneRequest.security_classification` either. The `EXE-P0.6.A` design note (`OutputControlsContract.md` §7 item 7) had already flagged this forward for whichever sub-phase first implements truncation behavior to address explicitly. | `edge-cases.md` EC-050, EC-051; `optimization-catalog.md` TECH-017, TECH-018; `interfaces.md` §2.2 `SecurityClassification` | **DOCUMENTED NON-BLOCKING P0 GAP.** Consistent with, not contrary to, this capability's own documented P0 scope (`execution-plan.md` §18.9: "this capability's own P0 scope is the minimal enforcement substrate" `TECH-017`/`018` build on). Full EC-050/EC-051 remediation (semantic boundaries, completeness scoring, controlled expansion) is P1-tier `TECH-017`/`TECH-018` territory, not implemented at P0. `ValidatedOutput.truncated()` at least prevents silently misrepresenting truncated output as complete — a partial mitigation, not a resolution. **HDR-2 decision (2026-10-08):** `SecurityClassification` creates no blanket exemption from output-token limits — restricted/confidential content stays subject to output controls like any other content. The future `TECH-017`/`TECH-018` P1 design must explicitly define how classification affects safe semantic/boundary-aware truncation (e.g., whether a classified segment gets priority placement before a truncation boundary, analogous to `PromptAssembler`'s instruction-preservation handling, or some other explicit rule) — not implemented now, and not left as a silent, undecided blind spot either. No new gap ID created for this angle; it stays inside this one. **HDR-10 decision (2026-10-08, EAIOC P1 Human Decision Package):** full EC-050/EC-051 semantic-boundary-aware truncation remediation is explicitly NOT attempted in the current P1 wave; the existing P0 whole-response truncation behavior remains the bounded P1 substrate; no algorithm is invented; no ADR is created now. Kept explicitly open, deferred to a future dedicated design/contract decision. | Open — documented non-blocking P0 gap; P1 design-time constraint added by HDR-2; P1-wave non-remediation confirmed by HDR-10 |

**Status updates (v1.0.11).** *(Additive; the register rows above are history.)*

| Gap ID | Status update v1.0.11 | Evidence | Remains |
|---|---|---|---|
| `SOURCE-GAP-EXECPLAN-07` | Status update v1.0.11: **RESOLVED AT SOURCE** (DB-3, §18.14.8). Previously *Blocking* for `EXE-P0.2.B` (row above) | `interfaces.md` §18 notes and §28.2 comment define the mappings (`baseline_cost`, `latency_ms_baseline`) and the request-to-entry retrieval rule (all matching entries for `(tenant_id, request_id)` are counted first; exactly one is required and it must then be `verified = true`; zero or several ⇒ no measurement — a human contract decision of 2026-09-25) by explicit operator decisions (D-A; the operator's decisions of 2026-09-25) | The retrieval realization is unit `REM-P0.2.B-02` (prerequisite of `EXE-P0.2.B`); live Path A measurement is `REM-P0.2.B-03` (deferred; `-12`, `-15`); the baseline fields not carried by the record are recorded in `-11` (quality, task success) and by D-D (cache) |
| `SOURCE-GAP-EXECPLAN-08` | Status update v1.0.11: **RESOLVED AT SOURCE** (DB-3, §18.14.8). Previously *Blocking* for `EXE-P0.2.B` (row above) | `BaselineEvaluationRecord` (`interfaces.md` §18) is the baseline-only representation (operator decision D-B); `EvaluationRun` is unchanged; no zero, placeholder or sentinel is used | The `compare()` parameter question (`-10`) |
| `SOURCE-GAP-EXECPLAN-09` | Status update v1.0.11: **NARROWED — still OPEN, non-blocking** | `BaselineEvaluationRecord` carries `tenant_id` (`interfaces.md` §18) | `EvaluationRun` still has none, so `compare()` on two `EvaluationRun`s cannot verify tenant equality; non-blocking until `compare()` is realized (HQ-4) |
| `SOURCE-GAP-EXECPLAN-13` | Status update v1.0.11 (human contract decision 2026-09-25): **NARROWED — still OPEN, non-blocking** | `interfaces.md` §18 notes ("No measurement, no record — the operation fails"): `run_baseline()` fails without returning a `BaselineEvaluationRecord`; no nullable record, outcome wrapper, new `ControlPlaneError` code or `error_class` value, or `PartialSuccess` is introduced | The concrete failure mechanism is a unit-level concern until an authoritative error-transport contract exists; `interfaces.md` §25 still defines no enumerated codes and no conveyance of errors |

**Status updates (v1.1.20 proposal; decisions human-approved in v1.1.21).** *(Additive; the register rows above and the v1.0.11 table are history. No new gap ID is registered by v1.1.20 or v1.1.21 and no gap is closed or reclassified. The statuses of these gaps are unchanged.)*

| Gap ID | Status update v1.1.20 | Evidence | Remains |
|---|---|---|---|
| `SOURCE-GAP-EXECPLAN-11` | Status update v1.1.20: **OPEN, unchanged** | No quality/task-success producer is defined; the registered `REM-P0.1.B-04` is to record quality fields as not measurable and keeps entries `verified = false` rather than inventing a source (§18.14.9) | Open |
| `SOURCE-GAP-EXECPLAN-12` | Status update v1.1.20 (Q10): **OPEN, unchanged** | Q10 (human-approved 2026-11-06) rejects substituting numeric zero for unmeasured, inapplicable, unknown, missing or unavailable-quality values and authorizes no new not-applicable semantic; `verified = false` is preserved where the existing contract cannot support verification (§18.14.9) | Open until the canonical measurement contract is resolved at source. `REM-P0.1.B-04` documents the 58-field coverage gap and does not close this gap |
| `SOURCE-GAP-EXECPLAN-15` | Status update v1.1.20 (Q9): **OPEN, unchanged** | Q9 (human-approved 2026-11-06): P0 keeps one actual execution entry per `(tenant_id, request_id)`; baseline evidence stays in the evaluation-owned record. A future counterfactual baseline/optimized relationship needs a separately governed decision, which `REM-P0.1.B-03` keeps visible and does not make | Open |
| `SOURCE-GAP-EXECPLAN-40` | Status update v1.1.20 (Q6): **OPEN.** Q6 (human-approved 2026-11-06) assigns the implementation remediation to the registered, not-executed unit `REM-P0.6.C-01` (§18.14.9) | Registration only. Implementing the unit does not close the gap; closure requires its prescribed independent verification and a human approval, neither of which exists | Open — P1 architecture prerequisite, unchanged by HDR-4/HDR-12 |
| `SOURCE-GAP-EXECPLAN-45` | Status update v1.1.20: **OPEN, unchanged (narrowed at v1.1.19).** Criterion (2) is **NOT SATISFIED**: AWO-06-G (UNABLE TO DETERMINE) and AWO-06-I (NOT SATISFIED, evidence INCOMPLETE) are recorded in §19.2.9, with the human disposition pending | §19.2.9 records | Still blocks `EXE-P1.1.B`; criteria (3) and (4) also open |
| `SOURCE-GAP-EXECPLAN-52` | Status update v1.1.20: **OPEN, unchanged.** The AWO-06-I findings associated with it are recorded in §19.2.9; the R-d attribution is corrected to `EC-031`/`EC-034` (the register row above is history and is not rewritten) | §19.2.9 findings table | Open; a human-directed alignment pass is still required |

**Contradiction register (v1.0.6):**

| ID | Contradiction | Status |
|---|---|---|
| `CONTRA-EXECPLAN-01` | `interfaces.md` §28.1 `INTF-047 CostLedgerEntry` did not represent the full `architecture.md` §27.1 standard ledger model required by PS §8, SPEC §18.1 and `conventions.md` §14.1. This frozen-source inconsistency meant AC-005's compressed, retrieved and reused categories had no field at all | **Resolved at source** by the v1.0.6 correction of `interfaces.md` §28.1 (nested canonical groups) and `conventions.md` §14.1, under the precedence in `conventions.md`'s header. **Implementation remediation pending**: `REM-P0.1.B-01`/`-02` (§18.14.4) |

**Disposition of gaps carried forward from other documents:** `SOURCE-GAP-IRG-02` (Observability interim path) — explicitly out of this slice's scope (§3), not resolved here. `SOURCE-GAP-OPTCAT-01`/`AGENTOPT-01` — not touched, since P1+ `DA-NNN`/session-phase content is out of scope. *v1.0.11 note:* `SOURCE-GAP-EVAL-01`: OPEN (unchanged) — `RegressionReport` remains undefined in `interfaces.md` §18 and `report_regression()` is not declared; not closed by v1.0.11. `SOURCE-GAP-IRG-02`: OPEN (unchanged) — no interim telemetry path is documented for the Observability P0 item; Observability stays outside this execution slice (§3) and no Observability read path is introduced (HQ-1); not closed by v1.0.11. `-07`/`-08` are resolved at source and `-09` narrowed (status updates above); `-10` to `-15` are registered.

## 39. ADR Dependency Gates

None of the six in-scope P0 capabilities is blocked by any ADR (independently re-confirmed against `implementation-readiness-gate.md` §9's own per-ADR interim-path table, consistent with §6 above):

| ADR | Touches this slice? | Blocking? | Disposition |
|---|---|---|---|
| `ADR-0001` (cache backing store) | No — no in-scope capability is a cache type | No | Not applicable to this slice |
| `ADR-0002` (execution-truth state store) | No — IRG §9 confirms moot for P0 | No | Not applicable |
| `ADR-0003` (CI/CD platform) | Loosely — gates actual pipeline *execution*, not any capability's design | No | Interim GitHub Actions runner proposed (§34), not an acceptance |
| `ADR-0004` (telemetry backend) | Loosely — Sub-phase D across all six capabilities | No | Interim structured-log sink proposed (§26, `SOURCE-GAP-EXECPLAN-01`) |
| `ADR-0005` (provider-adapter pattern) | Yes, but moot — Prompt Assembler (Capability 5) consumes only the fixed `provider_hints` contract, not the internal pattern | No | Confirmed moot per IRG §9's own finding |
| `ADR-0006` (`XEC` coordination) | No — no P0 item touches `XEC` (P4-only concern) | No | Not applicable |

**A new, non-ADR technology decision this document itself surfaces and records rather than silently assuming:** the Java/Spring Boot language choice (§6, row 1) is not one of the six named ADR candidates. It is recorded here as an explicit, user-supplied (via the technology-baseline brainstorm) decision, validated against the architecture and found non-conflicting — not an open item requiring further gating before Mode B may proceed.

## 40. Requirements Traceability

Per `requirements-traceability.md` (cited, independently re-verified counts, not recomputed): of the 138 total requirement IDs, this execution slice's six capabilities directly touch `OBJ-011`, `AC-001`, `AC-002`, `AC-005` (Capability 1), `OBJ-012`, `AC-015`, `AC-017` (Capability 2), `TECH-001` (Capability 3, via `optimization-catalog.md`'s P0 disposition), `SEC-001` (Capability 5). None of these is `PARTIALLY TRACED`/`BLOCKED BY SOURCE GAP`/`BLOCKED BY ADR` in `requirements-traceability.md`'s own §6 — all are `FULLY TRACED`. This document does not replace `requirements-traceability.md`'s own forward-trace matrix; it only confirms this slice's specific requirement set is unblocked.

**v1.0.6 clarification:** `FULLY TRACED` is a document-level trace in `requirements-traceability.md`'s controlled vocabulary (its line 21). It is **not** evidence of implementation. `AC-005` is traced to `architecture.md` §27.1, but the historical Capability 1 implementation did not satisfy it (`CONTRA-EXECPLAN-01`, §18.14.4). `AC-005` is satisfied only after `REM-P0.1.B-01`/`-02`.

## 41. Acceptance-Criteria Traceability

`AC-001`, `AC-002`, `AC-005` (Capability 1, ledger); `AC-015`, `AC-017` (Capability 2, benchmarking) — all `FULLY TRACED` per `requirements-traceability.md` §6.5, independently re-confirmed there, not recomputed here. That is a document-level trace, not implementation evidence: `AC-005` remains unmet by the implementation until `REM-P0.1.B-02` (§40, §18.14.4). No in-scope capability touches a `PARTIALLY TRACED` AC (`AC-035`, `AC-041`, `AC-046`, `AC-049` are all P1+/P4-tier concerns, outside this slice).

## 42. Edge-Case Coverage

| Edge Case | Relevance to this slice | Capability | Status |
|---|---|---|---|
| `EC-077` | Adversarial optimization-cost input — cross-cutting, applies to every optimization-stage capability's own overhead budget | All six (cited, not re-derived per capability) | Cross-cutting, cited from `implementation-plan.md` §22 |
| No dedicated EC found for Sanitizer, Context Policy, Prompt Assembler, or Output Controls specifically | — | Capabilities 3–6 | Recorded honestly as `SOURCE-GAP-EXECPLAN-03` (§38), not force-fit |

## 43. Scenario Coverage

Per `implementation-plan.md` §21's own finding, restated and independently re-confirmed for this slice specifically: no scenario domain across all 30 of `scenario-matrix.md`'s domains validates build sequencing or capability construction itself — this document, like `implementation-plan.md`, is a planning artifact describing construction order, not a runtime component a scenario could exercise. Individual capabilities' own Sub-phase G entries (§18.4–18.9) each honestly state `NO DEDICATED SCENARIO` where that is the verified finding, rather than fabricating coverage.

## 44. Security Coverage

Per §24, restated: no `GSP-NNN` component is built in this slice; each capability's own Sub-phase E is checked against `security.md`'s central invariant and fail-open/fail-closed discipline (§3 of that document, cited). No capability in this slice can bypass authorization, skip PII protection, bypass governance, violate tenant isolation, or disable a mandatory security stage — verified per capability's own Sub-phase E test (§18.4–18.9).

## 45. Scaling

Not applicable at this slice's scope — `SCALING.md`'s own honest disposition (cited): P0 implementation readiness is not equivalent to production-scaling readiness. None of `SCALING.md`'s eight `SC-NNN` surfaces requires action to close any of this slice's six Capability Gates. `SC-008` (observability/telemetry ingestion) is the only surface even loosely touched, via §26's interim log sink, and at this slice's scale carries no capacity-planning consequence worth elaborating.

## 46. Performance Exit Criteria

No numeric performance threshold is asserted (root `CLAUDE.md` rule 5; §30, restated). Each capability's Sub-phase B/C tests establish functional correctness; §17's Baseline-vs-EAIOC measurement is the mechanism that will eventually produce a real overhead figure, once all six capabilities are built and the proving-lab environment (§16) is stood up — not before, and not invented here.

## 47. Quality Gates

Per §28, restated: no `QG-NNN` dimension is actively gated by any in-scope capability. This section exists to confirm that finding explicitly per the master prompt's own required-section list, not to introduce new quality-gate content.

## 48. Release Sequencing

1. Capability 1 (Token Accounting) → 2. Capability 2 (Benchmark Harness + Quality Eval) → 3. Capability 3 (Sanitizer) — these three have no cross-capability *dependency* between them, but Mode B still executes them strictly one at a time in this fixed order, never in parallel or interleaved (§18.3) — → 4. Capability 4 (Context Policy, depends on 1) → 5. Capability 5 (Prompt Assembler, depends on 3 and 4) → 6. Capability 6 (Output Controls, depends on 1). Each capability's Capability Gate must close **and be explicitly approved by the user** before Mode B begins the next capability's Sub-phase A — a closed gate alone is not sufficient authorization to proceed (§18.2, §18.10, `implementation-plan.md` §7's dependency model, restated).

## 49. Risks

| Risk | Affected Capability | Mitigation |
|---|---|---|
| Package placement for Context Policy/Output Controls is proposed, not confirmed (§9) | 4, 6 | Confirm at each capability's own Sub-phase A before committing code |
| Interim telemetry sink may need revision once ADR-0004 is accepted | All six | Structured-log sink is deliberately minimal and swappable, not deeply embedded |
| Java/Spring Boot as sole P0 runtime may not suit Capability 2's eventual statistical needs (P1+) | 2 | Explicitly flagged as a judgment call open to revision at that capability's own gate (§6, row 5) |
| No dedicated scenario validates Sanitizer/Context Policy/Prompt Assembler/Output Controls individually | 3, 4, 5, 6 | Recorded honestly (`SOURCE-GAP-EXECPLAN-03`); unit/integration tests at Sub-phase B/C/E remain the primary correctness evidence for this slice |

## 50. Assumptions

A single backing technology decision (§6) can defer ADR-0001/0002/0004/0005 without blocking any of the six in-scope capabilities' own Capability Gates — verified, not merely assumed, against `implementation-readiness-gate.md` §9's own per-ADR table. No organization-specific traffic volume, cost figure, or performance number is assumed anywhere in this document (root `CLAUDE.md` rule 5).

## 51. Deferred Decisions

Final backing-store technology (ADR-0001/0002), CI/CD platform acceptance (ADR-0003), telemetry backend acceptance (ADR-0004), provider-adapter internal pattern (ADR-0005), `XEC` coordination mechanism (ADR-0006) — all remain `PROPOSED`, none decided by this document. Exact package placement for Context Policy and Output Controls (§9) — deferred to each capability's own Sub-phase A. P1–P5 atomic execution-unit decomposition (§19–23) — deferred to a future execution-plan revision once P0 clears.

## 52. Final Readiness Boundary

Per the generation prompt's §37, explicitly distinguished, none conflated:

```
PLAN READY            — this document, as of this generation
IMPLEMENTATION READY  — per implementation-readiness-gate.md: P0 tier startable, 6 of 8 items unconditionally clear
CODE COMPLETE         — not reached; no code exists yet
TEST COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached; no local benchmark evidence exists anywhere in this repository
PRODUCTION READY      — not reached, not implied by any statement in this document
ENTERPRISE SCALE READY — not reached; explicitly out of scope (§45)
```

*(2026-12-08: the block above is historical, from generation. `control_plane/` now holds implemented and tested code. "CODE COMPLETE" for the product is still not claimed.)*

**v1.0.4 — PLAN READY vs. MODE B READY (distinct, not conflated).** `PLAN READY` means the command and verification protocol is defined (§18.11–§18.18). `MODE B READY` means all of the following hold for the next executable unit: environment readiness has passed; the current execution-plan version is accepted; the AI verification protocol is active; the human approval protocol is active; shared-foundation ownership is resolved; and no known blocking prerequisite remains for the next executable unit. Status at v1.0.4 correction time:

```
PLAN READY            — YES, after the v1.0.10 correction (pending the operator's acceptance of this version)
MODE B READY          — for REM-P0.2.B-01: once this v1.0.10 correction is committed (registered, not
                        started, §18.14.7; its own pre-flight re-checks every precondition)
                      — for EXE-P0.2.B: NO — the §18.15 guard passes (Capability Gate P0.1 approved
                        2026-09-23), but SOURCE-GAP-EXECPLAN-07/-08 are OPEN and block an honest
                        EvaluationRun (§18.14.6, §38); REM-P0.2.B-01 and then a user-directed
                        source-contract correction are required first
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```

**v1.0.11 status (supersedes the v1.0.10 status block above, which is retained as history):**

```text
PLAN READY            — YES, after the v1.0.11 correction (pending the operator's acceptance of this version)
MODE B READY          — for REM-P0.2.B-02: once this v1.0.11 correction is committed (registered, not
                        executed, §18.14.8; its own pre-flight re-checks every precondition)
                      — for REM-P0.2.B-03: registered, not scheduled; NOT a prerequisite of EXE-P0.2.B
                      — for EXE-P0.2.B: NO — the §18.15 guard's original checks pass (Capability Gate P0.1
                        approved 2026-09-23) and SOURCE-GAP-EXECPLAN-07/-08 are resolved at source (v1.0.11),
                        but the retrieval realization REM-P0.2.B-02 is not yet executed and approved
                        (§18.14.8, §18.15). EXE-P0.2.B is contract-level and fixture-based; live Path A
                        end-to-end baseline measurement: NOT DEMONSTRATED — explicitly deferred (Gate P0.2, §18.10)
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```

*(The v1.0.11 status block above is retained as history; the v1.0.12 status block below supersedes it.)*

**v1.0.12 status (supersedes the v1.0.11 status block above, which is retained as history):**

```text
PLAN READY            — YES
MODE B READY          — for REM-P0.2.B-02: DONE. Executed, AI-verified (PASS), and human-approved
                        (bf74ac3, 2026-09-27).
                      — for REM-P0.2.B-03: registered, not scheduled; NOT a prerequisite of EXE-P0.2.B
                      — for EXE-P0.2.B: NO — the §18.15 guard's original checks pass (Capability Gate P0.1
                        approved 2026-09-23), SOURCE-GAP-EXECPLAN-07/-08 are resolved at source (v1.0.11),
                        and the retrieval realization REM-P0.2.B-02 is now executed and approved — but
                        EXE-P0.2.B's own pre-flight (§18.19.3), a fresh §18.15 guard check, and a Code
                        Architect re-assessment have not yet run. EXE-P0.2.B is contract-level and
                        fixture-based; live Path A end-to-end baseline measurement: NOT DEMONSTRATED —
                        explicitly deferred (Gate P0.2, §18.10)
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```

*(The v1.0.12 status block above is retained as history; the v1.0.13 status block below supersedes it.)*

**v1.0.13 status (supersedes the v1.0.12 status block above, which is retained as history):**

```text
PLAN READY            — YES
MODE B READY          — for REM-P0.2.B-02: DONE (unchanged from v1.0.12).
                      — for REM-P0.2.B-03: registered, not scheduled; NOT a prerequisite of EXE-P0.2.B
                      — for EXE-P0.2.B: DONE. Executed, AI-verified (PASS), and human-approved
                        (a2d022f, 2026-09-27). 92/92 tests passing. Contract-level and fixture-based;
                        live Path A end-to-end baseline measurement: NOT DEMONSTRATED — explicitly
                        deferred (Gate P0.2, §18.10)
                      — for EXE-P0.2.C: NO — not executed, not authorized. Approve EXE-P0.2.B covers
                        only Sub-phase B
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```

*(The v1.0.13 status block above is retained as history; the v1.1.0 status block below supersedes it.)*

**v1.1.0 status (supersedes the v1.0.13 status block above, which is retained as history; structural amendment, not a state-refresh — §18.20 adopted, no unit executed by this correction itself):**

```text
PLAN READY            — YES
MODE B READY          — for EXE-P0.2.B: DONE (unchanged from v1.0.13).
                      — for EXE-P0.2.C: NOT EXECUTED. Issuing Execute EXE-P0.2.C now opens the §18.20
                        authorized path for Capability 2's remaining sub-phases (C through H) through
                        Capability Gate P0.2 (§18.20.B–C), per the migration point recorded at §18.20.O.
                        This correction does not itself execute, verify, or approve EXE-P0.2.C.
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```

*(The v1.1.0 status block above is retained as history; the v1.1.1 status block below supersedes it.)*

**v1.1.1 status (supersedes the v1.1.0 status block above, which is retained as history; further structural governance correction — HD-CE-17/18/19 implemented, no unit executed by this correction itself):**

```text
PLAN READY            — YES
MODE B READY          — for EXE-P0.2.B: DONE (unchanged from v1.0.13/v1.1.0).
                      — for EXE-P0.2.C: NOT EXECUTED. Unchanged repository-state fact. What is corrected
                        is the model's own internal consistency: Sub-phase F's NOT APPLICABLE disposition
                        (§18.5) now resolves to the distinct ### AI VERIFIED — CONTINUING (NOT APPLICABLE)
                        footer (§18.12.4, §18.20.R), not ordinary CONTINUING; and §18.15's "Capability
                        2.A has been approved" completion-only check now correctly recognizes CONTINUING/
                        CONTINUING (NOT APPLICABLE) as valid completion evidence within the same path
                        (§18.20.S), while a Gate-level or boundary-approval check is never so satisfied.
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```

*(The v1.0.5 status — `MODE B READY` for `REM-P0.1.A-01` — is superseded: `REM-P0.1.A-01`/`-02` are done and approved.)* *(The v1.0.6 status — `MODE B READY` for `REM-P0.1.B-01` — is superseded: `REM-P0.1.B-01` is done and approved.)* Neither `CODE COMPLETE` nor `BENCHMARK VALIDATED` is stated or implied by v1.0.7. *(The v1.0.7 status — `MODE B READY` for `REM-P0.1.B-02`, and `EXE-P0.2.B` NO on Gate P0.1 — is superseded: both conditions are resolved, and `EXE-P0.2.B` is now blocked on `SOURCE-GAP-EXECPLAN-07`/`-08`.)*

*(The v1.1.1 status block above is retained as history; the v1.1.20 status block below is the v1.1.20 proposal position, superseded by the v1.1.21 status block that follows it.)*

**v1.1.20 status (SUPERSEDED by v1.1.21; as proposed then: PROPOSED — PENDING EXPLICIT HUMAN APPROVAL — NOT EXECUTION-AUTHORIZED; EAIOC-DELIVERY-03/03A; no unit executed, verified or approved; Q1–Q13 pending explicit human approval):**

```text
PARENT VERSION        — v1.1.19 (HEAD 8913101 at preparation). It registers none of the five proposed units.
v1.1.20               — PROPOSED — PENDING EXPLICIT HUMAN APPROVAL — NOT EXECUTION-AUTHORIZED. Nothing in it
                        is in force until the human's explicit approval is recorded in the plan text.
Q1-Q13                — PROPOSED, PENDING EXPLICIT HUMAN APPROVAL (none approved, none rejected)
P0                    — CLOSED: Capability Gates P0.1-P0.6 approved by the human operator; not reopened
PLAN READY            — v1.1.19: unchanged. v1.1.20: NOT claimed; it is a proposal awaiting approval
MODE B READY          — for the five proposed units: not applicable in the parent version v1.1.19 (not registered there).
                        If the amendment is approved and committed they become REGISTERED / NOT EXECUTED;
                        REM-P0.4.B-01, REM-P0.1.B-03 and REM-P0.5.C-01 would then be eligible once the common
                        preconditions hold and would run only on the human's explicit Execute;
                        REM-P0.1.B-04 and REM-P0.6.C-01 would not be eligible until their predecessors are
                        executed, AI-verified and human-approved (section 18.14.9). Execution stays sequential.
                      — for EXE-P1.1.A: the revised note is not approved; for EXE-P1.1.B: BLOCKED
                        (SOURCE-GAP-EXECPLAN-45 open, criterion (2) not satisfied)
RUNNABLE PRODUCT      — NOT REACHED: no production composition root, provider port or honest measurement
                        producer exists; SOURCE-GAP-EXECPLAN-40 is open
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```

*(The v1.1.20 status block above is retained as history; the v1.1.21 status block below states the current position.)*

**v1.1.21 status (Q1–Q13 and two interpretations human-approved 2026-11-06, EAIOC-DELIVERY-04; five units REGISTERED / NOT EXECUTED; nothing executed, AI-verified or human-approved as an implementation):**

```text
PARENT VERSIONS       — v1.1.20 (b4f1140), a proposal; v1.1.19 (8913101) before it
v1.1.21               — Q1-Q13 + interpretations A and B: HUMAN-APPROVED 2026-11-06 (decisions only;
                        no implementation approved)
P0                    — CLOSED: Capability Gates P0.1-P0.6 approved by the human operator; not reopened
PLAN READY            — v1.1.21: YES for the five registered units, pending the operator's acceptance
                        of this version
MODE B READY          — NO unit is execution-authorized. REM-P0.4.B-01, REM-P0.1.B-03, REM-P0.5.C-01:
                        registered, NOT EXECUTED; candidates for pre-flight only; each may
                        become eligible once the common preconditions are re-verified at pre-flight (including
                        that v1.1.21 is committed) and runs only on the human's explicit Execute. Recommended
                        first unit: REM-P0.4.B-01 (advice, not an Execute). Execution stays sequential.
                      — for REM-P0.1.B-04: NOT YET ELIGIBLE (needs the three units above executed,
                        AI-verified and human-approved)
                      — for REM-P0.6.C-01: NOT YET ELIGIBLE (needs REM-P0.1.B-04 and the three before it)
                      — for EXE-P1.1.A: the revised note is not approved; for EXE-P1.1.B: BLOCKED
                        (SOURCE-GAP-EXECPLAN-45 open, criterion (2) not satisfied)
RUNNABLE PRODUCT      — NOT REACHED: no production composition root, provider port or honest measurement
                        producer exists; SOURCE-GAP-EXECPLAN-40 is open
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```
*(The v1.1.21 status block above is retained as history; the v1.1.22 status block below states the current position.)*

**v1.1.22 status (`REM-P0.4.B-01` executed `2abf4af` + `db79362`, AI-verified and human-approved 2026-11-14, EAIOC-DELIVERY-08; Requests A and B open; four other units REGISTERED / NOT EXECUTED; no unit execution-authorized):**

```text
PARENT VERSIONS       — v1.1.21 (829383a): Q1-Q13 + interpretations A and B human-approved 2026-11-06
REM-P0.4.B-01         — EXECUTED (2abf4af; corrective follow-up db79362), AI-VERIFIED
                        (PASS WITH DOCUMENTED NON-BLOCKING GAP), HUMAN-APPROVED 2026-11-14.
                        Full suite 346/346. Approval covers this unit and those two commits only.
OPEN (unregistered)   — Request A: currency of max_cost_per_request / max_monthly_cost (non-null policy
                        cost cap BLOCKs). Request B: no approved production tokenizer; nothing certified
                        (cost-capped and input-limited requests fail closed). No source gap closed.
P0                    — CLOSED: Capability Gates P0.1-P0.6 approved by the human operator; not reopened
PLAN READY            — v1.1.22: YES for the four remaining registered units, pending the operator's own
                        Execute for each
MODE B READY          — NO unit is execution-authorized. REM-P0.1.B-03, REM-P0.5.C-01: registered, NOT
                        EXECUTED; candidates for pre-flight only; each may become eligible once the
                        common preconditions are re-verified at pre-flight and runs only on the human's
                        explicit Execute. Recommended next: REM-P0.1.B-03 (advice, not an Execute).
                        Execution stays sequential.
                      — for REM-P0.1.B-04: NOT YET ELIGIBLE (REM-P0.4.B-01 prerequisite met; needs
                        REM-P0.1.B-03 and REM-P0.5.C-01 executed, AI-verified and human-approved)
                      — for REM-P0.6.C-01: NOT YET ELIGIBLE (needs REM-P0.1.B-04 and the two units
                        before it)
                      — for EXE-P1.1.A: the revised note is not approved; for EXE-P1.1.B: BLOCKED
                        (SOURCE-GAP-EXECPLAN-45 open, criterion (2) not satisfied)
CARRIED FORWARD       — into the REM-P0.5.C-01 and REM-P0.6.C-01 pre-flights: Requests A and B; the
                        cache-write limitation (the conservative input estimate is an upper bound only
                        while no provider-native cache write is requested or performed); four LOW
                        Architect documentation observations
RUNNABLE PRODUCT      — NOT REACHED: no production composition root, provider port or honest measurement
                        producer exists; SOURCE-GAP-EXECPLAN-40 is open
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```

*(The v1.1.22 status block above is retained as history; the v1.1.23 status block below states the current position.)*

**v1.1.23 status (`REM-P0.1.B-03` executed `7393cb0`, AI-verified and human-approved 2026-11-16, EAIOC-DELIVERY-10; INTEGRATED: NO; Requests A and B open; three other units REGISTERED / NOT EXECUTED; no unit execution-authorized):**

```text
PARENT VERSIONS       — v1.1.22 (464977b): REM-P0.4.B-01 human-approved 2026-11-14
                        v1.1.21 (829383a): Q1-Q13 + interpretations A and B human-approved 2026-11-06
REM-P0.1.B-03         — EXECUTED (7393cb0, parent 464977b), AI-VERIFIED, HUMAN-APPROVED 2026-11-16.
                        IMPLEMENTED yes / TESTED yes / INTEGRATED NO / AI-VERIFIED yes / HUMAN-APPROVED yes.
                        Tests: 422/422 full workspace (11 are user-owned untracked journey/* tests);
                        411/411 committed tree alone; 0 failures, 0 errors, 0 skipped; Java 25.0.1,
                        Maven 3.9.9, no heap cap. Original Architect/Reviewer/Verifier verdicts are
                        self-attested (commit message only); post-commit verification of 2026-11-16
                        (fresh read-only Verifier): CONFORMANT WITH DOCUMENTED GAPS.
                        Approval covers this unit and commit 7393cb0 only; Gate P0.1 not reopened.
LIMITATIONS (DoD 5)   — convention-enforced sanctioned path (public CostLedgerStore.write can bypass
                        ExecutionLedgerWriter); best-effort, non-atomic existence check; in-memory and
                        process-lifetime only (durable persistence ADR-gated: ADR-0001/0002/0006
                        PROPOSED); caller-asserted provenance, derivation inputs held outside an attempt
                        not enforced. None closed.
OPEN (unregistered)   — Request A: currency of max_cost_per_request / max_monthly_cost (non-null policy
                        cost cap BLOCKs). Request B: no approved production tokenizer; nothing certified
                        (cost-capped and input-limited requests fail closed). No source gap closed.
P0                    — CLOSED: Capability Gates P0.1-P0.6 approved by the human operator; not reopened
PLAN READY            — v1.1.23: YES for the three remaining registered units, pending the operator's own
                        Execute for each
MODE B READY          — NO unit is execution-authorized. REM-P0.5.C-01: registered, NOT EXECUTED; no
                        registered prerequisite among the five units; the next candidate for pre-flight
                        only; it may become eligible once the common preconditions are re-verified at
                        pre-flight and runs only on the human's explicit Execute REM-P0.5.C-01 (advice,
                        not an Execute). Execution stays sequential.
                      — for REM-P0.1.B-04: NOT YET ELIGIBLE (REM-P0.4.B-01 and REM-P0.1.B-03 prerequisites
                        met; needs REM-P0.5.C-01 executed, AI-verified and human-approved)
                      — for REM-P0.6.C-01: NOT YET ELIGIBLE (needs REM-P0.5.C-01 and REM-P0.1.B-04)
                      — for EXE-P1.1.A: the revised note is not approved; for EXE-P1.1.B: BLOCKED
                        (SOURCE-GAP-EXECPLAN-45 open, criterion (2) not satisfied)
CARRIED FORWARD       — into the REM-P0.5.C-01 and REM-P0.6.C-01 pre-flights: Requests A and B; the
                        cache-write limitation (the conservative input estimate is an upper bound only
                        while no provider-native cache write is requested or performed); four LOW
                        Architect documentation observations. Into the REM-P0.6.C-01 pre-flight: use
                        ExecutionLedgerWriter exclusively; record every attempt including a rejected
                        duplicate; the undecided Q9 reject-versus-same-result tension; the permanent
                        resubmission block after a failed first execution
RUNNABLE PRODUCT      — NOT REACHED: no production composition root, provider port or honest measurement
                        producer exists; SOURCE-GAP-EXECPLAN-40 is open
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```

*(The v1.1.23 status block above is retained as history; the v1.1.24 status block below states the current position.)*

**v1.1.24 status (`REM-P0.5.C-01` executed `f1b413e`, AI-verified and human-approved 2026-11-18, EAIOC-DELIVERY-11; INTEGRATED: NO; Requests A and B open; ADR-0005 PROPOSED; two other units REGISTERED / NOT EXECUTED; no unit execution-authorized):**

```text
PARENT VERSIONS       — v1.1.23 (4885b78): REM-P0.1.B-03 human-approved 2026-11-16
                        v1.1.22 (464977b): REM-P0.4.B-01 human-approved 2026-11-14
                        v1.1.21 (829383a): Q1-Q13 + interpretations A and B human-approved 2026-11-06
REM-P0.5.C-01         — EXECUTED (f1b413e, parent 4885b78), AI-VERIFIED, HUMAN-APPROVED 2026-11-18.
                        IMPLEMENTED yes / TESTED yes / INTEGRATED NO / AI-VERIFIED yes / HUMAN-APPROVED yes.
                        Tests: 471/471 full workspace (11 are user-owned untracked journey/* tests);
                        460/460 committed tree alone; 49 new; before the unit 422 and 411; 0 failures,
                        0 errors, 0 skipped; Java 25.0.1, Maven 3.9.9, no heap cap. Architect pre-flight
                        APPROVED WITH CONDITIONS (7 applied); Reviewer PASS WITH REQUIRED FOLLOW-UP then
                        PASS (delta round 1); Verifier CONFORMANT WITH DOCUMENTED GAPS (did not run
                        Maven); unit verdict PASS WITH DOCUMENTED NON-BLOCKING GAP.
                        Approval covers this unit and commit f1b413e only; ADR-0005 not ratified.
LIMITATIONS           — interim single-attempt provider-neutral port, not the full LLMProvider; no
                        production caller; ScriptedExecutionPort is a test double; no real vendor adapter;
                        input/output usage non-nullable (typed failure, never zeros) while other usage
                        stays null when unavailable; promptContent is a flattened string; result content
                        narrowed to String; maxOutputTokens >= 1 plausibility guard; no contract-test
                        base; failures carry no message/cause and map to no ControlPlaneError code
                        (REM-P0.6.C-01); non-null cacheWriteTokens is data only and invalidates the
                        REM-P0.4.B-01 upper-bound claim. None closed.
OPEN (unregistered)   — Request A: currency of max_cost_per_request / max_monthly_cost (non-null policy
                        cost cap BLOCKs). Request B: no approved production tokenizer; nothing certified
                        (cost-capped and input-limited requests fail closed). No source gap closed.
P0                    — CLOSED: Capability Gates P0.1-P0.6 approved by the human operator; not reopened
PLAN READY            — v1.1.24: YES for the two remaining registered units, pending the operator's own
                        Execute for each
MODE B READY          — NO unit is execution-authorized. REM-P0.1.B-04: registered, NOT EXECUTED; its
                        Dependencies cell (REM-P0.4.B-01, REM-P0.1.B-03, REM-P0.5.C-01) is now fully met;
                        a candidate for pre-flight only; it may become eligible once the common
                        preconditions of 18.14.9 (green full-workspace mvn clean test baseline at the
                        start, no uncommitted change inside its file scope) are re-verified at pre-flight
                        and runs only on the human's explicit Execute REM-P0.1.B-04 (advice, not an
                        Execute). Execution stays sequential.
                      — for REM-P0.6.C-01: NOT YET ELIGIBLE (needs REM-P0.1.B-04 executed, AI-verified
                        and human-approved)
                      — for EXE-P1.1.A: the revised note is not approved; for EXE-P1.1.B: BLOCKED
                        (SOURCE-GAP-EXECPLAN-45 open, criterion (2) not satisfied)
CARRIED FORWARD       — into the REM-P0.1.B-04 and REM-P0.6.C-01 pre-flights: Requests A and B; the
                        cache-write limitation (the conservative input estimate is an upper bound only
                        while no provider-native cache write is requested or performed); four LOW
                        Architect documentation observations; the REM-P0.1.B-03 items (use
                        ExecutionLedgerWriter exclusively; record every attempt including a rejected
                        duplicate; the undecided Q9 tension; the permanent resubmission block after a
                        failed first execution); the REM-P0.5.C-01 items (null usage maps to NOT_MEASURED,
                        never zero; an adapter that cannot report input/output tokens must fail; prompt
                        flattening and ControlPlaneError mapping belong to REM-P0.6.C-01)
RUNNABLE PRODUCT      — NOT REACHED: no production composition root, provider adapter or honest measurement
                        producer exists; SOURCE-GAP-EXECPLAN-40 is open
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```

*(The v1.1.24 status block above is retained as history; the v1.1.25 status block below states the current position.)*

**v1.1.25 status (`REM-P0.1.B-04` executed `ac194a8`, AI-verified and human-approved 2026-11-19, EAIOC-DELIVERY-12; INTEGRATED: NO; Requests A and B open; ADR-0005 PROPOSED; one registered post-Gate unit (REM-P0.6.C-01) REGISTERED / NOT EXECUTED; REM-P0.2.B-03, a separate Capability 2 remediation, also remains registered, not executed and unchanged; no unit execution-authorized):**

```text
PARENT VERSIONS       — v1.1.24 (ec507e7): REM-P0.5.C-01 human-approved 2026-11-18
                        v1.1.23 (4885b78): REM-P0.1.B-03 human-approved 2026-11-16
                        v1.1.22 (464977b): REM-P0.4.B-01 human-approved 2026-11-14
                        v1.1.21 (829383a): Q1-Q13 + interpretations A and B human-approved 2026-11-06
REM-P0.1.B-04         — EXECUTED (ac194a8, parent ec507e7), AI-VERIFIED, HUMAN-APPROVED 2026-11-19.
                        IMPLEMENTED yes / TESTED yes / INTEGRATED NO / AI-VERIFIED yes / HUMAN-APPROVED yes.
                        Tests: 536/536 full workspace (11 are user-owned untracked journey/* tests);
                        525/525 committed tree alone; 65 new; before the unit 471 and 460; 0 failures,
                        0 errors, 0 skipped; Java 25.0.1, Maven 3.9.9, no heap cap. Architect pre-flight
                        APPROVED WITH CONDITIONS (C1-C9 applied); Reviewer PASS WITH REQUIRED FOLLOW-UP
                        then PASS (delta round 1); Verifier CONFORMANT WITH DOCUMENTED GAPS (did not run
                        Maven); unit verdict PASS WITH DOCUMENTED NON-BLOCKING GAP.
                        Approval covers this unit and commit ac194a8 only; Gate P0.1 not reopened;
                        no integration approved; ADR-0005 not ratified.
LIMITATIONS           — verified requires the 16 retained members too (stricter than the row); provenance
                        for 17 members held in ProducedEntry, not the persisted record (64 cap); inferred
                        retained actual-token mappings and actual_cost; currency/pricing_version attribution
                        placeholders are not members (fixture-only edge, carried to REM-P0.6.C-01); cost left
                        not measured wherever cached-token inclusion, cache-write pricing or reasoning-token
                        pricing is undefined (a cache read or write above zero also blocks cost.input);
                        package-private evidence channel is the injection boundary; no logging; all
                        REM-P0.4.B-01, REM-P0.1.B-03 and REM-P0.5.C-01 limitations stand. None closed.
OPEN (unregistered)   — Request A: currency of max_cost_per_request / max_monthly_cost (non-null policy
                        cost cap BLOCKs). Request B: no approved production tokenizer; nothing certified
                        (cost-capped and input-limited requests fail closed). No source gap closed.
P0                    — CLOSED: Capability Gates P0.1-P0.6 approved by the human operator; not reopened
PLAN READY            — v1.1.25: YES for the one remaining registered post-Gate unit (REM-P0.6.C-01),
                        pending the operator's own Execute. (REM-P0.2.B-03, a Capability 2 remediation
                        registered since v1.0.11, also remains registered, not executed and not a
                        prerequisite of anything, unchanged.)
MODE B READY          — NO unit is execution-authorized. REM-P0.6.C-01: registered, NOT EXECUTED, NOT
                        AI-VERIFIED, NOT HUMAN-APPROVED; its Dependencies cell (REM-P0.4.B-01, REM-P0.1.B-03,
                        REM-P0.5.C-01, REM-P0.1.B-04) is now fully met; a candidate for pre-flight only;
                        its pre-flight must independently re-verify the common preconditions of 18.14.9
                        (green full-workspace mvn clean test baseline at the start, no uncommitted change
                        inside its file scope) and it runs only on the human's explicit Execute
                        REM-P0.6.C-01 (advice, not an Execute). Execution stays sequential.
                      — for EXE-P1.1.A: the revised note is not approved; for EXE-P1.1.B: BLOCKED
                        (SOURCE-GAP-EXECPLAN-45 open, criterion (2) not satisfied)
CARRIED FORWARD       — into the REM-P0.6.C-01 pre-flight, undecided: Requests A and B; the cache-write
                        limitation (the conservative input estimate is an upper bound only while no
                        provider-native cache write is requested or performed); four LOW Architect
                        documentation observations; the REM-P0.1.B-03 items (use ExecutionLedgerWriter
                        exclusively; record every attempt including a rejected duplicate; the Q9
                        reject-versus-same-result tension; the permanent resubmission block after a failed
                        first execution); the REM-P0.5.C-01 items (null usage maps to NOT_MEASURED, never
                        zero; an adapter that cannot report input/output tokens must fail; prompt-region
                        flattening and ControlPlaneError mapping); the REM-P0.1.B-04 items (use the
                        producer exclusively; supply LocalMeasurements and PricingResolution; the
                        attribution-placeholder edge)
RUNNABLE PRODUCT      — NOT REACHED: no production composition root, provider adapter or integrated
                        measurement producer exists; SOURCE-GAP-EXECPLAN-40 is open
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```

*(The v1.1.25 status block above is retained as history; the v1.1.26 status block below states the current position.)*

*(2026-12-08: the v1.1.26 block below is historical as a position summary only; its limitations, open items and qualifications stay in force unless a later record supersedes them. See "Position at v1.1.47", §18.18.)*

**v1.1.26 status (`REM-P0.6.C-01` executed `158609a`, AI-verified and human-approved 2026-11-27; `REM-P0.6.C-02` registered, not executed; no real provider; Requests A and B open; ADR-0005 PROPOSED; no unit execution-authorized):**

```text
PARENT VERSIONS       — v1.1.25 (ab32603): REM-P0.1.B-04 human-approved 2026-11-19
                        v1.1.24 (ec507e7): REM-P0.5.C-01 human-approved 2026-11-18
                        v1.1.23 (4885b78): REM-P0.1.B-03 human-approved 2026-11-16
                        v1.1.22 (464977b): REM-P0.4.B-01 human-approved 2026-11-14
                        v1.1.21 (829383a): Q1-Q13 + interpretations A and B human-approved 2026-11-06
REM-P0.6.C-01         — EXECUTED (158609a, parent ab32603), AI-VERIFIED, HUMAN-APPROVED 2026-11-27.
                        IMPLEMENTED yes / TESTED yes / COMMITTED yes / AI-VERIFIED yes / HUMAN-APPROVED yes.
                        Composition root + central execution layer exist; proved against a deterministic
                        test adapter only; NO real provider. Tests 567/567 full workspace (31 new; last run
                        before the commit on identical files; not re-run after it); 0 failures, 0 errors,
                        0 skipped; Java 25.0.1, Maven 3.9.9. Architect APPROVED WITH CONDITIONS; Reviewer
                        PASS WITH REQUIRED FOLLOW-UP (fixed; final two test-only LOW fixes not independently
                        re-reviewed); Verifier CONFORMANT WITH DOCUMENTED GAPS; unit verdict PASS WITH
                        DOCUMENTED NON-BLOCKING GAP (subagent verdicts: self-attested). Approval covers this
                        unit and commit 158609a only; no gate approved; ADR-0005 not ratified.
LIMITATIONS           — duplicate admission best-effort, not atomic; a failed first execution consumes its
                        request id (no retry semantics defined); no durable audit sink (SOURCE-GAP-EXECPLAN-01/
                        -35); interim prompt-region flattening; production requests BLOCKed or refused until a
                        provider adapter, a framing-allowance value and (hard constraints) Request B exist;
                        no reconciliation-skipped test; journey-hash evidence self-recorded; no design record.
                        SOURCE-GAP-EXECPLAN-40: implementation remediation delivered, gap NOT closed.
REM-P0.6.C-02         — (v1.1.27: EXECUTED, REVIEWED PASS WITH DOCUMENTED GAPS, HUMAN-APPROVED 2026-11-28 as a
                        bounded measurement unit via the operator's bounded authorization; see 18.14.9 row.
                        The v1.1.26 wording below is history. No gate approved; EXE-P0.2.B not authorized.)
                        v1.1.26: REGISTERED / NOT EXECUTED (E1: local layer-overhead measurement experiment;
                        measurement-only, non-provider, no production or pom change). Prerequisite:
                        REM-P0.6.C-01 committed and approved (met). NOT prerequisites: Request A, Request B,
                        provider selection, credentials, adapter, real-provider execution, real pricing,
                        certified tokenizer. H-R1 (REM prefix) accepted provisionally for this unit only.
                        Requires a separate explicit Execute REM-P0.6.C-02.
OPEN (unregistered)   — Request A: currency of max_cost_per_request / max_monthly_cost (non-null policy
                        cost cap BLOCKs). Request B: no approved production tokenizer; nothing certified
                        (cost-capped and input-limited requests fail closed). No source gap closed.
P0                    — CLOSED: Capability Gates P0.1-P0.6 approved by the human operator; not reopened
PLAN READY            — v1.1.26: YES for REM-P0.6.C-02 (registered, pending the operator's own Execute).
                        (REM-P0.2.B-03, registered since v1.0.11, remains registered, not executed, and not a
                        prerequisite of anything, unchanged.)
MODE B READY          — NO unit is execution-authorized. REM-P0.6.C-02: registered, NOT EXECUTED; its pre-flight
                        must independently re-verify the common preconditions of 18.14.9 and it runs only on the
                        human's explicit Execute REM-P0.6.C-02. Execution stays sequential.
                      — for EXE-P1.1.A: the revised note is not approved; for EXE-P1.1.B: BLOCKED
                        (SOURCE-GAP-EXECPLAN-45 open, criterion (2) not satisfied)
CARRIED FORWARD       — a provider adapter needs its own human decision beyond Q12; a framing-allowance value
                        must be operator-supplied and labelled; Requests A and B; the cache-write limitation;
                        the C-01 residuals above; the Q7 open question (durable evidence for warning-only runs)
RUNNABLE PRODUCT      — NOT REACHED: the first runnable request path exists against a deterministic test
                        adapter only; no provider adapter, credentials or real measurement exists
CODE COMPLETE         — not reached
BENCHMARK VALIDATED   — not reached
```

P0 completion, once Mode B finishes all six Capability Gates, does **not** automatically imply: production readiness, enterprise-scale readiness, P1–P5 readiness, any ADR's acceptance, final infrastructure selection, or proven business savings — restated verbatim from the generation prompt's own §37, since this is the single most consequential boundary statement in the entire execution-planning exercise.

---

## Final Report — Summary Sections (A–V)

### A. Technology Baseline Summary
Fourteen technology areas validated against the frozen architecture; zero conflicts found; one new, non-ADR, explicitly-recorded decision (Java/Spring Boot as the P0 language, §6/§39); one judgment call flagged as open to revision (Python deferral for Capability 2, §6 row 5). Full classification table: §6.

### B. Runtime Allocation Summary
All six in-scope capabilities run in the Java 25/Spring Boot 4.1.x core (§10). No polyglot split in this slice.

### C. Request-Critical Core Summary
All six capabilities classified Hot except Capability 2 (Warm at P0 scope, high future Python-extraction candidacy) — §11.

### D. Data Architecture Summary
Two stateful surfaces (Token Ledger, `EvaluationRun`), both tenant-scoped in-memory reference stores for this slice, gated toward a durable store only by ADR-0001/0002's eventual acceptance — §12.

### E. Deployment Evolution
Stage 1 (Docker Compose reference environment) is this slice's own target; Stages 2–6 (standalone service → containerized → Kubernetes/Helm → enterprise → embedded/SDK) are explicitly deferred — §16, §33.

### F. Polyglot Evolution
Phase 1 (Java core) is this slice's own scope; Phases 2–4 (Python, Go, specialized runtimes) are explicitly deferred, never treated as an objective in themselves — §10, §32 (brainstorm-cited).

### G. P0 Critical Path
Capability 1 → 2 → 3 (no cross-dependency among these three, but executed strictly sequentially, never in parallel — §18.2–§18.3) → 4 (needs 1) → 5 (needs 3, 4) → 6 (needs 1) — §18.3, §48.

### H. P0 Execution Sequence
Six capabilities, 8 lifecycle sub-phases (A–H) each = 48 atomic `EXE-P0.<n>.<letter>` execution units, plus 6 Capability Gates (review/promotion checkpoints — no ID, no commit) = 54 total gated checkpoints across the P0 tier — §18.4–18.10. From v1.0.4, every unit is AI-verified before human approval and every Gate is AI-verified before human Gate approval (§18.12, §18.11.6); N/A units carry no commit (§18.16); history-specific remediation units (`REM-P0.1.A-01`/`-02`, §18.14) are additional corrective checkpoints outside this count. *(v1.0.10: so are `REM-P0.1.B-01`/`-02` and the pre-execution remediation `REM-P0.2.B-01`, §18.14.4, §18.14.7.)* *(v1.0.11: and `REM-P0.2.B-02`/`-03`, §18.14.8.)* *(v1.1.0: §18.20 adopts continuous execution within an authorized Capability path, effective from `EXE-P0.2.C`; the 48+6=54 count and the one-commit-per-changing-unit rule are unchanged — §18.20.L.)* *(v1.1.1: N/A sub-phases (still no commit, §18.16) that are path-internal now correctly emit `AI VERIFIED — CONTINUING (NOT APPLICABLE)` rather than ordinary `CONTINUING`, §18.20.R; the 48+6=54 count is unaffected.)*

### I. First Proving Slice
Docker Compose reference environment; Path A (baseline) vs. Path B (through the six-capability EAIOC substrate); no optimization savings claimed yet, only overhead measured honestly — §16–17.

### J. ADR Dependency Map
Zero of six ADRs block any in-scope capability; two (0004, 0005) are loosely touched via interim/moot dispositions — §39.

### K. Source-Gap Implementation Register
Four `SOURCE-GAP-EXECPLAN-NN` entries — §38: `SOURCE-GAP-EXECPLAN-01` — non-blocking; `SOURCE-GAP-EXECPLAN-02` — non-blocking; `SOURCE-GAP-EXECPLAN-03` — non-blocking; `SOURCE-GAP-EXECPLAN-04` (shared-core ownership, added v1.0.4) — **blocking implementation-side gap until remediation**: plan side resolved; implementation side open until remediation completes, blocking `EXE-P0.2.B`/`EXE-P0.3.B` — §18.13–§18.15. **v1.0.6:** `-04`'s implementation side is now closed by the approved `REM-P0.1.A-01`/`-02`. It adds `SOURCE-GAP-EXECPLAN-05` (22 `SOURCE-UNRESOLVED` ledger types) and `-06` (availability vs. `unverified`), both blocking `REM-P0.1.B-02` until decided, and the contradiction `CONTRA-EXECPLAN-01` (`INTF-047` vs §27.1; resolved at source, implementation remediation pending). **Current (v1.0.8/v1.0.9):** nine entries — `-01`–`-03` non-blocking; `-04` closed (implementation side, `REM-P0.1.A-01`/`-02`); `-05`/`-06` resolved (v1.0.7, DB-2); `-07`/`-08` **blocking `EXE-P0.2.B`** (added v1.0.8); `-09` non-blocking (added v1.0.8). `CONTRA-EXECPLAN-01` is closed at source and in code (`c378dc9`). **v1.0.10:** unchanged gap list; `-07`/`-08` remain **OPEN** and blocking, with remediation unit `REM-P0.2.B-01` registered (not started, §18.14.7). **v1.0.11:** `REM-P0.2.B-01` executed and approved; `-07`/`-08` resolved at source and `-09` narrowed (§38 status updates), `-10` to `-15` added (fifteen entries); `REM-P0.2.B-02`/`-03` registered, not executed (§18.14.8); `EXE-P0.2.B` not yet executable. **v1.0.12:** `REM-P0.2.B-02` executed, AI-verified (`PASS`) and human-approved (`bf74ac3`, 2026-09-27), clearing that named precondition; `REM-P0.2.B-03` remains registered, not executed, not a prerequisite; `EXE-P0.2.B` still not yet executable pending its own pre-flight, a fresh §18.15 guard check, and a Code Architect re-assessment. Gap list unchanged. **v1.0.13:** `EXE-P0.2.B` executed, AI-verified (`PASS`) and human-approved (`a2d022f`, 2026-09-27; 92/92 tests); `EXE-P0.2.C` not executed, not authorized; Capability Gate P0.2 not authorized. Gap list unchanged. **v1.1.0:** no new source gap; §18.20 (Continuous Phase-Driven Execution Model) adopted, effective prospectively from `EXE-P0.2.C`; `EXE-P0.2.C` remains not executed, not authorized by this correction itself. Gap list unchanged. **v1.1.1:** no new source gap; HD-CE-17/18/19 implemented (N/A continuation footer, §18.15 completion-guard semantics, three v1.1.0 drafting omissions fixed); `EXE-P0.2.C` remains not executed, not authorized by this correction itself. Gap list unchanged.

### L. Requirement Coverage Summary
Nine distinct requirement IDs directly touched (`OBJ-011/012`, `AC-001/002/005/015/017`, `SEC-001`, `TECH-001`), all `FULLY TRACED` per `requirements-traceability.md` — §40.

### M. Acceptance-Criteria Coverage Summary
Five ACs directly touched, all `FULLY TRACED`, none `PARTIALLY TRACED`/blocked — §41.

### N. Edge-Case Coverage
One cross-cutting edge case (`EC-077`); no dedicated edge case found for four of the six capabilities, recorded honestly — §42.

### O. Scenario Coverage
No scenario validates build sequencing itself (consistent with `implementation-plan.md`'s own finding); per-capability `NO DEDICATED SCENARIO` findings recorded honestly, not fabricated — §43.

### P. Security Coverage
No governance component built; every capability's own fail-open/fail-closed disposition checked against `security.md`'s invariants — §24, §44.

### Q. Performance/Benchmark Plan
No numeric target asserted; §17's measurement mechanism is the path to an honest first figure, once built — §30, §46.

### R. Known Open Questions
Package placement for two capabilities (§9); Capability 2's eventual runtime split (§6 row 5); interim telemetry-sink durability once ADR-0004 resolves (§38).

### S. Deferred Decisions
Five ADRs; exact package placement for two capabilities; P1–P5 atomic decomposition — §51.

### T. Implementation Risks
Four risks recorded with mitigations, none blocking — §49.

### U. Final Validation
Zero conflicts between the technology baseline and the frozen architecture; zero ADR blockers; zero requirement-traceability blockers for this slice's own requirement set; four execution-plan source gaps recorded, not silently omitted — `SOURCE-GAP-EXECPLAN-01`, `-02`, `-03` non-blocking; `SOURCE-GAP-EXECPLAN-04` a **blocking implementation-side gap until remediation** (plan side resolved; implementation side open until remediation completes), and the current blocker for `EXE-P0.2.B`. **v1.0.6:** `-04` closed on the implementation side by the approved A remediation. `-05` and `-06` block `REM-P0.1.B-02` until decided. `CONTRA-EXECPLAN-01` is resolved at source, with its implementation remediation pending; it is the current Capability 1 Gate blocker.

### V. Readiness Boundary
PLAN READY (this document) ≠ IMPLEMENTATION READY (already true per `implementation-readiness-gate.md`, independently) ≠ CODE COMPLETE / TEST COMPLETE / BENCHMARK VALIDATED / PRODUCTION READY / ENTERPRISE SCALE READY (none reached, none implied) — §52.

---

## Execution Plan Readiness

Per this document's own required self-check: (1) the technology baseline was validated line-by-line against the frozen architecture and every open ADR, with zero conflicts found and every deferred technology explicitly classified (§6). (2) All six in-scope P0 capabilities were decomposed into atomic `EXE-P0.<n>.<letter>` units carrying every field the generation prompt's §10 requires, compacted at the capability level only where a field is genuinely sub-phase-invariant (§18.2, disclosed as a methodology choice, not a silent omission). (3) Module boundaries were checked against `conventions.md` §2.1 directly; two genuine gaps were found and recorded honestly rather than papered over (§9, `SOURCE-GAP-EXECPLAN-02`). (4) No ADR blocks this execution slice (§39, independently re-confirmed against `implementation-readiness-gate.md` §9's own table). (5) Requirements/acceptance-criteria traceability for this slice's specific requirement set is fully clear (§40–41). (6) Three new, non-blocking source gaps were recorded (§38) rather than invented around. (7) P1–P5 are explicitly not atomized, consistent with `implementation-readiness-gate.md` §26's own finding that P0 clearance does not unlock P1 (§19–23). (8) The readiness-boundary distinctions (§52) are stated explicitly, matching this project's own established discipline of never letting a planning artifact imply more than it has actually verified. (9) File-scope discipline was maintained — only `docs/execution-plan.md` was created this generation; no upstream, sibling, or ADR document was modified.

*The paragraph above is the original v1.0.0 generation self-check, retained as history.* Its original closing conclusion — which found no blocking issue and declared the plan ready for Mode B — held at generation time, when no unit had yet run. It is **superseded** by the current readiness conclusion below and must not be read as current guidance.

*(2026-12-08: the "Current readiness conclusion" paragraphs for v1.0.10 to v1.1.1 below are historical. See "Position at v1.1.47", §18.18. This is a historical position statement; its recorded limitations and applicable constraints remain in force unless superseded by an explicitly authorized decision.)*

**Current readiness conclusion (v1.0.10; v1.0.9 added execution assistance, §18.19; v1.0.10 registers `REM-P0.2.B-01`, §18.14.7, without changing `EXE-P0.2.B`'s readiness).** *(Supersedes the v1.0.5 wording of items 8 and 9 and of the readiness statement; items 1–7 and 10 are unchanged in substance.)*

1. **Technology baseline:** its validation is unchanged (§6): zero conflicts, and all six ADRs remain `PROPOSED`. *(As of v1.0.10; `ADR-0007` was added later, 2026-10-08, and is `ACCEPTED`; `ADR-0001`–`ADR-0006` are still `PROPOSED` — see `docs/adr/0000-index.md`.)*
2. **Counts:** P0 contains **48** atomic `EXE-P0.<n>.<letter>` execution units (8 lifecycle sub-phases A–H × 6 capabilities) plus **6** Capability Gates, for **54** gated checkpoints. The remediation units `REM-P0.1.A-01`/`-02`, `REM-P0.1.B-01`/`-02` and `REM-P0.2.B-01` sit outside these counts.
3. **Gate:** the Capability Gate is separate from A–H — a post-lifecycle review/promotion checkpoint with no `EXE-P0` ID and no implementation commit.
4. **Sequencing:** strict sequential execution is unchanged — one capability and one unit at a time.
5. **AI verification first:** AI Verification precedes human approval for every unit (§18.12). AI Gate Verification precedes human Gate approval (§18.11.6).
6. **Human approval:** it is always explicit (`Approve …`) and never simulated.
7. **No automatic chaining:** no test result, commit, AI PASS, or closed Gate authorizes the next unit (§18.11.12).
8. **Current blocker (v1.0.8):** `SOURCE-GAP-EXECPLAN-07` (no baseline measurement has both a field mapping and a request-to-measurement retrieval contract) and `SOURCE-GAP-EXECPLAN-08` (no BASELINE-only representation for INTF-030's non-nullable comparison-dependent fields), recorded with the operator's HQ-1 to HQ-6 decisions (§18.14.6). `CONTRA-EXECPLAN-01` is closed at source and in code (`REM-P0.1.B-02`, `c378dc9`). `SOURCE-GAP-EVAL-01` remains open.
9. **Repository position:** as recorded in §18.18.
   - Capability 1: **closed** — A–E, G, H executed and approved; F `NOT APPLICABLE`; `REM-P0.1.A-01`/`-02`, `REM-P0.1.B-01`/`-02` done and approved; Capability Gate P0.1 approved (2026-09-23).
   - Capability 2: `EXE-P0.2.A` executed and approved; `REM-P0.2.B-01` registered, not started (v1.0.10, §18.14.7); `EXE-P0.2.B` blocked on `SOURCE-GAP-EXECPLAN-07`/`-08` (open).
10. **Scope of this correction:** documentation/governance only. No source code, test, contract, or `control_plane/` file changed.

> **PLAN READY: YES — after this v1.0.10 correction.**
>
> **MODE B READY for `REM-P0.2.B-01`: once this v1.0.10 correction is committed (subject to its own pre-flight).**
>
> **MODE B READY for `EXE-P0.2.B`: NO — `SOURCE-GAP-EXECPLAN-07`/`-08` are OPEN. They must first be closed by a user-directed source-contract correction that follows `REM-P0.2.B-01` (§18.14.7). Capability Gate P0.1 is approved and the §18.15 guard passes.**

The next executable unit, once this correction is committed, is `REM-P0.2.B-01` (`Execute REM-P0.2.B-01`). `EXE-P0.2.B` may be re-issued only after that unit is approved **and** a user-directed source-contract correction closes `SOURCE-GAP-EXECPLAN-07`/`-08`, with a Code Architect re-assessment before any code. *(The v1.0.9 wording — "No unit is currently executable" — is superseded.)*

*(The conclusion above is the v1.0.10 conclusion, retained as history; the v1.0.11 conclusion below supersedes it.)*

**Current readiness conclusion (v1.0.11; v1.0.10 registered `REM-P0.2.B-01`, §18.14.7; v1.0.11 promotes its decisions (DB-3) and registers `REM-P0.2.B-02`/`-03`, §18.14.8).** *(Items 1 and 3–7 of the v1.0.10 conclusion are unchanged; items 2 and 8–10 are restated.)*

- **Item 2 — counts:** 48 atomic units + 6 Capability Gates = 54 gated checkpoints, unchanged. The remediation units `REM-P0.1.A-01`/`-02`, `REM-P0.1.B-01`/`-02`, `REM-P0.2.B-01`, `REM-P0.2.B-02` and `REM-P0.2.B-03` sit outside these counts.
- **Item 8 — current condition for `EXE-P0.2.B`:** `SOURCE-GAP-EXECPLAN-07`/`-08` are resolved at source (§38 status updates); the retrieval realization `REM-P0.2.B-02` must first be executed, AI-verified and approved (§18.14.8, §18.15). `SOURCE-GAP-EVAL-01`: OPEN (unchanged). `SOURCE-GAP-IRG-02`: OPEN (unchanged).
- **Item 9 — repository position (§18.18):** Capability 1 closed. Capability 2: `EXE-P0.2.A` executed and approved; `REM-P0.2.B-01` executed (`e4cf1f5`), AI-verified and approved; `REM-P0.2.B-02`/`-03` registered, not executed; `EXE-P0.2.B` not yet executable (requires `REM-P0.2.B-02`).
- **Item 10 — scope of this correction:** documentation, governance and source-contract text. Changed: `docs/interfaces.md` (contract text), `docs/eval.md` and `docs/implementation-plan.md` (additive correction notes), `docs/execution-plan.md`, `docs/execution-plan-p0-steps.md` (operator runbook; the plan wins on any conflict), root `CLAUDE.md` (governance state only). No source code, test, `control_plane/` file, count or existing unit ID changed.

> **PLAN READY: YES — after this v1.0.11 correction.**
>
> **MODE B READY for `REM-P0.2.B-02`: once this v1.0.11 correction is committed (subject to its own pre-flight).** `REM-P0.2.B-03` is registered and not scheduled; it is not a prerequisite of `EXE-P0.2.B`.
>
> **MODE B READY for `EXE-P0.2.B`: NOT YET — `SOURCE-GAP-EXECPLAN-07`/`-08` are resolved at source (§38), but the retrieval realization `REM-P0.2.B-02` must first be executed, AI-verified and approved (§18.14.8, §18.15). `EXE-P0.2.B` is a contract-level, fixture-based unit; live Path A end-to-end baseline measurement: NOT DEMONSTRATED — explicitly deferred (§18.14.8; Gate P0.2, §18.10).**

The next executable unit, once this correction is committed, is `REM-P0.2.B-02` (`Execute REM-P0.2.B-02`). `EXE-P0.2.B` may be re-issued only after that unit is approved, with a pre-flight (§18.19.3), the §18.15 guard and a Code Architect re-assessment before any code; only the concrete failure mechanism of the no-measurement outcome (`SOURCE-GAP-EXECPLAN-13`, narrowed) is a unit-level matter at that pre-flight; the outcome itself is decided (operation failure). *(The v1.0.10 wording — `Execute REM-P0.2.B-01` as the next unit — is superseded.)*

*(The conclusion above is the v1.0.11 conclusion, retained as history; the v1.0.12 conclusion below supersedes it.)*

**Current readiness conclusion (v1.0.12; documentation-only state refresh recording `REM-P0.2.B-02`'s completed execution).** *(Items 1–7 and 10 of the v1.0.11 conclusion are unchanged; items 8–9 are restated, and the next-executable-unit statement is updated.)*

- **Item 8 — current condition for `EXE-P0.2.B`:** `SOURCE-GAP-EXECPLAN-07`/`-08` are resolved at source (§38 status updates, unchanged); the retrieval realization `REM-P0.2.B-02` has been executed, AI-verified (`PASS`) and human-approved (`bf74ac3`, 2026-09-27) — that named precondition is cleared. `EXE-P0.2.B` remains not yet executable: its own pre-flight (§18.19.3), a fresh §18.15 guard check, and a Code Architect re-assessment have not yet run. `SOURCE-GAP-EVAL-01`: OPEN (unchanged). `SOURCE-GAP-IRG-02`: OPEN (unchanged).
- **Item 9 — repository position (§18.18):** Capability 1 closed. Capability 2: `EXE-P0.2.A` executed and approved; `REM-P0.2.B-01` executed (`e4cf1f5`), AI-verified and approved; `REM-P0.2.B-02` executed (`bf74ac3`), AI-verified (`PASS`) and approved (2026-09-27); `REM-P0.2.B-03` registered, not executed, not a prerequisite; `EXE-P0.2.B` still not yet executable (its own pre-flight/guard-check/Architect re-assessment pending).

> **PLAN READY: YES.**
>
> **MODE B READY for `REM-P0.2.B-02`: DONE — executed, AI-verified (`PASS`), and human-approved (`bf74ac3`, 2026-09-27).** `REM-P0.2.B-03` is registered and not scheduled; it is not a prerequisite of `EXE-P0.2.B`.
>
> **MODE B READY for `EXE-P0.2.B`: NOT YET — `SOURCE-GAP-EXECPLAN-07`/`-08` are resolved at source (§38), and the retrieval realization `REM-P0.2.B-02` is now executed, AI-verified and approved (§18.14.8, §18.15). What remains is `EXE-P0.2.B`'s own pre-flight (§18.19.3), a fresh §18.15 guard check against the now-existing retrieval realization, and a Code Architect re-assessment — none of which has run. `EXE-P0.2.B` is a contract-level, fixture-based unit; live Path A end-to-end baseline measurement: NOT DEMONSTRATED — explicitly deferred (§18.14.8; Gate P0.2, §18.10).**

The next executable unit, once this correction is committed, is `EXE-P0.2.B` (`Execute EXE-P0.2.B`), subject to its own pre-flight (§18.19.3), the §18.15 guard (with its v1.0.11 addition) and a Code Architect re-assessment before any code; only the concrete failure mechanism of the no-measurement outcome (`SOURCE-GAP-EXECPLAN-13`, narrowed) is a unit-level matter at that pre-flight; the outcome itself is decided (operation failure). `REM-P0.2.B-03` remains registered, optional, and not a prerequisite. *(The v1.0.11 wording — `Execute REM-P0.2.B-02` as the next unit — is superseded.)*

*(The conclusion above is the v1.0.12 conclusion, retained as history; the v1.0.13 conclusion below supersedes it.)*

**Current readiness conclusion (v1.0.13; documentation-only state refresh recording `EXE-P0.2.B`'s completed execution).** *(Items 1–7 and 10 of the v1.0.11 conclusion are unchanged; items 8–9 are restated, and the next-executable-unit statement is updated.)*

- **Item 8 — current condition for `EXE-P0.2.C`:** `EXE-P0.2.B` has been executed, AI-verified (`PASS`) and human-approved (`a2d022f`, 2026-09-27) — 92/92 tests passing. `EXE-P0.2.C` (Integration) has not been executed and is not authorized; `Approve EXE-P0.2.B` covers only Sub-phase B (§18.11.12, no automatic chaining). `SOURCE-GAP-EVAL-01`: OPEN (unchanged). `SOURCE-GAP-IRG-02`: OPEN (unchanged).
- **Item 9 — repository position (§18.18):** Capability 1 closed. Capability 2: `EXE-P0.2.A` executed and approved; `REM-P0.2.B-01`/`REM-P0.2.B-02` executed, AI-verified and approved; `REM-P0.2.B-03` registered, not executed, not a prerequisite; `EXE-P0.2.B` executed (`a2d022f`), AI-verified (`PASS`) and human-approved (2026-09-27); `EXE-P0.2.C` not executed, not authorized; Capability Gate P0.2 not authorized.

> **PLAN READY: YES.**
>
> **MODE B READY for `EXE-P0.2.B`: DONE — executed, AI-verified (`PASS`), and human-approved (`a2d022f`, 2026-09-27).** 92/92 tests passing. Reviewed by Architect (`APPROVED FOR IMPLEMENTATION`), Reviewer (`PASS WITH REQUIRED FOLLOW-UP`, resolved), and Verifier (`CONFORMANT WITH DOCUMENTED GAPS`); the Architect/Reviewer/Verifier routing ran after implementation rather than before, a disclosed deviation from §18.19.4/§18.19.5's normal sequence that produced no required design change. `EXE-P0.2.B` remains a contract-level, fixture-based unit; live Path A end-to-end baseline measurement: NOT DEMONSTRATED — explicitly deferred (§18.14.8; Gate P0.2, §18.10).
>
> **MODE B READY for `EXE-P0.2.C`: NOT YET — not executed, not authorized.** `Approve EXE-P0.2.B` approved only Sub-phase B; `EXE-P0.2.C` needs its own explicit `Execute EXE-P0.2.C`, its own pre-flight, and its own AI Verification before any human approval. Capability Gate P0.2 is reachable only after Sub-phases C–H are each separately executed and approved.

The next executable unit, once this correction is committed, is `EXE-P0.2.C` (`Execute EXE-P0.2.C`), subject to its own pre-flight (§18.19.3) and routing. `REM-P0.2.B-03` remains registered, optional, and not a prerequisite. *(The v1.0.12 wording — `Execute EXE-P0.2.B` as the next unit — is superseded.)*

*(The conclusion above is the v1.0.13 conclusion, retained as history; the v1.1.0 conclusion below supersedes it.)*

**Current readiness conclusion (v1.1.0; structural execution-authorization amendment adopting §18.20, per the frozen HD-CE-01–HD-CE-16 human decision register — not a state refresh; decides no new fact about repository state).** *(Items 1–7 and 10 of the v1.0.11 conclusion are unchanged in substance; item 7's "no automatic chaining" is now qualified, not repealed, by §18.20 — see §18.11.12's own annotation. Items 8–9 are restated below.)*

- **Item 7 — no automatic chaining, qualified:** §18.11.12's rule is retained verbatim and annotated `SUPERSEDED BY §18.20` — it remains fully governing outside a §18.20 authorized path. Within such a path, §18.20.P's "NO UNAUTHORIZED CHAINING" is the current authoritative statement: no success signal ever expands what is authorized; only automatic continuation strictly inside an already-authorized path is newly permitted.
- **Item 8 — current condition for `EXE-P0.2.C`:** unchanged from v1.0.13 as a repository-state fact — `EXE-P0.2.C` has not been executed and is not authorized by anything that has happened so far. What changes is the *meaning* of issuing `Execute EXE-P0.2.C` going forward: per §18.20.B–C, it will open the authorized path for Capability 2's remaining sub-phases (C–H) through Capability Gate P0.2, rather than authorizing only Sub-phase C. `SOURCE-GAP-EVAL-01`: OPEN (unchanged). `SOURCE-GAP-IRG-02`: OPEN (unchanged).
- **Item 9 — repository position (§18.18):** unchanged from v1.0.13 — Capability 1 closed; Capability 2: A and B executed and approved (historical, under the prior model, §18.20.O); `REM-P0.2.B-01`/`REM-P0.2.B-02` executed and approved; `REM-P0.2.B-03` registered, not executed, classified `Optional` (§18.20.J); `EXE-P0.2.C` not executed, not authorized; Capability Gate P0.2 not authorized.
- **Item 11 — new in this correction:** §18.20 is adopted as this document's authoritative continuous-execution model, effective prospectively from `EXE-P0.2.C` (§18.20.O). It is not yet operative in practice: `.claude/agents/eaioc-p0-execution-orchestrator.md` and `.claude/skills/eaioc-execution-governance/SKILL.md` are unchanged by this correction and continue to implement only the pre-existing per-unit model until they are separately amended to match §18.20 (§18.20.Q).

> **PLAN READY: YES.**
>
> **MODE B READY for `EXE-P0.2.B`: DONE (unchanged from v1.0.13).**
>
> **MODE B READY for `EXE-P0.2.C`: NOT YET EXECUTED — not executed, not authorized by this correction.** Once issued, `Execute EXE-P0.2.C` opens the §18.20 authorized path for Capability 2's remaining sub-phases through Capability Gate P0.2 (§18.20.B–C, §18.18's v1.1.0 sequence block) — subject to its own pre-flight (§18.19.3), routing, and every §18.20.K blocking condition.

The next executable unit is unchanged: `EXE-P0.2.C` (`Execute EXE-P0.2.C`), subject to its own pre-flight (§18.19.3) and routing — now understood, per §18.20, as opening the path through Capability Gate P0.2 rather than authorizing only Sub-phase C. `REM-P0.2.B-03` remains registered, `Optional` (§18.20.J), and not a prerequisite. *(The v1.0.13 reading of `Execute EXE-P0.2.C` as authorizing only Sub-phase C is superseded for `EXE-P0.2.C` onward; it remains the accurate historical reading of every unit executed before this correction.)*

*(The conclusion above is the v1.1.0 conclusion, retained as history; the v1.1.1 conclusion below supersedes it.)*

*(2026-12-08: historical, despite its title. See "Position at v1.1.47", §18.18. This is a historical position statement; its recorded limitations and applicable constraints remain in force unless superseded by an explicitly authorized decision.)*

**Current readiness conclusion (v1.1.1; further structural governance correction implementing HD-CE-17/18/19 — not a new decision round, not implementation, decides no new fact about repository state).** *(All items of the v1.1.0 conclusion remain unchanged in substance; this correction fixes the model's own internal consistency, not repository state.)*

- **N/A continuation (HD-CE-17, §18.20.R):** a path-internal `NOT APPLICABLE` sub-phase now correctly emits the distinct `### AI VERIFIED — CONTINUING (NOT APPLICABLE)` footer — never ordinary `CONTINUING`, which the v1.1.0 text incorrectly showed at §18.18's Capability 2 Sub-phase F step (now corrected). No commit, no individual `Approve`, never `HUMAN APPROVED`, never an expansion of authorization — identical in every governance respect to ordinary `CONTINUING` except that it correctly never claims a commit exists.
- **Completion-only guards (HD-CE-18/HD-CE-19, §18.20.S):** §18.15's "Capability `<n>`.A has been approved" check — a completion-only guard, not a human-authorization guard — is now explicitly satisfied, within the same authorized path, by `HUMAN APPROVED`, `AI VERIFIED — CONTINUING`, or `AI VERIFIED — CONTINUING (NOT APPLICABLE)`. The other check in the same guard, "Capability 1 Gate has been approved," is unaffected — a Gate-level check is never a completion-only guard and is never satisfied by anything but a genuine `Approve CAPABILITY-GATE P0.<n>`. §18.15's existing generalization to future capabilities carries this correction forward automatically; no other structurally equivalent guard was found in the document.
- **Three drafting omissions fixed:** §18.11.8, §18.12.5, and §18.12.6 each now carry the same v1.1.0-style qualifying cross-reference that every other command-protocol section already received — these were omitted in the v1.1.0 pass itself, not a new design change.
- **Repository state:** unchanged. `EXE-P0.2.C` remains, as a fact, `NOT EXECUTED, NOT AUTHORIZED`. `SOURCE-GAP-EVAL-01`/`SOURCE-GAP-IRG-02`: OPEN (unchanged).
- **Operative status:** unchanged from v1.1.0 — `.claude/agents/eaioc-p0-execution-orchestrator.md`, `.claude/skills/eaioc-execution-governance/SKILL.md`, `docs/execution-plan-p0-steps.md`, and root `CLAUDE.md` remain unmodified by this correction; continuous execution, including its now-corrected N/A and completion-guard semantics, is still not yet operative in practice (§18.20.Q).

> **PLAN READY: YES.**
>
> **MODE B READY for `EXE-P0.2.B`: DONE (unchanged).**
>
> **MODE B READY for `EXE-P0.2.C`: NOT YET EXECUTED — not executed, not authorized by this correction.** Once issued, `Execute EXE-P0.2.C` opens the §18.20 authorized path for Capability 2's remaining sub-phases through Capability Gate P0.2, now with internally consistent N/A (Sub-phase F) and completion-guard semantics (§18.18's v1.1.1-corrected sequence block, §18.20.R–S).

The next executable unit is unchanged: `EXE-P0.2.C` (`Execute EXE-P0.2.C`), subject to its own pre-flight (§18.19.3) and routing. `REM-P0.2.B-03` remains registered, `Optional` (§18.20.J), and not a prerequisite.

*The per-version surgical-correction self-checks below are historical records of each pass. Each one's own closing sentence (e.g. "ready to freeze") describes that pass only. The current readiness conclusion is the one above, restated in the v1.0.5 self-check.*

**v1.0.1 surgical-correction self-check**, per `docs/prompts/Execution_Plan_Surgical_Correction_Prompt_v1.0.1.md`: (1) the Sub-phase A/B shared-commit contradiction in Capability 1 (§18.4) is removed — every sub-phase across all six capabilities now has its own standalone commit and approval checkpoint, restated explicitly at §18.2. (2) All "parallel-capable"/"any order" wording (§18.3, §48, §H) is corrected to distinguish dependency independence from execution scheduling — Mode B remains strictly sequential everywhere, with no exception. (3) The Capability Gate → next-capability boundary now states its own separate commit/approval requirement explicitly (§18.10), so a closed gate is never itself sufficient authorization to proceed. (4) The six-capability P0 scope, the validated technology baseline and its classification, all three `SOURCE-GAP-EXECPLAN-01/02/03` entries, the proposed (not source-defined) package placements for Context Policy/Prompt Assembler/Output Controls, and Capability 2's two-distinct-items/one-foundation identity are all unchanged. (5) All six ADRs remain `PROPOSED`; no ADR was accepted or closed. (6) File-scope discipline was maintained — `git status --short`/`git diff --stat`/`git diff -- docs/execution-plan.md` confirm only this file changed. (7) No source code, and no file under `control_plane/`, was created or modified — this correction is planning-document-only, exactly as required.

**v1.0.2 surgical-correction self-check**, per `docs/prompts/Execution_Plan_Surgical_Correction_Prompt_v1.0.2.md`: (1) the Capability Gate is now described exclusively as a post-lifecycle review/promotion checkpoint — never a ninth implementation sub-phase, never assigned an `EXE-P0.<n>.<letter>` ID, and never given its own implementation commit (§18.2, §18.10). (2) Every count reference is corrected: 8 lifecycle sub-phases (A–H) per capability × 6 capabilities = 48 atomic `EXE-P0.<n>.<letter>` execution units, plus 6 Capability Gates, equal 54 total gated checkpoints — never described as "54 atomic execution units" anywhere in this document (§18.2, §H, header). (3) Sub-phases A–H retain their own individual commit and approval boundary, unchanged from the v1.0.1 correction; the Gate retains its own explicit human-approval requirement, but never a commit (§18.10, §37). (4) Execution remains strictly sequential, per the v1.0.1 correction, unchanged. (5) Observability remains excluded from this execution slice (§3, §38, §41), unchanged. (6) P1–P5 remain non-executable/non-atomized in this document (§19–23), unchanged. (7) All six ADRs remain `PROPOSED` (§39), unchanged. (8) All three `SOURCE-GAP-EXECPLAN-01/02/03` entries are preserved unchanged (§38) — none resolved, none duplicated. (9) File-scope discipline was maintained — `git status --short`/`git diff --stat`/`git diff -- docs/execution-plan.md` confirm only this file changed during this correction; `docs/prompts/Execution_Plan_Surgical_Correction_Prompt_v1.0.1.md` and `...v1.0.2.md` were read but not modified. (10) No blocking issue remains; this plan is ready to freeze.

**v1.0.3 surgical-correction self-check**, per `docs/prompts/Execution_Plan_Surgical_Correction_Prompt_v1.0.3.md`: (1) a new §18.11 "Claude Code Mode B Execution Command Protocol" was added immediately after §18.10 and before §19, with no renumbering needed elsewhere since it is a subsection insertion, not a new top-level section. (2) It establishes: user-command-only authorization (§18.11.1); the canonical `Execute EXE-P0.<n>.<letter>` syntax with the preserved `Execute P0.1` shorthand rule (§18.11.2); the exact per-unit execution lifecycle diagram (§18.11.3); the canonical `Approve EXE-P0.<n>.<letter>` / `Approve CAPABILITY-GATE P0.<n>` approval syntax (§18.11.4); the required per-unit response format, including the H-specific approval-checkpoint variant (§18.11.5); the Capability Gate's own command protocol, including its `PASS`/`BLOCKED` review report (§18.11.6); the complete six-capability copy/paste operator reference sequence, explicitly labeled a reference not a batch script (§18.11.7); a command-state table (§18.11.8); a prohibited-ambiguous-command list (§18.11.9); the restated 48+6=54 count (§18.11.10); the restated one-sub-phase-one-commit/no-gate-commit rule (§18.11.11); and a strong no-automatic-chaining rule (§18.11.12). (3) `Execute EXE-P0.1.A`, `Approve EXE-P0.1.A`, and `Approve CAPABILITY-GATE P0.1` all appear explicitly, as required. (4) The full operator reference sequence runs through `Approve CAPABILITY-GATE P0.6`. (5) The document still states 48 atomic execution units + 6 Capability Gates = 54 total gated checkpoints everywhere the count appears (§18.2, §18.11.10, §H) — no regression to "54 atomic units." (6) The Capability Gate still receives no implementation commit anywhere in the new section (§18.11.6, §18.11.11), consistent with the v1.0.2 correction. (7) No source code, and no file under `control_plane/`, was created or changed. (8) No upstream document was changed — `git status --short`/`git diff --stat`/`git diff -- docs/execution-plan.md` confirm only this file changed; all three correction-prompt files (v1.0.1–v1.0.3, all pre-existing and untracked) were read but not modified. (9) The six-capability P0 scope, the validated technology baseline, all three `SOURCE-GAP-EXECPLAN-01/02/03` entries, all six ADRs' `PROPOSED` status, Observability's exclusion, and P1–P5's non-atomized status are all unchanged from the v1.0.2 baseline. No blocking issue remains; this plan is ready to freeze.

**v1.0.4 surgical-correction self-check**, per `docs/prompts/Execution_Plan_Surgical_Correction_Prompt_v1.0.4.md` (its §27 completion list, in order): (1) **Correct shared-core ownership** — `core/interfaces`, `core/schemas`, `core/errors` explicitly owned by Capability 1 / `EXE-P0.1.A` (§18.4 Preconditions and A row, §18.13), with `ControlPlaneRequest`/`OptimizationPlan` (and `ControlPlaneError`) explicitly handled and their schemas deliberately *not* reproduced here — Claude Code must verify fields against the live `interfaces.md` (§18.13); consumers consume, never create (§18.5 B row, §18.6). (2) **Historical P0.1 reconciliation mechanism** — POST-HOC EXECUTION RECONCILIATION defined (§18.14), `EXE-P0.1.A` reconciled from repository evidence as `RECONCILED: GAP FOUND` without rewriting commit `a345742` (§18.14.1), closed by remediation units `REM-P0.1.A-01`/`-02` outside the 48/54 counts (§18.14.2); `EXE-P0.2.A` reconciled `PASS` with its sequencing irregularity recorded (§18.14.3); the prompt's own state summary omitted Capability 1's G commit (`95a1267`) — recorded accurately here rather than copied. (3) **P0.2.B prerequisite guard** — §18.15, the prompt's exact eight checks plus their concrete meaning, extended to `EXE-P0.3.B`. (4) **AI verification at every atomic step** — §18.12 (checklist A–J, the four verdicts, the mandatory report template), §18.11.3 lifecycle replaced, §18.11.5 response format extended. (5) **Human approval after AI verification** — `### AI VERIFIED — AWAITING HUMAN APPROVAL` checkpoints (§18.12.4), no approval request after a blocked verdict, AI verification never treated as approval (§18.12.2, §18.12.5 exact safety rules). (6) **AI Capability Gate verification** and (7) **Human Capability Gate approval** — three-stage Gate model (§18.10, §18.11.6), `AI CAPABILITY GATE VERIFICATION: PASS / BLOCKED`, `Approve CAPABILITY-GATE P0.n` valid only after an AI PASS; one small operational addition, `Review CAPABILITY-GATE P0.n`, a review-only resume trigger for a Gate review in a later session (no approval, no implementation authority). (8) **N/A handling** — §18.16, §18.2, §18.11.11: `AI VERIFICATION: NOT APPLICABLE`, human acknowledgment still required, no fake commit, 48 count unchanged. (9) **Out-of-band commit handling** — `c3d6ecf` and `.vscode/settings.json` recorded as non-implementation history, not counted, not evidence, not altered (§18.16). (10) **No-automatic-chaining rule** — §18.11.12 extended to AI PASS verdicts, §18.17 state model (no state bypasses AI verification), §18.12.6 command table (approval and next execution never combined). Also: execution state model (§18.17), revised examples including the blocked one (§18.12.7), updated sequence semantics and current position (§18.18), `PLAN READY` vs. `MODE B READY` (§52), `SOURCE-GAP-EXECPLAN-04` (§38), rollback (§37). Counts re-verified: **48** atomic `EXE-P0.<n>.<letter>` units + **6** Capability Gates = **54** total gated checkpoints, unchanged; §18.11 command protocol retained. No upstream architecture, requirements, ADR (all six remain `PROPOSED`), technology-baseline, P0 capability scope, or P1–P5 content changed; `SOURCE-GAP-EXECPLAN-01`–`03` unchanged. No source code, test, or `control_plane/` file was created or modified; `EXE-P0.2.B` was not executed. **File scope:** the correction prompt restricts changes to this file alone; the operator's own instruction for this pass explicitly additionally requested that the companion operator runbook `docs/execution-plan-p0-steps.md` be brought in line with v1.0.4, so exactly those two files changed — verified via `git status --short`/`git diff --stat`. No commit was created by this correction.

**v1.0.5 surgical-correction self-check**, per `docs/prompts/Execution_Plan_Surgical_Correction_Prompt_v1.0.5.md` (its §10 list, in order):
1. The version is `1.0.5` in the header and the §1 Version row, and the correction history has a v1.0.4 → v1.0.5 entry. The v1.0.1–v1.0.4 history is preserved.
2. §7 now states that every `EXE-P0.<n>.<letter>` unit maps 1:1 to one lifecycle sub-phase A–H. The former "A–H + Gate" wording is gone.
3. The Capability Gate is explicitly separate: a post-lifecycle review/promotion checkpoint, not an `EXE-P0` unit and not a ninth sub-phase (§7, §18.2, §18.10).
4. §18.2 now reads "eight lifecycle sub-phase entries A–H" plus a separate Gate. The former "nine" wording is gone.
5. No active command rule uses history-dependent shorthand resolution. The former §18.11.2 shorthand rule and the §18.2 `Execute P0.1` sentence are removed. The shorthand survives only in a paragraph explicitly labeled historical and superseded, and `Execute P0.1` is now listed in §18.11.9's prohibited commands.
6. The canonical syntax is `Execute EXE-P0.<n>.<letter>`, stated as mandatory, together with `Approve EXE-P0.<n>.<letter>`, `Review CAPABILITY-GATE P0.<n>` and `Approve CAPABILITY-GATE P0.<n>` (§18.11.2).
7. The no-automatic-chaining rule (§18.11.12, §18.12.5, §18.17) was not weakened or removed.
8. The count is unchanged: 48 atomic `EXE-P0` units + 6 Capability Gates = 54 gated checkpoints.
9. AI Verification before human approval is unchanged (§18.12).
10. Gate AI Verification before human Gate approval is unchanged (§18.10, §18.11.6).
11. N/A handling is unchanged (§18.16).
12. `REM-P0.1.A-01` and `REM-P0.1.A-02` remain outside the 48/54 counts (§18.14).
13. `SOURCE-GAP-EXECPLAN-04` remains a blocking implementation-side gap until remediation closes it. Its §38 description and disposition are unchanged, and Summary K and U now distinguish it from the non-blocking 01–03.
14. The final readiness conclusion no longer claims no blocking issue exists. The original v1.0.0 conclusion is labeled historical and superseded.
15. The final readiness conclusion now separates `PLAN READY: YES` from `MODE B READY for EXE-P0.2.B: NO`, both there and in §52.
16. No implementation code or unrelated file was modified: no source, test, `control_plane/`, `CLAUDE.md`, `.vscode/`, ADR, or upstream document. This was verified via `git status --short` and `git diff --stat`. Note that `CLAUDE.md` already carried uncommitted edits from an earlier, separate task in this session, which this pass did not touch.
17. The companion runbook `docs/execution-plan-p0-steps.md` was aligned to v1.0.5. Its header, change summary, canonical commands, the full-ID instruction, Rule 7, current position, and next required command (`Execute REM-P0.1.A-01`) were updated. The two-stage checkpoint and separate-Gate models were preserved.

No commit was created by this correction.

**v1.0.6 surgical-correction self-check**, per `docs/prompts/AC005-Contract-Correction-Prompt.md`:
1. The version is `1.0.6`, and a v1.0.5 → v1.0.6 history entry was added; the v1.0.1–v1.0.5 history is preserved.
2. The source-contract resolution is recorded verbatim (§18.14.4).
3. `CONTRA-EXECPLAN-01` is recorded as a frozen-source contract inconsistency resolved by the documented precedence, not as an interface bug (§18.14.4, §38).
4. Capability 1's B Definition of Done now requires items (1)–(7) (§18.4). It explicitly does not claim `e353dcf` satisfied them, and the historical execution is unchanged.
5. The B remediation sequence is formally assigned, with unique IDs `REM-P0.1.B-01` (Contract / Design Reconciliation) and `REM-P0.1.B-02` (Minimal Implementation Remediation). Each is `Execute` → AI Verification → Human Approval, with no automatic chaining. Both sit outside the 48/54 counts, which are unchanged.
6. The gate prerequisites are preserved: Capability 1 Gate = BLOCKED and `EXE-P0.2.B` = BLOCKED until the B remediation completes and the Gate passes.
7. The G/H approval evidence is recorded as not established and not assumed (§18.14.3).
8. The stale current position is corrected (§18.18, §52, Readiness), with the v1.0.4/v1.0.5 positions labeled historical.
9. `SOURCE-GAP-EXECPLAN-05`/`-06` are added for the D-4/D-3 open items.
10. `a764689` remains non-implementation history (§18.16), unchanged.
11. No source code, test, or `control_plane/` file changed. The files changed in this pass are exactly the ones the correction prompt authorizes: `docs/interfaces.md`, `docs/conventions.md`, `docs/execution-plan.md`, `docs/execution-plan-p0-steps.md`, `CLAUDE.md`. This was verified via `git status --short`.

**v1.0.7 surgical-correction self-check** (DB-2 — HD-1 to HD-4 decision promotion):
1. The version is `1.0.7`, with a v1.0.6 → v1.0.7 history entry; v1.0.1–v1.0.6 history is preserved.
2. `REM-P0.1.B-01` is recorded as completed, AI-verified and human-approved (`34dd1f1`).
3. HD-1 to HD-4 are recorded as explicit human-operator decisions (§18.14.5), frozen as stated.
4. `SOURCE-GAP-EXECPLAN-05` and `-06` are marked resolved, with their history kept (§38).
5. DB-1 (the approved placeholder rule) is unchanged, and DB-2 records the promotion. A distinct ID was used because DB-1 already existed (operator decision).
6. `REM-P0.1.B-02` remains NOT EXECUTED, and is eligible only after this correction is committed.
7. Capability 1 Gate remains BLOCKED, and `EXE-P0.2.B` remains BLOCKED.
8. `CONTRA-EXECPLAN-01`, the `e353dcf` reconciliation (`GAP FOUND`), and all historical records are preserved. No claim is made that the historical implementation satisfied the corrected contract.
9. Documentation only: exactly `docs/interfaces.md`, `docs/conventions.md`, `docs/execution-plan.md`, `docs/execution-plan-p0-steps.md` and `CLAUDE.md` changed. No source code or test changed.

**v1.0.8 surgical-correction self-check** (HQ-1 to HQ-6 and GS-1 — `EXE-P0.2.B` design-gap decisions and gate-state synchronization):
1. The version is `1.0.8`, with a v1.0.7 → v1.0.8 history entry; the v1.0.1–v1.0.7 history is preserved.
2. HQ-1 to HQ-6 and GS-1 are recorded as explicit human-operator decisions (§18.14.6) and, where they touch the contract, as `interfaces.md` §18 P0 realization notes and a §26.1 row. INTF-030's schema and signature text is unchanged.
3. No field mapping, retrieval contract, `verified` field, nullable change, zero/placeholder value, sentinel, runtime stub, or `RegressionReport` was introduced.
4. `SOURCE-GAP-EXECPLAN-07`/`-08` (blocking) and `-09` (non-blocking) are registered (§38). `SOURCE-GAP-EVAL-01` remains open.
5. The §18.5 B row distinguishes the baseline operational path from the deferred `run_optimized()`/`compare()`/`report_regression()` forward contract.
6. GS-1: the 2026-09-23 approvals (`REM-P0.1.B-02`, `EXE-P0.1.G`/`H`, Capability Gate P0.1) are recorded in §1, §18.14.3, §18.14.5, §18.14.6, §18.18, §52 and the readiness conclusion. The v1.0.4–v1.0.7 self-checks and historical positions are retained as history.
7. `EXE-P0.2.B` remains BLOCKED and NOT EXECUTED. No approval is requested.
8. Documentation only: `docs/interfaces.md`, `docs/execution-plan.md`, `docs/execution-plan-p0-steps.md` and root `CLAUDE.md` changed. `control_plane/evaluation/EvaluationFramework.md`, `conventions.md`, `eval.md`, all source code and all tests are unchanged.

**v1.0.9 surgical-correction self-check** (Execution Assistance Layer — skills/agents integration):
1. The version is `1.0.9`, with a v1.0.8 → v1.0.9 history entry; the v1.0.1–v1.0.8 history is preserved.
2. §18.19 adds the Execution Assistance Layer, defined as development-workflow assistance only — not an EAIOC runtime or architecture layer and not an authorization mechanism.
3. The skill/agent inventory in §18.19.2 is taken from the live `.claude/` tree: 4 agents (`eaioc-code-architect`, `eaioc-code-reviewer`, `eaioc-code-verifier`, `eaioc-guide`) and 3 skills (`eaioc-governance`, `eaioc-agent-orchestration`, `eaioc-dashboard`); no name is invented, and no agent or skill definition was changed.
4. Routing (§18.19.4–§18.19.5), pre-flight and fast-fail (§18.19.3), minimum sufficient assistance, and specialist-evidence-versus-verdict (§18.19.6) are added; dimension K (§18.12.1) and report line 10 (§18.12.3) are added without renumbering.
5. Counts, unit IDs, sequencing, Capability Gate semantics, AI Verification and human approval requirements are unchanged: 48 units + 6 Gates = 54 checkpoints; no skill/agent unit, ID, or gate is created.
6. `EXE-P0.2.B` remains BLOCKED on `SOURCE-GAP-EXECPLAN-07`/`-08`; `SOURCE-GAP-EVAL-01` remains open (§18.19.7).
7. Stale current-state statements corrected: version lines, readiness/§52 plan-ready lines, Summary K's gap list, and the §18.5 B row no-op wording (annotated per HQ-3). Historical statements are unchanged.
8. Documentation only: exactly `docs/execution-plan.md` and `docs/execution-plan-p0-steps.md` changed. No source code, test, authoritative document, agent, skill, or `CLAUDE.md` changed.

**v1.0.10 surgical-correction self-check** (registration of the `EXE-P0.2.B` blocker remediation):
1. **Version and history.** The version is `1.0.10`, with a v1.0.9 → v1.0.10 history entry; the v1.0.1–v1.0.9 history is preserved.
2. **Canonical ID.** `REM-P0.2.B-01` follows the existing `REM-P0.<n>.<letter>-<NN>` convention (§18.14.2, §18.14.4). No `REM-P0.2.*` ID was reserved anywhere before. The non-canonical session name `REM-P0.2.B-DESIGN-01` is recorded as having no status.
3. **Registration content.** §18.14.7 defines the unit's scope, prerequisites, Definition of Done (14 items), review and verification routing (Architect + Verifier, AUTHORITATIVE-DOC), approval, blocking rule, commit title, and dependency sequence. The extension of §18.14's remediation mechanism to this pre-execution case is stated explicitly and limited to it.
4. **No decision invented.** D-A to D-D are registered as open decision areas. No field mapping, nullability, `verified` semantics, placeholder value, `run_optimized()` behavior, `RegressionReport` schema, or Observability dependency was introduced. The seed record `EvaluationMeasurementReconciliation.md` is referenced as pre-decision material only.
5. **Resulting state.** `SOURCE-GAP-EXECPLAN-07`/`-08` remain OPEN (§38); `SOURCE-GAP-EVAL-01` remains open. `REM-P0.2.B-01` is REGISTERED / NOT STARTED; `EXE-P0.2.B` remains BLOCKED. Remediation approval is stated not to authorize `EXE-P0.2.B`.
6. **Counts and structure.** Counts are unchanged: 48 units + 6 Gates = 54 checkpoints. The remediation is outside them — not a sub-phase, capability, Gate, or implementation phase.
7. **Historical records.** The v1.0.8 position and sequence in §18.18, and the "No unit is assigned" sentence in §18.14.6, are relabeled historical, not rewritten.
8. **Scope of the change.** Documentation only: exactly `docs/execution-plan.md` and `docs/execution-plan-p0-steps.md` changed. The runbook was synchronized per the operator's standing instruction. No source code, test, contract document, agent, skill, `control_plane/` file, or `CLAUDE.md` changed.
9. **Recorded, not changed.** The §18.19.2 inventory predates the repository's `eaioc-p0-execution-orchestrator` agent (`15614bd`). That is outside this correction's scope, is non-blocking, and is left for a future correction.

**v1.0.11 surgical-correction self-check** (DB-3 — promotion of the `REM-P0.2.B-01` decisions; registration of `REM-P0.2.B-02`/`-03`):
1. **Version and history.** The version is `1.0.11`, with a v1.0.10 → v1.0.11 history entry; the v1.0.1–v1.0.10 history and self-checks are preserved.
2. **Identifiers.** DB-3 is the next free label (DB-1, DB-2 used). `REM-P0.2.B-02`/`-03` follow the `REM-P0.<n>.<letter>-<NN>` convention (§18.14.7); no such IDs existed before. `SOURCE-GAP-EXECPLAN-10` to `-15` are the next free gap IDs.
3. **Promotion.** The operator's decisions D-A to D-D and the operator's decisions of 2026-09-25 are recorded (§18.14.8) and promoted into `interfaces.md` §18 (schema and notes), §24, §28.1, §28.2, §36 and §40.2; `eval.md` (§5, §7, §16, §24, §37, §38) and `implementation-plan.md` (§8.2) carry additive correction notes only. `conventions.md` is unchanged.
4. **Mechanism.** §18.14's pre-execution remediation mechanism is extended, explicitly and only, to `REM-P0.2.B-02` and `-03`; Gate P0.1's approval is not reopened. Registration is authorized; execution is not.
5. **Gaps.** `SOURCE-GAP-EXECPLAN-07`/`-08` are resolved at source and `-09` is narrowed, recorded additively in the §38 status updates (the register rows are unmodified); `-10` to `-15` are registered with sources and explicit dispositions (`-10`, `-11`, `-12`, `-14`, `-15` open source-supported gaps; `-13` a deferred decision, since narrowed by the human contract decision of 2026-09-25: the outcome is an operation failure; only the error mechanism, code and class stay open). `SOURCE-GAP-EVAL-01`: OPEN (unchanged). `SOURCE-GAP-IRG-02`: OPEN (unchanged).
6. **`EXE-P0.2.B`.** Its Deliverable, Tests, Failure-Path Test and DoD are contract-level and fixture-based; no live Path A measurement is claimed; the Gate P0.2 deferral is stated (§18.10, §52). `REM-P0.2.B-02` is a hard prerequisite (§18.15, derived consequence of D-A and HQ-1); `REM-P0.2.B-03` is not.
7. **Human contract decisions of 2026-09-25 (not source-derived; recorded as such):** `BaselineEvaluationRecord.schema_version` is `1.0.0` (the sources establish only the versioning rules and the `1.0.x` compatibility floor); the source-entry field is `source_entry_id: string`; the record carries `run_type` (existing `EvaluationRun` semantic; `BASELINE` for every record produced by `EXE-P0.2.B`); the retrieval count basis is count-all-then-verify; a failed baseline measurement makes `run_baseline()` fail without returning a result (no nullable record, wrapper, new `ControlPlaneError` code or `error_class` value, or `PartialSuccess`); and the `interfaces.md` document Version stays 1.2.0 with an explicit amendment-history entry (no 1.3.0/2.0.0, no invented INTF-030 version; the breaking classification and the "no existing consumer" reasoning are inference, not authority). No placeholder remains. Deferred: `-10` to `-15`.
8. **Counts and structure.** Counts are unchanged: 48 units + 6 Gates = 54 checkpoints; the remediation units are outside them.
9. **Historical records.** The design note, commit facts, the v1.0.x history entries, the GS-1 and HQ rows, the earlier self-checks and the §38 rows for `-05` to `-09` are unchanged. The v1.0.10 status, position and readiness blocks are retained and marked superseded by new v1.0.11 blocks; requirement wording in the B row is superseded with the earlier wording quoted.
10. **Scope of the change.** Documentation and source-contract text only: `docs/interfaces.md`, `docs/eval.md`, `docs/implementation-plan.md`, `docs/execution-plan.md`, `docs/execution-plan-p0-steps.md` (operator runbook; the plan wins on any conflict), root `CLAUDE.md` (governance state only). No source code, test or `control_plane/` file changed.
11. **Field provenance.** Each `BaselineEvaluationRecord` field is classified as authoritative source, operator decision, human contract decision or derived consequence (§18.14.8); no human decision is described as source-established.
12. **Recorded, not changed.** The §18.19.2 inventory still predates the `eaioc-p0-execution-orchestrator` agent (`15614bd`); the design note's §10.6/§11 wording about ordering and its reading of `interfaces.md` §40.2 are corrected in this plan and in `interfaces.md` §40.2, not in the note.

**v1.0.12 surgical-correction self-check** (documentation-only state refresh: records `REM-P0.2.B-02`'s completed execution, AI verification and human approval; decides nothing new):
1. **Version and history.** The version is `1.0.12`, with a v1.0.11 → v1.0.12 history entry (document header); the v1.0.1–v1.0.11 history and self-checks are preserved unchanged.
2. **Scope.** Documentation-only. This correction records already-completed execution/verification/approval evidence (`bf74ac3`; `AI VERIFICATION: PASS`; human-approved 2026-09-27); it promotes no new human decision, decides no open question, and assigns no new ID (no new `DB-N`, `HD-n`, `HQ-n`, `SOURCE-GAP-*`, or `REM-*`/`EXE-*` ID).
3. **Sections touched.** §18.14.8 (new "Status after v1.0.12" bullets, superseding "Status after v1.0.11" as history); §18.18 (new "Current position... updated at v1.0.12 correction time" block, superseding the v1.0.11 block as history); the readiness/status block after §18.18 (new v1.0.12 status block, superseding the v1.0.11 block as history); the "Current readiness conclusion" (new v1.0.12 conclusion — Items 8–9 restated, `MODE B READY` lines restated, next-executable-unit line updated from `REM-P0.2.B-02` to `EXE-P0.2.B`); Summary K; this self-check; and the terminal verdict line.
4. **Historical preservation.** No v1.0.11 (or earlier) text was edited or deleted. Every updated block is a new, explicitly-labeled block placed after its predecessor with a superseding pointer sentence, exactly as every prior correction pass (v1.0.5 onward) has done — the sole documented exception is this document's own terminal verdict line, which by established practice (restated in root `CLAUDE.md`) supersedes rather than duplicates the prior version's line as the document's one true final line.
5. **No contract/code/governance change.** `interfaces.md`, `conventions.md`, `architecture.md`, `eval.md`, `implementation-plan.md`, any INTF/schema, any unit Deliverable/Tests/DoD, any count (48 units + 6 Gates = 54 checkpoints, unchanged), any `SOURCE-GAP-EXECPLAN-*`/`SOURCE-GAP-EVAL-01`/`SOURCE-GAP-IRG-02` definition, and the orchestrator agent, `eaioc-execution-governance` skill, and `eaioc-agent-orchestration` skill are all unchanged by this correction.
6. **`REM-P0.2.B-02`.** Recorded as executed (`bf74ac3`), AI-verified (`PASS`), human-approved (2026-09-27). This clears the named prerequisite of `EXE-P0.2.B` (§18.14.8, §18.15); it does not itself authorize, approve, or execute `EXE-P0.2.B`.
7. **`EXE-P0.2.B`.** Still `NOT YET EXECUTABLE`: its own pre-flight (§18.19.3), a fresh §18.15 guard check against the now-existing retrieval realization, and a Code Architect re-assessment have not run. No automatic chaining applies (§18.11.12) — this correction does not execute, AI-verify, or approve `EXE-P0.2.B`, and does not alter its Deliverable, Tests, Failure-Path Test, or Definition of Done.
8. **`REM-P0.2.B-03`.** Unchanged: registered, not executed, not a prerequisite, not scheduled by this plan.
9. **File scope.** `git status --short`/`git diff --stat`/`git diff -- docs/execution-plan.md` confirm only this file changed during this correction.
10. No blocking issue remains for this correction itself; the document now reflects `REM-P0.2.B-02`'s completed state.

**v1.0.13 surgical-correction self-check** (documentation-only state refresh: records `EXE-P0.2.B`'s completed execution, AI verification and human approval; decides nothing new):
1. **Version and history.** The version is `1.0.13`, with a v1.0.12 → v1.0.13 history entry (document header); the v1.0.1–v1.0.12 history and self-checks are preserved unchanged.
2. **Scope.** Documentation-only. This correction records already-completed execution/verification/approval evidence (`a2d022f`; `AI VERIFICATION: PASS`; human-approved 2026-09-27; 92/92 tests); it promotes no new human decision, decides no open question, and assigns no new ID.
3. **Sections touched.** §18.14.8 (new "Status after v1.0.13" bullets, superseding "Status after v1.0.12" as history); §18.18 (new "Current position... updated at v1.0.13 correction time" block, superseding the v1.0.12 block as history); the readiness/status block (new v1.0.13 status block, superseding the v1.0.12 block as history); the "Current readiness conclusion" (new v1.0.13 conclusion — Items 8–9 restated, `MODE B READY` lines restated, next-executable-unit line updated from `EXE-P0.2.B` to `EXE-P0.2.C`); Summary K; this self-check; and the terminal verdict line.
4. **Historical preservation.** No v1.0.12 (or earlier) text was edited or deleted. Every updated block is a new, explicitly-labeled block placed after its predecessor with a superseding pointer sentence. The documented Architect/Reviewer/Verifier ordering deviation for `EXE-P0.2.B` (routing ran after implementation rather than before) is recorded in the new "Status after v1.0.13" bullets and in `EXE-P0.2.B`'s own commit message (`a2d022f`) as historical evidence — preserved, not rewritten or concealed.
5. **No contract/code/governance change.** `interfaces.md`, `conventions.md`, `architecture.md`, `eval.md`, `implementation-plan.md`, any INTF/schema, any unit Deliverable/Tests/DoD, any count (48 units + 6 Gates = 54 checkpoints, unchanged), any `SOURCE-GAP-EXECPLAN-*`/`SOURCE-GAP-EVAL-01`/`SOURCE-GAP-IRG-02` definition, and the orchestrator agent, `eaioc-execution-governance` skill, and `eaioc-agent-orchestration` skill are all unchanged by this correction.
6. **`EXE-P0.2.B`.** Recorded as executed (`a2d022f`), AI-verified (`PASS`), human-approved (2026-09-27), 92/92 tests passing. This approval covers only Sub-phase B.
7. **`EXE-P0.2.C`.** `NOT EXECUTED, NOT AUTHORIZED`. No automatic chaining applies (§18.11.12) — this correction does not execute, AI-verify, or approve `EXE-P0.2.C`, and does not alter its Deliverable, Tests, Failure-Path Test, or Definition of Done. Capability Gate P0.2 likewise `NOT AUTHORIZED`.
8. **`REM-P0.2.B-03`.** Unchanged: registered, not executed, not a prerequisite, not scheduled by this plan.
9. **File scope.** `git status --short`/`git diff --stat`/`git diff -- docs/execution-plan.md` confirm only this file changed during this correction.
10. No blocking issue remains for this correction itself; the document now reflects `EXE-P0.2.B`'s completed state.

**v1.1.0 surgical-correction self-check** (structural execution-authorization-model amendment — adopts §18.20 per the frozen HD-CE-01–HD-CE-16 human decision register; not a state refresh; decides no new fact about repository state):
1. **Version and history.** The version is `1.1.0`, with a v1.0.13 → v1.1.0 history entry (document header) explicitly stating this is a structural amendment, not a routine v1.0.x state refresh (HD-CE-04); the v1.0.1–v1.0.13 history and self-checks are preserved unchanged. The §1 Document Control table's `Version` row, found stale at `1.0.11` (an oversight predating this correction, not itself a frozen HD-CE decision), is corrected to `1.1.0` in the same edit, disclosed here rather than silently fixed.
2. **New §18.20.** Added immediately after §18.19.7, before `## 19. P1 Execution Plan`, with subsections A–Q covering: phase = Capability (A, HD-CE-01); path-scoped human authorization (B, HD-CE-02); the authorized execution path's start/contents/end (C); continuous continuation's five-step sequence (D); no-authorization-expansion (E); the `### AI VERIFIED — CONTINUING` footer/state definition (F, HD-CE-06); the human-approval boundary model, including the mandatory per-unit enumeration requirement (G, HD-CE-05); HDR auto-resume (H, HD-CE-07); the prerequisite automatic-execution rule (I, HD-CE-08); the four-way remediation classification with `REM-P0.2.B-03 = Optional` (J, HD-CE-09); the eleven blocking conditions (K, HD-CE-10); unchanged commit semantics (L, HD-CE-11); the absolute Capability boundary (M, HD-CE-14); cross-session reconstruction via evidence plus a deferred runbook §20 field (N, HD-CE-12); the historical/non-retroactive rule and the explicit migration point `EXE-P0.2.C` (O, HD-CE-03 Option B, HD-CE-15); "NO UNAUTHORIZED CHAINING" (P, HD-CE-16); and the preserved-invariants/deferred-artifacts closing statement (Q).
3. **Cross-references amended (qualifying, not rewriting, pre-existing text — the established superseding-block pattern, extended to inline pointers for this pass).** New paragraphs added, with no prior text edited or deleted, at: §18.2 (commit rule unchanged, approval-checkpoint rule qualified); §18.10 (Gate boundary clarified); §18.11.1 (authorization scope redefined); §18.11.2 (command-syntax authorization scope redefined); §18.11.3 (diagram pointer); §18.11.5 (approval-checkpoint block pointer); §18.11.6 (Gate-as-boundary-approval note); §18.11.7 (reference-sequence pointer); §18.11.12 (`SUPERSEDED BY §18.20` annotation, historical wording retained verbatim per HD-CE-16); §18.12.1.J (verdict-count clarification — no fifth verdict); §18.12.4 (the new `### AI VERIFIED — CONTINUING` block, full text); §18.17 (new `CONTINUING` state branch, explicitly never satisfying a `HUMAN APPROVED` condition); §18.18 (new v1.1.0 continuous-execution sequence for `EXE-P0.2.C` onward, old sequence retained as history); §18.19.1 (governance-diagram pointer); §18.19.7 (cross-reference note, no substantive change — `EXE-P0.2.B` is already historical).
4. **Historical preservation.** No v1.0.13 (or earlier) text was edited or deleted anywhere in this correction. §18.11.12's historical "no automatic chaining" wording is retained verbatim and annotated, never rewritten (HD-CE-16). Every updated status/readiness/position block is a new, explicitly-labeled block placed after its predecessor with a superseding pointer sentence, exactly as every prior correction pass has done — the sole documented exception remains this document's own terminal verdict line, which supersedes rather than duplicates the prior version's line.
5. **No requirement/architecture/interface/contract/code change.** `interfaces.md`, `conventions.md`, `architecture.md`, `eval.md`, `implementation-plan.md`, any INTF/schema, any unit Deliverable/Tests/DoD, any count (48 units + 6 Gates = 54 checkpoints, unchanged, §18.20.L note in Summary H), any `SOURCE-GAP-EXECPLAN-*`/`SOURCE-GAP-EVAL-01`/`SOURCE-GAP-IRG-02` definition, and every historical execution/approval record are all unchanged by this correction.
6. **Deferred artifacts, not modified.** `.claude/agents/eaioc-p0-execution-orchestrator.md`, `.claude/skills/eaioc-execution-governance/SKILL.md`, root `CLAUDE.md`, and `docs/execution-plan-p0-steps.md` are explicitly NOT modified by this correction (§18.20.Q). This document's continuous-execution model is authoritative as of this version but not yet operative in practice until those artifacts are separately, explicitly amended to match it.
7. **`EXE-P0.2.C`.** Remains `NOT EXECUTED`, `NOT AUTHORIZED` as a repository-state fact — this correction executes, verifies, or approves nothing. What changes is only what issuing `Execute EXE-P0.2.C` will mean going forward (§18.20.B–C, §18.18's new sequence block).
8. **`REM-P0.2.B-03`.** Formally classified `Optional` under §18.20.J's four-way taxonomy (HD-CE-09) — registered, not executed, not a prerequisite, not automatic under continuous execution, consistent with its existing informal description elsewhere in this document.
9. **Migration point.** Explicitly recorded at §18.20.O: `CONTINUOUS EXECUTION MODEL EFFECTIVE FROM: EXE-P0.2.C`. `EXE-P0.2.A` and `EXE-P0.2.B` are explicitly recorded as historical, under the prior per-unit model, never relabeled (HD-CE-15).
10. **File scope.** `git status --short`/`git diff --stat`/`git diff -- docs/execution-plan.md` confirm only this file changed during this correction; `docs/execution-plan-p0-steps.md`, `CLAUDE.md`, `.claude/agents/**`, and `.claude/skills/**` were not touched by this correction (they carry their own, separately-tracked uncommitted or unrelated state).
11. No blocking issue remains for this correction itself; the document now carries an authoritative, not-yet-operative continuous-execution model, pending the deferred orchestrator/skill/CLAUDE.md/runbook amendments named at §18.20.Q.

**v1.1.1 surgical-correction self-check** (further structural governance correction — implements HD-CE-17, HD-CE-18, HD-CE-19, frozen after v1.1.0; fixes three v1.1.0 drafting omissions; not a new decision round, not implementation, decides no new fact about repository state):
1. **Version and history.** The version is `1.1.1`, with a v1.0.13 → v1.1.0 → v1.1.1 correction-history chain (document header) explicitly stating this is a further structural governance correction, not a new decision round and not implementation; the v1.0.1–v1.1.0 history and self-checks are preserved unchanged. The §1 Document Control table's `Version` row is updated to `1.1.1`.
2. **New N/A footer/state.** `### AI VERIFIED — CONTINUING (NOT APPLICABLE)` is defined at §18.12.4, distinct from ordinary `### AI VERIFIED — CONTINUING` (PASS-class/committed-only, unchanged) — verdict `NOT APPLICABLE` (unchanged, no fifth verdict, §18.12.1.J note); no commit; no individual `Approve`; path-internal only; never `HUMAN APPROVED`; never an authorization expansion (HD-CE-17).
3. **§18.20 extended.** New subsections R (N/A continuation) and S (completion-only guards) added after Q, before the `---`/`## 19.` boundary; §18.20.G amended (boundary-approval enumeration must name N/A-continuation units, never read as their individual approval); §18.20.N amended (N/A-continuation is valid path-completion evidence for cross-session reconstruction).
4. **§18.15 completion-guard semantics corrected (the most substantive fix in this pass).** The guard's two checks are now explicitly distinguished: "Capability 1 Gate has been approved" (a Gate-level, human-authorization check, unaffected, never satisfied by `CONTINUING`/N/A) versus "Capability `<n>`.A has been approved" (a completion-only check, now explicitly satisfied within the same authorized path by `HUMAN APPROVED`, `AI VERIFIED — CONTINUING`, or `AI VERIFIED — CONTINUING (NOT APPLICABLE)` — HD-CE-18, HD-CE-19). §18.15's existing generalization to later capabilities (at minimum `EXE-P0.3.B`) carries this correction forward automatically; no other structurally equivalent guard exists in the document (Capabilities 4–6's own preconditions are Gate-level only, confirmed unaffected).
5. **Three drafting omissions fixed.** §18.11.8, §18.12.5, and §18.12.6 each now carry the same v1.1.0-style qualifying cross-reference every other command-protocol section already received in the v1.1.0 pass — these were omissions in that pass, identified by a dedicated follow-up audit, not new design changes.
6. **§18.2, §18.16, §18.17, §18.18 corrected for internal consistency.** §18.2/§18.16's N/A approval requirement is now explicitly scoped to outside-a-§18.20-path/pre-migration units only, with the path-internal exception stated. §18.17 gains a parallel N/A-continuation state branch and a corrected statement that a completion-only guard (not a human-approval guard) may accept either continuation state. §18.18's v1.1.0 worked sequence — whose Sub-phase F step incorrectly resolved to ordinary `CONTINUING` despite Capability 2's F row being `NOT APPLICABLE` (§18.5) — is corrected to `AI VERIFIED — CONTINUING (NOT APPLICABLE)`.
7. **Historical preservation.** No v1.1.0 (or earlier) text was edited or deleted anywhere in this correction; every fix is an additive paragraph, a new subsection, or (for §18.15's guard explanation, §18.2/§18.16/§18.17's qualifying sentences, and the worked-sequence line) an additive clarification placed immediately after the text it qualifies. The sole documented exception remains this document's own terminal verdict line.
8. **No requirement/architecture/interface/contract/code change.** `interfaces.md`, `conventions.md`, `architecture.md`, `eval.md`, `implementation-plan.md`, any INTF/schema, any unit Deliverable/Tests/DoD, any count (48 units + 6 Gates = 54 checkpoints, unchanged), any `SOURCE-GAP-*` definition, and every historical execution/approval record are unchanged by this correction. No new canonical AI Verification verdict is introduced (still exactly four).
9. **Deferred artifacts, not modified.** `.claude/agents/eaioc-p0-execution-orchestrator.md`, `.claude/skills/eaioc-execution-governance/SKILL.md`, root `CLAUDE.md`, and `docs/execution-plan-p0-steps.md` are explicitly NOT modified by this correction. Continuous execution — including its now-corrected N/A and completion-guard semantics — remains not yet operative in practice until those artifacts are separately amended (§18.20.Q, unchanged).
10. **`EXE-P0.2.C`.** Remains `NOT EXECUTED`, `NOT AUTHORIZED` as a repository-state fact — this correction executes, verifies, or approves nothing.
11. **File scope.** `git status --short`/`git diff --stat`/`git diff -- docs/execution-plan.md` confirm only this file changed during this correction; `docs/execution-plan-p0-steps.md`, `CLAUDE.md`, `.claude/agents/**`, and `.claude/skills/**` were not touched.
12. No blocking issue remains for this correction itself; the document's continuous-execution model is now internally consistent with respect to N/A sub-phases and completion-only guards, pending the same deferred orchestrator/skill/CLAUDE.md/runbook amendments as before.

FINAL EXECUTION PLAN v1.1.1 CORRECTION COMPLETE — HD-CE-17/18/19 IMPLEMENTED: NEW ### AI VERIFIED — CONTINUING (NOT APPLICABLE) FOOTER (§18.12.4, §18.20.R) FOR PATH-INTERNAL N/A SUB-PHASES; §18.15 COMPLETION-GUARD SEMANTICS CORRECTED TO ACCEPT HUMAN APPROVED / CONTINUING / CONTINUING (NOT APPLICABLE) WITHIN THE SAME PATH, NEVER SUBSTITUTING FOR GATE OR BOUNDARY APPROVAL (§18.20.S); THREE v1.1.0 DRAFTING OMISSIONS FIXED (§18.11.8, §18.12.5, §18.12.6); NO NEW VERDICT, NO NEW AUTHORIZATION MECHANISM; EXE-P0.2.C REMAINS NOT EXECUTED, NOT AUTHORIZED; ORCHESTRATOR/SKILL/CLAUDE.MD/RUNBOOK NOT YET AMENDED — MODEL STILL NOT YET OPERATIVE IN PRACTICE; COUNTS UNCHANGED (48+6=54) — NEXT: Execute EXE-P0.2.C (subject to its own pre-flight; now opens the §18.20 authorized path through Capability Gate P0.2 with internally consistent N/A and completion-guard semantics)

[SUPERSEDED by the reconciled terminal line below] FINAL EXECUTION PLAN v1.1.2 CORRECTION — T1.1 CONTRACT RECONCILIATION (HD-CG-P0.3-01 to -11): PARTIAL. Counter identity (HD-CG-P0.3-09) NOT APPLIED — concrete counter_id and counter_version values not supplied; SOURCE-GAP-EXECPLAN-16 remains OPEN and BLOCKING for EXE-P0.3.B. Null user_input resolved (SOURCE-GAP-EXECPLAN-18, HD-CG-P0.3-10). EC-014 P0 applicability documented as a gap (HD-CG-P0.3-11). EXE-P0.3.B BLOCKED; Capability 3 Gate and Capability 4 NOT started.

FINAL EXECUTION PLAN v1.1.2 CORRECTION — T1.1 CONTRACT RECONCILIATION (HD-CG-P0.3-09 to -11, reconciled 2026-10-05): HD-CG-P0.3-09 applied (counter_id JTOKKIT_CL100K_BASE, counter_version 1.1.0; P0 local estimator, not the provider billing tokenizer). HD-CG-P0.3-10 partially applied (SOURCE-GAP-EXECPLAN-18: no numeric validation code is established by the corpus; OPEN). HD-CG-P0.3-11 applied as an OPEN gap (SOURCE-GAP-EXECPLAN-19). RESTORE_ORIGINAL metric absence recorded as non-blocking SOURCE-GAP-EXECPLAN-20. SOURCE-GAP-EXECPLAN-16 RESOLVED AT CONTRACT LEVEL; -17 RESOLVED AT SOURCE. EXE-P0.3.B is NOT YET EXECUTABLE — not authorized by this reconciliation; requires its own explicit Execute command. Capability 3 Gate and Capability 4 NOT approved or started.

FINAL EXECUTION PLAN v1.1.2 — CAPABILITY 3 PRE-AUTHORIZATION RECONCILIATION (HD-CG-P0.3-12 to -15, 2026-10-05): SOURCE-GAP-EXECPLAN-18 NON-BLOCKING for EXE-P0.3.B (numeric validation code still open, not invented). SOURCE-GAP-EXECPLAN-19 OPEN and OUT OF SCOPE for EXE-P0.3.B. SOURCE-GAP-EXECPLAN-20 RESOLVED AT CONTRACT LEVEL FOR P0 (structured WARNING, event_type SANITIZER_FALLBACK_RESTORE_ORIGINAL). jtokkit 1.1.0 authorized for the EXE-P0.3.B Maven declaration only. EXE-P0.3.B is NOT YET EXECUTABLE until its own explicit Execute command; not approved. Capability 3 Gate and Capability 4 not approved or started.

FINAL EXECUTION PLAN v1.1.2 — CAPABILITY 3 D0 NO-OP TRANSFORM SCOPE (HD-CG-P0.3-16, 2026-10-05): P0 T1.1 is a safe no-op normalization (sanitized_input equals user_input; token_count_pre equals token_count_post with JTOKKIT_CL100K_BASE 1.1.0). SOURCE-GAP-EXECPLAN-21 to -26 registered; all deferred, OPEN, not implemented, not claimed as realized. EXE-P0.3.B is NOT YET EXECUTABLE until its own explicit Execute command. Capability 3 Gate and Capability 4 NOT approved or started.

FINAL EXECUTION PLAN v1.1.2 — HD-CG-P0.3-17 RECORDED (2026-10-05): (1) same-path resume under §18.20.H, no fresh Execute for EXE-P0.3.B, no expansion past the Capability 3 Gate; (2) §18.20.K.2 interpreted as stopping only on unresolved BLOCKING HDR/SOURCE-GAP (note under §18.20.K, literal wording unchanged); (3) interfaces.md 1.3.0 confirmed as a recorded human decision; (4) counter JTOKKIT_CL100K_BASE / 1.1.0 confirmed as the P0 local estimator only, not provider billing; (5) stale version references outside the T1.1 scope are a non-blocking documentation-synchronization gap; (6) documentation commit authorized, not an approval of EXE-P0.3.B. Fresh Architect and Verifier verdicts are required on the current tree before any execution.

FINAL EXECUTION PLAN v1.1.2 — HD-CG-P0.3-18 RECORDED (2026-10-06): T1.1 counter failure propagates without a SanitizerOutput; no fabricated, nullable, stale or fallback count; no fallback counter; no new field, error code or schema; never mapped to RESTORE_ORIGINAL. Normalization-failure RESTORE_ORIGINAL semantics preserved unchanged. SOURCE-GAP-EXECPLAN-27 RESOLVED BY HUMAN DECISION (contract level). JTokkit 1.1.0 verified resolvable through the configured Maven repository (no downgrade to 1.0.0). HD-CG-P0.3-18 does NOT execute or approve EXE-P0.3.B; EXE-P0.3.B may resume under §18.20.H only after fresh Architect and Verifier review is clean and no §18.20.K condition exists. Capability 3 Gate and Capability 4 NOT approved or started.

FINAL EXECUTION PLAN v1.1.2 — HD-CG-P0.3-19 RECORDED (2026-10-06): HD-CG-P0.3-18 remains valid at the T1.1 INTF-072 contract layer (no SanitizerOutput on counter failure; no fabricated, nullable, stale, fallback or verified count; no new error code; never RESTORE_ORIGINAL). Pipeline recovery of the failed optional stage follows frozen EC-114 / architecture §30 / conventions §16.1–§16.2 (discard result, continue with pre-stage representation, no request rejection solely for T1.1 failure, logged, excluded from savings). "Propagates" (HD-CG-P0.3-18) means no contract result, not request rejection. SOURCE-GAP-EXECPLAN-28 RESOLVED BY HUMAN DECISION (layer clarification). EC-114 and frozen sources unchanged. JTokkit 1.1.0 retained. HD-CG-P0.3-19 is NOT approval of EXE-P0.3.B; the Capability 3 path may resume at EXE-P0.3.B under §18.20.H only after fresh Architect and Verifier reviews are clean and no §18.20.K condition exists. Capability 3 Gate and Capability 4 NOT approved or started.

FINAL EXECUTION PLAN v1.1.3 — D GOVERNANCE RECONCILIATION (2026-10-07): SOURCE-GAP-EXECPLAN-31 registered (documented non-blocking P0 gap; frozen interfaces.md §44.4 unchanged); D-specific historical one-commit exception recorded (implementation 994b6f6; human-authorized documentation follow-up baccd17; no general permission); version 1.1.3 (patch-level). No implementation changed. EXE-P0.3.D AI verification to be re-recorded on the final tree; Capability 3 Gate and Capability 4 NOT approved or started.

FINAL EXECUTION PLAN v1.1.4 — CAPABILITY 4 PRE-B RECONCILIATION (2026-10-07): CONTRA-EXECPLAN-02 resolved by human decision HD-CG-P0.4-01 (conservative/fail-closed governs for Capability 4; edge-cases.md EC-060 unchanged, recorded as an accepted documented exception). SOURCE-GAP-EXECPLAN-32 resolved by human decision HD-CG-P0.4-02 (EXE-P0.4.B accepts an OptimizationPolicy as a parameter; no storage/lookup component; persistence deferred). execution-plan.md §18.7 B and H rows updated accordingly. No implementation written. Version 1.1.4 (patch-level). EXE-P0.4.A remains committed (775ce56); EXE-P0.4.B not yet executed. Capability 3 Gate remains APPROVED (2026-10-07); Capability 4 Gate and Capability 5 NOT approved or started.

FINAL EXECUTION PLAN v1.1.5 — EXE-P0.4.B IMPLEMENTATION REGISTRATION (2026-10-07): SOURCE-GAP-EXECPLAN-33 registered (PolicyOverride undefined; OptimizationPolicy omits per_workflow_overrides/per_intent_overrides, mirroring CORE-GAP-03/-04; documented non-blocking). Version 1.1.5 (patch-level). EXE-P0.4.B implemented: PolicyBudgetEnforcer (not a full PolicyEnforcer/INTF-036 realization — only max_cost_per_request enforcement against Capability 1's ledger), OptimizationPolicy, PolicyViolation, BudgetEnforcementResult, all in control_plane/policy/context_policy/. 133/133 tests passing. Not yet committed; not yet AI-verified on the final tree. Capability 3 Gate remains APPROVED; Capability 4 Gate and Capability 5 NOT approved or started.

FINAL EXECUTION PLAN v1.1.5 — EXE-P0.4.B REDESIGN (2026-10-07, HD-CG-P0.4-03): Supersedes the test-count figure in the line above, which predates this redesign. SOURCE-GAP-EXECPLAN-34 (PolicyViolation.policyId made nullable) resolved by human decision HD-CG-P0.4-03: redesign, not accepted deviation. PolicyViolation.policyId is required again, exactly interfaces.md §20.2-conformant. PolicyBudgetEnforcer's missing-policy path returns BudgetEnforcementResult(compliant=false, violations=empty) instead of constructing a PolicyViolation; no new type, field, or enum invented. Two additional tests added (exact-boundary compliance; null-argument fail-fast). 135/135 tests passing (mvn clean test). Architect CONFORMANT WITH FOLLOW-UP (this line is that follow-up); Reviewer PASS (prior HIGH finding closed); Verifier pending. Not yet committed. Capability 3 Gate remains APPROVED; Capability 4 Gate and Capability 5 NOT approved or started.

FINAL EXECUTION PLAN v1.1.5 — EXE-P0.4.B FINAL RECONCILIATION (2026-10-07): Corrects the line above, which was itself committed (as part of `6ec5849`) while still reading "Not yet committed" / "Verifier pending" — both already stale at the moment that commit landed; this line is the superseding, accurate record, per this document's own never-edit-in-place discipline. `EXE-P0.4.B` is committed: `6ec5849` (governance docs, the Architect follow-up) + `7fb15a9` (implementation), followed by `46b1a84` (CLAUDE.md/runbook synchronization, documentation only). Final governance verdicts on the redesigned tree, all re-run after HD-CG-P0.4-03: Architect CONFORMANT WITH FOLLOW-UP (resolved by `6ec5849` itself); Reviewer PASS; Verifier CONFORMANT. 135/135 tests passing (`mvn clean test`). `SOURCE-GAP-EXECPLAN-34` RESOLVED (HD-CG-P0.4-03); `SOURCE-GAP-EXECPLAN-32`/`-33` remain open, non-blocking, and are not prerequisites of `EXE-P0.4.C`. Commit topology reconciled: `3ee4a5d` is pre-B governance (HD-CG-P0.4-01/-02, before any B code existed); `7fb15a9` is the sole B implementation commit; `6ec5849` and `46b1a84` are documentation synchronization, consistent with the established docs/code commit-separation pattern used throughout this plan (e.g. Capability 1's `REM-P0.1.B-01`/`-02`, Capability 2's `EXE-P0.2.B`/`REM-P0.2.B-02`). No history was rewritten. The Capability 4 path continues to `EXE-P0.4.C` under the authorized path opened by `Execute EXE-P0.4.A` (2026-10-07); no fresh `Execute` is required (§18.20.D). Capability 4 Gate and Capability 5 remain NOT approved / NOT started.

FINAL EXECUTION PLAN v1.1.20 — PROPOSED — PENDING EXPLICIT HUMAN APPROVAL — NOT EXECUTION-AUTHORIZED (EAIOC-DELIVERY-03/03A/03C, 2026-11-06): the parent committed version is v1.1.19; this proposal is not in force until the human's explicit approval of it is recorded in the plan text. Q1–Q13 are PROPOSED — PENDING EXPLICIT HUMAN APPROVAL (none approved by the human); five post-Gate remediation units are proposed for registration and none is registered, executed, AI-verified or approved (REM-P0.4.B-01, REM-P0.1.B-03, REM-P0.5.C-01, REM-P0.1.B-04, REM-P0.6.C-01; §18.14.9); AWO-06-G and AWO-06-I are recorded separately in §19.2.9 (criterion (2) of SOURCE-GAP-EXECPLAN-45 NOT SATISFIED, human disposition pending); SOURCE-GAP-EXECPLAN-12, -15, -40, -45 and -52 remain OPEN; Gates P0.1–P0.6 not reopened; EXE-P1.1.A unapproved and EXE-P1.1.B blocked; ADR-0005 and all proposed contracts unratified; no Java, test, contract or governance-agent file changed. No Execute is authorized by this line.

FINAL EXECUTION PLAN v1.1.21 — Q1–Q13 AND TWO INTERPRETATIONS HUMAN-APPROVED (EAIOC-DELIVERY-04, 2026-11-06): the decisions are recorded in §18.14.9 with their approval date and source; the five post-Gate remediation units are REGISTERED / NOT EXECUTED (REM-P0.4.B-01, REM-P0.1.B-03, REM-P0.5.C-01, REM-P0.1.B-04, REM-P0.6.C-01) and none is executed, AI-verified, human-approved as an implementation, or execution-authorized; SOURCE-GAP-EXECPLAN-12, -15, -40, -45 and -52 remain OPEN (criterion (2) of -45 NOT SATISFIED); AWO-06-G and AWO-06-I records unchanged; Gates P0.1–P0.6 not reopened; EXE-P1.1.A unapproved and EXE-P1.1.B blocked; ADR-0005 and all other proposed contracts unratified; the 58-field canonical schema and tenant/organization identity semantics unchanged; no Java, test, contract or governance-agent file changed. Version 1.1.21. Each unit still needs its own explicit Execute, AI Verification and separate Approve; no Execute is authorized by this line.

FINAL EXECUTION PLAN v1.1.22 — REM-P0.4.B-01 EXECUTED, AI-VERIFIED AND HUMAN-APPROVED (EAIOC-DELIVERY-08, 2026-11-14): the unit is recorded in §18.14.9 with its commits (`2abf4af`, and the human-authorized corrective follow-up `db79362`), its AI Verification verdict (PASS WITH DOCUMENTED NON-BLOCKING GAP), its test evidence (346/346) and the operator's explicit `Approve REM-P0.4.B-01`; the approval covers that unit and those two commits only; Request A (currency of `max_cost_per_request` / `max_monthly_cost`) and Request B (production tokenizer source and certification) remain OPEN and unregistered, and no source gap is closed (SOURCE-GAP-EXECPLAN-12, -15, -40, -45 and -52 remain OPEN; criterion (2) of -45 NOT SATISFIED); the cache-write limitation and four LOW Architect documentation observations are carried into the REM-P0.5.C-01 and REM-P0.6.C-01 pre-flights; REM-P0.1.B-03, REM-P0.5.C-01, REM-P0.1.B-04 and REM-P0.6.C-01 remain REGISTERED / NOT EXECUTED and none is execution-authorized; Gates P0.1–P0.6 not reopened; EXE-P1.1.A unapproved and EXE-P1.1.B blocked; ADR-0005 and all other proposed contracts unratified; the 58-field canonical schema and tenant/organization identity semantics unchanged; no Java, test, contract or governance-agent file changed by this version. Version 1.1.22. Each remaining unit still needs its own explicit Execute, AI Verification and separate Approve; no Execute is authorized by this line.

FINAL EXECUTION PLAN v1.1.23 — REM-P0.1.B-03 EXECUTED, AI-VERIFIED AND HUMAN-APPROVED; INTEGRATED: NO (EAIOC-DELIVERY-10, 2026-11-16): the unit is recorded in §18.14.9 with its commit (`7393cb0`, parent `464977b`), its test evidence stated separately (422/422 in the full workspace, 11 of which are user-owned untracked `journey/*` tests, and 411/411 on the committed tree alone), its verification evidence stated separately (the original Architect/Reviewer/Verifier verdicts are self-attested prose in the commit message; the post-commit verification of 2026-11-16, a fresh read-only Verifier, returned CONFORMANT WITH DOCUMENTED GAPS) and the operator's explicit `Approve REM-P0.1.B-03`; the approval covers that unit and that commit only and does not reopen Gate P0.1; the unit is not integrated (no production caller; REM-P0.6.C-01 owns composition) and its Definition of Done (5) limitations are carried, not closed (convention-enforced sanctioned path, best-effort non-atomic existence check, in-memory only with durable persistence ADR-gated, caller-asserted provenance); the Q9 reject-versus-same-result tension and the failed-first-execution consequence are carried undecided into the REM-P0.6.C-01 pre-flight; Request A (currency of `max_cost_per_request` / `max_monthly_cost`) and Request B (production tokenizer source and certification) remain OPEN and unregistered, and no source gap is closed (SOURCE-GAP-EXECPLAN-12, -15, -40, -45, -46 and -52 remain OPEN; criterion (2) of -45 NOT SATISFIED); the REM-P0.4.B-01 cache-write limitation and four LOW Architect documentation observations are carried into the REM-P0.5.C-01 and REM-P0.6.C-01 pre-flights; REM-P0.5.C-01, REM-P0.1.B-04 and REM-P0.6.C-01 remain REGISTERED / NOT EXECUTED and none is execution-authorized (REM-P0.5.C-01 is the next candidate for pre-flight only); Gates P0.1–P0.6 not reopened; EXE-P1.1.A unapproved and EXE-P1.1.B blocked; ADR-0005 and all other proposed contracts unratified; the 58-field canonical schema and tenant/organization identity semantics unchanged; no Java, test, contract or governance-agent file changed by this version. Version 1.1.23. Each remaining unit still needs its own explicit Execute, AI Verification and separate Approve; no Execute is authorized by this line.

FINAL EXECUTION PLAN v1.1.24 — REM-P0.5.C-01 EXECUTED, AI-VERIFIED AND HUMAN-APPROVED; INTEGRATED: NO (EAIOC-DELIVERY-11, 2026-11-18): the unit is recorded in §18.14.9 with its commit (`f1b413e`, parent `4885b78`), its test evidence stated separately (471/471 in the full workspace, 11 of which are user-owned untracked `journey/*` tests, and 460/460 on the committed tree alone; 49 new tests; 422 and 411 before the unit), its verification evidence stated separately (Architect pre-flight APPROVED WITH CONDITIONS, Reviewer PASS WITH REQUIRED FOLLOW-UP then PASS on delta review, Verifier CONFORMANT WITH DOCUMENTED GAPS, the Verifier not having run Maven; unit verdict PASS WITH DOCUMENTED NON-BLOCKING GAP) and the operator's explicit `Approve REM-P0.5.C-01`; the approval covers that unit and that commit only, does not reopen any Capability Gate and ratifies nothing (ADR-0005 stays PROPOSED); the unit is not integrated (no production caller; REM-P0.6.C-01 owns composition) and is an interim, single-attempt, provider-neutral port, not the full LLMProvider, with ScriptedExecutionPort a test double and no real vendor adapter in existence; its limitations are carried, not closed (non-nullable input/output usage with a typed failure instead of zeros, flattened promptContent, String-narrowed result content, maxOutputTokens >= 1 plausibility guard, no contract-test base, no ControlPlaneError mapping, non-null cacheWriteTokens as data only invalidating the REM-P0.4.B-01 upper-bound claim, null usage to be mapped to NOT_MEASURED by REM-P0.1.B-04); the REM-P0.4.B-01 and REM-P0.1.B-03 limitations and the undecided Q9 items stand; Request A (currency of `max_cost_per_request` / `max_monthly_cost`) and Request B (production tokenizer source and certification) remain OPEN and unregistered, and no source gap is closed (SOURCE-GAP-EXECPLAN-12, -15, -40, -45, -46 and -52 remain OPEN; criterion (2) of -45 NOT SATISFIED); REM-P0.1.B-04 and REM-P0.6.C-01 remain REGISTERED / NOT EXECUTED and none is execution-authorized (REM-P0.1.B-04's Dependencies cell is now fully met and it is a candidate for pre-flight only; REM-P0.6.C-01 needs REM-P0.1.B-04 first); Gates P0.1–P0.6 not reopened; EXE-P1.1.A unapproved and EXE-P1.1.B blocked; ADR-0005 and all other proposed contracts unratified; the 58-field canonical schema and tenant/organization identity semantics unchanged; no Java, test, contract or governance-agent file changed by this version. Version 1.1.24. Each remaining unit still needs its own explicit Execute, AI Verification and separate Approve; no Execute is authorized by this line.

FINAL EXECUTION PLAN v1.1.25 — REM-P0.1.B-04 EXECUTED, AI-VERIFIED AND HUMAN-APPROVED; INTEGRATED: NO (EAIOC-DELIVERY-12, 2026-11-19): the unit is recorded in §18.14.9 with its commit (`ac194a8`, parent `ec507e7`; 18 files), its test evidence stated separately (536/536 in the full workspace, 11 of which are user-owned untracked `journey/*` tests, and 525/525 on the committed tree alone; 65 new tests; 471 and 460 before the unit), its verification evidence stated separately (Architect pre-flight APPROVED WITH CONDITIONS, Reviewer PASS WITH REQUIRED FOLLOW-UP then PASS on delta review, Verifier CONFORMANT WITH DOCUMENTED GAPS, the Verifier not having run Maven; unit verdict PASS WITH DOCUMENTED NON-BLOCKING GAP) and the operator's explicit `Approve REM-P0.1.B-04`; the approval covers that unit and that commit only, does not reopen Capability Gate P0.1, approves no integration and ratifies nothing (ADR-0005 stays PROPOSED); the unit is not integrated (no production caller; REM-P0.6.C-01 owns composition) and its limitations are carried, not closed (the stricter `verified` rule over 16 retained members, provenance for 17 members held in ProducedEntry and not the persisted record, inferred retained mappings, the currency/pricing_version attribution-placeholder edge, conservative not-measured cost semantics, the package-private evidence-injection boundary, no logging); the REM-P0.4.B-01, REM-P0.1.B-03 and REM-P0.5.C-01 limitations and the undecided Q9 items stand; Request A (currency of `max_cost_per_request` / `max_monthly_cost`) and Request B (production tokenizer source and certification) remain OPEN and unregistered, and no source gap is closed (SOURCE-GAP-EXECPLAN-11, -12, -15, -40, -45, -46 and -52 remain OPEN; criterion (2) of -45 NOT SATISFIED); REM-P0.6.C-01, the last registered post-Gate unit, remains REGISTERED / NOT EXECUTED and is not execution-authorized (its Dependencies cell is now fully met and it is a candidate for pre-flight only, whose pre-flight must independently re-check every common §18.14.9 precondition and carry the outstanding items without resolving them by undocumented inference); Gates P0.1–P0.6 not reopened; EXE-P1.1.A unapproved and EXE-P1.1.B blocked; ADR-0005 and all other proposed contracts unratified; the 58-field canonical schema and tenant/organization identity semantics unchanged; no Java, test, contract or governance-agent file changed by this version. Version 1.1.25. Each remaining unit still needs its own explicit Execute, AI Verification and separate Approve; no Execute is authorized by this line.

FINAL EXECUTION PLAN v1.1.26 — REM-P0.6.C-01 EXECUTED, AI-VERIFIED AND HUMAN-APPROVED; REM-P0.6.C-02 REGISTERED / NOT EXECUTED (2026-11-27, operator-directed): the unit is recorded in §18.14.9 with its commit (`158609a`, parent `ab32603`; 13 files), the operator's approval authorization, 567/567 tests (31 new; last run before the commit on identical files), the review verdicts and their limitations, and its residuals (non-atomic duplicate admission, request-id consumption after a failed first execution, no durable audit sink, interim prompt flattening, production requests blocked until a provider adapter / framing-allowance value / Request B exist, self-recorded journey-hash evidence); the composition root exists and is proved against a deterministic test adapter only, `SOURCE-GAP-EXECPLAN-40` is NOT closed, no gate is approved and Gates P0.1–P0.6 are not reopened; `REM-P0.6.C-02` (E1, local measurement-only layer-overhead experiment, H-R1 accepted provisionally for this registration only) is registered, not executed and not execution-authorized — it needs a separate explicit `Execute REM-P0.6.C-02`, and Requests A and B, provider selection and a provider adapter are not its prerequisites; Requests A and B remain OPEN; ADR-0005 and all other proposed contracts unratified; no Java, test, contract or governance-agent file changed by this version. Version 1.1.26. Each remaining unit still needs its own explicit Execute, AI Verification and separate Approve; no Execute is authorized by this line.

FINAL EXECUTION PLAN v1.1.27 — REM-P0.6.C-02 (E1) EXECUTED, INDEPENDENTLY REVIEWED (PASS WITH DOCUMENTED GAPS) AND HUMAN-APPROVED AS A BOUNDED MEASUREMENT UNIT (2026-11-28, operator's bounded authorization, not a literal Approve command): evidence record in control_plane/application/E1_LayerOverheadResults.md; no gate approved, EXE-P0.2.B not authorized, no provider integration, no cost or savings claim, no source gap closed; Requests A and B open; ADR-0005 PROPOSED; no unit execution-authorized.

FINAL EXECUTION PLAN v1.1.28 — FIRST REAL PROVIDER VERTICAL SLICE (operator-directed, unregistered, 2026-11-28): Anthropic Messages adapter implemented and tested offline (590/590); NOT run against the real provider (no key); ADR-0005 PROPOSED, Requests A and B OPEN, SOURCE-GAP-EXECPLAN-40 NOT closed, no gate approved, EXE-P0.2.B not authorized.

FINAL EXECUTION PLAN v1.1.29 — PRE-LIVE ADAPTER HARDENING (operator-directed, unregistered, 2026-11-28): response-size test made non-vacuous, cache-aware input-token accounting, base-URL opt-in and no-redirect proof, stall cleanup via stream close (limits disclosed), exception classification, strict JSON, recursive guards; NOT run against the real provider; ADR-0005 PROPOSED, Requests A and B OPEN, SOURCE-GAP-EXECPLAN-40 NOT closed, no gate approved, EXE-P0.2.B not authorized.

FINAL EXECUTION PLAN v1.1.30 — TECH-004 DUPLICATE-BLOCK WORK RECORDED (operator-directed, unregistered, historical record only, 2026-11-30): `17bb05f`, `eda6c3c` and `a535ffe` recorded as an interim, non-canonical, research-maturity, default-OFF, user-input-only exact duplicate-block optimization with a structural quality gate (752 tests, 0 failures, 3 skipped, reported; Reviewer PASS WITH REQUIRED FOLLOW-UP, Verifier CONFORMANT WITH DOCUMENTED GAPS; final Reviewer-requested edits NOT re-reviewed); NOT retroactive authorization; NOT the canonical `T1.10`/INTF-007 implementation; `EXE-P1.1.A` unapproved, `EXE-P1.1.B` blocked, `SOURCE-GAP-EXECPLAN-40` NOT closed, Requests A and B OPEN, ADR-0005 PROPOSED, no gate approved, no unit execution-authorized.

FINAL EXECUTION PLAN v1.1.31 — N-6 AND DC-5 DECISIONS RECORDED (2026-12-02, human-approved decision package; documentation/governance only): N-6 adopted in part as forward-looking target requirements (`interfaces.md` §5.1 tenant members, TS-1, TS-2, TS-4, the TS-5 verification invariant only, and the corresponding fail-closed requirements of `architecture.md` §49.2/§49.4/§49.7); TS-3, TS-6 to TS-10 and `interfaces.md` §27.4/§23.4 remain proposed; DC-5 retained as a separate target definition, not equivalent to P0 `String.isBlank()`, with a platform-wide validation-alignment decision required before implementation creates or verifies `ContextItem` identity pairs; nothing implemented, no tenant isolation claimed; `EXE-P1.1.A` not approved, `EXE-P1.1.B` blocked, no gate approved, no execution authorized; `SOURCE-GAP-EXECPLAN-44`, `-45` and `-46` to `-53` remain OPEN.

FINAL EXECUTION PLAN v1.1.32 — N-6 / DC-5 RECONCILIATION (2026-12-02, human-directed; documentation/governance only): the N-6 adoption of v1.1.31 is unchanged; the specific `RESTORE_ORIGINAL` prohibition is not adopted through N-6 and remains subject to open finding N-5; the TS-5 source timing (inputs before use; generated outputs before release or persistence) is preserved with the adopted invariant, TS-3 still proposed; the DC-5 platform-wide validation-alignment prerequisite applies before `EXE-P1.1.B` creates or validates `ContextItem` identity pairs; a cross-document consistency finding (`conventions.md` §13.11, `architecture.md` §49.3/§49.8) is recorded as pending; nothing implemented; `EXE-P1.1.A` not approved, `EXE-P1.1.B` blocked, no gate approved, no execution authorized; `SOURCE-GAP-EXECPLAN-44`, `-45` and `-46` to `-53` remain OPEN.

FINAL EXECUTION PLAN v1.1.33 — N-5 / N-6 / DC-5 PRECISION CORRECTION (2026-12-02, human-directed; documentation/governance only): the restore-rule wording comparison now includes `security.md` `SC-016` and other unqualified formulations, with none chosen and N-5 OPEN; the adoption status of "every other optimization fallback" in `architecture.md` §49.7 is recorded UNRESOLVED; DC-5 timing (invalid `Execute` versus start-then-`BLOCKED`) is NOT decided; six open human decisions listed; no approved N-6 or DC-5 decision changed; no implementation, no approval, no execution authorization; `EXE-P1.1.A` not approved, `EXE-P1.1.B` blocked; `SOURCE-GAP-EXECPLAN-44`, `-45` and `-46` to `-53` remain OPEN.

FINAL EXECUTION PLAN v1.1.34 — N-5 / N-6 / DC-5 CONSISTENCY CORRECTION (2026-12-02, human-directed; documentation/governance only): the N-5 comparison adds the second sentence of the TS-8 generated-item row and the fallback-only-after-checks wordings; the `conventions.md` §13.11 fallback wording is recorded with its standing under N-6 undecided; DC-5 timing cross-references added; eight human decisions are listed as open, adding whether `SOURCE-GAP-EXECPLAN-45` criterion (2) conditions `EXE-P1.1.B` and whether two further TS-5 sentences are in the adopted invariant; none is resolved; no approved N-6 or DC-5 decision changed; no implementation, no approval, no execution authorization; `EXE-P1.1.A` not approved, `EXE-P1.1.B` blocked; `SOURCE-GAP-EXECPLAN-44`, `-45` and `-46` to `-53` remain OPEN.

FINAL EXECUTION PLAN v1.1.35 — v1.1.34 LOW-FINDING CLEANUP (2026-12-02, human-directed; documentation/governance only): the two v1.1.34 correction and assessment rounds are recorded; one `architecture.md` §49.7 reference is clarified; the cross-document finding and the `conventions.md` §13.11 fallback question are worded separately; DC-5 navigation pointers added without editing unit rows or changing any condition; all eight open human decisions remain open; no approved N-6 or DC-5 decision changed; no implementation, no approval, no execution authorization; `EXE-P1.1.A` not approved, `EXE-P1.1.B` blocked; `SOURCE-GAP-EXECPLAN-44`, `-45` and `-46` to `-53` remain OPEN.

FINAL EXECUTION PLAN v1.1.36 — R2 CRITERION (2) ASSESSMENT STANDARD RECORDED (human-approved 2026-12-03 by a pasted approval block; documentation/governance only): R2-AMENDMENT-06 recorded verbatim in §19.2.9 (SHA-256 `bf8c6654…8209767`); the approval sets the standard and satisfies nothing; criterion (2) NOT SATISFIED; N-5 undecided; safe-mode validation and implementation not authorized; `EXE-P1.1.A` not approved, `EXE-P1.1.B` blocked and not authorized; `SOURCE-GAP-EXECPLAN-45` OPEN; no source gap closed; no commit or push authorized.

FINAL EXECUTION PLAN v1.1.37 — REM-P0.6.C-05 REGISTERED / NOT EXECUTED (operator's H1–H8 approval, 2026-12-03, pasted approval block; documentation/governance only): local CLI and packaged application recorded in §18.14.9 as a one-time Separately Authorized exception with no precedent; no implementation or execution authorization — a separate explicit `Execute REM-P0.6.C-05` is required; no gate approved; no source gap closed; `SOURCE-GAP-EXECPLAN-45` OPEN; criterion (2) NOT SATISFIED; `EXE-P1.1.A` not approved; `EXE-P1.1.B` blocked; `ADR-0005` PROPOSED; no live or paid provider call and no push authorized.

FINAL EXECUTION PLAN v1.1.38 — REM-P0.6.C-05 REGISTRATION CORRECTED (operator authorization 2026-12-04; documentation/governance only): verification findings A–E applied to the §18.14.9 entry; inputs with no approved source recorded as undecided; REM-P0.6.C-05 REGISTERED / NOT EXECUTED and not execution-authorized; H1–H8, exclusions, guard restrictions and schedule targets preserved; no gate approved; no source gap closed; `SOURCE-GAP-EXECPLAN-45` OPEN; `ADR-0005` PROPOSED; no push authorized.

FINAL EXECUTION PLAN v1.1.39 — REM-P0.6.C-05 REGISTRATION CORRECTED (operator authorization 2026-12-04; documentation/governance only): common execution governance reproduced exactly with applicability; low findings may be recorded with justification; REM-P0.6.C-05 REGISTERED / NOT EXECUTED and not execution-authorized; no gate approved; no source gap closed; `SOURCE-GAP-EXECPLAN-45` OPEN; `ADR-0005` PROPOSED; no push authorized.

FINAL EXECUTION PLAN v1.1.40 — REM-P0.6.C-05 AMENDED (operator authorization 2026-12-04; documentation/governance only): decisions D1–D6 and C0–C12, the exit-code contract and the implementation boundaries recorded; `Execute` issued and paused before implementation; no code written; implementation needs the operator's separate authorization; no gate approved; no source gap closed; `SOURCE-GAP-EXECPLAN-45` OPEN; `ADR-0005` PROPOSED; no push authorized.

FINAL EXECUTION PLAN v1.1.41 — REM-P0.6.C-05 STATE RECORDED (operator instruction 2026-12-05; documentation/governance recording only): IMPLEMENTED, TESTED, COMMITTED, AI-VERIFIED; HUMAN APPROVAL PENDING; corrective commit as a disclosed exception to H7 and common-governance item 5; no gate approved; no source gap closed; `SOURCE-GAP-EXECPLAN-45` OPEN; `ADR-0005` PROPOSED; no push authorized.

FINAL EXECUTION PLAN v1.1.42 — REM-P0.6.C-05 AMENDED AND RECORDED (operator decision 2026-12-05): a STOP response with empty or whitespace-only text is withheld with exit 6; IMPLEMENTED, TESTED, COMMITTED, AI-VERIFIED; HUMAN APPROVAL PENDING; commit as a further disclosed exception to H7 and common-governance item 5; no gate approved; no source gap closed; `SOURCE-GAP-EXECPLAN-45` OPEN; `ADR-0005` PROPOSED; no push authorized.

FINAL EXECUTION PLAN v1.1.43 — REM-P0.6.C-05 AUTHORIZATION CLARIFIED (operator statement 2026-12-05; documentation/governance recording only): the 2026-12-04 instruction was the authorization in substance for the original implementation; IMPLEMENTED, TESTED, COMMITTED, AI-VERIFIED; HUMAN APPROVAL PENDING; H7 and corrective-commit exceptions stand; no gate approved; no source gap closed; `SOURCE-GAP-EXECPLAN-45` OPEN; `ADR-0005` PROPOSED; no push authorized.

FINAL EXECUTION PLAN v1.1.44 — REM-P0.6.C-05 AUTHORIZATION HISTORY CORRECTED (operator instruction 2026-12-05; documentation/governance recording only): `Execute` issued before the pause; the 4 December instruction preceded the first production write; session assessment: authorized with documented procedural exceptions; IMPLEMENTED, TESTED, COMMITTED, AI-VERIFIED; HUMAN APPROVAL PENDING; no gate approved; no source gap closed; `SOURCE-GAP-EXECPLAN-45` OPEN; `ADR-0005` PROPOSED; no push authorized.

FINAL EXECUTION PLAN v1.1.45 — REM-P0.6.C-05 RECORD SUPPLEMENTED (documentation/governance recording only): further exceptions and instruction provenance recorded; authorization classification disputed and UNRESOLVED (D-37); HUMAN APPROVAL PENDING; no gate approved; no source gap closed; `SOURCE-GAP-EXECPLAN-45` OPEN; `ADR-0005` PROPOSED; no push authorized.

FINAL EXECUTION PLAN v1.1.46 — STALE STATE REFERENCES CORRECTED AND REM-P0.6.C-05 RECORD SUPPLEMENTED (documentation recording only): HUMAN APPROVAL PENDING; D-07, D-37 and D-44 unresolved; no unit execution-authorized; no gate newly approved; no source gap newly closed, reclassified or registered; SOURCE-GAP-EXECPLAN-45 OPEN; ADR-0005 PROPOSED; no push authorized.

FINAL EXECUTION PLAN v1.1.47 — PACKAGE D2 REFERENCE AND STATE-WORDING CORRECTIONS APPLIED (documentation recording only): HUMAN APPROVAL PENDING; D-07, D-37, D-38, D-39, D-40 and D-44 open and unresolved; no unit execution-authorized; no additional capability gate approved by this documentation correction (previously approved capability gates unchanged); no source gap closed, reclassified or registered; SOURCE-GAP-EXECPLAN-45 OPEN; ADR-0005 PROPOSED; this record authorizes no push.

FINAL EXECUTION PLAN v1.1.48 — D-34 OPTION A RECORDED AND E1-001a APPLIED (documentation recording only): D-34 approved only as scoped in §18.14.10; MV-01 and MV-02 not complete; no milestone entered or approved; HUMAN APPROVAL PENDING (`REM-P0.6.C-05`); D-07, D-37, D-38, D-39, D-40 and D-44 open and unresolved; MPD-14 and D-35 open; E1-001b and schema changes not authorized; no unit execution-authorized; no additional capability gate approved; no source gap closed, reclassified or registered in this plan; SOURCE-GAP-EXECPLAN-45 OPEN; ADR-0005 PROPOSED; this record authorizes no push.

FINAL EXECUTION PLAN v1.1.49 — STATUS-RECORDS OWNERSHIP CLARIFIED (E1-016B; documentation recording only): no unit, gate, decision, authorization, milestone or source-gap state changed; HUMAN APPROVAL PENDING (`REM-P0.6.C-05`); D-07, D-37, D-38, D-39, D-40 and D-44 open and unresolved; no unit execution-authorized; SOURCE-GAP-EXECPLAN-45 OPEN; ADR-0005 PROPOSED; this record authorizes no push.

FINAL EXECUTION PLAN v1.1.50 — STATUS-RECORDS WORDING CLARIFIED (E1-016C; documentation recording only): no unit, gate, decision, authorization, milestone or source-gap state changed; HUMAN APPROVAL PENDING (`REM-P0.6.C-05`); D-07, D-37, D-38, D-39, D-40 and D-44 open and unresolved; no unit execution-authorized; SOURCE-GAP-EXECPLAN-45 OPEN; ADR-0005 PROPOSED; this record authorizes no push.

FINAL EXECUTION PLAN v1.1.51 — REM-P0.6.C-06 REGISTERED / NOT EXECUTED (documentation recording only): execution requires a separate `Execute REM-P0.6.C-06`; no unit execution-authorized; HUMAN APPROVAL PENDING (`REM-P0.6.C-05`); D-07, D-37, D-38, D-39, D-40 and D-44 open and unresolved; D-34 unchanged; no capability gate approved or reopened; SOURCE-GAP-EXECPLAN-45 OPEN; ADR-0005 PROPOSED; this record authorizes no commit and no push.

FINAL EXECUTION PLAN v1.1.52 — REM-P0.6.C-06 REGISTRATION CORRECTED (documentation recording only): the unit stays REGISTERED / NOT EXECUTED; execution requires a separate `Execute REM-P0.6.C-06`; no unit execution-authorized; HUMAN APPROVAL PENDING (`REM-P0.6.C-05`); D-07, D-37, D-38, D-39, D-40 and D-44 open and unresolved; D-34 unchanged; no capability gate approved or reopened; SOURCE-GAP-EXECPLAN-45 OPEN; ADR-0005 PROPOSED; this record authorizes no commit and no push.

FINAL EXECUTION PLAN v1.1.53 — REM-P0.6.C-06 RECONCILED (documentation recording only): implementation present in checkpoint commit `86447b5`; AI VERIFICATION `PASS WITH DOCUMENTED NON-BLOCKING GAP` (retroactive); R-01 Option A recorded; HUMAN ACCEPTANCE PENDING (`Approve REM-P0.6.C-06` not given); no unit execution-authorized; HUMAN APPROVAL PENDING (`REM-P0.6.C-05`); no capability gate approved or reopened; D-34 unchanged; SOURCE-GAP-EXECPLAN-45 OPEN; ADR-0005 PROPOSED; this record authorizes no further commit or push beyond its own documentation commit.

FINAL EXECUTION PLAN v1.1.54 — REM-P0.6.C-06 HUMAN-APPROVED (documentation recording only; operator command `Approve REM-P0.6.C-06`, 2026-12-18; this unit only): no unit execution-authorized; HUMAN APPROVAL PENDING (`REM-P0.6.C-05`); no capability gate approved or reopened; D-34 unchanged; SOURCE-GAP-EXECPLAN-45 OPEN; ADR-0005 PROPOSED; this record authorizes no commit and no push.

FINAL EXECUTION PLAN v1.1.55 — D-37 RECORDED (documentation recording only; operator decision of 2026-12-18): `REM-P0.6.C-05` authorization classification "AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED"; D-38, D-39, D-40 OPEN; HUMAN APPROVAL PENDING (`REM-P0.6.C-05`); no recovery amendment adopted; no unit execution-authorized; no capability gate approved or reopened; SOURCE-GAP-EXECPLAN-45 OPEN; ADR-0005 PROPOSED; this record authorizes no commit and no push.

FINAL EXECUTION PLAN v1.1.56 — D-37 RECORD CONSISTENCY CORRECTED (documentation recording only): the D-37 decision ("AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED") and its scope are unchanged; D-38, D-39, D-40 OPEN; HUMAN APPROVAL PENDING (`REM-P0.6.C-05`); V2 PROPOSED and NOT APPROVED; no finding or exception waived or fixed; no unit execution-authorized; no capability gate approved or reopened; SOURCE-GAP-EXECPLAN-45 OPEN; ADR-0005 PROPOSED; this record authorizes no commit and no push.

FINAL EXECUTION PLAN v1.1.57 — D-39 RECORDED AS A BOUNDED HISTORICAL DISPOSITION (documentation recording only; operator decision of 2026-12-20): `REM-P0.6.C-05` exceptions E-01 to E-12 recorded with their per-item qualifications (E-01 breach not established, E-11 unconfirmed, E-12 candidate only); all 18 findings (P0 0, P1 2, P2 7, P3 9) preserved, P2-1, P2-2 and P3-3 UNVERIFIED at the current HEAD; D-37 unchanged; D-38 and D-40 OPEN; HUMAN APPROVAL PENDING (`REM-P0.6.C-05`); V2 PROPOSED and NOT APPROVED; no finding or exception waived, fixed or closed; no residual risk accepted; no unit execution-authorized; no capability gate approved or reopened; SOURCE-GAP-EXECPLAN-45 OPEN; ADR-0005 PROPOSED; this record itself authorizes no commit and no push (its documentation commit is a separate operator-directed action).

FINAL EXECUTION PLAN v1.1.58 — REM-P0.5.B-01 REGISTERED / NOT EXECUTED / NOT EXECUTION-AUTHORIZED (documentation recording only; S4-42 application of the Product Owner-approved S3 plan amendment recorded in S4-41; unit class Option A decided 2026-12-24, H-R1 provisional for this registration only; no Execute issued, no AI Verification, no human unit approval, no code, test or build; no gate approved or reopened; no source gap or Section S row closed).

FINAL EXECUTION PLAN v1.1.59 — REM-P0.5.B-01 EXECUTED, COMMITTED AND AI-VERIFIED (PASS WITH DOCUMENTED NON-BLOCKING GAP; documentation recording only; S4-43): final tree 884 run / 0 failures / 0 errors / 3 skipped; T05 structural-only, T41 out of slice, T46 review item, T48 conditional and not applicable; HUMAN APPROVAL PENDING (`Approve REM-P0.5.B-01` not issued); no gate approved or reopened; no source gap or Section S row closed; the stage remains opt-in and default-off.

FINAL EXECUTION PLAN v1.1.60 — REM-P0.5.B-01 HUMAN-APPROVED (documentation recording only; operator command `Approve REM-P0.5.B-01`, 2026-12-28, after AI Verification `PASS WITH DOCUMENTED NON-BLOCKING GAP`): approves this unit and its commits only; the documented gaps (T05 structural-only, T41 out of slice, T46 review item, T48 not applicable, out-of-area Javadoc inaccuracies, open status-name and admitted-result gaps) are not closed; no capability gate approved or reopened; no source gap or Section S row closed; the stage remains opt-in and default-off; nothing further is execution-authorized.

FINAL EXECUTION PLAN v1.1.61 — PRODUCT MILESTONE "SINGLE-PROVIDER END-TO-END VERTICAL SLICE" RECORDED (documentation recording only; Product Owner approval of 2026-12-28 relayed through the S4-45 prompt): APPROVED FOR ROADMAP RECORDING — NOT STARTED — NOT COMPLETE — NOT EXECUTION-AUTHORIZED; no Master Plan milestone entered; no unit registered; `REM-P0.6.C-05` still HUMAN APPROVAL PENDING (D-38 and D-40 open); no gate, ADR, tokenizer or source gap approved or closed; no Section S row moved.
