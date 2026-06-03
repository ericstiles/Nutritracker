# Data Model: Weight Entry Screen (042)

## Existing Entities (no schema changes)

### daily_snapshots table (unchanged)

| Column | Type | Nullable | Notes |
|--------|------|----------|-------|
| date | TEXT | NOT NULL PK | "yyyy-MM-dd" format |
| calorie_goal | INTEGER | YES | set by feature 040 |
| weight_lbs | REAL | YES | set by feature 041 |

No migration needed. This feature reads and writes `weight_lbs` on existing rows using the infrastructure from features 040–041.

---

## New Application-Layer Entities

### WeightEntry (in-memory only, no persistence)

A data transfer object representing one day's weight record.

| Field | Type | Nullable | Description |
|-------|------|----------|-------------|
| date | String | NO | Internal format "yyyy-MM-dd" |
| weightLbs | Double | YES | null = no entry recorded for this date |

**Used by**: `WeightHistoryAdapter` (RecyclerView), `WeightEntryActivity`

**Not Parcelable** — not passed via Intent; created fresh from the repository in WeightEntryActivity.

---

## Existing DAO / Repository (modified)

### DailySnapshotDao — new method

```
getWeightsForDateRange(startDate: String, endDate: String) → Map<String, Double>
```

- SQL: `SELECT date, weight_lbs FROM daily_snapshots WHERE date >= ? AND date <= ? AND weight_lbs IS NOT NULL`
- Returns a map of date → weight for rows that exist in the range
- Missing dates (no row or null weight) are absent from the map; the repository fills gaps with null

### DailySnapshotRepository — new method

```
getWeightHistory(endDate: String) → List<WeightEntry>
```

- Computes `startDate` = `endDate` minus 6 days (same `subtractDays` logic as `getWeeklyAverageWeight`)
- Calls `dao.getWeightsForDateRange(startDate, endDate)` → Map
- Iterates the 7 dates from `endDate` down to `startDate` (most recent first)
- Produces a `List<WeightEntry>` of exactly 7 items, null-filling dates absent from the Map

---

## New UI Components

### WeightEntryActivity

New Activity. Receives `EXTRA_DATE` (String "yyyy-MM-dd") via Intent from DashboardActivity.

On save: calls `setResult(RESULT_OK)` with no extras (dashboard reloads from DB on return).
On back/cancel: calls `setResult(RESULT_CANCELED)` (dashboard does not reload).

### WeightHistoryAdapter extends RecyclerView.Adapter

- Binds `List<WeightEntry>` (7 items)
- Displays each row: date formatted as `"EEE, MMM d"` (left column), weight as `"X.X lbs"` or blank (right column)

---

## Relationships

```
DashboardActivity
  ├── reads  DailySnapshotRepository.getWeightForDate(date)    → shows weight label
  └── starts WeightEntryActivity (date via Intent)
        ├── reads  DailySnapshotRepository.getWeightForDate(date)    → pre-fills input
        ├── reads  DailySnapshotRepository.getWeeklyAverageWeight(date) → avg label
        ├── reads  DailySnapshotRepository.getWeightHistory(date)      → table rows
        └── writes DailySnapshotRepository.saveWeightForDate(date, value) → on Save
```
