# REM-P0.1.B-03 — Ledger Identity and Execution Measurement Lifecycle — design record

**Status of this note:** design record for the unit's implementation. It binds this unit only and overrides no Tier 1–3 document. It records what was built, the Architect pre-flight conditions applied, the disclosures the registered Definition of Done requires, and what this unit deliberately does not do. Authority for scope: `docs/execution-plan.md` v1.1.22 §18.14.9, row `REM-P0.1.B-03`; decisions Q9, Q10, Q11.

## 1. Sources

`docs/execution-plan.md` §18.14.9 (row, Q9, Q10, Q11, recorded notes (d) and (e)), §18.14.8; `interfaces.md` §18 (one-entry rule, count-all-then-verify, `BaselineEvaluationRecord`, `source_entry_id`), §26.1, §28.1, §28.2; `conventions.md` §5.1, §13.2, §14.1, §14.4, §17.2; root `CLAUDE.md` rules 1, 4, 5. Code consumed unchanged: `CostLedgerStore` (public `write`/`read` only), `LedgerCostReporter`, `CostLedgerEntry`, `DuplicateLedgerEntryException`, `MissingTenantIdException`, `BaselineRunner`.

## 2. What is built (package `com.eaioc.controlplane.accounting.measurement`)

| Class | Role |
|---|---|
| `ExecutionEntryIdentity` | The deterministic `entry_id` convention: `exec-v1:<len(tenantId)>:<tenantId>:<requestId>` (Deliverable (1)) |
| `ExecutionLedgerWriter` | The **sanctioned execution-entry write path** and **sanctioned existence check** (Deliverable (2)); uses only the store's public `write` and `read` |
| `ExecutionEntryIdMismatchException` | Unit-local rejection of a non-conforming `entry_id` (no new `ControlPlaneError` code) |
| `Measurement`, `MeasurementAttempt`, `ExecutionMeasurementRecord` | The non-canonical **execution measurement record**: values with provenance, attempts (Deliverable (3)) |
| `ExecutionMeasurementStore` | Tenant-scoped, in-memory, process-lifetime store of those records |
| `MeasurementNames` | Package-private name/unit hygiene |

`accounting.ledger` and every approved P0 class are byte-for-byte unchanged; `CostLedgerStore`'s public surface is exactly `{write, read}` and its Gate-P0.1 guard test is unmodified.

**Package name.** The package is deliberately *not* called `execution`: it must not be confused with the top-level `execution/` package (ESM and related components, `conventions.md` §2.1). Nothing here is execution truth owned by the Execution State Manager, and "measurement"/"reconciliation" here is not the Reconciliation Engine (plan §18.14.9 common constraint 4). `@Component` on the writer and the store matches the existing store and reporter; it creates no composition root (`SOURCE-GAP-EXECPLAN-40` is unaffected).

## 3. Logical identity (Q9)

`entry_id` is a free-form string in `interfaces.md` §28.1, so a convention fits inside it. The length prefix makes the mapping injective (`("a:b","c")` and `("a","b:c")` cannot collide) and tenant-first (root rule 4); the same `(tenant_id, request_id)` always yields the same identity and two tenants never collide. A null or blank tenant (`MissingTenantIdException`) or request id is rejected, never defaulted.

## 4. The sanctioned write path and the existence check

`ExecutionLedgerWriter.write` requires `entry.entryId()` to **equal** the deterministic identity of the entry's own pair, otherwise it throws `ExecutionEntryIdMismatchException`; it never rewrites the immutable record (the unit reads Deliverable (2)'s "always apply that identity" as "never accept anything else", which is stricter and loses nothing: a producer calls `ExecutionEntryIdentity.entryIdFor`). It then delegates to `CostLedgerStore.write`; a second write for the same pair collides on `(tenant_id, entry_id)` and is rejected by the store's existing `putIfAbsent` duplicate rejection, leaving the first entry retrievable and unchanged. `findExisting(tenantId, requestId)` reads that identity through the tenant-scoped `read`, so a central layer can reject a resubmission **before any provider call**. No store method was added; no store-level `(tenant_id, request_id)` uniqueness exists (the row excludes it).

## 5. The execution measurement record (Q10, Q11)

