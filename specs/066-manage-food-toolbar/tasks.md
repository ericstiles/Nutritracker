# Tasks: Green Toolbar with Back Navigation on Manage Food List Screen

**Input**: Design documents from `/specs/066-manage-food-toolbar/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1)
- Exact file paths included in all descriptions

---

## Phase 1: Setup

**Purpose**: No new dependencies, no new files, no project structure changes needed for this feature.

_No setup tasks — proceed directly to User Story phase._

---

## Phase 2: Foundational

**Purpose**: No shared infrastructure changes — this feature touches a single Activity method. No foundational phase needed.

_No foundational tasks — proceed directly to User Story phase._

---

## Phase 3: User Story 1 — Back Navigation from Manage Food List (Priority: P1) 🎯 MVP

**Goal**: Display a green action bar with a back arrow on the Manage Food List screen, matching the style of MealDetailActivity. Tapping the arrow returns the user to the previous screen.

**Independent Test**: Open the app → tap "Manage Food List" → verify green toolbar with back arrow and title "Manage Food List" appears → tap back arrow → verify dashboard is restored.

### Implementation for User Story 1

- [x] T001 [US1] In `ManageFoodListActivity.onCreate()`, add `if (getSupportActionBar() != null) { getSupportActionBar().setDisplayHomeAsUpEnabled(true); }` after `setContentView()` in `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java`
- [x] T002 [US1] Add `onOptionsItemSelected(MenuItem item)` override to `ManageFoodListActivity`: if `item.getItemId() == android.R.id.home` call `finish()` and return `true`; else return `super.onOptionsItemSelected(item)` in `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java`
- [x] T003 [US1] Add `import android.view.MenuItem;` to imports in `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java`

**Checkpoint**: Build succeeds; Manage Food List screen shows green toolbar with back arrow; tapping it returns to dashboard.

---

## Phase 4: Polish & Cross-Cutting Concerns

- [x] T004 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew testDebugUnitTest` and confirm all existing tests still pass
- [x] T005 Run `/android-lint` and confirm no new errors

---

## Dependencies & Execution Order

### Phase Dependencies

- **User Story 1 (Phase 3)**: No dependencies — start immediately
- **Polish (Phase 4)**: Depends on Phase 3 complete

### Within User Story 1

- T001 (enable up button) must precede T002 (handler), though both touch the same file — run sequentially
- T003 (import) can be done alongside T001 or T002

### Parallel Opportunities

None — all tasks touch the same file (`ManageFoodListActivity.java`); run sequentially.

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Add `setDisplayHomeAsUpEnabled(true)` in `onCreate()` (T001)
2. Add `onOptionsItemSelected()` override (T002)
3. Add `MenuItem` import (T003)
4. Build, install, verify visually
5. Run full test suite (T004) and lint (T005)

### Total

- **5 tasks** across 2 active phases
- **1 modified file**: `ManageFoodListActivity.java`
- **No parallel opportunities** (single file)
