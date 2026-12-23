# EAIOC S3 Reconciled Backlog and Minimum Build Sequence — S4-39

Status: **PROPOSED — NOT REGISTERED — NOT EXECUTION-AUTHORIZED.** Reconciles S3-B-01..S3-B-23 (24 rows with the S3-B-12a/12b split, from `EAIOC-s3-implementation-backlog-S4-38.md` at `fc3d562`) under the approved P1 and S3-P2 boundaries and adds **S3-B-24** (a distinct requirement the P1 approval creates). Paths: M = `control_plane/src/main/java/com/eaioc/controlplane/`, T = `control_plane/src/test/java/com/eaioc/controlplane/`. Test IDs refer to `EAIOC-s3-acceptance-test-specification-S4-39.md`. Rulings pending are **[A-n]** (`EAIOC-s3-human-architect-decision-register-S4-39.md`). Every size is `NOT ESTIMATED` (the project has no estimation method that applies here). Status vocabulary: ALREADY IMPLEMENTED, PROPOSED, READY FOR REGISTRATION, BLOCKED BY ARCHITECT, BLOCKED BY PRODUCT OWNER, BLOCKED BY CONTRACT, OUT OF SLICE. READY FOR REGISTRATION means no open decision blocks the item; it is not registration or authorization.

| ID | Title | Production files and classes affected | Prerequisites | Outcome | Tests | Security / integrity impact | Status |
|---|---|---|---|---|---|---|---|
| S3-B-01 | Adversarial hardening tests | none in main; T `prompt_assembler/DuplicateBlockAdversarialTest.java` (new) | none | no exception on hostile inputs; output a block subsequence | T16 | proves fail-safe on odd text | READY FOR REGISTRATION |
| S3-B-02 | Seed-rule and instruction-integrity tests | T `prompt_assembler/DuplicateBlockEliminationTest.java`, `DuplicateBlockQualityGateTest.java`, `PromptAssemblerTest.java`, `application/DuplicateBlockIntegrationTest.java` (three assembler-level tests flip, two are confirm-body, four API-level tests are expected to stay valid; add the new seed-none tests) | [A-5] | expectations match "seed none" | T19-T23 | protects SEC-001 and quoted protected text | READY FOR REGISTRATION (Architect ruling recorded in S4-40) |
| S3-B-03 | Concurrency test | T `DuplicateBlockConcurrencyTest` (new) | none | identical outputs across threads; no bound claimed | T41 | counter thread-safety stays NOT VERIFIED | OUT OF SLICE (optional; ready if wanted) |
| S3-B-04 | Input-size guard | M `PromptAssembler.decide`, `DuplicateBlockEliminator` | limit value (unsourced) [A-ruling] | bounded work per request | none now | availability | OUT OF SLICE |
| S3-B-05 | Offline evidence run | none | operator corpus; run authorization (not given) | local counts only | none | none | OUT OF SLICE (needed before any benefit claim) |
| S3-B-06 | Intentional-repetition guard or documented limit | T prompts; operator text | [A-2] | documented behavior | none now | alters emphasised repeats | OUT OF SLICE |
| S3-B-07 | Content-free decision record | M `prompt_assembler/DuplicateBlockDecision.java`, `DuplicateBlockDecisionSink.java`, `PromptAssembler.publish` | [A-6] | `originalText`/`appliedText` leave the default sink argument | T35, T47 | removes request text from the sink path | READY FOR REGISTRATION (Architect ruling recorded in S4-40) |
| S3-B-08 | Organization and correlation ids on the record | M `DuplicateBlockDecision`, `PromptAssembler` construction sites | [A-6]; B-07 | ids equal the request's | none beyond T45 | tags only, no decision use | READY FOR REGISTRATION (Architect ruling recorded in S4-40) (optional in slice) |
| S3-B-09 | Accounting visibility | M `application/CentralExecutionLayer.java` (~340-347), `accounting/producer/FieldSourceMatrix.md` | [A-8] | document that the ledger holds pre-dedup counts, or a non-canonical measurement | none | canonical ledger fields frozen | OUT OF SLICE |
| S3-B-10 | Observability event and metrics | M `PromptAssembler.logAssembled`; mapping to `observability.md` | event type does not exist (`SOURCE-GAP-EXECPLAN-29/-35`) | n/a | none | n/a | BLOCKED BY CONTRACT; OUT OF SLICE |
| S3-B-11 | Distinct reason when every block duplicates protected text | M `DuplicateBlockEliminator` `Result` (line ~47; branch ~91-93), `PromptAssembler.decide`, gate and tests | [A-5] | under "seed none" the case no longer arises, so the item is likely retired | T48 | none | OUT OF SLICE (likely retired) |
| S3-B-12a | CLI forced-off property map test | T new in-process test (technique fixed in S4-40: system property `eaioc.optimization.duplicate-block-elimination.enabled=true` set and restored around `EaiocCli.run`, as in `EaiocCliTest`/`PackagedCliIT`; map built in the private `SpringBackend.open`, M `application/EaiocCli.java` ~326-331) | none | the enable property is false under any CLI config | T05 | protects default-off | READY FOR REGISTRATION |
| S3-B-12b | Per-tenant allow-list | none | policy source | n/a | none | needs trusted identity | BLOCKED BY CONTRACT; OUT OF SLICE |
| S3-B-13 | Sink-bean hygiene | M `application/ControlPlaneConfiguration.java` ~94-100 | premise unverified | n/a | none | n/a | OUT OF SLICE |
| S3-B-14 | Security-classified user content guard | M `PromptAssembler.decide` | `SOURCE-GAP-EXECPLAN-44` | n/a | none | no mapping of "security-classified" | BLOCKED BY CONTRACT; OUT OF SLICE |
| S3-B-15 | Canonical T1.10 on `ContextItem[]`/INTF-007 | new package | [A-1]; P1 foundation (`EXE-P1.1.A` unapproved) | n/a | none | n/a | OUT OF SLICE |
| S3-B-16 | Semantic quality gate (QG-006) | new | [A-2]; live-model evaluation not authorized | n/a | none | n/a | OUT OF SLICE |
| S3-B-17 | Honour `bypass_optimization` | M `prompt_assembler/PromptAssembler.java` `assemble` (first statement); `logAssembled` for the content-free `bypassed` field | [A-7], [A-6] for the field | stage suppressed; prompt equals the stage-absent prompt | T06-T12 | closes EC-003 (HIGH) for the stage; the Product Owner's S3-P2 condition makes honouring mandatory | READY FOR REGISTRATION (Architect ruling recorded in S4-40) |
| S3-B-18 | Truthful lifecycle: documented states, correlation with `ExecutionOutcome`, no sent or saved claim before the post gate | docs in the unit's design record; M `PromptAssembler`/`CentralExecutionLayer` only if publication-after-gate is ruled (four classes) | [A-6] | `APPLIED` documented as assembled-only; admission observable by correlation | T32-T39 | removes the false-APPLIED reading | READY FOR REGISTRATION (Architect ruling recorded in S4-40) |
| S3-B-19 | Missing tenant or organization rejected before the stage | none: M `core/schemas/ControlPlaneRequest.java` compact constructor (`MissingTenantIdException` for blank tenant; `requireNonBlank` for organization) | none | already true | T26 = existing `T core/schemas/ControlPlaneRequestTest.java` (~80-100) | P1 label hygiene | ALREADY IMPLEMENTED (re-verified in S4-39 by reading the constructor and the tests; tests not run) |
| S3-B-20 | Experiment document and test-name accuracy | `control_plane/prompt_assembler/ContextDeduplicationExperiment.md` (log field names); names `nearDuplicates_..._onlyExactAfterWhitespaceCollapsing`, `crlfAndTabVariants...` | none | document and names match behavior | doc check | none | READY FOR REGISTRATION |
| S3-B-21 | Slice statement and unit registration | docs; unit design record | [A-1], [A-2], [A-3]; Product Owner approval of the plan amendment and the unit class | the statement of non-claims; the unit | none | prevents over-claiming | BLOCKED BY PRODUCT OWNER (plan amendment and unit class); Architect rulings recorded in S4-40 |
| S3-B-22 | Comparison seed rule: seed no protected text | M `PromptAssembler.decide` lines ~210-217 (pass an empty list to `eliminator.apply` and `DuplicateBlockQualityGate.violation`) | [A-5] | a user block equal to or quoting protected text is retained | T19-T23 | protects instruction integrity | READY FOR REGISTRATION (Architect ruling recorded in S4-40) |
| S3-B-23 | Remove pre-gate realized-savings fields from `PROMPT_ASSEMBLED` | M `PromptAssembler.logAssembled` (~260-278: `dedup_tokens_saved`, `dedup_removed_blocks`); scope note: the sink publication and the `DuplicateBlockDecision.tokensSaved()` accessor also precede the post gate and are **not** in this item's minimal form (they are [A-6] matters; the lifecycle statement covers them) | minimal form needs none (the prohibition is an S4-39 task design requirement (not recorded approval text); the approved S3-P2 text forbids representing a decision as admitted or sent before the gate); new candidate-level names need [A-6] | no field named for savings before admission | T34 | stops a "saved" claim for a blocked request | READY FOR REGISTRATION (minimal form: remove); renames BLOCKED BY ARCHITECT |
| **S3-B-24** (new) | No-ingress guard tests (technical enforceability of P1) | T `application/ApplicationScopeTest.java` or a new sibling; T `application/CompositionRootWiringTest.java` | none | a web starter, listening socket or controller added later fails a test | T42-T44 | makes local-only checkable | READY FOR REGISTRATION |

