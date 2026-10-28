---
name: eaioc-agent-orchestration
description: >
  Decides WHEN the EAIOC governance agents (eaioc-code-architect, eaioc-code-reviewer,
  eaioc-code-verifier) must participate in an EAIOC execution unit, remediation unit, or Capability
  Gate review, at what granularity (STEP or CAPABILITY), and what governance evidence must be
  recorded — for any phase P0–P5 and any artifact type or language. Use in the main session whenever
  executing an `Execute EXE-*`/`Execute REM-*` unit or a `Review CAPABILITY-GATE` review, and when
  asked what governance applies to a change. Never authorizes execution.
---

# EAIOC Agent Orchestration

**What this skill is.** A decision layer that sits *inside* the existing Mode B protocol
(`docs/execution-plan.md` §18.11–§18.18). It decides which of the three governance agents a unit
needs, when they run, and what evidence goes into the unit's AI Verification report.

**What it is not.** It is not an execution model, and it grants no authorization. The separation:

| Layer | Defines | Where |
|---|---|---|
| Execution plan | WHAT must be done, in which unit, with which Definition of Done | `docs/execution-plan.md` (+ `implementation-plan.md` for tiers not yet atomized) |
| This skill | WHEN Architect / Reviewer / Verifier participate, at what granularity, with what evidence | here + `governance-matrix.yaml` |
| The agents | HOW each performs its analysis | `.claude/agents/eaioc-code-{architect,reviewer,verifier}.md`, sharing `.claude/skills/eaioc-governance/SKILL.md` |

Do not restate agent instructions here or in agent prompts — delegate by `subagent_type` and give
each agent only scope and context. Main session only: a governance subagent never runs this skill.

---

## 1. Invariants (never weakened)

1. One atomic unit per explicit user command; stop after its report. No automatic chaining — an agent
   PASS, a governance PASS, a passing suite, or a commit never authorizes the next unit (§18.11.12,
   §18.12.5).
2. The main session's §18.12 AI Verification of every unit is **always** performed, whatever the
   governance level. Agent reports are *evidence* for it, never a substitute for it and never human
   approval.
3. Human approval (`Approve <unit>`, `Approve CAPABILITY-GATE P0.<n>`) is the only authorization.
   No agent, and not this skill, may claim, infer, or simulate it.
4. A governance `BLOCKED` or `FAIL` that is not resolved inside the same unit's authorized scope makes
   the unit's verdict `AI VERIFICATION: BLOCKED` — no commit, no approval request. The review-round
   limit of §6a bounds automatic review/fix cycles only: it never accepts, downgrades, waives, or
   closes a finding.
5. `NOT_REQUIRED` is not `PASS`; `BLOCKED` is not `PASS`; `PENDING`/`ESCALATED` block any PASS verdict.
6. Capability-level deferral never skips a unit's §18.12 verification and never hides a meaningful
   change: the triviality test (§4) is strict, and anything failing it is STEP-level.
7. P0 rules are unchanged: remediation sequencing, the §18.15 guard, contract-correction-before-code,
   documentation authority (governance skill §1–§2), and "a blocked prerequisite is never bypassed
   because an agent says the code looks right".
8. Already-executed, approved units are never re-governed or re-executed; their evidence is examined
   only through the Capability Gate's Verifier pass.
9. A test or build result is evidence only for the exact source state it ran on, and only if it is
   recorded as in §6b. A role never states "passed" on the strength of another role's say-so, an
   unchanged HEAD, or a result that is missing, stale, partial, or whose state cannot be shown equal; a valid failure is
   evidence of failure, never of a pass.

---

## 2. Resolving the unit (phase-independent)

Read the live plan, never a cached assumption:

1. **Tier/phase.** Implementation priority tiers **P0–P5** are defined (`conventions.md` §25,
   `implementation-plan.md` §8–§13). **No P6 / "Phase 6" exists anywhere in the corpus** — if one is
   named, report it as undefined; do not invent it.
2. **Unit.** Only units defined in `execution-plan.md` exist. Today that is P0
   (`EXE-P0.<n>.<letter>`, `REM-P0.<n>.<letter>-NN`, 6 Capability Gates), plus exactly two P1 units,
   `EXE-P1.1.A` and `EXE-P1.1.B`, defined by `docs/execution-plan.md` §19.2 and executed strict
   per-unit with no Gate (§19.2.4). All other P1+ units are not atomized. The P0 orchestrator and
   `eaioc-execution-governance` are not extended to P1 (D2). A command
   naming a unit the plan does not define is not executable — ask for the canonical ID (§18.11.9).
3. **Capability + sub-phase.** From the unit ID and its §18.4–§18.9 row (or §18.14 remediation table):
   capability, lifecycle sub-phase (A–H per `implementation-plan.md` §6), deliverable, files/modules,
   tests, failure-path test, Definition of Done, preconditions.
4. **Step.** The atomic unit *is* the step. Mode B defines no sub-steps inside a unit. If a unit's row
   lists several deliverables, they are parts of one step — classify them together (usually MIXED).
   If a future plan defines sub-steps, classify each, but still produce one verdict per unit.
5. **Repository state.** `git status --short`, `git diff`, `git diff --staged`, `git log --oneline -15`.
   Record pre-existing and unrelated changes (e.g. `.vscode/`, `CLAUDE.md`, status docs) *before*
   implementing so they are never attributed to the unit. Never reset, stash, or commit them.

---

## 3. Change classes and impact

Classify every changed path (from the actual diff after implementation; from the row's
Files/Modules beforehand). Class definitions, file patterns, and default agent requirements are in
`governance-matrix.yaml` (machine-readable, authoritative for this skill); the summary:

