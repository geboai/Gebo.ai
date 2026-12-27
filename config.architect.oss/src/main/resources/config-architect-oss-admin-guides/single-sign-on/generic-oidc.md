# Gebo.ai: Generic OpenID Connect single sign-on guide

Sign in to Gebo.ai with any OpenID Connect provider: worked examples Okta and Auth0

The guide writes http://localhost:12999 as the address of Gebo.ai, the one of a local installation: use the address of this installation in its place.

## How to use this guide

Single sign-on needs two passes at the provider, because the sign-in (redirect) address of Gebo.ai contains a code that Gebo.ai creates only when the configuration is first saved. Follow the parts in order:

| Part | Where | Who | Result |
| --- | --- | --- | --- |
| **A** | the OpenID Connect provider | its administrator | a client (application) for Gebo.ai: **Client ID**, **client secret** and the provider values Gebo.ai needs |
| **B** | Gebo.ai > Setup > Security | Gebo.ai administrator | the login configuration saved; its **Code** and its **redirect URL** known |
| **C** | the OpenID Connect provider | its administrator | the Gebo.ai redirect URL registered on the client |
| **D** | Gebo.ai > Admin > Users and groups | Gebo.ai administrator | the people invited, the first login tested |
| **E** | both | both | troubleshooting: symptom, cause, fix; logs and deployment checks |

Conventions: **bold** marks the exact labels of buttons, menus and fields as they appear on screen; `monospaced text` marks values to type, addresses and commands; *italics* mark page titles and quoted messages. Replace the example values (`your-company`, `sso.your-company.com`, `<tenant-id>`...) with yours. The appendix **URL references** lists every address of the provider and every documentation page used.

## Overview

Use the entry **Generic custom OAUTH2 provider** for a provider that is not in the Gebo.ai list but speaks OpenID Connect: Okta, Auth0, Authentik, Zitadel, PingOne, OneLogin, an Amazon Cognito pool on a custom domain, and others. Gebo.ai does not read the provider's discovery document by itself: you copy its addresses into seven fields. This guide shows how, with Okta and Auth0 as worked examples.

| Item | Details |
| --- | --- |
| Gebo.ai provider entry | **Generic custom OAUTH2 provider**. For Google, Microsoft, Amazon Cognito (prefix domain) and Keycloak use their own entries and guides. |
| What the provider must offer | OpenID Connect with the **authorization code** grant for a **confidential web application** (client id and client secret); a public **discovery document** `<issuer>/.well-known/openid-configuration`; ID tokens signed with **RS256** (a key published at `jwks_uri`); the `email` claim (for E-mail matching) or `preferred_username` (for Login name matching). |
| Who does Part A | An administrator of the provider allowed to create applications (Okta: Super Administrator or App Administrator; Auth0: a tenant member with the Admin role). |
| Fields to fill in Gebo.ai | The fieldset **OAUTH2 provider URLS**: **Issuer Uri**, **Authorization URL**, **Token URL**, **User info URL**, **Jwk Set Uri** (required) and **Introspection Uri**, **Revocation URL** (optional); plus **Client ID** and **Secret key**. |
| What it gives | People sign in to Gebo.ai with the button **Company identity provider (OIDC)** on the Gebo.ai login page, using their account at the provider (password, multi-factor authentication and policies of the provider). Password and API key logins keep working. |
| Protocol | OpenID Connect (OAuth 2.0 authorization code flow) with a **confidential client**: Gebo.ai's server exchanges the code with a **client secret** and sends PKCE (`S256`). There is no "public client" option. |
| Scopes Gebo.ai asks for | `openid profile email`. They are fixed: the Gebo.ai form has no scope field. |
| Redirect address to register | `<Gebo.ai address>/login/oauth2/code/<Code>`, for example `http://localhost:12999/login/oauth2/code/keycloak-a514baf2-...`. Only this one is needed (B.4). |
| Who may sign in | By default only people a Gebo.ai administrator has **invited** (created as users bound to this configuration, D.1). Others see *Access refused*. Automatic creation of every signed-in person is an `application.yml` option (D.3). |
| What Gebo.ai receives | The identity (permanent id), the e-mail address or the login name, first and last name. Groups and roles are **not** taken from the provider: give roles and groups in Gebo.ai. |

> **Important: Sessions last one ID token unless you add `offline_access`.** The Setup form always asks for `openid profile email`. Providers that follow the OpenID Connect refresh model (Okta, Auth0 and most others) issue a refresh token only when `offline_access` is also asked for. So a configuration made in the Setup screen gets **no refresh token**, and the Gebo.ai session **ends when the first ID token expires**: after 60 minutes with Okta, after the application's ID token lifetime with Auth0. Then the person clicks the button again (the provider usually lets them in without a password while its own session lasts).
> For long sessions, declare the configuration in `application.yml` with `client.scopes: [openid, profile, email, offline_access]` and allow the refresh token grant at the provider (E.4).

> **Warning:** Copy the **issuer** character for character: Gebo.ai compares it with the `iss` claim of every token. Auth0's issuer ends with a slash (`https://your-company.eu.auth0.com/`), Okta's does not (`https://your-company.okta.com`). A missing or extra slash gives *Access refused*.

### Before you start

