# EAIOC S3 Safety and Behavior Contract — S4-37

Status: **PROPOSED — NOT APPROVED. Documentation only.** Nothing here changes code, a source document, the plan or a decision. Live baseline: `main` = `origin/main` = `18c7b75` at start, tree clean. Builds on `EAIOC-s3-as-built-and-backlog-S4-36.md`, `EAIOC-s3-source-map-architect-records-S4-36.md`, `EAIOC-s3-product-owner-briefs-S4-36.md`, `EAIOC-s3-design-completion-S4-36.md`. Code paths were re-read live in S4-37 (`control_plane/src/main/java/com/eaioc/controlplane/`: `prompt_assembler/PromptAssembler.java`, `prompt_assembler/DuplicateBlockDecision.java`, `prompt_assembler/DuplicateBlockDecisionSink.java`, `application/CentralExecutionLayer.java`, `core/schemas/ControlPlaneRequest.java`, `core/schemas/InstructionContext.java`). Nothing was built or run. Labels: SOURCE-STATED / DERIVED / INFERRED / PROPOSED / UNRESOLVED / NOT APPLICABLE.

**S4-39 status update (2026-12-24):** the Product Owner approved P1 (with limitations) and S3-P2 (conditionally) on 2026-12-24; the canonical record is the section 'Product Owner decision record — S3 first slice: P1 and S3-P2' in `EAIOC-documentation-decision-packet-20261218.md`. Wording below that describes P1 or S3-P2 as pending, blank or awaiting the Product Owner records the proposal history and is superseded by that record; the approval limits there govern. Nothing else changes: Architect rulings are still awaiting a human, no unit is registered or authorized.

## 0. Live corrections to S4-36 text found while reading the code (S4-37)

1. **Where `bypass_optimization` lives (SOURCE-STATED, code-verified).** `interfaces.md` line 221 (`ControlPlaneRequest`, §2.1): `bypass_optimization: boolean // Default false`. The Java record `ControlPlaneRequest` carries it as `boolean bypassOptimization` (line 68). A grep over `control_plane/src/main` finds no read of `bypassOptimization` anywhere: the Sanitizer, `CentralExecutionLayer`, `PromptAssembler` and the stage all ignore it. S4-36 said the stage "never reads" it; the wider fact is that **no production class reads it**.
2. **"Falsely APPLIED" needs a precise statement.** Today `APPLIED` means "the eliminator's result was accepted for the assembled prompt". The `PROMPT_ASSEMBLED` line says "prompt assembly completed" and does not say the prompt was sent. The defect is not a false statement at the assembler level; it is that the record is published inside `assemble()` (`PromptAssembler.java` publish after `logAssembled`) before the post-assembly gate (`CentralExecutionLayer.java` step 7), so a consumer who reads `APPLIED` as "the request was optimized and sent" is misled whenever the post gate then BLOCKs or the provider is never reached. See B3.
3. **The VOLATILE case is an ordering/coherence defect, not a SEC-001 violation (DERIVED).** SEC-001 says no optimization may bypass system/developer security instructions (PS §10; ES SEC-001 line 2060). In the VOLATILE case the protected instruction is retained verbatim and routed by its own `stability`; what changes is the user's text (a block is removed) and the retained instruction's position relative to it. S4-36 called it "LOW-MEDIUM"; that rating stands. See B2.
4. **The assembler throws on an absent `stability` regardless of the stage.** `route()` switches on `instruction.stability()`; a null throws `NullPointerException` outside `decide()`'s try block, and `CentralExecutionLayer` maps an assembler `RuntimeException` to `FAILED_CLOSED / PROMPT_ASSEMBLY_FAILED` (step 6). So absent or null region metadata is a closed failure of the assembler, not a fail-open of the stage (DERIVED from code; no test was run).

---

## B1. `bypass_optimization` contract (EC-003, severity HIGH)

### B1.1 What the sources say

