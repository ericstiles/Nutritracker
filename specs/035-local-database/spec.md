# Feature Specification: Switch to Local Database

**Feature Branch**: `035-local-database`
**Created**: 2026-05-16
**Status**: Draft
**Input**: Promoted from backlog: `switch-to-a-database-for-the-app`

## Clarifications

### Session 2026-05-16

- Q: Should locally stored nutrition and workout data be encrypted at rest, or is standard app-private storage sufficient? → A: Initially answered "encrypted at rest"; superseded by Session 2026-05-17 answer below.
- Q: Where in the app should the optional Sheets export live? → A: Deferred to backlog — export to Google Sheets is out of scope for this feature.
- Q: Must the local data store support adding new fields in future app versions without data loss? → A: Yes — schema upgrades must be forward-compatible; existing data must be preserved across app updates.

### Session 2026-05-17

- Q: Which local database library should be used? → A: Plain SQLite via SQLiteOpenHelper — chosen for developer inspectability; database files readable via Android Studio Device File Explorer / adb pull.
- Q: How should data be protected at rest? → A: App-private storage only (no SQLCipher/encryption); data is protected by Android's app sandbox. No additional encryption layer. SC-006 and FR-009 updated accordingly.
- Q: What does "sheet cleanup" do after migration to local storage? → A: Sheet cleanup continues to operate against Google Sheets only (for users who have a connected Sheets account). Local DB data is never purged by this feature. FR-006 updated accordingly.
- Q: How and when is the Google Sheets import triggered, and what data is imported? → A: A manual "Import from Google Sheets" button in Settings. Only the food list (FoodListItem) is imported — food entries and workout entries are NOT migrated. User Story 2 and FR-003 through FR-007 updated accordingly.
- Q: How are duplicate food list items handled when re-importing? → A: Skip by name — if a food item with the same name already exists locally, the Sheets version is skipped and the local item is preserved. Edit functionality for local food list items is a separate backlog item.

### Session 2026-05-17 (continued)

- Q: Do AppSettings (spreadsheet ID, protein goal, fiber goal) stay in SharedPreferences or move to SQLite? → A: Stay in SharedPreferences — no migration needed; existing user settings survive the upgrade automatically. SQLite is for food entries, workout entries, and food list items only.

### Session 2026-05-17 (second continued)

- Q: Should test requirements be added to the spec, and what approach? → A: Yes — TDD mandatory. Tests are written before implementation code. Three layers required: unit tests (Robolectric), integration tests (instrumented SQLite), and Espresso UI tests. SC-002 and Technical Constraints updated.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Log Entries Without Network (Priority: P1)

A user opens the app, logs a food entry or workout, and sees it saved immediately — with no loading spinner, no network error, and no dependency on an internet connection.

**Why this priority**: The core pain point is sluggishness and unreliability caused by Google Sheets API round-trips. This story delivers the primary value of the migration: instant, offline-capable data operations.

**Independent Test**: Can be fully tested by enabling airplane mode, logging a food entry and a workout, and verifying both appear immediately in the app without error.

**Acceptance Scenarios**:

1. **Given** the device has no internet connection, **When** the user logs a food entry, **Then** the entry is saved and visible in the app without an error or loading delay.
2. **Given** the device has no internet connection, **When** the user logs a workout, **Then** the workout is saved and visible without an error or loading delay.
3. **Given** the app is opened cold with no network, **When** the user views the Dashboard, **Then** all previously logged data for the selected date is displayed correctly.
4. **Given** a user logs multiple entries rapidly, **When** each entry is saved, **Then** each appears in under one second with no visible network activity.

---

### User Story 2 - Import Food List from Google Sheets via Settings (Priority: P2)

A user who has an existing food list in Google Sheets can tap "Import from Google Sheets" in Settings to populate their local food list. This is a manual, on-demand action — not automatic.

**Why this priority**: Existing users have curated food lists in Sheets; re-entering them manually would be a significant friction point. Food entries and workout entries are NOT imported — users start fresh for logging history.

**Independent Test**: Can be fully tested by a user with an existing "List" tab in Google Sheets who taps the import button in Settings and verifies their food items appear in the local food list.

**Acceptance Scenarios**:

1. **Given** the user is on the Settings screen, **When** they tap "Import from Google Sheets", **Then** the app connects to their Google Sheets account and reads the food list ("List" tab).
2. **Given** the import completes successfully, **When** the user navigates to the food list, **Then** all items from the "List" tab are present in the local food list.
3. **Given** a network error occurs during import, **When** the error is detected, **Then** a clear error message is shown and the user can retry.
4. **Given** the user has no Google Sheets account connected, **When** they tap the import button, **Then** the app prompts them to sign in with Google before proceeding.

---

### User Story 3 - All Existing Features Work Unchanged (Priority: P1)

A user who upgrades the app experiences no change in any feature — logging food, logging workouts, viewing weekly totals, managing the food list, navigating dates, and all other screens work identically to before.

**Why this priority**: This is a zero-regression requirement. A migration that breaks existing features is worse than no migration.

**Independent Test**: Can be fully tested by running the complete existing feature set against the new local store and verifying all behaviors match.

**Acceptance Scenarios**:

1. **Given** the app is running with local storage, **When** the user logs a food entry with all nutrition fields, **Then** all fields are saved and displayed correctly.
2. **Given** the app is running with local storage, **When** the user navigates between dates, **Then** each date shows its own correct data.
3. **Given** the app is running with local storage, **When** the user adds a food item to the food list, **Then** the new item is reflected immediately.
4. **Given** the app is running with local storage, **When** the user runs a sheet cleanup operation, **Then** old entries are removed according to the configured retention period.

---

### Edge Cases

