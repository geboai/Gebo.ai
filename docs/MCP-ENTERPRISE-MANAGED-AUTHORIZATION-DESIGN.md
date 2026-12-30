# Remote MCP servers signed in to through the organization's single sign-on: design

> **Status:** built on the branch `feature/mcp-sso-authorization` for the monolith (phases 1, 2, 4 and 6 of §4) and for the microservices (phase 5); phase 3 (decision 4: the MCP client content handler reads such a connection as the application Gebo.ai itself) and the remote A2A agents (decision 6, 3.12) are built and tried too. Written 2026-12-30 on `develop` (2.0.0-SNAPSHOT); the code of the monolith and of the microservices re-read the same day (§6 says what was read and what was not).
> **Question:** when Gebo.ai and a remote MCP server trust the same identity provider, how does the MCP client of Gebo.ai (`gebo.architecture.mcp-clients`) call the server as the person who asks, with a token the server accepts, and with no consent screen?
> **Related:** [`USER-DELEGATED-SEARCH-PLAN.md`](USER-DELEGATED-SEARCH-PLAN.md), whose §3.9 states the subject for remote MCP tools and whose §4.3 defines the common credential service this design uses; [`SINGLE-SIGN-ON-BEHAVIOUR.md`](SINGLE-SIGN-ON-BEHAVIOUR.md) for what a login leaves on the server.

---

## 0. Summary

- **The MCP project defines this case** in its extension *enterprise-managed authorization*: the client exchanges the person's ID token at the identity provider for a short-lived grant addressed to the MCP server's authorization server (an *ID-JAG*), then redeems that grant there for an access token of the MCP server. Two HTTP calls, no redirect of the person.
- **It is the route for the servers of vendors.** A server that follows the MCP authorization specification accepts only tokens issued for itself; the extension is how such a server takes part in a shared single sign-on. The relay of the provider's token as it is stays the route for servers of the same trust domain (another Gebo.ai, an internal server).
- **Gebo.ai already holds what the flow starts from:** the session of a single sign-on login with its refresh token, the login client and its secret, the person's token on the thread of a tool call, a connection per person in the pool, and a hook of the MCP SDK that is given a context for each operation.
- **What is added:** a new authentication of the MCP server connection; the discovery of the server's authorization server when the connection is checked; the two calls, in the common credential service of `USER-DELEGATED-SEARCH-PLAN.md` §4.3; the token asked at each operation.
- **The MCP client has three users**, and the design answers each: the tools of the agents (a person asks), the administration form (the administrator checks), and the content handler that publishes the resources of a server in a knowledge base (a workflow, with no person).
- **The identity provider decides.** It issues the grant only for the clients, people and servers its policy allows: the administrator of the provider governs which servers the people of the organization reach through Gebo.ai.

## 1. The protocol

What a client does, from the extension, from the MCP authorization specification of 2025-11-25, from the IETF draft the extension profiles (`draft-ietf-oauth-identity-assertion-authz-grant`, revision 06, read to the end) and from RFC 9728. Names and values are the ones of the texts; the section numbers are the draft's unless said otherwise.

### 1.1 Discovery

| Step | Request | What is read and checked |
|---|---|---|
| 1 | The MCP server answers `401` with `WWW-Authenticate: Bearer ... resource_metadata="<url>"`. Without the parameter the client builds the address itself: `/.well-known/oauth-protected-resource` inserted between the host and the path of the server's address (RFC 9728 §3.1), then without the path. | the address of the protected resource metadata; the `scope` of the challenge, when present |
| 2 | `GET` of the protected resource metadata | `authorization_servers`: at least one issuer. The `resource` of the document must be identical to the address the client called, otherwise the document is not used (RFC 9728 §3.3) |
| 3 | `GET` of the authorization server metadata: `/.well-known/oauth-authorization-server`, then `/.well-known/openid-configuration` | the token endpoint; `authorization_grant_profiles_supported` containing `urn:ietf:params:oauth:grant-profile:id-jag`, with `urn:ietf:params:oauth:grant-type:jwt-bearer` in `grant_types_supported` (§7.2). The `issuer` of the document must be identical to the issuer the address was built from, otherwise the document is not used (§9.5) |
| 4 | the metadata of the identity provider | `identity_chaining_requested_token_types_supported` containing `urn:ietf:params:oauth:token-type:id-jag` says the provider issues the grant (§7.1) |

The extension defines no capability in the `initialize` exchange: the values of steps 3 and 4 are the signals. A server that lists the profile does not promise to accept every provider (§7.2).

### 1.2 Request 1: the grant, at the identity provider

`POST` to the token endpoint of the identity provider the person logged in with (§4.3).

| Parameter | Value |
|---|---|
| `grant_type` | `urn:ietf:params:oauth:grant-type:token-exchange` |
| `requested_token_type` | `urn:ietf:params:oauth:token-type:id-jag` (required) |
| `subject_token` | the ID token of the person (required). A provider may also accept the refresh token of the login, with `subject_token_type` = `urn:ietf:params:oauth:token-type:refresh_token` |
| `subject_token_type` | `urn:ietf:params:oauth:token-type:id_token` |
| `audience` | the issuer identifier of the MCP server's authorization server: required, exactly one |
| `resource` | the resource identifier of the MCP server, as the metadata of 1.1 gives it, unchanged (recommended) |
| `scope` | the scopes asked (optional) |
| client authentication | required: the provider authenticates the client, and the ID token must have been issued to that same client (§4.3.3) |

So request 1 is made **with the client of the login**, the one the ID token was issued to.

