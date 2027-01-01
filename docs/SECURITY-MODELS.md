# Gebo.ai resource security model: the access control list (ACL)

> **Status:** the model implemented on the branch `feature/ACL-migration` (1.0.8.0). It replaces the two models (users/groups lists and ACL, chosen by `ai.gebo.security.useAcl`) that the earlier revision of this document analysed; that analysis, with its inventory of gaps, is in the history of this file. The decisions behind the model are in `ACL-UNIQUE-SECURITY-MODEL-PLAN.md`, section R.
> **Audience:** administrators and developers.

---

## 0. Summary

Gebo.ai has **one security model for resources: the ACL**. There is no switch.

- Every protected record carries `aclAliases`: a list of integers. Each number stands for one entry "this principal has this grant", kept once in the alias collection.
- **Principals:** a user (`user:<username>`), a group (`group:<code>`), everyone, nobody.
- **Grants:** `READ`, `WRITE`, `EXECUTE` ("use" in the screens).
- A check asks whether one of the aliases of the current user, for the grant asked, is among the aliases of the record. A record is checked on **its own** list: hierarchy is by copy (Part 3), never resolved at check time.
- **Administrators** (role `ADMIN`) pass every check, with the exceptions of Part 2.3.
- `ai.gebo.security.useAcl` is still accepted and ignored (a value set in it is logged at startup).
- The former fields `accessibleToAll`, `accessibleUsers` and `accessibleGroups` are still stored where they were, frozen: nothing reads them for a decision after the one-time migration (Part 6). The only place they are still an input is a record **declared in the configuration** (Part 5).

## 1. The data

| Thing | Type | Where |
|---|---|---|
| The ACL of a record | `IAclGrantedResource.getAclAliases()`: `List<Integer>` | on the record itself |
| "This list is the parent's" marker | `IAclInheritingResource.getAclInherited()` | on the hierarchical kinds |
| An entry in clear | `GAclEntry {aclGrantedUniqueId, grant}` | the alias collection, through `IAclAliasesDao` |
| Clear form ⇄ alias numbers | `IGAclCodec` (`GAclCodecImpl`) | `gebo.architecture.security` |
| The same, over REST | `AclEntriesController`: `decodeAclAliases`, `encodeAclEntries` | `/api/users/AclEntriesController` |

Records carry **alias numbers only**: there is no readable copy of the list on them. A client that wants to show or edit a list decodes it and encodes it back through the REST service. Encoding refuses a user or a group that does not exist (HTTP 400); an entry granted when its user or group still existed stays encodable, so a record remains saveable after a user is removed, and decoding reports the numbers that no longer answer to an entry instead of showing them.

Every user has aliases: they are registered when the user is created, restored at each sign-in through an identity provider, and set for the administrator created from the configuration.

## 2. The checks

### 2.1 Primitives

`IGSecurityService` is the one entry point: `isCanAccess(resource, adminCanDoAll)`, `filterCanDoAction(...)`, `isCanReadContent(IContentAclResource)`, and `acl()` (`IGAclSupport`) for `isGranted(username, resource, grants...)` and `applyCreationRule(resource)`.

### 2.2 What is asked where

| Kind | Listing / opening | Using |
|---|---|---|
| Knowledge base, project, data source | `READ` (the only grant these kinds are given) | — |
| Folder, document, chunk (search results, browsing, streaming, graph and name search) | `READ` on the document's own aliases | — |
| Chat profile, chat rule | `READ` | — |
| Agent, network of agents, MCP client and its tools/resources/prompts, MCP server, A2A client and server | `READ` | `EXECUTE` |
| Shared chat | `READ` + `WRITE` (the owner always) | — |
| External search sources (deep search) | `READ` on the configuration, or on the row of the source when the access is per data source; with nobody listed, the configuration's "searchable by everyone by default" flag decides | — |

LLM configurations (chat, embedding, ranker, image, speech, transcript and decision models) have no list: they are set up by administrators and every configured chat model is offered to the users. Who reaches a model is decided by what uses it, a chat profile, an agent or a network of agents, each with its own list.

Contents: a non-administrator reads a document only through its stored record, never through a reference sent by the client. A document that cannot be read answers as missing; its stream answers 403; browsing a container that cannot be read lists nothing. The graph leg of the search and the search by name are filtered by the same readable set as the vector and full-text legs.

### 2.3 Administrators

