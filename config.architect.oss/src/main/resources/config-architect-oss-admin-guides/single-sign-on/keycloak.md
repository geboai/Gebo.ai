# Gebo.ai: Keycloak single sign-on guide

Let people sign in to Gebo.ai with their Keycloak account (OpenID Connect)

The guide writes http://localhost:12999 as the address of Gebo.ai, the one of a local installation: use the address of this installation in its place.

## How to use this guide

Single sign-on needs two passes at the provider, because the sign-in (redirect) address of Gebo.ai contains a code that Gebo.ai creates only when the configuration is first saved. Follow the parts in order:

| Part | Where | Who | Result |
| --- | --- | --- | --- |
| **A** | Keycloak | its administrator | a client (application) for Gebo.ai: **Client ID**, **client secret** and the provider values Gebo.ai needs |
| **B** | Gebo.ai > Setup > Security | Gebo.ai administrator | the login configuration saved; its **Code** and its **redirect URL** known |
| **C** | Keycloak | its administrator | the Gebo.ai redirect URL registered on the client |
| **D** | Gebo.ai > Admin > Users and groups | Gebo.ai administrator | the people invited, the first login tested |
| **E** | both | both | troubleshooting: symptom, cause, fix; logs and deployment checks |

Conventions: **bold** marks the exact labels of buttons, menus and fields as they appear on screen; `monospaced text` marks values to type, addresses and commands; *italics* mark page titles and quoted messages. Replace the example values (`your-company`, `sso.your-company.com`, `<tenant-id>`...) with yours. The appendix **URL references** lists every address of the provider and every documentation page used.

## Overview

Keycloak is an open source identity and access management server. Gebo.ai has a dedicated provider for it: you give Gebo.ai the realm name and the Keycloak address, and Gebo.ai derives every Keycloak endpoint by itself. Everything in this guide was tried end to end on 2026-12-18 with Keycloak 26.0.8 and Gebo.ai 1.0.8: an invited person signed in and landed in the chat, a person who was not invited was refused.

| Item | Details |
| --- | --- |
| Gebo.ai Provider entry | **Keycloak OIDC auth provider** (Setup > Security > Single signon, oauth2 authentication). |
| Keycloak version | Keycloak **26** (26.0 and 26.0.8 were used for this guide), with the current admin console. Any Keycloak that publishes its realms under `/realms/<realm>` uses the same steps. A very old Keycloak with the `/auth` path: include `/auth` in **serverUrl** (not tried; check in your installation). |
| Licence | Keycloak is open source: no licence or paid edition is needed. |
| What you create in Keycloak | One realm (or an existing one), one **OpenID Connect** client with **Client authentication On** (confidential) and **Standard flow** only, one valid redirect URI, and users who each have an **e-mail address**. |
| Who does Part A and C | A Keycloak administrator of the realm: an administrator of the `master` realm, or a user of the realm with the `realm-management` roles `manage-clients` and `manage-users` (or `view-users`). |
| Values typed in Gebo.ai | Client ID, Client Secret, the realm name (`realm`) and the Keycloak base address (`serverUrl`). |
| What it gives | People sign in to Gebo.ai with the button **Company Keycloak** on the Gebo.ai login page, using their account at the provider (password, multi-factor authentication and policies of the provider). Password and API key logins keep working. |
| Protocol | OpenID Connect (OAuth 2.0 authorization code flow) with a **confidential client**: Gebo.ai's server exchanges the code with a **client secret** and sends PKCE (`S256`). There is no "public client" option. |
| Scopes Gebo.ai asks for | `openid profile email`. They are fixed: the Gebo.ai form has no scope field. |
| Redirect address to register | `<Gebo.ai address>/login/oauth2/code/<Code>`, for example `http://localhost:12999/login/oauth2/code/keycloak-a514baf2-...`. Only this one is needed (B.4). |
| Who may sign in | By default only people a Gebo.ai administrator has **invited** (created as users bound to this configuration, D.1). Others see *Access refused*. Automatic creation of every signed-in person is an `application.yml` option (D.3). |
| What Gebo.ai receives | The identity (permanent id), the e-mail address or the login name, first and last name. Groups and roles are **not** taken from the provider: give roles and groups in Gebo.ai. |
| What Keycloak sends | With the default client scopes `profile` and `email`, Keycloak puts `email`, `preferred_username`, `given_name`, `family_name` and `sub` (the permanent id) into the tokens. Nothing to add in Keycloak. |
| Token held by the browser | Keycloak's **access token**. It names the client in `azp`, so it passes the default **Accepted audiences** check without an audience mapper. |

> **Important: The most common failure is the issuer.** Every Keycloak token names its issuer, `<Keycloak public address>/realms/<realm>`. Gebo.ai expects exactly `<serverUrl>/realms/<realm>`. So **serverUrl** must be the issuer of the realm without `/realms/<realm>`, letter by letter, and that address must be reachable **both** from the users' browsers and from the Gebo.ai server (A.7).

> **Note: Every Keycloak user who signs in to Gebo.ai needs an e-mail address**, whichever **Match users by** you choose. A Keycloak user without one cannot sign in.
> Keycloak groups and roles are **not** copied to Gebo.ai: give roles and groups in Gebo.ai (Part D).
> Logout in Gebo.ai does not sign the person out of Keycloak (D.4).

> **Security:** In **E-mail** mode Gebo.ai trusts the e-mail address Keycloak sends: whoever has that address in Keycloak gets the invited Gebo.ai account. Let only verified or administrator-managed addresses exist in the realm (**Email verified**, realm setting **Verify email**, A.8), or use **Login name** mode.

### Before you start

- A running Keycloak and an administrator account for its admin console (address `https://<keycloak>/admin/`).
- The Keycloak public address, as both the users and the Gebo.ai server reach it (for example `https://sso.your-company.com`). Check that the Gebo.ai server can open it: from inside a container, `localhost` is the container itself, not Keycloak.
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide; in production its public HTTPS address).
- The list of the people to invite, with the e-mail address (or the Keycloak username) of each.
- In production: Keycloak and Gebo.ai served over HTTPS, clocks synchronised with NTP.

### Values you will carry from Keycloak to Gebo.ai

| Keycloak value | Where to find it | Gebo.ai field |
| --- | --- | --- |
| Client ID | Clients > the client > **Settings** > **Client ID** (A.4) | **Client ID** |
| Client Secret | Clients > the client > **Credentials** > **Client Secret** (A.6) | **Secret key** |
| Realm name | realm selector, or Realm settings > **General** > **Realm name** (A.3) | custom attribute **realm** |
| Keycloak base address | the `issuer` of the realm discovery document, without `/realms/<realm>` (A.7) | custom attribute **serverUrl** |
| *back to Keycloak:* Gebo.ai redirect URL | Gebo.ai > the configuration > **Modify** (B.4) | Keycloak client > **Valid redirect URIs** (Part C) |

### How the sign-in travels

Knowing who calls which address explains most problems:

| Step | Who calls | Keycloak address |
| --- | --- | --- |
| The person clicks the Gebo.ai button; the browser is sent to Keycloak with the client id, the redirect URI, the scopes `openid profile email` and a PKCE challenge (`S256`). | the **browser** | `<serverUrl>/realms/<realm>/protocol/openid-connect/auth` |
| The person signs in at Keycloak; Keycloak sends the browser back to Gebo.ai with a one-time code. | the **browser** | Gebo.ai `/login/oauth2/code/<Code>` |
| The Gebo.ai server exchanges the code for the tokens, authenticating with the Client ID and the secret (HTTP Basic). | the **Gebo.ai server** | `.../protocol/openid-connect/token` |
| The Gebo.ai server checks the token signature and the issuer, and reads the user information. | the **Gebo.ai server** | `.../protocol/openid-connect/certs`, `.../userinfo` |
| While the page is open, Gebo.ai renews the token with the refresh token. | the **Gebo.ai server** | `.../protocol/openid-connect/token` |

