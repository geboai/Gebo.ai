# Single sign-on: how a login behaves

> **Status:** the behaviour of release 1.0.8.0, read from the code on `develop`.
> **Audience:** administrators who configure a provider or upgrade an installation, and developers of applications that call the API.
> **Related:** the configuration fields are in [`APPLICATION-YML-ADMIN-MANUAL.md`](APPLICATION-YML-ADMIN-MANUAL.md) §6 and §6.1; the microservices deployment is in [`Microservices-ui-gap.md`](Microservices-ui-gap.md) §4.5; how a person at the provider is matched to a user is in [`OAUTH2-USER-MATCHING-PLAN.md`](OAUTH2-USER-MATCHING-PLAN.md).

---

## 0. Summary

- After a single sign-on login the browser holds **the identity provider's own token** and sends it on every request. This installation mints no token for such a login.
- The API verifies that token on every request, as it verifies the token of any other application that presents one of the same provider (resource server, on by default).
- A token is accepted only when it was issued to an application the login configuration accepts: its own client, unless **Accepted audiences** lists others.
- The session lasts as long as the provider renews it. A person disabled at the provider gets no new token.
- A logout or a revocation refuses every token of the session from the next request.
- A login whose token the API would refuse **is refused**, with the reason on the login page. There is no fallback to a token minted here.
- A password login and an API key are unchanged: they still use tokens minted by this installation.

## 1. What changes at the upgrade to 1.0.8.0

| Before | From 1.0.8.0 | What to do |
|---|---|---|
| A login configuration with an empty **Accepted audiences** list accepted every token its provider signed. | An empty list accepts the tokens of the configuration's own client only. | List the client id of every other application that calls the API with tokens of its own (an office plugin, a proxy in front of one). See §4.2. |
| A single sign-on login ended with a token minted by this installation. | It ends with the provider's token. | Nothing, when the provider's token passes the checks of §4. Otherwise the login is refused and says why. |
| The session lasted as long as the tokens minted here were renewed. | The session lasts as long as the provider renews its token. | Check the lifetimes set at the provider: they are now the lifetimes of the session. |
| Microsoft Entra was asked for the scopes of the configuration. | It is also asked for `offline_access`, which is what gives the session a refresh token. | People may be asked once to consent to it. |
| A logout ended the session here. | It also gives up the refresh token, and revokes it at the provider where the configuration names a revocation endpoint. | For AWS Cognito, enable token revocation on the app client. |

A non-empty **Accepted audiences** list **replaces** the configuration's own client id. A list that names only a plugin's client refuses the tokens of this installation's own logins, and those logins are then refused. Write both.

## 2. The login, step by step

The login is handled by the server. The browser never talks to the provider's token endpoint and never sees the client secret.

1. **Start.** The login page lists the login configurations. The button of one sends the browser to `<server>/public/oauth2LoginAttempt?registrationId=<id>&nextUri=<landing page>`.
2. **Attempt.** The server records the attempt (the configuration, the address the request came from, the landing page) for ten minutes, sets the cookie `BackendOauth2Cookie` with the encrypted id of the attempt, and redirects to `<context path>/oauth2/authorization/<id>`.
3. **Provider.** The authorization code flow of Spring Security runs with the provider. The provider sends the browser back to `<server>/login/oauth2/code/<id>`.
4. **User.** The person is matched to a user by the rule of the configuration (`userMatching`). Whether an unknown person becomes a user is decided by `ai.gebo.security.loginPolicy`.
5. **Token.** The server chooses which of the provider's tokens the browser will present (§3), opens the session and keeps the refresh token with it, encrypted. The copy Spring Security filed for the login, one per user and configuration, is removed.
6. **Delivery.** The browser is sent to the landing page, which sends it to `<server>/public/oauth2LoginSPAAttemptSuccess`. That page writes the session into the browser's `sessionStorage` (`RESPONSE_STATUS`) and goes to the landing page again, where the web interface reads it. The attempt is deleted when it is read.

Three rules of the server apply on the way:

