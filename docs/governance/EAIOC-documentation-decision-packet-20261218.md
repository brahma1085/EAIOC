# EAIOC documentation decision packet — 2026-12-18 (canonical repository record; nothing here is approved; Claude Code makes no decisions)

**Authority note (Stage 4 continuation 10):** this repository file is the canonical decision packet (root `CLAUDE.md`, Permanent operating instructions, item 5); the earlier scratchpad copies are non-authoritative backups. The original title said "scratchpad" because the packet was first drafted there; the content below is unchanged. Recommendations in this packet are recommendations only; a decision exists only where a section records the Product Owner's own recorded decision.

Clause quotes come from this session's reads (interfaces/conventions/architecture ranges listed in the coverage report; EC-028, SCN-CACHE-003 full). Unrevalidated line numbers are marked (report).

## DP-1 — Cache key form: scope of EC-028 "minimum", organization, policy_version (XG-01/R-d, XG-07, XG-08, AUD-A14)
Question: what is the authoritative cache-key contract, and does it differ by cache type?
Source A: `edge-cases.md` EC-028 Expected Behavior 1–2: "Cache key = `hash(tenant_id + organization_id + prompt_content + policy_version)` as a minimum"; "namespace = `{tenant_id}/{cache_type}`" (edge-cases tier; no documented precedence vs B); plan §19.2 (AWO-06-I): item 1 "is prompt-cache-specific".
Source B: `interfaces.md` §27.1 "Cache namespace | `tenant_id` | Cache key prefix; query filter"; `conventions.md` §9.1 "All cache keys must include `tenant_id` as the first namespace component"; architecture §46.2.11 "Prompt cache: `policy_version` comparison on every hit"; Spec SEC-003 "tenant/user/workspace aware where required".
Can conclude: cache-strategy templates (§4/§6) omit organization and policy_version although its l.119 says EC-028 includes organization; no clause above EC-028 requires organization in a key; policy_version is a hit-time check in architecture/interfaces.
Cannot conclude: whether organization belongs in any key; whether the EC-028 minimum applies beyond EXACT; whether policy_version is key or check; which separator/namespace form is canonical.
Option A: EXACT-only key minimum (add organization_id; policy_version stays a hit check); other types tenant-first + pair check on hit. Edits: EC-028 clarification, conv §9.1, cache-strategy §4/§6 (EXACT), security §17.
Option B: organization in the namespace for every cache type (tenant first), pair check on hit. Edits: EC-028, conv §9.1/§13.2, INTF §6.2 (`organization_id` on lookup/write/invalidate), §27.1/§27.2, §21.2 `check_cache_access`, cache-strategy §4/§6, security §17/Matrix 7, SCN-CACHE-003.
Option C: tenant-only keys everywhere; organization verified only by the entry pair on hit (TS-5). Edits: EC-028 text (minimum limited to its scenario), cache-strategy l.119 and notes.
Recommendation (not approved): Option B — namespacing is structural, matching SCN-CACHE-003's stated standard; keep policy_version as an SRP hit check.
Decision owner: Product Owner + Architect. Approval phrase: "APPROVE DP-1 OPTION <A|B|C>; policy_version = <KEY|CHECK>; user/workspace = <required|not required>".
Update after approval: documents above; plan §19.2 R-d association note via Batch 7.
Closure test: one key form appears identically in EC-028, conv §9.1, INTF §6/§27.1, cache-strategy, security; SCN-CACHE-003 acceptance matches.

