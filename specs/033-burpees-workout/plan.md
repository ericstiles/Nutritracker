# Implementation Plan: Add Burpees to Workout Choices

**Branch**: `033-burpees-workout` | **Date**: 2026-04-25 | **Spec**: [spec.md](spec.md)  
**Input**: Feature specification from `/specs/033-burpees-workout/spec.md`

## Summary

Add Burpees as a selectable workout type in `AddWorkoutActivity`. Burpees uses a new `COUNT` input kind (integer-only, no decimals) added to `WorkoutInputKind`. The `WorkoutType` enum gains a `BURPEES` entry. `AddWorkoutActivity` gains a `COUNT` branch in its input-field switch and zero-value validation. No schema or sheet-column changes are required.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)  
**Primary Dependencies**: Android SDK, Material Design Components (existing), Google Sheets API v4 (existing — no new deps)  
**Storage**: Google Sheets remote — "Workouts" tab (pre-existing, no column changes)  
**Testing**: JUnit Jupiter 5.10.2, Mockito 5.8.0  
**Target Platform**: Android  
**Project Type**: mobile-app  
**Performance Goals**: N/A — enum addition only  
**Constraints**: Burpees count must be a positive integer (no decimals, no zero)  
**Scale/Scope**: Two enum files + one activity method + one string resource + tests

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD | PASS | spec.md has Given/When/Then scenarios for all 5 acceptance criteria |
| SOLID — Open/Closed | PASS | Extending enums by adding a new value; existing cases untouched |
| SOLID — Single Responsibility | PASS | COUNT handling added to existing input-kind switch; no new class needed |
| TDD | PASS | Tests written before implementation per task plan |
| Conventional Commits | PASS | All commits use wrapper scripts |

## Project Structure

### Documentation (this feature)

```text
specs/033-burpees-workout/
├── plan.md              ← this file
├── research.md          ← Phase 0 output
├── data-model.md        ← Phase 1 output
├── quickstart.md        ← Phase 1 output
└── tasks.md             ← Phase 2 output (/speckit.tasks)
```

### Source Code (affected files)

```text
app/src/main/java/com/nutritrack/app/model/
├── WorkoutInputKind.java        ← add COUNT
└── WorkoutType.java             ← add BURPEES("Burpees", COUNT)

app/src/main/java/com/nutritrack/app/ui/
└── AddWorkoutActivity.java      ← add COUNT case + zero validation

app/src/main/res/values/
└── strings.xml                  ← add workout_label_count string

app/src/test/java/com/nutritrack/app/model/
├── WorkoutTypeTest.java         ← add BURPEES test
└── WorkoutEntryTest.java        ← add BURPEES entry test

app/src/test/java/com/nutritrack/app/ui/
└── AddWorkoutActivityTest.java  ← add COUNT input kind and zero-rejection tests
```
