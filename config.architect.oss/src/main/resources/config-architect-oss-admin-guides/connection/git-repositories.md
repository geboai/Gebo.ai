# Gebo.ai: Git repositories connection guide

Index the files of a branch of any Git repository (GitLab, Bitbucket, Azure DevOps, Gitea, Forgejo, self-hosted Git) in Gebo.ai knowledge bases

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

In this guide Part B is a little different from the other connection guides: Git repositories need no system to be created in the Setup area, so Part B only stores the credential (the *identity*) that the data source will use.

## Overview

A Git repository data source downloads one branch of one Git repository to the Gebo.ai server and indexes its files in a knowledge base: documentation in Markdown, PDF or Office files, source code, configuration. Once published, the chat answers questions with these files and cites them. Gebo.ai only reads: it never pushes anything to the repository.

| Item | Details |
| --- | --- |
| Git hosting services | GitLab (gitlab.com and self-managed), Bitbucket Cloud and Bitbucket Data Center, Azure DevOps Services and Server, Gitea, Forgejo, and any Git server reachable over HTTPS (smart HTTP) or SSH. GitHub repositories work too (A.7). |
| What Gebo.ai reads | Every file of **one branch** of **one repository**, as it is in the **last commit** of that branch (everything except the `.git` folder). |
| What it does not read | Commit history, other branches, tags; issues, merge or pull requests, wikis and pipelines of the hosting service; the contents of **Git LFS** files (pointer files are indexed instead); **submodules** (their folders stay empty). |
| Credential | One of: a **token** sent over HTTPS (recommended), an **SSH key** (for example a read-only deploy key), a **user name and password**, or none for a **public** repository. |
| Where it is configured | Only in the data source (Part C). There is no Git section in the Setup area: Gebo.ai comes with a ready Git system, **Git/Bitbucket/GitHub contents handler**. |
| Live search in the chat | None: the chat uses the indexed files only. |

> **Tip:** For GitHub repositories prefer the dedicated GitHub integration (Setup > GitHub integration, data source **+github**): it also reads issues, pull requests, discussions, releases, Actions logs and Projects, and offers live search. Use a Git repository data source for GitHub only when you need the files of a branch other than the default one.

> **Security:** Gebo.ai reads what the credential can read. Use a **read-only** credential limited to the repository you share: a deploy token, a deploy or access key, a repository or project access token. Never use a token that can write, or the password of a person.

#### Before you start

- The **clone address** of the repository, copied from the hosting service's **Clone** (or **Code**) button: HTTPS (`https://git.your-company.com/group/repo.git`) or SSH (`ssh://git@git.your-company.com/group/repo.git`, `git@git.your-company.com:group/repo.git`).
- The **branch** to index (for example `main`).
- Permission to create a credential for the repository (Part A): often a maintainer or administrator role.
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).
- Network access from the Gebo.ai server to the Git server: HTTPS (port 443) or SSH (port 22, or the port of your server: 7999 for Bitbucket Data Center, often 222 for Gitea in Docker).
- Disk space on the Gebo.ai server: the branch is downloaded there before being indexed.

## Part A. In the Git hosting service: create the credential

### A.1 Choose the credential

| Credential | Address to use | When |
| --- | --- | --- |
| **Token** over HTTPS (personal, project, repository, deploy or access token) | `https://...` | Recommended. Works through HTTP proxies. Choose a read-only token limited to the repository. |
| **SSH key** (deploy key, access key or user key) | `ssh://...` or `git@host:...` | When HTTPS is not available, or your policy prefers keys. Does not go through HTTP proxies. |
| **User name and password** | `https://...` | Only for servers that still accept passwords over HTTPS. Most hosting services refuse account passwords for Git (GitLab with two-factor authentication, Bitbucket Cloud, GitHub). |
| None (**public** repository) | `https://...` | Public repositories that anyone can clone without signing in. |

> **Important:** The identity type must match the address: a **token** or **user name and password** works only with an `https://` address, an **SSH key** only with an `ssh://` or `git@host:` address. With the wrong combination no credential is sent and the server simply refuses the connection.

### A.2 The user name that goes with each token

Over HTTPS Git always sends a user name and a password; with a token, the token is the password. Each service expects a different user name. Note the one in the second column: you type it in the **User** field of the Gebo.ai identity (B.3).

| Service and credential | User name to type | Password / Token |
| --- | --- | --- |
| GitLab personal, project or group access token | any non-empty text (GitLab does not check it), for example `oauth2` | the token (`glpat-...`) |
| GitLab deploy token | **the deploy token's own user name** (`gitlab+deploy-token-<n>` or the one you chose) | the deploy token (`gldt-...`) |
| Bitbucket Cloud API token (with scopes) | your Bitbucket **user name** (case sensitive, as on your account Settings page) or `x-bitbucket-api-token-auth`. Not your e-mail. | the API token |
| Bitbucket Cloud repository, project or workspace access token | `x-token-auth` | the access token |
| Bitbucket Data Center personal HTTP access token | your Bitbucket user name | the token |
| Bitbucket Data Center project or repository HTTP access token | `x-token-auth` | the token |
| Azure DevOps personal access token | any non-empty text, for example `gebo` | the token |
| Gitea or Forgejo access token | your user name | the token |
| GitHub personal access token | `x-access-token` | the token |

