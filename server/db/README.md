# NutriTrack Postgres Database

Postgres 16 running in Docker under [colima](https://github.com/abiosoft/colima), with
Flyway-style versioned migrations applied by a plain bash + `psql` runner (no Java).

Schema and connection details are defined by
[`plans/AGENT_TEAM_CONTRACTS.md`](../../plans/AGENT_TEAM_CONTRACTS.md) §1, §2 and §2a.
Everything here mirrors the Android app's SQLite V6 schema.

## Prerequisites

| Tool | Why | Install |
|------|-----|---------|
| colima | the VM the Docker daemon runs in | `brew install colima` |
| Docker CLI | builds and runs the container | `brew install docker` |
| `psql` client on the host | required by `smoke-test.sh`, and the usual way to poke at the database | `brew install libpq && brew link --force libpq` |

The scripts run `colima start` for you if colima is installed but not running — they do not
install anything. Check all three at once:

```bash
colima version && docker --version && psql --version
```

## Quick start

The commands below are written relative to the **repository root** (the directory containing
`server/`), so run them from there. The scripts themselves resolve their own location, so
calling one by its absolute path works from any directory.

```bash
server/db/scripts/db-up.sh          # colima + build + run + migrate, waits until ready
server/db/scripts/smoke-test.sh     # full validation suite (exits non-zero on failure)
server/db/scripts/db-down.sh        # stop and remove the container (keeps data)
```

`db-up.sh` is safe to re-run: it starts an existing container or creates a new one, and only
returns once both databases report a successfully applied migration version.

The container is created with `--restart unless-stopped`, so once it exists it comes back by
itself after a machine reboot or a `colima start`. That is usually what you want from a dev
database; `db-down.sh` is what actually stops it for good.

| Flag | Effect |
|------|--------|
| `db-up.sh --recreate` | remove and recreate the container; the data volume is kept |
| `db-down.sh --volumes` | also delete the `nutritrack-db-data` volume — **destroys all data** |

`docker-compose.yml` is an equivalent convenience path (`docker compose up -d` from this
directory); the Dockerfile plus the scripts above are the supported route. This standalone file
publishes the database's port (`5433:5432`) on purpose, for direct host access during development.

## Running the full stack with Docker Compose

To run the database together with the REST API, with the database's port **not** published to
the host at all, use [`server/docker-compose.yml`](../docker-compose.yml) (one level up) instead
of this file:

```bash
cd server
docker compose up -d --build
```

See [`server/api/README.md`](../api/README.md#running-the-full-stack-with-docker-compose) and
[`specs/079-docker-network-isolation/quickstart.md`](../../specs/079-docker-network-isolation/quickstart.md)
for details. Don't run both compose files at once — they share the same container name
(`nutritrack-db`) and data volume (`nutritrack-db-data`).

## Connection

| Item | Value |
|------|-------|
| Container runtime | Docker via colima (`colima status \|\| colima start`) |
| Image | Built from `server/db/Dockerfile`, base `postgres:16-alpine` |
| Container name | `nutritrack-db` |
| Host port | **5433** (avoids clashing with any local Postgres on 5432) |
| Container port | 5432 |
| Database | `nutritrack` |
| User / password | `nutritrack` / from env `POSTGRES_PASSWORD` (dev default `nutritrack`) |
| API connection env | `DATABASE_URL=postgresql://nutritrack:nutritrack@localhost:5433/nutritrack` |
| API test database | `nutritrack_test` (`DATABASE_URL_TEST=postgresql://nutritrack:nutritrack@localhost:5433/nutritrack_test`) |
| Data volume | `nutritrack-db-data` |

```bash
psql postgresql://nutritrack:nutritrack@localhost:5433/nutritrack
```

The dev-default password is the only credential baked into the image. Override it for any
non-local use:

```bash
POSTGRES_PASSWORD='…' server/db/scripts/db-up.sh --recreate
```

`nutritrack_test` is schema-identical to `nutritrack` and exists for the API's test suite to
wipe and repopulate freely.

## Layout

```text
server/db/
├── Dockerfile                            # FROM postgres:16-alpine
├── docker-compose.yml
├── migrations/
│   └── V1__initial_schema.sql            # the 6 application tables
├── initdb/
│   └── 001_create_databases.sh           # first boot: create nutritrack_test, migrate both
├── scripts/
│   ├── migrate.sh                        # the migration runner
│   ├── docker-entrypoint-migrate.sh      # every boot: re-runs the runner in the background
│   ├── db-up.sh
│   ├── db-down.sh
│   └── smoke-test.sh
└── README.md
```

## Schema

Six application tables, all defined in `V1__initial_schema.sql`:

| Table | Notes |
|-------|-------|
| `food_list` | master food list; `name` UNIQUE, `is_recipe` flag |
| `food_entries` | per-date entries with the 12 nutrition columns snapshotted at log time; deliberately **not** FK'd to `food_list` |
| `workout_entries` | `value` is TEXT (miles, minutes, counts, or free text); `time` is nullable `HH:MM` |
| `daily_snapshots` | `date` is the primary key — one row per day, upsert semantics |
| `recipe_ingredients` | recipe deletion CASCADEs; deleting a food used as an ingredient is RESTRICTed |
| `meal_quick_picks` | composite PK `(food_name, meal_category)` |

Plus `schema_history`, which the runner maintains.

CHECK-constrained enum values (exact display-label strings, enforced in both this layer and the
API's Pydantic models):

- `meal_category` ∈ `Breakfast`, `Snack 1`, `Lunch`, `Snack 2`, `Dinner`, `Snack 3`
- `workout_type` ∈ `Walking`, `Elliptical`, `Workout`, `Pilates`, `Burpees`,
  `Quick Rep Pushup`, `Quick Rep Light Squat`

The 12 nutrition columns, in order: `calories, fat_calories, protein, total_fat, sat_fat,
carbohydrates, net_carbs, fiber, sugar, cholesterol, sodium, potassium`.

## Migration workflow

Migrations are `migrations/V<n>__<description>.sql`, applied in ascending version order.
**Applied migration files are immutable** — the runner stores each file's sha256 in
`schema_history` and hard-fails if a file it already applied has changed. To change the schema,
add the next version:

```bash
$EDITOR server/db/migrations/V2__add_something.sql

# apply to the running container from the host
PGHOST=localhost PGPORT=5433 PGUSER=nutritrack PGPASSWORD=nutritrack \
  server/db/scripts/migrate.sh nutritrack
PGHOST=localhost PGPORT=5433 PGUSER=nutritrack PGPASSWORD=nutritrack \
  server/db/scripts/migrate.sh nutritrack_test
```

No image rebuild is needed to apply a migration to a running container. Rebuilding is what
bakes the new file into the image so that fresh containers start up already migrated.

### What the runner guarantees

- Creates `schema_history` if absent: `version` (PK), `description`, `checksum`, `applied_at`, `success`.
- Validates the checksum of every already-applied migration before doing anything; a mismatch is
  a hard failure with a non-zero exit.
- Applies each pending migration and writes its history row **in a single transaction**, so a
  failed migration rolls back completely and is recorded with `success = false`; fixing the file
  and re-running retries it.
- Is idempotent — with nothing pending it prints `nothing to migrate` and exits 0.

### When migrations run

| Moment | Mechanism |
|--------|-----------|
| First boot (empty data volume) | `initdb/001_create_databases.sh` creates `nutritrack_test` and migrates both databases |
| Every boot, including restarts and rebuilt images | `docker-entrypoint-migrate.sh` waits for the server to accept TCP connections, then re-runs the runner against both databases |
| On demand | `scripts/migrate.sh <database>` from the host |

The startup wrapper gates on TCP rather than the unix socket on purpose: the temporary server
the stock postgres entrypoint uses while running `initdb` scripts listens on the socket only, so
gating on TCP guarantees the startup runner can never race the first-boot migration.

## Validation

`scripts/smoke-test.sh` is the acceptance suite and exits non-zero on any failure. It builds the
image, brings the container up, and asserts: both databases have all 7 tables; `schema_history`
records V1 with a checksum matching the file on disk; every CHECK, UNIQUE, CASCADE and RESTRICT
constraint behaves; a full CRUD round-trip on all 6 tables; runner idempotency; checksum
tamper-detection; and that data plus a no-op migration survive `docker restart`.

## Troubleshooting

| Symptom | Fix |
|---------|-----|
| `Cannot connect to the Docker daemon` | `colima start` (all scripts do this automatically) |
| `psql: command not found` | install the client: `brew install libpq && brew link --force libpq` |
| `db-up.sh: no such file or directory` | you are not at the repository root — the script paths are relative to it |
| Container is back after a reboot | expected: it runs with `--restart unless-stopped`; use `db-down.sh` to remove it |
| Port 5433 already allocated | another `nutritrack-db` is running: `docker ps`, then `db-down.sh` |
| `checksum mismatch for V<n>` | an applied migration file was edited — restore it and add a new version instead |
| Container is up but tables are missing | check `docker logs nutritrack-db` for `[migrate]` / `[startup-migrate]` errors |
| Want a genuinely clean slate | `db-down.sh --volumes && db-up.sh` |