## Part A. In Keycloak: register Gebo.ai

In this guide `https://<keycloak>` is the Keycloak public address and `company` the realm. The console addresses are written as `https://<keycloak>/admin/master/console/#/<realm>/...`; the "How to get there" column of the **URL references** appendix gives the menu path for each.

### A.1 Who does what

| Step | Who | Note |
| --- | --- | --- |
| A.2 Sign in to the console | Keycloak administrator |  |
| A.3 Create or choose the realm | administrator of `master` | creating a realm needs a `master` administrator |
| A.4 to A.6 Create the client, copy the secret | realm administrator (`manage-clients`) |  |
| A.7 Read the issuer | anyone | the discovery document is public |
| A.8 Create the users | realm administrator (`manage-users`) | or users from LDAP / Active Directory |
| A.9, A.10 Lifetimes, scopes | realm administrator | usually nothing to change |

### A.2 Open the admin console and sign in

1. Open `https://<keycloak>/admin/`. Keycloak redirects to `https://<keycloak>/admin/master/console/` and shows the sign-in page of the `master` realm. A realm administrator who is not in `master` uses `https://<keycloak>/admin/<realm>/console/` instead.
2. Enter the administrator's **Username or email** and **Password**, click **Sign In**. The console opens on the `master` realm: the realm selector is at the top left, the menu has the groups **Manage** (Clients, Client scopes, Realm roles, Users, Groups, Sessions, Events) and **Configure** (Realm settings, Authentication, Identity providers, User federation).

