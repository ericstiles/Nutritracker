# Feature Specification: Architectural Improvements

> **Status:** Backlog
> **Created:** 2026-04-15
> **Priority:** medium

# Feature Specification: Architectural Improvements

**Feature Branch**: `019-architectural-improvements`
**Created**: 2026-03-25
**Status**: Backlog
**Input**: Architectural review of the NutriTrack codebase identifying critical structural risks and maintainability debt.

---

## Overview

This spec captures six prioritized architectural improvements identified during a full codebase review. They are independent enough to be implemented incrementally but share a common goal: eliminate global mutable state, enforce clean layer boundaries, and reduce duplicated boilerplate.

---

## Priority 1 — Eliminate Global Static State (CRITICAL)

### Problem
`MainActivity.sharedCredential` and `DashboardActivity.selectedTabName` are shared across all Activities via static fields. On Android process death, these reset to `null` causing crashes. The credential is also written on the main thread and read on background threads with no synchronization.

### Acceptance Scenarios

1. **Given** the app process is killed and recreated by Android, **When** the user returns to any Activity, **Then** the app recovers gracefully (re-auth if needed) rather than crashing.
2. **Given** any Activity needs the Google credential, **When** it is retrieved, **Then** it is obtained from a `SessionManager` singleton or `Application` subclass — not from `MainActivity.sharedCredential`.
3. **Given** any Activity needs the selected date, **When** it is retrieved, **Then** it is passed via Intent extras — not from `DashboardActivity.selectedTabName`.

### Implementation Notes
- Create `SessionManager` (singleton or `Application` field) to hold the authenticated `GoogleAccountCredential`.
- Remove `static` from `MainActivity.sharedCredential` and `DashboardActivity.selectedTabName`.
- Audit all Activities for static field access and replace with Intent extras or `SessionManager`.

---

## Priority 2 — Extract Settings from UI Layer (HIGH)

### Problem
Repository-layer classes (`SheetsEntryRepository`, `SheetsFoodRepository`) import and call `SettingsActivity.getSpreadsheetId(context)`. A UI class should never be a dependency of the data layer — this inverts the dependency direction and makes repositories untestable without a real UI context.

### Acceptance Scenarios

1. **Given** a repository needs the spreadsheet ID or nutrition goals, **When** it accesses them, **Then** it calls `AppPreferences.getSpreadsheetId(context)` — not `SettingsActivity`.
2. **Given** `SettingsActivity` saves a setting, **When** it does so, **Then** it delegates to `AppPreferences` rather than writing to `SharedPreferences` directly.
3. **Given** a unit test needs to supply a spreadsheet ID, **When** it does so, **Then** it can provide a test `Context` with a seeded `SharedPreferences` without needing to instantiate `SettingsActivity`.

### Implementation Notes
- Create `util/AppPreferences.java` with static methods mirroring the current `SettingsActivity` accessors.
- Update `SettingsActivity` to delegate to `AppPreferences`.
- Update all repository imports.

---

## Priority 3 — Split SheetsEntryRepository (HIGH)

### Problem
`SheetsEntryRepository.java` is 769 lines and handles entry CRUD, tab creation/deletion/ordering, daily totals, weekly totals, cleanup candidates, date parsing, and formula copying. It is the single most likely file to cause merge conflicts and the hardest to test.

### Acceptance Scenarios

1. **Given** the repository is split, **When** a developer needs to modify tab-management logic, **Then** they work in `SheetsTabManager` without touching entry CRUD code.
2. **Given** the repository is split, **When** a developer needs to format or parse a date tab name, **Then** they use `util/DateUtils` — no date logic lives in repository classes.
3. **Given** the split is complete, **Then** `SheetsEntryRepository` is under 350 lines, focused solely on entry read/write/delete and totals fetching.

### Implementation Notes
- Extract to `SheetsTabManager`: tab existence check, tab creation, tab deletion, find-insert-index, sheet ID lookup.
- Extract to `util/DateUtils`: `formatTabName`, `todayTabName`, `parseMonth`, `parseDay`.
- Keep `SheetsEntryRepository`: `getEntries`, `insertEntry`, `deleteEntry`, `getDailyTotals`, `getWeeklyTotals`.

