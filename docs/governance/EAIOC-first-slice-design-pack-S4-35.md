# EAIOC First Vertical-Slice Design Pack — S4-35 (leading candidate S3, conditional)

**Status: PROPOSED — NOT APPROVED. DESIGN-READY: NO (Outcome B, conditionally design-ready: six decisions remain (S3-A1 to S3-A4, P1, S3-P2)).** IMPLEMENTATION-AUTHORIZED: NO. This pack describes the slice and the decisions it needs; it changes no normative document. Labels: SOURCE-STATED, DERIVED (from class Javadoc and tests as reported by read-only analysts; nothing was run), PROPOSED (not approved). Sources: `EAIOC-first-slice-candidate-comparison-S4-35.md` (Appendix C), `optimization-catalog.md` TECH-004 (lines 211-232), `architecture.md` §11.7 (line 889), §23 (line 1948), `interfaces.md` INTF-007 (line 3553), §27.3, plan line 4847.

## 1. Slice statement (DERIVED)

**User problem and outcome.** An application sends a prompt in which the same exact block of user text is repeated. With the explicit opt-in setting `eaioc.optimization.duplicate-block-elimination.enabled` (default false; enabled only through the Spring composition root or tests: the CLI forces it to false, `EaiocCli.java` 326-331) the control plane removes the repeated exact blocks before the provider call, only if the result passes a structural quality gate and a saving is counted in the same tokenizer as before and after; otherwise it sends the original unchanged, and in every case it records an honest decision status without request content. **It does not claim a verified cost saving, semantic equivalence, or tenant isolation.**

**In scope (as built, DERIVED):** exact-duplicate blocks inside the user-input text only; protected text (system and developer instructions) never modified and used as the comparison reference; stage statuses APPLIED, NO_DUPLICATES, REJECTED_STRUCTURE, REJECTED_NO_SAVING, REJECTED_COUNTER_MISMATCH, FAILED_OPEN; the decision record (`DuplicateBlockDecision`, via `DuplicateBlockDecisionSink`) carries counts and status **and also the request text (`originalText`, `appliedText`)**; only its `toString` and the `PROMPT_ASSEMBLED` log line are content-free (corrected in S4-36; see `EAIOC-s3-as-built-and-backlog-S4-36.md`).

**Out of scope:** near-duplicates (EC-016), version-aware deduplication (EC-017), `ContextItem[]` and canonical T1.10, cross-request or cross-tenant comparison, cache, any semantic-equivalence check, any cost-saving claim, any default-on behaviour, net-savings accounting, durable audit, identity or authentication.

## 2. Component responsibilities (DERIVED from the as-built interim stage)

| Component | Responsibility | State |
|---|---|---|
| `ControlPlaneConfiguration` | reads the opt-in property (default false) | exists |
| `PromptAssembler.decide()` | checks counter identity first, then runs the eliminator, the structural gate and the saving check (order corrected S4-36); chooses original on any rejection or failure (fail-open) | exists |
| `DuplicateBlockEliminator` | removes exact duplicate blocks from user-input text only | exists, user-text-only |
| `DuplicateBlockQualityGate` | structural check (protected text intact, structure preserved); explicitly not a semantic-equivalence claim | exists |
| Sanitizer token counter | one tokenizer for before and after counts | exists |
| `DuplicateBlockDecision` / sink | records status, counts **and request text** (`originalText`, `appliedText`); only `toString` and the log line are content-free (corrected S4-36) | exists |
| `CentralExecutionLayer` and ledger | admission, budget gate, provider call, honest `verified=false` entry | exists (approved units) |

PROPOSED, not approved, and not needed unless the Architect decides so: re-shaping the stage onto `ContextItem[]` and INTF-007 (T1.10), which depends on SOURCE-GAP-EXECPLAN-45 and the unapproved EXE-P1.1.A.

## 3. Flow and failure behaviour (DERIVED)

1. Admission and budget gate as for every request (caller-asserted tenant and organization; no cost cap or input limit declared, so Requests A and B are not triggered). 2. If the setting is off: no stage runs. 3. If on: eliminate; if no duplicates, status NO_DUPLICATES and the original proceeds; gate; if the gate rejects, REJECTED_STRUCTURE and the original proceeds; count; if no saving, REJECTED_NO_SAVING; if the counter identity differs, REJECTED_COUNTER_MISMATCH; any exception gives FAILED_OPEN and the original proceeds (root rule 2: fail-open on optimization). 4. The request is never rejected because the optimization failed.

