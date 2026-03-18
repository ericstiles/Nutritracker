# Tasks: Date Navigation

**Input**: Design documents from `/specs/003-date-navigation/`
**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md

**Tests**: Not explicitly requested — this is a UI-only feature. Manual verification via acceptance scenarios.

**Organization**: Tasks grouped by user story for independent implementation and testing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

---

## Phase 1: Setup

**Purpose**: Add icon resources needed for arrow buttons.

- [ ] T001 [P] Add `ic_chevron_left` Material vector drawable to `app/src/main/res/drawable/ic_chevron_left.xml` (24dp, match existing icon style)
- [ ] T002 [P] Add `ic_chevron_right` Material vector drawable to `app/src/main/res/drawable/ic_chevron_right.xml` (24dp, match existing icon style)

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Restructure the date selector row in the layout to accommodate new controls.

**⚠️ CRITICAL**: Layout must be updated before any click handlers make sense.

- [ ] T003 Restructure the date selector `LinearLayout` in `app/src/main/res/layout/activity_dashboard.xml` — new layout left to right: back arrow `ImageButton` (48dp), date `TextView` (weight=1), forward arrow `ImageButton` (48dp), calendar `ImageButton` (existing), Today `MaterialButton` (text button style)

**Checkpoint**: Layout shows all 5 controls (back arrow, date, forward arrow, calendar, Today) — none functional yet.

---

## Phase 3: User Story 1 - Navigate One Day Back or Forward (Priority: P1) 🎯 MVP

**Goal**: Tapping back/forward arrows changes the selected date by one day and refreshes the dashboard.

**Independent Test**: Tap back arrow → date decrements by 1 day and data refreshes. Tap forward arrow → date increments by 1 day and data refreshes.

### Implementation for User Story 1

- [ ] T004 [US1] Add back arrow click handler in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` — call `selectedDate.add(Calendar.DAY_OF_MONTH, -1)`, then `updateDateDisplay()` and `loadDailyTotals()`
- [ ] T005 [US1] Add forward arrow click handler in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` — call `selectedDate.add(Calendar.DAY_OF_MONTH, 1)`, then `updateDateDisplay()` and `loadDailyTotals()`
- [ ] T006 [US1] Verify rapid taps handle correctly — ensure each tap results in exactly one day change by cancelling any in-flight data fetch before starting a new one in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`

**Checkpoint**: Arrow navigation works. MVP is deliverable — users can browse day by day.

---

## Phase 4: User Story 2 - Reset to Today (Priority: P2)

**Goal**: Tapping the Today button resets the selected date to the current date.

**Independent Test**: Navigate to a past date, tap Today, verify date resets to current date and dashboard refreshes.

### Implementation for User Story 2

- [ ] T007 [US2] Add Today button click handler in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` — set `selectedDate` to `Calendar.getInstance()`, call `updateDateDisplay()` and `loadDailyTotals()`
- [ ] T008 [US2] Add optimization: skip refresh if selected date is already today (compare `selectedDate` year + dayOfYear to current date) in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`

**Checkpoint**: Today button works. Users can navigate away and return with one tap.

---

## Phase 5: User Story 3 - Visual Layout Polish (Priority: P3)

**Goal**: All controls are visually clear, well-sized, and work on different screen sizes.

**Independent Test**: Visual inspection on multiple screen sizes — all controls visible, tappable, no overlap.

### Implementation for User Story 3

- [ ] T009 [US3] Verify all navigation controls have 48dp minimum touch targets and proper content descriptions for accessibility in `app/src/main/res/layout/activity_dashboard.xml`
- [ ] T010 [US3] Test layout on small screen (320dp width) and large screen (411dp width) — ensure no overlap or truncation in `app/src/main/res/layout/activity_dashboard.xml`

**Checkpoint**: All controls are visually polished and accessible.

---

## Phase 6: Polish & Cross-Cutting Concerns

- [ ] T011 Verify all date navigation controls (arrows, calendar picker, Today) keep `selectedDate` in sync — changing date via any control shows consistent date and data in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`
- [ ] T012 Verify date passed to other activities (Add Food, Edit Entries, Add to List) reflects the arrow/Today-navigated date in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — can start immediately
- **Foundational (Phase 2)**: Can run in parallel with Setup (different files)
- **User Story 1 (Phase 3)**: Depends on Foundational (layout must exist)
- **User Story 2 (Phase 4)**: Depends on Foundational (layout must exist) — can run in parallel with US1
- **User Story 3 (Phase 5)**: Depends on Foundational (layout must exist) — can run in parallel with US1/US2
- **Polish (Phase 6)**: Depends on US1 and US2 being complete

### User Story Dependencies

- **User Story 1 (P1)**: Can start after layout is updated — no dependencies on US2/US3
- **User Story 2 (P2)**: Can start after layout is updated — no dependencies on US1/US3
- **User Story 3 (P3)**: Can start after layout is updated — no dependencies on US1/US2

### Parallel Opportunities

- T001, T002 can run in parallel (different drawable files)
- T001/T002 and T003 can run in parallel (drawable files vs. layout file)
- US1, US2, US3 can all run in parallel after layout is ready (though US1/US2 modify same Java file — coordinate)

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup (icon drawables)
2. Complete Phase 2: Foundational (layout restructure)
3. Complete Phase 3: User Story 1 (arrow handlers)
4. **STOP and VALIDATE**: Back/forward arrows work
5. Deploy if ready

### Incremental Delivery

1. Setup + Foundational → layout ready ✓
2. Add US1 → arrow navigation works → Deploy (MVP!)
3. Add US2 → Today button works → Deploy
4. Add US3 → visual polish → Deploy
5. Polish → cross-cutting verification → Final

---

## Notes

- Total: 12 tasks (2 setup, 1 foundational, 3 US1, 2 US2, 2 US3, 2 polish)
- This is a UI-only feature — no new Java classes, models, services, or repositories
- All changes are in 2 files: `DashboardActivity.java` and `activity_dashboard.xml` (plus 2 new drawables)
- Reuses existing `selectedDate`, `updateDateDisplay()`, and `loadDailyTotals()` patterns
