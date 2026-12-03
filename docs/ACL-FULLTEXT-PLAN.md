# Plan: the content ACL on the full-text index (OpenSearch)

> **Status:** F-1..F-3 implemented and F-4's real-engine test written on `feature/fulltext-acl` (2026-12-03); the live check of F-4 is still to do. Written 2026-12-03 at `1b8268516`. Where the implementation departs from the first design, section 2.5 says so.
> **Scope:** the full-text (lexical) part of retrieval, in the security model of today: two modes, `ai.gebo.security.useAcl`. It is the full-text part of `ACL-UNIQUE-SECURITY-MODEL-PLAN.md` 4.7 (decision D11), written so it can ship on its own, before that plan.
> **Rule kept:** a query carries an ACL clause **only in ACL mode**, i.e. when `IGSecurityService.isContentAclEnforced()` is true (`ACL_BASED` policy, the user is not an administrator, no content bypass). In default mode the full-text index is filtered by knowledge base only, as today.
> **Paths** are repository-relative.

---

## 0. Goal and acceptance criteria

**Goal.** In ACL mode, the lexical leg returns exactly the chunks the semantic leg and the knowledge-base browsing would let the user see, and it keeps doing so when a document's ACL changes at its source.

1. **Same rule as the other paths.** In ACL mode, a chunk is returned only when its `acl_aliases` share an alias with the user's READ aliases. Chunks without `acl_aliases` are not returned (as today and as the semantic leg).
2. **Default mode unchanged.** No ACL clause is ever sent in default mode, for administrators, or for a bypassed user. The query side already does this (fact 3) and is not changed.
3. **Current.** In ACL mode, after a crawl, the full-text chunks of a document carry the ACL its source reported at that crawl, whether or not its content changed.
4. **No content rewrite.** Nothing is re-chunked or re-indexed for this: the ACL is changed in place, by document.
5. **Explicit index.** `acl_aliases` is declared in the index mapping, not left to dynamic mapping.

---

## 1. Grounding

Verified in the code for this plan.

