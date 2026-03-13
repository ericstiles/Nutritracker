# Data Model: Nutrition Tracker

## Entities

### Food

Represents a food item from the food list tab in the Google Sheet.

| Field | Type | Description |
|-------|------|-------------|
| name | String | Food name (e.g., "Egg - Medium") |
| servingSize | double | Standard serving size numeric value (e.g., 1.0) |
| servingUnit | String | Serving unit description (e.g., "Whole", "Cup", "100g") |
| calories | double | Calories per standard serving |
| fatCalories | double | Fat calories per standard serving |
| protein | double | Protein (g) per standard serving |
| fiber | double | Fiber (g) per standard serving |
| carbs | double | Carbs (g) per standard serving |

**Identity**: Unique by `name` (food names must be unique in the food list tab).

**Source**: Read from the food list tab in the Google Sheet. Cached locally on device using SharedPreferences + Gson.

### FoodEntry

Represents a food entry to be written to the Google Sheet. The app only writes 2 fields; the rest is handled by sheet formulas.

| Field | Type | Written to Sheet | Description |
|-------|------|-----------------|-------------|
| foodName | String | Yes | Name of the selected food |
| actualServings | double | Yes | User-entered serving count (multiplier) |
| mealCategory | MealCategory | Determines row placement | Which meal section to insert into |

### MealCategory (Enum)

Fixed set of six meal slots that determine row placement in the daily tab.

| Value | Display Label |
|-------|---------------|
| BREAKFAST | Breakfast |
| SNACK_1 | Snack 1 |
| LUNCH | Lunch |
| SNACK_2 | Snack 2 |
| DINNER | Dinner |
| SNACK_3 | Snack 3 |

### NutritionPreview

Calculated locally for display only. Not persisted.

| Field | Type | Calculation |
|-------|------|-------------|
| calories | double | food.calories × actualServings |
| fatCalories | double | food.fatCalories × actualServings |
| protein | double | food.protein × actualServings |
| fiber | double | food.fiber × actualServings |
| carbs | double | food.carbs × actualServings |

## Google Sheet Structure

### Spreadsheet Layout

The user's Google Sheet contains three types of tabs:

| Tab | Purpose |
|-----|---------|
| Food list tab | Master list of all foods with nutrition data per serving |
| "base" tab | Template tab with column headers and meal category sections; duplicated for new days |
| Daily tabs (e.g., `3/10`) | One per day, named `{month}/{day}`; created by duplicating "base" |

### Food List Tab Columns

| Column | Example | Read by App |
|--------|---------|-------------|
| Food Name | "Egg - Medium" | Yes |
| Serving Size | 1 | Yes |
| Serving Unit | "Whole" | Yes |
| Calories | 80 | Yes |
| Fat Calories | 50 | Yes |
| Protein (g) | 6 | Yes |
| Fiber (g) | 0 | Yes |
| Carbs (g) | 1 | Yes |
| _(additional columns)_ | _(various)_ | No |

### Daily Tab Columns

| Column | Example | Written by App |
|--------|---------|---------------|
| Meal Category | "Breakfast" | No (pre-existing in base tab) |
| Food Name | "Egg - Medium" | Yes |
| Actual (serving count) | 2 | Yes |
| Size | "2 Whole" | No (formula: actual × food serving size) |
| Calories | 160 | No (formula) |
| Fat Calories | 100 | No (formula) |
| Protein (g) | 12 | No (formula) |
| _(remaining nutrition columns)_ | _(calculated)_ | No (formula) |

### Daily Tab Row Structure

Each daily tab has pre-defined sections for each meal category. The app identifies the correct section by finding the meal category label row and inserting the new entry in the next available row within that section.

## Relationships

```
Food (food list tab) ──read──> App ──display──> NutritionPreview
                                    ──write───> FoodEntry ──insert──> Daily Tab (meal section)
```

## Local Cache

- **What**: Full food list from the food list tab
- **Where**: Android SharedPreferences (JSON via Gson)
- **When refreshed**: On app launch when network is available
- **Fallback**: Use cached data when offline
