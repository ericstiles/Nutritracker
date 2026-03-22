# Feature Specification: Daily Data Cache

**Feature Branch**: `012-daily-data-cache`
**Created**: 2026-03-21
**Status**: Draft
**Input**: User description: "When a date is selected on the Dashboard, load all data for that day into a local cache: daily nutrition totals and all meal entries. All subsequent reads use the cache with no API calls needed. When new food entries are added, save to cache first then push to the API in the background (write-through). Cache is per-date and is invalidated when the date changes or a sync error occurs."

## Clarifications

### Session 2026-03-21

- Q: Should the cache have a bounds/eviction limit? → A: Unlimited — all visited dates stay cached for the full session; cache expiration/eviction is deferred to a future backlog item.
- Q: Should edit and delete operations also go through the write-through cache? → A: Yes — edit and delete write to cache first, then sync in background (same pattern as add).
- Q: How should background sync failure be handled? → A: Retry with backoff before notifying the user. Only notify after retries are exhausted.
- Q: Should pending syncs survive app close? → A: No — pending syncs are in-memory only; data not synced before app close is lost. Persistent sync queue deferred to backlog.
- Q: What does the user see during initial cache load for a new date? → A: Reuse the existing loading indicator already present on the Dashboard; hide it when cache is ready.

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Date Selected: Data Loads Into Cache (Priority: P1) 🎯 MVP

When the user selects or navigates to a date on the Dashboard, the app loads all of that day's data (nutrition totals and all meal entries) into a local cache in one operation. All subsequent displays of that day's data — on the Dashboard and in any meal detail view — read from the cache without making any further network calls.

**Why this priority**: This is the core value of the feature. Without it, none of the performance improvement is possible.

**Independent Test**: Navigate to a date. Disable network. Navigate to a meal detail view. Data still displays correctly — no loading spinner, no error.

**Acceptance Scenarios**:

1. **Given** the user opens the Dashboard and selects a date, **When** the date is set, **Then** all nutrition totals and all meal entries for that date are loaded into the local cache in a single operation.
2. **Given** data for the selected date is in the cache, **When** the Dashboard displays nutrition totals, **Then** the values are read from the cache and no network call is made.
3. **Given** data for the selected date is in the cache, **When** the user opens a meal detail view, **Then** the entries are read from the cache and no network call is made.
4. **Given** the user navigates to the same date they are already viewing, **When** the Dashboard reloads, **Then** the existing cache is used and no new network call is made.

---

### User Story 2 — New Entry Added: Write-Through Cache (Priority: P1)

When the user logs a new food entry for the selected date, the entry is saved to the local cache immediately, and then pushed to the remote data store in the background. The user sees the update instantly without waiting for a network round-trip.

**Why this priority**: Write-through is the other half of the cache contract — without it, additions bypass the cache and require a full reload.

**Independent Test**: Add a food entry. Before the background sync completes, navigate away and back to the same date. The new entry appears immediately in the meal detail view without a network call.

**Acceptance Scenarios**:

1. **Given** the user adds a new food entry for the selected date, **When** the save is confirmed, **Then** the entry is immediately visible in the meal detail view without any loading delay.
2. **Given** a new entry has been saved to cache, **When** the background sync to the remote store completes successfully, **Then** no further action is needed — the displayed data remains unchanged.
3. **Given** a new entry has been saved to cache, **When** the background sync fails, **Then** the user is notified of the sync failure, and the cache is marked as dirty/unsynced for that date.

---

### User Story 3 — Navigating Between Dates: Multi-Date Cache (Priority: P2)

When the user navigates to a different date, the cache for the previous date is preserved. If the new date is already in cache, data is shown immediately with no network call. If the new date is not yet cached, a fresh load is triggered. Moving back to a previously viewed date always uses the cache.

**Why this priority**: Multi-date retention eliminates repeated network calls as the user browses back and forth between dates they have already viewed.

**Independent Test**: View date A (cache loads). Navigate to date B (cache loads). Navigate back to date A. Verify date A data appears instantly with no network call.

**Acceptance Scenarios**:

1. **Given** the user is viewing date A with data cached, **When** the user navigates to date B that is not yet cached, **Then** a fresh load begins for date B while the date A cache is preserved.
2. **Given** the user has previously viewed date A (data is in cache), **When** the user navigates back to date A, **Then** data is read from cache immediately — no network call is made.
3. **Given** the user navigates to date B that is already in cache, **When** the date is set, **Then** data is shown immediately from cache with no network call.

---

### User Story 4 — Sync Error: Cache Invalidation (Priority: P2)

