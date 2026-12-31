# Gebo.ai — `application.yml` Admin Configuration Manual

Reference for every property Gebo.ai's **monolith** (`gebo.ai.app`) reads from `application.yml`
(or the equivalent `application.properties` / environment-variable form). Applies to the
`geboai/gebo.ai` Docker image and on-premise/binary installs. It complements, and does not
replace, `docs/gebo-ai-manual-tech-configuration.pdf` (installation/infrastructure setup); this
document is the exhaustive property-by-property reference that manual doesn't fully cover.

Every property below was verified against the `@ConfigurationProperties` class (or `@Value`
binding) that actually reads it — not just copied from a sample file. Where the shipped sample
config contains a key that no Java code binds to, it's called out explicitly in
[§22 Dead / legacy keys](#22-dead--legacy-keys-in-the-shipped-file) instead of documented as if it worked.

---

## 1. Where to edit configuration

| Deployment | File | Notes |
|---|---|---|
| Docker / Docker Compose | `/opt/gebo.ai/config/application.yml` inside the container | Baked in from `dockers/gebo.ai/config/application.yml` at image build time (`Dockerfile`: `COPY config/application.yml /opt/gebo.ai/config`), but the directory is declared `VOLUME /opt/gebo.ai/config` — bind-mount your own file over it to override without rebuilding the image. |
| Linux binary / on-premise | `/etc/gebo-ai/application.properties` | Same keys, `.properties` dotted syntax (`key=value`) instead of YAML. |
| Windows binary / on-premise | `C:\Program Files\GeboAI\app\instance\config\application.properties` | Same as above. |
| Built-in defaults | `gebo.apps.parent/gebo.ai.app/src/main/resources/application.yml` (compiled into the jar) | The lowest-priority layer — any key **not** set in your external file falls back to this. Several properties (e.g. all of `management.*`, `springdoc.api-docs.version`) only exist here and are *not* present in the shipped Docker config; add them to your external file to override. |

**Precedence** (highest wins): environment variable → external `application.yml`/`.properties`
next to the jar or in the mounted `/opt/gebo.ai/config` → built-in defaults compiled into the jar.
Any property can also be set as an environment variable using Spring Boot's relaxed-binding rules
(uppercase, `.`/`-` → `_`) — e.g. `management.opentelemetry.tracing.export.otlp.endpoint` becomes
`MANAGEMENT_OPENTELEMETRY_TRACING_EXPORT_OTLP_ENDPOINT`, exactly as `dockers/docker-compose-deploy/docker-compose.observability.yml` already does.

**A configuration change requires a restart** of the `gebo.ai` process/container — nothing in this
document is hot-reloaded. Two standalone settings are supplied separately, not through
`application.yml`: the `GEBO_HOME` and `GEBO_WORK_DIRECTORY` environment variables (application
home / working-file storage — see the PDF manual, §"Gebo.ai detailed configuration").

---

## 2. How to read the tables

- **Property** — the exact YAML key path as it appears in `application.yml`.
- **Type** — Java type behind it.
- **Shipped default** — the value in `dockers/gebo.ai/config/application.yml` (the Docker image's
  external config) if set there; otherwise the built-in jar default, marked *(baked-in only)*.
- 🔒 marks a value that **must be rotated before production use** (secret/credential/dummy key).

---

## 3. Server & HTTP

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `server.port` | int | `12999` | HTTP listen port. |
| `server.servlet.contextPath` | String | `/` | Base path the app is served under. |
| `server.compression.enabled` | boolean | `true` | Enables gzip response compression. |
| `server.compression.mime-types` | csv | `text/html,text/xml,text/plain,text/css,text/javascript,application/javascript,application/json` | MIME types eligible for compression. |
| `server.compression.min-response-size` | bytes | `1024` | Minimum response size before compressing. |
| `server.http2.enabled` | boolean | `true` | Enables HTTP/2. |
| `spring.servlet.multipart.enabled` | boolean | `true` | Enables multipart (file upload) request handling. |
| `spring.servlet.multipart.maxFileSize` | size | `100MB` | Max size of a single uploaded file (chat/doc uploads). |
| `spring.servlet.multipart.maxRequestSize` | size | `100MB` | Max total size of a multipart request. |
| `spring.application.name` | String | `gebo-ai-monolith` *(baked-in only)* | Service name reported to tracing/metrics. |
| `springdoc.api-docs.version` | String | `OPENAPI_3_0` *(baked-in only)* | OpenAPI spec version emitted by Swagger (only relevant with the `swagger-on` build profile). |

## 4. Logging

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `logging.level.root` | level | `INFO` | Root log level. |
| `logging.level.org.springframework` | level | `INFO` | Spring framework log level. |
| `logging.level.org.springframework.web` | level | `INFO` | Spring MVC/WebFlux log level. |
| `logging.level.org.springframework.core` | level | `INFO` | Spring core log level. |
| `logging.level.org.springframework.core.codec` | level | `INFO` | Request/response codec log level (verbose at DEBUG — large payload bodies get logged). |

Any other package can be added the same way, e.g. `logging.level.ai.gebo: DEBUG`.

## 5. Observability — Actuator, Micrometer, Tracing

*(Not present in the shipped Docker `config/application.yml` — these are built-in jar defaults;
add them to your external file to change. See the README's "Observability & monitoring" section
for how this plugs into the bundled Grafana/Prometheus/Tempo stack.)*

| Property | Type | Default | Description |
|---|---|---|---|
| `management.endpoints.web.exposure.include` | csv | `health,prometheus,metrics` | Which Actuator endpoints are exposed over HTTP. |
| `management.prometheus.metrics.export.enabled` | boolean | `true` | Enables the `/actuator/prometheus` scrape endpoint. |
| `management.tracing.sampling.probability` | double 0–1 | `1.0` (env-overridable via `MANAGEMENT_TRACING_SAMPLING_PROBABILITY`) | Fraction of requests traced. Lower this in high-traffic production (e.g. `0.1`). |
| `management.opentelemetry.tracing.export.otlp.endpoint` | URL | unset (env: `MANAGEMENT_OPENTELEMETRY_TRACING_EXPORT_OTLP_ENDPOINT`) | Where OTLP traces are exported, e.g. `http://otel-collector:4318/v1/traces` — the bundled `otel-collector` of the observability overlay. Unset, no span exporter is created, so an installation without a collector logs no export failures. Spring Boot 4 no longer reads the old `management.otlp.tracing.endpoint` / `MANAGEMENT_OTLP_TRACING_ENDPOINT`. |
| `management.server.port` | port | unset (env: `MANAGEMENT_SERVER_PORT`) | Moves the actuator to a separate management port, where `/actuator/health` and `/actuator/prometheus` answer **anonymously**, for Prometheus and health probes. Never publish this port: the observability overlay sets `12998` and keeps it on the internal network. Unset (or equal to `server.port`), every actuator call needs an authenticated user, as before. Every other actuator endpoint (`metrics` included) always needs one. |

**Outgoing calls.** Gebo.ai observes the HTTP calls it makes, under the same settings as the
incoming requests:
- **Which calls:** the content integrations (Confluence, SharePoint, Jira, WebDAV), the web
  search providers, the LLM providers and rankers, the OAuth2 token requests and the model
  lookups.
- **Traces:** each call is a client span inside the request or job that made it, and it sends
  the trace on to the server called (the W3C `traceparent` header).
- **Metrics:** each call is measured as `http_client_requests_seconds`, by method, status, host
  (`client_name`) and `uri`. The `uri` is the path template, such as `/v1/chat/completions` or
  `/rest/api/content/{id}`; a URL written out in full is measured as `none`, so ids never
  multiply the series. The providers called through the OpenAI SDK (OpenAI itself and the
  OpenAI-compatible ones, such as regolo.ai) are measured by Spring AI's own client as
  `okhttp_requests_seconds`, by target host, method and status, with the same spans and trace
  header.
- **What is recorded:** URLs are recorded without their query string or user info, since some
  providers take their API key in the query.

## 6. Security — authentication, tokens, CORS, SSO

Bound by `GeboSecurityConfig` (`ai.gebo.security`) except `cors.allowedOrigins`, which is a
separate, **required** `@Value` binding (`WebMvcConfig`) — the app fails to start without it.

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.security.auth.tokenSecret` | String | 🔒 shipped with a placeholder value | HMAC secret signing local JWTs. **Must be changed** to a unique high-entropy value before production. |
| `ai.gebo.security.auth.tokenExpirationMsec` | long (ms) | `1800000` (30 min) | User session JWT lifetime. An open browser asks for a renewal every minute and gets a new token only when the current one expires within 10 minutes; a lifetime of 10 minutes or less is therefore renewed at every request. |
| `ai.gebo.security.cors.allowedOrigins` | String\[] (comma-separated) | `http://localhost:12999,http://localhost:4200` | Allowed CORS origins for the Angular front end / any external client. **Required** — startup fails if unset. |
| `ai.gebo.security.systemUser.username` | String | `heimdall@bifrost.gebo.ai` *(baked-in only)* | Identity used for background/no-user-thread calls (scheduler jobs, LLM client init, MCP reconnects). |
| `ai.gebo.security.systemUser.roles` | List\<String> | `[SYSTEM, ADMIN]` *(baked-in only)* | Roles granted to the system identity. |
| `ai.gebo.security.systemUser.tokenExpirationMsec` | long (ms) | `300000` *(baked-in only)* | Lifetime of the short-lived system-identity token. |
| `ai.gebo.security.loginPolicy` | enum | `REQUIRE_INVITATION` *(baked-in only)* | `TRUST_EVERY_OAUTH_IDENTITY` \| `REQUIRE_INVITATION` \| `USER_SELF_REGISTERS` — controls whether a successful OAuth2/OIDC login alone is enough to create an account. |
| `ai.gebo.security.oauth2UISetupEnabled` | boolean | `true` *(baked-in only)* | Shows/hides OAuth2 provider setup in the admin UI. |
| `ai.gebo.security.oauth2LoginEnabled` | boolean | `true` *(baked-in only)* | Master switch for OAuth2/OIDC login. |
| `ai.gebo.security.oauth2ResourceServerEnabled` | boolean | `true` *(baked-in only)* | Enables validating bearer tokens issued by external OIDC providers (resource-server mode). |
| `ai.gebo.security.useAcl` | boolean | *(ignored)* | **Deprecated, has no effect.** The access control list (ACL) is the one access model of the platform; the property is still accepted so existing files keep loading, and a value set in it is only logged at startup. |

### 6.1 `ai.gebo.security.oauth2configs` — SSO provider registrations (list)

Each entry registers one SSO provider (Microsoft Entra, Google, AWS Cognito, KeyCloak/generic
OIDC, LDAP, or a local account). This is the design-time equivalent of what the admin UI's OAuth2
provider setup screen writes; **most installs configure this through the UI instead of YAML**, but
it can be pre-seeded here.

| Field | Type | Description |
|---|---|---|
| `registrationId` | String | Unique ID for this provider registration. |
| `description` | String | Admin-facing label. |
| `provider` | enum (`AuthProvider`) | `local` \| `google` \| `microsoft` \| `microsoft_multitenant` \| `aws_cognito` \| `oauth2_generic` \| `ldap`. |
| `client.clientId` / `client.secret` 🔒 | String | OAuth2 client credentials. |
| `client.scopes` | List\<String> | Requested OAuth2 scopes. |
| `client.customAttributes` | Map\<String,String> | Provider-specific extras (e.g. `tenantId` for Entra multi-tenant — there is **no** dedicated `tenantId` field, it goes here). |
| `configurationType` | enum (`Oauth2ConfigurationType`) | `AUTHENTICATION` \| `INTEGRATION`. ⚠️ Note the **singular** field name — see §22. |
| `userMatching` | enum (`Oauth2UserMatching`) | `EMAIL` \| `LOGIN_NAME`. For a login configuration (`AUTHENTICATION`): how a person who signs in at the provider is matched to a Gebo.ai user. `EMAIL`, the default when empty: the provider's e-mail, lower-cased, is the Gebo.ai username. `LOGIN_NAME`: the username is the provider's login name (`preferred_username`; `cognito:username` for Cognito); not available for Google and AWS IAM Identity Center. Set it before the configuration has users: the application refuses the change from the administration screens while users reference the configuration, but cannot refuse an edit of this file. A configuration with no `configurationType` signs nobody in. |
| `resourceServerAudiences` | List\<String> | For a login configuration (`AUTHENTICATION`): which application a bearer token presented to the API must be issued to. A value is accepted whether the provider names it as the token's audience (`aud`) or as the application that requested the token (`azp`, `client_id`). **Empty: the configuration's own `client.clientId`**, so the tokens of the provider's other applications are refused. List here the client id of every other application that calls the API with tokens of its own (an office plugin, a proxy in front of one), together with `client.clientId` if the tokens of this deployment's own client must still be accepted. Before release 1.0.8.0 an empty list accepted every token the provider signed. |
| `clientAuthMethod` | enum | Token-endpoint auth method. |
| `authGrantType` | enum | Defaults to `AUTHORIZATION_CODE`. |
| `providerConfig.*` | object | Only used when `provider: oauth2_generic` — `authorizationUri`, `tokenUri`, `userInfoUri`, `introspectionUri`, `revocationUri`, `issuerUri`, `jwkSetUri`, `userNameAttribute`. |

#### After a single sign-on login: the provider's own token

A browser login through one of these providers ends with the browser holding **the provider's own
token**, which it presents on every request (`X-AuthType: OAUTH2`, `X-Authprovider-id: <registrationId>`).
No token is minted by this installation for such a login.
The whole behaviour, step by step, with what changes at the upgrade and the known limits, is in
[`SINGLE-SIGN-ON-BEHAVIOUR.md`](SINGLE-SIGN-ON-BEHAVIOUR.md).

- **Which token.** The provider's access token, when the API accepts it for the user who logged in
  (Keycloak, AWS Cognito, Microsoft Entra with an API scope of the application). Otherwise the
  provider's ID token (Google, whose access token is opaque; Microsoft Entra without an API scope,
  whose access token is meant for Microsoft Graph). The choice is made at each login by presenting
  the token to the API's own authentication: nothing is configured.
