# Gebo.ai: GitHub connection guide

Index GitHub sources, issues, pull requests, discussions, releases, Actions logs and Projects in Gebo.ai knowledge bases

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

The GitHub integration reads the repositories of a GitHub user or organization and turns them into documents of a Gebo.ai knowledge base: the source files, but also issues, pull requests, discussions, releases, the logs of GitHub Actions and the Projects of the owner. Once published, the chat answers questions with these contents and cites them with a link back to GitHub. Gebo.ai only reads: nothing is ever written to GitHub.

| Item | Details |
| --- | --- |
| GitHub servers | **github.com**; **GitHub Enterprise Cloud with data residency** (addresses like `https://your-company.ghe.com`); **GitHub Enterprise Server** (your own host, for example `https://github.your-company.com`). |
| What Gebo.ai reads | Per repository: **Sources** (the files of the default branch), **Issues**, **Pull requests**, **Discussions**, **Releases** (notes and assets), **Actions logs** (workflow runs and job logs). Per owner: **Projects**. |
| Credential | A GitHub **personal access token**, fine-grained (recommended) or classic, of an account that can read the repositories. A read-only token is enough; the account does not have to be the owner. |
| Public access | Without a token Gebo.ai reads only public repositories, without Discussions and Actions job logs, and github.com allows only **60 requests an hour** from one address. Use it only to try the integration. |
| One system, one owner | Each GitHub system in Gebo.ai reads **one** user or organization: the one in its address. For several organizations create one system for each. |
| What Gebo.ai sees | What the token's account can read, **private repositories included**. The knowledge base access then decides who sees it in Gebo.ai. |
| Live search in the chat | Besides the indexed contents, the AI can search GitHub live: code, issues and pull requests, discussions (C.7). |

> **Security:** Gebo.ai reads everything the token can read, and the chat's live search uses the same token. Create a **read-only** token limited to the owner and repositories you share, preferably for a dedicated GitHub account.

#### Before you start

- A GitHub account that can read the repositories to share, and permission to create a token for it (Part A). For organizations: an organization owner may have to approve the token (A.4).
- The web address of the user or organization, as you see it in the browser: `https://github.com/your-company`.
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).
- Network access from the Gebo.ai server to GitHub over HTTPS (port 443): `github.com` and `api.github.com` for github.com, or your server's host for GitHub Enterprise. For a GitHub Enterprise Server with an internal certificate authority, see D.4.
- Disk space on the Gebo.ai server: the **Sources** of each repository are downloaded (cloned) to the server before they are indexed. Test first with a small repository, such as `octocat/Hello-World`.

## Part A. On GitHub: create the personal access token

### A.1 Which token to use

| Token | Choose it when | Limits |
| --- | --- | --- |
| **Fine-grained** (prefix `github_pat_`) — recommended | The repositories belong to one owner (your account or one organization). You want read-only access limited to chosen repositories. | One token reaches **one** resource owner. It cannot read the Projects of a **user** account. The organization may have to approve it. GitHub Enterprise Server 3.10 to 3.16: beta; 3.17 and later: generally available; older servers: classic only. |
| **Classic** (prefix `ghp_`) | One token must read several organizations; you need the Projects of a user account; your server has no fine-grained tokens; you are an outside collaborator of the organization. | No read-only scope exists for private repositories: the `repo` scope also grants write access. "Your personal access token (classic) can access every repository that you can access." |
| **No token** (public access) | A quick test on public repositories. | Public repositories only, no Discussions, no job logs, no code search in the chat, 60 requests an hour on github.com. |

Source: Managing your personal access tokens (https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/managing-your-personal-access-tokens), section "Fine-grained personal access tokens limitations".

> **Note:** A token without any permission still reads public contents, with the authenticated limit of 5,000 requests an hour instead of 60. Even for public repositories, a token is better than public access.

### A.2 Create a fine-grained token (recommended)

Sign in to GitHub with the account Gebo.ai will use. If its e-mail address is not verified yet, verify it first: GitHub asks for it before creating tokens.

1. In the upper-right corner of any page, click your profile picture, then click **Settings**.
2. At the bottom of the left sidebar click **Developer settings**.
3. In the left sidebar, under **Personal access tokens**, click **Fine-grained tokens** (direct address `https://github.com/settings/personal-access-tokens`), then **Generate new token** (`https://github.com/settings/personal-access-tokens/new`).
4. Under **Token name** type a name, for example `Gebo.ai knowledge base`. Optionally add a **Description**.
5. Under **Expiration** choose a duration (for example 90 days). Organizations can impose a maximum lifetime: by default fine-grained tokens must expire within 366 days.
6. Under **Resource owner** choose the **organization** whose repositories Gebo.ai will read (or your own account for your personal repositories). "Organizations that you are a member of will not appear if the organization has blocked the use of fine-grained personal access tokens." If the organization requires approval, type a short justification.
7. Under **Repository access** choose **All repositories** (repositories created later are readable too) or **Only select repositories** and pick them (least privilege; new repositories then need a token edit). "Tokens always include read-only access to all public repositories on GitHub."
8. Under **Permissions** add the read permissions of the table in A.3. Choose **Read-only** for each one; never Read and write.
9. Click **Generate token**. Check the summary GitHub shows, then confirm.
10. Copy the token with the copy button: "Make sure to copy your personal access token now as you will not be able to see this again." Keep it in a safe place until you paste it in Gebo.ai (B.2).

> **Warning:** If the token was created with your **personal account** as resource owner, it does not read the private repositories of the organization: Gebo.ai then reports "The token reads no private repository of <organization>". Create the token again with the organization as resource owner.

#### Several organizations

A fine-grained token is "limited to access resources owned by a single user or organization", and each GitHub system of Gebo.ai reads one owner. With repositories in several organizations:

- create **one Gebo.ai GitHub system per organization**, each with a fine-grained token whose resource owner is that organization (recommended); or
- use one **classic** token (A.5), whose account is a member of every organization, and still create one Gebo.ai system per organization with the same token.

> **Note:** With a fine-grained token GitHub never lists your organizations to applications ("Requests using a fine-grained access token will receive a 200 Success response with an empty list"). That is why Gebo.ai asks for the address of the organization instead of offering a list.

### A.3 Permissions of the fine-grained token

| Permission (Read-only) | Where in the form | Needed for in Gebo.ai |
| --- | --- | --- |
| **Metadata** | Repository permissions (selected automatically, mandatory) | listing the repositories, their default branch |
| **Contents** | Repository permissions | **Sources** (the download of the files) and **Releases** (releases are under Contents, there is no separate permission) |
| **Issues** | Repository permissions | **Issues** and their comments |
| **Pull requests** | Repository permissions | **Pull requests**, their files, reviews and review comments |
| **Discussions** | Repository permissions | **Discussions** and their comments |
| **Actions** | Repository permissions | **Actions logs**: workflows, runs, jobs and job logs |
| **Projects** | Organization permissions (offered only when the resource owner is an organization) | the **Projects** of the organization |