- An administrator account at the provider (Part A and Part C).
- The provider's **issuer** or domain, to open its discovery document.
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` for a local test; the public HTTPS address in production).
- The e-mail addresses of the people to invite.
- Network access from the Gebo.ai server to the provider (HTTPS, port 443). With an internal certificate authority see E.2.

### Values you will carry from the provider to Gebo.ai

| Provider value | Where to find it | Gebo.ai field |
| --- | --- | --- |
| Client ID | the application's page (Okta: **General** > **Client Credentials**; Auth0: **Settings** > **Basic Information**) | **Client ID** |
| Client secret | same place | **Secret key** |
| `issuer`, `authorization_endpoint`, `token_endpoint`, `userinfo_endpoint`, `jwks_uri` | the discovery document (next chapter) | **Issuer Uri**, **Authorization URL**, **Token URL**, **User info URL**, **Jwk Set Uri** |
| `introspection_endpoint`, `revocation_endpoint` (if present) | the discovery document | **Introspection Uri**, **Revocation URL** (optional) |

## Reading the discovery document

Every OpenID Connect provider publishes its addresses in a JSON document at `<issuer>/.well-known/openid-configuration` (OpenID Connect Discovery 1.0 (https://openid.net/specs/openid-connect-discovery-1_0.html)). It is public: open it in a browser.

1. Find the issuer or the domain of your provider (examples: `https://your-company.okta.com`, `https://your-company.eu.auth0.com/`; the table of A.3 gives the pattern of other providers).
2. Open `<issuer>/.well-known/openid-configuration` in a browser, for example `https://your-company.okta.com/.well-known/openid-configuration`. With an issuer that ends with `/`, do not double the slash: `https://your-company.eu.auth0.com/.well-known/openid-configuration`.
3. Copy each member below into its Gebo.ai field, exactly as written.

| Discovery member | Gebo.ai field | Notes |
| --- | --- | --- |
| `issuer` | **Issuer Uri** (required) | Character for character, trailing slash included: checked in every token. |
| `authorization_endpoint` | **Authorization URL** (required) | Where the browser is sent to sign in. |
| `token_endpoint` | **Token URL** (required) | Called by the Gebo.ai server with the client secret (`client_secret_basic`). |
| `userinfo_endpoint` | **User info URL** (required) | Read after the sign-in for the e-mail and the names. |
| `jwks_uri` | **Jwk Set Uri** (required) | The public keys that verify the token signatures. |
| `introspection_endpoint` | **Introspection Uri** (optional) | Used only for access tokens that are not JWTs. Leave empty when the document has no such member (Auth0, Amazon Cognito). |
| `revocation_endpoint` | **Revocation URL** (optional) | Called at logout with the session's refresh token. Fill it **only** if the provider revokes just that token (below). |

### When to leave the Revocation URL empty

The Gebo.ai help text: "Enter it only if the provider revokes just the token it is given: if a revocation there ends every session of the person, leave it empty and the token is only forgotten here." Otherwise a logout on one device would end the person's other sessions.

