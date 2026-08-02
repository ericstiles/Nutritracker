#!/usr/bin/env bash
# Build and start the NutriTrack Postgres container, then wait until it is migrated and ready.
#
#   db-up.sh [--recreate]
#
# --recreate  remove and recreate the container (the data volume is kept)
set -Eeuo pipefail

DB_DIR="$(cd "$(dirname "$0")/.." && pwd)"
IMAGE="${IMAGE:-nutritrack-db}"
CONTAINER="${CONTAINER_NAME:-nutritrack-db}"
VOLUME="${VOLUME_NAME:-nutritrack-db-data}"
HOST_PORT="${HOST_PORT:-5433}"
DB_USER="${POSTGRES_USER:-nutritrack}"
DB_PASSWORD="${POSTGRES_PASSWORD:-nutritrack}"
MAIN_DB="${POSTGRES_DB:-nutritrack}"
TEST_DB="${POSTGRES_TEST_DB:-nutritrack_test}"

recreate=false
[ "${1:-}" = "--recreate" ] && recreate=true

log() { printf '[db-up] %s\n' "$*"; }

if command -v colima >/dev/null 2>&1; then
  colima status >/dev/null 2>&1 || { log "starting colima"; colima start; }
fi

log "building image $IMAGE"
docker build -q -t "$IMAGE" "$DB_DIR" >/dev/null

if [ "$recreate" = true ] && docker container inspect "$CONTAINER" >/dev/null 2>&1; then
  log "removing existing container $CONTAINER (volume $VOLUME kept)"
  docker rm -f "$CONTAINER" >/dev/null
fi

if docker container inspect "$CONTAINER" >/dev/null 2>&1; then
  if [ "$(docker container inspect -f '{{.State.Running}}' "$CONTAINER")" = "true" ]; then
    log "container $CONTAINER already running"
  else
    log "starting existing container $CONTAINER"
    docker start "$CONTAINER" >/dev/null
  fi
else
  log "creating container $CONTAINER on host port $HOST_PORT"
  docker run -d \
    --name "$CONTAINER" \
    --restart unless-stopped \
    -e POSTGRES_PASSWORD="$DB_PASSWORD" \
    -p "$HOST_PORT:5432" \
    -v "$VOLUME:/var/lib/postgresql/data" \
    "$IMAGE" >/dev/null
fi

log "waiting for postgres to accept connections"
ready=false
for _ in $(seq 1 120); do
  if docker exec "$CONTAINER" pg_isready -q -h 127.0.0.1 -U "$DB_USER" -d "$MAIN_DB" >/dev/null 2>&1; then
    ready=true
    break
  fi
  sleep 1
done
[ "$ready" = true ] || { log "ERROR postgres never became ready"; docker logs --tail 40 "$CONTAINER"; exit 1; }

log "waiting for the startup migration to finish"
migrated=false
for _ in $(seq 1 120); do
  main_v=$(docker exec "$CONTAINER" psql -X -A -t -U "$DB_USER" -d "$MAIN_DB" \
    -c "SELECT COALESCE(max(version), 0) FROM schema_history WHERE success" 2>/dev/null || echo 0)
  test_v=$(docker exec "$CONTAINER" psql -X -A -t -U "$DB_USER" -d "$TEST_DB" \
    -c "SELECT COALESCE(max(version), 0) FROM schema_history WHERE success" 2>/dev/null || echo 0)
  if [ "${main_v:-0}" -ge 1 ] && [ "${test_v:-0}" -ge 1 ]; then
    migrated=true
    break
  fi
  sleep 1
done
[ "$migrated" = true ] || { log "ERROR databases were not migrated"; docker logs --tail 40 "$CONTAINER"; exit 1; }

log "ready — $MAIN_DB at V$main_v, $TEST_DB at V$test_v"
log "DATABASE_URL=postgresql://$DB_USER:$DB_PASSWORD@localhost:$HOST_PORT/$MAIN_DB"
log "DATABASE_URL_TEST=postgresql://$DB_USER:$DB_PASSWORD@localhost:$HOST_PORT/$TEST_DB"
