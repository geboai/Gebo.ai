# Gebo.ai: Zammad connection guide

Index Zammad tickets, internal notes, attachments and knowledge base answers in Gebo.ai knowledge bases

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

The Zammad integration reads the Zammad helpdesk through the Zammad REST API and turns its tickets and knowledge base answers into documents of a Gebo.ai knowledge base. Once published, the chat answers questions with the tickets and answers, citing them with a link back to Zammad.

| Item | Details |
| --- | --- |
| What Gebo.ai reads | The tickets of the groups you choose (fields and the conversation of the public articles), internal notes (each one a document of its own), ticket attachments, and the knowledge base answers (published and internal ones) with their attachments. |
| Credential | A **personal access token** of a dedicated Zammad agent account (recommended), with the permissions **ticket.agent** and **knowledge_base.reader**, sent in the HTTP header `Authorization: Token token=...`. Alternative, from the system editor only: **user name and password** (HTTP Basic authentication). |
| Access | Read only: Gebo.ai never creates or changes tickets or answers. |
| Zammad version | Zammad hosted by Zammad or on your own servers. Tested with Zammad 7.3. On Zammad **older than 6.5** listing the groups needs an extra permission, **admin.group** (A.4). |
| Zammad prerequisite | **Token Access** enabled in *System > API* (it is on by default, A.3). Elasticsearch is not required. |
| What Gebo.ai sees | Exactly what the Zammad account sees: **internal notes and internal answers included**. Use a dedicated agent limited to the groups you want to share. |
| Live search in the chat | Besides the indexed contents, the AI can query Zammad live (tickets by group, number, text, state, priority, dates, and the knowledge base) with the same account. |

> **Security:** Gebo.ai reads what the Zammad account can see, internal notes and internal knowledge base answers included, and the chat's live search uses the same account. Never use an administrator account: create a dedicated agent that can read only the groups to share.

### Before you start

- A Zammad administrator (for A.3 and A.4) and the password of the account Gebo.ai will use (to create its token in A.5).
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).
- The Zammad address **as the Gebo.ai server reaches it** (for example `https://helpdesk.your-company.com`).
- Network access from the Gebo.ai server to Zammad (HTTPS port 443, or the port Zammad uses). If Zammad uses a certificate of an internal authority, see D.4.

## Part A. In Zammad: prepare the account and create the access token

### A.1 Who does what

| Step | Who | Why |
| --- | --- | --- |
| A.2 Find the address | anyone who signs in to Zammad |  |
| A.3 Check that token access is enabled | Zammad administrator | the page needs the **admin.api** permission |
| A.4 Create the dedicated agent | Zammad administrator | needs **admin.user** (and **admin.role** for a dedicated role) |
| A.5 Create the access token | **the account itself** | a personal access token belongs to the user who creates it |

### A.2 Find the Zammad address

