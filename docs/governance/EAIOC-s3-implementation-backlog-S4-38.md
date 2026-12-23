# EAIOC S3 Reconciled Implementation Backlog and Minimal Build Sequence — S4-38

Status: **PROPOSED — NOT REGISTERED — NOT EXECUTION-AUTHORIZED.** Reconciles S3-B-01..S3-B-22 (S3-B-12 split into 12a and 12b) and adds S3-B-23 after the S4-38 review: 24 rows from `EAIOC-s3-implementation-handoff-S4-37.md` against the live Java tree (read-only listing and line reading in S4-38; nothing was built or run). Paths are relative to `control_plane/src/main/java/com/eaioc/controlplane/` ("M") and `control_plane/src/test/java/com/eaioc/controlplane/` ("T"). Line numbers are as read in S4-38 and are navigation aids, not a stable interface. Sizes: every item is `NOT ESTIMATED` (no defensible method exists from the available evidence). Status vocabulary: READY FOR REGISTRATION, BLOCKED BY DECISION, BLOCKED BY CONTRACT, OUT OF SLICE, ALREADY IMPLEMENTED. "READY FOR REGISTRATION" means only that no open decision blocks it; it is not approval, registration or authorization.

**S4-39 status update (2026-12-24):** the Product Owner approved P1 (with limitations) and S3-P2 (conditionally) on 2026-12-24; the canonical record is the section 'Product Owner decision record — S3 first slice: P1 and S3-P2' in `EAIOC-documentation-decision-packet-20261218.md`. Wording below that describes P1 or S3-P2 as pending, blank or awaiting the Product Owner records the proposal history and is superseded by that record; the approval limits there govern. Nothing else changes: Architect rulings are still awaiting a human, no unit is registered or authorized.

## 1. Verified locations

| Item | Location (verified to exist in S4-38) |
|---|---|
| Stage entry and ordering | M `prompt_assembler/PromptAssembler.java`: `assemble` line 159; `decide` line 203; protected-text list lines 210-216; eliminator call 217; gate call 221; `publish` method line 147, called inside `assemble` after `logAssembled` |
| Eliminator | M `prompt_assembler/DuplicateBlockEliminator.java` (`apply`; the whole-input-removed branch at lines 91-93) |
| Gate | M `prompt_assembler/DuplicateBlockQualityGate.java` |
| Decision type and sink | M `prompt_assembler/DuplicateBlockDecision.java`, `DuplicateBlockDecisionSink.java`, `AssembledPrompt.java` |
| Central order | M `application/CentralExecutionLayer.java`: pre-assembly gate, `assembler.assemble` ~250, `join`, post-assembly gate ~257-271, provider call, `producer.produce` ~347 (only after the provider result) |
| Enablement | M `application/ControlPlaneConfiguration.java` lines 92-100; CLI forced off M `application/EaiocCli.java` lines ~326-331 |
| Request flag | M `core/schemas/ControlPlaneRequest.java` line 68 (`bypassOptimization`; no reader in `src/main`); blank `tenantId` rejected in the record constructor (line ~76) |
| Existing tests | T `prompt_assembler/DuplicateBlockEliminationTest.java`, `DuplicateBlockQualityGateTest.java`, `PromptAssemblerTest.java`, directory `prompt_assembler/integration/`; T `application/DuplicateBlockActivationTest.java`, `DuplicateBlockIntegrationTest.java`, `PackagedCliIT.java` (env-var test only), `EaiocCliTest.java`, `CentralExecutionLayerTest.java` |
| Non-code docs | `control_plane/prompt_assembler/ContextDeduplicationExperiment.md`, `PromptAssemblerContract.md` |

## 2. Reconciled backlog

"Slice" = in the narrowest slice defined in the narrow-slice design. Acceptance tests are the IDs in the design file section 7 (BY, IP, LC, plus new IDs there).

