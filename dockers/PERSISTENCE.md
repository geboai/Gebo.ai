# Gebo.ai container persistence

What has to survive an update/upgrade in every containerised deployment, where it
lives, and how to move data when you change deployments.

The rule this document exists to enforce: **an anonymous volume is not
persistence.** Docker Compose carries an anonymous volume across a container
*recreate*, but `docker compose down` — the first half of every upgrade — leaves
it dangling, the next `up` creates a fresh empty one, and a later
`docker system prune --volumes` deletes it for good. Every persistent path in
this repository is now a **named volume or a host bind**.

---

## 1. The two directories the application owns

Both come from environment variables read by
`ai.gebo.architecture.environment.EnvironmentHolder`, which every Spring Boot
entry point checks at startup (`Main.java`, and each microservice's
`<Service>Application.java` — they `System.exit(-1)` when `GEBO_HOME` is unset).

### `GEBO_WORK_DIRECTORY` — `/opt/gebo.ai/work`

**The single most important directory to back up.** It holds durable user data
that Mongo only *indexes*:

| Contents | Written by |
|---|---|
| `SESSIONS_AREA/<session>/` — chat-session attachments, LLM-generated resources | `GChatStorageAreaServiceImpl` |
| Per-endpoint content mirrors (`<systemType>/<endpointCode>/`) | `GLocalPersistentFolderDiscoveryServiceImpl` |
| `DOCUMENTSCACHE/` — cached source documents and their chunks | `DocumentsCacheServiceImpl`, `DocumentsChunkServiceImpl` |
| Upload staging and handshakes | `UploadsSystemsManagementServiceImpl` |
| Google Workspace OAuth **tokens** | `GeboGoogleWorkspaceFlowSessionFactory` |

Losing it does **not** produce a clean empty system — it produces a Mongo
database full of references to files that no longer exist. **Mongo and the work
directory are one backup unit: snapshot and restore them together.**

`GLocalPersistentFolderDiscoveryServiceImpl` also *throws* if the directory does
not exist, which is why `dockers/gebo.ai.platform/Dockerfile` creates the whole
`/opt/gebo.ai` layout — the Jib-built microservice images cannot run a `mkdir` of
their own.

### `GEBO_HOME` — `/opt/gebo.ai/home`

The application's own home area. Currently a hard startup gate that is otherwise
only read back, but it is a declared persistent surface (`README.md`) and is
mounted everywhere so it stays one.

---

## 2. The other persistent paths

| Path | What | Lose it and… |
|---|---|---|
| `/opt/gebo.ai/logs` | `security-log.jsonl` — the append-only **GDPR Art. 32 / NIS2 Art. 21 audit trail** — plus `gc.log` | the compliance evidence is gone, and it is gone *silently* |
| `/opt/gebo.ai/shares` | host content the filesystem handler **ingests** | nothing of Gebo.ai's own; mount read-only (no code path writes here) |
| `/opt/gebo.ai/config` | Spring's additional config location | — see the warning below |

> **`/opt/gebo.ai/config` is a MOUNT, never a volume.**
> It used to carry `VOLUME` in `dockers/gebo.ai/Dockerfile` and
> `dockers/easyinstall.gebo.ai/Dockerfile`. That is an upgrade hazard, not
> persistence, and it reproduces: Docker seeds an anonymous volume there from the
> image on first run, Compose carries that same volume across the container
> recreate an upgrade performs, and the container goes on serving the **first**
> image's `application.yml` however many times you upgrade. Bind your own
> directory over it, or take the baked default — which now tracks the image,
> because nothing shadows it.

Infrastructure, in every deployment:

| Service | Path | Rebuildable? |
|---|---|---|
| MongoDB | `/data/db` | **No** — users, LLM/KB config, chat history, the index of `work/` |
| Qdrant | `/qdrant/storage` | Only by re-embedding the whole corpus — which costs real money at the LLM provider |
| Neo4j | `/data` | Only by re-running GraphRAG extraction |
| OpenSearch | `/usr/share/opensearch/data` | Only by re-ingesting |
| RabbitMQ | `/var/lib/rabbitmq` | Durable queue/exchange/binding definitions, users, unacked persistent messages — losing it drops ingestion work still in flight |
| Prometheus / Grafana / Tempo | `/prometheus`, `/var/lib/grafana`, `/var/tempo` | History only; nothing functional |