| # | Fact | Source | Why it matters |
|---|---|---|---|
| 1 | **Write.** The ingestion puts the reference's ACL into the document metadata as `GEBO_ACL_ALIASES` when it is non-null. The full-text indexer takes each chunk's metadata as it is, and the index service copies the ACL to the top-level field `acl_aliases`, only when it is a non-empty `List` whose first element is a `Number`. The whole metadata map is also stored under `meta` (`flat_object`), ACL included. | `GDocumentReferenceIngestionHandlerImpl.java:147-148`; `FullTextIndexingBatchMessageReceiver.translateFragments` (`f.setMetaData(entry.getMetaData())`); `OpenSearchFullTextChunkIndexService.java:153-165, 154` | The ACL reaches the index at ingestion. It is held in two places in each chunk. |
| 2 | **Mapping.** `acl_aliases` is not declared. The index gets it through dynamic mapping when the first chunk carrying it arrives, as `long`. | `OpenSearchIndexBootstrapConfig.java:57-88` | The `terms` filter works by default behaviour only; an index created otherwise would silently filter differently. |
| 3 | **One place builds the lexical filter.** `IGFullTextSearchService` has one caller, `FullTextSearchDocumentsCachedDaoImpl`, whose one caller is `GDocumentsSearchServiceImpl` (line 298). Its filter comes from `lexicalFilter`, which takes the ACL that the service computed itself when `isContentAclEnforced()` (lines 86-88, 174-176, 274-278) and **does not copy** the aliases that callers put on their own `FullTextSearchMetaDataFilter` (`GRagChatServiceImpl`, `InternalKnowledgeLLMAssistedRetrieveServiceImpl`, the agent tools set them; they are unused for the lexical leg). | `GDocumentsSearchServiceImpl.java:86-88, 174-176, 274-298, 372-401`; `FullTextSearchDocumentsCachedDaoImpl.java:30-45` | Mode handling for the lexical leg is in a single method. |
| 4 | **Every user has ACL aliases** (architect, 2026-12-03), so in ACL mode the alias list is never empty. The READ accessor the searches use always carries the `everyone` READ alias, created on first use; a user's own aliases are registered at every user insert, OAuth2 onboarding included, and restored at every OAuth2 sign-in. `termIfPresent(…, List<Integer>)` skips the clause only for a null or empty list, which then happens only outside ACL mode. | `OpenSearchFullTextChunkSearchService.java:283, 310-324`; `GDocumentsSearchServiceImpl.java:274-278`; `AclGrantedAccessorServiceImpl.fromUser(UserInfos, AclGrantType)`, `aliasForEveryone`; `GUsersAdminServiceImpl.insertUser`, `createUserIfNotExists`, `recordOauth2Identity` | The query translation needs no change. |
| 5 | **Chunks without `acl_aliases` are excluded in ACL mode**: a `terms` clause needs a value. Same on the semantic leg (`in`). | `OpenSearchFullTextChunkSearchService.java:322`; `SECURITY-MODELS.md` 2, row 5 | Kept as is (criterion 1). |
| 6 | **Read-back prefers `meta`.** `fromSource` starts from `meta`, then `putBack` adds a top-level field only when `meta` lacks the key, so `meta.GEBO_ACL_ALIASES` wins over `acl_aliases`. | `OpenSearchFullTextChunkSearchService.java:441-446, 491, 570-577` | An update that changes `acl_aliases` alone leaves the old ACL in the chunk metadata the application reads. Both must be written. |
| 7 | **No update in place.** `IGFullTextIngestionService` can index whole chunks (text required) or delete; it cannot change a field. An unchanged document is discarded before indexing, so a changed ACL never reaches its full-text chunks. | `IGFullTextIngestionService`; `OpenSearchFullTextChunkIndexService.java:49-52`; `SECURITY-MODELS.md` gap 22 | Criterion 3 needs a new operation. |
| 8 | **Chunks are addressable by document.** Every chunk has `document_code` = `kbsource:` + the `GDocumentReference` code, a required `keyword` field that the deletions already use. `content_code` (the same code, from `CONTENT_CODE`) is also a `keyword`, but is present only when the metadata has it. | `FullTextIndexingBatchMessageReceiver.java` (`KBSOURCE + docref.getCode()`); `FullTextDisposerMessageReceiverImpl.java:131-140`; `OpenSearchFullTextChunkIndexService.java:112, 122`; `OpenSearchIndexBootstrapConfig.java:64, 74` | The update can select a document's chunks exactly as the deletion does. |
| 9 | **The client already does update by query** (the folding migration uses it). | `OpenSearchIndexBootstrapConfig.java:119-120` | No new dependency. |
| 10 | **Messages to the stores.** `GStoreDisposers` sends one envelope to each store module this node can reach (`checkReceivingComponentPresent`): vectorization, knowledge graph, full text. The receivers throw on a payload type they do not handle. | `GStoreDisposers.java:41-72`; `FullTextDisposerMessageReceiverImpl.java:158-161, 181-185` | An ACL message needs its own sender listing only the stores that hold an ACL (vectorization, full text). |
| 11 | **No full-text acknowledgement.** `ContentHandshakeData` (code, dates, hash, size) is filled from the vectorization's acknowledgement. The full-text indexer reports only job counters. | `ContentHandshakeData.java:33-64`; `FullTextIndexingBatchMessageReceiver.java` (status payload only) | If only the vectorization confirms an ACL write, a failed full-text write is never retried. |
| 12 | **Tests use a mocked client.** No test runs against a real OpenSearch. | `gebo.architecture.opensearch/src/test` (Mockito, request captors) | The `terms` filter and the update script must be checked against a real engine once. |
| 13 | **Side finding.** Chunks carry `KNOWLEDGEBASE_CODE`, `PROJECT_CODE` and `CONTENT_CODE`, **not** `PROJECT_ENDPOINT_CODE`; the index service says so too. `project_endpoint_code` is therefore empty in the index; the full-text filter on it is only copied from the caller and set by nobody today. | `GDocumentReferenceIngestionHandlerImpl.java:102, 114, 117`; `OpenSearchFullTextChunkIndexService.java:233-238`; `GDocumentsSearchServiceImpl.java:377` | Not needed by this plan. It contradicts fact 3 of `ACL-UNIQUE-SECURITY-MODEL-PLAN.md`, whose by-data-source filter (4.3) would need the code on the chunks or a filter by `content_code` prefix. |

---

## 2. Design

### 2.1 Mapping (criterion 5)

- `OpenSearchIndexBootstrapConfig.ensureKbChunksIndex`: declare `acl_aliases` as `long` when creating the index (the type dynamic mapping already gives it, so old and new indices agree).
- On an existing index, `ensureAclAliasesMapping`: read the mapping; if `acl_aliases` is absent, `putMapping` it as `long`; if it is present as `long`/`integer`, nothing; if it is present with another type, log an ERROR naming the type and the effect (the ACL filter compares numbers to that type), and go on. Never fails the start, as `ensureFoldedText`.
- Logs: INFO when the field is added, DEBUG when already present.

