# EAIOC S4-33 Assurance Ledger

Documentation-only. Baseline: `main` = `origin/main` = `7f0e141` (S4-32 close), plan v1.1.57, register Section AF (107 rows). Per-ID data: `EAIOC-scenario-edge-case-review-events-S4-33.jsonl` (one line per ID with separate review events and correction events; generated at `b969778`, before the nine fix-forward commits in section 3). Queue: `EAIOC-scenario-edge-case-remediation-queue-ledger-S4-33.md`. Matrix: `EAIOC-requirement-traceability-matrix-S4-33.md`.

## 1. Universe

222 edge cases (`### EC-nnn:` headings; the format-template line `### EC-XXX: [Title]` is not an entry) and 273 scenarios (263 baseline + 10 supplemental SCN-TSC-001..010), 495 unique IDs, 0 duplicates. A splitter defect found in S4-33 (section-header lines such as `**44.4 ...**` at the tail of an entry were included in the preceding entry) did not change the ID set; it did inflate requirement-citation lists in the S4-32 matrix (fixed in the S4-33 matrix) and means the reviewers' entry texts and the data-file text fingerprints carry such a header tail for some entries.

## 2. Set reconciliation (exact, computed from the data file)

| Population | Count | Basis |
|---|---:|---|
| S4-31 first-pass full-entry read (366 new, 129 reused S4-28 reads revalidated) | 495 | every ID has exactly one S4-31 row |
| Of those: first-pass clean (CONSISTENT 255 + NO_DEFECT_FOUND 109) | 364 | S4-32 second pass: full independent re-read, 364 of 364 |
| First-pass exception rows (AMBIGUOUS 36, MISSING 29, SOURCE_CONFLICT 5, DUPLICATE 3) | 73 | S4-32 revalidation by an independent agent, entry opened: 73 of 73 |
| First-pass DEFECT_FIXABLE | 58 | no S4-32 re-read; 56 of the 58 carry a correction commit verified in S4-31 (51 S4-31 + 5 S4-28-only); EC-203 and SCN-SUPER-001 are uncorrected |
| 364 + 73 + 58 | 495 | the three sets are disjoint and exhaustive (verified by set intersection = 0) |
| S4-32 independent re-check of the 53 new exception rows (subset of the 364) | 53 | |
| IDs with exactly 1 / 2 / 3 recorded review events | 58 / 384 / 53 | S4-31 only; plus one S4-32 event; plus a second S4-32 event |
| IDs with any correction commit (S4-28, S4-31, S4-32, S4-33) | 164 | from the data file |

No ID lacks a valid review event. **What "reviewed" means:** 364 IDs had two independent full-entry reads; 73 had one first-pass read plus an exception-focused revalidation; 58 had one first-pass read only, their corrections being verified in S4-31. Full-entry independent verification of all 495 is **not** established.

## 3. Correction verification state

| Group | Commits | Independent verdict | Status |
|---|---:|---|---|
| S4-31 corrections | 64 commits (60 are in the per-ID data; `cd44e9b`, `56fa93d`, `0aff995`, `5157c0d` are non-entry or fix-forward commits recorded in the S4-31 ledger section 4); plus 5 entries corrected only in S4-28 | S4-31 review (61 first + focused re-check); S4-32 reconciled 58/64 exactly | verified in S4-31/S4-32 |
| S4-32 first 54 | 54 | 48 PASS, 6 PASS WITH RESIDUAL, 0 FAIL | verified |
| S4-32 late 9 (`b2a4f7c`, `e54f97d`, `0481cc3`, `dfe6876`, `4991c74`, `31c71b9`, `638f4f1`, `45f10d5`, `42167f5`) | 9 | S4-33: 8 PASS, 1 FAIL (`4991c74` EC-206 cited PS §51.10 for non-idempotent handling; PS §51.6 is the no-blind-replay rule) | EC-206 fixed forward `b7a8d3d`, which the S4-33 corrections review judged PASS |
| S4-33 corrections | 23 (22 queue entries + `b7a8d3d`) | 13 PASS, 10 PASS WITH RESIDUAL, 0 FAIL | residuals fixed forward in the next row |
| S4-33 fix-forward | 9 (`7a24a60` EC-213, `02ec708` SCN-CMP-032, `2098d0c` SCN-AGENT-002, `2a0758f` SCN-REQ-010, `c4dd9d2` SCN-CMP-050, `f9185d7` SCN-CMP-031, `fcce024` SCN-MEM-003, `5bfe712` SCN-CODE-003, `01a6d06` EC-022 index) | see section 7 | |

## 4. Exceptions after S4-33 (by exact ID, disposition)

