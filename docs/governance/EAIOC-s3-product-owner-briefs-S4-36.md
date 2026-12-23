# EAIOC S3 Product Owner Decision Briefs (P1, S3-P2) — S4-36

**S4-39 status update (2026-12-24):** the Product Owner approved P1 (with limitations) and S3-P2 (conditionally) on 2026-12-24; the canonical record is the section 'Product Owner decision record — S3 first slice: P1 and S3-P2' in `EAIOC-documentation-decision-packet-20261218.md`. Wording below that describes P1 or S3-P2 as pending, blank or awaiting the Product Owner records the proposal history and is superseded by that record; the approval limits there govern. Nothing else changes: Architect rulings are still awaiting a human, no unit is registered or authorized.

Evidence and draft briefs prepared for the Product Owner. **Nothing here is a decision; both approval fields are PENDING.** Analyst output verbatim (read-only, nothing run). It supplements `EAIOC-first-slice-decision-packets-S4-35.md`, which remains the canonical packet location; where this file corrects it (the decision record carries request content; the CLI cannot enable the stage) the correction is recorded in `EAIOC-s3-as-built-and-backlog-S4-36.md`.

---

# S4-36 evidence and decision briefs for Product Owner items P1 and S3-P2 (S3 slice)

Read-only analysis at HEAD 4b27ea8. Nothing was built, run or tested. Labels: SOURCE-STATED (quoted or located), DERIVED (direct consequence), INFERRED (my reading), PROPOSED (not approved), UNRESOLVED. Both approval fields are PENDING; nothing here decides for the Product Owner. Paths relative to repo root `D:\GenAI\Practice\Tok_Agent`; `CP` = `control_plane/src/main/java/com/eaioc/controlplane`.

## 0. Findings that sharpen or correct the S4-35 packet (read these first)

F1 (DERIVED, correction candidate). The design pack says the decision record "carries counts and status, never content" (design pack lines 9, 37 criterion 9). The record type does carry content: `DuplicateBlockDecision` has `originalText` and `appliedText` components (`CP/prompt_assembler/DuplicateBlockDecision.java` record header, lines 31-41) and `DuplicateBlockDecisionSink` Javadoc states "The decision carries the request's original and applied user text ... must treat it as request content" (`DuplicateBlockDecisionSink.java` lines 3-8). What never prints content is its `toString` (record, last method) and the `PROMPT_ASSEMBLED` log line (`PromptAssembler.java` ~lines 251-270). Acceptance criterion 9 should be restated as "log lines and toString carry no prompt text; the sink payload does and is tenant-scoped content".

F2 (SOURCE-STATED, matters for S3-P2). The CLI cannot enable the stage. `EaiocCli.java` lines 328-331 put `eaioc.optimization.duplicate-block-elimination.enabled=false` at highest property precedence ("a stray environment variable can neither select a provider nor enable dedup"), and `control_plane/CLI.md` line 212 says "no new optimization; duplicate-block removal stays off". `ControlPlaneConfiguration.java` lines 85-101 reads the property (default false) and builds `new PromptAssembler(new DuplicateBlockEliminator(), new JTokkitTokenCounter(), decisionSink.getIfAvailable())` only when true. So the opt-in exists only in the Spring composition root and tests (`DuplicateBlockActivationTest`, `DuplicateBlockIntegrationTest`, per S4-35 Appendix C), not in the operator-facing CLI. Making it reachable from the CLI would change an approved class (`EaiocCli`, REM-P0.6.C-05) and needs a registered unit (plan line 4847 says the stage itself is unregistered).

F3 (SOURCE-STATED). The CLI supplies no system or developer prompt (`CLI.md` line 211), so the eliminator's "protected text" reference list is empty on that path (`PromptAssembler.java` decide(), lines 209-215 build `protectedTexts` only from non-null `systemContext`/`developerContext`).

