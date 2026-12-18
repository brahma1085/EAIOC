# EAIOC Master Product, Architecture, Governance and Delivery Plan

> **VERSION 0.6 — PROPOSED — NOT FULLY APPROVED (NO APPROVAL IS RECORDED AGAINST THIS VERSION) — NOT AUTHORITATIVE — NOT EXECUTION-AUTHORIZED.**
> Nothing in this document starts, approves, closes or re-sequences any work. Execution authority is unchanged and stays with `docs/execution-plan.md`.

**Document ID:** EAIOC-MASTER-001 (proposed identifier)
**Version:** 0.6 (draft; version 0.5 plus one unnumbered candidate source-register row in §7.2; change record in Appendix F)
**Predecessor:** version 0.5, `docs/EAIOC_Master_Product_Architecture_Governance_Delivery_Plan_v0.5_PROPOSED.md`, SHA-256 `500f619521fed2042fb40a36ddb14af1cf539383cf25b1b6658c0e83c5ebd765` (retained unchanged). Earlier: version 0.4, `docs/EAIOC_Master_Product_Architecture_Governance_Delivery_Plan_PROPOSED.md`, SHA-256 `f675b1505300beb7e3ed0aface0939da948deb398692b5d7bd2aa61f062726c4` (retained unchanged)
**Date:** 2026-12-12 (version 0.6; version 0.5 is dated 2026-12-07)
**Product:** Enterprise Agent & LLM Inference Optimization Control Plane
**Source baseline:** commit `a573c542ac214a9d038a43802fada719ad21c105`
**Prepared by:** an AI session on operator instruction. Its reviews are AI reviews, not external assurance.
**Approval status of this version:** version 0.6 is a new proposed version. `docs/EAIOC_Master_Plan_Human_Approval_Record.md` applies to version 0.5, SHA-256 `500f619521fed2042fb40a36ddb14af1cf539383cf25b1b6658c0e83c5ebd765`, and to nothing else. Its recorded approvals (MPD-01, MPD-02, MPD-10, MPD-13) do not transfer to this version (a separate human decision would be required), and no approval is recorded against it. The Product Owner authorized this amendment only as a bounded documentation change (one candidate row in §7.2). No unit, Gate or milestone authorization follows from it.

## Contents

0. How to read this plan
1. Authority and single-plan hierarchy
2. Product vision and anti-scope
3. Current engineering state
4. Product capability architecture
5. Architecture, contracts and technical controls
6. Market position and competitor intelligence
7. Standards and security applicability
8. Issue, defect and remediation lifecycle
9. Architecture decision (ADR) governance
10. Execution governance and C-05 containment
11. Development, testing and quality
12. Integrated delivery roadmap
13. Market success and release stages
14. Product and enterprise-readiness risks
15. Open human decisions
16. Traceability, registers and plan maintenance
- Appendix A: requirement allocation and traceability chain (138 IDs)
- Appendix B: capability hierarchy and cross-reference (80 historical IDs)
- Appendix C: findings register allocation (54 findings)
- Appendix D: source gaps, accepted decisions and registered work items
- Appendix E: requirement work-intake disposition (138 IDs)
- Appendix F: change record from version 0.4

## 0. How to read this plan

### 0.1 Labels

| Label | Meaning |
|---|---|
| SOURCED | Stated in a repository document or recorded human decision |
| AUDIT | Established by the 2026-12-05 baseline audit; read with the limits in §0.3 |
| PLAN PROPOSAL | New in this document; has no effect until a human approves it |
| HUMAN DECISION | Cannot be settled by an AI session or by this plan |
| UNVERIFIED | Not checked against a primary source |

Scope classes used for capabilities:

| Class | Name | Meaning |
|---|---|---|
| SC-1 | Existing approved scope | Delivered or authorized under a recorded human approval of a unit, gate or decision. The approval covers only what it names |
| SC-2 | Existing documented scope | Stated in the baseline documents; no execution authorization. Those documents have no recorded approval of their own (EAF-029) |
| SC-3 | Newly recommended scope | Proposed by the November 2026 study, this audit or this plan; not adopted |
| SC-4 | Human decision required | Cannot proceed or be classified until a decision is made |
| SC-5 | Deferred or excluded | Deferred by tier or excluded by requirement |

Claim-status ladder (PLAN PROPOSAL). A statement about the product is made at the lowest level its evidence supports; no level implies the next:

| Level | Meaning | Where this plan records it |
|---|---|---|
| L-1 Ambition | A strategic target or hypothesis | §6.4 "Hypothesis"; SC-3 |
| L-2 Designed | Stated in a source document | SC-2; requirement status D |
| L-3 Implemented | Code exists; evidence may be insufficient | Statuses P and I; maturity 0 |
| L-4 Validated | Measured under a stated method on a named workload | §13.2; maturity 1 to 3 |
| L-5 Commercially proven | Customers adopt and retain it on that evidence | CS-07 to CS-09 |

Three unrelated "P" scales exist and must not be mixed:
- **Implementation priority** P0 to P5 (`architecture.md` §36): build order.
- **Finding severity** P0 to P3 (§8): defect seriousness.
- **Scenario test priority** P0 to P3 (`scenario-matrix.md`): test ordering.

Three unrelated "H" series exist:
- `H01`–`H20`: hardening requirements (PS §52).
- November `H1`–`H7`: study decisions, none adopted. Written here as `NOV-H1` to `NOV-H7`.
- C-05 `H1`–`H8`: that unit's recorded approvals. Written here as `C05-H1` to `C05-H8`.

### 0.2 Evidence basis

| Package | SHA-256 |
|---|---|
| `EAIOC-WHOLE-PRODUCT-BASELINE-AUDIT-2026-12-05.zip` | `5d357fe3f005865d7053c687ad42855f91f81ca0394e702179b52226973b58e6` |
| `EAIOC-REPOSITORY-SOURCE-SUPPLEMENT-2026-12-05-r2.zip` | `f56183f101608707de53e26e24e1f25547f191d34f9ba2c6187de3372a6f7d2f` |

