# Research: Cleanup UX Rework

**Feature**: 007-cleanup-ux-rework | **Date**: 2026-03-18

## Research Task 1: New Service Method Signature — `tabDeleteCount` vs `retentionDays`

### Problem

`SheetCleanupService.findCandidates(List<? extends TabInfo> allTabs, int retentionDays)` currently takes the number of tabs to _keep_ (those beyond the count from the start of the list are candidates). The new semantics take the number of tabs to _delete_ (the last N from the filtered list).

### Decision: Rename parameter to `tabDeleteCount`; invert the selection logic

**Old formula**: `startIndex = retentionDays` → returns tabs from `[retentionDays … end]`
**New formula**: `startIndex = Math.max(0, dailyTabs.size() - tabDeleteCount)` → returns the last `tabDeleteCount` tabs

**Guard**: `tabDeleteCount < 1` → throw `IllegalArgumentException` (same pattern as before).
**Over-count**: if `tabDeleteCount >= dailyTabs.size()` → return all daily tabs (service is lenient; UI validates against this case before reaching here).

**Rationale**: The new formula directly models user intent — "give me the last N" — without requiring the caller to reason about what to keep. Minimal change: one parameter rename, one line of arithmetic.

**Alternatives considered**:
- Keep `retentionDays` and compute `tabDeleteCount` at the call site: rejected — leaks the old mental model into the repository layer.

## Research Task 2: Excess-Count Validation — Where Does It Happen?

### Problem

FR-005: if the user enters a count exceeding available tabs, show an error and do NOT show the preview. The available tab count requires a network call (fetch all sheets). Validation cannot happen in SettingsActivity before launching CleanupConfirmActivity.

### Decision: Validate in CleanupConfirmActivity after the network call; use existing Error state

Flow:
1. SettingsActivity validates `tabDeleteCount >= 1` locally.
2. CleanupConfirmActivity receives the count as `EXTRA_TAB_DELETE_COUNT`, fetches all tabs, calls `findCandidates(allTabs, tabDeleteCount)`.
3. **New check**: if `tabDeleteCount > dailyTabCount` → call `showError("Cannot delete N tabs — only X available")` without showing the preview.
4. If candidates empty and `tabDeleteCount <= dailyTabCount` → `showEmpty()` (zero daily tabs exist).
5. Else → `showPreview()` as normal.

**Rationale**: Reuses the existing `showError()` state (text view + Back button). No new UI state needed. Consistent with the activity's existing error-handling pattern.

**Alternatives considered**:
- Block launch in SettingsActivity with a loading dialog to fetch the count: rejected — too much complexity for a validation step, and adds a network round-trip before the user even sees the preview.

## Research Task 3: Rename `EXTRA_RETENTION_DAYS` Intent Extra

### Decision: Replace with `EXTRA_TAB_DELETE_COUNT` in CleanupConfirmActivity

The old constant `EXTRA_RETENTION_DAYS = "retention_days"` is referenced only in:
- `CleanupConfirmActivity` (reads it)
- `SettingsActivity` (writes it via `getRetentionDays(this)`)

Both change in this feature. Rename the constant and the intent key string to `"tab_delete_count"`.

## Research Task 4: SheetCleanupServiceTest — Test Updates Required

### Problem

All 10 tests in `SheetCleanupServiceTest` pass a `retentionDays` value that maps to "how many to keep". Under the new semantics, the same integer passed as `tabDeleteCount` means "how many to delete" — the expected results invert.

### Decision: Rewrite tests to match new semantics; rename method parameter throughout

Example: the existing test `shouldKeepOnlyOneTabWhenRetentionIsOne()` calls `findCandidates(allTabs, 1)` and expects 2 candidates (all but the first). Under new semantics, `findCandidates(allTabs, 1)` should return exactly 1 candidate (the last tab).

All 10 tests must be updated. New test names describe the new semantics (e.g., `shouldReturnLastNTabsWhenDeleteCountProvided`).

## Research Task 5: Settings Layout — Removing `editRetentionDays`, Moving Save Button

### Decision: Remove the `editRetentionDays` TextInputLayout block; add `editTabDeleteCount` in its place; move `btnSave` to below `btnCleanup`

Current order in `activity_settings.xml`:
1. Spreadsheet ID field
2. Protein goal field
3. Fiber goal field
4. **Save button** ← move to bottom
5. Divider
6. Retention days field ← remove
7. Cleanup button

Target order:
1. Spreadsheet ID field
2. Protein goal field
3. Fiber goal field
4. Divider
5. Tab delete count field ← new
6. Cleanup button
7. **Save button** ← moved here

## Summary of Decisions

| Topic | Decision | Risk |
|-------|----------|------|
| Service signature | `tabDeleteCount` replaces `retentionDays`; last-N formula | None |
| Excess count error | Validated in CleanupConfirmActivity after network fetch | None |
| Intent extra | `EXTRA_TAB_DELETE_COUNT = "tab_delete_count"` | None |
| Tests | All 10 SheetCleanupServiceTest tests rewritten for new semantics | None |
| Layout | Remove retention field, add count field, move Save to bottom | None |
