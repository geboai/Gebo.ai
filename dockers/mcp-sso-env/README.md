# The local environment of the MCP single sign-on flow

The environment of [`docs/MCP-ENTERPRISE-MANAGED-AUTHORIZATION-DESIGN.md`](../../docs/MCP-ENTERPRISE-MANAGED-AUTHORIZATION-DESIGN.md) §7: an identity provider that issues the identity assertion grant (ID-JAG), a second vendor's authorization server that redeems it, and an MCP server that accepts only the tokens of that authorization server issued for itself. It is a compose project of its own, `gebo-sso-env`, beside the development stack.

| Part | Software | Address on this machine |
|---|---|---|
| Identity provider: login, and request 1 | Janssen (image `ghcr.io/janssenproject/jans/monolith:2.0.0-1`, which installs the nightly build of Janssen's main branch at its first start; here build `892c30d8` of 2026-12-30) with PostgreSQL 15.1 | `https://idp.localhost` (port 443, self-signed certificate) |
| Authorization server of the MCP server: request 2 | Keycloak 26.8.4, started with `--features=identity-assertion-jwt` | `http://as.localhost:8080`, realm `mcp` |
| MCP server | `mcp-server/`, a server on the MCP Java SDK 2.2.1 the repository uses | `http://mcp.localhost:3100/mcp` |
| MCP server that relies on the identity provider itself (`mcp-server-idp`) | the same server, told that its authorization server is Janssen | `http://mcp-idp.localhost:3101/mcp` |
| Remote A2A agent (`a2a-agent`) | `ProtectedA2AAgent` of the same jar: an agent card served without a credential, which declares the OpenID Connect scheme of Keycloak and the scope `a2a:call`, and a JSON-RPC address that accepts only the tokens of Keycloak issued for itself | card `http://a2a.localhost:3200/.well-known/agent-card.json`, calls `http://a2a.localhost:3200/a2a` |
| Remote A2A agent that relies on the identity provider itself (`a2a-agent-idp`) | the same agent, told that its authorization server is Janssen | card `http://a2a-idp.localhost:3201/.well-known/agent-card.json`, calls `http://a2a-idp.localhost:3201/a2a` |

The second MCP server is the base case of an organization: one provider for both sides. It names Janssen as its authorization server, and the one client Gebo.ai has at Janssen, the client of the login, asks the grant and redeems it there. This Janssen names the client as the audience of its access tokens, so that server is told to accept that audience (`TOKEN_AUDIENCE`), and it asks the scope `openid`.

The names end in `.localhost`, which is this machine and nothing else. Inside the compose network the same names are the containers, so every party sees the others at the addresses the tokens name. The two A2A agents are the same two cases for a remote A2A agent reached in the mode "Single sign-on of the person". The agent answers a message with the person its token names (subject, username, email, audience, issuer, client) and prints one line for each request it accepts or refuses. Started with `A2A_RESOURCE_METADATA=1` (`A2A_RESOURCE_METADATA=1 docker compose -p gebo-sso-env up -d a2a-agent`), the agent behind Keycloak also names its protected resource metadata when it refuses a request, and the connection check reads the authorization server from there.

All ports are published on the loopback interface only, and the scripts accept from Janssen only the certificate `up.sh` copied into `trust/`.

## People and clients

| Who | At Janssen | At Keycloak, realm `mcp` |
|---|---|---|
| alice, bob | people, with a password | people linked to their Janssen subject (the identity provider `id-jag`) |
| carol | a person | not there: she shows what the authorization server answers for a person it does not know |
| Gebo.ai | the client of the login, allowed the token exchange and, for the server that relies on Janssen itself, the JWT bearer grant, with JWT access tokens; public subject | the client that redeems the grant, **with the same client identifier**, a secret of its own, the optional scopes `mcp:tools` and `a2a:call`, and tokens whose audience is the MCP server and, with the scope `a2a:call`, the A2A agent |

Every secret is generated on the machine into `.env` (not versioned) and never printed.

## Bringing it up

```bash
./up.sh                 # starts everything in order and configures it; can be run again
./try-chain.sh alice    # the whole chain by hand: login, request 1, request 2, the MCP tool whoami
./try-refusals.sh       # what each party answers in ten cases that are not in order
```

`up.sh` starts Janssen, copies its certificate into `trust/` (Keycloak reads that folder when it starts), builds the jar of the MCP server and of the A2A agent when it is missing, starts Keycloak, the MCP servers and the A2A agents, and runs `setup-janssen.sh` and `setup-keycloak.sh`, which create what is missing and leave the rest as it is.

### Janssen, the first time

The Janssen image installs the server when its container first starts: ten to twelve minutes, during which its installer downloads the server's builds from Janssen's GitHub, Python packages, packages of the operating system and the metadata of the FIDO Alliance. The vendor's start script then stops the container. The installed state is saved once as a local image, which the service `jans-idp` runs, starting the services with Jetty's own script:

```bash
./up.sh env                                       # generates the secrets of .env
docker compose --profile install up -d jans-pgsql jans
docker wait gebo-sso-env-jans-1                   # ten to twelve minutes
docker logs gebo-sso-env-jans-1 2>&1 | grep -c "Process test-data: Restarting Services"   # 1: the installer reached its last step
docker commit gebo-sso-env-jans-1 gebo-sso-env/jans-installed:1
./up.sh
```

The line `Setup script completed` is printed also by an installation that stopped halfway: the count above is what tells a complete one. An installation that stopped (on 2026-12-30 one did, when the FIDO Alliance's site did not answer) is taken away with `docker compose --profile install down -v` and started again.

The environment was built this way, from nothing, on 2026-12-30. The installer takes the nightly build of the day, so another day installs another build.

## Gebo.ai beside the environment

```bash
gebo/run-gebo.sh            # the bootable jar of this repository on port 12997, trusting the environment's Janssen
gebo/try-gebo-login.py      # in another terminal, when the application answers
gebo/try-gebo-mcp.py        # the connection to the MCP server behind Keycloak, in the mode "Single sign-on of the person"
gebo/try-gebo-mcp.py same-provider   # the connection to the MCP server that relies on Janssen itself: no second client
gebo/try-gebo-a2a.py        # the remote A2A agent behind Keycloak, in the mode "Single sign-on of the person"
gebo/try-gebo-a2a.py same-provider   # the remote A2A agent that relies on Janssen itself: no second client
```

`run-gebo.sh` starts the monolith with Java 25, with a database of its own (`gebo-ai-ssoenv-tmp`) in the Mongo of the development stack and its folders under `gebo/run/`. The instance has no embedding model, so a published data source is read and stops before the vectors; with an embedding model configured, start it with `QDRANT_PORT=<gRPC port>` on a Qdrant of its own, since the collection is named after the model and the default is the Qdrant of the development stack. `try-gebo-login.py` creates what is missing (an administrator, whose generated credentials stay in `gebo/run/admin.json`; a login configuration of the provider *Generic custom OAUTH2 provider* on Janssen, matching people by e-mail; the user `alice@example.com`), sets the redirect address of that configuration on the Janssen client, signs alice in through the single sign-on as the browser application does, calls the API with the token the login hands out, and takes that token through request 1, request 2 and the MCP tool.

`try-gebo-mcp.py` adds the OAuth2 configuration of the client at Keycloak, makes alice, bob and carol administrators of this throwaway instance, signs each of them in through the single sign-on as the browser application does, presses **Check MCP Server connectivity** as each of them and as the local administrator, saves the connection, browses the resources of the server as each (the tree is read as the application Gebo.ai itself, so it is the same for all of them) and, on the monolith, publishes a data source of a new knowledge base on that connection and prints the state of its job. Behind Keycloak it also presses the check before a client is chosen, which answers that the server has an authorization server of its own. With `same-provider` the connection is the one to `mcp-server-idp` and names the login configuration only: the client of the login asks the token of the server too. Each run of the first form adds one more connection to the throwaway database.

`try-gebo-a2a.py` does the same for a remote A2A agent: it presses the connectivity check of the agent as the local administrator and as each person, saves the agent as alice's check answered it, and presses **Refresh agent card** on the saved agent. On an instance that has a chat model it then makes an agent on the service that coordinates other agents, a network of agents in which that agent hands the question to the remote agent, and an MCP server of Gebo.ai that exports the network as a tool; alice, bob and the local administrator call the tool, the network runs in the name of each, and the lines the agent prints (`docker logs gebo-sso-env-a2a-agent-1`) name the person of every message it accepted.

### The microservices

```bash
gebo/run-gebo-microservices.sh                             # gateway (port 13000), heimdall (13018), brain and mcpclient with what they need
GEBO_MICROSERVICES=1 gebo/try-gebo-login.py                # when heimdall and brain answer
GEBO_MICROSERVICES=1 gebo/try-gebo-mcp.py same-provider    # or without the argument, for the server behind Keycloak
GEBO_MICROSERVICES=1 gebo/try-gebo-a2a.py same-provider    # or without the argument, for the agent behind Keycloak
gebo/run-gebo-microservices.sh down                        # stops it and removes its containers and volumes
```

`run-gebo-microservices.sh` starts, as the compose project `gebo-sso-env-ms`, the services of `dockers/gebo.microservices/docker-compose.yml` the flow goes through, from the images built in `gebo.apps.parent/gebo.microservices.apps.parent` (`mvn -P docker package -DskipTests`). It layers `gebo/microservices/docker-compose.override.yml` over that file, so that heimdall, brain and mcpclient trust the environment's Janssen, and joins the environment's four servers to the network of the stack under their names: each service sees them at the addresses the tokens name. The two scripts then call brain through the gateway, where the MCP connections are, and heimdall at its own port (13018), where the logins, the users and the OAuth2 configurations are: the address the identity provider sends the browser back to is built from the request heimdall receives ([`docs/Microservices-ui-gap.md`](../../docs/Microservices-ui-gap.md), 4.5). The person's single sign-on session is on heimdall: brain asks it for the grant of the person (request 1) and asks the server's access token itself (request 2).

## The scripts

| Script | What it does |
|---|---|
| `jans-api.sh <scope> <METHOD> <path>` | calls Janssen's configuration API with the environment's test client |
| `janssen-login.py` | signs a person in through Janssen's login page (authorization code with PKCE) and prints the token answer; the redirect address is never called |
| `jwt.py` | prints the header and the claims of a token read from standard input |
| `setup-janssen.sh` | the people and the Gebo.ai client at Janssen; `REDIRECT_URIS` sets the redirect addresses of a new client; the grants of the client and its JWT access tokens are set at every run |
| `setup-keycloak.sh` | the realm, Janssen as the issuer of the grants, the client, the scopes of the MCP server and of the A2A agent, the people and their links |

## What the trial by hand showed (2026-12-30)

The chain works across the two vendors: Janssen follows the draft at revision 04 and Keycloak at revision 01.

1. **Request 1, Janssen.** The ID token of the person, presented by the client it was issued to, gives a grant with the header `typ: oauth-id-jag+jwt` and the claims `iss`, `sub` (the person's subject), `aud` (the issuer asked), `resource`, `scope`, `client_id`, `jti`, `exp` (300 seconds), `auth_time`, `acr`, `amr`. The answer carries `issued_token_type` and `token_type: N_A` and no `expires_in`.
2. **The claim `client_id`** is the identifier of the client at Janssen. Keycloak compares it with the client that presents the grant: the two authorization servers know Gebo.ai under the same identifier.
3. **Request 2, Keycloak.** The grant gives an access token of 300 seconds for the linked person, with the audience of the MCP server and no refresh token. The scopes are the ones asked in request 2: the `scope` claim of the grant is not read.
4. **A grant is redeemed once:** the second presentation is answered `invalid_grant`, *Token reuse detected*.
5. **The person is found by the link** between the Keycloak user and the Janssen subject; without it the answer is `invalid_grant`, *User not found*.
6. **A grant for another audience** is answered `invalid_grant`, *Invalid token audience*; **a scope the client does not have**, `invalid_scope`.
7. **Janssen answers** `invalid_request` for a subject token that is not an ID token, `invalid_grant` for an ID token issued to another client, `invalid_client` (401) for a wrong secret.
8. **With the refresh token as subject token** Janssen issues a grant whose `sub` is empty: the ID token is the subject token to use.
9. **The MCP server** answers 401 with the address of its protected resource metadata to a call without a token and to one with the Janssen ID token, and serves the call with the Keycloak token: its tool `whoami` names the person.
10. **Metadata.** Janssen lists `urn:ietf:params:oauth:token-type:id-jag` in `identity_chaining_requested_token_types_supported` and the profile in `authorization_grant_profiles_supported`. Keycloak 26.8.4 lists the grant type `urn:ietf:params:oauth:grant-type:jwt-bearer` in `grant_types_supported` and has no `authorization_grant_profiles_supported`.
11. **This Janssen asks every client for PKCE** at login, and puts the person's name and e-mail in the userinfo answer, not in the ID token.
12. **The login of Gebo.ai through this Janssen works as it is** (`gebo/try-gebo-login.py`): the login sends PKCE, alice is matched by her e-mail, and the browser is handed her **ID token**, since Janssen's access token is not a JWT; the session keeps the refresh token. That ID token, taken through request 1 and request 2, reaches the MCP server as alice; presented to the MCP server as it is, it is answered 401.
13. **A renewal at Janssen** (refresh token grant) gives a new access token and a new refresh token, and no ID token: a session of Gebo.ai on this Janssen lasts as long as its ID token, 3600 seconds, and so does the time in which a grant can be asked for it.
14. **The client authentication:** Janssen answers 401 to the client id and secret in the form body for a client registered with `client_secret_basic`; Keycloak accepts the two ways.
15. **A client known by a Client ID Metadata Document** was taken through the chain once, with a signed client assertion (the environment was then put back). Janssen needed three settings opened (`cimdSchemeAllowlist`, `cimdBlockPrivateIp`, `externalUriWhiteList`) and, on this nightly build, the columns `inum` and `doc_id` of its table `jansClnt` widened; its grant names the document's address as `client_id`. Keycloak (`--features=cimd`, a client policy with the executor `client-id-metadata-document`) creates the client only at an authorization request, and request 2 passes only after its administrator names the issuer, turns the consent off and adds scope and audience; the consent and the scopes go back at the next reading of the document.
16. **Janssen's cache of its clients:** after a change of a client through the configuration API, this installation goes on serving the copy in its table `jansCache`, also past its expiry. Deleting the expired rows (`delete from "jansCache" where exp < now() at time zone 'utc'`, in the container `jans-pgsql`) makes the change seen.
17. **One provider for both sides** (2026-12-30): with the JWT bearer grant given to the Gebo.ai client, Janssen redeems at its own token address the grant it issued for itself as audience, for the same client: the access token is the person's (`sub`), issued by Janssen, with the client as audience. Without that grant type on the client Janssen answers `invalid_grant`. Gebo.ai makes both requests with the client of the login configuration when the connection names no other client.
18. **With JWT access tokens on the client, Gebo.ai hands the browser Janssen's access token** (300 seconds) where it handed the ID token before (point 12): the single sign-on of the person works in both conditions, since the grant is asked with the ID token kept in the session. On `mcp-server-idp` the audience of every access token of this Janssen is the client, so that server cannot tell the token of the login from the one obtained for it; a provider that writes the resource as audience keeps them apart, as Keycloak does for the first server.
19. **The application itself** (2026-12-30): with the client-credentials grant Keycloak gives the Gebo.ai client a token the MCP server behind it accepts (subject: the client's service account). Janssen answers `invalid_grant` until the client has the grant type `client_credentials`, then issues a JWT with the client as audience, also when the request names the `resource`; `setup-janssen.sh` sets the grant type. Gebo.ai reads the resources of a server for a knowledge base with this token, and the tools stay the person's.
