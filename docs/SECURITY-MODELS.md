# Gebo.ai resource security models: users/groups and ACL

> **Status:** analysis of the code as it is on `develop` at `cfb772937` (2026-11-30), re-grounded the same day in a second pass over every call site of the security primitives. It describes how the code behaves today, including gaps; it is not a design. The design that follows from it is in `ACL-UNIQUE-SECURITY-MODEL-PLAN.md`.
> **Audience:** administrators and developers (Parts 1-7) and LLM agents working on the codebase (Part 8 is a machine-readable digest of the same rules).
> **Paths** are repository-relative; `file:line` points to the line where the rule lives.

---

## 0. Summary

Gebo.ai has **two security models for resources**. One switch picks which one decides the checks.

| | **Users/groups model** ("lists") | **ACL model** ("aliases") |
|---|---|---|
| Stored on the resource | `accessibleToAll` (Boolean), `accessibleUsers` (usernames), `accessibleGroups` (group codes) | `aclAliases`: a list of integers, each pointing to an `AclEntryRecord {aclGrantedUniqueId, grant}` |
| Principals | a username, a group code, or "everyone" (`accessibleToAll`) | `user:<username>`, `group:<groupCode>`, `everyone:everyone@gebo.ai` |
| Grants | none: you can access the resource or you cannot | `READ`, `WRITE`, `EXECUTE` |
| Interface | `IGObjectWithSecurity` | `IAclGrantedResource`, or `IContentAclResource` for knowledge contents |
| Edited in the UI | yes, through the shared "Everyone uses / groups / users" picker (admin screens) and the groups of a personal knowledge base (user screen) | **no**: no screen edits ACLs. One admin REST endpoint (MCP server) sets them, and data sources declared in yml receive one automatically |

**The switch** is `ai.gebo.security.useAcl` (default `false`) in `GeboSecurityConfig` (`gebo.architecture.parent/gebo.architecture.security/src/main/java/ai/gebo/security/config/GeboSecurityConfig.java:46`). `GSecurityServiceImpl.getPlatformContentAccessPolicy()` (`.../security/services/impl/GSecurityServiceImpl.java:348-349`) turns it into:

- `useAcl=false` → **`GROUP_BASED`**, the default. No shipped `application.yml` changes it.
- `useAcl=true` → **`ACL_BASED`**.

**What the two modes do today:**

- **GROUP_BASED (default):**
  - Only the lists are checked, and only on top-level objects: knowledge bases, projects, chat profiles, chat models (listing only), MCP/A2A configurations, deep-search sources and chat sessions.
  - **Contents inside a visible knowledge base (data sources, folders, documents, chunks) are not filtered at all.**
- **ACL_BASED:**
  - Knowledge bases and projects are still decided by the **lists**, because READ falls back to them.
  - Data sources, folders, documents and chunks are decided **only by ACL aliases**.
  - Ingestion assigns an ACL only to the root folder of a data source. **So a non-admin user retrieves and browses no ingested document at all** (see 5.2).
  - MCP tools, MCP/A2A servers and shared chat sessions **ignore the lists** and need aliases that no UI can produce.
  - **In a plain installation of this repository ACL mode is not usable end-to-end today** (Part 7). An extension whose content handlers supply ACLs for the folders and documents they ingest (4.3) makes the content side work; the rest of this list still applies.

**Administrators** (role `ADMIN`) see and use everything in most checks, but not everywhere (Part 2.3).

---

## 1. Identities: users, groups, roles

### 1.1 Entities

| Entity | Where | Security-relevant fields |
|---|---|---|
| `User` (`@Document`) | `gebo.architecture.parent/gebo.architecture.security/src/main/java/ai/gebo/security/model/User.java:45-92` | `username` (`@Id`), `roles: List<String>`, `disabled`, `provider` / `oauth2RegistrationId` / `oauth2Subject`. The password is a separate secret. |
| `UsersGroup` (`@Document`) | `.../security/model/UsersGroup.java:27-83` | `code` (`@Id`, the ACL principal), `description`, **`userIds: List<String>`**. Membership is stored on the group, not on the user. `extCode` is for external directories. |
| System identity | `GeboSecurityConfig.java:126-147` | A virtual user (default `heimdall@bifrost.gebo.ai`) with roles `[SYSTEM, ADMIN]` and no Mongo document. `GSecurityServiceImpl.getCurrentUser` resolves it without a lookup (`:119-120`). |

Membership lookup: `MongoSecurityDirectory.findGroupsOfUser` → `groupsRepo.findByUserIdsIn(username)` (`gebo.architecture.parent/gebo.security.directory.mongo/.../MongoSecurityDirectory.java:86-88`). On microservices the same seam is `RestSecurityDirectory`, which calls the owning service.

### 1.2 Roles

| Role | Meaning |
|---|---|
| `ADMIN` | Administrator. Every "is admin" check in the services is `roles.contains("ADMIN")` (`GSecurityServiceImpl.java:175-181`). |
| `USER` | Normal user. Always forced on by the user editor. |
| `APPLICATION` | Technical callers (topology, `/mcp`, `/a2a`, `/api/users`). |
| `SYSTEM` | Only the system identity. |

- Authorities carry no `ROLE_` prefix (`GeboAISecurityConfig.java:306-309`).
- A disabled user fails every check: `getCurrentUser` throws (`GSecurityServiceImpl.java:124-125`).
- For an admin, `getCurrentUserGroups()` returns **all** groups (`:161-164`).

### 1.3 Who creates users and groups

- **Admin UI** "Users management":
  - The user editor (`gebo.ui/projects/gebo-ai-admin-ui/src/lib/admin-ui/entity-editors/gebo-ai-users-admin/gebo-ai-user.component.*`) edits `username`, `disabled`, names, `email`, `roles` (USER / ADMIN / APPLICATION), the auth provider and the password. **Group membership cannot be set on the user.**
  - The group editor (`gebo-ai-group.component.*`) edits `code`, `description` and **`userIds` (the members)**.
  - REST: `api/admin/UsersAdminController` (ADMIN only).
- **OAuth2 auto-provisioning** (community default) creates the user with `roles=[USER]` (`GUsersAdminServiceImpl.java:653-665`).
  - Groups and roles are **not** synchronized; that is the `IGOauth2UserSyncService` seam.
  - Login policies: `REQUIRE_INVITATION` (default), `TRUST_EVERY_OAUTH_IDENTITY`, `USER_SELF_REGISTERS`.
- **Fast setup** creates the first account with `[ADMIN, USER]`.

### 1.4 The URL → role layer (applies before any resource check)

`GeboAISecurityConfig.java:399-411`. Controllers repeat these rules with `@PreAuthorize`.

| Path | Roles |
|---|---|
| static, `/login`, `/oauth2/**`, `/public/**`, `/auth/**`, `/ui/**`, `/error` | anyone |
| `/mcp/**`, `/a2a/**` | USER, ADMIN, APPLICATION |
| `/api/admin/InternalMessagingTopologyController/**`, `/api/admin/GlobalInternalTopologyController/**` | ADMIN, APPLICATION |
| **`/api/admin/**`** | **ADMIN** |
| `/api/users/**` | USER, ADMIN, APPLICATION |
| anything else | any authenticated user (`/api/user/...`, singular, falls here) |

Consequence: every **configuration** object below (knowledge bases, profiles, models, agents, MCP, A2A, deep search) is created and edited only through `/api/admin/**`, so **only admins set its visibility fields**. Admins send them in the request body, with no server-side validation. A normal user sets visibility in exactly two places: the groups of their **personal (userspace) knowledge base**, and chat rules, which are personal by construction.

---

## 2. The decision primitives

All checks go through `IGSecurityService` (`gebo.architecture.parent/gebo.architecture.security/src/main/java/ai/gebo/security/services/IGSecurityService.java`), implemented by `GSecurityServiceImpl`. Knowing these nine methods is enough to predict any check in the system.

### 2.1 Behaviour per mode