## DP-2 — Permission-context hash, branch+commit by type (XG-05)
Source A: PS l.696–697 "Permission-aware cache keys / Model/version-aware cache keys"; arch §11.4; §13.3 "Authorization-aware cache keys"; INTF §6.5 "Permission-sensitive data: cache key must include permission context hash"; "Branch-specific coding context: cache key must include branch and commit". Source B: cache-strategy §4 l.102 "authorization… runtime checks, not key components"; CACHE-001 key has no permission part; repo-map key has `commit_sha` only. Also arch §46.2.8 PRV invalidates entries "across all cache types".
Can conclude: EXACT and TOOL_RESULT require permission-aware keys at architecture tier; SEMANTIC uses checks. Cannot: whether CONTEXT/APPLICATION fragments embedding permission-scoped content need hashes; where a permission hash is carried for re-verification (no `CacheEntry` field).
Option A: apply §6.5 literally per data category (EXACT, TOOL_RESULT, any permission-sensitive CONTEXT/APPLICATION get a hash; coding-context keys get branch+commit). Option B: keys carry hash for EXACT/TOOL_RESULT only; others use checks + PRV invalidation.
Recommendation: Option A. Owner: Architect/PO. Phrase: "APPROVE DP-2 OPTION <A|B>; carrier = <key|new CacheEntry field>". Update: cache-strategy §4/§6/§22.1, INTF §6.3 (if field), security §17. Closure: per-type matrix in cache-strategy agrees with INTF §6.5.

## DP-3 — Lookup gate, identity compared, request schema, `cache_allowed` (XG-06/R-c)
Source A: conv §9.1 four checks (check 3 `entry.tenant_id == request.tenant_id`); INTF §27.2. Source B: EC-028 amendment/INTF §27.3 TS-5/TS-10 (pair on every hit; PROPOSED); `CacheLookupRequest` has no `organization_id`; `check_cache_access(tenant_id, cache_key, identity)`; `check_cache_allowed(entry, policy)` with policy toggles only for exact/semantic.
Cannot conclude: whether the gate covers non-semantic types (conv scopes it to semantic; cache-strategy extends it); whether pair equality is mandatory at cache boundary.
Option A: pair check mandatory for all types (amend conv §9.1/§13.2, INTF §6.2/§21.2, TS-10 rows). Option B: tenant-only gate; pair verified only for CONTEXT entries (as TS-7). Depends on DP-1. Recommendation: A. Phrase: "APPROVE DP-3 OPTION <A|B>; cache_allowed toggles for all seven types = <yes|no>". Closure: gate text identical in conv, INTF, cache-strategy, security Alg G.

## DP-4 — DataSurface / deletion for all cache types (XG-02)
Source A: PS SEC-013 "every surface…, **including** caches (exact and semantic), agent/session memory, ledgers, logs/traces"; OBJ-029 "every cache". Source B: INTF l.4384 `DataSurface: CACHE_EXACT, CACHE_SEMANTIC, MEMORY, LEDGER, LOG, TRACE, CHECKPOINT`; arch l.2494/Spec l.2077 dash-list; conv §13.5.
Cannot conclude: whether the enum is storage-surface or logical-type; how TOOL_RESULT/EMBEDDING/CONTEXT/APPLICATION map; provider-native boundary.
Option A: add cache surfaces/mapping (interface amendment). Option B: keep enum; document that the five types are propagated under CACHE_EXACT/CACHE_SEMANTIC or MEMORY by an explicit mapping. Option C: document the narrowing as a limitation. Recommendation: B with explicit mapping and provider-native stated as outside EAIOC control. Phrase: "APPROVE DP-4 OPTION <A|B|C>". Update: INTF §43.2, arch §47.2.2, conv §13.5, cache §15, security §8/§26. Closure: every cache type has a stated surface or documented exclusion.

## DP-5 — Cache-type/write/hit enumerations (CACHESTRAT-03, XG-09)
Source A: INTF §6.2 (7 values); Source B: §6.4 write (5), §42.11 `StaleRejectionReason.cache_type` (5 incl. RESUME_ITEM, SUBAGENT_RESULT), arch §46.6, conv §9.2 (4 rows), `hit_type` (3).
Option A: unify to the 7 plus a separate staleness-subject enum. Option B: document a mapping among the lists. Recommendation: B first (non-breaking). Phrase: "APPROVE DP-5 OPTION <A|B>". Closure: single table mapping all enumerations.

## DP-6 — Precedence and approval basis (D6/AUD-A3, AUD-A8)
Source A: conv l.7–12 order PS > Spec > arch > interfaces (edge-cases omitted); conv l.25 / arch l.12 "implementation may not begin until approved". Source B: plan §4 groups edge-cases/scenario-matrix in tier 1 with D-07 open; code exists.
Option A: add edge-cases/scenario-matrix to the stated order below interfaces. Option B: leave order; record in plan §4 that same-tier conflicts go to human decision (current practice). Recommendation: B. Phrase: "APPROVE DP-6 OPTION <A|B>; D-07 = <state>". Closure: one precedence statement referenced by conv, plan §4.

