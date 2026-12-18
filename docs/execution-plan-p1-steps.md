# EAIOC — P1 Step-by-Step Claude Code Execution Runbook

> **STALE BASE — do not execute from this runbook (notice added 2026-12-08).** It was generated from plan v1.1.15. `EXE-P1.1.A` has since been registered and executed (`9fa58f8`), so statements below that no `EXE-P1` unit has been executed are out of date; its revised note is not approved and `EXE-P1.1.B` is blocked. Later P1 decisions, `interfaces.md` 1.4.0, `architecture.md` §49, `conventions.md` 1.2.0 and EC-214–EC-222 are not reflected. **`docs/execution-plan.md` §19 is authoritative.** Text below is unchanged. This notice authorizes nothing.

**Document class:** Downstream operator runbook (execution-governance layer). Generated in MODE A — P1 execution-plan generation — documentation only. No P1 source code, test, or configuration was written in producing it.  
**Based on:** `docs/execution-plan.md` v1.1.15 (header version; see `P1-RB-OBS-13` for a stale Document Control row), repository state `2825c70` (HEAD = origin/main at generation).  
**Procedural precedent:** `docs/execution-plan-p0-steps.md` (P0 operator runbook).  
**Purpose:** Describe how P1 would be executed — one governed unit at a time — after this runbook has been reviewed and explicitly approved by the human operator **and** the governance-enablement prerequisites in §20 are satisfied.  
**Authority:** This runbook authorizes nothing by existing. Where it differs from any authoritative source, the authoritative source wins (§2).  
**Scope (PROPOSED structure):** 11 execution groups, 82 proposed `EXE-P1.<group>.<letter>` units, 10 proposed Group Gates (92 proposed checkpoints). The Gates are adopted only by `GE-1.b`. 25 `DA-NNN` modules (`DEF-04`–`DEF-07`) and 16 other items (`DEF-01`–`DEF-03`, `DEF-08`–`DEF-20`) are deliberately deferred or blocked with no `EXE-P1` ID (§10, §20.3).  
**Execution model:** One command at a time. Every unit is first AI-verified, then (in the only mode usable today) presented for explicit human approval. Neither substitutes for the other.  
**Current state:** No `EXE-P1` unit has been executed. No `EXE-P1` command is valid today (§3, §25).  
**Status of the structure (read this first):** The authoritative sources establish the P1 *techniques* (nine `architecture.md` §36 items, ten `TECH-NNN` IDs) and the human decisions HDR-5 to HDR-13 (`execution-plan.md` §19.1; the earlier HDR-1 to HDR-4 are recorded in the plan's version history and §38 gap rows, not in §19.1). They do **not** establish the atomization. The 11-group structure, the Foundation group, the A–H decomposition applied to every technique group, the 82-unit count, and the 10 Group Gates (with the 92-checkpoint count) are **this runbook's PROPOSED planning and execution structure**. They are not authoritative architectural facts, they are **non-operative**, and they become operative only if adopted through `GE-1` (§20). `implementation-plan.md` §6 and §9.1 give the A–H lifecycle in full only for the P1 exemplar (`TECH-003` with `DA-001`); applying it to the other techniques is this runbook's extrapolation. The runbook-wide `P1-R`, `TC` and `S-n` rule sets are likewise this runbook's proposals, adopted only through `GE-1.a`.  
**Authority labels used throughout:** `SOURCE-CONFIRMED` — directly established by the authoritative corpus (spelled out where a conclusion could be mistaken for authority; an unlabelled statement that carries a citation is confirmed only to the extent that citation supports it). **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** — a planning inference by this runbook; it is not authority. **[HUMAN DECISION REQUIRED]** — cannot be resolved by this runbook. A human decision (HDR) is never cited here as authority for a conclusion that the HDR does not itself make.  
**Current planning consequence (see §3.4):** under the conservative interpretation this runbook follows, every group's first Sub-phase A is expected to end `BLOCKED`. That is not a permanent P1 governance decision, and alternate treatment is a `GE-1` human decision that is not operative now.  

**Runbook-local, non-authoritative identifiers (defined here, not registered in any upstream document):**
- `P1-RB-OBS-NN` — a runbook-local observation: a fact found while writing this runbook that no HDR decision or existing gap record covers. It is not a registered source gap. It is carried to the first unit that must act on it, and registered by a future human-directed plan correction (§18).
- `AHD-G<g>-n` and `AHD-X-n` (§8.4) — an anticipated human-decision point: a question this runbook knows a unit's Sub-phase A will have to raise. It is a pre-announced stop, never a pre-made decision.
- `GE-n` — a governance-enablement prerequisite (§20). It is separate from technique implementation.
- `S`, `T`, `S-candidate` and `CE-1`/`CE-2`/`CE-3` — **runbook-local, non-authoritative planning labels** for composition class and composition-evidence level (§17). The composition-class label `S` is unrelated to the DA relationship class `S` (`DA-R1`, §10) and to the security rules `S-n` (§16.1). Neither HDR-12 nor any other source defines them, and any equivalent `CE-n` notation in this runbook is covered by this statement.
- `DEF-nn` — a deferred or blocked item with no `EXE-P1` ID (§20.3).
- `E-<group>`, `PC-n`, `TC-n`, `P1-R<n>`, `S-n` and `DA-R<n>` — runbook-local labels for deferred DA extensions, common preconditions, the technique contract, the runbook rules, the security rules and the DA grouping rules; none is defined by any upstream document.

---

## 1. Purpose and Scope

### 1.1 What this document is

An operator runbook for the P1 tier ("High-Confidence Optimization", `architecture.md` §36; `conventions.md` §25). It turns the P1 sequencing in `implementation-plan.md` §9, the P1 Human Decision Package (HDR-5 to HDR-13, `execution-plan.md` §19.1), and the technique schemas in `optimization-catalog.md` into a list of atomic, individually-verifiable execution units.

### 1.2 What this document is not

- It is not an authorization. No `Execute` command naming an `EXE-P1` unit is valid until §20's prerequisites are met (§4.4).
- It does not amend `execution-plan.md`. `execution-plan.md` §19 currently states that P1 is not atomized. This runbook proposes the atomization; adopting it is governance-enablement item `GE-1` (§20).
- It does not implement, define, or invent any contract. Every contract it cites already exists in the corpus. Where one does not, it says so (§18).
- It does not claim any P1 technique is validated, enabled, or saving anything. P1 units deliver BUILD only (§15).

### 1.3 P1 inventory in one paragraph

`architecture.md` §36 names **nine** P1 items. They map to **ten** `TECH-NNN` IDs, because "Output schema/length control" is `TECH-017` plus `TECH-018` (`P1-RB-OBS-02`). In this runbook's proposed structure all ten are separate groups after one shared foundation group. Twenty-five `DA-NNN` modules were examined individually (§10): none was judged, by this runbook's own analysis (**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**, routed to **[HUMAN DECISION REQUIRED]** `GE-1.g`), to warrant an independent P1 execution unit, so none receives an `EXE-P1` ID in this proposal. Five specialize a P1 technique and are attached to that technique's group as deferred extensions.

### 1.4 Resulting structure (PROPOSED — see the status note at the top)

| Quantity | Value | Notes |
|---|---|---|
| Execution groups | 11 | 1 foundation + 10 technique groups. The techniques are source-defined; the grouping and the foundation are proposed |
| Proposed units | 82 | foundation 2 (A, B); each technique group 8 (A–H). The decomposition is the runbook's, not source-defined |
| Group Gates | 10 (PROPOSED, `GE-1.b`) | technique groups only; the foundation closes at `Approve EXE-P1.1.B` |
| Gated checkpoints | 92 | 82 units + 10 Group Gates; Gates are never units and never get an `EXE-P1` ID or a commit |
| Deferred/blocked register entries | 20 | `DEF-01`–`DEF-20` (§20.3): 2 blocked, 18 deferred; 4 of them cover the 25 DA modules; no `EXE-P1` ID |
| `REM-P1.*` remediation units | 0 registered | none may be created by this runbook |

"Proposed" is not "will produce a commit". As in P0, a unit may close `NOT APPLICABLE` or verification-only with no commit when the live sources prove it (§5, P1-R12).

---

## 2. Authority and Precedence

### 2.1 Authority statement

This runbook is subordinate to every document in the corpus. It reconciles nothing against itself. If a unit's definition here differs from an authoritative source, the unit stops with `AI VERIFICATION: BLOCKED` and the difference is reported as a runbook defect (§23.4).

### 2.2 Documented precedence only

No precedence is assumed beyond what the corpus documents. The orders actually documented are:

- `conventions.md` header: Problem Statement > Engineering Specification > Architecture > Interfaces > `conventions.md`.
- `execution-plan.md` §4: frozen documents; then `requirements-traceability.md`; ADRs; the Implementation Readiness Gate; `implementation-plan.md`.

Two documents that conflict, with no documented resolution, are an inconsistency requiring a human decision (a frozen-source inconsistency where both are frozen-tier). They are never resolved by this runbook. A difference found while writing it, which this runbook does not resolve, is `P1-RB-OBS-03` (`implementation-plan.md` §9.2 versus `optimization-catalog.md` `TECH-020`).

### 2.3 What this runbook sits below (document families — not a precedence ranking)

This list groups documents by family. It is **not** a precedence order. The only precedence orders the corpus documents are the two cited in §2.2, and no ranking among the families is assumed here. This runbook is subordinate to every family listed.

| Family | Documents | Role for P1 |
|---|---|---|
| Primary authority | `docs/Ent_Agent_LLM_Inference_Opt_Control_Plane_problemstatement.txt` | Primary authority |
| Companion authority | `docs/Ent_Agent_LLM_Inference_Opt_Control_Plane_Engineering_Spec.md` | Companion authority |
| Baseline | `architecture.md`, `interfaces.md`, `conventions.md`, `edge-cases.md`, `scenario-matrix.md` | Baseline |
| Technique-level contracts | `optimization-catalog.md`, `cache-strategy.md`, `agent-optimization.md`, `inference-optimization.md`, `quality-gates.md`, `eval.md`, `observability.md`, `security.md`, `provider-matrix.md`, `SCALING.md` | Technique-level contracts |
| Traceability, decisions, sequencing | `requirements-traceability.md`, ADRs (`docs/adr/0001`–`0007`), `implementation-readiness-gate.md`, `implementation-plan.md` | Traceability, decisions, sequencing |
| Execution plan and its recorded human decisions | `execution-plan.md` (v1.1.15), including §19.1 (HDR-5 to HDR-13) and §38 (gap register) | The authoritative execution plan, and the human decisions it records |
| This runbook | `docs/execution-plan-p1-steps.md` | Downstream; overrides none of the above |

Within this corpus, `execution-plan.md` (§18.11) governs which units may be executed and on whose command, and the human decisions it records (§19.1) narrow the scope of whichever future unit first atomizes P1; HDR-7's condition is stated as binding. This runbook cannot widen what they permit.

### 2.4 Hard invariants inherited unchanged

These are not restated for emphasis; they bind every unit (root `CLAUDE.md`, rules 1–9):

1. Provider neutrality — core code imports no provider, model, framework, MCP library or embedding model.
2. Fail-open on optimization, fail-closed on security — never conflated (`conventions.md` §16.2).
3. No reasoning-budget cut solely to hit a token target.
4. Tenant isolation is absolute (`tenant_id` first namespace component; no cross-tenant lookup, share, or blend).
5. Never fabricate savings; unverifiable accounting is `unverified` and excluded.
6. Security-classified content is never pruned, compressed away, or deduplicated out.
7. Research benchmark percentages are validation targets, never hard-coded results.
8. No full conversation-history replay to a sub-agent.
9. `conventions.md` §24 is the anti-pattern review checklist.

---

## 3. Current P1 Governance Status

### 3.1 Two models, kept apart

**A. The P1 governance model intended by the authoritative plan.** `execution-plan.md` §19 says only the following:

- P1 is **not atomized** into `EXE-P1.<n>.<letter>` units in that document.
- P1's build sequencing is that of `implementation-plan.md` §9, "unmodified".
- `conventions.md` §25's validation-matrix gate must be satisfied before default-enable.
- A future plan revision or Mode A regeneration is the place to atomize P1.
- `execution-plan.md` §19 ties atomization to P0's benchmark substrate existing "to validate against", and `implementation-readiness-gate.md` §26 states "P0 being clear to begin does not unlock P1". §15 shows that substrate cannot yet run an optimized path (`DEF-16`). That tension is carried into `GE-1` for the human to weigh; this runbook does not resolve it.

`execution-plan.md` §19.1 adds nine human narrowing decisions (HDR-5 to HDR-13). `execution-plan.md` §18.20 defines a continuous, path-scoped execution model, but it is written in P0 terms (`"Phase" means Capability`; commands named `EXE-P0.<n>.<letter>`). The plan never states that §18.20 governs P1.

So the plan does **not** currently define: P1 unit IDs, a P1 gate model, or a P1 path-continuation model. This runbook proposes all three, marked **PROPOSED** wherever they are not already in the plan, and `GE-1` is the step that would adopt them.

**B. The governance mechanisms actually present in the repository today.**

| Artifact | P1-operative today? | Evidence |
|---|---|---|
| `docs/execution-plan.md` v1.1.15 | **No.** Defines no `EXE-P1` unit | §19: "Not atomized into `EXE-P1.<n>.<letter>` units" |
| `docs/execution-plan-p0-steps.md` | **No.** P0 runbook | Own title and scope |
| `.claude/agents/eaioc-p0-execution-orchestrator.md` (v1.1.1) | **No.** P0-scoped | Own description: commands `Execute EXE-P0.<n>.<letter>` / `Execute REM-…`; "Capability" semantics |
| `.claude/skills/eaioc-execution-governance/SKILL.md` (v1.2.0) | **No.** P0-scoped | Its §2 lists "P1–P5 unit execution" as out of scope |
| `.claude/skills/eaioc-agent-orchestration/SKILL.md` + `governance-matrix.yaml` | **Partly.** Phase-independent in principle; unit resolution reads only units defined in `execution-plan.md` | Its §2 item 2: "Today that is P0 only … P1+ … not atomized" |
| `.claude/skills/eaioc-governance/SKILL.md` | **Yes** for shared rules (source tiers, no-fabrication, evidence labels, self-check). Its plan references name v1.0.7 and are stale | Own text; stale version is a `P1-RB-OBS` candidate for `GE-4` |
| `.claude/agents/eaioc-code-architect.md`, `-reviewer.md`, `-verifier.md` | **Yes**, read-only evidence agents. Cannot approve or authorize | Own text; none names `EXE-P0` except one passing mention in the Architect |
| Root `CLAUDE.md` "one rule that matters most" | **No.** Written for `EXE-P0.*` | Own text |

**Conclusion.** Today no mechanism can mechanically drive an `EXE-P1` command. This runbook does not pretend otherwise. The enablement work is listed in §20 and is **not** performed by this document.

### 3.2 Mode

| Mode | Status |
|---|---|
| P1 Mode A (plan/runbook generation) | Complete with this document, pending human review |
| **P1 Mode B (gated unit execution)** | **NOT OPEN.** Opens only when §20's `GE-1` to `GE-5` are satisfied and the operator issues an explicit `Execute EXE-P1.<g>.<l>` |

### 3.3 Approval-model default

Until a human adopts a P1 path-continuation model (`GE-1`, decision `GE-1.c`), the **only** usable model is **strict per-unit**: every `Execute` is followed by an AI Verification report, then a human `Approve`, and nothing chains. This is `execution-plan.md` §18.2's original per-unit rule, which §18.2 (as qualified by §18.20) keeps in force outside a §18.20 authorized path, so it is the most restrictive model the plan describes (that rule is written for `EXE-P0` units; applying it to P1 is part of `GE-1.c`). The `CONTINUING` footers in §22 are shown for completeness and are **INACTIVE** in strict mode.

### 3.4 Current planning consequence: every group's first Sub-phase A is expected to end BLOCKED

**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL] and [HUMAN DECISION REQUIRED — `GE-1.h` to `GE-1.j`].** This runbook follows a conservative interpretation for planning purposes (§8.2). Under it, every group raises at least one `AHD` (group 1 raises `AHD-X-2`; each technique group raises its own `AHD-G<g>-*` and/or the cross-cutting `AHD-X-1`), and an `AHD` that the governing plan has not itself classified as non-blocking makes that group's Sub-phase A end `AI VERIFICATION: BLOCKED` (no commit, no approval request) until the human records the decision. So the first run of each Sub-phase A is expected to end `BLOCKED`. In particular, `AHD-X-2` makes `EXE-P1.1.A` end `BLOCKED` first, and the B of groups 2–5 depends on its answer.

This is a **current planning consequence**, not a permanent P1 governance decision, and not an authoritative determination that `execution-plan.md` §18.20 is formally applicable to P1. Whether §18.20.H / §18.20.K.2 apply to P1, whether an `AHD` is governed as a "gap", whether decisions may be pre-recorded, and whether any alternate treatment may be adopted are `GE-1` human decisions (§20.1). No alternate treatment is operative unless it is formally adopted. The conservative stop behavior is deliberately kept: it is not weakened merely to avoid blocking execution. Pending `GE-1.o`, the same interpretation blocks every unit that lists `SOURCE-GAP-EXECPLAN-40` to `-43` (§8.3, §14.0.2), and an unfavourable outcome would keep them blocked; because `GE-1` must complete before any `Execute` (§4.4), this is decided before any unit runs.

---

## 4. P1 Canonical Commands

### 4.1 Forms

```text
Execute EXE-P1.<group>.<letter>
Approve EXE-P1.<group>.<letter>
Review GROUP-GATE P1.<group>      # PROPOSED, NON-OPERATIVE until GE-1.b
Approve GROUP-GATE P1.<group>     # PROPOSED, NON-OPERATIVE until GE-1.b
```

- `<group>` is an integer 1–11 (§13). `<letter>` is a lifecycle sub-phase `A`–`H`. Group 1 defines only `A` and `B`.
- `GROUP-GATE` is **PROPOSED and NON-OPERATIVE** (§24). It exists only for groups 2–11. There is no `GROUP-GATE P1.1`.
- `Review GROUP-GATE` (PROPOSED, NON-OPERATIVE) asks for the Gate review and AI Gate Verification. It authorizes no implementation and no approval.
- `Approve GROUP-GATE` (PROPOSED, NON-OPERATIVE) is valid only after an `AI GROUP GATE VERIFICATION: PASS`.

### 4.2 Examples (illustrative, not authorization)

```text
Execute EXE-P1.1.A
Approve EXE-P1.1.A
Execute EXE-P1.2.A
Review GROUP-GATE P1.2            # PROPOSED, NON-OPERATIVE until GE-1.b
Approve GROUP-GATE P1.2           # PROPOSED, NON-OPERATIVE until GE-1.b
```

### 4.3 Reserved, not created

```text
Execute REM-P1.<group>.<letter>-NN
```

No `REM-P1` unit is registered. This runbook may not create one. A remediation unit exists only if a human-directed `execution-plan.md` correction registers it (mirroring `execution-plan.md` §18.14).

### 4.4 Validity

A command is valid only if **all** hold:

1. The unit exists in §14 of this runbook.
2. This runbook has been explicitly approved by the human operator.
3. `execution-plan.md` itself permits it — i.e. `GE-1` has been completed (the plan no longer says P1 is not atomized).
4. A P1-capable executor exists and is loaded (`GE-2` to `GE-4`), and the session was started after those artifacts were added (agent definitions register only at session start).
5. The unit's prerequisites (§14, §11) are met and the prior unit/Gate states are as §13 requires (Gate states exist only under the PROPOSED Gate model).

Until then, any `Execute EXE-P1.*` is answered with a refusal that names the unmet condition. Refusal is not a failure; it is the correct response.

### 4.5 Never valid

```text
Execute P1.2          (capability/group shorthand — retired in P0, never created for P1)
Execute P1
Implement P1
Continue with P1      Proceed      Go ahead      Next      Implement everything ready
Execute EXE-P1.2      (group without a letter)
Execute EXE-P1.2.A through H   (a range)
```

A message that names no canonical unit ID is never authorization (`execution-plan.md` §18.11.9); and, by analogy to §18.20.P (`GE-1.j`), no success signal creates authorization inside or outside any open path. The executor asks for the canonical ID instead of guessing.

### 4.6 No verification command

There is no operator command for AI Verification. It runs automatically inside every `Execute` and `Review`. Never combine an approval and the next execution in one message.

---

## 5. Mandatory Execution Rules

These restate and extend P0's rules. The numbered rules are P1-specific labels (`P1-R<n>`).

