# Tasks: Automated Espresso UI Testing with Emulator

**Input**: Design documents from `/specs/046-espresso-ui-tests/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, quickstart.md

**Organization**: Tasks are grouped by user story. No schema changes — this is a test-only feature.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Audit existing test files to establish baseline before changes.

- [x] T001 Read and audit `app/src/androidTest/java/com/nutritrack/app/ui/DashboardActivityTest.java` — confirm `assertTrue(true)` placeholder locations
- [x] T002 [P] Read and audit `app/src/androidTest/java/com/nutritrack/app/ui/MainActivityTest.java` — identify any credential-dependent tests
- [x] T003 [P] Read and audit `app/src/androidTest/java/com/nutritrack/app/db/SqliteRepositoryIntegrationTest.java` — confirm no changes needed
- [x] T004 [P] Read and audit `app/src/androidTest/java/com/nutritrack/app/repository/SheetsEntryRepositoryIntegrationTest.java` — confirm no `@Ignore` needed

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: No foundational changes required — existing Espresso dependencies are already in `build.gradle`. Proceed directly to user story phases.

**Checkpoint**: Audit complete — implementation can proceed.

---

## Phase 3: User Story 1 — Verified Passing Instrumented Test Suite (Priority: P1) 🎯 MVP

**Goal**: Ensure `./gradlew connectedAndroidTest` produces 0 failures on a connected emulator with no manual intervention beyond starting the emulator.

**Independent Test**: Run `./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.nutritrack.app.db.SqliteRepositoryIntegrationTest` — must pass.

### Implementation for User Story 1

- [x] T005 [US1] Verify `SqliteRepositoryIntegrationTest` passes as-is — no edits expected; document result in task notes
- [x] T006 [P] [US1] Verify `SheetsEntryRepositoryIntegrationTest` passes as-is — confirm no `@Ignore` needed (pure model logic, no credentials)
- [x] T007 [P] [US1] Audit `MainActivityTest.java` and annotate any credential-dependent test with `@org.junit.Ignore("Requires live Google account — run manually")` in `app/src/androidTest/java/com/nutritrack/app/ui/MainActivityTest.java`

**Checkpoint**: All non-`@Ignore`d tests in `SqliteRepositoryIntegrationTest` and `SheetsEntryRepositoryIntegrationTest` pass. `MainActivityTest` has no un-annotated credential-dependent tests.

---

## Phase 4: User Story 2 — UI Smoke Test for Core Navigation (Priority: P2)

**Goal**: Replace the two `assertTrue(true)` placeholder tests in `DashboardActivityTest` with a real Espresso smoke test that launches `DashboardActivity` and asserts at least one UI element is visible without crashing.

**Independent Test**: Run `./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.nutritrack.app.ui.DashboardActivityTest` — must pass with a real assertion (not `assertTrue(true)`).

### Implementation for User Story 2

- [x] T008 [US2] Replace both `assertTrue(true)` placeholder test methods in `app/src/androidTest/java/com/nutritrack/app/ui/DashboardActivityTest.java` with a single smoke test method named `dashboardActivity_launchesWithoutCrash_signInOrDashboardVisible` that:
  - Uses `ActivityScenario.launch(DashboardActivity.class)` in a try-with-resources block
  - Asserts `onView(withId(R.id.sign_in_button)).check(matches(isDisplayed()))` (visible on clean emulator after auth redirect)
  - Adds required imports: `androidx.test.core.app.ActivityScenario`, `androidx.test.espresso.Espresso.onView`, `androidx.test.espresso.action.ViewActions`, `androidx.test.espresso.assertion.ViewAssertions.matches`, `androidx.test.espresso.matcher.ViewMatchers.withId`, `androidx.test.espresso.matcher.ViewMatchers.isDisplayed`

**Checkpoint**: `DashboardActivityTest` passes with a real Espresso assertion. The `assertTrue(true)` placeholders are gone.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [x] T009 Run `./gradlew test` (unit tests) and confirm all pass
- [x] T010 Verify `./gradlew connectedAndroidTest` passes on emulator (or document "no device connected" if emulator unavailable during implementation)
- [x] T011 Confirm HTML report is generated at `app/build/reports/androidTests/connected/debug/index.html`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — audit tasks T001–T004 can all run in parallel
- **Foundational (Phase 2)**: N/A — skipped (no new infrastructure)
- **User Story 1 (Phase 3)**: Depends on audit (T001–T004)
- **User Story 2 (Phase 4)**: Depends on T001 (DashboardActivityTest audit)
- **Polish (Phase 5)**: Depends on all implementation tasks complete

### User Story Dependencies

- **US1 (P1)**: Can start after audit — no dependency on US2
- **US2 (P2)**: Can start after T001 audit — no dependency on US1

### Within Each User Story

- T005, T006, T007 can run in parallel (different files)
- T008 depends on T001 audit completing

---

## Parallel Execution Example

```bash
# Phase 1 — all in parallel:
Task: "Audit DashboardActivityTest.java"       # T001
Task: "Audit MainActivityTest.java"            # T002
Task: "Audit SqliteRepositoryIntegrationTest"  # T003
Task: "Audit SheetsEntryRepositoryIntegrationTest" # T004

# Phase 3 US1 — T005/T006/T007 in parallel:
Task: "Verify SqliteRepositoryIntegrationTest passes"  # T005
Task: "Verify SheetsEntryRepositoryIntegrationTest"    # T006
Task: "Audit/annotate MainActivityTest"                # T007
```

---

## Implementation Strategy

### MVP (User Story 1 Only)

1. Complete Phase 1 audit (T001–T004, parallel)
2. Complete Phase 3 US1 tasks (T005–T007, parallel)
3. **STOP and VALIDATE**: Run `connectedAndroidTest` — must show 0 failures
4. Proceed to US2 (Phase 4) if emulator available

### Incremental Delivery

1. Audit → fix `@Ignore` → confirm SQLite integration tests pass → US1 done
2. Replace `assertTrue(true)` with real Espresso assertion → US2 done
3. Polish: unit tests + HTML report verification

---

## Notes

- No production code changes — test files only
- `DashboardActivity` redirects to `AuthGuardActivity` on a clean emulator (no Google account) — assert `R.id.sign_in_button` which is shown by `AuthGuardActivity`
- `SheetsEntryRepositoryIntegrationTest` tests pure model logic — does NOT need `@Ignore`
- `SqliteRepositoryIntegrationTest` uses `SQLiteDatabase.create(null)` (in-memory) — passes on emulator without changes
- `@Ignore` format: `@org.junit.Ignore("Requires live Google account — run manually")`