Answer (§4.3.4): `issued_token_type` = `urn:ietf:params:oauth:token-type:id-jag`, `access_token` = the grant (a JWT of type `oauth-id-jag+jwt`), `token_type` = `N_A`, `expires_in` (300 in the extension's example), `scope` when it differs from the one asked.

| Refusal (§4.3.4.3, §9.3) | Meaning | What the client does |
|---|---|---|
| `invalid_request` | the subject token did not pass: expired, malformed, issued to another client | obtains a new subject token and asks again |
| `access_denied` | the client or the person is not authorized for that server by the provider's policy | nothing to retry: it is for the administrator of the provider |
| `invalid_target` | the audience is not a server the provider trusts, or the resource is not one of its | the request has to change |
| `insufficient_user_authentication` | the provider wants a stronger or more recent login | the person logs in again at the provider |
| `invalid_client` | the client did not authenticate | |

### 1.3 Request 2: the access token, at the MCP server's authorization server

`POST` to the token endpoint read in 1.1 (§4.4).

| Parameter | Value |
|---|---|
| `grant_type` | `urn:ietf:params:oauth:grant-type:jwt-bearer` |
| `assertion` | the grant of 1.2 |
| client authentication | the authorization server should require it: the client as registered there. A client not registered there may present its Client ID Metadata Document address as `client_id`, optionally with `private_key_jwt` (extension §5) |

The client id at the authorization server may differ from the one at the provider: the provider maps the two and writes the first in the grant (§3.1, §5.1).

Answer: `access_token`, `token_type` = `Bearer`, `expires_in`, `scope`. The authorization server should not return a refresh token: the grant takes its place (§4.4.4). The access token is audience-restricted to the MCP server and is sent as `Authorization: Bearer`.

| Refusal (§4.4.3) | Meaning | What the client does |
|---|---|---|
| `invalid_grant` | the grant did not pass (signature, audience, client, expiry) | a new grant from the provider may resolve it |
| `access_denied` | the grant is valid but the person or the client is not authorized at the server | another grant does not resolve it |
| `invalid_client` | no client authentication | |

### 1.4 When a token ends, and what is kept (§4.4.4, §9.2, §9.4)

- When the access token ends the client may present the same grant again while it is valid, or asks the provider for a new one with the ID token.
- When the ID token is past its end the client may obtain a new one with the refresh token of the login; when that is refused, the person logs in again.
- A grant is for one authorization server and is not presented to another.
- The tokens kept for this (ID token, refresh token) are kept apart from the client credentials, out of logs and addresses, bound to the session, and not past their end.

## 2. Facts from the code

### 2.1 The MCP client (`gebo.architecture.parent/gebo.architecture.mcp-clients`)

| # | Fact | Where |
|---|---|---|
| 1 | The connection to an MCP server has an authentication mode: `NONE`, `API_KEY`, `STATIC_BEARER_TOKEN`, `OAUTH2_CLIENT_CREDENTIALS`, `OAUTH2_AUTHORIZATION_CODE_PER_USER`, `USER_TOKEN_RELAY`, `TOKEN_EXCHANGE`. | `McpAuthMode`, `MCPClientConfig.authMode` |
| 2 | The three per-person modes do one thing: when the current `Authentication` is a provider token (`AbstractOAuth2TokenAuthenticationToken`) that token is sent as it is; otherwise a five-minute token is minted here for the current user: a local JWT of this installation (`LocalJwtTokenProvider.createToken`), which this installation's own API accepts as that user for those five minutes. The provider token is sent whatever its audience. | `McpClientConnector.exchangeCurrentUserToken`, `currentResourceServerToken`, `LocalJwtTokenProvider` |
| 3 | The client-credentials mode reads the OAuth2 configuration named by `oauth2AuthenticatorCode` (`IGOauth2RuntimeConfigurationDao.findByCode`), its token address and its client secret id, and asks a token with `grant_type=client_credentials`. The client id and the secret go in the form body, whatever client authentication method the configuration states, and no scope is sent. | `McpClientConnector.resolveClientCredentialsToken`, `GOauth2AccessTokenServiceImpl` |
| 4 | The `Authorization` header is computed once, when the connection opens, and captured by the request customizer. | `McpClientConnector.buildAuthorizationCustomizer` |
| 5 | Connections are kept in the memory of the instance for 300 seconds (`connection-pool-ttl-seconds`), under the key *connection code + username* for the per-person modes and *connection code* for the others; a failed operation reconnects once. The sessions of one person share the connection of a per-person mode, and the token it was opened with, for those 300 seconds. | `McpClientPool`, `McpClientsConfig` |
| 6 | The MCP SDK in use (`mcp-core` 2.2.1): every operation of the synchronous client that Gebo.ai calls goes through `withProvidedContext` (`addRoot` and `removeRoot`, which Gebo.ai does not call, do not), which writes the context given by the client's supplier (`transportContextProvider`) into the operation when it is subscribed. Both HTTP transports call the request customizer on every request they make (a message, the reopening of the stream, the closing of the session; for SSE the connection and each post) with the context found there, or an empty one. Closing the client does not go through the supplier: its requests carry the empty context. | bytecode of `McpSyncClient`, `HttpClientStreamableHttpTransport`, `HttpClientSseClientTransport` |
| 6b | The Streamable HTTP transport of the SDK takes a handler called when the server refuses the authorization of a request (`authorizationErrorHandler`); Gebo.ai sets none today. | bytecode of `HttpClientStreamableHttpTransport.Builder` |
| 7 | The connection check opens a connection of its own with the configuration of the form, through the same method the pool opens the connections of the tool calls with (`McpClientConnector.connectAndInitialize`), reads tools, resources and prompts, and sets them on the configuration it answers; they are stored when the form is saved. A refusal shows the status and the `WWW-Authenticate` header: *The MCP server refused the credentials*. | `McpClientManagementServiceImpl.testAndDiscovery`, `McpClientConnector.describeAuthorizationRefusal` |
| 8 | The tools an agent gets are built from the tools **stored** on the connection by the check; no connection opens when an agent is assembled. | `MCPToolsExporterImpl.getToolCallbacks`, `McpRemoteToolCallback` |
| 9 | An OAuth2 configuration in use by a connection is declared to the security module, which lists the uses of a configuration. Today a connection declares it in the client-credentials mode only. | `McpClientOauth2ConfigurationUsage` (`IGOauth2ConfigurationUsage`) |
| 10 | Remote A2A agents have the same seven modes and the same resolution of the caller's token. | `A2AAuthMode`, `A2AClientConnector` (`gebo.architecture.agents.protocols`) |

### 2.2 Who uses the MCP client

| # | Fact | Where |
|---|---|---|
| 11 | **The tools of the agents.** Every tool an agent calls is wrapped so that it runs with the `Authentication` captured from the request: the same object, so a provider token is still there when the remote tool is called. | `RunAsToolCallback`, `ReactiveIdentityUtil.create()` (`GAbstractConfigurableChatModel`) |
| 12 | **The administration form**, served by `McpClientConfigController` (`gebo.architecture.brain.controllers`), with the administrator's request. | `McpClientManagementService` |
| 13 | **The content handler of the MCP servers** (`gebo.systems.parent/gebo.mcp-client.content.handler`): the data source `MCPClientProjectEndpoint` names a connection (`mcpClientConfigCode`) and publishes its resources in a knowledge base. Listing and reading the resources go through the same pool, both when the administrator browses them in the data source editor and when the ingestion workflow reads them, which has no person: there a per-person mode finds no current user and the connection is not opened (the reading of the current user fails with *Not authenticated*). | `MCPClientBrowsingService`, `GMCPClientRemoteVirtualFilesystemConsumingServiceImpl`, `McpClientConnector.exchangeCurrentUserToken` |
| 13b | The Enterprise repository replaces that handler with a subclass that delegates to it unchanged (`enterprise.gebo.mcp-client.content.handler`). The Pro repository has no code of its own on the MCP connections. The office plugin repository carries a generated client that includes `MCPClientConfig`. | `EnterpriseGMCPClientContentManagementHandlerImpl`; search of the three repositories |

### 2.3 Runs with nobody connected (`gebo.architecture.chat.agents.layer`)

| # | Fact | Where |
|---|---|---|
| 14 | A tool listed in an agent's `toolsNeedingConfirmation` (remote MCP tools included) is put to a person before it runs: Allow or Deny, in the conversation and among the human in the loop requests. | `ConfirmingToolCallback` |
| 15 | When the person answers **in the conversation**, the chat request that carries the answer runs the agent again when the dispatcher gives it the run (`CLAIMED`): it is the person's own request, with their token. When the run is held by the dispatcher, or mandatory questions are still open, the agent is run by the dispatcher as in fact 16. | `ConditionEventDispatcher.claimForRequest`, `ConditionEventsReactionRecorder` |
| 16 | When the answer comes **from elsewhere** (the human in the loop panel, a condition event), the agent is run again *as the session's owner, unattended*: the identity is rebuilt from the user record, with no token. The same holds for an action request performed after it was allowed. | `ConditionEventDispatcher` (`IdentityUtil.create(owner)`), `ActionRequestPerformer` |
| 16b | These two are the only runs of an agent with a rebuilt identity in this repository; two other pieces of it call a model with a rebuilt identity and no tools of a connection: the autotune of the retrieval thresholds (the system user, on a schedule) and the shrinking of a chat's messages (the chat's user). The Pro repository adds the steps of its processes (BPMN, CMMN) and its harness runner, which run as an account by name, with no token. | search of `IdentityUtil.create(` in the three repositories |

### 2.4 The single sign-on (`gebo.architecture.parent/gebo.architecture.platform`, package `ai.gebo.security`)

| # | Fact | Where |
|---|---|---|
| 17 | At the login the provider gives an access token, an ID token and possibly a refresh token. The browser is given the access token when the API accepts it for that person, the ID token otherwise. | `GBackendOauth2LoginSPASupportServiceImpl.tokensOf`, `GOauth2TokenSessionService.open` |
| 18 | The session of the login is stored: login configuration, username, which of the two tokens was handed out, that token and the refresh token, encrypted, and the hash of every token handed out. **The ID token is stored only when it is the one handed out.** The encryption is the one of `IGeboCryptingService`: the key of the keystore set under `ai.gebo.crypting.keystoreConfig`, or of the keystore bundled in the platform module when none is set; the transformation is `AES`, which on Java 25 gives the same output for the same input (observed). Two more places hold tokens of a login: the delivery record of the login (the token handed out, encrypted, deleted when the browser fetches it) and the authorized client Spring files in the secret store (access and refresh token, removed by the success handler at the end of a completed login). | `GOauth2TokenSession`, `GeboCryptingServiceImpl`, `GBackendOauth2LoginSPASupportServiceImpl`, `GOauth2AuthorizedClientService`, `GOAuth2AuthenticationSuccessHandler` |
| 19 | The session of a presented token is found from the hash of the token, also for a token handed out earlier and since renewed. | `GOauth2TokenSessionService.sessionIdOfToken` |
| 20 | The renewal sends the refresh grant with the login's own client; the answer carries access token, ID token and refresh token. It is asked by the browser through `TokenRenewController`, runs under a lock of the instance, re-reads the session from the store and answers a session renewed elsewhere with its current token. | `GOauth2TokenSessionService.renew`, `GOauth2TokenRefresherImpl` |
| 27 | A session is found by its id or by the hash of a token; this repository has no reading by owner. The store of the live sessions (`GUserSession`, same id as the single sign-on session) has one, `findByUsernameAndRevokedFalse`; its record is written at the first authenticated request of the session. A logout or a revocation closes the session: the refresh token is revoked at the provider when the configuration names a revocation address (in the bundled library, `aws_cognito`), and the tokens kept here are forgotten. A session whose last token ended is removed by a timed purge, 24 hours later. | `Oauth2TokenSessionRepository`, `GOauth2TokenSessionService.sessionEnded`, `purgeExpired`, `GOauth2TokenRevokerImpl`, `GUserSessionServiceImpl` |
| 21 | An OAuth2 configuration is of type `AUTHENTICATION` (a login) or `INTEGRATION` (a client towards another system); it holds the provider's addresses, the client authentication method, the grant type and the id of the client secret; read through its DAO, it carries the client id and the secret. | `Oauth2RuntimeConfiguration`, `Oauth2ProviderConfig`, `Oauth2ConfigurationType`, `GOauth2RuntimeConfigurationDaoImpl` |
| 21b | The client authentication methods a configuration can state are `CLIENT_SECRET_BASIC`, `CLIENT_SECRET_POST`, `CLIENT_SECRET_JWT`, `PRIVATE_KEY_JWT` and `NONE`. The code that authenticates a client does it with the client secret; nothing in the repository signs a client assertion or publishes keys. | `Oauth2ClientAuthMethod`, `Oauth2ClientRegistration`, search of `client_assertion`, `JWKSource` and `NimbusJwtClientAuthenticationParametersConverter` in the main code |

