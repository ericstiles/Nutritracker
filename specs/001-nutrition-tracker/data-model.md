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

### NewFoodListEntry

Represents a new food being added to the "List" tab via the Add Food to List screen.

| Field | Type | Column | Description |
|-------|------|--------|-------------|
| name | String | A | Food name (required) |
| category | String | B | Free-text category (required) |
| servingSize | double | C | Serving size (required, default 1.0) |
| measurement | String | D | Measurement unit (required, e.g., "Whole", "Cup") |
| calories | double | E | Calories per serving (default 0) |
| fatCalories | double | F | Auto-calculated: totalFat × 9 |
| protein | double | G | Protein in grams (default 0) |
| totalFat | double | H | Total fat in grams (default 0) |
| satFat | double | I | Saturated fat in grams (default 0) |
| netCarbs | double | J | Net carbs in grams (default 0) |
| carbohydrates | double | K | Carbohydrates in grams (default 0) |
| fiber | double | L | Fiber in grams (default 0) |
| sugar | double | M | Sugar in grams (default 0) |
| cholesterol | double | N | Cholesterol in mg (default 0) |
| sodium | double | O | Sodium in mg (default 0) |
| potassium | double | P | Potassium in mg (default 0) |

**Validation**: name, category, and measurement must be non-empty. servingSize must be positive. All nutrition fields (calories through potassium) must be greater than zero.

### NutritionLabelData

Represents parsed OCR results from a scanned nutrition facts label. Used to pre-fill the Add Food to List form.

| Field | Type | Description |
|-------|------|-------------|
| servingSize | Double | Extracted serving size numeric value (nullable — null if not detected) |
| measurement | String | Extracted serving unit text (nullable) |
| calories | Double | Calories (nullable) |
| protein | Double | Protein in grams (nullable) |
| totalFat | Double | Total fat in grams (nullable) |
| satFat | Double | Saturated fat in grams (nullable) |
| netCarbs | Double | Net carbs in grams (nullable — rarely on labels, derived if possible) |
| carbohydrates | Double | Total carbohydrates in grams (nullable) |
| fiber | Double | Dietary fiber in grams (nullable) |
| sugar | Double | Sugars in grams (nullable) |
| cholesterol | Double | Cholesterol in mg (nullable) |
| sodium | Double | Sodium in mg (nullable) |
| potassium | Double | Potassium in mg (nullable) |

**Note**: All fields are nullable (`Double` not `double`) because OCR may fail to extract any given value. `null` means "not detected" — the form field remains unchanged. Fat Calories is NOT stored here; it is always auto-calculated from totalFat × 9 on the form.

**Net Carbs derivation**: If the label has Total Carbohydrate and Dietary Fiber but no explicit Net Carbs, compute as `carbohydrates - fiber`. If either is missing, leave netCarbs null.

**Source**: Created by `NutritionLabelParser.parse(String ocrText)` from ML Kit Text Recognition output.

### SheetEntry

Represents an existing food entry read from a daily tab. Used for displaying, editing, and deleting entries.

| Field | Type | Description |
|-------|------|-------------|
| foodName | String | Food name from column B |
| servingCount | double | Serving count from column C |
| mealCategory | MealCategory | Which meal section the entry belongs to |
| rowIndex | int | Zero-based row index in the sheet (needed for updates/deletes) |

**Source**: Read from daily tab by scanning each meal section for rows where column B is non-empty.

**Note**: This is a read model — it represents what's already in the sheet. `FoodEntry` is the write model for new inserts.

## Google Sheet Structure

### Spreadsheet Layout

The user's Google Sheet contains three types of tabs:

| Tab | Purpose |
|-----|---------|
| "List" tab | Master list of all foods with nutrition data per serving |
| "Base" tab | Template tab with column headers and meal category sections; duplicated for new days |
| Daily tabs (e.g., `3/10`) | One per day, named `{month}/{day}`; created by duplicating "Base" |

### Food List Tab Columns (List tab)

| Column | Letter | Example | Read by App | Written by Add Food |
|--------|--------|---------|-------------|---------------------|
| Food Name | A | "Egg - Medium" | Yes | Yes |
| Category | B | "Protein" | No | Yes (free-text) |
| Serving | C | 1 | Yes | Yes |
| Measurement | D | "Whole" | Yes | Yes |
| Calories | E | 80 | Yes | Yes |
| Fat Calories | F | 50 | Yes | Yes (auto: Total Fat × 9) |
| Protein | G | 6 | Yes | Yes |
| Total Fat | H | 5.5 | No | Yes |
| Sat Fat | I | 1.5 | No | Yes |
| Net Carbs | J | 0 | No | Yes |
| Carbohydrates | K | 1 | Yes (as Carbs) | Yes |
| Fiber | L | 0 | Yes | Yes |
| Sugar | M | 0 | No | Yes |
| Cholesterol | N | 186 | No | Yes |
| Sodium | O | 62 | No | Yes |
| Potassium | P | 63 | No | Yes |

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
                     <──write── App <──input──── NewFoodListEntry ──append──> List Tab
                                         ↑
              Camera/Gallery ──image──> ML Kit OCR ──text──> NutritionLabelParser ──> NutritionLabelData ──prefill──┘

Daily Tab (meal section) ──read──> App ──display──> SheetEntry (list)
                         <──clear B+C── App <──swipe──── delete
                         <──update C──── App <──edit───── update serving
                         <──clear B+C + write──── App <──edit───── move meal category
```

## Local Cache

- **What**: Full food list from the food list tab
- **Where**: Android SharedPreferences (JSON via Gson)
- **When refreshed**: On app launch when network is available
- **Fallback**: Use cached data when offline
