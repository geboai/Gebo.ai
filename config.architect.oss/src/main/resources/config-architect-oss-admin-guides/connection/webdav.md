# Gebo.ai: WebDAV connection guide

Index the files of Nextcloud, ownCloud, OpenCloud, Pydio Cells, Seafile, ONLYOFFICE Workspace, Synology and other WebDAV servers in Gebo.ai knowledge bases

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

The WebDAV integration reads folders and files from any server that speaks WebDAV, the file-access protocol built into most file-sharing platforms. Gebo.ai turns the files into documents of a knowledge base; once published, the chat answers questions with them and cites them.

| Item | Details |
| --- | --- |
| What Gebo.ai reads | The folders and files under the WebDAV address you configure (the **Base internet address**). Every file you share becomes a document of the knowledge base (PDF, Office files, text and the other formats Gebo.ai reads). |
| How it reads | Standard WebDAV requests over HTTP or HTTPS: `PROPFIND` with `Depth: 0` to test the address, `PROPFIND` with `Depth: 1` to list a folder, `GET` to download a file. Gebo.ai **only reads**: it never creates, changes or deletes files. |
| Servers covered by this guide | Nextcloud, ownCloud 10, OpenCloud (and ownCloud Infinite Scale), Pydio Cells, Seafile (SeafDAV), ONLYOFFICE Workspace, Synology DSM WebDAV Server, and other WebDAV servers (Apache, IIS...). |
| Credential | A user name and a password. For every product of this guide use the method **Basic (username + password)** with an **app password**, **app token** or **personal access token** as the password where the product offers one (Part A). |
| Not supported | ONLYOFFICE DocSpace (it has no WebDAV server). Servers that accept **only** `Authorization: Bearer` tokens (single sign-on access tokens): see "Choose the authentication method" below. There is no option to open zip archives in WebDAV data sources. |
| What Gebo.ai sees | Exactly what the account can read under the base address. Use a dedicated account that can read only the folders to share. |
| Live search in the chat | None. The chat uses the WebDAV contents only after they are published in a knowledge base (Part C). |

> **Security:** Gebo.ai reads everything the account can read under the base address. Create a **dedicated account** (for example `gebo-reader`), give it read access only to the folders to share, and use an **app password or token** instead of the account password: you can revoke it at any time without touching the account.
> Gebo.ai only reads, but the credential itself may allow writing. Where the server allows it, grant read-only permissions (for example a read-only shared folder permission on Synology).

### Choose the authentication method

The dialog of Part B offers five authentication methods. What Gebo.ai really sends with each one:

| Method in Gebo.ai | What Gebo.ai sends | Use it for |
| --- | --- | --- |
| **Basic (username + password)** | The user name and password on every request, from the first one (HTTP Basic authentication). | **Recommended for every product of this guide**, with the app password, app token or personal access token as the password. Always over HTTPS. |
| **Digest** | The user name and password as Basic on the first request too, then Digest if the server asks for it. The password therefore also travels Basic-encoded. | Only servers that require Digest. Use HTTPS. Never for Seafile, which refuses Digest. |
| **NTLM (Windows)** | Basic on the first request too, then NTLM if the server asks for it. The NTLM credentials are sent **without a Windows domain**. | Windows servers with Windows-integrated authentication (IIS). Whether `DOMAIN\user` in **User name** works is not verified: test it. Use Basic over HTTPS when the server allows it. |
| **Bearer token** | Not an `Authorization: Bearer` header. The token is sent as the **password** of the **User**, and only after the server answers *401* asking for Basic or Digest authentication. If **User** is empty, nothing is sent. | Not recommended. It works only on servers that ask for Basic or Digest and accept the token as a password, and there **Basic** works too. |
| **No authentication** | No credentials. | Public or anonymous WebDAV shares. |

> **Important:** The on-screen **Authentication type legenda** lists *OpenCloud / ownCloud Infinite Scale (oCIS)* under **Bearer token**. Do not follow it: with its default settings OpenCloud asks only for a Bearer token, so the Bearer token mode of Gebo.ai never sends the token and the connection test fails with *401*. Single sign-on access tokens also expire within minutes and Gebo.ai does not renew them.
> For OpenCloud and oCIS use **Basic** with the user name and an **App Token** as the password (A.5). For Nextcloud or ownCloud with single sign-on, use **Basic** with an app password (A.3, A.4).

### Before you start

- Access to the WebDAV server as the account Gebo.ai will use (to create its app password or token), and, for some products, an administrator of the server (Seafile and Synology must enable WebDAV; Pydio Cells tokens are created in the admin console).
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).
- The WebDAV address **as the Gebo.ai server reaches it** (Part A tells where to find it for each product).
- Network access from the Gebo.ai server to the WebDAV server (HTTPS port 443, or the port the server uses, for example 5006 on Synology). If the server uses a certificate of an internal authority or a self-signed certificate, see D.4.

## Part A. In the WebDAV server: address and credential

### A.1 Summary by product

Find your product, follow its sub-chapter, and note the two things you need in Part B: the WebDAV address (**Base internet address**) and the credential.

| Product | WebDAV address (Base internet address) | Credential to use | Method in Gebo.ai |
| --- | --- | --- | --- |
| **Nextcloud** (A.3) | `https://<host>/remote.php/dav/files/<user-id>/` (add the web root, for example `/nextcloud`, if Nextcloud is not at the domain root) | **Login** + **app password** | **Basic** |
| **ownCloud 10** (A.4) | `https://<host>/remote.php/dav/files/<user>/` (older form: `/remote.php/webdav/`) | user name + **app passcode** | **Basic** |
| **OpenCloud**, oCIS (A.5) | `https://<host>/dav/spaces/<space-id>/`, one address per Space | user name (or UUID) + **App Token** | **Basic** (not Bearer token) |
| **Pydio Cells** (A.6) | `https://<host>/dav/` or `https://<host>/dav/<workspace-slug>/` | login + **Personal Access Token** (or password) | **Basic** |
| **Seafile** (A.7) | `https://<host>/seafdav/` | email or login ID + account password, or **WebDAV password** (required with 2FA) | **Basic** (never Digest) |
| **ONLYOFFICE Workspace** (A.8) | `https://<portal>/webdav/` | portal login + password | **Basic** |
| ONLYOFFICE DocSpace | no WebDAV server | not supported | - |
| **Synology DSM** (A.9) | `https://<nas>:5006/` or `https://<nas>:5006/<shared-folder>/` | DSM account + password (no app passwords) | **Basic**, over HTTPS |
| **Other servers** (A.10) | the URL of the WebDAV folder | as the server requires | **Basic** over HTTPS; NTLM only for Windows authentication |

### A.2 Rules valid for every server

- **Base internet address** is the full URL of a WebDAV **folder** the account can read, with `https://`, the port if not standard and a final `/`. It is not the home page of the web interface: Gebo.ai tests it with a `PROPFIND` request, which must answer *207 Multi-Status*.
- In the Gebo.ai tree this address is the single root, and you can share only what is below it. To limit what Gebo.ai administrators can pick, point it deeper, for example `.../files/gebo-reader/Company/`.
- Type the final address. If the server redirects (for example from `http://` to `https://`, or to add the final `/`), the credentials may not be sent again after the redirect.
- One Gebo.ai system per base address. Several data sources can use the same system; to read another space, server or account, create another system.
- Prefer an **app password or token** over the account password: it is often required (two-factor authentication, single sign-on) and you can revoke it alone.
- Test the address and the credential with `curl` before Part B (A.11). Repeated failed attempts can make the server block the Gebo.ai server's IP address (Nextcloud, Pydio Cells, Synology): fix the credential first, then retry.

### A.3 Nextcloud

WebDAV is part of Nextcloud: no administrator switch is needed. Do these steps signed in as the account Gebo.ai will use (for example `gebo-reader`).

#### Find the WebDAV address

1. Open the **Files** app.
2. Open **Files settings** (in the left navigation of the Files app; its position changes with the version) and choose **WebDAV**. The field **WebDAV URL** shows the address, with a copy icon. The Nextcloud manual says: "You can find the WebDAV URL in Files settings under WebDAV in your Nextcloud account."
3. Copy it as it is and add a final `/`, for example `https://cloud.your-company.com/remote.php/dav/files/gebo-reader/`. Do not type it by hand: the last part is the **user ID**, which can differ from the login name (LDAP, single sign-on). To share only one folder, append it: `.../files/gebo-reader/Company/`.

#### Create an app password

1. Click your avatar (top right) > **Personal settings** > **Security** in the left sidebar, and scroll to the bottom (address `https://<host>/settings/user/security`).
2. In the section **Devices & sessions** type a name in **App name** (for example `Gebo.ai`) and click **Create new app password**.
3. The dialog **New app password** shows **Login** and **Password**, each with a copy icon: "For security reasons this password will only be shown once." Copy both. Use this **Login** as the **User name** in Gebo.ai, and the password as the **Password**.
4. To revoke it later, use the menu next to the app in the **Devices & sessions** list. Nextcloud cannot show a lost app password again: create a new one.

#### Two-factor authentication, single sign-on, administrator settings

