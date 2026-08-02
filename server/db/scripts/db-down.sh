#!/usr/bin/env bash
# Stop and remove the NutriTrack Postgres container.
#
#   db-down.sh [--volumes]
#
# --volumes  ALSO delete the data volume (destroys all data — not the default)
set -Eeuo pipefail

CONTAINER="${CONTAINER_NAME:-nutritrack-db}"
VOLUME="${VOLUME_NAME:-nutritrack-db-data}"

log() { printf '[db-down] %s\n' "$*"; }

if command -v colima >/dev/null 2>&1; then
  colima status >/dev/null 2>&1 || { log "colima is not running; nothing to stop"; exit 0; }
fi

if docker container inspect "$CONTAINER" >/dev/null 2>&1; then
  log "removing container $CONTAINER"
  docker rm -f "$CONTAINER" >/dev/null
else
  log "container $CONTAINER does not exist"
fi

if [ "${1:-}" = "--volumes" ]; then
  if docker volume inspect "$VOLUME" >/dev/null 2>&1; then
    log "deleting data volume $VOLUME"
    docker volume rm "$VOLUME" >/dev/null
  else
    log "volume $VOLUME does not exist"
  fi
else
  log "data volume $VOLUME kept (pass --volumes to delete it)"
fi
