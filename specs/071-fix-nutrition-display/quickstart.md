# Quickstart: Fix Nutrition Display Bugs

**Feature**: 071-fix-nutrition-display  
**Branch**: `071-fix-nutrition-display`

## Files to Change

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` | Expand `getByDate()` SELECT to include 12 nutrition columns; use 16-param SheetEntry constructor |
| `app/src/main/java/com/nutritrack/app/service/MealTotalsService.java` | Replace food-list name lookup with direct sum of SheetEntry totals |
| `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java` | Replace food-list lookup in `buildNutritionMap()` with SheetEntry totals |
| `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` | Fix `pushDayToSheets()` to derive per-serving nutrition from SheetEntry totals |

## Test Files to Add/Modify

| File | Change |
|------|--------|
| `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java` | Add `getByDate_includesNutritionSnapshot()` test |
| `app/src/test/java/com/nutritrack/app/service/MealTotalsServiceTest.java` | New file — test snapshot-based totals, empty food list, fiber ≠ satFat |
| `app/src/test/java/com/nutritrack/app/repository/SheetsEntryRepositoryTest.java` | Add `pushDayToSheets_preservesNutritionValues()` test |

## Run Tests

```bash
cd /Users/wilder/repo/spec-kit/ww-app-claude
JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew :app:testDebugUnitTest 2>&1 | tail -30
```

## TDD Workflow

1. Write failing test (RED) → run tests to confirm failure
2. Write minimal fix (GREEN) → run tests to confirm pass
3. Refactor if needed → run tests again

## Bug Fix Order

1. **Bug 1 first**: Fix `FoodEntryDao.getByDate()` — this unblocks all other fixes
2. **Bug 2**: Fix `MealTotalsService` (depends on Bug 1 for non-zero SheetEntry values)
3. **Bug 2b**: Fix `buildNutritionMap()` in MealDetailActivity
4. **Bug 3**: Fix `pushDayToSheets()` — independent of Bugs 1 and 2
5. **Bug 4**: Write test to pinpoint fiber=satFat source, then fix
