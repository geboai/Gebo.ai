# Gebo.ai: GLPI connection guide

Index GLPI helpdesk tickets, follow-ups, tasks, solutions, documents and knowledge base articles in Gebo.ai knowledge bases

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

The GLPI integration reads a GLPI service management installation through the GLPI **High-Level REST API (API v2)** and turns its helpdesk tickets and knowledge base articles into documents of a Gebo.ai knowledge base. Once published, the chat answers questions with the tickets and articles, citing them with a link back to GLPI.

| Item | Details |
| --- | --- |
| What Gebo.ai reads | Entities: tickets (body, follow-ups, tasks, solutions, attached documents) and knowledge base articles. |
| GLPI version | **GLPI 11 or later**, with the High-Level API v2 (`<GLPI address>/api.php`). **11.0.7 or later is recommended**: the knowledge base is reachable through the API only from 11.0.6, and 11.0.7 is the first release with API version 2.3.0, the one Gebo.ai uses. Tested with GLPI 11.0.13 and 12.0. |
| Not supported | **GLPI 10.x and earlier**, and the **legacy REST API** (`apirest.php` with *App-Token*, *user_token* or *Session-Token*) of any version. |
| Credential | Four values: the **Client ID** and **Client Secret** of an OAuth client registered in GLPI (*Setup > OAuth clients*) that allows the **Password** grant and the **api** scope, plus the **user name** and **password** of the GLPI account Gebo.ai reads as. |
| GLPI prerequisite | A GLPI administrator must turn on the API (A.2) and register the OAuth client (A.3). The web server in front of GLPI must pass the `Authorization` header to PHP (A.5). |
| What Gebo.ai sees | Exactly what the GLPI account sees with its **default profile** in its **default entity and the sub-entities**: private follow-ups and tasks included if the profile may see them. Use a dedicated account with a read-only profile. |
| Read only | Gebo.ai only reads: it never creates or changes anything in GLPI. |
| Live search in the chat | Besides the indexed contents, the AI can query GLPI live (tickets and articles by entity, number, words, status, type, priority, category, dates) with the same account. |

> **Important:** Only **GLPI 11 or later with the High-Level API v2** can be connected. Gebo.ai signs in with OAuth 2.0 (password grant, scope `api`) on `<GLPI address>/api.php/token`.
> **GLPI 10.x cannot be connected**: it has no High-Level API, and Gebo.ai does not use the legacy `apirest.php` API with *App-Token* and *user_token*. Upgrade GLPI to 11.0.7 or later first. Guides or forum posts that tell you to create an "API client" and copy an App-Token refer to the legacy API and do not apply here.

> **Security:** Gebo.ai reads what the GLPI account can see, private follow-ups and tasks included when its profile allows them, and the chat's live search uses the same account. Never use a Super-Admin or a personal account: create a dedicated, non-administrator account with a read-only profile on the entities to share.

### Before you start

- A GLPI account with the **Super-Admin** profile, or rights on *OAuth clients* and on *Setup > General* (for A.2 and A.3), and a GLPI administrator who can create users and profiles (A.4).
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).
- The GLPI address **as the Gebo.ai server reaches it** (for example `https://glpi.your-company.com`, or with a sub-folder `https://www.your-company.com/glpi`).
- Network access from the Gebo.ai server to GLPI (HTTPS port 443, or the port GLPI uses). If GLPI uses a certificate of an internal authority, see D.4.

In this guide `https://<your-glpi>` stands for your GLPI address. The English GLPI interface calls the configuration menu **Setup**; some translated pages of the GLPI documentation call it *Configuration*: it is the same menu.

## Part A. In GLPI: enable the API, register the OAuth client, prepare the account

### A.1 Who does what

| Step | Who | Why |
| --- | --- | --- |
| A.2 Enable the API | GLPI Super-Admin | only *Setup > General* can turn it on |
| A.3 Register the OAuth client | GLPI Super-Admin, or a profile with the *OAuth clients* right | gives the **Client ID** and **Client Secret** |
| A.4 Prepare the account and its profile | GLPI administrator | decides what Gebo.ai can see |
| A.5 Check the web server | whoever manages the GLPI server | only if the API answers 401 (see D.1) |
| A.6 Test the credential | anyone with the four values | optional but recommended |

### A.2 Enable the API (High-Level API v2)

1. Sign in to GLPI with a Super-Admin account (`https://<your-glpi>/`).
2. Left menu **Setup** > **General** (`https://<your-glpi>/front/config.form.php`).
3. Open the tab **API**.
4. In the block **API**, switch **Enable API** on.
5. Click **Save**.
6. Check: after saving, the same block shows the links **API Getting Started** and **API Endpoints** and a read-only field **URL of the API** (your address followed by `/api.php`). These appear only when the API is on.
7. Leave **Legacy API** > **Enable Legacy REST API** off: Gebo.ai does not use it, and GLPI itself warns "It is recommended to only use the new API when possible." The switches *Enable login with credentials* and *Enable login with external token* belong to the legacy API and are not needed.

Administrators with shell access to the GLPI server can do the same from the GLPI folder with `php bin/console config:set enable_hlapi 1`.

> **Warning:** If you forget this step, GLPI still hands out tokens (the token address works even with the API off), so the problem shows only at the next call: Gebo.ai reports **403** with *"The High-Level API is disabled"* (D.1).

### A.3 Register the OAuth client for Gebo.ai

1. Left menu **Setup** > **OAuth clients** (`https://<your-glpi>/front/oauthclient.php`), then click **+ Add** (the yellow button next to the breadcrumb).
2. Fill in the form *New item - OAuth client*:

