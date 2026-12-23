# EAIOC S4-32 Independent Assurance and Exception-Resolution Ledger

Documentation-only. Baseline: `main` = `origin/main` = `9ff74c0` at preflight, plan v1.1.57, register 107 rows. Per-entry data: `EAIOC-scenario-edge-case-reconciliation-S4-32.jsonl` (495 rows: S4-31 class, S4-32 second-pass class and verbatim finding, fix text, correction commit, reviewed-text and live-text fingerprints, reviewer provenance). Requirement matrix: `EAIOC-requirement-traceability-matrix-S4-32.md`.

## 1. Result summary (computed from the data file)

| Measure | Numerator / denominator |
|---|---|
| Live entries (EC 222 + SCN 273), unique IDs, one primary row each | 495 / 495 |
| S4-31 first-pass classes reproduced from the ledger | CONSISTENT 255, NO_DEFECT_FOUND 109, DEFECT_FIXABLE 58, AMBIGUOUS 36, MISSING_SOURCE_CONTRACT 29, SOURCE_CONFLICT 5, DUPLICATE 3 = 495 |
| Clean-rated entries independently re-read in full (10 fresh read-only agents, non-overlapping batches c01-c10 of 37/37/37/37/37/37/37/37/37/31, ordered by ID) | 364 / 364 |
| Second-pass outcome of those 364 | NO_DEFECT_FOUND 201, CONSISTENT 56, DEFECT_FIXABLE 54, AMBIGUOUS 31, MISSING_SOURCE_CONTRACT 21, SOURCE_CONFLICT 1 (= 364; **107 of 364 (29.4%) were not clean**) |
| Second-pass fixable defects corrected, one commit each, then independently re-verified | 54 / 54 corrected; 48 CORRECT, 6 CORRECT-WITH-RESIDUAL, 0 WRONG |
| S4-31 exception entries (36 + 29 + 5 + 3 = 73) independently revalidated | 73 / 73: 66 held, 6 reclassified to DEFECT_FIXABLE, 1 to CLEAN, 0 stale |
| New S4-32 exception rows (53) independently re-checked | 53 / 53: 36 confirmed, 12 reclassified to DEFECT_FIXABLE, 3 to CLEAN, 2 overstated |
| Requirement IDs (OBJ 35, SEC 16, NFR 14, AC 53) | 118 / 118 defined; 101 cited directly; 17 previously uncited dispositioned: COMPLETE 10, PARTIAL 5, NOT_APPLICABLE 2 after independent check (12 agreed, 5 adjusted) |

Assurance reading: the first-pass clean rating was **not** reliable (29.4% of it failed a second independent read, against the roughly 5% the S4-31 sample suggested). The 364 now carry two independent reads; the 131 non-clean-first-pass entries carry the S4-31 review plus the S4-32 revalidation. Of the 63 catalogue correction commits made in S4-32 (54 + 2 fix-forward + 7) only the first 54 were independently re-verified; the 7 corrections made from the revalidation and the fix-forward commits (all listed in section 4) were **not** independently re-checked.

The two probable misses of the S4-31 42-entry sample are `SCN-PERM-007`, the reused `EC-182` (undefined approval revocation) and `EC-016` (weak anchor), already reclassified in S4-31; the complete second pass was run on the whole clean population instead of on those entries.

## 2. Non-clean entries from the second pass (107)

Class is the second-pass reviewer's; "Independent re-check" applies only to the 53 AMBIGUOUS / MISSING / CONFLICT rows; the 54 DEFECT_FIXABLE rows are in section 4.

