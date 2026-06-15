# Research: Fix Add Food to List Sheets Column Mapping

## Decision 1: Replace hand-built row with `NewFoodListEntry.toRowValues()`

**Decision**: In `SheetsFoodRepository.addFoodToList()`, replace the manually constructed
9-value `List<Object> row` with `entry.toRowValues()`.

**Rationale**: `NewFoodListEntry.toRowValues()` (model/NewFoodListEntry.java:98-118)
already produces a correctly-ordered 17-value row (A=Name, B=Category, C=ServingSize,
D=Default, E=Measurement, F=Calories, G=FatCalories (auto-computed from Total Fat), H=Protein,
I=TotalFat, J=SatFat, K=NetCarbs, L=Carbohydrates, M=Fiber, N=Sugar, O=Cholesterol,
P=Sodium, Q=Potassium) that matches the 17-column layout used by `sortFoodListByName()`'s
sort range (`setEndColumnIndex(17)`). This is the single existing source of truth for "what
a List row looks like" and was already correct — `addFoodToList()` simply never used it.

**Alternatives considered**:
- *Patch the existing 9-value row to add the missing fields in their current (wrong)
  positions*: rejected — would perpetuate the column-order mismatch with `parseRow()` and
  `toRowValues()`, just with fewer blanks.
- *Introduce a new shared "row builder" abstraction*: rejected — `toRowValues()` already
  is that abstraction; adding another would violate YAGNI/SOLID (duplicate responsibility).

## Decision 2: Update append range from `List!A:J` to `List!A:Q`

**Decision**: Change the `.append(spreadsheetId, "List!A:J", body)` call to
`"List!A:Q"` to match the 17-column row now being written.

**Rationale**: The Sheets API `append` range determines which columns the appended row
can occupy; A:J (10 columns) would truncate or misplace a 17-value row. A:Q (17 columns,
A through Q) matches `toRowValues()`'s output and the `sortFoodListByName()` sort range.

**Alternatives considered**: None — this is a direct consequence of Decision 1.

## Decision 3: Extend `parseRow()` / `refreshFoodList()` to read the full 17 columns

**Decision**: Extend `parseRow()` to additionally read columns I–Q (TotalFat, SatFat,
NetCarbs, Carbohydrates, Sugar, Cholesterol, Sodium, Potassium) when present, passing them
to the existing 17-arg `Food` constructor (model/Food.java:41-64), and widen
`FOOD_LIST_RANGE` from `"List!A2:J"` to `"List!A2:Q"`.

**Rationale**: FR-005 requires that a newly-added food round-trip correctly when the app
refreshes its food list from the spreadsheet (used by the PubSub food-list-sync path,
feature 062). Without this change, `addFoodToList()` would write all 17 columns correctly,
but `refreshFoodList()`/`parseRow()` would still only read 10 columns and construct `Food`
via the abbreviated constructor — silently dropping category/totalFat/satFat/netCarbs/
sugar/cholesterol/sodium/potassium on read, even though they're present in the sheet. The
`Food` model already has a 17-arg constructor (model/Food.java:41) that accepts all of
these fields, so no model change is needed — only the parsing logic.

This must preserve `parseRow()`'s existing backward-compatible offset logic (9-column vs.
10-column rows, detected by whether `row.get(1)` parses as a number) for **existing** rows
that predate this fix and still only have 9 or 10 columns — those rows must continue to
parse exactly as they do today (existing tests `shouldParseValidRowIntoFood`,
`shouldParseTenColumnRowWithCategoryColumn`, etc. must remain green). The new 17-column
case is additive: when `row.size() >= 17` (or `>= 16` for the no-category legacy layout),
also read columns I–Q (or J–Q with offset) into the extra `Food` fields; otherwise default
those fields to 0/false as today.

**Alternatives considered**:
- *Leave `parseRow()`/`refreshFoodList()` unchanged, fix write-side only*: rejected — the
  user-visible spreadsheet would then be correct, but any device that refreshes its local
  food list cache from Sheets (FoodListSyncService / pubsub flow) would still silently
  drop the new food's full nutrition data, defeating FR-005/FR-006. Per the constitution's
  "fix root cause, not symptom" intent, both sides of the same column contract should be
  fixed together since they're in the same class and the read side already has the
  necessary `Food` constructor.
- *Bump `FOOD_LIST_RANGE` but not `parseRow()`*: rejected — `parseRow()` is what actually
  ignores extra columns; widening the fetched range alone has no effect without also
  reading the new columns.

## Decision 4: Testing approach

**Decision**: Add new unit tests to `SheetsFoodRepositoryTest` (Mockito-based, matching
existing style):
1. `addFoodToList_appendsFullSeventeenColumnRowInCorrectOrder` — captures the `ValueRange`
   passed to `values().append(...)`, asserts it equals `entry.toRowValues()` and that the
   range argument is `"List!A:Q"`.
2. `addFoodToList_writesZeroForUnsetOptionalFields` — same as above but with a
   `NewFoodListEntry` built with several nutrient fields at 0, asserting those positions
   are `0.0` (not null/blank) and other positions are unaffected.
3. `parseRow_seventeenColumnRowPopulatesAllNutritionFields` — a full 17-value row asserting
   `getCategory()`-equivalent (via category not stored on `Food`... see note below),
   `getTotalFat()`, `getSatFat()`, `getCarbohydrates()`, `getSugar()`, `getCholesterol()`,
   `getSodium()`, `getPotassium()`, and `getCarbs()` (net carbs) all match the input row.
4. Existing `shouldParseValidRowIntoFood`, `shouldParseTenColumnRowWithCategoryColumn`,
   `shouldReadDefaultColumnValue`, `shouldDefaultToZeroWhenDefaultColumnIsBlank`, etc. must
   remain green unchanged (regression guard for legacy 9/10-column rows).

**Note on Category**: `Food` (model/Food.java) has no `category` field/getter — category
is not part of the `Food` domain model returned by `parseRow()`. FR-001 (write) still
requires Category to be written to column B; FR-005/FR-006 (read-back round trip) apply to
the fields the `Food` model actually carries (total fat, sat fat, net carbs, carbohydrates,
sugar, cholesterol, sodium, potassium). Category round-trip into `Food` is out of scope
(would require a `Food` model change, which is a larger change than this bug fix) — this is
recorded as an assumption in data-model.md.

**Rationale**: Matches existing test file conventions (`MockitoJUnitRunner.StrictStubs`,
`ArgumentCaptor`), satisfies the constitution's TDD requirement (RED before GREEN), and
directly verifies the contract described in Decisions 1–3 without needing a live Sheets
connection.