## 4. Security and tenancy (SOURCE-STATED constraints, DERIVED conformance)

Security-classified content is never removed (root rule 6; TECH-004 Security row). Identity and tenant remain caller-asserted strings; the slice must say so and must not claim isolation, authentication or authorization (`EaiocCli` 27-29; `CLI.md` 13-14). TS-5 per-item `(tenant_id, organization_id)` verification (`interfaces.md` §27.3) is not exercised because the stage has no items and no cross-request state; whether TS-5 binds an interim user-text-only stage is Architect decision S3-A3. Known limit: intentional repetition (counting, emphasis, legal wording) cannot be distinguished; mitigated only by default-off opt-in.

## 5. Acceptance criteria (PROPOSED test specifications; NOT RUN)

1. Setting off (default): output prompt byte-identical to input; no decision record claiming a change. 2. Setting on, prompt with repeated exact user blocks: duplicates removed, protected text byte-identical, status APPLIED, saving reported in the same tokenizer before and after. 3. Setting on, no duplicates: NO_DUPLICATES, prompt unchanged. 4. A removal that would violate the structural gate: REJECTED_STRUCTURE and the original is sent. 5. A removal with no token saving: REJECTED_NO_SAVING. 6. A counter mismatch: REJECTED_COUNTER_MISMATCH. 7. A forced stage failure: FAILED_OPEN, request still admitted and executed on the original. 8. A system or developer instruction identical to a user block: the protected copy is retained. 9. (Corrected in S4-36.) The log line and the record's `toString` contain no prompt text; the decision object itself carries `originalText` and `appliedText`, so any sink must be treated as holding request content; whether to change that is Architect question S3-A6. 10. The ledger entry stays `verified=false` for real inputs and no savings figure is presented as verified. 11. A missing `tenant_id` is rejected before any stage. 12. All of the above run offline with fixtures. Scenario references (catalogue entries, not executed tests): SCN-OPT-003 (applies); EC-016 and EC-017 (out of scope by design); SCN-CTX-002 and SCN-OPT-001 are keyword-only references and are not S3 scenarios (corrected S4-36); the exact-match design avoids EC-016 by construction (DERIVED).

## 6. Evidence the slice cannot produce

Quality or semantic equivalence; cost saving; the 5-40 percent benefit (an architecture-stated figure with no cited source, a validation target only, rule 7); multi-tenant behaviour; canonical T1.10 behaviour.

## 7. Open choices (owners; none decided here)

S3-A1, S3-A2, S3-A3, S3-A4 (Architect), P1 and S3-P2 (Product Owner): see `EAIOC-first-slice-decision-packets-S4-35.md`.

## 8. Implementation-readiness checklist (applied to S3)

| Item | Status | Evidence / gap |
|---|---|---|
| Approved scope and acceptance criteria | NOT MET | scope and criteria are PROPOSED; S3-P2 needed |
| Authoritative requirements and traceability | PARTIAL | OBJ-001 (reduce input tokens; OBJ-004 reads "across agentic steps"), TECH-004, arch §11.7, INTF-007 exist; the as-built stage is explicitly not that contract |
| Design and interfaces | PARTIAL | interim stage has no INTF contract; S3-A1 |
| Security and identity trust boundary | NOT MET | caller-asserted identity (P1); TS-5 applicability (S3-A3) |
| State and failure behaviour | MET for the stage (stateless, fails open); CVM versioning not implemented |
| Tests and verification strategy | PARTIAL | four test classes exist (not run in S4-34/S4-35); plan line 4847 notes final reviewer edits not re-reviewed; no semantic check (S3-A2) |
| Repository modules likely to change | KNOWN, none new for the stage as built | `prompt_assembler`, `application/ControlPlaneConfiguration` only if the Architect re-shapes (large) |
| Migration, configuration, deployment | PARTIAL | one boolean property, default off |
| Rollback and observability | PARTIAL | disable by setting; structured decision status; no durable sink (SOURCE-GAP-EXECPLAN-01/-35 open) |
| Execution-plan authorization and gate | **NOT MET** | the stage is recorded as interim, non-canonical, unregistered (plan line 4847); promoting or extending it needs a registered `EXE-*`/`REM-*` unit and an explicit `Execute`; this pack authorizes none |

Result: **NOT DESIGN-READY until the open decisions are answered (superseded by the S4-36 completion document); IMPLEMENTATION-AUTHORIZED: no.** If the Product Owner declines P1, the next package is the trusted-identity decision set (S2), not S3.