| Question | Answer | Label and source |
|---|---|---|
| What is the field? | Required boolean on `ControlPlaneRequest`, default false, in the "OPTIMIZATION HINTS" block | SOURCE-STATED `interfaces.md` §2.1 (line 221) |
| Hard bypass or preference? | A hard suppression of optional stages: "Skip all optimization stages flagged `security_mandatory = false`" | SOURCE-STATED EC-003 Expected Behavior 1 |
| What it must never do | Bypass `SECURITY_MANDATORY` stages (PII scrubber, authorization check, security-instruction preservation); "must never bypass required security transformations" | SOURCE-STATED EC-003 Why It Matters, Expected Behavior 2 |
| Where it is evaluated | "At optimization plan construction, separate stages into OPTIMIZATION_OPTIONAL and SECURITY_MANDATORY" | SOURCE-STATED EC-003 Detection. No `OptimizationPlan` builder exists in code (`OptimizationPlan` is "explicitly incomplete", CORE-GAP-03/-04), so the nearest existing decision point is a DERIVED choice |
| Does bypass stop analysis and mutation? | A skipped stage does not run, so it neither analyses nor mutates | DERIVED from "skip"; no source says it in those words |
| Required record | Log which stages were bypassed and which executed; the plan records `bypass_optimization = true` with the executed mandatory stages; metric `optimization.bypassed_count` +1; audit entry with `bypass_reason` and `stages_executed` | SOURCE-STATED EC-003 Expected Behavior 3-4, Observability. `bypass_reason` has no field anywhere in `ControlPlaneRequest` (UNRESOLVED) |
| Failure of a mandatory stage | Reject with `SECURITY_STAGE_FAILURE`; never fall through to the provider | SOURCE-STATED EC-003 Fallback. The code has no such code in S3's path; `CentralExecutionLayer` returns `FAILED_CLOSED` (DERIVED difference of naming only) |
| Who may set it | The caller ("caller convenience shortcut; developer debugging; performance-sensitive path") | SOURCE-STATED EC-003 Trigger. No rule restricts who may set it (UNRESOLVED) |
| May fail-open override it | Fail-open means "continue with unoptimized content" (EC-114, `edge-cases.md` line 4274; `architecture.md` §30); bypass also yields unoptimized content, so there is no path in which fail-open would re-enable an optimization | DERIVED. No source states the interaction |
| Is the stage "optional" and the central budget gate "mandatory"? | EC-003 names PII scrubbing, authorization and security-instruction preservation as mandatory. The budget gate is not named. It is a policy enforcement (SEC-011: budget logic must not substitute for authorization) | INFERRED: treat the gate as not suppressed by bypass; **UNRESOLVED**, route to S3-A7 |

### B1.2 Truth table (PROPOSED contract; "current" column is the as-built behavior)

`enabled` = property `eaioc.optimization.duplicate-block-elimination.enabled` at the composition root. The field is a primitive `boolean` in the Java record, so null or malformed values cannot occur at this layer (DERIVED from the record). A raw ingress that could produce them does not exist in the repository (the CLI forces the stage off, `CliConfiguration`, and builds the request itself); malformed-input behavior is therefore NOT APPLICABLE until an ingress contract exists.

| # | `enabled` | `bypass_optimization` | Mandatory stages (Sanitizer, admission, budget gates, output controls) | S3 stage | Decision record | Current behavior | Status |
|---|---|---|---|---|---|---|---|
| 1 | false | false | run | not constructed | none | conformant | matches |
| 2 | false | true | run | not constructed | none required by EC-003 beyond the bypass record | stage absent, so nothing to suppress; bypass is unrecorded | gap only in bypass recording (EC-003 observability), not in S3 |
| 3 | true | false | run | runs | decision per B3 | runs | matches |
| 4 | **true** | **true** | run | **must not run** (no analysis, no mutation) | **a bypass record without request text**; whether it is a `SKIP` outcome is S3-A6 | **the stage runs and can mutate the user input** | **NON-CONFORMANT to EC-003 (HIGH)** |
| 5 | true | true, and a policy requires the optimization | run | UNRESOLVED | UNRESOLVED | runs | no source says whether a policy can make an optimization mandatory over a caller's bypass; S3-A7 |
| 6 | true | true and `security_classification` RESTRICTED or PII-scrub required | INFERRED run (EC-003 names a PII scrubber, an authorization check and security-instruction preservation; P0 has only a no-op normalization Sanitizer, no PII scrubber and no authorization stage, so those stages do not exist to be run) | must not run | as row 4 | stage runs; the Sanitizer and gates run regardless of the flag because nothing reads it (DERIVED) | EC-003's mandatory-stage half is INFERRED, not demonstrated, in P0; the optimization half is not met |

