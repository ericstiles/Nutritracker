# Quickstart: 020 Add Food UX Fixes

## What Changes

Two behaviour improvements to the Add Food screen (`MainActivity`):

1. **Auto-focus + keyboard**: The search bar receives focus and the soft keyboard appears every time the screen becomes visible — on first open and on back-navigation return.
2. **Pinned cancel button**: The cancel button stays at the bottom of the screen regardless of list length or keyboard state (already correct structurally; ensured by `adjustResize`).

## Files Touched

| File | Change |
|------|--------|
| `app/src/main/AndroidManifest.xml` | Add `windowSoftInputMode="stateAlwaysVisible\|adjustResize"` to `MainActivity` entry |
| `app/src/main/java/…/ui/MainActivity.java` | Add `editSearch.requestFocus()` to `onResume()` |
| `app/src/androidTest/java/…/ui/MainActivityTest.java` | Add Espresso tests for auto-focus and button position |

## Key Design Decisions

- `stateAlwaysVisible` handles keyboard display declaratively via the manifest — no `InputMethodManager` code needed.
- `adjustResize` is required so the layout shrinks to fit above the keyboard, keeping the cancel button visible.
- `activity_main.xml` layout requires no changes — the existing `layout_weight="1"` on the RecyclerView already pins the cancel button outside the scroll area.

## Running Tests

```bash
./gradlew connectedAndroidTest --tests "*.MainActivityTest"
```

Requires a connected emulator or device.
