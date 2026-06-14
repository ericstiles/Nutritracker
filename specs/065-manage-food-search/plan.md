# Implementation Plan: Search Filter on Manage Food List Screen

**Branch**: `065-manage-food-search` | **Date**: 2026-06-13 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/065-manage-food-search/spec.md`

## Summary

Add a real-time case-insensitive name filter to `ManageFoodListActivity`. A search `EditText` is added to the layout above the list. The existing `FoodListManageAdapter` is extended to maintain a master food list alongside a filtered display list; a `TextWatcher` drives the filter on each keystroke. An empty-state `TextView` shows when no items match. No new dependencies, files, or schema changes.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK `TextWatcher`, `EditText` (existing — no new deps)
**Storage**: No storage changes — filter operates on in-memory list only
**Testing**: JUnit 4 (unit tests for filter logic), Mockito (existing)
**Target Platform**: Android
**Performance Goals**: Filtered list updates within 100ms of each keystroke (trivial for lists of typical food-list size)
**Constraints**: No network or database calls during filtering; search state not persisted between screen visits
**Scale/Scope**: 2 modified files (`activity_manage_food_list.xml`, `ManageFoodListActivity.java`), 1 new string resource; no new files

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| BDD scenarios written first | ✅ Pass | spec.md has Given/When/Then for filter, clear, empty state, case-insensitive, recipe visibility |
| SOLID compliance | ✅ Pass | Filter logic lives in `FoodListManageAdapter`; Activity only wires the `TextWatcher` |
| TDD approach | ✅ Pass | Unit tests for `filter()` logic written before implementation |
| Single Responsibility | ✅ Pass | Adapter owns filtered state; Activity owns wiring |
| No new dependencies | ✅ Pass | `TextWatcher` + `EditText` are already on the classpath |

**Post-design re-check**: All gates pass. Filter is an in-memory operation on existing data; no architectural changes needed.

## Project Structure

### Documentation (this feature)

```text
specs/065-manage-food-search/
├── plan.md              # This file
├── spec.md              # Feature specification
├── research.md          # Phase 0 decisions
├── data-model.md        # Phase 1 entities and modified classes
├── quickstart.md        # Phase 1 integration scenarios
├── checklists/
│   └── requirements.md  # Spec quality checklist (all pass)
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
└── ui/
    └── ManageFoodListActivity.java    # MODIFIED — filter() in adapter + TextWatcher in Activity

app/src/main/res/
├── layout/
│   └── activity_manage_food_list.xml  # MODIFIED — add EditText + empty-state TextView
└── values/
    └── strings.xml                    # MODIFIED — add empty-state string

app/src/test/java/com/nutritrack/app/
└── ui/
    └── ManageFoodListAdapterTest.java # NEW — unit tests for filter logic
```

**Structure Decision**: All changes in existing files. `ManageFoodListAdapterTest` is new but small. No new packages.

## Complexity Tracking

> No Constitution Check violations. Section left intentionally minimal.

Pure in-memory filter on existing adapter list. No complexity justification needed.
