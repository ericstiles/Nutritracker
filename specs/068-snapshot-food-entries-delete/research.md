# Research: Snapshot Nutrition on Log & Enable Food List Deletion

**Feature**: 068-snapshot-food-entries-delete | **Date**: 2026-06-14

This document records the design decisions needed to resolve the Technical Context
for this feature. All items below were determined from the existing codebase
(no external libraries needed).

## 1. Where to store the nutrition snapshot

**Decision**: Add 12 new `REAL` columns to `food_entries` (one per nutrient currently
on `food_list`: `calories`, `fat_calories`, `protein`, `total_fat`, `sat_fat`,
`carbohydrates`, `net_carbs`, `fiber`, `sugar`, `cholesterol`, `sodium`,
`potassium`), added via a new `V6` migration with `DEFAULT 0`.

**Rationale**: 1:1 mirror of the existing `food_list` nutrition columns makes the
snapshot a straight copy at insert time and keeps `food_entries` self-contained
with no joins. Per [[Clarifications]], values are stored **per-serving** (matching
how `food_list` already stores them), so totals are `serving_count * snapshot_value`.

**Alternatives considered**:
- A separate `food_entry_nutrition` 1:1 table — rejected, adds a join for no benefit
  (violates YAGNI; the data has the same lifecycle as the entry row).
- A single JSON/blob column — rejected, not typed/queryable and SQLite has no
  native JSON aggregation needed elsewhere in this codebase.

## 2. Backfilling existing `food_entries` rows

**Decision**: The `V6` migration, after adding the columns, runs one `UPDATE
food_entries SET <col> = (SELECT <col> FROM food_list WHERE food_list.name =
food_entries.food_name)` per nutrient column (correlated subquery). Rows whose
`food_name` no longer matches any `food_list.name` (food already deleted via the
existing `deleteByName`/`deleteFoodListItem` path, prior to this feature) keep the
column default of `0` — identical to today's `LEFT JOIN ... COALESCE(..., 0)`
behavior for those rows, so nothing regresses.

**Rationale**: Pure SQL, runs once inside the existing `MigrationRunner` /
`MigrationRegistry` framework, no app-code backfill pass needed on first launch.

**Alternatives considered**:
- App-level Java backfill triggered on first run post-upgrade — rejected, more
  moving parts (needs a "have we backfilled?" flag) for the same SQL result.

## 3. Capturing the snapshot at insert time

**Decision**: `FoodEntryDao.insert(...)` gains the 12 per-serving nutrition
parameters. Callers (manual logging flow, recipe logging flow, Sheets `replaceAll`
sync path) already hold a `Food` object (from `FoodListDao` / the in-memory food
list cache) at the moment of logging and pass its per-serving values straight
through.

**Rationale**: The caller already has the `Food` in hand from the picker; pushing
the snapshot values down keeps `FoodEntryDao` free of any dependency on
`FoodListDao` (Dependency Inversion / Single Responsibility — DAOs stay
table-scoped).

**Alternatives considered**:
- Have `FoodEntryDao.insert` look up `food_list` itself via a join at insert time —
  rejected, couples the entries DAO to the food-list table and reintroduces the
  exact dependency this feature removes.

## 4. Recomputing totals without the food list

**Decision**: Rewrite `FoodEntryDao.getDailyTotals` / `getWeeklyTotals` to
`SUM(fe.serving_count * fe.<nutrient>)` directly from `food_entries`, dropping the
`LEFT JOIN food_list`. `DailyTotals` keeps its current 4 fields
(`calories`, `fatCalories`, `protein`, `fiber`) — no UI change is required by this
feature.

**Rationale**: Satisfies FR-003/FR-006 directly; removes the only place totals
depended on `food_list` still containing the row.

## 5. Editing serving count after the source food is deleted (FR-014)