Both packages are outside the repository, in `D:\GenAI\Practice\Tok_Agent_evidence_backup\`. Their durability is a risk (EAF-028).

Version 0.5 also uses `EAIOC_Master_Plan_v0.4_Detailed_Review_and_Required_Corrections.md` (SHA-256 `087dc745f67c5b33d1a97123f7a54fc03da791f7f392c45236175329e18bbef7`, in `Tok_Agent_evidence_backup\EAIOC-MASTER-PLAN\`), an AI review. State facts dated 2026-12-05 were not re-audited.

Working tree at drafting: five modified, uncommitted files (`.vscode/settings.json`, `CLAUDE.md`, `control_plane/core/ContextEngineFoundation.md`, `docs/execution-plan.md`, `docs/execution-plan-p0-steps.md`). The committed execution plan is **v1.1.42**. The working-tree execution plan is **v1.1.44**, which is not part of commit `a573c54`.

### 0.3 Evidence limitations carried into this plan

| ID | Limitation |
|---|---|
| EL-A | No requirement is classed "implemented and evidenced" under the audit's strict standard. This does not mean no software works |
| EL-B | The 80 capability rows mix parent groups and child details; they are not 80 projects |
| EL-C | Of 138 requirements, implementation or test linkage is: none named for 84, inferred for 49, unresolved for 5 |
| EL-D | Finding evidence is mixed: mechanically checked, inferred, and externally reported |
| EL-E | The audit is whole-product in scope but not an exhaustive behavioural review. Nothing was built, run or tested by the audit |
| EL-F | Some final audit report text changed after its last Architect and Verifier review |
| EL-G | The September and November studies are historical. The audit made no official-source check. §7 of this plan records a limited standards check made on 2026-12-05; no market, price or competitor claim was re-checked |
| EL-H | Two different sets of nine commits exist. **Set 1:** nine commits ahead of `origin/main`. **Set 2:** nine older commits already on origin but not recorded in the execution plan (`83b6c44`, `1a7a525`, `54e6251`, `b600470`, `166517b`, `425e894`, `c9e86e7`, `a97d9a1`, `d1f7b00`) |
| EL-I | Supplement reviewer note: EAF-026 describes wording present in plan v1.1.39/40 and gone from v1.1.42; EAF-044 is broader than its evidence (unit-level security, tenant-isolation and redaction tests do exist) |

## 1. Authority and single-plan hierarchy

### 1.1 Intent

One product, one master plan, one controlled delivery sequence. This document is the **proposed** overarching programme plan: it states product scope, delivery milestones and programme-level governance rules across product and architecture. It does not override technical sources (§1.3.3). It is not a second roadmap: its milestones are outcome and acceptance groupings over the existing work items and priority tiers.

### 1.2 Layers

| Layer | Document(s) | Answers | Owns |
|---|---|---|---|
| L1 Master plan (this file, if approved) | `EAIOC_Master_Product_Architecture_Governance_Delivery_Plan_*` | Why, what, for whom, which outcomes, in what milestone dependency | Product scope classification, milestones, success criteria, cross-cutting lifecycle rules |
| L2 Technical sources | Problem statement, Engineering Specification, `architecture.md`, `interfaces.md`, `conventions.md`, `edge-cases.md`, `scenario-matrix.md`, the downstream documents, `docs/adr/` | What must be built and how it must behave | Requirements, contracts, conventions, decisions |
| L3 Operational control | `docs/execution-plan.md` (runbooks are companions) | What may be executed now, by which command, with which evidence | Work units, gates, authorization, execution state, source-gap register |
| L4 Sequencing elaboration | `docs/implementation-plan.md` | Build order inside tiers P0 to P5 | Tier elaboration and capability lifecycle |
| L5 Evidence and status | Test reports, evidence records, `docs/requirements-traceability.md` | What is proven | Evidence |

### 1.3 Rules that prevent competing authority

1. **No authorization from this plan.** A milestone, its entry or its acceptance never authorizes code, a unit, a commit, a push, a provider call or spend. Only the commands of execution plan §18.11 to §18.20, §19.2.4 and §18.14.9 do.
2. **No unit state here.** Where this plan states a unit's state, it is a dated copy. The execution plan wins.
3. **No technical override.** This plan never changes a requirement or contract. Documented precedence is unchanged: Problem Statement > Engineering Specification > Architecture > Interfaces > `conventions.md` (`conventions.md` header), and the tier list in execution plan §4. Where documents do not state a precedence, a conflict is a HUMAN DECISION; none is invented.
4. **Conflict handling.** If this plan differs from an L2 or L3 source, the source stands, the difference is recorded as a finding (§8), and this plan is corrected or a human changes the source through that source's own correction process.
5. **Priorities.** This plan adds no priority scale. Tiers P0 to P5 stand. A change in tier order needs a recorded human decision and then an update of `architecture.md` §36 and `implementation-plan.md`.
6. **Identifiers.** Milestone IDs (`MS-nn`) are not unit IDs and are never used in an `Execute` or `Approve` command.
7. **No further master plans or roadmaps.** Change this document through version updates (§16.4). A retained earlier version is history, not a second plan; only the highest version is under review.
8. **Migration is separate.** Making this plan the programme authority, or moving any content out of the execution plan, requires a formally reviewed and human-approved migration. None is proposed for execution here.

### 1.3a Existing sequencing text and how it relates

| Existing text | What it keeps | Relationship to this plan |
|---|---|---|
| `execution-plan.md` §18, §19 | Registered P0 and P1.1 units and their authorization | Unchanged and controlling |
| `execution-plan.md` §20 to §23 (P2 to P5) and §48 (release sequencing) | Existing tier and release statements | Unchanged. Milestones group them; a difference is handled under §1.3.4 |
| `architecture.md` §34 rollout phases | Rollout method | Used inside milestones (§13.1), not replaced |
| `architecture.md` §36 and `implementation-plan.md` §6, §7 | Tiers, lifecycle, default sequencing | Unchanged |
| `docs/execution-plan-p1-steps.md` | Operator runbook, based on an older plan version (EAF-032) | Companion only; not a roadmap |

### 1.4 What approval of this plan would and would not do

| Would | Would not |
|---|---|
| Adopt the scope classification, milestone structure, lifecycle rules and success-measurement method named in the approval | Authorize or approve any unit, gate or capability |
| Record that SC-3 items inside a milestone stay conditional on their own decision | Adopt any SC-3 item, even though a milestone lists it |
| Allow the proposed registers (§16.3) to be created by a separate instruction | Accept any ADR |
| Set the product-level acceptance questions per milestone | Close any source gap, finding or decision |
| | Adopt any November study proposal not named in the approval |

## 2. Product vision and anti-scope

### 2.1 Vision (SOURCED: problem statement)

- Product: "a production-ready, enterprise-grade optimization control plane for LLM-powered applications, autonomous agents, developer/coding agents, and multi-agent/sub-agent systems."
- Central design principle: "Make tokens count instead of merely counting them."
- "The framework must not be treated as a simple prompt-compression utility."
- "It must continuously decide the cheapest safe execution strategy that satisfies the required quality, latency, security, and reliability constraints."
- Problem: "uncontrolled inference consumption caused by unnecessary, duplicated, stale, low-value, poorly positioned, or repeatedly processed information."
- Two axes: token volume and token economics.
- Success rule: no optimization succeeds on token reduction alone; it needs acceptable quality and measurable net value.
- Developer/coding-agent optimization is "a FIRST-CLASS PRODUCT REQUIREMENT."
- The final audit question: "Can we prove the result?"

### 2.2 Foundational rule (operator statement for this plan, consistent with the sources above)

**Cheapest safe execution that achieves the intended outcome while preserving quality, correctness, security, policy, latency, reliability and compliance.**

Objective function (SOURCED, `architecture.md` §4): minimize total safe inference cost subject to quality, correctness, security, reliability, latency, freshness, compliance and task completion.

The product may decide that no model call is needed.

### 2.3 Product objectives preserved

| # | Objective | Anchor |
|---|---|---|
| 1 | Provider-neutral enterprise control plane | OBJ-013, NFR-005 |
| 2 | Generic LLM applications | PS §4 |
| 3 | Autonomous and tool-using agents | OBJ-004, OBJ-006, OBJ-010 |
| 4 | Developer and coding agents | OBJ-030, `architecture.md` §22 |
| 5 | Multi-agent and sub-agent systems | AC-028, OBJ-032 |
| 6 | Full execution-lifecycle optimization | OBJ-015 to OBJ-022 |
| 7 | Context, agent/workflow and inference optimization | `architecture.md` §7 |
| 8 | Independent governance and enforcement | OBJ-024, OBJ-027, SEC-011 |
| 9 | Quality-constrained economic optimization | OBJ-026, AC-033 |
| 10 | Integration with existing providers, frameworks and infrastructure | OBJ-035, H20 |

Four environments share one optimization core. There is no separate optimizer per surface.

### 2.4 What EAIOC must not become, and what stays in scope

**Must not become:** a prompt-compression utility, a token counter or reducer, a generic gateway, a replacement agent orchestrator, or a model-serving infrastructure platform.

**Excluded (PS §52.20, H20):** replacement agent orchestrator; model-training system; model-runtime infrastructure; provider infrastructure; general-purpose developer IDE; replacement user experience for coding agents.

**Required, not removable on the strength of research advice:** API/LLM gateway-proxy integration (PS §4) and dashboards and reports (PS §12, §30). The September and November advice not to build competing products stays an unadopted recommendation. Dropping either requires a problem-statement change (D-48).

**Boundary reconciliation (HUMAN DECISION, D-48):** gateway-proxy is one integration mode of the control plane. It does not make EAIOC a gateway product. How it is delivered (own implementation or on an existing gateway) is open.

### 2.5 Customer questions the product must answer per production request

What was sent, removed, compressed, reused and cached? Which model ran and why? Which calls were avoided? What did optimization cost and save? Did quality remain acceptable? Can it be proved?

## 3. Current engineering state (AUDIT, 2026-12-05)

### 3.1 What exists

| Topic | State |
|---|---|
| Software | Java 25 / Spring Boot single-module control plane; 123 production and 96 test Java files |
| Request path | Duplicate check, port presence, sanitize, assembly overhead, pre-assembly gate, assemble, post-assembly gate, provider call, output controls, in-memory ledger, reconciliation |
| Entry points | `EaiocApplication` (context only, no service API); `EaiocCli` (one request per process) |
| Provider | One Anthropic Messages adapter; single user message; no retry, streaming or cache hints |
| Persistence | None; process memory |
| Optimization delivered | One: exact duplicate-block removal, default off, interim and unregistered |
| Defaults | No price, tokenizer, overhead figure or provider; a bare start refuses every request |
| Savings or quality evidence | None on real data. Every real ledger entry is `verified = false` |
| Test evidence | 819 unit tests (0 failures, 0 errors, 3 skipped) and 17 packaged tests, saved from the final C-05 build. Not re-run by the audit or by this plan |
| Live provider | One live call reported by the operator; no primary artifact retained |
| Production readiness | Not supported by any evidence |

### 3.2 Requirements, capabilities, findings, decisions

| Register | Content |
|---|---|
| Requirements | 138 IDs: 95 designed but not implemented; 26 partially implemented; 10 implemented but insufficiently verified; 6 blocked; 1 insufficient evidence; 0 implemented and evidenced |
| Capabilities | 80 historical IDs (§4, Appendix B) |
| ADRs | 7 documents: 6 PROPOSED, 1 ACCEPTED; 5 candidate decisions without documents |
| Findings | 54: severity P0 = 2, P1 = 15, P2 = 32, P3 = 5 |
| P0 gates | Capability Gates P0.1 to P0.6 recorded as human-approved. They cover six substrate capabilities, not all eight `architecture.md` §36 P0 items: Quality evaluation and Observability have no delivered capability (D-05) |
| Maturity | Every optimization technique is at Level 0 (`architecture.md` §42) |

### 3.3 Three facts the programme must confront

1. **The central product claim is untested.** There is no verified measurement chain, no quality evaluator and no native-optimized baseline arm (EAF-001, EAF-005, EAF-039).
2. **Security intent is not enforced where requests execute.** Declared PII, model allow/deny lists and residency are refused only by the CLI, not by the central layer (EAF-006). Instruction roles are lost at the provider boundary (EAF-007). These come from static source reading and were not demonstrated at runtime.
3. **The record has drifted from the product.** Set 2 commits are unrecorded, the latest plan versions are uncommitted, and several status documents are stale (EAF-019, EAF-020, EAF-022, EAF-023).

## 4. Product capability architecture

### 4.1 Structure

Three levels: **product domain** (`PD-A` to `PD-H`) → **capability group** (`MPG-xx`, PLAN PROPOSAL) → **historical capability** (`CAP-001` to `CAP-080`, meaning unchanged). Appendix B is the full cross-reference.

ID rules (PLAN PROPOSAL):
- A `CAP` ID keeps the meaning it has in the final 2026-12-05 register. It is never reused or redefined.
- Earlier audit snapshots differ: in the frozen v1 register, `CAP-069` also listed gateway and dashboards as items not to build; that wording was corrected and must not be cited. `CAP-070` to `CAP-080` did not exist in v1.
- `CAP-078` is a detail of group row `CAP-040`; `CAP-079` and `CAP-080` are details of `CAP-042`. They are not separate projects.
- New candidates are numbered `NEW-nn` until a controlled capability register is approved.

### 4.2 Domains and groups

| Group | Domain and name | Members | Customer value | Scope class | Key dependencies | Milestone |
|---|---|---|---|---|---|---|
| MPG-A1 | PD-A Optimization decision and overhead control | CAP-036, 037, 038, 065 | Optimize only when it pays; safe `DO_NOT_OPTIMIZE` | SC-2; CAP-065 pull-forward SC-3 | Measurement truth; quality evaluator | MS-04A (guard), MS-04D |
| MPG-A2 | PD-A Learning and experimentation | CAP-043, 067, 076 | Prove, roll out and roll back safely | SC-2; CAP-067 SC-3 | Evaluator; baseline arm | MS-02, MS-03, MS-07 |
| MPG-B1 | PD-B Request context intake and assembly | CAP-004, 006, 013, 015, 019, 031, 066 | Smaller, cache-stable prompts without losing mandatory content | CAP-004/006 SC-1; CAP-013 SC-4 (unregistered); rest SC-2; CAP-066 SC-3 | `SOURCE-GAP-EXECPLAN-44`; D-25 | MS-01, MS-04A, MS-04C |
| MPG-B2 | PD-B Context lifecycle and compression | CAP-016, 020, 022, 023, 033, 034, 039, 071, 072, 073 | Bounded context growth; reversible changes | SC-2; CAP-023 blocked | `SOURCE-GAP-EXECPLAN-44`, `-45`, `-46` | MS-04A, MS-04C, MS-04D |
| MPG-B3 | PD-B Retrieval, ranking and memory | CAP-017, 030, 058, 074 | Only useful evidence reaches the model | SC-2 | Identity; evaluator | MS-04A, MS-04C, MS-04D |
| MPG-B4 | PD-B/F Caching | CAP-014, 026, 027, 040, 078 | Safe reuse; avoided calls | SC-2 | ADR-0001; identity; authorization at read | MS-04A, MS-04B, MS-04D |
| MPG-C1 | PD-C Agent and tool execution economics | CAP-018, 029, 041, 042, 079, 080 | Fewer wasted steps and tool tokens | SC-2 | Agent integration path; execution truth | MS-04A, MS-04B, MS-04D |
| MPG-C2 | PD-C Multi-agent and developer agents | CAP-045, 059 | Savings where agent spend is highest | SC-2 | Integration feasibility tiers | MS-04A onward (CAP-045), MS-04D |
| MPG-C3 | PD-C Execution truth and coordination | CAP-054, 057, 077 | Correct behaviour when state changes mid-run | SC-2; CAP-077 partial | ADR-0002, ADR-0006 | MS-01, MS-04D |
| MPG-D1 | PD-D Provider interface and intelligence | CAP-010, 011, 064; NEW-03 | Portability; current capability and price facts | CAP-010 SC-1; CAP-011 SC-4 (unregistered); CAP-064, NEW-03 SC-3 | ADR-0005; Requests A and B | MS-01, MS-02, MS-03 |
| MPG-D2 | PD-D Model, reasoning, batch and output control | CAP-007, 021, 024, 025, 028, 032, 035 | Cheapest sufficient model and effort | CAP-007 SC-1; rest SC-2 | Evaluator; capability registry | MS-01, MS-04A to MS-04C |
| MPG-E1 | PD-E Identity, policy and spend | CAP-005, 046, 051; NEW-01 | Enforceable limits that cannot be bypassed | CAP-005 SC-1; CAP-046 SC-2; CAP-051 SC-2 and SC-4 (blocked, no owner); NEW-01 SC-3 | D-17, D-28; ADR-0002 | MS-01, MS-05A, MS-05B |
| MPG-E2 | PD-E Data protection and content trust | CAP-047, 050, 075 | PII, retention, erasure, injection defence | SC-2 | Identity; classification mapping | MS-05A, MS-05B |
| MPG-E3 | PD-E Action trust, audit and self-protection | CAP-048, 049, 052, 055, 056 | Safe tool use and irreversible actions; evidence; calibrated verdicts | SC-2 | ADR-0004 | MS-02, MS-05A, MS-05B |
| MPG-F1 | PD-F Usage, cost and outcome measurement | CAP-001, 002, 003, 063; NEW-02 | Trustworthy numbers | CAP-001/002 SC-1 (partial); CAP-003 SC-2; CAP-063 SC-3 (formalizes OI-005, AC-033) | `SOURCE-GAP-EXECPLAN-11`, `-12`, `-15` | MS-01, MS-02, MS-03 |
| MPG-F2 | PD-F Native-baseline proving | CAP-062 | Savings claims a buyer can believe | SC-3 | NOV-H2 (D-03) | MS-03 |
| MPG-G1 | PD-G Platform, integration and delivery | CAP-009, 012, 053, 060, 061 | Adoptable without rewriting applications | CAP-009 SC-1; CAP-012 SC-4 (C-05 pending); rest SC-2 | ADR-0003; D-27, D-48 | MS-01, MS-06 |
| MPG-G2 | PD-G Observability and dashboards | CAP-008, 070 | Operators and executives can see and act | SC-2 (required) | ADR-0004 | MS-02, MS-06 |
| MPG-H1 | PD-H Inference-serving infrastructure | CAP-044 | Integration and measurement only | SC-5 deferred; infrastructure implementation excluded (H17) | A validated customer requirement | None (deferred) |
| MPG-X | Cross-cutting: positioning and anti-scope | CAP-068, 069; NEW-04 | Clear identity and boundaries | CAP-068 SC-4; CAP-069 SC-5 excluded; NEW-04 SC-3 | D-02, D-33 | MS-05B, MS-07 |

### 4.3 New capability candidates (PLAN PROPOSAL, SC-3)

| ID | Candidate | Why the 80-row register does not cover it | Insertion point |
|---|---|---|---|
| NEW-01 | Central policy authority (store, retrieval, precedence, ownership) | CAP-005 is a budget gate; no policy authority exists (EAF-012; `SOURCE-GAP-EXECPLAN-32`, `-33`) | Design before CAP-046; entry condition for MS-05B |
| NEW-02 | Evidence retention and reproducibility | No capability row; evidence lives in volatile places (EAF-028) | MS-02, before any proving run |
| NEW-03 | Provider pricing and tokenizer intelligence | Requests A and B are open; CAP-064 covers capabilities and drift, not certification of a tokenizer or currency basis | MS-02 |
| NEW-04 | Standards and compliance mapping | No mapping exists (EAF-042) | Begin as documentation work before MS-05A design |

### 4.4 Value and exclusion test

A new capability is admitted only if it names a customer value, a requirement (or a proposed one), a measurable effect and its dependencies. Existing registered capabilities are retained even where that link is not yet shown; Appendix A lists those with no mapped requirement. Some already run (for example CAP-004 and CAP-012); each needs a requirement link before further enablement, acceptance or any claim that depends on it. The November domain view (core, high-value conditional, native-first, experimental, infrastructure, deferred) is a historical proposal and is not applied as scope here.

## 5. Architecture, contracts and technical controls

### 5.1 Architecture preserved (SOURCED)

- Three optimization layers (agent/workflow, context, inference/serving) governed by the Optimization Intelligence layer.
- Planes: Governance/Safety, Execution Truth, Optimization Intelligence, Execution Adapter (`architecture.md` §47).
- Execution truth over time (`architecture.md` §46): versioned, resumable, reconcilable execution.
- Layer 3 is detection, routing, negotiation and measurement only (H17).
- Roles are distinct and recorded per decision: **advisor, enforcer, execution owner** (H02, AC-040). Never assume ownership of agent planning or side effects without explicit integration.

### 5.2 Invariants every milestone keeps

1. Provider neutrality in core code; provider data only behind adapters and opaque `provider_hints`.
2. Optimization fails open to the unoptimized path only when the request remains authorized and compliant; authorization, policy and PII failures fail closed.
3. Reasoning budget is never reduced only to hit a token target.
4. `tenant_id` is the first namespace component of every key, record and event.
5. Savings are never fabricated; unverified values are excluded.
6. Security-classified content is never pruned, compressed or deduplicated away.
7. Research or vendor percentages are validation targets, not guarantees.
8. Full conversation history is never replayed to a sub-agent.
9. Budget results never substitute for authorization (SEC-011).
10. Governance decisions are never inferred from cost or ROI signals.

These are targets. §3.3 records where current code does not meet them.

### 5.3 Architecture and contract gaps that gate milestones

| Gap | Evidence | Needed decision | Gates |
|---|---|---|---|
| Central-layer enforcement of declared security and policy fields | EAF-006 | D-32 | MS-01 exit |
| Instruction roles across the provider port | EAF-007 | D-25, MISSING-04 | MS-01 exit |
| `bypassOptimization` accepted and ignored | EAF-008 | Correction unit | MS-01 exit |
| Identity and tenant scope owner | EAF-002; `SOURCE-GAP-EXECPLAN-45` (blocks `EXE-P1.1.B`), `-46` to `-53` | D-17, MISSING-03 | MS-05A; later isolation-bearing units |
| Security-classified mapping onto context items | EAF-055; `SOURCE-GAP-EXECPLAN-44` | D-45 | MS-05A; any removal or compression in MS-04A |
| Logical versus model-admitted context | EAF-036; OBJ-018 | Contract realization | MS-04A |
| Policy authority | EAF-012 | D-28 | MS-05B |
| Durable ledger, audit and state | EAF-010 | ADR-0002 | MS-05B |
| Uncertain-execution recovery | EAF-045 | D-26 | MS-06 |
| State components needed by pruning and soft reset | `execution-plan.md` §19.1 HDR-12; `SOURCE-GAP-EXECPLAN-40` | Subset design (CIG, CVM, CEC) | CAP-016, CAP-022 |
| Verification of ledger entries when stages do not exist | `FieldSourceMatrix.md` §3; `SOURCE-GAP-EXECPLAN-12`, `-15` | MPD-11 | MS-02 |
| Execution-state portability | EAF-053; H16, AC-053 | Design | MS-04D |
| Synchronous, precomputed or hybrid decision path; library or service | OBJ-023 | D-27, MISSING-02 | MS-06 |
| Memory hierarchy conflict rule (agent memory versus control-plane truth) | OBJ-031, H09; September S12 | Design; adopt H09 authority rule | MS-04D |

### 5.4 Implementation modes

`architecture.md` §33 lists a Python SDK/library, CLI, API/middleware service, prompt-assembly drop-in, agent-orchestration middleware and CI/CD action. PS §4 additionally requires gateway proxy, MCP services and agent-harness integration. The implementation is Java. How a Python SDK mode is satisfied, and by what, is a HUMAN DECISION (MPD-09).

## 6. Market position and competitor intelligence

All market content below is historical (September and November 2026), mostly from secondary sources, and UNVERIFIED unless stated. It guides questions, not claims.

### 6.1 September 2026 study (EAIOC-STRAT-001, non-authoritative)

Recommended identity: "Agent Execution Governance & Verified Optimization Economics". Moat candidates: verified net-savings accounting, execution-state model, coding-agent focus. Wedge ranking: coding-agent optimization; agent and sub-agent economics; state-aware recovery; policy-aware optimization; cross-provider routing.

| September finding | Disposition in this plan | Where |
|---|---|---|
| Data-subject erasure | Requirement adopted on paper (H07, SEC-013); not built | MS-05B |
| Prompt injection | Adopted on paper (H14, SEC-016); not built | MS-05A |
| Bounded latency overhead | Budgets required (H03, NFR-014); no numeric SLA | MS-05B design; MS-08 acceptance |
| Verifier reliability | Adopted on paper (H06); not built | MS-02 |
| Hard spend circuit breakers | Adopted on paper (H05, SEC-011); not built | MS-05B |
| Advisor/enforcer/executor boundary | Adopted on paper (H02) | MS-06 |
| Coding-agent interception feasibility | Adopted on paper (H08); not built | MS-06 |
| Memory hierarchy conflict resolution | Authority rule adopted (H09); six-layer rule not confirmed | MS-04D |
| Human approval for irreversible operations | Adopted on paper (H13, SEC-015) | MS-05B |
| Serving-layer integration | Integrate or route around (H17) | Deferred (MPG-H1) |
| Execution-state portability | Adopted on paper (H16) | MS-04D |
| Providers absorbing context and memory | Highest strategic risk; not a requirement | §14 R-01 |
| Build versus integrate | Unadopted recommendations (§6.3) | D-48, D-23 |
| Pull minimal decision gate earlier; split logging from dashboards | Not adopted | MPD-07 |
| Reflection mistaken for waste | Adopted on paper (H10) | MS-04D |
| LangGraph as analogue; narrow sub-agent-economics competitor; unvalidated formulas; control-plane name collision; profile upkeep; reconciliation overhead; self-monitoring; 500K soft-reset default; citation hygiene | Open; carried to competitor watch or validation | §6.5, MS-04A, MS-05B |

Further September concerns still open: sensitivity taxonomy; encryption at rest; audit tamper evidence; sub-processor disclosure; active data residency; expired-state policy and concurrent co-driving; tool-metadata manipulation; irreversible effects of superseded executions; decision-staleness and fail-restrictive invariants; monorepo and live editor state.

Disposition of those ten concerns (PLAN PROPOSAL; each stays open, has no requirement of its own unless one is named, and enters work only through §16.2):

| Concern | Where it is taken up | Related requirement, finding or decision | Needed human decision |
|---|---|---|---|
| Sensitivity taxonomy | MS-05A design | SEC-012; CAP-047; D-45 | D-45 |
| Encryption at rest | MS-05B design; verified at MS-06 persistence | ADR-0002 | Requirement to be proposed |
| Audit tamper evidence | MS-05B durable audit; verified at MS-08 | CAP-052; EAF-027 | D-35 |
| Sub-processor disclosure | MS-05B data-flow inventory; published at MS-09 | D-33 | D-33 |
| Active data residency | Enforce or refuse at MS-01; active control designed at MS-06 | D-32 | D-32 |
| Expired-state policy and concurrent co-driving | MS-04D | CAP-054, CAP-057; ADR-0006 | none yet |
| Tool-metadata manipulation | MS-05A screening and tool trust | SEC-014, SEC-016; CAP-048, CAP-050 | none yet |
| Irreversible effects of superseded executions | MS-05B approval gate; MS-04D execution truth | SEC-015; CAP-049, CAP-057 | D-26 |
| Decision-staleness and fail-restrictive invariants | MS-05A stale-result slice; MS-04D | OBJ-021 | none yet |
| Monorepo and live editor state | MS-06 feasibility tiers | CAP-053; AC-046 | D-02 |

### 6.2 November 2026 revalidation (proposal package; nothing adopted)

Its verdict, "CONTINUE WITH STRATEGIC REPOSITIONING" with a prove-before-further-investment gate on P1 techniques, has **not** been accepted or rejected (D-01).

| November item | Existing coverage | Classification here | Milestone |
|---|---|---|---|
| Native provider caching and context management | CACHE-005 | Integrate, do not rebuild: SC-3 emphasis | MS-04A |
| Provider-native capabilities (batch, reasoning controls, structured output) | TECH-015, 017 to 019 | Native-first where sufficient: SC-3 | MS-04A to MS-04C |
| Cross-provider routing | TECH-013, 014 | SC-2; differentiate through verified quality | MS-04B |
| Native optimization baseline | None (`eval.md` baseline is the unmodified pipeline) | SC-3; D-03 | MS-03 |
| Agent and delegation economics | AL/AR design | SC-2; validate on one workload | MS-04D |
| Tool-result caching | TECH-012 | SC-2; authorization and freshness keys | MS-04B |
| Optimization overhead | OI-002, AC-019, NFR-009 | SC-2; earlier guard is SC-3 | MS-04A |
| Model capability registry | `provider-matrix.md`, CAR, FTR, profiles | SC-3; reconcile with existing types before adding (D-30) | MS-03 |
| Controlled experimentation | EL-001 to EL-005 | SC-2 | MS-07 |
| Three-arm proving lab | None | SC-3 | MS-03 |
| Verified cost per successful outcome | OI-005, AC-033 | SC-2 objective; the measurement method is SC-3 | MS-03 |

Not adopted: candidate requirements for native-optimization detection, drift, deprecation, re-baseline equivalence, overhead cap and rollback; a `SCN-NATIVE-*` scenario domain; re-sequencing P1 context techniques after the proving experiment (NOV-H3, D-04).

### 6.3 Build, integrate or do not build (September, non-authoritative)

| Capability | Verdict then |
|---|---|
| Compression | Build orchestration; reference existing techniques |
| Routing and cascade; semantic cache; retrieval store; observability sinks; policy evaluation mechanics; provider adapters; tool protocol | Integrate, with EAIOC-owned safety, ranking, span and policy models |
| Prefix cache | Use the provider's |
| KV cache, batching, speculative decoding, quantization, orchestration | Do not build |
| Memory; tool/MCP optimization | Build |

An own Anthropic adapter exists under interim approval while ADR-0005 is PROPOSED (D-24).

### 6.4 Differentiation

**Primary hypothesis:** verified net-positive cost per successful outcome versus a competent provider-native optimized baseline, with quality and security preserved.

| Differentiator | Evidence today | Class |
|---|---|---|
| Verified net savings against a native baseline | None | Hypothesis |
| Honest accounting (no fabricated values) | Tested producer behaviour | Demonstrated at small scale |
| Provider and governance independence | One adapter; no governance plane | Hypothesis |
| Execution-truth model | None | Hypothesis |
| Agent and coding-agent economics | None | Hypothesis |

The two studies differ on first workload (September: coding agents; November: tool-using enterprise agents and RAG), identity wording, strictness of the proof gate, and the weight of execution truth. None of these is resolved (D-01, D-02).

### 6.5 Competitor and market watch

| Category | Named in the studies (UNVERIFIED) | Question to answer from official sources |
|---|---|---|
| Native provider features | Anthropic context editing and compaction; OpenAI, Google caching and batch | What does a competent customer get without EAIOC? |
| Gateways and routers | LiteLLM, Portkey, OpenRouter, Cloudflare, Vercel AI Gateway, Kong, Bifrost, TrueFoundry, Azure API Management | Which governance, budget and cache features overlap? |
| Agent frameworks | LangGraph | Which state and control features overlap? |
| Observability and evaluation | Langfuse, LangSmith, Braintrust, Arize | Integrate or compete? |
| FinOps and hyperscaler tooling | As listed in September §C | Who owns spend governance today? |

Refresh rule (PLAN PROPOSAL): before a milestone that depends on a claim, re-verify it from the vendor's own documentation, and record source, URL, access date, version, claim, confidence and the decision it informs. Reviews happen at least at each milestone entry.

### 6.6 Verification actions before adopting any claim (NOV-H6, D-34)

| ID | Verify | Due before |
|---|---|---|
| MV-01 | Current provider prompt-cache, compaction and tool-result-clearing behaviour, including whether reported input tokens include cached tokens | MS-02 entry for the token-inclusion rule; MS-03 entry for the rest |
| MV-02 | Current prices, including cached, batch and cache-write rates, from official price pages | MS-02 entry, and any earlier controlled provider run |
| MV-03 | Model availability, deprecation dates and capability limits | MS-02 entry, and any earlier controlled provider run |
| MV-04 | Native reasoning-effort and structured-output controls | MS-03 entry |
| MV-05 | Competitor features and ownership claims | MS-03 entry |
| MV-06 | Published routing and compression research that was cited without being read | MS-04B entry |

D-34 records whether and how this verification is done. Until a price has been verified it is UNVERIFIED: it may be used in offline tests and to refuse a request, never in a verified cost, an economic comparison or a claim.

### 6.7 Pricing verification control (PLAN PROPOSAL)

| Element | Rule |
|---|---|
| Source | The provider's own official price page or the signed agreement that governs the account |
| Provider and model mapping | One record per provider, model identifier, price tier and region where the provider distinguishes them; an alias is resolved to the identifier the provider result reports |
| Currency | The currency stated by the source. No conversion and no assumed USD. The currency of **policy cost limits** is a different question, Request A (D-19), which stays a human decision |
| Effective date | Effective date from the source, access date, and a pricing version identifier carried into each record that uses it |
| Verification frequency | At MS-02 entry; before each controlled provider run and proving run; at each milestone entry that depends on price; and on any provider price or model change notice. A maximum age is set under MPD-14 |
| Evidence retention | The retrieved source (or a dated extract with URL) is retained with the pricing version (D-35) |
| Unknown or unavailable price | The cost member is NOT_MEASURED, never zero; a hard cost cap blocks as today; no comparison uses it |
| Deviation | Using an estimated or stale price, or a negotiated price not evidenced by the signed agreement, needs a recorded approval naming the assumption, its owner and its expiry; the result is labelled and supports no claim without that label |

No price is stated by this plan.

## 7. Standards and security applicability

### 7.1 Method

A mapping is not conformance. **No certification or compliance is claimed or implied.** Applicability below is a PLAN PROPOSAL. "Observed" means read on the named page on 2026-12-05 by a fetch tool; it is not a review of the document's content, and no clause-level mapping has been done. "Partly observed" means the page was read but did not state every field recorded.

### 7.2 Source register

| Ref | Official source | Version and date | Type | Verification state |
|---|---|---|---|---|
| ST-01 | OWASP Top 10 for LLM Applications, `genai.owasp.org/top-10-for-llm-applications-2026/` | 2026 edition. Date 2026-08-04 from the project repository README (`GenAI-Security-Project/GenAI-LLM-Top10`); the OWASP page states no date | Community risk list | Edition observed; the site's `/llm-top-10/` URL still shows 2025 |
| ST-02 | OWASP Agent Control Standard, `genai.owasp.org/resource/agent-control-standard/` and its GitHub repository | Resource page dated 2026-09-01. Repository: release 0.1.6 implementing specification v0.1.0; v0.2.0 targeted March 2027; no v1.0 date | Early community specification | Observed; maturity is early |
| ST-03 | NIST AI RMF 1.0 (NIST AI 100-1), `nist.gov/itl/ai-risk-management-framework` | 2023-01-26; page states a revision is under way | Voluntary framework | Observed |
| ST-04 | NIST AI 600-1 Generative AI Profile (same page) | 2024-07-26 | Voluntary profile | Observed |
| ST-05 | Model Context Protocol specification, `modelcontextprotocol.io/specification/2026-07-28` | Revision 2026-07-28. The page states neither a date nor "latest stable"; `/specification/latest` served the same content | Protocol specification | Identifier observed; stability not confirmed |
| ST-06 | OpenTelemetry GenAI semantic conventions, `github.com/open-telemetry/semantic-conventions-genai` | No release or status stated on the observed pages; secondary sources report "Development" | Telemetry convention | NOT VERIFIED for status |
| ST-07 | MITRE ATLAS, `github.com/mitre-atlas/atlas-data` | Monthly content versions; current version not determined | Threat knowledge base | NOT VERIFIED |
| ST-08 | ISO/IEC 42001, `iso.org/standard/42001` | Secondary sources report 2023, edition 1; official page refused the fetch | Management-system standard | NOT VERIFIED officially |
| ST-09 | EU AI Act, Regulation (EU) 2024/1689, European Commission policy page `digital-strategy.ec.europa.eu/en/policies/regulatory-framework-ai` | Entered into force 2024-08-01; applicable 2026-08-02 with exceptions; Annex III high-risk rules extended to 2027-12-02, Annex I to 2028-08-02; omnibus in force 2026-07-27 (page updated 2026-11-27) | Regulation | Observed on the Commission page; the Official Journal text was not read |
| ST-10 | GDPR, Regulation (EU) 2016/679 | Official page not retrieved | Regulation | NOT VERIFIED in this pass |
| ST-11 | PCI DSS, `pcisecuritystandards.org` | Page refers to v4.x; exact current version not stated | Industry standard | Partly observed |
| ST-12 | CCPA/CPRA, HIPAA, SOC 2 | Not retrieved | Regulation or attestation | NOT VERIFIED |
| CANDIDATE — unnumbered | OWASP Top 10 for Agentic Applications for 2026 (resource page title; the risk list page and the PDF cover read "OWASP Top 10 For Agentic Applications 2026"), on the OWASP Gen AI Security Project site: resource page `genai.owasp.org/resource/owasp-top-10-for-agentic-applications-for-2026/` (an alternate URL with a dated path, `genai.owasp.org/2025/12/09/owasp-top-10-for-agentic-applications-for-2026/`, served the same page); risk list page `genai.owasp.org/top-10-for-agentic-applications-2026/`; linked PDF `genai.owasp.org/wp-content/uploads/2026/11/OWASP-Top-10-for-Agentic-Applications-2026-12.6-1-1.pdf` (the resource page's own download link `genai.owasp.org/download/52117/?tmstv=1765059207` served a byte-identical file; hash in Appendix F). The PDF cover names "OWASP Gen AI Security Project - Agentic Security Initiative"; the web pages state no owning initiative | "2026" edition. PDF cover: "Version 2026", "December 2025"; the cover carries no revision number. Resource page: "December 9, 2025". Risk list page: no date for the document. The `uploads/2026/11` path and the "12.6" filename element are unexplained and are not asserted as a date or revision. No semantic version is stated | Community risk list | Observed (§7.1 vocabulary; the plan's "Observed" date of 2026-12-05 does not apply to this row, which carries its own access date 2026-12-12). Resource page, dated-path page, risk list page and the PDF were read by fetch; the PDF cover, contents and ten risk headings were read; this is not a clause-level review of the PDF. The risk list page text was cut off after its comments section (the ten headings and the download link were returned; the headings are also confirmed in the PDF). No later edition, correction or replacement notice found on the pages read or by one search on 2026-12-12. No dedicated repository found. Source candidate only: no adoption, conformance or mapping is implied |

`architecture.md` records that no specific regulatory regime applies unless the deployment establishes it (`SOURCE-GAP-ARCH-01`). That stays true until D-33.

### 7.3 Risk and requirement mapping

| Ref | Applicable product risk or control (proposed) | Requirement mapping | Implementation evidence | Gap | Verification action | Milestone |
|---|---|---|---|---|---|---|
| ST-01 | Prompt injection, sensitive disclosure, excessive agency, hidden context exposure, unbounded consumption, output handling, supply chain | SEC-001, 002, 012, 014 to 016; SEC-011; NFR-002 | Redaction, HTTPS, response cap (partial, unrelated to most items) | No threat model; no mapping | Map all ten 2026 risks to controls and tests | MS-05A |
| ST-02 | Runtime enforcement hooks, policy enforcement points, agent inventory | SEC-014, SEC-015, H02, H11 | None | Unassessed | Read specification v0.1.0; decide track, align or ignore (MPD-08) | MS-05A |
| ST-03, ST-04 | AI risk governance, measurement, accountability | H-series, NFR-006, NFR-010 | None | No mapping | Gap assessment against GOVERN, MAP, MEASURE, MANAGE and the profile | MS-05B |
| ST-05 | MCP integration mode, authorization, tool metadata trust | SEC-014; MCP mode in PS §4; DA-019 to 021 | None | Version not pinned | Pin a revision before any MCP design | MS-06 |
| ST-06 | Portable telemetry | NFR-006, AC-052 | Log lines only | No spans or metrics; ADR-0004 open | Check status; pin a version; adopt behind an adapter | MS-02 |
| ST-07 | Adversary techniques for threat modelling | SEC-016 | None | No threat model | Verify version; map to ST-01 threats | MS-05A |
| ST-08 | Organizational AI management system | None | None | Commercial choice | Obtain the standard; D-33 | MS-09 |
| ST-09 | Role and risk-class assessment of the product and its deployments; transparency and logging duties where they apply | SEC-008, SEC-009, NFR-010 | None | Not assessed | Legal assessment of role and risk class | MS-05B |
| ST-10, ST-12 | Lawful processing, erasure, retention, sub-processors | SEC-009, SEC-012, SEC-013, NFR-003 | None | No erasure or retention | Legal input; data-flow inventory | MS-05B |
| ST-11 | Cardholder data handling, if in scope | SEC-012 | None | Applicability undecided | Decide scope exclusion or controls | MS-05B |

### 7.4 Security programme (PLAN PROPOSAL)

1. Threat model before MS-05A design, covering the request path, adapters, tools, memory, caches and the evidence store.
2. Security test suite and dependency scan in CI (EAF-043, EAF-044).
3. Secrets: never in the repository or evidence. Credential-like files in the parent folder need a human decision (EAF-048, D-36).
4. Each external security claim names its requirement, test and evidence.
5. Re-verify every ST row at entry of the milestone that uses it, and after any version change.
6. Secrets and supply chain (MPR-08): the MS-05A threat model covers provider-credential custody, rotation, revocation, redaction and build dependencies. No requirement ID covers secrets handling today; one is proposed through §16.2. Proposed owners: CAP-061 for pipeline and dependencies (MS-01 onward), CAP-060 for credentials in service mode (MS-06). Credential handling for any live run is part of MPD-14 and applies before that run, not at MS-05A.

## 8. Issue, defect and remediation lifecycle (PLAN PROPOSAL)

### 8.1 One lifecycle

`Detection → Classification → Containment → Root cause → Impact analysis → Correction → Regression tests → Independent verification → Evidence → Closure`

| Stage | Required output | Who may perform |
|---|---|---|
| Detection | Finding record with source and evidence label | Anyone, including AI sessions |
| Classification | Severity, category, affected requirements and capabilities | Proposed by anyone; severity confirmed by the owner |
| Containment | Pause, guard, disable or restrict, with scope stated | Within existing authority only |
| Root cause | Cause and root-cause code, or "not yet known" | Owner |
| Impact analysis | Product, security, cost and dependency impact | Owner |
| Correction | A registered, authorized work item | Only under an execution-plan command |
| Regression tests | A test that fails before and passes after, or a stated reason none is possible | Implementer |
| Independent verification | Verdict by a reviewer who did not make the change | Independent reviewer |
| Evidence | Durable reference to commit, test output and verdict | Implementer and verifier |
| Closure | Recorded decision with residual risk | Named human approval authority |

### 8.2 Finding record

One field per line:

- **ID:** stable, never reused (`EAF-nnn` continues).
- **Source:** where it was found.
- **Evidence:** reference and label (verified, inferred, reported).
- **Requirements affected:**
- **Capabilities affected:**
- **Severity:**
- **Implementation priority:** the tier of the affected capability; separate from severity.
- **Root cause:**
- **Risk and product impact:**
- **Dependencies:**
- **Owner:**
- **Corrective action:**
- **Preventive action:**
- **Verification criteria:**
- **Residual risk:**
- **Approval authority:**
- **Status:** open, contained, in correction, in verification, awaiting closure, closed, accepted risk, withdrawn.

### 8.3 Severity (proposed definitions)

| Severity | Definition | Effect on work |
|---|---|---|
| P0 | Invalidates a central product claim, or a security or isolation failure that blocks a stream | The affected capability pauses |
| P1 | Material defect or gap | Correct before the dependent capability; release-claim rule below |
| P2 | Limited defect, contract or documentation divergence | Correct in the owning milestone, or accept with a recorded reason |
| P3 | Minor | Record; correct when convenient |

The existing register uses these severity labels; these definitions are new and need approval (MPD-05). The "effect on work" column is advisory: whether a unit is blocked or paused is governed only by the execution plan (§18.20.K and the unit's own rules) until it adopts these definitions.

**Release-claim rule (PLAN PROPOSAL):** no release claim is made while a P0 or P1 finding touches the claimed scope, unless a named human records a risk acceptance and the claim states the limitation.

### 8.4 Rules

1. No AI agent may downgrade, close, withdraw or accept the risk of a finding on its own authority. It may propose with reasons. Closure is human.
2. A genuine blocker pauses the **affected capability**, not the whole programme. Independent work continues only where it is already authorized.
3. After correction and verification, the planned sequence resumes. A pause never reorders tiers.
4. A source gap closes only when a source document is actually changed.
5. EAF-026 records two rule conflicts. The "treated as PAUSED" wording is gone from plan v1.1.42 onward; the conflict between "no unresolved material finding" and accepting carried findings remains. Resolve under D-06 before extending the lifecycle to new units.
6. History is preserved; corrections are added, not rewritten.

### 8.5 Where findings live

No findings register exists in the repository. The audit's `EAIOC_Master_Findings_and_Remediation_Register.csv` is outside it. Proposed: `docs/registers/findings-register.md` (§16.3), seeded from the 54 audit rows, not created by this task. Source gaps stay in their existing registers.

## 9. Architecture decision (ADR) governance

### 9.1 Lifecycle (PLAN PROPOSAL)

`CANDIDATE → PROPOSED → UNDER REVIEW → ACCEPTED or REJECTED → (later) SUPERSEDED or DEPRECATED`

Only a named human moves an ADR to ACCEPTED, REJECTED or SUPERSEDED. An interim approval for a unit is not acceptance.

### 9.2 When an ADR is required

An ADR is required when a decision is hard to reverse, affects a contract or more than one package, selects a technology or external dependency, changes a security, tenant, cost or availability property, or departs from a source document's stated approach. It is not required for naming, local refactoring, a single class design or test structure.

### 9.3 Required content

One field per line:

- **ID:**
- **Context:**
- **Problem:**
- **Requirements affected:**
- **Constraints:**
- **Alternatives:**
- **Consequences:**
- **Security impact:**
- **Cost impact:**
- **Operational impact:**
- **Decision:**
- **Approval:**
- **Implementation linkage:**
- **Verification:**
- **Review conditions:**

### 9.4 Current ADRs (statuses preserved)

| ADR | Subject | Status | Needed before |
|---|---|---|---|
| ADR-0001 | Cache and key-value store | PROPOSED | Cache invalidation slice (MS-05A); first cache (MS-04A) |
| ADR-0002 | Execution-truth state store | PROPOSED | Stale-result slice (MS-05A); durable ledger, audit and state (MS-05B; earlier if proving needs durability) |
| ADR-0003 | CI/CD platform | PROPOSED | CI (MS-01 exit) |
| ADR-0004 | Telemetry backend | PROPOSED | Telemetry and audit sink (MS-02) |
| ADR-0005 | Provider-adapter pattern | PROPOSED | A second adapter (MS-04B); now material because one adapter ships |
| ADR-0006 | Cross-execution coordination | PROPOSED | CAP-054 (MS-04D) |
| ADR-0007 | `FallbackAction` canonical definition | ACCEPTED | Already decided; no Java type realizes it yet |

### 9.5 Candidate decisions without ADR documents

| Candidate | Subject | Needed before |
|---|---|---|
| MISSING-01 | Implementation language and runtime (recorded in plan §6 as user-supplied) | MS-06 SDK decisions |
| MISSING-02 | Decision-path shape; library or service | MS-06 |
| MISSING-03 | Identity and tenant scope owner | MS-05A |
| MISSING-04 | Roles and system prompt through the provider port | MS-01 exit |
| MISSING-05 | Native-baseline and success-metric method (may be a document amendment instead) | MS-03 |

### 9.6 Linkage

Each accepted ADR names the requirements, contracts, work items and tests it governs. A unit that depends on a PROPOSED ADR states its interim path and the limit of that interim approval.

## 10. Execution governance and C-05 containment

### 10.1 Controls preserved from the execution plan

- Only an explicit command naming the unit authorizes it. "Continue", "proceed" or "next" never do.
- Test results, AI verdicts, commits and closed gates never authorize further work.
- Capability-path continuation (§18.20) never crosses into another capability.
- Every unit produces an AI Verification Report with one verdict before human approval.
- Post-Gate remediation units follow §18.14.9 common governance.
- `EXE-P1.1` units are strictly per unit.
- Commits hold only their unit's files. Nothing is pushed without instruction.
- AI review is evidence, never approval.

### 10.2 Governance work still needed (PLAN PROPOSAL)

| Item | Finding |
|---|---|
| A unit and state model for work beyond P0 and the two P1.1 units | EAF-025, D-06 |
| Resolve the remaining verdict-rule conflict | EAF-026 |
| A compact, current state record separate from the full history | EAF-023, EAF-024 |
| Durable, tamper-evident approval and review evidence | EAF-027, EAF-028, D-35 |
| Rule for operator-directed work: register before or record after, with acceptance criteria | EAF-021 |
| Recorded approval status of foundational documents | EAF-029, D-07 |

Any such change is made in the execution plan through its own correction process.

### 10.3 `REM-P0.6.C-05` containment

| Item | State |
|---|---|
| Implementation | Implemented, tested and committed: `bb9832c`; corrections `b2809d5` (F-01) and `a573c54` (F-02) |
| Technical audit | Completed: `PASS WITH DOCUMENTED GAPS` |
| Audit findings of that unit (its own scale) | Current disposition: P0 0, P1 2 (late AI verification report; implementation began with a blocking prerequisite unresolved), P2 7, P3 9 |
| Operator confirmation (plan v1.1.43, working tree) | The operator confirmed that the 4 December instruction "was my explicit authorization in substance for the original C-05 implementation". Its stated limits: it is not `Approve REM-P0.6.C-05`, approves no gate, closes no source gap and waives no recorded commit exception. It was given after the implementation |
| Authorization classification | Authorization in substance is recorded (row above). The **classification of the procedure** stays unresolved: the v1.1.44 text records "authorized with documented procedural exceptions" as a session assessment; the later disposition assessment reads "authorization present but a blocking prerequisite remained" and recommends not accepting (D-37) |
| Recovery amendment | V2 **proposed, not approved**. Architect: APPROVE WITH CONDITIONS. Verifier: NOT CONFORMANT |
| Human acceptance | **Pending.** No `Approve REM-P0.6.C-05` is recorded |
| Pending technical decisions | Provider request ID; unmeasured-token logging; input bounds; local truncation; evidence gaps |
| Decisions | D-37 to D-40 |

Containment (PLAN PROPOSAL): treat the CLI and packaged application as not accepted. Do not use it as acceptance evidence for a milestone, and do not extend it, until D-37 to D-40 are decided. Work that does not depend on the CLI is not blocked by C-05.

### 10.4 `EXE-P1.1` state

`EXE-P1.1.A`: the design note at `9fa58f8` was human-approved against the then-current, since superseded contract; that approval does not carry over and the revised note is **not approved**. `EXE-P1.1.B`: **blocked and not authorized**. Under plan §19.2.5, B may not implement `ContextItem` identity-pair creation or blank-value validation before the DC-5 alignment decision is recorded. `SOURCE-GAP-EXECPLAN-45` is open; its criterion (2) is NOT SATISFIED. Eight decisions of plan §19.2.12 and §19.2.13 are open (D-08 to D-15).

## 11. Development, testing and quality

### 11.1 Lifecycle per capability (SOURCED, `implementation-plan.md` §6)

Contract and design → minimal implementation → integration → observability → security and governance → quality validation → scenario validation → failure and recovery → capability gate.

### 11.2 Test strategy (PLAN PROPOSAL)

| Level | Purpose | State today |
|---|---|---|
| Unit and contract | Behaviour and schema | Present |
| Integration | Real collaborators | Present, partial |
| Provider contract (offline) | Adapter behaviour | Present for one adapter |
| Packaged application | Distribution | Present |
| Isolation and security | Tenant, authorization, injection, redaction | Unit-level only |
| Quality evaluation | Task success, non-inferiority | Absent |
| Scenario and edge case | `SCN-*`, `EC-*` coverage | Partial; matrix stale for `EC-214` to `EC-222` |
| Load, soak, failure injection | `NFR-008`, `NFR-014` | Absent |
| Live provider | Real behaviour, with spend authority | Absent as retained evidence |

Rules: deterministic offline tests by default; billable or live tests only with explicit human authorization; tests and security checks are never weakened to pass; totals from different dates are never added together; reproducibility on a clean second environment is required before release claims.

### 11.3 Quality and enablement gates

- Quality dimensions: `QG-001` to `QG-010` (`quality-gates.md`).
- Every optimization application has its own quality checkpoint before the next stage; no validate-after-all batching.
- No optimization is enabled by default without passing the validation matrix (`architecture.md` §36), net-positive accounting including overhead, a fallback and a rollback.
- Thresholds not set by a source are `PROPOSED DEFAULT — VALIDATE LOCALLY` and are fixed before an experiment, not after.

## 12. Integrated delivery roadmap

### 12.1 Principles

1. This is the only milestone structure. It groups existing work items and tiers; it creates no unit.
2. **No calendar dates are set.** None is approved.
3. Existing tier order P0 → P1 → P2 → P3 → P4 → P5 is preserved for construction.
4. Milestones are proof and acceptance outcomes. Some run alongside others. Every dependency is typed (§12.3): construction, enablement or claim.
5. A newly recommended item states its insertion point and dependency and is marked SC-3. An SC-3 item is **conditional** on its decision and has a stated fallback if rejected (§12.4).
6. Milestone acceptance is a recorded decision by a named human product owner that the milestone's evidence is sufficient. It has no effect on units, gates or authorization.

### 12.2 Map to the ten programme stages

| Stage requested | Milestone |
|---|---|
| (Precondition) Baseline reconciliation and containment | MS-00 (PLAN PROPOSAL) |
| 1 Working engineering substrate | MS-01 |
| 2 Verified measurement and quality | MS-02 |
| 3 Native-baseline proving | MS-03 |
| 4 Context and agent optimization | MS-04A (P1), MS-04B (P2), MS-04C (P3), MS-04D (P4 and agent execution) |
| 5 Security and governance plane | MS-05A (entry slice, needed early), MS-05B (full plane) |
| 6 Enterprise integration and deployment | MS-06 |
| 7 Design-partner validation | MS-07 |
| 8 Production readiness | MS-08 |
| 9 Commercial packaging and adoption | MS-09 |
| 10 Continuous product improvement | MS-10 |

### 12.3 Dependency structure

Types: **C** construction (cannot be built or run without it); **E** enablement (cannot be switched on by default or on non-synthetic data without it); **K** claim (cannot be claimed without it); **D** default order only, not a hard rule.

| From | To | Type | Basis |
|---|---|---|---|
| MS-00 | MS-01 | D | PLAN PROPOSAL; does not block authorized work |
| MS-01 | MS-02, MS-05A | C | PLAN PROPOSAL |
| MS-02 | MS-03 | C | PLAN PROPOSAL |
| MS-02 | MS-04A, 04B, 04C, 04D | E | `architecture.md` §36 validation-matrix rule; MS-04D techniques are enabled only on measured, quality-evaluated evidence |
| MS-03 | MS-04 waves | K | PLAN PROPOSAL, conditional on D-03 |
| MS-03 (capability records, CAP-064) | MS-04B | C | Conditional on D-30; fallback is the static provider matrix |
| `SOURCE-GAP-EXECPLAN-45` disposition, §19.2.5 preconditions, D-12 to D-14, D-18 | `EXE-P1.1.B` | C | Plan §19.2, §38. No MS-05A screening, tool-trust or classification control is a prerequisite of this unit |
| MS-05A | Any cache, retrieved or tool content, or content removal in MS-04 | E | SEC-002, 004, 012, 016; AC-051 |
| MS-04A state slice (CIG, CVM, CEC; CAP-039 subset) | CAP-016, CAP-022, OBJ-018, OBJ-019 | C | HDR-12; PLAN PROPOSAL |
| MS-04A → 04B → 04C → 04D | each next | D | `implementation-plan.md` §7 |
| MS-05A | MS-05B | C | PLAN PROPOSAL |
| MS-05B | MS-06 | C | PLAN PROPOSAL |
| MS-05B (spend, human approval, audit) | MS-04D agent execution | E | SEC-011, SEC-015 |
| MS-06 (CAP-053, agent-harness part of CAP-060) | MS-04D | C | PLAN PROPOSAL |
| MS-06 (declared feasibility tier) | Developer-agent modules from MS-04A in a coding agent | E | AC-046 |
| MS-03, MS-05B, MS-06, chosen MS-04 items | MS-07 | C | PLAN PROPOSAL |
| MS-07 with a recorded "continue" | MS-08 | C | PLAN PROPOSAL |
| MS-08 → MS-09 → MS-10 | each next | C | PLAN PROPOSAL |

```mermaid
flowchart TD
  MS00[MS-00 Reconcile] -. D .-> MS01[MS-01 Substrate]
  MS01 --> MS02[MS-02 Measurement]
  MS01 --> MS05A[MS-05A Governance entry slice]
  MS02 --> MS03[MS-03 Proving]
  MS02 -. E .-> MS04A[MS-04A P1]
  MS05A -. E .-> MS04A
  MS02 -. E .-> MS04B
  MS02 -. E .-> MS04C
  MS02 -. E .-> MS04D
  MS05A -. E .-> MS04B
  MS05A -. E .-> MS04C
  MS05A -. E .-> MS04D
  MS03 -. K .-> MS04A
  MS03 -. K .-> MS04B
  MS03 -. K .-> MS04C
  MS03 -. K .-> MS04D
  MS04A -. D .-> MS04B[MS-04B P2]
  MS03 -. C if D-30 .-> MS04B
  MS06 -. E coding-agent modules .-> MS04A
  MS04B -. D .-> MS04C[MS-04C P3]
  MS04C -. D .-> MS04D[MS-04D P4 and agents]
  MS05A --> MS05B[MS-05B Governance plane]
  MS05B --> MS06[MS-06 Integration]
  MS05B -. E .-> MS04D
  MS06 --> MS04D
  MS03 --> MS07[MS-07 Design partners]
  MS05B --> MS07
  MS06 --> MS07
  MS04A -. chosen items .-> MS07
  MS07 -- continue --> MS08[MS-08 Production]
  MS08 --> MS09[MS-09 Commercial]
  MS09 --> MS10[MS-10 Improvement]
