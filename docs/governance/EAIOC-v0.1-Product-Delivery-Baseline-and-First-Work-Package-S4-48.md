# EAIOC v0.1 — Product Delivery Baseline and First Work Package (S4-48)

**A delivery decision aid. It authorizes nothing.** v0.1 scope is **PROPOSED**; the first unit is **PROPOSED — UNREGISTERED — NOT EXECUTED**. No identifier is registered or reserved. Date 2026-12-28. Read-only source and record inspection; nothing was run, built, called or spent.

## 1. Objective and v0.1 boundary

**Product Owner objective:** complete EAIOC once as a genuinely working, repeatable, verifiable, bounded, **non-production** product. **Target:** the already-recorded roadmap milestone *Single-Provider End-to-End Vertical Slice* (plan v1.1.61 §18.14.12), unchanged — no competing milestone.

**Journey:** application request → admission / policy / security validation → existing optimization controls and prompt assembly → one explicitly selected provider path → output controls → verified result, provenance-backed usage and audit evidence.

**Release rule (Product Owner):** an issue blocks v0.1 only if a v0.1 acceptance criterion needs it, it protects security or correctness on the selected path, or an applicable authoritative decision imposes it; a conditional issue blocks only when its feature or path is selected; everything else is deferred with a truthful limitation.

**In scope (v0.1):** one in-process application boundary; existing policy, gate, assembly, output controls and ledger; one provider (Anthropic) behind the provider-neutral port; truthful usage/accounting provenance; structured audit evidence; deterministic automated tests (Tier A) and one operator-run real-provider demonstration (Tier B, only after separate authorization).
**Out of scope:** multi-provider routing, new optimization techniques, agents, REST/CLI/listener/package, authenticated identity, production tenancy/HA/billing, hard cost or input limits, a certified tokenizer, durable audit, full closure of the 107 documentation rows. Deferral means *disabled or reported unavailable*, never "pretend it works".

## 2. Provenance

Repo `D:/GenAI/Practice/Tok_Agent`, branch `main`, `HEAD = origin/main = 9e595996f2a0b762d2e872edfce8693a32cbecdf` (verified, tree clean), plan v1.1.61. Reused records (not repeated): S4-45 (Continuation 35 entry and plan §18.14.12), S4-46 package `0cfb1d2`, S4-47 supplement `aefb462`. Code facts below are from source reading at this HEAD; the last recorded full-suite result is 884 run / 0 failures / 0 errors / 3 skipped (plan §18.14.11, `REM-P0.5.B-01`), **not re-run here**.

## 3. Path decision — an independent path exists

**Conclusion: `PATH AVAILABLE SUBJECT TO SPECIFIC APPROVALS`** (named in §10). Facts separated from inference.

**Facts (SOURCE-STATED / VERIFIED FROM ARTIFACT).**
1. The CLI is a thin adapter. `CentralExecutionLayer.execute(ExecutionCommand)` (`application/CentralExecutionLayer.java:168`) is a public method on a Spring bean registered by `ControlPlaneConfiguration` and imported by `EaiocApplication` (no web starter, no endpoint). It is "the only production call site" of `ExecutionPort.invoke` (plan §18.14.12).
2. A **non-CLI, in-process consumer already exists in the test tree:** `RealProviderDemo` boots `EaiocApplication` in an `AnnotationConfigApplicationContext`, registers its own `ExecutionPort` bean (`AnthropicMessagesExecutionPort.withJdkTransport(config, observer)`), an `AssemblyOverhead` and a `PricingSource`, and calls `CentralExecutionLayer.execute`. It is billable, skipped unless `-Deaioc.demo=true`, and per its own guide has **never been run against the real provider** (`RealProviderExecution.md`: "NOT run against the real provider"). `RealProviderAdapterIntegrationTest` drives the same composition root through the real adapter and a `127.0.0.1` loopback server (fake key).
3. **Master Plan v0.5 text** (file `…_v0.5_PROPOSED.md`): §10.3 (l.686, labelled `PLAN PROPOSAL`): "treat the CLI and packaged application as not accepted. Do not use it as acceptance evidence for a milestone, and do not extend it, until D-37 to D-40 are decided. **Work that does not depend on the CLI is not blocked by C-05.**" §15.3 (l.1332): D-37 to D-40 block "Specific work: C-05 acceptance, CAP-012 and any CLI extension." CAP-012 is "Local CLI and packaged jar" (l.1603). MS-01's exit excludes CAP-012 only (l.883).
4. **Plan §18.14.12** lists the C-05 pending state as blocker (a) because the existing path was the S4-45 candidate acceptance evidence — i.e. it concerns *that* path, and says no unit is registered or authorized.
5. **C-05-owned files** (V2 Inventory B, S4-47-verified list): `EaiocCli`, `CliConfiguration`, `CliReport`, `ControlPlaneConfiguration` (its `eaioc.provider` port bean), `ProviderFactory`, `ProviderSelectionException`, `AnthropicProviderFactory`, the `ServiceLoader` registration, `eaioc-cli-logback.xml`, `pom.xml` packaging, `CLI.md`, `examples/cli/*`, the `Cli*`/`PackagedCliIT`/`ProviderSelectionTest`/`ServiceRegistrationTest` tests.