If a background sync fails for a write-through operation, the cache for that date is marked as unsynced, and the user is informed. The app does not silently leave the cache in a state that diverges from the remote store without the user's knowledge.

**Why this priority**: Data integrity — users must know if their logged data has not been saved remotely.

**Independent Test**: Add an entry with network disabled. Verify the user sees an error notification indicating the sync failed and the entry may not be saved remotely.

**Acceptance Scenarios**:

1. **Given** a background sync fails after a write-through save, **When** the failure is detected, **Then** the app retries automatically up to 3 times before notifying the user.
2. **Given** all retries are exhausted, **When** the final attempt fails, **Then** the user sees a toast notification that the entry was saved locally but could not be synced to the remote store.
3. **Given** the user is notified of a sync failure, **When** network connectivity is restored, **Then** the app does not automatically retry further — the user must refresh the date to re-trigger a load and re-sync.

---

### Edge Cases

- What if the user changes date while a cache load is still in progress? → The in-progress load continues to completion (stored in cache for that date); a load also begins for the newly selected date if not already cached.
- What if two entries are added in quick succession? → Both are added to cache immediately; both are queued for background sync in order.
- What if the cache load itself fails (no network on initial date selection)? → Show an error and leave the cache empty; do not display stale data from a different date.
- What if the user adds an entry for a date that is not the currently selected date? → This scenario is out of scope; entry creation is always for the currently selected date.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: When a date is selected on the Dashboard, the app MUST load all nutrition totals and all meal entries for that date into a local per-date cache.
- **FR-002**: After the cache is populated, the Dashboard MUST read nutrition totals from cache — no further network call for that date.
- **FR-003**: After the cache is populated, meal detail views for the selected date MUST read entries from cache — no network call.
- **FR-004**: When a food entry is added, edited, or deleted for the selected date, the change MUST be applied to the cache immediately before any network operation begins.
- **FR-005**: After applying the change to cache, the app MUST push the mutation to the remote data store in the background without blocking the user interface.
- **FR-006**: When the user navigates to a date that is already in cache, the app MUST display data from cache immediately — no network call.
- **FR-007**: When the user navigates to a date that is not yet cached, a fresh load MUST be triggered. The cache for the previously viewed date MUST be preserved.
- **FR-008**: If a background sync fails, the app MUST retry automatically up to 3 times with a short delay between attempts before giving up.
- **FR-008a**: If all retries are exhausted, the user MUST be notified via a toast message that the entry was saved locally but could not be synced to the remote store.
- **FR-009**: While the initial cache load is in progress for a new date, the existing loading indicator MUST be shown and hidden when the cache is ready.
- **FR-010**: If the initial cache load fails (e.g., no network), the app MUST display an error and MUST NOT show data from a previously cached date.
- **FR-010**: If a cache load is in progress and the user changes date, the in-progress load MUST be cancelled and a new load started for the new date.

### Key Entities

- **Daily Cache Entry**: The cached data for one specific date — includes the nutrition totals and the full list of food entries per meal category.
- **Cache State**: The status of the cache for a given date — one of: loading, ready, dirty (unsynced write), error.
- **Pending Sync**: A write-through operation queued for background execution — includes the new entry and the target date.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: After the initial cache load, navigating between the Dashboard and any meal detail view for the same date completes in under 100 milliseconds with no visible loading indicator.
- **SC-002**: After adding a new food entry, the updated meal detail view displays the new entry in under 100 milliseconds with no loading delay.
- **SC-003**: 100% of reads after the initial cache load for a date make zero network calls.
- **SC-004**: After all retries are exhausted, a sync failure notification is shown to the user within 15 seconds of the original save attempt.
- **SC-005**: Navigating to a previously viewed date always shows the cached data instantly — zero additional network calls made for dates already in cache.

## Assumptions

- The cache holds data for multiple dates simultaneously with no eviction limit. Once a date is loaded, it remains cached for the entire app session. A future feature will add cache expiration/eviction (see backlog).
- Pending sync operations are in-memory only. If the app is closed before retries succeed, the unsynced entry is lost. A future feature will add persistent sync queue with cross-session retry (see backlog).
- "Load all data for a date" means one combined operation that fetches both nutrition totals and all meal entries — not multiple separate loads.
- The weekly view (toggle on Dashboard) is out of scope for this feature; it continues to read from the remote data store directly.
- Automatic retry of failed syncs is out of scope; the user must manually refresh to re-trigger a load.
- Cache persistence across app restarts is out of scope; the cache is in-memory only and starts empty on each app launch.
- Entry editing and deletion follow the same write-through pattern as add: update cache immediately, then sync to the remote store in the background.