- Every GitHub API answer carries the header `X-Accepted-GitHub-Permissions` with the permission an endpoint needs (for example `contents=read`): useful when something is refused (A.9).
- You can add a missing permission later by editing the token: no new token is needed, but the organization may have to approve it again.
- Source: Permissions required for fine-grained personal access tokens (https://docs.github.com/en/rest/authentication/permissions-required-for-fine-grained-personal-access-tokens).

> **Important:** A missing **Projects** permission produces no error: Gebo.ai simply does not show the **Projects** branch of the owner. If you want the Projects and do not see them, check this permission first (D.1).

> **Tip:** GitHub also documents a creation link pre-filled with URL parameters (`name`, `target_name` for the organization, `expires_in`, and one parameter per permission such as `contents=read`, `organization_projects=read`): see the section "Pre-filling fine-grained personal access token details using URL parameters" of Managing your personal access tokens (https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/managing-your-personal-access-tokens). Repository access must still be chosen in the form.

### A.4 Organization approval of fine-grained tokens

"If you selected an organization as the resource owner and the organization requires approval for fine-grained personal access tokens, then your token will be marked as pending until it is reviewed by an organization administrator. Your token will only be able to read public resources until it is approved." Approval is required by default. Owners of the organization are approved automatically.

An organization owner approves the token:

1. Profile picture > **Your organizations** > the organization > **Settings**.
2. In the left sidebar, under **Personal access tokens**, click **Pending requests**.
3. Click the token name, review the requested permissions and click **Approve** (or **Deny**, with an optional reason). The requester receives an e-mail.

Symptom while the token is pending: Gebo.ai sees the public repositories of the organization but none of the private ones. Source: Managing requests for personal access tokens in your organization (https://docs.github.com/en/organizations/managing-programmatic-access-to-your-organization/managing-requests-for-personal-access-tokens-in-your-organization).

### A.5 Alternative: a classic token

1. Profile picture > **Settings** > **Developer settings** > **Personal access tokens** > **Tokens (classic)** (`https://github.com/settings/tokens`).
2. Click **Generate new token**, then **Generate new token (classic)**.
3. In **Note** type a descriptive name (for example `Gebo.ai knowledge base`); choose the **Expiration**.
4. Select the scopes of the table below, then click **Generate token** and copy it at once.

| Scope | Needed for in Gebo.ai |
| --- | --- |
| `repo` | private and public repositories: Sources, Issues, Pull requests, Discussions, Releases, Actions runs and logs. There is no read-only variant for private repositories. |
| `public_repo` | instead of `repo`, when only public repositories are read. |
| `read:project` | the **Projects** of users and organizations. Without it Gebo.ai warns "The classic token has no read:project scope: the Projects are not read". |
| `read:org` | reading the organization memberships of the account (listing your organizations). Recommended. |

Organization owners can block classic tokens: the calls then fail with 403. Sources: Managing your personal access tokens (https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/managing-your-personal-access-tokens); Scopes for OAuth apps (https://docs.github.com/en/apps/oauth-apps/building-oauth-apps/scopes-for-oauth-apps).

### A.6 Organizations with SAML single sign-on (classic tokens)

When an organization uses SAML single sign-on, a classic token must be authorized for it, otherwise the private repositories of that organization stay invisible (404 or 403). Fine-grained tokens are authorized when they are created and need no extra step.

1. Sign in at least once through the organization's identity provider (otherwise **Configure SSO** is not shown).
2. Settings > Developer settings > Personal access tokens > **Tokens (classic)**. Next to the token click **Configure SSO**.
3. In the dropdown, to the right of the organization, click **Authorize**.

> **Warning:** The authorization is lost when the token is **regenerated**, its scopes are edited, it expires, an owner revokes it or you leave the organization. Authorize it again after each of these.

### A.7 GitHub Enterprise Server and GitHub Enterprise Cloud with data residency

| Server | Address to give Gebo.ai | Token pages |
| --- | --- | --- |
| github.com | `https://github.com/your-company` | `https://github.com/settings/personal-access-tokens`, `https://github.com/settings/tokens` |
| GitHub Enterprise Cloud with data residency | `https://your-company.ghe.com/your-org` | the same pages on your `ghe.com` host |
| GitHub Enterprise Server | `https://github.your-company.com/your-org` | `https://<your-host>/settings/personal-access-tokens`, `https://<your-host>/settings/tokens` |

- You always give the **web** address: Gebo.ai finds the REST API (`https://<host>/api/v3` on an Enterprise Server, `https://api.<name>.ghe.com` on ghe.com) by itself.
- Fine-grained tokens on GitHub Enterprise Server: public beta from 3.10, generally available from 3.17. On older servers use a classic token.
- Enterprise owners can require approval for fine-grained tokens that reach the enterprise's organizations (A.4).
- Rate limits on an Enterprise Server are those set by its site administrator.
- An Enterprise Server in **private mode** refuses every anonymous call: public access does not work there, use a token.
- A new Enterprise Server uses a self-signed certificate until a trusted one is installed: Gebo.ai refuses it until you trust its certificate authority (D.4).

### A.8 Expiry, rotation, revocation and policies

| Topic | Behaviour |
| --- | --- |
| Expiry | "Upon reaching your token's expiration date, the token is automatically revoked." An expired token cannot be restored: create a new one. GitHub sends an e-mail before a token expires. |
| Unused tokens | GitHub automatically removes personal access tokens that have not been used for a year. |
| Leaked tokens | A token pushed to a public repository or gist is revoked automatically. |
| Rotation | On the token page, regenerate it: the old value stops working at once, so update Gebo.ai immediately (B.5). A regenerated classic token must be authorized for single sign-on again (A.6). |
| Deletion | Settings > Developer settings > Personal access tokens > the token > **Delete**. |
| Organization policies | Organization owners can restrict fine-grained or classic tokens, require approval and set a maximum lifetime (organization **Settings** > **Personal access tokens** > **Settings**). A token that breaks the lifetime policy is refused only for that organization. |

Sources: Token expiration and revocation (https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/token-expiration-and-revocation); Setting a personal access token policy for your organization (https://docs.github.com/en/organizations/managing-programmatic-access-to-your-organization/setting-a-personal-access-token-policy-for-your-organization).

### A.9 Test the token before using it

Run these commands from the Gebo.ai server (see D.3). Put the token in an environment variable so that it does not stay in the shell history (bash: `read -s GH_TOKEN; export GH_TOKEN`), and replace `OWNER` and `REPO`:

```
# 1. who am I? -i also prints the response headers
curl -i -H "Authorization: Bearer $GH_TOKEN" -H "Accept: application/vnd.github+json" \
  https://api.github.com/user
#   look at: the HTTP status, "login" in the body,
#   x-oauth-scopes: repo, read:org, read:project       (classic tokens only)
#   github-authentication-token-expiration: ...        (absent = no expiry)
#   x-ratelimit-limit: 5000
 
# 2. repositories of an organization (private ones included if the token reads them)
curl -s -H "Authorization: Bearer $GH_TOKEN" \
  "https://api.github.com/orgs/OWNER/repos?per_page=100"
 
# 3. one repository (404 = the token cannot see it)
curl -i -H "Authorization: Bearer $GH_TOKEN" https://api.github.com/repos/OWNER/REPO
 
# 4. each part Gebo.ai reads: expect 200
for p in issues pulls releases actions/runs; do
  curl -s -o /dev/null -w "%{http_code} $p\n" -H "Authorization: Bearer $GH_TOKEN" \
    "https://api.github.com/repos/OWNER/REPO/$p?per_page=1"
done
# on 403, print the permission the endpoint needs
curl -s -D - -o /dev/null -H "Authorization: Bearer $GH_TOKEN" \
  https://api.github.com/repos/OWNER/REPO/actions/runs | grep -i x-accepted-github-permissions
 
# 5. discussions and organization Projects (GraphQL answers 200: look for "errors")
curl -s -H "Authorization: Bearer $GH_TOKEN" -X POST https://api.github.com/graphql -d \
 '{"query":"query { repository(owner:\"OWNER\", name:\"REPO\") { hasDiscussionsEnabled } }"}'
curl -s -H "Authorization: Bearer $GH_TOKEN" -X POST https://api.github.com/graphql -d \
 '{"query":"query { organization(login:\"OWNER\") { projectsV2(first:5) { totalCount } } }"}'
 
# 6. the download of the sources, as Gebo.ai does it (nothing is written)
git -c credential.helper= ls-remote \
  "https://x-access-token:${GH_TOKEN}@github.com/OWNER/REPO.git" HEAD
 
# 7. remaining requests (does not consume the limit)
curl -s -H "Authorization: Bearer $GH_TOKEN" https://api.github.com/rate_limit
```

- GitHub Enterprise Server: replace `https://api.github.com` with `https://<your-host>/api/v3`, GraphQL with `https://<your-host>/api/graphql` and `github.com` with your host.
- Clear the variable afterwards (`unset GH_TOKEN`). A token typed inside a URL can end up in the shell history and in process lists.

## Part B. In Gebo.ai: add the GitHub system

### B.1 Open Gebo.ai and the Setup area

Every step of this part is done in the Gebo.ai web interface with a Gebo.ai **administrator** account (a user with the ADMIN role). A normal user does not see the Setup and Admin entries of the side menu.

1. Open a browser on a computer that can reach the Gebo.ai server and go to `http://localhost:12999` (the local installation; on a server use its address, for example `https://gebo.your-company.com`).
2. Sign in with the administrator account. The home page is the chat; the side menu on the left lists **Chat**, **Human in the loop**, **Notifications**, **Setup**, **Admin** and **Api Keys/MCP**. If the side menu is collapsed, open it with the menu button (three lines) at the top left.
3. Click **Setup** (address `http://localhost:12999/ui/admin-setup`). The page **Choose a setup section** shows the setup groups as tabs: *Platform*, *AI Models, agents & interoperability*, *Security*, *Enterprise integrations*, *Knowledge & chat*, *External search*. Each tab shows how many of its sections are already completed (for example *5/11*).
4. Open the tab **Enterprise integrations** ("Filesystems and enterprise systems whose contents can be indexed"). A green tick marks the sections that already have at least one system configured; the pencil icon marks those still to do.
5. Click the section **GitHub integration** ("GitHub and GitHub Enterprise Server: the sources, issues, pull requests, discussions, releases, action logs and projects of the chosen owners and repositories"). The page shows the breadcrumb *Setup home > GitHub integration*, the link **Back to setup home page** and the panel **Setup company GitHub systems** with the button **+ GitHub system** and the table of the systems already configured.

> **Note:** If the section **GitHub integration** is missing from the tab, the module of this integration is not installed in your Gebo.ai edition or deployment: ask whoever installed Gebo.ai.

The table of the systems has the columns **Config code**, **Description** and **Server address** (the address of the GitHub API the system calls), and an **Edit system** button on each row.

### B.2 Create the GitHub system

Click **+ GitHub system**. The dialog **Create GitHub system configuration** opens, with the buttons **Create** (enabled when the form is valid) and **Cancel**.

| Field | Required | What to enter |
| --- | --- | --- |
| **Access** | yes | **With credentials** (default) or **Public access, without credentials**. Help: "With credentials, Gebo.ai reads what the credentials' account can read, private repositories included. With public access it reads only the public repositories, without Discussions and Actions job logs, which GitHub gives only to a signed-in caller." |
| **Address of the user or organization** | yes | The web address of the owner, as in the browser: `https://github.com/your-company`, `https://your-company.ghe.com/team`, or for an Enterprise Server `https://github.your-company.com/platform`. `https://github.com/orgs/your-company` is accepted too, and so is a repository address (`https://github.com/your-company/app`): the system then reads the repository's owner. Not a settings page. |
| **Personal access token** | one of the two | The token copied in Part A (masked field). Shown only with credentials. Help: "A personal access token of a GitHub account that can read the owner's repositories: it may be read-only and belong to any member, not the owner. A fine-grained token needs the organization as its resource owner and read access to contents, metadata, issues, pull requests, discussions, actions and, at organization level, projects." |
| **Or a stored identity** | one of the two | A token already stored in Gebo.ai for GitHub, "used instead of a typed token". The first entry of the list, **Create new....**, stores a new one (see B.5). |
| **Description** | yes | A name for the system (prefilled "GitHub system"). After a successful address check it becomes "GitHub <owner>" by itself, unless you typed your own. |

#### The address check

When you leave the address, token or identity field, or change the access mode, Gebo.ai checks the address on GitHub ("Checking the address on GitHub...") and shows what it found:

| Line | Meaning |
| --- | --- |
| **Server** | github.com, GitHub Enterprise Cloud with data residency or GitHub Enterprise Server, with its web address. |
| **Owner** | organization or user, with a link and its display name. |
| **Public repositories** | how many public repositories the owner has. |
| **Private repositories** | "read by these credentials" or "none read by these credentials". |
| **Repository** | name and visibility, when the address names a repository. |
| **Read as** | the GitHub login of the token's account. |

Under these lines the check can show warnings (for example a token that reads no private repository, or a classic token without a needed scope) and information messages: the full list, with what to do, is in D.1. At the bottom the dialog reminds: "Gebo.ai reads what the credentials' account can read in GitHub, private repositories included; the knowledge base access then decides who sees it in Gebo.ai."

With public access the dialog says: "Only public repositories are read, without Discussions and Actions job logs; github.com allows 60 requests an hour without credentials."

> **Important:** The address you type is used **by the Gebo.ai server**, not by your browser. When Gebo.ai runs in Docker, `localhost` means the Gebo.ai container itself: to reach a GitHub Enterprise Server on your own computer use `host.docker.internal` (Docker Desktop), and on the same Docker network use the container name.
> Names that exist only in your PC's hosts file, or that resolve only through a VPN running on your PC, are not known to the Gebo.ai server.

### B.3 Click Create: the connection test

When you click **Create**, Gebo.ai stores the credential as an encrypted **identity** (a secret: only its code is written on the system record), then **tests the connection** to GitHub (the same check as the address check above). If the test fails the dialog stays open, shows the error and nothing is saved; fix the values and click **Create** again. If the test passes the dialog closes and the system appears in the table with its generated **Config code**.

> **Tip:** Every later **Save** of the system re-runs the same connectivity test. When a save is refused, read the message: the system is not saved precisely because the credential or the address does not work any more.

A typed token is stored as a **Token** identity with the description *GitHub system <Description> account*; if the test fails, this identity is removed again. Without a token or identity, and without public access, Create answers "No credentials" — "Give a personal access token or an identity, or choose public access". The test results that keep the dialog open are the errors of D.1 (unknown owner, refused token, network or certificate problems); warnings and information messages do not prevent the creation.

> **Warning:** If another GitHub system already reads the same owner on the same server, Gebo.ai warns: "The GitHub system <name> already reads <owner> on this server: data sources on both would ingest the same contents twice". Reuse the existing system instead.

### B.4 Edit the system later

In the systems table **Edit system** opens **Editing GitHub system** with the buttons **Save**, **Test connection**, **Cancel** and **Delete**:

| Field | What it is |
| --- | --- |
| **Description** | The name of the system. |
| **Unique Code** | Read-only, generated. |
| **Address of the user or organization** | As in B.2; the address check panel is shown under it. "Leave it empty to give the API address and several owners instead." |
| **API address** | Shown only when the address is empty. "Leave empty for github.com. For a GitHub Enterprise Server, the address of its REST API, for example https://github.example.com/api/v3." |
| **Public access, without credentials** | Reads only public repositories with no token; ticking it clears the identity. |
| **Identity used** | Required with credentials: "The personal access token (classic or fine-grained) of the GitHub account Gebo.ai reads with." **Create new....** stores a new token (B.5). |
| **Owners** / **Other owners** | Shown only without an address: logins, one per line. With public access the owners whose public repositories are read; with a token the owners read besides the token's own account and its organizations. |

A system with an address (what the setup dialog creates, and the recommended way) reads exactly the owner of its address. A system without an address reads the token's own account, every organization the token lists, and the **Other owners**: with a fine-grained token, which lists no organizations, put the organization in **Other owners**.

**Test connection** runs the test without saving and reports, for example, **GitHub connected** — "Connected to https://api.github.com as <login>". **Save** always runs the same test first and saves nothing if it fails.

### B.5 Rotate the token

1. On GitHub regenerate the token, or create a new one with the same permissions (Part A), and copy it. For a classic token in a single sign-on organization, authorize it again (A.6).
2. In Gebo.ai, Setup > GitHub integration > **Edit system** > **Identity used** > **Create new....**: store the new token (B.5) and select it. Or edit the existing identity in the identities administration.
3. Click **Test connection**, then **Save**. The data sources keep working: they refer to the system, not to the token.

#### Store a token as an identity

The entry **Create new....** of **Or a stored identity** (setup dialog) or of **Identity used** (system editor) opens **Creating identity**. Fill **Description** (for example `GitHub your-company token`), keep **Identity type** = **Token**, type in **User** the GitHub login of the token's account (the field is required; Gebo.ai uses only the token to call GitHub) and paste the token in **Token**. Click **Insert**.

> **Note:** GitHub systems accept only **Token** identities. An identity of another type (user name and password, SSH key) is refused with "GitHub accepts a personal access token (token credentials), not <type> credentials".

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* contents of a configured system are read, *how often* they are re-checked and *who* can read them in Gebo.ai. This part creates a GitHub data source and publishes it, so that its contents are converted, indexed and available to the chat.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the dialog **Editing a Knowledge base**, tab **General infos**, type the **Description** (for example "Company knowledge base"). Leave **Used embedding models** empty to use the system default embedding model. The tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**. In **Editing a project or item** type the **Description** (for example "Support and service desk") and click **Save**. The project appears under the knowledge base.

### C.2 Add the GitHub data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+github**. The menu lists one entry per kind of source installed (upload files, file systems, the enterprise systems, MCP servers...).
3. The editor **Sharing GitHub contents** opens with the project already filled in.

The entry **+github** has the tooltip "add a GitHub data source (sources, issues, pull requests, discussions, releases, action logs, projects)".

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete**, and the tabs **Settings**, **Security access settings** and **Logs** (enabled after the first save). Tab **Settings**:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **GitHub system** | yes | The system created in Part B ("Select a GitHub server"). **Create new....** creates a new one from here. It cannot be changed after the first save. |
| **Add a repository from its address** | no | Only for a new data source. Paste a repository address as in the browser (`https://github.com/your-company/app`) and click **Add** (or press Enter): "the GitHub system reading its owner is chosen and the repository is added to the selected contents. An owner address only chooses the system." |
| **Selected GitHub contents** | yes | What to share, chosen in the tree selector below: "Owners (all their repositories and projects), single repositories, or one part of a repository: its sources (or a folder or file of them), issues, pull requests, discussions, releases or action logs, down to a single item". It cannot be changed after the first save. |
| **Contents organization criteria** | no | A few sentences telling the AI how these contents are organized (what a folder, project or space means, naming conventions). The model reads it when it searches: good criteria give better answers. |
| **Contents updates checks schedule** | no | When Gebo.ai re-reads the source to pick up new, changed and deleted contents. Default: "Not scheduled: this source is re-read only when it is published by hand". See C.4. |
| **Open zip attachments** | no | Tick it to read the documents inside zip archives: each file of the archive becomes a document under the archive. Damaged archives, or archives over 4 GB, stay one document. |
| **Contains personal data** | no | Tick it when the contents hold personal data (GDPR/NIS2). Data flows starting from this source are then marked as carrying personal data in the compliance register (Admin > Compliance). |

Example of organization criteria: "Repository platform holds the backend; docs holds the user manual. Issues labelled bug are faults, enhancement are requests. Releases follow semantic versioning."

If no GitHub system reads the owner of an address you add, Gebo.ai warns "No GitHub system" — "No GitHub system reads <owner> on <server>: create one for <address> with the + of the GitHub system field". **Create new....** of **GitHub system** then opens a new system with the owner's address already filled in.

#### Choose the contents in the tree

Click the edit icon (pencil) of **Selected GitHub contents**. The dialog **Choose elements** opens and browses GitHub **live**, with the credential of the system you chose: you see exactly what that account can see.

- **Refresh** reloads the tree from the remote system.
- **Selected elements** lists what you ticked so far; the x on an element removes it.
- **Filter the loaded elements** filters the nodes already loaded (it does not search the remote system: expand the branches first).
- Expand a node with its arrow and tick the elements to share. Ticking a container (a folder, a space, a project) shares everything inside it, including what will be added later.
- Click **OK** to copy the selection into the form, **Cancel** to discard it.

```
<Owner display name> (<login>)      the owner of the system's address
 +-- <repository>
 |    +-- Actions logs                <workflow> > <run> > run summary, job logs
 |    +-- Discussions                 only if enabled on the repository, with a token
 |    +-- Issues                      #<number> <title>
 |    +-- Pull requests               #<number> <title>
 |    +-- Releases                    <release> > notes, assets
 |    +-- Sources                     folders and files of the default branch
 +-- Projects                         only if the token can read them
```

- Ticking the owner shares **all its repositories and its Projects**, including repositories created later.
- Ticking a repository shares all its sections; you can also tick one section, one folder or file of the sources, or a single issue, pull request, discussion or release.
- **Discussions** is missing when the repository has Discussions turned off, and always with public access. **Issues** and **Pull requests** are missing when they are turned off on the repository.
- **Projects** is missing, without any message, when GitHub refuses the Projects to the token (see A.3 and D.1).

#### What becomes a document

| Section | Documents |
| --- | --- |
| **Sources** | Every file of the repository's **default branch** (PDF, Office files, Markdown, code...), read by the document readers. |
| **Issues** | One document per issue: a header with its facts (state, labels, author, dates...), the body and the conversation. |
| **Pull requests** | One document per pull request, with its files, reviews and review comments. |
| **Discussions** | One document per discussion, with its comments. |
| **Releases** | The release notes as a document, and the release assets as files. |
| **Actions logs** | A summary of each workflow run, and the log file of each job. |
| **Projects** | The Projects of the owner and their items. |

#### How the sources are read

- The first publication downloads the repository with a **shallow clone** (only the last commit) of its **default branch**; later publications fetch only the changes. The copy is kept on the Gebo.ai server.
- Only the files of that commit are indexed: **no commit history**, no other branches, no tags. To index another branch use a generic Git data source (*+git repo*, see the Git repositories connection guide).
- **Git LFS** files are not downloaded: Gebo.ai indexes the small text pointer files that Git LFS leaves in the repository instead of the real contents.
- **Submodules** are not downloaded: their folders stay empty. Add each submodule repository to the data source separately.
- Actions logs older than the retention period (90 days by default) are gone from GitHub and cannot be read.

### C.4 Keep the contents up to date (schedule)

By default a data source is read only when you publish it by hand. To re-check it automatically click **Edit schedule** next to *Contents updates checks schedule*. The dialog **When should this source be re-checked?** offers the presets **Never**, **Every hour**, **Nightly**, **Twice a day**, **Working days** and **Once a week**; **Add a rule** combines several rules, and *The week at a glance* shows when the checks will run. Click **Confirm**.

- Hourly, daily and weekly times are resolved in the **time zone of the Gebo.ai server**, shown under the week view (for example *Europe/Rome*).
- A scheduled check reads only what changed: unchanged contents are skipped, changed ones are re-indexed, contents deleted at the source are removed from the knowledge base.
- Choose the frequency with the load on GitHub in mind: big sources are better checked at night.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source. The fieldset **Who can read its contents** decides which Gebo.ai users and groups see the documents of this source in their chats.

- **As the parent**: the data source follows the list of its project and changes when the project list changes. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name* and click **Add to the list**; tick **Read** for each entry. With an empty list only the administrators reach the data source.
- The list is applied to the folders and documents **when the source is published**; a later change reaches the documents already indexed at the next publication.

> **Security:** GitHub permissions are **not** copied into Gebo.ai: Gebo.ai reads everything the token can read (private repositories included), and this list is the only thing that decides who reads those documents in Gebo.ai.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears at once under the project in the knowledge base tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!** ("Saves and let these contents be available in knowledge base for LLMs"). A publication job starts: Gebo.ai reads the selected contents, converts them to text, splits them into chunks and indexes them for semantic and full-text search.
3. The **Publishing log** window follows the job: *Published content configuration*, *Start date/time*, *End date/time* and *Status*. The tab **Processes stats** shows, for each phase (Analyzing documents list, Documents tokenization, Semantic indexing...), the received, processed, error, discarded and deleted documents; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. A status *Not processed completely* or error counts above zero mean that some contents could not be read: open **Publication log** and see Part D.
5. Close the log and expand the data source in the tree: the indexed contents are listed under it.

> **Note:** The screenshots of this section come from an earlier release with a horizontal top menu instead of the side menu; the windows and their contents are unchanged. The tab **Logs** of the data source keeps the history of its ingestion jobs.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**. The default chat profile searches every knowledge base you can access; a chat profile limited to some knowledge bases is configured in *Admin > Rag chat profiles*.
2. Ask a question whose answer is only in the GitHub contents you published, for example: "Which open issues of the platform repository mention the login page?" or "What changed in the last release?".
3. The answer quotes the contents and cites them. Under the answer, **Found docs** lists the documents used (open them with their link) and **AI Called functions** lists the search tools the AI used.

> **Note:** Live search: as soon as one GitHub system exists, the AI can also search GitHub directly: **GitHub Code Search** (code of the default branch, files under 384 KB; not available with public access), **GitHub Issues and Pull Requests Search** (by words, number, state, labels, author, assignee, dates) and **GitHub Discussions Search** (not available with public access). Each search stays within the owner of its system and runs with the system's token, independently of the knowledge bases: who may use external search tools is set in the external search access settings. "Assigned to me" means assigned to the token's GitHub account, not to the person chatting.

### C.8 Change or remove the data source

- Open the data source from the tree to change its description, criteria, schedule or access list, then **Save** (and **Publish!** to apply an access-list change to the documents already indexed).
- The system and the selected contents cannot be changed after the first save: to share different contents create another data source.
- **Delete** removes the data source together with its documents, their vectors and its ingestion records. The contents in the remote system are never touched: Gebo.ai only reads.

## Part D. Troubleshooting

### D.1 GitHub-specific problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Not a web address (http or https)", "names no user or organization", "is a GitHub page, not a user, organization or repository" | The address is not the page of an owner or a repository (for example `https://github.com/settings/tokens`). | Paste the owner page (`https://github.com/your-company`) or a repository page. |
| "No GitHub user or organization <owner> on <server>" | Typo in the owner, or the owner does not exist on that server. | Open the address in the browser and copy it from there. |
| "No repository <r> of <owner> the token can see" (public access: "No public repository <r> of <owner>") | GitHub answers 404 for private repositories the caller cannot see. | Give the account access, add the repository to the fine-grained token, or use credentials. |
| "Give a personal access token or an identity, or choose public access" / "The GitHub credentials are missing" | No token and no identity. | Type the token or choose an identity. |
| "GitHub accepts a personal access token (token credentials), not <type> credentials" | An identity of another type was chosen. | Store the token as a **Token** identity (B.5). |
| "Something went wrong reading the stored credentials" | The stored identity cannot be read any more. | Store the token again and select the new identity. |
| "GitHub refused the token (401): check the personal access token of the GitHub system, it may be expired or revoked" | Token mistyped, expired, regenerated, deleted, or revoked automatically. | Create or regenerate the token (Part A) and update the identity (B.5). |
| "The GitHub token cannot read this content (403): check its scopes or permissions, or the organization's token policy" | Missing permission or scope; the organization blocks this kind of token; fine-grained token pending approval. | Add the permission (A.3, A.5); ask the owner to approve the token (A.4) or to allow it. |
| "The organization uses single sign-on and the token is not authorized for it (403)" / warning "Single sign-on" | Classic token not authorized for the organization's SAML single sign-on: only public repositories are read. | Configure SSO > Authorize (A.6), or open the authorization address in the message (valid one hour). |
| Warning "The token reads no private repository of <o> (it may have none)" | Fine-grained token with your personal account as resource owner, or pending approval; classic token without `repo`. | Create the token with the organization as resource owner (A.2), get the approval (A.4), or add `repo`. |
| Warning "The classic token has no repo scope: it reads public repositories only" | Classic token without `repo`. | Regenerate it with `repo`. |
| Warning "The classic token has no read:project scope: the Projects are not read" | Classic token without `read:project`. | Add `read:project`. |
| The **Projects** branch is missing, no message | GitHub refuses the Projects to the token: fine-grained token without the organization permission **Projects**, classic token without `read:project`, a user's Projects with a fine-grained token, or a server without Projects. | Add the permission; for a user's Projects use a classic token with `read:project`. |
| Project items show as "REDACTED" | The token cannot see the repositories the items come from. | Give the account access to those repositories. |
| The **Discussions** branch is missing | Discussions turned off on the repository, or public access. | Turn Discussions on (repository **Settings** > **Features** > **Discussions**) and use a token. |
| Info "<owner> is a user other than the token's account" | The address names another user: its public repositories are read, and the private ones the token's account collaborates on. | Expected. |
| "The GitHub server at <server> asks every caller to sign in" / public access answers 401 | An Enterprise Server in private mode refuses anonymous calls. | Use a token. |
| "GitHub gives this content only to a signed-in caller (403)" / "Job logs cannot be read with public access" | Discussions, job logs and code search need a token. | Use a token. |
| Warning "<owner> has no public repository: public access reads nothing of it" | Public access on an owner with only private repositories. | Use a token. |
| "GitHub API rate limit exceeded (403\|429): it resets at <time>" | Primary limit used up: 60 an hour without a token, 5,000 an hour with one, shared with every tool using the same account. | Wait for the reset time; use a token; schedule big publications at night. |
| "GitHub secondary rate limit (429): too many requests in a short time" | Too many requests in a short time. | Wait a few minutes; avoid publishing many large data sources at the same time. |
| "Not found on GitHub (404): it may have been deleted, or the token cannot see it" | Item deleted, repository renamed or moved, or access removed. | Check on GitHub; share the contents again with a new data source. |
| "No GitHub REST API at this address (404)" | Wrong **API address** in a system without address. | Enterprise Server: `https://<host>/api/v3`; or use the owner address instead. |
| "Gone from GitHub (410): a job log past its retention, or a disabled feature" | Actions logs deleted after their retention period (90 days by default). | Expected. Owners can change the retention in the Actions settings. |
| 403 "...IP allow list enabled, and your IP address is not permitted..." | The organization or enterprise has an IP allow list. | Ask the owner to add the public address the Gebo.ai server uses to reach GitHub. |
| 403 on every call right after several 401 | GitHub temporarily blocks an account after repeated bad credentials. | Wait, then use the correct token. |
| Calls refused for one organization only, the token works elsewhere | Organization policy: maximum lifetime, classic tokens restricted, approval required. | Create a token that complies with the policy (A.8). |
| The publication of the sources is slow or fills the disk | Big repository: the sources are downloaded to the Gebo.ai server. | Select only the sections or folders you need; check the free disk space. |
| Files contain `version https://git-lfs.github.com/spec/v1` instead of their contents | Git LFS files are not downloaded. | Expected: Gebo.ai indexes the pointer files. |

Every GitHub system message can also appear in the **Publication log** of a publication, next to the content that could not be read.

### D.2 Network, certificates and general problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Unknown host" / the host cannot be resolved | The Gebo.ai server cannot resolve the name (`localhost` from inside Docker, a name only in your PC's hosts file or VPN). | Use a DNS name the server resolves, the container name on a shared Docker network, or `host.docker.internal` for a service on the Docker host. Test from the server (D.3). |
| "Cannot connect" / connection refused / timeout | Wrong port, firewall, GitHub down, an outbound proxy is required. | Test the address with curl from the Gebo.ai server or container (D.3). For a corporate proxy start Gebo.ai with `-Dhttps.proxyHost=proxy.your-company.com -Dhttps.proxyPort=3128 -Dhttp.nonProxyHosts="localhost\|*.internal"` in `JAVA_TOOL_OPTIONS`. |
| TLS error: "PKIX path building failed" / "unable to find valid certification path" | GitHub uses a self-signed certificate or one signed by an internal certificate authority that the Java runtime of Gebo.ai does not trust. | Import the CA certificate into a truststore and start Gebo.ai with `-Djavax.net.ssl.trustStore=/certs/truststore.p12 -Djavax.net.ssl.trustStorePassword=...` (see D.4). Never disable certificate checks. |
| TLS error: "No subject alternative names matching ..." | The certificate does not contain the host name typed in Gebo.ai. | Use the host name written in the certificate, or have the certificate reissued with that name. |
| The save of the system is refused although nothing changed | Every save re-tests the connection: the credential expired or was revoked, or the remote system is unreachable now. | Read the message, renew the credential (Part A), update the identity, save again. |
| Publication status *Not processed completely*, error counts above zero | Some contents could not be read (permissions removed, files too big or damaged, remote errors). | Open the tab **Publication log** of the Publishing log window (or the tab **Logs** of the data source) and read the messages; fix the cause and publish again. Contents already indexed are not deleted by a read failure. |
| The chat does not find the contents | The source was saved but not published; the publication is still running; the chat profile does not include the knowledge base; the user is not in the access list. | Check the Publishing log status, the chat profile (Admin > Rag chat profiles) and the Security access settings of the data source (C.5). |
| Only some calls fail behind a proxy | Besides `github.com` and `api.github.com`, downloads (release assets, logs, archives) are redirected to other GitHub hosts. | Allow outbound HTTPS to the GitHub hosts listed at `https://api.github.com/meta`, or test a release asset download through the proxy. |

### D.3 Test from the Gebo.ai server

Most connection problems are network problems of the **server**, not of your browser. Run the tests from the machine or container where Gebo.ai runs, so that DNS, proxy and certificates are the same Gebo.ai uses. With the Docker installation:

```
# open a shell in the Gebo.ai container (local Docker installation)
docker exec -it gebo-monolith-gebo.ai-1 sh
# then, inside the container:
curl -sv -H "Authorization: Bearer <TOKEN>" https://api.github.com/user
# if curl is missing in the image, use a curl container on the same Docker network:
docker run --rm --network <gebo-network> curlimages/curl:latest \
  -sv https://api.github.com/user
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
- More detail: raise the log level of the `ai.gebo.github` package to DEBUG (Spring Boot property `logging.level.ai.gebo.github=DEBUG`, for example as the environment variable `LOGGING_LEVEL_AI_GEBO_GITHUB=DEBUG`). Credentials are never written to the logs.
- The tab **Logs** of the data source and the **Publication log** of each publication keep the per-content messages.

Reading the result of the D.3 test: **200** with your login means token and network are fine, look at the permissions (A.3, A.9); without a token the answer is **401** "Requires authentication", which still proves that network and TLS work; with a token, **401** means the token; **403** permissions, policies, single sign-on or rate limit (read the message); **404** on an Enterprise Server the address (use `https://<host>/api/v3/user`); no HTTP answer means DNS, port, proxy or certificate.

## URL references

Every address of GitHub used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of GitHub

| Page | Address | How to get there |
| --- | --- | --- |
| Your profile settings | https://github.com/settings/profile | profile picture > **Settings** (A.2) |
| Developer settings | https://github.com/settings/apps | **Settings** > **Developer settings** at the bottom of the left sidebar (A.2) |
| Fine-grained tokens (list, edit, regenerate, delete) | https://github.com/settings/personal-access-tokens | **Developer settings** > **Personal access tokens** > **Fine-grained tokens** (A.2, A.8) |
| New fine-grained token | https://github.com/settings/personal-access-tokens/new | **Fine-grained tokens** > **Generate new token** (A.2) |
| New fine-grained token, pre-filled for Gebo.ai (example) | `https://github.com/settings/personal-access-tokens/new?name=Gebo.ai+knowledge+base&target_name=<your-org>&expires_in=90&contents=read&issues=read&pull_requests=read&discussions=read&actions=read&metadata=read&organization_projects=read` | the URL parameters of the tip in A.3; repository access is still chosen in the form |
| Tokens (classic) (list, Configure SSO, delete) | https://github.com/settings/tokens | **Developer settings** > **Personal access tokens** > **Tokens (classic)** (A.5, A.6) |
| New classic token | https://github.com/settings/tokens/new | **Tokens (classic)** > **Generate new token** > **Generate new token (classic)** (A.5) |
| Your organizations | https://github.com/settings/organizations | profile picture > **Your organizations** (A.4) |
| Owner page (Address of the user or organization in Gebo.ai) | `https://github.com/<owner>` | the user or organization page in the browser; `https://github.com/orgs/<owner>` is accepted too (B.2) |
| Repository page | `https://github.com/<owner>/<repo>` | the repository in the browser (B.2, C.3) |
| Organization settings | `https://github.com/organizations/<org>/settings/profile`<br>Deep link not in the vendor docs. | the organization > **Settings** (A.4) |
| Organization: pending token requests (approve, deny) | `https://github.com/organizations/<org>/settings/personal-access-token-requests`<br>Deep link not in the vendor docs. | organization **Settings** > **Personal access tokens** > **Pending requests** (A.4) |
| Organization: personal access token policies | `https://github.com/organizations/<org>/settings/personal-access-tokens`<br>Deep link not in the vendor docs. | organization **Settings** > **Personal access tokens** > **Settings** (A.8) |
| Organization: IP allow list | `https://github.com/organizations/<org>/settings/security`<br>Deep link and menu path not confirmed by the vendor docs. | organization **Settings** > **Authentication security** > **IP allow list** (D.1) |
| Organization: Actions settings (log retention) | `https://github.com/organizations/<org>/settings/actions`<br>Deep link not in the vendor docs. | organization **Settings** > **Actions** > **General** (D.1) |
| Repository settings (Features > Discussions) | `https://github.com/<owner>/<repo>/settings` | the repository > **Settings** > **Features** > **Discussions** (D.1) |
| GitHub Enterprise Server: token pages | `https://<your-host>/settings/personal-access-tokens` | as on github.com; classic tokens at `https://<your-host>/settings/tokens` (A.7) |
| GitHub Enterprise Server: REST and GraphQL API | `https://<your-host>/api/v3` | found by Gebo.ai from the web address; GraphQL at `https://<your-host>/api/graphql` (A.7, A.9) |
| GitHub Enterprise Cloud with data residency: web and API | `https://<name>.ghe.com` | web address; REST API at `https://api.<name>.ghe.com` (A.7) |
| REST test: who am I (scopes, expiry, rate limit headers) | https://api.github.com/user | curl test 1 of A.9 and D.3; called by Gebo.ai for the token's account |
| REST: repositories of an organization | `https://api.github.com/orgs/<owner>/repos?per_page=100` | curl test 2 of A.9; called by Gebo.ai |
| REST: one repository | `https://api.github.com/repos/<owner>/<repo>` | curl test 3 of A.9; called by Gebo.ai (default branch) |
| REST: issues, pull requests, releases, Actions runs | `https://api.github.com/repos/<owner>/<repo>/issues` | curl test 4 of A.9; also `/pulls`, `/releases`, `/actions/runs`, `/actions/jobs/<id>/logs`, called by Gebo.ai |
| REST: the user's organizations, users, Projects | https://api.github.com/user/orgs | called by Gebo.ai; also `/users/<login>`, `/user/repos`, `/orgs/<org>/projectsV2`, `/users/<login>/projectsV2` |
| REST: code and issue search (live search) | https://api.github.com/search/code | called by the chat's GitHub searches; issues at `/search/issues` |
| GraphQL API (discussions, Projects) | https://api.github.com/graphql | curl test 5 of A.9; called by Gebo.ai |
| REST: rate limit status | https://api.github.com/rate_limit | curl test 7 of A.9 |
| GitHub hosts and IP ranges | https://api.github.com/meta | D.2: hosts to allow behind a proxy |
| Clone address of a repository (Sources) | `https://github.com/<owner>/<repo>.git` | test 6 of A.9: Gebo.ai downloads the sources with the user `x-access-token` and the token |
| Git LFS pointer files (not downloaded) | https://git-lfs.github.com/spec/v1 | the text you find in LFS pointer files (D.1) |
| GitHub status | https://www.githubstatus.com | check before retrying on 5xx |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Managing your personal access tokens | https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/managing-your-personal-access-tokens | fine-grained and classic tokens, limitations, URL parameters (A.1-A.5); pictures of the profile menu and of a new classic token |
| Managing your personal access tokens (GitHub Enterprise Server) | https://docs.github.com/en/enterprise-server@latest/authentication/keeping-your-account-and-data-secure/managing-your-personal-access-tokens | picture of a new fine-grained token (A.2); Enterprise Server tokens (A.7) |
| Permissions required for fine-grained personal access tokens | https://docs.github.com/en/rest/authentication/permissions-required-for-fine-grained-personal-access-tokens | permission of each endpoint (A.3) |
| Scopes for OAuth apps | https://docs.github.com/en/apps/oauth-apps/building-oauth-apps/scopes-for-oauth-apps | classic token scopes (A.5) |
| Authenticating to the REST API | https://docs.github.com/en/rest/authentication/authenticating-to-the-rest-api | Bearer header, token types |
| Managing requests for personal access tokens in your organization | https://docs.github.com/en/organizations/managing-programmatic-access-to-your-organization/managing-requests-for-personal-access-tokens-in-your-organization | approval of fine-grained tokens (A.4) |
| Setting a personal access token policy for your organization | https://docs.github.com/en/organizations/managing-programmatic-access-to-your-organization/setting-a-personal-access-token-policy-for-your-organization | organization policies (A.8); picture of the organization Settings tab |
| Reviewing and revoking personal access tokens in your organization | https://docs.github.com/en/organizations/managing-programmatic-access-to-your-organization/reviewing-and-revoking-personal-access-tokens-in-your-organization | tokens revoked by an owner |
| Authorizing a personal access token for use with SAML single sign-on | https://docs.github.com/en/enterprise-cloud@latest/authentication/authenticating-with-saml-single-sign-on/authorizing-a-personal-access-token-for-use-with-saml-single-sign-on | Configure SSO (A.6); picture of the Configure SSO dropdown |
| Allowing a prebuild to access other repositories | https://docs.github.com/en/codespaces/prebuilding-your-codespaces/allowing-a-prebuild-to-access-other-repositories | picture of Configure SSO next to a new classic token (A.6) |
| Token expiration and revocation | https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/token-expiration-and-revocation | expiry, unused and leaked tokens (A.8) |
| Changelog: expiration options for personal access tokens | https://github.blog/changelog/2021-07-26-expiration-options-for-personal-access-tokens/ | expiry e-mail and expiration header |
| Changelog: fine-grained PATs generally available | https://github.blog/changelog/2025-03-18-fine-grained-pats-are-now-generally-available/ | approval flow on by default (A.4) |
| Changelog: GraphQL improvements for fine-grained PATs | https://github.blog/changelog/2023-04-27-graphql-improvements-for-fine-grained-pats-and-github-apps | GraphQL with fine-grained tokens |
| Changelog: GitHub Enterprise Server 3.10 release candidate | https://github.blog/changelog/2023-08-08-the-github-enterprise-server-3-10-release-candidate-is-available | fine-grained tokens in beta on GHES 3.10 (A.1, A.7) |
| GitHub Enterprise Server 3.21 release notes | https://docs.github.com/en/enterprise-server@3.21/admin/release-notes | fine-grained tokens on GHES |
| Changelog: Git password authentication is shutting down | https://github.blog/changelog/2021-08-12-git-password-authentication-is-shutting-down/ | passwords refused for Git |
| About GitHub Enterprise Cloud with data residency | https://docs.github.com/en/enterprise-cloud@latest/admin/data-residency | ghe.com addresses (A.7) |
| REST API quickstart (GitHub Enterprise Server) | https://docs.github.com/en/enterprise-server@latest/rest/quickstart | `/api/v3` address (A.7) |
| Forming calls with GraphQL | https://docs.github.com/en/graphql/guides/forming-calls-with-graphql | GraphQL tokens and endpoint |
| Forming calls with GraphQL (GitHub Enterprise Server) | https://docs.github.com/en/enterprise-server@latest/graphql/guides/forming-calls-with-graphql | `/api/graphql` address (A.9) |
| Enabling private mode (GitHub Enterprise Server) | https://docs.github.com/en/enterprise-server@latest/admin/configuring-settings/hardening-security-for-your-enterprise/enabling-private-mode | anonymous calls refused (A.7, D.1) |
| Configuring TLS (GitHub Enterprise Server) | https://docs.github.com/en/enterprise-server@3.0/admin/configuration/configuring-network-settings/configuring-tls | self-signed certificate of a new server (A.7) |
| Configuring rate limits (GitHub Enterprise Server) | https://docs.github.com/en/enterprise-server@latest/admin/configuring-settings/configuring-user-applications-for-your-enterprise/configuring-rate-limits | rate limits set by the site administrator (A.7) |
| Configuring rate limits (GitHub Enterprise Server 3.0) | https://docs.github.com/en/enterprise-server@3.0/admin/configuration/configuring-your-enterprise/configuring-rate-limits | same, older version |
| Rate limits for the REST API | https://docs.github.com/en/rest/using-the-rest-api/rate-limits-for-the-rest-api | 60 and 5,000 requests an hour, secondary limits (D.1) |
| Rate limits and query limits for the GraphQL API | https://docs.github.com/en/graphql/overview/rate-limits-and-query-limits-for-the-graphql-api | GraphQL limits |
| Troubleshooting the REST API | https://docs.github.com/en/rest/using-the-rest-api/troubleshooting-the-rest-api | 404 for existing resources, missing results |
| List organizations for the authenticated user | https://docs.github.com/en/rest/orgs/orgs#list-organizations-for-the-authenticated-user (https://docs.github.com/en/rest/orgs/orgs) | empty list for fine-grained tokens (A.2) |
| List organization repositories | https://docs.github.com/en/rest/repos/repos#list-organization-repositories (https://docs.github.com/en/rest/repos/repos) | repositories of an organization |
| List repositories for a user | https://docs.github.com/en/rest/repos/repos#list-repositories-for-a-user (https://docs.github.com/en/rest/repos/repos) | public repositories only |
| Get a repository | https://docs.github.com/en/rest/repos/repos#get-a-repository (https://docs.github.com/en/rest/repos/repos) | default branch |
| List projects for a user | https://docs.github.com/en/rest/projects/projects#list-projects-for-user (https://docs.github.com/en/rest/projects/projects) | user Projects |
| List projects for an organization | https://docs.github.com/en/rest/projects/projects#list-projects-for-organization (https://docs.github.com/en/rest/projects/projects) | organization Projects |
| Using the API to manage Projects | https://docs.github.com/en/issues/planning-and-tracking-with-projects/automating-your-project/using-the-api-to-manage-projects | Projects with GraphQL |
| REST API for search | https://docs.github.com/en/rest/search/search | code and issue search (C.7) |
| List workflow runs for a repository | https://docs.github.com/en/rest/actions/workflow-runs#list-workflow-runs-for-a-repository (https://docs.github.com/en/rest/actions/workflow-runs) | Actions runs |
| Download workflow run logs | https://docs.github.com/en/rest/actions/workflow-runs#download-workflow-run-logs (https://docs.github.com/en/rest/actions/workflow-runs) | Actions logs |
| REST API for Actions artifacts | https://docs.github.com/en/rest/actions/artifacts | retention of logs and artifacts |
| Using workflow run logs | https://docs.github.com/en/actions/how-tos/monitor-workflows/use-workflow-run-logs | the job logs Gebo.ai reads |
| Configuring the retention period for Actions artifacts and logs in your organization | https://docs.github.com/en/organizations/managing-organization-settings/configuring-the-retention-period-for-github-actions-artifacts-and-logs-in-your-organization | 90 days by default (C, D.1) |
| Enabling or disabling GitHub Discussions for a repository | https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/enabling-features-for-your-repository/enabling-or-disabling-github-discussions-for-a-repository | Discussions branch missing (D.1) |
| Managing allowed IP addresses for your organization | https://docs.github.com/en/enterprise-cloud@latest/organizations/keeping-your-organization-secure/managing-security-settings-for-your-organization/managing-allowed-ip-addresses-for-your-organization | IP allow list (D.1) |
| Changelog: source IP removed from IP allow list errors | https://github.blog/changelog/2023-08-07-removal-of-source-ip-addresses-from-api-error-messages-related-to-ip-allow-lists | the 403 IP allow list message (D.1) |
| Troubleshooting cloning errors | https://docs.github.com/en/repositories/creating-and-managing-repositories/troubleshooting-cloning-errors | Git errors on the download of the sources |
| Registering a GitHub App | https://docs.github.com/en/apps/creating-github-apps/registering-a-github-app/registering-a-github-app | GitHub Apps (alternative not used by Gebo.ai) |
| Installing your own GitHub App | https://docs.github.com/en/apps/using-github-apps/installing-your-own-github-app | GitHub Apps (alternative not used by Gebo.ai) |
| Generating an installation access token for a GitHub App | https://docs.github.com/en/apps/creating-github-apps/authenticating-with-a-github-app/generating-an-installation-access-token-for-a-github-app | GitHub Apps (alternative not used by Gebo.ai) |
| List repositories accessible to the app installation | https://docs.github.com/en/rest/apps/installations#list-repositories-accessible-to-the-app-installation (https://docs.github.com/en/rest/apps/installations) | GitHub Apps (alternative not used by Gebo.ai) |
| Community discussion 56320 | https://github.com/orgs/community/discussions/56320 | 403 "Resource not accessible by personal access token" |
| Community discussion 164432 | https://github.com/orgs/community/discussions/164432 | 403 "Resource not accessible by personal access token" |
| Community discussion 160497 | https://github.com/orgs/community/discussions/160497 | Git 403 "Write access to repository not granted" |
| Community discussion 68516 | https://github.com/orgs/community/discussions/68516 | password authentication removed for Git |
| Community discussion 191185 | https://github.com/orgs/community/discussions/191185 | 403 IP allow list |
| create-pull-request issue 1791 | https://redirect.github.com/peter-evans/create-pull-request/issues/1791 | Git 403 with a fine-grained token |
| GitHub Desktop pull request 8910 | https://github.com/desktop/desktop/pull/8910 | 403 SAML enforcement message |
| KodeKloud notes: PAT SSO authorization | https://notes.kodekloud.com/docs/GitHub-Administration-Certification/Monitoring-and-Optimization/Demo-PAT-SSO-Authorization/page | 403 SAML enforcement |
| lock-threads issue 48 | https://github.com/dessant/lock-threads/issues/48 | secondary rate limit message (D.1) |
| ServiceNow community: GitHub 403 IP address not permitted | https://www.servicenow.com/community/developer-forum/github-integration-403-forbidden-ip-address-not-permitted-error/m-p/3116536 | the 403 IP allow list message (D.1) |
| SSL certificate problem: self-signed certificate in chain (Atlassian KB) | https://confluence.atlassian.com/bbkb/ssl-certificate-problem-self-signed-certificate-in-certificate-chain-error-in-git-1224773006.html | Git certificate errors (D.2) |
| Adding a corporate or self-signed CA to Git | https://learn.microsoft.com/en-us/archive/blogs/phkelley/adding-a-corporate-or-self-signed-certificate-authority-to-git-exes-store | Git certificate errors (D.2) |
| SonarSource community: PKIX path building failed with GitHub | https://community.sonarsource.com/t/github-authentication-produces-the-following-error-message-pkix-path-building-failed/138693 | Java certificate errors (D.2, D.4) |
| Unable to connect to SSL services due to PKIX path building failed | https://support.atlassian.com/atlassian-knowledge-base/kb/unable-to-connect-to-ssl-services-due-to-pkix-path-building-failed-error/ | Java certificate errors (D.4) |
| git-config: http.proxy | https://git-scm.com/docs/git-config#Documentation/git-config.txt-httpproxy (https://git-scm.com/docs/git-config) | proxy for Git (D.2) |
| Git Credential Manager: network configuration | https://github.com/ekmixon/Git-Credential-Manager-Core/blob/main/docs/netconfig.md | proxy variables for Git (D.2) |
| Java networking properties | https://docs.oracle.com/en/java/javase/21/core/java-networking.html | proxy for the Java runtime (D.2) |
| Java Secure Socket Extension (JSSE) reference | https://docs.oracle.com/en/java/javase/21/security/java-secure-socket-extension-jsse-reference-guide.html | truststore properties (D.4) |
