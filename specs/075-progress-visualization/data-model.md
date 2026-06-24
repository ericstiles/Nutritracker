# Data Model: Progress Visualization

## Existing Entities (no changes)

### daily_snapshots (SQLite table)

| Column | Type | Description |
|--------|------|-------------|
| date | TEXT | Date string `yyyy-MM-dd` (primary key) |
| weight | REAL | Morning weight in lbs (nullable) |
| notes | TEXT | Optional notes |

**Access**: `DailySnapshotDao.getWeightsForDateRange(startDate, endDate)` — returns `Map<String, Double>` of date → weight for dates that have entries.

### food_entries (SQLite table)

| Column | Type | Description |
|--------|------|-------------|
| date | TEXT | Date string `yyyy-MM-dd` |
| calories | REAL | Calories per serving |
| protein | REAL | Protein per serving (g) |
| carbohydrates | REAL | Carbs per serving (g) |
| total_fat | REAL | Fat per serving (g) |
| serving_count | REAL | Number of servings |
| *(12 more nutrition columns)* | | |

**Access**: `FoodEntryDao.getDailyTotals(date)` — single date. **New**: `getDailyTotalsForDateRange(startDate, endDate)` — returns `Map<String, DailyTotals>` of date → aggregated totals for dates with entries.

### DailyTotals (Java model — unchanged)

| Field | Type | Description |
|-------|------|-------------|
| calories | double | Total calories |
| fatCalories | double | Total fat calories |
| protein | double | Total protein (g) |
| fiber | double | Total fiber (g) |
| carbs | double | Total carbs (g) |
| fat | double | Total fat (g) |

## No New Entities

This feature reads from existing tables. No schema changes or migrations required. `DB_VERSION` stays at 6.

## Data Flow

```
Dashboard (weight chip tap)
  → WeightProgressActivity
    → DailySnapshotDao.getWeightsForDateRange(start, end)
      → Map<String, Double>
        → MPAndroidChart LineData

Dashboard (nutrition card tap)
  → NutritionTrendsActivity
    → FoodEntryDao.getDailyTotalsForDateRange(start, end)
      → Map<String, DailyTotals>
        → MPAndroidChart LineData (one LineDataSet per nutrient)
```

## Validation Rules

- Dates use `yyyy-MM-dd` format (consistent with existing codebase)
- Weight values must be > 0 (enforced at entry time, not at display time)
- Nutrition values are >= 0 (COALESCE ensures no nulls from SQL aggregation)
- Missing dates are excluded from query results (not filled with zeros)
