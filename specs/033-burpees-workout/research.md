# Research: Add Burpees to Workout Choices

**Feature**: 033-burpees-workout  
**Date**: 2026-04-25

## Decision: COUNT Input Kind

**Decision**: Add `COUNT` as a new `WorkoutInputKind` enum value.  
**Rationale**: The existing kinds (`MILES`, `MINUTES`, `TEXT`) do not map cleanly to repetition counts. COUNT signals integer-only input with no decimal flag, matching the spec requirement that the field accepts only whole numbers.  
**Alternatives considered**: Reusing `MINUTES` (integer, but semantically wrong); reusing `TEXT` (would lose integer keyboard constraint). Both rejected.

## Decision: Android InputType for COUNT

**Decision**: Use `InputType.TYPE_CLASS_NUMBER` (no `TYPE_NUMBER_FLAG_DECIMAL`) for COUNT input fields.  
**Rationale**: `TYPE_CLASS_NUMBER` alone restricts the soft keyboard to digits only, preventing decimal entry at the input-method level — satisfying FR-002 without client-side parsing.  
**Alternatives considered**: `numberDecimal` with a parse-time decimal check — rejected as more complex and allows decimal characters to appear in the field before validation.

## Decision: Zero Validation Placement

**Decision**: Validate zero at save time inside `onSaveClicked()`, using the selectedType's inputKind to branch.  
**Rationale**: The spec requires zero to be rejected (FR-005 / edge case note). The existing empty-string check runs first; zero is checked only for `COUNT` kind since miles and minutes allow zero implicitly. Keeps validation co-located with existing save logic.  
**Alternatives considered**: Validating in `TextWatcher` on each keystroke — rejected as overly complex for a single edge case.

## Decision: No Schema Changes

**Decision**: The "Workouts" sheet stores the count as a plain integer string in the existing `value` column.  
**Rationale**: `WorkoutEntry` already stores value as `String`. The integer is formatted as `String.valueOf(int)` or directly from `EditText.getText()`, which produces the digit string without decimals. No column additions needed.