### 2.5 The microservices (poms under `gebo.apps.parent/gebo.microservices.apps.parent`)

| # | Fact | Where |
|---|---|---|
| 22 | The MCP client runs in **two** services: `brain.gebo.ai` (the tools of the agents and the administration controller) and `mcpclient.gebo.ai` (the content handler of fact 13). Both read the connections from the shared store `brain-gebo`; each has its own pool. | the two `pom.xml`, `mcpclient.gebo.ai/.../application.yml` |
| 23 | The single sign-on logins are completed on `heimdall.gebo.ai`, which alone holds the sessions. The other services ask it for the stored OAuth2 configurations and for the session of a token. | `Oauth2ClusterController` (`findStoredOauth2Configurations`, `findSessionOfExternalToken`), `RestOauth2StoredConfigurationsSource`, `RestExternalTokenSessionDirectory` (`gebo.microservices.security.client`) |
| 24 | The client secret of an OAuth2 configuration is not sent by heimdall: it is in the secret store and each service reads it from there. | comment of `Oauth2ClusterController`, `gebo.microservices.secrets.client` |
| 25 | Every service receives the same provider token the browser presents and verifies it with the configurations of fact 23. The gateway routes `/<context name>/**` to the service of that name with no rewriting and sets no filter on the request headers; the cluster endpoints of heimdall are not routed at the edge. | comment of `Oauth2ClusterController`; `gateway.gebo.ai/.../application.yml`, `GeboTopologyRouteDefinitionLocator` |

### 2.6 The form (`gebo.ui/projects/gebo-ai-admin-ui`)

| # | Fact | Where |
|---|---|---|
| 26 | Since 2026-12-01 the MCP and the A2A connection forms offer two authentications, None and API Key, with the secret chosen beside the mode. The select of the OAuth2 configuration was removed from both forms that day, with the helper that filled it (`Oauth2ConfigurationChoices`); a stored connection in another mode is shown with its mode and keeps it, with its OAuth2 configuration, when saved untouched. | commit `0b4d7b71e`, `gebo-ai-mcp-client-admin.component`, `gebo-ai-a2a-client-admin.component` |
| 28 | The user editor has a field **Login configuration**: a `geboai-editable-listbox-component` filled by `OAuth2AdminController.getOauth2LoginConfigurations`. The same controller lists every OAuth2 configuration with its type (`getOauth2Configurations`). | `gebo-ai-user.component`, `OAuth2AdminController` (`gebo.architecture.security.server`) |

### 2.7 The tests that exist

| # | Fact | Where |
|---|---|---|
| 29 | The single sign-on session is tested in the monolith against a real Keycloak container (image `quay.io/keycloak/keycloak:26.0`): tokens issued and renewed by Keycloak, verified by the API. | `Oauth2ProviderTokenSessionIntegrationTest` (`gebo.ai.app`), `Oauth2UserMatchingKeycloakIntegrationTest` (`integration-tests/oauth2-integration-tests`) |
| 30 | The MCP client is tested against an MCP server of the SDK started inside the test, registered through the administration controller and called as an agent calls it; the ingestion of resources against the reference server in a container. | `McpClientTimeoutsIntegrationTest`, `MCPServerIngestionIntegrationTest` (`gebo.ai.app`) |

## 3. Design

### 3.1 The connection form

**Authentication Mode** gains a third choice beside None and API Key: **Single sign-on of the person**. This brings back to the form a select of OAuth2 configurations, which the change of fact 26 took out (decision 10, taken). With the mode the form shows:

| Field | Control | Content |
|---|---|---|
| **Login configuration** | the control of the same field in the user editor (fact 28) | the provider whose ID token starts the flow; the people who logged in with it reach the server |
| **Client at the server's authorization server** | optional dropdown of the OAuth2 configurations of type `INTEGRATION`, read with `getOauth2Configurations` (fact 28), with *create new*. **Shown only when the check of the connection found that the server has an authorization server of its own**, or when the connection already names a client (decided 2026-12-30): step 3 of the check compares the token address the server's authorization server declares with the one of the login configuration and stores its verdict in `oauth2SeparateAuthorizationServer`, which the check answers also when a later step fails, so that the form can show the field | not shown in the base case (below): the client of the login configuration makes both requests. For a server with an authorization server of its own, which trusts the identity provider of the login configuration: client id, secret, authentication method and token address registered there; it is the existing `oauth2AuthenticatorCode`. The client secret is sent to the token address of this configuration and to no other (3.3). The grant names the client in its claim `client_id`, which the provider writes: the authorization server compares it with the client that presents the grant (§7.3, point 2) |
| **Scopes** | text, optional | left empty, the check fills it with the scopes of the server's challenge, or with its `scopes_supported`; they are sent in both requests (§7.3, point 3) |
| **Authorization server** | read only | the issuer found by the check (3.2), stored with the connection |
| **Resource** | read only | the resource identifier of the server found by the check, stored with the connection |

**The base case: one provider for both sides.** An organization that signs its people in to Gebo.ai through its identity provider has its MCP servers rely on that same provider: Gebo.ai is registered there once, as the application of the login configuration, and that registration is the fact the single sign-on of the people and the access to the servers both rest on. With **Client at the server's authorization server** empty, the client of the login configuration asks the grant (request 1) and redeems it (request 2) at the one token address of that configuration. The check says at its step 3 whether the authorization server the MCP server names is the provider of the login configuration; when it is another one and no client is chosen, it says to choose the client Gebo.ai has there. The dropdown stays for the server with an authorization server of its own (in the environment of §7: Keycloak in front of the MCP server, Janssen as the provider).

The stored mode is a new value of `McpAuthMode`, `IDENTITY_ASSERTION_GRANT` (decision 1, taken); the fields are `oauth2LoginConfigurationCode`, `oauth2AuthenticatorCode`, `oauth2Scopes`, `oauth2AuthorizationServer` and `oauth2Resource` of `MCPClientConfig`. The configurations the connection names are declared as in use by it (fact 9).

### 3.2 The check of the connection

**Check MCP Server connectivity** with the new mode does the discovery of 1.1 and then the whole flow as the administrator who presses it:

1. calls the server without a credential and reads the challenge;
2. reads the protected resource metadata and verifies that its `resource` is identical to the address of the connection (1.1, step 2);
3. reads the authorization server metadata, verifies its `issuer` and looks for the `id-jag` grant profile and for the JWT bearer grant type (step 3). An authorization server that lists the grant type and not the profile is tried all the same, and the form says the profile is not listed: Keycloak 26.8.4 is so (§7.3, point 10). The client of request 2 is the chosen OAuth2 configuration, and with none chosen the login configuration (3.1). When the server names several authorization servers, the one whose token address is the one of that configuration is taken. When the token address the metadata name is the one of the login configuration and no client is chosen, the form says that the provider of the login is the authorization server too; when it is not the one of the configuration, the form says so, and with no client chosen it says to choose the client Gebo.ai has at that authorization server;
4. reads the metadata of the provider of the login configuration and looks for the grant among the token types it issues (step 4);
5. makes the two requests of 1.2 and 1.3 for the administrator's own session;
6. initializes the MCP session with the access token and reads tools, resources and prompts as today;
7. reads the server as a data source of a knowledge base reads it (3.6): asks at that moment a token as the application, with the client of the connection, opens a connection of its own with it and lists the resources. This step needs no person, so it is made also for an administrator signed in another way; it informs or warns and never changes the outcome of the check, because a connection that serves only the tools of the agents does not need it. A server that declares no resources is told so.

**The check is the run-time path** (a requirement, 2026-12-30: the check in the administration form goes on working and shows the real conditions of operation). Today the check and the calls of the tools open their connection through one method (fact 7): what the check shows is what a call meets. The new mode keeps it so:

- the check takes the values of the form as they are, also before they are saved, as today;
- it obtains the token through the same credential service a tool call uses (3.3), and the connection through the same connector;
- nothing comes from the tokens kept in memory: the two requests are made at every press, so a change of policy at the provider or at the authorization server shows at the next press;
- every step answers what the server answered, as it came;
- the check of the modes that exist does not change.

It runs for the session of the administrator who presses it, signed in through the login configuration chosen in the form: the condition of every person who will call the tools (decision 12 for an administrator signed in another way).

