#!/usr/bin/env bash
# Usage: BASE=http://localhost:8080 EMAIL_A=a@example.com PASS_A=Password123 EMAIL_B=b@example.com PASS_B=Password123 ./scripts/concurrency-smoke-test.sh
set -euo pipefail
BASE=${BASE:-http://localhost:8080}
PASS_A=${PASS_A:-Password123}
PASS_B=${PASS_B:-Password123}
EMAIL_A=${EMAIL_A:-a@example.com}
EMAIL_B=${EMAIL_B:-b@example.com}

signup(){ curl -sS -o /dev/null -w '%{http_code}' -X POST "$BASE/api/auth/signup" -H 'Content-Type: application/json' -d "{\"fullName\":\"Test User\",\"email\":\"$1\",\"password\":\"$2\"}" || true; }
signup "$EMAIL_A" "$PASS_A" >/dev/null
signup "$EMAIL_B" "$PASS_B" >/dev/null
AUTH_A=$(printf '%s:%s' "$EMAIL_A" "$PASS_A" | base64)
AUTH_B=$(printf '%s:%s' "$EMAIL_B" "$PASS_B" | base64)
EVENT=$(curl -fsS -X POST "$BASE/api/events" -H "Authorization: Basic $AUTH_A" -H 'Content-Type: application/json' -d '{"name":"Concurrency smoke test","capacity":1}')
ID=$(python3 -c 'import json,sys;print(json.load(sys.stdin)["id"])' <<<"$EVENT")
(curl -sS -o /tmp/seat-a.json -w '%{http_code}' -X POST "$BASE/api/events/$ID/holds" -H "Authorization: Basic $AUTH_A" -H 'Content-Type: application/json' -d '{"quantity":1}' >/tmp/seat-a.code) &
(curl -sS -o /tmp/seat-b.json -w '%{http_code}' -X POST "$BASE/api/events/$ID/holds" -H "Authorization: Basic $AUTH_B" -H 'Content-Type: application/json' -d '{"quantity":1}' >/tmp/seat-b.code) &
wait
A=$(cat /tmp/seat-a.code); B=$(cat /tmp/seat-b.code)
echo "User A HTTP: $A; User B HTTP: $B"
if { [ "$A" = 200 ] && [ "$B" = 409 ]; } || { [ "$A" = 409 ] && [ "$B" = 200 ]; }; then
  echo 'PASS: exactly one request acquired the only seat.'
else
  echo 'FAIL: expected one HTTP 200 and one HTTP 409.' >&2; exit 1
fi
curl -fsS "$BASE/api/events" -H "Authorization: Basic $AUTH_A"; echo