### 2.2 Query: unchanged (criteria 1-2)

`lexicalFilter` already sets the user's READ aliases only when `isContentAclEnforced()` (fact 3), every user has aliases (fact 4), and `buildFilters` turns them into `terms acl_aliases` in filter context. Nothing to change. The only addition is a DEBUG line in the existing "Begin search" log saying whether an ACL clause was sent and with how many aliases (TRACE: the values).

### 2.3 Keeping the ACL current (criteria 3-4)

The full-text part of `ACL-UNIQUE-SECURITY-MODEL-PLAN.md` 4.7, in ACL mode.

**Operation.** `IGFullTextIngestionService.updateAclAliases(String documentCode, List<Integer> aclAliases)` → number of chunks changed. OpenSearch implementation:

- `update_by_query` on `kb_chunks`, query `term document_code = "kbsource:" + documentCode` (the deletion's key, fact 8);
- a stored Painless script with `params.acl`:
  - non-empty: `ctx._source.acl_aliases = params.acl; ctx._source.meta.GEBO_ACL_ALIASES = params.acl` (both places, fact 6; `meta` created if absent);
  - empty: remove `acl_aliases` and `meta.GEBO_ACL_ALIASES` (what an ingestion without ACL writes; in ACL mode: administrators only, fact 5);
- `conflicts=proceed`, `refresh=true`, as the deletions. A version conflict means the indexer is rewriting the same document at that moment; the chunks it writes carry the new ACL from the reference anyway.
- Logs: DEBUG with document code and chunks changed; TRACE the aliases; ERROR with the document code on failure.

**Message and receiver.**

- `GContentAclChangedPayload { documentCode, aclAliases, readTime, jobId }` in `gebo.application.messaging`.
- `GStoreAclUpdaters`, next to `GStoreDisposers`: same reachability check, but only the vectorization and full-text components (the knowledge graph holds no ACL and its receiver would throw, fact 10).
- `FullTextDisposerMessageReceiverImpl` accepts the payload and calls `updateAclAliases`; when the index is not deployed on that node it does nothing, as for deletions.

**Detection (shared with the vector stores, plan 4.7).** In ACL mode, `GIOCContentConsumer` compares the ACL the source just reported with the one recorded on the last acknowledgement, and sends the message when they differ (as sets). The document then goes on through the ingestion as usual.

**Acknowledgement (decision F1).** Recommended: the full-text receiver answers the content consumer (envelope source module/component) with `{documentCode, aclAliases, chunksChanged}` and `ContentHandshakeData` gains `fullTextAclAliases`, separate from the vector stores' `aclAliases`. Each store is compared and resent on its own; the full-text comparison is skipped when the full-text component is not reachable from the node. The full-text indexer sends the same answer after indexing a document, so a re-indexed document is not resent at the next crawl.

**Ordering.** As in plan 4.7: if two crawls of one data source can overlap, the receiver ignores a message whose `readTime` is older than the last one applied to that document. To verify. (Not implemented, see 2.5.)

**Default mode.** Nothing is propagated: the chunk ACL is not read (rule kept). When an installation switches to ACL mode, the first crawl finds no recorded ACL and writes it once for every document (plan D13), which also repairs chunks that are stale today.

### 2.4 What does not change

- What is written at ingestion (fact 1), and that chunks without ACL are invisible in ACL mode (fact 5).
- The knowledge-base filter, collapse by document, the query itself.
- The query translation (2.2).
- Nothing is re-chunked or re-indexed; no migration of existing chunks is needed for 2.1.

### 2.5 As implemented

What was built on `feature/fulltext-acl`, where it differs from 2.1-2.3:

- **Messages.** `GContentAclChangePayload {contentCode, aclAliases, jobId}` (the content handler asks) and `GContentAclHandshakePayload {contentCode, store, aclAliases, chunksChanged}` (the store confirms), both in `gebo.application.messaging`. No `readTime`: the ordering check is not built (risk below).
- **`GStoreAclUpdaters`** lists the full-text store only (`FULLTEXT_MODULE` / `FULLTEXT_DISPOSE_COMPONENT`). The vector stores join when they can change their chunks' ACL in place (phase 4 of the main plan).
- **Script.** Inline, not stored. It writes the ACL distinct and sorted in both places, and returns `noop` for a chunk already carrying it. The indexer now writes `acl_aliases` distinct and sorted too, so the same ACL sent again changes nothing.
- **Acknowledgement (F1).** Not a field of `ContentHandshakeData`. That collection gets one record per acknowledgement and decides whether a content is read again. A new collection, `ContentAclState` (id = content code, `fullTextAclAliases`, `fullTextConfirmedDate`), holds the ACL the full-text store last confirmed, overwritten by each confirmation. It is deleted with the contents (`forgetIngested`) and with a data source (`forgetIngestedOfDataSource`, same regex).
- **Who confirms.** The full-text indexer, after writing a document's chunks (to the document's content handler, addressed as the vectorizator addresses its embedding acknowledgement), and the full-text store component after an ACL change (to the sender). A failed change is not confirmed, so the next crawl sends it again.
- **Detection** (`IGContentDispatchingEvaluator.isFullTextAclToUpdate`, called by `GIOCContentConsumer` for every content sent on to the ingestion). An update is sent only when all of these hold: the platform policy is `ACL_BASED`; full-text indexing is enabled for the crawl (asked as the workflow router asks it); and the source's ACL differs from the confirmed one (as sets), or nothing was ever confirmed for a content already ingested. A content never ingested gets its ACL when it is indexed. The check works for unchanged contents because the chunker discards them after the consumer has run: the consumer sees every content, the indexer only the changed ones. A failure in the check or the send is logged and costs the ACL change only, never the content.
- **First crawl after the upgrade, in ACL mode.** Nothing is confirmed yet, so every ingested content gets one ACL change. This also repairs chunks that are stale today (D13).

