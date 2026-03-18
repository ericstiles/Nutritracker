# Data Model: Cleanup UX Rework

**Feature**: 007-cleanup-ux-rework | **Date**: 2026-03-18

## No New Entities

This feature introduces no new persistent data or model classes.

## Modified Behavior

### SheetCleanupService — Parameter Semantics Change

The existing `findCandidates` method changes its parameter meaning:

| | Before | After |
|-|--------|-------|
| Parameter name | `retentionDays` | `tabDeleteCount` |
| Semantics | Number of tabs to **keep** (from the start of the list) | Number of tabs to **delete** (from the end of the list) |
| Selection formula | `startIndex = retentionDays` | `startIndex = max(0, dailyTabs.size() - tabDeleteCount)` |
| Validation | `retentionDays < 1` → exception | `tabDeleteCount < 1` → exception |
| Over-limit | Not applicable (users can't keep more than exist) | If `tabDeleteCount >= dailyTabs.size()`, return all daily tabs (service is lenient; UI validates) |

### CleanupConfirmActivity — Intent Extra Rename

| | Before | After |
|-|--------|-------|
| Extra key constant | `EXTRA_RETENTION_DAYS = "retention_days"` | `EXTRA_TAB_DELETE_COUNT = "tab_delete_count"` |
| Field name | `retentionDays` | `tabDeleteCount` |
| Error state trigger | None (empty = show empty state) | If `tabDeleteCount > available daily tab count` → show error state |

### SettingsActivity — Removed Fields

| Removed | Reason |
|---------|--------|
| `KEY_RETENTION_DAYS` constant | Replaced by tab-count input (not persisted) |
| `DEFAULT_RETENTION_DAYS` constant | N/A |
| `editRetentionDays` field | Replaced by `editTabDeleteCount` |
| `saveRetentionDays()` static helper | No longer needed |
| `getRetentionDays()` static helper | No longer needed |

The tab-count value is **not persisted** — it is read directly from the UI field when the "Clean Up Old Tabs" button is tapped and discarded after the activity launches.
