# Activity Contracts: Weight Entry Screen (042)

## WeightEntryActivity

### Intent Input

| Extra Key | Type | Required | Description |
|-----------|------|----------|-------------|
| `EXTRA_DATE` | String | YES | Date to display/edit in "yyyy-MM-dd" format |

The Activity MUST finish with an error if `EXTRA_DATE` is absent or malformed.

### Result Output

| Result Code | Extras | When |
|-------------|--------|------|
| `RESULT_OK` | none | User tapped Save and value was persisted (including clearing to null) |
| `RESULT_CANCELED` | none | User tapped back without saving |

DashboardActivity checks result code: `RESULT_OK` → reload weight label from DB; `RESULT_CANCELED` → no reload.

### Request Code

`REQUEST_WEIGHT_ENTRY = 1001` — defined as a constant in `DashboardActivity`.

---

## DashboardActivity → WeightEntryActivity launch contract

```java
// DashboardActivity: launch
Intent intent = new Intent(this, WeightEntryActivity.class);
intent.putExtra(WeightEntryActivity.EXTRA_DATE, getSelectedTabName());
startActivityForResult(intent, REQUEST_WEIGHT_ENTRY);

// DashboardActivity: handle result
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode == REQUEST_WEIGHT_ENTRY && resultCode == RESULT_OK) {
        loadWeightForDate(getSelectedTabName());
    }
}
```

---

## DailySnapshotDao — New Method Contract

### getWeightsForDateRange(startDate, endDate) → Map<String, Double>

- **Input**: two "yyyy-MM-dd" strings; `startDate <= endDate`
- **Output**: Map where each key is a date string and each value is the non-null `weight_lbs`; dates with no row or null weight are absent from the map
- **SQL**: `SELECT date, weight_lbs FROM daily_snapshots WHERE date >= ? AND date <= ? AND weight_lbs IS NOT NULL`
- **Returns empty map** (not null) when no rows match

---

## DailySnapshotRepository — New Method Contract

### getWeightHistory(endDate) → List<WeightEntry>

- **Input**: "yyyy-MM-dd" string representing the anchor date (the dashboard's selected date)
- **Output**: `List<WeightEntry>` of exactly 7 elements ordered most-recent-first; `WeightEntry.weightLbs` is null for dates with no recorded weight
- **Window**: `[endDate - 6 days, endDate]` inclusive (same window as `getWeeklyAverageWeight`)
- **Never returns null** — returns a list of 7 elements even if all `weightLbs` are null

---

## WeightHistoryAdapter Contract

### Constructor

```java
WeightHistoryAdapter(List<WeightEntry> entries)
```

### ViewHolder layout (`item_weight_history.xml`)

| View ID | Type | Content |
|---------|------|---------|
| `textWeightHistoryDate` | TextView | `"EEE, MMM d"` formatted date (e.g., "Mon, Jun 1") |
| `textWeightHistoryValue` | TextView | `"X.X lbs"` or `""` (empty string) if no entry |

### Behavior

- Always binds exactly 7 items (the adapter does not enforce this; the repository guarantees it)
- Uses `Locale.getDefault()` for date formatting (user-visible string)
- Uses `Locale.US` for weight number formatting (internal numeric format)
