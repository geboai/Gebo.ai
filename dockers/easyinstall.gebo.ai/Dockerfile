# ---- Base
FROM ubuntu:24.04
#RUN sudo apt install language-pack-en
#RUN sudo apt install language-pack-it
#RUN sudo apt install language-pack-fr
#RUN sudo apt install language-pack-es
#RUN sudo apt install language-pack-ja
RUN apt-get update && apt-get install -y locales && rm -rf /var/lib/apt/lists/* \
	&& localedef -i en_US -c -f UTF-8 -A /usr/share/locale/locale.alias en_US.UTF-8
RUN locale-gen en_US.UTF-8
RUN update-locale LANG=en_US.UTF-8
LABEL mantainer=paolo.zavalloni@gebo.ai
LABEL org.opencontainers.image.authors="paolo.zavalloni@gebo.ai"
LABEL org.opencontainers.image.title="Gebo.ai"
LABEL org.opencontainers.image.version="1.0.7.0-SNAPSHOT"
LABEL org.opencontainers.image.description="Gebo.ai enterprise rag & agents/chatbot platform"
LABEL org.opencontainers.image.vendor="Gebo.ai"
LABEL org.opencontainers.image.source="https://github.com/geboai/Gebo.ai"
LABEL org.opencontainers.image.licenses="MPL-2.0,https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/"
LABEL org.opencontainers.image.sbom="/opt/gebo.ai/sbom.cdx.json"


# NOTE: no VOLUME here. Every VOLUME of this image is declared at the BOTTOM of
# the file, after the last build step that writes below one of those paths. The
# volumes used to sit here, above the mkdir/COPY steps that populate
# /opt/gebo.ai - BuildKit tolerates that, but the classic builder (and some other
# OCI builders) discard writes to an already-declared volume path, so the layout
# was one builder away from shipping empty. Declaring them last is portable.
# The Gebo.ai application runs as the non-root user gebo (uid 10001, the same uid
# as the geboai/platform images, so volumes move between the two unchanged).
# supervisord itself stays root - it has to start mongod and drop privileges for
# neo4j/opensearch/gebo.ai - and container-start.sh re-owns volumes created by
# older, root-running images before it hands over to supervisord.
ENV  GEBO_WORK_DIRECTORY="/opt/gebo.ai/work"
ENV  GEBO_HOME="/opt/gebo.ai/home"



ENV DEBIAN_FRONTEND=noninteractive \
    MONGO_DATA=/data/db \
    QDRANT_DIR=/var/lib/qdrant \
    QDRANT_CONFIG=/etc/qdrant/config.yaml \
    OPENSEARCH_HOME=/opt/opensearch \
    OPENSEARCH_DATA=/opt/opensearch/data

# Pinned to the 8.2 line on purpose, NOT 8.0 or 8.3.
# MongoDB 8.0+ is incompatible with Linux kernel 6.19 and newer (TCMalloc
# violates the upstream rseq ABI - SERVER-121912). 8.0.30 and 8.3.9 refuse to
# start on those kernels rather than segfault later, and Ubuntu 24.04 LTS ships
# kernel 7.0 in its HWE line, so that is a mainstream host. 8.2.x is the newest
# line that still starts there; supervisord also sets GLIBC_TUNABLES for mongod.
# REVERT TO 8.0/8.3 once MongoDB ships the TCMalloc fix.
ARG MONGO_MAJOR=8.2
# MongoDB publishes signing keys only for its LTS series (7.0, 8.0); there is no
# server-8.2.asc. The 8.0 key signs the 8.2 repo too - verified against its
# InRelease - so the key series and the repo series differ on purpose.
ARG MONGO_PGP_SERIES=8.0
ARG QDRANT_VERSION=1.15.3
ARG OPENSEARCH_VERSION=2.18.0
ARG TARGETARCH

RUN apt-get update && apt-get install -y  \
      ca-certificates curl gnupg lsb-release supervisor tini \
    && rm -rf /var/lib/apt/lists/*

RUN    curl -fsSL https://www.mongodb.org/static/pgp/server-${MONGO_PGP_SERIES}.asc | \
	   gpg -o /usr/share/keyrings/mongodb-server-${MONGO_MAJOR}.gpg \
	   --dearmor 
RUN echo  "deb [ arch=amd64,arm64 signed-by=/usr/share/keyrings/mongodb-server-${MONGO_MAJOR}.gpg ] https://repo.mongodb.org/apt/ubuntu noble/mongodb-org/${MONGO_MAJOR} multiverse" |  tee /etc/apt/sources.list.d/mongodb-org-${MONGO_MAJOR}.list 
	
RUN apt-get update 
RUN apt-get install -y  mongodb-org 
RUN rm -rf /var/lib/apt/lists/* 
RUN mkdir -p ${MONGO_DATA} /var/log/mongodb 
#RUN chown -R mongodb:mongodb ${MONGO_DATA} /var/log/mongodb
COPY mongod.conf /etc/mongod.conf                 
COPY mongo-init.sh /bin/mongo-init.sh   

# Qdrant upstream only publishes an amd64 .deb; arm64 ships as a musl tarball
# containing a single `qdrant` binary, so install that straight to /usr/bin.
RUN set -eux; \
    case "$TARGETARCH" in \
      amd64) \
        curl -L -o /tmp/qdrant.deb "https://github.com/qdrant/qdrant/releases/download/v${QDRANT_VERSION}/qdrant_${QDRANT_VERSION}-1_amd64.deb"; \
        apt-get update; \
        apt-get install -y /tmp/qdrant.deb; \
        rm -f /tmp/qdrant.deb; \
        ;; \
      arm64) \
        curl -L -o /tmp/qdrant.tar.gz "https://github.com/qdrant/qdrant/releases/download/v${QDRANT_VERSION}/qdrant-aarch64-unknown-linux-musl.tar.gz"; \
        tar -xzf /tmp/qdrant.tar.gz -C /usr/bin; \
        chmod +x /usr/bin/qdrant; \
        rm -f /tmp/qdrant.tar.gz; \
        ;; \
      *) echo "Unsupported TARGETARCH: $TARGETARCH" >&2; exit 1 ;; \
    esac
RUN rm -rf /var/lib/apt/lists/* && mkdir -p ${QDRANT_DIR} /var/log/qdrant
RUN mkdir -p /etc/qdrant
COPY qdrant-config.yaml ${QDRANT_CONFIG}

# ======= Neo4j ENV =======
ENV NEO4J_HOME=/var/lib/neo4j \
    NEO4J_CONF=/etc/neo4j \
    NEO4J_LOGS=/var/log/neo4j \
    NEO4J_PASSWORD=neo4jmaster
RUN curl -fsSL https://debian.neo4j.com/neotechnology.gpg.key | gpg --dearmor -o /usr/share/keyrings/neo4j.gpg && \
	    echo "deb [signed-by=/usr/share/keyrings/neo4j.gpg] https://debian.neo4j.com stable 5" > /etc/apt/sources.list.d/neo4j.list && \
	    apt-get update && apt-get install -y --no-install-recommends neo4j && \
	    rm -rf /var/lib/apt/lists/*

	# Configurazione minima Neo4j (bind su 0.0.0.0)
RUN mkdir -p ${NEO4J_CONF} ${NEO4J_HOME} ${NEO4J_LOGS} \
    && chown -R neo4j:neo4j ${NEO4J_HOME} ${NEO4J_LOGS}
COPY neo4j.conf /etc/neo4j/neo4j.conf
COPY neo4j-entry.sh /bin/neo4j-entry.sh
# The Debian package pre-creates the Neo4j auth store with the default password
# ("neo4j") that requires a change on first login. Remove it at build time so it
# is NOT copied into fresh volumes; neo4j-entry.sh then sets the custom password
# at runtime with --require-password-change=false.
RUN rm -rf ${NEO4J_HOME}/data/dbms \
    && chown -R neo4j:neo4j ${NEO4J_HOME}/data

# ======= OpenSearch =======
# OpenSearch cannot run as root: create a dedicated user.
RUN useradd --system --shell /usr/sbin/nologin --home-dir ${OPENSEARCH_HOME} opensearch
RUN mkdir -p /var/log/opensearch
# Multiplatform: OpenSearch uses x64 for amd64 and arm64 for arm64.
RUN OS_ARCH=$(case "$TARGETARCH" in amd64) echo "x64" ;; arm64) echo "arm64" ;; *) echo "x64" ;; esac) \
    && curl -L -o /tmp/opensearch.tar.gz \
        "https://artifacts.opensearch.org/releases/bundle/opensearch/${OPENSEARCH_VERSION}/opensearch-${OPENSEARCH_VERSION}-linux-${OS_ARCH}.tar.gz" \
    && tar -xzf /tmp/opensearch.tar.gz -C /opt \
    && rm /tmp/opensearch.tar.gz \
    && ln -sfn /opt/opensearch-${OPENSEARCH_VERSION} ${OPENSEARCH_HOME} \
    && mkdir -p ${OPENSEARCH_HOME}/data ${OPENSEARCH_HOME}/logs \
    && chown -R opensearch:opensearch /opt/opensearch-${OPENSEARCH_VERSION} /var/log/opensearch
COPY opensearch.yml /opt/opensearch-${OPENSEARCH_VERSION}/config/opensearch.yml

COPY supervisord.conf /etc/supervisor/supervisord.conf

# ======= Java runtime for Gebo.ai =======
# Ubuntu's own OpenJDK 25 (LTS), kept current through the Ubuntu archive, so a
# rebuild picks up JDK security updates. It replaces the Oracle JDK tarball, which was pinned to a
# 21.0.x update and went stale between bumps.
# Neo4j keeps the OpenJDK 21 its package pulled in above: Neo4j 5.x supports
# Java 17/21 only, and neo4j-entry.sh pins its JAVA_HOME to 21. /usr/bin/java
# (update-alternatives) resolves to 25, the highest priority.
RUN apt-get update \
 && apt-get install -y --no-install-recommends openjdk-25-jre-headless \
 && rm -rf /var/lib/apt/lists/* \
 && mkdir -p /opt/java \
 && ln -sfn "/usr/lib/jvm/java-25-openjdk-${TARGETARCH}" /opt/java/openjdk \
 && /opt/java/openjdk/bin/java -version
ENV JAVA_HOME=/opt/java/openjdk
ENV PATH=$JAVA_HOME/bin:$PATH
# ======= Programs of the models Gebo.ai runs itself (jinfer) =======
# The same two geboai/platform:3.1 carries. ffmpeg decodes what the JVM cannot:
# the recordings browsers make (webm, ogg, mp4) for speech recognition, WebP
# pictures, video frames. espeak-ng is the phonemizer of Kokoro speech models,
# which refuse to load without it (Inflect uses it only without its lexicon).
RUN apt-get update \
 && apt-get install -y --no-install-recommends ffmpeg espeak-ng \
 && rm -rf /var/lib/apt/lists/* \
 && ffmpeg -hide_banner -version | head -1 \
 && espeak-ng --version
ENV JAVA_EXTRA_SECURITY_DIR=/opt/
ENV LANG=en_US.UTF-8
ENV LC_ALL=en_US.UTF-8
RUN useradd --uid 10001 --user-group --create-home --home-dir /home/gebo --shell /usr/sbin/nologin gebo \
 && mkdir -p /opt/gebo.ai/home /opt/gebo.ai/config /opt/gebo.ai/work /opt/gebo.ai/logs /opt/gebo.ai/shares /var/log/gebo.ai \
 && chown gebo:gebo /opt/gebo.ai/home /opt/gebo.ai/work /opt/gebo.ai/logs /opt/gebo.ai/shares /var/log/gebo.ai
COPY gebo.ai.app-1.0.7.0-SNAPSHOT-bootable.jar /opt/gebo.ai
COPY application.cdx.json  /opt/gebo.ai/sbom.cdx.json
COPY config/application.yml /opt/gebo.ai/config
# Same flags as dockers/gebo.ai/Dockerfile (supervisord.conf sets them again for
# the gebo.ai program). No -XX:+AggressiveHeap (swaps G1 for the throughput
# collector and sizes the heap off the HOST memory - in an image that also runs
# four databases), no deprecated -XX:+PrintGCDetails, no -Dsun.jnu.encoding (the
# JDK ignores it: file-name encoding comes from LANG/LC_ALL=en_US.UTF-8 above).
ENV  JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8 --add-opens=java.base/java.nio.charset=ALL-UNNAMED --add-modules=jdk.incubator.vector --enable-native-access=ALL-UNNAMED -Xms2g -Xmx4g -XX:MaxMetaspaceSize=512m -Xlog:gc:file=/opt/gebo.ai/logs/gc.log:time,uptime:filecount=5,filesize=20M"
ENV  GEBO_WORK_DIRECTORY="/opt/gebo.ai/work"
ENV  GEBO_HOME="/opt/gebo.ai/home"
COPY gebo.ai.sh /bin/gebo.ai.sh
COPY container-start.sh /bin/container-start.sh  
RUN set -eux; \
    sed -i 's/\r$//' /bin/container-start.sh /bin/mongo-init.sh /bin/neo4j-entry.sh /bin/gebo.ai.sh
	
RUN chmod a+x /bin/mongo-init.sh /bin/container-start.sh  /bin/neo4j-entry.sh /bin/gebo.ai.sh


# ===========================================================================
# THE PERSISTENT SURFACE OF THE ALL-IN-ONE IMAGE
#
# Declared here, at the very bottom, on purpose. BuildKit keeps writes made to a
# path that is already a declared volume, but the classic builder mounts a
# scratch volume for each RUN and throws them away - so a VOLUME above the
# mkdir/COPY steps that populate /opt/gebo.ai makes the image builder-dependent
# for no gain. Last is portable.
#
# This image bundles the databases, so EVERYTHING the deployment owns lives
# inside it. All of the following must be mounted onto named volumes or host
# paths to survive an update/upgrade - see dockers/PERSISTENCE.md:
#
#   Application
#     /opt/gebo.ai/work    GEBO_WORK_DIRECTORY - DURABLE user data: chat
#                          SESSIONS_AREA, per-endpoint content mirrors, the
#                          document cache, uploads, Google Workspace OAuth
#                          tokens. Mongo only INDEXES it; the bytes live here.
#     /opt/gebo.ai/home    GEBO_HOME
#     /opt/gebo.ai/shares  host filesystem shares for the filesystem handler
#     /opt/gebo.ai/logs    gc.log (see -Xlog:gc above)
#     /var/log/gebo.ai     supervisord's stdout/stderr for the app, and the
#                          security-log.jsonl audit trail
#   Bundled infrastructure (paths taken from the configs COPY'd above)
#     /data/db             MongoDB   (mongod.conf / supervisord --dbpath)
#     /var/lib/qdrant      Qdrant    (qdrant-config.yaml -> storage.path)
#     /var/lib/neo4j       Neo4j     (neo4j.conf -> server.directories.data
#                                     = /var/lib/neo4j/data)
#     /var/log/neo4j       Neo4j     (neo4j.conf -> server.directories.logs)
#     /opt/opensearch/data OpenSearch (opensearch.yml -> path.data)
#
# /opt/gebo.ai/config is deliberately NOT a volume: it is a MOUNT. This one is
# not theoretical - it was reproduced: Docker seeds an anonymous volume there
# from the image on first run, Compose carries that volume across the recreate an
# upgrade performs, and the container keeps serving the FIRST image's
# application.yml no matter how many times you upgrade. Leaving config out of the
# volume set is what lets a new image's defaults actually take effect.
#
# `docker run geboai/easyinstall.gebo.ai` with no -v gives every one of these an
# ANONYMOUS volume, and an anonymous volume does not survive `docker rm` /
# `docker compose down`. For anything you care about, name them.
# ===========================================================================
VOLUME ["/opt/gebo.ai/home", \
        "/opt/gebo.ai/work", \
        "/opt/gebo.ai/logs", \
        "/opt/gebo.ai/shares", \
        "/var/log/gebo.ai", \
        "/data/db", \
        "/var/lib/qdrant", \
        "/var/lib/neo4j", \
        "/var/log/neo4j", \
        "/opt/opensearch/data"]
EXPOSE 27017 6333 7474 7687 9200 9600 12999


ENTRYPOINT ["/usr/bin/tini","--"]  
CMD ["/bin/container-start.sh"]
