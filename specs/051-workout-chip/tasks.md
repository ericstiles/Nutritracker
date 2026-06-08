# Tasks: Dashboard Workout Chip

**Input**: Design documents from `/specs/051-workout-chip/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, quickstart.md ✅

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to
- Include exact file paths in descriptions

---

## Phase 1: Setup

**Purpose**: No new infrastructure needed — all dependencies already present.

*(No setup tasks — Material Design Chip is already on the classpath.)*

---

## Phase 2: User Story 1 — Workout Chip in Chip Group (P1)

**Story goal**: Replace the standalone "Add Workout" button with a chip in the existing chip group above the date selector, wired to the same workout logging flow.

**Independent test criteria**: Open the dashboard; `chipDashWorkout` is visible in the chip group; `btnAddWorkout` does not exist; tapping the chip launches `AddWorkoutActivity`.

- [X] T001 [US1] Add `chipDashWorkout` Chip after `chipDashRecipes` in the chip group LinearLayout in `app/src/main/res/layout/activity_dashboard.xml`, using `style="@style/Widget.MaterialComponents.Chip.Choice"`, `android:checkable="false"`, `android:text="@string/add_workout_button"`, `android:layout_width="match_parent"`
- [X] T002 [US1] Remove the `<Button android:id="@+id/btnAddWorkout" ...>` block from `app/src/main/res/layout/activity_dashboard.xml`
- [X] T003 [P] [US1] In `DashboardActivity.showDashboard()`, replace `Button btnAddWorkout = findViewById(R.id.btnAddWorkout)` and its `setOnClickListener` with `Chip chipDashWorkout = findViewById(R.id.chipDashWorkout)` wired to the same `AddWorkoutActivity` intent with `EXTRA_DATE` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`
- [X] T004 [P] [US1] Write Espresso test `shouldShowWorkoutChipAndNoStandaloneButton` in `app/src/androidTest/java/com/nutritrack/app/ui/DashboardActivityTest.java` that verifies `chipDashWorkout` is displayed and `btnAddWorkout` does not exist

---

## Phase 3: Polish & Cross-Cutting Concerns

- [X] T005 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew lint` and fix any new warnings introduced by this change

---

## Dependencies

```
T001 → T002 → T003  (layout changes must precede Java wiring)
T004  (can run after T001 layout changes; parallel with T003)
T005  (after all implementation tasks complete)
```

## Parallel Execution

T003 and T004 can run in parallel after T001 and T002 are complete (different files).

## Implementation Strategy

MVP = all tasks (feature is a single user story; fully deliverable in one pass).

Suggested order: T001 → T002 → T003 → T004 → T005