**Decision**: No DAO change needed beyond #1–#4 — `FoodEntryDao.update(id,
newServingCount, newMealCategory)` already only touches `food_entries`. Because
nutrition is now stored per-serving on the same row, recompute is automatic: the
existing `update()` plus the rewritten totals query (#4) already produce the
correct recalculated totals with no `food_list` lookup.

## 6. Recipe ingredient name snapshot (FR-012)

**Decision**: Add `ingredient_name TEXT` to `recipe_ingredients` via the same `V6`
migration, backfilled from `food_list.name` via the existing
`ingredient_food_list_id` FK. `RecipeDao.insertIngredient(...)` gains an
`ingredientName` parameter (the caller already has the `Food` it's inserting).
`RecipeDao.getIngredients(...)` changes its `JOIN food_list` to a `LEFT JOIN`, and
returns `ri.ingredient_name` plus a `deleted` flag (`fl.id IS NULL`) so the UI can
render `"<name> (deleted)"`. `RecipeIngredient` model gains `ingredientName` and
`deleted` fields and makes `food` nullable.

**Rationale**: Snapshotting the name at write time is the same pattern as #1–#3
(capture-at-write rather than reconstruct-later), and the `LEFT JOIN` + flag keeps
`getIngredients` a single query.

## 7. All-or-nothing food list deletion (FR-015)

**Decision**: Reorder `FoodListSyncService.deleteFoodItem(...)`:
1. `sheetsDeleter.delete(foodName)` — Google Sheets "List" row removal (existing
   `SheetsFoodRepository.deleteFoodFromList`).
2. `notificationPort.publishChange(event)` — PubSub delete event. The publish
   exception is **no longer caught/swallowed** for this deletion path (today it is
   logged and ignored); a `PublishException` now propagates.
3. `localDeleter.delete(foodName)` — local SQLite `food_list` row removal
   (existing `FoodListDao.deleteByName`), performed **last**, only if steps 1–2
   succeeded.

If step 1 or 2 throws, step 3 never runs, so the local `food_list` row is
untouched — "rollback" is achieved by ordering rather than by undoing a completed
local write. The caller surfaces the thrown exception to the UI as a deletion
error per FR-015 / the offline edge case.

**Rationale**: Avoids needing to "undo" a SQLite delete (which would require
re-inserting a row with all 18 columns plus any FK-dependent `recipe_ingredients`
rows). Doing the riskiest (network) steps first and the guaranteed-to-succeed local
step last is the simplest way to get all-or-nothing semantics.

**Alternatives considered**:
- Local delete first, re-insert on remote failure — rejected, fragile (loses
  `id`, breaks any FK references that existed) and more code.

## 8. Google Sheets per-entry nutrition columns (FR-010/FR-011)

**Decision**: Extend `SheetsEntryRepository.insertEntry` (and the corresponding
update/move paths) to write the snapshot nutrition values as literal numbers in
additional columns on the same row as the food name/serving count (currently
`B{row}:C{row}`), instead of the daily-totals row (`E3:N3`) computing nutrition via
a formula/lookup against the `List` tab. The per-date sheet template's totals row
is updated to `SUM` the new per-entry nutrition columns for each meal section
rather than referencing `List`.

**Rationale**: This is the literal meaning of "paste hardcoded values" from the
feature description — once written, a row's nutrition numbers no longer depend on
`List`.

**Assumption**: The exact column layout of the per-date sheet template (which
columns hold which nutrient, and how the totals formulas are restructured) is an
implementation detail to be finalized during task breakdown/implementation, not a
spec-level decision. The contract in `contracts/sheets-entry-row.md` documents the
logical column set; exact column letters are decided when the template is updated.

## 9. Delete entry point (UI)

**Decision**: Add a delete action (per-row, e.g. swipe or overflow menu item) to
the existing Manage Food List screen (`066-manage-food-toolbar` /
`065-manage-food-search`), guarded by a confirmation dialog ("Delete '<name>'? This
cannot be undone."), invoking `FoodListSyncService.deleteFoodItem` via the existing
`FoodListDao.deleteByName` / `SheetsFoodRepository.deleteFoodFromList` /
`ChangeNotificationPort` wiring (already present from features 058/059/062).

**Rationale**: The backend delete plumbing (`FoodListSyncService.deleteFoodItem`,
`FoodListDao.deleteByName`, `SheetsFoodRepository.deleteFoodFromList`,
`FoodListChangeHandler` subscriber-side removal) already exists from prior
features — this feature's UI work is exposing it safely (confirmation dialog) on
the screen users already use to manage their food list.
