# Implementation Plan: Green Toolbar with Back Navigation on Manage Food List Screen

**Branch**: `066-manage-food-toolbar` | **Date**: 2026-06-13 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/066-manage-food-toolbar/spec.md`

## Summary

Enable the system action bar's back-arrow (up button) on `ManageFoodListActivity` so the screen matches the green toolbar + back-navigation style already present on `MealDetailActivity` and other detail screens. The activity already inherits a green action bar from the app theme; only `setDisplayHomeAsUpEnabled(true)` and a `onOptionsItemSelected` home-button handler are needed. No new files, no new dependencies, no layout changes.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK `AppCompatActivity`, `ActionBar` (existing — no new deps)
**Storage**: N/A — purely UI change, no data persistence
**Testing**: Espresso (instrumented UI test for visual/interaction verification); JUnit 4 (no meaningful unit test for action bar enablement)
**Target Platform**: Android
**Performance Goals**: N/A — single method call, no perceptible overhead
**Constraints**: Must match existing green style from `AppTheme`; no additional toolbar icons or menus
**Scale/Scope**: 1 modified file (`ManageFoodListActivity.java`); no new files

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| BDD scenarios written first | ✅ Pass | spec.md has Given/When/Then for toolbar appearance, back tap, and device back button |
| SOLID compliance | ✅ Pass | Adding behavior to existing `onCreate()` / `onOptionsItemSelected()` — no new responsibilities introduced |
| TDD approach | ✅ Pass (limited) | Action bar enablement cannot be unit tested; Espresso instrumented test documents the acceptance scenario. Unit test not applicable for this change. |
| Single Responsibility | ✅ Pass | Navigation wiring in Activity is its existing responsibility |
| No new dependencies | ✅ Pass | `AppCompatActivity.getSupportActionBar()` is already on the classpath |

**Post-design re-check**: All gates pass. Two-line UI wiring with no architectural impact.

## Project Structure

### Documentation (this feature)

```text
specs/066-manage-food-toolbar/
├── plan.md              # This file
├── spec.md              # Feature specification
├── research.md          # Phase 0 decisions
├── data-model.md        # Phase 1 entities
├── quickstart.md        # Phase 1 integration scenarios
├── checklists/
│   └── requirements.md  # Spec quality checklist (all pass)
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
└── ui/
    └── ManageFoodListActivity.java    # MODIFIED — enable up button + handle home tap
```

**Structure Decision**: Single-file change. No new classes, no layout changes, no string resources (label already set in AndroidManifest via `android:label="Manage Food List"`).

## Complexity Tracking

> No Constitution Check violations. Section left intentionally minimal.

Purely additive wiring of existing SDK capability already used by `MealDetailActivity`.
