# EAIOC Architect Question Register — cache contract (S4-29)

**Status:** prepared 2026-12-22 (Stage 4 continuation 19, S4-29). Documentation only. Every question is **PREPARED — AWAITING ARCHITECT**. Nothing here is an answer, an approval or a decision, and no normative text changes until the Architect's design answer is recorded and the necessary Product Owner approval is separately obtained.

**ID convention.** The repository had no Architect-question ID namespace (checked: register, packet, report). This file defines `AQ-CACHE-NN` for questions about the cache contract; it does not reuse or alter any `D10-NN`, `DP-N`, `XG-NN`, `AUD-AN` or `SOURCE-GAP-*` identifier. Where a question belongs to an existing canonical row, the row is named; `AQ-CACHE-01` and `AQ-CACHE-02` had no row and were registered as new rows in the canonical register (section AC).

**Decision route (verified from the packet and the register).** The packet's cache decisions carry "Decision owner: Product Owner + Architect" (DP-1) and "Owner: Architect/PO" (DP-2). The Architect supplies the design answer; any change to the frozen architecture, interfaces or conventions, or to a Product Owner docket item, needs Product Owner approval by the packet's approval phrase. This file adopts no approval phrase and issues none.

**Labels.** SOURCE-STATED, DERIVED (a Stage 4 documentation edit, not owner-approved), INFERRED, PROPOSED, UNRESOLVED.

---

## AQ-CACHE-01 — T1.6 "Prompt Cache" identity, and `policy_version` handling for provider-native hits

**Question.** Does architecture T1.6 denote (a) the EAIOC-held exact-result cache, (b) the provider's prefix cache, (c) two named subtypes, or (d) another designed boundary? And, whichever it is, how does the `policy_version` comparison that the sources require "on every hit" apply to a provider-native hit without assuming EAIOC can inspect or invalidate provider-held state?

**Scope.** `architecture.md` §2, §11.4, §46.2.11, §47.5; `interfaces.md` §6, §23.2, §42.11; `conventions.md` §9.2; `cache-strategy.md` CACHE-001, CACHE-005, §17; edge cases and scenarios named below. Not the key or authorization contract (AQ-CACHE-05).

