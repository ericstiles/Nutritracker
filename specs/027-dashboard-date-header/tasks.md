# Tasks: Dashboard Date Header

**Branch**: `027-dashboard-date-header`
**Input**: Design documents from `/specs/027-dashboard-date-header/`
**Spec**: [spec.md](spec.md) | **Plan**: [plan.md](plan.md)

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to
- Paths are relative to repo root

---

## Phase 1: Setup

**Purpose**: Confirm imports and baseline state before TDD begins

- [x] T001 Verify `java.text.SimpleDateFormat` and `java.util.Locale` are available in the build — no new dependencies needed (Java stdlib)

---

## Phase 2: User Story 1 — Header Shows the Selected Date (Priority: P1) 🎯 MVP

**Goal**: The ActionBar title in the dashboard dynamically shows the selected date (e.g., "Apr 18") and updates on every date change.

**Independent Test**: Open the app on the emulator, navigate to a past date using the back arrow, and verify the app bar title changes from "Today's Nutrition" to the selected date. Return to today via the "Today" button and verify the title shows today's date.

### Tests for User Story 1 ⚠️ Write and run FIRST — must FAIL before implementation

- [x] T002 [US1] Create `DashboardActivityTest.java` at `app/src/test/java/com/nutritrack/app/ui/DashboardActivityTest.java` with a test `actionBarTitleShowsFormattedDate` — set `selectedYear=2026`, `selectedMonth=4`, `selectedDay=18`, call `updateDateDisplay()`, assert `getSupportActionBar().getTitle()` equals `"Apr 18"`
- [x] T003 [US1] Run `./gradlew test` and confirm T002 fails (RED) — title is still "Today's Nutrition" or null

### Implementation for User Story 1

- [x] T004 [US1] Add imports `java.text.SimpleDateFormat` and `java.util.Locale` to `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` (if not already present)
- [x] T005 [US1] Modify `updateDateDisplay()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: build a `Calendar` from `selectedYear`, `selectedMonth - 1`, `selectedDay`; format with `new SimpleDateFormat("MMM d", Locale.getDefault())`; call `getSupportActionBar().setTitle(title)` with null guard
- [x] T006 [US1] Run `./gradlew test` and confirm all tests pass (GREEN)

**Checkpoint**: User Story 1 complete — ActionBar title reflects selected date on all navigation paths

---

## Phase 3: Polish & Verification

**Purpose**: Manual verification and edge case confirmation

- [x] T007 Deploy to emulator (`ANDROID_SERIAL=emulator-5554 ./gradlew installDebug`) and launch the dashboard
- [ ] T008 Verify title updates when navigating backward with the back arrow
- [ ] T009 Verify title updates when navigating forward with the forward arrow
- [ ] T010 Verify title updates when selecting a date from the calendar picker
- [ ] T011 Verify title resets to today's date when the "Today" button is pressed
- [ ] T012 Verify weekly view does not show a misleading single date in the title

---

## Dependencies & Execution Order

- **Phase 1**: Start immediately — no dependencies
- **Phase 2 (tests)**: After Phase 1 — T002/T003 must complete and FAIL before T004
- **Phase 2 (impl)**: T004 → T005 → T006 (sequential)
- **Phase 3**: After T006 passes (all tests GREEN)

---

## Implementation Strategy

### MVP (Single Story)

1. Phase 1: Confirm imports — 2 minutes
2. T002–T003: Write test, run RED — 10 minutes
3. T004–T006: Implement, run GREEN — 10 minutes
4. T007–T012: Manual deploy and verify — 5 minutes

Total estimated effort: ~30 minutes

---

## Notes

- `updateDateDisplay()` is called in all 5 date-change paths already — no new call sites needed
- `getSupportActionBar()` already used in sibling activities — same pattern applies
- Weekly view: no active change needed; the static manifest label will no longer apply once title is set dynamically, so ensure a neutral label is set when `isWeeklyView == true` (add to T005 if needed)