---

## 3. Per deployment

### Monolith, any OS — `dockers/docker-compose-deploy/docker-compose.yml`

**Named volumes throughout** (project name `gebo-monolith`, so the real names are
`gebo-monolith_<key>`): `gebo-mongo`, `gebo-qdrant`, `gebo-neo4j-data`,
`gebo-neo4j-logs`, `gebo-os`, and the application's `gebo-work`, `gebo-home`,
`gebo-logs`, `gebo-shares`. No host tree to pre-create; Docker creates the
volumes on first `up`.

**There are no binds at all**, which is what makes this file self-contained:
downloading just `docker-compose.yml` into an empty directory is a complete
install. `/opt/gebo.ai/config` in particular is deliberately left unmounted —
the image ships the `application.yml` that wires gebo.ai to Mongo, Qdrant, Neo4j
and OpenSearch, and Compose silently *creates* a missing bind source, so a
`./config` that is not there becomes an empty directory mounted over the real
configuration.

The optional observability overlay,
`dockers/docker-compose-deploy/docker-compose.observability.yml`, adds `prometheus-data` /
`grafana-data` / `tempo-data` (history only, not part of the backup set) and the
read-only **config file** binds those services need (`./prometheus.yml`,
`./tempo-config.yaml`, `./otel-collector-config.yaml`,
`./grafana/provisioning`) — configuration, not data. Unlike the base file it
therefore has to be run from a checkout of the repository.

`gebo-shares` (the read-only ingest area, container `/opt/gebo.ai/shares`) is a
named volume so the image's `VOLUME` does not become anonymous; to expose real
host content to the filesystem handler, replace that one line with a bind, e.g.
`- /srv/company-shares:/opt/gebo.ai/shares:ro`.

The audit trail is the named volume `gebo-monolith_gebo-logs`; the Wazuh agent
compose (`deploy/wazuh/docker/docker-compose.wazuh-agent.yml`) mounts it as an
external volume — see `docs/wazuh-integration.md` for a host agent, which needs
a host bind instead.

**Why named volumes rather than host binds, on every OS.** A Windows bind mount
goes through a translation layer whose file-locking and fsync semantics MongoDB,
Neo4j and OpenSearch all dislike, and a host path is the one thing whose syntax
differs per operating system. Keeping the whole persistent surface in named
volumes is what lets a single compose file run unchanged everywhere.

**Migrating from the old Windows file.** This file supersedes
`dockers/gebo.ai/windows/docker-compose.yml`, which is still in the repository so
that existing links and bookmarks keep working, and still carries every fix the
maintained file has. It deliberately keeps its original project name and volume
keys, so anyone already running it can go on doing so; only the volume names
differ: its project name is `gebo-monolith-win`, and its infrastructure volume
keys are `mongo-data`, `qdrant-data`, `neo4j-data`, `neo4j-logs` and
`opensearch-data`.

Installations made with the former *Linux* file (project `gebo-monolith`,
`gebo-*` keys) carry over to the maintained file untouched — same project, same
keys, same volumes. Only if you want to move an old *Windows-file* installation
onto the maintained file do you have to copy the data across: stop the stack,
then for each pair, e.g.

```bash
docker volume create gebo-monolith_gebo-mongo
docker run --rm -v gebo-monolith-win_mongo-data:/from -v gebo-monolith_gebo-mongo:/to \
  alpine sh -c 'cd /from && cp -a . /to'
```

repeating for `qdrant-data`→`gebo-qdrant`, `neo4j-data`→`gebo-neo4j-data`,
`neo4j-logs`→`gebo-neo4j-logs`, `opensearch-data`→`gebo-os`. The application
volumes (`gebo-work`, `gebo-home`, `gebo-logs`, `gebo-shares`) keep their keys
and only change project prefix, so they need the same copy step.