| ID | Seq | Intended change and location | Acceptance tests | Security / compatibility impact | Prerequisite decisions | Status |
|---|---|---|---|---|---|---|
| S3-B-21 | 0 | governance: register the stage; slice statement with the non-claims (no isolation, no AC-052, no verified savings, synchronous only, no §5.2 mode, no production) | the statement text exists in the unit record | none to code | S3-P2, P1, A1 | BLOCKED BY DECISION (slice) |
| S3-B-19 | 1 | none: a blank or missing `tenantId`/`organizationId` is rejected at `ControlPlaneRequest` construction and cannot reach the stage; covered by `T core/schemas/ControlPlaneRequestTest.java` (null and blank tenant, null and blank organization, ~lines 80-100). S4-37's statement that no such test exists, and that the central layer rejects it, was wrong (Architect review, S4-38). Becomes a traceability note | TS-A1 = the existing tests | none | none | ALREADY IMPLEMENTED (evidence: the cited tests; not run) |
| S3-B-01 | 1 | T new `prompt_assembler/DuplicateBlockAdversarialTest.java`: empty, blank, one line, NFC/NFD, NBSP, supplementary characters, 39/40 boundary, unclosed or nested fence | pass/fail: no exception; output is a block subsequence; status in the six existing values | none | none | READY FOR REGISTRATION (slice, test only) |
| S3-B-12a | 1 | T new test pinning the forced-off property map (`EaiocCli` ~326-331). Technique: the map is built inside the private `SpringBackend.open`, so the test needs a context-level check or a refactor of a production class the unit does not allow; the Architect/unit owner must pick the technique before registration. Env vars are already covered by `PackagedCliIT.strayEnvironmentVariables_...` | TS-E2 | protects default-off | none | READY FOR REGISTRATION (slice, test only) |
| S3-B-22 | 2 | M `PromptAssembler.decide` lines 210-216: build the protected-text seed list only from STABLE and SEMI_STABLE protected texts (PROPOSED rule, not approved) | IP-1..IP-5, IP-8 | removes the E3/E7 harm; fewer removals (fail-safe) | S3-A5 (and P/O approval if the rule is adopted as normative) | BLOCKED BY DECISION (slice) |
| S3-B-02 | 2 | T `application/DuplicateBlockIntegrationTest.java`, `prompt_assembler/PromptAssemblerTest.java`: IP-1..IP-9 | IP-1..IP-9 | n/a | S3-A5 | BLOCKED BY DECISION (slice) |
| S3-B-17 | 3 | M `PromptAssembler.assemble`: honour `bypassOptimization` before `decide` (no analysis, no mutation); emission point for the bypass log field: `logAssembled`, which today logs dedup fields only when `decision != null`, so it must also log a content-free `bypassed` field when the flag is set (field name PROPOSED) | BY-1..BY-7 | closes EC-003 for the stage; changes an approved class | S3-A7 | BLOCKED BY DECISION (slice) |
| S3-B-18 | 4 | M `PromptAssembler.assemble/publish` and `CentralExecutionLayer` steps 6-7: publish the record only after the post-assembly gate result is known; define the not-admitted outcome | LC-1..LC-9 | changes two approved classes; fixes the false-APPLIED reading | S3-A6 | BLOCKED BY DECISION (slice) |
| S3-B-07 | 4 | M `DuplicateBlockDecision`, `DuplicateBlockDecisionSink`: content-free default record; original text no longer in the default argument | LC-8 | removes request text from the sink path | S3-A6 | BLOCKED BY DECISION (slice) |
| S3-B-08 | 5 | M `DuplicateBlockDecision`, construction sites in `PromptAssembler`: organization and correlation ids | TS-A2 | record only | S3-A6, P1 | BLOCKED BY DECISION (optional in slice) |
| S3-B-23 | 4 | M `PromptAssembler.logAssembled` (~260-278): the `PROMPT_ASSEMBLED` INFO line emits `dedup_tokens_saved` and `dedup_removed_blocks` whenever `decision.applied()`, before the post-assembly gate, so a blocked request still logs a "saved" field. Rename the field to a pre-admission, assembly-time name (for example one that says local tokens removed in assembly; PROPOSED) or log it only after admission; the line itself is a pre-admission fact and must be documented as one | LC-2, IP-9 | log wording only; no content; no other log field changes | S3-A6 | BLOCKED BY DECISION (slice) |
| S3-B-11 | 5 | M `DuplicateBlockEliminator` (~91-93) and `PromptAssembler.decide`: distinct reason when every block duplicates protected text. **Scope note (review):** `Result` is `record Result(String text, int removedBlocks, int removedChars)` (line 47) and the all-removed branch returns `new Result(userText, 0, 0)`; a distinct reason needs a new `Result` member or an out-of-band signal, which changes the eliminator's public shape and affects `DuplicateBlockQualityGate` and `DuplicateBlockEliminationTest`/`DuplicateBlockQualityGateTest`. Drop the item from the slice if that churn is not wanted | TS-A3 | reason string only | none | READY FOR REGISTRATION (slice, hygiene) |
| S3-B-20 | 5 | `control_plane/prompt_assembler/ContextDeduplicationExperiment.md` log field names; overstated test names | doc check | none | none | READY FOR REGISTRATION (slice, hygiene) |
| S3-B-03 | 6 | T `DuplicateBlockConcurrencyTest` (new): identical outputs across 32 threads on one shared assembler; no time or heap bound is claimed | TS-A4 | does not prove the counter thread-safe | none | OUT OF SLICE (hardening; READY after registration if wanted) |
| S3-B-04 | — | M input-size guard | n/a | needs a limit value (unsourced) | Architect/PO on the value | BLOCKED BY DECISION (OUT OF SLICE) |
| S3-B-05 | — | evidence run on an operator corpus | n/a | needs a run authorization | corpus; authorization | OUT OF SLICE |
| S3-B-06 | — | intentional-repetition prompts | n/a | | S3-A2 | BLOCKED BY DECISION (OUT OF SLICE) |
| S3-B-09 | — | accounting visibility (ledger uses pre-dedup counts; document, or non-canonical measurement) | n/a | canonical ledger fields frozen | S3-A8 | BLOCKED BY DECISION (OUT OF SLICE; S3-A8 retained) |
| S3-B-10 | — | observability event type | n/a | no event bus; INTF §23.2 has no type | S3-A6; SOURCE-GAP-EXECPLAN-29/-35 | BLOCKED BY CONTRACT (OUT OF SLICE) |
| S3-B-12b | — | per-tenant allow-list | n/a | needs a policy source | P1 | BLOCKED BY CONTRACT (OUT OF SLICE) |
| S3-B-13 | — | sink-bean hygiene; the current `getIfAvailable()` is expected to raise on several candidates (Spring contract, not executed here) so the premise is unverified | n/a | | none | OUT OF SLICE |
| S3-B-14 | — | security-classified user content guard | n/a | needs a mapping of "security-classified" to fields | SOURCE-GAP-EXECPLAN-44 | BLOCKED BY CONTRACT (OUT OF SLICE) |
| S3-B-15 | — | canonical T1.10 on `ContextItem[]`/INTF-007 | n/a | | S3-A1, P1 foundation | OUT OF SLICE |
| S3-B-16 | — | semantic quality gate (QG-006) | n/a | live-model evaluation is not authorized | S3-A2 | OUT OF SLICE |

