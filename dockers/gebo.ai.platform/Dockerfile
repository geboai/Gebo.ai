# syntax=docker/dockerfile:1
# ===========================================================================
# geboai/platform:3.1 - hardened Java 25 (LTS) runtime base
#
# The base of geboai/gebo.ai and of every Jib microservice image
# (gebo.microservices.apps.parent, `docker` profile).
#
# Built on Docker Hardened Images (DHI, Apache 2.0, definitions at
# github.com/docker-hardened-images/catalog): dhi.io/eclipse-temurin:25-debian13,
# the Eclipse Temurin 25 JRE on a minimal Debian 13 (trixie), signed, with SBOM
# and provenance, rebuilt by Docker on every Temurin or Debian security fix.
# It has no shell, no package manager and no coreutils. Pulling from dhi.io
# needs `docker login dhi.io` (any Docker Hub account).
#
# What the DHI runtime already gives, and Gebo.ai needs:
#   * a compiled UTF-8 locale (C.utf8, plus en_US.UTF-8 in locale-archive). The
#     JVM takes the encoding of FILE NAMES (sun.jnu.encoding) from the locale
#     only - -Dsun.jnu.encoding=UTF-8 is ignored - and without a UTF-8 one every
#     non-ASCII name (an accented Italian document on a Windows SMB share or an
#     NTFS volume, Japanese, emoji) throws InvalidPathException. Verified on
#     ext4, ntfs3 and CIFS mounts by dockers/tests/unicode-filesystems/run.sh.
#   * glibc, libstdc++, zlib, CA certificates, tzdata, and the Temurin JRE with
#     jdk.incubator.vector (Lucene) and jdk.management.agent (JMX).
#   * the JRE's own libjpeg and lcms, built into libjavajpeg.so and liblcms.so.
#     3.0's Ubuntu OpenJDK linked the system libjpeg.so.8 and liblcms2.so.2,
#     which its chiselled image lacked: JPEG and ICC-profiled pictures failed to
#     decode (UnsatisfiedLinkError), so PDFBox could not render scanned pages.
#
# What this file adds, from the DHI Debian repository (dhi.io/deb, the packages
# DHI builds itself, at the versions its dev image resolves):
#   libgcc-s1   the DHI runtime leaves libgcc_s.so.1 out although its own
#               libstdc++6 depends on it. Every C++ native library in the app
#               needs it: onnxruntime (local embeddings), DJL tokenizers,
#               conscrypt, netty-tcnative (gRPC). Without it they fail to load.
#   tini        PID 1 for the derived images: forwards SIGTERM to the JVM and
#               reaps orphans (the app spawns stdio MCP servers).
#   fontconfig  (libfontconfig1, fontconfig-config + libfreetype6, libexpat1,
#               libpng16-16t64, libbrotli1, libbz2-1.0) and the DejaVu fonts.
#               Temurin bundles FreeType and HarfBuzz but finds fonts through
#               fontconfig only. Without it Java's font calls (text measuring,
#               rendering) throw "Fontconfig head is null", and Apache POI,
#               which catches that, silently sizes columns and shapes wrong in
#               the office documents the app generates.
#   ffmpeg      (MEDIA_PACKAGES, with every library it links, resolved by apt)
#               for the models Gebo.ai runs itself (jinfer), which call it as
#               a program: speech recognition of what browsers record (webm,
#               ogg, mp4; the JVM alone reads only WAV, AIFF and AU), pictures
#               beyond PNG, JPEG, GIF, BMP and TIFF (WebP) and video frames.
#               Debian's ffmpeg is the full build: about 220 packages and
#               460 MB, the Mesa/LLVM stack its device and filter libraries
#               link included.
#   espeak-ng   (MEDIA_PACKAGES) the phonemizer of jinfer's speech synthesis:
#               Kokoro refuses to load without it, Inflect needs it only when
#               its lexicon is missing. About 20 packages and 40 MB.
#   gebo-start  (/usr/local/bin, built here from gebo-start.c, static) the
#               first program of the app images, which start as root to use
#               it: it hands home, work and logs volumes left root-owned by the
#               root images (up to 2.5) to uid 10001, then drops to 10001 and
#               runs tini. A container started as 10001 (Kubernetes runAsUser,
#               --user) skips straight to the program.
# Each package is unpacked with its dpkg metadata (status, status.d, info/*.list,
# md5sums) in the same layout DHI uses, so vulnerability scanners and SBOM tools
# see them next to the DHI ones (verified with Trivy). Their maintainer scripts
# do not run: the only ones these programs need are the alternatives of BLAS and
# LAPACK (libblas.so.3, liblapack.so.3, linked by ffmpeg's filters), replayed
# into the image; the rest refresh caches (ldconfig, fonts, MIME, pixbuf, glib
# schemas) a program started headless does without.
#
# Not in this runtime: jcmd (the Temurin JRE has no jdk.jcmd/jdk.attach). Run it
# from any JDK 25 image joining the JVM's PID namespace as the same uid 10001
# (dockers/PERSISTENCE.md, "No shell"):
#   docker run --rm --pid container:<c> --user 10001:10001 eclipse-temurin:25-jdk jcmd -l
# A thread dump needs no tool at all: `docker kill --signal=QUIT <c>` (tini
# forwards it, the dump goes to docker logs).
#
# The runtime contract that derived images rely on: JAVA_HOME, `java` on PATH,
# /usr/bin/tini, /usr/local/bin/gebo-start, LANG=C.UTF-8, uid 10001 and the
# /opt/gebo.ai layout.
# JAVA_HOME is DHI's /usr/lib/jvm/temurin-25 (3.0 had /opt/java/openjdk).
# ===========================================================================
ARG DHI_RUNTIME=dhi.io/eclipse-temurin:25-debian13
ARG DHI_DEV=dhi.io/eclipse-temurin:25-jdk-debian13-dev