**Inference (not explicit text).** (a) Using `CentralExecutionLayer` or the Anthropic adapter is **not** "extending the CLI/package": the restriction names the CLI/package and CAP-012. (b) The §10.3 containment is labelled `PLAN PROPOSAL` and its force through MPD-01's adoption is UNRESOLVED (S4-46 §3); this path respects it anyway, so the question need not be resolved. (c) The adapter and `CentralExecutionLayer` pre-date C-05 (2026-11-27/28), but `ControlPlaneConfiguration` and the factory/registration files were changed by C-05; **to avoid any reading that v0.1 extends C-05, the path must not depend on, modify, or rely on the C-05-owned files above.**

**Recommended path (A1).** A consuming Java application — in v0.1, a dedicated non-CLI harness — boots the composition root (`EaiocApplication` context), **registers its own `ExecutionPort` bean programmatically** (as `RealProviderDemo` does; it does not use `eaioc.provider` / `ProviderFactory`), supplies `AssemblyOverhead`, optional `PricingSource` and a resolved `OptimizationPolicy`, and calls `CentralExecutionLayer.execute(ExecutionCommand)`; the result is `ExecutionOutcome`. Boundary status: an **in-process Java call, explicitly not a public/REST API** (as the class Javadoc already says). No new facade is created.
**Fallback (A2).** Same, but the harness constructs the beans with a plain `AnnotationConfigApplicationContext` and a deterministic `ScriptedExecutionPort` — Tier A only; it proves wiring, not the real provider.

**Restrictions on A1/A2:** no use or re-run of `PackagedCliIT`/packaged jar/`EaiocCli` as v0.1 evidence; no edit to C-05-owned files; no `ProviderFactory`/`eaioc.provider` dependency; no REST, listener or new CLI. If the Product Owner wants property-driven provider selection in v0.1, that uses C-05-owned code and needs a **named clarification** (it is not assumed permitted).

**Approvals still required before use** (nothing is blocked by D-38/D-40 text): (i) execution authorization for the milestone and any unit; (ii) a decision confirming the existing adapter as the one selected provider path for v0.1 — plan §18.14.9 states a later unit "does not retroactively approve the adapter's original introduction" and the plan records the adapter as operator-directed, unregistered work ("recording is not approval", plan l.2860) — this is a disclosed non-approval, not a prohibition; (iii) for Tier B only: credential use, network call, spend limit and model id, each explicit. `ADR-0005` is **not** an approval dependency for one adapter (Master Plan v0.5: needed "before a second adapter"; "now material because one adapter ships"); its `PROPOSED` status stays unchanged.

## 4. Architecture reuse map