Sources: GitLab personal access tokens (https://docs.gitlab.com/user/profile/personal_access_tokens/), GitLab deploy tokens (https://docs.gitlab.com/user/project/deploy_tokens/), Bitbucket API tokens (https://support.atlassian.com/bitbucket-cloud/docs/using-api-tokens/), Bitbucket access tokens (https://support.atlassian.com/bitbucket-cloud/docs/using-access-tokens/), Bitbucket Data Center HTTP access tokens (https://confluence.atlassian.com/bitbucketserver/http-access-tokens-939515499.html), Azure Repos authentication (https://learn.microsoft.com/en-us/azure/devops/repos/git/auth-overview?view=azure-devops), Forgejo first repository (https://forgejo.org/docs/latest/user/first-repository/).

### A.3 GitLab (gitlab.com and self-managed)

#### Personal access token

1. Sign in with the account Gebo.ai will use. Avatar (upper right) > **Edit profile** > left sidebar **Access** > **Personal access tokens** (gitlab.com: `https://gitlab.com/-/user_settings/personal_access_tokens`; self-managed: the same path on your server).
2. Click **Generate token** > **Legacy token**. Type a **Token name** (for example `Gebo.ai`) and an **Expiration date**. A blank date means 365 days, the default maximum.
3. Tick only the scope **read_repository** ("Grants read access (pull) to repositories").
4. Click **Generate token** and copy it at once: "you cannot view it again after you leave or refresh".

On recent GitLab versions you can also create a **Fine-grained token** from **Generate token**: to clone, choose the resource **Code**, permission **Download**, boundary **Project**. A personal token reads every project the account can see: for a single repository prefer the tokens below.

#### Project or group access token, deploy token

| Token | Where | What to choose |
| --- | --- | --- |
| **Project access token** | project > **Settings** > **Access tokens** > **Add new token** > **Create project access token**. Maintainer or Owner role; on gitlab.com Premium or Ultimate. | role **Reporter**, scope **read_repository**, an expiry. GitLab e-mails before expiry (60, 30 and 7 days). |
| **Group access token** | group > **Settings** > **Access tokens** > **Add new token** > **Create group access token**. Owner role. | scope **read_repository**: reads all the repositories of the group. |
| **Deploy token** | project or group > **Settings** > **Repository** > expand **Deploy tokens** > **Add token** > **Create deploy token**. | scope **read_repository**. Save **both** the user name and the token: the user name is required in Gebo.ai. Deploy tokens do not expire by default. |

#### Deploy key (SSH, read-only)

Generate a key pair (A.8), then project > **Settings** > **Repository** > expand **Deploy keys** > **Add new key**: paste the **public** key, give a title, and leave **Grant write permissions to this key** unticked. A deploy key is rejected when it expires or its owner is blocked.

#### Copy the clone address

1. Open the project and click **Code** (older versions: **Clone**). Copy **Clone with HTTPS** for a token, **Clone with SSH** for a key.
2. If port 22 is blocked on your network, gitlab.com also accepts SSH on port 443: `ssh://git@altssh.gitlab.com:443/<group>/<project>.git`.

### A.4 Bitbucket Cloud

> **Warning:** Bitbucket Cloud **app passwords** no longer work: they reached their end of life on 28 July 2026. Git operations with an app password fail with "App passwords are deprecated and must be replaced with API tokens". Use an API token or an access token.

#### API token with scopes (tied to your account)

1. Profile icon (top right) > **Account settings** > **Security** tab > **Create and manage API tokens** (direct address `https://id.atlassian.com/manage-profile/security/api-tokens`).
2. Click **Create API token with scopes**, type a name and an expiry (1 to 365 days), click **Next**, choose **Bitbucket** as the app and click **Next**.
3. Select the scope **read:repository:bitbucket** (enough to clone), click **Next**, review and click **Create**. Copy the token: "The token is only displayed once and can't be retrieved later".
4. In Gebo.ai the user name is your Bitbucket **user name** (case sensitive, as on your account Settings page) or `x-bitbucket-api-token-auth`. "Make sure you are not using the API token name or your email address as the username."

#### Repository, project or workspace access token (not tied to a person)

Repository > **...** next to the repository name > **Settings** > **Security** > **Access tokens** > **Create access token**: name, expiry, permission **Repositories: Read**, then **Create** and copy the token (shown once). Project and workspace tokens are created the same way from the project or workspace settings (Premium plan). The user name in Gebo.ai is `x-token-auth`.

#### Access key (SSH, read-only)

Repository > **Repository settings** > **Security** > **Access keys** > **Add key**: give a label and paste the **public** key (A.8), then **Add SSH key**. Access keys are read-only. If port 22 is blocked use `ssh://git@altssh.bitbucket.org:443/<workspace>/<repository>/`.

Clone address: repository > **Clone** > choose HTTPS or SSH and copy it, for example `https://bitbucket.org/your-workspace/docs.git`. Leave out any `user@` part, Gebo.ai sends the user name of the identity.

### A.5 Bitbucket Data Center

1. Personal token: profile picture > **Manage account** > **HTTP access tokens** > **Create token**. Project or repository token (Data Center license, project or repository administrator): **Project settings** or **Repository settings** > **HTTP access tokens** > **Create token**.
2. Choose **Project read** and **Repository read**: the form confirms "Pull and clone repositories". Choose an expiry if your policy requires one (it cannot be edited later), click **Create** and copy the token.
3. User name in Gebo.ai: your user name for a personal token, `x-token-auth` for a project or repository token.

SSH: project or repository **Settings** > **Access keys** > **Add key**, paste the public key and choose the permission **Read** ("git pull or git clone").

Address forms: HTTPS `https://bitbucket.your-company.com/scm/PROJECT/repo.git`; SSH, by default on port 7999, `ssh://git@bitbucket.your-company.com:7999/PROJECT/repo.git`.

### A.6 Azure DevOps (Services and Server)

#### Personal access token

1. Sign in to `https://dev.azure.com/<organization>`. Open **User settings** (the icon at the top right) > **Personal access tokens**.
2. Click **+ New Token** (page `https://dev.azure.com/<organization>/_usersSettings/tokens`).
3. Type a **Name**, choose **one** **Organization** (not all accessible organizations) and the **Expiration (UTC)**, up to one year (your administrators may impose less). Under **Scopes** choose **Custom defined**.
4. Click **Show all scopes** if needed, find **Code** and tick **Read** ("Grants the ability to read source code and metadata about commits, changesets, branches..."). Click **Create**.
5. Copy the token: "The token value doesn't appear again".
- The account must be able to read the repository (in private projects, a member of *Contributors* or with equivalent read permission).
- Microsoft is retiring **global** personal access tokens (valid for all organizations): create the token for one organization.
- In organizations connected to Microsoft Entra, a token not used for 90 days becomes inactive; administrators can restrict token creation or their lifetime.
- Azure DevOps Server: keep IIS Basic Authentication **disabled**, otherwise tokens do not work.

#### Clone address

1. Open the project > **Repos** > **Files** and click **Clone**.
2. Choose **HTTPS** and copy the address, for example `https://dev.azure.com/your-org/YourProject/_git/YourRepo`. Azure Repos addresses have **no** `.git` at the end. The `your-org@` part that the portal adds before `dev.azure.com` is only a user name hint and can stay. Ignore **Generate Git Credentials** if your screen still shows it: it was removed in January 2025.

#### SSH key (RSA only)

Azure DevOps "supports RSA keys and uses RSA-SHA2 signature algorithms": Ed25519 and ECDSA keys are refused. Generate an RSA key (A.8), then **User settings** > **SSH public keys** > **+ New Key**, paste the public key in **Public Key Data** and click **Add**. The organization policy *SSH authentication* must be enabled; SSH keys expire according to the organization policy. The SSH address is `git@ssh.dev.azure.com:v3/<organization>/<project>/<repository>`.

### A.7 Gitea, Forgejo, other Git servers and GitHub

#### Gitea and Forgejo

1. Sign in, then **Settings** > **Applications** (`https://<your-server>/user/settings/applications`).
2. Under **Generate New Token** (Forgejo: **New access token**) type a name, choose the repositories the token reaches (all, public only, or specific repositories, depending on the version) and give **repository** the permission **Read** (`read:repository`). Click **Generate token** and copy it.
3. In Gebo.ai the user name is your Gitea or Forgejo user name, the password is the token.
4. Copy the clone address from the repository page, with the HTTPS / SSH switch and the copy button.

SSH: a user key in **Settings** > **SSH / GPG Keys**, or a deploy key in the repository **Settings** > **Deploy Keys** (read-only unless write access is enabled). Gitea installed with Docker often publishes SSH on port 222: `ssh://git@git.your-company.com:222/owner/repo.git`.

#### Other Git servers and GitHub

- Any Git server works if it speaks **smart HTTP** or SSH. A server that only publishes the repository as static files ("dumb" HTTP) cannot be used: Gebo.ai downloads only the last commit, which such servers do not support.
- GitHub repository with a token: create a fine-grained token with **Contents: Read-only** on the repository (see the GitHub connection guide), use the user name `x-access-token` and the address `https://github.com/<owner>/<repo>.git`.
- GitHub over SSH: the address `git@github.com:<owner>/<repo>.git`; if port 22 is blocked, `ssh://git@ssh.github.com:443/<owner>/<repo>.git`.

### A.8 Create an SSH key pair

Run on any computer with OpenSSH (Linux, macOS, Windows 10 and later). Give the key a **passphrase**: Gebo.ai asks for one (B.3).

```
# Ed25519 (GitLab, Bitbucket and most servers)
ssh-keygen -t ed25519 -C "gebo-readonly" -f gebo_deploy
# RSA (required by Azure DevOps)
ssh-keygen -t rsa -b 4096 -C "gebo-readonly" -f gebo_deploy_rsa
# result: gebo_deploy (private key, stays secret) and gebo_deploy.pub (public key)
```

- Register the **public** key (`.pub`) in the hosting service as a read-only deploy or access key (A.3 to A.7).
- Paste the **private** key and the passphrase only in Gebo.ai (B.3); then delete the private key file from the computer if nobody else needs it.
- Keys in OpenSSH format (`-----BEGIN OPENSSH PRIVATE KEY-----`) and in PEM format are accepted. PuTTY `.ppk` keys are not: in PuTTYgen use **Conversions** > **Export OpenSSH key**.

> **Security:** Gebo.ai does not check the SSH **host key** of the server (there is no known_hosts list to maintain). This is convenient, but it means the identity of the server is not pinned. Where that matters, prefer HTTPS with a token, whose server certificate is always checked.

### A.9 Test the credential before using it

Run these commands from the Gebo.ai server or from a machine on the same network (see D.3). They read only the list of branches: nothing is downloaded.

```
# HTTPS: git asks for the password, paste the token (user name from A.2)
URL=https://<user>@git.your-company.com/group/repo.git
git -c credential.helper= ls-remote --heads "$URL"
# the default branch of the repository
git -c credential.helper= ls-remote --symref "$URL" HEAD
 
# what Gebo.ai does: only the last commit of one branch
git clone --depth 1 --branch main --single-branch <address> test-clone
 
# SSH with the key you will give Gebo.ai
GIT_SSH_COMMAND="ssh -i gebo_deploy -o IdentitiesOnly=yes" git ls-remote --heads <ssh-address>
ssh -i gebo_deploy -T git@gitlab.com          # "Welcome to GitLab, <username>!"
ssh -i gebo_deploy -T git@bitbucket.org       # "authenticated via ssh key"
ssh -i gebo_deploy_rsa -T git@ssh.dev.azure.com   # "Shell access is not supported." = OK
```

- `-c credential.helper=` makes sure a password cached on your computer does not hide the result.
- Avoid typing the token inside the address (`https://user:token@...`): it stays in the shell history and in process lists.
- A list of branches means address, network and credential are correct; note the exact branch name for Part C.

## Part B. In Gebo.ai: the Git system and the identity

### B.1 Nothing to create in the Setup area

Unlike the other integrations, Git repositories have **no section** in Setup > Enterprise integrations. Gebo.ai comes with a ready Git system, **Git/Bitbucket/GitHub contents handler**, which every Git repository data source uses. It is defined in the configuration of the installation and cannot be changed from the web interface (a change attempt answers "The content management system 'DEFAULT_GIT' is declared in this deployment's configuration and cannot be changed from the UI: edit it in application.yml instead").

The credential is not stored on the system either: each data source chooses its own **identity**, or the **public** flag. This part explains how to create that identity; you do it from the data source editor, while filling Part C.

> **Note:** If the **+git repo** entry is missing from the *+Add data source* menu (C.2), the Git module is not installed in your Gebo.ai edition or deployment: ask whoever installed Gebo.ai.

### B.2 Open the Creating identity dialog

1. Open a new Git repository data source as described in C.1 and C.2 (Admin > Knowledge bases & projects > project > **+Add data source** > **+git repo**).
2. Leave **public** unticked. Open the list **Identity used** ("Select the identity to do clone/checkout on the system") and click its first entry, **Create new....**
3. The dialog **Creating identity** opens, with the fields **Description**, **Unique Code** (generated), **Identity type** ("Select the identity type to create for the remote system") and the button **Insert**. **Identity type** offers **Token**, **User name & password** and **SSh key**; the fields below change with the type and all of them are required.
4. Fill the fields as in B.3 and click **Insert**. The identity is stored encrypted and selected in **Identity used**.
- Type a **Description** that says what the identity is for, for example `GitLab docs repository - deploy token`: afterwards Gebo.ai lists identities by description only, the secret is never shown again.
- The list **Identity used** shows only the identities created for Git data sources. An identity created for another integration (for example the GitHub integration) is not offered.
- When only one identity exists it is selected automatically.

### B.3 Fill in the identity

#### Token (HTTPS)

| Field | What to type |
| --- | --- |
| **Identity type** | **Token** |
| **User** | "Enter the user indicated by the token." The **HTTPS user name** of table A.2 for your service: for example `oauth2` (GitLab tokens), `gitlab+deploy-token-12` (GitLab deploy token), `x-token-auth` (Bitbucket access tokens), your user name (Bitbucket API token, Gitea, Forgejo), `gebo` (Azure DevOps), `x-access-token` (GitHub). The field is required. |
| **Token** | "Enter the token." Paste the token. This field has no length limit: use the **Token** type for every token, even long ones. |

Use the address `https://...` in the data source.

#### User name & password (HTTPS)

| Field | What to type |
| --- | --- |
| **Identity type** | **User name & password** |
| **User name** | The account's user name on the Git server. |
| **Password** | Its password (masked, at most **80 characters**). |

> **Warning:** Use this type only with servers that accept a password over HTTPS. Do not paste tokens here: some tokens are longer than 80 characters and would be cut. Accounts with two-factor authentication need a token.

#### SSh key (SSH)

| Field | What to type |
| --- | --- |
| **Identity type** | **SSh key** |
| **E-mail/User name** | "Enter the e-mail or user name associated to the ssh key." For example the comment of the key, `gebo-readonly`. It identifies the key in Gebo.ai; the SSH user name comes from the address (`git@...`). |
| **Key passphrase** | The passphrase of the private key (at most 80 characters). The field is required: generate the key with a passphrase (A.8). |
| **Secret key** | "Open the private key file and copy on this text area." Paste the **whole** private key, from `-----BEGIN ... PRIVATE KEY-----` to `-----END ... PRIVATE KEY-----`. |
| **Public key** | "Open the public key file and copy on this text area." Paste the content of the `.pub` file. |

Use an `ssh://git@host[:port]/path/repo.git` or `git@host:path/repo.git` address in the data source. For a port other than 22, the `ssh://` form is mandatory.

### B.4 Rotate or revoke a credential

1. Create the new token or key in the hosting service (Part A).
2. Open each data source that uses the old identity, choose **Identity used** > **Create new....**, store the new credential and **Save**: the save checks the connection (C.3, What Save checks). Or edit the existing identity in the identities administration.
3. Revoke the old token or remove the old key in the hosting service.

When a token expires or is revoked, the next scheduled publication fails and the documents already indexed stay as they are until the credential is fixed.

### B.5 For operators: declare a Git system in the configuration

Whoever installs Gebo.ai can add Git systems, or give a system a default identity, in `application.yml` (key `ai.gebo.git.config.systems`; secrets under `ai.gebo.secrets.config`). Systems declared there are read-only in the web interface. Example with an SSH key read from environment variables:

```
ai.gebo.secrets.config:
  ssh-key:
    - code: git-deploy-key
      context-code: SYSTEMS
      secret:
        email: ingestion@example.com
        key: ${GIT_SSH_PRIVATE_KEY}
        pub: ${GIT_SSH_PUBLIC_KEY}
        passphrase: ${GIT_SSH_PASSPHRASE}
 
ai.gebo.git.config:
  systems:
    - code: DEFAULT_GIT
      contentManagementSystemType: DEFAULT.GIT.CONTENT.HANDLER
      description: Git/Bitbucket/GitHub contents handler
      publicAccess: false
      defaultIdentityCode: git-deploy-key
```

> **Note:** A data source saved from the web interface is checked with **its own** identity: even with a default identity on the system, choose an identity (or tick **public**) in each data source.

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* contents of a configured system are read, *how often* they are re-checked and *who* can read them in Gebo.ai. This part creates a Git repository data source and publishes it, so that its contents are converted, indexed and available to the chat.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the dialog **Editing a Knowledge base**, tab **General infos**, type the **Description** (for example "Company knowledge base"). Leave **Used embedding models** empty to use the system default embedding model. The tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**. In **Editing a project or item** type the **Description** (for example "Support and service desk") and click **Save**. The project appears under the knowledge base.

### C.2 Add the Git repository data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+git repo**. The menu lists one entry per kind of source installed (upload files, file systems, the enterprise systems, MCP servers...).
3. The editor **Editing git source/documentation repository** opens with the project already filled in.

The entry **+git repo** has the tooltip "add a git repository data source like bitbucket,github or others". One data source reads one branch of one repository: for several repositories or branches add several data sources.

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete** (disabled while the form is incomplete or while a publication of this data source is running), and the tabs **Settings**, **Security access settings** and **Logs** (enabled after the first save). Tab **Settings**, in screen order:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations, for example `Product documentation (GitLab)` (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **Git system** | yes | Keep **Git/Bitbucket/GitHub contents handler** ("Select a git server setting"). It cannot be changed after the first save. |
| **Repository url/address** | yes | "Complete address of the git remote repository (usually starts with http: or https: or ssh:)". Paste the clone address copied in Part A. |
| **Branch** | yes | "Branch name to checkout (normally master, main or develop)". Choose it in the list, which Gebo.ai reads from the repository (see below). |
| **public** | no | "If true the repository access does not require authentication". Tick it for public repositories: **Identity used** is then disabled and not required. |
| **Identity used** | yes, unless public | The identity of Part B. **Create new....** creates one (B.2). |
| **Open zip files** | no | "Enable zip files opening and content extraction": each file of a zip archive in the repository becomes a document under the archive. |
| **Contents updates checks schedule** | no | When Gebo.ai downloads the changes and re-indexes them. Default: "Not scheduled: this source is re-read only when it is published by hand". See C.4. |
| **Contains personal data** | no | Tick it when the repository holds personal data (GDPR/NIS2): data flows starting from this source are marked as carrying personal data in the compliance register (Admin > Compliance). |

#### Recommended order

1. Type the **Description**.
2. Paste the **Repository url/address**.
3. For a public repository tick **public**; otherwise choose (or create) the **Identity used**.
4. Click elsewhere in the form, so that the field you just used loses the focus: Gebo.ai then asks the repository for its branches with that address and credential.
5. Open **Branch** and choose the branch.
6. Optionally tick **Open zip files**, set the schedule and the personal data flag, then **Save**.

#### If the Branch list stays empty

The list is read from the repository only when both the address and the credential (an identity, or **public**) are set, and it is refreshed when you leave the address field or the **public** checkbox, or choose an identity. It can take a few seconds. If it stays empty:

- Click in **Repository url/address**, then press **Tab** to leave it again: this asks for the branches once more.
- Read the message in the notification area of the editor: an error of the branch listing (for example "Problems comunicating with the git server, review the configuration" followed by the Git error) tells what is wrong; see D.1.
- Check that the address is the clone address (not the web page of the repository), and that the identity type matches it (token or password with `https://`, SSH key with `ssh://` or `git@`).
- Test the same address and credential with `git ls-remote --heads` from the Gebo.ai server (A.9, D.3).

#### What Save checks

Every **Save** (and **Publish!**, which saves first) lists the branches of the repository with the address and the credential of the data source. If the check fails, nothing is saved and the editor shows the message:

| Message | Meaning |
| --- | --- |
| "Git repository connectivity OK!" — "The list of remote branches is:[...]" | Saved. |
| "Repository not configured as 'public' but no credentials provided" — "Please configure credentials" | **public** is unticked and no identity is chosen. |
| "Problems comunicating with the git server, review the configuration" + the Git error | Network, certificate, address or authentication problem: the Git error appended to the message says which (D.1). |
| "The git repository does not manage a '<branch>' branch" — "The list of remote branches is:[...]" | The branch does not exist on the repository (for example `master` instead of `main`): choose one from the list in the message. |
| "Technical problems in secure credentials subsystems" | The stored identity cannot be read: create the identity again. |

#### How the repository is read

- The first publication downloads a **shallow clone** of the branch (only its last commit) into a folder of the data source on the Gebo.ai server. The **Publication log** shows "Try to clone in local git repo with remote address:<address>", then "Cloned git repo with success ... branch <branch> at commit <commit>".
- Later publications download only the new commit and replace the files ("Try to bring the local git repo up to date with the remote address:<address>", "Updated local git repo with success"). Changed files are re-indexed, deleted files are removed from the knowledge base.
- If the address of the data source changes, the local copy is deleted and the repository is cloned again.
- If the server cannot be reached during an update, the local copy is kept and the publication fails: the documents already indexed stay until the next successful run.
- Every file of the branch becomes a document, read by the document readers (Markdown, text, code, PDF, Office files...). The `.git` folder is never indexed.
- Not read: commit history and messages, other branches and tags, **Git LFS** contents (the pointer files are indexed instead: they contain `version https://git-lfs.github.com/spec/v1`), **submodules** (their folders stay empty: add each submodule repository as a data source of its own).

### C.4 Keep the contents up to date (schedule)

By default a data source is read only when you publish it by hand. To re-check it automatically click **Edit schedule** next to *Contents updates checks schedule*. The dialog **When should this source be re-checked?** offers the presets **Never**, **Every hour**, **Nightly**, **Twice a day**, **Working days** and **Once a week**; **Add a rule** combines several rules, and *The week at a glance* shows when the checks will run. Click **Confirm**.

- Hourly, daily and weekly times are resolved in the **time zone of the Gebo.ai server**, shown under the week view (for example *Europe/Rome*).
- A scheduled check reads only what changed: unchanged contents are skipped, changed ones are re-indexed, contents deleted at the source are removed from the knowledge base.
- Choose the frequency with the load on Git in mind: big sources are better checked at night.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source. The fieldset **Who can read its contents** decides which Gebo.ai users and groups see the documents of this source in their chats.

- **As the parent**: the data source follows the list of its project and changes when the project list changes. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name* and click **Add to the list**; tick **Read** for each entry. With an empty list only the administrators reach the data source.
- The list is applied to the folders and documents **when the source is published**; a later change reaches the documents already indexed at the next publication.

> **Security:** The permissions of the Git hosting service are **not** copied into Gebo.ai: Gebo.ai reads every file of the branch, and this list is the only thing that decides who reads those documents in Gebo.ai.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears at once under the project in the knowledge base tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!** ("Saves and let these contents be available in knowledge base for LLMs"). A publication job starts: Gebo.ai reads the selected contents, converts them to text, splits them into chunks and indexes them for semantic and full-text search.
3. The **Publishing log** window follows the job: *Published content configuration*, *Start date/time*, *End date/time* and *Status*. The tab **Processes stats** shows, for each phase (Analyzing documents list, Documents tokenization, Semantic indexing...), the received, processed, error, discarded and deleted documents; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. A status *Not processed completely* or error counts above zero mean that some contents could not be read: open **Publication log** and see Part D.
5. Close the log and expand the data source in the tree: the indexed contents are listed under it.

> **Note:** The screenshots of this section come from an earlier release with a horizontal top menu instead of the side menu; the windows and their contents are unchanged. The tab **Logs** of the data source keeps the history of its ingestion jobs.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**. The default chat profile searches every knowledge base you can access; a chat profile limited to some knowledge bases is configured in *Admin > Rag chat profiles*.
2. Ask a question whose answer is only in the Git contents you published, for example: "How do I configure the export described in the documentation repository?" or "Which settings does the deployment guide list for production?".
3. The answer quotes the contents and cites them. Under the answer, **Found docs** lists the documents used (open them with their link) and **AI Called functions** lists the search tools the AI used.

### C.8 Change or remove the data source

- Open the data source from the tree to change its description, criteria, schedule or access list, then **Save** (and **Publish!** to apply an access-list change to the documents already indexed).
- **Delete** removes the data source together with its documents, their vectors and its ingestion records. The contents in the remote system are never touched: Gebo.ai only reads.

> **Note:** The **Git system** cannot be changed after the first save. The chat has no live search for Git repositories: it answers from the published files only, so schedule regular checks (C.4) to keep them current.

## Part D. Troubleshooting

### D.1 Git-specific problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Repository not configured as 'public' but no credentials provided" | **public** unticked and no **Identity used**. | Tick **public** for a public repository, or choose or create an identity. |
| The **Branch** list stays empty | Address or credential missing, or the branch listing failed. | See C.3, "If the Branch list stays empty"; read the notification message. |
| "The git repository does not manage a '<branch>' branch" | Typo or wrong case, `master` instead of `main`, branch deleted or renamed. | Choose a branch from the list in the message, or list them with `git ls-remote --heads <address>`. |
| Publication fails later with "Remote does not have refs/heads/<branch> available for fetch" | The branch was deleted or renamed after the data source was created. | Create a new data source on the new branch. |
| "...: not authorized" (HTTP 401) / "Authentication failed" | Wrong user name for the token type (A.2), token expired or revoked, password used where a token is required, missing read scope. | Check the user name of table A.2; create a new token with the read scope; update the identity (B.4). |
| "Authentication is required but no CredentialsProvider has been registered" | An **SSh key** identity with an `https://` address, or a private repository marked **public**. | Match the identity type and the address (A.1); untick **public**. |
| GitLab: "HTTP Basic: Access denied ... you're required to use a token instead of a password" | Account password with two-factor authentication, or password authentication disabled. | Use a token with `read_repository`. |
| GitLab: 403 after several failures | GitLab temporarily bans an address after repeated bad credentials. | Wait for the ban to expire (or ask the GitLab administrator), then fix the credential. |
| GitLab deploy token refused | The user name is not the deploy token's own user name. | Type `gitlab+deploy-token-<n>` (or the custom user name) in **User**. |
| Bitbucket: "Invalid credentials" / "Invalid username or password" | E-mail or token name used as user name; account password; old credential. | API token with your Bitbucket user name (case sensitive) or `x-bitbucket-api-token-auth`; access tokens with `x-token-auth`. |
| Bitbucket: "CHANGE-3222 - Functionality has been deprecated" / "App passwords are deprecated" (HTTP 410) | An app password: no longer accepted since 28 July 2026. | Create an API token or an access token (A.4). |
| Azure DevOps: "TF401019: The Git repository with name or identifier ... does not exist or you do not have permissions" | Wrong address (Azure Repos addresses have no `.git`), no read permission, token of another organization. | Copy the address from **Clone**; check the repository permissions; create the token for the right organization. |
| Azure DevOps: "TF400813: The user ... is not authorized to access this resource" | Token without **Code (Read)**, for another organization, inactive or expired; guest who has not accepted the invitation. | Create an organization-scoped token with Code (Read); sign in once on the web. |
| "...: git-upload-pack not permitted on <address>" (HTTP 403) | The credential is valid but cannot read the repository, or the server banned the address. | Give the account or token read access to the repository. |
| "<address> not found" (HTTP 404) / "Repository not found" | Typo in the path; private repositories answer 404 to who cannot see them; GitLab Guest role on a private project. | Copy the address from the **Clone** button; check membership and role (GitLab: Reporter or higher). |
| SSH: "Auth fail" / "No more authentication methods available" / "Permission denied (publickey)" | Public key not registered (or registered on another account), wrong passphrase, key expired, wrong key type (Azure DevOps wants RSA). | Register the public key (A.3 to A.7); check the passphrase; create a new key. |
| "The ssh key secret has no private key" (in the server log), then SSH authentication fails | The private key pasted is empty, incomplete or in an unreadable format (for example PuTTY `.ppk`). | Paste the whole private key with its BEGIN and END lines; convert PuTTY keys to OpenSSH format. |
| Azure DevOps: "You're using ssh-rsa that is unsupported. Please use rsa-sha2-256 or rsa-sha2-512 instead." | Old RSA signature algorithm. | Use a recent RSA key (A.8) or HTTPS with a token. |
| SSH: connection timed out on port 22 | Port 22 blocked by the firewall. | Use HTTPS, or the port 443 SSH hosts: `ssh://git@altssh.gitlab.com:443/...`, `ssh://git@altssh.bitbucket.org:443/...`, `ssh://git@ssh.github.com:443/...`. |
| "The server does not support shallow" | The server publishes the repository as static files ("dumb" HTTP). | Use the smart HTTP or SSH address of a real Git server. |
| Timeouts or "Read timed out" on big repositories; GitLab "unable to handle this request due to load" | Slow link, very large repository, server under load. | Retry at quiet hours; schedule checks at night. |
| Files contain `version https://git-lfs.github.com/spec/v1`, `oid sha256:...` | Git LFS files: Gebo.ai indexes the pointer files. | Expected. Keep the documents to index outside LFS, or share them from another source. |
| Submodule folders are empty | Submodules are not downloaded. | Add each submodule repository as its own data source. |
| Scheduled publication fails after "Try to bring the local git repo up to date" | Server unreachable or credential revoked: the local copy is kept. | Fix the network or the credential (B.4), then **Publish!** again. |
| "The content management system 'DEFAULT_GIT' is declared in this deployment's configuration and cannot be changed from the UI" | The built-in Git system is defined in the configuration. | Expected; operators change it in `application.yml` (B.5). |
| "Technical problems in secure credentials subsystems" | The stored identity cannot be read any more. | Create the identity again and select it. |

### D.2 Network, certificates and general problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Unknown host" / the host cannot be resolved | The Gebo.ai server cannot resolve the name (`localhost` from inside Docker, a name only in your PC's hosts file or VPN). | Use a DNS name the server resolves, the container name on a shared Docker network, or `host.docker.internal` for a service on the Docker host. Test from the server (D.3). |
| "Cannot connect" / connection refused / timeout | Wrong port, firewall, Git server down, an outbound proxy is required. | Test the address with curl from the Gebo.ai server or container (D.3). For a corporate proxy start Gebo.ai with `-Dhttps.proxyHost=proxy.your-company.com -Dhttps.proxyPort=3128 -Dhttp.nonProxyHosts="localhost\|*.internal"` in `JAVA_TOOL_OPTIONS`. |
| TLS error: "PKIX path building failed" / "unable to find valid certification path" | Git server uses a self-signed certificate or one signed by an internal certificate authority that the Java runtime of Gebo.ai does not trust. | Import the CA certificate into a truststore and start Gebo.ai with `-Djavax.net.ssl.trustStore=/certs/truststore.p12 -Djavax.net.ssl.trustStorePassword=...` (see D.4). Never disable certificate checks. |
| TLS error: "No subject alternative names matching ..." | The certificate does not contain the host name typed in Gebo.ai. | Use the host name written in the certificate, or have the certificate reissued with that name. |
| The save of the system is refused although nothing changed | Every save re-tests the connection: the credential expired or was revoked, or the remote system is unreachable now. | Read the message, renew the credential (Part A), update the identity, save again. |
| Publication status *Not processed completely*, error counts above zero | Some contents could not be read (permissions removed, files too big or damaged, remote errors). | Open the tab **Publication log** of the Publishing log window (or the tab **Logs** of the data source) and read the messages; fix the cause and publish again. Contents already indexed are not deleted by a read failure. |
| The chat does not find the contents | The source was saved but not published; the publication is still running; the chat profile does not include the knowledge base; the user is not in the access list. | Check the Publishing log status, the chat profile (Admin > Rag chat profiles) and the Security access settings of the data source (C.5). |
| TLS error: "Secure connection to <address> could not be established because of SSL problems" | Self-managed Git server with a private or self-signed certificate, or a TLS-inspecting proxy. | Trust the certificate authority in the Java runtime of Gebo.ai (D.4). Never disable certificate checks. |
| "Unable to tunnel through proxy ... 407 Proxy Authentication Required" | The corporate proxy requires authentication. | Ask for a proxy exception for the Git server, or configure the proxy credentials for the Java runtime. SSH does not go through HTTP proxies: use HTTPS behind a proxy. |

### D.3 Test from the Gebo.ai server

Most connection problems are network problems of the **server**, not of your browser. Run the tests from the machine or container where Gebo.ai runs, so that DNS, proxy and certificates are the same Gebo.ai uses. With the Docker installation:

```
# open a shell in the Gebo.ai container (local Docker installation)
docker exec -it gebo-monolith-gebo.ai-1 sh
# then, inside the container:
curl -sv "https://git.your-company.com/group/repo.git/info/refs?service=git-upload-pack"
# if curl is missing in the image, use a curl container on the same Docker network:
docker run --rm --network <gebo-network> curlimages/curl:latest \
  -sv <address>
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
- More detail: raise the log level of the `ai.gebo.git` package to DEBUG (Spring Boot property `logging.level.ai.gebo.git=DEBUG`, for example as the environment variable `LOGGING_LEVEL_AI_GEBO_GIT=DEBUG`). Credentials are never written to the logs.
- The tab **Logs** of the data source and the **Publication log** of each publication keep the per-content messages.

Reading the result: **200** for a public repository, or **401** for a private one, means network, certificate and smart HTTP work: the problem is the credential (A.2). **404** means a wrong address. No HTTP answer means DNS, port, proxy or certificate. To test the credential exactly as Gebo.ai uses it, list the branches from a container on the same network:

```
docker run --rm -it --network <gebo-network> alpine/git \
  ls-remote --heads https://<user>@git.your-company.com/group/repo.git
```

## URL references

Every address of the Git hosting services used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of the Git hosting services

| Page | Address | How to get there |
| --- | --- | --- |
| GitLab: personal access tokens | https://gitlab.com/-/user_settings/personal_access_tokens | avatar > **Edit profile** > **Access** > **Personal access tokens**; self-managed: `https://<your-gitlab>/-/user_settings/personal_access_tokens` (A.3) |
| GitLab: project access tokens | `https://gitlab.com/<group>/<project>/-/settings/access_tokens`<br>Deep link not in the vendor docs. | project > **Settings** > **Access tokens** (A.3) |
| GitLab: group access tokens | `https://gitlab.com/groups/<group>/-/settings/access_tokens`<br>Deep link not in the vendor docs. | group > **Settings** > **Access tokens** (A.3) |
| GitLab: deploy tokens and deploy keys | `https://gitlab.com/<group>/<project>/-/settings/repository`<br>Deep link not in the vendor docs. | project > **Settings** > **Repository** > expand **Deploy tokens** or **Deploy keys** (A.3) |
| GitLab: project page (Code / Clone button) | `https://gitlab.com/<group>/<project>` | open the project > **Code** (A.3) |
| GitLab: clone addresses | `https://gitlab.com/<group>/<project>.git` | HTTPS; SSH `git@gitlab.com:<group>/<project>.git`, port 443 `ssh://git@altssh.gitlab.com:443/<group>/<project>.git` (A.3, D.1) |
| GitLab: check a token (active, expiry) | `https://<your-gitlab>/api/v4/personal_access_tokens/self` | REST call with the token in the header `PRIVATE-TOKEN` |
| Atlassian account: API tokens (Bitbucket Cloud) | https://id.atlassian.com/manage-profile/security/api-tokens | Bitbucket profile icon > **Account settings** > **Security** > **Create and manage API tokens** (A.4) |
| Bitbucket Cloud: personal settings (user name) | https://bitbucket.org/account/settings/<br>Deep link not in the vendor docs. | profile icon > **Personal settings**: the user name to type in Gebo.ai (A.2, A.4) |
| Bitbucket Cloud: repository access tokens | `https://bitbucket.org/<workspace>/<repository>/admin/access-tokens`<br>Deep link not in the vendor docs. | repository > **...** > **Settings** > **Security** > **Access tokens** (A.4) |
| Bitbucket Cloud: repository access keys (SSH) | `https://bitbucket.org/<workspace>/<repository>/admin/access-keys/`<br>Deep link not in the vendor docs. | **Repository settings** > **Security** > **Access keys** (A.4) |
| Bitbucket Cloud: clone addresses | `https://bitbucket.org/<workspace>/<repository>.git` | repository > **Clone**; SSH `git@bitbucket.org:<workspace>/<repository>.git`, port 443 `ssh://git@altssh.bitbucket.org:443/<workspace>/<repository>/` (A.4) |
| Bitbucket Cloud: repository REST API | `https://api.bitbucket.org/2.0/repositories/<workspace>/<repository>` | quick credential test with curl |
| Bitbucket Data Center: personal HTTP access tokens | `https://<your-bitbucket>`<br>Atlassian documents no direct address: open it from the menu. | profile picture > **Manage account** > **HTTP access tokens** (A.5) |
| Bitbucket Data Center: project or repository HTTP access tokens and access keys | `https://<your-bitbucket>/projects/<PROJECT>/repos/<repo>/settings`<br>Deep link not in the vendor docs. | **Repository settings** (or **Project settings**) > **HTTP access tokens** or **Access keys** (A.5) |
| Bitbucket Data Center: clone addresses | `https://<your-bitbucket>/scm/<PROJECT>/<repo>.git` | repository > **Clone**; SSH `ssh://git@<your-bitbucket>:7999/<PROJECT>/<repo>.git` (A.5) |
| Bitbucket Data Center: repository REST API | `https://<your-bitbucket>/rest/api/latest/projects/<PROJECT>/repos/<repo>` | quick credential test with curl |
| Azure DevOps: organization | `https://dev.azure.com/<organization>` | sign in (A.6) |
| Azure DevOps: personal access tokens | `https://dev.azure.com/<organization>/_usersSettings/tokens` | **User settings** (top right) > **Personal access tokens** > **+ New Token** (A.6) |
| Azure DevOps: SSH public keys | `https://dev.azure.com/<organization>/_usersSettings/keys`<br>Deep link not in the vendor docs. | **User settings** > **SSH public keys** > **+ New Key** (A.6) |
| Azure DevOps: repository (Clone button) | `https://dev.azure.com/<organization>/<project>/_git/<repository>` | project > **Repos** > **Files** > **Clone**; this is also the HTTPS clone address, without `.git` (A.6) |
| Azure DevOps: SSH clone address | `git@ssh.dev.azure.com:v3/<organization>/<project>/<repository>` | **Clone** > **SSH** (A.6) |
| Azure DevOps: repositories REST API | `https://dev.azure.com/<organization>/<project>/_apis/git/repositories?api-version=7.1` | quick credential test with curl |
| Azure DevOps Server: collection | `https://<your-server>/tfs/<collection>` | the same pages under your server and collection (A.6) |
| Gitea / Forgejo: Applications (access tokens) | `https://<your-server>/user/settings/applications` | **Settings** > **Applications** > **Generate New Token** (Forgejo: **New access token**) (A.7) |
| Gitea / Forgejo: SSH / GPG keys | `https://<your-server>/user/settings/keys`<br>Deep link not in the vendor docs. | **Settings** > **SSH / GPG Keys** (A.7) |
| Gitea / Forgejo: repository deploy keys | `https://<your-server>/<owner>/<repo>/settings/keys`<br>Deep link not in the vendor docs. | repository **Settings** > **Deploy Keys** (A.7) |
| Gitea / Forgejo: clone addresses | `https://<your-server>/<owner>/<repo>.git` | repository page, HTTPS / SSH switch; SSH in Docker often `ssh://git@<your-server>:222/<owner>/<repo>.git` (A.7) |
| GitHub: fine-grained tokens | https://github.com/settings/personal-access-tokens | profile picture > **Settings** > **Developer settings** > **Personal access tokens** (A.7) |
| GitHub: clone addresses | `https://github.com/<owner>/<repo>.git` | user `x-access-token`; SSH `git@github.com:<owner>/<repo>.git`, port 443 `ssh://git@ssh.github.com:443/<owner>/<repo>.git` (A.7) |
| Smart HTTP probe of any Git server | `https://<your-git-server>/<group>/<repo>.git/info/refs?service=git-upload-pack` | curl test of D.3: 200 public, 401 private, 404 wrong address |
| Git LFS pointer files (not downloaded) | https://git-lfs.github.com/spec/v1 | the text you find in LFS pointer files (C.3, D.1) |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| GitLab personal access tokens | https://docs.gitlab.com/user/profile/personal_access_tokens/ | creation, scopes, expiry (A.2, A.3) |
| GitLab fine-grained personal access tokens | https://docs.gitlab.com/auth/tokens/fine_grained_access_tokens/ | Fine-grained token, resource Code (A.3) |
| GitLab fine-grained access tokens, other resources | https://docs.gitlab.com/auth/tokens/fine_grained_access_tokens_other/ | permissions of fine-grained tokens |
| GitLab project access tokens | https://docs.gitlab.com/user/project/settings/project_access_tokens/ | project tokens, expiry e-mails (A.3) |
| GitLab group access tokens | https://docs.gitlab.com/user/group/settings/group_access_tokens/ | group tokens (A.3) |
| GitLab deploy tokens | https://docs.gitlab.com/user/project/deploy_tokens/ | deploy token and its user name (A.2, A.3) |
| GitLab deploy keys | https://docs.gitlab.com/user/project/deploy_keys/ | read-only SSH keys (A.3) |
| GitLab token overview | https://docs.gitlab.com/security/tokens/ | kinds of tokens |
| GitLab token scopes | https://docs.gitlab.com/security/tokens/access_token_scopes/ | `read_repository` (A.3) |
| GitLab personal access tokens API | https://docs.gitlab.com/api/personal_access_tokens/ | check a token with `/personal_access_tokens/self` |
| GitLab OAuth 2.0 API | https://docs.gitlab.com/api/oauth2/ | the `oauth2` user name convention (A.2) |
| GitLab source: lib/gitlab/auth.rb | https://gitlab.com/gitlab-org/gitlab/-/raw/master/lib/gitlab/auth.rb | deploy token user name must match (A.2) |
| GitLab roles and permissions | https://docs.gitlab.com/user/permissions/ | Guest cannot clone private projects (D.1) |
| GitLab: clone a repository | https://docs.gitlab.com/topics/git/clone/ | Code button, clone addresses (A.3) |
| GitLab tutorial: make your first Git commit | https://docs.gitlab.com/tutorials/make_first_git_commit/ | picture of the Clone dropdown (A.3) |
| GitLab default branch | https://docs.gitlab.com/user/project/repository/branches/default/ | `main` and `master` (D.1) |
| GitLab.com settings | https://docs.gitlab.com/user/gitlab_com/ | SSH on port 443, `altssh.gitlab.com` (A.3) |
| GitLab SSH keys | https://docs.gitlab.com/user/ssh/ | key types (A.8) |
| GitLab SSH troubleshooting | https://docs.gitlab.com/user/ssh_troubleshooting/ | Permission denied (publickey) (D.1) |
| GitLab two-factor authentication troubleshooting | https://docs.gitlab.com/user/profile/account/two_factor_authentication_troubleshooting/ | HTTP Basic: Access denied, token required (D.1) |
| GitLab Git troubleshooting | https://docs.gitlab.com/topics/git/troubleshooting_git/ | Git errors (D.1) |
| GitLab Git LFS | https://docs.gitlab.com/topics/git/lfs/ | picture of the LFS badge (C.3) |
| GitLab Git LFS troubleshooting | https://docs.gitlab.com/topics/git/lfs/troubleshooting/ | pointer files instead of contents (D.1) |
| GitLab forum: repo not found | https://forum.gitlab.com/t/repo-not-found/9280 | 404 Repository not found (D.1) |
| Bitbucket Cloud: using API tokens | https://support.atlassian.com/bitbucket-cloud/docs/using-api-tokens/ | API token and its user name (A.2, A.4) |
| Bitbucket Cloud: create an API token | https://support.atlassian.com/bitbucket-cloud/docs/create-an-api-token/ | steps of A.4 |
| Bitbucket Cloud: API token permissions | https://support.atlassian.com/bitbucket-cloud/docs/api-token-permissions/ | `read:repository:bitbucket` (A.4) |
| Bitbucket Cloud: manage API tokens for your Atlassian account | https://support.atlassian.com/atlassian-account/docs/manage-api-tokens-for-your-atlassian-account/ | the Atlassian API tokens page (A.4) |
| Bitbucket Cloud: access tokens | https://support.atlassian.com/bitbucket-cloud/docs/access-tokens/ | repository, project and workspace tokens (A.4) |
| Bitbucket Cloud: using access tokens | https://support.atlassian.com/bitbucket-cloud/docs/using-access-tokens/ | user name `x-token-auth` (A.2) |
| Bitbucket Cloud: create a repository access token | https://support.atlassian.com/bitbucket-cloud/docs/create-a-repository-access-token/ | steps of A.4 |
| Bitbucket Cloud: create a project access token | https://support.atlassian.com/bitbucket-cloud/docs/create-a-project-access-token/ | project tokens (A.4) |
| Bitbucket Cloud: create a workspace access token | https://support.atlassian.com/bitbucket-cloud/docs/create-a-workspace-access-token/ | workspace tokens (A.4) |
| Bitbucket Cloud: add access keys | https://support.atlassian.com/bitbucket-cloud/docs/add-access-keys/ | read-only SSH keys (A.4) |
| Bitbucket Cloud: set up an SSH key | https://support.atlassian.com/bitbucket-cloud/docs/set-up-an-ssh-key/ | key types (A.8) |
| Bitbucket Cloud: clone a Git repository | https://support.atlassian.com/bitbucket-cloud/docs/clone-a-git-repository/ | clone addresses (A.4) |
| Bitbucket Cloud: app passwords | https://support.atlassian.com/bitbucket-cloud/docs/app-passwords/ | replaced by API tokens (A.4) |
| Bitbucket Cloud enters phase 2 of app password deprecation | https://www.atlassian.com/blog/bitbucket/bitbucket-cloud-enters-phase-2-of-app-password-deprecation | app passwords end of life (A.4) |
| Bitbucket Cloud changelog: CHANGE-3222 | https://developer.atlassian.com/cloud/bitbucket/changelog#CHANGE-3222 (https://developer.atlassian.com/cloud/bitbucket/changelog) | app password error message (D.1) |
| Community: app password brownout notice | https://community.atlassian.com/forums/Bitbucket-articles/Deprecation-notice-Bitbucket-Cloud-app-password-brownout/bc-p/3253208 | app passwords end of life (A.4) |
| Community: CHANGE-3222 Functionality has been deprecated | https://community.atlassian.com/forums/Bitbucket-questions/CHANGE-3222-Functionality-has-been-deprecated/qaa-p/3267306 | app password error message (D.1) |
| Community: user credentials are invalid while cloning | https://community.atlassian.com/forums/Bitbucket-questions/User-credentials-are-invalid-while-cloning-a-repository-from-the/qaa-p/3267621 | testing without credential helpers (A.9) |
| Community: unable to clone through Git Bash | https://community.atlassian.com/t5/Git-questions/unable-to-clone-through-git-bash/qaq-p/1191952 | Repository not found (D.1) |
| Bitbucket Cloud KB: invalid username or password | https://support.atlassian.com/bitbucket-cloud/kb/authentication-error-remote-invalid-username-or-password/ | user name of API tokens (A.2, D.1) |
| Bitbucket Cloud KB: port 22 is blocked | https://support.atlassian.com/bitbucket-cloud/kb/port-22-is-blocked-on-local-network | `altssh.bitbucket.org:443` (A.4, D.1) |
| Bitbucket KB: troubleshooting SSH issues | https://confluence.atlassian.com/bbkb/troubleshooting-ssh-issues-302811847.html | host keys, SSH errors |
| Bitbucket Data Center HTTP access tokens | https://confluence.atlassian.com/bitbucketserver/http-access-tokens-939515499.html | personal, project and repository tokens (A.2, A.5); picture of Create an access token |
| Bitbucket Data Center SSH access keys for system use | https://confluence.atlassian.com/bitbucketserver/ssh-access-keys-for-system-use-776639781.html | read-only access keys (A.5); picture of the Access keys page |
| Bitbucket Data Center: clone a repository | https://confluence.atlassian.com/bitbucketserver/clone-a-repository-790632786.html | clone addresses, port 7999 (A.5) |
| Bitbucket Data Center: SSH port forwarding | https://confluence.atlassian.com/bitbucketserver/setting-up-ssh-port-forwarding-776640364.html | SSH port (A.5) |
| Azure DevOps: use personal access tokens | https://learn.microsoft.com/en-us/azure/devops/organizations/accounts/use-personal-access-tokens-to-authenticate | steps of A.6; pictures of User settings, the tokens page, the creation form and the copy dialog |
| Azure DevOps: manage PATs with policies (administrators) | https://learn.microsoft.com/en-us/azure/devops/organizations/accounts/manage-pats-with-policies-for-administrators?view=azure-devops | token policies (A.6) |
| Azure DevOps blog: reduce PAT usage (2026 refresh) | https://devblogs.microsoft.com/devops/reduce-pat-usage-in-azure-devops-2026-refresh/ | retirement of global tokens (A.6) |
| Azure DevOps sprint 236 update | https://learn.microsoft.com/en-us/azure/devops/release-notes/2024/general/sprint-236-update | token lifetime policies |
| Azure DevOps training: connect with tokens | https://learn.microsoft.com/en-us/training/modules/use-application-lifecycle/5-connect-devops-tokens | token expiry |
| Azure DevOps OAuth scopes | https://learn.microsoft.com/en-us/azure/devops/integrate/get-started/authentication/oauth?view=azure-devops | scope Code (Read) (A.6) |
| Azure Repos: authentication overview | https://learn.microsoft.com/en-us/azure/devops/repos/git/auth-overview?view=azure-devops | user name with a token (A.2) |
| Azure Repos: clone an existing Git repo | https://learn.microsoft.com/en-us/azure/devops/repos/git/clone?view=azure-devops | clone address (A.6); pictures of the Clone button and of the Clone Repository popup |
| Azure Repos: use SSH key authentication | https://learn.microsoft.com/en-us/azure/devops/repos/git/use-ssh-keys-to-authenticate | RSA keys (A.6, A.8); picture of Add New SSH Key |
| Azure Repos: set Git repository permissions | https://learn.microsoft.com/azure/devops/repos/git/set-git-repository-permissions | read permission (D.1) |
| Azure Pipelines: secure access to repositories | https://learn.microsoft.com/en-ie/azure/devops/pipelines/security/secure-access-to-repos?view=azure-devops | TF401019 (D.1) |
| Azure DevOps: troubleshoot connection | https://learn.microsoft.com/en-us/azure/devops/user-guide/troubleshoot-connection | TF400813, token stopped working (D.1) |
| Microsoft Q&A: Azure DevOps 401s | https://learn.microsoft.com/en-us/answers/questions/714900/azure-devops-401s | TF400813 (D.1) |
| GitKraken help: PAT failing with Azure DevOps | https://help.gitkraken.com/git-integration-for-jira-data-center/Personal-access-token-failing-azure-devops-integration-with-Not-Authorized-error-gij-self-managed | TF400813 (D.1) |
| Qiita: Azure Repos TF401019 | https://qiita.com/Naoto_Minagawa/items/b9cce2ad7f7fa2c18851 | TF401019 (D.1) |
| Gitea API usage and tokens | https://docs.gitea.com/development/api-usage | access tokens, `read:repository` (A.7) |
| Gitea OAuth2 provider | https://docs.gitea.com/development/oauth2-provider | token scopes |
| Gitea installation with Docker | https://docs.gitea.com/installation/install-with-docker | SSH on port 222 (A.7) |
| Gitea source: services/auth/basic.go | https://raw.githubusercontent.com/go-gitea/gitea/main/services/auth/basic.go | user name with a token (A.2) |
| Gitea SDK: repo_key.go | https://sources.debian.org/src/golang-code-gitea-sdk/0.17.0-2/gitea/repo_key.go | read-only deploy keys (A.7) |
| Gitea forum: clone repo using token | https://forum.gitea.com/t/solved-clone-repo-using-token/1816 | user name with a token (A.2) |
| GitLab advisory CVE-2026-28744 (Gitea) | https://advisories.gitlab.com/golang/code.gitea.io/gitea/CVE-2026-28744/ | Gitea token authentication |
| Forgejo: first repository | https://forgejo.org/docs/latest/user/first-repository/ | clone address (A.2, A.7); picture of the HTTPS / SSH switch |
| Forgejo: API usage | https://forgejo.org/docs/latest/user/api-usage/ | access tokens (A.7) |
| Forgejo: token scopes | https://forgejo.org/docs/latest/user/token-scope/ | `read:repository` (A.7) |
| GitHub: using SSH over the HTTPS port | https://docs.github.com/en/authentication/troubleshooting-ssh/using-ssh-over-the-https-port | `ssh.github.com:443` (A.7, D.1) |
| git ls-remote | https://git-scm.com/docs/git-ls-remote | tests of A.9 |
| git clone | https://git-scm.com/docs/git-clone | shallow clone (A.9) |
| gitcredentials | https://git-scm.com/docs/gitcredentials | credential helpers, tokens in URLs (A.9) |
| Git HTTP protocol (smart and dumb) | https://git-scm.com/docs/gitprotocol-http | dumb HTTP servers cannot be used (A.7, D.1) |
| Git mailing list: dumb HTTP and shallow | https://lore.kernel.org/all/20150617165909.GB22689@peff.net/T/ | The server does not support shallow (D.1) |
| BusyBox mailing list: shallow over dumb HTTP | https://lists.busybox.net/pipermail/busybox/2020-May/087963.html | The server does not support shallow (D.1) |
| Git LFS | https://git-lfs.com/ | LFS files (C.3) |
| JGit CloneCommand | https://github.com/eclipse-jgit/jgit/blob/master/org.eclipse.jgit/src/org/eclipse/jgit/api/CloneCommand.java | submodules not cloned (C.3) |
| JGit messages (JGitText.properties) | https://raw.githubusercontent.com/eclipse-jgit/jgit/master/org.eclipse.jgit/resources/org/eclipse/jgit/internal/JGitText.properties | error messages of D.1 |
| JGit TransportHttp | https://raw.githubusercontent.com/eclipse-jgit/jgit/master/org.eclipse.jgit/src/org/eclipse/jgit/transport/TransportHttp.java | HTTP status of the error messages (D.1) |
| JGit developers list: SSH passphrase | https://www.eclipse.org/lists/jgit-dev/msg01923.html | passphrase of SSH keys (B.3) |
| JSch mailing list: OpenSSH key format | https://sourceforge.net/p/jsch/mailman/message/36612458 | OpenSSH private key format (A.8) |
| JENKINS-65533 | https://issues.jenkins.io/browse/JENKINS-65533 | OpenSSH private key format (A.8) |
| mkyong: JSch invalid privatekey | https://mkyong.com/java/jsch-invalid-privatekey-exception/ | OpenSSH private key format (A.8) |
| Java networking properties | https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/doc-files/net-properties.html | proxy settings of the Java runtime (D.2) |
| Java 8u111 release notes | https://www.oracle.com/java/technologies/javase/8u111-relnotes.html | Basic proxy authentication for HTTPS tunnels (D.2) |
| Basic authentication fails for outgoing proxy in Java 8u111 | https://support.atlassian.com/atlassian-knowledge-base/kb/basic-authentication-fails-for-outgoing-proxy-in-java-8u111/ | 407 Proxy Authentication Required (D.2) |
| keytool | https://docs.oracle.com/en/java/javase/21/docs/specs/man/keytool.html | trust a certificate authority (D.4) |
| Java Secure Socket Extension (JSSE) reference | https://docs.oracle.com/en/java/javase/21/security/java-secure-socket-extension-jsse-reference-guide.html | truststore properties (D.4) |