- **Two-factor authentication**: "If two-factor authentication is enabled, device-specific passwords are the only way to configure clients". The normal password is refused.
- **Single sign-on**: the app password is a user name and password that work with Basic authentication, also for accounts that sign in through an external identity provider.
- **Token-only setting**: if the administrator set `'token_auth_enforced' => true` in `config.php`, normal passwords are blocked for all clients: use an app password.
- App passwords of the current Nextcloud releases have no expiry date.
- **Brute-force protection**: after failed logins Nextcloud slows down the answers (up to 25 seconds) and then answers *429 Too Many Requests*; the throttling can last up to 24 hours. An administrator can add the Gebo.ai server to **Administration settings > Security > Brute-force IP whitelist** (app *Brute-force settings*) and check it with `occ security:bruteforce:attempts <IP>`. Behind a reverse proxy, set `trusted_proxies` and `forwarded_for_headers`, otherwise every client shares the proxy's address.
- Behind a proxy that terminates HTTPS, set `overwriteprotocol` to `https` (and `overwritehost` / `overwritewebroot` if needed) in `config.php`, so that the addresses Nextcloud returns are correct.
- **Public share links** (`https://<host>/public.php/dav/files/<share-token>`) require a request header that Gebo.ai does not send, so they may be refused with *401*. Use an account with an app password instead.

### A.4 ownCloud 10 (ownCloud Server classic)

WebDAV is built in. For ownCloud Infinite Scale (oCIS) follow A.5 instead.

#### Find the WebDAV address

1. In the **Files** app click **Settings** (gear icon at the lower left of the Files window).
2. Copy the field **WebDAV** ("Use this address to access your Files via WebDAV"). The ownCloud manual does not describe this field: if your version shows it differently, build the address yourself.
3. The address has the form `https://<host>/owncloud/remote.php/dav/files/<user>/` (without `/owncloud` if ownCloud is at the domain root). The older form `https://<host>/owncloud/remote.php/webdav/` also works. Add a final `/`.

#### Create an app passcode

1. User menu > **Settings** > **Security** (address `https://<host>/settings/personal?sectionid=security`).
2. In **App passwords / tokens** type the name in **App name** (for example `Gebo.ai`) and click **Create new app passcode**.
3. ownCloud shows **Username** and **Password / Token** with a **Done** button. Copy both **before** clicking **Done**: the manual warns that afterwards they are no longer discoverable.
4. To revoke it, click the trash icon next to the app name. No confirmation is asked. The **Sessions** section has a **Disconnect** button for each session.

#### Two-factor authentication and administrator settings

- With two-factor authentication, sign in to ownCloud in a browser first and create the app passcode there.
- If the administrator set `'token_auth_enforced' => true`, "all access requests using the user's password are blocked": use an app passcode.
- The OAuth2 app gives Bearer tokens that Gebo.ai cannot use: use an app passcode with **Basic**.
- If the optional **Brute-Force Protection** app is installed, too many failures ban the IP address for a while; the administrator changes it in **Settings > Admin > Security**.
- Behind a proxy that terminates HTTPS, set `overwriteprotocol` and `trusted_proxies`.

### A.5 OpenCloud and ownCloud Infinite Scale (oCIS)

OpenCloud is a fork of ownCloud Infinite Scale and uses the same app tokens (on oCIS the command is `ocis auth-app create`). By default the normal account password does **not** work over WebDAV: only **app tokens** do, sent as the password of Basic authentication.

#### Find the WebDAV address of a Space

1. Account menu (avatar) > **Manage account** > **Preferences**. Under **View options** tick **Show WebDAV information in details view**. The message *Preference saved.* confirms it.
2. Open the Space to share (for example **Spaces** > *Platform Team*, or your Personal space) and open its details panel. It now shows **WebDAV path** and **WebDAV URL**, each with a copy button.
3. Copy **WebDAV URL** and add a final `/`, for example `https://cloud.your-company.com/dav/spaces/<space-id>/`. If you type it by hand, write `$` in a space ID as `%24`.
- Each Space has its own ID: create **one Gebo.ai system per Space** you want to read.
- OpenCloud recommends the `dav/spaces/` addresses; `remote.php/dav/spaces/`, `remote.php/webdav/`, `webdav/` and `dav/` exist only "for legacy reasons and should not be used".

#### Create an App Token

1. Account menu > **Manage account** > **App Tokens** ("Tokens for connecting apps and devices to your account."), then click **+ New**.
2. In the dialog **Create a new app token** type a **Note** (for example `Gebo.ai`), choose the **Expiration date** (required) and click **Confirm**.
3. Copy the token at once: "Your app token has been successfully created. This is the only time it will be displayed, so please make sure to copy it now." Then click **Close**. If you lose it, delete it and create a new one.
4. The **User name** for Gebo.ai is "normally your regular login username. If the identity provider uses autoprovisioning, you must use your UUID instead, which is listed on the Preferences overview page".
5. The **App Tokens** list shows each token with *Created at*, *Expires at* and *Status* (*Active* or *Expired*); the trash icon in **Actions** revokes it. Create a new token and update Gebo.ai (B.5) **before** the expiration date.

Administrators can also create a token from the command line: `opencloud auth-app create --user-name=gebo-reader --expiration=720h` (units `h`, `m`, `s`; the default is `72h`).

> **Warning:** Use **Basic (username + password)** in Gebo.ai, with the App Token as the password, even though the on-screen legend suggests **Bearer token** for OpenCloud and oCIS. With the default settings OpenCloud asks only for a Bearer token, so the Bearer token mode never sends the token and fails with *401*.

#### Administrator settings

- App tokens need the `auth-app` service and `PROXY_ENABLE_APP_AUTH` (default `true`, set it on the proxy service in distributed deployments). On oCIS, older manuals say the `auth-app` service "does not start automatically and must be started manually": check that it runs.
- `PROXY_ENABLE_BASIC_AUTH` (default `false`) would allow normal passwords; OpenCloud says "Only use in development, never in production setups!". Do not enable it for Gebo.ai: use app tokens.

### A.6 Pydio Cells

"Webdav protocol is integrated out of the box in Pydio Cells": there is nothing to enable.

#### The WebDAV address

- All workspaces of the account: `https://<host>/dav/` (for example `https://cells.your-company.com/dav/`, or `http://192.168.0.1:8080/dav/`).
- One workspace: `https://<host>/dav/<workspace-slug>/`, for example `https://cells.your-company.com/dav/personal-files/`. The Cells manual shows no control to copy this address; the slug is usually the last part of the workspace address in the web interface. If unsure, start from `/dav/` and pick the workspace in the Gebo.ai tree.

#### Create a Personal Access Token

Personal Access Tokens "can also be used as the password (in conjunction with username) for all basic-auth based APIs (e.g. webDAV)". They are required for accounts that sign in through an external identity provider without a local password.

1. Cells Enterprise, in the web console: **Cells Console** > **People** > edit the user > tab **Personal Access Tokens**, then click **+**.
2. In **Create a Personal Access Token** fill **Setup a label for this token** (for example `Gebo.ai`), choose the **Expiration model** and **Expires in... (in days)**, then click **CREATE NEW TOKEN**. Copy the token you receive and keep it like a password.
3. **Hard Limit** expires after the set time: create a new token and update Gebo.ai (B.5) before then. **Auto Refresh** extends the expiry each time the token is used before the set time.
4. Cells Home (and Enterprise) from the command line: `./cells admin user token -u gebo-reader -e 30d`. The option `-s node:<NODE_UUID>:r` limits the token to one folder, read-only; whether WebDAV honours such a scope is not verified, so test it.
5. To revoke a token, use its trash icon in the list.
- Behind a reverse proxy, forward all the WebDAV request headers (for example `Depth`): "you must forward webdav related headers along with the forwarded requests".
- Cells Enterprise has **IP Ban** on by default: more than 10 failed attempts within 5 seconds ban the IP address for 10 minutes. The administrator unbans or allow-lists it in **IPBan Service** of the console.

### A.7 Seafile (SeafDAV)

Seafile serves WebDAV through its SeafDAV extension, **disabled by default**. An administrator enables it once.

#### Enable SeafDAV (administrator)

1. Docker deployment: in `.env` set `ENABLE_SEAFDAV=true` (optionally `SEAFDAV_WORKERS=5`).
2. Check `seafdav.conf` (`/opt/seafile-data/seafile/conf/seafdav.conf` with Docker, `/opt/seafile/conf/seafdav.conf` for a binary deployment): `enabled = true`, `port = 8080`, `share_name = /seafdav`, `timeout = 1200`.
3. Binary deployment: publish SeafDAV through the web server. A sketch of the nginx block (see the Seafile manual for the complete one):

```
location /seafdav/ {
    proxy_pass          http://127.0.0.1:8080/seafdav/;
    proxy_set_header    Host $host;
    proxy_set_header    X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header    X-Forwarded-Proto https;
    proxy_read_timeout  1200s;
    client_max_body_size 0;
}
```

4. Restart Seafile: `docker compose restart`, or `./seafile.sh restart`.

#### Enable the WebDAV password (two-factor authentication and single sign-on)

