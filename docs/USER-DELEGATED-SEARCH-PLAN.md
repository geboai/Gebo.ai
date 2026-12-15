# Live searches with the rights of the person who asks: analysis and plan

> **Status:** analysis and plan, nothing implemented. Written 2026-12-15 on `develop` (1.0.8.0-SNAPSHOT).
> **Question:** when an interactive chat runs a search or a deep search that goes to the real third-party system, can the search see only what the person who asks may see there, using OAuth2, when the single sign-on they logged in with is also the one of that system?
> **Related:** [`SINGLE-SIGN-ON-BEHAVIOUR.md`](SINGLE-SIGN-ON-BEHAVIOUR.md) for what a login leaves in the browser and on the server.

---

## 0. Summary

- **Today every live search runs as one service account per system.** A person sees whatever that account sees. The only check is whether the person may use the search source at all.
- **The person's token is already at hand** on the threads of an interactive chat and of a deep search, and it is already forwarded between the services of a cluster. What is missing is turning it into a credential the third-party system accepts.
- **Only three of the nine handlers can use the single sign-on itself:** SharePoint (Microsoft Entra), Google Drive (Google Workspace) and OpenProject (a shared OIDC provider).
- **The other six do not accept a token of the identity provider**, whatever the single sign-on: Jira, Confluence, GitHub, GLPI, Redmine and Zammad issue their own tokens. For them the route is a consent of each person at that system, or an impersonation by an administrator credential, which is not OAuth2.
- **A shared sign-on does not prove itself.** Nothing in a token says "this system trusts the same provider": the administrator has to declare it on the system.

| Handler | Uses the single sign-on token | Route | Effort |
|---|---|---|---|
| SharePoint / OneDrive | yes, same Entra tenant | on-behalf-of exchange | small, after the common part |
| Google Drive | yes, same Workspace domain | impersonation of the person by the service account, or the person's own Drive scope | small |
| OpenProject | yes, when OpenProject trusts the same OIDC provider | the provider's token with OpenProject as audience | small, plus provider setup |
| Jira, Confluence (Cloud) | no | consent of each person at Atlassian | large: a new per-person authorization |
| Jira, Confluence (Data Center) | no | consent of each person at the instance | large, same framework |
| GitHub | no | user access token of a GitHub App | large, same framework |
| GLPI | no | consent of each person at GLPI | large, same framework |
| Redmine | no | administrator key that switches user (not OAuth2) | small |
| Zammad | no | administrator token acting on behalf of the person (not OAuth2) | small |

## 1. Facts from the code

| # | Fact | Where |
|---|---|---|
| 1 | Nine search services go to a real third-party system: Jira, Confluence, GitHub (code, issues and pull requests, discussions), GLPI, OpenProject, Redmine, Zammad, SharePoint (Microsoft Graph), Google Drive. The web searches (Brave, Google, SearXNG, SerpApi, Tavily, NestDaddy) search public content and are out of this plan. | `gebo.systems.parent/*/…SearchService.java` |
| 2 | Each of them builds its client from the **system's stored secret**, the same one the ingestion uses. | the `…ApiClientFactory` / `…ConnectionFactory` / `…CredentialsFactory` of each handler |
| 3 | A search call carries no identity: `SearchCallParameters` holds timeouts and retries only. | `gebo.architecture.search.abstraction.layer` |
| 4 | Access is checked **per search source**, not per result: a result is readable by whoever may use the source it comes from. | `GExternalSearchSecurityServiceImpl`, `GSearchResultAccessCheckImpl` |
| 5 | The chat, the agents and the deep search capture the request's `Authentication` and restore it on their worker threads (`ReactiveIdentityUtil.create()`), so the provider's token is reachable there. | `ChatPipelinesExecutorImpl`, `FullReactiveDeepsearchWorker`, `AbstractDeepSearchTool`, … |
| 6 | A run on a person's behalf with nobody connected (a timed run, a condition event, an approved action) rebuilds the identity from the username alone: **no token**. | `IdentityUtil.create(owner)` |
| 7 | After a single sign-on login the request carries the provider's access token or ID token (`JwtAuthenticationToken`, `BearerTokenAuthentication`). After a password login or with an API key it carries a token minted here. | `GJwtAuthenticationConverter`, `LocalJwtAuthenticationManager` |
| 8 | The server keeps, per login, the refresh token and the token handed out last, encrypted. It does not keep the access token when the browser was given the ID token. | `GOauth2TokenSession` |
| 9 | The MCP and A2A connectors have per-person modes (`USER_TOKEN_RELAY`, `TOKEN_EXCHANGE`, `OAUTH2_AUTHORIZATION_CODE_PER_USER`). All three do the same thing: they relay the inbound token **as it is**. No exchange at a provider and no per-person consent exists anywhere. | `McpClientConnector`, `A2AClientConnector` |
| 10 | In a cluster the brain service forwards the caller's token to the handler's search service. The refresh token and the login client's secret stay in the security service. | `AbstractSearchServiceRestClient.applyCallerToken` |
| 11 | The roots of a system (projects, spaces, sites) are sampled with the service account, stored for a day, shared by everybody and written into the prompts that generate the queries. | `GAbstractRemoteVirtualFilesystemSearchService.getCachedCatalogues` |
| 12 | Reading the content of a result goes through the same service account. | `loadSearchResult` |
| 13 | Some factories cache per system: the GLPI token is cached by system. A per-person credential needs the person in the key. | `GlpiApiClientFactory` |

