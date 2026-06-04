# Data Model: Fix Saving Servings

No data model changes. The fix is purely in the UI layer — it reads an already-existing value from an EditText at save time rather than using a stale field.

## Affected entities (unchanged shape)

### FoodEntry
| Field | Type | Notes |
|---|---|---|
| foodName | String | Unchanged |
| servings | double | **This is the field incorrectly populated before the fix** |
| mealCategory | MealCategory | Unchanged |

### SheetEntry (used in edit flow)
| Field | Type | Notes |
|---|---|---|
| foodName | String | Unchanged |
| servingCount | double | **This is the field incorrectly passed before the fix** |
| mealCategory | MealCategory | Unchanged |
| rowIndex | int | Unchanged |

## Validation rules (unchanged)

- `servings` / `servingCount` must be >= 0.25
- Must be a valid decimal number