| GLPI field | What to enter for Gebo.ai |
| --- | --- |
| **Name** | A name for you, for example `Gebo.ai`. |
| **Grants** | Select **Password**. A new client has *Authorization code* pre-selected: remove it unless you need it for other uses. Gebo.ai uses only the password grant; without **Password** GLPI refuses the token with `unauthorized_client`. |
| **Scopes** | Select **api** (access "to every endpoint not handled by its own scope"). The other scopes (email, user, inventory, status, graphql...) are not needed. Without **api** GLPI issues a token that every call refuses (D.1). |
| **Comments** | Optional, for example "Read-only access for the Gebo.ai knowledge bases". |
| **Authorized redirect URIs** | Leave as it is: it "Only applies to Authorization Code grants". |
| **IP Restrictions** | Optional: the IP address (or a CIDR range) **from which the Gebo.ai server reaches GLPI**. An empty list means no restriction. Behind a reverse proxy or Docker NAT, GLPI sees the address of the proxy or of the NAT, not the one of the Gebo.ai server. |

3. Click **+ Add** at the bottom right. GLPI creates the client with a **Client ID** and a **Client Secret** and opens it (*OAuth client - <name> - ID n*).
4. Copy the **Client ID** (read-only field with a copy button) and the **Client Secret** (masked field: the eye icon shows it, the copy button copies it). Keep them safe: you paste them in Gebo.ai in B.2.

> **Tip:** The GLPI documentation warns that "the Client Secret is displayed only once". GLPI 11 normally shows it again when you reopen the client, but copy it at once anyway and keep it in your password manager.

### A.4 Prepare the GLPI account Gebo.ai reads as

Gebo.ai reads **what this account can see**. It never chooses an entity or a profile: GLPI uses the account's **default profile** and **default entity**, including the child entities. Prepare a dedicated, non-personal account (for example `gebo-reader`).

1. **Administration** > **Users** > **+ Add** (or open an existing service account). Set **Login** (for example `gebo-reader`), **Password** and **Active** = *Yes*. The account must be able to sign in with a password checked by GLPI: a local or LDAP account works; an account that can sign in only through an external single sign-on cannot be used.
2. Do not enable **two-factor authentication** on this account: when GLPI refuses password logins for users with 2FA, the token request fails with `invalid_grant`.
3. Prepare a read-only **profile** (*Administration* > *Profiles*), or reuse an existing one, with the rights of the table below.
4. On the user, tab **Authorizations**, add an authorization: **Entity** = the top entity of everything you want to share (for example *Root entity*, or *Root entity > Helpdesk*), **Profile** = the read-only profile, **Recursive** = **Yes**. Click **Add**. Without recursion the sub-entities are not visible and do not appear in Gebo.ai.
5. The list of authorizations shows **(R)** next to the recursive ones.
6. In the main tab of the user, set that entity and that profile as **Default entity** and **Default profile**. If the account has several profiles, Gebo.ai uses only the default one.

#### Rights of the reading profile

| Gebo.ai reads | Profile right (tab > row > right) |
| --- | --- |
| Entities (the roots of the tree) | *Administration* > *Entities* > **Read**. The exact right GLPI checks here is not documented: if the tree stays empty, test with the commands of A.6. |
| Tickets of an entity | *Assistance* > *Tickets* > **See all tickets**. With only *See my tickets*, *See group ticket* or *See assigned*, Gebo.ai sees only those tickets. |
| Follow-ups | *Assistance* > *Followups/Tasks* > *Followups* > **See public ones**; add **See private ones** to index private follow-ups too. |
| Tasks | Same section, row *Ticket tasks* > **See public ones** (and **See private ones** for private tasks). |
| Solutions | Visible with the ticket. |
| Documents attached to tickets | *Management* > *Documents* > **Read**. A document the account cannot read is skipped without an error. |
| Knowledge base articles | *Tools* > *Knowledge base* > **Read** (articles targeted to the account, its groups, profiles or entities) or **Knowledge base administration** (all articles). *Read the FAQ* alone shows only the FAQ articles. |

> **Note:** A knowledge base article is visible to the account only if its **Targets** include the account, one of its groups or profiles, or one of its entities. An article with no matching target stays invisible to Gebo.ai even with the *Read* right.

> **Security:** Grant **See private ones** only if private follow-ups and tasks must become searchable in Gebo.ai: once indexed, they are readable by whoever may read the data source (C.5).

### A.5 Make sure the web server passes the Authorization header

Gebo.ai sends the token in the `Authorization` HTTP header. Some web server setups (Apache with PHP-FPM or CGI, shared hosting, some proxies) drop it before it reaches PHP, and GLPI then answers **401** *"The Authorization header is missing or invalid"* to every call. GLPI's official Apache configuration passes the header; check that your virtual host has the same rule:

```
<Directory /var/www/glpi/public>
    Require all granted
    RewriteEngine On
    # Ensure authorization headers are passed to PHP.
    RewriteCond %{HTTP:Authorization} ^(.+)$
    RewriteRule .* - [E=HTTP_AUTHORIZATION:%{HTTP:Authorization}]
    # Redirect all requests to GLPI router, unless file exists.
    RewriteCond %{REQUEST_FILENAME} !-f
    RewriteRule ^(.*)$ index.php [QSA,L]
</Directory>
```

