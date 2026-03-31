# Research: Add Food UX Fixes

## Auto-Focus and Keyboard on Screen Open

**Decision**: Use `android:windowSoftInputMode="stateAlwaysVisible|adjustResize"` on the `MainActivity` manifest entry, combined with `editSearch.requestFocus()` in `onResume()`.

**Rationale**:
- `stateAlwaysVisible` instructs Android to show the soft keyboard every time the activity becomes visible — covers both first open (onCreate) and back-navigation return (onResume). This matches the clarified requirement exactly.
- `stateVisible` would only show on first open (not after back-navigation), so it is ruled out.
- `adjustResize` causes the window to resize when the keyboard appears rather than panning. This is required so the pinned cancel button stays visible above the keyboard instead of being pushed off-screen.
- `requestFocus()` in `onResume()` is needed alongside the manifest flag because `stateAlwaysVisible` shows the keyboard but focus must also be explicitly set to the correct field (other views may steal focus on resume).
- `InputMethodManager.showSoftInput()` called programmatically is an alternative, but it is less reliable across API levels and requires the view to already be attached to the window. The manifest approach is the platform-recommended way.

**Alternatives considered**:
- Programmatic `showSoftInput()` in `onResume()` only: fragile — fails if called before the window is fully visible.
- `android:focusable` + `android:focusableInTouchMode` on the EditText in XML: ensures the field can receive focus but does not guarantee the keyboard appears.
- `stateVisible` in manifest: only applies on first open, not on resume — does not satisfy FR-002 as clarified.

---

## Cancel Button Layout Pinning

**Decision**: No layout changes required — the current `activity_main.xml` already has the correct structure.

**Rationale**:
- The existing layout is a vertical `LinearLayout` with `EditText` (search bar), status TextViews, `RecyclerView` (`layout_height="0dp"` + `layout_weight="1"`), and `Button` (cancel) as direct children in order.
- The `layout_weight="1"` on the RecyclerView causes it to consume all remaining height between the search bar and the cancel button. The cancel button is already outside the RecyclerView and will not scroll.
- With `adjustResize` from the manifest change above, the entire window shrinks when the keyboard appears, and the cancel button remains pinned to the bottom of the shrunken window — visible just above the keyboard.

**Alternatives considered**:
- Migrating to `ConstraintLayout`: unnecessary complexity given the current layout already achieves the goal.
- Wrapping list + button in a `RelativeLayout` with `alignParentBottom`: redundant with the existing LinearLayout + weight approach.

---

## Testing Approach

**Decision**: Espresso instrumented tests for both acceptance scenarios.

**Rationale**:
- Keyboard visibility and button position are inherently UI concerns that require a real Android window — they cannot be tested with JUnit unit tests or Robolectric without significant workarounds.
- Espresso provides `ViewMatchers` and `ViewAssertions` that can verify view positions and visibility states on a real emulator or device.
- The existing test infrastructure already uses Espresso (`MainActivityTest`, `DashboardActivityTest`).

**Keyboard visibility testing note**: Android Espresso does not have a built-in `isKeyboardVisible()` matcher. The standard approach is to use `ViewMatchers.isDisplayed()` on the EditText (which will be focused) combined with checking that the EditText reports `hasFocus() == true`. Alternatively, use `UiDevice` from the UIAutomator library to query keyboard visibility directly. For simplicity, the test will verify `editSearch.hasFocus()` is true (which, combined with `stateAlwaysVisible`, guarantees the keyboard is shown).
