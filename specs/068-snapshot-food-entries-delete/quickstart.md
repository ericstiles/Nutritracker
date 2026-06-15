# Quickstart: Snapshot Nutrition on Log & Enable Food List Deletion

**Feature**: 068-snapshot-food-entries-delete | **Date**: 2026-06-14

Manual verification steps for each user story. All steps assume a build with
the `V6FoodEntryNutritionSnapshot` migration applied (fresh install or upgrade
from a prior version).

## Prerequisites

- App installed with at least one food item in the food list with known
  nutrition values (e.g., "Greek Yogurt": 100 cal, 17g protein).
- Google Sheets sync configured and reachable.
- (Optional, for P2 step 3) A second installation/device subscribed to the same
  PubSub topic.

---

## User Story 1 (P1) — Logged meals keep their nutrition after a food is deleted

1. Log "Greek Yogurt" as a Breakfast entry for today (1 serving).
2. Note the dashboard's daily totals (calories, protein, fat, fiber).
3. Open Manage Food List and edit "Greek Yogurt" — change its calories from
   100 to 200 — save.
4. Return to the dashboard for today. **Expected**: daily totals and the
   Greek Yogurt entry's displayed nutrition are unchanged (still reflect 100
   cal), per FR-004.
5. Delete "Greek Yogurt" from the food list entirely (see P2 below).
6. Return to the dashboard for today. **Expected**: the Greek Yogurt entry
   and daily totals are still unchanged (FR-006), confirming the entry no
   longer depends on the food list row.
7. Edit the Greek Yogurt entry's serving count from 1 to 2.
   **Expected**: totals recalculate using the entry's stored per-serving
   snapshot (FR-014), e.g. calories contribution doubles from 100 to 200 —
   not 200→400, since the snapshot is unaffected by the edit in step 3.

---

## User Story 2 (P2) — Permanently remove a food from the food list

1. In Manage Food List, locate a food item that has never been logged (or use
   one logged and verified per P1 above).
2. Trigger the delete action for that item and confirm via the dialog.
3. **Expected**: the item disappears from Manage Food List immediately, and no
   longer appears in food search/selection when logging a new meal (FR-007,
   SC-002).
4. Open the connected Google Sheet's `List` tab. **Expected**: the row for
   the deleted food is gone (FR-008, SC-003).
5. On a second installation subscribed to food list changes, trigger a sync.
   **Expected**: the deleted item is also removed from that installation's
   local food list (FR-009, SC-003).
6. **Offline check**: enable airplane mode, attempt to delete another food
   item. **Expected**: deletion fails with a visible error, and the item
   remains in the food list, both locally and presumably in Sheets (FR-015,
   offline edge case). Disable airplane mode and retry — deletion now
   succeeds.
7. **Recipe ingredient check**: delete a food item that is used as an
   ingredient in an existing recipe. **Expected**: deletion succeeds; opening
   the recipe's ingredient breakdown shows `"<Name> (deleted)"` for that
   ingredient, while the recipe's own nutrition totals are unchanged (FR-012).

---

## User Story 3 (P3) — Google Sheets meal log shows fixed nutrition values

1. Log a new meal entry (e.g., "Greek Yogurt", 1 serving, Breakfast) and allow
   it to sync to Google Sheets.
2. Open the per-date tab in Google Sheets for today. **Expected**: the
   entry's row contains literal nutrition values (per
   [[contracts/sheets-entry-row.md]]), not a formula referencing `List`
   (FR-010).
3. Edit "Greek Yogurt" in the food list (change calories), then delete it
   entirely (per P2).
4. Re-sync. **Expected**: the previously-synced row in the per-date tab from
   step 2 is unchanged — same literal values as before (FR-011, SC-004).
5. Confirm the totals row (row 3) for that date still sums correctly from the
   per-entry columns, matching the dashboard's daily totals.

---

## Backfill Verification (FR-013, edge case)

1. On a pre-068 build, log a meal entry, then upgrade the app to a build
   containing the `V6FoodEntryNutritionSnapshot` migration.
2. After upgrade, view the pre-existing entry on the dashboard. **Expected**:
   its nutrition values and contribution to daily totals are unchanged from
   before the upgrade (backfilled from the food list's current values).