- **A login is refused** when the API accepts neither token for that user (a wrong issuer or key
  set, an accepted-audiences list that leaves out the configuration's own client id, a token that
  does not carry what the users are matched by). The login page shows the reason.
- **Renewal.** The browser asks for a renewal every minute, as before. When the token is close to
  its end (ten minutes, or half its life when shorter) the provider is asked for a new one with
  the session's refresh token. A session the provider does not renew — the person was disabled
  there, their session at the provider was ended, the refresh token expired — ends with its
  token. The token a renewal replaces is left to expire.
- **Refresh token.** Microsoft Entra issues one for the `offline_access` scope, which a login
  configuration now asks for whatever scopes it lists (the people may be asked once to consent to
  it); Google is asked for offline access. Without a refresh token a session ends with its first
  token and the person logs in again.
- **Logout and revocation.** A logout, and the revocation of the session by an administrator,
  refuse every token of the session from the next request and give up what the login obtained
  from the provider: the refresh token is forgotten here and, where the provider configuration
  names a revocation endpoint (RFC 7009), revoked there first. The library names one for AWS
  Cognito, which revokes that one refresh token (the app client must have token revocation
  enabled). It names none for Keycloak, whose endpoint ends every session of the person with the
  client, so that a logout on one device would end the others; none for Google, which does not
  document what its endpoint does to the person's other sessions; Microsoft Entra has none. A
  generic provider has the one written in `providerConfig.revocationUri`: write it only if the
  provider revokes the one token it is given. When the provider does not answer, the refresh
  token is forgotten here all the same. The person stays logged in at the provider: the next
  login through it may not ask for the password again.
- **Sessions.** One login is one session in the sessions list, whatever the number of tokens it
  went through; revoking it, or logging out, refuses all of them. Two devices of the same person
  are two sessions.

### 6.2 `ai.gebo.secrets.config` — declaratively configured read-only secrets (lists)

> For how these are referenced by a declared content system, and which type each connector
> expects, see
> [`APPLICATION-YML-SYSTEMS-DATASOURCES-CONFIGURATION.md`](APPLICATION-YML-SYSTEMS-DATASOURCES-CONFIGURATION.md).

Secrets normally live encrypted in the store (Mongo, or an external vault) and are created through
the admin UI. This section is the alternative for a deployment that wants a credential to come from
its own configuration — a Kubernetes secret projected into `application.yml`, an env var, a mounted
config file — instead of being typed into the UI and stored.

One **list per secret type**, keyed by the `GeboSecretType` in dashed form. Each entry carries the
metadata a stored secret would have on its record (`code`, `description`, `context-code`) plus the
content itself, nested under `secret`:

```yaml
ai.gebo.secrets.config:
  username-password:
    - code: nightly-ingestion-account      # what the rest of the configuration references
      description: Service account of the nightly ingestion
      context-code: SYSTEMS
      secret:
        username: ingestion
        password: ${INGESTION_PASSWORD}    # env var / projected k8s secret
  token:
    - code: my-llm-api-key
      context-code: LLMS
      secret:
        token: ${SOME_API_KEY}
        user: gebo
  aws-connection:
    - code: aws-main
      context-code: SYSTEMS
      secret:
        access-key-id: ${AWS_ACCESS_KEY_ID}
        secret-access-key: ${AWS_SECRET_ACCESS_KEY}
        region: eu-central-1
```

| Key | Content type | Content fields |
|---|---|---|
| `username-password` | `GeboUsernamePasswordContent` | `username`, `password` (both required) |
| `token` | `GeboTokenContent` | `token`, `user` (both required) |
| `ssh-key` | `GeboSshKeySecretContent` | `email`, `key` (private key), `pub`, `passphrase` |
| `custom-secret` | `GeboCustomSecretContent` | `content`, `content-type`, `custom-content-description` |
| `oauth2-standard` | `GeboOauth2SecretContent` | `provider-name`, `client-id`, `secret` (required), `scopes`, `custom-attributes` |
| `oauth2-google` | `GeboGoogleOauth2SecretContent` | `uid`, `token`, `location`, `project-id`, `scopes` |
| `google-cloud-json-credentials` | `GeboGoogleJsonSecretContent` | `json-content`, `delegated-user` |
| `aws-connection` | `GeboAwsConnectionCredentials` | `access-key-id`, `secret-access-key`, `region` (all required; region as the AWS code, e.g. `eu-central-1`) |

Every entry field: `code` is **required and unique across all the lists**; `description` and
`context-code` are optional but `context-code` is what the admin UI and the connectors filter on, so
a secret declared without one will not appear in any per-context picker.

**What "read-only" means.** A declared secret is resolved **before** the external vault and before
Mongo, so a declared `code` shadows any stored secret of the same code, and the configuration always
wins. In exchange every write path refuses it — create, update and delete alike — with
`A readOnly secret can only being read and not updated/deleted in the implementation of
IGeboSecretsAccessService`. Practical consequences:

- the admin UI can list a declared secret but cannot edit or delete it; rotation means changing the
  configuration and restarting, not a UI action;
- an OAuth2 client secret declared here cannot be rotated by the OAuth2 admin screens either;
- store/vault **migration skips** declared secrets in both directions — they are never copied into
  the vault;
- `OAUTH2_AUTHORIZED_CLIENT` is intentionally not configurable: it holds runtime OAuth2 tokens the
  server refreshes for itself, which a read-only secret could not support.

**Where to put it.** Only the service that owns the secrets store reads this section: the monolith,
or `heimdall.gebo.ai` in a microservices deployment — and in the latter case it belongs in
*heimdall's own* configuration, not the shared one, so the plaintext stays on the one service that
already holds the crypting keys. The other services see declared secrets transparently through the
cluster secrets endpoints, encrypted on the wire exactly like stored ones.

**Misconfiguration fails the startup.** A missing or duplicated `code`, a missing `secret` block, or
a content that violates its own required fields (a `username-password` with no `password`, say) stops
the application from starting. One gap to be aware of: a *mistyped* content property with no required
constraint behind it (`tokenn:` instead of `token:`) binds to nothing and is only reported when the
secret is read — Spring Boot's unknown-property check does not reach inside list elements.

🔒 Everything under this section is a credential in plaintext at rest in your configuration. Prefer
`${ENV_VAR}` placeholders over literals, and treat the file itself as secret material.

## 7. Async execution

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `reactor.schedulers.defaultPoolSize` | int | `16` | Default size of Reactor's parallel scheduler pool (reactive LLM/IO calls). |
| `spring.task.execution.pool.max-size` | int | `16` | Max threads for Spring's general async task executor. |
| `spring.task.execution.pool.queue-capacity` | int | `100` | Queue depth before new tasks are rejected. |
| `spring.task.execution.pool.keep-alive` | duration | `10s` | Idle-thread keep-alive before pool shrinks. |

## 8. LLM providers

Bound by `GeboLLMSConfig` (`ai.gebo.llms.config`) for some flags; the rest are read directly via
`@ConditionalOnProperty` on each provider's auto-configuration (confirmed working even though not
declared as Java fields on the config class — Spring reads them straight from the environment).

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.llms.config.openAIEnabled` | boolean | `true` | Enables the OpenAI provider (chat, embedding, image, TTS, transcription). |
| `ai.gebo.llms.config.anthropicEnabled` | boolean | `true` | Enables Anthropic Claude. |
| `ai.gebo.llms.config.mistralAIEnabled` | boolean | `true` | Enables MistralAI. |
| `ai.gebo.llms.config.ollamaEnabled` | boolean | `true` | Enables local Ollama-served models. |
| `ai.gebo.llms.config.deepseekEnabled` | boolean | `true` | Enables DeepSeek. |
| `ai.gebo.llms.config.awsBedrockEnabled` | boolean | `false` | Enables AWS Bedrock (Claude, Nova, Llama, Mistral & more via Bedrock). |
| `ai.gebo.llms.config.googleVertexEnabled` | boolean | `false` | Enables Google Vertex AI / Gemini — **experimental**, off by default. |
| `ai.gebo.llms.config.huggingfaceEnabled` | boolean | `false` *(baked-in default `true`, shipped Docker config omits it)* | Enables Hugging Face-hosted models. |
| `ai.gebo.llms.config.azureOpenAIEnabled` | boolean | `true` in shipped config | ⚠️ **Not wired to any provider auto-configuration found in the codebase** — setting it currently has no effect. Kept in the shipped file as reserved/forward-looking. |

xAI/Grok, NVIDIA, Groq, Regolo.ai and OpenRouter.ai have **no individual `*Enabled` flag** — they're
registered generically as OpenAI-API-compatible endpoints (`GenericOpenAICompatibleProvidersConfig`,
sourced from a bundled provider catalog), and any further OpenAI-compatible server is added the same
way through the admin UI, not `application.yml`.

Every entry of the bundled catalog, whatever the model kind (`chatModelProviders`,
`embeddingModelProviders`, `rankerModelProviders`, `imageModelProviders`, `textToSpeechModelProviders`,
`transcriptModelProviders`, `decisionModelProviders`), names its provider twice: `providerId`, the
stable key the prices, deals and usage records use (e.g. `regolo.ai`), and `providerName`, the name the
screens show (e.g. `Regolo.ai`), the same for all the entries of one provider. A server added through
the generic entry (`*-generic-openai`) is shown under that entry's name, "OpenAI-compatible API", with
the url typed in its model editor.

**Decision models.** Besides chat, embedding, ranker, image, text to speech and transcription
models, a provider can serve *decision models* (Spring AI 2.1 `DecisionModel`): small, fast models
that write no text and answer yes/no, multiple-choice and score questions about an input, with a
probability for each answer. Gebo uses the default one to judge whether a ranked knowledge base
fragment is useful to the question (see the irrelevance filter in §18). Four providers offer them,
all configured from Setup › LLMs › "New decision model", not from `application.yml`:

- **OpenAI** (`decision-OpenAI`), on OpenAI's Decisions API; Spring AI's default model is
  `gpt-6-luna`.
- **Ollama** (`decision-ollama`), on the server's System One endpoint (`/v1/systemone`, Ollama
  0.40.4 or later). The model list shows only the models whose capabilities include `decision`,
  for instance `d1-omni:600m` or `d1-omni:2b`.
- **Any server exposing an OpenAI style Decisions API** (`decision-generic-openai`), declared in the
  bundled provider catalog under `ai.gebo.llms.generic.config.decisionModelProviders` (each entry:
  `code`, `providerId`, `providerName`, `description`, `baseUrl`, `optionalAuthentication`, `modelsListProvider`,
  `defaultModel`); the url typed in the model's editor wins over the entry's `baseUrl`.
- **Jinfer** (`decision-jinfer`), a decision model Gebo.ai runs itself (Liquid AI `d1`), see §8.1.

Saving a decision model asks it one short question, so a wrong key, url or model name is reported
when the model is saved. Its calls are accounted in the LLM usage views as model type `DECISION`,
and it appears in the data flow register beside the pipelines and networks that use it.

### 8.1 Models Gebo.ai runs itself — jinfer (`ai.gebo.jinfer`)

**Experts configuration only.** Through [jinfer](https://docs.spring.io/spring-ai/reference/api/chat/jinfer-chat.html)
(the pure-Java inference engine Spring AI 2.1 integrates) Gebo.ai runs GGUF models inside its own
JVM, on the CPU, with no external server: chat (`chat-jinfer`), embedding (`embedding-jinfer`),
reranking (`ranker-jinfer`), decision (`decision-jinfer`), text to speech (`tts-jinfer`) and speech
recognition (`transcript-jinfer`). They are configured only from the model editors (Admin › LLMs
configurations, provider "Jinfer"): the guided LLMs setup does not offer them, being for advanced
users. Not from `application.yml` either: this section only sets how many requests they serve at
once and whether the node may download.

Requirements of the node running them:

- **Java 25**, started with `--add-modules=jdk.incubator.vector --enable-native-access=ALL-UNNAMED`,
  as jinfer's documentation requires (the shipped images, `run.bat`, `run-prod.bat`, the compose
  files and the Helm values already pass them). The model editors show whether the node is ready.
- **Memory**: the weights are mapped into the JVM process (a 1.2B model at Q8_0 is about 1.2 GB, an
  8B one about 9 GB), plus the context of each pipeline (below). Size the container or host for it.
- **ffmpeg on the PATH** for speech recognition of the recordings browsers make (webm); WAV, AIFF
  and AU are decoded by the JVM. Pictures sent to a chat model with a media companion are decoded
  by the JVM for PNG, JPEG, GIF and BMP, by ffmpeg for the others (WebP).
- **espeak-ng on the PATH** for Kokoro speech models, which refuse to load without it (their
  phonemizer). Inflect needs it only without its lexicon, which is downloaded with the model.

The shipped images (`geboai/platform:3.1` and every image built on it, and the all-in-one
`geboai/easyinstall.gebo.ai`, amd64 and arm64) carry both ffmpeg and espeak-ng; a node run outside them installs them itself (`apt install ffmpeg
espeak-ng`, `brew install ffmpeg espeak-ng`, on Windows the ffmpeg and eSpeak NG installers, with
their folders on the PATH).

A model's files are downloaded from Hugging Face (or ModelScope) in the background, from the model
editors, always into the **models area `GEBO_WORK_DIRECTORY/jinfer/models`**, one folder per kind
of model: `chat-models`, `embedding-models`, `ranker-models`, `decision-models`,
`text-to-speech-models` and `transcript-models`. The area is not a setting: it lives in the work
directory, which the deployments keep persistent (the `gebo-work` volume), so the downloads survive
a restart or an image update. A model is looked for only in the folder of its kind: the same file
used by two kinds is downloaded in both, and a copy jinfer would find in the machine's shared
Hugging Face cache (`~/.cache/huggingface`) is not used: it is downloaded again into the area.

Besides the models of the bundled catalog, an editor downloads from a repository chosen in the
**Choose a model on Hugging Face** window: a table of the Hugging Face repositories jinfer runs as the
editor's kind, the most downloaded of the last 30 days first, 30 per page, with their architecture,
parameters, context length, declared task, downloads, likes, last change, licence and access (open,
gated, private). Hugging Face cannot be searched by GGUF architecture, so the node runs one search
of the GGUF repositories per task of the kind (text generation and image-text-to-text for chat,
feature extraction and sentence similarity for embedding, text ranking, text to speech, automatic
speech recognition) and one per architecture a jinfer port loads as the kind, and keeps a
repository only when the architecture of its GGUF header is one of the kind's. A repository that
declares another task is left out; one that declares no task at all is listed, marked **Kind not
declared**: its architecture fits, but it may be another kind of model (the check after the
download, below, moves it). A name typed in the window searches Hugging Face again. Hugging Face has
no task for decision models: the decision editor offers its catalog models only. The last row of
the window takes an exact repository (`owner/name`, optionally `@revision`) the search does not
show, such as a private one. Each search is kept by the node for one hour, so paging and reopening
an editor do not ask Hugging Face again. When Hugging Face cannot be reached (or the node runs
`offline`), the window says so and the catalog models and the files already downloaded remain
available in the models folder.

A model editor downloads into the folder of its own kind. Once downloaded, the node reads the
model's GGUF header, the way jinfer does when loading it: when the header proves the model is of
another kind (a chat model downloaded from the embedding editor, say), the model and its companions
are moved to the folder of that kind, and the editor shows where it went. A header that proves no
kind (a companion file, a header leaving several kinds open) leaves the files where they were asked.

The **companion files** a model loads with its weights are not chosen by hand. jinfer declares, for
each architecture it runs, the companions its port loads and the word their file names carry: a
multimodal projector (`mmproj`, letting a model read pictures, sound or video), a speculation head
(`mtp`, faster answers), the pronunciation lexicon and the voices of a speech model. When a model
is downloaded, the node lists its repository on the hub and downloads those files with it: of
several variants of one file (`mmproj-F16`, `mmproj-Q8_0`...) the one of the model's quantization,
else F16, BF16, Q8_0 or F32; every voice. When the model starts they are found next to it in its
repository folder. The editors show them under **Loaded with**; the only choice left is the voice
of a speech model, among the voices of its repository (the first by name when none is chosen). A
companion the catalog names for its model is used as named.

No Hugging Face account is needed for public repositories. Each editor can choose an optional
Hugging Face access token (a TOKEN secret of the `huggingface` context; a secret of another context
is refused, so a key kept for another provider is never sent to Hugging Face): it is needed only to search for private repositories, to list
and download gated or private repositories (their licence accepted on Hugging Face first), and it
raises the hub's download rate limits. The token goes to Hugging Face only, never to the storage the
hub redirects downloads to. The startup downloads of a saved configuration use its token.

A model configuration is **saved only once its files are in the folder of its kind** on the node
saving it. At startup each node downloads the files of the saved configurations it lacks, and
starts each configuration when its download completes. In a deployment of several nodes or
microservices that include the LLM modules, every node has its own work directory and downloads
its own copy, and **every node loading a model holds its own copy of the weights in memory**.

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.jinfer.parallelism` | int ≥ 1 | `5` (also the default in code) | How many requests one model serves at the same time on this node. A jinfer chat, embedding, ranking or decision pipeline runs one request at a time, so such a model builds up to this many pipelines over the same loaded weights — a new one only when every pipeline already built is busy — and further requests wait in order for a free one. Each pipeline has its own context: a chat pipeline holds a KV cache sized by the configuration's context capacity. Speech and speech recognition models serve concurrent requests in one instance and take up to this many at once. One request already uses every core through jinfer's worker pool: more pipelines let several users interleave, they do not make the CPU faster. |
| `ai.gebo.jinfer.offline` | boolean | `false` | Serves only the files already in the models area and never contacts a hub. |

