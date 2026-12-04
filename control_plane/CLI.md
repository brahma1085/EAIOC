# EAIOC command line (local development tool)

Runs **one request per process** through the EAIOC central execution layer: policy gate, prompt
assembly, a provider adapter, output controls and the in-memory ledger. Plan reference:
`REM-P0.6.C-05`. It is not a production service.

## Read this first

- **Synthetic, non-sensitive input only.** `containsPii=false` is *your declaration*. It is not PII
  detection. The input is not inspected for PII, and undeclared PII is not detected, scrubbed or
  protected, and the tool cannot guarantee that it is absent. No new enterprise policy enforcement
  is implemented or claimed.
- `tenantId` and `organizationId` are labels you type. There is no authentication, authorization or
  tenant isolation. The policy file is not an enterprise policy authority.
- A run against a real provider endpoint **can cost money**. There is no cost cap. The output-token
  cap is not a spend limit.
- Use standard output **only when the exit code is 0**.

## Build

From `control_plane/` (Java 25, Maven):

```
mvn -o clean verify
```

The executable jar is `target/control-plane-0.1.0-SNAPSHOT.jar`. `verify` also runs the packaged
tests (`PackagedCliIT`) against a loopback server with a fake key.

## Run

```
java -jar target/control-plane-0.1.0-SNAPSHOT.jar --help
java -jar target/control-plane-0.1.0-SNAPSHOT.jar --validate --config run.properties --policy policy.properties
java -jar target/control-plane-0.1.0-SNAPSHOT.jar --run --config run.properties --policy policy.properties \
     [--pricing pricing.properties] [--input prompt.txt] [--correlation-id my-id]
```

| Flag | Meaning |
|---|---|
| `--help` / `--validate` / `--run` | Exactly one is required. |
| `--config <file>` | The run file. Required except with `--help`. |
| `--policy <file>` | The policy file. Required except with `--help`. |
| `--pricing <file>` | Optional. Without it no price is assumed. |
| `--input <file>` | UTF-8 request text. Without it `--run` reads standard input. |
| `--correlation-id <id>` | Optional. Defaults to the generated request id. |

No file is looked up by default. Input is sent unaltered. Empty or blank input is refused.

`--validate` checks the files (and the input file, if given) and that the provider id is registered.
It reads no provider setting or credential, calls nothing and **does not run the policy gate**, so a
configuration that validates can still be refused with exit 3.

On Windows PowerShell, prefer `--input`: piping text may change its encoding.

## Provider settings (environment only)

| Variable | |
|---|---|
| `EAIOC_ANTHROPIC_API_KEY` | Required. The only place the credential is read from. |
| `EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS` | Required. |
| `EAIOC_ANTHROPIC_BASE_URL` | Required (`https://api.anthropic.com` for the official endpoint). |
| `EAIOC_ANTHROPIC_VERSION` | Required (for example `2023-06-01`). |
| `EAIOC_ANTHROPIC_CONNECT_TIMEOUT_MS` | Required. |
| `EAIOC_ANTHROPIC_ALLOW_NON_DEFAULT_BASE_URL` | Must be `true` for any non-official address, loopback included. |

The command line uses no built-in default for these. A missing or blank one ends with exit 7.
The provider is chosen by `providerId` in the run file; the only registered id is `anthropic`.
There is no default provider and no fallback.

Do not put the key in a file in the repository. **JVM debug options** such as
`-Djdk.httpclient.HttpClient.log=headers` or `-Djavax.net.debug=all`, including ones injected through
`JAVA_TOOL_OPTIONS`, can print request headers, and the key with them. Unset them.

The other application entry point (`EaiocApplication`) would also create a provider if
`EAIOC_PROVIDER` were set. The command line ignores that variable.

## Configuration files

Java properties syntax, UTF-8. Examples: `examples/cli/`. Every value comes from your file: nothing is
defaulted. Unknown keys, duplicate keys and blank values are refused. An absent optional key means *no
value*. A list is comma-separated; `[]` is an explicitly empty list.

