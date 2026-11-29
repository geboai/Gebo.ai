#!/bin/bash
# Seeds one test system of docker-compose.yml with the contents its handler's
# integration test uses, and writes the credentials to give Gebo.ai in
# .credentials/<system>.env (git-ignored, never printed).
#
# usage: seed.sh redmine|openproject|glpi|zammad
# The system must be started first (docker compose --profile <system> up -d);
# the script waits until it answers. A system already seeded is left as it is.
set -euo pipefail
export MSYS_NO_PATHCONV=1 # Git Bash on Windows: leave the container paths alone

# pwd -W: the Windows form of the path under Git Bash, which docker needs once the
# path conversion is off; plain pwd elsewhere
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && (pwd -W 2>/dev/null || pwd))"
ROOT="$(cd "$HERE/../../.." && (pwd -W 2>/dev/null || pwd))"
IT="$ROOT/gebo.apps.parent/gebo.ai.app/src/test/resources"
COMPOSE=(docker compose -f "$HERE/docker-compose.yml" --profile "${1:-}")
CREDENTIALS="$HERE/.credentials"
SYSTEM="${1:-}"

fail() { echo "ERROR: $*" >&2; exit 1; }
container() { "${COMPOSE[@]}" ps -q "$1" | head -1; }
# waits until the URL answers one of the given HTTP codes
wait_http() {
	local url="$1" codes="$2" i code
	echo "waiting for $url ..."
	for i in $(seq 1 180); do
		code=$(curl -s -o /dev/null -w '%{http_code}' "$url" || true)
		[[ " $codes " == *" $code "* ]] && return 0
		sleep 5
	done
	fail "$url did not answer $codes in 15 minutes"
}
# keeps the KEY=VALUE lines of the seed output in the credentials file
store() {
	mkdir -p "$CREDENTIALS"
	grep -E '^[A-Z_]+=' > "$CREDENTIALS/$SYSTEM.env"
	printf '%s\n' "$@" >> "$CREDENTIALS/$SYSTEM.env"
	chmod 600 "$CREDENTIALS/$SYSTEM.env" 2>/dev/null || true
	echo "$SYSTEM seeded: credentials in $CREDENTIALS/$SYSTEM.env"
}

[ -n "$SYSTEM" ] || fail "usage: seed.sh redmine|openproject|glpi|zammad"
if [ -s "$CREDENTIALS/$SYSTEM.env" ]; then
	echo "$SYSTEM already seeded: credentials in $CREDENTIALS/$SYSTEM.env (remove it and the volumes to seed again)"
	exit 0
fi

case "$SYSTEM" in
redmine)
	wait_http http://localhost:3080/ "200"
	C=$(container redmine)
	docker cp "$HERE/redmine-seed.rb" "$C:/tmp/redmine-seed.rb"
	OUT=$(docker exec "$C" bash -c 'cd /usr/src/redmine && SECRET_KEY_BASE="$REDMINE_SECRET_KEY_BASE" bin/rails runner -e production /tmp/redmine-seed.rb')
	echo "$OUT" | store "BASE_URI=http://redmine-test:3000"
	;;
openproject)
	wait_http http://localhost:8081/api/v3 "200 401"
	C=$(container openproject)
	docker cp "$IT/OPENPROJECT-IT/openproject-seed.rb" "$C:/tmp/openproject-seed.rb"
	OUT=$(docker exec "$C" bash -lc 'cd /app && bundle exec rails runner /tmp/openproject-seed.rb')
	echo "$OUT" | store "BASE_URI=http://openproject-test"
	;;
glpi)
	wait_http http://localhost:8083/ "200 302"
	C=$(container glpi)
	SECRET="gebo-glpi-test-only-client-secret-$(head -c 12 /dev/urandom | od -An -tx1 | tr -d ' \n')"
	docker exec "$C" mkdir -p /tmp/gebo-seed
	docker cp "$IT/GLPI-IT/seed-glpi.sh" "$C:/tmp/gebo-seed/seed-glpi.sh"
	docker cp "$IT/GLPI-IT/vpn-firewall-log.txt" "$C:/tmp/gebo-seed/vpn-firewall-log.txt"
	docker cp "$IT/TEST-CONTENTS-001/v4man.pdf" "$C:/tmp/gebo-seed/v4man.pdf"
	# a Windows checkout gives the script CRLF line ends, which bash refuses
	docker exec "$C" sed -i -e 's/\r$//' /tmp/gebo-seed/seed-glpi.sh
	OUT=$(docker exec "$C" bash /tmp/gebo-seed/seed-glpi.sh glpi glpi "$SECRET" /tmp/gebo-seed/ "Gebo test entity")
	echo "$OUT" | store "CLIENT_SECRET=$SECRET" "USERNAME=glpi" "PASSWORD=glpi" "BASE_URI=http://glpi-test"
	;;
zammad)
	wait_http http://localhost:8082/api/v1/getting_started "200 401 403"
	C=$(container zammad-railsserver)
	docker cp "$IT/ZAMMAD-IT/zammad-seed.rb" "$C:/tmp/zammad-seed.rb"
	OUT=$(docker exec "$C" bash -lc 'cd /opt/zammad && bundle exec rails runner /tmp/zammad-seed.rb')
	echo "$OUT" | store "BASE_URI=http://zammad-test:3000"
	;;
*)
	fail "unknown system $SYSTEM: redmine, openproject, glpi or zammad"
	;;
esac
