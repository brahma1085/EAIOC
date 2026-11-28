# Real provider execution — first vertical slice (operator guide)

Status: **implemented and tested offline; NOT run against the real provider** (no API key was available). Operator-directed, not a registered plan unit; nothing here ratifies `ADR-0005` (still `PROPOSED`), closes `SOURCE-GAP-EXECPLAN-40`, or resolves Request A or B.

## What exists
`request → CentralExecutionLayer (duplicate check, sanitize, pre/post-assembly budget gate, assemble) → AnthropicMessagesExecutionPort (providers/adapters/anthropic) → provider-reported usage → output controls → ExecutionEntryProducer → ExecutionLedgerWriter → CostReconciler → ExecutionOutcome`.
Only the adapter package knows the wire format; core code sees `ExecutionPort`. One provider only (Anthropic Messages API over the JDK HTTP client; JSON via Jackson 3, the only new dependency).

## Configuration (environment variables — never in source, Git, logs or tests)
| Variable | Required | Meaning |
|---|---|---|
| `EAIOC_ANTHROPIC_API_KEY` | yes | credential; sent only as the `x-api-key` header; never logged or rendered |
| `EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS` | yes | output cap used when the request carries none (the API requires one; EAIOC invents none) |
| `EAIOC_ANTHROPIC_BASE_URL` | no | default `https://api.anthropic.com`. Any other origin is **refused unless `EAIOC_ANTHROPIC_ALLOW_NON_DEFAULT_BASE_URL=true` is also set** (the key is sent to whatever host this names); `http` accepted for loopback hosts only |
| `EAIOC_ANTHROPIC_ALLOW_NON_DEFAULT_BASE_URL` | no | exactly `true` to confirm a non-official base URL (gateway, proxy, local test server); nothing else counts |
| `EAIOC_ANTHROPIC_VERSION` | no | default `2023-06-01` (see "API version" below) |
| `EAIOC_ANTHROPIC_CONNECT_TIMEOUT_MS` | no | default 5000 |
Demo-only: `EAIOC_DEMO_MODEL` (required), `EAIOC_ASSEMBLY_OVERHEAD_TOKENS` (required operator declaration of the provider framing allowance; no sourced figure exists), optional pricing `EAIOC_PRICE_INPUT_PER_1K`, `EAIOC_PRICE_OUTPUT_PER_1K`, `EAIOC_PRICE_CURRENCY`, `EAIOC_PRICING_VERSION`.

## Run the billable demo (operator-controlled; never part of automated tests)
```
cd control_plane
$env:EAIOC_ANTHROPIC_API_KEY="<your key>"; $env:EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS="256"
$env:EAIOC_DEMO_MODEL="<model id>"; $env:EAIOC_ASSEMBLY_OVERHEAD_TOKENS="<your declared allowance>"
# optional pricing (without it cost prints NOT MEASURED):
$env:EAIOC_PRICE_INPUT_PER_1K="<rate>"; $env:EAIOC_PRICE_OUTPUT_PER_1K="<rate>"; $env:EAIOC_PRICE_CURRENCY="<ISO code>"
mvn -o test "-Dtest=RealProviderDemo" "-Deaioc.demo=true" "-Deaioc.demo.prompt=Reply with the single word: pong"
```
It prints provider/model, status, response, provider-reported usage, derived cost (or NOT MEASURED), the ledger entry and `verified`, unmeasured-member count, warnings and reconciliation. The request has no cost cap and no input limit on purpose (see Request B below). The demo class lives in `src/test` because the composition root's guard tests forbid production code outside `application` from depending on it and vice versa.

