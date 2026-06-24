# Tasks: Progress Visualization

**Input**: Design documents from `/specs/075-progress-visualization/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, quickstart.md

**Tests**: Included — TDD is mandatory per constitution and CLAUDE.md.

**Organization**: Tasks grouped by user story for independent implementation and testing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story (US1, US2, US3)
- Exact file paths included

---

## Phase 1: Setup

**Purpose**: Add MPAndroidChart dependency and JitPack repository

- [x] T001 Add JitPack repository to project-level `settings.gradle` or `build.gradle` `dependencyResolutionManagement.repositories`
- [x] T002 Add `implementation 'com.github.PhilJay:MPAndroidChart:v3.1.0'` to `app/build.gradle` dependencies
- [x] T003 Verify build compiles with `./gradlew assembleDebug`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Add date-range query method needed by both visualization screens

**⚠️ CRITICAL**: US1 and US2 depend on this phase

### Tests

- [x] T004 [P] Write test `getDailyTotalsForDateRange_returnsMapOfDateToTotals` in `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java` — verify range query returns correct aggregated totals for dates with entries
- [x] T005 [P] Write test `getDailyTotalsForDateRange_excludesDatesWithNoEntries` in `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java` — verify missing dates are not in result map
- [x] T006 [P] Write test `getDailyTotalsForDateRange_returnsEmptyMapWhenNoData` in `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java` — verify empty range returns empty map

### Implementation

- [x] T007 Implement `getDailyTotalsForDateRange(String startDate, String endDate)` returning `Map<String, DailyTotals>` in `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` — uses GROUP BY date query per research.md R4
- [x] T008 Run tests — T004, T005, T006 must pass

**Checkpoint**: Foundation ready — both user stories can now proceed

---

## Phase 3: User Story 1 — View Weight Trend (Priority: P1) 🎯 MVP

**Goal**: Tap weight chip on dashboard → dedicated weight progress page with line chart of daily weight over time

**Independent Test**: Tap weight chip, verify weight line chart renders with data from `daily_snapshots`. Date range chips switch between 7/30/90 day views. Empty state shown when <2 data points.

### Tests for User Story 1

- [x] T009 [P] [US1] Write test `weightProgressActivity_launchesSuccessfully` in `app/src/test/java/com/nutritrack/app/ui/WeightProgressActivityTest.java` — Robolectric launch test
- [x] T010 [P] [US1] Write test `weightProgressActivity_showsEmptyStateWhenNoData` in `app/src/test/java/com/nutritrack/app/ui/WeightProgressActivityTest.java`
- [x] T011 [P] [US1] Write test `weightProgressActivity_showsEmptyStateWhenOneDataPoint` in `app/src/test/java/com/nutritrack/app/ui/WeightProgressActivityTest.java`
- [x] T012 [P] [US1] Write test `getWeightsForDateRange_returnsOnlyDatesWithData` in `app/src/test/java/com/nutritrack/app/db/DailySnapshotDaoTest.java` — already covered by existing tests

### Implementation for User Story 1

- [x] T013 [P] [US1] Create layout `app/src/main/res/layout/activity_weight_progress.xml` — ChipGroup (7d/30d/90d chips, 30d selected by default), MPAndroidChart `LineChart`, empty state `TextView` (hidden by default), FAB for logging weight
- [x] T014 [P] [US1] Register `WeightProgressActivity` in `app/src/main/AndroidManifest.xml`
- [x] T015 [US1] Create `app/src/main/java/com/nutritrack/app/ui/WeightProgressActivity.java` — loads weight data via `DailySnapshotDao.getWeightsForDateRange()`, transforms to MPAndroidChart `Entry` list, configures `LineChart` with date X-axis labels, handles empty state (<2 points), wires ChipGroup listener to reload data for selected range
- [x] T016 [US1] Change `chipWeight.setOnClickListener` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` from `launchWeightEntry()` to launch `WeightProgressActivity`
- [x] T017 [US1] Add "Log Weight" FAB on `WeightProgressActivity` that launches `WeightEntryActivity` (preserves existing weight entry workflow)
- [x] T018 [US1] Run all tests — T009–T012 must pass, existing tests must not regress. Also updated ArchUnit frozen store for new Activity.

**Checkpoint**: Weight trend visualization complete and independently testable

---

## Phase 4: User Story 2 — View Nutritional Content Trends (Priority: P2)

**Goal**: Tap daily nutrition totals card on dashboard → dedicated nutrition trends page with line charts of calories, protein, carbs, fat over time

**Independent Test**: Tap nutrition totals card, verify nutrition trend lines render from aggregated food entry data. Date range chips switch views. Empty state shown when <2 data points.

### Tests for User Story 2

- [x] T019 [P] [US2] Write test `nutritionTrendsActivity_launchesSuccessfully` in `app/src/test/java/com/nutritrack/app/ui/NutritionTrendsActivityTest.java` — Robolectric launch test
- [x] T020 [P] [US2] Write test `nutritionTrendsActivity_showsEmptyStateWhenNoData` in `app/src/test/java/com/nutritrack/app/ui/NutritionTrendsActivityTest.java`
- [x] T021 [P] [US2] Write test `nutritionTrendsActivity_showsEmptyStateWhenOneDataPoint` in `app/src/test/java/com/nutritrack/app/ui/NutritionTrendsActivityTest.java`

### Implementation for User Story 2

