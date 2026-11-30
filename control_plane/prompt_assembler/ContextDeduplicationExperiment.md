# Duplicate-block elimination: first measurable context optimization

**What:** `DuplicateBlockEliminator` removes exact duplicate blocks (blank-line separated, at least 40 characters after
whitespace collapsing) from the *user-supplied* input of a prompt. The first occurrence is kept. System and developer
instructions are never modified; they only serve as the reference a user-input duplicate is compared against.

**Where:** `control_plane/src/main/java/com/eaioc/controlplane/prompt_assembler/` — `DuplicateBlockEliminator` and the
optional `PromptAssembler(DuplicateBlockEliminator, TokenCounter)` constructor. The no-argument `PromptAssembler()` is
the unchanged baseline. `ControlPlaneConfiguration` wires the optimized assembler, so the central execution layer and
both budget gates see the reduced prompt. The `PROMPT_ASSEMBLED` log line adds `dedup_removed_blocks` and
`dedup_tokens_saved` only when blocks were removed.

**Safety:** exact match only (case-sensitive, whitespace-collapsed); no similarity or semantic judgment; short blocks
(separators, `OK`, list items) are never touched; fails open (an exception keeps the original input, logged as
`dedup_failed`); deterministic and idempotent; provider-neutral (no vendor logic, no I/O).

## Reproduce

```
cd control_plane
mvn -o test -Dtest=DuplicateBlockEliminationTest     # 13 tests; the EXPERIMENT lines are printed to the console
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

Optimization overhead: about 20–150 microseconds per call in this run (the first cases include JIT warm-up). This is an
indicative local timing, not a benchmark, and is not asserted by the test.

## Quality evidence and limits

- Deterministic evaluator (exact retention), **not** an LLM semantic evaluation: every distinct input block survives
  (or, for the repeated-instruction case, survives in the unchanged system prefix); the system prefix is byte-identical;
  no-op cases leave the prompt byte-identical; the result is reproducible.
- The workload is synthetic and chosen to expose the behavior; real traffic will show a different, possibly much smaller,
  reduction. The 28.4% is not a production guarantee.
- Removing a repeated block can change meaning where the repetition itself is meant as emphasis; the 40-character
  threshold and exact-match rule make this rare but not impossible. No semantic-equivalence claim is made.
- Only user input is optimized. The request schema carries no retrieved-context list, so deduplication across retrieved
  documents, tool results or conversation turns is not covered.
- The measurement does not include provider-reported usage, and the cached-input versus input-token semantics remain
  undecided (see the provider adapter contract suite).
