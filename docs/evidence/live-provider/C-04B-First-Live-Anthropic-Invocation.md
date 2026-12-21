# C-04B — First Live Anthropic Invocation: Evidence Record

Retrospective, documentation-only evidence record. It preserves what was **reported** about one already-executed live call. It does not authorize, approve, close or ratify anything.

## Evidence classification legend

- `REPORTED` — stated in the operator's execution report; not corroborated by any artifact inspected for this record.
- `VERIFIED FROM ARTIFACT` — corroborated by a repository artifact or preserved execution output that was actually inspected.
- `NOT CAPTURED` — unavailable during the original execution.
- `NOT MEASURED` — a measurement was not established.
- `NOT APPLICABLE` — genuinely not applicable.

**Provenance finding for this whole record:** no preserved execution output, console log, ledger dump or report for C-04B exists in the repository (searched 2026-11-28: `git grep` for the ledger identifier prefix and for `C-04B`/`C-04A`/`C-04C` across tracked files returned nothing; no `*.log`/`*.jsonl` artifacts outside `target/`). Therefore every fact about the live call itself is `REPORTED`. The only `VERIFIED FROM ARTIFACT` facts are about the repository code and documentation that existed around the call (marked as such below).

---

## A. Evidence metadata

- Evidence ID: `EVID-C-04B-001` (local label chosen for this record; no upstream evidence-ID series exists in the corpus)
- Task / milestone ID: `REM-P0.6.C-04B` (evidence-preservation task: `REM-P0.6.C-04B-EVIDENCE`); both are operator task labels, not IDs registered in `docs/execution-plan.md`
- Evidence record creation date: 2026-11-28
- Original execution date: 2026-11-28 — `REPORTED`
- Reported execution time: 07:38:01 to 07:38:17 IST — `REPORTED`
- Provider: Anthropic — `REPORTED`
- Model: `claude-haiku-4-5` — `REPORTED`
- API version: `2023-06-01` — `REPORTED`; consistent with the adapter default documented in `control_plane/providers/adapters/RealProviderExecution.md` ("API version" section) — `VERIFIED FROM ARTIFACT` (default only, not that this value was sent on the call)
- Invocation classification: first controlled live provider invocation, one call, operator-run
- Evidence provenance classification: retrospective documentation of an operator report; no primary artifact preserved

## B. Executive summary

One live invocation of the Anthropic Messages API was made through the EAIOC provider adapter on 2026-11-28 (`REPORTED`).

- Invocation count: 1. Retry count: 0.
- The provider returned the response `pong` to the prompt `Reply with the single word: pong`.
- The call exercised narrow live connectivity and response processing only: request, response, provider-reported usage extraction, and creation of an unverified ledger entry.

It did **not** demonstrate EAIOC optimization effectiveness, cost accuracy, savings, or production readiness.

## C. Execution details

- Original prompt: `Reply with the single word: pong` — `REPORTED`
- Provider response: `pong` — `REPORTED`
- Provider and model: Anthropic, `claude-haiku-4-5` — `REPORTED`
- API version: `2023-06-01` — `REPORTED`
- Invocation count: 1 — `REPORTED`
- Retry count: 0 — `REPORTED`. The adapter is single-attempt by design (`RealProviderExecution.md`, "Failure behaviour": "exactly one HTTP request, never retried") — `VERIFIED FROM ARTIFACT` as a design property, not as an observation of this call.
- Execution date and time: 2026-11-28, 07:38:01 to 07:38:17 IST — `REPORTED`
- Code under test: the adapter introduced by `6f534cd` (first real provider vertical slice) and hardened by `abe7331` (pre-live hardening, `REM-P0.6.C-03`, operator-directed and unregistered). `RealProviderExecution.md` records that, as of those commits, no real-provider call had been made — `VERIFIED FROM ARTIFACT`.
- Repository baseline: see section J.

## D. Provider usage evidence

- Provider-reported input tokens: 23 — `REPORTED`
- Provider-reported output tokens: 5 — `REPORTED`
- Provenance: extracted from the provider response by the adapter — `REPORTED`
- Independently verified: no. The provider response was not preserved, so these values cannot be re-checked.
- Cache read / cache creation / reasoning token fields: `NOT CAPTURED` (no report of their values). Per the adapter's documented semantics, absent optional usage members stay `null`, never `0` (`RealProviderExecution.md`, "Usage accounting semantics") — `VERIFIED FROM ARTIFACT` as design, not as observed values.
- Time-to-first-token: `NOT MEASURED` (documented adapter behavior).

## E. Ledger evidence