### B1.3 Proposed contract (PROPOSED; needs S3-A7)

1. When `bypass_optimization` is true the stage does not call `decide()`, the eliminator or the counter. The user text, its token count and the assembled prompt are byte-identical to the stage-absent result.
2. The check is made at the start of `assemble()` (smallest conformant point; alternatives: in `CentralExecutionLayer` before step 6, or in a future plan builder, which is where EC-003 puts it).
3. The bypass is recorded content-free: tenant, request id, `bypassed = true`, the stage id, the executed mandatory stage list is established by `CentralExecutionLayer` (sanitize, gates) and not by the stage. Where it is written (log field, decision outcome `SKIP`, outcome object) is S3-A6/S3-A7.
4. Bypass never suppresses the Sanitizer, request admission, the pre- and post-assembly budget gates or output controls (INFERRED; S3-A7 to confirm for the budget gates).
5. No fail-open path re-enables an optimization against a set bypass.
6. Setting bypass is not authorized or restricted by any contract today. S3 makes no claim about who may set it.

### B1.4 Alternatives (for S3-A7; PROPOSED)

(a) Honour the flag in the stage only (smallest; changes the approved `PromptAssembler`, needs a registered unit). (b) Honour it in `CentralExecutionLayer` by passing an assembler variant or flag (wider; changes a second approved class). (c) Declare the gap a Product Owner-accepted non-conformance for a default-off interim stage (no code; EC-003 HIGH stays open; the stage is unreachable from the CLI and off by default, so exposure is limited to composition-root operators who enable it). (d) Defer to a plan builder (blocked on `OptimizationPlan`, CORE-GAP-03/-04). Recommendation: (a), PROPOSED, medium confidence; (c) is acceptable only as a time-limited, recorded Product Owner decision.

### B1.5 Acceptance cases

| ID | Given | Then |
|---|---|---|
| BY-1 | `enabled`, bypass false, user text with an eligible duplicate | stage runs; decision as in B3 |
| BY-2 | `enabled`, bypass true, same text | the assembled prompt equals the stage-absent prompt byte for byte; no `originalText` in any record; `eliminator.apply` and `counter.countTokens` are not invoked (verify with a spy) |
| BY-3 | bypass true, `RESTRICTED` classification | Sanitizer and both gates still run; request outcome unchanged from the stage-absent run |
| BY-4 | bypass true, no duplicates | same as BY-2; the bypass record is still produced |
| BY-5 | bypass true, forced `RuntimeException` in the eliminator | the exception is never reached; no `FAILED_OPEN` record |
| BY-6 | bypass true, setting off | no change in behavior; the bypass is recorded per the S3-A6/S3-A7 answer |
| BY-7 (negative) | bypass false, stage on | the stage is not suppressed |

---

## B2. Instruction priority and volatile-region preservation

### B2.1 What the sources say

| Topic | Fact | Label and source |
|---|---|---|
| Representation | `InstructionContext{content, type: SYSTEM/DEVELOPER/USER, stability: STABLE/SEMI_STABLE/VOLATILE, token_estimate, version}` | SOURCE-STATED `interfaces.md` §2.2 (line 235); Java record `core/schemas/InstructionContext` identical |
| Authoritative requirement | "No optimization may bypass system/developer security instructions" | SOURCE-STATED PS §10 SEC-001; ES line 2060; `architecture.md` §44.2 maps SEC-001 to §12.2 |
| Region layout | CACHEABLE PREFIX (system instructions, stable developer policy); SEMI-STABLE REGION; VOLATILE/DYNAMIC SUFFIX ("current user request, current retrieved context, current tool results, current task state") | SOURCE-STATED `architecture.md` §12.2 |
| Assembler duty | "Preserve required security/policy instructions" | SOURCE-STATED `architecture.md` §12.2 |
| Who decides region | The instruction's own `stability`, not its `type` (HD-CG-P0.5 decisions) | SOURCE-STATED in CLAUDE.md capability 5 record; DERIVED in code `route()` |
| Order inside the suffix | the sanitized user input is appended first, then VOLATILE system and developer instructions | DERIVED from `assemble()` (user text appended before `route`) |
| What the stage may transform | user-input text only; protected text (system and developer `content`) is only a comparison seed | DERIVED from `decide()` and the eliminator; SOURCE-STATED limit in the experiment note |
| Is text equality across roles an authorized basis for removal | **No source says so or forbids it** | UNRESOLVED (SILENT) |
| Behavior when `stability` or `type` is null | the assembler throws `NullPointerException` in `route()`; the central layer maps it to a closed failure | DERIVED from code |
| Marker for "security-classified" blocks inside user text | none; protection is keyed to the system and developer roles only; SOURCE-GAP-EXECPLAN-44 | SOURCE-STATED gap |

