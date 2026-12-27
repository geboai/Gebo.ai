# Gebo.ai: Google Drive connection guide

Index the files of Google Workspace shared drives in Gebo.ai knowledge bases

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

The Google Drive integration reads the **shared drives** of a Google Workspace organization through the Google Drive API and turns their files into documents of a Gebo.ai knowledge base. Once published, the chat answers questions with those files and cites them.

| Item | Details |
| --- | --- |
| What Gebo.ai reads | The folders and files of the Google Workspace **shared drives** (formerly "Team drives") you select: whole shared drives, folders or single files. Trashed files are skipped. Access is read-only: Gebo.ai never changes anything in Google Drive. |
| Credential | The **JSON key of a Google Cloud service account**, the whole content of the downloaded `.json` file. |
| How it signs in | The service account uses **domain-wide delegation** to act as one Workspace user, the **user to impersonate**. Gebo.ai asks Google for exactly two read-only permissions (OAuth scopes): `drive.readonly` and `drive.metadata.readonly`. |
| What Gebo.ai sees | Exactly the shared drives the impersonated user is a **member** of, and what that user can open inside them. |
| Requirements | A **Google Workspace** organization (business or education) with shared drives, and a Workspace **super administrator** to authorize the delegation. A personal `@gmail.com` account cannot be used: "Shared drives are only available for work or school accounts". |
| Not supported | **My Drive** (the personal drive of a user) is not offered: only shared drives are listed. Signing in with a user account and password, or with an OAuth client file (`client_secret_...json`), is not supported. |
| Live search in the chat | None: the chat uses only the published (indexed) contents of Google Drive. |

> **Important:** Only **shared drives** appear in Gebo.ai. Files kept in a user's **My Drive**, or only "shared with me", are not listed: move or copy them into a shared drive the impersonated user is a member of.
> Native **Google Docs, Sheets and Slides** files may not be ingested: Gebo.ai downloads the stored file content, and these Google formats have none to download. Check them after the first publication (C.6); if they do not appear, store Office or PDF versions of these documents in the shared drive (for example downloaded with *File > Download* in the Google editor) and publish again.

> **Security:** Gebo.ai reads what the impersonated user can see in the shared drives. Use a dedicated Workspace user that is a member, with the **Viewer** role, only of the shared drives you want to share. Never impersonate an administrator or a person's own account.

#### Before you start

- A Google Cloud account of your Workspace organization that can create projects, enable APIs, create service accounts and their keys (A.2 to A.5).
- A Google Workspace **super administrator** for the domain-wide delegation (A.6).
- A Workspace user to impersonate, for example `gebo-reader@your-company.com`, and a **Manager** of each shared drive to add that user as a member (A.7).
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).
- Outbound HTTPS (port 443) from the Gebo.ai server to `oauth2.googleapis.com` (tokens) and `www.googleapis.com` (Drive API).

## Part A. In Google: service account, key and delegation

### A.1 Who does what

| Step | Where | Who |
| --- | --- | --- |
| A.2 Create or choose a Google Cloud project | Google Cloud console `https://console.cloud.google.com/` | project Owner or Editor |
| A.3 Enable the Google Drive API | Google Cloud console | project Owner or Editor |
| A.4 Create the service account | Google Cloud console | project Owner or Editor, or a user allowed to create service accounts |
| A.5 Create the JSON key | Google Cloud console | a user with the role *Service Account Key Admin* (`roles/iam.serviceAccountKeyAdmin`) or project Owner |
| A.6 Authorize the domain-wide delegation | Google Admin console `https://admin.google.com/` | **super administrator** only |
| A.7 Add the user to the shared drives | Google Drive `https://drive.google.com/` | **Manager** of each shared drive |

> **Note:** Google's documentation pages for these consoles have no screenshots, so this part describes each screen in words, with the exact menu names and addresses. The Google consoles change their look from time to time: the menu names stay the same.

### A.2 Create or choose a Google Cloud project

