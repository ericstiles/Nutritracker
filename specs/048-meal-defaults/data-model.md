# Data Model: Configurable Meal Quick Picks

**Branch**: `048-meal-defaults` | **Date**: 2026-06-07

## New Table: meal_quick_picks

```sql
CREATE TABLE meal_quick_picks (
    food_name     TEXT NOT NULL,
    meal_category TEXT NOT NULL,
    PRIMARY KEY (food_name, meal_category)
);
```

**Columns:**

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `food_name` | TEXT | NOT NULL, part of PK | Matches `food_list.name` (UNIQUE in food_list). Cascade-deleted manually when food is removed. |
| `meal_category` | TEXT | NOT NULL, part of PK | One of: `BREAKFAST`, `SNACK_1`, `LUNCH`, `SNACK_2`, `DINNER`, `SNACK_3` — matches `MealCategory` enum values |

**Primary key**: `(food_name, meal_category)` — enforces exactly one quick pick designation per (food, meal slot) pair. A food can appear multiple times (once per meal slot it is designated for).

**No foreign key constraint**: `food_name` logically references `food_list.name` but is not declared as a SQL FK (consistent with existing schema conventions). Cascade delete is handled explicitly in `FoodListDao`.

---

## Existing Table: food_list (no changes)

`food_list` is read-only from this feature's perspective. Quick pick designations are stored in `meal_quick_picks`, not as columns in `food_list`.

---

## Existing Table: food_entries (no changes)

Auto-insert of defaults is out of scope. `food_entries` is unchanged.

---

## Migration

**V4MealQuickPicks** (DB_VERSION incremented 3 → 4):

```java
db.execSQL(
    "CREATE TABLE meal_quick_picks (" +
    "  food_name     TEXT NOT NULL," +
    "  meal_category TEXT NOT NULL," +
    "  PRIMARY KEY (food_name, meal_category)" +
    ")"
);
```

---

## Repository Interface: QuickPickRepository

```java
public interface QuickPickRepository {
    // Returns food names that are quick picks for the given meal slot
    List<String> getQuickPicksForMeal(MealCategory category);

    // Returns all quick picks grouped by meal slot
    Map<MealCategory, List<String>> getAllQuickPicks();

    // Designates a food as a quick pick for a meal slot (idempotent)
    void setQuickPick(String foodName, MealCategory category);

    // Removes a specific quick pick designation
    void removeQuickPick(String foodName, MealCategory category);

    // Removes all quick picks for a food (called on food delete)
    void removeAllForFood(String foodName);
}
```

---

## Entity Relationships

```
food_list (name PK)
    ↓ 1:many (via food_name)
meal_quick_picks (food_name, meal_category PK)
    — each row = one quick pick designation
    — a food can have 0-6 rows (one per meal slot max)
    — a meal slot can have 0-N food rows (no cap)
```

---

## Validation Rules

| Rule | Enforcement |
|------|-------------|
| `meal_category` must be a valid `MealCategory` enum value | Enforced in `MealQuickPickDao` before insert |
| Duplicate `(food_name, meal_category)` is a no-op (idempotent set) | Enforced by `INSERT OR IGNORE` |
| Food removal cascades to quick picks | Enforced in `FoodListDao.delete()` |
| Empty `food_name` rejected | Enforced in `MealQuickPickDao` before insert |
