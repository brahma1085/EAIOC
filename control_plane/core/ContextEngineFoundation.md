# `EXE-P1.1.A` — Context-Engine Typed Foundation: Contract & Design

Per `docs/execution-plan.md` §19.2.3 (unit `EXE-P1.1.A`; human decisions D1–D4, §19.2.2). The governing plan text is **v1.1.18**: v1.1.17 withdrew an unsupported tenant-isolation assertion and registered `SOURCE-GAP-EXECPLAN-45` (plan §38 and §19.2.9; this note's own discussion is its §8), and v1.1.18 explicitly authorized, for `EXE-P1.1.B`, the fixed redacted `ContextItem.toString()` of AP-5. This is a **design and contract-closure note only**. It creates no Java source and no test. It decides no open human question: where the sources leave a material ambiguity it records the ambiguity. It is not an approval, and it does not authorize `EXE-P1.1.B`, which requires a genuine human `Approve EXE-P1.1.A` **and** a recorded human decision on `SOURCE-GAP-EXECPLAN-45` (plan §19.2.4 item 3, §19.2.9).

Every schema block in §3 was extracted by line range from the live `docs/interfaces.md`, never retyped. Line numbers are those of the repository at commit `891db1e`.

---

## 1. Sources re-read for this unit

| Source | Section / lines | Used for |
|---|---|---|
| `docs/interfaces.md` (header v1.3.0) | §1.12 (L142–144); §2.2 (`ContextSource` L253–261, `SecurityClassification` L283–288); §4.2 (`ReversibilityRecord` L548–556, `ContentRange` L558–562); §5.1 (`ContextItem` L605–639); §5.5 (`CompressionInvariant` L766–771, referenced at L691 and L749); §22.3; §27.2; §36 (INTF-004 row, L3206); §37.2 | The five contracts and the tenant-field statement |
| `docs/conventions.md` | §2.1 (`core/schemas/`), §2.2 (dependency rules, L266), §3.6, §5.1–§5.5, §13.2, §13.3 | Package placement, type, range and null conventions, tenant and sensitive-content rules |
| `docs/execution-plan.md` v1.1.18 | §19.2 (all, including §19.2.9), §18.12.1.B/.I, §18.12.3, §18.13, §38 `SOURCE-GAP-EXECPLAN-44` and `-45` | Unit scope, stop rules, AHD-X-2 classification, tenant-conflict status |
| `docs/implementation-readiness-gate.md` | §26 (P1–P5 readiness boundary) | Non-claim of P1 readiness |
| `docs/interfaces.md`, `docs/conventions.md`, `docs/architecture.md`, `docs/observability.md` (range and redaction evidence) | `interfaces.md` §19.1 L2135, §21.4 L2366–2392, §23.2 L2484; `conventions.md` §5.2 L452, §5.5 L467, §7.4, §13.3 L966; `architecture.md` §14.4; `observability.md` L269 | AP-3 field classification (§10.3) and the AP-5 redaction format |
| `docs/optimization-catalog.md` | `TECH-004` Data Governance Constraints (L224) | Statement on cross-tenant deduplication |
| `control_plane/core/CoreFoundation.md` | D1–D7 | Type-mapping precedent (P0 `REM-P0.1.A-01`) |
| `control_plane/src/main/java/com/eaioc/controlplane/core/schemas/*.java` and `src/test/.../core/schemas/*Test.java` | `SecurityClassification`, `ControlPlaneRequest`, `AgentState`, `InstructionContext`, `QualityRequirements`; enum-fidelity and request tests | Existing realization and conventions |
| `docs/execution-plan-p1-steps.md` (non-operative; scoped by plan §19.2.1) | `AHD-X-2`, `P1-RB-OBS-11`, `-18`, `-26` definitions only | Names of the open questions. **No rule of that runbook is adopted by this note** |

---

## 2. Preconditions (plan §19.2.5) and the regression baseline

| Precondition | Evidence (inspected, not assumed) | Result |
|---|---|---|
| Plan contains §19.2 with D1–D4 | Plan v1.1.16 at execution (blob `3105760b…`, commit `891db1e`); D1–D4 rows present. It has since been corrected to v1.1.17 and v1.1.18 (see header) | Met |
| All six P0 Capability Gates approved | Root `CLAUDE.md` "Implementation status" records Gate P0.1–P0.6 human approvals (2026-09-23 to 2026-10-08); `docs/execution-plan-p0-steps.md` §20 lists each `Approve CAPABILITY-GATE P0.n` | Met |
| Reviewed runbook committed locally | `docs/execution-plan-p1-steps.md` blob `fb344b7e8b159e152ce44bed71b85defebe6eca2` at commit `4ae65fe` | Met |
| Working tree clean except `.vscode/settings.json` | `git status --short` listed only ` M .vscode/settings.json` before this note was written | Met |
| Local/remote divergence understood | `main` at `891db1e` was 4 commits ahead of `origin/main` `2825c70da1d5e2f94c5b9d0515ec2b8d98e15619`, 0 behind (`git ls-remote`); documentation commits only; nothing pushed | Met |
| Fresh `mvn clean test` green | Below | Met |

**Baseline run for this unit (historical evidence for `EXE-P1.1.A`; not re-run for the later documentation-only correction; `EXE-P1.1.B` must run its own fresh baseline):**

| Item | Value |
|---|---|
| Command | `mvn clean test` |
| Working directory | `D:\GenAI\Practice\Tok_Agent\control_plane` |
| Environment | Java 25.0.1 (LTS), Apache Maven 3.9.9, Windows 11 |
| Run | 2026-10-26, 01:46:13 to 01:47:05 (+05:30); Maven reported total time 46.221 s |
| Result | `BUILD SUCCESS`, exit code 0 |
| Counts | Tests run: **193**, Failures: **0**, Errors: **0**, Skipped: **0** (27 test classes) |
| Environment/dependency failures | None. The log contains JVM `WARNING:` lines from Maven's own jansi/guava native-access use, and `ERROR`-level log lines emitted by `PolicyBudgetEnforcer` negative-path tests; both are expected test output, not failures |

The count equals the earlier recorded figure because the P0 test suite is unchanged; it is recorded here as a measurement of this session.

---

## 3. Source contracts — verbatim from the live `interfaces.md`

### 3.1 `ContextItem` — §5.1 (INTF-004), L605–639

```
ContextItem {
  item_id:             string
  content:             string
  content_type:        enum { TEXT, CODE, MARKDOWN, JSON, DIFF, LOG, TEST_OUTPUT,
                              TOOL_RESULT, MEMORY, SEARCH_RESULT, PLAN }
  token_count:         integer

  // PROVENANCE
  source:              ContextSource
  source_version:      string | null
  commit:              string | null
  branch:              string | null
  timestamp:           ISO8601 string | null
  last_verified_at:    ISO8601 string | null

  // SCORING
  freshness_score:     float | null    // 0.0-1.0
  relevance_score:     float | null    // 0.0-1.0
  utility_score:       float | null    // Composite: relevance x density x authority / cost
  information_density: float | null
  source_authority:    float | null

  // OPTIMIZATION STATE
  is_retained:         boolean
  is_compressed:       boolean
  is_deduplicated:     boolean
  compression_ratio:   float | null
  recovery_reference:  string | null   // CL-004: pointer for restoration
  dependency_refs:     string[]        // CL-001: IDs of dependencies
  confidence:          float

  // SECURITY
  security_classification: SecurityClassification
  requires_authorization:  boolean
}
```

### 3.2 `ContextSource` — §2.2, L253–261

```
ContextSource {
  source_id: string
  type:      enum { DOCUMENT, CODE_FILE, DATABASE, WEB, TOOL_RESULT, MEMORY, SUB_AGENT }
  uri:       string | null
  version:   string | null
  commit:    string | null
  branch:    string | null
  timestamp: ISO8601 string | null
}
```

### 3.3 `SecurityClassification` — §2.2, L283–288 (already realized in `core/schemas`; not re-created)

```
SecurityClassification {
  level:          enum { PUBLIC, INTERNAL, CONFIDENTIAL, RESTRICTED }
  contains_pii:   boolean | null
  pii_categories: string[] | null
  data_residency: string[] | null
}
```

### 3.4 `ReversibilityRecord` and `ContentRange` — §4.2, L548–562

```
ReversibilityRecord {
  original_content_ref: string
  transformation_type:  string
  removed_ranges:       ContentRange[]
  reason:               string
  confidence:           float
  recovery_pointer:     string
  expires_at:           ISO8601 string | null
}

ContentRange {
  start_token:  integer
  end_token:    integer
  content_hash: string
}
```

### 3.5 `CompressionInvariant` — §5.5, L766–771

```
CompressionInvariant {
  invariant_type: enum { ENTITY, CITATION, CODE_SIGNATURE, SECURITY_CONSTRAINT,
                         API_CONTRACT, ERROR_LOCATION, TEST_EXPECTATION }
  pattern:        string | null
  description:    string
}
```

### 3.6 `interfaces.md` §1.12 — L142–144

```
### 1.12 Tenant Isolation

Every interface schema includes `tenant_id` and `organization_id`. No interface result may be shared across tenant boundaries.
```

---

## 4. Basis legend

Every row of §5 and every item of §10 carries one of these bases, so a source requirement is never confused with a convention or a human choice:

| Code | Meaning |
|---|---|
| **S** | Direct source requirement: stated by `interfaces.md` (field name, type, enum value, nullability, comment) |
| **C** | Established convention in a frozen document (`conventions.md`) |
| **P** | Type-mapping precedent in the existing, Gate-approved P0 realization (`core/schemas`, `CoreFoundation.md`) |
| **H** | Human-directed design choice (the owner's instruction of 2026-10-26). A choice, **not** a source fact, except where a source or convention is cited next to it. Formal approval of this unit is still pending |
| **OPEN** | Undefined or contradictory in the sources; a human decision is required and this note does not make it (§12) |

Required-test codes (B, §11): **RT** round trip; **NR** null rejected; **NA** null accepted; **RG** range check; **EF** enum fidelity; **DC** defensive copy and immutability; **NL** null `level` rejected; **NPD** no permissive default (structure check); **RD** redacted `toString`; **STRUCT** exact component list, no extra public member.

---

## 5. Field-by-field closure table

"Nullable in source" is exactly the presence of `| null` in the §3 block. A member without `| null` is non-nullable in the source (**S**). Directions **AP-n** and choices **DC-n** are defined in §10.

### 5.1 `ContextItem` (24 source fields) → record `ContextItem`

| # | Source field | Source type | Nullable in source | Basis | Proposed Java member | Required test |
|---|---|---|---|---|---|---|
| 1 | `item_id` | string | No | S; AP-1; DC-1 | `String itemId` | RT, NR |
| 2 | `content` | string | No | S; AP-1; AP-5 (never exposed by `toString`) | `String content` | RT, NR, RD |
| 3 | `content_type` | enum {TEXT, CODE, MARKDOWN, JSON, DIFF, LOG, TEST_OUTPUT, TOOL_RESULT, MEMORY, SEARCH_RESULT, PLAN} (11) | No | S; AP-1; DC-1; DC-4 | `ContentType contentType`, nested `enum ContentType` with exactly the 11 source constants in source order | RT, NR, EF |
| 4 | `token_count` | integer | No | S; C (§3.6, §5.2: integer, never float); DC-2 | `int tokenCount` | RT |
| 5 | `source` | `ContextSource` | No | S; AP-1 | `ContextSource source` | RT, NR |
| 6 | `source_version` | string | Yes | S; AP-1 | `String sourceVersion` | RT, NA |
| 7 | `commit` | string | Yes | S; AP-1 | `String commit` | RT, NA |
| 8 | `branch` | string | Yes | S; AP-1 | `String branch` | RT, NA |
| 9 | `timestamp` | ISO8601 string | Yes | S; C (§3.6); DC-3 | `Instant timestamp` | RT, NA |
| 10 | `last_verified_at` | ISO8601 string | Yes | S; C; DC-3 | `Instant lastVerifiedAt` | RT, NA |
| 11 | `freshness_score` | float | Yes | SOURCE-CONFIRMED RANGE (comment `0.0-1.0`, L621); C (§5.2); AP-3 | `Double freshnessScore`; when non-null must be within `[0.0, 1.0]` | RT, NA, RG |
| 12 | `relevance_score` | float | Yes | SOURCE-CONFIRMED RANGE (comment `0.0-1.0`, L622); C (§5.2); AP-3 | `Double relevanceScore`; when non-null must be within `[0.0, 1.0]` | RT, NA, RG |
| 13 | `utility_score` | float | Yes | SOURCE-DEFINED DIFFERENT SEMANTICS (L623 comment: "Composite: relevance x density x authority / cost"); no range enforced; **OPEN-2** (§10.3) | `Double utilityScore` | RT, NA |
| 14 | `information_density` | float | Yes | HUMAN DECISION REQUIRED (no source range; not a §5.2 category name); no range enforced; **OPEN-2** (§10.3) | `Double informationDensity` | RT, NA |
| 15 | `source_authority` | float | Yes | HUMAN DECISION REQUIRED (no source range; not a §5.2 category name); no range enforced; **OPEN-2** (§10.3) | `Double sourceAuthority` | RT, NA |
| 16 | `is_retained` | boolean | No | S; DC-1; DC-2 | `boolean isRetained` | RT |
| 17 | `is_compressed` | boolean | No | S; DC-1; DC-2 | `boolean isCompressed` | RT |
| 18 | `is_deduplicated` | boolean | No | S; DC-1; DC-2 | `boolean isDeduplicated` | RT |
| 19 | `compression_ratio` | float | Yes | HUMAN DECISION REQUIRED (§5.2 covers the "ratio" category, but the field's direction is undefined and a downstream document derives a before/after ratio; see §10.3); no range enforced by default; **OPEN-2** | `Double compressionRatio` | RT, NA |
| 20 | `recovery_reference` | string | Yes | S (comment: "CL-004: pointer for restoration"); AP-1 | `String recoveryReference` | RT, NA |
| 21 | `dependency_refs` | string[] | No | S (comment: "CL-001: IDs of dependencies"); AP-2; element nullability **OPEN-4** | `List<String> dependencyRefs` | RT, NR, DC |
| 22 | `confidence` | float | No | APPLICABLE CONVENTION (§5.2 "confidence" category; not documented otherwise in §5.1); AP-3 (AP-3c) | `double confidence`; must be within `[0.0, 1.0]` | RT, RG |
| 23 | `security_classification` | `SecurityClassification` | No | S; AP-4 | `SecurityClassification securityClassification` | RT, NR, NL, NPD |
| 24 | `requires_authorization` | boolean | No | S; AP-6 | `boolean requiresAuthorization` | RT, NPD |

### 5.2 `ContextSource` (7 source fields) → record `ContextSource`

| # | Source field | Source type | Nullable in source | Basis | Proposed Java member | Required test |
|---|---|---|---|---|---|---|
| 1 | `source_id` | string | No | S; AP-1 | `String sourceId` | RT, NR |
| 2 | `type` | enum {DOCUMENT, CODE_FILE, DATABASE, WEB, TOOL_RESULT, MEMORY, SUB_AGENT} (7) | No | S; AP-1; DC-4 | `Type type`, nested `enum Type` with the 7 source constants in source order | RT, NR, EF |
| 3 | `uri` | string | Yes | S | `String uri` | RT, NA |
| 4 | `version` | string | Yes | S | `String version` | RT, NA |
| 5 | `commit` | string | Yes | S | `String commit` | RT, NA |
| 6 | `branch` | string | Yes | S | `String branch` | RT, NA |
| 7 | `timestamp` | ISO8601 string | Yes | S; C; DC-3 | `Instant timestamp` | RT, NA |

### 5.3 `ReversibilityRecord` (7 source fields) → record `ReversibilityRecord`

| # | Source field | Source type | Nullable in source | Basis | Proposed Java member | Required test |
|---|---|---|---|---|---|---|
| 1 | `original_content_ref` | string | No | S; AP-1 | `String originalContentRef` | RT, NR |
| 2 | `transformation_type` | string | No | S (a free string in the source; no enum); AP-1 | `String transformationType` | RT, NR |
| 3 | `removed_ranges` | `ContentRange[]` | No | S; AP-2; element nullability **OPEN-4** | `List<ContentRange> removedRanges` | RT, NR, DC |
| 4 | `reason` | string | No | S; AP-1 | `String reason` | RT, NR |
| 5 | `confidence` | float | No | APPLICABLE CONVENTION (§5.2 "confidence" category; not documented otherwise in §4.2); AP-3 (AP-3c) | `double confidence`; must be within `[0.0, 1.0]` | RT, RG |
| 6 | `recovery_pointer` | string | No | S (§22.3: "URI or content hash identifying the original"); AP-1 | `String recoveryPointer` | RT, NR |
| 7 | `expires_at` | ISO8601 string | Yes | S; C; DC-3 | `Instant expiresAt` | RT, NA |

### 5.4 `ContentRange` (3 source fields) → record `ContentRange`

| # | Source field | Source type | Nullable in source | Basis | Proposed Java member | Required test |
|---|---|---|---|---|---|---|
| 1 | `start_token` | integer | No | S; C; DC-2 | `int startToken` | RT |
| 2 | `end_token` | integer | No | S; C; DC-2 | `int endToken` | RT |
| 3 | `content_hash` | string | No | S; AP-1 | `String contentHash` | RT, NR |

### 5.5 `CompressionInvariant` (3 source fields) → record `CompressionInvariant`

| # | Source field | Source type | Nullable in source | Basis | Proposed Java member | Required test |
|---|---|---|---|---|---|---|
| 1 | `invariant_type` | enum {ENTITY, CITATION, CODE_SIGNATURE, SECURITY_CONSTRAINT, API_CONTRACT, ERROR_LOCATION, TEST_EXPECTATION} (7) | No | S; AP-1; DC-4 | `InvariantType invariantType`, nested `enum InvariantType` with the 7 source constants in source order | RT, NR, EF |
| 2 | `pattern` | string | Yes | S | `String pattern` | RT, NA |
| 3 | `description` | string | No | S; AP-1 | `String description` | RT, NR |

### 5.6 `SecurityClassification` (4 source fields) — existing, not modified, not re-created

| # | Source field | Source type | Nullable in source | Existing realization (read from the file) | Note |
|---|---|---|---|---|---|
| 1 | `level` | enum {PUBLIC, INTERNAL, CONFIDENTIAL, RESTRICTED} | **No** | `Level level`; **no null check** | See §7 |
| 2 | `contains_pii` | boolean | Yes | `Boolean containsPii` | Nullable, matches source |
| 3 | `pii_categories` | string[] | Yes | `List<String> piiCategories`; copied if non-null | Matches source |
| 4 | `data_residency` | string[] | Yes | `List<String> dataResidency`; copied if non-null | Matches source |

---

## 6. Closure result

- **Members:** 44 new source members (24 + 7 + 7 + 3 + 3) in five new types, plus 4 members of the existing `SecurityClassification`.
- **Every member type is source-defined.** `ContextItem` depends on `ContextSource` and `SecurityClassification`; `ReversibilityRecord` on `ContentRange`; the remaining members are strings, integers, floats, booleans, ISO8601 strings and inline enums. **No member of the five contracts is undefined, and no member's definition is contradicted by another source**, so no deferral of a member is needed. The only inter-source tension concerns the *absence* of tenant members (OPEN-1 / `SOURCE-GAP-EXECPLAN-45`, §8).
- **Enum values:** 11 + 7 + 7 reproduced exactly (the existing 4-value `SecurityClassification.Level` is referenced, not changed).
- **Not realized, deliberately:** no technique request or result type (`PruningRequest`, `DeduplicationResult`, `CompressionRequest`, …), no `Entity`, `SecurityContext`, `AuthorizationContext`, `RetrievalContext`; none is authorized by plan §19.2.7.
- **Open items that remain open** (§12): **OPEN-1 / `SOURCE-GAP-EXECPLAN-45`** (tenant association; **blocks `EXE-P1.1.B`**, does not block this note), **OPEN-2** (ranges of the remaining score-like members), **OPEN-3** (null-`level` permissiveness of the existing P0 class), **OPEN-4** (element nullability of the two list members), and `SOURCE-GAP-EXECPLAN-44` (AHD-X-2).

---

## 7. `SecurityClassification` — inspection of the actual implementation

**Source:** `interfaces.md` §2.2 L283–288 declares `level` with no `| null` — non-nullable (**S**).

**Actual implementation (`core/schemas/SecurityClassification.java`, read in full):** a `record SecurityClassification(Level level, Boolean containsPii, List<String> piiCategories, List<String> dataResidency)`. Its compact constructor only copies the two nullable lists. **It performs no null check on `level`**, so `new SecurityClassification(null, …)` constructs successfully. The seven `new SecurityClassification(` call sites in the tree (all in test code, in six files: `ControlPlaneRequestTest` ×2, `SanitizerTest`, `SanitizerIntegrationTest`, `BaselineTestFixtures`, `PromptAssemblerTest`, `PromptAssemblerIntegrationTest`) pass a non-null `level`; no main-code site constructs it, and no test asserting behavior for a null `level` was found. The convention that "an unclassified item is treated as sensitive by default" (`conventions.md` §2.2, citing SEC-012) is consistent with refusing a classification with an absent level; it is cited as corroboration only, not as a mapping.

**Related existing behavior:** `ControlPlaneRequest` rejects a null `securityClassification` object but does not check its `level`; `AgentState`/`InstructionContext` likewise do not null-check their enum members (**P**).

**Can `ContextItem` enforce its own contract without modifying the P0 class? Yes (AP-4).**
- `ContextItem`'s compact constructor rejects (a) a null `securityClassification` and (b) a `securityClassification` whose `level()` is null, using only the public accessor of the existing type. The live contract confirms both are required (no `| null` on `ContextItem.security_classification` at §5.1 L637, nor on `SecurityClassification.level` at §2.2 L284). No existing P0 class is modified (plan §19.2.4 item 9).
- Checking only (a) would accept an item whose sensitivity level is absent, with no `UNKNOWN` value in the enum to represent it. That is a permissive representation of security classification and is not adopted.
- Modifying `SecurityClassification` is outside this unit's authority.
- This check validates **presence of required data**. It does not interpret the level, map it to authorization or retention, or take any decision from its value (§9).

**Kept as an unresolved issue (OPEN-3):** a `SecurityClassification` with a null `level` can still be constructed elsewhere in P0, including inside a `ControlPlaneRequest`. This note does not change that and does not claim to fix it. Whether a P1 unit may alter a Gate-approved P0 class is an open human question (plan §19.2.2).

`EXE-P1.1.A` is not blocked on this point. (`EXE-P1.1.B` has a separate block, `SOURCE-GAP-EXECPLAN-45`, §8.)

---

## 8. Tenant and isolation — formal status

**Formal status:** registered as **`SOURCE-GAP-EXECPLAN-45`** in `execution-plan.md` v1.1.17 §38 and described in §19.2.9. It **blocks `EXE-P1.1.B`** until an explicit human decision establishes the required contract or an exception. It does **not** block `EXE-P1.1.A`, which only records it. This note proposes no tenant field, no workaround and no allocation of responsibility.

**Exact source wording (`interfaces.md` §1.12):** "Every interface schema includes `tenant_id` and `organization_id`. No interface result may be shared across tenant boundaries."

**Facts established from the live sources:**

1. `ContextItem` (§5.1) has **no** `tenant_id` and **no** `organization_id` (S).
2. `ContextItem` is registered as **INTF-004** in the §36 Interface Inventory ("ContextItem | §5.1 | 1 schema"), and §37.2 says it "flows through INTF-005–011". It is, literally, a named interface schema, so a literal reading of §1.12 expects the two fields.
3. The same omission is common. A regex-based scan of the top-level schema blocks in `interfaces.md` (roughly 227 matched; counts approximate) found `tenant_id` in 32 and `organization_id` in 7. Of the 39 `*Result` types, none carries `tenant_id`; of the 22 `*Request` types, 15 do. The context-engine operation types (`PruningRequest`, `PruningResult`, `DeduplicationRequest`, `DeduplicationResult`, `CompressionRequest`, `CompressionResult`) carry none, while `ContextRetrievalRequest`, `CacheEntry`, `MemoryEntry` and `CostLedgerEntry` do. The source schemas of `BudgetConstraints`, `OptimizationPlan` and `SecurityClassification` also carry none, and so do their existing P0 realizations.
4. `conventions.md` §5.1 ("Universal Required Fields") requires `tenant_id` on every **request schema** and the echo fields on every **response schema**. `ContextItem` is neither. `conventions.md` §13.2 and `interfaces.md` §27.2 list the unconditionally prohibited cross-tenant operations (cache entries, memory entries, cost, events, policy objects) and do not name context items.
5. `optimization-catalog.md` `TECH-004` (L224) states that "deduplication across tenant boundaries is unconditionally prohibited (CONV §13.2) — a 'duplicate' is only ever computed within one `tenant_id`". That establishes the prohibition for deduplication, but the §13.2 list it cites does not itself name deduplication, and no source says how a list of `ContextItem`s is tied to a tenant when the item has no tenant field.
6. Root `CLAUDE.md` rule 4 says every cache key, memory entry, cost record and event must be scoped by `tenant_id`; it does not name context items.
7. **Withdrawn wording.** Plan v1.1.16 §19.2.3 (the `EXE-P1.1.A` row) said "isolation is a caller and API-boundary concern for later units", and the non-operative runbook (`TC-2`, `S-3`, `P1-RB-OBS-11`) says similar. **No authoritative contract source establishes that assignment.** Plan v1.1.17 withdraws the plan's statement and does not replace it; this note does not adopt it either.
8. `interfaces.md` §22.3 says "all reversibility records share a namespace keyed by `request_id`", yet `ReversibilityRecord` (§4.2) carries neither a `request_id` nor a `tenant_id`; the namespace is not expressible from the type alone. A further instance of the same pattern, not a decision.

**Determination.** `interfaces.md` is inconsistent with itself: read literally, §1.12 covers INTF-004 and is not met by §5.1, and the same reading is not met by most schemas in the document. No documented precedence rule resolves a conflict between two parts of the same document (`conventions.md`'s header gives only the inter-document order, and root `CLAUDE.md` states that a same-tier conflict with no documented resolution is a frozen-source inconsistency needing a human decision). The sources also define no isolation contract for a list of `ContextItem`s.

**Consequence for this unit.** A and B carry exactly the §5.1 members. They add no `tenant_id` or `organization_id`, do not change the `ContextItem` contract, and do not declare §1.12 inapplicable or aspirational. The types add no behavior beyond constructor validation (AP-1 to AP-4) and the fixed redacted `toString()` (AP-5), none of which concerns tenancy, so they claim no isolation property.

**Distinct from `AHD-X-2` / `SOURCE-GAP-EXECPLAN-44`:** that gap concerns which items count as "security-classified" for root rule 6; this one concerns how items are associated with a tenant. They share no resolution and neither is closed or narrowed by the other.

---

## 9. `AHD-X-2` — scope preserved exactly (plan §19.2.6, `SOURCE-GAP-EXECPLAN-44`)

| Level | Within A and B? | What it means here |
|---|---|---|
| (i) **Carrying** the source-defined `security_classification` and `requires_authorization` fields verbatim | **Yes — the only thing in scope** | The records expose the two members exactly as supplied; nothing derives, defaults or reinterprets them |
| (ii) **Deciding** how root rule 6's "security-classified content" maps onto those fields | **No — open** | `SOURCE-GAP-EXECPLAN-44` stays open and blocks every later unit whose behavior depends on the mapping |
| (iii) **Implementing** authorization or security-enforcement behavior | **No** | No pruning, compression, deduplication, retention, eviction, authorization policy or any other semantic use |

The D3 non-blocking classification applies only while the units merely carry the fields. For B: **no method, constant or helper may interpret either field** (no `isProtected()`, no "classified" predicate, no threshold comparison on `level`), and **no authorization is inferred from field presence or from a boolean alone**. The presence check of AP-4 reads `level()` only to test for null; it is not an interpretation. A step that would require any interpretation ends the unit `BLOCKED` (plan §19.2.6). The redacted `toString` (AP-5) prints neither security field. Downstream units must not assume the mapping is resolved or treat the existence of these carried fields as evidence of resolution.

`CompressionInvariant.invariant_type` includes a `SECURITY_CONSTRAINT` value (`interfaces.md` §5.5). It is recorded as relevant context for the open mapping; it is reproduced like the other values and implies no mapping and no behavior.

---

## 10. Design directions (AP-1 to AP-8) and design choices (DC-1 to DC-4)

**Authority.** AP-1 to AP-8 are **human-directed design choices (basis H)** supplied by the owner's instruction of 2026-10-26; they are choices, not source facts, except where a source or convention is cited. Formal approval of this unit is still pending. DC-1 to DC-4 are the four previously unnumbered realization choices; their basis is stated in each row.

### 10.1 AP-1 to AP-8

| ID | Direction | Source / convention basis | Practical effect on B | Compatibility and risk |
|---|---|---|---|---|
| **AP-1** | **Nullability.** Source-defined nullability is preserved: every member whose source type has no `\| null` rejects `null` (`IllegalArgumentException` naming the field); every `\| null` member accepts `null` unchanged. No blank-string, format or other validation is added by this direction | **S** (declared nullability, mandatory); **C** §5.4 ("Never omit a non-optional field"); **P** `ControlPlaneRequest`'s `requirePresent` (mechanism and exception type); **H** (enforcing it in the constructor) | A presence check for each non-nullable reference member; tests NR / NA per field | Stricter than several P0 sub-types, which do not null-check. An empty or blank string is accepted for required strings (for example `item_id`), so identity is only "non-null". Tightening later breaks callers; loosening later does not |
| **AP-2** | **Collections.** `dependency_refs` and `removed_ranges` are required non-null references (`null` rejected). B stores an **immutable defensive copy** and exposes it as unmodifiable. **Element nullability follows the source contract, which is silent (OPEN-4): no element rule is added.** B therefore must **not** use `List.copyOf` (which rejects `null` elements) and instead copies with a mechanism that adds no element rule, for example `Collections.unmodifiableList(new ArrayList<>(source))`. No test pins null-element behavior; the Javadoc states that element nullability is unspecified by the source | **S** (non-nullable); **P/C** `CoreFoundation.md` D3 (null becomes empty) is **not** followed; **H** | Tests RT, NR, DC (mutating the caller's list after construction does not alter the instance; the exposed list rejects mutation) | A null element can be carried through (for example a null `ContentRange` in `removed_ranges`); downstream consumers must not assume otherwise until OPEN-4 is decided. Differs from the D3 precedent used elsewhere in P0 |
| **AP-3** | **Validation.** Apply the `conventions.md` §5.2 `[0.0, 1.0]` requirement only where its category actually covers a field and no source documents a different range or meaning; the full field-by-field classification is §10.3. **Enforced (inclusive; `NaN`, ±infinity and any out-of-range value rejected with `IllegalArgumentException` naming the field):** AP-3a `freshness_score` and AP-3b `relevance_score` when non-null (SOURCE-CONFIRMED RANGE); AP-3c `confidence` on `ContextItem` and on `ReversibilityRecord` (APPLICABLE CONVENTION). **Not enforced by default:** `utility_score` (SOURCE-DEFINED DIFFERENT SEMANTICS); `compression_ratio`, `information_density`, `source_authority` (HUMAN DECISION REQUIRED). **No** non-negative token or range-order constraint, no blank-string or format constraint | **S** (comments on `freshness_score`, `relevance_score`); **C** `conventions.md` §5.2 L452 ("All `score`, `ratio`, `confidence`, `similarity` fields: float in [0.0, 1.0] unless documented otherwise"); **H**. Plan §19.2.3 allows a rule beyond nullability only if cited in A and approved with A | Range tests (RG) for the four enforced members: `0.0` and `1.0` accepted; a value just below `0.0` (for example `-Double.MIN_VALUE`), `Math.nextUp(1.0)`, `NaN` and ±`Infinity` rejected; `null` accepted for the two nullable ones | Stricter than the P0 `QualityRequirements.minQualityScore` precedent (comment only). AP-3c applies the convention by the field-name category because no source defines what the item or record confidence measures; the human may strike it. Tightening later can break callers; loosening cannot |
| **AP-4** | **SecurityClassification.** `ContextItem` rejects a null `securityClassification` and a null `securityClassification.level()`. The existing P0 `SecurityClassification` is not modified and its null-`level` behavior stays documented as unresolved (OPEN-3). The check validates presence of required data only; it interprets nothing and implements no authorization | **S** (both required: no `\| null` at §5.1 L637 `security_classification` and §2.2 L284 `level`); **P** `IllegalArgumentException`; **H**. Details in §7 | Two presence checks in the constructor; tests NR, NL | `ContextItem` is stricter than `ControlPlaneRequest`, which accepts a null-level classification. An item built from such a classification is rejected (fail-closed, not a mapping) |
| **AP-5** | **toString and sensitive content.** B overrides `ContextItem.toString()` so it returns exactly the fixed, instance-independent string `ContextItem [REDACTED-CUSTOM]`: the `conventions.md` §5.5 token `[REDACTED-{CATEGORY}]` with `CATEGORY` = `CUSTOM`. It prints **no** member value (not `content`, `itemId`, `tokenCount`, the source, the optional strings, the lists, nor either security field) and **nothing derived from any member** (no length, count, hash or prefix); the output is identical for every instance. B adds no logging | **H** (the human direction); format **C** `conventions.md` §5.5 (L467) and §13.3 (L966), and `interfaces.md` §21.4 L2388 (`RedactedContent.content`: "PII replaced with [REDACTED-{CATEGORY}]"). **Category choice (flagged):** the format's `CATEGORY` values are the `PIICategory` enum of §21.4 (`NAME`, `EMAIL`, `PHONE`, `ADDRESS`, `SSN`, `CREDIT_CARD`, `HEALTH_INFO`, `FINANCIAL_INFO`, `CREDENTIALS`, `CUSTOM`); none denotes raw context content, `CUSTOM` is the only generic value and is selected here, and no new category is invented. Alternative: the plain `[REDACTED]` used for sensitive log fields in `interfaces.md` §19.1 L2135. Neither §5.5 nor §13.3 tags `ContextItem.content` specifically. Explicitly authorized for `EXE-P1.1.B` in plan v1.1.18 (B row) | Test RD: (i) `toString()` equals `ContextItem [REDACTED-CUSTOM]` exactly for a fully populated instance; (ii) it equals the same string for a differently populated instance, including different security fields; (iii) it contains none of the sentinel values planted in `content`, `itemId`, `tokenCount`, every optional string and the list elements. The expected string, the RD assertions, plan v1.1.18 and the acceptance criteria use this one string | A human-directed behavior beyond the source schema, authorized by plan v1.1.18, that changes no schema field. It names a PII category for content that is not PII-classified. Debug output no longer identifies the item. The other four new types keep the default `toString()` (observation O-2). Authorizes no broader logging or behavior |
| **AP-6** | **`requires_authorization`.** Preserve an explicitly supplied, non-defaulted required value. B adds no secondary constructor, static factory, builder or default, and no serialization annotation. The Java component is a primitive `boolean` (unchanged from the earlier draft; the instruction does not alter it). **Any future deserializer must reject an absent `requires_authorization` rather than interpreting it as `false`.** No deserializer is implemented in A or B | **P** (primitive booleans); plan §19.2.4/§19.2.6 (no permissive default); **H** | Reflection tests NPD / STRUCT: exactly one (canonical) constructor, no static factory returning `ContextItem`, no nested builder | Within in-scope code the value cannot silently default to `false`. A primitive makes absence unrepresentable inside Java, so the absent-value guard belongs to whichever unit adds a (de)serializer. Changing the component to `Boolean` later is an API-breaking change, so a stricter choice should be made before B if wanted |
| **AP-7** | **File and package scope.** New files only, under `core/schemas` and the matching test package. B modifies no existing P0 class and not `package-info.java` | **C** `conventions.md` §2.1, §2.2; plan §19.2.3, §19.2.4 item 9; **H** | Five new main files, eight new test files (§11); diff-scope proof (§11) | The `package-info.java` "Contents" Javadoc becomes stale, and the existing `CoreSchemaEnumFidelityTest` is not extended |
| **AP-8** | **Test scope.** Types-only tests (§11). No cache, concurrency, performance or optimization-quality test unless a source contract establishes relevant behavior | Plan §19.2.3; **H** | No such tests | Thread-safety rests on records plus immutable copies, not on tests |

### 10.2 DC-1 to DC-4 — previously unnumbered realization choices

| ID | Choice | Source contract | Convention / precedent | Human-directed choice (H) | Compatibility implications | Deferred behavior that must not be silently assumed |
|---|---|---|---|---|---|---|
| **DC-1** | **Representation** | `interfaces.md` §5.1, §2.2, §4.2, §5.5: `snake_case` field names; enums declared inline (S) | **C** §3.6 (`lower_snake_case`); **P** records in `core.schemas` (`ControlPlaneRequest`, `SecurityClassification`, `InstructionContext`, `AgentState`) with nested enums | `public record` in `com.eaioc.controlplane.core.schemas`; `snake_case` becomes `camelCase`; booleans `is_retained`/`is_compressed`/`is_deduplicated` become components `isRetained`/`isCompressed`/`isDeduplicated` (accessors `isRetained()` etc.); nested enums `ContextItem.ContentType`, `ContextSource.Type`, `CompressionInvariant.InvariantType` | Record component and enum names are public API; renaming later breaks consumers. Java names are not wire names | No serialization annotations or infrastructure; the mapping to the source's `snake_case` wire names must be explicit at any future serialization boundary and must not rely on Java member names |
| **DC-2** | **Numeric mappings** | `integer` and `float` types as declared; `\| null` marks nullable floats (S) | **C** §3.6, §5.2 (integer, never float); **P** `InstructionContext.tokenEstimate` is `int`, `QualityRequirements.minQualityScore` is `double`, `BudgetConstraints.maxCostUsd` is `Double` | non-null `integer` → `int`; non-null `float` → `double`; nullable `float` → `Double`; `boolean` → `boolean`. A Java `float` is not used | `int` caps at about 2.1 billion (the ledger counters use `long`); widening later is API-breaking; `double` is not a bit-exact image of a wire decimal | No overflow, rounding or non-negative handling is invented (only AP-3's ranges); a future serializer must reject out-of-range integers explicitly |
| **DC-3** | **Timestamp mapping** | `ISO8601 string` (nullable for `timestamp`, `last_verified_at`, `ContextSource.timestamp`, `expires_at`) (S) | **C** §3.6 ("ISO 8601 UTC strings"); **P** `ControlPlaneRequest.timestamp`, `AgentState.checkpointedAt` are `java.time.Instant` | `ISO8601 string` → `java.time.Instant`, nullable where the source is | `Instant` is a UTC instant; the original textual form and any non-UTC offset are not retained | **Any future serialization boundary must preserve the source's ISO-8601 (UTC) wire semantics**: emit ISO-8601 text, parse only valid ISO-8601, and reject malformed input explicitly, with no lenient fallback and no defaulted value. No serialization infrastructure is built in A or B |
| **DC-4** | **Enum fidelity** | Exact constants and source order: `ContentType` (11), `ContextSource.Type` (7), `InvariantType` (7); `SecurityClassification.Level` (4, existing) (S) | **C** §5.3 asks for an `OTHER`/catch-all unless an enum is closed by design; the `conventions.md` header orders Interfaces above conventions, so **S** wins. **P** no existing P0 enum adds one (`CoreSchemaEnumFidelityTest`) | Exactly the source constants in source order; **no invented `OTHER`/`UNKNOWN`**; each enum may be documented as closed by design in its Javadoc | A new source value later is a MINOR change but can break exhaustive switches; a value from a newer producer cannot be represented | **No fallback for unknown values.** Any future parser must treat an unknown value as an explicit error and must never map it to a permissive default or to an existing constant |

### 10.3 AP-3 field-by-field classification (every float member examined)

Classifications: **SOURCE-CONFIRMED RANGE** (the live interface states the range); **APPLICABLE CONVENTION** (`conventions.md` §5.2 covers the field's category and no source documents otherwise); **SOURCE-DEFINED DIFFERENT SEMANTICS** (a source defines the field so that `[0.0, 1.0]` does not apply); **HUMAN DECISION REQUIRED** (neither a convention nor a source settles it). The §5.2 rule (L452) reads: "All `score`, `ratio`, `confidence`, `similarity` fields: `float` in `[0.0, 1.0]` unless documented otherwise".

| Field | Source line | Classification | Basis and reasoning | B behavior | Blocks B? |
|---|---|---|---|---|---|
| `ContextItem.freshness_score` | `interfaces.md` §5.1 L621 | **SOURCE-CONFIRMED RANGE** | Comment `// 0.0-1.0`; also a "score" under §5.2 | Enforce `[0.0, 1.0]` when non-null (AP-3a) | No |
| `ContextItem.relevance_score` | §5.1 L622 | **SOURCE-CONFIRMED RANGE** | Comment `// 0.0-1.0`; also a "score" under §5.2 | Enforce `[0.0, 1.0]` when non-null (AP-3b) | No |
| `ContextItem.confidence` | §5.1 L634 | **APPLICABLE CONVENTION** | §5.2 names the "confidence" category; §5.1 gives no comment, range or alternative meaning. No source defines what is being measured, so the convention is applied by the category name (the human may strike AP-3c) | Enforce `[0.0, 1.0]` (AP-3c) | No |
| `ReversibilityRecord.confidence` | §4.2 L553 | **APPLICABLE CONVENTION** | Same reasoning; the CL-004 record list names "Confidence" without a range (`conventions.md` L700; Problem Statement CL-004) | Enforce `[0.0, 1.0]` (AP-3c) | No |
| `ContextItem.utility_score` | §5.1 L623 | **SOURCE-DEFINED DIFFERENT SEMANTICS** | The interface comment defines it as "Composite: relevance x density x authority / cost"; `conventions.md` §7.4 makes the formula "configurable and benchmark-driven" with "Context ROI = Context Utility / Context Cost (tokens)"; `architecture.md` §14.4 repeats the configurable formula. A quotient by cost is not bounded by 1, so §5.2's "unless documented otherwise" applies | No range check (nullability only) | No |
| `ContextItem.compression_ratio` | §5.1 L631 | **HUMAN DECISION REQUIRED** | §5.2 covers the "ratio" category and the interface supplies no different range, so the convention would apply by its terms. But no authoritative source defines this ratio's **direction** (output/input, input/output or a reduction fraction), and a downstream document derives the dashboard metric "Compression ratio" from `tokens_before`/`tokens_after` (`observability.md` L269), a quotient that exceeds 1 for any reduction; `interfaces.md` §23.2 L2484 carries a `ratio` beside `tokens_before`/`tokens_after` without defining it. Neither is an authoritative definition of this field, but together they leave its meaning genuinely unresolved: enforcing `[0.0, 1.0]` could reject legitimate values, and not enforcing leaves a convention-covered field unchecked. The value semantic is therefore **not** treated as settled | **Default: no range check** (rejects nothing). Options for the human: (a) enforce `[0.0, 1.0]` per §5.2, or (b) keep unenforced until the direction is defined | **No.** B has a defined, conservative default. If (a) is wanted in B it must be decided before B; adding a check after B is a tightening |
| `ContextItem.information_density` | §5.1 L624 | **HUMAN DECISION REQUIRED** | Not one of the §5.2 category names; no source range. `architecture.md` §14.4 lists it only as a utility signal | No range check | No |
| `ContextItem.source_authority` | §5.1 L625 | **HUMAN DECISION REQUIRED** | Not one of the §5.2 category names; no source range. Listed only as a utility signal | No range check | No |

No other numeric member receives a range check: `token_count`, `start_token` and `end_token` follow the `integer` rule of §5.2 and no sign or order rule is stated by any source.

---

## 11. What `EXE-P1.1.B` will deliver and prove (planned; not performed by A; B is currently BLOCKED)

**B is blocked** until an explicit human decision on `SOURCE-GAP-EXECPLAN-45` is recorded (plan §19.2.9), in addition to `Approve EXE-P1.1.A`. This section is a plan, not an authorization.

**New main files (5):** `ContextItem.java`, `ContextSource.java`, `ReversibilityRecord.java`, `ContentRange.java`, `CompressionInvariant.java` — all under `…/core/schemas/`.

**New test files (8), all under `src/test/java/com/eaioc/controlplane/core/schemas/`:** `ContextItemTest`, `ContextSourceTest`, `ReversibilityRecordTest`, `ContentRangeTest`, `CompressionInvariantTest`, `ContextEngineEnumFidelityTest` (new; the existing `CoreSchemaEnumFidelityTest` is not touched), `ContextItemSecurityFieldsTest`, `ContextItemRedactionTest`.

**Tests, traced to the closure table (§5) by the codes of §4:**
- **RT / NA / NR** for every row, parameterized per field: construction with every field round-trips unchanged; each `| null` member accepts `null`; each non-nullable reference member rejects `null` with `IllegalArgumentException` (AP-1, AP-2).
- **RG:** `freshness_score`, `relevance_score` (when non-null), `ContextItem.confidence`, `ReversibilityRecord.confidence`: `0.0` and `1.0` accepted; a value just below `0.0` (for example `-Double.MIN_VALUE`), a value just above `1.0` (`Math.nextUp(1.0)`), `NaN`, `Double.POSITIVE_INFINITY` and `Double.NEGATIVE_INFINITY` each rejected with `IllegalArgumentException`; `null` accepted for the two nullable members. No range test for `utility_score`, `compression_ratio`, `information_density` or `source_authority` unless the human decides otherwise (§10.3).
- **EF:** each of the three enums' constant names equal the §5 lists exactly, in order, plus `Level` unchanged at 4 values (DC-4).
- **DC:** after construction, mutating the caller's list does not change the instance; the exposed `dependencyRefs`/`removedRanges` list throws `UnsupportedOperationException` on mutation; a null list is rejected (AP-2). No test pins null-element behavior (OPEN-4).
- **NL / failure path:** a null `securityClassification` and a `securityClassification` with a null `level` are each rejected with `IllegalArgumentException`, never defaulted (AP-4).
- **NPD:** by reflection, `ContextItem` has exactly one constructor (the canonical one, taking `securityClassification` and `requiresAuthorization`), no static factory returning `ContextItem`, and no nested builder class (AP-6).
- **RD:** `toString()` equals exactly `ContextItem [REDACTED-CUSTOM]` for a fully populated instance and for a differently populated instance (including different security fields); it contains none of the sentinel values planted in `content`, `itemId`, `tokenCount`, every optional string and the list elements (AP-5).
- **STRUCT:** by reflection, each new record has exactly the §5 components in order with the §5 Java types, and no declared method beyond the record accessors/`equals`/`hashCode`/`toString` (the `ContextItem.toString` override of AP-5 is the only intentional override), apart from **private static** presence/range-check helpers (permitted; not visible to callers). The only access to the value of `securityClassification.level()` is the null-presence check of AP-4.
- **Import restriction:** a reflection check that every component type is a JDK type or a type of `core.schemas`, plus import-line evidence from the AI Verification (`grep` of the new files). They evidence the delivered files only.

**Commands (run from `control_plane/`, fresh at execution time, never a recorded earlier count):**
1. `mvn clean test` before any change (baseline).
2. Targeted: `mvn test -Dtest='ContextItemTest,ContextSourceTest,ReversibilityRecordTest,ContentRangeTest,CompressionInvariantTest,ContextEngineEnumFidelityTest,ContextItemSecurityFieldsTest,ContextItemRedactionTest'`.
3. `mvn clean test` after: expected total is the fresh baseline plus the number of new tests, with 0 failures, 0 errors, 0 skipped.

**Diff-scope proof (no existing P0 class modified):** `git status --short` and `git diff --name-status HEAD` must show only added files in the paths above (plus nothing else), with **no `M` and no `D` entry** for any existing source or test file; `git diff --name-only` must not list `SecurityClassification.java`, `ControlPlaneRequest.java`, `package-info.java` or `CoreSchemaEnumFidelityTest.java`.

**Acceptance for B (human approval evidence):** all new tests and the full suite pass on fresh runs; the closure table is satisfied row by row with no extra or missing member; no permissive default exists for `security_classification` or `requires_authorization`; no method interprets either field; `ContextItem.toString()` equals `ContextItem [REDACTED-CUSTOM]` for every instance and exposes no member value; range checks exist for exactly the members §10.3 classifies as enforced; the diff-scope proof holds; the recorded human decision on `SOURCE-GAP-EXECPLAN-45` (plan §19.2.5) is cited; the AI Verification Report is `PASS` or `PASS WITH DOCUMENTED NON-BLOCKING GAP` naming `SOURCE-GAP-EXECPLAN-44`.

---

## 12. Open items — not decided by this unit

| ID | Item | Status | What it affects |
|---|---|---|---|
| **OPEN-1 / `SOURCE-GAP-EXECPLAN-45`** | **Tenant association and isolation of `ContextItem`** (§8): `interfaces.md` §1.12 conflicts with §5.1 for INTF-004, and no isolation contract exists | Registered gap, plan v1.1.17 §38 and §19.2.9. **Blocks `EXE-P1.1.B`** and every dependent later unit until an explicit human decision. Does not block `EXE-P1.1.A`. Not closed or narrowed here | B; any unit whose behavior depends on which tenant a `ContextItem` list belongs to |
| **OPEN-2** | Ranges of `utility_score`, `compression_ratio`, `information_density`, `source_authority` (and any bound on `token_count`, `start_token`, `end_token`) | Open (recorded decision unchanged). AP-3 enforces `[0.0, 1.0]` only on `freshness_score`, `relevance_score` and the two `confidence` members; the per-field classification is §10.3 | Whether a later unit enforces more |
| **OPEN-3** | **Null-`level` permissiveness of the existing `SecurityClassification`** (§7) and the broader question whether a P1 unit may alter a Gate-approved P0 class | Open. Documented, not fixed | Other P0 objects can still hold a classification with no level |
| **OPEN-4** | **Element nullability of `string[]` and `ContentRange[]`** members: the source is silent | Open. AP-2 adds no element rule | Consumers of `dependency_refs` / `removed_ranges` must not assume non-null elements |
| — | **`SOURCE-GAP-EXECPLAN-44`** (`AHD-X-2`) | Open by plan; non-blocking for A and B only, on the D3 condition | §9 |
| — | All other open questions of plan §19.2.2 | Not engaged | — |

**Alignment observations for the human (not decided, not blocking A):**
- **O-1.** Plan §19.2.3's `EXE-P1.1.B` row originally limited B to "no … behavior the source does not support". Plan v1.1.18 now explicitly authorizes the one human-directed behavior addition (the fixed redacted `ContextItem.toString()` of AP-5, exact string `ContextItem [REDACTED-CUSTOM]`), aligns the row's tests and Definition of Done to it, and the range checks follow the row's "cited in A and approved with A" route (§10.3). Remaining for the human at approval: the `CUSTOM` category token of AP-5 and the AP-3 field classifications.
- **O-2.** The default `toString()` of `ContextSource`, `ReversibilityRecord`, `ContentRange` and `CompressionInvariant` prints their members, including free-text fields; not raw context content, and unchanged by this direction.
- **O-3.** The existing `core/schemas/package-info.java` "Contents" Javadoc will not list the new types because B may not modify it (AP-7).

---

## 13. What this note does not establish

It establishes only that the five source-defined contracts have a reviewed closure table, numbered design directions and a plan for B. It does not establish optimization quality, any saving, benchmark-substrate readiness, default-enable, production wiring or a composition root, readiness of any other P1 unit, or overall P1 readiness (`implementation-readiness-gate.md` §26 makes no finding about P1 and none is made here). It resolves no source gap and decides no open human question. No file other than this note was created by `EXE-P1.1.A`; the separate plan correction that registers `SOURCE-GAP-EXECPLAN-45` is a documentation edit to `execution-plan.md`. This note is uncommitted until the human directs otherwise.

---

## 14. Definition of Done — self-check (plan §19.2.3, `EXE-P1.1.A` row)

| Requirement | Met? | Where |
|---|---|---|
| Closure table complete and reproduced from the live files | Yes | §3 (verbatim, by line range), §5 |
| No invented member, enum value, default or validation rule | Yes. Every row is **S**; the numbered directions AP-1 to AP-8 and choices DC-1 to DC-4 are human-directed and labelled **H**; range rules cite their source or convention | §5, §10 |
| Deferrals disclosed | Yes | §6, §12 |
| Tenant-field limit disclosed, not decided by inference | Yes. Recorded as `SOURCE-GAP-EXECPLAN-45`; the unsupported caller/boundary assertion is withdrawn, not adopted | §8, §12 |
| `SecurityClassification` inspected; no permissive representation accepted; no P0 class modified | Yes | §7 |
| §19.2.6 conditions stated; `AHD-X-2` kept open and unbroadened | Yes | §9 |
| Redacted `toString()`, range checks, tests and acceptance criteria agree with plan v1.1.18 | Yes: one fixed string in §10.1 AP-5, §11 and the plan B row; ranges classified field by field | §10.1, §10.3, §11 |
| Fresh Maven baseline recorded accurately | Yes (historical evidence for this unit) | §2 |
| Evidence | This note, plus the assessments reported with the unit (evidence only, not approval) | — |
| Blocker for B | **Yes: `SOURCE-GAP-EXECPLAN-45`** (a human decision is required). Not a blocker for A | §8, §11 |
