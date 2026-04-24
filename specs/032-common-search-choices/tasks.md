# Tasks: Show Common Choices in Search Bar

**Input**: Design documents from `/specs/032-common-search-choices/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to
- Include exact file paths in descriptions

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: `MealSuggestions` service class — required by both user stories before any UI work begins.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [x] T001 Write failing unit tests for MealSuggestions in `app/src/test/java/com/nutritrack/app/service/MealSuggestionsTest.java` (RED — tests must fail before T002)
- [x] T002 Create `MealSuggestions.java` in `app/src/main/java/com/nutritrack/app/service/MealSuggestions.java` with static `getSuggestionsForCategory(MealCategory)` returning hardcoded food name lists for all 6 categories (GREEN — make T001 tests pass)

**Checkpoint**: `MealSuggestionsTest` passes; `MealSuggestions` compiles and returns non-empty lists for BREAKFAST, SNACK_1, LUNCH, SNACK_2, DINNER, SNACK_3.

---

## Phase 3: User Story 1 — Quick-Add Common Food at Breakfast (Priority: P1) 🎯 MVP

**Goal**: Suggestions row appears when search is empty; tapping a suggestion adds the food to the active meal in one tap.

**Independent Test**: Open food search from Breakfast → suggestions visible → tap one → food added via existing FoodDetailActivity flow.

### Tests for User Story 1 ⚠️

> **Write these tests FIRST — verify they FAIL before implementing T005–T009**

- [x] T003 Write failing unit tests for suggestion show/hide logic and tap handler in `app/src/test/java/com/nutritrack/app/ui/MainActivitySuggestionsTest.java` (RED)

### Implementation for User Story 1

- [x] T004 [P] Update `app/src/main/res/layout/activity_main.xml` — insert `<HorizontalScrollView android:id="@+id/scrollSuggestions">` with inner `<LinearLayout android:id="@+id/layoutSuggestions">` between `editSearch` and `textNoResults`; set initial visibility to `gone`
- [x] T005 Update `app/src/main/java/com/nutritrack/app/ui/MainActivity.java` — add `buildSuggestionRow(MealCategory)` method: retrieve food names from `MealSuggestions.getSuggestionsForCategory()`, filter against `foodRepository.getFoodList()` (exclude names not found), create a `Button` per remaining name and append to `layoutSuggestions`
- [x] T006 Update `app/src/main/java/com/nutritrack/app/ui/MainActivity.java` — call `buildSuggestionRow()` in `onCreate` using the `meal_category` Intent extra; if category is null or `getSuggestionsForCategory()` returns empty, leave `scrollSuggestions` GONE
- [x] T007 Update `app/src/main/java/com/nutritrack/app/ui/MainActivity.java` — update `TextWatcher.onTextChanged`: when query is empty set `scrollSuggestions` to VISIBLE; when non-empty set to GONE
- [x] T008 Update `app/src/main/java/com/nutritrack/app/ui/MainActivity.java` — add tap listener to each suggestion `Button`: find `Food` in `foodRepository.getFoodList()` by name (case-insensitive); if found call `onFoodSelected(food)`; if not found no-op silently
- [x] T009 Update `app/src/main/java/com/nutritrack/app/ui/MainActivity.java` — ensure `onResume` restores suggestions visibility (search field clears → `onTextChanged` fires with empty query → suggestions reappear; verify no extra logic needed)

**Checkpoint**: US1 complete — food search from Breakfast shows suggestions, tapping adds food, typing hides suggestions, clearing restores them.

---

## Phase 4: User Story 2 — Meal-Context-Aware Suggestions (Priority: P2)

**Goal**: Confirm that suggestions shown differ between meal categories (Breakfast ≠ Lunch ≠ Dinner ≠ Snack).

**Independent Test**: Open food search from Lunch → suggestions reflect Lunch items (distinct from Breakfast suggestions); repeat for Dinner and Snack.

### Tests for User Story 2 ⚠️

> **Write these tests FIRST — verify they FAIL (or are skipped) before T011**

- [x] T010 [P] [US2] Write unit tests in `app/src/test/java/com/nutritrack/app/service/MealSuggestionsTest.java` — assert `getSuggestionsForCategory(BREAKFAST)`, `getSuggestionsForCategory(LUNCH)`, `getSuggestionsForCategory(DINNER)`, and `getSuggestionsForCategory(SNACK_1)` each return lists with at least one entry and that BREAKFAST and DINNER lists are not equal

### Implementation for User Story 2

- [x] T011 [US2] Verify `MealSuggestions.java` defines distinct, non-empty suggestion lists for all 6 `MealCategory` values (BREAKFAST, SNACK_1, LUNCH, SNACK_2, DINNER, SNACK_3); update hardcoded lists if any category is missing or shares identical content with another

**Checkpoint**: US2 complete — `MealSuggestionsTest` passes cross-category assertions; device test confirms Lunch search shows different suggestions than Breakfast search.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [x] T012 [P] Update `app/src/main/res/values/strings.xml` — add any new string resources needed for suggestion button labels or accessibility content descriptions (no new strings needed; button labels are set programmatically from food names)
- [x] T013 Run `./gradlew test` and confirm all unit tests pass (T001–T003, T010 phases)
- [ ] T014 Run quickstart.md manual test scenarios on device (Scenarios 1–10) and confirm all pass

---

## Dependencies & Execution Order

### Phase Dependencies

- **Foundational (Phase 2)**: No dependencies — start immediately
- **User Story 1 (Phase 3)**: Depends on Phase 2 complete
- **User Story 2 (Phase 4)**: Depends on Phase 2 complete; can overlap with Phase 3
- **Polish (Phase 5)**: Depends on Phase 3 and Phase 4 complete

### User Story Dependencies

- **US1**: Needs `MealSuggestions` (Phase 2); no dependency on US2
- **US2**: Needs `MealSuggestions` (Phase 2); no dependency on US1 (it is a verification/extension of the same service)

### Within Each Phase

- Tests (T001, T003, T010) MUST be written and verified to FAIL before corresponding implementation
- T004 (layout) and T005–T009 (MainActivity) can be worked in parallel once T003 tests exist
- T012 (strings) can be done in parallel with T013

---

## Parallel Example: Phase 3

```
# After T003 tests are written:
Task T004: Update activity_main.xml layout
Task T005: Add buildSuggestionRow() to MainActivity

# After T004 + T005 complete:
Task T006: Wire onCreate call
Task T007: Update TextWatcher visibility toggle
Task T008: Add tap handler
```

---

## Implementation Strategy

### MVP (User Story 1 Only)

1. Complete Phase 2: Foundational (MealSuggestions service)
2. Complete Phase 3: User Story 1 (layout + MainActivity wiring)
3. **STOP and VALIDATE**: Run quickstart Scenarios 1–5 on device
4. If working → proceed to Phase 4 (US2 verification)

### Incremental Delivery

1. Phase 2 → service ready
2. Phase 3 → US1 functional (add food in one tap from any meal)
3. Phase 4 → US2 verified (context-aware confirmed)
4. Phase 5 → polish, edge cases, full test run

---

## Notes

- [P] tasks operate on different files and have no cross-dependencies
- Constitution requires TDD: T001, T003, T010 MUST run and FAIL before implementing their counterpart tasks
- Food name strings in `MealSuggestions` are placeholders — they should match names that actually exist in the user's Google Sheet food list for the manual tests to pass
- The `onResume` suggestion restoration (T009) is likely already handled by the existing `editSearch.setText("")` call; verify before adding extra logic