| Stage | Reused component (current code) | Note |
|---|---|---|
| Entry point | `CentralExecutionLayer.execute(ExecutionCommand)` (in-process) | `ExecutionCommand` is unit-local, "not a public API"; caller supplies provider id, model id, timeout, resolved policy, output schema |
| Composition root | `EaiocApplication` + `ControlPlaneConfiguration` (no scanning, no web) | Unmodified; overrides via beans |
| Admission / policy / security | duplicate and in-flight check; provider-present check; `Sanitizer`; `PreExecutionBudgetGate` (pre- and post-assembly); `PolicyBudgetEnforcer` | Null/expired/invalid policy BLOCKs; `ALLOW` is a budget decision, not authorization; missing pricing/tokenizer/overhead fails closed |
| Optimization / assembly | `PromptAssembler` (duplicate-block stage opt-in, default off; `bypass_optimization` honored first) | Security-classified text not an input to removal |
| Provider port / adapter | `ExecutionPort` (provider-neutral); `AnthropicMessagesExecutionPort` | Vendor wire format confined to `providers/adapters/anthropic`; `ProviderIndependenceBoundaryTest` guards core |
| Output controls | `OutputController` (schema then length) | Provider truncation surfaced separately (`providerOutputTruncated`) |
| Usage / ledger / audit | `ExecutionEntryProducer` → `ExecutionLedgerWriter` → `CostLedgerStore`; `Measurement.Provenance` (`DIRECTLY_MEASURED`/`DERIVED`/`ESTIMATED`/`NOT_MEASURED`); `CostReconciler`; log lines per component | Every real-input entry is `verified=false` (10 of 58 members evidenceable) |

## 5. Release-blocker matrix (listed items only)

| Item | Evidence (this task) | Classification | Impact / action |
|---|---|---|---|
| C-05 / D-38 / D-40 | §3 facts 3–5 | **Not blocking the independent path.** Remains separate. | Do not decide D-38/D-40. Keep v0.1 evidence free of C-05 artifacts |
| Adapter provenance + `ADR-0005` | plan l.2165 and l.2860; ADR index `PROPOSED`; Master Plan ADR table | **GOVERNANCE DECISION REQUIRED** (one confirmation, §10) for provenance; `ADR-0005` itself **DEFERRED** (second adapter) | No ADR change |
| P2-1 provider request ID | S4-47: observer tested at port level; production factory builds observer-less; `ExecutionResult`/`ExecutionOutcome` carry no provider id | **DEFERRED** for v0.1 core; **CONDITIONAL** on Tier B if the harness lacks the observer | A1 uses `withJdkTransport(config, observer)` (demo precedent), so the id is captured as evidence on that path without touching C-05 files. Factory wiring fix stays deferred (C-05-owned) |
| P2-2 unmeasured usage shown as zero | S4-46 §5; `LedgerObservability.java:61-63` unchanged; `ProducedEntry.fieldProvenance()` available | **MUST FIX BEFORE V0.1** (narrow: audit trail only) | Truthfulness criterion; provenance already exists, only the audit line lacks it; fix is the first unit |
| P3-3 default max tokens | S4-47 carried: adapter honors default when request has no cap | **DEFERRED** | Not on the selected path unless the command omits a cap; harness sets an explicit cap or documents it |
| Request A — currency / cost caps | `PreExecutionBudgetGate`: a non-null `max_cost_per_request` BLOCKs; never assumed USD | **DEFERRED** (v0.1 enforces no monetary cap) | v0.1 requests carry no cost cap; no unsupported value exposed |
| Request B — tokenizer | tokenizer defaults to `none`; any hard cost/input limit fails closed; operator-declared `AssemblyOverhead` is required (no sourced figure) | **CONDITIONAL** — only if hard limits are selected (not selected) | The overhead is an operator declaration, labelled as such; no certification claimed |
| D-34 pricing freshness / cost provenance | demo reports cost `NOT MEASURED` without operator pricing; entries never `verified=true` | **CONDITIONAL** — only if the operator supplies pricing | Then reported as *operator-declared, versioned, unverified*; no savings or D-34 satisfaction claimed |
| E-11 / E-12 | S4-47 | **DEFERRED** | Historical C-05 exceptions; not applicable to the independent path |
| Authentication / tenant isolation | `ControlPlaneRequest.tenantId` is caller-asserted; ledger keys tenant-first (Gate P0.1 approved); §18.14.12 excludes authentication | **DEFERRED** with a mandatory truthful limitation | v0.1 claims no authentication and no production tenancy |
| Audit / side-effect handling | per-component log lines exist; one-completion line lacks provider/model/usage provenance; uncertain outcomes consume the request id (Q9) | **MUST FIX** audit content (same first unit); no-blind-replay already implemented → verify only | No audit platform; durable audit deferred (`SOURCE-GAP-EXECPLAN-01`/`-35`) |

