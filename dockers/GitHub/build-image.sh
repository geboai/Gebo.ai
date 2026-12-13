#!/usr/bin/env bash
# ==========================================================================
# build-image.sh [tag]  -  build geboai/gebo.ai:<tag> for the GitHub test stack
# ==========================================================================
# Builds this checkout, on whatever branch it is on, with a full upstream (-am)
# reactor build so no stale .m2 jar ends up in the image, then builds the image
# from a private copy of dockers/gebo.ai. Only the tag given is written:
# geboai/gebo.ai:latest, run by the development stack, is left alone.
#
#   dockers/GitHub/build-image.sh               -> geboai/gebo.ai:github-address
#   dockers/GitHub/build-image.sh my-branch     -> geboai/gebo.ai:my-branch
#
# Do not run it while another Maven build is running.
set -euo pipefail
TAG="${1:-github-address}"
HERE="$(cd "$(dirname "$0")" && pwd)"
REPO="$(cd "$HERE/../.." && pwd)"
CTX="$HERE/image-context"
TARGET="$REPO/gebo.apps.parent/gebo.ai.app/target"

echo "Building $REPO into geboai/gebo.ai:$TAG, branch: $(git -C "$REPO" branch --show-current)"
(cd "$REPO" && mvn -pl gebo.apps.parent/gebo.ai.app -am -P angular-ui,bootables clean install -DskipTests)

rm -rf "$CTX"
mkdir -p "$CTX/config"
cp "$REPO/dockers/gebo.ai/Dockerfile" "$CTX/"
cp "$REPO/dockers/gebo.ai/config/application.yml" "$CTX/config/"
cp "$TARGET/classes/META-INF/sbom/application.cdx.json" "$CTX/"
shopt -s nullglob
jars=("$TARGET"/gebo.ai.app-*-bootable.jar)
[ ${#jars[@]} -gt 0 ] || { echo "ERROR: no bootable jar in $TARGET" >&2; exit 1; }
cp "${jars[@]}" "$CTX/"

docker build --build-arg JAVA_EXTRA_SECURITY_DIR=/opt/gebo.ai -t "geboai/gebo.ai:$TAG" "$CTX"
rm -rf "$CTX"
echo
echo "Built geboai/gebo.ai:$TAG. Start it with:"
echo "  GEBO_TAG=$TAG docker compose -f dockers/GitHub/docker-compose.yml up -d"
