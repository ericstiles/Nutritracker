# Research: Meal Detail View (009)

## Decision 1: How to Compute Meal-Level Nutrition Totals

**Decision**: Compute meal totals from the local food-list cache (`FoodListCache`) using
`NutritionCalculator.calculate(food, servings)` for each entry, then sum into a
`DailyTotals` object.

**Rationale**:
- `SheetEntry` stores only `foodName`, `servingCount`, `mealCategory`, `rowIndex`.
  It does not carry per-serving nutrition values.
- The daily Google Sheet stores pre-computed day-level totals in row 3 (columns E–N),
  but there are no per-meal subtotal rows in the sheet schema.
- The food list cache (`FoodListCache`) is populated from Google Sheets at startup and
  held in SharedPreferences. It maps food names to `Food` objects that carry
  `calories`, `fatCalories`, `protein`, `fiber` per serving.
- Looking up each entry's `Food` from the cache and multiplying by `servingCount` is
  fast (in-memory) and requires no additional network calls.
- `NutritionCalculator.calculate(food, servings)` already encapsulates this math and
  returns a `NutritionPreview`. Summing previews into a `DailyTotals` is a thin
  aggregation step in a new `MealTotalsService`.

**Alternatives considered**:
- *Read per-entry nutrition columns from the sheet*: The daily sheet schema (A:C = header/
  food/servings) does not have per-entry nutrition columns. Adding them would require a
  sheet schema change — too wide in scope.
- *Add a `getMealTotals(date, meal)` method to `SheetsEntryRepository`*: Would require a
  new network call for data already available locally. Rejected in favour of the cache
  approach.
- *Store meal totals as formula rows in the sheet*: Requires sheet schema changes and adds
  coupling between the app and the sheet structure. Rejected.

---

## Decision 2: Reuse `DailyTotals` as the Meal Totals Type

**Decision**: Represent meal-level totals as a `DailyTotals` object (same four fields:
calories, fatCalories, protein, fiber).

**Rationale**:
- `DailyTotals` is already immutable, has `zero()`, and is exactly the shape needed.
- Introducing a `MealTotals` wrapper class would add a type with identical fields and no
  added semantics.
- The UI (nutrition summary card) shows the same four values regardless of whether it
  represents a day total or a meal total.

**Alternatives considered**:
- *New `MealTotals` type*: Adds no value; `DailyTotals` has an accurate data shape and
  existing test coverage for its own behaviour. Rejected per YAGNI.

---

## Decision 3: How to Filter Entries by Meal

**Decision**: Call the existing `EntryRepository.getEntries(date)` which returns all
entries for the day, then filter client-side by `SheetEntry.getMealCategory()`.

**Rationale**:
- The repository already loads all entries for a date in one batch call (columns A:C).
  A separate filtered API would require a second Sheets read for the same range.
- Client-side filtering is trivial (`O(n)`, n typically < 30) and keeps the repository
  interface unchanged.

**Alternatives considered**:
- *Add a `getEntriesForMeal(date, meal)` method to `EntryRepository`*: Requires a new
  interface method and implementation. The only difference from `getEntries` is client-
  side filtering — not worth a new API. Rejected.

---

## Decision 4: Where Chips Navigate

**Decision**: Change `DashboardActivity` chip click handlers from `launchFoodSearchWithMeal()`
to a new `launchMealDetail(MealCategory)` method. The "Add Food" button on the dashboard
remains the primary path for adding food to any meal.

**Rationale**:
- The spec requires chips to navigate to the Meal Detail page.
- The spec explicitly marks adding entries as out of scope for this feature.
- The existing "Add Food" button still opens food search without a pre-selected meal;
  users can select a meal there.

**Alternatives considered**:
- *Keep chips going to food search AND add a separate "view meal" icon per chip*: More
  complex UI, out of scope, not requested.

---

## No Unresolved Clarifications

All `[NEEDS CLARIFICATION]` markers were resolved during spec writing. No blockers remain
for Phase 1 design.
