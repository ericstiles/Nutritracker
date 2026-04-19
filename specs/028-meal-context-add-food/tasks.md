# Tasks: Compact Layout Padding Reduction

**Input**: Design documents from `/specs/028-meal-context-add-food/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, quickstart.md ✓

**Organization**: Single user story — all tasks target layout XML files only. No Java code changes.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[US1]**: User Story 1 — Compact Layout Across All Screens

---

## Phase 1: Setup

**Purpose**: Identify all Button/MaterialButton elements that require compact sizing (needed before T014 can execute confidently).

- [x] T001 Grep all layout files for `<Button` and `<com.google.android.material.button.MaterialButton` and record which files contain action buttons requiring 32dp height + 4dp vertical padding in `app/src/main/res/layout/`

---

## Phase 2: Foundational

*No blocking prerequisites — all layout edits are independent of each other. Skip directly to User Story phase.*

---

## Phase 3: User Story 1 — Compact Layout Across All Screens (Priority: P1)

**Goal**: Reduce padding, margin, and text-size values across all Android XML layout files per the targets in the spec.

**Independent Test**: After completing all tasks, run `grep -r '"18sp"\|"24dp"' app/src/main/res/layout/` — expect zero matches in edited files. Visually open the app and confirm denser layout.

### Implementation for User Story 1

*All T002–T013 tasks operate on different files and can run in parallel.*

- [x] T00X [P] [US1] Edit `app/src/main/res/layout/activity_cleanup_confirm.xml`: change root `android:padding="24dp"` → `"8dp"` (line 6), section margins `android:layout_marginBottom="16dp"` → `"6dp"` (line 40) and `android:layout_marginTop="16dp"` → `"6dp"` (line 88), and `android:textSize="18sp"` → `"15sp"` (line 48)
- [x] T00X [P] [US1] Edit `app/src/main/res/layout/activity_dashboard.xml`: change `android:textSize="18sp"` → `"15sp"` (line 284) and `android:layout_marginBottom="12dp"` → `"4dp"` (line 269, nutrition row spacing)
- [x] T00X [P] [US1] Edit `app/src/main/res/layout/activity_food_detail.xml`: change `android:textSize="18sp"` → `"15sp"` (line 48) and `android:layout_marginEnd="16dp"` → `"6dp"` (line 33, section margin)
- [x] T00X [P] [US1] Edit `app/src/main/res/layout/activity_edit_entry.xml`: change `android:textSize="18sp"` → `"15sp"` (line 49) and `android:layout_marginEnd="16dp"` → `"6dp"` (line 34, section margin)
- [x] T00X [P] [US1] Edit `app/src/main/res/layout/activity_scan_label.xml`: change `android:textSize="18sp"` → `"15sp"` (line 71) and `android:layout_marginBottom="16dp"` → `"6dp"` (line 26, section margin)
- [x] T00X [P] [US1] Edit `app/src/main/res/layout/include_title_bar.xml`: change `android:textSize="18sp"` → `"15sp"` (line 25)
- [x] T00X [P] [US1] Edit `app/src/main/res/layout/activity_main.xml`: change root `android:padding="16dp"` → `"8dp"` (line 6)
- [x] T00X [P] [US1] Edit `app/src/main/res/layout/activity_meal_detail.xml`: change card `android:padding="16dp"` → `"8dp"` (line 146)
- [x] T01X [P] [US1] Edit `app/src/main/res/layout/activity_settings.xml`: change section margins `android:layout_marginBottom="16dp"` → `"6dp"` (lines 67 and 89)
- [x] T01X [P] [US1] Edit `app/src/main/res/layout/item_food.xml`: change `android:padding="16dp"` → `"8dp"` (line 6, item card padding)
- [x] T01X [P] [US1] Edit `app/src/main/res/layout/item_entry.xml`: change `android:padding="16dp"` → `"8dp"` (line 6, item card padding)
- [x] T01X [P] [US1] Edit `app/src/main/res/layout/activity_add_food_to_list.xml`: change `android:layout_marginBottom="16dp"` → `"6dp"` (line 18, section margin)
- [x] T01X [US1] Using findings from T001, add `android:layout_height="32dp"` + `android:paddingTop="4dp"` + `android:paddingBottom="4dp"` to every action Button/MaterialButton across all layout files in `app/src/main/res/layout/` (depends on T001; do all files sequentially)

**Checkpoint**: All layout edits complete. Proceed to verification.

---

## Phase 4: Polish & Verification

**Purpose**: Confirm no old values remain and no functional regressions were introduced.

- [x] T01X [US1] Run `grep -r '"18sp"\|"24dp"' app/src/main/res/layout/` and confirm zero matches in edited files; fix any found
- [x] T01X Run `./gradlew test` and confirm all unit tests pass
- [x] T01X If device/emulator available, run `./gradlew connectedAndroidTest` to verify no Espresso regressions; otherwise document as device-only step

---

## Dependencies & Execution Order

- **Phase 1 (T001)**: Run first — provides button inventory for T014
- **Phase 3 (T002–T013)**: All parallelizable once T001 is complete (different files, no shared state)
- **T014**: Sequential after T001; touches multiple files based on button inventory
- **Phase 4 (T015–T017)**: Sequential after T002–T014 all complete

### Parallel Opportunities

```
T001 completes →
  T002, T003, T004, T005, T006,
  T007, T008, T009, T010, T011,
  T012, T013 — all run in parallel →
T014 →
T015 → T016 → T017
```

---

## Implementation Strategy

### MVP (Single User Story)

1. T001 — button inventory
2. T002–T013 — parallel layout edits
3. T014 — button sizing
4. T015–T017 — verification

All tasks together = full feature delivery. No incremental sub-slicing needed.

---

## Notes

- All edits are attribute value changes only — no XML structure changes
- If a line number has shifted from what quickstart.md recorded, search for the attribute value contextually (e.g., `padding="24dp"` in the root element)
- activity_sign_in.xml 16dp margins were identified in research but are a sign-in setup screen — include only if the sign-in screen is visible to regular users post-onboarding; otherwise skip
- Do NOT reduce any dp/sp value that is already at or below the target (FR-007)
