# RECONSTRUCTED GOVERNANCE RECORD — created 2026-12-18; not the original contemporaneous RECORD.md

**Unit:** `REM-P0.6.C-06` — Anthropic Reasoning-Usage Fidelity and Inclusive Output Accounting (Separately Authorized; anchored to `P0.6.C` for numbering only). Governing text: `docs/execution-plan.md` §18.14.9 (plan v1.1.53).
**Created:** 2026-12-18 (about 19:45 +05:30), by Claude Code in a retroactive reconciliation session, from recovered evidence. Nothing here is backdated and nothing is an original signed or agent-authored report.
**Status words used here:** IMPLEMENTED and COMMITTED (in a general checkpoint commit); TESTED (fresh run 2026-12-18); AI-VERIFIED (`PASS WITH DOCUMENTED NON-BLOCKING GAP`, §9); **HUMAN-APPROVED 2026-12-18** (see the addendum at the end; this text was written while acceptance was still pending).

## 1. Why this record is reconstructed
The plan (§18.14.9, "Review and verification") calls for a GOVERNANCE RECORD annex. The original, reported as `evidence-REM-P0.6.C-06\RECORD.md` (5,905 bytes, mtime 2026-12-17 11:23), was **NOT LOCATED**. Searches performed: the repository tree (including `docs/evidence/`), the known scratchpads `s\861626760542`, `s\873430020134`, `s\277292609640`, the Temp roots (`EAIOC-C06-baseline/dev/post-*`, `eaioc_audit`) and `D:\GenAI` to depth 3. If it is found later it must be preserved beside this file, not merged or overwritten.

## 2. Scope and exclusions
In scope: retroactive verification of C-06 code already in Git, and documentation reconciliation. Excluded: no reimplementation, no re-execution of the unit, no Java or test change, no provider call, no `REM-P0.6.C-05`, no capability gate, ADR or Master Plan decision, no `Approve REM-P0.6.C-06`.

## 3. Chronology (sources are session text unless stated)
- 2026-12-16: C-06 registered (plan v1.1.51, corrected v1.1.52). Architect pre-flight `APPROVED FOR IMPLEMENTATION, WITH CONDITIONS` (session `6e37734e`; transcript only).
- 2026-12-16 17:55Z: `Execute REM-P0.6.C-06` (session `6e37734e`, line 1442). 2026-12-16 18:10Z: one run of `aStalledBody_afterTheTimeout_hasItsConnectionClosedByTheClient_notLeftOpen` failed at 15.24 s (12 s await) — cause not established.
- 2026-12-17 12:25Z: bounded parser-fallback implementation authorized (session `6e37734e`, line 2575; prompt §4.3 tolerates duplicates inside the discarded detail); 12:36Z scope clarification (session `aa063c09`, line 89). Isolated runs 18:27-18:39 (+05:30): baseline 834/0/0/3; targeted 42; regression 381 (3 skipped); full 846/0/0/3 + `PackagedCliIT` 17/17.
- 2026-12-18: post-fallback Reviewer and Verifier hand-backs; code committed in checkpoint `86447b5` (§5); fresh isolated full run 19:23-19:31 (§7); post-fallback Architect review; Product Owner approval (§4).

