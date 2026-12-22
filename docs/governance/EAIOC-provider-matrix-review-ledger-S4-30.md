# EAIOC Provider Matrix Review Ledger and Provider Capability Traceability — S4-30

**Status:** repository-owned companion ledger for Stage 4 continuation 20 (S4-30), documentation only. It is an evidence ledger and a traceability view, not a register, report or decision record. It approves nothing, performs no provider call and no external research, and records no live provider verification.

## 1. Method

`docs/provider-matrix.md` (864 lines, LF) was read from line 1 to line 864 in complete chunks (no truncation of long cells) in the S4-30 run. Section rows below are generated from the live headings (level 2 and 3), so the section list is reconciled to the file, each heading appearing exactly once; line ranges are the heading line to the last non-blank line of the section at commit time. Source anchors cited by the matrix were checked against the live documents; freshness dates were recomputed as arithmetic only. Status vocabulary: FULL_CONTENT_REVIEWED, PARTIAL, IDENTIFIER_ONLY, NOT_REVIEWED, NOT_APPLICABLE. Nothing here claims the underlying external provider facts are current.

## 2. Section ledger

| Row | Heading | Lines | Review status | Finding | Correction commit |
|---:|---|---|---|---|---|
| 1 | Title, revision notes, authoritative-source list, scope paragraph | 1-17 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. Freshness windows recomputed as arithmetic: 2026-09-17+30 = 2026-10-17 (stale from 10-18); 2026-12-09+30 = 2027-01-08; 2026-12-12+30 = 2027-01-11 (stale from 01-12); 2026-12-15+30 = 2027-01-14. All as stated. | — |
| 2 | 0. Provider Neutrality Doctrine (read first) | 18-22 | FULL_CONTENT_REVIEWED | Roster named three providers; Gemini Developer API added later and not named. Corrected. | 2a9f1ef |
| 3 | 1. Provider Accessibility Model (framework principle — stated once, used everywhere below) | 26-41 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND (six-dimension model restated; runtime facts not asserted). | — |
| 4 | 2. Static vs. Runtime Provider Facts | 45-55 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. | — |
| 5 | 3. Evidence Handling — Mandatory Anti-Fabrication Rule | 59-154 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. Evidence tags, D-34 read levels and the legacy VERIFIED = READ x1 rule are internally consistent; every date window recomputed. No external revalidation possible in this run. | — |
| 6 | 4. `ModelProfile` Canonical Schema | 158-182 | FULL_CONTENT_REVIEWED | Context-budget anchor cited ARCH 46.2.6 (the Context Integrity Gate) for T1.5; T1.5 is ARCH 11.12. Corrected. Interface field names checked against interfaces.md 7-8. | 93d2acd |
| 7 | 5. Provider Categories | 186-192 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND (own taxonomy, labelled not an EAIOC enum). | — |
| 8 | 6. Integration Modes | 194-196 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. | — |
| 9 | 7. CAR — Data This Matrix Supplies | 200-207 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. ARCH 46.2.10 (CAR), INTF 42.10, ARCH 46.3 anchors verified. | — |
| 10 | 8. P5 Capability Exposure Matrix | 211-229 | FULL_CONTENT_REVIEWED | Matrix has columns for three providers only; Gemini Developer API has no P5 exposure column. Scope note added; no exposure fact invented. | 2a9f1ef |
| 11 | 9. FTR — Feasibility Tier Registry | 233-243 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. ARCH 47.10, 47.18, INTF 43.6, CONV 23.1 anchors verified; every platform tier is PROPOSED or SOURCE-GAP. | — |
| 12 | 9.1 Named-platform tier assignments — `SOURCE-GAP-ARCH-02` (FTR half) | 245-257 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. SOURCE-GAP-ARCH-02 (FTR half) stays open. | — |
| 13 | 9.2 FTR failure/honesty behavior (restated, not reimplemented) | 259-263 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. | — |
| 14 | 10. Canonical Provider/Model Entry Schema | 267-290 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND (schema template). | — |
| 15 | 11. Provider Coverage Scope | 292-302 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. Gemini Developer API only; Vertex AI NOT ASSESSED; Azure and others outside the revision. Scope preserved. | — |
| 16 | 12. Populated Entries | 306-306 | FULL_CONTENT_REVIEWED | Container of the four entries; see the entry rows. | see entries |
| 17 | PROV-001 — Anthropic | 308-410 | FULL_CONTENT_REVIEWED | Provider entry: see section 3 of this ledger. NO_DEFECT_FOUND. | — |
| 18 | PROV-002 — OpenAI | 415-509 | FULL_CONTENT_REVIEWED | Provider entry: see section 3. Wrong direction word corrected. | 0a0f42e |
| 19 | PROV-003 — Azure OpenAI Service | 514-532 | FULL_CONTENT_REVIEWED | Provider entry: see section 3. One defect, corrected in e9c22bc (bare section-20 reference in the item-9 guard text, line 530; found by the S4-30 focused re-check). | e9c22bc |
| 20 | Gemini Developer API — illustrative entry added by E1-002B (this revision assigns no `PROV-NNN` identifier) | 535-586 | FULL_CONTENT_REVIEWED | Provider entry: see section 3. NO_DEFECT_FOUND; Vertex AI boundary preserved. | — |
| 21 | 13. Effective Context Budget (EC-124) | 591-595 | FULL_CONTENT_REVIEWED | Cited ARCH 46.2.6 as the Context Version Manager (it is the CIG; CVM is 46.2.2) and CONV 22.4 (checkpoint conventions) for the effective-budget rule. Corrected to EC-124 / ES 41.4. | 93d2acd |
| 22 | 14. Cache Distinction | 597-604 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. States provider prefix cache and EAIOC cache as two categories; recorded as evidence for AQ-CACHE-01 (not a resolution). | — |
| 23 | 15. Token Accounting | 606-615 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. | — |
| 24 | 15.1 Raw usage fields and inclusion statements (E1-003B, accessed 2026-12-12) | 618-647 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. Inclusion rules NOT STATED or INFERRED are labelled as such; Vertex AI NOT ASSESSED. | — |
| 25 | 15.2 Failure, incomplete and refused responses (E1-003B) | 649-675 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. Billing, usage and source columns kept separate; NOT STATED never read as not billed. | — |
| 26 | 15.3 Structured outputs and schema overhead (E1-003B) | 677-694 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. | — |
| 27 | 15.4 Context editing, compaction and conversation state (E1-003B) | 696-705 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. | — |
| 28 | 15.5 Proposed EAIOC accounting rules (PROPOSED interpretation; not provider facts, not provider guarantees, not approved schema semantics) | 707-722 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. Labelled PROPOSED, not a contract. | — |
| 29 | 15.6 Contract limitations noted and not changed by this revision | 724-726 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. Contract-limitation statements checked against interfaces.md 7-8 (single cache_write_price_per_1k, cached_input_price_per_1k, cache_ttl_seconds, batch_input_discount; separate cached_input_tokens and cache_read/write_tokens). | — |
| 30 | 16. Cascade Data (illustrative — not a production mandate) | 729-741 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. Illustrative, non-normative. | — |
| 31 | 17. Anti-Pattern Checks (this document's role in preventing them) | 743-756 | FULL_CONTENT_REVIEWED | Item 9 cited this document's section 20 for the access-not-assumed guard; the guard is section 20 of the generation prompt. Corrected (found in the S4-30 independent review). | 4448667 |
| 32 | 18. Data Governance, Tenant Isolation, Security Carry-Over | 758-762 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. | — |
| 33 | 19. Checkpoint Portability (EC-200) | 764-766 | FULL_CONTENT_REVIEWED | Gemini Developer API entry not covered by the observation; note added. | 2a9f1ef |
| 34 | 20. Versioning / Deprecation / Freshness | 768-770 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. Dated changes (2026-12-31/2027-01-01, 2027-01-12, 2026-12-15, 2027-02-28) agree with the entries. | — |
| 35 | 21. Observability | 772-774 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. INTF 42.10 and FEASIBILITY_TIER_DOWNGRADED (INTF event table) exist; EC-188 exists. | — |
| 36 | Scope Boundary | 778-788 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. | — |
| 37 | SOURCE GAPS DISCOVERED | 792-802 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. Five gaps listed and counted as the Final Report states (1 carried + 4 PROVMTX). | — |
| 38 | SOURCE CONTRADICTIONS | 804-806 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. States 0 new document contradictions; the Gemini storage-price conflict is a provider-published statement conflict recorded in the entry, not a document contradiction. | — |
| 39 | Cross-Document Coverage Matrix | 810-821 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. | — |
| 40 | Edge-Case Coverage Summary | 823-830 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. Already qualifies 213 reviewed against 222 total. | — |
| 41 | Scenario Coverage Summary | 832-834 | FULL_CONTENT_REVIEWED | Stated all 263 reviewed against a 273 total; supplemental SCN-TSC-001..010 not reviewed. Qualified. | e8e7532 |
| 42 | Final Report | 838-856 | FULL_CONTENT_REVIEWED | Counts (4 providers, 4 Anthropic and 23 OpenAI models, 5 gaps) agree with the body. The generation-time statement "No source document was modified" was unqualified against the later revision notes (found in the S4-30 independent review); qualified. | b6e52d8 |
| 43 | Provider Matrix Readiness | 860-864 | FULL_CONTENT_REVIEWED | NO_DEFECT_FOUND. Readiness line is a generation-time verdict, not an S4-30 claim. | — |

Rows: 43 = 1 preamble + 30 top-level sections + 12 subsections (9.1, 9.2, 15.1 to 15.6 and the four provider entries, which are part of the 12). Status counts: {'FULL_CONTENT_REVIEWED': 43}.

## 3. Provider and API-surface entries (all within section 12)

| Entry | Lines (heading) | Provider, surface and scope as the matrix states them | Assessment status | Review status | Source or evidence limits | Finding |
|---|---|---|---|---|---|---|
| PROV-001 Anthropic | 308 | External Managed Provider, Direct API; first-party Claude API prices; other platforms (Bedrock, Google Cloud, Foundry) named but not read | Prices READ x2 (2026-12-12) within window to 2027-01-11; legacy 17-09-2026 values STALE history; MODEL-001a capability rows ILLUSTRATIVE | FULL_CONTENT_REVIEWED | Per-model entries beyond the table are summarized; 1M context is "varies by model" (SOURCE-GAP-PROVMTX-03); no external revalidation | Price, multiplier, batch and fast-mode arithmetic recomputed from the tables (write 1.25x and 2x, reads 0.1x/0.05x/0.025x, batch 0.5x, fast 2x): consistent. NO_DEFECT_FOUND |
| PROV-002 OpenAI | 415 | External Managed Provider, Direct API; Responses and Chat Completions distinguished per row | Prices READ x2 or x1 per row (2026-12-12); model-name mapping to the cache guide INFERRED; legacy values STALE history | FULL_CONTENT_REVIEWED | Identity of gpt-5.6-luna and gpt-6-astra against the guide is unresolved; Azure sources not read | Write/read/batch/fast/ultrafast arithmetic recomputed across 11 tier rows: consistent (the page rounds gpt-5.4 Batch cached input to 0.13 against 0.125). One wrong direction word ("below") corrected (commit 0a0f42e) |
| PROV-003 Azure OpenAI Service | 514 | Enterprise AI Gateway, Enterprise Gateway; deployment types Global, Data Zone, Regional (legacy READ x1) | ILLUSTRATIVE placeholder; numeric pricing SOURCE-GAP-PROVMTX-04; not promoted to verified | FULL_CONTENT_REVIEWED | One legacy page read 2026-09-17; no Azure source read since | One wording defect in the entry's guard-reference text, corrected in e9c22bc ("section 20" qualified as the generation prompt's section 20); no price, status or scope change. "VERIFIED" in this entry is the legacy READ x1 tag defined in section 3 |
| Gemini Developer API (no PROV id) | 535 | External Managed Provider; Gemini Developer API only; generateContent, some features Interactions-API-only stated per row | ILLUSTRATIVE; prices READ x2 or x1 per cell (2026-12-12); dated changes 2026-12-31/2027-01-01 and 2027-01-12; Vertex AI NOT ASSESSED and NOT VERIFIED | FULL_CONTENT_REVIEWED | Pages read cover "Gemini API"/"AI Studio"; the label "Gemini Developer API" is the Product Owner name; several pages partially read | Cached-read discounts (95%, 90%) and the 1.8x Priority ratio recomputed: consistent. Vertex AI scope boundary preserved. NO_DEFECT_FOUND |

