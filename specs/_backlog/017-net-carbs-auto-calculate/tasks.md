# Tasks: Net Carbs Auto-Calculate

**Input**: `specs/_backlog/017-net-carbs-auto-calculate/spec.md`

---

## Implementation

- [X] T001 Add `setupNetCarbsAutoCompute()` to `AddFoodToListActivity`: attach a shared `TextWatcher` to both `editCarbohydrates` and `editFiber`; on `afterTextChanged`, compute `max(0, carbs - fiber)` and set `editNetCarbs`; return early if either field is empty or unparseable

## Tests

- [X] T002 Espresso tests in `AddFoodToListActivityTest.java` covering all 4 acceptance scenarios:
  - `netCarbs_calculatesFromCarbsMinusFiber` — 27 carbs, 3 fiber → 24
  - `netCarbs_recalculatesWhenFiberChanges` — change fiber 3→7 → 20
  - `netCarbs_floorsAtZeroWhenFiberExceedsCarbs` — 5 carbs, 10 fiber → 0
  - `netCarbs_manualOverridePreservedUntilNextCarbsChange` — manual edit persists until next Carbs/Fiber change

## Manual Verification

- [ ] T003 Open Add to Food List, enter 27 in Carbohydrates and 3 in Fiber — verify Net Carbs shows 24. Change Fiber to 7 — verify Net Carbs shows 20. Manually set Net Carbs to 99 — verify it stays 99 until Carbs/Fiber is changed again.
