# Remote MCP servers signed in to through the organization's single sign-on: design

> **Status:** design, nothing implemented. Written 2026-12-30 on `develop` (2.0.0-SNAPSHOT).
> **Question:** when Gebo.ai and a remote MCP server trust the same identity provider, how does the MCP client of Gebo.ai (`gebo.architecture.mcp-clients`) call the server as the person who asks, with a token the server accepts, and with no consent screen?
> **Related:** [`USER-DELEGATED-SEARCH-PLAN.md`](USER-DELEGATED-SEARCH-PLAN.md), whose §3.9 states the subject for remote MCP tools and whose §4.3 defines the common credential service this design uses; [`SINGLE-SIGN-ON-BEHAVIOUR.md`](SINGLE-SIGN-ON-BEHAVIOUR.md) for what a login leaves on the server.

---

## 0. Summary

- **The MCP project defines this case** in its extension *enterprise-managed authorization*: the client exchanges the person's ID token at the identity provider for a short-lived grant addressed to the MCP server's authorization server (an *ID-JAG*), then redeems that grant there for an access token of the MCP server. Two HTTP calls, no redirect of the person.
- **It is the route for the servers of vendors.** A server that follows the MCP authorization specification accepts only tokens issued for itself; the extension is how such a server takes part in a shared single sign-on. The relay of the provider's token as it is stays the route for servers of the same trust domain (another Gebo.ai, an internal server).
- **Gebo.ai already holds what the flow starts from:** the session of a single sign-on login with its refresh token, the login client and its secret, the person's token on the thread of a tool call, a connection per person in the pool, and a request hook in the MCP SDK that receives a context for each call.
- **What is added:** a new authentication of the MCP server connection; the discovery of the server's authorization server when the connection is checked; the two calls, in the common credential service of `USER-DELEGATED-SEARCH-PLAN.md` §4.3; the token asked at each call.
- **The identity provider decides.** It issues the grant only for the clients, people and servers its policy allows: the administrator of the provider governs which servers the people of the organization reach through Gebo.ai.

## 1. The protocol

What a client does, from the extension and from the MCP authorization specification of 2025-11-25. Names and values are the ones of the texts.

### 1.1 Discovery (MCP authorization specification)

| Step | Request | What is read |
|---|---|---|
| 1 | The MCP server answers `401` with `WWW-Authenticate: Bearer ... resource_metadata="<url>"`. Without the parameter the client tries `/.well-known/oauth-protected-resource` with the path of the endpoint inserted, then without it. | the address of the protected resource metadata; the `scope` of the challenge, when present |
| 2 | `GET` of the protected resource metadata (RFC 9728) | `authorization_servers`: at least one issuer |
| 3 | `GET` of the authorization server metadata: `/.well-known/oauth-authorization-server`, then `/.well-known/openid-configuration` | the token endpoint; `authorization_grant_profiles_supported` containing `urn:ietf:params:oauth:grant-profile:id-jag` says the server takes part in this flow |

The extension defines no capability in the `initialize` exchange and no other flag: the value of step 3 is the only signal.

### 1.2 Request 1: the grant, at the identity provider

`POST` to the token endpoint of the identity provider the person logged in with.

| Parameter | Value |
|---|---|
| `grant_type` | `urn:ietf:params:oauth:grant-type:token-exchange` |
| `requested_token_type` | `urn:ietf:params:oauth:token-type:id-jag` |
| `subject_token` | the ID token of the person |
| `subject_token_type` | `urn:ietf:params:oauth:token-type:id_token` |
| `audience` | the issuer identifier of the MCP server's authorization server (required) |
| `resource` | the resource identifier of the MCP server (optional in the extension) |
| `scope` | the scopes asked |
| client authentication | the one the provider asks of this client for the sign-on |

Answer: `issued_token_type` = `urn:ietf:params:oauth:token-type:id-jag`, `access_token` = the grant (a JWT of type `oauth-id-jag+jwt`), `token_type` = `N_A`, `expires_in` (300 in the example), `scope`. A refusal is an OAuth token error (RFC 6749 §5.2).

### 1.3 Request 2: the access token, at the MCP server's authorization server

`POST` to the token endpoint read in 1.1.

| Parameter | Value |
|---|---|
| `grant_type` | `urn:ietf:params:oauth:grant-type:jwt-bearer` |
| `assertion` | the grant of 1.2 |
| client authentication | the client as registered at that authorization server; a client not registered there may present its Client ID Metadata Document address as `client_id`, optionally with `private_key_jwt` |

Answer: `access_token`, `token_type` = `Bearer`, `expires_in`, `scope`. The examples carry no refresh token: when the access token ends, the two requests are made again. The access token is audience-restricted to the MCP server and is sent as `Authorization: Bearer`.

## 2. Facts from the code