## Counts by status (25 rows, recounted from the table)

| Status | Count | Items |
|---|---:|---|
| READY FOR REGISTRATION (Architect rulings recorded in S4-40 where one was needed) | 11 | B-01, B-02, B-07, B-08 (optional), B-12a, B-17, B-18, B-20, B-22, B-23 (minimal form), B-24 |
| ALREADY IMPLEMENTED | 1 | B-19 |
| BLOCKED BY PRODUCT OWNER (plan amendment and unit class) | 1 | B-21 |
| OUT OF SLICE | 12 | B-03, B-04, B-05, B-06, B-09, B-10, B-11, B-12b, B-13, B-14, B-15, B-16 (B-10, B-12b, B-14 also BLOCKED BY CONTRACT) |
| **Total** | **25** | |

BLOCKED BY PRODUCT OWNER: none for P1 or S3-P2 (approved); B-21 waits for the plan-amendment approval and the unit class (charter). B-17 additionally carries the S3-A7 ruling; B-22 the S3-A5 ruling; B-07, B-18 and B-23 the S3-A6 ruling; B-01/B-02 the S3-A2/A5 rulings; the `Error` ruling adds test T49 and no backlog item.

## Minimum build sequence for a demonstrable slice (not executed)

0. Prerequisites: the Human Architect rulings are recorded (S4-40); still required: Product Owner approval of the plan amendment and the unit class, then the unit's own `Execute`. "Ready for registration" is not registration or authorization.
1. No-decision items first: S3-B-01, S3-B-12a, S3-B-24, S3-B-20.
2. S3-B-23 (minimal): remove the pre-gate saved-named fields.
3. S3-B-22 with S3-B-02 (seed none; tests first).
4. S3-B-17 (bypass) with its tests.
5. S3-B-18 and S3-B-07 (documented lifecycle; content-free record), then the S3-B-21 slice statement in the unit's design record.

**Essential for the approved S3-P2 boundary and the S4-39 design requirements:** B-17, B-22, B-23, B-18, B-07, B-24, B-21. **Optional:** B-01, B-08, B-12a, B-20. **Result delivered:** a default-off stage that honours bypass, cannot disturb protected text, claims nothing before admission, and shows a local candidate before/after count. A demonstration through the central layer needs a scripted provider, an operator-supplied `AssemblyOverhead`, no cost cap or input limit and a null `max_cost_per_request` (H2); no real benefit measurement is possible with the current tokenizer status, and none is claimed.

PRODUCT OWNER DECISIONS: P1 AND S3-P2 APPROVED WITHIN RECORDED LIMITS; NOTHING ELSE DECIDED OR APPLIED.