1. Open `https://console.cloud.google.com/` and sign in with an account of your Workspace organization.
2. In the top bar open the **project picker** (the name of the current project) and click **New project**.
3. Type a **Project name**, for example `gebo-ai-connector`, keep your organization as location and click **Create**.
4. When the project is ready, select it in the project picker. Every next step in the Cloud console is done in this project. Reference: Create a Google Cloud project (https://developers.google.com/workspace/guides/create-project).

### A.3 Enable the Google Drive API

1. Navigation menu (three lines, top left) > **APIs & Services** > **Library**.
2. Search for **Google Drive API** (`drive.googleapis.com`; it is also under the category *Google Workspace*) and open it.
3. Click **Enable**. Direct link: `https://console.cloud.google.com/apis/enableflow;apiid=drive.googleapis.com`.
4. Command-line alternative (Google Cloud CLI, with the project selected):

```
gcloud services enable drive.googleapis.com
```

> **Warning:** Enable the API in the **same project** that owns the service account: it is the `project_id` written in the JSON key. Otherwise the Gebo.ai test fails with "Google Drive API has not been used in project ... before or it is disabled" (D.1). Reference: Enable Google Workspace APIs (https://developers.google.com/workspace/guides/enable-apis).

### A.4 Create the service account

1. Navigation menu > **IAM & Admin** > **Service Accounts** (`https://console.cloud.google.com/iam-admin/serviceaccounts`), with your project selected.
2. Click **Create service account**. Type a **Service account name**, for example `gebo-ai-drive-reader`; the **Service account ID** is filled in for you. Click **Create and continue**.
3. Skip the optional roles: "Roles don't grant access to Google Workspace resources". Click **Continue**, then **Done**.
4. Note the service account e-mail shown in the list, for example `gebo-ai-drive-reader@<project-id>.iam.gserviceaccount.com`.
5. Command-line alternative:

```
gcloud iam service-accounts create gebo-ai-drive-reader --display-name="gebo-ai-drive-reader"
```

Reference: Create access credentials: service account (https://developers.google.com/workspace/guides/create-credentials).

### A.5 Create and download the JSON key

1. **IAM & Admin** > **Service Accounts** > click the e-mail of the service account > tab **Keys**.
2. Click **Add key** > **Create new key**. In the dialog choose the key type **JSON** and click **Create**.
3. Your browser downloads a `.json` file. Keep it safe: Google keeps only the public part, so the file "can't be downloaded again later". If you lose it, create a new key.
4. Command-line alternative:

```
gcloud iam service-accounts keys create gebo-key.json \
  --iam-account=gebo-ai-drive-reader@PROJECT_ID.iam.gserviceaccount.com
```

The file looks like this (values shortened). You paste **all** of it into Gebo.ai in B.2. The numeric `client_id` is the value you need in A.6.

```
{
  "type": "service_account",
  "project_id": "gebo-ai-connector",
  "private_key_id": "0123456789abcdef...",
  "private_key": "-----BEGIN PRIVATE KEY-----\n...\n-----END PRIVATE KEY-----\n",
  "client_email": "gebo-ai-drive-reader@gebo-ai-connector.iam.gserviceaccount.com",
  "client_id": "123456789012345678901",
  "auth_uri": "https://accounts.google.com/o/oauth2/auth",
  "token_uri": "https://oauth2.googleapis.com/token",
  ...
}
```

> **Security:** The file contains a private key: treat it as a password. Do not send it by e-mail or chat; delete your local copy once it is stored in Gebo.ai (Gebo.ai keeps it encrypted).

> **Warning:** If **Create new key** is refused, an organization policy blocks key creation: the constraint `iam.disableServiceAccountKeyCreation`. "Organizations created on or after May 3, 2024 enforce it by default."
> An organization policy administrator must exempt the project, for example with the tag `disableServiceAccountKeyCreation` set to `not_enforced` on the project. Reference: Create and delete service account keys (https://docs.cloud.google.com/iam/docs/keys-create-delete).

### A.6 Authorize the domain-wide delegation (super administrator)

#### Copy the numeric Client ID

1. Cloud console > **IAM & Admin** > **Service Accounts** > click the service account.
2. Open **Advanced settings** (on some screens **Show advanced settings**). In the section **Domain-wide delegation** find the **Client ID** and click **Copy**. It is the same number as `client_id` in the JSON file.

#### Authorize it in the Google Admin console

1. Sign in to `https://admin.google.com/` as a **super administrator**: "You must be signed in as a super administrator for this task."
2. Menu > **Security** > **Access and data control** > **API controls** > **Manage Domain Wide Delegation** (direct address `https://admin.google.com/ac/owl/domainwidedelegation`).
3. Click **Add new**.
4. In **Client ID** paste the **numeric** Client ID. Do not use the service account e-mail: Google then refuses the tokens with `unauthorized_client`.
5. In **OAuth Scopes** (comma-delimited) paste exactly these two scopes, on one line:

```
https://www.googleapis.com/auth/drive.readonly,https://www.googleapis.com/auth/drive.metadata.readonly
```

6. Click **Authorize**.
7. Check: point at the new row, click **View details** and verify that **both** scopes are listed. To fix a missing one: **Edit**, add it, **Authorize**.
- Gebo.ai always asks for both scopes: if one is missing, Google refuses the token (`access_denied` or `unauthorized_client`, see D.1).
- Google describes the scopes as "View and download all your Drive files" (`drive.readonly`) and "View metadata for files in your Drive" (`drive.metadata.readonly`), both classified **Restricted**.
- The authorization takes effect within minutes: "Changes can take up to 24 hours but typically happen more quickly". If your organization uses *Multi-party approval*, a second super administrator must approve the change.

Reference: Control API access with domain-wide delegation (https://knowledge.workspace.google.com/admin/apps/control-api-access-with-domain-wide-delegation?hl=en).

### A.7 Choose the user to impersonate and add it to the shared drives

The service account acts as one Workspace user. Gebo.ai sees exactly the shared drives this user is a member of.

1. Choose or create a Workspace **user**, for example `gebo-reader@your-company.com`. It must be a real user account of your domain: not a group, not the service account e-mail. An unknown user makes Google answer `invalid_grant: Invalid email or User ID`.
2. Open `https://drive.google.com/` as a **Manager** of the shared drive, then **Shared drives** in the left menu, and open the drive to share.
3. Click **Manage members** (the drive name menu, or the people icon). Type the user's e-mail, choose the role **Viewer** (read-only is enough), tick or untick **Notify people**, and click **Send**.
4. Repeat for every shared drive to share. To create a new shared drive: **Shared drives** > **New**, type a name, **Create**. Reference: Create a shared drive (https://support.google.com/a/users/answer/9310249?hl=en).

> **Note:** Shared drives can restrict downloads for *Viewers* and *Commenters*. If the drive settings prevent viewers from downloading files, Gebo.ai cannot read their content: lift the restriction for the drive, or give the user a higher role (for example *Contributor*). Check this in your tenant with a first publication.

### A.8 Test the key before using it

This short Python script uses Google's official `google-auth` library to do exactly what the Gebo.ai connection test does: it signs in with the key, impersonates the user with the same two scopes and lists the shared drives. Run it on a computer that has the JSON file (for example `gebo-key.json`) and Python 3.

```
pip install google-auth requests
python - <<'EOF'
from google.oauth2 import service_account
from google.auth.transport.requests import AuthorizedSession
creds = service_account.Credentials.from_service_account_file(
    "gebo-key.json",
    scopes=["https://www.googleapis.com/auth/drive.readonly",
            "https://www.googleapis.com/auth/drive.metadata.readonly"],
    subject="gebo-reader@your-company.com")       # the user to impersonate
s = AuthorizedSession(creds)
r = s.get("https://www.googleapis.com/drive/v3/drives?pageSize=100")
print(r.status_code, r.text)                     # 200 + {"drives":[...]} = OK
EOF
```

- **200** with a list in `"drives"`: the key, the delegation and the API are fine; the list is what Gebo.ai shows as roots of the tree.
- **200** with an empty list: the setup works but the user is a member of no shared drive (A.7).
- An error such as `unauthorized_client`, `access_denied` or `invalid_grant` is raised before the call; a **403** answer comes from the Drive API: see D.1.

### A.9 Expiry, rotation, revocation

| Topic | Behaviour |
| --- | --- |
| Expiry | "By default, keys never expire"; an organization policy can limit the key lifetime. |
| Rotation | Create a new key (A.5), store it in Gebo.ai as a new identity (B.4), then on the tab **Keys** of the service account disable and delete the old key. Deleted keys cannot be restored. |
| Change of user | Removing the user from a shared drive hides that drive from the tree and from the next publications, without any error. |
| Emergency revocation | Delete the key, or remove the row in *Manage Domain Wide Delegation*: "Deleting a client stops dependent applications immediately". |

## Part B. In Gebo.ai: add the Google Drive system

### B.1 Open Gebo.ai and the Setup area

Every step of this part is done in the Gebo.ai web interface with a Gebo.ai **administrator** account (a user with the ADMIN role). A normal user does not see the Setup and Admin entries of the side menu.

1. Open a browser on a computer that can reach the Gebo.ai server and go to `http://localhost:12999` (the local installation; on a server use its address, for example `https://gebo.your-company.com`).
2. Sign in with the administrator account. The home page is the chat; the side menu on the left lists **Chat**, **Human in the loop**, **Notifications**, **Setup**, **Admin** and **Api Keys/MCP**. If the side menu is collapsed, open it with the menu button (three lines) at the top left.
3. Click **Setup** (address `http://localhost:12999/ui/admin-setup`). The page **Choose a setup section** shows the setup groups as tabs: *Platform*, *AI Models, agents & interoperability*, *Security*, *Enterprise integrations*, *Knowledge & chat*, *External search*. Each tab shows how many of its sections are already completed (for example *5/11*).
4. Open the tab **Enterprise integrations** ("Filesystems and enterprise systems whose contents can be indexed"). A green tick marks the sections that already have at least one system configured; the pencil icon marks those still to do.
5. Click the section **Google Drive/Workspaces integration** ("Configure Gebo.ai to access your Google cloud Drive/Workspaces team data"). The page shows the breadcrumb *Setup home > Google Drive/Workspaces integration*, the link **Back to setup home page** and the panel **Setup company Google Drive/Workspaces systems** with the button **+ Google Drive** and the table of the systems already configured.

> **Note:** If the section **Google Drive/Workspaces integration** is missing from the tab, the module of this integration is not installed in your Gebo.ai edition or deployment: ask whoever installed Gebo.ai.

### B.2 Create the Google Drive system

Click **+ Google Drive**. The dialog **Create Google Drive/Workspace connection** opens, with the buttons **Create** (enabled when every required field is filled and the JSON is valid) and **Cancel**.

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for this system, for example `Company Google Workspace drives` (max 120 characters). Help: "Enter the description of the Google Drive system." |
| **Google user to impersonate** | yes | The Workspace user of A.7, for example `gebo-reader@your-company.com`. Help: "The user that will be impersonated by the provided credentials". |
| **Google credentials json content** | yes | Open the JSON key file of A.5 in a text editor, select **all** of it, from the first `{` to the last `}`, and paste it. The field must contain valid JSON. Help: "Create Google Credentials with your workspace/team drives access in the Google Console Cloud and paste here the downloaded json file content (https://console.cloud.google.com/)". |

> **Tip:** Copy the JSON with a plain text editor (Notepad, VS Code...), not with a word processor: "smart" quotes or a partial copy make the JSON invalid and the **Create** button stays disabled.

### B.3 Click Create: the connection test

When you click **Create**, Gebo.ai stores the credential as an encrypted **identity** (a secret: only its code is written on the system record), then **tests the connection** to Google: Gebo.ai obtains a token for the impersonated user and lists the user's shared drives. If the test fails the dialog stays open, shows the error and nothing is saved; fix the values and click **Create** again. If the test passes the dialog closes and the system appears in the table with its generated **Config code**.

> **Tip:** Every later **Save** of the system re-runs the same connectivity test. When a save is refused, read the message: the system is not saved precisely because the credential or the address does not work any more.

The identity is stored with the description *Google drive account*. The errors the test can show (the message also contains the Google error text, see D.1):

| Message | Meaning | Usual cause |
| --- | --- | --- |
| **Invalid credentials accessing google cloud services** | Google refused to give a token. | delegation not authorized or missing a scope (A.6), wrong user to impersonate, key deleted or disabled, wrong JSON file, wrong server clock |
| **Credentials allocated but unable to accessing google drives** | A token was obtained but the Drive API refused the call. | Google Drive API not enabled in the project of the key (A.3), Drive access disabled for the domain |
| There are no credentials for google drive / Missing configuration | No identity is attached to the system. | empty or removed identity |

> **Warning:** The test passes even when the impersonated user is a member of **no** shared drive. In that case the tree of Part C is empty: add the user to the shared drives (A.7).

### B.4 Edit the system, rotate the key

In the systems table **Edit system** opens **Editing google drive integration**, with the buttons **Save**, **Cancel** and **Delete**, and the tabs **General settings** and **Security settings** (nothing to set there). The fields are **Description**, **Unique Code** (read-only) and **Identity used** (the stored Google identities, "Select an identity", with an action to create a new one). **Save** re-runs the connection test before saving.

A new identity has the fields **Description**, **Unique Code** (generated), **Identity type** (fixed to the Google JSON type), **Google user to impersonate** and **Google credentials file content** ("Copy here the file content of Google api credentials file downloaded from the google cloud api console (https://console.cloud.google.com/)"); click **Insert** to store it.

#### Rotate the key or change the user

1. In the Cloud console create a new JSON key (A.5).
2. In Gebo.ai, Setup > Google Drive/Workspaces integration > **Edit system** > *Identity used*: create a new identity with the same **Google user to impersonate** (or a new one) and the new JSON content, then select it.
3. Click **Save**: the connection test runs with the new key. The data sources keep working: they refer to the system, not to the key.
4. In the Cloud console disable, then delete, the old key.

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* contents of a configured system are read, *how often* they are re-checked and *who* can read them in Gebo.ai. This part creates a Google Drive data source and publishes it, so that its contents are converted, indexed and available to the chat.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the dialog **Editing a Knowledge base**, tab **General infos**, type the **Description** (for example "Company knowledge base"). Leave **Used embedding models** empty to use the system default embedding model. The tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**. In **Editing a project or item** type the **Description** (for example "Support and service desk") and click **Save**. The project appears under the knowledge base.

### C.2 Add the Google Drive data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+google drive**. The menu lists one entry per kind of source installed (upload files, file systems, the enterprise systems, MCP servers...).
3. The editor **Sharing google drive contents** opens with the project already filled in.

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete**, and the tabs **Settings**, **Security access settings** and **Logs** (enabled after the first save). Tab **Settings**:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **Google drive configuration** | yes | The system created in Part B ("Select a google drive configuration"; help "Already configured google drive system reference."). It cannot be changed after the first save. |
| **Selected file or folder** | yes | What to share, chosen in the tree selector below: whole shared drives, folders or single files (help "Shared google drive spaces and pages contents"). It cannot be changed after the first save. |
| **Folders and subfolders organization criteria** | no | A few sentences telling the AI how these contents are organized (what a folder, project or space means, naming conventions). The model reads it when it searches: good criteria give better answers. |
| **Contents updates checks schedule** | no | When Gebo.ai re-reads the source to pick up new, changed and deleted contents. Default: "Not scheduled: this source is re-read only when it is published by hand". See C.4. |
| **Open zip files** | no | Tick it to read the documents inside zip archives: each file of the archive becomes a document under the archive. Damaged archives, or archives over 4 GB, stay one document. |
| **Contains personal data** | no | Tick it when the contents hold personal data (GDPR/NIS2). Data flows starting from this source are then marked as carrying personal data in the compliance register (Admin > Compliance). |

Example of organization criteria: "The shared drive HR holds the company policies, one folder per year; the shared drive Sales holds offers and contracts, one folder per customer."

#### Choose the contents in the tree

Click the edit icon (pencil) of **Selected file or folder**. The dialog **Choose elements** opens and browses Google Drive **live**, with the credential of the system you chose: you see exactly what that account can see.

- **Refresh** reloads the tree from the remote system.
- **Selected elements** lists what you ticked so far; the x on an element removes it.
- **Filter the loaded elements** filters the nodes already loaded (it does not search the remote system: expand the branches first).
- Expand a node with its arrow and tick the elements to share. Ticking a container (a folder, a space, a project) shares everything inside it, including what will be added later.
- Click **OK** to copy the selection into the form, **Cancel** to discard it.

```
<Shared drive>        one root per shared drive the impersonated user is a member of
 +-- <Folder>
 |    +-- <Sub-folder>
 |    +-- <file.pdf>
 +-- <file.docx>
```

- The roots are the shared drives of the impersonated user. **My Drive** is never listed.
- If the tree has no roots, the user is a member of no shared drive (A.7), or the contents are in My Drive.
- Ticking a shared drive or a folder shares everything inside it, sub-folders included, and the files added later.

#### What becomes a document

- One document per file of the selected drives and folders (PDF, Word, Excel, PowerPoint, text, images... read by the document readers); zip files are opened only when **Open zip files** is ticked.
- Files in the Drive trash are skipped.
- Native Google Docs, Sheets and Slides may be missing (see the Overview): check them after the first publication.
- At each new publication only the changed files are read again; a file deleted in Google Drive is removed from the knowledge base.

### C.4 Keep the contents up to date (schedule)

By default a data source is read only when you publish it by hand. To re-check it automatically click **Edit schedule** next to *Contents updates checks schedule*. The dialog **When should this source be re-checked?** offers the presets **Never**, **Every hour**, **Nightly**, **Twice a day**, **Working days** and **Once a week**; **Add a rule** combines several rules, and *The week at a glance* shows when the checks will run. Click **Confirm**.

- Hourly, daily and weekly times are resolved in the **time zone of the Gebo.ai server**, shown under the week view (for example *Europe/Rome*).
- A scheduled check reads only what changed: unchanged contents are skipped, changed ones are re-indexed, contents deleted at the source are removed from the knowledge base.
- Choose the frequency with the load on Google Drive in mind: big sources are better checked at night.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source. The fieldset **Who can read its contents** decides which Gebo.ai users and groups see the documents of this source in their chats.

- **As the parent**: the data source follows the list of its project and changes when the project list changes. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name* and click **Add to the list**; tick **Read** for each entry. With an empty list only the administrators reach the data source.
- The list is applied to the folders and documents **when the source is published**; a later change reaches the documents already indexed at the next publication.

> **Security:** Google Drive sharing permissions are **not** copied into Gebo.ai: Gebo.ai reads everything the impersonated user can open in the selected shared drives, and this list is the only thing that decides who reads those documents in Gebo.ai.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears at once under the project in the knowledge base tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!** ("Saves and let these contents be available in knowledge base for LLMs"). A publication job starts: Gebo.ai reads the selected contents, converts them to text, splits them into chunks and indexes them for semantic and full-text search.
3. The **Publishing log** window follows the job: *Published content configuration*, *Start date/time*, *End date/time* and *Status*. The tab **Processes stats** shows, for each phase (Analyzing documents list, Documents tokenization, Semantic indexing...), the received, processed, error, discarded and deleted documents; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. A status *Not processed completely* or error counts above zero mean that some contents could not be read: open **Publication log** and see Part D.
5. Close the log and expand the data source in the tree: the indexed contents are listed under it.

> **Note:** The screenshots of this section come from an earlier release with a horizontal top menu instead of the side menu; the windows and their contents are unchanged. The tab **Logs** of the data source keeps the history of its ingestion jobs.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**. The default chat profile searches every knowledge base you can access; a chat profile limited to some knowledge bases is configured in *Admin > Rag chat profiles*.
2. Ask a question whose answer is only in the Google Drive contents you published, for example: "What does the travel policy say about hotel costs?" for a policy document stored in the HR shared drive.
3. The answer quotes the contents and cites them. Under the answer, **Found docs** lists the documents used (open them with their link) and **AI Called functions** lists the search tools the AI used.

> **Note:** Google Drive has no live search in the chat: the AI uses only the contents published in the knowledge bases. A file added to the shared drive becomes available after the next publication, by hand or scheduled (C.4).

### C.8 Change or remove the data source

- Open the data source from the tree to change its description, criteria, schedule or access list, then **Save** (and **Publish!** to apply an access-list change to the documents already indexed).
- The system and the selected contents cannot be changed after the first save: to share different contents create another data source.
- **Delete** removes the data source together with its documents, their vectors and its ingestion records. The contents in the remote system are never touched: Gebo.ai only reads.

## Part D. Troubleshooting

### D.1 Google Drive-specific problems

#### Symptoms and messages

| Symptom | Cause | Fix |
| --- | --- | --- |
| **Create** stays disabled although every field is filled | The **Google credentials json content** is not valid JSON: partial copy, "smart" quotes, extra text. | Paste the whole file content unchanged, from a plain text editor. |
| "Invalid credentials accessing google cloud services" on Create or Save | Google refused the token. The Google error inside the message tells why. | Look up the Google error in the table *Google token errors* below. |
| "Invalid credentials ..." with an OAuth client file | The pasted JSON is an OAuth client file (`client_secret_...json`, `"installed"` or `"web"` at the top), not a service account key. | Create a service account key (A.4, A.5): its JSON starts with `"type": "service_account"`. |
| "Credentials allocated but unable to accessing google drives" with "Google Drive API has not been used in project ... before or it is disabled" | The Drive API is not enabled in the project of the key. | Enable it in the project named by `project_id` in the JSON (A.3), wait a minute, try again. |
| "Credentials allocated but unable to accessing google drives" with "The domain administrators have disabled Drive apps" | A Workspace policy blocks Drive access by apps (`domainPolicy`). | Ask the Workspace administrator to allow the access. |
| The connection test passes but the tree has no roots | The impersonated user is a member of no shared drive, or the contents are in My Drive. | Add the user to the shared drives (A.7); move the contents to a shared drive. |
| "Error accessing google drive" in the tree | Google refused a listing; the Google error is appended. | Read the error and look it up in the tables below. |
| A shared drive disappeared from the tree, or a publication finds nothing | The user was removed from the shared drive. | Add the user again as a member (A.7). |
| Google Docs, Sheets or Slides files are missing from the knowledge base | Native Google formats have no file content to download. | Store Office or PDF versions of these documents in the shared drive, then publish again. |
| Files are listed but their content is not read (errors in the Publication log) | Downloads are restricted for viewers in the shared drive settings. | Lift the restriction, or give the user a higher role (A.7). |
| Folders of a shared drive look empty in the tree, or a folder or file selected inside a shared drive fails with "File not found" (404) | Reading items inside shared drives may not work in every case in this version: an open point being verified. | Select the whole shared drive as content; if the problem remains, send the Publication log message to whoever supports your Gebo.ai installation. |
| "Cannot access google drive" or "Cannot access google drive service" in the Publication log | Credential or download failure during the publication: key deleted, delegation removed, user removed. | Run the test of A.8; fix the cause (tables below); publish again. |
| The **Identity used** list shows several identities with the same description | Each refused **Create** may leave its stored identity behind. | Select the latest; unused identities can be deleted by an administrator. |
| 403 "User Rate Limit Exceeded" or "Rate Limit Exceeded" during big publications | Drive API quota: 325,000 quota units per minute per user and project (a listing costs 100 units, a download 200); 1,000,000 per minute per project. | Schedule the publications at night, publish fewer sources at once, or ask Google for a higher quota. |
| 403 "Daily Limit Exceeded" | The project owner set a quota cap. | Remove or raise the cap in the Cloud console. |
| 5xx "Backend error" | Temporary Google error. | Publish again. |

#### Google token errors (inside the Gebo.ai message)

These errors come from Google when Gebo.ai asks for a token (JWT error codes (https://developers.google.com/identity/protocols/oauth2/service-account)):

| Error | Meaning | Fix |
| --- | --- | --- |
| `unauthorized_client`: "Unauthorized client or scope in request." | The service account is not authorized for domain-wide delegation in the user's domain. | Do A.6; wait for the propagation (minutes, up to 24 hours). |
| `unauthorized_client`: "Client is unauthorized to retrieve access tokens using this method, or client not authorized for any of the scopes requested." | The delegation was registered with the service account **e-mail** instead of the numeric Client ID. | Delete the row in *Manage Domain Wide Delegation* and add it again with the numeric Client ID. |
| `access_denied` | One of the two scopes is not authorized. | Authorize **both** `drive.readonly` and `drive.metadata.readonly` (A.6). |
| `admin_policy_enforced` | A Workspace policy blocks these scopes for the user. | In the Admin console allow the app and its scopes (API controls, app access control). |
| `invalid_grant`: "Not a valid email" / "Invalid email or User ID" | The user to impersonate does not exist. | Fix **Google user to impersonate** (a user, not a group). |
| `invalid_grant`: "Invalid JWT: Token must be a short-lived token (60 minutes) and in a reasonable timeframe." | The clock of the Gebo.ai server is wrong. | Synchronize the server or container time (NTP). |
| `invalid_grant`: "Invalid JWT Signature." | Key deleted, disabled or expired, or a wrong file. | Create a new key (A.5) and update the identity (B.4). |
| `invalid_client` / `deleted_client` | The service account is misconfigured or deleted ("Deleted clients can be restored within 30 days"). | Restore or recreate the service account and its key. |

#### Drive API errors

These errors come from the Drive API once the token is obtained (Resolve errors (https://developers.google.com/workspace/drive/api/guides/handle-errors), Usage limits (https://developers.google.com/workspace/drive/api/guides/limits)):

| HTTP and reason | Message | Cause and fix |
| --- | --- | --- |
| 401 `authError` | "Invalid Credentials" | Token invalid or scopes not authorized: check A.6. |
| 403 `accessNotConfigured` | "Google Drive API has not been used in project ... before or it is disabled." | Enable the API in the project of the key (A.3). |
| 403 `domainPolicy` | "The domain administrators have disabled Drive apps." | Ask the Workspace administrator to allow the access. |
| 403 `userRateLimitExceeded` / `rateLimitExceeded`, 429 | "User Rate Limit Exceeded" / "Rate Limit Exceeded" | Quota reached: publish later or fewer sources at once. |
| 404 `notFound` | "File not found: ..." | The file was deleted, or the user cannot open it any more. |

### D.2 Network, certificates and general problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Unknown host" / the host cannot be resolved | The Gebo.ai server cannot resolve the name (`localhost` from inside Docker, a name only in your PC's hosts file or VPN). | Use a DNS name the server resolves, the container name on a shared Docker network, or `host.docker.internal` for a service on the Docker host. Test from the server (D.3). |
| "Cannot connect" / connection refused / timeout | Wrong port, firewall, Google down, an outbound proxy is required. | Test the address with curl from the Gebo.ai server or container (D.3). For a corporate proxy start Gebo.ai with `-Dhttps.proxyHost=proxy.your-company.com -Dhttps.proxyPort=3128 -Dhttp.nonProxyHosts="localhost\|*.internal"` in `JAVA_TOOL_OPTIONS`. |
| TLS error: "PKIX path building failed" / "unable to find valid certification path" | Google uses a self-signed certificate or one signed by an internal certificate authority that the Java runtime of Gebo.ai does not trust. | Import the CA certificate into a truststore and start Gebo.ai with `-Djavax.net.ssl.trustStore=/certs/truststore.p12 -Djavax.net.ssl.trustStorePassword=...` (see D.4). Never disable certificate checks. |
| TLS error: "No subject alternative names matching ..." | The certificate does not contain the host name typed in Gebo.ai. | Use the host name written in the certificate, or have the certificate reissued with that name. |
| The save of the system is refused although nothing changed | Every save re-tests the connection: the credential expired or was revoked, or the remote system is unreachable now. | Read the message, renew the credential (Part A), update the identity, save again. |
| Publication status *Not processed completely*, error counts above zero | Some contents could not be read (permissions removed, files too big or damaged, remote errors). | Open the tab **Publication log** of the Publishing log window (or the tab **Logs** of the data source) and read the messages; fix the cause and publish again. Contents already indexed are not deleted by a read failure. |
| The chat does not find the contents | The source was saved but not published; the publication is still running; the chat profile does not include the knowledge base; the user is not in the access list. | Check the Publishing log status, the chat profile (Admin > Rag chat profiles) and the Security access settings of the data source (C.5). |

> **Note:** Gebo.ai calls only `https://oauth2.googleapis.com` and `https://www.googleapis.com` for Google Drive. A corporate proxy that inspects TLS must have its certificate authority trusted by Gebo.ai (D.4).

### D.3 Test from the Gebo.ai server

Most connection problems are network problems of the **server**, not of your browser. Run the tests from the machine or container where Gebo.ai runs, so that DNS, proxy and certificates are the same Gebo.ai uses. With the Docker installation:

```
# open a shell in the Gebo.ai container (local Docker installation)
docker exec -it gebo-monolith-gebo.ai-1 sh
# then, inside the container:
curl -sv https://www.googleapis.com/drive/v3/drives
# if curl is missing in the image, use a curl container on the same Docker network:
docker run --rm --network <gebo-network> curlimages/curl:latest \
  -sv https://www.googleapis.com/drive/v3/drives
```

- An HTTP status (200, 401, 403, 404...) means that network and TLS work: the problem is the credential, the permissions or the address path.
- No HTTP status ("Could not resolve host", "Connection refused", "timed out", "SSL certificate problem") means DNS, port, firewall, proxy or certificate.
- Use `-k` only to confirm that a problem is the certificate, never as a fix: Gebo.ai always checks certificates.

Reading the result: without a token Google answers **401** with a JSON error: that proves that DNS, network, proxy and certificates of the Gebo.ai server are fine, and the problem is the key, the delegation or the user (run the script of A.8). No HTTP answer means DNS, firewall, proxy or certificate.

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
- More detail: raise the log level of the `ai.gebo.googledrive` package to DEBUG (Spring Boot property `logging.level.ai.gebo.googledrive=DEBUG`, for example as the environment variable `LOGGING_LEVEL_AI_GEBO_GOOGLEDRIVE=DEBUG`). Credentials are never written to the logs.
- The tab **Logs** of the data source and the **Publication log** of each publication keep the per-content messages.

## URL references

Every address of Google used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of Google

| Page | Address | How to get there |
| --- | --- | --- |
| Google Cloud console (sign-in) | https://console.cloud.google.com/ | sign in with an account of your Workspace organization (A.2) |
| Create a project (A.2) | https://console.cloud.google.com/projectcreate | project picker in the top bar > **New project** |
| API Library, Google Workspace APIs (A.3) | https://console.cloud.google.com/apis/library/browse?filter=category:gsuite | Navigation menu > **APIs & Services** > **Library** |
| Google Drive API in the API Library (A.3) | https://console.cloud.google.com/apis/library/drive.googleapis.com<br>address of the console: not given in the Google documentation | **APIs & Services** > **Library** > search **Google Drive API** |
| Enable the Google Drive API (A.3) | https://console.cloud.google.com/apis/enableflow;apiid=drive.googleapis.com | the **Enable** button of the Google Drive API page |
| Google Drive API quotas (D.1) | https://console.cloud.google.com/apis/api/drive.googleapis.com/quotas | **APIs & Services** > **Enabled APIs & services** > **Google Drive API** > **Quotas & System Limits** |
| Service accounts (A.4, A.5, A.6) | https://console.cloud.google.com/iam-admin/serviceaccounts | Navigation menu > **IAM & Admin** > **Service Accounts** |
| Create a service account (A.4) | https://console.cloud.google.com/iam-admin/serviceaccounts/create<br>address of the console: not given in the Google documentation | **Service Accounts** > **Create service account** |
| Keys of a service account (A.5, A.9) | `https://console.cloud.google.com/iam-admin/serviceaccounts/details/<unique-id>/keys?project=<project-id>`<br>address of the console: not given in the Google documentation | **Service Accounts** > the service account > tab **Keys** |
| Advanced settings, domain-wide delegation Client ID (A.6) | `https://console.cloud.google.com/iam-admin/serviceaccounts/details/<unique-id>?project=<project-id>`<br>address of the console: not given in the Google documentation | **Service Accounts** > the service account > **Advanced settings** |
| Organization policies (key creation policy, A.5) | https://console.cloud.google.com/iam-admin/orgpolicies<br>address of the console: not given in the Google documentation | Navigation menu > **IAM & Admin** > **Organization policies** |
| Google Admin console (sign-in) | https://admin.google.com/ | sign in as a super administrator (A.6) |
| API controls (A.6, D.1) | https://admin.google.com/ac/owl | Menu > **Security** > **Access and data control** > **API controls** |
| Manage Domain Wide Delegation (A.6, A.9) | https://admin.google.com/ac/owl/domainwidedelegation | **API controls** > **Manage Domain Wide Delegation** |
| Google Drive (A.7) | https://drive.google.com/ | sign in as a Manager of the shared drive |
| Shared drives (A.7) | https://drive.google.com/drive/shared-drives<br>address of Google Drive: not given in the Google documentation | Google Drive > **Shared drives** in the left menu |
| A folder of a shared drive | `https://drive.google.com/drive/folders/<folder-id>` | open the folder in Google Drive: the ID is the last part of the address |
| OAuth scope typed in A.6: drive.readonly | https://www.googleapis.com/auth/drive.readonly | a scope name, not a page |
| OAuth scope typed in A.6: drive.metadata.readonly | https://www.googleapis.com/auth/drive.metadata.readonly | a scope name, not a page |
| Token endpoint (used by Gebo.ai) | https://oauth2.googleapis.com/token | `token_uri` of the JSON key; outbound HTTPS needed |
| Authorization endpoint in the JSON key | https://accounts.google.com/o/oauth2/auth<br>not called by Gebo.ai | `auth_uri` of the JSON key |
| Drive API: list the shared drives (A.8, D.3; Gebo.ai test and tree roots) | https://www.googleapis.com/drive/v3/drives?pageSize=100 | test script of A.8; curl of D.3 without `?pageSize=100` |
| Drive API: list the files of a shared drive (Gebo.ai tree and publication) | `https://www.googleapis.com/drive/v3/files?corpora=drive&driveId=<drive-id>&includeItemsFromAllDrives=true&supportsAllDrives=true&q='<drive-id>'+in+parents+and+trashed=false` | called by Gebo.ai; parameters as in *Implement shared drive support* |
| Drive API: download a file (Gebo.ai publication) | `https://www.googleapis.com/drive/v3/files/<file-id>?alt=media` | called by Gebo.ai |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Create a Google Cloud project | https://developers.google.com/workspace/guides/create-project | projects (A.2) |
| Enable Google Workspace APIs | https://developers.google.com/workspace/guides/enable-apis | enabling the Google Drive API (A.3) |
| Create access credentials | https://developers.google.com/workspace/guides/create-credentials | service account, Client ID, domain-wide delegation (A.4, A.6) |
| Create and delete service account keys | https://docs.cloud.google.com/iam/docs/keys-create-delete | JSON keys, key creation policy, expiry (A.5, A.9) |
| Control API access with domain-wide delegation | https://knowledge.workspace.google.com/admin/apps/control-api-access-with-domain-wide-delegation?hl=en | Admin console steps (A.6, A.9) |
| Using OAuth 2.0 for Server to Server Applications | https://developers.google.com/identity/protocols/oauth2/service-account | the token flow and its error codes (A.6, D.1); picture of the server-to-server flow (Overview) |
| Choose Google Drive API scopes | https://developers.google.com/workspace/drive/api/guides/api-specific-auth | the two scopes and their descriptions (A.6) |
| Create a shared drive | https://support.google.com/a/users/answer/9310249?hl=en | shared drives, members, roles; work or school accounts only (A.7) |
| Download and export files | https://developers.google.com/workspace/drive/api/guides/manage-downloads | downloads, Google formats, download restrictions |
| Implement shared drive support | https://developers.google.com/workspace/drive/api/guides/enable-shareddrives | listing parameters for shared drives |
| Method: drives.list | https://developers.google.com/workspace/drive/api/reference/rest/v3/drives/list | the shared drives listing (A.8) |
| Resolve errors | https://developers.google.com/workspace/drive/api/guides/handle-errors | Drive API errors (D.1) |
| Usage limits | https://developers.google.com/workspace/drive/api/guides/limits | Drive API quotas (D.1) |
| Google Groups: issue with enabling the Drive API | https://groups.google.com/g/google-apps-manager/c/mbkc_6-uZkM | the "API has not been used in project" message (D.1) |
| Google Issue Tracker 203192637 | https://issuetracker.google.com/issues/203192637 | the "API has not been used in project" message (D.1) |
| google-auth: google.oauth2.service_account module | https://googleapis.dev/python/google-auth/latest/reference/google.oauth2.service_account.html | the library of the test in A.8 |
