# Implementation Plan: Date Navigation

**Branch**: `003-date-navigation` | **Date**: 2026-03-18 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/003-date-navigation/spec.md`

## Summary

Add back/forward arrow buttons flanking the date display and a "Today" button next to the calendar on the dashboard. Arrows navigate one day at a time; Today resets to the current date. All controls keep the selected date in sync.

## Technical Context

**Language/Version**: Java 8 (Android), Java 11 (build tooling)
**Primary Dependencies**: Material Design Components, Play Services Auth, Google Sheets API v4
**Storage**: N/A (date state is in-memory, existing date picker already works)
**Testing**: JUnit, Espresso (UI), Mockito (unit isolation)
**Target Platform**: Android
**Project Type**: Mobile app
**Performance Goals**: Date change + data refresh should feel instant (<1 second)
**Constraints**: Must not break existing calendar picker or date-dependent navigation to other screens
**Scale/Scope**: UI-only change on single screen (DashboardActivity)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD (Given/When/Then) | PASS | Spec has acceptance scenarios for all 3 user stories |
| Single Responsibility | PASS | Date navigation logic stays in DashboardActivity (UI concern) |
| Open/Closed | PASS | Adding controls to existing layout, not modifying existing logic |
| Liskov Substitution | N/A | No inheritance changes |
| Interface Segregation | N/A | No new interfaces |
| Dependency Inversion | N/A | Pure UI feature, no new dependencies |
| TDD (Red-Green-Refactor) | PASS | UI behavior testable with Espresso |
| YAGNI / Simplicity | PASS | Minimal change — 3 new buttons, reuse existing date handling |

## Project Structure

### Documentation (this feature)

```text
specs/003-date-navigation/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
└── tasks.md             # Phase 2 output (via /speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
└── ui/
    └── DashboardActivity.java       # MODIFIED: add arrow + Today button handlers

app/src/main/res/layout/
└── activity_dashboard.xml           # MODIFIED: add arrow buttons + Today button

app/src/main/res/drawable/
├── ic_arrow_back.xml                # NEW (or use existing Material icon)
└── ic_arrow_forward.xml             # NEW (or use existing Material icon)
```

**Structure Decision**: This is a UI-only feature. No new Java classes needed — all changes are in `DashboardActivity` and its layout XML. No new models, services, or repositories.

## Complexity Tracking

No constitution violations to justify.