**Evidence (SOURCE-STATED unless marked).**
- Problem Statement §6.7 (mirrored in Engineering Specification §7.7 and `architecture.md` §11.4): purpose "avoid repeatedly processing identical cacheable prompt prefixes"; requirements include "Exact-match cache semantics by default" (the strongest source-stated item for an exact reading), "Provider-aware cache abstraction", "Permission-aware cache keys", "Model/version-aware cache keys", "Cache write/read accounting"; a note that providers' prefix caching exists and the implementation must stay provider-neutral.
- `architecture.md` §2 and the Engineering Specification's "no LLM call" table: T1.6 role is "Exact cache hit returns a prior result without any model call".
- Problem Statement §51.8(a), §51.9(c) and Engineering Specification §41.8, §41.9: "prompt cache" entries are invalidated on a scope-reducing permission change; a prompt cache hit after `policy_version` changed is re-fetched ("Policy version comparison on every hit").
- `architecture.md` §46.2.11: SRP inputs are cache hit events from T1.6, T1.7 and T3.3, detection "Prompt cache: `policy_version` comparison on every hit"; no provider-native hit event is listed. §47.5 HYBRID row: "T1.6/T1.7 caches".
- `interfaces.md` is itself inconsistent (found S4-29): lines 2536, 3315 and 3639 (the §22.2 fallback table, §31.1 latency table and §37.1 dependency table, DERIVED by Stage 4 continuation 11; the §23.2 event table says only "T1.6/T1.7 cache") label T1.6 "exact-reuse cache" (§22.2), "exact cache lookup" (§31.1) and "Prompt Cache (exact …)" over INTF-012 (§37.1); the §42.11 note (DERIVED, Stage 4 continuation 6) says "`EC-098` and `ES §41.9` name the prompt cache (`policy_version` on every hit), which is the `PROVIDER_NATIVE` type of `cache-strategy.md`". `CacheLookupResult.hit_type` is `EXACT | SEMANTIC | NONE` (§6.3), which `interfaces.md` line 1053 defines as the match method, not the cache type (so its lack of a provider-native value is not itself an inconsistency), while `StaleRejectionReason.cache_type` includes `PROVIDER_NATIVE` and no source says how a provider-native hit reaches `validate_cache_hit`; §6.5 says the provider adapter manages that type and "core treats as opaque"; §6.4's write enum omits it.
- `conventions.md` §9.2: separate rows "Exact cache" (Auth Yes, Freshness Yes) and "Prompt cache (provider-native)" (provider TTL, "Provider contract").
- `cache-strategy.md`: CACHE-001 (EXACT) cites ARCH §11.4 and states SRP re-checks `policy_version` on every hit; CACHE-005 (PROVIDER_NATIVE) states Revalidation N/A.
- Scenarios and edge cases: `SCN-POL-003` and `EC-027` describe an EAIOC-held prompt cache entry carrying `policy_version`, and `EC-028` (not those two) puts `policy_version` in the key minimum; `SCN-OPT-006`, `SCN-OPT-007` and `EC-141` treat "a provider-native prompt cache" / "a provider/prompt cache" as HYBRID and SRP-revalidated; `EC-125` applies version checks "uniformly across prompt cache, semantic cache, and tool-result cache"; `EC-098` tests "every cache type (T1.6, T1.7, T3.3)".
- Provider-held state: `EC-029` ("provider-native cache behavior is opaque to the Control Plane"; for RESTRICTED content disable provider-native caching and use Control Plane-managed caching), `EC-200`, `EC-201` (a provider session is an optimization, never a correctness dependency), `SCN-CMP-034` (EAIOC's lever is breakpoint placement, CE-005).

**Conflicting or incomplete.** The label "Prompt Cache" carries both a prefix-caching purpose and an exact-result role from the Problem Statement down; the interfaces document maps it to EXACT in one place and to PROVIDER_NATIVE in another; CACHE-001 and CACHE-005 cannot both be the "prompt cache" that SRP checks, and `SCN-OPT-007` contradicts CACHE-005's Revalidation cell.

**Known / derived / inferred / unresolved.** Known: the sources require a `policy_version` check on "prompt cache" hits and describe provider state as opaque. Derived: the two interface mappings above. INFERRED (not stated anywhere): a provider prefix cache is content-addressed, so the staleness EAIOC can cause is in the prefix content it sends, which suggests the check belongs on what EAIOC sends rather than on a provider hit. UNRESOLVED: T1.6's identity; whether SRP's input list should include a provider-native event; what `validate_cache_hit` can receive for a provider-native hit.

**Alternatives.**
- **A. T1.6 = EAIOC exact cache only; provider prefix caching is a separate capability.** Behavior: SRP's `policy_version` check applies to EXACT; PROVIDER_NATIVE gets no hit-time check, and EAIOC controls only what it sends (pre-dispatch). Contracts: revise the `interfaces.md` §42.11 note, `conventions.md` §9.2 labels, `SCN-OPT-006/007`, `EC-141` wording, `architecture.md` §47.5; CACHE-005 unchanged. Data model: none. Security: no provider-held state is claimed to be checked. Provider abstraction: kept. Failure mode: a policy change that does not alter the sent prefix leaves the provider cache unaffected, which is correct only if the sent content is the policy-bearing content.
- **B. T1.6 covers two named subtypes (EAIOC exact; provider prefix), each with its own SRP rule.** Adds a pre-dispatch `policy_version` stamp of the assembled prefix for the provider subtype. Contracts: new subtype identifiers in architecture and interfaces, an SRP input for the provider subtype, CACHE-005 Revalidation cell changed. Migration: moderate. Failure mode: a stamp EAIOC writes cannot prove what the provider holds.
- **C. T1.6 = provider prefix cache; the exact cache becomes a different component.** Highest churn (every T1.6 reference and event), and contradicts the §2 role.
- **PROPOSED (not adopted):** A with an explicit pre-dispatch rule for what EAIOC sends, because it matches the §2 role, the interface's `CacheLookupResult` shape and `EC-029`/`EC-200`; confidence MEDIUM.

**Downstream artifacts and rows.** `architecture.md` §11.4/§46.2.11/§47.5, `interfaces.md` §42.11 and §23.2, `conventions.md` §9.2, `cache-strategy.md` §17/CACHE-001/CACHE-005, `SCN-OPT-006/007`, `EC-141`. Canonical row: new `AQ-CACHE-01` (OPEN, Architect).

**Evidence needed to accept an answer.** An Architect ruling recorded in the architecture, then consistent labels in interfaces, conventions and cache-strategy, re-checked by a read of the cited entries.

---

## AQ-CACHE-02 — Serve-time authorization enforcement

**Question.** Which component calls `validate_cache_hit` and assembles `StaleCheckContext` at the serve decision, what bound (if any) applies to the serve-time window, and how does `permission_status = BLOCKED` map to a rejection reason?

**Evidence.** `EC-202`, `SCN-CMP-072` (re-check current authorization as the last step; the narrow race is "unavoidable"; compromised-response handling); `EC-108` (re-check on every reuse); `EC-204`, `SCN-CMP-080`, `SCN-OPT-001` (capture at serve, revalidate at application). Interface (DERIVED): `interfaces.md` §42.11 `validate_cache_hit(scope, hit, policy_version, current)`; `StaleCheckContext` "supplied by the caller from ESM, CVM, WVM and PRV; SRP reads no execution state itself", `permission_status` `VALID | SCOPE_REDUCED | BLOCKED`, captured at the serve decision; `StaleRejectionReason` has `PERMISSION_REDUCED` only; §42.8: `SCOPE_REDUCED` invalidates entries and lists `blocked_steps`, while `TOKEN_REVOKED` and any uncompletable revalidation return `BLOCKED`. A stale serve that still happens is logged as an `AuditRecord` (`action = CACHE_REUSE`, outcome `FAILURE`) and follow-on action is blocked through PRV.

**Known / unresolved.** Known: the capture point and the failure treatment. UNRESOLVED: the caller (the cache-serve path, a pipeline stage, or SRP pulling PRV); any bound on how old `permission_status` may be; the `BLOCKED` mapping; the meaning of "consequence-bearing follow-on action".

**Alternatives.** (1) Caller = the cache-serve path inside the cache layer; (2) caller = the T1.6/T1.7 pipeline stage; (3) SRP obtains PRV status itself (contradicts "SRP reads no execution state"). Window: (i) capture point only (current text); (ii) a maximum age of `permission_status`; (iii) per data classification. Mapping: (a) add a reason value, (b) reuse `PERMISSION_REDUCED`, (c) treat `BLOCKED` as non-serve with a separate event. Each changes `interfaces.md` §42.11 and the §5 paragraph of `cache-strategy.md`; (ii) and (iii) add a configurable value and need a default decision. Failure modes: (1)/(2) differ in whether a pipeline defect can skip the call; (ii) trades availability for tighter bounds.

**Rows.** New `AQ-CACHE-02` (OPEN, Architect). Related: `EC-202`, `SCN-CMP-072` (ledger rows).

---

## AQ-CACHE-03 — Cache residency representation

**Question.** Where is an entry's residency constraint or storage region recorded and enforced when `CacheEntry` has no residency field, and how do classification, reclassification, keys, invalidation and provider-managed caches relate to it?

**Evidence.** `CacheEntry` (`interfaces.md` §6.3) has `security_classification` and no residency field; `SensitivityClassificationResult.residency_constraint` (§43.2); `interfaces.md` §38 Q9 "How is cross-region data residency enforced at the cache layer?" with recommended default "Region-tagged cache namespace" (status not adopted); `architecture.md` §47.2.2 (routing and T1.6/T1.7 caching honor a declared constraint); `EC-168`, `EC-212`, `SCN-CMP-090` (sweep on residency change); `EC-170`; `EC-169` (retention per surface). Provider side: residency is a provider/model profile property chosen at routing (`SCN-TEN-004`, `SCN-CMP-062`).

**Alternatives.** (a) Region-tagged namespace (Q9 default; D10-05 DP-7 Option A): residency enters the key namespace, so a region change is a namespace change and the sweep is a namespace migration or eviction; depends on D10-01's namespace form. (b) A new `CacheEntry` field: a schema change (PROPOSED, not source-stated); enables a sweep by attribute, costs migration. (c) Derive from classification plus provider hint: no schema change, but the sweep cannot find non-compliant entries by attribute. Provider-native: out of EAIOC's reach except by not selecting a non-compliant provider or disabling the feature.

**Rows.** `AUD-A6` (PO), D10-05 DP-7.

---

## AQ-CACHE-04 — `DataSurface` coverage of cache types

**Question.** Is the seven-member `DataSurface` enum intentionally bounded to `CACHE_EXACT` and `CACHE_SEMANTIC` among caches, or incomplete for `TOOL_RESULT`, `EMBEDDING`, `APPLICATION`, `CONTEXT` and `PROVIDER_NATIVE`?

**Evidence.** `interfaces.md` §43.2 enum `{ CACHE_EXACT, CACHE_SEMANTIC, MEMORY, LEDGER, LOG, TRACE, CHECKPOINT }`; `EC-167` and `SCN-SEC-006` list the same seven (the "six" miscount was corrected in S4-28); Problem Statement SEC-013 ("every surface … including caches", as quoted in the packet); `cache-strategy.md` §15 requires propagation to all derived types; CACHE-005 and `interfaces.md` §6.5: provider-held state is outside EAIOC.

**Alternatives (the packet's DP-4).** A add surfaces or mapping by interface amendment; B keep the enum and document an explicit mapping (recommended in D10-06, confidence MEDIUM); C document the narrowing as a limitation. Affected: `interfaces.md` §43.2, `architecture.md` §47.2.2, `conventions.md` §13.5, `cache-strategy.md` §15, `security.md` §8/§26.

**Rows.** `XG-02` (PO), D10-06.

---

## AQ-CACHE-05 — Permission-aware key contract (semantic and exact)

**Question.** What is the intended canonical key contract and its relation to the hit-time check: does the semantic key carry `authorization_scope` and `data_classification`, does the exact key carry a permission dimension, or is authorization a hit-time check only?

**Evidence.** PS §6.7 requires "Permission-aware cache keys" for T1.6 and PS §6.8 only "Tenant/user authorization checks" for T1.7; `EC-031` Expected Behavior 1 puts `authorization_scope` and `data_classification` in the semantic key **and** Detection requires the hit-time check (same or fewer permissions); `EC-034` does both for tool results; `EC-078` makes the check always required; `EC-028` sets a key minimum of `tenant_id`, `organization_id`, content and `policy_version`; `cache-strategy.md` §4 puts authorization in the check and CACHE-001/CACHE-002 keys omit it (CACHE-003 includes `auth_context_hash`).

**Alternatives.** (a) Key plus check everywhere (EC-031/EC-034 form): narrower reuse, simpler revocation scoping, key churn on permission change; (b) check only (current §4): maximal reuse, depends on the check always running; (c) per-type rule (the register row's wording): key for TOOL_RESULT and T1.6, check for SEMANTIC. Interplay with AQ-CACHE-01: that question decides what T1.6 is; this one decides the key contract for whatever it is, so the two are separate decisions.

**Rows.** `XG-05` (PO), `EXECPLAN-52 / R-d` (PO), D10-05 DP-2 (depends on D10-01 for the namespace form).
