# Data Model: Meal Detail View (009)

## Existing Entities (unchanged)

### SheetEntry
Represents one logged food entry for a given day.

| Field | Type | Description |
|-------|------|-------------|
| `foodName` | String | Name of the food item (used to look up `Food` in cache) |
| `servingCount` | double | Number of servings consumed |
| `mealCategory` | MealCategory | Which meal this entry belongs to |
| `rowIndex` | int | Row index in the Google Sheet (used for edit/delete) |

### Food (from FoodListCache)
Defines per-serving nutrition values. Loaded from Google Sheets; cached in SharedPreferences.

| Field | Type | Description |
|-------|------|-------------|
| `name` | String | Food name (matches `SheetEntry.foodName`) |
| `servingSize` | double | Serving size quantity |
| `servingUnit` | String | Unit (e.g., "g", "oz", "cup") |
| `calories` | double | Calories per serving |
| `fatCalories` | double | Fat calories per serving |
| `protein` | double | Protein grams per serving |
| `fiber` | double | Fiber grams per serving |
| `carbs` | double | Carb grams per serving |

### DailyTotals (reused as MealTotals)
Aggregated nutrition values. Used for both day-level totals (dashboard) and
meal-level totals (meal detail). No new type is introduced.

| Field | Type | Description |
|-------|------|-------------|
| `calories` | double | Total calories |
| `fatCalories` | double | Total fat calories |
| `protein` | double | Total protein grams |
| `fiber` | double | Total fiber grams |

**Factory**: `DailyTotals.zero()` returns an all-zero instance (used when meal has no entries).

### MealCategory (enum, unchanged)
Ordered enumeration of the six meal slots.

| Value | Display Label |
|-------|--------------|
| `BREAKFAST` | Breakfast |
| `SNACK_1` | Snack 1 |
| `LUNCH` | Lunch |
| `SNACK_2` | Snack 2 |
| `DINNER` | Dinner |
| `SNACK_3` | Snack 3 |

---

## New Service: MealTotalsService

Stateless service. Aggregates nutrition totals for a filtered list of entries using the food
cache.

**Input**: `List<SheetEntry>` (already filtered to one `MealCategory`), `List<Food>` (from cache)

**Output**: `DailyTotals` (meal-level totals)

**Algorithm**:
1. For each `SheetEntry` in the list:
   a. Find the matching `Food` in the food list where `food.getName().equals(entry.getFoodName())`
   b. If found: compute `NutritionPreview` via `NutritionCalculator.calculate(food, entry.getServingCount())`
   c. If not found: skip (entry is still shown in the list; totals reflect computable entries only)
2. Sum all previews: `calories += preview.getCalories()`, etc.
3. Return `new DailyTotals(calories, fatCalories, protein, fiber)`

**Validation rules**:
- Null or empty entry list → return `DailyTotals.zero()`
- Null or empty food list → return `DailyTotals.zero()`

---

## Data Flow: Meal Detail Page Load

```
DashboardActivity (chip tap)
  → Intent(MealDetailActivity, EXTRA_DATE, EXTRA_MEAL_CATEGORY)

MealDetailActivity.onCreate()
  → show loading indicator in totals card
  → background thread:
      entries = EntryRepository.getEntries(date)         // Sheets API call
      filtered = entries filtered by mealCategory
      foods = FoodListCache.load(context)                // SharedPreferences, fast
      totals = MealTotalsService.compute(filtered, foods)// in-memory computation
  → runOnUiThread:
      adapter.updateItems(EntryListAdapter.buildGroupedList(filtered))
      bind totals to nutrition card views
      hide loading indicator
      updateEmptyState()
```

---

## State Transitions: Entry in Meal Detail

```
Entry visible in list
  │
  ├── swipe left → background thread: EntryRepository.deleteEntry()
  │                  → on success: adapter.removeItem(), recompute totals
  │                  → on failure: adapter.notifyItemChanged(), show Toast
  │
  └── tap edit icon → startActivity(EditEntryActivity, entry details)
                        → onResume: reload entries, recompute totals
```
