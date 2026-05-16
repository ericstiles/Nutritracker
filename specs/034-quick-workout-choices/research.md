# Research: Add Quick Workout Choices

**Date**: 2026-05-14

## Decision: Reuse COUNT input kind from Burpees (033)

**Decision**: Both new workout types use `WorkoutInputKind.COUNT` — identical to Burpees.

**Rationale**: `AddWorkoutActivity` already switches on `WorkoutInputKind` to configure the input field (integer keyboard, zero-rejection validation). Adding `COUNT` types to the enum automatically inherits all of this behavior at zero implementation cost.

**Alternatives considered**: A new `WorkoutInputKind.REP_COUNT` — rejected because it would require changes to `AddWorkoutActivity` switch statements with no behavioral difference. YAGNI.

## Decision: No new files required

**Decision**: Touch only `WorkoutType.java` (production) and `WorkoutTypeTest.java` / `AddWorkoutActivityTest.java` (tests).

**Rationale**: The feature is purely additive at the enum level. The entire stack (UI, repository, sheet serialization) is already generic over `WorkoutType` values.

## Decision: Type labels

**Decision**: Labels are "Quick Rep Pushup" and "Quick Rep Light Squat" (as clarified in spec session 2026-05-14).

**Rationale**: User confirmed: remove "10" from the type name, keep the count as a user-entered integer field.