* **S4-31 exception rows (73):** 66 revalidated as exceptions; 6 reclassified fixable and corrected (EC-012, EC-039, EC-213, SCN-CODE-006, SCN-SEC-001, SCN-CMP-057); EC-168 reclassified clean. The 66 remaining (the 6/1 reclassification outcomes and the 36/12/3/2 figures below come from the S4-32 ledger prose; the data file records only the second-pass and revalidation classes, not the reclassification results) are the 73 first-pass exception rows minus those seven (73 - 7 = 66); their IDs are listed in the S4-31 ledger section 3 and in the per-ID data file.
* **Second-pass exception rows (53):** 36 confirmed; 12 reclassified fixable (11 corrected: SCN-REQ-010, SCN-CODE-003, SCN-MODEL-005, SCN-MEM-003, SCN-CACHE-004, SCN-QUAL-005, SCN-COST-004, SCN-CMP-006, SCN-CMP-031, SCN-CMP-043, SCN-CMP-064; SCN-MODEL-003 NEEDS ARCHITECT, see queue Q23); 3 reclassified clean (EC-140, SCN-ADM-001, SCN-CMP-035); 2 overstated (EC-010 label only; SCN-REQ-008 fixable, corrected).
* **Source conflicts:** still five unresolved by decision (EC-135, SCN-CMP-005, SCN-CMP-045, SCN-REC-003, SCN-CMP-073 with EC-203); SCN-MODEL-003 versus PS §51.5 is a name conflict that precedence settles (the PS controls) but whose replacement behaviour is not decided. The conflicting behaviour of SCN-CMP-073 and EC-203 is unedited (SCN-CMP-073 received only the S4-31 anchor correction `68cf6f3`; EC-203's first-pass class is DEFECT_FIXABLE not SOURCE_CONFLICT, and it has no correction): PS §51.8 and the four derived sources forbid mid-execution policy change; the replacement behaviour is Architect-owned.
* **Duplicates:** EC-206, EC-207 (declared restatements of EC-161, EC-186) and SCN-CMP-079 (restates EC-080 at scenario granularity; not content-identical). Retained, not merged.
* Owners and next actions are in the S4-31 ledger section 3 and the S4-32 ledger section 2; no owner was changed.

## 5. Cross-references and anchors (recomputed, existence only)

Regex and splitter as in the reproduction notes below. Entry-to-entry references (distinct ordered pairs, excluding self): **525** (EC to EC 167, EC to SCN 2, SCN to EC 307, SCN to SCN 49), **0 dangling**; S4-31's 523 differs because corrections added references. Section anchors: **663 occurrences**, **536 distinct (entry, document, section)** triples for `architecture`, `interfaces`, `conventions` in the forms `architecture §N`, `interfaces.md §N`, `ARCH §N`, `INTF §N`, `CONV §N`; **0 point at a missing heading**. These are **existence checks**. S4-31's 538 / S4-32's inability to reproduce it is explained by the different regex; no regex-independent total is claimed. Semantic verification was performed inside the 364 second-pass reads, the 73 revalidations and the 53 re-checks; a separate semantic ledger of every reference was **not** produced.

Reproduction: split entries at `### EC-nnn:` / `###`-`####` `SCN-...` headings, ending an entry at the next `#`/`##` heading, the next entry heading or a bold line starting `**N.N `; references = distinct `EC-nnn` / `SCN-XXX-nnn` tokens in the entry text other than its own ID that exist; anchors = the regex above compared with the heading numbers extracted from `^#{2,5} N.N` and `^**N.N` lines of the three documents.

## 6. Requirement traceability and dashboard

Requirements: 118 of 118 defined once in the Spec; 102 directly cited, 16 uncited and dispositioned (COMPLETE 9, PARTIAL 5, NOT_APPLICABLE 2 over all 118 rows). An independent review of the S4-32 matrix produced the regenerated S4-33 matrix; direct-citation is existence evidence (44-row semantic sample: about 37 with at least one exercising entry).

Product files (27): 2 FULL (quality-gates, provider-matrix); 2 FULL WITH OPEN FINDINGS (edge-cases 222/222, scenario-matrix 273/273 entries; front/back matter not separately read); 3 prior-run (agent-optimization, inference-optimization, eval); 8 PARTIAL (SCALING, architecture, cache-strategy, conventions, interfaces, observability, optimization-catalog, security); 8 IDENTIFIER_ONLY (ADR 0000 to 0007); 4 NOT_REVIEWED (Engineering Spec, Problem Statement, implementation-plan, requirements-traceability). 2 + 2 + 3 + 8 + 8 + 4 = 27. S4-33 reviewed no further product file. Tracked files when written: 343 (344 once this ledger was committed); Markdown/text 106 (107 with this ledger) = 27 product + 12 governance (13 with this ledger) + 11 agent/repository + 20 design notes + 9 plans/readiness + 22 prompts + 3 evidence + 2 scratch/strategy; 237 non-Markdown. Package E: SCOPE UNDEFINED, not scored.

## 7. Independent review of this run

Reviewers: corrections (23 commits), requirement matrix (118 rows), nine late S4-32 commits. Fix-forward commits of section 3 were submitted to a further independent reviewer; its verdict is recorded in the S4-33 report entry. The text of this ledger, the data file, the S4-33 matrix, register Section AG and the report entry were authored after those reviews.

## 8. Residual

Queue Q23 to Q29 (queue ledger section 2); 58 first-pass fixable entries never re-read; 66 + 37 exception entries need Architect or Product Owner answers (rows 105 to 107, AQ-CACHE-01 to -05, N-5, D10 items); semantic reference ledger; 4 not-reviewed, 8 identifier-only, 8 partial product files.