### B2.2 Before and after (synthetic placeholders only; no real prompt content is used)

Let `P` be a protected instruction block of at least 40 collapsed characters and `U` a user block with `U == P` byte for byte after the stage's key rules; `A` and `B` are other user blocks.

| Case | Protected `P` stability | Input user text | Assembled order today | Duplicate removed | Consequence |
|---|---|---|---|---|---|
| E1 | STABLE | `A, U, B` | prefix: `P`; suffix: `A, B` | `U` | retained copy precedes the user text; "first occurrence kept" holds in assembled order |
| E2 | SEMI_STABLE | `A, U, B` | semi-stable: `P`; suffix: `A, B` | `U` | same as E1 |
| E3 | **VOLATILE** | `A, U, B` | suffix: `A, B, P` | `U` | retained copy **follows** the user text although the removed copy came first; the user text loses `U`; `P`'s own region and role are unchanged |
| E4 | VOLATILE | `U` only | suffix: `U`, then `P` | none: the eliminator keeps the whole request when no block would remain (`DuplicateBlockEliminator.apply`, lines 91-93, returns the text with 0 removals) | `NO_DUPLICATES`, reason `no_eligible_duplicate`; the gate is not reached; the `request_would_be_empty` gate code is a defensive check only |
| E5 | STABLE | `A, U, U, B` | prefix: `P`; suffix: `A, B` | both `U` | still removes both; the protected copy is the one retained |
| E6 | none (no protected text) | `A, U, U` | suffix: `A, U` | second `U` | ordinary first-occurrence elimination |
| E7 | VOLATILE | user text quoting `P` as a question about it ("what does this mean: P") on a separate block | suffix: `question lines, P` | the quoted block | the user's question loses the object it refers to; this is the user-visible harm of E3 |

(E3 and E7 were derived by reading `assemble()` and `route()`, not run; E4 was corrected after the S4-37 independent review.)

### B2.3 Assessment (DERIVED)

* No SEC-001 violation: `P` is retained verbatim in its own region and `P`'s content, role and stability are never modified.
* A correctness and coherence defect exists in E3/E7: the removal decision treats a user block as redundant because an instruction elsewhere equals it, although positions differ and the user may refer to the block by position.
* The ordering defect (the retained copy following the removed one) does not exist for STABLE and SEMI_STABLE protected text (E1, E2), whose region precedes the suffix. **S4-38 correction:** the referential harm of E7 (a user question that quotes a protected block as its object loses that object) can still occur when the protected text is STABLE or SEMI_STABLE, because the retained copy then sits in an earlier region, not next to the question. 'First occurrence kept' holds; adjacency does not.
* The stage never sees the `type` field of protected text and never reads `securityClassification`.

### B2.4 Proposed contract (PROPOSED; S3-A5 carries the position rule, per the handoff register; S3-A7 for the bypass interaction)

1. Text equality alone does not authorize removing a user block that equals a protected block **unless** the protected copy is retained at an earlier position in the assembled prompt than the removed user block.
2. Concretely: seed the comparison set only from protected texts that route to the CACHEABLE PREFIX or SEMI-STABLE REGION (stability STABLE or SEMI_STABLE). A VOLATILE protected text is not a seed, so a user block equal to it is retained (E3 becomes: no removal).
3. Protected text is never removed, reordered or modified (unchanged; SEC-001).
4. Absent `stability`: the assembler's closed failure stands (no stage fallback can repair it); the stage must not be the only guard.
5. Roles are never inferred from content. `type` is not used to decide removal.

