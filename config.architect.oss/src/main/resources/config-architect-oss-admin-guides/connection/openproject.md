# Gebo.ai: OpenProject connection guide

Index OpenProject work packages, documents, meetings and news in Gebo.ai knowledge bases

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

The OpenProject integration reads OpenProject projects through the OpenProject API v3 and turns them into documents of a Gebo.ai knowledge base. Once published, the chat answers questions with the work packages, documents, meetings and news, citing them with a link back to OpenProject.

| Item | Details |
| --- | --- |
| What Gebo.ai reads | Projects: work packages (fields, description, activity with comments and changes, relations, attachments, child work packages), internal comments (each one a document of its own), documents, meetings with their agenda items, news, and the attachments of all of them. |
| Credential | One OpenProject **API token** of one OpenProject user (Gebo.ai calls it **API key**). Gebo.ai sends it with HTTP Basic authentication, with the fixed user name `apikey` and the token as the password, as the OpenProject API documentation describes. |
| Not supported | User name and password, OAuth applications, single sign-on tokens. Any credential other than a token is refused. |
| Access | Read only: Gebo.ai only reads from the API and never changes anything in OpenProject. |
| OpenProject version | Current OpenProject releases, on the OpenProject cloud or on your own servers. Tested with OpenProject 17.9. Several API tokens per user exist since OpenProject 14.3. |
| OpenProject prerequisite | An administrator must allow API tokens: **Enable API tokens** (A.3). |
| What Gebo.ai sees | Exactly what the OpenProject account sees: **internal comments included** when the account may see them. Use a dedicated account limited to the projects you want to share. |
| Live search in the chat | Besides the indexed contents, the AI can query OpenProject work packages live (by project, number, text, type, status, priority, dates) with the same account. |

> **Security:** Gebo.ai reads what the OpenProject account can see, internal comments included, and the chat's live search uses the same account. Never use an administrator account: create a dedicated, non-administrator account and make it a member only of the projects to share.

### Before you start

- An OpenProject administrator (for A.3 and A.4) and a way to sign in as the account Gebo.ai will use (to create its token in A.5).
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).
- The OpenProject address **as the Gebo.ai server reaches it** (for example `https://openproject.your-company.com`, or with a sub-path `https://intranet.your-company.com/openproject`).
- Network access from the Gebo.ai server to OpenProject (HTTPS port 443, or the port OpenProject uses). If OpenProject uses a certificate of an internal authority, see D.4.

## Part A. In OpenProject: enable API tokens and create the token

### A.1 Who does what

| Step | Who | Why |
| --- | --- | --- |
| A.2 Find the address | anyone who signs in to OpenProject |  |
| A.3 Enable API tokens | OpenProject administrator | only administrators reach *Administration* |
| A.4 Create the dedicated account and give it the projects | OpenProject administrator |  |
| A.5 Create the API token | **the account itself** | a token always belongs to the user who creates it |

### A.2 Find the OpenProject address

