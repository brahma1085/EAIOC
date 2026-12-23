# EAIOC S4-33 Remediation Queue Ledger

Source of the queue: the S4-32 assurance ledger section 3 and the S4-32 second-check verdicts in its section 2 (the reviewers' own scratch reports are not persisted in the repository, so no text beyond those ledger statements is claimed to be recovered). The S4-32 figure "about 35" is **not reproducible**; the persisted ledger yields 31 distinct queue findings, listed below. Dispositions: APPLIED, ALREADY FIXED, NEEDS ARCHITECT, DEFERRED (no source-stated replacement). No Product Owner or Architect decision was made.

## 1. Applied in S4-33 (22 queue entries + 1 fix-forward = 23 catalogue commits)

| Entry | Disposition | Commit | Note |
|---|---|---|---|
| EC-163 | APPLIED | `ef7ab5d` | queued S4-32 finding |
| EC-206 | APPLIED | `b7a8d3d` | fix-forward of an S4-32 mis-citation found by the independent review of `4991c74` |
| EC-213 | APPLIED | `581e7cd` | queued S4-32 finding |
| SCN-REQ-008 | APPLIED | `75d3c71` | queued S4-32 finding |
| SCN-REQ-010 | APPLIED | `76ad2c2` | queued S4-32 finding |
| SCN-AGENT-002 | APPLIED | `638c089` | queued S4-32 finding |
| SCN-AGENT-004 | APPLIED | `db95da3` | queued S4-32 finding |
| SCN-CODE-003 | APPLIED | `bc7e3d8` | queued S4-32 finding |
| SCN-CODE-006 | APPLIED | `fe53130` | queued S4-32 finding |
| SCN-MODEL-005 | APPLIED | `df7c6be` | queued S4-32 finding |
| SCN-MEM-003 | APPLIED | `9256942` | queued S4-32 finding |
| SCN-CACHE-004 | APPLIED | `152664e` | queued S4-32 finding |
| SCN-QUAL-005 | APPLIED | `32c15f2` | queued S4-32 finding |
| SCN-COST-002 | APPLIED | `abf0b86` | queued S4-32 finding |
| SCN-COST-004 | APPLIED | `1a7eb5e` | queued S4-32 finding |
| SCN-CMP-006 | APPLIED | `75348ac` | queued S4-32 finding |
| SCN-CMP-020 | APPLIED | `554b422` | queued S4-32 finding |
| SCN-CMP-031 | APPLIED | `6fd7200` | queued S4-32 finding |
| SCN-CMP-032 | APPLIED | `aa76a81` | queued S4-32 finding |
| SCN-CMP-043 | APPLIED | `2ce0af0` | queued S4-32 finding |
| SCN-CMP-048 | APPLIED | `dc9f47b` | queued S4-32 finding |
| SCN-CMP-050 | APPLIED | `5d2faf9` | queued S4-32 finding |
| SCN-CMP-064 | APPLIED | `83d148e` | queued S4-32 finding |

## 2. Not applied, with exact reason (9 findings)

| # | Finding | Disposition | Reason / owner |
|---|---|---|---|
| Q23 | EC-038 and SCN-MODEL-003: `SERVICE_UNAVAILABLE` (EC-038) versus PS §51.5 "return PARTIAL with status = PROVIDER_UNAVAILABLE" | NEEDS ARCHITECT | PS controls the name, but EC-038 returns a structured error at routing time and interfaces §42.10 / EC-037 treat initial routing differently from a mid-execution suspension; replacing the behaviour is a lifecycle-phase design choice. Row 106 family. |
| Q24 | SCN-WF-003 "BLOCKED to EXECUTING" after permission restoration | NEEDS ARCHITECT | No source defines unblocking; architecture §46.3 has SUSPENDED_* to RESUMING to EXECUTING; `SuspensionMarker` has no step id or permission cause (missing contract, row 107). |
| Q25 | SCN-AGENT-005 `SubAgentContextHandoff` (parent-to-child, interfaces §12.1) versus `SubAgentResultHandoff` (§12.2) and unregistered resolution events | NEEDS ARCHITECT | Direction and event contract are undefined in the sources. |
| Q26 | SCN-CODE-005 residual: "no STALE_RESULT_REJECTED event is defined" is an inference from the enum, and the Expected Decision still says SRP rejects | NEEDS ARCHITECT | StaleRejectionReason.cache_type has no repository-state value; whether to add one is a contract choice. |
| Q27 | SCN-COST-006 residual: SUSPENDED_BUDGET_EXCEEDED mapping for spend exhaustion | NEEDS ARCHITECT | architecture §46.3 defines the state as "context expansion request pending"; §47.2.1 maps spend exhaustion onto it (source-endorsed but ambiguous). |
| Q28 | "Workflow State/Version: RUNNING" at scenario-matrix lines 1967, 1982, 3237, 3252, 4267, 4514, 5986, 12007 | DEFERRED | RUNNING is not an architecture §46.3 state, but no source states which state each scenario means; replacing it with EXECUTING would be an interpretation. |
| Q29 | "This document Process step N / Constraint N" and "CONV Constraint N (this document)" labels (40 occurrences at the S4-33 baseline) | DEFERRED | The referent of "this document" is undetermined (the matrix header versus the generation prompt); a mass relabel would assert a referent no source states. Constraints 5 and 10 were relabelled in S4-32 on reviewer evidence. |
| Q30 | EC-115 P-EC-001/006 supporting-citation precision | ALREADY FIXED | `22b8bc7` (S4-32) cites EC-060. |
| Q31 | EC-100 and SCN-CMP-004 residuals | ALREADY FIXED | `b2a4f7c`, `e54f97d` (S4-32). |

Count check: 22 applied + 9 in this table = 31 queue findings; the 23rd commit is the EC-206 fix-forward. Unique entries touched by the 31: 22 applied entries + EC-038, SCN-MODEL-003, SCN-WF-003, SCN-AGENT-005, SCN-CODE-005, SCN-COST-006 (6) + the multi-entry findings Q28/Q29/Q30/Q31 (counted as findings, not entries).
