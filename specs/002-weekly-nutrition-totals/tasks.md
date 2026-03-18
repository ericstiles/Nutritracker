# Tasks: Daily & Weekly Nutrition Totals

**Input**: Design documents from `/specs/002-weekly-nutrition-totals/`
**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, contracts/

**Tests**: Included — constitution requires TDD (Red-Green-Refactor cycle).

**Organization**: Tasks grouped by user story for independent implementation and testing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

---

## Phase 1: Setup

**Purpose**: Create new model and service files needed by this feature.

- [ ] T001 [P] Create `WeeklySummary` model with fields: totalCalories, totalFatCalories, totalProtein, totalFiber, daysWithData, startDate, endDate. Include `zero()` factory method and average getter methods (return 0 if daysWithData is 0) in `app/src/main/java/com/nutritrack/app/model/WeeklySummary.java`
- [ ] T002 [P] Add `getWeeklyTotals(String endDate)` method signature returning `List<DailyTotals>` to `app/src/main/java/com/nutritrack/app/repository/EntryRepository.java` interface

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Implement the repository method for batch-fetching multiple daily tabs and the aggregation service.

**⚠️ CRITICAL**: All user stories depend on the batch fetch and aggregation logic.

### Tests

- [ ] T003 [P] Write failing test: `WeeklyTotalsService.aggregate()` with 7 `DailyTotals` inputs returns correct sums and daysWithData=7 in `app/src/test/java/com/nutritrack/app/service/WeeklyTotalsServiceTest.java`
- [ ] T004 [P] Write failing test: `WeeklyTotalsService.aggregate()` with 4 inputs returns correct sums and daysWithData=4 in `app/src/test/java/com/nutritrack/app/service/WeeklyTotalsServiceTest.java`
- [ ] T005 [P] Write failing test: `WeeklyTotalsService.aggregate()` with empty list returns `WeeklySummary.zero()` in `app/src/test/java/com/nutritrack/app/service/WeeklyTotalsServiceTest.java`
- [ ] T006 [P] Write failing test: `WeeklySummary` average methods return correct values (total/daysWithData) and return 0 when daysWithData is 0 in `app/src/test/java/com/nutritrack/app/service/WeeklyTotalsServiceTest.java`

### Implementation

- [ ] T007 Create `WeeklyTotalsService` with `aggregate(List<DailyTotals> dailyTotals, String startDate, String endDate)` method that sums all metrics, counts non-zero days, and returns a `WeeklySummary` in `app/src/main/java/com/nutritrack/app/service/WeeklyTotalsService.java`
- [ ] T008 Verify all tests from T003-T006 pass
- [ ] T009 Implement `getWeeklyTotals(String endDate)` in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` — list all tabs via `spreadsheets().get()`, filter to matching date tabs for the 7-day window, use `batchGet` to fetch `E3:N3` from all matching tabs in a single API call, parse results into `List<DailyTotals>`

**Checkpoint**: `WeeklyTotalsService` and repository batch fetch are tested and working. UI work can begin.

---

## Phase 3: User Story 1 - View Weekly Nutrition Summary (Priority: P1) 🎯 MVP

**Goal**: Users can toggle to a weekly view showing summed nutrition totals for the 7-day window.

**Independent Test**: Select a date with 7 days of data, toggle to Weekly, verify totals match sum of those 7 daily tabs.

### Implementation for User Story 1

- [ ] T010 [US1] Add `MaterialButtonToggleGroup` with "Daily" and "Weekly" `MaterialButton` children above the totals section in `app/src/main/res/layout/activity_dashboard.xml`
- [ ] T011 [US1] Add toggle listener in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` — when "Weekly" is selected, call `loadWeeklyTotals()` method; when "Daily" is selected, call existing `loadDailyTotals()`
- [ ] T012 [US1] Implement `loadWeeklyTotals()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` — fetch `List<DailyTotals>` via repository, aggregate via `WeeklyTotalsService`, display summed values in the existing totals text views
- [ ] T013 [US1] Add loading indicator while weekly data is being fetched (show progress, hide totals) in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`
- [ ] T014 [US1] Ensure switching back to "Daily" view restores daily totals for the selected date and retains the selected date in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`

**Checkpoint**: Weekly toggle works. Users can see 7-day summed totals. MVP is deliverable.

---