## 4. Authority and provenance
- **Historical Execute authorization:** session-text only (the sessions and lines above). There is no contemporaneous repository authorization record. The plan itself calls such records "session text, not a committed repository record".
- **Product Owner approval, 2026-12-18:** "I accept R-01 Option A and approve the recommended C-06 finding classifications and governance reconciliation package," recorded as an operator approval in this Claude Code session (relayed by the operator's execution prompt; no stable message ID is available and none is invented). It authorizes retroactive verification and documentation reconciliation only.
- **Checkpoint commit:** the plan's commit exception said no commit was authorized without a separate operator instruction. `86447b5` was created on the operator's checkpoint instruction (per the checkpoint push report of 2026-12-18, a scratchpad document); it carries no C-06 trailer and is not a C-06 unit commit.

## 5. Source commit and base
C-06 code first appears in `86447b56a0e0f06ab58920461ef787d0b85d1601` (parent `a573c542`), nine `control_plane/src` files, +854/-33. Base commit for this reconciliation and the fresh run: `9b69f958b7e5fa92fde28451812772b0c4c20f76` (HEAD = `origin/main`, tree clean at the start; plan v1.1.52 and runbook hashes as expected).

## 6. Source behavior A–H (line references revalidated against HEAD `9b69f95`)
Git blob IDs at HEAD: `AnthropicMessagesExecutionPort.java` 2e6ffdd6dde237317fb3ac9216ac3aea5cf1fc4b; `ExecutionUsage.java` d47457aae5624fea18539d3a84db920203cff1dd; `MemberResolver.java` 1ae1076980e0bc0b3989f3026c36b81ca0dd2466; `LedgerMember.java` 8875e8c90313724a7c518874ca6a914a3a90cfe7; `AnthropicMessagesExecutionPortTest.java` 19c683f0c6b9edcaabb6294822dd82d2c914389d. (Working-tree SHA-256 values differ by CRLF/LF; the Reviewer/Verifier-observed hashes were of CRLF working-tree files. A content-normalized comparison of the adapter, its test and `RealProviderExecution.md` against the committed files was equal; this is a content tie-out, not a byte-identical claim.)

| | Behavior | Evidence in HEAD | Label |
|---|---|---|---|
| A | `ReasoningInclusion {INCLUDED_IN_OUTPUT, UNKNOWN}`; 4-arg constructor yields `UNKNOWN` | `ExecutionUsage.java` 24-50 | VERIFIED IN SOURCE; TESTED (fresh run) |
| B | `thinking_tokens` → `reasoningTokens`, declared `INCLUDED_IN_OUTPUT` | `AnthropicMessagesExecutionPort.java` 469-470, 492-508 | VERIFIED IN SOURCE; TESTED |
| C | strict parse with duplicate-key detection first | 94, 269, 324-341 | VERIFIED IN SOURCE |
| D | bounded fallback: one unique root `usage`, one direct detail, one attempt, same strict mapper and validation | 324-441 (`acceptedTree`, `locateOptionalDetail` 351, `exactRange` 410) | VERIFIED IN SOURCE; TESTED |
| E | dropped/unusable detail is null, never zero; output not increased | 492-518 | VERIFIED IN SOURCE; TESTED |
| F | `MemberResolver` charges output once; `NOT_MEASURED` where a distinct reasoning rate cannot be allocated | `MemberResolver.java` 165-185 | VERIFIED IN SOURCE; TESTED |
| G | one content-free `PROVIDER_USAGE_DETAIL_INVALID` warning (member name only) | 511-518 | VERIFIED IN SOURCE (tests assert no values, per Reviewer) |
| H | no unrelated change | diffstat within the plan's file list; `pom.xml` unchanged | per Reviewer/Verifier; not re-diffed line by line |

Tests present: `ExecutionTypesTest`, `MemberResolverTest` (`includedReasoning_*`), `ExecutionEntryProducerTest`, `CliReportTest`, `AnthropicMessagesExecutionPortTest` (thinking-token and fallback cases).

## 7. R-01 — Option A (Product Owner decision, 2026-12-18)
Accepted behavior: the strict parser runs first; only after it refuses the document may the locator run; it must find exactly one root `usage` object and exactly one direct `output_tokens_details` member; only that value's exact range is replaced by `null`; duplicate keys and over-long numeric tokens are tolerated only inside that discarded value; the whole sanitized body is re-parsed by the unchanged strict mapper and all mandatory/cache validation runs again. Still rejected: duplicate root `usage`, duplicate direct detail member, duplicates outside the value, malformed/incomplete/trailing JSON, broken text inside the value, invalid mandatory or cache fields, ambiguous or multiple candidate locations. Dropped reasoning is null/`UNKNOWN`, never zero; output tokens are not increased; output is never double-charged; unallocatable cost stays `NOT_MEASURED`; one bounded content-free warning. The 4,194,304-character scanner ceiling is an implementation guard, not a provider maximum or contract. **Condition-7 disclosure:** the 2026-12-16 Architect pre-flight (condition 7, known only from the Verifier's quotation) expected duplicates/oversized values inside the detail to stay invalid-JSON rejections; the implementation deliberately differs, and this decision accepts it. No code change is authorized by the decision.

