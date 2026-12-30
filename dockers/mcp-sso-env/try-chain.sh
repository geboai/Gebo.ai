#!/bin/bash
# Tries the whole chain by hand for one person of the environment (alice or bob):
#   A. the person signs in at Janssen (the identity provider) with Gebo.ai's login client -> ID token
#   B. request 1, at Janssen: ID token -> ID-JAG addressed to the MCP server's authorization server
#   C. request 2, at Keycloak: ID-JAG -> access token for the MCP server
#   D. the MCP server is called with that token
# usage: try-chain.sh alice|bob
set -uo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; cd "$HERE"
set -a; . ./.env; set +a
WHO="${1:-alice}"; PASS_VAR="$(echo "$WHO" | tr a-z A-Z)_PASS"
IDP=https://idp.localhost; AS=http://as.localhost:8080/realms/mcp; MCP=http://mcp.localhost:3100/mcp
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
show() { python3 -c "
import sys,json
t=open(sys.argv[1]).read(); body,code=t.rsplit('\nhttp=',1); print('  http',code.strip())
try:
    d=json.loads(body); print(' ',{k:(v if k not in('access_token','id_token','refresh_token') else '<%d chars>'%len(v)) for k,v in d.items()})
    open(sys.argv[2],'w').write(d.get(sys.argv[3],'') or '')
except Exception: print(' ',body[:600]); open(sys.argv[2],'w').write('')
" "$@"; }

echo "== A. $WHO signs in at Janssen's login page (authorization code + PKCE)"
LOGIN_USER="$WHO" LOGIN_PASS="${!PASS_VAR}" python3 janssen-login.py > "$T/a.json" || exit 1
printf '\nhttp=200\n' >> "$T/a.json"; show "$T/a.json" "$T/id" id_token; python3 jwt.py < "$T/id"

echo "== B. request 1 at Janssen: ID token -> ID-JAG (audience: $AS)"
curl -s --cacert "$HERE/trust/janssen-idp.pem" --max-time 60 -u "$JANS_GEBO_CLIENT_ID:$JANS_GEBO_CLIENT_SECRET" $IDP/jans-auth/restv1/token \
  -d grant_type=urn:ietf:params:oauth:grant-type:token-exchange -d requested_token_type=urn:ietf:params:oauth:token-type:id-jag \
  --data-urlencode "subject_token=$(cat "$T/id")" -d subject_token_type=urn:ietf:params:oauth:token-type:id_token \
  --data-urlencode "audience=$AS" --data-urlencode "resource=$MCP" --data-urlencode 'scope=mcp:tools' -w '\nhttp=%{http_code}\n' > "$T/b.txt"
show "$T/b.txt" "$T/jag" access_token; python3 jwt.py < "$T/jag"

echo "== C. request 2 at Keycloak: ID-JAG -> access token (client $KC_CLIENT_ID, scope ${CHAIN_SCOPE:-mcp:tools})"
curl -s --max-time 60 "$AS/protocol/openid-connect/token" -u "$KC_CLIENT_ID:$KC_GEBO_CLIENT_SECRET" \
  -d grant_type=urn:ietf:params:oauth:grant-type:jwt-bearer --data-urlencode "assertion=$(cat "$T/jag")" \
  --data-urlencode "scope=${CHAIN_SCOPE:-mcp:tools}" -w '\nhttp=%{http_code}\n' > "$T/c.txt"
show "$T/c.txt" "$T/at" access_token; python3 jwt.py < "$T/at"
[ -s "$T/at" ] || exit 1

echo "== D. the MCP server is called with the access token: initialize, then the tool whoami"
H=(-H "Authorization: Bearer $(cat "$T/at")" -H 'Content-Type: application/json' -H 'Accept: application/json, text/event-stream')
curl -s --max-time 30 -D "$T/h" "${H[@]}" "$MCP" -d '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"by-hand","version":"1"}}}' | cut -c1-300
SID=$(grep -i '^mcp-session-id:' "$T/h" | tr -d '\r' | awk '{print $2}')
curl -s --max-time 30 -o /dev/null "${H[@]}" -H "Mcp-Session-Id: $SID" "$MCP" -d '{"jsonrpc":"2.0","method":"notifications/initialized"}'
echo; curl -s --max-time 30 "${H[@]}" -H "Mcp-Session-Id: $SID" "$MCP" -d '{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"whoami","arguments":{}}}' | cut -c1-600; echo