Entries: 4 provider/API-surface entries (3 with a PROV id). Vertex AI is not an entry: it appears only as NOT ASSESSED in sections 11, 15.1 and 15.2 and is preserved as such.

## 4. Provider capability traceability view

Each row is a dimension the matrix itself defines (section 4 `ModelProfile` dimensions, plus usage and token-accounting semantics from section 15, which the interface leaves unstated). Chain: product requirement or interface contract (second column) to the matrix entries (provider columns) to the known limit. Statuses use the repository vocabulary where it exists. `SS` marks that the entry states the fact with a source and access date, for pricing within the 30-day window; it is **not** live provider verification and not integration, and no `SS` cell is restricted to a current fact except pricing, which carries its window in the entry. A cell is `SS` only where the entry states at least one fact of that dimension with a source; capability cells that the entry itself labels ILLUSTRATIVE are `IL`; the Gemini structured-output cell is `SS` on section 15.3 statements that come from Interactions API examples (`generateContent` was not read for them); an `SS` cell on usage semantics means some inclusion rules are stated and others are `NOT STATED` or `INFERRED` (section 15.1); `ST` marks a legacy stale pricing fact that is not current. The identity row is `SS` because the entries name provider and models with a source in the price tables; it does not assert an opaque `model_id` in any deployment.