Alternatives: (a) as above; (b) keep today's behavior and document E3 as a limitation (smallest; leaves E7 harm); (c) seed from no protected text at all (never remove a user block because of a protected block; loses the E1/E2 benefit, simplest to reason about); (d) additionally relocate the retained VOLATILE copy so it precedes the user text (changes the approved region contract of §12.2, not proposed). Recommendation: (a), PROPOSED, medium confidence; Architect to confirm in S3-A5/S3-A7.

### B2.5 Test matrix (PROPOSED; none run)

| ID | Given | Then |
|---|---|---|
| IP-1 | STABLE `P`, user `A,U,B` | `U` removed; prefix holds `P`; suffix `A,B`; `P` byte-identical |
| IP-2 | SEMI_STABLE `P`, same user text | as IP-1 in the semi-stable region |
| IP-3 | VOLATILE `P`, same user text | (a) `U` retained, suffix `A,U,B,P`, `NO_DUPLICATES`; today's behavior (removal) is the failing case before a fix |
| IP-4 | system and developer both contain the same block | both retained; user copy follows the rule of the earliest region |
| IP-5 | user text consists entirely of `U` and `P` is VOLATILE | nothing removed; request not empty |
| IP-6 | `stability` null | closed failure `PROMPT_ASSEMBLY_FAILED` regardless of the stage; no partial prompt |
| IP-7 | `P` of 39 and 40 collapsed characters | at 39 never a duplicate; at 40 eligible (existing boundary) |
| IP-8 | bypass true with VOLATILE `P` | no analysis; prompt equals the stage-absent prompt |
| IP-9 | any case | no log line, record `toString` or exception message contains block text |

---

## B3. Decision-record lifecycle and truthful status

### B3.1 What the sources say

| Topic | Fact | Label and source |
|---|---|---|
| Quality checkpoint timing | every optimization application gets its own checkpoint before admission to the next stage; a failed result is not propagated; rollback happens before downstream admission | SOURCE-STATED `quality-gates.md` §3.1, §6.4-6.5; `architecture.md` §28 |
| Failed quality | "Roll back the optimization. Fall back to the baseline representation. Record the failure. **Do not report the optimization as a successful saving.**" | SOURCE-STATED PS §9 (lines 1295-1298) |
| Saving invariant | a technique counts as a saving only when `net_benefit > 0` and the applicable quality gates pass; an unmeasurable term gives `UNVERIFIED` | SOURCE-STATED `interfaces.md` §43.14 invariant (OBJ-026, AC-002) |
| Canonical outcome vocabulary | `OptimizationDecisionOutcome { APPLY, SKIP, DO_NOT_OPTIMIZE, FALLBACK, REJECT, REQUIRE_REVALIDATION }`; it shares two names with the quality outcomes and no source maps one to the other | SOURCE-STATED `interfaces.md` §43.14 and the §43 qualification note |
| Publication versus admission as separate events | **not stated** | UNRESOLVED (SILENT) |
| A status for "selected but never sent" | **none exists** in the interim `Status` enum (APPLIED, NO_DUPLICATES, REJECTED_COUNTER_MISMATCH, REJECTED_STRUCTURE, REJECTED_NO_SAVING, FAILED_OPEN) | DERIVED from `DuplicateBlockDecision.Status` |
| Retry and duplicate publication | none specified; the stage is stateless; a replayed request id is rejected by admission before sanitization, and a first execution that may have reached the provider consumes the id; a `DEFINITELY_NOT_EXECUTED` provider failure does not (`CentralExecutionLayer.java` ~295-301), and the BLOCK paths write no entry | DERIVED from `CentralExecutionLayer` and the C-01 record |
| Ledger | the ledger records the sanitizer's pre-dedup counts; no field carries the dedup effect; canonical fields are frozen, so none may be added without a source change | DERIVED; `FieldSourceMatrix.md`; S4-36 D-2 |

### B3.2 As-built sequence (code-verified, not run)

`CentralExecutionLayer.run`: duplicate-id check, port present, sanitize, overhead established, **pre-assembly gate (un-deduplicated text)**, `assembler.assemble(...)` which builds the prompt, **logs `PROMPT_ASSEMBLED` and publishes the decision to the sink**, then `join(prompt)`, then the **post-assembly gate**, which can BLOCK (`blocked(...)`) or fail closed, then request building, provider call, output controls, ledger.

