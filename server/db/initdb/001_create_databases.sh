#!/usr/bin/env bash
# Runs once, on first boot, against the temporary init server (unix socket, trust auth).
# Creates the API test database alongside the main one (which POSTGRES_DB already made)
# and migrates both to the latest schema version.
set -Eeuo pipefail

MAIN_DB="${POSTGRES_DB:-nutritrack}"
TEST_DB="${POSTGRES_TEST_DB:-nutritrack_test}"
export PGUSER="${POSTGRES_USER:-postgres}"

if [ "$(psql -X -A -t -d postgres -c "SELECT 1 FROM pg_database WHERE datname = '$TEST_DB'")" != "1" ]; then
  echo "[initdb] creating database $TEST_DB"
  psql -X -q -v ON_ERROR_STOP=1 -d postgres -c "CREATE DATABASE $TEST_DB OWNER $PGUSER"
fi

/opt/nutritrack/scripts/migrate.sh "$MAIN_DB"
/opt/nutritrack/scripts/migrate.sh "$TEST_DB"
