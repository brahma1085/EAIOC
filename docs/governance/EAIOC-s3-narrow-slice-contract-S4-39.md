# EAIOC S3 Narrow-Slice Engineering Contract (final design) — S4-39

Status: **PROPOSED DESIGN — NOT REGISTERED, NOT IMPLEMENTATION-AUTHORIZED.** This is the one coherent contract for the narrow S3 slice. It supersedes the OPEN CHOICES of `EAIOC-s3-narrow-slice-engineering-design-S4-38.md` where the approved P1 and S3-P2 boundaries decide them, and otherwise reuses it, `EAIOC-s3-safety-contract-S4-37.md` (failure table F1-F16, case table B2.2) and the live code. Human Architect rulings are pending (`EAIOC-s3-human-architect-decision-register-S4-39.md`); every rule that depends on one is marked **[A-n]**. Paths: M = `control_plane/src/main/java/com/eaioc/controlplane/`, T = `control_plane/src/test/java/com/eaioc/controlplane/`. Nothing was run. Labels: SOURCE-STATED / DERIVED / PROPOSED / UNRESOLVED.

## 1. Inputs and trust boundary (4.1)

**Fields consumed.** `ControlPlaneRequest.userInput` (via `SanitizerOutput.sanitizedInput`, `tokenCountPost`, counter identity), `systemContext`/`developerContext` (routed by `InstructionContext.stability`; never modified), `bypassOptimization`, and, as tags only, `tenantId`, `organizationId`, `requestId`, `correlationId` (M `core/schemas/ControlPlaneRequest.java`). `securityClassification` is required by the request but not read by the stage (DERIVED). **Non-claim:** user text of a request that carries a security classification is not protected from deduplication by this slice; root rule 6 (security-classified content is never deduplicated out) is not claimed for user content (S3-B-14, `SOURCE-GAP-EXECPLAN-44`). The approved boundary protects system and developer instructions only.

**Identity under approved P1.** `tenantId` and `organizationId` are unauthenticated descriptive labels. S3 reads neither for any decision, keeps no cross-request state, and its records carry them only as tags. A blank or missing value cannot reach the stage: `ControlPlaneRequest` rejects it at construction (`MissingTenantIdException` for tenant; blank organization via `requireNonBlank`), covered by `T core/schemas/ControlPlaneRequestTest.java` (~lines 80-100, re-read and confirmed in S4-38 and S4-39). No isolation, authentication, authorization or audit claim.

**Local-only and no network ingress: verified facts (DERIVED, read-only, S4-38 and S4-39).** `control_plane/pom.xml` declares `spring-boot-starter`, `jackson-databind`, `jtokkit` and test support only (no web starter); `src/main` has no `@RestController`, `@Controller`, `ServerSocket`, `HttpServer` or `web-application-type` setting; `src/main/resources` holds only `eaioc-cli-logback.xml` and `META-INF`; the launch paths are `EaiocCli` (a local tool whose own text says no authentication, durable state or tenant isolation) and `EaiocApplication.main` (`SpringApplication.run`, which starts no server when no web classes are present). The only network code is **egress**: `providers/adapters/anthropic/HttpTransport.java` and `JdkHttpTransport.java`, an opt-in outbound adapter. P1 constrains ingress; the slice's demonstration uses the scripted `ExecutionPort`, so no egress is needed. **The slice statement must say outright that egress is neither guarded nor claimed:** with the property enabled and a real provider bean configured, user text can leave the process through `JdkHttpTransport`; that is outside P1 and outside this slice's claims. **Enforceability:** today the constraint holds by construction, not by a guard; no existing test pins it (`ApplicationScopeTest` has six structural tests and none concerns ingress). PROPOSED guard tests TS-N1 to TS-N3 (test spec file) make a later addition of a web starter or a listening socket fail a test. Limit stated honestly: a test cannot control the host, firewall or a different build; it detects a code or dependency change inside this repository. If the Product Owner requires more than that, the P1 stop condition applies and the blocker is reported, not worked around.

**Enablement.** Property `eaioc.optimization.duplicate-block-elimination.enabled`, default false (M `application/ControlPlaneConfiguration.java` ~92-100); the CLI forces it false (M `application/EaiocCli.java` ~326-331); only the Spring composition root or tests enable it. Disable path: unset the property.

**Bypass (approved S3-P2: explicit bypass must suppress the stage).** If `bypassOptimization` is true the stage does nothing: no `decide`, no eliminator, no counter, no decision, no sink publication; the assembled prompt equals the stage-absent prompt byte for byte. The check is the first statement of `PromptAssembler.assemble` **[A-7: placement, who may set]**. Mandatory-stage precedence: the Sanitizer, admission, both budget gates and output controls run regardless of the flag, because bypass suppresses only this optional optimization (DERIVED from SEC-011, root rule 2; EC-003 names PII scrubbing, authorization and security-instruction preservation as mandatory, and P0 has no PII scrubber or authorization stage, so that half is not demonstrable) **[A-7]**. No fail-open path re-enables the stage. Nothing restricts who may set the flag; the slice makes no claim about that.