---

## 3. Decisions

| # | Decision | Recommended | Alternative |
|---|---|---|---|
| F1 | Acknowledgement of the full-text ACL write | **Its own answer, retried on its own** (built: a `ContentAclState` record per content, see 2.5) | Ride on the vectorization's acknowledgement: a failed full-text write is logged and never retried, and the revoked reader keeps finding the document through the lexical leg |
| F2 | Key of the update | **`document_code`** (required on every chunk, same key as the deletions) | `content_code`: equal value, but present only when `CONTENT_CODE` was in the metadata |
| F3 | Real-engine test | **A Testcontainers OpenSearch IT** in `gebo.architecture.opensearch` (test scope only) | A compose layer under `dockers/tests/` like the ticketing one, run by hand |

---

## 4. Work breakdown

| Phase | Content | Files | Depends on |
|---|---|---|---|
| **F-1. Mapping** (done) | 2.1 and the DEBUG line of 2.2; unit tests | `OpenSearchIndexBootstrapConfig`, `OpenSearchFullTextChunkSearchService` | nothing: can ship now |
| **F-2. Update in place** (done) | `updateAclAliases` on the interface and OpenSearch; the payload, `GStoreAclUpdaters`, the full-text receiver | `gebo.architecture.fulltext`, `gebo.architecture.opensearch`, `gebo.application.messaging`, `gebo.ragsystem.content.fulltext.processor` | nothing |
| **F-3. Detection and acknowledgement** (done) | the comparison in `GIOCContentConsumer`, the `ContentAclState` record (2.5), the full-text answers (after an ACL write and after indexing) | `gebo.architecture.contentsystems.abstraction.layer`, `gebo.ragsystem.content.fulltext.processor` | F-2; shared with phase 4 of the main plan (the vector-store half) |
| **F-4. Real-engine test and live check** (test done, live to do) | the IT of F3 (`FullTextAclOnARealIndexTest`); one live run | test sources; local docker stack | F-1..F-3 |

F-2 and F-3 are the full-text half of phase 4 of `ACL-UNIQUE-SECURITY-MODEL-PLAN.md`; if that phase is built first, F-2/F-3 are folded into it.

Rules for every phase: DEBUG for each decision and call, TRACE for contents, existing logs kept; a full `-am` reactor build before any jar or image test; downstream (pro, enterprise, rassegna) checked with clean builds, since `FullTextSearchMetaDataFilter` and `IGFullTextIngestionService` are public API.

---

## 5. Tests

**Unit (mocked client, request captors, as the existing tests).**

- `lexicalFilter`: ACL mode sets the aliases; default mode, an administrator and a bypassed user set none (pins the rule already in place).
- Bootstrap: field absent → `putMapping long`; present `long` → nothing; present `keyword` → ERROR logged, start goes on.
- `updateAclAliases`: the query is `term document_code = kbsource:<code>`; the script sets both fields; an empty ACL removes both.
- `fromSource` after an update: the metadata carries the new ACL (fact 6).
- Receiver: the ACL payload calls `updateAclAliases`; index not deployed → nothing; `GStoreAclUpdaters` never targets the knowledge graph.

