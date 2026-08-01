# Database Agent Plan — Postgres in Colima with Flyway-style Migrations

You are the **database** agent. You design and implement a Postgres 16 database, running in
Docker under **colima**, that supports all existing NutriTrack functionality, with Flyway-style
schema versioning.

Authoritative contracts: [AGENT_TEAM_CONTRACTS.md](AGENT_TEAM_CONTRACTS.md) — read it fully
before writing anything. §1 (runtime/connection), §2 (DDL), §2a (schema versioning) bind you.

## Ownership

- **You own (exclusively):** `server/db/**`
- **Do NOT touch:** `server/api/**` (API agent), `app/**` (Android app), `plans/**`, any other
  existing repo files.

## Deliverables

```
server/db/
├── Dockerfile                      # FROM postgres:16-alpine
├── docker-compose.yml              # optional convenience; Dockerfile is the requirement
├── migrations/
│   └── V1__initial_schema.sql      # exact DDL from contracts §2
├── scripts/
│   ├── migrate.sh                  # Flyway-style runner per contracts §2a
│   ├── db-up.sh                    # colima start (if needed) + build + run container
│   ├── db-down.sh                  # stop/remove container
│   └── smoke-test.sh               # validation suite (below)
├── initdb/
│   └── 001_create_databases.sh     # creates nutritrack + nutritrack_test, runs migrate.sh
└── README.md                       # how to run; env vars; migration workflow
```

Key requirements:

1. **Dockerfile** based on `postgres:16-alpine`; copies `migrations/`, `scripts/migrate.sh`, and
   `initdb/` into the image. First boot creates `nutritrack` and `nutritrack_test` and migrates
   both; subsequent boots re-run the (idempotent) runner so a rebuilt container self-migrates.
2. **migrate.sh** implements the §2a contract exactly: `schema_history` table, sha256 checksum
   validation of applied files, ascending order, one transaction per migration, idempotent.
   Usage: `migrate.sh <dbname>`; must also work from the host
   (`PGHOST=localhost PGPORT=5433 ...`) for future migrations without a rebuild.
3. **V1__initial_schema.sql** is byte-for-byte the DDL in contracts §2 (all 6 tables, CHECK
   constraints, indexes, FK behaviors: recipe cascade / ingredient RESTRICT).
4. **Colima:** every script that needs Docker first does `colima status >/dev/null 2>&1 || colima start`.
5. Host port **5433**, container name `nutritrack-db`, env per contracts §1. No secrets baked
   into the image beyond the dev-default password (overridable via `POSTGRES_PASSWORD`).

## Contract You Produce

The running database itself IS your contract (§1 + §2 + §2a). The API agent builds against it
without waiting for you — so any deviation from the DDL breaks them silently. **Do not rename,
retype, or add columns without lead approval.**

## Cross-Cutting Concerns You Own

- Enum CHECK constraints (meal categories, workout types) — exact strings from contracts §2.
- Port/env conventions documented in `server/db/README.md` (§1 table verbatim).
- `nutritrack_test` database existing and schema-identical (API agent's tests depend on it).

## Suggested Build Order (TDD-flavored)

1. Write `smoke-test.sh` assertions FIRST (they are your failing tests).
2. `migrate.sh` + `V1__initial_schema.sql`; prove the runner works against a throwaway container.
3. Dockerfile + initdb wiring; prove first-boot and restart paths both migrate.
4. `db-up.sh` / `db-down.sh`; README.

## Before Reporting Done — Validation (ALL must pass)

Run via `server/db/scripts/smoke-test.sh` (exit non-zero on any failure):

```bash
# 1. Runtime
colima status || colima start
docker build -t nutritrack-db server/db
server/db/scripts/db-up.sh          # container healthy (pg_isready)

# 2. Schema present in both DBs
psql "postgresql://nutritrack:nutritrack@localhost:5433/nutritrack" -c '\dt'
#    → food_list, food_entries, workout_entries, daily_snapshots,
#      recipe_ingredients, meal_quick_picks, schema_history
psql ".../nutritrack_test" -c '\dt'   # same 7 tables

# 3. schema_history shows V1 applied with success=true and a checksum

# 4. Constraint behavior
#    - INSERT food_entries with meal_category='Brunch' → fails (CHECK)
#    - INSERT workout_entries with workout_type='Yoga' → fails (CHECK)
#    - INSERT duplicate food_list.name → fails (UNIQUE)
#    - DELETE recipe food row → its recipe_ingredients rows cascade away
#    - DELETE food referenced as ingredient → fails (RESTRICT)

# 5. CRUD round-trip on every table (INSERT, SELECT, UPDATE, DELETE)

# 6. Idempotency: re-run migrate.sh → "nothing to migrate", exit 0
#    Tamper test: modify a copy of V1 file → runner hard-fails on checksum

# 7. Restart survival: docker restart nutritrack-db → data still present, runner no-ops
```

Do NOT report done until every step passes. Report the smoke-test output to the lead.

## Coordination

- Message the lead if any contract item proves wrong or infeasible — WAIT for approval before
  deviating.
- Notify the lead when the container is up and validated so integration testing can start.
- The API agent consumes your database; expect their integration feedback relayed via the lead.
