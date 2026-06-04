# Implementation Plan: Fix Saving Servings

**Branch**: `043-fix-saving-servings` | **Date**: 2026-06-03 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/043-fix-saving-servings/spec.md`

## Summary

Two Android Activities (`FoodDetailActivity`, `EditEntryActivity`) each maintain a `double currentServings` field that is only updated by the +/– stepper buttons. When a user types a value directly into the `editServings` EditText, `currentServings` is not updated, so the original default is saved instead. The fix reads from the EditText at save time in both activities.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK, Material Design Components (existing — no new deps)
**Storage**: SQLite via `SqliteEntryRepository` (local) — no schema changes
**Testing**: JUnit 4, Robolectric (unit), Espresso (instrumented — optional manual check)
**Target Platform**: Android
**Project Type**: Mobile app
**Performance Goals**: N/A — single EditText parse
**Constraints**: Minimal diff — two save-listener changes only
**Scale/Scope**: Two Activities, one fix pattern each

## Constitution Check

| Principle | Status | Notes |
|---|---|---|
| BDD | PASS | Acceptance scenarios in spec cover the fix and regression |
| SOLID — SRP | PASS | No layer changes; fix stays within UI input handling |
| SOLID — OCP | PASS | No new abstractions needed for this minimal fix |
| TDD | REQUIRED | Tests written and confirmed RED before implementation |

## Phase Structure

### Phase 1: Fix `FoodDetailActivity` (Insert Flow)

**Files touched**:
- `app/src/test/.../FoodDetailActivityTest.java` — new test class (TDD RED first)
- `app/src/main/.../FoodDetailActivity.java` — fix in `setupInsertButton()`

**Fix**: In `setupInsertButton()`, replace `currentServings` with parsed `editServings.getText()`:

```java
String raw = editServings.getText().toString().trim();
double servings;
try {
    servings = Double.parseDouble(raw);
} catch (NumberFormatException e) {
    editServings.setError(getString(R.string.error_invalid_serving));
    btnInsert.setEnabled(true);
    return;
}
if (servings < MIN_SERVINGS) {
    editServings.setError(getString(R.string.error_invalid_serving));
    btnInsert.setEnabled(true);
    return;
}
FoodEntry entry = new FoodEntry(food.getName(), servings, selectedMealCategory);
```

### Phase 2: Fix `EditEntryActivity` (Edit Flow)

**Files touched**:
- `app/src/test/.../EditEntryActivityTest.java` — new test class (TDD RED first)
- `app/src/main/.../EditEntryActivity.java` — fix in `setupButtons()`

**Fix**: Same pattern in `setupButtons()` — parse `editServings.getText()` at save time instead of using `currentServings`.

### Phase 3: Regression + Polish

- Run full unit test suite
- Verify no unrelated tests broken

## Test Strategy (TDD)

Per constitution — tests MUST be written and verified FAIL before implementation:

1. Write `FoodDetailActivityTest` with SC-A through SC-D (quickstart.md) → verify RED
2. Fix `FoodDetailActivity` → verify GREEN
3. Write `EditEntryActivityTest` with SC-E through SC-G → verify RED
4. Fix `EditEntryActivity` → verify GREEN

### Test approach

`FoodDetailActivity` and `EditEntryActivity` instantiate DAOs and repositories directly inside their click handlers, which makes them difficult to unit test in isolation via Robolectric without dependency injection. Options:

**Option A (recommended)**: Extract a package-private `buildInsertArgs()` / `buildSaveArgs()` method that reads from the EditText and returns a validated serving value (or throws), and test that method directly via Robolectric.

**Option B**: Use Espresso instrumented tests. These require a connected device/emulator — they will be noted as optional if no device available during CI.

**Option C**: Refactor to inject the repository (heavier, out of scope for a bug fix).

→ **Plan proceeds with Option A** for the unit test, plus manual Espresso verification on device.

## Key Files

| File | Change |
|---|---|
| `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java` | Fix `setupInsertButton()` — parse EditText at save |
| `app/src/main/java/com/nutritrack/app/ui/EditEntryActivity.java` | Fix `setupButtons()` — parse EditText at save |
| `app/src/test/java/com/nutritrack/app/ui/FoodDetailActivityServingsTest.java` | New: SC-A through SC-D |
| `app/src/test/java/com/nutritrack/app/ui/EditEntryActivityServingsTest.java` | New: SC-E through SC-G |

## Dependency Graph

```
T001 (test FoodDetail RED) → T002 (fix FoodDetail GREEN)
T003 (test EditEntry RED)  → T004 (fix EditEntry GREEN)
T005 (full test run)
```

T001–T002 and T003–T004 can run in parallel.