| # | Dimension | Contract or requirement | Anthropic | OpenAI | Azure OpenAI Service | Gemini Developer API | Vertex AI |
|---:|---|---|---|---|---|---|---|
| 1 | Model/provider identity | INTF 7.2 model_id/provider_id | SS | SS | SS | SS | NA |
| 2 | Input and output price | INTF 8.1 ModelProfile (matrix-only price fields; ModelProfile has input/output price fields per 1k) | SS | SS | GAP | SS | NA |
| 3 | Cache write price | INTF 8.1 cache_write_price_per_1k (one scalar) | SS | SS | NA | SS | NA |
| 4 | Cache read price | INTF 8.1 cached_input_price_per_1k (one scalar) | SS | SS | NA | SS | NA |
| 5 | Cache TTL | INTF 8.1 cache_ttl_seconds | SS | SS | NA | SS | NA |
| 6 | Published context limit | INTF 8.1 context limit | GAP | SS | NA | NA | NA |
| 7 | Effective context budget | ARCH 11.12 / EC-124 (computed at runtime) | N/A runtime | N/A runtime | N/A runtime | N/A runtime | N/A runtime |
| 8 | Output limit | INTF 8.1 output limit | GAP | GAP | NA | NA | NA |
| 9 | Reasoning controls | INTF 7.2 reasoning_config | IL | IL | NA | NA | NA |
| 10 | Tool/function calling | INTF 7.2 tools | IL | IL | NA | NA | NA |
| 11 | Structured output | INTF 7.2 output_schema | SS | SS | NA | SS | NA |
| 12 | Batch | INTF 7.1 invoke_batch | SS | SS | ST | SS | NA |
| 13 | Streaming | INTF 7.1 invoke_streaming | IL | IL | NA | NA | NA |
| 14 | Latency | matrix-only (section 13 gate) | GAP | GAP | NA | NA | NA |
| 15 | Known cache constraints | matrix-only; cache-strategy owns EAIOC cache | SS | SS | NA | SS | NA |
| 16 | Known routing constraints | matrix-only | N/A | N/A | N/A | N/A | NA |
| 17 | Compliance/data residency | ARCH 47.2.2; conventions 13.7 | SS | SS | SS | NA | NA |
| 18 | P5 capability exposure | ARCH 26; section 8 | SS | SS | SS | NA | NA |
| 19 | Usage and token-accounting semantics | INTF 7.2 LLMUsage (inclusion semantics not stated by the interface, section 15.6) | SS | SS | NA | SS | NA |

