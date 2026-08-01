-- Verbatim copy of AGENT_TEAM_CONTRACTS.md §2 DDL.
-- Used only to bootstrap the API's throwaway dev/test databases. The database agent
-- owns the authoritative migrations in server/db/migrations/.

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