F4 (DERIVED). The decision is observable only through (a) the INFO `PROMPT_ASSEMBLED` log line fields `dedup_status`, `dedup_reason`, `dedup_tokens_before_local`, `dedup_tokens_after_local`, `dedup_counter`, and when applied `dedup_removed_blocks`, `dedup_tokens_saved` (`PromptAssembler.java` logAssembled, ~lines 251-270), (b) a WARN `PROMPT_OPTIMIZATION_FALLBACK` on `FAILED_OPEN`, and (c) an optional `DuplicateBlockDecisionSink` bean. `AssembledPrompt`, `ExecutionOutcome` and `CliReport` carry no dedup field (grep of `application/*.java` finds dedup only in `ControlPlaneConfiguration` and `EaiocCli`). The S4-35 design pack's phrase "operators observe the effect through the decision record" holds only if a sink bean or log collection exists; there is no durable audit sink (SOURCE-GAP-EXECPLAN-01/-35 open).

F5 (DERIVED). In the S3 stage itself tenant and organization are used only as labels: `decide()` writes `request.tenantId()`/`requestId()` into the decision record and the fallback log line (`PromptAssembler.java` lines 203-258); the eliminator and gate take only `(userText, protectedTexts)` and never see identity (`DuplicateBlockEliminator.apply(String, List<String>)`). Identity matters to S3 only through the surrounding central layer (section 1.4).

## 1. P1 — Is caller-asserted identity acceptable as an explicit limit of the first slice?

### 1.1 What "caller-asserted identity" means in this repository (SOURCE-STATED unless marked)

* Exact fields and types: `ControlPlaneRequest` is a Java record with `String tenantId` (line 36) and `String organizationId` (line 37), also `requestId`, `correlationId`, `agentId`, `sessionId` as plain strings (`CP/core/schemas/ControlPlaneRequest.java` lines 33-44).
* Where checked: only for presence. The compact constructor throws `MissingTenantIdException` for null or blank `tenantId` (lines 77-81) and `IllegalArgumentException` for blank `organizationId` (line 86) and other required fields. Nothing verifies that the claim is true.
* Where the claim is later compared: `PreExecutionBudgetGate` blocks `POLICY_TENANT_MISMATCH` when `req.tenantId()` differs from `policy.tenantId()` (`CP/policy/context_policy/PreExecutionBudgetGate.java` lines 81-84) — a comparison of two caller-supplied values. `CliConfiguration` requires the run file's `organizationId` to equal the policy file's (`CP/application/CliConfiguration.java` lines 144-145); the policy file is also operator-typed (`CLI.md` line 13-14: "`tenantId` and `organizationId` are labels you type. There is no authentication, authorization or tenant isolation. The policy file is not an enterprise policy authority"; line 117: "a consistency check, not authentication").
* Where the claim becomes a namespace: `CentralExecutionLayer.identityKey` = `len(tenant):tenant:requestId` (`CP/application/CentralExecutionLayer.java` lines 139-140) for the in-flight reservation (line 177), the ledger duplicate lookup `findExisting(request.tenantId(), request.requestId())` (line 206), the outcome (line 358) and log lines (lines 461-466). The ledger `entry_id` is `exec-v1:<len(tenant)>:<tenant>:<request>` (CLAUDE.md, REM-P0.1.B-03 record). So the claimed tenant is the ledger namespace.
* Declared honestly in code: `EaiocCli.java` class Javadoc, lines 25-27 "local development tool ... no authentication, no durable state, no tenant isolation".
* The sources require something else: `interfaces.md` §2.1 note (line 230) calls the request pair a "claimed pair" to be compared with a resolved scope produced from an authenticated `AuthenticationContext` "supplied as a separate input"; `architecture.md` §49.2 (lines 4065-4083 region) defines the pre-pipeline Trusted Identity and Tenant Scope Resolution, fail-closed, "Not an authorization decision", "Owner and implementation: not defined (SOURCE-GAP-EXECPLAN-46)"; `interfaces.md` §27.3 TS-1/TS-2/TS-8 (reject missing, unresolvable or unequal identity before content processing); §27.3 itself is labelled "PROPOSED CONTRACT ... implements nothing" and "nothing here is evidence that isolation is enforced anywhere"; `security.md` Algorithm A (line 509) and SC-017 (line 500) are PROPOSED METHODOLOGY.

