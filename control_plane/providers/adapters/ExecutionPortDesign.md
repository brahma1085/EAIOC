# REM-P0.5.C-01 — Provider-Neutral Execution Port — design record

**Status of this note:** design record for the unit's implementation. It binds this unit only and overrides no Tier 1–3 document. It records what was built, the Architect pre-flight conditions applied, the interpretations made, and what the unit deliberately does not do. Authority for scope: `docs/execution-plan.md` v1.1.23 §18.14.9, row `REM-P0.5.C-01`; decisions Q12 (limited scope), Q3, Q5, Q11.

## 1. Sources

`interfaces.md` §7.1–§7.2 (`LLMProvider.invoke`, `LLMInvocationRequest`, `LLMInvocationResult`, `LLMUsage`, `provider_hints`), §25.1–§25.2 (`ControlPlaneError`; provider and timeout code series, no enumerated transport); `conventions.md` §2.1 (`providers/adapters/`), §2.2 (core never imports `providers/adapters/`), §5.3, §6.1 stage 20; root `CLAUDE.md` rules 1, 4, 5; `ADR-0005` (`PROPOSED`); precedents `PolicyBudgetEnforcer` (a deliberately partial realization is not named after the full interface), `output_controls.MalformedOutputException` (`HD-CG-P0.6-04`, unit-local failures), `accounting.measurement` (`MeasurementScopeTest`, `ScriptedExecutionPort` reuse intent).

## 2. The port is interim

* `ExecutionPort` is a **minimal, interim** boundary for the LLM execution stage (`conventions.md` §6.1 stage 20). It is **not** the full `LLMProvider` and is named so it does not claim to be: no streaming, batch, embedding, health, availability, capability profile, retry policy or cancellation.
* **`ADR-0005` stays `PROPOSED`.** Q12 authorizes only this limited internal port and a deterministic test adapter, not any production vendor adapter and not a ratified adapter pattern. Nothing here selects a pattern for the five integration modes.
* The types are not Execution State Manager state and own no execution truth (plan §18.14.9 common constraint 4).
* **How a future real adapter implements it:** a class in `providers.adapters` implements `ExecutionPort`, translates `ExecutionRequest` to its own wire format (placing anything provider-specific under `providerHints`, never in a new first-class member), performs exactly one attempt, maps its transport outcome to an `ExecutionResult` (usage supplied as data) or throws `ExecutionProviderException` / `ExecutionTimeoutException`, keeps its own diagnostics on its side of the boundary and never logs content. The adapter, its SDK and any credentials live in `providers/adapters/` and are never imported by `core/` (`conventions.md` §2.2). That adapter, and the ratified pattern it depends on, are future, separately authorized work.

## 3. What is built (package `com.eaioc.controlplane.providers.adapters`, JDK-only)

| Type | Role |
|---|---|
| `ExecutionPort` | Single-attempt `ExecutionResult invoke(ExecutionRequest)` |
| `ExecutionRequest` | The row's request members: `requestId`, `tenantId`, `modelId`, `providerId`, `promptContent`, nullable `maxOutputTokens`, `timeoutMs`, `costTrackingId`, opaque `providerHints` |
| `ExecutionUsage` | `inputTokens`, `outputTokens` (non-nullable), nullable `cachedInputTokens`, `reasoningTokens`, non-null `reasoningInclusion` (`INCLUDED_IN_OUTPUT` / `UNKNOWN`; added by `REM-P0.6.C-06` beyond the §7.2 subset; the four-argument constructor yields `UNKNOWN`) |
| `ExecutionResult` (+ `FinishReason`) | Identifiers, `content`, `finishReason`, `usage`, `latencyMs`, nullable `timeToFirstTokenMs`, `cacheReadTokens`, `cacheWriteTokens` |
| `ExecutionFailureException` (sealed) → `ExecutionProviderException`, `ExecutionTimeoutException` | Unit-local typed failures |
| `MissingTenantIdException` | Package-local rejection of a null/blank tenant |

Test side (`src/test`, same package path): `ScriptedExecutionPort` (public, reusable), `ExecutionFixtures`, and four test classes (`ExecutionPortContractTest`, `ExecutionTypesTest`, `ExecutionFailureTest`, `ExecutionPortScopeTest`). The scope test's comment stripper is string-literal-aware (a URL or vendor host inside a string literal is seen) and a test proves the scans can fire; it also catches fully-qualified network/IO/SDK use without an import. `pom.xml` is unchanged; no `@Component`, no Spring import, no logging, no `core/` type created, no approved P0 class changed.

## 4. Interpretations and justifications (each resolvable from the sources; none needed a human decision)

