# EAIOC Requirement Traceability Matrix — S4-32

> **SUPERSEDED by `EAIOC-requirement-traceability-matrix-S4-33.md`** (an S4-33 independent review found 30 header-bleed false links, two omissions and two wrongly-uncited IDs in this version). Kept as history; do not cite its counts.

Generated from the live Engineering Spec requirement tables and the live catalogues at the S4-32 baseline. Direct = the requirement ID (or an ID range containing it) is stated in the entry text. Semantic status for the 17 previously uncited IDs is DERIVED from titles and the spec/architecture mapping and is independently checked in the S4-32 report; it is not an approval.

Universe: 118 IDs (OBJ 35, SEC 16, NFR 14, AC 53), all with a Spec definition row. Directly cited by at least one entry: 101. Uncited: 17.

| Req | Spec line | Definition (Spec) | Edge cases citing | Scenarios citing | Status | Evidence / disposition |
|---|---:|---|---|---|---|---|
| OBJ-001 | 200 | Reduce unnecessary input tokens | EC-005, EC-007, EC-009, EC-010, EC-025, EC-053 | — | DIRECT | stated in edge cases only |
| OBJ-002 | 201 | Reduce unnecessary output tokens | — | — | COMPLETE | UNCITED — COMPLETE (DERIVED, independently checked): EC-050; EC-051; SCN-CMP-068 (scenario-matrix §36.1 link). Output schema/length control, truncation and OUTPUT_TRUNCATED covered (EC-051 carries a missing-contract finding). |
| OBJ-003 | 202 | Bound conversation and context growth | EC-011, EC-012, EC-013, EC-054, EC-055 | — | DIRECT | stated in edge cases only |
| OBJ-004 | 203 | Reduce redundant context propagation across agentic steps | EC-024, EC-049, EC-074 | — | DIRECT | stated in edge cases only |
| OBJ-005 | 204 | Reduce unnecessary model calls | — | — | COMPLETE | UNCITED — COMPLETE (DERIVED, independently checked): SCN-CACHE-001 (cached result, zero model calls); SCN-NOPT-003; EC-044; SCN-CMP-039; SCN-CMP-053. |
| OBJ-006 | 205 | Reduce unnecessary tool calls and tool-output tokens | EC-035, EC-036 | — | DIRECT | stated in edge cases only |
| OBJ-007 | 206 | Reuse previously processed prompts, context, tool results, and semantically equivalent responses where safe | EC-017, EC-023, EC-073 | — | DIRECT | stated in edge cases only |
| OBJ-008 | 207 | Route requests to the least expensive model capable of satisfying the quality requirement | EC-037, EC-040, EC-041 | — | DIRECT | stated in edge cases only |
| OBJ-009 | 208 | Dynamically allocate token/reasoning budgets according to task complexity | EC-019 | — | DIRECT | stated in edge cases only |
| OBJ-010 | 209 | Stop agentic workflows as soon as the objective has been sufficiently satisfied | EC-045, EC-046, EC-047, EC-075 | — | DIRECT | stated in edge cases only |
| OBJ-011 | 210 | Produce an auditable token and cost ledger for every optimized request | EC-071 | — | DIRECT | stated in edge cases only |
| OBJ-012 | 211 | Provide organization-specific benchmark evidence before production rollout | — | — | PARTIAL | UNCITED — PARTIAL (DERIVED): EC-071; EC-072; SCN-QUAL-005. Benchmark drift/representativeness covered; org-specific pre-rollout evidence requirement not directly exercised. |
| OBJ-013 | 212 | Support multiple LLM providers and model families through a provider-neutral abstraction layer | — | — | COMPLETE | UNCITED — COMPLETE (DERIVED, independently checked): SCN-PROV-001; SCN-PROV-002; EC-201 (correctness not dependent on a provider session object). |
| OBJ-014 | 213 | Preserve security, privacy, authorization, and tenant boundaries while optimizing | EC-214, EC-215, EC-216, EC-217, EC-218, EC-219, EC-220, EC-221 (+1) | SCN-TEN-003, SCN-TSC-001, SCN-TSC-002, SCN-TSC-003, SCN-TSC-004, SCN-TSC-005, SCN-TSC-006, SCN-TSC-007 (+3) | DIRECT | stated in both catalogues |
| OBJ-015 | 2963 | Maintain versioned, mutable execution state across the full request lifecycle | EC-080, EC-081, EC-082, EC-083, EC-084, EC-085, EC-086, EC-087 (+9) | — | DIRECT | stated in edge cases only |
| OBJ-016 | 2964 | Support checkpointing and resumability for all multi-step workflows (≥ 3 steps) | EC-082, EC-087, EC-088, EC-089, EC-090, EC-110, EC-111, EC-112 (+7) | — | DIRECT | stated in edge cases only |
| OBJ-017 | 2965 | Detect and reconcile context, permission, policy, and model-availability mutations in-flight | EC-080, EC-083, EC-086, EC-088, EC-090, EC-091, EC-092, EC-093 (+27) | — | DIRECT | stated in edge cases only |
| OBJ-018 | 2966 | Distinguish Logical Task Context from Model-Admitted Context and maintain both separately | EC-082, EC-120, EC-121, EC-122, EC-123, EC-204 | — | DIRECT | stated in edge cases only |
| OBJ-019 | 2967 | Apply a tiered eviction protocol for context overflow with no silent truncation | EC-093, EC-094, EC-095, EC-096, EC-097, EC-115, EC-116, EC-117 (+3) | — | DIRECT | stated in edge cases only |
| OBJ-020 | 2968 | Handle all six interruption causes (cancellation, timeout, outage, policy change, budget exhaustion, security  | EC-085, EC-101, EC-112, EC-114, EC-115, EC-116, EC-131, EC-132 | — | DIRECT | stated in edge cases only |
| OBJ-021 | 2969 | Enforce stale result rejection at all cache types and at execution resume | EC-084, EC-089, EC-092, EC-097, EC-098, EC-099, EC-100, EC-108 (+6) | — | DIRECT | stated in edge cases only |
| OBJ-022 | 2970 | Validate scenario completeness (normal and abnormal) as a first-class production gate | EC-137 | — | DIRECT | stated in edge cases only |
| OBJ-023 | 222 | Support synchronous, asynchronous/precomputed, and hybrid Control Plane operating modes, and treat Control Pla | EC-141, EC-142, EC-146 | SCN-OPT-006 | DIRECT | stated in both catalogues |
| OBJ-024 | 223 | Distinguish advisory, enforcement, and execution/side-effect-owning decisions; never assume ownership of agent | EC-143, EC-144, EC-145 | SCN-OPT-008 | DIRECT | stated in both catalogues |
| OBJ-025 | 224 | Bound the Control Plane's own latency, cost, and resource consumption with backpressure, overload protection,  | EC-146, EC-147, EC-148, EC-149, EC-150, EC-151 | SCN-STATE-005 | DIRECT | stated in both catalogues |
| OBJ-026 | 225 | Compute optimization value as verified net benefit across tokens, inference cost, optimization overhead, retri | EC-151, EC-152, EC-153, EC-154, EC-155 | SCN-COST-005 | DIRECT | stated in both catalogues |
| OBJ-027 | 226 | Enforce tenant/org/user/application spend budgets and runaway-cost protection without budget logic bypassing s | EC-155, EC-156, EC-157, EC-158, EC-159, EC-161, EC-206 | — | DIRECT | stated in edge cases only |
| OBJ-028 | 227 | Treat verifier output as calibrated evidence with a confidence score and acceptance threshold, never unconditi | EC-161, EC-162, EC-163, EC-164, EC-165, EC-211 | SCN-QUAL-004 | DIRECT | stated in both catalogues |
| OBJ-029 | 228 | Classify, protect, and propagate deletion/retention decisions for sensitive data across every cache, memory, l | EC-165, EC-166, EC-167, EC-168, EC-169, EC-170, EC-171, EC-212 | — | DIRECT | stated in edge cases only |
| OBJ-030 | 229 | Declare an explicit integration feasibility tier for every coding-agent integration rather than assuming compl | EC-187, EC-188, EC-189, EC-190 | — | DIRECT | stated in edge cases only |
| OBJ-031 | 230 | Preserve Control Plane execution truth, authorization state, policy state, and context/workflow version as aut | EC-195, EC-196, EC-197, EC-209 | SCN-MEM-004 | DIRECT | stated in both catalogues |
| OBJ-032 | 231 | Account for concurrent mutation, staleness, and version conflict across multiple agents/sub-agents/workflows s | EC-158, EC-190, EC-191, EC-192, EC-193, EC-194, EC-195, EC-210 | SCN-CONC-004 | DIRECT | stated in both catalogues |
| OBJ-033 | 232 | Require explicit human approval for designated consequential/irreversible actions, selected by policy/risk rat | EC-176, EC-177, EC-180, EC-181, EC-182 | — | DIRECT | stated in edge cases only |
| OBJ-034 | 233 | Treat prompt injection and malicious/mutated retrieved/tool/context content as a security concern screened bef | EC-182, EC-183, EC-184, EC-185, EC-186, EC-207, EC-208 | SCN-SEC-007 | DIRECT | stated in both catalogues |
| OBJ-035 | 234 | Maintain anti-scope boundaries distinguishing what the Control Plane builds from what it integrates with | — | — | NOT_APPLICABLE | UNCITED — NOT_APPLICABLE (DERIVED): EC-201 (related). Anti-scope boundary is a design-review rule (arch §47.13); edge-cases traceability states H20/OBJ-035 has no dedicated edge case. |
| SEC-001 | 2060 | No optimization may bypass system/developer security instructions | EC-003, EC-013, EC-015, EC-021, EC-027, EC-057, EC-094, EC-097 (+5) | SCN-AGENT-003, SCN-BUD-002, SCN-CMP-009, SCN-CMP-012, SCN-CMP-091, SCN-CODE-009, SCN-CTX-003, SCN-POL-002 (+2) | DIRECT | stated in both catalogues |
| SEC-002 | 2061 | Authorization boundaries must be preserved through caching, retrieval, compression, routing, and tool executio | EC-003, EC-015, EC-031, EC-034, EC-078, EC-104, EC-106, EC-115 (+2) | SCN-ADM-002, SCN-AGENT-003, SCN-CMP-027, SCN-CMP-028, SCN-CMP-035, SCN-CMP-066, SCN-CMP-091, SCN-CODE-008 (+5) | DIRECT | stated in both catalogues |
| SEC-003 | 2062 | Cache keys must be tenant/user/workspace aware where required | EC-001, EC-028, EC-060, EC-104, EC-115, EC-213, EC-214, EC-215 (+7) | SCN-CACHE-003, SCN-CMP-032, SCN-CMP-045, SCN-CMP-052, SCN-CMP-091, SCN-POL-002, SCN-REQ-002, SCN-SEC-003 (+12) | DIRECT | stated in both catalogues |
| SEC-004 | 2063 | Sensitive information must not be placed in a cache unless permitted by the organization's security and retent | EC-028, EC-058, EC-059, EC-104, EC-115, EC-134, EC-213 | SCN-CMP-091, SCN-CTX-008, SCN-POL-002, SCN-SEC-003, SCN-SEC-004 | DIRECT | stated in both catalogues |
| SEC-005 | 2064 | Prompt compression must preserve security-relevant constraints | EC-015, EC-057, EC-104, EC-115, EC-213 | SCN-CMP-043, SCN-CMP-091, SCN-CTX-008, SCN-CTX-009, SCN-POL-002, SCN-SEC-005 | DIRECT | stated in both catalogues |
| SEC-006 | 2065 | Tool-result filtering must not remove fields required for authorization, validation, or audit | EC-032, EC-104, EC-115, EC-213 | SCN-CMP-065, SCN-CMP-091, SCN-POL-002, SCN-SEC-002, SCN-SEC-006 | DIRECT | stated in both catalogues |
| SEC-007 | 2066 | Semantic cache reuse must verify authorization and data freshness | EC-027, EC-030, EC-031, EC-034, EC-078, EC-104, EC-115, EC-213 | SCN-CMP-029, SCN-CMP-091, SCN-PERM-003, SCN-POL-002, SCN-SEC-007 | DIRECT | stated in both catalogues |
| SEC-008 | 2067 | All optimization transformations must be auditable | EC-104, EC-115, EC-144, EC-198, EC-213 | SCN-AUDIT-002, SCN-CMP-070, SCN-CMP-091, SCN-POL-002, SCN-SEC-008 | DIRECT | stated in both catalogues |
| SEC-009 | 2068 | The framework shall support configurable data-retention policies | EC-104, EC-115, EC-213 | SCN-CMP-026, SCN-CMP-071, SCN-CMP-091, SCN-POL-002, SCN-SEC-009 | DIRECT | stated in both catalogues |
| SEC-010 | 2069 | Provider-specific caching must not silently weaken organizational security requirements | EC-027, EC-029, EC-104, EC-115, EC-213 | SCN-CMP-091, SCN-POL-002 | DIRECT | stated in both catalogues |
| SEC-011 | 2075 | Spend limits, circuit breakers, and budget-aware routing/execution must never bypass or substitute for authori | EC-104, EC-148, EC-151, EC-155, EC-156, EC-157, EC-159, EC-160 (+2) | SCN-COST-006, SCN-COST-009, SCN-POL-002, SCN-STATE-005 | DIRECT | stated in both catalogues |
| SEC-012 | 2076 | Sensitive data (including PII/PHI/PCI/secrets where applicable) must be classified before admission to any opt | EC-104, EC-148, EC-165, EC-166, EC-170, EC-202, EC-212, EC-213 | SCN-POL-002, SCN-SEC-005 | DIRECT | stated in both catalogues |
| SEC-013 | 2077 | Deletion/erasure must propagate to every surface the Control Plane persisted data to — exact and semantic cach | EC-104, EC-148, EC-165, EC-167, EC-169, EC-171, EC-202, EC-213 | SCN-CMP-077, SCN-POL-002, SCN-SEC-006 | DIRECT | stated in both catalogues |
| SEC-014 | 2078 | Tool and MCP metadata (identity, capability declarations, schemas, versions) are part of the security/control  | EC-104, EC-148, EC-171, EC-172, EC-173, EC-174, EC-175, EC-176 (+4) | SCN-POL-002, SCN-TOOL-005 | DIRECT | stated in both catalogues |
| SEC-015 | 2079 | Consequential or irreversible actions designated by policy/risk classification must receive explicit human app | EC-104, EC-148, EC-176, EC-177, EC-178, EC-179, EC-180, EC-181 (+4) | SCN-PERM-005, SCN-POL-002 | DIRECT | stated in both catalogues |
| SEC-016 | 2080 | Retrieved content, tool output, and other externally-sourced context are untrusted by default and must pass pr | EC-104, EC-148, EC-182, EC-183, EC-184, EC-185, EC-186, EC-187 (+4) | SCN-CMP-083, SCN-POL-002, SCN-SEC-007, SCN-SEC-008 | DIRECT | stated in both catalogues |
| NFR-001 | 2176 | **Correctness** -- Optimization must preserve task correctness | EC-004, EC-008, EC-009, EC-010, EC-011, EC-013, EC-014, EC-016 (+24) | — | DIRECT | stated in edge cases only |
| NFR-002 | 2177 | **Security** -- Optimization must not weaken security controls | EC-036, EC-037, EC-057, EC-062 | — | DIRECT | stated in edge cases only |
| NFR-003 | 2178 | **Privacy** -- Optimization and caching must comply with configured data-retention and privacy requirements | EC-018, EC-032, EC-058, EC-059 | — | DIRECT | stated in edge cases only |
| NFR-004 | 2179 | **Multi-tenancy** -- Tenant data and cache entries must remain isolated | EC-001, EC-028, EC-031, EC-060, EC-150, EC-214, EC-215, EC-216 (+6) | SCN-TSC-001, SCN-TSC-002, SCN-TSC-003, SCN-TSC-004, SCN-TSC-005, SCN-TSC-006, SCN-TSC-007, SCN-TSC-008 (+2) | DIRECT | stated in both catalogues |
| NFR-005 | 2180 | **Provider Independence** -- The core framework should not be tied to a single provider | EC-002, EC-029, EC-043 | — | DIRECT | stated in edge cases only |
| NFR-006 | 2181 | **Observability** -- Every optimization decision must be measurable | EC-066, EC-070 | — | DIRECT | stated in edge cases only |
| NFR-007 | 2182 | **Reliability** -- Optimization failures must have safe fallbacks | EC-007, EC-011, EC-025, EC-033, EC-038, EC-064 | — | DIRECT | stated in edge cases only |
| NFR-008 | 2183 | **Scalability** -- The framework must support high-volume enterprise traffic | EC-077 | — | DIRECT | stated in edge cases only |
| NFR-009 | 2184 | **Low Overhead** -- Optimization must not consume more cost than it saves | EC-019, EC-041, EC-048, EC-053, EC-061, EC-065, EC-077 | — | DIRECT | stated in edge cases only |
| NFR-010 | 2185 | **Explainability** -- The system should explain why a context item was removed, compressed, cached, routed, or | EC-197, EC-198, EC-199, EC-222 | SCN-AUDIT-001, SCN-AUDIT-004, SCN-CMP-032, SCN-CMP-070, SCN-TSC-009 | DIRECT | stated in both catalogues |
| NFR-011 | 2186 | **Determinism** -- Policy-based optimization should be deterministic where feasible | EC-005, EC-006, EC-068 | SCN-CMP-028 | DIRECT | stated in both catalogues |
| NFR-012 | 2187 | **Configurability** -- Organizations must be able to tune policies per workflow | EC-039, EC-068 | — | DIRECT | stated in edge cases only |
| NFR-013 | 2188 | **Testability** -- Every optimization stage must be independently testable | — | — | NOT_APPLICABLE | UNCITED — NOT_APPLICABLE (DERIVED): (structural). Testability is a property of every stage; every catalogue entry carries Testing Requirements. No single scenario applies; not scored as covered. |
| NFR-014 | 2189 | **Control-Plane Self-Protection** (added 2026-09-15, H03, PS §52.3) -- The Control Plane must enforce its own  | EC-146, EC-147, EC-148, EC-149, EC-150, EC-151 | SCN-LAT-004, SCN-STATE-004, SCN-STATE-005 | DIRECT | stated in both catalogues |
| AC-001 | 2270 | The framework must provide measurable baseline and optimized token counts | — | — | PARTIAL | UNCITED — PARTIAL (DERIVED, independently checked): SCN-COST-001 (cost-level baseline vs optimized net savings); SCN-COST-003; EC-012. No entry states an explicit baseline/optimized token-count pair. |
| AC-002 | 2271 | The framework must report net cost rather than only token reduction | EC-061, EC-067, EC-153 | — | DIRECT | stated in edge cases only |
| AC-003 | 2272 | The framework must preserve configurable quality thresholds | EC-004, EC-020, EC-039, EC-042, EC-052, EC-056, EC-063, EC-069 | — | DIRECT | stated in edge cases only |
| AC-004 | 2273 | The framework must support provider/model-specific token accounting | — | — | PARTIAL | UNCITED — PARTIAL (DERIVED): EC-012; SCN-COST-003. Tokenizer discrepancy / provider count vs estimate covered; provider/model-specific accounting rules otherwise not exercised. |
| AC-005 | 2274 | The framework must distinguish cached, compressed, removed, generated, retrieved, and reused tokens | EC-062 | — | DIRECT | stated in edge cases only |
| AC-006 | 2275 | The framework must support safe exact caching | EC-027 | — | DIRECT | stated in edge cases only |
| AC-007 | 2276 | The framework must support optional semantic caching with freshness and authorization validation | EC-030 | — | DIRECT | stated in edge cases only |
| AC-008 | 2277 | The framework must support adaptive retrieval | EC-024 | — | DIRECT | stated in edge cases only |
| AC-009 | 2278 | The framework must support context pruning and compression | — | — | COMPLETE | UNCITED — COMPLETE (DERIVED, independently checked): EC-013; EC-015; EC-018; EC-052; SCN-CTX-002; SCN-CTX-009. |
| AC-010 | 2279 | The framework must support model routing and optional escalation | — | — | COMPLETE | UNCITED — COMPLETE (DERIVED): EC-037..EC-041; SCN-MODEL-003; SCN-BUD-004. Routing, escalation and no-eligible-model behaviour covered. |
| AC-011 | 2280 | The framework must support output constraints | EC-050, EC-051 | — | DIRECT | stated in edge cases only |
| AC-012 | 2281 | The framework must detect unnecessary agent continuation | EC-044, EC-045 | — | DIRECT | stated in edge cases only |
| AC-013 | 2282 | The framework must reduce unnecessary tool-output propagation | EC-032 | — | DIRECT | stated in edge cases only |
| AC-014 | 2283 | The framework must preserve tenant/security boundaries | EC-001, EC-058, EC-214, EC-215, EC-216, EC-217, EC-218, EC-219 (+3) | SCN-TSC-001, SCN-TSC-002, SCN-TSC-003, SCN-TSC-004, SCN-TSC-005, SCN-TSC-006, SCN-TSC-007, SCN-TSC-008 (+2) | DIRECT | stated in both catalogues |
| AC-015 | 2284 | Every optimization must be independently measurable | EC-066, EC-070 | — | DIRECT | stated in edge cases only |
| AC-016 | 2285 | Every optimization must have a fallback | EC-034 | — | DIRECT | stated in edge cases only |
| AC-017 | 2286 | The benchmark must demonstrate the actual cost/quality trade-off on the organization's own workload | EC-072 | — | DIRECT | stated in edge cases only |
| AC-018 | 2287 | No source-reported percentage may be treated as a production guarantee without local validation | EC-072 | — | DIRECT | stated in edge cases only |
| AC-019 | 2288 | The control plane must be able to skip an optimization when its expected benefit does not exceed its overhead | EC-006, EC-012, EC-019, EC-053, EC-065 | — | DIRECT | stated in edge cases only |
| AC-020 | 2289 | The framework must report optimization overhead separately from inference savings | EC-061, EC-065 | — | DIRECT | stated in edge cases only |
| AC-021 | 2290 | The framework must support utility-per-token context scoring | EC-026 | — | DIRECT | stated in edge cases only |
| AC-022 | 2291 | The framework must support freshness/version-aware context selection | — | — | COMPLETE | UNCITED — COMPLETE (DERIVED): EC-027; EC-030; EC-176; SCN-CMP-064. Freshness/version-aware selection covered by stale-cache and staleness entries. |
| AC-023 | 2292 | The framework must support dependency-aware cache invalidation | EC-022, EC-023, EC-073 | — | DIRECT | stated in edge cases only |
| AC-024 | 2293 | The framework must support reversible context transformations where practical | EC-013 | — | DIRECT | stated in edge cases only |
| AC-025 | 2294 | The framework must support progressive context compaction | — | — | COMPLETE | UNCITED — COMPLETE (DERIVED): EC-054; SCN-CMP-064; SCN-CTX-002. Progressive compaction covered. |
| AC-026 | 2295 | The framework must support dynamic tool discovery/loading where the integration surface permits | — | — | COMPLETE | UNCITED — COMPLETE (DERIVED): EC-036; SCN-TOOL-002; SCN-AGENT-004. Dynamic tool loading/discovery covered (SCN-TOOL-002 has a missing-contract finding: MCP discovery failure). |
| AC-027 | 2296 | The framework must estimate tool-call ROI before execution where practical | EC-035 | — | DIRECT | stated in edge cases only |
| AC-028 | 2297 | The framework must support sub-agent cost/value evaluation before delegation | EC-047, EC-048, EC-049 | — | DIRECT | stated in edge cases only |
| AC-029 | 2298 | The framework must support shadow optimization and controlled rollout | — | — | PARTIAL | UNCITED — PARTIAL (DERIVED, independently checked): SCN-CMP-051 covers shadow optimization only; no entry exercises controlled rollout (EL-002) beyond the scenario-matrix §36.4 table row. |
| AC-030 | 2299 | The framework must support optimization A/B testing | — | — | COMPLETE | UNCITED — COMPLETE (DERIVED): SCN-CMP-052; SCN-CMP-056; SCN-CMP-057. A/B testing covered. |
| AC-031 | 2300 | The framework must detect optimization regressions automatically | EC-071 | — | DIRECT | stated in edge cases only |
| AC-032 | 2301 | The framework must support provider/model-specific optimization profiles | EC-043 | — | DIRECT | stated in edge cases only |
| AC-033 | 2302 | The framework must optimize cost per successful outcome, not only cost per request | — | — | COMPLETE | UNCITED — COMPLETE (DERIVED, independently checked): SCN-QUAL-003 (cites OI-005; token reduction with lower task success is not a win). |
| AC-034 | 2303 | The framework must support quality-preserving compression contracts | EC-014, EC-016, EC-018, EC-020, EC-021 | — | DIRECT | stated in edge cases only |
| AC-035 | 2304 | The framework must support agent phase/session policies | — | — | PARTIAL | UNCITED — PARTIAL (DERIVED): SCN-CMP-069 (phase), EC-054 (session). Session-phase policy appears only in SCN-CMP-069, which has a missing-contract finding (no interface carries a phase). |
| AC-036 | 2305 | The framework must distinguish context optimization from inference-serving optimization | EC-076 | SCN-OPT-009, SCN-PROV-004 | DIRECT | stated in both catalogues |
| AC-037 | 2306 | The framework must expose optimization decisions and their rationale for audit/debugging | EC-066, EC-068 | — | DIRECT | stated in edge cases only |
| AC-038 | 2307 | The framework must support a safe fallback for every adaptive decision | EC-038, EC-064 | — | DIRECT | stated in edge cases only |
| AC-039 | 2313 | The framework must declare, per decision type, which operating mode (synchronous, asynchronous/precomputed, or | EC-141, EC-142, EC-146 | — | DIRECT | stated in edge cases only |
| AC-040 | 2314 | The framework must record, for every advisory, enforcement, or execution-ownership decision, which category ap | EC-143, EC-144, EC-145 | — | DIRECT | stated in edge cases only |
| AC-041 | 2315 | The framework must enforce its own latency and cost budgets and degrade to a deterministic safe fallback under | EC-147, EC-148, EC-149, EC-150, EC-151 | SCN-STATE-005 | DIRECT | stated in both catalogues |
| AC-042 | 2316 | The framework's net-optimization-value accounting must include optimization overhead, retrieval/routing/cache  | EC-152, EC-153, EC-154, EC-155 | — | DIRECT | stated in edge cases only |
| AC-043 | 2317 | The framework must support spend limits and circuit breakers at tenant, organization, user, and application sc | EC-156, EC-157, EC-158, EC-159, EC-160, EC-161, EC-206 | — | DIRECT | stated in edge cases only |
| AC-044 | 2318 | The framework must expose a calibrated confidence score for probabilistic verifiers and a configurable accepta | EC-162, EC-163, EC-164, EC-165, EC-211 | — | DIRECT | stated in edge cases only |
| AC-045 | 2319 | The framework must support sensitivity classification prior to optimization admission and must be able to repo | EC-166, EC-167, EC-168, EC-169, EC-170, EC-171, EC-212 | — | DIRECT | stated in edge cases only |
| AC-046 | 2320 | Every coding-agent integration must declare its integration feasibility tier | EC-188, EC-189, EC-190 | — | DIRECT | stated in edge cases only |
| AC-047 | 2321 | The framework must detect and surface, not silently resolve, a conflict between agent-owned working memory and | EC-196, EC-197 | — | DIRECT | stated in edge cases only |
| AC-048 | 2322 | The framework must authenticate tool/MCP identity and validate schema/capability metadata integrity and stalen | EC-172, EC-173, EC-174, EC-175, EC-176, EC-187 | — | DIRECT | stated in edge cases only |
| AC-049 | 2323 | The framework must detect concurrent mutation, stale decisions, and version conflicts across multiple agents/s | EC-158, EC-161, EC-180, EC-191, EC-192, EC-193, EC-194, EC-195 (+2) | — | DIRECT | stated in edge cases only |
| AC-050 | 2324 | The framework must support a policy-configurable human-approval gate for designated consequential/irreversible | EC-177, EC-178, EC-179, EC-180, EC-181, EC-182 | — | DIRECT | stated in edge cases only |
| AC-051 | 2325 | The framework must run prompt-injection/content-integrity screening on externally-sourced content before any o | EC-183, EC-184, EC-185, EC-186, EC-187 | — | DIRECT | stated in edge cases only |
| AC-052 | 2326 | The framework must retain a retrievable explanation for context admission/pruning, model/provider selection, c | EC-198, EC-199 | — | DIRECT | stated in edge cases only |
| AC-053 | 2327 | Checkpoint/resume state must remain interpretable for reconciliation across a change in selected model/provide | EC-199, EC-200, EC-201, EC-205 | SCN-REC-004 | DIRECT | stated in both catalogues |

Status counts (recomputed from rows): {'DIRECT': 101, 'COMPLETE': 10, 'PARTIAL': 5, 'NOT_APPLICABLE': 2}. Independent check of the 17 uncited IDs: 12 agreed, 5 adjusted (OBJ-005, OBJ-013, AC-001, AC-029, AC-033); the scenario-matrix §36 own traceability tables were not used as citations (they sit outside entries).

`DIRECT` means only that the ID is stated in catalogue text (existence, not semantic sufficiency); DIRECT rows were semantically checked only insofar as their entries were in the S4-32 second pass or the S4-31 reviews.
