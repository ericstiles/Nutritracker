# Quickstart: Log Skipped Food List Imports

**Branch**: `045-log-skipped-imports`

## What this feature does

Adds a `Log.i` statement inside `FoodListDao.importBatch()` that fires whenever a food list item is silently skipped due to a duplicate name. Developers can filter logcat by `FoodListDao` to see exactly which items were dropped during an import.

## Files to change

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/db/FoodListDao.java` | Add `TAG` constant, `android.util.Log` import, `Log.i` in skip branch |
| `app/src/test/java/com/nutritrack/app/db/FoodListDaoTest.java` | Add test for skip path |

## Implementation sketch

In `FoodListDao.importBatch()`, the existing skip branch:

```java
if (rowId != -1) {
    inserted++;
}
```

becomes:

```java
if (rowId != -1) {
    inserted++;
} else {
    Log.i(TAG, "Skipped import: " + entry.getName());
}
```

A class-level constant is added:

```java
private static final String TAG = "FoodListDao";
```

## Verifying the change

1. Run `./gradlew test` — all existing tests must pass.
2. Trigger an import from SettingsActivity with a duplicate item in the sheet.
3. Filter logcat: `adb logcat -s FoodListDao` — the skipped item name should appear.

## TDD order

1. Write a failing test in `FoodListDaoTest` that inserts the same item twice and asserts `importBatch` returns `1` (not `2`).
2. Confirm the test fails (it should already pass on count — add a log capture assertion or shadow log check if the test framework supports it).
3. Add the `Log.i` call.
4. Confirm all tests pass.