1. **Usage nullability is exactly `interfaces.md` §7.2's.** The row says the usage members are "kept nullable exactly as the source declares". §7.2 declares `input_tokens: integer` and `output_tokens: integer` (non-nullable) and `cached_input_tokens`, `reasoning_tokens` as `integer | null`. So `inputTokens`/`outputTokens` are required primitives and the other two are `Long`, `null` end to end. A member that cannot be justified from §7 would be a Blocking-rule trigger, so making input/output nullable was not an option. **Consequence, carried forward:** an adapter that cannot report input or output tokens **cannot return a result** and must throw `ExecutionProviderException`; zeros are never fabricated (root rule 5).
2. **`promptContent` is one string.** The row names "the assembled prompt content". §7.2 has `messages`/`system_prompt`; `promptContent` is a projection of those, not a §7.2 member. The Prompt Assembler's `AssembledPrompt` has three string regions and the corpus defines **no** rule for joining them, so none is invented: flattening is the caller's job. Role structure and `stable_prefix_end` are deferred.
2a. **Result `content` is narrowed to `String`.** §7.2 declares `content: string | ContentBlock[]`; the result carries only the string form (the row's member list names `content` without content blocks, and no block/modality type exists in the P0 tree). Structured/multimodal content is deferred; a future adapter that receives blocks must flatten or fail, not drop silently — a decision for the composing layer.
3. **Empty content is preserved, never rejected.** §7.2 declares `content` non-null and states no non-empty rule, and the frozen documents define no empty-response rule. Rejecting would discard a billed response and its usage, which would be an invented rule. `null` content is rejected. Whether an empty response is acceptable is the consuming layer's decision, informed by `finishReason`.
4. **`FinishReason` is the closed §7.2 enum** (`STOP`, `MAX_TOKENS`, `TOOL_CALLS`, `CONTENT_FILTER`, `ERROR`). `conventions.md` §5.3's `OTHER` value is not added (a member the source does not declare cannot be justified from §7). `tool_calls` is absent (the row's member list is exhaustive), so a `TOOL_CALLS` result carries no calls.
5. **A `FinishReason.ERROR` result is a returned result** (billable usage was reported) and is distinct from a **thrown failure** (no result obtained).
6. **Cost is not carried or trusted.** `estimated_cost`, `currency`, `pricing_version` are absent (Q3): EAIOC computes actual cost from usage and configured pricing. The port carries no tokenizer, no token-bound logic and no pricing, and provider-reported usage is data, never a pre-execution bound (Q5).
7. **`cachedInputTokens` (usage) and `cacheReadTokens` (result) are kept separate** with no cross-invariant; none is invented.
8. **Unit-local plausibility guards, not sourced rules:** identifiers non-blank; `timeoutMs` ≥ 1; `maxOutputTokens`, when present, ≥ 1; a blank `promptContent` is rejected; usage and latency values non-negative; `providerHints` non-null with no null keys/values. A null/blank `tenantId` is rejected with `MissingTenantIdException` and never defaulted.
9. **`providerHints` is opaque and copied shallowly:** the map is copied into an immutable map at construction (`Map.copyOf`), the values are not deep-copied.
10. **No free-text or cause path is offered** (Architect condition 2): `ExecutionFailureException` is sealed with a package-private constructor; the two permitted subclasses take only identifiers (and the `int` timeout) and compose a fixed message themselves; there is **no message or cause parameter**, so neither prompt content nor a vendor exception has an API path across the boundary into core. This is a structural limit on the API, not a proof about the strings a caller passes: `requestId` and `tenantId` are caller-supplied strings expected to be identifiers (Reviewer finding, wording corrected). They are unit-local `RuntimeException`s with `serialVersionUID`, no new `ControlPlaneError` code (`HD-CG-P0.6-04` precedent). The mapping onto §25.2's provider (`OPT-4xxx`) and timeout (`OPT-5xxx`) series is **deferred to the composing layer** (`REM-P0.6.C-01`) and is not done here. No retry hint is carried and no retry policy is invented.
11. **Package-local `MissingTenantIdException`** (Architect condition 3): the repository's pattern is one small exception per package that builds a tenant-scoped value (`core.schemas`, `accounting.ledger`, `evaluation` already have one), so this package imports nothing from `core`, `accounting` or `evaluation`.

## 5. Observability, security, tenant

