# NutriTrack REST API

Python CRUD middle layer between clients and the NutriTrack Postgres database. Implements
[AGENT_TEAM_CONTRACTS.md](../../plans/AGENT_TEAM_CONTRACTS.md) §3 exactly.

- FastAPI + uvicorn, `redirect_slashes=False` (no trailing slashes on any endpoint)
- psycopg 3 + `psycopg_pool`, no ORM — repository pattern, parameterized SQL only
- Pydantic v2 request/response models; `Literal` enums mirroring the database CHECK sets

## Environment variables

| Variable | Default | Purpose |
|----------|---------|---------|
| `DATABASE_URL` | `postgresql://nutritrack:nutritrack@localhost:5433/nutritrack` | Runtime database |
| `DATABASE_URL_TEST` | `postgresql://nutritrack:nutritrack@localhost:5433/nutritrack_test` | Test database used by the integration suite |

Defaults match contracts §1 (the `nutritrack-db` container on host port 5433). No secrets are
hardcoded — override both via the environment for any non-dev database.

## Setup

```bash
cd server/api
python3.12 -m venv .venv && . .venv/bin/activate
pip install -e ".[dev]"
```

## Run

```bash
uvicorn app.main:app --port 8000
curl -s localhost:8000/health   # {"status":"ok","database":"up"}
```

Interactive docs are at `http://localhost:8000/docs`.

## Test

Integration tests need a reachable `DATABASE_URL_TEST` database; they create the schema on first
run and truncate every table between tests. Unit tests need no database.

```bash
pytest --cov=app --cov-fail-under=80
```

To run against a throwaway database instead of the shared container:

```bash
docker run -d --name nutritrack-api-devdb \
  -e POSTGRES_USER=nutritrack -e POSTGRES_PASSWORD=nutritrack -e POSTGRES_DB=nutritrack \
  -p 5434:5432 postgres:16-alpine
docker exec nutritrack-api-devdb psql -U nutritrack -d postgres -c "CREATE DATABASE nutritrack_test"

DATABASE_URL_TEST=postgresql://nutritrack:nutritrack@localhost:5434/nutritrack_test pytest
```

`tests/schema.sql` is a verbatim copy of the contracts §2 DDL, used only to bootstrap such a
throwaway database. The database agent owns the authoritative migrations under `server/db/`.

## Endpoints

| Resource | Endpoints |
|----------|-----------|
| Health | `GET /health` |
| Foods | `GET|POST /api/v1/foods`, `GET|PUT|DELETE /api/v1/foods/{id}` |
| Recipe ingredients | `GET|PUT /api/v1/foods/{id}/ingredients` |
| Food entries | `GET /api/v1/food-entries?date=`, `POST /api/v1/food-entries`, `GET|PUT|DELETE /api/v1/food-entries/{id}` |
| Workout entries | `GET /api/v1/workout-entries?date=`, `POST /api/v1/workout-entries`, `GET|PUT|DELETE /api/v1/workout-entries/{id}` |
| Daily snapshots | `GET /api/v1/daily-snapshots?start=&end=`, `GET|PUT|DELETE /api/v1/daily-snapshots/{date}` |
| Quick picks | `GET|POST /api/v1/quick-picks`, `DELETE /api/v1/quick-picks?food_name=&meal_category=` |

### Nutrition snapshot rule

On `POST`/`PUT` of a food entry: if all 12 nutrition fields are omitted, per-serving values are
copied from the `food_list` row matching `food_name` (0 when there is no match or the column is
null). If any field is provided, `food_list` is not consulted and omitted fields become 0.
