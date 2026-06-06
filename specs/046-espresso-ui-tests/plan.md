# Implementation Plan: Automated Espresso UI Testing with Emulator

**Branch**: `046-espresso-ui-tests` | **Date**: 2026-06-05 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/046-espresso-ui-tests/spec.md`

## Summary

Establish a verified passing Espresso/instrumented test workflow against the Android emulator. Work is in two parts: (1) confirm the existing `SqliteRepositoryIntegrationTest` passes cleanly, annotating any credential-requiring tests with `@Ignore`; (2) replace placeholder `assertTrue(true)` tests in `DashboardActivityTest` with a real Espresso smoke test that launches an activity and asserts at least one UI element is visible.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)  
**Primary Dependencies**: Espresso 3.7.0, AndroidJUnit4, `ActivityScenario` (already in `build.gradle`)  
**Storage**: In-memory SQLite via `SQLiteDatabase.create(null)` for integration tests — no on-device file required  
**Testing**: `./gradlew connectedAndroidTest` — requires connected emulator (AVD `NutriTrack_API34`)  
**Target Platform**: Android (API 34 emulator)  
**Project Type**: Mobile app — instrumented (on-device) test suite  
**Performance Goals**: Full suite completes within 5 minutes on a warm emulator  
**Constraints**: No Google account or network required; all passing tests must be self-contained  
**Scale/Scope**: 11 existing `androidTest/` files; add 1 real Espresso assertion; `@Ignore` credential-dependent tests

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — Given/When/Then scenarios | PASS | Two stories with acceptance scenarios in spec |
| SOLID — Single Responsibility | PASS | Changes are test-only; no production code altered |
| TDD — Failing test first | N/A | This feature IS the test infrastructure; the "test" is running `connectedAndroidTest` |
| Complexity justified | PASS | No new abstractions; minimal change to existing test files |

**Gate result**: PASS — proceed to Phase 0.

## Project Structure

### Documentation (this feature)

```text
specs/046-espresso-ui-tests/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output (N/A — no schema changes)
├── quickstart.md        # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (repository root)

```text
app/src/androidTest/java/com/nutritrack/app/
├── db/
│   └── SqliteRepositoryIntegrationTest.java   # Verify passes; no changes expected
├── repository/
│   └── SheetsEntryRepositoryIntegrationTest.java  # Verify passes; tests pure model logic
└── ui/
    ├── DashboardActivityTest.java              # Replace assertTrue(true) with real Espresso assertion
    └── MainActivityTest.java                  # Audit; add @Ignore if credential-dependent
```
