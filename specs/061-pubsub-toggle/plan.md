# Implementation Plan: Pub/Sub Real-Time Sync Toggle

**Branch**: `061-pubsub-toggle` | **Date**: 2026-06-13 | **Spec**: [spec.md](spec.md)  
**Input**: Feature specification from `/specs/061-pubsub-toggle/spec.md`

## Summary

Adds a "Real-time sync" switch to the Settings screen backed by a boolean SharedPreference (`"pubsub_enabled"`, default `true`). When the user turns it Off, `DashboardActivity` immediately stops the Pub/Sub subscriber; all outgoing publish call sites (`FoodDetailActivity`, `EditEntryActivity`, `MealDetailActivity`) skip the publish. Turning it On restarts the subscriber immediately from `onActivityResult`. The preference persists across restarts via the existing `"nutritrack_settings"` SharedPreferences file. Manual push/pull is unaffected.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)  
**Primary Dependencies**: `androidx.appcompat.widget.SwitchCompat` (already on classpath via Material Components) — no new dependencies  
**Storage**: SharedPreferences (`"nutritrack_settings"`, existing file) — new key `"pubsub_enabled"` (boolean, default `true`)  
**Testing**: JUnit 4, Robolectric (existing)  
**Target Platform**: Android (min SDK per existing project)  
**Project Type**: Mobile app  
**Performance Goals**: Toggle state read is synchronous and instant; no perceptible latency  
**Constraints**: Must not affect manual push/pull operations (FR-009); default must preserve existing behaviour (FR-007)  
**Scale/Scope**: Single preference key, 1 new UI control, guards added to 4 call sites

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| BDD scenarios written first | ✅ Pass | spec.md has Given/When/Then for US1 and US2 |
| SOLID compliance | ✅ Pass | New helpers on `SettingsActivity` are pure static accessors (SRP); no cross-layer dependency introduced |
| TDD approach | ✅ Pass | Tests written before implementation per constitution |
| Single Responsibility | ✅ Pass | `SettingsActivity` stores the pref; `DashboardActivity` controls the lifecycle; call sites guard publishes |
| No new dependencies | ✅ Pass | `SwitchCompat` is already on classpath |

**Post-design re-check**: All gates pass. The implementation is minimal — a single boolean pref read at existing guard points. No architectural violations.

## Project Structure

### Documentation (this feature)

```text
specs/061-pubsub-toggle/
├── plan.md              # This file
├── spec.md              # Feature specification
├── research.md          # Phase 0 decisions
├── data-model.md        # Phase 1 preference key and UI changes
├── quickstart.md        # Phase 1 integration scenarios
├── checklists/
│   └── requirements.md  # Spec quality checklist (all pass)
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
└── ui/
    ├── SettingsActivity.java     # MODIFIED — isPubSubEnabled(), setPubSubEnabled(), switch binding
    ├── DashboardActivity.java    # MODIFIED — startSubscriber() guard, onActivityResult toggle handling
    ├── FoodDetailActivity.java   # MODIFIED — publishMealChange() guard
    ├── EditEntryActivity.java    # MODIFIED — publishMealChange() guard
    └── MealDetailActivity.java   # MODIFIED — publishMealChange() guard

app/src/main/res/layout/
└── activity_settings.xml         # MODIFIED — add SwitchCompat row

app/src/test/java/com/nutritrack/app/ui/
└── SettingsActivityTest.java     # NEW — unit tests for isPubSubEnabled() / setPubSubEnabled()
```

**Structure Decision**: Single Android project. All changes are modifications to existing files in the `ui` package. One new test file. No new packages or modules.

## Complexity Tracking

> No Constitution Check violations. Section left intentionally minimal.

Feature is deliberately minimal: one preference key, one switch, guards at existing call sites.