- The attempt is honoured only from **the address that started it**. A request for the session that arrives from another address is refused.
- The landing page must be **on the server itself**: a path, or an absolute address whose host name is the one the request arrived on (the port is not compared). Any other address is replaced by `/ui/chat`. See §8.2.
- An attempt read after its ten minutes answers "Wrong login status".

## 3. Which token the browser holds

The choice is made at each login. Nothing is configured.

1. The provider's **access token**, when the API accepts it for the user who logged in.
2. Otherwise the provider's **ID token**, under the same test.
3. Otherwise the login is **refused**.

The test is the API's own authentication (§4), so a token is handed out only if the next request made with it will be accepted.

| Provider | Token the browser holds | Why |
|---|---|---|
| Keycloak, a generic OIDC provider | access token | a JWT the API can verify |
| AWS Cognito | access token | a JWT that names the app client in `client_id` |
| Microsoft Entra, with an API scope of the application among the scopes | access token | issued for the application |
| Microsoft Entra, without one | ID token | the access token is meant for Microsoft Graph |
| Google | ID token | the access token is opaque |

A login is refused when the API accepts neither token for that user. The usual causes:

- a wrong issuer or key set address in the configuration;
- an **Accepted audiences** list that leaves out the configuration's own client id;
- a token that does not carry the attribute the users are matched by.

The web interface returns to the login page with the reason (`/ui/login?ssoRefused=true`). The refusal is recorded in the security audit log as a failed login.

## 4. What the API checks on every request

### 4.1 The headers

| Header | A single sign-on session | A password login or an API key |
|---|---|---|
| `Authorization` | `Bearer <the provider's token>` | `Bearer <a token minted here>` |
| `X-AuthType` | `OAUTH2` | `LOCAL_JWT` |
| `X-Authprovider-id` | the `registrationId` of the login configuration | `default-internal-jwt-provider` |
| `X-tenant-id` | `default-tenant` | `default-tenant` |

The web interface sets them from the session it received. An application that obtains a provider token by itself sends them in the same way.

### 4.2 The token

A JWT is checked against the login configuration named in `X-Authprovider-id`:

- **Signature, issuer, expiry**, with the keys the provider publishes.
- **Audience.** The token must be issued to an accepted application. The accepted values are the **Accepted audiences** (`resourceServerAudiences`) of the configuration or, when the list is empty, its own client id. A value matches whether the provider writes it as the audience (`aud`) or as the application that asked for the token (`azp` for Keycloak, `client_id` for AWS Cognito).
- **User.** The token must resolve to a user by the matching rule of the configuration.
- **Session.** A token of a session that was logged out or revoked is refused, also before it expires.

A token that is not a JWT is verified at the provider's introspection endpoint. **The accepted audiences are not applied to it.**

### 4.3 Applications with tokens of their own

An application that signs its people in with a client of its own (an office plugin through its host, a proxy in front of one) presents tokens issued to that client. They are accepted once its client id is in **Accepted audiences**, next to the configuration's own:

```yaml
ai:
  gebo:
    security:
      oauth2configs:
        - registrationId: keycloak
          configurationType: AUTHENTICATION
          client:
            clientId: gebo-ai
          resourceServerAudiences:
            - gebo-ai        # the logins of this installation
            - office-gate    # the tokens of the plugin's client
```

For Microsoft Entra the value is the Application (client) ID of the application the token is issued for, or its Application ID URI for a version 1 token.

## 5. Renewal

- An open web interface asks for a renewal every minute (`GET /api/users/TokenRenewController/renew`), as it does for a token minted here.
- The provider is asked for a new token, with the session's refresh token, when the current one is within **ten minutes** of its end, or within half its life when that is shorter. Every other request gets back the token it presented.
- A provider that rotates its refresh tokens has the new one stored at each renewal.
- **The token a renewal replaces is left to expire.** A logout or a revocation refuses both.
- A session the provider does not renew ends with its token: the person was disabled there, their session at the provider was ended, the refresh token expired.
- **Without a refresh token** the session ends with its first token, and the person logs in again. Microsoft Entra issues one for `offline_access`, which is always asked. Google is asked for offline access and returns a refresh token at the first consent only, so a later login of the same person has none and lasts as long as its ID token (one hour).