| # | Class | Recognized by (language-agnostic) |
|---|---|---|
| 1 | DOCUMENTATION-ONLY | Prose (`*.md`, `*.txt`, `*.html` docs, comments) that is **not** in the authoritative set |
| 1a | AUTHORITATIVE-DOC | Any Tier 1–2 document (governance skill §1), an ADR, or a unit design note that defines a contract (e.g. a Sub-phase A deliverable) — treated as API/INTERFACE/CONTRACT or ARCHITECTURAL |
| 2 | TEST-ONLY | Files under a test tree or test naming convention (`src/test/**`, `*Test.*`, `test_*.py`, `*_test.go`, `*.spec.ts`, fixtures, test config) |
| 3 | PRODUCTION-CODE | Executable/behavioral source in any language outside test trees (`.java .py .go .js .ts .kt .cs .rs .rb …`) |
| 4 | UI-CODE | Front-end artifacts: `.html .css .scss .jsx .tsx .vue .svelte`, front-end routing/state/API-client modules |
| 5 | CONFIGURATION | Runtime-read config (`application*.yml/.properties`, `.json/.yaml/.toml` read by code, env files) |
| 6 | INFRASTRUCTURE | `Dockerfile`, compose, Kubernetes manifests, Terraform/Pulumi/Bicep, Helm |
| 7 | SECURITY | Any change touching tenant isolation, authz/authn, fail-closed paths, PII/sensitive handling, secrets, `governance/` (SGE/DGE/TMG/HAG/CIS) |
| 8 | OBSERVABILITY | Logging, metrics, tracing, audit emission, metric names, telemetry sinks |
| 9 | API/INTERFACE/CONTRACT | Public types/signatures, schemas, DTOs, enums, error taxonomy, `core/interfaces|schemas|errors`, `interfaces.md` |
| 10 | ARCHITECTURAL | New package/module/component, dependency-direction change, cross-component flow, pipeline stage order, technology choice |
| 11 | DATA/PERSISTENCE | `*.sql`, migrations, store/repository implementations, key layouts, retention/deletion |
| 12 | BUILD/CI-CD | `pom.xml`, `build.gradle*`, `package.json`/lockfiles, `go.mod`, `pyproject.toml`, CI workflows, build scripts (`*.sh`, `*.ps1` used by build) |
| 13 | GENERATED ARTIFACT | Output of a generator (codegen, compiled assets, lockfile regeneration); `target/`, `build/`, `dist/` are never committed |
| 14 | MIXED | More than one class in one unit (the common case) |
| 15 | TRIVIAL/MECHANICAL | Only if the triviality test (§4) passes |

A path can carry several classes (e.g. a Java file changing a public record is PRODUCTION-CODE +
API/INTERFACE/CONTRACT; a store change enforcing `tenant_id` is PRODUCTION-CODE + SECURITY +
DATA/PERSISTENCE). Always take the union.

**Impact** (deterministic, highest rule that matches wins — no numeric scores):

| Impact | Rule |
|---|---|
| ARCHITECTURAL | Class 10, or any change to a Tier-1 document, dependency direction, component/package ownership, pipeline order, or a technology/ADR-governed choice (all ADRs are `PROPOSED`) |
| HIGH | Class 7, 9, or 11; any public-surface or contract change; fail-open/fail-closed behavior; tenant isolation; savings/`verified` accounting; a Tier-2 document |
| MODERATE | New or changed behavior in classes 3, 4, 5, 6, 8, 12; new/changed test assertions |
| LOW | Non-behavioral changes that still fail the triviality test (e.g. test fixture values, private refactor that changes structure) |
| NONE | Passes the triviality test |

---

## 4. Governance level: STEP vs CAPABILITY

**Triviality test** — a change is TRIVIAL/MECHANICAL (impact NONE) only if **all** hold, checked
against the actual diff:
1. It changes only whitespace/formatting, comments/Javadoc prose, import order, or typos in
   non-authoritative prose.
2. No public or package-visible signature, type, field, enum constant, annotation, or serialized name
   changes; no runtime-read configuration value changes.
3. No test assertion, test input that an assertion depends on, or test selection changes.
4. No file in the authoritative set (class 1a) changes.
5. The build compiles and the full test suite result is unchanged.

