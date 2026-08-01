#!/usr/bin/env bash
# Flyway-style migration runner for NutriTrack (bash + psql, no Java).
#
#   migrate.sh <database>
#
# Applies every pending <migrations>/V<n>__<desc>.sql in ascending version order,
# one transaction per migration, recording each in the schema_history table.
# Validates the sha256 of already-applied migrations and hard-fails on any mismatch.
# Idempotent: with nothing pending it is a no-op and exits 0.
#
# Connection comes from the standard libpq env vars (PGHOST, PGPORT, PGUSER,
# PGPASSWORD). From the host:
#   PGHOST=localhost PGPORT=5433 PGUSER=nutritrack PGPASSWORD=nutritrack ./migrate.sh nutritrack
#
# Override the migrations directory with MIGRATIONS_DIR.
set -Eeuo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
MIGRATIONS_DIR="${MIGRATIONS_DIR:-$SCRIPT_DIR/../migrations}"

DB="${1:-}"
if [ -z "$DB" ]; then
  echo "usage: $(basename "$0") <database>" >&2
  exit 2
fi
if [ ! -d "$MIGRATIONS_DIR" ]; then
  echo "[migrate] $DB: migrations directory not found: $MIGRATIONS_DIR" >&2
  exit 2
fi

log() { printf '[migrate] %s: %s\n' "$DB" "$*"; }
die() { printf '[migrate] %s: ERROR %s\n' "$DB" "$*" >&2; exit 1; }

psql_run() { psql -X -q -v ON_ERROR_STOP=1 -d "$DB" "$@"; }
psql_val() { psql -X -q -A -t -v ON_ERROR_STOP=1 -d "$DB" -c "$1"; }

sha256_of() {
  if command -v sha256sum >/dev/null 2>&1; then
    sha256sum "$1" | awk '{print $1}'
  else
    shasum -a 256 "$1" | awk '{print $1}'
  fi
}

version_of()     { basename "$1" | sed -E 's/^V([0-9]+)__.*/\1/'; }
description_of() { basename "$1" | sed -E 's/^V[0-9]+__//; s/\.sql$//; s/_/ /g'; }

history_upsert_sql() { # version description checksum success
  printf "INSERT INTO schema_history (version, description, checksum, applied_at, success)
VALUES (%s, \$hist\$%s\$hist\$, '%s', now(), %s)
ON CONFLICT (version) DO UPDATE
  SET description = EXCLUDED.description,
      checksum    = EXCLUDED.checksum,
      applied_at  = EXCLUDED.applied_at,
      success     = EXCLUDED.success;\n" "$1" "$2" "$3" "$4"
}

# 1. History table
psql_run -c "SET client_min_messages = warning;
CREATE TABLE IF NOT EXISTS schema_history (
    version     INTEGER PRIMARY KEY,
    description TEXT NOT NULL,
    checksum    TEXT NOT NULL,
    applied_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    success     BOOLEAN NOT NULL
);"

# 2. Validate filenames, then order files by ascending version
found=0
for file in "$MIGRATIONS_DIR"/V*.sql; do
  [ -e "$file" ] || continue
  base="$(basename "$file")"
  case "$base" in
    V[0-9]*__?*.sql) : ;;
    *) die "malformed migration filename: $base (expected V<n>__<description>.sql)" ;;
  esac
  printf '%s' "$(version_of "$file")" | grep -Eq '^[0-9]+$' \
    || die "malformed migration version in filename: $base"
  found=$((found + 1))
done
[ "$found" -gt 0 ] || die "no migration files found in $MIGRATIONS_DIR"

ordered=""
while IFS= read -r line; do
  ordered="$ordered$line"$'\n'
done < <(
  for file in "$MIGRATIONS_DIR"/V*.sql; do
    [ -e "$file" ] || continue
    printf '%s\t%s\n' "$(version_of "$file")" "$file"
  done | sort -n -k1,1
)

# 3. Validate checksums of applied migrations; apply pending ones
applied_versions=" $(psql_val "SELECT version FROM schema_history WHERE success" | tr '\n' ' ') "
pending=0

while IFS=$'\t' read -r version file; do
  [ -n "${version:-}" ] || continue
  base="$(basename "$file")"
  description="$(description_of "$file")"
  checksum="$(sha256_of "$file")"

  case "$applied_versions" in
    *" $version "*)
      recorded="$(psql_val "SELECT checksum FROM schema_history WHERE version = $version")"
      if [ "$recorded" != "$checksum" ]; then
        die "checksum mismatch for V$version ($base): recorded $recorded, file $checksum.
      Applied migrations are immutable — revert the edit and add a new V$((version + 1))__*.sql instead."
      fi
      continue
      ;;
  esac

  log "applying V$version — $description"
  # Migration DDL and its history row commit together, in one transaction.
  if ! { cat "$file"; echo; history_upsert_sql "$version" "$description" "$checksum" true; } \
       | psql_run --single-transaction -f -; then
    history_upsert_sql "$version" "$description" "$checksum" false | psql_run -f - || true
    die "V$version ($base) failed and was rolled back"
  fi
  pending=$((pending + 1))
done <<EOF
$ordered
EOF

current="$(psql_val "SELECT COALESCE(max(version), 0) FROM schema_history WHERE success")"
if [ "$pending" -eq 0 ]; then
  log "nothing to migrate (schema up to date at V$current)"
else
  log "applied $pending migration(s); schema now at V$current"
fi
