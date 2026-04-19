# Implementation Plan: Compact Layout Padding Reduction

**Branch**: `028-meal-context-add-food` | **Date**: 2026-04-18 | **Spec**: [spec.md](./spec.md)

## Summary

Reduce padding, margin, and text-size values across all Android XML layout files to produce a denser, more efficient UI. No Java code changes are required — all work is confined to editing attribute values in layout XML files. Six files contain 18sp text to reduce; one has a 24dp root padding; multiple files have 16dp and 12dp spacing values targeting cards, section groups, and nutrition rows.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK, Material Design Components (existing — no new deps)
**Storage**: N/A — display-only changes
**Testing**: JUnit 4 (unit), Espresso (UI verification), manual visual inspection
**Target Platform**: Android (existing app)
**Project Type**: Mobile app — Android XML layout pass
**Performance Goals**: N/A
**Constraints**: No dp/sp value may be increased; all existing functionality must remain unaffected
**Scale/Scope**: ~12 layout files audited; ~30 individual attribute changes

## Constitution Check

| Gate | Status | Notes |
|---|---|---|
| BDD scenarios present | ✓ PASS | 7 Given/When/Then scenarios in spec |
| SOLID compliance | ✓ PASS | No code changes; XML only |
| TDD cycle | ⚠️ ADAPTED | XML layout changes have no unit test path; verified via Espresso UI tests that existing functionality is unbroken + visual inspection of dp/sp values |
| Conventional commits | ✓ PASS | Will use `style:` commit type |

**TDD adaptation justification**: Layout attribute values cannot be meaningfully unit tested (no business logic). Compliance is verified by (a) Espresso tests confirming no functional regression, and (b) a post-implementation grep confirming zero old values remain.

## Project Structure

### Documentation (this feature)

```text
specs/028-meal-context-add-food/
├── plan.md          ← this file
├── research.md      ← Phase 0 output
├── quickstart.md    ← Phase 1 output
└── tasks.md         ← Phase 2 output (speckit.tasks)
```

### Source Files (layout XML only)

```text
app/src/main/res/layout/
├── activity_cleanup_confirm.xml     # 24dp root padding + 18sp text + 16dp section margins
├── activity_dashboard.xml           # 18sp text + 12dp nutrition row margin
├── activity_food_detail.xml         # 18sp text + 16dp margins
├── activity_edit_entry.xml          # 18sp text + 16dp margins
├── activity_scan_label.xml          # 18sp text + 16dp/12dp values
├── include_title_bar.xml            # 18sp title text + 12dp horizontal padding
├── activity_meal_detail.xml         # 16dp card padding + 12dp side margins
├── activity_main.xml                # 16dp root padding
├── activity_settings.xml            # 16dp section margins + 12dp spacing
├── item_food.xml                    # 16dp item padding
├── item_entry.xml                   # 16dp item padding
├── item_meal_header.xml             # 16dp horizontal + 12dp top padding
└── activity_add_food_to_list.xml    # 16dp margins
```

## Change Map

| Target | Before | After | Files |
|---|---|---|---|
| Root layout padding | 24dp | 8dp | activity_cleanup_confirm.xml |
| Root layout padding | 16dp | 8dp | activity_main.xml |
| Nutrition row spacing | 12dp margin-bottom | 4dp | activity_dashboard.xml |
| Card / item padding | 16dp | 8dp | item_food.xml, item_entry.xml, activity_meal_detail.xml (card), activity_dashboard.xml (card) |
| Section-group spacing | 16dp margin | 6dp | activity_cleanup_confirm.xml, activity_settings.xml, activity_scan_label.xml, activity_add_food_to_list.xml, activity_sign_in.xml |
| Button vertical padding | default | 32dp height + 4dp vertical padding | all screens with action buttons |
| Text size | 18sp | 15sp | activity_food_detail.xml, activity_cleanup_confirm.xml, include_title_bar.xml, activity_edit_entry.xml, activity_scan_label.xml, activity_dashboard.xml |

## Implementation Strategy

1. **Text size pass first** (6 files, mechanical) — global find-replace `"18sp"` → `"15sp"` per file
2. **Root padding pass** (2 files, mechanical) — 24dp→8dp in cleanup_confirm, 16dp→8dp in main
3. **Contextual 16dp pass** (multiple files) — each 16dp value inspected for context: inner padding on cards/items → 8dp; vertical section margins → 6dp
4. **12dp nutrition row pass** — target `layout_marginBottom="12dp"` on dashboard nutrition rows → 4dp
5. **Button pass** — locate action buttons, add/update height and paddingTop/paddingBottom
6. **Verification** — `grep -r '"18sp"\|"24dp"'` confirms zero old values remain in affected files; Espresso smoke test confirms no functional regression
