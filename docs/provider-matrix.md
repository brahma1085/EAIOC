# EAIOC Provider / Model Capability, Accessibility, Feasibility & Cost Matrix

**Document ID:** EAIOC-PROVMTX-001
**Status:** PRE-IMPLEMENTATION — canonical provider/model data foundation
**Generated per:** `docs/prompts/generate-provider-matrix.prompt.md` (V2 MASTER PROMPT)
**Revision note (2026-12-09, E1-001a, under the Product Owner's D-34 Option A decision recorded in `docs/execution-plan.md` §18.14.10):** the Anthropic and OpenAI cache-pricing and usage-accounting statements were corrected (§4, §8, §12, §14, §15, §20); verification status and freshness are now stated separately (§3); legacy pricing facts read on 17-09-2026 are marked `READ ×1` and `STALE`. No interface contract, schema, code or other document was changed, no gap identifier was assigned, and this revision does not refresh every provider price. Unresolved items are recorded under PROV-002.

**Revision note (2026-12-09, E4B, under the Product Owner's E4B instruction, session text):** documentation clarification of the E1-001a evidence labels (not an approval record); no price, multiplier, model mapping, schema or interface was changed and no identifier, status or approval was created. (1) The 30-calendar-day maximum age is applied only to pricing facts and to pricing-dependent facts (a lifetime or TTL that determines a pricing tier); API usage-field, token-inclusion, response-field, protocol and API-behaviour and platform-capability facts carry their source access date and verification status only, with no freshness status and no freshness duration (§3). (2) `READ ×2` is assigned per fact, only where the second read's claim list covered the fact; the second read is described as claim-directed; a fact outside the claim lists is `READ ×1` for D-34 purposes even though the page was accessed in two reader sessions (§3, claim lists). (3) The source-session wording and the Bedrock qualification were made explicit. E4B also updated downstream provider-evidence references in `docs/inference-optimization.md` (the INFOPT-001 cross-provider entry, the exposure-matrix provider cells and the Batch API discount references) and `docs/cache-strategy.md` (the provider-matrix evidence reference in the CACHE-005 Economics Estimation entry); these changes direct readers to the canonical provider matrix rather than duplicating provider-pricing verification claims.
**Revision note (prepared 2026-12-12, revised after review 2026-12-14, E1-002B / E1-003B, under the Product Owner's E1-002B / E1-003B instruction, session text; `E1-002B`, `E1-003B` and the other `E1-00x` names are session work-package labels, not registered identifiers):** documentation-only correction of this file after the read-only E1-002 / E1-003 / E1-011A assessment. (1) The **Gemini Developer API** is added as a fourth illustrative provider entry (§12, "Gemini Developer API"); this revision assigns it no `PROV-NNN` identifier. **Vertex AI is not assessed and not verified**; no Gemini Developer API price, cache rule, usage rule, billing rule or model availability is transferred to it (§11). (2) Anthropic and OpenAI prices, processing tiers and cache facts were re-read on 2026-12-12 and are recorded in new tables under their entries (§12); the legacy values are kept as dated historical facts. (3) §15 records provider-specific raw usage fields, token-inclusion statements, failure-stage billing evidence, structured-output and compaction notes, and proposed EAIOC accounting rules (labelled proposals, not provider facts). (4) §3 and §20 record the sources, claim lists and the 30-day freshness boundary for the 2026-12-12 reads. No interface contract, schema, ADR, decision, identifier, execution-plan or Master Plan text was changed; verification actions MV-01 and MV-02 are not completed; no milestone readiness is stated. The second reads recorded here were independent AI reader sessions, claim-directed, not human review (§3).
**Revision note (2026-12-15, documentation gap corrections, under the Product Owner's instruction, session text):** bounded corrections of this file only: (1) the Chat Completions reference title is recorded in §3; (2) §15.1 records what the pages read state, and do not state, about OpenAI `total_tokens` and reasoning tokens; (3) §15.2 gains a Chat Completions output-limit row; (4) out-of-date statements are corrected (documents described as not yet generated, the edge-case count, the §12 anti-pattern wording, the §8 Batch evidence pointer). No price, multiplier, model mapping, `READ` status of an existing fact, contract or schema was changed; no identifier or decision was created; this is not a price refresh.
**Revision note (2026-12-15, provider semantics, under the Product Owner's instruction, session text):** bounded source re-check of structured outputs (§15.3), compaction and context editing (§15.4, with the matching §15.1 and §15.2 rows), prompt-cache limits and lifecycle (§12) and OpenAI background mode (§12). Statements read verbatim that day replace earlier `SUMMARY ONLY` labels and are `READ ×1`. No price, multiplier, model mapping, existing `READ ×2` label, contract or schema was changed; minimum cacheable lengths and the Gemini explicit-cache rows matched the pages and were not changed; no identifier or decision was created.
**Authoritative sources (priority order):** Problem Statement → Engineering Spec → `architecture.md` → `interfaces.md` → `conventions.md` → `edge-cases.md` → `scenario-matrix.md` → `optimization-catalog.md` (subordinate to the first seven if it conflicts with any of them)

This document supplies **facts and configuration data** consumed by `ModelProfile`, `ModelProfileRegistry`, `LLMProvider`, the Capability/Availability Resolver (CAR), and the Feasibility Tier Registry (FTR). It does not redesign, reimplement, or duplicate the optimization, routing, security, cache, agent, or inference mechanisms defined elsewhere in the EAIOC document set.

---

## 0. Provider Neutrality Doctrine (read first)

Root `CLAUDE.md` rule 1 and `conventions.md` §1.4/§21.2 prohibit **core control-plane code** from containing load-bearing vendor-specific conditions (`if provider == "X"`). Provider-specific data belongs exclusively in `ModelProfile`, `provider_hints`, or a provider/model registry — never a first-class schema field (`interfaces.md` §33).

**This document is that registry.** Naming real providers and models below (Anthropic, OpenAI, Azure OpenAI Service and the Gemini Developer API) is not a neutrality violation — it is the authoritative data source `LLMProvider.get_capability_profile()` and `ModelProfileRegistry` are populated from. What this document must never be read as license to do is encourage a routing/optimization decision written directly in core code that special-cases a provider by name instead of reading the corresponding `ModelProfile` field. This document supplies data; core logic stays neutral and reads that data.

---

## 1. Provider Accessibility Model (framework principle — stated once, used everywhere below)

Six dimensions, evaluated independently. Never conflate one for another. This restates and formalizes the distinction `scenario-matrix.md` already applies at EC-109/EC-110/EC-116 ("`discovered != authorized != accessible != available != feasible`") and generalizes it to all six terms this matrix needs:

| Dimension | Meaning | Who determines it |
|---|---|---|
| **Discovered** | EAIOC knows the provider/model exists (static config or a discovery call) | This matrix (static) |
| **Accessible** | A usable network/API/integration path exists | Deployment configuration (static-ish; can change) |
| **Available** | Currently operational — not in outage, not rate-limited, no open circuit breaker | CAR (runtime only) |
| **Authorized** | Current tenant/policy/compliance/residency/`ModelPolicy` permits use | Policy engine + DGE (runtime, tenant-scoped) |
| **Recommended** | The routing layer's cost/quality heuristic currently prefers it for this task | TECH-013 Model Router (runtime) |
| **Eligible** | Meets the task's technical capability requirements (context, tools, structured output, reasoning control) | TECH-013 + this matrix's `ModelProfile` data (hybrid) |

`Discovered != Accessible`; `Accessible != Available`; `Available != Authorized`; `Authorized != Eligible`; `Recommended != Eligible`. A globally available provider can be unauthorized for one tenant. A discovered model can be inaccessible in a given deployment. A technically capable (eligible) model can still be unauthorized. A recommended model can become ineligible after a state change (e.g., a CAR failover to a smaller-context fallback, EC-124).

**This matrix asserts only `Discovered`, `Accessible` (as configured), and the static half of `Eligible` (declared capability) as durable facts.** `Available`, `Authorized`, and `Recommended` are runtime-only and are never asserted here as permanent facts — see §2.

---

## 2. Static vs. Runtime Provider Facts

| Static (this matrix catalogs) | Runtime (CAR/policy/router decide — this matrix never overrides them) |
|---|---|
| Model family, version, declared capabilities | Current availability, health, circuit-breaker state |
| Published price/limit figures (with evidence status, §3) | Current rate-limit state, quota consumption |
| Integration mode, provider category | Current tenant authorization |
| Documented cache/reasoning/tool/structured-output support | Current policy eligibility, temporary degradation |
| Residency/compliance characteristics as documented | Current regional availability, dynamic quota |

A static fact catalogued here (e.g., "supports prompt caching") is a **capability claim**, never a guarantee that a specific request will actually receive that behavior at runtime — the runtime column above governs that.

---

## 3. Evidence Handling — Mandatory Anti-Fabrication Rule

Every concrete numeric/capability claim about a **real, named** provider/model carries one of these tags:

- **`VERIFIED (source URL, fetch date DD-MM-YYYY)`** — fetched from the provider's own official documentation during this document's generation. **Legacy tag:** it records a single read and is to be read as `READ ×1` (see the D-34 block below); it is not D-34 second-read verification.
- **`ILLUSTRATIVE — NOT VERIFIED`** — a plausible example value used only to demonstrate the schema; must never be read as current fact.
- **`SOURCE-GAP`** — genuinely unknown; not fabricated, not guessed.
- **`PROPOSED — NOT YET AUTHORITATIVELY DECLARED`** — this document's own proposal where no EAIOC source document has made an authoritative determination (used for FTR tier assignments, §9).

**D-34 Option A — verification status and freshness, stated separately** (Product Owner decision of 2026-12-09, recorded in `docs/execution-plan.md` §18.14.10). Every provider fact has two independent properties. Neither implies the other.

- **Verification status:** `READ ×2` (the fact was read from the primary source in two separate reader sessions, each of which fetched and examined the source itself; the status is assigned per fact, only where the second read's claim list covered the fact; the E1-001a second reads were AI reader sessions and were **claim-directed**, not blind and not human-reviewed; per the Product Owner's instruction of 2026-12-09 (session text; not recorded in `execution-plan.md`), a claim-directed second read in a separate reader session is treated as meeting the D-34 second-read requirement for a fact it covered, without human review; this is a reading of the evidence labels and not a new approval, status or decision mechanism), `READ ×1` (one read), `NOT STATED` (the primary source does not state it), `CONFLICTING` (primary sources disagree), or `UNVERIFIED`. The legacy tag `VERIFIED (source, fetch date DD-MM-YYYY)` defined above was applied from a single read; it is retained for history and means `READ ×1`, not "verified" in the D-34 sense. A URL alone, or one reader, never earns `READ ×2`. Reading a whole page in two sessions does not give `READ ×2` to a fact the second reader was not asked about: such a fact is `READ ×1` and is annotated "page accessed in two reader sessions; not in the second-read claim list".
- **Freshness:** three dates are never merged: the source's own publication or effective date (`Not stated` when the source gives none), the access date (when the source was read) and the date of any second read. For **pricing facts** the age is the number of calendar days since the access date, compared with the **30-calendar-day maximum age**: `WITHIN WINDOW` through the access date plus 30 days, inclusive, and `STALE` from the next day. The refresh obligation arises when the 30-day limit is reached.
- **Pricing facts** are prices, price multipliers, cache-write and cache-read rates, cache lifetime tiers and batch discounts. Pricing applicability is a pricing fact. **Pricing-dependent facts** (a lifetime or TTL that determines a pricing tier) take the same 30-day window. D-34 sets no age limit for any other fact: API usage-field and token-inclusion semantics, response fields, protocol and API behaviour, platform capability and availability, minimum cacheable length, lifetime-ordering rules, context limits. Those carry their source access date and verification status only; they are never labelled `WITHIN WINDOW` or `STALE` under this rule, and no freshness duration is defined for them.
- **Refresh triggers:** a provider pricing or model change notice; a milestone entry that depends on the fact; the 30-day limit being reached.
- **Before use:** a fact may enter a verified cost calculation, an economic comparison or a product claim only with `READ ×2` or better at the level of that fact and, for a pricing or pricing-dependent fact only, `WITHIN WINDOW`. A non-pricing fact needs `READ ×2` or better and its access date, with no freshness status. Nothing in this document is such a use. Recording a fact here does not complete verification actions MV-01 or MV-02 of the Master Plan.
- **Multipliers and prices:** a multiplier is recorded as published (for example `1.25× base input price`) together with the source of the base price. A dollar value computed from a multiplier is marked `DERIVED` and is never presented as provider-published. A derived value inherits the staleness of its base price.
- **Unknown values** are written `Not stated`, `Unknown`, `Unverified` or `SOURCE-GAP`. Zero is never substituted for missing information.
- **Dates:** entries added by E1-001a use ISO `YYYY-MM-DD`; legacy entries keep `DD-MM-YYYY` (`17-09-2026` is 2026-09-17).
- **Legacy entries:** every legacy `VERIFIED ... 17-09-2026` tag in this document is `READ ×1`. For pricing facts it is `STALE`: it was within the window through 2026-10-17 and has been stale since 2026-10-18. Stale values are retained as historical data, not current data. Where a pricing fact is individually marked in this document, that marking governs; where a legacy tag remains on a pricing fact it is to be read as stale.

Evidence classification (per `conventions.md` §26, restated for this document): a provider's own documentation establishes at most **Provider Capability** evidence — never **Production Guarantee** — until EAIOC-local validation independently confirms it. No number in this document is a production guarantee of EAIOC's own behavior; every VERIFIED figure is a dated snapshot of the provider's published data, not a permanent architectural constant (`conventions.md` §21.3: pricing is fetched, not hard-coded).

**Live verification performed for this document (17-09-2026):**

| Provider | Official source fetched | Result |
|---|---|---|
| Anthropic | `https://claude.com/pricing` (redirected from `https://www.anthropic.com/pricing`) | legacy `READ ×1` — full per-model pricing table retrieved; pricing facts STALE (§3) |
| OpenAI | `https://developers.openai.com/api/docs/pricing` (redirected from `https://platform.openai.com/docs/pricing`) | legacy `READ ×1` — full per-model pricing table retrieved; pricing facts STALE (§3) |
| Azure OpenAI Service | `https://azure.microsoft.com/en-us/pricing/details/cognitive-services/openai-service/` | PARTIAL — deployment-mode/region facts VERIFIED; numeric pricing not published at fetch time (page stated prices were "in processing for publishing") — recorded as `SOURCE-GAP-PROVMTX-04` |

**Primary sources read for E1-001a (accessed 2026-12-09; none of the three pages states a publication, revision or effective date, so each is `Not stated`):**

| Source | URL | What was read | Verification status | Freshness |
|---|---|---|---|---|
| OpenAI, Prompt caching guide | `https://developers.openai.com/api/docs/guides/prompt-caching` | Caching modes, cache-write and cache-read multipliers, lifetimes, usage fields, minimum length | Page fetched and read in full (59,118 characters) in two separate AI reader sessions; the second read was claim-directed (OpenAI claims 1–10 below). Facts covered by claims 1–10: `READ ×2`. Facts outside the claim lists, for example the caching-mode names and endpoint applicability other than the Responses-API-only 12-hour tier, retention values other than the `gpt-5.4` 24-hour statement, the minimum cacheable length (1,024 tokens), the hidden-token and 128-token rounding rules, and organization, Zero Data Retention and regional-sharing notes: `READ ×1` (page accessed in two reader sessions; not in the second-read claim list). The guide's `input_tokens` inclusion is not stated in prose (claim 7; see §15) | Accessed 2026-12-09. Pricing and pricing-dependent facts (write and read multipliers, lifetime tiers): WITHIN WINDOW through 2027-01-08 (inclusive). Non-pricing facts (usage fields, caching modes, retention behaviour, minimum length): access date only, no freshness status |
| Anthropic, Prompt caching | `https://platform.claude.com/docs/en/build-with-claude/prompt-caching` | Lifetimes, write and read multipliers, usage fields and total-input formula, platform notes | Page fetched and read in full (156,800 characters, verbatim offset reads) in two separate AI reader sessions; the second read was claim-directed (Anthropic claims 1–12 below). Facts covered by claims 1–8, 11 and 12: `READ ×2` (claim 9 is quoted from the pricing page, see the next row). Facts outside the claim lists: the lifetime-ordering rule, the minimum cacheable length, the description of automatic caching other than its `bedrock-runtime` unavailability, the standalone definition of `cache_read_input_tokens` beyond the total-input formula, and the platform notes not covered by claims 7 and 12 (the page defers Bedrock minimums, failure behaviour and usage-field names to AWS documentation): `READ ×1` (page accessed in two reader sessions; not in the second-read claim list) | Accessed 2026-12-09. Pricing and pricing-dependent facts (write and read multipliers, lifetime tiers, modifier stacking, the 1.1× US-only multiplier): WITHIN WINDOW through 2027-01-08 (inclusive). Non-pricing facts (usage fields, total-input formula, platform behaviour, minimum length, lifetime ordering): access date only, no freshness status |
| Anthropic, Pricing | `https://platform.claude.com/docs/en/about-claude/pricing` | Cache multiplier tables and footnotes, currency and unit (USD, per million tokens), residency modifier | Page read in full (41,482 characters) in two separate AI reader sessions; the second read was claim-directed (Anthropic claims 3 and 8–11). Multipliers and footnotes (claim 3), modifier stacking (claim 8), the 1.1× US-only multiplier with its platform qualification (claim 9), currency and unit (claim 10): `READ ×2`. Per-model dollar values: `READ ×1` and not recorded here | Accessed 2026-12-09. Multipliers, stacking, the residency modifier, and the currency and unit that describe those price statements: WITHIN WINDOW through 2027-01-08 (inclusive) |

The OpenAI base pricing page (`developers.openai.com/api/docs/pricing`) and every Azure page were **not** read for E1-001a. The reads were AI reader sessions. Each session fetched and examined the official source itself. The second read was **claim-directed**: it was given a list of claims and asked to confirm, quote or contradict each; it was not a blind re-extraction. No human review took place. How such a read is treated under D-34 is stated once, in the verification-status definition above. This is evidence of reading, not human verification.

**Second-read claim lists** (the facts the second read covered; ordinal labels only, not governance identifiers). OpenAI guide, claims 1–10: (1) GPT-5.6 and later, 30-minute write 1.25×; (2) 12-hour write 2.5×, Responses API; (3) read 0.1×, with 0.05× on GPT-6.2 Astra, GPT-6.2 Sol, GPT-6.1 Sol and GPT-6.1 Terra; (4) GPT-5.5, GPT-5.5 Pro and other earlier models: "No additional cache-write charge"; (5) `cached_tokens` excludes tokens charged as writes; (6) `cache_write_tokens_details` fields `ttl_30m_tokens` and `ttl_12h_tokens` sum to `cache_write_tokens`; (7) whether `input_tokens` inclusion is stated in words (result: implied by the example only); (8) earlier-model cached-input rate is model-dependent with no multiplier; (9) `gpt-5.4` is named as supporting extended retention (24 hours); (10) the guide's worked-example result and inputs. Anthropic pages, claims 1–12: (1) 5-minute write 1.25×; (2) 1-hour write 2×; (3) read 0.1× by default, 0.05× on Claude Opus 5.5 and Claude Sonnet 5.5, 0.025× on Claude Fable 5.2, Claude Mythos 5.2, Claude Fable 5.1 and Claude Mythos 5.1; (4) `input_tokens` excludes cache-read and cache-creation tokens; (5) the total-input formula; (6) `cache_creation_input_tokens` equals the sum of the `cache_creation` object; (7) the page states that the 1-hour duration is available on every platform that supports prompt caching (confirmed as a statement of the page; this matrix does not assert it, see PROV-001); (8) multipliers stack with the Batch API discount and data-residency modifiers; (9) the 1.1× US-only multiplier for Claude 4.6 and later, with the page's statement that its application depends on the platform and that Amazon Bedrock and Google Cloud have independent regional pricing; (10) USD per million tokens on the pricing page (the prompt-caching page does not name the currency); (11) neither page shows a publication or last-updated date; (12) automatic caching is unavailable on Amazon Bedrock `bedrock-runtime`; the page does not name `bedrock-mantle` explicitly.

**Additional evidence labels used from 2026-12-12 (E1-002B / E1-003B).** `VERBATIM` — the cited sentence or table row was read as page text. `SUMMARY ONLY` — the statement appears only in a tool-generated summary of page text that was not read; it is recorded as a lead, is not evidence, and is never treated as `READ ×1` or `READ ×2`. `INFERRED` — a reasoned reading that the provider does not state. `DERIVED` — computed here from published figures, with the inputs shown; never presented as provider-published. `NOT STATED` — the pages read do not state it; it is never read as "not billed" or as zero.

**Sources read for E1-002B / E1-003B (accessed 2026-12-12; unless an entry says otherwise, no page states a publication, revision or effective date, so each is `Not stated`):**

| Provider | Page title as read | URL (official) | Coverage of the read | Notes |
|---|---|---|---|---|
| Anthropic | Pricing | `https://platform.claude.com/docs/en/about-claude/pricing` | full (41,950 characters), four reader sessions | USD per MTok; prices cover the first-party Claude API and the platforms the page names |
| Anthropic | Batch processing (H1 "Message Batches API") | `https://platform.claude.com/docs/en/build-with-claude/batch-processing` | full (75,479 characters, one reader in two chunks; one other reader the first 39,917) |  |
| Anthropic | Fast mode | `https://platform.claude.com/docs/en/build-with-claude/fast-mode` | full (29,923) |  |
| Anthropic | Service tiers | `https://platform.claude.com/docs/en/api/service-tiers` | full (10,383) | the page `build-with-claude/service-tiers` returned HTTP 404 |
| Anthropic | Extended thinking | `https://platform.claude.com/docs/en/build-with-claude/extended-thinking` | full (23,629) |  |
| Anthropic | Steering thinking | `https://platform.claude.com/docs/en/build-with-claude/thinking-steering-and-cost` | full (41,082) |  |
| Anthropic | Token counting | `https://platform.claude.com/docs/en/build-with-claude/token-counting` | full (47,491) |  |
| Anthropic | Data residency | `https://platform.claude.com/docs/en/manage-claude/data-residency` | full (25,251) |  |
| Anthropic | Prompt caching | `https://platform.claude.com/docs/en/build-with-claude/prompt-caching` | first 39,919 of 156,791 characters verbatim (minimum-length list and price table); remainder `SUMMARY ONLY` | the last 16,872 characters were not read |
| Anthropic | Structured outputs | `https://platform.claude.com/docs/en/build-with-claude/structured-outputs` | first 39,915 of 114,308; rest `SUMMARY ONLY` |  |
| Anthropic | Stop reasons and fallback | `https://platform.claude.com/docs/en/api/handling-stop-reasons` | first 39,926 of 125,359; rest `SUMMARY ONLY` |  |
| Anthropic | Claude API errors | `https://platform.claude.com/docs/en/api/errors` | first 39,941 of 50,418; rest `SUMMARY ONLY` |  |
| Anthropic | Messages | `https://platform.claude.com/docs/en/api/messages` | first 39,939 of 1,347,513; rest summary or not read | the Messages usage-object definitions were not reached verbatim |
| Anthropic | Compaction overview | `https://platform.claude.com/docs/en/build-with-claude/compaction` | full (7,899) |  |
| Anthropic | Compaction on demand | `https://platform.claude.com/docs/en/build-with-claude/compaction-on-demand` | first 39,913 of 53,647; rest `SUMMARY ONLY` |  |
| Anthropic | Compaction at a token threshold | `https://platform.claude.com/docs/en/build-with-claude/compaction-threshold` | first 39,913 of 143,732; rest summary or not read |  |
| Anthropic | Context editing | `https://platform.claude.com/docs/en/build-with-claude/context-editing` | first 39,918 of 102,753; rest `SUMMARY ONLY` |  |
| OpenAI | Pricing | `https://developers.openai.com/api/docs/pricing` | full (26,897 characters; Standard, Fast, Ultrafast, Batch with a Flex sub-table) | the page states "Priority processing was renamed Fast mode on July 30, 2026" |
| OpenAI | Batch API | `https://developers.openai.com/api/docs/guides/batch` | full (22,639) |  |
| OpenAI | Flex processing | `https://developers.openai.com/api/docs/guides/flex-processing` | full |  |
| OpenAI | Fast mode | `https://developers.openai.com/api/docs/guides/priority-processing` | full |  |
| OpenAI | Ultrafast mode | `https://developers.openai.com/api/docs/guides/ultrafast-mode` | full (13,946) |  |
| OpenAI | Background mode | `https://developers.openai.com/api/docs/guides/background` | full |  |
| OpenAI | Prompt caching | `https://developers.openai.com/api/docs/guides/prompt-caching` | full (61,497, two chunks) |  |
| OpenAI | Reasoning models | `https://developers.openai.com/api/docs/guides/reasoning` | full (76,026, two chunks) |  |
| OpenAI | Counting tokens | `https://developers.openai.com/api/docs/guides/token-counting` | full (23,042) |  |
| OpenAI | Compaction | `https://developers.openai.com/api/docs/guides/compaction` | full (39,942) |  |
| OpenAI | Conversation state | `https://developers.openai.com/api/docs/guides/conversation-state` | full (26,261) |  |
| OpenAI | Structured model outputs | `https://developers.openai.com/api/docs/guides/structured-outputs` | 155,747 characters read in chunks; a few characters at chunk boundaries may not have been seen verbatim |  |
| OpenAI | Create chat completion (Chat Completions create reference; first heading of the retrieved text, the HTML title was not seen) | `https://developers.openai.com/api/reference/resources/chat/subresources/completions/methods/create` | 74,462 characters: one reader read two chunks to the end; the later reader the first 39,889 | heading taken from the 2026-12-12 capture; read in full again by one reader on 2026-12-15 for the `finish_reason` and `usage` definitions (non-pricing) |
| OpenAI | Responses | `https://developers.openai.com/api/reference/resources/responses` | first 39,924 of 5,931,557 characters (and first 39,909 of 611,547 for `.../responses/methods/create`) | the `usage` object and the response `status` enum were **not reached** |
| Google (Gemini Developer API) | Gemini Developer API pricing | `https://aistudio.google.com/docs/pricing` | first 79,847 of 116,870 characters verbatim, remainder `SUMMARY ONLY` | requested as `https://ai.google.dev/gemini-api/docs/...` (HTTP 301 to these URLs), as are the other Google documentation pages; the API reference was requested as `https://ai.google.dev/api/generate-content` |
| Google (Gemini Developer API) | Context caching | `https://aistudio.google.com/docs/caching` | implicit page, 50,433 characters, read verbatim |  |
| Google (Gemini Developer API) | Context caching (explicit variant) | `https://aistudio.google.com/docs/caching?generate-content=true` | full (35,147) |  |
| Google (Gemini Developer API) | Batch API | `https://aistudio.google.com/docs/batch-api` | first 39,945 of 82,632 |  |
| Google (Gemini Developer API) | Billing | `https://aistudio.google.com/docs/billing` | full (44,130) |  |
| Google (Gemini Developer API) | Understand and count tokens | `https://aistudio.google.com/docs/tokens` | full (35,752) |  |
| Google (Gemini Developer API) | Gemini thinking | `https://aistudio.google.com/docs/thinking` | full (39,787) |  |
| Google (Gemini Developer API) | Long context | `https://aistudio.google.com/docs/long-context` | full (16,846) |  |
| Google (Gemini Developer API) | Structured outputs | `https://aistudio.google.com/docs/structured-output` | first 39,937 of 61,540; rest `SUMMARY ONLY` |  |
| Google (Gemini Developer API) | Generating content | `https://aistudio.google.com/api-reference/generate-content` | first 39,929 of 106,461 | Google titles are H1 headings. "Gemini Developer API" is the Product Owner's name for this surface; the pages read speak of the "Gemini API" and "AI Studio" and do not use that label or name Vertex AI |

**Second reads for E1-002B / E1-003B (all on 2026-12-12).** Each claim list below was confirmed or contradicted by an independent AI reader session that fetched the source itself, was claim-directed (not blind) and was not human review; per §3 above this meets the D-34 second-read requirement for the facts it covered. Ordinal labels only, not governance identifiers (claim labels used in the E1-002B evidence memorandum and closeout report). Anthropic pricing (A1–A9: Sonnet 5, Fable 5.1, Opus 5 and Haiku 4.5 base, cache-hit and output prices; Batch 50%; cache write and read multipliers; fast-mode rates for Opus 5.5 and Fable 5.2 and its Batch exclusion; the `inference_geo` 1.1× multiplier; Message Batches errored, canceled and expired requests not billed) and the later Anthropic reader (Y1–Y9: Fable 5.2, Opus 5.5, Sonnet 5.5 and Haiku 5.5 prices; batch prices; minimum cacheable prompt lists; fast-mode rates; Y9: Priority Tier is not on the pricing page). OpenAI pricing (O1–O11: `gpt-6-astra` and `gpt-5.6-luna` Standard rows; `gpt-6-astra` Batch, Fast and Ultrafast rows; the Flex pricing rule; Batch 50% and 24 h; write and read multipliers; `gpt-5.4` Flex row; Priority renamed Fast mode; Flex 429 not charged) and a 2026-12-12 row re-read for `gpt-5.4`, `gpt-5.6-luna` and `gpt-6-astra` on the Standard, Fast, Batch, Flex and Ultrafast tabs (not claim-directed). Gemini pricing and caching (G1–G6: `gemini-4-hydrogen` and `gemini-4-carbon` tier prices; `gemini-3.8-flash` prices, dates and storage price; the 2027-01-12 Gemini 4 cache-write change; Gemini 4 implicit caching; Batch 50% and 24 h), the Gemini billing table, the absence of a `MAX_TOKENS` row and the usage-field definitions (B1–B12; for B10 and B12 the answer was that the inclusion of thoughts in `candidatesTokenCount` and the billing of tool-use prompt tokens are `NOT STATED`), explicit caching (X1–X9) and a claim-directed Anthropic reader (C1–C10: C1 failed web search not billed, C3 thinking billed as output and C10 cache-write cost when content is cleared were confirmed from verbatim text; C2 the Priority Tier price was `NOT STATED`; C5 was partly confirmed (the compaction `usage.iterations` example); C4 and C6–C9 were not confirmed verbatim; unconfirmed points are recorded as `SUMMARY ONLY` or `NOT STATED` in §15). `READ ×2` in the E1-002B / E1-003B text is assigned only to a fact named in one of these claim lists (or, where a row says E1-001a, in the E1-001a claim lists above). Reader sessions that were asked to extract information, not to confirm a claim list, do not count as a second read, so a fact seen only that way, or seen twice but not listed, is `READ ×1` (page accessed in two reader sessions; not in the second-read claim list). The later 2026-12-12 row re-read was of that extraction kind. A price cell that only one reader covered is marked `READ ×1` where it appears. Facts that stayed `READ ×1`, `NOT STATED`, `SUMMARY ONLY` or `INFERRED` are marked where they appear. The assessment's first-reader and second-reader results were not recorded in a repository artifact before this revision; this revision records the claim lists and results as stated here and does not complete MV-01 or MV-02.

**Re-reads of 2026-12-15 (non-pricing facts; access date only, no freshness status; one claim-directed AI reader session each, so `READ ×1`; no publication or effective date seen on any page):** Anthropic "Structured outputs" (`https://platform.claude.com/docs/en/build-with-claude/structured-outputs`), "Compaction on demand" (`.../build-with-claude/compaction-on-demand`), "Context editing" (`.../build-with-claude/context-editing`), "Compaction overview" (`.../build-with-claude/compaction`) and "Prompt caching" (`.../build-with-claude/prompt-caching`); OpenAI "Structured model outputs" (`https://developers.openai.com/api/docs/guides/structured-outputs`), "Compaction" (`.../guides/compaction`), "Conversation state" (`.../guides/conversation-state`), "Prompt caching" (`.../guides/prompt-caching`), "Background mode" (`.../guides/background`) and "Data controls in the OpenAI platform" (`.../guides/your-data.md`); Google "Structured outputs" (`https://aistudio.google.com/docs/structured-output`) and "Context caching" (`https://aistudio.google.com/docs/caching`, implicit and `?generate-content=true`). The reads were complete apart from a few dozen characters of code samples on two pages.

**Freshness of the 2026-12-12 pricing facts (D-34, 30 calendar days from the access date):** `WITHIN WINDOW` through **2027-01-11 inclusive**; `STALE` from **2027-01-12**. A published dated change overrides the window (§20): a figure is never used after its stated end date.

---

## 4. `ModelProfile` Canonical Schema

Every model entry below (§10) states all of these, cross-referenced against `interfaces.md` §7–8's actual field names where the interface contract already defines one. Source: `architecture.md` §25, `conventions.md` §21.1.

| Dimension | Interface field (if defined) | Notes |
|---|---|---|
| Model/provider identity | `LLMInvocationRequest.model_id` / `.provider_id` (INTF §7.2) | Opaque IDs; never a core-schema provider enum |
| Input price (per 1M tokens) | — (matrix-only) | §3 evidence rules apply |
| Output price (per 1M tokens) | — | §3 |
| Cache write price | — | §3; distinguish from EAIOC's own semantic-cache economics (§14). May depend on the cache lifetime tier and on model generation: record each tier's multiplier and any published price separately (§12). "No additional cache-write charge" is a stated provider fact, not an unknown. This document does not change `interfaces.md`, and no document defines how tiered values map onto the `ModelProfile` cache fields: that mapping is unresolved (see "Unresolved items recorded by E1-001a" under PROV-002) |
| Cache read price | — | §3; a model-dependent multiplier of the base input rate where the provider publishes one (§12); record the multiplier and the base-price source |
| Cache TTL | — | Provider-specific; not an EAIOC cache-policy default (that's `cache-strategy.md`'s scope). A provider may offer several selectable lifetimes with different write rates and different model or API availability (§12) |
| Published context limit | `ModelProfile` (INTF §8.1) | Raw vendor-stated figure |
| Effective context budget | Computed by T1.5 Context Budgeter (ARCH §11.12; `EC-124` cites ARCH §46.2.6, which is the Context Integrity Gate, whose pre-assembly input comes from T1.5) from published limit minus overhead | This matrix supplies the published figure and known overhead components; §12 |
| Output limit | `ModelProfile` (INTF §8.1) | |
| Reasoning controls | `LLMInvocationRequest.reasoning_config` (INTF §7.2) | Supported/not, and control granularity |
| Tool/function-calling support | `LLMInvocationRequest.tools` (INTF §7.2) | |
| Structured output support | `LLMInvocationRequest.output_schema` (INTF §7.2) | |
| Batch support | `LLMProvider.invoke_batch()` (INTF §7.1) | |
| Streaming support | `LLMProvider.invoke_streaming()` (INTF §7.1) | Not in ARCH §25's original dimension list; added here as a directly-supported interface capability |
| Latency characteristics | — | §13; evidence-gated, never fabricated |
| Known cache constraints | — | |
| Known routing constraints | — | |
| Compliance/data-residency requirements | — | §18 |
| P5 capability exposure | — | §8; index-level exposure fact only, mechanism deferred to `inference-optimization.md` |

---

## 5. Provider Categories

Per the prompt's §18 and consistent with `conventions.md` §21's provider-neutral framing (the source documents do not mandate a closed category list — this is this matrix's own organizing taxonomy, not an authoritative EAIOC enum):

External Managed Provider · Cloud Model Platform · Enterprise AI Gateway · Internal AI Platform · Private Model Service · On-Premises Model Service · Hybrid Provider · Local/Developer Environment

EAIOC does not have guaranteed direct access to every category in every deployment — access is deployment-specific (§2).

## 6. Integration Modes

Direct API · Enterprise Gateway · Internal Platform · Plugin/Extension · Protocol/Tool-Level · Observability-only · Hybrid. An API's mere existence does not imply EAIOC can intercept it at a given tier — the reachable integration surface (§9, FTR) determines that, not the provider category alone.

---

## 7. CAR — Data This Matrix Supplies

CAR's own behavior (real-time capability/availability detection, circuit-breaking, cascade selection) is fully specified in `architecture.md` §46.2.10 / `interfaces.md` §42.10 and is not redefined here. This matrix supplies the data CAR consumes:

- **`ModelAvailabilityStatus` shape** (INTF §42.10): `available`, `circuit_open`, `degraded`, `degradation_reason` — populated at runtime by CAR, not asserted statically here.
- **Cascade membership and order** — which models this matrix's illustrative cascade (§16) configures as fallback-in-priority, and why (cost tier, capability parity, compliance parity).
- **The EC-110 rule, restated:** a cascade must never fall through to an unauthorized model merely because it is the only available one. `SUSPENDED_PROVIDER_UNAVAILABLE` is the correct outcome (`architecture.md` §46.3), not silent authorization bypass. This matrix's cascade data must never be read as pre-authorizing every listed fallback — authorization is evaluated independently by policy/DGE at dispatch time (§1).
- **EC-109 pre-dispatch re-check:** CAR re-validates availability immediately before dispatch, not only at initial routing — this matrix's "Available" column (§10) is therefore explicitly non-binding at request time.

---

## 8. P5 Capability Exposure Matrix

`architecture.md` §26 defines 11 capabilities the Control Plane is aware of and may route/negotiate against — never implements. `optimization-catalog.md`'s P5 Index entries already state this at the index level; this matrix adds the **capability-exposure fact per named provider** (mechanism remains deferred to `inference-optimization.md`).

| # | Capability (ARCH §26) | Anthropic | OpenAI | Azure OpenAI Service |
|---|---|---|---|---|
| 1 | Prefix/KV-cache reuse | **Yes** — explicit prompt-cache read/write pricing published; the write price depends on the lifetime tier (5-minute, 1-hour) and the read multiplier on the model (§12 PROV-001 caching rules). Current: `platform.claude.com/docs/en/build-with-claude/prompt-caching` and `.../about-claude/pricing` (pricing facts: `READ ×2`, claim-directed second read, 2026-12-09, WITHIN WINDOW through 2027-01-08; per-fact status in §3). Legacy read: `claude.com/pricing` (READ ×1, 17-09-2026, STALE (30-day rule)) | **Yes, with model-generation differences** — implicit caching on supported models. GPT-5.5 and earlier: no additional cache-write charge and a model-dependent cached-input rate. GPT-5.6 and later (Responses API features): cache-write pricing by lifetime tier (§12 PROV-002 caching rules). Current: `developers.openai.com/api/docs/guides/prompt-caching` (`READ ×2` for the facts covered by the claim-directed second read, 2026-12-09; pricing facts WITHIN WINDOW through 2027-01-08; per-fact status in §3). The legacy wording "for every current model" (`developers.openai.com/api/docs/pricing`, READ ×1, 17-09-2026, STALE (30-day rule)) is superseded as a provider-wide claim | Conditional — inherits OpenAI model behavior per Azure's own documentation of "seamless integration into the Azure ecosystem"; exact parity with direct-API caching not itself verified (`SOURCE-GAP-PROVMTX-04`); the OpenAI behaviour it would inherit now depends on model generation (§12) and was not read for Azure in E1-001a |
| 2 | KV-cache compression | Unknown — not exposed as a distinct billable/documented dimension on the fetched page | Unknown — not exposed as a distinct billable/documented dimension on the fetched page | Unknown |
| 3 | Continuous batching | Not exposed as a client-controllable dimension; a separate async **Batch API** (50% discount) exists but is a request-batching product feature, not continuous-batching awareness (legacy read: READ ×1, 17-09-2026, STALE (30-day rule) — batch discount is a pricing fact; current record: §12 "PROV-001 current prices", Message Batches, `READ ×2`, 2026-12-12, WITHIN WINDOW through 2027-01-11) | Same distinction — Batch API discount (legacy read: READ ×1, 17-09-2026, STALE (30-day rule) — pricing fact; current record: §12 "PROV-002 current prices", Batch API, `READ ×2`, 2026-12-12, WITHIN WINDOW through 2027-01-11); continuous batching itself: Unknown | Unknown |
| 4 | Request scheduling | Not exposed | Not exposed | Not exposed |
| 5 | Prefill optimization | Not exposed | Not exposed | Not exposed |
| 6 | Decode optimization | Not exposed | Not exposed | Not exposed |
| 7 | Speculative decoding | Not exposed | Not exposed | Not exposed |
| 8 | Quantization | Not exposed | Not exposed | Not exposed |
| 9 | Model replica selection | Not exposed to API consumers | Not exposed to API consumers | Conditional — "Global / Data Zone / Regional" deployment selection is a coarser, customer-controllable analogue (VERIFIED, Azure page, 17-09-2026) but is a deployment/region choice, not model-replica-level selection |
| 10 | GPU utilization optimization | Not exposed | Not exposed | Not exposed |
| 11 | Inference queue management | Not exposed directly; rate-limit/429 behavior (EC-064) is the externally-visible symptom of provider-side queue/capacity management | Not exposed directly; same symptom-only visibility | Not exposed directly |

Per `architecture.md` §26/§47.8 and root `CLAUDE.md`: this table is index-level awareness only. **How** any "Yes"/"Conditional" mechanism actually works is out of scope here and deferred to `inference-optimization.md`. EC-076's requirement — that P5 metrics never merge with Layer 1/2 optimization metrics — applies to any future implementation consuming this table; this document does not itself perform or claim that measurement. **Scope note (S4-30):** the three columns are Anthropic, OpenAI and Azure OpenAI Service; the Gemini Developer API entry (§12) was added later and has no column, so no P5 exposure fact is recorded for it and none is implied; Vertex AI is `NOT ASSESSED` (§11).

---

## 9. FTR — Feasibility Tier Registry

Exact five-tier model, verified against `architecture.md` §47.10 / `interfaces.md` §43.6 / `conventions.md` §23.1 — not renamed, not reordered:

| Tier | Name | Access Characteristics |
|---|---|---|
| 1 | Deep/Native | Full model-bound context observable/transformable pre-inference |
| 2 | Gateway/Interception | Request/response observable/transformable at the API/LLM gateway boundary |
| 3 | Plugin/Extension | Bounded by the platform's own extensibility surface |
| 4 | Protocol/Tool-Level | Optimizes only what passes through an MCP/tool protocol surface |
| 5 | Advisory/Observability-Only | Observes exposed telemetry only; can advise, cannot transform/block |

### 9.1 Named-platform tier assignments — `SOURCE-GAP-ARCH-02` (FTR half)

`architecture.md` §47.18 explicitly leaves "the exact per-platform mechanism to achieve a given tier" as a downstream architecture decision, and `optimization-catalog.md` re-deferred this specifically to `provider-matrix.md`/`security.md` without inventing an assignment. **No EAIOC authoritative source document assigns a tier to any specific named platform.** This document does not close that gap by inventing authority — it records `SOURCE-GAP-ARCH-02`'s FTR half as **still open**, and offers only evidence-labeled proposals:

| Platform | Proposed Tier | Evidence basis (own-vendor documentation, not EAIOC authority) | `reachable_modules` |
|---|---|---|---|
| Claude Code | `PROPOSED — Tier 1 (Deep/Native)` | Operates as an embedded CLI agent with direct filesystem, terminal, and tool access, and constructs the model-bound prompt locally before inference — access characteristics consistent with Tier 1's definition. Not an EAIOC-declared fact. | `PROPOSED, ILLUSTRATIVE`: DA-001 (code-aware pruning), DA-003 (repo map), DA-004 (git-diff optimizer), DA-005 (terminal output optimizer), DA-006 (error extractor), DA-007 (tool selector) — a representative, non-exhaustive illustrative subset; full set is `SOURCE-GAP` |
| Cursor | `PROPOSED — Tier 1 or Tier 2` (ambiguous without further evidence) | IDE-embedded with model-bound context construction in some modes, gateway-style in others depending on configuration | `SOURCE-GAP` |
| GitHub Copilot | `PROPOSED — Tier 2 or Tier 3` (ambiguous without further evidence) | Operates substantially through IDE-extension and platform-managed completion/chat surfaces rather than fully model-bound pre-inference control from the integrator's side | `SOURCE-GAP` |
| Antigravity | `SOURCE-GAP` | Named in `architecture.md` §47.10's illustrative platform list; no independently verifiable public integration-surface documentation was reviewed for this pass | `SOURCE-GAP` |
| Codex | `SOURCE-GAP` | Named in `architecture.md` §47.10's illustrative platform list; access surface not independently re-verified for this pass | `SOURCE-GAP` |

**Every row above is `PROPOSED`/`SOURCE-GAP`, never asserted as an authoritative EAIOC declaration.** A caller must not treat this table as `declare_tier()`'s actual registry content — it is this document's evidence-gathering starting point for whoever eventually operates the real `FeasibilityTierRegistry`.

### 9.2 FTR failure/honesty behavior (restated, not reimplemented)

- **EC-188 (degradation):** if a platform's actual access degrades below its declared tier, `redeclare_tier()` to the lower tier is required; `reachable_modules` shrinks correspondingly. Silently continuing to claim the stale, higher tier is prohibited.
- **EC-189 (Tier 4/5 honesty):** coverage/savings reporting for a Tier 4/5 (`PROTOCOL_TOOL_LEVEL`/`ADVISORY_OBSERVABILITY_ONLY`) platform must never imply full-pipeline coverage. Observability is not transformation; advice is not enforcement.
- **EC-190 (out-of-tier invocation):** an attempt to invoke a DA-series module outside a platform's declared `reachable_modules` must be rejected with a structured error, never silently no-op'd or blindly executed.

---

## 10. Canonical Provider/Model Entry Schema

```text
### PROV-<NNN> — <Provider Name>

**Provider Category:** (§5)
**Integration Mode(s):** (§6)
**Evidence Status:** verification status (§3: READ ×2 / READ ×1 / NOT STATED / CONFLICTING / UNVERIFIED) with source and access date, plus freshness for pricing facts (§3) | ILLUSTRATIVE | SOURCE-GAP
**Implementation Priority (for EAIOC support):** ...
**Integration Maturity:** ...  <!-- kept separate per §17 -->

#### MODEL-<NNN> — <Model Name>

| ModelProfile field | Value | Evidence |
|---|---|---|
| (all §4 dimensions) | ... | verification status and access date (and freshness for pricing facts) / ILLUSTRATIVE / SOURCE-GAP |

**Provider Accessibility Model applicability:** Discovered/Accessible/Eligible asserted here; Available/Authorized/Recommended explicitly out of this document's scope (§1)
**P5 Exposure:** (§8 subset)
**CAR Cascade Position(s):** (§16, if applicable)
**FTR Relevance:** N/A unless tied to a coding-agent integration (§9)
**Anti-Pattern Check:** (§17)
**Traceability:** PS / ES / ARCH §25 / INTF §7-8 / CONV §21 / EC / SCN (verified IDs only)
```

## 11. Provider Coverage Scope

The eight authoritative EAIOC documents are provider-neutral by design (`conventions.md` §1.4/§21) and **do not mandate a specific provider roster** — confirmed by review; no source document names a required or exhaustive provider list. Per the generation prompt's §51, this matrix therefore:

1. Defines the full schema (§4, §10) so any provider can be slotted in later.
2. Populates four illustrative, evidence-labeled example entries below — direct-API frontier providers covering the "External Managed Provider" pattern three times (Anthropic, OpenAI and, added on 2026-12-12 on the Product Owner's instruction, the Gemini Developer API) and one "Enterprise AI Gateway" pattern (Azure OpenAI Service) — sufficient to demonstrate the schema against two of the categories in §5.
3. Records the absence of an authoritative roster as `SOURCE-GAP-PROVMTX-01`.

**These four entries are illustrative demonstrations of the schema, not an EAIOC-supported-provider list.** Any of them being catalogued here does not itself grant `Accessible`, `Available`, or `Authorized` status in any real deployment (§1).

**Google coverage is the Gemini Developer API only, and only for the models and tiers the Gemini entry names.** ("Gemini Developer API" is the Product Owner's name for the surface; the Google pages read refer to the "Gemini API" and "AI Studio", and none of them says whether it covers Vertex AI.) It does not cover every Google model, product, deployment surface or billing environment. **Vertex AI is `NOT ASSESSED` and `NOT VERIFIED` by this matrix.** The Gemini Developer API pages read for this revision do not say that their prices, caching rules, usage fields, billing table or model availability apply to Vertex AI, and none of them is applied to it here. Azure and every other provider remain outside this revision.

---

## 12. Populated Entries

### PROV-001 — Anthropic

**Provider Category:** External Managed Provider
**Integration Mode(s):** Direct API
**Evidence Status:** legacy `READ ×1` (`https://claude.com/pricing`, fetched 17-09-2026), pricing facts STALE (§3); cache-pricing and usage rules re-read 2026-12-09 (see "PROV-001 caching rules" below); current prices, processing tiers and usage rules re-read 2026-12-12 (see "PROV-001 current prices" below)
**Implementation Priority (for EAIOC support):** ILLUSTRATIVE — no authoritative EAIOC source ranks specific providers; this is a placeholder demonstrating the field, not an EAIOC decision
**Integration Maturity:** N/A — not applicable; this document catalogs data, not an EAIOC implementation's maturity

#### MODEL-001a — Claude Sonnet 5

| ModelProfile field | Value | Evidence |
|---|---|---|
| Model/provider identity | `provider_id: "anthropic"`, `model_id` opaque per deployment config | VERIFIED (structure) |
| Input price | $2.00 / 1M tokens (legacy value, not re-read on 2026-12-09) | READ ×1, 17-09-2026, STALE (30-day rule) |
| Output price | $10.00 / 1M tokens (legacy value, not re-read on 2026-12-09) | READ ×1, 17-09-2026, STALE (30-day rule) |
| Cache write price | 5-minute write: $2.50 / 1M tokens (legacy value; it equals 1.25× the legacy $2.00 base, a consistency check and not a refresh). 1-hour write: 2× base input price (published multiplier); no dollar value recorded here because it was not read for this model in E1-001a (the value read on 2026-12-12 is in "PROV-001 current prices") | Legacy dollar value: READ ×1, 17-09-2026, STALE (30-day rule). Multipliers 1.25× and 2×: READ ×2 (claims 1 and 2, second read claim-directed), 2026-12-09, WITHIN WINDOW through 2027-01-08 |
| Cache read price | $0.20 / 1M tokens (legacy value). Read multiplier for this model: 0.1× base input price, the provider's stated default for models not named as exceptions (Claude Sonnet 5 is not a named exception; Claude Sonnet 5.5 is a different model). The legacy value equals 0.1× of the legacy base, a consistency check and not a refresh | Legacy dollar value: READ ×1, 17-09-2026, STALE (30-day rule). Multiplier: READ ×2 (claim 3, second read claim-directed), 2026-12-09, WITHIN WINDOW through 2027-01-08 |
| Cache TTL | 5-minute default lifetime; optional 1-hour lifetime through `cache_control.ttl = "1h"` (writes at 2× base input price; read multiplier unchanged). Availability of the 1-hour lifetime on any particular platform or integration (including Amazon Bedrock, Google Cloud and Microsoft Foundry) was not read in E1-001a and is not asserted here. When lifetimes are mixed, longer lifetimes must precede shorter ones | The 1-hour lifetime and its 2× write tier (pricing-dependent): READ ×2 (claims 1 and 2), 2026-12-09, WITHIN WINDOW through 2027-01-08. Availability of the 1-hour lifetime on a platform: not asserted. The `cache_control.ttl` parameter syntax and the statement that the read multiplier is unchanged across lifetimes: READ ×1 (not in the second-read claim list; the read-multiplier statement is a pricing fact, WITHIN WINDOW through 2027-01-08). The lifetime-ordering rule (non-pricing): READ ×1 (page accessed in two reader sessions; not in the second-read claim list), access date 2026-12-09, no freshness status. Source date Not stated |
| Published context limit | "Up to 1M (varies by model)" — page does not give an exact per-model figure | VERIFIED (as stated); exact number `SOURCE-GAP-PROVMTX-03` |
| Effective context budget | Not computable from this data alone — depends on deployment-specific system prompt/tool-schema/reasoning-reservation overhead (§13, EC-124) | N/A — computed at runtime, not by this matrix |
| Output limit | Not stated on the pricing page | SOURCE-GAP |
| Reasoning controls | Anthropic models support extended/controllable reasoning per current model family conventions | ILLUSTRATIVE — not itemized on the pricing page fetched; confirm against model-specific docs before use |
| Tool/function-calling support | Supported (standard current capability) | ILLUSTRATIVE — not itemized on the pricing page fetched |
| Structured output support | Supported (standard current capability) | ILLUSTRATIVE — not itemized on the pricing page fetched |
| Batch support | Yes — 50% off standard token rates | READ ×1, 17-09-2026, STALE (30-day rule) (batch discount is a pricing fact) |
| Streaming support | Supported (standard `LLMProvider.invoke_streaming()` capability class) | ILLUSTRATIVE |
| Latency characteristics | Not published on the fetched page | SOURCE-GAP |
| Known cache constraints | The write price depends on the lifetime tier (5-minute 1.25×, 1-hour 2× base input price) and the read multiplier depends on the model (PROV-001 caching rules). Automatic caching (a top-level `cache_control` field) is not available on Amazon Bedrock `bedrock-runtime`; explicit breakpoints with `ttl` are a separate mechanism. The minimum cacheable length is model-specific. The multipliers stack with the Batch API discount and data-residency modifiers; US-only inference (`inference_geo`, Claude 4.6 and later) carries a 1.1× multiplier on all token pricing categories, including cache writes and reads, depending on the platform. Usage accounting differs from OpenAI's (§15) | Write tiers, read multipliers, Batch and residency stacking, the 1.1× multiplier and its platform dependence (pricing): READ ×2 (claims 1–3, 8, 9), 2026-12-09, WITHIN WINDOW through 2027-01-08. Automatic caching unavailable on `bedrock-runtime` (platform behaviour): READ ×2 (claim 12), access date 2026-12-09, no freshness status; the page does not name `bedrock-mantle`, and nothing is stated here about it or any other Bedrock endpoint. Minimum cacheable length (non-pricing): READ ×1 (not in the second-read claim list), access date 2026-12-09, no freshness status. Usage-accounting statements: see the status line under "Usage fields (Anthropic)" |
| Known routing constraints | None documented beyond standard access/authorization | N/A |
| Compliance/data-residency requirements | Not stated on the pricing page | SOURCE-GAP |
| P5 capability exposure | See §8 row "Anthropic" | VERIFIED/Unknown mix per §8 |

**Provider Accessibility Model applicability:** Discovered ✓ (named/configured) · Accessible — deployment-dependent, not asserted here · Eligible — technical capability declared above; Available/Authorized/Recommended explicitly runtime-only (§1)
**Anti-Pattern Check:** Presence in this catalog must not be read as "always use the cheapest model" or "always use the most capable or most expensive model" of the family; this matrix records prices, not a capability ranking, and TECH-013's routing logic decides per-task (`conventions.md` §24.1)
**Traceability:** ARCH §25; INTF-013/014 §7–8; CONV §21.1–21.3; EC-037, EC-038, EC-109, EC-110; `SCN-MODEL-001`, `SCN-PROV-001`

*(Additional Anthropic models — Fable 5.1, Opus 5, Haiku 4.5 — follow the identical schema; legacy pricing, `READ ×1` on 17-09-2026 from the same source and STALE under the 30-day rule (historical values, not refreshed in E1-001a): Fable 5.1 $10/$50 input/output, cache read $0.25/write $12.50; Opus 5 $5/$25, cache read $0.50/write $6.25; Haiku 4.5 $1/$5, cache read $0.10/write $1.25 — all per 1M tokens, 5-minute-tier cache write prices (the 1-hour tier at 2× base input price is not recorded per model here). Full per-field entries for each are omitted here for length; they follow MODEL-001a's schema exactly and carry the same evidence tags.)*

#### PROV-001 caching rules (E1-001a)

Sources and freshness: see the E1-001a read table in §3. Status is per fact: the multipliers, tiers and modifiers below are pricing facts (`READ ×2`, accessed 2026-12-09, WITHIN WINDOW through 2027-01-08); usage-field, platform-behaviour, minimum-length and lifetime-ordering statements are non-pricing and carry their access date and verification status only, with no freshness status; facts outside the claim-directed second read are `READ ×1`. Source date Not stated. Currency and unit stated by the pricing page: USD, per million tokens. The prompt-caching page states "price per million tokens" without naming the currency.

| Item | Published rule | Applicability and limits |
|---|---|---|
| 5-minute cache write | 1.25× the base input price | Default lifetime |
| 1-hour cache write | 2× the base input price | Set with `cache_control.ttl = "1h"`; availability on any particular platform or integration was not read and is not asserted here |
| Cache read (hit) and refresh | 0.1× the base input price by default | Model-dependent, see the table below |
| Lifetime ordering | Entries with a longer lifetime must appear before entries with a shorter one | Applies when lifetimes are mixed in one request |
| Automatic caching | A single top-level `cache_control` field; the breakpoint moves forward as the conversation grows; default lifetime 5 minutes | Not available on Amazon Bedrock `bedrock-runtime` (HTTP 400); explicit breakpoints with `ttl` remain a separate mechanism. The page does not name `bedrock-mantle`; nothing is stated here about it or any other Bedrock endpoint. Automatic caching and explicit lifetime support are not the same capability |
| Modifiers | The multipliers stack with the Batch API discount and data-residency modifiers | US-only inference (`inference_geo`) carries 1.1× on all token pricing categories for Claude 4.6 and later, depending on the platform; Amazon Bedrock and Google Cloud (Google managed) have independent regional pricing |

**Read multiplier by model** (the matrix models only; names are not interchanged between model versions):

| Matrix model | Read multiplier | Basis | Legacy matrix read value against the multiplier (consistency check, not a refresh) |
|---|---|---|---|
| Claude Sonnet 5 | 0.1× | The provider's "all other models" default; the named 0.05× exception is Claude Sonnet 5.5, a different model | $0.20 on a $2.00 base: consistent |
| Claude Fable 5.1 | 0.025× | Named exception ("Claude Fable 5.1") | $0.25 on a $10 base: consistent |
| Claude Opus 5 | 0.1× | The provider's "all other models" default; the named 0.05× exception is Claude Opus 5.5, a different model | $0.50 on a $5 base: consistent |
| Claude Haiku 4.5 | 0.1× | The provider's "all other models" default | $0.10 on a $1 base: consistent |

The provider also names Claude Fable 5.2, Claude Mythos 5.2 and Claude Mythos 5.1 (0.025×) and Claude Opus 5.5 and Claude Sonnet 5.5 (0.05×). This matrix has no entry for them; they are not added here. *(Update, E1-002B, 2026-12-12: Fable 5.2, Opus 5.5 and Sonnet 5.5 are now recorded in "PROV-001 current prices"; Mythos 5.2 and Mythos 5.1 are not. The sentence above records E1-001a.)*

**Usage fields (Anthropic):** *(non-pricing facts: access date 2026-12-09, no freshness status. `READ ×2`, claim-directed second read, for the `input_tokens` exclusion, the total-input formula and the `cache_creation_input_tokens` sum (claims 4–6); other field definitions on the page, such as the standalone `cache_read_input_tokens` definition: `READ ×1`.)*

- `input_tokens`: tokens that were not read from or used to create a cache (the tokens after the last cache breakpoint). It **excludes** cache-read and cache-creation tokens.
- `cache_creation_input_tokens`: tokens written to the cache. It equals the sum of the `cache_creation` object (`ephemeral_5m_input_tokens` and `ephemeral_1h_input_tokens`), which splits the writes by lifetime.
- `cache_read_input_tokens`: tokens retrieved from the cache.
- Total input: `total_input_tokens = input_tokens + cache_creation_input_tokens + cache_read_input_tokens`.

Not read in E1-001a: Amazon Bedrock, Google Cloud and Microsoft Foundry cache pricing and usage-field names (the provider's page refers Bedrock readers to AWS documentation), and any per-model 1-hour write dollar value.



#### PROV-001 current prices, processing tiers and rules (E1-002B / E1-003B, accessed 2026-12-12)

Sources and read coverage: see §3. Currency and unit: USD per million tokens (the pricing page's "$ / MTok"). Source effective date: `Not stated`. Status: base input, cache-hit and output prices of every row are `READ ×2`; the two cache-write dollar columns are `READ ×2` for Fable 5.2, Opus 5.5, Sonnet 5.5 and Haiku 5.5 and `READ ×1` for Sonnet 5, Fable 5.1, Opus 5 and Haiku 4.5 (their write multipliers are `READ ×2`, the dollar values were not in the claim list); accessed 2026-12-12, pricing facts `WITHIN WINDOW` through 2027-01-11 inclusive, `STALE` from 2027-01-12. The per-model lines earlier in this entry are legacy `READ ×1` values of 17-09-2026 kept as history; for the four models they name, the 2026-12-12 reads equal them (no differing value was found), and the table below is the current record. Prices apply as stated by the pricing page; the page also covers other platforms with their own regional pricing, which this matrix does not record (§3, Bedrock and Google Cloud are not read).

| Model (exact page name) | Base input | 5-min cache write | 1-hour cache write | Cache hit (read) | Output | Cache-hit multiplier (the page's footnote values; "All other models use the standard 0.1x multiplier") |
|---|---|---|---|---|---|---|
| Claude Sonnet 5 | 2 | 2.50 | 4 | 0.20 | 10 | 0.1× (default) |
| Claude Fable 5.1 | 10 | 12.50 | 20 | 0.25 | 50 | 0.025× |
| Claude Fable 5.2 | 8 | 10 | 16 | 0.20 | 40 | 0.025× |
| Claude Opus 5 | 5 | 6.25 | 10 | 0.50 | 25 | 0.1× (default) |
| Claude Opus 5.5 | 4 | 5 | 8 | 0.20 | 20 | 0.05× |
| Claude Sonnet 5.5 | 2 | 2.50 | 4 | 0.10 | 10 | 0.05× |
| Claude Haiku 4.5 | 1 | 1.25 | 2 | 0.10 | 5 | 0.1× (default) |
| Claude Haiku 5.5, prompts up to 100,000 tokens | 0.10 | 0.125 | 0.20 | 0.01 | 0.50 | 0.1× (default) |
| Claude Haiku 5.5, prompts over 100,000 tokens | 0.50 | 0.625 | 1 | 0.05 | 2.50 | 0.1× (default) |

- **Conditions.** For Claude Haiku 5.5 the page prices each request by its prompt length, which counts "all of its input tokens, including cache reads and cache writes"; "each request is priced on its own". The page's footnote for Claude Sonnet 5 says the $2 / $10 price "is now the standard price" and the previously scheduled increase to $3 / $15 "will not occur". The page also lists Claude Fable 5, Claude Mythos 5, 5.1 and 5.2 (limited availability), Opus 4.x, Sonnet 4.x and older models; they are not recorded here. A dollar value in the write and hit columns equals the page's multiplier times the base input price (`DERIVED` check: 1.25× and 2× for writes; for example Fable 5.2 $8 × 1.25 = $10 and $8 × 2 = $16, hit $8 × 0.025 = $0.20); the page publishes the dollar values.
- **Minimum cacheable prompt (non-pricing fact; access date only, no freshness status).** 512 tokens: Fable 5.2, Mythos 5.2, Fable 5.1, Mythos 5.1, Opus 5.5, Opus 5, Sonnet 5.5, Fable 5, Mythos 5 and Haiku 5.5 (`READ ×2` for Fable 5.2, Fable 5.1, Opus 5.5, Opus 5, Sonnet 5.5 and Haiku 5.5; `READ ×1` for Mythos 5.2, Mythos 5.1, Fable 5 and Mythos 5). 1,024 tokens: Opus 4.8, Sonnet 5 and Sonnet 4.6 (`READ ×2` for Opus 4.8 and Sonnet 5; `READ ×1` for Sonnet 4.6), and the older models the page lists (`READ ×1`). 4,096 tokens: Opus 4.6, Opus 4.5 and Haiku 4.5 (`READ ×2`). The page lists 2,048 tokens for Opus 4.7 and Mythos Preview (`READ ×1`). The list is scoped to the Claude API, Claude Platform on AWS, Claude Models on Google Cloud (Google managed) and Microsoft Foundry; the page's statement that shorter prompts are processed "without caching, and no error is returned" is `READ ×1`. Prompt-caching page: the portion read verbatim on 2026-12-12 contains these lists; its tail was `SUMMARY ONLY` then (read on 2026-12-15, §3).
- **Breakpoints and lifecycle (non-pricing; `READ ×1`, 2026-12-15).** Up to four breakpoints per request; automatic caching uses one of them. "The system checks at most 20 positions for each breakpoint, counting the breakpoint itself as the first." "The cache is refreshed for no additional cost each time the cached content is used." (a price statement, so a pricing fact: no charge beyond the cache read; `WITHIN WINDOW` through 2027-01-14) "Cache hits require 100 percent identical prompt segments" up to the marked block. "There's no way to manually clear the cache." No hit guarantee was seen. These limits are on caching by the provider, not on any EAIOC cache.

**Processing tiers and modifiers (Anthropic).**

| Tier or modifier | What the sources state (exact scope) | Status |
|---|---|---|
| Standard | The base table above. | as marked above the table |
| Message Batches | "All usage is charged at 50 percent of the standard API prices"; the pricing page: "a 50 percent discount on both input and output tokens". Batch prices (input / output): Fable 5.2 4 / 20; Opus 5.5 2 / 10; Sonnet 5.5 and Sonnet 5 1 / 5; Haiku 5.5 0.05 / 0.25 up to 100,000 tokens and 0.25 / 1.25 over 100,000 tokens; the other rows are half of their standard rows (`DERIVED`: standard rate × 0.5). Window: results are available when all messages complete "or after 24 hours, whichever comes first"; a batch expires if processing does not complete within 24 hours. Limits (`READ ×1`): 100,000 requests or 256 MB, results kept 29 days; `stream`, `speed` (fast mode), `fallbacks` and `max_tokens: 0` are not allowed in a batch. Batch-specific cache-write or cache-hit dollar values: `NOT STATED`; the prompt-caching page says the cache multipliers "stack with" the Batch discount (`READ ×2` from E1-001a). | discount and published prices `READ ×2`; window and limits `READ ×1` |
| Fast mode (a premium speed feature, not a service tier) | Input / output per MTok: Opus 5.5 8 / 40; Fable 5.2 16 / 80; Opus 5 10 / 50 ("in research preview"). "Fast mode is not available with the Batch API." Applies across the full context window and stacks with caching and data-residency multipliers (`READ ×1` for the stacking statements). | rates and Batch exclusion `READ ×2` |
| Priority Tier | The service-tiers page (read in full by one reader): "Available only to organizations with an existing capacity commitment"; a warning says new Priority Tier capacity commitments "are no longer available for purchase"; service tiers are marked legacy; a commitment is input and output tokens per minute for 1, 3, 6 or 12 months for a specific model version; the tier "targets 99.5 percent uptime". **Price: `NOT STATED`** on that page and on the pricing page. Not the same thing as fast mode (the fast-mode page says fast mode "is not available with a Priority Tier commitment"). | `READ ×1`; price `NOT STATED` |
| Data residency | `inference_geo: "us"` carries 1.1× on all token pricing categories for Claude 4.6 and later, depending on the platform; Amazon Bedrock and Google Cloud (Google managed) have independent regional pricing. | `READ ×2` (E1-001a and 2026-12-12) |
| Web search tool | "$10 USD per 1,000 searches" plus standard token costs (`READ ×1`); "A web search that fails with an error is not billed." (`READ ×2`, two verbatim reads, pricing page, tool fees section). | see cells |


---

### PROV-002 — OpenAI

**Provider Category:** External Managed Provider
**Integration Mode(s):** Direct API
**Evidence Status:** legacy `READ ×1` (`https://developers.openai.com/api/docs/pricing`, fetched 17-09-2026), pricing facts STALE (§3); cache rules re-read 2026-12-09 (see "PROV-002 caching rules" below); the base pricing page was not re-read in E1-001a but **was re-read on 2026-12-12** (see "PROV-002 current prices" below)
**Implementation Priority (for EAIOC support):** ILLUSTRATIVE — placeholder field, not an EAIOC ranking decision
**Integration Maturity:** N/A — not applicable to this document

#### MODEL-002a — gpt-5.4

| ModelProfile field | Value | Evidence |
|---|---|---|
| Input price | $2.50 / 1M tokens (legacy value, not re-read on 2026-12-09) | READ ×1, 17-09-2026, STALE (30-day rule) |
| Cached input price | $0.25 / 1M tokens (legacy value; 10% of the legacy $2.50 base). For earlier-generation models the current guide calls the cached-input rate "Model-dependent" and states no multiplier, so no multiplier is asserted here | Legacy dollar value: READ ×1, 17-09-2026, STALE (30-day rule). "Model-dependent cached-input rate" wording (pricing): READ ×2 (claim 8, second read claim-directed), 2026-12-09, WITHIN WINDOW through 2027-01-08 |
| Output price | $15.00 / 1M tokens (legacy value, not re-read on 2026-12-09) | READ ×1, 17-09-2026, STALE (30-day rule) |
| Published context limit | "<272K context length" | VERIFIED, 17-09-2026 |
| Effective context budget | Not computable from this data alone (§13) | N/A |
| Output limit | Not specified on the fetched page | SOURCE-GAP |
| Reasoning controls | `o3`/`o3-mini` rows on the same page indicate a distinct reasoning-model product line exists; standard `gpt-5.4` reasoning-control granularity not itemized | ILLUSTRATIVE/SOURCE-GAP |
| Tool/function-calling support | Supported (standard current capability) | ILLUSTRATIVE — not itemized on the pricing page |
| Structured output support | Supported (standard current capability) | ILLUSTRATIVE |
| Batch support | Yes — "Batch API halves everything" per the same fetch | READ ×1, 17-09-2026, STALE (30-day rule) (batch discount is a pricing fact) |
| Latency characteristics | Not published | SOURCE-GAP |
| Known cache constraints | For `gpt-5.4`, an earlier-generation model (the guide names `gpt-5.4`): implicit caching only; no additional cache-write charge; a model-dependent cached-input rate; retention `in_memory` or `24h` (the guide names `gpt-5.4` among models supporting extended retention); for these models the reported `cached_tokens` excludes hidden system tokens and is rounded down to a multiple of 128. This is **not** the behaviour documented for GPT-5.6 and later (PROV-002 caching rules). Do not assume identical cache economics across providers or across OpenAI model generations (§15) | No additional write charge and the model-dependent read rate for earlier models (pricing): READ ×2 (claims 4 and 8), 2026-12-09, WITHIN WINDOW through 2027-01-08. The guide naming `gpt-5.4` as supporting 24-hour retention (non-pricing): READ ×2 (claim 9), access date 2026-12-09, no freshness status. The `in_memory` retention option and the hidden-token exclusion and 128-token rounding of `cached_tokens` (non-pricing): READ ×1 (not in the second-read claim list), access date 2026-12-09, no freshness status |
| Compliance/data-residency requirements | Not stated on the pricing page | SOURCE-GAP |
| P5 capability exposure | See §8 row "OpenAI" | VERIFIED/Unknown mix |

**Provider Accessibility Model applicability:** Discovered ✓ · Accessible — deployment-dependent · Eligible — as declared above; Available/Authorized/Recommended runtime-only
**Anti-Pattern Check:** Same discipline as PROV-001 — this catalog entry is not a recommendation to route everything to the cheapest model or to the most capable or most expensive model of the family; this matrix records prices, not a capability ranking.
**Traceability:** ARCH §25; INTF-013/014 §7–8; CONV §21.1–21.3; EC-037, EC-038, EC-109, EC-110; `SCN-MODEL-001`, `SCN-PROV-001`

*(The fetched page lists 22 additional models spanning `gpt-6-astra` at $10/$50 down to `gpt-5-nano` at $0.05/$0.40, plus the `o1`/`o3`/`o3-mini` reasoning-model line at $15/$60, $2/$8, and $1.10/$4.40 respectively — all legacy `READ ×1` on 17-09-2026 from the same source and STALE under the 30-day rule (historical values, not refreshed in E1-001a). Full per-model entries are omitted here for length and follow MODEL-002a's schema and evidence tags exactly.)*

#### PROV-002 caching rules by model generation (E1-001a)

Sources and freshness: see the E1-001a read table in §3. Status is per fact: the write and read multipliers, lifetime tiers and rates in the table below are pricing and pricing-dependent facts (`READ ×2` where covered by the claim-directed second read, accessed 2026-12-09, WITHIN WINDOW through 2027-01-08); caching modes, endpoint applicability, retention values, the minimum cacheable length and the usage fields are non-pricing and carry their access date and verification status only, with no freshness status; facts outside the second-read claim lists (for example the 1,024-token minimum and the retention parameter values) are `READ ×1`. Source date Not stated. No model price is stated here; the base pricing page was not read. *(Update, E1-002B: that page was read on 2026-12-12; see "PROV-002 current prices".)*

| Model generation | Caching modes | Cache-write charge | Cache-read rate | Lifetime or retention | Minimum cacheable length |
|---|---|---|---|---|---|
| GPT-5.6 and later | Implicit and explicit (`prompt_cache_options.mode`; explicit breakpoints with `prompt_cache_breakpoint`). The guide describes these features for the Responses API | 1.25× the standard uncached input-token rate at the default 30-minute lifetime; 2.5× at the 12-hour lifetime (Responses API only). The guide says these are total write rates, "not surcharges" | 0.1× the ordinary input rate on most of these models; 0.05× on GPT-6.2 Astra, GPT-6.2 Sol, GPT-6.1 Sol and GPT-6.1 Terra; the same for both lifetimes | `prompt_cache_options.ttl`: `"30m"` (default, a 30-minute minimum) or `"12h"` (a 12-hour minimum, Responses API only) | 1,024 tokens |
| GPT-5.5 and GPT-5.5 Pro | Implicit only | "No additional cache-write charge" | "Model-dependent cached-input rate"; no multiplier stated | `prompt_cache_retention`: `24h` only | Varies by request settings |
| Other earlier models (including `gpt-5.4`) | Implicit only | "No additional cache-write charge" | "Model-dependent cached-input rate"; no multiplier stated | `prompt_cache_retention`: `in_memory` or `24h` by model | Varies by request settings |

**Applicability limits.**

- The write rates are stated for "Responses API models that support `prompt_cache_options`". The guide gives no full list of those models, and it does not state the Chat Completions behaviour of the GPT-5.6-and-later features.
- The matrix identities `gpt-5.6-luna` and `gpt-6-astra` are not demonstrated to map to the guide's "GPT-5.6 and later" support or to "GPT-6.2 Astra". No cache-write price and no 0.05× read exception is applied to either (see "Unresolved items recorded by E1-001a" below). `gpt-5.4` is applied to the earlier-generation row because the guide names it. *(Update, E1-002B, 2026-12-12: the pricing page now publishes 30-minute and 12-hour write columns for `gpt-5.6-luna` and `gpt-6-astra` (see "PROV-002 current prices"); their mapping to the guide's "GPT-5.6 and later" statements remains `INFERRED`, so the sentence above records E1-001a and is not current for the write columns.)*
- Defaults and the maximum retention depend on organization settings such as Zero Data Retention; caches are not shared across organizations or across regional processing boundaries.
- **Cache controls and lifecycle (non-pricing; `READ ×1`, 2026-12-15).** The GPT-5.6-and-later minimum is counted in "visible input tokens" (hidden system tokens do not count). For GPT-5.6 and later, up to four cache writes per request. A `prompt_cache_key` does "not pin requests to a machine or guarantee a cache hit." "Manual cache clearing is not currently available." For earlier models, supported `prompt_cache_retention` values depend on the model: `in_memory` typically lasts about 5 to 10 minutes of inactivity, up to 1 hour, and `24h` typically about 30 minutes, up to 24 hours.

**Usage fields (OpenAI, GPT-5.6 and later, Responses API).** *(non-pricing facts: access date 2026-12-09, no freshness status. `READ ×2`, claim-directed second read, for `cached_tokens` excluding writes and the `cache_write_tokens_details` fields (claims 5 and 6). The second read confirmed that the guide does not state `input_tokens` inclusion in prose (claim 7, `NOT STATED`); the inclusion is implied by the worked example and is not a read fact.)*

- `usage.input_tokens_details.cached_tokens`: billed reads. It **excludes** tokens charged as writes, including upgrades from 30-minute to 12-hour coverage.
- `usage.input_tokens_details.cache_write_tokens`: total writes.
- `usage.input_tokens_details.cache_write_tokens_details`: `ttl_30m_tokens` and `ttl_12h_tokens`, which do not overlap and sum to `cache_write_tokens`; both are returned, including when one is zero.
- The guide's worked example and helper code compute ordinary input as `input_tokens − cached_tokens − cache_write_tokens`, and warn not to add `cache_write_tokens` again after counting its two components. **The guide does not state in prose that `input_tokens` includes cached and cache-write tokens; that inclusion is implied by the example, not declared.**

Not read in E1-001a: the OpenAI base pricing page, model pages, and any Azure source.

#### Unresolved items recorded by E1-001a (no gap identifier assigned)

1. **OpenAI model-name mapping.** The matrix identities `gpt-6-astra` and `gpt-5.6-luna` are not demonstrated to map to the guide's "GPT-5.6 and later" feature support or to "GPT-6.2 Astra". No cache-write price and no 0.05× read exception is applied to either. Resolving it needs OpenAI's model and pricing pages, which E1-001a did not read. *(Update, E1-002B: the pricing page was read on 2026-12-12 and shows write columns for both identities; the mapping to the guide's statements stays `INFERRED`; see "PROV-002 current prices".)*
2. **Tiered cache pricing and the `ModelProfile` cache fields.** `interfaces.md` §8.1 carries one `cache_write_price_per_1k`, one `cached_input_price_per_1k` and one `cache_ttl_seconds` per profile, and the usage types carry one `cache_write_tokens` and overlapping read fields. This matrix now records several write tiers and lifetimes and model-dependent read multipliers for both providers. No document defines how those values map onto the `ModelProfile` cache fields, so the matrix data cannot be copied into a profile without a contract decision outside this document. This document changes no interface, defines no mapping, and registers no follow-up work.
3. **Facts not read.** Amazon Bedrock, Google Cloud and Microsoft Foundry cache pricing and usage-field names; all Azure sources; the OpenAI base pricing page; per-model dollar prices (including any 1-hour Anthropic write price); and every Gemini or other-provider fact. *(Update, E1-002B, 2026-12-12: the OpenAI base pricing page, the Anthropic per-model prices and the Gemini Developer API were read; see §3, §12 and §15. Vertex AI, Amazon Bedrock, Google Cloud-hosted models, Microsoft Foundry and all Azure sources remain not read.)*
4. **Downstream citations.** Other documents may still quote this matrix's earlier wording ("VERIFIED, 17-09-2026" tags or the single-cached-input-rate description). They were not edited by E1-001a, which was limited to this file. The E4B revision note at the top records the later, separately authorized pointer corrections to `inference-optimization.md` (the Anthropic and OpenAI cache-exposure cells and the Batch API discount references) and `cache-strategy.md` (one tag-vocabulary reference); other quoted wording, such as the Azure deployment-fact tags, was not changed.



#### PROV-002 current prices and processing tiers (E1-002B / E1-003B, accessed 2026-12-12)

Sources and read coverage: see §3 (`developers.openai.com/api/docs/pricing`, read in full). Unit: "Prices per 1M tokens" (USD). Short context means the page's short-context columns (for `gpt-5.4`, "<272K context length"). Source effective date: `Not stated`. Status: input, cached-input and output prices are `READ ×2` (claim-directed second read) for `gpt-6-astra` on the Standard, Batch, Fast and Ultrafast tabs, for `gpt-5.6-luna` on the Standard tab and for the `gpt-5.4` Flex row; they are `READ ×1` for every other row, including `gpt-5.4` Standard and `gpt-6-astra` Flex (the latter equals its Batch row, `DERIVED` from the Flex pricing rule and the Batch row). Every 30-minute and 12-hour write value, including a "-" cell, is `READ ×1`; the values are `DERIVED`-consistent with 1.25× and 2.5× (below). No difference between reads was found. Pricing facts are `WITHIN WINDOW` through 2027-01-11 inclusive and `STALE` from 2027-01-12. The legacy lines of MODEL-002a are history; the legacy values for `gpt-5.4`, `gpt-5.6-luna` and `gpt-6-astra` equal the Standard rows below. "-" means the page shows a dash in that column (no write column for that row).

| Tier (page tab) | Model | Input | Cached input | Output | 30-min write | 12-h write |
|---|---|---|---|---|---|---|
| Standard | `gpt-5.4` | 2.50 | 0.25 | 15.00 | - | - |
| Standard | `gpt-5.6-luna` | 0.20 | 0.02 | 1.20 | 0.25 | 0.50 |
| Standard | `gpt-6-astra` | 10.00 | 1.00 | 50.00 | 12.50 | 25.00 |
| Batch | `gpt-5.4` | 1.25 | 0.13 | 7.50 | - | - |
| Batch | `gpt-5.6-luna` | 0.10 | 0.01 | 0.60 | 0.125 | 0.25 |
| Batch | `gpt-6-astra` | 5.00 | 0.50 | 25.00 | 6.25 | 12.50 |
| Flex (sub-table of the Batch section) | `gpt-5.4`, `gpt-5.6-luna`, `gpt-6-astra` | same as the Batch rows | same | same | same | same |
| Fast (formerly Priority) | `gpt-5.4` | 5.00 | 0.50 | 30.00 | - | - |
| Fast (formerly Priority) | `gpt-5.6-luna` | 0.40 | 0.04 | 2.40 | 0.50 | 1.00 |
| Fast (formerly Priority) | `gpt-6-astra` | 20.00 | 2.00 | 100.00 | 25.00 | 50.00 |
| Ultrafast | `gpt-6-astra` | 60.00 | 6.00 | 300.00 | 75.00 | 150.00 |

- **Long context (Standard tab, the page's "Long context" columns).** The page labels `gpt-5.4` "<272K context length"; below the Ultrafast tab's table the page states "Short context: ≤272K input tokens. Long context: >272K input tokens." (`READ ×1`); applying that threshold to the other tabs, including the `gpt-5.6-luna` and `gpt-6-astra` Standard rows, is `INFERRED`. Standard tab, `gpt-5.4`: input 5.00, cached 0.50, output 22.50 (`READ ×1`). `gpt-5.6-luna`: 0.40, 0.04, 1.80 (writes 0.50 and 1.00) and `gpt-6-astra`: 20.00, 2.00, 75.00 (writes 25.00 and 50.00), all `READ ×1` (no claim list covered long-context prices). `gpt-5.4` and `gpt-5.6-luna` are not listed on the Ultrafast tab (the page shows the tab's models only). The other tabs publish their own long-context rates; a short-context tier rate is not to be applied to a long-context request. Long-context input / cached input / output (30-min write, 12-h write), all `READ ×1`: Batch and Flex `gpt-5.4` 2.50 / 0.25 / 11.25; Batch and Flex `gpt-5.6-luna` 0.20 / 0.02 / 0.90 (0.25, 0.50); Batch and Flex `gpt-6-astra` 10.00 / 1.00 / 37.50 (12.50, 25.00); Fast `gpt-5.6-luna` 0.80 / 0.08 / 3.60 (1.00, 2.00); Fast `gpt-6-astra` 40.00 / 4.00 / 150.00 (50.00, 100.00); Fast `gpt-5.4` shows "-" (no long-context price listed); Ultrafast `gpt-6-astra` 120.00 / 12.00 / 450.00 (150.00, 300.00).
- **Derived consistency checks (`DERIVED`, not provider statements).** The `gpt-5.6-luna` write columns equal 1.25× and 2.5× of its $0.20 input rate; the `gpt-6-astra` write columns equal 1.25× and 2.5× of $10.00; the `gpt-6-astra` cached input $1.00 equals 0.1× of $10.00. Each of these matches the caching guide's rates for "GPT-5.6 and later" (0.1× read on most such models; 0.05× on GPT-6.3 Astra, GPT-6.2 Astra, GPT-6.2 Sol, GPT-6.1 Sol and GPT-6.1 Terra, a list that does not name `gpt-6-astra`; it adds GPT-6.3 Astra to the list recorded on 2026-12-09). That the matrix identities `gpt-5.6-luna` and `gpt-6-astra` fall under the guide's "GPT-5.6 and later" statements is **`INFERRED`** from the pricing page's write columns and identical model identifiers; the guide does not name either identity, and the E1-001a unresolved item 1 above ("Unresolved items recorded by E1-001a") is not closed by this revision.
- **Batch API.** "50% cost discount compared to synchronous APIs"; "For now, the completion window can only be set to `24h`" (`READ ×2`). Endpoints, 50,000 requests and 200 MB per batch, output file retention: `READ ×1`. For GPT-6.3 Astra, GPT-6.2 Astra and GPT-6.2 Sol the Batch rates "apply only to the Batch API"; those models do not support Flex (`READ ×1`).
- **Flex processing.** "Tokens are priced at Batch API rates"; requested with `service_tier: "flex"`; "Flex is unavailable on GPT-6.2 Astra and GPT-6.2 Sol, and we won't be adding it to future models"; the pricing page also excludes GPT-6.3 Astra; the guide describes Flex as winding down its beta, retirement date `NOT STATED`; a `429 Resource Unavailable` is "not charged" (`READ ×2` for Batch-rate pricing, the GPT-6.2 Astra and Sol exclusion and the uncharged 429; `READ ×1` for the request parameter, the GPT-6.3 Astra exclusion and the beta wind-down); "slower response times and occasional resource unavailability" and a 10-minute default SDK timeout (`READ ×1`).
- **Fast mode (renamed from Priority processing on 2026-07-30).** Requested with `service_tier: "fast"` or `"priority"`; for GPT-5.6 Sol the page states "Fast mode costs twice the corresponding Standard rate" (`READ ×2`, stated for that model only; the rows above show 2× only as a `DERIVED` observation for the models listed). The response `service_tier` is `priority` whichever value was requested (the priority-processing guide scopes this to GPT-5.6 and earlier models; the chat reference states it without a model scope); the chat reference lists the request values `auto`, `default`, `flex`, `scale`, `priority`, `fast` (the `service_tier` statements in this sentence and the one before it are `READ ×1`). The guide says some Fast requests "may" be downgraded to standard speed and charged standard rates, with `service_tier: "default"` in the response (`READ ×1`). Fine-tuned models and embeddings are not supported (`READ ×1`). Scale Tier is described as separate from Fast mode; Scale Tier pricing and terms: `NOT STATED` (not read).
- **Ultrafast.** Requested with `service_tier: "ultrafast"` on the models the guide lists; "Promotional Ultrafast pricing for GPT-6.2 Astra and Sol ends February 28, 2027 (Pacific time). Starting March 1, Ultrafast costs 6× the Standard rate for these models" (`READ ×1`; the quoted sentences name GPT-6.2 Astra and Sol). Whether this promotion applies to the `gpt-6-astra` row is `NOT STATED`, because the identity mapping is unresolved (E1-001a). `DERIVED` observation only: the row's $60 input and $300 output equal 6× its Standard rates. The pricing page also lists `gpt-6.2-astra` as a separate row with different prices (`READ ×1`); that does not by itself settle which row the guide's "GPT-6.2 Astra" statements cover.
- **Background mode windows (`READ ×1`).** `background_options.completion_window`: "soonest" (no discount), "2h" (30% below Standard) and "8h" (40% below Standard); discounted windows require Standard processing and are in public beta on GPT-6.3 Astra, GPT-6.2 Astra, GPT-6.2 Sol, GPT-6.1 Terra and GPT-6 Luna; none of the three matrix identities is named on that list (the identity mapping is unresolved, E1-001a).
- **Background mode lifecycle and data (Responses API; non-pricing; `READ ×1`, 2026-12-15).** Started with `background: true`; polled with `GET /v1/responses/{id}` while the status is `queued` or `in_progress`; cancelled with `POST /v1/responses/{id}/cancel` (idempotent). Streaming is available only on the default `soonest` window. "Background mode temporarily stores response data even when you set store to false or use Zero Data Retention." For the default window the data-controls page says response data is stored "for roughly 10 minutes"; the page's general Responses rule is "at least 30 days", "Except as noted below". The `store=true` rule appears only inside a passage that opens "For projects using Modified Abuse Monitoring, including enhanced Modified Abuse Monitoring", which says that with the default completion window background responses follow the standard retention period "only if you explicitly set `store=true`" and that omitting `store` or setting it to `false` deletes the response after the temporary retention period; whether the same `store=true` behaviour applies to projects without Modified Abuse Monitoring (and not under Zero Data Retention) is `NOT STATED`, and the `2h` and `8h` windows' retention under `store=true` is `NOT STATED`. Under Zero Data Retention, "the `store` parameter will always be treated as `false`, even if the request attempts to set the value to `true`." The guide directs independent requests submitted together to the Batch API (matrix reading: background mode is not batch processing). Whether Anthropic or the Gemini API offers a background mode was not checked (only their caching pages were read, which describe none): `NOT VERIFIED`.
- **Regional processing.** The pricing page states a 10% uplift for models released on or after 2026-03-05 (`READ ×1`); the matrix does not apply it to any row.


---

### PROV-003 — Azure OpenAI Service

**Provider Category:** Enterprise AI Gateway
**Integration Mode(s):** Enterprise Gateway
**Evidence Status:** PARTIAL — deployment/region facts VERIFIED (`https://azure.microsoft.com/en-us/pricing/details/cognitive-services/openai-service/`, fetched 17-09-2026); numeric pricing SOURCE-GAP (`SOURCE-GAP-PROVMTX-04`)
**Implementation Priority (for EAIOC support):** ILLUSTRATIVE placeholder
**Integration Maturity:** N/A

**Deployment characteristics (legacy `READ ×1`, 17-09-2026; the Batch API discount below is a pricing fact and STALE under the 30-day rule):**
- Re-exposes OpenAI-family models through a Microsoft-managed enterprise surface — "built-in data privacy, regional/area/global flexibility, and seamless integration into the Azure ecosystem" per the provider's own framing.
- Three deployment types: **Global** (Global SKU), **Data Zone** (EU or US), **Regional** (up to 27 regions) — directly relevant to §18 Data Governance's residency dimension.
- Three pricing models: **Standard (on-demand)** per-token, **Provisioned (PTUs)** reserved-throughput, **Batch API** (50% discount, "available globally and select regions").

**ModelProfile note:** at fetch time, the official pricing page displayed placeholder pricing cells ("prices currently in processing for publishing") for every model/deployment combination — no numeric input/output/cache price could be VERIFIED. Do not substitute the direct-OpenAI-API figures from PROV-002 for Azure OpenAI Service pricing; Microsoft's own documentation states these are governed by separate, not-yet-published rates. Cache-pricing behaviour that Azure would inherit from an OpenAI model depends on model generation (PROV-002 caching rules) and is not verified for Azure; no Azure source was read in E1-001a.

**Provider Accessibility Model applicability:** Discovered ✓ · Accessible — depends on an existing Azure/tenant agreement, never assumed (§20 of the generation prompt) · Eligible — depends on which underlying OpenAI-family model is deployed; Available/Authorized/Recommended runtime-only
**Anti-Pattern Check:** This entry must not be read as implying EAIOC has an existing Azure subscription or credentials — provider access is never assumed (§20 of the generation prompt)
**Data Governance relevance:** the Data-Zone/Regional deployment options are the clearest VERIFIED residency-control mechanism in this matrix — directly useful to a compliance-driven routing constraint (§18), independent of pricing
**Traceability:** ARCH §25; CONV §21; `SCN-PROV-001` (enterprise gateway routing behaves identically to direct provider access — this entry is the concrete instance that scenario is written against), `SCN-PROV-002` (organization prohibits direct external provider access — Azure OpenAI Service is a documented mitigation pattern for exactly that case)


### Gemini Developer API — illustrative entry added by E1-002B (this revision assigns no `PROV-NNN` identifier)

**Provider Category:** External Managed Provider
**Integration Mode(s):** Direct API (Gemini Developer API, `generateContent`; some features are Interactions API only, stated per row)
**Evidence Status:** read on 2026-12-12 from the official Gemini Developer API pages (§3); pricing facts `WITHIN WINDOW` through 2027-01-11 inclusive and `STALE` from 2027-01-12, **except** where a stated end date applies (below); other statuses per row
**Implementation Priority (for EAIOC support):** ILLUSTRATIVE — placeholder field, not an EAIOC ranking decision; the Product Owner approved including this entry as an illustration on 2026-12-12 (session text)
**Integration Maturity:** N/A — not applicable to this document
**Scope:** the **Gemini Developer API only** (the Product Owner's name for the surface covered by the Google "Gemini API" / "AI Studio" documentation read for this entry; those pages do not use the label and do not say whether they apply to Vertex AI). **Vertex AI is `NOT ASSESSED` / `NOT VERIFIED`**: nothing in this entry (prices, caching, batch, tiers, usage fields, failure billing, model availability) is applied to Vertex AI. Other Google models and products are not recorded.

**Prices (USD per 1M tokens, "Paid Tier" columns; output includes thinking tokens, as the page labels it).** Models recorded: `gemini-4-hydrogen`, `gemini-4-carbon`, `gemini-3.8-flash`. The page lists many more models (Gemini 4 Neon and Argon, other Gemini 3.x, 2.5, audio, image and other products); they are not recorded. Gemini 4 Argon is marked deprecated; the page says that effective 2026-12-15 requests route to Gemini 4 Carbon at Carbon rates.

| Model | Tier | Input | Output | Context caching (cached-read) price | Storage price | Status |
|---|---|---|---|---|---|---|
| `gemini-4-hydrogen` | Standard | 1.50 | 7.50 | 0.075 | none listed ("Implicit caching only (explicit caching is not supported)") | `READ ×2` |
| `gemini-4-hydrogen` | Batch | 0.75 | 3.75 | 0.0375 | none listed | input and output `READ ×2`; caching `READ ×1` |
| `gemini-4-hydrogen` | Flex | 0.75 | 3.75 | 0.0375 | none listed | input and output `READ ×2`; caching `READ ×1` |
| `gemini-4-hydrogen` | Priority | 2.70 | 13.50 | 0.135 | none listed | input and output `READ ×2`; caching `READ ×1` |
| `gemini-4-carbon` | Standard | 4.00 | 20.00 | 0.20 | none listed | `READ ×2` |
| `gemini-4-carbon` | Batch | 2.00 | 10.00 | 0.10 | none listed | input and output `READ ×2`; caching `READ ×1` |
| `gemini-4-carbon` | Flex | 2.00 | 10.00 | 0.10 | none listed | `READ ×1` |
| `gemini-4-carbon` | Priority | 7.20 | 36.00 | 0.36 | none listed | input and output `READ ×2`; caching `READ ×1` |
| `gemini-3.8-flash` | Standard | 0.75 through 2026-12-31; 1.50 starting 2027-01-01 | 3.75 through 2026-12-31; 7.50 starting 2027-01-01 | 0.075 through 2026-12-31; 0.15 starting 2027-01-01 | $0.50 per 1,000,000 tokens per hour through 2026-12-31; $1.00 starting 2027-01-01 | `READ ×2` |
| `gemini-3.8-flash` | Batch and Flex | 0.375 then 0.75 | 1.875 then 3.75 | 0.0375 then 0.075 | same storage lines | caching and storage `READ ×2`; input and output `READ ×1` |
| `gemini-3.8-flash` | Priority | 1.35 then 2.70 | 6.75 then 13.50 | 0.135 then 0.27 | same storage lines | caching and storage `READ ×2`; input and output `READ ×1` |

- **Dated end of the `gemini-3.8-flash` prices.** The page's wording is "through December 31, 2026" for the first value and "starting January 1, 2027" for the second; reading "through" as inclusive of 2026-12-31 and "starting" as beginning 2027-01-01 is `INFERRED`. These figures therefore stop being current after 2026-12-31 even though the 30-day window runs to 2027-01-11.
- **`gemini-3.6-flash`:** the first reader reported the same figures as `gemini-3.8-flash` in every tier; no second reader covered that claim, so it is `READ ×1` and is not recorded as a row.
- **Contributor Tier (not recorded as a price row).** The pricing page also shows an invite-only private-preview "Contributor" tab for `gemini-4-hydrogen` and `gemini-4-argon` (no such tab was seen for `gemini-4-carbon`), under which content is used to improve Google's products (`READ ×1`). Its prices are not general rates and are not to be used for cost estimation here.
- **Free tier, tool and grounding prices, Gemma, audio and image prices:** not recorded here. Provisioned throughput appears only as a name on the page's Enterprise card; price `NOT STATED`.
- **Units and thresholds.** The page's prices are per 1,000,000 tokens in USD. Storage is per 1,000,000 tokens per hour. Some other Gemini models carry prompt-length thresholds (for example `gemini-3.1-pro-preview` above 200,000 tokens); the three recorded models show none in the rows read. No regional pricing was read.

**Context caching (non-pricing facts carry the access date only; the cache-write price change and storage prices are pricing facts).**

| Item | Implicit caching | Explicit caching |
|---|---|---|
| Models (documented) | "enabled by default on all Gemini 2.5 and newer models"; the table names Gemini 4 Neon, Carbon, Hydrogen and Argon, Gemini 3.8 Flash, Gemini 3.6 Flash and Gemini 3.1 Pro Preview | "Available on Gemini 3 and Gemini 2.5 models"; "Not supported on Gemini 4 models"; "currently in Beta" under `v1beta` (`READ ×2`); the pages also say there are no explicit caches on the Interactions API (`READ ×1`) |
| Management | provider-managed; no cache object | caller-managed: a cache object is created (`caches.create` / `POST .../cachedContents` with `ttl`), then referenced by `cached_content` / `cachedContent` (`READ ×1`) |
| Minimum input tokens | 4,096 for the Gemini 4 models, Gemini 3.8 Flash, 3.6 Flash and 3.1 Pro Preview (`READ ×2` for Gemini 4); the caching page's Limitations section also says 4,096 for Gemini 4 and Gemini 3 models and 2,048 for Gemini 2.5 models without saying which mode it applies to (`READ ×1`; not found on the explicit-caching page by the second reader) | "varies by model" (`READ ×2`); the number for explicit caching is `NOT STATED` |
| TTL | "best-effort" up to 24 hours in memory, no guaranteed retention window; Gemini 4 may keep evicted prefixes on SSD up to 12 hours (`READ ×1`) | default 1 hour "if not set"; "no minimum or maximum bounds on the TTL"; only `ttl` or `expire_time` can be updated; manual delete is supported; cached content cannot be retrieved or viewed (`READ ×2`) |
| Cached-read price or discount | 95% cheaper on Gemini 4 (all tiers); 90% on Gemini 3.8 Flash and 3.6 Flash; 3.1 Pro Preview 90% (Standard, Priority) and 80% (Flex, Batch) (`READ ×2` for Gemini 4; the others `READ ×1`). **Limit on Gemini 4:** "every request recomputes a trailing 2,050-token window at the standard input rate", and the full previous request is cached "only when the new turn adds at least 2,050 tokens" (`READ ×1`), so the discount never covers the whole input and a pre-call saving estimate must not assume it does | "billed at a reduced rate when included in subsequent prompts"; the rates are the pricing-page caching rows above (`READ ×2`) |
| Cache write / creation charge | "Cache writes have no surcharge today" (as of 2026-12-12). **Starting 2027-01-12, cache writes on all Gemini 4 models cost 1.25× the service tier's base input rate** (`READ ×2`); Batch jobs are not part of this change and "continue to use free implicit caching with no cache-write charges for now" (`READ ×1`); an opt-out to pay the base input rate (1.0×) by disabling new cache writes on a request, and a default minimum 5-minute TTL for the 95% read discount, were each read once (`READ ×1`). Gemini 3 and earlier: "Caching behavior and pricing do not change" | **`NOT STATED`** for explicit caching |
| Storage | "None"; "You pay no storage fees" (`READ ×2`) | "prorated storage billing" and billing factors "Cache token count", "Storage duration" and "Other factors" (`READ ×2`); the numeric storage price is on the pricing page only ($0.50, then $1.00, per 1,000,000 tokens per hour for `gemini-3.8-flash`; that the listed price is the explicit-caching storage price is `INFERRED`); rounding `NOT STATED` |
| Usage field | `usage_metadata.cached_content_token_count` (Python) / `usageMetadata.cachedContentTokenCount` (JavaScript, REST); `usage.total_cached_tokens` in Interactions API examples | the explicit page says cached token count is returned in `usage_metadata` from the create, get and list operations and in `GenerateContent` (`READ ×2`) |
| Interaction | "Implicit caching doesn't apply when a request uses an explicit cache"; "Any additional input tokens sent alongside the explicit cache are billed at the standard input rate" (`READ ×2` for the first sentence; `READ ×1` for the second) | same |

**Unreconciled statement (`CONFLICTING` as published, not resolved here).** The pricing page lists a "storage price" for `gemini-3.8-flash` in each tier, while the caching page's implicit-caching table lists a storage fee of "None" for the same model. No page says the pricing-page storage price is only for explicit caches; reading it that way is `INFERRED`.

**Batch, Flex and Priority.** Batch API: "at 50% of the standard cost"; "target turnaround time is 24 hours, but in majority of cases, it is much quicker" (`READ ×2`); jobs "running or pending for more than 48 hours" become `JOB_STATE_EXPIRED`; "currently only available with the `generateContent` API"; input file up to 2 GB through the File API and inline requests under 20 MB (`READ ×1`); the supported-model list is `NOT STATED` on the page (it defers to a Models page that was not read). Whether explicit caches can be used with the Batch API is `NOT VERIFIED` (the Batch page was not read to the end). Flex and Priority exist only as pricing-page tabs; the pages read give no separate description of their latency, availability or eligibility, so those semantics are `NOT STATED`.

**Provider Accessibility Model applicability:** Discovered ✓ · Accessible — depends on an existing Google account/billing relationship, never assumed (§20 of the generation prompt) · Eligible — not declared by this illustrative entry (no model or tier is declared eligible); Available/Authorized/Recommended runtime-only
**Anti-Pattern Check:** this catalog entry is not a recommendation to route to a Gemini model; presence here is not authorization, accessibility or a supported-provider claim.
**Traceability:** ARCH §25; INTF-013/014 §7–8; CONV §21.1–21.3; `SCN-MODEL-001`, `SCN-PROV-001`


---

## 13. Effective Context Budget (EC-124)

A provider's **published** context limit (§4, §12) is never the usable budget. `EC-124` (citing Engineering Spec §41.4 and `architecture.md` §46.2.6, the Context Integrity Gate; the Context Version Manager is §46.2.2 and `conventions.md` §22.4 is the checkpoint-conventions section, so neither of those two earlier citations carried this rule; S4-30 correction) requires the effective budget to net out system-prompt overhead, developer/policy instructions, tool/MCP schema definitions, protocol framing, conversation-history structure, and reserved output/reasoning budget. This matrix supplies only the published-limit input; the netting computation is T1.5 Context Budgeter's runtime responsibility, not this document's.

**EC-124's specific requirement this matrix must support:** when CAR fails over to a different model (e.g., PROV-001's Sonnet 5 → PROV-002's gpt-5.4 mid-cascade), the effective budget changes because the two providers' overhead profiles differ (different tool-schema token cost, different reasoning-reservation mechanics). Any admission plan computed against the prior model's effective budget must be recomputed against the new one before dispatch — this matrix's per-provider overhead-relevant facts (§8's caching-mechanism differences, §15's token-accounting differences) are exactly what that recomputation reads. This document does not perform the recomputation itself.

## 14. Cache Distinction

Two categories must never be merged:

- **Provider prompt/prefix cache** (this matrix, §4/§8/§12): a provider-exposed inference capability with its own pricing (Anthropic: a write price that depends on the lifetime tier and a read multiplier that depends on the model; OpenAI: depends on model generation — earlier models have a model-dependent cached-input rate and no additional write charge, GPT-5.6 and later add a write price by lifetime tier and a read rate, §12 — genuine accounting differences, not documentation gaps).
- **EAIOC response/semantic cache**: a control-plane mechanism with its own key schema, invalidation, poisoning defenses, and retention policy — fully out of scope here, deferred to `cache-strategy.md`.

This matrix may state provider cache support, pricing, and TTL; it must not define semantic-cache key design or invalidation mechanics.

## 15. Token Accounting

Provider token-accounting semantics are not identical:

- **Anthropic** (§12, PROV-001 caching rules): `input_tokens` **excludes** tokens read from or used to create a cache; `total_input_tokens = input_tokens + cache_creation_input_tokens + cache_read_input_tokens`; `cache_creation_input_tokens` equals the sum of the 5-minute and 1-hour creation counts. Writes are billed by lifetime tier (1.25× or 2× base input price) and reads by a model-dependent multiplier.
- **OpenAI, earlier-generation models** (including `gpt-5.4`, §12, PROV-002 caching rules): implicit caching, no additional cache-write charge, a model-dependent cached-input rate.
- **OpenAI, GPT-5.6 and later (Responses API features):** `cached_tokens` counts billed reads and excludes tokens charged as writes; `cache_write_tokens` is split into `ttl_30m_tokens` and `ttl_12h_tokens`; the guide's worked example computes ordinary input as `input_tokens − cached_tokens − cache_write_tokens`, which implies but does not state in prose that `input_tokens` includes cached and cache-write tokens. Writes cost 1.25× (30-minute) or 2.5× (12-hour) the uncached input rate.
- **The providers do not share input-token semantics (the Gemini Developer API is recorded in §15.1).** Anthropic declares that `input_tokens` excludes cached tokens; OpenAI's inclusion is implied by an example only. Applying one provider's formula to the other, or normalizing the two silently, misstates cost.

A cross-provider cost comparison that applies one accounting model to the other's pricing data will silently misstate cost. Any routing/cascade cost estimate (TECH-013/014) that reads this matrix must respect each provider's own accounting shape, not a normalized assumption invented by this document.


### 15.1 Raw usage fields and inclusion statements (E1-003B, accessed 2026-12-12)

Field names are written as the provider returns them. "Derived" means computed by EAIOC, not returned. Nothing here normalizes one provider's fields into another's, and no row is a ledger schema (the contract limits are listed in §15.6 and are unchanged).

| Provider and API | Raw field (as returned) | What the sources state about inclusion | Status |
|---|---|---|---|
| Anthropic Messages | `usage.input_tokens` | counts only the tokens after the last cache breakpoint and excludes cache-read and cache-creation tokens (E1-001a; the compaction-on-demand page says "add `cache_read_input_tokens` and `cache_creation_input_tokens` as well") | `READ ×2` (E1-001a; not re-verified verbatim on 2026-12-12, because the 2026-12-12 reads reached the prompt-caching tracking section and the Messages definition only as `SUMMARY ONLY`); the second sentence `READ ×1` |
| Anthropic Messages | `usage.cache_creation_input_tokens`, `usage.cache_read_input_tokens`, `usage.cache_creation.ephemeral_5m_input_tokens`, `usage.cache_creation.ephemeral_1h_input_tokens` | separate fields; the creation total equals the sum of the two lifetime counts (E1-001a) | `READ ×2` |
| Anthropic Messages | total input | **derived**: `input_tokens + cache_creation_input_tokens + cache_read_input_tokens` (not a returned field) | `READ ×2` (E1-001a); the Messages page's own definition is `SUMMARY ONLY` |
| Anthropic Messages | `usage.output_tokens` | "the inclusive, authoritative total used for billing"; thinking is billed as output tokens at the full thinking count even when the thinking shown is summarized or omitted ("You are billed for the full thinking process, not the thinking content visible in the response") | `READ ×2`; the quotation and the omitted-thinking case `READ ×1` |
| Anthropic Messages | `usage.output_tokens_details.thinking_tokens` | "how many of the billed output tokens were internal reasoning"; "always less than or equal to `output_tokens`"; when streaming, appears only on the final `message_delta` event | `READ ×2`; the streaming sentence `READ ×1` |
| Anthropic Messages | `usage.iterations[]` (compaction) | for on-demand compaction, "The top-level `input_tokens` and `output_tokens` are zero because no reply was generated." and "To count what a conversation consumed, sum across `usage.iterations`, not the top-level fields." | example `READ ×2`; totalling rule `READ ×1` (2026-12-15, on-demand page only; threshold compaction not re-read) |
| Anthropic Messages | `usage.server_tool_use`, `usage.service_tier` | named only in a summary of the Messages page | `SUMMARY ONLY` |
| OpenAI Responses | `usage.input_tokens`, `usage.input_tokens_details.cached_tokens`, `usage.input_tokens_details.cache_write_tokens`, `usage.input_tokens_details.cache_write_tokens_details.ttl_30m_tokens` and `.ttl_12h_tokens`, `usage.output_tokens`, `usage.output_tokens_details.reasoning_tokens`, `usage.total_tokens` (the `output_tokens_details` and `total_tokens` names come from guide examples; the reference page was truncated before `usage`) | `cached_tokens` "counts billed reads and excludes tokens charged as writes"; the two lifetime counts "do not overlap and sum to `cache_write_tokens`"; "Do not add `cache_write_tokens` again after counting its two components"; cache-write pricing "is not an additive fee"; reasoning tokens are billed as output tokens | `cached_tokens` exclusion and the two lifetime counts summing `READ ×2` (E1-001a); "not an additive fee" and reasoning billed as output `READ ×1` |
| OpenAI Responses | whether `input_tokens` includes cached and written tokens | **`NOT STATED` in prose.** The guide's worked example (`input_tokens` 12,000, `cached_tokens` 4,000, `cache_write_tokens` 7,000) says "1,000 input tokens are ordinary input: `12000 - 4000 - 7000`", and its helper subtracts both from `input_tokens`; that implies inclusion and is `INFERRED`. The Responses reference's `usage` definition was not reached | `INFERRED` |
| OpenAI Responses | whether `reasoning_tokens` is part of `output_tokens`, and what `total_tokens` includes | `NOT STATED` in prose (an example only); the token-counting page says reported output usage "includes all tokens generated by the model, not only the text visible in a response". No definition of the Responses `total_tokens` was seen: the reference `usage` definition was not reached (`NOT VERIFIED`), and the Chat Completions definition below is not applied to it | `READ ×1` |
| OpenAI Chat Completions | `usage.prompt_tokens`, `usage.completion_tokens`, `usage.total_tokens`, `usage.prompt_tokens_details.cached_tokens`, `usage.completion_tokens_details.reasoning_tokens` | one-line definitions ("Cached tokens present in the prompt"); whether `prompt_tokens` includes `cached_tokens` is `NOT STATED` in the portions read on 2026-12-12 (the later of those two readers reached only 39,889 of 74,462 characters; the 2026-12-15 read did not examine this question); `rejected_prediction_tokens` are counted for billing; `n` choices are all billed. `total_tokens` is defined as "Total number of tokens used in the request (prompt + completion)." `completion_tokens_details.reasoning_tokens` is defined as "Tokens generated by the model for reasoning."; whether it is included in `completion_tokens` is `NOT STATED` | `READ ×1` (the earlier first read of the reference page; the later re-read of that page saw the definitions only as `SUMMARY ONLY`); the `total_tokens` and `reasoning_tokens` statements `READ ×1`, verbatim, 2026-12-15 |
| Gemini Developer API `generateContent` | `usageMetadata.promptTokenCount` | "When `cached_content` is set, this is still the total effective prompt size meaning this includes the number of tokens in the cached content" | `READ ×2` |
| Gemini Developer API `generateContent` | `usageMetadata.cachedContentTokenCount` | "Number of tokens in the cached part of the prompt (the cached content)"; cached tokens are billed at the cached rate | `READ ×1` |
| Gemini Developer API `generateContent` | `usageMetadata.candidatesTokenCount` | "Total number of tokens across all the generated response candidates"; **whether it includes thinking tokens is `NOT STATED`** | `READ ×2` (definition); inclusion `NOT STATED` |
| Gemini Developer API `generateContent` | `usageMetadata.thoughtsTokenCount` | "Number of tokens of thoughts for thinking models"; output is priced "including thinking tokens" and "response pricing is the sum of output tokens and thinking tokens" | `READ ×2` |
| Gemini Developer API `generateContent` | `usageMetadata.toolUsePromptTokenCount` | "Number of tokens present in tool-use prompt(s)"; **its billing treatment is `NOT STATED`**. Separately, a pricing-page note for the Gemini 4 models, including the recorded Carbon and Hydrogen, says every token processed is counted and billed, including "internal tool system instructions and function declarations when using grounding" (`READ ×1`); it does not name this field or other tool use | `READ ×2` (definition); billing `NOT STATED` |
| Gemini Developer API `generateContent` | `usageMetadata.totalTokenCount` | "Total token count for the generation request (prompt + tool-use prompt + thoughts + response candidates)": the returned total lists thoughts and candidates as separate terms; reading `candidatesTokenCount` as excluding thoughts is `INFERRED` | `READ ×2`; the reading `INFERRED` |
| Gemini Developer API Interactions API | `usage.total_input_tokens`, `total_output_tokens`, `total_thought_tokens`, `total_cached_tokens`, `total_tool_use_tokens`, `total_tokens` | named in the tokens and thinking pages; **the pages do not map these to the `generateContent` fields** and do not state whether `total_cached_tokens` is inside `total_input_tokens` | `READ ×1` |
| Gemini Developer API `generateContent` | `usageMetadata.promptTokensDetails`, `cacheTokensDetails`, `candidatesTokensDetails`, `toolUsePromptTokensDetails` | per-modality breakdowns (arrays of `ModalityTokenCount`); how they relate to the total fields, and any per-modality billing, are `NOT STATED` in the portion read | `READ ×1` |
| OpenAI Chat Completions (modality and cache detail) | `usage.prompt_tokens_details.audio_tokens`, `.image_tokens`, `.text_tokens`, `.cache_write_tokens`; `usage.completion_tokens_details.audio_tokens`, `.text_tokens` | "Audio input tokens present in the prompt", "Image input tokens present in the prompt"; `cache_write_tokens` is "The unadjusted number of prompt tokens written to cache"; whether these are subsets of `prompt_tokens` or `completion_tokens` is `NOT STATED` in the portions read | `READ ×1` |
| OpenAI Responses and Anthropic Messages | modality-specific usage fields | none identified in the portions read; `NOT VERIFIED` | `NOT VERIFIED` |
| Vertex AI | all | `NOT ASSESSED`; no inclusion rule is copied from any entry above | `NOT VERIFIED` |

**No EAIOC-derived billable subtotal is recorded for Gemini.** Because the inclusion of thinking tokens in `candidatesTokenCount` and the billing of tool-use prompt tokens are not stated, a locally derived output or input subtotal (for example `totalTokenCount − promptTokenCount − toolUsePromptTokenCount`) would rest on an inference; keep the six returned fields and reconcile against Google's billing or usage export before treating any derived value as billed (§15.5).

### 15.2 Failure, incomplete and refused responses (E1-003B)

"Billing", "usage returned" and "same source" are separate columns: a statement about one is never read as a statement about the other. "Same source" records whether the billing statement and the usage-return statement were found on the same page; `not established` means at least one of the two was not found, not that they differ. `NOT STATED` is never read as "not billed", and absent usage is never read as zero.

| Provider and event | Billing statement | Usage-return statement | Same source | Not stated | Status |
|---|---|---|---|---|---|
| Anthropic: Message Batches request errored, canceled or expired | "You aren't billed for these requests" (batch results table); a canceled batch "might contain partial results" | not applicable to these result types | not applicable (no usage for these result types) | whether partial results of a canceled batch are billed | billing sentence `READ ×2`; partial-results wording `READ ×1` |
| OpenAI: Batch not completed in time (`expired`) | "unfinished requests within that batch are cancelled"; "You will be charged for tokens consumed from any completed requests" (Batch guide) | responses of completed requests are available in the batch output file; usage for unfinished requests: `NOT STATED` | not established | billing of unfinished requests; billing for a user-cancelled or failed batch | `READ ×1` |
| Gemini Developer API: Batch job expired (pending or running over 48 hours), failed or cancelled | `NOT STATED` in the portions read (the batch page was read to 39,945 of 82,632 characters; the billing table has no batch row) | an expired job "will not have any results to retrieve" (`READ ×1`); otherwise `NOT STATED` | not established | billing for any of these outcomes | billing `NOT STATED` |
| Anthropic: failed web search | "A web search that fails with an error is not billed" (pricing page, tool fees) | — | not established | other tool failures | `READ ×2` |
| Anthropic: `stop_reason` `max_tokens` | `NOT STATED` | `NOT STATED` (the verbatim stop-reason text has no usage or billing statement; one example shows usage on `end_turn` only) | not established | billing and usage on `max_tokens` | `NOT STATED` in the pages read (two readers) |
| Anthropic: `refusal` (HTTP 200) | "You'll be billed for the tokens generated." (structured-outputs page, invalid outputs) | `NOT STATED` | not established | usage fields on a refusal; refusal billing outside structured outputs | billing sentence `READ ×1` (2026-12-15) |
| Anthropic: API error, rate limit (429), overload (529), timeout, mid-stream error, client disconnect | `NOT STATED` (errors page: first 39,941 of 50,418 characters verbatim; tail `SUMMARY ONLY`) | errors are returned as a JSON `error` object with a `type` and `message` (`READ ×1`); usage on an error is `NOT STATED` | not established | billing for any of these | `NOT STATED` |
| Anthropic: compaction call | on demand: "The summarization call is billed and rate-limited like any other request"; when no summary is produced, "The call is still billed and reported in `usage.iterations`, with zero usage when no call could be made." | reported in `usage.iterations`; top-level counts are zero (§15.1) | same page (compaction on demand) | per-iteration rates; threshold compaction billing (page not re-read) | billing sentences `READ ×1` (2026-12-15); example `READ ×2` |
| OpenAI: Responses `incomplete` at `max_output_tokens` | "you could incur costs for input and reasoning tokens without receiving a visible response" (reasoning guide) | whether usage is returned: `NOT STATED`; `incomplete_details.reason` values: `max_output_tokens`, `max_messages`, `content_filter`, `steered`, `reasoning_deadline_exceeded` (Responses reference; `READ ×1`, page accessed in two reader sessions, not in the second-read claim list) | not established | usage object on incomplete; the response `status` enum (not reached) | cost sentence `READ ×1` |
| OpenAI: Chat Completions output-limit truncation (`finish_reason` `length`, "if the maximum number of tokens specified in the request was reached") | `NOT STATED` | `NOT STATED` | not established | billing and usage for this case; the Responses `incomplete` row above is a different API and is not applied here | finish-reason definition `READ ×1` (2026-12-15); billing `NOT STATED` in the Chat reference and the reasoning guide (both read in full by one reader on 2026-12-15) |
| OpenAI: Flex `429 Resource Unavailable` | "You will not be charged when this occurs" | — | not established | other Flex failures | `READ ×2` |
| OpenAI: interrupted stream | `NOT STATED` | "If the stream is interrupted, you may not receive the final usage chunk which contains the total token usage" (`stream_options.include_usage`, Chat reference) | not established | billing of the generated tokens | `READ ×1` (page accessed in two reader sessions; not in the second-read claim list) |
| OpenAI: refusal, error, cancelled or failed background response | `NOT STATED` | `NOT STATED` | not established | both | `NOT STATED` |
| OpenAI: HTTP 4xx or 5xx, rate limit outside Flex, rejection before processing, client cancellation of an ordinary request, non-background refusal | `NOT VERIFIED` (no OpenAI error-code page was read) | `NOT VERIFIED` | not established | billing and usage for each | `NOT VERIFIED` |
| Gemini Developer API: HTTP 4xx or 5xx | input and output "Not billed" (the table row reads "request still counts against quota") | `NOT STATED` | not established | whether any usage is returned with an error response | `READ ×2` (billing) |
| Gemini Developer API: HTTP 200, prompt blocked (`promptFeedback.blockReason`, no candidates) | "Not billed" for input, output and thinking | "On HTTP 200 responses with unbilled input, the API can still populate `usageMetadata`, including `promptTokenCount`"; "The response does not include a field showing that input tokens had no charge" | same page (Billing) | — | `READ ×2` |
| Gemini Developer API: HTTP 200 `finishReason: SAFETY` | input "Billed (cached tokens use the cached rate)"; output and thinking "Not billed (or only earlier streamed chunks)" | `NOT STATED` (the page's `usageMetadata` note covers only HTTP 200 responses with unbilled input; `SAFETY` bills input) | not established | usage returned | `READ ×2` (billing) |
| Gemini Developer API: HTTP 200 with another non-standard `finishReason` (any value other than `STOP`, `MAX_TOKENS`, `CONTINUATION`, `SAFETY`) | unary response or first streamed chunk: not billed; after earlier streamed chunks: input billed and output only for the earlier chunks | unary or first-chunk case (unbilled input): as for a blocked prompt; after earlier streamed chunks: `NOT STATED` | same page (Billing) for the unbilled-input case; otherwise not established | usage returned after earlier streamed chunks | `READ ×2` (billing) |
| Gemini Developer API: canceled stream | before the first chunk: not billed; after one or more chunks: input "May be billed", output and thinking "May be billed up to the last delivered chunk"; "On a stopped stream, you pay for `candidatesTokenCount` and `thoughtsTokenCount` from chunks delivered before the cutoff. You don't pay for tokens in the final stopped chunk."; when input is paid, `cachedContentTokenCount` "keeps the cached input rate" | — | not established | which chunk-level usage is returned | billing table `READ ×2`; the stopped-stream quotations `READ ×1` |
| Gemini Developer API: `finishReason: MAX_TOKENS` | **no row in the billing table: `NOT STATED`**. The thinking page (Interactions API examples) says that on reaching `max_output_tokens` the model stops with status "incomplete" and returns truncated or empty output "while still billing for any thinking tokens generated"; it does not say this applies to `generateContent` | `NOT STATED` | not established | billing and usage on `MAX_TOKENS` for `generateContent` | absence `READ ×2`; Interactions statement `READ ×1` |
| Vertex AI: any event | `NOT ASSESSED`; the Gemini billing pages read do not name Vertex AI and do not say the table applies to it | — | `NOT ASSESSED` | — | `NOT VERIFIED` |

### 15.3 Structured outputs and schema overhead (E1-003B)

Statements below marked 2026-12-15 are `READ ×1`. A schema-constrained response is not a guarantee of a usable one: each provider qualifies it differently.

| | Anthropic | OpenAI | Gemini API structured-outputs page (Interactions API examples; `generateContent` not read for this) |
|---|---|---|---|
| Request form (2026-12-15) | `output_config.format` (`json_schema`); strict tool use with `strict: true` | Responses `text.format`; Chat Completions `response_format`; Structured Outputs is turned on with `type: "json_schema"` and `strict: true` | `response_format` (Interactions API) |
| Stated scope of the guarantee (2026-12-15) | "guarantee schema-compliant responses"; "in most cases", with exceptions below. Grammars apply to direct output, not tool use calls, tool results or thinking | "constrains completed, non-refusal model output to your supplied JSON Schema" | responses "adhere to a provided JSON Schema"; a supported subset only |
| Refusal (2026-12-15) | 200 with `stop_reason: "refusal"`; "The output might not match your schema" | a `refusal` field; need not follow the schema | `NOT STATED` |
| Truncation (2026-12-15) | `stop_reason: "max_tokens"`: "might be incomplete and not match your schema" | Responses: `incomplete` (for example `max_output_tokens`); Chat Completions: see §15.2 | `NOT STATED` |
| Values and unsupported schema (2026-12-15) | `enum`/`const` string capitalization not guaranteed | "Structured Outputs can still contain mistakes."; an unsupported schema with `strict: true` returns an error | "always validate values in your application"; the unenforced constraint keywords (`minLength`, `maxLength`, `minProperties`, `maxProperties`, `uniqueItems`, `contains`, `minContains`, `maxContains`) are stripped and ignored "rather than returning an error" |

- **JSON mode is not schema adherence (OpenAI, 2026-12-15):** "While both ensure valid JSON is produced, only Structured Outputs ensure schema adherence."
- **Anthropic overhead (2026-12-15):** "Claude automatically receives an additional system prompt explaining the expected output format."; "Your input token count is slightly higher."; "The injected prompt costs you tokens like any other system prompt." This is in tension with the token-counting page, which says token counts "might include tokens added automatically by Anthropic for system optimizations. You are not billed for system-added tokens" (`READ ×1`, 2026-12-12); the pages do not say whether these are the same tokens. The thinking-steering page separately says that enabling thinking makes the API include "a specialized system prompt" (verbatim), without a token count.
- **Anthropic caching (2026-12-15):** "Changing the `output_config.format` parameter invalidates any prompt cache for that conversation thread." Compiled grammars are cached "for 24 hours from last use"; "Only the JSON schema is cached, for up to 24 hours since last use."
- **OpenAI:** the cost of a `text.format` schema in tokens is **`NOT STATED`**. The guide says the first request with a schema has additional latency while the schema is processed (`READ ×1`). The token-counting page says "Tools and schemas add tokens that are hard to count locally" and that tool definitions add tokens; it does not say whether "schemas" includes the response format (`READ ×1`).
- **Gemini Developer API:** schema or response-schema token overhead is **`NOT STATED`**. The tokens page says system instructions and tools "are counted as part of the input tokens" and says nothing about a response schema (`READ ×1`).
- **No provider's behaviour is generalized to another.** This matrix's reading (proposed, not a provider statement or a contract requirement): an adapter should check refusal and truncation before parsing, and validate values after parsing.

### 15.4 Context editing, compaction and conversation state (E1-003B)

These are different mechanisms and this matrix does not treat them as interchangeable: clearing content by rule, summarizing on request, server-side compaction, chaining stored responses, and provider prompt caching.

- **Anthropic context editing (beta, `context-management-2025-06-27`):** clears selected history by rule. Tool-result clearing removes the oldest results first and replaces each with placeholder text: "By default, only tool results are cleared." and `clear_tool_inputs` also clears tool calls. `clear_thinking_20251015` manages earlier thinking blocks; without it "the default varies by model class" (older Opus, Sonnet and Haiku models keep thinking only for the turn in progress) (2026-12-15, `READ ×1`). "You'll incur cache write costs each time content is cleared" (`READ ×2`); clearing tool results or thinking invalidates cached prefixes (`READ ×1`). The page names `applied_edits` with `cleared_input_tokens`; no other billing or totalling rule for edits was seen (2026-12-15, `READ ×1`).
- **Anthropic on-demand compaction (beta on select models, `compact-2026-09-04`):** `compaction: {"type": "summarize"}` returns a summary block and "the summarized messages are removed". "Images, documents, `container_upload` blocks, and fetched URLs inside the summarized messages are gone". The same `system` and `tools` are to be sent; optional `instructions` replace the default prompt. Sending the block back adds no compaction cost. "You can't combine `compaction` with `context_management` on one request." (2026-12-15, `READ ×1`). Billing and totalling: §15.1, §15.2.
- **Anthropic threshold compaction:** a `context_management` edit (`compact_20260112`) (`READ ×1`; its page was not re-read on 2026-12-15).
- **OpenAI server-side compaction:** set with `context_management` and `compact_threshold`; it runs when the rendered token count crosses the threshold. The compaction item is encrypted and "opaque and not intended to be human-interpretable". A standalone `POST /v1/responses/compact` is "fully stateless and ZDR-friendly", its input "must still fit within your model's context window.", and its returned window "can also include retained items from the previous window." **Billing treatment `NOT STATED`** on the compaction page (2026-12-15, `READ ×1`).
- **OpenAI conversation state:** with `previous_response_id`, "all previous input tokens for responses in the chain are billed as input tokens" (`READ ×1`). Matrix reading: chaining is not compaction and does not by itself reduce billed input.
- **Gemini Developer API:** compaction is `NOT STATED`; the long-context page says "The primary optimization for long-context workloads is context caching" (`READ ×1`).

### 15.5 Proposed EAIOC accounting rules (PROPOSED interpretation; not provider facts, not provider guarantees, not approved schema semantics)

These rules are this matrix's proposal for interpreting provider usage responses. They are not part of any interface contract and do not change one, and they add no field. Inside today's contracts a value that cannot be measured keeps the existing handling (the ledger's `verified = false` and the HD-4 nullable members, `interfaces.md` §28.1; plan §18.14.10 item 9: unknown is never zero); this section does not decide how any contract represents UNKNOWN for `LLMUsage`.

1. Preserve raw provider usage fields exactly as returned.
2. Never normalize totals across providers without a provider-specific inclusion rule (§15.1); where the rule is `NOT STATED` or `INFERRED`, keep the raw fields and mark the derived value unconfirmed.
3. Separate uncached input, cache read, cache write (by lifetime where the provider exposes it), output, reasoning or thinking, and tool-use prompt tokens where the provider returns them.
4. Declare, for each field, which provider-reported total includes it; never add fields because their names sound complementary (for example OpenAI `cache_write_tokens` after its two lifetime components, or Anthropic compaction iterations on top of top-level usage without a confirmed rule).
5. Preserve any usage returned for an incomplete, refused or truncated response, and record it as returned.
6. Missing usage means `UNKNOWN` or incomplete, never zero; a failure whose billing is `NOT STATED` stays `UNKNOWN`, never "not billed".
7. Keep price rules separate from usage capture, and apply them with the effective date and any stated end date.
8. Associate each cost fact with provider, model, API surface, processing tier (standard, batch, flex, fast or priority, ultrafast, background; the names are provider-scoped and are not equivalent across providers), region or residency modifier, and effective date where the provider distinguishes them.
9. Keep EAIOC's own overhead separate from provider cost.
10. Reconcile with provider billing or usage exports where API usage fields alone do not establish the final charge.
11. Keep provider-reported totals distinct from EAIOC-derived totals.
12. Do not infer billing treatment from a success or failure status alone.

### 15.6 Contract limitations noted and not changed by this revision

The read-only E1-002 / E1-003 / E1-011A assessment compared this section with the live contracts. Recorded here as observations only; **this revision changes no interface, schema or ledger, and E1-001b remains open and unauthorized:** `LLMUsage` and `LLMInvocationResult` do not state input or output inclusion semantics; `cached_input_tokens` (in `LLMUsage`) and `cache_read_tokens` / `cache_write_tokens` (in `LLMInvocationResult`) are distinct fields with no stated canonical relationship; `cache_write_tokens` is one scalar, and the ledger holds cache-write and cache-read event counts (HD-1) but no cache-write token quantity (its `cache` group also has `cacheable_tokens` and `reused_tokens`, neither of which is a cache-write quantity); `ModelProfile` carries one scalar `cache_write_price_per_1k` and `batch_input_discount` covers input only, with no field for processing-tier, prompt-length-threshold or storage prices; there is no tool-use prompt-token field and no billed / not-billed / unknown state for failures; `LLMInvocationResult.estimated_cost` is a non-nullable float, while among the ledger's canonical §27.1 members only `model.reasoning_tokens` and `cost.tool` are nullable (HD-4). Whether any additive change is wanted is a future Product Owner decision; none is made or registered here.


## 16. Cascade Data (illustrative — not a production mandate)

No authoritative EAIOC source document defines an actual production cascade membership or order. The following is an **ILLUSTRATIVE, non-normative example** demonstrating the data shape TECH-013/TECH-014 would consume, built from PROV-001/002/003 above:

```text
ILLUSTRATIVE cascade example (not an EAIOC-mandated configuration):
  primary:   PROV-001 / Claude Sonnet 5      (cost tier: mid; capability: general)
  fallback1: PROV-002 / gpt-5.4               (cost tier: mid; capability parity: comparable context/tool support, per §12 — NOT independently benchmarked)
  fallback2: PROV-003 / Azure OpenAI Service   (enterprise-gateway path; use when direct external
             (re-exposing an OpenAI model)      provider access is policy-prohibited — SCN-PROV-002)
```

Every fallback step in a real cascade must independently satisfy authorization (EC-110) — this illustrative ordering asserts nothing about any tenant's actual authorization state.

## 17. Anti-Pattern Checks (this document's role in preventing them)

Per `conventions.md` §24.1–24.3, this matrix's existence is what makes the following anti-patterns avoidable — and populating it incorrectly would itself enable the anti-pattern it exists to prevent:

1. Always using the strongest/most expensive model — guarded by presenting the full family range (§12), not a single "best" pick.
2. Always using the cheapest model — same guard, inverse direction.
3. Treating provider-specific behavior as universal — guarded explicitly at §14/§15 (cache and token-accounting differences).
4. Provider field in core schema — guarded by §0's doctrine statement; this document is config data, not a schema change.
5. Treating availability as authorization — guarded by §1/§2's explicit separation.
6. Treating recommendation as eligibility — guarded by §1.
7. Treating provider capability as production guarantee — guarded by §3's evidence classification.
8. Assuming provider interchangeability — guarded by §12/§15's per-provider distinctions.
9. Assuming provider access exists — guarded by §11 and by §20 of the generation prompt (PROV-003's explicit caveat; this document's own §20 is Versioning / Deprecation / Freshness).
10. Assuming provider-side optimization is controllable — guarded by §8's Yes/Conditional/Unknown/Not-exposed distinctions.

## 18. Data Governance, Tenant Isolation, Security Carry-Over

Per root `CLAUDE.md` rules 1/4 and `conventions.md` §13: provider selection remains subordinate to authorization, policy, security, residency, and tenant isolation at all times. A model being catalogued here as `Eligible` never implies `Authorized` for any specific tenant (§1). Where this matrix documents a residency-relevant fact (PROV-003's Data-Zone/Regional deployment options are the clearest VERIFIED example), that fact is an input to a policy/DGE decision this document does not itself make. Provider/model data in this matrix is tenant-agnostic reference data; tenant-specific authorization, quota, and contract terms are explicitly out of scope and must never be inferred from this document alone.

Tool/MCP capability (§4's "tool/function-calling support" dimension) documents capability only — it never implies Tool/MCP Trust Gate (TMG) trust or authorization, which remain independent controls (`architecture.md` §47.14 invariant 4). Content-integrity screening (CIS) and Human Approval Gate (HAG) requirements are unaffected by any provider capability recorded here — a provider supporting an action does not authorize executing it. Self-Protection Controller (SPC) failure (EC-151, `SCN-STATE-005`) must produce a deterministic safe fallback that never bypasses security, authorization, policy, governance, approval, tenant isolation, or data governance — provider failover data in this matrix must never be read as a mechanism for bypassing that requirement.

## 19. Checkpoint Portability (EC-200)

`architecture.md` §47.11 requires the checkpoint schema to be provider/session-neutral. EC-200 verifies the positive path: a checkpoint produced under one provider (e.g., PROV-001) remains interpretable by RCO's reconciliation steps after a CAR-driven failover to another (e.g., PROV-002), using only the portable schema fields (`execution_id`, `execution_version`, `context_version`, `workflow_version`, `completed_actions`, `unresolved_questions`, `token_ledger_snapshot`, `policy_version`, `model_selected`, `reversibility_records`). This matrix's role is limited to confirming that none of PROV-001/002/003's documented characteristics require a provider-proprietary session object for correctness — a provider's native resumability (e.g., a conversation/session ID) may be used as an optimization to avoid re-transmitting cached context, but resume correctness never depends on it (§47.11). No provider reviewed here was found to require such an object for basic checkpoint interpretability; this is a structural observation, not an exhaustive compatibility certification. The Gemini Developer API entry (§12) was not assessed for this question (S4-30 note).

## 20. Versioning / Deprecation / Freshness

Every provider/model fact in this matrix is a dated snapshot (§3), not a durable guarantee. Observed directly in the fetched data: OpenAI's page lists a broad model family (`gpt-6-astra` down to `gpt-4o`/`gpt-4o-mini`, plus the `o1`/`o3` reasoning line) coexisting, consistent with an active deprecation/succession lifecycle rather than a single static roster — a model's absence from a future refetch of this data would signal deprecation and must invalidate any routing/profile assumption keyed to it. This document does not track lifecycle status beyond what is directly stated on the source page at fetch time (neither fetched page stated an explicit deprecation date for any listed model); tracking exact deprecation timelines is `SOURCE-GAP`. Under D-34 Option A (§3) a pricing fact older than 30 calendar days is `STALE`; the legacy 17-09-2026 pricing facts in this document were within the window through 2026-10-17, have been stale since 2026-10-18, and are retained as historical data, and, as of E1-001a, only the pricing and pricing-dependent cache facts re-read on 2026-12-09 are `WITHIN WINDOW` (through 2027-01-08, inclusive); non-pricing facts read the same day carry their access date and verification status only. **E1-002B / E1-003B (2026-12-12):** pricing and pricing-dependent facts read on 2026-12-12 are `WITHIN WINDOW` through 2027-01-11 inclusive and `STALE` from 2027-01-12. Where a source states a dated change, the dated condition is recorded with the fact and a figure is not used after its stated end date: the recorded `gemini-3.8-flash` prices change on 2027-01-01 (the old figures run "through December 31, 2026"; the same was reported for `gemini-3.6-flash`, `READ ×1`); Gemini 4 cache writes become chargeable on 2027-01-12 (Batch exempt); Gemini 4 Argon requests route to Gemini 4 Carbon from 2026-12-15; the OpenAI GPT-6.2 Astra and Sol Ultrafast promotion ends 2027-02-28. The 2026-12-09 reads remain within their own window through 2027-01-08. A refresh is required when the 30-day limit is reached, on a provider price or model notice, or before a dependent milestone (§3); this revision does not perform or imply MV-01 or MV-02 completion.

## 21. Observability

Provider/model integration observability fields are defined by `interfaces.md`, not invented here: `ModelAvailabilityEvent`/`ModelAvailabilityStatus` (§42.10), `FEASIBILITY_TIER_DOWNGRADED` (§43.6/EC-188), and the standard token-ledger fields (`architecture.md` §27.1). This matrix does not add competing telemetry field names.

---

## Scope Boundary

| Content | Lives In |
|---|---|
| Optimization technique definitions, DA modules, P5 index definitions | `optimization-catalog.md` (already generated — not duplicated here) |
| Provider/model capability facts, pricing snapshots | **`provider-matrix.md` (this document)** |
| Cache architecture, key schemas, invalidation mechanics | `cache-strategy.md` (generated) |
| Agent-loop-level optimization detail | `agent-optimization.md` (generated) |
| Inference-infrastructure mechanism (how KV-cache/batching/quantization actually work) | `inference-optimization.md` (generated) |
| CIS content-integrity screening mechanism | `security.md` (generated) |
| Quality-gate thresholds and methodology | `quality-gates.md` (generated) |

---

## SOURCE GAPS DISCOVERED

Gaps already tracked by a prior document keep their existing ID.

| Gap ID | Affected Area | Missing Information | Why It Matters | Recommended Disposition | Blocking? |
|---|---|---|---|---|---|
| `SOURCE-GAP-ARCH-02` (FTR half, carried from `architecture.md` §47.18 via `optimization-catalog.md`) | §9.1 named-platform tier assignments | No EAIOC source document assigns an authoritative `FeasibilityTier` to any specific named platform | A real `FeasibilityTierRegistry` deployment has no authoritative starting data; this document's proposals are evidence-labeled but not authoritative | Carried forward, explicitly not closed here — requires either an EAIOC architectural decision or empirically-verified per-platform integration audits beyond this document's scope | No |
| `SOURCE-GAP-PROVMTX-01` | §11 | No EAIOC source document defines an authoritative provider/model roster | A real `ModelProfileRegistry` deployment must source its roster from deployment configuration, not from this document | Non-blocking — expected given the provider-neutral design; deployment-specific | No |
| `SOURCE-GAP-PROVMTX-02` | §9.1 `reachable_modules` | For every named coding-agent platform, the exact `reachable_modules` subset of DA-001–DA-025 is unknown beyond the single illustrative Claude Code example | FTR cannot bound DA-module dispatch for a real platform without this data | Non-blocking for this document; must be resolved per-platform before a real FTR deployment goes live | No |
| `SOURCE-GAP-PROVMTX-03` | §12, MODEL-001a and others | Exact per-model published context window is not machine-extractable from the fetched Anthropic pricing page ("Up to 1M, varies by model"); several OpenAI models show "Not specified" | Effective-budget computation (§13, EC-124) needs the published-limit input this matrix could not fully verify | Non-blocking; a dedicated fetch of each provider's model/docs page (not the pricing page) would close this | No |
| `SOURCE-GAP-PROVMTX-04` | §12, PROV-003 | Azure OpenAI Service's numeric pricing was not published on its official pricing page at fetch time | Cannot state Enterprise-Gateway pricing as verified fact; PROV-003 is otherwise usable for its deployment/residency facts | Non-blocking; re-fetch when Azure publishes the pending pricing | No |

## SOURCE CONTRADICTIONS

No new source contradiction was discovered while writing this document. The FTR five-tier model is stated identically and consistently across `architecture.md` §47.10, `interfaces.md` §43.6, and `conventions.md` §23.1 — no discrepancy found. `optimization-catalog.md`'s own `CONTRA-OPTCAT-01` (Implementation Priority vs. Maturity Level conflation in `architecture.md` §23) is not re-litigated here; this document keeps the two concepts separate at the provider level (§12's "Implementation Priority (for EAIOC support)" vs. "Integration Maturity" fields) consistent with that prior resolution's pattern, without asserting this is a new finding.

---

## Cross-Document Coverage Matrix

| Source Document | Relevance to this matrix | Coverage |
|---|---|---|
| Problem Statement | Establishes the multi-provider, provider-neutral objective (§13, §17, §41) | Thin by design — the PS is deliberately provider-agnostic; this matrix is downstream elaboration, not a PS restatement |
| Engineering Spec | §7 elaborates the LLM Provider Interface | Cited directly (§4, §7 of this document) |
| `architecture.md` | §25 (profile dimensions), §26 (P5), §46.2.10 (CAR), §47.10/§47.18 (FTR) | Strong — the primary architectural source for this entire document |
| `interfaces.md` | §7–8 (LLMProvider/ModelProfile), §42.10 (CAR), §43.6 (FTR) | Strong — every schema field cross-referenced |
| `conventions.md` | §1.4/§21 (provider neutrality, profile conventions), §23.1 (FTR), §24 (anti-patterns) | Strong |
| `edge-cases.md` | EC-037/038/039/041/043/063/064/076/109/110/116/124/151/188/189/190/200 | Strong — all explicitly addressed (§7, §8, §9, §13, §18, §19) |
| `scenario-matrix.md` | Domain K (Model Selection), Domain L (Provider/Enterprise Gateway), H08 (FTR), CAR/FTR compound scenarios | Strong for Domains K/L; moderate for compound-scenario depth (illustrative-cascade-only treatment, §16) |
| `optimization-catalog.md` | TECH-013/014, P5 Index, Scope Boundary's deferral to this document, `SOURCE-GAP-ARCH-02` | Strong — this document's stated purpose is to satisfy that deferral |

## Edge-Case Coverage Summary

`edge-cases.md` (Version 1.3.1) now holds 222 edge cases (EC-001–EC-222). The review below was made when this document was generated and covered the 213 then present (EC-001–EC-213); EC-214–EC-222, added on 2026-10-26, have not been reviewed for this matrix and no coverage is claimed for them. The 213 were reviewed for provider-matrix relevance, classified as: `Provider-Specific`, `Provider-Governance Relevant`, `Provider-Failure/Recovery Relevant`, `Another EAIOC Subsystem`, or `Not Applicable`. The following were found materially relevant and are explicitly addressed above (not every edge case requires a provider-matrix entry — most of the 213 reviewed belong to another subsystem):

- **Provider-Specific:** EC-037, EC-038, EC-039, EC-041, EC-043, EC-064 (§7, §9, §12)
- **Provider-Governance Relevant:** EC-063 (quality-gate/provider interaction, cited only for the provider-boundary angle, not the quality-gate mechanism itself), EC-076 (§8)
- **Provider-Failure/Recovery Relevant:** EC-109, EC-110, EC-116, EC-124, EC-188, EC-189, EC-190, EC-200, EC-151 (§7, §9, §13, §18, §19)
- **Not force-mapped:** the remaining ~195 of the 213 reviewed edge cases belong to other subsystems (context optimization, agent loops, security/governance mechanisms, cache architecture, etc.) and are correctly excluded from this document per the generation prompt's explicit instruction not to force every edge case into a provider entry.

## Scenario Coverage Summary

All 263 baseline scenarios present when this document was generated were reviewed for relevance; the ten supplemental scenarios `SCN-TSC-001` to `SCN-TSC-010` (combined total 273, `scenario-matrix.md` §52) were not reviewed for this matrix and no coverage is claimed for them (S4-30 note, parallel to the edge-case note above). Primary coverage: `SCN-MODEL-001`–`005` (Domain K), `SCN-PROV-001`–`004` (Domain L), `SCN-CODE-011`/`012` and `SCN-CMP-074` (H08/FTR). Secondary relevance reviewed and found non-blocking for this document's scope: checkpoint/recovery scenarios (consistent with §19's EC-200 treatment), context-budgeting scenarios (consistent with §13's EC-124 treatment). Not every reviewed scenario required a dedicated matrix entry — most govern mechanisms this document explicitly defers to (routing logic itself, checkpoint reconciliation logic itself).

---

## Final Report

**Provider/model entries:** 4 providers (PROV-001 Anthropic, PROV-002 OpenAI, PROV-003 Azure OpenAI Service, and the Gemini Developer API entry added by E1-002B without a `PROV-NNN` identifier); 2 fully-detailed illustrative models (MODEL-001a Claude Sonnet 5, MODEL-002a gpt-5.4) plus summarized sibling models within each family (4 Anthropic models total, 23 OpenAI models total, per the legacy 17-09-2026 pricing tables; the E1-002B price tables list further models) — full per-field schemas for every sibling model were not individually written out, to keep this document at a manageable length; they follow the demonstrated schema exactly.

**Evidence status distribution:** the two direct-API providers' legacy pricing facts are `READ ×1` (17-09-2026, official sources cited in §3) and STALE under the 30-day rule since 2026-10-18; the Anthropic and OpenAI cache-pricing and usage-accounting rules were re-read on 2026-12-09 in E1-001a (`READ ×2` per fact only where the claim-directed second read covered it, §3; pricing facts WITHIN WINDOW through 2027-01-08, inclusive; usage-accounting and platform facts carry the access date only), and E1-001a refreshed no other provider price; **E1-002B / E1-003B then re-read the Anthropic and OpenAI prices, processing tiers and usage rules and read the Gemini Developer API on 2026-12-12 (`READ ×2` per fact as recorded in §3 and §12; pricing facts `WITHIN WINDOW` through 2027-01-11 inclusive, subject to the dated changes in §20);** the enterprise-gateway provider's deployment/region facts are VERIFIED, its pricing is `SOURCE-GAP-PROVMTX-04`; several per-model dimensions (context limits on some models, latency, compliance/residency for the original three entries, reasoning-control granularity) are ILLUSTRATIVE or SOURCE-GAP as itemized per entry.

**Provider roster:** no authoritative EAIOC source defines one; absence recorded as `SOURCE-GAP-PROVMTX-01`, non-blocking.

**FTR tier assignments:** all named-platform assignments (§9.1) are `PROPOSED`/`SOURCE-GAP`, never authoritative. `SOURCE-GAP-ARCH-02`'s FTR half is **carried forward, not resolved** — this document could not responsibly close it without inventing authority no source document grants.

**Source gaps:** 5 total in this document's own accounting — 1 carried forward (`SOURCE-GAP-ARCH-02`, FTR half) + 4 newly recorded (`SOURCE-GAP-PROVMTX-01`–`04`), none blocking.

**Contradictions:** 0 new. FTR's five-tier definition is consistent across all three authoritative sources that state it.

**Requirement coverage (verified against live documents, not force-mapped):** OBJ-008 (route to cheapest capable model) → `SCN-MODEL-001`/`002`; OBJ-013 (multi-provider, provider-neutral abstraction) → `SCN-PROV-001`/`002`; OBJ-017 (detect/reconcile in-flight mutations) → `SCN-MODEL-004`; OBJ-030/AC-046 (FTR) → `SCN-CODE-011`/`012`; NFR-005 (provider independence) → `SCN-PROV-001`; AC-032 (provider/model-specific optimization profiles) → `SCN-MODEL-005`; AC-038 (safe fallback for adaptive decisions) → `SCN-MODEL-004`.

**No new `TECH-NNN`/`DA-NNN` entries were created.** No source document was modified. No downstream document (`cache-strategy.md` etc.) was created. *(These are generation-time statements; later bounded revisions, including E4B's pointer corrections in two downstream documents, are recorded in the revision notes at the top. S4-30 note.)*

**Unresolved limitations:** (1) the FTR mechanism half of `SOURCE-GAP-ARCH-02` remains genuinely open; (2) exact per-model context limits for several models are not machine-extractable from the pricing pages fetched (`SOURCE-GAP-PROVMTX-03`); (3) Azure OpenAI Service pricing is entirely unverified at the time of this fetch (`SOURCE-GAP-PROVMTX-04`); (4) only 4 provider entries and 2 fully-detailed models were populated — sufficient to demonstrate the schema, not an exhaustive registry.

---

## Provider Matrix Readiness

The canonical `ModelProfile` schema (§4), Provider Accessibility Model (§1), CAR data requirements (§7), and FTR tier model with evidence-labeled (never fabricated) platform proposals (§9) are complete and internally consistent. Four illustrative provider entries (the Gemini Developer API entry added and read on 2026-12-12; the Anthropic and OpenAI entries with real-world pricing first read on 17-09-2026, `READ ×1`, STALE under the 30-day rule, cache-pricing rules re-read 2026-12-09 and current prices re-read 2026-12-12; the Azure OpenAI Service entry with no verified pricing, `SOURCE-GAP-PROVMTX-04`) demonstrate the schema is usable, with every unverifiable figure explicitly tagged rather than guessed. Security, governance, tenant-isolation, and SPC-failure-safety carry-overs (§18) are explicit and were not weakened anywhere in this document. `SOURCE-GAP-ARCH-02`'s FTR half is honestly carried forward rather than artificially closed. No source document was modified by this matrix's generation or by E1-001a (E4B later made bounded pointer corrections in two downstream documents, see the revision notes); no downstream document was created; no new optimization technique or DA module was invented. Remaining source gaps (5) and contradictions (0) are documented, bounded, and non-blocking — none prevents correct interpretation, safe behavior, traceability, or implementation of this matrix's schema by a real `ModelProfileRegistry`/CAR/FTR deployment.

`READY FOR NEXT DOCUMENTATION PHASE`