If a bounded fix for a MUST FIX item proved impossible, the recommendation would be to drop the affected claim (for example, report usage as unavailable), not to weaken the criterion.

## 6. v0.1 acceptance criteria (12; all release blockers unless noted)

| # | Observable pass condition | Evidence / test | Status today |
|---|---|---|---|
| 1 | Success: `execute` returns `COMPLETED`, output accepted, provider invoked once, exactly one ledger entry for `(tenant, request)` | Tier A test: real composition root + real adapter + loopback (`RealProviderAdapterIntegrationTest` pattern) | exists in test tree; re-run needed |
| 2 | Rejection before spend: null/expired policy, hard cost cap or input limit without tokenizer, missing overhead, missing provider → blocked/failed-closed, `providerInvoked=false`, zero port calls | `CentralExecutionLayerTest`/`ProviderFailureAdmissionTest` style | exists; re-run |
| 3 | Provider failure (timeout, 429, 5xx, bad body): classified; uncertain outcome consumes the id; resubmission of the same id is refused with no second provider call | `ProviderFailureAdmissionTest`, `ConcurrentResubmissionTest` | exists; re-run |
| 4 | Mandatory/security-classified content survives assembly; duplicate-block stage default off; `bypass_optimization` honored; no optimization overrides a gate | `PromptAssemblerTest`, `DuplicateBlockIntegrationTest` | exists; re-run |
| 5 | Usage provenance: provider-reported counts `DIRECTLY_MEASURED`; absent detail `NOT_MEASURED` (never 0); the **audit record** shows provenance; no entry `verified=true` from placeholders | new tests in unit 1 + `TokenAccountingTraceTest` | **gap (unit 1)** |
| 6 | Cost honesty: no pricing → cost unavailable and currency `unknown`; operator pricing is labelled with `pricing_version` and currency; no savings claim; no cost-cap enforcement | `EntryAssembler`/`MemberResolverTest` + audit record test | partly; unit 1 completes |
| 7 | Audit correlation: one completion record carries `request_id`, `tenant_id`, `correlation_id`, provider id, model id, status, usage provenance, `pricing_version`, policy id; no key, prompt or response text | new log-capture test (ListAppender, `RealProviderAdapterIntegrationTest` precedent) | **gap (unit 1)** |
| 8 | Tenant scoping: tenant id carried to every log line and ledger key; cross-tenant read denied; release notes state "caller-asserted, non-authenticated" | `CostLedgerTenantIsolationTest` (approved) + release note | exists; wording to add |
| 9 | Provider-neutral seam: core has no vendor imports; the same scenarios pass against `ScriptedExecutionPort` and the real adapter (loopback) with the same classifications | `ProviderIndependenceBoundaryTest`, `ExecutionPortScopeTest`; contract scenarios | exists; confirm |
| 10 | Fail-closed defaults: with no provider/pricing/tokenizer/overhead the application starts and refuses | `CompositionRootWiringTest` | exists; re-run |
| 11 | Independence: no v0.1 evidence uses `EaiocCli`, the packaged jar or `PackagedCliIT`; a written runbook reproduces the demonstration | runbook + file-level check | to write |
| 12 | **Tier B:** one operator-run real Anthropic call through the A1 path under explicit authorization: outcome, provider-reported usage, provider request id (if captured), pricing/cost shown only as supplied; no key in output | operator-run `RealProviderDemo`-based procedure; evidence file with hashes | pending authorization; **the only criterion Claude does not run** |

