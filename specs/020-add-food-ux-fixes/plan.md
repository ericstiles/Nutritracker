# Implementation Plan: Add Food UX Fixes

**Branch**: `020-add-food-ux-fixes` | **Date**: 2026-03-30 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/020-add-food-ux-fixes/spec.md`

## Summary

Auto-focus the search bar and show the keyboard every time the Add Food screen appears (first open and back-navigation return), and confirm the cancel button is already pinned to the bottom of the screen. Implementation requires a single manifest flag (`windowSoftInputMode`) and one line in `onResume()`. No layout changes are needed — the existing `layout_weight` approach already pins the button correctly.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK, Espresso (testing)
**Storage**: N/A — pure UI change
**Testing**: JUnit 4, Espresso (instrumented)
**Target Platform**: Android (min SDK as per existing project)
**Project Type**: Mobile app
**Performance Goals**: Keyboard appears within one frame of screen becoming visible
**Constraints**: Must work on both first open and back-navigation return; must not break existing search filter behaviour
**Scale/Scope**: 2 files changed (manifest + MainActivity); 1 test file updated

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — scenarios written before design | ✅ Pass | spec.md has Given/When/Then scenarios for both stories |
| SOLID — Single Responsibility | ✅ Pass | Focus/keyboard logic belongs in `onResume()`; no new classes needed |
| SOLID — Open/Closed | ✅ Pass | No existing behaviour is modified; only additive changes |
| TDD — failing test before implementation | ✅ Required | Tests must be written and verified failing before code changes |
| Conventional commits | ✅ Required | All commits via pre-commit-scripts |

**Post-design re-check**: ✅ No violations introduced. Manifest flag is declarative; `requestFocus()` addition to `onResume()` does not change the class's existing responsibility.

## Project Structure

### Documentation (this feature)

```text
specs/020-add-food-ux-fixes/
├── plan.md          ← this file
├── research.md      ← Phase 0 complete
├── quickstart.md    ← Phase 1 complete
└── tasks.md         ← Phase 2 output (/speckit.tasks)
```

### Source Code

```text
app/src/main/AndroidManifest.xml
app/src/main/java/com/nutritrack/app/ui/MainActivity.java
app/src/androidTest/java/com/nutritrack/app/ui/MainActivityTest.java
```

## Phase 0: Research Summary

See [research.md](research.md) for full details.

| Decision | Choice | Rationale |
|----------|--------|-----------|
| Keyboard trigger mechanism | `windowSoftInputMode="stateAlwaysVisible\|adjustResize"` in manifest | Declarative; covers both onCreate and onResume; `adjustResize` keeps cancel button visible above keyboard |
| Focus trigger | `editSearch.requestFocus()` in `onResume()` | Ensures correct field has focus on every appearance |
| Layout change | None required | Existing `layout_weight="1"` on RecyclerView already pins cancel button outside scroll area |
| Test approach | Espresso instrumented tests | Keyboard/focus state requires real Android window |

## Phase 1: Design

### No Data Model Changes

This feature involves no new entities, fields, or state transitions. It is a pure UI behaviour change.

### UI Behaviour Contract

| Trigger | Expected State |
|---------|---------------|
| Activity created (fresh open) | `editSearch.hasFocus() == true`, soft keyboard visible |
| Activity resumed (back-navigation) | `editSearch.hasFocus() == true`, soft keyboard visible |
| User types in search bar | Results filter without additional tap |
| User scrolls food list | Cancel button position unchanged |
| Keyboard dismissed by user | Cancel button moves to bottom edge; list expands to fill space |

## Implementation Tasks (for /speckit.tasks)

### Task 1 — Write failing Espresso test: auto-focus on open (TDD Red)

**File**: `app/src/androidTest/java/com/nutritrack/app/ui/MainActivityTest.java`

Add test `searchFieldHasFocusOnOpen`:
- Launch `MainActivity` with a stub credential + pre-seeded food cache (same setup as existing tests)
- Assert `onView(withId(R.id.editSearch)).check(matches(hasFocus()))`
- Verify test FAILS before implementation

**Acceptance**: Test compiles, runs, and fails with "expected hasFocus but was not focused."

---

### Task 2 — Write failing Espresso test: cancel button pinned at bottom (TDD Red)

**File**: `app/src/androidTest/java/com/nutritrack/app/ui/MainActivityTest.java`

Add test `cancelButtonIsVisibleBelowList`:
- Launch `MainActivity`
- Assert `onView(withId(R.id.btnCancel)).check(matches(isDisplayed()))`
- Type a long query to fill the list: `onView(withId(R.id.editSearch)).perform(typeText("a"))`
- Assert `onView(withId(R.id.btnCancel)).check(matches(isDisplayed()))` still passes
- Assert cancel button is below the RecyclerView (position check via `getLocationOnScreen`)

**Note**: This test may already pass given the existing layout. If it passes before implementation, document it as a pre-passing test (green from the start) and keep it as a regression guard.

---

### Task 3 — Add `windowSoftInputMode` to manifest (TDD Green for Task 1)

**File**: `app/src/main/AndroidManifest.xml`

Change:
```xml
<activity android:name=".ui.MainActivity" android:label="Search Foods" />
```
To:
```xml
<activity
    android:name=".ui.MainActivity"
    android:label="Search Foods"
    android:windowSoftInputMode="stateAlwaysVisible|adjustResize" />
```

**Verify**: Task 1 test now passes (keyboard appears on open).

---

### Task 4 — Add `requestFocus()` to `onResume()` (TDD Green for resume scenario)

**File**: `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`

In `onResume()`, after `editSearch.setText("")` and the existing filter call, add:
```java
editSearch.requestFocus();
```

**Verify**: Keyboard and focus are present after back-navigation return. Existing tests remain green.

---

### Task 5 — Verify all tests pass and commit

Run:
```bash
./gradlew test
./gradlew connectedAndroidTest --tests "*.MainActivityTest"
```

Commit using:
```bash
/Users/wilder/repo/pre-commit-scripts/scripts/feat "auto-focus search bar and pin cancel button on Add Food screen"
```
