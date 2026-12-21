# EAIOC Master Plan: human approval record

This record is the evidence that adopts the version named below. **Part A** records what the human operator stated. **Part B** is the recording AI session's interpretation; the operator has not approved it and it approves nothing. Where Part B and Part A differ, Part A governs. The approved file is not edited, so its own header still reads "PROPOSED"; for the decisions in section 3, this record governs.

## Part A: the operator's statements

### 1. Approved document

| Item | Value |
|---|---|
| Document | `docs/EAIOC_Master_Product_Architecture_Governance_Delivery_Plan_v0.5_PROPOSED.md` |
| Version | 0.5 |
| SHA-256 | `500f619521fed2042fb40a36ddb14af1cf539383cf25b1b6658c0e83c5ebd765` |
| Predecessor (version 0.4, retained unchanged) SHA-256 | `f675b1505300beb7e3ed0aface0939da948deb398692b5d7bd2aa61f062726c4` |
| Both hashes verified before recording | Yes, 2026-12-08 |
| Repository HEAD at recording | `a573c542ac214a9d038a43802fada719ad21c105` (neither plan file was then committed) |

### 2. Date, approver and evidence

- **Recorded:** 2026-12-08, 18:04 or later, UTC+05:30.
- **Evidence:** two instructions in the Claude Code session of 2026-12-08, pasted text, outside the repository. The first gave the approval with the Product Owner name left as a placeholder, so nothing was recorded. The second supplied the name and directed: "Record MPD-01, MPD-02, MPD-10 and MPD-13 against the exact v0.5 SHA-256."
- **Product Owner:** Brahma Reddy. The operator's words: "I confirm the designation of Brahma Reddy as the human Product Owner responsible for EAIOC milestone acceptance and programme go/change/stop decisions under MPD-13."

### 3. Decisions approved

| ID | State | Decision, in the operator's words |
|---|---|---|
| MPD-01 | APPROVED | Adopt EAIOC Master Plan v0.5 and its authority rules |
| MPD-02 | APPROVED | Adopt the proposed product capability hierarchy and capability ID rules in §4 |
| MPD-10 | APPROVED | Accept MS-00 as the programme baseline-reconciliation precondition |
| MPD-13 | APPROVED | Designate Brahma Reddy as Product Owner for milestone acceptance and programme go/change/stop decisions |

No other decision is approved.

### 4. Meaning of the approval, in the operator's words

"This adopts the specified programme-level plan, its capability hierarchy, milestone structure, governance rules and success-measurement approach."

### 5. Exclusions, in the operator's words

"It does NOT approve or authorize:
- Any implementation or remediation unit.
- Any capability gate.
- Any source-gap closure.
- Any ADR that is still proposed.
- Any new SC-3 capability.
- Any live provider call, credential use or spending.
- Any commit or push.
- Any relaxation of existing security or verification rules.
- Any automatic transition from one milestone or execution unit to another.

All other decisions remain in their existing states unless expressly named above. In particular, MPD-11, MPD-14, D-19, D-20, D-37 to D-40 and all other pending decisions remain open."

## Part B: the recording session's interpretation (not approved by the operator)

### 6. Limits of the words in section 4

Section 4 is read together with section 5: it adopts nothing that depends on a decision still open.

| Words | Read as covering | Not covered |
|---|---|---|
| "governance rules" | The authority rules of §1 (MPD-01), the ID rules of §4 (MPD-02) and the plan's other rules that depend on no open decision | The §8 severity definitions and finding lifecycle (MPD-05); any rule the plan marks as awaiting a decision |
| "success-measurement approach" | The approach of proving net value per successful outcome, with quality and security preserved, and the conditions of §13.2 that depend on no open decision | The native-baseline arm and CPSO method (D-03); the verification profiles and any change to `verified` (MPD-11); commercial thresholds (MPD-06); live runs (MPD-14). No result is claimed |

### 7. State of particular plan parts

| Plan part | State |
|---|---|
| §8, including the severity definitions (§8.3), the finding lifecycle (§8.1, §8.2), the release-claim rule (§8.3) and the rules of §8.4 | **Not adopted: MPD-05 is open.** Existing execution-plan and source-document rules are unaffected |
| §13.1 sentence "The release-claim rule of §8.3 applies at every stage" | A reference to a rule that is not adopted. It has no effect unless MPD-05 is approved. Until then the plan supplies no adopted release-claim rule; this needs a decision before any release claim |
| §16.2 work intake | Part of the adopted plan; its unregistered-work bullet stays a proposal within D-06; where it refers to §8.3 severity, a stated risk is used; it authorizes nothing |
| §12.7 verification profiles | A proposal: MPD-11 open |
| §12.8 live-run classes | Applied only as a restriction: no provider run without an MPD-14 approval; none exists |
| §16.3 registers | Not to be created: MPD-04 open |
| SC-3 items and pull-forwards | Not adopted: MPD-03, MPD-07 and their own decisions open |
| MPD-12 early customer discovery | Open |