---

## Priority 4 — Centralize Thread / Lifecycle Boilerplate (HIGH)

### Problem
~15 instances of `new Thread(() -> { ... sheetsApiCall ... runOnUiThread(...) }).start()` are spread across all Activities. These raw threads have no lifecycle awareness: if the user rotates or navigates away, the thread continues posting to a dead Activity. The `Sheets` service client is also rebuilt fresh for every API call.

### Acceptance Scenarios

1. **Given** the user navigates away while an API call is in flight, **When** the background thread finishes, **Then** no `runOnUiThread` post is made to a detached Activity.
2. **Given** any Activity makes a Sheets API call, **When** it does so, **Then** the boilerplate (start thread, catch exception, post result to UI) is in one shared location — not copy-pasted per screen.
3. **Given** a user session is active, **When** multiple API calls are made, **Then** the `Sheets` service client is reused across calls rather than rebuilt each time.

### Implementation Notes
- Introduce a lightweight `AsyncSheetTask<T>` helper (or adopt `ViewModel` + `LiveData`) that wraps the thread + runOnUiThread + error-toast pattern.
- Build the `Sheets` service once per session in `SessionManager` and reuse it.
- Consider a base `SheetActivity` class for the credential-null guard repeated in every Activity.

---

## Priority 5 — Cache Sheets Metadata Per Session (MEDIUM)

### Problem
Multiple methods call `sheetsService.spreadsheets().get(spreadsheetId).execute()` to check tab existence or look up sheet IDs — sometimes 2–4 times during a single user action. Each is a full HTTP round-trip to the Google Sheets API.

### Acceptance Scenarios

1. **Given** a user opens the dashboard, **When** the data loads, **Then** at most 2 API calls are made (1 metadata fetch + 1 data fetch), not 3–4.
2. **Given** spreadsheet metadata (tab names, sheet IDs) has been fetched in the current session, **When** a subsequent operation needs it, **Then** the cached value is used — no redundant network call.
3. **Given** the user adds a new entry (creating a new tab), **When** the tab is created, **Then** the metadata cache is invalidated so the next operation re-fetches.

### Implementation Notes
- Cache tab names and sheet IDs in `SheetsTabManager` (or `SessionManager`) after the first fetch.
- Invalidate the cache on tab create/delete.
- The `batchGet` pattern already used in `getWeeklyTotals` is the right model to follow.

---

## Priority 6 — Add Year to Tab Date Format (MEDIUM)

### Problem
Tab names are formatted as `"3/25"` (month/day only) — the year parameter passed to `formatTabName` is discarded. Data from the same calendar date in different years collides on the same tab. Ordering logic across year boundaries (e.g., December 2025 vs January 2026) is incorrect.

### Acceptance Scenarios

1. **Given** a user logs data on March 25, 2026, **When** the tab is named, **Then** the name distinguishes it from March 25, 2027 data.
2. **Given** the weekly totals view spans a year boundary (e.g., Dec 29 – Jan 4), **When** tabs are looked up, **Then** the correct year-qualified tabs are found.
3. **Given** existing tabs use the old `"M/D"` format, **When** the app is updated, **Then** a migration path reads existing tabs correctly before transitioning to the new format.

### Implementation Notes
- New format: `"YYYY/M/D"` or `"M/D/YYYY"` — choose based on sort order needs (`YYYY/M/D` sorts lexicographically).
- This is a **breaking change**: existing spreadsheet tabs will not match the new format.
- Migration strategy required: on first launch after update, detect old-format tabs and rename or create a compatibility read path.
- Do not implement without a tested migration plan.

---

## Non-Goals

- Replacing Google Sheets with a different backend (separate future decision).
- Adding offline write support (covered by backlog spec `014-persistent-sync-queue`).
- UI changes — all improvements here are structural/backend only.
