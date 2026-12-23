# EAIOC S4-33 Closeout Ledger — S4-34

Bounded closeout of S4-33 by an independent read-only reviewer (HEAD `3314a5e`); no re-audit of the 495 entries.

| Item | Result | Status |
|---|---|---|
| S4-33 data file: 495 IDs; events 1/2/3 = 58/384/53; classes 255/109/58/36/29/5/3; 364/73/58 disjoint; 164 IDs with a correction; 366 new + 129 reused reads | recomputed, all exact | VERIFIED |
| 525 entry-to-entry references (167/2/307/49), 0 dangling | recomputed, exact | VERIFIED (existence only) |
| Register rows: 107 = 53/12/6/11/24/1; 53/107 = 49.53% | recomputed from rows | VERIFIED |
| 49 commit hashes in the S4-33 ledger, queue ledger and report | all exist, subjects name the entry, one file each; 42 commits since `7f0e141` | VERIFIED |
| S4-33 requirement matrix: 102 DIRECT rows recomputed with the corrected splitter; 16 uncited | 0 mismatches | VERIFIED |
| E1 ledger wording "58 fixable verified in S4-31" (2 uncorrected) | corrected (`183b583`) | CORRECTED AND VERIFIED (edit not re-reviewed) |
| E2 data file lacks reclassification outcomes (66/6/1, 36/12/3/2 come from S4-32 prose) | stated in ledger (`183b583`) | ASSURANCE LIMITATION |
| E3 "64" mixes commits and entries; data holds 60 of 64 hashes | corrected | CORRECTED |
| E4 "SCN-CMP-073 remains unedited" (it got `68cf6f3`; EC-203's class is DEFECT_FIXABLE) | corrected in the ledger; the S4-33 report item 6 keeps the old wording | CORRECTED (ledger); report item 6 SUPERSEDED by this row |
| E5 register row 107 said 52 further classifications (36+15+2 = 53) | corrected (`f199f16`) | CORRECTED |
| E6 inventory 343/106/12 stale by the ledger itself | corrected | CORRECTED |
| Residual (a) SCN-CMP-032 SEC-003 basis | source-determined; corrected `602e1ee` (conventions §13.2; OBJ-014; AC-014) | CORRECTED, not re-reviewed |
| Residual (b) SCN-REQ-010 definition-only anchors | true ambiguity (labelling choice no source decides) | OPEN - ARCHITECT (label rule) |
| Residual (c) SCN-CMP-031 branch coverage | source-determined (conventions §10.4); corrected `5ca7cbc` | CORRECTED, not re-reviewed |
| Residual (d) SCN-MEM-003 ES row; Idempotency line | ES §42.12 row corrected `b21d8c5`; tension between upsert and conflict detection: `MemoryEntry` has no version/token field | CORRECTED (ES row); OPEN - SOURCE CONTRACT (upsert vs conflict detection; memory scope -47/-48) |
| Residual (e) SCN-CODE-003 "on demand" wording; PS "§4" ambiguity | corrected `f5e7e56` ("Exposed Selectively"; "§4 (Product Scope) DA-004") | CORRECTED, not re-reviewed |
| Residual (f) EC-092 coverage-index row | corrected `797b387` | CORRECTED, not re-reviewed |
| 9 further coverage-index rows omit a scenario whose text cites the EC (EC-001, EC-011, EC-028, EC-057, EC-084, EC-098, EC-109, EC-141, EC-198) | not checked for substantive versus passing mention | OPEN - ASSURANCE LIMITATION |
| 58 first-pass-only entries | not re-read; none is relied on by the recommended slice except SCN-NOPT entries, which are reconciled | ASSURANCE LIMITATION |
| Five source conflicts, 36 ambiguous, 29 missing-contract, 3 duplicates | unchanged; owners as in the S4-31 ledger section 3 and S4-32 ledger section 2; the populations are nested as in S4-33 ledger section 2 (73 first-pass exceptions are disjoint from the 364 re-read entries, 53 second-pass exceptions are a subset of the 364) | OPEN - ARCHITECT / PRODUCT OWNER |