Consequence (DERIVED): for a request the post-assembly gate blocks, a decision with status `APPLIED` and the original and applied user text has already been handed to the sink, and the assembly log line says dedup was applied.

### B3.3 Proposed lifecycle (PROPOSED; no new enum value is asserted; labels are stage names, not code)

| State | Meaning | Entered when | Terminal? |
|---|---|---|---|
| L0 not evaluated | stage absent or bypassed | setting off, or bypass true (B1) | yes |
| L1 evaluated, not applied | the original text is kept | `NO_DUPLICATES`, `REJECTED_*`, `FAILED_OPEN` | yes for the stage |
| L2 candidate accepted | the eliminator result passed the structural gate and the saving check; applied to the assembled prompt | existing `APPLIED` | no |
| L3 admitted | the post-assembly gate allowed and a provider request was built | `CentralExecutionLayer` after step 7 | stage finished |
| L4 not admitted | the post gate blocked or failed, or a later assembly step failed; nothing was sent | `blocked(...)`, `POST_ASSEMBLY_GATE_FAILED`, `PROMPT_ASSEMBLY_FAILED` after L2 | stage finished; the saving is not realized |

Transition rules: L2 may only be called an applied saving in an externally visible record after L3. L4 must never read as a saving (PS §9 "do not report as a successful saving"; §43.14). An L2 record produced before L3/L4 is an internal candidate fact.

Alternatives for the Architect (S3-A6): (A) keep publishing inside `assemble()`, rename or document `APPLIED` as "applied to the assembled prompt, not an admission result", and carry admission in `ExecutionOutcome` separately (no change to the assembler; leaves two events to correlate); (B) move publication to `CentralExecutionLayer` after step 7 (the assembler returns the decision, e.g. inside `AssembledPrompt`, which changes at least four approved classes (`PromptAssembler`, `AssembledPrompt`, `CentralExecutionLayer`, `ControlPlaneConfiguration`) plus tests (S4-38 Architect correction)), publishing at L3 with an admitted marker and publishing or suppressing at L4; (C) keep today's publication and add a second "admission" event after step 7 (two events, both correlated by tenant and request id; new event type needed, none exists). Recommendation: (B), PROPOSED, medium-low confidence (it changes at least four approved classes (`PromptAssembler`, `AssembledPrompt`, `CentralExecutionLayer`, `ControlPlaneConfiguration`) plus tests (S4-38 Architect correction); (A) plus a documented limit is the no-code fallback).

Whether L4 emits a record at all, and its status name, is **UNRESOLVED** and belongs to S3-A6 (no enum value is invented here).

### B3.4 State-transition and effect table

| From | Event | To | Prompt sent | Record | Ledger |
|---|---|---|---|---|---|
| L0 | request with stage off or bypass | L0 | original | none, or a content-free bypass record (S3-A6) | unchanged (pre-dedup counts) |
| start | no duplicates / rejected / fail-open | L1 | original user text | kept-status record (content-free proposed) | unchanged |
| start | accepted | L2 | pending | candidate, not externally published (alt B) | unchanged |
| L2 | post gate allows, provider request built | L3 | deduplicated | admitted record, status APPLIED, counts | unchanged: pre-dedup counts remain; the saving is not a ledger value |
| L2 | post gate BLOCKs | L4 | **none** | must not be a successful saving; status per S3-A6 | the BLOCK path writes no ledger entry: `producer.produce` is only reached after the provider result (`CentralExecutionLayer.java` line ~347; DERIVED, code-read in S4-37) |
| L2 | post gate throws | L4 | none | as above | as above |
| L2 | a later assembly step throws | L4 | none | as above | as above |
| any | decision publication throws | unchanged | unchanged | the sink failure is logged and swallowed; the request is unaffected | unchanged |

### B3.5 Acceptance tests (PROPOSED; none run)

