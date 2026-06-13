# Quickstart: Pub/Sub Real-Time Sync Toggle

**Branch**: `061-pubsub-toggle`

## What this feature does

Adds a "Real-time sync" switch to the Settings screen. When turned Off, the app immediately stops its background Pub/Sub polling (no more incoming change notifications) and skips all outgoing publish calls. When turned back On, polling resumes and publish calls go through again. The setting persists across app restarts.

## Files changed

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java` | Add `isPubSubEnabled()` / `setPubSubEnabled()` helpers; bind switch in `onCreate()` |
| `app/src/main/res/layout/activity_settings.xml` | Add `SwitchCompat` row for "Real-time sync" |
| `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` | Guard `startSubscriber()` on pref; handle start/stop in `onActivityResult(RC_SETTINGS)` |
| `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java` | Guard `publishMealChange()` on pref |
| `app/src/main/java/com/nutritrack/app/ui/EditEntryActivity.java` | Guard `publishMealChange()` on pref |
| `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java` | Guard `publishMealChange()` on pref |
| `app/src/test/java/com/nutritrack/app/ui/SettingsActivityTest.java` | Unit tests for `isPubSubEnabled()` / `setPubSubEnabled()` |

## Implementation sketch

### 1. `SettingsActivity.java` — new static helpers

```java
public static boolean isPubSubEnabled(Context context) {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean("pubsub_enabled", true);
}

public static void setPubSubEnabled(Context context, boolean enabled) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean("pubsub_enabled", enabled).apply();
}
```

### 2. `activity_settings.xml` — switch row

Below the existing fields, before the Save button:

```xml
<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:gravity="center_vertical"
    android:padding="8dp">

    <TextView
        android:layout_width="0dp"
        android:layout_weight="1"
        android:layout_height="wrap_content"
        android:text="Real-time sync" />

    <androidx.appcompat.widget.SwitchCompat
        android:id="@+id/switchPubSubEnabled"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content" />
</LinearLayout>
```

### 3. `SettingsActivity.java` — bind in `onCreate()`

```java
SwitchCompat switchPubSub = findViewById(R.id.switchPubSubEnabled);
switchPubSub.setChecked(isPubSubEnabled(this));
switchPubSub.setOnCheckedChangeListener((btn, isChecked) ->
        setPubSubEnabled(this, isChecked));
```

### 4. `DashboardActivity.java` — `startSubscriber()` guard

```java
private void startSubscriber() {
    if (!SettingsActivity.isPubSubEnabled(this)) {
        Log.d(TAG, "startSubscriber: skipped — real-time sync disabled");
        return;
    }
    // ... existing implementation ...
}
```

### 5. `DashboardActivity.java` — `onActivityResult` for RC_SETTINGS

```java
case RC_SETTINGS:
    if (SettingsActivity.isPubSubEnabled(this)) {
        startSubscriber();
    } else {
        stopSubscriber();
    }
    loadDailyTotals(getSelectedTabName());
    break;
```

### 6. Publish guard (same pattern in all three Activities)

```java
private void publishMealChange(String date) {
    if (MainActivity.sharedCredential == null) return;
    if (!SettingsActivity.isPubSubEnabled(this)) return;
    // ... existing publish implementation ...
}
```

## Integration scenarios

### Scenario A: Disable stops subscriber immediately

1. User opens Settings → sees "Real-time sync" switch is On
2. User flips switch to Off → `setPubSubEnabled(this, false)` written to prefs
3. User presses Back → `DashboardActivity.onActivityResult(RC_SETTINGS)` fires
4. `isPubSubEnabled(this)` returns `false` → `stopSubscriber()` is called
5. Logcat: `DashboardActivity: stopSubscriber: subscriber stopped`
6. No further Pub/Sub polls occur

### Scenario B: Disable stops publisher

1. Sync toggle is Off
2. User adds a meal in `FoodDetailActivity`
3. `publishMealChange(date)` checks `isPubSubEnabled(this)` → `false` → returns immediately
4. No Pub/Sub message published; no logcat publish line

### Scenario C: Re-enable resumes subscriber

1. User opens Settings → switch shows Off
2. User flips switch to On → `setPubSubEnabled(this, true)` written
3. User presses Back → `onActivityResult(RC_SETTINGS)` fires
4. `isPubSubEnabled(this)` returns `true` → `startSubscriber()` called
5. Polling resumes; cross-device changes arrive within next poll cycle (~30s)

### Scenario D: Default preserved for new users

1. User installs app, signs in, never opens Settings
2. `isPubSubEnabled(this)` returns default `true`
3. `startSubscriber()` proceeds normally — no change from pre-feature behaviour

### Scenario E: Persists across restart

1. User turns toggle Off, closes app
2. On next launch, `DashboardActivity.startSubscriber()` checks `isPubSubEnabled(this)` → `false` → skips
3. Settings screen opens, switch shows Off