* **Provenance classes** exactly as the row names them: `DIRECTLY_MEASURED`, `DERIVED`, `ESTIMATED`, `NOT_MEASURED`.
* **Never zero.** `NOT_MEASURED` holds no value (`null`), by construction; it cannot be built with zero or any other value. A *measured* zero is a different, legitimate thing (`DIRECTLY_MEASURED` of 0). There is no factory that fabricates a default or zero.
* **DERIVED integrity.** A `DERIVED` value names its inputs; within one attempt it may not be derived from itself, from a `NOT_MEASURED` sibling, or from an `ESTIMATED` sibling (an estimate must stay `ESTIMATED`; provenance cannot be laundered). Inputs held outside the attempt (for example raw provider usage) may be named.
* **Units.** Every measurement carries a `unit` (`tokens`, `USD`, `ms`, …): documentation of the quantity so a count and an amount are never confused; it decides no currency (none is assumed anywhere in this unit; Request A is untouched).
* **Names.** Caller-chosen, trimmed, non-blank, ≤ 128 characters, no control characters; ≤ 64 measurements per attempt. They are deliberately **not** a fixed vocabulary: fixing one would pre-empt the mapping into the 58 canonical fields (`REM-P0.1.B-04`). Observed values are non-negative and exact `BigDecimal` with a 24 integer-digit / scale-24 bound (a unit-local restriction; the same exact-arithmetic hazard bound as `REM-P0.4.B-01`).
* **Attempts.** `ExecutionMeasurementStore.recordAttempt` atomically appends exactly one attempt (numbered `1..N`, outcome `SUCCEEDED`|`FAILED`) to the one record for `(tenantId, requestId)`. `Outcome` is a flat label: no transition logic, no execution-level status, no "final" flag. Retries are attempts inside one record and **never** extra ledger entries or extra records. There is no cross-attempt aggregation (it would be wrong for non-additive quantities and is not required by the row; a producer that knows which canonical fields are additive can aggregate).
* **Q11.** The record adds no canonical ledger field and changes no persistence contract; pricing provenance reaches the ledger only through the existing `pricing_version`, `currency`, `model_id` and `provider_id`. Nothing in this unit treats an estimate as an actual.
* **Tenant isolation.** Tenant is the first map key in the store and the first component of the identity; no list-all; a cross-tenant read returns empty; the same request id under two tenants is two independent records.

## 6. Baseline relationship (Deliverable (4)) and the deferred gap (Deliverable (5))

Test-proved, with `LedgerCostReporter` and `BaselineRunner` unchanged: after one sanctioned write of a `verified = true` entry both still yield the measurement, `BaselineRunner` still reads exactly one entry, and `BaselineEvaluationRecord.source_entry_id` equals the deterministic identity of that entry. An unverified entry yields no measurement; another tenant's baseline sees nothing. **`SOURCE-GAP-EXECPLAN-15`** (the relationship between a counterfactual baseline and an optimized run) **remains the deferred contract dependency, visibly open**; this unit builds no baseline run and no counterfactual baseline, adds no Path A/B discriminator and does not touch `BaselineRunner`.

## 7. Disclosures required by the Definition of Done (5) and the Architect pre-flight

