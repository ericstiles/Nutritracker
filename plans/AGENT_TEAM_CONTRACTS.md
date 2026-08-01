# Agent Team Contracts — Postgres DB + Python REST API

**Authoritative integration contracts.** Both agents MUST build to these exactly. Any deviation
requires lead approval BEFORE changing. Authored by the lead from the Android app's SQLite V6
schema (`app/src/main/java/com/nutritrack/app/db/migrations/`).

Related plans: [DATABASE_AGENT_PLAN.md](DATABASE_AGENT_PLAN.md), [REST_API_AGENT_PLAN.md](REST_API_AGENT_PLAN.md)

---

## 1. Runtime & Connection Contract

| Item | Value |
|------|-------|
| Container runtime | Docker via **colima** (`colima status \|\| colima start`) |
| Image | Built from `server/db/Dockerfile`, base `postgres:16-alpine` |
| Container name | `nutritrack-db` |
| Host port | **5433** (avoids clashing with any local Postgres on 5432) |
| Container port | 5432 |
| Database | `nutritrack` |
| User / password | `nutritrack` / from env `POSTGRES_PASSWORD` (dev default `nutritrack`) |
| API connection env | `DATABASE_URL=postgresql://nutritrack:nutritrack@localhost:5433/nutritrack` |
| API test database | `nutritrack_test` (created by init script; API tests use `DATABASE_URL_TEST=postgresql://nutritrack:nutritrack@localhost:5433/nutritrack_test`) |
| API server | FastAPI/uvicorn on host port **8000** |

## 2. Database Contract (DDL — exact)

The DB agent delivers exactly this schema in BOTH `nutritrack` and `nutritrack_test` databases,
**via Flyway-style versioned migrations (see §2a)** — never as a single ad-hoc dump. The API
agent codes against these table/column names verbatim and may also use this DDL to spin up a
scratch database for development — it is the single source of truth.

### 2a. Schema Versioning Contract (Flyway-style — DB agent owns)

Mirrors both Flyway conventions and the Android app's `MigrationRunner`/`MigrationRegistry`:

- Migrations live in `server/db/migrations/` as `V<version>__<description>.sql`
  (e.g. `V1__initial_schema.sql`), applied strictly in ascending version order.
- History table (in each database), name and columns exact:

```sql
CREATE TABLE IF NOT EXISTS schema_history (
    version     INTEGER PRIMARY KEY,
    description TEXT NOT NULL,
    checksum    TEXT NOT NULL,          -- sha256 of the migration file
    applied_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    success     BOOLEAN NOT NULL
);
```

