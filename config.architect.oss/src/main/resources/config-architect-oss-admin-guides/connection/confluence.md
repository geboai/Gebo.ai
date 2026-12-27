# Gebo.ai: Atlassian Confluence connection guide

Index Confluence Cloud and Confluence Data Center pages and attachments in Gebo.ai knowledge bases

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

The Confluence integration reads Confluence spaces through the Confluence REST API and turns their pages and attachments into documents of a Gebo.ai knowledge base. Once published, the chat answers questions with these pages and cites them. Gebo.ai only reads: nothing is ever written to Confluence.

| Item | Details |
| --- | --- |
| Confluence editions | **Confluence Cloud** (sites like `https://your-company.atlassian.net`), option **Cloud version**; **Confluence Data Center / Server** installed on your servers, option **On premise 6.X/7.X versions**. |
| What Gebo.ai reads | The pages you select, with their attachments; for a page selected with its subpages, the whole page tree below it. Page comments are not indexed. |
| Credential (Cloud) | The **e-mail address** of an Atlassian account and a **classic API token** of that account (button **Create API token**). |
| Credential (Data Center) | The **user name and password** of a Confluence account, with HTTP Basic authentication allowed on the server. |
| Not supported | Cloud: scoped API tokens, Atlassian service accounts, OAuth 2.0 apps. Data Center: **personal access tokens** (A.6). |
| What Gebo.ai sees | Exactly what the Confluence account can view, restricted pages included if the account is allowed. Use a dedicated account limited to the spaces you want to share. |
| Live search in the chat | Besides the indexed contents, the AI can search Confluence live with the same account (C.7). |

> **Important: Confluence Cloud: run the compatibility check of A.4 before configuring Gebo.ai.** Atlassian is retiring an older version of the Confluence Cloud interface that this release of Gebo.ai uses to list spaces and read pages. Where it has been retired already, Gebo.ai cannot read the site. The check takes one command and tells you at once.

> **Security:** Gebo.ai reads everything the Confluence account can view, and the chat's live Confluence search uses the same account. Never use an administrator or your personal account: use a dedicated account with view permission only on the spaces to share.

#### Before you start

- Know which Confluence you have: an address ending in `.atlassian.net` is **Confluence Cloud**; an address of your company (for example `https://confluence.your-company.com`) is **Data Center or Server**.
- An account for Gebo.ai and someone who can sign in as that account (Cloud: to create its API token). A Confluence administrator for the permissions; for Cloud organization policies or IP allowlists, an **organization** administrator.
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).
- Network access from the Gebo.ai server to Confluence over HTTPS (Cloud domains: see D.1; internal certificates: see D.4).
- Cloud: a classic API token lasts at most one year and, **from March 1, 2027, is revoked after 90 days without use**: plan a re-check schedule (A.5, C.4).

## Part A. In Confluence: prepare the account and the credential

### A.1 Cloud or Data Center: what you need

|  | Confluence Cloud | Confluence Data Center / Server |
| --- | --- | --- |
| Option in Gebo.ai | **Cloud version** | **On premise 6.X/7.X versions** |
| Base internet address | `https://your-company.atlassian.net`, **without** `/wiki` | the Confluence address with its context path, if any: `https://confluence.your-company.com` or `https://intranet.your-company.com/confluence` |
| User name | the account **e-mail** | the Confluence **user name** (login) |
| Secret | a classic **API token** (A.3) | the account **password** |
| Steps of this part | A.2, A.3, **A.4 (compatibility check)**, A.5 | A.6, A.7, A.8 |

### A.2 Confluence Cloud: the account and its access

#### Choose the account

