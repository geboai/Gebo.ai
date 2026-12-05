# Plan: ACL as the only resource security model, always on, with inheritance

> **Status:** being implemented on `feature/ACL-migration` since 2026-12-04. Written 2026-11-30 at `cfb772937`; re-grounded 2026-12-04 at `f86b43a7b` (1.0.8.0-SNAPSHOT). **Section R below overrides every later section it names.**
> **Basis:** `SECURITY-MODELS.md` (how the two models work today), re-grounded for this plan in a second pass over the code. Part 1 lists the facts the design rests on, each with its source.
> **Audience:** the architect who decides (Part 7 holds the open decisions), the developers who implement (Parts 4-6), and LLM agents (Part 10 is a machine-readable digest).
> **Paths** are repository-relative.

---

## R. Re-grounding and decisions of 2026-12-04

Read before the rest: where this section and a later one disagree, this one holds.

### R.1 What the code changed since the plan was written

| # | Fact now | Source | Effect on the plan |
|---|---|---|---|
| R1 | In ACL mode the ACL is a condition of the re-ingestion filter, next to modification date, size and text hash. The ingestion acknowledgement records the ACL the chunks were written with; an acknowledgement without one counts as changed. | PR #491, #492; `DocumentChunkingBatchReceiver.sameAclAsLastIngested`; `ContentHandshakeData.aclAliases`; `GContentDispatchingEvaluatorImpl.isAclChangeReingesting`; `docs/ACL-FULLTEXT-PLAN.md` | **4.7, phase 4, fact 14, decisions D11-D13 and Part 6 change 7 are superseded.** A changed ACL reaches the chunks by re-ingestion. No metadata-only write, no `CONTENT_CODE` index. |
| R2 | **Fact 3 was wrong.** Chunks carry `KNOWLEDGEBASE_CODE`, `PROJECT_CODE` and `CONTENT_CODE`. They do not carry `PROJECT_ENDPOINT_CODE`: the ingestion never writes it, and `project_endpoint_code` is empty in the full-text index. | `GDocumentReferenceIngestionHandlerImpl.manageMetaInfo`; `OpenSearchFullTextChunkIndexService` | The by-data-source filter of 4.3 cannot work. Replaced by R.2. |
| R3 | The data source's ACL already reaches its contents at publication: `createRootItem` copies the data source's `aclAliases` to the root folder, `createVirtualFolder` copies each node's, the document reference carries them, and the ingestion copies them to the chunk metadata. | `GAbstractContentManagementSystemHandler.java:560`; `GAbstractRemoteVirtualFilesystemConsumingService.java:425`; `GDocumentReferenceIngestionHandlerImpl.java:147-148` | This is the mechanism the target keeps (R.2). |
| R4 | Every user has ACL aliases: registered at insert, restored at every OAuth2 sign-in, and set for the administrator created from the configuration. | PR #490, #495 | The alias list of a user is never empty. |
| R5 | The security primitives are now called from 89 places in 36 files (were 88 in 35). | same `git grep` as fact 1 | Appendix A to refresh in the phase that uses it. |

### R.2 Decisions taken by the architect

| # | Decision | Replaces |
|---|---|---|
| A1 | **The architecture is ACL only after this work.** | Goal, unchanged |
| D1 | **A child narrows, never widens** (2.2). | D1, as recommended |
| D3 | **Legacy list fields kept one release**: accepted in input, returned in output, mirrored in Mongo; removed in the next. | D3, as recommended |
| C1 | **The publication computes a content's ACL and puts it on the `GDocumentReference`; the ingestion copies it to the chunk metadata** (R3, already so). A document carries the ACL of its data source, or the one its connector sets. | 2.4, 4.3 filter, 4.7 |
| C2 | **Knowledge base and project are checked at query time**, on `KNOWLEDGEBASE_CODE` and `PROJECT_CODE`, which the chunks carry. The combined ACL of the chain cannot be one alias list under D1 (a user may pass two levels through two different groups), so it is not copied down. | 4.3 filter |
| C3 | **A data source with no ACL of its own: its contents are for administrators only.** No `contentAclPolicy`, no `INHERIT`/`OWN`: every data source behaves as `OWN`. | 2.4, D5, D10 |
| C4 | **An ACL change re-ingests the document** (R1), for every data source once the platform is ACL only. | D11-D13 |
| C5 | **Installations coming from default mode: their existing chunks are ingested again once**, at the first publication after the upgrade, because their recorded ACL is unknown (decision F2 of `ACL-FULLTEXT-PLAN.md`). Until a data source is republished its contents are readable by administrators only. | criterion 4, 5.2 "not touched" |

Consequences to carry into the sections below:

- **Criterion 4** now reads: the porting rewrites no content; the first publication after the upgrade re-ingests each data source once; a change of ACL on a knowledge base or project re-ingests nothing; a change on a data source re-ingests its documents.
- **Content filter (4.3):** `KNOWLEDGEBASE_CODE in readable knowledge bases AND PROJECT_CODE in readable projects AND GEBO_ACL_ALIASES in my READ aliases`, in the three dialects.
- **Porting rule (5.2), decided:** P1 below.

| # | Decision | Replaces |
|---|---|---|
| P1 | **Porting.** Every user's and group's ACL aliases are created where missing. On each object the access lists are transcoded to ACL entries by a migration that runs once, **only where the object's ACL is null or empty**. An object that already has an ACL keeps it as it is. | 5.2 (both tables), "dormant aliases set aside" |
| D2 | **A listed user or group receives every grant the class's checks ask for.** | D2, as recommended |
| D4 | **The unchecked content paths are closed in this work**: `ContentMetaInfosController`, `DocumentContentStreamerController`, `GKnowledgeBaseBrowsingServiceImpl.browse`, the knowledge-graph leg. | D4, as recommended |

| H1 | **Copy-down inheritance.** At creation and at publication each entity takes the ACL of its parent when it is given none of its own, along knowledge base → project → data source → virtual folder → virtual folder → `GDocumentReference`. | C2 for the levels below the knowledge base, C3, 2.2 "empty ACL = inherit" at decision time |
| H2 | **Children follow.** Each entity records whether its ACL is its own or taken from its parent. A change on a parent is copied down to the children that inherit; the documents below are ingested again at the next publication (C4). | fact 4 "rewrites nothing", criterion 4 |
| U1 | **One reusable ACL list component** in the UI replaces the "everyone flag + users list + groups list" component in every editor. When an entity is created, the component shows the ACL **pre-filled with the parent entity's**. | 4.6 |
| N1 | **A root entity is created with `everyone` READ** (chat models, knowledge bases, agents, networks of agents and the other entities without a parent), shown pre-filled in the ACL component and editable. | 2.2 "a root with no ACL is for administrators and its owner", 4.4 seeders row |
| N3 | **Root entities whose use is checked with EXECUTE are created with `everyone` READ + EXECUTE**: agents, networks of agents, remote A2A agents, MCP client configurations (and their tools), the MCP server and A2A server configurations. The others (knowledge bases, chat models, chat profiles, chat rules) get READ only. | N1 for those classes |
| N2 | **Administrators always hold READ, WRITE and EXECUTE and skip every ACL check.** | 2.1 "administrators keep passing at the call sites where they pass today"; the `adminAll` argument of the primitives loses its meaning |
| S1 | **Entities store and carry alias numbers only; no ACL in clear on them.** The UI component reads and sends the entries in clear (principal + grant) through a dedicated REST service that translates with `IGAclCodec`. | 2.3, 4.1 "`acl` on `IAclGrantedResource`", the persistence hook |
| D8 | **Shared chats are re-opened**: the lists of a shared chat are transcoded to READ + WRITE in every installation. | D8, as recommended |
| U2 | **Untouched = inherited.** An ACL saved as pre-filled from the parent is marked inherited and follows it; an edited one is the entity's own. The component shows which, and lets the user go back to "as the parent". | the reading to confirm below |
| L1 | **Legacy lists kept, frozen**: the fields stay on the classes and in Mongo, deprecated; no decision reads them and nothing updates them after the migration. Removed in the next release. | D3 "mirrored in Mongo", 5.3 |
| G1 | **Local commit per phase** on `feature/ACL-migration`, no push. | |
| X1 | **The same changes are made in the downstream products** built on this repository (their model classes, handlers, UIs), after the OSS phases they depend on. | phase 9 "extensions adapted" |
| D6, D9 | Taken as recommended, not asked again: deep search keeps its own order (row, else configuration, else default), only its lists become ACLs; the enforcement gaps outside the model stay a separate work. | D6, D9 |
| N4 | **Root kinds of the downstream products follow N1 and N3**: one that is run is created with `everyone` READ + EXECUTE, one that is only read with `everyone` READ. | N1, N3 for those classes |
| N5 | **A kind that is written to is created for its creator only.** Where using the entity means writing through it (a folder contents are published to), the check asks WRITE, the entity is created with READ + WRITE for who creates it and nobody else, and stays so until an administrator grants others. | N1 for those classes |
| Y1 | **Declarations in yml that name people.** All the users and groups named are unknown: the declaration is closed to all but the administrators, with a warning. Some are unknown: the known ones are granted, with a warning. A user or group created later is granted **when it is created** (`AclPrincipalCreatedEvent`, in the application that creates it; the other services of a split deployment at their next start), not at the next restart. | 5.2 for declarations |
| I1 | **An ACL a connector imports from its source system is the item's whole ACL**: it replaces the copy the item took from its parent folder, it does not widen it. Importing the access rights of a source system is a feature of the downstream connectors; here there is only the seam (`node.getAclAliases()`). | H1 for imported ACLs |
| I2 | **"Grant nothing" is written, not left empty.** When an imported ACL cannot be resolved and the connector's policy is to grant nothing, or when the ACL was read and grants nobody, the item gets the administrators-only entry: left without aliases it would keep its parent's ACL. | C3 for imported ACLs |
| I3 | **An item its source system gives no entries for takes its parent's ACL**, down from the data source, as every other item (H1). | H1 |
| M1 | **The migration step of the published contents runs in every installation**, whatever its mode before: a folder or document without an ACL takes its data source's. | P1 for folders and documents |

