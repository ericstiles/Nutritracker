# Implementation Plan: Sheet Cleanup

**Branch**: `005-sheet-cleanup` | **Date**: 2026-03-18 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/005-sheet-cleanup/spec.md`

## Summary

Add user-initiated cleanup to delete old daily tabs from the Google Sheets spreadsheet. Users configure a retention period (default 90 days), preview which tabs will be deleted, confirm, and see results. The feature adds a new cleanup option to the existing settings screen and a confirmation dialog flow.

## Technical Context

**Language/Version**: Java 8 (Android), Java 11 (build tooling)
**Primary Dependencies**: Google Sheets API v4, Google API Client for Android, Play Services Auth, Material Design Components, Gson
**Storage**: Google Sheets (remote tab deletion), SharedPreferences (retention period setting)
**Testing**: JUnit, Espresso (UI), Mockito (unit isolation)
**Target Platform**: Android
**Project Type**: Mobile app
**Performance Goals**: Tab deletion should complete within reasonable time for up to 365 tabs; UI must remain responsive during deletion
**Constraints**: Google Sheets API rate limits (60 requests/minute default), network-dependent operation
**Scale/Scope**: Single-user app, one spreadsheet at a time

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD (Given/When/Then) | PASS | Spec has acceptance scenarios for all user stories |
| Single Responsibility | PASS | Cleanup logic separated from existing repository and UI |
| Open/Closed | PASS | New cleanup service added without modifying existing sheet operations |
| Liskov Substitution | N/A | No inheritance hierarchy introduced |
| Interface Segregation | PASS | Cleanup operations in separate interface from existing EntryRepository |
| Dependency Inversion | PASS | Cleanup service depends on abstractions, injected into UI |
| TDD (Red-Green-Refactor) | PASS | Tasks will follow TDD cycle |
| YAGNI / Simplicity | PASS | No over-engineering; simple flow with confirmation dialog |

## Project Structure

### Documentation (this feature)

```text
specs/005-sheet-cleanup/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
└── tasks.md             # Phase 2 output (via /speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── model/
│   └── CleanupResult.java          # NEW: result of cleanup operation
├── repository/
│   ├── SheetCleanupRepository.java # NEW: interface for cleanup operations
│   └── SheetsEntryRepository.java  # MODIFIED: add tab deletion + listing methods
├── service/
│   └── SheetCleanupService.java    # NEW: business logic for identifying candidates by position
├── ui/
│   ├── SettingsActivity.java       # MODIFIED: add retention period setting + cleanup button
│   └── CleanupConfirmActivity.java # NEW: confirmation screen with tab list

app/src/main/res/layout/
├── activity_settings.xml           # MODIFIED: add retention period + cleanup button
└── activity_cleanup_confirm.xml    # NEW: confirmation screen layout

app/src/test/java/com/nutritrack/app/
├── service/
│   └── SheetCleanupServiceTest.java # NEW: unit tests for cleanup logic
```

**Structure Decision**: Follows existing Android project structure. New files added within existing package hierarchy. Cleanup logic is separated from entry management (Single Responsibility).

## Complexity Tracking

No constitution violations to justify.