**Rules:**
- **STEP** level (agents run within the unit, before the unit's verdict) whenever impact is LOW or
  higher. This is the default for every Sub-phase B–H unit that produces code or tests, and for any
  Sub-phase A unit producing a contract/design artifact.
- **CAPABILITY** level (agents deferred to the capability's Gate review) only when impact is NONE.
  The unit still gets its full §18.12 AI Verification by the main session; the governance record
  lists the deferral and why.
- The planned level is re-evaluated against the actual diff before the verdict (§6). A deferral that
  no longer passes the triviality test is escalated to STEP immediately.

---

## 5. Agent invocation matrix

`YES` = required at the stated level. `COND` = required when any listed trigger in
`governance-matrix.yaml` holds, otherwise `NOT_REQUIRED` with the reason recorded. `CAP` = deferred
to the Capability Gate. Required evidence per row is in the YAML.

| Class (impact) | Architect | Reviewer | Verifier | Level |
|---|---|---|---|---|
| TRIVIAL/MECHANICAL (NONE) | no | CAP | CAP | CAPABILITY |
| DOCUMENTATION-ONLY, non-authoritative (NONE/LOW) | no | no | CAP | CAPABILITY |
| AUTHORITATIVE-DOC (HIGH/ARCHITECTURAL) | YES | COND (if implementation also changes) | YES | STEP |
| TEST-ONLY, fixtures/data only (LOW) | no | YES | YES | STEP |
| TEST-ONLY, new/changed assertions (MODERATE) | COND (test establishes a contract) | YES | YES | STEP |
| PRODUCTION-CODE (MODERATE+) | COND | YES | YES | STEP |
| UI-CODE (MODERATE+) | COND | YES | YES | STEP |
| CONFIGURATION, behavioral (MODERATE+) | COND | YES | YES | STEP |
| CONFIGURATION, non-behavioral (NONE) | no | CAP | CAP | CAPABILITY |
| INFRASTRUCTURE (MODERATE+) | COND (topology / ADR-governed) | YES | YES | STEP |
| SECURITY (HIGH) | COND (security architecture) | YES | YES | STEP |
| OBSERVABILITY (MODERATE+) | COND (new metric name, sink, or log contract) | YES | YES | STEP |
| API/INTERFACE/CONTRACT (HIGH) | YES | YES (if code) | YES | STEP |
| ARCHITECTURAL (ARCHITECTURAL) | YES | YES (if code) | YES | STEP |
| DATA/PERSISTENCE (HIGH) | YES | YES | YES | STEP |
| BUILD/CI-CD (MODERATE+) | COND (new dependency, plugin, platform — ADR-0003) | YES | YES | STEP |
| GENERATED ARTIFACT | COND | YES (on the generator/source) | YES (reproducibility + contract) | STEP |
| MIXED | union of the rows above | one pass across the whole change | one pass across the whole change | highest of the parts |

Architect `COND` triggers (any one): new package/module/component; new public type or public
signature; new cross-package dependency or dependency direction change; new third-party dependency;
provider/model/framework name in core; change to fail-open/fail-closed behavior or tenant-isolation
mechanism; new metric name or telemetry sink; persistence or key-layout change; anything the plan
row marks as design or contract; any decision that would need an ADR.

**Sub-phase defaults** (starting point only — the diff decides): A → AUTHORITATIVE-DOC (Architect +
Verifier); B → PRODUCTION-CODE + API/CONTRACT + TEST-ONLY (all three); C → PRODUCTION-CODE +
ARCHITECTURAL (all three); D → OBSERVABILITY + TEST-ONLY (Reviewer + Verifier, Architect COND);
E → SECURITY + TEST-ONLY (Reviewer + Verifier, Architect COND); F → often `NOT APPLICABLE` (no agents;
record NOT_REQUIRED with the N/A evidence); G/H → TEST-ONLY or PRODUCTION-CODE (Reviewer + Verifier).

---

## 6. Workflow inside a unit

```
Execute <unit>                         (explicit user command — the only trigger)
  1. Resolve unit (§2); record pre-existing git state.
  2. Provisional classification from the plan row (§3) → level + agents (§4, §5).
  3. If Architect required: run eaioc-code-architect BEFORE implementing, on the planned design.
       BLOCKED / SOURCE CONFLICT → stop; unit verdict BLOCKED.
  4. Implement exactly the unit (normal Mode B rules).
 4a. Main session runs the unit's required checks once, on the implemented state, and records a TEST
     EVIDENCE block (§6b). This one run is the §18.12.1 E/F execution; nothing repeats it later
     unless §6b makes the evidence non-reusable.
  5. Final classification from the actual diff (only files this unit changed).
       Anything higher than provisional → ESCALATE (§7): add the missing agents.
  6. Run required Reviewer and Verifier — in parallel (independent; neither receives the other's
     report). An Architect report may be passed to them as evidence only. Each receives the TEST
     EVIDENCE block of 4a and consumes it under §6b; neither re-runs the suite on an unchanged state.
  7. Consolidate (§8). FAIL findings that are within the unit's authorized files may be fixed and then
     re-reviewed by the agent that raised them, as a bounded corrective re-review under §6a (delta
     re-review, at most two rounds, then human escalation); anything else → BLOCKED. A fix that
     changes a build/test input invalidates the 4a evidence (§6b): the main session re-runs the
     affected checks once on the corrected state before the re-review.
  8. Main session writes the §18.12 AI VERIFICATION REPORT (unchanged format) + GOVERNANCE RECORD annex.
  9. Commit only if the verdict is PASS / PASS WITH DOCUMENTED NON-BLOCKING GAP.
 10. End with the §18.12.4 checkpoint and STOP.
```

Prompts to agents contain: unit ID, scope (exact files/commits), the plan row reference, the
provisional/final classification, the TEST EVIDENCE block (§6b), and any prior agent report marked
"evidence only — re-derive" (an initial full review re-derives its conclusions; the inputs of a corrective re-review are defined
in §6a). They never contain "approved", "already verified", or instructions that override the
agent's own definition.

**Capability Gate (`Review CAPABILITY-GATE P0.<n>`)** — in addition to the §18.10 questions:
- **Verifier — always**, over the complete capability: every file changed by the capability's
  committed units (first..last commit), full requirement coverage, tests, docs, contracts, security,
  observability, applicable quality gates. Independent; prior reports are evidence only.
- **Reviewer** over every change that was deferred at CAPABILITY level, plus the final state of files
  touched by more than one unit.
- **Architect** only if a deferred change was escalated or the final state shows architecture drift.
- Any agent BLOCKED/FAIL → `AI CAPABILITY GATE VERIFICATION: BLOCKED`.

**Phase level.** No phase gate exists in the plan; do not invent one. When asked for a phase
report, reconstruct Phase → Capabilities → Units → governance from the commit `Governance-*`
trailers (§9), the Gate reviews, and `git log`.

---

## 6a. Bounded review loop: initial full review, delta re-review, escalation

This section governs how many times, and in what form, a review that returned a required finding may
be repeated automatically. It changes review-loop behavior only. It does not change what any agent
reviews or verifies, which tests run, who approves, or §2's unit resolution (per §2 item 2 above); it grants
no authority for any unit that §2 does not resolve.

**Scope of the count.** One *review object* is one unit, one remediation unit, or one Capability Gate
review. The count is kept per agent (Architect, Reviewer, Verifier) per review object. A Capability
Gate review is its own review object with its own initial full review, not a corrective round of any
unit under it.

**Required finding.** A finding that, under §8, makes the agent's status FAIL or BLOCKED (for example
BLOCKER/HIGH/MEDIUM-or-higher findings, unmet Architect conditions, `NON-CONFORMANT` items, a source
conflict). Recorded LOW/INFORMATIONAL follow-ups are not required findings.

**Stage A — initial full review (always).** The agent's first review of a review object is a full
review against the authorized scope, the authoritative source contracts, the accepted design
decisions, the diff or document under review, the acceptance and verification criteria, and every
quality dimension the agent's own definition requires, including security and tenant isolation. This
section never reduces or skips it. Each required finding must carry enough evidence (location,
violated requirement, quoted text) for the Implementer to correct it.

**Stage B — corrective delta re-review (rounds 1 and 2).** After the Implementer corrects findings,
the agent that raised them re-reviews in *delta* mode. The re-review input is exactly:
1. the original findings and the status of each;
2. the exact correction diff since the prior review;
3. the source contracts and accepted decisions that the correction touches;
4. the targeted checks or test evidence relevant to the correction;
5. the current unit and repository-state identity, including any uncommitted changes (an unchanged
   HEAD does not show the working tree is unchanged).

The agent verifies in the actual files that each original finding is resolved and that the correction
introduced no relevant regression in the affected contracts. A finding is not resolved because the
Implementer says so, and prior reports are evidence to inspect, not proof. The agent does not need to
re-derive unchanged source or design material, but only when that material's identity (document and
version, or commit/blob) is established as unchanged; if it cannot be established, treat it as
changed. Delta mode narrows re-derivation of unchanged material only. It does not narrow, waive or
substitute for any required test, regression, security or acceptance check, nor for the main
session's §18.12 AI Verification of the unit's final state. Whether recorded test results
may be consumed or must be re-run is decided by §6b, never by the delta mode itself. Independence is unchanged: no agent receives another agent's findings as a conclusion.