## Both parts

### 8. Execution authorization

Unchanged. `docs/execution-plan.md` remains the operational execution and authorization control. No unit, gate, ADR, finding or source gap changed state.

### 9. Revision history

| Revision | Change |
|---|---|
| 1 (SHA-256 `1ee105d87aa761ec37609c4a0af0056ca899d98b9e981731584f1bb3ff0a6ed2`, never committed) | First record |
| 2 | Separated the operator's statements from interpretation; limited the reading of "governance rules" and "success-measurement approach"; addressed §13.1 against MPD-05. No decision added, removed or changed |
| 3 | Appended §10 (decision D-37, 2026-12-18). Revision 2 and Parts A and B above are unchanged; the original statement that D-37 to D-40 remain open described the 2026-12-08 position and is superseded for D-37 only |
| 4 | Corrected the attribution inside §10 (2026-12-18, plan v1.1.56): the operator's decision text is separated from the session-recorded evidence and context. The decision itself is unchanged |
| 5 | Appended §11 (decision D-39, 2026-12-20, plan v1.1.57). Revision 4, §10 and everything above are unchanged. The statements in §10 that D-39 remains OPEN describe the 2026-12-18 position and are superseded for D-39 only; D-38 and D-40 remain OPEN |

## 10. Subsequent decision: D-37 (appended 2026-12-18; append-only)

The adopted Master Plan v0.5 (`docs/EAIOC_Master_Product_Architecture_Governance_Delivery_Plan_v0.5_PROPOSED.md`, SHA-256 as in §1) is not edited; for the decision below this record governs, as in §3.