## Phase 4: User Story 2 - Weekly View Follows Selected Date (Priority: P2)

**Goal**: Changing the selected date while in weekly view updates the 7-day window accordingly.

**Independent Test**: Switch to Weekly, change date to March 10, verify totals cover March 4-10.

### Implementation for User Story 2

- [ ] T015 [US2] Update date change handler in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` — when date changes via calendar picker, check if weekly view is active; if so, call `loadWeeklyTotals()` instead of `loadDailyTotals()`
- [ ] T016 [US2] Persist toggle state (daily/weekly) across date changes within the same session — store as instance variable in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`

**Checkpoint**: Weekly view is date-aware. Changing dates refreshes the weekly window.

---

## Phase 5: User Story 3 - Daily Average in Weekly View (Priority: P3)

**Goal**: Display daily averages alongside weekly totals (total / days with data).

**Independent Test**: View weekly summary with 5 days of data, verify averages equal totals / 5 (not totals / 7).

### Implementation for User Story 3

- [ ] T017 [US3] Update weekly display in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` to show both total and daily average for each metric (e.g., "Total: 14000 cal / Avg: 2800 cal/day") when in weekly view
- [ ] T018 [US3] Update layout in `app/src/main/res/layout/activity_dashboard.xml` to accommodate average values below or beside the totals (adjust text views or add new ones as needed)
- [ ] T019 [US3] Display "X days with data" indicator in the weekly view so users understand the average divisor in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`

**Checkpoint**: Weekly view shows both totals and averages with days-with-data context.

---

## Phase 6: Polish & Cross-Cutting Concerns

- [ ] T020 Handle network errors during weekly data fetch — show error message with retry option, preserve last loaded view in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`
- [ ] T021 Verify weekly view handles edge case: no daily tabs exist for any of the 7 days — shows all zeros via `WeeklySummary.zero()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`
- [ ] T022 Verify toggle defaults to "Daily" on fresh app launch in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — can start immediately
- **Foundational (Phase 2)**: Depends on Setup (model + interface must exist)
- **User Story 1 (Phase 3)**: Depends on Foundational (service + repository must work)
- **User Story 2 (Phase 4)**: Depends on US1 (toggle must exist to test date-relative behavior)
- **User Story 3 (Phase 5)**: Depends on US1 (weekly view must exist to add averages)
- **Polish (Phase 6)**: Depends on all user stories being complete

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Foundational — no dependencies on US2/US3
- **User Story 2 (P2)**: Depends on US1 (needs the toggle and weekly loading mechanism)
- **User Story 3 (P3)**: Depends on US1 (needs the weekly view to add averages to)

### Within Each User Story

- Tests written and FAIL before implementation (T003-T006 before T007)
- Model before service, service before UI
- Repository implementation after service tests pass

### Parallel Opportunities

- T001, T002 can run in parallel (different files)
- T003, T004, T005, T006 can all run in parallel (different test methods)
- T010 (layout) and T007 (service) can run in parallel (different files)

---

## Parallel Example: Foundational Tests

```bash
# Write all failing tests in parallel:
Task: "T003 - Test aggregation with 7 days"
Task: "T004 - Test aggregation with 4 days"
Task: "T005 - Test aggregation with empty list"
Task: "T006 - Test average methods"
```

## Parallel Example: Setup

```bash
# Create model and interface in parallel:
Task: "T001 - Create WeeklySummary model"
Task: "T002 - Add getWeeklyTotals to EntryRepository"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup (model + interface)
2. Complete Phase 2: Foundational (service + repository + tests)
3. Complete Phase 3: User Story 1 (toggle + weekly display)
4. **STOP and VALIDATE**: Toggle works, weekly totals are accurate
5. Deploy if ready — date-relative and averages follow

### Incremental Delivery

1. Setup + Foundational → aggregation logic tested ✓
2. Add US1 → weekly toggle works → Deploy (MVP!)
3. Add US2 → date-relative weekly view → Deploy
4. Add US3 → averages displayed → Deploy
5. Polish → error handling + edge cases → Final

---

## Notes

- Total: 22 tasks (2 setup, 7 foundational, 5 US1, 2 US2, 3 US3, 3 polish)
- US2 and US3 depend on US1 (cannot be parallelized across stories)
- Key performance consideration: `batchGet` fetches all 7 tabs in one API call
- Toggle defaults to Daily — weekly is opt-in
