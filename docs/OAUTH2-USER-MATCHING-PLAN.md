# OAuth2 user matching: action plan

How a person who signs in through an OAuth2 provider is matched to a Gebo.ai user, and what
that changes in Gebo.ai (community), Gebo.ai Pro and Gebo.ai Enterprise.

- **Status:** the community part (sections 3, 4 and 5) is implemented on this branch; Pro and
  Enterprise (section 6) are not started. What was built differently from the plan is in
  [section 12](#12-as-built-in-the-community-repository).
- **Grounded on:** `develop` of the three repositories on 2026-11-29, all at version
  `1.0.7.0-SNAPSHOT`: Gebo.ai `8ed19724a`, Gebo.ai.pro `661d75b`, Enterprise.gebo.ai `9384708`.
- **Every decision is taken.** The last one is in [section 10](#10-people-who-are-not-in-gebo-yet).

## 1. Decisions taken

| # | Decision |
|---|---|
| D1 | Each OAuth2 login configuration says how provider users are matched to Gebo users: by **e-mail** (the default when nothing is set) or by **login name**. |
| D2 | The setting is stored on the OAuth2 configuration, and only when the configuration is used for logins (`AUTHENTICATION`). |
| D3 | "Login name" is the provider's login-name claim, declared per provider in the `AuthProvider` enum. |
| D4 | The setting can change only while no user references the configuration. |
| D5 | The user record gets an **e-mail** field: written from the provider at an SSO sign-in, or typed by an administrator. It is **not unique**. |
| D6 | In e-mail mode, automatic onboarding writes the provider e-mail as the Gebo username, which is unique system-wide. |
| D7 | The user record gets the **id of its login configuration**. It is mandatory when a user is inserted with a provider that is neither local nor LDAP, chosen in a second listbox that lists the login configurations of that provider. |
| D8 | The user record gets the provider's **permanent id**. A sign-in matches on configuration + permanent id first, then on the field of D1. |
| D9 | An API call with a provider token follows the same rule. When the token lacks the configured field, Gebo asks the provider's user-info endpoint with that token. |
| D10 | An OAuth2 configuration with one or more users cannot be deleted, from the UI or by services. |
| D11 | The Enterprise SSO binding for ACL import is part of this plan. |
| D12 | Under that binding, a configuration in e-mail mode resolves a remote person before the Gebo user exists. |

Assumptions stated during the discussion and not objected to:

- **A1.** Editing an existing SSO user that has no configuration yet also requires one. It is
  preselected when only one configuration matches the provider.
- **A2.** A user bound to one configuration is refused through another configuration of the same
  provider.

Refinement found while grounding D8: the permanent-id claim is per provider too. Microsoft's
`sub` differs for each client application; `oid` is the same across applications. A token
issued to another client carries a different `sub` for the same person.

## 2. What exists today

### 2.1 Three rules decide the username

| Path | Where | Rule |
|---|---|---|
| Browser SSO login (community) | `GOauth2LoginPolicyEnforcer:128`; default sync in `GOauth2UserSyncServiceConditionedImplementationProviderImpl:28`; token subject in `LocalJwtTokenProvider:373` (`principal.getEmail()`); `SecurityUtils:16` | `email`, hard-coded. A provider that sends no `email` is refused ("Missing email attribute"). |
| Provider token on an API call (community) | `OAuth2UsernameClaims`, used by `GJwtAuthenticationConverter`, `GOpaqueTokenAuthenticationConverter` and their reactive variants | First present of `email`, `preferred_username`, `upn`, `cognito:username`, `sub`. |
| Enterprise onboarding | `AbstractGeboOauth2UserSyncService.resolveEmail` (module `gebo.security.oauth2.users.onboarding`) | `email`, else `preferred_username`, else `upn`; Cognito adds `cognito:username`. |

### 2.2 The user record

- `User` (`gebo.architecture.security`) has `username` as its Mongo `_id`, lower-cased when the
  user is created (`User.assignValues`). It cannot be renamed.
- It has no e-mail field and no reference to an OAuth2 configuration, only the provider type
  (`provider`, an `AuthProvider`).
- `createUserIfNotExists` (`GUsersAdminServiceImpl:475`) stores the username, the role `USER`
  and the provider. It ignores the provider's attributes.
- Enterprise stamps `customInfos.oauth2User` (registration id, subject, username claim). Nothing
  reads it back.
- These stores hold the username as a key: ACL ids (`user:<username>`), group members, chats,
  knowledge bases, userspace, API keys, sessions, usage records, system messages, password
  secrets (`user:<username>`).

### 2.3 The OAuth2 configuration

- `Oauth2RuntimeConfiguration` is a Mongo document, or declared under
  `ai.gebo.security.oauth2configs` in `application.yml` (then read-only).
- `providerConfig.userNameAttribute` only names Spring's principal. The provider library sets it
  to `sub` for Google, Microsoft and Cognito.
- The admin form (`gebo-ai-oauth2-registration.component`) shows neither `userNameAttribute` nor
  scopes. A login configuration saved from it logs in with `openid profile email`.
- Update and delete (`GOauth2ConfigurationServiceImpl`) check only the read-only flag.

### 2.4 The API path

- Settings under `ai.gebo.security`: `oauth2ResourceServerEnabled` (true), `loginPolicy`
  (`REQUIRE_INVITATION`), `oauth2ResourceServerSyncCacheTtlSeconds` (300), and per configuration
  `resourceServerAudiences`.
- `GHttpRequestAuthenticationManagerResolverImpl` always ends with the token validated against
  one configuration: named by `X-Authprovider-id`, matched by issuer, or the one that accepts it.
- The shared converters do not receive that configuration.
- An unknown user is created from a token only under `TRUST_EVERY_OAUTH_IDENTITY`, at most once
  per token every 300 seconds (`GOauth2ResourceServerUserProvisioner`).
- The office plugin sends the person's Keycloak token straight to the API. Such a person never
  passes the browser login.

### 2.5 Enterprise ACL import

- `EnterpriseContentSystemAclResolverImpl.resolvePrincipal` resolves a remote principal only
  through hand-written principal mappings, compared exactly.
- The binding `OAUTH2_SSO` resolves nobody. Of `EnterpriseContentSystemOauth2Binding` only "is
  `ssoClientSecretCode` set" is read; `ssoRegistrationId`, `externalPrincipalClaim` and
  `useOnBehalfOfUserToken` are never read.
- The fast setup turns any OAuth2 credential into `OAUTH2_SSO` and writes the content system's
  own credential id into `ssoClientSecretCode`.
- What each reader emits for a user:

| Reader | User principal |
|---|---|
| Redmine, OpenProject, Zammad, GLPI | E-mail, lower-cased; `user-id:<id>` when hidden |
| Google Drive, AWS S3 | E-mail as received |
| SharePoint | Entra object id |
| Confluence | Account id (cloud), username (on-premises) |
| Filesystem | Operating-system account name |
| WebDAV | Principal path |
| Jira | No users, only security levels |

### 2.6 Pro

No Pro code depends on the form of a username. Usernames are stored, compared for equality or
sent to another Gebo backend.

## 3. Data model

### 3.1 `AuthProvider` (community, `gebo.architecture.security`)

Two new values per provider, also carried by `AuthProviderDto` so the forms can read them.

| Provider | Login-name claims | Permanent-id claim |
|---|---|---|
| `keycloak` | `preferred_username` | `sub` |
| `microsoft`, `microsoft_multitenant` | `preferred_username` | `oid` |
| `aws_cognito` | `cognito:username` (ID token), `username` (access token) | `sub` |
| `google` | none: e-mail only | `sub` |
| `oauth2_generic` | `preferred_username` | `sub` |
| `aws_identity_center` | to be verified before a value is set; e-mail only until then | `sub` |
| `local`, `ldap` | not applicable | not applicable |

### 3.2 `Oauth2RuntimeConfiguration`

- New field `userMatching`: `EMAIL` or `LOGIN_NAME`. Empty means `EMAIL`.
- Carried by `Oauth2ProviderModifiableData` (admin API) and bound from
  `ai.gebo.security.oauth2configs[].userMatching`.
- Kept by `GOauth2RuntimeConfigurationDaoImpl.forStorage`.

### 3.3 `User`, `EditableUser`, `UserInfos`

| Field | Meaning | Written by |
|---|---|---|
| `email` | The person's e-mail. Not unique. Lower-cased. | SSO sign-in (provider `email` claim); the administrator |
| `oauth2RegistrationId` | The login configuration the user belongs to | SSO sign-in; the administrator (mandatory on insert, D7) |
| `oauth2Subject` | The provider's permanent id | SSO sign-in only; the administrator can clear it |

- Mongo indexes: `email`; `oauth2RegistrationId` + `oauth2Subject`.
- No startup migration. Existing users get the fields at their next sign-in (see 7.4).

## 4. One resolver

A new class in `gebo.architecture.security`, used by the browser login, the API path and the
Enterprise onboarding. It replaces the three rules of 2.1.

Input: the configuration the login or token was validated against, and the claims.

1. **Permanent id.** Read the provider's permanent-id claim. Look for a user with this
   configuration and this id. Found: that is the user.
2. **Configured field.** Otherwise read the field of `userMatching`: the `email` claim, or the
   first present of the provider's login-name claims.
3. **Lookup at the provider (API path only).** If the token lacks that claim, call the
   configuration's user-info endpoint with the token and read it there. This runs inside the
   existing 300-second limit per token.
4. **Username.** Trim and lower-case the value. Look the user up by username.
5. **Checks on a user found by username.**
   - The provider type must be the configuration's (as today under `REQUIRE_INVITATION`).
   - If the user carries another configuration id, the login is refused (A2).
   - If the user carries another permanent id, the login is refused: somebody else now holds
     that name at the provider. An administrator can clear the stored id (see 7.1).
6. **No user found.** Under `TRUST_EVERY_OAUTH_IDENTITY` the user is created with the username,
   the provider, the configuration id, the permanent id and the e-mail. Under the other two
   policies the login is refused, as today.
7. **Every accepted login** fills the configuration id and permanent id when they are missing,
   and refreshes the e-mail.

Every refusal is audited with its reason, as `GOauth2LoginPolicyEnforcer` does today.

## 5. Changes in Gebo.ai (community)

### 5.1 `gebo.architecture.security`

| Class | Change |
|---|---|
| `AuthProvider`, `AuthProviderDto` | The two claims of 3.1. |
| `Oauth2RuntimeConfiguration`, `GOauth2RuntimeConfigurationDaoImpl` | `userMatching`, stored and bound from yml. |
| `User`, `EditableUser`, `UserInfos`, `UserInfosImpl` | The three fields of 3.3. |
| New resolver | Section 4. |
| `GOauth2LoginPolicyEnforcer` | Uses the resolver; `getAttribute("email")` goes. |
| `Oauth2SyncUsersData` | Carries what the resolver found (username, e-mail, permanent id, configuration id), so a sync handler no longer resolves it again. |
| `GOauth2UserSyncServiceConditionedImplementationProviderImpl` | The default handler creates the user from the resolved identity. |
| `GBackendOauth2LoginSPASupportServiceImpl`, `LocalJwtTokenProvider.createToken(DefaultOidcUser, ...)` | The token subject is the username of the resolved user, no longer `principal.getEmail()`. |
| `SecurityUtils`, `GSecurityServiceImpl.getCurrentUser` | The current user comes from the resolver, not from the `email` attribute. |
| `SingleOauth2ConfigJwtAuthenticationManager`, `SingleOauth2ConfigOpaqueTokenAuthenticationManager` | Pass their configuration to the converter. |
| `GJwtAuthenticationConverter`, `GOpaqueTokenAuthenticationConverter`, `GReactiveJwtAuthenticationConverter`, `GReactiveOpaqueTokenAuthenticationConverter`, `GOauth2ResourceServerUserProvisioner` | Use the resolver with that configuration. The user-info lookup of step 3 lives in the provisioner, behind `Oauth2ResourceServerSyncTokenCache`. |
| `OAuth2UsernameClaims` | Kept only for the adoption of existing users (7.4). |
| `IGSecurityDirectory`, `IGUsersAdminService` | New queries: user by configuration + permanent id; users by e-mail; count of users of a configuration. `createUserIfNotExists` takes the resolved identity. |
| `IGOauth2ConfigurationService`, `GOauth2ConfigurationServiceImpl` | `userMatching` on insert and update. The update refuses a change of `userMatching`, or of the purpose away from logins, while users exist (D4). The delete refuses while users exist (D10). |
| `RestrictedUserInfos` | `email` is the e-mail field, else the username. |

"Users exist" for D4 and D10 means: users that carry the configuration id, plus users of the
same provider type that carry no configuration id yet.

### 5.2 `gebo.security.directory.mongo`

- `GUsersAdminServiceImpl`, `MongoSecurityDirectory`, `UserRepository`: the new fields, queries
  and indexes.
- `insertUser` and `updateUser` enforce D7 and A1: for a provider that is neither local nor
  LDAP, the configuration must exist, be a login configuration and belong to that provider.

### 5.3 `gebo.architecture.security.controllers`

- `OAuth2AdminController`: `userMatching` in `Oauth2ProviderModifiableData`. The read also
  answers how many users the configuration has, so the form can show the lock.
- New admin listing of the login configurations (id, provider, description, matching, user
  count). The users form needs the matching to explain what the username must be.
- `UsersAdminController`: the new user fields travel in `EditableUser`.

### 5.4 Microservices (`gebo.microservices.architecture.parent`)

- `SecurityDirectoryClusterController`, `UsersAdminClusterController` and their clients
  `RestSecurityDirectory`, `RestUsersAdminService`: the new queries and the new
  `createUserIfNotExists` shape.
- Regenerate the microservice stubs and `docs/MICROSERVICES-CONTROLLERS.md`.

### 5.5 UI (`gebo.ui`)

| Screen | Change |
|---|---|
| OAuth2 configuration form (`gebo-ai-oauth2-registration.component`) | New "Match users by" choice, shown for login configurations. Providers without a login name offer only e-mail. With users present it is read-only, with the reason, and Delete is disabled. |
| User form (`gebo-ai-user.component`) | E-mail field. A second listbox "Login configuration", mandatory when the provider is neither local nor LDAP, filtered by provider. The username help says what the configuration expects: the provider e-mail or the provider login name. The permanent id is shown read-only with a "clear" action. |
| Users list (`users-management.component`) | E-mail column. The search also looks in the e-mail. |
| OAuth2 wizard (`oauth2-wizard.component`) | The list shows each login configuration's matching and how many users it has. |
| Own profile (`user-profile.component`) | Shows the person's e-mail next to the username. |
| Change own password (`change-password.component`) | The read-only field is labelled "Username", no longer "E-mail". |
| Login page (`login.component`) | Label "E-mail or username"; the input is no longer `type="email"`. The SSO refusal message names both. |
| i18n | `en.json` and `it.json` for every new text. |

Screens checked and left as they are:

- The pickers that list users by username: group members (`gebo-ai-group.component`), access
  control (`access-control-group.component`), the API key wizard, the usage dashboard filter.
- The first installation form (`fast-setup.component`) and the account recovery screens
  (`user-workflows-start`, `user-workflows-land`): they serve local accounts and keep asking
  for an e-mail. The recovery mail still goes to the username (`GUserWorkflowServiceImpl`); it
  does not use the new e-mail field. That is not part of this plan.

Then regenerate the Angular REST stubs and the Java client.

### 5.6 Documentation

- `docs/APPLICATION-YML-ADMIN-MANUAL.md`: `userMatching` in the `oauth2configs` table, with the
  rule "change it only before users exist" (a yml edit cannot be refused).

## 6. Changes in Pro and Enterprise

### 6.1 Gebo.ai Pro

- Refresh the community UI libraries and regenerate the Pro REST stubs. No Java change.

### 6.2 Enterprise onboarding (`gebo.security.oauth2.users.onboarding`)

- `AbstractGeboOauth2UserSyncService` and its six provider classes take the identity from
  `Oauth2SyncUsersData`. `resolveEmail`, `usernameClaimOf` and `subjectOf` go, and with them
  Enterprise's own rule.
- `customInfos.oauth2User` keeps its group provenance. Its subject becomes the same permanent
  id as the user field.

### 6.3 Enterprise ACL import (`gebo.enterprise.contentsystem.layer`)

| Piece | Change |
|---|---|
| `EnterpriseContentSystemOauth2Binding.ssoRegistrationId` | Becomes the reference: the id of the community login configuration the content system shares. The binding is bound when it is set. |
| `externalPrincipalClaim` | Gets its meaning: which user field the remote principal is compared with: `email` (default), `subject` (the permanent id) or `username`. |
| `EnterpriseContentSystemAclResolverImpl.resolvePrincipal` | First the hand-written mapping, which still wins. Then, under `OAUTH2_SSO`, the Gebo user of that configuration whose field equals the principal. Exactly one user: resolved to `user:<username>`. None or several: unresolved, and the unresolved policy applies. |
| Lookups | Through the new `IGSecurityDirectory` queries, cached for a short time per system. |
| A person not in Gebo yet | Section 10 (D12). |
| `EnterpriseContentSystemsController` | Insert and update refuse a binding whose configuration does not exist or is not a login configuration. |
| `EnterpriseContentSystemFastSetupServiceImpl` | `OAUTH2_SSO` only when the request names `ssoRegistrationId`. An OAuth2 credential alone no longer implies it. `ssoClientSecretCode` is no longer written. |

Which systems the SSO binding then resolves without mappings:

| System | Compared field | Result |
|---|---|---|
| Redmine, OpenProject, Zammad, GLPI | `email` | Works. |
| Google Drive, AWS S3 | `email` | Works once their readers lower-case the e-mail. The Google Drive reader must also tell a group from a person (section 10). |
| SharePoint | `subject` | The reader emits the Entra object id, which is the permanent id (`oid`) of a Microsoft configuration. Unit-tested only: no tenant to test against. |
| Confluence, filesystem, WebDAV | none | Mappings, as today. |
| Jira | none | No users to resolve. |

Groups and the public marker keep needing mappings in every system.

### 6.4 Enterprise DB-Monster

- `DBGraphRestrictionValue.Source` gets `EMAIL`, the user's e-mail field. A row restriction on a
  column of e-mails keeps working when usernames are login names.
- UI: the source selector of the restriction editor
  (`gebo-ai-database-metadata.component.ts`, the list at line 306) gets "the user's e-mail",
  with its English and Italian texts.

### 6.5 Enterprise UI

- Refresh the community and Pro UI libraries and regenerate the Enterprise REST stubs.
- **The SSO binding has no screen.** `gebo-enterprise-ai-admin-ui` holds only content robots and
  databases: there is no screen for the content-system records, their binding or their
  principal mappings. After this plan the binding (the login configuration and the compared
  field) can be set through the REST API, `application.yml` and the fast setup only.
- **Decision:** the screen comes from the mapping screens design, a separate item that covers
  the whole content-system record: binding, principal mappings and ACL import settings.

### 6.6 Other repositories that use the community UI libraries

GeboChatApp, rassegna.gebo.ai, Gebo.ai.microsoft-office-plugin and
Gebo.ai.only-euro-officeplugin carry the community UI libraries as packages. They have no login
or user screens of their own, so they change only by refreshing those packages and their REST
stubs, to get the new login label and user model.

## 7. Functional impacts

### 7.1 Administrators

- A login configuration has a new choice, fixed once it has users.
- A configuration with users cannot be deleted. Its users must be deleted or moved first.
- Inserting an SSO user requires its configuration. The username to type is the provider e-mail
  or the provider login name, according to the configuration.
- A person who is refused because the provider now gives another permanent id for the same name
  is let in again after the administrator clears the stored id. Until then the old account is
  protected from whoever took over the name.

### 7.2 People who sign in

- Nothing changes for a configuration left in e-mail mode.
- A person renamed at the provider keeps the Gebo account, username and history.
- A provider that sends no `email` can be used in login-name mode. Today it is refused.
- The same login name in two configurations no longer reaches the same account (A2).

### 7.3 API clients and the office plugin

- A token is recognised by permanent id whatever claims it carries, once the person is known.
- A first contact through a token still creates the user under `TRUST_EVERY_OAUTH_IDENTITY`,
  with one extra call to the provider when the token lacks the configured field.
- Where the provider does not answer that call, the person signs in once in the browser.

### 7.4 Existing installations

- Existing configurations have no setting and behave as e-mail mode: usernames do not change.
- Existing SSO users are found by username and get the configuration id, permanent id and
  e-mail at their next sign-in. Until then they lock the configurations of their provider type.
- A user created in the past from a token that carried no e-mail has a username from the old
  claim list. When the configured field finds nobody, the resolver looks once for a user of the
  same provider, with no configuration id, under the old list, and adopts it. No account is
  duplicated.

### 7.5 ACL import (Enterprise)

- With the SSO binding, a remote user resolves without a mapping when a Gebo user of the shared
  configuration has the same e-mail (or permanent id).
- Two Gebo users of that configuration with the same e-mail leave the principal unresolved.
- A person who is not in Gebo yet is resolved in advance when the shared configuration is in
  e-mail mode, and stays unresolved in login-name mode (section 10).

## 8. Verification

| What | How |
|---|---|
| Resolver, guards, model | Unit tests next to `GOauth2LoginPolicyEnforcerTest`, `OAuth2UsernameClaimsTest`, `GOauth2ConfigurationServiceImplInsertTest`. |
| API path against a real provider | A new integration test with a Keycloak container: both modes; first contact by token; a rename at Keycloak keeps the same Gebo user; a token without the field triggers the user-info call. |
| Browser login | Live, in a browser, against the sandbox Keycloak on a copy of the database. It cannot be driven from an integration test. |
| Admin forms | Live, in a browser: the lock, the disabled Delete, the second listbox. |
| Enterprise SSO binding | The ACL container tests get a scenario with Gebo users that carry the configuration id and e-mail, and no user mappings. |
| Microservices | The architectural test, after the stubs are regenerated. |

Not verified, and stated as such when implemented: the claims of AWS IAM Identity Center; the
claims of Entra access tokens; SharePoint against a real tenant.

## 9. Delivery order

Each pull request targets `develop`. A dependent one is opened after the one it needs is merged.

1. **Community, backend:** sections 3, 4, 5.1 to 5.4, with their tests.
2. **Community, UI and docs:** 5.5 and 5.6, with the regenerated stubs.
3. **Pro:** 6.1.
4. **Enterprise, onboarding and UI libraries:** 6.2 and 6.5.
5. **Enterprise, ACL import and DB-Monster:** 6.3 and 6.4, with the container tests.
6. **The four other repositories:** 6.6.

## 10. People who are not in Gebo yet

Where: Enterprise 1.0.7.0-SNAPSHOT, `gebo.enterprise.contentsystem.layer`, the SSO binding of
6.3, for a remote user who has no Gebo user yet.

Under the default policy `SKIP_CONTENT`, an item that names an unresolved person stays out. A
project with many members would stay out until every member exists in Gebo. Decision D12
avoids that where it can be done safely.

**Rule.** The resolver of 6.3 resolves a remote principal to `user:<e-mail, lower-cased>`
without a Gebo user when all of these hold:

- the binding is `OAUTH2_SSO` and its compared field is `email`;
- the shared login configuration is in e-mail mode, so the onboarding will create that person
  under exactly that username (D6);
- the principal is an e-mail address;
- the reader of the content system said that the principal is a person (see below);
- no hand-written mapping and no existing user of the configuration already resolved it;
- nobody holds that username yet. When a user of the shared configuration holds it, the
  principal resolves to that user. When anybody else holds it (a local user, a user of another
  login configuration, a user stored before users were bound to a configuration who has not
  signed in since), the principal resolves nobody: the binding does not name that user, and the
  onboarding through the shared configuration would be refused for that address.

The access is then in place at the person's first sign-in.

**Where it does not apply.**

- A configuration in login-name mode: the future username is not known from the e-mail. Only
  existing users resolve; the others follow the unresolved policy.
- The compared fields `subject` and `username`.
- A principal that is not an e-mail address: `user-id:<id>`, a group name, the public marker.
- An entry its reader did not mark as a person, whatever its form.

**What it requires of the readers.**

- The form of a principal is not enough: Redmine, OpenProject, Zammad and GLPI write a group
  by its bare name, and a group can be named like an e-mail address. It would be taken for a
  future person and its members would silently get nothing.
- So an imported entry says whether its principal is a person, a single account of the content
  system (`ExternalAclEntry.person`), and only such an entry is resolved in advance. The
  principals keep their form: mappings and vocabularies do not change.
- The readers of the systems compared by e-mail mark their user entries: Redmine, OpenProject,
  Zammad, GLPI, Google Drive (permission type `user`) and AWS S3 (a grantee by e-mail, a
  canonical user with an id). Groups, roles, the public markers and domains are not persons.
- Google Drive emitted users and groups alike by e-mail
  (`EnterpriseGoogleDriveNativeAclReader.principalOf`). It now emits a group as
  `group:<e-mail>`, which an administrator maps to a Gebo group. No installation imports ACLs
  yet, so no stored mapping depends on the old form.

**What to know.**

- The access goes to whoever holds that username. In e-mail mode usernames are unique
  system-wide, so that is one account: the person onboarded through the configuration, or an
  account an administrator created under that e-mail.
- An e-mail of the remote system that never signs in leaves an unused ACL id. It grants nothing.
- With several login configurations in e-mail mode, the first provider to present an address
  owns that username (D6). The check on the username holder is made when an item is crawled: an
  item imported in advance keeps its grant until its next crawl if somebody outside the shared
  configuration is given that username in the meantime.
- A user stored before users were bound to a configuration is resolved once that person has
  signed in again, which binds the user to the configuration.

## 11. Nearby issues

Fixed as a side effect of this plan:

- A provider e-mail in mixed case is stored lower-cased but looked up as received
  (`GOauth2LoginPolicyEnforcer`, `LocalJwtTokenProvider`). The resolver lower-cases once.
- A token without `email` is looked up by the claim list but created under `email`
  (`GOauth2ResourceServerUserProvisioner` with the default handler).

Not part of this plan:

- The admin OAuth2 read returns the client secret value (`OAuth2AdminController.toModifiableData`).
- The shipped `application.yml` uses `configurationTypes`, which is ignored.
- OAuth2 scopes cannot be edited in the form. This plan does not need them.

## 12. As built in the community repository

What the implementation settled where the plan left a choice, and what it found.

- **A configuration that is not a login configuration signs nobody in.** The resolver refuses
  one whose purpose is not `AUTHENTICATION`. The example in the shipped `application.yml`
  spells the purpose `configurationTypes`, which is ignored, so that example stays inert.
- **One place creates a user from a token.** The second creation branch of the JWT converter is
  gone: every token goes through the provisioner, with its policy check and its throttle.
- **Under the trusting policy a provider identity no longer signs in as a user of another
  provider with the same name**, a local account for instance. The plan's check 5 applies on
  every path.
- **The lookup at the provider** runs for a token that carries the permanent id, under
  `TRUST_EVERY_OAUTH_IDENTITY`, and discards an answer about another identity.
- **Users with no configuration yet lock login configurations only**, so old single sign-on
  users do not block deleting an integration configuration of the same provider.
- **A single sign-on user is inserted without a password.** The server refused an empty one for
  every provider while the form asks for one only for a local user; it now writes a random one
  nobody knows for a user that signs in elsewhere.
- **The current user answers its e-mail** (`ActualUserController/me`), for the profile page.
- **A refusal reaches the screen as a generic error.** These administration controllers answer
  a refusal without its reason; the forms therefore prevent the refusable cases themselves:
  required fields, read-only controls with the reason, a disabled Delete.
- **The microservices do not cache the new lookups**: the resolver decides on what they answer.
- **What a sign-in learned is recorded on an existing user before its sync handler runs**, and
  the handler is given the user as stored then. A handler saves the user it syncs, and a user
  of an OAuth2 provider is not saved without its login configuration: with the record after
  the handler, a user stored before this change failed the first sign-in in Enterprise, whose
  onboarding handler saves the user. A new user is still recorded after the handler creates it.
- **Verified:** unit tests of every module touched; the application started from this branch;
  the screens driven in a browser; `integration-tests/oauth2-integration-tests` against a real
  Keycloak (both modes, first contact by token, a rename at the provider, a token completed by
  the user-info endpoint, the invitation policy, the guards).
- **Not done here:** the generated clients of the microservices and
  `docs/MICROSERVICES-CONTROLLERS.md` still describe heimdall's API before this change. The
  other language files (all but English and Italian) keep the old login label.

Found on the way and left as they are:

- A user created by a token in the first seconds after the start can fail on a MongoDB lock:
  the declared indexes are created after the application is ready, and a transactional write
  that meets their creation on its collection is refused (`MongoDeclaredIndexes`,
  `AclAliasesDaoImpl.addAcl`).
- On a service that does not own the users, `RestUsersAdminService.findUserByQbe` cannot read
  its answer, a `+` in a username is sent unencoded by `findUserByUsername`, and the lookup
  cache of `RestSecurityDirectory` never hits during authentication.
- The Java REST client has never contained the Redmine, OpenProject and Zammad APIs.

## 13. As built in Pro and Enterprise

**Pro** (`chore/oss-oauth2-user-matching`). No Java change: Pro compiles against this change as
it is. The community libraries it carries and its generated client are refreshed.

**Enterprise** (`feature/oauth2-user-matching-enterprise`).

- **Onboarding (6.2).** The handlers no longer choose the username: they take the identity the
  community sign-in resolved, create the user through `createUserIfNotExists(identity)` and
  sync the profile, the provenance and the groups of that user. They never set the login
  configuration or the permanent id.
- **ACL import (6.3).** The shared SSO binding resolves as planned, through
  `IEnterpriseContentSystemSsoBindingResolver`. Its lookups are kept for 60 seconds per content
  system. `externalPrincipalClaim` stays a stored string read as `email`, `subject` or
  `username`; any other value resolves nobody and is refused when the record is saved, by the
  controller and by the fast setup. Each handler's vocabulary says which compared field makes
  its user principals resolve.
- **People who are not in Gebo yet (section 10).** As described there, with the two conditions
  the implementation added: the reader marks the entry as a person, and nobody outside the
  shared configuration holds the username.
- **DB-Monster (6.4).** `DBGraphRestrictionValue.Source.EMAIL`; a user with no e-mail gives no
  value, and the restriction then lets nothing through.
- **Records written by the earlier fast setup** with an OAuth2 credential are `OAUTH2_SSO` with
  no login configuration named. They resolve through their mappings only, as before, say so
  once in the log, and are refused on update until the binding names a login configuration.

Left as they are:

- The community does not know that an Enterprise content system shares a login configuration:
  one with no users can be deleted while a content system names it. The binding then resolves
  nobody and says why in the log.
- `EnterpriseFilesystemAclController.setRootBinding` sets the binding to mappings or none and
  would overwrite a shared SSO binding of the filesystem record.
- An entry in the store of what could not be resolved stays after the person it names gets a
  user; it goes away on a save of the record, on Clear, or after 30 days.