- What happens if the user has no Google Sheets food list? The import completes with zero items; the local food list remains empty (or unchanged if items already exist).
- What if a food item already exists in the local list when re-importing? Duplicate food list items (matched by name) are skipped; existing local items are not overwritten.
- What if the local store becomes corrupted? The app should detect this on launch and offer to reset; the food list can be re-imported from Sheets at any time.
- What happens to Google Sign-In? Google Sign-In is no longer required for normal app use. It may be retained as an optional feature for future export to Sheets (deferred to backlog). Users who do not sign in can use the app fully.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The app MUST store all food entries, workout entries, and food list items in a local SQLite database. App settings (spreadsheet ID, nutrient goals) MUST remain in SharedPreferences and are unaffected by this migration.
- **FR-002**: All read and write operations for data entry and display MUST complete without a network request.
- **FR-003**: The Settings screen MUST include an "Import from Google Sheets" button that triggers a manual, on-demand import of the food list.
- **FR-004**: The import flow MUST read all food list items from the user's Google Sheets ("List" tab) and write them to the local food list. Food entries and workout entries are NOT imported.
- **FR-005**: The import button MUST be available at any time (not a one-time flow); re-importing merges Sheets data into the local food list, skipping items that already exist by name.
- **FR-006**: All existing features (food logging, workout logging, date navigation, weekly totals, food list management, macro percentages, nutrient goals) MUST continue to function correctly after migration. Sheet cleanup continues to operate against Google Sheets only and is unchanged; it does not affect local DB data.
- **FR-007**: The app MUST display an error message and allow retry if the import fails due to a network error. If the user is not signed in to Google, the app MUST prompt sign-in before importing.
- **FR-008**: The local data store MUST persist across app restarts and device reboots.
- **FR-009**: All locally stored user data (food entries, workout entries, food list, settings) MUST be stored in the app's private directory (app-private storage), inaccessible to other apps via Android's sandbox. No additional encryption layer is required.
- **FR-010**: The local data store MUST support forward-compatible schema upgrades — future app versions MUST be able to add new fields or tables without erasing or corrupting existing user data.

### Key Entities

- **FoodEntry** (existing): A logged food item for a specific date and meal — name, nutrition values, serving size, date, meal category.
- **WorkoutEntry** (existing): A logged workout for a specific date — type label, value, date.
- **FoodListItem** (existing): A food item in the searchable food list — name, default nutrition values, default serving size.
- **AppSettings** (existing): User preferences — spreadsheet ID (may become obsolete), nutrient goals, retention period.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Food and workout entries are saved and visible in under 1 second from the moment the user taps Save, with no loading indicator required.
- **SC-002**: All existing features work correctly with no regressions — verified by: (a) unit tests covering each SQLite DAO/repository method (Robolectric or in-memory SQLite), (b) instrumented integration tests running against a real on-device SQLite DB, and (c) Espresso UI tests covering the critical user journeys in User Story 1 and User Story 3. All tests MUST be written before the implementation code they cover (TDD).
- **SC-003**: The food list import from Google Sheets completes in under 30 seconds on a typical connection for a list of up to 500 items.
- **SC-004**: The app functions fully (read and write) in airplane mode after initial setup. The import button requires network; all other features do not.
- **SC-005**: After a successful import, every food list item present in the Google Sheets "List" tab is present in the local food list.
- **SC-006**: Locally stored data is inaccessible to other apps via Android's app sandbox. Data is stored in app-private storage; no plaintext encryption protection against root extraction is required.

## Out of Scope

- Pushing local data back to Google Sheets (deferred; planned as separate features: push food list updates, push daily food entries, push workout entries to Sheets on demand).
- Edit or delete functionality for local food list items (tracked as a separate backlog item).
- Migration of food entries or workout entries from Google Sheets to local storage.

## Architecture Goal

Local SQLite is the **primary store** for all app data. Google Sheets becomes an **optional sync target**: after this feature ships, future work will allow the user to push food list updates, daily food entries, and workout entries back to their Sheets on demand. The Sheets API plumbing (auth, Google Sign-In, API client) is intentionally retained for this purpose.

## Assumptions

- The import is one-direction (Sheets → local) and on-demand via a Settings button. Export back to Sheets and ongoing sync are out of scope.
- Only the food list ("List" tab in Sheets) is imported. Food entries and workout entries start fresh in local storage.
- App settings (spreadsheet ID, nutrient goals) remain in SharedPreferences and carry over automatically on upgrade. The spreadsheet ID remains in use for sheet cleanup and the food list import.
- The import button requires a network connection; all other app features work fully offline.

## Technical Constraints

- **Database library**: Plain SQLite via `SQLiteOpenHelper` (Android SDK built-in). No ORM. Developer inspectability is a priority — database files MUST be accessible via Android Studio Device File Explorer and `adb pull` on a debug build.
- Schema migrations MUST be managed manually via version increments in `SQLiteOpenHelper.onUpgrade()`.

## Testing Requirements

**Approach: Test-Driven Development (mandatory)**

Tests MUST be written before the implementation code they cover. No SQLite DAO, repository, or UI flow is implemented without a failing test first.

**Three required test layers:**

1. **Unit tests** — Test each SQLite helper/DAO method in isolation using Robolectric (no emulator required). Cover: insert, read, update, delete for FoodEntry, WorkoutEntry, and FoodListItem; schema migration from version N to N+1.

2. **Integration tests** — Instrumented tests running against a real SQLite database on-device or in an Android emulator. Cover: full read/write round-trips, de-duplication logic for food list import, persistence across simulated restarts.

3. **UI/Espresso tests** — Front-end tests driving the app through the UI without network access (Sheets layer stubbed or replaced). Cover: log a food entry and verify it appears, log a workout and verify it appears, navigate between dates and verify correct data per date, trigger food list import and verify items appear in search.
