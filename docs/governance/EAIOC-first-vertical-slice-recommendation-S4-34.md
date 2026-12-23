# EAIOC First Vertical Slice Recommendation — S4-34

Status: **PROPOSED for Product Owner review. NOT APPROVED, NOT AUTHORIZED. After the S4-34 independent review S1 is NOT YET READY: it is conditionally recommended, subject to the open items A1, A2, P1 to P3 and hidden blockers H1 to H5 in section 4.** It selects nothing for implementation; coding needs the plan's own `Execute` commands. Labels: SOURCE-STATED / DERIVED / INFERRED / PROPOSED. Evidence base: `EAIOC-product-capability-readiness-matrix-S4-34.md` (12 capabilities), the S4-33 ledgers, the register (107 rows), decision packet and Architect question register.

## 1. Recommendation (DERIVED)

**Slice S1 — governed no-op execution with deterministic outcome verification and a decision/explanation record.** It is the strongest of the five candidates because it reuses already-built components for much of the path (no percentage is computed or claimed) (Sanitizer, the pre-execution budget gate (note: `PolicyBudgetEnforcer` itself is not called by `CentralExecutionLayer`), Prompt Assembler, `ExecutionPort` with a deterministic fixture, `OutputController`, cost ledger and measurement producer, `CentralExecutionLayer`), adds value that does not depend on token savings (a verified outcome and a recorded reason for not optimizing), makes `DO_NOT_OPTIMIZE` a first-class result as the product contract requires, and can be proven with local fixtures without provider credentials.

**If the Product Owner declines condition P1 below (caller-asserted identity for a first slice), no candidate is ready** (S2 trusted identity is BLOCKED BY PRODUCT OWNER DECISION and Architect; S5 cache is blocked on AQ-CACHE-01..05 and D10-01/05/06/07), and the next package should be the trusted-identity decision set, not code.

## 2. Candidate comparison (3-5 candidates; qualitative, evidence-labelled, no estimates)


Selection rules applied: coherent request-to-verified-outcome path; deterministic-testable with fixtures; bounded dependencies; value beyond token reduction; `DO_NOT_OPTIMIZE`/no-op is a valid outcome; not selected for review volume.

### Candidate S1 - Governed no-op execution with deterministic outcome verification and a decision/explanation record

Path: caller request, sanitize, budget gate (no cost cap and no input limit declared, so Requests A/B are not triggered), assemble, `ExecutionPort` (`ScriptedExecutionPort` fixture), `OutputController` schema+length check as the verified outcome, ledger entry with honest `verified` flag, plus a new decision record stating "no optimization applied: DO_NOT_OPTIMIZE" and why.
- Value: shows the product's central claim (safe, accounted, explained, possibly no optimization) without fabricating savings. Source basis: OBJ-011, NFR-006, NFR-010, AC-037, AC-052, AC-002, SCN-NOPT-001..004.
- Requirement/architecture/interface readiness: requirements C (stated), architecture P (§8, §27, §47.16 exist), interfaces P: `ExplanationRecord` INTF-045 and `AuditRecord` INTF-034 defined in `interfaces.md` but no Java; `OptimizationPlan` incomplete (`CORE-GAP-03`), a decision record type needs an Architect-approved minimal subset (INFERRED: `SkippedStage`, `DecisionRationale`, `DecisionOwnership` exist in `core/schemas` as candidate parts).
- Security: inherits CAP-I limits (caller-asserted tenant). Must be labelled; cannot claim isolation.
- Scenario confidence: SCN-NOPT-001 was fixable (corrected), SCN-NOPT-002..004 clean in the events file; `SCN-QUAL-003` MISSING and `SCN-COST-002` MISSING touch cost-per-outcome; `EC-198/199` (audit/explanation) clean-or-corrected.
- Footprint reuse: very high; ~all components exist and are integrated (CAP-L, CAP-J, `OutputController`). New work: decision/explanation record plus the outcome-verification result record.
- Testability: high; fully deterministic with `ScriptedExecutionPort`, `ExecutionFixtures`, `BaselineTestFixtures`.
- Blockers/decisions: Architect (decision record type, `ExplanationRecord` subset; `OptimizationPlan` handling); PO (whether explicit caller-asserted identity is acceptable for a first slice; not decided here); PO (Request A/B only if a cost cap is wanted).

