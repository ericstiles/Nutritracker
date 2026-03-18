# Quickstart: Cleanup UX Rework

**Feature**: 007-cleanup-ux-rework | **Date**: 2026-03-18

## What This Feature Does

Replaces the "keep X days" retention model with a direct "delete N tabs" model. The user types a number, taps "Clean Up Old Tabs", sees the N oldest tabs listed for confirmation, then confirms. Also moves the Save button to the bottom of the Settings screen.

## Touch Points

### 1. SheetCleanupService.java — invert selection logic

```java
// Before
public List<CleanupCandidate> findCandidates(List<? extends TabInfo> allTabs, int retentionDays) {
    if (retentionDays < 1) throw new IllegalArgumentException(...);
    ...
    if (dailyTabs.size() <= retentionDays) return new ArrayList<>();
    int startIndex = retentionDays;  // keep first N, delete the rest
    ...
}

// After
public List<CleanupCandidate> findCandidates(List<? extends TabInfo> allTabs, int tabDeleteCount) {
    if (tabDeleteCount < 1) throw new IllegalArgumentException("Delete count must be at least 1");
    ...
    int startIndex = Math.max(0, dailyTabs.size() - tabDeleteCount);  // delete last N
    ...
}
```

### 2. SheetCleanupRepository.java — rename interface method parameter

```java
List<CleanupCandidate> findCleanupCandidates(int tabDeleteCount) throws Exception;
```

### 3. SheetsEntryRepository.java — update call site

```java
@Override
public List<CleanupCandidate> findCleanupCandidates(int tabDeleteCount) throws Exception {
    ...
    List<CleanupCandidate> candidates = cleanupService.findCandidates(allTabs, tabDeleteCount);
    ...
}
```

### 4. CleanupConfirmActivity.java

- Rename `EXTRA_RETENTION_DAYS` → `EXTRA_TAB_DELETE_COUNT = "tab_delete_count"`
- Rename field `retentionDays` → `tabDeleteCount`
- After fetching candidates, add: if `tabDeleteCount > dailyTabCount` → `showError("Cannot delete " + tabDeleteCount + " tabs — only " + dailyTabCount + " available")`

### 5. SettingsActivity.java

- Remove: `KEY_RETENTION_DAYS`, `DEFAULT_RETENTION_DAYS`, `editRetentionDays`, `saveRetentionDays()`, `getRetentionDays()`
- Add: `EditText editTabDeleteCount`
- In `onCreate`: `editTabDeleteCount = findViewById(R.id.editTabDeleteCount)`
- `btnCleanup` handler: read `editTabDeleteCount`, validate >= 1, launch `CleanupConfirmActivity` with `EXTRA_TAB_DELETE_COUNT`
- `btnSave` handler: remove retention-days save logic

### 6. activity_settings.xml

Remove the `editRetentionDays` TextInputLayout block. Add `editTabDeleteCount` TextInputLayout (number input) before `btnCleanup`. Move `btnSave` to after `btnCleanup`.

### 7. strings.xml

```xml
<string name="tab_delete_count_hint">Number of oldest tabs to delete</string>
<string name="tab_delete_count_invalid">Enter a number (1 or more)</string>
<string name="cleanup_exceeds_available">Cannot delete %d tabs — only %d available</string>
```

## Test Coverage

**SheetCleanupServiceTest.java** — rewrite all 10 tests for new semantics:

| Old test | New expectation |
|----------|-----------------|
| `shouldReturnOldestTabsWhenMoreThanRetention` (120 tabs, count=90) | Pass `tabDeleteCount=30` → expect 30 candidates (last 30) |
| `shouldReturnEmptyWhenFewerTabsThanRetention` (10 tabs, count=90) | Pass `tabDeleteCount=90` → expect 10 candidates (all daily tabs, lenient) |
| `shouldRejectZeroRetentionPeriod` | `tabDeleteCount=0` → `IllegalArgumentException` |
| `shouldRejectNegativeRetentionPeriod` | `tabDeleteCount=-5` → `IllegalArgumentException` |
| `shouldReturnEmptyWhenExactlyAtRetention` (10 tabs, count=10) | Pass `tabDeleteCount=10` → all 10 daily tabs returned |
| `shouldKeepOnlyOneTabWhenRetentionIsOne` | Pass `tabDeleteCount=1` → only the last tab (oldest) returned |

## Acceptance Check

| Scenario | Expected |
|----------|----------|
| Enter 4, tap "Clean Up Old Tabs" | Preview shows the 4 oldest tabs |
| Enter count > available | Error shown, no preview |
| Enter 0 | Validation error in Settings, no activity launched |
| Enter non-numeric | Validation error in Settings, no activity launched |
| Tab Save at bottom | All settings fields saved, including protein/fiber goals |
