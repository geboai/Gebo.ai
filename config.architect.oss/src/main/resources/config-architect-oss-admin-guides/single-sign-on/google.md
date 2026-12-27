# Gebo.ai: Google single sign-on guide

Let people sign in to Gebo.ai with their Google account (Sign in with Google, OpenID Connect)

The guide writes http://localhost:12999 as the address of Gebo.ai, the one of a local installation: use the address of this installation in its place.

## How to use this guide

Single sign-on needs two passes at the provider, because the sign-in (redirect) address of Gebo.ai contains a code that Gebo.ai creates only when the configuration is first saved. Follow the parts in order:

| Part | Where | Who | Result |
| --- | --- | --- | --- |
| **A** | Google | its administrator | a client (application) for Gebo.ai: **Client ID**, **client secret** and the provider values Gebo.ai needs |
| **B** | Gebo.ai > Setup > Security | Gebo.ai administrator | the login configuration saved; its **Code** and its **redirect URL** known |
| **C** | Google | its administrator | the Gebo.ai redirect URL registered on the client |
| **D** | Gebo.ai > Admin > Users and groups | Gebo.ai administrator | the people invited, the first login tested |
| **E** | both | both | troubleshooting: symptom, cause, fix; logs and deployment checks |

Conventions: **bold** marks the exact labels of buttons, menus and fields as they appear on screen; `monospaced text` marks values to type, addresses and commands; *italics* mark page titles and quoted messages. Replace the example values (`your-company`, `sso.your-company.com`, `<tenant-id>`...) with yours. The appendix **URL references** lists every address of the provider and every documentation page used.

## Overview

Gebo.ai uses **Sign in with Google**: a person clicks the Google button on the Gebo.ai login page, signs in at Google, and comes back signed in to Gebo.ai. At Google you create one **OAuth client** of type **Web application** in a Google Cloud project, in the **Google Auth Platform** (the console area formerly called "OAuth consent screen").

| Item | Details |
| --- | --- |
| Gebo.ai provider | **Google auth provider**. No custom attributes: the Google addresses are built in. |
| What Google must have | A Google Cloud project with the Google Auth Platform configured (app name, audience) and an OAuth client of type **Web application**. No Google API needs to be enabled for the login. |
| Accounts that can sign in | Google Workspace or Cloud Identity accounts of your organization (audience **Internal**, recommended for a company), or any Google account, gmail.com included (audience **External**). See A.4. |
| Google editions | Any Google account can create the project and the client. The audience **Internal** needs the project to belong to a Google Cloud **organization** (Google Workspace or Cloud Identity). |
| Who does Part A | A person who can create and edit OAuth clients in the project (Project **Owner** or **Editor**). The optional Workspace app access control (A.9) needs the Workspace **Service Settings** administrator privilege. |
| What it gives | People sign in to Gebo.ai with the button **Company Google accounts** on the Gebo.ai login page, using their account at the provider (password, multi-factor authentication and policies of the provider). Password and API key logins keep working. |
| Protocol | OpenID Connect (OAuth 2.0 authorization code flow) with a **confidential client**: Gebo.ai's server exchanges the code with a **client secret** and sends PKCE (`S256`). There is no "public client" option. |
| Scopes Gebo.ai asks for | `openid profile email`. They are fixed: the Gebo.ai form has no scope field. |
| Redirect address to register | `<Gebo.ai address>/login/oauth2/code/<Code>`, for example `http://localhost:12999/login/oauth2/code/google-a514baf2-...`. Only this one is needed (B.4). |
| Who may sign in | By default only people a Gebo.ai administrator has **invited** (created as users bound to this configuration, D.1). Others see *Access refused*. Automatic creation of every signed-in person is an `application.yml` option (D.3). |
| What Gebo.ai receives | The identity (permanent id), the e-mail address or the login name, first and last name. Groups and roles are **not** taken from the provider: give roles and groups in Gebo.ai. |
| Extra parameter for Google | Gebo.ai also sends `access_type=offline`, to ask Google for a refresh token (see D.4 for what Google really returns). |
| Match users by | **E-mail** only: Google has no separate login name. |

> **Important:** Google refuses redirect addresses on raw IP addresses and on host names without a public top-level domain (`.local`, `.lan`...), and accepts `http://` only for `localhost`. A production Gebo.ai must be reachable on a public DNS name over **HTTPS** (the browser must reach it; Google itself never calls Gebo.ai).
> Gebo.ai does not check which Google domain an account belongs to. To keep outsiders out, use the audience **Internal** (A.4) and keep the Gebo.ai default of inviting each person (D.1).

> **Note:** Google's help pages for the Google Auth Platform contain no pictures of the console. This guide describes each console screen in words, with its exact labels and its direct address; the pictures come from Google's documentation and show what the person signing in sees.

### Before you start

- A Google account that is **Owner** or **Editor** of the Google Cloud project you will use (or that may create a project).
- For the audience **Internal**: the project must be created under your Google Workspace or Cloud Identity **organization**. A project with "No organization" can only be External.
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide; in production `https://gebo.your-company.com`).
- The list of the people who will sign in (their Google e-mail addresses), to invite them in Gebo.ai (D.1).
- If Gebo.ai runs behind a reverse proxy: the proxy must forward the public host name and scheme (E.2).

