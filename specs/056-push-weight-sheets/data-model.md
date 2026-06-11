# Data Model: Push Daily Weight to Google Sheets

## Existing Entities (unchanged)

### WeightEntry (daily_snapshots table — SQLite)
- `date` TEXT — `yyyy-MM-dd` format, primary key for daily lookup
- `weight_lbs` REAL — numeric weight in lbs (may be null if not logged)

No schema changes required for this feature.

## Remote Data Structure

### "wt" Google Sheets Tab (pre-existing, not created by app)

| Column | Letter | Type | Example |
|--------|--------|------|---------|
| Date | E | Plain text string | `2026-06-11` |
| Weight | H | Numeric (lbs) | `183.5` |

- Columns A–D and F–G are not touched by this feature.
- The app reads `wt!E:H` to locate the matching date row.
- Writes target either `wt!H{rowNum}` (overwrite) or `wt!E{rowNum}` + `wt!H{rowNum}` (new row).

## New Repository Class

### SheetsWeightRepository

**Method**: `pushWeight(String date, double weightLbs) throws Exception`
- Returns `boolean wasUpdated` — `true` if an existing row was overwritten, `false` if a new row was appended.

**Constructor (production)**: `SheetsWeightRepository(Context context, GoogleAccountCredential credential)`

**Constructor (test)**: `SheetsWeightRepository(Sheets sheetsService, String spreadsheetId)` — package-private, for Mockito injection.

## Push Logic (State Transitions)

```
pushWeight(date, weight)
  ├─ Read wt!E:H
  ├─ Search column E for matching date
  │   ├─ FOUND at row N
  │   │   └─ UPDATE wt!H{N} → wasUpdated = true
  │   └─ NOT FOUND
  │       ├─ Determine next empty row M
  │       ├─ WRITE wt!E{M} = date
  │       ├─ WRITE wt!H{M} = weight
  │       └─ wasUpdated = false
  └─ Return wasUpdated
```
