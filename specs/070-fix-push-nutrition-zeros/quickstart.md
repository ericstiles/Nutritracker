# Quickstart: Fix Push Button Writing Zero Nutrition Values to Sheets

**Feature**: 070-fix-push-nutrition-zeros | **Date**: 2026-06-15

Manual verification steps. Assumes Google Sheets sync is configured and reachable.

## Prerequisites

- App installed and signed in with Google Sheets sync configured.
- Access to the connected Google Sheet to inspect a daily date tab directly.

---

## User Story 1 (P1) — Push button writes real nutrition totals

1. On the Dashboard, log a food entry from the food list (e.g., "Banana") with a serving count
   greater than 1 (e.g., 2 servings), in any meal category.
2. Note the food's per-serving nutrition values (visible in "Manage Food List" or the food's
   detail screen) — Calories, Fat Calories, Protein, Total Fat, Sat Fat, Carbohydrates,
   Net Carbs, Fiber, Sugar, Cholesterol, Sodium, Potassium.
3. Tap "Push" on the Dashboard.
4. Open the connected Google Sheet and find today's date tab (e.g., the tab named like
   `6/15`). **Expected**: the row for "Banana" shows, in columns D through O, each nutrition
   value equal to the per-serving value from step 2 multiplied by the serving count from step
   1 — none of them are `0` (FR-001, FR-002, SC-001, SC-002).
5. Verify columns B (food name) and C (serving count) are still correct, as before (FR-003).

---

## User Story 2 — Multiple entries across meal categories

1. Log two more food entries today in different meal categories (e.g., one in "Breakfast", one
   in "Dinner"), each with distinct non-zero nutrition values.
2. Tap "Push".
3. Open today's date tab. **Expected**: each entry's row shows its own correct nutrition
   totals — no entry's values are duplicated onto another's row (FR-004).

---

## Regression check — re-push

1. Tap "Push" again on the same day (with the same entries, no new entries added).
2. Open today's date tab. **Expected**: the tab is rebuilt with the same correct, non-zero
   nutrition totals as before — no duplicate rows, no reversion to zeros (FR-005, Acceptance
   Scenario 3).

---

## Regression check — zero-value entry

1. If possible, log an entry for a food whose nutrition values are legitimately all zero (or
   were logged before nutrition snapshots existed).
2. Tap "Push".
3. Open today's date tab. **Expected**: that entry's row shows `0` in columns D:O — this is
   correct (zero is a valid value for that specific entry), distinct from the prior bug where
   *every* row was zero regardless of the entry's actual data (Edge Cases).