**Stage C — round limit and escalation.** Per agent per review object: **one** initial full review,
then **at most two** corrective delta re-review rounds. If, after the second round, any required
finding is still unresolved (including one newly found in a delta round and not yet corrected), stop
the automatic review/fix cycle, set the unit's governance status to BLOCKED (`AI VERIFICATION:
BLOCKED`: no commit, no approval request), and report to the human:
- the remaining findings, with severity and supporting evidence;
- the corrections attempted;
- why each finding remains unresolved;
- the decisions or missing evidence needed to proceed;
- the next action that needs human authorization, if any.

The limit is a limit on automatic cycles, not an acceptance threshold. Reaching it never approves,
accepts, closes, or downgrades anything (a severity change needs new evidence, as always) and never
marks an incomplete task successful. Unresolved critical, security, tenant-isolation, correctness or
other mandatory-acceptance findings stay blockers whatever the round count. Further correction or
review after the limit requires explicit human direction in the session; that direction is not an
approval and creates no new command, unit identifier or state.

**Stage D — broader re-review.** Delta mode applies only while the correction is bounded and its
impact can be assessed against known contracts and findings. A broader re-review (a full or widened
pass) is justified only by concrete new evidence, such as: the authorized scope expanded materially; a
previously unknown source contract or contradiction was found; the design or implementation changed
beyond the original correction; the correction invalidated earlier evidence or affected further
components; or a newly found defect invalidates an assumption the original review relied on. Record
the exact reason and the triggering evidence in the report. A rejection, or an agent's preference for
a clean slate, is not a trigger. A broader re-review that happens inside the limit uses up one of the
two rounds, and it never resets the count; if the two rounds are already spent, ask for human
direction before any further automatic cycle. A change that raises a unit's classification still adds
the missing agents under §7; that agent's first review of its added scope is its Stage A.

**Stage E — closure record.** The review report, through the `GOVERNANCE RECORD` (§9), states the
unit identity, the initial review result, the corrective rounds used, the findings resolved and
unresolved, the evidence inspected, the relevant source contracts and their identity, the repository
and artifact identity, and the required next state. Only the existing human approval mechanism
(`Approve <unit>`, `Approve CAPABILITY-GATE …`) can move a human-gated unit to an approved state.

---

## 6b. Shared verification evidence: one runner, one tested state

This section governs who executes a required command and how others may rely on the result. It does
not change which checks are required (plan §18.12.1 E/F, the unit row's Tests and Failure-Path
columns, security, tenant-isolation and acceptance checks), what any agent assesses, the §6a review
limit, or any approval. A re-review round (§6a) is not a test run, and a re-run caused by §6b
invalidation is not a review round and does not reset the §6a count.

**Designated runner (one per check, per tested state).**

| Check | Runner | Basis |
|---|---|---|
| A unit's required checks: the row's Tests column, its failure-path test, and the full-suite regression `mvn clean test` from `control_plane/` | **Main session**, once, at workflow step 4a | Plan §18.12.1 E/F assigns these to the AI Verification Claude Code performs ("actually ran in this session"); orchestrator §5 step 4 |
| Any full-suite or targeted run a Capability Gate review needs | **Main session**, once, on the Gate state, before the Verifier is dispatched | The AI Gate Verification is the main session's; the Verifier consumes |
| A review invoked directly, outside a unit flow, with no main-session record (for example the governance skill §11 review, or an agent started by the human) | **The Verifier**, once | No higher-priority assignment exists; the Reviewer and Architect do not run the suite. Its record supports that review only; it is not a governed unit's §18.12.1 E/F execution (see "Governed-unit execution versus delegated records") |
| A further targeted check an agent needs that the recorded run does not cover (a specific test class or method) | The agent that needs it, as a separate targeted check with its own record | Targeted, failure-path and regression checks stay distinct checks; none substitutes for another |

A runner executes a given check once per state. The Reviewer, Verifier, Architect, orchestrator and
consolidation step never repeat an identical command on an identical fingerprint — the only exception
is the bounded re-run an `INCOMPLETE` record allows (Status below), which is a separate record. Parallel agents
never run Maven at the same time in `control_plane/` (they share `target/`).

**State fingerprint (git only; no new script, tool or file).** HEAD alone is not a state identity.
Build/test inputs, established by inspecting the repository (single module; no root POM, `.mvn`,
wrapper, `settings.xml`, Maven profiles or explicit Surefire configuration; no non-Java files under
`src/`; no test reads a file, environment variable or system property; no ignored file under
`control_plane/` other than the generated `target/`): `control_plane/pom.xml` and
`control_plane/src/**`. `docs/`, `control_plane/**/*.md` design notes, `.claude/`, `CLAUDE.md` and
`.vscode/` are documented exclusions: no build or test reads them. Re-check this input list whenever a
POM, profile, wrapper, resource or test that reads a file is added, and add what it reads. The identity
is computed from git output only, never from shell-composed text:

1. `HEAD` — `git rev-parse HEAD`
2. `TRACKED` — the digest of the tracked change set relative to HEAD (staged and unstaged together):
   `git -c core.quotepath=off diff HEAD --binary --no-ext-diff --no-textconv --no-color --no-renames
   --diff-algorithm=myers -U3 --src-prefix=a/ --dst-prefix=b/ -- control_plane/pom.xml control_plane/src
   | git hash-object --stdin`. The options are part of the definition; they override local diff
   configuration. An empty change set digests to `e69de29bb2d1d6434b8b29ae775ad8c2e48c5391`.
3. `UNTRACKED` — `none` when `git ls-files --others --exclude-standard -- control_plane/pom.xml
   control_plane/src` lists nothing. Otherwise the manifest itself, recorded verbatim in the block:
   one line `<git hash-object -- path> <path>` per listed file, in the order git lists them. It is not
   re-digested, because piping text into a hash differs by shell (PowerShell terminates lines with
   CRLF; Git Bash with LF).

Identity = `HEAD`, `TRACKED`, `UNTRACKED`. Two states are the same iff all three are equal (manifests
compared line by line, ignoring line terminators). The tracked digest does not depend on which agent or
shell computes it: a native-to-native pipe is byte-exact in Git Bash, `cmd` and PowerShell 7 (verified
for this repository on the date of this rule, git 2.55 / PowerShell 7.6). The runner computes the
identity before and after the run; the run is on a stable state only if both are equal.

If a consumer's `TRACKED` differs from the recorded one, it first rules out a shell artifact by
recomputing through a byte-exact route (Git Bash, or `cmd /c "…"`). If the digests then still differ,
the states differ and the evidence is STALE. If the consumer cannot reproduce the digest byte-exactly
(for example a shell that re-encodes piped output), reuse is *unverified* for that instance: say so and
do not claim equivalence. A different shell, agent or session is never by itself a reason to re-run.
Identical git configuration is assumed (record `git --version` and `core.autocrlf`); if it differs,
reuse is unverified.

**Execution provenance — recording, consuming and substituting are three different things.** The
fingerprint proves source identity only; it does not prove the runtime environment, the effective Maven
configuration or the dependency bytes. Those are recorded as the run's own provenance (the
`Environment:` and `Context:` lines), never inferred from the fingerprint. Never record credentials or
environment values.

*A. Recording an execution.* The record documents what the designated runner actually executed: the
command, real exit code, the tool's own summary, the source-state identity and the context it ran in. It
is evidence of that execution only — never proof of a different source state, a different command or an
unrecorded context. A valid `FAILED` record is such evidence too.

*B. Consuming a record.* A Reviewer, Verifier, orchestrator or consolidation step that reads a record
executes nothing. It may rely on the record as evidence of what the runner actually ran when all hold:
(1) the record identifies the actual execution (exact command and options, exit code, summary);
(2) the required checks were completed; (3) its state identity equals the state being assessed (the
comparison rule above); (4) the required coverage is demonstrated; (5) the result is complete and
trustworthy (Status below); (6) the recorded context is sufficiently known — the `Environment:` and
`Context:` lines are present and state every override variable and user-level Maven file, so the
consumer can judge applicability to the unit's acceptance requirements; (7) no invalidation condition
below has occurred. The consumer's own shell, session or environment is not a prerequisite for reading
the record: it performs no check of its own environment to do so, and a different shell, agent or
session is never a reason to re-run what it is only reviewing. It still assesses the diff, requirement
coverage, security and acceptance criteria within its own role; a passing result does not establish
architecture, tenant isolation or complete requirement compliance. A recorded override variable or
user-level Maven file does not invalidate the record: it is a disclosed property of that run, weighed
against the acceptance criteria and reported. The sources define no mandatory runtime configuration for
acceptance and none is created here; where a consumer cannot tell whether a recorded condition matters
to a criterion, it reports a limitation or open question, not a re-run and not a failure. An `unchecked`
field is a disclosed unknown, reported as a limitation and never read as `none`. If (6) fails because
the context lines are absent, the record is `INCOMPLETE` as to provenance (Status below).

*C. Re-executing or substituting in another context.* A new execution, or a proposal that an existing
record stand in for a run in another context (different host, OS account, Maven home, environment,
command or options), needs its own applicability assessment. The old record is never presented as proof
that the other context passed. Unless every condition below is established, that context's result rests
on its own run, or is `NOT VERIFIED`: (i) the command and material options are identical (command line,
profile, `-D` properties, `-Dtest`); (ii) Java, Maven and Git versions are equal; (iii) each override
variable is absent in both contexts; (iv) no user-level Maven file in either, and same host, OS account
and Maven home; (v) the dependency rules below. These conditions govern C only — never B. A record from
a directly invoked review or a delegated agent also cannot stand in for a governed unit's mandatory
main-session execution (see "Governed-unit execution versus delegated records").

*Override variables* — `MAVEN_OPTS`, `MAVEN_ARGS`, `JAVA_TOOL_OPTIONS`, `JDK_JAVA_OPTIONS`,
`_JAVA_OPTIONS`, `MAVEN_USER_HOME`, and any other variable known to inject JVM/Maven options or relocate
Maven's user configuration or local repository. A run records, per variable, *absent* (checked by name
presence only, for example `Test-Path env:NAME`; never by reading the value; recorded as `none`),
*present* (the name only) or *unchecked*. The same name in two records is not evidence that the values
are equal. This repository has no safe way to compare values — comparing means publishing or
fingerprinting them, and this contract creates no such mechanism — so equivalence of a *present*
variable between two contexts is never established. Under C that means *absent* in both; under B it
only means the run's record says what was set.

*Maven configuration.* The project defines none (single module; no `.mvn`, wrapper, root POM or project
`settings.xml`). User-level and global configuration — `settings.xml`, `toolchains.xml`,
`settings-security.xml`, `mavenrc` scripts, and the `conf/settings.xml` shipped with the Maven
installation — can change mirrors, repositories, profiles, offline mode and proxies, and so dependency
resolution and test execution. Their content may hold credentials, so it is never read, printed or
hashed for this purpose; only the existence of the user-level files is checked and recorded. The
shipped global `conf/settings.xml` always exists and is not inspected, so **effective global Maven
configuration is not fully verified**, and every record says so (`Context:` line). Same host, OS
account, Maven home and version are recorded as contextual evidence, not as proof that global settings
are identical. Under B this is a documented limitation of the run, not a reason to re-run. Under C, if
the required effective configuration cannot be established as applicable to the other context, the old
result is not presented as proof that that context was tested. What runtime configuration acceptance
requires is not defined by the sources — an open question, not decided here.

*Dependencies — what each layer proves.* (a) Declared coordinates: proven by the fingerprinted
`control_plane/pom.xml` (Spring Boot parent and `jtokkit` at pinned release versions). (b) Effective
resolution context: not proven by the fingerprint; bounded only by the Maven-configuration limitation
above. (c) Artifact bytes actually used: **not verified** — no checksum, manifest or local-repository
fingerprint is recorded and none is created here. A pinned release coordinate and an unchanged Git
fingerprint establish the declared source contract, not the bytes resolved; release immutability and an
untouched local repository are assumptions, never reported as verified. A run that resolved a snapshot,
version range or forced update (`-U`), ran offline against a different repository, or could not show
which artifacts it used, is not accepted as evidence for the pinned declared contract (`INCOMPLETE` as
to provenance, reason recorded). A substitution under C cannot claim the bytes either.

**TEST EVIDENCE block** (the canonical record; it lives in the unit's `GOVERNANCE RECORD` annex, §9,
and other outputs cite its Evidence-ID instead of copying it):

```
TEST EVIDENCE   Evidence-ID: <unit ID> @ <HEAD 12>:<TRACKED 12>:<none | u<count>>
Check: <targeted | failure-path | regression>   Runner: <role>   Run: fresh | reused from <Evidence-ID>
Command: <exact command, with profile/options>   Directory: control_plane/
Exit code: <n>   Summary: Tests run: N, Failures: F, Errors: E, Skipped: S   (as the tool printed it)
State: HEAD <sha>; TRACKED <digest>; UNTRACKED none | manifest lines;   same at start and end: yes | no
Environment: Java <v>, Maven <v>, Git <v>, core.autocrlf <v>; env overrides: none | present: <names only; values neither recorded nor comparable> | unchecked
Context: host <name>; OS account <name>; Maven home <path> (contextual only); user-level Maven files: none | <file names only>; global Maven settings: NOT VERIFIED (content not inspected)
Started: <ts>   Ended: <ts>
Status: VALID | FAILED | INCOMPLETE | STALE | MISSING | NOT RUN   Reason / rerun reason: <…>
```

**Status — a valid failure is evidence, not a defect of the evidence.**
- `VALID` — real exit code 0; the tool's own summary shows Failures 0 and Errors 0; stable state;
  complete; covers the check it is cited for. Skipped tests are reported as skipped, never counted as
  passed; a skip inside a required check makes that check `INCOMPLETE` until explained.
- `FAILED` — **a valid negative result (Case A):** the intended required command ran to completion on
  a correctly identified, stable state and the tool reported one or more failures or errors. Record the
  real exit code, summary and state. The check is failed; no PASS. It is **not** a rerun trigger: the
  same command is never repeated on the same state in the hope of a green result. The finding goes
  back to the authorized correction workflow (§6/§6a); the checks run again only on the corrected state.
- `INCOMPLETE` — **an invalid or inconclusive execution (Case B):** interrupted or timed out; the
  intended check did not run (for example a wrong selection, or a build failure before tests); output
  missing or unparseable; the state changed during the run; the record cannot be bound to a state; its
  execution context lines are not recorded; or there is concrete evidence of a runner or infrastructure failure (for example stale IDE-compiled
  classes, `CLAUDE.md` "Build and test"; a rate limit). It is neither a pass nor a conclusive failure.
  Record why. Per `eaioc-execution-governance` §10 (environmental / tooling failure) the affected
  evidence is `NOT VERIFIED`, never a pass. Re-run only when the check can be run reliably and the
  reason is recorded; at most **once per recorded reason** — if the re-run is again `INCOMPLETE`, stop,
  report `NOT VERIFIED` and escalate (`GOVERNANCE-BLOCKER`). No other retry policy exists in the
  corpus and none is created here.
- `STALE` — **(Case C)** a once-valid result whose tested state no longer equals the current state.
  Keep it and its earlier `FAILED`/`VALID` evidence unchanged. The new run on the new state is a
  separate record (new Evidence-ID); it supersedes the old result only for the same check and the state
  it actually covers.
- `MISSING` / `NOT RUN` — no record exists / the check was not executed.

**Consumption (every consumer first recomputes the current identity — git commands, not a test run —
and compares it as above).**
- **Reviewer:** judges the diff against contracts and decisions and whether the tests adequately cover
  it; inspects the record as factual evidence; where the identity matches, may read the Surefire
  reports in `control_plane/target/surefire-reports/` to confirm it. A recorded `FAILED` result is a
  finding about the code under review; missing, stale, incomplete or contradictory evidence is a finding
  about the evidence. Does not re-run the suite; a passing run does not establish architecture, tenant
  isolation or semantic correctness.
- **Verifier:** keeps its own traceability judgment. It maps each requirement to an asserting test
  using the per-test Surefire results of the recorded run (report times inside the recorded start–end).
  It does **not** re-run a `FAILED` record on an unchanged state; it reports the failure. It re-runs,
  once, only when the evidence is `STALE`, `MISSING` or `INCOMPLETE` (per the rules above), or does not
  cover the required checks or a requirement's asserting test, and records the new run as above. In a
  governed unit, a provenance gap (context lines not recorded) is reported to the main session, the
  runner, to complete; it is not a reason for the Verifier to re-run. A required test it cannot show
  ran is `NOT VERIFIED`, never passed.
- **Orchestrator and main session:** track the required-check set and the runner; map the evidence to
  the unit's accepted state; re-run or request a run only for `STALE`, `MISSING`, `INCOMPLETE` or
  insufficient-coverage evidence, never for a valid `FAILED` result on an unchanged state. The §18.12.3
  report and GOVERNANCE RECORD state which checks ran, which evidence was reused (by Evidence-ID) and
  which are pending. Consolidating reports is not a reason to run anything.
- **Governed-unit execution versus delegated records.** Plan §18.12.1 E assigns the execution to the
  AI Verification Claude Code performs ("Do not claim a test passed unless it actually ran in this
  session"), and §18.19.6 says agent output "is evidence for the main session's §18.12 AI Verification,
  never a substitute for it". So for a governed unit the main-session workflow (step 4a; for a Gate,
  before the Verifier is dispatched) must itself establish that the unit's required checks were
  completed on the authorized unit's current state. A record produced by any other invocation — the
  Verifier in a directly invoked review, a delegated subagent (including the orchestrator running as
  one), or an earlier or separate review — is delegated evidence. It may be consumed to support a
  review and is cited by Evidence-ID, but it does not by itself satisfy §18.12.1 E/F, even when its
  command, state identity and coverage match. The plan does not say whether a run by a delegated agent
  counts as a run "in this session"; that is an open interpretation, not a source fact, and this
  section neither decides it nor edits the plan. No redundancy follows: the main session runs the
  required checks once at step 4a and every consumer uses that record. Letting a delegated record
  satisfy E/F would be a human policy decision, recorded before anyone relies on it.

**Evidence becomes non-reusable (a new run on the current state is required, except as item 4 states) when:**
1. a build/test input changes after the run (any change to the identity) — a prior result, passing or
   failing, is never presented as proof for the new state;
2. the states cannot be shown equal (see the comparison rule: unverified, not equal);
3. a correction changes code or tests — run the applicable required checks on the corrected state;
4. the record's execution context is not recorded, or a run resolved dependencies in a way that cannot
   support the pinned contract (provenance gap, `INCOMPLETE`). Here a new run may not be needed: the
   authorized runner (the main session in a governed unit) may complete a missing context field only
   from contemporaneous records of that same run, such as its captured output or session log, and cites
   that supporting evidence in the record. A field that cannot be reliably reconstructed is never
   inferred, filled from the current environment or assumed; the record stays `INCOMPLETE` as to
   provenance. If the governed acceptance requirement cannot be established from such a record, the main
   session performs a new valid execution under the existing rules and records it as a separate run
   (new Evidence-ID, reason recorded; the once-per-reason limit of `INCOMPLETE` applies). In a governed
   unit a consumer reports the gap to the runner and runs nothing for it. A difference between a
   consumer's own context and the recorded one is not a reason here; it bears only on substitution (C);
5. the run was partial, interrupted, timed out, or its start and end states differ (`INCOMPLETE`).

A valid `FAILED` result on an unchanged state is none of these. A change confined to the documented
exclusions leaves the identity unchanged; the evidence stays applicable for the checks it covers, and
the consumer records that it assessed the changed files as non-inputs. Evidence from before an approved
unit, or from a different unit, is never reused.

---

## 7. Escalation

Escalation is one-way (never de-escalate within a unit) and is triggered by the diff or by any agent
finding. Set the affected agent's status to `ESCALATED`, run it, and resolve before the verdict.

| Discovered | Escalate to |
|---|---|
| "Minor"/trivial change fails the triviality test | STEP level; Reviewer + Verifier |
| Public API, schema, enum, error, or serialized name changed | + Architect (class 9) |
| Authoritative document text changed, or code now contradicts one | + Architect + Verifier (1a); if a contract must change → STOP: contract corrections happen only through user-directed documentation passes |
| Tenant isolation, authz, fail-closed, PII, secrets touched | + Architect if the mechanism changed (class 7) |
| New metric/log field/sink or audit behavior | + Architect if a name or sink is new (class 8) |
| New dependency, store, key layout, technology, cross-package import | + Architect (classes 10/11/12) |
| Test change reveals a requirement or design gap | + Verifier (and Architect if design) — report the gap; do not code around it |
| Agent reports a source conflict | governance BLOCKED — `SOURCE-CONFLICT` stops dependent conclusions |

---

## 8. Statuses and consolidation

Per agent: `PASS` · `FAIL` · `BLOCKED` · `NOT_REQUIRED` (reason mandatory) · `ESCALATED` · `PENDING`.

Agent verdict mapping:

| Agent verdict | Status |
|---|---|
| Architect `APPROVED FOR IMPLEMENTATION` | PASS |
| Architect `APPROVED WITH CONDITIONS` | PASS only once each condition is shown met in the final diff (Verifier/main session); otherwise FAIL |
| Architect `BLOCKED` / `SOURCE CONFLICT` | BLOCKED |
| Reviewer `PASS` | PASS |
| Reviewer `PASS WITH REQUIRED FOLLOW-UP` | PASS if every follow-up is LOW/INFORMATIONAL and recorded; any MEDIUM+ follow-up → FAIL |
| Reviewer `CHANGES REQUIRED` | FAIL |
| Reviewer `BLOCKED BY SOURCE CONFLICT` | BLOCKED |
| Verifier `CONFORMANT` | PASS |
| Verifier `CONFORMANT WITH DOCUMENTED GAPS` | PASS with gaps (each gap must be a registered/deferred, non-blocking item) |
| Verifier `NON-CONFORMANT` | FAIL |
| Verifier `BLOCKED BY SOURCE CONFLICT` | BLOCKED |

Consolidated governance status: any BLOCKED → **BLOCKED**; else any FAIL → **FAIL**; else any
PENDING/ESCALATED → **PENDING**; else **PASS**. Mapping to the §18.12 verdict:
BLOCKED/FAIL/PENDING → `AI VERIFICATION: BLOCKED`; PASS with recorded gaps → at best
`PASS WITH DOCUMENTED NON-BLOCKING GAP`; PASS → the main session's own verdict (which may still be
BLOCKED for its own reasons). Every BLOCKED/FAIL names: finding, artifact, requirement, source
document + section, severity, remediation. Never downgrade a blocker.

---

## 9. Evidence record and traceability

Append this annex to the §18.12 report (the report's own format is unchanged):

```
GOVERNANCE RECORD
Phase/Tier: P<k>   Capability: <n — name>   Unit: <ID>   Step: <unit | named sub-step>
Classes: <list; MIXED if >1>   Impact: <NONE|LOW|MODERATE|HIGH|ARCHITECTURAL>
Level: STEP | CAPABILITY — reason: <rule applied>
Files (this unit): <paths>   Excluded (pre-existing/unrelated/generated): <paths>
Architect: <status> — <verdict or NOT_REQUIRED reason>
Reviewer:  <status> — <verdict; BLOCKER/HIGH count>
Verifier:  <status> — <verdict; matrix rows / statuses summary>
Escalations: <from → to, trigger>
Test evidence (§6b): <Evidence-ID(s); per check: runner, fresh|reused, status — blocks as defined in §6b>
Review loop (§6a): initial full review=<verdict>; corrective delta rounds used=<0–2> per agent;
  resolved=<IDs>; unresolved=<IDs>; broader re-review=<none | reason + triggering evidence>;
  human escalation=<none | raised, with items per §6a Stage C>