### Candidate S2 - Trusted identity and tenant-scope admission (authN-to-tenant context, fail-closed)

Path: authenticated identity, `TenantIsolationContext`, scope-checked request admission, scope-tagged ledger and audit event, rejection path.
- Value: closes the largest security hole (caller-asserted tenant) and is a precondition of every other slice.
- Readiness: requirements C (SEC-003, NFR-004, AC-014); architecture P (§49 defines the responsibility with "no assigned runtime owner"); interfaces P (INTF-037/039, §27.3 TS-1..; `AuthorizationContext` undefined); security: it is the security slice but BLOCKED.
- Scenario confidence: SCN-TSC-001..010, EC-214..222; `SCN-TSC-004` AMBIGUOUS, `-009/-010` fixable; `SCN-ADM-003/005`, `SCN-PERM-007` open.
- Footprint: none for the identity components.
- Testability: high once contracts exist (fixtures for identities).
- Blockers: `SOURCE-GAP-EXECPLAN-46` (owner, carrier), `-45`, `-53`, D10-01, D10-03, D10-04, rows 33/34/43/75: BLOCKED BY PRODUCT OWNER DECISION plus Architect. Not ready; a slice of this size cannot be bounded without those answers.

### Candidate S3 - Exact-duplicate-block context optimization with structural quality gate (TECH-004, already coded)

Path: request, duplicate-block eliminator, structural gate, fallback to original on gate failure, ledger, savings reported only when the token counter identity matches.
- Value: token reduction only (what the product exists to go beyond), but it exercises fail-open-with-fallback and a per-optimization checkpoint (SEC-001 preservation, AC-016).
- Readiness: code exists (`DuplicateBlockEliminator`, `DuplicateBlockQualityGate`, `DuplicateBlockActivationTest`, `DuplicateBlockIntegrationTest`), but the plan labels it interim, non-canonical, default-OFF, user-input-only, "NOT the canonical T1.10/INTF-007 implementation" (plan line 4847); the canonical T1.10 context-engine foundation `EXE-P1.1.A` is unapproved and `EXE-P1.1.B` blocked by `SOURCE-GAP-EXECPLAN-45`. Final Reviewer-requested edits "NOT re-reviewed".
- Security: tenant-scoped only via the caller; no cross-request state (no cache), so low exposure.
- Scenario confidence: OPT/CTX domains: `SCN-CTX-002/004/005/007/008/009` all DEFECT_FIXABLE (corrected), `SCN-OPT-001/004/006/007` AMBIGUOUS.
- Testability: high. Value: low relative to the product's thesis. Blockers: PO/Architect decision on promoting an interim to canonical, and `-45`. Not recommended as first.

### Candidate S4 - Request-level idempotent execution with failure classification and operator-visible outcome (extend what CAP-K already has)

Path: duplicate/in-flight check, provider failure classes, resubmittable vs uncertain, ledger consumed/unconsumed, outcome record naming the recovery action.
- Value: reliability and no double spend (NFR-007, SEC-011 spend safety, PS §51.6).
- Readiness: very high footprint (class Javadoc, `ProviderFailureAdmissionTest`, `ConcurrentResubmissionTest`); but documented limits are severe (not distributed; permanent id consumption; tombstone in memory; no retry semantics defined anywhere, which the code states explicitly). `SCN-IDEM-001/003` corrected; `SCN-CONC-002` MISSING.
- Security: tenant-keyed; inherits CAP-I limit.
- Blockers: PO decision on retry/id-consumption semantics (not in any source), Architect on ADR-0002/0006 if distributed. As a slice it is mostly done; the remaining work is a design decision, not code.

### Candidate S5 - Exact cache hit with permission-aware key (explicitly assessed, not favoured)