| ID | Given | Then |
|---|---|---|
| LC-1 | stage on, duplicate present, post gate ALLOWs | the admitted record has status APPLIED and consistent counts; the provider receives the deduplicated prompt |
| LC-2 | stage on, duplicate present, **post gate BLOCKs** | **no externally visible record reads as a successful saving**; no provider call; the outcome is the BLOCK outcome |
| LC-3 | post gate throws | as LC-2; outcome `FAILED_CLOSED / POST_ASSEMBLY_GATE_FAILED` |
| LC-4 | pre-assembly gate BLOCKs | the stage never runs; no record |
| LC-5 | sink throws | request unaffected; WARN once; no content in the log |
| LC-6 | a replay of the same request id | rejected by admission before the stage; no second record |
| LC-7 | `FAILED_OPEN` | original sent; the record says so; the request completes |
| LC-8 | any case | no record, log line, exception message or `toString` contains request text unless the sink contract explicitly allows it (S3-A6) |
| LC-9 | ledger entry for an admitted APPLIED request | stays `verified=false`; no verified-saving field is set |

### B3.6 Minimum effect evidence (answers "what must the record prove", without inventing a schema)

SOURCE-STATED current evidence: status, reason code, `removedBlocks`, `tokensBefore`, `tokensAfter`, tokenizer id and version, tenant, request id (`DuplicateBlockDecision`). DERIVED gap: no organization id, no correlation id, no admission outcome. PROPOSED minimum, content-free: those fields plus organization id, correlation id and the admission state (L3 or L4). An identifier or digest of the removed blocks is **not** proposed because no source defines a hash scheme and a digest of user content is a new data-handling decision (Architect/Product Owner). The canonical retrieval form for removed content is `ReversibilityRecord` (INTF-007), which needs `ContextItem` types that do not exist; the original text stays recoverable from the request itself, which the stage never alters. A ledger recording of the effect is S3-A8 alternative (c), non-canonical measurement only.

---

## C. Completed fail-open and effect table

"Mutation" = whether the user text may have been altered before the outcome. "Record" = the interim `DuplicateBlockDecision` status. All rows are DERIVED from code unless a source is cited; none was run. `UNRESOLVED` cells are routed to Architect.

| # | Condition | Trigger and precondition | Behavior before the stage | Mutation possible | Final prompt | Record status and publication | Ledger / effect evidence | Logs | Retry and idempotency | Source and test |
|---|---|---|---|---|---|---|---|---|---|---|
| F1 | Setting off | property false | none | no | original | none | none | no dedup fields | n/a | CPC; criterion 1 |
| F2 | **Bypass true** | `bypass_optimization` | Sanitizer and gates run | **no, once B1 is honoured; today yes (non-conformant)** | original | none or content-free bypass record (S3-A6) | none | bypass record per EC-003 (not implemented) | n/a | EC-003; BY-1..7 |
| F3 | Counter mismatch | `counter.identity()` differs from `sanitized.counter()` | Sanitizer ran | no | original | `REJECTED_COUNTER_MISMATCH`, published inside `assemble` (publication point per B3) | none | WARN none; INFO `PROMPT_ASSEMBLED` carries `dedup_status` | none | PA `decide`; criterion 6 |
| F4 | Candidate detection finds nothing | no eligible block | none | no | original | `NO_DUPLICATES` | none | INFO | none | PA; criterion 3 |
| F5 | Duplicate analysis throws | `RuntimeException` in eliminator, gate or counter | none | no (the result is built only after the gate passes) | original | `FAILED_OPEN`, reason = exception class name | none | WARN `PROMPT_OPTIMIZATION_FALLBACK` with the class name only | none | PA catch; criterion 7; root rule 2; EC-114 |
| F6 | `Error` (OOM, StackOverflow) | not a `RuntimeException` | none | no | request fails: `Error` propagates out of the stage and the assembler | no record | none | none from the stage | the id is not consumed unless the ledger wrote | D-7; UNRESOLVED whether an `Error` is in scope for fail-open (Architect) |
| F7 | Structural gate rejects | one of 10 codes | none | the candidate text is discarded | original | `REJECTED_STRUCTURE` | none | INFO | none | `DuplicateBlockQualityGate`; criterion 4; QG §3.1 |
| F8 | No token saving | recount >= sanitizer count | none | candidate discarded | original | `REJECTED_NO_SAVING` | none | INFO | none | criterion 5 |
| F9 | Missing or null role metadata | `stability` null | Sanitizer ran | no (the stage is not the failing step) | **no prompt** | the stage may already have produced a record, which would then be published only if `assemble` completes (it does not) | none | none | the request fails closed before any provider call, so no ledger entry is written and the id is not consumed (DERIVED) | `route()`; IP-6; closed failure, not fail-open |
| F10 | Instruction-order uncertainty (VOLATILE protected text equals a user block) | E3/E7 | none | **yes today** (the block is removed) | deduplicated with the copy following the user text | `APPLIED` | none | INFO | none | B2; IP-3; UNRESOLVED until S3-A5/S3-A7 |
| F11 | Assembly failure after the stage | later `RuntimeException` in `route` or `AssembledPrompt` | none | possible, discarded | none | the sink call is after the prompt is built, so none is published | none | none | closed failure | `assemble`; LC-3 |
| F12 | Post-assembly budget rejection | post gate BLOCK | none | yes (candidate applied) | **none sent** | `APPLIED` already published today (defect B3) | the BLOCK path writes no ledger entry (`producer.produce` is only reached after the provider result) | INFO line says assembled | no ledger entry is written, so the id is not consumed (DERIVED) | LC-2; UNRESOLVED status name |
| F13 | Decision publication failure | the sink throws | none | n/a | unchanged | the record is lost for that consumer | none | WARN `PROMPT_OPTIMIZATION_SINK_FAILED` with the class name | none | PA `publish`; LC-5 |
| F14 | Ledger-write failure | after the provider call | none | n/a | already sent | the record, if published, stays; it is not a ledger fact | `ACCOUNTING_RECORD_FAILED` handling is the central layer's (outside S3) | per central layer | per C-01: the id stays consumed | CEL; outside S3 scope |
| F15 | Missing `tenant_id` | blank | none | no | none | none: a blank tenant or organization cannot be constructed (`ControlPlaneRequest` constructor; `ControlPlaneRequestTest`), so it never reaches the stage; the central layer itself has no tenant check (S4-38 correction) | none | per admission | n/a | criterion 11; S3-B-19 |
| F16 | Pre-assembly gate BLOCK | cost or input cap | Sanitizer ran | no | none | none: the stage never runs | none | per gate | n/a | LC-4 |