Consequences of H1 and H2:

- **A stored ACL is always the effective one.** A check reads the entity's own `aclAliases`; no chain walk at decision time for these levels. "Administrators only" (C3) is what remains when nothing up to the knowledge base has an ACL.
- **A data source of a default-mode installation** has no lists to transcode (P1), so it takes its project's ACL, which takes its knowledge base's: its contents are read by who reads the knowledge base, as before the upgrade, once republished (C5).
- **A marker is needed** on `GProject`, `GProjectEndpoint`, folders and documents: ACL own or inherited. Connector-set ACLs (R3, fact 9) are "own".
- **D1 still holds through the gates that exist**: retrieval checks the knowledge base and then the chunk, so an own ACL on a lower level cannot let in someone the knowledge base refuses.
- **Cost:** changing the ACL of a knowledge base re-ingests, at the next publication, every document below it that inherits.

Nothing open. D7 follows from H1: a project's ACL reaches the documents below it by copy-down.

**Decisions of 2026-12-05**, taken after the upgrade of a real database was tried (R.3, last rows):

| # | Decision | Replaces |
|---|---|---|
| G2 | **Knowledge bases, projects, data sources and what they publish are only read.** Their editors offer `READ` alone; their legacy lists are ported as `READ`; a personal knowledge base grants its owner `READ` (what the owner alone does on it is decided by the user name it is stored with). | D2 for these kinds; the "Read / Write / Use" columns of the knowledge base editor |
| G3 | **Other grants on the contents of a data source are added by the module that needs them**, on the folders and the documents and never on the knowledge base, the project or the data source: a bean of `IGDataSourceContentsAclContributor` returns the entries to add to the root folder's ACL at each publication, and the copy-down carries them below. A change of what is added is a change of the documents' ACL (C4). Nothing here registers one. | — |
| P2 | **A project whose lists said what its parent's say follows the parent.** The migration marks it as inheriting when the ACL of its lists equals the one its parent ends the migration with; a project with lists of its own keeps them as its own. | P1 "the ACL of its lists is its own" for that case |
| A2 | **The mode switch is gone from the code.** `ContentAccessPolicy` and `IGSecurityService.getPlatformContentAccessPolicy()` are removed, with the branches that read them; the data-flow register no longer reports an access model. `ai.gebo.security.useAcl` is still bound for one release, only to warn who sets it. | section 4.4 "`ContentAccessPolicy` stays", phase 10 for these two |
| C6 | **The administrators are told what C5 leaves them to do.** At the end of the migration a system message for the administrators names the data sources that have published documents and must be published again; when, is their choice. An installation whose ingestions all recorded the ACL of their chunks is told nothing. | — |

### R.3 Progress on `feature/ACL-migration`

