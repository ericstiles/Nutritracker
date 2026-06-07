# Feature Specification: Daily Activity Streak Counter

**Feature Branch**: `050-daily-streak`  
**Created**: 2026-06-07  
**Status**: Draft  
**Input**: User description: "In top header of app show number of days in a row adding food, weight, exercise"

## User Scenarios & Testing *(mandatory)*

### User Story 1 — View Three Independent Streaks in Dashboard Header (Priority: P1)

When a user opens the main dashboard, the header displays three consecutive-day streak counts in the format `<food> / <exercise> / <weight>`. Each count is independent — food streak counts days with food entries, exercise streak counts days with exercise entries, and weight streak counts days with weight entries. A user who logs food every day but never exercises will see a high food streak and a 0 exercise streak.

**Why this priority**: This is the core feature. Three independent streaks give the user granular feedback on which habits are consistent versus which are lagging — more actionable than a single combined count.

**Independent Test**: Log food for 3 consecutive days, exercise for 1 day, and no weight entries. The header should show `3 / 1 / 0`.

**Acceptance Scenarios**:

1. **Given** the user has logged food for 5 days, exercise for 2 days, and weight for 8 days in consecutive runs, **When** they open the dashboard, **Then** the header shows `5 / 2 / 8🔥`.
2. **Given** the user has no entries of any kind, **When** they open the dashboard, **Then** the header shows `0 / 0 / 0`.
3. **Given** the user logged food yesterday and today but no exercise or weight entries, **When** they view the header, **Then** the header shows `2 / 0 / 0`.
4. **Given** the user logged food 3 days ago and today but skipped the past 2 days, **When** they view the header, **Then** the food streak shows `1` (streak broken; only today counts).

---

### User Story 2 — Fire Indicator for Streaks Greater Than 5 (Priority: P2)

When any individual streak exceeds 5 consecutive days, a fire emoji (🔥) appears immediately after that streak's number. Streaks of 5 or fewer show no emoji. Each streak's indicator is evaluated independently.

**Why this priority**: The fire emoji provides visual celebration for sustained habits without cluttering the display for users just getting started. The threshold of 5 creates a meaningful milestone (one work week of consistency).

**Independent Test**: Set food streak to 6, exercise to 3, weight to 5. The header should show `6🔥 / 3 / 5` — only the food count has fire.

**Acceptance Scenarios**:

1. **Given** a food streak of 6, exercise streak of 3, weight streak of 5, **When** the header renders, **Then** it shows `6🔥 / 3 / 5` (only food gets fire at > 5).
2. **Given** all three streaks are exactly 5, **When** the header renders, **Then** it shows `5 / 5 / 5` (no fire — threshold is strictly greater than 5).
3. **Given** all three streaks exceed 5 (e.g., 10, 7, 9), **When** the header renders, **Then** it shows `10🔥 / 7🔥 / 9🔥`.
4. **Given** a streak transitions from 5 to 6 after a new log, **When** the user returns to the dashboard, **Then** the fire emoji appears next to that streak for the first time.

---

### Edge Cases

- What if a streak count is 0? → Shows `0` with no fire, no special formatting.
- What if the user deletes the only entry for a day? → That day no longer counts; streak recalculates on next dashboard load.
- What defines "today"? → Device local date at the time the dashboard loads.
- What is the maximum streak displayable? → No cap; display the true count (e.g., `365🔥`).
- What if the user hasn't logged food today but logged it yesterday? → The food streak from yesterday is preserved until tomorrow passes without a log (grace period: one day).
- What if entries exist only for future dates (clock skew)? → Only past and present dates count; future-dated entries are excluded from all three streak calculations.
- Are the three streaks calculated independently? → Yes. Logging food does not affect the exercise or weight streak, and vice versa.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The main dashboard header MUST display three independent streak counts in the format `<food> / <exercise> / <weight>`.
- **FR-002**: The food streak MUST count consecutive calendar days on which at least one food entry was recorded.
- **FR-003**: The exercise streak MUST count consecutive calendar days on which at least one exercise (workout) entry was recorded.
- **FR-004**: The weight streak MUST count consecutive calendar days on which at least one weight entry was recorded.
- **FR-005**: Each streak MUST use the same grace period rule: if no entry of that type exists for today, the streak from yesterday is preserved until tomorrow passes without a log.
- **FR-006**: A fire emoji (🔥) MUST appear immediately after a streak number when that streak is strictly greater than 5. Streaks of 5 or fewer MUST NOT show the fire emoji.
- **FR-007**: Each streak's fire indicator is evaluated independently — one streak showing fire does not affect the others.
- **FR-008**: All three streak values MUST refresh each time the user opens or returns to the main dashboard screen.
- **FR-009**: If a streak is 0, it MUST display as `0` (no fire, no blank, no error).
- **FR-010**: Deleting an entry that was the only activity of its type for a given day MUST cause that streak to recalculate on the next dashboard load.
- **FR-011**: The three-streak display MUST be visible in the dashboard header without scrolling.
- **FR-012**: The streak display appears on the main dashboard screen only — not on food detail, settings, weight entry, or other screens.

### Key Entities

- **Food Streak**: The count of consecutive calendar days ending on today or yesterday on which at least one food entry exists.
- **Exercise Streak**: The count of consecutive calendar days ending on today or yesterday on which at least one exercise (workout) entry exists.
- **Weight Streak**: The count of consecutive calendar days ending on today or yesterday on which at least one weight entry exists.
- **Fire Threshold**: A streak count must exceed 5 (i.e., be 6 or more) for the fire emoji to appear. Evaluated independently per streak type.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: The three-streak display is visible in the dashboard header within 1 second of the dashboard loading, with no additional navigation required.
- **SC-002**: Each streak count is accurate — it correctly reflects all entries added or deleted since the previous dashboard load.
- **SC-003**: A user who logs food every day for 6 consecutive days sees `6🔥` in the food position on the 6th day.
- **SC-004**: A user who logs exercise for 5 days sees `5` (no fire) in the exercise position; on the 6th consecutive day it becomes `6🔥`.
- **SC-005**: Deleting the last food entry for a given day causes the food streak to update to the correct lower value on the next dashboard load, without affecting the exercise or weight streaks.

## Clarifications

### Session 2026-06-07

- Q: Where should the streak appear — main dashboard only, or all screens via shared title bar? → A: Main dashboard screen only; the streak appears in the dashboard header, not on food detail, settings, or other screens.
- Q: How should the streak be displayed visually? → A: Three independent streaks in format `<food> / <exercise> / <weight>`. Fire emoji (🔥) appears after each number that is strictly greater than 5.

## Assumptions

- "Today" is the device's local calendar date — no server time synchronization is required.
- The existing local storage tables (food entries, workout entries, weight/daily snapshot entries) are the authoritative data source; no network call is needed.
- Dates in existing entry records use a consistent format (e.g., `YYYY-MM-DD`); the streak logic uses that same format.
- The streak check is unbounded — it looks back through all historical data to find the current run, not just a fixed recent window.
- The grace period is one day per streak type: if no entry of a given type exists for today, that streak from yesterday is preserved until tomorrow passes without a log.
- The fire threshold of strictly greater than 5 (i.e., ≥ 6) was explicitly specified by the user.
