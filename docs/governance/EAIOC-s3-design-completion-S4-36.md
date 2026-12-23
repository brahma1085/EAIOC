# EAIOC S3 Design Completion and Readiness Decision — S4-36

Status: **PROPOSED — NOT APPROVED.** Builds on `EAIOC-first-slice-design-pack-S4-35.md` (corrected in S4-36), `EAIOC-s3-as-built-and-backlog-S4-36.md` (as-built behaviour, 16-item backlog S3-B-01..S3-B-16), `EAIOC-s3-source-map-architect-records-S4-36.md` (source map, S3-A1..A8, dispositions, traceability) and `EAIOC-s3-product-owner-briefs-S4-36.md` (P1, S3-P2). Evidence labels as in those files; nothing was run.

**S4-39 status update (2026-12-24):** the Product Owner approved P1 (with limitations) and S3-P2 (conditionally) on 2026-12-24; the canonical record is the section 'Product Owner decision record — S3 first slice: P1 and S3-P2' in `EAIOC-documentation-decision-packet-20261218.md`. Wording below that describes P1 or S3-P2 as pending, blank or awaiting the Product Owner records the proposal history and is superseded by that record; the approval limits there govern. Nothing else changes: Architect rulings are still awaiting a human, no unit is registered or authorized.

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

## 5. Readiness states (kept separate; revised after the S4-36 independent review)

| State | Result |
|---|---|
| Concept-ready | **YES, with a caveat**: the problem and bounded behaviour are clear; the benefit (TECH-004's 5-40 percent) is an unvalidated, uncited estimate, so value is unproven |
| Design-ready | **NO: design-complete from the code, decisions pending.** The behaviour and failure paths are specified, but six decisions (Architect S3-A1 to S3-A4, Product Owner P1 and S3-P2) are open, four more Architect questions are proposed (S3-A5 to S3-A8) and three design defects need an explicit answer (below). The S4-35 label "conditionally design-ready" was a relabel without any decision and is withdrawn |
| Implementation-ready | **NO**: the open decisions would otherwise be guessed |
| Implementation-authorized | **NO**: the stage is recorded as interim, non-canonical and unregistered (plan line 4847); extending or promoting it needs a registered `EXE-*`/`REM-*` unit and an explicit `Execute`; nothing here authorizes it. This is an authorization condition, separate from design readiness |

**Verdict: NOT DESIGN-READY — BLOCKERS LISTED.** Design blockers: (1) S3-A1 to S3-A4, preferably with S3-A5 (canonical home and pipeline position), S3-A6 (decision-record content and vocabulary, and the decision being published before the post-assembly gate can block the request, so a record can read APPLIED for a prompt never sent), S3-A7 (`bypass_optimization` and applicability) and S3-A8 (token-saving proxy versus net value; ledger visibility); (2) design defects needing a decision: the stage never reads `bypass_optimization` although EC-003 (severity HIGH) says bypass suppresses optional stages (it fails safe on security but is a conformance gap), a VOLATILE system or developer instruction equal to a user block is removed and the retained copy lands after the user input, and the decision-before-post-gate ordering; (3) Product Owner P1 and S3-P2. A narrower slice (assembler-level exact-block removal, default-off, local-harness, token-count-only, no tenant, isolation, audit or savings claim) would still depend on P1 and S3-P2 and so is **not** declared safely design-ready; if P1 is declined the next package is the trusted-identity decision set. No source supports caller-asserted identity; whether to accept it as a stated limit is the Product Owner's decision.

**Stage limits that must stay stated (not conformance claims).** Protection is keyed to system and developer role text only; the stage does not read `securityClassification` and no per-block marker exists, so a security-relevant rule inside user text is not recognised (first-copy retention reduces, not removes, the risk; backlog S3-B-14, blocked by SOURCE-GAP-EXECPLAN-44). The fail-open rule on `RuntimeException` is derived from root rule 2; `interfaces.md` TS-8 (line 2883) allows the fallback only when the context has passed every applicable TS-5 check, which S3-A3 leaves unresolved. A failure inside the FAILED_OPEN handler itself propagates and the central layer maps it to FAILED_CLOSED.

## 6. Sections added after review (pointers)

* **Observability (DERIVED):** `dedup_*` fields on the `PROMPT_ASSEMBLED` log line, a WARN on fail-open, an optional `DuplicateBlockDecisionSink` bean; nothing in `ExecutionOutcome`, `CliReport` or the ledger; no durable audit sink (SOURCE-GAP-EXECPLAN-01/-35/-49).
* **Idempotency and replay (DERIVED):** a replayed request id is rejected by admission before the stage runs; the stage is stateless and deterministic.
* **Configuration and rollout (DERIVED):** property `eaioc.optimization.duplicate-block-elimination.enabled`, default false, read in `ControlPlaneConfiguration`; enabled only through the composition root or tests; the CLI forces it false.
* **Operational boundary:** synchronous only (TECH-004 and §47.5 say SYNC; §13.5 mandates nothing).
* **Decision-to-design table:** S3-A1 where the stage lives; S3-A2 whether a structural gate suffices (opt-in only); S3-A3 whether TS-5 binds a text-only stage; S3-A4 scope exclusions (EC-016, EC-017; SCN-OPT-001 is not an S3 scenario); S3-A5 canonical home and order; S3-A6 record content and vocabulary; S3-A7 bypass and applicability; S3-A8 saving versus net value; P1 identity limit; S3-P2 interim token-count-only acceptance. Per-question alternatives and acceptance evidence: `EAIOC-s3-source-map-architect-records-S4-36.md`. Traceability rows: same file, Part D. Backlog: `EAIOC-s3-as-built-and-backlog-S4-36.md` (its review corrections are listed there).
* **Additional acceptance criteria (PROPOSED):** 13 with `bypass_optimization` set the stage does not run, or the non-conformance is recorded as a Product Owner-accepted limit; 14 a VOLATILE protected instruction equal to a user block is retained in its own region and the ordering is documented; 15 a decision published for a request later blocked by the post-assembly gate is marked so or not published.