Repository/artifact identity: <HEAD sha; uncommitted state; artifact blob/diff identity>
Evidence inspected: <sources with version/identity; checks and tests with command and result>
Findings carried: <IDs/titles, severity, disposition>
Consolidated governance: PASS | FAIL | BLOCKED | PENDING
Gate status: <unit verdict>; human approval: PENDING (never set by AI)
```

When the unit is committed, add trailers to the commit body (the title convention is unchanged):

```
Governance-Level: STEP
Governance-Classes: PRODUCTION-CODE, API/INTERFACE/CONTRACT, TEST-ONLY
Governance-Agents: architect=PASS reviewer=PASS verifier=PASS
```

Traceability uses the existing model, not a new one: requirement IDs (`OBJ/SEC/NFR/AC/H`) →
`architecture.md` → `INTF-NNN` → capability/unit (`execution-plan.md`) → commit → tests → the
Verifier's matrix rows (which cite those IDs) → the `Governance-*` trailers → `Approve` commands
recorded in `CLAUDE.md`/runbook status. `requirements-traceability.md` remains the requirement-level
register; this skill adds no new ID series.

Units with no commit (N/A sub-phases, Gate reviews) have their record only in the report; the
runbook/`CLAUDE.md` status update is where it persists, when the user asks for it.