- **OpenProject cloud** (hosted by OpenProject): the address is the one you sign in at. Sign in and copy it from the browser address bar. If you do not remember it, use *Find your organization* on the OpenProject sign-in page: you receive an email with the installations you belong to (sign in to the Enterprise cloud (https://www.openproject.org/docs/enterprise-guide/enterprise-cloud-guide/sign-in/)).
- **OpenProject on your own servers** (packages, Docker, Kubernetes): the address is the host name configured for the instance (*Administration > System settings > General > Host name*, or the environment variable `OPENPROJECT_HOST__NAME`).
- If OpenProject is installed under a sub-path (for example `https://intranet.your-company.com/openproject`), the sub-path is part of the address.
- In Gebo.ai you type the address **without** `/api/v3` and without a final `/`: Gebo.ai adds `/api/v3` itself.

> **Important:** Since OpenProject 14.3 the server checks that each request is addressed to its configured host name. Gebo.ai must therefore call OpenProject with that host name, or with a name listed in `OPENPROJECT_ADDITIONAL__HOST__NAMES` (OpenProject 14.3 release notes (https://www.openproject.org/docs/release-notes/14-3-0/), environment configuration (https://www.openproject.org/docs/installation-and-operations/configuration/environment)).
> Example: when Gebo.ai reaches OpenProject on a Docker network as `http://openproject` while people use `https://openproject.your-company.com`, add `openproject` to the additional host names.

> **Note:** OpenProject cloud: the cloud server addresses (IP addresses) can change without notice, so allow the OpenProject host name, not IP addresses, if the Gebo.ai server goes out through a filtering proxy or firewall (Enterprise cloud FAQ (https://www.openproject.org/docs/enterprise-guide/enterprise-cloud-guide/enterprise-cloud-faq/)).

### A.3 Enable API tokens

1. Sign in to OpenProject as an administrator.
2. Click your avatar in the top right corner and choose **Administration**, then **API and webhooks** > **API**.
3. Tick **Enable API tokens** ("Decide whether users can create personal API tokens in their account settings. These tokens can be used to access the different APIs of OpenProject, such as APIv3 and MCP.").
4. Leave **Maximum API page size** as it is. Gebo.ai reads 100 items per call and keeps reading until it has the whole list, so a smaller maximum only means more calls, never missing items.
5. **Write access to read-only attributes**, **Enable docs page** and **Enable CORS** are not needed: Gebo.ai calls the API from its server, never from a browser, and never writes.
6. Click **Save**.
7. OpenProject on your own servers only: Gebo.ai signs in with HTTP Basic authentication, so Basic authentication on the API must stay enabled. It is enabled by default; the setting `apiv3_enable_basic_auth` (environment variable `OPENPROJECT_APIV3__ENABLE__BASIC__AUTH`) must not be `false` (OpenProject configuration (https://www.openproject.org/docs/installation-and-operations/configuration/)).

The Gebo.ai system editor points to the same place: "The API must be enabled in Administration, API and webhooks."

### A.4 Create a dedicated account for Gebo.ai

1. **Administration** > **Users and permissions** > **Users**, then click **+ User**.
2. Fill **First name**, **Last name** and **Email** (for example `gebo-reader@your-company.com`). Do **not** tick **Administrator**: an administrator sees everything in every project. Authentication source: internal (or your directory). Click **Create**.
3. On the user's page, tab **General**, section *Authentication*: choose **Assign a random password** or enter one, so that someone can sign in once as this account and create its token (A.5). If your OpenProject allows sign-in only through single sign-on, an assigned password may not work: the token must then be created in a single sign-on session of that account.
4. Tab **Projects**: choose each project to share, tick the role (see the table below) and click **Add**.

In OpenProject Enterprise editions the number of users is limited by the subscription: the dedicated Gebo.ai account counts as a user (Users (https://www.openproject.org/docs/system-admin-guide/users-permissions/users/)).

#### The role and its permissions

Permissions come from the **roles** the account has in each project (Roles and permissions (https://www.openproject.org/docs/system-admin-guide/users-permissions/roles-permissions/)). Use a role with view permissions only: create one in **Administration** > **Users and permissions** > **Roles and permissions** > **+ Role** (for example "Gebo reader"), or check the permissions of an existing read-only role.

| What Gebo.ai reads | Project module | Permission of the role |
| --- | --- | --- |
| The project list and each project | - | being a member of the project (any role) |
| Work packages, their activity, relations and attachments | **Work packages** | **View work packages** |
| Internal comments (OpenProject Enterprise add-on) | **Work packages**, internal comments enabled | **View internal comments**: only if internal comments must be indexed |
| Documents and their attachments | **Documents** | **View documents** |
| Meetings, agenda items and attachments | **Meetings** | **View meetings** |
| News | **News** | membership of the project |
| Names of authors and assignees | - | none needed: users the account cannot see are written as `user #<id>` |

- Do **not** grant any edit or create permission: Gebo.ai never writes.
- Check each project's modules in **Project settings** > **Modules**: OpenProject ignores the permissions of a module that is disabled in the project (permissions guide (https://www.openproject.org/docs/system-admin-guide/users-permissions/permissions-guide/)).
- Internal comments are an OpenProject Enterprise add-on (16.0 and later), enabled per project in **Project settings** > **Work packages** > **Internal comments** (work package settings (https://www.openproject.org/docs/user-guide/projects/project-settings/work-packages/)). Grant **View internal comments** only if you want them in Gebo.ai: there they are readable by whoever may read the data source.

> **Warning:** A module that is disabled in a project, or a missing view permission, produces **no error**: in Gebo.ai the matching section of the project (Work packages, Documents, Meetings, News) is simply empty. When a section looks empty, check the module and the role first.

### A.5 Create the API token

1. Sign in to OpenProject **as the Gebo.ai account** (the token always belongs to the user who creates it).
2. Click the avatar in the top right corner and choose **Account settings** (called *My account* in older releases).
3. In the left menu click **Access tokens**. Stay on the tab **Provider tokens** (tokens issued by OpenProject for other applications).
4. Find the section **API** ("API tokens allow third-party applications to communicate with this OpenProject instance via REST APIs."). The list is empty the first time. If the section or its button is missing, API tokens are disabled: go back to A.3.
5. Click **+ API token**. In the dialog **Create new API token** type a **Token name** (for example `Gebo.ai knowledge base`) and choose the **Expiration**: 7, 30, 60 or 90 days (default 30 days), **Custom date**, or **No expiration**. Click **Create**.
6. The dialog **The API token has been generated** shows the **Access token** with a copy button and the warning "This is the only time you will see this token. Make sure to copy it now." Click the copy icon and paste the token straight into Gebo.ai (B.2) or into a password manager. Copy the whole string as shown.
7. The token is now in the list with its **Created on** and **Expires** dates.

> **Warning:** An expired token stops every Gebo.ai publication and every live search on this system. OpenProject recommends an expiration date rather than *No expiration*: if you set one, put a reminder in your calendar to rotate the token before that date (B.5).

> **Tip:** OpenProject advises one token per application: "Use a separate token for each application or purpose." Do not reuse the Gebo.ai token elsewhere.

### A.6 Expiry, rotation, revocation

| Topic | Behaviour |
| --- | --- |
| Expiry | When a token expires OpenProject rejects every request that uses it; the list marks it *Expired on ...*. An expired token cannot be renewed: create a new one and update Gebo.ai (B.5). |
| Rotation | Create a new token (A.5), put it in Gebo.ai (B.5), then delete the old token. |
| Revocation | Deleted tokens stop working at once. Locking the user (*Administration > Users > Lock permanently*) also stops its tokens. |
| Older OpenProject releases | Before 14.3 each user had a single API key: older releases may show one API key with a reset action instead of the token list. |

### A.7 Test the token before using it

Run these commands from the Gebo.ai server (see D.3), replacing the address, `<API_TOKEN>` and `<identifier>` (the project identifier shown in the project address):

```
# 1. identity: the same call as the Gebo.ai connection test (user name "apikey")
curl -sS -u "apikey:<API_TOKEN>" https://openproject.your-company.com/api/v3/users/me
#    expected: 200 and a JSON body with "_type":"User" and the account's name
 
# 2. projects the account sees (the roots of the Gebo.ai tree)
curl -sS -u "apikey:<API_TOKEN>" \
  "https://openproject.your-company.com/api/v3/projects?pageSize=100&offset=1"
```

```
# 3. work packages of a project: 403 or 404 means module disabled or permission missing
curl -sS -u "apikey:<API_TOKEN>" \
  "https://openproject.your-company.com/api/v3/projects/<identifier>/work_packages?pageSize=1"
 
# 4. status code only
curl -sS -o /dev/null -w '%{http_code}\n' -u "apikey:<API_TOKEN>" \
  https://openproject.your-company.com/api/v3/users/me
```

- **401**: token mistyped, expired or deleted, user locked, or Basic authentication disabled on the server (A.3, last step).
- **404** on `/api/v3/users/me`: wrong address (sub-path missing, `/api/v3` typed twice) or not an OpenProject server.
- OpenProject also accepts the token as `Authorization: Bearer <API_TOKEN>`, but Gebo.ai uses Basic authentication: test with `-u "apikey:..."` as above.

## Part B. In Gebo.ai: add the OpenProject system

### B.1 Open Gebo.ai and the Setup area

Every step of this part is done in the Gebo.ai web interface with a Gebo.ai **administrator** account (a user with the ADMIN role). A normal user does not see the Setup and Admin entries of the side menu.

1. Open a browser on a computer that can reach the Gebo.ai server and go to `http://localhost:12999` (the local installation; on a server use its address, for example `https://gebo.your-company.com`).
2. Sign in with the administrator account. The home page is the chat; the side menu on the left lists **Chat**, **Human in the loop**, **Notifications**, **Setup**, **Admin** and **Api Keys/MCP**. If the side menu is collapsed, open it with the menu button (three lines) at the top left.
3. Click **Setup** (address `http://localhost:12999/ui/admin-setup`). The page **Choose a setup section** shows the setup groups as tabs: *Platform*, *AI Models, agents & interoperability*, *Security*, *Enterprise integrations*, *Knowledge & chat*, *External search*. Each tab shows how many of its sections are already completed (for example *5/11*).
4. Open the tab **Enterprise integrations** ("Filesystems and enterprise systems whose contents can be indexed"). A green tick marks the sections that already have at least one system configured; the pencil icon marks those still to do.
5. Click the section **OpenProject integration** ("OpenProject projects: work packages with their activity, relations and attachments, documents, meetings and news"). The page shows the breadcrumb *Setup home > OpenProject integration*, the link **Back to setup home page** and the panel **Setup company OpenProject systems** with the button **+ OpenProject system** and the table of the systems already configured.

> **Note:** If the section **OpenProject integration** is missing from the tab, the module of this integration is not installed in your Gebo.ai edition or deployment: ask whoever installed Gebo.ai.

### B.2 Create the OpenProject system

Click **+ OpenProject system**. The dialog **Create OpenProject system configuration** opens, with the buttons **Create** (enabled when the form is valid) and **Cancel**.

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for this OpenProject, for example `Company OpenProject` (prefilled "OpenProject system", max 120 characters). The system code is generated from it. |
| **Base internet address** | yes | The OpenProject root address as the Gebo.ai server reaches it (A.2): `https://openproject.your-company.com`, or `https://intranet.your-company.com/openproject` with a sub-path. No `/api/v3`. A final `/` is removed. Help: "Address of the OpenProject server, without /api/v3 (e.g. https://openproject.example.com)". |
| **API key** | yes | The API token copied in A.5 (the field is masked). Help: "API key of the OpenProject account Gebo.ai reads with: My account, Access tokens, API". |

Under the fields the dialog reminds: "Gebo.ai reads what this account can see in OpenProject, internal comments included: use an account limited to the projects you want to share."

> **Important:** The address you type is used **by the Gebo.ai server**, not by your browser. When Gebo.ai runs in Docker, `localhost` means the Gebo.ai container itself: to reach an OpenProject on your own computer use `host.docker.internal` (Docker Desktop), and on the same Docker network use the container name.
> Names that exist only in your PC's hosts file, or that resolve only through a VPN running on your PC, are not known to the Gebo.ai server.

### B.3 Click Create: the connection test

When you click **Create**, Gebo.ai stores the credential as an encrypted **identity** (a secret: only its code is written on the system record), then **tests the connection** to OpenProject with `GET <address>/api/v3/users/me`. If the test fails the dialog stays open, shows the error and nothing is saved; fix the values and click **Create** again. If the test passes the dialog closes and the system appears in the table with its generated **Config code**.

> **Tip:** Every later **Save** of the system re-runs the same connectivity test. When a save is refused, read the message: the system is not saved precisely because the credential or the address does not work any more.

The identity is stored with the description *OpenProject system <Description> account*. On success Gebo.ai reports **OpenProject connected** — "Connected to <address> as <login>". The errors the test can show:

| Title | Detail | Usual cause |
| --- | --- | --- |
| Cannot connect to OpenProject | OpenProject refused the credentials (401): check the API key of the OpenProject system, it may have been revoked or its user locked | token mistyped, expired or deleted, user locked, Basic authentication disabled on the server |
| Cannot connect to OpenProject | The OpenProject account cannot see this content (403) | OpenProject refused the identity check: check the token, the user status and any proxy in front of OpenProject |
| Cannot connect to OpenProject | No OpenProject API v3 at this address (404): check the base URI, without /api/v3 | `/api/v3` typed in the address, wrong sub-path, not an OpenProject server |
| Cannot connect to OpenProject | OpenProject answered <code> <status> | any other HTTP status, for example 400, 500, or 502/503 from a proxy |
| Cannot reach OpenProject | Unknown host <host>: check the base URI of the OpenProject system | DNS: see the note on addresses above |
| Cannot reach OpenProject | Cannot connect to <address>: check the base URI and that OpenProject is running | port closed, firewall, OpenProject down |
| Cannot reach OpenProject | No answer from <address> in time: check the base URI and the network | network or proxy timeout |
| Cannot reach OpenProject | TLS error talking to <address>: <message> | certificate not trusted or host name mismatch (D.4) |
| No base URI / No credentials | The OpenProject server address / credentials are missing | empty field |
| Wrong credentials type | OpenProject accepts an API key (token) only, not <type> credentials | an identity of another type chosen in the system editor (B.4) |
| Credentials access error | Something went wrong reading the stored credentials | the stored identity cannot be read: enter the token again (B.5) |

### B.4 Edit the system later

In the systems table **Edit system** opens **Editing OpenProject system** with the buttons **Save**, **Test connection**, **Cancel** and **Delete**, and the fields **Description**, **Unique Code** (read-only), **Base internet address** and **Identity used** ("The API key (token) of the OpenProject account Gebo.ai reads with. Gebo.ai sees what this account sees, internal comments included."). The list of **Identity used** has an action to create a new identity, of type *Token* only. **Test connection** runs the test without saving; **Save** runs it before saving.

> **Note:** Before you **Delete** a system, delete the data sources that use it (Part C): they cannot read anything without their system.

### B.5 Rotate the token

1. In OpenProject create a new token for the same account (A.5) and copy it.
2. In Gebo.ai, Setup > OpenProject integration > **Edit system** > *Identity used*: create a new identity (dialog **Creating identity**): a **Description** such as `OpenProject token 2027-01`, **User** `apikey`, **Token** the new value, then **Insert**. Select it in **Identity used**.
3. Click **Test connection** ("OpenProject connected"), then **Save**. The data sources keep working: they refer to the system, not to the token.
4. In OpenProject delete the old token: it stops working at once.

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* contents of a configured system are read, *how often* they are re-checked and *who* can read them in Gebo.ai. This part creates a OpenProject data source and publishes it, so that its contents are converted, indexed and available to the chat.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the dialog **Editing a Knowledge base**, tab **General infos**, type the **Description** (for example "Company knowledge base"). Leave **Used embedding models** empty to use the system default embedding model. The tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**. In **Editing a project or item** type the **Description** (for example "Support and service desk") and click **Save**. The project appears under the knowledge base.

### C.2 Add the OpenProject data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+openproject**. The menu lists one entry per kind of source installed (upload files, file systems, the enterprise systems, MCP servers...).
3. The editor **Sharing OpenProject contents** opens with the project already filled in.

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete**, and the tabs **Settings**, **Security access settings** and **Logs** (enabled after the first save). Tab **Settings**:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **OpenProject system** | yes | The system created in Part B ("Select an OpenProject server"). It cannot be changed after the first save. |
| **Selected OpenProject contents** | yes | What to share, chosen in the tree selector below: "Projects, or their work packages, documents, meetings and news sections, single work packages (with their activity, attachments and children), documents, meetings and news". It cannot be changed after the first save. |
| **Contents organization criteria** | no | A few sentences telling the AI how these contents are organized (what a folder, project or space means, naming conventions). The model reads it when it searches: good criteria give better answers. |
| **Contents updates checks schedule** | no | When Gebo.ai re-reads the source to pick up new, changed and deleted contents. Default: "Not scheduled: this source is re-read only when it is published by hand". See C.4. |
| **Open zip attachments** | no | Tick it to read the documents inside zip archives: each file of the archive becomes a document under the archive. Damaged archives, or archives over 4 GB, stay one document. |
| **Contains personal data** | no | Tick it when the contents hold personal data (GDPR/NIS2). Data flows starting from this source are then marked as carrying personal data in the compliance register (Admin > Compliance). |

Example of organization criteria: "One OpenProject project per customer; work packages of type Bug are support cases; meetings are the weekly steering committees."

#### Choose the contents in the tree

Click the edit icon (pencil) of **Selected OpenProject contents**. The dialog **Choose elements** opens and browses OpenProject **live**, with the credential of the system you chose: you see exactly what that account can see.

- **Refresh** reloads the tree from the remote system.
- **Selected elements** lists what you ticked so far; the x on an element removes it.
- **Filter the loaded elements** filters the nodes already loaded (it does not search the remote system: expand the branches first).
- Expand a node with its arrow and tick the elements to share. Ticking a container (a folder, a space, a project) shares everything inside it, including what will be added later.
- Click **OK** to copy the selection into the form, **Cancel** to discard it.

```
<Project name> (<identifier>)     one root per project the account sees
 +-- Documents                     empty if the Documents module is off or not visible
 |    +-- <document>               the document + its attachments
 +-- Meetings                      empty if the Meetings module is off or not visible
 |    +-- <title> <yyyy-mm-dd>     the meeting + its agenda items and attachments
 +-- News                          empty if the News module is off
 |    +-- <news item>
 +-- Work packages                 empty if the Work packages module is off or not visible
      +-- #<id> <subject>          top-level work package + activity, relations
           +-- <attachment>
           +-- #<id> internal comment <n>     only if the account may see them
           +-- #<id> <child subject>          child work packages
```

- You can tick a whole project, one section (Documents, Meetings, News, Work packages), a single work package, document, meeting or news item, an attachment or an internal comment.
- A project does **not** include its subprojects: tick them separately.
- Under *Work packages* Gebo.ai lists the top-level work packages of the project; child work packages are read under their parent.
- A section of a module that is disabled, or that the account may not view, is shown empty, without an error (A.4).

#### What becomes a document

- One document per work package, titled *#<id> <subject>*, with its fields, description, activity (comments and changes) and relations. Its attachments, internal comments and child work packages are documents of their own in the same folder.
- One document per **internal comment** (OpenProject Enterprise), flagged internal; internal comments are never part of the work package text.
- One document per attachment (PDF, Office files, images... read by the document readers).
- One document per OpenProject document, per meeting (with its agenda items) and per news item.
- At each new publication only the changed items are read again; an item OpenProject no longer finds is removed, and an internal comment that is no longer internal is removed; a read failure never deletes documents already indexed.

### C.4 Keep the contents up to date (schedule)

By default a data source is read only when you publish it by hand. To re-check it automatically click **Edit schedule** next to *Contents updates checks schedule*. The dialog **When should this source be re-checked?** offers the presets **Never**, **Every hour**, **Nightly**, **Twice a day**, **Working days** and **Once a week**; **Add a rule** combines several rules, and *The week at a glance* shows when the checks will run. Click **Confirm**.

- Hourly, daily and weekly times are resolved in the **time zone of the Gebo.ai server**, shown under the week view (for example *Europe/Rome*).
- A scheduled check reads only what changed: unchanged contents are skipped, changed ones are re-indexed, contents deleted at the source are removed from the knowledge base.
- Choose the frequency with the load on OpenProject in mind: big sources are better checked at night.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source. The fieldset **Who can read its contents** decides which Gebo.ai users and groups see the documents of this source in their chats.

- **As the parent**: the data source follows the list of its project and changes when the project list changes. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name* and click **Add to the list**; tick **Read** for each entry. With an empty list only the administrators reach the data source.
- The list is applied to the folders and documents **when the source is published**; a later change reaches the documents already indexed at the next publication.

> **Security:** OpenProject permissions are **not** copied into Gebo.ai: Gebo.ai reads everything the OpenProject account sees (internal comments included, according to A.4), and this list is the only thing that decides who reads those documents in Gebo.ai.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears at once under the project in the knowledge base tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!** ("Saves and let these contents be available in knowledge base for LLMs"). A publication job starts: Gebo.ai reads the selected contents, converts them to text, splits them into chunks and indexes them for semantic and full-text search.
3. The **Publishing log** window follows the job: *Published content configuration*, *Start date/time*, *End date/time* and *Status*. The tab **Processes stats** shows, for each phase (Analyzing documents list, Documents tokenization, Semantic indexing...), the received, processed, error, discarded and deleted documents; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. A status *Not processed completely* or error counts above zero mean that some contents could not be read: open **Publication log** and see Part D.
5. Close the log and expand the data source in the tree: the indexed contents are listed under it.

> **Note:** The screenshots of this section come from an earlier release with a horizontal top menu instead of the side menu; the windows and their contents are unchanged. The tab **Logs** of the data source keeps the history of its ingestion jobs.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**. The default chat profile searches every knowledge base you can access; a chat profile limited to some knowledge bases is configured in *Admin > Rag chat profiles*.
2. Ask a question whose answer is only in the OpenProject contents you published, for example: "Which open bugs of project Customer portal mention the login page?" or "What was decided in the last steering committee meeting?".
3. The answer quotes the contents and cites them. Under the answer, **Found docs** lists the documents used (open them with their link) and **AI Called functions** lists the search tools the AI used.

> **Note:** Live search: as soon as one OpenProject system exists, the AI can also query OpenProject work packages directly: by project, work package number, words in subject, description and comments, type, status, open or closed, priority, creation and update dates. It runs with the OpenProject account of the system, over every configured OpenProject system, independently of the knowledge bases and of their access lists: it can find work packages of projects that no data source shares. Who may use external search sources is set in *Setup > External search* (**External sources searchable by everyone by default**, **Per data source user/groups access**). "Assigned to me" means assigned to the Gebo.ai OpenProject account, not to the person chatting.

### C.8 Change or remove the data source

- Open the data source from the tree to change its description, criteria, schedule or access list, then **Save** (and **Publish!** to apply an access-list change to the documents already indexed).
- The system and the selected contents cannot be changed after the first save: to share different contents create another data source.
- **Delete** removes the data source together with its documents, their vectors and its ingestion records. The contents in the remote system are never touched: Gebo.ai only reads.

## Part D. Troubleshooting

### D.1 OpenProject-specific problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "OpenProject refused the credentials (401): check the API key of the OpenProject system, it may have been revoked or its user locked" | Token mistyped or cut, expired, deleted; user locked. | Run the test of A.7. Check *Account settings > Access tokens* (the *Expires* column, "Expired on"), check that the user is not locked (*Administration > Users*) and that **Enable API tokens** is ticked (A.3). Create a new token and rotate it (B.5). |
| 401 in Gebo.ai although `curl -H "Authorization: Bearer ..."` works | Basic authentication on the API is disabled on the server (setting `apiv3_enable_basic_auth` set to `false`); Gebo.ai uses Basic authentication only. | Set the setting back to `true`, the default (A.3, last step). |
| 401 only through a reverse proxy, the call works on the direct address | The proxy asks for its own Basic authentication, or replaces or strips the `Authorization` header. | Exempt `/api/v3` from the proxy authentication and forward `Authorization` unchanged; or let Gebo.ai call OpenProject on an internal address that bypasses the proxy. |
| The test works with curl from your PC but not from Gebo.ai; or "OpenProject answered 400 ..." or another unexpected answer | Host name check (OpenProject 14.3 and later): the host name Gebo.ai uses (for example a Docker service name) is not the configured host name. The exact answer OpenProject gives in this case is not documented. | Add that name to the additional host names of OpenProject, or let Gebo.ai use the official host name (A.2). Behind a reverse proxy, keep the original host name (Apache: *ProxyPreserveHost On*; nginx: *proxy_set_header Host $host*). |
| "No OpenProject API v3 at this address (404): check the base URI, without /api/v3" | The address ends with `/api/v3` (Gebo.ai adds it again), the sub-path is wrong, or the address is not OpenProject. | Type only the root address, with the sub-path if OpenProject has one (A.2). |
| The tree shows no projects | The account is a member of no project, or the projects are archived. | Add the account to the projects with a role (A.4). |
| A project is listed but Work packages, Documents, Meetings or News are empty, without errors | The module is disabled in the project, or the role lacks **View work packages**, **View documents** or **View meetings**: OpenProject refuses and Gebo.ai shows the section empty. | Enable the module (*Project settings > Modules*) and the view permission of the role (A.4). |
| Internal comments are missing | OpenProject without the Enterprise add-on, internal comments not enabled in the project, or the role lacks **View internal comments**. | Enable them in *Project settings > Work packages > Internal comments* and grant **View internal comments**, only if you want them in Gebo.ai. |
| Subproject contents are missing | Subprojects are separate roots: selecting the parent does not include them. | Tick each subproject too, in the same or another data source. |
| Authors or assignees appear as `user #12` | The account cannot see that user. | Optional: let the account see the project members. The contents are indexed anyway. |
| Publication log: "Not found on OpenProject (404): it may have been deleted, or the account may not see it" | Item deleted, moved to a project the account cannot see, or permission removed. | Normal for deleted items (they are removed from the knowledge base); otherwise restore the access. |
| Publication log: "OpenProject answered 403 downloading the attachment <id>", or attachments missing | OpenProject keeps attachments on an external storage (for example S3) and hands out download links to a storage host the Gebo.ai server cannot reach. Check in your installation. | Allow the storage host on the network and the proxy of the Gebo.ai server. |
| Everything worked, then scheduled publications fail with 401 | The token expired (the default expiry is 30 days). | Create a token with a longer expiry or a custom date, rotate it (B.5) and plan the next rotation. |
| "Wrong credentials type - OpenProject accepts an API key (token) only, not USERNAME_PASSWORD credentials" | An identity of type user name and password was chosen in the system editor. | Choose or create an identity of type *Token* (B.5). |
| "Credentials access error - Something went wrong reading the stored credentials", or the tree says "Cannot read the credentials of the OpenProject system <code>" | Gebo.ai cannot read the stored identity (for example its encryption keys changed). | Enter the token again in a new identity (B.5). |
| Publication is slow on a big instance | Gebo.ai reads 100 items per call and makes calls per work package for activity, relations and attachments. | Expected. Schedule the checks at night rather than every hour. OpenProject's own API rate limiting, off by default, does not apply to the calls Gebo.ai makes. |
| OpenProject cloud: works from the office, not from the Gebo.ai server | The outbound firewall allows OpenProject by IP address; cloud IP addresses change without notice. | Allow the OpenProject host name, not IP addresses. |

### D.2 Network, certificates and general problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Unknown host" / the host cannot be resolved | The Gebo.ai server cannot resolve the name (`localhost` from inside Docker, a name only in your PC's hosts file or VPN). | Use a DNS name the server resolves, the container name on a shared Docker network, or `host.docker.internal` for a service on the Docker host. Test from the server (D.3). |
| "Cannot connect" / connection refused / timeout | Wrong port, firewall, OpenProject down, an outbound proxy is required. | Test the address with curl from the Gebo.ai server or container (D.3). For a corporate proxy start Gebo.ai with `-Dhttps.proxyHost=proxy.your-company.com -Dhttps.proxyPort=3128 -Dhttp.nonProxyHosts="localhost\|*.internal"` in `JAVA_TOOL_OPTIONS`. |
| TLS error: "PKIX path building failed" / "unable to find valid certification path" | OpenProject uses a self-signed certificate or one signed by an internal certificate authority that the Java runtime of Gebo.ai does not trust. | Import the CA certificate into a truststore and start Gebo.ai with `-Djavax.net.ssl.trustStore=/certs/truststore.p12 -Djavax.net.ssl.trustStorePassword=...` (see D.4). Never disable certificate checks. |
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
curl -sv -u "apikey:<API_TOKEN>" https://openproject.your-company.com/api/v3/users/me
# if curl is missing in the image, use a curl container on the same Docker network:
docker run --rm --network <gebo-network> curlimages/curl:latest \
  -sv -u "apikey:<API_TOKEN>" https://openproject.your-company.com/api/v3/users/me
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
- More detail: raise the log level of the `ai.gebo.openproject` package to DEBUG (Spring Boot property `logging.level.ai.gebo.openproject=DEBUG`, for example as the environment variable `LOGGING_LEVEL_AI_GEBO_OPENPROJECT=DEBUG`). Credentials are never written to the logs.
- The tab **Logs** of the data source and the **Publication log** of each publication keep the per-content messages.

Reading the result: **200** means credentials and network are fine, look at the projects, modules and roles (A.4); **401** the token, the user or Basic authentication; **404** the address; an unexpected **400** the host name check (A.2); no HTTP answer means DNS, port or certificate. If the Gebo.ai container has no shell for `docker exec`, use the `docker run` command of D.3.

## URL references

Every address of OpenProject used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of OpenProject

| Page | Address | How to get there |
| --- | --- | --- |
| Sign in | `https://<your-openproject>/login`<br>path from the OpenProject source, not given in the documentation | the OpenProject address, **Sign in** top right; cloud: *Find your organization* on the sign-in page |
| Administration, API and webhooks > API (Enable API tokens) | `https://<your-openproject>/admin/settings/api`<br>path from the OpenProject source, not given in the documentation | avatar > **Administration** > **API and webhooks** > **API** |
| Administration, System settings > General (Host name) | `https://<your-openproject>/admin/settings/general`<br>path from the OpenProject source, not given in the documentation | avatar > **Administration** > **System settings** > **General** |
| Users list (lock a user) | `https://<your-openproject>/users`<br>path from the OpenProject source, not given in the documentation | **Administration** > **Users and permissions** > **Users** |
| New user | `https://<your-openproject>/users/new`<br>path from the OpenProject source, not given in the documentation | **Administration** > **Users and permissions** > **Users** > **+ User** |
| A user, tab General (password) and tab Projects | `https://<your-openproject>/users/<user-id>/edit`<br>path from the OpenProject source, not given in the documentation; the tab name in the address may differ by release | **Administration** > **Users and permissions** > **Users** > the user |
| Roles and permissions | `https://<your-openproject>/admin/roles`<br>path from the OpenProject source, not given in the documentation | **Administration** > **Users and permissions** > **Roles and permissions** |
| New role | `https://<your-openproject>/admin/roles/new`<br>path from the OpenProject source, not given in the documentation | **Administration** > **Users and permissions** > **Roles and permissions** > **+ Role** |
| Project members | `https://<your-openproject>/projects/<identifier>/members`<br>path from the OpenProject source, not given in the documentation | open the project > **Members** |
| Project settings, Modules | `https://<your-openproject>/projects/<identifier>/settings/modules`<br>path from the OpenProject source, not given in the documentation | open the project > **Project settings** > **Modules** |
| Project settings, Work packages > Internal comments | `https://<your-openproject>/projects/<identifier>/settings/work_packages/internal_comments`<br>path from the OpenProject source, not given in the documentation | open the project > **Project settings** > **Work packages** > **Internal comments** (Enterprise add-on) |
| Account settings | `https://<your-openproject>/my/account`<br>path from the OpenProject source, not given in the documentation | avatar > **Account settings** (*My account* in older releases) |
| Account settings, Access tokens (API tokens) | `https://<your-openproject>/my/access_tokens`<br>path from the OpenProject source, not given in the documentation | avatar > **Account settings** > **Access tokens**, tab **Provider tokens**, section **API** |
| A project (link kept by Gebo.ai) | `https://<your-openproject>/projects/<identifier>`<br>address built by Gebo.ai | project list > the project; its sections add `/work_packages`, `/documents`, `/meetings`, `/news` |
| A work package (link kept by Gebo.ai) | `https://<your-openproject>/work_packages/<id>`<br>address built by Gebo.ai | the project > **Work packages** > the work package |
| A document, meeting or news item (link kept by Gebo.ai) | `https://<your-openproject>/<documents\|meetings\|news>/<id>`<br>address built by Gebo.ai | the project > **Documents**, **Meetings** or **News** > the item |
| An attachment (link kept by Gebo.ai) | `https://<your-openproject>/attachments/<id>`<br>address built by Gebo.ai | the attachment list of the work package, document or meeting |
| API v3: who am I | `https://<your-openproject>/api/v3/users/me`<br>user name `apikey`, password the token | Gebo.ai connection test (B.3); curl steps 1 and 4 of A.7 |
| API v3: projects | `https://<your-openproject>/api/v3/projects?pageSize=100&offset=1` | roots of the Gebo.ai tree; curl step 2 of A.7 |
| API v3: work packages of a project | `https://<your-openproject>/api/v3/projects/<identifier>/work_packages?pageSize=1` | Gebo.ai tree and publication; curl step 3 of A.7 |
| API v3: one work package, its activities and relations | `https://<your-openproject>/api/v3/work_packages/<id>/activities`<br>also `/api/v3/work_packages/<id>` and `/api/v3/relations` | Gebo.ai publication |
| API v3: documents, meetings and news | `https://<your-openproject>/api/v3/meetings/<id>/agenda_items`<br>also `/api/v3/documents`, `/api/v3/meetings`, `/api/v3/news` | Gebo.ai tree and publication |
| API v3: attachments | `https://<your-openproject>/api/v3/attachments/<id>/content`<br>list: `<container>/attachments` | Gebo.ai reads the attached files |
| API v3: users, types, statuses, priorities | `https://<your-openproject>/api/v3/users/<id>`<br>also `/api/v3/types`, `/api/v3/statuses`, `/api/v3/priorities` | names of authors and assignees, fields of the live search |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| OpenProject API introduction | https://www.openproject.org/docs/api/introduction/ | authentication with API tokens (user name `apikey`) |
| API and webhooks | https://www.openproject.org/docs/system-admin-guide/api-and-webhooks/ | Enable API tokens; picture of the API settings page |
| Access tokens | https://www.openproject.org/docs/user-guide/account-settings/access-tokens/ | creating, expiring and deleting API tokens; pictures of Access tokens, the API tokens list, the Create new API token dialog, the generated token and the token list |
| Account settings | https://www.openproject.org/docs/user-guide/account-settings/ | where the user finds Access tokens; picture of the user menu |
| Users | https://www.openproject.org/docs/system-admin-guide/users-permissions/users/ | creating and locking users, adding them to projects; pictures of the New user form and of the Projects tab |
| Roles and permissions | https://www.openproject.org/docs/system-admin-guide/users-permissions/roles-permissions/ | view permissions; picture of the roles page |
| Permissions guide | https://www.openproject.org/docs/system-admin-guide/users-permissions/permissions-guide/ | permissions of disabled modules |
| Project modules | https://www.openproject.org/docs/user-guide/projects/project-settings/modules/ | modules of a project; picture of Project settings > Modules |
| Work package settings | https://www.openproject.org/docs/user-guide/projects/project-settings/work-packages/ | internal comments |
| OpenProject configuration | https://www.openproject.org/docs/installation-and-operations/configuration/ | Basic authentication on the API (`apiv3_enable_basic_auth`) |
| OpenProject environment variables | https://www.openproject.org/docs/installation-and-operations/configuration/environment | host name and additional host names |
| OpenProject 14.3 release notes | https://www.openproject.org/docs/release-notes/14-3-0/ | host name check, several API tokens per user |
| OpenProject 16.0 release notes | https://www.openproject.org/docs/release-notes/16-0-0/ | internal comments |
| Enterprise cloud, sign in | https://www.openproject.org/docs/enterprise-guide/enterprise-cloud-guide/sign-in/ | finding the cloud address (A.2) |
| Enterprise cloud FAQ | https://www.openproject.org/docs/enterprise-guide/enterprise-cloud-guide/enterprise-cloud-faq/ | cloud addresses and IP addresses |
| OpenProject community, topic 13661 | https://community.openproject.org/topics/13661 | shape of the cloud addresses (not an official statement) |
| OpenProject community, topic 9544 | https://community.openproject.org/topics/9544 | proxy Basic authentication in front of the API (D.1) |
| OpenProject community, topic 8246 | https://community.openproject.org/topics/8246 | proxy Basic authentication in front of the API (D.1) |
| OpenProject forum, topic 18968 | https://community.openproject.org/projects/OP/forums/9/topics/18968 | host name check behind a proxy (D.1) |
| Java Secure Socket Extension (JSSE) reference | https://docs.oracle.com/en/java/javase/21/security/java-secure-socket-extension-jsse-reference-guide.html | truststore properties (D.4) |
| Java keytool | https://docs.oracle.com/en/java/javase/21/docs/specs/man/keytool.html | importing an internal certificate authority (D.4) |
| Java networking properties | https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/doc-files/net-properties.html | outbound proxy settings |