1. Use a **dedicated, licensed, normal user account**, for example `gebo-reader@your-company.com`. The token carries the permissions of the account that creates it (Manage API tokens (https://support.atlassian.com/atlassian-account/docs/manage-api-tokens-for-your-atlassian-account/)).
2. Do **not** use an Atlassian **service account**: "service accounts can only create and use scoped API tokens", which do not work with Gebo.ai (Atlassian KB (https://support.atlassian.com/atlassian-cloud/kb/401-unauthorized-error-when-service-account-accesses-jira-or-confluence-api/)).
3. Give the account **access to Confluence** on the site: Atlassian Administration (`https://admin.atlassian.com`) > **Directory** > **Users** > the user, or a group with Confluence access (Give users access to apps (https://support.atlassian.com/user-management/docs/give-users-access-to-products/)).

#### Give it view permission on the spaces

1. In each space to index open **Space settings** > **Users** (on sites with space roles also *Confluence settings > Permissions > Space roles*; older sites: *Space settings > Space permissions*). Only space administrators see these pages.
2. Add the account (or a group it belongs to) with the **View** permission, or the **Viewer** role ("Views and comments on content in the space"). No write permission is needed: attachments are readable with View (Space permissions (https://support.atlassian.com/confluence-cloud/docs/what-are-space-permissions/)).

#### Check page restrictions

"No one can view content they're restricted from viewing", and view restrictions pass down to the child pages (Page restrictions (https://support.atlassian.com/confluence-cloud/docs/add-or-remove-page-restrictions/)). If some pages must be indexed:

1. On the restricted page (or its highest restricted parent) open **Share** > **General access**: "Restricted: Only specific people can view or edit".
2. Under **Specific access** add the Gebo.ai account with **Can view**.
3. Space administrators find the restricted pages of a space in **Space settings** > **Content** > **Restricted**.

### A.3 Confluence Cloud: create a classic API token

Every step comes from Manage API tokens for your Atlassian account (https://support.atlassian.com/atlassian-account/docs/manage-api-tokens-for-your-atlassian-account/). It is the same token page as for Jira; Atlassian Cloud pages have no screenshots of these dialogs.

1. Sign in to Atlassian **as the account of A.2** and open `https://id.atlassian.com/manage-profile/security/api-tokens` (also from the avatar: **Account settings** > **Security** > **Create and manage API tokens**).
2. Accounts that sign in with a password or a third-party login first **verify their identity with a one-time passcode e-mailed** to them; single sign-on accounts skip it.
3. Click **Create API token**. Do **not** click **Create API token with scopes**: scoped tokens work only through the Atlassian gateway `https://api.atlassian.com/ex/confluence/<cloudId>`, which Gebo.ai does not call, so they fail with 401.

> **Warning:** If **Create API token** is greyed out, your organization blocks user API tokens: see A.5.

4. Type a name, for example `Gebo.ai Confluence ingestion`.
5. Choose the expiration date: from 1 to 365 days, default one year. Your organization may impose a shorter maximum.
6. Click **Create**, then **Copy to clipboard**. "You can't recover the API token after you're done with this step." Keep it for A.4 and B.2 (field **Confluence cloud api key**).
- Gebo.ai sends the e-mail as user name and the token as password ("Build a string of the form `your_email@domain.com:your_user_api_token`", Basic auth for REST APIs (https://developer.atlassian.com/cloud/confluence/basic-auth-for-rest-apis/)). Never use the account password.
- Paste the token without spaces or line breaks.

### A.4 Before you start: check that your Confluence Cloud still answers the content API

Do this check right after creating the token, **before any step of Part B**. Atlassian is retiring an older version of the Confluence Cloud interface (the "v1" content API) that this release of Gebo.ai uses to list the spaces and read the pages. Atlassian has announced its retirement (deprecation timeline (https://community.developer.atlassian.com/t/update-to-confluence-v1-api-deprecation-timeline/79687)); sites where it has been retired already answer **410 Gone**, and there is no Confluence setting that brings it back. This is a compatibility check of your site with this release of Gebo.ai.

1. Open a terminal on the Gebo.ai server (or in its container, D.3). On Windows PowerShell type `curl.exe` instead of `curl` and write the command on one line.
2. Run this command, replacing `<EMAIL>` with the account e-mail, `<API_TOKEN>` with the token and `your-company` with your site name:

```
curl -s -D - -u "<EMAIL>:<API_TOKEN>" -H "Accept: application/json" \
  "https://your-company.atlassian.net/wiki/rest/api/space?limit=10"
```

3. Read the first line of the answer and the text below it:

| Answer | Meaning | What to do |
| --- | --- | --- |
| `HTTP/2 200` (or `HTTP/1.1 200`) and text starting with `{"results":[` | Your site still answers: Gebo.ai can read it today. | Continue with A.5 and Part B. Repeat the check if Gebo.ai later reports errors. |
| `410` and *This deprecated endpoint has been removed* | Atlassian has retired that interface on your site: **this release of Gebo.ai cannot read this Confluence Cloud site.** | Do not continue with Part B. Contact Gebo.ai support, or wait for a Gebo.ai update that supports it. Nothing you change in Confluence fixes it. |
| `401` | The e-mail or the token is wrong, or the token is scoped. | Check A.2 and A.3 and run the check again. |
| `403` | IP allowlist or blocked API tokens. | See A.5. |
| `404` | Wrong site name. | Use the address you see in the browser. |
| No HTTP line at all | Network, proxy or certificate problem of the server. | See D.2 and D.3. |

> **Warning:** A site that passes the check today can be switched off later by Atlassian. If a Confluence Cloud source that worked starts failing and the Gebo.ai log or this check shows **410**, the cause is the same: contact Gebo.ai support.

Other useful tests with the same token:

```
# 1. who am I: 200 and your account = the credential works
curl -s -u "<EMAIL>:<API_TOKEN>" https://your-company.atlassian.net/wiki/rest/api/user/current
 
# 2. pages of a space (replace KEY with the space key)
curl -s -u "<EMAIL>:<API_TOKEN>" \
  "https://your-company.atlassian.net/wiki/rest/api/content?spaceKey=KEY&limit=5"
 
# 3. the common mistake: /wiki typed in the address doubles it -> 404
curl -s -o /dev/null -w "%{http_code}\n" -u "<EMAIL>:<API_TOKEN>" \
  https://your-company.atlassian.net/wiki/wiki/rest/api/space
```

### A.5 Confluence Cloud: site address, expiry and organization controls

#### Site address

- It is the start of the address in the browser when Confluence is open: `https://your-company.atlassian.net`. Confluence pages are under `/wiki/...`: **do not type** `/wiki` in Gebo.ai, it adds it itself.
- Administrators find it in Atlassian Administration > the organization > **Apps** > **Sites** > the site.

#### Expiry, revocation, rotation

| Topic | Behaviour |
| --- | --- |
| Expiry | From 1 to 365 days, default one year. Organization administrators with Atlassian Guard can impose a shorter maximum (**User API token expiration**, authentication policies (https://support.atlassian.com/security-and-access-policies/docs/authentication-policy-settings-for-your-organizations/)). |
| Unused tokens | "Starting March 1, 2027, Atlassian will automatically revoke any personal API token that hasn't been used for 90 days", even before its expiry date; the owner gets an e-mail 30 days before (changelog (https://developer.atlassian.com/cloud/admin/changelog/), notice of December 4, 2026). |
| What keeps it in use | Gebo.ai uses the token when it reads Confluence: publications, scheduled re-checks, the content tree, the chat's live search. Set a **Contents updates checks schedule** of at least once a month (C.4) and a calendar reminder a few weeks before the expiry date. |
| Revoke | On the API tokens page, **Revoke** next to the token, or **Revoke all API tokens**. |
| Rotate | No rotate button: create a new token, put it in Gebo.ai (B.4), check that Gebo.ai still reads Confluence, then revoke the old one. |

#### Organization controls that can block the token

| Control | Where (Atlassian Administration) | Effect and fix |
| --- | --- | --- |
| **User API tokens** | **Security** > **User security** > **Authentication policies** > the policy > **Edit** > **User API tokens** > **Update** | Blocked: **Create API token** is greyed out and existing tokens stop working. An organization administrator allows user API tokens for the policy of the Gebo.ai account. |
| **API token access** for external users | **Security** > **User security** > **External users** > **API token access** | Blocked: accounts not managed by your organization cannot use tokens (Set API token access (https://support.atlassian.com/security-and-access-policies/docs/set-api-token-access)). |
| **IP allowlists** (Confluence Premium) | **Security** > **Device security** > **IP allowlists** | Add the **public outgoing IP address of the Gebo.ai server**, otherwise every call answers 403 (IP allowlists (https://support.atlassian.com/security-and-access-policies/docs/specify-ip-addresses-for-product-access)). |

### A.6 Confluence Data Center: the account and its permissions

1. Create a dedicated user, for example `gebo-reader`, with a strong password, in a directory that lets it sign in with a password (the internal directory). If people sign in through SAML single sign-on, keep this local account able to use the login form (bypass SAML (https://confluence.atlassian.com/confkb/enable-default-login-page-to-bypass-saml-in-confluence-data-center-957972845.html)).
2. Give it **View** on each space to index: from **Confluence administration** > **Space permissions**, **Individual Spaces** > **Manage Permissions** of the space, or from the space itself (*Space tools > Permissions*) (Assign space permissions (https://confluence.atlassian.com/doc/assign-space-permissions-139460.html)).
3. Click **Edit Permissions** and tick **View** (column *All*) for the user under **Individual Users**, or for a group it belongs to under **Groups**. Leave the other permissions unticked: Gebo.ai only reads.
4. Check page restrictions: a restricted page is invisible to the account unless it is listed in the page **Restrictions** with **Can view** (Page restrictions (https://confluence.atlassian.com/doc/page-restrictions-139414.html)).
5. The tab **Restricted Pages** of the space permissions lists every restricted page of the space.

#### Personal access tokens cannot be used

Confluence Data Center 7.9 and later offers personal access tokens (avatar > **Settings** > **Personal Access Tokens** > **Create token**). They work only as a "Bearer" token, while Gebo.ai signs in with user name and password (Using personal access tokens (https://confluence.atlassian.com/enterprise/using-personal-access-tokens-1026032365.html)). **Do not paste a personal access token into Confluence password**: use the account password.

### A.7 Confluence Data Center: allow basic authentication and avoid lockouts

#### Allow basic authentication on API calls

From Confluence 7.16 an administrator can block user name and password on the REST API. Then every call of Gebo.ai answers **403** "Basic Authentication has been disabled on this instance." (Disabling basic authentication (https://confluence.atlassian.com/enterprise/disabling-basic-authentication-1044776464.html)).

1. As a Confluence administrator open **General Configuration** > **Authentication methods** (called *SSO 2.0* up to version 7.15; check the exact menu in your version).
2. Under **Authentication on API calls** keep **Allow basic authentication on API calls** switched on.
3. If it must stay off for everyone else, an administrator can allow only the Gebo.ai account (allowlist (https://confluence.atlassian.com/enterprise/creating-an-allowlist-when-basic-authentication-is-disabled-1044106574.html)):

```
curl -u "<ADMIN>:<PASSWORD>" -X PUT -H "Content-Type: application/json" \
  -d '{"block-requests": true, "allowed-paths": [], "allowed-users": ["gebo-reader"]}' \
  https://confluence.your-company.com/rest/basicauth/1.0/config
```

#### CAPTCHA after failed logins

By default Confluence asks for a CAPTCHA after 3 failed logins, and then "the REST API endpoints will return a 401 error until the web login is completed". A wrong password saved in Gebo.ai, retried a few times, locks the Gebo.ai account this way (Configuring CAPTCHA for failed logins (https://confluence.atlassian.com/doc/configuring-captcha-for-failed-logins-216957808.html)).

- Settings: **General Configuration** > **Security Configuration** > **Edit**: **CAPTCHA on login** and the maximum authentication attempts allowed.
- Unlock: first fix the password stored in Gebo.ai (B.4), then an administrator opens **User Management**, finds the user and clicks **Reset Failed Login Count**, or the user signs in once in a browser and answers the CAPTCHA (Atlassian KB (https://support.atlassian.com/confluence/kb/authentication_denied-error-when-accessing-confluence-content-via-rest-api-call/)).

### A.8 Confluence Data Center: base address and tests

- Type the address exactly as users open Confluence, **with its context path** if it has one: `https://confluence.your-company.com` or `https://intranet.your-company.com/confluence`. It is the **Base URL** of *General Configuration*; REST answers show it in `_links.base`.
- The option is named after versions 6 and 7. Newer Data Center versions keep the same interface but were not tested with this release: run the tests below first.

From the Gebo.ai server, replacing `<PASSWORD>`:

```
# 1. the Gebo.ai connection test: 200 and a list of spaces
curl -s -u "gebo-reader:<PASSWORD>" \
  "https://confluence.your-company.com/rest/api/space?type=global&limit=5"
 
# 2. headers only: look for X-Seraph-LoginReason (CAPTCHA) or a 403 basic auth message
curl -s -D - -o /dev/null -u "gebo-reader:<PASSWORD>" \
  https://confluence.your-company.com/rest/api/user/current
 
# 3. with a context path
curl -s -u "gebo-reader:<PASSWORD>" \
  "https://intranet.your-company.com/confluence/rest/api/space"
```

## Part B. In Gebo.ai: add the Confluence system

### B.1 Open Gebo.ai and the Setup area

Every step of this part is done in the Gebo.ai web interface with a Gebo.ai **administrator** account (a user with the ADMIN role). A normal user does not see the Setup and Admin entries of the side menu.

1. Open a browser on a computer that can reach the Gebo.ai server and go to `http://localhost:12999` (the local installation; on a server use its address, for example `https://gebo.your-company.com`).
2. Sign in with the administrator account. The home page is the chat; the side menu on the left lists **Chat**, **Human in the loop**, **Notifications**, **Setup**, **Admin** and **Api Keys/MCP**. If the side menu is collapsed, open it with the menu button (three lines) at the top left.
3. Click **Setup** (address `http://localhost:12999/ui/admin-setup`). The page **Choose a setup section** shows the setup groups as tabs: *Platform*, *AI Models, agents & interoperability*, *Security*, *Enterprise integrations*, *Knowledge & chat*, *External search*. Each tab shows how many of its sections are already completed (for example *5/11*).
4. Open the tab **Enterprise integrations** ("Filesystems and enterprise systems whose contents can be indexed"). A green tick marks the sections that already have at least one system configured; the pencil icon marks those still to do.
5. Click the section **Atlassian confluence integration** ("Configure Gebo.ai to access your Atlassian Confluence cloud or on premise installations"). The page shows the breadcrumb *Setup home > Atlassian confluence integration*, the link **Back to setup home page** and the panel **Setup company Atlassian Confluence systems** with the button **+ Confluence system** and the table of the systems already configured.

> **Note:** If the section **Atlassian confluence integration** is missing from the tab, the module of this integration is not installed in your Gebo.ai edition or deployment: ask whoever installed Gebo.ai.

The systems table has the columns **Config code**, **Description** and **System type** (`CLOUD` or `ONPREMISE7X`), and an **Edit system** button on each row.

### B.2 Create the Confluence system

1. Click **+ Confluence system**. The dialog **Create confluence system configuration** opens with the buttons **Create** and **Cancel**. **Create** stays disabled until every field is filled.
2. Open **Confluence version** and choose **Cloud version** for Confluence Cloud. The default is **On premise 6.X/7.X versions**: leave it only for Data Center or Server. The last field changes with the choice.
3. Fill in the fields:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name, for example `Company Confluence Cloud` (prefilled "Confluence system"). |
| **Confluence version** | yes | **Cloud version** or **On premise 6.X/7.X versions** (A.1). |
| **Base internet address** | yes | Cloud: `https://your-company.atlassian.net`, **without** `/wiki` (Gebo.ai adds it). Data Center: `https://confluence.your-company.com`, with the context path if any. No final `/`. Help: "Url of the base confluence system address for onpremise installation or your organization base url for confluence cloud system". |
| **Confluence username** | yes | Cloud: the account **e-mail**, for example `gebo-reader@your-company.com`. Data Center: the **user name**, for example `gebo-reader`. The field is **prefilled with your Gebo.ai user name: overwrite it.** |
| **Confluence cloud api key** (Cloud) | yes | The classic API token of A.3. Help: "Confluence CLOUD apikey acquired in the confluence back office, here "API Token for your Atlassian Account" have to be inserted." The field is not masked. |
| **Confluence password** (On premise) | yes | The password of the Confluence account (masked). Never a personal access token. |

> **Important:** The address you type is used **by the Gebo.ai server**, not by your browser. When Gebo.ai runs in Docker, `localhost` means the Gebo.ai container itself: to reach Confluence on your own computer use `host.docker.internal` (Docker Desktop), and on the same Docker network use the container name.
> Names that exist only in your PC's hosts file, or that resolve only through a VPN running on your PC, are not known to the Gebo.ai server.

### B.3 Click Create: the connection test

When you click **Create**, Gebo.ai first lists a few spaces of Confluence with the values you typed. Only if this works does it store the credential as an encrypted **identity**, test the connection again and save the system.

- Test passed: the dialog closes and the system appears in the table with its **Config code** and its **System type**.
- Test failed: the dialog stays open and shows only **Cannot access confluence**, without details, and nothing is saved. Run the tests of A.4 (Cloud) or A.8 (Data Center) from the Gebo.ai server, and read the Gebo.ai log (D.5): the line *Error trying inserting confluence system configuration* is followed by the real cause.

When you save the system from the editor of B.4, the test gives more specific messages:

| Message | Usual cause |
| --- | --- |
| Inserted credentials are invalid | Confluence answered 401 or 403: wrong e-mail, token or password; scoped token; CAPTCHA; basic authentication disabled; IP allowlist. |
| The remote system address seems to point to an unavailable resource (4XX) | Confluence answered 404: `/wiki` typed on Cloud, context path missing on Data Center, wrong host. |
| The configured confluence backend is in error state (5XX) | Server error of Confluence. |
| Wrong Confluence system configuration or remote system in an incoherent state | Any other error: DNS, proxy, certificate, timeout, an HTML login or security-check page instead of data, or (Cloud) a 410 answer (A.4). |
| Wrong credential format: "For Confluence on premise software the required credentials format are username+password" | The identity type does not match the version. The same text appears for a Cloud system whose identity is not a token identity. |
| No confluence version inserted / No credentials inserted | The version or the identity is missing. |
| Gebo.ai secret credentials access error | The stored identity cannot be read. |

> **Tip:** Every later **Save** of the system re-runs the test. When a save is refused, the credential or the address does not work any more.

### B.4 Edit the system and rotate the credential

In the systems table click **Edit system**. The window **Editing confluence system** has the buttons **Save**, **Cancel** and **Delete** and the tabs **General settings** and **Security settings** (empty). Tab **General settings**: **Description**, **Unique Code** (read-only), **Confluence version**, **Base internet address** and **Identity used** ("Select or create the identity to access the confluence system"). The create action of **Identity used** opens **Creating identity** with the type that fits the version:

- Cloud: type **TOKEN**, with **User** (the account e-mail) and **Token** (the API token).
- On premise: type **USERNAME_PASSWORD**, with **User name** and **Password**.

To rotate the credential:

1. Create the new API token (A.3) or change the account password in Confluence.
2. In Gebo.ai, **Edit system** > **Identity used**: create a new identity with the new value, click **Insert** and select it.
3. Click **Save**: the test runs with the new credential. The data sources keep working: they refer to the system, not to the credential.
4. Cloud: after a successful publication or scheduled check, revoke the old token.

> **Warning:** Data Center: change the password in Gebo.ai right after changing it in Confluence. While Gebo.ai keeps trying the old password, Confluence counts failed logins and soon asks for a CAPTCHA (A.7).

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* contents of a configured system are read, *how often* they are re-checked and *who* can read them in Gebo.ai. This part creates a Confluence data source and publishes it, so that its contents are converted, indexed and available to the chat.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the dialog **Editing a Knowledge base**, tab **General infos**, type the **Description** (for example "Company knowledge base"). Leave **Used embedding models** empty to use the system default embedding model. The tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**. In **Editing a project or item** type the **Description** (for example "Support and service desk") and click **Save**. The project appears under the knowledge base.

### C.2 Add the Confluence data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+confluence**. The menu lists one entry per kind of source installed (upload files, file systems, the enterprise systems, MCP servers...).
3. The editor **Sharing confluence contents** opens with the project already filled in.

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete**, and the tabs **Settings**, **Security access settings** and **Logs** (enabled after the first save). Tab **Settings**:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **Confluence system** | yes | The system created in Part B ("Select a confluence server"). The list can also create a new system. It cannot be changed after the first save. |
| **Selected spaces or pages/subpages** | yes | What to share, chosen in the tree selector below (help: "Shared confluence spaces and pages contents"). It cannot be changed after the first save. |
| **Spaces, pages and subpages organization criterias** | no | A few sentences telling the AI how these contents are organized (what a folder, project or space means, naming conventions). The model reads it when it searches: good criteria give better answers. |
| **Contents updates checks schedule** | no | When Gebo.ai re-reads the source to pick up new, changed and deleted contents. Default: "Not scheduled: this source is re-read only when it is published by hand". See C.4. |
| **Open zip files** | no | Tick it to read the documents inside zip archives: each file of the archive becomes a document under the archive. Damaged archives, or archives over 4 GB, stay one document. |
| **Contains personal data** | no | Tick it when the contents hold personal data (GDPR/NIS2). Data flows starting from this source are then marked as carrying personal data in the compliance register (Admin > Compliance). |

Example of organization criteria: "Space HR holds the policies, one page per policy; space IT holds the runbooks, grouped by system; pages titled DRAFT are not approved."

#### Choose the contents in the tree

Click the edit icon (pencil) of **Selected spaces or pages/subpages**. The dialog **Choose elements** opens and browses Confluence **live**, with the credential of the system you chose: you see exactly what that account can see.

- **Refresh** reloads the tree from the remote system.
- **Selected elements** lists what you ticked so far; the x on an element removes it.
- **Filter the loaded elements** filters the nodes already loaded (it does not search the remote system: expand the branches first).
- Expand a node with its arrow and tick the elements to share. Ticking a container (a folder, a space, a project) shares everything inside it, including what will be added later.
- Click **OK** to copy the selection into the form, **Cancel** to discard it.

```
<Space name>                          one root per space the account can view
 +-- <Home page>                      the home page alone (with its attachments)
 +-- <Home page> (subpages)           the home page and every page below it
      +-- <Home page>
      +-- <Child page> (subpages)
      |    +-- ...
      +-- <attachment>                listed on Cloud only
```

- Expanding a space shows its home page twice: as a page (*<Title>*) and as a folder *<Title> (subpages)*. If the space has no home page, its pages are listed as "(subpages)" folders.
- Tick a page to share that page and its attachments; tick *(subpages)* to share the page and its whole sub-tree, including pages added later.
- Confluence Cloud also lists the attachments of a page for selection. **Data Center does not list attachments** in the tree: they are read anyway with their page.

#### What becomes a document

- Each selected page, with its content as Confluence displays it.
- Each attachment of those pages (PDF, Office files, images... read by the document readers).
- For a *(subpages)* selection, every page below it, with its attachments. Page comments are not indexed.
- At each new publication unchanged pages are skipped.

### C.4 Keep the contents up to date (schedule)

By default a data source is read only when you publish it by hand. To re-check it automatically click **Edit schedule** next to *Contents updates checks schedule*. The dialog **When should this source be re-checked?** offers the presets **Never**, **Every hour**, **Nightly**, **Twice a day**, **Working days** and **Once a week**; **Add a rule** combines several rules, and *The week at a glance* shows when the checks will run. Click **Confirm**.

- Hourly, daily and weekly times are resolved in the **time zone of the Gebo.ai server**, shown under the week view (for example *Europe/Rome*).
- A scheduled check reads only what changed: unchanged contents are skipped, changed ones are re-indexed, contents deleted at the source are removed from the knowledge base.
- Choose the frequency with the load on Confluence in mind: big sources are better checked at night.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source. The fieldset **Who can read its contents** decides which Gebo.ai users and groups see the documents of this source in their chats.

- **As the parent**: the data source follows the list of its project and changes when the project list changes. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name* and click **Add to the list**; tick **Read** for each entry. With an empty list only the administrators reach the data source.
- The list is applied to the folders and documents **when the source is published**; a later change reaches the documents already indexed at the next publication.

> **Security:** Confluence space permissions and page restrictions are **not** copied into Gebo.ai: Gebo.ai reads everything the Confluence account can view, and this list is the only thing that decides who reads those documents in Gebo.ai.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears at once under the project in the knowledge base tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!** ("Saves and let these contents be available in knowledge base for LLMs"). A publication job starts: Gebo.ai reads the selected contents, converts them to text, splits them into chunks and indexes them for semantic and full-text search.
3. The **Publishing log** window follows the job: *Published content configuration*, *Start date/time*, *End date/time* and *Status*. The tab **Processes stats** shows, for each phase (Analyzing documents list, Documents tokenization, Semantic indexing...), the received, processed, error, discarded and deleted documents; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. A status *Not processed completely* or error counts above zero mean that some contents could not be read: open **Publication log** and see Part D.
5. Close the log and expand the data source in the tree: the indexed contents are listed under it.

> **Note:** The screenshots of this section come from an earlier release with a horizontal top menu instead of the side menu; the windows and their contents are unchanged. The tab **Logs** of the data source keeps the history of its ingestion jobs.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**. The default chat profile searches every knowledge base you can access; a chat profile limited to some knowledge bases is configured in *Admin > Rag chat profiles*.
2. Ask a question whose answer is only in the Confluence contents you published, for example: "What does the travel policy say about train tickets?" or "Which runbook describes the database restore?".
3. The answer quotes the contents and cites them. Under the answer, **Found docs** lists the documents used (open them with their link) and **AI Called functions** lists the search tools the AI used.

> **Note:** Live search: as soon as one Confluence system exists, the AI can also search Confluence directly (the external search *Confluence Search*, offered in the chat as *Deep search/Confluence Search*). It turns the question into a Confluence query (spaces, content types, titles, text, labels, people) and runs it **with the account of the Confluence system**, not with the Confluence rights of the person chatting. Who may use external sources is set in Setup > External search > **Configure Deep search** (**External sources searchable by everyone by default**, **Per data source user/groups access**).

### C.8 Change or remove the data source

- Open the data source from the tree to change its description, criteria, schedule or access list, then **Save** (and **Publish!** to apply an access-list change to the documents already indexed).
- The system and the selected contents cannot be changed after the first save: to share different contents create another data source.
- **Delete** removes the data source together with its documents, their vectors and its ingestion records. The contents in the remote system are never touched: Gebo.ai only reads.

## Part D. Troubleshooting

### D.1 Confluence-specific problems

#### Messages in Gebo.ai

| Symptom | Cause | Fix |
| --- | --- | --- |
| **Cannot access confluence** on Create, without details | Wrong **Confluence version** (left on On premise for a Cloud site), `/wiki` in the Cloud address, context path missing on Data Center, the Gebo.ai user name left in **Confluence username**, wrong token or password, scoped token, network or certificate, a site that answers 410 (A.4). | Run A.4 or A.8 from the Gebo.ai server; read the Gebo.ai log (D.5); fix and click **Create** again. |
| Inserted credentials are invalid | 401 or 403 (see the tables below). | Below, by edition. |
| The remote system address seems to point to an unavailable resource (4XX) | Address: `/wiki` doubled on Cloud, context path missing on Data Center. | Fix **Base internet address** (A.1). |
| Wrong Confluence system configuration or remote system in an incoherent state | DNS, proxy, certificate, timeout; an HTML page (login, single sign-on, security check) instead of data; 410 on Cloud. | D.2 and D.3; for 410 see A.4. |
| Some spaces are missing in the tree | The account has no **View** on them. | A.2 (Cloud) or A.6 (Data Center). |
| Pages missing after the publication | Page restrictions, inherited from a parent page. | Give the account **Can view** on the top restricted page. |
| No attachment to tick in the tree (Data Center) | Data Center attachments are not listed. | Tick the page: its attachments are read with it. |

#### Answers from Confluence Cloud

| Symptom | Cause | Fix |
| --- | --- | --- |
| **410 Gone** "This deprecated endpoint has been removed" | Atlassian has retired on your site the Confluence Cloud interface this release of Gebo.ai uses. | No fix on the Atlassian side: contact Gebo.ai support or wait for an update (A.4). |
| **401** | User name is not the e-mail; token mistyped or with spaces; account password instead of a token. | E-mail and a fresh classic token; test A.4 command 1. |
| 401 with a token that works on `api.atlassian.com` | A scoped token or a service-account token. | Classic token of a normal account (A.3). |
| 401 after months of working | Token expired, revoked, or (from March 1, 2027) unused for 90 days. | New token (B.4); a re-check schedule (C.4). |
| **Create API token** greyed out | An authentication policy blocks user API tokens. | Organization administrator (A.5). |
| **403** only from the Gebo.ai server | IP allowlist. | Add the server's outgoing address (A.5). |
| 200 but spaces missing | No **View** permission on them. | Viewer role or View permission (A.2). |
| **429** Too Many Requests | Atlassian burst rate limit. | Do not publish many Confluence sources at once; spread the schedules (Rate limiting (https://developer.atlassian.com/cloud/confluence/rate-limiting/)). |
| Timeouts, or attachments failing while pages work | Firewall or proxy blocks Atlassian domains or the media service. | Allow at least `*.atlassian.net`, `*.atlassian.com`, `*.atl-paas.net`, `*.ss-inf.net` and `api.media.atlassian.com` (IP addresses and domains (https://support.atlassian.com/organization-administration/docs/ip-addresses-and-domains-for-atlassian-cloud-products/)); proxy settings in D.2. |

#### Answers from Confluence Data Center

| Symptom | Cause | Fix |
| --- | --- | --- |
| **401** with header `X-Seraph-LoginReason: AUTHENTICATION_DENIED` although the password is right | CAPTCHA after failed logins. | Fix the password in Gebo.ai, then **Reset Failed Login Count** (A.7). |
| **403** "Basic Authentication has been disabled on this instance." | **Allow basic authentication on API calls** is off. | Switch it on, or allow the Gebo.ai account (A.7). |
| 401 with a personal access token as password | Personal access tokens are Bearer-only. | Use the account password (A.6). |
| 404 on every call | Context path missing in the address (for example `/confluence`). | Use the Base URL (A.8). |
| 404 "No space with key" | Wrong key, no permission, or the request treated as anonymous because a single sign-on add-on changed the login configuration. | Check the permissions; ask the single sign-on vendor (Atlassian KB (https://support.atlassian.com/confluence/kb/basic-http-authentication-not-working-for-rest-calls/)). |
| Redirect (302) to the identity provider | Single sign-on hides the login form. | A local account allowed to use the login form or basic authentication (A.6, A.7). |
| An HTML page "One more step - Please complete the security check" instead of data | A CDN or web application firewall in front of Confluence challenges the Gebo.ai server. | The network team exempts the Gebo.ai server address or the `/rest/` paths. |
| "No subject alternative names matching ..." | The address uses a host name (or an IP address) that is not in the certificate. | Use the host name written in the certificate. |

### D.2 Network, certificates and general problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Unknown host" / the host cannot be resolved | The Gebo.ai server cannot resolve the name (`localhost` from inside Docker, a name only in your PC's hosts file or VPN). | Use a DNS name the server resolves, the container name on a shared Docker network, or `host.docker.internal` for a service on the Docker host. Test from the server (D.3). |
| "Cannot connect" / connection refused / timeout | Wrong port, firewall, Confluence down, an outbound proxy is required. | Test the address with curl from the Gebo.ai server or container (D.3). For a corporate proxy start Gebo.ai with `-Dhttps.proxyHost=proxy.your-company.com -Dhttps.proxyPort=3128 -Dhttp.nonProxyHosts="localhost\|*.internal"` in `JAVA_TOOL_OPTIONS`. |
| TLS error: "PKIX path building failed" / "unable to find valid certification path" | Confluence uses a self-signed certificate or one signed by an internal certificate authority that the Java runtime of Gebo.ai does not trust. | Import the CA certificate into a truststore and start Gebo.ai with `-Djavax.net.ssl.trustStore=/certs/truststore.p12 -Djavax.net.ssl.trustStorePassword=...` (see D.4). Never disable certificate checks. |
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
curl -sv -u "<EMAIL>:<API_TOKEN>" https://your-company.atlassian.net/wiki/rest/api/space
# if curl is missing in the image, use a curl container on the same Docker network:
docker run --rm --network <gebo-network> curlimages/curl:latest \
  -sv -u "<EMAIL>:<API_TOKEN>" https://your-company.atlassian.net/wiki/rest/api/space
```

- An HTTP status (200, 401, 403, 404...) means that network and TLS work: the problem is the credential, the permissions or the address path.
- No HTTP status ("Could not resolve host", "Connection refused", "timed out", "SSL certificate problem") means DNS, port, firewall, proxy or certificate.
- Use `-k` only to confirm that a problem is the certificate, never as a fix: Gebo.ai always checks certificates.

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
- More detail: raise the log level of the `ai.gebo.atlassian.confluence` package to DEBUG (Spring Boot property `logging.level.ai.gebo.atlassian.confluence=DEBUG`, for example as the environment variable `LOGGING_LEVEL_AI_GEBO_ATLASSIAN_CONFLUENCE=DEBUG`). Credentials are never written to the logs.
- The tab **Logs** of the data source and the **Publication log** of each publication keep the per-content messages.

Reading the result of the D.3 test (Data Center: use the commands of A.8): **200** with spaces means credentials and network are fine, look at the permissions; **410** the retired Cloud interface (A.4); **401** the user name, the token or the password, or a CAPTCHA; **403** an IP allowlist or basic authentication disabled; **404** the address; no HTTP answer means DNS, port, proxy or certificate.

## URL references

Every address of Atlassian (Confluence Cloud and Data Center) used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of Atlassian (Confluence Cloud and Data Center)

| Page | Address | How to get there |
| --- | --- | --- |
| Atlassian account: API tokens (create, revoke) | https://id.atlassian.com/manage-profile/security/api-tokens | avatar > **Account settings** > **Security** > **Create and manage API tokens** (A.3, A.5) |
| Atlassian account: API tokens (older address) | https://id.atlassian.com/manage/api-tokens | alias quoted in the Confluence developer documentation; opens the same page |
| Atlassian Administration (home) | https://admin.atlassian.com | sign in as an organization or site administrator; select the organization |
| Directory > Users (Confluence app access) | https://admin.atlassian.com<br>Atlassian documents no direct address for this page: open it from the menu. | **Directory** > **Users** > the user > app access (A.2) |
| Apps > Sites > the site (site address) | https://admin.atlassian.com<br>The site page address contains `/s/<cloud-id>/` (Atlassian KB). | the organization > **Apps** > **Sites** > the site (A.5) |
| Authentication policies (User API tokens) | https://admin.atlassian.com<br>No direct address documented: open it from the menu. | **Security** > **User security** > **Authentication policies** > the policy > **Edit** (A.5) |
| External users (API token access) | https://admin.atlassian.com<br>No direct address documented: open it from the menu. | **Security** > **User security** > **External users** > **API token access** (A.5) |
| IP allowlists | https://admin.atlassian.com<br>No direct address documented: open it from the menu. | **Security** > **Device security** > **IP allowlists** (A.5) |
| Confluence Cloud site (Base internet address in Gebo.ai) | `https://<your-site>.atlassian.net` | the start of the address bar when Confluence is open, without `/wiki` (A.5) |
| Confluence Cloud pages | `https://<your-site>.atlassian.net/wiki/spaces/<KEY>/pages/<page-id>` | open the page; Gebo.ai adds `/wiki` itself |
| Space settings > Users (space permissions or roles) | `https://<your-site>.atlassian.net/wiki/spaces/<KEY>`<br>No direct address of the settings page in the vendor docs: open the space, then the menu. | the space > **Space settings** > **Users**; or **Confluence settings** > **Permissions** > **Space roles** (A.2) |
| Space settings > Content > Restricted | `https://<your-site>.atlassian.net/wiki/spaces/<KEY>`<br>No direct address in the vendor docs: open the space, then the menu. | the space > **Space settings** > **Content** > **Restricted** (A.2) |
| Compatibility check: spaces (content API v1) | `https://<your-site>.atlassian.net/wiki/rest/api/space?limit=10` | curl check of A.4; **410** = retired on the site |
| REST test: who am I | `https://<your-site>.atlassian.net/wiki/rest/api/user/current` | curl test 1 of A.4 |
| REST: pages of a space | `https://<your-site>.atlassian.net/wiki/rest/api/content?spaceKey=<KEY>&limit=5` | curl test 2 of A.4; called by Gebo.ai during the ingestion |
| REST: spaces (connection test, tree) | `https://<your-site>.atlassian.net/wiki/rest/api/space` | called by Gebo.ai on Create and Save and for the tree; D.3 test |
| REST: page body, child pages, attachments | `https://<your-site>.atlassian.net/wiki/rest/api/content/<page-id>?expand=body.view` | called by Gebo.ai; children at `.../content/<page-id>/child/page` and `/child/attachment` |
| REST: attachment metadata (v2) | `https://<your-site>.atlassian.net/wiki/api/v2/attachments/<id>` | called by Gebo.ai during the ingestion |
| Attachment download | `https://<your-site>.atlassian.net/wiki/download/attachments/<page-id>/<file-name>`<br>Downloads are redirected to `api.media.atlassian.com`: allow it in the firewall. | called by Gebo.ai |
| REST: CQL search (live search) | `https://<your-site>.atlassian.net/wiki/rest/api/search?cql=<query>` | called by the chat's Confluence Search (C.7) |
| The common mistake: /wiki doubled | `https://<your-site>.atlassian.net/wiki/wiki/rest/api/space` | curl test 3 of A.4: answers 404 |
| Atlassian API gateway (scoped tokens only, not used) | `https://api.atlassian.com/ex/confluence/<cloudId>` | A.3: the only address where scoped tokens work; Gebo.ai does not call it |
| Cloud ID of the site (scoped-token tests only) | `https://<your-site>.atlassian.net/_edge/tenant_info`<br>Not a supported API (Atlassian Community). | answers `{"cloudId":"..."}` |
| Atlassian Cloud status | https://status.atlassian.com/ | check before retrying on 5xx |
| Atlassian Cloud IP ranges | https://ip-ranges.atlassian.com | D.1: firewall rules |
| Confluence Data Center (Base internet address in Gebo.ai) | `https://<your-confluence>[/<context>]` | the address users open, with its context path; *General Configuration* > **Base URL** (A.8) |
| Data Center: General Configuration (Base URL) | `https://<your-confluence>/admin/viewgeneralconfig.action`<br>Deep link not confirmed by the vendor docs. | **Confluence administration** > **General Configuration** (A.8) |
| Data Center: Space permissions (Individual Spaces) | `https://<your-confluence>/admin/permissions/viewdefaultspacepermissions.action`<br>Deep link not confirmed by the vendor docs. | **Confluence administration** > **Space permissions** > **Individual Spaces** > **Manage Permissions** (A.6) |
| Data Center: permissions of one space | `https://<your-confluence>/spaces/spacepermissions.action?key=<KEY>`<br>Deep link not confirmed by the vendor docs. | the space > **Space tools** > **Permissions** > **Edit Permissions** (A.6) |
| Data Center: Restricted Pages of a space | `https://<your-confluence>/spaces/listrestrictedpages.action?key=<KEY>`<br>Deep link not confirmed by the vendor docs. | the space > **Space tools** > **Permissions** > tab **Restricted Pages** (A.6) |
| Data Center: Personal Access Tokens of a user (not supported) | `https://<your-confluence>/plugins/personalaccesstokens/usertokens.action`<br>Deep link not confirmed by the vendor docs. | avatar > **Settings** > **Personal Access Tokens** (A.6) |
| Data Center: Authentication methods (basic auth on API calls) | `https://<your-confluence>/plugins/servlet/authentication-config`<br>Deep link not confirmed by the vendor docs. | **General Configuration** > **Authentication methods** (*SSO 2.0* up to 7.15) (A.7) |
| Data Center: basic authentication allowlist (REST) | `https://<your-confluence>/rest/basicauth/1.0/config` | PUT by an administrator (A.7) |
| Data Center: Security Configuration (CAPTCHA) | `https://<your-confluence>/admin/viewsecurityconfig.action`<br>Deep link not confirmed by the vendor docs. | **General Configuration** > **Security Configuration** > **Edit** (A.7) |
| Data Center: User Management (Reset Failed Login Count) | `https://<your-confluence>/admin/users/browseusers.action`<br>Deep link not confirmed by the vendor docs. | **Confluence administration** > **User Management** > the user (A.7) |
| Data Center REST: spaces (Gebo.ai connection test) | `https://<your-confluence>/rest/api/space?type=global&limit=5` | curl test 1 of A.8; called by Gebo.ai on Create and Save |
| Data Center REST: who am I | `https://<your-confluence>/rest/api/user/current` | curl test 2 of A.8 (X-Seraph-LoginReason, 403 basic auth) |
| Data Center REST: pages, children, attachments, search | `https://<your-confluence>/rest/api/content?spaceKey=<KEY>` | called by Gebo.ai; also `/rest/api/content/<id>/child/...` and `/rest/api/search?cql=...` |
| Data Center: attachment download | `https://<your-confluence>/download/attachments/<page-id>/<file-name>` | called by Gebo.ai during the ingestion |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Manage API tokens for your Atlassian account | https://support.atlassian.com/atlassian-account/docs/manage-api-tokens-for-your-atlassian-account/ | classic and scoped tokens, expiry, revocation (A.2, A.3, A.5) |
| Basic auth for REST APIs (Confluence Cloud) | https://developer.atlassian.com/cloud/confluence/basic-auth-for-rest-apis/ | e-mail and token (A.3) |
| 401 unauthorized error when a service account accesses Jira or Confluence API | https://support.atlassian.com/atlassian-cloud/kb/401-unauthorized-error-when-service-account-accesses-jira-or-confluence-api/ | service accounts and scoped tokens (A.2) |
| Give users access to apps | https://support.atlassian.com/user-management/docs/give-users-access-to-products/ | Confluence app access (A.2) |
| Scoped API tokens in Confluence Cloud | https://support.atlassian.com/confluence/kb/scoped-api-tokens-in-confluence-cloud/ | scoped tokens and the gateway |
| Scopes for OAuth 2.0 (3LO) and Forge apps (Confluence) | https://developer.atlassian.com/cloud/confluence/scopes-for-oauth-2-3LO-and-forge-apps/ | scopes of scoped tokens |
| Retrieve my Atlassian site's Cloud ID | https://support.atlassian.com/jira/kb/retrieve-my-atlassian-sites-cloud-id/ | Apps > Sites path, Cloud ID (A.5) |
| Atlassian Administration changelog | https://developer.atlassian.com/cloud/admin/changelog/ | tokens unused for 90 days revoked from March 1, 2027 (A.5) |
| Authentication policy settings for your organizations | https://support.atlassian.com/security-and-access-policies/docs/authentication-policy-settings-for-your-organizations/ | User API tokens, token expiration (A.5) |
| Set API token access | https://support.atlassian.com/security-and-access-policies/docs/set-api-token-access | external users (A.5) |
| Specify IP addresses for app access | https://support.atlassian.com/security-and-access-policies/docs/specify-ip-addresses-for-product-access | IP allowlists (A.5) |
| ACCESS-2586 | https://jira.atlassian.com/browse/ACCESS-2586 | Create API token greyed out |
| Update to Confluence v1 API deprecation timeline | https://community.developer.atlassian.com/t/update-to-confluence-v1-api-deprecation-timeline/79687 | the retirement behind the check of A.4 |
| RFC-19: deprecation of Confluence Cloud REST API v1 endpoints | https://community.developer.atlassian.com/t/rfc-19-deprecation-of-confluence-cloud-rest-api-v1-endpoints/71752 | the v1 retirement (A.4) |
| mcp-atlassian issue 1598 | https://github.com/sooperset/mcp-atlassian/issues/1598 | 410 Gone observed on the v1 endpoints (A.4) |
| confluence-cli issue 296 | https://github.com/pchuri/confluence-cli/issues/296 | a later 410 report |
| Confluence Cloud REST API v1 specification | https://developer.atlassian.com/cloud/confluence/swagger.v3.json | v1 endpoints no longer listed |
| Confluence Cloud REST API v2 specification | https://developer.atlassian.com/cloud/confluence/openapi-v2.v3.json | the v2 replacements |
| Community: API token authentication failing | https://community.atlassian.com/forums/Confluence-questions/API-Token-authentication-failing-What-am-I-doing-wrong/qaq-p/3039044 | 401 causes on Cloud |
| CONFCLOUD-61557 | https://jira.atlassian.com/browse/CONFCLOUD-61557 | no REST export to PDF on Cloud |
| What are space permissions? (Cloud) | https://support.atlassian.com/confluence-cloud/docs/what-are-space-permissions/ | View permission, Viewer role (A.2) |
| Add or remove page restrictions (Cloud) | https://support.atlassian.com/confluence-cloud/docs/add-or-remove-page-restrictions/ | restricted pages (A.2) |
| Assign space permissions (Cloud, older page) | https://confluence.atlassian.com/display/ConfCloud/Assign+space+permissions | older space permissions screen |
| Rate limiting (Confluence Cloud) | https://developer.atlassian.com/cloud/confluence/rate-limiting/ | 429 (D.1) |
| IP addresses and domains for Atlassian cloud products | https://support.atlassian.com/organization-administration/docs/ip-addresses-and-domains-for-atlassian-cloud-products/ | firewall rules (D.1) |
| Assign space permissions (Data Center) | https://confluence.atlassian.com/doc/assign-space-permissions-139460.html | View on each space (A.6); pictures of Individual Spaces and of the permissions of a space |
| Page restrictions (Data Center) | https://confluence.atlassian.com/doc/page-restrictions-139414.html | restricted pages (A.6); pictures of the Restrictions dialog and of the Restricted Pages report |
| Enable default login page to bypass SAML in Confluence Data Center | https://confluence.atlassian.com/confkb/enable-default-login-page-to-bypass-saml-in-confluence-data-center-957972845.html | local account with single sign-on (A.6, D.1) |
| Single sign-on for Confluence Data Center | https://confluence.atlassian.com/conf87/single-sign-on-for-confluence-data-center-1333823523.html | Authentication methods page |
| Using personal access tokens (Data Center) | https://confluence.atlassian.com/enterprise/using-personal-access-tokens-1026032365.html | Bearer-only tokens (A.6) |
| Confluence 7.9 release notes | https://confluence.atlassian.com/doc/confluence-7-9-release-notes-1026537698.html | picture of the Personal Access Tokens page (A.6) |
| JRASERVER-73908 | https://jira.atlassian.com/browse/JRASERVER-73908 | personal access tokens not usable with Basic authentication |
| Disabling basic authentication (Data Center) | https://confluence.atlassian.com/enterprise/disabling-basic-authentication-1044776464.html | 403 basic authentication disabled (A.7) |
| Creating an allowlist when basic authentication is disabled | https://confluence.atlassian.com/enterprise/creating-an-allowlist-when-basic-authentication-is-disabled-1044106574.html | allow only the Gebo.ai account (A.7) |
| Jira Software 8.16.x release notes | https://confluence.atlassian.com/jirasoftware/jira-software-8-16-x-release-notes-1044110509.html | picture of the Authentication methods page (A.7) |
| Jira Software 8.14.x release notes | https://confluence.atlassian.com/jirasoftware/jira-software-8-14-x-release-notes-1027133861.html | Create a personal access token form (Jira screen) |
| Configuring CAPTCHA for failed logins | https://confluence.atlassian.com/doc/configuring-captcha-for-failed-logins-216957808.html | CAPTCHA after failed logins (A.7); picture of Security Configuration |
| AUTHENTICATION_DENIED error when accessing Confluence content via REST API | https://support.atlassian.com/confluence/kb/authentication_denied-error-when-accessing-confluence-content-via-rest-api-call/ | Reset Failed Login Count (A.7) |
| Basic HTTP authentication not working for REST calls | https://support.atlassian.com/confluence/kb/basic-http-authentication-not-working-for-rest-calls/ | 404 "No space with key" with single sign-on add-ons (D.1) |
| Intermittent security CAPTCHA requests while using Confluence | https://support.atlassian.com/confluence/kb/intermittent-security-captcha-requests-while-using-confluence/ | picture of the security-check page (D.1) |
| Confluence REST API examples (Data Center) | https://developer.atlassian.com/server/confluence/confluence-rest-api-examples/ | Base URL with context path, `_links.base` (A.8) |
| Data Center end of life | https://www.atlassian.com/licensing/data-center-end-of-life | Server and Data Center lifecycle |
| PKIX path building failed | https://confluence.atlassian.com/display/KB/PKIX+path+building+failed | internal certificates (D.2, D.4) |
| Java Secure Socket Extension (JSSE) reference | https://docs.oracle.com/en/java/javase/21/security/java-secure-socket-extension-jsse-reference-guide.html | truststore properties (D.4) |
