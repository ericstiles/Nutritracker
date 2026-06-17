# Research: Macro Totals Display

**Feature**: 073-macro-display | **Date**: 2026-06-17

## R1: Where do carbs and fat live in the data layer?

**Decision**: Use existing `carbohydrates` and `total_fat` columns in `food_entries` table.

**Rationale**: V1InitialSchema already defines these columns. V6FoodEntryNutritionSnapshot confirms they are populated per-entry with snapshot values. `SheetEntry` already exposes `getCarbohydratesTotal()` and `getTotalFatTotal()` (serving-count-multiplied). No schema migration needed.

**Alternatives considered**:
- Derive from `food_list` at query time — rejected; `food_entries` already stores snapshot values per entry, consistent with how calories/protein/fiber work.
- Add a separate aggregation table — rejected; YAGNI, the existing `getDailyTotals()` SQL pattern handles this.

## R2: How should DailyTotals be extended?

**Decision**: Add `carbs` and `fat` fields to the immutable `DailyTotals` class (constructor, getters, `zero()`).

**Rationale**: DailyTotals is a simple immutable value object with four fields. Adding two more follows the same pattern. All call sites construct via `new DailyTotals(...)` or `DailyTotals.zero()` — both must be updated.

**Alternatives considered**:
- Create a separate `MacroTotals` class — rejected; splits related data unnecessarily, violates cohesion.
- Use a Map — rejected; loses type safety and readability.

## R3: Dashboard and MealDetail layout pattern

**Decision**: Follow the existing four-field nutrition card pattern. Add two TextViews for carbs and fat in the same card, matching the style of existing calorie/protein/fiber TextViews.

**Rationale**: Both `activity_dashboard.xml` and `activity_meal_detail.xml` use a linear nutrition summary card with consistently styled TextViews. Adding two more maintains visual consistency.

**Alternatives considered**:
- Separate card for macros — rejected; fragments the display, adds visual noise.
- Replace fat calories with total fat — rejected; spec says fat calories remain as a separate existing field.

## R4: Which callers of DailyTotals constructor need updating?

**Decision**: Three call sites need updating:
1. `FoodEntryDao.getDailyTotals()` — SQL and cursor reading (line 134-158)
2. `FoodEntryDao.getWeeklyTotals()` — SQL and cursor reading (line 160-216)
3. `MealTotalsService.compute()` — SheetEntry aggregation loop (line 11-29)

**Rationale**: Grep confirms these are the only places that construct `DailyTotals` objects (plus `DailyTotals.zero()`).
