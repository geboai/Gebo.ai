# Gebo.ai: Redmine connection guide

Index Redmine issues, notes, attachments, wiki pages and files in Gebo.ai knowledge bases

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

The Redmine integration reads Redmine projects through the Redmine REST API and turns them into documents of a Gebo.ai knowledge base. Once published, the chat answers questions with the issues, notes and wiki pages, citing them with a link back to Redmine.

| Item | Details |
| --- | --- |
| What Gebo.ai reads | Projects: issues (fields, description, public notes, related issues, sub-issues), private notes (each one a document of its own), issue attachments, wiki pages and their attachments, project files. |
| Credential | **API access key** of a Redmine account (recommended), sent in the HTTP header `X-Redmine-API-Key`; or **user name and password** (HTTP Basic authentication). The key is never put in the URL. |
| Not supported | Redmine OAuth applications, the `?key=` URL parameter, user impersonation (`X-Redmine-Switch-User`). |
| Redmine version | Redmine **4.1 or later** (the connection test calls `GET /my/account.json`, available since 4.1). Tested with Redmine 6. |
| Redmine prerequisite | An administrator must enable the REST web service (A.2). |
| What Gebo.ai sees | Exactly what the Redmine account sees: **private issues and private notes included**. Use a dedicated account limited to the projects you want to share. |
| Live search in the chat | Besides the indexed contents, the AI can query Redmine live (issues by project, number, text, tracker, status, priority, dates) with the same account. |

> **Security:** Gebo.ai reads what the Redmine account can see, private issues and private notes included, and the chat's live search uses the same account. Never use an administrator account: create a dedicated, non-administrator account and make it a member only of the projects to share.

### Before you start

- A Redmine administrator (for A.2 to A.4) and the password of the account Gebo.ai will use (to read its key in A.5).
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).
- The Redmine address **as the Gebo.ai server reaches it** (for example `https://redmine.your-company.com`, or with a sub-path `https://www.your-company.com/redmine`).
- Network access from the Gebo.ai server to Redmine (HTTPS port 443, or the port Redmine uses). If Redmine uses a certificate of an internal authority, see D.4.