What each handler authenticates with today:

| Handler | Credential of the system |
|---|---|
| SharePoint | application (client secret) credential: application permissions, the whole tenant |
| Google Drive | service account with domain-wide delegation, acting as **one fixed** delegated user |
| Jira | user name and API token (basic) |
| Confluence | user name and API token, or username and password (basic), Cloud and on-premise |
| GitHub | personal access token, or the installation token of a GitHub App |
| GLPI | OAuth2 password grant with one account (API v2) |
| OpenProject | API key (basic, user `apikey`) |
| Redmine | API key, or username and password |
| Zammad | access token, or username and password |

## 2. The five routes

| Route | What happens | Needs from the person | OAuth2 |
|---|---|---|---|
| **A. Relay** | the provider's token is sent to the system as it is | nothing | yes |
| **B. Exchange** | the provider is asked for a token of the system in the person's name (Entra on-behalf-of, RFC 8693 token exchange) | nothing | yes |
| **C. Subject impersonation by a trusted service** | a service credential the system already trusts asks for a token of a named person (Google domain-wide delegation) | nothing | yes (JWT bearer grant) |
| **D. Consent at the system** | each person authorizes Gebo.ai once at the system's own authorization server; their tokens are kept and refreshed | one consent, silent or one click when the sign-on is shared | yes |
| **E. Administrator impersonation** | an administrator key names the person in a header | nothing | **no** |

Routes A, B and C are what the question asks for: the single sign-on is enough. Route D works without a shared sign-on too; a shared one only spares the password. Route E trusts Gebo.ai completely: whoever controls the installation can search as anybody.

## 3. Handler by handler

### 3.1 SharePoint / OneDrive: feasible (route B)

- Microsoft Graph accepts delegated tokens, and its search then returns only what the person can open.
- The on-behalf-of exchange needs **an access token issued for the Gebo.ai application**. That is the token the browser holds when the login configuration lists an API scope of the application. With no API scope the browser holds the ID token, which cannot be exchanged.
- For that second case the server can redeem the session's refresh token for a Graph token directly. It works only where the session is stored.
- The login application needs the delegated Graph permissions (`Sites.Read.All`, `Files.Read.All`) with consent, next to the application permissions the ingestion keeps using.
- "Matches" means: the system's tenant is the tenant of the login configuration.
- **Not tried:** nothing of this work has run against a real Entra tenant so far.

### 3.2 Google Drive: feasible (route C, or A)

- The handler already impersonates a user: `createDelegated(delegatedUser)` with one fixed address. Passing **the e-mail of the person who asks** makes Drive answer with that person's visibility. No token of the person is needed, only a trusted e-mail, which a Google login of the same domain gives.
- The alternative is the person's own token: the login asks for the Drive read scope and the server obtains an access token with the session's refresh token. It adds a sensitive scope to every login and depends on Google returning a refresh token, which it does at the first consent only.
- "Matches" means: the login configuration is Google and the person's domain is the Workspace domain of the service account.

### 3.3 OpenProject: feasible (route A or B), with provider setup

- OpenProject accepts, as a bearer token on its API, a JWT of an OIDC provider configured in it, when the token's audience contains OpenProject's client id.
- A token of the Gebo.ai login names the Gebo.ai client. So either the provider adds OpenProject to its audience (Keycloak: an audience mapper), or Gebo.ai exchanges the token for one addressed to OpenProject (Keycloak: token exchange).
- This is the one case that can be tried locally: Keycloak 26 and the OpenProject of `dockers/tests/ticketing-systems`.
- **To verify:** whether this needs an OpenProject Enterprise plan, and the exact Keycloak version for the standard token exchange.

### 3.4 Jira and Confluence: not with the single sign-on token (route D)