An administrator skips the check, except where the caller asks for the user's own rights: the listing of the chat rules that apply to a user, and the personal (userspace) knowledge bases, which stay their owner's.

## 3. Hierarchy: by copy

```
knowledge base → project → (sub)project → data source → folder → folder → document → chunk
```

- A child saved **without** a list takes its parent's and is marked `aclInherited`. When the parent's list changes, it is copied again to the children that are marked, and so on downwards.
- A child given a list of its own is not marked and no longer follows: a changed list, or the parent's one as it is now with "Keep as its own list" in the screens. Emptying it, or "Use the parent's list" in the screens, makes it follow again.
- A data source kept in another database than its project's (the content services of the microservices deployment each have their own) asks the service that owns the project for the list. The copy downwards of a changed project does not reach it at once: as each ingestion starts, whoever starts it, a data source marked `aclInherited` takes the list its project has at that moment, before its contents are read. When the project cannot be read, the data source is not saved and the ingestion does not start.
- A data source's list is copied to its root folders, each folder's to its children and to its documents, at **publication**. Folders and documents carry no marker: they are rebuilt at every crawl. The ingestion copies the document's aliases to its chunks (vector store and full-text index).
- A changed list reaches the contents already ingested at the next publication, or at once when the administrator asks for it (Part 3.1). At a publication it reaches the chunks by **re-ingestion**: the ACL is one of the conditions of the changed-content check, next to date, size and text hash. When the full-text index cannot write a document, it tells the content handler of the document: the acknowledgement of that job does not count, and the next publication ingests the document again in every store, so that chunks with an old list do not stay in the index.
- A connector that imports the access rights of its source system gives folders and documents their own list; what it supplies is kept.
- **What a search finds is checked again by document**, for what the stores do not know: a child document (an attachment) is hidden when one of its parents may not be read, and the knowledge graph carries no list at all. In the microservices brain searches and the content services keep the documents, so brain asks those that are running, all at the same time, which of the documents found the user may read (`api/cluster/DocumentsReadAccessController`, for the services of the cluster only). While a content service does not answer, its documents are left out of the searches of everyone but the administrators.
- **The documents brain shows, names or gives to a chat** are looked for in the same services (`api/cluster/DocumentsLookupController`) and returned only to who may read them and all their parents; their contents are read through chunker, that asks them to the service they come from. What a content service that does not answer keeps is not found, and the log of brain says it.

### 3.1 Updating at once the contents already ingested

When the list of a knowledge base, project or data source is changed in the screens, the change is saved immediately. If contents below it still have the list of before, the administrator is asked whether to update them now or leave them to the next publication of their data source.

- **What tells that contents are behind:** the root folder of a data source keeps the list its contents were last given. When it is not the one the data source gives now, its contents have to be updated.
- **What is updated:** the folders and documents that have the list of before, whatever the order of its numbers. Those with another list have one of their own, and keep it. A content whose own list happens to be equal to the one of before cannot be told apart, and follows.
- **Order:** for each group of documents, first their chunks in the vector stores and in the full-text index, then what records them as ingested, then the documents. The root folder is written last, and only when nothing failed: an update that was stopped, or interrupted by a restart, is offered again at the next change and completed by the next publication.
- **No document is read or embedded again**, and the next publication finds nothing to do for what was updated.
- **Stopping:** the administrator can keep what was done, or restore the list of before to the contents this update changed. Restoring is best effort: what a store cannot write is counted and shown. The knowledge base, project or data source keeps its new list in both cases, and the next publication gives it to the contents.
- **Data sources being ingested** are left out and named: they take the change at their next publication.
- **In the microservices** the contents are divided: each content service keeps the folders and documents of its data sources, vectorizator the vector stores, fulltextor the full-text index. The administrator's screens ask brain, that has the knowledge bases and the projects. Brain asks the content services that are running their part (`api/cluster/ContentsAclUpdatePartController`), adds up their progress, and passes on a stop. Each of them first gives its data sources the list their project has now, then updates its contents, asking vectorizator and fulltextor to change the chunks (`api/cluster/IngestedChunksAclController`). A service that is done waits for the others, so that all of them can still be restored. A service that does not answer is named in the result; its contents take the change at the next publication. These endpoints answer to the services of the cluster only.
- **Switching it off:** `ai.gebo.acl.contents-update.enabled: false`. A module whose contents take their access rights from the source system excludes its data sources with a bean of `IGContentsAclUpdateVeto`.