```

Sourced dependencies also include: units after `EXE-P1.1.B` on `SOURCE-GAP-EXECPLAN-44` and `-46`; live baseline measurement on `-12` and `-15`; capabilities on their ADRs.

### 12.4 Conditional (unadopted) items and fallbacks

| Item | Condition | If rejected or undecided | Requirements left open |
|---|---|---|---|
| MS-03 native-baseline arm and CPSO method; CAP-062, 063, 067 | D-03 | The baseline is the existing `eval.md` one (unmodified pipeline). No CPSO claim and no claim against a native setup. In place of CS-01 a human records, before MS-07 entry, a cost-and-quality measure against that baseline, with an interval or significance rule fixed at the same time; every claim says "against the unoptimized pipeline" and meets §13.2 conditions 2 to 4, 6 and 7 | AC-033 stays open until a human sets another method or defers it; the differentiation claim of §6.4 stays a hypothesis |
| CAP-064 capability registry | D-30 | The static provider matrix is used | AC-032 stays open unless met by the matrix and ADR-0005, by human decision |
| CAP-065 optimization-overhead guard | MPD-07 | Each technique passes a static net-positive check in its validation matrix; this is not runtime skipping | AC-019 stays open until CAP-037 (MS-04D) |
| CAP-066 provider-native cache integration | MPD-07 | Not built | SEC-010 must then be met inside CAP-014 for any provider caching it uses |
| CAP-043 (tier P4 in §36) delivered at MS-07 | MPD-07; this is a tier re-order | Pilots use offline benchmarks, manual disable and baseline fallback; no shadow or A/B, no §34 phase 1, maturity no higher than "3 Controlled pilot" by human exception | AC-029 and AC-030 stay open; MS-07 can be accepted only with their recorded deferral and target milestone |
| NEW-01 to NEW-04 | MPD-03 | The related finding stays open and is dispositioned by a human | As the finding states |
| Early customer discovery (below) | MPD-12 | Customer evidence first arrives at MS-07 (risk R-02, R-11) | none |

No requirement is dropped by a rejection. An open requirement needs a recorded human deferral with a target milestone before the milestone that owns it can be accepted.
**Early customer discovery (SC-3, alongside MS-01 to MS-03):** interviews, workload selection and offline analysis of synthetic or partner-approved samples. No production traffic and no partner data without agreed terms. Output: the first workload and the buyer's success criterion.

**Go, change or stop points (PLAN PROPOSAL, human):** after MS-03; after the first MS-03 re-run that includes enabled MS-04 items; and at MS-07 exit.

### 12.5 The four environments

Each needs its own acceptance evidence, or a recorded human deferral with a target milestone, before MS-08.

| Environment | First acceptance |
|---|---|
| Generic LLM applications | MS-03, then MS-07 |
| Autonomous and tool-using agents | MS-04D |
| Developer and coding agents | Feasibility tier at MS-06; modules by tier from MS-04A; workload at MS-04D |
| Multi-agent and sub-agent systems | MS-04D |

Developer-agent modules (CAP-045) follow their parent technique under HDR-13. The tier dispositions in `implementation-plan.md` §14 are `PROPOSED DEFAULT`, not source-defined tier authority.

### 12.6 Currently registered work and its place

| Registered item | State (copy; plan wins) | Milestone |
|---|---|---|
| `EXE-P0.1` to `EXE-P0.6`, Gates P0.1 to P0.6 | Gate approved | MS-01 (gate-approved substrate; the MS-01 exit is not met) |
| `REM` units listed in Appendix D.3 as approved | Approved | MS-01 |
| `REM-P0.6.C-05` | Human acceptance pending | MS-00 disposition; MS-01 |
| `REM-P0.2.B-03` | Registered, not executed | MS-02 |
| `EXE-P1.1.A` | Not approved for current contract | MS-04A foundation; MS-05A may consume its types |
| `EXE-P1.1.B` | Blocked, not authorized | MS-04A foundation; MS-05A may consume its types |

Everything else in the roadmap has **no registered work item**. It enters work only through the intake of §16.2; Appendix E gives every requirement's current disposition.

### MS-00 — Baseline reconciliation and containment (PLAN PROPOSAL)

- **Objective:** one accurate, durable, committed picture of product state; C-05 contained and dispositioned.
- **Customer value:** claims and plans can be trusted.
- **Capabilities:** none new.
- **Dependencies:** none.
- **Requirements:** none allocated.
- **Architecture/contract changes:** none.
- **Implementation:** documentation and governance only: C-05 decisions; record or disposition Set 2 commits; commit or discard uncommitted plan edits; correct stale status text; preserve volatile evidence.
- **Test strategy:** hash and git checks; document consistency checks.
- **Security/quality gates:** no source change; credential hygiene decision (D-36).
- **Acceptance evidence:** reconciliation record; human decisions D-07, D-35 to D-44.
- **Exit criteria:** each MS-00 finding (Appendix C) has a recorded disposition. Disposition may be "deferred with owner".
- **Known blockers:** human decisions only.
- **Downstream milestone:** MS-01. MS-00 does not block independent authorized work.

### MS-01 — Working engineering substrate

- **Objective:** a request executes end to end with declared security and policy enforced where it executes.
- **Customer value:** a safe, provider-independent execution path.
- **Capabilities:** CAP-001, 004, 005, 006, 007, 009, 010, 011, 012, 061, 077.
- **Dependencies:** MS-00 items that touch these capabilities; ADR-0003; D-06, D-24, D-25, D-31, D-32.
- **D-06 (governance model for work beyond P0: units, states, tooling; audit register; EAF-021, EAF-025):** the recorded strict per-unit decision (plan §19.2, D2) covers only the `EXE-P1.1` units, and the `REM` series was accepted for later registrations case by case. MS-01 depends on D-06 because every remaining MS-01 correction (EAF-006, 007, 008, 015, 016, 043, 051) needs a new unit and no approved rule says which identifier series, states, verdict rules, reviewers and tooling apply to it. Affected: registering and executing those corrections. Not affected: already approved work and its evidence, MS-00 documentation work, decisions and design analysis that change no code. Resolution evidence: a recorded human decision, entered in the execution plan by its own correction process, naming the unit class and ID series, its states and verdict rules (including EAF-026), required reviews and approval command. This plan does not choose it.
- **Requirements:** Appendix A, MS-01.
- **Architecture/contract changes:** central-layer enforcement rule; role-preserving provider port; honour `bypassOptimization`; composition-root gap closure review.
- **Implementation:** P0 capabilities are Gate-approved. Remaining: EAF-006, 007, 008, 015, 016, 043, 051 under new registered units (none exists).
- **Test strategy:** existing suite plus refusal tests for every declared field; role-mapping contract test; clean-environment CI build.
- **Security/quality gates:** no declared restriction silently ignored; SEC-001 preserved through the adapter.
- **Acceptance evidence:** CI run on a clean machine; test reports; independent review; `SOURCE-GAP-EXECPLAN-40` closure decision.
- **Exit criteria:** every declared security or policy field is enforced or refused by the central layer; system and developer content keep their roles; CI reproduces the build. CAP-012 is excluded from this acceptance unless D-37 to D-40 have accepted C-05.
- **Known blockers:** no unit registered for the remaining work; C-05 pending; ADR-0003 and ADR-0005 PROPOSED.
- **Downstream milestone:** MS-02, MS-05A.

### MS-02 — Verified measurement and quality

- **Objective:** real executions can produce verified cost and quality records, each verified under a stated measurement-verification profile (§12.7).
- **Customer value:** numbers that survive audit.
- **Capabilities:** CAP-002, 003, 008, 056, 076; NEW-02, NEW-03 (SC-3, MPD-03).
- **Dependencies:** MS-01. **Entry conditions:** MPD-11 recorded, with any contract amendment it needs approved through that source's own process; MV-02, MV-03 and the token-inclusion part of MV-01 done and the pricing records of §6.7 in place; the evaluator repeat tolerance recorded by the MPD-13 product owner. **Before any controlled provider run:** MPD-14. Today only 10 of 58 canonical ledger members can ever be evidenced from real P0 inputs; 34 are not yet measured, mostly because their stage does not exist, and 13 need a future source or decision (`FieldSourceMatrix.md` §3). Zero must not be substituted (Q10). Without a decision on how members of unbuilt stages and baseline-dependent members are treated, no real entry can be `verified = true`. Also Requests A and B (D-19, D-20); D-21, D-22; D-05; ADR-0004; `SOURCE-GAP-EXECPLAN-11`, `-12`, `-15`.
- **Requirements:** Appendix A, MS-02.
- **Architecture/contract changes:** the verification rule of MPD-11 and the contract amendment it needs (proposed model: §12.7); cached-token inclusion semantics and a cache-write rate, without which a run that uses provider caching has no evidenced cost today; per-attempt usage and cost recording (VP-1, VP-3); quality and task-success producer; certified tokenizer and currency basis; baseline capture (`-15`); telemetry contract; evidence record contract.
- **Implementation:** `REM-P0.2.B-03` is registered; the rest is unregistered. Live measurement needs explicit spend and credential authorization and an authorized execution path: either an accepted C-05 CLI (D-40) or another named, authorized harness.
- **Test strategy:** offline fixtures for the producer; negative tests proving unverified data is excluded; evaluator calibration set; an authorized live reconciliation against provider-reported usage (EAF-054).
- **Security/quality gates:** no placeholder in a verified entry; verifier confidence and threshold published (AC-044); no secrets in evidence; synthetic data only until MS-05A.
- **Acceptance evidence:** at least one real execution on synthetic data, run under an MPD-14 approval, that satisfies profiles VP-1 and VP-2 of §12.7 (under option B: offline fixtures only), with retained primary artifacts; evaluator calibration report.
- **Exit criteria:** EC2-1 real executions are verified under the recorded MPD-11 rule at the profile level it names for MS-02; EC2-2 quality and task-success evaluation of a fixed task set repeats within the recorded tolerance; EC2-3 telemetry decision recorded. If MPD-11 keeps the all-members rule (§12.7 option B), EC2-1 is replaced by producer correctness on offline fixtures, MS-02 acceptance states that no real record is verified, and no savings claim follows from it. `DO_NOT_OPTIMIZE` as a runtime decision is not part of MS-02.
- **Known blockers:** MPD-11; MPD-14; Requests A and B; no quality producer; no provider credential or spend authorization; C-05 pending.
- **Downstream milestone:** MS-03; enablement of MS-04A to MS-04D.

### MS-03 — Native-baseline proving

- **Objective:** compare a competent provider-native setup, EAIOC, and a hybrid on one workload.
- **Customer value:** proof, or honest disproof, of net value.
- **Capabilities:** CAP-062, 063, 064, 067 (all SC-3 except the underlying AC-033 objective; conditional per §12.4).
- **Dependencies:** MS-02; D-01, D-02, D-03, D-30, D-34; MV-01, MV-04, MV-05, with MV-02 and MV-03 re-verified for the run; an MPD-14 approval covering the proving runs; profile VP-3 (§12.7; under option B see its table). **Entry condition when D-03 adopts a native-optimized arm:** the cached-token inclusion semantics and cache-write rate exist. Without D-03 the fallback of §12.4 applies.
- **Requirements:** Appendix A, MS-03.
- **Architecture/contract changes:** additive amendment for a native-optimized arm that preserves the existing baseline paths, OBJ-012, AC-015 and AC-017; capability-profile records reconciled with existing types.
- **Implementation:** no registered unit. Arms: **A** native-optimized (caching, compaction, effort, batch, application best practice); **B** EAIOC; **C** native plus EAIOC. Before MS-04 waves exist, arm B contains only what is already built, so the first result measures the substrate and sets the baseline.
- **Test strategy:** pre-registered workload, success criterion, sample size and margins; paired runs; held-out set.
- **Security/quality gates:** same quality evaluator across arms; no security weakening in any arm; all counted records meet §13.2 condition 2 (under option B, observations are labelled unverified and support no claim).
- **Acceptance evidence:** reproducible run package, configuration of each arm, raw measurements, analysis with confidence intervals.
- **Exit criteria:** the method runs end to end, its result is recorded **whether favourable or not**, and a human records go, change or stop.
- **Known blockers:** study proposals not adopted; no workload chosen; spend authorization (MPD-14); an arm that uses provider caching cannot be costed until the cache-token semantics and cache-write rate of MS-02 exist, and until then no comparison against such an arm is made.
- **Downstream milestone:** MS-07; informs MS-04 enablement.

### MS-04A — P1 high-confidence context optimization

- **Objective:** P1 techniques, each independently measured and reversible.
- **Customer value:** lower cost per task with preserved quality.
- **Capabilities:** CAP-013, 014, 015, 016, 017, 018, 019, 020, 021, 022, 023, 045 (offline-buildable modules only), 072, 073, 074; CAP-065, 066 (SC-3, conditional per §12.4); **state slice** of CAP-057 (CIG, CVM, CEC) and CAP-039 (logical versus admitted context, tiered eviction), whose parents are listed at MS-04D.
- **Dependencies:** enablement needs MS-02 and, for any cache, external content or content removal, MS-05A. `EXE-P1.1.B` needs `SOURCE-GAP-EXECPLAN-45` resolved. CAP-016 and CAP-022 need the **state slice**: the CIG, CVM and CEC subset of CAP-057 plus composition evidence (HDR-12). OBJ-018 and OBJ-019 also need a logical-versus-admitted context and tiered-eviction slice of CAP-039. ADR-0001 for caching; ADR-0002 for the state slice if its versions must persist; D-08 to D-16, D-18, D-29. Developer-agent modules that need an interception surface wait for MS-06 (CAP-053, agent harness); modules whose parent technique is P2 to P4 move with that parent's milestone; none is enabled in a coding agent without a declared feasibility tier (AC-046).
- **Requirements:** Appendix A, MS-04A.
- **Architecture/contract changes:** context-item types; logical versus admitted context; T1.2, T1.3 and security-context contracts (or the HDR-5 to HDR-7 narrowings with their mandatory fail-closed condition); cache keys; state-slice contracts.
- **Implementation:** `EXE-P1.1.A` and `.B` are the only registered units; later units need atomization. HDR-5 to HDR-13 stand.
- **Test strategy:** per-technique quality contract; tenant-isolation tests at every key; mandatory-content preservation tests; overhead measurement; fallback tests.
- **Security/quality gates:** SEC-001, 003, 005, 006, 010 here; SEC-002, 004, 012, 016 from MS-05A; no removal of security-classified content; net-positive including overhead.
- **Acceptance evidence:** per-technique benchmark against the MS-02/MS-03 baseline; gate approvals.
- **Exit criteria:** each enabled technique has passed the validation matrix; others stay default off. The state slice has passed integrity, version-mismatch and no-silent-truncation tests before CAP-016 or CAP-022 is enabled.
- **Known blockers:** `EXE-P1.1.B` blocked; DC-5 and N-5 open; state slice undesigned; no authorization.
- **Downstream milestone:** MS-04B.

### MS-04B — P2 cost intelligence

- **Objective:** routing, cascade, semantic and tool-result caching, reasoning budget, early exit.
- **Customer value:** the cheapest sufficient model, effort and number of steps.
- **Capabilities:** CAP-024, 025, 026, 027, 028, 029; a second provider adapter for CAP-010/011 portability acceptance (OBJ-013, NFR-005).
- **Dependencies:** MS-04A by default order; capability records (CAP-064, conditional per D-30); evaluator; ADR-0001, ADR-0005; MS-05A for caches.
- **Requirements:** Appendix A, MS-04B.
- **Architecture/contract changes:** routing and reasoning contracts realized; cache authorization and freshness at read (rule set at MS-05A).
- **Implementation:** no registered unit.
- **Test strategy:** quality non-inferiority per route; cache authorization and staleness tests; premature-stop tests.
- **Security/quality gates:** SEC-007; semantic reuse stays experimental until proven; routing never overrides policy.
- **Acceptance evidence:** cost-quality results per task class.
- **Exit criteria:** enabled items beat the baseline without a quality regression; two adapters pass the same contract suite.
- **Known blockers:** no second provider adapter; no registry.
- **Downstream milestone:** MS-04C.

### MS-04C — P3 advanced optimization

- **Objective:** ranking, reordering, learned routing, advanced compression, dynamic budgets, batch.
- **Customer value:** further gains where simpler methods leave value.
- **Capabilities:** CAP-030, 031, 032, 033, 034, 035.
- **Dependencies:** MS-04B; sufficient measured data for any learned component.
- **Requirements:** none primary beyond those already allocated.
- **Architecture/contract changes:** as each technique requires.
- **Implementation:** no registered unit.
- **Test strategy:** comparison against the simpler method, not only against no optimization.
- **Security/quality gates:** as MS-04A; governance approval for learned policy changes.
- **Acceptance evidence:** marginal-benefit report per technique.
- **Exit criteria:** each item adopted or rejected on evidence.
- **Known blockers:** no data.
- **Downstream milestone:** MS-04D.

### MS-04D — P4 control-plane intelligence and agent execution

- **Objective:** decision engine, context lifecycle, agent and multi-agent economics, execution truth.
- **Customer value:** control of long-running agent cost and correctness.
- **Capabilities:** CAP-036, 037, 038, 039 and 057 (remainder after the early slices), 040, 041, 042, 054, 058, 059, 071, 078, 079, 080; developer-agent modules that need an interception surface (CAP-045).
- **Dependencies:** MS-02 for enablement (type E): no MS-04D technique is switched on by default or on non-synthetic data until MS-02 is accepted (exit criteria EC2-1 to EC2-3) and the technique meets the VP-4 enablement rule of §12.7. If MPD-11 keeps the all-members rule, no MS-04 technique is enabled by default (§12.7, option B). Construction and offline testing are not blocked by this edge. MS-04C by default order; MS-06 for CAP-053 and the agent-harness path of CAP-060; MS-05B spend, human approval and audit before enablement; ADR-0002, ADR-0006; identity.
- **Requirements:** Appendix A, MS-04D.
- **Architecture/contract changes:** execution state, checkpoint, reconciliation, side-effect and idempotency contracts; memory authority and conflict rule; state portability.
- **Implementation:** no registered unit.
- **Test strategy:** concurrency, interruption, staleness, replay and portability tests; trajectory-level evaluation on one agent workload.
- **Security/quality gates:** no blind replay of non-idempotent actions; control-plane state authoritative over agent memory; no full-history replay to sub-agents.
- **Acceptance evidence:** agent workload result against a native baseline.
- **Exit criteria:** one agent workload proven before generalizing.
- **Known blockers:** none of the execution-truth components exists; three of four environments have no executable path (EAF-050).
- **Downstream milestone:** MS-07 where the design-partner workload needs it; environment acceptance before MS-08 (§12.5).

### MS-05A — Governance entry slice

- **Objective:** the controls that must exist before any cache, external content or content removal.
- **Customer value:** optimization cannot leak or admit hostile content.
- **Capabilities:** CAP-047 (classification), 048, 050, 051; early slices of CAP-057 (stale-result protection) and CAP-040 (invalidation rule), whose parents are listed at MS-04D.
- **Dependencies:** MS-01; D-17, D-28 (interim policy and audit part), D-45; threat model; ADR-0001 and ADR-0002 for the cache invalidation and stale-result slices.
- **Requirements:** Appendix A, MS-05A.
- **Architecture/contract changes:** an interim policy source (explicit, caller-supplied evidence, failing closed when absent) and interim audit behaviour until MS-05B delivers the policy authority and durable audit (HUMAN DECISION, D-28); identity resolution owner and design; security-classified mapping; sensitivity classification before admission; content and tool-metadata screening; authorization at cache read; stale-result rejection rule.
- **Implementation:** no registered unit. The types of `EXE-P1.1.A` and `.B` (MS-04A) are an input where this slice uses context items; this slice is not a prerequisite of those units.
- **Test strategy:** cross-tenant tests; injection and mutated-content tests; screening failure fails closed.
- **Security/quality gates:** SEC-002, 004, 012, 014, 016; NFR-004. A required audit write that fails must fail closed.
- **Acceptance evidence:** control-to-test matrix for this slice at **contract and stub level** (no retrieval, tool or service path exists yet; end-to-end evidence is due when MS-04 and MS-06 provide them); independent review.
- **Exit criteria:** unverified identity, unclassified sensitive content, unscreened external content and a stale cache result are all refused. Rejection of stale results **at execution resume** (the other half of OBJ-021) is accepted at MS-04D.
- **Known blockers:** `SOURCE-GAP-EXECPLAN-44`, `-45`, `-46` to `-53`; no owner for identity.
- **Downstream milestone:** MS-04 enablement; MS-05B.

### MS-05B — Security and governance plane

- **Objective:** policy authority, spend, retention and erasure, human approval, durable audit and self-protection.
- **Customer value:** enterprise use is possible.
- **Capabilities:** CAP-046, 049, 052, 055, 075; NEW-01, NEW-04 (SC-3, MPD-03).
- **Dependencies:** MS-05A; D-28, D-33, D-46; ADR-0002, ADR-0004.
- **Requirements:** Appendix A, MS-05B.
- **Architecture/contract changes:** policy store and precedence; erasure surfaces; durable ledger, audit and state; self-protection budgets.
- **Implementation:** no registered unit.
- **Test strategy:** threat-model-driven abuse tests; erasure propagation; spend race tests; restart and durability tests for audit.
- **Security/quality gates:** SEC-009, 011, 013, 015; budget and authorization evaluated independently.
- **Acceptance evidence:** control-to-test matrix; external or independent security review (HUMAN DECISION on provider).
- **Exit criteria:** every governed decision is enforced, durably audited and explainable; no open severity P0 or P1 security finding in scope.
- **Known blockers:** no durable store; ADR-0002 and ADR-0004 PROPOSED.
- **Downstream milestone:** MS-06, MS-07; enablement of MS-04D.

### MS-06 — Enterprise integration and deployment

- **Objective:** durable, deployable service with the required integration modes and dashboards.
- **Customer value:** adoption without rewriting applications.
- **Capabilities:** CAP-053, 060, 070.
- **Dependencies:** MS-05B; ADR-0002 to ADR-0005; D-26, D-27, D-47, D-48, MPD-09.
- **Requirements:** Appendix A, MS-06.
- **Architecture/contract changes:** service API; operating modes; role record per decision; gateway-proxy, SDK, MCP and harness integration contracts; feasibility tiers; persistence and migration.
- **Implementation:** no registered unit.
- **Test strategy:** integration contract tests per mode; restart, recovery and multi-instance tests; upgrade and rollback tests.
- **Security/quality gates:** authentication at every entry; tier declared per coding-agent integration (AC-046).
- **Acceptance evidence:** a deployment in a clean environment with runbook; dashboards fed by real data.
- **Exit criteria:** state survives restart; duplicate protection holds across instances; gateway-proxy mode and dashboards delivered; each other PS §4 mode (SDK or middleware, MCP, agent harness, provider integration) delivered, or deferred by a recorded human decision with a target milestone. Removing a required mode needs a problem-statement change.
- **Known blockers:** in-memory state; no service API.
- **Downstream milestone:** MS-07.

### MS-07 — Design-partner validation

- **Objective:** prove value on partners' own workloads in observe, shadow and controlled pilot modes (observe and shadow only if CAP-043 is delivered, §12.4).
- **Customer value:** evidence on the buyer's data.
- **Capabilities:** CAP-043 (conditional per §12.4), 068.
- **Dependencies:** MS-03, MS-05B, MS-06; chosen MS-04 techniques; D-01, D-02; data processing terms; an MPD-14 approval per partner workload.
- **Requirements:** Appendix A, MS-07.
- **Architecture/contract changes:** shadow and rollout controls.
- **Implementation:** no registered unit.
- **Test strategy:** `architecture.md` §34 phases 1 to 3 per workload and an automatic rollback test if CAP-043 is delivered; otherwise the §12.4 fallback (offline benchmark, manual disable, baseline fallback and a tested manual rollback).
- **Security/quality gates:** partner data handling agreed; kill switch; no quality regression beyond the pre-registered margin.
- **Acceptance evidence:** per-partner proving report signed off by the partner.
- **Exit criteria:** CS-01 to CS-07 are evaluated against thresholds fixed before entry, and a human records continue, change or stop. Only "continue" opens MS-08.
- **Known blockers:** no customers, no positioning decision (EAF-049).
- **Downstream milestone:** MS-08.

### MS-08 — Production readiness

- **Objective:** operable, scalable, supportable production service.
- **Customer value:** dependable operation.
- **Capabilities:** no new capability; operational qualities of all delivered ones.
- **Dependencies:** MS-07 with a recorded "continue"; environment acceptance or deferral (§12.5).
- **Requirements:** Appendix A, MS-08.
- **Architecture/contract changes:** capacity, backpressure and degradation behaviour per `SCALING.md`.
- **Implementation:** CI/CD, supply-chain controls, alerting, SLOs, incident, backup, retention, rollback.
- **Test strategy:** load, soak, failure injection, disaster recovery, clean-room rebuild.
- **Security/quality gates:** dependency scan; penetration test; no open P0 or P1 finding without a recorded human risk acceptance.
- **Acceptance evidence:** readiness review record with all of the above.
- **Exit criteria:** SLOs fixed in advance are met for an agreed observation period.
- **Known blockers:** no CI, deployment assets, scan or release process (EAF-043).
- **Downstream milestone:** MS-09.

### MS-09 — Commercial packaging and adoption

- **Objective:** a licensable, documented, priced and supported product.
- **Customer value:** it can be bought and adopted.
- **Capabilities:** no new capability.
- **Dependencies:** MS-08; D-02, D-33; licence and pricing decisions (MPD-06).
- **Requirements:** none allocated.
- **Architecture/contract changes:** versioning and compatibility policy.
- **Implementation:** licence, README, installation and operator guides, support model, security disclosure process.
- **Test strategy:** a new user installs from documentation alone.
- **Security/quality gates:** claims review: every public claim traces to evidence; no certification claim without certification.
- **Acceptance evidence:** package, documentation, claims-to-evidence table.
- **Exit criteria:** a new user installs from documentation within the CS-06 threshold; every public claim traces to evidence; licence, price and support terms are recorded; CS-08 and CS-09 collection is running.
- **Known blockers:** positioning, licence and pricing undecided.
- **Downstream milestone:** MS-10.

### MS-10 — Continuous product improvement

- **Objective:** sustain net value as providers, models and workloads change.
- **Customer value:** savings and quality do not silently decay.
- **Capabilities:** continuation of CAP-043, 064, 076; further environments.
- **Dependencies:** MS-09.
- **Requirements:** none new; re-validation of all enabled ones.
- **Architecture/contract changes:** per ADR lifecycle.
- **Implementation:** re-baseline on model, price or native-feature change; regression detection; market and standards refresh.
- **Test strategy:** regression corpus on every change (`architecture.md` §35).
- **Security/quality gates:** automatic rollback; governance approval of policy changes.
- **Acceptance evidence:** periodic review record.
- **Exit criteria:** none; recurring. Each cycle records: baselines re-run, regressions found and handled, claims re-verified or withdrawn.
- **Known blockers:** none yet.
- **Downstream milestone:** none.

### 12.7 Measurement-verification profiles (PLAN PROPOSAL for MPD-11; not decided)

**Problem.** `interfaces.md` §28.1 (HD-4, DB-1) allows `verified = true` only when every non-nullable canonical member is measured. Of 58 members, 10 can be evidenced from current real inputs and 34 belong to stages that do not exist (`FieldSourceMatrix.md` §3), many of them built in MS-04. The implemented producer is stricter (`FieldSourceMatrix.md` §5): `verified = true` needs the 56 non-nullable canonical members **and** 16 retained members, among them baseline tokens, baseline cost and savings, which need a comparable baseline source that does not exist (`SOURCE-GAP-EXECPLAN-15`). So building every stage is not by itself enough: no real entry can be verified until both exist.

**Options for MPD-11:**

| Option | Rule | Consequence |
|---|---|---|
| A Profiles (recommended) | Verification is attested against a named, versioned profile | Early, bounded, honest verification. Needs a contract amendment |
| B Keep all members | No record is verified until every stage and a comparable baseline source exist | No verified record or savings claim before then; see the option B table below |
| C Make unbuilt members nullable | Contract narrowing | Not recommended: weakens the never-fabricate guarantee |

**Representation under option A (a sub-choice of MPD-11).** Recommended: the existing `verified` flag keeps its present all-members meaning, and a separate attestation records `profile id, profile version, member states, evidence references, verifier, date`. The alternative, redefining `verified` per profile, changes the meaning of records and readers that exist today.

**Readers of `verified` (part of the same choice).** `run_baseline()` (INTF-030, `interfaces.md` §18) consumes only a `verified = true` entry. Under the recommended representation an attestation does not set that flag, so the existing `eval.md` baseline record, and with it the §12.4 fallback and the MS-03 baseline requirements, cannot be produced unless MPD-11 also approves an amendment letting that reader accept a named profile. Without that amendment those requirements stay open.

**What option B changes:**

| Point | Under option B |
|---|---|
| MS-02 acceptance evidence and EC2-1 | Producer correctness on offline fixtures only |
| MS-03 | Records unverified observations that support no claim; VP-3 does not exist; its go, change or stop decision is made on that stated basis |
| MS-04 techniques | Built and tested; none is enabled by default |
| MS-07 and later claim gates (§13.2, CS-01) | Not reachable until records can be verified |

**Member states.** Every member a profile names is in exactly one state:

| State | Meaning | Counts as evidenced |
|---|---|---|
| MEASURED | Observed from a trustworthy source (existing `DIRECTLY_MEASURED`). A measured zero is MEASURED with value 0 | Yes |
| DERIVED | Computed from evidenced inputs (existing `DERIVED`) | Yes |
| INAPPLICABLE | Contract-authorized null only (today `cost.tool`, and `model.reasoning_tokens` when unreported, HD-4) | Not required |
| NOT_YET_APPLICABLE | The producing stage did not exist in the build that ran the execution | Not required by a profile that excludes it; never a value |
| UNAVAILABLE | A source exists but did not report in this execution | No |
| NOT_MEASURED | A stage exists or ran and no measurement was taken | No |
| ESTIMATED | Local estimate, for example an uncertified token count | No |

The last four are never zero. A ledger placeholder (DB-1: `0`, `"unknown"`) is **not** a measurement: an attestation takes member state from the retained evidence record, never from the stored value. NOT_YET_APPLICABLE and UNAVAILABLE are proposed reason codes of the existing `NOT_MEASURED` provenance. Today the measurement record is in memory and does not hold provenance for every member, so a retained evidence record is a prerequisite of any attestation. That record is part of the MPD-11 amendment and does not depend on NEW-02 being admitted.

**Profiles (candidate content, fixed by MPD-11):**

| Profile | First needed | Required members and evidence | Conditionally required | Supports |
|---|---|---|---|---|
| VP-1 Provider usage and cost | MS-02 | `model.selected`; `input.cached_input`; `input.uncached_input`; `cost.input`; `cost.output`; `cost.cache`; `performance.e2e_latency_ms`; `performance.model_latency_ms`; retained actual input tokens, output tokens and cost; pricing version and currency (§6.7); request, tenant and run identity. The matrix evidences the cost members only when the provider reports the three cache members as zero; this plan has not verified that a live run does. It also leaves output cost unmeasured when reasoning tokens are above zero, and all usage totals unmeasured when the request had a prior attempt (`FieldSourceMatrix.md` §6), so a retried execution cannot be attested until per-attempt usage and cost are recorded | `performance.ttft_ms` for streaming calls only (the current adapter does not stream); `model.reasoning_tokens` when reported | "This execution cost X under pricing version P" |
| VP-2 Quality and task success | MS-02 | VP-1; quality verdict and task-success result for the same execution; evaluator identity and version; success definition fixed beforehand; calibration reference (CAP-056); the canonical `quality` members the evaluator produces | Safety and schema members where the task has them | "This execution succeeded at cost X" |
| VP-3 Comparison | MS-03 | Every run in every arm recorded, successful or not, with evaluation (VP-2) and per-attempt cost; arm configuration; paired workload; optimization overhead (compute, added calls, added latency); sample size, margin and interval rule fixed beforehand. No failed, retried or unattested run is excluded; if the cost of any run is unknown, the comparison is withheld | Native-feature members for an arm that uses them (cache read and write tokens and rates) | CPSO and comparison with the native-optimized arm (or the §12.4 fallback) |
| VP-4 Technique (one per technique or wave) | MS-04 | VP-2; the members the technique changes or its stage produces, before and after; quality checkpoint for that application. A claim additionally needs VP-3 | Per technique | Net effect of that technique |
| VP-FULL | When the last stage and a comparable baseline source exist | The 58 canonical members under HD-4 and the 16 retained members (producer rule) | none | The present `verified = true` |

A run that fails a profile's required or applicable conditional members is not attested at that profile; it is recorded and counted in coverage (CS-03). Execution-time confidence is not assigned to measured counts. Quality verdicts carry the evaluator's calibrated confidence, and comparisons carry the interval of §13.2 condition 5.

**Beneficial, and not.** Enablement (type E) needs the technique's VP-4 members measured before and after, a passed quality checkpoint and a positive net effect after overhead (§11.3); otherwise the technique stays off by default, as it does when a security or policy check fails. Reporting it beneficial (type K) additionally needs VP-3 and the §13.2 conditions; until then the outcome is "not demonstrated". This is an offline enablement rule. The runtime `DO_NOT_OPTIMIZE` decision belongs to CAP-037 or CAP-065.

**Extension and history.** A later profile version only adds members or conditions. An attestation keeps the profile and version it was made under, is never relabelled, and stays valid for the claims that version supports; it cannot support a claim that needs a later member. A correction of a wrong measurement is added beside the record, not written over it.

**Requirements.** AC-005 and OBJ-011 are first decided at MS-02 on the members of the approved profile, are tracked member by member, and are fully accepted only at VP-FULL. This plan does not mark either met.

Until MPD-11 and any amendment are approved, only the present contract applies.

### 12.8 Live measurement runs (MPD-14)

No milestone, this plan or its approval authorizes a provider call or paid use.

| Run class | Provider contacted | What it needs |
|---|---|---|
| RC-1 Synthetic offline | No | The authorized unit or instruction that runs it. Never evidence of provider behaviour or cost |
| RC-2 Loopback | No (local stand-in) | As RC-1 |
| RC-3 Controlled provider test | Yes | An MPD-14 approval, plus the execution authorization of the harness that makes the call. Synthetic data only before MS-05A |
| RC-4 Real customer workload experiment | Yes | RC-3 conditions; MS-05A and MS-05B controls; data processing terms; partner consent |
| RC-5 Production measurement | Yes | RC-4 conditions; MS-08 acceptance; a standing, bounded approval with review dates |

**An MPD-14 approval records all of:** provider; account and credential owner and custody; model identifiers; workload and data classification; input and output data restrictions; maximum spend and currency; token limits; request limits; measurement duration; quality-evaluation method; logging and retention; stop conditions; approval expiry; evidence to be produced; the maximum price age of §6.7; approver. It lapses at expiry or when any recorded element changes, and one approval never extends to another class or workload.

The MS-08 observation period runs before MS-08 acceptance, so it uses RC-4 approvals on partner workloads; RC-5 begins after acceptance.

Spend limits in the approval are enforced by whatever control the harness actually has; where that is only manual, the approval says so.

## 13. Market success and release stages

### 13.1 Release stages

Maturity levels (`architecture.md` §42) apply to each **technique**, not to a release. The release-claim rule of §8.3 applies at every stage.

| Release stage | Milestones | `architecture.md` §34 phase | Highest technique maturity expected | Permitted claim |
|---|---|---|---|---|
| R0 Engineering substrate | MS-01 | none | 0 Research | "Executes requests with stated limits" |
| R1 Measured | MS-02, MS-03 | 2 Benchmark (offline) | 1 Experimental | "Measures cost and quality on workload X" |
| R2 Design partner | MS-07 | 1 Observe and 3 Controlled pilot | 2 Shadow, 3 Controlled pilot | Results scoped to the partner workload |
| R3 Production | MS-08 | 4 Production, 5 Governance | 4 Production | Claims for validated techniques and workloads only |
| R4 Commercial and continuous | MS-09, MS-10 | 6 Continuous | 4; 5 Auto-tuned only with governance | As R3, re-verified |

§34 phase 1 is shadow-mode observation of production requests. It needs a deployable service and shadow controls, so it first occurs at MS-07. If CAP-043 is not delivered, the R2 row's phase 1 and "2 Shadow" entries do not apply (§12.4).

### 13.2 Economic success metric (PLAN PROPOSAL; native arm conditional on D-03)

`CPSO = (model + tool + retrieval + agent and sub-agent + retry + evaluation + optimization overhead + infrastructure cost) / successful outcomes`

- "Successful" is defined per workload before the experiment.
- Cost of failed and retried attempts stays in the numerator.
- If there are no successful outcomes, CPSO is undefined and the result is a failure, not zero.

A **savings claim is valid only when all hold** (if D-03 is rejected, the fallback of §12.4 replaces conditions 1 and 5 and the CPSO measure):
1. An agreed, native-optimized baseline (arm A) on the same workload, and the compared arm (B or C) named before the run.
2. Every counted record is verified: under the present contract, or, if MPD-11 and its amendment are approved, at a profile that includes every member the claim depends on (§12.7).
3. Optimization overhead is included.
4. Quality is non-inferior within a margin fixed in advance, with no security or policy regression.
5. The confidence interval of the CPSO difference excludes no improvement.
6. The claim names workload, models, configuration, dates and sample size.
7. The claim is re-validated after a material model, price or native-feature change.

### 13.3 Commercial success measures

Thresholds are HUMAN DECISIONS (MPD-06), recorded before measurement. None is asserted here.

| ID | Measure | Definition | Evidence source |
|---|---|---|---|
| CS-01 | Net CPSO improvement | (CPSO_A − CPSO_X) / CPSO_A with interval, where X is the pre-registered arm. If D-03 is rejected, the recorded replacement measure of §12.4 | Proving reports |
| CS-02 | Quality non-inferiority | Success-rate and quality difference against margin | Evaluator |
| CS-03 | Verified-record coverage | Verified executions / all executions, stated per verification profile | Ledger and evidence records |
| CS-04 | Added latency | p50, p95, p99 overhead | Telemetry |
| CS-05 | Safe-fallback rate | Fallbacks / optimized requests; zero security-fail-open events | Telemetry and audit |
| CS-06 | Time to first value | Hours from install to first verified report | Onboarding records |
| CS-07 | Design-partner outcome | Partners meeting CS-01 and CS-02 / partners enrolled | Signed reports |
| CS-08 | Adoption and retention | Active deployments; partners converting and renewing | Commercial records |
| CS-09 | Unit economics | Cost to serve versus price | Finance records |
| CS-10 | Reliability | SLO attainment | Telemetry |

### 13.4 Stop and reposition conditions

If CS-01 is met on **no** chosen workload after overhead, a human must decide whether to change workload, narrow to governance and measurement value, reposition or stop. If it is met on some workloads only, claims are limited to those. The plan does not assume success.

## 14. Product and enterprise-readiness risks

| ID | Risk | Effect | Mitigation | Milestone |
|---|---|---|---|---|
| R-01 | Providers absorb context, caching and reasoning controls | Value shrinks | Native-baseline proving; integrate native features | MS-03 |
| R-02 | Optimizations do not beat a competent native setup | Central claim fails | Prove early; §13.4 | MS-03, MS-07 |
| R-03 | Measurement cannot be verified on real data | No claims possible | Resolve Requests A and B and gaps -11, -12, -15 | MS-02 |
| R-04 | Security intent not enforced in the execution path | Data or policy breach | EAF-006, 007 first; no non-synthetic data before | MS-01 |
| R-05 | Identity and tenant scope unowned | Isolation unproven; stream blocked | D-17 | MS-05A |
| R-06 | Gateways and frameworks cover governance and budgets | Weak differentiation | Verified economics; integration posture | MS-07 |
| R-07 | Scope is very large relative to evidence | Delivery never reaches proof | One workload; value test (§4.4); evidence-led enablement | All |
| R-08 | Governance overhead and record drift | Slow delivery; wrong starting state | MS-00; compact state record | MS-00 |
| R-09 | Evidence loss (volatile or local only; unpushed commits) | Cannot prove or reproduce | NEW-02; D-42 | MS-00, MS-02 |
| R-10 | Single machine, single provider, no CI | Fragile delivery | CI; second environment; ADR-0005 | MS-01 |
| R-11 | No customer evidence, positioning, licence | Not commercially viable | Design partners; decisions | MS-07, MS-09 |
| R-12 | Regulatory obligations unassessed | Blocked sales or liability | Legal assessment | MS-05B |
| R-13 | AI-only review of AI work | Undetected shared errors | Independent human or external review at release stages | MS-08 |
| R-14 | Concentration on one operator for all approvals | Decisions queue | Named delegates and an approval cadence (HUMAN DECISION) | All |

## 15. Open human decisions

Nothing here is decided. IDs `D-nn` are from the audit; `MPD-nn` are new.

### 15.1 Carried decisions

| ID | Decision | Blocks |
|---|---|---|
| D-01 | November verdict and repositioning (NOV-H1) | MS-03, MS-07 |
| D-02 | Positioning and first proving workload | MS-03, MS-07 |
| D-03 | Native-baseline amendment and CPSO method (NOV-H2) | MS-03 |
| D-04 | Proving lab ahead of P1 techniques (NOV-H3) | MS-04A order |
| D-05 | Meaning of "P0 closed" for Quality evaluation and Observability | MS-02 |
| D-06 | Governance model beyond P0 (units, states, tooling) | All new units, including MS-01 corrections |
| D-07 | Authority status of unapproved foundational documents | MS-00 |
| D-08 | N-5: governing restore formulation | MS-04A |
| D-09 | Coverage of the partial N-6 adoption | MS-04A |
| D-10 | Standing of `conventions.md` §13.11 and `architecture.md` §49.3/§49.8 | MS-04A |
| D-11 | DC-5 timing | `EXE-P1.1.B` |
| D-12 | DC-5 platform-wide validation alignment | `EXE-P1.1.B` |
| D-13 | `SOURCE-GAP-EXECPLAN-45` criterion (2) disposition | `EXE-P1.1.B` |
| D-14 | Whether criterion (2) is an explicit eligibility condition | `EXE-P1.1.B` |
| D-15 | Two further TS-5 sentences | MS-04A |
| D-16 | R1 and R3 | MS-04A |
| D-17 | Owner of identity and tenant scope | MS-05A |
| D-18 | Approval of the revised `EXE-P1.1.A` note | `EXE-P1.1.B` |
| D-19 | Request A: currency of cost limits | MS-02 |
| D-20 | Request B: production tokenizer | MS-02 |
| D-21 | Inapplicable non-nullable members in verified entries | MS-02 |
| D-22 | Quality and task-success producer | MS-02 |
| D-23 | ADR-0001 to ADR-0006 | Per §9.4 |
| D-24 | Ratify, replace or retire the interim adapter pattern | MS-01 |
| D-25 | Instruction roles across the port | MS-01 |
| D-26 | Reject-versus-same-result and uncertain-execution recovery | MS-06 |
| D-27 | Decision-path shape; library or service | MS-06 |
| D-28 | Policy authority, storage, organization co-scoping | MS-05A (interim), MS-05B |
| D-29 | T1.2, T1.3 and security-context contracts | MS-04A |
| D-30 | Capability registry versus static provider matrix (NOV-H4) | MS-03 |
| D-31 | Duplicate optimization: keep, register or remove | MS-01, MS-04A |
| D-32 | Enforce or refuse each declared security and policy field | MS-01 |
| D-33 | Applicable regulations, standards and certification intent | MS-05B, MS-09 |
| D-34 | Official-source verification (NOV-H6) | MS-03 |
| D-35 | Evidence retention and approval-record rule | MS-00 |
| D-36 | Credential-like files near the repository | MS-00 |
| D-37 | C-05 authorization classification | C-05 |
| D-38 | C-05 recovery procedure, if any | C-05 |
| D-39 | C-05 technical findings and exceptions | C-05 |
| D-40 | C-05 acceptance or rejection | C-05 |
| D-41 | Commit of uncommitted documents | MS-00 |
| D-42 | Push of local commits | MS-00 |
| D-43 | `.vscode` heap setting | MS-00 |
| D-44 | Recording the Set 2 commits | MS-00 |
| D-45 | Security-classified mapping onto context items | MS-05A |
| D-46 | Advisor, enforcer or owner per execution capability | MS-05B, MS-06 |
| D-47 | Layer 3 in core or spun out | MS-06 |
| D-48 | Adapter and gateway-proxy delivery approach; dashboards | MS-06 |

NOV-H5 (first workload) is part of D-02. NOV-H7 (composition before the proving lab) is overtaken in practice: the composition root unit was executed, though `SOURCE-GAP-EXECPLAN-40` is not closed and the decision was never recorded.

### 15.2 New decisions raised by this plan

| ID | Decision |
|---|---|
| MPD-01 | Approve, amend or reject this plan and its authority rules (§1) |
| MPD-02 | Adopt the capability hierarchy and ID rules (§4) |
| MPD-03 | Admit NEW-01 to NEW-04 |
| MPD-04 | Create the proposed registers (§16.3) |
| MPD-05 | Adopt the severity definitions and finding lifecycle (§8) |
| MPD-06 | Set commercial thresholds, licence and pricing |
| MPD-07 | Keep tier order, or pull forward the overhead guard, proving lab or experimentation |
| MPD-08 | Position toward the OWASP Agent Control Standard |
| MPD-09 | How the SDK/library deployment mode is met given a Java implementation |
| MPD-10 | Accept MS-00 as a programme precondition |
| MPD-11 | Measurement-verification rule: choose option A, B or C of §12.7 and, for A, the representation and profile contents, without substituting zero (entry condition of MS-02) |
| MPD-12 | Run early customer discovery alongside MS-01 to MS-03 |
| MPD-13 | Name the product owner for milestone acceptance and go, change or stop decisions |
| MPD-14 | Authorization of live measurement runs (§12.8): required before any run that contacts a provider (MS-02, MS-03, MS-07 and production) |

### 15.3 What each decision blocks

All 48 carried and 14 plan decisions appear; some (for example D-01, D-02, D-28, D-31, D-33, D-45, D-46, MPD-13, MPD-14) recur because they block at more than one point. A decision blocks only what is listed; unrelated approved work continues. "Adoption" means recording approval of this plan.

| Blocks | Decisions |
|---|---|
| Adoption | MPD-01. Decide with it, because they define what is adopted: MPD-02, MPD-10, MPD-13 |
| Nothing by itself; follows adoption | MPD-03 (admit NEW items), MPD-04 (registers), MPD-05 (severity and lifecycle), MPD-12 (early discovery) |
| MS-00 acceptance | D-07, D-35, D-36, D-41, D-42, D-43, D-44; D-37 to D-40 (a disposition, which may be a deferral with owner) |
| Specific work: C-05 acceptance, CAP-012 and any CLI extension | D-37, D-38, D-39, D-40 |
| Specific work: `EXE-P1.1.B` | D-11, D-12, D-13, D-14, D-18 |
| MS-01 | D-06 (new units), D-24, D-25, D-31, D-32 |
| MS-02 | MPD-11, D-05, D-19, D-20, D-21, D-22 |
| Any provider call | MPD-14 |
| MS-03 | D-01, D-02, D-03 (fallback exists), D-30 (fallback exists), D-34 |
| MS-04 items | D-04, D-08, D-09, D-10, D-15, D-16, D-29, D-31, D-45, MPD-07 |
| MS-05A | D-17, D-28 (interim), D-45 |
| MS-05B | D-28, D-33, D-46 |
| MS-06 | D-26, D-27, D-46, D-47, D-48, MPD-09 |
| MS-07 | D-01, D-02, MPD-14 |
| Each ADR's own point (§9.4) | D-23 |
| Standards work at MS-05A | MPD-08 |
| Release (MS-07 thresholds; MS-09) | MPD-06, D-02, D-33 (claims and certification) |
| Production usage | MS-08 acceptance (MPD-13), a standing MPD-14 approval, D-33 |

D-19 is the currency of policy cost limits (Request A); pricing-record currency is governed by §6.7 and does not answer it. D-20 is the production tokenizer (Request B). Neither is decided.

## 16. Traceability, registers and plan maintenance

### 16.1 Chain

`Requirement → Capability → Architecture → ADR → Contract → Work item → Implementation → Test → Evidence → Acceptance → Release`

| Link | Held in | State |
|---|---|---|
| Requirement | Problem statement, Engineering Specification | Exists |
| Capability | Appendix A (proposed mapping); proposed capability register later | Proposed |
| Architecture | `architecture.md` | Exists |
| ADR | `docs/adr/` | Exists |
| Contract | `interfaces.md` | Exists, partially realized |
| Work item | `docs/execution-plan.md` | Exists for part of the scope |
| Implementation | `control_plane/` and commits | Exists, partial; few files cite requirement IDs |
| Test | `control_plane/src/test` | Exists; most cite no requirement |
| Evidence | Evidence records | Fragmented |
| Acceptance | Execution-plan approvals; milestone acceptance record | Partial |
| Release | Release record | Absent |

Appendix A shows the chain per requirement as far as it exists today. A broken link is shown as broken. A document-level "FULLY TRACED" status is not implementation evidence.

### 16.2 Work intake (PLAN PROPOSAL; mandatory under this plan once approved)

This procedure adds no authorization and changes no command. `docs/execution-plan.md` remains the only place a unit is registered and the only source of execution authority. Until it adopts these fields, this procedure decides what this plan treats as ready to propose.

`Requirement identified → Impact assessment → Proposed work-item registration → Architecture and contract dependencies → Test and acceptance definition → Milestone placement → Execution-plan amendment → Human approval → Explicit Execute → Implementation`

| Step | Output | Who |
|---|---|---|
| 1 Requirement identified | Requirement ID, or a stated governance or operations need | Anyone |
| 2 Impact assessment | Capability, existing registered coverage, duplicates, security and privacy effect | Proposer |
| 3 Proposed work item | A draft with every field below, labelled PROPOSED | Proposer |
| 4 Dependencies | Architecture, contract and ADR prerequisites; a source change goes through that source's own process first | Proposer; architecture review |
| 5 Tests and acceptance | Verifiable criteria and evidence, fixed before implementation | Proposer; verification review |
| 6 Milestone placement | Milestone and typed dependencies, without reordering registered work | Proposer |
| 7 Execution-plan amendment | A versioned correction of the execution plan registering the unit | Only on human instruction |
| 8 Human approval | Recorded human approval of the registration | Human |
| 9 Explicit Execute | The execution plan's own command naming the unit (§18.11 to §18.20, §19.2.4, §18.14.9) | Human |
| 10 Implementation | Only the registered scope | Implementer |

**Required fields of each unit:** requirement IDs; capability ID and parent group; affected architecture; contracts and APIs; ADR dependencies; security and privacy implications; implementation scope and exclusions; test strategy; acceptance criteria; delivery dependencies; required evidence; responsible owner; risk classification (finding severity of §8.3 where a finding drives it, otherwise a stated risk); human-decision dependencies.

**Prohibited:**
- Reading a milestone assignment, an intake group or an Appendix E disposition as authorization.
- Implementing work that is not registered, except as the D-06 decision on operator-directed work (EAF-021, §10.2) provides. This bullet is a proposal within D-06; until it is decided the execution plan's present rules apply.
- An agent inferring, composing or recording an approval a human did not give.
- A duplicate unit for scope another unit owns. An unexecuted unit may be amended; remaining scope of an executed or approved unit gets a new unit that cites it, and the earlier approval is not stretched.
- A requirement with neither a registered unit nor a recorded disposition.

**Handling requirements without a registered item.** The audit counted 111; 116 name no registered unit, because five entries the audit counted as covered name none. With SEC-012, 114 are pending intake and 3 are proposed constraints. They are not that many projects. Appendix E places them in candidate intake groups that share a milestone and primary capability. At milestone entry each group is split or merged into units on architectural cohesion and shared acceptance criteria, with each requirement named in at least one unit or given another disposition:

| Disposition | Meaning | Who records it |
|---|---|---|
| PENDING INTAKE | Grouped; no unit yet | This plan |
| REGISTERED | A unit names it; sufficiency of coverage still to be shown. If coverage proves insufficient it returns to PENDING INTAKE | Execution plan |
| DEFERRED | Not in this milestone; target milestone and reason | Human |
| CONSTRAINT | Met by not building something; verified by inspection at milestone acceptance; no unit | Proposed here; human confirms |

**Closing the chain.** A milestone acceptance record lists every requirement the milestone owns with its unit, evidence link and acceptance result, or its recorded deferral. A milestone with a PENDING INTAKE requirement cannot be accepted. Release links are added by the release record.

### 16.3 Registers: reuse first

| Need | Reuse | Proposed new file (not created) | Purpose |
|---|---|---|---|
| Requirement status | Extend `docs/requirements-traceability.md` with implementation and evidence status | none | Avoid a second requirement list |
| Source gaps | Execution plan §38 and each document's register | none | Existing |
| Decisions | `docs/adr/` for architecture; execution plan for execution decisions | `docs/registers/decision-register.md` | One list of open D and MPD items |
| Capabilities | none | `docs/registers/capability-register.md` | Stable hierarchy and status |
| Findings | none | `docs/registers/findings-register.md` | Lifecycle of §8 |
| Standards | `docs/security.md` for mechanisms | `docs/registers/standards-register.md` | Versioned source mapping of §7 |

### 16.4 Maintaining this plan

- Version updates only, each with a reason, changed sections and reviewer (Appendix F for this version).
- State facts are dated and re-checked against the execution plan and git at each update.
- Review at every milestone entry and exit and after a material market, standard or provider change.
- This draft carries no approval. An approval must name the version and its SHA-256.

## Appendix A: requirement allocation and traceability chain (138 IDs)

Each requirement has one **primary** milestone: where its acceptance is first decided. Milestone and capability mapping are PLAN PROPOSAL, assigned by judgement and not verified requirement by requirement. The ADR, contract, work-item, implementation and test columns are copied or condensed from the audit's traceability file; its implementation and test links are partly inferred (EL-C). **Evidence, acceptance and release links do not exist for any requirement.** Full text and sources remain in the Engineering Specification and the audit file.

Status codes: D designed but not implemented; P partially implemented; I implemented, insufficiently verified; B blocked; E insufficient evidence. Contract: whether the audit found the ID explicitly named in `interfaces.md` (a blank does not mean the topic is uncovered).

| Requirement | St | Milestone | Capability (proposed) | ADR naming it | Contract names it | Work item (audit) | Implementation (audit) | Test (audit) |
|---|---|---|---|---|---|---|---|---|
| OBJ-035 | I | MS-01 | CAP-069 | none | yes | - | no orchestrator, training, model-runtime, provider or IDE code present (PS 52.20) | inspection only |
| SEC-001 | P | MS-01 | CAP-006 | none | yes | EXE-P0.5.*, REM-P0.5.C-01 | prompt_assembler/PromptAssembler, DuplicateBlock* | PromptAssemblerTest, DuplicateBlock*Test |
| NFR-007 | P | MS-01 | CAP-077 | 0000-index.md:85; 0001-cache-backing-store.md:84 | no | EXE-P0.3.* | sanitizer restore-original; dedup fail-open | SanitizerTest, DuplicateBlockEliminationTest |
| NFR-011 | I | MS-01 | CAP-005 | 0000-index.md:86; 0002-execution-truth-state-store.md:81 | yes | - | policy/context_policy/PreExecutionBudgetGate, PreExecutionCostEstimator | PreExecutionBudgetGateTest, PreExecutionCostEstimatorTest |
| NFR-013 | I | MS-01 | CAP-061 | 0000-index.md:87; 0003-ci-cd-platform.md:81 | no | all units | each existing stage is a separate class | 819 unit + 17 packaged tests recorded 2026-12-05 (saved reports; not re-run by this audit) |
| H18 | I | MS-01 | CAP-069 | 0005-provider-adapter-implementation-pattern.md:36,130 | no | - | no orchestrator, training, model-runtime, provider or IDE code present (PS 52.20) | inspection only |
| H20 | I | MS-01 | CAP-069 | none | yes | - | no orchestrator, training, model-runtime, provider or IDE code present (PS 52.20) | inspection only |
| AC-016 | I | MS-01 | CAP-077 | none | yes | TECH-004 work | prompt_assembler/PromptAssembler, DuplicateBlock* | PromptAssemblerTest, DuplicateBlock*Test |
| OBJ-011 | P | MS-02 | CAP-001 | none | yes | EXE-P0.1.*, REM-P0.1.* | accounting/ledger, accounting/measurement, accounting/producer | CostLedger*Test, ExecutionEntryProducerTest, FieldSourceMatrixTest |
| OBJ-022 | D | MS-02 | CAP-076 | none | no | not registered | none found | none found |
| OBJ-028 | D | MS-02 | CAP-056 | none | yes | not registered | none found | none found |
| SEC-008 | P | MS-02 | CAP-001, CAP-052 | none | no | EXE-P0.*.D | structured log lines; DuplicateBlockDecision | *ObservabilityTest |
| NFR-001 | E | MS-02 | CAP-003 | none | yes | not registered | none found | none found |
| NFR-006 | P | MS-02 | CAP-008 | 0000-index.md:88,133; 0004-telemetry-backend.md:82 | yes | not registered | structured log lines | *ObservabilityTest |
| NFR-010 | P | MS-02 | CAP-008, CAP-052 | 0000-index.md:88; 0004-telemetry-backend.md:82 | yes | not registered | reason codes, finding rule ids | CentralExecutionLayerTest |
| H06 | D | MS-02 | CAP-056 | none | no | not registered | none found | none found |
| AC-001 | P | MS-02 | CAP-001 | none | yes | not registered | local token counts (sanitizer, dedup); provider usage in ledger | TokenAccountingTraceTest |
| AC-003 | D | MS-02 | CAP-003 | none | yes | not registered | none found | none found |
| AC-004 | P | MS-02 | CAP-001, NEW-03 | none | no | REM-P0.4.B-01 | providers/adapters usage mapping; accounting/producer | AnthropicMessagesExecutionPortTest, ExecutionEntryProducerTest |
| AC-005 | P | MS-02 | CAP-001 | none | yes | REM-P0.1.B-02/-04 | accounting/ledger, accounting/measurement, accounting/producer | CostLedger*Test, ExecutionEntryProducerTest, FieldSourceMatrixTest |
| AC-015 | P | MS-02 | CAP-002 | 0000-index.md:87; 0003-ci-cd-platform.md:81 | yes | not registered | dedup before/after local counts | DuplicateBlockIntegrationTest |
| AC-031 | D | MS-02 | CAP-076 | none | no | not registered | none found | none found |
| AC-037 | P | MS-02 | CAP-008, CAP-052 | none | no | not registered | reason codes, finding rule ids | CentralExecutionLayerTest |
| AC-044 | D | MS-02 | CAP-056 | none | yes | not registered | none found | none found |
| OBJ-012 | P | MS-03 | CAP-002, CAP-062 | none | yes | EXE-P0.2.*; REM-P0.2.B-03 registered | benchmarking/BaselineRunner, evaluation/BaselineEvaluationRecord | Baseline*Test (fixture-based) |
| OBJ-026 | B | MS-03 | CAP-037, CAP-063 | none | yes | REM-P0.1.B-04 | accounting/ledger, accounting/measurement, accounting/producer | CostLedger*Test, ExecutionEntryProducerTest, FieldSourceMatrixTest |
| H04 | B | MS-03 | CAP-037, CAP-063 | none | yes | REM-P0.1.B-04 | accounting/ledger, accounting/measurement, accounting/producer | CostLedger*Test, ExecutionEntryProducerTest, FieldSourceMatrixTest |
| H19 | I | MS-03 | CAP-002 | none | no | REM-P0.1.B-04 | no savings claims; verified=false | ProducerHonestyGuardTest |
| AC-002 | B | MS-03 | CAP-001, CAP-063 | none | yes | not registered | accounting/ledger, accounting/measurement, accounting/producer | CostLedger*Test, ExecutionEntryProducerTest, FieldSourceMatrixTest |
| AC-017 | D | MS-03 | CAP-002, CAP-062 | none | yes | not registered | benchmarking/BaselineRunner, evaluation/BaselineEvaluationRecord | Baseline*Test (fixture-based) |
| AC-018 | I | MS-03 | CAP-002 | none | no | REM-P0.1.B-04 | no savings claims; verified=false | ProducerHonestyGuardTest |
| AC-020 | D | MS-03 | CAP-001, CAP-037 | none | no | not registered | none found | none found |
| AC-032 | D | MS-03 | CAP-064 | none | no | not registered | providers/profiles (pricing configuration only) | PricingAndTokenizationTest |
| AC-033 | D | MS-03 | CAP-063 | none | no | not registered | none found | none found |
| AC-042 | B | MS-03 | CAP-063 | none | yes | REM-P0.1.B-04 | accounting/ledger, accounting/measurement, accounting/producer | CostLedger*Test, ExecutionEntryProducerTest, FieldSourceMatrixTest |
| OBJ-014 | P | MS-05A | CAP-047, CAP-051 | none | yes | EXE-P0.1.E, EXE-P0.4.E | tenant-first stores; gate tenant match; secrets redaction | *TenantIsolationTest, CliRedactionTest |
| OBJ-021 | D | MS-05A | CAP-040, CAP-057 | none | yes | not registered | none found | none found |
| OBJ-034 | D | MS-05A | CAP-050 | none | yes | not registered | none found | none found |
| SEC-002 | D | MS-05A | CAP-040, CAP-051 | none | yes | not registered | none found | none found |
| SEC-004 | D | MS-05A | CAP-040, CAP-047 | none | no | not registered | none found | none found |
| SEC-012 | D | MS-05A | CAP-047 | none | yes | REM-P0.6.C-05 | self-declared containsPii; CLI refuses true | CliConfigurationTest |
| SEC-014 | D | MS-05A | CAP-048 | none | yes | not registered | none found | none found |
| SEC-016 | D | MS-05A | CAP-050 | none | yes | not registered | none found | none found |
| NFR-004 | P | MS-05A | CAP-051 | none | no | not registered | tenant-first stores | CostLedgerTenantIsolationTest, BaselineTenantScopingTest |
| H11 | D | MS-05A | CAP-048 | none | no | not registered | none found | none found |
| H14 | D | MS-05A | CAP-050 | none | no | not registered | none found | none found |
| AC-014 | P | MS-05A | CAP-051 | none | no | EXE-P0.1.E, EXE-P0.4.E | tenant-first stores; gate tenant match; secrets redaction | *TenantIsolationTest, CliRedactionTest |
| AC-048 | D | MS-05A | CAP-048 | none | yes | not registered | none found | none found |
| AC-051 | D | MS-05A | CAP-050 | none | yes | not registered | none found | none found |
| OBJ-001 | P | MS-04A | CAP-013, CAP-016, CAP-020 | none | yes | operator-directed TECH-004 work (v1.1.30) | prompt_assembler/PromptAssembler, DuplicateBlock* | PromptAssemblerTest, DuplicateBlock*Test |
| OBJ-002 | P | MS-04A | CAP-007, CAP-021 | none | no | EXE-P0.6.* | output_controls/OutputController | OutputController*Test |
| OBJ-003 | D | MS-04A | CAP-022, CAP-039 | none | no | not registered | none found | none found |
| OBJ-018 | D | MS-04A | CAP-039 | none | yes | not registered | none found | none found |
| OBJ-019 | D | MS-04A | CAP-039, CAP-057 | none | yes | not registered | none found | none found |
| SEC-003 | D | MS-04A | CAP-014 | none | no | not registered | none found | none found |
| SEC-005 | D | MS-04A | CAP-019, CAP-020 | none | no | not registered | none found | none found |
| SEC-006 | D | MS-04A | CAP-018 | none | no | not registered | none found | none found |
| SEC-010 | D | MS-04A | CAP-014, CAP-066 | none | no | not registered | none found | none found |
| NFR-009 | D | MS-04A | CAP-037, CAP-065 | none | no | REM-P0.6.C-02 | E1 harness (test tree) | LayerOverheadExperiment (skipped by default) |
| AC-006 | D | MS-04A | CAP-014 | none | no | not registered | none found | none found |
| AC-008 | D | MS-04A | CAP-017, CAP-074 | none | no | not registered | none found | none found |
| AC-009 | D | MS-04A | CAP-016, CAP-020 | none | no | not registered | none found | none found |
| AC-011 | P | MS-04A | CAP-007, CAP-021 | none | no | EXE-P0.6.* | output_controls/OutputController | OutputController*Test |
| AC-013 | D | MS-04A | CAP-018 | none | no | not registered | none found | none found |
| AC-019 | P | MS-04A | CAP-037, CAP-065 | none | no | TECH-004 work | prompt_assembler/PromptAssembler, DuplicateBlock* | PromptAssemblerTest, DuplicateBlock*Test |
| AC-034 | D | MS-04A | CAP-019, CAP-020 | none | no | not registered | none found | none found |
| OBJ-005 | D | MS-04B | CAP-014, CAP-026, CAP-029 | none | no | not registered | none found | none found |
| OBJ-007 | D | MS-04B | CAP-014, CAP-026, CAP-027, CAP-066 | none | no | not registered | none found | none found |
| OBJ-008 | D | MS-04B | CAP-024, CAP-025 | none | yes | not registered | none found | none found |
| OBJ-009 | D | MS-04B | CAP-028, CAP-034 | none | yes | not registered | none found | none found |
| OBJ-013 | P | MS-04B | CAP-010, CAP-011 | 0000-index.md:89,117; 0005-provider-adapter-implementation-pattern.md:82,88 | yes | REM-P0.5.C-01; operator-directed adapter; REM-P0.6.C-05 | providers/adapters (ExecutionPort, anthropic) | AbstractExecutionPortContract, Anthropic*Test, ProviderIndependenceBoundaryTest |
| SEC-007 | D | MS-04B | CAP-026 | none | yes | not registered | none found | none found |
| NFR-005 | I | MS-04B | CAP-010 | 0000-index.md:89,117; 0005-provider-adapter-implementation-pattern.md:82,87 | no | REM-P0.5.C-01 | providers/adapters (ExecutionPort, anthropic) | AbstractExecutionPortContract, Anthropic*Test, ProviderIndependenceBoundaryTest |
| AC-007 | D | MS-04B | CAP-026 | none | no | not registered | none found | none found |
| AC-010 | D | MS-04B | CAP-024, CAP-025 | none | no | not registered | none found | none found |
| AC-012 | D | MS-04B | CAP-029 | none | no | not registered | none found | none found |
| OBJ-025 | D | MS-05B | CAP-055 | 0002-execution-truth-state-store.md:105 | yes | not registered | none found | none found |
| OBJ-027 | B | MS-05B | CAP-005, CAP-046 | none | yes | REM-P0.4.B-01 | policy/context_policy/PreExecutionBudgetGate, PreExecutionCostEstimator | PreExecutionBudgetGateTest, PreExecutionCostEstimatorTest |
| OBJ-029 | D | MS-05B | CAP-047, CAP-075 | none | yes | not registered | none found | none found |
| OBJ-033 | D | MS-05B | CAP-049 | none | yes | not registered | none found | none found |
| SEC-009 | D | MS-05B | CAP-075 | none | no | not registered | none found | none found |
| SEC-011 | D | MS-05B | CAP-005, CAP-046 | none | yes | not registered | policy/context_policy/PreExecutionBudgetGate, PreExecutionCostEstimator | PreExecutionBudgetGateTest, PreExecutionCostEstimatorTest |
| SEC-013 | D | MS-05B | CAP-047, CAP-075 | 0000-index.md:88,133; 0004-telemetry-backend.md:82,94 | yes | not registered | none found | none found |
| SEC-015 | D | MS-05B | CAP-049 | none | yes | not registered | none found | none found |
| NFR-002 | P | MS-05B | CAP-047, CAP-050 | none | no | not registered | redaction; HTTPS-only; tenant keys | CliRedactionTest, AnthropicMessagesExecutionPortTest |
| NFR-003 | D | MS-05B | CAP-047, CAP-075 | none | no | not registered | none found | none found |
| NFR-012 | P | MS-05B | CAP-005, NEW-01 | none | yes | not registered | OptimizationPolicy (passed per call); Spring property for dedup | PolicyBudgetEnforcerTest |
| NFR-014 | D | MS-05B | CAP-055 | none | yes | not registered | none found | none found |
| H03 | D | MS-05B | CAP-055 | none | no | not registered | none found | none found |
| H05 | B | MS-05B | CAP-046 | none | no | REM-P0.4.B-01 | policy/context_policy/PreExecutionBudgetGate, PreExecutionCostEstimator | PreExecutionBudgetGateTest, PreExecutionCostEstimatorTest |
| H07 | D | MS-05B | CAP-047 | none | no | not registered | none found | none found |
| H13 | D | MS-05B | CAP-049 | none | no | not registered | none found | none found |
| H15 | P | MS-05B | CAP-052 | 0000-index.md:88; 0004-telemetry-backend.md:82 | no | not registered | reason codes, finding rule ids | CentralExecutionLayerTest |
| AC-041 | D | MS-05B | CAP-055 | none | yes | not registered | none found | none found |
| AC-043 | D | MS-05B | CAP-046 | none | yes | not registered | none found | none found |
| AC-045 | D | MS-05B | CAP-047 | none | yes | not registered | none found | none found |
| AC-050 | D | MS-05B | CAP-049 | none | yes | not registered | none found | none found |
| AC-052 | P | MS-05B | CAP-052 | none | no | not registered | reason codes, finding rule ids | CentralExecutionLayerTest |
| OBJ-023 | D | MS-06 | CAP-060 | none | yes | not registered | core/schemas/OperatingMode (type only) | CoreSchemaEnumFidelityTest |
| OBJ-024 | D | MS-06 | CAP-009, CAP-060 | none | yes | not registered | core/schemas/DecisionOwnership (type only) | CoreSchemaEnumFidelityTest |
| OBJ-030 | D | MS-06 | CAP-053 | none | yes | not registered | none found | none found |
| H01 | D | MS-06 | CAP-060 | none | yes | not registered | core/schemas/OperatingMode (type only) | CoreSchemaEnumFidelityTest |
| H02 | D | MS-06 | CAP-009, CAP-060 | none | no | not registered | core/schemas/DecisionOwnership (type only) | CoreSchemaEnumFidelityTest |
| H08 | D | MS-06 | CAP-053 | 0000-index.md:89,117; 0005-provider-adapter-implementation-pattern.md:30,82,89 | no | not registered | none found | none found |
| H17 | I | MS-06 | CAP-044 | 0005-provider-adapter-implementation-pattern.md:36,130 | no | - | no inference-serving code present | - |
| AC-036 | D | MS-06 | CAP-044 | none | no | not registered | none found | none found |
| AC-039 | D | MS-06 | CAP-060 | none | yes | not registered | core/schemas/OperatingMode (type only) | CoreSchemaEnumFidelityTest |
| AC-040 | D | MS-06 | CAP-009, CAP-060 | none | yes | not registered | none found | none found |
| AC-046 | D | MS-06 | CAP-053 | none | yes | not registered | none found | none found |
| OBJ-004 | D | MS-04D | CAP-042, CAP-059 | none | no | not registered | none found | none found |
| OBJ-006 | D | MS-04D | CAP-018, CAP-041 | none | yes | not registered | none found | none found |
| OBJ-010 | D | MS-04D | CAP-029 | none | yes | not registered | none found | none found |
| OBJ-015 | D | MS-04D | CAP-057 | 0000-index.md:86; 0002-execution-truth-state-store.md:81 | yes | not registered | none found | none found |
| OBJ-016 | D | MS-04D | CAP-057 | none | yes | not registered | none found | none found |
| OBJ-017 | D | MS-04D | CAP-057 | none | yes | not registered | none found | none found |
| OBJ-020 | P | MS-04D | CAP-057, CAP-077 | none | no | U1+U2 (unregistered) | providers/adapters failure classification | ExecutionFailureTest, AnthropicFailureClassificationTest, ProviderFailureAdmissionTest |
| OBJ-031 | D | MS-04D | CAP-057, CAP-058 | none | yes | not registered | none found | none found |
| OBJ-032 | D | MS-04D | CAP-054 | 0000-index.md:90,133; 0002-execution-truth-state-store.md:105; 0006-xec-coordination-mechanism.md:84 | yes | not registered | application/CentralExecutionLayer | CentralExecutionLayerTest |
| H09 | D | MS-04D | CAP-057, CAP-058 | none | yes | not registered | none found | none found |
| H10 | D | MS-04D | CAP-042 | none | no | not registered | none found | none found |
| H12 | D | MS-04D | CAP-054 | 0000-index.md:90,133; 0006-xec-coordination-mechanism.md:84 | no | not registered | application/CentralExecutionLayer | CentralExecutionLayerTest |
| H16 | D | MS-04D | CAP-057 | none | no | not registered | none found | none found |
| AC-021 | D | MS-04D | CAP-038 | none | no | not registered | none found | none found |
| AC-022 | D | MS-04D | CAP-039 | none | no | not registered | none found | none found |
| AC-023 | D | MS-04D | CAP-040 | none | no | not registered | none found | none found |
| AC-024 | P | MS-04D | CAP-039 | none | no | not registered | prompt_assembler/PromptAssembler, DuplicateBlock* | PromptAssemblerTest, DuplicateBlock*Test |
| AC-025 | D | MS-04D | CAP-039 | none | no | not registered | none found | none found |
| AC-026 | D | MS-04D | CAP-041 | none | no | not registered | none found | none found |
| AC-027 | D | MS-04D | CAP-041 | none | no | not registered | none found | none found |
| AC-028 | D | MS-04D | CAP-042, CAP-059 | none | no | not registered | none found | none found |
| AC-035 | D | MS-04D | CAP-042 | none | no | not registered | none found | none found |
| AC-038 | D | MS-04D | CAP-077 | none | no | not registered | none found | none found |
| AC-047 | D | MS-04D | CAP-057, CAP-058 | none | yes | not registered | none found | none found |
| AC-049 | D | MS-04D | CAP-054 | 0000-index.md:90,133; 0006-xec-coordination-mechanism.md:84 | yes | not registered | none found | none found |
| AC-053 | D | MS-04D | CAP-057 | none | no | not registered | none found | none found |
| AC-029 | D | MS-07 | CAP-043 | none | no | not registered | none found | none found |
| AC-030 | D | MS-07 | CAP-043 | none | no | not registered | none found | none found |
| NFR-008 | D | MS-08 | CAP-060 | none | no | not registered | none found | none found |

Count by milestone: MS-01 8; MS-02 16; MS-03 11; MS-05A 14; MS-04A 17; MS-04B 10; MS-04C 0; MS-05B 22; MS-06 11; MS-04D 26; MS-07 2; MS-08 1.

**Met by an early slice.** For these requirements the parent capability is listed in a later milestone; acceptance relies on the early slice named in MS-05A or MS-04A, which has no design yet: OBJ-018 (MS-04A; CAP-039 at MS-04D); OBJ-019 (MS-04A; CAP-039 at MS-04D, CAP-057 at MS-04D); OBJ-021 (MS-05A; CAP-040 at MS-04D, CAP-057 at MS-04D).

**Capabilities with no mapped requirement** (20): CAP-004, CAP-012, CAP-015, CAP-023, CAP-030, CAP-031, CAP-032, CAP-033, CAP-035, CAP-036, CAP-045, CAP-067, CAP-068, CAP-070, CAP-071, CAP-072, CAP-073, CAP-078, CAP-079, CAP-080. Their requirement link is not established by this plan.

Other requirement-like series stay in their own documents and are validated through the milestone that owns the capability: `EC-001` to `EC-222`, `SCN-*` (263), `TECH-001` to `TECH-020`, `DA-001` to `DA-025`, `OI`, `CL`, `CE`, `TE`, `AL`, `AR`, `QO`, `EL`, `QG`, `GSP`, `OBS`, `INFOPT`, `PROV`, `CACHE` and `SC`. The 80 capability rows do not trace each of these individually.

**Cross-cutting rows (MPR-12).** NFR-013 (testability), NFR-011 (determinism) and AC-018 (no unvalidated percentage as a guarantee) apply to every capability although one is named; AC-019's MS-04A placement depends on the unadopted MPD-07 pull-forward and is otherwise MS-04D. The rows are unchanged; the proposed capability register records cross-cutting links.

## Appendix B: capability hierarchy and cross-reference (80 historical IDs)

Names and implementation status are from the final audit register. Group and milestone are PLAN PROPOSAL.

| ID | Capability (audit name) | Group | Tier or origin | Implementation status | Milestone |
|---|---|---|---|---|---|
| CAP-001 | Token accounting and cost ledger | MPG-F1 | ARCH 36 P0 | Partially implemented | MS-01 |
| CAP-002 | Baseline benchmark harness | MPG-F1 | ARCH 36 P0 | Partially implemented | MS-02 |
| CAP-003 | Quality evaluation | MPG-F1 | ARCH 36 P0 | Not addressed in code | MS-02 |
| CAP-004 | Sanitizer (T1.1) | MPG-B1 | ARCH 36 P0 | Partially implemented | MS-01 |
| CAP-005 | Context policy / budget gate | MPG-E1 | ARCH 36 P0 | Partially implemented | MS-01 |
| CAP-006 | Prompt assembler | MPG-B1 | ARCH 36 P0 | Partially implemented | MS-01 |
| CAP-007 | Output controls | MPG-D2 | ARCH 36 P0 | Partially implemented | MS-01 |
| CAP-008 | Observability (P0 item) | MPG-G2 | ARCH 36 P0 | Partially implemented | MS-02 |
| CAP-009 | Central execution layer and composition root | MPG-G1 | Post-Gate remediation | Implemented but insufficiently verified | MS-01 |
| CAP-010 | Provider-neutral execution port | MPG-D1 | Post-Gate remediation | Implemented but insufficiently verified | MS-01 |
| CAP-011 | Anthropic provider adapter | MPG-D1 | Operator-directed | Implemented but insufficiently verified | MS-01 |
| CAP-012 | Local CLI and packaged jar | MPG-G1 | C-05 (authorization classification unresolved) | Implemented but insufficiently verified | MS-01 |
| CAP-013 | Exact duplicate-block elimination (interim TECH-004) | MPG-B1 | Operator-directed | Implemented but insufficiently verified | MS-04A |
| CAP-014 | Exact prompt caching | MPG-B4 | ARCH 36 P1 | Designed but not implemented | MS-04A |
| CAP-015 | Context deduplication (canonical TECH-004; the interim form is CAP-013) | MPG-B1 | ARCH 36 P1 | Partially implemented | MS-04A |
| CAP-016 | Context pruning | MPG-B2 | ARCH 36 P1 | Designed but not implemented | MS-04A |
| CAP-017 | Adaptive Top-K | MPG-B3 | ARCH 36 P1 | Designed but not implemented | MS-04A |
| CAP-018 | Tool-output filtering | MPG-C1 | ARCH 36 P1 | Designed but not implemented | MS-04A |
| CAP-019 | Query compression | MPG-B1 | ARCH 36 P1 | Designed but not implemented | MS-04A |
| CAP-020 | Context compression | MPG-B2 | ARCH 36 P1 | Designed but not implemented | MS-04A |
| CAP-021 | Output schema/length control (P1 form) | MPG-D2 | ARCH 36 P1 | Designed but not implemented | MS-04A |
| CAP-022 | Soft reset | MPG-B2 | ARCH 36 P1 | Designed but not implemented | MS-04A |
| CAP-023 | Context-engine typed foundation | MPG-B2 | Plan 19.2 | Blocked | MS-04A |
| CAP-024 | Model routing | MPG-D2 | ARCH 36 P2 | Designed but not implemented | MS-04B |
| CAP-025 | Model cascade | MPG-D2 | ARCH 36 P2 | Designed but not implemented | MS-04B |
| CAP-026 | Semantic caching | MPG-B4 | ARCH 36 P2 | Designed but not implemented | MS-04B |
| CAP-027 | Tool-result caching | MPG-B4 | ARCH 36 P2 | Designed but not implemented | MS-04B |
| CAP-028 | Reasoning-budget controller | MPG-D2 | ARCH 36 P2 | Designed but not implemented | MS-04B |
| CAP-029 | Agent early exit | MPG-C1 | ARCH 36 P2 | Designed but not implemented | MS-04B |
| CAP-030 | Token-aware ranking | MPG-B3 | ARCH 36 P3 | Designed but not implemented | MS-04C |
| CAP-031 | Context reordering | MPG-B1 | ARCH 36 P3 | Designed but not implemented | MS-04C |
| CAP-032 | Learned routing | MPG-D2 | ARCH 36 P3 | Designed but not implemented | MS-04C |
| CAP-033 | Advanced compression | MPG-B2 | ARCH 36 P3 | Designed but not implemented | MS-04C |
| CAP-034 | Dynamic budget allocation | MPG-B2 | ARCH 36 P3 | Designed but not implemented | MS-04C |
| CAP-035 | Batch optimization | MPG-D2 | ARCH 36 P3 | Designed but not implemented | MS-04C |
| CAP-036 | Optimization Decision Engine (OI-001) | MPG-A1 | ARCH 36 P4 | Designed but not implemented | MS-04D |
| CAP-037 | Cost-of-Optimization Controller (OI-002) | MPG-A1 | ARCH 36 P4 | Designed but not implemented | MS-04D |
| CAP-038 | Adaptive depth, utility/ROI and outcome-based optimization (OI-003..005) | MPG-A1 | ARCH 36 P4 | Designed but not implemented | MS-04D |
| CAP-039 | Context lifecycle intelligence (dependency graph, freshness, reversibility, compaction) | MPG-B2 | ARCH 36 P4 | Designed but not implemented | MS-04D |
| CAP-040 | Cache economics and cache-aware construction | MPG-B4 | ARCH 36 P4 | Designed but not implemented | MS-04D |
| CAP-041 | Tool-call ROI, argument optimization, dynamic and programmatic tools | MPG-C1 | ARCH 36 P4 | Designed but not implemented | MS-04D |
| CAP-042 | Agent loop progress, sub-agent economics, adaptive control (AL/AR) | MPG-C1 | ARCH 36 P4 | Designed but not implemented | MS-04D |
| CAP-043 | Shadow, A/B and continuous policy learning (EL-001..005) | MPG-A2 | ARCH 36 P4 | Designed but not implemented | MS-07 |
| CAP-044 | Inference/serving optimization (INFOPT-001..011) | MPG-H1 | ARCH 36 P5 | Designed but not implemented | Deferred |
| CAP-045 | Developer-agent modules (DA, 25) | MPG-C2 | ARCH 22 | Designed but not implemented | MS-04A |
| CAP-046 | Spend Governance Engine and spend circuit breakers (SGE) | MPG-E1 | ARCH 47 | Designed but not implemented | MS-05B |
| CAP-047 | Data Governance Engine, classification and erasure (DGE) | MPG-E2 | ARCH 47 | Designed but not implemented | MS-05A |
| CAP-048 | Tool/MCP Trust Gate (TMG) | MPG-E3 | ARCH 47 | Designed but not implemented | MS-05A |
| CAP-049 | Human Approval Gate (HAG) | MPG-E3 | ARCH 47 | Designed but not implemented | MS-05B |
| CAP-050 | Content Integrity Screen / prompt-injection defence (CIS) | MPG-E2 | ARCH 47 | Designed but not implemented | MS-05A |
| CAP-051 | Trusted identity and tenant scope resolution | MPG-E1 | ARCH 49 | Blocked | MS-05A |
| CAP-052 | Platform security audit capability / durable audit | MPG-E3 | INTF 27.4 | Designed but not implemented | MS-05B |
| CAP-053 | Feasibility Tier Registry (FTR) | MPG-G1 | ARCH 47 | Designed but not implemented | MS-06 |
| CAP-054 | Cross-Execution Coordinator (XEC) | MPG-C3 | ARCH 47 | Designed but not implemented | MS-04D |
| CAP-055 | Self-Protection Controller (SPC) and latency budget | MPG-E3 | ARCH 47 | Designed but not implemented | MS-05B |
| CAP-056 | Verifier Calibration Layer (VCL) / independent verifier reliability | MPG-E3 | ARCH 47; H06 | Designed but not implemented | MS-02 |
| CAP-057 | Execution truth: ESM, CVM, WVM, CPM, RE, CIG, CEC, PRV, DPE, CAR, SRP, SPM, RCO (context integrity, state reconciliation) | MPG-C3 | ARCH 46 | Designed but not implemented | MS-04D |
| CAP-058 | Memory hierarchy | MPG-B3 | PS; INTF 16 | Designed but not implemented | MS-04D |
| CAP-059 | Multi-agent and delegation optimization (first-class environment D) | MPG-C2 | PS 4; ARCH 18; Nov 2026 | Designed but not implemented | MS-04D |
| CAP-060 | Enterprise deployment and integration (API/LLM gateway proxy, SDK/middleware, MCP, agent harness, provider integrations) | MPG-G1 | PS 4; ARCH 33 | Designed but not implemented | MS-06 |
| CAP-061 | CI/CD, release and supply-chain controls | MPG-G1 | ADR-0003; implementation-plan 16 | Not addressed in code | MS-01 |
| CAP-062 | Native Baseline Intelligence (native-optimized comparison arm) | MPG-F2 | Nov 2026 | Not addressed | MS-03 |
| CAP-063 | Cost per successful outcome measurement | MPG-F1 | Nov 2026; OI-005; AC-033 | Designed but not implemented | MS-03 |
| CAP-064 | Provider capability registry and drift intelligence | MPG-D1 | Nov 2026 | Not addressed | MS-03 |
| CAP-065 | Optimization-overhead guard | MPG-A1 | Sept (OI-002 earlier); Nov | Designed but not implemented | MS-04A |
| CAP-066 | Provider-native cache integration (cache-aware assembly) | MPG-B1 | Nov 2026; CACHE-005 | Designed but not implemented | MS-04A |
| CAP-067 | Three-arm proving lab (native, EAIOC, hybrid); EL shadow/A-B itself is existing P4 scope in the P4 row above | MPG-A2 | Nov 2026 | Designed but not implemented | MS-03 |
| CAP-068 | Agent execution economics and governance positioning | MPG-X | Sept option G; Nov verdict | Designed but not implemented | MS-07 |
| CAP-069 | Anti-scope: replacement orchestrator, model training, model-runtime platform, provider infrastructure, developer IDE, coding-agent UX; inference-serving internals | MPG-X | PS 52.20 (H20); H17 | Not applicable | Excluded |
| CAP-070 | Dashboards and reports (executive, engineering, product/operations) | MPG-G2 | PS 12, 30 item 16; ARCH 31.1 | Designed but not implemented | MS-06 |
| CAP-071 | Task/Complexity Analyzer (T0.2) | MPG-B2 | ARCH 10 | Designed but not implemented | MS-04D |
| CAP-072 | Intent Classifier (T1.2) | MPG-B2 | PS 6; ARCH 11 | Designed but not implemented | MS-04A |
| CAP-073 | Entity Extraction (T1.3) | MPG-B2 | PS 6; ARCH 11 | Designed but not implemented | MS-04A |
| CAP-074 | Retrieval optimization engine | MPG-B3 | PS 30 item 4 | Designed but not implemented | MS-04A |
| CAP-075 | Data retention policies | MPG-E2 | PS 10, 23 | Designed but not implemented | MS-05B |
| CAP-076 | Regression testing and detection | MPG-A2 | PS 22; ARCH 35 | Designed but not implemented | MS-02 |
| CAP-077 | Fallback and recovery mechanism (general) | MPG-C3 | PS 11, 30 item 13 | Partially implemented | MS-01 |
| CAP-078 | Cache fragmentation diagnosis (detail of the P4 cache-economics group row) | MPG-B4 | ARCH 36 P4 | Designed but not implemented | MS-04D |
| CAP-079 | Marginal-gain model routing (detail of the P4 agent/adaptive-control group row) | MPG-C1 | ARCH 36 P4 | Designed but not implemented | MS-04D |
| CAP-080 | Verifier-guided escalation (detail of the P4 agent/adaptive-control group row) | MPG-C1 | ARCH 36 P4 | Designed but not implemented | MS-04D |

## Appendix C: findings allocation (54 findings)

Severity and root-cause code are the audit's. Milestone is where correction is planned, PLAN PROPOSAL; it neither changes severity nor closes anything. `EAF-052` was withdrawn at audit review and its ID is not reused. Full records are in the audit register.

Root-cause codes: RC-A measurement chain; RC-B identity and policy authority; RC-C contract narrowing; RC-D governance model; RC-E no durable substrate; RC-F documentation drift; RC-G adopted scope not built; RC-H enforcement placement; RC-I release engineering absent.

| ID | Severity | Title (audit) | Root cause | Milestone | Decision authority |
|---|---|---|---|---|---|
| EAF-001 | P0 | No real execution can produce a verified measurement | RC-A | MS-02 | Human + Architect |
| EAF-002 | P0 | Identity and tenant scope have no owner or implementation; context stream blocked | RC-B | MS-05A | Human |
| EAF-003 | P1 | Cost caps cannot be applied: no currency basis (Request A) | RC-A | MS-02 | Human |
| EAF-004 | P1 | No certified tokenizer (Request B) | RC-A | MS-02 | Human + Architect |
| EAF-005 | P1 | P0 gates closed while P0 'Quality evaluation' has no evaluator | RC-A | MS-02 | Human |
| EAF-006 | P1 | Central execution layer does not enforce declared security or policy fields | RC-H | MS-01 | Architect + Human |
| EAF-007 | P1 | System and developer instructions are sent as one user-role message | RC-C | MS-01 | Architect |
| EAF-008 | P2 | bypassOptimization is accepted and never read | RC-C | MS-01 | Engineering |
| EAF-009 | P2 | Optimization enablement is a process-wide property, not policy or tenant scoped | RC-C | MS-04A | Architect |
| EAF-010 | P1 | All state is in memory: ledger, measurements, audit, duplicate protection | RC-E | MS-05B | Human + Architect |
| EAF-011 | P2 | Observability is log lines only | RC-E | MS-02 | Human |
| EAF-012 | P1 | No policy authority: no store, retrieval or ownership | RC-B | MS-05B | Human + Architect |
| EAF-013 | P2 | Sanitizer normalization is a no-op | - | MS-04A | Human |
| EAF-014 | P2 | Output control is truncation by a local estimator | - | MS-04A | Human |
| EAF-015 | P2 | Components wired or compiled but unused by the product path | RC-C | MS-01 | Architect |
| EAF-016 | P2 | One provider adapter; live behaviour not evidenced by primary artifact | RC-G | MS-01 | Human |
| EAF-017 | P2 | C-05 audit P2 items open | - | MS-00 | Human |
| EAF-018 | P1 | REM-P0.6.C-05 has no final human acceptance | RC-D | MS-00 | Human |
| EAF-019 | P1 | Authoritative record is partly uncommitted and unpushed | RC-D | MS-00 | Human |
| EAF-020 | P1 | Nine production/test commits are not recorded in the plan | RC-D | MS-00 | Human |
| EAF-021 | P2 | Product work executed outside registered units | RC-D | MS-00 | Human |
| EAF-022 | P2 | CLAUDE.md status is stale | RC-F | MS-00 | Engineering |
| EAF-023 | P2 | Execution plan internal status contradicts itself | RC-F | MS-00 | Engineering |
| EAF-024 | P2 | Plan is too large to serve as a single state source | RC-D | MS-00 | Human |
| EAF-025 | P2 | Execution tooling covers P0 and two P1 units only | RC-D | MS-00 | Human |
| EAF-026 | P2 | Blocked-unit and verdict rules conflict | RC-D | MS-00 | Human |
| EAF-027 | P2 | Approval and review evidence is not tamper-evident | RC-D | MS-08 | Human |
| EAF-028 | P1 | Strategic and measurement evidence lives in volatile locations | RC-D | MS-00 | Human |
| EAF-029 | P1 | Foundational documents have no recorded approval | RC-D | MS-00 | Human |
| EAF-030 | P3 | Architecture states wrong counts | RC-F | MS-00 | Engineering |
| EAF-031 | P2 | Requirements traceability predates implementation and is document-level only | RC-F | MS-02 | Engineering |
| EAF-032 | P2 | Scenario matrix and P1 runbook are stale | RC-F | MS-04A | Human |
| EAF-033 | P2 | Provider and model facts are static | RC-A | MS-03 | Architect |
| EAF-034 | P3 | Downstream headers cite older upstream revisions | RC-F | MS-00 | Engineering |
| EAF-035 | P2 | Most contracts have no realization; realized ones are narrowed | RC-C | MS-04A | Architect |
| EAF-036 | P2 | Logical task context and model-admitted context are not represented | RC-C | MS-04A | Architect |
| EAF-037 | P2 | Execution-state, side-effect and concurrency components absent | RC-G | MS-04D | Human |
| EAF-038 | P1 | Governance and safety plane absent | RC-G | MS-05B | Human |
| EAF-039 | P1 | No native-optimized baseline or cost-per-successful-outcome measurement | RC-A | MS-03 | Human |
| EAF-040 | P2 | No optimization-overhead guard; decision layer sits after the techniques | RC-A | MS-04A | Human |
| EAF-041 | P2 | Several September items are addressed on paper only, some not at all | - | MS-05B | Human |
| EAF-042 | P2 | No mapping to any external security or AI-management standard | - | MS-05B | Human |
| EAF-043 | P2 | No CI, deployment assets, dependency scan or release process | RC-I | MS-01 | Human |
| EAF-044 | P2 | No security, load, soak or live-integration test suites | RC-I | MS-08 | Engineering |
| EAF-045 | P2 | Q9 reject-versus-same-result and failed-execution recovery unresolved | RC-E | MS-06 | Human |
| EAF-046 | P3 | Build reproducibility shown on one machine and repository cache only | RC-I | MS-08 | Engineering |
| EAF-047 | P3 | Uncommitted editor setting sets a 128 GB Java language-server heap | - | MS-00 | Human |
| EAF-048 | P2 | Credential-like files sit in the parent folder of the repository | - | MS-00 | Human |
| EAF-049 | P2 | No customer evidence, positioning decision, licence or README | - | MS-07 | Human |
| EAF-050 | P2 | Three of four first-class environments have no executable path | RC-G | MS-04D | Human |
| EAF-051 | P2 | Provider guide overstates configuration strictness for the non-CLI entry point | RC-C | MS-01 | Engineering |
| EAF-053 | P2 | Execution-state portability is not represented (September rated it Critical) | RC-G | MS-04D | Architect |
| EAF-054 | P3 | Local token estimate and provider-reported usage differed on the one live call | RC-A | MS-02 | Engineering |
| EAF-055 | P1 | No source maps 'security-classified content' onto ContextItem (SOURCE-GAP-EXECPLAN-44, open) | RC-B | MS-05A | Human + Architect |

## Appendix D: source gaps, accepted decisions and work items

### D.1 Execution-plan source gaps that are material (copy; plan §38 governs)

| Gaps | Subject | Milestone |
|---|---|---|
| `-01`, `-29`, `-30`, `-31`, `-35` | Telemetry sink, spans, metrics, failure logging, durable events | MS-02 (durable events MS-05B) |
| `-02`, `-03` | Package placement; missing dedicated scenarios (non-blocking) | MS-01 |
| `-09`, `-10`, `-13`, `-14` | Evaluation record tenancy, comparison contract, error form, `verified` in schema | MS-02 |
| `-11`, `-12`, `-15` | Quality producer, inapplicable values, baseline capture | MS-02 |
| `-18`, `-19`, `-21` to `-26` | Sanitizer behaviour and deferred transforms | MS-04A |
| `CORE-GAP-03` | `OptimizationPlan` incomplete (a core-series gap, not an execution-plan ID); open | MS-04A |
| `-32`, `-33` | Policy storage and overrides | MS-05B |
| `-36` | Assembly ledger schema | MS-02 |
| `-37`, `-38`, `-39` | Output schema selection, field budgets, safe truncation | MS-04A |
| `-40` | Composition root; remediation delivered, **gap not closed** | MS-01 |
| `-41`, `-42`, `-43` | Intent, entity and security-context contracts | MS-04A |
| `-44` | Security-classified mapping (blocking for dependent units) | MS-05A |
| `-45` | Tenant isolation contract conflict (blocks `EXE-P1.1.B`) | MS-04A (that unit); MS-05A |
| `-46` to `-53` | Identity owner, creators, organization identity, audit, containers, schema conformance, downstream alignment, enforcement units | MS-05A, MS-05B (audit); `-52` also MS-00 |

All IDs are `SOURCE-GAP-EXECPLAN-nn`. The audit counted 53 execution-plan gap IDs, 58 IDs in other source-gap series, 7 contradiction IDs and 3 core-gap IDs as mentions, not as open items; a per-gap disposition across all series was not rebuilt. `SOURCE-GAP-IRG-02` (no interim telemetry sink) bears on MS-02; `SOURCE-GAP-ARCH-01` (regulatory applicability) bears on MS-05B and `-02` (screening mechanisms) on MS-05A; `SOURCE-GAP-EVAL-01` (`RegressionReport`) bears on MS-02. Nothing is closed by this plan.

### D.2 Accepted decisions preserved (as recorded; not re-adjudicated)

| Decision | Content |
|---|---|
| HDR-1 to HDR-4 | Fail-closed policy fetch; no blanket output-limit exemption for classification; ADR-0007; composition root as P1 prerequisite |
| HDR-5 to HDR-13 | P1 scope narrowings (plan §19.1), including HDR-7's mandatory fail-closed condition |
| Q1 to Q13 | Post-Gate remediation decisions (plan §18.14.9) |
| ADR-0007 | Accepted |
| C-05 operator confirmation (plan v1.1.43) | The 4 December instruction was authorization in substance for the original implementation; not an approval, gate, gap closure or waiver |
| N-6 | Adopted in part (forward-looking target) |
| DC-5 | Defined as a prerequisite; alignment decision **open** |
| R2 | Assessment standard recorded; criterion (2) NOT SATISFIED |
| C05-H1 to C05-H8 | That unit's approvals; do not imply its acceptance |
| HD-CG and HD-CE series | Capability and continuation decisions recorded in the plan |

Open and unchanged: Request A, Request B, N-5, DC-5, R1, R3.

### D.3 Registered work items (copy; plan wins)

| Items | Recorded state |
|---|---|
| `EXE-P0.1` to `EXE-P0.6` sub-phases and six Capability Gates | Gate approved (some sub-phases not applicable) |
| `REM-P0.1.A-01`, `-02`; `REM-P0.1.B-01`, `-02`, `-03`, `-04` | Approved |
| `REM-P0.2.B-01`, `-02` | Approved |
| `REM-P0.2.B-03` | Registered, not executed |
| `REM-P0.4.B-01`; `REM-P0.5.C-01`; `REM-P0.6.C-01` | Approved; composition proven with a test adapter only at that time |
| `REM-P0.6.C-02` | Approved as bounded measurement |
| `REM-P0.6.C-05` | Human approval pending |
| `EXE-P1.1.A` | Not approved for the current contract |
| `EXE-P1.1.B` | Blocked, not authorized |

Operator-directed, unregistered work (recorded as such): first provider slice and pre-live hardening (plan v1.1.28, v1.1.29); the live-call evidence commit `b8de59e`; exact duplicate-block optimization (v1.1.30).

## Appendix E: requirement work-intake disposition (138 IDs)

Derived from the work-item column of Appendix A (audit data). Each requirement appears once: 21 registered, 3 proposed as constraints, 114 pending intake. SEC-012's only item is `REM-P0.6.C-05`, which is unaccepted and not to be extended (§10.3), so it is pending. The audit counted 111 without a registered item and 27 with one. Five of those 27 name no registered unit (NFR-013, AC-016, OBJ-001, AC-019, OBJ-020: unregistered duplicate-removal or execution-state work, or the generic "all units"), so they are pending here: 22 requirements name a registered unit and 116 do not. Groups are candidates (PLAN PROPOSAL), keyed by milestone and primary capability; they are not unit IDs.

### E.1 Registered item exists (sufficiency to be shown at milestone acceptance)

| Requirement | Milestone | Registered item (audit) |
|---|---|---|
| SEC-001 | MS-01 | EXE-P0.5.*, REM-P0.5.C-01 |
| NFR-007 | MS-01 | EXE-P0.3.* |
| OBJ-011 | MS-02 | EXE-P0.1.*, REM-P0.1.* |
| SEC-008 | MS-02 | EXE-P0.*.D |
| AC-004 | MS-02 | REM-P0.4.B-01 |
| AC-005 | MS-02 | REM-P0.1.B-02/-04 |
| OBJ-012 | MS-03 | EXE-P0.2.*; REM-P0.2.B-03 registered |
| OBJ-026 | MS-03 | REM-P0.1.B-04 |
| H04 | MS-03 | REM-P0.1.B-04 |
| H19 | MS-03 | REM-P0.1.B-04 |
| AC-018 | MS-03 | REM-P0.1.B-04 |
| AC-042 | MS-03 | REM-P0.1.B-04 |
| OBJ-014 | MS-05A | EXE-P0.1.E, EXE-P0.4.E |
| AC-014 | MS-05A | EXE-P0.1.E, EXE-P0.4.E |
| OBJ-002 | MS-04A | EXE-P0.6.* |
| NFR-009 | MS-04A | REM-P0.6.C-02 |
| AC-011 | MS-04A | EXE-P0.6.* |
| OBJ-013 | MS-04B | REM-P0.5.C-01; operator-directed adapter; REM-P0.6.C-05 |
| NFR-005 | MS-04B | REM-P0.5.C-01 |
| OBJ-027 | MS-05B | REM-P0.4.B-01 |
| H05 | MS-05B | REM-P0.4.B-01 |

### E.2 Proposed constraints (no unit; human to confirm)

| Requirement | Milestone | Basis |
|---|---|---|
| OBJ-035 | MS-01 | Anti-scope, CAP-069 |
| H18 | MS-01 | Anti-scope, CAP-069 |
| H20 | MS-01 | Anti-scope, CAP-069 |

### E.3 Pending intake

| Intake group | Milestone | Primary capability | Requirements |
|---|---|---|---|
| IG-01 | MS-01 | CAP-005 | NFR-011 |
| IG-02 | MS-01 | CAP-061 | NFR-013 |
| IG-03 | MS-01 | CAP-077 | AC-016 |
| IG-04 | MS-02 | CAP-001 | AC-001 |
| IG-05 | MS-02 | CAP-002 | AC-015 |
| IG-06 | MS-02 | CAP-003 | NFR-001, AC-003 |
| IG-07 | MS-02 | CAP-008 | NFR-006, NFR-010, AC-037 |
| IG-08 | MS-02 | CAP-056 | OBJ-028, H06, AC-044 |
| IG-09 | MS-02 | CAP-076 | OBJ-022, AC-031 |
| IG-10 | MS-03 | CAP-001 | AC-002, AC-020 |
| IG-11 | MS-03 | CAP-002 | AC-017 |
| IG-12 | MS-03 | CAP-063 | AC-033 |
| IG-13 | MS-03 | CAP-064 | AC-032 |
| IG-14 | MS-04A | CAP-013 | OBJ-001 |
| IG-15 | MS-04A | CAP-014 | SEC-003, SEC-010, AC-006 |
| IG-16 | MS-04A | CAP-016 | AC-009 |
| IG-17 | MS-04A | CAP-017 | AC-008 |
| IG-18 | MS-04A | CAP-018 | SEC-006, AC-013 |
| IG-19 | MS-04A | CAP-019 | SEC-005, AC-034 |
| IG-20 | MS-04A | CAP-022 | OBJ-003 |
| IG-21 | MS-04A | CAP-037 | AC-019 |
| IG-22 | MS-04A | CAP-039 | OBJ-018, OBJ-019 |
| IG-23 | MS-04B | CAP-014 | OBJ-005, OBJ-007 |
| IG-24 | MS-04B | CAP-024 | OBJ-008, AC-010 |
| IG-25 | MS-04B | CAP-026 | SEC-007, AC-007 |
| IG-26 | MS-04B | CAP-028 | OBJ-009 |
| IG-27 | MS-04B | CAP-029 | AC-012 |
| IG-28 | MS-04D | CAP-018 | OBJ-006 |
| IG-29 | MS-04D | CAP-029 | OBJ-010 |
| IG-30 | MS-04D | CAP-038 | AC-021 |
| IG-31 | MS-04D | CAP-039 | AC-022, AC-024, AC-025 |
| IG-32 | MS-04D | CAP-040 | AC-023 |
| IG-33 | MS-04D | CAP-041 | AC-026, AC-027 |
| IG-34 | MS-04D | CAP-042 | OBJ-004, H10, AC-028, AC-035 |
| IG-35 | MS-04D | CAP-054 | OBJ-032, H12, AC-049 |
| IG-36 | MS-04D | CAP-057 | OBJ-015, OBJ-016, OBJ-017, OBJ-020, OBJ-031, H09, H16, AC-047, AC-053 |
| IG-37 | MS-04D | CAP-077 | AC-038 |
| IG-38 | MS-05A | CAP-040 | OBJ-021, SEC-002, SEC-004 |
| IG-39 | MS-05A | CAP-048 | SEC-014, H11, AC-048 |
| IG-40 | MS-05A | CAP-050 | OBJ-034, SEC-016, H14, AC-051 |
| IG-41 | MS-05A | CAP-051 | NFR-004 |
| IG-55 | MS-05A | CAP-047 | SEC-012 |
| IG-42 | MS-05B | CAP-005 | SEC-011, NFR-012 |
| IG-43 | MS-05B | CAP-046 | AC-043 |
| IG-44 | MS-05B | CAP-047 | OBJ-029, SEC-013, NFR-002, NFR-003, H07, AC-045 |
| IG-45 | MS-05B | CAP-049 | OBJ-033, SEC-015, H13, AC-050 |
| IG-46 | MS-05B | CAP-052 | H15, AC-052 |
| IG-47 | MS-05B | CAP-055 | OBJ-025, NFR-014, H03, AC-041 |
| IG-48 | MS-05B | CAP-075 | SEC-009 |
| IG-49 | MS-06 | CAP-009 | OBJ-024, H02, AC-040 |
| IG-50 | MS-06 | CAP-044 | H17, AC-036 |
| IG-51 | MS-06 | CAP-053 | OBJ-030, H08, AC-046 |
| IG-52 | MS-06 | CAP-060 | OBJ-023, H01, AC-039 |
| IG-53 | MS-07 | CAP-043 | AC-029, AC-030 |
| IG-54 | MS-08 | CAP-060 | NFR-008 |

## Appendix F: change record from version 0.4

| Finding of the v0.4 review | Severity | Disposition in 0.5 | Sections and entries changed |
|---|---|---|---|
| MPR-01 No framework for MPD-11; ledger requirements unreachable at MS-02 | P1 | Applied as a proposal; MPD-11 undecided | §12.7 (new); MS-02; §13.2 condition 2; CS-03; MPD-11; AC-005, OBJ-011 note in §12.7 |
| MPR-02 No decision for live measurement runs | P1 | Applied; decision open | §12.8 (new); MPD-14 (new); MS-02, MS-03, MS-07; §15.3 |
| MPR-03 MS-02 to MS-04D edge missing | P2 | Applied | §12.3 table and diagram; MS-02 downstream; MS-04D dependencies |
| MPR-04 Price verification too late | P2 | Applied | §6.6 (due column); §6.7 (new); MS-02, MS-03 |
| MPR-05 D-06 missing from MS-01 | P2 | Applied; decision open | MS-01; D-06 row |
| MPR-06 No work-intake procedure | P2 | Applied | §16.2 (replaced); §12.6; Appendix E (new) |
| MPR-07 Ten September concerns unassigned | P2 | Dispositioned; all remain open. Not an adoption blocker: each now has a proposed milestone and enters work only through §16.2 | §6.1 table |
| MPR-08 Secrets handling has no requirement or owner | P2 | Deferred to MS-05A threat model and MS-06; live-run credentials covered now by MPD-14. Not an adoption blocker: no service mode exists. Decision: accept a proposed requirement through §16.2 | §7.4 item 6 |
| MPR-09 First customer evidence comes late; first stop point sees little of arm B | P2 | Unchanged and open. Decision: MPD-07 and MPD-12. Impact: late discovery that value is absent. Not an adoption blocker: it is a strategy choice the plan leaves to the human | none |
| MPR-10 "MS-01 (delivered)" overstates | P3 | Applied (wording) | §12.6 |
| MPR-11 No single claim-status ladder | P3 | Applied (glossary) | §0.1 |
| MPR-12 Cross-cutting requirements mapped to one capability | P3 | Noted; mappings unchanged until the capability register (MPD-04, MS-00). Not an adoption blocker: mapping is already declared judgement. Decision: none | Appendix A note |

Other changes in 0.5: header, predecessor and evidence note; §1.3 rule 7 (retained versions); §12.4 D-03 fallback now fixes an interval or significance rule (the optional item left open by the 0.4 Architect review); cached-token and cache-write limitation stated in MS-02 and MS-03 (from `FieldSourceMatrix.md` §3, found while preparing 0.5); registered-coverage count corrected from 27 to 22 (Appendix E, §16.2), which also corrects the v0.4 review.

Corrections after the first 0.5 Architect and Verifier reviews (reviewed file SHA-256 `dd99484a36b1c25371a55a8210b43326fc84057008db591582a2cc0244d33f70`): §12.7 now states the 16 retained members and baseline-source dependency, the `run_baseline()` reader question, the option B consequences, retry and failed-run rules, and separates enablement from claim; MS-02, MS-03, MS-04D, §6.7 and §12.8 aligned; §16.2 no longer extends approved units or pre-decides D-06; SEC-012 moved to pending intake; §15.3 rows completed. After the re-review of SHA-256 `85df6be25bff090d20a90cad60cfc4ab2581679172dd0ecc36e6a3e9ef5f6039`: MS-03 quality gate aligned with §13.2 condition 2; per-attempt recording listed in MS-02.

Unchanged: all 138 requirement rows, 80 capability rows, 54 findings and their severities, ADR statuses, D-01 to D-48 meanings, MPD-01 to MPD-13 identities, milestone names, registered work items and their order, C-05 state, `EXE-P1.1` state, source gaps.

### Version 0.6 amendment record

- **Version and date:** 0.6, 2026-12-12.
- **Source:** version 0.5, SHA-256 `500f619521fed2042fb40a36ddb14af1cf539383cf25b1b6658c0e83c5ebd765`, retained unchanged.
- **Scope:** one unnumbered candidate row added to the source register in §7.2 (OWASP Top 10 for Agentic Applications for 2026). Other changed places, all version bookkeeping: the two version banners, the Version, Predecessor and Date lines, the added "Approval status of this version" line, and this record.
- **Authorization evidence:** the Product Owner's E1-006B instruction in the Claude Code session of 2026-12-12 (pasted text, outside the repository). The approval record was not changed and records no approval of this version.
- **No identifier assigned:** no `ST-13` or other identifier; ST-01 to ST-12 unchanged. The register entry stays a candidate source reference.
- **Decisions unchanged:** MPD-04 and MPD-08 remain open. No register file is created. §7.3, §7.4, §15 and §16.3 are unchanged.
- **No mapping, no authorization:** no control mapping was performed; the entry adopts no OWASP control and implies no conformance. No milestone, Gate or execution authorization is created.
- **Reading note:** the ST-01 row of §7.3 ("Map all ten 2026 risks") refers to the OWASP Top 10 for LLM Applications only. The new Agentic entry has no §7.3 row and no mapping. Mapping it is MS-05A standards work, which is not started or authorized by this version.
- **Access dates:** the new entry carries its own access date (2026-12-12). The 2026-12-05 date of §7.1 continues to apply to the other rows, none of which was re-checked.
- **Evidence recorded for the entry:** the linked PDF (read as described in the entry) is identical at both download addresses, SHA-256 `a2db94cd00b08e0b3a5e5b619afe024bdbcd74503111085705e4f3dd886fcb5c`, 1,274,186 bytes.
- **Carried forward:** all other text is carried forward from version 0.5 as written, including its historical references to version 0.5.
- **Reviews:** AI Architect, Reviewer and Verifier reviews of this proposal were run before this file was written. They are evidence, not approval.

---

**VERSION 0.6 — PROPOSED — NOT FULLY APPROVED (NO APPROVAL IS RECORDED AGAINST THIS VERSION) — NOT AUTHORITATIVE — NOT EXECUTION-AUTHORIZED.**