| Primitive | `GROUP_BASED` | `ACL_BASED` |
|---|---|---|
| `isCanAccess(obj, adminCanDoAll)` (`GSecurityServiceImpl.java:192-214`) | Same in both modes:<br>1. `accessibleToAll==true` → allow (before the admin check)<br>2. admin and `adminCanDoAll` → allow<br>3. username in `accessibleUsers` → allow<br>4. any of the user's group codes in `accessibleGroups` → allow<br>5. otherwise deny. Null lists deny. | (same as GROUP_BASED) |
| `filterAccessible(list, adminCanDoAll)` | `isCanAccess` on each item | (same as GROUP_BASED) |
| `isCanDoAction(res, adminCanDoAll, grants…)` (`:320-345`) | **always `true`** | 1. admin and `adminCanDoAll` → allow<br>2. content bypass on a READ of an `IContentAclResource` → allow<br>3. otherwise, for any grant asked: an alias on the resource whose entry has that grant and whose principal is `user:<me>` or `group:<one of my groups>`<br>4. **empty aliases → deny**<br>5. **`everyone:` entries never match here** (2.2) |
| `isCanDo(obj, adminCanDoAll, grants…)` (`IGSecurityService.java:128-137`) | `isCanAccess`; **the grant type is ignored** | `isCanDoAction`; **the lists are ignored** |
| `filterCanDoAction(list, adminCanDoAll, grants…)` (`:352-404`) | `filterAccessible` | 1. admin and `adminCanDoAll` → all<br>2. content bypass on a READ of an `IContentAclResource` → keep<br>3. alias match per grant (`everyone:` **does** match here)<br>4. **or, only when the grant is `READ`, `isCanAccess`** (falls back to the lists) |
| `filterAclCanDoAction(list, adminCanDoAll, grants…)` (`:407-454`) | **returns every object** | admin → all; bypass as above; otherwise alias match only, with no list fallback |
| `isContentAclEnforced()` (`IGSecurityService.java:74-77`) | `false` | `true` unless the user is admin or bypassed. This is the switch of every **content** filter (search, retrieval, browsing). |
| `checkBeingCreator(obj)` (`:299-306`) | `obj.userCreated == current username`, else `SecurityException`. **Admins are not exempt.** | (same as GROUP_BASED) |
| `checkBeingCreatorOrGranted(obj, grants…)` (`IGSecurityService.java:179-191`) | the creator, or `isCanDo(obj, adminCanDoAll=false, grants)`. **Admins are not let through on their role.** | (same as GROUP_BASED) |

### 2.2 The ACL machinery

- **Alias records:** `AclEntryRecord {Integer id, aclGrantedUniqueId, grant}` (`gebo.core.parent/gebo.acl.mongo/.../AclEntryRecord.java`).
  - The id comes from the Mongo sequence `aclEntry` (`AclAliasesDaoImpl.java:35-44`).
  - There is no unique index on (principal, grant).
  - A resource stores only the integers.
- **Principal ids:** `user:<username>` and `group:<code>` (`AclGrantedAccessorServiceImpl.getUniqueId`), and `everyone:everyone@gebo.ai` (`IAclGrantedAccess.EVERYONE_ACL_UNIQUE_ID`).
- **The match:** `AclAccessCheck.hasAccess` (`gebo.core.parent/gebo.acl.services/.../AclAccessCheck.java:10-37`).
  - It resolves each alias on the resource to its entry, then requires `entry.grant == grant` **and** `entry.principal ∈ { access.getAclUniqueId() for the accessor's accesses }`.
  - It matches on **principal ids**; the accessor's owned alias integers are not used.
  - `emptyAclMeansCanAccess` is passed as `!useAcl`, so in ACL mode it is always `false`.
- **Two kinds of accessor** (`AclGrantedAccessorServiceImpl.java`):
  - `fromUser(user)`, with no grant (`:86-127`), returns accesses `user:<me>` and `group:<g>`… The `everyone` aliases are folded into the alias integers, but **no access has the `everyone:` principal id**. `isCanDoAction` uses this accessor (`GSecurityServiceImpl.java:308-312, 333`), so **an `everyone` grant never satisfies `isCanDoAction`, `isCanDo` or anything built on them.** No test covers this.
  - `fromUser(user, grant)` (`:170-234`) adds an explicit `everyone` access. `filterCanDoAction`, `filterAclCanDoAction` and every **content filter** use this per-grant accessor (`getCurrentAclGrantedAccessor(READ).getAllOwnedAclAliases()`). So `everyone` grants **do** work there.
- **Setting ACLs:** `setAclAliases` / `setAclAliasesForOwners` (`GSecurityServiceImpl.java:465-517`).
  - They **replace** the list.
  - A principal without alias records is logged and dropped (`:475-476`).
  - A result that ends up empty is refused with "Cannot set an empty acl" and **leaves the old ACL in place** (`:487-489`), so an ACL cannot be cleared this way.
  - `AclOwnerInfo.OwnerType` has only `GROUP` and `USER`, no `EVERYONE`.
  - The only production caller is the MCP server ACL endpoint (4.6).

### 2.3 Administrators

`adminCanDoAll` is a parameter, so whether an admin passes depends on the call site:

| An admin passes… | An admin does **not** pass… |
|---|---|
| knowledge bases, projects, data sources and documents (visibility service, `true`); chat profiles (`true`); chat models listing (`true`); deep search (`true`); MCP/A2A server gates and MCP tools (`true`); content filters (`isContentAclEnforced()` is false for admins); chat-condition answering (`ConditionRespondersAuthorizationImpl.java:55`) | **other users' chat sessions** (`checkBeingCreatorOrGranted` uses `false`); **shared chat rules not addressed to them** (`isCanAccess(rule, false)`); **personal knowledge bases of others** (`filterAccessible(kb, false)`); **MCP-client and A2A-client configurations created by another user** (update/delete use `checkBeingCreator`) |

### 2.4 Content ACL bypass

`IGContentAclBypass` (`.../security/services/IGContentAclBypass.java`) is an extension point.

- A registered bean can declare that a user reads every **knowledge content** regardless of ACLs.
- It covers READ only, and only `IContentAclResource`: KB, project, endpoint, folder and document. It never opens a configuration (`IGSecurityService.readsAsAdministrator`, `:98-104`).
- **No implementation ships in this repository**, so in a plain installation nobody is bypassed.

---

## 3. Inventory: every class that carries visibility

Legend: **L** = lists (`accessibleToAll/Users/Groups`), **A** = `aclAliases`, **O** = an owner field. "G" = GROUP_BASED, "A-mode" = ACL_BASED.

| # | Class | Fields | Set by | Enforced by | G | A-mode |
|---|---|---|---|---|---|---|
| 1 | `GKnowledgeBase` | L, A, O (`username`), plus `acl` (a list of `GAclEntry`, i.e. principal + grant in clear) | Admin KB editor (L); declared-KB seeder (`accessibleToAll=true` and `acl=[everyone READ]`, `GeboDeclaredKnowledgeBasesSeeder.java:85-90`); userspace (owner + groups). **A is never written, and `acl` is read by nothing.** | `filterCanDoAction(READ, admin=true)` in the visibility service | lists | aliases **or** lists, which in practice means lists |
| 2 | `GProject` | L, A | UI tree create (`accessibleToAll=true`, no picker); declared seeder (`true`). **A is never written.** | same as KB | lists | lists |
| 3 | `GProjectEndpoint` (data source) | **A only** | Declared (yml) data sources: everyone-READ if empty (`GAbstractDeclaredDataSourcesSeeder.java:310-317`). UI-created and userspace endpoints: **none** | `filterAclCanDoAction(READ)` | **never filtered** | aliases only. Null → **hidden** to non-admins |
| 4 | `GAbstractVirtualFilesystemObject` (folders, documents) | A | Root folder copies the endpoint's A (`GAbstractContentManagementSystemHandler.java:560`). **Everything below: null** | Mongo criterion `aclAliases $in myReadAliases` when `isContentAclEnforced()` | **no filter** | aliases only. Null → **hidden** |
| 5 | Chunks (vector store metadata `GEBO_ACL_ALIASES`, OpenSearch `acl_aliases`) | A (copied from the document if non-null, `GDocumentReferenceIngestionHandlerImpl.java:147-148`) | ingestion | `IN` filter on vector + full-text search when `isContentAclEnforced()` | **no filter** | null → **excluded** |
| 6 | `GContentManagementSystem`, `GCategory` | A | nobody | **nothing reads them** | none | none |
| 7 | `AbstractNativePositionObject` (handler-side position) | A | **no handler sets it** | its value is copied to remote sub-folders (always null) | none | none |
| 8 | `GChatProfileConfiguration` | L | Admin profile editor; default profile `accessibleToAll=true` | `isCanAccess(admin=true)` | lists | lists (same) |
| 9 | `GBaseChatModelConfig` (every chat model) | L | Admin model editors (8 vendors); fast setup forces `true` | `filterAccessible` on **listing only** | lists (listing) | same |
| 10 | Other model configs (embedding, image, TTS, transcript, ranker, decision) | **none** | none | none | everyone | everyone |
| 11 | `GChatRule` | L, O (`ownerUsername`) | user (personal / session rules), admin (shared rules) | scope logic plus `isCanAccess(admin=false)` for SHARED | lists | same |
| 12 | `GUserChatSession` | L, A, O (`username`) | owner on create; L only through the opening options of harness / A2A / MCP runs. **A is never written.** No REST sharing | `checkBeingCreatorOrGranted` | creator, or lists (READ = WRITE) | creator only: **grantees are denied** |
| 13 | `DeepSearchConfig` + `DeepSearchDataSourceAccess` rows | L (+ `externalSourceSearchEnabledByDefault`) | Admin deep-search editor | `GExternalSearchSecurityServiceImpl` (`isCanAccess`) | lists / open by default | same |
| 14 | `GAgentConfig`, `GAgentsNetwork` | L, A | Admin editors; seeders `accessibleToAll=true` | **not enforced** (5.6) | none | none |
| 15 | `MCPClientConfig` + `MCPTool` | L, A | Admin MCP client editor (L, per tool too); tools inherit at discovery | `filterCanDoAction(EXECUTE)` on config and tool | lists | **aliases only** (EXECUTE has no list fallback) |
| 16 | `MCPPrompt`, `MCPResource` | L, A | Admin MCP client editor | **not enforced** | none | none |
| 17 | `GeboMCPServerConfig` (MCP server exported by Gebo) | L, A | Admin editor (L); `setMcpServerAccessAcls` REST (A, no UI) | `isCanDo(READ, EXECUTE, admin=true)` at every `/mcp` request | lists | **aliases only**, `everyone` not honored |
| 18 | `A2AServerConfig` (agents exported over A2A) | L, A | Admin editor (L) | `isCanDo(READ, EXECUTE, admin=true)` at every `/a2a` request | lists | **aliases only**, `everyone` not honored |
| 19 | `A2ARemoteAgentConfig` (imported remote agents) | L, A | Admin editor (L) | copied to a synthetic `GAgentConfig`; its filter is never called (as in row 14) | none | none |
| 20 | `UserspaceKnowledgebaseDto` (personal KB) | `accessibleGroups` | **the user** | becomes the KB lists (row 1) | lists | lists |
| 21 | `DataEndpointAccess` | `accessibleToAll`, A, mechanism | data-flow register (report DTO) | only reports, never decides | n/a | n/a |