- **Cloud.** The product APIs do not trust a token of an external provider. A person authorizes an application at `auth.atlassian.com` (OAuth 2.0, three-legged); calls then run with that person's permissions through `api.atlassian.com`. Atlassian describes an enterprise path that turns an identity provider's assertion into an Atlassian token, today for its own MCP server only.
- **Data Center.** The instance is its own OAuth 2.0 provider (incoming application link, authorization code). The application cannot do more than the person who authorized it.
- Both are route D: a per-person consent and a per-person token store that do not exist yet.

### 3.5 GitHub: not with the single sign-on token (route D)

- GitHub issues its own tokens. A GitHub App obtains a **user access token** through the web flow; it is limited to what both the application and the person may do, lasts eight hours and has a refresh token.
- In an organization with SAML sign-on the person needs an active SAML session and an authorization of the application.
- The handler already supports a GitHub App for the installation token, so the application registration is there.

### 3.6 GLPI: not with the single sign-on token (route D)

- GLPI 11 is its own OAuth 2.0 server: password, authorization code, and client credentials for the inventory scope only. The handler uses the password grant with one account.
- A per-person search needs the authorization code grant for each person.

### 3.7 Redmine: route E, or route D on recent versions

- An administrator API key with the header `X-Redmine-Switch-User: <login>` acts as that user. No consent, no OAuth2.
- **To verify:** Redmine 6.1 is reported to be an OAuth2 provider; not confirmed from its documentation.

### 3.8 Zammad: route E

- A token with the right permission and the header `X-On-Behalf-Of: <id, login or e-mail>` acts as that user.
- **To verify:** the permission the token needs, and whether Zammad's OAuth2 applications give route D.

### 3.9 Remote MCP tools (and A2A agents)

Not searches, but the same subject, and the case where the person's token matters most: a remote tool can write, not only read.

**What happens today.** A remote MCP server configured with a per-person mode receives the inbound token of the request as it is (fact 9). Since 1.0.8.0 that is the identity provider's token for a single sign-on session; before, such a session carried a token minted here, and the relay sent a short-lived token minted here, which only another Gebo.ai accepts.

**When the relay is right.** Only when the remote server belongs to the same trust domain and is set to accept tokens issued to the Gebo.ai client: an internal server, another Gebo.ai installation.

**When it is not.**

- The relayed token is valid on the Gebo.ai API for the rest of its life. A remote server that receives it can call Gebo.ai as that person.
- The MCP authorization specification requires a server to accept only tokens issued for itself, by audience. A compliant third-party server refuses a token issued to Gebo.ai.
- When the session holds the ID token (Google, Microsoft Entra without an API scope), an ID token is relayed. It is not a credential for an API.

**What is meaningful.**

| Remote server | Route |
|---|---|
| Internal, same provider, accepts the Gebo.ai audience | relay (today) |
| Internal, same provider, own audience | exchange for a token addressed to it (route B, the common part of §4) |
| Of a vendor (Atlassian, GitHub, ...) | the authorization flow of MCP itself, per person (route D) |

A vendor's MCP server is also a second way to the six systems of 3.4-3.8: the vendor then owns the per-person authorization, and Atlassian already accepts an identity provider's assertion on its own MCP server. It gives tools to the agents, not a search source.

**Defects found while reading, not fixed.**

- The token is read once, when the connection opens, and the connection is kept and reused for 300 seconds (`connectionPoolTtlSeconds`). A provider token that is renewed or expires in the meantime is still the one sent; a failed call reconnects once.
- The connections are pooled by username, not by session: two sessions of one person share a connection, and so the token of one of them.

## 4. Design

### 4.1 The setting on a system

Each system gains **who the live searches run as**:

- **The system's credential** (today, the default).
- **The person who asks**, with:
  - the login configuration the system shares its sign-on with (the declaration of "matches");
  - what happens when no credential of the person can be obtained: **no results from this source**, with the reason shown, or the system's credential.

The ingestion into the knowledge bases keeps the system's credential: it has no person.

### 4.2 When the person's credential is used

All of these must hold, otherwise the fallback of 4.1 applies:

1. the request carries a provider token (fact 7), not a token minted here;
2. its login configuration is the one declared on the system;
3. the route of the handler returns a credential.

A timed run or a condition event (fact 6) never passes 1.

### 4.3 The common part

- **One service that turns the current identity into a credential for a target**, in the security module, with one implementation per route: relay, Entra on-behalf-of, RFC 8693 exchange, redemption of the session's refresh token. The handlers ask it; they do not talk to the provider themselves.
- **The token is asked at each call, not captured once.** A deep search outlives a five-minute access token. The session store already knows how to renew under a lock; the exchange goes through the same lock, because a provider that rotates refresh tokens spends the old one.
- **In a cluster the exchange is done by the security service**, which holds the refresh token and the client secret; the handler's service asks it, as it already asks which session a token belongs to.
- **Client factories take the person into account**: a client built for a person is never cached under the system alone (fact 13).
- **The catalogue of roots** (fact 11): for a system that searches as the person, either sampled per person and not stored, or left out of the prompt. Otherwise the names of projects the person cannot see reach the model.
- **Reading a result** (fact 12) uses the same credential as the search that found it.
- **Audit and logs:** which identity a search ran as, at DEBUG; a refused fallback as a security event.
- **User interface:** the setting in each system editor, with its `en.json` keys; the downstream UI libraries refreshed.