Accounts with **two-factor authentication** cannot use WebDAV at all unless the administrator enables the WebDAV password ("Two factor auth is enabled, no access to webdav."). Accounts that sign in through **single sign-on** have no local password and need it too.

1. Administrator: in `seahub_settings.py` set `ENABLE_WEBDAV_SECRET = True` (optionally `WEBDAV_SECRET_MIN_LENGTH = 8` and `WEBDAV_SECRET_STRENGTH_LEVEL = 1`), then restart Seafile.
2. User: in the Seafile web interface open the avatar menu > **Settings** (profile page) and set the **WebDAV password**. This label comes from community answers, not from the official manual: check it in your version.

#### Address and credential

- Address: `https://<host>/seafdav/` (Docker deployment), or `http(s)://<host>:8080/seafdav/` without the proxy. The path is what `share_name` says. The root lists the libraries the account can access.
- **User name**: the account email, contact email or login ID.
- **Password**: with two-factor authentication, only the WebDAV password works; without it, the account password works, and the WebDAV password too when enabled. Deactivated users are refused.
- SeafDAV accepts **Basic only**: Digest is refused ("Seafile cannot support digest auth, since plain text password is needed."). Always use HTTPS.
- Login protection: after 3 failed logins Seafile asks for a captcha (`LOGIN_ATTEMPT_LIMIT`), and with `FREEZE_USER_ON_LOGIN_FAILED` it freezes the account. Test the credential with curl first (A.11).

### A.8 ONLYOFFICE Workspace (DocSpace not supported)

#### ONLYOFFICE Workspace

- Address: `https://<portal>/webdav/`, for example `https://yourportal.onlyoffice.com/webdav/`.
- Credential: "the login and password that you use to access your portal". Use **Basic**.
- The root lists the sections of the Documents module: *My documents*, *Shared with me*, *Favorites*, *Recent*, *Private Room* (if activated), *Common*, *In projects*, *Trash*. In the Gebo.ai tree tick only the sections or folders to share, not *Trash* or *Recent*.
- The ONLYOFFICE help does not say whether WebDAV is enabled by default: test it with curl (A.11). A browser that opens `/webdav` gets *405*: normal, WebDAV answers WebDAV requests.
- Two-factor authentication, single sign-on and LDAP accounts with WebDAV are not documented. The WebDAV server checks the login and password against the portal, so accounts that need a code or sign in only through single sign-on will probably be refused: use a portal account with a password. Community reports describe problems with LDAP-synchronized users: if you meet them, test with a portal-local user and update Workspace.

#### ONLYOFFICE DocSpace

> **Note:** ONLYOFFICE DocSpace has **no WebDAV server** ("Unfortunately, at the moment, ONLYOFFICE DocSpace does not include a WebDAV server.", ONLYOFFICE staff, April 2024; the DocSpace changelog up to version 4.0.0 mentions none). DocSpace can **connect to** WebDAV storage as a third-party storage, which is the opposite direction. DocSpace cannot be read with the Gebo.ai WebDAV integration.

### A.9 Synology DSM (WebDAV Server package)

Synology serves WebDAV through the **WebDAV Server** package. Synology has **no app passwords**: Gebo.ai uses a DSM account and its password, so create a dedicated, read-only account.

#### Enable WebDAV and prepare the account (administrator)

1. Sign in to DSM with an account of the administrators group.
2. **Package Center**: install **WebDAV Server**.
3. Open **WebDAV Server** > **Settings** > **HTTP/HTTPS**: tick **Enable HTTPS** (default port **5006**; **Enable HTTP** uses 5005). Click **Apply**. Synology recommends HTTPS.
4. Optional, under **Settings** > **Advanced Settings**: **Enable WebDAV log** (messages in Log Center) and **Customize maximum concurrent HTTP connections** (default 150). Gebo.ai does not need **Enable DavDepthInfinity**.
5. Create a dedicated DSM user (for example `gebo-reader`). In **Control Panel** > **Application Privileges** select the WebDAV entry > **Edit** and **Allow** the user (the exact name of the entry is not verified; the privilege can also be limited **By IP**).
6. Give the user **read-only** permission on the shared folders to share (**Control Panel** > **Shared Folder** > **Edit** > **Permissions**).
7. Certificate: **Control Panel** > **Security** > **Certificate**: add one, or **Get a certificate from Let's Encrypt**. With the default self-signed certificate, Gebo.ai refuses the connection until you trust it (D.4).
8. For access from outside your network, forward the port on your router.

> **Warning: Auto Block** also covers WebDAV: a few failed logins can block the **Gebo.ai server's IP address**, and then every publication fails. Add the Gebo.ai server to the allow list: **Control Panel** > **Security** > **Protection** > **Auto Block** > **Allow/Block List** > **Allow List** > **Create** > **Add IP address**.
> "If your Synology NAS device is behind a reverse proxy server, please add the IP address of that reverse proxy server to the allow list."

#### Address and credential

1. The address is the NAS host name with the HTTPS port: `https://nas.your-company.com:5006/`. DSM shows no "WebDAV URL" field.
2. The root lists the shared folders the user may access. To limit Gebo.ai to one shared folder, add it to the address: `https://nas.your-company.com:5006/<shared-folder>/` (check it with curl, A.11).
3. Credential: the DSM user name and password, method **Basic** over HTTPS (Synology does not document which HTTP authentication schemes it accepts). Use the host name written in the certificate, not the IP address.

> **Note:** Two-factor authentication: Synology lists WebDAV Server among the "Services that do not support 2FA but can still be used": WebDAV accepts the DSM password alone even when two-factor authentication is on. Another reason for a dedicated, read-only account.

### A.10 Other WebDAV servers

- Gebo.ai needs a server that answers `PROPFIND` (with `Depth: 0` and `Depth: 1`) and `GET` for the account. Test both with curl (A.11).
- **nginx** with its built-in WebDAV module does **not** implement `PROPFIND` ("WebDAV clients that require additional WebDAV methods to operate will not work with this module"): Gebo.ai gets *405*. Proxy the path to a complete WebDAV server instead.
- **Apache** `mod_dav`: use **Basic** over HTTPS (or **Digest** if the server requires it).
- **IIS WebDAV Publishing** with Windows authentication: **NTLM (Windows)**. Gebo.ai sends NTLM without a domain; whether `DOMAIN\user` in **User name** works is not verified. Where IIS allows Basic authentication over HTTPS, prefer it.
- **Anonymous shares**: **No authentication**.
- A web application firewall (for example ModSecurity with the OWASP Core Rule Set) may refuse `PROPFIND` with *403* or *405*: allow the WebDAV methods for the WebDAV path (D.2).

### A.11 Test the address and the credential

Run these commands from the Gebo.ai server (see D.3), with your base address and credential:

```
# 1. what the server asks for, without credentials: expect 401 and a header such as
#    WWW-Authenticate: Basic realm="..."
curl -i -X PROPFIND -H "Depth: 0" \
  https://cloud.your-company.com/remote.php/dav/files/gebo-reader/
 
# 2. the Gebo.ai connection test (Basic): expect HTTP 207 Multi-Status
curl -i -u 'gebo-reader:<APP_PASSWORD>' -X PROPFIND -H "Depth: 0" \
  https://cloud.your-company.com/remote.php/dav/files/gebo-reader/
 
# 3. the Gebo.ai folder listing: 207 and one <d:response> per file or folder
curl -s -u 'gebo-reader:<APP_PASSWORD>' -X PROPFIND -H "Depth: 1" \
  https://cloud.your-company.com/remote.php/dav/files/gebo-reader/Documents/ | head -50
 
# 4. a file download, as during the publication: expect 200
curl -f -u 'gebo-reader:<APP_PASSWORD>' -o test.pdf \
  https://cloud.your-company.com/remote.php/dav/files/gebo-reader/Documents/test.pdf
```

The same test with the address of each product (step 2):

```
# OpenCloud: user name (or UUID) + App Token
curl -i -u 'gebo-reader:<APP_TOKEN>' -X PROPFIND -H "Depth: 1" \
  "https://cloud.your-company.com/dav/spaces/<space-id>/"
# Pydio Cells: login + Personal Access Token
curl -i -u 'gebo-reader:<TOKEN>' -X PROPFIND -H "Depth: 1" https://cells.your-company.com/dav/
# Seafile: email + account password or WebDAV password
curl -i -u 'gebo-reader@example.com:<PASSWORD>' -X PROPFIND -H "Depth: 1" \
  https://seafile.your-company.com/seafdav/
# ONLYOFFICE Workspace: portal login + password
curl -i -u 'gebo-reader@example.com:<PASSWORD>' -X PROPFIND -H "Depth: 1" \
  https://portal.your-company.com/webdav/
# Synology: DSM user + password
curl -i -u 'gebo-reader:<PASSWORD>' -X PROPFIND -H "Depth: 1" \
  https://nas.your-company.com:5006/
```