## 8. Fresh test evidence (AC6, current)
- Worktree `D:\GenAI\Practice\_worktrees\Tok_Agent-C06-retroverify-9b69f95`, detached at `9b69f95`, clean; primary checkout and its `target/` untouched.
- Command `mvn -o -B clean verify`, working directory `<worktree>\control_plane`; Java 25.0.1, Maven 3.9.9, Windows 11, offline.
- Start 2026-12-18T19:23:52+05:30, end 19:31:33+05:30 (7:36); exit 0; `BUILD SUCCESS`; no provider call, no credentials, fake transport only.
- Surefire XML (not terminal only): 78 suites, **846 tests, 0 failures, 0 errors, 3 skipped**; packaged-jar `PackagedCliIT` **17 tests, 0 failures/errors** (344.6 s).
- The 3 skipped tests were attributed to `ScriptedPortContractTest` in the earlier manifest; that attribution is preserved as reported and was not re-derived per method. The stalled-body test ran in this run and did not fail.
- Integrity check on 2026-12-18 before use: the fresh-run `MANIFEST-sha256.txt` verified with 0 mismatches. Accepted by the Product Owner as the current AC6 test evidence; the original 2026-12-17 pre-flight command/environment record remains missing.

| Claim | Status |
|---|---|
| 846/0/0/3 full suite; PackagedCliIT 17/17 | FRESHLY REPRODUCED 2026-12-18 (and RECOVERED from `post-step4-verify.log`, 2026-12-17) |
| 834 baseline; targeted 42/42; regression 381 (3 skipped) | REPORTED/RECOVERED from raw logs; not reproduced |
| Performance (four runs, 10 warm-up + 30 measured, p50/p95 and allocation, provisional 3.0 ceiling) | REPORTED/RECOVERED (`perf/*.txt`); not re-measured |
| Mutation checks | One log only (`mut.log`: 42 run, 6 failures); logs 2-6 NOT LOCATED; no fully evidenced six-log run is claimed |
| 39-form parser corpus | not rerun; 38 forms recreated (per Verifier) |

## 9. Reviews and §18.12.3 verdict
- **Architect (post-fallback, read-only, 2026-12-18):** `APPROVED WITH CONDITIONS` — record the R-01 decision and update the condition-7 disclosure (both done here). Provenance: subagent hand-back in session text; no agent-authored file exists.
- **Reviewer:** `PASS WITH REQUIRED FOLLOW-UP` (R-01 MEDIUM; R-02, R-03 LOW). **Verifier:** `CONFORMANT WITH DOCUMENTED GAPS` (technical conformance; governance readiness "not yet ready" at the time). Both are **transcript-derived copies** of agent hand-backs (not original agent-authored or signed reports), reviewing the then-uncommitted tree at `a573c54`; content later tied out to `86447b5` (X-11). Pre-fallback Architect/Reviewer/Verifier outputs and the fallback Architect design report exist only as session text.
- **AI VERIFICATION: PASS WITH DOCUMENTED NON-BLOCKING GAP** (§18.12.1 J; ten dimensions of §18.12.3 recorded in plan v1.1.53 §18.14.9). Basis: acceptance criteria 1-6 met on the committed tree (AC6 by the fresh run), no HIGH or blocking finding, the gaps below classified non-blocking by the Product Owner. Plain `PASS` is not issued. This is not human acceptance.

