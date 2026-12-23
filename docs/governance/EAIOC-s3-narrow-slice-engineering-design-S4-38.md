# EAIOC S3 Narrow-Slice Engineering Design — S4-38

Status: **PROPOSED DESIGN — NOT APPROVED, NOT REGISTERED, NOT IMPLEMENTATION-AUTHORIZED.** Combines the verified as-built behavior (`EAIOC-s3-as-built-and-backlog-S4-36.md`), the safety contract (`EAIOC-s3-safety-contract-S4-37.md`) and the agent-proposed Architect answers (`EAIOC-s3-architect-decision-records-S4-38.md`). Every rule marked PROPOSED depends on an unanswered decision named beside it. Where a rule is marked "OPEN CHOICE" two values are specified and tested; the design does not pick for the Architect or the Product Owner. Nothing was run. Labels: SOURCE-STATED / DERIVED / PROPOSED / UNRESOLVED. Paths: M = `control_plane/src/main/java/com/eaioc/controlplane/`, T = `control_plane/src/test/java/com/eaioc/controlplane/`.

**S4-39 status update (2026-12-24):** the Product Owner approved P1 (with limitations) and S3-P2 (conditionally) on 2026-12-24; the canonical record is the section 'Product Owner decision record — S3 first slice: P1 and S3-P2' in `EAIOC-documentation-decision-packet-20261218.md`. Wording below that describes P1 or S3-P2 as pending, blank or awaiting the Product Owner records the proposal history and is superseded by that record; the approval limits there govern. Nothing else changes: Architect rulings are still awaiting a human, no unit is registered or authorized.

## 1. Purpose and boundary (5.1)

**Problem.** Prompts built from user input can repeat identical blocks (pasted logs, repeated instructions). Removing exact repeats lowers the local token count of the user part without changing the surviving text. TECH-004 estimates 5-40 percent; that is an **unvalidated, uncited** figure and is not claimed.

**First-slice objective.** Provide a default-off, synchronous, assembler-local stage that removes exact repeated blocks from the user-input text, only when a structural gate and a local token recount agree, honours `bypass_optimization`, never touches protected text, and records a content-free, truthfully worded decision. **Measurable outcome:** for a given input, the record shows blocks removed and local token counts before and after (mechanism demonstrated, not benefit).

**In scope.** Exact repeated blocks (non-blank-line runs; a fenced region is one block; at least 40 collapsed characters; case-sensitive; first occurrence kept) in `ControlPlaneRequest.userInput` after the Sanitizer; the six decision statuses; bypass; the seed rule; the content-free record; the slice statement.

**Out of scope.** Near-duplicate and semantic dedup (EC-016, EC-017); `ContextItem[]`/INTF-007; cross-request or cross-tenant comparison; cache; batch or asynchronous operation (TECH-004 and `architecture.md` §47.5 say synchronous; §13.5 makes nothing mandatory); any integration mode of §5.2 (no source maps S3 to a mode; the only reachable entry is the in-process composition root, DERIVED from code); ledger changes; durable audit; AC-052; verified or net savings; default-on; trusted identity; production use.

**Assembler-local and synchronous:** yes (DERIVED; `PromptAssembler.assemble`).

## 2. Input and eligibility contract (5.2)

