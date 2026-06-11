# Implementation Plan: Push Daily Weight to Google Sheets

**Branch**: `056-push-weight-sheets` | **Date**: 2026-06-11 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/056-push-weight-sheets/spec.md`

## Summary

When a user saves their daily weight in the app, automatically push the weight to column H of the pre-existing "wt" tab in their Google Sheets spreadsheet. Column E holds the date (`yyyy-MM-dd`). If a row already exists for today's date, overwrite column H; otherwise append a new row. A distinct in-app confirmation message appears for each case. The Sheets push is non-blocking — a failed sync never prevents the local save.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Google Sheets API v4, Google API Client for Android (existing — no new dependencies)
**Storage**: SQLite (`daily_snapshots` table — existing); Google Sheets remote "wt" tab
**Testing**: JUnit 4, Mockito (unit isolation)
**Target Platform**: Android (API 26+)
**Project Type**: Mobile app
**Performance Goals**: Sheets push completes within 5 seconds under normal network
**Constraints**: Sheets push must never block local save; background thread required
**Scale/Scope**: Single user, single spreadsheet, one row per day

## Constitution Check

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — Given/When/Then scenarios | ✅ PASS | 3 acceptance scenarios defined in spec |
| SOLID — Single Responsibility | ✅ PASS | New `SheetsWeightRepository` class isolates Sheets logic; `WeightEntryActivity` stays UI-only |
| SOLID — Dependency Inversion | ✅ PASS | `SheetsWeightRepository` gets injectable test constructor (same pattern as `SheetsWorkoutRepository`) |
| TDD — Tests before implementation | ✅ PASS | Tasks enforce test-first order |
| Complexity — YAGNI | ✅ PASS | No new dependencies, no new DB table, one new repository class |

## Project Structure

### Documentation (this feature)

```text
specs/056-push-weight-sheets/
├── plan.md              ✅ this file
├── research.md          ✅ generated
├── data-model.md        ✅ generated
├── quickstart.md        ✅ generated
└── tasks.md             (next: /speckit.tasks)
```

### Source Code Changes

```text
app/src/main/java/com/nutritrack/app/
├── repository/
│   └── SheetsWeightRepository.java          NEW — pushes weight to "wt" Sheets tab
└── ui/
    └── WeightEntryActivity.java             MODIFY — trigger Sheets push after local save

app/src/test/java/com/nutritrack/app/
└── repository/
    └── SheetsWeightRepositoryTest.java      NEW — unit tests with Mockito
```

**Structure Decision**: Single project, Android app. No new modules or packages — `SheetsWeightRepository` follows the exact pattern established by `SheetsWorkoutRepository`.

## Complexity Tracking

No violations. This feature reuses all existing infrastructure.
