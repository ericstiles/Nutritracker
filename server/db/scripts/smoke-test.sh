#!/usr/bin/env bash
# Validation suite for the NutriTrack Postgres database.
# Exits non-zero if any assertion fails.
set -Eeuo pipefail

DB_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CONTAINER_NAME="${CONTAINER_NAME:-nutritrack-db}"
PGHOST_="${PGHOST_:-localhost}"
PGPORT_="${PGPORT_:-5433}"
PGUSER_="${PGUSER_:-nutritrack}"
PGPASSWORD_="${POSTGRES_PASSWORD:-nutritrack}"
MAIN_DB="nutritrack"
TEST_DB="nutritrack_test"

EXPECTED_TABLES="daily_snapshots food_entries food_list meal_quick_picks recipe_ingredients schema_history workout_entries"

passed=0
failed=0

section() { printf '\n=== %s ===\n' "$1"; }
ok()   { printf 'PASS  %s\n' "$1"; passed=$((passed + 1)); }
bad()  { printf 'FAIL  %s\n' "$1"; [ $# -gt 1 ] && printf '      %s\n' "$2"; failed=$((failed + 1)); }

assert_eq() { # desc expected actual
  if [ "$2" = "$3" ]; then ok "$1"; else bad "$1" "expected [$2] got [$3]"; fi
}

assert_cmd() { # desc cmd...
  local desc="$1"; shift
  local out
  if out=$("$@" 2>&1); then ok "$desc"; else bad "$desc" "$(printf '%s' "$out" | tail -3 | tr '\n' ' ')"; fi
}

assert_cmd_fails() { # desc cmd...
  local desc="$1"; shift
  local out
  if out=$("$@" 2>&1); then bad "$desc" "command unexpectedly succeeded"; else ok "$desc"; fi
}

# psql that returns unaligned, tuples-only output and stops on first error
q() { # db sql
  local db="$1"; shift
  PGPASSWORD="$PGPASSWORD_" psql -X -q -A -t -v ON_ERROR_STOP=1 \
    -h "$PGHOST_" -p "$PGPORT_" -U "$PGUSER_" -d "$db" -c "$*"
}

assert_sql_fails() { # desc db sql
  local desc="$1" db="$2"; shift 2
  local out
  if out=$(q "$db" "$@" 2>&1); then
    bad "$desc" "statement unexpectedly succeeded"
  else
    ok "$desc"
  fi
}

cleanup_test_rows() {
  q "$MAIN_DB" "
    DELETE FROM recipe_ingredients WHERE recipe_food_list_id IN (SELECT id FROM food_list WHERE name LIKE 'SMOKE_%')
                                      OR ingredient_food_list_id IN (SELECT id FROM food_list WHERE name LIKE 'SMOKE_%');
    DELETE FROM food_list WHERE name LIKE 'SMOKE_%';
    DELETE FROM food_entries WHERE food_name LIKE 'SMOKE_%';
    DELETE FROM workout_entries WHERE date = DATE '2099-01-01';
    DELETE FROM daily_snapshots WHERE date IN (DATE '2099-01-01', DATE '2099-01-02');
    DELETE FROM meal_quick_picks WHERE food_name LIKE 'SMOKE_%';
  " >/dev/null
}

########################################
section "1. Runtime"
########################################
if command -v colima >/dev/null 2>&1; then
  assert_cmd "colima is running (or started)" bash -c 'colima status >/dev/null 2>&1 || colima start'
else
  ok "colima not installed — assuming native Docker (e.g. CI runner)"
fi
assert_cmd "docker daemon reachable" docker info
assert_cmd "docker image builds from server/db/Dockerfile" docker build -t nutritrack-db "$DB_DIR"
assert_cmd "db-up.sh brings up a healthy container" "$DB_DIR/scripts/db-up.sh"
assert_cmd "container '$CONTAINER_NAME' is running" \
  bash -c "[ \"\$(docker inspect -f '{{.State.Running}}' $CONTAINER_NAME 2>/dev/null)\" = true ]"
assert_cmd "pg_isready via container" docker exec "$CONTAINER_NAME" pg_isready -U "$PGUSER_" -d "$MAIN_DB"
assert_cmd "host psql client available" command -v psql
assert_cmd "reachable from host at $PGHOST_:$PGPORT_" q "$MAIN_DB" "SELECT 1"

########################################
section "2. Schema present in both databases"
########################################
for db in "$MAIN_DB" "$TEST_DB"; do
  actual=$(q "$db" "SELECT string_agg(tablename, ' ' ORDER BY tablename) FROM pg_tables WHERE schemaname = 'public'" || echo "<query failed>")
  assert_eq "$db has exactly the 7 expected tables" "$EXPECTED_TABLES" "$actual"
done

########################################
section "3. schema_history"
########################################
for db in "$MAIN_DB" "$TEST_DB"; do
  assert_eq "$db: V1 recorded with success=true" "1|true" \
    "$(q "$db" "SELECT version || '|' || success FROM schema_history WHERE version = 1" || echo err)"
  assert_eq "$db: V1 checksum is a 64-char sha256" "64" \
    "$(q "$db" "SELECT length(checksum) FROM schema_history WHERE version = 1" || echo err)"
  assert_eq "$db: V1 applied_at is set" "true" \
    "$(q "$db" "SELECT (applied_at IS NOT NULL)::text FROM schema_history WHERE version = 1" || echo err)"
done
file_sum=$(shasum -a 256 "$DB_DIR/migrations/V1__initial_schema.sql" 2>/dev/null | awk '{print $1}')
assert_eq "recorded checksum matches V1 file on disk" "$file_sum" \
  "$(q "$MAIN_DB" "SELECT checksum FROM schema_history WHERE version = 1" || echo err)"

########################################
section "4. Constraint behavior"
########################################
cleanup_test_rows

assert_sql_fails "food_entries rejects meal_category 'Brunch' (CHECK)" "$MAIN_DB" \
  "INSERT INTO food_entries (date, food_name, serving_count, meal_category)
   VALUES (DATE '2099-01-01', 'SMOKE_bad', 1, 'Brunch')"
assert_cmd "food_entries accepts meal_category 'Snack 2'" q "$MAIN_DB" \
  "INSERT INTO food_entries (date, food_name, serving_count, meal_category)
   VALUES (DATE '2099-01-01', 'SMOKE_ok', 1, 'Snack 2')"

assert_sql_fails "workout_entries rejects workout_type 'Yoga' (CHECK)" "$MAIN_DB" \
  "INSERT INTO workout_entries (date, workout_type, value) VALUES (DATE '2099-01-01', 'Yoga', '10')"
assert_cmd "workout_entries accepts 'Quick Rep Light Squat'" q "$MAIN_DB" \
  "INSERT INTO workout_entries (date, workout_type, value, time)
   VALUES (DATE '2099-01-01', 'Quick Rep Light Squat', '25', '07:30')"

assert_sql_fails "meal_quick_picks rejects bad meal_category (CHECK)" "$MAIN_DB" \
  "INSERT INTO meal_quick_picks (food_name, meal_category) VALUES ('SMOKE_qp', 'Brunch')"

q "$MAIN_DB" "INSERT INTO food_list (name) VALUES ('SMOKE_dup')" >/dev/null
assert_sql_fails "food_list.name duplicate rejected (UNIQUE)" "$MAIN_DB" \
  "INSERT INTO food_list (name) VALUES ('SMOKE_dup')"

# recipe cascade / ingredient restrict
q "$MAIN_DB" "INSERT INTO food_list (name, is_recipe) VALUES ('SMOKE_recipe', TRUE), ('SMOKE_ingredient', FALSE)" >/dev/null
q "$MAIN_DB" "INSERT INTO recipe_ingredients (recipe_food_list_id, ingredient_food_list_id, serving_count, ingredient_name)
              SELECT r.id, i.id, 2.0, i.name FROM food_list r, food_list i
              WHERE r.name = 'SMOKE_recipe' AND i.name = 'SMOKE_ingredient'" >/dev/null
assert_eq "recipe_ingredients link created" "1" \
  "$(q "$MAIN_DB" "SELECT count(*) FROM recipe_ingredients ri JOIN food_list r ON r.id = ri.recipe_food_list_id WHERE r.name = 'SMOKE_recipe'")"

assert_sql_fails "duplicate (recipe, ingredient) rejected (UNIQUE)" "$MAIN_DB" \
  "INSERT INTO recipe_ingredients (recipe_food_list_id, ingredient_food_list_id)
   SELECT r.id, i.id FROM food_list r, food_list i WHERE r.name = 'SMOKE_recipe' AND i.name = 'SMOKE_ingredient'"

assert_sql_fails "deleting a food used as an ingredient is RESTRICTed" "$MAIN_DB" \
  "DELETE FROM food_list WHERE name = 'SMOKE_ingredient'"

q "$MAIN_DB" "DELETE FROM food_list WHERE name = 'SMOKE_recipe'" >/dev/null
assert_eq "deleting a recipe CASCADEs its recipe_ingredients rows" "0" \
  "$(q "$MAIN_DB" "SELECT count(*) FROM recipe_ingredients WHERE ingredient_name = 'SMOKE_ingredient'")"

assert_cmd "food referenced by nothing can now be deleted" q "$MAIN_DB" \
  "DELETE FROM food_list WHERE name = 'SMOKE_ingredient'"

assert_sql_fails "daily_snapshots.date is the primary key (no duplicates)" "$MAIN_DB" \
  "INSERT INTO daily_snapshots (date, weight_lbs) VALUES (DATE '2099-01-01', 180), (DATE '2099-01-01', 181)"

cleanup_test_rows

########################################
section "5. CRUD round-trip on every table"
########################################
# food_list
q "$MAIN_DB" "INSERT INTO food_list (name, category, serving_size, default_servings, measurement,
    calories, fat_calories, protein, total_fat, sat_fat, carbohydrates, net_carbs, fiber, sugar,
    cholesterol, sodium, potassium, is_recipe)
  VALUES ('SMOKE_Oatmeal', 'Grains', 0.5, 1.0, 'cup', 150, 25, 5, 3, 0.5, 27, 23, 4, 1, 0, 0, 150, FALSE)" >/dev/null
assert_eq "food_list INSERT+SELECT" "SMOKE_Oatmeal|150.00|false" \
  "$(q "$MAIN_DB" "SELECT name || '|' || calories || '|' || is_recipe FROM food_list WHERE name = 'SMOKE_Oatmeal'")"
q "$MAIN_DB" "UPDATE food_list SET calories = 160 WHERE name = 'SMOKE_Oatmeal'" >/dev/null
assert_eq "food_list UPDATE" "160.00" "$(q "$MAIN_DB" "SELECT calories FROM food_list WHERE name = 'SMOKE_Oatmeal'")"
assert_eq "food_list id is BIGSERIAL (auto-assigned)" "true" \
  "$(q "$MAIN_DB" "SELECT (id > 0)::text FROM food_list WHERE name = 'SMOKE_Oatmeal'")"

# food_entries
q "$MAIN_DB" "INSERT INTO food_entries (date, food_name, serving_count, meal_category, calories, protein)
  VALUES (DATE '2099-01-01', 'SMOKE_Oatmeal', 1.5, 'Breakfast', 150, 5)" >/dev/null
assert_eq "food_entries INSERT+SELECT" "2099-01-01|SMOKE_Oatmeal|1.50|Breakfast|150.00" \
  "$(q "$MAIN_DB" "SELECT date || '|' || food_name || '|' || serving_count || '|' || meal_category || '|' || calories
                   FROM food_entries WHERE food_name = 'SMOKE_Oatmeal'")"
assert_eq "food_entries omitted nutrition columns default to 0" "0.00" \
  "$(q "$MAIN_DB" "SELECT potassium FROM food_entries WHERE food_name = 'SMOKE_Oatmeal'")"
q "$MAIN_DB" "UPDATE food_entries SET serving_count = 2 WHERE food_name = 'SMOKE_Oatmeal'" >/dev/null
assert_eq "food_entries UPDATE" "2.00" "$(q "$MAIN_DB" "SELECT serving_count FROM food_entries WHERE food_name = 'SMOKE_Oatmeal'")"

# workout_entries
q "$MAIN_DB" "INSERT INTO workout_entries (date, workout_type, value, time)
  VALUES (DATE '2099-01-01', 'Walking', '2.5', '07:30')" >/dev/null
assert_eq "workout_entries INSERT+SELECT" "Walking|2.5|07:30" \
  "$(q "$MAIN_DB" "SELECT workout_type || '|' || value || '|' || time FROM workout_entries WHERE date = DATE '2099-01-01'")"
assert_cmd "workout_entries.time is nullable" q "$MAIN_DB" \
  "INSERT INTO workout_entries (date, workout_type, value) VALUES (DATE '2099-01-01', 'Pilates', '30 min')"

# daily_snapshots
q "$MAIN_DB" "INSERT INTO daily_snapshots (date, weight_lbs, calorie_goal, protein_goal_g, fat_goal_g, carbs_goal_g, fiber_goal_g)
  VALUES (DATE '2099-01-01', 185.2, 2000, 150, 70, 200, 30)" >/dev/null
assert_eq "daily_snapshots INSERT+SELECT" "185.20|2000" \
  "$(q "$MAIN_DB" "SELECT weight_lbs || '|' || calorie_goal FROM daily_snapshots WHERE date = DATE '2099-01-01'")"
q "$MAIN_DB" "INSERT INTO daily_snapshots (date, weight_lbs) VALUES (DATE '2099-01-01', 184.0)
              ON CONFLICT (date) DO UPDATE SET weight_lbs = EXCLUDED.weight_lbs" >/dev/null
assert_eq "daily_snapshots upsert on date PK" "184.00" \
  "$(q "$MAIN_DB" "SELECT weight_lbs FROM daily_snapshots WHERE date = DATE '2099-01-01'")"

# recipe_ingredients
q "$MAIN_DB" "INSERT INTO food_list (name, is_recipe) VALUES ('SMOKE_Bowl', TRUE)" >/dev/null
q "$MAIN_DB" "INSERT INTO recipe_ingredients (recipe_food_list_id, ingredient_food_list_id, serving_count, ingredient_name)
              SELECT r.id, i.id, 2.0, i.name FROM food_list r, food_list i
              WHERE r.name = 'SMOKE_Bowl' AND i.name = 'SMOKE_Oatmeal'" >/dev/null
assert_eq "recipe_ingredients INSERT+SELECT" "2.00|SMOKE_Oatmeal" \
  "$(q "$MAIN_DB" "SELECT ri.serving_count || '|' || ri.ingredient_name FROM recipe_ingredients ri
                   JOIN food_list r ON r.id = ri.recipe_food_list_id WHERE r.name = 'SMOKE_Bowl'")"
q "$MAIN_DB" "UPDATE recipe_ingredients SET serving_count = 3 WHERE ingredient_name = 'SMOKE_Oatmeal'" >/dev/null
assert_eq "recipe_ingredients UPDATE" "3.00" \
  "$(q "$MAIN_DB" "SELECT serving_count FROM recipe_ingredients WHERE ingredient_name = 'SMOKE_Oatmeal'")"
assert_eq "recipe_ingredients default serving_count is 1.0" "1.00" \
  "$(q "$MAIN_DB" "INSERT INTO recipe_ingredients (recipe_food_list_id, ingredient_food_list_id)
                   SELECT r.id, i.id FROM food_list r, food_list i WHERE r.name = 'SMOKE_Oatmeal' AND i.name = 'SMOKE_Bowl'
                   RETURNING serving_count")"

# meal_quick_picks
q "$MAIN_DB" "INSERT INTO meal_quick_picks (food_name, meal_category) VALUES ('SMOKE_Oatmeal', 'Breakfast')" >/dev/null
assert_eq "meal_quick_picks INSERT+SELECT" "SMOKE_Oatmeal|Breakfast" \
  "$(q "$MAIN_DB" "SELECT food_name || '|' || meal_category FROM meal_quick_picks WHERE food_name = 'SMOKE_Oatmeal'")"
assert_sql_fails "meal_quick_picks composite PK rejects duplicates" "$MAIN_DB" \
  "INSERT INTO meal_quick_picks (food_name, meal_category) VALUES ('SMOKE_Oatmeal', 'Breakfast')"

# indexes
assert_eq "expected indexes exist" "idx_food_entries_date idx_recipe_ingredients_recipe idx_workout_entries_date" \
  "$(q "$MAIN_DB" "SELECT string_agg(indexname, ' ' ORDER BY indexname) FROM pg_indexes
                   WHERE schemaname = 'public' AND indexname LIKE 'idx_%'")"

# DELETE half of the round-trip
cleanup_test_rows
assert_eq "DELETE removes all smoke rows (food_list)" "0" "$(q "$MAIN_DB" "SELECT count(*) FROM food_list WHERE name LIKE 'SMOKE_%'")"
assert_eq "DELETE removes all smoke rows (food_entries)" "0" "$(q "$MAIN_DB" "SELECT count(*) FROM food_entries WHERE food_name LIKE 'SMOKE_%'")"
assert_eq "DELETE removes all smoke rows (workout_entries)" "0" "$(q "$MAIN_DB" "SELECT count(*) FROM workout_entries WHERE date = DATE '2099-01-01'")"
assert_eq "DELETE removes all smoke rows (daily_snapshots)" "0" "$(q "$MAIN_DB" "SELECT count(*) FROM daily_snapshots WHERE date = DATE '2099-01-01'")"
assert_eq "DELETE removes all smoke rows (meal_quick_picks)" "0" "$(q "$MAIN_DB" "SELECT count(*) FROM meal_quick_picks WHERE food_name LIKE 'SMOKE_%'")"
assert_eq "DELETE removes all smoke rows (recipe_ingredients)" "0" "$(q "$MAIN_DB" "SELECT count(*) FROM recipe_ingredients WHERE ingredient_name LIKE 'SMOKE_%'")"

########################################
section "6. Migration runner: idempotency and checksum validation"
########################################
export PGHOST="$PGHOST_" PGPORT="$PGPORT_" PGUSER="$PGUSER_" PGPASSWORD="$PGPASSWORD_"

rerun_out=$("$DB_DIR/scripts/migrate.sh" "$MAIN_DB" 2>&1) && rerun_rc=0 || rerun_rc=$?
assert_eq "migrate.sh re-run from host exits 0" "0" "$rerun_rc"
if printf '%s' "$rerun_out" | grep -qi 'nothing to migrate'; then
  ok "migrate.sh re-run reports nothing to migrate"
else
  bad "migrate.sh re-run reports nothing to migrate" "$rerun_out"
fi
assert_eq "no duplicate schema_history rows after re-run" "1" "$(q "$MAIN_DB" "SELECT count(*) FROM schema_history")"

tamper_dir=$(mktemp -d)
trap 'rm -rf "$tamper_dir"' EXIT
cp "$DB_DIR/migrations/"V*.sql "$tamper_dir/"
printf '\n-- tampered\n' >> "$tamper_dir/V1__initial_schema.sql"
tamper_out=$(MIGRATIONS_DIR="$tamper_dir" "$DB_DIR/scripts/migrate.sh" "$MAIN_DB" 2>&1) && tamper_rc=0 || tamper_rc=$?
if [ "$tamper_rc" -ne 0 ]; then ok "migrate.sh hard-fails on checksum mismatch"; else bad "migrate.sh hard-fails on checksum mismatch" "exited 0"; fi
if printf '%s' "$tamper_out" | grep -qi 'checksum'; then
  ok "checksum mismatch error message mentions the checksum"
else
  bad "checksum mismatch error message mentions the checksum" "$tamper_out"
fi

########################################
section "7. Restart survival"
########################################
q "$MAIN_DB" "INSERT INTO daily_snapshots (date, weight_lbs) VALUES (DATE '2099-01-02', 199.9)
              ON CONFLICT (date) DO UPDATE SET weight_lbs = EXCLUDED.weight_lbs" >/dev/null
log_lines_before=$(docker logs "$CONTAINER_NAME" 2>&1 | wc -l | tr -d ' ')
assert_cmd "docker restart $CONTAINER_NAME" docker restart "$CONTAINER_NAME"
for _ in $(seq 1 60); do
  if docker exec "$CONTAINER_NAME" pg_isready -q -U "$PGUSER_" -d "$MAIN_DB" >/dev/null 2>&1; then break; fi
  sleep 1
done
assert_eq "data survives restart" "199.90" "$(q "$MAIN_DB" "SELECT weight_lbs FROM daily_snapshots WHERE date = DATE '2099-01-02'")"
assert_eq "startup runner did not re-apply V1 (still one history row)" "1" "$(q "$MAIN_DB" "SELECT count(*) FROM schema_history")"
assert_eq "both databases still healthy after restart" "1|1" \
  "$(q "$MAIN_DB" "SELECT 1")|$(q "$TEST_DB" "SELECT 1")"
# Only inspect log lines produced by this restart, and give the background runner time to log.
restart_log=""
for _ in $(seq 1 60); do
  restart_log=$(docker logs "$CONTAINER_NAME" 2>&1 | tail -n "+$((log_lines_before + 1))")
  if printf '%s' "$restart_log" | grep -qi 'nothing to migrate'; then break; fi
  sleep 1
done
match_count=$(printf '%s' "$restart_log" | grep -ci 'nothing to migrate' || true)
if [ "$match_count" -ge 2 ]; then
  ok "restart runs the startup runner against both databases as a no-op"
else
  bad "restart runs the startup runner against both databases as a no-op" "$(printf '%s' "$restart_log" | tail -5 | tr '\n' ' ')"
fi
cleanup_test_rows

########################################
section "Summary"
########################################
printf 'passed: %d\nfailed: %d\n' "$passed" "$failed"
if [ "$failed" -ne 0 ]; then
  printf '\nSMOKE TEST FAILED\n'
  exit 1
fi
printf '\nSMOKE TEST PASSED\n'