| Step | State |
|---|---|
| Phase 1: `none` principal (`IAclGrantedAccess.NONE_ACL_UNIQUE_ID`, presets seeded by `AclAliasesDaoImpl`) | written |
| Phase 1: `IGAclCodec` / `AclDecoding` (`gebo.acl.services`), `GAclCodecImpl` (`gebo.architecture.security`), `GAclCodecImplTest` (9 tests) | written, tests pass |
| Phase 1: `IAclInheritingResource` (the `aclInherited` marker) on `GKnowledgeBase`, `GProject`, `GProjectEndpoint`, `GAgentConfig`, `GAgentsNetwork`, `A2ARemoteAgentConfig`, `A2AServerConfig`, `MCPClientConfig`, `BaseMCPObject`, `GeboMCPServerConfig`, `GUserChatSession` | written |
| Phase 1: `everyone` in the single-object check (`AclGrantedAccessorServiceImpl.fromUser(UserInfos)`) | written |
| `GKnowledgeBase.acl` removed (S1). The Angular stubs still list the field until regenerated | written |
| Phase 2: the checks. `GSecurityServiceImpl` decides on the alias numbers only (`isCanAccess`, `isCanDoAction`, the filters); `ai.gebo.security.useAcl` is read by nothing; an empty ACL grants nothing; administrators pass, except at the four call sites that ask not to (visible knowledge bases, personal knowledge bases, shared chat rules, creator-or-granted chats) | written |
| Phase 2: creation and change rules. `IGAclClassPolicy` (one per kind, declared by its module), `IGAclLifecycle` / `GAclLifecycleImpl`, called by `GPersistentObjectManagerImpl` on insert and update, by the declarative seeders, and where code-declared agents and networks are cloned. A root created without ACL takes the one of its kind (N1, N3); a child takes its parent's and is marked inherited; a changed parent is copied down to the children that inherit (H2). To leave a root to the administrators only, an editor sends the `none` principal | written, `GAclLifecycleImplTest` |
| Phase 2: writers. Shared chats, chat rules, deep search settings and rows, personal knowledge bases (owner and its own groups READ, G2), MCP discovery, remote A2A agents, the default chat profile, the waiting-conditions responders: all write and read alias numbers through `IGAclSupport` | written |
| Phase 2: declarations in yml. A declaration cannot name alias numbers: its `accessibleToAll` / `accessibleUsers` / `accessibleGroups` are translated to its ACL at every start (`accessibleToAll: false` with nobody named closes it to all but the administrators); with none of them it takes its parent's ACL, or the one of its kind | written |
| Phase 2: publication. Folder → folder → document copy-down while a data source is crawled (`createChildItem`, `createVirtualFolder`, `GDocumentReferenceFactoryImpl`); entries a connector reads on the source system stay the folder's own. Folders and documents carry no marker: every crawl builds them again | written |
| Phase 2: unchecked readers closed (D4). `ContentMetaInfosController` (a document that is not readable answers as missing; the name search is narrowed to the visible knowledge bases and to the reader's aliases), `DocumentContentStreamerController` (the stored document is streamed, never the location a client sends; a search result only to who may search its source, `ISearchResultAccessCheck`), `GKnowledgeBaseBrowsingServiceImpl.browse` (the container must be readable), the knowledge-graph leg (`readableDocumentCodes`) | written |
| Phase 2: one-time migration (P1). `AccessListsToAclMigration` at application ready: per collection, lists → ACL where the ACL is empty (embedded MCP objects and deep search rows included), then the hierarchical kinds take their parent's, then the modules' steps (`IGAclMigrationStep`): `PublishedContentsAclMigrationStep` gives the folders and documents already published their data source's ACL. The kinds with a parent are gone through in rounds until nothing changes, since a parent is often in another collection. Each collection and step is recorded in `gebo_acl_only_migration` and never done twice | written, `AccessListsToAclMigrationIntegrationTest` |
| Phase 2: REST service of the editors (S1). `AclEntriesController`: `decodeAclAliases`, `encodeAclEntries` | written |
| Data-flow register. `DataEndpointAccess.of` reads the alias numbers; the mechanism reported is always `ACL_ONLY` | written |
| Phase 2: principals created later (Y1). `AclPrincipalCreatedEvent`, published by `GUsersAdminServiceImpl` after a user or group is inserted; `GAbstractDeclaredEntitiesSeeder` stores again the declarations that name it | written, `GAbstractDeclaredEntitiesSeederAclTest` |
| Phase 3: the ACL list component in the UI (U1, U2). `GeboAIAclSettingsComponent` in every editor; `GeboAIDataSourceAclComponent` (the list of a data source beside its project's) in every data source editor, both in the reusable library; stubs regenerated; i18n keys | written, the UI builds; seen in a browser on a new installation: a knowledge base is proposed with everyone READ, a group is added and comes back after saving, a project shows its knowledge base's list as the parent's and follows it when it changes, a list changed on the project becomes its own, the declared networks of agents show everyone READ and use. On the upgraded copy of a real database (see the last row) the data source editors and a list holding a user were opened as well: a data source that follows its project says so, a new data source and a new project wait for their parent's list instead of proposing everyone |
| Phase 4: documentation (`SECURITY-MODELS.md`, the administrator manual for `useAcl` and the declarations) | written; sections 0-10 of this plan are still the text of before the decisions |
| Phase 5: the downstream products (X1, N4, N5, I1-I3) | written on their own `feature/ACL-migration` branches; they build against the UI libraries of this branch. Their integration tests against real ticketing systems in containers were run: publishing and the ACL import pass on all of them. The ACL import first showed two items left readable through their parent folder, now that an item without aliases keeps the folder's ACL: an item the source system shows to nobody and reports with no entries, and an item withheld because a reader could not be resolved, whose record is kept deleted. Decided 2026-12-05: both are for the administrators only, said with an entry of their own; an item the source system tells nothing about still keeps its parent folder's ACL |
| Decisions of 2026-12-05 (G2, G3, P2, A2, C6). `KnowledgeContentAclPolicy.legacyListsGrants` and the knowledge base editor give `READ` only; `IGDataSourceContentsAclContributor`, read by `GAbstractContentManagementSystemHandler.contentsAclOf` for the root folder; `AccessListsToAclMigration.sameAsTheParent` with `IGAclLifecycle.aliasesOnceMigrated`; `ContentAccessPolicy` removed (the compliance screen reads every rule as ACL); `RepublicationNoticeAclMigrationStep` tells through `IGAclMigrationNotice`, implemented over the system messages | written; `AccessListsToAclMigrationIntegrationTest` (5 tests) |
| The same decisions in the downstream products (G2, G3). A product that writes documents through a data source keeps who can write its contents in a list of its own, beside the data source: only `WRITE` entries, given by an administrator in its publishing administration, added to the root folder through `IGDataSourceContentsAclContributor` and so copied on every folder and document at the next publication. Writing asks `READ` on the knowledge base, on the project and on the data source, and `WRITE` in that list, read where it is set so that a change holds at once; the administrators write everywhere. A migration step of the product gives `WRITE` to the readers of the data sources that were published on, where the installation decided on the lists; where it was already on the ACLs the administrators are told which data sources to give writers to. An entry a connector imports for one item still replaces what the item copied, the `WRITE` entries with it. Changing the list changes the ACL of the documents, which are ingested again at the next publication (C4) | written on the products' branches; their unit tests pass, an integration test publishes as a user who is not an administrator (refused, then granted, then the published document carries the entry), and one remote system was published on again; seen in a browser in both products |
| Tests. Unit tests of the whole reactor; of the application's integration tests the ones that share records or touch access (the six that granted through the lists now grant through ACLs, `aclOf` in `AbstractBaseIntegrationTest`) | pass; the continuous integration ran the whole suite of the application on this branch |
| Upgrade of a real database. A copy of a development installation's database (4 knowledge bases, 7 projects, 6 data sources, 105 published folders and documents, vectors and full-text chunks copied beside it) was started with this application, and two more copies with the downstream products, whose own kinds are ported the same way | done: the migration takes less than a second and a second start changes nothing; what was open to all is `everyone` with the grants its kind is checked for (D2), a list of groups stays those groups, a project that had its own lists keeps its own, the data sources and their folders and documents take the project's. As C5 says, a normal user finds nothing until a data source is published again; after it the documents and all their chunks carry the list, and a second publication chunks and embeds nothing. A knowledge base then limited to one user is found and read by that user only; the project told to follow it hands the list to its data source at once and to documents and chunks at the next publication, and until then a document already published is still opened by its code with the list it had |

---

## 0. Goal and acceptance criteria

**Goal.** One security model for every resource: ACL entries (principal + grant). No mode switch. A resource without an ACL of its own takes its access from its parent in the hierarchy. An installation that upgrades is converted automatically and keeps behaving as it did.

**Acceptance criteria.**

1. **One model.** No decision reads `accessibleToAll`, `accessibleUsers` or `accessibleGroups`. `ai.gebo.security.useAcl` no longer changes any decision.
2. **Inheritance.** Granting a group READ on a knowledge base is enough for its members to browse, search and read everything below it, with no other setting.
3. **Backward compatible.** After the automatic porting, for every user, object and action, the decision is the one the installation gave before the upgrade. The exceptions are listed in Part 6 and are each a decision in Part 7. This holds for both kinds of installation: `useAcl=false` (the default) and `useAcl=true`.
4. **No content rewrite.** The porting does not rewrite documents, vectors, full-text entries or graph nodes, and a change of ACL on a knowledge base, project or data source rewrites none of them either.
5. **Extensions keep working.** A content handler that puts ACLs on the folders and documents it ingests keeps compiling and keeps deciding who reads them.
6. **Editable.** Every ACL can be set from the administration UI and from the declarative yml, in clear (principal and grant), never as alias numbers.
7. **A content's own ACL is current.** After a crawl, the chunks of a document carry the ACL its source reported at that crawl, whether or not its content changed (4.7).

---

## 1. Grounding: the facts this plan rests on

Verified in the code for this plan. Facts 1-9 are from the second pass; facts 10-12 restate `SECURITY-MODELS.md`; facts 13-16 were added on 2026-12-01 for 4.7.

| # | Fact | Source | Why it matters here |
|---|---|---|---|
| 1 | The security primitives are called from **88 places in 35 files** of the main code. The full list is in Appendix A. | `git grep` of `isCanAccess`, `filterAccessible`, `isCanDo`, `isCanDoAction`, `filterCanDoAction`, `filterAclCanDoAction`, `checkBeingCreator*`, `isContentAclEnforced`, `setAclAliasesForOwners`, `getPlatformContentAccessPolicy` | The switch is a bounded job: every caller already goes through `IGSecurityService`. |
| 2 | The list fields are read or written directly, outside the security service, in **19 files**: seeders that set `accessibleToAll=true`, chat sharing, MCP discovery, the A2A runtime copy, the userspace service, deep search, the audit support, the data-flow register, and one authorization (`ConditionRespondersAuthorizationImpl.java:107-123`). | `git grep` of the getters and setters | These are the only places that must change besides the service. |
| 3 | Chunks carry `KNOWLEDGEBASE_CODE`, `PROJECT_CODE` and `PROJECT_ENDPOINT_CODE` in every store. Mongo Atlas declares all attributes filterable, Redis declares all of them as metadata fields, OpenSearch indexes `knowledgebase_code` and `project_endpoint_code`, Qdrant and the local store filter on any payload key. | `DocumentMetaInfos.java:32-34, 68-74`; `MongoDBAtlasVectorStoreFactory.java:67`; `RedisVectorStoreFactory.java:68-92`; `OpenSearchFullTextChunkIndexService.java:118-120` | Content can be filtered **by data source** at query time. Inheritance then needs no copy of the ACL on each chunk. |
| 4 | Chunk metadata can be changed by chunk id in two ways, neither ready on every store. (a) This project's own `patchMetadataByIds` changes metadata only and is implemented for Qdrant and the local store; on Mongo Atlas and Redis the wrapper throws. (b) Spring AI 2.1.0 (the version this repository builds on) adds `VectorStore.upsert(List<EmbeddedDocument>)`, implemented by the Qdrant, Mongo Atlas and Redis stores. It replaces the whole row by id and wants the chunk text and its vector from the caller; it is not a metadata-only update, and the interface has no read-by-id to get text and vector back. Nothing in this repository calls `upsert`, the two wrappers every store is used through do not delegate it (the call ends in the interface default, which throws), and the local store does not implement it. | `IGExtendedVectorStore.java:27-29`; `GExtendedVectorStoreWrapper.java:102-115`; `GAccountingExtendedVectorStoreAdapter.java:140-150`; Spring AI 2.1.0 `VectorStore.upsert`, `EmbeddedDocument`, `AbstractObservationVectorStore.upsert`, `QdrantVectorStore.doUpsert`, `MongoDBAtlasVectorStore.doUpsert`, `RedisVectorStore.doUpsert`; root `pom.xml:27` | Copying the effective ACL onto every chunk is possible on every store, but it is new work per store (delegation in the wrappers, an implementation in the local store, and a way to read text and vector back or the cost of embedding again), and a change on a knowledge base then rewrites every chunk under it, plus the full-text index and the document records. This plan resolves inheritance at query time instead and rewrites nothing for it. The one ACL that is written on chunks is the document's own (4.7); the step-by-step check behind that design is in `SECURITY-MODELS.md` 5.5. |
| 5 | Folders and documents store their knowledge base, project and data source (`rootKnowledgebaseCode`, `parentProjectCode`, `projectEndpointReference`), all indexed. | `GAbstractVirtualFilesystemObject.java` | Mongo browsing can use the same by-data-source filter as the chunk stores. |
| 6 | A data source code is unique **within its own type**, not across types: the generator checks only its own repository. Folder codes are built as `kb/project/datasource`. | `GPersistentObjectManagerImpl.java:309-340`; `GAbstractContentManagementSystemHandler.java:550` | Two data sources of different types can share a code. The filter must handle it (4.3). |
| 7 | Knowledge graph hits carry `documentReferenceId` and `knowledgebaseCode`. | `KnowledgeGraphSearchResult.java` | The graph leg, unfiltered today, can be filtered after the search. |
| 8 | Two upgrade jobs already exist and set the pattern: idempotent, restartable, safe with several nodes, run at application start, never fail the start, read raw documents when the entity no longer declares the field. | `VirtualFilesystemUniqueIdBackfill.java`; `UserPasswordSecretMigration.java` | The porting follows the same pattern. |
| 9 | **Extensions use the ACL seam today.** Handler subclasses override `createVirtualFolder` / `createDocumentReference` and set `aclAliases` on what they build; at least one deployment runs with `useAcl=true`, per-document ACLs and an `IGContentAclBypass` bean. They also call `isCanDo(…, WRITE)` on knowledge bases, projects and data sources, `isCanDo(…, EXECUTE)` on their own classes, and `isCanAccess` on projects and chat profiles. | Search of the downstream repositories that build on this one | `aclAliases` must stay the stored field, the primitives must keep their signatures, and "a content with its own ACL" must keep meaning what it means today. |
| 10 | In default mode the grant type is ignored (`isCanDo` → `isCanAccess`), and data sources and contents are not filtered. | `IGSecurityService.java:128-137`; `GSecurityServiceImpl.java:324-326, 449-451` | Today a list member holds every grant. The porting must reproduce that (5.2). |
| 11 | In ACL mode an empty ACL means "nobody but administrators" for data sources, folders, documents and chunks. | `GSecurityServiceImpl.java:333-335`; `GKnowledgebaseVisibilityServiceImpl.java:291-294` | Under inheritance an empty ACL means "as the parent". Installations that were in ACL mode need a way to keep the old meaning (4.3, 5.2). |
| 12 | `GKnowledgeBase` already has `acl`, a list of principal + grant in clear, set by the declared-KB seeder and read by nothing. | `GKnowledgeBase.java`; `GeboDeclaredKnowledgeBasesSeeder.java:85-90` | The in-clear shape of an ACL already exists in the model and in the yml. The plan generalizes it. |
| 13 | `CONTENT_CODE`, the code of the `GDocumentReference`, is on every chunk a document produced: the content chunks, the file name, title and author vectors (they copy the contents' metadata), and the full-text chunks as `content_code`, an exact `keyword` field. It was always written; `GEBO_UNIQUE_ID` was added later. The stored id of a chunk is not in its metadata and cannot be named by a filter in any store. | `GDocumentReferenceIngestionHandlerImpl.java:101-103`; `DocumentIdentityVectors.java:142-143`; `OpenSearchFullTextChunkIndexService.java:122`; `OpenSearchIndexBootstrapConfig.java:74`; `SECURITY-MODELS.md` 5.5 | The chunks of a document can be addressed from the document alone, in every store, old chunks included. |
| 14 | A document that did not change is discarded before vectorization and indexing (same date and size, or same text hash), and neither test looks at the ACL. The acknowledgement record of an ingestion (`ContentHandshakeData`) holds the code, the hash, the dates and the size, not the ACL. The content consumer reads that acknowledgement for every document of a crawl. | `DocumentChunkingBatchReceiver.java:56-65, 92-94, 145-160`; `ContentHandshakeData.java:37-64`; `GContentEmbeddingHandshakePayload.java:64-70`; `GIOCContentConsumer.java:189-194` | Today a changed ACL never reaches the chunks of an unchanged document. The place that can notice the change, at no extra query, already exists. |
| 15 | A deletion of documents is sent from the content consumer to every store module this node can reach (vectorization, knowledge graph, full text), in the monolith and in the microservices alike; each module applies it to its own store. | `GStoreDisposers.java`; `GIOCContentConsumer.java:308-317`; `VectorizatorDisposerMessageReceiverImpl.java`; `FullTextDisposerMessageReceiverImpl.java` | The path for "change something on the stored chunks of these documents without reading their content" exists and is the model for 4.7. |
| 16 | No store has an index made for selecting chunks by `CONTENT_CODE` outside a search. Qdrant: this repository creates no payload index. Mongo Atlas: the fields are declared in the Atlas search index only; the collection has no regular index on `metadata.CONTENT_CODE`. Redis: every metadata field is declared `TEXT`, so equality is rendered as a full-text clause. OpenSearch: `content_code` is a `keyword`. The Qdrant client in use (1.18.0) can set and delete payload keys by filter. | `gebo.ragsystem.vectorstores` (no `createPayloadIndex`, no regular index); `MongoDBAtlasSearchIndexReconciler.java`; `RedisVectorStoreFactory.java:68-74`; Spring AI `RedisFilterExpressionConverter.doField`; `QdrantClient.setPayloadAsync(…, Filter, …)`, `deletePayloadAsync(…, Filter, …)` | A write selected by `CONTENT_CODE` works on every store, but on Qdrant and Mongo Atlas it reads the whole collection unless an index is added (decision D12), and on Redis the match must be checked for exactness. |

---

## 2. Target model

### 2.1 What an ACL is

- **Entry:** a principal and a grant.
  - Principals: `user:<username>`, `group:<groupCode>`, `everyone:everyone@gebo.ai`, and one new reserved principal `none:none@gebo.ai` ("nobody": an ACL holding only it matches no user).
  - Grants: `READ`, `WRITE`, `EXECUTE`, unchanged.
- **Stored form:** `aclAliases`, the list of integers, unchanged. Content filters need it, and extensions write it.
- **Edited form:** `acl`, the list of entries in clear, on every resource that has an ACL. The server translates between the two in one place (4.1). Clients never send alias numbers.
- **Administrators** keep passing by role, at the call sites where they pass today. The plan does not change who an administrator can reach.
- **Owners** keep their rules (`checkBeingCreator`, the owner of a personal knowledge base, the owner of a chat). The plan does not change them.
- **Content bypass** (`IGContentAclBypass`) stays as it is: a registered bean lets a user read every knowledge content.

### 2.2 The inheritance rule

Recommended rule (decision D1): **a child narrows, never widens.**

> A user may do an action on an object when, on the path from the root of its hierarchy down to the object, **every level that has an ACL of its own grants that action to the user**, and at least one level has one.

Consequences:

- **Empty ACL = inherit.** An object with no ACL of its own is reachable exactly by those who reach its parent.
- **Own ACL = restriction.** Putting an ACL on a project inside a knowledge base keeps out part of the knowledge base's readers. It cannot let in someone the knowledge base refuses.
- **A root with no ACL** is reachable by administrators and its owner only.
- **To close an object to everybody but administrators**, give it the `none` principal.

Why this rule and not "the nearest ACL wins":

- It is what the code already does wherever it has two levels. Retrieval gates on the knowledge base and then on the chunk (`GRagChatServiceImpl.java:174-179`). Browsing gates level by level. MCP tools need both the client configuration and the tool to pass (`MCPToolsExporterImpl.java:98-99, 162`).
- It makes the porting safe. A project created by the UI carries `accessibleToAll=true` with no picker to change it (fact from `SECURITY-MODELS.md` 4.2). Under "nearest wins" that default would open the project's documents to everyone inside a restricted knowledge base. Under "narrows only" it changes nothing.
- It needs no copy of the effective ACL on the leaves (facts 3 and 4).

### 2.3 The hierarchies

| Hierarchy | Levels, root first | Parent link | Notes |
|---|---|---|---|
| **Knowledge content** | knowledge base → project (→ sub-project) → data source → folders and documents → chunks | `GProject.rootKnowledgeBaseCode`, `GProject.parentProjectCode`, `GProjectEndpoint.parentProjectCode`, `GAbstractVirtualFilesystemObject.projectEndpointReference` | A knowledge base is always a root, also when it has `parentKnowledgebaseCode`: child knowledge bases are decided on their own today, and personal ones hang under shared ones. Contents follow the data source's content policy (2.4). |
| **MCP client** | client configuration → tool, prompt, resource | embedded lists of `MCPClientConfig` | Today a tool copies the configuration's security when discovered and never follows it afterwards. With inheritance a tool with no ACL follows its configuration. |
| **Chat** | chat session → uploads, generated resources, library instances, session rules, feedback | each holds the session code | Already gated on the session. Nothing new but the model. |
| **Flat (a root with no children)** | chat profile, chat model, shared chat rule, agent, agents network, MCP server configuration, A2A server configuration, A2A remote agent | none | Classes of extensions that implement the same interfaces are flat too unless they declare a parent (4.2). |
| **Deep search** | one configuration with per-source rows | `DeepSearchConfig.dataSourcesAccesses` | Not a chain. It keeps its order: the row if it is configured, else the configuration, else `externalSourceSearchEnabledByDefault` (decision D6). Only the lists become ACLs. |

### 2.4 Contents: the data source's content policy

A new field on the data source, `GProjectEndpoint.contentAclPolicy`:

| Policy | Meaning | Who gets it |
|---|---|---|
| **`INHERIT`** (default) | Folders and documents have no ACL of their own. Who reaches the data source reaches all of it. | Every data source created after the upgrade, and every data source of an installation that was in default mode. |
| **`OWN`** | Each folder and document carries its own ACL, set by its content handler. A user needs the data source **and** a matching entry on the content. A content with no ACL is for administrators only. | Data sources whose handler supplies ACLs, and every data source of an installation that was in ACL mode (this is exactly its behaviour today, fact 11). |

Why a policy and not one rule for all:

- Installations in default mode have millions of chunks with no ACL. They must be readable through inheritance, without rewriting them (criterion 4).
- Installations in ACL mode, and handlers that import native permissions, rely on "no ACL = nobody": a document whose permissions could not be resolved must not fall back to the data source's readers.
- A single field on the data source separates the two cases, and the filter (4.3) stays `IN` / `AND` / `OR`, which every store supports (fact 3).

Safety net (decision D5): if a content arrives with an ACL for a data source that is `INHERIT`, the ingestion does not ignore it. It switches the data source to `OWN`, logs a warning and records an audit event. The switch fails closed: contents of that data source without an ACL become administrators-only until the administrator decides.

---

## 3. What changes for the people who use it

| Who | Today | After |
|---|---|---|
| Administrator, any editor | "Everyone uses" + groups + users | An ACL editor: rows of principal (everyone, a group, a user) and grants, and an "as the parent" state when the ACL is empty, showing who the parent lets in |
| Administrator, data source editor | no access setting at all | The ACL editor and the content policy |
| Administrator, project editor | controls with no picker | The ACL editor |
| Administrator, MCP client | per-tool permission dialog | Same dialog with the ACL editor; a tool left empty follows the client |
| User, personal knowledge base | "Accessible from groups" | Same control. It writes READ entries for the chosen groups. The server now checks the groups are the user's own |
| yml declarations | `accessibleToAll`, `acl` on knowledge bases | `acl` in clear on every declared object. `accessibleToAll` and the lists keep working for one release (decision D3) |
| REST clients, generated stubs | lists in the payloads | `acl` in the payloads. The lists are still accepted and still returned for one release (decision D3) |

---

## 4. Design

### 4.1 One codec: entries in clear ⇄ stored aliases

- **`IGAclCodec`** in `gebo.architecture.security`:
  - `toAliases(entries)`: finds the alias of each entry, creating the alias record when the principal exists and the record is missing. It refuses an unknown principal with a clear error. An empty list is valid and means "as the parent".
  - `toEntries(aliases)`: resolves the integers; an alias that no longer resolves is reported, not shown.
  - `fromLists(toAll, users, groups, grants)`: the legacy translation, used by the porting and by the compatibility input (D3).
- **Where it runs.** In one persistence-level hook for the configuration classes (Spring Data MongoDB entity callbacks before save and after load), so no controller has to call it. Embedded objects (MCP tools, deep-search rows) are walked by the hook of their root. Content nodes are not decoded on load: there are too many, and the UI reads a content's ACL through one dedicated call.
- **`IAclGrantedResource`** gains `getAcl()` / `setAcl()`. `aclAliases` stays, server-maintained. A payload that carries `acl` wins over one that carries only lists.
- This fixes three gaps of today at once: `setAclAliases` cannot clear an ACL, drops unknown principals silently, and has no "everyone".

### 4.2 One decision: the chain resolver

- **`IGAclHierarchy`**: for a resource, its parent. One implementation per hierarchy of 2.3, registered as beans, so an extension can declare the parent of its own classes. A class with no implementation is flat.
- **`GSecurityServiceImpl`** keeps every method signature (fact 9) and changes its body:

| Primitive | After |
|---|---|
| `isCanDo(x, adminAll, grants…)` | the chain rule of 2.2 |
| `isCanDoAction(x, adminAll, grants…)` | same as `isCanDo`. It was `true` in default mode and alias-only in ACL mode |
| `filterCanDoAction`, `filterAclCanDoAction` | the same decision for each element, resolving the parents once per call. No fallback to lists |
| `isCanAccess(x, adminAll)`, `filterAccessible` | deprecated; `isCanDo(x, adminAll, READ)`. `IGObjectWithSecurity` classes all implement `IAclGrantedResource` after this plan |
| `isContentAclEnforced()` | `!admin && !bypass` |
| `getPlatformContentAccessPolicy()` | deprecated; always `ACL_BASED` |
| `checkBeingCreator`, `checkBeingCreatorOrGranted` | unchanged; the "granted" part now uses the chain rule |
| `setAclAliases`, `setAclAliasesForOwners` | kept, implemented on the codec |

- **`everyone` is honoured everywhere.** `AclAccessCheck` is always given the accessor that carries the `everyone` principal. Today the single-object check uses the one that lacks it (`AclGrantedAccessorServiceImpl.java:86-127`).
- **Direct readers of the lists** (fact 2) move to the service: `ConditionRespondersAuthorizationImpl`, `GExternalSearchSecurityServiceImpl`, `DataEndpointAccess`, `ConfigurationAuditSupport`.

### 4.3 Contents: one access resolver for every path

**`IGContentAccessResolver`** in `gebo.core.contents.security`, next to the visibility service that already serves all these callers.

- `readableDataSources(knowledgeBaseCodes)`: the data sources the current user reaches through the chain, split by content policy. It is computed from the configuration objects only (knowledge bases, projects, data sources), which are few.
- The filter it produces, for a user who is neither administrator nor bypassed:

```
(dataSource ∈ readable INHERIT ones)
OR
(dataSource ∈ readable OWN ones  AND  aclAliases ∈ my READ aliases)
```

- The same filter in three dialects:
  - Mongo criteria on `projectEndpointReference.code` and `aclAliases`, for folders and documents;
  - a Spring AI filter expression on `PROJECT_ENDPOINT_CODE` and `GEBO_ACL_ALIASES`, for the vector stores;
  - OpenSearch `terms` on `project_endpoint_code` and `acl_aliases`.
- **Data source codes that are not unique** (fact 6): when two readable-or-not data sources share a code, the filter names them by project and code (`PROJECT_CODE` + `PROJECT_ENDPOINT_CODE`). If that still cannot tell them apart, the ambiguous one is left out and logged.
- `canRead(document)` and `filterReadable(documentCodes)` for the paths that hold a document instead of running a search.

Who calls it:

| Path | Today | After |
|---|---|---|
| The 9 retrieval and search paths (`GRagChatServiceImpl`, `GDocumentsSearchServiceImpl`, `InternalKnowledgeLLMAssistedRetrieveServiceImpl`, the four agent tools, `GeboUserKnowledgeBaseSemanticSearchController`, `GSemanticSearchDocumentsCachedDaoImpl`) | each builds its own alias filter when `isContentAclEnforced()` | each asks the resolver for the filter |
| `GKnowledgebaseVisibilityServiceImpl` (data sources, roots, folders, documents, `visibleCriteria`) | alias filter in ACL mode, none in default mode | the resolver |
| Knowledge graph leg (`GDocumentsSearchServiceImpl.java:315-319`) | no filter | `filterReadable` on the hits' `documentReferenceId` (fact 7) |
| `ContentMetaInfosController`, `DocumentContentStreamerController`, `GKnowledgeBaseBrowsingServiceImpl.browse` | no check | `canRead` / the resolver's scope (decision D4: these are gaps of today that an always-on model has to close) |
| `GeboMcpResourcesProvider` | `isCanDo` and `isCanDoAction` level by level | unchanged calls; they now follow the chain |

What stops being needed:

- copying the data source's aliases onto the root folder (`GAbstractContentManagementSystemHandler.java:560`);
- the everyone-READ alias a declared data source receives so that its documents "inherit" it (`GAbstractDeclaredDataSourcesSeeder.java:310-317`): a declared data source with no ACL simply follows its project.

What stays exactly as it is: a handler that sets `aclAliases` on a folder or a document (fact 9), and the copy of a document's aliases onto its chunks (`GDocumentReferenceIngestionHandlerImpl.java:147-148`). Section 4.7 keeps that copy current when the source changes the ACL of a document it does not otherwise change.

### 4.4 The classes

| Class | Change |
|---|---|
| `GKnowledgeBase`, `GProject` | `acl` generalized; lists deprecated |
| `GProjectEndpoint` | `acl`, `contentAclPolicy` |
| `GChatProfileConfiguration`, `GBaseChatModelConfig`, `GChatRule`, `DeepSearchConfig` and its rows | gain `aclAliases` + `acl` (they have only lists today); lists deprecated |
| `GUserChatSession` | sharing writes entries (READ + WRITE) instead of lists (`GChatSessionLifeCycleServiceImpl.java:205-206, 265-302`) |
| `GAgentConfig`, `GAgentsNetwork`, `MCPClientConfig`, `BaseMCPObject`, `GeboMCPServerConfig`, `A2AServerConfig`, `A2ARemoteAgentConfig` | `acl`; lists deprecated |
| `GContentManagementSystem`, `GCategory` | keep their unused `aclAliases`; out of scope |
| Everything that sets `setAccessibleToAll(true)` (agents and networks seeders, default chat profile, fast LLM setup, declared knowledge bases and projects, deep search default, setup wizards) | sets `acl = [everyone + the class's grants]` |
| `UserspaceService` | personal knowledge base: owner entries + READ for the chosen groups, after checking they are the user's groups |
| `McpClientManagementServiceImpl.applySecurity` | stops copying the configuration's security onto discovered items |
| `GeboMCPServerAdminController.setMcpServerAccessAcls` | kept for compatibility, implemented on the codec |

### 4.5 The switch

- `ai.gebo.security.useAcl` becomes a deprecated property. It is read once, by the porting, to learn how the installation behaved (5.1). After the porting it has no effect; a start with it set logs one line saying so.
- `ContentAccessPolicy` stays as an enum for the data-flow register and for extensions that read it. The register always reports `ACL_BASED`, and its "users and groups" rule kind disappears.

### 4.6 UI

- **A shared ACL editor** in `gebo-ai-reusable-ui`, in place of `gebo-ai-access-control`. The empty stub `controls/acl-settings-component` is where it goes. It shows:
  - rows of principal and grants, with only the grants the class uses;
  - the "as the parent" state, with the parent's effective access read-only;
  - entries whose principal no longer exists, to remove.
- Used in every editor that has the picker today (knowledge base, chat profile, the 8 chat-model editors, agent, agents network, MCP client and its per-item dialog, MCP server, A2A client and server, deep search), and added to the project and data source editors, which have none.
- The data source editor gains the content policy.
- The compliance "Who can access it" dialog drops the two-mode wording.
- Every new control ships its `en.json` keys; the REST stubs are regenerated; every controller method added is named `<operation><HandledType>`.

### 4.7 Keeping a content's own ACL current on its chunks

**Scope.** Data sources with policy `OWN`. In an `INHERIT` data source the ACL on the chunks is not read (4.3), so nothing is propagated there. Folders need nothing: they are records only, saved at every crawl.

**The defect it closes** (fact 14; `SECURITY-MODELS.md` 5.5, gap 22). The source revokes or grants access to a document without touching its content. The document record gets the new ACL at the next crawl. The chunks do not, because an unchanged document is discarded before vectorization, and search filters on the chunks. A revoked reader keeps finding the document.

**The key: `CONTENT_CODE`** (fact 13). The chunks are selected by the code of the document. The vectorization records (`GVectorizedContent`) are not consulted. This reaches every chunk the document has in a store, including chunks a record no longer lists.

**The write: metadata only.** One key is set, `GEBO_ACL_ALIASES` (`acl_aliases` in the full-text index). No text is read, no vector is read or computed, no chunk is created or deleted. Spring AI `upsert` is not used: it replaces whole rows, needs the stored vectors, and a read-back through search loses metadata on Redis (`SECURITY-MODELS.md` 5.5).

#### Flow

1. **Detect, at the crawl.** `ContentHandshakeData` gains `aclAliases`: the ACL as it is on the chunks. It is filled from the document reference when the vectorization acknowledges an ingestion (the acknowledgement is already built from the reference). `GIOCContentConsumer` already reads the last acknowledgement of each document; it compares that ACL, as a set, with the one the source just reported.
2. **Send.** When they differ, the consumer sends a content-ACL-change message (document code, new ACL, job id) the way deletions are sent today (fact 15), to the store modules this node can reach. The document then goes on through the ingestion as usual.
3. **Apply.**
   - Vectorization module: for every configured embedding model, one write on that model's vector store, selected by `CONTENT_CODE`. A store that holds nothing for the document is a no-op.
   - Full-text module: one update by query on `content_code`.
   - Knowledge graph: nothing. It holds no ACL; its hits are filtered by document (4.3).
4. **Acknowledge.** The vectorization module answers, and the acknowledgement's `aclAliases` is updated. A write that failed leaves it as it was, so the next crawl sends the change again.

**An ACL that became empty** removes the key, which is what an ingestion without ACL writes. Under `OWN` that means administrators only (2.4).

**Next to a re-vectorization of the same document** the write is harmless: it selects by document and sets one key, so it cannot bring back a deleted chunk, and the chunks a re-vectorization writes carry the same ACL. This is the reason for a metadata-only write selected by document, and the main difference from an `upsert` by id.

**To settle in this phase:** whether two crawls of the same data source can overlap. If they can, an older message could be applied after a newer one; the message then carries the time the ACL was read and the receiver ignores an older one. Not verified yet.

#### Per store

| Store | The write | State today | Needs |
|---|---|---|---|
| Qdrant | set payload (or delete the key) by a filter matching the payload key `CONTENT_CODE` | client supports it; not used in this repository | the call in `QdrantMetadataService`; a keyword payload index on `CONTENT_CODE` (D12) |
| Mongo Atlas | an update of `metadata.GEBO_ACL_ALIASES` on the documents whose `metadata.CONTENT_CODE` is the code | not implemented | a store-specific wrapper as Qdrant has (`QdrantVectorStoreFactory.java:89-99`); a regular index on `metadata.CONTENT_CODE` (D12) |
| Redis | find the keys whose `CONTENT_CODE` matches, keep those whose stored `CONTENT_CODE` equals the code exactly, write one path of each JSON document | not implemented | a store-specific wrapper; the exactness check, until equality on a `TEXT` field is tried on a live Redis (fact 16) |
| Local store | in memory over the stored contents, then flush | by ids only (`GeboLocalVectorStore.java:267`) | the same by filter |
| OpenSearch (full text) | update by query, term on `content_code`, setting or removing `acl_aliases` | not implemented; the service can only index whole chunks or delete | a new method on `IGFullTextIngestionService` |

#### New code

- `IGExtendedVectorStore.patchMetadataByContentCode(contentCode, keysToSet, keysToRemove)`, returning how many chunks it changed. Both wrappers delegate it (`GExtendedVectorStoreWrapper`, `GAccountingExtendedVectorStoreAdapter`).
- The four implementations above, and the full-text method.
- The message and its sender, next to `GStoreDisposers`; its handling in the vectorization and full-text store receivers.
- `aclAliases` on `ContentHandshakeData` and on the acknowledgement payload; the comparison in `GIOCContentConsumer`.
- Logs: DEBUG for each detection, message and write with the chunk count; TRACE for the ACL values.

#### What it does not do

- It does not recompute vectors. The embedding models format a chunk with its metadata, so a stored vector was computed from a text that included the ACL of that time (`SECURITY-MODELS.md` 5.5). That has no effect on who can read the chunk and is left as it is.
- It does not react to a change of ACL on a knowledge base, project or data source. Those are resolved at query time (4.2, 4.3).

---

## 5. Automatic porting

### 5.1 Mechanics

- **One porting unit per owner module.** Each module that owns a collection ports it, where its repositories are local. This works unchanged on the monolith and on the microservices, where the alias records are reached through the existing `IAclAliasesDao` client.
- **It learns the previous behaviour once.** The first run reads `ai.gebo.security.useAcl` and writes it to a state record (`SecurityModelPortingState`: previous mode, per-collection progress, start and end). Later runs read the record, never the property, so changing the property afterwards cannot re-port.
- **Idempotent and restartable.** A ported object carries a marker; an object is converted only while it lacks it (the pattern of fact 8). Several nodes starting together convert each object once.
- **Before any request is served.** Unlike the two existing backfills, a half-ported installation would decide wrongly. The configuration collections are small, so the porting runs synchronously at start. Until the state record says a collection is complete, non-administrators are refused on it (fail closed) and a clear message is logged.
- **Nothing is lost.** The values replaced or cleared (dormant aliases, see 5.2) are saved in a backup collection, and the list fields are left in place (D3).
- **Report.** One audit event and one log summary per collection: objects ported, entries created, principals that no longer exist (skipped and named), dormant aliases set aside, and every object whose effective access changes (Part 6).
- **Never fails the start.** A collection that cannot be ported stays closed to non-administrators and is reported.

### 5.2 Conversion rules

**From an installation in default mode (`useAcl=false`).** Lists decided and grants were ignored (fact 10), so a list member becomes an entry with every grant the class's checks ask for. Aliases present on objects were never consulted, so they are set aside, not activated.

| Object | Conversion |
|---|---|
| Knowledge base | lists → entries with READ, WRITE, EXECUTE. Nothing in the lists → no ACL (administrators and owner only, as today) |
| Project | lists → entries with READ, WRITE, EXECUTE. Nothing in the lists → no ACL, i.e. as the knowledge base. This matches retrieval, which ignores project lists today |
| Data source | dormant aliases set aside → no ACL; `contentAclPolicy = INHERIT` |
| Root folders | dormant alias copies cleared (one per data source) |
| Folders, documents, chunks, graph | **not touched** |
| Chat profile, chat model, shared chat rule, deep-search configuration and rows | lists → entries with READ |
| Chat session | lists → entries with READ and WRITE |
| MCP client and its tools, prompts, resources | lists → entries with READ and EXECUTE. An item whose lists equal its configuration's → no ACL (follows it) |
| MCP server, A2A server | lists → entries with READ and EXECUTE |
| Agent, agents network, A2A remote agent | lists → entries with READ and EXECUTE |
| Classes of extensions with lists | lists → entries with READ, WRITE, EXECUTE, unless the extension registers its own rule |

**From an installation in ACL mode (`useAcl=true`).** Aliases decided; lists counted only where READ fell back to them.

| Object | Conversion |
|---|---|
| Knowledge base, project | existing aliases kept, plus lists → entries with READ |
| Data source | aliases kept. No aliases → the `none` principal (hidden to non-administrators today). `contentAclPolicy = OWN` |
| Folders, documents, chunks, graph | **not touched**: they keep deciding by their own aliases |
| Chat profile, chat model, shared chat rule, deep search | lists → entries with READ (these never depended on the mode) |
| Chat session | lists → entries with READ and WRITE (see Part 6, change 3) |
| MCP client and items, MCP server, A2A server, agents, networks, A2A remote agent | existing aliases kept. Lists **not** converted: they were ignored for these checks |

### 5.3 Downgrade

For one release the list fields stay on the classes and in Mongo, filled from the ACL on every save (D3). An installation rolled back to the previous version finds its lists and behaves as before, for the principals with READ. The release after removes the fields and unsets them.

---

## 6. What changes at upgrade, and what does not

**Identical after the porting** (criterion 3):

- who sees which knowledge base, project, chat profile, chat model, shared rule and external search source;
- what a chat retrieves, in both kinds of installation;
- who can use which MCP tool and connect to which MCP or A2A server;
- who opens which chat;
- what administrators and owners can do;
- what a content bypass lets through.

**Different, on purpose.** Each is small. Changes 1-6 are reported by the porting for the objects it touches; change 7 is logged at the crawl, with counts.

| # | Change | Why | Decision |
|---|---|---|---|
| 1 | A project with restrictive lists now also restricts search and retrieval of its documents. Today only browsing honours them. | The chain is one rule for every path. Such projects can exist only through REST or yml: the UI has no picker. | D7 |
| 2 | `ContentMetaInfosController`, `DocumentContentStreamerController`, raw browsing and the knowledge-graph leg start checking access. | They check nothing today; an always-on model cannot leave them open. | D4 |
| 3 | Installations in ACL mode: people a chat was shared with can open it again. | Today they are locked out but can still answer the agent's questions in it, which is inconsistent. Sharing was a deliberate grant. | D8 |
| 4 | Installations in ACL mode: `everyone` entries are honoured by the MCP and A2A server gates and by MCP content reads. | Today the single-object check ignores them while the list filters honour them. | none: it is a defect |
| 5 | A personal knowledge base can be shared only with the user's own groups. | The server does not check it today. | none: it is a defect |
| 6 | An MCP tool with the same access as its client follows the client from now on. | Inheritance; today the copy is taken once at discovery. | none |
| 7 | Data sources with policy `OWN`: a document whose ACL changed at its source gets the new ACL on its chunks at the next crawl, also when its content did not change. At the first crawl after the upgrade the ACL of every document of such a data source is written once on its chunks, because the ACL they carry was never recorded. | Today the chunks keep the ACL they were written with, so a revoked reader keeps finding the document (4.7). | D11 (decided), D13 |

**Not changed by this plan** although the analysis found them: agents and networks whose access is never enforced, a chat model usable by its code whatever its access, the unfiltered chat-profile lookup, admin reach that differs by call site, the creator-only edit of MCP and A2A clients. They become ordinary ACL checks to add or not once the model is one (decision D9).

---

## 7. Open decisions

| # | Decision | Recommended | Alternative and its cost |
|---|---|---|---|
| D1 | Inheritance rule | **A child narrows, never widens** (2.2) | "The nearest ACL wins": a child can open what its parent closes. It needs the effective ACL copied on every document and chunk and updated when a parent changes, which is new work on every vector store and a rewrite of every chunk under the changed parent (fact 4), and the porting must special-case the projects' `accessibleToAll=true` default |
| D2 | Grants a list member receives at porting, default mode | **Every grant the class's checks ask for** (5.2): identical behaviour | Least privilege per class (READ only on knowledge bases, for instance): cleaner, but flows that ask WRITE or EXECUTE today and pass on the lists stop working until re-granted |
| D3 | Legacy list fields | **Kept one release**, accepted in input, returned in output, mirrored in Mongo; removed in the next | Removed at once: simpler code, but old clients, old yml and a rollback break |
| D4 | Close the unchecked content paths in this plan | **Yes** (Part 6, change 2) | Separate work: the model would be "always on" with file content still readable without a check |
| D5 | A content arriving with an ACL in an `INHERIT` data source | **Switch the data source to `OWN`, warn, audit** (2.4) | Refuse the content, or ignore its ACL. Ignoring is unsafe: the content would be readable by everyone who reaches the data source |
| D6 | Deep search | **Keep its own order** (row, else configuration, else default) | Make it a chain: rows could then only narrow the configuration, which changes configurations that use both |
| D7 | Projects' restrictions apply to retrieval too | **Yes** | Port restrictive project lists as "no ACL" to keep retrieval as today: the restriction an administrator wrote would then do nothing anywhere but browsing |
| D8 | ACL-mode installations: re-open shared chats to the people they were shared with | **Yes** | Keep them locked out: then condition answering must be closed too, to be consistent |
| D9 | Enforcement gaps outside the model (Part 6, last paragraph) | **Separate, after this plan** | Bundle them: larger change, harder to prove "identical after porting" |
| D10 | Installations in ACL mode: data sources become `OWN` | **Yes**: exactly today's behaviour | `INHERIT`: every document without an ACL becomes readable by the data source's readers, a widening nobody asked for |
| D11 | A document's own ACL changes at its source while its content does not | **Decided 2026-12-01: propagate it, selecting the chunks by `CONTENT_CODE`**, with a metadata-only write per store and on the full-text index (4.7) | Not taken: Spring AI `upsert` (whole rows, needs the stored vectors, unsafe on Redis as read through search); selecting by the ids of the vectorization records (misses chunks a record lost); leaving it as today |
| D12 | How the stores find the chunks of one document for that write (fact 16) | **Add an index on `CONTENT_CODE`**: a keyword payload index on Qdrant, a regular index on `metadata.CONTENT_CODE` on Mongo Atlas. Built once per collection, in the background, on existing installations | No index: each changed document costs one read of the whole collection on those two stores. Or select by the recorded ids on those two stores only: no index, but chunks a record lost are not reached |
| D13 | Documents whose ACL on the chunks is unknown (everything ingested before this change), in `OWN` data sources | **Write the ACL once at the first crawl after the upgrade**: it also repairs the chunks that are stale today | Treat unknown as unchanged: no cost at the first crawl, but chunks that are stale today stay stale until the ACL changes again |

---

## 8. Work breakdown

Each phase is one pull request that builds and passes on its own. Phases 1-3 change no behaviour for an installation in default mode. Phase 4 does not depend on the others: before the switch it acts where `useAcl=true`, after it on data sources with policy `OWN`, so it can ship first for installations already in ACL mode.

| Phase | Content | Main files |
|---|---|---|
| **1. Foundations** | `none` principal; `IGAclCodec`; `acl` on `IAclGrantedResource`; the persistence hook; `everyone` honoured in the single-object check; alias cleanup report | `gebo.acl.services`, `gebo.acl.mongo`, `gebo.architecture.security`, `gebo.architecture.persistence` |
| **2. Chain resolver** | `IGAclHierarchy` and its implementations; the new bodies of the primitives behind a temporary internal flag, so both evaluators run in tests | `GSecurityServiceImpl`, `gebo.core.contents.security`, `gebo.architecture.mcp-clients` |
| **3. Content access** | `contentAclPolicy`; `IGContentAccessResolver` and its three dialects; the 9 retrieval paths, the visibility service, the graph leg, the unchecked readers | Appendix A, content rows |
| **4. Content ACL propagation** | `patchMetadataByContentCode` on the four vector stores and its delegation; the full-text update by query; the ACL-change message, its sender and its two receivers; `aclAliases` on the ingestion acknowledgement and the comparison at the crawl; the `CONTENT_CODE` indexes (D12) | `gebo.architecture.llms.abstraction.layer` (vector store interface and wrappers), `gebo.ragsystem.vectorstores`, `gebo.architecture.fulltext`, `gebo.architecture.opensearch`, `gebo.application.messaging`, `gebo.architecture.contentsystems.abstraction.layer`, `gebo.ragsystem.content.vectorizator`, `gebo.ragsystem.content.fulltext.processor` |
| **5. Classes and writers** | `aclAliases` + `acl` on the lists-only classes; seeders, wizards' backends, chat sharing, userspace, MCP discovery, deep search, audit support, data-flow register | 4.4 |
| **6. Porting** | the state record, the units per module, the backup, the report, the fail-closed gate | new, per owner module |
| **7. Switch** | the flag of phase 2 removed; `useAcl` deprecated; `ContentAccessPolicy` constant | `GeboSecurityConfig`, `GSecurityServiceImpl` |
| **8. UI** | the ACL editor, every editor, the data source policy, compliance dialog, `en.json`, regenerated stubs | `gebo.ui` |
| **9. Around it** | `SECURITY-MODELS.md` rewritten for the one model; `APPLICATION-YML-ADMIN-MANUAL.md` and `APPLICATION-YML-SYSTEMS-DATASOURCES-CONFIGURATION.md`; the Java REST clients regenerated; extensions adapted (their handlers declare `OWN`; their UIs refreshed) | docs, `gebo.api.clients`, downstream |
| **10. Next release** | list fields removed and unset; `isCanAccess`, `filterAccessible`, `getPlatformContentAccessPolicy`, `gebo-ai-access-control` removed | everywhere they remain |

Rules for every phase: DEBUG logs for each decision and call, TRACE for contents, existing logs kept; a full reactor build before any jar or image test; extensions checked with clean builds against the new jars.

---

## 9. Tests and risks

### 9.1 Tests

- **Equivalence, the main acceptance test.** The current evaluator is kept in the test sources as an oracle. On fixture databases for both kinds of installation, the test runs the porting and then compares the old decision with the new one for every user, object and grant. They must be equal except for the changes of Part 6, which the test names one by one.
- **Decision matrix.** The chain rule on each hierarchy: empty everywhere, ACL at each level, `everyone`, `none`, administrator, owner, bypass, each grant.
- **Content filter.** The same cases against each store: local, Qdrant, Mongo Atlas, Redis, OpenSearch, and Mongo browsing; `INHERIT` and `OWN`; data source codes shared by two types.
- **Porting.** Idempotence, restart in the middle, two nodes together, unknown principals, the backup, the fail-closed gate, the downgrade mirror.
- **Content ACL propagation.** On each store (local, Qdrant, Mongo Atlas, Redis, OpenSearch): a document with content chunks, file name, title and author vectors, and a second document whose code extends the first one's (`a/b/file` and `a/b/file 2`). Change the ACL of the first and crawl with the content unchanged: every chunk of the first has the new ACL, none of the second changed, text and vectors are byte-identical, and a search by the revoked user no longer returns it. Then: an ACL that becomes empty; a document vectorized in two embedding models; a write that fails in one store and is sent again at the next crawl; a re-vectorization of the same document in the same crawl; the first crawl after the upgrade (D13).
- **Existing tests to adapt:** `ContentAclEnforcedTest`, `VisibleVirtualFilesystemBrowsingTest`, `KnowledgeBaseDocumentIdentitySearchTest`, `DataFlowAccessResolutionTest`, the `GUsersAdminServiceImpl` alias tests, `GAbstractDeclaredDataSourcesSeederTest`.
- **Live.** One upgrade of a default-mode database and one of an ACL-mode database, each checked in the UI with an administrator and two users.

### 9.2 Risks

| Risk | Mitigation |
|---|---|
| The list of readable data sources is long in a large installation and goes in every search filter. | Measure in phase 3. When every data source of a knowledge base is readable and `INHERIT`, the filter names the knowledge base instead. |
| The resolver loads the configuration objects on every request. | Per-request memo first; a cache invalidated on configuration writes if the measure asks for it. |
| The persistence hook decodes ACLs on every load of a configuration object. | Alias lookups are cached; content nodes are excluded (4.1). |
| A porting bug opens or closes access silently. | The equivalence test, the report, the backup, and fail closed while a collection is not complete. |
| An extension's handler supplies ACLs but its data sources are ported `INHERIT` (default-mode installation). | In default mode those ACLs were not deciding anyway; the safety net of D5 flips the data source at the next crawl, closed, with a warning. |
| On the microservices, alias removals reach the other services only after the 60 s cache. | Unchanged from today; named in the documentation. |
| A write selected by `CONTENT_CODE` reads the whole collection on Qdrant and Mongo Atlas when no index exists. | The indexes of D12; measure on a large collection in phase 4 before choosing. |
| On Redis, equality on a `TEXT` field may match more than one code. | The implementation keeps only the keys whose stored `CONTENT_CODE` equals the code; the test with two codes sharing a prefix runs against a live Redis. |
| The first crawl after the upgrade writes the ACL of every document of every `OWN` data source (D13). | One write per document, no content read; logged with counts; it is the repair of the chunks that are stale today. |
| The full-text index has no acknowledgement of its own, for content as for ACL. | A failed full-text write is logged as an error with the document code; unchanged from how content indexing reports today. |
| Two overlapping crawls of one data source apply ACL messages out of order. | To verify in phase 4 whether they can overlap; if so the message carries the read time and older ones are ignored (4.7). |

---

## 10. Machine-readable digest (for LLM agents)

```yaml
plan: acl-unique-security-model
status: proposed            # nothing implemented
base_commit: cfb772937
model:
  entry: { principal: ["user:<username>", "group:<code>", "everyone:everyone@gebo.ai", "none:none@gebo.ai"], grant: [READ, WRITE, EXECUTE] }
  stored_field: aclAliases   # List<Integer>, unchanged, server-maintained
  api_field: acl             # List<GAclEntry> in clear, in and out
  legacy_fields: { names: [accessibleToAll, accessibleUsers, accessibleGroups], status: "deprecated; input accepted, output derived, Mongo mirrored for one release; never read by a decision" }
  switch: { property: ai.gebo.security.useAcl, after: "ignored; read once by the porting to learn the previous mode" }
inheritance:
  rule: "allow(user, x, grant) = adminPass(callSite) || (every level on the path root..x that has an own ACL grants `grant` to user && at least one level has an own ACL)"
  empty_acl: inherit
  root_without_acl: "administrators and owner only"
  child: "narrows, never widens"
hierarchies:
  content: [GKnowledgeBase, GProject, GProject(sub), GProjectEndpoint, "GVirtualFolder|GDocumentReference", chunk]
  content_root: "GKnowledgeBase is always a root (parentKnowledgebaseCode is not part of the chain)"
  mcp_client: [MCPClientConfig, "MCPTool|MCPPrompt|MCPResource"]
  chat: [GUserChatSession, "uploads|generated resources|library instances|session rules|feedback"]
  flat: [GChatProfileConfiguration, GBaseChatModelConfig, GChatRule(SHARED), GAgentConfig, GAgentsNetwork, GeboMCPServerConfig, A2AServerConfig, A2ARemoteAgentConfig]
  deep_search: "not a chain: row if configured, else configuration, else externalSourceSearchEnabledByDefault"
content_policy:
  field: GProjectEndpoint.contentAclPolicy
  INHERIT: "contents have no own ACL; reach the data source => reach its contents"
  OWN: "contents carry handler-set aclAliases; need data source AND content alias; content without ACL => administrators only"
  filter: "(dataSource IN readableInherit) OR (dataSource IN readableOwn AND aclAliases IN myReadAliases)"
  filter_fields: { mongo: ["projectEndpointReference.code", aclAliases], vector: [PROJECT_ENDPOINT_CODE, GEBO_ACL_ALIASES], opensearch: [project_endpoint_code, acl_aliases], disambiguation: PROJECT_CODE }
  rewrites_of_documents_or_chunks: "none for inheritance and for the porting; a content's own ACL is written on its chunks, see content_acl_propagation"
  safety_net: "content with ACL arriving in an INHERIT data source => switch to OWN, warn, audit"
content_acl_propagation:
  scope: "data sources with contentAclPolicy=OWN (before the switch: useAcl=true)"
  closes: "SECURITY-MODELS.md gap 22: unchanged document keeps the old ACL on its chunks"
  key: CONTENT_CODE            # the GDocumentReference code; GVectorizedContent is not consulted
  write: "metadata only: set or remove GEBO_ACL_ALIASES (vector stores) / acl_aliases (OpenSearch); no text, no vector, no upsert"
  detect: "GIOCContentConsumer compares the source's ACL with ContentHandshakeData.aclAliases (new field, the ACL as on the chunks)"
  send: "content-ACL-change message {documentCode, aclAliases, jobId}, routed like deletions (GStoreDisposers) to the vectorization and full-text store modules"
  apply: { vector: "every configured embedding model's store, IGExtendedVectorStore.patchMetadataByContentCode", fulltext: "update by query on content_code", graph: none }
  acknowledge: "vectorization module answers; ContentHandshakeData.aclAliases updated; a failed write is retried at the next crawl"
  per_store: { qdrant: "set/delete payload by filter", mongo_atlas: "update on metadata.CONTENT_CODE", redis: "search keys, keep exact code, write JSON path", local: "in memory", opensearch: "update by query" }
  empty_acl: "key removed => administrators only under OWN"
  to_verify: ["overlapping crawls of one data source", "Redis equality on a TEXT field", "cost without an index on CONTENT_CODE"]
primitives_after:
  isCanDo: chain
  isCanDoAction: chain
  filterCanDoAction: chain per element
  filterAclCanDoAction: chain per element
  isCanAccess: "deprecated = isCanDo(READ)"
  filterAccessible: "deprecated = filterCanDoAction(READ)"
  isContentAclEnforced: "!admin && !bypass"
  getPlatformContentAccessPolicy: "deprecated, constant ACL_BASED"
  checkBeingCreator: unchanged
  checkBeingCreatorOrGranted: "creator || chain(adminAll=false)"
porting:
  when: "at start, synchronously, per owner module, before requests are served; fail closed per collection until complete"
  state: SecurityModelPortingState
  idempotent: true
  previous_mode_source: "ai.gebo.security.useAcl, read on the first run only, then the state record"
  from_GROUP_BASED:
    GKnowledgeBase: "lists -> [READ, WRITE, EXECUTE]; none -> no ACL"
    GProject: "lists -> [READ, WRITE, EXECUTE]; none -> no ACL (inherit)"
    GProjectEndpoint: "dormant aliases set aside -> no ACL; contentAclPolicy=INHERIT"
    root_folders: "dormant alias copies cleared"
    contents_and_chunks: untouched
    lists_only_classes: "lists -> [READ]"       # chat profile, chat model, shared rule, deep search
    GUserChatSession: "lists -> [READ, WRITE]"
    mcp_a2a_agents: "lists -> [READ, EXECUTE]; MCP item equal to its config -> no ACL"
    extension_classes: "lists -> [READ, WRITE, EXECUTE] unless the extension registers a rule"
  from_ACL_BASED:
    GKnowledgeBase_GProject: "aliases kept + lists -> [READ]"
    GProjectEndpoint: "aliases kept; none -> [none principal]; contentAclPolicy=OWN"
    contents_and_chunks: untouched
    lists_only_classes: "lists -> [READ]"
    GUserChatSession: "lists -> [READ, WRITE]"
    mcp_a2a_agents: "aliases kept; lists not converted"
  downgrade: "list fields mirrored for one release"
intended_behaviour_changes:
  - "project restrictions also gate retrieval"
  - "ContentMetaInfosController, DocumentContentStreamerController, raw browse, knowledge-graph leg start checking"
  - "ACL-mode installs: chat grantees regain access"
  - "ACL-mode installs: everyone entries honoured by single-object checks"
  - "personal KB groups validated against the user's memberships"
  - "MCP items equal to their config follow it"
  - "OWN data sources: a changed document ACL reaches its chunks at the next crawl; written once for every document at the first crawl after the upgrade"
open_decisions: [D1 inheritance rule, D2 porting grants, D3 legacy fields lifetime, D4 close unchecked content paths, D5 safety net, D6 deep search order, D7 project restrictions on retrieval, D8 re-open shared chats, D9 other enforcement gaps, D10 ACL-mode data sources OWN, D12 CONTENT_CODE indexes, D13 unknown chunk ACL at first crawl]
decided: ["D11 propagate a content's own ACL by CONTENT_CODE (2026-12-01)"]
phases: [foundations, chain resolver, content access, content ACL propagation, classes and writers, porting, switch, UI, around it, next-release cleanup]
```

---

## Appendix A. Call sites to move (main code)

Counted on `develop` at `cfb772937`. "Content" rows move to `IGContentAccessResolver`; the others keep their call and get the new behaviour from `GSecurityServiceImpl`.

| Module | File | Calls | Kind |
|---|---|---|---|
| core.contents.security | `GKnowledgebaseVisibilityServiceImpl` | 13 | content |
| mcp-server | `GeboMcpResourcesProvider` | 12 | `isCanDo`, `isCanDoAction` |
| mcp-server | `GeboMcpAccessChecker` | 4 | `isCanDo`, `isCanDoAction`, policy read |
| mcp-server | `GMCPServerConfigManagerServiceImpl` | 2 | `isCanDo`, `setAclAliasesForOwners` |
| chat.abstraction.layer | `GChatStorageAreaServiceImpl` | 9 | `checkBeingCreator*` |
| chat.abstraction.layer | `GDocumentsSearchServiceImpl` | 4 | content, `isCanAccess` |
| chat.abstraction.layer | `GRagChatServiceImpl` | 4 | content, `filterAccessible`, `isCanAccess` |
| chat.abstraction.layer | `GChatSessionLifeCycleServiceImpl` | 3 | `checkBeingCreatorOrGranted`, `isCanAccess` |
| chat.abstraction.layer | `GChatRulesServiceImpl` | 2 | `isCanAccess`, `checkBeingCreatorOrGranted` |
| chat.abstraction.layer | `GExternalSearchSecurityServiceImpl` | 3 | `isCanAccess` |
| chat.abstraction.layer | `InternalKnowledgeLLMAssistedRetrieveServiceImpl`, `GChatServiceImpl`, `GChatProfileManagementServiceImpl`, `GChatAnswerFeedbackServiceImpl`, `GChatRuleProposalServiceImpl`, `GChatUploadFileTypesServiceImpl` | 1 each | content, `isCanAccess`, `filterAccessible`, `checkBeingCreatorOrGranted` |
| agents.standard | `InternalKnowledgeBaseSearchNetworkAgentService`, `InternalKnowledgeBaseSearchToolSource`, `KnowledgeBaseDeepSearchTool`, `KnowledgeBaseDocumentIdentitySearch` | 1 each | content |
| ragsystem.client.rest | `GeboUserChatsController` | 3 | `checkBeingCreatorOrGranted` |
| ragsystem.client.rest | `GeboChatLibrariesController`, `GeboChatPipelinesController`, `GeboUserKnowledgeBaseSemanticSearchController` | 1 each | `checkBeingCreatorOrGranted`, content |
| userspace.handler | `UserspaceService` | 3 | `isCanAccess` |
| userspace.handler | `UserspaceController`, `UserspaceManagementServiceImpl` | 1 each | `isCanAccess` |
| mcp-clients | `MCPToolsExporterImpl`, `McpClientManagementServiceImpl` | 2 each | `filterCanDoAction`, `checkBeingCreator` |
| a2a-clients | `A2AClientManagementServiceImpl` | 2 | `checkBeingCreator` |
| a2a-clients | `RemoteA2ANetworkAgentService` | 1 | `filterCanDoAction` |
| a2a-server | `A2AAccessChecker` | 1 | `isCanDo` |
| agents.abstraction.layer | `GAbstractGenericalAgentService` | 1 | `filterCanDoAction` |
| llms.abstraction.layer.controllers | `ChatModelsLookupController` | 1 | `filterAccessible` |
| core | `DataFlowMetaInfoController` | 1 | policy read |

Direct readers and writers of the lists (fact 2), to move to the codec or the service: `DataEndpointAccess`, `A2AClientsRuntimeConfig`, `ConditionRespondersAuthorizationImpl`, `AgenticLoopAgentsInitialization`, `StandardAgentsInitialization`, `OpenChatAgentsInitialization`, `GChatProfileManagementServiceImpl`, `GChatRulesServiceImpl`, `GChatSessionLifeCycleServiceImpl`, `GSearchSourcesDataFlowComponent`, `DeepSearchDefaultConfig`, `GExternalSearchSecurityServiceImpl`, `McpClientManagementServiceImpl`, `ConfigurationAuditSupport`, `GeboDeclaredKnowledgeBasesSeeder`, `GeboDeclaredProjectsSeeder`, `GeboLLMSSetupService`, `GeboDeepSearchAdminController`, `UserspaceService`.