**Run file** — required: `schemaVersion`, `applicationId`, `providerId`, `modelId`, `timeoutMs`,
`maxOutputTokens`, `assemblyOverheadTokens`, `level`, `containsPii`, `minQualityScore`, `qualityTier`
(`DRAFT|STANDARD|HIGH|CRITICAL`), `allowDegraded`, `validationRequired`, `interactive`, `taskId`,
`tenantId`, `organizationId`. Optional: `piiCategories`, `dataResidency`, `maxE2eLatencyMs`,
`maxTtftMs`.

**Policy file** — required: `policyId`, `policyVersion`, `schemaVersion`, `tenantId`,
`organizationId`, `effectiveFrom` (for example `2026-01-01T00:00:00Z`), `enabledStages`,
`disabledStages`, `optimizationDepth` (`MINIMAL|STANDARD|DEEP`), `requireNetSavings`,
`modelAllowlist`, `modelDenylist`, `defaultModelId`, `cascadeEnabled`, `minQualityScore`,
`minTaskSuccessRate`, `maxRegressionDelta`, `exactCacheEnabled`, `semanticCacheEnabled`,
`semanticSimilarityThreshold`, `cachePiiProhibited`, `piiHandling`, `complianceFrameworks`,
`rolloutPct`, `shadowMode`, `createdBy`, `changeReason`. Optional: `effectiveUntil`, `maxInputTokens`,
`maxOutputTokens`, `maxCostPerRequest`, `maxMonthlyCost`, `maxE2eLatencyMs`,
`maxOptimizationOverheadMs`, `dataResidency`, `approvedBy`.

**Pricing file** (optional) — required: `providerId`, `modelId`, `pricingVersion`, `currency`,
`inputPricePer1k`, `outputPricePer1k`, `supportsReasoningControls`, `provenance`. Optional:
`cachedInputPricePer1k`, `reasoningPricePer1k`, `outputLimitTokens`.

### Refused requirements (exit 2)

The application does not enforce these, so it refuses them instead of ignoring them:

- `level` other than `PUBLIC`; `containsPii` other than `false`; a non-empty `piiCategories`
- any `dataResidency` key, in either file, an empty list included (omit the key)
- `validationRequired=true`
- a non-empty `modelAllowlist`, `modelDenylist`, `enabledStages`, `disabledStages` or `complianceFrameworks`
- `piiHandling` other than `BLOCK`; `shadowMode=true`; any `maxMonthlyCost`
- `rolloutPct` other than `1.0` (full coverage; staged rollout is not implemented). The number is
  compared exactly as written: `1` and `1.000` are one, `1.0000000000000000001` is not
- different `organizationId` values in the two files

Different `tenantId` values are blocked by the policy gate (exit 3). That is a consistency check, not
authentication. `maxCostPerRequest` and `maxInputTokens` are accepted by the files but the gate blocks
them (exit 3), because no currency basis and no production tokenizer exist.

### What the policy file actually enforces

Only these: the tenant match, the effective window, structural validity, `maxInputTokens`,
`maxOutputTokens`, `maxCostPerRequest` (the existing gate) and the refusals above (the command line).
**Every other policy field is accepted and not enforced**, for example `requireNetSavings`,
`cachePiiProhibited`, the cache and cascade settings, the quality thresholds, `maxE2eLatencyMs` and
`maxOptimizationOverheadMs`.

Values containing control characters (line breaks included) are refused in files and flags. A pricing
file whose `providerId`/`modelId` differ from the run file is accepted but does not apply; the report
says `pricing_applies=no`.

### What the command line fills in itself

These are fixed constants of this tool, not configuration defaults:

| Request field | Value |
|---|---|
| `requestId` | A new random UUID per run |
| `correlationId` | `--correlation-id`, otherwise `requestId` |
| `requestType` / `iterationNumber` / `bypassOptimization` | `GENERIC_LLM` / 0 / false |
| `complianceRequirements`, `metadata` | Empty |
| `agentId`, `sessionId`, `workflowId`, `parentTaskId`, `agentState`, `freshnessRequirements`, `ttlMs` | Absent |
| `systemContext`, `developerContext` | Absent |
| `timestamp` | The instant the request is built |
| Output schema | No required fields (no schema validation) |

