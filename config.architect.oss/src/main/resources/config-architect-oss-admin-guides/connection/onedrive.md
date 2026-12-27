# Gebo.ai: OneDrive connection guide

Index OneDrive for work or school folders and files in Gebo.ai knowledge bases

The guide writes http://localhost:12999 as the address of Gebo.ai, the one of a local installation: use the address of this installation in its place.

## How to use this guide

The guide has four parts, to be followed in order:

| Part | Where | Who | Result |
| --- | --- | --- | --- |
| **A** | the external system (vendor) | its administrator | an account and a credential (key, token, secret) for Gebo.ai |
| **B** | Gebo.ai > Setup | Gebo.ai administrator | the external system configured and its connection tested |
| **C** | Gebo.ai > Admin > Knowledge bases & projects | Gebo.ai administrator | a data source published in a knowledge base, verified in the chat |
| **D** | both | both | troubleshooting: symptom, cause, fix, and tests |

Conventions: **bold** marks the exact labels of buttons, menus and fields as they appear on screen; `monospaced text` marks values to type, addresses and commands; *italics* mark page titles and quoted messages. Replace the example values (`your-company`, `gebo-reader`, `example...`) with yours.

## Overview

Gebo.ai reads OneDrive through Microsoft Graph, the Microsoft 365 API, and turns the folders and files you choose into documents of a Gebo.ai knowledge base. Once published, the chat answers questions with those contents and cites them.

OneDrive has no Gebo.ai integration of its own: the **SharePoint/OneDrive** integration reads it (Setup section **Microsoft Sharepoint integration**, data source entry **+sharePoint/oneDrive**), and one system per tenant reads both. The *SharePoint connection guide* covers SharePoint.

| Item | Details |
| --- | --- |
| Which OneDrive | **OneDrive for work or school** (OneDrive for Business, part of Microsoft 365) only. A **personal** OneDrive (outlook.com or live.com accounts) cannot be reached: the application permissions Gebo.ai uses exist only for work or school accounts. |
| How a OneDrive appears | Gebo.ai does not look up a OneDrive by user name. It shows the drives returned by the tenant's **drives listing** (as *OneDrive: <name>*) and the sites returned by the **sites listing**; a user's OneDrive appears only if one of them includes it. Check your tenant with A.8; C.9 declares a missing one by drive ID. |
| What Gebo.ai reads | Folders and files, recursively from what you select (PDF, Office files, text, images...). Not read: sharing links, versions, comments, the *Shared with me* view, permissions. |
| Credential | A Microsoft Entra **application registration** with a **client secret**, and the Microsoft Graph **application** permissions **Files.Read.All** and **Sites.Read.All** with **admin consent**. |
| Not supported | Certificates, federated credentials and user sign-in (delegated access); the *Selected* permissions (A.4); personal OneDrive; national clouds. |
| Large folders | Folders with more than about 200 items, or tenants with many users, may be listed and indexed only partially (Gebo.ai reads the first page of each Microsoft listing). Select sub-folders in that case. |
| Live search in the chat | Not available for this source: the chat answers from the published contents. |

> **Security:** Files.Read.All as an application permission reads **the OneDrive of every employee** and every SharePoint site of the tenant: Microsoft describes it as "Allows the app to read all files in all site collections without a signed in user".
> OneDrive permissions are not copied into Gebo.ai: the access list of the data source (C.5) decides who reads the files in the chat. Index a person's OneDrive only with the owner's and your data protection officer's agreement, and tick **Contains personal data** (A.6).

#### Before you start

- A Microsoft 365 tenant (the commercial, global cloud) whose users have OneDrive.
- People with the Microsoft Entra roles of A.1: an Application Developer for the registration and a **Privileged Role Administrator** or **Global Administrator** for the admin consent.
- A SharePoint Administrator or a Reports reader to find the OneDrive addresses (A.6).
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).
- Outgoing HTTPS from the Gebo.ai server to the Microsoft 365 hosts (B.2).

## Part A. In Microsoft Entra ID: register the Gebo.ai application

Gebo.ai signs in to Microsoft 365 as an **application**, not as a user: you register an application in Microsoft Entra ID (the identity service of Microsoft 365), give it a **client secret** and the read-only Microsoft Graph **application permissions**, and an administrator grants **admin consent**. The result is three values for Gebo.ai: the tenant ID, the client ID and the secret value.

### A.1 Who does what