### 1.2 Identity, authentication and authorization components: exist versus absent

| Item | State | Evidence |
|---|---|---|
| `AuthenticationContext`, `TenantIsolationContext` schemas | defined as data shapes only (`interfaces.md` §21.1 line 2402, §21.3 line 2444); no Java type | S4-35 Appendix B 1.1 (grep of `control_plane/src` finds only a comment at `PolicyBudgetEnforcer.java:25`); plan -46/-53 |
| Resolver / admission step (TS-1) | absent; no owner, component ID or carrier | `SOURCE-GAP-EXECPLAN-46`; `architecture.md` §49.2 |
| Authentication mechanism, credential format, token lifetime/revocation | undefined in every source | register rows 33 (SEC-AUD-01 threat model) and 34 (SEC-AUD-02 credential/identity lifecycle), both PO, with decision D10-03 pending (decision packet line 89, 114-118; recommendation Option A, confidence MEDIUM, not approved) |
| `SecurityContext` / `AuthorizationContext` | undefined types; HDR-7 (plan line 3091 region) lets TECH-009/011 accept caller-supplied pre-established evidence under a mandatory security condition | `SOURCE-GAP-EXECPLAN-43` |
| `AuthorizationService` (§21.2) | defined, not implemented | S4-35 Appendix B 2 |
| Platform security audit capability for unattributed events | undesigned; event types proposed, not registered | `interfaces.md` §27.4, §23.4; `SOURCE-GAP-EXECPLAN-49` |
| Tenant scope for caches and stores | decision D10-01 pending (recommendation Option B, not approved); D10-04 (platform-wide revocation/quarantine scope, row 75), D10-05, D10-06 pending | decision packet lines 87-92, 102-129 |
| Context-item identity creation and validation | DC-5 and N-5 open; EXE-P1.1.A unapproved, EXE-P1.1.B blocked by `SOURCE-GAP-EXECPLAN-45` (criterion 2 NOT SATISFIED) | plan 19.2.11-19.2.13; CLAUDE.md |
| What does exist | presence checks; tenant-first ledger/reservation keys; policy-versus-request tenant string equality; tenant-scoped logging | sections 1.1 |

### 1.3 What P1 actually concerns — one question or several?

DERIVED: P1 as worded bundles at least four distinct questions, and S3 touches them very unequally.

1. Attribution: whose ledger entry, reservation and log line a request lands in. Caller-asserted labels mean attribution is only as truthful as the caller.
2. Tenant selection: which tenant's policy is applied. In the CLI the policy comes from a local file naming the same labels; the gate checks only equality (section 1.1).
3. Authorization: what the caller may access or execute. Not decided by any current component; the central layer's gate ALLOW is "a budget decision only and never an authorization decision (SEC-011)" (S4-34 recommendation, H6, line 102). Neither S3 nor any candidate delivers it.
4. Isolation of data across tenants (cache, memory, context items, TS-3..TS-7). Not exercised by S3: no cache, no memory, no items, no cross-request state (design pack section 4, line 33; Appendix C S3 row 5).

For S3 specifically (DERIVED from sections 0 F5 and 1.1): the dedup stage does not use tenant or organization to decide anything. A spoofed tenant would achieve the following, and only the following, on the S3 path:

* Ledger attribution: the entry is stored under `exec-v1:<claimed tenant>:<request id>`. A caller claiming tenant T gets its cost entry recorded as T's. Entries are `verified=false` for real inputs (CLAUDE.md, REM-P0.1.B-04), so no verified savings or cost could be misattributed, but the record itself is misattributed. The ledger is in memory and process-lifetime (REM-P0.1.B-03 limitations).
* Budget-gate policy lookup: the policy is supplied by the caller in `ExecutionCommand` (`CP/application/ExecutionCommand.java` lines 26-34); the gate only checks the supplied policy's tenant equals the claimed tenant. A caller can therefore supply a self-written policy for any tenant label; there is no store from which a tenant's policy is fetched, so no other tenant's policy can be read (INFERRED from absence of a policy store, `SOURCE-GAP-EXECPLAN-32`). For S3 the slice declares no cost cap or input limit, so the policy contributes little.
* Request-id reservation collisions (squatting): the reservation and consumption key is (claimed tenant, request id). A caller that claims tenant T and guesses or reuses a request id can consume that id in T's namespace, causing a later legitimate T request with the same id to be `REJECTED_DUPLICATE` (permanent consumption, Q9 consequence; CLAUDE.md REM-P0.6.C-01; `CentralExecutionLayer.java` lines 76-102 Javadoc). Request ids are caller-chosen strings. Process-local only; restart clears the tombstone. This is a denial-of-service/attribution concern, not data disclosure (DERIVED).
* Audit attribution: log lines, the outcome and the decision record carry the claimed tenant and request id (`PromptAssembler.java` lines 203-258; `CentralExecutionLayer.java` lines 461-466). There is no durable audit sink; TS-9 requires unattributed or mismatched events to go only to a platform audit capability and never to the claimed tenant's stream. The current code logs the claimed values and has no such destination (`SOURCE-GAP-EXECPLAN-49`). DERIVED: log-based attribution in S3 is untrusted by construction.
* Sink payload exposure: the optional `DuplicateBlockDecisionSink` receives original and applied user text keyed by the claimed tenant (F1). An unscoped or shared sink implementation could mix tenants; the interface only states a duty ("must treat it as request content, scoped by tenantId/requestId", `DuplicateBlockDecisionSink.java` lines 3-8). No sink implementation exists in `control_plane` (INFERRED from the grep above: only `ObjectProvider.getIfAvailable`).
* What a spoofed tenant cannot achieve in S3 (DERIVED): reading another tenant's content or cache entries (none exist), changing another tenant's ledger entries (writer is append-only and rejects a duplicate key; `ExecutionLedgerWriter`, REM-P0.1.B-03), or causing the dedup stage to compare content across tenants (it has one input text).

### 1.4 Threat and misuse cases (all DERIVED from the above; no threat model exists, row 33, so this list is not measured against a baseline)

| Case | In S3 as built | Exposure |
|---|---|---|
| Spoofing a tenant/organization label | any caller that can build the record can claim any pair | attribution and ledger namespace only; no data read path |
| Cross-tenant access | no cross-tenant read exists in the path; cross-tenant comparison does not occur in the eliminator | low for S3; becomes real if a cache, memory or `ContextItem[]` (canonical T1.10, TS-5) is added |
| Confused deputy | the control plane calls a provider using one configured credential set regardless of claimed tenant (CLI: provider and key from the local run configuration; `CLI.md` line 15 warns a real endpoint "can cost money"); a spoofing caller spends the operator's credit under another label | cost attributed to the wrong tenant; spend limits are not tenant-enforced (no cost cap in the slice by design) |
| Audit attribution | records name the claimed tenant; mismatch events have no platform destination (TS-9, §27.4, `-49`) | forensic value of S3 logs is low; the slice cannot support an audit claim |
| Request-id squatting | caller-chosen ids consumed per claimed tenant; permanent in-process consumption | denial-of-service against one (tenant, id) pair; restart clears it |
| Sink or log leakage of content | decision record holds original/applied text (F1) | depends on a sink that does not yet exist; logs carry no content |
| Intentional-repetition removal | exact duplicates cannot be distinguished from emphasis or counting (eliminator Javadoc) | a quality risk, not an identity risk; default-off opt-in mitigates; belongs to S3-P2/S3-A4 |

