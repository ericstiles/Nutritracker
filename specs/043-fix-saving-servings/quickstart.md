# Quickstart: Fix Saving Servings

## Unit Test Scenarios

### FoodDetailActivity — Insert Flow

**SC-A** (regression: stepper saves correctly)
- Given a FoodDetailActivity with food defaultServings=1.0
- When user taps "+" twice (currentServings→1.5) and taps Insert
- Then the saved FoodEntry has servings=1.5

**SC-B** (bug fix: typed value saves correctly)
- Given a FoodDetailActivity with food defaultServings=1.0
- When user clears editServings and types "2.5" directly, then taps Insert
- Then the saved FoodEntry has servings=2.5

**SC-C** (validation: typed value below minimum)
- Given a FoodDetailActivity
- When user types "0.1" in editServings and taps Insert
- Then an inline error is shown and no entry is saved

**SC-D** (validation: empty field)
- Given a FoodDetailActivity
- When user clears editServings to empty and taps Insert
- Then an inline error is shown and no entry is saved

### EditEntryActivity — Edit Flow

**SC-E** (regression: stepper edit saves correctly)
- Given an EditEntryActivity with existing servings=1.0
- When user taps "+" once (currentServings→1.25) and taps Save
- Then the entry is updated to servings=1.25

**SC-F** (bug fix: typed edit value saves correctly)
- Given an EditEntryActivity with existing servings=1.0
- When user clears editServings and types "3.0" directly, then taps Save
- Then the entry is updated to servings=3.0

**SC-G** (validation: typed value below minimum in edit flow)
- Given an EditEntryActivity
- When user types "0.0" in editServings and taps Save
- Then an inline error is shown and the entry is NOT updated