- [x] T022 [P] [US2] Create layout `app/src/main/res/layout/activity_nutrition_trends.xml` — ChipGroup (7d/30d/90d chips, 30d selected), MPAndroidChart `LineChart`, empty state `TextView`, legend via LineDataSet labels
- [x] T023 [P] [US2] Register `NutritionTrendsActivity` in `app/src/main/AndroidManifest.xml`
- [x] T024 [US2] Create `app/src/main/java/com/nutritrack/app/ui/NutritionTrendsActivity.java` — loads nutrition data via `FoodEntryDao.getDailyTotalsForDateRange()`, creates `LineDataSet` per nutrient (calories, protein, carbs, fat) with distinct colors, configures `LineChart` with date X-axis labels, handles empty state, wires ChipGroup listener
- [x] T025 [US2] Add click listener on the nutrition totals `MaterialCardView` (id: cardNutritionTotals) in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` to launch `NutritionTrendsActivity`
- [x] T026 [US2] Run all tests — T019–T021 must pass, existing tests must not regress. Also updated ArchUnit frozen store.

**Checkpoint**: Both weight and nutrition trend visualizations complete and independently testable

---

## Phase 5: User Story 3 — Navigate Date Range (Priority: P3)

**Goal**: Date range switching (7d/30d/90d) works on both chart screens with correct data filtering

**Independent Test**: Select each date range option on both screens, verify chart updates to correct time window. Selecting a range longer than available data shows all data without error.

*Note: The ChipGroup UI and basic range selection are already wired in US1 and US2. This phase adds edge case handling and verifies cross-screen consistency.*

### Tests for User Story 3

- [x] T027 [P] [US3] Write test `weightProgress_chipGroupHasThreeChips` in `app/src/test/java/com/nutritrack/app/ui/WeightProgressActivityTest.java`
- [x] T028 [P] [US3] Write test `weightProgress_defaultsTo30dayRange` in `app/src/test/java/com/nutritrack/app/ui/WeightProgressActivityTest.java`
- [x] T029 [P] [US3] Write test `nutritionTrends_chipGroupHasThreeChips` in `app/src/test/java/com/nutritrack/app/ui/NutritionTrendsActivityTest.java`
- [x] T030 [P] [US3] Write test `nutritionTrends_defaultsTo30dayRange` in `app/src/test/java/com/nutritrack/app/ui/NutritionTrendsActivityTest.java`

### Implementation for User Story 3

- [x] T031 [US3] Verified date range calculation in `WeightProgressActivity` — SQL BETWEEN + only-dates-with-data pattern naturally clips to available data
- [x] T032 [US3] Verified date range calculation in `NutritionTrendsActivity` — same correct clipping behavior
- [x] T033 [US3] Run all tests — all pass, no regressions

**Checkpoint**: All user stories complete — full feature is functional

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Quality verification and cleanup

- [x] T034 Run `./gradlew testDebugUnitTest` — all tests pass
- [x] T035 Run `./gradlew jacocoCoverageVerification` — coverage gate passes (70% non-UI)
- [x] T036 Run `./gradlew lint` — no new warnings introduced
- [ ] T037 Verify quickstart.md scenarios work end-to-end on emulator — requires device, skipped

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — start immediately
- **Foundational (Phase 2)**: Depends on Phase 1 — BLOCKS all user stories
- **US1 (Phase 3)**: Depends on Phase 2 — can proceed independently
- **US2 (Phase 4)**: Depends on Phase 2 — can proceed in parallel with US1
- **US3 (Phase 5)**: Depends on US1 and US2 (verifies range selection on both screens)
- **Polish (Phase 6)**: Depends on all user stories complete

### User Story Dependencies

- **US1 (Weight Trend)**: Independent after Phase 2 — no dependency on US2
- **US2 (Nutrition Trends)**: Independent after Phase 2 — no dependency on US1
- **US3 (Date Range)**: Depends on US1 + US2 (validates behavior on both screens)

### Parallel Opportunities

- T004, T005, T006 can run in parallel (different test methods, same file)
- T009–T012 can run in parallel (different test classes/methods)
- T013, T014 can run in parallel (layout vs manifest)
- T019–T021 can run in parallel (different test methods)
- T022, T023 can run in parallel (layout vs manifest)
- T027–T030 can run in parallel (different test methods)
- **US1 and US2 can be implemented in parallel** (different Activities, different data sources)

---

## Parallel Example: User Story 1

```bash
# Tests in parallel:
Task T009: "Robolectric launch test for WeightProgressActivity"
Task T010: "Empty state test — no data"
Task T011: "Empty state test — one data point"
Task T012: "DailySnapshotDao range query test"

# Layout + manifest in parallel:
Task T013: "Create activity_weight_progress.xml layout"
Task T014: "Register WeightProgressActivity in AndroidManifest.xml"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup (add MPAndroidChart)
2. Complete Phase 2: Foundational (add range query to FoodEntryDao)
3. Complete Phase 3: User Story 1 (weight chart)
4. **STOP and VALIDATE**: Tap weight chip → weight chart renders correctly
5. Deploy/demo if ready

### Incremental Delivery

1. Setup + Foundational → build compiles, range query works
2. Add US1 (Weight Trend) → test independently → deploy (MVP!)
3. Add US2 (Nutrition Trends) → test independently → deploy
4. Add US3 (Date Range validation) → verify edge cases → deploy
5. Each story adds value without breaking previous stories

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to user story for traceability
- TDD mandatory: write tests first, verify they fail, then implement
- Commit after each task or logical group
- MPAndroidChart requires JitPack — verify internet access during setup
