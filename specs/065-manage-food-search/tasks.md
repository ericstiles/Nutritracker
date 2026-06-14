# Tasks: Search Filter on Manage Food List Screen

**Input**: Design documents from `/specs/065-manage-food-search/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2)
- Exact file paths included in all descriptions

---

## Phase 1: Setup

**Purpose**: No new dependencies or project structure changes are required for this feature. All changes occur in existing files (two layout files, one Java source file, one test file).

_No setup tasks — proceed directly to Foundational phase._

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Layout and string resources that both user stories depend on. Must complete before any adapter or Activity code changes.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [x] T001 Add `search_food_hint` and `manage_food_empty_search` string resources to `app/src/main/res/values/strings.xml`
- [x] T002 Add `EditText` (`@+id/etSearch`, hint `@string/search_food_hint`, `inputType="text"`, `singleLine="true"`) and `TextView` (`@+id/tvEmptySearch`, text `@string/manage_food_empty_search`, `visibility="gone"`) above the RecyclerView in `app/src/main/res/layout/activity_manage_food_list.xml`

**Checkpoint**: Layout and string resources in place — adapter and Activity implementation can proceed.

---

## Phase 3: User Story 1 — Real-Time Name Filter (Priority: P1) 🎯 MVP

**Goal**: As the user types in the search bar, the list filters in real time to show only items whose names contain the typed text; clearing the field restores the full list; a no-match query shows an empty state message.

**Independent Test**: Open Manage Food List with multiple food items. Type a partial name → confirm only matching items appear. Clear the field → confirm all items return. Type a non-matching term → confirm empty state message shows.

### Tests for User Story 1 (TDD — write FIRST, verify RED before implementation)

- [x] T003 [US1] Create `ManageFoodListAdapterTest` with `filter_returnsAllItemsWhenQueryIsEmpty` test in `app/src/test/java/com/nutritrack/app/ui/ManageFoodListAdapterTest.java`
- [x] T004 [P] [US1] Add `filter_returnsEmptyWhenNoMatch` test to `app/src/test/java/com/nutritrack/app/ui/ManageFoodListAdapterTest.java`
- [x] T005 [P] [US1] Add `filter_treatsWhitespaceOnlyAsEmpty` test to `app/src/test/java/com/nutritrack/app/ui/ManageFoodListAdapterTest.java`
- [x] T006 [P] [US1] Add `filter_preservesRecipeFlag` test to `app/src/test/java/com/nutritrack/app/ui/ManageFoodListAdapterTest.java`

### Implementation for User Story 1

- [x] T007 [US1] Refactor `FoodListManageAdapter` inner class to dual-list state: rename existing `foods` field to `allFoods` (master, never mutated after construction) and add `displayedFoods` list in `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java`
- [x] T008 [US1] Implement `filter(String query)` method on `FoodListManageAdapter`: trim query; if empty set `displayedFoods = new ArrayList<>(allFoods)`; else filter by `name.toLowerCase().contains(query.toLowerCase())`; call `notifyDataSetChanged()`; return `displayedFoods.isEmpty() && !query.trim().isEmpty()` in `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java`
- [x] T009 [US1] Update all `FoodListManageAdapter` methods (`getItemCount`, `onBindViewHolder`, `getItem`, `isRecipeAt`, `removeAt`, `removeByName`, `getFoods`) to operate on `displayedFoods` instead of `allFoods` in `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java`
- [x] T010 [US1] Bind `etSearch` (`EditText`) and `tvEmptySearch` (`TextView`) in `ManageFoodListActivity.onCreate()` in `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java`
- [x] T011 [US1] Wire `TextWatcher` on `etSearch` in `ManageFoodListActivity.onCreate()`: `afterTextChanged` calls `adapter.filter(text.toString())`; toggle `tvEmptySearch` to `VISIBLE` / `rvFoodList` to `GONE` when `filter()` returns true, and reverse when false in `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java`
- [x] T012 [US1] In `ManageFoodListActivity.onResume()`, add `etSearch.setText("")` and `adapter.filter("")` to clear search state on every screen re-entry in `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java`
- [x] T013 [US1] Run `./gradlew test --tests "com.nutritrack.app.ui.ManageFoodListAdapterTest"` and confirm T003–T006 tests pass (GREEN)

**Checkpoint**: Real-time filter, empty state, and search-clear-on-resume all functional. User Story 1 independently testable.

---

## Phase 4: User Story 2 — Case-Insensitive Matching (Priority: P2)

**Goal**: Searches match regardless of capitalization — "BANANA", "banana", and "Banana" all return the same results.

**Independent Test**: With food item "Chicken Breast" in the list, type "CHICKEN" and confirm "Chicken Breast" appears.

### Tests for User Story 2 (TDD — write FIRST)

- [x] T014 [US2] Add `filter_returnMatchingItemsCaseInsensitive` test to `app/src/test/java/com/nutritrack/app/ui/ManageFoodListAdapterTest.java`

### Implementation for User Story 2

- [x] T015 [US2] Verify `filter()` in `FoodListManageAdapter` uses `name.toLowerCase().contains(query.toLowerCase())` — this should already be correct from T008; if not, fix the comparison in `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java`
- [x] T016 [US2] Run `./gradlew test --tests "com.nutritrack.app.ui.ManageFoodListAdapterTest"` and confirm T014 case-insensitive test passes (GREEN)

**Checkpoint**: All 5 adapter unit tests pass. Both user stories fully functional.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [x] T017 Run full unit test suite with `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test` and confirm all tests pass
- [x] T018 Run `/android-lint` and confirm no new errors introduced

---

## Dependencies & Execution Order

### Phase Dependencies

- **Foundational (Phase 2)**: No dependencies — start immediately
- **User Story 1 (Phase 3)**: Depends on Phase 2 (layout + strings must exist before binding views)
- **User Story 2 (Phase 4)**: Depends on Phase 3 (filter() method must exist before verifying case behavior)
- **Polish (Phase 5)**: Depends on all user story phases complete

### Within Each User Story

- Tests (T003–T006, T014) MUST be written and confirmed to FAIL before their implementation tasks
- Dual-list refactor (T007) must complete before filter() implementation (T008)
- filter() (T008) must complete before method updates (T009)
- View binding (T010) must complete before TextWatcher wiring (T011)
- All implementation tasks must complete before test run (T013, T016)

### Parallel Opportunities

- T004, T005, T006 can run in parallel (all adding tests to same file — run sequentially if single agent)
- T001 and T002 are independent (different files) — run in parallel

---

## Parallel Example: Foundational Phase

```bash
# These two tasks target different files:
Task: "Add string resources to strings.xml"   # T001
Task: "Add layout views to activity_manage_food_list.xml"  # T002
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 2: Foundational (strings + layout)
2. Complete Phase 3: User Story 1 (dual-list adapter + TextWatcher + empty state)
3. **STOP and VALIDATE**: Full list shown on open; filter narrows on type; clear restores; no-match shows empty state
4. Proceed to Phase 4 (US2) — case-insensitive is already baked into filter() from T008

### Incremental Delivery

1. Layout + strings → Foundational ready
2. Adapter + Activity wiring → Real-time filter works (MVP)
3. Case-insensitive test added → Formally verified
4. Lint + full test run → Ready to merge