| ID | Second-pass class | Owner | Independent re-check | Existing coverage |
|---|---|---|---|---|
| EC-003 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| EC-006 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| EC-007 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | SOURCE-GAP-EXECPLAN-41 |
| EC-010 | AMBIGUOUS | ARCHITECT | OVERSTATED (label only, no behavioural ambiguity) | NONE |
| EC-018 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | root SOURCE-GAP-EXECPLAN-41 |
| EC-021 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| EC-032 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | register row 74 |
| EC-034 | AMBIGUOUS | ARCHITECT | CONFIRMED | AQ-CACHE-05 |
| EC-051 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | SOURCE-GAP-EXECPLAN-39 |
| EC-069 | AMBIGUOUS | ARCHITECT | CONFIRMED | NONE |
| EC-105 | AMBIGUOUS | ARCHITECT | CONFIRMED | cache-strategy D3 (cache half); row 105 (pinning half) |
| EC-124 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| EC-140 | MISSING_SOURCE_CONTRACT | ARCHITECT | RECLASSIFIED to CLEAN (declared, row 101 resolved) | register row 101 |
| EC-158 | AMBIGUOUS | ARCHITECT | CONFIRMED | NONE |
| EC-169 | AMBIGUOUS | ARCHITECT | CONFIRMED | NONE |
| SCN-ADM-001 | AMBIGUOUS | ARCHITECT | RECLASSIFIED to CLEAN | NONE |
| SCN-ADM-003 | AMBIGUOUS | ARCHITECT | CONFIRMED | NONE |
| SCN-ADM-005 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| SCN-AGENT-002 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| SCN-AGENT-005 | AMBIGUOUS | ARCHITECT | CONFIRMED | NONE |
| SCN-BUD-002 | AMBIGUOUS | ARCHITECT | CONFIRMED | NONE |
| SCN-BUD-004 | AMBIGUOUS | ARCHITECT | CONFIRMED | NONE |
| SCN-CACHE-004 | AMBIGUOUS | ARCHITECT | RECLASSIFIED -> DEFECT_FIXABLE (anchor) | NONE |
| SCN-CMP-006 | AMBIGUOUS | ARCHITECT | RECLASSIFIED -> DEFECT_FIXABLE (wording) | NONE |
| SCN-CMP-016 | AMBIGUOUS | ARCHITECT | CONFIRMED | row 105 family |
| SCN-CMP-022 | AMBIGUOUS | ARCHITECT | CONFIRMED | NONE |
| SCN-CMP-031 | AMBIGUOUS | ARCHITECT | RECLASSIFIED -> DEFECT_FIXABLE (minor) | NONE |
| SCN-CMP-035 | AMBIGUOUS | ARCHITECT | RECLASSIFIED to CLEAN | NONE |
| SCN-CMP-038 | AMBIGUOUS | ARCHITECT | CONFIRMED | row 105 family |
| SCN-CMP-043 | AMBIGUOUS | ARCHITECT | RECLASSIFIED -> DEFECT_FIXABLE (anchor/precision) | NONE |
| SCN-CMP-044 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| SCN-CMP-047 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| SCN-CMP-059 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| SCN-CMP-060 | AMBIGUOUS | ARCHITECT | CONFIRMED | NONE |
| SCN-CMP-063 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| SCN-CMP-064 | AMBIGUOUS | ARCHITECT | RECLASSIFIED -> DEFECT_FIXABLE (anchor) | NONE |
| SCN-CMP-069 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| SCN-CMP-070 | AMBIGUOUS | ARCHITECT | CONFIRMED | row 105 family |
| SCN-CODE-003 | AMBIGUOUS | ARCHITECT | RECLASSIFIED -> DEFECT_FIXABLE (wording) | NONE |
| SCN-CODE-007 | AMBIGUOUS | ARCHITECT | CONFIRMED | NONE |
| SCN-COST-004 | AMBIGUOUS | ARCHITECT | RECLASSIFIED -> DEFECT_FIXABLE (minor) | NONE |
| SCN-LAT-003 | AMBIGUOUS | ARCHITECT | CONFIRMED | NONE |
| SCN-MEM-001 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| SCN-MEM-003 | AMBIGUOUS | ARCHITECT | RECLASSIFIED -> DEFECT_FIXABLE (anchors) | NONE |
| SCN-MODEL-003 | SOURCE_CONFLICT | ARCHITECT | RECLASSIFIED -> DEFECT_FIXABLE (name EC-038 SERVICE_UNAVAILABLE vs PS §51.5 PROVIDER_UNAVAILABLE; PS wins on name) + residual AMBIGUOUS lifecycle phase | NONE |
| SCN-MODEL-005 | AMBIGUOUS | ARCHITECT | RECLASSIFIED -> DEFECT_FIXABLE (low confidence) | NONE |
| SCN-OPT-004 | AMBIGUOUS | ARCHITECT | CONFIRMED | NONE |
| SCN-QUAL-005 | AMBIGUOUS | ARCHITECT | RECLASSIFIED -> DEFECT_FIXABLE (wording; same wording in EC-163) | NONE |
| SCN-REQ-004 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | SOURCE-GAP-EXECPLAN-41 |
| SCN-REQ-008 | AMBIGUOUS | ARCHITECT | OVERSTATED -> DEFECT_FIXABLE (trace) | NONE |
| SCN-REQ-010 | MISSING_SOURCE_CONTRACT | ARCHITECT | RECLASSIFIED -> DEFECT_FIXABLE (anchor) | NONE (fits row 107 class) |
| SCN-TOOL-002 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |
| SCN-WF-003 | MISSING_SOURCE_CONTRACT | ARCHITECT | CONFIRMED | NONE (fits row 107 class) |


