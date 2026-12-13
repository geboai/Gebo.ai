# Microservices client stubs — regeneration & publishing architecture

> **This describes a procedure that has been run end to end.** Sections 1–6 are the
> working regeneration flow (images → live specs → clean → regen → compile). Section 7
> (publishing the Angular libraries to npm/Nexus) is still a *proposal* — nothing there
> is wired up yet.

---

## 1. Current state

`gebo.api.clients/gebo.microservices.clients.parent` holds **two client modules per
microservice** — a Java `resttemplate` client and an Angular/TypeScript library:

```
<name>.gebo.ai.java.client       -> gebo.microservices.api.client.<name>.{api,model,invoker}
<name>.gebo.ai.angular.client    -> projects/gebo-<name>-api/src/lib  (ng-packagr library)
```

Each microservice **app** lives under
`gebo.apps.parent/gebo.microservices.apps.parent/<name>.gebo.ai`. There are **25
services** ↔ 25 Java clients ↔ 25 Angular clients.

Alongside them sit **two hand-written aggregators** — not generated, no
`generate-rest-api` profile, untouched by a regeneration:

```
gebo.microservices.clients.java.factory     -> gebo.microservices.api.client.factory
gebo.microservices.clients.angular.module   -> projects/gebo-microservices-clients  (@Gebo.ai/microservices-clients)
```

Both answer the same question, one per language: **a consumer knows ONE url —
what does each client append to it?** Each generated client hardcodes the address
its spec was scraped from (`http://localhost:13001/brain`), and the suffix a
service really answers on is a property of the deployment, not of the client:
behind the gateway every service owns a web context (`/brain`, `/heimdall`), on a
monolith they all answer at the root. So the aggregators ask the installation
itself — `GET <baseUrl>/public/ClientsTopologyProviderController`, which both
shapes publish at the same relative url (`gebo.architecture.topology-provider-controller`,
hosted by the monolith and by `gateway.gebo.ai`) — and apply the answer:

- **Java**: `GeboMicroservicesClientsFactory.of(baseUrl)` hands back every
  `ApiClient` already based (`clients.brain()`, `clients.heimdall()`, ...).
- **Angular**: `MicroservicesClientsModule.forRoot(baseUrl)` imports all 21
  `ApiModule`s and provides each one's own `BASE_PATH` token from the topology,
  so `app.module.ts` gains one import and every generated service is injectable
  and correctly based.

See each module's `README.md`. Two build notes specific to the Angular one: it
takes the 21 `@Gebo.ai/*` packages as **peerDependencies** (the consuming app
installs them) and resolves them at build time through `tsconfig.json` `paths`
pointing at each sibling's gitignored `dist/`, which their own `angular-ui`
profile produces earlier in the same reactor — hence the 21 `provided`-scope
Maven dependencies in its pom, whose only job is to pin that order. Those same
`paths` also remap `@angular/*` and `rxjs` onto this workspace's copy: without
that, each sibling `dist`'s `.d.ts` drags in its OWN `node_modules/@angular/core`
and its `InjectionToken<string>` is not assignable to ours.

### 1.1 Service ↔ port ↔ client map

Every client pom encodes the OpenAPI URL of its service in `swagger.file`. The ports
are the ones each app pins in its own `application.yml`, and
`dockers/gebo.microservices/docker-compose.yml` **publishes every one of them** — so
the `swagger.file` URLs resolve against a plain `docker compose up` with no overlay.

