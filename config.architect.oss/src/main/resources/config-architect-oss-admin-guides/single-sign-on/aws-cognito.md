# Gebo.ai: Amazon Cognito single sign-on guide

Sign in to Gebo.ai with the users of an Amazon Cognito user pool

The guide writes http://localhost:12999 as the address of Gebo.ai, the one of a local installation: use the address of this installation in its place.

## How to use this guide

Single sign-on needs two passes at the provider, because the sign-in (redirect) address of Gebo.ai contains a code that Gebo.ai creates only when the configuration is first saved. Follow the parts in order:

| Part | Where | Who | Result |
| --- | --- | --- | --- |
| **A** | Amazon Cognito | its administrator | a client (application) for Gebo.ai: **Client ID**, **client secret** and the provider values Gebo.ai needs |
| **B** | Gebo.ai > Setup > Security | Gebo.ai administrator | the login configuration saved; its **Code** and its **redirect URL** known |
| **C** | Amazon Cognito | its administrator | the Gebo.ai redirect URL registered on the client |
| **D** | Gebo.ai > Admin > Users and groups | Gebo.ai administrator | the people invited, the first login tested |
| **E** | both | both | troubleshooting: symptom, cause, fix; logs and deployment checks |

Conventions: **bold** marks the exact labels of buttons, menus and fields as they appear on screen; `monospaced text` marks values to type, addresses and commands; *italics* mark page titles and quoted messages. Replace the example values (`your-company`, `sso.your-company.com`, `<tenant-id>`...) with yours. The appendix **URL references** lists every address of the provider and every documentation page used.

## Overview

Amazon Cognito is the AWS service that keeps a directory of users (a **user pool**) and signs them in with OpenID Connect. Gebo.ai uses a Cognito user pool as a single sign-on provider: people click a button on the Gebo.ai login page, sign in on the Cognito sign-in page (managed login or the classic hosted UI) and come back to Gebo.ai signed in.