- The address is the one you open Zammad with, on a Zammad hosted by Zammad as on your own servers: copy it from the browser address bar once signed in (for example `https://helpdesk.your-company.com`).
- In Gebo.ai you type it **without** `/api/v1` and without a final `/`: Gebo.ai adds `/api/v1` itself. If Zammad is published under a sub-path, include the sub-path.
- The REST API is always available; the settings of *System > API* only decide how clients sign in (Zammad API settings (https://admin-docs.zammad.org/en/latest/system/api.html)).
- Docker example: when Gebo.ai and Zammad share a Docker network, use the Zammad container name and its port, for example `http://zammad:3000` (the Zammad application port inside the container; the web server in front of it usually listens on 80 or 443).

### A.3 Check that token access is enabled

1. Sign in to Zammad as an administrator and open the admin settings (the gear icon in the left navigation bar).
2. Go to **System** > **API**. The first tab is **Token access**.
3. Make sure the **Token Access** toggle is on. Zammad: "The Token Access toggle enables personal access tokens (HTTP token authentication). It is active by default."
4. Leave the other toggles as they are: the **MCP server** toggle is not needed by Gebo.ai. **Password Access** (HTTP Basic authentication) matters only if you choose user name and password in Gebo.ai (B.4).

> **Warning:** If someone switches **Token Access** off, every personal access token stops working at once and the *Token Access* entry disappears from the user profiles, so nobody can create new tokens.
> Gebo.ai then reports only "The Zammad account cannot see this content (403)": the message does **not** name the real cause. When you see a 403 on the connection test, check this toggle first.

> **Note:** The Gebo.ai help texts call this page "Settings, System, API"; the current Zammad documentation calls it **System > API**. It is the same page.

### A.4 Create a dedicated agent for Gebo.ai

1. In the admin settings open **Manage** > **Users** and create a new user, for example "Gebo.ai reader" with the email `gebo-reader@your-company.com` and a strong password (used only to sign in once and create the token).
2. In the section **Roles** tick **Agent** only. Do **not** tick **Admin**: it is not needed, and an administrator sees everything.
3. The standard **Agent** role already grants **ticket.agent**, **knowledge_base.reader** and the user preferences, including **user_preferences.access_token**, needed to create a token. If your organization changed the Agent role, check these three permissions in **Manage** > **Roles** (permissions (https://admin-docs.zammad.org/en/latest/manage/roles/permissions.html)).
4. In the table **Group Permissions** choose, in the last row, each group whose tickets you want in Gebo.ai, tick **Read** ("Read: View, search for and find tickets.") and click **+ Add**. Click **+ Add** also after the last group, otherwise Zammad does not save it (group permissions (https://admin-docs.zammad.org/en/latest/manage/groups/group-permissions.html)).
5. Click **Submit**.
- Groups the account has no access to are invisible to it, so their tickets never reach Gebo.ai: this is the main way to limit what is shared.
- The table **Group Permissions** appears only if the selected role has **ticket.agent** and the system has more than one active group.
- Alternative: put the group permissions on a dedicated role (**Manage** > **Roles** > **New Role**) and give that role to the account. Zammad recommends using either user-based or role-based group permissions, not both.

#### Knowledge base access

- With **knowledge_base.reader** the account reads the published **and the internal** answers. Zammad warns: "Keep in mind that this may be dangerous, as reader permission provides access to internal answers!" Public answers are visible to everyone anyway.
- Reader access can be narrowed per category with role permissions (knowledge base permissions (https://admin-docs.zammad.org/en/latest/manage/knowledge-base.html)).
- **knowledge_base.editor** is not needed: Gebo.ai never reads drafts or archived answers.

> **Warning:** Without knowledge base access the knowledge bases are **silently left out**: no error, they simply do not appear in the Gebo.ai tree. If you expect them, check **knowledge_base.reader** on the account **and** on its token.

> **Important:** Zammad **older than 6.5** only: listing the groups needs **admin.group** on the account and on the token, otherwise the Gebo.ai tree fails with a 403 as soon as it opens. **admin.group** also opens the group administration screen to the account: prefer upgrading Zammad.

### A.5 Create the personal access token

1. Sign in to Zammad **as the Gebo.ai account** (A.4). An administrator can create a token for their own account too, but then Gebo.ai sees what the administrator sees.
2. Click your **avatar** at the bottom of the left navigation bar and choose **Profile**.
3. Open **Token Access**. If the entry is missing, token access is disabled (A.3) or the account lacks **user_preferences.access_token** (A.4).
4. Create the token. The labels depend on the Zammad interface:
  5. Classic interface: in the section **Add a Personal Access Token** click **Create**; the dialog **Add a Personal Access Token** asks for **Name**, **Expires** and the permissions.
  6. New desktop interface: the panel **New personal access token** asks for **Name**, **Expiration date** and **Permissions**.
7. Fill in:
  8. **Name**: for example `gebo-ai`. Zammad: "Always generate a new token for each application you connect to Zammad!"
  9. **Expires** / **Expiration date**: optional. With a date the token stops working that day: put a reminder in your calendar to rotate it (B.5). Without a date it does not expire.
  10. Permissions: tick **ticket.agent** and **knowledge_base.reader** (and **admin.group** only on Zammad older than 6.5). Do not tick other permissions.
11. Click **Create**. Zammad shows the token **once**: classic interface **Your New Personal Access Token** ("For security reasons, the API token is shown only once."), button **OK, I've copied my token**; new interface **Your personal access token** with **Copy token**. Copy it now and keep it for Part B: it cannot be shown again.
12. The token is now in the list **Personal Access Tokens** (columns Name, Permissions, Created, Expires, Last used). After the first Gebo.ai test the *Last used* value changes, a handy check.

> **Important:** A token never has more permissions than the user who created it, and a token does not gain permissions later: if you add a permission to the account afterwards, create a new token.

### A.6 Expiry, rotation, revocation

| Topic | Behaviour |
| --- | --- |
| Expiry | A token with an expiration date is refused from that day with 401 "Not authorized (token expired)!". Rotate it before the date (B.5). |
| Rotation | Create a new token (A.5), put it in Gebo.ai (B.5), then delete the old one. Both work in between, so there is no interruption. |
| Revocation | Deleting the token (*Profile > Token Access > Delete*), deactivating the user or switching **Token Access** off stops Gebo.ai at once. |
| Permission change | Changing the account's roles does not change an existing token: create a new token after adding permissions. |
| Security | Zammad: "The token works like your password". In Gebo.ai it is stored only as an encrypted secret. |

### A.7 Test the token before using it

Run these commands from the Gebo.ai server (see D.3), replacing the address and `<TOKEN>`:

```
# 1. who am I: the same call as the Gebo.ai connection test
curl -sS -i -H "Authorization: Token token=<TOKEN>" \
  https://helpdesk.your-company.com/api/v1/users/me
#    expected: 200 and the agent's JSON
 
# 2. groups (the roots of the Gebo.ai tree); 403 on Zammad < 6.5 without admin.group
curl -sS -i -H "Authorization: Token token=<TOKEN>" \
  "https://helpdesk.your-company.com/api/v1/groups?page=1&per_page=100"
 
# 3. tickets of group 1, the same search Gebo.ai runs
curl -sS -i -X POST -H "Authorization: Token token=<TOKEN>" \
  -H "Content-Type: application/json" \
  "https://helpdesk.your-company.com/api/v1/tickets/search?expand=true&page=1&per_page=5" \
  -d '{"condition":{"ticket.group_id":{"operator":"is","value":["1"]}},
       "sort_by":"id","order_by":"asc"}'
 
# 4. knowledge bases: 200 with the knowledge base data (empty without a KB or without access)
curl -sS -i -X POST -H "Authorization: Token token=<TOKEN>" \
  -H "Content-Type: application/json" \
  https://helpdesk.your-company.com/api/v1/knowledge_bases/init -d '{}'
```

- **401**: the JSON body names the reason: "Can't find User for Token" (unknown or deleted token), "Not authorized (token expired)!", inactive user.
- **403** on `/users/me`: "API token access disabled!" (A.3) or "Maintenance mode enabled!".
- **404**: wrong address (`/api/v1` typed twice, wrong sub-path).
- An HTML answer, or a `302` to a login page, comes from a gateway in front of Zammad, not from Zammad (D.1).

## Part B. In Gebo.ai: add the Zammad system

### B.1 Open Gebo.ai and the Setup area

Every step of this part is done in the Gebo.ai web interface with a Gebo.ai **administrator** account (a user with the ADMIN role). A normal user does not see the Setup and Admin entries of the side menu.

1. Open a browser on a computer that can reach the Gebo.ai server and go to `http://localhost:12999` (the local installation; on a server use its address, for example `https://gebo.your-company.com`).
2. Sign in with the administrator account. The home page is the chat; the side menu on the left lists **Chat**, **Human in the loop**, **Notifications**, **Setup**, **Admin** and **Api Keys/MCP**. If the side menu is collapsed, open it with the menu button (three lines) at the top left.
3. Click **Setup** (address `http://localhost:12999/ui/admin-setup`). The page **Choose a setup section** shows the setup groups as tabs: *Platform*, *AI Models, agents & interoperability*, *Security*, *Enterprise integrations*, *Knowledge & chat*, *External search*. Each tab shows how many of its sections are already completed (for example *5/11*).
4. Open the tab **Enterprise integrations** ("Filesystems and enterprise systems whose contents can be indexed"). A green tick marks the sections that already have at least one system configured; the pencil icon marks those still to do.
5. Click the section **Zammad integration** ("Zammad helpdesk: the tickets of the chosen groups with their conversations and attachments, and the knowledge base answers"). The page shows the breadcrumb *Setup home > Zammad integration*, the link **Back to setup home page** and the panel **Setup company Zammad systems** with the button **+ Zammad system** and the table of the systems already configured.

> **Note:** If the section **Zammad integration** is missing from the tab, the module of this integration is not installed in your Gebo.ai edition or deployment: ask whoever installed Gebo.ai.

### B.2 Create the Zammad system

Click **+ Zammad system**. The dialog **Create Zammad system configuration** opens, with the buttons **Create** (enabled when the form is valid) and **Cancel**.

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for this Zammad, for example `Company Zammad helpdesk` (prefilled "Zammad system", max 120 characters). The system code is generated from it. |
| **Base internet address** | yes | The Zammad address as the Gebo.ai server reaches it (A.2): `https://helpdesk.your-company.com`. No `/api/v1`. A final `/` is removed. Help: "Address of the Zammad server, without /api/v1 (e.g. https://helpdesk.example.com)". |
| **Access token** | yes | The token copied in A.5 (the field is masked). Help: "Access token of the Zammad account Gebo.ai reads with (Profile, Token Access), with the ticket.agent and knowledge_base.reader permissions. Token access must be enabled in Settings, System, API." |

Under the fields the dialog reminds: "Gebo.ai reads what this account can see in Zammad, internal notes and internal answers included: use an agent limited to the groups you want to share." This dialog accepts the access token only; user name and password can be set in the system editor (B.4).

> **Important:** The address you type is used **by the Gebo.ai server**, not by your browser. When Gebo.ai runs in Docker, `localhost` means the Gebo.ai container itself: to reach a Zammad on your own computer use `host.docker.internal` (Docker Desktop), and on the same Docker network use the container name.
> Names that exist only in your PC's hosts file, or that resolve only through a VPN running on your PC, are not known to the Gebo.ai server.

### B.3 Click Create: the connection test

When you click **Create**, Gebo.ai stores the credential as an encrypted **identity** (a secret: only its code is written on the system record), then **tests the connection** to Zammad with `GET <address>/api/v1/users/me`. If the test fails the dialog stays open, shows the error and nothing is saved; fix the values and click **Create** again. If the test passes the dialog closes and the system appears in the table with its generated **Config code**.

> **Tip:** Every later **Save** of the system re-runs the same connectivity test. When a save is refused, read the message: the system is not saved precisely because the credential or the address does not work any more.

The identity is stored with the description *Zammad system <Description> account*. On success Gebo.ai reports **Zammad connected** — "Connected to <address> as <login>". The errors the test can show:

| Title | Detail | Usual cause |
| --- | --- | --- |
| Cannot connect to Zammad | Zammad refused the credentials (401): check the access token or the password of the Zammad system, the token may have been revoked or expired, or its user deactivated | unknown, deleted or expired token, inactive user, wrong password, password with two-factor authentication |
| Cannot connect to Zammad | The Zammad account cannot see this content (403) | on this test almost never a permission: **Token Access** switched off (A.3), **Password Access** off with user name and password, or Zammad in maintenance mode. The message does not name the cause: run A.7, the JSON body does |
| Cannot connect to Zammad | No Zammad REST API at this address (404): check the base URI, without /api/v1 | `/api/v1` typed in the address, wrong sub-path, another web application answers |
| Cannot connect to Zammad | Zammad answered <code> <status> | any other HTTP status, for example 502/503 from a proxy |
| Cannot reach Zammad | Unknown host <host>: check the base URI of the Zammad system | DNS: see the note on addresses above |
| Cannot reach Zammad | Cannot connect to <address>: check the base URI and that Zammad is running | `localhost` inside the Gebo.ai container, wrong port, firewall, Zammad down |
| Cannot reach Zammad | No answer from <address> in time: check the base URI and the network | network or proxy timeout |
| Cannot reach Zammad | TLS error talking to <address>: <message> | certificate not trusted or host name mismatch (D.4) |
| No base URI / No credentials | The Zammad server address / credentials are missing | empty field, or no identity chosen in the system editor |
| Wrong credentials type | - | an identity of another type chosen in the system editor (B.4) |
| Credentials access error | Something went wrong reading the stored credentials | the stored identity cannot be read: enter the token again (B.5) |

### B.4 Edit the system later

In the systems table **Edit system** opens **Editing Zammad system** with the buttons **Save**, **Test connection**, **Cancel** and **Delete**, and the fields **Description**, **Unique Code** (read-only), **Base internet address** and **Identity used** ("The access token (or the username and password) of the Zammad account Gebo.ai reads with. Gebo.ai sees what this account sees, internal notes and internal answers included."). The list of **Identity used** has an action to create a new identity of type *Token* or *Username/password*. **Test connection** runs the test without saving; **Save** runs it before saving.

- User name and password are sent with HTTP Basic authentication. They fail when **Password Access** is off in *System > API*, or when the account uses two-factor authentication ("Two-factor authentication is not supported with HTTP BasicAuth."). Prefer the token.
- A Zammad system declared in the Gebo.ai configuration files by whoever installed Gebo.ai cannot be changed from this editor.
- Before you **Delete** a system, delete the data sources that use it (Part C).

### B.5 Rotate the token

1. In Zammad create a new token for the same account (A.5) and copy it.
2. In Gebo.ai, Setup > Zammad integration > **Edit system** > *Identity used*: create a new identity (dialog **Creating identity**) of type *Token*: a **Description** such as `Zammad token 2027-01` and the new value in **Token**, then **Insert**. Select it in **Identity used**.
3. Click **Test connection** ("Zammad connected"), then **Save**. The data sources keep working: they refer to the system, not to the token.
4. In Zammad delete the old token (*Profile > Token Access*).

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* contents of a configured system are read, *how often* they are re-checked and *who* can read them in Gebo.ai. This part creates a Zammad data source and publishes it, so that its contents are converted, indexed and available to the chat.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the dialog **Editing a Knowledge base**, tab **General infos**, type the **Description** (for example "Company knowledge base"). Leave **Used embedding models** empty to use the system default embedding model. The tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**. In **Editing a project or item** type the **Description** (for example "Support and service desk") and click **Save**. The project appears under the knowledge base.

### C.2 Add the Zammad data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+zammad**. The menu lists one entry per kind of source installed (upload files, file systems, the enterprise systems, MCP servers...).
3. The editor **Sharing Zammad contents** opens with the project already filled in.

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete**, and the tabs **Settings**, **Security access settings** and **Logs** (enabled after the first save). Tab **Settings**:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **Zammad system** | yes | The system created in Part B ("Select a Zammad server"). It cannot be changed after the first save. |
| **Selected Zammad contents** | yes | What to share, chosen in the tree selector below: "Groups (all their tickets, each with its conversation and attachments) or single tickets; knowledge bases, their categories or single answers (published and internal ones, with their attachments)". It cannot be changed after the first save. |
| **Contents organization criteria** | no | A few sentences telling the AI how these contents are organized (what a folder, project or space means, naming conventions). The model reads it when it searches: good criteria give better answers. |
| **Contents updates checks schedule** | no | When Gebo.ai re-reads the source to pick up new, changed and deleted contents. Default: "Not scheduled: this source is re-read only when it is published by hand". See C.4. |
| **Open zip attachments** | no | Tick it to read the documents inside zip archives: each file of the archive becomes a document under the archive. Damaged archives, or archives over 4 GB, stay one document. |
| **Contains personal data** | no | Tick it when the contents hold personal data (GDPR/NIS2). Data flows starting from this source are then marked as carrying personal data in the compliance register (Admin > Compliance). |

Example of organization criteria: "Tickets of the Support group with their conversations and attachments; the Help center knowledge base holds the official how-to answers." Tickets usually hold personal data (customer names, email addresses): consider ticking **Contains personal data**.

#### Choose the contents in the tree

Click the edit icon (pencil) of **Selected Zammad contents**. The dialog **Choose elements** opens and browses Zammad **live**, with the credential of the system you chose: you see exactly what that account can see.

- **Refresh** reloads the tree from the remote system.
- **Selected elements** lists what you ticked so far; the x on an element removes it.
- **Filter the loaded elements** filters the nodes already loaded (it does not search the remote system: expand the branches first).
- Expand a node with its arrow and tick the elements to share. Ticking a container (a folder, a space, a project) shares everything inside it, including what will be added later.
- Click **OK** to copy the selection into the form, **Cancel** to discard it.

```
Tickets of <group name>          one root per active group the account can list
 +-- #<number> <title>           the ticket + the conversation of its public articles
      +-- <internal note>        one document each
      +-- <attachment>
<Knowledge base title>           one root per knowledge base the account can read
 +-- <Category>
      +-- <Sub-category>
      +-- <Answer>               published and internal answers
           +-- <attachment>
```

- You can tick a whole group (all its tickets, including the tickets added later, at each re-read), a single ticket, an internal note or an attachment, a whole knowledge base, a category or a single answer.
- Inactive groups are not listed.
- If no knowledge base root appears, the account has no knowledge base access or Zammad has no knowledge base: no error is shown (A.4).

#### What becomes a document

- One document per ticket with its title, the fields Ticket (number), Group, State, Priority, Owner, Customer, Organization, Created, Updated, Closed, then the conversation of its **public** articles. The HTML of emails is cleaned (no scripts).
- One document per **internal note**, with Ticket, Ticket title, Group, Visibility "internal", Author, Created and Updated, flagged internal.
- One document per article attachment (PDF, Office files, images... read by the document readers); the attachments of internal articles are flagged internal too.
- One document per knowledge base answer (published or internal) with Knowledge base, Category, Visibility and Updated, and its attachments as documents of their own. Drafts and archived answers are never indexed.
- At each new publication only the changed items are read again; an item is removed when Zammad reports it gone (ticket moved to another group, attachment removed, note no longer internal, answer deleted, archived or back to draft); a read failure never deletes documents already indexed.

### C.4 Keep the contents up to date (schedule)

By default a data source is read only when you publish it by hand. To re-check it automatically click **Edit schedule** next to *Contents updates checks schedule*. The dialog **When should this source be re-checked?** offers the presets **Never**, **Every hour**, **Nightly**, **Twice a day**, **Working days** and **Once a week**; **Add a rule** combines several rules, and *The week at a glance* shows when the checks will run. Click **Confirm**.

- Hourly, daily and weekly times are resolved in the **time zone of the Gebo.ai server**, shown under the week view (for example *Europe/Rome*).
- A scheduled check reads only what changed: unchanged contents are skipped, changed ones are re-indexed, contents deleted at the source are removed from the knowledge base.
- Choose the frequency with the load on Zammad in mind: big sources are better checked at night.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source. The fieldset **Who can read its contents** decides which Gebo.ai users and groups see the documents of this source in their chats.

- **As the parent**: the data source follows the list of its project and changes when the project list changes. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name* and click **Add to the list**; tick **Read** for each entry. With an empty list only the administrators reach the data source.
- The list is applied to the folders and documents **when the source is published**; a later change reaches the documents already indexed at the next publication.

> **Security:** Zammad permissions are **not** copied into Gebo.ai: Gebo.ai reads everything the Zammad account sees (internal notes and internal answers included, according to A.4), and this list is the only thing that decides who reads those documents in Gebo.ai. Restrict it, for example to the support team.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears at once under the project in the knowledge base tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!** ("Saves and let these contents be available in knowledge base for LLMs"). A publication job starts: Gebo.ai reads the selected contents, converts them to text, splits them into chunks and indexes them for semantic and full-text search.
3. The **Publishing log** window follows the job: *Published content configuration*, *Start date/time*, *End date/time* and *Status*. The tab **Processes stats** shows, for each phase (Analyzing documents list, Documents tokenization, Semantic indexing...), the received, processed, error, discarded and deleted documents; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. A status *Not processed completely* or error counts above zero mean that some contents could not be read: open **Publication log** and see Part D.
5. Close the log and expand the data source in the tree: the indexed contents are listed under it.

> **Note:** The screenshots of this section come from an earlier release with a horizontal top menu instead of the side menu; the windows and their contents are unchanged. The tab **Logs** of the data source keeps the history of its ingestion jobs.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**. The default chat profile searches every knowledge base you can access; a chat profile limited to some knowledge bases is configured in *Admin > Rag chat profiles*.
2. Ask a question whose answer is only in the Zammad contents you published, for example: "Which open tickets of the Support group mention the SMTP relay?" or "What does the help center say about the mail limits?".
3. The answer quotes the contents and cites them. Under the answer, **Found docs** lists the documents used (open them with their link) and **AI Called functions** lists the search tools the AI used.

> **Note:** Live search: as soon as one Zammad system exists, the AI can also query Zammad directly (tool *Zammad Search*): tickets by group, ticket number, words, state, open or closed, priority, creation and update dates, and the knowledge base answers. It runs with the Zammad account of the system, over every configured Zammad system, independently of the knowledge bases and of their access lists: it can find tickets of groups that no data source shares. Who may use external search sources is set in *Setup > External search* (**External sources searchable by everyone by default**, **Per data source user/groups access**). "Owned by me" means owned by the Gebo.ai Zammad account, not by the person chatting.

### C.8 Change or remove the data source

- Open the data source from the tree to change its description, criteria, schedule or access list, then **Save** (and **Publish!** to apply an access-list change to the documents already indexed).
- The system and the selected contents cannot be changed after the first save: to share different contents create another data source.
- **Delete** removes the data source together with its documents, their vectors and its ingestion records. The contents in the remote system are never touched: Gebo.ai only reads.

## Part D. Troubleshooting

### D.1 Zammad-specific problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Zammad refused the credentials (401) ..." on Create or Test connection | Unknown or deleted token, expired token, inactive user; with user and password: wrong password or two-factor authentication. | Run A.7: the JSON body names the reason. Create a new token (A.5), reactivate the user, or use a token instead of the password. |
| "The Zammad account cannot see this content (403)" on Create or Test connection | Not a permission problem: **Token Access** is switched off, **Password Access** is off (user and password), or Zammad is in maintenance mode. The Gebo.ai message does not say which. | Switch **Token Access** on (A.3); end the maintenance mode. `curl -i` (A.7) shows the real reason, for example "API token access disabled!". |
| "No Zammad REST API at this address (404) ..." | The address ends with `/api/v1`, a wrong sub-path, or another web application answers. | Type only the root address; include the sub-path if Zammad is published under one. |
| "Cannot connect to <address> ..." with a Docker installation | `localhost` inside the Gebo.ai container, or the wrong port. | Use the address the Gebo.ai server reaches, for example the Zammad container name and port (A.2). |
| Choose elements shows an error ending with (403) as soon as it opens | Zammad older than 6.5: listing the groups needs **admin.group**. | Upgrade Zammad, or give **admin.group** to the account and create a new token with it. |
| A group is listed but shows no tickets, or a known ticket is missing | The account has no **Read** group permission on that group. | Add the group with **Read** (A.4) and publish again. |
| A group is missing from the tree | The group is inactive. | Reactivate it in Zammad. |
| No knowledge base root in the tree | The account or the token lacks **knowledge_base.reader**, category permissions hide it, or Zammad has no knowledge base. Gebo.ai leaves the knowledge bases out without an error. | Grant **knowledge_base.reader** to the account **and** create a new token with it (tokens never gain permissions later). |
| Internal answers missing | No **knowledge_base.reader** (public answers are always visible). | As above. |
| Drafts or archived answers are not indexed | By design. | Publish the answer in Zammad. |
| Publication log: "Zammad refused the credentials (401) ..." for every selected item | Token revoked or expired after the setup. Documents already indexed are kept. | Rotate the token (B.5) and publish again. |
| Publication log: "Zammad answered <status> downloading the attachment ..." | Attachment download refused or attachment removed. | Check the account's access to the ticket; publish again. |
| Publication log: "Not found on Zammad (404): it may have been deleted, or the account may not see it" | Item deleted or access removed. | Expected for deleted items: they are removed from the knowledge base. |
| 401 or an HTML login page only through a gateway in front of Zammad | A Basic authentication, single sign-on or forward-authentication gate consumes or replaces the `Authorization` header. | Exempt `/api/` from the gate for the Gebo.ai server, or let Gebo.ai call Zammad on an internal address that bypasses it. A `Content-Type: text/html` answer or a `302` to a login page in `curl -i` means the gate answered, not Zammad. |
| "Zammad answered 429 ..." or 502/503 | Not Zammad itself (it does not throttle the authenticated REST calls Gebo.ai makes): a reverse proxy or web application firewall in front of it does. | Allow the Gebo.ai server in the proxy or firewall, or schedule the re-reads off-peak. |
| Big groups take long to publish | Gebo.ai reads 100 tickets per call and then every article of every ticket. | Expected. Split big groups across data sources, or select single tickets; schedule the checks at night. |
| Elasticsearch is down in Zammad | The reading of the groups uses a database search and works without Elasticsearch; only the free-text words of the chat's live search use full-text search, and Zammad falls back to a simpler database search. | Nothing to do for the publications. |

### D.2 Network, certificates and general problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Unknown host" / the host cannot be resolved | The Gebo.ai server cannot resolve the name (`localhost` from inside Docker, a name only in your PC's hosts file or VPN). | Use a DNS name the server resolves, the container name on a shared Docker network, or `host.docker.internal` for a service on the Docker host. Test from the server (D.3). |
| "Cannot connect" / connection refused / timeout | Wrong port, firewall, Zammad down, an outbound proxy is required. | Test the address with curl from the Gebo.ai server or container (D.3). For a corporate proxy start Gebo.ai with `-Dhttps.proxyHost=proxy.your-company.com -Dhttps.proxyPort=3128 -Dhttp.nonProxyHosts="localhost\|*.internal"` in `JAVA_TOOL_OPTIONS`. |
| TLS error: "PKIX path building failed" / "unable to find valid certification path" | Zammad uses a self-signed certificate or one signed by an internal certificate authority that the Java runtime of Gebo.ai does not trust. | Import the CA certificate into a truststore and start Gebo.ai with `-Djavax.net.ssl.trustStore=/certs/truststore.p12 -Djavax.net.ssl.trustStorePassword=...` (see D.4). Never disable certificate checks. |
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
curl -sv -H "Authorization: Token token=<TOKEN>" \
  https://helpdesk.your-company.com/api/v1/users/me
# if curl is missing in the image, use a curl container on the same Docker network:
docker run --rm --network <gebo-network> curlimages/curl:latest \
  -sv -H "Authorization: Token token=<TOKEN>" \
  https://helpdesk.your-company.com/api/v1/users/me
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
- More detail: raise the log level of the `ai.gebo.zammad` package to DEBUG (Spring Boot property `logging.level.ai.gebo.zammad=DEBUG`, for example as the environment variable `LOGGING_LEVEL_AI_GEBO_ZAMMAD=DEBUG`). Credentials are never written to the logs.
- The tab **Logs** of the data source and the **Publication log** of each publication keep the per-content messages.

Reading the result: **200** means credentials and network are fine, look at the group permissions and the knowledge base access (A.4); **401** the token or the user (the body says which); **403** token access off or maintenance mode; **404** the address; no HTTP answer means DNS, port or certificate. If the Gebo.ai container has no shell for `docker exec`, use the `docker run` command of D.3.

## URL references

Every address of Zammad used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of Zammad

| Page | Address | How to get there |
| --- | --- | --- |
| Sign in | `https://<your-zammad>/#login`<br>path not given in the Zammad documentation | the Zammad address in a browser |
| System > API (Token Access, Password Access) | `https://<your-zammad>/#system/api`<br>path from the Zammad source, not given in the documentation | gear icon (admin settings) > **System** > **API**, tab **Token access** |
| Manage > Users (create the agent, group permissions) | `https://<your-zammad>/#manage/users`<br>path not given in the Zammad documentation | gear icon > **Manage** > **Users** |
| Manage > Roles (Agent role, dedicated role) | `https://<your-zammad>/#manage/roles`<br>path not given in the Zammad documentation | gear icon > **Manage** > **Roles** |
| Manage > Groups (activate a group) | `https://<your-zammad>/#manage/groups`<br>path not given in the Zammad documentation | gear icon > **Manage** > **Groups** |
| Manage > Knowledge Base (category permissions) | `https://<your-zammad>/#manage/knowledge_base`<br>path not given in the Zammad documentation | gear icon > **Manage** > **Knowledge Base** |
| Profile > Token Access (personal access tokens) | `https://<your-zammad>/#profile/token_access`<br>path from the Zammad source, not given in the documentation; the new desktop interface has its own address | avatar (bottom left) > **Profile** > **Token Access** |
| A group (link kept by Gebo.ai) | `https://<your-zammad>/#manage/groups/<group-id>`<br>address built by Gebo.ai | gear icon > **Manage** > **Groups** > the group |
| A ticket (link kept by Gebo.ai) | `https://<your-zammad>/#ticket/zoom/<ticket-id>`<br>address built by Gebo.ai | the ticket in the overviews or the search |
| A knowledge base, category or answer (link kept by Gebo.ai) | `https://<your-zammad>/#knowledge_base/<kb-id>/locale/<locale>/answer/<answer-id>`<br>address built by Gebo.ai | the knowledge base icon in the left navigation bar > the answer; categories use `/category/<id>` |
| API: who am I | `https://<your-zammad>/api/v1/users/me`<br>header `Authorization: Token token=<TOKEN>` | Gebo.ai connection test (B.3); curl step 1 of A.7 |
| API: groups | `https://<your-zammad>/api/v1/groups?page=1&per_page=100` | roots of the Gebo.ai tree; curl step 2 of A.7 |
| API: ticket search (POST) | `https://<your-zammad>/api/v1/tickets/search?expand=true&page=1&per_page=100` | tickets of a group, live search; curl step 3 of A.7 (with `per_page=5`) |
| API: one ticket, ticket states | `https://<your-zammad>/api/v1/tickets/<ticket-id>`<br>also `/api/v1/ticket_states` | Gebo.ai publication and live search |
| API: download of a ticket attachment | `https://<your-zammad>/api/v1/ticket_attachment/<ticket-id>/<article-id>/<attachment-id>` | Gebo.ai reads the attached files |
| API: knowledge bases (POST) | `https://<your-zammad>/api/v1/knowledge_bases/init` | knowledge base roots of the Gebo.ai tree; curl step 4 of A.7 |
| API: a knowledge base answer | `https://<your-zammad>/api/v1/knowledge_bases/<kb-id>/answers/<answer-id>` | Gebo.ai publication |
| API: download of a knowledge base attachment | `https://<your-zammad>/api/v1/attachments/<attachment-id>` | Gebo.ai reads the attached files |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Zammad API settings | https://admin-docs.zammad.org/en/latest/system/api.html | Token Access, Password Access, the MCP server toggle |
| Zammad API introduction | https://docs.zammad.org/en/latest/api/intro.html | authentication headers, pagination |
| User menu and profile settings | https://user-docs.zammad.org/en/latest/extras/user-menu-profile-settings.html | Profile, Token Access; picture of the user menu |
| Zammad MCP server | https://user-docs.zammad.org/en/latest/extras/mcp-server.html | the base address of a Zammad (A.2) |
| Users | https://admin-docs.zammad.org/en/latest/manage/users/index.html | creating users, roles, group permissions; picture of the user dialog |
| Group permissions | https://admin-docs.zammad.org/en/latest/manage/groups/group-permissions.html | Read, Change, Overview, Full; pictures of a group permission row and of a role with its group permissions |
| Roles | https://admin-docs.zammad.org/en/latest/manage/roles/index.html | the Agent role, dedicated roles |
| Permissions | https://admin-docs.zammad.org/en/latest/manage/roles/permissions.html | ticket.agent, knowledge_base.reader, user_preferences.access_token |
| Knowledge base | https://admin-docs.zammad.org/en/latest/manage/knowledge-base.html | knowledge base access |
| Knowledge base, permissions | https://admin-docs.zammad.org/en/latest/manage/knowledge-base.html#permissions (https://admin-docs.zammad.org/en/latest/manage/knowledge-base.html) | reader access per category |
| Zammad groups policy before 6.5 | https://github.com/zammad/zammad/blob/6.4.1/app/policies/controllers/groups_controller_policy.rb | listing the groups needs admin.group |
| Zammad groups policy, current | https://github.com/zammad/zammad/blob/stable/app/policies/controllers/groups_controller_policy.rb | who may list groups |
| Zammad community, groups via the REST API | https://community.zammad.org/t/not-authorized-token-when-get-groups-via-rest-api/14443 | admin.group before 6.5; new token after a role change |
| Zammad community, tickets by group | https://community.zammad.org/t/powershell-filter-tickets-by-group-id/16811 | group permissions and missing tickets |
| Zammad community, Basic authentication through a reverse proxy | https://community.zammad.org/t/basic-authentication-process-through-reverse-proxy/2975 | gateways in front of Zammad (D.1) |
| nginx proxy module | https://nginx.org/en/docs/http/ngx_http_proxy_module.html#proxy_pass_request_headers (https://nginx.org/en/docs/http/ngx_http_proxy_module.html) | request headers passed to Zammad (D.1) |
| Java Secure Socket Extension (JSSE) reference | https://docs.oracle.com/en/java/javase/21/security/java-secure-socket-extension-jsse-reference-guide.html | truststore properties (D.4) |
| Java keytool | https://docs.oracle.com/en/java/javase/21/docs/specs/man/keytool.html | importing an internal certificate authority (D.4) |
| Java networking properties | https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/doc-files/net-properties.html | outbound proxy settings |