- Ledger entry created: yes — `REPORTED`
- Ledger entry ID (partial, as reported): `exec-v1:11:demo-tenant:demo-ca2ab1eb-…` — `REPORTED`. The complete identifier was **not recoverable**: it is absent from every tracked file. The truncated tail is not reconstructed here. The visible prefix is consistent with the documented deterministic identity format `exec-v1:<len(tenant)>:<tenant>:<request>` (`11` = length of `demo-tenant`) — `VERIFIED FROM ARTIFACT` (format only, in `control_plane/accounting/measurement/ExecutionIdentityAndMeasurement.md`; not a check of this entry).
- Entry verification status: `verified=false` — `REPORTED`; consistent with the documented design that every real P0 entry is `verified=false` — `VERIFIED FROM ARTIFACT` (design).
- Reported figure "64", described by the operator as unmeasured ledger members — `REPORTED`; the "canonical" label is unreliable (a count of 64 cannot be a count of canonical members, of which there are 58). Unconfirmed observation only: 64 coincides with the documented "≤ 64 measurements per attempt" cap in `ExecutionIdentityAndMeasurement.md`; no link between the two is asserted. *Code-trace note added during C-04C (offline; unconfirmed for the live run):* the demo that produced this figure printed `producedEntry().unmeasuredMembers().size()`, and that list is built over all 74 tracked members (58 canonical + 16 retained), not over the 58 canonical members; 64 of 74 would leave 10 measured, which matches the field-source matrix's "only 10 canonical members can ever be evidenced from real P0 inputs" wording. This explains the label, not the exact value of the live run, whose entry was not preserved. **Previously unreconciled figure:** the repository's canonical ledger contract has 58 canonical members (plus retained non-canonical members, 74 members in total, per `control_plane/accounting/producer/FieldSourceMatrix.md` — `VERIFIED FROM ARTIFACT`). 64 matches neither 58 nor 74; how the count was derived is `NOT CAPTURED`. It is recorded as reported and must not be read as a verified member count.
- Placeholder/default fields: `cost.estimated=0.0` and `cost.saved=0.0` — `REPORTED`; per-field values otherwise `NOT CAPTURED`.
- Reconciliation status: `ACTUAL_UNAVAILABLE` — `REPORTED`
- Estimated / actual USD: null / unavailable — `REPORTED` (this is the reconciliation result, distinct from the `0.0` ledger placeholders above, which are not measurements). Overrun: null / unavailable — `REPORTED`.
- Cost measurement status: `NOT MEASURED`.
- Limitations: the ledger entry itself was not preserved; no per-field values were captured; the entry is in-memory, process-lifetime (documented P0 limitation), so it does not persist beyond the run.

**`cost.estimated=0.0` and `cost.saved=0.0` are placeholder values. They are not evidence of actual zero cost and not evidence of any savings. They must not be interpreted as measured costs or savings.**

## F. Budget gate evidence

- Gate outcome: `ALLOW` — `REPORTED`
- Gate status: `ADVISORY_ESTIMATE_NOT_ESTABLISHED` — `REPORTED`
- Why advisory: pricing variables were not set and no certified tokenizer exists (Request B open), so no priced worst-case bound could be established — `REPORTED`; the open Request B / pricing-optional design is `VERIFIED FROM ARTIFACT` in `RealProviderExecution.md` ("Limitations", "Cost semantics").
- That the request carried no cost cap and no input limit: `REPORTED`; consistent with the documented demo design in `RealProviderExecution.md` (not verified for this call).
- Limitations: this outcome is **not** a validated cost or budget-enforcement decision. It demonstrates only that, with no cap, the gate did not block.

## G. Latency and observability limitations

- Formal provider latency: `NOT CAPTURED`.
- Approximately 2.1 seconds observed between gate and validation log lines — `REPORTED`. This is an indirect interval between two log events; it is **not** provider latency.
- Demo/test timing of approximately 6.4 seconds — `REPORTED`. This is test-harness elapsed time (includes build/test startup); it is **not** provider latency.
- HTTP status: `NOT CAPTURED`.
- Provider request ID: `NOT CAPTURED`.
- Stop reason: `NOT CAPTURED`.
- Cache fields: `NOT CAPTURED`.
- Complete per-field ledger values: `NOT CAPTURED`.
- Raw log output for the run: not preserved.

## H. Token-estimation discrepancy

- Local estimator, assembled prompt: approximately 15 tokens — `REPORTED`
- Provider-reported input usage: 23 tokens — `REPORTED`
- Status: **unexplained and not investigated.** No tokenizer defect and no cause is asserted.
- Planned follow-up: C-04C (observability closure). That investigation has **not** occurred; nothing here claims it has.

## I. API credential lifecycle