| # | Fact | Where |
|---|---|---|
| 1 | The connection to an MCP server has an authentication mode. The values are `NONE`, `API_KEY`, `STATIC_BEARER_TOKEN`, `OAUTH2_CLIENT_CREDENTIALS`, `OAUTH2_AUTHORIZATION_CODE_PER_USER`, `USER_TOKEN_RELAY`, `TOKEN_EXCHANGE`. | `McpAuthMode`, `MCPClientConfig.authMode` |
| 2 | The three per-person modes send the caller's inbound provider token as it is, or a short-lived token minted here for a caller who logged in here. | `McpClientConnector.exchangeCurrentUserToken` |
| 3 | The form offers None and API Key; a stored connection in another mode keeps it when saved untouched. | `gebo-ai-mcp-client-admin.component` (commit `0b4d7b71e`) |
| 4 | The connection holds a reference to an OAuth2 configuration, `oauth2AuthenticatorCode`, used today by the client-credentials mode: token address, client secret, client authentication method. | `MCPClientConfig`, `Oauth2RuntimeConfiguration`, `Oauth2ProviderConfig` |
| 5 | The `Authorization` header is computed once, when the connection opens, and captured by the request customizer. | `McpClientConnector.buildAuthorizationCustomizer` |
| 6 | Connections are kept for 300 seconds (`connection-pool-ttl-seconds`) under the key *connection code + username* for the per-person modes; a failed operation reconnects once. | `McpClientPool` |
| 7 | The MCP SDK in use (`mcp-core` 2.2.1) calls the request customizer for every HTTP request and hands it a context; the client takes a supplier of that context, called for each operation. | `McpSyncHttpClientRequestCustomizer.customize(..., McpTransportContext)`, `McpClient.SyncSpec.transportContextProvider` |
| 8 | A refused connection check already reads the `WWW-Authenticate` header and shows it: *The MCP server refused the credentials*. | `McpClientConnector.describeAuthorizationRefusal`, `McpClientManagementServiceImpl.testAndDiscovery` |
| 9 | After a single sign-on login the request carries the provider's own token: the access token when the API accepts it for that person, the ID token otherwise. | `GOauth2TokenSessionService.open` |
| 10 | The session of the login is stored: login configuration, username, which of the two tokens was handed out, that token and the refresh token, encrypted. The ID token is stored when it is the one handed out. | `GOauth2TokenSession` |
| 11 | The session a presented token belongs to is found from the hash of the token. | `IGExternalTokenSessionDirectory.sessionIdOfToken` |
| 12 | The refresh grant is sent with the login's own client and answers access token, ID token and refresh token. Renewals of one session are serialized by a lock of the instance. | `GOauth2TokenRefresherImpl`, `GOauth2TokenSessionService.renew` |
| 13 | The chat, the agents and the deep search restore the request's `Authentication` on their worker threads: the provider's token is reachable where a remote tool is called. | `ReactiveIdentityUtil.create()`, `McpRemoteToolCallback.call` |
| 14 | A run with nobody connected (a timed run, an approved action) rebuilds the identity from the username: it carries no provider token. | `IdentityUtil.create(userName, roles)` |
| 15 | In the microservices the MCP client runs in `brain.gebo.ai`; the sessions, the refresh tokens and the login client's secret are in the security service, which the other services already ask which session a token belongs to. | `brain.gebo.ai/pom.xml`, `RestExternalTokenSessionDirectory` (`gebo.microservices.security.client`) |
| 16 | A client-credentials token is asked with `grant_type=client_credentials` by one service of the security module. | `GOauth2AccessTokenServiceImpl` |

## 3. Design

### 3.1 The connection form

**Authentication Mode** gains a third choice beside None and API Key: **Single sign-on of the person**. With it the form shows:

| Field | Control | Content |
|---|---|---|
| **Login configuration** | dropdown of the single sign-on configurations | the provider whose ID token starts the flow; the people who logged in with it reach the server |
| **Client at the server's authorization server** | dropdown of the OAuth2 configurations of type integration, with *create new* | client id, secret and authentication method registered at the MCP server's authorization server; it is the existing `oauth2AuthenticatorCode` |
| **Scopes** | text, optional | left empty, the scopes of the server's challenge are asked, then its `scopes_supported` |
| **Authorization server** | read only | the issuer found by the check (3.2), stored with the connection |
| **Resource** | read only | the resource identifier of the server found by the check, stored with the connection |

The stored mode is a new value of `McpAuthMode` (decision 1).

### 3.2 The check of the connection

**Check MCP Server connectivity** with the new mode does the discovery of 1.1 and then the whole flow as the administrator who presses it:

1. calls the server without a credential and reads the challenge;
2. reads the protected resource metadata and verifies that its `resource` is the address of the connection;
3. reads the authorization server metadata and looks for the `id-jag` grant profile;
4. makes the two requests of 1.2 and 1.3 for the administrator's own session;
5. initializes the MCP session with the access token and reads tools, resources and prompts as today.

The messages of the form say where the flow stopped: the server declares no authorization server, the authorization server does not list the grant profile, the provider refused the grant with its error, the authorization server refused the redemption with its error. The issuer and the resource found are stored with the connection: at run time the flow uses the stored ones, and a challenge naming another authorization server is reported and not followed.

### 3.3 A call of a remote tool

On the thread of the tool call, with the identity of the person restored (fact 13):

1. the presented token is a provider token of the login configuration chosen on the connection; its session is found from its hash (fact 11);
2. a valid access token for *this session and this connection* is looked for in the memory of the instance;
3. otherwise the ID token of the session is taken (3.4), request 1 is sent to the provider with the login's client, request 2 is sent to the stored authorization server with the client of the connection;
4. the access token is kept until shortly before its `expires_in`;
5. the request customizer puts it in `Authorization: Bearer`.

The token is resolved for each operation: the supplier of the transport context (fact 7) runs on the calling thread, resolves the token and puts it in the context, and the customizer reads it from there. The header is no longer captured when the connection opens, and the pool goes on keeping one connection per connection code and person. The grant of request 1 is used once and not kept.

Steps 1 to 4 are an implementation of the service of `USER-DELEGATED-SEARCH-PLAN.md` §4.3 that *turns the current identity into a credential for a target*: the target here is the pair authorization server and resource. It lives in the security part of `gebo.architecture.platform`; `McpClientConnector` asks it and does not talk to the provider itself.

### 3.4 The ID token of the session

Request 1 needs the ID token. The session keeps it when it is the token handed to the browser (fact 10); when the browser holds the access token, the ID token of the login is not stored today. The design keeps the ID token of the login in the session, encrypted like the refresh token, and replaces it at every renewal, whose answer carries a new one (fact 12). An ID token past its end is renewed through the session's renewal, under its lock, before the exchange (decision 3).

### 3.5 When no credential can be obtained

| Case | What the tool answers |
|---|---|
| the person logged in with a password or calls with an API key (no provider token) | the server is reached with the single sign-on of the organization: log in with it |
| the person logged in with another login configuration | the same, naming the configuration |
| a timed run or an approved action with nobody connected (fact 14) | the tool needs the person connected |
| the provider refuses the grant (policy) | the provider's error, as it gives it |
| the authorization server refuses the redemption | its error, as it gives it |

The answer goes to the agent as the result of the tool, so the agent tells the person what to do, and to the log as a security event. Whether a connection may also name an API key to use in these cases is decision 4.

### 3.6 In the microservices

Request 1 needs the session, the ID token and the login client's secret, which are in the security service (fact 15). `brain.gebo.ai` asks the security service for the grant, giving the presented token, the audience, the resource and the scopes; the security service answers the grant or the provider's error. Request 2 is sent by `brain.gebo.ai`, which reads the client of the connection through the secrets client as the client-credentials mode does today. This adds one operation to the security service called by `brain.gebo.ai` (decision 5); `USER-DELEGATED-SEARCH-PLAN.md` §4.3 proposes the same operation for the exchanges of the search handlers.

### 3.7 Several instances

The access tokens are kept in the memory of each instance: another instance makes the two requests for itself, and every token it obtains is valid.

The renewal of a session, which 3.4 goes through for an ID token past its end, reads the session from the store under a lock of the instance and answers a session renewed elsewhere with its current token (`GOauth2TokenSessionService.renew`). The design uses the renewal as it is. What a provider that rotates refresh tokens answers when two instances renew one session at the same moment is not verified here (§6).

### 3.8 The configuration assistant

- `MCPClientConfig.authMode` is drafted by the configuration architect (`@GAgentDraftable`): its description gains the new value and when it applies.
- The public registry of the MCP servers does not say how a server signs people in. The check of 3.2 does: its messages are what the assistant reads back to the administrator.
- The guide `mcp-server-connection.md` gains the new authentication: what to ask the administrator of the identity provider (a policy allowing the Gebo.ai client to obtain grants for the server) and of the MCP server (a client for Gebo.ai at its authorization server).

### 3.9 What changes around

- **API:** a value of `McpAuthMode` and the stored issuer and resource on `MCPClientConfig`: the generated clients are regenerated in the six places, with `MICROSERVICES-CONTROLLERS.md`.
- **Form:** the third authentication and its fields, with their `en.json` and `it.json` keys.
- **Logs:** at DEBUG, each of the two requests with the connection, the person, the audience and the outcome, never a token.
- **Remote A2A agents:** `A2AClientConnector` has the same per-person modes and the same form. The credential service serves it unchanged; whether the A2A form gains the authentication in the same work is decision 6.
- **The other per-person modes** go on as they are. The token resolved for each operation (3.3) can serve them too, which answers the two defects `USER-DELEGATED-SEARCH-PLAN.md` §3.9 lists for the pool.