- **207 Multi-Status**: address and credential are right.
- **401**: wrong user name or password, normal password where an app password is required, token expired or revoked, IP address blocked by the server.
- Test 1 shows only `WWW-Authenticate: Bearer`: the server wants single sign-on tokens; the Bearer token mode of Gebo.ai cannot work there. Use **Basic** with an app token (OpenCloud), or an app password.
- **403**: the account may not use WebDAV or read that folder, or a firewall blocks `PROPFIND`. **404**: the address is not a WebDAV folder. **405**: the address is not served by WebDAV. **301/302**: type the final address shown in the `Location` header.

## Part B. In Gebo.ai: add the WebDAV system

### B.1 Open Gebo.ai and the Setup area

Every step of this part is done in the Gebo.ai web interface with a Gebo.ai **administrator** account (a user with the ADMIN role). A normal user does not see the Setup and Admin entries of the side menu.

1. Open a browser on a computer that can reach the Gebo.ai server and go to `http://localhost:12999` (the local installation; on a server use its address, for example `https://gebo.your-company.com`).
2. Sign in with the administrator account. The home page is the chat; the side menu on the left lists **Chat**, **Human in the loop**, **Notifications**, **Setup**, **Admin** and **Api Keys/MCP**. If the side menu is collapsed, open it with the menu button (three lines) at the top left.
3. Click **Setup** (address `http://localhost:12999/ui/admin-setup`). The page **Choose a setup section** shows the setup groups as tabs: *Platform*, *AI Models, agents & interoperability*, *Security*, *Enterprise integrations*, *Knowledge & chat*, *External search*. Each tab shows how many of its sections are already completed (for example *5/11*).
4. Open the tab **Enterprise integrations** ("Filesystems and enterprise systems whose contents can be indexed"). A green tick marks the sections that already have at least one system configured; the pencil icon marks those still to do.
5. Click the section **WebDAV integration** ("WebDAV compatible servers: Nextcloud, ownCloud, OpenCloud, Pydio Cells, Seafile/SeafDAV, ONLYOFFICE Workspace, Synology DSM WebDAV Server ..."). The page shows the breadcrumb *Setup home > WebDAV integration*, the link **Back to setup home page** and the panel **Setup company WebDAV systems** with the button **+ WebDAV system** and the table of the systems already configured.

> **Note:** If the section **WebDAV integration** is missing from the tab, the module of this integration is not installed in your Gebo.ai edition or deployment: ask whoever installed Gebo.ai.

The systems table has the columns **Config code**, **Description** and **Auth type**, and an **Edit system** action on each row.

### B.2 Create the WebDAV system

Click **+ WebDAV system**. The dialog **Create WebDAV system configuration** opens, with the buttons **Create** (enabled when the form is valid) and **Cancel**.

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for this server, for example `Company Nextcloud` (prefilled "WebDAV system", max 120 characters). It is also the label of the root of the tree in Part C. |
| **Authentication method** | yes | **No authentication**, **Basic (username + password)** (default), **Digest**, **NTLM (Windows)** or **Bearer token**. Choose **Basic (username + password)** for every product of Part A. The fields below change with it. Help: "Select the authentication method used by the WebDAV server. See known compatible systems below." |
| **Authentication type legenda** | - | Read-only list of known compatible systems for each method. Its **Bearer token** line is not right for OpenCloud and oCIS: see the warning below. |
| **Base internet address** | yes | The WebDAV folder address of Part A, with `https://` and a final `/`, as the Gebo.ai server reaches it. Help: "Base URL for the WebDAV server (e.g. https://webdav.example.com/remote.php/dav/)". For Nextcloud and ownCloud that example is the WebDAV root, not your files: add `files/<user-id>/`. |
| **User name** (Basic, Digest, NTLM) | yes | The account login: for Nextcloud the **Login** shown with the app password, for OpenCloud the user name (or UUID), for Seafile the email or login ID. |
| **Password** (Basic, Digest, NTLM) | yes | The app password, app token or personal access token (A.3 to A.6), otherwise the account password. The field is masked. |
| **User** (Bearer token) | not marked, but fill it | The account login. If it is empty, Gebo.ai sends no credentials at all. |
| **Bearer token** (Bearer token) | yes | The token (masked). See "Choose the authentication method" in the Overview before using this method. |

> **Warning:** The legend suggests **Bearer token** for *OpenCloud / ownCloud Infinite Scale (oCIS)* and for Nextcloud or ownCloud with the *user_oidc* app. In practice the Bearer token mode sends the token only as a password after the server asks for Basic or Digest authentication, which these servers do not do by default. Use **Basic (username + password)** with an app token or app password instead (A.3 to A.5).

> **Important:** The address you type is used **by the Gebo.ai server**, not by your browser. When Gebo.ai runs in Docker, `localhost` means the Gebo.ai container itself: to reach a WebDAV server on your own computer use `host.docker.internal` (Docker Desktop), and on the same Docker network use the container name.
> Names that exist only in your PC's hosts file, or that resolve only through a VPN running on your PC, are not known to the Gebo.ai server.

### B.3 Click Create: the connection test

When you click **Create**, Gebo.ai stores the credential as an encrypted **identity** (a secret: only its code is written on the system record), then **tests the connection** to the WebDAV server: a `PROPFIND` request with `Depth: 0` on the **Base internet address**, which must answer *207 Multi-Status*. If the test fails the dialog stays open, shows the error and nothing is saved; fix the values and click **Create** again. If the test passes the dialog closes and the system appears in the table with its generated **Config code**.

> **Tip:** Every later **Save** of the system re-runs the same connectivity test. When a save is refused, read the message: the system is not saved precisely because the credential or the address does not work any more.

With **No authentication** no identity is stored. The errors the test can show:

| Title | Detail | Usual cause |
| --- | --- | --- |
| Cannot connect to WebDAV server | Check the base URI and credentials. Unexpected response (401 Unauthorized) | wrong user name or password; normal password where an app password is required; Bearer token mode (see the warning above); **User** empty; IP address blocked by the server |
| Cannot connect to WebDAV server | Check the base URI and credentials. Unexpected response (403 Forbidden) | the account may not use WebDAV (Synology Application Privileges) or read the folder; a firewall refuses `PROPFIND` |
| Cannot connect to WebDAV server | Check the base URI and credentials. Unexpected response (404 Not Found) | the address is not a WebDAV folder: user ID, web root, space ID, `/seafdav` or workspace slug wrong |
| Cannot connect to WebDAV server | Check the base URI and credentials. Unexpected response (405 Method Not Allowed) | the address is not served by WebDAV, or a proxy refuses `PROPFIND` |
| Cannot connect to WebDAV server | Check the base URI and credentials. + a network message, for example `UnknownHostException`, `Connection refused` or `Connect timed out` | DNS, port, firewall, server down (see the note on addresses above) |
| Cannot connect to WebDAV server | Check the base URI and credentials. PKIX path building failed ... unable to find valid certification path to requested target | certificate not trusted by Gebo.ai (D.4) |
| Wrong credential format | This authentication method requires username+password credentials / Bearer token authentication requires token credentials | the identity chosen in the editor does not match the method (B.4) |
| No credentials inserted | The WebDAV credentials are missing | an authentication method without its credentials |
| No base URI configured | The WebDAV base URI is missing | empty address |
| Gebo.ai secret credentials access error | Something went wrong in the system credentials storing system, or Credential decrypt error | the stored credential cannot be read: create the identity again; check the logs (D.5) |
| Cannot access WebDAV | an unexpected error message | see the logs (D.5) |

### B.4 Edit the system later

In the systems table **Edit system** opens **Editing WebDAV system** with the buttons **Save**, **Cancel** and **Delete**, the tabs **General settings** and **Security settings**, and the fields **Description**, **Unique Code** (read-only), **Base internet address**, **Authentication method** and **Identity used**. **Save** re-runs the connection test and refuses to save if it fails.

- **Identity used** lists the stored WebDAV credentials (required unless *No authentication*). The action to create a new one opens the identity editor with the right type: **User name** and **Password** for Basic, Digest and NTLM; **User** and **Token** for Bearer token.
- If you change **Authentication method**, choose an identity of the matching type, otherwise the save fails with *Wrong credential format*.

### B.5 Rotate the app password or token

1. In the WebDAV server create a new app password or token (Part A). Keep the old one for now.
2. In Gebo.ai, Setup > WebDAV integration > **Edit system** > **Identity used**: create a new identity with the new password or token and select it.
3. Click **Save**: the connection test runs with the new credential. The data sources keep working: they refer to the system, not to the credential.
4. Revoke the old app password or token in the WebDAV server. For tokens with an expiration date (OpenCloud, Pydio Cells Hard Limit), do this before the date.

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* contents of a configured system are read, *how often* they are re-checked and *who* can read them in Gebo.ai. This part creates a WebDAV data source and publishes it, so that its contents are converted, indexed and available to the chat.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the dialog **Editing a Knowledge base**, tab **General infos**, type the **Description** (for example "Company knowledge base"). Leave **Used embedding models** empty to use the system default embedding model. The tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**. In **Editing a project or item** type the **Description** (for example "Support and service desk") and click **Save**. The project appears under the knowledge base.

### C.2 Add the WebDAV data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+webdav**. The menu lists one entry per kind of source installed (upload files, file systems, the enterprise systems, MCP servers...).
3. The editor **Sharing WebDAV contents** opens with the project already filled in.