Path: lookup, hit validation, serve without model call, ledger zero-call entry.
- Value: high (OBJ-005 no-LLM-call), and heavily reviewed (S4-28 cache ledger, 177 lines; cache-strategy FULL review).
- Readiness: requirements C; architecture P with an unresolved definition of T1.6 (`AQ-CACHE-01`); interface P (`AQ-CACHE-02` serve-time authorization caller, `AQ-CACHE-03` residency field, `AQ-CACHE-04` DataSurface coverage, `AQ-CACHE-05` key contract); security: BLOCKED (DP-1, DP-2, DP-4, DP-7, D10-01/05/06/07); footprint none (no cache package); ADR-0001 `PROPOSED`.
- Not selected: review volume does not equal readiness; five Architect questions (AQ-CACHE-01..05) and the cache Product Owner decisions (D10-01, D10-05, D10-06, D10-07 and related DP items) remain OPEN. BLOCKED BY ARCHITECT AND PRODUCT OWNER.

### Comparison

| Candidate | Value beyond token reduction | Req | Arch | Interface | Security | Scenario confidence | Footprint reuse | Testability | Blocking decisions |
|---|---|---|---|---|---|---|---|---|---|
| S1 governed no-op + verified outcome + decision record | High (accountability, honest accounting) | C | P | P (2 record types needed) | P (limited, labelled) | Medium-high | Very high | High | 2 Architect items, 1 PO scope acceptance |
| S2 trusted identity/tenant admission | Foundational | C | P | P | Blocked | Medium | None | High after contracts | PO D10-01/03/04, Architect `-46` |
| S3 TECH-004 dedupe + gate | Low | C | P | P | Low exposure | Medium | High (interim) | High | PO/Architect promotion, `-45` |
| S4 idempotent failure-classified execution | Medium (reliability) | C | P | P | Limited | Medium | Very high | High | PO retry semantics |
| S5 exact cache | High | C | P | P | Blocked | Medium (many reviews, many exceptions) | None | Medium | AQ-CACHE-01..05, DP-1..7, D10-01/05/06/07 |

### Recommendation

Recommend **S1** (governed no-op execution with deterministic outcome verification and a decision/explanation record) as the smallest valuable first slice, DERIVED from the comparison above, not a decision. It is the only candidate that (a) uses already-integrated, already-approved components for much of the path (no percentage is computed), (b) adds product value that is independent of token savings (a verified outcome and a recorded reason for doing nothing), (c) makes DO_NOT_OPTIMIZE a first-class result, and (d) can be proven with fixtures. Its dependencies are two Architect contract items and one Product Owner scope acceptance, not a global documentation programme.

Explicit conditions that must stay attached to the recommendation (none is a decision I am making):
1. Identity: the slice carries caller-asserted tenant/organization and must be described that way; it must not claim tenant isolation, authentication or authorization (CAP-I). Whether a first slice may run on that basis is a Product Owner question.
2. Cost: the slice declares no `max_cost_per_request`, no input-token limit and no monthly cap, otherwise Requests A and B apply and every request BLOCKs.
3. Accounting: entries remain `verified=false` for real inputs (only 10 of 58 canonical members evidenceable); any "verified" claim stays in labelled fixtures. The slice must not report savings.
4. Types: the decision record needs an Architect-approved minimal shape (candidate parts `SkippedStage`, `DecisionRationale`, `DecisionOwnership`; `OptimizationPlan` is incomplete); `ExplanationRecord` (INTF-045) and `AuditRecord` (INTF-034) have no Java type. No durable audit sink exists; the record is in-memory/log only until `SOURCE-GAP-EXECPLAN-01/-49` and ADR-0004 are decided.
5. Ready-for-design, not ready-for-code: the classification of S1 after the S4-34 independent review is NOT YET READY: conditionally recommended pending A1, A2, P1 to P3 and H1 to H5 (section 4); no implementation unit is authorized by this document, and any code needs its own explicit `Execute` under the plan.

