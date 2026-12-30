#!/bin/bash
# Calls Janssen's configuration API of the local environment with the environment's test client.
# usage: jans-api.sh <scope> <METHOD> <path under /jans-config-api/api/v1> [curl args...]
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
set -a; . "$HERE/.env"; set +a
SCOPE="$1"; METHOD="$2"; APIPATH="$3"; shift 3
TOKEN=$(curl -s --cacert "$HERE/trust/janssen-idp.pem" --max-time 15 -u "9876baac-de39-4c23-8a78-674b59df8c09:$JANS_TEST_CLIENT_SECRET" \
  https://idp.localhost/jans-auth/restv1/token -d grant_type=client_credentials --data-urlencode "scope=$SCOPE" \
  | python3 -c "import sys,json; print(json.load(sys.stdin).get('access_token',''))")
[ -n "$TOKEN" ] || { echo "no token for scope $SCOPE" >&2; exit 1; }
curl -s --cacert "$HERE/trust/janssen-idp.pem" --max-time 30 -X "$METHOD" -H "Authorization: Bearer $TOKEN" "https://idp.localhost/jans-config-api/api/v1$APIPATH" "$@"
