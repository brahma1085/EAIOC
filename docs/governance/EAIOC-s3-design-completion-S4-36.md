# EAIOC S3 Design Completion and Readiness Decision — S4-36

Status: **PROPOSED — NOT APPROVED.** Builds on `EAIOC-first-slice-design-pack-S4-35.md` (corrected in S4-36), `EAIOC-s3-as-built-and-backlog-S4-36.md` (as-built behaviour, 16-item backlog S3-B-01..S3-B-16), `EAIOC-s3-source-map-architect-records-S4-36.md` (source map, S3-A1..A8, dispositions, traceability) and `EAIOC-s3-product-owner-briefs-S4-36.md` (P1, S3-P2). Evidence labels as in those files; nothing was run.

## 1. S3 scope (DERIVED from code, SOURCE-STATED where cited in the source map)

**Behaviour.** Within one request's user-input text only, after the Sanitizer and inside `PromptAssembler.assemble()`, remove blocks that are exact duplicates of an earlier block (a block is a run of non-blank lines; a fenced ``` or ~~~ region is one block; comparison is case-sensitive, keeps indentation and line breaks, ignores only trailing whitespace and line-ending style, no Unicode normalization; minimum 40 collapsed content characters; first occurrence retained). System and developer text is never changed and seeds the comparison set. Decision order: counter-identity check, no duplicates, structural gate (10 reason codes), recount must be lower than the sanitizer's count, apply; any `RuntimeException` fails open to the original (an `Error` is not caught). Default off.
**Non-goals (bounded exclusions):** near-duplicates (EC-016), version-aware dedup (EC-017), `ContextItem[]`/INTF-007 canonical T1.10, cross-request or cross-tenant comparison, cache, semantic equivalence, verified savings, batch/asynchronous operation (§13.5: nothing makes it mandatory; TECH-004 and §47.5 say synchronous), any claimed integration mode beyond the in-process composition root (§5.2-§5.3), CLI enablement.

## 2. Failure behaviour (fail-open table)

| Condition | Result | Basis |
|---|---|---|
| setting off | no stage, input unchanged | DERIVED |
| counter identity mismatch | REJECTED_COUNTER_MISMATCH, original kept | DERIVED |
| no duplicates (or whole input equals protected text) | NO_DUPLICATES, original kept | DERIVED |
| structural gate rejects | REJECTED_STRUCTURE, original kept | DERIVED |
| no token saving | REJECTED_NO_SAVING, original kept | DERIVED |
| any `RuntimeException` | FAILED_OPEN, original kept, WARN | DERIVED; root rule 2 |
| missing `tenant_id` or admission failure | rejected before the stage (security precedence: the stage never runs on an unadmitted request) | DERIVED |
| budget gate blocks after assembly | the decision may already have been published (known low-medium risk) | DERIVED |

## 3. Identified defects and risks that the design must carry (from the as-built analysis)

MEDIUM: the decision object carries request text (S3-A6); the ledger and pre-assembly budget gate see un-deduplicated counts, so the saving is invisible to accounting (S3-A8). LOW-MEDIUM: a user block equal to a VOLATILE system/developer instruction is removed and the retained copy follows the user input; the decision is published before the post-assembly gate. LOW/INFO: no input-size cap; no Unicode normalization; thread-safety of the tokenizer not verified; the experiment document still uses older log field names; the stage does not read `bypass_optimization` (S3-A7).

## 4. Acceptance criteria (corrected; PROPOSED test specifications, NOT RUN)

1 Setting off: prompt byte-identical. 2 On, repeated exact user blocks of at least 40 collapsed characters: first occurrence retained, later ones removed, protected text byte-identical, APPLIED, saving from the same tokenizer. 3 No duplicates: NO_DUPLICATES. 4 Gate violation: REJECTED_STRUCTURE, original sent. 5 No saving: REJECTED_NO_SAVING. 6 Counter mismatch: REJECTED_COUNTER_MISMATCH. 7 Forced `RuntimeException`: FAILED_OPEN and the request still executes on the original. 8 Block equal to protected text: the protected copy is retained. 9 The `PROMPT_ASSEMBLED` log line and the decision's `toString` contain no request text; the decision object itself does (S3-A6). 10 Ledger entry stays `verified=false`; no verified saving. 11 Missing `tenant_id` rejected before the stage. 12 Offline and deterministic. Gaps the existing 63 tests do not cover (backlog S3-B items): Unicode, empty or blank input, very large input, concurrency, VOLATILE protected instruction, ledger values with dedup applied, pre-gate versus post-gate fit, two sink beans.

## 5. Readiness states (kept separate)

| State | Result |
|---|---|
| Concept-ready | **YES** (problem, value and bounded behaviour are clear; value is token reduction only) |
| Design-ready | **CONDITIONALLY**: behaviour and failure paths are specified from the code; the contract questions S3-A1 to S3-A4 (and proposed S3-A5 to S3-A8) and the Product Owner items P1 and S3-P2 are prepared, none answered |
| Implementation-ready | **NO**: S3-A1..A4 (and A6) and P1, S3-P2 are open; the content-in-record and bypass behaviours would otherwise be guessed |
| Implementation-authorized | **NO**: the stage is recorded as interim, non-canonical and unregistered (plan line 4847); extending or promoting it needs a registered `EXE-*`/`REM-*` unit and an explicit `Execute`; nothing here authorizes it |

**Conclusion: CONDITIONALLY DESIGN-READY — EXACT CONDITIONS LISTED:** (1) Architect answers S3-A1 to S3-A4, preferably with S3-A6 (decision-record content and vocabulary), S3-A7 (`bypass_optimization`, applicability) and S3-A5/A8; (2) Product Owner decisions P1 (trusted local/test harness only is the only form the sources support for caller-asserted identity) and S3-P2; (3) a registered unit. If P1 is declined, the next package is the trusted-identity decision set. A narrower slice that is safely design-ready today: assembler-level exact-block removal as a default-off, local-harness, token-count-only stage with no tenant, isolation, audit or savings claim, which requires no OI-001/OI-002 contract and no batch or integration-mode support (dispositions in the source-map file).

## 6. First demonstrable slice and sequence (PROPOSED)

Per the backlog file: evidence and hardening items first (S3-B items for the missing test classes, decision-record content rule, ledger visibility, `bypass_optimization`), then contract alignment after S3-A answers, then observability, then optional canonicalization onto `ContextItem[]` (blocked by SOURCE-GAP-EXECPLAN-45 and the unapproved EXE-P1.1.A). All remain unauthorized.