Questions for the Architect (no answers implied): (A1) minimal decision-record contract for a no-op/DO_NOT_OPTIMIZE outcome and its relation to `OptimizationPlan` (`CORE-GAP-03`, `SCN-NOPT-001`, `EC-198/199`); (A2) whether the deterministic QG-005/009/010 result may be recorded as an outcome-verification record without VCL (INTF-029 subset). Questions for the Product Owner: (P1) acceptance of caller-asserted identity as an explicit first-slice limit versus first doing S2; (P2) whether a first slice may exclude cost caps and input limits (avoiding Requests A and B); (P3) whether the retry/id-consumption consequence (Q9) is acceptable as-is for the slice.

If the Product Owner rejects P1, then no candidate is ready: S2 is blocked by D10-01/03/04 and Architect `-46`, S5 by the cache decisions, and S1/S3/S4 would all inherit the unresolved identity block for any claim beyond local development. In that case the next package should be the Trusted Identity decision set, not code.


## 3. Slice definition (PROPOSED, for S4-35 design)

* **User problem and observable outcome.** An application calls the control plane with a request that has no safe optimization (or none configured). The control plane admits it, runs it through the governed path, returns the result with a verified-outcome record and a decision record stating that no optimization was applied and why, and writes an honest ledger entry that claims no savings. SOURCE-STATED basis: OBJ-011, NFR-006, NFR-010, AC-002, AC-037, AC-052, SCN-NOPT-001..004 (the scenario IDs are catalogue entries, not executed tests).
* **Path (DERIVED from existing components).** request, sanitize, budget gate, assemble, `ExecutionPort` (test fixture), `OutputController` schema and length check as the verified outcome, ledger entry (`verified` flag honest), decision record.
* **Non-goals and exclusions.** No cache, no routing or cascade, no compression, no tenant isolation or authentication claim, no cost cap, input-token limit or monthly cap (so Requests A and B are not triggered), no real provider call, no savings claim, no durable audit sink, no distributed idempotency, no probabilistic quality gate or verifier calibration.
* **Security and tenant boundary.** Tenant and organization remain caller-asserted strings (CAP-I); the slice must be described that way and must not claim isolation, authentication or authorization.
* **Failure, timeout, retry, idempotency.** As already implemented in `CentralExecutionLayer` (request-id consumption, resubmission rules, best-effort in-process admission); the slice defines no new retry semantics and states the permanent-consumption consequence (Q9).
* **Quality and outcome verification.** Deterministic only: the schema and length checks of `OutputController` (QG-005 deterministic), plus latency and cost result records; whether this may be recorded as an outcome-verification record without the verifier calibration layer is Architect question A2.
* **Telemetry and audit.** In-memory and structured-log only (SOURCE-GAP-EXECPLAN-01/-29/-49 and ADR-0004 stay open).
* **Acceptance criteria (PROPOSED).** (1) A fixture request with no applicable optimization returns the fixture result and a decision record whose outcome is no-optimization with a stated reason. (2) The ledger entry is created once per `(tenant_id, request_id)` and is `verified=false` unless fixture-labelled evidence exists; no savings figure appears anywhere. (3) A malformed fixture output is rejected, not passed as valid (existing `OutputController` behaviour). (4) A missing `tenant_id` is rejected before any stage. (5) A resubmitted request id is handled exactly as the existing central layer defines. (6) The decision record contains no prompt or response content. (7) All of the above run offline and deterministically.

## 4. First-slice blockers versus global backlog

**A. Blockers of S1 (exact):** Architect A1: minimal decision-record contract for a no-op / `DO_NOT_OPTIMIZE` outcome and its relation to `OptimizationPlan` (`CORE-GAP-03`; `SCN-NOPT-001`; `EC-198`/`EC-199`); Architect A2: whether the deterministic QG-005/009/010 result may be recorded as an outcome-verification record without the verifier calibration layer (INTF-029 subset); Product Owner P1: acceptance of caller-asserted identity as an explicit first-slice limit; P2: whether the first slice may exclude cost caps and input limits; P3: whether the request-id consumption consequence (Q9) is acceptable as-is. None of these is answered or implied.

