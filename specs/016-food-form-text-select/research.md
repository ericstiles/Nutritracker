# Research: Food Form Text Select-All on Focus

**Branch**: `016-food-form-text-select`

## Finding 1: Feature is Partially Already Implemented

**Decision**: The numeric fields already have select-all on focus via `applyNumericFilters()` in `AddFoodToListActivity` (lines 128–130). The implementation uses `v.post(() -> ((EditText) v).selectAll())` — the `post()` ensures the selection runs after the focus event completes, which is the correct pattern on Android (without `post()`, the selection can be cleared by the system immediately after being set).

**What remains**: Three text fields are not covered: `editFoodName`, `editCategory`, `editMeasurement`.

**Rationale**: Extend the same pattern to a new `applyTextFieldSelectAll()` method that covers these three fields.

## Finding 2: Correct Android Pattern for Select-All on Focus

**Decision**: Use `setOnFocusChangeListener` with `v.post(() -> selectAll())`.

**Rationale**:
- `selectAll()` called directly in the focus listener can be overridden by the system touch event that caused the focus change, resulting in no visible selection.
- `v.post()` queues the `selectAll()` after the event is fully processed, ensuring the selection persists.
- This is the established pattern already used in this project for the numeric fields.

**Alternatives considered**:
- `android:selectAllOnFocus="true"` in XML — works for initial focus but may not trigger on re-focus on all Android versions. The programmatic approach is more reliable.
- `setSelectAllOnFocus(true)` API — same reliability concern on re-focus.

## Finding 3: No Impact on Existing TextWatchers

The `setupNetCarbsAutoCompute()` and `setupFatCaloriesAutoCompute()` TextWatchers on `editCarbohydrates`, `editFiber`, and `editTotalFat` are not affected — they fire on text changes, not focus changes. Adding a focus listener does not interfere.

## Finding 4: Test Strategy

**Decision**: Espresso instrumented tests for the UI behavior.

**Rationale**: Select-all-on-focus is a UI interaction that cannot be meaningfully unit tested — it requires a real View lifecycle. Espresso with `ViewActions.click()` to focus a field and `ViewAssertions` to verify selection state is the correct approach.

**Test location**: `app/src/androidTest/java/com/nutritrack/app/ui/AddFoodToListActivityTest.java`