ALREADY IMPLEMENTED as a whole item: S3-B-19. Partly: S3-B-12a (env-var half) in `PackagedCliIT`; the 63 existing tests (28 eliminator, 27 gate and decision, 3 activation, 5 integration, counted as `@Test` annotations, none run) cover the six statuses and the structural gate.

### 2.1 Counts by status (24 rows, recounted from the table above)

| Status | Count | Items |
|---|---:|---|
| READY FOR REGISTRATION (all in the slice) | 4 | B-01, B-12a, B-11, B-20 |
| ALREADY IMPLEMENTED | 1 | B-19 |
| BLOCKED BY DECISION, in the slice | 8 | B-21, B-22, B-02, B-17, B-18, B-07, B-08, B-23 |
| Outside the slice and also blocked (decision or contract) | 6 | B-04, B-06, B-09 (decision); B-10, B-12b, B-14 (contract), each with the matching status text in the table |
| OUT OF SLICE (no blocker named) | 5 | B-03, B-05, B-13, B-15, B-16 |
| **Total** | **24** | |

## 3. Minimal build sequence for the narrowest slice (not executed)

0. Decisions first: Product Owner P1 and S3-P2; Architect S3-A1, A2, A3, A5, A6, A7. Then S3-B-21 (registration and slice statement).
1. Tests that need no decision: S3-B-01, S3-B-12a (S3-B-19 already exists as `ControlPlaneRequestTest`).
2. Contract-driven code and tests: S3-B-22 with S3-B-02 (instruction integrity).
3. S3-B-17 (bypass).
4. S3-B-18 with S3-B-07 and S3-B-23 (and optionally S3-B-08) (decision lifecycle, content-free record and pre-admission log wording).
5. S3-B-11 and S3-B-20 (hygiene).
Each step is one reviewable change; the proposed unit runs them in this order with verification between steps (see the proposed unit file).

## 4. Can the minimal slice deliver a real product result and a demonstrable before/after effect?

**Demonstrable, yes; valuable, not shown.** With the stage enabled on a repeated-block user input, a before/after local token count and block count appear in the content-free decision record and the `PROMPT_ASSEMBLED` log line. That is a mechanism demonstration, not a product benefit: the counts come from a local estimate (`JTOKKIT_CL100K_BASE@1.1.0`), are not provider-billed, are not a net saving, are invisible to the ledger and the pre-assembly gate, and no measurement of real-world benefit exists. The 5-40% figure (TECH-004) is unvalidated and is not claimed. A demonstration through `CentralExecutionLayer` needs no cost cap, no input-token limit, a null `max_cost_per_request`, an operator-supplied `AssemblyOverhead` and a provider port (H2); the shipped default provider is none, so the end-to-end demonstration also needs a deterministic test adapter or a provider decision (outside S3). An assembler-level demonstration needs none of these.

PRODUCT OWNER DECISIONS: AWAITING REVIEW — NONE APPROVED OR APPLIED.