| ID | Rule |
|---|---|
| `P1-R1` | **One unit only.** `Execute EXE-P1.g.X` authorizes exactly that sub-phase — not the next, not another group, not the Group Gate (PROPOSED). |
| `P1-R2` | **No unauthorized chaining.** A passing test, a commit, an `AI VERIFICATION: PASS`, a clean `git status`, an approval, or a closed Gate never authorizes the next unit or the next group (`execution-plan.md` §18.20.E and §18.20.P, by analogy; `GE-1.j`). |
| `P1-R3` | **Sequential only.** Dependency independence between groups is not permission for parallel or interleaved execution (`execution-plan.md` §18.3). One group, one sub-phase at a time. |
| `P1-R4` | **AI Verification before any approval request.** After `BLOCKED` there is no approval request, no commit, and no next-unit authorization. |
| `P1-R5` | **No invention.** A missing contract, type, threshold, or algorithm is reported as `BLOCKED` or registered as a gap. It is never filled. Where a human must decide, the unit stops with an `AHD`/HDR request (§8). |
| `P1-R6` | **Architect pre-flight precedes implementation.** For any unit that creates code, the Architect assessment runs **before** the code is written, not after. (`EXE-P0.2.B` and `EXE-P0.3.H` recorded after-the-fact routing as a disclosed deviation; P1 does not repeat it.) |
| `P1-R7` | **One commit per changing unit**, containing only that unit's own files. Commit title: `P1-<g>.<letter>: <Technique> — <Sub-phase>`. Never `CLAUDE.md`, `.vscode/`, runbook or status documents, or another unit's files (`execution-plan.md` §18.16; §18.20.L by analogy, `GE-1.j`). |
| `P1-R8` | **No fake commits.** A `NOT APPLICABLE` or verification-only unit has no implementation commit. |
| `P1-R9` | **Consumers never create shared foundations.** A technique unit that needs a `core/` type that does not exist reports `BLOCKED`; it does not create it (P0 Rule 9; `execution-plan.md` §18.13). The shared context-engine types are owned by group 1. |
| `P1-R10` | **No source-document edits inside a unit.** A unit changes only its own deliverable files. A needed correction to `interfaces.md`, `architecture.md`, `conventions.md`, an ADR, or `execution-plan.md` is a separate human-directed pass. |
| `P1-R11` | **No push, no CI, no deployment.** P1 units commit locally. Pushing is a separate human act. |
| `P1-R12` | **Genuine N/A only.** A sub-phase closes `NOT APPLICABLE` or verification-only only when the live sources prove it, with the proof recorded in the report. A row's pre-stated expectation is a hypothesis, not a finding. |
| `P1-R13` | **Re-verify every row against the live sources.** `execution-plan.md` rows and this runbook's rows have both been wrong before (P0 found `EXE-P0.1.G`'s "no dedicated scenario" claim inaccurate). Re-check each cited ID before relying on it; record any correction in the commit message. |
| `P1-R14` | **BUILD ≠ validated ≠ enabled.** No unit, report, commit message or status document may describe a built technique as validated, shadow-tested, rolled out, or default-enabled (§15). |
| `P1-R15` | **No savings claims.** A unit may report measured token counts and counters. It never reports a cost or savings figure unless it comes from a `verified = true` ledger entry (Capability 1's rule). In practice, P1 BUILD reports none. |
| `P1-R16` | **Baseline must be green.** Before each unit, `mvn clean test` (run from `control_plane/`) is green on the current HEAD. The recorded baseline at generation is 193/193 (per `CLAUDE.md`; to be re-run, not trusted). |

### 5.1 Pre-existing out-of-band change

`.vscode/settings.json` has a pre-existing uncommitted modification. It is unrelated to P1. No unit stages, commits, resets, or stashes it.

### 5.2 Execution assistance

The main session routes the Architect, Reviewer and Verifier automatically per `eaioc-agent-orchestration`. The operator never types "run agent X". Specialist output is evidence, never authority (`execution-plan.md` §18.19). `eaioc-guide` and `eaioc-dashboard` are not used inside a unit.

---

## 6. AI Verification Protocol

### 6.1 When it runs

Automatically, inside every `Execute EXE-P1.*` (after the unit's work and tests) and every `Review GROUP-GATE P1.*` (PROPOSED, NON-OPERATIVE until `GE-1.b`). It happens **before** any human approval request.

### 6.2 The report

```text
AI VERIFICATION REPORT

Execution Unit: EXE-P1.g.X
Group: <name>
Sub-phase: <name>
Mode: strict per-unit            (or: authorized path — INACTIVE until GE-1.c)

 1. Scope Verification:
 2. Source Verification:
 3. Requirement Verification:
 4. Architecture Verification:
 5. Test Verification:
 6. Negative/Failure-Path Verification:
 7. Git Verification:
 8. Dependency/Precondition Verification:
 9. Source-Gap Verification:
10. Security/Governance Verification:
11. Execution-Assistance Verification:

AI VERIFICATION: PASS / BLOCKED / NOT APPLICABLE / PASS WITH DOCUMENTED NON-BLOCKING GAP

Blocking Issues:
<none or explicit issues>
```

P0's report (`execution-plan.md` §18.12.3) has ten lines, the tenth being Execution-Assistance Verification. This runbook's report has eleven lines: P0's first nine dimensions, Security/Governance Verification added as line 10, and P0's execution-assistance line (§18.12.1.K / §18.19) carried as line 11. The **added** line is therefore line 10; line 11 is P0's dimension K renumbered and may not be dropped without a plan amendment. The four verdicts are exhaustive. `CONTINUING` states are footers, never a fifth verdict.

### 6.3 What each line must contain

| # | Line | Must show evidence of |
|---|---|---|
| 1 | Scope | Only the requested unit executed; no later sub-phase; no other group; no unrelated file; no upstream document modified (`git diff --name-only` named) |
| 2 | Source | The live authoritative sections were **re-read** (not taken from this runbook); each cited ID exists; the implementation matches the source; no invented schema, field, threshold or algorithm |
| 3 | Requirement | Each listed requirement ID → satisfied / not satisfied / not applicable, with the test or artifact that shows it |
| 4 | Architecture | Package/module boundary (`conventions.md` §2.1–§2.2); dependency direction; provider neutrality; state ownership; tenant isolation; fail-open/fail-closed disposition; composition class (§17) |
| 5 | Test | The exact command, its result, and the relevant evidence. A test is not claimed unless it ran in this session |
| 6 | Negative/failure-path | The row's failure-path test ran; or `N/A` with the row's own reason, proven |
| 7 | Git | `git status --short`, `git diff --stat`, `git diff --name-only`; for a committed unit, `git log -1 --oneline` and that the commit holds only the unit's files |
| 8 | Dependency/precondition | Prerequisites verified **by inspecting the repository and approval records**, not by trusting this runbook's text |
| 9 | Source-gap | Every gap in the unit's header table and in the common source-gaps row of §14.0.2 was checked; each is open and plan-classified non-blocking, resolved, plan-unclassified (§8.3, `GE-1.o`; under the conservative interpretation of §14.0.2 the unit is then `BLOCKED` until `GE-1.o` is decided), or has made the unit `BLOCKED`; no gap was silently closed |
| 10 | Security/governance | Tenant isolation test; security-classified content untouched; fail-closed behavior on missing/invalid evidence; HDR-7 conditions where applicable; no governance gate treated as optimization (§16) |
| 11 | Execution assistance | Which agents/skills ran and why; none modified a file; none approved or authorized anything; each finding resolved, documented non-blocking, or `BLOCKED` |

### 6.4 Verdict rules

- `BLOCKED` — any required dimension unmet, any prerequisite unproven, or any unresolved blocking gap, AHD, or HDR. No commit. No approval request.
- `NOT APPLICABLE` — the sub-phase is genuinely inapplicable (P1-R12). No commit.
- `PASS WITH DOCUMENTED NON-BLOCKING GAP` — the unit is complete and a named, open gap remains that **the plan itself** classifies as non-blocking. The gap ID is named. An open `AHD` or Human Decision Request is never such a gap unless the plan classifies it so (`execution-plan.md` §18.12.1.I; and §18.20.K.2 as read under the conservative planning interpretation of §8.2, which is not a determination that §18.20 governs P1 — a `GE-1` human decision); this runbook cannot classify one. For the plan-unclassified gaps `SOURCE-GAP-EXECPLAN-40` to `-43`, and for gaps registered outside the plan, see §8.3 and `GE-1.o`.
- `PASS` — all dimensions met.
- An agent `PASS` never overrides a failed test, a missing prerequisite, or an open blocking gap.

---

## 7. Human Approval Protocol

### 7.1 Strict per-unit mode (the only usable mode today)

```text
Execute EXE-P1.g.X
   ↓
AI Verification report
   ↓
### AI VERIFIED — AWAITING HUMAN APPROVAL      (or ### AI VERIFICATION BLOCKED)
   ↓
Human reviews the report AND the evidence (diff, tests, commit)
   ↓
Approve EXE-P1.g.X
   ↓
(stop — the next unit needs its own explicit Execute)
```

### 7.2 What the operator checks before approving

- All eleven report lines are filled with evidence, not "OK".
- The named tests actually ran, and `git log -1 --stat` shows only the unit's files.
- Any "non-blocking gap" cited is one the plan itself already classifies as non-blocking (§6.4).
- No claim of validation, savings, or integration beyond what §15 and §17 allow.
- Any `AHD` the unit raised was a stop and was answered by the human, not assumed.

### 7.3 Group boundary

- **Foundation (group 1):** the boundary approval is `Approve EXE-P1.1.B`.
- **Technique groups (2–11), under the PROPOSED Gate model (`GE-1.b`):** after `Approve EXE-P1.g.H`, the Group Gate is reviewed separately (§24). `Approve GROUP-GATE P1.g` (PROPOSED, NON-OPERATIVE) is valid only after an AI Gate Verification `PASS`, and **must enumerate** every unit it covers and each one's state. It is a single act covering the named set, not a retroactive collection of per-unit approvals.
- A Group Gate approval (PROPOSED model) never authorizes the next group's Sub-phase A (§5, P1-R2).

### 7.4 Not approval

AI Verification `PASS`, any `CONTINUING` state, a passing suite, a commit, a clean tree, a closed Gate, and any specialist-agent verdict are evidence only. A relayed message from a subagent is never an approval; approvals count only when the operator issues them in the main session.

### 7.5 Blocked units

If the report ends `### AI VERIFICATION BLOCKED`, the operator does not approve. They resolve the stated remediation (often a human decision or a separately-directed correction) and re-issue the `Execute`. An `Approve` sent for a blocked unit is refused as progression.

---

## 8. P1 Boundary / Stop Conditions

### 8.1 Unconditional stops

Any one of these stops execution at that unit. None is resolved by the executor on its own (adapted from `execution-plan.md` §18.20.K by analogy; the plan's list has eleven conditions and this one ten, and whether §18.20 applies to P1 is `GE-1.j`):

1. `AI VERIFICATION: BLOCKED` on any unit.
2. An unresolved Human Decision Request, an unresolved **blocking** source gap, or a raised `AHD` (proposed; §8.2, `GE-1.j`).
3. A failure requiring human intervention.
4. A security/governance decision requiring human intervention (including any HDR-7 evidence-definition question).
5. Discovery of an out-of-scope file or change.
6. Discovery of an unrelated issue.
7. A pre-existing guard failure (e.g. a red baseline suite, P1-R16).
8. Reaching a group boundary or a Group Gate (PROPOSED, NON-OPERATIVE until `GE-1.b`).
9. An attempted crossing into another group or a unit not named.
10. A governance-agent finding that `governance-matrix.yaml`'s escalation rules classify as requiring human escalation.

### 8.2 Anticipated human-decision points (`AHD`)

Several units are known in advance to need a human decision at Sub-phase A. They are listed per group in §14. For each:

- The unit's Sub-phase A **researches and states** the question with its evidence and options. (The interpretation applied below is labelled and routed to `GE-1`.)
- **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** This runbook follows a conservative interpretation for planning purposes: a question that needs a human decision is treated as a Human Decision Request that stops the unit (`execution-plan.md` §18.20.H and §18.20.K.2, applied by analogy), and a missing contract or source gap ends the unit `AI VERIFICATION: BLOCKED` unless the plan itself explicitly classifies the gap as non-blocking (§18.12.1.I). That is **not** an authoritative determination that §18.20 is formally applicable to P1, nor that an `AHD` is a "gap" for those clauses; both are **[HUMAN DECISION REQUIRED]** for `GE-1` (`1.j`, §20.1). This runbook cannot classify an `AHD` as non-blocking. Accordingly, under this interpretation, when Sub-phase A raises an `AHD` that the plan has not classified as non-blocking, **A ends `AI VERIFICATION: BLOCKED`**: no commit, no approval request, no next-unit authorization. The executor does not leave the design note in the working tree: it gives the note's content, the question, and the evidence and options in its response. If a note was already written before the block was found, §23.3 applies: the executor reports it and stops, the human decides whether to discard it, and `PC-5` governs the re-issued `Execute`.
- The human records the decision in a separately directed documentation pass (in the style of `execution-plan.md` §19.1 / §18.14.6; the executor never records or presumes it) and then re-issues `Execute EXE-P1.g.A`. A decision recorded before the `Execute` would be a decision of the same kind `execution-plan.md` §19.1 records, but no plan text provides a P1 pre-A path, and some `AHD`s (for example the `CE-3` design or the pruning rule) need evidence that only A produces. Whether and how decisions may be pre-recorded is **[HUMAN DECISION REQUIRED]** for `GE-1` (`1.h`); this runbook adopts no such path.
- Any alternate treatment of an open `AHD` (for example, committing A with the question stated and blocking only B) would require formal adoption or amendment of the governing plan at `GE-1`. It is **NOT operative now**, and this runbook does not adopt it.

### 8.3 Open non-blocking gaps do not stop a unit

A source gap that is open but classified non-blocking for the unit in question does not stop it, and is not marked resolved merely for being non-blocking (`execution-plan.md` §18.20.K.2 as clarified by HD-CG-P0.3-17, applied by analogy; whether it governs P1 is `GE-1.j`). `SOURCE-GAP-EXECPLAN-29`, `-30`, `-31`, `-32`, `-35`, `-37`, `-38` and `-39` are recorded in the plan as "documented non-blocking P0 gap", and `-01` and `-02` as non-blocking for the P0 capabilities (HDR-9 and HDR-10 confirm `-37`, `-38` and `-39` still open for the P1 wave); whether that P0-era classification carries into P1 is **[HUMAN DECISION REQUIRED]** (`GE-1.o`). `SOURCE-GAP-EXECPLAN-40` is recorded as a P1 architecture prerequisite (HDR-4) and preserved, not resolved (HDR-12); `-41`, `-42` and `-43` are recorded as P1 contract gaps scope-narrowed by HDR-5, HDR-6 and HDR-7. The plan's register does not describe any of these four as "non-blocking"; whether a unit may proceed under them with `PASS WITH DOCUMENTED NON-BLOCKING GAP` (§6.4) is **[HUMAN DECISION REQUIRED]** (`GE-1.o`). Gaps registered outside `execution-plan.md` §38 — in sibling documents (`SOURCE-GAP-CACHESTRAT-*`, `-SECURITY-*`, `-QUALGATE-*`, `-AGENTOPT-*`, `-OBS-*`, `-EVAL-*`, `-OPTCAT-*`, `-IRG-*`) or in a unit design note (`CORE-GAP-*`) — and this runbook's own `P1-RB-OBS-*` observations carry their classification, if any, in those places and not in `execution-plan.md`; whether that satisfies §6.4's "the plan itself classifies" is **[HUMAN DECISION REQUIRED]** (`GE-1.o`(iii)). This runbook states no default for them: because `GE-1` must complete before any `Execute` (§4.4), the question is decided before any unit runs. All of them are carried as open throughout P1 (§18).

### 8.4 Cross-cutting anticipated decisions

Two questions cut across several groups. They are raised once, at the first group that needs them, and the recorded answer binds the others unless a later group's A raises a specific deviation. Both hold up the B of the groups named: each must be recorded before the raising unit's A can pass (§8.2). Under §8.2 the unit that raises one ends `BLOCKED` until it is decided. Whether either can be decided earlier is **[HUMAN DECISION REQUIRED]** for `GE-1` (`1.h`, §8.2).

| ID | Raised at | Question | Gates B of |
|---|---|---|---|
| `AHD-X-1` | `EXE-P1.2.A` (or the first of groups 2–5, 7, 8 actually executed) | Handling of absent/invalid screening (CIS) evidence, per `P1-RB-OBS-06`: `conventions.md` §13.10 says a screening failure is fail-closed (reject or quarantine, never admit unscreened content), while the proposed default returns a non-processing outcome and leaves rejection to a composition layer that does not exist. Which reading binds, and in what evidence form | groups 2, 3, 4, 5, 7, 8 |
| `AHD-X-2` | `EXE-P1.1.A` | How root rule 6's "security-classified content" (SEC-protected instructions, PII policies, auth rules) maps onto `ContextItem`: `security_classification.level` is a data-sensitivity axis (PUBLIC/INTERNAL/CONFIDENTIAL/RESTRICTED), `requires_authorization` is a flag, and no tier field exists (`P1-RB-OBS-18`, `P1-RB-OBS-26`) | groups 2, 3, 4, 5 (group 5 via its eviction/tier decisions, `P1-RB-OBS-18`, not via any `ContextItem` dependency) |

---

## 9. P1 Scope and Technique Inventory

### 9.1 Authoritative P1 scope

Three sources state the same list and agree: `architecture.md` §36 (P1), `conventions.md` §25 (P1), and `implementation-plan.md` §9 ("Exact current item list"). Each lists **nine** items. `optimization-catalog.md` assigns every `TECH-NNN` below an Implementation Priority beginning "P1 —" (the exact wording varies per entry).

| §36 item | `TECH-NNN` | Catalog title | Governing component (per catalog) | Catalog stage (`conventions.md` §6.1, per catalog) | Group |
|---|---|---|---|---|---|
| Context deduplication | `TECH-004` | Context Deduplication | `T1.10-CONTEXT-DEDUPLICATOR` (`architecture.md` §11.7; INTF-007) | 11 | 2 |
| Context pruning | `TECH-003` | Context Pruning | `T1.9-CONTEXT-PRUNER` (§11.6; INTF-006), gated by CIG and DGE | 10 | 3 |
| Context compression | `TECH-007` | Context Compression | `T1.8-CONTEXT-COMPRESSOR` (§11.10; INTF-008), gated by CIS and QO-001 | 14 | 4 |
| Soft reset | `TECH-020` | Soft Reset / Context Budgeting | `T1.5-CONTEXT-BUDGETER` (§11.12; INTF-010), gated by CIG and CEC | 15 | 5 |
| Adaptive Top-K | `TECH-005` | Adaptive Top-K Retrieval | `T1.12-ADAPTIVE-RETRIEVAL` (PS §6.12; INTF-005, INTF-027) | 8 | 6 |
| Tool-output filtering | `TECH-011` | Tool Output Filtering | `T3.2-TOOL-OUTPUT-FILTER` (§13.2; INTF §10.3), consulting TE-006 | 12 | 7 |
| Exact prompt caching | `TECH-009` | Prompt Caching | `T1.6-PROMPT-CACHE` (§11.4; INTF-012), gated by SRP | 1–2 conceptually; realized at prompt assembly (stage 17) | 8 |
| Query compression | `TECH-002` | Query Compression | `T2.1-QUERY-COMPRESSOR` (§12.1; INTF-003) | 16 | 9 |
| Output schema/length control | `TECH-017` | Output Schema Enforcement | Output Schema Selector (PS §6.18; INTF-029) | 21 | 10 |
| Output schema/length control | `TECH-018` | Output Length Control | Output Length Controller (PS §6.19), consuming AR-003 | 22 | 11 |

Nine §36 items; ten `TECH-NNN` IDs; ten technique groups. `TECH-017` and `TECH-018` are separate groups because the catalog gives them separate entries, separate stages (21, 22), separate composition fields, and separate observability metrics; no source states a shared implementation unit (`P1-RB-OBS-02`).

### 9.2 Not P1

`TECH-001` Sanitization is P0 (built, Gate P0.3). `TECH-006`, `TECH-008`, `TECH-019` are P3. `TECH-010`, `TECH-012` are P2. The remaining `TECH-NNN` IDs are P2 or P3 per their catalog entries. "Advanced compression" is a separate P3 item (`implementation-plan.md`'s P3 sequencing table, which makes it depend on `TECH-007`); base P1 compression is what group 4 covers.

### 9.3 `DA-NNN` modules

`implementation-plan.md` §9 "folds in" (and §14 ratifies) the 20 P1-equivalent `DA-NNN` modules. HDR-13 confirms the "P1-equivalent" label is **not** a source-defined tier. They are therefore not scheduled by label. §10 gives the per-module analysis.

### 9.4 Maturity of every P1 technique after BUILD

Every technique stays at Optimization Maturity Level 0 (RESEARCH, `conventions.md` §20.3) after its group closes. Level 1 (EXPERIMENTAL) needs "Local benchmark; offline validation", and no benchmark path exists yet (§15). BUILD is not a promotion.

---

## 10. DA-NNN Grouping Rules

### 10.1 Rules

These rules are this runbook's own classification rules (**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**), not source-defined; where a rule restates the plan or an HDR it says so.

| ID | Rule |
|---|---|
| `DA-R1` | **Specialization (`S`)**: counts only where the catalog entry's own `Category` field says it "specializes `TECH-NNN`". A "shares the gate", "grouped with", "downstream of", or "prerequisite for" note is not a specialization. |
| `DA-R2` | **Gate-sharing (`GS`)**: the catalog or `implementation-plan.md` §14 says the module shares or is grouped with a technique's validation gate, but its `Category` does not say it specializes. Related by gate and ordering, not by build. |
| `DA-R3` | **Independent (`I`)**: no parent stated, or the stated parent is not itself in P1. The catalog entry defines its behavior at schema and applicability level (it carries a Maturity Level and State Dependencies). For three of the 13 `I` modules, `DA-009`, `DA-010` and `DA-018`, `agent-optimization.md` §2 additionally supplies a concrete-algorithm section; the other ten have no such section in `agent-optimization.md`. Neither source defines an execution-unit lifecycle for any of them. The P1-equivalent tier of an `I` module is `optimization-catalog.md`'s inference (`SOURCE-GAP-OPTCAT-01`), ratified by `implementation-plan.md` §14 only as `PROPOSED DEFAULT — VALIDATE LOCALLY`. |
| `DA-R4` | **Non-P1 (`X`)**: the catalog/§14 tier is P2, P3 or P4. Not P1 at all. `DA-R4` takes precedence over `DA-R1`: a module whose own tier is P2 or later is `X` even if a parent is P1 (`DA-022`, whose parent `TECH-009` is P1). |
| `DA-R5` | **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** A grouped (`S`) module is **attached** to its parent group as a **deferred extension** (`E-<group>`). It gets **no** `EXE-P1` ID, because deferred future work never does. It may be built only after its parent group's Gate is approved (PROPOSED Gate model) and the parent's own validation evidence exists (`implementation-plan.md` §9.1 B: "only after the generic path passes its own validation matrix"). |
| `DA-R6` | **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** HDR-13 allows a module to be independently atomized only when its own source-defined behavior and lifecycle genuinely warrant an independent execution unit. The catalog defines each `I` module at schema and applicability level, and `agent-optimization.md` §2 adds a concrete algorithm for `DA-009`, `DA-010` and `DA-018` only (`DA-R3`). This runbook judges that none of the 13 warrants an independent unit in this wave. Its grounds are the prerequisites that do not yet exist (§10.3) or, for `DA-023`, `DA-R9`. That judgment is this runbook's own and is not a decision of HDR-13; it is routed to **[HUMAN DECISION REQUIRED]** (`GE-1.g`). It does not decide, and does not close, the DA-deferral question. |
| `DA-R7` | No module becomes an `EXE-P1` unit through this runbook. Doing so requires a human-directed `execution-plan.md` amendment (and, for `S`, `DA-R5`'s preconditions). |
| `DA-R8` | `SOURCE-GAP-OPTCAT-01` stays **narrowed, not closed** (HDR-13). This runbook adds no edit to `optimization-catalog.md` and does not mark the gap resolved. |
| `DA-R9` | Every DA module is FTR-bounded (`optimization-catalog.md` DA preamble; `conventions.md` §23.1): it may only be wired to an integration whose declared Feasibility Tier reaches it, and the framework must not report full-pipeline coverage for a Tier 3–5 integration. No coding-agent integration or FTR realization exists in P0 or in this P1 wave, so no DA module can be exercised against a real integration here. |

### 10.2 Per-module disposition (all 25 examined individually against the live catalog entry)

| DA | Name | What the catalog entry says (relationship) | Class | Parent / attachment | Disposition |
|---|---|---|---|---|---|
| `DA-001` | Code-Aware Context Pruner | `Category`: "specializes TECH-003 for code"; consults CL-001 dependency graph; composes with DA-002 and DA-025 | `S` | `TECH-003` → group 3 (`E-3`) | Deferred extension of group 3 |
| `DA-002` | Symbol-Level Context Selector | No parent stated; prerequisite is a repository symbol index; chain symbol → section → file with DA-001/DA-016; `implementation-plan.md` §14: "Same gate as DA-001" (transitive gate-sharing, not a specialization; treated as `I` — counting it `GS` would give 5/3/12/5) | `I` | — | Deferred; symbol index does not exist |
| `DA-003` | Repository Map Generator and Cache | No parent stated; `EXECUTION_OWNERSHIP` cache write; consults DA-024; supplies substrate to DA-001/002/016/017 | `I` | — | Deferred; repository access and DA-024 do not exist |
| `DA-004` | Git-Diff Optimizer | No parent stated; needs git-diff access; feeds DA-025 | `I` | — | Deferred |
| `DA-005` | Terminal Output Optimizer | `Category` does not say "specializes"; `implementation-plan.md` §14: "Shares Tool-output filtering's (`TECH-011`) gate"; §9.2: `TECH-011` "required before" DA-005/008 | `GS` | Gate-linked to `TECH-011` → group 7 | Deferred; ordering dependent on group 7, not grouped for build |
| `DA-006` | Compiler / Test / Linter Error Extractor | Prerequisite is DA-005's filtered output; downstream of DA-005, upstream of DA-012 | `I` | — | Deferred; depends on a deferred module |
| `DA-007` | Dynamic MCP / Tool Selector | `implementation-plan.md` §14: P4-equivalent ("Dynamic tool loading" is a §36 P4 item); gated by TMG | `X` | — | Not P1 |
| `DA-008` | Tool Schema Optimizer | `Category` does not say "specializes"; §14: "Grouped with Tool-Output Filtering's validation gate"; composition places it downstream of DA-007 (P4-equivalent) | `GS` | Gate-linked to `TECH-011` → group 7 | Deferred; its own composition depends on a P4-equivalent module |
| `DA-009` | Sub-Agent Result Compressor | Implements AL-005 (Sub-Agent Handoff Compression); no pass-the-full-transcript fallback is permitted. The catalog calls AL-005 "a core, non-deferrable requirement" and `implementation-plan.md` §14 says its prohibition "makes this non-deferrable". This runbook's inference: `implementation-plan.md` maps "Sub-agent economics" to P4 and no source maps AL-005 to a tier by ID | `I` | Parent AL-005 is not shown to be P1 | Deferred — **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** and **[HUMAN DECISION REQUIRED]** (`GE-1.g`). HDR-13 does not decide deferral. The runbook's reasoning is that no sub-agent spawn or handoff path exists in P0/P1 for the prohibition to govern. Constraint kept: any future sub-agent handoff path must never replay full history (root rule 8) |
| `DA-010` | Agent Memory Optimizer | Subordinate to Memory Authority (ESM/CVM/WVM); prerequisite `MemoryStore`/`MemoryEntry` and CL-006 | `I` | — | Deferred; execution-truth components unbuilt |
| `DA-011` | Code-Aware Semantic Deduplicator | `Category`: "specializes TECH-004 for code" | `S` | `TECH-004` → group 2 (`E-2`) | Deferred extension of group 2 |
| `DA-012` | Error-Driven Context Retrieval | Prerequisite DA-006's output; consults CEC | `I` | — | Deferred; depends on a deferred module |
| `DA-013` | Developer-Agent Context Budget Manager | `Category`: "specializes TECH-020 for code"; orchestrates DA-001, 002, 004, 005, 016 as its constituent allocators | `S` | `TECH-020` → group 5 (`E-5`) | Deferred extension of group 5; also depends on five deferred modules |
| `DA-014` | Agent Loop Cost / Token Controller | P2-equivalent; specializes `TECH-016` | `X` | — | Not P1 |
| `DA-015` | Code Context Reorderer | P3-equivalent; specializes `TECH-008` | `X` | — | Not P1 |
| `DA-016` | File-Section Lazy Loader | No parent stated; third tier of symbol → section → file chain | `I` | — | Deferred |
| `DA-017` | Repository Search Result Optimizer | `Category`: "specializes TECH-005/006 for code search" | `S` | `TECH-005` → group 6 (`E-6`); `TECH-006` is P3 | Deferred extension of group 6; half its parentage lies outside P1 |
| `DA-018` | Agent Plan Context Optimizer | No parent stated; consults WVM; composes with DA-010 | `I` | — | Deferred; WVM unbuilt |
| `DA-019` | Code Edit Context Optimizer | No parent stated; consumes DA-025's impact analysis | `I` | — | Deferred |
| `DA-020` | Developer-Agent Output Controller | `Category`: "specializes TECH-017/018 for code"; `agent-optimization.md` adds that it extends AR-003 | `S` | `TECH-017`/`018` → groups 10, 11 (`E-10`/`E-11`) | Deferred extension of groups 10 and 11 |
| `DA-021` | Agent Task Completion / Early-Exit Controller | P2-equivalent; specializes `TECH-016` | `X` | — | Not P1 |
| `DA-022` | Developer-Agent Cache Layer | P2-equivalent; specializes `TECH-009/010/012`; depends on DA-023/024; umbrella over DA-003 | `X` | — | Not P1 |
| `DA-023` | Context Provenance Tracker | No parent stated; "prerequisite for CL-004"; the catalog Composition field also says it underlies every other DA/TECH module's `ReversibilityRecord`; none of the ten P1 `TECH` entries' Prerequisites fields names it | `I` | — | Deferred. `implementation-plan.md` §9.3 ("sequenced early within P1") and §14 ("sequence early within P1") say so; that instruction is surfaced, not followed, because no P1 technique's Prerequisites names it and `DA-R9` applies (see `P1-RB-OBS-05`). Declining an `implementation-plan.md` sequencing instruction is a **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** and **[HUMAN DECISION REQUIRED]** (`GE-1.g`); HDR-13 is not its basis |
| `DA-024` | Context Invalidation Engine | No parent stated; "prerequisite for every coding-agent cache's correctness"; none of the ten P1 `TECH` entries' Prerequisites fields names it | `I` | — | Deferred. Group 8 handles generic content only; a coding-agent-content cache would need it first. The §9.3/§14 "sequence(d) early within P1" instruction is surfaced, not followed, on the same ground and with the same label: **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** and **[HUMAN DECISION REQUIRED]** (`GE-1.g`); HDR-13 is not its basis |
| `DA-025` | Patch / Change Impact Analyzer | No parent stated; needs CL-001 and DA-004's diff; feeds DA-019 | `I` | — | Deferred |

**Totals:** `S` 5 (`DA-001`, `011`, `013`, `017`, `020`) + `GS` 2 (`DA-005`, `008`) + `I` 13 (`DA-002`, `003`, `004`, `006`, `009`, `010`, `012`, `016`, `018`, `019`, `023`, `024`, `025`) + `X` 5 (`DA-007`, `014`, `015`, `021`, `022`) = 25. `EXE-P1` units created for `DA` modules: **0**.

### 10.3 Why this runbook proposes zero independent DA units (a proposal, not a source finding)

Every `I` module except `DA-023` (whose only prerequisite is a provenance schema; its deferral is a runbook-local proposal resting on `DA-R9` and on no P1 technique naming it, not on HDR-13) needs at least one thing that does not exist in P0 and that no HDR decision authorizes building in this wave: a repository/symbol index, git or terminal capture, the CL-001 dependency graph, a memory or workflow-version store, or a coding-agent integration with a declared Feasibility Tier. Scheduling them would require inventing those prerequisites or building them under another name. The deferral is recorded as `DEF-04` to `DEF-07` (§20.3).

**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL] and [HUMAN DECISION REQUIRED] (routed to `GE-1.g`).** SOURCE-CONFIRMED: the catalog preamble and `conventions.md` §23 call all 25 DA modules "mandatory first-class requirements", and `implementation-plan.md` §14 calls `DA-009` non-deferrable. HDR-13 speaks to *grouping* genuine specializations under their parent TECH/AR/AL item and to not atomizing every module automatically; it does not authorize deferring them, and HDR-13 is not part of the basis for the deferral. RUNBOOK-LOCAL: the deferral of all 25 modules from this wave, and of the five `S` modules as whole deferred extensions, is this runbook's own reconciliation of the catalog, `conventions.md`, `implementation-plan.md` and the unbuilt prerequisites. It is not a decision of HDR-13 or of any other human decision on record. A human decides whether it stands.

---

## 11. P1 Dependency Graph

### 11.1 Graph

```text
P0  (six Capability Gates approved: Cap 1 ledger, Cap 2 harness, Cap 3 sanitizer,
     Cap 4 context policy, Cap 5 prompt assembler, Cap 6 output controls)
 |
 +-- G1  Foundation: ContextItem family
 |     +--> G2  TECH-004 Dedup        (also Cap 4)
 |     +--> G3  TECH-003 Pruning
 |     |      G2 + G3 --> G4  TECH-007 Compression
 |     |                    G4 --> G5  TECH-020 Soft Reset   (also Cap 4; sequenced after G4; Sub-phase C needs the G2–G4 code, §11.2)
 |     +--- (conditional) G6  TECH-005 Adaptive Top-K        (Cap 4; needs G1 only if its A says so)
 |
 +-- G7  TECH-011 Tool-Output Filtering   (Cap 6)
 +-- G8  TECH-009 Exact Prompt Caching    (Caps 1, 5)
 +-- G9  TECH-002 Query Compression       (Cap 5)
 +-- G10 TECH-017 Output Schema Control   (Cap 6)  -->  G11 TECH-018 Output Length Control
```

The edges G10→G11 and Cap 5→G8 are this runbook's reading (§11.2); `implementation-plan.md` §9.2 names Cap 1 for `TECH-009` and lists `TECH-017`/`018` as one independent row.

### 11.2 Edges and their sources

| Edge | Strength | Source |
|---|---|---|
| P0 Cap 4 → G2, G5, G6 | Hard | `implementation-plan.md` §9.2 ("Context policy (P0)") |
| P0 Cap 5 → G9 | Hard | §9.2 ("Prompt assembler (P0)") |
| P0 Cap 6 → G7, G10, G11 | Hard | §9.2 ("Output controls (P0)") |
| P0 Cap 1 → G8 | Hard | §9.2 ("Token accounting (P0), tenant-scoped key infrastructure") |
| P0 Cap 5 → G8 | Hard (this runbook, from the catalog) | Catalog `TECH-009` Composition: realized at cache-aware prompt assembly; the cacheable prefix is `AssembledPrompt`'s cacheable-prefix region (stability-routed) |
| G1 → G2, G3, G4 | Hard | `ContextItem` is the input type of INTF-006 `prune`, INTF-007 `deduplicate` and INTF-008 `compress` (`interfaces.md` §5.3–§5.5); P1-R9 forbids consumers creating it |
| G1 → G5 | **None direct** | INTF-010 (`interfaces.md` §5.7) is defined over `ContextSection` and carries no `ContextItem`, so group 5's Sub-phase B has no dependency on group 1. Its Sub-phase C chain composes the group 2–4 techniques, which do consume `ContextItem`, so group 1 is reached there only transitively through groups 2–4 |
| G1 → G6 | Conditional | Only if G6's Sub-phase A includes `ContextRetrievalResult.items` in its contract |
| G2, G3 → G4 | Hard | Catalog `TECH-007` Prerequisites: "Context pruned and deduplicated"; `implementation-plan.md` §9.2 |
| G2, G3, G4 → G5 | **Sequencing only for Sub-phases A–B; a C-level dependency for Sub-phase C**, which needs the group 2–4 code and the shared chain harness | Catalog `TECH-020`: composes with 003/004/007 as constituent mechanisms. `implementation-plan.md` §9.2 calls `TECH-020` an "Independent P1 item". The two differ (`P1-RB-OBS-03`); placing G5 after G4 satisfies both, and asserts no hard dependency the plan denies |
| G10 → G11 | Ordering, and a dependency for G11's Sub-phase C, which composes with group 10's code — this runbook's reading of the catalog composition note; `implementation-plan.md` §9.2 lists `TECH-017`/`018` as one independent row | Catalog `TECH-018` Composition: stage 22 "directly after output-schema enforcement … shape-then-size" |
| G3 ↔ G2 | None | `implementation-plan.md` §9.2: dedup is "Independent of pruning"; the catalog's default stage order (prune before dedup) is a runtime ordering, not a build dependency |

**Gate preconditions versus edges.** Some group headers list a `GROUP-GATE` approval as a precondition (group 4 needs Gates P1.2 and P1.3; group 5 needs Gate P1.4; group 11 needs Gate P1.10). That is the ordering convention of the PROPOSED Gate model, and it is stricter than a sequencing-only edge. **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** If `GE-1.b` does not adopt Group Gates, one possible reading is that "`GROUP-GATE P1.g` approved" becomes "`Approve EXE-P1.g.H` given"; the actual outcome is a `GE-1.b` decision.

### 11.3 Items the sources name that this runbook's proposed structure does not build or require

| Named component | Named by | Disposition here | Basis |
|---|---|---|---|
| CIG, CVM, CEC (INTF-055/051/056) | `TECH-003`, `TECH-020` governing components | Not prerequisites. Realized only as contract-conformant **test doubles** for composition evidence (CE-3, §17) | HDR-12 requires "stronger composition evidence"; the test-double design is the runbook's reading (`GE-1.q`) |
| SRP (INTF-060) | `TECH-009` governing component | Not a prerequisite. Freshness/`policy_version` evidence is an explicit parameter; absence ⇒ no cache serve. A CE-3 SRP double is used only if `AHD-G8-5` classifies group 8 as `S` | HDR-7 covers explicit authorization/security evidence for `TECH-009`/`TECH-011`; extending the pattern to freshness (SRP) evidence is **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**, scope to be confirmed at `AHD-G8-1` |
| CIS (INTF-067) | `TECH-007`, and every module admitting external content (`conventions.md` §2.2) | Not a prerequisite. Content lacking screening evidence is not processed (`P1-RB-OBS-06`) | Root rule 2; SEC-016 |
| DGE (INTF-064) | Most context techniques | Not a prerequisite. `ContextItem.security_classification` is consumed as given; unknown ⇒ sensitive (`conventions.md` §2.2, SEC-012) | SEC-012 |
| TMG (INTF-065) | `DA-007/008` consult it; `conventions.md` §2.2 has `tool_execution/` consult it before admitting a tool result | Not a prerequisite for group 7. Authorization evidence is explicit (HDR-7 applies to `TECH-009`/`TECH-011`; relating it to TMG gating is the runbook's reading) | HDR-7 for the authorization-evidence rule only; the TMG relationship is **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** (§16.3) |
| `SecurityContext`, `AuthorizationContext` | `interfaces.md` §5.2, §6.2, §10.2, §10.3, §16, §20.2 | Not defined here (`SOURCE-GAP-EXECPLAN-43` open). See `P1-RB-OBS-21` | HDR-7 |
| T1.2 Intent Classifier, T1.3 Entity Extraction | `TECH-002/003` (intent, entity); `TECH-017/018` (intent) | Not built. Pre-resolved inputs only | HDR-5, HDR-6 |
| `TaskContext`, `ToolBudget`, `ToolCachePolicy`, `ToolResultFilterPolicy` | Tool-related items | Not defined. Not prerequisites unless a current item's own authoritative prerequisite requires them (HDR-8): none of the ten entries' Prerequisites fields names them. Meeting `TECH-011`'s "required fields … per task type" with an explicit parameter is a **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** | HDR-8, for "not defined / not a prerequisite" only |
| CL-001 dependency graph, CL-004 reversibility module, DA-023 | `TECH-003`, DA modules | Not prerequisites; the `ReversibilityRecord` **type** is produced, recovery is not claimed (`P1-RB-OBS-05`) | `interfaces.md` §4 defines the type; that these components are not built or required here is **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** (HDR-12 concerns the evidence level for `TECH-003`/`TECH-020` and the composition root only) |
| AR-003 Output Budget Forecasting | `TECH-018` Prerequisites (an authoritative catalog prerequisite) | Not built. HDR-9 does not mention AR-003. Treating it as non-operative in this wave is a **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** and **[HUMAN DECISION REQUIRED]** (`GE-1.k`) | HDR-9 declines field-level budgets and intent-keyed selection only (`SOURCE-GAP-EXECPLAN-37`/`-38`) |
| OI-002 overhead-budget cap | `implementation-plan.md`'s `EC-077` row | Not enforceable (P4, unbuilt); each technique logs its own overhead measures (`P1-RB-OBS-14`) | — |
| Production composition root | HDR-4, HDR-12 | Not built by any unit here. The plan records `SOURCE-GAP-EXECPLAN-40` as a P1 architecture prerequisite (HDR-4), preserved, not resolved (HDR-12); building it only if an approved P1 unit explicitly owns it is HDR-12's rule, and whether any unit should is **[HUMAN DECISION REQUIRED]** (`GE-1.p`) | `SOURCE-GAP-EXECPLAN-40` |

**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** Unless a row's basis is an HDR's own text, each "not a prerequisite" disposition in this table is the runbook's proposal, routed to `GE-1.q`, except where the row names its own route: the AR-003 row routes to `GE-1.k` and the production-composition-root row to `GE-1.p`. The bases cited for CIS and DGE (root rule 2, SEC-012, SEC-016) support not processing unscreened or unclassified content; they do not say that CIS or DGE need not exist.

---

## 12. P1 Governance / Agent Model

### 12.1 Roles (the model P1 would run under)

| Role | Artifact | Exists today? | Responsibility in P1 | Hard limits |
|---|---|---|---|---|
| **P1 execution orchestrator** | None. A new governance artifact, named in this runbook only as "P1 orchestrator" | **No** (`GE-2`) | Validate commands (§4.4); reconstruct state (§23); pre-flight; route the three evidence agents; implement the one authorized unit; run the 11-line AI Verification; commit; stop | Never approves; never chains; never crosses a group; never creates a unit; cannot be assumed to be the P0 orchestrator |
| **Architect** | `eaioc-code-architect` | Yes | Pre-implementation assessment ("is this the correct design?"): package placement, dependency direction, contract drift, provider neutrality, tenant isolation, fail-open/closed, whether a documentation correction or ADR is needed first. **Runs before code is written** (P1-R6) | Read-only; produces an assessment, never code; cannot authorize |
| **Reviewer** | `eaioc-code-reviewer` | Yes | Post-implementation review of the actual diff: correctness, contracts, security, tests, standards | Read-only; evidence only |
| **Verifier** | `eaioc-code-verifier` | Yes | Requirements-to-implementation traceability; **always** at a Group Gate (PROPOSED) | Read-only; independent of Architect/Reviewer conclusions |
| **`eaioc-execution-governance`** (skill) | `.claude/skills/eaioc-execution-governance/SKILL.md` v1.2.0 | Yes, **P0-scoped** | State reconstruction, eligibility, blockers, HDR requests, remediation planning, post-change revalidation | Scope §2 excludes P1–P5; must be amended or superseded before it can drive P1 (`GE-3`) |
| **`eaioc-agent-orchestration`** (skill + `governance-matrix.yaml`) | `.claude/skills/eaioc-agent-orchestration/` | Yes, **partly phase-independent** | Decides when the three agents run, STEP vs CAPABILITY level, status consolidation, GOVERNANCE RECORD, `Governance-*` commit trailers | Resolves units only from `execution-plan.md`, which defines none for P1 (`GE-4`) |
| **`eaioc-governance`** (skill) | `.claude/skills/eaioc-governance/SKILL.md` | Yes | Shared rules: source tiers, documented precedence only, no fabrication, evidence labels, self-check | Its plan version references are stale (`GE-4`) |
| **Main session** | Claude Code | Yes | Performs the explicitly authorized unit | Acts only on an explicit canonical command |
| **Human operator** | — | Yes | Issues every `Execute` and `Approve`; answers every `AHD`/HDR | The only authority |

`eaioc-guide` and `eaioc-dashboard` are Q&A/report assets. They are not used inside a unit.

### 12.2 Routing this runbook adds to `governance-matrix.yaml` (proposals; the matrix itself is not restated or modified)

| Situation | Routing |
|---|---|
| Sub-phase A of any group | Architect (mandatory): the A note's package placement, contract citations, composition class, and pre-resolved-input representation |
| Sub-phase B (code) | Architect pre-flight **before** code (P1-R6); Reviewer after |
| Any unit that raises an `AHD` | Architect output is included in the human decision request |
| S-class and S-candidate groups, Sub-phase C | Reviewer is asked specifically whether C's evidence meets the claimed `CE` level (§17); a mismatch is a finding, not a pass |
| Group Gate (PROPOSED) | Verifier (mandatory); Architect for conformance |

### 12.3 What P1 inherits unchanged from P0

Evidence-not-authority for every specialist verdict; one commit per changing unit; a commit never holds `CLAUDE.md`, `.vscode/` or status documents; `BLOCKED` ⇒ no commit and no approval request; the agent-definition-registers-at-session-start limitation; and the rule that a delegated subagent cannot spawn the governance agents, so a relayed instruction there is not an approval.

### 12.4 The governance prerequisite, stated exactly

P1 execution cannot mechanically begin until **all** of the following exist (§20 for detail): `GE-1` (plan atomization and model decisions), `GE-2` (a P1-capable orchestrator), `GE-3` (P1 scope in the execution-governance skill), `GE-4` (P1 unit resolution in the orchestration skill; refreshed `eaioc-governance` references), `GE-5` (state/position artifacts). This runbook performs none of them and modifies none of the existing artifacts.

---

## 13. P1 Execution Ordering

### 13.1 Order (PROPOSED; one deterministic sequence)

| Order | Group | Technique | Units | Gate (PROPOSED) | Depends on (hard) |
|---|---|---|---|---|---|
| 1 | `EXE-P1.1` | Context-Engine Typed Foundation | A, B | none (`Approve EXE-P1.1.B`) | P0 |
| 2 | `EXE-P1.2` | `TECH-004` Context Deduplication | A–H | `GROUP-GATE P1.2` | group 1; P0 Cap 4 |
| 3 | `EXE-P1.3` | `TECH-003` Context Pruning | A–H | `GROUP-GATE P1.3` | group 1 |
| 4 | `EXE-P1.4` | `TECH-007` Context Compression | A–H | `GROUP-GATE P1.4` | groups 1, 2, 3 |
| 5 | `EXE-P1.5` | `TECH-020` Soft Reset / Context Budgeting | A–H | `GROUP-GATE P1.5` | P0 Cap 4 (`implementation-plan.md` §9.2); no direct group-1 dependency (sequenced after group 4; C reaches group 1 through groups 2–4) |
| 6 | `EXE-P1.6` | `TECH-005` Adaptive Top-K | A–H | `GROUP-GATE P1.6` | P0 Cap 4 |
| 7 | `EXE-P1.7` | `TECH-011` Tool-Output Filtering | A–H | `GROUP-GATE P1.7` | P0 Cap 6 |
| 8 | `EXE-P1.8` | `TECH-009` Exact Prompt Caching | A–H | `GROUP-GATE P1.8` | P0 Cap 1 (`implementation-plan.md` §9.2); P0 Cap 5 (the runbook's reading of the catalog) |
| 9 | `EXE-P1.9` | `TECH-002` Query Compression | A–H | `GROUP-GATE P1.9` | P0 Cap 5 |
| 10 | `EXE-P1.10` | `TECH-017` Output Schema Control | A–H | `GROUP-GATE P1.10` | P0 Cap 6 |
| 11 | `EXE-P1.11` | `TECH-018` Output Length Control | A–H | `GROUP-GATE P1.11` | P0 Cap 6 (`implementation-plan.md` §9.2); group 10 (the runbook's reading of the catalog composition note) |

### 13.2 Why this order, and what is not mandated

The dependency edges in §11.2 are the only hard constraints. Within them, the sequence follows, by analogy (**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**), the policy that `architecture.md` §24 states as "lowest-risk and lowest-cost transformations first" and `optimization-catalog.md` `TECH-007` Composition as "lowest-risk/lowest-cost first", both as a runtime stage-ordering policy: exact-hash deduplication (low risk) before pruning (live-state, S-class) before compression and budgeting (the heaviest context techniques, built on both). The independent techniques (6–9) follow the context cluster; the output pair closes the sequence in its catalog order. `implementation-plan.md` §7 calls its inter-tier sequencing "a **default sequencing preference**, not a hard law" (a statement about tier ordering, not about intra-P1 order); by analogy, nothing here forbids a human from directing a different order (runbook-local reading; `GE-1.a`) **if** it respects §11.2. Strict sequential execution holds regardless (P1-R3).

### 13.3 Command shape per group

The `Review`/`Approve GROUP-GATE` steps below are **PROPOSED and NON-OPERATIVE** until `GE-1.b` adopts the Gate model; no current operative P1 Gate command exists.

For groups 2–11, with `g` the group number:

```text
Execute EXE-P1.g.A → Approve EXE-P1.g.A → Execute EXE-P1.g.B → Approve EXE-P1.g.B
→ Execute EXE-P1.g.C → Approve EXE-P1.g.C → Execute EXE-P1.g.D → Approve EXE-P1.g.D
→ Execute EXE-P1.g.E → Approve EXE-P1.g.E → Execute EXE-P1.g.F → Approve EXE-P1.g.F
→ Execute EXE-P1.g.G → Approve EXE-P1.g.G → Execute EXE-P1.g.H → Approve EXE-P1.g.H
→ Review GROUP-GATE P1.g [PROPOSED, NON-OPERATIVE] → (AI GROUP GATE VERIFICATION: PASS) → Approve GROUP-GATE P1.g [PROPOSED, NON-OPERATIVE]
```

Group 1 is `Execute`/`Approve` for `A` and `B` only. A unit that closes `NOT APPLICABLE` still receives its `Execute` and, in strict mode, its `Approve` (no commit). Every command is typed explicitly; none is implied by another.

---

## 14. P1 Execution Unit Reference

### 14.0 Common definitions (stated once; every unit inherits them)

#### 14.0.1 Where each required unit field lives

| Required field | Where it is stated |
|---|---|
| Objective; source refs; requirements; components; dependencies; preconditions; contract/interface impact; data/API/event/config impact; security impact; observability impact; ADR dependency; downstream impact; blockers; source gaps | The group header table (§14.1–§14.11) |
| Scope; expected files/modules; tests; negative/failure tests; benchmark/quality evidence; edge cases; acceptance criteria / definition of done; evidence requirements | The unit's row in the group's sub-phase table |
| Rollback | §14.0.2 (universal) |
| Human approval boundary | §14.0.2 (universal) plus the group's Gate line (PROPOSED Gate model) |

This is the same compaction `execution-plan.md` §18.2 uses: a field that does not vary by sub-phase is stated once per group instead of eight times.

#### 14.0.2 Universal values

| Field | Value for every unit |
|---|---|
| Rollback | `git revert <the unit's single commit>`. Every unit's commit is independently revertible without affecting any other unit's commit. Revert in reverse dependency order (§11.2). A `NOT APPLICABLE` or verification-only unit has nothing to revert. History is never rewritten, reset or force-pushed |
| Human approval boundary | Strict per-unit: `Approve EXE-P1.g.X` after a non-blocked AI Verification (§7). Group boundary: `Approve GROUP-GATE P1.g` (technique groups; PROPOSED, NON-OPERATIVE) or `Approve EXE-P1.1.B` (foundation) |
| Default data/API/event/config impact | None beyond the unit's own Java types under `control_plane/`. No persistent store, no event bus, no network endpoint, no configuration file, no environment variable, no dependency added to `pom.xml` unless the row names it and the Architect pre-flight confirmed it |
| Common preconditions (`PC`) | `PC-1` this runbook human-approved; `PC-2` `GE-1` to `GE-5` satisfied (§20.1); `PC-3` the predecessor unit (and, under the PROPOSED Gate model, Gate) is in the state §13 requires, **verified in the repository**, not assumed; `PC-4` `mvn clean test` green on HEAD (P1-R16); `PC-5` working tree clean except the pre-existing `.vscode/settings.json` change; `PC-6` HEAD synchronized with origin/main or the divergence understood |
| Common source gaps | `SOURCE-GAP-EXECPLAN-01`, `-29`, `-30`, `-31`, `-35` and `-40`, and `SOURCE-GAP-IRG-02`, apply to every technique group (groups 2–11) — to its Sub-phase D, fallback behavior and composition claims (§18.1). `-35` and `IRG-02` are P0-scoped in their sources and are applied to P1 by analogy (**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**). `SOURCE-GAP-EXECPLAN-02` (package leaf) and `-32` (no policy store) are P0-era gaps applied to the P1 groups named in §18.1 by analogy (**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**). A unit's gap check covers its header Source-gaps row **and** this row |
| Common blockers | An unmet `PC`; an unresolved `AHD`/HDR gating the unit; an open blocking gap, or — under the conservative interpretation **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**, pending `GE-1.o` — an open gap in the unit's header Source-gaps row or the common row above that the plan has not classified as non-blocking (`SOURCE-GAP-EXECPLAN-40` to `-43`; the gaps registered outside the plan are undecided until `GE-1.o`(iii), with no default stated); a missing prerequisite type in `core/` (P1-R9) |

#### 14.0.3 What each sub-phase means in P1

| Sub-phase | Meaning | Differs from P0 in |
|---|---|---|
| **A — Contract & Design** | A design note beside the future package path under `control_plane/<area>/` (not under `src/`). If it raises an `AHD` the plan has not classified as non-blocking, A ends `BLOCKED` (§8.2). Cites the catalog entry and every `interfaces.md` contract it consumes; verifies each cited ID against the live corpus; states the composition class (§17) with reasoning; lists the pre-resolved inputs and their minimal local representation; lists every gate the technique's catalog entry names and how absence is handled; confirms package placement against `conventions.md` §2.1; lists `AHD`s with evidence and options. Writes **no** `src` code | P0's A cited a contract. P1's A must also classify composition evidence and surface `AHD`s |
| **B — Minimal Implementation** | The smallest deterministic, provider-neutral, non-model-based realization that is grounded in a source-defined rule. A rule no source defines is not invented: B either follows the approved A decision or follows the P0 `D0` precedent (HD-CG-P0.3-16: contract-complete, behavior-minimal, gap recorded) | P1 techniques have no defined transform rules for several steps; `D0` is expected for some |
| **C — Integration** | Evidence at the composition level the group's class requires (§17). No production composition root is built (`SOURCE-GAP-EXECPLAN-40`) | P0's C was always a typed-stub consumer. P1's C is `CE-1` or stronger per class |
| **D — Observability** | Exactly one structured log line per call through the interim sink; catalog metric names as **log fields only**; no content ever logged; no metric emission, no durability claim | Same interim-sink model as P0 (`SOURCE-GAP-EXECPLAN-01`, `-29`, `-30`, `-35`) |
| **E — Security/Governance** | Tests for the group's security rules (§16): classified-content immutability, tenant isolation, fail-closed on missing/invalid evidence, no authorization-as-optimization | — |
| **F — Quality Validation** | **Applicable** (P0's F was `NOT APPLICABLE` because P0 capabilities are substrate). P1 techniques are exactly what `quality-gates.md` §3.1 and §13 gate: deterministic fixture-based checks of the applicable `QG-NNN` dimensions and `QO-001` invariants over the technique's output. `QG-007` (Safety) is always mandatory (`quality-gates.md` §26.1 and §6.3 Algorithm A), so it is among the applicable dimensions of every F; the per-group lists name the other candidates. Evidence is labelled **contract-level**; live local-benchmark evidence is **NOT DEMONSTRATED** (§15) | F is real work in P1 |
| **G — Scenario Validation** | Re-verify the cited `SCN-*` and `EC-*` IDs against the live `scenario-matrix.md`/`edge-cases.md`; implement as tests only what the unit's real surface can express; record the rest honestly as not expressible or `NO DEDICATED SCENARIO` | — |
| **H — Failure/Recovery** | Fail-open fallback to the original input for optimization failures; fail-closed non-admission for missing/invalid evidence; no silent success; no dropped security-classified content. May close verification-only if B/C/E tests already cover it (P1-R12) | — |

**Reading rule for every A row below.** An A row's definition of done that says "`AHD`s stated" is met only once the decision is recorded: an A that states an `AHD` the plan has not classified as non-blocking ends `BLOCKED` (§8.2), so, under the interpretation of §8.2 and §3.4, such an A ends `BLOCKED` on its first run and passes only on a re-issued `Execute` after the decision. By this runbook's own `AHD` lists, every group's A raises at least one. Whether that cost is acceptable, or an alternate treatment is wanted, is a human decision for `GE-1` (`1.i`); none is adopted here.

#### 14.0.4 The technique contract every B must satisfy (`TC-n`)

| ID | Requirement |
|---|---|
| `TC-1` | Takes `tenant_id` and `request_id` as explicit plain `String` parameters (the `PolicyBudgetEnforcer`/`OutputController` precedent). The P0 precedent classes only `Objects.requireNonNull` the tenant, so they throw `NullPointerException`, check nothing for blank, and do not use `MissingTenantIdException`. Rejecting a null or blank `tenant_id` with the **existing** `core.schemas.MissingTenantIdException` (whose Javadoc scopes it to `ControlPlaneRequest` construction) is this runbook's proposal (**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**); no new tenant-exception class is created |
| `TC-2` | Processes the items of exactly one tenant per call and retains **no state** between calls (the one exception is group 8's tenant-partitioned in-memory cache, `S-2`). `ContextItem` carries no `tenant_id` (`P1-RB-OBS-11`), so isolation is enforced at the API boundary and by statelessness, and is tested that way |
| `TC-3` | Optimization failure ⇒ an explicit fallback outcome carrying the original input; the request is never rejected because an optimization stage failed (root rule 2). The outcome type is designed at A |
| `TC-4` | Missing, invalid, ambiguous, or tenant-mismatched required **evidence** ⇒ an explicit `NOT_PROCESSED`-class outcome (never a silent success, never an assumed pass). The technique does not process that content; the composition layer or caller owns any rejection decision. For CIS-screening evidence this is a **proposed** default pending `AHD-X-1`. For authorization evidence (HDR-7) the exact outcome semantics — a denial that releases no guarded content, as distinct from an optimization fallback — is a human-decision requirement carried by `AHD-G7-1` and `AHD-G8-1` and listed at `GE-1.l` |
| `TC-5` | Security-classified content is never pruned, compressed away or deduplicated out by the technique (root rule 6), regardless of score or budget. Holding it also unmodified and unreordered is a conservative reading (**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**). Output truncation is the one loss case the corpus discusses: HDR-2 says only that `SecurityClassification` creates no blanket exemption from output-token limits and that the future `TECH-017`/`TECH-018` design must define how classification affects safe truncation. That any truncation be marked and logged is the `EC-050` / P0 `OutputControllerSecurityTest` standard that group 11 cites; the question is open (group 11, `AHD-G11-2`, `GE-1.n`). "Security-classified" means root rule 6's SEC-protected instructions, PII policies and auth rules; `ContextItem.security_classification.level` is a data-sensitivity axis and no source maps it to that predicate (`P1-RB-OBS-26`, `AHD-X-2`). Until the mapping is recorded, no unit may assume one |
| `TC-6` | No provider, model, framework, MCP library, embedding model, or network call. Deterministic and rule-based only (`P1-RB-OBS-07`) |
| `TC-7` | No fabricated measurement. Counts come from fields or from an independently-instantiated token counter (as `OutputController` did; the Sanitizer's `TokenCounter` is scoped to T1.1 — `TokenCounterIdentity`'s Javadoc says "for T1.1 only" and `interfaces.md` §44.4 says "used by T1.1 only"). Quality-estimate fields that no component can measure are **not** populated with zeros or sentinels (`P1-RB-OBS-19`, HQ-2 precedent) |
| `TC-8` | Work per call is bounded by request-supplied parameters (budget, K, input size), with no unbounded loop or recursion over input. No hard-coded numeric threshold is introduced as a decision; any default is `PROPOSED DEFAULT — VALIDATE LOCALLY` and parameterized (`P1-RB-OBS-14`) |
| `TC-9` | Inputs are not mutated; outputs are immutable value types |
| `TC-10` | A pre-resolved input (intent, entity, complexity, evidence) is an explicit parameter, never inferred or defaulted to a permissive value. Absent or ambiguous ⇒ the conservative behavior stated in the group header |
| `TC-11` | One concrete class per technique, with Javadoc disclosing which `INTF-NNN` operation it realizes and what is partial. No `core/interfaces` declaration is created by a technique unit (P0 precedent: `PolicyBudgetEnforcer` is explicitly not a full `PolicyEnforcer`) |
| `TC-12` | `interfaces.md` §22.3 says that when any optimization stage modifies or removes content it MUST emit a `ReversibilityRecord`. **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** This runbook pre-lists that obligation only for groups 2 to 5 (`AHD-G2-2`, `AHD-G3-4`, `AHD-G4-2`, `AHD-G5-4`); groups 7, 9, 10 and 11 also modify, filter, project, compress or truncate content, are not pre-listed, and must raise the §22.3 question at their Sub-phase A (`P1-RB-OBS-05`); group 6 returns a count and never items (§14.6), so it is not in this list. No source of recovery exists, so no unit may claim content is recoverable |

---

### 14.1 Group 1 — `EXE-P1.1` Context-Engine Typed Foundation

| Field | Value |
|---|---|
| **Class** | Prerequisite / foundation. Reduced lifecycle: `A`, `B` only. `C`–`H` are **not defined** (not N/A units): the group is pure value types, so it has no integration surface, no behavior to observe, no security rule beyond B's null-rejection test, and no quality dimension |
| **Objective** | Realize the shared immutable value types of the `ContextItem` closure, plus `ReversibilityRecord`, `ContentRange` and `CompressionInvariant` (used by groups 3–4, and by group 2 only if `AHD-G2-2` so decides), under `core/schemas`, so groups 2–4 (and 6 if its A so decides) never create core types themselves (P1-R9; precedent `execution-plan.md` §18.13 and `control_plane/core/CoreFoundation.md`) |
| **Sources** | `interfaces.md` §5.1 (`ContextItem`), §2 (`ContextSource`), §4 and §22.3 (`ReversibilityRecord`, `ContentRange`), §5.5 (`CompressionInvariant`, its `invariant_type` enum); `conventions.md` §2.1, §2.2; existing `core.schemas.SecurityClassification`; `control_plane/core/CoreFoundation.md` D1 |
| **Requirements covered** | None owned individually. Enabling only. Carries `security_classification` and `requires_authorization` verbatim (SEC-012 relevance) |
| **Components** | None (value types) |
| **Interfaces / contract impact** | Type shapes only; no `INTF` operation. Technique request/result types (`PruningRequest`, `DeduplicationResult`, …) are **not** owned here: each is used by one technique and some reference the undefined `Entity` |
| **Dependencies** | All six P0 Gates; `core.schemas.SecurityClassification` |
| **Preconditions** | `PC-1`–`PC-6` |
| **Package / files** | `control_plane/src/main/java/com/eaioc/controlplane/core/schemas/` (types); design note `control_plane/core/ContextEngineFoundation.md`; tests under `src/test/.../core/schemas/` |
| **Data / API / event / config impact** | New immutable types only |
| **Security impact** | `security_classification` and `requires_authorization` are required non-null: a missing value rejects construction and is never defaulted to a permissive value. `Entity`, `SecurityContext`, `AuthorizationContext` are not defined here |
| **Observability impact** | None |
| **Composition class** (runbook-local label) | Not applicable |
| **Pre-resolved inputs** | None |
| **Anticipated human decisions** | `AHD-X-2` (§8.4): the mapping of root rule 6's "security-classified" onto `ContextItem` fields — raised here because group 1 owns the type; it holds up the B of groups 2–5 (group 5 via its eviction/tier decisions, `P1-RB-OBS-18`, not via any `ContextItem` dependency). Otherwise none; if A finds any undefined member in the closure it raises one (a stop, not a guess) |
| **Source gaps** | `CORE-GAP-01` context only (`RetrievalContext` stays undefined; a `ContextItem[]` is not a `RetrievalContext`); `P1-RB-OBS-18`, `-26` (basis of `AHD-X-2`); none closed here |
| **ADR dependency** | None |
| **Blockers** | Unmet `PC`; `AHD-X-2` (A ends `BLOCKED` until it is decided, §8.2), which holds up the B of groups 2–5 (§8.4) |
| **Downstream impact** | Groups 2–4 `B` are blocked until `Approve EXE-P1.1.B`; group 5 reaches it only through groups 2–4 |
| **Gate / boundary** | No Group Gate. Boundary = `Approve EXE-P1.1.B` |

| Unit | Deliverable and scope | Files / modules | Tests (incl. negative/failure) | Quality / benchmark evidence | Edge cases / scenarios | Definition of done and evidence |
|---|---|---|---|---|---|---|
| **A — Contract & Design** | Verify the full closure of `ContextItem`, `ReversibilityRecord`, `ContentRange` and `CompressionInvariant` against the live `interfaces.md`: every member type either defined or reported as undefined. State the Java realization (immutable records; the `CoreFoundation.md` D1 rule — realize every fully defined type and field, defer the rest with a disclosure). State the field-validation rules taken **only** from the schema (required vs nullable; `token_count` integer). Confirm that no technique request/result type is owned here. State the question `AHD-X-2` (how root rule 6's "security-classified" maps onto `ContextItem` fields) with its evidence and options; unless the human has recorded the decision, A ends `BLOCKED` (§8.2) | `control_plane/core/ContextEngineFoundation.md` | Schema-conformance review | None | None | Closure table complete; no invented member; deferrals disclosed; `AHD-X-2` stated with options (A ends `BLOCKED` until it is decided, §8.2). Evidence: design note + Architect assessment |
| **B — Minimal Implementation** | The `ContextItem` closure's records, `ReversibilityRecord`, `ContentRange`, `CompressionInvariant` and its `invariant_type` enum, in `core/schemas`. Defensive copying for list members. No behavior beyond construction-time validation derived from the schema | `core/schemas/` types; `src/test/.../core/schemas/` tests | Construction with every field; nullability matrix vs `interfaces.md` §5.1 field by field; immutability of list members; **failure path:** construction with a missing required `security_classification` or `requires_authorization` is rejected (never defaulted) | None | None | All types compile; tests green; no `core/` import of anything but the JDK and existing `core` types. Evidence: passing tests, `git show --stat` |

---

### 14.2 Group 2 — `EXE-P1.2` `TECH-004` Context Deduplication

| Field | Value |
|---|---|
| **Class** | One technique with `A`–`H` |
| **Objective** | Remove byte-identical duplicate `ContextItem`s within one tenant's call, preserving one canonical copy and never removing security-classified content |
| **Sources** | `optimization-catalog.md` `TECH-004`; `architecture.md` §11.7, §23; `interfaces.md` §5.4 (INTF-007); `conventions.md` §6.1, §13.2, §24.1; `edge-cases.md` EC-016, EC-017 (the catalog's `TECH-004` trace also cites EC-023, which is "Cache Invalidation Misses a Dependent Entry" and does not concern deduplication; not relied on, P1-R13); `scenario-matrix.md` SCN-OPT-003, SCN-OPT-004; `implementation-plan.md` §9.2 |
| **Requirements covered** | Root rule 6; root rule 4 (tenant isolation) and `conventions.md` §13.2 (which lists cache, memory, cost, event and policy objects and does not name dedup; applying tenant isolation to dedup is a derivation from root rule 4, as the catalog's `TECH-004` trace does); catalog Security field. `NFR-009` (overhead) is acknowledged, not enforced |
| **Components** | `T1.10-CONTEXT-DEDUPLICATOR` |
| **Interfaces / contract impact** | Realizes the `deduplicate` operation of `ContextDeduplicator` (INTF-007) for `technique = EXACT_HASH` only. `DeduplicationRequest`, `DeduplicationResult`, `DuplicatePair` are owned here. Partial realization is disclosed in Javadoc (TC-11) |
| **Dependencies** | Group 1; P0 Cap 4 (`implementation-plan.md` §9.2) |
| **Preconditions** | `PC-1`–`PC-6`; `Approve EXE-P1.1.B` verified |
| **Package / files** | `pipeline/t1_context/deduplicator/` (`conventions.md` §2.1 has this leaf); design note `…/ContextDeduplicatorContract.md` |
| **Data / API / event / config impact** | Default (none). No cache, no persisted canonical-copy index |
| **Security impact** | TC-2 statelessness; TC-5 protected items (mapping per `AHD-X-2`) never in `removed_items`, including exact duplicates (root rule 6 is unconditional; retaining both copies is the conservative reading and A may only propose otherwise to a human); absent screening evidence ⇒ not processed (proposed, `AHD-X-1`); no `DuplicatePair` content in logs |
| **Observability impact** | Catalog metrics as log fields: `tokens.removed_by_deduplicator`, `deduplicator.duplicate_count`. `deduplicator.near_duplicate_count` is not logged (no near-duplicate technique runs; omitted and disclosed, not logged as zero) |
| **Composition class** (runbook-local label) | `S-candidate` (§17.2): the catalog State Dependencies say it increments `context_version` and stage outcomes are independent (SCN-OPT-003). A classifies it; if A does not justify `T`, it is `S` |
| **Pre-resolved inputs** | Screening evidence (proposed, `AHD-X-1`). `DeduplicationRequest.preserve_canonical` is explicit |
| **Anticipated human decisions** | `AHD-X-1`, `AHD-X-2` (§8.4). `AHD-G2-1`: composition class if A concludes `S` (CE-3 design approval). `AHD-G2-2`: reversibility treatment of removed items (`interfaces.md` §22.3 says any stage that removes content MUST emit a `ReversibilityRecord`, but `DeduplicationResult` has no field for one; `P1-RB-OBS-05`). `AHD-G2-3`: the value of the required `similarity_threshold: float` for `EXACT_HASH`, for which no source states one |
| **Source gaps** | `SOURCE-GAP-EXECPLAN-29`, `-31`, `-40`; `SOURCE-GAP-OPTCAT-01` (via `E-2`/`DA-011`); `SOURCE-GAP-EVAL-01`; `P1-RB-OBS-05`, `-06`, `-11`, `-12` |
| **ADR dependency** | None |
| **Blockers** | Unmet `PC`; an unresolved `AHD-G2-*` or `AHD-X-*` (A ends `BLOCKED` until recorded, §8.2) |
| **Downstream impact** | Group 4 requires this group's Gate (PROPOSED); deferred extension `E-2` (`DA-011`) |
| **Gate / boundary** | `GROUP-GATE P1.2` — **PROPOSED, NON-OPERATIVE** until adopted at `GE-1.b` |

| Unit | Deliverable and scope | Files / modules | Tests (incl. negative/failure) | Quality / benchmark evidence | Edge cases / scenarios | Definition of done and evidence |
|---|---|---|---|---|---|---|
| **A** | Design note: cite `TECH-004`/INTF-007; fix B's scope to `EXACT_HASH` (`NEAR_DUPLICATE` needs an embedding model — `DEF-13`; `PARAGRAPH`/`CODE_AST`/`TOOL_OUTPUT` have no canonicalization rule in any source). State the hash input as raw `content` with **no** normalization (a normalization rule is undefined; raw bytes find fewer duplicates, the conservative direction); this is the catalog Prerequisite "canonical representation defined". State `preserve_canonical` handling for `FIRST`, `HIGHEST_AUTHORITY` (null-safe on `source_authority`) and `MOST_RECENT` (null-safe on `timestamp`), and how EC-017 (retain the newer version) is honoured. Classify composition (`T` or `S`) with reasoning. State the `similarity_threshold` value for `EXACT_HASH`. Define the outcome type | `pipeline/t1_context/deduplicator/ContextDeduplicatorContract.md` | Schema-conformance review | None | EC-016, EC-017 | Every cited ID verified live; no invented type; class decided with recorded reasoning; `AHD`s stated (A ends `BLOCKED` until decided, §8.2). Evidence: note + Architect assessment |
| **B** | `ContextDeduplicator` + the three INTF-007 types. Within-call byte-identical grouping; canonical copy per policy; `DuplicatePair` records the retained/removed pair with `similarity_score` 1.0 (a measured fact for exact equality); `tokens_removed` = sum of removed items' own `token_count`. Security-classified items always retained. Internal failure ⇒ all items returned unchanged with a fallback outcome | `…/deduplicator/` classes + tests | Duplicates removed under each canonical policy; EC-017 (older appears first, newer retained under `MOST_RECENT`); EC-016 (near-identical items with different constraints are **not** collapsed — true by construction, asserted); classified duplicate retained; empty and singleton input; null `timestamp`/`source_authority`; two sequential calls with different tenants share no state; **failure path:** forced internal failure returns every item unchanged with the fallback outcome | None (counts only; no savings claimed — P1-R15) | EC-016, EC-017 | Behavior matches the A note; tests green; no provider import. Evidence: tests, `git show --stat` |
| **C** | Integration at the class A assigned. Minimum `CE-1`: a test-tree downstream consumer takes `unique_items` as its next-stage input; a deliberately failing downstream stub does not alter the already-returned (immutable) result — the dedup half of SCN-OPT-003. If class `S`: `CE-2`/`CE-3` per §17.3, and this unit creates the shared chain harness (§17.3). The real "dedup succeeds, compression fails" chain needs group 4 and, if group 4 is classified `S`, is completed at `EXE-P1.4.C`/`H` (otherwise only `CE-1` applies there) | `src/test/.../deduplicator/integration/` | Consumer receives the result; downstream failure leaves it intact | None | SCN-OPT-003 (dedup half only) | The claimed `CE` level is met and no higher level is claimed. Evidence: integration tests; Reviewer check of the level |
| **D** | One structured log line per call (INFO normal; WARNING on fallback) with `tenant_id`, `request_id`, `component_id=T1.10-CONTEXT-DEDUPLICATOR`, item/removal counts, technique, and the two catalog fields above. Never item content. `span_id` is the per-line UUID of `SOURCE-GAP-EXECPLAN-29`, disclosed | Same classes | Log-format check; absence of content in the line | None | — | One line per call; sample output captured. Evidence: sample log |
| **E** | Security tests per §16 | Same | Classified-content immutability; no cross-call state; missing/blank `tenant_id` rejected; inputs not mutated | None | Root rule 6 | All pass. Evidence: tests |
| **F** | Deterministic fixture checks: every removed item has a byte-identical retained twin (no information loss); `QO-001` RAG-type invariants (entities, numbers, dates, citations) hold for the retained set. The applicable `QG-NNN` dimensions (candidate: `QG-004`, which `quality-gates.md` §26.1 applies to compression/dedup/summarization; `QG-003` and `QG-006` are not assumed for dedup) are resolved per `quality-gates.md` §6.3 Algorithms A/B. `QG-007` (Safety) is always mandatory (`quality-gates.md` §26.1 and §6.3 Algorithm A) and is evaluated in addition to any candidate dimension named here. | Same test tree | The invariant checks; failure path: a fixture where a "duplicate" differs by one character is retained | **Contract-level only.** Live recall measurement NOT DEMONSTRATED | `quality-gates.md` §9.2 | Checks pass; labelled contract-level. Evidence: tests |
| **G** | Re-verify SCN-OPT-003 and SCN-OPT-004 against the live matrix. Implement the dedup-expressible parts; record per-file mixed-batch fallback (SCN-OPT-004) as not expressible if the unit's surface cannot show it | Same | Per scenario as expressible | — | SCN-OPT-003, SCN-OPT-004; EC-016/017 | Each scenario is tested, or recorded as not expressible with the reason. Evidence: report |
| **H** | Fail-open fallback verified through C's consumer; recovery of removed items is **not** claimed (`P1-RB-OBS-05`); nothing persisted. May close verification-only if B/C/E cover it | Same | Covered by B's failure-path test and C | — | — | Fallback proven end to end; no recovery claim. Evidence: report |

---

### 14.3 Group 3 — `EXE-P1.3` `TECH-003` Context Pruning

| Field | Value |
|---|---|
| **Class** | One technique with `A`–`H`. **Stronger composition evidence required** (HDR-12) |
| **Objective** | Remove low-relevance `ContextItem`s under a token budget while never touching protected tiers or security-classified content, and fail open to the retained original |
| **Sources** | `optimization-catalog.md` `TECH-003`; `architecture.md` §11.6, §23, §46.2.2, §46.2.6; `interfaces.md` §5.3 (INTF-006), §42.2 (INTF-051), §42.6 (INTF-055); `conventions.md` §6.1, §8.1, §15.4, §16.2, §24.1; PS §51.4; `edge-cases.md` EC-013, EC-015, EC-022, EC-084, EC-094 (EC-021 adjacent); `scenario-matrix.md` SCN-CTX-002, SCN-CTX-003, SCN-OPT-002, SCN-CMP-036; `implementation-plan.md` §9.1 |
| **Requirements covered** | SEC-001 (catalog); root rule 6; PS §51.4 (Tier 0/1 protection); context integrity per CIG (`interfaces.md` §42.6 traceability: OBJ-019) |
| **Components** | `T1.9-CONTEXT-PRUNER`, gated by CIG and DGE (as evidence inputs and test doubles — §11.3) |
| **Interfaces / contract impact** | Realizes `prune` of `ContextPruner` (INTF-006) partially. `PruningRequest.entities: Entity[]` references an undefined type (`SOURCE-GAP-EXECPLAN-42`); `PruningResult.false_pruning_risk` and `.quality_impact_estimate` are non-nullable floats no component can measure (`P1-RB-OBS-19`). `PruningRequest`/`PruningResult` are owned here, realized only as far as sources allow |
| **Dependencies** | Group 1 |
| **Preconditions** | `PC-1`–`PC-6`; `Approve EXE-P1.1.B` verified |
| **Package / files** | `pipeline/t1_context/pruner/`; design note `…/ContextPrunerContract.md` |
| **Data / API / event / config impact** | Default. No persistence; `ReversibilityRecord` values are returned, not stored |
| **Security impact** | TC-4/TC-5. Items whose tier or eligibility cannot be established are **not evictable** (conservative; `P1-RB-OBS-18`). A DGE `UNKNOWN` sensitivity result (a different type from `ContextItem`'s `level`) is treated as sensitive (catalog Data Governance field; SEC-012); the representation follows `AHD-X-2`. Absent screening evidence ⇒ item not processed (`P1-RB-OBS-06`) |
| **Observability impact** | Catalog metrics as log fields: `tokens.context_before_pruning`, `tokens.context_after_pruning`. `pruner.false_pruning_rate` and `pruner.quality_impact_score` are **not** logged (not measurable; disclosed) |
| **Composition class** (runbook-local label) | **`S`** (runbook-local label; HDR-12 names this technique): live cross-stage state — CVM versioning (EC-084, SCN-OPT-002), CIG tier enforcement, CEC re-admission |
| **Pre-resolved inputs** | Intent (HDR-5) and entity information (HDR-6), as explicit parameters in a minimal local form decided at A. Tier/eligibility evidence (`P1-RB-OBS-18`). Screening evidence (`P1-RB-OBS-06`) |
| **Anticipated human decisions** | `AHD-X-1`, `AHD-X-2` (§8.4). `AHD-G3-1` local form of the pre-resolved intent/entity inputs. `AHD-G3-2` source of tier/eligibility evidence. `AHD-G3-3` representation of unmeasurable quality-estimate fields. `AHD-G3-4` the CE-3 evidence design and reversibility treatment (`P1-RB-OBS-05`). `AHD-G3-5` the minimal deterministic pruning rule (see B). All must be recorded before A can pass (§8.2) |
| **Source gaps** | `SOURCE-GAP-EXECPLAN-41`, `-42`, `-29`, `-31`, `-40`; `SOURCE-GAP-OPTCAT-01`; `SOURCE-GAP-EVAL-01`; `CORE-GAP-01`; `P1-RB-OBS-05`, `-06`, `-12`, `-18`, `-19`, `-24` |
| **ADR dependency** | `ADR-0002` is `PROPOSED`; the IRG calls it moot for P0/P1, yet this technique's catalog entry names CVM state (§19). CE-3 uses an in-memory test-tree double only; ADR-0002 is neither accepted nor selected here |
| **Blockers** | Unmet `PC`; any of `AHD-G3-1…5` or `AHD-X-*` unresolved (A ends `BLOCKED` until recorded, §8.2) |
| **Downstream impact** | Group 4 requires this Gate (PROPOSED); group 5 sequenced after; deferred extension `E-3` (`DA-001`) |
| **Gate / boundary** | `GROUP-GATE P1.3` — **PROPOSED, NON-OPERATIVE** until adopted at `GE-1.b` |

| Unit | Deliverable and scope | Files / modules | Tests (incl. negative/failure) | Quality / benchmark evidence | Edge cases / scenarios | Definition of done and evidence |
|---|---|---|---|---|---|---|
| **A** | Design note: cite `TECH-003`/INTF-006; verify the closure of `PruningRequest`/`PruningResult` and list undefined members; fix B's technique scope to deterministic rules grounded in a source (embedding-based techniques are `DEF-13`); state the eligibility model (what makes an item evictable, with unknown ⇒ not evictable); classify composition `S` and design CE-2/CE-3 evidence (§17.3); state how `ReversibilityRecord`s are produced and what is **not** claimed; state the local intent/entity operand form; state how the catalog Prerequisite "pruning techniques calibrated per content type" is met — no calibration source exists, so any calibration values are parameters, not defaults, and a need for them is raised under `AHD-G3-5`. Raises `AHD-G3-1…5` | `pipeline/t1_context/pruner/ContextPrunerContract.md` | Schema-conformance review | None | EC-013, EC-015, EC-022, EC-094 | Closure table; `S` evidence design; every `AHD` stated with options; nothing invented. Evidence: note + Architect assessment (mandatory) |
| **B** | `ContextPruner` per the **approved** A note. Indicative minimal rule, binding only if A/`AHD-G3-5` approves it: among evictable items, those below the request's `min_relevance_score` are candidates and are removed only while `tokens_before` exceeds `token_budget`; items with a null `relevance_score` are never candidates. Every removal yields a `ReversibilityRecord`. Failure ⇒ original context returned (catalog Fallback) | `…/pruner/` classes + tests | Candidate selection; budget stop; null-score retention; tier-unknown retention; classified retention; EC-015 (a security constraint is never removed); EC-013 (delayed relevance — see G); **failure path:** forced internal failure returns the original context with the fallback outcome | None (no savings claimed) | EC-013, EC-015, EC-022 | Matches A; tests green; no invented rule. Evidence: tests |
| **C** | `CE-2` and `CE-3` per §17.3: (i) real chain in a test-only harness over the stages that exist (group 1 types, group 2 dedup, this pruner) with per-hop outputs feeding the next; (ii) a **stateful, contract-conformant test double** of CVM/CIG/CEC (INTF-051/055/056), labelled TEST-DOUBLE, the **harness** applies the version protocol around the pruner (INTF-006 carries no `execution_id` or `context_version`, so the pruner itself cannot honor it) and shows that a decision computed at version N is discarded or re-run if the context advanced to N+1 (EC-084, SCN-OPT-002) and that a `TIER_VIOLATION` blocks eviction. The double is **not** CVM and no claim of integration with CVM is made | `src/test/.../pruner/integration/` (shared chain harness: created here unless group 2 already created it, §17.3) | Version-advance discard; tier-violation block; per-hop immutability; a failing later stage leaves the pruner's result intact | None | EC-084, EC-094; SCN-OPT-002, SCN-CMP-036 (as far as expressible) | `CE-3` evidence demonstrates the protocol behavior and states exactly what it does not show. Evidence: tests; Reviewer check of the claim |
| **D** | One log line per call (INFO / WARNING on fallback) with the catalog's two measurable fields; `component_id=T1.9-CONTEXT-PRUNER`; no content | Same | Log-format check; no content in the line | None | — | One line per call. Evidence: sample log |
| **E** | Security tests per §16 | Same | Tier-protected and classified items never removed under maximal budget pressure; missing-evidence items not processed; no cross-call state; blank `tenant_id` rejected | None | EC-015; PS §51.4; root rule 6 | All pass. Evidence: tests |
| **F** | Deterministic fixture checks: `QO-001` Coding/RAG/Agent invariants hold for the retained set; recall of fixture-defined must-keep items. Candidate dimension `QG-003`, resolved per Algorithms A/B. `QG-007` (Safety) is always mandatory (`quality-gates.md` §26.1 and §6.3 Algorithm A) and is evaluated in addition to any candidate dimension named here (for this group, applied to mandatory-context protection). Quality-estimate floats are not fabricated | Same test tree | Invariant checks; failure path: a fixture whose only relevant item scores low is retained when it is tier-protected | **Contract-level only**; live recall NOT DEMONSTRATED | `quality-gates.md` §9 | Checks pass; labelled contract-level. Evidence: tests |
| **G** | Re-verify SCN-CTX-002, SCN-CTX-003, SCN-OPT-002, SCN-CMP-036 and EC-013/015/022/084/094 against the live corpus; implement what the surface and the `CE-3` double can express; record the rest as requiring real CVM/CIG/CEC | Same | Per scenario as expressible | — | As listed | Each scenario tested or recorded as not expressible with reason. Evidence: report |
| **H** | Fail-open fallback verified end to end through C's harness; reversibility: records produced, recovery **not** claimed; unevictable-by-default behavior verified. May close verification-only | Same | Covered by B/C/E | — | — | No silent drop; no recovery claim. Evidence: report |

---

### 14.4 Group 4 — `EXE-P1.4` `TECH-007` Context Compression

| Field | Value |
|---|---|
| **Class** | One technique with `A`–`H`. Composition class `S-candidate` |
| **Objective** | Reduce within-item context content under a quality threshold while preserving `QO-001` invariants, never compressing security-classified content, and failing open to uncompressed context |
| **Sources** | `optimization-catalog.md` `TECH-007`; `architecture.md` §11.10, §23, §47.2.5; `interfaces.md` §5.5 (INTF-008); `conventions.md` §6.1, §13.10, §15.3, §24.1; `quality-gates.md` §9; `edge-cases.md` EC-018, EC-019, EC-020, EC-084, EC-170, EC-186/EC-207; `scenario-matrix.md` SCN-NOPT-001, SCN-CMP-007, SCN-QUAL-001; `implementation-plan.md` §9.2 |
| **Requirements covered** | SEC-005, SEC-016; root rule 6; QO-001 |
| **Components** | `T1.8-CONTEXT-COMPRESSOR`, gated by CIS and QO-001 |
| **Interfaces / contract impact** | Realizes `compress` of `ContextCompressor` (INTF-008) partially. `CompressionResult.quality_delta_estimate` is a non-nullable float no component can measure (`P1-RB-OBS-19`). `CompressionRequest`/`CompressionResult` owned here |
| **Dependencies** | Groups 1, 2, 3 (catalog Prerequisites: "Context pruned and deduplicated") |
| **Preconditions** | `PC-1`–`PC-6`; `GROUP-GATE P1.2` and `GROUP-GATE P1.3` approved (PROPOSED Gate model, §11.2) |
| **Package / files** | `pipeline/t1_context/compressor/`; design note `…/ContextCompressorContract.md` |
| **Data / API / event / config impact** | Default |
| **Security impact** | TC-4/TC-5. **Screening evidence (CIS) is required for every item**: no item carries a "user input" source type (`ContextSource.type` enumerates DOCUMENT, CODE_FILE, DATABASE, WEB, TOOL_RESULT, MEMORY, SUB_AGENT), so absent screening evidence ⇒ the item is not compressed (`P1-RB-OBS-06`). An invariant that cannot be mechanically checked ⇒ the item is not compressed. Compressed output inherits the source classification and never resets it |
| **Observability impact** | Catalog metrics as log fields where measurable: `compressor.ratio`, `compressor.tokens_in`, `compressor.tokens_out`, `compressor.latency_ms`. `compressor.quality_delta` is **not** logged (unmeasurable; disclosed) |
| **Composition class** (runbook-local label) | `S-candidate` (catalog: depends on `context_version`; DGE classification change mid-execution invalidates the result — EC-170) |
| **Pre-resolved inputs** | CIS-screening evidence per item; invariants to preserve (explicit `CompressionInvariant` list) |
| **Anticipated human decisions** | `AHD-X-1`, `AHD-X-2` (§8.4). `AHD-G4-1` CIS-evidence form and the default stated in `P1-RB-OBS-06`. `AHD-G4-2` representation of the unmeasurable quality field and of the required, non-null `recovery_pointer` of each `ReversibilityRecord` (`P1-RB-OBS-05`). `AHD-G4-3` whether a deterministic within-item reduction rule is grounded in any source; if none, B follows the `D0` precedent. `AHD-G4-4` composition class and `CE-3` design if `S` |
| **Source gaps** | `SOURCE-GAP-EXECPLAN-29`, `-31`, `-40`; `SOURCE-GAP-SECURITY-01`, `-03`; `SOURCE-GAP-QUALGATE-01`, `-02`; `SOURCE-GAP-EVAL-01`; `CORE-GAP-01`; `P1-RB-OBS-05`, `-06`, `-07`, `-19`, `-20` |
| **ADR dependency** | `ADR-0005` is moot while no model-based strategy is built; becomes a blocker for any such variant (`DEF-13`). `ADR-0002` as for group 3 if class `S` |
| **Blockers** | Unmet `PC`; an unresolved `AHD-G4-*` or `AHD-X-*` (A ends `BLOCKED` until recorded, §8.2) |
| **Downstream impact** | Group 5 sequenced after; deferred "advanced compression" (P3) |
| **Gate / boundary** | `GROUP-GATE P1.4` — **PROPOSED, NON-OPERATIVE** until adopted at `GE-1.b` |

| Unit | Deliverable and scope | Files / modules | Tests (incl. negative/failure) | Quality / benchmark evidence | Edge cases / scenarios | Definition of done and evidence |
|---|---|---|---|---|---|---|
| **A** | Design note: cite `TECH-007`/INTF-008; fix strategy scope to deterministic, non-model strategies (`MODEL_BASED`, `QUERY_AWARE`, `COARSE_TO_FINE`, `CODE_AWARE`, `ADAPTIVE` are `DEF-13`); decide whether any within-item reduction rule is source-grounded (`AHD-G4-3`); if none, state the `D0` realization explicitly; state the checkable-invariant set and the not-checkable ⇒ not-compressed rule; state the evidence form; state the quality threshold as an explicit request parameter (catalog Prerequisite "quality threshold configured"); classify composition | `pipeline/t1_context/compressor/ContextCompressorContract.md` | Schema-conformance review | None | EC-018, EC-020, EC-186/207 | Every `AHD` stated; no invented transform. Evidence: note + Architect assessment |
| **B** | `ContextCompressor` per the approved A note: eligibility (evidence + tier + classification), invariant checking, the approved reduction (or the `D0` identity transform with full contract, counting and fallback), `ReversibilityRecord` output, fallback to uncompressed context | `…/compressor/` classes + tests | Eligibility gates; invariant preserved/violated ⇒ item uncompressed; classified item untouched; absent evidence ⇒ not processed; **failure path:** internal failure returns the uncompressed context with the fallback outcome | None; no token reduction is claimed under a `D0` realization | EC-018, EC-020 (`EC-019` is recorded in G as not expressible, `DEF-19`) | Matches A; tests green. Evidence: tests |
| **C** | Per class; `CE-2` at minimum if `S-candidate` is confirmed `S`: the real chain in the catalog's stage order — group 3's pruner → group 2's deduplicator → this compressor. Completes the "dedup succeeds, compression fails" half of SCN-OPT-003 with real stages, in the catalog's stage order (pruner, stage 10 → deduplicator, stage 11 → compressor, stage 14; build order is independent of runtime order) | `src/test/.../compressor/integration/` | A forced compressor failure leaves group 2's and group 3's results intact; stage independence | None | SCN-OPT-003 (compression half); EC-084 as expressible | Claimed `CE` level met. Evidence: tests; Reviewer check |
| **D** | One log line per call; measurable fields only; `component_id=T1.8-CONTEXT-COMPRESSOR`; no content | Same | Log-format; no content | None | — | One line per call. Evidence: sample |
| **E** | Security tests per §16 | Same | Classified items never compressed; missing evidence not processed; no cross-call state; tenant guard; compression never resets classification | None | EC-186/207; SEC-005, SEC-016 | All pass. Evidence: tests |
| **F** | `QO-001` invariant checks (Coding, RAG, Agent types) on fixtures; candidate dimensions `QG-001`, `QG-004`, `QG-006`; `QG-007` (Safety) is always mandatory (`quality-gates.md` §26.1 and §6.3 Algorithm A) and is evaluated in addition to any candidate dimension named here; embedding similarity is **never** the sole check (EC-063 lesson, `quality-gates.md` §9.2) | Same | Invariant fixtures; failure path: a compressed fixture that drops an entity fails | **Contract-level only**; the 44.1% source figure is a validation target, never an expected result | `quality-gates.md` §9.1–§9.3 | Checks pass. Evidence: tests |
| **G** | Re-verify SCN-NOPT-001, SCN-CMP-007, SCN-QUAL-001 live; implement what is expressible (SCN-NOPT-001: compression skipped on already-compact context). EC-019 (compression cost exceeds savings) needs net-value accounting that does not exist (`DEF-19`) and is recorded as not expressible | Same | Per scenario | — | As listed | Tested or recorded. Evidence: report |
| **H** | Fail-open to uncompressed context verified end to end; recovery not claimed; may close verification-only | Same | Covered by B/C/E | — | — | Evidence: report |

---

### 14.5 Group 5 — `EXE-P1.5` `TECH-020` Soft Reset / Context Budgeting

| Field | Value |
|---|---|
| **Class** | One technique with `A`–`H`. **Stronger composition evidence required** (HDR-12) |
| **Objective** | Decide allocation and overflow actions for a context budget by the staged compaction thresholds and the tiered eviction protocol, never evicting Tier 0/1, never truncating silently. The controlled session reset / phase-transition tier of CL-005 is **not** delivered: `OverflowAction` (`interfaces.md` §5.7) defines `PROCEED`/`COMPACT`/`REJECT` and no reset (`DEF-20`, `AHD-G5-5`) |
| **Sources** | `optimization-catalog.md` `TECH-020`; `architecture.md` §11.12, §23, §46.2.6, §46.2.7; `interfaces.md` §5.7 (INTF-010), §42.6, §42.7; `conventions.md` §6.1, §8.1 (CL-005 staged thresholds), §24.2; PS §6.15, §51.4; `edge-cases.md` EC-054, EC-055, EC-094; `scenario-matrix.md` SCN-CTX-002, SCN-CTX-003, SCN-CTX-010 |
| **Requirements covered** | PS §51.4 (eviction protocol; no silent truncation); root rule 6 |
| **Components** | `T1.5-CONTEXT-BUDGETER`, gated by CIG and CEC |
| **Interfaces / contract impact** | Realizes `allocate` and `check_overflow` of `ContextBudgeter` (INTF-010) partially. **`BudgetAllocationRequest.complexity: TaskComplexity` and `BudgetAllocation.compaction_policy: CompactionPolicy` are both undefined anywhere in the corpus** (`P1-RB-OBS-04`); `TaskComplexityResult` is defined (§9.1) but equivalence with `TaskComplexity` is not established |
| **Dependencies** | No direct dependency on group 1 (INTF-010 is defined over `ContextSection`, not `ContextItem`); P0 Cap 4 (`implementation-plan.md` §9.2); Sub-phase C reaches group 1 transitively through groups 2–4; sequenced after groups 2–4 (`P1-RB-OBS-03`) |
| **Preconditions** | `PC-1`–`PC-6`; `GROUP-GATE P1.4` approved (PROPOSED Gate model, §11.2) |
| **Package / files** | `pipeline/t1_context/budgeter/`; design note `…/ContextBudgeterContract.md` |
| **Data / API / event / config impact** | Default. Budget values and thresholds are parameters; the 500K default reference budget (PS §6.15) is a configurable starting point, never a fixed ceiling |
| **Security impact** | Tier 0 is never evicted under any budget condition; sensitivity-classification metadata is Tier 0 for budgeting and is never evicted (catalog Data Governance field); an unresolvable overflow yields a `REJECT`/overflow outcome (INTF-010 `OverflowAction`: PROCEED, COMPACT, REJECT) and never proceeds by silent truncation (SCN-CTX-003) |
| **Observability impact** | Catalog metrics as log fields: `budget.tokens_used`, `budget.ceiling`, `budget.compaction_events`. `budget.reset_events` is not logged (no reset is delivered). `budget.key_facts_preserved` is not logged unless a source defines how it is measured |
| **Composition class** (runbook-local label) | **`S`** (runbook-local label; HDR-12 names this technique) |
| **Pre-resolved inputs** | Complexity (form decided at A); tier/eligibility evidence (`P1-RB-OBS-18`); screening evidence (proposed, `AHD-X-1`) |
| **Anticipated human decisions** | `AHD-X-1`, `AHD-X-2` (§8.4). `AHD-G5-1` the undefined `CompactionPolicy` (`P1-RB-OBS-04`) — A ends `BLOCKED` until it is decided (§8.2). `AHD-G5-2` the undefined `TaskComplexity`. `AHD-G5-3` the tier-evidence source. `AHD-G5-4` the CE-3 design and the reversibility treatment. `AHD-G5-5` whether the controlled-reset tier of CL-005 (90%+) is in scope; the default is not delivered (`DEF-20`) |
| **Source gaps** | `SOURCE-GAP-EXECPLAN-29`, `-31`, `-32`, `-40`; `SOURCE-GAP-AGENTOPT-01` (session-phase values, relevant to `DA-013` only); `SOURCE-GAP-EVAL-01`; `P1-RB-OBS-03`, `-04`, `-05`, `-06`, `-18` |
| **ADR dependency** | `ADR-0002` as for group 3 |
| **Blockers** | Unmet `PC`; `AHD-G5-1`/`-2` (or any other `AHD-G5-*`/`AHD-X-*`) unresolved (A ends `BLOCKED` until recorded, §8.2) |
| **Downstream impact** | Deferred extension `E-5` (`DA-013`) |
| **Gate / boundary** | `GROUP-GATE P1.5` — **PROPOSED, NON-OPERATIVE** until adopted at `GE-1.b` |

| Unit | Deliverable and scope | Files / modules | Tests (incl. negative/failure) | Quality / benchmark evidence | Edge cases / scenarios | Definition of done and evidence |
|---|---|---|---|---|---|---|
| **A** | Design note: cite `TECH-020`/INTF-010; report the two undefined types and the options for each with evidence; state which CL-005 thresholds are source-defined (`conventions.md` §8.1) and use only those; state the decision-only scope of B (it returns allocation and `OverflowAction`; it does not itself run compaction, and the controlled-reset tier is not delivered — `AHD-G5-5`, `DEF-20`); design `CE-2`/`CE-3` evidence in which groups 2–4 run as the constituent mechanisms | `pipeline/t1_context/budgeter/ContextBudgeterContract.md` | Schema-conformance review | None | EC-054 (covered only by F's invariant fixtures), EC-055, EC-094 | All of `AHD-G5-1…5` (and `AHD-X-1`/`AHD-X-2`) stated with options; nothing invented. Evidence: note + Architect assessment |
| **B** | Requires the recorded decisions of every `AHD-G5-*` and `AHD-X-*` that A raised (A ends `BLOCKED` until they exist, §8.2; `AHD-G5-1`/`-2` settle the types B needs). Then `ContextBudgeter` per the approved note: section allocation within `min_tokens`/`max_tokens`/`priority`; overflow classification into `PROCEED`/`COMPACT`/`REJECT` with named `compaction_steps`; never an action that evicts a protected tier | `…/budgeter/` classes + tests | Allocation within bounds; threshold-driven `COMPACT` steps; protected tiers never offered for eviction; **failure path:** an unresolvable overflow yields `REJECT`/overflow outcome, never silent truncation | None | EC-055 (`EC-054` is covered only by F's invariant fixtures, per A) | Matches the approved note. Evidence: tests |
| **C** | `CE-2` + `CE-3` per §17.3: the real chain driven by the budgeter's `compaction_steps` over groups 2, 3, 4; the CVM/CIG/CEC test double for the version protocol and for `ContextExpansionRequest` re-admission | `src/test/.../budgeter/integration/` (reuses the shared chain harness, owned by the first `S` group — `EXE-P1.2.C` if group 2 is classified `S`, otherwise `EXE-P1.3.C`) | Compaction steps applied in order; re-admission via the CEC double; a mid-chain failure leaves earlier results intact | None | SCN-CTX-002 as expressible. SCN-CTX-010 ("Context Reconstruction After Full Session Reset"; trigger "Reset is executed") is recorded only for the parts that do not need the controlled-reset tier, which is not delivered by default (`DEF-20`, `AHD-G5-5`). A part that needs the reset is recorded as not expressible. Citing the scenario does not mean the reset capability exists | Claimed `CE` level met and bounded. Evidence: tests; Reviewer check |
| **D** | One log line per call; `component_id=T1.5-CONTEXT-BUDGETER`; no content | Same | Log-format | None | — | One line per call. Evidence: sample |
| **E** | Security tests per §16 | Same | Tier 0/1 never evicted at any budget; classification metadata never evicted; blank `tenant_id` rejected; no cross-call state | None | SCN-CTX-003; PS §51.4 | All pass. Evidence: tests |
| **F** | Deterministic fixtures: `QO-001` Agent-type invariants (objective, constraints, decisions, completed/pending actions, unresolved failures) hold across a compaction; candidate dimensions `QG-002`, `QG-001`. Key-fact retention is measured only if a source defines the measure. `QG-007` (Safety) is always mandatory (`quality-gates.md` §26.1 and §6.3 Algorithm A) and is evaluated in addition to any candidate dimension named here. | Same | Invariant fixtures; failure path: a fixture where compaction would drop an unresolved failure is rejected | **Contract-level only** | `quality-gates.md` §9.3 | Checks pass. Evidence: tests |
| **G** | Re-verify SCN-CTX-002, SCN-CTX-003, SCN-CTX-010 live; implement what is expressible (the reset-dependent parts of SCN-CTX-010 are not expressible while `DEF-20` stands) | Same | Per scenario | — | As listed | Tested or recorded. Evidence: report |
| **H** | Fail-open to the most recent bounded context when compaction fails (catalog Fallback) — expressible only in C's harness, since B does not run compaction; unresolvable overflow handled per PS §51.4; may close verification-only | Same | Covered by B/C/E | — | — | Evidence: report |

---

### 14.6 Group 6 — `EXE-P1.6` `TECH-005` Adaptive Top-K

| Field | Value |
|---|---|
| **Class** | One technique with `A`–`H` |
| **Objective** | Select retrieval depth `K` from a pre-resolved complexity signal and a token budget, bounded by a maximum, and fall back to a configured fixed `K` whenever the signal is absent |
| **Sources** | `optimization-catalog.md` `TECH-005`; `architecture.md` §11.9, §23, §41; `interfaces.md` §5.2 (INTF-005), §9.1 (`TaskComplexityResult`); `conventions.md` §6.1, §24.1; `edge-cases.md` EC-024, EC-025; `scenario-matrix.md` SCN-NOPT-002; `implementation-plan.md` §9.2 |
| **Requirements covered** | SEC-002 (catalog: authorization filtering applies regardless of `K`); anti-pattern "fixed Top-K for every query" (`conventions.md` §24.1) |
| **Components** | `T1.12-ADAPTIVE-RETRIEVAL` |
| **Interfaces / contract impact** | Realizes **only the K-selection decision** tied to `ContextRetrievalRequest.dynamic_k`/`max_k` and `ContextRetrievalResult.k_selected`/`k_fixed_baseline`. It does not realize `retrieve`, `rerank` or `estimate_retrieval`, and it does not build `ContextRetrievalRequest` (which references undefined `Entity[]` and `SecurityContext`) |
| **Dependencies** | P0 Cap 4; group 1 only if A's contract includes `ContextRetrievalResult.items` |
| **Preconditions** | `PC-1`–`PC-6` |
| **Package / files** | No exact `conventions.md` §2.1 leaf exists (`P1-RB-OBS-10`); A proposes a placement and the Architect confirms; design note beside it |
| **Data / API / event / config impact** | Default. The complexity→`K` mapping and the fixed-`K` baseline are **parameters**; no mapping values are hard-coded |
| **Security impact** | The technique returns a count, never items, so it cannot weaken per-item authorization; a test asserts its surface cannot return or request items. Unknown or missing complexity ⇒ the fixed baseline, never a guess |
| **Observability impact** | Catalog fields: `retrieval.k_selected`, `retrieval.k_fixed_baseline`. `retrieval.tokens_retrieved` and `retrieval.quality_score` are not logged (no retrieval occurs) |
| **Composition class** (runbook-local label) | `T` (catalog State Dependencies: `SYNC`, no cross-request state) |
| **Pre-resolved inputs** | A complexity signal. HDR-5 covers a pre-resolved *intent* for `TECH-002/003/017/018` only and does not cover this input; `P1-RB-OBS-24` is runbook-local context and does not extend HDR-5.  The defined `TaskComplexityResult` (`interfaces.md` §9.1: `complexity_class`, `retrieval_depth`, `recommended_context_budget`, …) is a defined candidate carrier; its equivalence with the T0.2 output the catalog names is not established (`P1-RB-OBS-24`) |
| **Anticipated human decisions** | `AHD-G6-1` the form of the complexity input. `AHD-G6-2` the source of the complexity→`K` table (no source defines values; a policy-supplied table is the grounded reading) |
| **Source gaps** | `SOURCE-GAP-EXECPLAN-29`, `-31`, `-32`, `-40`; `SOURCE-GAP-EVAL-01`; `CORE-GAP-01`; `P1-RB-OBS-10`, `-24`; the missing retrieval layer is `DEF-18` |
| **ADR dependency** | None |
| **Blockers** | Unmet `PC`; an unresolved `AHD` (A ends `BLOCKED` until recorded, §8.2) |
| **Downstream impact** | Deferred extension `E-6` (`DA-017`); the P3 Token-Aware Ranking (`TECH-006`) sequences after it |
| **Gate / boundary** | `GROUP-GATE P1.6` — **PROPOSED, NON-OPERATIVE** until adopted at `GE-1.b` |

| Unit | Deliverable and scope | Files / modules | Tests (incl. negative/failure) | Quality / benchmark evidence | Edge cases / scenarios | Definition of done and evidence |
|---|---|---|---|---|---|---|
| **A** | Design note: cite `TECH-005`/INTF-005; fix scope to the K decision; state the input form and mapping source; state the escalation path for EC-024 honestly (escalation needs retrieval feedback that does not exist: it is deferred with `DEF-18`, not simulated); state that relevance scoring (a catalog Prerequisite) is not performed here (`DEF-18`); state the placement | Placement per A | Schema-conformance review | None | EC-024 (EC-025, an empty retrieval result, cannot occur: no retrieval is performed) | Both `AHD`s stated; nothing invented. Evidence: note + Architect assessment |
| **B** | A K-selection class per the approved note: `K` is derived from the supplied mapping, capped by `max_k` and the token budget, and returns both `k_selected` and `k_fixed_baseline`. Missing/unrecognized complexity ⇒ fixed baseline with a `FIXED_FALLBACK` marker. Invalid parameters (`max_k` or baseline ≤ 0, negative budget) are rejected explicitly, never silently clamped | Per A | `K` varies across complexity classes (asserted by direction, **not** by hard-coded numbers; SCN-NOPT-002's "2→8" is an illustration, root rule 7); cap respected; fixed fallback; invalid parameters rejected; **failure path:** internal failure returns the fixed baseline with the fallback marker | None | EC-024 (EC-025, an empty retrieval result, cannot occur: no retrieval is performed) | Matches A; tests green. Evidence: tests |
| **C** | `CE-1`: a test-tree stub retrieval consumer honors the returned `K` over a fixture corpus | Test tree | Consumer never receives more than `K`; baseline fallback path | None | — | `CE-1` met; no live retrieval claimed. Evidence: tests |
| **D** | One log line per call with the two catalog fields; `component_id=T1.12-ADAPTIVE-RETRIEVAL` | Same | Log-format | None | — | One line per call. Evidence: sample |
| **E** | Security tests per §16 | Same | The surface exposes no item-returning path; blank `tenant_id` rejected; no cross-call state; unknown complexity never raises `K` above the cap | None | SEC-002 | All pass. Evidence: tests |
| **F** | Deterministic fixture check of retrieval quality: recall@`K` against fixture-defined relevant items, adaptive versus the fixed baseline, using the stub retriever. Candidate dimension `QG-003`. `QG-007` (Safety) is always mandatory (`quality-gates.md` §26.1 and §6.3 Algorithm A) and is evaluated in addition to any candidate dimension named here. | Same | Recall fixtures; failure path: a complex-query fixture where an under-sized `K` misses a relevant item is detected | **Contract-level only**; live retrieval quality NOT DEMONSTRATED | `quality-gates.md` §9.2 | Checks pass; labelled contract-level. Evidence: tests |
| **G** | Re-verify SCN-NOPT-002 live; implement the K-varies-with-complexity assertion | Same | Per scenario | — | SCN-NOPT-002 | Tested or recorded. Evidence: report |
| **H** | Fallback to the fixed baseline verified end to end; may close verification-only | Same | Covered by B/C | — | — | Evidence: report |

---

### 14.7 Group 7 — `EXE-P1.7` `TECH-011` Tool-Output Filtering

| Field | Value |
|---|---|
| **Class** | One technique with `A`–`H` |
| **Objective** | Project a tool's response to the fields the task requires, always preserving authorization, validation and audit fields (SEC-006), retaining the original where policy permits, and passing the full output through when filtering cannot run |
| **Sources** | `optimization-catalog.md` `TECH-011`; `architecture.md` §13.2, §23; `interfaces.md` §10.3 (`ToolInvocationResult`: `result`, `filtered_result`, `raw_tokens`, `filtered_tokens`, `audit_fields`); `conventions.md` §6.1, §11.3 (TE-006), §24.1; `edge-cases.md` EC-032, EC-033; `scenario-matrix.md` SCN-TOOL-001; `implementation-plan.md` §9.2; HDR-7, HDR-8 |
| **Requirements covered** | SEC-006 (primary; takes precedence over token savings); SEC-014 (tool/MCP metadata is authenticated, authorization-checked and validated; relating TMG to this group is **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**); SEC-016 (CIS) |
| **Components** | `T3.2-TOOL-OUTPUT-FILTER`, consulting TE-006 |
| **Interfaces / contract impact** | Operates on the result of a tool invocation; does **not** realize `ToolExecutor`. `ToolInvocationResult`'s undefined member type is `ToolError` (`interfaces.md` §10.3; `JSONSchema` is reachable only through `ToolDefinition`, §10.1, which the result type does not reference), which A must verify as defined or undefined; if undefined, a unit-local operand type is used (the `HD-CG-P0.6-01` pattern) and registered as a decision. `ToolResultFilterPolicy` is undefined and **not defined here** (HDR-8: non-blocking and not a prerequisite unless an item's own authoritative prerequisite requires it). Passing the required-field list as an explicit parameter is a **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**, not part of HDR-8 |
| **Dependencies** | P0 Cap 6 (per `implementation-plan.md` §9.2) |
| **Preconditions** | `PC-1`–`PC-6` |
| **Package / files** | `tool_execution/result_filter/` (`conventions.md` §2.1 has this leaf) |
| **Data / API / event / config impact** | Default. The raw result is returned alongside the filtered one; nothing is persisted |
| **Security impact** | HDR-7 mandatory conditions apply in full (§16.2). `audit_fields` are never touched. A missing required-field list ⇒ no filtering (required-field lists are per-tool — the SEC-006 row of `conventions.md` §13 — and are not assumed universal: runbook-local reading). Absent authorization or screening evidence ⇒ not processed |
| **Observability impact** | Catalog fields: `tools.output_tokens_raw`, `tools.output_tokens_filtered`, `tools.filter_ratio`. `tools.task_completion_rate` is not logged (not measurable per call) |
| **Composition class** (runbook-local label) | `T` (catalog: `SYNC`, no cached state of its own) |
| **Pre-resolved inputs** | Authorization evidence (HDR-7); CIS-screening evidence (`P1-RB-OBS-06`); the required-field list, as an explicit parameter (**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**; HDR-8 only makes the policy type non-blocking) |
| **Anticipated human decisions** | `AHD-X-1` (§8.4). `AHD-G7-1` what constitutes acceptable pre-established authorization evidence — **mandatory by HDR-7** and security-sensitive (see `P1-RB-OBS-21`), together with the outcome semantics of absent or invalid evidence. `AHD-G7-2` the operand type if `ToolError` is undefined. `AHD-G7-3` the deterministic serialization used to count tokens of a structured `result` |
| **Source gaps** | `SOURCE-GAP-EXECPLAN-43` (open), `-29`, `-31`, `-40`; `SOURCE-GAP-SECURITY-01`, `-02`; `SOURCE-GAP-EVAL-01`; `P1-RB-OBS-06`, `-21` |
| **ADR dependency** | None |
| **Blockers** | Unmet `PC`; any unresolved `AHD-G7-*` or `AHD-X-1` (A ends `BLOCKED` until recorded, §8.2) |
| **Downstream impact** | `TECH-012` Tool Result Caching (P2) caches a filtered, not raw, result (catalog composition); deferred gate-linked `DA-005`, `DA-008` |
| **Gate / boundary** | `GROUP-GATE P1.7` — **PROPOSED, NON-OPERATIVE** until adopted at `GE-1.b` |

| Unit | Deliverable and scope | Files / modules | Tests (incl. negative/failure) | Quality / benchmark evidence | Edge cases / scenarios | Definition of done and evidence |
|---|---|---|---|---|---|---|
| **A** | Design note: cite `TECH-011`/§10.3/TE-006; verify the closure of `ToolInvocationResult`; define **what acceptable pre-established authorization evidence means** within HDR-7's bounds (§16.2) — without inventing an authentication system and considering the already-defined `AuthenticationContext`/`AuthorizationDecision` shapes first (`P1-RB-OBS-21`); state the required-field-list input; state the serialization rule | `tool_execution/result_filter/ToolOutputFilterContract.md` | Schema-conformance review | None | EC-032, EC-033 | Evidence definition stated with the HDR-7 conditions mapped one by one; nothing invented. Evidence: note + Architect assessment (mandatory) |
| **B** | A filter class per the approved note: with valid evidence and a required-field list, set `filtered_result` to the projection, count `raw_tokens` and `filtered_tokens`, never alter `audit_fields`, return the original alongside; a required field absent from the result ⇒ pass the full result with a marker; any optimization failure ⇒ the full output (catalog Fallback); absent or invalid evidence is handled per TC-4, not as a fallback | `…/result_filter/` classes + tests | Projection keeps required and audit fields; absent list ⇒ no filtering; absent/invalid/tenant-mismatched evidence ⇒ not processed; required field missing ⇒ full pass-through; **failure path:** forced internal failure returns the full output with the fallback marker | None (token counts only) | EC-032, EC-033 | Matches A; tests green. Evidence: tests |
| **C** | `CE-1`: a test-tree downstream consumer takes the filtered result (the TECH-012 caching stage does not exist; it is not stubbed as if it did) | Test tree | Consumer sees the projection; audit fields intact | None | — | `CE-1` met. Evidence: tests |
| **D** | One log line per call; `component_id=T3.2-TOOL-OUTPUT-FILTER`; no tool output content | Same | Log-format; no content | None | — | One line per call. Evidence: sample |
| **E** | HDR-7 conditions as tests (§16.2) | Same | Absent ⇒ not authorized; invalid/unavailable/ambiguous ⇒ fail closed; a bare boolean without binding is rejected; evidence for another tenant is rejected; an authorization check can never become a no-op through any constructor or default | None | SEC-006; HDR-7 | All pass. Evidence: tests |
| **F** | Fixtures: every required field present after filtering; audit-field preservation; candidate dimensions `QG-002`, `QG-005` (`quality-gates.md` §13: tool/MCP systems). `QG-007` (Safety) is always mandatory (`quality-gates.md` §26.1 and §6.3 Algorithm A) and is evaluated in addition to any candidate dimension named here. | Same | Preservation fixtures; failure path: a fixture whose required field would be dropped is passed through whole | **Contract-level only**; the 10,000→1,200 whitepaper example is a validation target, never an expected result | — | Checks pass. Evidence: tests |
| **G** | Re-verify SCN-TOOL-001 live; implement the normal-path assertion | Same | Per scenario | — | SCN-TOOL-001 | Tested or recorded. Evidence: report |
| **H** | Pass-through fallback verified end to end; may close verification-only | Same | Covered by B/E | — | — | Evidence: report |

---

### 14.8 Group 8 — `EXE-P1.8` `TECH-009` Exact Prompt Caching

| Field | Value |
|---|---|
| **Class** | One technique with `A`–`H`. Composition class `S-candidate` |
| **Objective** | An EAIOC-owned `EXACT` cache (`CACHE-001`) over the cacheable prompt prefix: a tenant-first key, an in-memory reference store, and no hit served without the authorization, freshness and PII/screening gates satisfied by explicit evidence |
| **Sources** | `optimization-catalog.md` `TECH-009`; `cache-strategy.md` `CACHE-001`, §4, §8, §13, §15, §17, §31; `architecture.md` §11.4, §16.1, §46.2.11; `interfaces.md` §6.1–§6.5 (INTF-012), §21.4 (`PIIClassifier`, `RedactedContent.is_safe_to_cache`); `conventions.md` §6.1, §8.3, §9.1–§9.5, §13.1, §16.2; `edge-cases.md` EC-027, EC-028, EC-029, EC-125; `scenario-matrix.md` SCN-CACHE-001, SCN-POL-003, SCN-CMP-006; `docs/adr/0001-cache-backing-store.md`; `implementation-plan.md` §9.2, §24; HDR-7 |
| **Requirements covered** | SEC-003 (tenant-first key), SEC-004 (PII gate before write), SEC-010 (partial: `PROVIDER_NATIVE` is excluded, `DEF-14`); SEC-013 is acknowledged: deletion propagation is a DGE responsibility, and this unit provides `invalidate` only |
| **Components** | `T1.6-PROMPT-CACHE` (`architecture.md` §11.4) |
| **Interfaces / contract impact** | Realizes `lookup`, `write`, `invalidate` of `CacheStore` (INTF-012) for `cache_type = EXACT` only. The `security_context: SecurityContext` member of `CacheLookupRequest` is undefined and is replaced by explicit evidence (HDR-7), a local type decision (`AHD-G8-1`). `CacheEntry`'s non-nullable `write_cost`, `read_cost`, `reuse_probability` cannot be measured honestly (`P1-RB-OBS-19`). `CacheEntry` has no `policy_version` field though `CACHE-001` freshness is by `policy_version` comparison |
| **Dependencies** | P0 Cap 1 (`implementation-plan.md` §9.2); P0 Cap 5 (the runbook's reading of the catalog) |
| **Preconditions** | `PC-1`–`PC-6` |
| **Package / files** | `pipeline/t2_cache/exact_cache/` (`conventions.md` §2.1 has this leaf) |
| **Data / API / event / config impact** | **An in-process reference store only** — the interim path `ADR-0001` Option B and `implementation-plan.md` §24 state. No external store, no persistence, no technology selection, no ADR acceptance. TTL is a parameter (the 24h figure is `PROPOSED DEFAULT — VALIDATE LOCALLY`, never hard-coded as a decision). A per-tenant entry bound is a parameter (TC-8) |
| **Security impact** | Highest of the P1 groups. Tenant isolation is structural: the key is `{tenant_id}:EXACT:{namespace}:{content_hash}:{model_id}:{provider_id}` with `tenant_id` first (`CACHE-001`, §4), partitioned by tenant in the store. A lookup never crosses tenants. No serve without valid authorization **and** freshness evidence. No write without PII-gate evidence; absence ⇒ `DO_NOT_CACHE`. HDR-7 applies in full (§16.2). `model_id`/`provider_id` are explicit opaque strings (`P1-RB-OBS-17`); the core never imports a provider |
| **Observability impact** | Catalog fields: `cache.prompt.hit_rate`, `cache.prompt.miss_rate`, `cache.prompt.tokens_reused` as per-call fields (a rate is an aggregate and cannot be computed per call). `cache.prompt.write_cost`/`read_cost` are not logged (no pricing source in P0) |
| **Composition class** (runbook-local label) | `S-candidate` (catalog: `HYBRID`; SRP revalidation on every hit; resume across a context/workflow-version boundary — EC-125) |
| **Pre-resolved inputs** | Authorization evidence (HDR-7); freshness/`policy_version` evidence; PII-classification evidence; CIS-screening evidence for content from a non-first-party source (`CACHE-001` Poisoning field) |
| **Anticipated human decisions** | `AHD-X-1` (§8.4). `AHD-G8-1` the evidence form and whether HDR-7's scope covers non-authorization governance evidence (freshness, PII, screening) — **mandatory, security-sensitive** — together with the outcome semantics of absent or invalid evidence. `AHD-G8-2` confirmation that "Exact prompt caching" means `CACHE-001` `EXACT` and that `PROVIDER_NATIVE` negotiation (`CACHE-005`; adapter-managed) is out (`P1-RB-OBS-22`); and **what is cached** — a prompt prefix or a model response (`CacheEntry.content` is `any`; `SCN-CACHE-001` serves a cached result with no model call, while `CACHE-001` keys on a prefix hash). `AHD-G8-3` where `policy_version` lives given `CacheEntry` has no such field. `AHD-G8-4` representation of the unmeasurable `CacheEntry` floats and of the required `organization_id`, `version` and `freshness_score`, which have no P1 source. `AHD-G8-5` composition class and any `CE-3` design |
| **Source gaps** | `SOURCE-GAP-EXECPLAN-43` (open), `-29`, `-31`, `-40`; `SOURCE-GAP-CACHESTRAT-01`, `-02`, `-03`, `-04`, `-05`; `SOURCE-GAP-SECURITY-01`, `-03`; `SOURCE-GAP-IRG-02`; `SOURCE-GAP-EVAL-01`; `CORE-GAP-01`; `P1-RB-OBS-06`, `-17`, `-19`, `-21`, `-22` |
| **ADR dependency** | `ADR-0001` (`PROPOSED`): touches this group; non-blocking via its stated interim in-memory path; nothing is selected or accepted. `ADR-0004` interim sink as P0. `ADR-0005` moot (no provider adapter touched) |
| **Blockers** | Unmet `PC`; any unresolved `AHD-G8-*` or `AHD-X-1` (A ends `BLOCKED` until recorded, §8.2) |
| **Downstream impact** | `TECH-010` Semantic Caching and `TECH-012` (P2) build on this key/tenant pattern; deferred `DA-022` (P2-equivalent) |
| **Gate / boundary** | `GROUP-GATE P1.8` — **PROPOSED, NON-OPERATIVE** until adopted at `GE-1.b` |

| Unit | Deliverable and scope | Files / modules | Tests (incl. negative/failure) | Quality / benchmark evidence | Edge cases / scenarios | Definition of done and evidence |
|---|---|---|---|---|---|---|
| **A** | Design note: cite `TECH-009`/`CACHE-001`/INTF-012; fix scope to `EXACT`; state the evidence form and map every HDR-7 condition to a concrete check (§16.2); state the key construction and namespace; state how a cacheable prefix is identified (by P0's `AssembledPrompt` cacheable-prefix region — no heuristic detection of "dynamic content" is invented); state eviction/TTL/bound parameters; state the `policy_version` carrier; classify composition | `pipeline/t2_cache/exact_cache/ExactCacheContract.md` | Schema-conformance review | None | EC-027, EC-028 (EC-029 concerns provider-native TTL, `DEF-14`) | All five `AHD`s stated with options; nothing invented. Evidence: note + Architect assessment (mandatory) |
| **B** | An in-memory `EXACT` cache per the approved note: tenant-partitioned store; `lookup` returns a `CacheLookupResult` with `miss_reason` where applicable; `write` with `IF_ABSENT`; `invalidate`; TTL by parameter; every serve gated on evidence; cache unavailable ⇒ miss and continue (catalog Fallback) | `…/exact_cache/` classes + tests | Hit/miss/expiry; `IF_ABSENT`; invalidate; tenant A never sees tenant B's entry for an identical key suffix (EC-028); a stale `policy_version` ⇒ miss (EC-027); missing/invalid/tenant-mismatched evidence ⇒ no serve and no write; PII evidence absent ⇒ `DO_NOT_CACHE`; per-tenant bound honored; **failure path:** store failure ⇒ miss and continue | None; hits are counted, **no savings figure** | EC-027, EC-028 | Matches A; tests green. Evidence: tests |
| **C** | Per class. `CE-1` minimum: a test-tree consumer using the real P0 `PromptAssembler` output as the prefix source and the real Cap 1 ledger types for any accounting claim. If class `S`: `CE-2`/`CE-3` | `…/exact_cache/integration/` | If A decides responses are cached: a hit short-circuits a stub model call (SCN-CACHE-001) — if only prefixes are cached, SCN-CACHE-001 is recorded as not expressible; resume across a version boundary revalidates (EC-125) if class `S` | None | SCN-CACHE-001, EC-125 | Claimed `CE` level met. Evidence: tests; Reviewer check |
| **D** | One log line per call; `component_id=T1.6-PROMPT-CACHE`; never cache content; tenant id present | Same | Log-format; no content | None | — | One line per call. Evidence: sample |
| **E** | Security tests: HDR-7 conditions (§16.2); tenant-isolation concurrency test (SCN-CMP-006, as expressible); no cross-tenant lookup under interleaved calls | Same | As listed | None | SCN-CMP-006; SEC-003, SEC-004, SEC-010 | All pass. Evidence: tests |
| **F** | Cached-prefix equals original prefix byte for byte on every hit; freshness/authorization conditions of `CACHE-001` hold. `quality-gates.md` §13 adds **no** cache-specific quality rule: it cites `cache-strategy.md`. Candidate dimensions `QG-009`, `QG-010` for the metric side. `QG-007` (Safety) is always mandatory (`quality-gates.md` §26.1 and §6.3 Algorithm A) and is evaluated in addition to any candidate dimension named here. | Same | Equality fixtures; failure path: an expired or stale entry is never returned | **Contract-level only**; hit-rate and cost/latency benefit NOT DEMONSTRATED | — | Checks pass. Evidence: tests |
| **G** | Re-verify SCN-CACHE-001, SCN-POL-003, SCN-CMP-006 live; implement what is expressible | Same | Per scenario | — | As listed | Tested or recorded. Evidence: report |
| **H** | Fail-open to a miss verified end to end; no stale serve; may close verification-only | Same | Covered by B/C/E | — | — | Evidence: report |

---

### 14.9 Group 9 — `EXE-P1.9` `TECH-002` Query Compression

| Field | Value |
|---|---|
| **Class** | One technique with `A`–`H`. Realization expected to be contract-complete and behavior-minimal (`D0` precedent) unless A grounds a rule |
| **Objective** | Compress the user's request while preserving the mandatory preservation list, retaining the original for audit and fallback, and skipping terse queries |
| **Sources** | `optimization-catalog.md` `TECH-002`; `architecture.md` §12.1, §23; PS §6.16; `conventions.md` §6.1, §20.2, §24.1; `edge-cases.md` EC-052, EC-053; `scenario-matrix.md` SCN-OPT-005, SCN-QUAL-002; `implementation-plan.md` §9.2; HDR-5, HDR-6 |
| **Requirements covered** | SEC-005 (preserve security-relevant constraints); the preservation list (intent, constraints, entities, numbers, dates, exceptions, required output format, safety/security requirements) |
| **Components** | `T2.1-QUERY-COMPRESSOR` |
| **Interfaces / contract impact** | Referenced by the catalog as `OptimizationModule` (INTF-003); P0 precedent realizes a concrete class and discloses the partial realization (TC-11). No interface for the compressor is defined beyond that |
| **Dependencies** | P0 Cap 5 |
| **Preconditions** | `PC-1`–`PC-6` |
| **Package / files** | No exact `conventions.md` §2.1 leaf (`P1-RB-OBS-10`); A proposes, the Architect confirms |
| **Data / API / event / config impact** | Default. The "terse query" threshold is a **parameter**; absent ⇒ conservative (no compression) |
| **Security impact** | The preservation list is enforced by a deterministic check: every preserved item (supplied entities, numbers, dates, constraints, format, safety/security requirements) must appear verbatim in the compressed output, or the original is used (EC-052). A compressed query inherits the source's sensitivity classification |
| **Observability impact** | Catalog fields: `tokens.query_raw`, `tokens.query_compressed`, `tokens.query_removed`. `query_compressor.fidelity_score` is not logged: embedding similarity is unavailable (`P1-RB-OBS-07`) and a deterministic preservation check is a different measure |
| **Composition class** (runbook-local label) | `T` (catalog: `SYNC`; no cross-execution state) |
| **Pre-resolved inputs** | Intent (HDR-5) and entity information (HDR-6): both are catalog Prerequisites and are required for the preservation list; absent ⇒ not processed |
| **Anticipated human decisions** | `AHD-G9-1` local forms of the intent/entity inputs. `AHD-G9-2` whether any filler/politeness removal rule is source-grounded; if none, `D0` (identity transform, full contract) applies (`P1-RB-OBS-20`) |
| **Source gaps** | `SOURCE-GAP-EXECPLAN-41`, `-42`, `-29`, `-31`, `-40`; `SOURCE-GAP-EVAL-01`; `P1-RB-OBS-07`, `-10`, `-20`, `-24`. Analogy (runbook-local; not carried gaps): `SOURCE-GAP-EXECPLAN-21` to `-26` for the Sanitizer's undefined transforms |
| **ADR dependency** | `ADR-0005` moot while no model-based compression is built (`DEF-13`) |
| **Blockers** | Unmet `PC`; an unresolved `AHD` (A ends `BLOCKED` until recorded, §8.2) |
| **Downstream impact** | None in this wave |
| **Gate / boundary** | `GROUP-GATE P1.9` — **PROPOSED, NON-OPERATIVE** until adopted at `GE-1.b` |

| Unit | Deliverable and scope | Files / modules | Tests (incl. negative/failure) | Quality / benchmark evidence | Edge cases / scenarios | Definition of done and evidence |
|---|---|---|---|---|---|---|
| **A** | Design note: cite `TECH-002`/PS §6.16; state the local forms of the pre-resolved inputs; decide `D0` versus a grounded rule; state the preservation check and the terse-query skip; state the placement | Per A | Schema-conformance review | None | EC-052, EC-053 | Both `AHD`s stated; no invented transform. Evidence: note + Architect assessment |
| **B** | A compressor class per the approved note: skip when terse (parameter) or when inputs absent; apply the approved transform (or the `D0` identity); run the preservation check; on any preservation failure or internal failure return the original; always return the original alongside | Per A | Terse query skipped (EC-053); preservation-list violation ⇒ original used (EC-052); inputs absent ⇒ not processed; original always retained; **failure path:** forced internal failure returns the original with the fallback marker | None; under `D0` no token reduction is claimed | EC-052, EC-053 | Matches A; tests green. Evidence: tests |
| **C** | `CE-1`: a test-tree downstream consumer takes the compressed or original query; the real `PromptAssembler` receives it as the volatile-suffix user input | Test tree | The real assembler accepts either; ordering unaffected | None | — | `CE-1` met. Evidence: tests |
| **D** | One log line per call; `component_id=T2.1-QUERY-COMPRESSOR`; **never the query text** | Same | Log-format; no text in the line | None | — | One line per call. Evidence: sample |
| **E** | Security tests per §16 | Same | A security requirement in the query survives or the original is used; classification not reset; blank `tenant_id` rejected; no cross-call state | None | SEC-005 | All pass. Evidence: tests |
| **F** | Deterministic fixtures for the preservation list; candidate dimensions `QG-001`, `QG-004`, `QG-006`; embedding similarity is not available and is not substituted. `QG-007` (Safety) is always mandatory (`quality-gates.md` §26.1 and §6.3 Algorithm A) and is evaluated in addition to any candidate dimension named here. | Same | Preservation fixtures; failure path: a fixture dropping a constraint falls back | **Contract-level only**; the 30–60% figure is a validation target | `quality-gates.md` §13 | Checks pass. Evidence: tests |
| **G** | Re-verify SCN-OPT-005 and SCN-QUAL-002 live. SCN-OPT-005's cost-of-optimization gate is `OI-002` (unbuilt); only the proactive terse-skip is expressible. SCN-QUAL-002's quality gate is `QualityValidator` (unbuilt); the in-unit preservation check is the contract-level analogue | Same | Per scenario as expressible | — | SCN-OPT-005, SCN-QUAL-002 | Each tested or recorded as partially expressible with the reason. Evidence: report |
| **H** | Original-query fallback verified end to end; may close verification-only | Same | Covered by B/C | — | — | Evidence: report |

---

### 14.10 Group 10 — `EXE-P1.10` `TECH-017` Output Schema Control

| Field | Value |
|---|---|
| **Class** | One technique with `A`–`H`. **Delta-determination required at A.** Continues the P0 narrowing (HDR-9) |
| **Objective** | Increment over the P0 `OutputController` schema substrate, within HDR-9 and HDR-10: whole-response schema enforcement against a **pre-resolved** schema, a typed non-compliance result that lets the caller drive fallback or re-prompt, and preservation of authorization/audit fields |
| **Sources** | `optimization-catalog.md` `TECH-017`; `architecture.md` §12.3, §23; `interfaces.md` §17 (INTF-029); `conventions.md` §6.1, §24.2; `edge-cases.md` EC-050; `scenario-matrix.md` SCN-CMP-068 (exercised only); `control_plane/output_controls/OutputControlsContract.md`; HDR-2, HDR-5, HDR-9, HDR-10 |
| **Requirements covered** | The SEC-006 principle applied to output (catalog Security field: schema enforcement must not strip a field required for authorization or audit); HDR-2 |
| **Components** | Output Schema Selector (`architecture.md` §12.3). **No canonical component ID exists** (`P1-RB-OBS-09`); P0 used `OUTPUT-CONTROLLER` |
| **Interfaces / contract impact** | Builds on the P0 `output_controls` types. INTF-029 `QualityValidator` is not realized. Intent-keyed selection is **not** built (`SOURCE-GAP-EXECPLAN-37`, HDR-9). P0 recorded that `ValidatedOutput` discards parsed `fields()` as an open item; A re-checks its current state |
| **Dependencies** | P0 Cap 6 |
| **Preconditions** | `PC-1`–`PC-6` |
| **Package / files** | `control_plane/output_controls/` (existing top-level package) — A confirms; design note beside it |
| **Data / API / event / config impact** | Default. The schema is a pre-resolved parameter in the P0 form (required-field and type-check list, `HD-CG-P0.6-05`); full JSON Schema is not introduced |
| **Security impact** | **HDR-2** (source-confirmed): `SecurityClassification` creates no blanket exemption from output-token limits, and the P1 design must define how classification affects safe semantic/boundary-aware truncation, "not implemented now" (`SOURCE-GAP-EXECPLAN-39`; with group 11). **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**: this runbook extends that to schema stripping and projection; HDR-2 itself covers truncation only. A schema projection never removes a field required for authorization or audit. Failure of validation is never a silent pass |
| **Observability impact** | Catalog fields as log fields: `output.tokens_raw`, `output.tokens_schema_constrained`; per-call compliance boolean (the catalog's `output.schema_compliance_rate` is an aggregate and cannot be computed per call) |
| **Composition class** (runbook-local label) | `T` (catalog: `SYNC`, no cross-request state) |
| **Pre-resolved inputs** | The schema (HDR-9: whole-response control and a pre-resolved schema; no intent-keyed selection invented); a pre-resolved intent (HDR-5), which the catalog Prerequisites for `TECH-017` name, with its local form decided at A (`AHD-G10-2`) |
| **Anticipated human decisions** | `AHD-G10-1` **the delta**: if A shows nothing buildable remains within HDR-9/HDR-10, the human decides whether B–H close `NOT APPLICABLE` (no commits) or the group is deferred; the AI may not decide this. `AHD-G10-2` the local form of any intent input. `AHD-G10-3` how classification affects schema projection (a runbook-local extension of HDR-2, which covers truncation only) |
| **Source gaps** | `SOURCE-GAP-EXECPLAN-37`, `-38`, `-39` (all open), `-41`, `-29`, `-31`, `-40`; `SOURCE-GAP-EVAL-01`; `SOURCE-GAP-QUALGATE-01`, `-02`; `P1-RB-OBS-09`, `-10`, `-23`, `-24` |
| **ADR dependency** | None. **No ADR is created for semantic-boundary truncation** (HDR-10) |
| **Blockers** | Unmet `PC`; any unresolved `AHD-G10-*` (A ends `BLOCKED` until recorded, §8.2) |
| **Downstream impact** | Group 11; deferred extension `E-10` (`DA-020`) |
| **Gate / boundary** | `GROUP-GATE P1.10` — **PROPOSED, NON-OPERATIVE** until adopted at `GE-1.b` |

| Unit | Deliverable and scope | Files / modules | Tests (incl. negative/failure) | Quality / benchmark evidence | Edge cases / scenarios | Definition of done and evidence |
|---|---|---|---|---|---|---|
| **A** | Design note: re-read the committed P0 `output_controls` code and `OutputControlsContract.md`; produce a **delta analysis** — what `TECH-017` requires that the P0 substrate does not already do, restricted to what HDR-9/HDR-10 permit; define how classification affects projection (a runbook-local extension of HDR-2); state the typed non-compliance result | `output_controls/` design note | Schema-conformance review | None | EC-050 | Delta analysis complete and honest (an empty delta is a valid finding, but it raises `AHD-G10-1`, so A ends `BLOCKED` until the human decides, §8.2); `AHD`s stated. Evidence: note + Architect assessment |
| **B** | If A raised `AHD-G10-1` (or any other `AHD-G10-*`), requires its recorded decision (A ends `BLOCKED` until it exists, §8.2). Then the approved delta: indicatively, a schema-constrained projection that preserves authorization/audit fields, plus a typed non-compliance outcome; no provider call, no re-prompt, no selector | `output_controls/` | Projection keeps required and audit fields; non-compliance reported, never passed as valid; classification rule per A; **failure path:** malformed or unparsable output is rejected, never silently passed | None | EC-050 | Matches the approved delta. Evidence: tests |
| **C** | `CE-1`: composes with the P0 `OutputController` length enforcement in schema-then-length order (catalog composition, stages 21→22) using the real P0 class, not a stub | Test tree | Shape-then-size ordering holds; a schema-compliant output is not altered by the length stage within budget | None | SCN-CMP-068 (as expressible) | `CE-1` met with real P0 code. Evidence: tests |
| **D** | One log line per call carrying the two catalog fields and the compliance boolean; component identification per `P1-RB-OBS-09`; no response content | Same | Log-format; no content | None | — | One line per call. Evidence: sample |
| **E** | Security tests per §16 and the classification rule A defines | Same | An authorization/audit field is never stripped; classification rule honored; blank `tenant_id` rejected; no cross-call state | None | HDR-2 (truncation only) | All pass. Evidence: tests |
| **F** | Deterministic fixtures; `QG-005` is "Deterministic only" with "Evidence Required: the declared output schema itself" (`quality-gates.md`); candidate `QG-001`. `QG-007` (Safety) is always mandatory (`quality-gates.md` §26.1 and §6.3 Algorithm A) and is evaluated in addition to any candidate dimension named here. | Same | Compliance fixtures | **Contract-level only**; the 40–70% output-reduction figure is a validation target | — | Checks pass. Evidence: tests |
| **G** | Re-verify SCN-CMP-068 live: it is a compound output-length-forecasting scenario that exercises schema enforcement only as part of a failed-over model; record what a P1 BUILD surface can and cannot express | Same | As expressible | — | SCN-CMP-068; EC-050 | Recorded honestly. Evidence: report |
| **H** | Non-compliance is never a silent pass; may close verification-only | Same | Covered by B/E | — | — | Evidence: report |

---

### 14.11 Group 11 — `EXE-P1.11` `TECH-018` Output Length Control

| Field | Value |
|---|---|
| **Class** | One technique with `A`–`H`. **Delta-determination required at A.** Continues the P0 narrowing (HDR-9, HDR-10) |
| **Objective** | Increment over the P0 whole-response truncation against `BudgetConstraints.maxOutputTokens`, within HDR-9 and HDR-10: marked truncation, a distinguishable truncation status, and a fallback that removes the length constraint when the quality gate fails — **without** any semantic-boundary algorithm |
| **Sources** | `optimization-catalog.md` `TECH-018`; `architecture.md` §12.4, §19.3, §23; `agent-optimization.md` AR-003; `conventions.md` §6.1, §24.1; `edge-cases.md` EC-051; `scenario-matrix.md` SCN-CMP-068; `control_plane/output_controls/OutputControlsContract.md`; HDR-2, HDR-9, HDR-10 |
| **Requirements covered** | EC-051 is **acknowledged, not remediated** (HDR-10); HDR-2 |
| **Components** | Output Length Controller (`architecture.md` §12.4). No canonical component ID (`P1-RB-OBS-09`) |
| **Interfaces / contract impact** | Builds on the P0 `output_controls` types. The catalog Prerequisites name AR-003, intent classification and a field-level budget policy. Of these, HDR-5 narrows intent classification to a pre-resolved intent, and HDR-9 declines field-level budgets and intent-keyed selection (`SOURCE-GAP-EXECPLAN-37`/`-38`). **HDR-9 does not name AR-003**, which stays an authoritative catalog prerequisite of `TECH-018`. This runbook's treatment of it as non-operative in this wave (AR-003's per-output-type policy table resembles the intent-keyed mechanism HDR-9 declines) is a **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** and **[HUMAN DECISION REQUIRED]** (`GE-1.k`); the prerequisite is not eliminated, and no ADR or contract is created for it |
| **Dependencies** | Group 10 (the runbook's reading of the catalog composition note); P0 Cap 6 (`implementation-plan.md` §9.2). Catalog prerequisite AR-003 (Output Budget Forecasting): an authoritative `TECH-018` prerequisite that is not built in this wave under the runbook's proposal; its treatment is **[HUMAN DECISION REQUIRED]** (`GE-1.k`), and HDR-9 does not name it |
| **Preconditions** | `PC-1`–`PC-6`; `GROUP-GATE P1.10` approved (PROPOSED Gate model, §11.2) |
| **Package / files** | `control_plane/output_controls/` — A confirms |
| **Data / API / event / config impact** | Default |
| **Security impact** | **No truncation algorithm may be invented** (HDR-10). **HDR-2:** the design must state explicitly how `SecurityClassification` affects safe semantic/boundary-aware truncation (not implemented now; HDR-10 declines semantic-boundary truncation this wave); classification is not a blanket exemption. A security-classified marker is never silently lost: where it is lost to truncation, only through the logged, `truncated=true`-marked path (the P0 `OutputControllerSecurityTest` standard) |
| **Observability impact** | Catalog fields as log fields where measurable: `output.tokens_target` (the `maxOutputTokens` budget), `output.tokens_actual`, `output.truncations`. `output.completeness_score`, `output.expansions` are not logged (no source defines the measure; controlled expansion needs a model call — `DEF-13`) |
| **Composition class** (runbook-local label) | `T` |
| **Pre-resolved inputs** | The budget (`BudgetConstraints.maxOutputTokens`); no forecast (AR-003 is a catalog-named prerequisite that this runbook proposes not to use in this wave: `GE-1.k`); a pre-resolved intent (HDR-5 covers `TECH-018`; its catalog Prerequisites name intent classification), with its local form decided at A |
| **Anticipated human decisions** | `AHD-G11-1` **the delta** (as `AHD-G10-1`). `AHD-G11-2` the classification-effect rule (HDR-2) — whether HDR-2's design duty reaches the raw-token truncation this wave delivers, given HDR-10, is **[HUMAN DECISION REQUIRED]** (`GE-1.n`) |
| **Source gaps** | `SOURCE-GAP-EXECPLAN-37`, `-38`, `-39` (all open), `-41`, `-29`, `-31`, `-40`; `SOURCE-GAP-EVAL-01`; `P1-RB-OBS-09`, `-10`, `-23`, `-24` |
| **ADR dependency** | None. No ADR is created for truncation (HDR-10) |
| **Blockers** | Unmet `PC`; any unresolved `AHD-G11-*` (A ends `BLOCKED` until recorded, §8.2). The unmet catalog prerequisite AR-003 is recorded here; its treatment awaits **[HUMAN DECISION REQUIRED]** `GE-1.k` and is not resolved by this runbook |
| **Downstream impact** | Deferred extension `E-11` (`DA-020`) |
| **Gate / boundary** | `GROUP-GATE P1.11` — **PROPOSED, NON-OPERATIVE** until adopted at `GE-1.b` |

| Unit | Deliverable and scope | Files / modules | Tests (incl. negative/failure) | Quality / benchmark evidence | Edge cases / scenarios | Definition of done and evidence |
|---|---|---|---|---|---|---|
| **A** | Design note: re-read the committed P0 length enforcement and `OutputControlsContract.md`; produce a **delta analysis** limited to what HDR-9/HDR-10 permit; define the classification effect (HDR-2); state what EC-051 coverage is and is not claimed | `output_controls/` design note | Schema-conformance review | None | EC-051 | Delta analysis honest (empty is valid, but it raises `AHD-G11-1`, so A ends `BLOCKED` until the human decides, §8.2); `AHD`s stated. Evidence: note + Architect assessment |
| **B** | If A raised `AHD-G11-1` (or any other `AHD-G11-*`), requires its recorded decision (A ends `BLOCKED` until it exists, §8.2). Then the approved delta, with raw-token-boundary truncation only (no semantic boundary), marked and logged; no expansion; no model call | `output_controls/` | Marked truncation status distinguishable from a complete output; budget absent ⇒ no truncation; non-positive budget handled as P0 does; **failure path:** forced internal failure returns the untruncated output with the fallback marker (catalog Fallback: remove the constraint) | None | EC-051 (acknowledged only) | Matches the approved delta. Evidence: tests |
| **C** | `CE-1` with the real P0 `OutputController` and group 10: schema-then-length order end to end | Test tree | Shape-then-size order | None | SCN-CMP-068 (as expressible) | `CE-1` met with real code. Evidence: tests |
| **D** | One log line per call; no content | Same | Log-format | None | — | One line per call. Evidence: sample |
| **E** | Security tests per §16 and the classification rule A defines (HDR-2) | Same | The P0 `OutputControllerSecurityTest` standard re-applied: a classified marker survives verbatim when it fits, and is lost only through the marked, logged path; never silent | None | HDR-2 | All pass. Evidence: tests |
| **F** | Deterministic fixtures; candidate dimensions `QG-002`, `QG-005`. Completeness is **not** scored (no source defines the measure). `QG-007` (Safety) is always mandatory (`quality-gates.md` §26.1 and §6.3 Algorithm A) and is evaluated in addition to any candidate dimension named here. | Same | Fixtures; failure path: a truncation is always flagged | **Contract-level only**; the 40–70% figure is a validation target | — | Checks pass. Evidence: tests |
| **G** | Re-verify SCN-CMP-068 live; record that EC-051's mid-statement truncation is **not** remediated (HDR-10) and what is expressible | Same | As expressible | — | SCN-CMP-068; EC-051 | Recorded honestly. Evidence: report |
| **H** | No silent loss; fallback removes the constraint; may close verification-only | Same | Covered by B/E | — | — | Evidence: report |

---

## 15. P1 Validation / Promotion Model

### 15.1 Six stages (the human's five plus BENCHMARK), kept distinct

`implementation-plan.md` separates the **build axis** (P0→P5: in what order a capability is constructed) from the **rollout/maturity axis** (how a built capability matures). A built P1 item still passes through every rollout phase. The stages below are those axes laid out for P1.

| Stage | Source mapping | What it needs | Substrate today | Status under this runbook |
|---|---|---|---|---|
| **BUILD** | Build axis; `conventions.md` §25 | The technique implemented, contract-level and fixture-level tests green, a Group Gate approved (PROPOSED Gate model) | Exists | **The only stage `EXE-P1` units deliver** |
| **BENCHMARK** (offline validation) | Maturity Level 1 EXPERIMENTAL "Local benchmark; offline validation" (`conventions.md` §20.3); rollout PHASE 2 (`architecture.md` §34); validation matrix (§32.3) | A baseline run and an optimized run compared on a corpus | **Does not exist.** Capability 2 realizes `run_baseline()` only; `run_optimized()`, `compare()`, `report_regression()` are undeclared (HQ-3/HQ-4); live Path A measurement is NOT DEMONSTRATED (`execution-plan.md` §18.10) | **BLOCKED** (`DEF-16`, `P1-RB-OBS-15`) |
| **SHADOW** | Maturity Level 2; `EL-001` (`eval.md` §7); PHASE 1 OBSERVE | `EL-001`, which `eval.md` §7's correction note says "stays deferred until an optimized execution path exists" | No | **BLOCKED** (`DEF-17`) |
| **CONTROLLED ROLLOUT** | Maturity Level 3 (named CONTROLLED PILOT in `conventions.md` §20.3); `EL-002` (`eval.md` §8); PHASE 3 | `EL-001` evidence; `EL-005` for automatic rollback | No | **BLOCKED** (`DEF-17`) |
| **A/B** | `EL-003` (`eval.md` §9) | Optional: "no source requires an A/B test for every optimization" (`eval.md` §6) | No | **BLOCKED** (`DEF-17`) |
| **DEFAULT-ENABLE** | Maturity Level 4 PRODUCTION; PHASE 4; `architecture.md` §36: "Each P1/P2/P3 feature must pass the validation matrix before being enabled by default" | Levels 1 and 2 passed first (`conventions.md` §20.3: "No technique may reach PRODUCTION (Level 4) without passing Levels 1 and 2") | No | **BLOCKED** (`DEF-17`) |

BENCHMARK is not in the stage list the human gave, but the maturity model (`conventions.md` §20.3: Level 1 EXPERIMENTAL before Level 2 SHADOW) places it between BUILD and SHADOW, so it is shown rather than skipped. The rollout phases of `architecture.md` §34 order differently (PHASE 1 OBSERVE, in shadow mode, before PHASE 2 BENCHMARK); this runbook does not reconcile the two orderings and does not rely on either.

### 15.2 HDR-11 and `SOURCE-GAP-EVAL-01`, stated precisely

- `RegressionReport` is undefined in `interfaces.md` §18 (`SOURCE-GAP-EVAL-01`). **No schema is created** by any P1 unit and none is created in this runbook.
- HDR-11 decides that P1 items "may proceed through build/Shadow/A-B without a `RegressionReport` schema" and that the `EL-002`/`EL-004` structured path "is not represented as complete" (`execution-plan.md` §19.1). That is all HDR-11 decides.
- Separately, and as a finding of this runbook rather than part of HDR-11: Shadow cannot actually be executed today, because no optimized execution path exists (`eval.md` §7 correction note: `EL-001` stays deferred until one exists). That A/B is blocked on the same ground is the runbook's inference.
- It does **not** substitute for `run_optimized()`/`compare()`, which are what BENCHMARK actually lacks (`DEF-16`). HDR-11 does not lift that block.
- HDR-11 says "the `EL-002`/`EL-004` structured path is not represented as complete". `report_regression()` stays undeclared.
- `SOURCE-GAP-EVAL-02` to `-05` (sample size, significance default, corpus cadence, `EL-002` scenario coverage) stay open and non-blocking; they bite at BENCHMARK and beyond, not at BUILD.

### 15.3 The per-optimization checkpoint (`quality-gates.md` §3.1)

Every optimization application needs its own quality checkpoint before its result is admitted downstream. Batch validation after a chain (`O1 → O2 → O3 → Q`) is prohibited. P1 BUILD does not build `QualityValidator` (INTF-029). It does two things:

1. Each technique's F-row proves the technique's output can be checked against the applicable `QG-NNN`/`QO-001` conditions at fixture level.
2. Chain harnesses for `S`-class groups (§17) place a **checkpoint double** between hops, so a hop's output reaches the next hop only if the double returns `ALLOW`. The double validates nothing about quality; it fixes the `O1 → Q1 → O2 → Q2` structure of the test.

Neither is a claim that production chains are validated per optimization. That claim needs the composition layer (`DEF-12`).

### 15.4 What may and may not be said

| Statement | Allowed? |
|---|---|
| "`TECH-NNN` is built (BUILD complete; Group Gate P1.g approved — PROPOSED Gate model)" | Yes, once true |
| "Contract-level and fixture-level quality checks pass" | Yes, with those words |
| "`TECH-NNN` is validated" / "benchmarked" / "shadow-tested" / "in pilot" / "default-enabled" | **No** — never from a P1 unit |
| Any token, cost, or savings figure | **No** unless from a `verified = true` ledger entry; P1 BUILD supplies none (P1-R15) |
| A research percentage as an expected result (30–60%, 44.1%, 40–70%, 88%, 20–60%, 5–40%) | **No.** Each is a validation target (root rule 7) |
| "Integrated with CVM/CIG/CEC/SRP/CIS/DGE/TMG" | **No.** At most "conforms to the INTF contract under a test double" (§17) |
| "Maturity Level 1 or higher" | **No** |

### 15.5 Statements every Group Gate report must contain verbatim (PROPOSED Gate model)

```text
Maturity Level: 0 (unchanged). BUILD only.
Local benchmark: NOT DEMONSTRATED — blocked (DEF-16).
Shadow / controlled rollout / A-B / default-enable: NOT PERFORMED — blocked (DEF-17).
Production composition: NOT DEMONSTRATED (SOURCE-GAP-EXECPLAN-40).
Savings: none claimed.
```

These are modelled on the wording `execution-plan.md` §18.10 required of Gate P0.2 (only its "NOT DEMONSTRATED" and no-savings statements are matched).

---

## 16. P1 Security / Tenant-Isolation Rules

### 16.1 Rules that bind every P1 unit

| ID | Rule | Basis |
|---|---|---|
| `S-1` | `tenant_id` is an explicit parameter of every technique call and is validated (TC-1). Every key, store, log line and cost record is scoped by it first | Root rule 4; `conventions.md` §13.2 (names cache entries, memory, cost, events and policy objects; extension to stores and log lines is a derivation from root rule 4, **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**; §17.2 requires `tenant_id` on log entries but not as the first namespace component) |
| `S-2` | Techniques are stateless across calls; the only P1 store is group 8's, and it is partitioned by tenant with `tenant_id` the first key component | TC-2; SEC-003 |
| `S-3` | No cross-tenant dedup, prune, compression, cache lookup, or cost blend, under any condition. Limit, stated in every Group Gate report (PROPOSED model): a technique cannot detect a mixed-tenant `ContextItem` list passed under one `tenant_id` (`P1-RB-OBS-11`); input isolation is the caller's contract | Root rule 4; `conventions.md` §13.2 (names cache entries, memory, cost, events and policy objects; extension to dedup, prune and compression is a derivation from root rule 4) |
| `S-4` | Security-classified content (as mapped by `AHD-X-2`, TC-5) is never pruned, compressed away or deduplicated out by a technique (root rule 6); holding it also unmodified and unreordered is a conservative reading (**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**); truncation by output length control is the open case (HDR-2 gives no blanket exemption and leaves safe truncation to the future design; group 11, `AHD-G11-2`, `GE-1.n`; the marked-and-logged standard is `EC-050`'s and the P0 test's, not HDR-2's) | Root rule 6; SEC-001 |
| `S-5` | A missing classification is rejected at construction (group 1) and never defaulted. A DGE `UNKNOWN` sensitivity result (`SensitivityClassificationResult`, `interfaces.md` §43) is treated as sensitive. `ContextItem`'s own `level` enum has no `UNKNOWN` | SEC-012; `conventions.md` §2.2 |
| `S-6` | Optimization failure fails open to the original; evidence failure fails closed to non-admission. The two are never conflated | Root rule 2; `conventions.md` §16.2 |
| `S-7` | Governance decisions are independent of optimization and ROI signals: cost-efficiency or `WITHIN_BUDGET` never substitutes for, or implies, an authorization check | `architecture.md` §47 invariant; `conventions.md` §2.2 |
| `S-8` | No log line, event or error carries item content, query text, tool output, response text, cache content, or credentials | `conventions.md` §5.5 (sensitive fields and credentials never in logs) and §13.3 (`PIIClassifier` before logging); root rule 6 and SEC-001 for instruction content. `conventions.md` §17.2 lists required log fields and prohibits no content. The broader "no content" rule is the P0 `PromptAssembler`/`OutputController` precedent (**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**) |
| `S-9` | Externally-sourced content is untrusted until screened. Proposed default, pending `AHD-X-1`: absent screening evidence ⇒ the technique does not process it | SEC-016; `conventions.md` §2.2. **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**: `conventions.md` §13.10 says a screening failure is fail-closed (reject or quarantine), so the non-processing default is not yet confirmed |
| `S-10` | Work per call is bounded by request-supplied parameters; an adversarial input cannot drive unbounded work | `EC-077` row; TC-8 |
| `S-11` | No technique imports a provider, model, framework, MCP library or embedding model | Root rule 1; TC-6 |
| `S-12` | A deferred sub-agent path must never replay full conversation history (relevant to the deferred `DA-009`; recorded so it is not lost) | Root rule 8; `conventions.md` §12.4 |

### 16.2 HDR-7 — binding on groups 7 and 8, verbatim

> "authorization/security evidence must be explicit; absence of required evidence is not treated as authorized; invalid, unavailable, or ambiguous evidence must fail closed; narrowing the interface must NEVER turn an authorization check into a no-op; tenant isolation must remain preserved; no caller-supplied boolean may be treated as trustworthy merely because the value exists; the future unit contract must state what constitutes acceptable pre-established evidence without inventing an authentication system."

(`execution-plan.md` §19.1.) `SOURCE-GAP-EXECPLAN-43` stays open; the full `SecurityContext`/`AuthorizationContext` models are not defined.

| HDR-7 clause | What the unit's Sub-phase A must define (the runbook's elaboration of each clause — **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**) | The test that proves it (Sub-phase E; runbook proposal) |
|---|---|---|
| Evidence must be explicit | A typed evidence parameter on every call that needs it (runbook proposal for the form: no ambient default, no thread-local, no static) | A call without the parameter does not compile or is rejected |
| Absence is not authorized | A distinct "absent" state | Absent evidence ⇒ `NOT_PROCESSED`/no serve; never a pass |
| Invalid / unavailable / ambiguous fails closed | Named invalid, unavailable and ambiguous states, each mapped to denial | One test per state |
| Narrowing never makes the check a no-op | The check is on the only path to the guarded action | A mutation-style test: removing or short-circuiting the check turns a test red |
| Tenant isolation preserved | Evidence is bound to a `tenant_id`; a mismatch with the call's tenant denies | Evidence for tenant B presented on a tenant-A call is denied |
| No trust in a bare boolean | HDR-7 says only that no caller-supplied boolean is trustworthy merely because it exists. Runbook proposal for the form: evidence is a structured value, bound to tenant, request, and the specific resource/action scope (cache namespace or `tool_id`), not a free-standing flag | A bare `true`, or evidence for a different scope, is denied |
| State what counts as acceptable evidence, without an authentication system | The definition itself, human-approved (`AHD-G7-1`, `AHD-G8-1`). It states that the unit consumes the result of an **upstream** decision and never authenticates or authorizes by itself | The human approval of A |

**Minimum properties** this runbook proposes that any definition satisfy (derived from the clauses above so that A cannot define the check away; they are the runbook's proposals, not HDR-7 text, and the human-approved definition at `AHD-G7-1`/`AHD-G8-1` governs): structured, not boolean; bound to tenant and request and scope; distinct absent/invalid/unavailable/ambiguous states; no constructor or default that yields "authorized"; expiry or freshness if the shape carries it; no authority of its own. The already-defined `AuthenticationContext` and `AuthorizationDecision` (`interfaces.md` §21.1–§21.2) are to be **considered first** so that nothing is invented where a defined shape exists. They are not asserted equivalent to the undefined `SecurityContext`/`AuthorizationContext` (`P1-RB-OBS-21`).

### 16.3 Evidence beyond authorization

CIS-screening, tier/eligibility, freshness and PII-classification evidence are not covered by HDR-7's text, which names authorization/security evidence for `TECH-009`/`TECH-011`. Their treatment follows `P1-RB-OBS-06`: absence ⇒ not processed. Each affected group's A confirms that reading with the human; none assumes HDR-7 reaches it.

---

## 17. P1 Composition / Integration-Evidence Rules

### 17.1 The three levels (runbook-local planning labels)

`CE-1`, `CE-2`, `CE-3`, and the class labels `S`, `T` and `S-candidate` (§17.2) are **runbook-local, non-authoritative planning labels**. HDR-12 (`execution-plan.md` §19.1) decides only the following: the P0 stub-test precedent suffices "for a transform/function over already-produced typed inputs"; `TECH-003`/`TECH-020` "require stronger composition evidence and must not claim genuine integration from a trivial stub alone"; and the composition root "is not built automatically now, **unless an approved P1 unit explicitly owns that work**" (emphasis as in the plan). The three levels below are this runbook's reading of how "stronger composition evidence" could be made concrete; the human confirms or replaces them (`AHD-G3-4`).

| Level | Definition | Sufficient for |
|---|---|---|
| `CE-1` Typed stub integration | The P0 precedent: a test-tree stub consumer that takes the unit's public output as a typed input. Real P0 classes are used wherever they exist | A technique that is a transform or function over already-produced typed inputs |
| `CE-2` Real-chain composition | A test-only harness composes the **real implementations of every stage in the technique's chain that exists**, hop output feeding the next, with a checkpoint double between hops (§15.3) and the partial-failure semantics the technique's sources state | The composition/ordering part of a technique whose semantics span stages |
| `CE-3` Stateful protocol conformance | A test-tree **test double** that implements the defined contracts of the live-state components the technique names (CVM INTF-051, CIG INTF-055, CEC INTF-056, SRP INTF-060) faithfully enough to exercise the version, tier, expansion and freshness protocols | A technique whose authoritative semantics depend on live, mutating, cross-stage state |

### 17.2 Classification

| Group | Technique | Class (runbook-local) | Required evidence | Basis |
|---|---|---|---|---|
| 1 | Foundation | n/a | none | No behavior |
| 2 | `TECH-004` | `S-candidate` | `CE-1` if A justifies `T`; otherwise `CE-2` + `CE-3` | Catalog State Dependencies: increments `context_version`; stage outcomes independent (SCN-OPT-003) |
| 3 | `TECH-003` | **`S`** | `CE-2` + `CE-3` | **HDR-12 names it** |
| 4 | `TECH-007` | `S-candidate` | as group 2 | Catalog: depends on `context_version`; EC-084, EC-170 |
| 5 | `TECH-020` | **`S`** | `CE-2` + `CE-3` | **HDR-12 names it** |
| 6 | `TECH-005` | `T` | `CE-1` | Catalog: `SYNC`, no cross-request state |
| 7 | `TECH-011` | `T` | `CE-1` | Catalog: `SYNC`, no cached state |
| 8 | `TECH-009` | `S-candidate` | as group 2 | Catalog: `HYBRID`; SRP revalidation on every hit; EC-125 |
| 9 | `TECH-002` | `T` | `CE-1` | Catalog: `SYNC`, no cross-execution state |
| 10 | `TECH-017` | `T` | `CE-1` (with real P0 code) | Catalog: `SYNC` |
| 11 | `TECH-018` | `T` | `CE-1` (with real P0 code) | Catalog: `SYNC`/`HYBRID` |

HDR-12 names only `TECH-003` and `TECH-020`; the labels `S`, `T` and `S-candidate` are runbook-local. The `S-candidate` rows are this runbook's reading of the catalog's State Dependencies fields. They are proposals for the Reviewer to challenge, not decisions. An `S-candidate` that A does not justify as `T` **defaults to `S`**, the conservative direction. That default is this runbook's proposal, not part of HDR-12.

### 17.3 Rules for `CE-2` and `CE-3`

1. The chain harness and the `CE-3` doubles live in the **test tree only**, never in `src/main`. The first group whose class is `S` owns the shared harness (group 2's `EXE-P1.2.C` if A classifies it `S`, otherwise group 3's `EXE-P1.3.C`); later `S` groups reuse and extend it in the unit that needs the extension. They do not fork it.
2. A double implements **only** operations and schemas the corpus defines (`interfaces.md` §42). It adds no behavior the contract does not state. Its class name carries `TestDouble`, and its Javadoc states exactly what it models and what it does not.
3. The double is **not** CVM, CIG, CEC or SRP. No report, commit message or status document says "integrated with" any of them.
4. Sub-phase A designs the evidence and states the limits of what it can show. The Architect reviews that design; the Reviewer, at C, is asked specifically whether the evidence meets the level the unit claims.
5. If a defined contract is too thin to double without inventing behavior, that is an `AHD` and the unit stops. It is never filled in.

### 17.4 What can and cannot be claimed

| Claim | `CE-1` | `CE-2` | `CE-3` |
|---|---|---|---|
| The unit's output is consumable as a typed input | Yes | Yes | Yes |
| The unit works in the real chain of existing stages | No | Yes | Yes |
| A later-stage failure leaves earlier results intact (SCN-OPT-003 shape) | Contract-level only | Yes | Yes |
| The **harness** applies the version/tier/expansion/freshness protocol around the unit as the INTF contracts define it, and the unit's result is correctly discarded, re-run or retained (INTF-006/007/008/010 carry no `execution_id` or `context_version`, so the unit itself cannot honor the protocol) | No | No | Yes, under a double |
| The unit is integrated with the real CVM/CIG/CEC/SRP | No | No | **No — they do not exist** |
| The unit runs in a live request path | No | No | **No — no composition root (`SOURCE-GAP-EXECPLAN-40`)** |

### 17.5 The composition root

No unit in this runbook builds a production composition root. Per HDR-12 it is built only if an approved P1 unit **explicitly owns that work**; no such unit exists, and creating one would, in the runbook's reading (**[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**), need a human-directed plan amendment (`GE-1.p`). `SOURCE-GAP-EXECPLAN-40` stays open, and every Group Gate (PROPOSED model) states "Production composition: NOT DEMONSTRATED".

### 17.6 Pipeline-level logging

A technique's own log line is unit-local. Pipeline-level logging of a failed optional stage (EC-114; `interfaces.md` §44.4's "is logged") belongs to the composition layer that does not exist. Units do not claim to satisfy that clause pipeline-wide (`SOURCE-GAP-EXECPLAN-31`).

---

## 18. P1 Source-Gap Register

No gap is duplicated under a new ID, and none is closed here. A gap is closed only when a source document is actually updated (`CLAUDE.md`; `execution-plan.md` §38 discipline).

### 18.1 Registered gaps carried into P1

| Gap ID | Registered in | Status (plan §38 for `EXECPLAN` gaps; the owning document otherwise) | Groups affected | P1 treatment |
|---|---|---|---|---|
| `SOURCE-GAP-EXECPLAN-01` | `execution-plan.md` §38 | Open, non-blocking | All technique groups' D | Structured-log interim sink; no durability claim |
| `SOURCE-GAP-EXECPLAN-02` | §38 | Open, non-blocking | 6, 9, 10, 11 | Package leaf confirmed at A (`P1-RB-OBS-10`) |
| `SOURCE-GAP-EXECPLAN-29` | §38 | Open, documented non-blocking P0 gap | All technique groups' D | `span_id` is a per-line UUID, not an `OptimizationSpan`; disclosed in every D |
| `SOURCE-GAP-EXECPLAN-30` | §38 | Open, documented non-blocking P0 gap | All D | Metric names logged as fields only (`architecture.md` §23 lists them as metrics) |
| `SOURCE-GAP-EXECPLAN-31` | §38 | Open, documented non-blocking P0 gap | All techniques; flagged for composition units | Technique-level fallback logging only; pipeline-level logging deferred (§17.6) |
| `SOURCE-GAP-EXECPLAN-32` | §38 | Open, documented non-blocking P0 gap | 5, 6 | Budgets, thresholds and tables are parameters; no policy store |
| `SOURCE-GAP-EXECPLAN-35` | §38 | Open, documented non-blocking P0 gap | All technique groups' D (applied by analogy: **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**) | No event bus exists, so a log line is not a durable event; narrows `-01` |
| `SOURCE-GAP-EXECPLAN-37` | §38 | **Open** — documented non-blocking P0 gap; HDR-9 confirms still open for P1 | 10, 11 | Pre-resolved schema only; no intent-keyed selection |
| `SOURCE-GAP-EXECPLAN-38` | §38 | **Open** — documented non-blocking P0 gap; HDR-9 confirms still open for P1 | 10, 11 | Whole-response length only; no field-level budgets |
| `SOURCE-GAP-EXECPLAN-39` | §38 | **Open** — documented non-blocking P0 gap; HDR-10 confirms still open for P1 (HDR-2 clarified its scope) | 10, 11 | No semantic-boundary algorithm; classification effect on truncation defined at A (HDR-2); whether it reaches raw-token truncation is `GE-1.n` |
| `SOURCE-GAP-EXECPLAN-40` | §38 | **Open** (HDR-4, HDR-12) | All; groups 3, 5 foremost | No composition root; §17 |
| `SOURCE-GAP-EXECPLAN-41` | §38 | **Open** (HDR-5) | 3, 9, 10, 11 (HDR-5 names `TECH-003`, `TECH-002`, `TECH-017`, `TECH-018` only) | Pre-resolved intent as an explicit parameter |
| `SOURCE-GAP-EXECPLAN-42` | §38 | **Open** (HDR-6) | 3, 9 | Pre-resolved entity information as an explicit parameter |
| `SOURCE-GAP-EXECPLAN-43` | §38 | **Open** (HDR-7) | 7, 8 | Explicit evidence under §16.2; models not defined |
| `SOURCE-GAP-EXECPLAN-09`, `-10`, `-11`, `-12`, `-15` | §38 | Open, non-blocking at P0 | None built here; the reason BENCHMARK is blocked | Cited at `DEF-16`; not closed |
| `SOURCE-GAP-EVAL-01` | `eval.md` §43 | Open, non-blocking (HDR-11) | All (promotion) | §15.2 |
| `SOURCE-GAP-EVAL-02` to `-05` | `eval.md` §43 | Open, non-blocking | All (BENCHMARK onward) | Not engaged at BUILD |
| `SOURCE-GAP-OPTCAT-01` | `optimization-catalog.md` | **Narrowed, not closed** (HDR-13, `implementation-plan.md` §14) | All DA modules | §10 |
| `SOURCE-GAP-CACHESTRAT-01` to `-05` | `cache-strategy.md` §31 | Open, non-blocking (`-03` says the write-enum should be reconciled before implementation; flagged for group 8's A) | 8 | Eligibility is computed, not a field; auth-in-key asymmetry noted; write-enum gap irrelevant to `EXACT`; storage cost unmodeled; thin coverage recorded |
| `SOURCE-GAP-SECURITY-01`, `-02`, `-03` (`-04` inherited) | `security.md` source-gap section | Open, non-blocking (`security.md` also says `-01` is blocking for any future claim that CIS is production-validated; no such claim is made here) | 4, 7, 8 | No CIS accuracy evidence exists: screening evidence is consumed, not produced; no TMG interval default invented |
| `SOURCE-GAP-OBS-01` to `-04` | `observability.md` | Open, non-blocking | None engaged at BUILD | Dashboards/alerts are out of scope |
| `SOURCE-GAP-QUALGATE-01`, `-02` | `quality-gates.md` §27 | Open, non-blocking | 4, 10 | No verifier calibration is claimed |
| `SOURCE-GAP-IRG-02` | `implementation-readiness-gate.md` | Open, non-blocking | All D | As `-01` |
| `CORE-GAP-01` | `control_plane/core/CoreFoundation.md` (gap table) | Open | 1, 3, 4, 6, 8 | `ContextItem[]` is not `RetrievalContext`; no technique reads `ControlPlaneRequest.retrieved_context` |
| `CORE-GAP-03` | same | Open | None (no `OptimizationPlan` wiring) | `CORE-GAP-03` is the undefined `EscalationPolicy` (a non-nullable `OptimizationPlan` field). Techniques are not wired to `OptimizationPlan`, define unit-local fallback outcomes and use no `FallbackAction`/`FallbackStrategy` (`ADR-0007` resolved the separate `FallbackAction` duplicate, `CORE-GAP-04`, not this gap) |
| `SOURCE-GAP-AGENTOPT-01` | `agent-optimization.md` | Open, non-blocking | Deferred `DA-013`/`DA-018` only | Cited in group 5's header as relevant to the deferred `DA-013`; not engaged by any P1 unit |

### 18.2 Runbook-local observations (not registered gaps)

These were found while writing this runbook. Each is carried to the first unit that must act on it and is registered, if the human so decides, through a separately directed plan correction (`GE-1`, `GE-1.e`). They are labelled observations precisely so that no one reads them as already-registered gaps.

| ID | Observation | Evidence | Treatment |
|---|---|---|---|
| `P1-RB-OBS-01` | `execution-plan.md` §19 says P1 is not atomized; this runbook's unit structure, Group Gates and mode defaults are therefore proposals until `GE-1` | `execution-plan.md` §19 | §3, §20 |
| `P1-RB-OBS-02` | `architecture.md` §36, `conventions.md` §25 and `implementation-plan.md` §9 list **nine** P1 items; `TECH-017` and `TECH-018` are two IDs under one item. No source states a shared implementation unit. Treated as two groups | Those three documents; catalog entries | Group 10, 11. A human may merge by amendment (`GE-1.f`). P0 Cap 6 built schema-then-length as one `OutputController`, and each group carries A–H and (under the PROPOSED Gate model) a Gate before its delta is known, so up to 14 units (B–H of the two groups) may close `NOT APPLICABLE` |
| `P1-RB-OBS-03` | `implementation-plan.md` §9.2 calls `TECH-020` an "Independent P1 item" (prerequisite: Context policy); the catalog says it "composes with TECH-003/004/007 as its constituent mechanisms". The tier relationship of the two documents is not documented, and neither text resolves the difference | `implementation-plan.md` §9.2; catalog `TECH-020` | The runbook does not resolve the difference: sequencing group 5 after group 4 is merely consistent with both texts and asserts no hard dependency. Whether to register it as a gap is **[HUMAN DECISION REQUIRED]** (`GE-1.e`) |
| `P1-RB-OBS-04` | `BudgetAllocationRequest.complexity: TaskComplexity` and `BudgetAllocation.compaction_policy: CompactionPolicy` (`interfaces.md` §5.7) are defined nowhere in the corpus. `TaskComplexityResult` (§9.1) is defined; equivalence is not established. Not covered by HDR-5 to HDR-13 | Corpus-wide search at generation | `AHD-G5-1`, `AHD-G5-2`; group 5's A ends `BLOCKED` until they are decided (§8.2) |
| `P1-RB-OBS-05` | Context techniques produce the `ReversibilityRecord` type, but no recovery store, CL-004 module, or DA-023 exists. `recovery_pointer` cannot resolve | `interfaces.md` §4; `conventions.md` §2.1 (`context_engine/reversibility/` is a pseudo-leaf only) | TC-12: records produced, recovery never claimed; `AHD-G3-4`, `AHD-G2-2`. `interfaces.md` §22.3 says any stage that removes or modifies content MUST emit a `ReversibilityRecord`, whose `recovery_pointer` is a required string with no source of recovery; groups 4 and 5 carry the same question (`AHD-G4-2`, `AHD-G5-4`); groups 7, 9, 10 and 11 are not pre-listed and must raise it at their A (TC-12); group 6 returns a count and never items (§14.6) and is not in this list |
| `P1-RB-OBS-06` | The catalog names gates (CIG, CIS, DGE, SRP, TMG) that do not exist. HDR-7 covers only caller-supplied authorization/security evidence for `TECH-009`/`TECH-011`; HDR-12 covers composition evidence for `TECH-003`/`TECH-020`. No HDR covers CIS, DGE, tier or freshness evidence for the other techniques | `conventions.md` §2.2; catalog Governing Component fields | **PROPOSED default requiring human confirmation (`AHD-X-1`), not a derived rule:** SEC-016 supports not acting on unscreened content, but `conventions.md` §13.10 says a screening failure is fail-closed (reject or quarantine, never admit the unscreened content), whereas this default returns a non-processing outcome and leaves any rejection to a composition layer that does not exist. Absent, invalid or ambiguous required evidence ⇒ the technique does not process that content. Applied uniformly to groups 2, 3, 4, 5, 7 and 8 once confirmed |
| `P1-RB-OBS-07` | Model-based strategies (`TECH-002`/`007` `MODEL_BASED` and kin, `TECH-017` re-prompt, `TECH-018` controlled expansion), embedding-based pruning, near-duplicate detection and semantic-fidelity scoring need an LLM or embedding path. `LLMProvider` (INTF §7) and provider adapters (`ADR-0005`, `PROPOSED`) are not built, and core code may not import a provider | Root rule 1; `ADR-0005` | Out of scope (`DEF-13`) |
| `P1-RB-OBS-08` | No telemetry backend; catalog metrics are logged as fields only | `ADR-0004`; `SOURCE-GAP-IRG-02`; `-01`, `-30` | §14.0.3 D |
| `P1-RB-OBS-09` | No canonical component ID exists for the Output Schema Selector (§12.3) or Output Length Controller (§12.4); none exists for the foundation. P0 used a local ID for Cap 6 | `architecture.md` §12.3, §12.4 | Local ID decided at A and disclosed, not presented as canonical |
| `P1-RB-OBS-10` | `conventions.md` §2.1 has leaves for `pruner`, `deduplicator`, `compressor`, `budgeter`, `exact_cache`, `result_filter`, but none for Adaptive Top-K, the Query Compressor, the Output Schema Selector or the Output Length Controller | `conventions.md` §2.1 | Same pattern as `SOURCE-GAP-EXECPLAN-02`; confirmed at A |
| `P1-RB-OBS-11` | `ContextItem` carries no `tenant_id` | `interfaces.md` §5.1 | TC-2: isolation at the API boundary and by statelessness |
| `P1-RB-OBS-12` | DGE does not exist; `ContextItem.security_classification` is the only classification signal, and its `level` enum has no `UNKNOWN` (DGE's `SensitivityClassificationResult` has `SENSITIVE`/`NON_SENSITIVE`/`UNKNOWN` and is a different type) | `conventions.md` §2.2; SEC-012; `interfaces.md` §2.2, §43 | S-5 |
| `P1-RB-OBS-13` | `execution-plan.md` §1 Document Control "Version" row reads 1.1.5 while the header reads 1.1.15 | `execution-plan.md` lines 5 and 72 | Documentation drift; not corrected here (file scope) |
| `P1-RB-OBS-14` | `implementation-plan.md`'s `EC-077` row makes `OI-002`'s per-request overhead cap a cross-cutting build obligation; `OI-002` is P4 and unbuilt | `implementation-plan.md` | TC-8: bounded work, parameterized defaults, own-overhead logged; no enforcement claimed |
| `P1-RB-OBS-15` | Even Maturity Level 1 is unreachable: the harness has no optimized path | `eval.md` §7 correction; `execution-plan.md` §18.10 | `DEF-16`; §15 |
| `P1-RB-OBS-16` | The IRG and `ADR-0002` call the execution-truth store moot for P0/P1, yet `TECH-003`/`TECH-020`/`TECH-007` name CVM state in their State Dependencies | IRG §7 (and §9); `ADR-0002`; catalog | `CE-3` uses an in-memory test double; ADR-0002 neither accepted nor selected |
| `P1-RB-OBS-17` | `TECH-009`'s key needs `model_id`/`provider_id`; `ModelPreferences` is undefined (`CORE-GAP-01`) | `cache-strategy.md` `CACHE-001`; `CoreFoundation.md` | Explicit opaque `String` parameters; no provider type |
| `P1-RB-OBS-18` | `ContextItem` carries no Tier 0–4 field; tiers belong to CVM (`check_eviction`) and CIG (`EvictionCandidate.tier`) | `interfaces.md` §5.1, §42.2, §42.6 | An item whose tier cannot be established is **not evictable**; `AHD-G3-2`, `AHD-G5-3` |
| `P1-RB-OBS-19` | `PruningResult.false_pruning_risk`/`quality_impact_estimate`, `CompressionResult.quality_delta_estimate`, and `CacheEntry.write_cost`/`read_cost`/`reuse_probability` are non-nullable floats that no P1 component can measure honestly | `interfaces.md` §5.3, §5.5, §6.3 | TC-7: not populated with zeros or sentinels (the HQ-2 precedent); representation is an `AHD` |
| `P1-RB-OBS-20` | No source defines a deterministic rule for removing filler and unnecessary politeness (`TECH-002`, PS §6.16) or for within-item reduction (`TECH-007`) | PS §6.16; catalog entries | `D0` precedent (HD-CG-P0.3-16) unless A grounds a rule |
| `P1-RB-OBS-21` | `interfaces.md` §21.1 defines `AuthenticationContext`, and §21.2 defines `AuthorizationService`/`AuthorizationDecision`, while `SecurityContext`/`AuthorizationContext` stay undefined (`-43`). The names differ and no source establishes equivalence | `interfaces.md` §21 | Considered first by `AHD-G7-1`/`AHD-G8-1`; equivalence is not asserted; `-43` stays open |
| `P1-RB-OBS-22` | "Exact prompt caching" is read as `CACHE-001` `EXACT` (EAIOC-owned). The catalog's `TECH-009` prerequisite "provider supports prefix caching" and its provider-pricing fields point at `CACHE-005` `PROVIDER_NATIVE`, which is adapter-managed and not written by core code | `cache-strategy.md` §3, `CACHE-001`, `CACHE-005` | `AHD-G8-2`; `DEF-14` |
| `P1-RB-OBS-23` | The P0 Cap 6 record names an open item that `ValidatedOutput` discards parsed `fields()`. `ValidatedOutput.java` documents the drop in its own source; whether it is still open is re-checked at A | `CLAUDE.md` Capability 6 record; `control_plane/.../output_controls/ValidatedOutput.java` | Re-checked at `EXE-P1.10.A` |
| `P1-RB-OBS-24` | `TaskComplexityResult` (`interfaces.md` §9.1) is a defined T0.2 output carrying `intent`, `entity_count`, `retrieval_depth`, `recommended_context_budget`, `recommended_output_budget`. It is a candidate carrier for several pre-resolved inputs; its equivalence with the T1.2 intent output is not established. This observation is runbook-local, non-authoritative planning context: it does not extend HDR-5's scope (`TECH-002/003/017/018`) or alter `SOURCE-GAP-EXECPLAN-41` | `interfaces.md` §9.1 | Considered at the A of groups 6, 3, 9, 10, 11; usage needs an `AHD` |
| `P1-RB-OBS-25` | `conventions.md` §3.1 example IDs (`T1.3-CONTEXT-PRUNER`, `T2.1-EXACT-CACHE`) differ from the `architecture.md` IDs the catalog uses (`T1.9`, `T1.6`, `T2.1-QUERY-COMPRESSOR`). `conventions.md`'s own header ranks Architecture above it | `conventions.md` §3.1, header; `architecture.md` §11–§13 | Units use the `architecture.md` IDs and verify each at A |
| `P1-RB-OBS-26` | Root rule 6's "security-classified content" (SEC-protected instructions, PII policies, auth rules) is not mapped by any source onto a `ContextItem` field. `security_classification.level` (PUBLIC/INTERNAL/CONFIDENTIAL/RESTRICTED) is a data-sensitivity axis, `requires_authorization` is a flag, and there is no tier field. Read literally, "classified items are never removed" protects either every item or an undefined subset | `interfaces.md` §2.2, §5.1; root `CLAUDE.md` rule 6; `P1-RB-OBS-18` | `AHD-X-2`; no unit assumes a mapping |

---

## 19. P1 ADR Dependency Register

None of the seven ADRs is accepted or selected by this runbook, and none is created (HDR-10 states that no ADR is created for truncation).

| ADR | Status | Touches P1? | Blocking? | Disposition |
|---|---|---|---|---|
| `ADR-0001` Cache backing store | `PROPOSED` | **Yes** — group 8 | **No.** `implementation-plan.md` §24 and `ADR-0001` Option B state the interim path: build the behavioral contract against an in-memory reference implementation | Group 8 B uses an in-process reference store; no store technology is selected |
| `ADR-0002` Execution-truth state store | `PROPOSED` | **Tension** — the IRG says "moot — no P0/P1 item depends on it", but `TECH-003`/`TECH-007`/`TECH-020` name CVM state (`P1-RB-OBS-16`) | No. Its Implementation Impact says resolution is needed only when moving to a persistent multi-process implementation | `CE-3` doubles are in-memory and test-only; not accepted |
| `ADR-0003` CI/CD platform | `PROPOSED` | Loosely — gates promotion execution, not capability design | No | P1 runs tests locally; no CI is configured or invoked (P1-R11) |
| `ADR-0004` Telemetry backend | `PROPOSED` | Loosely — every D | No | Interim structured-log sink (`SOURCE-GAP-EXECPLAN-01`, `SOURCE-GAP-IRG-02`) |
| `ADR-0005` Provider-adapter pattern | `PROPOSED` | **Moot** while no model-based variant is built; **a blocker** for any such variant (`DEF-13`) | No for the groups as scoped | Core imports no provider |
| `ADR-0006` `XEC` coordination | `PROPOSED` | No — P4 only | No | n/a |
| `ADR-0007` `FallbackAction` canonical definition | **`ACCEPTED`** | Marginal — techniques use unit-local fallback outcomes and do not use `FallbackAction`/`FallbackStrategy` | No | Cited so no unit reintroduces the duplicate definition |

---

## 20. P1 Preconditions / Governance Enablement

### 20.1 Governance-enablement items (separate from technique implementation; none performed here)

| ID | Item | Why it is needed | How it is done | What it blocks |
|---|---|---|---|---|
| `GE-1` | **A version-bumped `execution-plan.md` correction** that atomizes P1. Sub-decisions: `1.a` adopt (or amend) the 11-group / 82-unit structure and the runbook-wide `P1-R`, `TC` and `S-n` security rule sets, together with the `S`/`T`/`S-candidate`/`CE-n` composition labels (§17); `1.b` adopt the Group Gate model; `1.c` choose the approval-continuation model for P1 (strict per-unit, or a §18.20-style path per group); `1.d` adopt the 11-line verification report; `1.e` register any of `P1-RB-OBS-01…26` the human wants as gaps; `1.f` confirm the `TECH-017`/`TECH-018` split; `1.g` decide whether deferring DA modules from this wave is permitted (all 25, and the five `S` modules as whole deferred extensions; HDR-13 does not decide it) and confirm the DA dispositions (§10, §10.3), including declining the `implementation-plan.md` §9.3/§14 "sequence(d) early within P1" instruction for `DA-023`/`DA-024`; `1.h` decide whether `AHD` decisions may be pre-recorded before Sub-phase A (§8.2, §8.4); `1.i` decide the current BLOCKED-at-A consequence (§3.4, including the disposition of a BLOCKED A's design note, §8.2 and §23.3) and whether any alternate P1 treatment of an open `AHD`, such as committing A with the question open and blocking only B, may be adopted (none is adopted here); `1.j` decide whether `execution-plan.md` §18.20.H / §18.20.K.2 applies to P1 at all, and whether an `AHD` is governed as a "missing contract or source gap" (§18.12.1.I) or as a Human Decision Request for those clauses; `1.k` decide the treatment of AR-003, a catalog-named `TECH-018` prerequisite that HDR-9 does not mention (§14.11, `DEF-09`); `1.l` decide the outcome semantics of absent or invalid authorization evidence — a denial that releases no guarded content, versus a fallback (TC-4, §16.2), carried by `AHD-G7-1` and `AHD-G8-1` and listed here for visibility; `1.m` weigh whether the benchmark-substrate precondition for atomizing P1 (`execution-plan.md` §19, "once P0's benchmark substrate exists to validate against"; `implementation-readiness-gate.md` §26) is met, given `DEF-16` (§3.1); `1.n` decide whether HDR-2's design duty (how classification affects safe semantic/boundary-aware truncation) reaches the raw-token truncation this wave delivers, given HDR-10 (`AHD-G11-2`, §14.11); `1.o` decide (i) whether the plan's P0-era non-blocking classification of `SOURCE-GAP-EXECPLAN-01`, `-02`, `-29`, `-30`, `-31`, `-32`, `-35`, `-37`, `-38` and `-39` (and the IRG's of `SOURCE-GAP-IRG-02`) carries into P1, and (ii) whether `SOURCE-GAP-EXECPLAN-40`, `-41`, `-42` and `-43`, which the plan records as open (a P1 architecture prerequisite, and scope-narrowed contract gaps) but not as non-blocking, may support a `PASS WITH DOCUMENTED NON-BLOCKING GAP` verdict (§8.3, §6.4), and (iii) whether the classification (non-blocking, or none) that other documents record for the gaps registered outside `execution-plan.md` §38 — `SOURCE-GAP-CACHESTRAT-*`, `-SECURITY-*`, `-QUALGATE-*`, `-AGENTOPT-*`, `-OBS-*`, `-EVAL-*`, `-OPTCAT-*`, `-IRG-*` and `CORE-GAP-*` — and the runbook's own `P1-RB-OBS-*` observations satisfies §6.4 (`SOURCE-GAP-IRG-02` is also listed in (i)); `1.p` decide whether any P1 unit should own the production composition root, which HDR-12 builds only if an approved P1 unit explicitly owns that work and `SOURCE-GAP-EXECPLAN-40` records as a P1 architecture prerequisite (§11.3, §17.5, `DEF-12`); `1.q` decide the runbook's proposal not to build or require, in this wave, the gating components and prerequisites the catalog names (CIG, CVM, CEC, SRP, CIS, DGE, TMG, CL-001, CL-004; `TECH-005`'s T0.2 complexity assessment and relevance scoring), given that HDR-7 and HDR-12 cover only their stated scopes (§11.3, `DEF-15`, `DEF-18`) | `execution-plan.md` §19 states P1 is not atomized; §18.20 is written in P0 terms; a command naming a unit the plan does not define is not executable (§18.11.9) | A separately directed correction pass by the human, in the pipeline pattern used for v1.0.x–v1.1.x | Every `Execute EXE-P1.*` (§4.4 condition 3) |
| `GE-2` | **A P1-capable execution orchestrator** — a new governance artifact. The existing `eaioc-p0-execution-orchestrator` is P0-scoped (its commands, "Capability" semantics, and state reconstruction) and is **not** modified or assumed to run P1 | No agent can currently validate or run an `EXE-P1` command | A separately authorized artifact. Agent definitions register only at session start | Mechanical execution |
| `GE-3` | **P1 scope in the execution-governance procedural layer** (`eaioc-execution-governance` skill, v1.2.0, whose §2 lists P1–P5 unit execution as out of scope) | The skill's eligibility, HDR-resume and revalidation logic is P0-only | A separately directed amendment or a P1 sibling skill | Mechanical execution |
| `GE-4` | **P1 unit resolution in `eaioc-agent-orchestration`** (its §2 item 2: "Today that is P0 only"), a check that `governance-matrix.yaml` needs no change, and a refresh of `eaioc-governance`'s stale plan-version references (v1.0.7) | The skill resolves units only from `execution-plan.md` | A separately directed amendment | Correct agent routing |
| `GE-5` | **State and position artifacts for P1**: root `CLAUDE.md`'s "one rule that matters most" is written for `EXE-P0.*`; the runbook's §25 position needs a maintained authorized-path/position field (the analogue of `execution-plan-p0-steps.md` §20) | Cross-session reconstruction (§23) depends on them | Updated on each approved unit/Gate by the human-directed documentation passes, as P0 did | Resume/recovery fidelity |

None of `GE-1` to `GE-5` is performed by this runbook, and this runbook modifies no existing agent, skill, plan or `CLAUDE.md`. **Approval of this runbook does not satisfy any of them.**

### 20.2 Per-unit preconditions

`PC-1` to `PC-6` (§14.0.2) plus each group header's Dependencies and Preconditions rows.

### 20.3 Deferred / blocked register (no `EXE-P1` ID is assigned to anything below)

| ID | Item | Why deferred or blocked | Basis | Unblock path |
|---|---|---|---|---|
| `DEF-01` | T1.2 Intent Classifier mechanism and its `interfaces.md` contract | HDR-5: pre-resolved intent only | `SOURCE-GAP-EXECPLAN-41` | A future contract correction, then a design |
| `DEF-02` | T1.3 Entity Extraction mechanism and its contract | HDR-6: pre-resolved entities only | `SOURCE-GAP-EXECPLAN-42` | As `DEF-01` |
| `DEF-03` | `SecurityContext`/`AuthorizationContext` models | HDR-7: explicit evidence only; a missing **design**, not just a missing row | `SOURCE-GAP-EXECPLAN-43` | A future design pass; the human decides |
| `DEF-04` | DA specializations (`S`): `DA-001`, `011`, `013`, `017`, `020` | `DA-R5` — **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**; HDR-13 supports grouping a specialization under its parent but does not decide deferral; **[HUMAN DECISION REQUIRED]** (`GE-1.g`) | `SOURCE-GAP-OPTCAT-01` (narrowed) | Parent group Gate approved (PROPOSED model); parent validation evidence; a human-directed unit registration |
| `DEF-05` | DA gate-sharing (`GS`): `DA-005`, `008` | **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** and **[HUMAN DECISION REQUIRED]** (`GE-1.g`): gate-linked, not specialization; `DA-008` also depends on a P4-equivalent module | As above | As above |
| `DEF-06` | DA independent (`I`, 13 modules) | **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]**: this runbook judges (`DA-R6`) that none warrants an independent P1 unit, and prerequisites are unbuilt; **[HUMAN DECISION REQUIRED]** (`GE-1.g`) | As above | A human-directed amendment plus the prerequisites |
| `DEF-07` | DA non-P1 (`X`): `DA-007`, `014`, `015`, `021`, `022` | P2–P4-equivalent | `implementation-plan.md` §14 | Their own tiers |
| `DEF-08` | `TaskContext`, `ToolBudget`, `ToolCachePolicy`, `ToolResultFilterPolicy` | HDR-8: non-blocking this wave; not defined | `execution-plan.md` §19.1 | A future wave |
| `DEF-09` | Field-level output budgets; intent-keyed schema selection (both declined by HDR-9); AR-003 Output Budget Forecasting (**not** named by HDR-9) | HDR-9 for the first two only. AR-003: **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** and **[HUMAN DECISION REQUIRED]** (`GE-1.k`) | `SOURCE-GAP-EXECPLAN-37`, `-38` | A future contract decision; for AR-003, the `GE-1.k` decision |
| `DEF-10` | Semantic-boundary-aware truncation; completeness scoring; controlled expansion (EC-050/EC-051) | HDR-10 covers semantic-boundary-aware truncation (EC-050/EC-051): no algorithm invented, no ADR created. Completeness scoring and controlled expansion are not named by HDR-10; their deferral is **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** (see also `DEF-13`) | `SOURCE-GAP-EXECPLAN-39` | A future dedicated design/contract decision |
| `DEF-11` | `RegressionReport` schema, `report_regression()`, `EL-002`/`EL-004` structured regression path | HDR-11 | `SOURCE-GAP-EVAL-01` | A future correction of `interfaces.md` §18 |
| `DEF-12` | Production composition root | HDR-4, HDR-12; not owned by any approved unit | `SOURCE-GAP-EXECPLAN-40` | A human-directed plan amendment registering an owning unit (`GE-1.p`) |
| `DEF-13` | Model- and embedding-based variants: model-based compression, `QUERY_AWARE`/`COARSE_TO_FINE`/`CODE_AWARE`/`ADAPTIVE` strategies, embedding pruning, near-duplicate dedup, schema re-prompt, controlled expansion, semantic-fidelity scoring | No LLM/embedding path and no adapters; core may not import a provider | `P1-RB-OBS-07`; `ADR-0005` | `ADR-0005` resolution plus adapters; a human decision |
| `DEF-14` | `PROVIDER_NATIVE` cache negotiation (`CACHE-005`) | Adapter-managed; core treats as opaque | `cache-strategy.md`; `P1-RB-OBS-22` | Adapters (`ADR-0005`) |
| `DEF-15` | Production realizations of CIG, CVM, CEC, SRP, CIS, DGE, TMG, CL-001, CL-004 | Other tiers/planes. HDR-12 decides the evidence level for `TECH-003`/`TECH-020` and the composition root only; not building these components is **[RUNBOOK-LOCAL INTERPRETATION / PROPOSAL]** | `P1-RB-OBS-06`, `-16` | Their own tiers or a human-directed plan amendment (`GE-1.q`) |
| `DEF-16` | Validation-substrate extension: `run_optimized()`, `compare()`, live Path A baseline | **BLOCKED** — open contract questions need human decisions (`compare()` parameter type, tenant check on `EvaluationRun`, no quality-baseline producer, no discriminator between Path A and Path B entries) | `SOURCE-GAP-EXECPLAN-09`, `-10`, `-11`, `-12`, `-15`; HQ-3, HQ-4; `REM-P0.2.B-03` registered and unexecuted | Human decisions and contract corrections, then a registered unit |
| `DEF-17` | Promotion stages after BUILD: BENCHMARK → SHADOW → CONTROLLED ROLLOUT → A/B → DEFAULT-ENABLE | **BLOCKED** by `DEF-16`; `architecture.md` §36's P4 list names Shadow optimization, A/B experimentation and Continuous policy learning, i.e. `EL-001`, `EL-003` and `EL-004` (`EL-002` and `EL-005` are not named there but build on them) | `eval.md`; `architecture.md` §36 | `DEF-16`, then the P4 experimentation modules |
| `DEF-18` | Retrieval layer (`ContextRetriever`, INTF-005), relevance scoring, the T0.2 Task/Complexity Analyzer, and the EC-024 under-retrieval escalation path | Not a P1 item; no tier lists them as P1 | `P1-RB-OBS-24` | Their own tier (`GE-1.q` for the proposal not to require them here) |
| `DEF-19` | `OI-002` overhead-budget cap enforcement | P4 | `P1-RB-OBS-14` | The P4 tier |
| `DEF-20` | `TECH-020` controlled session reset / phase transition (CL-005's 90%+ tier) and the recording of a reset | `OverflowAction` defines `PROCEED`/`COMPACT`/`REJECT` and no reset; no source defines a reset surface | `interfaces.md` §5.7; catalog `TECH-020`; `AHD-G5-5` | A human decision at `EXE-P1.5.A` |

**Count line:** `DEF-04`–`DEF-07` = 4 entries covering 25 DA modules; `DEF-01`–`DEF-03` + `DEF-08`–`DEF-20` = 16 other entries; total 20. Of the 20, **2 are BLOCKED** (`DEF-16`, `DEF-17`) and 18 are deferred.

---

## 21. P1 Execution Checklist

### 21.1 Before any `Execute` (operator)

- [ ] This runbook has been reviewed and explicitly approved by me.
- [ ] `GE-1` to `GE-5` are complete and the session was started after they landed (§4.4).
- [ ] The predecessor unit (and, under the PROPOSED Gate model, Gate) is in the state §13 requires, and I have seen the evidence.
- [ ] `git status --short` shows only the pre-existing `.vscode/settings.json` change.
- [ ] `mvn clean test` is green on HEAD.
- [ ] I am typing a full canonical unit ID.

### 21.2 During a unit (executor)

- [ ] Re-read the live sources; verified every cited ID (P1-R13).
- [ ] Architect pre-flight completed **before** code (P1-R6).
- [ ] Any `AHD` raised as a stop, with evidence and options.
- [ ] Only the unit's own files touched.
- [ ] Tests run, including the failure-path test.
- [ ] 11-line AI Verification report produced with evidence per line.

### 21.3 After a unit (operator)

- [ ] The report ends `AWAITING HUMAN APPROVAL`, not `BLOCKED`.
- [ ] `git log -1 --stat` shows only the unit's files (or no commit, for N/A).
- [ ] No claim of validation, savings or integration beyond §15.4 and §17.4.
- [ ] Any non-blocking gap named is already classified non-blocking.
- [ ] Then, and only then, `Approve EXE-P1.g.X`.

### 21.4 After a group (operator)

(The Group Gate steps below are **PROPOSED and NON-OPERATIVE** until `GE-1.b` adopts the Gate model.)

- [ ] `Review GROUP-GATE P1.g` run (PROPOSED, NON-OPERATIVE); `AI GROUP GATE VERIFICATION: PASS` seen.
- [ ] The five verbatim statements of §15.5 are present.
- [ ] `Approve GROUP-GATE P1.g` (PROPOSED, NON-OPERATIVE) enumerates every unit and state.
- [ ] I understand the Gate authorizes nothing further.

---

## 22. Expected Claude Code Response After Execute

### 22.1 Shape

```text
EXECUTED: EXE-P1.g.X
GROUP: <name>
SUB-PHASE: <name>
MODE: strict per-unit
```

Then, in order: Implementation / Design Summary; Source Traceability; Verification; Test Results; Git Evidence; Changed Files; Scope Compliance. It must confirm:

```text
Only the requested unit was executed.
No later sub-phase was executed.
No other group was executed.
No upstream document was modified.
No AHD was assumed; every AHD raised is listed.
```

Then the 11-line **AI VERIFICATION REPORT** (§6.2), then exactly one footer.

### 22.2 Footers

```text
### AI VERIFIED — AWAITING HUMAN APPROVAL

AI VERIFICATION: PASS                (or: PASS WITH DOCUMENTED NON-BLOCKING GAP — <gap IDs>)

Approve EXE-P1.g.X to continue.
```

For a group's `H`: `Approve EXE-P1.g.H to proceed to the Group Gate.` (PROPOSED; non-operative until `GE-1.b`) For group 1's `B`: `Approve EXE-P1.1.B to close the foundation group.`

```text
### AI VERIFIED — AWAITING HUMAN APPROVAL

AI VERIFICATION: NOT APPLICABLE      (no commit; reason proven in the report)
```

```text
### AI VERIFICATION BLOCKED

AI VERIFICATION: BLOCKED

Reason:
Required remediation:

Human approval is NOT requested.
The next execution unit is NOT authorized.
```

Under the conservative planning interpretation of §8.2 (not an authoritative determination that §18.20 applies to P1; a `GE-1` human decision, `1.j`), an `AHD` raised at A that the plan has not classified as non-blocking ends A `BLOCKED` (`execution-plan.md` §18.12.1.I; §18.20.K.2 by analogy): no commit, no approval request, and no design note left in the tree, subject to the §23.3 exception for a note already written (§8.2). The question is stated in the report with its evidence and options; the human records the decision in a separately directed pass and re-issues `Execute EXE-P1.g.A` (§8.2). Any alternate treatment would need formal adoption at `GE-1` (`1.i`) and is NOT operative.

### 22.3 Inactive in strict mode

`### AI VERIFIED — CONTINUING` and `### AI VERIFIED — CONTINUING (NOT APPLICABLE)` exist only under a path model adopted at `GE-1.c`. They are **never** `HUMAN APPROVED`. Until then, a response containing either footer is a defect.

---

## 23. Resume / Recovery Protocol

### 23.1 Reconstructing state

Establish the position from, in this order: (1) `git log --oneline` — unit commits are titled `P1-<g>.<letter>: <Technique> — <Sub-phase>`; (2) this runbook's §25, maintained by human-directed documentation passes; (3) `execution-plan.md`'s P1 position block, once `GE-1` adds one; (4) root `CLAUDE.md`, once `GE-5` updates it; (5) the live corpus. Approvals live in the operator's session and in the position records — never infer an approval from a commit or a passing test.

### 23.2 Ambiguity fails closed

If the evidence does not unambiguously establish which units are committed, which are approved, and which gates are approved, report a `DOCUMENTATION-GAP` and stop. No execution resumes until a human resolves it. No separate state file is introduced.

### 23.3 An interrupted unit

Uncommitted partial work: do not continue automatically, do not stash, reset or commit it. Report what exists and stop. The human decides whether to re-issue the `Execute` (which re-verifies from the live tree), discard, or direct otherwise. `PC-5` (clean tree) governs a re-issued `Execute`, so the human decides first whether to discard the partial work (§8.2).

### 23.4 A runbook defect

If a unit's definition here contradicts an authoritative source, the unit ends `BLOCKED`, the contradiction is reported with both citations, and no unit is "fixed" by guessing. The runbook is corrected by a separately directed pass. Historical evidence is never rewritten.

### 23.5 Resuming after a human decision

A recorded `AHD`/HDR decision does not authorize anything by itself. In strict mode the human re-issues `Execute EXE-P1.g.X`. The executor reconciles against the recorded decision, and if a new decision is needed it stops again.

### 23.6 Rollback

`git revert <unit commit>`, in reverse dependency order (§11.2). Reverting a unit does not un-approve anything; the human records any approval consequence. No force-push, no history rewrite, no `git reset --hard` of committed work.

---

## 24. P1 Gate Protocol

### 24.1 Why Gates exist here, and their status

Techniques are validated independently (`architecture.md` §32.3: "Each technique must be validated independently"), so each technique group is a natural review unit, and the structural analogue is `execution-plan.md` §18.10/§18.20's per-Capability boundary where evidence is reviewed as a whole. This runbook proposes one **Group Gate** per technique group (groups 2–11) on that basis. A BUILD-only Gate cannot deliver the validation-matrix gate `conventions.md` §25 requires before default-enable; that stays blocked at `DEF-17`. **The Gate model is PROPOSED and NON-OPERATIVE** until `GE-1.b` adopts it. Group 1 has no Gate: its boundary is `Approve EXE-P1.1.B`.

A Group Gate (PROPOSED, NON-OPERATIVE) is a post-lifecycle review and promotion checkpoint. It is not an `H`-like sub-phase, gets no `EXE-P1` ID, and has no commit.

### 24.2 Sequence

```text
Approve EXE-P1.g.H
   ↓
Review GROUP-GATE P1.g                [PROPOSED, NON-OPERATIVE] (the question set below, against A–H evidence)
   ↓
AI GROUP GATE VERIFICATION   [PROPOSED, NON-OPERATIVE]   (PASS / BLOCKED — Verifier mandatory; Architect for conformance)
   ↓
Approve GROUP-GATE P1.g               [PROPOSED, NON-OPERATIVE] (valid only after an AI PASS; enumerates every unit; no commit)
   ↓
The next group's Sub-phase A still needs its own explicit Execute.
```

### 24.3 Question set (adapted from `execution-plan.md` §18.10)

| Question | Answered by |
|---|---|
| Entry criteria — what had to exist? | The group header's Dependencies and Preconditions |
| Implementation completion | Sub-phase B |
| Integration completion — **at which `CE` level, and what is not claimed** | Sub-phase C (§17.4) |
| Security/governance completion | Sub-phase E (§16); the report states the tenant-input limit of `P1-RB-OBS-11` |
| Quality completion — contract-level only | Sub-phase F |
| Scenario completion — expressible vs not | Sub-phase G |
| Failure/recovery completion | Sub-phase H |
| Source gaps — each header gap still open and not silently closed | Header Source-gaps row |
| `AHD`s — each raised, decided by the human, and recorded | Sub-phase A and the position record |
| Exit criteria | The next group's Dependencies naming this one |
| Blocking conditions | Any E/F/G/H item stated but unmet |

### 24.4 Mandatory statements and footers

The five statements of §15.5 must appear in the Gate report. Footers:

```text
AI GROUP GATE VERIFICATION: PASS   [PROPOSED, NON-OPERATIVE until GE-1.b]
Approve GROUP-GATE P1.g to close this group.   [PROPOSED, NON-OPERATIVE until GE-1.b]
```

```text
### GROUP GATE BLOCKED   (PROPOSED, NON-OPERATIVE)
Reason:
Required remediation:
Human approval is NOT requested.
```

A closed Gate (under the PROPOSED model) is a build/validation gate, **never** a claim of production readiness, validation, or default-enablement, and never authorizes the next group.

---

## 25. P1 Current Position / Initial State

### 25.1 Baseline at generation

| Fact | Value |
|---|---|
| `origin/main` and the base of the runbook's first commit | `2825c70` (the runbook's commits so far — `64c387f`, `6751728` and any later correction commit — are local and unpushed) |
| P0 | CLOSED; all six Capability Gates approved |
| `execution-plan.md` | v1.1.15 |
| `docs/execution-plan-p1-steps.md` before `64c387f` | did not exist |
| Pre-existing out-of-band change | `.vscode/settings.json` (unrelated; never staged) |
| Last recorded suite result | 193/193 (per `CLAUDE.md`; to be re-run, P1-R16) |

### 25.2 Group and unit status

| Group | Technique | Units | Gate (PROPOSED) | Status |
|---|---|---|---|---|
| `EXE-P1.1` | Context-Engine Typed Foundation | A, B | boundary: `Approve EXE-P1.1.B` | **NOT EXECUTED** |
| `EXE-P1.2` | `TECH-004` | A–H | `GROUP-GATE P1.2` | **NOT EXECUTED** |
| `EXE-P1.3` | `TECH-003` | A–H | `GROUP-GATE P1.3` | **NOT EXECUTED** |
| `EXE-P1.4` | `TECH-007` | A–H | `GROUP-GATE P1.4` | **NOT EXECUTED** |
| `EXE-P1.5` | `TECH-020` | A–H | `GROUP-GATE P1.5` | **NOT EXECUTED** |
| `EXE-P1.6` | `TECH-005` | A–H | `GROUP-GATE P1.6` | **NOT EXECUTED** |
| `EXE-P1.7` | `TECH-011` | A–H | `GROUP-GATE P1.7` | **NOT EXECUTED** |
| `EXE-P1.8` | `TECH-009` | A–H | `GROUP-GATE P1.8` | **NOT EXECUTED** |
| `EXE-P1.9` | `TECH-002` | A–H | `GROUP-GATE P1.9` | **NOT EXECUTED** |
| `EXE-P1.10` | `TECH-017` | A–H | `GROUP-GATE P1.10` | **NOT EXECUTED** |
| `EXE-P1.11` | `TECH-018` | A–H | `GROUP-GATE P1.11` | **NOT EXECUTED** |

### 25.3 Governance status

| Item | Status |
|---|---|
| This runbook | Generated; **awaiting human review**; **not approved** |
| `GE-1` to `GE-5` | **NOT DONE** |
| P1 Mode B | **NOT OPEN** |
| Valid `EXE-P1` commands today | **None** |
| Authorized paths | None |
| Open `AHD`s | None raised (none can be raised before a Sub-phase A runs) |

### 25.4 Next governed step

Human review of this runbook. After approval, `GE-1` to `GE-5` are separately directed. Only then can a first `Execute EXE-P1.1.A` be considered, and only the operator can issue it.

**No `EXE-P1` unit has yet been executed. No P1 source code, test or configuration exists. No `REM-P1` unit is registered. No Group Gate has been reviewed or approved.**
