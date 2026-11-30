# Duplicate-block elimination: first measurable context optimization

**What:** `DuplicateBlockEliminator` removes exact duplicate blocks (at least 40 characters) from the *user-supplied*
input of a prompt. A block is a run of non-blank lines; a fenced code region (```` ``` ```` / `~~~`) is always one block.
The first occurrence is kept. System and developer instructions are never modified; they only serve as the reference a
user-input duplicate is compared against. This is a user-input-only interim; it is **not** the corpus's
`T1.10-CONTEXT-DEDUPLICATOR` (TECH-004, INTF-007), has no canonical-copy/reversibility record, and does not cover
retrieved context, tool results or history items.

**Where:** `control_plane/src/main/java/com/eaioc/controlplane/prompt_assembler/` — `DuplicateBlockEliminator` and the
optional `PromptAssembler(DuplicateBlockEliminator, TokenCounter)` constructor. The no-argument `PromptAssembler()` is
the unchanged baseline. The `PROMPT_ASSEMBLED` log line adds `dedup_removed_blocks` and `dedup_tokens_saved` when a block was removed, or `dedup_skipped` (`counter_mismatch`, `no_token_saving`) / `dedup_failed` when not applied; only a failure also logs a WARN.

**Activation (decision after the quality review): explicit opt-in, default OFF.** Set
`eaioc.optimization.duplicate-block-elimination.enabled=true` to enable it in `ControlPlaneConfiguration`. Reason:
exact matching cannot tell intentional repetition (emphasis, "repeat this twice", counting/transform tasks, legal
wording) from redundancy, and there is no semantic quality checkpoint for it (TECH-004 is "enable after validation").
Enabling it by default is an operator decision once such evidence exists. Budget gating: the pre-assembly gate still
evaluates the un-deduplicated sanitized input (a conservative bound); the post-assembly gate and the provider see the
optimized prompt. The ledger's local measurement still uses the sanitizer's counts, so the saving appears only in the
log line.

**Safety rules (after review remediation):**
- Exact match, case-sensitive. The key keeps line breaks and leading indentation (Python, YAML, nested lists differ
  when their layout differs); it ignores only line-ending style and trailing whitespace (interior spacing is significant). The
  40-character minimum counts content with whitespace runs collapsed.
- Short blocks (separators, `OK`, list items) are never touched; near-duplicates are never touched.
- Only a removed block and the separator that followed it disappear; every other separator, leading and trailing text is
  byte-for-byte unchanged.
- If removal would leave no block (the whole input duplicates protected text), the input is returned unchanged.
- Applied only when the tokenizer is the sanitizer's own and the recount is a real saving; otherwise the original is
  kept (`dedup_skipped`). Any `RuntimeException` keeps the original input and logs a WARN
  (`PROMPT_OPTIMIZATION_FALLBACK`); `Error`s propagate.
- Deterministic, idempotent, provider-neutral, no I/O.

**Review record (2026-11-30):** an independent Architect/Reviewer/Verifier review of commit `17bb05f` reproduced three
defects in the first version, all fixed in the follow-up: (1) a user input equal to a system/developer block became an
empty request; (2) the whitespace-collapsing key treated Python/YAML that differ only in indentation as duplicates;
(3) blank lines inside a code fence split it into fragments that were deduplicated independently. Separator
normalization on removal and the missing counter-failure test were also fixed. The earlier statement that "both budget
gates" see the reduced prompt was inaccurate (see Activation).

## Reproduce

```
cd control_plane
mvn -o test -Dtest=DuplicateBlockEliminationTest     # 22 tests; the EXPERIMENT lines are printed to the console
```

## Results (synthetic workload, measured on this machine)

Tokens are counts of the final assembled prompt by the project's local tokenizer (JTokkit cl100k): a measured local
count, **not** a provider-billed figure. Cost is **not computed** (no valid pricing basis in this experiment).

| Case | Chars base→opt | Tokens base→opt | Reduction | Blocks removed |
|---|---:|---:|---:|---:|
| repeated tool output (3x error trace) | 766→426 | 157→83 | 47.1% | 2 |
| history re-sent twice (3 blocks x2) | 766→384 | 167→84 | 49.7% | 3 |
| instruction repeated in user input | 513→378 | 103→80 | 22.3% | 1 |
| no redundancy (no-op) | 384→384 | 84→84 | 0.0% | 0 |
| short repeats only (no-op) | 135→135 | 26→26 | 0.0% | 0 |
| near-duplicates (no-op) | 373→373 | 96→96 | 0.0% | 0 |
| **Total** | | **633→453** | **28.4%** | 6 |

Optimization overhead: tens to a few hundred microseconds per call (about 25–440 in the latest run) (the first cases include JIT warm-up). This is an
indicative local timing, not a benchmark, and is not asserted by the test.

## Quality evidence and limits

- Deterministic evidence only (exact retention and byte-preservation tests, including indentation, fences, CRLF and
  separators, empty-result, counter failure and counter mismatch), **not** an LLM semantic evaluation; no semantic
  equivalence claim is made and none can be made without live model evaluation.
- The workload is synthetic and chosen to expose the behavior; real traffic will show a different, possibly much
  smaller, reduction. The 28.4% is not a production guarantee. The arithmetic (633 to 453 tokens) and the same-input,
  same-tokenizer comparison were re-verified; the no-op cases are byte-identical.
- **Unresolved by design:** intentional repetition and counting/transform tasks ("repeat this paragraph twice", "how
  many times does this appear") are altered by any exact deduplication; this is why activation is opt-in.
- Only user input is optimized. The request schema carries no retrieved-context list, so deduplication across retrieved
  documents, tool results or conversation turns is not covered.
- The measurement does not include provider-reported usage; cost is not computed.
