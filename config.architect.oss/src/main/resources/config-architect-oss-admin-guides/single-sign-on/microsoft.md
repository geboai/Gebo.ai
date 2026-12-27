# Gebo.ai: Microsoft single sign-on guide

Let people sign in to Gebo.ai with Microsoft Entra ID work accounts or personal Microsoft accounts

The guide writes http://localhost:12999 as the address of Gebo.ai, the one of a local installation: use the address of this installation in its place.

## How to use this guide

Single sign-on needs two passes at the provider, because the sign-in (redirect) address of Gebo.ai contains a code that Gebo.ai creates only when the configuration is first saved. Follow the parts in order:

| Part | Where | Who | Result |
| --- | --- | --- | --- |
| **A** | Microsoft Entra ID | its administrator | a client (application) for Gebo.ai: **Client ID**, **client secret** and the provider values Gebo.ai needs |
| **B** | Gebo.ai > Setup > Security | Gebo.ai administrator | the login configuration saved; its **Code** and its **redirect URL** known |
| **C** | Microsoft Entra ID | its administrator | the Gebo.ai redirect URL registered on the client |
| **D** | Gebo.ai > Admin > Users and groups | Gebo.ai administrator | the people invited, the first login tested |
| **E** | both | both | troubleshooting: symptom, cause, fix; logs and deployment checks |

Conventions: **bold** marks the exact labels of buttons, menus and fields as they appear on screen; `monospaced text` marks values to type, addresses and commands; *italics* mark page titles and quoted messages. Replace the example values (`your-company`, `sso.your-company.com`, `<tenant-id>`...) with yours. The appendix **URL references** lists every address of the provider and every documentation page used.

## Overview

Gebo.ai signs people in with their Microsoft account through OpenID Connect. At Microsoft you create one **app registration** in **Microsoft Entra ID** (the former Azure Active Directory), with a **Web** redirect URI and a **client secret**. Gebo.ai offers **two** Microsoft providers, and one app registration can serve either: the next chapter helps you choose.

| Item | Details |
| --- | --- |
| Gebo.ai providers | **Microsoft Entra Id multitenant auth provider (for private organizations)**: the people of **one** organization (tenant), the usual company case, despite "multitenant" in its name. Custom attribute **tenantId**.<br>**Microsoft accounts auth provider (personal accounts and the organizations you list)**: personal Microsoft accounts (outlook.com, hotmail.com, live.com) and/or the organizations you list. Custom attribute **allowedTenants**. |
| What Microsoft must have | A Microsoft Entra tenant (every Microsoft 365 or Azure subscription has one) and an app registration of platform **Web** with a client secret. |
| Who does Part A | Register the app: at least **Application Developer**. Assignment, enterprise application, tenant-wide admin consent for the Microsoft Graph permissions: **Cloud Application Administrator** or **Application Administrator** (or the app owner for the app settings). Read the tenant ID: **Global Reader** is enough. |
| What it gives | People sign in to Gebo.ai with the button **Company Microsoft Entra ID** on the Gebo.ai login page, using their account at the provider (password, multi-factor authentication and policies of the provider). Password and API key logins keep working. |
| Protocol | OpenID Connect (OAuth 2.0 authorization code flow) with a **confidential client**: Gebo.ai's server exchanges the code with a **client secret** and sends PKCE (`S256`). There is no "public client" option. |
| Scopes Gebo.ai asks for | `openid profile email` plus `offline_access` (refresh token), added by Gebo.ai for both Microsoft providers. They are fixed: the Gebo.ai form has no scope field. |
| Redirect address to register | `<Gebo.ai address>/login/oauth2/code/<Code>`, for example `http://localhost:12999/login/oauth2/code/microsoft_multitenant-a514baf2-...`. Only this one is needed (B.4). |
| Who may sign in | By default only people a Gebo.ai administrator has **invited** (created as users bound to this configuration, D.1). Others see *Access refused*. Automatic creation of every signed-in person is an `application.yml` option (D.3). |
| What Gebo.ai receives | The identity (permanent id), the e-mail address or the login name, first and last name. Groups and roles are **not** taken from the provider: give roles and groups in Gebo.ai. |
| Match users by | **E-mail** (claim `email`) or **Login name** (claim `preferred_username`, usually the user principal name). The permanent id stored at the first login is the `oid` claim. |
| Token the browser holds | The Microsoft **ID token** (the access token Microsoft returns is for Microsoft Graph, which Gebo.ai cannot verify). See the Advanced chapter for the optional `application.yml` path. |

> **Important:** Microsoft accepts `http://` redirect addresses only for `localhost`. A production Gebo.ai must be reachable over **HTTPS** at the address the users type (the browser must reach it; Microsoft itself never calls Gebo.ai).
> Gebo.ai supports only a **client secret** for the login, not a certificate or a federated credential. If a tenant policy forbids client secrets for new apps, ask for an exception for this app.

### Before you start

- Decide the option with the chapter *Which Microsoft option to choose*.
- A Microsoft Entra account with the roles of the table above, in the tenant where the app will be registered (normally your company tenant).
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide; in production `https://gebo.your-company.com`).
- The list of the people who will sign in (their e-mail address, or their user principal name if you match by Login name), to invite them in Gebo.ai (D.1).
- If Gebo.ai runs behind a reverse proxy: the proxy must forward the public host name and scheme (E.2).

### Values you will carry from Microsoft to Gebo.ai

| Microsoft value | Where you find it | Gebo.ai field |
| --- | --- | --- |
| **Application (client) ID** (GUID) | App registration > **Overview** (A.4) | **Client ID** |
| Client secret **Value** | App registration > **Certificates & secrets** > **Client secrets**, column **Value**, shown **only once** (A.5) | **Secret key** |
| **Directory (tenant) ID** (GUID) | App registration > **Overview**, or **Entra ID** > **Overview** > **Properties** > **Tenant ID** (A.2) | Entra ID option: **tenantId** |
| `consumers` and the tenant IDs of the organizations to admit | your decision; other organizations' admins give you their tenant ID | Microsoft accounts option: **allowedTenants** |
| The Gebo.ai redirect URL `<Gebo.ai address>/login/oauth2/code/<Code>` | Gebo.ai, **Modify** on the saved configuration (B.4) | goes the other way: into **Authentication** > **Web** (Part C) |

## Which Microsoft option to choose

Two settings must agree: the **Gebo.ai provider** and the **Supported account types** of the app registration (Microsoft calls it `signInAudience`). Find your case in the first column.