## 3. S4-31 exception classifications revalidated (73)

Independent agent, live text and sources. 66 REVALIDATED, 7 RECLASSIFIED (EC-012, EC-039, EC-213, SCN-CODE-006, SCN-SEC-001, SCN-CMP-057 to DEFECT_FIXABLE; EC-168 to CLEAN), none wholly stale. Duplicates: EC-206 and EC-207 are true declared restatements of EC-161 and EC-186; SCN-CMP-079 restates EC-080 at scenario granularity and is not content-identical (retained, not merged).
Five SOURCE_CONFLICT entries confirmed real: EC-135 (RE risk-scaled depth vs interfaces §42.5 "all six checks must pass", arch §46.2.1, conventions §2.2); SCN-CMP-005 (SUSPENDED to SUPERSEDED vs arch §46.3 and §46.2.12; interfaces §42.12 applies a derived reading); SCN-REC-003 (RESUMING to FAILED vs interfaces §42.13 / §42.10 SUSPENDED_PROVIDER_UNAVAILABLE and EC-205); SCN-CMP-045 (org-level aggregate vs interfaces §21.3, §27.1, §27.2, conventions §13.2; observability.md §28 is downstream); SCN-CMP-073 with EC-203 (re-evaluate a decision under a changed policy vs PS §51.8 "Optimization policy changes take effect on the NEXT admitted request. Never mid-execution.", Spec §41.8, arch §46.2.9 NO_ACTION, interfaces §42.9, and EC-105 in the same file). By the documented order the PS side controls; the replacement behaviour (security-policy-only, or "pinned, applies to the next admitted request") is Architect-owned and is **not** decided here. All remain under register row 105/106 and are unresolved.

Revalidation-derived defects NOT yet applied (queued, all source-quoted by the reviewer): EC-213 ("Interruption Cause #6": PS §51.5 lists security event fifth; replace with "the security-event interruption cause (PS §51.5)" in Domain, EB1, Testing); SCN-CODE-006 (DA-025 is not a compile check); EC-202/206/207 are applied; SCN-CMP-032 ("PS §51 audit data must not create unauthorized exposure" not in PS §51); SCN-AGENT-004 and SCN-CMP-020 (Conventions §11.2 is schema minimization); EC-163 and SCN-QUAL-005 ("lower acceptance threshold" points the wrong way vs interfaces §43.9); SCN-MODEL-003 / EC-038 name (`SERVICE_UNAVAILABLE` vs PS §51.5 `PROVIDER_UNAVAILABLE`); SCN-REQ-008, SCN-REQ-010, SCN-CODE-003, SCN-MODEL-005, SCN-MEM-003, SCN-CACHE-004, SCN-COST-004, SCN-CMP-006, SCN-CMP-031, SCN-CMP-043, SCN-CMP-064; the systemic "CONV Constraint N (this document)" / "Process step N" labels that resolve only to `docs/prompts/generate-scenario-matrix.prompt.md` (scenario-matrix lines 1766, 1862, 4352, 4410, 10412, 11228, 11259 and the SCN-CMP-016/-022/-035/-038/-044/-047 and SCN-OPT-004 entries); SCN-COST-002 ("Spec §33.1", "ARCH §41.1" do not exist); "Workflow State: RUNNING" (8 lines; not an ARCH §46.3 state).

## 4. Second-pass fixable defects and their correction commits (54)

