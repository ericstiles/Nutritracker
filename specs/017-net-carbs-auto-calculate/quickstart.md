# Quickstart: Net Carbs Auto-Calculate

## What This Feature Does

On the Add to Food List page, the Net Carbs field auto-calculates as `Carbohydrates − Fiber` whenever either field changes. Net Carbs is clamped to 0 minimum. The field remains manually editable.

## How to Verify

1. Build and install: `bin/redeploy`
2. Navigate to Add to Food List
3. Enter `27` in Carbohydrates → Net Carbs does not change yet (Fiber is empty)
4. Enter `3` in Fiber → Net Carbs updates to `24`
5. Change Fiber to `30` → Net Carbs updates to `0` (not negative)
6. Manually type `10` in Net Carbs → value is preserved
7. Change Carbohydrates to `50` → Net Carbs recalculates to `20` (overriding manual value)

## Files Changed

| File | Change |
|------|--------|
| `app/src/androidTest/java/com/nutritrack/app/ui/AddFoodToListActivityTest.java` | Add 3 tests for missing coverage (decimal, empty-field guard, carbs-change recalculate) |