Criteria 1–4, 8–10 depend on existing tests only being re-run and mapped; they are not new work. Deterministic fake-provider tests (A2) are never presented as proof of real execution (Tier A ≠ Tier B).

## 7. First work package (PROPOSED — UNREGISTERED — NOT EXECUTED)

**Name (descriptive only):** *Execution audit record and usage-provenance labelling.*

**Why this one.** I compared three candidates against the source. (a) The P2-1 wiring fix touches C-05-owned `AnthropicProviderFactory`, is not on A1 (the harness installs its own observer), and would also need a contract change because `ExecutionResult` carries no provider id — rejected as first. (b) A new acceptance harness/test class would be mostly test code over scenarios that already exist in the test tree — no product effect — rejected as first (it is unit 2). (c) The completion line `CENTRAL_EXECUTION_COMPLETED` (`CentralExecutionLayer.java:~445-466`) logs status, reasons, warning count, provider-invoked, finish reason, truncation, failure class and entry-verified, but **not** provider id, model id, usage provenance, `pricing_version`/currency or policy id; and the ledger line logs token counts as plain numbers with only the cost fields labelled as placeholders (`LedgerObservability.java:61-74`). That is the one evidenced **src/main** gap against criteria 5, 6 and 7, it is independent of C-05, needs no provider, credential or spend, and has a deterministic test. *Limit of this finding:* I read the lines cited; I did not exhaustively map every log line, so some of the data may already appear on adjacent lines and the design step must confirm.

**Outcome.** One audit line per execution (success, block, refusal, failure) that correlates request, provider, model, outcome, usage provenance (`DIRECTLY_MEASURED`/`DERIVED`/`ESTIMATED`/`NOT_MEASURED`) for the usage members, pricing version and currency (or `unknown`), and policy id, **without** prompt, response or credential content; and ledger-line token fields no longer readable as measurements on an unverified entry. Unknown stays null/`NOT_MEASURED`, never a verified zero.

