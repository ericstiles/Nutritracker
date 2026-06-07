# Tasks: Configurable Meal Quick Picks

**Input**: Design documents from `/specs/048-meal-defaults/`
**Prerequisites**: plan.md ✅ spec.md ✅ research.md ✅ data-model.md ✅ quickstart.md ✅

---

## Phase 1: Setup

*No new project initialization required — existing Android + SQLite + Gradle structure is reused.*

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: SQLite table, DAO, and repository interface that all three user stories depend on. Must complete before any user story phase.

- [x] T001 Create V4MealQuickPicks migration class in `app/src/main/java/com/nutritrack/app/db/migrations/V4MealQuickPicks.java` — `CREATE TABLE meal_quick_picks (food_name TEXT NOT NULL, meal_category TEXT NOT NULL, PRIMARY KEY (food_name, meal_category))`
- [x] T002 Register V4MealQuickPicks in `MigrationRegistry.java` and increment `DB_VERSION` from 3 to 4 in `NutriTrackDatabase.java`
- [x] T003 Write `MealQuickPickDaoTest.java` in `app/src/test/java/com/nutritrack/app/db/` with failing tests covering: setQuickPick inserts row, setQuickPick is idempotent (INSERT OR IGNORE), getQuickPicksForMeal returns only that meal's items, removeQuickPick removes specific row, removeAllForFood clears all meal slots for a food, getAllQuickPicks groups by meal, empty meal returns empty list
- [x] T004 Implement `MealQuickPickDao.java` in `app/src/main/java/com/nutritrack/app/db/` with methods: `setQuickPick(String foodName, MealCategory category)`, `getQuickPicksForMeal(MealCategory)`, `removeQuickPick(String foodName, MealCategory)`, `removeAllForFood(String foodName)`, `getAllQuickPicks()` — all tests in T003 must pass
- [x] T005 [P] Create `QuickPickRepository.java` interface in `app/src/main/java/com/nutritrack/app/repository/` with methods matching `MealQuickPickDao`: `getQuickPicksForMeal`, `getAllQuickPicks`, `setQuickPick`, `removeQuickPick`, `removeAllForFood`
- [x] T006 Implement `SqliteQuickPickRepository.java` in `app/src/main/java/com/nutritrack/app/repository/` delegating all calls to `MealQuickPickDao`

---

## Phase 3: User Story 1 — Set a Food as a Quick Pick (P1)

**Story goal**: User opens a food item in `FoodDetailActivity`, sees a "Quick Picks" section with 6 meal slot chips, and can toggle which slots the food appears in.

**Independent test**: Mark "Coffee" as a Breakfast quick pick → verify `SELECT * FROM meal_quick_picks` returns `(Coffee, BREAKFAST)`.

- [x] T007 [P] [US1] Add quick pick string resources to `app/src/main/res/values/strings.xml`: `quick_picks_section_label` ("Quick Picks"), `quick_pick_set_toast` ("Quick pick saved"), `quick_pick_removed_toast` ("Quick pick removed")
- [x] T008 [US1] Add a "Quick Picks" section to `app/src/main/res/layout/activity_food_detail.xml` below the existing meal chip group: a `TextView` label and a horizontal `ChipGroup` (`android:id="@+id/chipGroupQuickPicks"`) containing 6 `Chip` elements (one per meal slot, `style="@style/Widget.MaterialComponents.Chip.Filter"`, `app:checkedIcon` enabled, each with its meal slot ID)
- [x] T009 [US1] Wire up the quick pick chip group in `FoodDetailActivity.java`: on `onCreate`, get `SqliteQuickPickRepository` from `DatabaseProvider`, read current quick pick state for this food via `getAllQuickPicks()`, check/uncheck each chip to reflect current state; on each chip `setOnCheckedChangeListener`, call `setQuickPick` or `removeQuickPick` and show a brief toast

---

## Phase 4: User Story 2 — Quick Pick Chips Display and Tap-to-Insert (P2)

**Story goal**: `MainActivity` reads quick picks from `SqliteQuickPickRepository` instead of `MealSuggestions`. Hardcoded suggestions are deleted. If a meal slot has no configured quick picks, the chip row is hidden.