The tooltip of **+webdav** reads "add a WebDAV compatible server data source (Nextcloud, ownCloud, OpenCloud...)".

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete**, and the tabs **Settings**, **Security access settings** and **Logs** (enabled after the first save). Tab **Settings**:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **WebDAV system** | yes | The system created in Part B ("Select a WebDAV server"). It cannot be changed after the first save. |
| **Selected WebDAV folders/files** | yes | The folders and files to share ("Shared WebDAV contents"), chosen in the tree selector below. It cannot be changed after the first save. |
| **Folders and files organization criteria** | no | A few sentences telling the AI how these contents are organized (what a folder, project or space means, naming conventions). The model reads it when it searches: good criteria give better answers. |
| **Contents updates checks schedule** | no | When Gebo.ai re-reads the source to pick up new, changed and deleted contents. Default: "Not scheduled: this source is re-read only when it is published by hand". See C.4. |
| **Contains personal data** | no | Tick it when the contents hold personal data (GDPR/NIS2). Data flows starting from this source are then marked as carrying personal data in the compliance register (Admin > Compliance). |

There is no option to open zip archives in this data source. Example of organization criteria: "Policies holds the approved company policies, one folder per department; Projects has one folder per customer; files ending in -draft are not approved yet."

#### Choose the folders and files in the tree

Click the edit icon (pencil) of **Selected WebDAV folders/files**. The dialog **Choose elements** opens and browses the WebDAV server **live**, with the credential of the system you chose: you see exactly what that account can see.

- **Refresh** reloads the tree from the remote system.
- **Selected elements** lists what you ticked so far; the x on an element removes it.
- **Filter the loaded elements** filters the nodes already loaded (it does not search the remote system: expand the branches first).
- Expand a node with its arrow and tick the elements to share. Ticking a container (a folder, a space, a project) shares everything inside it, including what will be added later.
- Click **OK** to copy the selection into the form, **Cancel** to discard it.

```
<Description of the system>          the single root: the Base internet address
 +-- <folder>                         expanded with PROPFIND Depth 1
 |    +-- <sub-folder>
 |    |    +-- <file>
 |    +-- <file>
 +-- <file>
```

- The tree has one root, named after the **Description** of the system: the **Base internet address**. You can only share what is below it.
- Ticking a folder shares its files and sub-folders, including those added later.
- If a folder cannot be listed (permission, deleted, proxy problem), the tree shows the warning *WebDAV path with no object found*. Test that folder with curl (A.11, test 3).
- If the base address no longer exists, the root is still shown but cannot be expanded: fix the address in the system (B.4).
- Nextcloud, ownCloud and OpenCloud: what you see is the content of the account, including what was shared with it. ONLYOFFICE Workspace: do not tick *Trash* or *Recent*.

#### What becomes a document

- Each file under the selected folders becomes a document, read by the document readers of Gebo.ai; the folders keep their structure in the knowledge base tree.
- The citations in the chat point to the file in the data source.
- A read failure of one file is reported in the publication log and does not stop the others.

### C.4 Keep the contents up to date (schedule)

By default a data source is read only when you publish it by hand. To re-check it automatically click **Edit schedule** next to *Contents updates checks schedule*. The dialog **When should this source be re-checked?** offers the presets **Never**, **Every hour**, **Nightly**, **Twice a day**, **Working days** and **Once a week**; **Add a rule** combines several rules, and *The week at a glance* shows when the checks will run. Click **Confirm**.

- Hourly, daily and weekly times are resolved in the **time zone of the Gebo.ai server**, shown under the week view (for example *Europe/Rome*).
- A scheduled check reads only what changed: unchanged contents are skipped, changed ones are re-indexed, contents deleted at the source are removed from the knowledge base.
- Choose the frequency with the load on the WebDAV server in mind: big sources are better checked at night.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source. The fieldset **Who can read its contents** decides which Gebo.ai users and groups see the documents of this source in their chats.

- **As the parent**: the data source follows the list of its project and changes when the project list changes. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name* and click **Add to the list**; tick **Read** for each entry. With an empty list only the administrators reach the data source.
- The list is applied to the folders and documents **when the source is published**; a later change reaches the documents already indexed at the next publication.

> **Security:** The permissions and shares of the WebDAV server are **not** copied into Gebo.ai: Gebo.ai reads everything the account can read under the base address, and this list is the only thing that decides who reads those documents in Gebo.ai.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears at once under the project in the knowledge base tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!** ("Saves and let these contents be available in knowledge base for LLMs"). A publication job starts: Gebo.ai reads the selected contents, converts them to text, splits them into chunks and indexes them for semantic and full-text search.
3. The **Publishing log** window follows the job: *Published content configuration*, *Start date/time*, *End date/time* and *Status*. The tab **Processes stats** shows, for each phase (Analyzing documents list, Documents tokenization, Semantic indexing...), the received, processed, error, discarded and deleted documents; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. A status *Not processed completely* or error counts above zero mean that some contents could not be read: open **Publication log** and see Part D.
5. Close the log and expand the data source in the tree: the indexed contents are listed under it.

> **Note:** The screenshots of this section come from an earlier release with a horizontal top menu instead of the side menu; the windows and their contents are unchanged. The tab **Logs** of the data source keeps the history of its ingestion jobs.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**. The default chat profile searches every knowledge base you can access; a chat profile limited to some knowledge bases is configured in *Admin > Rag chat profiles*.
2. Ask a question whose answer is only in the the WebDAV server contents you published, for example: "What does the travel expenses policy say about hotel costs?" or "Summarize the latest project status report in the Projects folder".
3. The answer quotes the contents and cites them. Under the answer, **Found docs** lists the documents used (open them with their link) and **AI Called functions** lists the search tools the AI used.

> **Note:** There is no live search for WebDAV: the AI cannot browse the WebDAV server from the chat. New or changed files reach the chat after the next publication or scheduled check.

### C.8 Change or remove the data source

- Open the data source from the tree to change its description, criteria, schedule or access list, then **Save** (and **Publish!** to apply an access-list change to the documents already indexed).
- The system and the selected contents cannot be changed after the first save: to share different contents create another data source.
- **Delete** removes the data source together with its documents, their vectors and its ingestion records. The contents in the remote system are never touched: Gebo.ai only reads.

## Part D. Troubleshooting

### D.1 WebDAV problems by product

#### Gebo.ai messages and authentication methods

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Cannot connect to WebDAV server" with *401 Unauthorized* on Create or Save | Wrong user name or password; normal password where the server requires an app password (two-factor authentication, token-only settings); **User** empty in Bearer token mode; server that asks only for Bearer tokens; IP address throttled or blocked. | Use **Basic** with an app password or token and the login the server shows with it (Part A). Run the curl tests of A.11. See the product tables below. |
| *401* only with **Bearer token**, while **Basic** with the same token works | The Bearer token mode sends the token only after the server asks for Basic or Digest authentication. | Use **Basic (username + password)**, token as the password. |
| Bearer token mode stops working after a few minutes | Single sign-on access tokens are short-lived and Gebo.ai does not renew them. | Use **Basic** with an app password or app token. |
| *403 Forbidden* | The account may not use WebDAV or read the folder; a web application firewall refuses `PROPFIND`. | Give the permission (Synology: A.9); allow the WebDAV methods (D.2). |
| *404 Not Found* | The address is not a WebDAV folder: user ID instead of login name (Nextcloud), web root missing, wrong space ID (OpenCloud), wrong `/seafdav` path (Seafile), wrong workspace slug (Pydio Cells). | Copy the address from the server (Part A); test it with curl. |
| *405 Method Not Allowed* | The address is not served by WebDAV, or a proxy or static web server does not accept `PROPFIND`. | Use the WebDAV address; proxy it to the real WebDAV server; allow `PROPFIND` (D.2). |
| *301* or *302*, or the test fails although the browser opens the address | `http://` redirected to `https://`, missing final `/`, or a browser address instead of the WebDAV one. After a redirect the credentials may not be sent again. | Type the final `https://` address with the final `/`. |
| "Wrong credential format" | The identity chosen in **Identity used** does not match the method (a token identity with Basic, a user name and password identity with Bearer token). | Choose or create an identity of the right type (B.4). |
| Tree warning *WebDAV path with no object found* | Listing that folder failed: permission, folder deleted or renamed, proxy problem. | Test the folder with curl, `PROPFIND` with `Depth: 1` (A.11). |
| The root of the tree cannot be expanded | The base address no longer exists, or the credential was revoked. | Edit the system (B.4): fix the address or rotate the credential (B.5). |
| **Digest** or **NTLM (Windows)** chosen, but the server log shows Basic logins | Gebo.ai also sends Basic authentication on the first request with these methods. | Always use HTTPS. Prefer **Basic**. |
| **NTLM (Windows)** refused | Gebo.ai sends NTLM without a Windows domain. | Try the user name forms your server accepts (not verified), or enable Basic authentication over HTTPS on the server. |
| The publication used to work, now every file fails | App password or token revoked or expired; account disabled; IP address blocked after failures. | Test with curl (A.11); rotate the credential (B.5); unblock the Gebo.ai server (product tables below). |