**A (continued). Hidden blockers found by the S4-34 independent review.** H1 (HIGH, semantic): DO_NOT_OPTIMIZE in the sources (SCN-NOPT-001, `interfaces.md` §43.14, EC-154) is the result of evaluating a technique's applicability or net value (Optimization Intelligence Layer OI-001/OI-002); no optimization stage or `applicability()` exists in `control_plane`, so a record saying "no optimization applied: DO_NOT_OPTIMIZE" would be a synthetic decision (fabrication risk, repository rule 5); Architect A1 must also decide whether the outcome is named DO_NOT_OPTIMIZE or something such as NO_OPTIMIZATION_AVAILABLE, and the collision with the quality outcome names (`interfaces.md` around line 5178). H2: `CentralExecutionLayer` returns BLOCKED_BY_POLICY_GATE with ASSEMBLY_OVERHEAD_UNESTABLISHED unless an operator-supplied `AssemblyOverhead` exists (the figure has no source), a valid unexpired same-tenant policy with null `max_cost_per_request` is mandatory, and pricing and tokenizer matter only when a cost cap or input limit exists (fail-closed in that case); for S1's own path they yield an advisory WARN and an unverified entry; the fixture path hides the overhead and policy inputs. H6 (S4-35 review): the central layer's gate ALLOW is a budget decision only and never an authorization decision (SEC-011), so "governed" means budget-gated only; and EC-198 (a required audit write failing must fail closed) applies beside H4 and has no sink. H3: the decision record needs a change to approved classes (see section 5). H4: AC-052 requires a retrievable explanation (and `architecture.md` §47.16 a retrieval layer); S1 offers in-memory or log only (SOURCE-GAP-EXECPLAN-01/-49), so AC-052 is not satisfiable by S1 and its acceptance criteria do not test retrievability. H5: `OutputController` needs a resolved `OutputSchema` supplied by the caller (SOURCE-GAP-EXECPLAN-37) and EC-050/EC-051 (-39) are open; the verified outcome is only schema and length, not task success (QG-002).

**B. Global backlog, not blocking S1:** AQ-CACHE-01..05 and all cache decisions (D10-01/05/06/07, ADR-0001); the five source conflicts and rows 105 to 107 except as they touch the decision record; Requests A and B (only if a cost cap is wanted); D10-01/03/04 trusted identity (blocks any isolation claim, not the labelled slice); ADR-0002/0004/0005/0006; the remaining 58 first-pass-only catalogue entries (re-read only if S1 relies on them: SCN-NOPT-001 and SCN-NOPT-002..004 are already reconciled); the 4 not-reviewed, 8 identifier-only and 8 partial product documents; provider-evidence research; SOURCE-GAP-EXECPLAN-40 closure (needs independent verification and human approval).

## 5. Proposed S4-35 package (PROPOSED)

Architecture and contract package only, after the Product Owner answers P1 to P3 and the Architect answers A1 and A2: (a) record the answers in the decision packet and Architect register; (b) draft the minimal decision-record and outcome-verification contract (fields, nullability, tenant labelling, no content) as documentation, citing `interfaces.md` INTF-045/INTF-034 and `core/schemas` candidates; (c) write the slice's acceptance matrix mapping each acceptance criterion to existing scenario IDs and to the fixture that would prove it; (d) identify the exact plan unit and Gate prerequisite (a new `EXE-*`/`REM-*` registration and an explicit `Execute`) without executing it; carrying the decision record needs a change to the approved `ExecutionOutcome` / `CentralExecutionLayer` (approved under REM-P0.6.C-01), so the new unit must be registered as a modification of approved classes. Acceptance for S4-35: contract text reviewed by an independent reader against the sources, no new source gap hidden, every field traceable. S4-35 authorizes no code.

## 6. Limits

The recommendation is derived by an analyst reading sources and listings; no test was run; the S1 footprint claim ("most of the path exists") rests on class and test file presence and plan text, not on execution evidence in this run.