### Microservices — `dockers/gebo.microservices/docker-compose.yml`

One `<svc>-home` / `<svc>-work` / `<svc>-logs` triple per backend, plus
`eureka-logs` and `gateway-logs` (the edge and the registry keep no durable state
of their own, but both write the audit trail).

**Each service gets its own work volume; they are deliberately not shared.**
`DocumentsCacheServiceImpl` writes `DOCUMENTSCACHE` files keyed by a Mongo entry
and deletes them on eviction, so a shared work directory would put every service
in a multi-writer race over the same files. Services exchange documents over the
content-handler seam (REST + RabbitMQ), never through a shared filesystem.

Layering `deploy/wazuh/docker/docker-compose.security-logs.override.yml` replaces
each `<svc>-logs` volume with a host bind at the *same* container path — Compose
merges volume lists by target, so the override still wins:

```bash
docker compose -f docker-compose.yml \
               -f ../../deploy/wazuh/docker/docker-compose.security-logs.override.yml \
               config | grep -A2 'target: /opt/gebo.ai/logs'
```

### All-in-one — `dockers/easyinstall.gebo.ai`

Bundles the databases, so *everything* is inside one container. Its `VOLUME` set
is declared at the **bottom** of the Dockerfile on purpose. The volumes used to
sit at the top, above the `mkdir`/`COPY` steps that populate `/opt/gebo.ai`:
BuildKit keeps those writes, but the classic builder mounts a scratch volume for
each `RUN` and discards them, so the image was one builder away from shipping an
empty layout. Declaring volumes last is portable and costs nothing.

`docker run geboai/easyinstall.gebo.ai` with no `-v` gives every one of those
paths an *anonymous* volume. For anything you intend to keep:

```bash
docker run -d -p 12999:12999 \
  -v gebo-work:/opt/gebo.ai/work   -v gebo-home:/opt/gebo.ai/home \
  -v gebo-logs:/var/log/gebo.ai    -v gebo-mongo:/data/db \
  -v gebo-qdrant:/var/lib/qdrant   -v gebo-neo4j:/var/lib/neo4j \
  -v gebo-opensearch:/opt/opensearch/data \
  geboai/easyinstall.gebo.ai
```

### Kubernetes — `deploy/helm/gebo-microservices`

Infrastructure uses `volumeClaimTemplates`, but the **backends still mount
`emptyDir` for `home` and `work`** (`templates/backends.yaml`), so a pod
reschedule loses the work directory. Converting those to PVCs is outside this
change; it needs `ReadWriteOnce` claims per service (never one shared `RWX`
claim — see the multi-writer note above).

---

## 4. Upgrading

Named volumes and host binds both survive this; nothing else does.

```bash
docker compose pull          # or rebuild: dockers/gebo.ai/create-image.sh
docker compose up -d         # recreates containers, keeps volumes
```

Never `docker compose down -v` on a live deployment — `-v` removes named volumes
too.

### 4a. Upgrading to the Java 25 images — they run as uid 10001, not root

From `geboai/platform:3.0` on, `geboai/gebo.ai` and every microservice image run
as the **non-root user `gebo`, uid/gid `10001`**, on a shell-less Java 25 runtime
(`dockers/gebo.ai.platform/Dockerfile`). Since `geboai/platform:3.1` that runtime
is a Docker Hardened Image, `dhi.io/eclipse-temurin:25-debian13`: the Eclipse
Temurin 25 JRE on a minimal Debian 13, rebuilt by Docker on every Temurin or
Debian security fix, plus fontconfig with the DejaVu fonts, `libgcc_s` (the
native libraries bundled in the app need it), `tini`, and the `ffmpeg` and
`espeak-ng` programs the models Gebo.ai runs itself call (jinfer: browser
recordings, WebP pictures, Kokoro speech). No shell, no apt, no coreutils. (`3.0` was a chiselled Ubuntu 24.04 with a jlinked Ubuntu OpenJDK 25.)
In the all-in-one
`geboai/easyinstall.gebo.ai`, supervisord still starts as root but runs the
Gebo.ai program as the same uid 10001. A *fresh* named volume is seeded from the
image already owned by 10001. Volumes created by an **older, root-running image
are root-owned**, and uid 10001 cannot write to them: the JVM would refuse to
start (`Error opening log file '/opt/gebo.ai/logs/gc.log': Permission denied`)
and the container would crash-loop.

