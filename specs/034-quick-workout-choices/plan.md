# Implementation Plan: Add Quick Workout Choices

**Branch**: `034-quick-workout-choices` | **Date**: 2026-05-14 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/034-quick-workout-choices/spec.md`

## Summary

Add two new workout types — "Quick Rep Pushup" and "Quick Rep Light Squat" — to the `WorkoutType` enum with `COUNT` input kind, matching the Burpees pattern. No other layers require changes; `AddWorkoutActivity` and `SheetsWorkoutRepository` already handle `COUNT` types generically.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK, Material Design Components (existing — no new deps)
**Storage**: Google Sheets remote — "Workouts" tab (pre-existing, no column changes)
**Testing**: JUnit 5 (migrated in 030), Mockito 5.8.0
**Target Platform**: Android
**Project Type**: Mobile app
**Performance Goals**: N/A — enum addition has no performance impact
**Constraints**: Must not break existing workout types
**Scale/Scope**: 2 new enum constants; 1 test file update

## Constitution Check

| Gate | Status | Notes |
|------|--------|-------|
| BDD scenarios present | PASS | User Stories 1 & 2 in spec with full Given/When/Then |
| SOLID — Open/Closed | PASS | WorkoutType enum is extended, not modified (new constants) |
| SOLID — Single Responsibility | PASS | No new classes; enum addition is self-contained |
| TDD required | PASS | Tests written before implementation per workflow |
| No new complexity without justification | PASS | Smallest possible change — 2 enum constants |

## Project Structure

### Documentation (this feature)

```text
specs/034-quick-workout-choices/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (files changed)

```text
app/src/main/java/com/nutritrack/app/model/
└── WorkoutType.java                  ← add 2 enum constants

app/src/test/java/com/nutritrack/app/model/
└── WorkoutTypeTest.java              ← update count assertion + add 2 tests

app/src/test/java/com/nutritrack/app/ui/
└── AddWorkoutActivityTest.java       ← add 2 tests for new types
```

**Structure Decision**: Single Android project, single source module. Feature touches only the model enum and its tests — no new files required.

## Complexity Tracking

No constitution violations. No complexity justification needed.