Legend: `ST` = SOURCE_STATED, legacy READ x1 pricing fact, STALE under the 30-day rule (history, not current); `SS` = SOURCE_STATED_BUT_NOT_EXTERNALLY_REVALIDATED; `IL` = ILLUSTRATIVE; `NA` = NOT_ASSESSED; `GAP` = UNKNOWN / SOURCE GAP; `NS` = NOT STATED by the sources read; `N/A runtime` = NOT_APPLICABLE (computed at runtime, not a matrix fact); `N/A` = NOT_APPLICABLE (runtime or other EAIOC document owns it).

Cell counts (19 dimensions x 5 providers/surfaces = 95 cells): GAP 6, IL 6, N/A 4, N/A runtime 5, NA 38, SS 35, ST 1. Per provider, `SS` cells: Anthropic 11, OpenAI 12, Azure OpenAI Service 3, Gemini Developer API 9, Vertex AI 0.

**What the control plane can rely on, can detect, must treat as provider-specific, and cannot know (from the matrix as it stands).** Can rely on: nothing as a production guarantee (section 3). Can detect: capability and availability at runtime is the job CAR is specified for (CAR is a designed component, not implemented); this matrix does not supply it. Provider-specific: every cache, usage-inclusion and processing-tier rule (sections 12, 15); no field maps tiered values onto `ModelProfile` (section 15.6). Unknown: per-model context limits, output limits and latency (SOURCE-GAP-PROVMTX-03 and the "not published" cells), Azure pricing (SOURCE-GAP-PROVMTX-04), the Gemini P5 exposure, anything about Vertex AI, and whether a provider-native cache hit is subject to EAIOC revalidation (AQ-CACHE-01).

