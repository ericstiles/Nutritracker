# Tasks: Pub/Sub Real-Time Sync Toggle

**Input**: Design documents from `/specs/061-pubsub-toggle/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2)
- Include exact file paths in descriptions

---

## Phase 1: Setup

**Purpose**: Rebase branch onto 060 to inherit all Pub/Sub infrastructure, then verify build.

- [x] T001 Rebase branch `061-pubsub-toggle` onto `060-meal-sync-on-receive` so that `startSubscriber()`, `stopSubscriber()`, `DashboardActivity.RC_SETTINGS`, `FoodDetailActivity.publishMealChange()`, `EditEntryActivity.publishMealChange()`, and `MealDetailActivity.publishMealChange()` are all available
- [x] T002 Verify clean build after rebase: run `./gradlew assembleDebug` and confirm no errors

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Add the `isPubSubEnabled()` / `setPubSubEnabled()` preference helpers to `SettingsActivity` — used by all subsequent tasks.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [x] T003 Add static helper methods `isPubSubEnabled(Context)` and `setPubSubEnabled(Context, boolean)` to `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java`, reading/writing `"pubsub_enabled"` (boolean, default `true`) from the existing `PREFS_NAME` SharedPreferences file
- [x] T004 Add unit tests for `isPubSubEnabled()` and `setPubSubEnabled()` in `app/src/test/java/com/nutritrack/app/ui/SettingsActivityTest.java` — verify default returns `true`, verify write-then-read round-trip for `false` and `true`

**Checkpoint**: Foundation ready — `SettingsActivity.isPubSubEnabled(ctx)` compiles and tests pass before proceeding.

---

## Phase 3: User Story 1 — Disable real-time sync from Settings (Priority: P1) 🎯 MVP

**Goal**: User opens Settings, flips "Real-time sync" to Off, returns to Dashboard — subscriber stops immediately and publish calls are suppressed. State persists across restart.

**Independent Test**: Open Settings, flip toggle to Off, return to dashboard, add a meal, confirm no publish logcat line appears. Force-stop and relaunch the app; open Settings and confirm toggle still shows Off.

### Implementation for User Story 1

- [x] T005 [US1] Add a `SwitchCompat` row labelled "Real-time sync" to `app/src/main/res/layout/activity_settings.xml` — place it below the existing fields, before the Save button, in a horizontal `LinearLayout` with `android:id="@+id/switchPubSubEnabled"`
- [x] T006 [US1] Bind `switchPubSubEnabled` in `SettingsActivity.onCreate()` in `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java`: call `switchPubSub.setChecked(isPubSubEnabled(this))` and wire `setOnCheckedChangeListener` to call `setPubSubEnabled(this, isChecked)`
- [x] T007 [US1] Guard `startSubscriber()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: add an early-return at the top of `startSubscriber()` — `if (!SettingsActivity.isPubSubEnabled(this)) { Log.d(TAG, "startSubscriber: skipped — real-time sync disabled"); return; }`
- [x] T008 [US1] Handle toggle change in `DashboardActivity.onActivityResult()` for the `RC_SETTINGS` case in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: after settings return, if `isPubSubEnabled(this)` call `startSubscriber()`, else call `stopSubscriber()`
- [x] T009 [P] [US1] Add publish guard to `publishMealChange(String date)` in `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`: add `if (!SettingsActivity.isPubSubEnabled(this)) return;` after the existing credential null-guard
- [x] T010 [P] [US1] Add publish guard to `publishMealChange(String date)` in `app/src/main/java/com/nutritrack/app/ui/EditEntryActivity.java`: add `if (!SettingsActivity.isPubSubEnabled(this)) return;` after the existing credential null-guard
- [x] T011 [P] [US1] Add publish guard to `publishMealChange(String date)` in `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java`: add `if (!SettingsActivity.isPubSubEnabled(this)) return;` after the existing credential null-guard

**Checkpoint**: US1 complete — toggle Off silences subscriber and publisher; preference survives restart.

---

## Phase 4: User Story 2 — Re-enable real-time sync from Settings (Priority: P2)

**Goal**: User returns to Settings and flips toggle back to On — subscriber restarts immediately, publish calls resume. No app restart needed.

**Independent Test**: With toggle Off, flip back to On in Settings; return to Dashboard; make a change on a second device and confirm the first device updates within 60 seconds.

*Note: The `onActivityResult(RC_SETTINGS)` branch added in T008 already handles the On path (`startSubscriber()` is called when `isPubSubEnabled()` returns `true`). This phase validates and confirms that path.*

### Implementation for User Story 2

- [x] T012 [US2] Verify `DashboardActivity.onActivityResult()` RC_SETTINGS branch in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` calls `startSubscriber()` when `isPubSubEnabled(this)` returns `true` — the code from T008 covers this; confirm no additional changes are needed and add a logcat line `Log.d(TAG, "startSubscriber: real-time sync re-enabled")` inside `startSubscriber()` after the guard (so re-enable is observable in logcat)

**Checkpoint**: US1 + US2 complete — toggle operates symmetrically in both directions without app restart.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [x] T013 Run unit tests and confirm all pass: `./gradlew test`
- [ ] T014 Run a full debug build and install on emulator/device to manually verify Scenarios A–E from `specs/061-pubsub-toggle/quickstart.md`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — start immediately
- **Phase 2 (Foundational)**: Depends on Phase 1 completion — BLOCKS all user stories
- **Phase 3 (US1)**: Depends on Phase 2 completion
- **Phase 4 (US2)**: Depends on Phase 3 completion (re-enable path shares the `onActivityResult` branch from T008)
- **Phase 5 (Polish)**: Depends on Phase 4 completion

### Parallel Opportunities Within User Story 1

T009, T010, and T011 each modify a different Activity file with an identical one-line guard. They can execute in parallel:

```bash
# Run simultaneously:
Task: "Add publish guard in FoodDetailActivity (T009)"
Task: "Add publish guard in EditEntryActivity (T010)"
Task: "Add publish guard in MealDetailActivity (T011)"
```

---

## Implementation Strategy

### MVP First (User Story 1)

1. Phase 1: Rebase onto 060 — verify build
2. Phase 2: Add `isPubSubEnabled()` / `setPubSubEnabled()` + unit tests
3. Phase 3: Layout change → `SettingsActivity` binding → `DashboardActivity` guard + `onActivityResult` → three publish guards (parallel)
4. **STOP and VALIDATE**: Manually test toggle Off behaviour per quickstart Scenarios A, B, D, E
5. Proceed to Phase 4 (US2) which confirms the On path

### Incremental Delivery

1. Phases 1–2 → helpers available
2. Phase 3 → toggle Off fully working (MVP)
3. Phase 4 → toggle On confirmed (complete feature)
4. Phase 5 → validated and shipped

---

## Notes

- [P] tasks affect different files and have no mutual dependencies
- Manual push/pull (`MealSyncService.pushMeals()`) must NOT be guarded — FR-009 explicitly excludes it
- `SwitchCompat` is already on the classpath via Material Components — no new dependency
- Default `true` in `isPubSubEnabled()` preserves existing behaviour for users who never open Settings (FR-007)