| Service (`<name>.gebo.ai`) | Port | Extra infra it needs |
|---|---|---|
| gateway      | 13000 | eureka |
| brain        | 13001 | eureka, rabbit, mongo, qdrant |
| vectorizator | 13002 | eureka, rabbit, mongo, qdrant |
| graphicator  | 13003 | eureka, rabbit, mongo, neo4j |
| chunker      | 13004 | eureka, rabbit, mongo |
| git          | 13005 | eureka, rabbit, mongo |
| filesystem   | 13006 | eureka, rabbit, mongo |
| uploads      | 13007 | eureka, rabbit, mongo |
| userspace    | 13008 | eureka, rabbit, mongo |
| sharepoint   | 13009 | eureka, rabbit, mongo |
| confluence   | 13010 | eureka, rabbit, mongo |
| jira         | 13011 | eureka, rabbit, mongo |
| aws-s3       | 13012 | eureka, rabbit, mongo |
| googledrive  | 13013 | eureka, rabbit, mongo |
| mcpclient    | 13014 | eureka, rabbit, mongo |
| integration  | 13015 | eureka, rabbit, mongo |
| fulltextor   | 13016 | eureka, rabbit, mongo, opensearch |
| eureka       | 13017 | (registry itself) |
| heimdall     | 13018 | eureka, mongo |
| tyr          | 13019 | eureka, rabbit, mongo |
| webdav       | 13020 | eureka, rabbit, mongo |
| redmine      | 13021 | eureka, rabbit, mongo |
| glpi         | 13022 | eureka, rabbit, mongo |
| openproject  | 13023 | eureka, rabbit, mongo |
| zammad       | 13024 | eureka, rabbit, mongo |
| github       | 13025 | eureka, rabbit, mongo |

The ports are **not contiguous by theme** — `fulltextor` is 13016, not 13005, because it
was added after the original block was allocated. Read them from each app's
`application.yml`, never from the ordering of this table; every client pom's
`swagger.file` already agrees with it (verified for all 38).

**gateway and eureka expose no controllers of their own** (`paths: 0`). Their stubs are
scaffolding — an `ApiClient` and nothing to call. That is correct, not a failed
generation.

### 1.2 The regeneration profiles

Both client flavours carry a **`generate-rest-api`** Maven profile (bound to
`generate-sources`) driving `swagger-codegen-maven-plugin`, with `inputSpec` pointing
at the **live service**:

- **Java client** — `language=java, library=resttemplate`, custom templates at
  `gebo.api.clients/swagger-codegen-templates/java-resttemplate`, output to the module
  basedir (so `src/main/java`, `docs/`, `README.md`).
- **Angular client** — `language=typescript-angular`, custom templates, output to
  `projects/gebo-<name>-api/src/lib`.

The profile is **not active by default**: a normal build only compiles the committed
sources. Regeneration is always explicit.

---

## 2. The one rule that matters: **clean before you regenerate**

swagger-codegen only ever **writes** files. It never deletes one. So when an endpoint
or a model leaves a service's API, regenerating **on top of** the existing stubs leaves
the old files sitting there — compiling, exported from `index.ts`, indistinguishable
from live code. These are *phantom stubs*, and they are worse than a stale stub because
they look current.

This is not hypothetical. Splitting security out into `heimdall.gebo.ai` moved
`SecretsController` off every consumer's classpath. A regen-in-place left **823 phantom
files** across the 16 consumer clients — `secretsController.service.ts`,
`SecretWrapperGebo*`, `GeboSshKeySecretContent`, … — advertising a secrets API those
services no longer serve. Only a clean-then-regenerate removed them.

**What to delete** (everything the generator emits, and nothing else):

| Client | Delete | Keep — these are ours, not the generator's |
|---|---|---|
| Java    | `src/`, `docs/`, `README.md`, `.swagger-codegen/` | `pom.xml`, `.gitignore`, `.swagger-codegen-ignore` |
| Angular | inside `projects/<lib>/src/lib/`: `api/`, `model/`, `*.ts`, `.swagger-codegen/` | `src/public-api.ts`, the project scaffolding (`ng-package.json`, `package.json`, `tsconfig.*`), and `lib/.gitignore` + `lib/.swagger-codegen-ignore` |

Deleting `.swagger-codegen-ignore` would make the generator re-emit the Gradle/SBT/Travis
scaffold (and a binary Gradle wrapper jar) that we deliberately stopped tracking.
`src/public-api.ts` sits *outside* `lib/`, is hand-written, and only re-exports
`./lib/index` — the generator cannot touch it and it needs no post-patch.

After regenerating, `git status` is the audit: every file still showing as **deleted**
is a phantom that is genuinely gone from the API. Read that list before committing — it
is the diff that tells you what the split actually removed.

---

## 3. Booting the services to get their specs

Two prerequisites, and one of them is easy to get wrong:

1. **`/v3/api-docs` requires the `swagger-on` profile.** `gebo.architecture.swagger`
   is a dependency of `gebo.microservices.starter` **inside a `swagger-on` profile that
   is disabled by default** — so a default image serves **no spec at all** and regen
   would silently pull nothing. Images used for regeneration **must** be built with
   `-P docker,swagger-on`. (This is deliberate: production images do not expose an API
   catalogue unless asked to.)

2. **Everything else is already wired.** The compose file publishes every port, sets
   `GEBO_HOME`/`GEBO_WORK_DIRECTORY` in the parent containerization directive, and
   brings up mongo, rabbit, qdrant, neo4j, opensearch, eureka and the gateway. There is
   no `docker-compose.regen.yml` and none is needed.

### The spec is pinned to OpenAPI 3.0 — on purpose

`gebo.architecture.swagger` contributes `springdoc.api-docs.version=OPENAPI_3_0`
(`gebo-openapi-defaults.properties`, wired through `@PropertySource` on
`GeboOpenApiDefaultsAutoConfiguration` and registered in
`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`),
so every swagger-on service serves **3.0.1** rather than springdoc's own 3.1.0 default.

This is not cosmetic. The specs are the *input of swagger-codegen v3*, which does not
understand the 3.1 type syntax: against a 3.1 spec every scalar it meets degrades to
`Object` / `any`, taking the enums, the dates and the collection item types with it —
the `$ref` properties survive, which is what makes the damage easy to miss. Brain's
committed client carried **2335** `?: any;` properties for exactly this reason; pinning
3.0 and regenerating brought that down to 36, all of them genuinely `Object`-typed
fields.

Because it arrives via `@PropertySource`, it sits *below* an application's own
configuration in the Spring Boot precedence order — `gebo.ai.app`'s `application.yml`
sets the same value explicitly and simply keeps winning.

**It has to be an auto configuration, not a scanned `@Configuration`.** `SwaggerConfig`
lives in `ai.gebo.webconfig.openapi`, so hanging the defaults off it only reaches the
services that component scan the whole of `ai.gebo`. `eureka.gebo.ai` declares a bare
`@SpringBootApplication` and silently kept serving 3.1 — which is invisible in a regen,
because a spec that answers 200 looks exactly like a correct one. Assert the **version**
of every spec in stage 3, not just that it answers.

**`gateway.gebo.ai` is the one service that cannot inherit it.** It ships springdoc's
**webflux** starter rather than this module (the webmvc one cannot drive the reactive
Spring Cloud Gateway — see the comment in its own pom), so the module is not on its
classpath at all. It sets `springdoc.api-docs.version: OPENAPI_3_0` in its own
`application.yml`, the same way the monolith does. Any future reactive service has to do
the same.

**Consequence for a regeneration:** a client regenerated before this pin still carries
the degraded typing until it is regenerated again. All 21 were redone in the change that
introduced the pin, taking the angular clients from **5810** `?: any;` properties to 57
and the java clients from **6635** `Object` fields to 58 — what remains is genuinely
`Object`-typed in the APIs.

### Cluster endpoints never appear in a spec — by design

The service-to-service surfaces heimdall serves (`api/cluster/SecretsController`,
`.../SecurityController` with its `UsersAdmin` part, `.../AclController`) are
`@RestController`s, switched on by their `ai.gebo.*.cluster.enabled` property, and every
method checks the cluster participants guard. The other services call them through their
own hand-written clients, never through a generated stub.

They are kept out of the served specification by `springdoc.paths-to-exclude=/api/cluster/**`
in `gebo-openapi-defaults.properties`, so they can never leak into a generated stub and out
to a browser. Until 28 November 2026 heimdall's spec carried all four (35 endpoints) and its
generated clients had them too. If a `/api/cluster/**` path ever shows up in a spec again,
check that the defaults reach that service and that its own configuration does not set
`springdoc.paths-to-exclude`.

---

## 4. The procedure