**The images hand those volumes over themselves.** `geboai/gebo.ai`, the Pro and
Enterprise images and every microservice image start as root only to run
`/usr/local/bin/gebo-start` (from `geboai/platform`, source in
`dockers/gebo.ai.platform/gebo-start.c`). It re-owns each of
`/opt/gebo.ai/{home,work,logs}` whose top directory is not owned by 10001, with
its whole tree (symbolic links are not followed, filesystems mounted inside are
not entered), then switches to `10001:10001` and runs tini, which runs the JVM:
nothing after it runs as root. It checks only each top directory, so it walks the
data once, on the first start after the upgrade, and does nothing afterwards.
`shares`, `config` and Enterprise's `jdbc-drivers` are never touched. Started as
10001 (`user: "10001:10001"`, `--user`, Kubernetes `runAsUser`) it runs tini
straight away. If root cannot switch to 10001 because every capability was
dropped (`cap_drop: [ALL]`), it stops with a message instead of running the app
as root.

So an upgrade works with any compose file, old ones without the owner service
included, and with plain `docker run`:

| Deployment | What you do |
|---|---|
| Any compose file, including those from before 1.0.6.0 | Nothing. `gebo-start` re-owns the volumes on the first start. The shipped files also keep their one-shot `gebo-volumes-owner` service (`docker-compose-deploy`, `gebo.ai/windows`, and in `gebo.microservices` for all 59 `<svc>-home` / `<svc>-work` / `<svc>-logs` volumes), which does the same before the app starts. |
| `deploy/wazuh/docker/docker-compose.security-logs.override.yml` | Nothing: its `<svc>-logs` host binds are mounted on `/opt/gebo.ai/logs`, so `gebo-start` hands them to 10001, including a directory Docker created root-owned by itself. |
| `geboai/easyinstall.gebo.ai` | Nothing. `container-start.sh` does the same for `/opt/gebo.ai/{home,work,logs}` and `/var/log/gebo.ai` before it starts supervisord. |
| `geboai/gebo.ai` with plain `docker run` | Nothing. |
| Host **bind** mounts for work/home/logs | Nothing: re-owned on the first start, as `sudo chown -R 10001:10001 <host dir>` would. Where root in the container cannot change owners on the host (rootless Docker without a subuid range, NFS with `root_squash`), `gebo-start` says so in the log: run that `chown` on the host yourself. |
| Containers started as 10001 | `gebo-start` re-owns nothing then: hand old volumes over once, with the container stopped, `docker run --rm -v <volume>:/v alpine chown -R 10001:10001 /v` for the work, home and logs volumes. |
| Every capability dropped (`cap_drop: [ALL]`) | Started as root, the container stops (`gebo-start: cannot switch to uid 10001`). Start it as `user: "10001:10001"` and hand old volumes over once, as in the row above; or keep the `CHOWN`, `SETUID` and `SETGID` capabilities (`cap_add`). |
| `/opt/gebo.ai/shares` | Never re-owned; the app only reads it. uid 10001 needs read access (`o+rX`). Windows paths on Docker Desktop, CIFS/SMB mounts (default `file_mode`/`dir_mode` 0755) and NTFS volumes (ntfs3 default umask) are readable as they are. |
| Kubernetes (`deploy/helm/gebo-microservices`) | Nothing. The chart runs every Gebo pod as uid 10001 with `fsGroup: 10001` (`podSecurityContext` / `containerSecurityContext` in `values.yaml`). A pod spec of your own that sets `runAsNonRoot: true` must also set `runAsUser: 10001`: the images declare user 0. |

