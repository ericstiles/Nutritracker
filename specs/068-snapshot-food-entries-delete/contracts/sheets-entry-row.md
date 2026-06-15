# Contract: Daily Sheet Entry Row — Snapshotted Nutrition Columns

**Feature**: 068-snapshot-food-entries-delete
**Date**: 2026-06-14

## Overview

Today, each per-date tab stores meal entries in columns `A:C` (meal-section
marker / food name / serving count), and a totals row (`E3:N3`) that is
computed from a formula/lookup against the `List` tab. Per FR-010/FR-011, each
entry row MUST additionally carry its own snapshotted nutrition values as
literal numbers, and the totals row MUST be derived from those per-entry
values instead of `List`.

## Logical Column Set (per entry row)

In addition to the existing `B` (food name) and `C` (serving count) columns,
each entry row gains 12 literal-value columns — one per nutrient, in the same
order as the `food_entries` snapshot columns ([[data-model.md]]):

| Logical Column | Nutrient | Value Written |
|---|---|---|
| D | Calories | `caloriesPerServing × servingCount` |
| E | Fat Calories | `fatCaloriesPerServing × servingCount` |
| F | Protein | `proteinPerServing × servingCount` |
| G | Total Fat | `totalFatPerServing × servingCount` |
| H | Saturated Fat | `satFatPerServing × servingCount` |
| I | Carbohydrates | `carbohydratesPerServing × servingCount` |
| J | Net Carbs | `netCarbsPerServing × servingCount` |
| K | Fiber | `fiberPerServing × servingCount` |
| L | Sugar | `sugarPerServing × servingCount` |
| M | Cholesterol | `cholesterolPerServing × servingCount` |
| N | Sodium | `sodiumPerServing × servingCount` |
| O | Potassium | `potassiumPerServing × servingCount` |

Values are written as **literal numbers** (not formulas), computed in app code
from the entry's stored per-serving snapshot at the time of the sync write
(`insertEntry`, and any update/move-row paths that rewrite an entry's row).

Exact column letters (whether `D:O` is free in the existing per-date template,
or the layout needs adjustment) are confirmed and finalized during task
breakdown — this contract fixes the **logical set and order** of 12 values per
entry, not the spreadsheet's physical column letters.

## Totals Row

The totals row (currently `E3:N3`, driven by formula/lookup against `List`) is
updated to `SUM` each meal section's per-entry nutrition columns (D:O above)
for that nutrient, replacing the `List`-tab dependency. The totals row
continues to live at row 3 of each per-date tab; only its formula source
changes.

## Non-Goals

- This contract does not change the `A:C` entry layout (meal marker, food
  name, serving count) — those columns are unchanged.
- This contract does not change the `List` tab row layout (`List!A:Q`,
  17 columns) — that is covered by the existing
  [[../../062-foodlist-pubsub-sync/]] / FR-008 delete behavior
  (`SheetsFoodRepository.deleteFoodFromList`), unchanged by this feature.

## Related: FOOD_LIST_ITEM Delete ChangeEvent (existing, unchanged)

`FoodListSyncService.deleteFoodItem` already publishes a `FOOD_LIST_ITEM`
delete event per [[../../058-pubsub-change-notifications/contracts/change-event-schema.md]]:

```json
{
  "entityId":   "<food name>",
  "entityType": "FOOD_LIST_ITEM",
  "changedBy":  "<installation-uuid>",
  "occurredAt": "<ISO-8601 instant>",
  "changedFields": { "name": "<food name>", "deleted": true }
}
```

FR-015 changes only the **ordering and error propagation** around this publish
call (see [[research.md#7]]) — the event shape itself is unchanged.