| Element | Contract | Label |
|---|---|---|
| Request | `ControlPlaneRequest` (M `core/schemas/`): `tenantId`, `organizationId` (non-blank, rejected at construction), `requestId`, `correlationId`, `userInput`, `systemContext`, `developerContext` (`InstructionContext{content, type, stability, tokenEstimate, version}`), `securityClassification` (required, not read by the stage), `bypassOptimization` (boolean, default false, not read today) | DERIVED from code; SOURCE-STATED `interfaces.md` §2.1-§2.2 |
| Sanitizer output | `SanitizerOutput.sanitizedInput`, `tokenCountPost`, counter identity | DERIVED |
| Eligibility owner | the stage itself, as a stage-local deterministic check. **OI-001/OI-002 own the applicability decision in the documents and have no implementable contract**; the stage-local check is a PROPOSAL needing Architect acceptance and does not replace them | SOURCE-STATED owners; PROPOSED check; S3-A7/S3-A8 |
| Enablement | property `eaioc.optimization.duplicate-block-elimination.enabled`, default false; read at bean creation (`ControlPlaneConfiguration` ~93); CLI forces false (`EaiocCli` ~326-331) | DERIVED |
| Bypass | `bypassOptimization == true` ⇒ the stage does nothing (no `decide`, no eliminator, no counter); checked first in `assemble()`; budget gates, Sanitizer and admission are not suppressed (INFERRED; Architect to confirm) | PROPOSED; EC-003; S3-A7; S3-B-17 |
| Identity | tenant and organization are caller-asserted labels; S3 reads neither for any decision; TS-5 neither claimed nor exempted | DERIVED; S3-A3; P1 |
| Stability | `route()` switches on `stability`; a null throws and the assembler fails closed (`PROMPT_ASSEMBLY_FAILED`); the stage is not the failing step | DERIVED |
| Comparison boundary | the seed list passed to both `eliminator.apply` and `DuplicateBlockQualityGate.violation` is one list. **OPEN CHOICE R-SEED:** (c) empty list (no protected text seeds the comparison; Architect agent's preference) or (b) only STABLE and SEMI_STABLE protected texts (S4-37 proposal). Today: all system and developer texts regardless of stability | PROPOSED; S3-A5; S3-B-22 |
| System, developer, user | protected texts are never modified, removed or reordered; user text is the only text transformed; roles are never inferred from content | SOURCE-STATED SEC-001; DERIVED code |
| Protected and volatile regions | regions are routed by the instruction's own `stability` (CACHEABLE PREFIX, SEMI-STABLE REGION, VOLATILE/DYNAMIC SUFFIX); the sanitized user text is appended to the suffix first, then VOLATILE instructions | SOURCE-STATED `architecture.md` §12.2; DERIVED order |

## 3. Transformation contract (5.3)

1. Candidate blocks: runs of non-blank lines of the sanitized input; a ``` or ~~~ fenced region is one block.
2. Equality key: case-sensitive, indentation kept, only trailing whitespace per line and line-ending style ignored, no Unicode normalization. A block is removable only if its whitespace-collapsed length is at least 40 and an equal-key block precedes it (an earlier user block, or an earlier protected block if the seed rule includes it).
3. Retention: the first occurrence; later equal blocks are removed; the separators and surrounding text of kept blocks are unchanged.
4. If every block would be removed the whole input is returned unchanged (`NO_DUPLICATES`; backlog S3-B-11 gives this a distinct reason).
5. Order: counter identity check; elimination; structural gate (10 reason codes); recount must be lower than the Sanitizer's count; apply. Any failure keeps the original.
6. Provenance: the original sanitized text is never altered or stored by the stage; it remains in the request. No `ReversibilityRecord` is produced (INTF-007 types absent).
7. Token contract: counts are local estimates by the Sanitizer's tokenizer identity `JTOKKIT_CL100K_BASE@1.1.0`; equality of identity is required; they are not provider-billed, not a net saving, and the tokenizer is not an approved production tokenizer (Request B open). Concurrency of the shared counter is NOT VERIFIED.
8. No semantic or similarity deduplication.

## 4. Decision and audit lifecycle (5.4)

| Event | Observable by the product today | Where | Notes |
|---|---|---|---|
| E1 candidate evaluated | yes (internal) | `PromptAssembler.decide` | statuses `NO_DUPLICATES`, `REJECTED_*`, `FAILED_OPEN` end here |
| E2 transformation proposed | yes (internal) | eliminator result | not published |
| E3 transformation applied to assembled text | yes | `APPLIED` record; `PROMPT_ASSEMBLED` log (`dedup_status`) | **means applied to the assembled prompt only** |
| E4 post-assembly gate accepted or rejected | yes | `CentralExecutionLayer` step 7 → continue or `blocked(...)` | after E3 today |
| E5 provider request built (admitted for sending) | yes | `CentralExecutionLayer` step 8 | not a record today |
| E6 execution confirmation | yes | `ExecutionOutcome.providerInvoked()`, `status`, ledger entry after the provider result | outside S3 |

Rules (PROPOSED, S3-A6): `APPLIED` is never read as sent, executed or a saving; for the narrowest slice the record is documented as an assembly-time candidate fact and consumers correlate `(tenantId, requestId)` with `ExecutionOutcome` before counting anything (agent-preferred, no publication-order code change); publishing after E4 (changing `PromptAssembler`, `AssembledPrompt`, `CentralExecutionLayer`, `ControlPlaneConfiguration`) is a later improvement. No status for "applied but not admitted" exists in any source and none is invented (UNRESOLVED). A record published before E4 for a request that E4 blocks is consistent with this wording and is not a saving.

## 5. Failure behavior (5.5)

The 16-row table in `EAIOC-s3-safety-contract-S4-37.md` section C governs (F1 to F16), with these S4-38 corrections: F15 a blank tenant or organization cannot be constructed (`ControlPlaneRequest`), so the stage never sees it; F9 a null `stability` is an assembler closed failure. Fail-open (stage failure keeps the original and the request proceeds) holds only for `RuntimeException`; an `Error` propagates (whether `Error` is in fail-open scope is UNRESOLVED). Fail-closed: any identity, authorization, budget-gate or assembler failure. No silent removal of protected instructions (they are never inputs to removal). No optimization when bypass is active. No fabricated outcome for a request the post gate rejects. No blind replay: admission rejects the id of a completed ledgered execution before the stage (a BLOCKed or provably-not-executed attempt is resubmittable); a first execution that may have reached the provider consumes the id, a provably-not-executed one does not, and BLOCK paths write no ledger entry.

## 6. Interfaces and data model (5.6)

Reuse: `ControlPlaneRequest`, `InstructionContext`, `SanitizerOutput`, `TokenCounter`/`JTokkitTokenCounter`, `DuplicateBlockEliminator`, `DuplicateBlockQualityGate`, `DuplicateBlockDecision` (statuses unchanged), `DuplicateBlockDecisionSink`, `AssembledPrompt`, `ExecutionOutcome`.

PROPOSED changes (each needs its decision): (a) `PromptAssembler.assemble` returns early from the stage when `request.bypassOptimization()` is true (S3-A7); (b) the seed list built by R-SEED (S3-A5); (c) a content-free decision shape: status, reason, `removedBlocks`, `tokensBefore`, `tokensAfter`, counter identity, `tenantId`, `requestId`, plus `organizationId` and `correlationId` (S3-A6; field names are existing record members except the two ids, which are the request's own field names); the original and applied text leave the default sink argument; (d) a content-free bypass log field (name PROPOSED; no event type or enum is invented). Nullability: no new nullable member; defaults: stage off, bypass false. No new interface method, enum value, event type or identifier is introduced.

## 7. Acceptance-test matrix (specifications only; none created or run)

Basis labels such as H2, D-6, D-10, D-11, E3, E4 and E7 refer to the defect list in `EAIOC-s3-as-built-and-backlog-S4-36.md` section 8, the H1-H6 table in `EAIOC-s3-source-map-architect-records-S4-36.md` Part C.4 and the case table in `EAIOC-s3-safety-contract-S4-37.md` B2.2; this file does not redefine them.

Notation: **Setup** S, **Input** I, **Expect** X, **Evidence** V, **Basis** B. "Stage on" = property true at the composition root. All offline and deterministic.

| ID | S / I | X | V | B |
|---|---|---|---|---|
| BY-1 | on; bypass false; user text with an eligible duplicate | stage runs; `APPLIED`; counts consistent | record fields | EC-003 |
| BY-2 | on; bypass true; same text | assembled prompt equals the stage-absent prompt byte for byte; no `eliminator.apply`, no `counter.countTokens` call | spy counts; byte equality; no record text | EC-003; S3-A7 |
| BY-3 | on; bypass true; `securityClassification` RESTRICTED | Sanitizer and both gates still run; outcome equals the stage-absent run; **does not claim EC-003's PII-scrubber test** (P0 has none) | outcome equality | S3-A7 |
| BY-4 | bypass true; no duplicates | as BY-2; bypass log field present | log field | PROPOSED |
| BY-5 | bypass true; forced exception in the eliminator | never reached; no `FAILED_OPEN` | no record, no WARN | S3-A7 |
| BY-6 | stage off; bypass true | no change; no stage | prompt equality | EC-003 |
| BY-7 | bypass false; stage on | not suppressed | `APPLIED` | negative |
| IP-1 | STABLE `P`; user `A,U,B`, `U == P` | under (c): `U` retained (`NO_DUPLICATES`); under (b): `U` removed, prefix holds `P` byte-identical | prompt text | S3-A5 |
| IP-2 | SEMI_STABLE `P`; same | as IP-1 | prompt text | S3-A5 |
| IP-3 | VOLATILE `P`; same | `U` retained under both (b) and (c); suffix `A,U,B,P` | prompt text | S3-A5; SEC-001 |
| IP-4 | system and developer hold the same block; user copy | all protected copies retained; user copy per R-SEED | prompt text | SEC-001 |
| IP-5 | user text only `U`; VOLATILE `P` | nothing removed; request not empty | `NO_DUPLICATES` | F-case E4 |
| IP-6 | `stability` null | assembler fails closed `PROMPT_ASSEMBLY_FAILED`; no partial prompt; no record published | outcome status | DERIVED |
| IP-7 | `P` of 39 and of 40 collapsed characters | 39 never eligible; 40 eligible | status | existing boundary |
| IP-8 | bypass true; VOLATILE `P` | no analysis; prompt equals the stage-absent prompt | prompt equality | S3-A7 |
| IP-9 | any | no log line, record `toString` or exception message contains block text | log capture | root rule 6; S3-A6 |
| IP-10 | STABLE `P`; user text quotes `P` as the object of a question (E7) | under (c): both retained; under (b): the question loses its object: **expected harm recorded, not accepted**; the Architect rule decides | prompt text | Architect correction |
| LC-1 | on; duplicate; post gate allows | `APPLIED`; provider receives the deduplicated text | provider request; record | PS §9 |
| LC-2 | on; duplicate; post gate BLOCKs | a record may exist and reads "assembly-time"; **no outcome or ledger entry claims sent, executed or saved**; the pre-admission `PROMPT_ASSEMBLED` line is documented as an assembly-time fact and, after S3-B-23, carries no field named "saved"; no provider call; `BLOCKED_BY_POLICY_GATE`. (Live code today logs `dedup_tokens_saved` before the post gate, so LC-2 cannot pass until S3-B-23) | outcome; no ledger entry; log field names | S3-A6; S3-B-23 |
| LC-3 | post gate throws | `FAILED_CLOSED / POST_ASSEMBLY_GATE_FAILED`; no provider call | outcome | DERIVED |
| LC-4 | pre-assembly gate BLOCKs | stage never runs; no record | no record | DERIVED |
| LC-5 | sink throws | request unaffected; one WARN with the class name only | outcome; log | DERIVED |
| LC-6 | replay of an id consumed by a ledgered execution (completed or outcome-uncertain; an in-flight duplicate is rejected as `DUPLICATE_REQUEST_IN_FLIGHT`) | rejected by admission (step 1, ledger existence) before the stage; no second record | outcome | DERIVED |
| LC-6b | resubmission of an id whose first attempt was BLOCKed or provably not executed | not rejected (a BLOCKed request writes no entry and is resubmittable, `CentralExecutionLayer` Javadoc ~85-88); the stage runs again; a new record is published; no state is shared | outcome; second record | DERIVED |
| LC-7 | forced `RuntimeException` | `FAILED_OPEN`; original sent; request completes | record; prompt | root rule 2; EC-114 |
| LC-8 | any | default sink argument carries no request text | field inspection | S3-A6 |
| LC-9 | admitted `APPLIED` request | ledger entry stays `verified=false`; no saving field | ledger | INTF §43.14 |
| TS-A1 | blank or null tenant or organization | rejected at construction (existing `ControlPlaneRequestTest`) | existing tests | ALREADY IMPLEMENTED |
| TS-A2 | any decision | carries the request's organization and correlation ids (if S3-B-08 adopted) | record | S3-A6 |
| TS-A3 | input fully duplicating protected text | `NO_DUPLICATES` with the distinct reason (S3-B-11) | reason code | S3-B-11 |
| TS-A4 | 32 threads, one assembler | identical outputs; no time or heap bound claimed | outputs | D-11 |
| TS-I1 | two tenants with identical user text, one assembler | no state shared: each decision depends only on its own request | record per tenant | no cross-request state |
| TS-I2 | caller-asserted tenant label is wrong | stage output unchanged; the record carries the asserted label; no isolation claim | record | P1 |
| TS-K1 | same input twice | identical `after` count (determinism under the pinned counter identity) | counts | `deterministicAndIdempotent` |
| TS-K2 | counter identity differs from the Sanitizer's | `REJECTED_COUNTER_MISMATCH`; original kept | status | existing |
| TS-K3 | gate configured with a cost cap or input limit and no certified tokenizer | request BLOCKed by the gate (Request B), unrelated to the stage; **demonstration needs no cap and a null `max_cost_per_request`** | outcome | H2 |
| TS-E1 | default configuration | stage absent; prompt identical to before | prompt | CPC ~93 |
| TS-E2 | CLI with any configuration | stage stays off | property map | EaiocCli ~326-331 |
| TS-E3 | composition root with the property true | stage runs | record | CPC |
| TS-F1 | each fail-open and fail-closed row F1-F16 | outcome as the table states | outcome and record | safety file C |

## 8. Delivered result and honest limits

An assembler-level demonstration is possible without a provider. An end-to-end demonstration through `CentralExecutionLayer` needs a deterministic test adapter or a provider decision, an operator-supplied `AssemblyOverhead`, a request with no cost cap or input limit and a policy with a null `max_cost_per_request`. No reliable benefit measurement is possible with the current tokenizer status. The slice proves a safe mechanism, not a saving.

PRODUCT OWNER DECISIONS: AWAITING REVIEW — NONE APPROVED OR APPLIED.
