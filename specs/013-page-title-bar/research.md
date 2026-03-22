# Research: Custom Page Title Bar with Back Arrow

**Feature**: 013-page-title-bar | **Date**: 2026-03-22

## Decision 1: Action Bar Suppression Strategy

**Decision**: Apply `NoActionBar` theme variant per secondary activity in `AndroidManifest.xml`.

**Rationale**: The current theme (`Theme.MaterialComponents.Light.DarkActionBar`) shows the system action bar on every activity, displaying "NutriTrack". The cleanest suppression is a theme variant — it requires no runtime code per activity, is declarative, and does not risk accidental re-show from `super.onCreate()` or theme attributes set elsewhere.

**Alternatives considered**:
- `getSupportActionBar().hide()` in each Activity's `onCreate()` — works but is imperative code that must be repeated in every Activity and can be forgotten.
- `requestWindowFeature(Window.FEATURE_NO_TITLE)` — deprecated and must be called before `setContentView()`, fragile.
- A base `SecondaryActivity` class calling `getSupportActionBar().hide()` — introduces inheritance for a single concern, violates YAGNI.

---

## Decision 2: Shared Title Bar via Layout Include

**Decision**: Create `app/src/main/res/layout/include_title_bar.xml` as a reusable `<include>` in each secondary Activity layout.

**Rationale**: Avoids duplicating the back arrow + title TextView markup across 8 layouts. A single include means visual changes (padding, icon size, font weight) are made in one place. Android's `<include>` tag is the idiomatic mechanism for shared layout fragments.

**Alternatives considered**:
- Copy-paste the title bar rows into each layout — 8× duplication; every future tweak requires 8 edits.
- A custom View class — overkill for a static layout with no behavior beyond what Activities wire up themselves.
- Fragment — heavyweight for a static title row with no lifecycle of its own.

---

## Decision 3: ScanLabelActivity Title Bar

**Decision**: Place the title bar as the first child of the existing `FrameLayout` root, using white text/icon tint to be visible against the black camera background.

**Rationale**: `ScanLabelActivity` uses a fullscreen black `FrameLayout` for the camera/image preview. Changing the root to a `LinearLayout` would break the overlay behavior needed for the `overlayContainer`. Placing the title bar as a `FrameLayout` child with `layout_gravity="top"` keeps it above the image while preserving the fullscreen layout.

**Alternatives considered**:
- Change the root to a `LinearLayout` — breaks `overlayContainer` centering.
- Use a `CoordinatorLayout` — unnecessary complexity for a static title row.
- Exclude ScanLabelActivity (implicit in the default 5-screen scope) — user explicitly confirmed all 8 screens.

---

## Decision 4: Back Arrow Icon

**Decision**: Use existing `@drawable/ic_chevron_left` drawable already present in the project.

**Rationale**: The drawable exists and was purpose-built for back navigation in this project. No new asset needed.

**Alternatives considered**: None — existing asset is appropriate.

---

## Decision 5: MealDetailActivity and EditEntriesActivity Cancel Button

**Decision**: Replace the existing Cancel `Button` with the shared back arrow include. The `finish()` call is identical; only the visual presentation changes.

**Rationale**: The Cancel button and back arrow perform the same action (`finish()`). The Cancel button is removed to avoid having two ways to exit (back arrow + Cancel), which would be confusing. This matches FR-003 (title bar MUST include back arrow) and the user's stated intent.

**Alternatives considered**:
- Keep Cancel button alongside back arrow — redundant; clutters the title bar.
- Convert Cancel button to a back arrow in-place — results in the same outcome; using the shared include is cleaner.