Model classes: `gebo.core.parent/gebo.knowledgebase.model/.../contents/{GKnowledgeBase,GCategory,GAbstractVirtualFilesystemObject}.java`, `.../projects/{GProject,GProjectEndpoint}.java`, `.../systems/GContentManagementSystem.java`; `gebo.architecture.parent/gebo.architecture.chat.abstraction.layer/.../model/{GChatProfileConfiguration,GChatRule}.java`, `.../session/model/GUserChatSession.java`, `.../deepsearch/model/DeepSearchConfig.java`; `gebo.architecture.llms.abstraction.layer/.../model/GBaseChatModelConfig.java`; `gebo.architecture.agents.abstraction.layer/.../model/{GAgentConfig,GAgentsNetwork}.java`; `gebo.architecture.mcp-clients/.../model/{MCPClientConfig,BaseMCPObject,MCPTool,MCPPrompt,MCPResource}.java`; `gebo.architecture.mcp-server/.../model/GeboMCPServerConfig.java`; `gebo.architecture.a2a-server/.../model/A2AServerConfig.java`; `gebo.architecture.a2a-clients/.../model/A2ARemoteAgentConfig.java`.

---

## 4. Per class: what can be set and what can be accessed

### 4.1 Knowledge bases (`GKnowledgeBase`)

**What can be set**
- **Admin:** in the KB editor (`gebo-ai-knowledgebase-admin.component.html:90`), "Everyone uses" plus groups and users.
  - Create flows outside the editor (KB panel, tree, every setup wizard) set `accessibleToAll=true` with no picker.
  - Declared (yml) KBs: `accessibleToAll=true` (`GeboDeclaredKnowledgeBasesSeeder.java:86`).
  - `aclAliases` cannot be set by anyone, and the KB form has no control for it.
- **User:** only their personal KB (4.4).

**Who sees it** (`GKnowledgebaseVisibilityServiceImpl.java`: `allVisibleKnowledgebases`, `visiblesAndChildKnowledgebases`, `visiblesRootKnowledgebases`, `getVisibleKnowledgeBaseByCodes`, `:78-132`; all use `filterCanDoAction(…, true, READ)`):
- G: admin → all; user → `accessibleToAll`, named user, or member of a named group.
- A-mode: the same, because READ falls back to the lists and KB aliases are always empty. A content-bypass user would see all.

**Effect:** the visible KBs are the scope of chat retrieval (`GChatSessionLifeCycleServiceImpl.getSessionAvailableKnowledgeBases`, `:1326-1345`), document search, agent KB tools and browsing.

### 4.2 Projects (`GProject`)
- **Set:** created from the KB tree with `accessibleToAll=true`. The project editor has the controls but **renders no picker**, so the value only round-trips. Declared projects: `true` (`GeboDeclaredProjectsSeeder.java:86-87`).
- **Access:** the same rules as KBs (`:141,150`), in both modes.

### 4.3 Data sources (`GProjectEndpoint`), folders and documents
- **Set:**
  - No UI.
  - Data sources declared in yml get everyone-READ when their ACL is empty (`GAbstractDeclaredDataSourcesSeeder.java:310-317, 337-346`).
  - Data sources created in the UI or the userspace keep `aclAliases=null`.
  - At ingestion, **only the root folder** inherits the data source's ACL (`GAbstractContentManagementSystemHandler.java:560`). `createChildItem` (`:578-592`), the remote VFS `createChildItem` / `createDocumentReference` (`GAbstractRemoteVirtualFilesystemConsumingService.java:229-249, 522-538`) and the document factory copy nothing.
  - **No connector in this repository** (filesystem, SharePoint, Google Drive, Confluence, Jira, S3, WebDAV, Git, ticketing, userspace…) reads the native permissions of the source system.
  - **The seam for it exists.** A sub-folder copies the aliases its handler put on the native node (`GAbstractRemoteVirtualFilesystemConsumingService.java:425`, from `AbstractNativePositionObject.aclAliases`), and a handler subclass can override `createVirtualFolder` / `createDocumentReference` to set aliases on what it builds. A document's aliases then reach its chunks (`GDocumentReferenceIngestionHandlerImpl.java:147-148`). Extensions use this seam, so a design must keep it working.
- **Access in G:**
  - Data sources: `filterAclCanDoAction` returns all (`:160`).
  - Folders and documents: no ACL criterion (`visibleCriteria`, `:268-297`).
  - Everything inside a visible KB is visible.
- **Access in A-mode (non-admin, no bypass):**
  - A data source with null ACL is hidden. A declared one passes (everyone-READ through the per-grant accessor).
  - Folders and documents need `aclAliases $in myReadAliases`. Only root folders of declared data sources match, **every document is excluded** (Mongo `$in` on a missing field is false).

### 4.4 Personal (userspace) knowledge bases
- **Set by the user** in the chat "choose documents" panel (`gebo.ui/projects/gebo-ai-reusable-ui/src/lib/controls/userspace-files-component/user-knowledgebase.component.*`):
  - `description`
  - "Accessible from groups", offering **only the user's own groups** (`UserControllerService.getMyGroups()`).
- **Stored by** `UserspaceService.newUserKnowledgebase` (`gebo.systems.parent/gebo.userspace.handler/.../UserspaceService.java:139-142`): `username=owner`, `accessibleToAll=false`, `accessibleUsers=[owner]`, `accessibleGroups` from the request. **The server does not check that the user belongs to those groups** (`:142, :179`).
- **Update / delete:** owner only (`kb.username == current`, `:174, 208, 299, 332`).
- **Read:** `isCanAccess(kb, false)` (`:156, 355, 562`): owner, or members of the named groups. **Admins are not let through.**
- **Visibility service:** `getPersonalKnowledgebases` = `findByUsername(me)` + `filterAccessible(false)` (`:100-104`).
- **A-mode:** the userspace data source has no ACL (`UserspaceController.java:193`), so the **owner's own documents become invisible** to them (4.3).

### 4.5 Chat profiles, chat models, chat rules

**Chat profiles (`GChatProfileConfiguration`)**
- **Set:** admin only. The default profile is open to all (`GChatProfileManagementServiceImpl.java:83`).
- **List:** `api/users/GeboChatController/profiles` → `filterAccessible(true)` (`GRagChatServiceImpl.java:118-121`).
- **Use:** `isCanAccess(profile, true)` on create-by-profile (`GChatSessionLifeCycleServiceImpl.java:1443`) and on every request (`getSessionChatModel`, `:1419`). KB lookup by profile and document search do the same check.
- **Mode:** identical in both.
- **Gap:** `GeboChatProfileLookupController` (`gebo.ragsystem.parent/gebo.ragsystem.client.rest/.../GeboChatProfileLookupController.java`) returns **every** profile to any user (lookup lists, QBE, and the full object by code), unfiltered.

**Chat models (`GBaseChatModelConfig`)**
- **Set:** admin only. Fast setup forces `accessibleToAll=true` (`GeboLLMSSetupService.java:1205`).
- **List:** `ChatModelsLookupController.getRuntimeConfiguredChatModelsLookup` uses `filterAccessible(true)`. `getDefaultChatModel` returns the default regardless.
- **Use:** **not checked.**
  - `createCleanChatByModelCode` (`GChatSessionLifeCycleServiceImpl.java:1361-1367`) and the model-code path of `getSessionChatModel` (`:1427-1428`) resolve any model by code.
  - A profile's model is used whatever the model's own visibility.