| Item | Value |
|---|---|
| Decision | D-37 (Master Plan v0.5 §15.1): C-05 authorization classification |
| State | DECIDED by the operator, 2026-12-18 |
| Operator's decision (the only decision recorded) | **"AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED"**: the operator's classification of the `REM-P0.6.C-05` historical authorization procedure. |
| Recorded evidence and context (session-recorded, drawn from `docs/execution-plan.md` §18.14.9; not the operator's words and not decided by the operator) | The operator's 2026-12-04 instruction is recorded as authorization in substance and intent for the original C-05 work (plan v1.1.43). The Architect verdict of 2026-12-04 14:11 UTC (`BLOCKED for implementation`) then stood. The available record does not establish that the later 14:34 UTC pasted delivery instruction was a fresh canonical `Execute REM-P0.6.C-05` after that block. These facts are context for the classification, which neither adopts nor decides them as the operator's reasoning. |
| Source | The operator's reply "lets go ahead with your recommendations" in the ChatGPT conversation, relayed to the Claude Code session through the operator's execution prompt of 2026-12-18. No message ID or signature is available and none is invented. It is not a typed Claude Code command |
| Recorded in | `docs/execution-plan.md` v1.1.55 (§18.14.9, "D-37 decision record"), `docs/execution-plan-p0-steps.md` |

This decision does not adopt or authorize any recovery amendment (the V2 amendment stays PROPOSED); does not waive any historical exception or finding; does not accept, approve or reject `REM-P0.6.C-05` (HUMAN APPROVAL PENDING; no `Approve` or `Reject` exists); approves no capability gate, source gap, ADR or other unit; and authorizes no implementation, extension of the CLI or package, test, provider call, credential use or spend. D-38, D-39 and D-40 remain OPEN. The source is stated in the table above.

D-38 (recovery procedure), D-39 (technical findings and exceptions) and D-40 (acceptance or rejection) are OPEN. MPD-01, MPD-02, MPD-10 and MPD-13 remain the only other decisions this record approves.

## 11. Subsequent decision: D-39 (appended 2026-12-20; append-only)

The adopted Master Plan v0.5 (`docs/EAIOC_Master_Product_Architecture_Governance_Delivery_Plan_v0.5_PROPOSED.md`, SHA-256 as in §1) is not edited; for the decision below this record governs, as in §3 and §10. This section does not adopt the whole Master Plan.

| Item | Value |
|---|---|
| Decision | D-39 (Master Plan v0.5 §15.1): "C-05 technical findings and exceptions" |
| State | DECIDED by the operator, 2026-12-20, as a **bounded historical disposition** only |
| Operator's decision (the only decision recorded) | The operator approved the bounded D-39 disposition recorded below: the historical findings and exception record of `REM-P0.6.C-05`, with evidence-based per-item dispositions. |
| Scope limits (operator's) | It is not acceptance of remaining technical risks, not confirmation that every defect is fixed, not acceptance of the CLI or package, not a waiver, and not authorization to implement or extend C-05. Current-code verification remains necessary before D-40. |
| Source | The operator replied "yes I approve" in the ChatGPT conversation to the proposed bounded D-39 disposition. The reply was relayed to the Claude Code session through the operator's execution prompt of 2026-12-20, and the recording is made by that session. No message ID, signature, timestamp precision or typed Claude Code command is available and none is invented; no canonical approval phrase exists for D-39. |
| Evidence basis (session-recorded; not the operator's words and not decided by the operator) | The readiness register `C05_Human_Acceptance_Readiness_and_Findings_Disposition.md` (outside the repository: `D:\GenAI\Practice\Tok_Agent_evidence_backup\REM-P0.6.C-05-INDEPENDENT-AUDIT\`, sections 3 and 12, SHA-256 `28ad6575928c4ddef24ffe2699729097a032c66622962a0331116da5bc2c6967`) and the AI analysis `C05_Post_Commit_Governance_Recovery_Analysis.md` (same folder, SHA-256 `fe65c5306e6eeafd4a1e905c608612836d4366cfc2dc601a4a9c0a4b1c291e28`). Both are AI-session documents, not independent external assurance. E-12 is not in the register (which lists E-01 to E-11); it appears only in the analysis (line 201) as a later candidate, so its recorded status rests on the operator-approved wording and the analysis, not on the register. A non-authoritative decision packet prepared on 2026-12-20 stayed outside the repository and is not a source of this record. |
| Recorded in | `docs/execution-plan.md` v1.1.57 (§18.14.9, "D-39 decision record"), `docs/execution-plan-p0-steps.md` |

### 11.1 Approved exception dispositions (E-01 to E-12)

These are exception IDs, not finding counts. No row waives, corrects, closes or accepts anything. Acknowledging a historical event records it only and does not make the unit compliant.

| ID | Recorded disposition |
|---|---|
| E-01 | INSUFFICIENT EVIDENCE; BREACH NOT ESTABLISHED. The governing boundary-review requirement is present, but the available record does not establish that no review occurred. No confirmed breach is stated. |
| E-02 | Retained as supporting evidence for the D-37 procedural history; D-37 is neither duplicated nor re-decided. The recorded Architect `BLOCKED` event is kept distinct from any inference about a required reassessment. D-39 does not cure or waive the issue. |
| E-03 | Linked to D-37; no separate re-decision. D-37 decided "AUTHORIZATION PRESENT BUT A BLOCKING PREREQUISITE REMAINED"; E-03 is part of that factual history. D-37 is not reopened or overridden and is not claimed to have cured the prerequisite. |
| E-04 | Recorded as an instruction-compliance concern, not a proven plan-rule breach. The cited requirement is an operator instruction; the evidence does not establish a plan-defined deadline. |
| E-05 | The historical three-commit deviation (`bb9832c`, `b2809d5`, `a573c54`) is acknowledged as operator-directed. The one-commit requirement (H7) is preserved. Acknowledgement records the historical event only; it is not a waiver or a precedent and does not make the unit compliant. |
| E-06 | The historical event of status and contract documents (including the execution plan and runbook) inside unit commits (`b2809d5`, `a573c54`) is acknowledged, with the source record's qualification: the plan records it as a departure from common-governance item 5 on the operator's instruction of 2026-12-05. No waiver is implied and the rule is not restated more strongly than that record. |
| E-07 | Recorded as a commit-message accuracy and traceability note, **not** a confirmed exception. The omission is visible in Git (the `bb9832c` message shows only the Architect's `APPROVED WITH CONDITIONS` pre-flight); no explicit governing requirement for this specific omission was found. It is not called a proven rule breach. |
| E-08 | The F-01 code correction is recorded in commit `b2809d5`, with AI-only verification and no human acceptance. Code changed: yes. AI review and recheck evidence: reported. Human acceptance: not recorded. It is not labelled "fixed" or closed. |
| E-09 | Acknowledged as a historical verification-order exception. As recorded in the plan (v1.1.45), the main-session AI verification report first appears at 15:16:58 UTC, after the `bb9832c` commit. Historical; cannot be cured retroactively. Linked to finding P1-1. |
| E-10 | Retained as a governance-evidence gap and historical exception, with a search-scope qualification. The C-05 review/verification requirement calls for a `GOVERNANCE RECORD` annex. Its absence is established from the three commit messages; the broader absence claim is limited to the evidence locations actually searched, and no exhaustive search is claimed. Linked to finding P2-7. |
| E-11 | KEPT UNCONFIRMED. The original Reviewer reports 2, 4 and 5 that underpin it were not located during the D-39 packet preparation. Not acknowledged as a breach or exception without those reports and the severity or required-finding evidence. Linked to finding P3-9. |
| E-12 | KEPT AS CANDIDATE ONLY; not a confirmed exception, not waived, not closed. The three C-05 commit messages omit `Governance-Level` and `Governance-Classes` and do not use the `Governance-Agents` form. `eaioc-agent-orchestration` §9 contains a trailer convention, but the available evidence does not establish that it was mandatory for C-05 under the applicable plan hierarchy, or that the omission carries an acceptance consequence. The requirement and provenance gap stays open. |

### 11.2 Technical findings preserved (P0 0, P1 2, P2 7, P3 9: 18 findings)

These are technical finding counts, not exception counts. Descriptions are the readiness register's (section 3); its disposition column is an AI recommendation, not an operator decision. Nothing is removed, downgraded, marked fixed, waived, closed or blanket-accepted. "Unverified" means the register or this record did not re-check current code; the register's baseline is `a573c54`.

| ID | Severity | Description (register §3) | State recorded by this decision |
|---|---|---|---|
| P1-1 | P1 | AI verification report after the `bb9832c` commit | Historical verification-order finding; linked to E-09 |
| P1-2 | P1 | Implementation began with a blocking prerequisite unresolved | Historical; linked to D-37 and E-01 to E-03. D-37 classified the authorization procedure; it did not waive or close P1-2 |
| P2-1 | P2 | Provider request ID not surfaced | **UNVERIFIED at the current relevant HEAD** (not described as present or fixed); `86447b5` changed `AnthropicMessagesExecutionPort` after the baseline |
| P2-2 | P2 | Unmeasured tokens logged as zero | **UNVERIFIED at the current relevant HEAD**; `86447b5` changed `MemberResolver` and `LedgerMember` after the baseline |
| P2-3 | P2 | Unbounded input and configuration reads | Register's recorded state preserved; unverified at current HEAD |
| P2-4 | P2 | Committed governance record is behind; the uncommitted v1.1.44 classification would be wrong if verdict B holds | Only partly superseded by later documentation records; not claimed closed |
| P2-5 | P2 | Local-tokenizer truncation withholds a `STOP` response | Register's recorded state preserved; unverified at current HEAD |
| P2-6 | P2 | Verification evidence incomplete | Register's recorded state preserved; unverified at current HEAD |
| P2-7 | P2 | No `GOVERNANCE RECORD` annex | Linked to E-10 |
| P3-1 | P3 | Lone surrogate gives exit 5 without report body | Register's recorded state preserved; unverified at current HEAD |
| P3-2 | P3 | Malformed provider UTF-8 silently replaced | Register's recorded state preserved; unverified at current HEAD |
| P3-3 | P3 | Required default-max-tokens variable has no effect | **UNVERIFIED at the current relevant HEAD**; `86447b5` changed `AnthropicMessagesExecutionPort` after the baseline |
| P3-4 | P3 | Operator values can forge `key=value` log fields | Register's recorded state preserved; unverified at current HEAD |
| P3-5 | P3 | `schemaVersion` not checked | Register's recorded state preserved; unverified at current HEAD |
| P3-6 | P3 | Trailing spaces in property values kept | Register's recorded state preserved; unverified at current HEAD |
| P3-7 | P3 | `result_received=false` for an unparseable 200 reply | Register's recorded state preserved; unverified at current HEAD |
| P3-8 | P3 | Runbook and report wording slips | Register's recorded state preserved; unverified at current HEAD |
| P3-9 | P3 | Possible third F-02 review pass beyond the two-round limit | Linked to E-11; unconfirmed |

### 11.3 What this decision does not do

This decision does not accept any residual technical risk; waive any exception or finding; mark any finding or exception fixed or closed; accept, approve or reject `REM-P0.6.C-05` (HUMAN APPROVAL PENDING; no `Approve` or `Reject` exists); decide D-38 (recovery procedure) or D-40 (acceptance or rejection); change the D-37 decision or its record in §10; adopt, amend, activate or authorize the V2 recovery amendment (PROPOSED, NOT APPROVED); approve any capability gate, source gap, ADR, milestone or other unit; or authorize any implementation, extension, refactor, packaging, test, build, demonstration, provider call, credential use or spend.

D-38 (recovery procedure) and D-40 (acceptance or rejection) are OPEN. MPD-01, MPD-02, MPD-10 and MPD-13 remain the only other decisions this record approves apart from D-37 (§10) and the bounded D-39 disposition above. Open and unchanged: E-11's missing Reviewer reports, E-12's mandatory-rule gap, and current-code verification for P2-1, P2-2 and P3-3.

## 12. Subsequent procedural disposition: EAF-026 (appended 2026-12-21; append-only)

The adopted Master Plan v0.5 (`docs/EAIOC_Master_Product_Architecture_Governance_Delivery_Plan_v0.5_PROPOSED.md`, SHA-256 as in §1) is not edited; for the disposition below this record governs, as in §3, §10 and §11. This section does not adopt the whole Master Plan. It is a bounded procedural disposition, not a product-wide threshold rule, and it is not a resolution of EAF-026.

| Item | Value |
|---|---|
| Subject | The three procedural questions of the EAF-026 Human Decision Request (rev1 draft, SHA-256 `4b9fdd0767ab2498e766cee81358c2adff2a3e86da5a61b429b16b8ef1fd4637`, kept outside the repository and not a source of this record) |
| State | Operator-authorized procedural disposition, 2026-12-21 (Asia/Kolkata). No time of day is recorded |
| Source | The operator's statements in the main Claude Code conversation on 2026-12-21, relayed verbatim in the operator's execution instruction used for this record. No message ID or signature is available and none is invented. It is not a typed canonical command |

### 12.1 A. Human authority declaration

The source wording of the operator's two statements, as relayed:

1. "Yes I'm the one who decides it final authorization and authority."
2. "Also, I wanted go ahead with the recommendations that you have given for these questions."

Operator-authorized disposition: the human operator issuing this instruction expressly identifies themself as the final decision authority for EAIOC-wide governance and threshold decisions, including EAF-026. No legal name, job title, committee, board or delegate is recorded or invented.

### 12.2 B. Q1: Rule 3 applicability (Option C)

Operator-authorized disposition: it is not determinable from the currently established adopted text whether Master Plan §1.3 Rule 3 applies to a conflict between provisions within the same execution-plan document. Applicability remains unresolved. No conclusion is made that Rule 3 either applies or does not apply.

### 12.3 C. Q2: Decision vehicle (Option D)

Operator-authorized disposition: formal vehicle selection is deferred. Master Plan D-06 is the preferred candidate for future product-wide governance, conditional on expressly confirming whether its scope covers P0-series matters such as `REM-P0.6.C-05`. D-06 is not selected, approved or activated by this disposition.

Scopes kept distinct:

- D-38 remains a possible C-05-specific recovery procedure, if required.
- D-40 remains the C-05 acceptance or rejection decision.
- This disposition does not give D-38 or D-40 product-wide threshold authority.

### 12.4 D. Q3: Authority and recordability

- Operator-authorized disposition: the final decision authority for this EAF-026 workstream is the human operator issuing the instruction, within the stated EAIOC-wide governance and threshold scope.
- This Approval Record is the selected durable record location for this bounded procedural disposition only.
- This does not establish a universal recording mechanism or approval phrase for any other EAIOC decision.
- Future substantive threshold decisions must be separately and explicitly authorized and recorded.

### 12.5 E. Explicit non-decisions and preserved statuses

- EAF-026 remains OPEN.
- D-06, D-38 and D-40 remain OPEN.
- `REM-P0.6.C-05` remains HUMAN APPROVAL PENDING.
- The V2 amendment remains PROPOSED / NOT APPROVED / NOT EFFECTIVE.
- D-37 remains DECIDED within its bounded classification (§10). D-39 remains DECIDED within its bounded historical disposition (§11). Neither is reopened or changed.
- No threshold rule or precedence is resolved. No definition of "material" is adopted.
- No finding is reclassified, closed, waived or accepted. No residual risk is accepted.
- No C-05 acceptance or rejection decision is made.
- No implementation, execution, test, provider call, credential use or spend is authorized.

### 12.6 F. Scope and limitations

This is a bounded procedural disposition. D-06's scope over P0-series matters remains to be explicitly confirmed. The underlying threshold ambiguity remains OPEN for a subsequent, separately authorized and recorded decision. The operator's wording above is relayed text, and the recording is made by the Claude Code session; the recording session's own descriptions are not the operator's words. `docs/execution-plan.md` and `docs/execution-plan-p0-steps.md` are not updated by this section and are not stated to record it. The revision history table in §9 is deliberately not edited, to keep this change append-only.