---

## D. Readiness (separate states, no inference between them)

| State | Full S3 capability | Narrowest defensible sub-scope |
|---|---|---|
| Concept-ready | YES with caveat: the benefit is unvalidated | YES, same caveat |
| Design-ready | **NO.** The three contracts above are specified but each ends in an Architect-owned or Product Owner-owned decision (S3-A5 to S3-A8; P1; S3-P2); all eight Architect questions are still unanswered and several semantic cells above are UNRESOLVED | **CONDITIONAL, not yet:** "assembler-level, default-off, user-text-only, local-token-count-only, synchronous, no identity or isolation claim, no retrievable-explanation claim" becomes design-ready only after S3-A1 (interim stage versus INTF-007 re-shape), S3-A2 (gate sufficiency), S3-A3 (TS-5 applicability), S3-A5 (stage home and the B2 position rule), S3-A6 and S3-A7 are answered and P1 and S3-P2 are accepted |
| Implementation-ready | **NO** | **NO** until the above, plus each backlog item's own prerequisite in the handoff file |
| Implementation-authorized | **NO.** The stage is recorded as interim and unregistered; any change to the approved `PromptAssembler`, `DuplicateBlock*` or `CentralExecutionLayer` needs a registered `EXE-*`/`REM-*` unit and an explicit `Execute`. None is registered or authorized | **NO** |

Branches: if P1 is accepted and S3-P2 is accepted, the bounded slice becomes design-ready once the six Architect questions above (S3-A1, A2, A3, A5, A6, A7) are answered, with S3-B-17 (bypass) and S3-B-18 (publication order) as the code items. If P1 is declined, the next package is the trusted-identity decision set (S2), not code. If S3-P2 is declined, S3 stays an unsupported interim experiment and no S3 implementation item is meaningful; the next candidate package comes from the S4-35 comparison, not from this file. The Product Owner chooses; no branch is selected here.

PRODUCT OWNER DECISIONS: AWAITING REVIEW — NONE APPROVED OR APPLIED.