| Provider | Revocation URL |
| --- | --- |
| Okta | Safe to enter: "Revoking a refresh token affects only that token and its associated access token" (revoke tokens (https://developer.okta.com/docs/guides/revoke-tokens/main/)). |
| Amazon Cognito | Safe to enter: Cognito revokes only the refresh token it is given. |
| Auth0 | Only if the tenant setting **Refresh Token Revocation Deletes Grant** is **off**. When on, a revocation "revokes all refresh tokens that have been issued for the same user, application, and audience" (revoke refresh tokens (https://auth0.com/docs/secure/tokens/refresh-tokens/revoke-refresh-tokens)). |
| Keycloak | Leave empty: its revocation ends every session of the person with the client. |
| Others | Check the provider's documentation of RFC 7009 revocation (RFC 7009 (https://www.rfc-editor.org/rfc/rfc7009)); when in doubt, leave it empty. |

Without `offline_access` there is no refresh token, so the Revocation URL is never called: it matters only with the yml configuration of E.4.

### Signature algorithm

The member `id_token_signing_alg_values_supported` must list `RS256` (or another public-key algorithm), and the application must use it. Tokens signed with HS256 use the client secret as key and cannot be checked against the key set: Gebo.ai refuses them (Auth0: A.2 step 6).

## Part A. In the provider: register Gebo.ai

### A.0 What every provider needs

| Setting at the provider | Value for Gebo.ai |
| --- | --- |
| Application type | A **web application** with a server (confidential client): Okta *Web Application*, Auth0 *Regular Web Applications*. Not "single-page", "native" or "machine to machine". |
| Grant type | **Authorization code**. Add **refresh token** only if you will use `offline_access` (E.4). PKCE: Gebo.ai sends it (`S256`), so a provider that requires PKCE works. |
| Client authentication | **Client secret** sent with HTTP Basic (`client_secret_basic`); *client secret post* also works. Not private key JWT, not mutual TLS. |
| Redirect (callback) URI | Known only after Part B. Enter the temporary `http://localhost:12999/login/oauth2/code/pending` now (or leave it empty when allowed) and replace it in Part C. |
| Scopes | `openid`, `profile`, `email` must be allowed. |
| Token signature | **RS256**. |
| Who may sign in | Assign the application only to the people or groups who may use Gebo.ai. |

### A.1 Worked example: Okta

Okta publishes no screenshots of its Admin Console ("Screenshots are discouraged because they're hard to keep up to date", Okta developer blog (https://developer.okta.com/blog/integrator-setup)): the screens are described in words. Sources: Create OpenID Connect app integrations (https://help.okta.com/en-us/content/topics/apps/apps_app_integration_wizard_oidc.htm), Authorization servers (https://developer.okta.com/docs/concepts/auth-servers/), Refresh tokens (https://developer.okta.com/docs/guides/refresh-tokens/main/).

#### Which authorization server

|  | Org authorization server (recommended) | Custom authorization server default |
| --- | --- | --- |
| Issuer | `https://{yourOktaDomain}` | `https://{yourOktaDomain}/oauth2/default` |
| Discovery | `https://{yourOktaDomain}/.well-known/openid-configuration` | `https://{yourOktaDomain}/oauth2/default/.well-known/openid-configuration` |
| Licence | every Okta org | "creating custom servers requires the API Access Management add-on in production" (free in Integrator plans) |
| Token Gebo.ai keeps | the ID token: the org server's access tokens "aren't intended for validation or use by your own apps" | the ID token, unless you add `api://default` to **Accepted audiences** together with the Client ID |
| Extra setup | none | an **access policy** with a rule that covers the app (**Security** > **API** > **Authorization Servers** > `default` > **Access Policies**) |
| ID token lifetime | 60 minutes, "hard-coded for the Org Authorization Server" | set in the access policy rule |

#### Steps in the Okta Admin Console

1. Sign in to your Okta org (`https://{yourOktaDomain}`, for example `https://your-company.okta.com`) as an administrator and open the Admin Console with the **Admin** button (top-right user menu). Okta does not document direct links to the console pages: follow the menus.
2. Side menu **Applications and Resources** > **Applications** (older orgs: **Applications** > **Applications**). Click **Create App Integration** (if offered, choose the **Classic experience**).
3. **Sign-in method**: **OIDC - OpenID Connect**. **Application type**: **Web Application**. Click **Next**.
4. **General Settings**:
  - **App integration name**: `Gebo.ai`.
  - **Grant type**: **Authorization Code** (always on). Tick **Refresh Token** only if you will use `offline_access` (E.4); otherwise it has no effect.
  - **Sign-in redirect URIs**: `http://localhost:12999/login/oauth2/code/pending` for now (Part C replaces it). Okta wants absolute addresses and matches them exactly (Okta support (https://support.okta.com/help/s/article/The-redirect-uri-parameter-must-be-an-absolute-URI)).
  - **Sign-out redirect URIs**: optional; Gebo.ai does not call the Okta logout.
  - **Trusted Origins**: none needed: the sign-in runs on the Gebo.ai server.
5. **Assignments** > **Controlled access**: choose **Limit access to selected groups** and pick a group such as `Gebo.ai users` (recommended), or allow everyone in the org, or **Skip group assignment for now** and assign later in the app's tab **Assignments** (**Assign** > **Assign to People** / **Assign to Groups**).
6. Click **Save**. The application page opens.
7. Tab **General** > section **Client Credentials**:
  - **Client ID**: copy it to the Gebo.ai **Client ID**.
  - **Client authentication**: **Client secret** (not *Public key / Private key*). If no secret is shown, click **Edit**, then **Save** to generate it. Copy the **Client secret** to the Gebo.ai **Secret key**.
  - **Require PKCE**: may stay off (it is optional for web applications); Gebo.ai sends PKCE anyway.
8. Your Okta domain: click your user name at the top right of the Admin Console; the menu shows it, for example `your-company.okta.com` (find your domain (https://developer.okta.com/docs/guides/find-your-domain/main/)). Open `https://your-company.okta.com/.well-known/openid-configuration` and copy the values.

#### Okta values for Gebo.ai (org authorization server)

Copy them from the discovery document; for the org server they normally are:

| Gebo.ai field | Value |
| --- | --- |
| **Issuer Uri** | `https://your-company.okta.com` (no trailing slash) |
| **Authorization URL** | `https://your-company.okta.com/oauth2/v1/authorize` |
| **Token URL** | `https://your-company.okta.com/oauth2/v1/token` |
| **User info URL** | `https://your-company.okta.com/oauth2/v1/userinfo` |
| **Introspection Uri** | `https://your-company.okta.com/oauth2/v1/introspect` (optional) |
| **Jwk Set Uri** | `https://your-company.okta.com/oauth2/v1/keys` |
| **Revocation URL** | `https://your-company.okta.com/oauth2/v1/revoke` (optional, safe for Okta) |

For the custom server `default` every path is under `/oauth2/default/v1/...` and the issuer is `https://your-company.okta.com/oauth2/default`.

#### Session length with Okta

- Okta issues a refresh token only if **Refresh Token** is a grant type of the app **and** the sign-in asks for `offline_access`: "The `offline_access` scope must be requested as part of the code request to the /authorize endpoint" (refresh tokens (https://developer.okta.com/docs/guides/refresh-tokens/main/)).
- From the Setup form: no refresh token, the Gebo.ai session ends after **60 minutes** (org server ID token).
- With the yml configuration of E.4: Okta web apps use persistent refresh tokens; "The refresh token lifetime does expire every seven days if it hasn't been used."
- Secret rotation: when you generate a new client secret in **Client Credentials**, update the Gebo.ai **Secret key** (Modify > Save) at the same time; sign-ins fail with `invalid_client` while Gebo.ai holds a secret Okta no longer accepts.

### A.2 Worked example: Auth0

Sources: Register Regular Web Applications (https://auth0.com/docs/get-started/auth0-overview/create-applications/regular-web-apps), Application Settings (https://auth0.com/docs/get-started/applications/application-settings), Application Credentials (https://auth0.com/docs/get-started/applications/credentials).

1. Open the Auth0 Dashboard: `https://manage.auth0.com/#/applications` (**Dashboard** > **Applications** > **Applications**). Click **Create Application**.
2. Name `Gebo.ai`, type **Regular Web Applications**, **Create**. "Regular web apps are traditional web applications that perform most of their application logic on the server": the case of Gebo.ai. In the **Settings** tab, **Application Properties** > **Application Type** shows the type; an application you create in your tenant is first-party.
3. Tab **Settings** > **Basic Information**: copy **Domain** (your tenant, for example `your-company.eu.auth0.com`), **Client ID** and **Client Secret** (eye icon to show it, copy icon to copy it).
4. **Application URIs**: **Allowed Callback URLs** `http://localhost:12999/login/oauth2/code/pending` for now (Part C replaces it). **Allowed Logout URLs**: optional. **Allowed Web Origins**: empty.
5. **Advanced Settings** > tab **OAuth**: **JSON Web Token (JWT) Signature Algorithm** = **RS256**; **OIDC Conformant** on. (The toggle **Non-Verifiable Callback URI End-User Confirmation** "Ask the user to confirm login for callback URIs that cannot be verified, such as custom schemes or localhost": a local test on `http://localhost` may show such a confirmation.)
6. **Advanced Settings** > tab **Grant Types**: **Authorization Code** ticked; **Refresh Token** too only if you will use `offline_access` (E.4). *Implicit*, *Client Credentials* and *Password* are not needed by Gebo.ai (the picture shows Auth0's own example).
7. Click **Save Changes** at the bottom of the Settings tab.
8. Tab **Credentials** > **Authentication Method**: **Client Secret (Basic)** (Gebo.ai's default) or **Client Secret (Post)**. Not *Private Key JWT*, not *mTLS*, not *None*. Save.
9. Tab **Connections**: enable only the user sources (database, enterprise or social connections) whose people may sign in to Gebo.ai.
10. Open `https://{yourDomain}/.well-known/openid-configuration` (OIDC discovery (https://auth0.com/docs/get-started/applications/configure-applications-with-oidc-discovery)) and copy the values.

#### Auth0 values for Gebo.ai

| Gebo.ai field | Value |
| --- | --- |
| **Issuer Uri** | `https://your-company.eu.auth0.com/` (**with** the trailing slash) |
| **Authorization URL** | `https://your-company.eu.auth0.com/authorize` |
| **Token URL** | `https://your-company.eu.auth0.com/oauth/token` |
| **User info URL** | `https://your-company.eu.auth0.com/userinfo` |
| **Introspection Uri** | leave **empty**: Auth0 has no introspection endpoint |
| **Jwk Set Uri** | `https://your-company.eu.auth0.com/.well-known/jwks.json` |
| **Revocation URL** | `https://your-company.eu.auth0.com/oauth/revoke` **only if** **Refresh Token Revocation Deletes Grant** is off (**Dashboard** > **Tenant Settings** > **Advanced**); otherwise empty |

#### Session length with Auth0

From the Setup form the session lasts the application's ID token lifetime. With `offline_access` (E.4) the refresh token settings of the application apply: **Refresh Token Rotation** and **Refresh Token Expiration** (idle and maximum lifetimes).

Without an API `audience` Auth0 issues no JWT access token for Gebo.ai, which then keeps the ID token: leave **Accepted audiences** empty.

### A.3 Other providers

The same steps apply: create a confidential web application with the authorization code grant, then fill the fields from the discovery document. The discovery address documented by each vendor:

| Provider | Discovery document | Source |
| --- | --- | --- |
| Authentik | `https://<authentik host>/application/o/<application slug>/.well-known/openid-configuration` (issuer `https://<authentik host>/application/o/<application slug>/`, with the slash) | authentik OAuth2 provider (https://docs.goauthentik.io/add-secure-apps/providers/oauth2/) |
| Zitadel | `https://<your Zitadel domain>/.well-known/openid-configuration` | ZITADEL endpoints (https://zitadel.com/docs/apis/openidoauth/endpoints) |
| PingOne | `https://auth.pingone.com/<environment id>/as/.well-known/openid-configuration` (the host depends on the region of the subscription) | PingOne discovery (https://developer.pingidentity.com/pingone-api/auth/openid-connect-oauth-2/authorization/discovery-openid-configuration.html) |
| OneLogin | `https://<subdomain>.onelogin.com/oidc/2/.well-known/openid-configuration` | OneLogin provider configuration (https://developers.onelogin.com/openid-connect/api/provider-config) |
| Amazon Cognito (custom domain) | `https://cognito-idp.<region>.amazonaws.com/<userPoolId>/.well-known/openid-configuration` | see the *Amazon Cognito single sign-on guide* |

## Part B. In Gebo.ai: add the login configuration

### B.1 Open the single sign-on section

1. Sign in to Gebo.ai as an administrator: `http://localhost:12999/ui/login`.
2. In the side menu click **Setup** (address `http://localhost:12999/ui/admin-setup`), then the tab **Security** ("Users & groups, single sign-on and administrative API keys").
3. Click the card **Single signon, oauth2 authentication**. The panel **Oauth2 security settings** lists the configurations already present, with the columns **Id**, **Provider name**, **Description**, **Users matched by** and **Users**.
4. Click **Oauth2 config** (the "+" button). The dialog *Insert new OAUTH2 Authentication/Integration infos* opens, with a *Security warning*: the client data are stored encrypted, and a wrong configuration can stop some users from signing in.
5. In **Provider** choose **Generic custom OAUTH2 provider**.

### B.2 Fill in the fields

| Field | What to enter | Example |
| --- | --- | --- |
| **Description** | The text of the **button on the login page**: write what people recognise. Up to 120 characters. | `Company identity provider (OIDC)`, `Okta`, `Auth0` |
| **Code** | Read-only. Empty now; Gebo.ai creates it at **Save** as `<provider>-<random id>`. It is part of the redirect address. | `oauth2_generic-a514baf2-...` |
| **Provider** | Chosen in B.1; cannot be changed after the first save. | Generic custom OAUTH2 provider |
| **Configuration purpose** | **Authentication** (people sign in to Gebo.ai). *Integration client* is for connections of Gebo.ai to other systems and never appears on the login page. | **Authentication** |
| **Match users by** | **E-mail** (recommended): the `email` claim becomes the Gebo.ai username. **Login name**: the `preferred_username` claim (Okta sends the Okta username; Auth0 sends it only for some connections). | **E-mail** |
| **Accepted audiences** | Leave **empty**: Gebo.ai then accepts only tokens issued to the Client ID below. Fill it only to also accept other applications of the same provider (for example the office plugins): enter **their client ids together with this Client ID**, separated by commas. | empty |
| **Issuer Uri** | Discovery `issuer`, exactly (required). | `https://your-company.okta.com` |
| **Authorization URL** | Discovery `authorization_endpoint` (required). | `.../oauth2/v1/authorize` |
| **Token URL** | Discovery `token_endpoint` (required). | `.../oauth2/v1/token` |
| **User info URL** | Discovery `userinfo_endpoint` (required). | `.../oauth2/v1/userinfo` |
| **Introspection Uri** | Discovery `introspection_endpoint`; **optional**: leave empty when the provider has none. | `.../oauth2/v1/introspect` |
| **Jwk Set Uri** | Discovery `jwks_uri` (required). | `.../oauth2/v1/keys` |
| **Revocation URL** | Discovery `revocation_endpoint`; **optional**: only for providers that revoke just the given token (chapter *Reading the discovery document*). | empty, or `.../oauth2/v1/revoke` |
| **Client ID** * | The client id of the application (Okta **Client ID**, A.1 step 7; Auth0 **Client ID**, A.2 step 3). | `0oa1example2AbCdEf3g4` (Okta) |
| **Secret key** * | The client secret (Okta **Client secret**; Auth0 **Client Secret**). Paste it exactly, with no spaces or line breaks before or after. | the secret |

> **Note:** The generic provider has no custom attributes: the fieldset **OAUTH2 provider URLS** replaces them. It appears only for this provider.

### B.3 Save

1. Click **Save** (it is active once the required fields are filled). The configuration appears in the list with its **Id** (the Code).
2. The configuration is active at once, with no restart: the login page shows its button the next time it is opened. Do not test it yet: the provider does not know the redirect address until Part C.

### B.4 Copy the redirect URL

1. In the list click **Modify** on the row. The dialog *Editing OAUTH2 Authentication/Integration infos* now shows two boxes at the top: **Redirect urls to enable on oauth2 provider** and **Referer urls to enable on oauth2 provider**.
2. Copy the line that ends with `/login/oauth2/code/<Code>`, for example `http://localhost:12999/login/oauth2/code/oauth2_generic-a514baf2-d4b0-457b-8165-bf02b4d54a8e`. **This is the only address the provider needs.**
3. Click **Cancel**.

> **Important:** The other lines (`/ui/oauth2-land`, `/ui/chat`, `/` and the two referer URLs) are pages of Gebo.ai itself: the sign-in never sends them to the provider. Registering them does no harm, but it is not needed, and some providers refuse them.
> The addresses are built from the address **you** used to open Gebo.ai. Open the dialog from the address the users use (the public HTTPS name), or replace the host by hand. If Gebo.ai runs on the standard port (no `:port` in the address), the dialog may show a stray colon, `https://gebo.your-company.com:/login/...`: remove the `:` before `/login`.
> The Code changes if the configuration is deleted and created again: then the provider needs the new address.

## Part C. In the provider: register the redirect URL

Replace the temporary `http://localhost:12999/login/oauth2/code/pending` with the address copied in B.4, for example `http://localhost:12999/login/oauth2/code/oauth2_generic-a514baf2-d4b0-457b-8165-bf02b4d54a8e` (in production `https://gebo.your-company.com/login/oauth2/code/oauth2_generic-...`).

### C.1 Okta

1. Admin Console > **Applications and Resources** > **Applications** > `Gebo.ai` > tab **General**.
2. Click **Edit** in the section that holds **Sign-in redirect URIs**, replace the temporary address with the Gebo.ai one, click **Save**.

Okta rules: "The 'redirect_uri' parameter must be an absolute URI"; the match is exact and case-sensitive, trailing slash included (Okta support (https://support.okta.com/help/s/article/The-redirect-uri-parameter-must-be-an-absolute-URI)).

### C.2 Auth0

1. `https://manage.auth0.com/#/applications` > `Gebo.ai` > tab **Settings** > **Application URIs**.
2. In **Allowed Callback URLs** replace the temporary address with the Gebo.ai one (several addresses are separated by commas). Click **Save Changes**.

Auth0 rules (text on the page): "After the user authenticates we will only call back to any of these URLs"; "Make sure to specify the protocol (https://) otherwise the callback may fail in some cases."

### C.3 Other providers

Add the address to the redirect (callback) URIs of the application. Most providers match it exactly (scheme, host, port, path, trailing slash) and accept `http://` only for `localhost`.

## Part D. Invite the users and test the login

### D.1 Invite a person (create the Gebo.ai user)

With the default login policy, a person can sign in only if a Gebo.ai user bound to this configuration already exists. The administrator creates it once; the first login completes it.

1. Side menu **Admin** (`http://localhost:12999/ui/admin`) > tab **Users and groups** > **new user**.
2. **Authentication provider**: choose **Generic custom OAUTH2 provider**. The field **Login configuration** appears: choose the configuration of Part B (its description and Code).
3. **Username**: with **Match users by: E-mail**, the e-mail address the provider knows the person by (for example `jane.doe@example.com`); with **Login name**, the name the person types at the provider. The line under the field reminds which one the configuration expects.
4. **First name** and **Surname** (required), **E-mail** (optional: the sign-in writes the provider's one), **User roles**: at least **USER**; add **ADMIN** for administrators. No password is asked for single sign-on users.
5. Click **Insert**.

> **Tip:** Usernames are stored in lower case and cannot be changed later. Groups and roles are not read from the provider: add the person to Gebo.ai groups (Admin > Users and groups > groups) to give access to knowledge bases.

### D.2 Test the login

1. Open a **private (incognito) browser window**, so that your administrator session does not interfere, and go to `http://localhost:12999/ui/login`. Under **Login using provider** there is a button with the Description of Part B.
2. Click the button. The browser goes to the provider's sign-in page (Okta Sign-In Widget, Auth0 Universal Login, or the page of your provider).
3. Sign in as the invited person. Some providers ask the person, the first time, to allow Gebo.ai to read the profile and the e-mail. The browser comes back to Gebo.ai (`/ui/oauth2-land`, then the chat). The person's e-mail appears at the top of the side menu.
4. In Admin > Users and groups open the user again: **Permanent id at the provider** is now filled. Gebo.ai recognises the person by this id from now on, even if the e-mail changes at the provider. **Clear** lets the person in again if the provider gives them a new id (account recreated).

### D.3 A person who was not invited

A person the provider accepts but Gebo.ai does not know comes back to the login page with this notice:

| Notice | Meaning |
| --- | --- |
| *Access refused* "Your identity provider recognised you, but this Gebo.ai installation did not accept the login. Ask an administrator to add your account, with the e-mail address or the login name the provider knows you by." | Any refusal during the sign-in: person not invited, user disabled, username different from the provider value, user bound to another provider or configuration, missing e-mail, token check failed. The exact reason is in the logs (E.3). |
| *Login refused* "The identity provider issued no token this installation can verify for the user: the login configuration <Code> has to be checked..." | The provider accepted, but Gebo.ai can verify none of its tokens: Accepted audiences, issuer or keys (E.1). |
| *Wrong login status* "Too slow scripting or network" | More than 10 minutes between the click and the return (slow multi-factor step). Click the button again. |
| *Session expired* | The session ended (provider lifetimes, D.4). Sign in again. |

To let everybody the provider accepts in without inviting them, an operator sets `ai.gebo.security.loginPolicy: TRUST_EVERY_OAUTH_IDENTITY` in `application.yml` (environment variable `AI_GEBO_SECURITY_LOGINPOLICY`) and restarts Gebo.ai. The users created this way get the **USER** role only. Restrict who can sign in at the provider first: Okta: assign the app only to a group (**Assignments**); Auth0: enable only the needed **Connections** of the application; other providers: application assignment or access policies.

### D.4 Sessions and logout

- After the sign-in the browser holds the **provider's token**; Gebo.ai renews it with the provider's refresh token shortly before it expires. So the session lasts as long as the provider allows: **from the Setup form the provider gives no refresh token, so the session ends with the first ID token** (Okta org server: 60 minutes; Auth0: the application's ID token lifetime). With the yml configuration of E.4 (`offline_access`) the provider's refresh token lifetime applies.
- A person disabled at the provider, or whose provider session ended, loses the Gebo.ai session at the next renewal (within minutes).
- **Logout** in Gebo.ai ends the Gebo.ai session only. The person stays signed in at the provider: the next click on the button may sign them in without asking the password again. If a **Revocation URL** is set and a refresh token exists (E.4), Gebo.ai also revokes it at the provider.
- Several devices or browsers are separate sessions. An administrator can revoke sessions in Admin > Users and groups.

## Part E. Troubleshooting

### E.1 Messages of the provider

Okta: the **System Log** of the Admin Console records failed sign-ins (for example the event `illegal_redirect_uri` with the address received).

| Symptom or message | Cause | Fix |
| --- | --- | --- |
| Okta page "400 Bad Request - The 'redirect_uri' parameter must be a Login redirect URI in the client app settings" | The Gebo.ai address is not in **Sign-in redirect URIs** (exact, case-sensitive, trailing slash). | Add it (C.1); the System Log event `illegal_redirect_uri` shows the address received (Okta support (https://support.okta.com/help/s/article/The-redirect-uri-parameter-must-be-an-absolute-URI)). |
| Okta: back with `error=access_denied`, "User is not assigned to the client application." | The person (or their group) is not assigned to the app. | App > **Assignments** > **Assign**. (Message widely reported, not found in an official Okta page.) |
| Okta custom server: "Policy evaluation failed for this request, please check the policy configurations." | No access policy rule of the `default` server covers the app. | Add a policy and a rule (A.1). (Message not found in an official Okta page.) |
| Auth0 page "Callback URL mismatch. The provided redirect_uri is not in the list of allowed callback URLs." | The Gebo.ai address is missing in **Allowed Callback URLs**. | Add it (C.2). (Wording from the Auth0 community (https://community.auth0.com/t/callback-url-mismatch-the-provided-redirect-uri-is-not-in-the-list-of-allowed-callback-urls/133179).) |
| Login fails after the provider page; Gebo.ai log: token endpoint `invalid_client` / `unauthorized_client` | Wrong secret; Auth0 application not on Client Secret (Basic/Post); Okta app on key-pair or mTLS client authentication. | Copy the secret again; set the client secret authentication method (A.1 step 7, A.2 step 8). |
| *Access refused* right after the provider page | **Issuer Uri** not identical to the token's `iss` (Auth0 trailing slash); wrong **Jwk Set Uri**; HS256 signature (Auth0); no `email` claim with E-mail matching; person not invited. | Copy the discovery values exactly; RS256; invite the person (D.1); read the reason in `security-log.jsonl` (E.3). |
| The session ends after about an hour (Okta) or after the ID token lifetime | No refresh token: `offline_access` is not asked for by a Setup-made configuration. | Expected; for long sessions use E.4 (`offline_access` and the Refresh Token grant). |
| **Save** stays disabled for the new configuration | One of the five required addresses (Issuer, Authorization, Token, User info, Jwk Set), the Client ID or the Secret key is empty. | Fill them; Introspection Uri and Revocation URL may stay empty. |
| A logout on one device ends the person's other Gebo.ai sessions | Revocation URL of a provider that revokes the whole grant (Auth0 with "Refresh Token Revocation Deletes Grant", Keycloak). | Clear the Revocation URL. |

### E.1b Messages of Gebo.ai

| Symptom or message | Cause | Fix |
| --- | --- | --- |
| No provider button on the login page | Configuration purpose is *Integration client*; the login page was open before the save. | Set **Authentication**; reload the login page. |
| The provider says the redirect address is invalid or does not match | The address registered at the provider is not exactly `<public address>/login/oauth2/code/<Code>`: other Code (configuration recreated), `http` vs `https`, port, stray `:`, Gebo.ai behind a proxy that hides the public address (E.2). | Copy the address again from **Modify** (B.4), fix host, scheme and colon, register it exactly. |
| *Access refused* for a person who should get in | Not invited; Username different from the provider value (e-mail vs login name, typo); user bound to another provider or configuration; **User disabled** ticked. | Check the user against D.1; the reason is in the security log (E.3). |
| *Access refused* after the person was recreated or renamed at the provider | The provider gave a new permanent id. | Admin > Users and groups > the user > **Permanent id at the provider** > **Clear** > **Save**. |
| *Access refused*, the log mentions `invalid_id_token`, `iss` or the issuer | The issuer in the token is not the one Gebo.ai expects. | Make the provider values of B.2 match the provider's discovery document (`issuer`) exactly, trailing slash and case included. |
| *Access refused*, the log mentions `exp`, `iat`, "Jwt expired" or "used before" | The clocks of Gebo.ai and the provider differ by more than 60 seconds. | Synchronise both with NTP. |
| *Login refused ... (issuer, keys, accepted audiences, user matching)* | **Accepted audiences** lists other values but not this Client ID; the provider keys cannot be read. | Empty Accepted audiences, or add the Client ID to it; check the network from Gebo.ai to the provider. |
| *Access refused*, the log mentions `authorization_request_not_found` | The sign-in started on one address and ended on another (`localhost` vs `127.0.0.1`, or a proxy name), so the session cookie was lost; or a replayed callback (back button). | Always open Gebo.ai from one address; click the button again. |
| Blank page at `/login/oauth2/code/...` | Cookies blocked, or started on another host name. | Allow cookies for the Gebo.ai site; use one address. |
| Error "Client registered from host ... but now presenting as ..." | The client IP changed between start and end (VPN, proxy pool). | One egress address or sticky proxy; forwarded headers (E.2). |
| *Wrong login status*, "Too slow scripting or network" | More than 10 minutes between click and return. | Retry; check slow multi-factor steps. |
| PKIX / "unable to find valid certification path" in the log | The provider's certificate is signed by an internal CA the Java runtime of Gebo.ai does not trust. | Trust store (E.2). |
| **Delete** disabled on the configuration | Users are bound to it. | Delete those users, or bind them to another configuration, first. |

### E.2 Deployment checks

#### Public address, HTTPS and reverse proxy

- The redirect address Gebo.ai sends is built from the request Gebo.ai receives. Behind a reverse proxy that terminates HTTPS, Gebo.ai sees `http://<internal host>:12999` and would send that, which the provider refuses. The proxy must forward the original host and scheme (`Host` or `X-Forwarded-Host`, `X-Forwarded-Proto`, `X-Forwarded-Port`, `X-Forwarded-For`) and Gebo.ai must honour them: Spring Boot property `server.request.header.forwarded.strategy=web-server` (older name `server.forward-headers-strategy=native`). Set it, then check in the browser address bar that the provider receives `redirect_uri=https://<public name>/login/oauth2/code/<Code>`.
- Most providers accept `http://` redirect addresses only for `localhost`: in production serve Gebo.ai over HTTPS on its public name and register that address.
- The sign-in must start and end on the same host name, from the same client IP, with cookies allowed.

#### Provider with an internal certificate authority

Gebo.ai's server calls the provider directly (token, keys, user info). If the provider's certificate is signed by an internal CA, give Gebo.ai a trust store containing the standard CAs plus yours, with the Java options `-Djavax.net.ssl.trustStore=<file> -Djavax.net.ssl.trustStorePassword=<password>`. In the Docker image the Java options are in `JAVA_TOOL_OPTIONS`: setting it replaces the whole value, so repeat the options already there. The image has no shell or keytool: build the trust store on another machine and mount it.

#### Clock

Token times are checked with 60 seconds of tolerance: keep Gebo.ai and the provider synchronised with NTP.

### E.3 Logs

- Application log: Docker `docker logs --tail 300 gebo-monolith-gebo.ai-1`; jar installation `logs/ai.gebo.monolithic.app.log` in the Gebo.ai home folder. A failed sign-in writes `WARN ... OAuth2 login failure` with the exception.
- Security audit log `logs/security-log.jsonl` (Gebo.ai home folder): one event per refused sign-in with a `reason`: `unknownIdentity` (not invited), `noUsernameClaim` (no e-mail or login name from the provider), `userDisabled`, `authProviderMismatch`, `otherLoginConfiguration`, `permanentIdMismatch`, `ambiguousPermanentId`, `notALoginConfiguration`.
- More detail: raise `logging.level.ai.gebo.security` and `logging.level.org.springframework.security` to DEBUG (environment variables `LOGGING_LEVEL_AI_GEBO_SECURITY=DEBUG`, `LOGGING_LEVEL_ORG_SPRINGFRAMEWORK_SECURITY=DEBUG`). Secrets are not written to the logs; tokens may be, at TRACE: never share TRACE logs.

Test the discovery document from the Gebo.ai server (Docker: `docker exec -it gebo-monolith-gebo.ai-1 sh`, then `curl -s https://your-company.okta.com/.well-known/openid-configuration`): an answer means DNS, proxy and certificates are fine.

### E.4 Long sessions: declare the configuration in application.yml with offline_access

An operator can declare the configuration in the Gebo.ai configuration file instead of the Setup screen. Advantage: the registration id is chosen, so the redirect address is known before anything is saved (no two-pass flow). The configuration is then read-only in the screen, and a change needs a restart. Protect the file: it holds the secret (or use the environment variable `AI_GEBO_SECURITY_OAUTH2CONFIGS_0_CLIENT_SECRET`).

```
ai:
  gebo:
    security:
      loginPolicy: REQUIRE_INVITATION
      oauth2configs:
        - registrationId: okta-company           # fixed id: redirect URL known in advance
          description: Company Okta
          provider: oauth2_generic
          configurationType: AUTHENTICATION
          userMatching: EMAIL
          client:
            clientId: 0oa1example2AbCdEf3g4
            secret: <client secret>
            scopes: [openid, profile, email, offline_access]   # offline_access: refresh token
          providerConfig:
            issuerUri: https://your-company.okta.com
            authorizationUri: https://your-company.okta.com/oauth2/v1/authorize
            tokenUri: https://your-company.okta.com/oauth2/v1/token
            userInfoUri: https://your-company.okta.com/oauth2/v1/userinfo
            jwkSetUri: https://your-company.okta.com/oauth2/v1/keys
            revocationUri: https://your-company.okta.com/oauth2/v1/revoke   # Okta: safe
          resourceServerAudiences: []            # empty = only the Client ID
```

Redirect address to register at the provider for this example: `https://<gebo.ai address>/login/oauth2/code/okta-company`.

This is the only way to get a refresh token from Okta, Auth0 and the other providers that follow the `offline_access` model. Also tick the **Refresh Token** grant of the application (Okta A.1 step 4, Auth0 A.2 step 6). Omit `introspectionUri` and `revocationUri` when the provider has none.

## URL references

Every address of the OpenID Connect providers used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of the OpenID Connect providers

| Page | Address | How to get there |
| --- | --- | --- |
| Okta org (sign-in, Admin button) | `https://{yourOktaDomain}`<br>the Admin Console addresses are not documented by Okta: use the menus | top-right user menu > **Admin** |
| Okta Applications | -<br>no documented direct link | **Applications and Resources** > **Applications** (older orgs: **Applications** > **Applications**) |
| Okta: create the app | -<br>no documented direct link | Applications page > **Create App Integration** |
| Okta: app credentials and redirect URIs | -<br>no documented direct link | the app > tab **General** (**Client Credentials**, **Sign-in redirect URIs**) |
| Okta: assignments | -<br>no documented direct link | the app > tab **Assignments** |
| Okta: custom authorization servers | -<br>no documented direct link | **Security** > **API** > **Authorization Servers** |
| Okta: your domain | - | Admin Console > your user name (top right) |
| Okta discovery (org server) | `https://{yourOktaDomain}/.well-known/openid-configuration` | open in a browser |
| Okta discovery (default server) | `https://{yourOktaDomain}/oauth2/default/.well-known/openid-configuration` | open in a browser |
| Okta endpoints (org server) | `https://{yourOktaDomain}/oauth2/v1/authorize` | also `/oauth2/v1/token`, `/userinfo`, `/introspect`, `/keys`, `/revoke` |
| Auth0 Dashboard, Applications | https://manage.auth0.com/#/applications (https://manage.auth0.com/) | **Dashboard** > **Applications** > **Applications** |
| Auth0: application settings, credentials, connections | -<br>no documented direct link | the application > tabs **Settings** / **Credentials** / **Connections** |
| Auth0 tenant setting Refresh Token Revocation Deletes Grant | -<br>no documented direct link | **Dashboard** > **Tenant Settings** > **Advanced** |
| Auth0 discovery | `https://{yourDomain}/.well-known/openid-configuration` | Application > Settings > **Domain** gives `{yourDomain}` |
| Auth0 endpoints | `https://{yourDomain}/authorize` | also `/oauth/token`, `/userinfo`, `/.well-known/jwks.json`, `/oauth/revoke` |
| Authentik discovery | `https://<authentik host>/application/o/<application slug>/.well-known/openid-configuration` | - |
| Zitadel discovery | `https://<your Zitadel domain>/.well-known/openid-configuration` | - |
| PingOne discovery | `https://auth.pingone.com/<environment id>/as/.well-known/openid-configuration`<br>host depends on the region | - |
| OneLogin discovery | `https://<subdomain>.onelogin.com/oidc/2/.well-known/openid-configuration` | - |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Okta: Create OpenID Connect app integrations | https://help.okta.com/en-us/content/topics/apps/apps_app_integration_wizard_oidc.htm | A.1 steps, menu names |
| Okta: Authorization servers | https://developer.okta.com/docs/concepts/auth-servers/ | org vs custom server, discovery, licence, ID token lifetime |
| Okta: Refresh tokens | https://developer.okta.com/docs/guides/refresh-tokens/main/ | offline_access, seven-day lifetime |
| Okta: Revoke tokens | https://developer.okta.com/docs/guides/revoke-tokens/main/ | revocation affects only the given token |
| Okta: Find your Okta domain | https://developer.okta.com/docs/guides/find-your-domain/main/ | the Okta domain |
| Okta developer blog: integrator setup | https://developer.okta.com/blog/integrator-setup | menu names; no screenshots |
| Okta support: redirect_uri must be an absolute URI | https://support.okta.com/help/s/article/The-redirect-uri-parameter-must-be-an-absolute-URI | redirect URI error and rules |
| Auth0: Register Regular Web Applications | https://auth0.com/docs/get-started/auth0-overview/create-applications/regular-web-apps | A.2 |
| Auth0: Application Settings | https://auth0.com/docs/get-started/applications/application-settings | A.2 settings; pictures of Applications, Basic Information, Application Properties, Application URIs, Refresh Token Rotation, OAuth, Grant Types, Refresh Token Expiration |
| Auth0: Application Credentials | https://auth0.com/docs/get-started/applications/credentials | authentication method; picture of the Credentials tab |
| Auth0: Revoke refresh tokens | https://auth0.com/docs/secure/tokens/refresh-tokens/revoke-refresh-tokens | Refresh Token Revocation Deletes Grant |
| Auth0: Configure applications with OIDC discovery | https://auth0.com/docs/get-started/applications/configure-applications-with-oidc-discovery | discovery address |
| Auth0 community: Callback URL mismatch | https://community.auth0.com/t/callback-url-mismatch-the-provided-redirect-uri-is-not-in-the-list-of-allowed-callback-urls/133179 | wording of the callback error page |
| authentik: OAuth2 provider | https://docs.goauthentik.io/add-secure-apps/providers/oauth2/ | discovery and issuer of authentik |
| ZITADEL: OpenID Connect endpoints | https://zitadel.com/docs/apis/openidoauth/endpoints | discovery of Zitadel |
| PingOne API: discovery openid-configuration | https://developer.pingidentity.com/pingone-api/auth/openid-connect-oauth-2/authorization/discovery-openid-configuration.html | discovery of PingOne |
| OneLogin: provider configuration | https://developers.onelogin.com/openid-connect/api/provider-config | discovery of OneLogin |
| OpenID Connect Discovery 1.0 | https://openid.net/specs/openid-connect-discovery-1_0.html | the discovery document |
| RFC 7009: OAuth 2.0 Token Revocation | https://www.rfc-editor.org/rfc/rfc7009 | Revocation URL |