#### Nextcloud

| Symptom | Cause | Fix |
| --- | --- | --- |
| *401* with the correct normal password | Two-factor authentication, or `token_auth_enforced` set to `true`. | Create an app password and use it as the password (A.3). |
| *401* with an app password | Wrong user name (use the **Login** shown in the *New app password* dialog), or the app password was revoked. | Create a new one; use the Login and the address copied from Nextcloud. |
| *429 Too Many Requests*, or answers slow down after failed attempts | Brute-force protection: up to 25 seconds of delay, then *429*; throttling up to 24 hours. | Wait, or have the administrator add the Gebo.ai server to **Brute-force IP whitelist**; check with `occ security:bruteforce:attempts <IP>`. Behind a proxy set `trusted_proxies` and `forwarded_for_headers`. |
| *404* | User ID differs from the login name, web root (`/nextcloud`) missing, typo. | Copy the address from **Files settings** > **WebDAV**. |
| *401* on a public share link | Public share links need a request header that Gebo.ai does not send. | Use an account with an app password instead of a public link. |
| Large files stop at 1 GB behind nginx | `proxy_buffering` / `proxy_max_temp_file_size` of the front proxy. | Disable `proxy_buffering` or raise `proxy_max_temp_file_size`. |
| *504* timeouts | nginx `fastcgi_read_timeout`, PHP `max_execution_time`. | Raise them. |
| Addresses in the answers have the wrong scheme or host behind a proxy | `overwriteprotocol`, `overwritehost`, `overwritewebroot` not set. | Set them in `config.php`. |

#### ownCloud 10

| Symptom | Cause | Fix |
| --- | --- | --- |
| *401* with the correct password | Two-factor authentication or `token_auth_enforced`. | Use an app passcode (A.4). |
| Login refused for a while after failures | The optional Brute-Force Protection app bans the IP address. | Wait for the ban period; the administrator changes it in **Settings > Admin > Security**. |
| *404* | Wrong user part or web root. | Copy the address from **Files** > **Settings** > **WebDAV**. |
| Wrong `http`/`https` in the answers behind a proxy | `overwriteprotocol` / `trusted_proxies` missing. | Set them. |

#### OpenCloud and oCIS

| Symptom | Cause | Fix |
| --- | --- | --- |
| *401* with the account password | Passwords are not accepted over WebDAV by default. | Create an App Token and use it as the password (A.5). Do not enable `PROXY_ENABLE_BASIC_AUTH` in production. |
| *401* with a token in **Bearer token** mode | The server asks only for a Bearer token, so Gebo.ai never sends it. | Switch to **Basic (username + password)** with the token as the password. |
| *401* with a token in **Basic** mode | Token expired or deleted; wrong user name (the UUID is needed with autoprovisioning). | Check *Status* in **App Tokens**; create a new token; use the UUID from **Preferences**. |
| *401* for every token login | `auth-app` service not running, or `PROXY_ENABLE_APP_AUTH=false`. | Start `auth-app`; set the variable on the proxy service. |
| *404* | Wrong space ID, typo in a legacy path, `$` not written as `%24`. | Copy **WebDAV URL** from the details panel of the Space. |

#### Pydio Cells

| Symptom | Cause | Fix |
| --- | --- | --- |
| *401* | Wrong login or password; single sign-on user without a local password; token expired (Hard Limit). | Use a Personal Access Token as the password; check *Expires* in the token list. |
| Sudden refusals from the Gebo.ai server (Enterprise) | **IP Ban**: more than 10 attempts within 5 seconds ban the IP address for 10 minutes. | Unban or allow-list the Gebo.ai server in **IPBan Service** of the console. |
| Account locked after repeated wrong credentials | The user is locked after about 10 failures (community report). | `./cells admin user unlock -u gebo-reader`. |
| *404* or empty listing | Wrong workspace slug. | Use `https://<host>/dav/` and pick the workspace in the tree. |
| `PROPFIND` fails only through the reverse proxy | WebDAV headers (`Depth`...) not forwarded. | Forward all request headers. |

#### Seafile

| Symptom | Cause | Fix |
| --- | --- | --- |
| Connection refused, or *404* on `/seafdav/` | SeafDAV not enabled, or `share_name` and the proxy path differ. | `ENABLE_SEAFDAV=true` / `enabled = true`, align the paths, restart (A.7). |
| *401* for a user with two-factor authentication | Two-factor authentication blocks WebDAV unless the WebDAV password is enabled. | Administrator: `ENABLE_WEBDAV_SECRET = True`; the user sets a WebDAV password and Gebo.ai uses it. |
| *401* for a single sign-on user | No local password. | Same as above. |
| *401* with **Digest** | SeafDAV accepts only Basic. | Use **Basic (username + password)**. |
| *401* and a seahub error mentioning "constance_config" in the Seafile log | A Seafile settings or database problem (community report). | Update Seafile; `ENABLE_SETTINGS_VIA_WEB = False` was reported as a partial fix. |
| Captcha requested or account frozen | `LOGIN_ATTEMPT_LIMIT` (3) reached; `FREEZE_USER_ON_LOGIN_FAILED`. | Fix the credential; the administrator reactivates the user. |
| Slow publication of many files | SeafDAV handles files one by one; WebDAV suits occasional access. | Expected. Raise `SEAFDAV_WORKERS` and `timeout`; schedule the checks at night. |

#### ONLYOFFICE Workspace

| Symptom | Cause | Fix |
| --- | --- | --- |
| A browser opening `/webdav` gets *405* | WebDAV answers WebDAV requests, not a browser page. | Normal: test with curl `PROPFIND` (A.11). |
| Login refused, or *500* "insufficient rights" on the root | Reported with LDAP-synchronized users (unresolved community report); accounts with two-factor authentication or single sign-on only. | Test with a portal-local user with a password; update Workspace. |
| DocSpace address refused | DocSpace has no WebDAV server. | Not supported (A.8). |

#### Synology DSM

| Symptom | Cause | Fix |
| --- | --- | --- |
| Connection refused or timeout on 5005/5006 | WebDAV Server not installed, HTTP/HTTPS not enabled, firewall or port forwarding missing. | A.9 steps 2, 3 and 8. |
| The Gebo.ai server is suddenly refused after failures | **Auto Block** blocked its IP address. | Remove the block and add the Gebo.ai server (or the reverse proxy) to the **Allow List** (A.9). |
| *401* or *403* with the correct credentials | No WebDAV application privilege, or no permission on the shared folder. | **Application Privileges** > **Allow**; shared folder permissions. |
| Certificate error (PKIX) | Default self-signed DSM certificate. | Let's Encrypt certificate, or trust the NAS certificate authority in Gebo.ai (D.4). |
| Wrong characters in file names | Client not using UTF-8. | Gebo.ai uses UTF-8; check the names on the NAS. |

### D.2 Network, proxies, certificates and general problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| "Unknown host" / the host cannot be resolved | The Gebo.ai server cannot resolve the name (`localhost` from inside Docker, a name only in your PC's hosts file or VPN). | Use a DNS name the server resolves, the container name on a shared Docker network, or `host.docker.internal` for a service on the Docker host. Test from the server (D.3). |
| "Cannot connect" / connection refused / timeout | Wrong port, firewall, the WebDAV server down, an outbound proxy is required. | Test the address with curl from the Gebo.ai server or container (D.3). For a corporate proxy start Gebo.ai with `-Dhttps.proxyHost=proxy.your-company.com -Dhttps.proxyPort=3128 -Dhttp.nonProxyHosts="localhost\|*.internal"` in `JAVA_TOOL_OPTIONS`. |
| TLS error: "PKIX path building failed" / "unable to find valid certification path" | the WebDAV server uses a self-signed certificate or one signed by an internal certificate authority that the Java runtime of Gebo.ai does not trust. | Import the CA certificate into a truststore and start Gebo.ai with `-Djavax.net.ssl.trustStore=/certs/truststore.p12 -Djavax.net.ssl.trustStorePassword=...` (see D.4). Never disable certificate checks. |
| TLS error: "No subject alternative names matching ..." | The certificate does not contain the host name typed in Gebo.ai. | Use the host name written in the certificate, or have the certificate reissued with that name. |
| The save of the system is refused although nothing changed | Every save re-tests the connection: the credential expired or was revoked, or the remote system is unreachable now. | Read the message, renew the credential (Part A), update the identity, save again. |
| Publication status *Not processed completely*, error counts above zero | Some contents could not be read (permissions removed, files too big or damaged, remote errors). | Open the tab **Publication log** of the Publishing log window (or the tab **Logs** of the data source) and read the messages; fix the cause and publish again. Contents already indexed are not deleted by a read failure. |
| The chat does not find the contents | The source was saved but not published; the publication is still running; the chat profile does not include the knowledge base; the user is not in the access list. | Check the Publishing log status, the chat profile (Admin > Rag chat profiles) and the Security access settings of the data source (C.5). |
| *405* on `PROPFIND` through nginx | nginx serves the path itself (static files or its built-in WebDAV module, which has no `PROPFIND`). | Proxy the path to the real WebDAV server with `proxy_pass`. |
| *403* (sometimes *405*) on `PROPFIND`, ModSecurity rule 911100 "Method is not allowed by policy" | The OWASP Core Rule Set allows only `GET HEAD POST OPTIONS` by default. | Add the WebDAV methods (`PROPFIND`...) to `tx.allowed_methods` (rule 900200 in `crs-setup.conf`) for the WebDAV path. |
| Every client is throttled together, or *401* loops | The proxy hides the client address from the brute-force protection (Nextcloud) or Auto Block (Synology). | Nextcloud: `trusted_proxies` and `forwarded_for_headers`; Synology: allow-list the proxy. |
| `PROPFIND` fails only through the proxy | The proxy strips WebDAV headers such as `Depth`. | Forward all request headers. |
| Addresses in the answers use `http://` or an internal host | The server does not know it is behind a proxy. | Nextcloud `overwriteprotocol` / `overwritehost` / `overwritewebroot`; ownCloud `overwriteprotocol`. |
| *413*, or large files truncated | Proxy body or buffer limits (nginx `client_max_body_size`, `proxy_max_temp_file_size`; Apache `LimitRequestBody`, 1 GiB by default since 2.4.54). | Raise or disable the limits for the WebDAV path. |
| *504* | Proxy read timeout. | Raise `proxy_read_timeout` (the Seafile sample uses 1200s). |