Reported safe-handling process (`REPORTED`; no artifact preserved):

- The key was supplied temporarily for the controlled execution.
- It was not intentionally persisted in Windows User or System environment variables.
- Key presence was checked without displaying the key.
- Cleanup ran in a `finally` block.
- A post-cleanup check reported the environment variable absent.

This record contains no key value, screenshot, shell history, environment dump or credential-bearing payload, and none was accessed to write it. The adapter's documented rule that the key is sent only as the `x-api-key` header and never logged (`RealProviderExecution.md`) is `VERIFIED FROM ARTIFACT` as design.

## J. Repository integrity

**Historical baseline at the time of the live call (`REPORTED`):**

- Branch `main`; HEAD `abe733107abbba3fc8f999aca0a2a34aac683ec8` (`abe7331`); ahead of `origin/main` by 26 commits.
- Operator-owned working-tree changes: `.vscode/settings.json`, `control_plane/core/ContextEngineFoundation.md`.
- Nothing staged; no code, documentation or tests changed during the call; no commit, push, gate approval or ADR ratification occurred as part of C-04B.

**Observed at the start of this evidence-preservation task (2026-11-28, `VERIFIED FROM ARTIFACT` via git):**

- Branch `main`; HEAD `abe733107abbba3fc8f999aca0a2a34aac683ec8`; `main...origin/main [ahead 26]`.
- Modified, unstaged: `.vscode/settings.json`, `control_plane/core/ContextEngineFoundation.md` (left untouched).
- `git diff --check`: no whitespace errors (only a LF/CRLF advisory for `ContextEngineFoundation.md`).

The current observations match the reported baseline, but they are a separate observation made after the call and do not prove the state during the call.

## K. What this execution proves

Limited to the reported scope:

- Live connectivity to Anthropic from the EAIOC adapter, once.
- One successful request/response cycle returning `pong`.
- Response processing, and extraction of provider-reported input/output usage.
- That the ledger-creation path ran and produced an unverified entry.
- That temporary credential handling and cleanup were reported as performed.

All of the above rest on the operator's report (`REPORTED`), not on a preserved primary artifact.

## L. What this execution does not prove

- Cost accuracy.
- Cost savings.
- Optimization effectiveness.
- Complete ledger verification (`verified=false`).
- Complete canonical-member measurement.
- Provider latency measurement.
- Token estimator accuracy.
- Reconciliation accuracy (`ACTUAL_UNAVAILABLE`).
- Validated budget enforcement (`ADVISORY_ESTIMATE_NOT_ESTABLISHED`).
- Production readiness.
- Gate approval (none given or implied).
- `ADR-0005` ratification (remains `PROPOSED`).
- Resolution of Request A or Request B (both remain open).
- Resolution of `SOURCE-GAP-EXECPLAN-40` (remains not closed).
- Behavior under failure, cache-token, multi-turn, or any non-trivial prompt conditions.

## M. Follow-up

- C-04C (observability closure) is the planned follow-up: capture formal latency, HTTP status, request ID, stop reason and per-field ledger values, and investigate the token-estimate discrepancy.
- The live execution is historical. It must not be repeated or replayed as part of C-04C or as a way to recreate missing evidence; C-04C needs its own explicit authorization.

## N. Evidence integrity statement

This record is a retrospective documentation of the original reported execution. Missing fields (the full ledger identifier, provider request ID, HTTP status, stop reason, formal latency, cache fields, per-field ledger values) have not been fabricated, reconstructed or retroactively inferred. Reported facts have not been promoted to verified facts; the only items marked `VERIFIED FROM ARTIFACT` concern repository code, documentation and git state, not the live call. Unreconciled reported figures (notably "64" unmeasured members) are recorded as reported and flagged. This record changes no gate, capability, ADR, source-gap, request or authorization status.

## O. AUD-05 disposition — primary-artifact limitation explicitly recorded

**Disposition of the evidence-gap row:** the registered closure test for `AUD-05` permits either the primary artifact or an explicit limitation. This record supplies the latter. The original live-call console output, provider response artifact, raw log, full ledger entry and per-field values were not preserved; HTTP status, provider request ID, stop reason, formal provider latency, cache fields and complete ledger values remain `NOT CAPTURED`. The call narrative remains `REPORTED`, not `VERIFIED FROM ARTIFACT`.

This closes **the documentation/provenance gap only** because the absence and limits of the primary evidence are explicitly recorded. It does not verify the historical live call, promote any reported fact to verified, establish provider cost/savings, prove production readiness, complete C-04C, or authorize a repeat. The live execution must not be repeated to recreate the missing historical record; any new provider call or C-04C work requires its own authorization.