**Real engine (F3).**

- A chunk with `[3]`, one with `[5]`, one without ACL; aliases `[3]` → only the first; default mode (no clause) → all three.
- Two documents `a/b/file` and `a/b/file 2`: update the first's ACL; every chunk of the first changed in both places, none of the second; content and highlight unchanged; a search with the revoked alias no longer returns it.
- Empty ACL → both fields removed; the chunk is invisible in ACL mode.

**Written (2026-12-03).** `OpenSearchFullTextChunkAclUpdateTest` (the request: key, script, normalized params, failures), `OpenSearchAclAliasesMappingTest` (the three mapping cases and an unreachable index), `FullTextAclOnARealIndexTest` (OpenSearch 3 in Testcontainers, skipped without docker: mapping, sorted write, change of one document only in both places, the same ACL again is a noop, removal, a document without chunks, an old index getting the mapping), `FullTextAclToUpdateTest` (the detection rules and the recording of confirmations), `GStoreAclUpdatersTest`, and the ACL cases of `FullTextDisposerMessageReceiverImplTest`. Not written: the `lexicalFilter` mode test and `fromSource` after an update (the real-engine test checks both places in `_source` instead).

**Live (local docker stack in ACL mode, `useAcl=true`).** Two users, one document readable by one; hybrid retrieval on, a query that only the lexical leg can match (an exact rare word). Then change the document's ACL at its source, crawl with the content unchanged, and check the lexical leg follows.

---

## 6. Risks

| Risk | Mitigation |
|---|---|
| An existing index has `acl_aliases` with a type other than `long`. | Logged as ERROR at start (2.1); the fix is a reindex, decided per installation. |
| Two crawls of one data source overlap and their ACL changes arrive out of order: the older ACL wins until the next crawl. | Not built (no `readTime`). The next crawl compares with the confirmed ACL and corrects it. |
| `update_by_query` with `refresh=true` per changed document is costly when many ACLs change in one crawl (or at the first crawl, D13). | Same cost model as the deletions; batch several document codes in one `terms` query if the measure asks for it. |

---

## 7. Machine-readable digest (for LLM agents)

```yaml
plan: acl-fulltext
status: implemented-F1-F3   # branch feature/fulltext-acl; F-4 live check pending
base_commit: 1b8268516
parent_plan: docs/ACL-UNIQUE-SECURITY-MODEL-PLAN.md   # 4.7 / D11, full-text half
rule: "ACL clause only when IGSecurityService.isContentAclEnforced() (ACL_BASED && !admin && !bypass); default mode filters by knowledge base only"
single_decision_point: "GDocumentsSearchServiceImpl.lexicalFilter (callers' FullTextSearchMetaDataFilter.aclAliases are not copied)"
index: { name: kb_chunks, acl_field: "acl_aliases (long, declared)", meta_copy: "meta.GEBO_ACL_ALIASES (flat_object; read-back prefers it)" }
query:
  change: none            # lexicalFilter already applies the rule; every user has aliases
  acl_mode: "terms acl_aliases IN user's READ aliases"
  default_mode: "no ACL clause"
  chunk_without_acl_in_acl_mode: excluded
update:
  method: "IGFullTextIngestionService.updateAclAliases(documentCode, aclAliases) -> long"
  opensearch: "update_by_query term document_code=kbsource:<code>, painless sets/removes acl_aliases AND meta.GEBO_ACL_ALIASES, conflicts=proceed, refresh=true"
  message: "GContentAclChangePayload {contentCode, aclAliases, jobId} via GStoreAclUpdaters (full text only for now; no readTime)"
  receiver: FullTextDisposerMessageReceiverImpl
  ack: "GContentAclHandshakePayload -> ContentAclState {contentCode, fullTextAclAliases} (own collection, overwritten; not a ContentHandshakeData field)"
  detection: "IGContentDispatchingEvaluator.isFullTextAclToUpdate: ACL_BASED && full-text step enabled && (confirmed != reported as sets || (never confirmed && ingested))"
  mode: "ACL mode only; switching to ACL mode writes every document once at the first crawl (D13)"
decisions: [F1 own ack, F2 key document_code, F3 testcontainers IT]
facts_from_architect: ["every user has ACL aliases (2026-12-03)"]
side_finding: "chunks have no PROJECT_ENDPOINT_CODE; project_endpoint_code is empty in the index (affects ACL-UNIQUE plan fact 3 / 4.3)"
phases: [F-1 mapping, F-2 update in place, F-3 detection+ack, F-4 real-engine test+live]
```