### D.3 Test from the Gebo.ai server

Most connection problems are network problems of the **server**, not of your browser. Run the tests from the machine or container where Gebo.ai runs, so that DNS, proxy and certificates are the same Gebo.ai uses. With the Docker installation:

```
# open a shell in the Gebo.ai container (local Docker installation)
docker exec -it gebo-monolith-gebo.ai-1 sh
# then, inside the container:
curl -i -u 'gebo-reader:<SECRET>' -X PROPFIND -H "Depth: 0" <BASE_ADDRESS>
# if curl is missing in the image, use a curl container on the same Docker network:
docker run --rm --network <gebo-network> curlimages/curl:latest \
  -i -u 'gebo-reader:<SECRET>' \
  -X PROPFIND -H "Depth: 0" <BASE_ADDRESS>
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
- More detail: raise the log level of the `ai.gebo.webdavcms` package to DEBUG (Spring Boot property `logging.level.ai.gebo.webdavcms=DEBUG`, for example as the environment variable `LOGGING_LEVEL_AI_GEBO_WEBDAVCMS=DEBUG`). Credentials are never written to the logs.
- The tab **Logs** of the data source and the **Publication log** of each publication keep the per-content messages.

Reading the result: **207** means address, credential and network are fine, look at the folder permissions; **401** the credential or the method (look at the `WWW-Authenticate` header); **403** the permissions or a firewall; **404** the address; **405** not a WebDAV address; no HTTP answer means DNS, port or certificate. To see the certificate the server sends: `openssl s_client -connect cloud.your-company.com:443 -servername cloud.your-company.com -showcerts </dev/null`.

## URL references

Every address of the WebDAV servers used in this guide, written out in full so that it can be opened, copied or checked even on paper. Each page name starts with the product. Values between angle brackets (`<host>`, `<user-id>`, `<space-id>`...) are your own; add the web root (for example `/nextcloud`) when the product is not at the domain root. The "How to get there" column gives the menu path that reaches the same page when a direct link does not open it. On every WebDAV address Gebo.ai sends `PROPFIND` with `Depth: 0` (connection test), `PROPFIND` with `Depth: 1` (folder listing) and `GET` (file download), as the curl tests of A.11 do.

### Pages of the WebDAV servers

| Page | Address | How to get there |
| --- | --- | --- |
| Nextcloud: Sign in | `https://<host>/login`<br>path not given in the Nextcloud documentation | the Nextcloud address in a browser |
| Nextcloud: Files app, Files settings > WebDAV (WebDAV URL) | `https://<host>/apps/files/`<br>path not given in the Nextcloud documentation | **Files** app > **Files settings** (left navigation) > **WebDAV** |
| Nextcloud: Personal settings > Security (Devices & sessions, app passwords) | `https://<host>/settings/user/security`<br>path from the Nextcloud source, not given in the documentation | avatar > **Personal settings** > **Security** |
| Nextcloud: Administration settings > Security (Brute-force IP whitelist) | `https://<host>/settings/admin/security`<br>path not given in the Nextcloud documentation | avatar > **Administration settings** > **Security** (app *Brute-force settings*) |
| Nextcloud: WebDAV address of the account | `https://<host>/remote.php/dav/files/<user-id>/`<br>Base internet address of A.3 | copy it from **Files settings** > **WebDAV** |
| Nextcloud: WebDAV of a public share link | `https://<host>/public.php/dav/files/<share-token>`<br>may be refused with 401 (A.3) | the share link of a file or folder |
| ownCloud 10: Sign in | `https://<host>/` | the ownCloud address in a browser |
| ownCloud 10: Files app, Settings (WebDAV field) | `https://<host>/index.php/apps/files/`<br>path not given in the ownCloud documentation | **Files** app > **Settings** (gear icon at the lower left) |
| ownCloud 10: Settings > Security (app passcodes, sessions) | `https://<host>/settings/personal?sectionid=security`<br>path from the ownCloud source, not given in the documentation | user menu > **Settings** > **Security** |
| ownCloud 10: Settings > Admin > Security (Brute-Force Protection) | `https://<host>/settings/admin?sectionid=security`<br>path not given in the ownCloud documentation | user menu > **Settings** > **Admin** > **Security** |
| ownCloud 10: WebDAV address of the account | `https://<host>/remote.php/dav/files/<user>/`<br>older form: `https://<host>/remote.php/webdav/` | copy it from **Files** > **Settings** > **WebDAV** |
| OpenCloud: Sign in | `https://<host>/` | the OpenCloud address in a browser |
| OpenCloud: Manage account (Preferences, App Tokens) | `https://<host>/account`<br>path not given in the OpenCloud documentation | avatar > **Manage account** > **Preferences** or **App Tokens** |
| OpenCloud: Spaces (details panel, WebDAV URL) | `https://<host>/files/spaces/projects`<br>path not given in the OpenCloud documentation | left menu **Spaces** > the Space > details panel |
| OpenCloud: WebDAV address of a Space | `https://<host>/dav/spaces/<space-id>/`<br>legacy forms, not to use: `/remote.php/dav/spaces/`, `/remote.php/webdav/`, `/webdav/`, `/dav/` | copy **WebDAV URL** from the details panel of the Space |
| Pydio Cells: Sign in | `https://<host>/login`<br>path not given in the Pydio documentation | the Cells address in a browser |
| Pydio Cells: Cells Console > People (Personal Access Tokens) | `https://<host>/admin/idm/users`<br>path not given in the Pydio documentation | **Cells Console** > **People** > edit the user > tab **Personal Access Tokens** |
| Pydio Cells: Cells Console (IPBan Service) | `https://<host>/admin`<br>path not given in the Pydio documentation | **Cells Console** > **IPBan Service** (Enterprise) |
| Pydio Cells: WebDAV address | `https://<host>/dav/` | all workspaces; one workspace: `https://<host>/dav/<workspace-slug>/` |
| Seafile: Sign in | `https://<host>/accounts/login/`<br>path not given in the Seafile documentation | the Seafile address in a browser |
| Seafile: Settings (profile page, WebDAV password) | `https://<host>/profile/`<br>path and label from community answers, not from the Seafile manual | avatar menu > **Settings** |
| Seafile: WebDAV address (SeafDAV) | `https://<host>/seafdav/`<br>without the proxy: `http://<host>:8080/seafdav/` | the path set by `share_name` |
| ONLYOFFICE Workspace: Sign in | `https://<portal>/` | the portal address in a browser |
| ONLYOFFICE Workspace: WebDAV address | `https://<portal>/webdav/`<br>a browser opening it gets 405 (A.8) | not shown in the web interface |
| Synology DSM: Sign in (desktop) | `https://<nas>:5001/`<br>default DSM HTTPS port; the DSM pages below have no address of their own | the DSM address in a browser |
| Synology DSM: Package Center (WebDAV Server) | `https://<nas>:5001/`<br>reached from the DSM desktop | DSM main menu > **Package Center** |
| Synology DSM: WebDAV Server > Settings (HTTP/HTTPS, Advanced Settings) | `https://<nas>:5001/`<br>reached from the DSM desktop | DSM main menu > **WebDAV Server** > **Settings** |
| Synology DSM: Application Privileges (WebDAV) | `https://<nas>:5001/`<br>reached from the DSM desktop; the name of the WebDAV entry is not verified | **Control Panel** > **Application Privileges** > the WebDAV entry > **Edit** |
| Synology DSM: Shared Folder permissions | `https://<nas>:5001/`<br>reached from the DSM desktop | **Control Panel** > **Shared Folder** > **Edit** > **Permissions** |
| Synology DSM: Certificate | `https://<nas>:5001/`<br>reached from the DSM desktop | **Control Panel** > **Security** > **Certificate** |
| Synology DSM: Auto Block allow list | `https://<nas>:5001/`<br>reached from the DSM desktop | **Control Panel** > **Security** > **Protection** > **Auto Block** > **Allow/Block List** |
| Synology DSM: WebDAV address | `https://<nas>:5006/` | HTTPS port 5006 (HTTP: 5005); one shared folder: `https://<nas>:5006/<shared-folder>/` |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Nextcloud: accessing files using WebDAV | https://docs.nextcloud.com/server/latest/user_manual/en/files/access_webdav.html | WebDAV URL, app passwords; picture of Files settings > WebDAV |
| Nextcloud: manage connected browsers and devices | https://docs.nextcloud.com/server/latest/user_manual/en/session_management.html | app passwords, two-factor authentication; pictures of Create new app password and of the New app password dialog |
| Nextcloud WebDAV basics (developer manual) | https://docs.nextcloud.com/server/latest/developer_manual/client_apis/WebDAV/basic.html | authentication, public shares |
| Nextcloud brute-force protection | https://docs.nextcloud.com/server/latest/admin_manual/configuration_server/bruteforce_configuration.html | throttling, IP whitelist, occ command |
| Nextcloud reverse proxy configuration | https://docs.nextcloud.com/server/latest/admin_manual/configuration_server/reverse_proxy_configuration.html | trusted_proxies, overwrite settings |
| Nextcloud big file uploads | https://docs.nextcloud.com/server/latest/admin_manual/configuration_files/big_file_upload_configuration.html | proxy buffering and timeouts (D.1) |
| Nextcloud config.sample.php | https://github.com/nextcloud/server/blob/master/config/config.sample.php | token_auth_enforced, overwrite settings |
| ownCloud: access WebDAV | https://doc.owncloud.com/server/11.1/classic_ui/files/access_webdav.html | WebDAV addresses |
| ownCloud: navigating the web interface | https://doc.owncloud.com/server/10.16/classic_ui/files/webgui/navigating.html | the Files Settings gear |
| ownCloud: personal settings, security | https://doc.owncloud.com/server/10.16/classic_ui/personal_settings/security.html | app passcodes; pictures of App passwords / tokens and of a generated passcode |
| ownCloud two-factor authentication | https://doc.owncloud.com/server/10.16/admin_manual/configuration/user/user_auth_twofactor.html | app passcodes with 2FA |
| ownCloud config.php parameters, token-only authentication | https://doc.owncloud.com/server/10.16/admin_manual/configuration/server/config_sample_php_parameters.html#enforce-token-only-authentication-for-apps-and-clients-connecting-to-owncloud (https://doc.owncloud.com/server/10.16/admin_manual/configuration/server/config_sample_php_parameters.html) | token_auth_enforced, overwriteprotocol |
| ownCloud brute-force protection | https://doc.owncloud.com/server/10.16/admin_manual/configuration/server/security/brute_force_protection.html | IP bans |
| OpenCloud: WebDAV | https://docs.opencloud.eu/docs/user/admin/web-dav | WebDAV URL of a Space; pictures of the Preferences view option and of the Space details panel |
| OpenCloud: App Tokens | https://docs.opencloud.eu/docs/user/admin/app-tokens | creating app tokens; pictures of Create a new app token and of the token shown once |
| OpenCloud auth-app service | https://docs.opencloud.eu/docs/dev/server/services/auth-app/information | app tokens, command line |
| OpenCloud proxy service | https://docs.opencloud.eu/docs/dev/server/services/proxy/information | Basic authentication only for development |
| OpenCloud proxy environment variables | https://docs.opencloud.eu/docs/dev/server/services/proxy/environment-variables | PROXY_ENABLE_APP_AUTH, PROXY_ENABLE_BASIC_AUTH |
| OpenCloud WebDAV API | https://docs.opencloud.eu/docs/dev/server/apis/http/webdav/ | recommended and legacy endpoints |
| OpenCloud migration | https://docs.opencloud.eu/docs/admin/maintenance/migrate | the same app-token mechanism as oCIS |
| OpenCloud migration whitepaper | https://opencloud.eu/sites/default/files/media/documents/2026-06/OpenCloud_Whitepaper_Migration_EN.pdf | OpenCloud as a fork of oCIS |
| ownCloud Infinite Scale auth-app service | https://doc.owncloud.com/ocis/next/deployment/services/s-list/auth-app.html | app tokens on oCIS |
| ownCloud Central, 401 from oCIS | https://central.owncloud.org/t/webdav-clients-receive-401-unauthorized-response-from-ocis/46474 | single sign-on tokens refused over WebDAV |
| Pydio Cells WebDAV server access | https://docs.pydio.com/latest/admin-guide/connect-your-users/additional-apis/webdav-server-access/ | WebDAV addresses, proxy headers |
| Pydio Cells Personal Access Tokens | https://docs.pydio.com/latest/admin-guide/connect-your-users/additional-apis/personal-access-tokens/ | tokens as WebDAV passwords; pictures of the Personal Access Tokens tab and of the create dialog |
| Pydio Cells IP Ban | https://docs.pydio.com/latest/admin-guide/secure-your-data/ent-hardening-security/ent-ip-ban/ | IP bans after failed logins |
| Pydio Cells: using WebDAV clients | https://docs.pydio.com/latest/knowledge-base/client-applications/using-webdav-clients/ | workspace addresses |
| Pydio Cells: cells admin user unlock | https://docs.pydio.com/latest/developer-guide/command-line-reference/cells-binary/cells-admin-user-unlock/ | unlocking a user (D.1) |
| Pydio forum, brute-force protection | https://forum.pydio.com/t/no-brute-force-protection-in-open-source-version/2585 | user locked after failures (D.1) |
| Seafile WebDAV extension | https://manual.seafile.com/latest/extension/webdav/ | enabling SeafDAV, nginx block, Basic only |
| Seafile seahub_settings.py | https://manual.seafile.com/13.0/config/seahub_settings_py | WebDAV password, login limits |
| Seafile forum, WebDAV with GNOME Files | https://forum.seafile.com/t/how-to-use-the-webdav-with-gnome-files/25012 | where users set the WebDAV password |
| Seafile forum, SeafDAV 401 | https://forum.seafile.com/t/seafdav-can-not-login-with-seafile-email-and-passwod-cause-401-seafile-pro-8-0-11/16363 | constance_config error (D.1) |
| Seafile forum, WebDAV and 2FA | https://forum.seafile.com/t/seafile-8-0-x-with-webdav-and-2fa/17716 | two-factor authentication blocks WebDAV |
| ONLYOFFICE Workspace WebDAV | https://helpcenter.onlyoffice.com/workspace/installation/workspace-configure-webdav.aspx | WebDAV address and credential; picture of a WebDAV client on /webdav/ |
| ONLYOFFICE forum, internal WebDAV for Workspace | https://forum.onlyoffice.com/t/internal-webdav-for-onlyoffice-workspace/7094 | LDAP users and 500 errors (D.1) |
| ONLYOFFICE forum, DocSpace and WebDAV | https://forum.onlyoffice.com/t/does-docspace-include-a-webdav-server/8561 | DocSpace has no WebDAV server |
| ONLYOFFICE DocSpace changelog | https://helpcenter.onlyoffice.com/docspace/docspace-changelog.aspx | no WebDAV server up to 4.0.0 |
| Synology: access files with WebDAV | https://kb.synology.com/en-global/DSM/tutorial/How_to_access_files_on_Synology_NAS_with_WebDAV | WebDAV Server setup and address; pictures of a WebDAV client on port 5006 and of the shared folders |
| Synology WebDAV Server help | https://kb.synology.com/en-global/DSM/help/WebDAVServer/webdav_server?version=7 | ports, advanced settings |
| Synology Application Privileges | https://kb.synology.com/en-global/DSM/help/DSM/AdminCenter/application_appprivilege?version=7 | allowing WebDAV to a user |
| Synology Security, Protection (Auto Block) | https://kb.synology.com/en-global/DSM/help/DSM/AdminCenter/connection_security_protection?version=7 | allow list |
| Synology Certificate | https://kb.synology.com/en-global/DSM/help/DSM/AdminCenter/connection_certificate?version=7 | certificates, Let's Encrypt |
| Synology 2FA supportability | https://kb.synology.com/en-global/DSM/tutorial/OTP_packages_supportability | WebDAV without two-factor authentication |
| nginx WebDAV module | https://nginx.org/en/docs/http/ngx_http_dav_module.html | no PROPFIND in the built-in module |
| OWASP Core Rule Set setup example | https://github.com/coreruleset/coreruleset/blob/main/crs-setup.conf.example | allowed methods (D.2) |
| Atlassian KB, PKIX path building failed | https://confluence.atlassian.com/display/KB/PKIX+path+building+failed | the certificate error (D.4) |
| Java Secure Socket Extension (JSSE) reference | https://docs.oracle.com/en/java/javase/21/security/java-secure-socket-extension-jsse-reference-guide.html | truststore properties (D.4) |
| Java keytool | https://docs.oracle.com/en/java/javase/21/docs/specs/man/keytool.html | importing an internal certificate authority (D.4) |
