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