### 1.5 Viable alternatives supported by existing architecture (PROPOSED; none approved)

(a) Accept caller-asserted identity as a labelled first-slice limit, and confine the slice to a trusted local or test harness (S4-34 recommendation section 2 "Security" row and the S4-35 packet's alternative (a); Appendix B Alternative C, line 287). Possible: the S3 demo and tests exactly as built (`DuplicateBlockIntegrationTest`), an offline fixture run, a documented before/after local token comparison. Stays blocked: any claim of tenant isolation, authentication or authorization; multi-tenant use; any audit-grade attribution; TS-1..TS-9 conformance (all unimplemented anyway); any shared or internet-facing deployment. Supports the CLI wording that already exists ("labels you type"), so it is consistent with existing disclosures.
(b) Require an already-authenticated identity supplied by an upstream gateway under a documented trust assertion (Appendix B Alternative B, lines 280-285). TS-1 literally says the authenticated context is "supplied as a separate input", so this is not contradicted by the source; but no source defines a gateway concept (INFERRED, Appendix B), the trust assertion would be a Product Owner security decision, and if the "gateway-asserted" value is itself caller-supplied it adds only one more comparison against a caller-supplied value. Changes approved classes (`CentralExecutionLayer`, `ExecutionCommand`, `ControlPlaneConfiguration`; per Appendix B 3.3/3.4). Possible after it: a documented deployment boundary where an operator vouches for the pair; it still does not authenticate anything inside EAIOC and still has no platform audit destination. Stays blocked: D10-03 (what "authenticated" means), `-46` carrier/owner.
(c) Defer S3 until trusted identity exists (the S4-34 P1-decline path and S2): the next package becomes the trusted-identity decision set (Appendix B 3.5; packet lines 36-38: -46, -43, D10-03, rows 33/34, alternatives A injected resolver port with deterministic fixture, B gateway assertion, C document the limit). Possible: a real isolation story later. Stays blocked: every candidate slice meanwhile (S4-34 line 9, 84); S2 itself cannot be bounded by analysis (Appendix B 5 verdict: not design-ready, 3 MISSING items).
(d) INFERRED, narrower variant of (a): (a) plus a hard statement in the slice that the sink and log output are unscoped local artefacts, and that no sink implementation ships with the slice. Needs no new source; reduces exposure from F1.

### 1.6 Recommendation (PROPOSED, confidence medium; the owner decides)

Option (a), with the (d) addition, for S3 only. Reasoning (DERIVED): the stage has no cross-request state and no identity-dependent decision, so the unmet requirement (TS-1) cannot make S3's behaviour wrong; it only limits what S3 may claim. If any slice must make a tenant, isolation or audit claim, choose (c). The slice statement must say: tenant and organization are caller-supplied labels; no authentication, authorization, isolation or attributable audit is claimed; local-development grade (same wording as `CLI.md` lines 13-14 and `EaiocCli.java` lines 25-27).

### 1.7 Consequences

* Accept (a): unblocks S3 design readiness on the identity axis; S3-A3 (does TS-5 bind a user-text-only stage) remains an Architect question; a Product Owner acceptance is a scope limit, not a security finding closed — rows 33/34/43/75, D10-01/03/04, `-43`, `-46`, `-49` stay open; no register row moves. Reversible: yes.
* Reject: no first slice is ready; next package is the trusted-identity decision set (packet lines 36-38). No code consequence now.
* Defer: same practical effect as reject for S3 until D10-03 and `-46` are decided; S3 cannot be called design-ready (design pack line 62).
* Implementation impact: accept (a) none (documentation of the limit; the CLI and `ControlPlaneRequest` already disclose it); (b) edits to approved classes plus tests and a plan unit; (c) a new multi-class admission step per Appendix B 3.3.
* Security impact: accept (a) leaves attribution, ledger namespace, request-id reservation and log attribution untrusted; exposure bounded by "trusted local or test harness" use; no claim may exceed that.
* Follow-on decisions: S3-A3 (Architect); whether a sink implementation may ship (it would be content-bearing); D10-03 and `-46` for any later claim; whether the slice statement wording is adopted verbatim.
* Evidence required to close: the owner's recorded answer only (packet line 10). No evidence in the repository can prove identity trust.

**Approval field (P1): PENDING.**

## 2. S3-P2 — Is an interim, default-off, token-count-only optimization an acceptable first working capability?

### 2.1 What "token-count-only" would and would not do

Defined from code and sources (SOURCE-STATED / DERIVED); the label "token-count-only" is the packet's, not a source term.

It may transform: exact duplicate blocks inside the user-input text only. A block is a run of non-blank lines (fenced code regions are one block); eligible if at least 40 characters (`MIN_BLOCK_CHARS`, `DuplicateBlockEliminator.java` lines 33-45 of the Javadoc and constant); removed only if its comparison key (case-sensitive, structure and indentation preserved, only line-ending style and trailing whitespace ignored) equals an earlier user block or an earlier block of protected text; first occurrence kept; if the whole input would vanish, input is returned unchanged. Protected text (system and developer context) is never modified, only used as comparison reference (Javadoc; root rule 6; TECH-004 Security row, `optimization-catalog.md` line 229 region).

It measures: a local token count of the user text before and after, by the Sanitizer's own tokenizer `JTOKKIT_CL100K_BASE` version `1.1.0` (`CP/pipeline/t1_context/sanitizer/JTokkitTokenCounter.java` lines 8, 24; `ControlPlaneConfiguration.java` line 100 injects `new JTokkitTokenCounter()`). The change is applied only if the counter identity equals the sanitizer's (`REJECTED_COUNTER_MISMATCH` otherwise), the structural gate passes, and after < before (`PromptAssembler.java` lines 203-232). The count is "local token estimates only: never provider-billed and not a net saving (the eliminator's own overhead is not measured here)" (Javadoc, `PromptAssembler.java` ~lines 196-201). Whether this tokenizer matches the provider's is not established (Request B: no approved production tokenizer; CLAUDE.md REM-P0.4.B-01 record).

It would not do (SOURCE-STATED unless marked):
* No semantic-equivalence claim: the gate is structural, "not a semantic-equivalence claim" (`DuplicateBlockQualityGate.java` Javadoc lines 8-18).
* No verified saving claim: ledger entries are `verified=false` for real inputs (only 10 of 58 members evidenceable, CLAUDE.md REM-P0.1.B-04); root rule 5 and `conventions.md` line 1136 ("Never report an optimization as successful if savings are unverified"). Net Savings (avoided cost minus optimization overhead) is not implemented (Appendix C S3 row 2: no hit in `src/main`). The 5-40 percent figure in TECH-004 (`optimization-catalog.md` Expected Benefit row) is an "architecture-stated estimate with no cited source ... unvalidated, a validation target only" (also root rule 7, `conventions.md` line 1360); it must not appear as an expected result.
* No near-duplicate (EC-016) or version-aware (EC-017) handling; no CVM `context_version` increment; no `ReversibilityRecord` (the decision keeps the original text instead; `DuplicateBlockDecision` Javadoc says unit-local, not INTF-007 `DeduplicationResult`).
* No cross-request, cross-tenant or cache behaviour; no `ContextItem[]`; no canonical T1.10 (plan line 4847; eliminator Javadoc "interim and non-canonical").

Default-off and enabling (SOURCE-STATED): `eaioc.optimization.duplicate-block-elimination.enabled` default `false` (`ControlPlaneConfiguration.java` line 93); disabled path returns a plain `new PromptAssembler()` (lines 95-97). Enabled today only via Spring property in the composition root or tests. Not enableable from the CLI: forced false (`EaiocCli.java` lines 328-331; `CLI.md` line 212) — see F2. Enabling it in the CLI is a change to an approved class and needs a registered unit and explicit `Execute` (plan line 4847: unregistered work; this document authorizes nothing).

Fail-open (SOURCE-STATED): any `RuntimeException` gives `FAILED_OPEN`, original text and count, WARN log (`PromptAssembler.java` lines 233-258 region); a sink exception is logged and ignored (lines 147-154). Per root rule 2 and AC-016 "Every optimization must have a fallback" (Engineering Spec line 2285); SEC-001 "No optimization may bypass system/developer security instructions" (line 2060). DERIVED: the stage never rejects an admitted request.

How operators see the effect: section 0 F4 — log fields `dedup_*` on the INFO `PROMPT_ASSEMBLED` line (stderr under the CLI conventions), the `PROMPT_OPTIMIZATION_FALLBACK` WARN, and an optional sink. Not in the `ExecutionOutcome`, CLI report or ledger. No durable record.

Quality-gate position (relevant to Architect S3-A2, not decided here): `quality-gates.md` line 505-508 and §13 table (line 730 area) say every optimization has an individual checkpoint and "Context optimization (pruning, dedup ...)" requires per-optimization validation; QG-006 (semantic equivalence, lines 245-258) needs calibrated judge evidence and is probabilistic. The structural gate is deterministic and is not QG-006. Whether it suffices for exact blocks is S3-A2, an Architect ruling; the PO question here is only whether to accept the interim, disclosed limit.

### 2.2 Options (PROPOSED)

Option (a) accept a default-off, explicitly scoped token-count-only slice, with the limits above stated in the slice statement and with cost caps and input limits excluded so Requests A and B do not trigger (design pack section 3; S4-34 conditions). Enables: an offline-demonstrable, fail-open optimization with recorded decision and local before/after counts; the first real exercise of "decide, gate, fall back". Stays blocked: any claim of saved cost or preserved meaning; CLI-based demo unless a unit is registered; canonical T1.10; durable audit.
Option (b) defer until the canonical T1.10 on `ContextItem[]` exists (blocked by `SOURCE-GAP-EXECPLAN-45`, EXE-P1.1.A unapproved, EXE-P1.1.B blocked, DC-5/N-5 open). Enables: first capability matches INTF-007 and TS-5 and is version-aware. Stays blocked: any working capability for an unbounded time; no S3 design readiness.
Option (c) defer until quality and evaluation semantics exist (QG-006 calibration, VCL, `eval.md` EL modules; `SOURCE-GAP-QUALGATE-01/02` narrowed but open). Enables: a quality-validated claim. Stays blocked: S3 (and any optimization slice) indefinitely; this repository has zero local benchmark evidence (CLAUDE.md, ADR note), so the evidence has no local source.
Option (d) INFERRED, source-supported: choose S1 (governed no-op) instead. Needs a deciding component that does not exist (OI-001/OI-002; S4-34 H1; packet S3-P2 alternative (c)). Not a decision about S3's acceptability.
Option (e) INFERRED: accept (a) but additionally require, as a condition rather than a prerequisite, a PO-authorized separate measurement run before any statement of benefit. The packet already notes this as a separate authorization, not authorized (packet line 15). It does not change the slice; it only prevents "5-40 percent" being quoted.

### 2.3 Evidence required to accept the interim approach (checklist; the owner decides sufficiency)

1. Slice statement text that contains the limits: no verified saving, no semantic equivalence, no isolation or authentication claim, interim and non-canonical, default-off, user-text-only, not T1.10/INTF-007.
2. P1 answered (section 1) and S3-A3 and S3-A2 Architect answers recorded, otherwise the readiness checklist items 4 and 6 stay NOT MET/PARTIAL (design pack lines 54, 56).
3. A decision on how the opt-in is exposed: composition-root property only (as built), or a registered unit to expose it in the CLI (F2). Without it, the "operator-facing demo" cannot use the CLI.
4. A decision on how the effect is made observable: logs only (as built) or a registered sink, noting F1 (content in the sink payload).
5. Re-review of plan line 4847's "final Reviewer-requested edits NOT re-reviewed", and a fresh run of the four test classes (not run in S4-34/S4-35; nothing in this analysis was run).
6. Correction of design pack criterion 9 per F1.
7. A registered `EXE-*`/`REM-*` unit and explicit `Execute` for any change or promotion of the stage (design pack line 60: NOT MET).

### 2.4 Recommendation (PROPOSED, confidence medium-low; the owner decides)

Option (a), with option (e)'s condition recorded and with F1 and F2 resolved as documentation or scope items first. Reasoning (DERIVED): the stage exists, is wired, is default-off, fails open, makes no semantic or cost claim, and needs no further code; its weakness is value (token reduction only, which is what the product is meant to go beyond; S4-34 comparison) and unvalidated benefit, which the slice statement can disclose without inventing a number. Confidence is medium-low because (i) the CLI cannot enable it, (ii) the decision record's content-bearing payload and observation path are undecided, (iii) it does not exercise the product's central thesis.

### 2.5 Consequences

* Accept (a): S3 becomes conditionally design-ready subject to S3-A1..A4 and P1; no register row moves; no gap closes; the stage stays interim, non-canonical, unregistered until a unit is registered. Reversible: yes (disable by property; nothing persisted).
* Decline or defer: S3 stays an unregistered interim stage; the first slice moves to (b), (c) or S2; effort already spent is not lost but is not claimed (packet line 15).
* Implementation impact: accept (a) as built needs none for the stage; exposing it in the CLI, adding a sink or a decision field in the outcome changes approved classes (`EaiocCli`, `CliReport`, `ExecutionOutcome`, tests that pin package contents per Appendix B 3.3) and needs a registered unit.
* Security impact: accept (a) adds no authorization or tenant surface; it adds one content-bearing payload type (F1) and a risk of removing intentional repetition (default-off, exact-match only). Protected text is never modified (SEC-001 satisfied structurally per Javadoc; not independently tested by me).
* Follow-on decisions: S3-A1 (re-shape onto INTF-007 later), S3-A2 (structural gate sufficiency, QG-006), S3-A3 (TS-5 applicability), S3-A4 (EC-016/EC-017/SCN-OPT-001 scope), whether to authorize a measurement run, CLI exposure, sink policy.

**Approval field (S3-P2): PENDING.**

## 3. P3 (S1/S4 only, for completeness)

Not a blocker for S3 but touches request-id squatting (section 1.3): the operator exception in `CentralExecutionLayer` Javadoc leaves a definitely-not-executed provider failure resubmittable and consumes the id for an unclassified failure; a restart clears the in-process tombstone (packet line 18; `CentralExecutionLayer.java` lines 76-102).

## 4. Limits and unverified items

* No code, test or build was run; class contents are from reads of Javadoc, constructors and the listed line ranges. Line numbers for `PromptAssembler.java` are approximate where marked with "~" or "region".
* `DuplicateBlockActivationTest`, `DuplicateBlockIntegrationTest` content was not re-read here; their roles are taken from S4-35 Appendix C.
* No threat model exists (row 33), so section 1.4 is derived only from interface documents and code, not from a baseline.
* The claim that no `DuplicateBlockDecisionSink` implementation exists is from `ControlPlaneConfiguration.java` lines 93-101 (optional bean) and the file listing of `CP/prompt_assembler`; a test double may exist in `src/test` (not checked).
* Plan line 4847 (the only plan record of the stage) was read; the exact statement of "operator-directed" authorization beyond that line was not located.
