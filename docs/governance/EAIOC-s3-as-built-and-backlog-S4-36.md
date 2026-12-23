# EAIOC S3 As-Built Behaviour and Implementation Backlog — S4-36

Read-only analysis at `4b27ea8` (nothing built or run; counts and the token figure in the analysis are unverified). Distinguishes current code from PROPOSED additions. **Corrects the S4-35 design pack** (`EAIOC-first-slice-design-pack-S4-35.md`) on three points, found by reading the code: (1) `DuplicateBlockDecision` **does** carry request content (`originalText`, `appliedText`; only its `toString` and the log line are content-free), so acceptance criterion 9 of the S4-35 pack ("the decision record contains no prompt text") is wrong as stated; (2) the CLI **cannot** enable the stage (`EaiocCli.java` 326-331 force the property to false; `CLI.md` 212), so the opt-in works only through the Spring composition root and tests; (3) the stage records nothing in the ledger, `ExecutionOutcome` or `CliReport`; its effect is visible only in `dedup_*` fields of the `PROMPT_ASSEMBLED` log line, a WARN on fail-open and an optional sink bean. Backlog items below are PROPOSED and NOT AUTHORIZED; none changes code in S4-36.

---

# S3 interim duplicate-block stage: code-verified behavior and handoff backlog (HEAD 4b27ea8)

Read-only analysis. Nothing was run (no mvn, no Java, no tests). Paths are relative to
`control_plane/src/main/java/com/eaioc/controlplane/` (abbrev. `M/`) and `control_plane/src/test/java/com/eaioc/controlplane/` (`T/`).
Abbrev: DBE = `M/prompt_assembler/DuplicateBlockEliminator.java`, QG = `.../DuplicateBlockQualityGate.java`,
PA = `.../PromptAssembler.java`, DEC = `.../DuplicateBlockDecision.java`, CEL = `M/application/CentralExecutionLayer.java`,
CPC = `M/application/ControlPlaneConfiguration.java`.

## 0. Headline facts
- It is an in-assembler, user-input-text-only, exact-block stage; not T1.10/INTF-007 and not on ContextItem[] (DBE:31-34; plan line 4847; `prompt_assembler/ContextDeduplicationExperiment.md`).
- It is OFF by default (CPC:93) and CANNOT be enabled from the CLI: `EaiocCli` forces the property to "false" at highest precedence (`M/application/EaiocCli.java`:328-331). `CliConfiguration` has no dedup key (grep: no match).
- `DuplicateBlockDecision` DOES contain request content (`originalText`, `appliedText`; DEC:26-27). Only its `toString` and the log line are content-free (DEC:65-69; PA:260-285).
- The ledger does NOT record the decision or the dedup token counts (CEL:340-341 passes `sanitized.tokenCountPre/Post`, not the dedup count).

## 1. Block identification (current code)

