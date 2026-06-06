# Feature Specification: Google Sheets Sync (Push & Pull)

**Feature Branch**: `047-sheets-sync`  
**Created**: 2026-06-06  
**Status**: Draft  
**Input**: User description: "Two buttons on the daily meal view to push/pull Google Sheets sync"

## Clarifications

### Session 2026-06-06

- Q: What column format should Push use when writing entries to the Google Sheets tab? → A: Reuse the existing SheetsEntryRepository column format exactly — same columns and order as the prior entry-writing path.
- Q: Where on the daily dashboard should the Push/Pull button row appear? → A: Below the meal chips and totals section, near the bottom of the daily view.

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Push Today's Meals to Google Sheets (Priority: P1)

A user who has finished logging their meals for the day taps a "Push" button on the daily dashboard. The app writes all of that day's food entries to the corresponding Google Sheets tab, replacing any existing data for that date. The user can then view or share their logged meals in the spreadsheet.

**Why this priority**: Push is the primary value — it lets users back up or share a completed day's log. Pull is the inverse operation and builds on the same infrastructure, so Push ships first.

**Independent Test**: With meals logged for today and a connected Google account, tap Push. Open the Google Sheet and confirm the tab for today's date exists with the correct entries. If the tab previously existed with different data, confirm it was replaced.

**Acceptance Scenarios**:

1. **Given** the user has food entries for today and is signed in, **When** they tap the Push button, **Then** a Google Sheets tab for today's date is created (or replaced) containing all of today's entries in the standard format.
2. **Given** a Sheets tab for today already exists with different data, **When** the user taps Push, **Then** the existing tab is deleted and a new one is created with the current local entries.
3. **Given** the user taps Push, **When** the operation is in progress, **Then** a loading indicator is visible and the button is disabled.
4. **Given** the push fails (e.g., network error), **When** the operation completes, **Then** an error message is shown and local data is unchanged.

---

### User Story 2 — Pull Today's Meals from Google Sheets (Priority: P2)

A user who edited entries directly in the spreadsheet (or wants to restore a previous day) taps a "Pull" button on the daily dashboard. The app downloads all entries from the Google Sheets tab for the current date and replaces all local entries for that day.

**Why this priority**: Pull requires the same Sheets connection as Push but is the less common flow. It ships after Push is confirmed working.

**Independent Test**: With a Google Sheets tab containing entries for today's date, tap Pull. Confirm the app's local entries for today are replaced by the sheet's data — including entries that were not previously in the app.

**Acceptance Scenarios**:

1. **Given** a Google Sheets tab exists for today's date, **When** the user taps Pull, **Then** all local entries for today are deleted and replaced with the entries from the sheet.
2. **Given** the user taps Pull for a date with no Sheets tab, **When** the operation completes, **Then** a "No data found for this date" message is shown and local entries are not modified.
3. **Given** the user taps Pull, **When** the operation is in progress, **Then** a loading indicator is visible and the button is disabled.
4. **Given** the pull fails (e.g., network error or auth error), **When** the operation completes, **Then** an error message is shown and local entries are unchanged.

---

### Edge Cases

- What happens if the user is not signed in when they tap Push or Pull? The app must prompt sign-in or show a clear error before attempting any Sheets operation.
- What happens if Push is tapped when there are no entries for today? The tab is created empty (replacing any existing tab) — consistent behavior, no silent failure.
- What happens if Pull is tapped and the Sheets tab has entries whose food names the local food list does not recognize? Entries are still imported as-is using the existing soft-reference pattern.
- What happens if the user is viewing a past date and taps Push or Pull? The operation applies to the currently displayed date, not today.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The daily dashboard MUST display two side-by-side buttons ("Push" and "Pull") on the same row as two equal-width columns, positioned below the meal chips and nutrition totals section at the bottom of the daily view.
- **FR-002**: The Push button MUST write all food entries for the currently displayed date to the corresponding Google Sheets tab using the existing tab-naming convention (e.g., `3/12` for March 12) and the exact column format used by the prior `SheetsEntryRepository` write path.
- **FR-003**: If the Google Sheets tab for the target date already exists, it MUST be deleted and recreated before writing — not appended to.
- **FR-004**: The Pull button MUST read all food entries from the Google Sheets tab for the currently displayed date and replace all local entries for that date.
- **FR-005**: Pull MUST operate on the complete day — it is not filtered by meal category.
- **FR-006**: Pulled data MUST overwrite all existing local entries for that date — the operation is a full replace, not a merge.
- **FR-007**: If no Sheets tab exists for the requested date during a Pull, the app MUST display a clear message and leave local entries unchanged.
- **FR-008**: Both buttons MUST show a loading/progress indicator while the operation is running and be disabled to prevent duplicate requests.
- **FR-009**: Both operations MUST handle authentication failures gracefully — either by redirecting to sign-in or showing an actionable error message.
- **FR-010**: Both operations MUST handle network errors and show a human-readable error message without modifying local data.

### Key Entities

- **FoodEntry**: Existing entity; the unit of data exchanged between local SQLite and Google Sheets.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can push a full day's meals to Google Sheets in under 10 seconds on a standard connection, with no manual steps beyond tapping the button.
- **SC-002**: A user can pull a full day's meals from Google Sheets in under 10 seconds, with local entries reflecting the sheet's data immediately after the operation completes.
- **SC-003**: Push and Pull buttons are visible without scrolling on the daily dashboard view on a standard phone screen.
- **SC-004**: A failed push or pull never partially modifies local data — the operation either fully completes or leaves data unchanged.

## Assumptions

- The Google Sheets tab-naming convention (`M/D` without leading zeros) and column layout are identical to those used by the existing food entry write path.
- Google account authentication infrastructure (`GoogleAccountCredential`, `SheetsEntryRepository`) already exists and will be reused.
- The "currently displayed date" is the date the user is viewing in the dashboard — Push and Pull always operate on that date.
- Scope is limited to food entries only — workout entries and daily snapshots are not included in this sync.