**File names on Windows / SMB / NTFS shares.** The images run with a UTF-8 locale
(`LANG=C.UTF-8` in the Java 25 base, `en_US.UTF-8` in easyinstall). The JVM
derives its file-name encoding (`sun.jnu.encoding`) from the locale *only*;
`-Dsun.jnu.encoding=UTF-8` is ignored by the JDK. A Java image without a UTF-8
locale — the stock `ubuntu/jre` rocks included — fails on the first accented,
CJK or emoji name with `InvalidPathException`. The check lives in
`dockers/tests/unicode-filesystems/`: it runs an image against real ext4, NTFS
(kernel `ntfs3`) and SMB/CIFS mounts of the same Unicode fixture.

**No shell in `geboai/gebo.ai`.** `docker exec … bash` no longer works, by design.
`docker exec` runs as the image's user, root, unless told otherwise: pass
`-u 10001:10001`, so that anything it writes in the volumes stays the app's (a
`java` started as root would rotate `gc.log` into a root-owned file).
What to use instead:

```bash
# JVM diagnostics. The runtime has no jcmd: run it from any JDK 25 image in the
# JVM's PID namespace, as the same uid. It reaches the JVM through /proc, so nothing
# else is shared, and the app's JAVA_TOOL_OPTIONS (its -Xlog:gc flag) stay out of
# the tool's own JVM.
docker run --rm --pid container:<container> --user 10001:10001 eclipse-temurin:25-jdk jcmd -l
docker run --rm --pid container:<container> --user 10001:10001 eclipse-temurin:25-jdk jcmd 7 Thread.print   # 7 = PID from jcmd -l
# a thread dump with no tool at all: tini hands the signal to the JVM, the dump goes to docker logs
docker kill --signal=QUIT <container>
# files: docker cp works without anything in the image (a tar stream on stdout)
docker cp <container>:/opt/gebo.ai/logs - | tar -tvf -
# a full toolbox next to the running container (same PID namespace and volumes)
docker run --rm -it --pid container:<container> --volumes-from <container> ubuntu:24.04 bash
```

The microservice images (Jib, `gebo.microservices.apps.parent`) build on the same
`geboai/platform:3.1` and start through the same `tini`. Their app root
`/opt/gebo.ai` is root-owned (Jib's layers own it), and only `home`, `work`,
`logs` and `shares` belong to 10001. The services write nothing else there;
`docker diff` on a running cluster shows writes only under `/tmp` and the volumes.

## 5. Migrating off anonymous volumes

The microservices compose used to give `/opt/gebo.ai/{home,work}` anonymous
volumes, and `dockers/mongodb` / `dockers/mongo-development-config` gave Mongo no
volume at all. Existing data is **orphaned, not deleted** — do this *before* the
first `up` with the new files.

Find the old anonymous volume for a container:

```bash
docker inspect <container> \
  --format '{{range .Mounts}}{{.Destination}} {{.Name}}{{"\n"}}{{end}}'
```

Copy it into the new named volume (`docker volume ls` shows the real,
project-prefixed names):

```bash
docker run --rm \
  -v <old-anonymous-volume-id>:/from \
  -v gebo-microservices_uploads-work:/to \
  alpine sh -c 'cp -a /from/. /to/'
```

For a Mongo container that had no volume at all, the data is in the container
layer:

```bash
docker cp <old-container>:/data/db ./mongo-db-backup
docker compose up -d && docker compose stop mongo
docker run --rm -v <project>_mongo-data:/data/db -v "$PWD/mongo-db-backup:/backup" \
  alpine sh -c 'cp -a /backup/. /data/db/'
docker compose start mongo
```

## 6. Backing up

Stop the stack first — a hot copy of a running WiredTiger or Lucene data
directory is not a consistent backup.

```bash
docker compose stop
for v in mongo-data uploads-work brain-work heimdall-work; do
  docker run --rm -v gebo-microservices_$v:/data -v "$PWD:/backup" \
    alpine tar czf /backup/$v.tgz -C /data .
done
docker compose start
```

**Mongo and every `*-work` volume must be captured in the same stop window** —
Mongo holds the index of the files inside them.
