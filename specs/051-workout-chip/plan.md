# Implementation Plan: Dashboard Workout Chip

**Branch**: `051-workout-chip` | **Date**: 2026-06-07 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/051-workout-chip/spec.md`

## Summary

Move the "Add Workout" standalone `Button` into the existing chip group on the dashboard layout as a `Chip` widget placed after the Weight chip, then wire its click listener to the same `AddWorkoutActivity` intent the button used.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Material Design Components (Chip — already on classpath)
**Storage**: N/A — purely UI change, no new persistence
**Testing**: JUnit 4 (unit), Espresso (UI)
**Target Platform**: Android (existing app)
**Project Type**: Mobile app
**Performance Goals**: N/A
**Constraints**: Chip must use same style as existing chips (`Widget.MaterialComponents.Chip.Choice`)
**Scale/Scope**: Two files changed: `activity_dashboard.xml`, `DashboardActivity.java`

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — Given/When/Then scenarios | ✅ PASS | spec.md has 4 acceptance scenarios |
| Single Responsibility | ✅ PASS | No new classes; click handler stays in Activity |
| TDD | ✅ PASS | Espresso test written before implementation |
| Complexity justified | ✅ PASS | Simplest possible change — remove one view, add another |

No violations to justify.

## Project Structure

### Documentation (this feature)

```text
specs/051-workout-chip/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # N/A — no entities
├── quickstart.md        # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (files changed)

```text
app/src/main/res/layout/activity_dashboard.xml   # Remove btnAddWorkout Button, add chipDashWorkout Chip
app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java  # Swap btnAddWorkout → chipDashWorkout
app/src/androidTest/java/com/nutritrack/app/ui/DashboardActivityTest.java  # Espresso test
app/src/main/res/values/strings.xml              # Add add_workout_chip_label string
```

**Structure Decision**: Single-project Android app, existing file structure unchanged.

## Complexity Tracking

No violations — no entry needed.