## Evidence output (`REM-P0.6.C-04C`, offline-verified; no live call made)
The demo now prints labelled lines (`DemoEvidenceReport`, test tree): provider, requested model, configured API version, response-status classification, **HTTP status**, **provider request id** (`request-id` response header), provider **stop reason** (raw string), attempt **latency** (adapter-measured wall clock of the single attempt — not time-to-first-token), timeout classification, cache read/creation tokens (provider-reported, `NOT_CAPTURED` when absent — never zero), ledger entry id, `verified`, unmeasured-member count (**"N of 74": canonical + retained members, not canonical alone**), reconciliation, estimated/actual cost status, warning count and error classification. A ledger member that the producer did not measure prints `NOT_MEASURED`; the `0`/`0.0` stored in the entry for such members is a **placeholder and is never shown as a result**. The observation comes from an optional `Consumer<AnthropicMessagesExecutionPort.Observation>` on the adapter: content-free, one call per attempt that reaches the provider-id check, the transport or response parsing (including their typed failures; an unchecked failure while building the request body, and any non-typed failure from parsing, propagate unobserved), provider text surfaced only when it is a short plain identifier, an observer that throws never changes the attempt. Still not captured: time-to-first-token (non-streaming), reasoning tokens, any provider-reported cost (never taken from the provider).

## Usage accounting semantics
Provider-reported, never estimated: `input_tokens`→input, `output_tokens`→output (the API excludes cache tokens from input, so `input_tokens` is the **non-cache** input count, not total input; **the ledger member `retained.actual_input_tokens` is therefore recorded as NOT MEASURED whenever any cache token count above zero is reported**, rather than showing a number that reads as a total; no total is computed or summed, and the provider-reported cache values stay in `input.cached_input`/the usage record. With zero or unreported cache activity it is recorded as before); `cache_read_input_tokens`→cached-input and cache-read; `cache_creation_input_tokens`→cache-write; absent optional members stay `null` (never 0); no reasoning member is reported (`null`); time-to-first-token not measured. Missing, non-integral, negative or non-numeric `input_tokens`/`output_tokens` (or a bad cache member) is a **provider failure with no result** — usage is never fabricated. EAIOC's own token counts (sanitizer counter) stay in the measurement record as estimates and never become provider usage.

## Cost semantics
Cost is never taken from the provider. It is derived by the existing producer from provider usage × the operator-configured `PricingDefinition` (rates and currency are configuration, never code). With no configured price the cost is **not measured** (never zero, never assumed). Any real P0 ledger entry is `verified = false` by design (58 canonical members cannot all be measured in P0); a successful HTTP call does not verify anything.

## Failure behaviour (all tested; provider-attempt = exactly one HTTP request, never retried)
Timeout → `ExecutionTimeoutException` (`PROVIDER_TIMEOUT`); connection failure, any non-200 (incl. 4xx, 429, 5xx), invalid JSON, wrong shape, bad usage → `ExecutionProviderException` (`PROVIDER_ERROR`). Either way the layer records an unverified ledger entry, returns no response, and — Q9 — **the failed first execution consumes its request id** (a resubmission is `REJECTED_DUPLICATE`; no retry/reset semantics exist and none were built). No durable idempotency is claimed; duplicate admission stays best-effort (see `REM-P0.6.C-01` residuals). `timeoutMs` bounds the whole exchange (headers and body; a stalled body times out) and the body is capped at 4 MiB (larger = provider failure); an unchecked transport exception, a request for another provider id, duplicate JSON keys and non-integral/huge usage numbers are all typed provider failures. The config rejects header-unsafe credentials and any base URL with a path, user info, query or fragment. Empty provider content is preserved with its usage. Unknown `stop_reason` maps to `ERROR` (a returned, billable result). Logs carry ids, status and latency only.

## API version
`anthropic-version` defaults to `2023-06-01`. Checked 2026-11-28 against Anthropic's published version history (`platform.claude.com/docs/en/api/versioning`): `2023-06-01` is still listed and preserved; the newest version is `2026-10-21` (recommended "whenever possible"). `2026-10-21` removes `temperature`/`top_p`/`top_k`, rejects `document` blocks in assistant turns and `citations` in user text — **this adapter sends none of those** (a test pins that), so moving to it is a one-variable change (`EAIOC_ANTHROPIC_VERSION=2026-10-21`). It is deliberately *not* adopted by default here: changing API version is a separate operator decision, and nothing has been exercised against the live API under either value.