| ID | Correction commit (pushed) | Independent verdict |
|---|---|---|
| EC-001 | `6f84500` | CORRECT |
| EC-023 | `01f1566` | CORRECT |
| EC-060 | `8162cbc` | CORRECT |
| EC-084 | `a7092f3` | CORRECT |
| EC-100 | `4f7a982` | resid fixed forward (b2a4f7c) |
| EC-115 | `22b8bc7` | CORRECT |
| EC-127 | `35b38de` | CORRECT |
| EC-131 | `63c8fea` | CORRECT |
| EC-156 | `e2ecc85` | CORRECT |
| EC-163 | `c2cc3f6` | CORRECT |
| EC-170 | `63fc4ed` | CORRECT |
| EC-183 | `bd3b912` | CORRECT |
| EC-185 | `88a1eb7` | CORRECT |
| EC-188 | `f3bc4ca` | CORRECT |
| EC-191 | `7ebea7e` | CORRECT |
| EC-200 | `24e1913` | CORRECT |
| EC-201 | `df6a2ad` | CORRECT |
| EC-204 | `59afa96` | CORRECT |
| SCN-AGENT-009 | `9f2e3e3` | CORRECT |
| SCN-AUDIT-002 | `004e8c7` | CORRECT |
| SCN-AUDIT-004 | `b4fb8b6` | CORRECT |
| SCN-CACHE-001 | `5a50363` | CORRECT |
| SCN-CMP-003 | `abe1ca4` | CORRECT |
| SCN-CMP-004 | `fab7125` | resid fixed forward (e54f97d) |
| SCN-CMP-008 | `8ff9240` | CORRECT |
| SCN-CMP-014 | `4c629be` | CORRECT |
| SCN-CMP-037 | `d6df287` | CORRECT |
| SCN-CMP-048 | `72a073b` | residual: EC-022 link tangential; RE not in Architecture line |
| SCN-CMP-050 | `0405838` | residual: Source Requirements and PS "§35 CE-003" still cite CE-003 |
| SCN-CMP-061 | `3aa8750` | CORRECT |
| SCN-CMP-067 | `1ba1668` | CORRECT |
| SCN-CMP-076 | `abe0ba1` | CORRECT |
| SCN-CODE-005 | `737df91` | residual: "no event defined" is an inference; Expected Decision still says SRP rejects |
| SCN-COST-006 | `a10ce82` | residual: "RUNNING" state name elsewhere (8 lines) not in ARCH §46.3 |
| SCN-CTX-004 | `dfe417a` | CORRECT |
| SCN-CTX-005 | `7d12ce3` | CORRECT |
| SCN-CTX-008 | `939a0df` | CORRECT |
| SCN-CTX-009 | `17912f7` | CORRECT |
| SCN-NOPT-001 | `af89caf` | CORRECT |
| SCN-OPT-005 | `c45a6bb` | CORRECT |
| SCN-OPT-009 | `abd6697` | CORRECT |
| SCN-PERM-004 | `cedb3ac` | CORRECT |
| SCN-POL-002 | `2400f22` | CORRECT |
| SCN-PROV-004 | `97f2850` | CORRECT |
| SCN-REC-004 | `830b825` | CORRECT |
| SCN-REQ-001 | `50f3c1f` | CORRECT |
| SCN-SUPER-003 | `80b946c` | CORRECT |
| SCN-TEN-002 | `6cd3b0d` | CORRECT |
| SCN-TOOL-001 | `8144efe` | CORRECT |
| SCN-TOOL-004 | `594807e` | CORRECT |
| SCN-TSC-009 | `10cb03d` | CORRECT |
| SCN-TSC-010 | `955d311` | CORRECT |
| SCN-WF-002 | `1a8bf26` | CORRECT |
| SCN-WF-004 | `873e20b` | CORRECT |

Fix-forward commits after the independent check: `b2a4f7c` (EC-100), `e54f97d` (SCN-CMP-004). Corrections from the revalidation (not independently re-checked): `0481cc3` EC-012, `dfe6876` EC-039, `4991c74` EC-206, `31c71b9` EC-207, `638f4f1` EC-202, `45f10d5` SCN-CMP-057, `42167f5` SCN-SEC-001. Documentary: `ee5d380` ledger section 2 counts, `be31bc6` register line 226.

## 5. S4-31 late fixes and report, independently verified

Fresh agent, git and live data. CONFIRMED: ledger section 3 (75 rows = 36+29+5+3 plus the two unapplied EC-203/SCN-SUPER-001), owners filled, all 64 S4-31 commit hashes exist and touch the named entry, register rows 105-107 evidence (PS §51.8, Spec §41.8, arch §46.2.9, interfaces §42.9), Section S recount (107 rows: 53/12/6/11/24/1; 53/107 = 49.53%; 53/106 = 50.00%). Defects found: (1) ledger section 2 correction-commit wording wrong (fixed `ee5d380`); (2) register line 226 summed to 104 (fixed `be31bc6`); (3) the S4-31 report addendum and commit `86bf6d0` say 11 reused AMBIGUOUS rows were added; the commit added **13** (EC-028, EC-031, EC-098, EC-141, EC-168, EC-202, EC-212, SCN-OPT-001, -006, -007, SCN-CMP-011, -072, -090) — recorded here, the S4-31 text is not rewritten; (4) the traceability view anchor count 538 (530-549) was **not reproducible** by the reviewer (433-528 by variant); zero broken anchors confirmed; (5) S4-28 citations 8e16c6e (EC-028) and cb841e3 (SCN-CMP-072) are thematic only.