**Independent test**: With Breakfast quick picks configured in DB, open Breakfast food search → chips appear. With no quick picks configured, chip row is hidden.

- [x] T010 [US2] Update `MainActivity.java`: replace `MealSuggestions.getSuggestionsForCategory(activeMealCategory)` with `new SqliteQuickPickRepository(DatabaseProvider.getDao(this)).getQuickPicksForMeal(activeMealCategory)` in `buildSuggestionRow()`; ensure `filterSuggestionsAgainstFoodList` logic is retained (quick picks are still cross-referenced against the loaded food list)
- [x] T011 [US2] Delete `app/src/main/java/com/nutritrack/app/service/MealSuggestions.java` and remove its import from `MainActivity.java`
- [x] T012 [US2] Add cascade delete to `FoodListDao.java`: in the `delete(String foodName)` method (or equivalent), before deleting the food row call `db.delete("meal_quick_picks", "food_name = ?", new String[]{foodName})`

---

## Phase 5: User Story 3 — Manage All Quick Picks (P3)

**Story goal**: Settings screen has a "Manage Quick Picks" row. Tapping it opens `ManageQuickPicksActivity` listing all quick picks grouped by meal slot with a remove button per item.

**Independent test**: With quick picks set for multiple meals, open Settings → Manage Quick Picks → all entries listed; remove one → it's gone from the list and no longer appears in food search chips.

- [x] T013 [P] [US3] Create `app/src/main/res/layout/activity_manage_quick_picks.xml` with a `RecyclerView` (or `LinearLayout`-based list) showing quick picks grouped by meal slot header, each item having a remove `ImageButton`; include empty-state `TextView` ("No quick picks configured. Open a food item to set one.")
- [x] T014 [US3] Implement `ManageQuickPicksActivity.java` in `app/src/main/java/com/nutritrack/app/ui/`: load all quick picks via `SqliteQuickPickRepository.getAllQuickPicks()`, group by meal slot, render into the list; on remove button tap show a confirmation and call `removeQuickPick`, then refresh the list; show empty state when list is empty
- [x] T015 [US3] Register `ManageQuickPicksActivity` in `app/src/main/AndroidManifest.xml` with label "Manage Quick Picks"; add a clickable row ("Manage Quick Picks") to `SettingsActivity.java` that starts the activity with an explicit intent

---

## Phase 6: Polish

- [x] T016 Run `./gradlew test` — all unit tests (including `MealQuickPickDaoTest`) must pass with no failures
- [x] T017 Run `./gradlew lint` — no new lint errors or warnings introduced by this feature

---

## Dependencies

```
T001 → T002 → T003 → T004 → T006 → T009, T010, T012, T014
                       T005 ↗
T007 (parallel with T003/T004/T005)
T008 → T009
T013 → T014 → T015
T016, T017 (final, after all implementation tasks)
```

**Story dependency order**: US1 and US2 are independent (both depend only on Foundational). US3 depends only on Foundational. All three stories can be implemented in parallel after Phase 2.

---

## Parallel Execution Examples

**Phase 2 parallel opportunity**: T005 (interface) can be written while T003 (DAO tests) and T004 (DAO implementation) are in progress — all different files with no overlap.

**Phase 3 parallel opportunity**: T007 (strings) and T008 (layout XML) can be done in parallel — no shared files.

**Stories parallel opportunity**: US1 (T007-T009), US2 (T010-T012), and US3 (T013-T015) can all proceed in parallel after Phase 2 completes.

---

## Implementation Strategy

**MVP (deliver value immediately)**: Foundational + US2 only.
- Complete T001–T006, then T010–T012.
- This ships with zero hardcoded suggestions and zero chips (empty state) — the app is functional but quick picks are empty.
- Ship US1 (the toggle UI) to allow populating quick picks.
- US3 (management screen) is the lowest priority and can be deferred.

**Recommended order**: T001 → T002 → T003 → T004 + T005 (parallel) → T006 → T007+T008 (parallel) → T009 → T010 → T011 → T012 → T013+T014 → T015 → T016 → T017