| Item | Details |
| --- | --- |
| Gebo.ai provider entry | **AWS Cognito Oauth2 provider**, when the user pool uses a Cognito **prefix domain** (`https://<prefix>.auth.<region>.amazoncognito.com`). A pool reached only through a **custom domain** (for example `auth.your-company.com`) is configured with the **Generic custom OAUTH2 provider** instead (see the chapter *Custom domain or updated issuer*). |
| What AWS must have | A **user pool**; a **domain** on the pool (the OAuth 2.0 endpoints exist only once the pool has one); an **app client** of type **Traditional web application**, which has a client secret. |
| Feature plan | Every feature plan works. On the *Lite* plan only the classic hosted UI is available for the sign-in pages; Gebo.ai works with both the hosted UI and managed login. |
| Who does Part A | An AWS identity allowed to create user pools and app clients. AWS: "The `AmazonCognitoPowerUser` policy is sufficient for the creation of user pools." (getting started (https://docs.aws.amazon.com/cognito/latest/developerguide/getting-started-user-pools-application.html)) |
| Values Gebo.ai needs | Client ID, client secret, the domain **prefix**, the **User pool ID** and the **Region**. Gebo.ai builds every Cognito address from the last three. |
| What it gives | People sign in to Gebo.ai with the button **Company AWS Cognito** on the Gebo.ai login page, using their account at the provider (password, multi-factor authentication and policies of the provider). Password and API key logins keep working. |
| Protocol | OpenID Connect (OAuth 2.0 authorization code flow) with a **confidential client**: Gebo.ai's server exchanges the code with a **client secret** and sends PKCE (`S256`). There is no "public client" option. |
| Scopes Gebo.ai asks for | `openid profile email`. They are fixed: the Gebo.ai form has no scope field. |
| Redirect address to register | `<Gebo.ai address>/login/oauth2/code/<Code>`, for example `http://localhost:12999/login/oauth2/code/keycloak-a514baf2-...`. Only this one is needed (B.4). |
| Who may sign in | By default only people a Gebo.ai administrator has **invited** (created as users bound to this configuration, D.1). Others see *Access refused*. Automatic creation of every signed-in person is an `application.yml` option (D.3). |
| What Gebo.ai receives | The identity (permanent id), the e-mail address or the login name, first and last name. Groups and roles are **not** taken from the provider: give roles and groups in Gebo.ai. |

> **Important:** Create the app client as **Traditional web application**. AWS: "You can't change whether an app client has a client secret after you create the app client" (app clients (https://docs.aws.amazon.com/cognito/latest/developerguide/user-pool-settings-client-apps.html)). A *Single-page application* client has no secret and cannot be used by Gebo.ai: you would have to create a new client.
> Switch **off** **Store secret in AWS Secrets Manager - recommended** for this client (A.3). With it on, Cognito rotates the secret every 7 days and the Gebo.ai login stops working with `invalid_client` after the first rotation.

> **Warning:** In the field **cognitoDomain** Gebo.ai wants only the **prefix** of the domain (`your-company`), not the full address `https://your-company.auth.eu-west-1.amazoncognito.com`: Gebo.ai adds `.auth.<region>.amazoncognito.com` by itself.

**How the sign-in works.** Gebo.ai is the **Application** column of this AWS diagram: it sends the browser to the Cognito authorize endpoint, receives the authorization code on its redirect address, exchanges it at the token endpoint with the client secret, and renews the tokens with the refresh token while the session lasts.

### Before you start

- An AWS account and an identity with the `AmazonCognitoPowerUser` policy (or wider) for Part A and Part C.
- The AWS **Region** where the user pool lives (or will live), for example `eu-west-1`. The Cognito console shows only the pools of the Region selected at the top right.
- A Gebo.ai administrator account and the Gebo.ai address: `http://localhost:12999` for a local test, the public HTTPS address in production. Cognito accepts `http://` only for `localhost`.
- The e-mail addresses of the people to invite: the default matching uses the e-mail Cognito sends.
- Network access from the Gebo.ai server to `*.amazoncognito.com` and `cognito-idp.<region>.amazonaws.com` on port 443.

### Values you will carry from AWS to Gebo.ai

| Cognito value | Where to find it | Gebo.ai field | Example |
| --- | --- | --- | --- |
| Client ID | user pool > **Applications** > **App clients** > the client > **App client information** | **Client ID** | `1example23abc4def5ghi6jkl7m` |
| Client secret | same place, shown with its show control | **Secret key** | (the secret) |
| Domain prefix | user pool > **Branding** > **Domain** (the part before `.auth.`) | **cognitoDomain** | `your-company` |
| User pool ID | user pool > **Overview** | **userPoolId** | `eu-west-1_AbCdEfGhI` |
| Region | the part of the User pool ID before `_`; the Region selector of the console | **region** | `eu-west-1` |

## Part A. In Amazon Cognito: register Gebo.ai

### A.1 Open the Cognito console in the right Region

1. Sign in to the AWS Management Console with an identity that may create user pools.
2. Choose the **Region** in the Region selector at the top right (for example *Europe (Ireland) eu-west-1*). A user pool exists in one Region only.
3. Open Amazon Cognito: search "Cognito" in the console search bar, or go to `https://console.aws.amazon.com/cognito/home`. The list of pools is **User pools** (`https://console.aws.amazon.com/cognito/v2/idp/user-pools`). The address form `https://console.aws.amazon.com/cognito/v2/idp/user-pools?region=<region>` is the general AWS console convention but is not written in the Cognito documentation: if the list is empty, check the Region selector first.

If you already have a user pool for your people, add an app client to it as told in the tip at the end of A.2. Otherwise A.2 creates the pool and the app client in one go.

### A.2 Create a user pool together with the Gebo.ai app client

Source: AWS, Create a new application in the Amazon Cognito console (https://docs.aws.amazon.com/cognito/latest/developerguide/getting-started-user-pools-application.html).

1. Click **Get started for free in less than five minutes** (console home) or, on the **User pools** page, **Create user pool**. The page **Set up your application** opens.
2. **Define your application** > **Application type**: choose **Traditional web application** ("An application hosted on a webserver..."). Gebo.ai signs people in on its server and must hold a client secret. Do **not** choose *Single-page application (SPA)*: the AWS picture below shows SPA selected only as AWS's own example.
3. **Name your application**: for example `Gebo.ai`.
4. **Configure options** > **Options for sign-in identifiers**: tick **Email** (recommended) and, if you want, **Username**. These choices and the required attributes "can't be changed after the app has been created" (warning on the page).
5. **Required attributes for sign-up**: include **email**. Gebo.ai matches people by e-mail by default; a person without an e-mail cannot be matched.
6. **Add a return URL - optional**: Gebo.ai's real address is known only after Part B. Enter the temporary address `http://localhost:12999/login/oauth2/code/pending` (Cognito accepts `http://` only for `localhost`), or leave the field empty; you replace it in Part C.
7. Click **Create** (AWS documentation: **Create your application**). Cognito creates the user pool and the app client and shows a confirmation with **View login page** and a quick setup guide. The guide's example code shows the **issuer** (`authority`, `https://cognito-idp.<region>.amazonaws.com/<pool id>`) and the `client_id` of the new client: both are useful to check your values.
8. Scroll down and click **Go to overview**.

> **Note:** The quick creation can also give the pool a Cognito prefix domain. Check it in A.4 in any case.

> **Tip:** Existing user pool: open it, left menu **Applications** > **App clients** > **Create app client**, and make the same choices as in steps 2, 3 and 6 (Traditional web application, name `Gebo.ai`, temporary return URL). AWS: "To add more applications in the same user pool, navigate to the **App clients** menu and add a new app client" (app clients (https://docs.aws.amazon.com/cognito/latest/developerguide/user-pool-settings-client-apps.html)).

### A.3 Keep the client secret fixed (no Secrets Manager rotation)

AWS: "In the Amazon Cognito console, the **Store secret in AWS Secrets Manager - recommended** option is turned on by default when you create an app client with a generated client secret." With it on, "Amazon Cognito rotates a managed client secret every 7 days" and the console shows only the secret's ARN (app clients (https://docs.aws.amazon.com/cognito/latest/developerguide/user-pool-settings-client-apps.html)). Gebo.ai stores one fixed secret and cannot read Secrets Manager: after the rotation the token request fails with `invalid_client` and nobody can sign in.

1. When the console offers **Store secret in AWS Secrets Manager - recommended** while you create the client, **turn it off**.
2. After the creation, open the client (**App clients** > the client): **App client information** must show a **Client secret** you can reveal. If it shows a secret ARN instead, managed secrets are on. Then either create a new app client with the option off, or have an AWS administrator turn managed secrets off with the API (UpdateUserPoolClient (https://docs.aws.amazon.com/cognito-user-identity-pools/latest/APIReference/API_UpdateUserPoolClient.html), `PublishSecretsInAWSSecretsManager=false`), which returns the plain secret again.

### A.4 Check the domain of the user pool

The authorize, token, user info and revoke endpoints Gebo.ai calls exist only when the pool has a domain: "The token endpoint becomes publicly available when you add a domain to your user pool" (token endpoint (https://docs.aws.amazon.com/cognito/latest/developerguide/token-endpoint.html)).

1. In the pool, left menu **Branding** > **Domain**.
2. If a **Cognito domain** is listed (`https://<prefix>.auth.<region>.amazoncognito.com`), note its **prefix** and go to A.5.
3. Otherwise click **Actions** > **Create Cognito domain**. In **Cognito domain** type a prefix, for example `your-company`. The rules on the page: "Domain prefixes may only include lowercase, alphanumeric characters, and hyphens. You can't use the text aws, amazon, or cognito in the domain prefix. Your domain prefix must be unique within the current Region."
4. **Branding version**: **Managed login - Recommended** or **Hosted UI (classic)**. Both work with Gebo.ai.
5. Click **Create Cognito domain**. "It can take up to 60 seconds before your login pages are available" (prefix domain (https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-assign-domain-prefix.html)).

> **Note:** If the pool uses a **custom domain** (for example `auth.your-company.com`, custom domain (https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-add-custom-domain.html)), you may keep a prefix domain next to it (AWS: "You can have a custom domain and a prefix domain") and give Gebo.ai the prefix; or use the Generic custom OAUTH2 provider with the custom domain, as explained in the chapter *Custom domain or updated issuer*.

Optional: **Branding** > **Managed login** lets you style the sign-in pages (logo, colours). Gebo.ai does not need it.

### A.5 Copy the User pool ID and the Region

1. Left menu **Overview**. Copy the **User pool ID**, for example `eu-south-1_hi8COaJW6`: it goes into the Gebo.ai field **userPoolId**.
2. The part before `_` is the **Region** (`eu-south-1` in the example): it goes into the Gebo.ai field **region**.
3. The **Token signing key URL** (`https://cognito-idp.<region>.amazonaws.com/<pool id>/.well-known/jwks.json`) is built by Gebo.ai by itself; it is a handy check that Region and pool id are right.

### A.6 App client: Client ID, secret, revocation, lifetimes

Open **Applications** > **App clients** > the Gebo.ai client. The settings below come from AWS, Application-specific settings with app clients (https://docs.aws.amazon.com/cognito/latest/developerguide/user-pool-settings-client-apps.html); AWS publishes no picture of these screens.

| Setting | Value | Why |
| --- | --- | --- |
| **Client ID** (App client information) | copy it | Gebo.ai **Client ID**. |
| **Client secret** (App client information) | reveal it and copy it | Gebo.ai **Secret key**. Generated at creation; "You can't change secrets after you create an app". Treat it as a password. |
| **Edit** > **Advanced configuration** > **Enable token revocation** | **on** (default for new clients) | At logout Gebo.ai revokes the session's refresh token at Cognito. AWS: a revocation ends "a given refresh token and all ID and access tokens that the refresh token generated" and "doesn't affect any of the user's other refresh tokens" (token revocation (https://docs.aws.amazon.com/cognito/latest/developerguide/token-revocation.html)). Clients created before token revocation existed must have it switched on. |
| **Access token** and **ID token** expiration | default 1 hour (up to 1 day) | Gebo.ai renews them by itself ten minutes before they end. |
| **Refresh token** expiration | default 30 days (up to 10 years) | The longest a Gebo.ai session can last without a new sign-in. |
| **Authentication flows** | leave the defaults | `ALLOW_REFRESH_TOKEN_AUTH` must stay: Gebo.ai renews at the token endpoint. |
| **Attribute read and write permissions** | **email** and **email_verified** readable (default: all readable) | Otherwise the token request fails with `invalid_grant`: "your app requests the email scope and your app client can read the email attribute, but not email_verified" (token endpoint (https://docs.aws.amazon.com/cognito/latest/developerguide/token-endpoint.html)). |

Client authentication at the token endpoint: Cognito "supports client_secret_basic and client_secret_post"; Gebo.ai uses `client_secret_basic`. Nothing to choose.

### A.7 App client: Login pages (grant, scopes, callback)

1. In the app client open the tab **Login pages** and click **Edit** (managed login pages configuration).
2. **Allowed callback URLs**: keep (or enter) the temporary `http://localhost:12999/login/oauth2/code/pending`. The real address replaces it in Part C.
3. **Allowed sign-out URLs**: optional, for example `http://localhost:12999/ui/login`. Gebo.ai does not call the Cognito logout endpoint.
4. **Identity providers**: **Cognito user pool** (the pool's own users), plus any SAML, OpenID Connect or social provider you federate. "You must assign at least one".
5. **OAuth 2.0 grant types**: **Authorization code grant** only. Implicit grant is not needed.
6. **OpenID Connect scopes**: **OpenID**, **Email**, **Profile**. Gebo.ai asks for `openid profile email`; "The email scope grants access to the email and email_verified claims". *Phone* and `aws.cognito.signin.user.admin` are not needed; no custom scopes.
7. Click **Save changes**.

> **Note:** Cognito returns a refresh token "whenever the grant_type is authorization_code": it "doesn't implement the OpenID Connect offline_access scope model" (token endpoint (https://docs.aws.amazon.com/cognito/latest/developerguide/token-endpoint.html)). So Gebo.ai sessions renew without any extra scope. Gebo.ai also sends PKCE (`S256`), which Cognito accepts.

### A.8 Users

- People of the pool: user pool > **User management** > **Users** > **Create user** (with an e-mail), or self sign-up if you enabled it.
- Federated people (SAML, OpenID Connect, social providers enabled on the app client) appear in the pool at their first sign-in. Map the provider's e-mail to the user pool attribute **email** in that provider's attribute mapping, otherwise Gebo.ai cannot match them by e-mail (SAML identity providers (https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-managing-saml-idp.html)). With a corporate provider enabled, the Cognito page shows a box for it next to the user name and password:

> **Tip:** Prefer **Match users by: E-mail** in Gebo.ai. With *Login name*, Gebo.ai reads the Cognito username (`cognito:username`), which is a generated identifier when the pool signs people in by e-mail, and `<ProviderName>_<id>` for federated people: hard to know in advance when you invite someone.

## Part B. In Gebo.ai: add the login configuration

### B.1 Open the single sign-on section

1. Sign in to Gebo.ai as an administrator: `http://localhost:12999/ui/login`.
2. In the side menu click **Setup** (address `http://localhost:12999/ui/admin-setup`), then the tab **Security** ("Users & groups, single sign-on and administrative API keys").
3. Click the card **Single signon, oauth2 authentication**. The panel **Oauth2 security settings** lists the configurations already present, with the columns **Id**, **Provider name**, **Description**, **Users matched by** and **Users**.
4. Click **Oauth2 config** (the "+" button). The dialog *Insert new OAUTH2 Authentication/Integration infos* opens, with a *Security warning*: the client data are stored encrypted, and a wrong configuration can stop some users from signing in.
5. In **Provider** choose **AWS Cognito Oauth2 provider**.

### B.2 Fill in the fields

| Field | What to enter | Example |
| --- | --- | --- |
| **Description** | The text of the **button on the login page**: write what people recognise. Up to 120 characters. | `Company AWS Cognito` |
| **Code** | Read-only. Empty now; Gebo.ai creates it at **Save** as `<provider>-<random id>`. It is part of the redirect address. | `aws_cognito-a514baf2-...` |
| **Provider** | Chosen in B.1; cannot be changed after the first save. | AWS Cognito Oauth2 provider |
| **Configuration purpose** | **Authentication** (people sign in to Gebo.ai). *Integration client* is for connections of Gebo.ai to other systems and never appears on the login page. | **Authentication** |
| **Match users by** | **E-mail** (recommended): the `email` Cognito sends becomes the Gebo.ai username. **Login name**: the Cognito username (`cognito:username`), often a generated identifier (A.8). | **E-mail** |
| **Accepted audiences** | Leave **empty**: Gebo.ai then accepts only tokens issued to the Client ID below. Fill it only to also accept other applications of the same provider (for example the office plugins): enter **their client ids together with this Client ID**, separated by commas. | empty |
| **Client ID** * | The **Client ID** of the app client (A.6). | `1example23abc4def5ghi6jkl7m` |
| **Secret key** * | The **Client secret** of the app client (A.6). Paste it exactly, with no spaces or line breaks before or after. | the secret |
| **cognitoDomain** (help text "AWS Cognito domain") | Only the **prefix** of the Cognito domain (A.4): no `https://`, no `.auth.<region>.amazoncognito.com`. A custom domain does not fit here. | `your-company` |
| **userPoolId** (help text "AWS Cognito uer pool", typo on screen) | The **User pool ID** (A.5), exactly as shown. | `eu-west-1_AbCdEfGhI` |
| **region** | The Region of the pool: the part of the User pool ID before `_`. | `eu-west-1` |

From these three values Gebo.ai builds every Cognito address. They are the ones of the AWS endpoint table (federation endpoints (https://docs.aws.amazon.com/cognito/latest/developerguide/federation-endpoints.html)); you can check them in a browser:

| Purpose | Address Gebo.ai uses |
| --- | --- |
| Authorization | `https://<prefix>.auth.<region>.amazoncognito.com/oauth2/authorize` |
| Token | `https://<prefix>.auth.<region>.amazoncognito.com/oauth2/token` |
| User info | `https://<prefix>.auth.<region>.amazoncognito.com/oauth2/userInfo` |
| Revocation (at logout) | `https://<prefix>.auth.<region>.amazoncognito.com/oauth2/revoke` |
| Issuer (checked in every token) | `https://cognito-idp.<region>.amazonaws.com/<userPoolId>` |
| Signing keys | `https://cognito-idp.<region>.amazonaws.com/<userPoolId>/.well-known/jwks.json` |

> **Note:** Under **Oauth2 provider custom attributes** each field is labelled with its technical name (for example `realm`, `serverUrl`, `tenantId`); the line under it explains it. Every custom attribute is required.

### B.3 Save

1. Click **Save** (it is active once the required fields are filled). The configuration appears in the list with its **Id** (the Code).
2. The configuration is active at once, with no restart: the login page shows its button the next time it is opened. Do not test it yet: the provider does not know the redirect address until Part C.

### B.4 Copy the redirect URL

1. In the list click **Modify** on the row. The dialog *Editing OAUTH2 Authentication/Integration infos* now shows two boxes at the top: **Redirect urls to enable on oauth2 provider** and **Referer urls to enable on oauth2 provider**.
2. Copy the line that ends with `/login/oauth2/code/<Code>`, for example `http://localhost:12999/login/oauth2/code/aws_cognito-a514baf2-d4b0-457b-8165-bf02b4d54a8e`. **This is the only address the provider needs.**
3. Click **Cancel**.

> **Important:** The other lines (`/ui/oauth2-land`, `/ui/chat`, `/` and the two referer URLs) are pages of Gebo.ai itself: the sign-in never sends them to the provider. Registering them does no harm, but it is not needed, and some providers refuse them.
> The addresses are built from the address **you** used to open Gebo.ai. Open the dialog from the address the users use (the public HTTPS name), or replace the host by hand. If Gebo.ai runs on the standard port (no `:port` in the address), the dialog may show a stray colon, `https://gebo.your-company.com:/login/...`: remove the `:` before `/login`.
> The Code changes if the configuration is deleted and created again: then the provider needs the new address.

## Part C. In Amazon Cognito: register the redirect URL

1. AWS console, same Region > Amazon Cognito > **User pools** > the pool > **Applications** > **App clients** > the Gebo.ai client > tab **Login pages** > **Edit**.
2. In **Allowed callback URLs** replace the temporary `http://localhost:12999/login/oauth2/code/pending` with the address copied in B.4, for example `http://localhost:12999/login/oauth2/code/aws_cognito-a514baf2-d4b0-457b-8165-bf02b4d54a8e` (in production `https://gebo.your-company.com/login/oauth2/code/aws_cognito-...`). Add one line per Gebo.ai address people use.
3. Click **Save changes**.
4. Optional check: on the client page, **Login pages** > **View login page** opens the Cognito sign-in page with the first callback address.

| Cognito rule | What it means for Gebo.ai |
| --- | --- |
| HTTPS required: "Amazon Cognito requires HTTPS over HTTP except for http://localhost" | A test on `http://localhost:12999` works; any other host must be `https://`. |
| Exact match: "Other hosts require an exact match to a registered callback URL" | Scheme, host, port, path and trailing slash must be identical to what Gebo.ai sends (check `redirect_uri` in the browser address bar when Cognito shows an error). |
| A callback address must not contain a fragment (`#`) | Gebo.ai's address has none. |

Only the `/login/oauth2/code/<Code>` address is needed. The Gebo.ai pages also listed in B.4 (`/ui/oauth2-land`, `/ui/chat`, `/`) may be added but are never sent to Cognito.

## Part D. Invite the users and test the login

### D.1 Invite a person (create the Gebo.ai user)

With the default login policy, a person can sign in only if a Gebo.ai user bound to this configuration already exists. The administrator creates it once; the first login completes it.

1. Side menu **Admin** (`http://localhost:12999/ui/admin`) > tab **Users and groups** > **new user**.
2. **Authentication provider**: choose **AWS Cognito Oauth2 provider**. The field **Login configuration** appears: choose the configuration of Part B (its description and Code).
3. **Username**: with **Match users by: E-mail**, the e-mail address the provider knows the person by (for example `jane.doe@example.com`); with **Login name**, the name the person types at the provider. The line under the field reminds which one the configuration expects.
4. **First name** and **Surname** (required), **E-mail** (optional: the sign-in writes the provider's one), **User roles**: at least **USER**; add **ADMIN** for administrators. No password is asked for single sign-on users.
5. Click **Insert**.

> **Tip:** Usernames are stored in lower case and cannot be changed later. Groups and roles are not read from the provider: add the person to Gebo.ai groups (Admin > Users and groups > groups) to give access to knowledge bases.

### D.2 Test the login

1. Open a **private (incognito) browser window**, so that your administrator session does not interfere, and go to `http://localhost:12999/ui/login`. Under **Login using provider** there is a button with the Description of Part B.
2. Click the button. The browser goes to the provider's sign-in page (managed login or the classic hosted UI, on `https://<prefix>.auth.<region>.amazoncognito.com`).
3. Sign in as the invited person. If the pool requires multi-factor authentication, Cognito also asks the second factor. The browser comes back to Gebo.ai (`/ui/oauth2-land`, then the chat). The person's e-mail appears at the top of the side menu.
4. In Admin > Users and groups open the user again: **Permanent id at the provider** is now filled. Gebo.ai recognises the person by this id from now on, even if the e-mail changes at the provider. **Clear** lets the person in again if the provider gives them a new id (account recreated).

### D.3 A person who was not invited

A person the provider accepts but Gebo.ai does not know comes back to the login page with this notice:

| Notice | Meaning |
| --- | --- |
| *Access refused* "Your identity provider recognised you, but this Gebo.ai installation did not accept the login. Ask an administrator to add your account, with the e-mail address or the login name the provider knows you by." | Any refusal during the sign-in: person not invited, user disabled, username different from the provider value, user bound to another provider or configuration, missing e-mail, token check failed. The exact reason is in the logs (E.3). |
| *Login refused* "The identity provider issued no token this installation can verify for the user: the login configuration <Code> has to be checked..." | The provider accepted, but Gebo.ai can verify none of its tokens: Accepted audiences, issuer or keys (E.1). |
| *Wrong login status* "Too slow scripting or network" | More than 10 minutes between the click and the return (slow multi-factor step). Click the button again. |
| *Session expired* | The session ended (provider lifetimes, D.4). Sign in again. |

To let everybody the provider accepts in without inviting them, an operator sets `ai.gebo.security.loginPolicy: TRUST_EVERY_OAUTH_IDENTITY` in `application.yml` (environment variable `AI_GEBO_SECURITY_LOGINPOLICY`) and restarts Gebo.ai. The users created this way get the **USER** role only. Restrict who can sign in at the provider first: in Cognito only the users of the pool and of the identity providers enabled on the app client (A.7) can sign in, so check that self sign-up is off in the pool (**Authentication** > **Sign-up**) unless you want it.

### D.4 Sessions and logout

- After the sign-in the browser holds the **provider's token**; Gebo.ai renews it with the provider's refresh token shortly before it expires. So the session lasts as long as the provider allows: access and ID tokens last 1 hour by default and are renewed; the session ends when the **refresh token** expires (default 30 days, A.6), when the user is disabled in Cognito (AWS: disabling a user "revokes refresh and access tokens"), or at logout.
- A person disabled at the provider, or whose provider session ended, loses the Gebo.ai session at the next renewal (within minutes).
- **Logout** in Gebo.ai ends the Gebo.ai session only. The person stays signed in at the provider: the next click on the button may sign them in without asking the password again. With Cognito, Gebo.ai also **revokes the session's refresh token** at Cognito (token revocation, A.6). The Cognito sign-in cookie stays: "users can sign in again with the same authentication method for one hour" (managed login (https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-managed-login.html)).
- Several devices or browsers are separate sessions. An administrator can revoke sessions in Admin > Users and groups.

## Custom domain or updated issuer: use the generic provider

The entry **AWS Cognito Oauth2 provider** always builds `https://<cognitoDomain>.auth.<region>.amazoncognito.com` and expects the issuer `https://cognito-idp.<region>.amazonaws.com/<userPoolId>`. Two situations do not fit:

- **Custom domain only** (for example `https://auth.your-company.com`): no prefix can produce it.
- **Updated issuer**: Cognito now offers an "updated issuer" `https://issuer-cognito-idp.<region>.amazonaws.com/<userPoolId>` (federation endpoints (https://docs.aws.amazon.com/cognito/latest/developerguide/federation-endpoints.html)). Tokens of a pool switched to it carry that issuer, and Gebo.ai's Cognito entry refuses them (*Access refused*). Keep the original issuer, or use the generic provider with the updated one.

In both cases choose **Generic custom OAUTH2 provider** in B.1 and fill the fieldset **OAUTH2 provider URLS** as below. Cross-check every value with the pool's discovery document `https://cognito-idp.<region>.amazonaws.com/<userPoolId>/.well-known/openid-configuration` (for the updated issuer, the same path on the `issuer-cognito-idp` host).

| Gebo.ai field | Value for Cognito |
| --- | --- |
| **Issuer Uri** | `https://cognito-idp.<region>.amazonaws.com/<userPoolId>` (the issuer does not change with a custom domain), or the updated issuer if the pool uses it: copy `issuer` from the discovery document. |
| **Authorization URL** | `https://auth.your-company.com/oauth2/authorize` |
| **Token URL** | `https://auth.your-company.com/oauth2/token` |
| **User info URL** | `https://auth.your-company.com/oauth2/userInfo` |
| **Introspection Uri** | leave **empty**: Cognito has no introspection endpoint. |
| **Jwk Set Uri** | `https://cognito-idp.<region>.amazonaws.com/<userPoolId>/.well-known/jwks.json` (copy `jwks_uri` from the discovery document) |
| **Revocation URL** | `https://auth.your-company.com/oauth2/revoke` (Cognito revokes only the token it is given) |
| **Match users by** | **E-mail**: the generic provider's login name is `preferred_username`, not the Cognito username. |
| **Client ID**, **Secret key** | as in B.2 |

The generic provider is described in the *Generic OpenID Connect single sign-on guide*. Code and redirect address then start with `oauth2_generic-`.

## Part E. Troubleshooting

### E.1 Messages of Amazon Cognito

Cognito reports authorize errors on its own error page or back to Gebo.ai as `error=...` in the address; token errors appear in the Gebo.ai log (E.3). Sources: authorize endpoint (https://docs.aws.amazon.com/cognito/latest/developerguide/authorization-endpoint.html), token endpoint (https://docs.aws.amazon.com/cognito/latest/developerguide/token-endpoint.html).

| Symptom or message | Cause | Fix |
| --- | --- | --- |
| Cognito page "An error was encountered with the requested page", address `.../error?error=redirect_mismatch&client_id=...` | The `redirect_uri` sent by Gebo.ai is not in **Allowed callback URLs** (scheme, host, port, path, trailing slash), or Gebo.ai behind a proxy builds an internal `http://` address. | Copy the address from **Modify** (B.4) into Allowed callback URLs (Part C); compare with `redirect_uri` in the address bar; proxy: E.2. (Page text from community reports: OpenSearch forum (https://forum.opensearch.org/t/redirect-mismatch-error-oidc-aws-cognito/1954), GitLab forum (https://forum.gitlab.com/t/omniauth-with-aws-cognito-returns-error-error-redirect-mismatch/62858).) |
| Back to Gebo.ai with `error=unauthorized_client` | **Authorization code grant** not enabled on the app client. | Login pages > Edit > OAuth 2.0 grant types (A.7). |
| `error=invalid_scope` | **OpenID**, **Email** or **Profile** not selected. | Select all three (A.7). |
| `error=invalid_request` | Malformed request, usually a proxy rewriting the address. | Check the authorize address in the browser. |
| `error=server_error` | Cognito internal error, for example a failing Lambda trigger. | Check the pool's triggers (Extensions); retry. |
| Login fails after the Cognito page; Gebo.ai log: token endpoint `invalid_client` | Wrong Secret key; secret rotated by Secrets Manager; client created without a secret (SPA type). | Copy the secret again; managed secrets off (A.3); recreate the client as Traditional web application. |
| Gebo.ai log: token endpoint `invalid_grant` | Code already used or expired (5 minutes); refresh token revoked; the client cannot read `email_verified` with the `email` scope. | Retry the login; make **email** and **email_verified** readable (A.6). |
| Gebo.ai log: token endpoint `unauthorized_client` / `invalid_redirect` | The redirect address of the token request differs from the authorize one (proxy rewriting). | Fix the public address Gebo.ai sees (E.2). |
| *Access refused* right after the pool was switched to the **updated issuer** | Tokens carry `iss = https://issuer-cognito-idp.<region>.amazonaws.com/<pool id>`; the Cognito entry expects `https://cognito-idp...`. | Keep the original issuer, or use the generic provider (chapter *Custom domain or updated issuer*). |
| Browser cannot resolve `<something>.auth.<region>.amazoncognito.com` | Full address or custom domain typed in **cognitoDomain**; wrong **region**. | Type only the prefix; check the Region; custom domain: generic provider. |
| Managed login page "Something went wrong" | The sign-in was not completed within five minutes. | Start again from the Gebo.ai button (managed login (https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-managed-login.html)). |
| Logout: Gebo.ai log reports a revocation error | Token revocation disabled on the app client. | Enable it (A.6, token revocation (https://docs.aws.amazon.com/cognito/latest/developerguide/token-revocation.html)). |
| Federated login comes back with `error=invalid_request&error_description=...` | The external identity provider refused, or a required attribute is not mapped. | Read `error_description`; fix the mapping (identity provider responses (https://docs.aws.amazon.com/cognito/latest/developerguide/federation-endpoint-idp-responses.html)). |
| *Access refused* for a federated person | No e-mail mapped to the pool attribute **email**. | Map the provider's e-mail to **email** (A.8). |

### E.1b Messages of Gebo.ai

| Symptom or message | Cause | Fix |
| --- | --- | --- |
| No provider button on the login page | Configuration purpose is *Integration client*; the login page was open before the save. | Set **Authentication**; reload the login page. |
| The provider says the redirect address is invalid or does not match | The address registered at the provider is not exactly `<public address>/login/oauth2/code/<Code>`: other Code (configuration recreated), `http` vs `https`, port, stray `:`, Gebo.ai behind a proxy that hides the public address (E.2). | Copy the address again from **Modify** (B.4), fix host, scheme and colon, register it exactly. |
| *Access refused* for a person who should get in | Not invited; Username different from the provider value (e-mail vs login name, typo); user bound to another provider or configuration; **User disabled** ticked. | Check the user against D.1; the reason is in the security log (E.3). |
| *Access refused* after the person was recreated or renamed at the provider | The provider gave a new permanent id. | Admin > Users and groups > the user > **Permanent id at the provider** > **Clear** > **Save**. |
| *Access refused*, the log mentions `invalid_id_token`, `iss` or the issuer | The issuer in the token is not the one Gebo.ai expects. | Make the provider values of B.2 match the provider's discovery document (`issuer`) exactly, trailing slash and case included. |
| *Access refused*, the log mentions `exp`, `iat`, "Jwt expired" or "used before" | The clocks of Gebo.ai and the provider differ by more than 60 seconds. | Synchronise both with NTP. |
| *Login refused ... (issuer, keys, accepted audiences, user matching)* | **Accepted audiences** lists other values but not this Client ID; the provider keys cannot be read. | Empty Accepted audiences, or add the Client ID to it; check the network from Gebo.ai to the provider. |
| *Access refused*, the log mentions `authorization_request_not_found` | The sign-in started on one address and ended on another (`localhost` vs `127.0.0.1`, or a proxy name), so the session cookie was lost; or a replayed callback (back button). | Always open Gebo.ai from one address; click the button again. |
| Blank page at `/login/oauth2/code/...` | Cookies blocked, or started on another host name. | Allow cookies for the Gebo.ai site; use one address. |
| Error "Client registered from host ... but now presenting as ..." | The client IP changed between start and end (VPN, proxy pool). | One egress address or sticky proxy; forwarded headers (E.2). |
| *Wrong login status*, "Too slow scripting or network" | More than 10 minutes between click and return. | Retry; check slow multi-factor steps. |
| PKIX / "unable to find valid certification path" in the log | The provider's certificate is signed by an internal CA the Java runtime of Gebo.ai does not trust. | Trust store (E.2). |
| **Delete** disabled on the configuration | Users are bound to it. | Delete those users, or bind them to another configuration, first. |

### E.2 Deployment checks

#### Public address, HTTPS and reverse proxy

- The redirect address Gebo.ai sends is built from the request Gebo.ai receives. Behind a reverse proxy that terminates HTTPS, Gebo.ai sees `http://<internal host>:12999` and would send that, which the provider refuses. The proxy must forward the original host and scheme (`Host` or `X-Forwarded-Host`, `X-Forwarded-Proto`, `X-Forwarded-Port`, `X-Forwarded-For`) and Gebo.ai must honour them: Spring Boot property `server.request.header.forwarded.strategy=web-server` (older name `server.forward-headers-strategy=native`). Set it, then check in the browser address bar that the provider receives `redirect_uri=https://<public name>/login/oauth2/code/<Code>`.
- Cognito accepts `http://` callback addresses only for `localhost`: in production serve Gebo.ai over HTTPS on its public name and register that address.
- The sign-in must start and end on the same host name, from the same client IP, with cookies allowed.

#### Provider with an internal certificate authority

Gebo.ai's server calls the provider directly (token, keys, user info). If the provider's certificate is signed by an internal CA, give Gebo.ai a trust store containing the standard CAs plus yours, with the Java options `-Djavax.net.ssl.trustStore=<file> -Djavax.net.ssl.trustStorePassword=<password>`. In the Docker image the Java options are in `JAVA_TOOL_OPTIONS`: setting it replaces the whole value, so repeat the options already there. The image has no shell or keytool: build the trust store on another machine and mount it.

#### Clock

Token times are checked with 60 seconds of tolerance: keep Gebo.ai and the provider synchronised with NTP.

### E.3 Logs

- Application log: Docker `docker logs --tail 300 gebo-monolith-gebo.ai-1`; jar installation `logs/ai.gebo.monolithic.app.log` in the Gebo.ai home folder. A failed sign-in writes `WARN ... OAuth2 login failure` with the exception.
- Security audit log `logs/security-log.jsonl` (Gebo.ai home folder): one event per refused sign-in with a `reason`: `unknownIdentity` (not invited), `noUsernameClaim` (no e-mail or login name from the provider), `userDisabled`, `authProviderMismatch`, `otherLoginConfiguration`, `permanentIdMismatch`, `ambiguousPermanentId`, `notALoginConfiguration`.
- More detail: raise `logging.level.ai.gebo.security` and `logging.level.org.springframework.security` to DEBUG (environment variables `LOGGING_LEVEL_AI_GEBO_SECURITY=DEBUG`, `LOGGING_LEVEL_ORG_SPRINGFRAMEWORK_SECURITY=DEBUG`). Secrets are not written to the logs; tokens may be, at TRACE: never share TRACE logs.

On the Cognito side, the error and its description are in the address the browser shows (`error`, `error_description`). The pool's users list (**User management** > **Users**) shows whether a person, or a federated identity, exists and is enabled.

### E.4 Alternative: declare the configuration in application.yml

An operator can declare the configuration in the Gebo.ai configuration file instead of the Setup screen. Advantage: the registration id is chosen, so the redirect address is known before anything is saved (no two-pass flow). The configuration is then read-only in the screen, and a change needs a restart. Protect the file: it holds the secret (or use the environment variable `AI_GEBO_SECURITY_OAUTH2CONFIGS_0_CLIENT_SECRET`).

```
ai:
  gebo:
    security:
      loginPolicy: REQUIRE_INVITATION
      oauth2configs:
        - registrationId: cognito-company        # fixed id: redirect URL known in advance
          description: Company AWS Cognito
          provider: aws_cognito
          configurationType: AUTHENTICATION
          userMatching: EMAIL
          client:
            clientId: 1example23abc4def5ghi6jkl7m
            secret: <client secret>
            customAttributes:
              cognitoDomain: your-company        # the prefix only
              userPoolId: eu-west-1_AbCdEfGhI
              region: eu-west-1
          resourceServerAudiences: []            # empty = only the Client ID
```

Redirect address to register at the provider for this example: `https://<gebo.ai address>/login/oauth2/code/cognito-company`.

## URL references

Every address of Amazon Cognito used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of Amazon Cognito

| Page | Address | How to get there |
| --- | --- | --- |
| Cognito console home | https://console.aws.amazon.com/cognito/home | AWS console search > "Cognito" |
| User pools list | https://console.aws.amazon.com/cognito/v2/idp/user-pools<br>opens in the Region of the Region selector | Amazon Cognito > **User pools** |
| User pools list in a given Region | `https://console.aws.amazon.com/cognito/v2/idp/user-pools?region=<region>`<br>not confirmed in the AWS docs (general console convention) | Region selector (top right) > **User pools** |
| User pool Overview (User pool ID, Token signing key URL) | -<br>no documented direct link | **User pools** > the pool > **Overview** |
| App clients | -<br>no documented direct link | the pool > **Applications** > **App clients** |
| App client: information, advanced configuration, Login pages | -<br>no documented direct link | **App clients** > the client > **App client information** / **Edit** / tab **Login pages** > **Edit** |
| Domain | -<br>no documented direct link | the pool > **Branding** > **Domain** (> **Actions** > **Create Cognito domain**) |
| Managed login (styles) | -<br>no documented direct link | the pool > **Branding** > **Managed login** |
| Users | -<br>no documented direct link | the pool > **User management** > **Users** |
| Social and external providers | -<br>no documented direct link | the pool > **Authentication** > **Social and external providers** |
| Prefix domain (sign-in pages) | `https://<prefix>.auth.<region>.amazoncognito.com` | shown on **Branding** > **Domain** |
| Test sign-in page | `https://<prefix>.auth.<region>.amazoncognito.com/login?response_type=code&client_id=<client id>&redirect_uri=<callback URL>` | **App clients** > the client > **Login pages** > **View login page** |
| Authorize endpoint | `https://<prefix>.auth.<region>.amazoncognito.com/oauth2/authorize` | built by Gebo.ai |
| Token endpoint | `https://<prefix>.auth.<region>.amazoncognito.com/oauth2/token` | built by Gebo.ai |
| User info endpoint | `https://<prefix>.auth.<region>.amazoncognito.com/oauth2/userInfo` | built by Gebo.ai |
| Revocation endpoint | `https://<prefix>.auth.<region>.amazoncognito.com/oauth2/revoke` | built by Gebo.ai; used at logout |
| Discovery document | `https://cognito-idp.<region>.amazonaws.com/<userPoolId>/.well-known/openid-configuration` | open in a browser to check the values |
| Signing keys (JWKS) | `https://cognito-idp.<region>.amazonaws.com/<userPoolId>/.well-known/jwks.json` | **Overview** > Token signing key URL |
| Issuer | `https://cognito-idp.<region>.amazonaws.com/<userPoolId>` | checked in every token |
| Updated issuer (if the pool uses it) | `https://issuer-cognito-idp.<region>.amazonaws.com/<userPoolId>` | see the chapter *Custom domain or updated issuer* |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| Create a new application in the Amazon Cognito console | https://docs.aws.amazon.com/cognito/latest/developerguide/getting-started-user-pools-application.html | A.2; the AmazonCognitoPowerUser policy |
| Application-specific settings with app clients | https://docs.aws.amazon.com/cognito/latest/developerguide/user-pool-settings-client-apps.html | app client types, secret, Secrets Manager rotation, callback URL rules, Login pages settings |
| Using the Amazon Cognito prefix domain for managed login | https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-assign-domain-prefix.html | A.4, prefix rules, test sign-in page |
| Using your own domain for managed login | https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-add-custom-domain.html | custom domains |
| Managed login | https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-managed-login.html | branding versions, one-hour sign-in session, "Something went wrong" |
| User pool endpoints (federation endpoints) | https://docs.aws.amazon.com/cognito/latest/developerguide/federation-endpoints.html | endpoint table, discovery document, updated issuer |
| The token issuer endpoint | https://docs.aws.amazon.com/cognito/latest/developerguide/token-endpoint.html | token errors, refresh tokens without offline_access, client authentication |
| The authorize endpoint | https://docs.aws.amazon.com/cognito/latest/developerguide/authorization-endpoint.html | authorize errors |
| Revoking tokens | https://docs.aws.amazon.com/cognito/latest/developerguide/token-revocation.html | token revocation at logout |
| Adding SAML identity providers to a user pool | https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-managing-saml-idp.html | federated users, attribute mapping |
| SAML and OIDC identity provider responses | https://docs.aws.amazon.com/cognito/latest/developerguide/federation-endpoint-idp-responses.html | federated error responses |
| CreateUserPoolClient (API) | https://docs.aws.amazon.com/cognito-user-identity-pools/latest/APIReference/API_CreateUserPoolClient.html | app client settings and ranges |
| UpdateUserPoolClient (API) | https://docs.aws.amazon.com/cognito-user-identity-pools/latest/APIReference/API_UpdateUserPoolClient.html | turning managed secrets off |
| AWS re:Post: third-party IdP and IAM Identity Center for a user pool | https://repost.aws/knowledge-center/cognito-user-pool-iam-integration | menu path Applications > App clients |
| AWS News Blog: Improve your app authentication workflow with new Amazon Cognito features | https://aws.amazon.com/blogs/aws/improve-your-app-authentication-workflow-with-new-amazon-cognito-features/ | pictures of the console home, Set up your application, quick setup guide, Overview, Create Cognito domain, Managed login |
| How authentication works with Amazon Cognito | https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-how-to-authenticate.html | picture of the sign-in flow |
| SAML identity provider names and identifiers | https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-managing-saml-idp-naming.html | picture of the sign-in page with a corporate ID box |
| Authenticating users with Amazon Cognito user pools | https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools.html | picture of the user pool overview |
| OpenSearch forum: redirect_mismatch with AWS Cognito | https://forum.opensearch.org/t/redirect-mismatch-error-oidc-aws-cognito/1954 | wording of the redirect_mismatch page |
| GitLab forum: Omniauth with AWS Cognito returns redirect_mismatch | https://forum.gitlab.com/t/omniauth-with-aws-cognito-returns-error-error-redirect-mismatch/62858 | wording of the redirect_mismatch page |