- **Gap:** `GChatServiceImpl.getModelsConfigurationList` (`:160-177`) filters but never adds the item to the returned list, so it **always returns an empty list**.
- **Other model kinds** (embedding, image, TTS, transcript, ranker, decision) have no visibility fields.

**Chat rules (`GChatRule`, `GChatRulesServiceImpl.java`)**
- **Scopes:** `SESSION` (bound to a chat), `USER` (personal), `SHARED` (admin-made, with audience lists).
- **Create:**
  - The owner is always the current user (`:51`).
  - SESSION needs WRITE on the chat (`:54, 195-203`).
  - SHARED needs ADMIN (`:60`); only SHARED stores the lists.
  - The user controller refuses SHARED (`GeboChatRulesController.java:87-91`).
- **Edit / delete:** SHARED → admin; SESSION and USER → `ownerUsername == me` only. Admins cannot touch others' personal rules.
- **Applied rules:** SHARED where `isCanAccess(rule, false)`, plus my USER rules, plus every SESSION rule of the chat (`:159-170`).
- **Mode:** identical in both; ACL is not involved.

### 4.6 Chat sessions (`GUserChatSession`)
- **Owner:** `username` is set to the current user on create, branch and clean chat. Checks compare against `userCreated` (`checkBeingCreator`), which is normally the same user.
- **Sharing:**
  - `accessibleUsers/Groups` are written only from `GChatSessionOpeningOptions.sharedWith*` (`GChatSessionLifeCycleServiceImpl.java:205-206, 265-302`).
  - Those options are built only by `GChatEnvironmentNetworkRunner.openingOptionsOf` (`gebo.architecture.agents.standard/.../GChatEnvironmentNetworkRunner.java:560-564`), i.e. by harness, A2A and MCP-driven runs.
  - **There is no REST/UI for a user to share a chat.** `accessibleToAll` and `aclAliases` are never written.
- **Gate:** `checkBeingCreatorOrGranted(session, READ|WRITE)` on read (history, info, libraries, generated content, uploads) and on write (rename, delete, branch, stop, feedback, session rules, uploads, every chat request).
  - **G:** creator, or a user/group named in the lists. READ and WRITE are equivalent, so **a grantee can delete the owner's chat** (`:323-325`).
  - **A-mode:** creator only. The lists are ignored and the aliases are empty, so **grantees are locked out**.
  - Agent condition answering (`ConditionRespondersAuthorizationImpl.java:107-123`) reads the lists directly, so in A-mode a grantee can still answer the agent's question but cannot open the chat.
  - Admins: not let through in either mode.
- **Listing:** owner only (`GeboUserChatsController.java:112-159`). Grantees and admins never see others' chats listed.
- **Extra owner-only rules:**
  - Export to file: `username == me` (`GResponseToFileServiceImpl.java:31`).
  - Uploads also require `checkBeingCreator(upload)` (`GChatStorageAreaServiceImpl.java:203, 239, 248, 274, 306`).
- **Gaps:**
  - `pendingNetworkOfAgentsSuspension` has no session check (`GeboChatPipelinesController.java:117-121`).
  - `getGeneratedContent` does not tie the resource to the session in the URL (`GChatStorageAreaServiceImpl.java:366-376`). A later WRITE check on the resource's own session limits it.

### 4.7 Deep search and external sources (`DeepSearchConfig`)
- **Set (admin, deep-search editor):**
  - `externalSourceSearchEnabledByDefault`
  - config-wide lists ("Simple per user/group access")
  - per data source rows ("Per data source user/group access", `DeepSearchDataSourceAccess`)
- **Rule** (`GExternalSearchSecurityServiceImpl.java:41-169`), identical in both modes:
  - **Admin:** always allowed.
  - **User, step 1:** if per-source mode is on and the source's row names someone, that row's lists decide.
  - **User, step 2:** otherwise, if the config-wide lists name someone, they decide.
  - **User, step 3:** otherwise the source is open when `externalSourceSearchEnabledByDefault` is null or true.
  - **Always:** the source must also be enabled and have systems.
- A configuration that names nobody counts as "not configured", so it falls back to open-by-default.
- **Scope:** external search sources only (the search tools, `SearchToolContentPipeline`, the deep-search data-sources list). Internal KBs follow 4.1.

### 4.8 Agents and networks (`GAgentConfig`, `GAgentsNetwork`)
- **Set:**
  - Admin agent and network editors (lists, plus a hidden pass-through `aclAliases`).
  - Built-in seeders set `accessibleToAll=true`.
  - Imported A2A agents copy their lists and aliases.
- **Enforcement: none.**
  - The only filter, `GAbstractGenericalAgentService.getAccessibleConfigurations` (`filterCanDoAction(EXECUTE)`, `:106-112`), is reached only through `IGGenericAgentService.getDefaultConfiguration()`, **which nothing calls**.
  - The chat's network is chosen from the profile (`GAgenticChatDefaultNetworkOfAgentsServiceImpl.java:81-117`), so profile access is the only gate.
  - Networks run by code (`GChatEnvironmentNetworkRunner.run`, `:230-241`) are gated only by the exporting MCP/A2A server config.
- **Gap:** the built-in read-only guard (`AgentConfigDaoImpl.java:99-120`) reads `readOnly` from the request body, not from the stored object.

### 4.9 MCP clients (`MCPClientConfig`, `MCPTool`, `MCPPrompt`, `MCPResource`)

**What can be set (admin, MCP client editor)**
- Config-level lists.
- Per tool, resource and prompt: an "Edit Permissions" dialog with the same three fields.
- On discovery, **new** items copy the config's lists and aliases (`McpClientManagementServiceImpl.java:271-276, 339-344`). Existing items keep theirs, so a later change to the config does not propagate.

**Edit / delete**
- `checkBeingCreator` (`:168, 208`): only the admin who created the client.
- `findByCode` / `list` are unchecked (admin URL).

**Use** (`MCPToolsExporterImpl.java:98-99, 162`): `filterCanDoAction(…, true, EXECUTE)` on the configs, then on the live tools.
- **G:** lists on both config and tool.
- **A-mode:** EXECUTE aliases on both, **lists ignored** (EXECUTE has no READ fallback).
- Admins: all.
- No re-check at call time.

**`MCPPrompt` / `MCPResource`:** their security is stored, never read.

### 4.10 MCP server exposed by Gebo (`GeboMCPServerConfig`)

**What can be set**
- Admin editor: `enabled`, lists, export lists, `shareAllPersonallyVisible`.
- ACLs only through `POST api/admin/GeboMCPServerAdminController/setMcpServerAccessAcls` (`GeboMCPServerAdminController.java:151-198`), with `{code, owners:[{ownerType: USER|GROUP, ownerCode, grants:[READ|WRITE|EXECUTE]}]}`.
  - No UI calls it.
  - There is no "everyone" owner, and the ACL cannot be emptied (2.2).

**Connection gate** (`GeboMcpAccessChecker.canAccessServer`, `:45-53`, on every `/mcp` request)
- `enabled` must be true.
- Then `isCanDo(config, true, READ, EXECUTE)`:
  - **G:** lists.
  - **A-mode:** `user:`/`group:` aliases only. Lists ignored, `everyone` not honored.
  - Admins pass.

**Exported contents** (`GeboMcpResourcesProvider.java`)
- The catalog is built as the config's creator (`:180-195`).
- Each read re-checks READ: `isCanDo` for KBs and projects, `isCanDoAction` for endpoints and documents (`:229-262, 303-333, 440-459, 921-983`).
- **G:** `isCanDoAction` is always true, so the KB/project check is the only filter.
- **A-mode:** `everyone` grants are not honored, so even declared data sources are refused to non-admins.

**Exported agents:** `GeboMCPAgentAsToolProvider` (`:68-108`) has no check beyond the server gate. `canReadResource` (`GeboMcpAccessChecker.java:66-83`) is unused.

**User controller:** `GeboMCPServerUserController` (`api/user/...`) is allowed when `ADMIN`, or `USER` with `usersCanLookupMcpServers`. It lists servers through `canAccessServer`.

**Gap:** `GMCPServerConfigManagerServiceImpl.findByCode` throws a NullPointerException for an unknown code when the caller is not an admin.

### 4.11 A2A (`A2AServerConfig`, `A2ARemoteAgentConfig`)
- **Server (exported agents):**
  - Admin only (controller and `requireAdmin` in the service).
  - Lists come from the editor; aliases are pass-through, with no ACL endpoint.
  - Gate: `A2AAccessChecker.canAccessServer` (`:28-36`), with `enabled` exactly true, then `isCanDo(READ, EXECUTE, true)`, on every `/a2a` request including the agent card.
  - Mode behaviour as for MCP (4.10).
