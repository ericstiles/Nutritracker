# Research: Configurable Meal Quick Picks

**Branch**: `048-meal-defaults` | **Date**: 2026-06-07

## Decision 1: Storage Strategy for Quick Pick Designations

**Decision**: New `meal_quick_picks(food_name, meal_category)` table with composite primary key.

**Rationale**: Clean normalization — a quick pick is a relationship between a food item and a meal slot. A new table avoids polluting the `food_list` table (which is already wide) and avoids serialized column values (comma-separated or JSON arrays) that are hard to query. The composite PK enforces the one-designation-per-(food, meal) constraint at the database level.

**Alternatives considered**:
- Adding a `quick_pick_meals TEXT` column to `food_list` (JSON/CSV): rejected — hard to query by meal category, violates 1NF
- Adding `is_quick_pick_breakfast`, `is_quick_pick_lunch`, etc. columns to `food_list`: rejected — 6 new columns for a boolean each is verbose and makes adding future meal slots a schema change

---

## Decision 2: Cascade Delete Strategy

**Decision**: `FoodListDao.delete()` explicitly deletes from `meal_quick_picks` where `food_name = ?` before (or as part of) the food row delete. No SQLite `ON DELETE CASCADE` foreign key.

**Rationale**: The project does not enable `PRAGMA foreign_keys = ON` globally (not in V1InitialSchema). Adding a proper FK with CASCADE would require enabling the pragma in `NutriTrackDatabase.onOpen()`, which risks unintended side effects on existing tables. Manual cascade in `FoodListDao` is the lowest-risk path consistent with the existing codebase pattern.

**Alternatives considered**:
- Enable `PRAGMA foreign_keys = ON` and use `ON DELETE CASCADE`: rejected — existing tables have no FK constraints; enabling the pragma retroactively could surface hidden data integrity issues
- Accept orphaned rows: rejected — orphaned quick picks would silently appear after food deletion

---

## Decision 3: Repository Interface vs Direct DAO in MainActivity

**Decision**: Introduce a `QuickPickRepository` interface with `SqliteQuickPickRepository` implementation. `MainActivity` depends on the interface.

**Rationale**: Consistent with the project's existing `SqliteEntryRepository` / `SheetsEntryRepository` pattern. The interface enables future extension (e.g., a Sheets-backed implementation) without modifying `MainActivity`. Also supports easier unit testing via mocking.

**Alternatives considered**:
- Direct DAO call in `MainActivity`: rejected — violates SOLID Dependency Inversion; entangles UI with data access
- Static utility class: rejected — non-injectable, untestable

---

## Decision 4: UI Entry Point for Setting Quick Picks

**Decision**: Add a "Quick Picks" collapsible section to `FoodDetailActivity`. The section shows 6 toggle chips (one per meal slot); tapping a chip toggles the quick pick designation for that slot.

**Rationale**: `FoodDetailActivity` is already the per-food detail screen opened from the search list. Adding the quick pick toggle here avoids creating a new screen for the setup flow. The toggle chips reuse the existing `chipGroupMeal` visual pattern already in the activity.

**Alternatives considered**:
- Long-press on food list item opens a dialog: rejected — no existing long-press pattern in the app; discoverable but requires gesture education
- Separate "Set Quick Picks" screen: rejected — extra navigation for a simple toggle; overkill for a binary per-slot flag

---

## Decision 5: Management Screen Entry Point

**Decision**: Add a "Manage Quick Picks" row to `SettingsActivity`. It navigates to `ManageQuickPicksActivity`, which lists all quick picks grouped by meal slot with swipe-to-delete or a remove button.

**Rationale**: Settings is the established home for configuration management in this app. The management screen is a P3 story (nice-to-have) and belongs in a less-prominent location than the primary navigation.

**Alternatives considered**:
- Dashboard chip that opens management: rejected — adds noise to the main navigation
- Inline management in food list search screen: rejected — mixes search UX with management UX

---

## No New Dependencies

All implementation uses Android SDK built-in SQLite and existing Material Components already in `build.gradle`. No new libraries needed.
