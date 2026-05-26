# Quickstart: TDEE Body Stats Display

**Branch**: `037-tdee-body-stats` | **Date**: 2026-05-26

---

## How to Verify the Feature (Manual Test)

### Step 1: Open Settings and Enter Body Stats

1. Launch the app and navigate to Settings.
2. Scroll to the new **Body Stats** section.
3. Enter:
   - Sex: Male
   - Age: 35
   - Weight: 185 lbs
   - Height: 5 ft 11 in
   - Activity Level: Moderately Active
4. Tap **Save**.

### Step 2: Verify Dashboard Shows Daily Target

1. Navigate back to the dashboard.
2. Verify a **Daily Target** row appears showing a value near **2,784 kcal** (±1 kcal rounding).
3. The existing consumed-calorie row must still be visible alongside the target.

### Step 3: Verify Persistence

1. Force-close the app and reopen it.
2. Verify the Daily Target still shows the same value without re-entering body stats.
3. Open Settings → Body Stats section should be pre-populated with the saved values.

### Step 4: Verify Update on Stat Change

1. In Settings, change Activity Level to **Sedentary** and tap Save.
2. Return to dashboard.
3. Verify Daily Target updates to near **2,156 kcal** (Sedentary: 1796 BMR × 1.2).

### Step 5: Verify Hidden When Stats Absent

1. In Settings, clear the Age field (leave blank) and tap Save. The app should show a validation error and not save.
2. Instead, fresh install (or clear app data) and open the dashboard immediately.
3. Verify no Daily Target row appears — only the consumed-calorie row is shown.

### Step 6: Verify Weekly View Exclusion

1. On the dashboard, switch to Weekly view using the toggle.
2. Verify the Daily Target row is not shown in weekly view.
3. Switch back to Daily view — target reappears.

---

## Reference TDEE Values for Testing

| Sex | Age | Weight | Height | Activity | Expected TDEE |
|-----|-----|--------|--------|----------|--------------|
| Male | 35 | 185 lbs | 5ft 11in | Moderately Active | ~2,784 kcal |
| Male | 35 | 185 lbs | 5ft 11in | Sedentary | ~2,155 kcal |
| Female | 28 | 140 lbs | 5ft 5in | Lightly Active | ~1,853 kcal |
| Male | 50 | 220 lbs | 6ft 2in | Sedentary | ~2,310 kcal |
| Female | 45 | 160 lbs | 5ft 8in | Very Active | ~2,530 kcal |

---

## Validation Boundaries to Test

| Field | Min valid | Max valid | Below min | Above max |
|-------|-----------|-----------|-----------|-----------|
| Age | 10 | 120 | 9 → error | 121 → error |
| Weight | 50 lbs | 700 lbs | 49 → error | 701 → error |
| Height | 3ft 0in | 8ft 11in | 2ft 11in → error | 9ft 0in → error |

---

## Mifflin-St Jeor Formula Reference

**Male BMR**:  (10 × weight_kg) + (6.25 × height_cm) − (5 × age) + 5  
**Female BMR**: (10 × weight_kg) + (6.25 × height_cm) − (5 × age) − 161  
**TDEE** = BMR × activity_multiplier, rounded to nearest integer

**Unit conversions**:
- Pounds to kg: × 0.453592
- Total inches to cm: × 2.54

**Manual check (Male, 35, 185 lbs, 5ft 11in, Moderately Active)**:
```
weight_kg = 185 × 0.453592 = 83.914 kg
height_cm = 71 × 2.54 = 180.34 cm
BMR = (10 × 83.914) + (6.25 × 180.34) − (5 × 35) + 5
    = 839.14 + 1127.13 − 175 + 5 = 1796.27 kcal
TDEE = 1796.27 × 1.55 = 2784 kcal (rounded)
```

---

## SharedPreferences Keys (for debugging)

```bash
# Pull prefs from a rooted device or emulator
adb pull /data/data/com.nutritrack.app/shared_prefs/nutritrack_settings.xml /tmp/

cat /tmp/nutritrack_settings.xml
# Should contain:
#   body_sex = "MALE"
#   body_age = 35
#   body_weight_lbs = 185
#   body_height_feet = 5
#   body_height_inches = 11
#   body_activity_level = "MODERATELY_ACTIVE"
```