### 4.4 What does not change

- The access check per source (fact 4) stays: it decides whether the person may use the source at all.
- Content already ingested into a knowledge base is governed by its ACL, not by this.

## 5. Phases

| # | Phase | Content | How it can be tried |
|---|---|---|---|
| 0 | Decisions | §6 | |
| 1 | Common part | the setting, the rule of 4.2, the credential service with relay and RFC 8693 exchange, the catalogue rule, result reading, cluster endpoint; the MCP and A2A connectors on the same service, with the token read at each call | unit tests; Keycloak 26 container |
| 2 | OpenProject | bearer token of the provider | Keycloak 26 and OpenProject containers |
| 3 | SharePoint | on-behalf-of and refresh redemption, delegated Graph search | a real Entra tenant is needed |
| 4 | Google Drive | the person's e-mail as the delegated user | a real Workspace domain is needed |
| 5 | Redmine, Zammad | administrator impersonation, if accepted | the ticketing test stack |
| 6 | Per-person consent | connect-your-account page, per-person token store and refresh, revocation at logout; then GitHub, GLPI, Jira, Confluence | GitHub and GLPI locally; Atlassian Cloud needs a real site |

Phase 6 is a project of its own: it is the only one that adds a screen for every person and a store of personal tokens.

## 6. Decisions needed

1. **Fallback.** When the person's credential cannot be obtained (password login, API key, timed run, exchange refused): no results from that source, or the system's credential? Proposed: no results, chosen per system.
2. **Routes that are not OAuth2.** Accept administrator impersonation for Redmine and Zammad, and the service account naming the person for Google Drive? They are the cheapest, and they trust the installation completely.
3. **Per-person consent (phase 6).** In scope now, later, or not at all? Without it Jira, Confluence, GitHub and GLPI stay on the system's credential.
4. **SharePoint.** On-behalf-of only, which requires an API scope on the login configuration, or also the redemption of the refresh token for logins that hold the ID token?
5. **Catalogue of roots** for a system that searches as the person: sampled per person, or left out of the prompt?
6. **Remote MCP servers.** Keep the relay of the token as it is for every server set to a per-person mode, or restrict it to servers declared as internal and require an exchange or the MCP flow for the others?
7. **Test tenants.** Is there an Entra tenant and a Google Workspace domain to try phases 3 and 4 on? Without them those phases can only be unit-tested.

## 7. What is verified and what is not

- **From the code, read for this plan:** every fact of §1.
- **From the vendors' documentation, looked up for this plan:** the on-behalf-of flow, OpenProject's acceptance of provider JWTs and its audience rule, Redmine's switch-user header, Zammad's on-behalf-of header, the GLPI grants, Atlassian's three-legged flow and its position on external tokens, the Data Center incoming link, the GitHub App user access token.
- **From general knowledge, to confirm before building:** that a delegated Graph search is trimmed to the person; that a Google service account with domain-wide delegation may name any user of the domain; the Keycloak version of the standard token exchange; the points marked "to verify" in §3.
- **Not tried at all:** any of these routes against a running system.

Sources:

- <https://learn.microsoft.com/entra/identity-platform/v2-oauth2-on-behalf-of-flow>
- <https://www.openproject.org/docs/api/introduction/>
- <https://www.openproject.org/docs/system-admin-guide/authentication/oauth-applications/>
- <https://www.redmine.org/projects/redmine/wiki/REST_API>
- <https://community.zammad.org/t/creating-a-ticket-and-new-user-with-api-request-header-x-on-behalf-of/12941>
- <https://help.glpi-project.org/documentation/modules/configuration/general/api/restful-api-v2>
- <https://developer.atlassian.com/cloud/jira/platform/oauth-2-3lo-apps/>
- <https://www.atlassian.com/blog/development/enterprise-managed-authorization-rovo-mcp-xaa-id-jag>
- <https://confluence.atlassian.com/adminjiraserver/configure-an-incoming-link-1115659067.html>
- <https://docs.github.com/en/apps/creating-github-apps/authenticating-with-a-github-app/generating-a-user-access-token-for-a-github-app>
- <https://modelcontextprotocol.io/specification/2025-06-18/basic/authorization>