## 10. Finding dispositions (Product Owner, 2026-12-18; no other classification invented)
| ID | Disposition |
|---|---|
| R-01 | Option A accepted (§7); plan and `RealProviderExecution.md` corrected |
| R-02 | non-blocking; direct `exactRange` negative tests absent — future hardening backlog |
| R-03 | non-blocking; only `mut.log` retained; mutation logs 2-6 not located; no six-log claim |
| R-04 | informational; heap figures are a proxy, not a measured peak or bound |
| R-05 | informational; four-run characterization, round 1 noisy; no SLO or generalized fallback guarantee |
| R-06 | informational; observation/log does not report fallback use |
| R-07 | informational; ordinary-path speedup is from removing two reparses, not fallback efficiency |
| R-08 | non-blocking; readability corrected in `RealProviderExecution.md` |
| X-01 | documentation correction made (stale "all typed provider failures" sentence) |
| X-02 | unresolved historical/non-blocking; ~15.2 s failure on 2026-12-16, cause unknown, no root-cause claim; passed in all four post-fallback runs and the 2026-12-18 run |
| X-03 | future hardening; depth-498 boundary and at-most-once attempt untested directly |
| X-04 | documentation clarification made (4,194,304 is a local scanner guard aligned to the JDK 4 MiB body cap, not a provider limit) |
| X-05 | informational; warning argument evaluated before result construction; no practical failure mode; no code change |
| X-06 | documented accounting policy/inference, not a provider fact; made explicit in the plan and `RealProviderExecution.md` |
| X-07 | future hardening; no test asserts `PreExecutionCostEstimator` non-modification |
| X-08 | governance reconciliation: provenance recorded in §4 (session text, not a repository record) |
| X-09 | this reconstructed record |
| X-10 | provenance limitation preserved (§9) |
| X-11 | mitigated by content tie-out (§6); no byte-identical claim |
| X-12 | accepted as current AC6 evidence with the historical limitation (§8) |

## 11. Missing artifacts (not recovered; not claimed)
Original `RECORD.md`; mutation logs 2-6; the original AC6 pre-flight command/environment record for the 2026-12-17 runs; pre-fallback Architect/Reviewer/Verifier report files; the fallback Architect design report as a durable file; the 178-file C-06 evidence manifest named in the checkpoint report.

## 12. Retention and hashes
Raw evidence (logs, XML, reports, recovered artifacts, perf data) is not in Git. Retained copies (copied byte-identical, never moved): `D:\GenAI\Practice\_evidence\REM-P0.6.C-06-retroverification-20261218\` (`fresh-run/`, `recovered-historical/`, `reports/`). Working copies also remain in the session scratchpads (volatile). The tracked `docs/evidence/REM-P0.6.C-06/MANIFEST-sha256.txt` lists sha256, size and relative path for every retained file, recomputed on 2026-12-18. The retention directory is a local convention for this reconciliation, not an established repository policy.

## 13. Outstanding and not done here
`Approve REM-P0.6.C-06` NOT YET GIVEN (human acceptance pending). No capability gate, `REM-P0.6.C-05` (human approval pending), ADR (`ADR-0005` stays `PROPOSED`), Master Plan decision or other unit was approved or touched. Follow-ups retained as backlog: R-02, R-03, X-03, X-07; X-02 stays unexplained. `CLAUDE.md` may still describe C-06 as registered; it was not edited here.

## Addendum (2026-12-18, after creation) — human approval
The operator issued `Approve REM-P0.6.C-06` in the Claude Code session on 2026-12-18, after the AI verification above (no stable message ID; none invented). It approves this unit only, with the documented non-blocking gaps in §10. §13's statement that the command was not yet given described the state at creation and is superseded by this addendum. No gate, `REM-P0.6.C-05`, ADR, Master Plan decision or other unit is approved. Recorded in plan v1.1.54.
