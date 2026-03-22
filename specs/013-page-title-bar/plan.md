# Implementation Plan: Custom Page Title Bar with Back Arrow

**Branch**: `013-page-title-bar` | **Date**: 2026-03-22 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/013-page-title-bar/spec.md`

## Summary

Replace the system action bar (which displays "NutriTrack" on every screen) with a custom compact title bar on all 8 secondary activities. Each title bar shows the page name alongside a left-pointing back arrow that navigates the user back to the previous screen. The system action bar is hidden per secondary activity via theme override in the manifest.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Material Design Components, Android Views (LinearLayout, ImageButton, TextView)
**Storage**: N/A — purely UI layout change, no persistence
**Testing**: JUnit, Espresso (UI)
**Target Platform**: Android (min SDK matches existing app)
**Project Type**: Mobile app (Android)
**Performance Goals**: No additional performance requirements — layout change only
**Constraints**: Must not regress existing navigation behavior; `ScanLabelActivity` uses a fullscreen FrameLayout (black background) — title bar overlays on top
**Scale/Scope**: 8 secondary activities

## Constitution Check

| Gate | Status | Notes |
|------|--------|-------|
| BDD: Acceptance scenarios written before design | PASS | Spec contains Given/When/Then scenarios for all user stories |
| TDD: Tests written before implementation | REQUIRED | Espresso UI tests must be written for each screen before layout changes |
| SOLID: Single Responsibility | PASS | Shared title bar component encapsulates title/back behavior; Activities do not own navigation logic beyond calling finish() |
| SOLID: Open/Closed | PASS | Shared include layout is reusable without modification |
| Complexity justified | PASS | One shared include + 8 Activity wiring changes — minimal complexity |

## Project Structure

### Documentation (this feature)

```text
specs/013-page-title-bar/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/res/
├── layout/
│   ├── include_title_bar.xml          # NEW: shared title bar component
│   ├── activity_meal_detail.xml       # MODIFY: replace Cancel-based title bar
│   ├── activity_edit_entries.xml      # MODIFY: replace Cancel-based title bar
│   ├── activity_edit_entry.xml        # MODIFY: wrap with title bar + remove standalone title
│   ├── activity_food_detail.xml       # MODIFY: wrap with title bar + remove standalone title
│   ├── activity_settings.xml          # MODIFY: wrap with title bar + remove standalone title
│   ├── activity_add_food_to_list.xml  # MODIFY: wrap with title bar + remove standalone title
│   ├── activity_cleanup_confirm.xml   # MODIFY: wrap with title bar + remove standalone title
│   └── activity_scan_label.xml        # MODIFY: overlay title bar at top of FrameLayout
├── values/
│   └── strings.xml                    # ADD: page title strings if not already present
└── ...

app/src/main/AndroidManifest.xml       # MODIFY: add NoActionBar theme to 8 secondary activities

app/src/main/java/com/nutritrack/app/ui/
├── MealDetailActivity.java            # MODIFY: wire back arrow, remove Cancel logic
├── EditEntriesActivity.java           # MODIFY: wire back arrow, remove Cancel logic
├── EditEntryActivity.java             # MODIFY: wire back arrow, set title
├── FoodDetailActivity.java            # MODIFY: wire back arrow, set title
├── SettingsActivity.java              # MODIFY: wire back arrow, set title
├── AddFoodToListActivity.java         # MODIFY: wire back arrow, set title
├── CleanupConfirmActivity.java        # MODIFY: wire back arrow, set title
└── ScanLabelActivity.java             # MODIFY: wire back arrow, set title

app/src/test/java/com/nutritrack/app/
└── ui/
    └── TitleBarTest.java              # NEW: Espresso tests for back arrow navigation
```

**Structure Decision**: Single Android project (Option 3 mobile). New `include_title_bar.xml` is a reusable layout include, keeping the single-responsibility principle — each Activity includes it without duplicating markup.

## Phase 0: Research

See [research.md](./research.md).

## Phase 1: Design

### Shared Title Bar Component

`include_title_bar.xml` exposes two child views:
- `@+id/imgTitleBack` — ImageButton using `@drawable/ic_chevron_left`, triggers `finish()`
- `@+id/textTitleName` — TextView, populated by each Activity with its page name

Compact padding: `android:paddingTop="4dp"` `android:paddingBottom="4dp"` `android:paddingStart="4dp"` `android:paddingEnd="12dp"` — keeping the title bar within standard toolbar height (~48dp).

### Action Bar Suppression Strategy

Add `android:theme="@style/AppTheme.NoActionBar"` to each of the 8 secondary `<activity>` entries in `AndroidManifest.xml`. Add the theme variant in `styles.xml`:

```xml
<style name="AppTheme.NoActionBar" parent="Theme.MaterialComponents.Light.NoActionBar">
    <item name="colorPrimary">@color/primary</item>
    <item name="colorPrimaryDark">@color/primary_dark</item>
    <item name="colorAccent">@color/accent</item>
</style>
```

This suppresses the system "NutriTrack" action bar without affecting the Dashboard.

### ScanLabelActivity Special Case

`activity_scan_label.xml` is a fullscreen black `FrameLayout`. The title bar is placed as the first child so it floats at the top. Text and icon use light colors (white) to be visible against the black background, defined via a style override or inline `android:textColor="@android:color/white"` / `android:tint="@android:color/white"`.

### Activity Wiring Pattern (all 8)

```java
// In each Activity's onCreate():
getSupportActionBar(); // no longer needed — action bar is hidden via theme
ImageButton btnBack = findViewById(R.id.imgTitleBack);
btnBack.setOnClickListener(v -> finish());
// For static titles:
// TextView titleView = findViewById(R.id.textTitleName);
// titleView.setText(R.string.page_title_settings); // or whichever string
```

For MealDetailActivity and EditEntriesActivity the existing Cancel button (`finish()`) is replaced by the back arrow — identical behavior.

See [contracts/ui-title-bar.md](./contracts/ui-title-bar.md) for the full component contract.