Each chunk carries the class and the code of its data source (`PROJECT_ENDPOINT_CLASS`, `PROJECT_ENDPOINT_CODE`), which are not part of the embedded text.

`IGAclClassPolicy` is how a module declares this for its kinds (parent, children, what the kind is born with); `GAclLifecycleImpl` applies it before an insert or an update and after the store. The persistence manager calls it, and so do the seeders of the records declared in the configuration.

## 4. What a new record is born with

| Kind | Created without a list |
|---|---|
| Knowledge base | everyone `READ` |
| Project, data source | the parent's list (inherited) |
| Chat profile | everyone `READ` |
| Agent, network of agents, MCP client, MCP server, A2A client, A2A server | everyone `READ` + `EXECUTE` |
| MCP tool, resource, prompt | the client's list (inherited) |
| Chat rule, chat, deep search configuration | none: the creator's (and the administrators') until shared |
| Personal knowledge base | `READ` for the owner and for the groups of the owner it is shared with (what the owner alone does on it is decided by the user name it is stored with) |

"Administrators only" on a kind that is born open is said with the **nobody** principal; the screens send it when a list is emptied.

## 5. Records declared in the configuration

A knowledge base, project, data source, agent or other record declared in `application.yml` cannot name alias numbers, which belong to the installation. Its `accessibleToAll`, `accessibleUsers` and `accessibleGroups` are translated to an ACL **at every start**. A name that does not exist is left out with a warning; `accessibleToAll: false` with nobody named, or naming only names that do not exist, gives the nobody list. When a user or a group is created, `GUsersAdminServiceImpl` publishes an `AclPrincipalCreatedEvent` and the seeders write again the declared records that name it, so the grant does not wait for the next start (the event stays inside the application that created the principal). A declaration that says nothing follows Part 4. See `APPLICATION-YML-ADMIN-MANUAL.md` §16.

A declared data source takes its project's list. Under a project that has none it is readable by everyone. When the project does not exist, or cannot be read because the service that owns it is not up yet, the data source is not opened: it keeps the list it had taken from the project at an earlier start, or stays for the administrators only, until its next ingestion starts.

## 6. Migration of an existing installation

`AccessListsToAclMigration` runs once, when the application is ready, and records what it did in the collection `gebo_acl_only_migration` (one row per step; a step that is recorded is not run again).

1. **Lists → ACL** for every stored kind that has an ACL, only where the record has **no** ACL: `accessibleToAll` becomes everyone, each user and group one entry, with the grants the checks of the kind ask for (Part 2.2). Names that no longer exist are left out. A record that had an ACL keeps it, whatever the mode the installation ran in.
   A project whose lists stand for the same ACL its parent ends with is marked as inheriting: it follows its knowledge base (or its parent project) when that one changes later. A project with lists of its own keeps them as its own.
2. **Parents:** projects and data sources left without a list take their parent's and are marked as inheriting.
3. **Published contents:** folders and documents already published take their data source's list where they have none. The chunks follow at the next publication, by re-ingestion.
4. **Notice to the administrators:** when some ingestion of before recorded no ACL, a system message for the administrators names the data sources that have published documents: until each is published again, what it published is found by the administrators only. When to publish is their choice, since an ingestion costs embedding calls.

A record whose lists gave access to nobody stays without ACL: administrators only, as before.

## 7. Screens

One component, `gebo-ai-acl-settings-component` (`gebo-ai-reusable-ui`), edits a list wherever a record has one: who (everyone, a group, a user) and which grants. Given the parent's list it shows it as inherited until it is changed, and offers to go back to it. The editors of projects and data sources pass the parent's list; the MCP client editor uses it per tool, resource and prompt; the deep search editor for every source or per source.

## 8. Data-flow register

Every access rule of the register (Compliance panel) is reported with the mechanism `ACL_ONLY` and its entries in clear, decoded from the aliases.

## 9. Extending

A module that adds a protected kind: implement `IAclGrantedResource` (and `IAclInheritingResource` when it hangs under a parent), publish an `IGAclClassPolicy` bean for it (`GFlatAclClassPolicy` for a kind without hierarchy), store it through the persistence manager, and check it through `IGSecurityService`. Nothing else decides access.

## 10. Glossary

- **Alias:** the integer that stands for one entry (principal + grant).
- **Entry:** a principal and a grant, `GAclEntry`.
- **Inherited:** the list is a copy of the parent's and is replaced when the parent's changes.
- **Nobody:** the principal no user holds; a list with only it admits the administrators alone.
