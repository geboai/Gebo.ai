#!/bin/bash
# Starts beside the environment the part of the Gebo.ai microservices stack the single sign-on towards an
# MCP server or a remote A2A agent goes through: the gateway (port 13000), heimdall, brain and mcpclient with what they need, as
# the compose project gebo-sso-env-ms (its own volumes, nothing of another stack). Their JVMs trust the
# environment's Janssen, and the environment's servers get their names in the stack's network.
#   run-gebo-microservices.sh        starts it
#   run-gebo-microservices.sh down   stops it and removes its containers and volumes
# Build the images first, from gebo.apps.parent/gebo.microservices.apps.parent: mvn -P docker package -DskipTests
# Then: GEBO_MICROSERVICES=1 gebo/try-gebo-login.py, GEBO_MICROSERVICES=1 gebo/try-gebo-mcp.py [same-provider]
# and GEBO_MICROSERVICES=1 gebo/try-gebo-a2a.py [same-provider]
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; ENVDIR="$(dirname "$HERE")"; REPO="$(cd "$ENVDIR/../.." && pwd)"
JAVA_HOME_25="${JAVA_HOME_25:-/usr/lib/jvm/java-25-openjdk-amd64}"
PROJECT=gebo-sso-env-ms; NETWORK="${PROJECT}_gebo-net"
RUN="$HERE/run"; mkdir -p "$RUN"
export SSO_ENV_TRUSTSTORE="$RUN/truststore"
COMPOSE=(docker compose -p "$PROJECT" -f "$REPO/dockers/gebo.microservices/docker-compose.yml" -f "$HERE/microservices/docker-compose.override.yml")
# the environment's servers, by the names the people's browsers and the services call them
SERVERS=(jans-idp:idp.localhost keycloak:as.localhost mcp-server:mcp.localhost mcp-server-idp:mcp-idp.localhost
         a2a-agent:a2a.localhost a2a-agent-idp:a2a-idp.localhost)
container_of() { docker compose -p gebo-sso-env -f "$ENVDIR/docker-compose.yml" ps -q "$1"; }

if [ "${1:-}" = "down" ]; then
  for server in "${SERVERS[@]}"; do
    id="$(container_of "${server%%:*}")"; [ -n "$id" ] && docker network disconnect "$NETWORK" "$id" 2>/dev/null || true
  done
  touch "$SSO_ENV_TRUSTSTORE"
  "${COMPOSE[@]}" down --volumes
  exit 0
fi
# trust: the JDK's own authorities plus Janssen's self-signed certificate
cp "$JAVA_HOME_25/lib/security/cacerts" "$RUN/truststore.tmp"; chmod u+w "$RUN/truststore.tmp"
"$JAVA_HOME_25/bin/keytool" -importcert -noprompt -alias janssen-idp -file "$ENVDIR/trust/janssen-idp.pem" -keystore "$RUN/truststore.tmp" -storepass changeit >/dev/null 2>&1
chmod a+r "$RUN/truststore.tmp"; mv "$RUN/truststore.tmp" "$SSO_ENV_TRUSTSTORE"
"${COMPOSE[@]}" up -d mongo rabbit qdrant neo4j opensearch eureka
for server in "${SERVERS[@]}"; do
  id="$(container_of "${server%%:*}")"
  [ -n "$id" ] || { echo "the environment is not up: run ./up.sh first" >&2; exit 1; }
  docker network connect --alias "${server##*:}" "$NETWORK" "$id" 2>/dev/null || true
done
"${COMPOSE[@]}" up -d gateway heimdall brain mcpclient
echo "up: gateway http://localhost:13000 (brain under /brain), heimdall http://localhost:13018/heimdall; the services take a few minutes to register"
