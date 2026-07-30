# Data Model: Weight Graph Shows Full Date Range

**Feature**: 077-weight-graph-missing-dates
**Date**: 2026-07-24

No new persisted entities or schema changes. This feature only changes how existing `daily_snapshots` data is queried/shaped for display; `NutriTrackDatabase.DB_VERSION` is unaffected.

## Existing Entity (unchanged schema)

### Weight Snapshot (`daily_snapshots` table)

| Field | Type | Notes |
|---|---|---|
| `date` | TEXT (ISO date) | Primary lookup key |
| `weight_lbs` | REAL, nullable | Absent/NULL when no weight was recorded for the date |

No columns added or modified.

## New/Extended Data-Shaping Types

### `WeightDayEntry` (in-memory, not persisted)

Represents one day within the selected period, with or without a recorded weight. This generalizes the existing `WeightEntry` pattern already returned by `DailySnapshotRepository.getWeightHistory()`, extended to a variable period length (7/30/90) instead of a fixed 7.

| Field | Type | Notes |
|---|---|---|
| `date` | LocalDate / String | The calendar date this entry represents — always present |
| `weightLbs` | Float, nullable | `null` when no weight was recorded on `date` (a "gap day") |
| `dayIndex` | int | 0-based offset within the selected period (0 = period start, N-1 = today); stable across the whole period so chart axis position never shifts |

**Validation rules**:
- Exactly one `WeightDayEntry` MUST exist per calendar day in the selected period (7, 30, or 90 total, per FR-001, FR-005).
- `dayIndex` MUST be contiguous and ordered ascending by `date` with no skipped indices (per FR-003).
- `weightLbs` MUST be `null` only when no `daily_snapshots` row with a non-null `weight_lbs` exists for that `date` (per FR-002).

**Relationships**: A `WeightDayEntry` list for a given period is derived by left-joining the fixed calendar sequence of dates against `daily_snapshots` rows — every calendar day is kept even when no matching row exists.

**State/lifecycle**: Read-only, computed on demand when a period (7/30/90) is selected or the screen loads; not stored.
