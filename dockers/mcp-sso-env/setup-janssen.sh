#!/bin/bash
# Janssen (the identity provider): the people of the environment and the client Gebo.ai signs them in with.
# Can be run again: what exists is left as it is. Secrets are generated into .env, never printed.
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; cd "$HERE"
gen() { grep -q "^$1=" .env || printf '%s=%s\n' "$1" "$(python3 -c "import secrets;print('$2'+secrets.token_urlsafe(${3:-18}))")" >> .env; }
gen JANS_GEBO_CLIENT_SECRET '' 24; gen ALICE_PASS 'Al1ce-' 9; gen BOB_PASS 'B0b-' 9; gen CAROL_PASS 'C4rol-' 9
set -a; . ./.env; set +a
USERS=https://jans.io/oauth/config/user; CLIENTS=https://jans.io/oauth/config/openid/clients

person() { # uid, given name, family name, password
  local found; found=$(./jans-api.sh $USERS.readonly GET "/../../mgt/configuser?limit=5&pattern=$1" | python3 -c "
import sys,json; print(' '.join(u['inum'] for u in json.load(sys.stdin).get('entries',[]) if u.get('userId')==sys.argv[1]))" "$1")
  if [ -z "$found" ]; then
    U="$1" G="$2" F="$3" P="$4" python3 -c "
import json,os; e=os.environ
print(json.dumps({'userId':e['U'],'mail':e['U']+'@example.com','displayName':e['G']+' '+e['F'],'givenName':e['G'],'status':'active','userPassword':e['P'],
 'customAttributes':[{'name':'sn','multiValued':False,'values':[e['F']]},{'name':'nickname','multiValued':False,'values':[e['U']]}]}))" > .person.json
    found=$(./jans-api.sh $USERS.write POST '/../../mgt/configuser' -H 'Content-Type: application/json' --data @.person.json | python3 -c "import sys,json; print(json.load(sys.stdin)['inum'])")
    rm -f .person.json
  fi
  echo "person $1: $found"
}
person alice Alice Rossi "$ALICE_PASS"
person bob Bob Bianchi "$BOB_PASS"
person carol Carol Verdi "$CAROL_PASS"   # known to the identity provider only

CLIENT=$(./jans-api.sh $CLIENTS.readonly GET '/openid/clients?pattern=Gebo.ai&limit=5' | python3 -c "
import sys,json; print(' '.join(c['inum'] for c in json.load(sys.stdin).get('entries',[]) if c.get('clientName')=='Gebo.ai'))")
if [ -z "$CLIENT" ]; then
  # subjectType public: the same subject for a person in every token; the password grant is not given.
  # The JWT bearer grant and the JWT access tokens are for the server that relies on Janssen itself (mcp-server-idp):
  # there this one client asks the grant and redeems it too.
  # The redirect address is the one of Gebo.ai's login configuration: REDIRECT_URIS (space separated) replaces the default.
  REDIRECTS="${REDIRECT_URIS:-http://localhost:12999/login/oauth2/code/janssen}" python3 -c "
import json,os
print(json.dumps({'clientName':'Gebo.ai','displayName':'Gebo.ai','clientSecret':os.environ['JANS_GEBO_CLIENT_SECRET'],'applicationType':'web',
 'redirectUris':os.environ['REDIRECTS'].split(),
 'grantTypes':['authorization_code','refresh_token','urn:ietf:params:oauth:grant-type:token-exchange','urn:ietf:params:oauth:grant-type:jwt-bearer','client_credentials'],
 'accessTokenAsJwt':True,
 'responseTypes':['code'],'subjectType':'public','tokenEndpointAuthMethod':'client_secret_basic','trustedClient':True,'disabled':False,
 'scopes':['inum=F0C4,ou=scopes,o=jans','inum=43F1,ou=scopes,o=jans','inum=764C,ou=scopes,o=jans','inum=C4F6,ou=scopes,o=jans','inum=10B2,ou=scopes,o=jans']}))" > .client.json
  CLIENT=$(./jans-api.sh $CLIENTS.write POST '/openid/clients' -H 'Content-Type: application/json' --data @.client.json | python3 -c "import sys,json; print(json.load(sys.stdin)['inum'])")
  rm -f .client.json
fi
# a client an earlier run created has the grants and the token form of today's, too
./jans-api.sh $CLIENTS.write PATCH "/openid/clients/$CLIENT" -H 'Content-Type: application/json-patch+json' \
  -d '[{"op":"replace","path":"/grantTypes","value":["authorization_code","refresh_token","urn:ietf:params:oauth:grant-type:token-exchange","urn:ietf:params:oauth:grant-type:jwt-bearer","client_credentials"]},{"op":"replace","path":"/accessTokenAsJwt","value":true}]' > /dev/null
setenv() { grep -v "^$1=" .env > .env.new || true; printf '%s=%s\n' "$1" "$2" >> .env.new; mv .env.new .env; chmod 600 .env; }
setenv JANS_GEBO_CLIENT_ID "$CLIENT"
echo "client Gebo.ai at Janssen: $CLIENT"
