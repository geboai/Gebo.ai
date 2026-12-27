# Gebo.ai: AWS IAM Identity Center single sign-on guide

Sign in to Gebo.ai with your Identity Center users, through Amazon Cognito

The guide writes http://localhost:12999 as the address of Gebo.ai, the one of a local installation: use the address of this installation in its place.

## How to use this guide

Single sign-on needs two passes at the provider, because the sign-in (redirect) address of Gebo.ai contains a code that Gebo.ai creates only when the configuration is first saved. Follow the parts in order:

| Part | Where | Who | Result |
| --- | --- | --- | --- |
| **A** | AWS (Identity Center and Cognito) | its administrator | a client (application) for Gebo.ai: **Client ID**, **client secret** and the provider values Gebo.ai needs |
| **B** | Gebo.ai > Setup > Security | Gebo.ai administrator | the login configuration saved; its **Code** and its **redirect URL** known |
| **C** | AWS (Identity Center and Cognito) | its administrator | the Gebo.ai redirect URL registered on the client |
| **D** | Gebo.ai > Admin > Users and groups | Gebo.ai administrator | the people invited, the first login tested |
| **E** | both | both | troubleshooting: symptom, cause, fix; logs and deployment checks |

Conventions: **bold** marks the exact labels of buttons, menus and fields as they appear on screen; `monospaced text` marks values to type, addresses and commands; *italics* mark page titles and quoted messages. Replace the example values (`your-company`, `sso.your-company.com`, `<tenant-id>`...) with yours. The appendix **URL references** lists every address of the provider and every documentation page used.

## Read this first: why the path goes through Amazon Cognito

> **Important: IAM Identity Center cannot be used directly as the OpenID Connect sign-in provider of a third-party web application such as Gebo.ai.** This is how AWS documents the service, not a Gebo.ai choice: Identity Center signs people in to third-party applications with **SAML 2.0**, and its own OAuth 2.0 service serves only AWS tools and AWS managed applications.
> **The Gebo.ai provider entry "AWS IAM Identity Center (SSO) OIDC provider" does not work as shipped. Do not use it for now** (reasons below).
> **The working path:** Identity Center is the identity source, federated into an **Amazon Cognito** user pool through a SAML 2.0 application; Gebo.ai signs people in through Cognito with the entry **AWS Cognito Oauth2 provider**. People keep their Identity Center user name, password and multi-factor authentication.

#### What AWS documents