**Expected production files:** `application/CentralExecutionLayer.java` (extend `log(...)`; it currently receives only the outcome, so the command's provider/model must be passed in); `accounting/ledger/LedgerObservability.java` (label the token fields on unverified entries, extending the existing `ledger.placeholder_fields` convention; **an approved P0.1 class — the Architect pre-flight must confirm this edit is permitted and additive**). `ExecutionOutcome` is not expected to change.
**Expected test files:** new `application/ExecutionAuditRecordTest.java` (log capture over success, blocked, provider failure, truncation; asserts presence of the fields and absence of key/prompt/response text); update `accounting/ledger/LedgerObservabilityTest.java`.
**Must not touch:** any C-05-owned file (§3 fact 5), `pom.xml`, `ExecutionPort`/`ExecutionResult` contracts, ADRs, docs other than the design note and plan records the workflow requires.
**Preconditions:** clean tree; the milestone and this unit registered and authorized by the Product Owner; Architect pre-flight (log-field naming against `conventions.md` §17; whether a ledger-line change needs an approved-class exception).
**Failure behavior:** logging must never change the outcome or throw (existing pattern: observers swallow); a missing field is `null`, never zero.
**Security:** content-free by construction; a test asserts the fake key, prompt and response marker never appear; no new network or listener.
**Rollback:** one logically complete change set reverts as one commit; fields are additive, so a revert changes no behavior other than log content.
**Validation (when later authorized):** focused tests, then the full suite, Reviewer and Verifier at STEP level per plan §18.12/§18.19, each logical change committed and pushed individually.
**Dependency preview only (not authorized):** unit 2 is the Tier A acceptance harness that maps criteria 1–11 to tests.

## 8. Dependency-ordered route to v0.1 (no automatic chaining)

| Step | Content | Authorization |
|---|---|---|
| 0 | Product Owner approves the v0.1 boundary, the independence reading and the adapter designation (§10) | Product Owner decision; registers nothing by itself |
| 1 | Unit 1 (§7) | Product Owner registers the unit and issues an explicit `Execute` |
| 2 | Unit 2: the A1/A2 acceptance harness (test-tree, non-CLI) mapping criteria 1–11, plus the runbook | separate registration and `Execute` |
| 3 | Tier B: one operator-run real call (criterion 12) | separate explicit authorization of credential use, network call, spend limit, model id, overhead declaration and optional pricing; the operator runs it, Claude never reads the key |
| 4 | Independent Architect/Reviewer/Verifier assessment of the evidence; v0.1 completion record | separate approval |

**v0.1 is complete** when criteria 1–12 are met and independently verified; it is then declared **complete as a bounded non-production release**, with the working capabilities, the repeatable procedure and the §9 limitations published. It claims no production readiness, multi-provider support, authentication, durable audit, verified cost or savings. The Section S register need not be closed.

## 9. Deferred limitations and reopening rule

Deferred and stated plainly in the release notes: caller-asserted tenant identity; no authentication or production tenancy; no hard cost or input limits; no certified tokenizer and an operator-declared framing allowance; no verified cost or savings (entries `verified=false`); in-memory, non-durable ledger and audit; best-effort duplicate admission (not atomic across callers); provider request id captured as demo evidence only; default max-tokens behavior; one provider; no ADR-0005 decision; C-05, D-38, D-40, E-11 and E-12 untouched. **A deferred item may reopen v0.1 only if** new evidence shows a material security or correctness defect, an acceptance criterion was not actually met, a mandatory approval was missing, or the Product Owner changes the scope. Documentation findings, unselected-provider issues and future enterprise capabilities do not.

## 10. Recommendation and the approval needed

**`GO SUBJECT TO NAMED APPROVAL`.** The single Product Owner decision that starts the work, in three linked parts and nothing else:
1. approve (or amend) the v0.1 boundary of §1 and the criteria of §6;
2. confirm the independence reading — that v0.1 uses path A1 (in-process, programmatic provider bean, no C-05-owned file, no CLI/package evidence) — or name the clarification wanted;
3. confirm the existing Anthropic adapter as v0.1's single selected provider path **for v0.1 purposes only** (not regularizing its history, not ratifying `ADR-0005`), and register and authorize unit 1 with an explicit `Execute`.

D-38 and D-40 are **not** needed for this path and are not requested.

## 11. Dashboard (carried forward; not re-audited, not recomputed)

107 canonical Section S rows: 53 resolved, 12 partial, 6 open, 11 blocked, 24 Product Owner decisions, 1 N/A; unresolved/partial 53; closure 53/107 = **49.53%** (half-up, two decimals); 53/106 = 50.00% excluding N/A. Reused from S4-46/S4-47. Unchanged: this task touches no register row.

## 12. Limits of this baseline

Source and records were read, not run; no behavioral or runtime claim is made; test names are cited from the source tree and were not re-executed. The plan's adapter-provenance wording was read at the cited lines (l.2165, l.2860) only. The Master Plan §10.3 force question is carried as UNRESOLVED and avoided, not decided. No independent reviewer examined this document.

**Terminal status:**
`S4-48: V0.1 DELIVERY BASELINE AND FIRST WORK PACKAGE PROPOSED`
`WHOLE-PRODUCT AUDIT: NOT REPEATED`
`V0.1: SCOPE FROZEN AS PROPOSED — AWAITS PRODUCT OWNER APPROVAL`
`FIRST IMPLEMENTATION UNIT: PROPOSED — NOT REGISTERED — NOT EXECUTED`
`D-37: DECIDED — PRESERVED`
`D-38: OPEN — NOT DECIDED`
`D-39: DECIDED AS BOUNDED HISTORICAL DISPOSITION — PRESERVED`
`D-40: OPEN — NOT DECIDED`
`REM-P0.6.C-05: HUMAN APPROVAL PENDING — NOT ACCEPTED`
`PRODUCT MILESTONE: APPROVED FOR ROADMAP RECORDING — NOT STARTED — NOT EXECUTION-AUTHORIZED`
`CODE / TEST / BUILD / CLI / PROVIDER / CREDENTIAL / SPEND AUTHORIZATION: NOT GRANTED`