The messages of the form say where the flow stopped: the server declares no authorization server, the authorization server lists neither the grant profile nor the JWT bearer grant type, the provider does not list the grant, the provider refused the grant, the authorization server refused the redemption; a refusal is shown with its code and what it means (the tables of 1.2 and 1.3). The issuer and the resource found are stored with the connection: at run time the flow uses the stored ones, and a challenge naming another authorization server is reported and not followed.

The tools stored are the ones the server shows the administrator who checks (fact 8): they are what the agents are given, and each call then runs with the rights of the person who asks.

### 3.3 A call of a remote tool

On the thread of the tool call, with the `Authentication` of the request (fact 11):

1. the presented token is a provider token of the login configuration chosen on the connection; its session is found from its hash (fact 19);
2. a valid access token for *this session and this connection* is looked for in the memory of the instance;
3. otherwise the ID token of the session is taken (3.4), request 1 is sent to the provider with the login's client, request 2 is sent to the token address of the OAuth2 configuration of the connection's client, which is the login configuration itself when the connection names no other client (3.1); each request authenticates its client with the method its OAuth2 configuration states, Basic or form body (§7.3, point 14);
4. the access token is kept until shortly before its `expires_in`;
5. the request customizer puts it in `Authorization: Bearer`.

The token is resolved for each operation: the supplier of the transport context (fact 6) resolves it when the operation starts and puts it in the context, and the customizer reads it from there. A request the transport makes with the empty context (the closing of the session, fact 6) takes the token last resolved for that connection, which the pooled connection keeps. The header is no longer captured when the connection opens (fact 4), and the pool goes on keeping one connection per connection code and person.

**Where the client secret goes.** The address of the authorization server comes from documents the MCP server publishes (1.1): a server could name any address there. So request 2, which carries the client secret, goes only to the token address written in the OAuth2 configuration the administrator chose for the connection; the issuer found by the check is used as the audience of the grant, and the token address its metadata name is compared with the configuration's and shown when it differs (3.2). No document is read when a tool is called: the documents are read by the check, by an administrator.

When the server refuses the token of a request, the handler of fact 6b drops the access token kept for that session and connection, and the request is made once more with a new one; a second refusal is the outcome of the operation, which is not tried again on another connection. The legacy SSE transport of the SDK takes no such handler: there a refused token is the outcome of the operation. The grant of request 1 is used once and not kept (1.4).

Steps 1 to 4 are an implementation of the service of `USER-DELEGATED-SEARCH-PLAN.md` §4.3 that *turns the current identity into a credential for a target*: the target here is the pair authorization server and resource. It lives in the security part of `gebo.architecture.platform`; `McpClientConnector` asks it and does not talk to the provider itself.

### 3.4 The ID token of the session

Request 1 needs the ID token.

- When the browser was given the ID token (fact 17), the presented token **is** the ID token: nothing else is needed.
- When the browser was given the access token, the ID token of the login is not stored today (fact 18). The design keeps it in the session, encrypted like the refresh token, and replaces it at every renewal, whose answer carries a new one (fact 20). An ID token past its end is renewed through the session's renewal, under its lock, before the exchange (decision 3, taken); a provider whose renewal answer carries no ID token gives none, and the session ends with the one it has (§7.3, point 13).

### 3.5 When nobody is connected

| Case | Fact | What the design does |
|---|---|---|
| the person logged in with a password or calls with an API key | 2 | the tool answers: the server is reached with the single sign-on of the organization, log in with it |
| the person logged in with another login configuration | | the same, naming the configuration |
| a confirmation answered in the conversation | 15 | the person's own request: the flow of 3.3 |
| a call a person allowed, run after an answer in the human in the loop panel, or an action request performed later | 16 | no token is presented: the grant is asked from the open single sign-on session of the owner (below) |
| a condition event, a timed run | 16 | the tool answers that it needs the person connected |
| the provider answers `invalid_request` | | a new ID token is obtained with the session's renewal (3.4) and the grant is asked once more |
| the provider answers `access_denied` or `invalid_target` | | the tool answers that the provider does not allow this server for the person, naming the code: it is for the administrator of the provider |
| the provider answers `insufficient_user_authentication` | | the tool answers that the provider asks a new login |
| the authorization server answers `invalid_grant` | | a new grant is asked once and redeemed; a second `invalid_grant` is the answer of the tool, with the description the server gives: it is what tells a person the server does not know from a grant for another audience (§7.3, points 4 to 6) |
| the authorization server answers `access_denied` | | the tool answers that the server does not allow the person, naming the code |
| a step of a process or a harness run of the Pro edition (fact 16b) | 16b | the tool answers that it needs the person connected |

The answer goes to the agent as the result of the tool, so the agent tells the person what to do, and to the log as a security event.

**From the open session of the owner** (decision 11, taken). For a call a person allowed, the credential service looks for the sessions of the owner on the login configuration of the connection that are not closed (a new reading of the sessions store, fact 27) and takes the most recent one. It uses the ID token kept there (3.4) or, when that one is past its end, renews the session with its refresh token as the browser's renewal does (fact 20), keeping the new tokens in the session. The call then runs in the owner's name. It works as long as the login lasts: a logout or a revocation closes the session and gives its tokens up (fact 27), and from then on the tool answers that it needs the person connected. The log names the owner, the person who allowed the call and the session used.

### 3.6 The resources of the server in a knowledge base

The content handler reads the resources of a connection in the ingestion workflow, with no person (fact 13). The Enterprise handler delegates to the same code (fact 13b), so what follows holds there unchanged. A knowledge base is read once for all its readers and is governed by its own access list, so what feeds it is a credential of the connection, not the one of a person. **Decided 2026-12-30 (decision 4): the content handler reads the server as the application Gebo.ai itself.** When a data source names a connection in the mode of the single sign-on of the person, the content handler of the MCP servers (`gebo.systems.parent/gebo.mcp-client.content.handler`) asks a token as the application, with the client the connection already uses (the client of the login configuration in the base case) and the client-credentials grant, and lists and reads the resources with it. The form gains nothing. What the application may read is decided by the identity provider and by the server.

The scope is that handler and that mode only: a data source on a connection with None or API Key, every other content handler, and the access lists and the search of the knowledge bases stay as they are. The tools of the agents go on with the token of the person who asks; only the content handler calls the entry of the pool that serves the application, with a connection of its own that a person's call never shares.

How it is built: `IGIdentityAssertionCredentialService.forApplication` (`gebo.architecture.platform`) asks the token at the token address the OAuth2 configuration of the client names, with `grant_type=client_credentials`, the scopes and the `resource` of the connection, and keeps it in memory until near its end under a key no session can have; `McpClientPool.executeAsApplication` (`gebo.architecture.mcp-clients`) runs an operation on a connection kept under a key no person's connection can have, opened by `McpClientConnector.connectAndInitializeAsApplication`; a token the server refuses is dropped and asked once more. On a connection in any other mode `executeAsApplication` is `execute`. The three calls of the content handler (the tree of the data source editor, the listing and the reading of the ingestion) are the only callers, with step 7 of the check (3.2). In the microservices the content handler runs in `mcpclient.gebo.ai` and reads the configuration of the client as request 2 does: no call to heimdall is added.

Tried by hand that day on the environment of §7: Keycloak issued the token to the client as it was registered, Janssen once the client had the client-credentials grant, and both MCP servers listed their resources with it. The two ways written first (an optional secret on the connection; a second connection with an API key) need a server that also accepts a fixed key, and are not built.

### 3.7 In the microservices

The services that need a token for an MCP server are `brain.gebo.ai` and, for browsing as the administrator, `mcpclient.gebo.ai` (fact 22). Each reads the two OAuth2 configurations from heimdall and their client secrets from the secret store, as today (facts 23, 24).

- **Request 2** is sent by the service that calls the MCP server.
- **Request 1** needs the ID token. When the presented token is the ID token, the calling service has everything it needs. When the browser holds the access token, the ID token is in the session on `heimdall.gebo.ai`, and so is the refresh token for the calls of 3.5 that run from the owner's open session.

**`heimdall.gebo.ai` always makes request 1** (decision 5, way A). One operation of `Oauth2ClusterController`, `issueIdentityAssertionGrant`, beside `findSessionOfExternalToken`: it takes the login configuration, the audience, the resource and the scopes and answers the grant, or where and why there is none, with the error code and the description of the provider. The ID token and the refresh token never leave heimdall.