jinfer's own settings apply as well, as JVM system properties or environment variables:
`-Djinfer.threads` (worker threads; default the physical cores), `HF_TOKEN` (a node-wide Hugging
Face token, used when an editor chose none), `HF_ENDPOINT` (a Hugging Face mirror),
`JINFER_DOWNLOAD_THREADS`.

How much knowledge base content a model call may take (`KnowledgeBaseSearchBudgetConfig`):

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.llms.knowledge-base-search-room-divisor` | double > 0 | `3` | The knowledge base contents of a model call take the room its messages leave of its context (two thirds of it) divided by this: the chats with knowledge bases, the pipelines, the knowledge base agents of the networks and the search tools alike. |
| `ai.gebo.agents.standard.knowledge-base-search-room-divisor` | double > 0 | *(not set)* | When set, overrides the divisor above for the search tools only. |

## 9. Vector store

Bound by `GeboAIVectorStoreConfig` (`ai.gebo.vectorstore`).

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.vectorstore.use` | String, one of `QDRANT`\|`LOCAL`\|`MONGO`\|`REDIS`\|`TEST` | `QDRANT` | Selects the active vector-store backend. |
| `ai.gebo.vectorstore.qdrant.host` | String | `qdrant` (Docker service name) | Qdrant host. |
| `ai.gebo.vectorstore.qdrant.port` | int | `6334` | Qdrant gRPC port. |
| `ai.gebo.vectorstore.qdrant.tls` | boolean | `false` | Enables TLS to Qdrant. |
| `ai.gebo.vectorstore.qdrant.apiKey` | String | 🔒 shipped with a placeholder value | Qdrant API key — rotate before production. |
| `ai.gebo.vectorstore.redis.host` / `.port` / `.username` / `.password` 🔒 | String/int | — (not shipped; set to use Redis instead of Qdrant) | Redis vector-store connection, used only when `use: REDIS`. |
| `ai.gebo.vectorstore.local.directory` | String | — (defaults to `$GEBO_WORK_DIRECTORY/vectorstore-local`) | Directory holding one JSON data file per collection, used only when `use: LOCAL`. |
| `ai.gebo.vectorstore.local.saveOnEveryWrite` | boolean | `false` | Persists after every batch. Off by default because the store serialises its WHOLE content on each save, which makes one ingestion quadratic in I/O. |
| `ai.gebo.vectorstore.local.minimumSaveIntervalSeconds` | int | `30` | Shortest delay between two debounced saves. Ignored when `saveOnEveryWrite` is true. |
| `ai.gebo.vectorstore.local.warnAboveFragments` | int | `100000` | Fragment count above which the store logs a one-time capacity warning. Null disables it. |

### 9.1 `LOCAL` — the single-dependency installation

`use: LOCAL` selects an embedded vector store (Spring AI's `SimpleVectorStore`, persisted as JSON
under the work directory). It needs **no vector database service at all**, which is what allows an
installation whose only companion service is MongoDB — the shape that makes a Windows install
practical, since MongoDB is the one dependency shipping a Windows installer.

MongoDB itself cannot take that role: the `$vectorSearch` stage is served by the separate `mongot`
binary, which MongoDB publishes for Linux only and which requires a replica set rather than the
standalone `mongod` the compose files run. `use: MONGO` therefore only works against Atlas or a
self-managed `mongot`; against a plain `mongod` it accepts writes and cannot answer a query.

Scope and trade-offs of `LOCAL`:

- the corpus lives **in memory** and every query scans all of it, so it targets the community
  install and small to medium corpora (as a reference point, ~10,000 fragments at 1536 dimensions
  is roughly 100 MB of JSON on disk and a comparable amount of heap);
- saves are debounced (see the table above), with a flush on shutdown; a hard kill can lose
  fragments written since the last save unless `saveOnEveryWrite` is on;
- past `warnAboveFragments` the log tells you to move `use` to a server-backed product — no data
  migration path is provided, so plan to re-ingest.

Every setting is optional: `use: LOCAL` alone is a working configuration.

### 9.2 File name and title vectors

Beside the vectors of its contents, every document gets one vector embedding its file name and,
when they are known, one embedding its title and one its author (the content source's author
first, e.g. a press review article's, else the file's). They carry the metadata of the contents'
vectors, with `EMBED_TYPE` set to `FILE_NAME`, `TITLE` or `AUTHOR`; the contents' vectors carry
`EMBED_TYPE: DOCUMENT`. The semantic searches of contents filter on
`EMBED_TYPE != 'FILE_NAME' && EMBED_TYPE != 'TITLE' && EMBED_TYPE != 'AUTHOR'`, which keeps the
contents' vectors written before this field existed (they have none); the agent tools finding
documents by title, author or file name search the other types.