58 versus 64 (exact): 51 fixable entries carry 52 S4-31 commits (EC-114 has two); 5 fixable entries carry S4-28 commits only (EC-073, EC-167, EC-208, SCN-SEC-006, SCN-CMP-092); 2 are uncorrected (EC-203, SCN-SUPER-001): 51 + 5 + 2 = 58. The 64 S4-31 catalogue commits are 52 on fixable entries, 8 on non-fixable rows (SCN-REQ-004, SCN-CMP-002, -003, -004, -005, -072, -073, -080), 1 non-entry (cd44e9b, §44.15 intro) and 3 fix-forward (56fa93d, 0aff995, 5157c0d): 52 + 8 + 1 + 3 = 64. No commit lacks a ledger row and no ledger row names a missing commit.

## 6. Cross-references and anchors

Structural results from S4-31 stand (523 stated entry-to-entry references with no dangling ID; every explicit architecture/interfaces/conventions section anchor resolves to a heading). **Semantic verification is partial, not exhaustive:** each of the 364 second-pass entries had its anchors and cross-referenced entries checked for meaning inside the full-entry read (the 54 + 7 anchor and cross-reference defects above are the findings); the 131 entries not re-read in the second pass rely on the S4-31 review plus the 73-entry revalidation; no separate per-reference ledger of all 523 references and all anchors was produced, so semantic coverage of references is **not** claimed as complete.

## 7. Product-document dashboard (27 files) and repository inventory

Rule: a file is FULL only if read end to end; entry-level review of all catalogue entries is recorded separately and the front and back matter of those two files was not separately reviewed.

| State | Count | Files |
|---|---:|---|
| FULL_CONTENT_REVIEW | 2 | quality-gates.md, provider-matrix.md (S4-30; provider facts not externally revalidated) |
| FULL_CONTENT_REVIEW_WITH_OPEN_FINDINGS (all entries; front/back matter not separately read) | 2 | edge-cases.md (222/222), scenario-matrix.md (273/273) |
| PRIOR_RUN_NAMED_SCOPE | 3 | agent-optimization.md, inference-optimization.md, eval.md |
| PARTIAL_CONTENT_REVIEW | 8 | SCALING.md, architecture.md, cache-strategy.md, conventions.md, interfaces.md, observability.md, optimization-catalog.md, security.md |
| IDENTIFIER_ONLY | 8 | docs/adr/0000-index.md, 0001 to 0007 |
| NOT_REVIEWED | 4 | Engineering Spec, Problem Statement, implementation-plan.md, requirements-traceability.md (the Spec and PS requirement tables were read for the matrix, not content-reviewed) |
| **Total** | **27** | 2 + 2 + 3 + 8 + 8 + 4 = 27 |

Fully reviewed (with or without open findings): 4 / 27 = 14.8%; with prior-run and partial: 15 / 27. Package E: no authoritative definition exists in the repository (searched in S4-31 and again by name); **SCOPE UNDEFINED — NOT SCORED**.

Tracked-file inventory at the S4-32 baseline plus this run: 338 tracked files before this ledger; 103 Markdown/text files = 27 product + 9 governance + 11 agent/repository instructions + 20 implementation design notes + 9 execution-plan/master-plan/readiness documents + 22 prompts + 3 evidence + 2 scratch/strategy = 103; 235 non-Markdown files (code, configuration, data). The S4-24 coverage ledger listed 97 Markdown/text files; the 6 additional ones are governance files added since (S4-28 to S4-32).

## 8. Register and Architect questions

No Architect question or register row was added or closed: the 107 new/confirmed exceptions fall in the class of row 107 (`CAT-MISSING-CONTRACTS`) and rows 105/106 for which the entries are mostly not enumerated; per the counting rule they are tracked here, not as separate rows. Row 107 evidence now carries the S4-32 count pointer. `AQ-CACHE-01` to `-05`, D10-xx, D11-01 and N-5 are untouched; entries touching them (EC-028, EC-031, EC-034, EC-098, EC-141, EC-202, EC-212, EC-217, SCN-OPT-001, -006, -007, SCN-CMP-072, -090, SCN-TSC-004) are confirmed AMBIGUOUS and owned by those questions.

## 9. Not done / residual (S4-33)

(a) Apply the queued revalidation/second-check fixes listed in section 3 and the six residuals in section 4, then a focused independent re-check. (b) The 131 entries not re-read in the second pass were independently re-checked only for the 73 exception rows; the 58 first-pass fixable entries were verified in S4-31 (61 corrections) but not re-read again in S4-32. (c) Exhaustive semantic reference ledger. (d) Product files: 4 NOT_REVIEWED, 8 IDENTIFIER_ONLY, 8 PARTIAL. (e) External provider facts, Architect and Product Owner decisions: untouched.
