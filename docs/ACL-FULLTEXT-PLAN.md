# Plan: the content ACL on the full-text index (OpenSearch)

> **Status:** implemented on `feature/fulltext-acl` (PR #491, 2026-12-03): the mapping (2.1), the query logging (2.2) and re-ingestion on ACL change (2.3); the live check is still to do. Written 2026-12-03 at `1b8268516`. A first version changed the ACL of the chunks in place; the architect replaced it with re-ingestion (2.3, decision F1).
> **Scope:** the full-text (lexical) part of retrieval, in the security model of today: two modes, `ai.gebo.security.useAcl`. It is the full-text part of `ACL-UNIQUE-SECURITY-MODEL-PLAN.md` 4.7 (decision D11), written so it can ship on its own, before that plan.
> **Rule kept:** a query carries an ACL clause **only in ACL mode**, i.e. when `IGSecurityService.isContentAclEnforced()` is true (`ACL_BASED` policy, the user is not an administrator, no content bypass). In default mode the full-text index is filtered by knowledge base only, as today.
> **Paths** are repository-relative.

---

## 0. Goal and acceptance criteria

**Goal.** In ACL mode, the lexical leg returns exactly the chunks the semantic leg and the knowledge-base browsing would let the user see, and it keeps doing so when a document's ACL changes at its source.

1. **Same rule as the other paths.** In ACL mode, a chunk is returned only when its `acl_aliases` share an alias with the user's READ aliases. Chunks without `acl_aliases` are not returned (as today and as the semantic leg).
2. **Default mode unchanged.** No ACL clause is ever sent in default mode, for administrators, or for a bypassed user. The query side already does this (fact 3) and is not changed.
3. **Current.** In ACL mode, after a publication, the chunks of a document (full text and vectors alike) carry the ACL its source reported at that publication, whether or not its content changed.
4. **One path.** An ACL change goes through the ingestion that already exists: the document is ingested again, as when its content changes. No second write path to the stores.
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

### 2.3 Keeping the ACL current (criteria 3-4): re-ingestion on ACL change

A document's ACL is computed only while a publication reads its data source: the data source's ACL set in Gebo on the root item (`GAbstractContentManagementSystemHandler.createRootItem`), the remote system's permissions on folders and documents (`GAbstractRemoteVirtualFilesystemConsumingService.createVirtualFolder`). So the ACL is kept current where publishing already decides what to ingest again: the re-ingestion filter on hash, modification date and size gets one more condition, the ACL.

- **Recorded.** The ingestion acknowledgement (`GContentEmbeddingHandshakePayload`, built by `GEmbedderImpl` from the document reference that was chunked) carries `aclAliases`, the ACL the chunks were written with, distinct and sorted, empty for none (`GDocumentReferencePayload.normalizedAclAliases`). `ContentHandshakeData` stores it.
- **Sent.** `GIOCContentConsumer` copies it, with hash, date and size, from `lastIngested` into `GDocumentReferencePayload.lastIngestedAclAliases`, and sets `aclChangeReingests` from `IGContentDispatchingEvaluator.isAclChangeReingesting()`, decided once per publication: true only when the platform policy is `ACL_BASED`.
- **Compared.** The chunker (`DocumentChunkingBatchReceiver`) adds `sameAclAsLastIngested` to both of its checks: the one before reading (`unchangedSinceLastIngestion`: date and size) and the one after (`sameTextAsLastIngested`: text hash). Without the second, a document whose ACL alone changed would be read and then discarded. The ACLs are compared as sets.
- **Then** the document goes through the ingestion as a changed one: every store (full text, vectors, graph) rewrites its chunks from the document reference, which carries the new ACL, and the new acknowledgement records it.
- **Default mode.** `aclChangeReingests` is false: the ACL is not looked at, nothing is ingested again for it.
- **Unknown ACL (decision F2).** An acknowledgement recorded before this change has no ACL: in ACL mode it counts as changed, so the first publication after the upgrade ingests every document of the data source once, and repairs the chunks whose ACL is stale today.

### 2.4 What does not change

- What is written at ingestion (fact 1), and that chunks without ACL are invisible in ACL mode (fact 5).
- The knowledge-base filter, collapse by document, the query itself.
- The query translation (2.2).
- The stores: no new operation, no new message, no new collection.

---

## 3. Decisions

| # | Decision | Chosen | Alternative |
|---|---|---|---|
| F1 | How an ACL change reaches the chunks | **Re-ingestion**: the ACL is one more condition of the re-ingestion filter (architect, 2026-12-03) | Change the ACL in place by `update_by_query` with its own messages and recorded state (built first, removed): a second write path, full text only |
| F2 | An acknowledgement without ACL, in ACL mode | **Counts as changed**: one full re-ingestion per data source after the upgrade (architect) | Counts as unchanged: no mass re-ingestion, stale ACLs stay until the content changes |
| F3 | Modes in which an ACL change re-ingests | **ACL mode only** (architect) | Every mode: chunks always current, at a re-ingestion per ACL change even where the ACL filters nothing |
| F4 | Real-engine test | **A Testcontainers OpenSearch test** in `gebo.architecture.opensearch` (test scope only) | A compose layer under `dockers/tests/` run by hand |

Later addition to F1: an administrator can also ask, right after the change, to write the new ACL in place on the contents already ingested, in every store (`SECURITY-MODELS.md` §3.1). The publications go on as decided here.

---

## 4. Work breakdown

| Phase | Content | Files | Status |
|---|---|---|---|
| **F-1. Mapping** | 2.1 and the DEBUG line of 2.2; tests | `OpenSearchIndexBootstrapConfig`, `OpenSearchFullTextChunkSearchService` | done |
| **F-2. Re-ingestion on ACL change** | 2.3 | `GContentEmbeddingHandshakePayload`, `GDocumentReferencePayload`, `ContentHandshakeData`, `IGContentDispatchingEvaluator` + impl, `GIOCContentConsumer`, `DocumentChunkingBatchReceiver` | done |
| **F-3. Live check** | 5, live | local docker stack | to do |

Rules: DEBUG for each decision and call, TRACE for contents, existing logs kept; a full `-am` reactor build before any jar or image test; downstream (pro, enterprise, rassegna) checked with clean builds.

---

## 5. Tests

**Written.**

- `ReingestionChangeDetectionTest` (chunker): in ACL mode a document whose ACL alone changed is read and sent on; the same ACL in another order or repeated is no change; no ACL is the empty ACL; an ACL not recorded counts as changed; outside ACL mode the ACL is not looked at.
- `LastIngestedTest` (content handler): the acknowledgement records the ACL distinct and sorted, the empty list for none; `isAclChangeReingesting` is true in ACL mode only, false without a security service.
- `OpenSearchAclAliasesMappingTest`: the mapping cases on an existing index.
- `FullTextAclOnARealIndexTest` (OpenSearch 3 in Testcontainers, skipped without docker): `acl_aliases` mapped as `long` holds the list, in both places of the chunk; the `terms` filter matches a chunk by any of its aliases; an old index gets the mapping at start.

**Live (local docker stack in ACL mode, `useAcl=true`).** Two users, one document readable by one; hybrid retrieval on, a query only the lexical leg can match. Change the document's ACL at its source, publish with the content unchanged: the document is ingested again and both legs follow.

---

## 6. Risks

| Risk | Mitigation |
|---|---|
| An existing index has `acl_aliases` with a type other than `long`. | Logged as ERROR at start (2.1); the fix is a reindex, decided per installation. |
| The first publication after the upgrade, in ACL mode, ingests every document again (F2): embedding cost and time. | Chosen by the architect; once per data source. |
| Only the vectorization acknowledges an ingestion: a document indexed in full text but not vectorized records no ACL. | It has no acknowledgement either, so it is read again at every publication (existing behaviour). |

---

## 7. Machine-readable digest (for LLM agents)

```yaml
plan: acl-fulltext
status: implemented         # PR #491, branch feature/fulltext-acl; live check pending
base_commit: 1b8268516
parent_plan: docs/ACL-UNIQUE-SECURITY-MODEL-PLAN.md   # 4.7 / D11
rule: "ACL clause only when IGSecurityService.isContentAclEnforced() (ACL_BASED && !admin && !bypass); default mode filters by knowledge base only"
single_decision_point: "GDocumentsSearchServiceImpl.lexicalFilter (callers' FullTextSearchMetaDataFilter.aclAliases are not copied)"
index: { name: kb_chunks, acl_field: "acl_aliases (list of numbers, mapped long, declared)", meta_copy: "meta.GEBO_ACL_ALIASES (flat_object; read-back prefers it)" }
query: { change: none, acl_mode: "terms acl_aliases IN user's READ aliases", default_mode: "no ACL clause" }
acl_change:
  how: "re-ingestion: ACL is one more condition of the re-ingestion filter (hash, modification date, size, ACL)"
  recorded: "GContentEmbeddingHandshakePayload.aclAliases -> ContentHandshakeData.aclAliases (distinct, sorted, [] for none, null = recorded before)"
  sent: "GIOCContentConsumer -> GDocumentReferencePayload.lastIngestedAclAliases + aclChangeReingests (IGContentDispatchingEvaluator.isAclChangeReingesting: ACL_BASED)"
  compared: "DocumentChunkingBatchReceiver.sameAclAsLastIngested in unchangedSinceLastIngestion and sameTextAsLastIngested"
  unknown_acl_in_acl_mode: changed   # F2: one full re-ingestion after the upgrade
  default_mode: "ACL not looked at"  # F3
decisions: [F1 re-ingestion, F2 unknown=changed, F3 ACL mode only, F4 testcontainers test]
side_finding: "chunks have no PROJECT_ENDPOINT_CODE; project_endpoint_code is empty in the index (affects ACL-UNIQUE plan fact 3 / 4.3)"
```