1. **Convention-enforced, not store-enforced.** `CostLedgerStore.write` stays public. A direct write under another `entry_id` can still create a second entry for one `(tenant_id, request_id)`, which count-all-then-verify treats as invalidating the measurement. This is characterized (not endorsed) by `ExecutionLedgerBaselineRelationshipTest`. **`REM-P0.6.C-01` must use `ExecutionLedgerWriter` exclusively.**
2. **The existence check is best-effort and not atomic**, and it sees only entries written under the deterministic identity. Under concurrent resubmission two callers can both pass it and both reach the provider; the second `write` is then rejected.
3. **Disposition of that case:** one structured WARNING (`event_type=EXECUTION_ENTRY_DUPLICATE_REJECTED`; identifiers only, never content; `savings_claim=none`; `first_entry_unchanged=true`); no savings claim; the first entry untouched; and the incurred-cost fact is not silently lost because the caller records the second provider call with `recordAttempt`. The record shows it only as a further attempt (it cannot tell a retry from a duplicate), so a duplicate must not be described as a retry in logs. `event_type` and `component_id` (`ACCOUNTING-LEDGER`, the ledger's own local id) are local choices: `interfaces.md` §23.2 has no standard duplicate event type and `conventions.md` §3.1 assigns this area no canonical component id. No new metric name is introduced.
4. **In-process only.** A restart loses the ledger, the records and the uniqueness guarantee; multi-instance coordination is not addressed. Durable storage and coordination are ADR-gated (`ADR-0001`, `ADR-0002`, `ADR-0006`, all `PROPOSED`). No new database, schema or dependency was introduced (`pom.xml` unchanged). The store and the record store have no eviction and no cap on attempts per execution, the same as `CostLedgerStore`.
5. **Idempotency tension carried, not decided.** Q9 says a duplicate resubmission is **rejected**; `SCN-REQ-009`, `interfaces.md` §1.5/§26.1 and `conventions.md` §4.5 say "same result for same key" / graceful dedup. The plan already records this tension (§18.14.9 note (e)). `findExisting` supports either outcome; this unit decides neither. It is carried to the `REM-P0.6.C-01` pre-flight.
6. **A failed first execution is permanent.** If an execution fails and a `verified = false` fallback entry is written under the deterministic identity, every resubmission of that `(tenant_id, request_id)` is rejected thereafter (a consequence of Q9). It bites `REM-P0.6.C-01`, not this unit.
7. **`NOT_MEASURED` is not "not applicable".** No applicability semantic is introduced (`SOURCE-GAP-EXECPLAN-12` stays open).
8. **Non-canonical, tenant-only, revisable.** The record is not a ledger field and not execution truth; it is tenant-only (organization co-scoping, `interfaces.md` §27.1 / `SOURCE-GAP-EXECPLAN-46`, is not addressed); `REM-P0.1.B-04`, which will consume it, may need to revise its shape (it is in-memory and non-canonical, so that is cheap).
9. **Requests A and B** (policy cost-cap currency; production tokenizer) are untouched; no currency is assumed and no tokenizer is involved.
10. **Logged identifiers are not sanitized.** The duplicate WARNING interpolates `tenant_id`, `request_id` and `entry_id` as given (`CostLedgerEntry` only null-checks `request_id`). This is the same exposure as the existing `LedgerObservability` precedent, not a regression and not fixed here. `MeasurementNames` is a display/compare hygiene check, not a log-sanitization mechanism, and no measurement name or unit is logged by this package.
11. **Semantic limits of the record (for `REM-P0.1.B-04`).** Provenance is caller-asserted: the type enforces its own invariants (never zero, DERIVED integrity within one attempt) but cannot verify that a value labelled `DIRECTLY_MEASURED` really was. `BigDecimal` equality is scale-sensitive (`1.0` is not `equals` `1.00`; compare with `compareTo`). DERIVED integrity does not detect a derivation cycle between two measurements of one attempt. `recordAttempt` is O(n) per attempt with no attempt cap.
12. **Scope-guard note.** `MeasurementScopeTest` pins the exact file list of this package on purpose; a follow-on unit that legitimately extends the package (for example `REM-P0.1.B-04`) must update it.

## 7a. Carry-forward to the `REM-P0.6.C-01` (and `REM-P0.1.B-04`) pre-flights

* Use `ExecutionLedgerWriter` **exclusively** for every execution-entry write (item 7.1).
* Record **every** provider attempt with `ExecutionMeasurementStore.recordAttempt`, including a second provider call whose ledger write was rejected as a duplicate (item 7.3), and never describe a duplicate as a retry in logs.
* Decide the Q9 reject-versus-return-the-same-result tension (item 7.5) and the permanent-rejection consequence of a failed first execution (item 7.6).
* `REM-P0.1.B-04` consumes this record and may revise its shape (item 7.8); it must update `MeasurementScopeTest`.

## 8. Differences between the execution request and the registered row (the row governs)

The execution request asks for durable-uniqueness evidence "where the contract requires it". The registered row does **not**: it excludes store-level `(tenant_id, request_id)` enforcement, keeps the in-memory ADR-gated store, and its Definition of Done (5) explicitly accepts a convention-enforced path and a best-effort, non-atomic check. This unit therefore adds no persistence mechanism and tests uniqueness and concurrency against the real `CostLedgerStore` (no mocks). The request's "lifecycle transitions" and statuses have no counterpart in the row; none was invented. No Human Decision Request was needed and no Blocking-rule condition (store-level enforcement, a new canonical field, a discriminator, a change to the public-surface guard) was triggered.

## 9. Exclusions (unchanged from the row)

No change to `CostLedgerEntry`/§28.1 or to the store's uniqueness semantics; no Path A/B discriminator; no baseline run and no counterfactual baseline; no mapping into the 58 fields (`REM-P0.1.B-04`); no zero or placeholder for an unknown value; no provider port (`REM-P0.5.C-01`); no composition root (`REM-P0.6.C-01`); no change to Request A/B; no vendor SDK; no `core/` type; no new error code.

## 10. Acceptance traceability

| Row criterion | Evidence (tests under `src/test/.../accounting/measurement/`) |
|---|---|
| Same pair → same identity; tenants never collide | `ExecutionEntryIdentityTest` (determinism, cross-tenant, injectivity incl. adversarial grid) |
| A second sanctioned write is rejected; first retrievable and unchanged; existence check reports the first | `ExecutionLedgerWriterTest` (duplicate, existence, non-conforming id, real concurrent duplicates across two tenants) |
| After one sanctioned write of a `verified = true` entry, reporter and `BaselineRunner` still yield the measurement; `source_entry_id` is that identity | `ExecutionLedgerBaselineRelationshipTest` |
| Retries inside one record, never extra entries | `ExecutionMeasurementStoreTest` (success then retry, multiple retries, all failing, no ledger entry created, concurrent attempts) |
| Every value carries provenance; unmeasured never zero | `MeasurementTest`, `ExecutionMeasurementStoreTest` (round-trip) |
| Tenant-first throughout | identity, store, writer and structural tests (`ExecutionMeasurementStoreTest`, `MeasurementScopeTest`) |
| Failure-Path: duplicate; null/blank tenant; unmeasured never zero; attempt-count with a failed attempt; cross-tenant read returns nothing | all of the above |
| Existing suite, incl. the Capability 1 guard, unchanged and green | full `mvn clean test`: baseline before the unit 346 tests (0 failures/errors/skipped); after the unit 346 + the new tests of this unit, all green (the exact final counts are in the commit message and the final report); `CostLedgerTenantIsolationTest` (4), `LedgerCostReporterTest`, `BaselineRunnerTest` and `PolicyBudgetEnforcerTest` unchanged and green |
