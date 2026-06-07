# Data Model: Per-Food Default Serving Count

**Branch**: `049-food-default-servings` | **Date**: 2026-06-07

## Existing Table: food_list (no schema changes)

```sql
-- Column already exists from V1InitialSchema:
default_servings REAL   -- user-configured default serving count; NULL or 0 = use fallback (1.0)
```

No migration required. The `default_servings` column was created in V1InitialSchema and is already read by all `FoodListDao` queries and mapped to `Food.getDefaultServings()`.

---

## Modified DAO: FoodListDao

**New method** (only change to existing code):

```java
public void updateDefaultServings(String foodName, double defaultServings) {
    ContentValues values = new ContentValues();
    values.put("default_servings", defaultServings);
    db.update("food_list", values, "name = ?", new String[]{foodName});
}
```

No other DAO changes needed.

---

## Existing Data Flow (already working)

```
food_list.default_servings
    → FoodListDao.cursorToFood()
    → Food.getDefaultServings()
    → FoodDetailActivity.onCreate()
        currentServings = food.getDefaultServings() > 0 ? food.getDefaultServings() : 1.0
    → editServings.setText(String.valueOf(currentServings))
```

The only missing link is the **write path**: no UI currently allows the user to update `default_servings`. This feature adds that path.

---

## Validation Rules

| Rule | Enforcement |
|------|-------------|
| `default_servings` ≥ 0.25 | Validated in `FoodDetailActivity` before calling `updateDefaultServings` |
| Empty/null input | Treated as "no change" — field shows error hint, no DB write occurs |
| Non-numeric input | Caught by `Double.parseDouble` parse attempt; field shows error hint |
| Value 0 or negative | Rejected; existing fallback logic (`> 0 ? value : 1.0`) treats 0 as unset |