* **No logging in this package, and no content anywhere in a message or `toString`.** `ExecutionRequest.toString()` redacts the prompt and the hint values; `ExecutionResult.toString()` redacts the content. The Architect and Reviewer conditions are enforced by tests, including a scope test that bans loggers, Spring annotations and credential/endpoint vocabulary in the package. No credentials, no endpoint, no live call.
* **Tenant first:** `tenantId` is required on every request and carried on every failure; the same `requestId` under two tenants stays two tenant-carrying requests (tested).
* A provider attempt is not a logical request: one `invoke` is one attempt and performs no retry.
* **Failure classification (operator-authorized U1, later than this unit's approval):** `ExecutionFailureException` carries a `Classification` — `DEFINITELY_NOT_EXECUTED` (the adapter holds evidence nothing was transmitted), `OUTCOME_UNCERTAIN` (may have executed; the conservative default for every unproven or unclassified failure) or `NON_RETRYABLE` (a definitive rejection; says nothing about execution or cost). It is evidence for the composing layer, **not a retry hint or policy**: nothing retries, and the earlier statement that no classification exists is superseded for this one purpose. The two-arg constructors keep the old behavior (`OUTCOME_UNCERTAIN`).

## 6. Relationship to the other P0 remediation units (nothing is touched)

* **`REM-P0.4.B-01`:** no dependency in either direction. The request exposes no cache policy, so the port requests no provider-native cache write. A non-null `cacheWriteTokens` is **data only**; a consumer must treat it as invalidating the conservative upper-bound claim of the `REM-P0.4.B-01` cache-write limitation. Requests A (policy currency) and B (production tokenizer) are untouched and remain OPEN; this unit has no tokenizer or currency logic.
* **`REM-P0.1.B-03`:** this package imports nothing from `accounting.*` or `policy.*`; it never calls `ExecutionLedgerWriter` or `ExecutionMeasurementStore` and does not touch the sanctioned write path. Recording each attempt, the Q9 reject-versus-same-result tension and the failed-first-execution consequence stay with the `REM-P0.6.C-01` pre-flight, undecided here.
* **Carried forward, not resolved here:** `REM-P0.1.B-04` must map a `null` usage member to `NOT_MEASURED`, never to zero, and must treat a non-null `cacheWriteTokens` as above; `REM-P0.6.C-01` must keep an adapter that cannot report input/output tokens failing (interpretation 1), decide how to flatten the Prompt Assembler's regions into `promptContent`, and map the typed failures onto `ControlPlaneError`.
* **For the first real adapter (not built here):** `ExecutionPort`'s contract points — the result echoes the request's `request_id`/`provider_id`/`model_id`, and an unreported input/output token count is a failure, never a zero — are now exercised by a reusable contract-test base (`AbstractExecutionPortContract` + `AdapterContractFixture` in `src/test/.../providers/adapters`; run by `AnthropicAdapterContractTest` and `ScriptedPortContractTest`). A future real adapter supplies only a fixture. The base asserts stated port obligations; the U1 conventions (never-established connection and foreign provider id as not executed) are opt-in per fixture, and the cache-token versus input-token semantics are deliberately not asserted.
* The not-integrated state is deliberate: **no production code calls `ExecutionPort`** (no composition root exists; `REM-P0.6.C-01`, `SOURCE-GAP-EXECPLAN-40`). `ScriptedExecutionPort` is a test double only.

## 7. Differences between the execution request and the registered row (the row governs)

The execution request asks to evaluate "provider/model selection, messages, generation parameters, reasoning constraints, policy and execution metadata" and "retryable versus non-retryable errors where specified". The registered row's member lists are exhaustive and it excludes a retry policy engine: `reasoning_config`, `output_schema`, `stop_sequences`, `tools`, `retry_policy`, `idempotency_key`, `prompt_cache_policy`, `cancellation_token`, `schema_version`, `model_version`, `cache_hit` and `tool_calls` are therefore **not** carried, no retryable flag exists, and no new canonical field was invented. No Human Decision Request was needed; no Blocking-rule condition (a `core/` type, a vendor dependency, a new `ControlPlaneError` code, a member not justifiable from §7) was triggered.

## 8. Exclusions (unchanged from the row)

No vendor SDK or HTTP client; no concrete provider; no model or provider name in main code; no credentials; no live network call; no retry policy engine; no streaming/batch/embedding; no `ADR-0005` acceptance; no change to any approved P0 class; no composition root; no change to Request A/B; no cache-write pricing; no durable storage.

## 9. Acceptance traceability

| Row criterion | Evidence (tests under `src/test/.../providers/adapters/`) |
|---|---|
| Vendor-free and credential-free | `ExecutionPortScopeTest` (import allow-list, vendor/model scan, credential/endpoint scan, whole-tree HTTP/SDK import ban, pom scan) |
| Nullable usage members stay nullable end to end | `ExecutionPortContractTest` (null stays null; measured zero stays zero), `ExecutionTypesTest` (primitive vs `Long` components) |
| Errors and timeouts surface as typed failures | `ExecutionPortContractTest`, `ExecutionFailureTest` |
| Deterministic adapter reproduces scripted behavior and counts calls | `ExecutionPortContractTest` (exact script, determinism, call counting, ordering) |
| `tenant_id` and `request_id` carried | `ExecutionPortContractTest` (capture), `ExecutionTypesTest` (null/blank tenant rejected), `ExecutionFailureTest` |
| `provider_hints` opaque, never first-class | `ExecutionTypesTest` (exact component lists, immutable copy), `ExecutionPortContractTest` |
| No content is logged | `ExecutionTypesTest`/`ExecutionPortContractTest` (`toString` redaction, content-free failures), `ExecutionPortScopeTest` (no logger) |
| Failure paths: provider error; timeout; usage with null members; empty content; adapter exhaustion | `ExecutionPortContractTest` (each), `ExecutionTypesTest` |
| No `core/` type; core never imports `providers.adapters`; `pom.xml` unchanged | `ExecutionPortScopeTest` (core import scan, pom scan); `git diff` at AI Verification for the unchanged `pom.xml` and approved classes |
| Existing suite unchanged and green | full `mvn clean test` at AI Verification |
