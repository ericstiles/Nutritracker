# Quickstart: Per-Food Default Serving Count

**Branch**: `049-food-default-servings` | **Date**: 2026-06-07

## Integration Scenarios

### Scenario 1: Set a default serving count for Coffee (US2 → enables US1)

1. Open the app and search for "Coffee" in any meal's food search
2. Tap "Coffee" to open `FoodDetailActivity`
3. Scroll to the "Default Servings" field below the serving stepper
4. Clear the field and type `8`
5. Observe: the field shows 8; no explicit save action required
6. Tap Cancel (or navigate back)
7. Tap "Coffee" again
8. Observe: the serving count stepper pre-shows **8** — no tapping needed
9. Tap Insert → entry records 8 servings

**Expected DB state:**
```sql
SELECT default_servings FROM food_list WHERE name = 'Coffee';
-- 8.0
```

---

### Scenario 2: Pre-population uses stored default (US1)

1. "Coffee" has `default_servings = 8` (from Scenario 1)
2. Open Breakfast food search → tap "Coffee"
3. `FoodDetailActivity` opens: serving count shows **8** immediately
4. No stepper interaction required for a standard Coffee log

---

### Scenario 3: Override default for a single insert (US1 edge case)

1. "Coffee" has `default_servings = 8`
2. Open Coffee → stepper shows 8
3. Tap minus twice → stepper shows 7.5
4. Tap Insert → entry records **7.5** servings (not 8)
5. Open Coffee again → stepper shows **8** (default unchanged)

---

### Scenario 4: Clear the default (revert to fallback)

1. "Coffee" has `default_servings = 8`
2. Open Coffee → "Default Servings" field shows 8
3. Clear the field (backspace to empty)
4. Navigate away
5. Open Coffee again → stepper shows **1.0** (fallback)

---

### Scenario 5: Invalid input is rejected (edge case)

1. Open any food → "Default Servings" field shows current default
2. Type `0` or `-1` or `abc`
3. Observe: field shows an error indicator; value is NOT saved to the database
4. Navigate away and reopen → previous valid default is still shown

---

## DAO Test Matrix

| Test | Input | Expected |
|------|-------|----------|
| `updateDefaultServings` updates row | `("Coffee", 8.0)` | `SELECT default_servings FROM food_list WHERE name = 'Coffee'` → 8.0 |
| Value reads back via `getAll` | Set 8.0, call `getAll()` | `Food.getDefaultServings()` returns 8.0 |
| `FoodDetailActivity` pre-populates | Food with `default_servings = 8` | `editServings` shows "8.0" on open |
| Fallback when default is 0 | `default_servings = 0` | `currentServings` initialized to 1.0 |
| Fallback when default is unset (null) | `default_servings = NULL` | `currentServings` initialized to 1.0 |
