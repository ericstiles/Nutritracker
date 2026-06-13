# Data Model: Pub/Sub Real-Time Sync Toggle

**Feature**: 061-pubsub-toggle  
**Date**: 2026-06-13

## No Schema Changes

This feature adds no new SQLite tables, columns, or migrations. Persistence is handled entirely by an existing SharedPreferences file.

---

## New Preference Key

### `"pubsub_enabled"` in `nutritrack_settings`

| Attribute | Value |
|-----------|-------|
| Preference file | `"nutritrack_settings"` (existing, shared with all other settings) |
| Key | `"pubsub_enabled"` |
| Type | `boolean` |
| Default | `true` |
| Meaning | `true` = real-time sync active; `false` = sync stopped |

---

## New Static Methods on `SettingsActivity`

Following the same pattern as `getSpreadsheetId()`, `getProteinGoal()`, etc.:

```
isPubSubEnabled(Context context) → boolean
    Returns: prefs.getBoolean("pubsub_enabled", true)

setPubSubEnabled(Context context, boolean enabled)
    Writes: prefs.edit().putBoolean("pubsub_enabled", enabled).apply()
```

---

## Affected Call Sites (read preference at call time)

### Subscribe side — `DashboardActivity`

| Method | Change |
|--------|--------|
| `startSubscriber()` | Add early return if `!SettingsActivity.isPubSubEnabled(this)` |
| `onActivityResult(RC_SETTINGS)` | After settings return: if now disabled → `stopSubscriber()`; if now enabled → `startSubscriber()` |

### Publish side — guard added to each site

| File | Method | Guard location |
|------|--------|---------------|
| `FoodDetailActivity.java` | `publishMealChange(date)` | Top of method, before building publisher |
| `EditEntryActivity.java` | `publishMealChange(date)` | Top of method, before building publisher |
| `MealDetailActivity.java` | `publishMealChange(date)` | Top of method, before building publisher |

**Manual push/pull** (`MealSyncService.pushMeals()`, workout/weight push buttons) is **not guarded** — FR-009 excludes manual operations from the toggle.

---

## UI Change

### `activity_settings.xml`

Add one new row below the existing fields:

| Element | ID | Label |
|---------|-----|-------|
| `SwitchCompat` | `@+id/switchPubSubEnabled` | "Real-time sync" |

### `SettingsActivity.java`

- Bind `switchPubSubEnabled` in `onCreate()`
- Set initial checked state from `isPubSubEnabled(this)`
- On `setOnCheckedChangeListener`: call `setPubSubEnabled(this, isChecked)`