Delimiting (DBE `spans`, 163-212):
- Text is scanned line by line. Terminators are exactly LF, CR, VT, FF, NEL(0x85), U+2028, U+2029 (DBE:214-217); CRLF is one terminator (DBE:178).
- A blank line (`String.isBlank`, DBE:181; Unicode whitespace per Java) ends the current block (DBE:188-193). A block is a maximal run of non-blank lines. Span = first char of first line (indentation included) to the end of the last line before its terminator (DBE:195-198).
- Fence: a non-blank line, indented at most 3 spaces, starting with 3+ of the same char (` or ~) opens a fence (DBE:199-204, 220-231). Inside a fence every line, blank or not, extends the block (DBE:183-187). Closing line = 0-3 spaces indent, only the same char, length >= opener, trailing whitespace allowed (DBE:233-248). An unclosed fence swallows the rest of the text (test `unclosedFence_swallowsTheRest...`, DuplicateBlockEliminationTest:315).
- Opener detection is applied to any non-blank, non-fenced line, including the second or later line of a paragraph (DBE:194-204).

Equality (DBE `key`, 268-279): split block on `\R` (-1 limit), `stripTrailing()` each line, rejoin with `\n`. So: case-sensitive; line-ending style normalized; trailing whitespace per line ignored; leading indentation, interior spacing, tabs, line breaks and a line-break count all significant. No Unicode normalization (NFC/NFD), no case folding, no whitespace collapsing for equality.

Minimum size (DBE `contentLength`, 260-262): `key.replaceAll("\\s+"," ").strip().length() >= 40` (MIN_BLOCK_CHARS, DBE:44). Note `\s` in this regex is ASCII-only whitespace; `strip()` is Unicode-aware. Counted in UTF-16 chars, not code points or tokens.

Which occurrence is retained: first. Protected texts seed the `seen` set first (DBE:62-73: system and developer `content()`, each split with the same splitter, only eligible keys added). Then user blocks in order: a user block is removed iff eligible and `!seen.add(key)` (DBE:83), i.e. equals an earlier user block or ANY protected block. Short or ineligible blocks are never added to `seen` and never removed.

Protected text: never modified, never returned; only a comparison reference (DBE:55-56, 63-73). The assembler passes `systemContext().content()` and `developerContext().content()` when non-null (PA:210-216). `securityClassification` of the request and `InstructionContext.stability/type` are NOT consulted by the stage.

Output mapping (DBE:91-114): if `removed == 0` or `kept == 0` return the input unchanged (`Result(userText,0,0)`, same instance). Else build: original leading text (before first span) + each kept block + the original separator that followed it, except after the last kept block; then the original trailing text after the LAST span of the whole input (DBE:113). Consequence: if the last block(s) were removed, the separator before them is dropped, and trailing text is the original trailing text of the input.

Deterministic pseudocode (matches the code):
```
apply(user, protectedTexts):
  seen = {}
  for p in protectedTexts (skip null):
    for span in spans(p): k = key(p[span]); if len(collapse(k)) >= 40: seen.add(k)
  S = spans(user); remove = [false]*|S|; removed=0; removedChars=0; kept=0
  for i, span in S:
    k = key(user[span])
    if len(collapse(k)) >= 40 and not seen.add(k): remove[i]=true; removed++; removedChars += span.len
    else kept++
  if removed==0 or kept==0: return (user,0,0)
  out = user[0:S[0].start]
  lastKept = max i with !remove[i]
  for i in 0..lastKept: if remove[i] continue
      out += user[S[i]]; if i < lastKept: out += user[S[i].end : S[i+1].start]   // separator that followed block i in the ORIGINAL (may be the separator of a removed neighbour)
  out += user[S[last].end : ]
  return (out, removed, removedChars)
spans(text): lines split on {LF,CR,CRLF,VT,FF,NEL,LS,PS}; blank=isBlank;
  in-fence: extend block, check close; blank outside fence: close block; else open/extend block, detect fence open.
```
Detail to note: separator after kept block i is `user[S[i].end : S[i+1].start]` where i+1 is the NEXT span even if that span was removed (DBE:110); so the separator that follows a kept block is always the original one immediately following it, and the removed block plus ITS following separator disappear.

## 2. Statuses (PA `decide`, 203-251; DEC:37-44)

Order of evaluation inside one try block (PA:206-243):
1. REJECTED_COUNTER_MISMATCH, reason `counter_mismatch`: `counter.identity()` (ID + version) not equal to `sanitized.counter()` (PA:207-209). Nothing is attempted.
2. NO_DUPLICATES, reason `no_eligible_duplicate`: `eliminator.apply` reports `removedBlocks == 0` (PA:217-220). This also covers (a) empty or blank input, (b) the `kept == 0` case where every block duplicates protected text (DBE:91), so the reason string is misleading in (b).
3. REJECTED_STRUCTURE, reason = QG code: `QG.violation(original, protectedTexts, result) != null` (PA:221-224). QG codes: `request_would_be_empty`, `optimized_longer_than_original`, `unique_line_lost`, `lines_not_subsequence`, `removed_block_below_minimum`, `removed_block_without_canonical_copy`, `kept_blocks_not_subsequence`, `separator_changed`, `surrounding_text_changed`, `removal_accounting_mismatch` (QG:36-98, 107-127).
4. REJECTED_NO_SAVING, reason `no_token_saving`: `counter.countTokens(r.text()) >= sanitized.tokenCountPost()` (PA:225-228).
5. APPLIED, reason `applied`: all of the above passed; appliedText = r.text(); removedBlocks from Result; tokensBefore = tokenCountPost, tokensAfter = recount (PA:229-230).
6. FAILED_OPEN, reason = exception simple class name: any `RuntimeException` anywhere in the try (eliminator, gate, counter) (PA:231-243); logs WARN `PROMPT_OPTIMIZATION_FALLBACK` with exception class only (PA:233-239). `Error` is not caught.
Note the null path: if `eliminator == null` no decision is made (`decision == null`, PA:178-182).

`DuplicateBlockDecision` fields (DEC:24-34): `status, reason, originalText, appliedText, removedBlocks, tokensBefore, tokensAfter, counter (TokenCounterIdentity), tenantId, requestId`. All non-null checks (DEC:46-54). NO organizationId, correlationId or span id. It DOES hold content (original and applied text); only `toString` is redacted (DEC:65-69). Derived: `applied()`, `tokensSaved()` (DEC:56-63). Javadoc itself warns consumers to keep the content tenant-scoped (DEC:16-18; DuplicateBlockDecisionSink:3-8). The experiment doc's claim "never content" refers to the log line only.

Sink wiring: `DuplicateBlockDecisionSink` is a `@FunctionalInterface` (`accept(decision)`). `PromptAssembler.publish` (PA:147-157) calls it after the PROMPT_ASSEMBLED log, inside `assemble` (PA:191-192), for every non-null decision; a `RuntimeException` from the sink is swallowed with a WARN `PROMPT_OPTIMIZATION_SINK_FAILED`. In the composition root: `ObjectProvider<DuplicateBlockDecisionSink>.getIfAvailable()` passed to the 3-arg constructor (CPC:92-100); sink is only used when the property is true (CPC:95-97). No production sink bean exists in `src/main` (grep: only tests register one; DuplicateBlockIntegrationTest:98-110).

## 3. Configuration
- Property: `eaioc.optimization.duplicate-block-elimination.enabled`, `@Value` default `false` (CPC:93). Read once at bean creation of `PromptAssembler` (CPC:92-100). No runtime toggle, no per-tenant, per-request or per-policy switch.
- Enabled path: `new PromptAssembler(new DuplicateBlockEliminator(), new JTokkitTokenCounter(), sink)` (CPC:99-100). Disabled: `new PromptAssembler()` (CPC:96).
- PA constructor invariant: eliminator and counter both or neither, else `IllegalArgumentException` (PA:139-141).
- CLI: forced "false" (EaiocCli:326-331 "a stray environment variable can neither select a provider nor enable dedup"). So under the CLI the stage is unreachable. No test pins this (grep for dedup/duplicate-block in Cli*/EaiocCliTest: no match).
- Composition root (`EaiocApplication` + `ControlPlaneConfiguration`): Spring property from any property source (system property, env `EAIOC_OPTIMIZATION_...` via relaxed binding is a Spring behavior not verified here).
- Tests: DuplicateBlockActivationTest (default off; true on; declared default ends with ":false}"), DuplicateBlockIntegrationTest (via real `EaiocApplication` wiring with scripted provider).

## 4. Identity / tenant handling
- The stage never reads `tenantId`/`organizationId` for any decision. Comparison is purely over one request's text plus that request's system/developer text; no cross-request state exists (the `seen` set is local to `apply`, DBE:62), so cross-tenant leakage by comparison is structurally impossible in the current form.
- `tenantId` and `requestId` are copied from the request into the decision (PA:229-230, 240-242, 248-250) and the log line (PA:276-284), tagging only. `organizationId` is never copied. `ControlPlaneRequest` requires non-blank tenantId and organizationId (`core/schemas/ControlPlaneRequest.java`:78-86), so the stage inherits that guarantee but does not verify a (tenant, org) pair; the TS-5 pair verification is explicitly not covered (plan line 4847; experiment md "Not covered").
- Sink receives request content with only a Javadoc obligation to scope it; nothing enforces it.

## 5. Interaction with CentralExecutionLayer, budget gate, ledger, idempotency
Sequence in CEL.run (CEL:200-326): duplicate-request-id check via ledger (206) -> port present (213) -> sanitize (221) -> overhead established (229) -> PRE-assembly gate on `sanitized.sanitizedInput()` i.e. the UN-deduplicated text (236-237) -> `assembler.assemble(request, sanitized, BudgetEnforcementResult.ok())` (250) -> `join(prompt)` newline-joins non-empty regions (419-430) -> POST-assembly gate on the exact joined text sent (261) -> provider port (293 ff).
- Budget: pre gate is conservative (un-deduped input); post gate and provider see the deduped prompt. Experiment md confirms (Activation paragraph). Net: a request that would be blocked pre-assembly stays blocked even if dedup would have made it fit; post-gate is the binding check on what is sent.
- Dedup publishes its decision inside `assemble`, BEFORE the post gate (PA:191-192 vs CEL:256-270), so a decision (including original content) can exist for a request the post gate then BLOCKs and that is never sent.
- Ledger: `LocalMeasurements(sanitizerRawInputTokens=tokenCountPre, sanitizerSanitizedTokens=tokenCountPost, ...)` (CEL:340-343) uses the sanitizer's counts. Neither the decision, the `APPLIED` status, `removedBlocks`, nor the dedup after-count is written to any ledger field; the saving appears only in the PROMPT_ASSEMBLED log line and the optional sink (experiment md says the same). `AssembledPrompt.finalTokenCount` does include the deduped user count (PA:181, 184) but CEL does not use `finalTokenCount` (grep: only OutputController's validated count at CEL:342 is different). So ledger `sanitizer_sanitized` tokens overstate what was sent when dedup is applied; that is consistent with the ledger's local-estimate-only semantics but should be explicit.
- Idempotency/replay: duplicate admission is decided by ledger existence of (tenant, request) before sanitization (CEL:204-211), so a replayed request is rejected before dedup runs; dedup keeps no state and is deterministic and idempotent (test `deterministicAndIdempotent`). A failed first execution permanently consumes the id (CLAUDE.md C-01 note), so the dedup decision for a failed request cannot be re-run under the same id. The decision is not persisted anywhere by default, so replay cannot reconstruct it.
- Concurrency: `PromptAssembler` is a singleton bean; eliminator and gate are stateless and use local collections; `JTokkitTokenCounter` documents "Concurrency: NOT VERIFIED" for JTokkit Encoding thread-safety (`M/pipeline/t1_context/sanitizer/JTokkitTokenCounter.java`:14), which now also applies to the second `countTokens` call dedup adds.

## 6. Tests (none were run by this analysis; counts are `@Test` occurrences by grep: Elimination 28, QualityGate 27, Activation 3, Integration 5 = 63)

`T/prompt_assembler/DuplicateBlockEliminationTest.java` (intent by method name and spot-read bodies):
- exactDuplicateBlocks_areRemoved_firstOccurrenceKept_orderPreserved; noRedundancy_isAnExactNoOp_returningTheSameInstance; shortBlocks_areNeverRemoved_evenWhenRepeated; nearDuplicates_areNotRemoved_onlyExactAfterWhitespaceCollapsing (interior spacing significant, trailing ws not; the name overstates "collapsing"); caseDifferences_areNotDuplicates; protectedTexts_neverChange_theyOnlySeedTheComparison; deterministicAndIdempotent; nullInputs_areRejected.
- assembler_withTheOptimization_removesTheDuplicate_andKeepsInstructionsIntact; assembler_defaultConstructor_isTheUnoptimizedBaseline_unchanged; assembler_failsOpen_whenTheOptimizationThrows; assembler_requiresEliminatorAndCounterTogether; assembler_developerInstructionAlsoSeedsTheComparison...; assembler_failsOpen_whenTheTokenCounterThrows...; assembler_skipsTheOptimization_whenTheCounterIsNotTheSanitizersTokenizer; assembler_leavesAnAllDuplicateOfProtectedInputIntact...; assembler_skipsWhenTheRecountIsNotASaving.
- wholeUserInputEqualToProtectedText_isANoOp_theRequestIsNeverErased (the kept==0 rule); indentationOrLayoutDifferences_areNotDuplicates; fencedCode_isOneBlock...; tildeFence_isOneBlock_andABacktickFenceIsNotClosedByTildes; unclosedFence_swallowsTheRest...; originalSeparatorsAndTrailingTextArePreserved...; crlfAndTabVariants_ofTheSameBlock_areDuplicates (CRLF vs LF only; the "tab" part of the name is not exercised by the lines read); otherLineTerminators_areBlockBoundariesAndArePreservedByteForByte; removalOrdering_firstBlockProtected_thenKeptFollowedByRemoved_andAllButOne; thresholdCountsCollapsedContent_soShortIndentedStructureIsNeverRemoved; experiment_baselineVersusOptimized_overASyntheticWorkload (prints the 633->453 token experiment; asserts per experiment md, not independently verified).

`T/prompt_assembler/DuplicateBlockQualityGateTest.java`: gate accepts real eliminator output and a protected-text removal; gate rejects: emptied request, unique-content removal, altered kept block, kept-later-copy, reordered content, removal below minimum, output longer than input, rewritten separator, wrong accounting, changed surrounding text, short unique block at line level; VT/FF are line breaks for splitter and key alike; decision-level tests: applied record content, deterministic, no-duplicates no-op, null decision when unconfigured, rejected on tokenizer mismatch / no saving / gate failure / faulty emptying eliminator, failed-open on eliminator throw and counting throw, protected text never removed or altered, non-qualifying content byte-for-byte, `toString` never prints content (around lines 339ff).

`T/application/DuplicateBlockActivationTest.java`: default off; property true on; declared default is false.
`T/application/DuplicateBlockIntegrationTest.java` (real EaiocApplication wiring, `ScriptedExecutionPort`): default and explicit false send both copies; opt-in sends one copy, keeps the security instruction verbatim once, one provider call; opt-in publishes an inspectable decision (APPLIED, original recoverable, tenant/request, JTokkit identity, tokensSaved>0); optimization failure does not reject the request and the original is sent.

NOT covered (by grep and reading; absence of a test is stated, not proven for every possible assertion):
- protected text equal to a user block where the protected text is VOLATILE stability and lands AFTER the user input in the assembled suffix (order inversion); only STABLE system/developer instruction tests seen.
- overlapping or adjacent-with-no-separator blocks (spans are disjoint by construction; no adversarial split tests), single-line input, input that is only blank lines, empty string (QG test builds `Result("",...)` but no eliminator test on "" or "\n\n\n"; unverified by grep for `""` beyond the QG lines).
- Unicode: NFC vs NFD, NBSP/zero-width/BOM, supplementary chars (40-char minimum counts UTF-16 units), RTL; `\s` ASCII vs `strip()` Unicode divergence. grep for unicode/normaliz: no hits.
- Very large input / performance / memory (no size cap anywhere; DBE and QG re-split the text several times); no test of Error propagation (StackOverflow/OOM not caught).
- Concurrent calls to a shared `PromptAssembler`/counter (no hit); replay of the same request id with dedup enabled.
- Tokenizer mismatch beyond identity equality (e.g. a counter whose identity matches but counts differently), and a counter for which `after < before` is produced by counting artefacts rather than real saving.
- Sink: null sink, two sink beans (Spring `getIfAvailable` non-unique), sink retaining content, sink throwing `Error`.
- Interaction with the pre/post budget gate (a request that only fits after dedup; decision published then post-gate BLOCK); ledger values with dedup applied (no test asserts the ledger is unchanged or records the decision).
- Real intentional-repetition tasks, fence edge cases (info string containing backticks, 4+ space indented fence, nested fences), code blocks whose fence opens mid-paragraph.
- CLI forced-off behavior (no test).
- Semantic equivalence / QG-006 (explicitly not done).
- Recall/quality measurement; the 28.4% figure is a synthetic, local-tokenizer result (experiment md).

## 7. Implementation-handoff backlog (PROPOSED; nothing below exists unless labelled "existing")
Size is an estimate. "Blocked on" uses: P1 = P1 foundation (EXE-P1.1.A approval, EXE-P1.1.B core types, SOURCE-GAP-EXECPLAN-44/45/46/52 as applicable); S3-P2 = the S3 design pack's second decision/priority group; S3-A1..A4 = the S3 approval/decision packets. I could not verify what S3-P2 and S3-A1..A4 contain from the code or plan text I read, so dependencies on them are marked "per S3 pack (unverified here)". Verified: P1 types (`ContextItem`, `DeduplicationRequest/Result`, `ReversibilityRecord`) are absent from `core/` (plan 4847; DBE:31-34).

| ID | Item | Existing classes to change (verified paths) | PROPOSED additions | Size | Acceptance (Given/When/Then) | Depends on | Blocked on |
|---|---|---|---|---|---|---|---|
| S3-B-01 | Adversarial hardening test pack (eliminator + gate) | none in main; extend `T/prompt_assembler/DuplicateBlockEliminationTest.java`, `DuplicateBlockQualityGateTest.java` | PROPOSED new test class `DuplicateBlockAdversarialTest` | M | Given empty, blank-only, single-line, NFC/NFD pair, NBSP, supplementary-char, 39/40-char boundary, unclosed or nested fence inputs, When `apply` + gate run, Then no exception, output is a byte-preserving subsequence, and statuses match a documented table | none | none (tests only; but "written later" per brief) |
| S3-B-02 | Protected-text ordering and stability test | `T/application/DuplicateBlockIntegrationTest.java`, `T/prompt_assembler/PromptAssemblerTest.java` | PROPOSED fixture with VOLATILE system/developer instruction | S | Given a user block equal to a VOLATILE instruction block, When assembled, Then either the retained copy precedes or defect D-3 is recorded as a decision (see section 8) | none | none |
| S3-B-03 | Concurrency and large-input test | tests only | PROPOSED `DuplicateBlockConcurrencyTest` (shared PromptAssembler, N threads, deterministic outputs), size-scaling test | M | Given 32 threads and a 5 MB input, When called concurrently, Then identical outputs and bounded time/heap | B-01 | none |
| S3-B-04 | Input-size and time guard (decision needed) | `DuplicateBlockEliminator`, `PromptAssembler.decide` | PROPOSED max input length constant that yields NO_DUPLICATES/skip reason `input_too_large` | S | Given input longer than the limit, When assembled, Then original is used, decision status is a documented reason, no exception | S3-B-03 evidence | S3 decision on the limit (per S3 pack, unverified) |
| S3-B-05 | Evidence runs (offline) | none | PROPOSED run log: full `DuplicateBlock*` tests + synthetic experiment on an operator-supplied corpus; record local-token counts only | M | Given the corpus, When the experiment runs, Then a table of before/after local tokens, statuses distribution and rejected-structure counts is recorded, with no provider-billed or cost claim | B-01 | operator-supplied corpus (S3-A* per S3 pack, unverified) |
| S3-B-06 | Intentional-repetition evidence set | tests only | PROPOSED labelled prompts ("repeat twice", counting) with expected behavior when enabled | S | Given such prompts, When enabled, Then behavior is documented (altered) and opt-in warning text is present in the operator doc | none | S3 decision on whether to add a task-type guard |
| S3-B-07 | Decision-record contract alignment (content-free default) | `DuplicateBlockDecision`, `DuplicateBlockDecisionSink`, `PromptAssembler.publish` | PROPOSED split: content-free `DuplicateBlockDecisionSummary` (status, reason, counts, counter, tenantId, organizationId?, requestId) for the sink; originals only in an explicit content-bearing channel | M | Given a sink bean, When a decision is published, Then the default sink argument carries no request text and tests assert `toString` and fields contain none | none | S3 decision on record shape (per S3 pack); canonical shape later = INTF-007/22.3 (P1) |
| S3-B-08 | Record organization and correlation identity | `DuplicateBlockDecision`, `PromptAssembler` (3 construction sites PA:229-230, 240-242, 248-250) | PROPOSED `organizationId`, `correlationId` fields | S | Given a request, When a decision is made, Then both ids equal the request's | B-07 | S3-P2 (identity contract), P1 TS-5 (per S3 pack, unverified) |
| S3-B-09 | Ledger/observability alignment decision | `CentralExecutionLayer` (340-343), `LocalMeasurements`, `accounting/producer/FieldSourceMatrix.md` | PROPOSED: no ledger field change; instead document that ledger `sanitizer_sanitized` is pre-dedup; OR PROPOSED dedup-after count in a non-canonical measurement | M | Given dedup APPLIED, When the ledger entry is written, Then the documented value (pre-dedup) is asserted by a test and the deduped count is available only in the decision/log | none | needs Product Owner decision; ledger canonical fields are frozen (no new canonical field without contract change) |
| S3-B-10 | Observability event and metrics | `PromptAssembler.logAssembled`, `observability.md` mapping | PROPOSED event type for dedup decision; `tokens.removed_by_deduplicator`/`deduplicator.duplicate_count` as TECH-004 names them (optimization-catalog.md TECH-004 row) | M | Given APPLIED/REJECTED, When logged, Then the field names match the cited metric names and no content appears | B-07 | SOURCE-GAP-EXECPLAN-29/35 (no span/event bus in P0); S3-A* per S3 pack |
| S3-B-11 | Fix misleading status reason for kept==0 | `DuplicateBlockEliminator` (DBE:91), `PromptAssembler.decide` (PA:217-220) | PROPOSED distinct reason `all_blocks_duplicate_of_protected` | S | Given user input fully duplicating protected text, When decided, Then status NO_DUPLICATES with the new reason | none | none |
| S3-B-12 | Configuration and rollout controls | `ControlPlaneConfiguration.promptAssembler`, `EaiocCli` (326-331), `CliConfiguration` | PROPOSED: documented operator procedure; optional per-tenant allow-list (needs tenant policy source) ; CLI decision (keep forced-off, and add a test pinning it) | M | Given the CLI, When any config is supplied, Then dedup stays off and a test asserts it; Given the composition root and property true, Then dedup runs | none | S3 decision on rollout scope; per-tenant switch blocked on a policy source (P1) |
| S3-B-13 | Sink hygiene | `ControlPlaneConfiguration` (CPC:98-100) | PROPOSED explicit `getIfUnique` + startup failure on multiple sinks, test for two sinks | S | Given two sink beans, When context starts, Then a clear error (or documented choice) | none | none |
| S3-B-14 | Security-classified user content guard (decision) | `PromptAssembler.decide` | PROPOSED skip when `request.securityClassification()` marks protected content, or document that exact dups of themselves are acceptable (first copy is kept) | S | Given a classified request, When decided, Then documented behavior asserted | none | SOURCE-GAP-EXECPLAN-44 (no mapping of "security-classified" to fields) |
| S3-B-15 | Canonicalization onto ContextItem[]/INTF-007 | new `T1.10` component package (not existing); `DuplicateBlockEliminator` logic reused | PROPOSED `DeduplicationRequest/Result`, `ReversibilityRecord`, `context_version`, per-item (tenant, org) verification TS-5, near-duplicate handling (EC-016/017), recall@K | L | Given ContextItem[] with mixed (tenant, org) pairs, When T1.10 runs, Then only same-pair items are compared and ReversibilityRecords are emitted | B-07, B-08 | P1 (EXE-P1.1.A approval, EXE-P1.1.B core types), SOURCE-GAP-EXECPLAN-44/45/46/52; plan forbids stand-in core types |
| S3-B-16 | Semantic quality gate (QG-006) | none | PROPOSED evaluation harness with a calibrated verifier | L | Given a labelled set, When evaluated, Then equivalence rate and calibration are reported | none | needs live-model evaluation; S3-A* per S3 pack (unverified) |

## 8. Defects and risks noticed (severity is my estimate)
- D-1 (MEDIUM): `DuplicateBlockDecision` carries original and applied request text while the sink is a generic bean with only a Javadoc scoping duty (DEC:16-18; Sink:3-8); a sink that logs or persists it leaks content. Release log line is content-free (PA:260-285), the decision object is not.
- D-2 (MEDIUM): Ledger does not reflect dedup (CEL:340-343): `sanitizer_sanitized` tokens are pre-dedup, so ledger and what was sent diverge when APPLIED. Disclosed in the experiment md but easy to misread as "savings recorded".
- D-3 (LOW-MEDIUM): User block removed because it equals a protected block; if that protected instruction is VOLATILE stability it is appended AFTER the user input (PA:186-187, `route` 294-299), so the retained copy comes later than the removed one, contradicting "first occurrence kept" in assembled-prompt order. Also the retained protected block is in a different region than the original.
- D-4 (LOW-MEDIUM): Decision is published inside `assemble` before the post-assembly gate (PA:191-192 vs CEL:256-270), so decisions (with content) exist for requests that are then BLOCKed and never sent.
- D-5 (LOW): `NO_DUPLICATES / no_eligible_duplicate` is also produced when the whole input duplicates protected text (DBE:91), masking a real exact-duplicate finding.
- D-6 (LOW): Pre-assembly gate uses un-deduped input; a request that fits only after dedup is blocked pre-assembly. Conservative by design (experiment md) but reduces the benefit.
- D-7 (LOW): No input-size cap; `key()`/`replaceAll`/`split` and repeated `spans()` calls in the gate (leading/trailing/separators each re-split) are O(n) with several passes and a HashSet of full block keys; memory roughly a few times the input. `Error`s (OOM/StackOverflow) are not caught, so fail-open does not cover them (PA:231).
- D-8 (LOW): Equality has no Unicode normalization, and `\s` (ASCII) vs `strip()/isBlank()` (Unicode) differ, so NBSP-separated or NFD/NFC variants are treated as different or as non-blank; inconsistent but fail-safe (fewer removals).
- D-9 (LOW): Fence opener detection runs on any non-blank line, including mid-paragraph lines and backtick openers whose info string contains backticks; an unclosed fence swallows the remainder and disables dedup for it (fail-safe).
- D-10 (LOW): Exact dedup cannot distinguish intentional repetition (counting/emphasis tasks); mitigated only by opt-in (CPC:84-92 Javadoc; experiment md).
- D-11 (LOW): `JTokkitTokenCounter` concurrency is "NOT VERIFIED" (its own Javadoc); the stage adds one more call per request on a shared singleton.
- D-12 (INFO/doc): `ContextDeduplicationExperiment.md` first paragraph still describes log fields `dedup_skipped`/`dedup_failed` (older), whereas code logs `dedup_status`/`dedup_reason`/... (PA:264-273); the later section is correct. Test name `nearDuplicates_..._onlyExactAfterWhitespaceCollapsing` and `crlfAndTabVariants...` overstate what the bodies assert.
- D-13 (INFO): CLI cannot enable the stage and no test pins that; the stage is reachable only through the Spring composition root with an explicit property.
- D-14 (INFO): Test counts and the 752-test/28.4% figures are as reported in docs, not verified; per plan line 4847 the final Reviewer-requested edits were not re-reviewed by the Reviewer or re-verified by the Verifier agent.
- Not a defect, confirmed: stage is stateless across requests, so no cross-tenant comparison can occur; it does not call providers, I/O or ledger; it never modifies system/developer text (PA:186-187 routes them unchanged).

---

## S4-36 independent review corrections to this backlog (added after the review)

1. **Label collision:** in the backlog "P1" sometimes means the P1 foundation tier (EXE-P1.1.A...), not the Product Owner question P1 (caller-asserted identity). B-08's "S3-P2 (identity contract)" should read Product Owner P1; S3-P2 concerns accepting the interim stage as the first capability.
2. **Dangling blockers:** items citing "S3 decision" or "S3-A*" without a number (B-04, B-05, B-06, B-10, B-12, B-16) were not reconciled with the packets: B-07 corresponds to proposed S3-A6, B-09 to S3-A8 (with Product Owner input), the bypass and applicability items to S3-A7, the stage's home and order to S3-A5.
3. **Missing items (PROPOSED, to add when authorized):** honour `bypass_optimization` or record a Product Owner-accepted non-conformance (EC-003, HIGH); the decision published before the post-assembly gate (and the pre-gate seeing un-deduplicated text); a test that a missing `tenant_id` is rejected before the stage (none was located among the S3 tests); the AC-052 non-claim; registration of the stage as a unit (H3); updating `ContextDeduplicationExperiment.md` log field names.
4. **Untestable acceptance cells:** B-01 (no item creates the documented status table), B-02 (an either/or), B-03 (no stated bounds), B-05, B-06, B-12 (documentation outputs only): each needs a pass/fail form before use.
5. **B-13:** `ObjectProvider.getIfUnique` returns null on non-unique matches (it would silently drop the sink); the current `getIfAvailable()` already raises on multiple candidates (reviewer's reading of the Spring contract, not executed); restate the premise before use.
6. **B-16:** "live-model evaluation" is unauthorized (no provider calls, no paid API); treat as a future need requiring explicit authorization.
7. The file's header HEAD (`4b27ea8`) is the analysis baseline; the repository has moved since.