FROM ${DHI_RUNTIME} AS runtime

FROM ${DHI_DEV} AS builder
ARG GEBO_UID=10001
ARG EXTRA_PACKAGES="libgcc-s1 tini libfontconfig1 fontconfig-config libfreetype6 libexpat1 libpng16-16t64 libbrotli1 libbz2-1.0 fonts-dejavu-core fonts-dejavu-mono"
# The programs jinfer runs; empty builds the base without them.
ARG MEDIA_PACKAGES="ffmpeg espeak-ng"
# What the DHI runtime leaves out on purpose although its own packages declare
# it (ca-certificates -> openssl, locales -> debconf, libstdc++6 -> gcc-14-base):
# taken as present, so apt can resolve against the runtime's dpkg database.
ARG RUNTIME_OMITS="openssl debconf gcc-14-base"
ENV DEBIAN_FRONTEND=noninteractive

# The runtime's own users and dpkg database, to extend rather than replace.
COPY --from=runtime /etc/passwd /etc/group /tmp/runtime/etc/
COPY --from=runtime /var/lib/dpkg/status /tmp/runtime/dpkg/status
COPY --from=runtime /var/lib/dpkg/status.d/ /tmp/runtime/dpkg/status.d/

# The added packages: unpacked, not installed (no maintainer scripts run but the
# alternatives, see above), with the dpkg records scanners read. EXTRA_PACKAGES
# is the exact list; MEDIA_PACKAGES are resolved with their dependencies by
# simulating their install on the runtime's own dpkg database (status plus the
# one-record-per-package status.d DHI keeps), so only what the runtime lacks is
# added.
RUN set -eux; \
    apt-get update; \
    mkdir -p /tmp/debs /rootfs/var/lib/dpkg/status.d /rootfs/var/lib/dpkg/info; \
    cp /tmp/runtime/dpkg/status /rootfs/var/lib/dpkg/status; \
    : > /tmp/media; \
    if [ -n "${MEDIA_PACKAGES}" ]; then \
      { cat /tmp/runtime/dpkg/status; for f in /tmp/runtime/dpkg/status.d/*; do echo; cat "$f"; done; } \
        | awk 'BEGIN { RS = ""; ORS = "\n\n" } /Package:/ { gsub(/\nStatus:[^\n]*/, ""); sub(/Package: [^\n]*/, "&\nStatus: install ok installed"); print }' \
        > /tmp/runtime.status; \
      for p in ${RUNTIME_OMITS} ${EXTRA_PACKAGES}; do \
        apt-cache show --no-all-versions "$p" | awk 'BEGIN { RS = "" } NR == 1' \
          | grep -E '^(Package|Version|Architecture|Multi-Arch|Provides):'; \
        printf 'Status: install ok installed\n\n'; \
      done >> /tmp/runtime.status; \
      apt-get -s -o Dir::State::status=/tmp/runtime.status install --no-install-recommends ${MEDIA_PACKAGES} \
        > /tmp/simulation || { cat /tmp/simulation >&2; exit 1; }; \
      awk '$1 == "Inst" && $3 !~ /^\[/ { print $2 }' /tmp/simulation | sort > /tmp/media; \
      echo "MEDIA_PACKAGES add $(wc -l < /tmp/media) packages"; \
    fi; \
    cd /tmp/debs; \
    apt-get download ${EXTRA_PACKAGES} $(cat /tmp/media); \
    : > /tmp/alternatives; \
    for deb in *.deb; do \
      pkg="$(dpkg-deb -f "$deb" Package)"; \
      if [ -e "/tmp/runtime/dpkg/status.d/$pkg" ]; then \
        echo "$pkg is already in the DHI runtime: drop it from EXTRA_PACKAGES" >&2; exit 1; \
      fi; \
      dpkg-deb -x "$deb" /rootfs; \
      dpkg-deb -f "$deb" | sed '/^Package:/a Status: install ok installed' \
        > "/rootfs/var/lib/dpkg/status.d/$pkg"; \
      { echo; cat "/rootfs/var/lib/dpkg/status.d/$pkg"; } >> /rootfs/var/lib/dpkg/status; \
      dpkg-deb --fsys-tarfile "$deb" | tar -t | sed -e 's#^\./#/#' -e '\#^/$#d' \
        > "/rootfs/var/lib/dpkg/info/$pkg.list"; \
      dpkg-deb --ctrl-tarfile "$deb" | tar -xO ./md5sums \
        > "/rootfs/var/lib/dpkg/info/$pkg.md5sums" 2>/dev/null || true; \
      { dpkg-deb --ctrl-tarfile "$deb" | tar -xO ./postinst 2>/dev/null || true; } \
        | awk '{ if (sub(/\\$/, "")) { line = line $0 " "; next } print line $0; line = "" }' \
        | sed -n 's/^[[:space:]]*update-alternatives --install /--install /p' >> /tmp/alternatives; \
    done; \
    mkdir -p /rootfs/etc/alternatives /rootfs/var/lib/dpkg/alternatives; \
    while read -r alternative; do \
      eval "update-alternatives --root /rootfs ${alternative}"; \
    done < /tmp/alternatives; \
    ls /rootfs/var/lib/dpkg/status.d

# The non-root user and the Gebo.ai layout.
RUN set -eux; \
    mkdir -p /rootfs/etc; \
    cp /tmp/runtime/etc/passwd /tmp/runtime/etc/group /rootfs/etc/; \
    echo "gebo:x:${GEBO_UID}:${GEBO_UID}:Gebo.ai:/home/gebo:/usr/sbin/nologin" >> /rootfs/etc/passwd; \
    echo "gebo:x:${GEBO_UID}:" >> /rootfs/etc/group; \
    # ---------------------------------------------------------------------
    # The Gebo.ai runtime layout, created HERE so every image built on this base
    # already has it - and owned by uid 10001 so the app can write to it. The
    # microservice images (Jib) only SET GEBO_HOME / GEBO_WORK_DIRECTORY - Jib
    # cannot run a mkdir - so without this the work directory would not exist,
    # and GLocalPersistentFolderDiscoveryServiceImpl throws ("The configurated
    # work directory ... does not exists or is not a directory") the first time
    # any content endpoint is materialized. A fresh named volume mounted on one
    # of these paths is seeded from the image, ownership included.
    #
    #   home    GEBO_HOME            - the application's own home area
    #   work    GEBO_WORK_DIRECTORY  - DURABLE user data: chat SESSIONS_AREA,
    #                                  per-endpoint content mirrors, the document
    #                                  cache, uploads, Google Workspace OAuth
    #                                  tokens. Mongo only INDEXES it; the bytes
    #                                  live here, so losing it leaves dangling
    #                                  references.
    #   config  Spring's additional config location - mounted by the deployment,
    #           deliberately NOT a volume anywhere (a stale volume would mask the
    #           application.yml shipped by a newer image on upgrade). Root-owned:
    #           the app only reads it.
    #   logs    security-log.jsonl, the append-only GDPR Art.32 / NIS2 Art.21
    #           audit trail (logback's ${GEBO_LOG_BASE:-logs} under WORKDIR
    #           /opt/gebo.ai), plus gc.log
    #   shares  host filesystem shares exposed to the filesystem content handler
    #           (read-only mounts in every shipped compose file)
    #
    # No VOLUME is declared here on purpose: a base image should describe the
    # layout, not impose an anonymous volume on every derived image. The concrete
    # images (dockers/gebo.ai, dockers/easyinstall.gebo.ai) and the Jib `docker`
    # profile declare their own. See dockers/PERSISTENCE.md.
    # ---------------------------------------------------------------------
    mkdir -p /rootfs/home/gebo \
             /rootfs/opt/gebo.ai/home \
             /rootfs/opt/gebo.ai/work \
             /rootfs/opt/gebo.ai/config \
             /rootfs/opt/gebo.ai/logs \
             /rootfs/opt/gebo.ai/shares; \
    chown "${GEBO_UID}:${GEBO_UID}" /rootfs/home/gebo /rootfs/opt/gebo.ai \
          /rootfs/opt/gebo.ai/home /rootfs/opt/gebo.ai/work \
          /rootfs/opt/gebo.ai/logs /rootfs/opt/gebo.ai/shares

# gebo-start, static: the runtime has no compiler, and its C library may lag the
# one of this stage.
COPY gebo-start.c /tmp/gebo-start.c
RUN set -eux; \
    apt-get update; \
    apt-get install -y --no-install-recommends gcc libc6-dev; \
    mkdir -p /rootfs/usr/local/bin; \
    gcc -O2 -Wall -Wextra -Werror -static -o /rootfs/usr/local/bin/gebo-start /tmp/gebo-start.c; \
    strip /rootfs/usr/local/bin/gebo-start

FROM runtime
COPY --from=builder /rootfs/ /
LABEL org.opencontainers.image.title="Gebo.ai platform" \
      org.opencontainers.image.version="3.1" \
      org.opencontainers.image.description="Hardened Java 25 runtime base of the Gebo.ai images: Docker Hardened Images Eclipse Temurin 25 JRE (Debian 13) + fontconfig, tini, libgcc, ffmpeg, espeak-ng; no shell, non-root" \
      org.opencontainers.image.vendor="Gebo.ai" \
      org.opencontainers.image.source="https://github.com/geboai/Gebo.ai" \
      org.opencontainers.image.licenses="MPL-2.0"
# C.UTF-8 like 3.0, so the JVM's default Locale stays `en` (DHI's en_US.UTF-8,
# also compiled in the image, would make it en_US). UTF-8 either way.
ENV LANG=C.UTF-8 \
    LC_ALL=C.UTF-8
# Numeric, so Kubernetes' runAsNonRoot can verify it without reading /etc/passwd.
# An image built on this base runs as 10001 unless it opts in to gebo-start: the
# app images set USER 0:0 and put /usr/local/bin/gebo-start first in ENTRYPOINT.
USER 10001:10001
WORKDIR /opt/gebo.ai
