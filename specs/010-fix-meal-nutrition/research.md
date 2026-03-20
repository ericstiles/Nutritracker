# Research: Meal Detail Nutrition Fix (010)

## No Unknowns

This is a targeted bug fix with a fully diagnosed root cause. No NEEDS CLARIFICATION items exist. Decisions below document the analysis and rationale for the chosen approach.

---

## Decision 1: Always Refresh vs. Conditional Refresh for Food List

**Decision**: Always call `refreshFoodList()` when `MealDetailActivity` loads, removing the `if (foods.isEmpty())` guard.

**Rationale**:
- The original `if (foods.isEmpty())` guard meant the food list was only fetched from the network when the local cache was completely empty. A populated-but-stale cache would never be refreshed.
- `SheetEntry` stores only food name and serving count — no per-serving nutrition. Nutrition must be looked up by matching food name against the `Food` objects in the food list.
- If the cache has food entries but the names no longer match the daily sheet entries (due to any edits, whitespace differences, or additions since last refresh), `findFood()` returns null for all entries and totals stay zero.
- `MainActivity` (food search screen) already calls `refreshFoodList()` unconditionally on every open. `MealDetailActivity` should be consistent.
- The Meal Detail page already shows a loading overlay (`textLoadingMealTotals`) while data is being fetched, covering the additional latency of the food list refresh.

**Alternatives considered**:
- *Keep conditional refresh, add trim/case-insensitive matching*: Would fix whitespace mismatches but not stale cache mismatches (newly added or renamed foods). Rejected — partial fix.
- *Pre-load food list on sign-in and share globally*: More complex architecture change, out of scope for a targeted bug fix. Rejected — YAGNI.
- *Add a "food list version" check to decide when to refresh*: Requires server-side versioning that does not exist in the Google Sheets data model. Rejected — not feasible.

---

## Decision 2: Scope of Change

**Decision**: Limit the change to `loadEntriesAndTotals()` in `MealDetailActivity`. No changes to `MealTotalsService`, `MealDetailEntryAdapter`, `SheetsFoodRepository`, or any other class.

**Rationale**:
- The adapter code already handles null nutrition gracefully (`textMealEntryNutrition.setVisibility(View.GONE)` when `nutritionMap.get(foodName) == null`). Once the food list is populated, the adapter renders correctly without modification.
- `MealTotalsService.compute()` already handles the empty-foods case by returning `DailyTotals.zero()`. Once the food list is populated, totals compute correctly.
- The bug is purely in data loading order/reliability, not in computation or rendering logic.

**Alternatives considered**:
- *Add trim/case-insensitive matching to `MealTotalsService.findFood()`*: Defensive improvement but not necessary once the food list is reliably loaded. Deferred — can be added separately if name mismatch bugs surface.

---

## Decision 3: Test Strategy

**Decision**: Write a new JUnit unit test `shouldComputeNonZeroTotalsAfterRefresh` in `MealDetailActivityLoadTest.java` that verifies the refresh-always path by testing `MealTotalsService.compute()` with a populated food list (not an empty one).

**Rationale**:
- `MealTotalsService.compute()` is pure Java (no Android dependencies) and already has 3 unit tests. A fourth test that asserts non-zero totals when a matching food list is provided directly validates the behavior the bug fix relies on.
- The Espresso integration test (`MealDetailActivityTest`) covers end-to-end flow. The unit test validates the service contract.
- Constitution mandates TDD: test must be written and confirmed failing (against the old conditional-refresh code or an empty food list) before the fix is confirmed green.

**Alternatives considered**:
- *Robolectric test for `MealDetailActivity.loadEntriesAndTotals()`*: Tests the full loading path but requires Android test infrastructure. The simpler `MealTotalsService` unit test covers the core behavior. Deferred.