| Who must sign in to Gebo.ai | Gebo.ai provider | Entra "Supported account types" | Gebo.ai attribute |
| --- | --- | --- | --- |
| People of **your organization** (members and invited guests): the usual company case | **Microsoft Entra Id multitenant** | **Single tenant only - <your tenant>** (`AzureADMyOrg`) | **tenantId** = your Directory (tenant) ID |
| **One customer organization**, with the app registered in **another** tenant (for example the integrator's) | **Microsoft Entra Id multitenant** | **Multiple Entra ID tenants** (`AzureADMultipleOrgs`), then admin consent in the customer tenant (A.10) | **tenantId** = the **customer's** tenant ID |
| **Personal** Microsoft accounts (outlook.com, hotmail.com, live.com) | **Microsoft accounts** | **Any Entra ID Tenant + Personal Microsoft accounts** (`AzureADandPersonalMicrosoftAccount`) | **allowedTenants** = `consumers` |
| Personal accounts **and** some organizations | **Microsoft accounts** | **Any Entra ID Tenant + Personal Microsoft accounts** | **allowedTenants** = `consumers, <tenant-id-1>, <tenant-id-2>` |
| **Several organizations**, no personal accounts | **Microsoft accounts** (it uses the shared `common` endpoint) | **Multiple Entra ID tenants**, or Any Entra ID Tenant + Personal | **allowedTenants** = `<tenant-id-1>, <tenant-id-2>` (no `consumers`) |

Source: How to register an app in Microsoft Entra ID (https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-register-app), Validation differences by supported account types (https://learn.microsoft.com/en-us/entra/identity-platform/supported-accounts-validation).

### Why it works this way

- **"Multitenant" in the name of the Entra ID option is misleading**: it signs in the people of **one** tenant, the one in **tenantId** (all addresses Gebo.ai uses contain it). It is called multitenant because it also works with a multitenant registration of another tenant (second row).
- The Entra ID option needs the tenant **GUID**: Gebo.ai builds the expected issuer `https://login.microsoftonline.com/<tenantId>/v2.0` from it, and Microsoft always writes the GUID there. A domain name makes every login fail.
- The Microsoft accounts option signs in through `https://login.microsoftonline.com/common/...`. With a **single-tenant** registration Microsoft refuses it with **AADSTS50194** ("isn't configured as a multitenant application. Usage of the /common endpoint isn't supported"). So it needs a multitenant or personal-enabled registration.
- Through `common`, any work or personal account can authenticate at Microsoft. Gebo.ai then admits only the tokens whose tenant is listed in **allowedTenants**: personal accounts are the tenant `9188040d-6c67-4c5b-b112-36a304b66dad`, which you write `consumers`.
- With the Entra ID option, people from outside the tenant get in only as **guests** (B2B) of your tenant; otherwise Microsoft answers **AADSTS50020**.
- Apps that accept personal accounts have stricter rules: at most **2 client secrets**, at most **100** redirect URIs, no wildcards or query strings in redirect URIs, v2 access tokens only.
- The account type "Personal accounts only" has not been verified with Gebo.ai: for personal accounts use **Any Entra ID Tenant + Personal Microsoft accounts** and `allowedTenants = consumers`.

### The labels on screen

The current Entra admin center shows **Supported account types** as a drop-down with short labels; many screenshots, and some tenants, still show four radio buttons with the older labels:

| Current drop-down label | Older radio-button label | signInAudience |
| --- | --- | --- |
| **Single tenant only - <your tenant>** | Accounts in this organizational directory only (<tenant> only - Single tenant) | `AzureADMyOrg` |
| **Multiple Entra ID tenants** | Accounts in any organizational directory (Any Microsoft Entra ID tenant - Multitenant) | `AzureADMultipleOrgs` |
| **Any Entra ID Tenant + Personal Microsoft accounts** | Accounts in any organizational directory (Any Microsoft Entra ID tenant - Multitenant) and personal Microsoft accounts (e.g. Skype, Xbox) | `AzureADandPersonalMicrosoftAccount` |
| **Personal accounts only** | Personal Microsoft accounts only | `PersonalMicrosoftAccount` |

## Part A. In Microsoft Entra: register Gebo.ai

### A.1 Who does what, and the console addresses

Every step is done in the **Microsoft Entra admin center** (`https://entra.microsoft.com`); the same objects are in the Azure portal (`https://portal.azure.com`) under **Microsoft Entra ID**. Entra links carry no tenant: they open in the directory you are signed in to. If you have access to several tenants, switch with the **Settings** (gear) icon in the top bar before you start. Links to the pages of one app need its **Application (client) ID** in place of `<client-id>`.

| Step | Who | Direct address (menu path in the steps) |
| --- | --- | --- |
| A.2 Find the tenant ID | Global Reader or more | `https://entra.microsoft.com/#view/Microsoft_AAD_IAM/ActiveDirectoryMenuBlade/Overview` |
| A.3 Register the app | Application Developer or more | `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationsListBlade` (list); new registration `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/CreateApplicationBlade` (not confirmed in Microsoft's docs) |
| A.4 to A.7 App pages (Overview, Certificates & secrets, API permissions, Token configuration) | the app owner, or Cloud Application Administrator | `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationMenuBlade/~/Overview/appId/<client-id>`; replace `Overview` by `Credentials`, `CallAnAPI`, `TokenConfiguration`, `Authentication` (not confirmed in Microsoft's docs) |
| A.6 Tenant-wide admin consent | Cloud Application Administrator or Application Administrator | API permissions page of the app, or Enterprise apps > the app > **Permissions** |
| A.8 Enterprise app, assignment | Cloud Application Administrator or app owner | `https://entra.microsoft.com/#view/Microsoft_AAD_IAM/StartboardApplicationsMenuBlade/~/AppAppsPreview` |
| A.9 Conditional Access | the administrator of your Conditional Access policies | Entra ID > **Conditional Access** > **Policies** (no direct link in the docs) |

### A.2 Find the tenant ID

Needed for **tenantId** (Entra ID option) and for **allowedTenants** (Microsoft accounts option with organizations). Source: How to find your tenant ID (https://learn.microsoft.com/en-us/entra/fundamentals/how-to-find-tenant).

1. In the Entra admin center open **Entra ID** > **Overview** (`https://entra.microsoft.com/#view/Microsoft_AAD_IAM/ActiveDirectoryMenuBlade/Overview`), tab **Properties**. The **Tenant ID** is a GUID with a copy button next to it. In the Azure portal: **Microsoft Entra ID** > **Properties**.
2. The same value appears later on the app's Overview as **Directory (tenant) ID** (A.4).
3. For other organizations (allowedTenants), ask their administrator for their tenant ID.

### A.3 Register the application

Source: How to register an app in Microsoft Entra ID (https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-register-app).

1. Sign in to `https://entra.microsoft.com` as at least **Application Developer**; switch to the right tenant if needed (Settings icon).
2. Browse to **Entra ID** > **App registrations** (`https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationsListBlade`) and click **New registration**.
3. **Name**: `Gebo.ai`. People see it on the consent prompt; you can change it later.
4. **Supported account types**: as decided in *Which Microsoft option to choose*. For the usual company case: **Single tenant only - <your tenant>**.
5. **Redirect URI (optional)**: leave it **empty** now (the Gebo.ai Code does not exist yet; Part C adds it). If you prefer to fill it, choose the platform **Web** and type the placeholder `http://localhost:12999/login/oauth2/code/pending`: Part C replaces it.
6. Click **Register**. The app's **Overview** page opens.

### A.4 Copy the IDs from the Overview

1. On **Overview** copy the **Application (client) ID** (for the Gebo.ai **Client ID**) and the **Directory (tenant) ID** (for **tenantId**). The **Object ID** is not needed.
2. Optional: **Branding & properties** (logo, home page, terms of service, privacy statement, publisher domain). A verified publisher reduces the "unverified" warning on the consent prompt of multitenant apps.

> **Note:** New app registrations are hidden from the users' **My Apps** page. To show Gebo.ai there: **Entra ID** > **Enterprise apps** > the app > **Properties** > **Visible to users?** = **Yes**.

### A.5 Create the client secret

Source: Add and manage application credentials (https://learn.microsoft.com/en-us/entra/identity-platform/how-to-add-credentials).

1. In the app open **Certificates & secrets** > tab **Client secrets** > **New client secret**.
2. **Description**: for example `gebo-2026-12` (the month helps rotation). **Expires**: the default is "Recommended: 180 days (6 months)"; a custom lifetime can reach **24 months**; Microsoft recommends **less than 12 months**. Your tenant may impose a shorter maximum.
3. Click **Add**. Copy the **Value** column **at once**: it is "never displayed again after you leave this page". The **Secret ID** next to it is **not** the secret.

> **Warning: Write the expiry date in your calendar.** When the secret expires, every login fails with **AADSTS7000222**.
> Rotation: before the expiry, add a second secret, put its Value in Gebo.ai (Setup > Security > Single signon > **Modify** > **Secret key** > **Save**), test a login, then delete the old secret. Apps that accept personal accounts can have at most two secrets.

> **Security:** The secret lets anyone pose as Gebo.ai to Microsoft. Keep it in a password manager; never send it by e-mail or chat. It goes only into the Gebo.ai **Secret key** field (stored encrypted).

### A.6 API permissions and consent

Gebo.ai asks the scopes `openid profile email offline_access`. Declare them as **delegated** Microsoft Graph permissions so that consent can be granted in advance. Sources: Configure an application to access a web API (https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-configure-app-access-web-apis), Grant tenant-wide admin consent (https://learn.microsoft.com/en-us/entra/identity/enterprise-apps/grant-admin-consent), Configure how users consent (https://learn.microsoft.com/en-us/entra/identity/enterprise-apps/configure-user-consent).

1. In the app open **API permissions** > **Add a permission**. The panel *Request API permissions* opens: tab **Microsoft APIs** > **Microsoft Graph** > **Delegated permissions**.
2. Under **OpenId permissions** tick **email**, **offline_access**, **openid** and **profile**, then **Add permissions**.
3. The **Configured permissions** table now lists them under Microsoft Graph, type **Delegated**. **User.Read** is there by default: Gebo.ai does not use it; keep it or remove it.

#### Who consents

The first time a person signs in, Microsoft asks consent for these permissions, unless an administrator has already granted it for the whole tenant. What happens depends on the tenant's **User consent settings** (Entra ID > **Enterprise apps** > **Consent and permissions** > **User consent settings**, `https://entra.microsoft.com/#view/Microsoft_AAD_IAM/ConsentPoliciesMenuBlade/~/UserSettings`):

- If people may consent, each one sees *Permissions requested* once and clicks **Accept** (D.2).
- If user consent is off, or **Assignment required** is on (A.8, which turns user consent off for the app), people see *Need admin approval*: an administrator must grant consent for the tenant first.
1. To grant it (Cloud Application Administrator or Application Administrator): in **API permissions** click **Grant admin consent for <your tenant>** and confirm with **Yes**. The **Status** column shows "Granted for <your tenant>".
2. Same result from the enterprise application: **Enterprise apps** > the app > **Permissions** > **Grant admin consent for <your tenant>**.

### A.7 Token configuration: the claims Gebo.ai reads

Sources: Optional claims (https://learn.microsoft.com/en-us/entra/identity-platform/optional-claims), Optional claims reference (https://learn.microsoft.com/en-us/entra/identity-platform/optional-claims-reference), ID token claims reference (https://learn.microsoft.com/en-us/entra/identity-platform/id-token-claims-reference). Gebo.ai reads from the v2 ID token: `oid` (the permanent id of the person, the same for every app), `tid` (the tenant), `preferred_username` (the login name, normally the user principal name) and `email`.

- No optional claim is strictly required: on the v2 endpoint the `email` scope, which Gebo.ai always asks, is enough for Microsoft to send the `email` claim when the person has a mail address.
- **Recommended with Match users by = E-mail**: app > **Token configuration** > **Add optional claim** > token type **ID** > tick **email** > **Add**. If the portal proposes to turn on the matching Microsoft Graph permission, accept.
- **A member without a mail address** (no `mail` attribute, no mailbox) gets no `email` claim, and Gebo.ai refuses the login ("Missing email attribute"). Either set the person's e-mail in Entra, or use **Match users by = Login name** (`preferred_username`, for example `anna@your-company.com`). Decide before inviting users: the mode cannot change once users are bound to the configuration.
- Microsoft warns that `email`, `upn` and `preferred_username` can change and must not be used for authorization. Gebo.ai uses them only at the **first** login, then binds the user to `oid`; the Microsoft accounts option also admits only the tenants you listed, because each organization's admins decide its e-mail values.

### A.8 Restrict who can sign in (enterprise application)

By default every member of the tenant can sign in at Microsoft (Gebo.ai still requires the invitation, D.1). To let Microsoft itself refuse the others, require assignment. Sources: Restrict your app to a set of users (https://learn.microsoft.com/en-us/entra/identity-platform/howto-restrict-your-app-to-a-set-of-users), Manage users and groups assignment (https://learn.microsoft.com/en-us/entra/identity/enterprise-apps/assign-user-or-group-access-portal).

1. Open **Entra ID** > **Enterprise apps** > **All applications** (`https://entra.microsoft.com/#view/Microsoft_AAD_IAM/StartboardApplicationsMenuBlade/~/AppAppsPreview`) and click the app (same name as the registration; it was created with the registration in its home tenant, or at the first consent in another tenant).
2. **Properties** > **Assignment required?** = **Yes** > **Save**. User consent is then not possible for this app: grant admin consent (A.6).
3. **Users and groups** > **Add user/group** > select the users or groups > **Assign**.
4. People not assigned get **AADSTS50105**. Global Administrators are not subject to the assignment requirement.

### A.9 Optional: Conditional Access

Source: Conditional Access: target resources (https://learn.microsoft.com/en-us/entra/identity/conditional-access/concept-conditional-access-cloud-apps).

1. **Entra ID** > **Conditional Access** > **Policies** > **New policy**. Under **Target resources** choose **Select resources** and select the Gebo.ai app; under **Grant** require for example multi-factor authentication or a compliant device; under **Session** an optional sign-in frequency.
2. Start in **Report-only**, check the sign-in logs, then turn the policy **On**.
3. Effects in Gebo.ai: a blocked sign-in shows **AADSTS53003**; multi-factor authentication is asked at Microsoft (**AADSTS50076/50079**); with a sign-in frequency, Gebo.ai's renewal fails at that interval and the person signs in again.

### A.10 Guests and other organizations

- **Entra ID option**: people from outside sign in only if they are **invited as guests** of your tenant (otherwise **AADSTS50020**; an external account that is not a guest and must do MFA gets **AADSTS90072**). Their token carries your tenant, so Gebo.ai accepts it.
- **Entra ID option with the app registered in another tenant** (registration "Multiple Entra ID tenants"): the customer's administrator grants consent once by opening `https://login.microsoftonline.com/<tenant-id>/adminconsent?client_id=<client-id>` with **their** tenant ID; then **tenantId** in Gebo.ai is the customer's tenant ID.
- **Microsoft accounts option with organizations in allowedTenants**: each organization needs the app in its tenant, created by user consent at the first login or by its administrator through the same admin consent address. Otherwise its people get **AADSTS65001**, *Need admin approval* or **AADSTS90094**.

## Part B. In Gebo.ai: add the login configuration

### B.1 Open the single sign-on section

1. Sign in to Gebo.ai as an administrator: `http://localhost:12999/ui/login`.
2. In the side menu click **Setup** (address `http://localhost:12999/ui/admin-setup`), then the tab **Security** ("Users & groups, single sign-on and administrative API keys").
3. Click the card **Single signon, oauth2 authentication**. The panel **Oauth2 security settings** lists the configurations already present, with the columns **Id**, **Provider name**, **Description**, **Users matched by** and **Users**.
4. Click **Oauth2 config** (the "+" button). The dialog *Insert new OAUTH2 Authentication/Integration infos* opens, with a *Security warning*: the client data are stored encrypted, and a wrong configuration can stop some users from signing in.
5. In **Provider** choose the option picked in the chapter *Which Microsoft option to choose*: **Microsoft Entra Id multitenant auth provider (for private organizations)** (your organization, described in the table below), or **Microsoft accounts auth provider (personal accounts and the organizations you list)** (personal accounts and listed organizations, B.2b).

### B.2 Fill in the fields

| Field | What to enter | Example |
| --- | --- | --- |
| **Description** | The text of the **button on the login page**: write what people recognise. Up to 120 characters. | `Company Microsoft Entra ID` |
| **Code** | Read-only. Empty now; Gebo.ai creates it at **Save** as `<provider>-<random id>`. It is part of the redirect address. | `microsoft_multitenant-a514baf2-...` |
| **Provider** | Chosen in B.1; cannot be changed after the first save. | Microsoft Entra Id multitenant auth provider (for private organizations) |
| **Configuration purpose** | **Authentication** (people sign in to Gebo.ai). *Integration client* is for connections of Gebo.ai to other systems and never appears on the login page. | **Authentication** |
| **Match users by** | **E-mail**: the `email` claim becomes the Gebo.ai username; every person needs a mail address in Entra (A.7). **Login name**: the `preferred_username` claim, normally the user principal name (`anna@your-company.com`), becomes the username; it works also for people without a mailbox. | **E-mail**, or **Login name** if some people have no mail address |
| **Accepted audiences** | Leave **empty**: Gebo.ai then accepts only tokens issued to the Client ID below. Fill it only to also accept other applications of the same provider (for example the office plugins): enter **their client ids together with this Client ID**, separated by commas. | empty |
| **Client ID** * | The **Application (client) ID** of the app registration (Overview, A.4): a GUID. | `11111111-2222-3333-4444-555555555555` |
| **Secret key** * | The **Value** of the client secret (A.5), not its **Secret ID**. Paste it exactly, with no spaces or line breaks before or after. | the secret |
| **tenantId** ("Microsoft entra organization tenantId") | The **Directory (tenant) ID** of the organization whose people sign in (A.2): a **GUID**. Not the domain name: with `your-company.onmicrosoft.com` Microsoft signs people in, but Gebo.ai refuses every login, because Microsoft always writes the GUID in the token issuer. | `aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee` |

> **Note:** Under **Oauth2 provider custom attributes** each field is labelled with its technical name (for example `realm`, `serverUrl`, `tenantId`); the line under it explains it. Every custom attribute is required.

### B.2b The Microsoft accounts option: what changes

If you chose **Microsoft accounts auth provider (personal accounts and the organizations you list)**, fill the same dialog with these differences. The same app registration can serve both options (with the account type "Any Entra ID Tenant + Personal Microsoft accounts"): create one Gebo.ai configuration per option if you need both buttons.

| Field | Entra ID option (above) | Microsoft accounts option |
| --- | --- | --- |
| **Description** | `Company Microsoft Entra ID` | `Microsoft accounts` |
| **Code** (at Save) | `microsoft_multitenant-<random id>` | `microsoft-<random id>` |
| **Provider** | Microsoft Entra Id multitenant auth provider (for private organizations) | Microsoft accounts auth provider (personal accounts and the organizations you list) |
| **Match users by** | **E-mail** or **Login name** | **E-mail** (a personal account's address) or **Login name** |
| **Client ID**, **Secret key** | Application (client) ID, secret Value | the same values (same app registration, or another one with the right account type) |
| Custom attribute | **tenantId**: the GUID of your tenant | **allowedTenants** ("Who may sign in, comma separated: consumers for personal Microsoft accounts, and the tenant id of each organization to admit"): `consumers` for personal accounts, plus the **tenant ID** (GUID) of each organization to admit, separated by commas. Example: `consumers, aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee`. Only organizations: their tenant IDs without `consumers`. |

> **Important:** The Microsoft accounts option signs in through Microsoft's shared `common` endpoint, where any personal or work account can authenticate. Gebo.ai then admits a token **only if its tenant is listed** in allowedTenants (personal accounts belong to the tenant `9188040d-6c67-4c5b-b112-36a304b66dad`, written `consumers`). An organization not listed is refused **by Gebo.ai** even after Microsoft signed the person in.
> The field is required: for personal accounts only, write `consumers`.

### B.3 Save

1. Click **Save** (it is active once the required fields are filled). The configuration appears in the list with its **Id** (the Code).
2. The configuration is active at once, with no restart: the login page shows its button the next time it is opened. Do not test it yet: the provider does not know the redirect address until Part C.

### B.4 Copy the redirect URL

1. In the list click **Modify** on the row. The dialog *Editing OAUTH2 Authentication/Integration infos* now shows two boxes at the top: **Redirect urls to enable on oauth2 provider** and **Referer urls to enable on oauth2 provider**.
2. Copy the line that ends with `/login/oauth2/code/<Code>`, for example `http://localhost:12999/login/oauth2/code/microsoft_multitenant-a514baf2-d4b0-457b-8165-bf02b4d54a8e`. **This is the only address the provider needs.**
3. Click **Cancel**.

> **Important:** The other lines (`/ui/oauth2-land`, `/ui/chat`, `/` and the two referer URLs) are pages of Gebo.ai itself: the sign-in never sends them to the provider. Registering them does no harm, but it is not needed, and some providers refuse them.
> The addresses are built from the address **you** used to open Gebo.ai. Open the dialog from the address the users use (the public HTTPS name), or replace the host by hand. If Gebo.ai runs on the standard port (no `:port` in the address), the dialog may show a stray colon, `https://gebo.your-company.com:/login/...`: remove the `:` before `/login`.
> The Code changes if the configuration is deleted and created again: then the provider needs the new address.

## Part C. In Microsoft Entra: register the redirect URL

Sources: How to add a redirect URI (https://learn.microsoft.com/en-us/entra/identity-platform/how-to-add-redirect-uri), Redirect URI (reply URL) best practices and limitations (https://learn.microsoft.com/en-us/entra/identity-platform/reply-url).

1. Open the app registration > **Authentication** (`https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationMenuBlade/~/Authentication/appId/<client-id>`). Click **Add a platform** (or **Add Redirect URI**) and choose **Web**. Not *Single-page application*: Gebo.ai's server exchanges the code with the secret.
2. **Redirect URI**: paste the address copied in B.4, for example `http://localhost:12999/login/oauth2/code/microsoft_multitenant-a514baf2-d4b0-457b-8165-bf02b4d54a8e` (in production `https://gebo.your-company.com/login/oauth2/code/...`). One configuration of each option has its own Code: register each address.
3. Leave **Front-channel logout URL** empty (Gebo.ai does not use the Microsoft logout).
4. Under **Implicit grant and hybrid flows** leave **Access tokens** and **ID tokens** **unticked**: Gebo.ai uses the authorization code flow.
5. Click **Configure** (or **Save**). If you entered the placeholder `.../login/oauth2/code/pending` in A.3, remove it from the list of Web redirect URIs and save.

| Rule of Microsoft | What it means for Gebo.ai |
| --- | --- |
| HTTPS, except `http://localhost` | `http://localhost:12999/...` works for a local test; even `http://127.0.0.1` is refused by the portal. In production register `https://...`. |
| Exact match, case-sensitive path | Copy the address from B.4; do not retype it. The port is ignored only for `localhost`. |
| At most 256 characters; no `! $ ' ( ) , ;`; no internationalized domain names | The Gebo.ai address is well within these limits. |
| At most 256 redirect URIs (100 with personal accounts); no wildcards; with personal accounts no query strings | One per Gebo.ai address and Code is enough. |
| Only the `/login/oauth2/code/` line | The other lines of the **Modify** dialog (`/ui/oauth2-land`, `/ui/chat`, `/`, and the referer URLs) are pages of Gebo.ai that Microsoft never redirects to. Entra has no referer setting. |

## Part D. Invite the users and test the login

### D.1 Invite a person (create the Gebo.ai user)

With the default login policy, a person can sign in only if a Gebo.ai user bound to this configuration already exists. The administrator creates it once; the first login completes it.

1. Side menu **Admin** (`http://localhost:12999/ui/admin`) > tab **Users and groups** > **new user**.
2. **Authentication provider**: choose the provider of the configuration of Part B: **Microsoft Entra Id multitenant auth provider (for private organizations)** or **Microsoft accounts auth provider (personal accounts and the organizations you list)**. The field **Login configuration** appears: choose the configuration of Part B (its description and Code).
3. **Username**: with **Match users by: E-mail**, the e-mail address the provider knows the person by (for example `jane.doe@example.com`); with **Login name**, the name the person types at the provider. The line under the field reminds which one the configuration expects.
4. **First name** and **Surname** (required), **E-mail** (optional: the sign-in writes the provider's one), **User roles**: at least **USER**; add **ADMIN** for administrators. No password is asked for single sign-on users.
5. Click **Insert**.

> **Tip:** Usernames are stored in lower case and cannot be changed later. Groups and roles are not read from the provider: add the person to Gebo.ai groups (Admin > Users and groups > groups) to give access to knowledge bases.

### D.2 Test the login

1. Open a **private (incognito) browser window**, so that your administrator session does not interfere, and go to `http://localhost:12999/ui/login`. Under **Login using provider** there is a button with the Description of Part B.
2. Click the button. The browser goes to the provider's sign-in page (`login.microsoftonline.com`): the account picker, then password and multi-factor authentication as your tenant requires.
3. Sign in as the invited person. The first time, if people may consent themselves, Microsoft shows *Permissions requested*: click **Accept**. If they may not, they see *Need admin approval*: an administrator grants admin consent (A.6). The browser comes back to Gebo.ai (`/ui/oauth2-land`, then the chat). The person's e-mail appears at the top of the side menu.
4. In Admin > Users and groups open the user again: **Permanent id at the provider** is now filled. Gebo.ai recognises the person by this id from now on, even if the e-mail changes at the provider. **Clear** lets the person in again if the provider gives them a new id (account recreated).

### D.3 A person who was not invited

A person the provider accepts but Gebo.ai does not know comes back to the login page with this notice:

| Notice | Meaning |
| --- | --- |
| *Access refused* "Your identity provider recognised you, but this Gebo.ai installation did not accept the login. Ask an administrator to add your account, with the e-mail address or the login name the provider knows you by." | Any refusal during the sign-in: person not invited, user disabled, username different from the provider value, user bound to another provider or configuration, missing e-mail, token check failed. The exact reason is in the logs (E.3). |
| *Login refused* "The identity provider issued no token this installation can verify for the user: the login configuration <Code> has to be checked..." | The provider accepted, but Gebo.ai can verify none of its tokens: Accepted audiences, issuer or keys (E.1). |
| *Wrong login status* "Too slow scripting or network" | More than 10 minutes between the click and the return (slow multi-factor step). Click the button again. |
| *Session expired* | The session ended (provider lifetimes, D.4). Sign in again. |

To let everybody the provider accepts in without inviting them, an operator sets `ai.gebo.security.loginPolicy: TRUST_EVERY_OAUTH_IDENTITY` in `application.yml` (environment variable `AI_GEBO_SECURITY_LOGINPOLICY`) and restarts Gebo.ai. The users created this way get the **USER** role only. Restrict who can sign in at the provider first: with the Entra ID option, set **Assignment required** on the enterprise application and assign the allowed users or groups (A.8); with the Microsoft accounts option, list in allowedTenants only the organizations you want (anyone with a personal account passes when `consumers` is listed).

### D.4 Sessions and logout

- After the sign-in the browser holds the **provider's token**; Gebo.ai renews it with the provider's refresh token shortly before it expires. So the session lasts as long as the provider allows: Gebo.ai asks `offline_access`, so Microsoft returns a refresh token and Gebo.ai renews the session. It ends when Microsoft stops renewing: the user is disabled, the password is reset or the sessions are revoked, a Conditional Access sign-in frequency is reached (A.9), or the refresh token expires.
- A person disabled at the provider, or whose provider session ended, loses the Gebo.ai session at the next renewal (within minutes).
- **Logout** in Gebo.ai ends the Gebo.ai session only. The person stays signed in at the provider: the next click on the button may sign them in without asking the password again. Gebo.ai does not call the Microsoft logout: to end the Microsoft session too, the person signs out of Microsoft.
- Several devices or browsers are separate sessions. An administrator can revoke sessions in Admin > Users and groups.

## Part E. Troubleshooting

### E.1 Messages of Microsoft

Microsoft shows its errors on its sign-in page as `AADSTS<number>`. Each code below links to Microsoft's live description (`https://login.microsoftonline.com/error?code=<number>`); the full list is in Microsoft Entra authentication and authorization error codes (https://learn.microsoft.com/en-us/entra/identity-platform/reference-error-codes).

| Symptom or message | Cause | Fix |
| --- | --- | --- |
| AADSTS50011 (https://login.microsoftonline.com/error?code=50011) InvalidReplyTo, "The reply address ... doesn't match the reply addresses configured for the app" | The redirect URI is missing, has another Code, `http` vs `https`, a case difference, or was added as **Single-page application** instead of **Web**. (AADSTS50011 (https://learn.microsoft.com/en-us/troubleshoot/azure/active-directory/error-code-aadsts50011-reply-url-mismatch)) | Add exactly the `/login/oauth2/code/<Code>` address of B.4 under **Authentication** > **Web** (Part C). |
| AADSTS700016 (https://login.microsoftonline.com/error?code=700016) UnauthorizedClient_DoesNotMatchRequest, "The application wasn't found in the directory/tenant" | Wrong Client ID; or, with the Entra ID option, a tenantId where the app does not exist or was never consented. | Check Client ID and tenantId. For an app registered in another tenant: make it multitenant and grant admin consent in the customer tenant (A.10). |
| AADSTS7000215 (https://login.microsoftonline.com/error?code=7000215) "Invalid client secret is provided" | The **Secret ID** was pasted instead of the **Value**, or a typo. | Create a new secret and paste its **Value** (A.5). |
| AADSTS7000222 (https://login.microsoftonline.com/error?code=7000222) InvalidClientSecretExpiredKeysProvided, "The provided client secret keys are expired" | The secret expired. | New secret, then Modify > Secret key > Save in Gebo.ai (A.5). |
| AADSTS50020 (https://login.microsoftonline.com/error?code=50020) UserUnauthorized, "User account ... from identity provider ... does not exist in tenant ... and cannot access the application" | Entra ID option: a person of another tenant, or a personal account, who is not a guest of your tenant. (AADSTS50020 (https://learn.microsoft.com/en-us/troubleshoot/azure/active-directory/error-code-aadsts50020-user-account-identity-provider-does-not-exist)) | Invite the person as a guest (B2B), or use the Microsoft accounts option. |
| AADSTS65001 (https://login.microsoftonline.com/error?code=65001) DelegationDoesNotExist, "The user or administrator hasn't consented to use the application" | Consent missing: user consent is off, or the person belongs to another organization. | Grant admin consent (A.6, A.10). |
| AADSTS90094 (https://login.microsoftonline.com/error?code=90094) AdminConsentRequired, or the prompt *Need admin approval* | User consent is off, or **Assignment required** is on. | Grant admin consent (A.6). |
| AADSTS65004 (https://login.microsoftonline.com/error?code=65004) UserDeclinedConsent | The person clicked **Cancel** on the consent prompt. | Retry and click **Accept**. |
| AADSTS90072 (https://login.microsoftonline.com/error?code=90072) PassThroughUserMfaError | An external account that is not a guest of the tenant cannot satisfy its MFA requirements. | Invite the person as a guest. |
| AADSTS50105 (https://login.microsoftonline.com/error?code=50105) EntitlementGrantsNotFound, "The signed in user isn't assigned to a role for the signed in app" | **Assignment required** = Yes and the person is not assigned. (AADSTS50105 (https://learn.microsoft.com/en-us/troubleshoot/azure/active-directory/error-code-aadsts50105-user-not-assigned-role)) | Enterprise apps > the app > **Users and groups** > assign the person or a group (A.8). |
| AADSTS50194 (https://login.microsoftonline.com/error?code=50194) "Application ... isn't configured as a multitenant application. Usage of the /common endpoint isn't supported" | Microsoft accounts option with a **single-tenant** registration. | Change **Supported account types** (see *Which Microsoft option to choose*), or use the Entra ID option. |
| `unauthorized_client`, "The client does not exist or is not enabled for consumers" | A personal account signs in to an app registered for organizations only. (Microsoft Q&A (https://learn.microsoft.com/en-us/answers/questions/1032203/graph-api-unauthorized-client-the-client-does-not)) | Supported account types **Any Entra ID Tenant + Personal Microsoft accounts**. |
| AADSTS90002 (https://login.microsoftonline.com/error?code=90002) InvalidTenantName, "The tenant name wasn't found" | Typo in tenantId. | Copy the **Directory (tenant) ID** GUID again (A.2). |
| AADSTS53003 (https://login.microsoftonline.com/error?code=53003) BlockedByConditionalAccess | A Conditional Access policy blocks the sign-in. (Troubleshoot Conditional Access (https://learn.microsoft.com/en-us/entra/identity/conditional-access/troubleshoot-conditional-access)) | Review the policy and the sign-in logs (A.9). |
| AADSTS50076 (https://login.microsoftonline.com/error?code=50076) / AADSTS50079 (https://login.microsoftonline.com/error?code=50079) UserStrongAuthClientAuthNRequired / UserStrongAuthEnrollmentRequired | Multi-factor authentication is required, or must be registered first. | The person completes (or registers) multi-factor authentication. |
| AADSTS70011 (https://login.microsoftonline.com/error?code=70011) InvalidScope | A wrong scope in `client.scopes` of `application.yml` (Advanced chapter). | Fix the scope string. |
| AADSTS50034 (https://login.microsoftonline.com/error?code=50034) UserAccountNotFound | Typo in the account, or the person is not in the tenant. | Correct account, or invite the person. |
| AADSTS50126 (https://login.microsoftonline.com/error?code=50126) InvalidUserNameOrPassword | Wrong password. | The person retries or resets the password. |
| AADSTS700054 (https://login.microsoftonline.com/error?code=700054) "Response_type 'id_token' isn't enabled for the application" | Not expected: Gebo.ai uses the authorization code flow. Something requests implicit ID tokens. | Do not enable implicit grant; check the Client ID. |
| The session ends at regular intervals | A Conditional Access sign-in frequency, or the refresh token was revoked. | Expected: sign in again; adjust the policy if needed. |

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
| *Access refused*, the log says the token was issued for a tenant "which <Code> does not admit" | Microsoft accounts option: the person's organization (or `consumers`) is not in **allowedTenants**. | Add its tenant ID (or `consumers`) to allowedTenants (B.2b). |
| *Access refused*, the log says "The token issuer ... is not the one of its tenant" | Microsoft accounts option: the token is not a v2 token of its tenant. | Check that the app emits v2 ID tokens (the default of the v2 endpoint Gebo.ai uses). |
| *Access refused* for everybody after Microsoft accepted, Entra ID option | **tenantId** written as a domain name (`your-company.onmicrosoft.com`) instead of the GUID: the issuer never matches. | Write the Directory (tenant) ID GUID (B.2). |
| *Access refused*, the log says "Missing email attribute" | Match users by **E-mail** and the person has no mail address in Entra (no `email` claim). | Set the person's e-mail in Entra, add the optional claim `email` (A.7), or use **Login name** (possible only while no user is bound to the configuration). |
| *Access refused*, the log says "Missing login name attribute" | `preferred_username` absent (it needs the `profile` scope, which Gebo.ai always asks). | Check **API permissions** (A.6) and **Token configuration** (A.7). |

### E.2 Deployment checks

#### Public address, HTTPS and reverse proxy

- The redirect address Gebo.ai sends is built from the request Gebo.ai receives. Behind a reverse proxy that terminates HTTPS, Gebo.ai sees `http://<internal host>:12999` and would send that, which the provider refuses. The proxy must forward the original host and scheme (`Host` or `X-Forwarded-Host`, `X-Forwarded-Proto`, `X-Forwarded-Port`, `X-Forwarded-For`) and Gebo.ai must honour them: Spring Boot property `server.request.header.forwarded.strategy=web-server` (older name `server.forward-headers-strategy=native`). Set it, then check in the browser address bar that the provider receives `redirect_uri=https://<public name>/login/oauth2/code/<Code>`.
- Microsoft accepts `http://` redirect URIs only for `localhost` (the portal refuses even `http://127.0.0.1`): in production serve Gebo.ai over HTTPS on its public name and register that address.
- The sign-in must start and end on the same host name, from the same client IP, with cookies allowed.

#### Provider with an internal certificate authority

Gebo.ai's server calls the provider directly (token, keys, user info). If the provider's certificate is signed by an internal CA, give Gebo.ai a trust store containing the standard CAs plus yours, with the Java options `-Djavax.net.ssl.trustStore=<file> -Djavax.net.ssl.trustStorePassword=<password>`. In the Docker image the Java options are in `JAVA_TOOL_OPTIONS`: setting it replaces the whole value, so repeat the options already there. The image has no shell or keytool: build the trust store on another machine and mount it.

#### Clock

Token times are checked with 60 seconds of tolerance: keep Gebo.ai and the provider synchronised with NTP.

### E.3 Logs

- Application log: Docker `docker logs --tail 300 gebo-monolith-gebo.ai-1`; jar installation `logs/ai.gebo.monolithic.app.log` in the Gebo.ai home folder. A failed sign-in writes `WARN ... OAuth2 login failure` with the exception.
- Security audit log `logs/security-log.jsonl` (Gebo.ai home folder): one event per refused sign-in with a `reason`: `unknownIdentity` (not invited), `noUsernameClaim` (no e-mail or login name from the provider), `userDisabled`, `authProviderMismatch`, `otherLoginConfiguration`, `permanentIdMismatch`, `ambiguousPermanentId`, `notALoginConfiguration`.
- More detail: raise `logging.level.ai.gebo.security` and `logging.level.org.springframework.security` to DEBUG (environment variables `LOGGING_LEVEL_AI_GEBO_SECURITY=DEBUG`, `LOGGING_LEVEL_ORG_SPRINGFRAMEWORK_SECURITY=DEBUG`). Secrets are not written to the logs; tokens may be, at TRACE: never share TRACE logs.

Microsoft side: **Entra ID** > **Enterprise apps** > the app > **Activity** > **Sign-in logs** lists the sign-in attempts to Gebo.ai, with their error codes.

### E.4 Alternative: declare the configuration in application.yml

An operator can declare the configuration in the Gebo.ai configuration file instead of the Setup screen. Advantage: the registration id is chosen, so the redirect address is known before anything is saved (no two-pass flow). The configuration is then read-only in the screen, and a change needs a restart. Protect the file: it holds the secret (or use the environment variable `AI_GEBO_SECURITY_OAUTH2CONFIGS_0_CLIENT_SECRET`).

```
ai:
  gebo:
    security:
      oauth2configs:
        - registrationId: entra-company          # redirect: .../code/entra-company
          description: Company Microsoft Entra ID
          provider: microsoft_multitenant
          configurationType: AUTHENTICATION
          userMatching: EMAIL                    # or LOGIN_NAME
          client:
            clientId: 11111111-2222-3333-4444-555555555555
            secret: <secret value>
            customAttributes:
              tenantId: aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee
        - registrationId: microsoft-accounts     # redirect: .../code/microsoft-accounts
          description: Microsoft accounts
          provider: microsoft
          configurationType: AUTHENTICATION
          userMatching: EMAIL
          client:
            clientId: 11111111-2222-3333-4444-555555555555
            secret: <secret value>
            customAttributes:
              allowedTenants: consumers
```

Redirect address to register at the provider for this example: `https://<gebo.ai address>/login/oauth2/code/entra-company`.

The second entry registers the Microsoft accounts option, with the redirect address `https://<gebo.ai address>/login/oauth2/code/microsoft-accounts`.

## Advanced: an access token for Gebo.ai (application.yml only)

By default Microsoft returns an access token **for Microsoft Graph**, which no other application can verify ("you can't validate tokens for Microsoft Graph ... due to their proprietary format"), so Gebo.ai gives the browser the **ID token** (audience = the Client ID, about one hour, renewed). This needs no step of this chapter. Source: Access tokens (https://learn.microsoft.com/en-us/entra/identity-platform/access-tokens).

Only if you want the session to hold an access token issued **for Gebo.ai** (for example to audience-check the tokens of other applications the same way), an operator can add an API scope of the app. The Gebo.ai form cannot set scopes: this path exists only in `application.yml`, and it has **not been tried** on a real tenant.

1. App registration > **Expose an API** > next to **Application ID URI** click **Add** and accept `api://<client-id>`.
2. **Add a scope**: **Scope name** `access_as_user`, **Who can consent?** **Admins and users**, the admin and user consent display names and descriptions, **State** **Enabled** > **Add scope**.
3. App registration > **Manifest**: set `"requestedAccessTokenVersion": 2` (in the older manifest format `accessTokenAcceptedVersion`). With the default (null or 1) Microsoft issues **v1** tokens, whose issuer `https://sts.windows.net/<tenant-id>/` never matches the one Gebo.ai expects (`https://login.microsoftonline.com/<tenant-id>/v2.0`): Gebo.ai would fall back to the ID token. Apps that accept personal accounts must use 2.
4. In `application.yml`, add the scope to the configuration's client (a wrong scope gives **AADSTS70011**):

```
client:
  scopes: [openid, profile, email, offline_access, api://<client-id>/access_as_user]
```

> **Warning:** Untested combination: with an API scope, the access token is for Gebo.ai and no longer for Microsoft Graph, while Gebo.ai may still call the Microsoft Graph user info address with it. Test the login on a test configuration before using this in production.

## URL references

Every address of Microsoft used in this guide, written out in full. Values between angle brackets (`<tenant-id>`, `<client-id>`, `<Code>`...) are your own. Entra admin center links open in the tenant you are signed in to (switch it with the Settings icon). The tenant-qualified form `https://entra.microsoft.com/<tenant-domain-or-id>/#view/...` (and `https://portal.azure.com/<tenant>/#view/...`) is commonly used but not confirmed in Microsoft's docs.

### Pages of Microsoft

| Page | Address | How to get there |
| --- | --- | --- |
| Microsoft Entra admin center | https://entra.microsoft.com<br>Azure portal: https://portal.azure.com | - |
| App registrations (list) | https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationsListBlade (https://entra.microsoft.com/)<br>the docs also use `.../ApplicationsListBlade/quickStartType~/null/sourceType/Microsoft_AAD_IAM`; Azure portal `https://portal.azure.com/#view/Microsoft_AAD_RegisteredApps/ApplicationsListBlade` not confirmed | **Entra ID** > **App registrations** |
| New registration | https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/CreateApplicationBlade (https://entra.microsoft.com/)<br>not confirmed in the docs | App registrations > **New registration** |
| App: Overview | `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationMenuBlade/~/Overview/appId/<client-id>`<br>not confirmed in the docs (blade name from the portal address bar) | App registrations > the app > **Overview** |
| App: Authentication (redirect URIs) | `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationMenuBlade/~/Authentication/appId/<client-id>`<br>not confirmed in the docs | the app > **Manage** > **Authentication** |
| App: Certificates & secrets | `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationMenuBlade/~/Credentials/appId/<client-id>`<br>not confirmed in the docs | the app > **Manage** > **Certificates & secrets** |
| App: Token configuration | `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationMenuBlade/~/TokenConfiguration/appId/<client-id>`<br>not confirmed in the docs | the app > **Manage** > **Token configuration** |
| App: API permissions | `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationMenuBlade/~/CallAnAPI/appId/<client-id>`<br>not confirmed in the docs | the app > **Manage** > **API permissions** |
| App: Expose an API | `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationMenuBlade/~/ExposeAnAPI/appId/<client-id>`<br>not confirmed in the docs | the app > **Manage** > **Expose an API** |
| App: Manifest | `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationMenuBlade/~/Manifest/appId/<client-id>`<br>not confirmed in the docs | the app > **Manage** > **Manifest** |
| Enterprise applications (all) | https://entra.microsoft.com/#view/Microsoft_AAD_IAM/StartboardApplicationsMenuBlade/~/AppAppsPreview (https://entra.microsoft.com/)<br>Azure portal `https://portal.azure.com/#view/Microsoft_AAD_IAM/StartboardApplicationsMenuBlade/~/AppAppsPreview` not confirmed | **Entra ID** > **Enterprise apps** > **All applications** |
| User consent settings | https://entra.microsoft.com/#view/Microsoft_AAD_IAM/ConsentPoliciesMenuBlade/~/UserSettings (https://entra.microsoft.com/) | Enterprise apps > **Consent and permissions** > **User consent settings** |
| Tenant overview (Tenant ID) | https://entra.microsoft.com/#view/Microsoft_AAD_IAM/ActiveDirectoryMenuBlade/Overview (https://entra.microsoft.com/)<br>Azure portal: Microsoft Entra ID > Properties | **Entra ID** > **Overview** > **Properties** |
| Conditional Access policies | -<br>no direct link in the docs | **Entra ID** > **Conditional Access** > **Policies** |
| Sign-in logs of the app | - | Enterprise apps > the app > **Activity** > **Sign-in logs** |
| Tenant-wide admin consent (for another organization's admin) | `https://login.microsoftonline.com/<tenant-id>/adminconsent?client_id=<client-id>` | - |
| Error code lookup | https://login.microsoftonline.com/error?code=50011<br>replace 50011 with the number after AADSTS | - |
| OIDC discovery, one tenant (Entra ID option) | `https://login.microsoftonline.com/<tenant-id>/v2.0/.well-known/openid-configuration`<br>issuer `https://login.microsoftonline.com/<tenant-id>/v2.0` | - |
| OIDC discovery, common (Microsoft accounts option) | https://login.microsoftonline.com/common/v2.0/.well-known/openid-configuration<br>issuer is a template: `https://login.microsoftonline.com/{tenantid}/v2.0` | - |
| OIDC discovery, organizations | https://login.microsoftonline.com/organizations/v2.0/.well-known/openid-configuration<br>work and school accounts only | - |
| OIDC discovery, consumers | https://login.microsoftonline.com/consumers/v2.0/.well-known/openid-configuration<br>issuer uses the tenant 9188040d-6c67-4c5b-b112-36a304b66dad (pattern documented; address checked on 2026-12-18) | - |
| Authorization endpoint | `https://login.microsoftonline.com/<tenant-id>/oauth2/v2.0/authorize`<br>Microsoft accounts option: `common` in place of `<tenant-id>` | built into Gebo.ai |
| Token endpoint | `https://login.microsoftonline.com/<tenant-id>/oauth2/v2.0/token`<br>Microsoft accounts option: `common` | built into Gebo.ai |
| Signing keys (JWKS) | `https://login.microsoftonline.com/<tenant-id>/discovery/v2.0/keys`<br>Microsoft accounts option: `common` | built into Gebo.ai |
| User info endpoint | https://graph.microsoft.com/oidc/userinfo | built into Gebo.ai |
| Logout endpoint | `https://login.microsoftonline.com/<tenant-id>/oauth2/v2.0/logout`<br>not called by Gebo.ai; Microsoft has no revocation endpoint used by Gebo.ai | from the discovery document |
| Gebo.ai redirect URL to register | `https://<gebo.ai address>/login/oauth2/code/<Code>` | Gebo.ai Setup > Security > Single signon > **Modify** (B.4) |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| How to register an app in Microsoft Entra ID | https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-register-app | A.3, decision chapter: roles, supported account types, My Apps visibility |
| Register an application with the Microsoft identity platform (Microsoft Graph) | https://learn.microsoft.com/en-us/graph/auth-register-app-v2 | pictures of Register an application (older labels) and of Configure platforms |
| Microsoft identity platform docs, media of the web app tutorial (entra-docs repository) | https://github.com/MicrosoftDocs/entra-docs/tree/main/docs/identity-platform/media/web-app-tutorial-01-register-application | picture of Register an application in the admin center (A.3); page web-app-tutorial-01-register-application, now redirected |
| Microsoft identity platform docs, media of "record the identifiers" (entra-docs repository) | https://github.com/MicrosoftDocs/entra-docs/tree/main/docs/identity-platform/media/common-register-application | picture of the app Overview with the client and tenant IDs (A.4) |
| Validation differences by supported account types | https://learn.microsoft.com/en-us/entra/identity-platform/supported-accounts-validation | limits of apps with personal accounts (decision chapter) |
| Convert a single-tenant app to multitenant | https://learn.microsoft.com/en-us/entra/identity-platform/howto-convert-app-to-be-multi-tenant | multitenant registrations, enterprise apps in other tenants (A.10) |
| How to find your tenant ID | https://learn.microsoft.com/en-us/entra/fundamentals/how-to-find-tenant | A.2; picture of Overview > Properties |
| How to add a redirect URI in your application | https://learn.microsoft.com/en-us/entra/identity-platform/how-to-add-redirect-uri | Part C |
| Redirect URI (reply URL) best practices and limitations | https://learn.microsoft.com/en-us/entra/identity-platform/reply-url | Part C rules; picture of the redirect URI validation |
| Add and manage application credentials | https://learn.microsoft.com/en-us/entra/identity-platform/how-to-add-credentials | A.5: secret lifetime, Value vs Secret ID, rotation; picture of Add a client secret |
| Configure an application to access a web API | https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-configure-app-access-web-apis | A.6; pictures of Add a permission, Configured permissions, Grant admin consent |
| Grant tenant-wide admin consent to an application | https://learn.microsoft.com/en-us/entra/identity/enterprise-apps/grant-admin-consent | A.6, A.10: roles, admin consent address; picture of Enterprise app > Permissions |
| Configure how users consent to applications | https://learn.microsoft.com/en-us/entra/identity/enterprise-apps/configure-user-consent | A.6; picture of the User consent settings |
| Understanding Microsoft Entra application consent experiences | https://learn.microsoft.com/en-us/entra/identity-platform/application-consent-experience | pictures of Permissions requested (D.2) and Need admin approval (A.6) |
| Optional claims | https://learn.microsoft.com/en-us/entra/identity-platform/optional-claims | A.7: Token configuration, email claim |
| Optional claims reference | https://learn.microsoft.com/en-us/entra/identity-platform/optional-claims-reference | A.7 |
| ID token claims reference | https://learn.microsoft.com/en-us/entra/identity-platform/id-token-claims-reference | A.7: oid, tid, preferred_username, email |
| Restrict your app to a set of users | https://learn.microsoft.com/en-us/entra/identity-platform/howto-restrict-your-app-to-a-set-of-users | A.8: Assignment required |
| Manage users and groups assignment to an application | https://learn.microsoft.com/en-us/entra/identity/enterprise-apps/assign-user-or-group-access-portal | A.8; picture of Users and groups |
| Conditional Access: target resources | https://learn.microsoft.com/en-us/entra/identity/conditional-access/concept-conditional-access-cloud-apps | A.9; picture of a new policy with Select resources |
| Troubleshoot Conditional Access | https://learn.microsoft.com/en-us/entra/identity/conditional-access/troubleshoot-conditional-access | AADSTS53003 (E.1) |
| Configure an application to expose a web API | https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-configure-app-expose-web-apis | Advanced chapter; picture of Expose an API |
| Quickstart: Call a web API that is protected by the Microsoft identity platform | https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-web-api-dotnet-protect-app | Advanced chapter; picture of the Add a scope panel (page formerly web-api-tutorial-01-register-app) |
| Access tokens | https://learn.microsoft.com/en-us/entra/identity-platform/access-tokens | Graph tokens cannot be validated, v1 vs v2 issuer, discovery addresses (Advanced chapter, URL references) |
| Microsoft Entra authentication and authorization error codes | https://learn.microsoft.com/en-us/entra/identity-platform/reference-error-codes | every AADSTS code of E.1 |
| Error AADSTS50011 (reply URL mismatch) | https://learn.microsoft.com/en-us/troubleshoot/azure/active-directory/error-code-aadsts50011-reply-url-mismatch | E.1 |
| Error AADSTS50020 (user from an identity provider that does not exist in the tenant) | https://learn.microsoft.com/en-us/troubleshoot/azure/active-directory/error-code-aadsts50020-user-account-identity-provider-does-not-exist | E.1 |
| Error AADSTS50105 (user not assigned) | https://learn.microsoft.com/en-us/troubleshoot/azure/active-directory/error-code-aadsts50105-user-not-assigned-role | E.1 |
| Microsoft Q&A 1032203: "The client does not exist or is not enabled for consumers" | https://learn.microsoft.com/en-us/answers/questions/1032203/graph-api-unauthorized-client-the-client-does-not | E.1 |