```powershell
# 1. Build the images WITH the spec (swagger-on is not optional here)
mvn -f gebo.apps.parent/gebo.microservices.apps.parent/pom.xml -P docker,swagger-on clean package jib:buildTar -DskipTests
docker load -i <each>/target/jib-image.tar

# 2. Up the stack; every port 13000-13018 is published already
docker compose -f dockers/gebo.microservices/docker-compose.yml up -d

# 3. Wait until every http://localhost:130xx/v3/api-docs answers 200
#    (a service that is "running" is not yet a service that is serving)

# 4. CLEAN the stubs (see §2) - regen alone leaves phantoms

# 5. Regenerate all 38 modules from the live specs
mvn -f gebo.api.clients/gebo.microservices.clients.parent/pom.xml generate-sources -P generate-rest-api

# 6. Compile: Java clients + ng-packagr/npm-pack for the Angular libs
mvn -f gebo.api.clients/gebo.microservices.clients.parent/pom.xml clean install

# 7. Review `git status` - the remaining deletions are the phantoms (§2) - then commit
docker compose -f dockers/gebo.microservices/docker-compose.yml down
```

Worth automating as a `package-run-regen-microservices` skill; the six stages above are
the contract it has to honour, with **stage 4 the one that is easy to forget**.

---

## 5. Committing the regenerated sources

The generated sources **are tracked** and must be committed; build artifacts are not
(handled by `.gitignore` — `*.tgz`, `node/`, `dist/`, `node_modules/`):

- **Java clients** — regen writes `src/main/java`, `docs/`, `README.md`. Verified by
  `mvn install` on the parent.
- **Angular clients** — regen writes `projects/gebo-<name>-api/src/lib`. Verified by
  `mvn install` (ng-packagr runs `tsc`, so a type error fails the build).
- Commit with the `auto-commit` skill (no Claude signature).

---

## 6. Known gotchas

1. **Regen without a clean leaves phantom stubs.** The whole of §2. This is the one that
   silently ships a lie.
2. **A default image serves no spec.** `swagger-on` is disabled by default (§3.1); build
   regen images with `-P docker,swagger-on` or you will regenerate against nothing.
3. **`pipelineEnvironment.ts` needs one post-patch.** For a free-form map model
   swagger-codegen sets `parent` to the literal string `null<String, any>`, and the stock
   `modelGeneric.mustache` emits it unguarded as
   `export interface PipelineEnvironment extends null<String, any> {`, which is not valid
   TypeScript and fails the ng-packagr build. Strip the `extends` clause and keep the body
   (`[key: string]: any;`) — that is exactly the shape of the committed monolith copy at
   `gebo.ui/projects/gebo-ai-rest-api/src/lib/model/pipelineEnvironment.ts`. A guard in an
   overridden `modelGeneric.mustache` would fix it at the source for all 22 angular clients;
   it has not been done because `{{#parent}}` would have to become a test that still emits
   a genuine `extends`, and that needs verifying against every client that really does have
   a parent model. Note this surfaces only against a 3.0 spec: under 3.1 the same model
   degraded to an empty `{}` and compiled.
4. **`encoder.ts` needs no post-patch.** swagger-codegen's stock `typescript-angular`
   template emits `CustomHttpUrlEncodingCodec.encodeKey/encodeValue` *without* the
   `override` keyword, which is a hard error under this project's
   `noImplicitOverride: true`. That is fixed **in our custom template**, so the
   generator now emits correct code in the first place. Do not re-introduce a
   post-regen patch step.
5. **`jib:dockerBuild` hangs on Docker 29.** Use `jib:buildTar` + `docker load`.
6. **Native crash exit codes** (`-1073741819` / `0xC0000005`) during a Maven build are
   known local hardware flakiness, not a regression — just re-run.
7. **"Running" ≠ "serving".** Compose `depends_on` waits for container *start*. Poll
   `/v3/api-docs` until it answers or the regen races the services and pulls empty specs.

---

## 7. Publishing the Angular libraries to npm / Nexus (one by one)

> ⚠️ **Proposal — not implemented.** Everything above this line has been run; nothing
> below it has.

Each angular client already produces a packed tarball
(`Gebo.ai-<name>-1.0.2.0-SNAPSHOT.tgz`) via `npm run build-lib` (`ng build` +
`npm pack`). Publishing it per-library can be added as a Maven **profile** that
runs `npm publish` in each module.

### 7.1 Two blockers to fix first ⚠️

