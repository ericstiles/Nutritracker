# Research: Net Carbs Auto-Calculate

**Branch**: `017-net-carbs-auto-calculate`

## Finding 1: Feature Already Implemented

`setupNetCarbsAutoCompute()` in `AddFoodToListActivity` (lines 204–229) already implements the full spec:
- `TextWatcher` on both `editCarbohydrates` and `editFiber`
- `afterTextChanged` calculates `Math.max(0, carbs - fiber)` and sets `editNetCarbs`
- Guards against empty/invalid fields (returns early if either is empty)
- Uses `formatValue()` for consistent decimal display

## Finding 2: Existing Test Coverage

`AddFoodToListActivityTest` already contains 4 tests for this feature:
1. `netCarbs_calculatesFromCarbsMinusFiber` — SC-001, FR-001 ✓
2. `netCarbs_recalculatesWhenFiberChanges` — FR-001 ✓
3. `netCarbs_floorsAtZeroWhenFiberExceedsCarbs` — FR-003 ✓
4. `netCarbs_manualOverridePreservedUntilNextCarbsChange` — FR-002, FR-005 ✓

## Finding 3: Coverage Gaps for 80% Requirement

The following acceptance scenarios from spec.md lack dedicated tests:
- **Scenario 3**: Carbohydrates change recalculates (covered implicitly by scenario 1, but no explicit test for changing carbs after fiber is set)
- **Scenario 6**: Net Carbs unchanged when either field is empty — no test exists
- **Decimal values**: Edge case noted in spec — no test exists

**Decision**: Add 3 more tests to reach comprehensive coverage of all 6 acceptance scenarios and edge cases.

## Finding 4: No Code Changes Required

The implementation is complete. This feature run adds tests only.
