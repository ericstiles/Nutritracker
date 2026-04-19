# Quickstart: Food Default Serving Value

**Feature**: 029-food-default-serving
**Date**: 2026-04-19

---

## What Actually Needs to Change

US1 is already implemented. Only US2 requires code changes.

---

## Integration Scenario: Add a Food With a Custom Default Serving

### Setup
- Sign in and ensure the food list is loaded
- Navigate to the Add Food to List screen

### Steps
1. Fill in Food Name: "Eggs"
2. Fill in Category: "Protein"
3. Fill in Serving Size: `1`
4. Fill in Default Serving: `2` ← new field
5. Fill in Measurement: "egg"
6. Fill in Calories: `70`
7. Fill in all other required nutrition fields
8. Tap Save

### Expected Result
- Food saved successfully
- In the Google Sheet List tab, row for "Eggs" has: col C = `1`, col D = `2`
- When selecting "Eggs" from the meal chip flow, the stepper shows `2.0` (not `1.0`)

---

## Integration Scenario: Add a Food Without a Default Serving (Blank Field)

### Steps
1. Fill in all required fields, leave Default Serving blank
2. Tap Save

### Expected Result
- Food saved successfully
- In the Google Sheet List tab, col D = col C (serving size is mirrored to default)
- When selecting the food from the meal chip flow, the stepper shows the serving size value

---

## Verification Commands

```bash
# Verify no existing tests broken
./gradlew test

# Verify the new field exists in the layout
grep -n "editDefaultServings" app/src/main/res/layout/activity_add_food_to_list.xml

# Verify NewFoodListEntry has the new field
grep -n "defaultServings" app/src/main/java/com/nutritrack/app/model/NewFoodListEntry.java

# Verify toRowValues() uses it
grep -A5 "toRowValues" app/src/main/java/com/nutritrack/app/model/NewFoodListEntry.java
```

---

## Files to Change

| File | Change |
|------|--------|
| `app/src/main/res/layout/activity_add_food_to_list.xml` | Add `editDefaultServings` TextInputLayout after Serving Size |
| `app/src/main/java/.../model/NewFoodListEntry.java` | Add `defaultServings` field, update constructor, update `toRowValues()` |
| `app/src/main/java/.../ui/AddFoodToListActivity.java` | Wire up new field in `initViews()`, numeric filters, select-all, and `buildEntry()` |

## Files NOT to Change

| File | Reason |
|------|--------|
| `Food.java` | Already has `defaultServings` field |
| `FoodDetailActivity.java` | Already pre-fills from `food.getDefaultServings()` |
| `SheetsFoodRepository.java` | Already reads col D into `Food.defaultServings` |
| `FoodListCache.java` | Serializes Food objects via Gson — picks up new field automatically |
