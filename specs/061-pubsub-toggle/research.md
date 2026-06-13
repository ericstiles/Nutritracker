# Research: Pub/Sub Real-Time Sync Toggle

## Decision 1: Where to store the toggle preference

**Decision**: Store as a boolean in the existing `nutritrack_settings` SharedPreferences file under the key `"pubsub_enabled"` (default `true`).

**Rationale**: All other user-facing settings (spreadsheet ID, protein/fiber goals, TDEE values, body stats) live in `"nutritrack_settings"` via `SettingsActivity`. Adding the toggle there follows the existing convention exactly. A static helper pair `isPubSubEnabled(Context)` / `setPubSubEnabled(Context, boolean)` on `SettingsActivity` matches the pattern used by every other setting (`getSpreadsheetId`, `getProteinGoal`, etc.).

**Alternatives considered**:
- Separate preferences file — unnecessary fragmentation; no isolation benefit
- In-memory only — does not survive restarts, violating FR-006

---

## Decision 2: UI control type in SettingsActivity

**Decision**: Add a `SwitchCompat` (Material switch widget) to `activity_settings.xml` with label "Real-time sync". Read current value on `onCreate`, write on state change via `OnCheckedChangeListener`.

**Rationale**: `SwitchCompat` is the Android idiom for a binary on/off setting. The existing settings layout uses `TextInputEditText` for text values; a switch is the appropriate complement for a boolean. No new dependency needed — Material Components is already on the classpath.

**Alternatives considered**:
- `CheckBox` — less recognisable as a settings toggle in Material Design
- Button that cycles state — non-standard and verbose

---

## Decision 3: How disabling stops the subscriber

**Decision**: When the user turns the toggle Off, call `stopSubscriber()` on `DashboardActivity` immediately from `onActivityResult` (the Settings screen already returns `RC_SETTINGS`). When the user turns it On, call `startSubscriber()` in the same callback.

**Rationale**: `DashboardActivity` already has `startSubscriber()` and `stopSubscriber()` methods and listens for `RC_SETTINGS` returns to reload settings (`onSignedIn` path re-reads prefs). The toggle simply adds a branch: if now disabled, stop; if now enabled, start. No new lifecycle hook needed.

**Alternatives considered**:
- A broadcast from SettingsActivity to DashboardActivity — more complex; `onActivityResult` is already the established callback path
- Polling the preference on every poll cycle — does not meet the "immediately" requirement in FR-002 and FR-004

---

## Decision 4: How disabling stops the publisher

**Decision**: Each publish call site (`FoodDetailActivity.publishMealChange()`, `EditEntryActivity.publishMealChange()`, `MealDetailActivity.publishMealChange()`, `DashboardActivity.pushMeals()`, etc.) checks `SettingsActivity.isPubSubEnabled(context)` at call time before building the publisher or calling `notifyChange()`. If disabled, the call returns immediately.

**Rationale**: The publish calls are already guarded by `MainActivity.sharedCredential == null` checks. Adding an `isPubSubEnabled` check at the same guard point is the minimal-diff, no-new-abstraction approach. Since the preference is read from SharedPreferences at call time, it is always current.

**Alternatives considered**:
- A singleton "sync enabled" flag held in memory — requires synchronisation and initialisation; SharedPreferences read is cheap enough
- Wrapping all publish calls in a new `PublishGate` port — cleaner architecturally but over-engineered for a single boolean check

---

## Decision 5: Branch dependency — rebase 061 onto 060

**Decision**: The first task is to rebase `061-pubsub-toggle` onto `060-meal-sync-on-receive` so the full pubsub infrastructure (handlers, adapter, `SheetsMealSyncAdapter`, etc.) is available on this branch.

**Rationale**: `061-pubsub-toggle` was branched from `main`, which predates the pubsub work on branches 058–060. The toggle feature has nothing to add to the implementation layer until all the components it toggles exist in the branch.

---

## Existing Infrastructure (no changes needed)

| Component | Location (060 branch) | Role |
|-----------|----------------------|------|
| `SettingsActivity.PREFS_NAME` | `ui/SettingsActivity.java` | SharedPreferences name constant |
| `SettingsActivity.getSpreadsheetId()` | `ui/SettingsActivity.java` | Pattern to follow for new boolean pref |
| `DashboardActivity.startSubscriber()` | `ui/DashboardActivity.java` | Start polling Pub/Sub |
| `DashboardActivity.stopSubscriber()` | `ui/DashboardActivity.java` | Stop polling Pub/Sub |
| `RC_SETTINGS` result code | `ui/DashboardActivity.java` | Already wired for settings-return handling |
| `FoodDetailActivity.publishMealChange()` | `ui/FoodDetailActivity.java` | Publish guard to extend |
| `EditEntryActivity.publishMealChange()` | `ui/EditEntryActivity.java` | Publish guard to extend |
| `MealDetailActivity.publishMealChange()` | `ui/MealDetailActivity.java` | Publish guard to extend |
| `MealSyncService.pushMeals()` | `service/MealSyncService.java` | Publish on manual push (excluded from toggle per FR-009) |
