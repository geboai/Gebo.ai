# Gebo.ai: Atlassian Jira connection guide

Index Jira Cloud issues, comments, attachments and child issues in Gebo.ai knowledge bases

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

The Jira integration reads the projects of a **Jira Cloud** site through the Jira REST API and turns their issues into documents of a Gebo.ai knowledge base. Once published, the chat answers questions with the issues, their comments and their attachments, citing them. Gebo.ai only reads: nothing is ever written to Jira.

| Item | Details |
| --- | --- |
| Jira editions | **Jira Cloud only** (sites like `https://your-company.atlassian.net`). Jira Data Center and Jira Server are **not supported** (A.10). |
| What Gebo.ai reads | For each selected project: its top-level issues, and under each issue its description, **all its comments**, **all its attachments** and its **child issues** (sub-tasks and child work items), level after level. |
| Credential | The **e-mail address** of an Atlassian account and a **classic API token** of that account (button **Create API token**), sent with HTTP Basic authentication to the site address. |
| Not supported | Scoped API tokens (**Create API token with scopes**), Atlassian **service accounts** (they can only have scoped tokens), OAuth 2.0 apps, the account password, Jira Data Center personal access tokens. |
| What Gebo.ai sees | Exactly what the Atlassian account sees in Jira: "the API token has the same permissions as the user". Use a dedicated account limited to the projects you want to share. |
| Words | Jira Cloud now calls projects **spaces** and issues **work items**; Gebo.ai still says *project* and *issue*. |
| Live search in the chat | Besides the indexed contents, the AI can query Jira live with the same account (C.7). |

> **Security:** Gebo.ai reads everything the Atlassian account can see, and the chat's live Jira search uses the same account. Never use a Jira administrator or your personal account: use a dedicated, normal account that can browse only the projects to share.

#### Before you start