- Runner: `server/db/scripts/migrate.sh` (bash + psql, no Java dependency) —
  1. creates `schema_history` if absent;
  2. verifies the checksum of every already-applied migration still matches its file
     (mismatch = hard fail, like Flyway's validate);
  3. applies each pending migration inside a single transaction, then records it;
  4. is idempotent — rerunning with nothing pending is a no-op exiting 0.
- The container entrypoint runs the same runner on startup against both `nutritrack` and
  `nutritrack_test`, so a rebuilt/restarted container self-migrates.
- Applied migration files are immutable — schema changes are ALWAYS a new `V<n+1>__*.sql`.
- The full §2 DDL ships as `V1__initial_schema.sql`.

### Enum value sets (CHECK constraints, display-label strings from the Android app)

- `meal_category` ∈ `('Breakfast', 'Snack 1', 'Lunch', 'Snack 2', 'Dinner', 'Snack 3')`
- `workout_type` ∈ `('Walking', 'Elliptical', 'Workout', 'Pilates', 'Burpees', 'Quick Rep Pushup', 'Quick Rep Light Squat')`

### The 12 nutrition columns (order and names fixed)

`calories, fat_calories, protein, total_fat, sat_fat, carbohydrates, net_carbs, fiber, sugar, cholesterol, sodium, potassium`

### DDL

```sql
CREATE TABLE food_list (
    id               BIGSERIAL PRIMARY KEY,
    name             TEXT NOT NULL UNIQUE,
    category         TEXT,
    serving_size     NUMERIC(10,2),
    default_servings NUMERIC(10,2),
    measurement      TEXT,
    calories         NUMERIC(10,2),
    fat_calories     NUMERIC(10,2),
    protein          NUMERIC(10,2),
    total_fat        NUMERIC(10,2),
    sat_fat          NUMERIC(10,2),
    carbohydrates    NUMERIC(10,2),
    net_carbs        NUMERIC(10,2),
    fiber            NUMERIC(10,2),
    sugar            NUMERIC(10,2),
    cholesterol      NUMERIC(10,2),
    sodium           NUMERIC(10,2),
    potassium        NUMERIC(10,2),
    is_recipe        BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE food_entries (
    id            BIGSERIAL PRIMARY KEY,
    date          DATE NOT NULL,
    food_name     TEXT NOT NULL,
    serving_count NUMERIC(10,2) NOT NULL,
    meal_category TEXT NOT NULL CHECK (meal_category IN
        ('Breakfast', 'Snack 1', 'Lunch', 'Snack 2', 'Dinner', 'Snack 3')),
    calories      NUMERIC(10,2) NOT NULL DEFAULT 0,
    fat_calories  NUMERIC(10,2) NOT NULL DEFAULT 0,
    protein       NUMERIC(10,2) NOT NULL DEFAULT 0,
    total_fat     NUMERIC(10,2) NOT NULL DEFAULT 0,
    sat_fat       NUMERIC(10,2) NOT NULL DEFAULT 0,
    carbohydrates NUMERIC(10,2) NOT NULL DEFAULT 0,
    net_carbs     NUMERIC(10,2) NOT NULL DEFAULT 0,
    fiber         NUMERIC(10,2) NOT NULL DEFAULT 0,
    sugar         NUMERIC(10,2) NOT NULL DEFAULT 0,
    cholesterol   NUMERIC(10,2) NOT NULL DEFAULT 0,
    sodium        NUMERIC(10,2) NOT NULL DEFAULT 0,
    potassium     NUMERIC(10,2) NOT NULL DEFAULT 0
);
CREATE INDEX idx_food_entries_date ON food_entries(date);

CREATE TABLE workout_entries (
    id           BIGSERIAL PRIMARY KEY,
    date         DATE NOT NULL,
    workout_type TEXT NOT NULL CHECK (workout_type IN
        ('Walking', 'Elliptical', 'Workout', 'Pilates', 'Burpees',
         'Quick Rep Pushup', 'Quick Rep Light Squat')),
    value        TEXT NOT NULL,
    time         TEXT
);
CREATE INDEX idx_workout_entries_date ON workout_entries(date);

CREATE TABLE daily_snapshots (
    date           DATE PRIMARY KEY,
    weight_lbs     NUMERIC(6,2),
    calorie_goal   INTEGER,
    protein_goal_g NUMERIC(10,2),
    fat_goal_g     NUMERIC(10,2),
    carbs_goal_g   NUMERIC(10,2),
    fiber_goal_g   NUMERIC(10,2)
);

CREATE TABLE recipe_ingredients (
    id                      BIGSERIAL PRIMARY KEY,
    recipe_food_list_id     BIGINT NOT NULL REFERENCES food_list(id) ON DELETE CASCADE,
    ingredient_food_list_id BIGINT NOT NULL REFERENCES food_list(id) ON DELETE RESTRICT,
    serving_count           NUMERIC(10,2) NOT NULL DEFAULT 1.0,
    ingredient_name         TEXT,
    UNIQUE (recipe_food_list_id, ingredient_food_list_id)
);
CREATE INDEX idx_recipe_ingredients_recipe ON recipe_ingredients(recipe_food_list_id);

CREATE TABLE meal_quick_picks (
    food_name     TEXT NOT NULL,
    meal_category TEXT NOT NULL CHECK (meal_category IN
        ('Breakfast', 'Snack 1', 'Lunch', 'Snack 2', 'Dinner', 'Snack 3')),
    PRIMARY KEY (food_name, meal_category)
);
```

Notes preserving Android app semantics:

- `food_entries` snapshots per-serving nutrition at log time (SQLite V6) — it deliberately does
  NOT foreign-key to `food_list`; `food_name` is a plain string.
- `workout_entries.value` stays TEXT (holds miles, minutes, counts, or free text depending on type);
  `time` is nullable TEXT (`HH:MM` 24h when present).
- `daily_snapshots.date` is the primary key — one row per day, upsert semantics.
- Deleting a recipe from `food_list` cascades its `recipe_ingredients` rows; deleting a food that
  is used as an ingredient is RESTRICTed.

## 3. REST API Contract (exact)

Base URL `http://localhost:8000`. JSON everywhere. **No trailing slashes on any endpoint**
(FastAPI `redirect_slashes=False`). All dates are strings `YYYY-MM-DD`. Times are `HH:MM` (24h)
or null. Numeric nutrition values serialize as JSON numbers.

### Error shapes

- 404: `{"detail": "<resource> not found"}`
- 409: `{"detail": "<reason>"}`
- 422: FastAPI/Pydantic default validation body
- 503 (health only): `{"status": "degraded", "database": "down"}`

### Health

| Method | URL | Response |
|--------|-----|----------|
| GET | `/health` | 200 `{"status": "ok", "database": "up"}`; 503 if DB unreachable |

### Foods (`food_list`)

| Method | URL | Request body | Response |
|--------|-----|--------------|----------|
| GET | `/api/v1/foods` | — (optional query `?is_recipe=true\|false`) | 200 `[Food]` |
| GET | `/api/v1/foods/{id}` | — | 200 `Food` \| 404 |
| POST | `/api/v1/foods` | `FoodCreate` | 201 `Food` \| 409 duplicate name \| 422 |
| PUT | `/api/v1/foods/{id}` | `FoodCreate` (full replace) | 200 `Food` \| 404 \| 409 \| 422 |
| DELETE | `/api/v1/foods/{id}` | — | 204 \| 404 \| 409 if referenced as an ingredient |

**Food** (response):
```json
{"id": 1, "name": "Oatmeal", "category": "Grains", "serving_size": 0.5,
 "default_servings": 1.0, "measurement": "cup",
 "calories": 150.0, "fat_calories": 25.0, "protein": 5.0, "total_fat": 3.0,
 "sat_fat": 0.5, "carbohydrates": 27.0, "net_carbs": 23.0, "fiber": 4.0,
 "sugar": 1.0, "cholesterol": 0.0, "sodium": 0.0, "potassium": 150.0,
 "is_recipe": false}
```
`FoodCreate` = same minus `id`; only `name` required; nutrition fields nullable;
`is_recipe` defaults false.

### Food entries (`food_entries`)

| Method | URL | Request body | Response |
|--------|-----|--------------|----------|
| GET | `/api/v1/food-entries?date=YYYY-MM-DD` | — (`date` query REQUIRED, else 422) | 200 `[FoodEntry]` |
| GET | `/api/v1/food-entries/{id}` | — | 200 `FoodEntry` \| 404 |
| POST | `/api/v1/food-entries` | `FoodEntryCreate` | 201 `FoodEntry` \| 422 |
| PUT | `/api/v1/food-entries/{id}` | `FoodEntryCreate` (full replace) | 200 `FoodEntry` \| 404 \| 422 |
| DELETE | `/api/v1/food-entries/{id}` | — | 204 \| 404 |

**FoodEntry** (response — nutrition fields always present, never null):
```json
{"id": 10, "date": "2026-07-31", "food_name": "Oatmeal", "serving_count": 1.5,
 "meal_category": "Breakfast",
 "calories": 150.0, "fat_calories": 25.0, "protein": 5.0, "total_fat": 3.0,
 "sat_fat": 0.5, "carbohydrates": 27.0, "net_carbs": 23.0, "fiber": 4.0,
 "sugar": 1.0, "cholesterol": 0.0, "sodium": 0.0, "potassium": 150.0}
```
**FoodEntryCreate**: `date`, `food_name`, `serving_count`, `meal_category` required;
the 12 nutrition fields optional. **Snapshot rule (cross-cutting, API owns):** if ALL 12
nutrition fields are omitted, the API copies per-serving values from `food_list` matching
`food_name` (0 for each if no match); if any are provided, missing ones default to 0.

### Workout entries (`workout_entries`)

| Method | URL | Request body | Response |
|--------|-----|--------------|----------|
| GET | `/api/v1/workout-entries?date=YYYY-MM-DD` | — (`date` REQUIRED) | 200 `[WorkoutEntry]` |
| GET | `/api/v1/workout-entries/{id}` | — | 200 \| 404 |
| POST | `/api/v1/workout-entries` | `WorkoutEntryCreate` | 201 \| 422 |
| PUT | `/api/v1/workout-entries/{id}` | `WorkoutEntryCreate` | 200 \| 404 \| 422 |
| DELETE | `/api/v1/workout-entries/{id}` | — | 204 \| 404 |

**WorkoutEntry**:
```json
{"id": 3, "date": "2026-07-31", "workout_type": "Walking", "value": "2.5", "time": "07:30"}
```
`WorkoutEntryCreate` = same minus `id`; `time` nullable/optional; `workout_type` validated
against the enum set above (422 otherwise).

### Daily snapshots (`daily_snapshots`, PK = date)

| Method | URL | Request body | Response |
|--------|-----|--------------|----------|
| GET | `/api/v1/daily-snapshots?start=YYYY-MM-DD&end=YYYY-MM-DD` | — (both REQUIRED) | 200 `[DailySnapshot]` ascending by date |
| GET | `/api/v1/daily-snapshots/{date}` | — | 200 `DailySnapshot` \| 404 |
| PUT | `/api/v1/daily-snapshots/{date}` | `DailySnapshotUpsert` | 200 `DailySnapshot` (upsert — creates or replaces) |
| DELETE | `/api/v1/daily-snapshots/{date}` | — | 204 \| 404 |

**DailySnapshot**:
```json
{"date": "2026-07-31", "weight_lbs": 185.2, "calorie_goal": 2000,
 "protein_goal_g": 150.0, "fat_goal_g": 70.0, "carbs_goal_g": 200.0, "fiber_goal_g": 30.0}
```
`DailySnapshotUpsert` = same minus `date` (taken from URL); all fields nullable.

### Recipe ingredients (nested under foods)

| Method | URL | Request body | Response |
|--------|-----|--------------|----------|
| GET | `/api/v1/foods/{id}/ingredients` | — | 200 `[RecipeIngredient]` \| 404 if food absent |
| PUT | `/api/v1/foods/{id}/ingredients` | `[RecipeIngredientSet]` (full replace of the list) | 200 `[RecipeIngredient]` \| 404 food absent \| 422 if food is not `is_recipe` or an ingredient id doesn't exist |

**RecipeIngredient** (response):
```json
{"id": 7, "recipe_food_list_id": 4, "ingredient_food_list_id": 1,
 "serving_count": 2.0, "ingredient_name": "Oatmeal"}
```
**RecipeIngredientSet** (request item): `{"ingredient_food_list_id": 1, "serving_count": 2.0}` —
the API fills `ingredient_name` from `food_list.name` at write time.

### Meal quick picks (`meal_quick_picks`)

| Method | URL | Request body | Response |
|--------|-----|--------------|----------|
| GET | `/api/v1/quick-picks` | — (optional `?meal_category=Lunch`) | 200 `[QuickPick]` |
| POST | `/api/v1/quick-picks` | `{"food_name": "Oatmeal", "meal_category": "Breakfast"}` | 201 `QuickPick` \| 409 duplicate \| 422 |
| DELETE | `/api/v1/quick-picks?food_name=X&meal_category=Y` | — (both REQUIRED) | 204 \| 404 |

**QuickPick**: `{"food_name": "Oatmeal", "meal_category": "Breakfast"}`

## 4. Cross-Cutting Concerns (explicit ownership)

| Concern | Owner | Coordinates with | Rule |
|---------|-------|------------------|------|
| Date/time formats | API agent | DB agent | API validates `YYYY-MM-DD` / `HH:MM`; DB stores DATE / TEXT |
| Enum value sets | DB agent (CHECK) + API agent (Pydantic) | each other | Exact display-label strings above; both layers enforce |
| Nutrition snapshot on entry create | API agent | — | Copy-from-food_list rule in §3 (mirrors SQLite V6 behavior) |
| Port & env conventions | DB agent | API agent | 5433 host, env names in §1; DB agent documents them in `server/db/README.md` |
| Test database | DB agent creates, API agent uses | each other | `nutritrack_test`, identical schema, wiped by API test fixtures |
| Trailing slashes | API agent | — | None anywhere; `redirect_slashes=False` |
| Error body shapes | API agent | — | §3 error shapes |

## 5. Deviation Protocol

If either agent needs to change ANY item above (a column, a URL, a shape, a port), they must
message the lead with the proposed change and WAIT for approval. The lead updates this file and
notifies the other agent.

## 6. Resolved During Build (§3 was silent — lead-approved, not deviations)

- `PUT /foods/{id}/ingredients` with a duplicate `ingredient_food_list_id` in the request list →
  422 `{"detail": "duplicate ingredient_food_list_id in list"}` (rejected before hitting the DB's
  UNIQUE constraint).
- All request models reject unknown/extra fields (Pydantic `extra="forbid"`) → 422, rather than
  silently ignoring them.
- List ordering (unspecified elsewhere): `foods` and `quick-picks` by name; entries by `id`;
  `daily-snapshots` by date ascending (already specified in §3).
