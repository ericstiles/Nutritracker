# Tasks: Custom Page Title Bar with Back Arrow

**Input**: Design documents from `/specs/013-page-title-bar/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, contracts/ui-title-bar.md ✅, quickstart.md ✅

**Organization**: Tasks grouped by user story. US1 (page name + back arrow) blocks nothing; all 8 activity changes are independently parallelizable. US2 (compact padding) is validated in Polish.

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Create the shared title bar component and NoActionBar theme that all 8 activities depend on.

- [X] T001 Add `AppTheme.NoActionBar` style (parent `Theme.MaterialComponents.Light.NoActionBar`) to `app/src/main/res/values/styles.xml` — preserves colorPrimary, colorPrimaryDark, colorAccent from existing AppTheme
- [X] T002 Create `app/src/main/res/layout/include_title_bar.xml` — horizontal LinearLayout with `imgTitleBack` (ImageButton, 48×48dp, `@drawable/ic_chevron_left`, `paddingStart="4dp"`) and `textTitleName` (TextView, `layout_weight=1`, `textSize="18sp"`, `textStyle="bold"`); outer padding: top/bottom 4dp, start 4dp, end 12dp
- [X] T003 Add string `page_title_edit_entry` → "Edit Entry" to `app/src/main/res/values/strings.xml` (no existing string covers EditEntryActivity's title)

**Checkpoint**: Shared include and theme ready — activity layout changes can now proceed in parallel

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Suppress the system action bar on all 8 secondary activities before any layout changes.

**⚠️ CRITICAL**: Must complete before US1 layout/Java tasks — without this the system bar still shows "NutriTrack" even after adding the custom title bar.

- [X] T004 Update `app/src/main/AndroidManifest.xml` — add `android:theme="@style/AppTheme.NoActionBar"` to all 8 secondary `<activity>` entries: `FoodDetailActivity`, `SettingsActivity`, `AddFoodToListActivity`, `ScanLabelActivity`, `EditEntriesActivity`, `EditEntryActivity`, `CleanupConfirmActivity`, `MealDetailActivity`

**Checkpoint**: System action bar hidden on all 8 secondary screens — US1 layout work can now begin

---

## Phase 3: User Story 1 — Page name replaces app name in title bar (Priority: P1) 🎯 MVP

**Goal**: Every secondary screen shows its page name + back arrow instead of the system "NutriTrack" title bar.

**Independent Test**: Navigate to each of the 8 secondary screens and verify the correct page name appears with a functional back arrow.

### Layout Updates (all parallelizable — different files)

- [X] T005 [P] [US1] Update `app/src/main/res/layout/activity_meal_detail.xml` — replace the existing Cancel-button title bar row with `<include layout="@layout/include_title_bar" />`
- [X] T006 [P] [US1] Update `app/src/main/res/layout/activity_edit_entries.xml` — replace the existing Cancel-button title bar row with `<include layout="@layout/include_title_bar" />`
- [X] T007 [P] [US1] Update `app/src/main/res/layout/activity_edit_entry.xml` — change root from `ScrollView` to `LinearLayout` (vertical); add `<include layout="@layout/include_title_bar" />` as first child; wrap existing content in `ScrollView` > `LinearLayout padding="24dp"` (preserving existing fields); remove the standalone title `TextView`
- [X] T008 [P] [US1] Update `app/src/main/res/layout/activity_food_detail.xml` — change root from `ScrollView` to `LinearLayout` (vertical); add `<include layout="@layout/include_title_bar" />` as first child; move original `ScrollView` (containing `LinearLayout padding="24dp"`) as second child; remove the `textFoodName` and `textServingUnit` standalone title views from inside the ScrollView (they remain — only the title section is removed if it was a standalone page title; actually food name IS content not a page title — keep it)
- [X] T009 [P] [US1] Update `app/src/main/res/layout/activity_settings.xml` — add `<include layout="@layout/include_title_bar" />` as first child of root `LinearLayout`; remove the existing title `TextView` (`android:text="@string/settings_title"`)
- [X] T010 [P] [US1] Update `app/src/main/res/layout/activity_add_food_to_list.xml` — change root from `ScrollView` to `LinearLayout` (vertical); add `<include layout="@layout/include_title_bar" />` as first child; wrap existing content in `ScrollView padding="16dp"` > `LinearLayout`; remove standalone title `TextView` (`@string/add_food_to_list_title`)
- [X] T011 [P] [US1] Update `app/src/main/res/layout/activity_cleanup_confirm.xml` — add `<include layout="@layout/include_title_bar" />` as first child of root `LinearLayout`; remove existing `txtCleanupTitle` TextView (`@string/cleanup_title`)
- [X] T012 [P] [US1] Update `app/src/main/res/layout/activity_scan_label.xml` — add `<include layout="@layout/include_title_bar" />` as first child of root `FrameLayout` with `android:layout_gravity="top"`; set `imgTitleBack` tint and `textTitleName` textColor to `@android:color/white` via inline attributes

### Java Activity Wiring (all parallelizable — different files)

- [X] T013 [P] [US1] Update `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java` — in `onCreate()`: find `R.id.imgTitleBack`, set click listener to `finish()`; set `R.id.textTitleName` to the meal name received from the Intent extra (same value previously set on `textMealDetailTitle`); remove Cancel button wiring (`btnMealDetailCancel`)
- [X] T014 [P] [US1] Update `app/src/main/java/com/nutritrack/app/ui/EditEntriesActivity.java` — in `onCreate()`: find `R.id.imgTitleBack`, set click listener to `finish()`; set `R.id.textTitleName` to `R.string.edit_entries_title`; remove Cancel button wiring (`btnEditEntriesCancel`)
- [X] T015 [P] [US1] Update `app/src/main/java/com/nutritrack/app/ui/EditEntryActivity.java` — in `onCreate()`: find `R.id.imgTitleBack`, set click listener to `finish()`; set `R.id.textTitleName` to `R.string.page_title_edit_entry`
- [X] T016 [P] [US1] Update `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java` — in `onCreate()`: find `R.id.imgTitleBack`, set click listener to `finish()`; set `R.id.textTitleName` to the food name received from the Intent extra (same value previously set on `textFoodName` heading, if it was used as a page title — otherwise use the food name string)
- [X] T017 [P] [US1] Update `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java` — in `onCreate()`: find `R.id.imgTitleBack`, set click listener to `finish()`; set `R.id.textTitleName` to `R.string.settings_title`
- [X] T018 [P] [US1] Update `app/src/main/java/com/nutritrack/app/ui/AddFoodToListActivity.java` — in `onCreate()`: find `R.id.imgTitleBack`, set click listener to `finish()`; set `R.id.textTitleName` to `R.string.add_food_to_list_title`
- [X] T019 [P] [US1] Update `app/src/main/java/com/nutritrack/app/ui/CleanupConfirmActivity.java` — in `onCreate()`: find `R.id.imgTitleBack`, set click listener to `finish()`; set `R.id.textTitleName` to `R.string.cleanup_title`; remove any reference to `txtCleanupTitle` view ID
- [X] T020 [P] [US1] Update `app/src/main/java/com/nutritrack/app/ui/ScanLabelActivity.java` — in `onCreate()`: find `R.id.imgTitleBack`, set click listener to `finish()`; set `R.id.textTitleName` to `R.string.scan_label_button`

**Checkpoint**: All 8 secondary screens show correct page name + back arrow; "NutriTrack" gone from secondary screens; back arrow navigates back

---

## Phase 4: Polish & Validation

**Purpose**: Verify compact title bar height (US2) and validate all quickstart.md scenarios pass.

- [ ] T021 Build and deploy the app; run through all 6 scenarios in `specs/013-page-title-bar/quickstart.md` — verify page names, back arrow navigation, hardware back button, action bar absence, compact height, and ScanLabel white overlay
- [ ] T022 Confirm Dashboard is unchanged — still shows system action bar with "NutriTrack" and no back arrow

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — start immediately; T001, T002, T003 can run in parallel
- **Phase 2 (Foundational)**: Depends on T001 (needs `AppTheme.NoActionBar` to exist before referencing it in manifest)
- **Phase 3 (US1)**: Depends on Phase 1 (T002 must exist for `<include>`) and Phase 2 (T004 must be done); all T005–T020 are fully parallel with each other
- **Phase 4 (Polish)**: Depends on all Phase 3 tasks complete

### Parallel Opportunities

All layout tasks (T005–T012) and all Java tasks (T013–T020) can run in parallel — they touch different files with no cross-dependencies.

```
Phase 1 parallel:   T001 ║ T002 ║ T003
Phase 2:            T004  (sequential — depends on T001)
Phase 3 parallel:   T005 ║ T006 ║ T007 ║ T008 ║ T009 ║ T010 ║ T011 ║ T012
                    T013 ║ T014 ║ T015 ║ T016 ║ T017 ║ T018 ║ T019 ║ T020
Phase 4:            T021 → T022
```

---

## Implementation Strategy

### MVP (User Story 1 Only)

1. Complete Phase 1 (T001–T003) in parallel
2. Complete Phase 2 (T004)
3. Complete Phase 3 layout + Java tasks in parallel (T005–T020)
4. **STOP and VALIDATE**: Run quickstart.md scenarios 1–6
5. All 8 screens showing correct titles = feature complete

### Notes

- T008 (FoodDetailActivity) — `textFoodName` and `textServingUnit` are content views, not page title views; they remain in the layout. Only the page-level title (if there was one separate from food name) is removed. In this case the food name IS displayed in the title bar, so `textFoodName` inside the ScrollView may be removed or kept as content — use judgment during implementation.
- T013 (MealDetailActivity) — the meal name is already passed via Intent and displayed on `textMealDetailTitle`; reuse the same Intent extra key for `textTitleName`.
- ScanLabelActivity (T012, T020) — if `ScanLabelActivity` is launched from `AddFoodToListActivity`, the back arrow correctly returns to Add Food to List.