- **Client (imported remote agents):**
  - Admin editor. Update/delete by creator only (`A2AClientManagementServiceImpl.java:121, 156`).
  - Visibility is copied onto a synthetic `GAgentConfig` (`A2AClientsRuntimeConfig.java:90-94`), so it is **not enforced** (4.8).

---

## 5. Knowledge contents end to end

### 5.1 Ingestion → storage

```
data source (GProjectEndpoint.aclAliases)        ← declared yml: everyone-READ; UI: null
   └─ root folder  .aclAliases = endpoint.aclAliases   (GAbstractContentManagementSystemHandler:560)
        └─ sub-folders / documents .aclAliases = null  (no inheritance, no native ACL mapping)
             └─ chunks: GEBO_ACL_ALIASES / acl_aliases only if the document has them (never, today)
```

### 5.2 Retrieval and search

Every retrieval path does the same thing: KBs come from the visibility service (4.1), and **if `isContentAclEnforced()`** it adds `aclAliases IN getCurrentAclGrantedAccessor(READ).getAllOwnedAclAliases()`. Paths:

- `GRagChatServiceImpl.java:174-179, 322-327`
- `GDocumentsSearchServiceImpl.java:87-89, 175-177, 371-402`
- `InternalKnowledgeLLMAssistedRetrieveServiceImpl.java:154-159`
- agent tools: `InternalKnowledgeBaseSearchToolSource.java:329-334`, `KnowledgeBaseDeepSearchTool.java:154-159`, `KnowledgeBaseDocumentIdentitySearch.java:85-87`, `InternalKnowledgeBaseSearchNetworkAgentService.java:185-194`
- `GeboUserKnowledgeBaseSemanticSearchController.java:155-157`

How the filter is applied:
- `SemanticSearchMetaDataFilter.build` (`:47-51`) and `OpenSearchFullTextChunkSearchService.termIfPresent` (`:310-322`) add the filter only when the list is non-empty.
- The READ accessor always contains the `everyone` alias, so the list is never empty.

| Leg | G (and admins/bypass in A-mode) | A-mode, normal user |
|---|---|---|
| Vector | KB codes only | KB codes, plus chunk aliases ∩ mine. **Chunks without aliases are excluded, which today means all of them.** |
| Full text (OpenSearch) | KB codes only | same as vector |
| Knowledge graph (`KnowledgeGraphSearchServiceImpl`, called at `GDocumentsSearchServiceImpl.java:315-319`) | KB codes only | **KB codes only: no ACL filter** |

### 5.3 Browsing and reading

| Path | G | A-mode |
|---|---|---|
| UI / agent browsing of visible KBs (`browseVisible*`, `KnowledgeBaseBrowsingToolSource`, `KnowledgeBaseFilesProvider`) | projects filtered, data sources and documents not | data sources and documents by ACL (5.1 → nothing below the root) |
| `GKnowledgeBaseBrowsingServiceImpl.browse` (`gebo.architecture.knowledgebase.browsing/...:104-131`) | **ignores its visible-KB context**: any KB, project, data source or folder code the caller sends is browsed (projects with `accessibleToAll=true` and all data sources pass) | the data source and document ACLs still apply |
| `ContentMetaInfosController` (`api/users/…`, `gebo.core.parent/gebo.core/.../ContentMetaInfosController.java`): `getContentMetaInfos`, `getContentObject` (file content), `findDocumentReferenceViewByCode`, `searchByDocumentName` with explicit KB codes | **no access check** | **no access check** |
| `DocumentContentStreamerController.streamDocumentReference/streamSearchResult` (citations viewer) → `GMonolithicDocumentContentStreamerImpl` | **no check**; streams a client-supplied reference | **no check** |

### 5.4 Data-flow register (Compliance panel)

- `DataFlowMetaInfoController` (ADMIN) reports `contentAccessPolicy`, decodes aliases to `user:`/`group:`/`everyone` and names groups.
- Per data source, `GAbstractContentManagementSystemHandler.dataSourceAccess` (`:958-993`) reports:
  - the KB and the project as `CONTENT`
  - "retrieving each of its documents" as `ACL_ONLY`, using the **data source's** ACL
- The "Who can access it" dialog (`compliance.component.html:232-314`) is **the only UI text that explains the two modes**.
- The `ACL_ONLY` rule, and the seeder comment (`GAbstractDeclaredDataSourcesSeeder.java:105-109`), describe documents inheriting the data source ACL. **The code does not do that** (5.1).

### 5.5 Changing the ACL of a document already ingested

**Today nothing does this.** The ACL of a document is stored in three places, and only the first is refreshed when the source reports a new ACL for a document whose content did not change:

| Copy | Where | Written when |
|---|---|---|
| `GDocumentReference.aclAliases` | MongoDB, the document record | every crawl: each item met is handed to the storing consumer (`GIOCContentConsumer.java:220`) |
| `GEBO_ACL_ALIASES` on every chunk | the vector store of **each** embedding model the document is vectorized in | only when the document is vectorized (`GDocumentReferenceIngestionHandlerImpl.java:147-148` → `GEmbedderImpl.java:299`) |
| `acl_aliases` on every full-text chunk | OpenSearch | only when the document is indexed (`OpenSearchFullTextChunkIndexService.java:153`) |

The knowledge graph holds no ACL (5.2).

A document that did not change is discarded before vectorization and indexing: same modification date and size (`DocumentChunkingBatchReceiver.java:56-65, 145-160`), or same text hash after reading (`:92-94`). Neither test looks at the ACL. **So the chunks keep the ACL they were written with** until the content changes or the data source is reset, while search filters on the chunks (5.2). This is gap 22.

#### The procedure, checked step by step

The procedure under review: find the document's vectorization records, take their vector ids, read the chunks back from the vector store with a search restricted to those ids, change the ACL metadata, and write them back with Spring AI 2.1.0 `VectorStore.upsert`. The repository builds on Spring AI 2.1.0 (`pom.xml:27`); the statements about Spring AI below were read in the 2.1.0 sources.

| # | Step | Verdict | Grounding |
|---|---|---|---|
| 1 | Find the vectorization records of the document | **Correct.** The class is `GVectorizedContent`. Its id is the pair (document code, vector store id), and the vector store id **is** the embedding model code. There is one record per embedding model. | `GVectorizedContent.java:43-45, 87-89`; `GEmbedderImpl.java:288, 368-371`; finder `VectorizedContentRepository.findByIdDocReferenceCode`, served by the index `docReferenceCode` (`GVectorizedContent.java:32`) |
| 2 | Take all the vector ids | **Correct.** `allVectorsId()` returns the ids of the content chunks and of the file name, title and author vectors. All four kinds carry the document's access metadata, so all must be changed. | `GVectorizedContent.java:136-150`; `DocumentIdentityVectors.java:34-39, 96-98` |
| 3 | Search the vector store with "id in (vector ids)" as the only restriction | **Not possible as written; a working replacement exists.** A filter expression can only name metadata keys: a Qdrant payload key, `metadata.<key>` in Mongo Atlas, a declared metadata field in Redis. The vector id is the Qdrant point id, the Mongo `_id` and the Redis key, and the chunks carry no metadata key holding their own id. **Replacement:** filter on `CONTENT_CODE` equal to the document code (or `GEBO_UNIQUE_ID`), which every store can filter on and which the chunks reader already does, then check the ids returned against `allVectorsId()`. | Spring AI `QdrantFilterExpressionConverter.doKey`, `MongoDBAtlasFilterExpressionConverter` (`"metadata." + identifier`), `RedisVectorStore` metadata fields; `DocumentMetaInfos.java:23-62` (no id key); `KnowledgeBaseDocumentChunksReader.java:153-196` |
| 4 | Take the Spring AI documents returned and change their ACL metadata | **Works on Qdrant and Mongo Atlas with a clean-up; loses data on Redis.** See "What a search returns" below. | Spring AI `QdrantVectorStore.toDocument`, `MongoDBAtlasVectorStore.mapMongoDocument`, `RedisVectorStore.toDocument` |
| 5 | Call `upsert` on them | **Needs one more input and two code changes.** `upsert` takes `EmbeddedDocument(document, embedding)`: the vector of every chunk must be supplied, and a search result does not contain it. `upsert` is also not reachable today. See "What upsert needs" below. | Spring AI `VectorStore.upsert`, `EmbeddedDocument`; `GExtendedVectorStoreWrapper.java`, `GAccountingExtendedVectorStoreAdapter.java` |

#### What a search returns (steps 3 and 4)

