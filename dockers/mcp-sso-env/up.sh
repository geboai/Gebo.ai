#!/bin/bash
# Brings the environment up, in order, and configures it. Can be run again.
# up.sh env: only generates the secrets of .env that are missing.
# Needs the local image gebo-sso-env/jans-installed:1 (README, "Janssen, the first time").
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; cd "$HERE"
touch .env; chmod 600 .env
gen() { grep -q "^$1=" .env || printf '%s=%s\n' "$1" "$(python3 -c "import secrets;print(secrets.token_urlsafe(18))")" >> .env; }
gen JANS_ADMIN_PASS; gen JANS_DB_PASS; gen JANS_TEST_CLIENT_SECRET; gen KC_ADMIN_PASS
[ "${1:-}" = "env" ] && { echo ".env is ready"; exit 0; }
wait_for() { for _ in $(seq 1 80); do [ "$(curl -sk -o /dev/null -w '%{http_code}' --max-time 4 "$1")" = 200 ] && return 0; sleep 3; done; echo "no answer from $1" >&2; return 1; }

docker compose up -d jans-pgsql jans-idp
wait_for https://idp.localhost/.well-known/openid-configuration
# Keycloak reads the certificates of this folder when it starts: Janssen's self-signed one goes there first.
mkdir -p trust
openssl s_client -connect idp.localhost:443 -servername idp.localhost </dev/null 2>/dev/null \
  | sed -ne '/-BEGIN CERTIFICATE-/,/-END CERTIFICATE-/p' > trust/janssen-idp.pem
unzip -l mcp-server/target/sso-env-mcp-server-1.jar 2>/dev/null | grep -q ProtectedA2AAgent || (cd mcp-server && mvn -B -q package dependency:copy-dependencies -DoutputDirectory=target/lib -DincludeScope=runtime)
docker compose up -d keycloak mcp-server a2a-agent
wait_for http://as.localhost:8080/realms/master/.well-known/openid-configuration
wait_for https://idp.localhost/jans-config-api/api/v1/health/live
./setup-janssen.sh
./setup-keycloak.sh
# the server that relies on Janssen itself reads the client id setup-janssen.sh wrote into .env
docker compose up -d mcp-server-idp a2a-agent-idp
echo "up: Janssen https://idp.localhost, Keycloak http://as.localhost:8080 (realm mcp), MCP server http://mcp.localhost:3100/mcp, MCP server on Janssen itself http://mcp-idp.localhost:3101/mcp, A2A agent http://a2a.localhost:3200/.well-known/agent-card.json, A2A agent on Janssen itself http://a2a-idp.localhost:3201/.well-known/agent-card.json"
