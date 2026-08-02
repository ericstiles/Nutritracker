#!/usr/bin/env bash
# Verifies the network-isolation guarantees of server/docker-compose.yml:
# the REST API is reachable from the host, the database is not, and the
# API can still reach the database over the internal network.
# Exits non-zero if any assertion fails.
set -Eeuo pipefail

API_HOST="${API_HOST:-127.0.0.1}"
API_PORT="${API_PORT:-8000}"
API_BASE="http://${API_HOST}:${API_PORT}"

passed=0
failed=0

section() { printf '\n=== %s ===\n' "$1"; }
ok()   { printf 'PASS  %s\n' "$1"; passed=$((passed + 1)); }
bad()  { printf 'FAIL  %s\n' "$1"; [ $# -gt 1 ] && printf '      %s\n' "$2"; failed=$((failed + 1)); }

assert_cmd() { # desc cmd...
  local desc="$1"; shift
  local out
  if out=$("$@" 2>&1); then ok "$desc"; else bad "$desc" "$(printf '%s' "$out" | tail -3 | tr '\n' ' ')"; fi
}

assert_cmd_fails() { # desc cmd...
  local desc="$1"; shift
  local out
  if out=$("$@" 2>&1); then bad "$desc" "command unexpectedly succeeded"; else ok "$desc"; fi
}

section "User Story 1: API reachable from host"
health_body=$(curl -sf --max-time 3 "${API_BASE}/health" 2>&1) && health_rc=0 || health_rc=$?
if [ "$health_rc" -eq 0 ] && printf '%s' "$health_body" | grep -q '"status":"ok"' && printf '%s' "$health_body" | grep -q '"database":"up"'; then
  ok "GET ${API_BASE}/health returns ok with database up"
else
  bad "GET ${API_BASE}/health returns ok with database up" "$health_body"
fi

section "User Story 2: database unreachable from host, API still reaches it internally"
db_unreachable=1
for p in 5432 5433; do
  if (exec 3<>"/dev/tcp/127.0.0.1/${p}") 2>/dev/null; then
    exec 3>&- 3<&-
    db_unreachable=0
    bad "database is not reachable from the host" "something is listening on 127.0.0.1:${p}"
  fi
done
[ "$db_unreachable" -eq 1 ] && ok "database is not reachable from the host (no port published)"

create_resp=$(curl -sf --max-time 3 -X POST "${API_BASE}/api/v1/foods" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Isolation Test Food","calories":1}' 2>&1) && create_rc=0 || create_rc=$?
if [ "$create_rc" -eq 0 ]; then
  food_id=$(printf '%s' "$create_resp" | sed -n 's/.*"id":\([0-9]*\).*/\1/p')
  if [ -n "$food_id" ]; then
    ok "API can create a row via its internal connection to the database"
    assert_cmd "cleanup: delete the isolation-test food row" \
      curl -sf --max-time 3 -X DELETE "${API_BASE}/api/v1/foods/${food_id}"
  else
    bad "API can create a row via its internal connection to the database" "no id in response: $create_resp"
  fi
else
  bad "API can create a row via its internal connection to the database" "$create_resp"
fi

section "User Story 3: restarting one service doesn't disrupt the other"

# --- restart api alone; db must stay healthy throughout ---
docker compose -f "$(dirname "${BASH_SOURCE[0]}")/../docker-compose.yml" restart api >/dev/null 2>&1
db_status=$(docker inspect -f '{{.State.Health.Status}}' nutritrack-db 2>&1) || db_status="error: $db_status"
if [ "$db_status" = "healthy" ]; then
  ok "db stays healthy while api is restarted"
else
  bad "db stays healthy while api is restarted" "db health status: $db_status"
fi

api_recovered=0
for _ in $(seq 1 30); do
  if curl -sf --max-time 1 "${API_BASE}/health" 2>/dev/null | grep -q '"status":"ok"'; then
    api_recovered=1
    break
  fi
  sleep 1
done
if [ "$api_recovered" -eq 1 ]; then
  ok "api recovers and reports ok within 30s of its own restart"
else
  bad "api recovers and reports ok within 30s of its own restart" "still not healthy after 30s"
fi

# --- restart db alone; api must report degraded, then recover ---
docker compose -f "$(dirname "${BASH_SOURCE[0]}")/../docker-compose.yml" restart db >/dev/null 2>&1

saw_degraded=0
for _ in $(seq 1 10); do
  code=$(curl -s --max-time 1 -o /dev/null -w '%{http_code}' "${API_BASE}/health" 2>/dev/null || echo "000")
  if [ "$code" = "503" ]; then
    saw_degraded=1
    break
  fi
  sleep 1
done
if [ "$saw_degraded" -eq 1 ]; then
  ok "api reports 503 degraded while db is restarting"
else
  bad "api reports 503 degraded while db is restarting" "never observed a 503 in the polling window"
fi

api_reconnected=0
for _ in $(seq 1 30); do
  if curl -sf --max-time 1 "${API_BASE}/health" 2>/dev/null | grep -q '"database":"up"'; then
    api_reconnected=1
    break
  fi
  sleep 1
done
if [ "$api_reconnected" -eq 1 ]; then
  ok "api reconnects and reports database up within 30s of db's restart"
else
  bad "api reconnects and reports database up within 30s of db's restart" "still not reconnected after 30s"
fi

########################################
section "Summary"
########################################
printf 'passed: %d\nfailed: %d\n' "$passed" "$failed"
if [ "$failed" -ne 0 ]; then
  printf '\nVERIFICATION FAILED\n'
  exit 1
fi
printf '\nVERIFICATION PASSED\n'
