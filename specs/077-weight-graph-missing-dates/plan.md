# Implementation Plan: Weight Graph Shows Full Date Range

**Branch**: `077-weight-graph-missing-dates` | **Date**: 2026-07-24 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/077-weight-graph-missing-dates/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/plan-template.md` for the execution workflow.

## Summary

The weight-vs-date graph on `WeightProgressActivity` currently plots only dates that have a recorded weight, so the x-axis compresses to whatever dates happen to have data. This feature changes the underlying data query and chart-entry construction so that the full selected period (7, 30, or 90 consecutive days ending today) always occupies the axis, with points plotted only on dates that actually have a recorded weight, a connecting line drawn straight across gap days between two recorded points, and axis labels thinned for the 30/90-day views to stay legible while every day still reserves its own axis position.

## Technical Context

**Language/Version**: Java 11 (Android SDK 34, minSdk 26)
**Primary Dependencies**: MPAndroidChart (`com.github.mikephil.charting.charts.LineChart`), Android SQLite (`SQLiteOpenHelper`)
**Storage**: Local SQLite — `daily_snapshots` table (`weight_lbs`, `date`) via `DailySnapshotDao`
**Testing**: JUnit 4, Mockito 5.8.0, Robolectric 4.12.2 (unit); Espresso (UI, excluded from JaCoCo gate)
**Target Platform**: Android (minSdk 26)
**Project Type**: Mobile app (single Android Gradle module)
**Performance Goals**: No new performance targets — bounded to at most 90 axis positions, well within existing chart rendering capacity
**Constraints**: Must not regress existing "all days have data" rendering (Acceptance Scenario 4); axis label thinning must not remove any day's plotted-point position, only its printed label
**Scale/Scope**: Single screen (`WeightProgressActivity`), single query method (`DailySnapshotDao`/`DailySnapshotRepository`), 3 fixed period lengths (7/30/90 days)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **BDD**: Spec's acceptance scenarios (Given/When/Then) are already the source of truth for completion — satisfied, no gate action needed.
- **SOLID**: The date-range-with-gaps logic (building the full list of days) is a data-shaping concern distinct from `WeightProgressActivity`'s chart-rendering concern. Plan places it in `DailySnapshotRepository`/`DailySnapshotDao` (data layer) rather than inline in the Activity, preserving the existing layering (UI → Repository → DAO → SQLite). No new interfaces required since there's a single implementation and no need for substitutability here — consistent with YAGNI under Governance.
- **TDD**: Repository/DAO date-range-with-gaps behavior and the chart-entry-building logic are both pure/testable without Android UI dependencies (Robolectric or plain JUnit + Mockito), so tests can be written first per the constitution's RED→GREEN→REFACTOR cycle. Espresso covers the actual chart rendering, consistent with the existing JaCoCo exclusion for `ui/`.
- **Gate result (pre-research)**: PASS — no violations, no entries needed in Complexity Tracking.
- **Gate result (post-design, re-checked after Phase 1)**: PASS — `data-model.md`'s `WeightDayEntry` stays confined to the repository layer (not persisted, not leaked into `ui/`), and `research.md`'s decisions (NaN-based gap points, index-stable day positions) keep chart-rendering concerns in `WeightProgressActivity` and data-shaping concerns in `DailySnapshotRepository`/`DailySnapshotDao`. No new violations introduced by the design.

## Project Structure

### Documentation (this feature)

```text
specs/077-weight-graph-missing-dates/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

No `contracts/` directory: this feature has no external API, CLI, or cross-system interface — it's a purely internal UI/data-layer change within the existing Android app (screen queries local SQLite, renders a chart). Contracts are skipped per plan-template guidance for purely internal changes.

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── ui/
│   └── WeightProgressActivity.java       # chart rendering — builds Entry list, applies label formatter
├── db/
│   └── DailySnapshotDao.java             # SQL query — extend/add method to return full date range with nulls for gaps
└── repository/
    └── DailySnapshotRepository.java      # existing getWeightHistory() precedent for "full range with gaps" pattern

app/src/test/java/com/nutritrack/app/
├── db/
│   └── DailySnapshotDaoTest.java         # unit tests for date-range-with-gaps query
├── repository/
│   └── DailySnapshotRepositoryTest.java  # unit tests for gap-filling repository logic
└── ui/
    └── (excluded from JaCoCo gate — covered by Espresso instead)

app/src/androidTest/java/com/nutritrack/app/
└── WeightProgressActivityTest.java       # Espresso — full-range axis, gap-line, label-thinning behavior
```

**Structure Decision**: Existing single-module Android app structure (no new modules). Changes are confined to the existing `ui`, `db`, and `repository` packages; no new packages needed. This mirrors the layering already used by `DailySnapshotRepository.getWeightHistory()`, which implements the same "iterate every day, look up value, leave null for gaps" pattern for a 7-day list view — this feature applies that same pattern to the 7/30/90-day chart, keeping UI (`WeightProgressActivity`) and data-shaping (`DailySnapshotDao`/`DailySnapshotRepository`) in separate layers per the constitution's SOLID gate.

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| [e.g., 4th project] | [current need] | [why 3 projects insufficient] |
| [e.g., Repository pattern] | [specific problem] | [why direct DB access insufficient] |