| Fact | AWS documentation (quoted) |
| --- | --- |
| Identity Center's OAuth 2.0 flows are only for AWS managed applications | "OAuth 2.0 grant flows are only available through AWS managed applications that support the flows." (SAML 2.0 and OAuth 2.0 apps (https://docs.aws.amazon.com/singlesignon/latest/userguide/customermanagedapps-saml2-oauth2.html)) |
| They let public clients (CLI, SDKs, IDE toolkits) get AWS credentials | "IAM Identity Center enables applications that run on public clients to retrieve temporary credentials to access AWS accounts and services programmatically on behalf of their users." (same page) |
| Only public clients can register | "The service supports only `public` as a client type. Anything other than public will be rejected by the service." (RegisterClient (https://docs.aws.amazon.com/singlesignon/latest/OIDCAPIReference/API_RegisterClient.html)). Gebo.ai is a confidential client with a secret. |
| The scopes are AWS service scopes | The supported scopes are `sso:account:access`, `codewhisperer:*`, `codecatalyst:read_write`, `redshift:connect`...: not `openid email profile`, which Gebo.ai needs (SAML 2.0 and OAuth 2.0 apps (https://docs.aws.amazon.com/singlesignon/latest/userguide/customermanagedapps-saml2-oauth2.html)). |
| No ID token | "The `idToken` is not implemented or supported." (CreateToken (https://docs.aws.amazon.com/singlesignon/latest/OIDCAPIReference/API_CreateToken.html)) |
| The token request is a JSON API call | CreateToken is `POST /token` with `Content-type: application/json` (same page). OpenID Connect clients, Gebo.ai included, send a form-encoded request. |
| The OIDC service covers the AWS CLI only | "The IAM Identity Center OIDC service currently implements only the portions of the OAuth 2.0 Device Authorization Grant standard ... that are necessary to enable single sign-on authentication with the AWS CLI." (OIDC API (https://docs.aws.amazon.com/singlesignon/latest/OIDCAPIReference/Welcome.html)) |
| "Customer managed" OAuth 2.0 applications sign in elsewhere | "To add a customer managed application that supports OAuth 2.0 to IAM Identity Center, you must specify a trusted token issuer. A trusted token issuer is an OAuth 2.0 authorization server that creates signed tokens." The application signs people in with **its own** provider (set up OAuth 2.0 apps (https://docs.aws.amazon.com/singlesignon/latest/userguide/customermanagedapps-trusted-identity-propagation-set-up-your-own-app-OAuth2.html)). |
| Third-party applications sign in with SAML 2.0 | "If your application supports SAML 2.0, you can connect it to an organization instance of IAM Identity Center." (customer managed apps (https://docs.aws.amazon.com/singlesignon/latest/userguide/customermanagedapps.html)). Gebo.ai has no SAML login, Amazon Cognito has: that is why Cognito sits in between. |

### The Gebo.ai entry "AWS IAM Identity Center (SSO) OIDC provider": do not use it for now

The Provider list of Gebo.ai offers this entry, and its form asks for **instanceId** and **region**. It cannot sign anybody in:

- It sends the browser to addresses on `https://identitycenter.amazonaws.com/ssoins-<instanceId>/...` (authorize, token, user info, keys). These addresses are in no AWS document, and the host `identitycenter.amazonaws.com` has **no DNS address** (checked on 2026-12-18): after the click the browser shows "This site can't be reached". The same string is shown in the Identity Center console as **Issuer URL**, but it is an identifier, not a server.
- Even at the right host, Identity Center offers no user info endpoint, no ID token and no confidential clients (table above).
- The form describes **instanceId** as "IAM Identity Center instance id (ssoins-xxxx)", but Gebo.ai already writes `ssoins-` in front of it: pasting `ssoins-1234567890abcdef` gives `ssoins-ssoins-...`.
- The **region** attribute is asked for but used in no address.

#### Other ways

| Option | When it fits |
| --- | --- |
| **Identity Center federated into Amazon Cognito** (this guide) | The people are in Identity Center (its own directory or an external identity source) and you want them to use their Identity Center sign-in. Needs an **organization instance** of Identity Center. |
| **Gebo.ai directly on Identity Center's identity source** | When Identity Center itself federates an external provider (Microsoft Entra ID, Okta, Google Workspace...), give Gebo.ai the same provider: **Microsoft Entra Id multitenant auth provider (for private organizations)**, **Generic custom OAUTH2 provider** (Okta) or **Google auth provider**. Same people, no AWS step. See the Gebo.ai guide of that provider. |
| **Keycloak brokering Identity Center through SAML** | Keycloak acts as SAML service provider of an Identity Center SAML 2.0 application and as OpenID Connect provider of Gebo.ai (**Keycloak OIDC auth provider**). Only for installations that already run Keycloak; not detailed here. |

## Overview

The sign-in goes through three systems. The person clicks the Gebo.ai button; Gebo.ai sends the browser to Amazon Cognito (OpenID Connect); Cognito sends it to IAM Identity Center (SAML 2.0); the person signs in there; Identity Center answers Cognito with a SAML assertion; Cognito answers Gebo.ai with an authorization code and tokens.

| Item | Details |
| --- | --- |
| Gebo.ai provider entry | **AWS Cognito Oauth2 provider** (not AWS IAM Identity Center (SSO) OIDC provider). |
| What AWS must have | An **organization instance** of IAM Identity Center ("For the instance type, you must choose an organization instance of IAM Identity Center that you create in the AWS Organizations management account", re:Post (https://repost.aws/knowledge-center/cognito-user-pool-iam-integration)); an Amazon Cognito **user pool** with a **prefix domain** and an **app client** of type **Traditional web application**; a **SAML 2.0 application** in Identity Center; a **SAML identity provider** in the user pool. |
| Who does Part A | An administrator of the organization's management account, or the delegated administrator of Identity Center (A.2, A.4); an AWS identity allowed to create user pools, for example with the `AmazonCognitoPowerUser` policy (A.3, A.5, A.6). |
| Match users by | **E-mail**. Identity Center sends the e-mail as a SAML attribute; Cognito names federated users `<ProviderName>_<id>`, so the login name is not usable for invitations. |
| What it gives | People sign in to Gebo.ai with the button **Company AWS** on the Gebo.ai login page, using their account at the provider (password, multi-factor authentication and policies of the provider). Password and API key logins keep working. |
| Protocol | OpenID Connect (OAuth 2.0 authorization code flow) with a **confidential client**: Gebo.ai's server exchanges the code with a **client secret** and sends PKCE (`S256`). There is no "public client" option. |
| Scopes Gebo.ai asks for | `openid profile email`. They are fixed: the Gebo.ai form has no scope field. |
| Redirect address to register | `<Gebo.ai address>/login/oauth2/code/<Code>`, for example `http://localhost:12999/login/oauth2/code/keycloak-a514baf2-...`. Only this one is needed (B.4). |
| Who may sign in | By default only people a Gebo.ai administrator has **invited** (created as users bound to this configuration, D.1). Others see *Access refused*. Automatic creation of every signed-in person is an `application.yml` option (D.3). |
| What Gebo.ai receives | The identity (permanent id), the e-mail address or the login name, first and last name. Groups and roles are **not** taken from the provider: give roles and groups in Gebo.ai. |

### Before you start

- Access to the Identity Center console of the **organization instance**, in its Region.
- An AWS identity that may create Cognito user pools, in the Region you choose for the pool.
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` for a local test; the public HTTPS address in production: Cognito accepts `http://` only for `localhost`).
- The Identity Center users or groups who may use Gebo.ai, each with an e-mail address.
- Network access from the Gebo.ai server to `*.amazoncognito.com` and `cognito-idp.<region>.amazonaws.com` on port 443. Gebo.ai never calls Identity Center itself.

### Values you will carry

| Value | From | To |
| --- | --- | --- |
| User pool ID (`eu-west-1_AbCdEfGhI`) and domain prefix | Cognito (A.3) | the audience and ACS URL of the Identity Center application (A.4); Gebo.ai **userPoolId**, **cognitoDomain** |
| ACS URL `https://<prefix>.auth.<region>.amazoncognito.com/saml2/idpresponse` | built from the Cognito domain | Identity Center: **Application Assertion Consumer Service (ACS) URL** (A.4) |
| Audience `urn:amazon:cognito:sp:<userPoolId>` | built from the User pool ID | Identity Center: **Application SAML audience** (A.4) |
| IAM Identity Center SAML metadata file (URL) | Identity Center application (A.4) | Cognito: **Metadata document URL** of the SAML provider (A.5) |
| Client ID, client secret, Region | Cognito app client (A.3) | Gebo.ai **Client ID**, **Secret key**, **region** |
| Gebo.ai redirect URL | Gebo.ai **Modify** (B.4) | Cognito **Allowed callback URLs** (Part C) |

## Part A. In AWS: connect Identity Center to Cognito and register Gebo.ai

Sources of every step: AWS re:Post Knowledge Center, How do I use a third-party IdP to configure IAM Identity Center for my Amazon Cognito user pool? (https://repost.aws/knowledge-center/cognito-user-pool-iam-integration) and Adding SAML identity providers to a user pool (https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-managing-saml-idp.html). AWS publishes no picture of the Identity Center SAML application form nor of the Cognito SAML provider form: those screens are described in words.

### A.1 Who does what

| Step | Console | Who |
| --- | --- | --- |
| A.2 Find the Identity Center instance | IAM Identity Center | Identity Center administrator |
| A.3 Cognito user pool, domain and app client | Amazon Cognito | Cognito administrator |
| A.4 SAML 2.0 application in Identity Center | IAM Identity Center | Identity Center administrator |
| A.5 SAML identity provider in Cognito | Amazon Cognito | Cognito administrator |
| A.6 Enable the provider on the app client | Amazon Cognito | Cognito administrator |

### A.2 Find the Identity Center instance and its Region

1. Sign in to the AWS console of the management account (or of the delegated administrator account) and open IAM Identity Center: search "IAM Identity Center", or go to `https://console.aws.amazon.com/singlesignon`. Identity Center lives in one Region: choose it in the Region selector (the form `https://console.aws.amazon.com/singlesignon/home?region=<region>` is the general console convention, not written in the AWS docs).
2. On the **Dashboard**, the left pane shows *Managing instance ssoins-...* and the **Settings summary** shows the **Region**, the **AWS access portal URL** and the **Issuer URL** ("On the Dashboard page, the Issuer URL is in the settings summary", AWS CLI guide (https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-sso.html)). You need none of them in Gebo.ai; they confirm you are on the right instance.
3. Check that it is an **organization instance** (created in the AWS Organizations management account). An account instance cannot be used for this setup.

### A.3 Amazon Cognito: user pool, domain and app client

Every Cognito screen of this step is described with pictures in the *Amazon Cognito single sign-on guide* (Part A). In short:

1. Amazon Cognito console (`https://console.aws.amazon.com/cognito/v2/idp/user-pools`, Region selector first) > **Create user pool** (or **Get started for free in less than five minutes**). On **Set up your application**: **Application type** **Traditional web application** (it has a client secret, which cannot be added later); name `Gebo.ai`; **Options for sign-in identifiers** **Email**; **Required attributes for sign-up** include **email**; return URL `http://localhost:12999/login/oauth2/code/pending` (temporary, replaced in Part C). Click **Create** and then **Go to overview** (create an application (https://docs.aws.amazon.com/cognito/latest/developerguide/getting-started-user-pools-application.html)).
2. If the console offers **Store secret in AWS Secrets Manager - recommended**, turn it **off**: with it on, Cognito rotates the client secret every 7 days and the Gebo.ai login fails with `invalid_client` after the rotation (app clients (https://docs.aws.amazon.com/cognito/latest/developerguide/user-pool-settings-client-apps.html)). If the client already shows a secret ARN instead of a secret, create a new app client with the option off, or turn managed secrets off with UpdateUserPoolClient (https://docs.aws.amazon.com/cognito-user-identity-pools/latest/APIReference/API_UpdateUserPoolClient.html).
3. **Overview**: copy the **User pool ID** (for example `eu-west-1_AbCdEfGhI`); the part before `_` is the **Region**.
4. **Branding** > **Domain**: note the Cognito domain prefix, or create one with **Actions** > **Create Cognito domain** (lowercase letters, digits and hyphens; not containing aws, amazon or cognito; unique in the Region). The full domain is `https://<prefix>.auth.<region>.amazoncognito.com` (prefix domain (https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-assign-domain-prefix.html)).
5. **Applications** > **App clients** > the Gebo.ai client: copy **Client ID** and **Client secret**. Leave **Enable token revocation** on (Edit > Advanced configuration) and **email** and **email_verified** readable (Attribute read and write permissions).
6. Write down the two values Identity Center needs, built from the domain and the pool id:
  - ACS URL: `https://<prefix>.auth.<region>.amazoncognito.com/saml2/idpresponse`, for example `https://your-company.auth.eu-west-1.amazoncognito.com/saml2/idpresponse`
  - Audience: `urn:amazon:cognito:sp:<userPoolId>`, for example `urn:amazon:cognito:sp:eu-west-1_AbCdEfGhI`

### A.4 IAM Identity Center: the SAML 2.0 application

1. Identity Center console > left menu **Application assignments** > **Applications** > tab **Customer managed** > **Add application**.
2. **Setup preference**: **I have an application I want to set up**. **Application type**: **SAML 2.0**. Click **Next**.
3. **Configure application**: enter a display name, for example `Gebo.ai via Cognito`, and a description if you like.
4. Copy the URL of the **IAM Identity Center SAML metadata file** (or **Download** the file). Cognito reads it in A.5.
5. **Application metadata** > **Manually type your metadata values**:
  - **Application Assertion Consumer Service (ACS) URL**: `https://<prefix>.auth.<region>.amazoncognito.com/saml2/idpresponse`
  - **Application SAML audience**: `urn:amazon:cognito:sp:<userPoolId>`
6. Click **Submit**.
7. On the application's **Details** page: **Actions** > **Edit attribute mappings**:
  - `Subject` maps to `${user:subject}`, format **Persistent**;
  - add a line: `email` maps to `${user:email}`, format **Basic**.
8. Click **Submit**. AWS: "IAM Identity Center sends the attribute mappings to Amazon Cognito when you sign in. Make sure that you map all your user pool's required attributes." (re:Post (https://repost.aws/knowledge-center/cognito-user-pool-iam-integration))
9. Section **Assigned users and groups** > **Assign users and groups**: choose the people or groups allowed into Gebo.ai > **Assign**. People not assigned cannot use the application.

> **Warning:** Keep `Subject` = `${user:subject}` with format **Persistent**. Cognito: "Any variation in the value of a user's name ID creates a new user profile" (SAML identity providers (https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-managing-saml-idp.html)).

### A.5 Amazon Cognito: add Identity Center as SAML identity provider

1. Cognito console > the user pool > left menu **Authentication** > **Social and external providers** > **Add an identity provider** > **SAML**.
2. **Provider name**: `IdentityCenter` (people may see it on the Cognito page; federated users are named `IdentityCenter_<id>`).
3. **IdP-initiated SAML sign-in**: **Accept SP-initiated SAML assertions only**. Gebo.ai starts the sign-in from its own page.
4. **Metadata document source**: **Metadata document URL**, with the URL copied in A.4 step 4. "Amazon Cognito automatically refreshes metadata from the metadata URL".
5. **Map attributes**: user pool attribute **email** from the SAML attribute `email`.
6. Click **Create**.

### A.6 Amazon Cognito: Login pages of the Gebo.ai app client

1. **Applications** > **App clients** > the Gebo.ai client > tab **Login pages** > **Edit**.
2. **Identity providers**: select **IdentityCenter**. Clear **Cognito user pool** if only Identity Center people may enter Gebo.ai (then Cognito sends people straight to Identity Center).
3. **Allowed callback URLs**: `http://localhost:12999/login/oauth2/code/pending` for now (Part C replaces it).
4. **OAuth 2.0 grant types**: **Authorization code grant**. **OpenID Connect scopes**: **OpenID**, **Email**, **Profile**.
5. Click **Save changes**.

> **Note:** Cognito gives Gebo.ai a refresh token with every authorization code, so sessions renew without extra scopes. Gebo.ai also sends PKCE (`S256`), which Cognito accepts.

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
| **Description** | The text of the **button on the login page**: write what people recognise. Up to 120 characters. | `Company AWS` (people see it on the button: for example "Sign in with your AWS account") |
| **Code** | Read-only. Empty now; Gebo.ai creates it at **Save** as `<provider>-<random id>`. It is part of the redirect address. | `aws_cognito-a514baf2-...` |
| **Provider** | Chosen in B.1; cannot be changed after the first save. | AWS Cognito Oauth2 provider |
| **Configuration purpose** | **Authentication** (people sign in to Gebo.ai). *Integration client* is for connections of Gebo.ai to other systems and never appears on the login page. | **Authentication** |
| **Match users by** | **E-mail**: the `email` Identity Center sends through Cognito becomes the Gebo.ai username. Do not use **Login name**: for federated people it is `IdentityCenter_<id>`. | **E-mail** |
| **Accepted audiences** | Leave **empty**: Gebo.ai then accepts only tokens issued to the Client ID below. Fill it only to also accept other applications of the same provider (for example the office plugins): enter **their client ids together with this Client ID**, separated by commas. | empty |
| **Client ID** * | The **Client ID** of the Cognito app client (A.3). | `1example23abc4def5ghi6jkl7m` |
| **Secret key** * | The **Client secret** of the Cognito app client (A.3). Paste it exactly, with no spaces or line breaks before or after. | the secret |
| **cognitoDomain** (help text "AWS Cognito domain") | Only the **prefix** of the Cognito domain: no `https://`, no `.auth.<region>.amazoncognito.com`. | `your-company` |
| **userPoolId** (help text "AWS Cognito uer pool", typo on screen) | The Cognito **User pool ID**. | `eu-west-1_AbCdEfGhI` |
| **region** | The Region of the Cognito pool (the part of the pool id before `_`), not the Region of Identity Center. | `eu-west-1` |

> **Important:** Choose **AWS Cognito Oauth2 provider** in **Provider**, not *AWS IAM Identity Center (SSO) OIDC provider*. Gebo.ai talks only to Cognito: Identity Center is behind it.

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

1. Cognito console (Region of the pool) > **User pools** > the pool > **Applications** > **App clients** > the Gebo.ai client > tab **Login pages** > **Edit**.
2. In **Allowed callback URLs** replace `http://localhost:12999/login/oauth2/code/pending` with the address copied in B.4, for example `http://localhost:12999/login/oauth2/code/aws_cognito-a514baf2-d4b0-457b-8165-bf02b4d54a8e` (in production `https://gebo.your-company.com/login/oauth2/code/aws_cognito-...`).
3. Click **Save changes**.
- Cognito "requires HTTPS over HTTP except for http://localhost"; other hosts "require an exact match to a registered callback URL" (app clients (https://docs.aws.amazon.com/cognito/latest/developerguide/user-pool-settings-client-apps.html)): scheme, host, port, path and trailing slash.
- Nothing changes in Identity Center: it talks only to Cognito (ACS URL of A.4).

> **Important: Start from Gebo.ai, not from the AWS access portal.** The application appears as a tile in the AWS access portal of the assigned people. AWS: "Starting an IdP-initiated sign in with the AWS access portal for IAM Identity Center doesn't work" unless IdP-initiated sign-in and a relay state are configured (re:Post (https://repost.aws/knowledge-center/cognito-user-pool-iam-integration)). Tell people to open the Gebo.ai login page and click the button.

## Part D. Invite the users and test the login

### D.1 Invite a person (create the Gebo.ai user)

With the default login policy, a person can sign in only if a Gebo.ai user bound to this configuration already exists. The administrator creates it once; the first login completes it.

1. Side menu **Admin** (`http://localhost:12999/ui/admin`) > tab **Users and groups** > **new user**.
2. **Authentication provider**: choose **AWS Cognito Oauth2 provider**. The field **Login configuration** appears: choose the configuration of Part B (its description and Code).
3. **Username**: the e-mail address the person has in IAM Identity Center (sent as the `email` attribute, A.4), for example `jane.doe@example.com`.
4. **First name** and **Surname** (required), **E-mail** (optional: the sign-in writes the provider's one), **User roles**: at least **USER**; add **ADMIN** for administrators. No password is asked for single sign-on users.
5. Click **Insert**.

> **Tip:** Usernames are stored in lower case and cannot be changed later. Groups and roles are not read from the provider: add the person to Gebo.ai groups (Admin > Users and groups > groups) to give access to knowledge bases.

### D.2 Test the login

1. Open a **private (incognito) browser window**, so that your administrator session does not interfere, and go to `http://localhost:12999/ui/login`. Under **Login using provider** there is a button with the Description of Part B.
2. Click the button. The browser goes to the provider's sign-in page (Cognito, on `https://<prefix>.auth.<region>.amazoncognito.com`), which hands it to the IAM Identity Center sign-in page: straight away when **IdentityCenter** is the only identity provider of the app client, otherwise after the person chooses it on the Cognito page.
3. Sign in as the invited person. Use the Identity Center user name and password (and the multi-factor step, if Identity Center asks for it). The browser comes back to Gebo.ai (`/ui/oauth2-land`, then the chat). The person's e-mail appears at the top of the side menu.
4. In Admin > Users and groups open the user again: **Permanent id at the provider** is now filled. Gebo.ai recognises the person by this id from now on, even if the e-mail changes at the provider. **Clear** lets the person in again if the provider gives them a new id (account recreated).

### D.3 A person who was not invited

A person the provider accepts but Gebo.ai does not know comes back to the login page with this notice:

| Notice | Meaning |
| --- | --- |
| *Access refused* "Your identity provider recognised you, but this Gebo.ai installation did not accept the login. Ask an administrator to add your account, with the e-mail address or the login name the provider knows you by." | Any refusal during the sign-in: person not invited, user disabled, username different from the provider value, user bound to another provider or configuration, missing e-mail, token check failed. The exact reason is in the logs (E.3). |
| *Login refused* "The identity provider issued no token this installation can verify for the user: the login configuration <Code> has to be checked..." | The provider accepted, but Gebo.ai can verify none of its tokens: Accepted audiences, issuer or keys (E.1). |
| *Wrong login status* "Too slow scripting or network" | More than 10 minutes between the click and the return (slow multi-factor step). Click the button again. |
| *Session expired* | The session ended (provider lifetimes, D.4). Sign in again. |

To let everybody the provider accepts in without inviting them, an operator sets `ai.gebo.security.loginPolicy: TRUST_EVERY_OAUTH_IDENTITY` in `application.yml` (environment variable `AI_GEBO_SECURITY_LOGINPOLICY`) and restarts Gebo.ai. The users created this way get the **USER** role only. Restrict who can sign in at the provider first: assign only the allowed users or groups to the Identity Center application (A.4 step 9), and clear **Cognito user pool** from the identity providers of the app client (A.6).

### D.4 Sessions and logout

- After the sign-in the browser holds the **provider's token**; Gebo.ai renews it with the provider's refresh token shortly before it expires. So the session lasts as long as the provider allows: the Cognito refresh token (default 30 days, app client token expiration); access and ID tokens last 1 hour and are renewed. A person removed from the Identity Center application can still renew until the Cognito refresh token expires or is revoked: to cut access at once, also disable the user in Gebo.ai.
- A person disabled at the provider, or whose provider session ended, loses the Gebo.ai session at the next renewal (within minutes).
- **Logout** in Gebo.ai ends the Gebo.ai session only. The person stays signed in at the provider: the next click on the button may sign them in without asking the password again. Gebo.ai also revokes the session's refresh token at Cognito. The sessions at Cognito and at Identity Center stay open.
- Several devices or browsers are separate sessions. An administrator can revoke sessions in Admin > Users and groups.

## Part E. Troubleshooting

### E.1 Messages of AWS (Identity Center and Cognito)

Cognito reports errors on its own error page or back to Gebo.ai as `error=...` and `error_description=...` in the address (identity provider responses (https://docs.aws.amazon.com/cognito/latest/developerguide/federation-endpoint-idp-responses.html)); token errors appear in the Gebo.ai log (E.3).

| Symptom or message | Cause | Fix |
| --- | --- | --- |
| After the Gebo.ai button: "This site can't be reached", the address is on `identitycenter.amazonaws.com` | The configuration uses the entry *AWS IAM Identity Center (SSO) OIDC provider*, whose addresses do not resolve. | Create a configuration with **AWS Cognito Oauth2 provider** (Part B) and delete the other one. |
| Same, with `ssoins-ssoins-` in the address | The instance id was entered with its `ssoins-` prefix in that entry. | Do not use that entry (see *Read this first*). |
| Cognito error after the Identity Center sign-in; `error_description` mentions the audience or the SAML response | **Application SAML audience** is not exactly `urn:amazon:cognito:sp:<userPoolId>`, or the ACS URL is wrong. | Fix both in the Identity Center application (A.4). Cognito "requires an audience restriction value that matches this URN in the SAML response" (SAML identity providers (https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-managing-saml-idp.html)). |
| Identity Center says the person cannot access the application | The person or their group is not assigned to the application. | **Assigned users and groups** > **Assign users and groups** (A.4 step 9). |
| Every login creates a new user in the Cognito pool | The SAML Subject is not stable. | Keep `Subject` = `${user:subject}`, **Persistent** (A.4 step 7). |
| *Access refused* in Gebo.ai after a successful Identity Center sign-in | `email` not mapped (Identity Center attribute mapping or Cognito attribute mapping), or the person is not invited in Gebo.ai. | Add the `email` mapping in A.4 and A.5; invite the person with that e-mail (D.1). |
| Clicking the tile in the AWS access portal fails | IdP-initiated sign-in is not set up. | Start from the Gebo.ai login page (Part C). |
| Cognito page `.../error?error=redirect_mismatch` | The Gebo.ai redirect address is not in **Allowed callback URLs**. | Part C; compare with `redirect_uri` in the address bar. |
| `error=unauthorized_client` / `error=invalid_scope` | Authorization code grant, or the OpenID, Email, Profile scopes, not enabled on the app client. | A.6. |
| Gebo.ai log: token endpoint `invalid_client` | Wrong secret; secret rotated by Secrets Manager; client without a secret. | Copy the secret again; managed secrets off; Traditional web application client (A.3). |
| Gebo.ai log: token endpoint `invalid_grant` | Code reused or older than 5 minutes; the client cannot read `email_verified`. | Retry; make **email** and **email_verified** readable (token endpoint (https://docs.aws.amazon.com/cognito/latest/developerguide/token-endpoint.html)). |
| Browser cannot resolve `<something>.auth.<region>.amazoncognito.com` | Full address typed in **cognitoDomain**, or wrong **region** (for example the Identity Center Region). | Prefix only; the Region of the Cognito pool. |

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

Cognito: the federated users appear in the pool (**User management** > **Users**) as `IdentityCenter_<id>` after their first sign-in, with the mapped e-mail: check that the e-mail is there. Identity Center: the application's assignments show who may sign in.

### E.4 Alternative: declare the configuration in application.yml

An operator can declare the configuration in the Gebo.ai configuration file instead of the Setup screen. Advantage: the registration id is chosen, so the redirect address is known before anything is saved (no two-pass flow). The configuration is then read-only in the screen, and a change needs a restart. Protect the file: it holds the secret (or use the environment variable `AI_GEBO_SECURITY_OAUTH2CONFIGS_0_CLIENT_SECRET`).

```
ai:
  gebo:
    security:
      loginPolicy: REQUIRE_INVITATION
      oauth2configs:
        - registrationId: aws-company            # fixed id: redirect URL known in advance
          description: Company AWS
          provider: aws_cognito                  # Cognito, federated with Identity Center
          configurationType: AUTHENTICATION
          userMatching: EMAIL
          client:
            clientId: 1example23abc4def5ghi6jkl7m
            secret: <client secret>
            customAttributes:
              cognitoDomain: your-company        # the prefix only
              userPoolId: eu-west-1_AbCdEfGhI
              region: eu-west-1                  # Region of the Cognito pool
          resourceServerAudiences: []            # empty = only the Client ID
```

Redirect address to register at the provider for this example: `https://<gebo.ai address>/login/oauth2/code/aws-company`.

## URL references

Every address of AWS (IAM Identity Center and Amazon Cognito) used in this guide, written out in full so that it can be opened, copied or checked even on paper. Values between angle brackets (`<your-server>`, `<tenant-id>`...) are your own; the "How to get there" column gives the menu path that reaches the same page when a direct link does not open it.

### Pages of AWS (IAM Identity Center and Amazon Cognito)

| Page | Address | How to get there |
| --- | --- | --- |
| IAM Identity Center console | https://console.aws.amazon.com/singlesignon | AWS console search > "IAM Identity Center" |
| IAM Identity Center console in a given Region | `https://console.aws.amazon.com/singlesignon/home?region=<region>`<br>not confirmed in the AWS docs (general console convention) | Region selector (top right) |
| Identity Center Dashboard (instance, Region, Issuer URL) | -<br>no documented direct link | IAM Identity Center > **Dashboard** > **Settings summary** |
| Identity Center Settings (identity source) | -<br>no documented direct link | IAM Identity Center > **Settings** > tab **Identity source** |
| Identity Center: add the SAML application | -<br>no documented direct link | **Application assignments** > **Applications** > tab **Customer managed** > **Add application** |
| AWS access portal | `https://<d-xxxxxxxxxx or alias>.awsapps.com/start`<br>or `https://ssoins-<id>.portal.<region>.app.aws` | Dashboard > **AWS access portal URL** |
| Cognito user pools list | https://console.aws.amazon.com/cognito/v2/idp/user-pools<br>opens in the Region of the Region selector | Amazon Cognito > **User pools** |
| Cognito user pool Overview | -<br>no documented direct link | **User pools** > the pool > **Overview** |
| Cognito domain | -<br>no documented direct link | the pool > **Branding** > **Domain** |
| Cognito SAML identity provider | -<br>no documented direct link | the pool > **Authentication** > **Social and external providers** > **Add an identity provider** > **SAML** |
| Cognito app client, Login pages | -<br>no documented direct link | the pool > **Applications** > **App clients** > the client > tab **Login pages** > **Edit** |
| Cognito SAML ACS URL (for Identity Center) | `https://<prefix>.auth.<region>.amazoncognito.com/saml2/idpresponse` | built from the Cognito domain |
| Cognito SAML audience (for Identity Center) | `urn:amazon:cognito:sp:<userPoolId>`<br>not an address: a URN | built from the User pool ID |
| Cognito sign-in pages (prefix domain) | `https://<prefix>.auth.<region>.amazoncognito.com` | **Branding** > **Domain** |
| Cognito discovery document | `https://cognito-idp.<region>.amazonaws.com/<userPoolId>/.well-known/openid-configuration` | open in a browser to check the values |
| Cognito signing keys | `https://cognito-idp.<region>.amazonaws.com/<userPoolId>/.well-known/jwks.json` | **Overview** > Token signing key URL |
| Cognito authorize, token, user info, revoke | `https://<prefix>.auth.<region>.amazoncognito.com/oauth2/authorize` | built by Gebo.ai; also `/oauth2/token`, `/oauth2/userInfo`, `/oauth2/revoke` |
| Identity Center OIDC service (AWS CLI only) | `https://oidc.<region>.amazonaws.com`<br>mentioned to explain *Read this first* | not usable by Gebo.ai |
| Issuer URL shown by Identity Center | `https://identitycenter.amazonaws.com/ssoins-<id>`<br>an identifier: the host has no DNS address | Dashboard > Settings summary |

### Documentation pages

The vendor documentation this guide is based on, and the source of every vendor picture.

| Document | Address | Used for |
| --- | --- | --- |
| IAM Identity Center: SAML 2.0 and OAuth 2.0 applications | https://docs.aws.amazon.com/singlesignon/latest/userguide/customermanagedapps-saml2-oauth2.html | OAuth 2.0 only for AWS managed applications; public clients; scopes |
| IAM Identity Center OIDC API: RegisterClient | https://docs.aws.amazon.com/singlesignon/latest/OIDCAPIReference/API_RegisterClient.html | only public clients |
| IAM Identity Center OIDC API: CreateToken | https://docs.aws.amazon.com/singlesignon/latest/OIDCAPIReference/API_CreateToken.html | no ID token; JSON token request |
| IAM Identity Center OIDC API: Welcome | https://docs.aws.amazon.com/singlesignon/latest/OIDCAPIReference/Welcome.html | the OIDC service serves the AWS CLI |
| AWS CLI: configure IAM Identity Center authentication | https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-sso.html | Issuer URL, regional OIDC endpoints |
| Set up customer managed OAuth 2.0 applications | https://docs.aws.amazon.com/singlesignon/latest/userguide/customermanagedapps-trusted-identity-propagation-set-up-your-own-app-OAuth2.html | trusted token issuer; menu path to Customer managed applications |
| Customer managed applications | https://docs.aws.amazon.com/singlesignon/latest/userguide/customermanagedapps.html | SAML 2.0 for third-party applications |
| AWS re:Post: use a third-party IdP to configure IAM Identity Center for a Cognito user pool | https://repost.aws/knowledge-center/cognito-user-pool-iam-integration | every step of A.4 to A.6; organization instance; IdP-initiated sign-in |
| Amazon Cognito: adding SAML identity providers to a user pool | https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-managing-saml-idp.html | A.5, audience URN, name ID |
| Amazon Cognito: SAML and OIDC identity provider responses | https://docs.aws.amazon.com/cognito/latest/developerguide/federation-endpoint-idp-responses.html | error responses |
| Amazon Cognito: create a new application | https://docs.aws.amazon.com/cognito/latest/developerguide/getting-started-user-pools-application.html | A.3 |
| Amazon Cognito: application-specific settings with app clients | https://docs.aws.amazon.com/cognito/latest/developerguide/user-pool-settings-client-apps.html | client types, Secrets Manager rotation, callback rules |
| Amazon Cognito: prefix domain | https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-assign-domain-prefix.html | A.3 domain |
| Amazon Cognito: user pool endpoints | https://docs.aws.amazon.com/cognito/latest/developerguide/federation-endpoints.html | discovery document and endpoints |
| Amazon Cognito: token endpoint | https://docs.aws.amazon.com/cognito/latest/developerguide/token-endpoint.html | token errors |
| Amazon Cognito: revoking tokens | https://docs.aws.amazon.com/cognito/latest/developerguide/token-revocation.html | logout revocation |
| Amazon Cognito: UpdateUserPoolClient (API) | https://docs.aws.amazon.com/cognito-user-identity-pools/latest/APIReference/API_UpdateUserPoolClient.html | turning managed secrets off |
| Setting up trusted identity propagation with Amazon Redshift Query Editor V2 (legacy experience) | https://docs.aws.amazon.com/singlesignon/latest/userguide/setting-up-tip-redshift.html | pictures of the Identity Center Dashboard and of the AWS access portal |
| Setting up a trusted token issuer | https://docs.aws.amazon.com/singlesignon/latest/userguide/setuptrustedtokenissuer.html | picture of the trusted token issuer flow |
| Understand application properties in the IAM Identity Center console | https://docs.aws.amazon.com/singlesignon/latest/userguide/appproperties.html | picture of the SAML sign-in to a third-party application |
| Amazon Cognito: Using SAML identity providers with a user pool | https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-saml-idp.html | picture of the Cognito SAML federation flow |
| AWS News Blog: Improve your app authentication workflow with new Amazon Cognito features | https://aws.amazon.com/blogs/aws/improve-your-app-authentication-workflow-with-new-amazon-cognito-features/ | pictures of the user pool Overview and of Create Cognito domain |