The documents vectorized before these vectors existed are given them once the application starts,
in the background, without being ingested again (three embeddings per document at most):

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.docscache.config.fileNameTitleBackfillEnabled` | boolean | `true` | Runs the backfill at startup. |
| `ai.gebo.docscache.config.fileNameTitleBackfillBatchSize` | int | `50` | Documents done per batch. |

**Redis and MongoDB Atlas:** a filter on a field the search index does not declare is an error
there, so when a vector store is created Gebo reconciles its index with the metadata keys it filters
on (`DocumentMetaInfos.ALL_ATTRIBUTES`): it creates the index when missing, and adds the fields an
existing index lacks — `EMBED_TYPE` on an index created before it existed — logging each change at
INFO. If that fails (the log says so at WARN, e.g. missing rights, or a plain `mongod` without
`mongot`), add the field by hand: Redis `FT.ALTER geboidx SCHEMA ADD $.EMBED_TYPE AS EMBED_TYPE TEXT`,
Atlas a `filter` field on `metadata.EMBED_TYPE`. Qdrant and `LOCAL` need nothing.

`spring.ai.openai.api-key` / `spring.ai.openai.chat.api-key` ship as literal `DUMMYKEY` — this is a
Spring AI auto-configuration bootstrap requirement (the bean must construct even before an admin
configures a real key through the UI), not a real credential; it's overwritten by the actual
per-provider key configured at runtime. `spring.ai.openai.embedding.options.model` (default
`text-embedding-3-large`) and `spring.ai.openai.chat.options.model` (default `gpt-3.5-turbo-16k`)
are the bootstrap default models before any admin-configured model is selected.

## 10. Chat behavior

Bound by `GeboChatConfigs` (`ai.gebo.chat`).

| Property | Type | Default | Description |
|---|---|---|---|
| `ai.gebo.chat.leaveLastInteractionsOnHistoryConsolidation` | int | `8` | How many recent turns are kept verbatim when chat history is consolidated/summarized. |
| `ai.gebo.chat.historicDocumentRelevancyThreashold` | float | `0.4` | Minimum relevance score for a previously retrieved document to still be considered in history. |
| `ai.gebo.chat.ranges` | List (advanced) | 4 built-in tiers (0 / 8192 / 16000 / 128000 token thresholds) | Context-window budget ratios per model context-length tier. Advanced/internal tuning — not normally overridden; omit to use the built-in tiers. |

**System prompts are not configured under `ai.gebo.chat`** — see [§22 Dead / legacy keys](#22-dead--legacy-keys-in-the-shipped-file):
the real mechanism is `ai.gebo.prompts.library[]` / `ai.gebo.overridden.prompts.library[]`
(`GeboPromptsLibrary`), each entry keyed by a `promptUse` code (many more than
`standard-chat-prompt`/`standard-rag-prompt` are recognized — chat/RAG output, routing-decision,
query-rewriting, chat-agent, history-consolidation, deep-search, Google-search-query-extraction,
and more). In practice, prompts are managed through the admin UI rather than hand-edited in YAML.

## 11. Setup / installation flags

Bound by `GeboConfig` (`ai.gebo.config`).

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.config.setup` | boolean | `true` | Once the instance has completed first-run setup, the fast-setup wizard REST endpoints are blocked. Leave `true` for a fresh install; the app flips related setup state internally once configured. |
| `ai.gebo.config.setupConfiguresWorkdir` | boolean | `false` | If `true`, the working directory is provisioned/selected interactively via the admin UI (persisted to MongoDB) instead of `GEBO_WORK_DIRECTORY`. |
| `ai.gebo.config.enableCommunityModules` | boolean | `true` | Includes community-tier modules in the effective module set. |
| `ai.gebo.config.customKeyStore` | boolean | `false` | Reserved — no code currently reads this beyond the getter/setter. |
| `ai.gebo.config.clustered` | boolean | `false` *(baked-in only)* | Marks the instance as running in a clustered (microservices/Hazelcast) topology. Not applicable to the monolith. |

## 12. MongoDB

Bound by `MongoConfig` (`ai.gebo.mongodb`) — gates the whole persistence layer.

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.mongodb.enabled` | boolean | `true` | Required `true` for the app to start. |
| `ai.gebo.mongodb.databaseName` | String | `gebo-ai` | MongoDB database name. |
| `ai.gebo.mongodb.connectionString` | String 🔒 | `mongodb://mongoroot:mongopwd@mongo:27017/gebo-ai?authSource=admin` | Full MongoDB connection string (standard MongoDB URI grammar). Contains the DB password — rotate for production and treat this whole value as a secret. |

## 13. Neo4j (GraphRAG, experimental)

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.neo4j.enabled` | boolean | `true` (set via `-Dai.gebo.neo4j.enabled=true` JVM flag in Docker Compose) | Master switch for the GraphRAG knowledge-graph feature. |
| `spring.neo4j.uri` | String | `bolt://neo4j:7687` | Neo4j Bolt connection URI. |
| `spring.neo4j.authentication.username` | String | `neo4j` | Neo4j username. |
| `spring.neo4j.authentication.password` | String 🔒 | `neo4jmaster` | Neo4j password — rotate for production. |

## 14. OpenSearch (full-text index)

