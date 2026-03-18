# Implementation Plan: Cleanup UX Rework

**Branch**: `007-cleanup-ux-rework` | **Date**: 2026-03-18 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/007-cleanup-ux-rework/spec.md`

## Summary

Replace the Settings screen's "retention days" input with a "number of tabs to delete" input. The user enters how many oldest tabs they want removed; pressing "Clean Up Old Tabs" shows the same preview-then-confirm flow. Also move the Save button to the bottom of the Settings screen. This requires inverting the selection logic in `SheetCleanupService`, renaming the intent extra passed to `CleanupConfirmActivity`, and rewriting the 10 existing unit tests to match the new semantics.

## Technical Context

**Language/Version**: Java 8 (Android), Java 11 (build tooling)
**Primary Dependencies**: Material Design Components, Android Views, SharedPreferences
**Storage**: N/A — no new preferences (tab count is transient, not persisted)
**Testing**: JUnit (unit), Mockito where needed
**Target Platform**: Android
**Project Type**: Mobile app
**Performance Goals**: N/A — local arithmetic only
**Constraints**: Must not break existing deletion mechanism; must preserve the preview-then-confirm UX flow
**Scale/Scope**: Changes to 5 existing files; no new classes

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD (Given/When/Then) | PASS | Spec has acceptance scenarios for both user stories |
| Single Responsibility | PASS | Service handles candidate selection; UI handles validation; activity handles confirmation |
| Open/Closed | PASS | `findCandidates` signature changes but callers are all internal — no public API break |
| Liskov Substitution | N/A | No inheritance changes |
| Interface Segregation | PASS | `SheetCleanupRepository` interface updated to reflect the parameter rename |
| Dependency Inversion | PASS | Same pattern as before — repository calls service; UI calls repository |
| TDD (Red-Green-Refactor) | PASS | All 10 existing tests must be rewritten to fail before service logic changes |
| YAGNI / Simplicity | PASS | One arithmetic change, parameter rename, layout tweak — minimal scope |

## Project Structure

### Documentation (this feature)

```text
specs/007-cleanup-ux-rework/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── checklists/
│   └── requirements.md
└── tasks.md             # Phase 2 output
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── service/
│   └── SheetCleanupService.java          # MODIFIED: rename param + invert selection logic
├── repository/
│   ├── SheetCleanupRepository.java       # MODIFIED: rename parameter in interface method
│   └── SheetsEntryRepository.java        # MODIFIED: update call site
└── ui/
    ├── SettingsActivity.java             # MODIFIED: remove retention fields, add count field, move Save button logic
    └── CleanupConfirmActivity.java       # MODIFIED: rename extra, add excess-count error handling

app/src/main/res/layout/
└── activity_settings.xml                 # MODIFIED: swap fields, move Save button

app/src/main/res/values/
└── strings.xml                           # MODIFIED: update hint and error strings

app/src/test/java/com/nutritrack/app/service/
└── SheetCleanupServiceTest.java          # MODIFIED: rewrite all 10 tests for new semantics
```

**Structure Decision**: No new files. All changes are within existing files. The deletion mechanism in `SheetsEntryRepository.deleteSheets()` and `CleanupTabAdapter` are unchanged.

## Complexity Tracking

No constitution violations to justify.
