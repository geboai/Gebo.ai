#!/bin/bash
# Tries by hand what each party answers when something is not in order.
set -uo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; cd "$HERE"
set -a; . ./.env; set +a
IDP=https://idp.localhost; AS=http://as.localhost:8080/realms/mcp; MCP=http://mcp.localhost:3100/mcp
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
field() { python3 -c "import sys,json; print(json.load(open(sys.argv[1])).get(sys.argv[2],'') or '')" "$1" "$2" 2>/dev/null; }
brief() { python3 -c "
import sys,json
t=open(sys.argv[1]).read(); body,code=t.rsplit('\nhttp=',1)
try:
    d=json.loads(body); print('   -> http',code.strip(),{k:(v if k not in('access_token','id_token','refresh_token') else '<%d chars>'%len(v)) for k,v in d.items() if k not in ('not-before-policy','refresh_expires_in')})
except Exception: print('   -> http',code.strip(),body[:300])" "$1"; }
login() { LOGIN_USER="$1" LOGIN_PASS="$2" python3 janssen-login.py > "$T/login-$1.json" && field "$T/login-$1.json" id_token > "$T/id-$1"; field "$T/login-$1.json" refresh_token > "$T/rt-$1"; }
request1() { # subject token file, audience, output name, [subject type], [client id], [client secret]
  curl -s --cacert "$HERE/trust/janssen-idp.pem" --max-time 60 -u "${5:-$JANS_GEBO_CLIENT_ID}:${6:-$JANS_GEBO_CLIENT_SECRET}" $IDP/jans-auth/restv1/token \
    -d grant_type=urn:ietf:params:oauth:grant-type:token-exchange -d requested_token_type=urn:ietf:params:oauth:token-type:id-jag \
    --data-urlencode "subject_token=$(cat "$1")" -d "subject_token_type=urn:ietf:params:oauth:token-type:${4:-id_token}" \
    --data-urlencode "audience=$2" --data-urlencode "resource=$MCP" --data-urlencode 'scope=mcp:tools' -w '\nhttp=%{http_code}\n' > "$T/$3.txt"
  python3 -c "
import sys,json
t=open(sys.argv[1]).read().rsplit('\nhttp=',1)[0]
try: open(sys.argv[2],'w').write(json.loads(t).get('access_token','') or '')
except Exception: open(sys.argv[2],'w').write('')" "$T/$3.txt" "$T/$3.jag"; }
request2() { # ID-JAG file, output name, [scope], [realm url]
  curl -s --max-time 60 "${4:-$AS}/protocol/openid-connect/token" -u "$KC_CLIENT_ID:$KC_GEBO_CLIENT_SECRET" \
    -d grant_type=urn:ietf:params:oauth:grant-type:jwt-bearer --data-urlencode "assertion=$(cat "$1")" \
    ${3:+--data-urlencode "scope=$3"} -w '\nhttp=%{http_code}\n' > "$T/$2.txt"; }

login alice "$ALICE_PASS"; login carol "$CAROL_PASS"

echo "1. Keycloak, the same ID-JAG presented twice"
request1 "$T/id-alice" "$AS" r1; request2 "$T/r1.jag" r1a; brief "$T/r1a.txt"; request2 "$T/r1.jag" r1b; brief "$T/r1b.txt"
echo "2. Keycloak, a person the MCP server's authorization server does not know (carol)"
request1 "$T/id-carol" "$AS" r2; brief "$T/r2.txt"; request2 "$T/r2.jag" r2a; brief "$T/r2a.txt"
echo "3. Keycloak, an ID-JAG addressed to another authorization server (audience: the master realm)"
request1 "$T/id-alice" "http://as.localhost:8080/realms/master" r3; request2 "$T/r3.jag" r3a; brief "$T/r3a.txt"
echo "4. Keycloak, the scope mcp:tools: asked in request 2, and not asked (the ID-JAG carries it)"
request1 "$T/id-alice" "$AS" r4; request2 "$T/r4.jag" r4a "mcp:tools"; brief "$T/r4a.txt"
request1 "$T/id-alice" "$AS" r4; request2 "$T/r4.jag" r4b; brief "$T/r4b.txt"
echo "5. Keycloak, a scope the client may not have"
request1 "$T/id-alice" "$AS" r5; request2 "$T/r5.jag" r5a "mcp:admin"; brief "$T/r5a.txt"
echo "6. Janssen, request 1 with something that is not an ID token"
echo "not-a-token" > "$T/bad"; request1 "$T/bad" "$AS" r6; brief "$T/r6.txt"
echo "7. Janssen, request 1 made by another client with alice's ID token (the environment's test client)"
request1 "$T/id-alice" "$AS" r7 id_token 9876baac-de39-4c23-8a78-674b59df8c09 "$JANS_TEST_CLIENT_SECRET"; brief "$T/r7.txt"
echo "8. Janssen, request 1 with the wrong client secret"
request1 "$T/id-alice" "$AS" r8 id_token "$JANS_GEBO_CLIENT_ID" wrong-secret; brief "$T/r8.txt"
echo "9. Janssen, request 1 with alice's refresh token as subject token"
request1 "$T/rt-alice" "$AS" r9 refresh_token; brief "$T/r9.txt"; python3 jwt.py < "$T/r9.jag" | grep claims | cut -c1-260
echo "10. the MCP server, called with alice's Janssen ID token instead of a token of its authorization server"
curl -s -o /dev/null -D - --max-time 15 -H "Authorization: Bearer $(cat "$T/id-alice")" -H 'Content-Type: application/json' "$MCP" -d '{}' | grep -i '^HTTP\|^WWW-Auth' | cut -c1-330