## 6. Logout and revocation

A logout, and the revocation of a session by an administrator, do three things:

1. Every token of the session is refused from the next request.
2. The refresh token is revoked at the provider (RFC 7009), where the provider configuration names a revocation endpoint.
3. The refresh token is forgotten here, whatever the provider answered.

| Provider | Revocation call | Why |
|---|---|---|
| AWS Cognito | yes | it revokes the one refresh token it is given; token revocation must be enabled on the app client |
| Keycloak | no | its endpoint ends every session of the person with the client, so a logout on one device would end the others |
| Google | no | its documentation does not say what the endpoint does to the person's other sessions |
| Microsoft Entra | no | it has no such endpoint |
| A generic provider | when `providerConfig.revocationUri` is written | write it only if the provider revokes the one token it is given |

The person **stays logged in at the provider**. The next login through it may not ask for the password again. This installation does not start the provider's own logout.

## 7. Sessions

- One login is one session in the sessions list, whatever the number of tokens it went through.
- Two devices of the same person are two sessions. Revoking one leaves the other.
- A session is dropped from the store a day after its last token expired.

## 8. Applications other than the web interface

### 8.1 What works

| How the application signs in | Works | Notes |
|---|---|---|
| Username and password | yes | a token minted here, renewed by the application |
| An API key | yes | a token minted here; the single sign-on changes do not touch it |
| A provider token the application obtained by itself | yes | its client id must be in **Accepted audiences** (§4.3) |
| The single sign-on button of the shared login screen, from the server's own address | yes | the web interface |
| The same button, from another address | **no** | §8.2 |

### 8.2 The login screen on another address

An application built on the shared login screen and served from an address that is not the server's (a mobile or desktop application, a development server on another port) cannot complete a single sign-on login:

- step 6 of §2 writes the session into the `sessionStorage` of **the server's address**, which a page on another address cannot read, another port of the same host included;
- when the application is on another host, the server also replaces its landing page with `/ui/chat`.

The provider accepts the person and the server opens the session, but the application never receives it and shows "Access refused". Password and API key sign-in work from such an application.

The property `ai.gebo.security.oauth2.authorizedRedirectUris`, still present in the shipped `application.yml` files, is read by no code and does not open this.

The user interface library also holds a login that runs in the browser (`GenericOauth2ClientLoginService`: authorization code with PKCE). It is not used: the server-handled login is chosen for every provider.

## 9. Microservices

Every service verifies the provider's token as the security service does: it reads the stored login configurations from it and asks it which session a token belongs to. A configuration that is saved, changed or deleted reaches the other services within `ai.gebo.security.client.cache-ttl` (60 seconds by default).

**Open:** behind the gateway, the address the provider sends the browser back to is built from the request the security service receives, which is its own address unless it honours the gateway's forwarded headers. A single sign-on login through the gateway has not been run against a cluster. The details are in [`Microservices-ui-gap.md`](Microservices-ui-gap.md) §4.5.

## 10. What was tried

| Case | How |
|---|---|
| Login, token choice, renewal, logout, revocation, two sessions of one person | Keycloak 26: an integration test on a container (`Oauth2ProviderTokenSessionIntegrationTest`) and a run in the browser |
| A token of a second client: refused with the default audiences, accepted once both client ids are listed | Keycloak 26, by REST |
| Password and API key sign-in from an application on another address; single sign-on from it, which does not complete | in the browser, against Keycloak 26 |
| The audience rule, the landing address rule, the token session rules | unit tests |

Not tried on a real provider: Microsoft Entra, Google and AWS Cognito. What this document says of them comes from the code and from their documentation. Not tried either: a login through the gateway of a microservices deployment.

## 11. Known limits

| Limit | State |
|---|---|
| Single sign-on from an application served from another address (§8.2) | open |
| Single sign-on through the gateway of a microservices deployment (§9) | open |
| The accepted audiences are not applied to a token that is not a JWT (§4.2) | open |
| A later Google login of the same person has no refresh token and ends with its ID token (§5) | by choice: the consent screen is not forced at every login |
| The person stays logged in at the provider after a logout here (§6) | by choice |
