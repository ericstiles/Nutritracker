# Feature Specification: Push/Pull Workout Data with Google Sheets

**Feature Branch**: `055-workout-sheets-sync`
**Created**: 2026-06-09
**Status**: Draft
**Input**: User description: "Push Pull exercises to google sheets"

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Push Local Workout Entries to Google Sheets (Priority: P1)

The user has logged workouts in the app over several sessions. They want those entries reflected in their Google Sheets spreadsheet so the data is visible alongside their nutrition data for tracking and analysis.

When the user taps a "Sync to Sheets" action, the app uploads all locally-stored workout entries that have not yet been synced to the configured Google Sheets spreadsheet — writing each entry (date, workout type, value, time) to the Workouts tab.

**Why this priority**: This is the core value: getting workout data out of local storage and into Sheets where the user can see it. Without push, pull has nothing to work with. Push alone is a complete, useful feature.

**Independent Test**: Tap "Sync to Sheets". Open Google Sheets and verify the Workouts tab contains rows for every workout logged in the app — including entries from past sessions.

**Acceptance Scenarios**:

1. **Given** the user has 10 workout entries in the app (never synced), **When** they tap "Sync to Sheets", **Then** all 10 entries appear as rows in the Workouts tab of the spreadsheet.
2. **Given** the user has already synced and then logs 3 more workouts, **When** they tap "Sync to Sheets" again, **Then** only the 3 new entries are added — no duplicates of previously synced entries.
3. **Given** the network is unavailable when the user taps "Sync to Sheets", **Then** the app displays an error message and no partial data is written; the entries remain available to sync later.
4. **Given** the Sheets spreadsheet has no Workouts tab, **When** the user syncs, **Then** the app creates the Workouts tab automatically before writing entries.

---

### User Story 2 — Pull Workout Entries from Google Sheets (Priority: P2)

The user has workout entries recorded directly in the Google Sheets Workouts tab (e.g., manually entered, or from a previous device). They want those entries imported into the app so the local data is complete.

When the user triggers a pull action, the app reads all rows from the Workouts tab and imports any entries not already present in local storage.

**Why this priority**: Pull enables continuity when switching devices or restoring data from Sheets. Useful but secondary — most users will accumulate data in the app first and push it out.

**Independent Test**: Add a workout row directly to the Workouts tab in Google Sheets. Trigger pull in the app. Verify that workout now appears in the app's workout history.

**Acceptance Scenarios**:

1. **Given** the Workouts tab in Sheets has 5 rows the app doesn't have locally, **When** the user triggers pull, **Then** those 5 entries are added to the app's local workout history.
2. **Given** the Workouts tab has rows the app already has locally, **When** the user pulls, **Then** no duplicates are created — existing entries are not overwritten or duplicated.
3. **Given** the Workouts tab is empty or doesn't exist, **When** the user triggers pull, **Then** no error is shown; the app simply reports that there is nothing to import.

---

### Edge Cases

- What if sync is triggered while a previous sync is still running? → The second sync is blocked with a "sync in progress" message — no concurrent writes.
- What if a Sheets row has an unrecognized workout type? → The row is imported as-is using the raw workout type string; the app does not reject unknown types.
- What if Google authentication has expired? → The app prompts the user to re-authenticate before syncing, identical to the existing auth flow used for food data sync.
- What if the spreadsheet ID is not configured? → The app shows the same "Configure spreadsheet ID" prompt used elsewhere in the app.
- What if a workout entry was deleted locally after being pushed? → The pushed row remains in Sheets; the app does not delete remote rows.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The app MUST allow the user to push all unsynced local workout entries to the Workouts tab of the configured Google Sheets spreadsheet.
- **FR-002**: Push MUST be idempotent — re-running push on already-synced entries MUST NOT create duplicate rows in Sheets.
- **FR-003**: The app MUST allow the user to pull workout entries from the Workouts tab into local storage.
- **FR-004**: Pull MUST be idempotent — entries already present locally MUST NOT be duplicated.
- **FR-005**: Each synced workout entry MUST include: date, workout type, value/count, and time-of-day (if available).
- **FR-006**: If the Workouts tab does not exist in the spreadsheet, a push operation MUST create it automatically.
- **FR-007**: Sync operations (push and pull) MUST run on a background thread — the app MUST remain responsive during sync.
- **FR-008**: Sync results MUST be reported via toast, matching the existing meal sync pattern: "Pushed to Sheets" / "Pulled from Sheets" on success (short toast); "Push failed: [error]" / "Pull failed: [error]" on failure (long toast). No spinner or progress dialog is shown.
- **FR-009**: The sync entry point MUST be a dedicated "Sync Workouts" button visible on the Dashboard screen — no navigation required to reach it.

### Key Entities

- **WorkoutEntry**: A single workout logged by the user — date, workout type (e.g., Burpees, Run), quantity/value, and time saved. This is the unit of data moved in both push and pull directions.
- **WorkoutsTab**: The "Workouts" sheet tab in the user's Google Sheets spreadsheet. Columns correspond to WorkoutEntry fields. This tab is created automatically if absent on push.
- **SyncStatus**: Tracks which local entries have been pushed to Sheets, to prevent duplicate uploads on subsequent sync operations.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user with 30 locally-stored workout entries can push all of them to Google Sheets in under 30 seconds on a standard mobile connection.
- **SC-002**: After pushing and then adding 5 more workouts, a second push adds exactly 5 new rows — zero duplicates, zero re-uploads of already-synced entries.
- **SC-003**: A user can pull entries from Sheets to a freshly-installed app and see their full workout history restored — 100% of rows imported without manual intervention.
- **SC-004**: Sync operations do not block or visibly freeze the app UI — the app remains scrollable and navigable while sync runs in the background. No modal dialog or spinner is required; a toast confirms the outcome on completion.

## Clarifications

### Session 2026-06-09

- Q: Where should the sync trigger button/action live in the app? → A: Dashboard screen — a dedicated "Sync Workouts" button visible directly on the main screen.
- Q: What feedback does the user see during and after sync? → A: Toast-only, matching the existing meal push/pull pattern — "Pushed to Sheets" / "Pulled from Sheets" on success (short); "Push failed: [error]" / "Pull failed: [error]" on failure (long).

## Assumptions

- The app already has Google authentication (sign-in and credential management) in place from the existing Sheets integration for food data. Workout sync reuses the same auth flow.
- The spreadsheet already contains (or will receive) a tab named "Workouts". Column order: Date, Workout Type, Value, Time — matching the existing format written by the in-app workout logger.
- "Push Pull" refers to bidirectional sync direction (push = local → Sheets, pull = Sheets → local), not to push/pull as exercise categories.
- Sync is user-initiated (explicit button tap), not automatic. Background or scheduled sync is out of scope.
- Deduplication on push uses the combination of (date + workout type + value + saved_at timestamp) as a composite key to identify already-synced entries. The exact deduplication key is a planning-phase decision.