## 2. Duplicate-block eligibility and integrity (4.2)

* **Block:** a run of non-blank lines of the sanitized input; a ``` or ~~~ fenced region is one block.
* **Equality:** case-sensitive; indentation kept; only trailing whitespace per line and line-ending style ignored; no Unicode normalization; whitespace-collapsed length at least 40 (the 40 is an unsourced default, PROPOSED DEFAULT, VALIDATE LOCALLY).
* **Comparison universe: user text only.** (Requirement source: the S4-39 task's design requirement to preserve original user intent and quoted or mentioned protected text; it is a task requirement, not recorded approval text.) The seed list given to `eliminator.apply` and `DuplicateBlockQualityGate.violation` is **empty** (protected text is never a comparison input) **[A-5]**. Rationale (DERIVED from the approved boundary): the STABLE/SEMI_STABLE-only alternative removes a user block that quotes protected text (case E7 of the safety contract), which would not "preserve original user intent and quoted or mentioned protected text"; any seeding makes the removal depend on caller-supplied `stability`. Cost: a duplicate of a protected block inside user text is no longer removed (benefit foregone, unvalidated); existing tests that assert seeding change (test spec lists them).
* **Roles:** system and developer text is never modified, removed or reordered; user text is the only text transformed; roles are never inferred from content; the existing routing by the instruction's own `stability` (CACHEABLE PREFIX, SEMI-STABLE REGION, VOLATILE/DYNAMIC SUFFIX; user text first in the suffix) is unchanged (SOURCE-STATED `architecture.md` §12.2, DERIVED code).
* **Retention:** first occurrence kept, in place; later equal blocks removed; separators and surrounding text of kept blocks unchanged; if every block would be removed the input is returned unchanged.
* **Determinism and tie-breaking:** a single left-to-right pass with a hash set of keys; the first equal key wins; no randomness; the result is idempotent (existing test `deterministicAndIdempotent`).
* **Missing or invalid metadata:** `stability` null makes `route()` throw and the assembler fail closed (`PROMPT_ASSEMBLY_FAILED`); that is a closed failure, not the stage's fail-open (the stage no longer reads `stability`). Empty or blank input: `NO_DUPLICATES`, original kept. Null input to the eliminator: rejected (existing test).

## 3. Decision and admission lifecycle (4.3)

| State | Meaning | Where observable | Source |
|---|---|---|---|
| not evaluated | stage off or bypassed | no record | DERIVED |
| candidate evaluated | `decide()` ran; six statuses (`APPLIED`, `NO_DUPLICATES`, `REJECTED_COUNTER_MISMATCH`, `REJECTED_STRUCTURE`, `REJECTED_NO_SAVING`, `FAILED_OPEN`) | internal `DuplicateBlockDecision` | existing code |
| **assembled** | `APPLIED` means the candidate was applied to the assembled prompt | the decision record; the `PROMPT_ASSEMBLED` line | existing code, documented as such **[A-6]** |
| **admitted** | the post-assembly gate allowed and a provider request was built | `CentralExecutionLayer` step 8; correlate `(tenantId, requestId)` with `ExecutionOutcome` | DERIVED |
| **rejected / blocked** | the post gate blocked or failed | `ExecutionOutcome.status` `BLOCKED_BY_POLICY_GATE` or `FAILED_CLOSED`; no ledger entry | DERIVED |
| **sent / executed** | the provider was invoked | `ExecutionOutcome.providerInvoked()`, ledger entry after the provider result | DERIVED |

Rules: `APPLIED` is never read as admitted, sent, executed or saved. **No realized-savings telemetry is emitted before the post gate accepts (the S4-39 task's design requirement; not recorded approval text; the approved S3-P2 text separately forbids representing a decision as admitted or sent before the gate accepts); in this slice none is emitted at all:** the existing pre-gate INFO fields `dedup_tokens_saved` and `dedup_removed_blocks` (M `prompt_assembler/PromptAssembler.java` `logAssembled` ~260-278) are removed or renamed to candidate-level, locally-estimated names that claim no saving (S3-B-23; names PROPOSED; no source defines them) **[A-6]**. Candidate figures (local estimate of tokens in removed candidate blocks, from the `tokensBefore`/`tokensAfter` local counts) are kept separate from the assembled result, the admitted result (observable only by correlation) and provider-reported usage (never produced or claimed by S3). If the post gate blocks, the record may exist as an assembly-time candidate fact; nothing may claim it was sent or saved, and no ledger entry is written (the producer is reached only after the provider result, M `application/CentralExecutionLayer.java` ~347). Ledger lifecycle: unchanged; entries stay `verified=false`; the ledger holds pre-dedup sanitizer counts (S3-A8, deferred). The record is **content-free** by default: status, reason, `removedBlocks`, `tokensBefore`, `tokensAfter`, counter identity, `tenantId`, `requestId`, plus `organizationId` and `correlationId` if S3-B-08 is adopted; `originalText` and `appliedText` leave the default sink argument **[A-6]**. Whether a distinct status or an admitted-result event is required, and its vehicle, is **UNRESOLVED [A-6]**; none is invented. Publication after the gate is a later improvement (touches `PromptAssembler`, `AssembledPrompt`, `CentralExecutionLayer`, `ControlPlaneConfiguration`).

## 4. Failure behavior (4.4)

Classes: **skip-stage** (stage does nothing, request continues), **fail-open** (stage failure keeps the original, request continues), **reject-request** (request refused before the stage), **fail-closed** (request ends with a closed outcome), **mandatory-stage failure** (always closed).

| # | Condition | Class | Result | No-side-effect and recovery |
|---|---|---|---|---|
| 1 | setting off | skip-stage | original | none |
| 2 | bypass true | skip-stage | original | no analysis, no record |
| 3 | counter identity mismatch | fail-open (rejected status) | original; `REJECTED_COUNTER_MISMATCH` | candidate not built |
| 4 | no duplicates, blank or whole input removable | skip-stage | original; `NO_DUPLICATES` | none |
| 5 | structural gate rejects | fail-open (rejected status) | original; `REJECTED_STRUCTURE` | candidate discarded |
| 6 | no demonstrated token saving | fail-open (rejected status) | original; `REJECTED_NO_SAVING` | candidate discarded |
| 7 | `RuntimeException` in eliminator, gate or counter | fail-open | original; `FAILED_OPEN`; WARN with class name only | nothing mutated |
| 8 | `Error` (OOM, StackOverflow) | fail-closed (propagates) | request fails; not a fail-open class | **[A-ruling pending]**; documented, not changed |
| 9 | null `stability` or null instruction field | fail-closed (assembler) | `PROMPT_ASSEMBLY_FAILED`; no partial prompt | no record published (publication follows prompt construction) |
| 10 | blank or missing tenant or organization | reject-request | rejected at `ControlPlaneRequest` construction | never reaches the stage |
| 11 | pre-assembly gate blocks | reject-request | stage never runs | none |
| 12 | post-assembly gate blocks or throws | fail-closed (central layer) | `BLOCKED_BY_POLICY_GATE` or `FAILED_CLOSED / POST_ASSEMBLY_GATE_FAILED`; no provider call; a record may exist as a candidate fact only | no ledger entry; the id stays resubmittable (a BLOCKed or provably-not-executed attempt is not consumed) |
| 13 | assembly failure after the stage | fail-closed | `PROMPT_ASSEMBLY_FAILED` | none published |
| 14 | decision sink throws | fail-open | request unaffected; WARN with class name only | record lost for that consumer |
| 15 | Sanitizer, admission, authorization, policy or PII failure | mandatory-stage failure | closed, never downgraded to fail-open by the stage | not influenced by bypass or by this stage |
| 16 | ledger write failure after the provider call | fail-closed (central layer, outside S3) | `ACCOUNTING_RECORD_FAILED` handling by the central layer | the id stays consumed |

Security statement: no row lets a fail-open optimization path bypass mandatory security, authorization, PII or integrity processing; rows 2 and 8 to 16 do not depend on the stage.

## 5. Observability (4.5)

Existing: one INFO `PROMPT_ASSEMBLED` line (`component_id=PROMPT-ASSEMBLER`, local identifier, no standard event type exists, `SOURCE-GAP-EXECPLAN-29/-35`) and one WARN `PROMPT_OPTIMIZATION_FALLBACK` or `PROMPT_OPTIMIZATION_SINK_FAILED`. PROPOSED changes: candidate-level, content-free fields only (status, reason code, candidate block count, local before and after counts, counter identity); a content-free `bypassed` field when the flag is set (emission point `logAssembled`, which today logs dedup fields only when a decision exists) **[A-6, A-7]**; no realized-savings field. No new event type, enum value or schema is invented; the gap (no admitted-result vehicle, no standard event type) is routed to S3-A6. Counters such as `optimization.bypassed_count` are not emitted (no metrics sink in P0).

## 6. Remaining unknowns

Human Architect rulings (A1, A2, A3, A5, A6, A7; the `Error` matter); status vocabulary for "applied, not admitted"; admitted-result vehicle; who may set bypass; the SECURITY_MANDATORY list; benefit foregone by "seed none"; concurrency of the shared tokenizer (NOT VERIFIED); the unit class and identifier (charter file).

PRODUCT OWNER DECISIONS: P1 AND S3-P2 APPROVED WITHIN RECORDED LIMITS; NOTHING ELSE DECIDED OR APPLIED.