These currently work for local `npm pack`/file-refs but **will break a real
`npm publish` / registry install**:

- **Package name is not a valid npm name.** `projects/gebo-<name>-api/package.json`
  uses `"name": "@Gebo.ai/<name>"` — npm names must be **lowercase** and the scope
  cannot contain a dot. Rename to e.g. `@geboai/<name>` (or `@gebo-ai/<name>`).
  This also changes the packed filename to `geboai-<name>-...tgz` and the local
  import path in the consuming Angular app.
- **Version is not valid semver.** `"1.0.2.0-SNAPSHOT"` has four numeric segments;
  npm semver is `MAJOR.MINOR.PATCH[-prerelease]`. `npm pack` tolerates it but
  `npm publish` / `npm install` semver resolution will not. Map the Maven version
  to a valid npm version at pack time, e.g. `1.0.2` for releases and
  `1.0.2-SNAPSHOT.<build>` (or `-0`) for snapshots. Easiest: drive it from Maven
  with `maven-resources-plugin` filtering into `package.json`, or an `npm version`
  step, so the npm version is derived from `${project.version}` but normalised.

### 7.2 Registry configuration

Add a project-level `.npmrc` (per module, or one at the clients parent consumed via
`--userconfig`) pointing at Nexus and carrying the auth token from CI secrets:

```
@geboai:registry=https://nexus.example.com/repository/npm-hosted/
//nexus.example.com/repository/npm-hosted/:_authToken=${NPM_TOKEN}
```

Optionally set `"publishConfig": { "registry": "https://nexus.../npm-hosted/" }`
inside each library `package.json` so `npm publish` always targets Nexus.

### 7.3 The Maven `publish-npm` profile (per-module, one by one)

Reuse the `frontend-maven-plugin` already configured in every angular client and add
an extra `npm` execution bound to Maven's `deploy` phase, gated by a profile:

```xml
<profile>
  <id>publish-npm</id>
  <build><plugins>
    <plugin>
      <groupId>com.github.eirslett</groupId>
      <artifactId>frontend-maven-plugin</artifactId>
      <executions>
        <execution>
          <id>npm publish library</id>
          <phase>deploy</phase>            <!-- runs on `mvn deploy` -->
          <goals><goal>npm</goal></goals>
          <configuration>
            <!-- publish the packed tarball produced by build-lib -->
            <arguments>publish ./dist/gebo-<name>-api --access public</arguments>
          </configuration>
        </execution>
      </executions>
    </plugin>
  </plugins></build>
</profile>
```

Then:

```
mvn -P angular-ui,publish-npm deploy                    # publish ALL angular libs
mvn -P angular-ui,publish-npm -pl brain.gebo.ai.angular.client deploy   # ONE library
```

Because the profile lives in each module, the `-pl <module>` form publishes exactly
one library — satisfying "publish one by one". Bind to `deploy` (not `install`) so a
normal build never publishes by accident.

**Alternatives to the frontend-plugin execution:**
- `exec-maven-plugin` running `npm publish <tarball> --registry <nexus>` — simplest,
  uses the system npm instead of the plugin-managed node.
- A thin CI script looping the §1.1 names: `for n in ...; do npm publish
  <module>/dist/gebo-$n-api; done` — good when publishing is a release-pipeline
  concern rather than a per-build one.

### 7.4 Snapshot vs release

Nexus npm-hosted repos are typically **immutable** (no republish of the same
version). For iterative snapshots either enable "redeploy" on the Nexus repo, or
publish under a moving dist-tag with a unique prerelease version
(`1.0.2-SNAPSHOT.<timestamp>` + `npm publish --tag snapshot`). Releases go to a
separate hosted repo with clean `x.y.z` versions.

---

## 8. Remaining work

1. Package §4 as a `package-run-regen-microservices` skill (six stages, stage 4 —
   the clean — being the one a human forgets).
2. Add compose `healthcheck`s so `docker compose up --wait` blocks on *readiness*
   rather than start (§6.6), which lets the driver drop its polling loop.
3. Fix the npm **name** + **version** (§7.1), add `.npmrc` + `publish-npm` profile
   (§7.3), dry-run `npm publish --dry-run`, then wire it into the release pipeline.