### Values you will carry from Google to Gebo.ai

| Google value | Where you find it | Gebo.ai field |
| --- | --- | --- |
| **Client ID** (`<digits>-<random>.apps.googleusercontent.com`) | The dialog shown when the client is created (A.7); later in **Clients** (`https://console.developers.google.com/auth/clients`) | **Client ID** |
| **Client secret** (`GOCSPX-...`) | The same dialog, **only once**: copy it or **Download JSON** at once | **Secret key** |
| The Gebo.ai redirect URL `<Gebo.ai address>/login/oauth2/code/<Code>` | Gebo.ai, **Modify** on the saved configuration (B.4) | goes the other way: into Google **Authorized redirect URIs** (Part C) |

## Part A. In Google Cloud: register Gebo.ai

### A.1 Who does what, and the console addresses

Every step of this part is done in the **Google Cloud console**. Google's help pages use the host `console.developers.google.com`; it opens the same pages as `console.cloud.google.com`. A console page opens on the project selected in the top bar (the project picker next to the Google Cloud logo); to open it on a given project add `?project=<PROJECT_ID>` to the address, for example `https://console.cloud.google.com/auth/branding?project=gebo-sso`.

| Step | Direct address | Menu path |
| --- | --- | --- |
| A.2 Create the project | `https://console.cloud.google.com/projectcreate` | top bar project picker > **New project** |
| A.3 Start the Google Auth Platform | `https://console.developers.google.com/auth/overview` | Navigation menu > **APIs & Services** > **OAuth consent screen** (now opens the Google Auth Platform), or search "Google Auth Platform" |
| A.4 Audience | `https://console.developers.google.com/auth/audience` | Google Auth Platform > **Audience** |
| A.5 Branding | `https://console.cloud.google.com/auth/branding` | Google Auth Platform > **Branding** |
| A.6 Data access | `https://console.developers.google.com/auth/scopes` | Google Auth Platform > **Data Access** |
| A.7 Create the client | `https://console.developers.google.com/auth/clients`, then **+ Create client** (direct `https://console.cloud.google.com/auth/clients/create`, not confirmed in Google's docs) | Google Auth Platform > **Clients** > **+ Create client** |
| A.9 Workspace app access | `https://admin.google.com/ac/owl` | Admin console > **Security** > **Access and data control** > **API controls** > Manage App Access |

### A.2 Create or choose the Google Cloud project

Source: Create a Google Cloud project (https://developers.google.com/workspace/guides/create-project), Creating and managing projects (https://cloud.google.com/resource-manager/docs/creating-managing-projects).

1. Open `https://console.cloud.google.com/projectcreate` (or the project picker in the top bar > **New project**).
2. **Project name**: for example `gebo-sso`. **Organization**: choose your Google Workspace or Cloud Identity organization if you want the audience **Internal**. A project with "No organization" can only use the audience External.
3. Click **Create**, then check that the new project is selected in the top bar. The list of your projects is at `https://console.cloud.google.com/cloud-resource-manager`.
4. No API needs to be enabled for Sign in with Google: Gebo.ai only signs people in and calls no Google API.

> **Tip:** A dedicated project for the login keeps it apart from other uses (for example the Google Drive integration of Gebo.ai, whose sensitive scopes would make the consent screen need verification).

### A.3 Start the Google Auth Platform

The first time in a project, the Google Auth Platform asks for the basic app information. Source: Get started with the Google Auth Platform (https://support.google.com/cloud/answer/15544987).

1. Open `https://console.developers.google.com/auth/overview` and click **Get started**.
2. **App Information**: **App name** `Gebo.ai` (people see it on the consent screen; it must not look like Google or another brand); **User support email**: your address or a Google Group you manage. Click **Next**.
3. **Audience**: **Internal** or **External** (choose with A.4). Click **Next**.
4. **Contact Information**: the e-mail addresses Google writes to about the project. Click **Next**.
5. **Finish**: tick the agreement to the *Google API Services: User Data Policy*, then **Continue** and **Create**. (The help page does not list this last step; the console shows it.)

After this, the left menu of the Google Auth Platform shows **Overview**, **Branding**, **Audience**, **Clients**, **Data Access** and **Verification Center**.

### A.4 Choose the audience: Internal or External

The **Audience** page (`https://console.developers.google.com/auth/audience`) decides which Google accounts Google lets through to Gebo.ai. Source: Manage App Audience (https://support.google.com/cloud/answer/15549945).

| Audience | Who can sign in through Google | When to choose it |
| --- | --- | --- |
| **Internal** | Only the accounts of your Google Cloud organization (your Workspace domain). Others get *Error 403: org_internal*. No verification, no test users. | Gebo.ai used with your company's Google Workspace accounts: **recommended**. |
| **External**, publishing status **Testing** | Only the **Test users** you list (at most **100**); others get *access_denied* ("has not completed the Google verification process"). Because Gebo.ai asks only `openid`, `email` and `profile`, the 7-day expiry of refresh tokens of testing apps does not apply. | A trial with a few gmail.com or external accounts. |
| **External**, **In production** (button **Publish app**) | Any Google account, gmail.com included. Gebo.ai still lets in only the people you invite (D.1). | Mixed or personal accounts. No verification is needed for `openid email profile`; without brand verification the consent screen shows your domain instead of the app name and logo. |

1. To change the audience later, open **Audience** and use **Make internal** or **Make external**.
2. With External in Testing: under **Test users** click **+ Add users**, type the e-mail addresses, and save. Only these accounts can sign in until you click **Publish app**.

> **Warning:** External **In production** opens the Google step to every Google account. That is safe with the Gebo.ai default (only invited people get in), but **not** if Gebo.ai is set to create every signed-in person automatically (D.3).

### A.5 Branding

The **Branding** page (`https://console.cloud.google.com/auth/branding`) holds what the consent screen shows. Source: Manage App Branding (https://support.google.com/cloud/answer/15549049).

| Field | What to enter |
| --- | --- |
| **App name**, **User support email** | Required; already filled by A.3. |
| **App logo** | Optional: square 120 x 120 pixels, JPG, PNG or BMP, at most 1 MB. Shown only after brand verification. |
| **App domain**: **Application home page**, **Privacy policy**, **Terms of service** | Required for every External app **in production**; optional for Internal. Use your company pages. |
| **Authorized domains** | The domain of the Gebo.ai host, for example `your-company.com` for `gebo.your-company.com`. Google wants every domain used by the project (redirect URIs included) listed here: add it **before** the redirect URI (Part C). `localhost` needs no entry. |
| **Developer contact information** | The e-mail addresses Google writes to about the app. |

Click **Save** at the bottom of the page.

### A.6 Data access (optional)

Gebo.ai asks `openid`, `email` and `profile` at every login, whether or not they are listed here. Listing them keeps the consent screen consistent with what is requested.

1. Open **Data Access** (`https://console.developers.google.com/auth/scopes`) and click **Add or remove scopes**.
2. Tick `openid`, `.../auth/userinfo.email` and `.../auth/userinfo.profile`, confirm, and save the page.

> **Important:** Do **not** add Google Drive, Gmail or other sensitive scopes to this project for the login: they make the app need Google verification, cap it at 100 users while unverified, and show the "This app isn't verified" or "This app is blocked" screens (E.1).

### A.7 Create the OAuth client (Web application)

Source: Manage OAuth Clients (https://support.google.com/cloud/answer/15549257). The redirect address of Gebo.ai contains a Code that exists only after Part B, so the client is created first without it.

1. Open **Clients** (`https://console.developers.google.com/auth/clients`) and click **+ Create client**.
2. **Application type**: **Web application** (Gebo.ai's server runs the login with a client secret). Do not choose another type.
3. **Name**: for example `Gebo.ai SSO`. It is shown only in the console.
4. **Authorized JavaScript origins**: leave **empty**. Gebo.ai runs the login on the server, not in the browser.

If you fill it anyway, an origin is only `https://host[:port]`: no path, no query, no trailing slash, no wildcard. A Gebo.ai redirect URL pasted here is refused.

5. **Authorized redirect URIs**: leave it empty for now; Part C adds the real address. If you prefer to see where it goes, click **+ Add URI** and type the placeholder `http://localhost:12999/login/oauth2/code/pending`: Part C replaces it.

> **Note:** Rules of Google for redirect URIs: HTTPS on a host name that ends in a public top-level domain (`http://localhost` allowed for tests); no raw IP address (except localhost), no `.local` or `.lan`, no wildcards, no fragments, no `/..`; the address must match **exactly**: scheme, host, port, path and trailing slash.

6. Click **Create**. A dialog shows the **Client ID** (`<digits>-<random>.apps.googleusercontent.com`) and the **Client secret** (`GOCSPX-...`).
7. **Copy both now**, or click **Download JSON**, and keep them in a safe place (a password manager). For clients created since June 2025 Google stores the secret hashed and **shows it only once**: later the console shows only its last four characters.

> **Security:** The client secret lets anyone pose as Gebo.ai to Google. Never send it by e-mail or chat, never put it in a ticket. It goes only into the Gebo.ai **Secret key** field (stored encrypted).

### A.8 Secrets and the life of the client

A Google client secret has no expiry date, but the client and its secrets have rules of their own (Manage OAuth Clients (https://support.google.com/cloud/answer/15549257)):

- **At most two secrets** per client, so that you can rotate. To rotate: open the client in **Clients** > **Add secret** (a second secret, "Enabled"); put the new one in Gebo.ai (Setup > Security > Single signon > **Modify** > **Secret key** > **Save**); test a login; then on the old secret click **Disable** (it can be enabled again) and finally delete it (this cannot be undone).
- A **lost secret** cannot be shown again: add a new one and rotate as above.
- **Unused clients are deleted automatically.** A client with no token request and no settings change for **six months** is deleted; Google sends an e-mail 30 days before. A Gebo.ai login counts as use. A deleted client can be restored for 30 days at `https://console.cloud.google.com/apis/credentials/deleted`; after that, create a new client and update Gebo.ai.
- Changes to the redirect URIs and origins can take "5 minutes to a few hours" to take effect.

### A.9 Optional: Google Workspace app access control

In a Google Workspace domain, the administrator can decide which third-party apps the users may sign in to. Source: Control which apps access Google Workspace data (https://knowledge.workspace.google.com/admin/apps/control-which-apps-access-google-workspace-data). It needs the **Service Settings** administrator privilege.

1. Open the Admin console at `https://admin.google.com/ac/owl` (Menu > **Security** > **Access and data control** > **API controls** > Manage App Access).
2. The setting for unconfigured third-party apps decides what happens to Gebo.ai if you do nothing:
  - "Allow users to access any third-party apps" (default): Gebo.ai works.
  - "Allow users to access third-party apps that only request basic info needed for Sign in with Google": Gebo.ai works (it asks only basic info).
  - "Don't allow users to access any third-party apps": Gebo.ai must be configured as **Trusted** (next step).
3. To configure it: **Configure new app** > search by the **Client ID** of A.7 > choose the scope (organizational unit or group) > access **Trusted** > **Finish**. Choosing **Blocked** stops the users with the error `admin_policy_enforced`.

### A.10 What Google sends to Gebo.ai

Source: OpenID Connect (https://developers.google.com/identity/openid-connect/openid-connect). The ID token Google issues carries:

- `iss` = `https://accounts.google.com`; `aud` = your Client ID.
- `sub`: the permanent, never reused id of the Google account. Gebo.ai stores it at the first login and recognises the person by it afterwards (the **Permanent id at the provider**, D.2).
- `email` and `email_verified`: the account address. Google warns that an e-mail "may not be unique ... and could change over time": that is why Gebo.ai uses it only at the first login.
- `hd`: the Workspace domain of the account. Gebo.ai does not check it: restrict with the audience Internal (A.4).

## Part B. In Gebo.ai: add the login configuration

### B.1 Open the single sign-on section

1. Sign in to Gebo.ai as an administrator: `http://localhost:12999/ui/login`.
2. In the side menu click **Setup** (address `http://localhost:12999/ui/admin-setup`), then the tab **Security** ("Users & groups, single sign-on and administrative API keys").
3. Click the card **Single signon, oauth2 authentication**. The panel **Oauth2 security settings** lists the configurations already present, with the columns **Id**, **Provider name**, **Description**, **Users matched by** and **Users**.
4. Click **Oauth2 config** (the "+" button). The dialog *Insert new OAUTH2 Authentication/Integration infos* opens, with a *Security warning*: the client data are stored encrypted, and a wrong configuration can stop some users from signing in.
5. In **Provider** choose **Google auth provider**.

### B.2 Fill in the fields

| Field | What to enter | Example |
| --- | --- | --- |
| **Description** | The text of the **button on the login page**: write what people recognise. Up to 120 characters. | `Company Google accounts` |
| **Code** | Read-only. Empty now; Gebo.ai creates it at **Save** as `<provider>-<random id>`. It is part of the redirect address. | `google-a514baf2-...` |
| **Provider** | Chosen in B.1; cannot be changed after the first save. | Google auth provider |
| **Configuration purpose** | **Authentication** (people sign in to Gebo.ai). *Integration client* is for connections of Gebo.ai to other systems and never appears on the login page. | **Authentication** |
| **Match users by** | **E-mail**, the only choice offered for Google: Google has no separate login name. The address of the Google account (for example `jane.doe@your-company.com`) becomes the Gebo.ai username. | **E-mail** |
| **Accepted audiences** | Leave **empty**: Gebo.ai then accepts only tokens issued to the Client ID below. Fill it only to also accept other applications of the same provider (for example the office plugins): enter **their client ids together with this Client ID**, separated by commas. | empty |
| **Client ID** * | The **Client ID** of the OAuth client created in A.7. It ends in `.apps.googleusercontent.com`. Copy it whole. | `123456789012-abc...xyz.apps.googleusercontent.com` |
| **Secret key** * | The **Client secret** of the same client (it starts with `GOCSPX-`), copied when the client was created (A.7). Paste it exactly, with no spaces or line breaks before or after. | the secret |

> **Note:** Google needs no other field: the Google addresses (authorization, token, keys, user info, issuer `https://accounts.google.com`) are built into Gebo.ai, so the dialog shows no **OAUTH2 provider URLS** and no **Oauth2 provider custom attributes** for this provider.

### B.3 Save

1. Click **Save** (it is active once the required fields are filled). The configuration appears in the list with its **Id** (the Code).
2. The configuration is active at once, with no restart: the login page shows its button the next time it is opened. Do not test it yet: the provider does not know the redirect address until Part C.

### B.4 Copy the redirect URL

1. In the list click **Modify** on the row. The dialog *Editing OAUTH2 Authentication/Integration infos* now shows two boxes at the top: **Redirect urls to enable on oauth2 provider** and **Referer urls to enable on oauth2 provider**.
2. Copy the line that ends with `/login/oauth2/code/<Code>`, for example `http://localhost:12999/login/oauth2/code/google-a514baf2-d4b0-457b-8165-bf02b4d54a8e`. **This is the only address the provider needs.**
3. Click **Cancel**.

> **Important:** The other lines (`/ui/oauth2-land`, `/ui/chat`, `/` and the two referer URLs) are pages of Gebo.ai itself: the sign-in never sends them to the provider. Registering them does no harm, but it is not needed, and some providers refuse them.
> The addresses are built from the address **you** used to open Gebo.ai. Open the dialog from the address the users use (the public HTTPS name), or replace the host by hand. If Gebo.ai runs on the standard port (no `:port` in the address), the dialog may show a stray colon, `https://gebo.your-company.com:/login/...`: remove the `:` before `/login`.
> The Code changes if the configuration is deleted and created again: then the provider needs the new address.

## Part C. In Google Cloud: register the redirect URL

Now that Gebo.ai has a Code, give Google the exact address it must send people back to.

1. Check that the domain of the Gebo.ai host is in **Branding** > **Authorized domains** (A.5); `localhost` needs no entry.
2. Open **Clients** (`https://console.developers.google.com/auth/clients`) and click the name of the client of A.7.
3. Under **Authorized redirect URIs** click **+ Add URI** and paste the address copied in B.4, for example `http://localhost:12999/login/oauth2/code/google-a514baf2-d4b0-457b-8165-bf02b4d54a8e` (in production `https://gebo.your-company.com/login/oauth2/code/google-...`).
4. If you entered the placeholder `.../login/oauth2/code/pending` in A.7, remove it.
5. Leave **Authorized JavaScript origins** empty. Click **Save**.
6. Wait before testing: Google says the change can take from 5 minutes to a few hours. If the first test answers *redirect_uri_mismatch* with the right address, wait and retry.

| Rule of Google | What it means for Gebo.ai |
| --- | --- |
| Exact match | Scheme, host, port, path and trailing slash must be identical to what Gebo.ai sends: copy the address, do not retype it. |
| HTTPS, public top-level domain | `https://gebo.your-company.com/...` works; `https://10.0.0.5/...`, `https://gebo.local/...` and `http://gebo.your-company.com/...` are refused. |
| Localhost exception | `http://localhost:12999/login/oauth2/code/<Code>` is accepted for a test on your own computer. Use `localhost` in the browser too, not `127.0.0.1`. |
| One address per Gebo.ai address | If people reach Gebo.ai at two addresses, register both redirect URIs (same Code, different host). |
| Only the `/login/oauth2/code/` line | The other lines of the **Modify** dialog (`/ui/oauth2-land`, `/ui/chat`, `/`, and the referer URLs) are pages of Gebo.ai that Google never redirects to. Google has no referer setting. |

## Part D. Invite the users and test the login

### D.1 Invite a person (create the Gebo.ai user)

With the default login policy, a person can sign in only if a Gebo.ai user bound to this configuration already exists. The administrator creates it once; the first login completes it.

1. Side menu **Admin** (`http://localhost:12999/ui/admin`) > tab **Users and groups** > **new user**.
2. **Authentication provider**: choose **Google auth provider**. The field **Login configuration** appears: choose the configuration of Part B (its description and Code).
3. **Username**: the address of the person's Google account, as Google knows it (for example `jane.doe@your-company.com`). Google has no login name, so this is always the e-mail address.
4. **First name** and **Surname** (required), **E-mail** (optional: the sign-in writes the provider's one), **User roles**: at least **USER**; add **ADMIN** for administrators. No password is asked for single sign-on users.
5. Click **Insert**.

> **Tip:** Usernames are stored in lower case and cannot be changed later. Groups and roles are not read from the provider: add the person to Gebo.ai groups (Admin > Users and groups > groups) to give access to knowledge bases.

### D.2 Test the login

1. Open a **private (incognito) browser window**, so that your administrator session does not interfere, and go to `http://localhost:12999/ui/login`. Under **Login using provider** there is a button with the Description of Part B.
2. Click the button. The browser goes to the provider's sign-in page (`accounts.google.com`): *Choose an account*, or the Google sign-in with password and 2-Step Verification. The first time, Google shows the consent screen *Sign in to* your app name (or domain), listing what Gebo.ai receives.
3. Sign in as the invited person. Click **Continue** on the consent screen (first time only; later logins skip it). The browser comes back to Gebo.ai (`/ui/oauth2-land`, then the chat). The person's e-mail appears at the top of the side menu.
4. In Admin > Users and groups open the user again: **Permanent id at the provider** is now filled. Gebo.ai recognises the person by this id from now on, even if the e-mail changes at the provider. **Clear** lets the person in again if the provider gives them a new id (account recreated).

### D.3 A person who was not invited

A person the provider accepts but Gebo.ai does not know comes back to the login page with this notice:

| Notice | Meaning |
| --- | --- |
| *Access refused* "Your identity provider recognised you, but this Gebo.ai installation did not accept the login. Ask an administrator to add your account, with the e-mail address or the login name the provider knows you by." | Any refusal during the sign-in: person not invited, user disabled, username different from the provider value, user bound to another provider or configuration, missing e-mail, token check failed. The exact reason is in the logs (E.3). |
| *Login refused* "The identity provider issued no token this installation can verify for the user: the login configuration <Code> has to be checked..." | The provider accepted, but Gebo.ai can verify none of its tokens: Accepted audiences, issuer or keys (E.1). |
| *Wrong login status* "Too slow scripting or network" | More than 10 minutes between the click and the return (slow multi-factor step). Click the button again. |
| *Session expired* | The session ended (provider lifetimes, D.4). Sign in again. |

To let everybody the provider accepts in without inviting them, an operator sets `ai.gebo.security.loginPolicy: TRUST_EVERY_OAUTH_IDENTITY` in `application.yml` (environment variable `AI_GEBO_SECURITY_LOGINPOLICY`) and restarts Gebo.ai. The users created this way get the **USER** role only. Restrict who can sign in at the provider first: with the Audience **Internal** only the accounts of your Google organization can sign in (A.4); with External in Testing only the test users; a Workspace administrator can also trust or block the app (A.9). With External **In production** and this policy, every Google account in the world, gmail.com included, would become a Gebo.ai user: do not combine them.

### D.4 Sessions and logout

- After the sign-in the browser holds the **provider's token**; Gebo.ai renews it with the provider's refresh token shortly before it expires. So the session lasts as long as the provider allows: Gebo.ai asks Google for offline access (`access_type=offline`), but Google returns a refresh token **only at the first consent** of a person. So the first session is renewed, while later sessions of the same person last as long as the Google ID token, about **one hour**; then the person clicks the button again (usually without typing the password, being still signed in at Google). This is expected.
- A person disabled at the provider, or whose provider session ended, loses the Gebo.ai session at the next renewal (within minutes).
- **Logout** in Gebo.ai ends the Gebo.ai session only. The person stays signed in at the provider: the next click on the button may sign them in without asking the password again. Google offers no sign-out that Gebo.ai calls: to end the Google session too, the person signs out of Google.
- Several devices or browsers are separate sessions. An administrator can revoke sessions in Admin > Users and groups.

## Part E. Troubleshooting

### E.1 Messages of Google

Google shows its errors on its own page ("Access blocked: ... Error 400: <code>"). The **code** is what counts: the sentence around it changes over time. The complete list is in Using OAuth 2.0 for Web Server Applications, Errors (https://developers.google.com/identity/protocols/oauth2/web-server).

| Symptom or message | Cause | Fix |
| --- | --- | --- |
| Google page *Error 400: redirect_uri_mismatch* | The `redirect_uri` Gebo.ai sent is not exactly in **Authorized redirect URIs**: other Code, `http` vs `https`, port, host alias, trailing slash; or the change is not active yet. (Errors (https://developers.google.com/identity/protocols/oauth2/web-server)) | Click **error details** on Google's page to see the address sent; add exactly that address (Part C); wait up to a few hours. If it starts with `http://` while users use `https://`, fix the reverse proxy (E.2). |
| The console refuses the redirect URI (must end with a public top-level domain, must use https, cannot contain a raw IP) | The host is an IP address, a `.local` or `.lan` name, or `http` on a host other than `localhost`. (Manage OAuth Clients (https://support.google.com/cloud/answer/15549257)) | Publish Gebo.ai on a DNS name with a public top-level domain and HTTPS; keep `http://localhost` for tests only. |
| The console refuses a JavaScript origin (no path, no trailing `/`) | A Gebo.ai redirect URL was pasted into **Authorized JavaScript origins**. | Leave the origins empty: Gebo.ai does not need them. |
| *Error 403: org_internal* | Audience **Internal**, and the person uses an account outside your organization (for example gmail.com). (Manage App Audience (https://support.google.com/cloud/answer/15549945)) | Use an account of the organization, or switch the audience to External (A.4). |
| *Error 403: access_denied*, "has not completed the Google verification process" | Audience External in **Testing**, and the person is not a test user; or the person clicked **Cancel** on the consent screen. | Add the person to **Test users**, or **Publish app**; retry and accept. |
| *Error 401: invalid_client*, "The OAuth client was not found" | Wrong Client ID or secret in Gebo.ai, or the secret was disabled or deleted. (Errors (https://developers.google.com/identity/protocols/oauth2/web-server)) | Copy the Client ID again; add a new secret (A.8) and save it in Gebo.ai. |
| *Error 401: deleted_client* | The client was deleted, by hand or automatically after six months without use. (Manage OAuth Clients (https://support.google.com/cloud/answer/15549257)) | Restore it within 30 days from the deleted credentials page (`https://console.cloud.google.com/apis/credentials/deleted`); otherwise create a new client and update Gebo.ai (Part B, Modify). |
| *Error 400: admin_policy_enforced* | A Google Workspace administrator blocked third-party apps or this client. (Control which apps access Google Workspace data (https://knowledge.workspace.google.com/admin/apps/control-which-apps-access-google-workspace-data)) | The Workspace administrator configures the Client ID as **Trusted** (A.9). |
| *disallowed_useragent* | The login was opened inside an embedded web view (the in-app browser of another app). | Open Gebo.ai in a normal browser. |
| `invalid_grant` in the Gebo.ai log | Code reused or expired; refresh token revoked or expired (unused for six months, access removed by the person, too many refresh tokens for the same account and client, a Workspace session control). (Refresh token expiration (https://developers.google.com/identity/protocols/oauth2)) | Sign in again. |
| Google shows *This app isn't verified* or *This app is blocked* (pictures below) | Scopes beyond `openid`, `email`, `profile` are configured or requested. (Unverified apps (https://support.google.com/cloud/answer/7454865)) | Remove the sensitive scopes from **Data Access** (A.6): Gebo.ai needs none. |
| The session ends after about one hour | Google gives a refresh token only at the first consent (D.4). | Expected: click the button again. |

The two screens below are what Google shows when an app asks for sensitive data it is not verified for. Gebo.ai asks only `openid`, `email` and `profile`, so you should never see them: if you do, remove the extra scopes from **Data Access**.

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
| *Access refused*, the log says "Missing email attribute" | Google returned no e-mail address (it should not happen: Gebo.ai always asks the `email` scope). | Check that the Client ID in Gebo.ai is the client of A.7; check the Workspace restrictions (A.9). |

### E.2 Deployment checks

#### Public address, HTTPS and reverse proxy

- The redirect address Gebo.ai sends is built from the request Gebo.ai receives. Behind a reverse proxy that terminates HTTPS, Gebo.ai sees `http://<internal host>:12999` and would send that, which the provider refuses. The proxy must forward the original host and scheme (`Host` or `X-Forwarded-Host`, `X-Forwarded-Proto`, `X-Forwarded-Port`, `X-Forwarded-For`) and Gebo.ai must honour them: Spring Boot property `server.request.header.forwarded.strategy=web-server` (older name `server.forward-headers-strategy=native`). Set it, then check in the browser address bar that the provider receives `redirect_uri=https://<public name>/login/oauth2/code/<Code>`.
- Google accepts `http://` redirect URIs only for `localhost`, and only host names that end in a public top-level domain: in production serve Gebo.ai over HTTPS on its public DNS name and register that address.
- The sign-in must start and end on the same host name, from the same client IP, with cookies allowed.

#### Provider with an internal certificate authority

Gebo.ai's server calls the provider directly (token, keys, user info). If the provider's certificate is signed by an internal CA, give Gebo.ai a trust store containing the standard CAs plus yours, with the Java options `-Djavax.net.ssl.trustStore=<file> -Djavax.net.ssl.trustStorePassword=<password>`. In the Docker image the Java options are in `JAVA_TOOL_OPTIONS`: setting it replaces the whole value, so repeat the options already there. The image has no shell or keytool: build the trust store on another machine and mount it.

#### Clock

Token times are checked with 60 seconds of tolerance: keep Gebo.ai and the provider synchronised with NTP.

### E.3 Logs

- Application log: Docker `docker logs --tail 300 gebo-monolith-gebo.ai-1`; jar installation `logs/ai.gebo.monolithic.app.log` in the Gebo.ai home folder. A failed sign-in writes `WARN ... OAuth2 login failure` with the exception.
- Security audit log `logs/security-log.jsonl` (Gebo.ai home folder): one event per refused sign-in with a `reason`: `unknownIdentity` (not invited), `noUsernameClaim` (no e-mail or login name from the provider), `userDisabled`, `authProviderMismatch`, `otherLoginConfiguration`, `permanentIdMismatch`, `ambiguousPermanentId`, `notALoginConfiguration`.
- More detail: raise `logging.level.ai.gebo.security` and `logging.level.org.springframework.security` to DEBUG (environment variables `LOGGING_LEVEL_AI_GEBO_SECURITY=DEBUG`, `LOGGING_LEVEL_ORG_SPRINGFRAMEWORK_SECURITY=DEBUG`). Secrets are not written to the logs; tokens may be, at TRACE: never share TRACE logs.

### E.4 Alternative: declare the configuration in application.yml

An operator can declare the configuration in the Gebo.ai configuration file instead of the Setup screen. Advantage: the registration id is chosen, so the redirect address is known before anything is saved (no two-pass flow). The configuration is then read-only in the screen, and a change needs a restart. Protect the file: it holds the secret (or use the environment variable `AI_GEBO_SECURITY_OAUTH2CONFIGS_0_CLIENT_SECRET`).

```
ai:
  gebo:
    security:
      oauth2configs:
        - registrationId: google-sso        # redirect: /login/oauth2/code/google-sso
          description: Company Google accounts
          provider: google
          configurationType: AUTHENTICATION
          userMatching: EMAIL               # the only mode for Google
          client:
            clientId: 123456789012-abc...xyz.apps.googleusercontent.com
            secret: <client secret>
```

Redirect address to register at the provider for this example: `https://<gebo.ai address>/login/oauth2/code/google-sso`.

## URL references

Every address of Google used in this guide, written out in full. Values between angle brackets (`<PROJECT_ID>`, `<Code>`...) are your own. Console pages open on the project selected in the top bar; add `?project=<PROJECT_ID>` to open them on a given project. The host `console.developers.google.com` opens the same pages as `console.cloud.google.com`.

### Pages of Google

| Page | Address | How to get there |
| --- | --- | --- |
| Create a project | https://console.cloud.google.com/projectcreate | top bar project picker > **New project** |
| List and manage projects | https://console.cloud.google.com/cloud-resource-manager<br>the picker dialog itself has no address | top bar project picker (dialog "Select a project") |
| Google Auth Platform, overview (Get started) | https://console.developers.google.com/auth/overview<br>same page: https://console.cloud.google.com/auth/overview | Navigation menu > **APIs & Services** > **OAuth consent screen** |
| Branding | https://console.cloud.google.com/auth/branding | Google Auth Platform > **Branding** |
| Audience (Internal or External, test users) | https://console.developers.google.com/auth/audience | Google Auth Platform > **Audience** |
| Clients (list, client details, secrets) | https://console.developers.google.com/auth/clients | Google Auth Platform > **Clients** |
| Create client | https://console.cloud.google.com/auth/clients/create<br>not confirmed in Google's docs (they say "click Create client" on the Clients page) | Clients > **+ Create client** |
| Data Access (scopes) | https://console.developers.google.com/auth/scopes | Google Auth Platform > **Data Access** |
| Verification Center | https://console.developers.google.com/auth/verification | Google Auth Platform > **Verification Center** |
| Credentials (older page, lists the same OAuth clients) | https://console.cloud.google.com/apis/credentials | APIs & Services > **Credentials** |
| OAuth consent screen (older address) | https://console.cloud.google.com/apis/credentials/consent | redirects into the Google Auth Platform |
| Deleted credentials (restore within 30 days) | https://console.cloud.google.com/apis/credentials/deleted | Credentials > Deleted credentials |
| Workspace Admin console, app access control | https://admin.google.com/ac/owl<br>Workspace administrators only | Admin console > **Security** > **Access and data control** > **API controls** > Manage App Access |
| OpenID Connect discovery document | https://accounts.google.com/.well-known/openid-configuration<br>issuer `https://accounts.google.com` | - |
| Authorization endpoint | https://accounts.google.com/o/oauth2/v2/auth | built into Gebo.ai |
| Token endpoint | https://oauth2.googleapis.com/token | built into Gebo.ai |
| User info endpoint | https://openidconnect.googleapis.com/v1/userinfo | built into Gebo.ai |
| Signing keys (JWKS) | https://www.googleapis.com/oauth2/v3/certs | built into Gebo.ai |
| Token revocation endpoint | https://oauth2.googleapis.com/revoke<br>not called by Gebo.ai; Google has no logout endpoint in its discovery document | from the discovery document |
| Gebo.ai redirect URL to register | `https://<gebo.ai address>/login/oauth2/code/<Code>` | Gebo.ai Setup > Security > Single signon > **Modify** (B.4) |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Get started with the Google Auth Platform | https://support.google.com/cloud/answer/15544987 | A.3: App Information, Audience, Contact Information |
| Manage App Audience | https://support.google.com/cloud/answer/15549945 | A.4: Internal, External, test users, publishing status; org_internal |
| Manage App Branding | https://support.google.com/cloud/answer/15549049 | A.5: branding fields, authorized domains |
| Manage OAuth Clients | https://support.google.com/cloud/answer/15549257 | A.7, A.8, Part C: client type, redirect URI rules, secret shown once, two secrets, deletion after six months |
| Unverified apps | https://support.google.com/cloud/answer/7454865 | E.1: sensitive scopes; pictures of "This app isn't verified" and "This app is blocked" |
| Using OAuth 2.0 to Access Google APIs | https://developers.google.com/identity/protocols/oauth2 | refresh token expiration (E.1); picture of the authorization code flow (Overview) |
| Using OAuth 2.0 for Web Server Applications | https://developers.google.com/identity/protocols/oauth2/web-server | the error codes of E.1 (section Errors) |
| OpenID Connect (Google Identity) | https://developers.google.com/identity/openid-connect/openid-connect | A.10: ID token claims, discovery document |
| How to handle granular permissions | https://developers.google.com/identity/protocols/oauth2/resources/granular-permissions | picture of the Sign in with Google consent screen (D.2) |
| Create a Google Cloud project | https://developers.google.com/workspace/guides/create-project | A.2 |
| Creating and managing projects | https://cloud.google.com/resource-manager/docs/creating-managing-projects | A.2: projects, organizations, the project list |
| Configure the OAuth consent screen (Workspace developers) | https://developers.google.com/workspace/guides/configure-oauth-consent | A.3 to A.6: consent screen and audience |
| Create access credentials (Workspace developers) | https://developers.google.com/workspace/guides/create-credentials | A.5, A.7: the Branding page, OAuth client IDs |
| Custom OAuth configuration (Identity-Aware Proxy) | https://cloud.google.com/iap/docs/custom-oauth-configuration | the Branding page address with `?project=` |
| Control which apps access Google Workspace data | https://knowledge.workspace.google.com/admin/apps/control-which-apps-access-google-workspace-data | A.9: API controls, Trusted and Blocked apps, admin_policy_enforced |