| Step | Minimum Microsoft Entra role | Notes |
| --- | --- | --- |
| A.2 Register the application | **Application Developer** | Register an application (https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-register-app) |
| A.3 Create the client secret | an owner of the application, or **Application Developer** | the secret value is shown only once |
| A.4 Add the Microsoft Graph application permissions | **Cloud Application Administrator** | Configure access to web APIs (https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-configure-app-access-web-apis) |
| A.5 Grant admin consent | **Privileged Role Administrator** or **Global Administrator** | Cloud Application Administrator and Application Administrator can consent to any API *except* the Microsoft Graph application permissions (Grant admin consent (https://learn.microsoft.com/en-us/entra/identity/enterprise-apps/grant-admin-consent)) |
| Read the tenant ID | **Global Reader** (or the application Overview page) | Find your tenant ID (https://learn.microsoft.com/en-us/entra/fundamentals/how-to-find-tenant) |

All the pages are in the **Microsoft Entra admin center** at `https://entra.microsoft.com`. The Azure portal (`https://portal.azure.com` > **Microsoft Entra ID** > **App registrations**) shows the same pages. Current Microsoft documentation uses the menu **Entra ID** > **App registrations**; older screenshots, including some below, show *Identity > Applications > App registrations*: it is the same page.

### A.2 Register the application

1. Sign in to `https://entra.microsoft.com` as at least an Application Developer.
2. If you have access to several tenants, use the **Settings** icon (gear) in the top menu to switch to the tenant that owns the OneDrive accounts you want to index.
3. Browse to **Entra ID** > **App registrations** and select **New registration**.
4. **Name**: a meaningful name, for example `Gebo.ai OneDrive connector`. Microsoft: "App users can see this name, and you can change it at any time".
5. **Supported account types**: choose the single-tenant option, labelled **Single tenant only - <your tenant>** in the current admin center and *Accounts in this organizational directory only* in older versions. Gebo.ai always signs in to one tenant. Do not choose an option with personal Microsoft accounts: the application permissions Gebo.ai uses exist only for work or school accounts.
6. **Redirect URI**: leave it empty. Gebo.ai signs in without a browser and never uses a redirect.
7. Select **Register**.
8. The **Overview** page of the application opens. Copy two values: **Application (client) ID**, for the Gebo.ai field **Client ID**, and **Directory (tenant) ID**, for the Gebo.ai field **Tenant ID**. Both are GUIDs such as `aaaabbbb-0000-cccc-1111-dddd2222eeee`.

Other places that show the tenant ID (Find your tenant ID (https://learn.microsoft.com/en-us/entra/fundamentals/how-to-find-tenant)): **Entra ID** > **Overview** > **Properties** > **Tenant ID**; in the Azure portal **Microsoft Entra ID** > **Properties** > **Tenant ID**; PowerShell `Connect-AzAccount; Get-AzTenant`; Azure CLI `az account tenant list`. In Gebo.ai always type the GUID, not the domain name (`your-company.onmicrosoft.com`).

### A.3 Create the client secret

The client secret is the password of the application. Source: Add credentials (https://learn.microsoft.com/en-us/entra/identity-platform/how-to-add-credentials), tab *Add a client secret*.

1. In **App registrations** select the application, then **Certificates & secrets** > **Client secrets** > **New client secret**.
2. **Description**: for example `gebo-ai-2026-12`, so that you recognize it when you rotate it.
3. **Expires**: the panel proposes *Recommended: 180 days (6 months)*. Microsoft: "Client secret lifetime is limited to two years (24 months) or less" and "Microsoft recommends that you set an expiration value of less than 12 months."
4. Select **Add**.
5. Copy the secret **Value** at once: "This secret value is never displayed again after you leave this page." Copy the column **Value**, **not** the column *Secret ID*: the Secret ID is only the identifier of the secret, and Microsoft refuses it with `AADSTS7000215: Invalid client secret is provided`.
6. Write the expiry date in your operations calendar: when the secret expires Gebo.ai stops reading (see A.7).

> **Important:** Gebo.ai supports **only the client secret**. Certificates, federated credentials, managed identities and user sign-in (delegated access) cannot be used with this integration.
> Microsoft recommends certificates or federated credentials for production (Add credentials (https://learn.microsoft.com/en-us/entra/identity-platform/how-to-add-credentials)): with a client secret, keep the expiry short, rotate the secret and consider a Conditional Access location policy (all in A.7).

### A.4 Add the Microsoft Graph application permissions

Source: Configure an application to access a web API (https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-configure-app-access-web-apis), section *Application permission to Microsoft Graph*.

1. Sign in as at least a Cloud Application Administrator. In **Entra ID** > **App registrations** select the application.
2. Select **API permissions** > **Add a permission** > **Microsoft Graph**.
3. Choose **Application permissions** ("Your application runs as a background service or daemon without a signed-in user"). **Not** *Delegated permissions*: Gebo.ai has no signed-in user, so delegated permissions are never used.
4. In **Select permissions** type `Sites`, expand **Sites** and tick **Sites.Read.All** ("Read items in all site collections").
5. Type `Files`, expand **Files** and tick **Files.Read.All** ("Read files in all site collections").
6. Select **Add permissions**.
7. The table **Configured permissions** now lists both permissions with **Type** *Application* and **Status** *Not granted for <tenant>* until A.5. Check the **Type** column: a permission added as *Delegated* is the most common mistake.

| Permission (Application) | Needed | Why Gebo.ai needs it |
| --- | --- | --- |
| **Sites.Read.All** | yes, always | Listing the sites of the tenant is allowed **only** with this permission (List sites (https://learn.microsoft.com/en-us/graph/api/site-list?view=graph-rest-1.0)), and Gebo.ai lists them in the connection test of every save: without it the system cannot be saved, even if you index only OneDrive. It also reads the site pages. |
| **Files.Read.All** | yes (recommended) | The least-privileged permission for drives, folders and file downloads (every OneDrive and document libraries) (List children (https://learn.microsoft.com/en-us/graph/api/driveitem-list-children?view=graph-rest-1.0), Download a file (https://learn.microsoft.com/en-us/graph/api/driveitem-get-content?view=graph-rest-1.0)). |
| *User.Read* (Delegated) | no | Added by default to every new registration. Not used: it can stay or be removed. |
| any write permission | no | Never add them: Gebo.ai only reads. |

> **Warning: Sites.Selected cannot be used.** Microsoft's *Selected* permissions (Sites.Selected, Files.SelectedOperations.Selected) would limit the application to chosen sites, but the Gebo.ai connection test lists all the sites of the tenant, which Microsoft allows only with Sites.Read.All. With Sites.Selected alone the system cannot be saved, or the tree stays empty (Selected permissions overview (https://learn.microsoft.com/en-us/graph/permissions-selected-overview)).
> So the application can read **every** user's OneDrive and every site of the tenant. What Gebo.ai users can then read is decided in Gebo.ai by the data source (Part C).

### A.5 Grant admin consent (mandatory)

Application permissions work only after an administrator consents to them for the whole organization. Sources: Configure access to web APIs (https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-configure-app-access-web-apis), Grant tenant-wide admin consent (https://learn.microsoft.com/en-us/entra/identity/enterprise-apps/grant-admin-consent).

1. Sign in as a **Privileged Role Administrator** or a **Global Administrator**.
2. **Entra ID** > **App registrations** > the application > **API permissions**.
3. Select **Grant admin consent for <tenant name>**. "The Grant admin consent button is disabled if you aren't an admin or if no permissions have been configured for the application."
4. Review the permissions in the confirmation and confirm with **Yes** (or **Accept**).
5. Select **Refresh**. The **Status** column must show a green tick and **Granted for <tenant name>** for both permissions.

Other ways to consent: **Entra ID** > **Enterprise apps** > **All applications** > the application > **Security** > **Permissions** > **Grant admin consent for <tenant>**; or open, as an administrator, the address `https://login.microsoftonline.com/<tenant-id>/adminconsent?client_id=<client-id>`.

> **Note:** Right after the consent Microsoft may still refuse the calls for a few minutes. If the Gebo.ai test fails with 403 just after A.5, wait a few minutes and try again.

### A.6 Find the OneDrive accounts to index

A user's OneDrive is a personal site with the address `https://<tenant name>-my.sharepoint.com/personal/<user folder>`, where the user folder is the user principal name with `.`, `@` and `,` replaced by `_` (for example `admin@example.com` gives `admin_example_com`) (Get a list of all user OneDrive URLs (https://learn.microsoft.com/en-us/sharepoint/list-onedrive-urls)).

1. Sign in to the Microsoft 365 admin center as a SharePoint Administrator or Reports reader and open the **OneDrive usage** report: `https://admin.microsoft.com/#/reportsUsage/OneDriveSiteUsage`.
2. Scroll to the table: the **URL** column has the OneDrive address of each user. **Export** downloads it as a CSV file.
3. If the report shows codes instead of names, clear *In all reports, display deidentified names for users, groups, and sites* in the Reports settings of the admin center.
4. Alternative in SharePoint Online PowerShell:

```
Get-SPOSite -IncludePersonalSite $true -Limit all `
  -Filter "Url -like '-my.sharepoint.com/personal/'"
```

- A OneDrive exists only after its owner opened it once, unless it was pre-provisioned: "Unless OneDrive accounts are pre-provisioned, the URL isn't created until a user accesses their OneDrive for the first time."
- The address changes when the user principal name changes ("the OneDrive URL will automatically change if the user's UPN changes"); the drive ID does not.
- Prefer a shared location: documents meant for many people are better kept in a SharePoint team site library than in one person's OneDrive. They stay governed and survive the departure of the owner.
- Agree the indexing with the OneDrive owner and, for personal data, with your data protection officer.

### A.7 Secret expiry and rotation

An expired secret stops every read with `AADSTS7000222: InvalidClientSecretExpiredKeysProvided - The provided client secret keys are expired.` (error codes (https://learn.microsoft.com/en-us/entra/identity-platform/reference-error-codes)). The **Expires** column of *Certificates & secrets* shows the date. Before it:

1. Create a **second** client secret on the same application (A.3) and copy its **Value**.
2. In Gebo.ai give the system an identity with the new value (B.4). The save tests it.
3. Publish a small data source, or wait for the next scheduled check, and check that it completes.
4. In Entra, **Certificates & secrets**: delete the old secret with the trash icon of its row.

Emergency revocation: delete the secret in *Certificates & secrets*. Gebo.ai stops reading at once; the contents already indexed stay in the knowledge bases until you delete the data sources.

#### Hardening (optional)

- **Conditional Access for workload identities** can block the application when it signs in from outside known IP ranges (it needs Microsoft Entra Workload ID Premium licences; "Block access is the only available option") (Conditional Access for workload identities (https://learn.microsoft.com/en-us/entra/identity/conditional-access/workload-identity)). If you use it, include the public outgoing IP address of the Gebo.ai server in the allowed location, or the token requests fail with `AADSTS53003`.
- Review the sign-ins of the application: **Entra ID** > **Monitoring & health** > **Sign-in logs** > **Service principal sign-ins**, filtered by the application.
- Mark the data sources that hold personal data (**Contains personal data**, Part C) and agree with the data owners which OneDrive accounts and sites to share: the permission reads all users' files and all site collections (permissions reference (https://learn.microsoft.com/en-us/graph/permissions-reference)).

### A.8 Hand over and test the values

#### Values for the Gebo.ai administrator

| Entra label | Example | Gebo.ai field (Part B) |
| --- | --- | --- |
| **Directory (tenant) ID** | `aaaabbbb-0000-cccc-1111-dddd2222eeee` | **Tenant ID** |
| **Application (client) ID** | `00001111-aaaa-2222-bbbb-3333cccc4444` | **Client ID** |
| client secret **Value** | about 40 characters, for example `Abc8Q~example-client-secret-value` | **Secret key** |
| secret expiry | 2027-06-18 | your operations calendar |

> **Security:** Hand the secret value over through a password manager or another secure channel, never by plain email or chat.

#### Test the values before using them

These commands make the same calls as the Gebo.ai connection test: a token request with the client secret (client credentials flow (https://learn.microsoft.com/en-us/entra/identity-platform/v2-oauth2-client-creds-grant-flow)), then the list of the sites and drives. Run them from the Gebo.ai server (see D.3), so that the network path is the same.

```
TENANT='<tenant-id>'; CLIENT='<client-id>'; SECRET='<secret value>'
# 1. token request (the secret must be URL-encoded: --data-urlencode does it)
curl -s -X POST "https://login.microsoftonline.com/$TENANT/oauth2/v2.0/token" \
  --data-urlencode "client_id=$CLIENT" \
  --data-urlencode "client_secret=$SECRET" \
  --data-urlencode "scope=https://graph.microsoft.com/.default" \
  --data-urlencode "grant_type=client_credentials"
#    expected: {"token_type":"Bearer",...,"access_token":"eyJ0..."}
#    an error answer has "error_description":"AADSTS...": see Part D
 
# 2. copy the access_token value, then list sites and drives like the Gebo.ai test
TOKEN='<access_token value>'
curl -s -H "Authorization: Bearer $TOKEN" \
  "https://graph.microsoft.com/v1.0/sites?\$select=displayName,webUrl"
curl -s -H "Authorization: Bearer $TOKEN" "https://graph.microsoft.com/v1.0/drives"
 
# 3. the OneDrive of one user: its personal site, then the site's default library
curl -s -H "Authorization: Bearer $TOKEN" \
  "https://graph.microsoft.com/v1.0/sites/<tenant>-my.sharepoint.com:/personal/<user_folder>"
curl -s -H "Authorization: Bearer $TOKEN" \
  "https://graph.microsoft.com/v1.0/sites/<site-id>/drive?\$select=id,name,webUrl"
# 4. the first folders and files of that drive
curl -s -H "Authorization: Bearer $TOKEN" \
  "https://graph.microsoft.com/v1.0/drives/<drive-id>/root/children"
```

The same test in Windows PowerShell:

```
$body = @{
  client_id     = '<client-id>'
  client_secret = '<secret value>'
  scope         = 'https://graph.microsoft.com/.default'
  grant_type    = 'client_credentials'
}
$t = Invoke-RestMethod -Method Post -Body $body `
  -Uri 'https://login.microsoftonline.com/<tenant-id>/oauth2/v2.0/token'
$h = @{ Authorization = "Bearer $($t.access_token)" }
(Invoke-RestMethod -Headers $h -Uri 'https://graph.microsoft.com/v1.0/sites').value |
  Select-Object displayName, webUrl
(Invoke-RestMethod -Headers $h -Uri 'https://graph.microsoft.com/v1.0/drives').value |
  Select-Object name, webUrl
```

- A token but **403** on `/sites`: Sites.Read.All is missing or not consented (A.4, A.5).
- To see the permissions inside the token paste it in Microsoft's decoder jwt.ms (https://jwt.ms): the claim `roles` must list `Sites.Read.All` and `Files.Read.All`. No `roles` claim means that no application permission was consented.
- Any `AADSTS` code can be looked up at `https://login.microsoftonline.com/error?code=<number>`.

## Part B. In Gebo.ai: add the Microsoft 365 system

> **Important:** There is no separate OneDrive section in Gebo.ai: OneDrive and SharePoint share **one** integration, the Setup section **Microsoft Sharepoint integration** and one kind of system. The system you create here reads both.
> If a system already exists for the same Microsoft 365 tenant (for example created for SharePoint), do not create a second one: go to Part C.

### B.1 Open Gebo.ai and the Setup area

Every step of this part is done in the Gebo.ai web interface with a Gebo.ai **administrator** account (a user with the ADMIN role). A normal user does not see the Setup and Admin entries of the side menu.

1. Open a browser on a computer that can reach the Gebo.ai server and go to `http://localhost:12999` (the local installation; on a server use its address, for example `https://gebo.your-company.com`).
2. Sign in with the administrator account. The home page is the chat; the side menu on the left lists **Chat**, **Human in the loop**, **Notifications**, **Setup**, **Admin** and **Api Keys/MCP**. If the side menu is collapsed, open it with the menu button (three lines) at the top left.
3. Click **Setup** (address `http://localhost:12999/ui/admin-setup`). The page **Choose a setup section** shows the setup groups as tabs: *Platform*, *AI Models, agents & interoperability*, *Security*, *Enterprise integrations*, *Knowledge & chat*, *External search*. Each tab shows how many of its sections are already completed (for example *5/11*).
4. Open the tab **Enterprise integrations** ("Filesystems and enterprise systems whose contents can be indexed"). A green tick marks the sections that already have at least one system configured; the pencil icon marks those still to do.
5. Click the section **Microsoft Sharepoint integration** ("Configure Gebo.ai to access your Microsoft Sharepoint cloud or on premise installations"). The page shows the breadcrumb *Setup home > Microsoft Sharepoint integration*, the link **Back to setup home page** and the panel **Setup company Microsoft Sharepoint systems** with the button **+ Sharepoint system** and the table of the systems already configured.

> **Note:** If the section **Microsoft Sharepoint integration** is missing from the tab, the module of this integration is not installed in your Gebo.ai edition or deployment: ask whoever installed Gebo.ai.

The table of the systems has the columns **Config code**, **Description** and **System type** (`CLOUD_VERSION` for a Microsoft 365 system) and an **Edit system** button on each row. The section shows the green tick once at least one system exists.

> **Note:** The section description still mentions "on premise installations", but only SharePoint Online (Microsoft 365) can be connected: SharePoint Server 2019 and Subscription Edition installed on your own servers are not supported.

### B.2 Create the system

Click **+ Sharepoint system**. The dialog **Create SharePoint/OneDrive system configuration** opens, with the buttons **Create** (enabled when the form is valid) and **Cancel**.

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | no | A name for this system, for example `Company Microsoft 365 (SharePoint and OneDrive)` (prefilled "Sharepoint/OneDrive system", max 120 characters). Help: "Enter the description of the SharePoint/OneDrive system." |
| **Sharepoint version** | yes | **Cloud version**, the only choice, already selected. No address is asked: Gebo.ai reaches Microsoft 365 through Microsoft Graph. |
| **Tenant ID** | yes | The **Directory (tenant) ID** GUID (A.2). Help, as shown: "Oauth2 tenant identifier for you organization microsoft "entra" product (to be retrieved in microsoft cloud admin console)". |
| **Client ID** | yes | The **Application (client) ID** GUID (A.2). |
| **Secret key** | yes | The client secret **Value** (A.3), not the Secret ID. The box has two lines: paste the value without spaces or line breaks before or after it. |

The three credential fields are grouped under **Microsoft oauth2 app registration infos for Gebo.ai**, with the text "Please go to your organization Microsoft Azure Administrative section or Microsoft Entra Administrative section, add a new app for this Gebo.ai installation, note the client-id, tenant-id, and client-secret and report them here". Part A is exactly that procedure.

> **Important:** The calls are made **by the Gebo.ai server**, not by your browser. The server needs outgoing HTTPS (port 443) to `login.microsoftonline.com` (token), `graph.microsoft.com` (Microsoft Graph) and the hosts Microsoft redirects file downloads to, normally `<tenant>.sharepoint.com` and `<tenant>-my.sharepoint.com`. Microsoft keeps the full list in Microsoft 365 URLs and IP address ranges (https://learn.microsoft.com/en-us/microsoft-365/enterprise/urls-and-ip-address-ranges); do not allow fixed IP addresses, they change.
> Gebo.ai uses the global Microsoft 365 endpoints: national clouds (GCC High, DoD, 21Vianet) cannot be configured.

### B.3 Click Create: the connection test

When you click **Create**, Gebo.ai stores the credential as an encrypted **identity** (a secret: only its code is written on the system record), then **tests the connection** to Microsoft 365: it asks Microsoft Entra ID for a token with the tenant ID, client ID and secret, then lists the drives and the sites of the tenant through Microsoft Graph. If the test fails the dialog stays open, shows the error and nothing is saved; fix the values and click **Create** again. If the test passes the dialog closes and the system appears in the table with its generated **Config code**.

> **Tip:** Every later **Save** of the system re-runs the same connectivity test. When a save is refused, read the message: the system is not saved precisely because the credential or the address does not work any more.

Two details of this integration:

- The identity is stored **before** the test. When the test fails the system is not created, but the identity stays: each failed attempt leaves an unused identity behind. It is harmless and no system uses it.
- The two listings (drives and sites) are one test: if Microsoft refuses either of them, the system cannot be saved.

Errors are shown under the form as **Exception during operation:** followed by the message of Microsoft. The most common:

| Message (after "Exception during operation:") | Usual cause | See |
| --- | --- | --- |
| `AADSTS7000215: Invalid client secret is provided.` | the Secret ID was pasted instead of the Value, or the value is truncated or has a line break | A.3 |
| `AADSTS7000222: ... The provided client secret keys are expired.` | secret expired | A.7 |
| `AADSTS700016: ... The application wasn't found in the directory/tenant.` | wrong Client ID, or a Tenant ID of another tenant | A.2 |
| `AADSTS90002: ... The tenant name wasn't found in the data store.` | Tenant ID mistyped | A.2 |
| "Either scp or roles claim need to be present in the token." | permissions added as Delegated, or admin consent not granted | A.4, A.5 |
| 403 Forbidden, `accessDenied` | Sites.Read.All missing or not consented, or only Sites.Selected | A.4 |
| **Cannot access Sharepoint** | an unexpected error: read the server log | D.5 |

### B.4 Edit the system later

In the systems table **Edit system** opens **Editing sharepoint system**, tab **General settings**, with the buttons **Save**, **Cancel** and **Delete** and the fields **Description**, **Unique Code** (read-only), **Sharepoint version** (read-only) and **Identity used** (the stored Microsoft identities, with a **+** to create a new one). There is no separate test button: every **Save** runs the connection test, so an expired secret or a removed consent blocks even a change of the description until the identity is fixed (see *Rotate the secret* below).

#### Rotate the secret

1. In Entra create the new client secret and copy its **Value** (A.7).
2. In Gebo.ai, **Setup** > **Microsoft Sharepoint integration** > **Edit system** on the row of the system.
3. Next to **Identity used** click **+**. The identity editor opens with the type already set (OAUTH2_STANDARD): type a **Description** (for example "Microsoft 365 Gebo.ai app, secret 2027-06"), then in the panel **Oauth2 registered client** the **Client ID** (unchanged) and the new value in **Secret key**, and in **Oauth2 provider custom attributes** the **tenantId** (unchanged, "Microsoft entra organization tenantId"). Click **Insert**.
4. Select the new identity in **Identity used** and click **Save**: the save tests it. The data sources keep working: they refer to the system, not to the identity.
5. Delete the old secret in Entra.

### B.5 Alternative: declare the system in the configuration file

Whoever installs Gebo.ai can declare the system in `application.yml` instead of the Setup screens; the secret values come from environment variables. A declared system is read-only in the user interface.

```
ai.gebo.secrets.config:
  oauth2-standard:
    - code: msgraph-application
      context-code: SYSTEMS
      secret:
        providerName: microsoft_multitenant
        clientId: ${AZURE_CLIENT_ID}
        secret: ${AZURE_CLIENT_SECRET}
        customAttributes:
          tenantId: ${AZURE_TENANT_ID}
 
ai.gebo.sharepoint:
  systems:
    - code: corporate-sharepoint
      description: Corporate SharePoint Online and OneDrive
      baseUri: https://your-company.sharepoint.com
      sharepointVersion: CLOUD_VERSION   # required
      secretCode: msgraph-application    # required: the code of the identity above
```

A missing `sharepointVersion` or `secretCode` stops Gebo.ai at startup. The Gebo.ai repository document `docs/APPLICATION-YML-SYSTEMS-DATASOURCES-CONFIGURATION.md` describes all the options.

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* contents of a configured system are read, *how often* they are re-checked and *who* can read them in Gebo.ai. This part creates a OneDrive data source and publishes it, so that its contents are converted, indexed and available to the chat.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the dialog **Editing a Knowledge base**, tab **General infos**, type the **Description** (for example "Company knowledge base"). Leave **Used embedding models** empty to use the system default embedding model. The tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**. In **Editing a project or item** type the **Description** (for example "Support and service desk") and click **Save**. The project appears under the knowledge base.

### C.2 Add the OneDrive data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+sharePoint/oneDrive**. The menu lists one entry per kind of source installed (upload files, file systems, the enterprise systems, MCP servers...).
3. The editor **Sharing SharePoint/OneDrive contents** opens with the project already filled in.

> **Note:** In the menu the entry **+sharePoint/oneDrive** has the tooltip "add a Microsoft SharePoint/OneDrive data source". If it is missing, the integration is not installed in your Gebo.ai edition or deployment.

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete**, and the tabs **Settings**, **Security access settings** and **Logs** (enabled after the first save). Tab **Settings**:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **sharepoint system** | yes | The system created in Part B ("Select a sharepoint server"; help "Already configured SharePoint/OneDrive system reference."). It cannot be changed after the first save. |
| **Selected Sharepoint sites/pages/subpages or OneDrive drives/folder/files** | yes | What to share, chosen in the tree selector below (help "Shared sharepoint/OneDrive contents"). It cannot be changed after the first save. |
| **Spaces, pages and subpages organization criterias** | no | A few sentences telling the AI how these contents are organized (what a folder, project or space means, naming conventions). The model reads it when it searches: good criteria give better answers. |
| **Contents updates checks schedule** | no | When Gebo.ai re-reads the source to pick up new, changed and deleted contents. Default: "Not scheduled: this source is re-read only when it is published by hand". See C.4. |
| **Open zip files** | no | Tick it to read the documents inside zip archives: each file of the archive becomes a document under the archive. Damaged archives, or archives over 4 GB, stay one document. |
| **Contains personal data** | no | Tick it when the contents hold personal data (GDPR/NIS2). Data flows starting from this source are then marked as carrying personal data in the compliance register (Admin > Compliance). |

For a OneDrive, describe the folders in the criteria field even if its help speaks of "spaces, pages and sub pages". Example: "OneDrive of the sales director: folder Offers holds one sub-folder per customer, folder Templates the offer templates." Tick **Contains personal data** for a personal OneDrive.

#### Choose the contents in the tree

Click the edit icon (pencil) of **Selected Sharepoint sites/pages/subpages or OneDrive drives/folder/files**. The dialog **Choose elements** opens and browses Microsoft 365 **live**, with the credential of the system you chose: you see exactly what that account can see.

- **Refresh** reloads the tree from the remote system.
- **Selected elements** lists what you ticked so far; the x on an element removes it.
- **Filter the loaded elements** filters the nodes already loaded (it does not search the remote system: expand the branches first).
- Expand a node with its arrow and tick the elements to share. Ticking a container (a folder, a space, a project) shares everything inside it, including what will be added later.
- Click **OK** to copy the selection into the form, **Cancel** to discard it.

```
OneDrive: <drive name>                 a drive of the tenant's drives listing
 +-- (root folder)
      +-- <folder>
      |    +-- <file>
      +-- <file>
Sharepoint site: <user name> https://<tenant>-my.sharepoint.com/personal/<user_folder>
 +-- Documents                         only if the sites listing includes personal sites:
      +-- (root folder)                this library is the user's OneDrive
           +-- <folder> / <file>
```

- Gebo.ai labels **every** drive of the drives listing *OneDrive:*, SharePoint document libraries included: for Microsoft Graph a OneDrive and a document library are both "drives". Use the name and, in SharePoint, the address of the site to recognize them.
- A user's OneDrive may also appear as a *Sharepoint site:* root with the `-my.sharepoint.com/personal/` address: its **Documents** library is the OneDrive.
- Ticking a drive or a folder shares everything below it, including what is added later; ticking files shares only those. You can tick several elements.
- Big folders: if a folder shows fewer items than in OneDrive (more than about 200), tick its sub-folders one by one.
- If the OneDrive you need is in neither form, see C.9.
- After the first save the selection is read-only: you can only mark elements for deletion (*Sign this element for deletion*, area **To be deleted**). To share other contents create another data source.

#### What becomes a document

- One document per **file**, read by the Gebo.ai document readers (PDF, Word, Excel, PowerPoint, text, images...). Zip archives are opened only with **Open zip files**.
- OneNote notebooks have not been verified with this integration: check the publication log if you index folders that contain them.
- At each new publication unchanged files are skipped, changed ones are read again and files deleted in OneDrive are removed from the knowledge base.

### C.4 Keep the contents up to date (schedule)

By default a data source is read only when you publish it by hand. To re-check it automatically click **Edit schedule** next to *Contents updates checks schedule*. The dialog **When should this source be re-checked?** offers the presets **Never**, **Every hour**, **Nightly**, **Twice a day**, **Working days** and **Once a week**; **Add a rule** combines several rules, and *The week at a glance* shows when the checks will run. Click **Confirm**.

- Hourly, daily and weekly times are resolved in the **time zone of the Gebo.ai server**, shown under the week view (for example *Europe/Rome*).
- A scheduled check reads only what changed: unchanged contents are skipped, changed ones are re-indexed, contents deleted at the source are removed from the knowledge base.
- Choose the frequency with the load on OneDrive in mind: big sources are better checked at night.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source. The fieldset **Who can read its contents** decides which Gebo.ai users and groups see the documents of this source in their chats.

- **As the parent**: the data source follows the list of its project and changes when the project list changes. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name* and click **Add to the list**; tick **Read** for each entry. With an empty list only the administrators reach the data source.
- The list is applied to the folders and documents **when the source is published**; a later change reaches the documents already indexed at the next publication.

> **Security:** OneDrive permissions and sharing links are **not** copied into Gebo.ai: Gebo.ai reads everything the application can read (every OneDrive of the tenant), and this list is the only thing that decides who reads those documents in Gebo.ai. For a personal OneDrive keep the list as small as possible.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears at once under the project in the knowledge base tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!** ("Saves and let these contents be available in knowledge base for LLMs"). A publication job starts: Gebo.ai reads the selected contents, converts them to text, splits them into chunks and indexes them for semantic and full-text search.
3. The **Publishing log** window follows the job: *Published content configuration*, *Start date/time*, *End date/time* and *Status*. The tab **Processes stats** shows, for each phase (Analyzing documents list, Documents tokenization, Semantic indexing...), the received, processed, error, discarded and deleted documents; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. A status *Not processed completely* or error counts above zero mean that some contents could not be read: open **Publication log** and see Part D.
5. Close the log and expand the data source in the tree: the indexed contents are listed under it.

> **Note:** The screenshots of this section come from an earlier release with a horizontal top menu instead of the side menu; the windows and their contents are unchanged. The tab **Logs** of the data source keeps the history of its ingestion jobs.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**. The default chat profile searches every knowledge base you can access; a chat profile limited to some knowledge bases is configured in *Admin > Rag chat profiles*.
2. Ask a question whose answer is only in the OneDrive contents you published, for example: "Which discount did we offer to customer Example Ltd in the 2026 offer?".
3. The answer quotes the contents and cites them. Under the answer, **Found docs** lists the documents used (open them with their link) and **AI Called functions** lists the search tools the AI used.

> **Note:** A live search of OneDrive from the chat is not available for this source: with the application credential Gebo.ai uses it returns no results. The chat answers from the published contents, so publish (and schedule) the data sources you need.

### C.8 Change or remove the data source

- Open the data source from the tree to change its description, criteria, schedule or access list, then **Save** (and **Publish!** to apply an access-list change to the documents already indexed).
- The system and the selected contents cannot be changed after the first save: to share different contents create another data source.
- **Delete** removes the data source together with its documents, their vectors and its ingestion records. The contents in the remote system are never touched: Gebo.ai only reads.

### C.9 Advanced: a OneDrive missing from the tree

When a user's OneDrive is in neither listing, whoever installs Gebo.ai can declare the data source in `application.yml` by **drive ID**: Gebo.ai then opens the drive directly. Only drives can be declared this way, not SharePoint sites. Check the result in your tenant: this path depends on the Microsoft Graph answers of your tenant.

1. Find the drive ID with the calls marked `# 3` in A.8: the personal site of the user by its address, then its default library (`/sites/<site-id>/drive`). The `id` of the answer is the drive ID (it looks like `b!t18F8ybsHUq1z3...`). For a single folder, take the `id` of the folder from the call marked `# 4` (or from `/drives/<drive-id>/root:/Projects/2026`).
2. Declare the data source:

```
ai.gebo.sharepoint:
  datasources:
    - code: sales-onedrive-offers
      description: Sales OneDrive - offers
      systemCode: corporate-sharepoint          # the code of the SharePoint/OneDrive system
      parentProjectCode: <project unique code>  # the project that holds the data source
      paths:
        - path: b!xQ3zDriveId                    # a whole drive
          folder: true
        - path: b!xQ3zDriveId/01ABCDEFITEMID     # one folder (a file: folder: false)
          folder: true
```

3. Restart Gebo.ai and publish the data source from the knowledge base tree as in C.6.

Gebo.ai refuses a wrong declaration at startup with one of these messages:

| Startup message | Fix |
| --- | --- |
| "only OneDrive drives are declarable here, not SharePoint sites: create a site-backed source in the admin UI" | The path names a site: use its drive ID, or create the data source in Part C. |
| "a OneDrive path starts with the drive id, as in driveId/itemId" | The drive ID is empty. |
| "a OneDrive path is driveId/itemId: Microsoft Graph addresses drive items by id, not by folder name" | A folder name or path was written: use the item ID. |
| "a drive is a folder, declare it folder: true or name an item id" | A whole drive was declared with `folder: false`. |

Use drive IDs, not OneDrive addresses: the address changes when the user principal name changes, the ID does not. The Gebo.ai repository document `docs/APPLICATION-YML-SYSTEMS-DATASOURCES-CONFIGURATION.md` describes all the options.

## Part D. Troubleshooting

### D.1 Microsoft 365 and OneDrive problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| A user's OneDrive is not in the tree | Gebo.ai shows only what the tenant's drives and sites listings return (their first page); it does not look up a OneDrive by user. | Check with the calls of A.8; declare the drive by ID (C.9). |
| `404 itemNotFound` for a user's drive | The OneDrive was never provisioned: the user never opened it. | Ask the user to open OneDrive once, or pre-provision it. |
| A personal OneDrive (outlook.com, live.com) cannot be connected | Application permissions do not exist for personal Microsoft accounts. | Only OneDrive for work or school is supported. |
| A declared OneDrive source stops reading after a rename of the user | The OneDrive address changes with the user principal name. | Declare drives by ID, not by address (C.9). |
| The OneDrive of a person who left disappears | The tenant's OneDrive retention policy deleted it after the account was removed. | Move the files to index to a SharePoint site before the offboarding. |
| Only part of a big OneDrive folder is indexed | Microsoft returns about 200 items per listing and Gebo.ai reads the first one. | Tick the sub-folders one by one. |
| The chat never returns live OneDrive search results | The live search is not available with the application credential. | Publish the contents: the chat answers from the knowledge base. |
| Users read in the chat files of a colleague's OneDrive | OneDrive permissions are not imported. | Restrict the **Security access settings** of the data source (C.5). |
| `AADSTS7000215: Invalid client secret is provided.` | The Secret ID was pasted instead of the Value; the value is truncated or has a line break; the secret belongs to another application. | Create a new secret, copy the **Value** column and paste it cleanly in **Secret key** (B.2, or B.4 for an existing system). |
| `AADSTS7000222: InvalidClientSecretExpiredKeysProvided` | The secret expired. | Rotate it (A.7, B.4). |
| `AADSTS700016: UnauthorizedClient_DoesNotMatchRequest` | Wrong Client ID, or Tenant ID of another tenant. | Copy both again from the application **Overview** (A.2). |
| `AADSTS90002: InvalidTenantName` | Tenant ID mistyped, or a tenant of a national cloud. | Copy the **Directory (tenant) ID** GUID again. Only the global Microsoft 365 cloud is supported. |
| `AADSTS7000112: UnauthorizedClientApplicationDisabled` | The application is disabled in Enterprise apps. | **Entra ID** > **Enterprise apps** > the application > **Properties**: enable the sign-in. |
| `AADSTS53003: BlockedByConditionalAccess` | A Conditional Access policy for workload identities blocks the IP address of the Gebo.ai server. | Add the server's outgoing IP address to the allowed named location, or exclude the application from the policy (A.7). |
| 401 or 403: "Either scp or roles claim need to be present in the token." | Permissions added as **Delegated**, or admin consent not granted. | Add the **Application** permissions (A.4), **Grant admin consent** (A.5), check the `roles` claim of the token (A.8). |
| 403 Forbidden `accessDenied` on sites or pages | Only Files.Read.All consented, or only Sites.Selected. | Add and consent **Sites.Read.All** (A.4, A.5). |
| 403 just after granting the consent | Microsoft has not propagated the consent yet. | Wait a few minutes and try again: Gebo.ai asks a new token at each operation. |
| **Grant admin consent** is disabled (grey) | You are not an administrator allowed to consent, or no permission is configured. | Sign in as Privileged Role Administrator or Global Administrator (A.1). |
| The save is refused with an error about the drives, while the token works | The connection test lists the drives and the sites together; if Microsoft refuses the drives listing the system cannot be saved. | Run the `/v1.0/drives` call of A.8 from the server and send its answer to whoever supports your Gebo.ai installation. |
| **Cannot access Sharepoint** | An unexpected error during the test. | Read the Gebo.ai log (D.5): the full error is there. |
| Publication fails at the start, log "Connectivity with Sharepoint system gone wrong" | The secret expired or was deleted, or the consent was removed after the setup. | Fix the credential (A.7, B.4) and publish again. Documents already indexed are kept. |
| **429 Too Many Requests** (with a `Retry-After` header) | Microsoft Graph throttling: big publications, hourly schedules. | Gebo.ai waits and retries as Microsoft asks. Check less often (nightly), split very big data sources (throttling (https://learn.microsoft.com/en-us/graph/throttling)). |
| **503** or **504** | Microsoft service temporarily unavailable. | Publish again later. |
| `403 Forbidden` with `insufficient_claims` | A Conditional Access policy on the resource. | Review the Conditional Access policies with the Entra administrator (Graph errors (https://learn.microsoft.com/en-us/graph/errors)). |
| Listing works but file downloads fail behind a firewall or proxy | Microsoft answers each download with a redirect to another host (for example `<tenant>.sharepoint.com`, `<tenant>-my.sharepoint.com`, `*.files.1drv.com`). | Allow the Microsoft 365 hosts (Microsoft 365 URLs (https://learn.microsoft.com/en-us/microsoft-365/enterprise/urls-and-ip-address-ranges)). |
| "PKIX path building failed" behind a TLS-inspecting proxy | The proxy re-signs Microsoft's certificates with a company authority that Java does not trust. | Import the company root certificate into the Gebo.ai truststore (D.4), or exclude the Microsoft hosts from inspection. |

### D.2 Network, certificates and general problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Unknown host" / the host cannot be resolved | The Gebo.ai server cannot resolve the name (`localhost` from inside Docker, a name only in your PC's hosts file or VPN). | Use a DNS name the server resolves, the container name on a shared Docker network, or `host.docker.internal` for a service on the Docker host. Test from the server (D.3). |
| "Cannot connect" / connection refused / timeout | Wrong port, firewall, Microsoft 365 down, an outbound proxy is required. | Test the address with curl from the Gebo.ai server or container (D.3). For a corporate proxy start Gebo.ai with `-Dhttps.proxyHost=proxy.your-company.com -Dhttps.proxyPort=3128 -Dhttp.nonProxyHosts="localhost\|*.internal"` in `JAVA_TOOL_OPTIONS`. |
| TLS error: "PKIX path building failed" / "unable to find valid certification path" | Microsoft 365 uses a self-signed certificate or one signed by an internal certificate authority that the Java runtime of Gebo.ai does not trust. | Import the CA certificate into a truststore and start Gebo.ai with `-Djavax.net.ssl.trustStore=/certs/truststore.p12 -Djavax.net.ssl.trustStorePassword=...` (see D.4). Never disable certificate checks. |
| TLS error: "No subject alternative names matching ..." | The certificate does not contain the host name typed in Gebo.ai. | Use the host name written in the certificate, or have the certificate reissued with that name. |
| The save of the system is refused although nothing changed | Every save re-tests the connection: the credential expired or was revoked, or the remote system is unreachable now. | Read the message, renew the credential (Part A), update the identity, save again. |
| Publication status *Not processed completely*, error counts above zero | Some contents could not be read (permissions removed, files too big or damaged, remote errors). | Open the tab **Publication log** of the Publishing log window (or the tab **Logs** of the data source) and read the messages; fix the cause and publish again. Contents already indexed are not deleted by a read failure. |
| The chat does not find the contents | The source was saved but not published; the publication is still running; the chat profile does not include the knowledge base; the user is not in the access list. | Check the Publishing log status, the chat profile (Admin > Rag chat profiles) and the Security access settings of the data source (C.5). |

### D.3 Test from the Gebo.ai server

Most connection problems are network problems of the **server**, not of your browser. Run the tests from the machine or container where Gebo.ai runs, so that DNS, proxy and certificates are the same Gebo.ai uses. With the Docker installation:

```
# open a shell in the Gebo.ai container (local Docker installation)
docker exec -it gebo-monolith-gebo.ai-1 sh
# then, inside the container:
curl -sv -X POST https://login.microsoftonline.com/<TENANT_ID>/oauth2/v2.0/token \
  --data-urlencode "client_id=<CLIENT_ID>" --data-urlencode "client_secret=<SECRET_VALUE>" \
  --data-urlencode "scope=https://graph.microsoft.com/.default" \
  --data-urlencode "grant_type=client_credentials"
# if curl is missing in the image, use a curl container on the same Docker network:
docker run --rm --network <gebo-network> curlimages/curl:latest \
  -sI https://graph.microsoft.com
```

- An HTTP status (200, 401, 403, 404...) means that network and TLS work: the problem is the credential, the permissions or the address path.
- No HTTP status ("Could not resolve host", "Connection refused", "timed out", "SSL certificate problem") means DNS, port, firewall, proxy or certificate.
- Use `-k` only to confirm that a problem is the certificate, never as a fix: Gebo.ai always checks certificates.

Reading the result: a JSON answer with `access_token` means network and credential are fine: continue with the Microsoft Graph calls of A.8 to check the permissions. A JSON answer with `error_description` carries an `AADSTS` code: see D.1. No HTTP answer means DNS, firewall, proxy or certificate (D.2).

A corporate proxy is set as in D.2 (`-Dhttps.proxyHost`, `-Dhttps.proxyPort`, `-Dhttp.nonProxyHosts` in `JAVA_TOOL_OPTIONS`): both the token request and the Microsoft Graph calls use these Java settings (Azure SDK for Java proxying (https://learn.microsoft.com/en-us/azure/developer/java/sdk/proxying)).

On the Microsoft side, **Entra ID** > **Monitoring & health** > **Sign-in logs** > **Service principal sign-ins**, filtered by the application, shows every token request of Gebo.ai, refused ones and Conditional Access results included.

### D.4 Trust an internal certificate authority (Docker)

1. Get the certificate of the authority that signed the server certificate (PEM file, for example `company-ca.pem`).
2. Create a truststore that contains the Java default authorities plus yours:

```
cp "$JAVA_HOME/lib/security/cacerts" truststore.p12
keytool -importcert -noprompt -alias company-ca -file company-ca.pem \
  -keystore truststore.p12 -storepass changeit
```

3. Mount it in the `gebo.ai` service of the Docker Compose file and pass it to the Java runtime:

```
services:
  gebo.ai:
    volumes:
      - ./certs/truststore.p12:/certs/truststore.p12:ro
    environment:
      JAVA_TOOL_OPTIONS: >-
        -Djavax.net.ssl.trustStore=/certs/truststore.p12
        -Djavax.net.ssl.trustStorePassword=changeit
```

4. Recreate only the Gebo.ai container (`docker compose up -d --force-recreate --no-deps gebo.ai`) and test again. If `JAVA_TOOL_OPTIONS` already has values, append these to them.

### D.5 Read the Gebo.ai logs

- Docker: `docker logs --tail 300 gebo-monolith-gebo.ai-1`.
- Installation from the jar: the file `logs/ai.gebo.monolithic.app.log` in the Gebo.ai home folder (`GEBO_HOME`).
- More detail: raise the log level of the `ai.gebo.sharepoint` package to DEBUG (Spring Boot property `logging.level.ai.gebo.sharepoint=DEBUG`, for example as the environment variable `LOGGING_LEVEL_AI_GEBO_SHAREPOINT=DEBUG`). Credentials are never written to the logs.
- The tab **Logs** of the data source and the **Publication log** of each publication keep the per-content messages.

## URL references

Every address of Microsoft 365 used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of Microsoft 365

| Page | Address | How to get there |
| --- | --- | --- |
| Microsoft Entra admin center (sign-in) | https://entra.microsoft.com | sign in with the role of A.1; gear icon **Settings** to switch tenant |
| Azure portal (same pages) | https://portal.azure.com | **Microsoft Entra ID** > **App registrations**; **Microsoft Entra ID** > **Properties** for the tenant ID |
| App registrations (list) | https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationsListBlade (https://entra.microsoft.com/)<br>deep link of the admin center: not given in the Microsoft documentation | **Entra ID** > **App registrations** |
| New registration (A.2) | https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/CreateApplicationBlade/quickStartType~/null/isMSAApp~/false (https://entra.microsoft.com/)<br>deep link of the admin center: not given in the Microsoft documentation | **Entra ID** > **App registrations** > **New registration** |
| Application Overview: client ID and tenant ID (A.2) | `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationMenuBlade/~/Overview/appId/<client-id>`<br>deep link of the admin center: not given in the Microsoft documentation | **App registrations** > the application > **Overview** |
| Certificates & secrets (A.3, A.7) | `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationMenuBlade/~/Credentials/appId/<client-id>`<br>deep link of the admin center: not given in the Microsoft documentation | **App registrations** > the application > **Certificates & secrets** > **Client secrets** |
| API permissions and Grant admin consent (A.4, A.5) | `https://entra.microsoft.com/#view/Microsoft_AAD_RegisteredApps/ApplicationMenuBlade/~/CallAnAPI/appId/<client-id>`<br>deep link of the admin center: not given in the Microsoft documentation | **App registrations** > the application > **API permissions** |
| Tenant overview, tab Properties: tenant ID (A.2) | https://entra.microsoft.com/#view/Microsoft_AAD_IAM/TenantOverview.ReactView (https://entra.microsoft.com/)<br>deep link of the admin center: not given in the Microsoft documentation | **Entra ID** > **Overview** > **Properties** |
| Enterprise apps, all applications | https://entra.microsoft.com/#view/Microsoft_AAD_IAM/StartboardApplicationsMenuBlade/~/AppAppsPreview (https://entra.microsoft.com/)<br>deep link of the admin center: not given in the Microsoft documentation | **Entra ID** > **Enterprise apps** > **All applications** |
| Enterprise app permissions: alternative admin consent (A.5) | `https://entra.microsoft.com/#view/Microsoft_AAD_IAM/ManagedAppMenuBlade/~/Permissions/objectId/<object-id>/appId/<client-id>`<br>deep link of the admin center: not given in the Microsoft documentation | **Enterprise apps** > **All applications** > the application > **Security** > **Permissions** |
| Enterprise app properties: enable the sign-in (D.1) | `https://entra.microsoft.com/#view/Microsoft_AAD_IAM/ManagedAppMenuBlade/~/Properties/objectId/<object-id>/appId/<client-id>`<br>deep link of the admin center: not given in the Microsoft documentation | **Enterprise apps** > **All applications** > the application > **Properties** |
| Sign-in logs, service principal sign-ins (A.7, D.3) | https://entra.microsoft.com<br>no direct link: follow the menu path | **Entra ID** > **Monitoring & health** > **Sign-in logs** > tab **Service principal sign-ins** |
| Conditional Access, named locations (A.7, D.1) | https://entra.microsoft.com<br>no direct link: follow the menu path | **Entra ID** > **Conditional Access** > **Named locations** |
| Admin consent address (A.5) | `https://login.microsoftonline.com/<tenant-id>/adminconsent?client_id=<client-id>` | opened in the browser by an administrator |
| Token endpoint (A.8, D.3; used by Gebo.ai) | `https://login.microsoftonline.com/<tenant-id>/oauth2/v2.0/token` | called by Gebo.ai and by the curl and PowerShell tests |
| AADSTS error code lookup (A.8) | `https://login.microsoftonline.com/error?code=<number>` | replace `<number>` with the digits of the AADSTS code |
| jwt.ms token decoder (A.8) | https://jwt.ms | paste the access token, read the claim `roles` |
| Graph: list the sites (A.8; Gebo.ai test and tree) | https://graph.microsoft.com/v1.0/sites<br>A.8 adds `?$select=displayName,webUrl` | curl and PowerShell tests of A.8 |
| Graph: list the drives (A.8; Gebo.ai test and tree) | https://graph.microsoft.com/v1.0/drives | curl and PowerShell tests of A.8 |
| Graph: the personal site of a user (A.8, C.9) | `https://graph.microsoft.com/v1.0/sites/<tenant>-my.sharepoint.com:/personal/<user_folder>` | curl test `# 3` of A.8 |
| Graph: the default library of a site (A.8; Gebo.ai tree) | `https://graph.microsoft.com/v1.0/sites/<site-id>/drive?$select=id,name,webUrl` | curl test `# 3` of A.8 |
| Graph: first folders and files of a drive (A.8) | `https://graph.microsoft.com/v1.0/drives/<drive-id>/root/children` | curl test `# 4` of A.8 |
| Graph: a folder by its path (C.9) | `https://graph.microsoft.com/v1.0/drives/<drive-id>/root:/<folder path>` | C.9, to find the ID of a folder |
| Graph: root and children of a drive or folder (Gebo.ai tree) | `https://graph.microsoft.com/v1.0/drives/<drive-id>/items/<item-id>/children` | called by Gebo.ai; the root is `/drives/<drive-id>/root` |
| Graph: download a file (Gebo.ai publication) | `https://graph.microsoft.com/v1.0/drives/<drive-id>/items/<item-id>/content` | called by Gebo.ai; Microsoft redirects to another host (B.2) |
| Microsoft 365 admin center | https://admin.microsoft.com | sign in as a SharePoint Administrator or Reports reader (A.6) |
| OneDrive usage report: the URL of each OneDrive (A.6) | https://admin.microsoft.com/#/reportsUsage/OneDriveSiteUsage (https://admin.microsoft.com/) | Microsoft 365 admin center > **Reports** > **Usage**, under **OneDrive files** select **View more** |
| Reports settings: deidentified names (A.6) | https://admin.microsoft.com/Adminportal/Home?source=applauncher#/Settings/Services/:/Settings/L1/Reports (https://admin.microsoft.com/Adminportal/Home?source=applauncher) | Microsoft 365 admin center > **Settings** > **Org settings** > **Services** > **Reports** |
| SharePoint admin center (PowerShell alternative of A.6) | `https://<tenant>-admin.sharepoint.com` | the address asked by `Connect-SPOService` |
| The OneDrive of a user (A.6) | `https://<tenant>-my.sharepoint.com/personal/<user_folder>` | column **URL** of the OneDrive usage report |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Register an application with the Microsoft identity platform (Entra) | https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-register-app | A.1, A.2: roles, registration steps |
| Register a Microsoft Entra app and create a service principal | https://learn.microsoft.com/en-us/entra/identity-platform/howto-create-service-principal-portal | picture of the Register an application form (A.2) |
| Register an application with the Microsoft identity platform (Graph) | https://learn.microsoft.com/en-us/graph/auth-register-app-v2 | pictures of the application Overview (A.2) and of Certificates & secrets (A.3) |
| Add and manage application credentials | https://learn.microsoft.com/en-us/entra/identity-platform/how-to-add-credentials | client secret, lifetime, rotation (A.3, A.7); picture of the Add a client secret panel |
| Configure an application to access a web API | https://learn.microsoft.com/en-us/entra/identity-platform/quickstart-configure-app-access-web-apis | application permissions, admin consent (A.4, A.5); pictures of Add a permission, Grant admin consent and the granted status |
| Get access without a user | https://learn.microsoft.com/en-us/graph/auth-v2-service | pictures of the Application permissions picker (A.4) and of the consent dialog (A.5) |
| Grant tenant-wide admin consent to an application | https://learn.microsoft.com/en-us/entra/identity/enterprise-apps/grant-admin-consent | who can consent, the admin consent address (A.1, A.5) |
| How to find your tenant ID | https://learn.microsoft.com/en-us/entra/fundamentals/how-to-find-tenant | the tenant ID (A.2); picture of the Properties page with the Tenant ID |
| Microsoft Graph permissions reference | https://learn.microsoft.com/en-us/graph/permissions-reference | Sites.Read.All, Files.Read.All (A.4, A.7) |
| Overview of Selected permissions | https://learn.microsoft.com/en-us/graph/permissions-selected-overview | why Sites.Selected cannot be used (A.4) |
| List sites | https://learn.microsoft.com/en-us/graph/api/site-list?view=graph-rest-1.0 | the sites listing, Sites.Read.All only (A.4) |
| List drives | https://learn.microsoft.com/en-us/graph/api/drive-list?view=graph-rest-1.0 | the drives listing; work or school accounts only |
| Get drive | https://learn.microsoft.com/en-us/graph/api/drive-get?view=graph-rest-1.0 | the default library of a site, the OneDrive of a user |
| List children of a driveItem | https://learn.microsoft.com/en-us/graph/api/driveitem-list-children?view=graph-rest-1.0 | folder listing, about 200 items per page |
| Download driveItem content | https://learn.microsoft.com/en-us/graph/api/driveitem-get-content?view=graph-rest-1.0 | file downloads and their redirect |
| Use the Microsoft Search API to query data (search-query) | https://learn.microsoft.com/en-us/graph/api/search-query?view=graph-rest-1.0 | live search: not available with the application credential |
| searchRequest resource type | https://learn.microsoft.com/en-us/graph/api/resources/searchrequest?view=graph-rest-1.0 | live search: region required with application permissions |
| Search with application permissions (searchAll concept) | https://learn.microsoft.com/en-us/graph/search-concept-searchall | live search with application permissions |
| OAuth 2.0 client credentials flow | https://learn.microsoft.com/en-us/entra/identity-platform/v2-oauth2-client-creds-grant-flow | the token request (A.8, D.3) |
| Microsoft Entra authentication and authorization error codes | https://learn.microsoft.com/en-us/entra/identity-platform/reference-error-codes | AADSTS codes (B.3, D.1) |
| Microsoft Q&A 1485808: AADSTS7000215 invalid client secret | https://learn.microsoft.com/en-us/answers/questions/1485808/aadsts7000215-invalid-client-secret-provided | Secret ID pasted instead of the Value (D.1) |
| Microsoft Q&A 323082: error calling the REST APIs | https://learn.microsoft.com/en-us/answers/questions/323082/problem-using-postman-to-call-rest-apis-error-desc | AADSTS7000215 (D.1) |
| Microsoft Q&A 1491039: scp or roles claim | https://learn.microsoft.com/en-us/answers/questions/1491039/graphserviceclient-error-either-scp-or-roles-claim | "Either scp or roles claim..." (D.1) |
| Microsoft Q&A 1643692: scp or roles claim | https://learn.microsoft.com/en-us/answers/questions/1643692/either-scp-or-roles-claim-need-to-be-present-in-th | "Either scp or roles claim..." (D.1) |
| Conditional Access for workload identities | https://learn.microsoft.com/en-us/entra/identity/conditional-access/workload-identity | IP restrictions, AADSTS53003 (A.7, D.1) |
| Microsoft Graph throttling guidance | https://learn.microsoft.com/en-us/graph/throttling | 429 and Retry-After (D.1) |
| Microsoft Graph error responses | https://learn.microsoft.com/en-us/graph/errors | 503, 504, insufficient_claims (D.1) |
| Microsoft 365 URLs and IP address ranges | https://learn.microsoft.com/en-us/microsoft-365/enterprise/urls-and-ip-address-ranges | hosts to allow (B.2, D.1) |
| Configure proxying in the Azure SDK for Java | https://learn.microsoft.com/en-us/azure/developer/java/sdk/proxying | proxy settings (D.3) |
| Java Networking and Proxies | https://docs.oracle.com/javase/8/docs/technotes/guides/net/proxies.html | the JVM proxy properties (D.2, D.3) |
| keytool | https://docs.oracle.com/en/java/javase/21/docs/specs/man/keytool.html | importing a certificate into the truststore (D.4) |
| Java Secure Socket Extension (JSSE) reference | https://docs.oracle.com/en/java/javase/21/security/java-secure-socket-extension-jsse-reference-guide.html | truststore properties (D.4) |
| View the list of OneDrive URLs for users in your organization | https://learn.microsoft.com/en-us/sharepoint/list-onedrive-urls | address format, usage report, provisioning (A.6); picture of the OneDrive usage report |
| SharePoint Online Management Shell (download) | https://go.microsoft.com/fwlink/p/?LinkId=255251 | the `Get-SPOSite` alternative of A.6 |