## DP-7 — Residency in cache key (AUD-A6, INTF Q9)
Source: INTF §38 Q9 recommended default "Region-tagged cache namespace"; arch §47.2.2 "T1.6/T1.7 caching honor [residency]". Option A adopt region-tagged namespace; Option B enforce via DGE/routing only. Recommendation: A for EXACT/SEMANTIC. Phrase: "APPROVE DP-7 OPTION <A|B>".

## DP-8 — Method for stale generation-time statements and counts (F7-2, F7-1, SEC-AUD-09/10)
Question: edit ~12 documents' "(not yet generated)" lines and "213" counts (needs version notes per document, and for counts the -52 alignment pass authorization) or add one dated note at a canonical index? Option A per-document edits; Option B one index note. Recommendation: B. Phrase: "APPROVE DP-8 OPTION <A|B>; authorize SOURCE-GAP-EXECPLAN-52 alignment pass = <yes|no>".

## Stage 4 continuation 2 — consolidated decision queue (2026-12-21)
See report section S4-11 for the 24 rows. New decisions this cycle: CONTRA-RETENTION-ERASURE (recommendation: a minimum retention is a floor erasure cannot lower for accountability records; satisfy erasure by irreversible removal of personal attribution, keeping cost fields; choice per class in policy); the four shared definitions behind 13 uncarried metrics; the Engineering Specification patch revision for §36.3. Recommendations for INTF43-GOV-SCOPE (platform-authority revocation record, no tenant data, read-only to tenants), the interface types (sparse override; registration-record policies; non-weakenable pii_handling, data_residency, cache_pii_prohibited), QG-FRESHNESS-GATE (binary constraint evidence class) and EVAL-06 (absolute difference, non-inferiority on the upper bound of regression, absolute task-success floor, unmeasurable means not promoted) are in the repository documents cited there. None is adopted.

## Decision record: CONTRA-RETENTION-ERASURE (prepared 2026-12-21; recommendation only, NOT adopted; not legal advice)
**Question.** `DataSurface` (interfaces §43.2) includes LEDGER, TRACE and CHECKPOINT, so SEC-013 erasure propagation applies to them, while interfaces §31.4 sets minimum retention (ledger 3 years, trace 90 days) and the ledger is append-only. Only `AuditRecord` is reconciled (immutable, outside `DataSurface`, security.md §26).
**Distinctions the decision must keep apart.**
| Concern | What the sources say | What is not said |
|---|---|---|
| Personal data subject to erasure | SEC-013 propagates erasure across the seven surfaces and reports `surfaces_pending`, never silently cleared | Which ledger or trace fields are personal data (tenant, user, workflow attribution are carried) |
| Non-personal accounting facts that must be retained | Ledger minimum 3 years; append-only (conventions §14.1) | Whether the retention basis is financial, contractual or regulatory (SOURCE-GAP-ARCH-01 leaves the regime deployment-specific) |
| Deletion versus de-identification | None | Whether irreversible removal of attribution counts as erasure |
| Audit and legal hold | AuditRecord immutable; `SurfaceHoldRecord` exists for deletion propagation | Any legal-hold concept for the ledger, trace or checkpoint |
| Tenant and organization scope | Tenant-first keys; scope pair on records (interfaces §27.3) | How a per-subject erasure maps to a tenant-scoped record |
| Append-only integrity | Ledger writes are append-only; duplicate writes rejected (`REM-P0.1.B-03`) | How an in-place attribution removal coexists with append-only |
| Expiry and deletion evidence | `get_deletion_propagation_status()` | Evidence for a retained-but-de-identified record |
**Options.** A: erasure overrides minimum retention (delete the records); simplest, but breaks accounting continuity and the 3-year floor. B (recommended): minimum retention is a floor erasure cannot lower for accountability records; satisfy erasure by irreversible removal of personal attribution fields while keeping the cost fields, the choice recorded per class in policy and reported as `surfaces_pending` until done. C: exempt the ledger from `DataSurface`, as audit records are; leaves personal attribution retained for the floor and needs the Product Owner to accept that exposure.
**Consequences of B.** Needs a definition of which fields are personal and a de-identification step that is itself auditable; affects ledger schema notes (attribution fields become removable, which tension the append-only rule); changes the capacity model only by reducing attribution bytes, not record count. **Unlocks:** SCALING §46.1 step M7, `security.md` Algorithm L, and the ledger/trace/checkpoint erasure behaviour. **Does not decide** any retention period, any deletion semantic, or legal compliance.

