# Tasks: Add Food UX Fixes

**Input**: Design documents from `/specs/020-add-food-ux-fixes/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, quickstart.md ✅

**TDD**: Tasks follow Red → Green order. Test tasks come before the implementation tasks they gate.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete tasks)
- **[Story]**: Which user story this task belongs to

---

## Phase 1: Setup

**Purpose**: No new project setup required — this is a modification to an existing screen.

- [x] T001 Verify `MainActivityTest.java` setUp/tearDown pattern is intact (pre-seeds `FoodListCache`, sets stub `MainActivity.sharedCredential`) in `app/src/androidTest/java/com/nutritrack/app/ui/MainActivityTest.java`

---

## Phase 2: User Story 1 — Instant Search on Screen Open (Priority: P1) 🎯 MVP

**Goal**: Search bar has focus and keyboard is visible every time the Add Food screen appears, with no user tap required.

**Independent Test**: Launch `MainActivity` via Espresso; assert `editSearch` has focus before any user interaction. Verify on both fresh launch and after back-navigation.

- [x] T002 [US1] Write failing Espresso test `searchFieldHasFocusOnOpen` — launch `MainActivity`, assert `onView(withId(R.id.editSearch)).check(matches(hasFocus()))` — verify it FAILS before implementation in `app/src/androidTest/java/com/nutritrack/app/ui/MainActivityTest.java`
- [x] T003 [US1] Add `android:windowSoftInputMode="stateAlwaysVisible|adjustResize"` attribute to the `MainActivity` `<activity>` entry in `app/src/main/AndroidManifest.xml`
- [x] T004 [US1] Add `editSearch.requestFocus()` call inside `onResume()` (after the existing `editSearch.setText("")` line) in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`
- [x] T005 [US1] Run unit tests and verify T002 Espresso test now passes: `./gradlew test` (unit) and confirm no regressions

---

## Phase 3: User Story 2 — Stable Cancel Button Position (Priority: P2)

**Goal**: Cancel button stays pinned to the bottom of the screen regardless of list length or keyboard state.

**Independent Test**: Launch `MainActivity`, type a search query that produces many results, scroll the list — assert `btnCancel` remains displayed at the bottom throughout.

- [x] T006 [US2] Write Espresso test `cancelButtonRemainsVisibleWithLongList` — launch `MainActivity`, type `"a"` to populate list, assert `onView(withId(R.id.btnCancel)).check(matches(isDisplayed()))` before and after scrolling — note if this passes before any code change (pre-passing regression guard) in `app/src/androidTest/java/com/nutritrack/app/ui/MainActivityTest.java`
- [x] T007 [US2] Verify `activity_main.xml` has `android:layout_height="0dp"` and `android:layout_weight="1"` on `recyclerFoods` and that `btnCancel` is a direct child of the root `LinearLayout` outside the RecyclerView — no code change expected; document findings in `app/src/main/res/layout/activity_main.xml`

---

## Final Phase: Polish & Verification

- [x] T008 [P] Run full unit test suite and confirm all pass: `./gradlew test` in repo root
- [ ] T009 Run connected Espresso tests on emulator and confirm T002 and T006 pass: `./gradlew connectedAndroidTest --tests "*.MainActivityTest"` (requires connected emulator or device)
- [x] T010 Commit all changes: `feat: auto-focus search bar and show keyboard on Add Food screen open`

---

## Dependencies

```
T001
  └── T002 (write failing test)
        └── T003 (manifest change — makes T002 pass)
              └── T004 (requestFocus in onResume — covers resume scenario)
                    └── T005 (verify unit tests)

T006 (independent — can run alongside T002)
T007 (independent — verification only, no code change expected)

T008, T009, T010 — final verification, must follow all story phases
```

## Parallel Execution

Tasks with `[P]` or no cross-dependencies can be executed in parallel:

- **T002 and T006** can be written in parallel (both are test additions to the same file, but target different assertions — write sequentially within the file to avoid conflicts)
- **T003 and T007** are in different files and can be done in parallel
- **T008 and T009** can be initiated in parallel (unit vs. instrumented)

## Implementation Strategy

**MVP** (just P1 — User Story 1): T001 → T002 → T003 → T004 → T005

This delivers the highest-impact change (keyboard auto-focus) in 4 tasks with no layout changes.

**Full delivery** adds T006–T007 (confirm button pinning) and T008–T010 (final verification).

Given the research finding that the layout already pins the button correctly, T006 is expected to pass immediately as a regression guard with no implementation required.
