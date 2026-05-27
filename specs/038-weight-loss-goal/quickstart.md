# Quickstart: Weight Loss Goal — Manual Verification

**Feature**: 038-weight-loss-goal | **Date**: 2026-05-26

## Prerequisites

- Body stats saved: Male / 35 years / 185 lbs / 5 ft 11 in / Moderately Active
- Known TDEE: ~2,784 kcal (from 037 quickstart)
- App installed on emulator or device

---

## Scenario 1: Default state — no change for existing users

1. Open Settings.
2. Scroll to Body Stats section.
3. **Verify**: A "Weight Goal" spinner is visible below Activity Level, showing "Maintain Weight".
4. Open Dashboard.
5. **Verify**: Target shows "2,784 kcal target" (same as before; 0 deficit applied).

---

## Scenario 2: Select a weight loss goal and verify Dashboard

1. Open Settings → scroll to Body Stats → tap Weight Goal spinner.
2. Select **"Lose 1 lb/wk"** → tap Save.
3. Open Dashboard.
4. **Verify**: Target shows **"2,284 kcal target"** (2,784 − 500 = 2,284).

---

## Scenario 3: Verify all five deficit levels

Repeat the following for each goal, noting the expected Dashboard value:

| Goal | Expected target |
|------|----------------|
| Maintain Weight | 2,784 kcal |
| Lose 0.5 lb/wk | 2,534 kcal |
| Lose 1 lb/wk | 2,284 kcal |
| Lose 1.5 lb/wk | 2,034 kcal |
| Lose 2 lb/wk | 1,784 kcal |

---

## Scenario 4: Persistence across restarts

1. Select **"Lose 0.5 lb/wk"** → tap Save.
2. Force-close the app.
3. Reopen Settings.
4. **Verify**: Weight Goal spinner shows "Lose 0.5 lb/wk".
5. Open Dashboard.
6. **Verify**: Target shows "2,534 kcal target".

---

## Scenario 5: Revert to Maintain Weight

1. Open Settings → tap Weight Goal → select "Maintain Weight" → tap Save.
2. Open Dashboard.
3. **Verify**: Target shows "2,784 kcal target".

---

## Scenario 6: Body stats absent hides target

1. Clear body stats (set age = 0 and save, or uninstall/reinstall without entering stats).
2. Open Dashboard.
3. **Verify**: Target row is hidden regardless of weight goal setting.

---

## Scenario 7: Weekly view hides target

1. With body stats and a weight loss goal set, open Dashboard.
2. Tap "Weekly" toggle.
3. **Verify**: Target row disappears in weekly view.
4. Tap "Daily" toggle.
5. **Verify**: Target row reappears with correct adjusted value.