## Output

- **Standard output:** the accepted response, byte for byte in UTF-8, with nothing added. Nothing else.
- **Standard error:** logs, then the report. Neither holds the prompt, the response or the key.

### Lifecycle status is not acceptance

`central_status` is the central layer's lifecycle status. `COMPLETED` there, and in the log lines,
does **not** mean the response was accepted: a content-filtered, errored, tool-call, truncated or
missing-reason response, or one whose text is empty or only whitespace, is `COMPLETED` for the central
layer and **withheld** by the command line.
Read `response_disposition` and the exit code. They are the last lines of the report.

A response is accepted only when the provider finished with `STOP`, nothing truncated it and its text
is not blank. **Blank** means Java's `String.isBlank()`: empty, or only characters Java counts as
whitespace (space, tab, line breaks and the like). Non-breaking spaces (U+00A0, U+2007, U+202F),
U+0085, zero-width characters and a byte-order mark are **not** counted, so text made only of those is
still accepted. A provider reply with no text block at all is blank. A blank response exits 6 with
nothing on standard output; the provider ran, may have billed, and nothing is retried. The
output controls count tokens with their own local estimator, so a response the provider finished with
`STOP` can still exceed `maxOutputTokens` by that count; it is then withheld (exit 6). The report says
which mechanism truncated.

### Exit codes

| Code | Meaning | What to do |
|---|---|---|
| 0 | Accepted and written (also: `--help` printed, `--validate` passed) | A rerun is a new execution and may bill again. |
| 1 | Unexpected error before execution | No provider call was made. |
| 2 | Configuration or usage refusal | Fix the input. Nothing ran. |
| 3 | Policy gate block, or duplicate | No provider call was made. |
| 4 | Provider failed with a definite answer | `DEFINITELY_NOT_EXECUTED`: it did not run. `NON_RETRYABLE`: do not rerun unchanged; execution or cost is unknown. |
| 5 | **Outcome unknown** | **Do not rerun automatically.** The provider may have executed and billed. Check with the provider. |
| 6 | Response rejected or withheld | The provider ran. A rerun may bill again. |
| 7 | Provider unavailable, or failed closed before it | No provider call was made. |

Codes 8 and above are not used. A JVM or operating-system code (including a JVM that cannot start,
which may itself return 1, or an interrupted or killed process) is outside this table: if execution
may have started, treat the outcome as unknown.

**Write failures (exit 5).** The response is written and confirmed before the report. If writing the
response fails, standard output may hold **partial** text. If writing the report fails after the
response, standard output holds the **whole** response. Neither is an accepted result, and when
standard error itself is broken the exit code is the only signal.

## Limitations

- No production tokenizer for the pre-execution gate: **cost caps and input-token limits are unavailable.**
- Output controls count with a local `cl100k_base` estimator, not the provider's tokenizer.
- No price is assumed. Without a pricing file there is no estimate; non-USD pricing yields no estimate.
- The ledger and duplicate protection are in memory and **end with the process**. A rerun is a new
  request with a new id: nothing prevents paying twice.
- Only the policy checks listed above are enforced.
- `--validate` does not run the policy gate.
- An error or content-filtered provider response is not a success.
- The other entry point (`EaiocApplication`) would also create a provider if `EAIOC_PROVIDER` is set.
- No retries.
- Configuration files and input are read whole into memory. **No size limit** is enforced.
- No schema validation and no structured-output conformance.
- Staged rollout is not implemented.
- Latency requirements, `minQualityScore`, `qualityTier` and `allowDegraded` are accepted but not
  enforced; only the request timeout applies.
- UTC clock. Provider response bodies are capped at 4 MiB (a larger one ends with exit 5). Redirects
  are not followed.
- No system or developer prompt; no new optimization; duplicate-block removal stays off.
- No durable audit record.
- Measurements not taken show `NOT_MEASURED`; ledger entries are `verified=false`. **No savings are
  measured or claimed.**
- Not demonstrated against a live provider.
- Startup builds the whole application for one request, so it takes seconds, and much longer on a
  loaded machine.