- The `DocumentRoot` must be the `public` folder of GLPI; the `/api.php` addresses go through the GLPI router (`index.php`).
- Nginx (`try_files $uri /index.php$is_args$args;` with php-fpm) and IIS (`web.config` in `public`, URL Rewrite module) have their own equivalents: see GLPI installation prerequisites (https://glpi-install.readthedocs.io/en/latest/prerequisites.html).
- A reverse proxy in front of GLPI (Nginx, Traefik, HAProxy) must forward the `Authorization` header unchanged.

### A.6 Test the credential before using it

#### Option 1: in the browser, with GLPI's API Endpoints page

1. *Setup* > *General* > tab *API* > **API Endpoints** (or `https://<your-glpi>/api.php/doc`), click **Authorize**, type the client id and secret, tick **api** and click **Authorize**.
2. Open an endpoint, click **Try it out**, then **Execute**, and read the response.

> **Note:** This page signs you in with the *Authorization code* grant: it checks that the API and the client work, not the password grant Gebo.ai uses. The commands of Option 2 repeat exactly what Gebo.ai does.

#### Option 2: with curl, exactly as Gebo.ai does

Run these commands from the Gebo.ai server (see D.3), replacing the address and the four values:

```
GLPI=https://glpi.your-company.com
# 1. token: the password grant Gebo.ai uses
curl -sS -X POST "$GLPI/api.php/token" -H 'Accept: application/json' \
  --data-urlencode 'grant_type=password' --data-urlencode 'scope=api' \
  --data-urlencode 'client_id=<CLIENT_ID>' --data-urlencode 'client_secret=<CLIENT_SECRET>' \
  --data-urlencode 'username=gebo-reader' --data-urlencode 'password=<PASSWORD>'
#    expected: {"token_type":"Bearer","expires_in":3600,"access_token":"...",...}
TOKEN=<access_token>
H=(-H "Authorization: Bearer $TOKEN" -H 'GLPI-API-Version: 2.3.0'
   -H 'GLPI-Entity-Recursive: true')
 
# 2. session: what the Gebo.ai connection test reads (user name, profiles, entities)
curl -sS "$GLPI/api.php/session" "${H[@]}"
```

Then, with the same `GLPI` and `H` variables, check what the account can read:

```
# 3. entities the account sees (the roots of the Gebo.ai tree)
curl -sS "$GLPI/api.php/Administration/Entity?start=0&limit=100&sort=id:asc" "${H[@]}"
 
# 4. tickets of one entity (entity id from step 3; 0 is the root entity)
curl -sS -G "$GLPI/api.php/Assistance/Ticket" "${H[@]}" \
  --data-urlencode 'filter=entity.id==0;is_deleted==false' --data-urlencode 'limit=10'
 
# 5. follow-ups, tasks, solutions and documents of one ticket
for part in Followup Task Solution Document; do
  curl -sS "$GLPI/api.php/Assistance/Ticket/<TICKET_ID>/Timeline/$part" "${H[@]}"; echo
done
 
# 6. knowledge base articles of one entity
curl -sS -G "$GLPI/api.php/Knowledgebase/Article" "${H[@]}" \
  --data-urlencode 'filter=entity.id==0' --data-urlencode 'limit=10'
```

- The commands use bash syntax (Linux, macOS, Git Bash, or a container shell).
- Step 1 fails: the client or the user (D.1, `invalid_client`, `unauthorized_client`, `invalid_grant`, `access_denied`).
- Step 1 works and step 2 answers **401** *"The Authorization header is missing or invalid"*: the web server drops the header (A.5). Repeat step 2 directly against the GLPI web server, bypassing any reverse proxy, to find which hop drops it.
- Step 2 answers **403**: the API is off (A.2) or the client lacks the **api** scope (A.3).
- Steps 3 to 6 return less than expected: the authorizations and rights of A.4.

### A.7 Token lifetime, expiry and rotation

| Topic | Behaviour |
| --- | --- |
| Access token | A GLPI 11 token lasts **one hour**. Gebo.ai asks a new one by itself before it expires: nothing to do. The GLPI documentation says the lifetime can be changed with `GLPI_OAUTH_ACCESS_TOKEN_EXPIRES` in `config/local_define.php`; check on your GLPI version before relying on it. |
| OAuth client | Has no expiry date. |
| Client secret rotation | The GLPI 11 form has no button to regenerate the secret. To rotate it, create a new OAuth client (A.3), update Gebo.ai (B.5), then delete the old client (**Delete permanently**). If your GLPI version offers a regenerate action, you can use it instead. |
| Password of the account | If your password policy makes it expire, or you change it, update Gebo.ai (B.5) at once: until then publications and the live search fail. |
| Emergency revocation | Delete the OAuth client, or deactivate the account (*Active* = *No*): Gebo.ai cannot get new tokens any more. |

### A.8 Self-hosted GLPI and GLPI Network Cloud

- Self-hosted GLPI: everything above applies; you control the web server (A.5) and the IP restrictions.
- GLPI Network Cloud: the GLPI steps are the same, with the address of your cloud instance, reached by the Gebo.ai server over the Internet. The GLPI documentation does not say whether cloud plans expose the High-Level API and the OAuth clients: check with your provider first.

## Part B. In Gebo.ai: add the GLPI system

### B.1 Open Gebo.ai and the Setup area

Every step of this part is done in the Gebo.ai web interface with a Gebo.ai **administrator** account (a user with the ADMIN role). A normal user does not see the Setup and Admin entries of the side menu.

1. Open a browser on a computer that can reach the Gebo.ai server and go to `http://localhost:12999` (the local installation; on a server use its address, for example `https://gebo.your-company.com`).
2. Sign in with the administrator account. The home page is the chat; the side menu on the left lists **Chat**, **Human in the loop**, **Notifications**, **Setup**, **Admin** and **Api Keys/MCP**. If the side menu is collapsed, open it with the menu button (three lines) at the top left.
3. Click **Setup** (address `http://localhost:12999/ui/admin-setup`). The page **Choose a setup section** shows the setup groups as tabs: *Platform*, *AI Models, agents & interoperability*, *Security*, *Enterprise integrations*, *Knowledge & chat*, *External search*. Each tab shows how many of its sections are already completed (for example *5/11*).
4. Open the tab **Enterprise integrations** ("Filesystems and enterprise systems whose contents can be indexed"). A green tick marks the sections that already have at least one system configured; the pencil icon marks those still to do.
5. Click the section **GLPI integration** ("GLPI service management: helpdesk tickets with their follow-ups, tasks, solutions and documents, and knowledge base articles"). The page shows the breadcrumb *Setup home > GLPI integration*, the link **Back to setup home page** and the panel **Setup company GLPI systems** with the button **+ GLPI system** and the table of the systems already configured.

> **Note:** If the section **GLPI integration** is missing from the tab, the module of this integration is not installed in your Gebo.ai edition or deployment: ask whoever installed Gebo.ai.

The systems table has the columns **Config code**, **Description** and **GLPI address**, and an **Edit system** button on each row.

### B.2 Create the GLPI system

Click **+ GLPI system**. The dialog **Create GLPI system configuration** opens, with the buttons **Create** (enabled when every required field is filled) and **Cancel**.

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for this GLPI, for example `Company GLPI service desk` (prefilled "GLPI system", max 120 characters). Help: "Enter the description of the GLPI system." |
| **GLPI address** | yes | The root address of GLPI as the Gebo.ai server reaches it: `https://glpi.your-company.com`, or `https://www.your-company.com/glpi` with a sub-folder. Help: "Address of the GLPI web interface (e.g. https://glpi.example.com)". An address that already ends with `/api.php...` is accepted: Gebo.ai cuts it at `/api.php`. Final `/` characters are removed. |
| Fieldset **OAuth client** |  | "Register an OAuth client in GLPI (Setup > OAuth clients) allowing the Password grant and the api scope, then copy here its client id and secret." |
| **Client id** | yes | The **Client ID** copied in A.3. |
| **Client secret** | yes | The **Client Secret** copied in A.3 (the field is masked). |
| Fieldset **GLPI user** |  | "The tickets and knowledge base articles this GLPI user can see in GLPI are the ones Gebo.ai reads." |
| **User name** | yes | The login of the account of A.4, for example `gebo-reader`. |
| **Password** | yes | Its password (the field is masked). |

> **Important:** The address you type is used **by the Gebo.ai server**, not by your browser. When Gebo.ai runs in Docker, `localhost` means the Gebo.ai container itself: to reach a GLPI on your own computer use `host.docker.internal` (Docker Desktop), and on the same Docker network use the container name.
> Names that exist only in your PC's hosts file, or that resolve only through a VPN running on your PC, are not known to the Gebo.ai server.

### B.3 Click Create: the connection test

When you click **Create**, Gebo.ai stores the credential as an encrypted **identity** (a secret: only its code is written on the system record), then **tests the connection** to GLPI: Gebo.ai asks GLPI a new token with the password grant at `<address>/api.php/token`, then reads `<address>/api.php/session`. If the test fails the dialog stays open, shows the error and nothing is saved; fix the values and click **Create** again. If the test passes the dialog closes and the system appears in the table with its generated **Config code**.

> **Tip:** Every later **Save** of the system re-runs the same connectivity test. When a save is refused, read the message: the system is not saved precisely because the credential or the address does not work any more.

For GLPI two identities are stored: *GLPI OAuth client of <Description>* (client id and secret) and *GLPI user of <Description>* (user name and password). If the test fails, both are deleted again. On success Gebo.ai reports **GLPI system configuration OK** — "Connected to GLPI as <name of the GLPI user>". The errors the test can show:

| Title | Detail | Usual cause |
| --- | --- | --- |
| GLPI refused the credentials | GLPI answered <status>: <body>. Check the OAuth client (password grant and api scope allowed), the user and its password. | any 4xx answer of GLPI: read the body and find it in D.1 (`invalid_client`, `unauthorized_client`, `invalid_grant`, `access_denied`, scope, API disabled, header missing) |
| GLPI error | GLPI answered <status>: <body> | a 5xx answer: GLPI or a proxy in front of it has a problem (for example unreadable OAuth key files) |
| Cannot reach GLPI | Check the base URI of the GLPI installation. <error> | DNS, connection refused, timeout, certificate (D.2) |
| Wrong credential format | GLPI returned no access token from <address>/api.php/token | the address answers something that is not GLPI: proxy login page, another web application, sub-folder missing |
| No base URI configured | The url of the GLPI installation is missing | empty address |
| No OAuth client credentials | The client id and secret of the OAuth client registered in GLPI are missing | empty field |
| No GLPI user credentials | The username and password of the GLPI user are missing | empty field |
| Gebo.ai secret credentials access error | Something went wrong in the system credentials storing system | a problem of the Gebo.ai secrets store: see the Gebo.ai logs (D.5) |
| Cannot access GLPI | <error> | any other error: see the Gebo.ai logs (D.5) |

### B.4 Edit the system later

In the systems table **Edit system** opens **Editing GLPI system** with the buttons **Save**, **Test connection**, **Cancel** and **Delete**, and the fields:

| Field | What it holds |
| --- | --- |
| **Description** | The name of the system. |
| **Unique Code** | Read-only, generated by Gebo.ai. |
| **GLPI address** | "Address of the GLPI web interface (e.g. https://glpi.example.com). The API is reached under its /api.php." |
| **OAuth client** | The stored client identity ("Select or create the OAuth client"); the list action creates a new one with a new client id and secret. |
| **GLPI user** | The stored user identity ("Select or create the GLPI user"); the list action creates a new one with a new user name and password. |

**Test connection** runs the test without saving; **Save** runs it before saving and refuses the change if it fails. Before you **Delete** a system, delete the data sources that use it.

### B.5 Change the password or the client secret

1. Change the password in GLPI, or create the new OAuth client (A.7).
2. In Gebo.ai, Setup > GLPI integration > **Edit system** on the row.
3. In **OAuth client** or **GLPI user**, use the list's create action to enter the new values, and select the new identity.
4. Click **Test connection**, then **Save**. The data sources keep working: they refer to the system, not to the identities.

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* contents of a configured system are read, *how often* they are re-checked and *who* can read them in Gebo.ai. This part creates a GLPI data source and publishes it, so that its contents are converted, indexed and available to the chat.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the dialog **Editing a Knowledge base**, tab **General infos**, type the **Description** (for example "Company knowledge base"). Leave **Used embedding models** empty to use the system default embedding model. The tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**. In **Editing a project or item** type the **Description** (for example "Support and service desk") and click **Save**. The project appears under the knowledge base.

### C.2 Add the GLPI data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+glpi**. The menu lists one entry per kind of source installed (upload files, file systems, the enterprise systems, MCP servers...).
3. The editor **Sharing GLPI tickets and knowledge base** opens with the project already filled in.

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete**, and the tabs **Settings**, **Security access settings** and **Logs** (enabled after the first save). Tab **Settings**:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **GLPI system** | yes | The system created in Part B ("Select a GLPI system"). It cannot be changed after the first save. |
| **Selected GLPI entities, tickets and articles** | yes | What to share, chosen in the tree selector below: "Select whole entities, their Tickets or Knowledge base sections, single tickets or single articles". It cannot be changed after the first save. |
| **Tickets and articles organization criteria** | no | A few sentences telling the AI how these contents are organized (what a folder, project or space means, naming conventions). The model reads it when it searches: good criteria give better answers. |
| **Contents updates checks schedule** | no | When Gebo.ai re-reads the source to pick up new, changed and deleted contents. Default: "Not scheduled: this source is re-read only when it is published by hand". See C.4. |
| **Open zip files** | no | Tick it to read the documents inside zip archives: each file of the archive becomes a document under the archive. Damaged archives, or archives over 4 GB, stay one document. |
| **Contains personal data** | no | Tick it when the contents hold personal data (GDPR/NIS2). Data flows starting from this source are then marked as carrying personal data in the compliance register (Admin > Compliance). |

Example of organization criteria: "Entity Helpdesk holds the IT incidents and requests, grouped by ITIL category; its knowledge base holds the procedures for end users." Helpdesk tickets almost always contain names, e-mail addresses and phone numbers: tick **Contains personal data**.

#### Choose the contents in the tree

Click the edit icon (pencil) of **Selected GLPI entities, tickets and articles**. The dialog **Choose elements** opens and browses GLPI **live**, with the credential of the system you chose: you see exactly what that account can see.

- **Refresh** reloads the tree from the remote system.
- **Selected elements** lists what you ticked so far; the x on an element removes it.
- **Filter the loaded elements** filters the nodes already loaded (it does not search the remote system: expand the branches first).
- Expand a node with its arrow and tick the elements to share. Ticking a container (a folder, a space, a project) shares everything inside it, including what will be added later.
- Click **OK** to copy the selection into the form, **Cancel** to discard it.

```
<Entity full name>                                one root per entity the account sees
 +-- Knowledge base
 |    +-- <article title>.html                    one per article of this entity
 +-- Tickets                                      tickets in the GLPI trash excluded
      +-- #<id> <ticket title>
           +-- Ticket #<id> <title>.html          the ticket body
           +-- Ticket #<id> followup <n>.html     each follow-up
           +-- Ticket #<id> task <n>.html         each task
           +-- Ticket #<id> solution <n>.html     each solution
           +-- <attached file name>               each document of the ticket
```

- You can tick a whole entity, its *Tickets* or *Knowledge base* section, a single ticket or a single article.
- **Entities are separate roots.** Ticking *Root entity* does **not** include *Root entity > Helpdesk*: each section lists only the tickets and articles of exactly that entity. Tick every entity you want.
- Which entities appear depends on the default entity of the account and on the recursion of its authorization (A.4).
- Tickets in the GLPI trash are not listed.

#### What becomes a document

- One document per **ticket body** (*Ticket #<id> <title>.html*), with the ticket number, title, entity, status, type (incident or request), priority and ITIL category.
- One document per **follow-up**, **task** and **solution**; private follow-ups and tasks are flagged private.
- One document per **attached document** (PDF, Office files... read by the document readers).
- One document per **knowledge base article**, with its categories.
- Every document keeps a link back to the GLPI page of the ticket, document or article.
- At each new publication only the changed items are read again. A ticket deleted or moved to the trash is removed; a ticket moved to another entity leaves the original entity and is read under the new one if that entity is selected too. A read failure never deletes documents already indexed.

### C.4 Keep the contents up to date (schedule)

By default a data source is read only when you publish it by hand. To re-check it automatically click **Edit schedule** next to *Contents updates checks schedule*. The dialog **When should this source be re-checked?** offers the presets **Never**, **Every hour**, **Nightly**, **Twice a day**, **Working days** and **Once a week**; **Add a rule** combines several rules, and *The week at a glance* shows when the checks will run. Click **Confirm**.

- Hourly, daily and weekly times are resolved in the **time zone of the Gebo.ai server**, shown under the week view (for example *Europe/Rome*).
- A scheduled check reads only what changed: unchanged contents are skipped, changed ones are re-indexed, contents deleted at the source are removed from the knowledge base.
- Choose the frequency with the load on GLPI in mind: big sources are better checked at night.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source. The fieldset **Who can read its contents** decides which Gebo.ai users and groups see the documents of this source in their chats.

- **As the parent**: the data source follows the list of its project and changes when the project list changes. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name* and click **Add to the list**; tick **Read** for each entry. With an empty list only the administrators reach the data source.
- The list is applied to the folders and documents **when the source is published**; a later change reaches the documents already indexed at the next publication.

> **Security:** GLPI permissions are **not** copied into Gebo.ai: Gebo.ai reads everything the GLPI account sees (private follow-ups and tasks included, according to A.4), and this list is the only thing that decides who reads those documents in Gebo.ai.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears at once under the project in the knowledge base tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!** ("Saves and let these contents be available in knowledge base for LLMs"). A publication job starts: Gebo.ai reads the selected contents, converts them to text, splits them into chunks and indexes them for semantic and full-text search.
3. The **Publishing log** window follows the job: *Published content configuration*, *Start date/time*, *End date/time* and *Status*. The tab **Processes stats** shows, for each phase (Analyzing documents list, Documents tokenization, Semantic indexing...), the received, processed, error, discarded and deleted documents; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. A status *Not processed completely* or error counts above zero mean that some contents could not be read: open **Publication log** and see Part D.
5. Close the log and expand the data source in the tree: the indexed contents are listed under it.

> **Note:** The screenshots of this section come from an earlier release with a horizontal top menu instead of the side menu; the windows and their contents are unchanged. The tab **Logs** of the data source keeps the history of its ingestion jobs.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**. The default chat profile searches every knowledge base you can access; a chat profile limited to some knowledge bases is configured in *Admin > Rag chat profiles*.
2. Ask a question whose answer is only in the GLPI contents you published, for example: "Which tickets mention VPN drops in the evening, and how were they solved?" or "What does the knowledge base say about resetting the office printer?".
3. The answer quotes the contents and cites them. Under the answer, **Found docs** lists the documents used (open them with their link) and **AI Called functions** lists the search tools the AI used.

> **Note:** Live search: as soon as one GLPI system exists, the AI can also query GLPI directly (tool *GLPI Search*): tickets and knowledge base articles by entity, ticket number, words in the title or in the description, status, type, priority, ITIL category and creation dates. It runs with the GLPI account of the system, over **every** configured GLPI system, **independently of the knowledge bases and their access lists**: who may use external search tools is set in the external search access settings. The search has no filter by requester or assigned technician, and "my tickets" or "assigned to me" can never mean the person chatting: the only "me" GLPI knows is the Gebo.ai GLPI account.

### C.8 Change or remove the data source

- Open the data source from the tree to change its description, criteria, schedule or access list, then **Save** (and **Publish!** to apply an access-list change to the documents already indexed).
- The system and the selected contents cannot be changed after the first save: to share different contents create another data source.
- **Delete** removes the data source together with its documents, their vectors and its ingestion records. The contents in the remote system are never touched: Gebo.ai only reads.

## Part D. Troubleshooting

Where to look: the message of the system dialog (B.3), the **Publication log** of a publication and the tab **Logs** of the data source, and the Gebo.ai log (D.5). GLPI token errors are standard OAuth 2.0 errors: the body of the answer carries `error` and `error_description`.

### D.1 GLPI-specific problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "GLPI refused the credentials": `401` `invalid_client`, "Client authentication failed" | Wrong Client ID or Client Secret (spaces when pasting, secret of another client, client deleted). | Copy both values again from *Setup > OAuth clients > <client>* (eye icon for the secret) and update the system (B.5). |
| `400` `unauthorized_client`, "The authenticated client is not authorized to use this authorization grant type." | The OAuth client does not allow the **Password** grant (new clients have only *Authorization code*). | OAuth client > **Grants**: add **Password**, **Save**. |
| `400` `invalid_grant`, "The user credentials were incorrect." | Wrong user name or password, user inactive or deleted, user with two-factor authentication while GLPI refuses password logins for such users, account that can sign in only through single sign-on. | Try the same login in the GLPI web interface; use a dedicated local or LDAP account without 2FA (A.4). |
| `403` "You do not have the required scope(s) to access this endpoint." | The OAuth client lacks the **api** scope. GLPI silently drops the scopes a client is not allowed, so it issues a token that every call refuses. | OAuth client > **Scopes**: add **api**, **Save**; then **Test connection** in Gebo.ai. |
| `403` "The High-Level API is disabled" | **Enable API** is off (the token address works even then). | Turn on **Enable API** (A.2). |
| `401` "The Authorization header is missing or invalid" right after a token was issued | The web server or a reverse proxy does not pass the `Authorization` header to PHP (Apache with PHP-FPM or CGI, shared hosting, some proxies, ModSecurity). | Apache: the official rule of A.5. With `.htaccess` on shared hosting the usual fix is `SetEnvIf Authorization "(.*)" HTTP_AUTHORIZATION=$1`; if ModSecurity then answers 406, exclude its rule (`SecRuleRemoveById <id>`). A reverse proxy must forward the header unchanged. |
| `401` `access_denied`, "Your IP address is not allowed to use this OAuth client." | The client has **IP Restrictions** and the address GLPI sees is not in the list. Behind a reverse proxy or Docker NAT GLPI sees the proxy or NAT address. | Add the address GLPI actually sees (check the access log of the GLPI web server) or a CIDR range, or empty the list. |
| `400` "Invalid OAuth token" on calls (rare) | Token expired or revoked, or signed with keys GLPI no longer has (key files regenerated). | Click **Test connection** (it asks a new token). If it persists, check the GLPI OAuth key files. |
| "GLPI error" `500` on the token; GLPI log "Either private or public OAuth keys cannot be read. Please check file system permissions" | GLPI cannot read `config/oauth.pem` or `config/oauth.pub`. | Give the web server user read access to the GLPI config folder. |
| "Wrong credential format": "GLPI returned no access token from .../api.php/token" | The address answers something that is not GLPI: a proxy login page, another web application, GLPI in a sub-folder but the address points to the site root. | Put the exact GLPI root in **GLPI address** (with the sub-folder, for example `https://www.your-company.com/glpi`); open `<address>/api.php/doc` in a browser to check. |
| "Cannot reach GLPI": "Check the base URI of the GLPI installation." followed by a network error | The address is not reachable from the Gebo.ai server (`localhost` inside Docker, wrong port, firewall, DNS, certificate). | See D.2 and test from the server (D.3). On a shared Docker network use the GLPI container name. |
| The tree shows **no entities**, or fewer than expected | The default entity of the account is a sub-entity, its authorization is not recursive, or the profile lacks the entities right. Gebo.ai never switches entity or profile. | A.4: authorization on the top entity with **Recursive** = *Yes*, set as default entity and default profile. |
| An entity shows **few or no tickets** | The profile has *See my tickets*, *See group ticket* or *See assigned* instead of **See all tickets**; the tickets belong to a sub-entity; tickets in the trash. | Grant **See all tickets**; tick every entity you want (sub-entities are separate roots). |
| **Private follow-ups or tasks** missing | The profile lacks **See private ones**: GLPI does not return them. | Grant it only if private contents must be indexed (A.4). |
| Tickets indexed, **attachments missing** | The profile lacks *Management > Documents* **Read** (unreadable documents are skipped without an error), or the file type cannot be read. | Grant Documents **Read**. With the DEBUG log (D.5) the skipped files are listed as "GLPI document N linked to ticket M is not readable". |
| **Knowledge base** section empty | The profile has only *Read the FAQ*; the articles are not targeted to the account, its groups, profiles or entities; the articles belong to another entity; GLPI older than 11.0.6 (no knowledge base in the API). | Grant knowledge base **Read** (or administration), add targets to the articles, select the right entity, upgrade GLPI. |
| Errors or empty fields with an early GLPI 11.0.x (11.0.0 to 11.0.6) | Gebo.ai asks API version 2.3.0; an older server answers with its own API version, whose data can differ. | Upgrade GLPI to 11.0.7 or later. |
| GLPI has no *Setup > OAuth clients* menu and no **Enable API** switch, only API clients with an App-Token | GLPI 10.x or earlier: it has only the legacy API (`apirest.php`), which Gebo.ai does not support. | Upgrade to GLPI 11.0.7 or later, then follow Part A. |
| Publication log: "The resource <item> on service: GLPI seems to be unaccessible for the given credentials" | GLPI answered 401 or 403 for that item: rights or authorizations removed after the data source was saved, token refused. | Restore the rights (A.4); run **Test connection** on the system. |
| Publication log: "The resource <item> on service: GLPI does not exist" | The item was deleted, or the entity was removed. | Expected for deleted items; select the contents again in a new data source if an entity changed. |
| Publication log: "The remote system seems to be down or having troubles" | GLPI or a proxy answered 5xx. | Check GLPI and its web server logs, then publish again. |
| 429 or 503 during big publications | GLPI does not document an API rate limit: the limit comes from a firewall, WAF or proxy in front of GLPI. A first publication makes several calls per ticket (follow-ups, tasks, solutions, documents). | Allow the Gebo.ai server in the WAF, or schedule the checks at night (**Nightly**). |
| **Authorize** on GLPI's API Endpoints page answers 404 when GLPI is in a sub-folder | A bug of early GLPI 11 builds; it affects only the browser test of A.6, not Gebo.ai. | Upgrade GLPI, or test with curl (A.6, Option 2). |

### D.2 Network, certificates and general problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Unknown host" / the host cannot be resolved | The Gebo.ai server cannot resolve the name (`localhost` from inside Docker, a name only in your PC's hosts file or VPN). | Use a DNS name the server resolves, the container name on a shared Docker network, or `host.docker.internal` for a service on the Docker host. Test from the server (D.3). |
| "Cannot connect" / connection refused / timeout | Wrong port, firewall, GLPI down, an outbound proxy is required. | Test the address with curl from the Gebo.ai server or container (D.3). For a corporate proxy start Gebo.ai with `-Dhttps.proxyHost=proxy.your-company.com -Dhttps.proxyPort=3128 -Dhttp.nonProxyHosts="localhost\|*.internal"` in `JAVA_TOOL_OPTIONS`. |
| TLS error: "PKIX path building failed" / "unable to find valid certification path" | GLPI uses a self-signed certificate or one signed by an internal certificate authority that the Java runtime of Gebo.ai does not trust. | Import the CA certificate into a truststore and start Gebo.ai with `-Djavax.net.ssl.trustStore=/certs/truststore.p12 -Djavax.net.ssl.trustStorePassword=...` (see D.4). Never disable certificate checks. |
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
curl -sv -X POST https://glpi.your-company.com/api.php/token \
  --data-urlencode 'grant_type=password' --data-urlencode 'scope=api' \
  --data-urlencode 'client_id=<CLIENT_ID>' --data-urlencode 'client_secret=<CLIENT_SECRET>' \
  --data-urlencode 'username=gebo-reader' --data-urlencode 'password=<PASSWORD>'
# if curl is missing in the image, use a curl container on the same Docker network:
docker run --rm --network <gebo-network> curlimages/curl:latest \
  -sv https://glpi.your-company.com/api.php/doc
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
- More detail: raise the log level of the `ai.gebo.glpi` package to DEBUG (Spring Boot property `logging.level.ai.gebo.glpi=DEBUG`, for example as the environment variable `LOGGING_LEVEL_AI_GEBO_GLPI=DEBUG`). Credentials are never written to the logs.
- The tab **Logs** of the data source and the **Publication log** of each publication keep the per-content messages.

Reading the result: **200** with an `access_token` means client, user and network are fine: continue with the other commands of A.6 to check the API, the header and the rights. **400** or **401** with an OAuth `error` points to the client, the grant, the user or the IP restrictions (D.1); **404** or an HTML page means the address is wrong; no HTTP answer means DNS, port or certificate. With the DEBUG log the Gebo.ai log shows "Requesting a GLPI token (password grant) at <address> for user <name>" and the expiry of each token obtained.

## URL references

Every address of GLPI used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of GLPI

| Page | Address | How to get there |
| --- | --- | --- |
| Sign in | `https://<your-glpi>/` | the GLPI address in a browser |
| Setup > General, tab API (Enable API) | `https://<your-glpi>/front/config.form.php`<br>path not given in the GLPI documentation | **Setup** > **General** > tab **API** |
| OAuth clients (list) | `https://<your-glpi>/front/oauthclient.php`<br>path not given in the GLPI documentation | **Setup** > **OAuth clients** |
| New OAuth client, or one client | `https://<your-glpi>/front/oauthclient.form.php`<br>path not given in the GLPI documentation; an existing client adds `?id=<client-id>` | **Setup** > **OAuth clients** > **+ Add**, or click a client |
| Users list | `https://<your-glpi>/front/user.php`<br>path not given in the GLPI documentation | **Administration** > **Users** |
| A user (main tab, tab Authorizations) | `https://<your-glpi>/front/user.form.php?id=<user-id>`<br>path not given in the GLPI documentation | **Administration** > **Users** > the user (new user: **+ Add**) |
| Profiles list | `https://<your-glpi>/front/profile.php`<br>path not given in the GLPI documentation | **Administration** > **Profiles** |
| A profile (tabs Assistance, Management, Tools) | `https://<your-glpi>/front/profile.form.php?id=<profile-id>`<br>path not given in the GLPI documentation | **Administration** > **Profiles** > the profile |
| Knowledge base (article Targets) | `https://<your-glpi>/front/knowbaseitem.php`<br>path not given in the GLPI documentation | **Tools** > **Knowledge base** > the article > tab **Targets** |
| An entity (link kept by Gebo.ai) | `https://<your-glpi>/front/entity.form.php?id=<entity-id>`<br>address built by Gebo.ai; not given in the GLPI documentation | **Administration** > **Entities** > the entity |
| A ticket (link kept by Gebo.ai) | `https://<your-glpi>/front/ticket.form.php?id=<ticket-id>`<br>address built by Gebo.ai; not given in the GLPI documentation | **Assistance** > **Tickets** > the ticket |
| A document (link kept by Gebo.ai) | `https://<your-glpi>/front/document.form.php?id=<document-id>`<br>address built by Gebo.ai; not given in the GLPI documentation | **Management** > **Documents** > the document |
| A knowledge base article (link kept by Gebo.ai) | `https://<your-glpi>/front/knowbaseitem.form.php?id=<article-id>`<br>address built by Gebo.ai; not given in the GLPI documentation | **Tools** > **Knowledge base** > the article |
| URL of the API | `https://<your-glpi>/api.php` | **Setup** > **General** > tab **API**, field **URL of the API** |
| API Endpoints (interactive API documentation) | `https://<your-glpi>/api.php/doc` | **Setup** > **General** > tab **API** > **API Endpoints**; test of A.6, Option 1 |
| API: token (password grant, POST) | `https://<your-glpi>/api.php/token` | used by Gebo.ai for every token; curl step 1 of A.6 |
| API: session | `https://<your-glpi>/api.php/session` | Gebo.ai connection test (B.3); curl step 2 of A.6 |
| API: entities | `https://<your-glpi>/api.php/Administration/Entity?start=0&limit=100&sort=id:asc`<br>listed on the API Endpoints page of your GLPI | roots of the Gebo.ai tree; curl step 3 of A.6 |
| API: tickets of an entity | `https://<your-glpi>/api.php/Assistance/Ticket?filter=entity.id==<entity-id>;is_deleted==false`<br>listed on the API Endpoints page of your GLPI | Gebo.ai tree and publication; curl step 4 of A.6 |
| API: follow-ups, tasks, solutions and documents of a ticket | `https://<your-glpi>/api.php/Assistance/Ticket/<ticket-id>/Timeline/<Followup\|Task\|Solution\|Document>`<br>listed on the API Endpoints page of your GLPI | Gebo.ai publication; curl step 5 of A.6 |
| API: download of a document | `https://<your-glpi>/api.php/Management/Document/<document-id>/Download`<br>listed on the API Endpoints page of your GLPI | Gebo.ai reads the attached files |
| API: knowledge base articles of an entity | `https://<your-glpi>/api.php/Knowledgebase/Article?filter=entity.id==<entity-id>`<br>listed on the API Endpoints page of your GLPI (GLPI 11.0.6 or later) | Gebo.ai tree and publication; curl step 6 of A.6 |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| GLPI OAuth clients | https://help.glpi-project.org/documentation/modules/configuration/oauth-clients | registering a client, grants, scopes, IP restrictions; pictures of the OAuth clients list, the new client form, Grants, Scopes and IP Restrictions |
| GLPI API (Setup > General, tab API) | https://help.glpi-project.org/documentation/modules/configuration/general/api | the API tab and its switches |
| GLPI RESTful API v2 | https://help.glpi-project.org/documentation/modules/configuration/general/api/restful-api-v2 | scopes, token, interactive documentation at /api.php/doc |
| GLPI API v2 tutorial | https://help.glpi-project.org/tutorials/readme-1/api-v2 | first token and test calls; pictures of a saved OAuth client, the Authorize dialog and a test response |
| GLPI profiles, Assistance tab | https://help.glpi-project.org/documentation/modules/administration/profiles/assistancetab | ticket, follow-up and task rights; pictures of the Tickets and Followups/Tasks rights |
| GLPI profiles, Tools tab | https://help.glpi-project.org/documentation/modules/administration/profiles/toolstab | knowledge base rights; picture of the Knowledge base rights |
| GLPI users, Authorizations tab | https://help.glpi-project.org/documentation/modules/administration/users/tabs/authorizations | entities, profiles, recursion; pictures of the Authorizations tab and of a new authorization |
| GLPI installation prerequisites | https://glpi-install.readthedocs.io/en/latest/prerequisites.html | Apache, Nginx and IIS configuration, Authorization header (A.5) |
| GLPI installation prerequisites (source text) | https://github.com/glpi-project/doc-install/blob/master/source/prerequisites.rst | the official Apache rule of A.5 |
| GLPI forum, topic 288325 | https://forum.glpi-project.org/viewtopic.php?id=288325 | Authorization header lost on shared hosting (D.1) |
| GLPI forum, topic 291979 | https://forum.glpi-project.org/viewtopic.php?id=291979 | Authorize answers 404 with GLPI in a sub-folder (D.1) |
| league/oauth2-server, OAuthServerException | https://github.com/thephpleague/oauth2-server/blob/master/src/Exception/OAuthServerException.php | the OAuth error codes GLPI returns (D.1) |
| Java Secure Socket Extension (JSSE) reference | https://docs.oracle.com/en/java/javase/21/security/java-secure-socket-extension-jsse-reference-guide.html | truststore properties (D.4) |
| Java keytool | https://docs.oracle.com/en/java/javase/21/docs/specs/man/keytool.html | importing an internal certificate authority (D.4) |
| Java networking properties | https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/doc-files/net-properties.html | outbound proxy settings |
