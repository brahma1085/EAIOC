# EAIOC Scenario and Edge-Case Traceability View — S4-31

**Status:** repository-owned companion view for continuation S4-31 (documentation-only). It is generated from the live catalogues and the S4-31 content-review ledger (`EAIOC-scenario-edge-case-content-review-ledger-S4-31.md`); it approves nothing and is not a register.

## 1. What this view measures, and what it does not

Generated at HEAD `cd44e9b` from `edge-cases.md`, `scenario-matrix.md` and the Engineering Specification. **Structural** measures count identifiers the entries themselves state (a requirement ID, an EC/SCN ID, a section anchor); they establish that a stated link exists, not that the entry satisfies the requirement. **Semantic** measures come from the full-entry review in the ledger (the reviewer checked, for each entry, that the cited anchors say what the entry claims) and are reported separately, per outcome class. Nothing in this view is a test-coverage or implementation-coverage claim, and a stated reference was never promoted to `DIRECT` from a keyword match: relationship state `DIRECT` below means only "the entry states the identifier".

Relationship states used: `DIRECT` = the source entry names the target ID or section; `INDIRECT` = flagged by a reviewer as a shared theme rather than the same mechanism; `CONFLICT` = reviewer-recorded `SOURCE_CONFLICT`; `MISSING` = reviewer-recorded `MISSING_SOURCE_CONTRACT`; `UNRESOLVED` = reviewer-recorded `AMBIGUOUS`. `DERIVED` and `NOT_APPLICABLE` were not assigned by this view (no relationship was derived by inference; the Cache State "N/A" template cells are not relationships).

## 2. Universe

| Catalogue | Entries | Unique IDs | Duplicates | Missing/empty |
|---|---|---|---|---|
| `edge-cases.md` | 222 | 222 | 0 | 0 |
| `scenario-matrix.md` | 273 | 273 | 0 | 0 |
| Total | 495 | 495 | 0 | 0 |

Review coverage (from the ledger): 495 of 495 entries have a full-entry review row (129 reused and revalidated from S4-28, 366 reviewed new in S4-31); 0 partial, 0 identifier-only, 0 not reviewed. This is full-entry review by the author-delegated batch readers plus the reused S4-28 reads; it is **not** a claim that all 495 were independently double-checked (see the S4-31 report for the independent-review sample).

## 3. Scenario ↔ edge-case references (structural)

| Measure | Count |
|---|---|
| Entry-to-entry references stated (unique pairs, EC/SCN IDs in an entry other than its own ID) | 523 |
| EC → EC | 165 |
| EC → SCN | 2 |
| SCN → EC | 307 |
| SCN → SCN | 49 |
| References to an ID that does not exist (dangling) | 0 |
| Edge cases linked to at least one scenario in either direction | 185 of 222 |
| Edge cases with no stated scenario link in either direction | 37 |
| Entries with no stated link to any other entry (no inbound, no outbound) | 87 |

Edge cases with no stated scenario link in either direction (structural, not a required-relationship gap: the catalogues do not state that every edge case needs a scenario; the existing statement of reconciliation is `scenario-matrix.md` §52 and the edge-case reconciliation table): EC-003, EC-009, EC-012, EC-014, EC-021, EC-025, EC-026, EC-029, EC-035, EC-040, EC-041, EC-046, EC-050, EC-064, EC-069, EC-070, EC-072, EC-074, EC-075, EC-135, EC-144, EC-145, EC-150, EC-153, EC-155, EC-162, EC-165, EC-169, EC-170, EC-175, EC-178, EC-186, EC-199, EC-201, EC-207, EC-209, EC-211.

Reviewer-flagged weak or incorrect links: `SCN-CODE-006`→`EC-010` and `SCN-REQ-011`→`EC-006` (INDIRECT: shared theme, not the same mechanism); `EC-164`→`EC-166` (wrong cross-reference, corrected in S4-31). No other link was found semantically wrong in the entries reviewed; the clean-entry link checks were not exhaustive in every batch (ledger section 1).

## 4. Requirement identifiers cited (structural)

Universe: the Engineering Specification's own requirement IDs (OBJ 35, SEC 16, NFR 14, AC 53 = 118). The H01–H20 hardening labels are not included in this count.

| Measure | Count |
|---|---|
| Requirement IDs in the Engineering Specification | 118 |
| Cited by at least one catalogue entry | 101 |
| Cited by no catalogue entry | 17 |
| Cited by edge cases only | 69 |
| Cited by scenarios only | 1 |
| Cited by both | 31 |
| IDs cited by an entry but absent from the Specification's ID set | 0 () |

Cited by no catalogue entry: AC-001, AC-004, AC-009, AC-010, AC-022, AC-025, AC-026, AC-029, AC-030, AC-033, AC-035, NFR-013, OBJ-002, OBJ-005, OBJ-012, OBJ-013, OBJ-035. This is a structural gap in the *stated* links only: the scenarios carry their requirement traceability largely as section references (`PS §51.x`, `INTF-nnn`) rather than as OBJ/SEC/NFR/AC identifiers, so the "cited by scenarios only/edge cases only" split above must not be read as scenario coverage of the requirement. `requirements-traceability.md` is the authoritative requirement-to-document trace and was not changed. Whether an uncited requirement needs a scenario or edge case is a product decision about required coverage; no source states a rule that every requirement ID must be cited by a catalogue entry.