- **The document id is not a metadata entry in any of the four stores**, so no filter expression can name it:

  | Store | Where the id is kept | What a filter key resolves to |
  |---|---|---|
  | Qdrant | the point id; the payload is the metadata plus `doc_content` | a payload key (`QdrantVectorStore.toPayload`, `QdrantFilterExpressionConverter.doKey`) |
  | Mongo Atlas | `_id`, beside `content`, `metadata` and the vector | `metadata.<key>`, so `id` becomes `metadata.id`, which does not exist (`MongoDBAtlasFilterExpressionConverter.doKey`) |
  | Redis | the key `<prefix><id>`; the JSON holds the metadata, the content and the vector | a declared metadata field; any other name is refused with "Not allowed filter identifier name" (`RedisFilterExpressionConverter.doKey`) |
  | Local store | the map key of the stored content | the content's metadata map (`GeboLocalVectorStore.java:171, 222`) |

  Nothing in this repository writes the id into the chunk metadata either. The id does come back **on each result** (`Document.getId()`), which is what makes the check against the record possible.

  The stored id of a chunk is a random UUID made when the chunk is created, and it is never copied into the metadata (`DocumentChunk.java:36-37, 52`; `GDocumentChunkServiceAccessorImpl.java:92-93, 174`; `DocumentIdentityVectors.java:147`). The id-like keys a stored chunk does carry:

  | Key | Written by | What it identifies | Usable to address one chunk? |
  |---|---|---|---|
  | `CONTENT_CODE`, `GEBO_UNIQUE_ID` | `GDocumentReferenceIngestionHandlerImpl.java:102, 105` | the **document**; the same value on every chunk of it | no, the whole document |
  | `GEBO_CHUNK_POSITION` (with `GEBO_CHUNKS_COUNT`) | `DocumentChunk.java:75, 82`; counted in `DocumentsChunkServiceImpl.java:388, 458, 501` | the position of a content chunk in its document | together with the document code, for text chunks. The pieces a media transcript is split into share the position of their media chunk, and the file name, title and author vectors have none (`DocumentIdentityVectors.java:59-60`) |
  | `EMBED_TYPE` | `DocumentIdentityVectors.java:144, 159` | contents, file name, title or author | tells the four kinds apart; absent on chunks written before it existed |
  | `parent_document_id`, `chunk_index`, `total_chunks` | Spring AI `TextSplitter.createDocuments`, called at `DocumentsChunkServiceImpl.java:441` and `VectorizatorMediaReader.java:228-229` | the id of the page or section the text was split from, an id that exists only during reading and is stored nowhere else, and the piece's index within it | no. Nothing in this repository reads these keys, and they are not in `ALL_ATTRIBUTES`, so Mongo Atlas and Redis cannot filter on them |

  Read in the code; no stored chunk was inspected in a live store.
- **A search needs a query vector even when only the filter matters.** Two ways:
  - Query text, as the chunks reader does (`KnowledgeBaseDocumentChunksReader.java:189-196`): one call to the embedding model per search.
  - Spring AI 2.1.0 `similaritySearch(float[] queryEmbedding, SearchRequest)`: any vector of the right size, no model call. Qdrant, Mongo Atlas and Redis implement it. The two wrappers do not delegate it and the local store does not implement it.
- **`topK` must cover every vector of the document, and the threshold must accept any similarity** (`similarityThresholdAll()`, as the reader does). On Mongo Atlas the store asks for `limit = topK` with `numCandidates` left at the Spring AI default of 200 (`MongoDBAtlasVectorStoreFactory.java:63-71` sets none). Atlas documents `limit ≤ numCandidates`, so a document with more than 200 vectors cannot be read whole in one search there. Not tried against a live Atlas.
- **The search is approximate.** Nothing in the interface guarantees that every chunk passing the filter comes back. The record gives the expected ids, so the caller can and must check completeness and refuse to write a partial set.
- **The result holds the text and the metadata, never the vector.** `Document` has no embedding field. Qdrant asks for the payload only; Mongo Atlas and Redis map content and metadata.
- **Each store adds keys to the metadata it returns.** `distance` on all three, and `vector_score` on Redis. They must be removed before writing back or they are stored on the chunk.
- **Redis returns a lossy copy.** It returns only the declared metadata fields (`DocumentMetaInfos.ALL_ATTRIBUTES`) and every value as a string. Writing that back drops the keys outside the list (`TITLE`, `AUTHOR`, `SUBTITLE` and any custom metadata) and turns lists and numbers into strings, `GEBO_ACL_ALIASES` and `GEBO_CHUNK_POSITION` included. A read-change-write through search is **not safe on Redis**. (`RedisVectorStoreFactory.java:68-74`; Spring AI `RedisVectorStore.toDocument`, `getReturnFields`)

#### What upsert needs (step 5)

- **The vector of every chunk.** Two sources:
  - Embed again. This costs one embedding per chunk in tokens and time, and it **does not give back the stored vector**. The embedding models are configured with `MetadataMode.EMBED` (OpenAI, OpenAI-compatible, Mistral, Ollama, ONNX: e.g. `OpenAIEmbeddingModelConfigurationSupportService.java:159`), no chunk sets a content formatter, and the default one excludes no key. So the text embedded for a content chunk is its text **plus its metadata, `GEBO_ACL_ALIASES` included**. A chunk read back and embedded again has a changed ACL, the keys the store added, and on Redis fewer keys: a different input, a different vector. The file name, title and author vectors embed their text alone (`DocumentIdentityVectors.java:43-55`) and are not affected.
  - Read the stored vector with the store's own client: no model call, and the vector stays as it was. The project already reads Qdrant points by id with the vectors switched off (`QdrantMetadataService.java:39-41`). This is the source to use.
- **Delegation.** Every store is used through `GExtendedVectorStoreWrapper` and `GAccountingExtendedVectorStoreAdapter`. Neither overrides `upsert`, so a call ends in the interface default and throws `UnsupportedOperationException`. The local store does not implement `upsert`.
- **It replaces the whole row.** Text, metadata and vector are written again for a change of one metadata key.

#### Two things the procedure must add

- **It must not run alongside a vectorization of the same document.** A vectorization deletes the old vector ids and writes new chunks under new ids (`GEmbedderImpl.java:168-175, 299, 357-358, 392-395`). An `upsert` of an id deleted a moment before writes that chunk back, and no record lists it any more. Either the update runs where vectorization runs, one document at a time, or it reads the record again after writing and deletes the ids the record no longer lists.
- **The full-text index needs the same change.** `IGFullTextIngestionService` can only index whole chunks (text required, `OpenSearchFullTextChunkIndexService.java:49-52`) or delete. It has no way to change `acl_aliases` alone; the chunks are addressable by `content_code` (`:122`), which the deletes already use.

#### The shorter path the same records allow

Once the record gives the vector ids, a metadata-only write by id needs no search, no text, no vector and no embedding call, and it cannot change a value's type:

| Store | Metadata-only write by id | State |
|---|---|---|
| Qdrant | set payload on the point ids | implemented: `patchMetadataByIds` (`QdrantMetadataService.java:55-86`) |
| Local store | in memory, then flush | implemented: `GeboLocalVectorStore.java:267` |
| Mongo Atlas | an update of `metadata.GEBO_ACL_ALIASES` where `_id` is in the ids | not implemented; the wrapper throws |
| Redis | a write of one path of the stored JSON document | not implemented; the wrapper throws |

So the procedure is sound as a design once steps 3 to 5 are corrected, and `upsert` makes it possible on Mongo Atlas without a metadata-only write. Where a metadata-only write exists it is the cheaper and safer of the two, and on Redis a write that does not go through a search read-back is the only one that keeps the metadata intact.

#### Addressing the chunks by `CONTENT_CODE`, without the vectorization record

