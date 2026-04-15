# Quickstart: Fix Food Insert — Populate Default Column

**Branch**: `025-fix-food-default-col` | **Date**: 2026-04-14

## What changed (and why)

The Google Sheets "List" tab has a new column D titled "Default". The app's food-row write code was not updated to include this column. This fix inserts the `servingSize` value at column D in every food row written to the sheet.

## Two-line summary of the fix

1. **`NewFoodListEntry.toRowValues()`** — insert `servingSize` at index 3 (column D), shifting all subsequent values right.
2. **`SheetsEntryRepository.addFoodToList()`** — change range from `"List!A:P"` to `"List!A:Q"`.

## What does NOT change

- `SheetsFoodRepository.parseRow()` — already reads Default at the correct index.
- `FoodListCache` — auto-refreshed after each insert; no manual changes needed.
- Add-food UI, validation logic, navigation — unaffected.

## Scope note: edit flow

`updateFoodInList()` is scaffolded in `SheetsEntryRepository` for completeness (FR-002), but no edit UI exists yet. A future spec will wire the UI.

## TDD approach

For each task:
1. Write a failing test that asserts the new behavior.
2. Run the test — verify RED.
3. Implement the minimum change.
4. Run the test — verify GREEN.
5. Refactor and re-verify.

### Key test cases

| Test | What it asserts |
|------|----------------|
| `toRowValues_includesDefaultColumnAtIndexThree` | Index 3 of the returned list equals `servingSize` |
| `toRowValues_measurementIsAtIndexFour` | Index 4 equals `measurement` (not Default) |
| `toRowValues_returnsSeventeenValues` | List size is 17 |
| `addFoodToList_usesRangeListAToQ` | Range string passed to Sheets API is `"List!A:Q"` |
