# EAIOC First-Slice Decision Packets — S4-35

Status: **prepared for the named owners. Nothing here is answered, approved or recorded as a decision.** Working labels S3-A1 to S3-A4 and S3-P2 are provisional and are **not** canonical register or decision-packet IDs; registering them needs owner direction. P1 to P3 and A1, A2 are the S4-34 labels (not canonical IDs either). Existing IDs untouched: D10-01, D10-05, D10-06, N-5, AQ-CACHE-01 to -05, rows 105 to 107.

## Product Owner

### P1 — Is caller-asserted identity acceptable as an explicit limit of the first slice? (applies to every candidate)
* **Current (SOURCE-STATED / DERIVED):** tenant and organization are caller-supplied strings (`ControlPlaneRequest`, `EaiocCli` 27-29); sources require a trusted pair from an authenticated identity (`architecture.md` §49.2; `interfaces.md` §27.3 TS-1/2/8); no owner for the resolver (-46), no AuthorizationContext (-43), no threat model (row 33), no credential lifecycle (row 34), D10-03 pending.
* **Alternatives:** (a) accept as a labelled first-slice limit: the slice makes no isolation, authentication or authorization claim and is described as local-development grade; advantage: unblocks S3; risk: a caller can claim any tenant, so no multi-tenant statement is valid; (b) require S2 first: advantage: closes the largest security hole; risk: S2 is blocked by D10-03, rows 33/34 and Architect -46 and cannot be shortened by analysis.
* **Recommendation (confidence medium):** (a) for S3 only, with the limit written into the slice statement, because S3 has no cross-request state; (b) if any slice must make a tenant claim. **If declined:** no candidate is ready; next package is the trusted-identity decision set. **Affected:** S1, S3, S4, S5, CAP-I, CAP-L, rows 33, 34, 75. **Evidence to close:** the owner's recorded answer.

### S3-P2 — Is an interim, default-off, token-count-only optimization an acceptable first working capability?
* **Current:** the stage exists, is wired, and is recorded as interim, non-canonical, research maturity, default-off, user-input-only (plan line 4847); it cannot claim verified savings or semantic equivalence.
* **Alternatives:** (a) accept it as the first slice with those limits and the exclusion of cost caps and input limits (so Requests A and B are not triggered); (b) wait for the canonical T1.10 on `ContextItem[]` (blocked by SOURCE-GAP-EXECPLAN-45 and EXE-P1.1.A); (c) choose S1 instead (needs a deciding component that does not exist).
* **Recommendation (confidence medium-low):** (a). **If declined or deferred:** S3 stays an unregistered interim stage and the first slice moves to (b) or S2. **Evidence to close:** the owner's recorded answer and, separately, whether to authorize a measurement run (not authorized here).

### P3 — Is the request-id consumption consequence acceptable? (S1/S4 only)
Partly decided in-process by an operator exception recorded in `CentralExecutionLayer` Javadoc (a definitely-not-executed provider failure leaves the id resubmittable; an unclassified failure consumes it); a restart clears the in-process tombstone and could duplicate a provider call. Not a design blocker for S3.

## Architect

### S3-A1 — Interim stage as slice, or re-shape onto `ContextItem[]` / INTF-007 (T1.10) first?
Current: canonical T1.10 takes `ContextItem[]` under a scope; those types are not in `core/`, EXE-P1.1.A is unapproved, EXE-P1.1.B is blocked by -45. Alternatives: (a) accept the interim stage with its limits as the first slice and defer canonical T1.10; (b) re-shape first (large, blocked). Recommendation: (a), confidence medium. If deferred: S3 cannot be called design-ready. Affects: TECH-004, INTF-007, rows 105-107 only indirectly.

### S3-A2 — Does a structural-only gate satisfy the per-optimization quality checkpoint?
Current: `architecture.md` §28 and `quality-gates.md` §3.1 require a quality checkpoint per optimization (AC-016 is "every optimization must have a fallback", Engineering Spec line 2285; corrected in S4-36); the gate is structural and states it is not a semantic-equivalence claim. Alternatives: (a) structural gate suffices for exact-duplicate removal because content is byte-identical to retained text; (b) a semantic-equivalence check (QG-006) is mandatory. Recommendation: (a) for exact blocks only, with the intentional-repetition risk disclosed, confidence medium-low. Evidence to close: Architect ruling citing the quality-gates section.

### S3-A3 — Does TS-5 (`interfaces.md` §27.3) bind a user-text-only stage with no items and no cross-tenant comparison?
Alternatives: (a) not applicable until `ContextItem[]` exists; (b) applicable, requiring a scope input now. Recommendation: (a), confidence medium. If (b): S3 is blocked by the trusted-identity work.

### S3-A4 — Are EC-016 and EC-017 (and the keyword-only SCN-OPT-001, which is not an S3 scenario) in or out of the slice? Recommendation: out of scope for exact-match blocks, stated explicitly; confidence medium.

### A1 and A2 (S1 only; S1 is not the leading candidate)
A1 minimal decision-record contract and naming (DO_NOT_OPTIMIZE versus an honest "no optimization stage configured" record; enum collision at interfaces 5178; INTF-045 is plan-keyed); A2 whether a deterministic outcome-verification record may exist without the verifier calibration layer (the analysts note A2's "QG-005/009/010" wording overstates what exists: `OutputController` checks schema and length, which is QG-005). Alternatives for the S1 record (PROPOSED): reuse `SkippedStage`/`DecisionRationale`/`DecisionOwnership` (high fabrication risk, changes `ExecutionOutcome`); an honest "no optimization stage configured" record through a sink (truthful, does not demonstrate DO_NOT_OPTIMIZE); defer until OI-001/OI-002 exist. Recommendation: defer S1; confidence medium.

### S2 decisions (if P1 is declined)
-46 owner and carrier of trusted identity resolution; -43 SecurityContext/AuthorizationContext; D10-03 authentication mechanism; rows 33, 34; alternatives A (injected resolver port with deterministic fixture), B (caller gateway under a documented trust assertion), C (document the limit). None can be closed by analysis.