Bound by `OpenSearchConfig` (`ai.gebo.opensearch`).

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.opensearch.enabled` | boolean | `true` | Enables full-text indexing/retrieval. |
| `ai.gebo.opensearch.protocol` | enum `http`\|`https` | `https` | Connection protocol. |
| `ai.gebo.opensearch.host` | String | `opensearch` (Docker service name) | OpenSearch host. |
| `ai.gebo.opensearch.port` | int | `9200` | OpenSearch port. |
| `ai.gebo.opensearch.username` | String | `admin` | OpenSearch username. |
| `ai.gebo.opensearch.password` | String 🔒 | shipped with a placeholder value | OpenSearch password — rotate for production. |

## 15. Filesystem connector

Bound by `GeboAiFilesystemsConfig` (`ai.gebo.filesystem`).

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.filesystem.allowFilesystemSharesUI` | boolean | `false` | Lets admins add/manage filesystem shares from the UI (in addition to/instead of YAML). |
| `ai.gebo.filesystem.shares` | List | one entry: `/opt/gebo.ai/shares`, "Server shared document folder" | Filesystem shares exposed as a document source. Each entry: `absolutePath` (String), `description` (String). *(Note: a `code` key appears in the shipped sample but the binding class has no such field — it's ignored.)* |

## 16. Build & content-management systems

| Property (list) | Fields | Description |
|---|---|---|
| `ai.gebo.git.config.systems` (`GitSystemsConfig`) | `code`, `contentManagementSystemType`, `description`, `publicAccess`, `defaultIdentityCode` | Registers Git/GitHub/Bitbucket content handlers. Implemented type: `DEFAULT.GIT.CONTENT.HANDLER`. |

These are advanced/integration features (source-code repository ingestion & CI build awareness),
not required for a standard RAG deployment.

> **Full guide with a worked example per handler** — knowledge bases, projects, secrets, systems
> and data sources, how they reference each other, and which secret type each connector expects:
> [`APPLICATION-YML-SYSTEMS-DATASOURCES-CONFIGURATION.md`](APPLICATION-YML-SYSTEMS-DATASOURCES-CONFIGURATION.md).
> The three sections below are the reference tables.

### 16.1 `ai.gebo.<content handler>.systems` — content management systems declared by the configuration

Every content handler that keeps its systems in Mongo also accepts them from this file, under its
own `systems` list. A declared system is the same object the admin screen edits, so it appears in
the admin list beside the stored ones and every read path — ingestion, browsing, search — resolves
it exactly like one created in the UI.

The two sources are combined by `GAbstractContentManagementSystemConfigurationDao`, the
implementation parent of each handler's DAO, which settles what happens when both name the same
system: **the declaration wins**. A stored record whose code is declared here is dropped from the
list and never resolved, so what the file says cannot be displaced by anything written later. A
blank code, or the same code declared twice, fails the startup.

In exchange, the admin write paths refuse a declared code — insert, update and delete alike. A
record written under a code the file declares could only ever be persisted and then ignored, so
changing a declared system means editing this file and restarting, not a UI action.

Credentials are never written here. Each entry carries the *code* of a secret the secrets
management layer holds — declared under `ai.gebo.secrets.config` (§6.2) or created in the admin
UI. `contentManagementSystemType` is implied by the handler and can be omitted; only `ai.gebo.git`,
which registers several handler types, requires it.

Every entry also accepts the fields `GContentManagementSystem` carries: `code` (required),
`description`, `baseUri`, `readonly`, `usedCapabilities`.

| Property (list) | Binding class | Handler-specific fields | Implemented type |
|---|---|---|---|
| `ai.gebo.confluence.systems` | `ConfluenceSystemsConfig` | `confluenceVersion` (`ONPREMISE7X`, `CLOUD`), `secretCode` | `ATLASSIAN-CONFLUENCE` |
| `ai.gebo.jira.systems` | `JiraSystemsConfig` | `secretCode` | `ATLASSIAN-JIRA` |
| `ai.gebo.sharepoint.systems` | `SharepointSystemsConfig` | `sharepointVersion` (`CLOUD_VERSION`, `ONPREMISE2019`, required), `secretCode` (required) | `sharepoint-module` |
| `ai.gebo.webdav.systems` | `WebdavSystemsConfig` | `webdavAuthType` (`NONE`, `BASIC`, `DIGEST`, `NTLM`, `BEARER_TOKEN`), `secretCode` | `WEBDAB-CMS` |
| `ai.gebo.awss3.systems` | `AwsS3SystemsConfig` | `awsEndpoint`, `s3SecretCode` | `aws-s3-handler` |
| `ai.gebo.googleworkspace.systems` | `GoogleDriveSystemsConfig` | `driveAccessSecret` | `google-drive-handler` |

Each list is `@Validated`: a declaration that violates its own model's constraints — a SharePoint
system with no `secretCode` or no `sharepointVersion`, say — fails the startup rather than the
first connection.

```yaml
ai.gebo.sharepoint:
  systems:
    - code: corporate-sharepoint
      description: Corporate SharePoint Online
      baseUri: https://example.sharepoint.com
      sharepointVersion: CLOUD_VERSION
      secretCode: msgraph-application
```

### 16.2 `ai.gebo.<content handler>.datasources` — data sources declared by the configuration

Four handlers also accept their **data sources** (project endpoints) from this file: WebDAV,
AWS S3, SharePoint — OneDrive drives only — and Google Drive. A declared data source is the same
object the admin screen edits, appears in the project's source list beside the stored ones, and is
resolved by every read path through the same DAO.

Unlike the systems of §16.1, which are served straight from the configuration, a declared data
source is **written into the module's endpoint repository at startup**. It has to be: publishing,
the central scheduler and `JobLauncherController` all resolve an endpoint through
`IGPersistentObjectManager` — by `GObjectRef`, or through the flattened
`GCentralizedProjectEndpoint` a reschedule carries — and none of those paths knows about a handler
DAO. A source that existed only in memory would list and browse, then fail the moment anyone tried
to ingest it. The handler's endpoint DAO is therefore built over the repository alone, so there is
exactly one place a data source can come from.

What the seeding may overwrite is limited on purpose:

- a record that is itself `readonly` — one the seeder wrote on an earlier boot — is replaced;
- a record an admin created through the UI carries no such marker, and **the startup fails**
  naming the code rather than throwing away work nobody asked to lose. Rename the declaration or
  delete the UI record first;
- a `readonly` record whose declaration has since been removed from the file is **not deleted** —
  deleting an endpoint properly means replicating the removal and dispatching the disposal that
  clears its documents and vectors, which a repository write cannot do. Its marker is cleared
  instead, which hands it back to the admin UI so it can be removed there the normal way. It is
  logged as a warning.

A broken declaration fails the startup before anything is written, and the admin write paths
refuse a source the configuration owns.

| Property (list) | Binding class | Path syntax |
|---|---|---|
| `ai.gebo.webdav.datasources` | `WebdavDataSourcesConfig` | the resource's full href, `https://host/dav/path/To/Folder` |
| `ai.gebo.awss3.datasources` | `AwsS3DataSourcesConfig` | `<bucket>/<key>`, or a bare `<bucket>` for the whole bucket |
| `ai.gebo.sharepoint.datasources` | `SharepointDataSourcesConfig` | `<driveId>/<itemId>`, or a bare `<driveId>` for the whole drive |
| `ai.gebo.googleworkspace.datasources` | `GoogleDriveDataSourcesConfig` | `<driveId>/<fileId>`, or a bare `<driveId>` for the whole shared drive |

Each entry takes: `code` (required, unique), `description`, `systemCode` (required — a system from
§16.1 or one created in the UI), `parentProjectCode` (the knowledge base project it feeds),
`published`, `synchPeriodically`, `openZips`, `personalData`, `vectorizeOnlyExtensions`,
`programmedTables` (when it is re-ingested — `frequency` plus `times`, where a `DAILY`
`timeComponent` is `[hour, minutes]`), and `paths` (required, at least one). Each path is `path` plus a `folder` flag — `true` for a folder
whose contents are walked, `false` (the default) for a single file.

```yaml
ai.gebo.awss3:
  datasources:
    - code: corporate-reports
      description: Published reports
      systemCode: corporate-buckets
      parentProjectCode: COMPANY-KB
      paths:
        - path: corporate-docs/reports/2026/
          folder: true
        - path: corporate-docs/reports/summary.pdf
          folder: false
```

**The path is written in the handler's own addressing, not in a syntax invented for this file.**
That is what a remote system's notion of "where" actually is, and it is the string the browsing UI
already stores for a source an admin clicks together. For WebDAV and S3 that reads like a path.
For Google Drive and OneDrive it is a pair of **opaque ids** — both address items by id and have no
server-side path — so a folder name will be refused at startup rather than silently matching
nothing. The ids are the ones in the item's URL, and the ones a source built in the UI already
carries.

`folder` cannot be derived from the string (no remote call is made while reading the
configuration), so it is declared. Declaring it wrongly is caught at ingestion, where the
navigation refuses a node whose kind disagrees.

**SharePoint sites are not declarable** — only OneDrive drives. Under a site the module walks
lists, list items and site pages, each with its own identity and step type, and a `path`/`folder`
pair has nothing to say about which is meant. Build site-backed sources in the admin UI.

**Scheduling.** Nothing has to be clicked: every stored endpoint is rescheduled on context
refresh and the seeders run before that, so a declared source is on the schedule from its first
boot, governed by its `programmedTables`. When its schedule says it should already have run — the
normal case on a first boot — the scheduler programs a catch-up run about 30 seconds out. Publish
stays enabled on a read-only source for when you want a run immediately; it queues the ingestion
and skips the save.

### 16.3 `ai.gebo.knowledgebases` / `ai.gebo.projects` — the hierarchy above them

The knowledge base and the project a data source feeds can be declared too, so a deployment comes
up with the whole hierarchy in place rather than needing an admin to build the top of it by hand.

| Property (list) | Binding class | Fields |
|---|---|---|
| `ai.gebo.knowledgebases` | `GeboKnowledgeBaseHierarchyConfig` | `code` (required), `description`, `accessibleToAll`, `accessibleUsers`, `accessibleGroups`, `parentKnowledgebaseCode`, `knowledgeBaseReferences`, `projectsReferences`, `embeddingModelReferences`, `objectSpaceType` |
| `ai.gebo.projects` | `GeboKnowledgeBaseHierarchyConfig` | `code` (required), `description`, `rootKnowledgeBaseCode`, `parentProjectCode`, `accessibleToAll`, `accessibleUsers`, `accessibleGroups`, `objectSpaceType` |

```yaml
ai.gebo:
  knowledgebases:
    - code: COMPANY-KB
      description: Company knowledge base
      accessibleToAll: true
  projects:
    - code: COMPANY-DOCS
      description: Corporate documents
      rootKnowledgeBaseCode: COMPANY-KB
      accessibleToAll: true
```

Like the data sources of §16.2 — and for the same reason, since both are resolved by code through
`IGPersistentObjectManager` from everywhere — these are **written into Mongo at startup** rather
than served from the configuration. They are seeded top down: knowledge bases, then projects, then
data sources, so each level exists before the one that names it.

The overwrite rules of §16.2 apply unchanged: a record an admin created under the same code fails
the startup rather than being replaced, and a record whose declaration is removed has its
`readonly` marker cleared rather than being deleted — deleting a project or knowledge base means
disposing of everything beneath it, which a repository write cannot do.

`accessibleToAll`, `accessibleUsers` and `accessibleGroups` are how a declaration says who can
read the record. They are **translated into the record's access control list at every start**
(a READ entry for everyone, for each user, for each group named) — the stored record is checked
through that list only. A user or a group named in the file that does not exist is left out
with a warning in the log. `accessibleToAll: false` with nobody named, or a declaration naming
only users and groups that do not exist, closes the record to everybody but the
administrators. When a user or a group named in a declaration is created later, the records
that name it are granted to it at once, without a restart (in a deployment split into
services, in the service that created it; the others pick it up at their next start). A declaration that says nothing follows the rule of its kind: a knowledge base
is readable by everyone, a project takes the list of its knowledge base (or of its parent
project) and a data source the one of its project, and they follow it when it changes.

### 16.4 What `readonly` means for a declared system, data source, project or knowledge base

Everything declared in §16.1, §16.2 and §16.3 carries `readonly: true`. The admin UI reads that marker in
`BaseEntityEditingComponent` and disables **save and delete**, with a message naming the file;
`GAbstractSystemsArchitectureController` refuses insert, update and delete regardless of the
client. Publish is deliberately left enabled — it writes nothing on a read-only entity.

For a data source the guard reads the marker off the **stored record**, not off the object the
client sent back: the record's marker was written by the seeder, while the incoming one is
whatever the caller chose to send. Editing a declared source would in any case not survive the
next restart, when the declaration is written back over it.

The filesystem and MCP handlers already used this flag for their own non-editable singleton
system, so no new concept was introduced for it.

Declared records are also opened to everyone by default, since they belong to the deployment: a
knowledge base declared without access fields gets an everyone-read access list, which its
projects, their data sources and the documents they publish take in turn — each only when the
declaration left the access unset, so an explicit restriction in the file is kept.

### 16.5 Access rights of the contents already ingested

After a change of the access rights of a knowledge base, project or data source, the screens offer to
update at once the documents already ingested, without ingesting them again. See
`SECURITY-MODELS.md` §3.1.

| Property | Type | Default | Description |
|---|---|---|---|
| `ai.gebo.acl.contents-update.enabled` | boolean | `true` | Whether the update is offered. When `false`, a change reaches the documents at the next publication of their data source. |
| `ai.gebo.acl.contents-update.pageSize` | int | `500` | How many documents are updated at once. A stop takes effect between two groups. |
| `ai.gebo.acl.contents-update.otherServicePatience` | duration | `5m` | Microservices only: how long brain and a content service wait for an answer of each other during an update before going on without. A content service left alone completes its part; one that stays silent is reported as failed. |

## 17. Ingestion pipeline tuning — chunking, embedding, GraphRAG

Advanced performance/throughput tuning. Defaults are sane for most installs; only touch these for
large-scale ingestion tuning.

| Property | Type | Default | Description |
|---|---|---|---|
| `ai.gebo.vectorizator.config.maximumMessagesCumulatedBytesThreshold` | long (bytes) | `2097152` (2MB shipped; 1MB baked-in) | Byte threshold that forces a chunking/embedding batch to flush. |
| `ai.gebo.vectorizator.config.documentChunkerReceiverConfig.poolCardinality` | int | `1` | Worker-thread pool size for the chunking receiver. ⚠️ The shipped sample's `disposerConfig`/`vectorizatorReceiverConfig` keys are **not bound to any field** — see §22 Dead keys. Use `documentChunkerReceiverConfig` instead. |
| `ai.gebo.vectorizator.config.documentChunkerReceiverConfig.useSenderThread` | boolean | `true` | If `true`, messages are processed inline on the sending thread instead of the pool. |
| `ai.gebo.vectorizator.config.documentChunkerReceiverConfig.flushThreshold` | int | `10` | Message count that triggers a batch flush. |
| `ai.gebo.vectorizator.config.documentChunkerReceiverConfig.timeout` | long (ms) | `5000` | Max wait before a forced flush regardless of threshold. |
| `ai.gebo.vectorizator.config.documentsChangesCheckReceiverConfig.*` | object | as `documentChunkerReceiverConfig` | The receiver checking the documents of a data source for changes: same four keys (`poolCardinality`, `useSenderThread`, `flushThreshold`, `timeout`) and defaults. |
| `ai.gebo.content-changes-check.minPollingPeriod` | long (minutes) | `10` | The shortest period a subscription to the documents changes of a data source can ask for: a lower one is refused. |
| `ai.gebo.content-changes-check.sweepPeriodMillis` | long | `5000` | How often the subscriptions to the documents changes are looked at for a poll that is due: a poll leaves at most this much after its period. |
| `ai.gebo.content-changes-check.sweepInitialDelayMillis` | long | `30000` | The wait from the start of the application to the first look. |
| `ai.gebo.graphrag.processor.discardedExtensions` | List\<String> | `[.xls, .xlsx, .ods]` | File extensions skipped by GraphRAG extraction. |
| `ai.gebo.graphrag.processor.maximumMessagesCumulatedBytesThreshold` | long (bytes) | `2097152` | Same semantics as the vectorizator equivalent, for graph extraction. |
| `ai.gebo.graphrag.processor.graphRagProcessorReceiverConfig.poolCardinality` | int | `2` | Worker pool size for graph extraction. |
| `ai.gebo.graphrag.processor.graphRagProcessorReceiverConfig.flushThreshold` | int | `6` | Batch flush size. |
| `ai.gebo.graphrag.processor.graphRagProcessorReceiverConfig.useSenderThread` | boolean | `true` | Inline vs. pooled processing. |
| `ai.gebo.graphrag.processor.graphRagProcessorReceiverConfig.timeout` | long (ms) | `10000` | Max wait before forced flush. |
| `ai.gebo.graphrag.processor.graphRagProcessorReceiverConfig.minimumDelayBetweenRequests` | long (ms) | `-1` (disabled) | Optional throttling between graph-extraction LLM calls. |
| `ai.gebo.graphrag.processor.graphRagProcessorReceiverConfig.concurrentGraphExtractionWorkers` | int | `2` | Concurrent graph-extraction workers. |
| `ai.gebo.core.config.mongoDisposerConfig.*` | (same shape) | `poolCardinality=1, useSenderThread=true, flushThreshold=6, timeout=10000` | Batch-write tuning for the generic Mongo persistence disposer. |
| `ai.gebo.core.config.userMessagesReceiverConfig.*` | (same shape) | `poolCardinality=1, useSenderThread=true, flushThreshold=10, timeout=10000` | Batch tuning for inbound user-message processing. |

## 18. RAG relevance & retrieval tuning

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.rag-threashold-autotune.config.enabled` | boolean | `true` | Periodically re-computes optimal RAG similarity thresholds per vector store / embedding model / knowledge base, by sampling document fragments, generating synthetic questions, and rating match quality. |
| `ai.gebo.agents.enabled` | boolean | `true` | The master switch of the agents: off, no network of agents can be chosen (Setup › Agentic chat networks, the chat profiles' network, the networks editor) and the chat information panel shows no agents. On unless explicitly set to `false`. |
| `ai.gebo.agents.standard.enabled` | boolean | `true` | Enables the bundled networks of agents and their agents: the single-agent loop networks (with and without knowledge bases), the coordinator network with its searchers, and the standard `searchKnowledgeBase` tool. A product bringing its own networks sets it to `false` and keeps `ai.gebo.agents.enabled` on. On unless explicitly set to `false`. |
| `ai.gebo.agents.standard.deep-search-tools.enabled` | boolean | `true` | Exposes the deep search tools (`deepSearchKnowledgeBase`, `deepSearchWeb`, `deepSearch<Product>`) to the agents operating their own tools, such as the agentic chat. |
| `ai.gebo.agents.standard.deep-search-tools.max-analysis-tokens` | int | `16000` | Safety cap, in tokens, of the analysis a deep search tool returns. Its length is asked to the model through the depth the agent chooses; this only cuts a runaway analysis. |
| `ai.gebo.agents.standard.deep-search-tools.max-deep-searches-per-request` | int | `8` | Deep searches a single user request can make, whatever the sources (a value that is not positive means the default). One more is refused, and the agent is told to answer with what it already has. |
| `ai.gebo.agents.standard.deep-search-tools.coverage.gate-enabled` | boolean | `true` | A deep search reports its coverage: documents found, used and left unread, fragments read of each, the yield of each search, the documents of the chat's knowledge bases no search reached (reported, never judged). When it is thin for an analysis (the analysis reports something missing, documents were left unread, its sources were read in part, or it rests on too few documents), the agentic chats (with and without knowledge base) discard once an answer written on it that no search of the same kind of source completed, and the agent completes the coverage before answering. On the last iteration the answer is shown anyway. Off, the coverage is only reported. A FOCUSED deep search is never thin. |
| `ai.gebo.agents.standard.deep-search-tools.coverage.min-documents-used` | int | `2` | The coverage is thin when the analysis rests on fewer documents than this, out of at least `min-documents-found` documents it used or left unread (the documents judged irrelevant do not count). |
| `ai.gebo.agents.standard.deep-search-tools.coverage.min-documents-found` | int | `3` | Documents used or left unread by the analysis before `min-documents-used` applies. |
| `ai.gebo.agents.standard.deep-search-tools.coverage.barely-read-fragments` | int | `2` | Knowledge base only (its documents can be read whole): a source read in at most this many fragments of a longer document is read in part, and named for a full read. |
| `ai.gebo.agents.standard.deep-search-tools.coverage.barely-read-share` | double | `0.5` | Knowledge base only: the coverage is thin when more than this share of the sources were read in part (a value outside 0..1 means the default). |
| `ai.gebo.ragsearch.config.default-top-k` | int | `15` | Fragments a knowledge base search keeps by default. With a ranker model configured, twice as many are retrieved and the ranker keeps the best `default-top-k`. |
| `ai.gebo.ragsearch.config.default-similarity-threshold` | double 0..1 | `0.57` *(built-in `0.50`)* | Minimum cosine similarity of a fragment retrieved by the semantic search. The value suits the shipped embedding models; an embedding model scoring lower similarities (some small local ones) retrieves more with a lower value. |
| `ai.gebo.ragsearch.config.hybrid-search-enabled` | boolean | `true` | Runs the lexical (full text) search beside the semantic one, the two sharing the requested fragments, so questions carrying rare literal terms (exact phrases, proper nouns, codes) find them. Set to `false` for the semantic search alone, the lexical one completing it only when it under delivers. |
| `ai.gebo.ragsearch.config.hybrid-full-text-share` | double 0..1 | `0.5` | Share of the requested fragments given to the lexical search when the hybrid search is on; lower it to favour semantic recall, raise it to favour literal matches. |
| `ai.gebo.ragsearch.config.ranker-irrelevance-filter-enabled` | boolean | `true` | Second relevance stage after the ranker model: the ranked fragments useless for the question are dropped before they reach the answering model. The best ranked fragment is always kept. Set to `false` to pass the ranker's output as it is. |
| `ai.gebo.ragsearch.config.ranker-irrelevance-filter-uses-decision-model` | boolean | `true` | The filter judges each fragment with the default decision model when one is configured (one yes/no question per fragment, kept when the yes probability is at least 0.5), else with the internal services chat model and its prompt. Set to `false` to keep judging with the chat model. |
| `ai.gebo.ragsearch.config.ranker-irrelevance-filter-min-documents` | int | `5` | The filter runs on at least this many ranked fragments; on fewer the extra model calls are not worth their latency. |
| `ai.gebo.ragsearch.config.ranker-irrelevance-filter-protected-top-fragments` | int | `2` | The best ranked fragments the filter never judges, so a model's verdict cannot drop the ranker's strongest picks. `0` lets it judge the whole list. |
| `ai.gebo.ragsearch.config.ranker-irrelevance-filter-context-fraction` | double 0..1 | `0.5` | Chat model judging only: share of its context window filled by one batch of fragments. |
| `ai.gebo.ragsearch.config.ranker-irrelevance-filter-max-fragments-per-batch` | int | `15` | Chat model judging only: most fragments in one batch, on top of the context budget, so the model judges them one by one. |
| `ai.gebo.ragsearch.config.ranker-irrelevance-filter-warn-rate` | double 0..1 | `0.6` | Share of discarded fragments above which the filter logs a WARN naming the question: a sustained high rate means the searches are off target for the questions asked. |
| `ai.gebo.chatpipes.defaultPipelineStepIsChatAgent` | boolean | `true` | **Currently has no effect** - the value is read and never used. The behaviour it describes (agentic flow vs. the LLM routing/decision step) is governed by `ai.gebo.agents.standard.enabled` instead. See [`CHAT-PIPELINE-ROUTING-ARCHITECTURE.md`](./CHAT-PIPELINE-ROUTING-ARCHITECTURE.md) §8. |

## 19. Web search tool (Google Custom Search)

```yaml
# ai.gebo.googlesearch:
#   enabled: true
#   apiKey: <put here your api key>
#   customSearchEngineId: <put here your search engine id>
```

Shipped **commented out**, and for good reason beyond being optional: `enabled`/`apiKey`/
`customSearchEngineId` are **not bound to any `application.yml` property** in the current
codebase — Google Search credentials are configured through the admin UI and persisted to
MongoDB (`GoogleSearchConfigDaoImpl`), not through this file. Leave this block commented; editing
it has no effect either way.

## 19b. Loading the results of an open network (web search)

Once a search has given its pool of candidates, each search service says how its results are
loaded. Systems sized to answer (Confluence, SharePoint, Jira, Google Drive, the connector
microservices) load a few results at a time (`ai.gebo.agents.standard.search-documents-parallelism`),
each within 60 s. The web search providers (Google, Brave, SerpApi, NestDaddy, Tavily, SearXNG) load their
pages as an open network: at once, grouped by host, each page and the whole loading within a
deadline. The deep search tools, the search tools and the search agents all apply it.

```yaml
ai.gebo.search.open-network-loading:
  capped: false
  candidates-cap: 20
  per-page-deadline-seconds: 60
  loading-phase-deadline-seconds: 60
  per-host-concurrency: 2
  per-host-pause-millis: 500
  per-host-failures-before-skip: 2
```

| Key | Type | Default | Meaning |
|---|---|---|---|
| `ai.gebo.search.open-network-loading.capped` | boolean | `false` | When `true`, only the first `candidates-cap` candidates of the pool are loaded; when `false`, all of them. |
| `ai.gebo.search.open-network-loading.candidates-cap` | int | `20` | The candidates loaded when `capped`, in the order the search gave them. |
| `ai.gebo.search.open-network-loading.per-page-deadline-seconds` | int | `60` | Most time one page may take to be loaded and read. |
| `ai.gebo.search.open-network-loading.loading-phase-deadline-seconds` | int | `60` | Most time the whole loading may take: the pages that have not arrived by then are not read. |
| `ai.gebo.search.open-network-loading.per-host-concurrency` | int | `2` | Pages of the same host loaded at the same time. |
| `ai.gebo.search.open-network-loading.per-host-pause-millis` | long | `500` | Pause between two requests to the same host (`0` for none). |
| `ai.gebo.search.open-network-loading.per-host-failures-before-skip` | int | `2` | Failed pages of a host (not answering, refused, unreadable) after which its other pages are not requested. |

A value that is not a positive number means the default. Every page not loaded (with its reason:
not within its deadline, its site skipped, no readable content, the loading phase ended, beyond the
cap), not read by the analysis or judged not relevant is told to the agent in the tool result
(`documentsNotRead`) and is never among the answer's documents. The pages are loaded on the
application's thread pool: a page past its deadline keeps its thread until the HTTP read timeout
(`ai.gebo.search.calls.http-read-timeout-seconds`).

## 20. User workflows — activation, password reset, outbound mail

Bound by `GeboUserWorkflowsConfig` (`ai.gebo.userflows`). **Not present in the shipped Docker
config** — production installs that need self-service activation/password-reset email should add
this block.

| Property | Type | Baked-in default | Description |
|---|---|---|---|
| `ai.gebo.userflows.activation-workflow-enabled` | boolean | `true` | Enables email-based account activation. |
| `ai.gebo.userflows.forgot-password-workflow-enabled` | boolean | `true` | Enables self-service password reset. |
| `ai.gebo.userflows.ticket-validity-timeout-ms` | int (ms) | `600000` (10 min) | Validity window for activation/reset links. |
| `ai.gebo.userflows.mail-server` | String | `localhost` | SMTP host. |
| `ai.gebo.userflows.mail-port` | int | `1025` | SMTP port. |
| `ai.gebo.userflows.mail-user-name` / `mail-password` 🔒 | String | *(unset)* | SMTP credentials. |
| `ai.gebo.userflows.mail-sender` | String | `no-reply@gebo.ai` | From-address for outbound mail. |
| `ai.gebo.userflows.gebo-reachable-base-address` | String | `http://localhost:12999` | Public base URL embedded in activation/reset links — **must be set to your real external URL** in any non-localhost deployment. |

## 20b. LLM client networking — timeouts and retries

These govern every outbound call to an LLM provider (chat, embedding, image, ranker,
speech, transcription). They are bound to `GeboDefaultLlmsServiceClientsProviderConfig`
and apply to all vendors that route through `IGLlmsServiceClientsProvider` — that is
every vendor except AWS Bedrock and Google Vertex, which currently run on their own SDK
defaults. See [`LLMS-NETWORKING-PARAMS.md`](./LLMS-NETWORKING-PARAMS.md) for the
per-service review.

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.llms.default.clients.config.web-client-config.connect-timeout` | long (ms) | `30000` | Time allowed to establish the TCP/TLS connection to the provider. |
| `ai.gebo.llms.default.clients.config.web-client-config.response-timeout` | long (ms) | `80000` | Time allowed for the provider to respond. Used as the read **and** write timeout, and as the request timeout of the OpenAI/Anthropic SDK clients. **Raise this if long generations are being cut off mid-stream** — a deep multi-cycle report can stream for well over a minute. |
| `ai.gebo.llms.default.clients.config.retry-config.max-attempts` | int | `5` | Maximum transport-level attempts per call. |
| `ai.gebo.llms.default.clients.config.retry-config.backoff-interval` | long (ms) | `5000` | Fixed delay between attempts. |
| `ai.gebo.llms.default.clients.config.retry-config.retry-timeout` | long (ms) | `80000` | Overall budget for the retry template. |

A dropped stream is **not** retried and cannot be: once tokens have been streamed to
the client they cannot be replayed, so a response cut by `response-timeout` is
delivered truncated. The agent network logs
`Agent <name> failed; continuing network` when that happens.

---

## 21. Miscellaneous

| Property | Type | Shipped default | Description |
|---|---|---|---|
| `ai.gebo.multilanguage.config.classPathMode` | boolean | `false` | Loads UI/backend translation bundles from the classpath (`true`) vs. an external folder (`false`). |
| `ai.gebo.multilanguage.config.folderPrefix` | String | *(empty)* | Filesystem path prefix for translation bundles when `classPathMode: false`. |
| `spring.jackson.date-format` | String | `yyyy-MM-dd HH:mm:ss` | JSON date serialization format. |
| `spring.jackson.serialization.INDENT_OUTPUT` | boolean | `true` | Pretty-prints JSON responses. |

---

## 22. Dead / legacy keys in the shipped file

These keys appear in the shipped `dockers/gebo.ai/config/application.yml` (or in commented
examples) but are **not bound to any effective property** — setting them has no effect. Listed so
you don't spend time debugging "why doesn't this setting do anything."

| Shipped key | Status | What to use instead |
|---|---|---|
| `ai.gebo.lucene.config.enabled` | No binding class anywhere in the codebase. Lucene is not an implemented vector-store backend despite being mentioned in code comments as aspirational. | N/A — ignore. |
| `ai.gebo.chat.promptDefaults[].promptUse` / `.prompt` | Removed from the shipped files in 1.0.6.0. `GeboChatConfigs` has no `promptDefaults` field, so the key is inert in an older `application.yml` still carrying it. | `ai.gebo.prompts.library[]` (`GeboPromptsLibrary`), or manage prompts via the admin UI. |
| `ai.gebo.security.oauth2.authorizedRedirectUris` | No `authorizedRedirectUris` field exists anywhere in the codebase. | Not needed — the SPA/redirect flow doesn't use a configured allow-list this way. |
| `ai.gebo.security.oauth2configs[].configurationTypes` (plural) | The Java field is `configurationType` (**singular**) — relaxed binding does not match `configurationTypes`, so this key is silently dropped. | Use `configurationType:` (singular) in your YAML. |
| `ai.gebo.vectorizator.config.disposerConfig.*` / `.vectorizatorReceiverConfig.*` | `GeboDocumentsCacheConfig` only has a `documentChunkerReceiverConfig` field; these two are not bound. | `ai.gebo.vectorizator.config.documentChunkerReceiverConfig.*` (see §17). |
| `ai.gebo.config.security` | `GeboConfig` has no `security` field. | N/A — security is controlled entirely under `ai.gebo.security.*` (§6). |
| `ai.gebo.googlesearch.enabled` / `.apiKey` / `.customSearchEngineId` | Not bound by `GoogleSearchHandlerConfig` (which only holds a prompt template) or anywhere else. | Configure Google Search credentials via the admin UI (§19). |
| `security.provider.1: org.bouncycastle.jce.provider.BouncyCastleProvider` | Written in `java.security`-file provider-registration syntax, but no Gebo code and no Spring Boot mechanism reads a `security.provider.*` property. BouncyCastle is registered programmatically at startup instead. | N/A — inert, safe to remove. |
| `ai.gebo.llms.config.azureOpenAIEnabled` | No `@ConditionalOnProperty` or other read site found for this flag. | N/A currently — reserved for a future Azure OpenAI integration. |

---

## Appendix: secrets to rotate before production

Every value below ships with a non-secret placeholder in the Docker image and **must** be changed
for any deployment reachable outside your own machine:

- `ai.gebo.security.auth.tokenSecret`
- Every value under `ai.gebo.secrets.config.*` (see §6.2) — plaintext credentials in the config file
- `ai.gebo.mongodb.connectionString` (embedded Mongo password)
- `ai.gebo.vectorstore.qdrant.apiKey`
- `ai.gebo.opensearch.password`
- `spring.neo4j.authentication.password`
- Any `ai.gebo.security.oauth2configs[].client.secret` you add
- `ai.gebo.userflows.mail-password`, if SMTP auth is configured