`CONTENT_CODE` is the code of the `GDocumentReference`. It is written on every chunk whenever the document has a code (`GDocumentReferenceIngestionHandlerImpl.java:101-103`), on the file name, title and author vectors too (they copy the contents' metadata, `DocumentIdentityVectors.java:142-143`), and on the full-text chunks as `content_code` (`OpenSearchFullTextChunkIndexService.java:122`). So the chunks of a document can be addressed from the document alone, and `GVectorizedContent` is not needed to find them.

What that changes:

| Point | With the record's ids | With `CONTENT_CODE` only |
|---|---|---|
| Which vector stores to touch | the ones the records name | every configured embedding model's store; a store holding nothing for the document is a no-op |
| Chunks the record does not list (left behind by an interrupted vectorization) | not reached: they keep the old ACL and stay searchable | **reached**, because the filter selects by document, not by id |
| A write that selects by filter, with no read | not needed | available natively: Qdrant set-payload by filter (client 1.18.0 `setPayloadAsync(collection, payload, Filter, …)`), a Mongo update where `metadata.CONTENT_CODE` equals the code, an OpenSearch update by query on `content_code`. None is implemented in this repository today. |
| A read through search (the `upsert` route) | the record gives the count for `topK` and the ids to check completeness | the count is unknown: `topK` has to be a guess, and nothing tells that a chunk is missing |
| Chunks written before `GEBO_UNIQUE_ID` existed | reached | reached: `CONTENT_CODE` was always written; `GEBO_UNIQUE_ID` was not |

Two limits:

- **Redis.** Every metadata field is declared as `TEXT` (`RedisVectorStoreFactory.java:68-74`), and the converter renders equality on a `TEXT` field as a full-text clause `@CONTENT_CODE:(…)` (`RedisFilterExpressionConverter.doField`). Whether that matches exactly one code, for codes that are paths, was not tried on a live Redis. Until it is, a write selected by `CONTENT_CODE` on Redis should be checked against the record's ids.
- **Cost of the selection.** Outside a search no store has an index made for `CONTENT_CODE`: this repository creates no Qdrant payload index, and the Mongo Atlas collection has no regular index on `metadata.CONTENT_CODE` (the field is declared in the Atlas search index only). A write selected by code reads the whole collection on those two stores unless an index is added. OpenSearch has `content_code` as a `keyword`; Redis has it in its search index.
- **The race with vectorization** described above applies to `upsert`, which writes whole rows by id. A metadata-only write selected by document cannot bring back a deleted chunk, and the chunks a re-vectorization writes carry the same ACL, so for that write the race is harmless.

So the record is not needed for a filter-selected metadata write, which is also the variant that reaches chunks the record lost. It remains useful for the `upsert` route (count and completeness) and as the check on Redis.

The plan adopts this variant: `ACL-UNIQUE-SECURITY-MODEL-PLAN.md` 4.7.

---

## 6. ACL infrastructure lifecycle

| Event | What happens | Where |
|---|---|---|
| Startup | everyone READ/WRITE/EXECUTE records created if missing | `AclAliasesDaoImpl.onApplicationEvent` (`:91-101`); lazily `AclGrantedAccessorServiceImpl.aliasForEveryone` (`:250-268`); `GAbstractDeclaredDataSourcesSeeder` |
| Startup | `user:<system identity>` × every grant | `GeboSystemUserAclInitializer.java:80-108` (only where the Mongo directory lives) |
| User created (admin, OAuth2 auto-provisioning) | `user:<username>` × READ/WRITE/EXECUTE records | `GUsersAdminServiceImpl.java:317, 525-535`; backfilled on each OAuth2 `createUserIfNotExists` (`:671`) |
| Group created | `group:<code>` × 3 | `GUsersAdminServiceImpl.java:441` |
| User / group deleted | its alias records are removed | `:412-417, 500, 542-554` |
| Resource ACL set | `setAclAliases` replaces the integer list; unknown principals are dropped; empty is refused | `GSecurityServiceImpl.java:465-517` |

**Gaps:**
- Resources keep alias integers that no longer resolve; nothing cleans them up.
- `deleteUser` does not remove the username from `UsersGroup.userIds`, so a re-created user with the same name **inherits the old groups**.
- Changing a group's code orphans its grants.

**Microservices.** Consumers get `RestAclAliasesDao` (`gebo.microservices.architecture.parent/gebo.microservices.acl.client/...`, `ai.gebo.acl.client.*`):
- Reads go to `AclAliasesClusterController` on the owner (default `heimdall_gebo_ai`) through a 60 s TTL cache.
- Writes are forwarded.
- The decision still runs locally, using `RestSecurityDirectory` for groups.
- A removal on the owner is seen by other services only after the TTL.

---

## 7. Known gaps and inconsistencies

Each item below was checked against the code at the commit in the header.

### 7.1 Gaps that make ACL mode unusable today
1. **Documents never get an ACL** unless an extension's handler supplies one (4.3). Only the root folder of a data source inherits; no connector in this repository maps native permissions. In A-mode, **non-admin users retrieve and browse no document**, including the documents of their own personal KB. (5.1, 4.3, 4.4)
2. **UI-created and userspace data sources have no ACL**, so they are hidden in A-mode. (4.3)
3. **`everyone` grants are ignored by `isCanDoAction` / `isCanDo`** because the no-grant accessor lacks the `everyone:` principal id. This affects the MCP/A2A server gates and MCP content reads. `filterCanDoAction` honors it, so the behavior is inconsistent. (2.2)
4. **The UI can only set lists.** In A-mode, MCP tools, MCP servers, A2A servers and shared chats ignore lists, so they cannot be opened to a non-admin without raw alias integers. The one ACL endpoint (MCP server) has no UI, no "everyone" owner, and cannot clear an ACL. (2.2, 4.9-4.11)
5. **Asymmetry in A-mode:** KBs and projects fall back to lists for READ, while data sources, documents and EXECUTE checks do not. (2.1)
22. **A document whose ACL changes at its source while its content does not keeps the old ACL on its chunks.** The document record is updated at every crawl; the chunks in the vector stores and in the full-text index are written only when the document is vectorized, and an unchanged document is discarded before that. Search filters on the chunks, so in A-mode a revoked reader keeps finding the document and a new reader does not. No code propagates the change. (5.5)

### 7.2 Checks that are missing in both modes
6. `ContentMetaInfosController` (metadata, **file content**, document views, search by name with explicit KB codes) and `DocumentContentStreamerController` do no access check. (5.3)
7. `GKnowledgeBaseBrowsingServiceImpl.browse` ignores its visible-KB context. (5.3)
8. The knowledge-graph retrieval leg has no ACL filter. (5.2)
9. `GeboChatProfileLookupController` returns every chat profile to any user. (4.5)
10. A chat model is usable by code whatever its visibility. Model visibility applies to listing only. (4.5)
11. Agent and network visibility is never enforced; their only filter is dead code. `MCPPrompt` / `MCPResource` security is never read. MCP agent-as-tool exports have no check beyond the server gate. (4.8, 4.9, 4.10)
12. `pendingNetworkOfAgentsSuspension` has no session check. (4.6)
13. Personal KB groups are not validated against the user's memberships server-side. (4.4)

### 7.3 Inconsistent semantics
14. Chat sharing: in G a grantee gets full WRITE, including deleting the owner's chat. In A-mode grantees lose access entirely, but can still answer agent conditions. (4.6)
15. Admin reach varies by call site (2.3). Admins cannot edit MCP/A2A client configs created by another admin (`checkBeingCreator`).
16. The empty-ACL meaning is not uniform. `isCanDoAction` in A-mode: empty → deny. `filterAclCanDoAction` in G: everything allowed. Search filters drop the filter when the user's own alias list is empty (never happens, but the code allows it).
17. The register and the seeder comments claim document inheritance that is not implemented. (5.4)

### 7.4 Plain defects found along the way
18. `GChatServiceImpl.getModelsConfigurationList` always returns an empty list. (4.5)
19. `GMCPServerConfigManagerServiceImpl.findByCode` throws a NullPointerException for an unknown code when the caller is not an admin. (4.10)
20. Deleting a user leaves it in `UsersGroup.userIds`. Stale alias integers are never cleaned. (6)
21. The built-in agent and network read-only guard trusts `readOnly` from the request body. (4.8)

---

## 8. Machine-readable digest (for LLM agents)

The rules from Parts 2-7 in a compact, parseable form. `mode` is `GROUP_BASED` when `ai.gebo.security.useAcl` is false (default), `ACL_BASED` otherwise. `admin` means `roles` contains `ADMIN`. `lists(x)` = `x.accessibleToAll==true || me ∈ x.accessibleUsers || myGroups ∩ x.accessibleGroups ≠ ∅`. `acl(x, grant, everyone)` = an alias on `x` whose entry has `grant` and principal ∈ {`user:me`, `group:g` for my groups} ∪ ({`everyone:everyone@gebo.ai`} if `everyone`). An empty or null `x.aclAliases` makes `acl(...)` false.

```yaml
switch:
  property: ai.gebo.security.useAcl
  default: false
  shipped_value: false           # no shipped application.yml sets it
  false: GROUP_BASED
  true: ACL_BASED

primitives:
  isCanAccess(x, adminAll):        { both: "lists(x) || (admin && adminAll)" }
  isCanDoAction(x, adminAll, g*):  { GROUP_BASED: "true",
                                     ACL_BASED: "(admin && adminAll) || (bypass && contentRead(x,g)) || any(acl(x, g_i, everyone=false))" }
  isCanDo(x, adminAll, g*):        { GROUP_BASED: "isCanAccess(x, adminAll)", ACL_BASED: "isCanDoAction(x, adminAll, g*)" }
  filterCanDoAction(xs, adminAll, g*): { GROUP_BASED: "filter isCanAccess",
                                     ACL_BASED: "(admin && adminAll) || (bypass && contentRead) || any(acl(x, g_i, everyone=true)) || (g_i == READ && isCanAccess(x, adminAll))" }
  filterAclCanDoAction(xs, adminAll, g*): { GROUP_BASED: "all",
                                     ACL_BASED: "(admin && adminAll) || (bypass && contentRead) || any(acl(x, g_i, everyone=true))" }
  isContentAclEnforced:            { GROUP_BASED: false, ACL_BASED: "!admin && !bypass" }
  checkBeingCreator(x):            { both: "x.userCreated == me (admin NOT exempt)" }
  checkBeingCreatorOrGranted(x, g*): { both: "checkBeingCreator(x) || isCanDo(x, adminAll=false, g*)" }
  bypass: "IGContentAclBypass bean says so; no implementation in this repository => false"
  contentRead(x, g): "x instanceof IContentAclResource && all g == READ"

url_roles:
  "/api/admin/**": [ADMIN]          # all configuration CRUD, hence all visibility editing
  "/api/users/**": [USER, ADMIN, APPLICATION]
  "/mcp/**": [USER, ADMIN, APPLICATION]
  "/a2a/**": [USER, ADMIN, APPLICATION]
  other: authenticated

resources:
  GKnowledgeBase:
    fields: [accessibleToAll, accessibleUsers, accessibleGroups, aclAliases, username]
    set_by: { admin: lists via KB editor; create flows default accessibleToAll=true,
              user: "personal KB: accessibleGroups (own groups offered in UI, not validated server-side); owner forced in accessibleUsers",
              aclAliases: never written }
    visible: { rule: "filterCanDoAction(READ, adminAll=true)", GROUP_BASED: lists, ACL_BASED: "lists (aliases always empty)" }
    personal_kb: { read: "isCanAccess(adminAll=false)", edit_delete: "owner only", admin_override: false }
  GProject:
    fields: [accessibleToAll, accessibleUsers, accessibleGroups, aclAliases]
    set_by: { admin: "created with accessibleToAll=true; editor has no picker", aclAliases: never written }
    visible: same_as: GKnowledgeBase
  GProjectEndpoint:
    fields: [aclAliases]
    set_by: { declared_yml: "everyone-READ when empty", ui_created: null, userspace: null }
    visible: { rule: "filterAclCanDoAction(READ, true)", GROUP_BASED: all, ACL_BASED: "acl or hidden" }
  GVirtualFolder_GDocumentReference:
    fields: [aclAliases]
    set_by: { root_folder: "copy of endpoint.aclAliases", others: null, native_acl_mapping: none }
    visible: { GROUP_BASED: "no filter inside visible KBs", ACL_BASED: "aclAliases $in myReadAliases (null => hidden)" }
  chunks:
    fields: [GEBO_ACL_ALIASES, acl_aliases]
    set_by: "copied from document when non-null (never today)"
    retrieval: { GROUP_BASED: "KB codes only", ACL_BASED: "KB codes + IN(myReadAliases); null => excluded; graph leg: KB codes only" }
  GContentManagementSystem: { fields: [aclAliases], enforced: false }
  GCategory: { fields: [aclAliases], enforced: false }
  GChatProfileConfiguration:
    fields: [accessibleToAll, accessibleUsers, accessibleGroups]
    set_by: admin
    list: "filterAccessible(true) on /profiles; lookup controller UNFILTERED"
    use: "isCanAccess(true) on create-by-profile and every request"
    modes: identical
  GBaseChatModelConfig:
    fields: [accessibleToAll, accessibleUsers, accessibleGroups]
    set_by: "admin; fast setup forces accessibleToAll=true"
    list: "filterAccessible(true)"
    use: "NOT CHECKED (by code or via profile)"
    modes: identical
  other_model_configs: { fields: [], access: everyone }
  GChatRule:
    fields: [ownerUsername, accessibleToAll, accessibleUsers, accessibleGroups]
    scopes: { SESSION: "create needs WRITE on chat; edit owner only", USER: "owner only", SHARED: "admin creates/edits; applies where isCanAccess(adminAll=false)" }
    modes: identical
  GUserChatSession:
    fields: [username, accessibleToAll, accessibleUsers, accessibleGroups, aclAliases]
    set_by: { owner: current user, lists: "only harness/A2A/MCP opening options", accessibleToAll: never, aclAliases: never, user_sharing_ui: none }
    gate: "checkBeingCreatorOrGranted(READ|WRITE)"
    GROUP_BASED: "creator or lists; grantee READ==WRITE (can delete)"
    ACL_BASED: "creator only (grantees denied); condition answering still uses lists"
    admin_override: false
    list: owner only
  DeepSearchConfig:
    fields: [accessibleToAll, accessibleUsers, accessibleGroups, externalSourceSearchEnabledByDefault, perDataSourceConfigured, dataSourcesAccesses[lists]]
    scope: external search sources only
    rule: "admin => allow; per-source row if it names someone; else config lists if they name someone; else openByDefault (null => true)"
    modes: identical
  GAgentConfig: { fields: [lists, aclAliases], set_by: admin, enforced: false }
  GAgentsNetwork: { fields: [lists, aclAliases], set_by: admin, enforced: false }
  MCPClientConfig_MCPTool:
    fields: [lists, aclAliases]
    set_by: "admin (config + per item dialog); new tools copy config security at discovery only"
    use: "filterCanDoAction(EXECUTE, true) on config and tool"
    GROUP_BASED: lists
    ACL_BASED: "EXECUTE aliases only; lists ignored"
    edit_delete: "creator only (checkBeingCreator)"
  MCPPrompt_MCPResource: { fields: [lists, aclAliases], enforced: false }
  GeboMCPServerConfig:
    fields: [enabled, lists, aclAliases, exports, shareAllPersonallyVisible]
    set_by: { admin_editor: lists, rest: "setMcpServerAccessAcls (USER|GROUP owners, no EVERYONE, cannot clear, no UI)" }
    gate: "enabled && isCanDo(READ, EXECUTE, adminAll=true) per /mcp request"
    GROUP_BASED: lists
    ACL_BASED: "user:/group: aliases only; everyone ignored; lists ignored"
    content_reads: "isCanDo READ for KB/project; isCanDoAction READ for endpoint/document"
  A2AServerConfig:
    fields: [enabled, lists, aclAliases]
    set_by: admin (lists only)
    gate: "enabled==true && isCanDo(READ, EXECUTE, adminAll=true) per /a2a request"
    modes: same_as: GeboMCPServerConfig
  A2ARemoteAgentConfig: { fields: [lists, aclAliases], set_by: admin, enforced: false, edit_delete: creator only }

unchecked_endpoints:
  - ContentMetaInfosController (metadata, file content, document view, search by name with explicit KB codes)
  - DocumentContentStreamerController (streamDocumentReference, streamSearchResult)
  - GKnowledgeBaseBrowsingServiceImpl.browse ignores visible-KB context
  - GeboChatProfileLookupController
  - chat model use by code
  - GeboChatPipelinesController.pendingNetworkOfAgentsSuspension

document_acl_change:
  status: "not implemented; chunks keep the ACL they were written with (gap 22)"
  copies: ["GDocumentReference.aclAliases (Mongo, refreshed every crawl)", "GEBO_ACL_ALIASES on chunks, one vector store per embedding model", "acl_aliases on OpenSearch chunks"]
  records: "GVectorizedContent, id = (docReferenceCode, vectorStoreId == embedding model code); allVectorsId() = contents + file name + title + author"
  read_back: "filter on CONTENT_CODE or GEBO_UNIQUE_ID; the vector id is not filterable in any store; result has text + metadata, no vector; store adds distance (and vector_score on Redis); Redis returns declared fields only, all as strings"
  upsert_spring_ai_2_1_0: "VectorStore.upsert(List<EmbeddedDocument>): whole row by id, vector required (read the stored one: embedding again differs, the embedded text includes the metadata); Qdrant, Mongo Atlas, Redis implement it; the two wrappers do not delegate it; local store does not implement it"
  metadata_only_by_id: { qdrant: implemented, local: implemented, mongo_atlas: missing, redis: missing }
  must_add: ["no concurrent vectorization of the same document", "same change on the full-text index"]

acl_store:
  record: "AclEntryRecord {id:int (sequence aclEntry), aclGrantedUniqueId, grant}"
  principals: ["user:<username>", "group:<code>", "everyone:everyone@gebo.ai"]
  created: "user/group insert (x READ,WRITE,EXECUTE); everyone x3 at startup; system identity x3"
  deleted: "user/group delete (resource integers left dangling)"
  microservices: "RestAclAliasesDao -> AclAliasesClusterController on owner, 60s TTL cache"
```

---

## 9. Glossary

- **Lists / users-groups model:** the `accessibleToAll`, `accessibleUsers` and `accessibleGroups` fields (`IGObjectWithSecurity`).
- **ACL / aliases:** the integer `aclAliases` on a resource (`IAclGrantedResource`), each one a (principal, grant) record in `AclEntryRecord`.
- **Content resource:** `IContentAclResource`: KB, project, data source (endpoint), folder, document. The only kind a content bypass opens.
- **Data source:** `GProjectEndpoint`, a configured connection of a project to a content system.
- **Personal / userspace KB:** a KB owned by a user, created from the chat's "choose documents" panel.
- **G / A-mode:** `GROUP_BASED` / `ACL_BASED`, set by `ai.gebo.security.useAcl`.
