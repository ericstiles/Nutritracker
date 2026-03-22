# Quickstart: Daily Data Cache

**Feature**: 012-daily-data-cache
**Date**: 2026-03-21

---

## What This Feature Does

Introduces an in-memory daily data cache that eliminates redundant API calls as the user navigates between the Dashboard and meal detail views.

After a date is selected, all data for that day (nutrition totals + all meal entries) is loaded once. From that point forward:
- Dashboard nutrition display → reads from cache
- Meal detail views → read from cache
- Add/edit/delete → update cache immediately, sync to API in background

---

## Integration Scenarios

### Scenario 1: First View of a Date (Cache Miss)

```
User selects date "3/21"
  → DashboardActivity.onDateChanged("3/21")
  → DailyDataCache.loadDate("3/21", credential, context, callback)
     → State: LOADING
     → SheetsEntryRepository.loadDailyData("3/21")
        → fetches DailyTotals + List<SheetEntry> in one combined call
     → State: READY
     → callback.onLoaded(entry)
  → DashboardActivity.displayTotals(entry.getTotals())
  ─────────────────────────────────────────────────
User taps Breakfast chip
  → MealDetailActivity.onCreate()
  → DailyDataCache.isReady("3/21") == true
  → entry = DailyDataCache.getCached("3/21")
  → filter entries by BREAKFAST → display immediately (no network call)
```

### Scenario 2: Return to Previously Viewed Date (Cache Hit)

```
User navigates from date "3/21" to "3/20"
  → loadDate("3/20", ...) → LOADING → READY
User navigates back to "3/21"
  → DailyDataCache.isReady("3/21") == true
  → DashboardActivity.displayTotals(cached totals) — immediate, no network
```

### Scenario 3: Write-Through Delete

```
User swipes to delete entry in MealDetailActivity
  → DailyDataCache.applyDelete("3/21", entry, credential, context, failCallback)
     → Remove entry from cache immediately
     → Recompute DailyTotals locally
     → Update DailyCacheEntry (state stays READY)
     → Enqueue BackgroundSyncManager.enqueueDelete(...)
  → MealDetailActivity.bindCachedEntries()  — shows update instantly
  ─────────────────────────────────────────────────
Background thread (attempt 1 of 3):
  → SheetsEntryRepository.deleteEntry(date, entry)
  → SUCCESS → no further action needed
```

### Scenario 4: Write-Through Add

```
User selects a food in MainActivity and confirms
  → DailyDataCache.applyAdd("3/21", newEntry, foodEntry, credential, context, failCallback)
     → Add entry to cache immediately
     → Recompute DailyTotals locally
     → Enqueue BackgroundSyncManager.enqueueAdd(...)
  → DashboardActivity.onResume() reads updated totals from cache — no loading
  ─────────────────────────────────────────────────
Background thread:
  → SheetsEntryRepository.ensureDailyTabExists(date)
  → SheetsEntryRepository.insertEntry(foodEntry, date)
  → SUCCESS
```

### Scenario 5: Sync Failure After All Retries

```
User deletes entry (network is off)
  → Cache updated immediately (entry removed, totals recomputed)
  → Background sync attempt 1: FAIL → sleep 1s
  → Background sync attempt 2: FAIL → sleep 1s
  → Background sync attempt 3: FAIL → all retries exhausted
  → Handler(mainLooper).post:
     → Toast.makeText(..., R.string.sync_failed_toast, LENGTH_LONG).show()
  → DailyDataCache.invalidate("3/21")  → state = DIRTY
```

### Scenario 6: Date Change During Load

```
User selects "3/21" (load starts, generation=1)
User quickly selects "3/22" (generation increments to 2)
  → loadDate("3/22", ...) → starts new load
"3/21" load completes:
  → generation check: 1 != 2 → store in cache for "3/21" but do NOT set as current
"3/22" load completes:
  → generation check: 2 == 2 → apply, callback fires, display "3/22"
```

---

## Key Files

| File | Role |
|------|------|
| `cache/CacheState.java` | Enum: LOADING, READY, DIRTY, ERROR |
| `cache/DailyCacheEntry.java` | Immutable: totals + entries + state |
| `cache/DailyDataCacheStore.java` | Interface for testability |
| `cache/DailyDataCache.java` | Singleton: ConcurrentHashMap + load logic |
| `cache/SyncOperation.java` | Pending write operation value object |
| `cache/SyncOperationType.java` | Enum: ADD, EDIT, DELETE |
| `cache/BackgroundSyncManager.java` | Retry thread + toast callback |
| `model/DailyData.java` | Repository return value: totals + entries |
| `repository/SheetsEntryRepository.java` | Add `loadDailyData()` method |
| `ui/DashboardActivity.java` | Modified: use cache for date load + read |
| `ui/MealDetailActivity.java` | Modified: read from cache, write-through mutations |
| `ui/EditEntryActivity.java` | Modified: write-through on save |

---

## Manual Test

1. Open app, navigate to today's date — observe loading indicator
2. Disable network (airplane mode)
3. Tap any meal chip — meal detail opens with entries, no error, no loading
4. Tap back, navigate to yesterday — loading indicator appears, then error (no network)
5. Navigate back to today — data appears instantly (from cache)
6. Re-enable network, add a food entry — entry visible immediately in meal detail
7. Disable network, add an entry — entry visible, then sync failure toast appears