## Consolidated decision slate (reconciled 2026-12-21, Stage 4 continuation 4; none adopted; most consequential first)
Reconciliation note: the 24 register rows are not one per theme; several rows cluster under one decision (for example the CIN rows DP-1/2/4/7, one decision). Exact row ids are in the register (sections A to N). Nothing here is an approval.
1. **Retention versus erasure** (`CONTRA-RETENTION-ERASURE`): recommend option B (retention floor, irreversible removal of personal attribution); record above.
2. **Cache identity and namespace** (CIN): recommendation in the register, unchanged.
3. **Interface types and policy-level fields** (`PolicyOverride`, `ToolResultFilterPolicy`, `ToolCachePolicy`): decision table in `requirements-traceability.md`; unlocks `SOURCE-GAP-EXECPLAN-33`.
4. **Platform-wide revocation** (`INTF43-GOV-SCOPE`): platform-authority record with no tenant data, read-only to tenants; `interfaces.md` §43.
5. **Metric definitions that no source gives** (one decision unlocks 13 metrics and about 8 ledger fields): task boundary and "verified" qualifier for outcomes; business-transaction and workflow grouping dimension; overall ROI; a per-dimension quality result. Concept-level definitions already supported: successful outcome (PS OI-005) and Context ROI (PS OI-004).
6. **`max_regression_delta` and `min_task_success_rate` semantics** (`SOURCE-GAP-EVAL-06`): `eval.md` §20.1.
7. **Freshness as a binary constraint** (`QG-FRESHNESS-GATE`): `quality-gates.md`.
8. **Engineering Specification §36.3 patch revision** (`CONTRA-SPEC-SCALE-LABEL`): `requirements-traceability.md`.
9. Standing items at their recorded states: C-05, D-06, ADR-0005, Requests A and B, D-01 to D-04.
**Architect decisions taken in continuation 5 (no owner choice was needed; listed so the owner can override):** `ARCH46-CEC-ADMISSION`, `ARCH46-CAR-OUTCOMES` and the five `OBS-EVENT-COVERAGE` contract decisions are resolved in the repository (`bb17568`, `250d285`, `7603b39`). Derived rules the owner may want to see: the CEC check order and `REFUSED` outcome (`architecture.md` 46.2.7); the event payload privacy rule for free-text keys and the `AuditRecord.action` code list (`interfaces.md` 23.5 E-2, E-4); the assignment of non-durable events to the `LOG` data surface. Erasure versus minimum retention is not decided by them and stays decision 5 above. Still optional, owner's call: a checkpoint before non-idempotent actions. **Architect decisions taken in continuation 8 (derived; owner may override):** `CACHESTRAT-03` (APPLICATION added to the cache write enum; `hit_type` is the match method); `WVM-ORDER-AUTH` (step order carries no authorization meaning; authorization is checked per step at dispatch; a sequence-bound approval would be a new owner requirement); `ESM-TIMEOUT-LIFECYCLE` (five timeout classes; an execution deadline suspends with substate `TIMED_OUT`, `EXPIRED` only after the checkpoint lapses); substates `AWAITING_APPROVAL`, `SECURITY_EVENT` added to the state machine. `EvaluationComparison.evidence` is a proposed member awaiting adoption. No new owner decision. **Closed this cycle by existing authority and Architect reading, not by an owner decision:** `ARCH46-DPE-SEC-RANGE`, `ARCH46-FAILSAFE-ROWS`.