## 5. Corrections made in S4-30

| Commit | Section | Correction | Basis |
|---|---|---|---|
| 93d2acd | 4, 13 | Effective-budget anchors: ARCH 46.2.6 is the Context Integrity Gate (not the Context Version Manager); CONV 22.4 is checkpoint conventions; T1.5 is ARCH 11.12 | architecture.md headings; EC-124 Domain row |
| 0a0f42e | 12 (PROV-002) | "unresolved item 1 below" to "above" | document order |
| 2a9f1ef | 0, 8, 19 | Gemini Developer API named in the doctrine roster; scope notes that it has no P5 column and was not assessed for checkpoint portability | the own section 11 and entry |
| e8e7532 | Scenario Coverage Summary | 263 qualified against the 273 total; SCN-TSC-001..010 not reviewed | scenario-matrix.md 52 |
| b6e52d8 | Final Report | generation-time "No source document was modified" qualified against the later revision notes | revision notes at the top (E4B edited two downstream documents); found in the independent review |
| 4448667 | 17 | item 9 cited this document's section 20; the guard is section 20 of the generation prompt | lines 529, 530, 584; found in the independent review |
| e9c22bc | 12 (PROV-003), line 530 | bare "(section 20)" qualified as "section 20 of the generation prompt" | same basis as 4448667; found in the S4-30 focused re-check and omitted from this table until the S4-31 re-check (final count: ten corrections in seven commits) |

No price, multiplier, model mapping, scope, status label or contract was changed. No external research was done.

