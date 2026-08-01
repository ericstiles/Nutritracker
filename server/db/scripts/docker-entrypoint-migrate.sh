#!/usr/bin/env bash
# Container entrypoint wrapper: hands off to the stock postgres entrypoint, and in the
# background waits for the server to accept TCP connections and then runs the (idempotent)
# migration runner against both databases.
#
# On first boot initdb/001_create_databases.sh has already migrated; this re-run is a no-op.
# On every subsequent boot (existing data volume, rebuilt image) initdb scripts do NOT run,
# so this is what keeps a restarted container self-migrating.
#
# Readiness is gated on TCP deliberately: the temporary server the stock entrypoint uses
# while running initdb scripts listens on the unix socket only, so gating on TCP guarantees
# we never race the first-boot migration.
set -Eeuo pipefail

MAIN_DB="${POSTGRES_DB:-nutritrack}"
TEST_DB="${POSTGRES_TEST_DB:-nutritrack_test}"
MIGRATE="/opt/nutritrack/scripts/migrate.sh"

startup_migrate() {
  export PGUSER="${POSTGRES_USER:-postgres}"
  export PGHOST=/var/run/postgresql   # local socket: trust auth, no password needed
  local port="${PGPORT:-5432}"

  local i
  for i in $(seq 1 120); do
    if pg_isready -q -h 127.0.0.1 -p "$port" -U "$PGUSER" -d "$MAIN_DB" >/dev/null 2>&1; then
      break
    fi
    sleep 1
  done

  if ! pg_isready -q -h 127.0.0.1 -p "$port" -U "$PGUSER" -d "$MAIN_DB" >/dev/null 2>&1; then
    echo "[startup-migrate] ERROR postgres did not accept TCP connections in time; skipping migration" >&2
    return 1
  fi

  if [ "$(psql -X -A -t -d postgres -c "SELECT 1 FROM pg_database WHERE datname = '$TEST_DB'")" != "1" ]; then
    echo "[startup-migrate] creating database $TEST_DB"
    psql -X -q -v ON_ERROR_STOP=1 -d postgres -c "CREATE DATABASE $TEST_DB OWNER $PGUSER"
  fi

  "$MIGRATE" "$MAIN_DB"
  "$MIGRATE" "$TEST_DB"
}

if [ "${1:-}" = "postgres" ]; then
  {
    if ! startup_migrate; then
      echo "[startup-migrate] ERROR startup migration FAILED — the database is running but its schema may be out of date" >&2
    fi
  } &
fi

exec docker-entrypoint.sh "$@"
