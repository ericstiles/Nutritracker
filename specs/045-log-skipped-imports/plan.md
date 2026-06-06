# Implementation Plan: Log Skipped Food List Imports

**Branch**: `045-log-skipped-imports` | **Date**: 2026-06-05 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/045-log-skipped-imports/spec.md`

## Summary

When `FoodListDao.importBatch()` skips a food list entry due to a duplicate name conflict (`CONFLICT_IGNORE`), emit `Log.i` with the item name so developers can identify silently-dropped items in logcat. Add a unit test asserting the correct inserted count when skips occur.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)  
**Primary Dependencies**: `android.util.Log` (already on classpath — no new dependencies)  
**Storage**: SQLite via existing `FoodListDao` — no schema changes  
**Testing**: JUnit 4 + Mockito (existing test infrastructure)  
**Target Platform**: Android  
**Project Type**: Mobile app  
**Performance Goals**: N/A — single `Log.i` call per skipped item  
**Constraints**: No new dependencies; change confined to `FoodListDao.importBatch()`  
**Scale/Scope**: One method, one new constant, one new import, one new test

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — Given/When/Then scenarios | PASS | Three scenarios defined in spec |
| SOLID — Single Responsibility | PASS | Change stays within `FoodListDao`; no new layer |
| SOLID — Open/Closed | PASS | No existing interfaces modified |
| TDD — Failing test first | REQUIRED | Write test before adding `Log.i` |
| Complexity justified | PASS | Simplest possible change; no new abstractions |

**Gate result**: PASS — proceed to Phase 0.

## Project Structure

### Documentation (this feature)

```text
specs/045-log-skipped-imports/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output (N/A — no schema changes)
├── quickstart.md        # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/db/
└── FoodListDao.java          # Add TAG constant, Log import, Log.i in importBatch()

app/src/test/java/com/nutritrack/app/db/
└── FoodListDaoTest.java      # Add skip-path test
```
