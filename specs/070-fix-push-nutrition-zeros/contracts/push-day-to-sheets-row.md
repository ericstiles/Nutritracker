# Contract: Daily Sheet Tab Row Written by `pushDayToSheets`

**Feature**: 070-fix-push-nutrition-zeros | **Date**: 2026-06-15

## Scope

Defines the contract for the row written to `{date}!B{row}:O{row}` for each `SheetEntry` when
`SheetsEntryRepository.pushDayToSheets(date, entries)` is called (Dashboard "Push" button).
This contract is unchanged in column layout from the existing (zero-nutrition) behavior — only
the *values* written change from `0` to real totals.

## Inputs

- `SheetEntry` (from `FoodEntryDao.getByDate(date)` via `SqliteEntryRepository.getEntries(date)`),
  fully populated per [data-model.md](../data-model.md).

## New function: `buildEntryRowValues(SheetEntry entry)`

**Signature**: `static List<Object> buildEntryRowValues(SheetEntry entry)` (package-private,
in `SheetsEntryRepository`, alongside the existing `buildEntryRowValues(FoodEntry entry)`).

**Output**: 14-element `List<Object>`, in this exact order:

```
[ entry.getFoodName(),          // B
  entry.getServingCount(),      // C
  entry.getCaloriesTotal(),      // D
  entry.getFatCaloriesTotal(),   // E
  entry.getProteinTotal(),       // F
  entry.getTotalFatTotal(),      // G
  entry.getSatFatTotal(),        // H
  entry.getCarbohydratesTotal(), // I
  entry.getNetCarbsTotal(),       // J
  entry.getFiberTotal(),          // K
  entry.getSugarTotal(),          // L
  entry.getCholesterolTotal(),    // M
  entry.getSodiumTotal(),          // N
  entry.getPotassiumTotal() ]      // O
```

No multiplication is performed in this function — `SheetEntry`'s `*Total` fields are already
totals (per-serving × serving count), computed by `FoodEntryDao.getByDate()`.

## `pushDayToSheets(String date, List<SheetEntry> entries)`

**Behavior change**: For each `SheetEntry entry` in `entries`, the row written to
`{date}!B{row}:O{row}` MUST be `buildEntryRowValues(entry)` (the new `SheetEntry` overload).
The previous behavior — `insertEntry(new FoodEntry(entry.getFoodName(),
entry.getServingCount(), entry.getMealCategory()), date)`, which always produced zeros for
columns D:O — MUST be removed.

**Unchanged**: tab deletion/recreation, meal-section row placement (`findInsertRow`/
`insertBlankRow`), and the `EntryRepository.insertEntry(FoodEntry, String)` public method
signature/behavior (still used by `SqliteEntryRepository` and any other callers).

## Example

Given a `SheetEntry` with `foodName="Banana"`, `servingCount=2`, `caloriesTotal=210`,
`proteinTotal=2.6`, `sodiumTotal=2`, `potassiumTotal=890` (and other totals similarly non-zero,
each = per-serving value × 2):

`buildEntryRowValues(entry)` →
`["Banana", 2.0, 210.0, ..., 2.6, ..., 2.0, 890.0]` (14 elements, D:O all non-zero matching the
2×-scaled per-serving snapshot).
