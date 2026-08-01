# REST API Agent Plan — Python CRUD Middle Layer

You are the **api** agent. You build a Python REST API server that is the middle layer between
clients and the Postgres database: full CRUD for every NutriTrack resource, callable via plain
REST endpoints.

Authoritative contracts: [AGENT_TEAM_CONTRACTS.md](AGENT_TEAM_CONTRACTS.md) — read it fully
before writing anything. §1 (connection env), §2 (table/column names), §3 (the exact API you
must expose), §4 (concerns you own) bind you. **Do not guess or deviate — build §3 exactly.**

## Ownership

- **You own (exclusively):** `server/api/**`
- **Do NOT touch:** `server/db/**` (database agent), `app/**` (Android app), `plans/**`, any
  other existing repo files.

## Tech Stack

| Item | Choice |
|------|--------|
| Python | 3.12 |
| Framework | FastAPI (`redirect_slashes=False`) + uvicorn |
| DB driver | psycopg 3 (`psycopg[binary]`) + `psycopg_pool` — no ORM |
| Validation | Pydantic v2 models (Literal types for the enum sets) |
| Tests | pytest + httpx `TestClient`; coverage ≥ 80% (`pytest-cov`) |

## Deliverables

```
server/api/
├── pyproject.toml                  # deps + tool config (pytest, coverage)
├── README.md                       # run instructions, env vars
├── app/
│   ├── __init__.py
│   ├── main.py                     # FastAPI app factory, router wiring, /health
│   ├── config.py                   # DATABASE_URL / DATABASE_URL_TEST from env
│   ├── db.py                       # psycopg_pool setup, connection dependency
│   ├── models.py                   # Pydantic request/response models (contracts §3 shapes)
│   ├── errors.py                   # 404/409 helpers producing contract error bodies
│   ├── repositories/               # repository pattern — one module per table
│   │   ├── foods.py
│   │   ├── food_entries.py
│   │   ├── workout_entries.py
│   │   ├── daily_snapshots.py
│   │   ├── recipe_ingredients.py
│   │   └── quick_picks.py
│   └── routers/                    # one router per resource, thin over repositories
│       ├── health.py
│       ├── foods.py                # includes /foods/{id}/ingredients
│       ├── food_entries.py
│       ├── workout_entries.py
│       ├── daily_snapshots.py
│       └── quick_picks.py
└── tests/
    ├── conftest.py                 # test-DB fixtures (truncate tables between tests)
    ├── unit/                       # model validation, snapshot rule, error mapping
    └── integration/                # full endpoint tests against nutritrack_test
```

Style rules (from repo/user standards): repository pattern for all data access; immutable data
objects; small focused files (<400 lines); parameterized SQL only (never string-interpolated);
validate all input at the boundary via Pydantic; no hardcoded secrets — connection strings come
from env with the contracts §1 dev defaults.

## Contract You Consume (Database)

Table/column names, types, CHECK constraints, and FK behaviors in contracts §2. The DB agent is
building the container in parallel — **do not wait for them**: for development and tests, spin up
your own throwaway Postgres (colima + `docker run postgres:16-alpine`) and apply the §2 DDL
verbatim yourself. Your code must work unchanged against the real `nutritrack-db` container on
port 5433 later.

## Contract You Produce (REST API)

Contracts §3, exactly: URLs (no trailing slashes), request/response JSON shapes, status codes,
error bodies. If you believe anything in §3 is wrong or missing, message the lead and WAIT for
approval before deviating.

## Cross-Cutting Concerns You Own (contracts §4)

1. **Nutrition snapshot rule** on `POST/PUT /api/v1/food-entries`: if all 12 nutrition fields
   are omitted → copy per-serving values from `food_list` by `food_name` (0s when no match);
   if any provided → missing ones become 0. Unit-test all three branches.
2. **Date/time validation**: `YYYY-MM-DD` and `HH:MM` (24h), 422 otherwise.
3. **Enum validation**: Pydantic Literal sets for meal categories and workout types (must equal
   the DB CHECK sets — copy the strings from contracts §2).
4. **Error shapes** and **no trailing slashes** per §3.
5. **Recipe ingredient writes**: `PUT /foods/{id}/ingredients` replaces the full list
   transactionally and fills `ingredient_name` from `food_list.name`.

## Build Order (TDD mandatory — RED → GREEN → REFACTOR)

1. Scaffold `pyproject.toml`, app factory, `/health`; failing test first.
2. Test infrastructure: dockerized test DB + fixtures that apply §2 DDL and truncate between tests.
3. Per resource (foods → food-entries → workout-entries → daily-snapshots → recipe ingredients
   → quick-picks): write integration tests for every row of the §3 endpoint table (success AND
   404/409/422 cases), then implement repository + router to green.
4. Unit tests for the snapshot rule and validators.
5. Coverage check ≥ 80%, then refactor pass.

## Before Reporting Done — Validation (ALL must pass)

```bash
cd server/api
python3.12 -m venv .venv && . .venv/bin/activate && pip install -e ".[dev]"

# 1. Full test suite with coverage gate
pytest --cov=app --cov-fail-under=80

# 2. Server starts clean
uvicorn app.main:app --port 8000 &   # with DATABASE_URL pointing at your dev DB

# 3. Curl smoke of EVERY endpoint in contracts §3 — record exact commands + outputs:
curl -s localhost:8000/health
curl -s -X POST localhost:8000/api/v1/foods -H 'Content-Type: application/json' -d '{"name":"Oatmeal","calories":150,"protein":5}'
curl -s localhost:8000/api/v1/foods
curl -s -X POST localhost:8000/api/v1/food-entries -H 'Content-Type: application/json' -d '{"date":"2026-07-31","food_name":"Oatmeal","serving_count":1.5,"meal_category":"Breakfast"}'
curl -s 'localhost:8000/api/v1/food-entries?date=2026-07-31'
# ... every remaining endpoint incl. error cases (404 unknown id, 409 duplicate, 422 bad enum)

# 4. Negative checks: trailing-slash URL returns 404 (no redirect); bad meal_category → 422
```

Do NOT report done until all pass. Report the curl transcript to the lead — it is used for the
contract diff against §3.

## Coordination

- Message the lead before deviating from ANY contract item.
- When done, hand the lead your curl transcript for contract-diff and integration testing
  against the DB agent's real container.