- A **Jira Cloud** site. If your Jira runs on your own servers (Data Center or Server), stop here: see A.10.
- An Atlassian account for Gebo.ai with access to Jira on the site, and someone who can sign in as that account to create its API token (A.4).
- A Jira administrator to give the account the permissions of A.3, and, if your organization uses Atlassian Guard policies or IP allowlists, an **organization** administrator (A.8).
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).
- Network access from the Gebo.ai server to Atlassian Cloud over HTTPS (port 443): at least `*.atlassian.net`, `*.atlassian.com`, `*.atl-paas.net`, `*.ss-inf.net` and `api.media.atlassian.com` (attachment downloads are redirected to it). See IP addresses and domains for Atlassian cloud products (https://support.atlassian.com/organization-administration/docs/ip-addresses-and-domains-for-atlassian-cloud-products/).

> **Important: Plan for token expiry.** A classic API token expires after at most one year, and **from March 1, 2027 Atlassian revokes automatically every personal API token not used for 90 days**. Gebo.ai uses the token only when it reads Jira: give the data source a re-check schedule (C.4) and note the token expiry date in your calendar (A.7).

## Part A. In Atlassian: prepare the account and create the API token

### A.1 Who does what

| Step | Who | Why |
| --- | --- | --- |
| A.2 Choose or create the account | organization or site administrator | only administrators add users and give app access |
| A.3 Give it access to the projects | Jira administrator | permission schemes and issue security levels |
| A.4 Create the API token | **the account itself** | a token is created by the account that owns it, at id.atlassian.com |
| A.8 Organization controls (if any) | organization administrator | authentication policies and IP allowlists are in Atlassian Administration |

### A.2 Choose the account Gebo.ai will use

1. Use a **dedicated, licensed, normal user account**, for example `gebo-reader@your-company.com`. Everything Gebo.ai can read is what this account can see (Manage API tokens for your Atlassian account (https://support.atlassian.com/atlassian-account/docs/manage-api-tokens-for-your-atlassian-account/)).
2. Do **not** use an Atlassian **service account** (*Atlassian Administration > Directory > Service accounts*): "service accounts can only create and use scoped API tokens", and scoped tokens do not work with Gebo.ai (A.5) (Atlassian KB (https://support.atlassian.com/atlassian-cloud/kb/401-unauthorized-error-when-service-account-accesses-jira-or-confluence-api/)).
3. Make sure the account has **access to Jira** on the site: in Atlassian Administration (`https://admin.atlassian.com`) open **Directory** > **Users**, select the user and give it access to the Jira app, or add it to a group that has it (Give users access to apps (https://support.atlassian.com/user-management/docs/give-users-access-to-products/)). Without app access every call fails with 401 or 403.
4. Write down the account **e-mail address**: it is the user name you type in Gebo.ai.

### A.3 Give the account access to the projects (spaces)

| What | Detail |
| --- | --- |
| **Browse projects** (now **Browse spaces**) | Needed on every project to index. "The Browse spaces permission allows users to view a space, see its work items, and search for them". The project list Gebo.ai shows contains only the projects where the account has this permission (Permissions for company-managed spaces (https://support.atlassian.com/jira-cloud-administration/docs/permissions-for-company-managed-projects/)). |
| Issue (work item) **security levels** | "Anyone not assigned to a security scheme can't view those items, even with access to the rest of the space." If a project uses security levels, add the account to the levels whose issues must be indexed (Work item security schemes (https://support.atlassian.com/jira-cloud-administration/docs/restrict-sensitive-data-using-work-item-security-schemes/)). |
| Restricted comments | Comments restricted to a group or a project role are read only if the account belongs to that group or role. |
| Attachments | No separate permission: the account reads the attachments of the issues it can see. Attachments added in restricted comments follow the comment restriction. |
| Write permissions | None. Gebo.ai only reads: do not give the account create, edit or administer permissions. |

Check the result with the **Permission helper** (Jira administrators):

1. In Jira open **Settings** (the cog) > **System**.
2. Under **Admin helper** select **Permission helper**.
3. Fill **User** (the Gebo.ai account), **Work item** (the key of an issue that must be indexed, for example `SUP-12`) and **Permission** (**Browse spaces**), then click **Submit**.
4. If access is missing, **Show failed conditions** explains why (Check a user's access from a work item (https://support.atlassian.com/jira-cloud-administration/docs/check-a-users-access-from-a-work-item/)). The helper does not check workflows or third-party apps.

### A.4 Create a classic API token (click by click)

Every step comes from Manage API tokens for your Atlassian account (https://support.atlassian.com/atlassian-account/docs/manage-api-tokens-for-your-atlassian-account/). Atlassian Cloud pages have no screenshots of these dialogs, so this part has none.

1. Sign in to Atlassian **as the account chosen in A.2** and open `https://id.atlassian.com/manage-profile/security/api-tokens`. The same page is reachable from the avatar: **Account settings** > **Security** > **Create and manage API tokens**.
2. If the account signs in with a password or a third-party login, Atlassian first asks you to **verify your identity with a one-time passcode e-mailed to you**. Accounts that sign in with single sign-on skip this step. The verification lasts until 30 minutes of inactivity.
3. Click **Create API token**. Do **not** click **Create API token with scopes**: that kind of token does not work with Gebo.ai (A.5).

> **Warning:** If **Create API token** is greyed out while **Create API token with scopes** looks active, your organization blocks user API tokens: see A.8.

4. Type a name that says what the token is for, for example `Gebo.ai Jira ingestion`.
5. Choose the **expiration date**: "The range is 1 to 365 days"; the default is one year. Your organization may impose a shorter maximum.
6. Click **Create**.
7. Click **Copy to clipboard** and paste the token straight into Gebo.ai (B.2, field **jira cloud api key**) or into your password manager. "You can't recover the API token after you're done with this step."
8. Write the token expiry date in your operations calendar, with a reminder a few weeks before (A.7).
- Tokens have a variable length. Paste them without spaces or line breaks before or after.
- How Gebo.ai uses it: "Tokens are used with HTTP basic authentication in place of a password"; the user name is "the email address of the Atlassian account that created the token" (Basic auth for REST APIs (https://developer.atlassian.com/cloud/jira/platform/basic-auth-for-rest-apis/)). Never type the account password: "Authentication using passwords has been deprecated."
- The same token also works for Confluence Cloud on the same site, but a separate token for each integration is easier to rotate and revoke.

### A.5 Classic and scoped tokens

|  | Classic: Create API token | Scoped: Create API token with scopes |
| --- | --- | --- |
| Works with Gebo.ai | **Yes** | **No** |
| Where it works | the site address `https://your-company.atlassian.net`, which Gebo.ai calls | only through the Atlassian gateway `https://api.atlassian.com/ex/jira/<cloudId>`, which Gebo.ai does not call |
| What you see if you use it | - | 401 errors, or misleading results: an empty project list, "Issue does not exist or you do not have permission to see it." (JRACLOUD-94545 (https://jira.atlassian.com/browse/JRACLOUD-94545)) |
| Permissions | all the permissions of the account | the account permissions limited by the chosen scopes; scopes cannot be changed later |

### A.6 Find the site address

- It is the start of the address in the browser when Jira is open: `https://your-company.atlassian.net`. Drop everything after `.atlassian.net` (`/jira/...`, `/browse/SUP-12`...).
- Administrators find it in Atlassian Administration > the organization > **Apps** > **Sites** > the site. Other users can ask the site administrator.
- Use the `*.atlassian.net` address even if your site also has a custom domain.

### A.7 Expiry, revocation, rotation

| Topic | Behaviour |
| --- | --- |
| Expiry | From 1 to 365 days, chosen when the token is created; default one year. Organization administrators with Atlassian Guard can impose a shorter maximum (policy setting **User API token expiration**, authentication policies (https://support.atlassian.com/security-and-access-policies/docs/authentication-policy-settings-for-your-organizations/)). |
| Unused tokens | "Starting March 1, 2027, Atlassian will automatically revoke any personal API token that hasn't been used for 90 days", even before its expiry date; the owner gets an e-mail 30 days before (Atlassian Administration changelog (https://developer.atlassian.com/cloud/admin/changelog/), notice of December 4, 2026). |
| What keeps it in use | Gebo.ai uses the token when it reads Jira: publications, scheduled re-checks, the content tree, the chat's live Jira search. A knowledge base published once and never re-checked leaves the token unused: set a **Contents updates checks schedule** of at least once a month (C.4). |
| Revoke | On the same API tokens page, **Revoke** next to the token, or **Revoke all API tokens**. A revoked token is removed for good. |
| Rotate | There is no rotate button: create a new token (A.4), put it in Gebo.ai (B.4), check that Gebo.ai still reads Jira, then revoke the old token. |

### A.8 Organization controls that can block the token

| Control | Where (Atlassian Administration) | Effect and fix |
| --- | --- | --- |
| **User API tokens** in an authentication policy | **Security** > **User security** > **Authentication policies** > the policy > **Edit** > **User API tokens**: Allow or Block > **Update** (up to 10 minutes to apply) | Blocked: the account cannot create or use API tokens; **Create API token** is greyed out. An organization administrator allows user API tokens for the policy of the Gebo.ai account (authentication policies (https://support.atlassian.com/security-and-access-policies/docs/authentication-policy-settings-for-your-organizations/)). |
| **API token access** for external users | **Security** > **User security** > **External users** > external user policy > **API token access** | Blocked: accounts not managed by your organization cannot use tokens, even existing ones (Set API token access (https://support.atlassian.com/security-and-access-policies/docs/set-api-token-access)). Prefer a managed account, or allow it. |
| **IP allowlists** (Premium and Enterprise plans) | **Security** > **Device security** > **IP allowlists** | "Users outside the allowlist can't access the app programmatically through the APIs": add the **public outgoing IP address of the Gebo.ai server** to the allowlist of Jira (Specify IP addresses for app access (https://support.atlassian.com/security-and-access-policies/docs/specify-ip-addresses-for-product-access)). |
| Single sign-on | - | Tokens are still created at id.atlassian.com and used as above; single sign-on users skip the e-mail passcode. |

### A.9 Test the token before using it

Run these commands from the Gebo.ai server or container (see D.3), so that the network, the proxy and the certificates are the ones Gebo.ai uses. Replace `<EMAIL>` with the account e-mail, `<API_TOKEN>` with the token and `KEY` with a project key. In Windows PowerShell type `curl.exe` and write each command on one line.

```
# 1. who am I: 200 and your account (emailAddress) = the credential works
curl -s -u "<EMAIL>:<API_TOKEN>" https://your-company.atlassian.net/rest/api/3/myself
 
# 2. the Gebo.ai connection test: 200 and a list of projects
curl -s -u "<EMAIL>:<API_TOKEN>" https://your-company.atlassian.net/rest/api/3/project
 
# 3. the projects shown in the Gebo.ai tree (100 per page)
curl -s -u "<EMAIL>:<API_TOKEN>" \
  "https://your-company.atlassian.net/rest/api/3/project/search?maxResults=100"
 
# 4. the top-level issues of a project, as Gebo.ai reads them
curl -s -u "<EMAIL>:<API_TOKEN>" -G https://your-company.atlassian.net/rest/api/3/search/jql \
  --data-urlencode "jql=project=KEY AND parent is EMPTY" \
  --data-urlencode "maxResults=10" --data-urlencode "fields=summary,updated"
 
# 5. response headers only (look for X-Seraph-LoginReason, Retry-After)
curl -s -D - -o /dev/null -u "<EMAIL>:<API_TOKEN>" \
  https://your-company.atlassian.net/rest/api/3/myself
```

- **401** with `{"message":"Client must be authenticated to access this resource."}`: wrong e-mail, token mistyped or with spaces, token expired or revoked, a scoped token, or the account password instead of a token.
- **200** with an empty list in command 2 or 3: the account sees no project (A.3), or the token is a scoped token (A.5).
- **403** on every call while the same account works in the browser: an IP allowlist (A.8).
- **404** on `/rest/api/3/...`: wrong address, or a Jira Data Center / Server (A.10).

### A.10 Jira Data Center and Jira Server are not supported

This release of Gebo.ai reads Jira only through the **Jira Cloud** REST API. Jira Data Center and Jira Server answer a different version of the API, so the connection test fails with *Cannot access Jira* (the log shows a 404). The help text under **Base internet address** in Gebo.ai mentions on-premise installations: it does not apply to Jira.

- Jira Data Center **personal access tokens** cannot be used either: they work only as a "Bearer" token, and Gebo.ai signs in with e-mail and API token (Using personal access tokens (https://confluence.atlassian.com/enterprise/using-personal-access-tokens-1026032365.html); JRASERVER-73908 (https://jira.atlassian.com/browse/JRASERVER-73908)).
- If you have Jira Data Center, contact Gebo.ai support about the options for your installation.

## Part B. In Gebo.ai: add the Jira system

### B.1 Open Gebo.ai and the Setup area

Every step of this part is done in the Gebo.ai web interface with a Gebo.ai **administrator** account (a user with the ADMIN role). A normal user does not see the Setup and Admin entries of the side menu.

1. Open a browser on a computer that can reach the Gebo.ai server and go to `http://localhost:12999` (the local installation; on a server use its address, for example `https://gebo.your-company.com`).
2. Sign in with the administrator account. The home page is the chat; the side menu on the left lists **Chat**, **Human in the loop**, **Notifications**, **Setup**, **Admin** and **Api Keys/MCP**. If the side menu is collapsed, open it with the menu button (three lines) at the top left.
3. Click **Setup** (address `http://localhost:12999/ui/admin-setup`). The page **Choose a setup section** shows the setup groups as tabs: *Platform*, *AI Models, agents & interoperability*, *Security*, *Enterprise integrations*, *Knowledge & chat*, *External search*. Each tab shows how many of its sections are already completed (for example *5/11*).
4. Open the tab **Enterprise integrations** ("Filesystems and enterprise systems whose contents can be indexed"). A green tick marks the sections that already have at least one system configured; the pencil icon marks those still to do.
5. Click the section **Atlassian jira integration** ("Configure Gebo.ai to access your Atlassian jira cloud installations"). The page shows the breadcrumb *Setup home > Atlassian jira integration*, the link **Back to setup home page** and the panel **Setup company Atlassian Jira systems** with the button **+ Jira system** and the table of the systems already configured.

> **Note:** If the section **Atlassian jira integration** is missing from the tab, the module of this integration is not installed in your Gebo.ai edition or deployment: ask whoever installed Gebo.ai.

The systems table has the columns **Config code**, **Description** and **System type**, and an **Edit system** button on each row. For Jira systems the **System type** column stays empty: this is normal.

### B.2 Create the Jira system

Click **+ Jira system**. The dialog **Create jira system configuration** opens, with the buttons **Create** (enabled when the form is valid) and **Cancel**.

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name, for example `Company Jira Cloud` (prefilled "Jira system"). **This dialog ignores it**: the system is always saved with the description *Jira Cloud system*. Rename it afterwards with **Edit system** (B.4). |
| **Base internet address** | yes | The site address of A.6: `https://your-company.atlassian.net`. With `https://`, without a final `/`, without any path (no `/jira`, no `/browse/...`, no `/rest/...`). |
| **jira username** | yes | **The e-mail address of the Atlassian account** that owns the token, for example `gebo-reader@your-company.com`. The field is **prefilled with your Gebo.ai user name: overwrite it.** Leaving the Gebo.ai user name is the most common cause of failure. |
| **jira cloud api key** | yes | The classic API token copied in A.4. Help: "jira CLOUD apikey acquired in the jira back office, here "API Token for your Atlassian Account" have to be inserted." The field is not masked: make sure nobody reads your screen. |

> **Important:** The address you type is used **by the Gebo.ai server**, not by your browser. When Gebo.ai runs in Docker, `localhost` means the Gebo.ai container itself: to reach Jira on your own computer use `host.docker.internal` (Docker Desktop), and on the same Docker network use the container name.
> Names that exist only in your PC's hosts file, or that resolve only through a VPN running on your PC, are not known to the Gebo.ai server.

### B.3 Click Create: the connection test

When you click **Create**, Gebo.ai stores the e-mail and the token as an encrypted **identity** called *Jira system account*, then **tests the connection** to Jira by listing the projects the account can see (`GET <address>/rest/api/3/project`).

- Test passed: the dialog closes and the system appears in the table with its generated **Config code** and the description *Jira Cloud system*.
- Test failed: the dialog stays open and shows only **Cannot access Jira**, without details. Nothing tells you whether the address, the e-mail, the token or the network is wrong: run the tests of A.9 from the Gebo.ai server, and read the Gebo.ai log (D.5), which contains the line *Error trying inserting Jira system configuration* followed by the real cause.
- A failed attempt can leave an **unused identity** *Jira system account*: you will see it in the **Identity used** list of B.4. It is harmless; delete it in the identities administration of Gebo.ai when you no longer need it.

> **Tip:** Every later **Save** of the system re-runs the same test. When a save is refused, the credential or the address does not work any more: test it with A.9.

### B.4 Rename, edit the system and rotate the token

In the systems table click **Edit system**. The window **Editing jira system** has the buttons **Save**, **Cancel** and **Delete** and the tabs **General settings** and **Security settings** (empty). Tab **General settings**:

| Field | What it holds |
| --- | --- |
| **Description** | Type a meaningful name (max 120 characters), for example `Company Jira Cloud`, especially if you configure several sites. |
| **Unique Code** | Read-only, generated when the system was created. |
| **Base internet address** | The site address. |
| **Identity used** | "Select or create the identity to access the jira system". The list holds the Jira identities; its create action opens **Creating identity** with the type **TOKEN**: **Description**, **User** (the account e-mail) and **Token** (the API token), button **Insert**. |

Click **Save**: the connection test runs again before the change is stored. If it fails here, the window may show only a generic error: the detail is in the Gebo.ai log (D.5).

#### Rotate the token

1. In Atlassian create a new classic token for the same account (A.4).
2. In Gebo.ai, Setup > Atlassian jira integration > **Edit system** > **Identity used**: create a new identity of type **TOKEN** with the account e-mail as **User** and the new token as **Token**, click **Insert** and select it.
3. Click **Save**. The test runs with the new token. The data sources keep working: they refer to the system, not to the token.
4. Publish a data source or wait for its next scheduled check, then revoke the old token in Atlassian.

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* contents of a configured system are read, *how often* they are re-checked and *who* can read them in Gebo.ai. This part creates a Jira data source and publishes it, so that its contents are converted, indexed and available to the chat.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the dialog **Editing a Knowledge base**, tab **General infos**, type the **Description** (for example "Company knowledge base"). Leave **Used embedding models** empty to use the system default embedding model. The tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**. In **Editing a project or item** type the **Description** (for example "Support and service desk") and click **Save**. The project appears under the knowledge base.

### C.2 Add the Jira data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+jira**. The menu lists one entry per kind of source installed (upload files, file systems, the enterprise systems, MCP servers...).
3. The editor **Sharing jira contents** opens with the project already filled in.

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete**, and the tabs **Settings**, **Security access settings** and **Logs** (enabled after the first save). Tab **Settings**:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **jira system** | yes | The system created in Part B ("Select a jira server"). The list can also create a new system. It cannot be changed after the first save. |
| **Selected spaces or pages/subpages** | yes | What to share, chosen in the tree selector below (help: "Shared jira projects and tickets hierarchy contents"). The label is shared with Confluence: here *spaces* are Jira projects and *pages* are issues. It cannot be changed after the first save. |
| **Spaces, pages and subpages organization criterias** | no | A few sentences telling the AI how these contents are organized (what a folder, project or space means, naming conventions). The model reads it when it searches: good criteria give better answers. |
| **Contents updates checks schedule** | no | When Gebo.ai re-reads the source to pick up new, changed and deleted contents. Default: "Not scheduled: this source is re-read only when it is published by hand". See C.4. |
| **Open zip files** | no | Tick it to read the documents inside zip archives: each file of the archive becomes a document under the archive. Damaged archives, or archives over 4 GB, stay one document. |
| **Contains personal data** | no | Tick it when the contents hold personal data (GDPR/NIS2). Data flows starting from this source are then marked as carrying personal data in the compliance register (Admin > Compliance). |

Example of organization criteria: "Project SUP holds the customer tickets; project OPS the internal operations; issue type Bug is a fault, Story a requested change; labels name the product."

#### Choose the contents in the tree

Click the edit icon (pencil) of **Selected spaces or pages/subpages**. The dialog **Choose elements** opens and browses Jira **live**, with the credential of the system you chose: you see exactly what that account can see.

- **Refresh** reloads the tree from the remote system.
- **Selected elements** lists what you ticked so far; the x on an element removes it.
- **Filter the loaded elements** filters the nodes already loaded (it does not search the remote system: expand the branches first).
- Expand a node with its arrow and tick the elements to share. Ticking a container (a folder, a space, a project) shares everything inside it, including what will be added later.
- Click **OK** to copy the selection into the form, **Cancel** to discard it.

```
<Project name>                    one root per project the account can browse
 +-- <KEY-1> <summary>            a top-level issue (no parent)
 |    +-- <KEY-7> <summary>       its child issues (sub-tasks, child work items)
 +-- <KEY-2> <summary>
```

- You can tick a whole project or single issues. A ticked issue brings its comments, attachments and child issues.
- A ticked project includes its future issues too: they are read at the next publication or scheduled check.
- Only projects where the account has **Browse projects** appear (A.3). If the account can see **more than 100 projects**, the tree may list only the first 100: give the account access only to the projects you want to share.

#### What becomes a document

- Each issue, with its description, is read together with **all its comments** and **all its attachments** (PDF, Office files, images... read by the document readers).
- Child issues are read under their parent issue, level after level.
- At each new publication only the changed items are read again; unchanged ones are skipped.

### C.4 Keep the contents up to date (schedule)

By default a data source is read only when you publish it by hand. To re-check it automatically click **Edit schedule** next to *Contents updates checks schedule*. The dialog **When should this source be re-checked?** offers the presets **Never**, **Every hour**, **Nightly**, **Twice a day**, **Working days** and **Once a week**; **Add a rule** combines several rules, and *The week at a glance* shows when the checks will run. Click **Confirm**.

- Hourly, daily and weekly times are resolved in the **time zone of the Gebo.ai server**, shown under the week view (for example *Europe/Rome*).
- A scheduled check reads only what changed: unchanged contents are skipped, changed ones are re-indexed, contents deleted at the source are removed from the knowledge base.
- Choose the frequency with the load on Jira in mind: big sources are better checked at night.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source. The fieldset **Who can read its contents** decides which Gebo.ai users and groups see the documents of this source in their chats.

- **As the parent**: the data source follows the list of its project and changes when the project list changes. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name* and click **Add to the list**; tick **Read** for each entry. With an empty list only the administrators reach the data source.
- The list is applied to the folders and documents **when the source is published**; a later change reaches the documents already indexed at the next publication.

> **Security:** Jira permissions are **not** copied into Gebo.ai: Gebo.ai reads everything the Atlassian account sees (issue security levels and restricted comments included, according to A.3), and this list is the only thing that decides who reads those documents in Gebo.ai.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears at once under the project in the knowledge base tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!** ("Saves and let these contents be available in knowledge base for LLMs"). A publication job starts: Gebo.ai reads the selected contents, converts them to text, splits them into chunks and indexes them for semantic and full-text search.
3. The **Publishing log** window follows the job: *Published content configuration*, *Start date/time*, *End date/time* and *Status*. The tab **Processes stats** shows, for each phase (Analyzing documents list, Documents tokenization, Semantic indexing...), the received, processed, error, discarded and deleted documents; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. A status *Not processed completely* or error counts above zero mean that some contents could not be read: open **Publication log** and see Part D.
5. Close the log and expand the data source in the tree: the indexed contents are listed under it.

> **Note:** The screenshots of this section come from an earlier release with a horizontal top menu instead of the side menu; the windows and their contents are unchanged. The tab **Logs** of the data source keeps the history of its ingestion jobs.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**. The default chat profile searches every knowledge base you can access; a chat profile limited to some knowledge bases is configured in *Admin > Rag chat profiles*.
2. Ask a question whose answer is only in the Jira contents you published, for example: "Which open issues of project Support mention the VPN?" or "What do the comments of SUP-123 say about the export?".
3. The answer quotes the contents and cites them. Under the answer, **Found docs** lists the documents used (open them with their link) and **AI Called functions** lists the search tools the AI used.

> **Note:** Live search: as soon as one Jira system exists, the AI can also query Jira directly (the external search *Jira Search*, offered in the chat as *Deep search/Jira Search*). It turns the question into a Jira query (projects, issue types, keys, words in summary and description, labels, priority, status, versions, assignee, reporter, creator) and runs it **with the account of the Jira system**, not with the Jira rights of the person chatting. Who may use external sources is set in Setup > External search > **Configure Deep search** (**External sources searchable by everyone by default**, **Per data source user/groups access**).

### C.8 Change or remove the data source

- Open the data source from the tree to change its description, criteria, schedule or access list, then **Save** (and **Publish!** to apply an access-list change to the documents already indexed).
- The system and the selected contents cannot be changed after the first save: to share different contents create another data source.
- **Delete** removes the data source together with its documents, their vectors and its ingestion records. The contents in the remote system are never touched: Gebo.ai only reads.

## Part D. Troubleshooting

### D.1 Jira-specific problems

#### Messages in Gebo.ai

| Symptom | Cause | Fix |
| --- | --- | --- |
| **Cannot access Jira** on Create, without details | Any failure of the test: address with a path or a typo, the Gebo.ai user name left in **jira username**, token wrong, expired, revoked or scoped, account without Jira access, IP allowlist, network, proxy, certificate, a Jira Data Center. | Run A.9 from the Gebo.ai server; read the Gebo.ai log (D.5) after *Error trying inserting Jira system configuration*; fix and click **Create** again. |
| Save in **Editing jira system** refused with a generic error | The connection test failed (same causes). | Same as above. |
| The new system is called *Jira Cloud system* | The creation dialog always uses this description. | **Edit system**, change **Description**, **Save** (B.4). |
| Identities *Jira system account* you never used in **Identity used** | Left by failed creation attempts. | Delete them in the identities administration. |
| **System type** empty in the systems table | Normal for Jira systems. | Nothing to do. |
| Tree empty, or "The resource jira service on service: jira seems to be unaccessible for the given credentials" / "Inserted credentials maybe wrong or incompatible with the acessed content" | Jira answered 401 or 403 while listing the projects: token expired or revoked, account without Jira access or without Browse projects. | A.9 commands 1 and 3; renew the token (B.4); check A.2 and A.3. |
| "The resource jira service on service: jira does not exist" | Jira answered 404: wrong address, site renamed. | Fix **Base internet address** (B.4). |
| "Error comunicating with jira accessing content jira service", "The remote system seems to be down or having troubles" | Jira answered with a server error (5xx). | Check status.atlassian.com (https://status.atlassian.com/) and retry later. |
| "Error connecting to jira" | No HTTP answer: DNS, proxy, certificate, timeout. | D.2 and D.3. |
| The tree shows only some projects | No **Browse projects** on the others; or more than 100 projects visible to the account (only the first 100 may be listed). | Grant the permission (A.3); limit the account to the projects to share. |
| Issues, comments or attachments missing after the publication | Issue security levels, restricted comments, permission removed after the data source was saved. | A.3 and the Permission helper; publish again. |

#### Answers from Jira (seen with the tests of A.9 or in the Gebo.ai log)

| Symptom | Cause | Fix |
| --- | --- | --- |
| **401** `Client must be authenticated to access this resource.` | User name is not the e-mail of the token owner; token mistyped, truncated or with spaces; account password used instead of a token. | E-mail as user name, a fresh classic token copied with **Copy to clipboard**; test with A.9 command 1. |
| 401 on the site address, while the token works on `api.atlassian.com`; or 200 with an empty project list | A scoped token or a service-account token. | Create a classic token (**Create API token**) for a normal account (A.4). |
| 401 after months of working | Token expired (at most one year), revoked, or (from March 1, 2027) unused for 90 days. | New token (B.4); set a re-check schedule (C.4). |
| **Create API token** greyed out | An authentication policy blocks user API tokens. | Organization administrator: allow **User API tokens** (A.8). |
| 401 or 403 for an account of another organization | **API token access** blocked for external users. | Use a managed account, or allow token access (A.8). |
| **403** on every call from the Gebo.ai server, while the browser works | IP allowlist without the server's outgoing address. | Add the address to the allowlist (A.8). |
| 401 or 403 with header `X-Seraph-LoginReason: AUTHENTICATION_DENIED` | A CAPTCHA was triggered by repeated failed logins (for example Gebo.ai retrying with an old token). "If CAPTCHA has been triggered, you cannot use Jira's REST API to authenticate." | Fix the credential stored in Gebo.ai first, then sign in once in a browser as the account and solve the CAPTCHA (Basic auth for REST APIs (https://developer.atlassian.com/cloud/jira/platform/basic-auth-for-rest-apis/)). |
| 404 `Issue does not exist or you do not have permission to see it.` | Jira answers 404, not 403, for issues the account cannot see; or a wrong key or address. | Check permissions with the Permission helper (A.3) and the address. |
| 404 on `/rest/api/3/...` against your own Jira server | Jira Data Center or Server. | Not supported (A.10). |
| **429** Too Many Requests | Atlassian burst rate limit for API-token traffic. | Avoid publishing many Jira data sources at the same moment; spread the schedules (Rate limiting (https://developer.atlassian.com/cloud/jira/platform/rate-limiting/)). |
| Timeouts or refused connections to `*.atlassian.net`; issues read but attachments fail | A firewall or proxy blocks Atlassian domains or the media service that serves the attachments. | Allow the domains listed in *Before you start* (IP ranges (https://ip-ranges.atlassian.com)); configure the proxy of Gebo.ai (D.2). |
| 5xx | Atlassian incident. | Check status.atlassian.com (https://status.atlassian.com/), retry later. |

### D.2 Network, certificates and general problems

For Jira Cloud a certificate error almost always means a proxy that inspects TLS traffic and re-signs the Atlassian certificates with a company certificate authority: trust that authority as in D.4.

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Unknown host" / the host cannot be resolved | The Gebo.ai server cannot resolve the name (`localhost` from inside Docker, a name only in your PC's hosts file or VPN). | Use a DNS name the server resolves, the container name on a shared Docker network, or `host.docker.internal` for a service on the Docker host. Test from the server (D.3). |
| "Cannot connect" / connection refused / timeout | Wrong port, firewall, Jira down, an outbound proxy is required. | Test the address with curl from the Gebo.ai server or container (D.3). For a corporate proxy start Gebo.ai with `-Dhttps.proxyHost=proxy.your-company.com -Dhttps.proxyPort=3128 -Dhttp.nonProxyHosts="localhost\|*.internal"` in `JAVA_TOOL_OPTIONS`. |
| TLS error: "PKIX path building failed" / "unable to find valid certification path" | Jira uses a self-signed certificate or one signed by an internal certificate authority that the Java runtime of Gebo.ai does not trust. | Import the CA certificate into a truststore and start Gebo.ai with `-Djavax.net.ssl.trustStore=/certs/truststore.p12 -Djavax.net.ssl.trustStorePassword=...` (see D.4). Never disable certificate checks. |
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
curl -sv -u "<EMAIL>:<API_TOKEN>" https://your-company.atlassian.net/rest/api/3/project
# if curl is missing in the image, use a curl container on the same Docker network:
docker run --rm --network <gebo-network> curlimages/curl:latest \
  -sv -u "<EMAIL>:<API_TOKEN>" https://your-company.atlassian.net/rest/api/3/project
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
- More detail: raise the log level of the `ai.gebo.atlassian.jira` package to DEBUG (Spring Boot property `logging.level.ai.gebo.atlassian.jira=DEBUG`, for example as the environment variable `LOGGING_LEVEL_AI_GEBO_ATLASSIAN_JIRA=DEBUG`). Credentials are never written to the logs.
- The tab **Logs** of the data source and the **Publication log** of each publication keep the per-content messages.

Reading the result of the D.3 test: **200** with projects means credentials and network are fine, look at the permissions (A.3); **200** with `[]` means no visible project or a scoped token; **401** the e-mail or the token; **403** an IP allowlist or a blocked token; **404** the address or a Jira Data Center; no HTTP answer means DNS, port, proxy or certificate.

## URL references

Every address of Atlassian (Jira Cloud) used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of Atlassian (Jira Cloud)

| Page | Address | How to get there |
| --- | --- | --- |
| Atlassian account: API tokens (create, revoke) | https://id.atlassian.com/manage-profile/security/api-tokens | avatar > **Account settings** > **Security** > **Create and manage API tokens** (A.4, A.7) |
| Atlassian Administration (home) | https://admin.atlassian.com | sign in as an organization or site administrator; select the organization |
| Directory > Users (Jira app access) | https://admin.atlassian.com<br>Atlassian documents no direct address for this page: open it from the menu. | **Directory** > **Users** > the user > app access (A.2) |
| Directory > Service accounts (not to be used) | https://admin.atlassian.com<br>No direct address documented: open it from the menu. | **Directory** > **Service accounts** (A.2) |
| Apps > Sites > the site (site address) | https://admin.atlassian.com<br>The site page address contains `/s/<cloud-id>/` (Atlassian KB). | the organization > **Apps** > **Sites** > the site (A.6) |
| Authentication policies (User API tokens, token expiration) | https://admin.atlassian.com<br>No direct address documented: open it from the menu. | **Security** > **User security** > **Authentication policies** > the policy > **Edit** (A.8) |
| External users (API token access) | https://admin.atlassian.com<br>No direct address documented: open it from the menu. | **Security** > **User security** > **External users** > **API token access** (A.8) |
| IP allowlists | https://admin.atlassian.com<br>No direct address documented: open it from the menu. | **Security** > **Device security** > **IP allowlists** (A.8) |
| Jira Cloud site (Base internet address in Gebo.ai) | `https://<your-site>.atlassian.net` | the start of the address bar when Jira is open (A.6) |
| An issue (work item) of the site | `https://<your-site>.atlassian.net/browse/<KEY-12>` | open the issue in Jira; Gebo.ai needs only the part before `/browse` |
| Permission helper | `https://<your-site>.atlassian.net/secure/admin/PermissionHelperAdmin.jspa`<br>Deep link not in the vendor docs (Atlassian Community answer). | Settings (cog) > **System** > **Admin helper** > **Permission helper** (A.3) |
| Permission schemes (Browse spaces) | `https://<your-site>.atlassian.net/secure/admin/ViewPermissionSchemes.jspa`<br>Deep link and menu path not confirmed by the vendor docs. | Settings (cog) > **Work items** > **Permission schemes** (A.3) |
| Work item security schemes (security levels) | `https://<your-site>.atlassian.net/secure/admin/ViewIssueSecuritySchemes.jspa`<br>Deep link and menu path not confirmed by the vendor docs. | Settings (cog) > **Work items** > **Work item security schemes** (A.3) |
| REST test: who am I | `https://<your-site>.atlassian.net/rest/api/3/myself` | curl tests 1 and 5 of A.9 |
| REST: all projects (Gebo.ai connection test) | `https://<your-site>.atlassian.net/rest/api/3/project` | curl test 2 of A.9 and D.3; called by Gebo.ai on Create and Save |
| REST: projects of the tree (100 per page) | `https://<your-site>.atlassian.net/rest/api/3/project/search?maxResults=100` | curl test 3 of A.9; called by Gebo.ai for the tree roots |
| REST: JQL search (issues of a project, live search) | `https://<your-site>.atlassian.net/rest/api/3/search/jql` | curl test 4 of A.9; called by Gebo.ai for the tree, the ingestion and the chat's Jira Search |
| REST: one project | `https://<your-site>.atlassian.net/rest/api/3/project/<KEY>` | called by Gebo.ai during the ingestion |
| REST: one issue (description) | `https://<your-site>.atlassian.net/rest/api/3/issue/<KEY-12>` | called by Gebo.ai during the ingestion |
| REST: comments of an issue | `https://<your-site>.atlassian.net/rest/api/3/issue/<KEY-12>/comment` | called by Gebo.ai during the ingestion (20 per page) |
| REST: attachment metadata and content | `https://<your-site>.atlassian.net/rest/api/3/attachment/content/<id>`<br>Downloads are redirected to `api.media.atlassian.com`: allow it in the firewall. | called by Gebo.ai; metadata at `/rest/api/3/attachment/<id>` |
| Atlassian API gateway (scoped tokens only, not used) | `https://api.atlassian.com/ex/jira/<cloudId>` | A.5: the only address where scoped tokens work; Gebo.ai does not call it |
| Cloud ID of the site (scoped-token tests only) | `https://<your-site>.atlassian.net/_edge/tenant_info`<br>Not a supported API (Atlassian Community). | answers `{"cloudId":"..."}` |
| Atlassian Cloud status | https://status.atlassian.com/ | D.1: check before retrying on 5xx |
| Atlassian Cloud IP ranges | https://ip-ranges.atlassian.com | D.1: firewall rules |
| Jira Data Center: personal access tokens (not supported) | `https://<your-jira-server>/secure/ViewProfile.jspa`<br>Deep link of the profile page; the tokens tab is reached from it. Not in the vendor docs. | avatar > **Profile** > **Personal Access Tokens** > **Create token** (A.10) |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Manage API tokens for your Atlassian account | https://support.atlassian.com/atlassian-account/docs/manage-api-tokens-for-your-atlassian-account/ | classic and scoped tokens, creation, expiry, revocation (A.4, A.5, A.7) |
| Basic auth for REST APIs (Jira Cloud) | https://developer.atlassian.com/cloud/jira/platform/basic-auth-for-rest-apis/ | e-mail and token, CAPTCHA (A.4, D.1) |
| 401 unauthorized error when a service account accesses Jira or Confluence API | https://support.atlassian.com/atlassian-cloud/kb/401-unauthorized-error-when-service-account-accesses-jira-or-confluence-api/ | service accounts and scoped tokens (A.2) |
| Manage API tokens for service accounts | https://support.atlassian.com/user-management/docs/manage-api-tokens-for-service-accounts/ | scoped token permissions, scopes fixed at creation |
| Give users access to apps | https://support.atlassian.com/user-management/docs/give-users-access-to-products/ | Jira app access (A.2) |
| Atlassian Administration changelog | https://developer.atlassian.com/cloud/admin/changelog/ | tokens unused for 90 days revoked from March 1, 2027 (A.7) |
| Authentication policy settings for your organizations | https://support.atlassian.com/security-and-access-policies/docs/authentication-policy-settings-for-your-organizations/ | User API tokens, token expiration (A.7, A.8) |
| Set API token access | https://support.atlassian.com/security-and-access-policies/docs/set-api-token-access | external users (A.8) |
| What is API token access? | https://support.atlassian.com/security-and-access-policies/docs/what-is-api-token-access/ | external users |
| Specify IP addresses for app access | https://support.atlassian.com/security-and-access-policies/docs/specify-ip-addresses-for-product-access | IP allowlists (A.8) |
| IP addresses and domains for Atlassian cloud products | https://support.atlassian.com/organization-administration/docs/ip-addresses-and-domains-for-atlassian-cloud-products/ | firewall rules (Before you start, D.1) |
| Retrieve my Atlassian site's Cloud ID | https://support.atlassian.com/jira/kb/retrieve-my-atlassian-sites-cloud-id/ | Apps > Sites path, site address and Cloud ID (A.6) |
| Permissions for company-managed spaces | https://support.atlassian.com/jira-cloud-administration/docs/permissions-for-company-managed-projects/ | Browse spaces (A.3) |
| Manage space permissions | https://support.atlassian.com/jira-cloud-administration/docs/manage-project-permissions/ | permission schemes |
| Restrict sensitive data using work item security schemes | https://support.atlassian.com/jira-cloud-administration/docs/restrict-sensitive-data-using-work-item-security-schemes/ | security levels (A.3) |
| Check a user's access from a work item | https://support.atlassian.com/jira-cloud-administration/docs/check-a-users-access-from-a-work-item/ | Permission helper (A.3) |
| Use the Jira Admin Helper | https://support.atlassian.com/jira-cloud-administration/docs/use-the-jira-admin-helper | Admin helper (A.3) |
| Scopes for OAuth 2.0 (3LO) and Forge apps (Jira) | https://developer.atlassian.com/cloud/jira/platform/scopes-for-oauth-2-3LO-and-forge-apps/ | scopes of scoped tokens, restricted comments |
| Jira Cloud REST API v3 OpenAPI specification | https://developer.atlassian.com/cloud/jira/platform/swagger-v3.v3.json | endpoints and permissions Gebo.ai uses |
| Jira Cloud REST API v3 OpenAPI specification (static copy) | https://dac-static.atlassian.com/cloud/jira/platform/swagger-v3.v3.json | same specification |
| Rate limiting (Jira Cloud) | https://developer.atlassian.com/cloud/jira/platform/rate-limiting/ | 429 and Retry-After (D.1) |
| XSRF check failed when calling Cloud APIs | https://support.atlassian.com/atlassian-cloud/kb/xsrf-check-failed-when-calling-cloud-apis/ | 403 XSRF in own scripts |
| JRACLOUD-94545 | https://jira.atlassian.com/browse/JRACLOUD-94545 | scoped token on the site address: empty lists, 404 (A.5) |
| ACCESS-2586 | https://jira.atlassian.com/browse/ACCESS-2586 | menu path of the API tokens page; Create API token greyed out |
| Evolving Jira terminology: projects will soon be spaces | https://community.atlassian.com/forums/Jira-articles/Evolving-Jira-terminology-Projects-will-soon-be-Spaces/ba-p/3034977 | spaces and work items (Overview) |
| Community: Cannot find my own base URL | https://community.atlassian.com/forums/Jira-questions/Cannot-Find-My-Own-Base-URL/qaq-p/3169410 | non-administrators ask the site administrator (A.6) |
| Community: correct URL to get the cloud ID | https://community.atlassian.com/forums/Jira-questions/What-is-th-correct-URL-to-get-cloud-ID-in-jira/qaq-p/3218463 | `_edge/tenant_info` is not a supported API |
| Community: Jira Image of the Day, troubleshooting access | https://community.atlassian.com/forums/Jira-articles/Jira-Image-of-the-Day-Troubleshooting-Access-and-Permission/ba-p/3113173 | limits of the Permission helper (A.3) |
| Community: Client must be authenticated | https://community.atlassian.com/forums/Jira-questions/Jira-API-quot-Client-must-be-authenticated-to-access-this/qaq-p/3173294 | 401 causes (D.1) |
| Community: HTTP 410 errors from /rest/api/3/search | https://community.atlassian.com/forums/Jira-questions/HTTP-410-Errors-from-rest-api-3-search/qaq-p/3109922 | removed search endpoint (own scripts) |
| mcp-atlassian issue 968 | https://github.com/sooperset/mcp-atlassian/issues/968 | 401 against 200 with scoped tokens |
| Jira Data Center REST API | https://developer.atlassian.com/server/jira/platform/rest/v10000/intro/ | Data Center answers REST v2 only (A.10) |
| Differences in REST APIs between Jira Data Center and Jira Cloud | https://community.developer.atlassian.com/t/what-are-the-differences-in-rest-apis-between-jira-data-center-and-jira-cloud/78178 | why Data Center is not supported (A.10) |
| Using personal access tokens (Data Center) | https://confluence.atlassian.com/enterprise/using-personal-access-tokens-1026032365.html | Bearer-only tokens (A.10) |
| JRASERVER-73908 | https://jira.atlassian.com/browse/JRASERVER-73908 | personal access tokens not usable with Basic authentication (A.10) |
| Disabling basic authentication (Data Center) | https://confluence.atlassian.com/enterprise/disabling-basic-authentication-1044776464.html | Data Center basic authentication |
| Data Center end of life | https://www.atlassian.com/licensing/data-center-end-of-life | Server and Data Center lifecycle |
| Jira Software 8.14.x release notes | https://confluence.atlassian.com/jirasoftware/jira-software-8-14-x-release-notes-1027133861.html | picture of the Create a personal access token form (A.10) |
| Jira Software 8.16.x release notes | https://confluence.atlassian.com/jirasoftware/jira-software-8-16-x-release-notes-1044110509.html | Allow basic authentication on API calls (Data Center) |
| How to reset failed user login count in Jira Data Center | https://support.atlassian.com/jira/kb/how-to-reset-failed-user-login-count-in-jira-data-center/ | CAPTCHA after failed logins (Data Center) |
| User receives repeated CAPTCHA prompts on login to Jira Data Center | https://support.atlassian.com/jira/kb/user-receives-repeated-captcha-prompts-on-login-to-jira-data-center/ | CAPTCHA message (Data Center) |
| PKIX path building failed | https://confluence.atlassian.com/display/KB/PKIX+path+building+failed | certificate errors behind a TLS-inspecting proxy (D.2, D.4) |
| Java Secure Socket Extension (JSSE) reference | https://docs.oracle.com/en/java/javase/21/security/java-secure-socket-extension-jsse-reference-guide.html | truststore properties (D.4) |