Every OBJ/SEC/NFR/AC identifier cited by an entry exists in the Specification's ID set (no dangling requirement identifier).

## 5. Section anchors (mechanical)

Explicit `architecture`/`interfaces`/`conventions` (and `ARCH`/`INTF`/`CONV`) `§` anchors found in the 495 entries: 538 unique entry–anchor pairs; anchors whose section number is not a heading in the target document: 0. This checks existence only. The semantic check (does the section say what the entry claims) is in the ledger, and it led to 61 separate correction commits in S4-31 (73 lines changed in each of the two catalogues combined: 24 + 49 line pairs), most of them anchors that exist but are the wrong section, which this mechanical check cannot see.

## 6. Semantic review outcomes by catalogue (from the ledger)

| Outcome | Edge cases | Scenarios |
|---|---|---|
| CONSISTENT | 108 | 149 |
| NO_DEFECT_FOUND | 54 | 56 |
| DEFECT_FIXABLE | 23 | 35 |
| SOURCE_CONFLICT | 1 | 4 |
| MISSING_SOURCE_CONTRACT | 12 | 15 |
| AMBIGUOUS | 22 | 13 |
| DUPLICATE | 2 | 1 |

`CONFLICT` relationships (5): EC-135, SCN-REC-003, SCN-CMP-005, SCN-CMP-045, SCN-CMP-073. `MISSING` (27): EC-002, EC-005, EC-008, EC-009, EC-038, EC-081, EC-095, EC-096, EC-097, EC-120, EC-132, EC-220, SCN-REQ-007, SCN-AGENT-004, SCN-WF-001, SCN-QUAL-003, SCN-COST-002, SCN-CONC-002, SCN-CMP-018, SCN-CMP-020, SCN-CMP-021, SCN-CMP-028, SCN-CMP-032, SCN-CMP-058, SCN-CMP-065, SCN-CMP-082, SCN-CMP-088. `UNRESOLVED` (35): EC-011, EC-012, EC-028, EC-031, EC-039, EC-055, EC-056, EC-059, EC-062, EC-067, EC-088, EC-098, EC-117, EC-134, EC-141, EC-159, EC-168, EC-189, EC-202, EC-212, EC-213, EC-217, SCN-REQ-011, SCN-CODE-006, SCN-OPT-001, SCN-OPT-006, SCN-OPT-007, SCN-WAIT-001, SCN-SEC-001, SCN-CMP-011, SCN-CMP-036, SCN-CMP-057, SCN-CMP-072, SCN-CMP-090, SCN-TSC-004.

## 7. Scenario domains (generated)

| Domain code | Scenarios |
|---|---|
| ADM | 5 |
| AGENT | 9 |
| AUDIT | 4 |
| BUD | 5 |
| CACHE | 5 |
| CMP | 93 |
| CODE | 12 |
| CONC | 6 |
| COST | 9 |
| CTX | 10 |
| FILE | 5 |
| IDEM | 3 |
| LAT | 4 |
| MEM | 5 |
| MODEL | 5 |
| NOPT | 4 |
| OPT | 9 |
| PERM | 7 |
| POL | 4 |
| PROV | 4 |
| QUAL | 5 |
| REC | 4 |
| REQ | 11 |
| SEC | 9 |
| STATE | 5 |
| SUPER | 4 |
| TEN | 4 |
| TOOL | 7 |
| TSC | 10 |
| WAIT | 2 |
| WF | 4 |

## 8. Cache and provider subsets (separately labelled)

Cache-related (`YES`): 98 entries (44 EC, 54 SCN); `CONDITIONAL`: 19 (EC-012, EC-037, EC-038, EC-043, EC-062, EC-064, EC-076, EC-083, EC-095, EC-217, EC-220, SCN-BUD-003, SCN-BUD-004, SCN-BUD-005, SCN-CMP-015, SCN-CMP-023, SCN-CMP-025, SCN-CMP-049, SCN-CMP-056). The cache-specific traceability (12 dimensions) remains `cache-strategy.md` §30 and the S4-28 ledger; the provider capability traceability remains the S4-30 ledger section 4. Provider-related behaviour in these catalogues was not separately classified beyond the reviewers' `CONDITIONAL` notes.

## 9. Reproducing the counts

Entry boundaries: a line matching `^### EC-nnn:` (edge cases) or `^#{3,4} SCN-<CODE>-nnn` (scenarios) starts an entry; the next entry heading or a level-1/2 heading ends it. Identifier extraction: `\b(EC-\d{3}|SCN-[A-Z]+-\d{3})\b` over the entry text, excluding its own ID; requirement IDs: `\b(OBJ|SEC|NFR|AC)-\d{3}\b`; section anchors: `(architecture|interfaces|conventions|ARCH|INTF|CONV)(.md)? §N.N` checked against `^#{1,6} N.N` headings. The extraction scripts are not committed (documentation-only programme); the method above is sufficient to recompute every number.