> **Note:** The yellow banner *You are logged in as a temporary admin user. To harden security, create a permanent admin account and delete the temporary one.* appears in the screenshots of this guide because they come from a fresh test installation, signed in with the bootstrap administrator created at the first start. In production, sign in with a permanent administrator account and delete the temporary one, as the banner says (Getting started with Docker (https://www.keycloak.org/getting-started/getting-started-docker)).

### A.3 Create (or choose) the realm

A realm is a separate set of users, clients and settings. Use your organisation's realm if you already have one: open it with the realm selector and go to A.4. Never put people in the `master` realm: it is for Keycloak's own administration.

1. Realm selector (top left) > **Create realm** (`https://<keycloak>/admin/master/console/#/master/add-realm`).
2. Leave **Resource file** empty. **Realm name**: for example `company`. **Enabled**: On. Click **Create**.
3. Keycloak opens the new realm (*Welcome to company*); the selector shows `company`. Every page from now on must show this realm in the selector.

> **Important:** The realm name is **case-sensitive** and appears in every Keycloak address (`/realms/company`). It is the value of the Gebo.ai attribute **realm**: `Company` and `company` are different realms. A wrong name makes the discovery document answer `{"error":"Realm does not exist"}`. Reference: Creating a realm (https://www.keycloak.org/docs/latest/server_admin/index.html).

### A.4 Create the client for Gebo.ai

A client is the registration of an application in the realm. Menu **Clients** (`https://<keycloak>/admin/master/console/#/company/clients`) > **Create client** (`https://<keycloak>/admin/master/console/#/company/clients/add-client`). The wizard has three pages. Reference: Creating an OpenID Connect client (https://www.keycloak.org/docs/latest/server_admin/index.html).

#### Page 1: General settings

1. **Client type**: `OpenID Connect`.
2. **Client ID**: for example `gebo-ai`. It is the identifier Gebo.ai sends and the value of the Gebo.ai field **Client ID**; Gebo.ai also accepts the tokens issued to it by default. Use lower case and no spaces: it must be typed identically in Gebo.ai.
3. **Name**: a readable name, for example `Gebo.ai`. **Description**: optional. **Always display in UI**: Off. Click **Next**.

#### Page 2: Capability config

| Setting | Value | Why |
| --- | --- | --- |
| **Client authentication** | **On** | Makes the client *confidential*: Keycloak gives it a secret and the Gebo.ai server proves its identity with it. Gebo.ai always sends a secret: there is no public-client option. Off would leave the client without a **Credentials** tab and the login fails with `invalid_client` (Confidential clients (https://www.keycloak.org/docs/latest/server_admin/index.html)). |
| **Authorization** | Off | Keycloak's fine-grained authorization services: not used by Gebo.ai. |
| **Standard flow** | **ticked** | The authorization code flow: the only flow Gebo.ai uses for the sign-in. |
| **Direct access grants** | unticked | Lets an application send the user's password directly to Keycloak. Gebo.ai never does it; Keycloak ticks it by default, so untick it. |
| **Implicit flow**, **Service accounts roles**, **OAuth 2.0 Device Authorization Grant**, **OIDC CIBA Grant** | unticked | Not used by Gebo.ai. |

4. Set the options as in the table and click **Next**.

#### Page 3: Login settings

| Setting | Recommended value | Why |
| --- | --- | --- |
| **Root URL** | empty (optional: the Gebo.ai address) | Only used to resolve relative addresses. If you fill it, Keycloak also copies it into **Admin URL**; Gebo.ai has no use for that one and you can clear it. |
| **Home URL** | optional, `<Gebo.ai address>/ui/chat` | The link Keycloak shows for the application (for example in the account console). |
| **Valid redirect URIs** | only `<Gebo.ai address>/login/oauth2/code/<Code>` | The address Keycloak may send the browser back to. You know the Code only after Part B: see below. |
| **Valid post logout redirect URIs** | empty | Gebo.ai does not use Keycloak's logout endpoint. (Console help: "A value of '+' or an empty field will use the list of valid redirect uris.") |
| **Web origins** | empty | The browser never calls Keycloak from a script in this flow. The "Referer urls" shown by Gebo.ai are not needed anywhere. |

5. **Valid redirect URIs**, first pass: you do not know the Gebo.ai Code yet. Leave the field empty, or enter the placeholder `http://localhost:12999/login/oauth2/code/pending`; you will replace it with the real address in Part C. If you already did Part B, enter the exact address now (as in the screenshot) and Part C is only a check.
6. Click **Save**. Keycloak opens the new client on its **Settings** tab.

> **Note:** The screenshot shows more than the recommended values: Root URL, Home URL, four redirect URIs (the Gebo.ai `/login/oauth2/code/<Code>` address plus `/ui/oauth2-land`, `/ui/chat` and `/`), a post logout redirect URI and a web origin. Those extra entries are **harmless**, but only the `/login/oauth2/code/<Code>` address is used by the sign-in. Enter only that one.
> Keycloak accepts simple wildcards in redirect URIs (console help: "Simple wildcards are allowed such as 'http://example.com/*'"). Avoid them in production: an exact address is safer.

### A.5 Check the client settings

The client page has the tabs **Settings**, **Keys**, **Credentials**, **Roles**, **Client scopes**, **Sessions** and **Advanced** and the switch **Enabled** at the top right (it must stay On). Its address contains Keycloak's internal id of the client (`<client-uuid>`), not the Client ID: `https://<keycloak>/admin/master/console/#/company/clients/<client-uuid>/settings`.

- **Access settings** holds **Root URL**, **Home URL**, **Valid redirect URIs** (button **Add valid redirect URIs**), **Valid post logout redirect URIs**, **Web origins** and **Admin URL**: you come back here in Part C.
- Section **Login settings** of the same tab: **Consent required** Off (if On, Keycloak asks each person once to allow Gebo.ai; it works too).
- Tab **Advanced**, **Proof Key for Code Exchange Code Challenge Method**: leave it empty (the default), or choose `S256` to make Keycloak require PKCE. Gebo.ai sends PKCE with the `S256` method, so both work; do not choose `plain`.
- Tab **Advanced**, OpenID Connect Compatibility Modes, **Use refresh tokens**: On (the default). Gebo.ai renews the session with the refresh token.

### A.6 Copy the client secret

1. Tab **Credentials** of the client (`https://<keycloak>/admin/master/console/#/company/clients/<client-uuid>/credentials`). The tab exists only when **Client authentication** is On.
2. **Client Authenticator**: keep **Client Id and Secret** (the default). Gebo.ai sends the Client ID and the secret with HTTP Basic authentication, which this authenticator accepts.
3. **Client Secret**: click the copy icon (or the eye icon to show it). This is the value of the Gebo.ai field **Secret key**. Paste it straight into Gebo.ai (Part B) or a password manager; never into e-mail or chat.

> **Warning: Regenerate** creates a new secret and the old one stops working **at once** (message *Client secret regenerated*): every sign-in fails until Gebo.ai has the new one. Regenerate only when you are ready to paste it in Gebo.ai > the configuration > **Modify** > **Secret key** > **Save** straight after.
> Keycloak secrets do not expire on their own, unless a client policy with secret rotation is configured (Realm settings > **Client policies**). Reference: Confidential client credentials (https://www.keycloak.org/docs/latest/server_admin/index.html).
> The **Registration access token** on the same tab is not used by Gebo.ai.

### A.7 Find the issuer: the value of serverUrl

This is the step that decides whether the login works. Do not type the Keycloak address from memory: read it from Keycloak.

1. Menu **Realm settings** (`https://<keycloak>/admin/master/console/#/company/realm-settings`), tab **General**. At the bottom, **Endpoints** > **OpenID Endpoint Configuration** opens the realm discovery document (`https://<keycloak>/realms/company/.well-known/openid-configuration`).
2. Read the first line, `"issuer"`. In the test installation it is `http://host.docker.internal:8081/realms/company`. The other endpoints listed (authorization, token, userinfo, jwks_uri...) all start with the same address.
3. **serverUrl** for Gebo.ai = the issuer **without** `/realms/<realm>`, with no trailing slash. Test installation: `http://host.docker.internal:8081`; production example: `https://sso.your-company.com`.

#### Where the issuer comes from

- Keycloak 26 publishes the address set by the server option **hostname**, environment variable `KC_HOSTNAME` (a full URL such as `https://sso.your-company.com`, or a host name) (Configuring the hostname (https://www.keycloak.org/server/hostname)).
- One realm can override it with **Frontend URL** (Realm settings > **General**). In the test, the realm `company` (Frontend URL empty) answered `http://host.docker.internal:8081/realms/company` whatever address was used to read it, while the `master` realm, whose Frontend URL was `http://localhost:8081`, answered `http://localhost:8081/realms/master`.
- Without `KC_HOSTNAME` (allowed only in development mode, `start-dev`) the issuer follows the address of each request: the browser and the Gebo.ai server then see **different** issuers if they use different addresses, and the login fails. Always set `KC_HOSTNAME` for a Keycloak used by Gebo.ai.

#### The address must be reachable by both

The same **serverUrl** is used by the browser (the sign-in page) and by the Gebo.ai server (token, keys, user information). So it must resolve and answer from both places:

| Situation | Works? | What to do |
| --- | --- | --- |
| Keycloak and Gebo.ai on servers with public or company DNS names | yes | `KC_HOSTNAME=https://sso.your-company.com`, serverUrl `https://sso.your-company.com`. |
| Keycloak on `http://localhost:8081`, Gebo.ai **in a Docker container** | **no** | Inside the container `localhost` is the container itself. Use a name or LAN address both reach (for example the host's LAN address, or `host.docker.internal` on Docker Desktop) and set `KC_HOSTNAME` to it. |
| Test installation of this guide: Keycloak in Docker on port 8081, Gebo.ai in Docker, browser on the same Windows computer | yes | `KC_HOSTNAME=http://host.docker.internal:8081`, serverUrl `http://host.docker.internal:8081`: on Docker Desktop that name is resolved by the containers and by the host. |
| Keycloak reached by users through a reverse proxy | yes | `KC_HOSTNAME` = the public HTTPS address, proxy headers enabled ("Keycloak deployment notes"). |

> **Tip:** Quick test from the Gebo.ai server (or its container host): `curl -s https://sso.your-company.com/realms/company/.well-known/openid-configuration` must answer the JSON with the same `issuer` the browser shows.

### A.8 Create the users

Skip this step for people who already exist in the realm (or come from LDAP / Active Directory: "Directory users and other identity providers"). Check only that each of them has an e-mail address.

1. Menu **Users** (`https://<keycloak>/admin/master/console/#/company/users`) > **Add user** (**Create new user** on an empty realm; address `https://<keycloak>/admin/master/console/#/company/users/add-user`).
2. **Username**: the login name, for example `jane.doe`. With **Match users by: Login name** it becomes the Gebo.ai username (in lower case).
3. **Email**: for example `jane.doe@example.com`. **Required for Gebo.ai in every mode.** With **Match users by: E-mail** it becomes the Gebo.ai username.
4. **Email verified**: On when you know the address is right (an administrator-managed address). Gebo.ai does not check this flag itself, but it trusts the e-mail: see the security note below.
5. **First name** and **Last name**: Gebo.ai shows them. **Required user actions**: as your policy wants (for example *Update Password*). Click **Create**.
6. Tab **Credentials** of the user > **Set password**. Enter **Password** and **Password confirmation**. **Temporary**: On makes the person choose a new password at the first sign-in (recommended for real people); Off keeps it (as in the test).
7. Click **Save**, then confirm *Set password?* with **Save password**.
8. Keycloak answers *The password has been set successfully.* and lists the **Password** credential.

Reference: Creating users (https://www.keycloak.org/docs/latest/server_admin/index.html).

> **Security: Give every user an e-mail address.** Gebo.ai identifies Keycloak people by their `email` claim; a person without one cannot sign in, even with **Match users by: Login name**.
> Realm settings > **Login** (`https://<keycloak>/admin/master/console/#/company/realm-settings/login`): turn **Verify email** On if users can change their own e-mail address, so that a new address must be confirmed before it is used (Verifying e-mail (https://www.keycloak.org/docs/latest/server_admin/index.html)). Gebo.ai matches invited people by the e-mail Keycloak sends.
> With **Login name** mode, consider **Edit username** Off on the same tab: Gebo.ai still recognises a renamed person by their permanent id, but the Gebo.ai username keeps the old name.

### A.9 Token and session lifetimes

Gebo.ai keeps the person signed in as long as Keycloak renews the tokens, so **the Keycloak lifetimes are the Gebo.ai session lifetimes**. The values of a new realm work well; change them only if your policy asks.

1. Realm settings > tab **Tokens** (`https://<keycloak>/admin/master/console/#/company/realm-settings/tokens`), section *Access tokens*: **Access Token Lifespan** 5 Minutes.
2. Realm settings > tab **Sessions** (`https://<keycloak>/admin/master/console/#/company/realm-settings/sessions`), section *SSO Session Settings*: **SSO Session Idle** 30 Minutes, **SSO Session Max** 10 Hours.

| Keycloak setting | Default | Effect in Gebo.ai |
| --- | --- | --- |
| **Access Token Lifespan** (Tokens) | 5 min | Gebo.ai asks Keycloak for a new token at about half its life while a Gebo.ai page is open (it checks every minute). Short values only mean more renewals. |
| **SSO Session Idle** (Sessions) | 30 min | How long the refresh token lives unused. While a Gebo.ai tab is open the session never goes idle; if every Gebo.ai tab stays closed longer than this, the person signs in again. |
| **SSO Session Max** (Sessions) | 10 h | Hard end of the Gebo.ai session. The Keycloak session ends at the same moment, so Keycloak asks for the password again. |
| **Client Session Idle** / **Client Session Max** | empty (follow the SSO values) | Can shorten the above for the `gebo-ai` client only (client > **Advanced** > Advanced settings). |
| User disabled, or sessions ended (Users > the user > **Sessions**, or menu **Sessions**) | - | The next renewal fails and the Gebo.ai session ends, within about one access-token life. |

Reference: Session and token timeouts (https://www.keycloak.org/docs/latest/server_admin/index.html).

### A.10 Client scopes and mappers

1. Tab **Client scopes** of the client (`https://<keycloak>/admin/master/console/#/company/clients/<client-uuid>/clientScopes`), sub-tab **Setup**. A new client already has the scopes Gebo.ai needs: `email` and `profile` with **Assigned type** **Default**, plus `acr` and `basic` (Default) and `address`, `microprofile-jwt`, `offline_access`, `organization`, `phone` (Optional).
2. Keep `email` and `profile` as **Default**: without the `email` scope Keycloak sends no e-mail and nobody can sign in. Nothing else to add.
3. The first line, `gebo-ai-dedicated` (*Dedicated scope and mappers for this client*), is where the optional **audience mapper** goes: see "Office plugins, Accepted audiences and the audience mapper". The web login does not need it.

References: Client scopes (https://www.keycloak.org/docs/latest/server_admin/index.html), Protocol mappers (https://www.keycloak.org/docs/latest/server_admin/index.html).

### A.11 HTTPS and Require SSL

- Realm settings > **General** > **Require SSL** (default **External requests**, visible in the A.7 screenshot): Keycloak accepts `http` only from `localhost` and private addresses; reached over `http` from a public address, the sign-in page answers *HTTPS required*.
- Keycloak itself accepts `http` redirect URIs, so a local test works over `http`. In production serve both Keycloak and Gebo.ai over HTTPS (Configuring TLS (https://www.keycloak.org/server/enabletls)).

## Part B. In Gebo.ai: add the login configuration

### B.1 Open the single sign-on section

1. Sign in to Gebo.ai as an administrator: `http://localhost:12999/ui/login`.
2. In the side menu click **Setup** (address `http://localhost:12999/ui/admin-setup`), then the tab **Security** ("Users & groups, single sign-on and administrative API keys").
3. Click the card **Single signon, oauth2 authentication**. The panel **Oauth2 security settings** lists the configurations already present, with the columns **Id**, **Provider name**, **Description**, **Users matched by** and **Users**.
4. Click **Oauth2 config** (the "+" button). The dialog *Insert new OAUTH2 Authentication/Integration infos* opens, with a *Security warning*: the client data are stored encrypted, and a wrong configuration can stop some users from signing in.
5. In **Provider** choose **Keycloak OIDC auth provider**.

### B.2 Fill in the fields

| Field | What to enter | Example |
| --- | --- | --- |
| **Description** | The text of the **button on the login page**: write what people recognise. Up to 120 characters. | `Company Keycloak` |
| **Code** | Read-only. Empty now; Gebo.ai creates it at **Save** as `<provider>-<random id>`. It is part of the redirect address. | `keycloak-a514baf2-...` |
| **Provider** | Chosen in B.1; cannot be changed after the first save. | Keycloak OIDC auth provider |
| **Configuration purpose** | **Authentication** (people sign in to Gebo.ai). *Integration client* is for connections of Gebo.ai to other systems and never appears on the login page. | **Authentication** |
| **Match users by** | **E-mail**: the Keycloak user's **Email** becomes the Gebo.ai username. **Login name**: the Keycloak **Username** (`preferred_username`) becomes the Gebo.ai username. In both modes every Keycloak user needs an e-mail address. | **E-mail** |
| **Accepted audiences** | Leave **empty**: Gebo.ai then accepts only tokens issued to the Client ID below. Fill it only to also accept other applications of the same provider (for example the office plugins): enter **their client ids together with this Client ID**, separated by commas. | empty |
| **Client ID** * | The **Client ID** of the Keycloak client (A.4), exactly, case included. | `gebo-ai` |
| **Secret key** * | The **Client Secret** of the client's **Credentials** tab (A.6). Paste it exactly, with no spaces or line breaks before or after. | the secret |
| **realm** | The realm name exactly as in its URL, case-sensitive (A.3). Help text: "Keycloak realm name, as in the realm's own URL". | `company` |
| **serverUrl** | The `issuer` of the realm discovery document **without** `/realms/<realm>`, no trailing slash (A.7). Users' browsers **and** the Gebo.ai server must reach it. Help text: "Keycloak base URL, without a trailing slash, for example https://sso.example.com". | `https://sso.your-company.com` |

From these two attributes Gebo.ai derives every Keycloak address: nothing else to type.

| Keycloak address | Built by Gebo.ai as |
| --- | --- |
| Issuer (compared with every token) | `<serverUrl>/realms/<realm>` |
| Authorization (sign-in page) | `<serverUrl>/realms/<realm>/protocol/openid-connect/auth` |
| Token | `<serverUrl>/realms/<realm>/protocol/openid-connect/token` |
| User information | `<serverUrl>/realms/<realm>/protocol/openid-connect/userinfo` |
| Keys (JWKS) | `<serverUrl>/realms/<realm>/protocol/openid-connect/certs` |
| Introspection | `<serverUrl>/realms/<realm>/protocol/openid-connect/token/introspect` |

They are the same addresses the discovery document lists (A.7). Gebo.ai configures no revocation address for Keycloak on purpose: a revocation at Keycloak would end every session of the person with the client.

> **Note:** Under **Oauth2 provider custom attributes** each field is labelled with its technical name (for example `realm`, `serverUrl`, `tenantId`); the line under it explains it. Every custom attribute is required.

### B.3 Save

1. Click **Save** (it is active once the required fields are filled). The configuration appears in the list with its **Id** (the Code).
2. The configuration is active at once, with no restart: the login page shows its button the next time it is opened. Do not test it yet: the provider does not know the redirect address until Part C.

### B.4 Copy the redirect URL

1. In the list click **Modify** on the row. The dialog *Editing OAUTH2 Authentication/Integration infos* now shows two boxes at the top: **Redirect urls to enable on oauth2 provider** and **Referer urls to enable on oauth2 provider**.
2. Copy the line that ends with `/login/oauth2/code/<Code>`, for example `http://localhost:12999/login/oauth2/code/keycloak-a514baf2-d4b0-457b-8165-bf02b4d54a8e`. **This is the only address the provider needs.**
3. Click **Cancel**.

> **Important:** The other lines (`/ui/oauth2-land`, `/ui/chat`, `/` and the two referer URLs) are pages of Gebo.ai itself: the sign-in never sends them to the provider. Registering them does no harm, but it is not needed, and some providers refuse them.
> The addresses are built from the address **you** used to open Gebo.ai. Open the dialog from the address the users use (the public HTTPS name), or replace the host by hand. If Gebo.ai runs on the standard port (no `:port` in the address), the dialog may show a stray colon, `https://gebo.your-company.com:/login/...`: remove the `:` before `/login`.
> The Code changes if the configuration is deleted and created again: then the provider needs the new address.

## Part C. In Keycloak: register the redirect URL

Gebo.ai now has a Code, so the redirect address is known (B.4), for example `http://localhost:12999/login/oauth2/code/keycloak-a514baf2-d4b0-457b-8165-bf02b4d54a8e`.

1. In the Keycloak console, realm `company`: **Clients** > click **gebo-ai** > tab **Settings** (`https://<keycloak>/admin/master/console/#/company/clients/<client-uuid>/settings`), section **Access settings** (or **Jump to section** > **Access settings**).
2. In **Valid redirect URIs** replace the placeholder (`.../login/oauth2/code/pending`) with the address copied from Gebo.ai, or click **Add valid redirect URIs** and paste it into the new line. Remove the placeholder line with its minus icon.
3. Click **Save** at the bottom of the page. The change is effective at once.

### Keycloak's rules for the redirect address

- **Exact match.** Keycloak compares the address Gebo.ai sends with the list: scheme (`http`/`https`), host name, port and path must be identical. A trailing slash or a different port is a different address.
- Remove the stray colon if the Gebo.ai dialog shows one (`https://gebo.your-company.com:/login/...` must be registered as `https://gebo.your-company.com/login/...`).
- Gebo.ai builds the address from the address the person used to open Gebo.ai. If people reach Gebo.ai under two names (for example a short name and the full name), register the address for each, or let everyone use one name.
- `http` addresses are accepted by Keycloak (also for names other than `localhost`); the realm's **Require SSL** still applies to the Keycloak pages themselves (A.11).
- A configuration deleted and created again in Gebo.ai has a **new Code**: update the address here.
- To see the address Gebo.ai really sends, click the Gebo.ai button and look at the browser address bar on the Keycloak page: the parameter `redirect_uri=` holds it (URL-encoded). If Keycloak shows *Invalid parameter: redirect_uri*, that is the address to register.

## Part D. Invite the users and test the login

### D.1 Invite a person (create the Gebo.ai user)

With the default login policy, a person can sign in only if a Gebo.ai user bound to this configuration already exists. The administrator creates it once; the first login completes it.

1. Side menu **Admin** (`http://localhost:12999/ui/admin`) > tab **Users and groups** > **new user**.
2. **Authentication provider**: choose **Keycloak OIDC auth provider**. The field **Login configuration** appears: choose the configuration of Part B (its description and Code).
3. **Username**: with **Match users by: E-mail**, the Keycloak **Email** of the person (for example `jane.doe@example.com`); with **Login name**, the Keycloak **Username** (for example `jane.doe`). The line under the field reminds which one the configuration expects.
4. **First name** and **Surname** (required), **E-mail** (optional: the sign-in writes the provider's one), **User roles**: at least **USER**; add **ADMIN** for administrators. No password is asked for single sign-on users.
5. Click **Insert**.

> **Tip:** Usernames are stored in lower case and cannot be changed later. Groups and roles are not read from the provider: add the person to Gebo.ai groups (Admin > Users and groups > groups) to give access to knowledge bases.

### D.2 Test the login

1. Open a **private (incognito) browser window**, so that your administrator session does not interfere, and go to `http://localhost:12999/ui/login`. Under **Login using provider** there is a button with the Description of Part B.
2. Click the button. The browser goes to the provider's sign-in page (*Sign in to your account*, with **Username or email** and **Password**; the address starts with `<serverUrl>/realms/company/protocol/openid-connect/auth`).
3. Sign in as the invited person. Keycloak asks no consent unless **Consent required** is On on the client (then once per person); with a **Temporary** password it first asks for a new one; with a pending *Verify Email* action it asks to confirm the address. The browser comes back to Gebo.ai (`/ui/oauth2-land`, then the chat). The person's e-mail appears at the top of the side menu.
4. In Admin > Users and groups open the user again: **Permanent id at the provider** is now filled. Gebo.ai recognises the person by this id from now on, even if the e-mail changes at the provider. **Clear** lets the person in again if the provider gives them a new id (account recreated).

### D.3 A person who was not invited

A person the provider accepts but Gebo.ai does not know comes back to the login page with this notice:

| Notice | Meaning |
| --- | --- |
| *Access refused* "Your identity provider recognised you, but this Gebo.ai installation did not accept the login. Ask an administrator to add your account, with the e-mail address or the login name the provider knows you by." | Any refusal during the sign-in: person not invited, user disabled, username different from the provider value, user bound to another provider or configuration, missing e-mail, token check failed. The exact reason is in the logs (E.3). |
| *Login refused* "The identity provider issued no token this installation can verify for the user: the login configuration <Code> has to be checked..." | The provider accepted, but Gebo.ai can verify none of its tokens: Accepted audiences, issuer or keys (E.1). |
| *Wrong login status* "Too slow scripting or network" | More than 10 minutes between the click and the return (slow multi-factor step). Click the button again. |
| *Session expired* | The session ended (provider lifetimes, D.4). Sign in again. |

To let everybody the provider accepts in without inviting them, an operator sets `ai.gebo.security.loginPolicy: TRUST_EVERY_OAUTH_IDENTITY` in `application.yml` (environment variable `AI_GEBO_SECURITY_LOGINPOLICY`) and restarts Gebo.ai. The users created this way get the **USER** role only. Restrict who can sign in at the provider first: with Keycloak, everybody with an enabled account in the realm can sign in, so use a realm that holds only the people allowed, and turn off the **Enabled** switch of the Keycloak users who must not enter.

### D.4 Sessions and logout

- After the sign-in the browser holds the **provider's token**; Gebo.ai renews it with the provider's refresh token shortly before it expires. So the session lasts as long as the provider allows: with the Keycloak defaults, a closed Gebo.ai tab keeps the session for 30 minutes (**SSO Session Idle**) and every session ends after 10 hours (**SSO Session Max**) (A.9).
- A person disabled at the provider, or whose provider session ended, loses the Gebo.ai session at the next renewal (within minutes).
- **Logout** in Gebo.ai ends the Gebo.ai session only. The person stays signed in at the provider: the next click on the button may sign them in without asking the password again. Gebo.ai does not call Keycloak's logout or revocation. To end the Keycloak session too, the person signs out in the Keycloak account console (`https://<keycloak>/realms/<realm>/account`), or an administrator ends it in Keycloak (Users > the user > **Sessions**).
- Several devices or browsers are separate sessions. An administrator can revoke sessions in Admin > Users and groups.

### D.5 The first login seen from Keycloak

1. On the Keycloak page the person types the Keycloak **Username or email** and the password, then clicks **Sign In**.
2. Keycloak side check: **Clients** > **gebo-ai** > tab **Sessions** (or **Users** > the user > tab **Sessions**) lists the new session.
3. After **Logout** in Gebo.ai the Keycloak session is still listed: a new click on the Gebo.ai button may sign the person in without the password. This is expected (D.4).

> **Tip:** In Admin > Users and groups > **new user**, the **Authentication provider** list offers only the providers that already have a configuration (plus *Jwt local auth*). If **Keycloak OIDC auth provider** is missing, the configuration of Part B was not saved.

## Part E. Troubleshooting

### E.1 Messages of Keycloak

Keycloak shows its errors on its own page (*We are sorry...* followed by the message) or returns them to Gebo.ai, which writes them in its log. The messages quoted below were produced by Keycloak 26.0.8.

| Symptom or message | Cause | Fix |
| --- | --- | --- |
| Keycloak page *We are sorry...* **"Invalid parameter: redirect_uri"** right after the click on the Gebo.ai button | **Valid redirect URIs** does not contain the exact address Gebo.ai sent: other Code (configuration recreated), `http`/`https`, port, stray `:`, Gebo.ai behind a proxy that hides its public address. | Copy the `/login/oauth2/code/<Code>` address again from Gebo.ai **Modify** into Valid redirect URIs (Part C); the address really sent is the `redirect_uri=` parameter in the browser address bar. Proxy: E.2. (OIDC clients (https://www.keycloak.org/docs/latest/server_admin/index.html)) |
| Keycloak page *We are sorry...* **"Client not found."** | The Client ID in Gebo.ai differs from Keycloak's (case, spaces), the client is in another realm, or the client is disabled. | Correct the **Client ID** or the **realm** in Gebo.ai; turn the client's **Enabled** switch On. |
| Gebo.ai *Access refused*; Gebo.ai log: token request failed with `invalid_client` / **"Invalid client or Invalid client credentials"** | Wrong or regenerated secret; **Client authentication** Off (public client). | Copy the current **Client Secret** (A.6) into Gebo.ai > **Modify** > **Secret key** > **Save**; Client authentication On. (Client credentials (https://www.keycloak.org/docs/latest/server_admin/index.html)) |
| Gebo.ai *Access refused*; log mentions `invalid_id_token` and `iss` (issuer). Keycloak shows no error | Issuer mismatch: `serverUrl/realms/realm` differs from the discovery `issuer` (`KC_HOSTNAME`, realm **Frontend URL**, trailing slash, `http` vs `https`, realm name case). | Set **serverUrl** from the discovery `issuer` (A.7); set `KC_HOSTNAME` so that the issuer does not change with the address used. (Hostname (https://www.keycloak.org/server/hostname)) |
| Gebo.ai log: connection refused, unknown host, or PKIX / "unable to find valid certification path" when exchanging the code | **serverUrl** not reachable from the Gebo.ai server (for example `localhost` inside a container), or Keycloak's certificate signed by an internal CA. | Use an address both the browsers and the Gebo.ai server reach (A.7); trust store (E.2). |
| Discovery address answers `{"error":"Realm does not exist"}` | Wrong realm name or case. | Use the realm name exactly as in its URL (A.3). |
| Gebo.ai *Access refused* after a successful Keycloak sign-in, the user exists in Gebo.ai | The Gebo.ai Username is not the Keycloak e-mail (E-mail mode) or username (Login name mode); user bound to another provider or configuration; user disabled. | Fix the Gebo.ai user (D.1); read the `reason` in `logs/security-log.jsonl` (E.3). |
| Server error at the end of the sign-in, for one Keycloak user | The Keycloak user has no e-mail address, or the `email` client scope was removed from the client. | Give the user an e-mail (A.8); keep the `email` scope **Default** (A.10). |
| Gebo.ai *Login refused ... (issuer, keys, accepted audiences, user matching)* | **Accepted audiences** filled without the Client ID. | Empty it, or list the Client ID too ("Office plugins, Accepted audiences and the audience mapper"). |
| Keycloak page **"HTTPS required"** | Realm **Require SSL** = External requests and Keycloak reached over `http` from a public address. | Serve Keycloak over HTTPS (TLS (https://www.keycloak.org/server/enabletls), reverse proxy (https://www.keycloak.org/server/reverseproxy)). |
| Keycloak error page about the code challenge (PKCE) | The client's **Proof Key for Code Exchange Code Challenge Method** (Advanced) is set to a method other than `S256`. | Set it to `S256` or leave it empty: Gebo.ai sends PKCE with `S256` (A.5). |
| The Gebo.ai session ends after 30 minutes with every tab closed, or after 10 hours | **SSO Session Idle** / **SSO Session Max**. | Expected; adjust in Realm settings > **Sessions** (A.9, timeouts (https://www.keycloak.org/docs/latest/server_admin/index.html)). |
| The session ends at once, renewals fail: Gebo.ai log `invalid_grant` **"Session not active"** | The person's Keycloak sessions were ended (administrator sign-out, password reset with sign-out) or the user was disabled. | Expected; sign in again. |
| Gebo.ai log `invalid_grant` **"Code not valid"** | The one-time code was used twice or expired (back button, double click, very slow return), or the clocks differ. | Click the Gebo.ai button again; synchronise the clocks (NTP). |
| Keycloak page **"Invalid username or password."** | Wrong Keycloak credentials, or the account locked by brute-force detection. | Check the password (user > **Credentials** > **Reset password**) and the realm's brute-force settings (Realm settings > **Security defenses**). |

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
- Keycloak accepts `http` redirect addresses, but its realm setting **Require SSL** (default *External requests*) refuses `http` sign-ins from public addresses (*HTTPS required*). In production serve Gebo.ai and Keycloak over HTTPS on their public names and register the HTTPS redirect address.
- The sign-in must start and end on the same host name, from the same client IP, with cookies allowed.

#### Provider with an internal certificate authority

Gebo.ai's server calls the provider directly (token, keys, user info). If the provider's certificate is signed by an internal CA, give Gebo.ai a trust store containing the standard CAs plus yours, with the Java options `-Djavax.net.ssl.trustStore=<file> -Djavax.net.ssl.trustStorePassword=<password>`. In the Docker image the Java options are in `JAVA_TOOL_OPTIONS`: setting it replaces the whole value, so repeat the options already there. The image has no shell or keytool: build the trust store on another machine and mount it.

#### Clock

Token times are checked with 60 seconds of tolerance: keep Gebo.ai and the provider synchronised with NTP.

### E.3 Logs

- Application log: Docker `docker logs --tail 300 gebo-monolith-gebo.ai-1`; jar installation `logs/ai.gebo.monolithic.app.log` in the Gebo.ai home folder. A failed sign-in writes `WARN ... OAuth2 login failure` with the exception.
- Security audit log `logs/security-log.jsonl` (Gebo.ai home folder): one event per refused sign-in with a `reason`: `unknownIdentity` (not invited), `noUsernameClaim` (no e-mail or login name from the provider), `userDisabled`, `authProviderMismatch`, `otherLoginConfiguration`, `permanentIdMismatch`, `ambiguousPermanentId`, `notALoginConfiguration`.
- More detail: raise `logging.level.ai.gebo.security` and `logging.level.org.springframework.security` to DEBUG (environment variables `LOGGING_LEVEL_AI_GEBO_SECURITY=DEBUG`, `LOGGING_LEVEL_ORG_SPRINGFRAMEWORK_SECURITY=DEBUG`). Secrets are not written to the logs; tokens may be, at TRACE: never share TRACE logs.

Keycloak: its server log, and menu **Events** once **Save events** is on (Realm settings > **Events**): failed logins with their code, e.g. `error=invalid_redirect_uri`.

### E.4 Alternative: declare the configuration in application.yml

An operator can declare the configuration in the Gebo.ai configuration file instead of the Setup screen. Advantage: the registration id is chosen, so the redirect address is known before anything is saved (no two-pass flow). The configuration is then read-only in the screen, and a change needs a restart. Protect the file: it holds the secret (or use the environment variable `AI_GEBO_SECURITY_OAUTH2CONFIGS_0_CLIENT_SECRET`).

```
ai:
  gebo:
    security:
      oauth2configs:
        - registrationId: keycloak-company      # fixed id: redirect URI known in advance
          description: Company Keycloak
          provider: keycloak
          configurationType: AUTHENTICATION
          userMatching: EMAIL                   # or LOGIN_NAME
          client:
            clientId: gebo-ai
            secret: <client secret>
            customAttributes:
              serverUrl: https://sso.your-company.com
              realm: company
          resourceServerAudiences: []           # empty = only the tokens of gebo-ai
```

Redirect address to register at the provider for this example: `https://<gebo.ai address>/login/oauth2/code/keycloak-company`.

## Office plugins, Accepted audiences and the audience mapper

The web login needs none of this: leave **Accepted audiences** empty. Read on if other applications (for example the Gebo.ai office plugins, each registered as its own Keycloak client) call Gebo.ai with Keycloak tokens, or if you want a stricter token check.

### How Gebo.ai checks a Keycloak token

| Accepted audiences | Tokens accepted |
| --- | --- |
| empty (default) | Tokens issued to the configuration's **Client ID**: `gebo-ai` named as the token's audience (`aud`) or as the application that requested it (`azp`). Keycloak's access tokens carry `azp = gebo-ai`, so the web login passes. |
| `gebo-ai, office-plugin` | Tokens of either client. The list **replaces** the Client ID, so always include `gebo-ai`. (Tried: a token of a second client is refused with the field empty and accepted once both ids are listed.) |
| `office-plugin` alone | **Wrong**: the web login's own token is no longer accepted and every browser login ends with *Login refused*. |
| an audience given by a mapper (below) | Tokens that carry that value in `aud` (or `azp`). Each client whose tokens must be accepted gets the mapper. |

### The audience mapper (stricter option)

An audience mapper adds a value to the `aud` claim of the tokens of a client. Instead of listing every client id in Gebo.ai, you make the tokens say explicitly that they are meant for Gebo.ai. References: Audience support (https://www.keycloak.org/docs/latest/server_admin/index.html), hardcoded audience (https://www.keycloak.org/docs/latest/server_admin/index.html).

1. Clients > **gebo-ai** (or the client of the plugin) > tab **Client scopes** > click **gebo-ai-dedicated** (`https://<keycloak>/admin/master/console/#/company/clients/<client-uuid>/clientScopes/dedicated`). A new client shows *No mappers*.
2. Click **Configure a new mapper** (or, when mappers exist, **Add mapper** > **By configuration**). In the list *Configure a new mapper* choose **Audience** ("Add specified audience to the audience (aud) field of token").
3. Fill the form **Add mapper**:
  4. **Name**: for example `gebo-ai-audience`.
  5. **Included Client Audience**: `gebo-ai` (the Gebo.ai client), or leave it empty and type a value of your own in **Included Custom Audience** (for example `gebo-ai-api`).
  6. **Add to access token**: **On** (Gebo.ai checks Keycloak's access token). **Add to ID token** and **Add to lightweight access token**: Off. **Add to token introspection**: On (the default).
7. Click **Save**.
8. Back on the dedicated scope the mapper is listed (Category *Token mapper*, Type *Audience*).
9. In Gebo.ai > the configuration > **Modify** > **Accepted audiences** enter the audience the mapper adds: `gebo-ai` with **Included Client Audience** `gebo-ai`, or your custom value (for example `gebo-ai-api`). If the `gebo-ai` client itself has no such mapper, add `gebo-ai` too (`gebo-ai-api, gebo-ai`), otherwise the web login is refused. **Save**.

> **Note:** Each office plugin client also needs its own client id among the accepted audiences of the Gebo.ai login configuration (or the mapper on its client): otherwise the plugin's calls to Gebo.ai are refused.

## Keycloak deployment notes

### Hostname, proxy and HTTPS

| Keycloak option (environment variable) | Value | Why |
| --- | --- | --- |
| `KC_HOSTNAME` | `https://sso.your-company.com` | Fixes the public address, hence the issuer that Gebo.ai's **serverUrl** must match (Hostname (https://www.keycloak.org/server/hostname)). |
| `KC_PROXY_HEADERS` | `xforwarded` or `forwarded` | Behind a reverse proxy: Keycloak trusts the proxy's forwarded headers (Reverse proxy (https://www.keycloak.org/server/reverseproxy)). |
| `KC_HTTP_ENABLED` | `true` | When TLS ends at the proxy and the proxy talks `http` to Keycloak. |
| `KC_BOOTSTRAP_ADMIN_USERNAME`, `KC_BOOTSTRAP_ADMIN_PASSWORD` | first start only | Create the temporary administrator of the banner (A.2). Replace it with a permanent one. |

- Expose through the proxy only the paths Keycloak lists for public access (`/realms/`, `/resources/`), and `/admin/` only for administrators (Reverse proxy (https://www.keycloak.org/server/reverseproxy)).
- `start-dev` (development mode) is for tests only: it allows running without `KC_HOSTNAME`, which makes the issuer change with each address. Production runs `start`, with `KC_HOSTNAME`, HTTPS and the database settings of your installation (see the Keycloak server guides).
- If Gebo.ai runs behind a reverse proxy too, its own forwarded-headers setting is described in E.2 (a Keycloak and a Gebo.ai both behind proxies were not tried together).

Example of the Keycloak part of a Docker Compose file for production (add your database settings):

```
services:
  keycloak:
    image: quay.io/keycloak/keycloak:26.0
    command: start
    environment:
      KC_HOSTNAME: https://sso.your-company.com    # public address = issuer host
      KC_PROXY_HEADERS: xforwarded                 # trust the proxy's X-Forwarded-* headers
      KC_HTTP_ENABLED: "true"                      # TLS ends at the proxy
      KC_BOOTSTRAP_ADMIN_USERNAME: admin           # temporary administrator, first start
      KC_BOOTSTRAP_ADMIN_PASSWORD: <temporary password>
```

The test installation of this guide ran `start-dev` on port 8081 with `KC_HOSTNAME=http://host.docker.internal:8081`, next to the Gebo.ai Docker stack on the same computer (A.7).

## Directory users and other identity providers

### LDAP and Active Directory (user federation)

Keycloak can read its users from a directory: **User federation** (`https://<keycloak>/admin/master/console/#/company/user-federation`) > **Add Ldap providers**. Nothing changes on the Gebo.ai side, but Gebo.ai needs an e-mail for each person:

- Keep the `email` LDAP mapper (attribute `mail`) and make sure the directory users have it.
- The username mapper (`uid`, `sAMAccountName` or `userPrincipalName`) gives the Keycloak username, used by **Match users by: Login name**.
- References: User storage federation (https://www.keycloak.org/docs/latest/server_admin/index.html), LDAP mappers (https://www.keycloak.org/docs/latest/server_admin/index.html). This setup is documented by Keycloak; it was not tried with Gebo.ai for this guide.

### Identity brokering

Keycloak can delegate the sign-in to another provider: **Identity providers** (`https://<keycloak>/admin/master/console/#/company/identity-providers`), for example Google, Microsoft, another OpenID Connect provider or SAML. Gebo.ai still talks only to Keycloak:

- The permanent id Gebo.ai records is the id of the **Keycloak** user, created at the first broker login; the e-mail is the one Keycloak imported from the upstream provider.
- It is a way to put a SAML-only provider, or several upstream providers, behind one Gebo.ai configuration.
- References: Identity brokering (https://www.keycloak.org/docs/latest/server_admin/index.html), first login flow (https://www.keycloak.org/docs/latest/server_admin/index.html). Not tried with Gebo.ai for this guide.

## URL references

Every Keycloak address used in this guide, written out in full. `https://<keycloak>` is your Keycloak public address (the issuer without `/realms/<realm>`), `<realm>` the realm name (case-sensitive), `<client-uuid>` and `<user-uuid>` Keycloak's internal ids, visible in the address bar after opening the client or the user (they are not the Client ID). The console links are for an administrator of the `master` realm; a realm administrator replaces `/admin/master/console/` with `/admin/<realm>/console/`. Console addresses were checked on Keycloak 26.0.8.

### Pages of Keycloak

| Page | Address | How to get there |
| --- | --- | --- |
| Admin console entry | `https://<keycloak>/admin/`<br>redirects to the master console | - |
| Sign in to the console (master realm) | `https://<keycloak>/admin/master/console/` | - |
| Console of one realm (realm administrator) | `https://<keycloak>/admin/<realm>/console/` | - |
| Create realm | `https://<keycloak>/admin/master/console/#/master/add-realm` | realm selector > **Create realm** |
| Realm home | `https://<keycloak>/admin/master/console/#/<realm>` | realm selector > the realm |
| Clients list | `https://<keycloak>/admin/master/console/#/<realm>/clients` | Manage > **Clients** |
| Create client | `https://<keycloak>/admin/master/console/#/<realm>/clients/add-client` | Clients > **Create client** |
| Client settings (redirect URIs) | `https://<keycloak>/admin/master/console/#/<realm>/clients/<client-uuid>/settings` | Clients > the Client ID > **Settings** |
| Client credentials (secret) | `https://<keycloak>/admin/master/console/#/<realm>/clients/<client-uuid>/credentials` | ... > **Credentials** (Client authentication On) |
| Client scopes of the client | `https://<keycloak>/admin/master/console/#/<realm>/clients/<client-uuid>/clientScopes` | ... > **Client scopes** |
| Dedicated scope (mappers) | `https://<keycloak>/admin/master/console/#/<realm>/clients/<client-uuid>/clientScopes/dedicated` | ... > Client scopes > `<clientId>-dedicated` |
| Client advanced (PKCE, refresh tokens) | `https://<keycloak>/admin/master/console/#/<realm>/clients/<client-uuid>/advanced` | ... > **Advanced** |
| Client sessions | `https://<keycloak>/admin/master/console/#/<realm>/clients/<client-uuid>/sessions` | ... > **Sessions** |
| Users list | `https://<keycloak>/admin/master/console/#/<realm>/users` | Manage > **Users** |
| Add user | `https://<keycloak>/admin/master/console/#/<realm>/users/add-user` | Users > **Add user** (**Create new user** on an empty realm) |
| User details | `https://<keycloak>/admin/master/console/#/<realm>/users/<user-uuid>/settings` | Users > the username > **Details** |
| User password | `https://<keycloak>/admin/master/console/#/<realm>/users/<user-uuid>/credentials` | ... > **Credentials** |
| Realm settings, General (Frontend URL, Require SSL, Endpoints) | `https://<keycloak>/admin/master/console/#/<realm>/realm-settings` | Configure > **Realm settings** > **General** |
| Realm settings, Login (Verify email, Edit username) | `https://<keycloak>/admin/master/console/#/<realm>/realm-settings/login` | ... > **Login** |
| Realm settings, Sessions (SSO Session Idle / Max) | `https://<keycloak>/admin/master/console/#/<realm>/realm-settings/sessions` | ... > **Sessions** |
| Realm settings, Tokens (Access Token Lifespan) | `https://<keycloak>/admin/master/console/#/<realm>/realm-settings/tokens` | ... > **Tokens** |
| Realm client scopes | `https://<keycloak>/admin/master/console/#/<realm>/client-scopes` | Manage > **Client scopes** |
| Sessions of the realm | `https://<keycloak>/admin/master/console/#/<realm>/sessions` | Manage > **Sessions** |
| Events (login errors) | `https://<keycloak>/admin/master/console/#/<realm>/events`<br>enable Save events in Realm settings > Events first | Manage > **Events** |
| User federation (LDAP / AD) | `https://<keycloak>/admin/master/console/#/<realm>/user-federation` | Configure > **User federation** |
| Identity providers (brokering) | `https://<keycloak>/admin/master/console/#/<realm>/identity-providers` | Configure > **Identity providers** |
| Discovery document (issuer) | `https://<keycloak>/realms/<realm>/.well-known/openid-configuration` | Realm settings > General > Endpoints > **OpenID Endpoint Configuration** |
| Authorization endpoint (sign-in page) | `https://<keycloak>/realms/<realm>/protocol/openid-connect/auth` | opened by the Gebo.ai button |
| Token endpoint | `https://<keycloak>/realms/<realm>/protocol/openid-connect/token` | called by the Gebo.ai server |
| User info endpoint | `https://<keycloak>/realms/<realm>/protocol/openid-connect/userinfo` | called by the Gebo.ai server |
| Keys (JWKS) | `https://<keycloak>/realms/<realm>/protocol/openid-connect/certs` | called by the Gebo.ai server |
| Introspection endpoint | `https://<keycloak>/realms/<realm>/protocol/openid-connect/token/introspect` | derived by Gebo.ai |
| Logout endpoint | `https://<keycloak>/realms/<realm>/protocol/openid-connect/logout`<br>not called by Gebo.ai | discovery `end_session_endpoint` |
| Revocation endpoint | `https://<keycloak>/realms/<realm>/protocol/openid-connect/revoke`<br>not called by Gebo.ai (it would end every session of the person) | discovery `revocation_endpoint` |
| Account console (end users) | `https://<keycloak>/realms/<realm>/account`<br>profile, e-mail, sessions, sign out of Keycloak | - |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Getting started: Keycloak on Docker | https://www.keycloak.org/getting-started/getting-started-docker | console, temporary administrator |
| Server Administration Guide (home) | https://www.keycloak.org/docs/latest/server_admin/index.html | all console settings |
| Creating a realm | https://www.keycloak.org/docs/latest/server_admin/index.html#proc-creating-a-realm_server_administration_guide (https://www.keycloak.org/docs/latest/server_admin/index.html) | A.3 |
| Creating an OpenID Connect client | https://www.keycloak.org/docs/latest/server_admin/index.html#proc-creating-oidc-client_server_administration_guide (https://www.keycloak.org/docs/latest/server_admin/index.html) | A.4, Part C |
| Confidential clients | https://www.keycloak.org/docs/latest/server_admin/index.html#_confidential-clients (https://www.keycloak.org/docs/latest/server_admin/index.html) | Client authentication On |
| Confidential client credentials | https://www.keycloak.org/docs/latest/server_admin/index.html#_client-credentials (https://www.keycloak.org/docs/latest/server_admin/index.html) | A.6, secret and Regenerate |
| Creating users | https://www.keycloak.org/docs/latest/server_admin/index.html#proc-creating-user_server_administration_guide (https://www.keycloak.org/docs/latest/server_admin/index.html) | A.8 |
| Verifying e-mail | https://www.keycloak.org/docs/latest/server_admin/index.html#proc-verify-user-email_server_administration_guide (https://www.keycloak.org/docs/latest/server_admin/index.html) | A.8, Verify email |
| Session and token timeouts | https://www.keycloak.org/docs/latest/server_admin/index.html#_timeouts (https://www.keycloak.org/docs/latest/server_admin/index.html) | A.9 |
| Client scopes | https://www.keycloak.org/docs/latest/server_admin/index.html#_client_scopes (https://www.keycloak.org/docs/latest/server_admin/index.html) | A.10 |
| Protocol mappers | https://www.keycloak.org/docs/latest/server_admin/index.html#_protocol-mappers (https://www.keycloak.org/docs/latest/server_admin/index.html) | A.10, audience mapper |
| Audience support | https://www.keycloak.org/docs/latest/server_admin/index.html#audience-support (https://www.keycloak.org/docs/latest/server_admin/index.html) | audience mapper |
| Hardcoded audience | https://www.keycloak.org/docs/latest/server_admin/index.html#_audience_hardcoded (https://www.keycloak.org/docs/latest/server_admin/index.html) | Included Custom Audience |
| Configuring the hostname | https://www.keycloak.org/server/hostname | A.7, KC_HOSTNAME and the issuer |
| Configuring a reverse proxy | https://www.keycloak.org/server/reverseproxy | KC_PROXY_HEADERS, exposed paths |
| Configuring TLS | https://www.keycloak.org/server/enabletls | HTTPS, Require SSL |
| User storage federation (LDAP / AD) | https://www.keycloak.org/docs/latest/server_admin/index.html#_user-storage-federation (https://www.keycloak.org/docs/latest/server_admin/index.html) | directory users |
| LDAP mappers | https://www.keycloak.org/docs/latest/server_admin/index.html#_ldap_mappers (https://www.keycloak.org/docs/latest/server_admin/index.html) | e-mail and username from the directory |
| Identity brokering | https://www.keycloak.org/docs/latest/server_admin/index.html#_identity_broker (https://www.keycloak.org/docs/latest/server_admin/index.html) | other identity providers |
| First login flow of brokered users | https://www.keycloak.org/docs/latest/server_admin/index.html#_identity_broker_first_login (https://www.keycloak.org/docs/latest/server_admin/index.html) | identity brokering |

Every Keycloak picture of this guide is a screenshot of a Keycloak 26.0.8 test installation (admin console and sign-in page), taken on 2026-12-18 with example values only.

### Gebo.ai addresses used with Keycloak

| Page | Address | Note |
| --- | --- | --- |
| Login page | `http://localhost:12999/ui/login` | the button **Company Keycloak** under *Login using provider* |
| Setup | `http://localhost:12999/ui/admin-setup` | Security > Single signon, oauth2 authentication |
| Admin (users) | `http://localhost:12999/ui/admin` | tab Users and groups |
| Redirect address to register in Keycloak | `<Gebo.ai address>/login/oauth2/code/<Code>` | the only one needed (B.4, Part C) |
| Login page after a refusal | `http://localhost:12999/ui/login?ssoRefused=true` | *Access refused* (D.3) |