### 3.10 What the person sees

- **Each call is the person's own.** The token is issued in the name of the person who asks, the connection is theirs, and the server answers with what that person may see and do there.
- **The sign-in asks nothing.** The agreement is given once by two administrators: the one of the identity provider, whose policy names the Gebo.ai client, the people and the server; and the one of the MCP server, whose authorization server trusts that provider. A person who logged in to Gebo.ai with the single sign-on calls the tool and gets its answer.
- **The action is confirmed where the agent says so.** An agent lists the tools a person must allow before they run (`toolsNeedingConfirmation`, remote MCP tools included): the call and its arguments are shown, the person answers Allow or Deny, in the conversation or in the human in the loop panel (`ConfirmingToolCallback`). This is independent of how the server is signed in to and applies to this mode as to the others.
- **The cases of 3.5** are told to the person by the agent, with what to do.

## 4. Phases

| # | Phase | Content | How it is tried |
|---|---|---|---|
| 0 | Decisions | §5 | |
| 1 | Credential service | the ID token in the session; request 1 and request 2; the memory of access tokens; the cases of 3.5 | unit tests; a monolith integration test with an identity provider and an authorization server answered by a local HTTP server |
| 2 | MCP client | the new mode, the discovery and the check, the token for each operation, the stored issuer and resource | the same integration test with a local MCP server that accepts only its own audience |
| 3 | Form and guide | the fields of 3.1, the messages of 3.2, the guide, the assistant's description | UI specs; the form in a browser |
| 4 | Microservices | the operation of the security service, the call from `brain.gebo.ai`, the generated clients | the architectural test stack |
| 5 | A real provider | the flow against a provider and a server that implement it | needs a tenant (decision 7) |

## 5. Decisions needed

1. **The stored mode.** *Decided 2026-12-30:* a new value of `McpAuthMode` for this flow; the stored `TOKEN_EXCHANGE` connections keep what they do today.
2. **The client at the MCP server's authorization server.** A registered client chosen in the form, as in 3.1; and, in a later phase, a Client ID Metadata Document published by Gebo.ai at its public address for the servers that accept it. Proposed: the registered client first.
3. **The ID token.** Kept in the session, as in 3.4; or asked of the provider with the refresh token each time an exchange is needed. Proposed: kept.
4. **A second credential.** Whether a connection in this mode may also name an API key used in the cases of 3.5, or the tool answers as in 3.5. Proposed: the tool answers.
5. **The operation of the security service** called by `brain.gebo.ai` (3.6).
6. **Remote A2A agents** in the same work, or after.
7. **A provider to try on.** Which identity provider and which MCP server the organization can offer for phase 5.
8. **The access tokens.** In the memory of the instance, as in 3.3; or stored encrypted and shared by the instances. Proposed: in memory.
9. **A confirmation of the person.** The flow asks the person nothing (3.10). Whether Gebo.ai itself asks each person once, at the first use of a server, before it obtains a token in their name. Proposed: no question of its own; the confirmation of the calls set on the agent stays the place where a person allows an action.

## 6. What is verified and what is not

- **From the code, read for this design:** every fact of §2. The confirmation of the calls (3.10) is read from `ConfirmingToolCallback`. Fact 7 is read from the bytecode of `mcp-core` 2.2.1.
- **From the MCP texts, read for this design:** §1, from the extension (stable, 2026-07-28) and the authorization specification of 2025-11-25.
- **From the IETF draft** `draft-ietf-oauth-identity-assertion-authz-grant` (revision 06, which the extension cites at revision 04): the type and the claims of the grant. Read in part: the sections on the refusals, on the refresh token of the provider's answer and its security considerations are to be read before building.
- **To verify before building:** the answer of a provider that rotates refresh tokens to two renewals of one session sent together by two instances (3.7), to be entered in [`HA-GAPS.md`](HA-GAPS.md) when it is a gap; that RFC 9728 asks the client to compare the `resource` of the metadata with the address it called (3.2, step 2); which identity providers issue the grant today and under which product name; which MCP servers list the grant profile.
- **Not tried at all:** the flow against any provider or server.

Sources:

- <https://modelcontextprotocol.io/extensions/auth/enterprise-managed-authorization>
- <https://github.com/modelcontextprotocol/ext-auth/blob/main/specification/stable/enterprise-managed-authorization/2026-07-28/enterprise-managed-authorization.mdx>
- <https://modelcontextprotocol.io/specification/2025-11-25/basic/authorization>
- <https://datatracker.ietf.org/doc/draft-ietf-oauth-identity-assertion-authz-grant/>
