# Quickstart: Fix Add Food to List Sheets Column Mapping

**Feature**: 069-fix-add-food-sheets-columns | **Date**: 2026-06-15

Manual verification steps for both user stories. Assumes Google Sheets sync is configured
and reachable, and the connected spreadsheet's "List" tab has the standard header row
(A:Q — Name, Category, ServingSize, Default, Measurement, Calories, FatCalories, Protein,
TotalFat, SatFat, NetCarbs, Carbohydrates, Fiber, Sugar, Cholesterol, Sodium, Potassium).

## Prerequisites

- App installed and signed in with Google Sheets sync configured.
- Access to the connected Google Sheet to inspect the "List" tab directly.

---

## User Story 1 (P1) — Add a new food with full nutrition data

1. Open "Add Food to List".
2. Enter a unique name (e.g., "QA Test Food 069"), category (e.g., "Snacks"), serving size
   (e.g., 50), measurement unit (e.g., "g"), and distinct non-zero values for every
   nutrition field: calories, protein, total fat, saturated fat, net carbs, carbohydrates,
   fiber, sugar, cholesterol, sodium, potassium.
3. Save.
4. Open the connected Google Sheet's "List" tab. **Expected**: a new row appears with every
   entered value under its correct column header (A:Q) — including Category (B), Total Fat
   (I), Saturated Fat (J), Net Carbs (K), Sugar (N), Cholesterol (O), Sodium (P), and
   Potassium (Q), none of which were previously written (FR-001, SC-001, SC-002).
5. Verify Fat Calories (column G) equals Total Fat × 9, and Default Serving (column D)
   equals the entered Serving Size (column C) (FR-002, FR-003).
6. Trigger a food list refresh/sync on the device (or a second device subscribed to the
   same spreadsheet). **Expected**: "QA Test Food 069" appears in the local food list with
   the same nutrition values entered in step 2 (FR-005, FR-006).
7. Log a meal entry using "QA Test Food 069". **Expected**: the entry's nutrition totals
   (including total fat, sodium, potassium) match the values entered in step 2, with no
   manual correction needed (SC-003).

---

## User Story 2 (P2) — Add a food leaving optional fields blank

1. Open "Add Food to List".
2. Enter a unique name, serving size, measurement unit, and calories — leave several
   nutrition fields (e.g., sugar, cholesterol, sodium, potassium) blank/zero.
3. Save.
4. Open the connected Google Sheet's "List" tab. **Expected**: the new row shows `0` in
   the columns corresponding to the fields left blank (N, O, P, Q), and correct non-zero
   values in the columns for fields that were entered — no values are shifted into
   neighboring columns (FR-004).

---

## Regression check — legacy rows

1. Open the "List" tab and locate a row written before this fix (9 or 10 columns).
2. Trigger a food list refresh/sync. **Expected**: the legacy food still appears correctly
   in the local food list with its existing (pre-fix) nutrition values — unchanged
   (backward compatibility, see `research.md` Decision 3).
