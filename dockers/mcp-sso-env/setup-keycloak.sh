#!/bin/bash
# Keycloak (the MCP server's authorization server): the realm "mcp", Janssen as the issuer of
# identity assertion grants, the client that redeems them, the scope and the people of the realm.
# Can be run again. Run setup-janssen.sh first: the client here takes the identifier Janssen
# writes in the grant (claim client_id), and each person is linked to their Janssen subject.
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; cd "$HERE"
grep -q '^KC_GEBO_CLIENT_SECRET=' .env || printf 'KC_GEBO_CLIENT_SECRET=%s\n' "$(python3 -c "import secrets;print(secrets.token_urlsafe(24))")" >> .env
set -a; . ./.env; set +a
setenv() { grep -v "^$1=" .env > .env.new || true; printf '%s=%s\n' "$1" "$2" >> .env.new; mv .env.new .env; chmod 600 .env; }
setenv KC_CLIENT_ID "$JANS_GEBO_CLIENT_ID"
inum() { ./jans-api.sh https://jans.io/oauth/config/user.readonly GET "/../../mgt/configuser?limit=5&pattern=$1" | python3 -c "
import sys,json; print(' '.join(u['inum'] for u in json.load(sys.stdin).get('entries',[]) if u.get('userId')==sys.argv[1]))" "$1"; }
ALICE_SUB=$(inum alice); BOB_SUB=$(inum bob)
docker exec -i -e KCP="$KC_ADMIN_PASS" -e CS="$KC_GEBO_CLIENT_SECRET" -e CLIENT_ID="$JANS_GEBO_CLIENT_ID" -e ALICE_SUB="$ALICE_SUB" -e BOB_SUB="$BOB_SUB" \
  "${KEYCLOAK_CONTAINER:-gebo-sso-env-keycloak-1}" sh -s <<'INNER'
set -e
A=/opt/keycloak/bin/kcadm.sh; R="-r mcp"
$A config credentials --server http://localhost:8080 --realm master --user admin --password "$KCP" >/dev/null 2>&1
$A get realms/mcp >/dev/null 2>&1 || $A create realms -s realm=mcp -s enabled=true -s accessTokenLifespan=300 >/dev/null 2>&1

# Janssen, the issuer of the grants. The alias is the one the client and the links of the people name.
$A get identity-provider/instances/id-jag $R >/dev/null 2>&1 || $A create identity-provider/instances $R -s alias=id-jag -s providerId=oidc \
  -s enabled=true -s displayName="Janssen (ID-JAG issuer)" -s hideOnLogin=true -s config.issuer=https://idp.localhost \
  -s config.authorizationUrl=https://idp.localhost/jans-auth/restv1/authorize -s config.tokenUrl=https://idp.localhost/jans-auth/restv1/token \
  -s config.jwksUrl=https://idp.localhost/jans-auth/restv1/jwks -s config.useJwksUrl=true -s config.validateSignature=true \
  -s config.jwtAuthorizationGrantEnabled=true -s config.jwtAuthorizationGrantAssertionReuseAllowed=false \
  -s config.jwtAuthorizationGrantMaxAllowedAssertionExpiration=300 -s config.clientId=not-used-for-login -s config.clientSecret=not-used-for-login >/dev/null 2>&1

# The client that redeems the grant: same identifier as at Janssen, own secret, tokens issued for the MCP server.
CID=$($A get clients $R -q clientId=$CLIENT_ID --fields id --format csv --noquotes 2>/dev/null)
if [ -z "$CID" ]; then
  $A create clients $R -s clientId=$CLIENT_ID -s name="Gebo.ai" -s enabled=true -s publicClient=false -s serviceAccountsEnabled=true \
    -s standardFlowEnabled=false -s directAccessGrantsEnabled=false -s consentRequired=false -s "secret=$CS" \
    -s 'attributes."oauth2.jwt.authorization.grant.enabled"=true' -s 'attributes."oauth2.jwt.authorization.grant.idp"=id-jag' >/dev/null 2>&1
  CID=$($A get clients $R -q clientId=$CLIENT_ID --fields id --format csv --noquotes)
  $A create clients/$CID/protocol-mappers/models $R -s name=mcp-resource-audience -s protocol=openid-connect -s protocolMapper=oidc-audience-mapper \
    -s 'config."included.custom.audience"=http://mcp.localhost:3100/mcp' -s 'config."access.token.claim"=true' -s 'config."id.token.claim"=false' >/dev/null 2>&1
fi
SID=$($A get client-scopes $R --fields id,name --format csv --noquotes | grep ',mcp:tools$' | cut -d, -f1)
if [ -z "$SID" ]; then
  $A create client-scopes $R -s name=mcp:tools -s protocol=openid-connect -s 'attributes."include.in.token.scope"=true' \
    -s description="Use of the tools of the local MCP server" >/dev/null 2>&1
  SID=$($A get client-scopes $R --fields id,name --format csv --noquotes | grep ',mcp:tools$' | cut -d, -f1)
fi
$A update clients/$CID/optional-client-scopes/$SID $R >/dev/null 2>&1
# The remote A2A agent behind this Keycloak: a scope of its own, which puts the agent in the audience of the tokens asked with it.
AID=$($A get client-scopes $R --fields id,name --format csv --noquotes | grep ',a2a:call$' | cut -d, -f1)
if [ -z "$AID" ]; then
  $A create client-scopes $R -s name=a2a:call -s protocol=openid-connect -s 'attributes."include.in.token.scope"=true' \
    -s description="Calls to the local A2A agent" >/dev/null 2>&1
  AID=$($A get client-scopes $R --fields id,name --format csv --noquotes | grep ',a2a:call$' | cut -d, -f1)
  $A create client-scopes/$AID/protocol-mappers/models $R -s name=a2a-agent-audience -s protocol=openid-connect -s protocolMapper=oidc-audience-mapper \
    -s 'config."included.custom.audience"=http://a2a.localhost:3200/a2a' -s 'config."access.token.claim"=true' -s 'config."id.token.claim"=false' >/dev/null 2>&1
fi
$A update clients/$CID/optional-client-scopes/$AID $R >/dev/null 2>&1
echo "client at Keycloak: $CLIENT_ID (optional scopes mcp:tools, a2a:call)"

person() { # username, subject at Janssen
  ID=$($A get users $R -q username=$1 -q exact=true --fields id --format csv --noquotes 2>/dev/null)
  if [ -z "$ID" ]; then
    $A create users $R -s username=$1 -s enabled=true -s email=$1@example.com -s emailVerified=true -s firstName=$1 -s lastName=Local >/dev/null 2>&1
    ID=$($A get users $R -q username=$1 -q exact=true --fields id --format csv --noquotes)
  fi
  $A get users/$ID/federated-identity $R 2>/dev/null | grep -q '"id-jag"' || $A create users/$ID/federated-identity/id-jag $R -s userId=$2 -s userName=$1 >/dev/null 2>&1
  echo "person $1: $ID linked to the Janssen subject $2"
}
person alice "$ALICE_SUB"
person bob "$BOB_SUB"
INNER