> **Note:** Redmine is self-hosted software: every step of Part A is done on **your** Redmine. The public demo site and redmine.org have the REST API disabled, so they cannot be used to try the integration (redmine.org forum (https://redmine.org/boards/2/topics/55431)).

## Part A. In Redmine: enable the API and get the API key

### A.1 Who does what

| Step | Who | Why |
| --- | --- | --- |
| A.2 Enable the REST web service | Redmine administrator | only administrators reach *Administration* |
| A.3 Create the dedicated account | Redmine administrator |  |
| A.4 Give it a role in the projects | administrator or project manager |  |
| A.5 Read the API key | **the account itself** | the key is shown only on the user's own *My account* page; administrators cannot see or reset other users' keys (Redmine #28724 (https://www.redmine.org/issues/28724)) |

### A.2 Enable the REST web service

1. Sign in to Redmine as an administrator (`https://<your-redmine>/login`).
2. Top menu **Administration** (`https://<your-redmine>/admin`), then **Settings** (`https://<your-redmine>/settings`).
3. Open the tab **API** (`https://<your-redmine>/settings?tab=api`). In Redmine 7.0 the same settings are in the tab **Integrations** (`https://<your-redmine>/settings?tab=integrations`). Old forum posts that mention an "Authentication" tab refer to versions before 3.2.
4. Tick **Enable REST web service**. Leave **Enable JSONP support** unticked: Gebo.ai does not use it.
5. Click **Save**. Redmine confirms with *Successful update.*
6. Check: the *My account* page of any user now shows the section **API access key** in its right sidebar. If only *Atom access key* is shown, the REST API is still disabled.

Official reference: "You need to enable the API by checking Administration -> Settings -> API -> Enable REST web service" (Redmine REST API (https://www.redmine.org/projects/redmine/wiki/Rest_api)).

### A.3 Create a dedicated account for Gebo.ai

1. **Administration** > **Users** (`https://<your-redmine>/users`) > **New user**.
2. Fill **Login** (for example `gebo-reader`), **First name**, **Last name**, **Email** and **Language**. Leave **Administrator** unticked: an administrator has unrestricted access to every project. Set a password: you need it to sign in once and read the key.
3. Click **Create**. The status must be **Active**: a *Locked* user cannot sign in and its API key stops working; a *Registered* user is not activated yet (RedmineUsers (https://www.redmine.org/projects/redmine/wiki/RedmineUsers)).
4. If your Redmine enforces **two-factor authentication** (*Administration > Settings > Authentication*), this account must use the **API key** in Gebo.ai: Redmine refuses user name and password on the API for accounts with 2FA ("HTTP Basic authentication is not allowed. Use API key instead").
5. If the account must change its password at the next logon, sign in once in the browser and change it: until then the API answers 403 "You must change your password".

### A.4 Give the account access to the projects

Redmine grants permissions through **roles** on project **memberships** (RedmineRoles (https://www.redmine.org/projects/redmine/wiki/RedmineRoles)).

1. Create a read-only role: **Administration** > **Roles and permissions** (`https://<your-redmine>/roles`) > **New role** (for example "Gebo reader"), or reuse the built-in *Reporter*.
2. Tick the permissions Gebo.ai uses:

| Redmine permission | Needed for |
| --- | --- |
| **View Issues** (Issue tracking) | the *Issues* section: issues, public notes, attachments, sub-issues; live search of issues |
| **View private notes** | only if private notes must be indexed (each becomes a document flagged private) |
| **View wiki** (Wiki) | the *Wiki* section: wiki pages and their attachments |
| **View files** (Files) | the *Files* section |
| *Search projects* | the chat's live full-text search over issues and wiki pages. In Redmine 6 it is a public permission that every role has: there is no checkbox to tick |
| (no permission needed) | project list, enabled modules, identity check, lists of trackers, statuses and priorities |

3. Example of the role with the permissions ticked:
4. Set the role's **Issues visibility**: **All issues** lets Gebo.ai read private issues; the default **All non private issues** shows the non-private issues plus the private ones the user created or is assigned to; **Issues created by or assigned to the user** shows almost nothing for a service account. This choice silently changes what is indexed.
5. Add the account to each project to share: open the project > **Settings** > **Members** > **New member**, search the user, tick it and the role, click **Add**.
6. Check each project's modules: Gebo.ai shows the *Issues*, *Wiki* and *Files* sections of a project only when the modules **Issue tracking**, **Wiki** and **Files** are enabled. In Redmine 6.1 they are in the **Modules** box at the bottom of project > **Settings** > **Project**; older versions have a separate **Modules** tab.
7. Public projects: a signed-in non-member gets the permissions of the built-in **Non member** role on public projects. If *Non member* has *View Issues*, Gebo.ai also sees every public project: untick it, or take it into account.

### A.5 Read the API access key

1. Sign out, then sign in as the dedicated account (for example `gebo-reader`).
2. Top-right menu **My account** (`https://<your-redmine>/my/account`).
3. In the right sidebar find **API access key**. A new account has no key yet: the sidebar says *Missing an API access key*. Click **Show**: Redmine creates the key; reload the page and click **Show** again to see it.
4. The key is a 40-character hexadecimal string; on Redmine 6 a copy icon next to *Show* copies it. Below it Redmine writes *API access key created ... ago*.
5. Copy the key and keep it safe: you paste it in Gebo.ai in B.2. Note also the account **Login** for the optional *Account* field.
6. Under the key Redmine shows *API access key created ... ago* and *Last used ... ago* / *Never used*: after the Gebo.ai test the "last used" time changes, a handy check.

> **Warning:** The key is **not** under *Administration > Users > [user]*: it is only on the user's own *My account* page.

### A.6 Expiry, rotation, revocation

| Topic | Behaviour |
| --- | --- |
| Expiry | Redmine API keys do not expire. |
| Rotation | *My account* > *API access key* > **Reset** creates a new key and invalidates the old one ("Your API access key was reset."). Then update Gebo.ai (B.5). |
| Who can reset | Only the user; administrators cannot reset another user's key. |
| Password change | Does **not** reset the API key. |
| Emergency revocation | An administrator locks the user (*Administration > Users > Lock*): its key stops working at once. |

### A.7 Test the key before using it

Run these commands from the Gebo.ai server (see D.3), replacing the address, `<API_KEY>` and `<identifier>` (the project identifier shown in the project URL):

```
# 1. identity: the same call as the Gebo.ai connection test
curl -sS -H "X-Redmine-API-Key: <API_KEY>" https://redmine.your-company.com/my/account.json
#    expected: 200 {"user":{"id":..,"login":"gebo-reader",...}}
# same with user name and password
curl -sS -u 'gebo-reader:<PASSWORD>' https://redmine.your-company.com/my/account.json
 
# 2. projects the account sees (the roots of the Gebo.ai tree), 100 per page
curl -sS -H "X-Redmine-API-Key: <API_KEY>" "https://redmine.your-company.com/projects.json?limit=100&offset=0"
 
# 3. enabled modules of a project (decide the Issues / Wiki / Files sections)
curl -sS -H "X-Redmine-API-Key: <API_KEY>" "https://redmine.your-company.com/projects/<identifier>.json?include=enabled_modules"
 
# 4. open and closed top-level issues of the project (what Gebo.ai reads)
curl -sS -H "X-Redmine-API-Key: <API_KEY>" "https://redmine.your-company.com/issues.json?project_id=<identifier>&subproject_id=!*&status_id=*&parent_id=!*&limit=100"
 
# 5. wiki index and files
curl -sS -H "X-Redmine-API-Key: <API_KEY>" https://redmine.your-company.com/projects/<identifier>/wiki/index.json
curl -sS -H "X-Redmine-API-Key: <API_KEY>" https://redmine.your-company.com/projects/<identifier>/files.json
```

- **403** on `/my/account.json`: the REST web service is disabled (the key is ignored) or the account must change its password.
- **401**: wrong or reset key, locked user, wrong password, or user and password with 2FA.
- Redmine pages lists with `limit` (default 25, maximum 100) and `offset`; responses carry `total_count`.

## Part B. In Gebo.ai: add the Redmine system

### B.1 Open Gebo.ai and the Setup area

Every step of this part is done in the Gebo.ai web interface with a Gebo.ai **administrator** account (a user with the ADMIN role). A normal user does not see the Setup and Admin entries of the side menu.

1. Open a browser on a computer that can reach the Gebo.ai server and go to `http://localhost:12999` (the local installation; on a server use its address, for example `https://gebo.your-company.com`).
2. Sign in with the administrator account. The home page is the chat; the side menu on the left lists **Chat**, **Human in the loop**, **Notifications**, **Setup**, **Admin** and **Api Keys/MCP**. If the side menu is collapsed, open it with the menu button (three lines) at the top left.
3. Click **Setup** (address `http://localhost:12999/ui/admin-setup`). The page **Choose a setup section** shows the setup groups as tabs: *Platform*, *AI Models, agents & interoperability*, *Security*, *Enterprise integrations*, *Knowledge & chat*, *External search*. Each tab shows how many of its sections are already completed (for example *5/11*).
4. Open the tab **Enterprise integrations** ("Filesystems and enterprise systems whose contents can be indexed"). A green tick marks the sections that already have at least one system configured; the pencil icon marks those still to do.
5. Click the section **Redmine integration** ("Redmine projects: issues with their notes and attachments, wiki pages and files"). The page shows the breadcrumb *Setup home > Redmine integration*, the link **Back to setup home page** and the panel **Setup company Redmine systems** with the button **+ Redmine system** and the table of the systems already configured.

> **Note:** If the section **Redmine integration** is missing from the tab, the module of this integration is not installed in your Gebo.ai edition or deployment: ask whoever installed Gebo.ai.

### B.2 Create the Redmine system

Click **+ Redmine system**. The dialog **Create Redmine system configuration** opens, with the buttons **Create** (enabled when the form is valid) and **Cancel**.

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for this Redmine, for example `Company Redmine` (prefilled "Redmine system", max 120 characters). |
| **Authentication method** | yes | **API key (My account, API access key)** (default, recommended) or **Username and password**. The fields below change with it. Help: "How Gebo.ai signs in to Redmine. The API key is in My account, API access key, once the REST web service is enabled in Administration, Settings, API." |
| **Base internet address** | yes | The Redmine root address as the Gebo.ai server reaches it: `https://redmine.your-company.com`, or `https://www.your-company.com/redmine` with a sub-path. No `/api`, no `/projects`, no `.json`. A final `/` is removed. |
| **Account** (API key method) | no | The login of the account the key belongs to, for example `gebo-reader`. For reference only: it is never sent to Redmine. |
| **API key** (API key method) | yes | The key copied in A.5 (the field is masked). |
| **User name** / **Password** (user and password method) | yes | The Redmine login and its password. Not usable for accounts with two-factor authentication. |

Under the fields the dialog reminds: "Gebo.ai reads what this account can see in Redmine, private issues and private notes included: use an account limited to the projects you want to share."

> **Important:** The address you type is used **by the Gebo.ai server**, not by your browser. When Gebo.ai runs in Docker, `localhost` means the Gebo.ai container itself: to reach a Redmine on your own computer use `host.docker.internal` (Docker Desktop), and on the same Docker network use the container name.
> Names that exist only in your PC's hosts file, or that resolve only through a VPN running on your PC, are not known to the Gebo.ai server.

### B.3 Click Create: the connection test

When you click **Create**, Gebo.ai stores the credential as an encrypted **identity** (a secret: only its code is written on the system record), then **tests the connection** to Redmine with `GET <address>/my/account.json`. If the test fails the dialog stays open, shows the error and nothing is saved; fix the values and click **Create** again. If the test passes the dialog closes and the system appears in the table with its generated **Config code**.

> **Tip:** Every later **Save** of the system re-runs the same connectivity test. When a save is refused, read the message: the system is not saved precisely because the credential or the address does not work any more.

The identity is stored with the description *Redmine system <Description> account*. On success Gebo.ai reports **Redmine connected** — "Connected to <address> as <login>". The errors the test can show:

| Title | Detail | Usual cause |
| --- | --- | --- |
| Cannot connect to Redmine | Redmine refused the credentials (401) | wrong or reset key, wrong password, locked user, user and password with 2FA |
| Cannot connect to Redmine | Redmine refused the credentials (403) | REST web service disabled (A.2), or the account must change its password |
| Cannot connect to Redmine | No Redmine REST API at this address (404): check the base URI and that the REST web service is enabled in Administration, Settings, API | wrong address: sub-path missing, `/api` or `/projects` added |
| Cannot connect to Redmine | Redmine answered <code> <status> | any other HTTP status, for example 502/503 from a proxy |
| Cannot reach Redmine | Unknown host <host>: check the base URI of the Redmine system | DNS: see the note on addresses above |
| Cannot reach Redmine | Cannot connect to <address>: check the base URI and that Redmine is running | port closed, firewall, Redmine down |
| Cannot reach Redmine | No answer from <address> in time | network or proxy timeout |
| Cannot reach Redmine | TLS error talking to <address>: <message> | certificate not trusted or host name mismatch (D.4) |
| No base URI / No credentials | The Redmine server address / credentials are missing | empty field |

### B.4 Edit the system later

In the systems table **Edit system** opens **Editing Redmine system** with the buttons **Save**, **Test connection**, **Cancel** and **Delete**, and the fields **Description**, **Unique Code** (read-only), **Base internet address** and **Identity used** (the stored Redmine identities, with an action to create a new one of type *Token* or *Username/password*). **Test connection** runs the test without saving; **Save** runs it before saving.

### B.5 Rotate the key

1. In Redmine, *My account* > *API access key* > **Reset**, then **Show** and copy the new key.
2. In Gebo.ai, Setup > Redmine integration > **Edit system** > *Identity used*: create a new identity with the new key (or edit the existing one in the identities administration).
3. Click **Test connection**, then **Save**. The data sources keep working: they refer to the system, not to the key.

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* contents of a configured system are read, *how often* they are re-checked and *who* can read them in Gebo.ai. This part creates a Redmine data source and publishes it, so that its contents are converted, indexed and available to the chat.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the dialog **Editing a Knowledge base**, tab **General infos**, type the **Description** (for example "Company knowledge base"). Leave **Used embedding models** empty to use the system default embedding model. The tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**. In **Editing a project or item** type the **Description** (for example "Support and service desk") and click **Save**. The project appears under the knowledge base.

### C.2 Add the Redmine data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+redmine**. The menu lists one entry per kind of source installed (upload files, file systems, the enterprise systems, MCP servers...).
3. The editor **Sharing Redmine contents** opens with the project already filled in.

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete**, and the tabs **Settings**, **Security access settings** and **Logs** (enabled after the first save). Tab **Settings**:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **Redmine system** | yes | The system created in Part B ("Select a Redmine server"). It cannot be changed after the first save. |
| **Selected Redmine contents** | yes | What to share, chosen in the tree selector below: "Projects, or their issues, wiki and files sections, single issues (with their notes, attachments and sub-issues), wiki pages (with their child pages) and files". It cannot be changed after the first save. |
| **Contents organization criteria** | no | A few sentences telling the AI how these contents are organized (what a folder, project or space means, naming conventions). The model reads it when it searches: good criteria give better answers. |
| **Contents updates checks schedule** | no | When Gebo.ai re-reads the source to pick up new, changed and deleted contents. Default: "Not scheduled: this source is re-read only when it is published by hand". See C.4. |
| **Open zip attachments** | no | Tick it to read the documents inside zip archives: each file of the archive becomes a document under the archive. Damaged archives, or archives over 4 GB, stay one document. |
| **Contains personal data** | no | Tick it when the contents hold personal data (GDPR/NIS2). Data flows starting from this source are then marked as carrying personal data in the compliance register (Admin > Compliance). |

Example of organization criteria: "Project SD holds the customer tickets; the wiki of project OPS holds the runbooks; trackers Bug and Incident are faults, Feature are requests."

#### Choose the contents in the tree

Click the edit icon (pencil) of **Selected Redmine contents**. The dialog **Choose elements** opens and browses Redmine **live**, with the credential of the system you chose: you see exactly what that account can see.

- **Refresh** reloads the tree from the remote system.
- **Selected elements** lists what you ticked so far; the x on an element removes it.
- **Filter the loaded elements** filters the nodes already loaded (it does not search the remote system: expand the branches first).
- Expand a node with its arrow and tick the elements to share. Ticking a container (a folder, a space, a project) shares everything inside it, including what will be added later.
- Click **OK** to copy the selection into the form, **Cancel** to discard it.

```
<Project name> (<identifier>)     one root per project the account sees
 +-- Files                         only if the Files module is enabled
 |    +-- <file>
 +-- Issues                        only if the Issue tracking module is enabled
 |    +-- #<id> <subject>          the issue + its attachments, private notes, sub-issues
 +-- Wiki                          only if the Wiki module is enabled
      +-- <Page>                   the page + its attachments and child pages
```

- You can tick a whole project, one section (Issues, Wiki, Files), a single issue, a wiki page, a file or an attachment.
- A project does **not** include its subprojects: tick them separately.
- Under a project Gebo.ai reads its open **and closed** top-level issues; sub-issues are read under their parent.

#### What becomes a document

- One document per issue, titled *<Tracker> #<id>: <subject>*, with its fields, **Description**, **Sub-issues**, **Related issues** and **Notes** (public notes with author and date). The text is kept as written in Redmine (Textile or Markdown).
- One document per **private note** ("Private note on <Tracker> #<id>: ..."), flagged private with its author.
- One document per issue attachment (PDF, Office files, images... read by the document readers).
- One document per wiki page (with its attachment list) and one per wiki attachment; one per project file.
- At each new publication only the changed items are read again; an item deleted in Redmine (or a private note made public) is removed; a read failure never deletes documents already indexed.

### C.4 Keep the contents up to date (schedule)

By default a data source is read only when you publish it by hand. To re-check it automatically click **Edit schedule** next to *Contents updates checks schedule*. The dialog **When should this source be re-checked?** offers the presets **Never**, **Every hour**, **Nightly**, **Twice a day**, **Working days** and **Once a week**; **Add a rule** combines several rules, and *The week at a glance* shows when the checks will run. Click **Confirm**.

- Hourly, daily and weekly times are resolved in the **time zone of the Gebo.ai server**, shown under the week view (for example *Europe/Rome*).
- A scheduled check reads only what changed: unchanged contents are skipped, changed ones are re-indexed, contents deleted at the source are removed from the knowledge base.
- Choose the frequency with the load on Redmine in mind: big sources are better checked at night.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source. The fieldset **Who can read its contents** decides which Gebo.ai users and groups see the documents of this source in their chats.

- **As the parent**: the data source follows the list of its project and changes when the project list changes. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name* and click **Add to the list**; tick **Read** for each entry. With an empty list only the administrators reach the data source.
- The list is applied to the folders and documents **when the source is published**; a later change reaches the documents already indexed at the next publication.

> **Security:** Redmine permissions are **not** copied into Gebo.ai: Gebo.ai reads everything the Redmine account sees (private issues and notes included, according to A.4), and this list is the only thing that decides who reads those documents in Gebo.ai.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears at once under the project in the knowledge base tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!** ("Saves and let these contents be available in knowledge base for LLMs"). A publication job starts: Gebo.ai reads the selected contents, converts them to text, splits them into chunks and indexes them for semantic and full-text search.
3. The **Publishing log** window follows the job: *Published content configuration*, *Start date/time*, *End date/time* and *Status*. The tab **Processes stats** shows, for each phase (Analyzing documents list, Documents tokenization, Semantic indexing...), the received, processed, error, discarded and deleted documents; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. A status *Not processed completely* or error counts above zero mean that some contents could not be read: open **Publication log** and see Part D.
5. Close the log and expand the data source in the tree: the indexed contents are listed under it.

> **Note:** The screenshots of this section come from an earlier release with a horizontal top menu instead of the side menu; the windows and their contents are unchanged. The tab **Logs** of the data source keeps the history of its ingestion jobs.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**. The default chat profile searches every knowledge base you can access; a chat profile limited to some knowledge bases is configured in *Admin > Rag chat profiles*.
2. Ask a question whose answer is only in the Redmine contents you published, for example: "Which open bugs of project Service desk mention the VPN?" or "What does issue #1234 say about the export?".
3. The answer quotes the contents and cites them. Under the answer, **Found docs** lists the documents used (open them with their link) and **AI Called functions** lists the search tools the AI used.

> **Note:** Live search: as soon as one Redmine system exists, the AI can also query Redmine directly (tool *Redmine Search*): issues by project, issue number, words in subject, description and notes, tracker, status, open or closed, priority, creation and update dates. It runs with the Redmine account of the system, over every configured Redmine system, independently of the knowledge bases: who may use external search tools is set in the external search access settings. "Assigned to me" means assigned to the Gebo.ai Redmine account, not to the person chatting.

### C.8 Change or remove the data source

- Open the data source from the tree to change its description, criteria, schedule or access list, then **Save** (and **Publish!** to apply an access-list change to the documents already indexed).
- The system and the selected contents cannot be changed after the first save: to share different contents create another data source.
- **Delete** removes the data source together with its documents, their vectors and its ingestion records. The contents in the remote system are never touched: Gebo.ai only reads.

## Part D. Troubleshooting

### D.1 Redmine-specific problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Redmine refused the credentials (403)" on Create or Test connection | REST web service disabled: Redmine ignores the key and treats the call as anonymous. | A.2: tick **Enable REST web service** and save. |
| 403 although REST is enabled | The account must change its password. | Sign in in the browser as the account and change the password. |
| "Redmine refused the credentials (401)" | Wrong key, key reset, user locked, wrong password. | Copy the current key again (A.5), unlock the user, test again. |
| 401 with user and password, the key works | The account has two-factor authentication. | Switch **Authentication method** to the API key. |
| 401 with user and password only behind Apache (fcgid, mod_proxy) | The web server in front of Redmine does not pass the `Authorization` header. | Prefer the API key (custom header). Or fix Apache: `CGIPassAuth On` (Apache 2.4.13+), or for fcgid `RewriteRule ^(.*)$ dispatch.fcgi [E=X-HTTP_AUTHORIZATION:%{HTTP:Authorization},QSA,L]` (Redmine #8589 (https://www.redmine.org/issues/8589)). |
| 401 only through a proxy, WAF or single sign-on gateway | The gateway asks for its own login, strips unknown headers or answers with a login page. | Allow the Gebo.ai server, or use an internal address that bypasses the gateway; make sure `X-Redmine-API-Key` is forwarded. Compare `curl -v` direct and through the proxy. |
| "No Redmine REST API at this address (404)" | Wrong address: missing sub-path (`/redmine`), `/api` or `/projects` added, http redirected elsewhere. | Use the root address you see in the browser before `/projects`; test `curl <address>/my/account.json`. |
| The tree shows no projects | The account is a member of no project and *Non member* has no permission; projects archived or closed. | Add the memberships (A.4); check *Administration > Projects*. |
| A project has no Issues, Wiki or Files section | The module is not enabled in the project. | Project > Settings > Modules. |
| Some issues are missing | Role *Issues visibility* is not *All issues*; issues in a subproject (separate root); trackers not enabled for the role. | Set *All issues* if private issues must be read; tick the subprojects. |
| Private notes are not indexed | The role lacks **View private notes**. | Add the permission, only if wanted. |
| Publication log: "The Redmine account cannot see this content (403)" | Membership or permission removed after the data source was saved. | Restore the access, or share the contents with a new data source. |
| Publication log: "Not found on Redmine (404): it may have been deleted or the REST web service is not enabled" | Item deleted, project identifier changed, REST disabled later. | Select the contents again in a new data source; enable REST again. |
| The whole publication fails with "Redmine refused the credentials (401): check the API key or the password of the Redmine system" | Key reset or user locked after the setup. Gebo.ai checks the identity before reading, so it never deletes documents because of a revoked key. | Rotate the key in Gebo.ai (B.5). |
| 429 or 503 during big publications | Rate limiting by a proxy in front of Redmine (Redmine itself has no API rate limit). | Raise the proxy limit for the Gebo.ai server, or schedule the checks at night. |
| The browser shows a login prompt when you open an API address with a wrong key | Redmine up to 6.x sends a Basic authentication challenge also for key failures. | Harmless for Gebo.ai; changed in Redmine 7.0. |
| Answers show raw Textile or Markdown | Gebo.ai keeps the Redmine text as written. | Expected. |

### D.2 Network, certificates and general problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Unknown host" / the host cannot be resolved | The Gebo.ai server cannot resolve the name (`localhost` from inside Docker, a name only in your PC's hosts file or VPN). | Use a DNS name the server resolves, the container name on a shared Docker network, or `host.docker.internal` for a service on the Docker host. Test from the server (D.3). |
| "Cannot connect" / connection refused / timeout | Wrong port, firewall, Redmine down, an outbound proxy is required. | Test the address with curl from the Gebo.ai server or container (D.3). For a corporate proxy start Gebo.ai with `-Dhttps.proxyHost=proxy.your-company.com -Dhttps.proxyPort=3128 -Dhttp.nonProxyHosts="localhost\|*.internal"` in `JAVA_TOOL_OPTIONS`. |
| TLS error: "PKIX path building failed" / "unable to find valid certification path" | Redmine uses a self-signed certificate or one signed by an internal certificate authority that the Java runtime of Gebo.ai does not trust. | Import the CA certificate into a truststore and start Gebo.ai with `-Djavax.net.ssl.trustStore=/certs/truststore.p12 -Djavax.net.ssl.trustStorePassword=...` (see D.4). Never disable certificate checks. |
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
curl -sv -H "X-Redmine-API-Key: <API_KEY>" https://redmine.your-company.com/my/account.json
# if curl is missing in the image, use a curl container on the same Docker network:
docker run --rm --network <gebo-network> curlimages/curl:latest \
  -sv -H "X-Redmine-API-Key: <API_KEY>" https://redmine.your-company.com/my/account.json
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
- More detail: raise the log level of the `ai.gebo.redmine` package to DEBUG (Spring Boot property `logging.level.ai.gebo.redmine=DEBUG`, for example as the environment variable `LOGGING_LEVEL_AI_GEBO_REDMINE=DEBUG`). Credentials are never written to the logs.
- The tab **Logs** of the data source and the **Publication log** of each publication keep the per-content messages.

Reading the result: **200** means credentials and network are fine, look at the permissions (A.4); **403** means REST disabled or password to change; **401** the key or the user; **404** the address; no HTTP answer means DNS, port or certificate.

## URL references

Every address of Redmine used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of Redmine

| Page | Address | How to get there |
| --- | --- | --- |
| Sign in | `https://<your-redmine>/login` | Sign in link, top right |
| Administration (home) | `https://<your-redmine>/admin` | top menu **Administration** |
| Settings, tab API (enable the REST web service) | `https://<your-redmine>/settings?tab=api` | **Administration** > **Settings** > tab **API** |
| Users list | `https://<your-redmine>/users` | **Administration** > **Users** |
| New user | `https://<your-redmine>/users/new` | **Administration** > **Users** > **New user** |
| Roles and permissions | `https://<your-redmine>/roles` | **Administration** > **Roles and permissions** |
| New role | `https://<your-redmine>/roles/new` | **Administration** > **Roles and permissions** > **New role** |
| Project settings, members | `https://<your-redmine>/projects/<identifier>/settings/members` | open the project > **Settings** > tab **Members** |
| Project settings, modules | `https://<your-redmine>/projects/<identifier>/settings` | open the project > **Settings** > tab **Project**, box **Modules** (Redmine 6.1) |
| My account (API access key in the sidebar) | `https://<your-redmine>/my/account` | top-right **My account** |
| Show the API access key | `https://<your-redmine>/my/api_key` | **My account** > sidebar **API access key** > **Show** |
| REST test: who am I | `https://<your-redmine>/my/account.json`<br>needs the header `X-Redmine-API-Key` | curl test of D.3 |
| REST test: projects | `https://<your-redmine>/projects.json?limit=100&offset=0` | curl test of D.3 |
| REST test: issues of a project | `https://<your-redmine>/issues.json?project_id=<identifier>&status_id=*&limit=100` | curl test of D.3 |
| REST test: wiki and files of a project | `https://<your-redmine>/projects/<identifier>/wiki/index.json` | curl test of D.3; files: `/projects/<identifier>/files.json` |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Redmine REST API | https://www.redmine.org/projects/redmine/wiki/Rest_api | authentication, pagination, resources |
| Redmine REST API, Authentication | https://www.redmine.org/projects/redmine/wiki/Rest_api#Authentication (https://www.redmine.org/projects/redmine/wiki/Rest_api) | the API key header |
| Redmine roles and permissions | https://www.redmine.org/projects/redmine/wiki/RedmineRoles | roles, issue visibility, Non member; picture of the roles page |
| Redmine users | https://www.redmine.org/projects/redmine/wiki/RedmineUsers | user statuses, administrators; picture of the users list |
| Redmine accounts (My account) | https://www.redmine.org/projects/redmine/wiki/RedmineAccounts | picture of My account |
| Redmine project settings | https://www.redmine.org/projects/redmine/wiki/RedmineProjectSettings | members and modules |
| Redmine issue #28724 | https://www.redmine.org/issues/28724 | who can reset an API key |
| Redmine issue #8589 | https://www.redmine.org/issues/8589 | Authorization header lost behind Apache (D.1) |
| Redmine forum topic 55431 | https://redmine.org/boards/2/topics/55431 | the public demo site has the REST API disabled |
| Java Secure Socket Extension (JSSE) reference | https://docs.oracle.com/en/java/javase/21/security/java-secure-socket-extension-jsse-reference-guide.html | truststore properties (D.4) |