- **For the person whose request it is**, the calling service presents the person's own token as the bearer of the call. Heimdall verifies it as it verifies every request, finds the session it was handed out by and asks the provider. Nothing in the body says who the person is.
- **For an owner who is not connected** (the calls of 3.5 that run from the owner's open session), the body names the owner, and heimdall answers only a caller that presents a token of the platform's own identity: a person who names an owner is refused, whatever their role, and so is any token of an identity provider.
- Like the other operations of that controller it answers only the addresses of the services registered in the cluster, and it is not routed at the gateway.
- Heimdall does not know the MCP connections, which are stored by `brain.gebo.ai`: the audience, the resource and the scopes are the ones the calling service read from its connection, as in the monolith, and which of them a person may have is the policy of the identity provider.

In the calling services the source of the grants (`IGIdentityAssertionGrantSource`) is `RestIdentityAssertionGrantSource` of `gebo.microservices.security.client`, which takes precedence over the one that reads the service's own sessions; everything above it is the code of the monolith, unchanged: the credential service keeps the access tokens, makes request 2 and asks a new grant when the authorization server answers `invalid_grant`. A heimdall that does not answer is a failure of step 5 that says so.

The way not taken (B): the calling service makes request 1 itself when it holds the ID token, and asks heimdall only in the other cases.

This is a new call from `brain.gebo.ai` and `mcpclient.gebo.ai` to `heimdall.gebo.ai`, of the same kind as the two they make today. `USER-DELEGATED-SEARCH-PLAN.md` §4.3 proposes the same operation for the search handlers.

### 3.8 Several instances

The access tokens and the connections are kept in the memory of each instance (fact 5): another instance makes the two requests for itself, and every token it obtains is valid.

The renewal of a session, which 3.4 goes through for an ID token past its end, re-reads the session and answers a session renewed elsewhere with its current token (fact 20). The design uses the renewal as it is. What a provider that rotates refresh tokens answers when two instances renew one session at the same moment is not verified here (§6).

### 3.9 The configuration assistant

- `MCPClientConfig.authMode` is drafted by the configuration architect (`@GAgentDraftable`, PR #577): its description gains the new value and when it applies.
- The public registry of the MCP servers does not say how a server signs people in. The check of 3.2 does: its messages are what the assistant reads back to the administrator.
- The guide `mcp-server-connection.md` gains the new authentication: what to ask the administrator of the identity provider (a policy allowing the Gebo.ai client to obtain grants for the server) and of the MCP server (a client for Gebo.ai at its authorization server).

### 3.10 What the person sees

- **Each call is the person's own.** The token is issued in the name of the person who asks, the connection is theirs, and the server answers with what that person may see and do there.
- **The sign-in asks nothing.** The agreement is given once by two administrators: the one of the identity provider, whose policy names the Gebo.ai client, the people and the server; and the one of the MCP server, whose authorization server trusts that provider. A person who logged in to Gebo.ai with the single sign-on calls the tool and gets its answer.
- **The action is confirmed where the agent says so** (fact 14): the call and its arguments are shown, the person answers Allow or Deny. Answered in the conversation, the call runs at once with the person's token (fact 15); answered in the panel, it follows the rule of 3.5 (fact 16).

### 3.11 What changes around

- **API:** a value of `McpAuthMode`; on `MCPClientConfig` the login configuration, the scopes, the stored issuer and resource, the credential of 3.6. The generated clients are regenerated in the six places, with `MICROSERVICES-CONTROLLERS.md`; the generated client of the office plugin repository follows at its next regeneration (fact 13b).
- **Form:** the third authentication and its fields, with their `en.json` and `it.json` keys.
- **Logs:** at DEBUG, each of the two requests with the connection, the person, the audience and the outcome, never a token.
- **Remote A2A agents** (fact 10): the credential service serves `A2AClientConnector` unchanged, and the A2A form has the authentication (decision 6): 3.12.
- **The other per-person modes** go on as they are. The token resolved for each operation (3.3) can serve them too, which answers the two defects `USER-DELEGATED-SEARCH-PLAN.md` §3.9 lists for the pool.

### 3.12 Remote A2A agents

A remote A2A agent (`A2ARemoteAgentConfig`, `gebo.architecture.parent/gebo.architecture.agents.protocols`) has the same authentication, `A2AAuthMode.IDENTITY_ASSERTION_GRANT`, shown in its form as *Single sign-on of the person*, with the fields of 3.1: the login configuration, the client at the agent's own authorization server (shown when the check finds one), the scopes, and the authorization server and resource the check found.

- **What the agent declares.** An agent says how it is reached in its card, which is served without a credential. The check takes the authorization server and the resource from the protected resource metadata the agent names when it refuses a request without a credential (1.1), when it names one; else from the OpenID Connect or OAuth2 scheme of the card, the resource being the address the calls go to; the scopes are the ones the card's requirement asks.
- **The check** has six steps: 1. the agent without a credential (the card, then the address of the calls); 2. what the agent declares of its authorization; 3. the authorization server of the agent, and whether it is the identity provider of the login; 4. the identity provider; 5. the two token requests, in the name of who presses the check; 6. the agent called with that token, with the request `GetExtendedAgentCard`, which sends no message and starts no task. **Refresh agent card** of a saved agent runs the same check. An administrator not signed in through the login configuration gets steps 1 to 4 and the skills of the card (decision 12).
- **A call.** A message to the agent, streamed or not, and the file an answer names, carry the token of the person the call is made for, asked of the credential service for that person's session and this agent. The token goes only to the address the check found; a token the agent refuses is replaced once.
- **In a network of agents** the remote agent is called under the identity of the person the network runs for: `RemoteA2ANetworkAgentService` sets that identity for the call itself, for this mode and for the per-user modes that were there.
- **A person with no single sign-on session** is told what to do. The network shows them the failure of the agent, *"it needs the person connected to Gebo.ai through the login configuration … Log in with it and ask again"*, and the agent is not called.
- **The OAuth2 configurations** an agent names are declared to the platform as the MCP connections' are, and kept from deletion while the agent uses them.
- **In the microservices** the A2A client runs in `brain.gebo.ai`: request 1 is asked of heimdall with the operation of 3.7, request 2 and the call are made by brain.

## 4. Phases

| # | Phase | Content | How it is tried |
|---|---|---|---|
| 0 | Decisions | §5 | |
| 1 | Credential service | the ID token in the session; the reading of the sessions by owner; request 1 and request 2; the memory of access tokens; the cases of 3.5 | unit tests; a monolith integration test in the form of fact 29: Keycloak for the login and its tokens, and a local HTTP server that answers request 1 and request 2 (see §6 on what Keycloak does of the two) |
| 2 | MCP client | the new mode, the discovery and the check, the token for each operation, the refused-token handler, the stored issuer and resource, the declared uses | the same integration test with an MCP server of the SDK started in the test (fact 30) that accepts only its own audience |
| 3 | Content handler | the token of the application of 3.6 in browsing and ingestion, for a connection in the new mode | the handler's integration test |
| 4 | Form and guide | the fields of 3.1, the messages of 3.2, the guide, the assistant's description | UI specs; the form in a browser |
| 5 | Microservices | the operation of heimdall, the calls from `brain.gebo.ai` and `mcpclient.gebo.ai`, the generated clients | the architectural test stack |
| 6 | The local environment | the flow end to end on the environment of §7 | Gebo.ai with Janssen, Keycloak and the MCP server of §7 |

## 5. Decisions needed

1. **The stored mode.** *Decided 2026-12-30:* a new value of `McpAuthMode` for this flow; the stored `TOKEN_EXCHANGE` connections keep what they do today.
2. **The client at the MCP server's authorization server.** *Decided 2026-12-30:* a registered client chosen in the form, as in 3.1, which is how the form was drafted from the start (`oauth2AuthenticatorCode`). *Refined 2026-12-30:* the base case is one provider for both sides, so the choice is optional: left empty, the client of the login configuration is the client of both requests (3.1); a client is chosen only for a server with an authorization server of its own. A Client ID Metadata Document published by Gebo.ai is not part of this work. The trial of §7.3 (point 2): the two authorization servers know Gebo.ai under the same client identifier, the one the provider writes in the grant. The metadata document was tried on 2026-12-30 (§7.3, points 15 to 17): at these two vendors it asks Gebo.ai for a published document, published keys and signed client assertions for the login and for both requests (fact 21b), and at Keycloak the client still has to be set up by its administrator.
3. **The ID token.** *Decided 2026-12-30:* kept in the session, encrypted like the refresh token, as in 3.4. The other way was to ask it of the provider with the refresh token each time an exchange is needed. The trial of §7.3 (point 8): presented as the subject token of request 1, a refresh token gives at Janssen a grant with an empty subject; the ID token gives the person's.
4. **The credential for the knowledge bases** (3.6). An optional secret on the connection, used by the content handler; or a second connection to the same server, with an API key, named by the data source. Proposed: the secret on the connection. *Decided 2026-12-30:* neither: the MCP client content handler reads such a connection as the application Gebo.ai itself (§3.6); nothing else of the knowledge bases changes.
5. **Who makes request 1 in the microservices** (3.7): heimdall always (A), or the calling service when it holds the ID token (B). *Decided 2026-12-30:* A, which is also the approval of the new call from `brain.gebo.ai` and `mcpclient.gebo.ai` to `heimdall.gebo.ai`.
6. **Remote A2A agents** in the same work, or after. *Decided 2026-12-30:* in the same work. Built as 3.12 says.
7. **A provider to try on.** *Decided 2026-12-30:* no tenant; a complete local environment beside the development stack (§7).
8. **The access tokens.** In the memory of the instance, as in 3.3; or stored encrypted and shared by the instances. Proposed: in memory.
9. **A confirmation of the person.** The flow asks the person nothing (3.10). Whether Gebo.ai itself asks each person once, at the first use of a server, before it obtains a token in their name. Proposed: no question of its own; the confirmation of the calls set on the agent stays the place where a person allows an action.
10. **The form.** *Decided 2026-12-30:* the third authentication and the two selects of OAuth2 configurations come back to the MCP connection form (fact 26). The A2A form follows decision 6: it has the same authentication and fields (3.12).
11. **Runs with nobody connected** (3.5, fact 16). *Decided 2026-12-30:* a call a person allowed runs in the owner's name, with a grant asked from the owner's open single sign-on session; the other unattended runs get the answer of the tool.
12. **The check by an administrator who is not signed in through the chosen login configuration** (a local account, another provider). Steps 1 to 4 of 3.2 need no person; steps 5 and 6 need the session of a single sign-on login. Proposed, and built so: the check does steps 1 to 4, shows their answers, keeps the authorization server and the resource it found, and says that the last two are made when the administrator is signed in through that login configuration.

## 6. What is verified and what is not

- **Read in the code for this design:** every fact of §2, each from the class named beside it, and read a second time on 2026-12-30 by a separate reading of the same classes, whose corrections are in facts 2, 3, 5, 6, 7, 13, 15, 16b, 18, 21, 21b and 27, in this repository and, for facts 13b and 16b, in the Pro, Enterprise and office plugin repositories (read only). Facts 6 and 6b are read from the bytecode of `mcp-core` 2.2.1.
- **Read in the texts:** the extension (stable, 2026-07-28); the MCP authorization specification of 2025-11-25; the IETF draft at revision 06, to the end but for two passages of about a hundred characters (inside §4.4.1 and §9.11.1); RFC 9728 §3, §3.1, §3.3, §5.1, §7.3. The extension cites the draft at revision 04: §1 follows the draft at 06 where the two differ (`resource` recommended).
- **Keycloak, from its own pages** (release notes, token exchange guide, JWT authorization grant guide; the notes of 26.5 to 26.8 through a summary, to read again before building):
  - *as the authorization server of an MCP server:* it accepts the grant since 26.7.0, experimental, feature `identity-assertion-jwt`; the plain JWT authorization grant is supported since 26.6.0;
  - *as the identity provider:* nothing read says it issues the grant; its standard token exchange takes an access token as subject, not an ID token.

  So Keycloak alone does not give the whole flow: §7 sets the local environment it is tried on, with a provider that issues the grant.
- **Not verified:**
  - the answer of a provider that rotates refresh tokens to two renewals of one session sent together by two instances (3.8), to be entered in [`HA-GAPS.md`](HA-GAPS.md) when it is a gap;
  - which identity providers issue the grant today and under which product name; which MCP servers list the grant profile;
  - the sender-constrained variants of the draft (DPoP, mutual TLS, §9.11): the design does not use them.
- **Tried by hand, 2026-12-30, on the environment of §7:** the login at Janssen, request 1, request 2 at Keycloak and the call of the MCP server, for two people, and ten cases that are not in order; the results are in §7.3.
- **Tried with the code as it is, 2026-12-30:** the single sign-on login of Gebo.ai through the Janssen of the environment, on an instance of the monolith started beside it (§7.3, points 12 and 13).
- **Tried by hand, 2026-12-30:** the client authentication in the form body at both servers (§7.3, point 14); a client known by a Client ID Metadata Document, with a signed client assertion, through the whole chain (§7.3, points 15 to 17). The environment was put back as `up.sh` builds it afterwards.
- **Built and tried, 2026-12-30** (phases 1, 2, 4 and 6 of §4, the monolith):
  - *unit tests:* the credential service (`GIdentityAssertionCredentialServiceImplTest`, 28), the MCP client in the mode (`gebo.architecture.mcp-clients`, 37, with the base case of 3.1 and the server with an authorization server of its own and no client chosen), the confirmed calls and the action requests of the agents layer (44);
  - *the monolith integration test* `McpClientSingleSignOnIntegrationTest`, two cases: a server with an authorization server of its own (the check by an administrator with a password and by the person, the save, the tool as the person, the token kept, a refused token replaced once, an unattended run, a call a person allowed, the ID token renewed by Keycloak, the end of the session), and the base case, where the client of the login asks the grant and redeems it at the one token address;
  - *live, on the environment of §7:* Gebo.ai with Janssen for the login, through `gebo/try-gebo-mcp.py`. Behind Keycloak: alice and bob reach the server as themselves, carol is answered *User not found* by Keycloak. On Janssen itself, with no second client: alice, bob and carol reach the server as themselves. The local administrator gets steps 1 to 4 and the note on steps 5 and 6, and on a call the answer that names the login configuration. With no client chosen for the server behind Keycloak, step 3 says to choose it;
  - *the form in a browser*, as alice signed in through Janssen: the mode, the two dropdowns (the second empty, showing *The client of the login configuration*), the check, the fields it fills, the save; and as the local administrator;
  - *both ways a provider hands its tokens* (3.4): at this Janssen the browser held the ID token while the client received opaque access tokens, and holds the access token since the client receives JWT ones (§7.3, point 19). The flow was tried in both.
- **What the code adds to the text above:**
  - a call a person allowed (decision 11) is marked on its thread by `PersonAllowedCall`, set by the confirming tool callback and by the performer of an action request and by nothing else; the credential service uses the open session of the owner only for a marked call whose identity presents no token at all. A person connected with a password is not given their other session;
  - a connection whose address was changed after the check asks no token until it is checked again: the stored resource must be the address of the connection (`McpIdentityAssertionDiscovery.isResourceOf`);
  - the check reads, with GET requests and no credential, the addresses the MCP server and its authorization server name (the metadata of 1.1). It is pressed by an administrator, and the addresses are the ones of the organization's own network, where the servers are; the answers are shown as the steps of the check;
- **Built and tried, 2026-12-30** (phase 5 of §4, the microservices; 3.7):
  - *unit tests:* heimdall's operation (`Oauth2ClusterControllerTest`, 10: the person's grant, the provider's refusal answered as it came, no single sign-on token, the owner for the platform itself, a person naming another one refused in four ways, the gateway's address refused, the required fields) and the services' source (`RestIdentityAssertionGrantSourceTest`, 5, and the wiring in `GeboSecurityMicroserviceClientAutoConfigurationTest`);
  - *live, on the environment of §7 with the microservices beside it* (`gebo/run-gebo-microservices.sh`: gateway, heimdall, brain, mcpclient from the images of the branch): the people signed in at heimdall, which handed the browser Janssen's access token, so that no other service held an ID token. Through `gebo/try-gebo-mcp.py`: on brain, the check and the save of the connection; on mcpclient, the browsing of the server's resources. On Janssen itself alice, bob and carol reach the server; behind Keycloak alice and bob do and carol is answered *User not found*; the local administrator gets steps 1 to 4 and the note, and on browsing the answer that names the login configuration. Heimdall's request counter showed every one of those grants asked through `issueIdentityAssertionGrant`;
  - *the operation called by hand:* from this machine at heimdall's port and from a container of the network that is no service of the cluster, 403; through the gateway, 404; without a token, 401. From the address of brain: alice's token for herself, the grant; bob's token and the local administrator's token naming alice as owner, 403, logged; the local administrator's token with no owner, *no token of a single sign-on login*; another login configuration, the answer that names the one of the session; no audience, 400. With a token of the platform's own identity: the grant of alice from her open session, logged with the session; a user with no session, *no open single sign-on session*; the same token from outside the cluster, 403. This Janssen issued a grant also for an audience that is no server of the environment: which audiences a person may have is its policy;
  - a new OAuth2 configuration reaches a service within the cache time of its security client (60 seconds): mcpclient answered *the OAuth2 configuration of the client is gone, or has no client* for a client saved less than a minute before, and browsed the server after that time;
  - the login was made at heimdall's own port: through the gateway the address the provider is told to send the browser back to is heimdall's own (`docs/Microservices-ui-gap.md`, 4.5, open before this work).
- **Built and tried, 2026-12-30** (the client dropdown shown after the check, 3.1; the resources read as the application, 3.6 and decision 4; step 7 of the check, 3.2):
  - *unit tests:* the credential service (`GIdentityAssertionCredentialServiceImplTest`, now 32: the token of the application asked with the client-credentials grant, kept and asked again when fresh, never found for a person, a refusal named as the application's); the MCP client (`gebo.architecture.mcp-clients`, now 43: the verdict of step 3 answered also when steps 5 and 6 fail, the connection of the application apart from every person's, a refused token of the application replaced once, the tools never called as the application, a connection with a key or with no credential read exactly as before);
  - *the monolith integration test* `McpClientSingleSignOnIntegrationTest`, now three cases: step 7 in the check, and the resources of a server read through the content handler's browsing with the token of the application while the tools are called as the person;
  - *live on the monolith, on the environment of §7* (`gebo/try-gebo-mcp.py`, both servers): step 7 answers *the authorization server gave it a token and the server listed 1 resource(s)* to the people signed in and to the administrator with a password; the tree of the data source editor is the same for alice, bob, carol (whom Keycloak does not know) and the local administrator; the MCP servers logged the application's subject on those requests and each person's subject on theirs. Behind Keycloak with no client chosen the check answers the verdict *an authorization server of its own* with its messages, to the administrator with a password and to alice, whose step 5 fails as a call would, and step 7 warns that the server refused the token of the login's client;
  - *a knowledge base, live on the monolith:* a data source on the connection to the server on Janssen, published with nobody of the single sign-on asking: the job finished with no error, and with the embedding model of the development installation on a Qdrant of the trial's own the text of the server's resource was in the vectors, with its MCP metadata;
  - *the form in a browser*, as the local administrator: on the connection to the server on Janssen the login configuration alone is shown; on the one behind Keycloak the client field with its value; on a connection never checked the field is absent, and appears with its help text when the check answers, with the seven steps;
  - *live in the microservices* (brain and mcpclient from the images of the branch): step 7 on brain for both servers; the tree read as the application on mcpclient, the same for the four of them. The client of the application is found by each service as request 2 finds it, with the same 60 seconds for a new configuration;
  - *by hand:* the client-credentials grant at both servers. Keycloak gives it to the client as `setup-keycloak.sh` registers it; Janssen answers `invalid_grant` until the client has the grant type `client_credentials`, which `setup-janssen.sh` now sets, and then issues a JWT with the client as audience, also when the request names the `resource`.
- **Built and tried, 2026-12-30** (remote A2A agents, 3.12 and decision 6):
  - *unit tests* of `gebo.architecture.agents.protocols`: `A2AClientIdentityAssertionTest`, 19 cases (the check from the card, with one provider, with a card that names no scheme, with protected resource metadata and with the metadata of another resource, with a protected card, with an authorization server of its own and no client, with a card that names a token address only; who checks without a single sign-on session; a refused token; the refresh of a saved agent; the login configuration required; a call with the token of who asks, a refused token replaced once, a streamed call, a person not signed in told what to do with no deeper cause under that message, a refusal of the provider told, the token sent to the checked address only, a file fetched with it), `A2ARemoteAgentOauth2ConfigurationUsageTest` 4, `A2AClientConnectorIntegrationTest` 16;
  - *the monolith integration test* `McpClientSingleSignOnIntegrationTest`, now four cases: an agent started in the test behind the Keycloak of the test, checked through `A2AClientConfigController` with no client, as an administrator with a password and as the person; saved; called as the person, with the token kept from the first call on and a revoked token replaced once; called from `RemoteA2ANetworkAgentService` with the identity of the person while the administrator is on the thread; and refused, with the agent not called, for the administrator's own identity;
  - *live on the monolith, on the environment of §7* (`gebo/try-gebo-a2a.py`, both agents): the six steps as alice and bob, and as carol for the agent on Janssen; the agents logged a different subject for each. Behind Keycloak, carol gets at step 5 *the authorization server of this agent did not accept the grant of the identity provider (User not found)*; the check with no client answers the verdict *an authorization server of its own*, to the administrator with a password and to alice, whose step 5 fails as a call would; with `A2A_RESOURCE_METADATA=1` step 2 reads the protected resource metadata. The saved agents answer **Refresh agent card** with the same six steps;
  - *a network of agents with a model, live on the monolith, once:* an agent on the loop controller service whose communication list names the remote agent, in a network exported as a tool of an MCP server of Gebo.ai, with a chat model copied from the development installation. Called by alice and by bob, the remote agent logged `SendMessage` with alice's subject and with bob's. Called by the local administrator, the agent was not called and the network's notification is the message for the person, *Log in with it and ask again*;
  - *the form in a browser*, as the local administrator: on the agent on Janssen the login configuration alone; on the one behind Keycloak the client field with its value; on an agent never checked the field is absent, and appears with its help text when **Refresh agent card** answers, with the steps as messages;
  - *live in the microservices* (brain from the image of the branch, heimdall, the gateway): the same checks for both agents, as the administrator with a password, as alice, bob and carol, with the same answers; the agents saved and their card refreshed as alice;
  - *the generated clients* in the six places (monolith and brain: Java, Angular, JavaScript), with the new value and fields of `A2ARemoteAgentConfig`.
- **Found while trying, and changed:** the network of agents tells the person the message of the deepest cause of an agent that failed. `A2APersonCredentialException` therefore keeps the failure of the flow beside it and not as its cause, so that what the person reads is what to do (before, it was *The request presents no token of a single sign-on login*). The environment's agent first served a card without `supportedInterfaces`, which the A2A SDK 1.3.0 refuses: the check answered at step 1 that the document is not an agent card, and the card now declares it.
- **Found while trying, left as it is:** when an agent a coordinating agent handed work to fails, the network notifies the person and goes on, and the coordinating agent is executed again without being told that the agent failed or why (`GAbstractAgentsNetworkService.executeNetworkLoops`, `LoopControllerNetworkAdapter` in `gebo.architecture.chat.agents.layer`): its own answer then says the agent did not answer. A remote A2A agent, which is not a reactive agent, takes part in a network beside an output agent with a model; alone as the single agent of an exported tool (`agentAsTools` of an MCP server of Gebo.ai) it is refused by the text network factory.
- **Not tried for the remote A2A agents:** the network of agents with a model in the microservices (the checks there make the two requests and the call as each person; the run with a model was made once, on the monolith); a chat in the browser with such a network; an agent whose card is itself protected and an agent that streams, outside the unit tests; the form in a browser in the microservices.
- **Not tried:** in the microservices, a call a person allowed made by an agent (its two halves are tried: the marked call in the monolith, heimdall's answer to the platform by hand), the form in a browser, a data source published into a knowledge base (the environment starts the services of the single sign-on, not the ingestion pipeline), and a heimdall that stops answering while a person is connected; a question answered from the knowledge base filled from an MCP server (the vectors were read in the store); a tool call made by an agent loop with a model (the integration test calls the tool the agents are given, as `McpClientTimeoutsIntegrationTest` does); the human in the loop panel from the browser to the call (the marked call is tried in the tests); the stream the SDK reopens in the background; what this Janssen answers after the 3600 seconds of an ID token (§7.3, point 13).

## 7. The local environment the flow is tried on

No tenant of a commercial provider is used: the environment is local, added beside the development stack (`dockers/docker-compose-deploy`, the monolith on port 12999), as a compose project of its own that the development stack does not depend on.

### 7.1 What can play each part, from the vendors' own pages

| Software | Issues the grant (identity provider) | Accepts the grant (authorization server) | Notes |
|---|---|---|---|
| Keycloak | no: *Not Yet Implemented (Issuer Side)* | yes since 26.7.0, experimental, started with `--features=identity-assertion-jwt`; follows the draft at revision 01 | the environment runs 26.8.4; the integration tests of fact 29 use 26.0 |
| Janssen | yes | yes: *can play two roles simultaneously* | follows the draft at revision 04, the one the MCP extension cites; documents the request of 1.2 with the ID token or the refresh token as subject, the metadata of 1.1 (steps 3 and 4), and its settings (`identity_assertion_authz_grant`, `idJagTrustedIdpIssuers`, `idJagLifetime`) |
| Casdoor | a release note line of 4.25.0, read through a summary | a release note line of 4.26.0 | its documentation describes the token exchange and the JWT bearer grant, not the grant of this flow |
| Gravitee AM, Athenz | listed as both by oauth.net | | their pages not read |

The MCP conformance suite has no scenario for this flow and no authorization server; the extension's repository holds the text only.

### 7.2 The environment

| Part | Software | What it proves |
|---|---|---|
| Identity provider of the organization: login of Gebo.ai, and request 1 | Janssen, with its database | a login configuration of Gebo.ai on a provider that issues the grant |
| Authorization server of the MCP server: request 2 | Keycloak 26.8.4 with `identity-assertion-jwt`, trusting Janssen as issuer | the redemption at a second vendor, with a client of its own for Gebo.ai |
| MCP server | a small server written on the MCP SDK the repository already uses (fact 30): it publishes the protected resource metadata of 1.1 and accepts only tokens of Keycloak issued for itself | the discovery, and that the relayed provider token is refused where the exchanged one is accepted |
| MCP server on the provider itself | a second instance of the same server (`mcp-server-idp`, port 3101) that names Janssen as its authorization server | the base case of 3.1: one provider for both sides, one client of Gebo.ai |
| Remote A2A agent | `ProtectedA2AAgent`, in the jar of the MCP server (`a2a-agent`, port 3200): a card served without a credential that declares the OpenID Connect scheme of Keycloak and the scope `a2a:call`, and an address of the calls that accepts only tokens of Keycloak issued for itself and answers with the person the token names | the check and the calls of 3.12 with an authorization server of the agent's own |
| Remote A2A agent on the provider itself | a second instance (`a2a-agent-idp`, port 3201) that names Janssen | the base case for an agent: one provider, one client of Gebo.ai |
| Gebo.ai | a monolith started beside the environment from the repository's build (`gebo/run-gebo.sh`, port 12997, a database of its own in the Mongo of the development stack), with a login configuration on Janssen | the login as it is today; then the form, the check, a tool call as a person, a call allowed in the panel |

The environment is in [`dockers/mcp-sso-env`](../dockers/mcp-sso-env/README.md): the compose project `gebo-sso-env`, the scripts that bring it up and configure it, the MCP server, and the two scripts of the trial by hand. Its addresses are `https://idp.localhost` (Janssen), `http://as.localhost:8080` realm `mcp` (Keycloak) and `http://mcp.localhost:3100/mcp` (the MCP server), all on the loopback interface: names ending in `.localhost` are this machine and nothing else, and inside the compose network they are the containers. Its people are alice and bob, known to both sides, and carol, known to Janssen only.

The images come from the vendors' registries: `ghcr.io/janssenproject/jans/monolith:2.0.0-1` with `postgres:15.1`, and `quay.io/keycloak/keycloak:26.8.4`. The Janssen image installs the server at its first start, downloading the nightly build of Janssen's main branch (here build `892c30d8` of 2026-12-30): the grant is in that build, and the feature `identity_assertion_authz_grant` is on after the installation. The installed state is saved as a local image, which the environment runs (the README says how).

### 7.3 What the trial by hand showed

Before any code of Gebo.ai, the environment was tried by hand on 2026-12-30 (`try-chain.sh`, `try-refusals.sh`). **The two vendors meet**, though they follow different revisions of the draft: a person's ID token of Janssen becomes an access token of Keycloak, and the MCP server serves the call and names the person.

1. **Request 1, Janssen.** The ID token, presented by the client it was issued to, gives a grant with the header `typ: oauth-id-jag+jwt` and the claims `iss`, `sub`, `aud`, `resource`, `scope`, `client_id`, `jti`, `exp` (300 seconds), `auth_time`, `acr`, `amr`. The answer has `issued_token_type` and `token_type: N_A` and no `expires_in`.
2. **The claim `client_id`** is the identifier the client has at Janssen. Keycloak compares it with the client that presents the grant and answers `invalid_grant` when they differ: in the environment the two authorization servers know Gebo.ai under the same identifier, each with a secret of its own.
3. **Request 2, Keycloak.** The grant gives an access token of 300 seconds for the person, with the audience of the MCP server and no refresh token. The scopes granted are the ones asked in request 2; the `scope` claim of the grant is not read.
4. **A grant is redeemed once:** presented again, it is answered `invalid_grant`, *Token reuse detected*.
5. **The person is found by a link** between the user of Keycloak and the subject of Janssen; a person without it is answered `invalid_grant`, *User not found*.
6. **A grant for another audience** is answered `invalid_grant`, *Invalid token audience*; **a scope the client does not have**, `invalid_scope`.
7. **Janssen answers** `invalid_request` for a subject token that is not an ID token, `invalid_grant` for an ID token issued to another client, `invalid_client` with status 401 for a wrong secret.
8. **With a refresh token as subject token** Janssen issues a grant whose `sub` is empty.
9. **The MCP server** answers 401, with the address of its protected resource metadata, to a call without a token and to one with the ID token of Janssen; it serves the call that carries the token of Keycloak.
10. **Metadata.** Janssen lists the grant in `identity_chaining_requested_token_types_supported` and the profile in `authorization_grant_profiles_supported`. Keycloak 26.8.4 lists the JWT bearer grant type in `grant_types_supported` and has no `authorization_grant_profiles_supported`.
11. **This Janssen asks every client for PKCE** at login, which Spring Security 7.2.1 sends by default (read in its bytecode: `ClientRegistration.ClientSettings` is built with `requireProofKey` true), and it puts the person's name and e-mail in the userinfo answer, not in the ID token.
12. **The login of Gebo.ai through this Janssen works with the code as it is** (`gebo/try-gebo-login.py`, on a login configuration of the provider `oauth2_generic` that matches people by e-mail). The browser is handed the person's **ID token**, because Janssen's access token is not a JWT (fact 17), and the stored session keeps the refresh token (fact 18). That ID token, taken by hand through request 1 and request 2, reaches the MCP server as the person; presented to the MCP server as it is, it is answered 401. This is the first case of 3.4: the presented token is the ID token.
13. **A renewal at Janssen** (the refresh token grant) gives a new access token and a new refresh token, and no ID token. `GOauth2TokenSessionService.renew` then lets the session end with its token, as it does today for any provider that renews without the token handed out: on this Janssen a session of Gebo.ai lasts as long as its ID token, 3600 seconds, and a grant can be asked for it in that time, also for the calls of 3.5 that run from the owner's open session.
14. **The client authentication.** Janssen answers 401 `invalid_client` to a request that carries the client id and the secret in the form body when the client is registered with `client_secret_basic`; Keycloak accepts the two ways. Each request authenticates with the method of its configuration.
15. **A client known by a Client ID Metadata Document, at Janssen.** The feature is on in the installation. With its defaults Janssen reads a document only over https, from an address that is not private, and reads the client's keys only from an address in `externalUriWhiteList`; it refuses a client secret for such a client (bytecode of `ClientIdMetadataService`: the three `client_secret_*` methods are refused), so the client signs an assertion (`private_key_jwt`). This nightly build then fails to keep the client on PostgreSQL: the key it builds, `cimd-` and 64 characters, is longer than the 64 of the columns `inum` and `doc_id`. With the three settings opened and the two columns widened for the trial: the login shows Janssen's consent page, the ID token names the document's address as audience, and request 1 gives a grant whose `client_id` is the document's address (bytecode of `IdJagService`: the claim is the requesting client's id).
16. **The same client at Keycloak 26.8.4** (`--features=cimd`, experimental; a client policy with the executor `client-id-metadata-document` and the condition `client-id-uri`). The token endpoint does not read a document: request 2 from an address it has not seen is answered `invalid_client`. Keycloak reads the document, and creates the client, when an authorization request arrives with that address. Request 2 is then answered, in turn: `invalid_grant`, *Identity Provider is not allowed for the client*; once the administrator names the issuer on the client, `invalid_scope`, *Missing consents for the client*; once the administrator turns the consent off and adds the scope and the audience, 200, and the MCP server serves the call. When Keycloak reads the document again (its cache lasts 300 seconds; at the next authorization request) the consent is on again and the scopes are those of the document: request 2 is answered `invalid_scope`.
17. **What points 15 and 16 say together:** with these two vendors the metadata document is a client of its own kind, with a published document, published keys and a signed assertion at the login and at both requests, and at Keycloak it does not replace the registration by the administrator.

18. **One provider for both sides** (2026-12-30, by hand and then through Gebo.ai). A second instance of the MCP server (`mcp-server-idp`, port 3101) names Janssen as its authorization server. With the JWT bearer grant given to the Gebo.ai client, Janssen issues the grant for itself as audience and redeems it at its own token address for the same client: the access token is the person's, issued by Janssen. Without that grant type on the client Janssen answers `invalid_grant`. Gebo.ai makes both requests with the client of the login configuration (3.1).
19. **With JWT access tokens on the client, Gebo.ai hands the browser Janssen's access token** (300 seconds) where it handed the ID token (point 12). The audience of every access token of this Janssen is the client: `mcp-server-idp` is told to accept that audience, and cannot tell the token of the login from the one obtained for it. A provider that writes the resource as audience keeps them apart, as Keycloak does (point 3).

What the design takes from it: the scopes go in both requests (3.1), the check goes on when the profile is not listed (3.2), a second `invalid_grant` is reported with the server's description (3.5), each request authenticates its client with the method of its configuration (3.3), decisions 2 and 3 have their facts, and the renewal of 3.4 gives a new ID token only at the providers whose renewal answer carries one.

Sources:

- <https://modelcontextprotocol.io/extensions/auth/enterprise-managed-authorization>
- <https://github.com/modelcontextprotocol/ext-auth/blob/main/specification/stable/enterprise-managed-authorization/2026-07-28/enterprise-managed-authorization.mdx>
- <https://modelcontextprotocol.io/specification/2025-11-25/basic/authorization>
- <https://www.ietf.org/archive/id/draft-ietf-oauth-identity-assertion-authz-grant-06.txt>
- <https://www.rfc-editor.org/rfc/rfc9728.txt>
- <https://www.keycloak.org/docs/latest/release_notes/index.html>
- <https://www.keycloak.org/securing-apps/token-exchange>
- <https://www.keycloak.org/securing-apps/jwt-authorization-grant>
- <https://www.keycloak.org/securing-apps/identity-assertion-jwt-authorization-grant>
- <https://docs.jans.io/stable/janssen-server/auth-server/endpoints/identity-assertion-authz-grant/>
- <https://casdoor.ai/docs/how-to-connect/oauth/>
- <https://oauth.net/cross-app-access/>