## Pre-live hardening (`REM-P0.6.C-03`, 2026-11-28; no live call made)
- **Oversized-body test** now streams a *valid, parseable* body (non-whitespace) over the 4 MiB cap; a 1 MiB valid control succeeds, so only size discriminates (mutation-checked: raising the cap makes it fail). The earlier whitespace body would have failed parsing even with no cap.
- **Credential/base URL:** non-official base URL needs the explicit opt-in above; redirects are never followed and a test proves a 307 target is never contacted and never sees the key.
- **Stalled body:** on timeout the transport cancels the request and **closes the response stream**; a test observes the server seeing the connection drop (mutation-checked). Limitation, stated honestly: the JDK does not document that cancelling a dependent future releases the reader, so cleanup rests on the stream close; the shared `HttpClient` is not closed per call and a caller-visible timeout is not by itself proof of thread release in every state (e.g. while still connecting).
- **Exception classes:** over-size, I/O failure and unchecked transport defects are logged under distinct events (`PROVIDER_RESPONSE_TOO_LARGE`, `PROVIDER_CONNECTION_FAILED`, `PROVIDER_TRANSPORT_DEFECT` — class name only); all remain typed fail-closed failures with nothing echoed.
- **JSON:** trailing tokens, nested duplicate keys, exponent/huge/fractional usage and very deep nesting are rejected (tested).
- **Guards:** recursive import scan with the HTTP-client exemption narrowed to the single file `JdkHttpTransport.java`; the adapters tree may hold only the `anthropic` sub-package with its four registered files; no source outside it may reference it.

Known consequences (disclosed, not defects): a real run that reports any cache tokens above zero records `retained.actual_input_tokens` as not measured, so such an entry is `verified = false` (already the case for every real P0 entry); an explicit default port (`https://api.anthropic.com:443`) is treated as non-default and needs the opt-in (fail-closed); a timeout while still connecting or awaiting headers has no body stream to close; the timing-based tests (stall deadline, connection-drop probe) have wide margins but remain load-sensitive. Independent review of this change: PASS WITH REQUIRED FOLLOW-UP; the one MEDIUM (a close-detection test that could pass without client cleanup) was fixed by switching the probe server to chunked encoding and re-running the mutation (test fails with the cleanup removed, passes with it).

## Limitations / open decisions
- **Request A (open):** a non-null policy `max_cost_per_request`/`max_monthly_cost` has no stated currency and still BLOCKs; pricing carries its own configured currency.
- **Request B (open, not closed here):** no certified tokenizer; any request with a cost cap or input limit still fails closed. Provider-reported usage here is post-execution data; it does not certify a pre-execution token bound.
- **ADR-0005 (`PROPOSED`):** this slice is implementation evidence for it: adapter boundary = `ExecutionPort` in `providers.adapters.anthropic`; secrets = environment variables; one attempt, no retry; errors mapped to the two typed failures; model chosen per request by the caller; limits listed here. Ratification needs the operator.
- `provider_hints` are ignored; the returned `modelId` is the requested id (not the provider-echoed string — it is the pricing key; the echoed `model` is surfaced only as `Observation.providerServedModel`, observational evidence when it is a short plain identifier, never used by accounting or pricing, so an aliased request still prices against the requested id); one non-streaming user message; no tools, caching requests or system role structure (the assembled prompt is one flattened user message — interim, `REM-P0.6.C-01`).
- No real-provider call has been made by this change; wire-format fidelity is verified only against the documented API shape and a loopback imitation. *(Later, separate event: one operator-reported live call, C-04B, 2026-11-28 — retrospective evidence record, all facts reported, not a verification of this adapter: `docs/evidence/live-provider/C-04B-First-Live-Anthropic-Invocation.md`.)*
- `SOURCE-GAP-EXECPLAN-40` is not closed. Durable audit sink, durable ledger, atomic duplicate admission: unchanged.
- A narrow exemption in `ExecutionPortScopeTest` (JDK HTTP client allowed only under `providers/adapters/anthropic/`) and a `pom.xml` JSON dependency were made on the operator's explicit decision of this session.

## Tests
`mvn -o test` (full; no network beyond loopback). Targeted: `-Dtest=AnthropicMessagesExecutionPortTest` (adapter, scripted transport + loopback server), `-Dtest=RealProviderAdapterIntegrationTest` (real composition root + real adapter + loopback provider: usage → ledger, failures, no-leak).
