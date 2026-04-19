# Quickstart: Compact Layout Padding Reduction

**Feature**: 028-meal-context-add-food | **Date**: 2026-04-18

## What this does

Edits Android XML layout files to reduce padding, margins, and text sizes for a denser UI. Zero Java code changes.

## Files to change

### 18sp → 15sp (text size)

```
app/src/main/res/layout/activity_food_detail.xml        line 48
app/src/main/res/layout/activity_cleanup_confirm.xml    line 48
app/src/main/res/layout/include_title_bar.xml           line 25
app/src/main/res/layout/activity_edit_entry.xml         line 49
app/src/main/res/layout/activity_scan_label.xml         line 71
app/src/main/res/layout/activity_dashboard.xml          line 284
```

### 24dp → 8dp (root padding)

```
app/src/main/res/layout/activity_cleanup_confirm.xml    line 6   android:padding="24dp"
```

### 16dp → 8dp (card / item inner padding)

```
app/src/main/res/layout/activity_main.xml               line 6   android:padding="16dp"  (root)
app/src/main/res/layout/item_food.xml                   line 6   android:padding="16dp"
app/src/main/res/layout/item_entry.xml                  line 6   android:padding="16dp"
app/src/main/res/layout/activity_meal_detail.xml        line 146 android:padding="16dp"
app/src/main/res/layout/activity_dashboard.xml          line 168 android:padding="16dp"
```

### 16dp → 6dp (section-group vertical margins)

```
app/src/main/res/layout/activity_cleanup_confirm.xml    line 40  layout_marginBottom="16dp"
app/src/main/res/layout/activity_cleanup_confirm.xml    line 88  layout_marginTop="16dp"
app/src/main/res/layout/activity_settings.xml           line 67  layout_marginBottom="16dp"
app/src/main/res/layout/activity_settings.xml           line 89  layout_marginBottom="16dp"
app/src/main/res/layout/activity_scan_label.xml         line 26  layout_marginBottom="16dp"
app/src/main/res/layout/activity_add_food_to_list.xml   line 18  layout_marginBottom="16dp"
app/src/main/res/layout/activity_sign_in.xml            line 28  layout_marginBottom="16dp"
app/src/main/res/layout/activity_sign_in.xml            line 35  layout_marginTop="16dp"
```

### 12dp → 4dp (nutrition row spacing)

```
app/src/main/res/layout/activity_dashboard.xml          line 269 layout_marginBottom="12dp"
```

### Button height / padding (add or override)

Locate all `<Button>` and `<MaterialButton>` elements in the above files and set:
- `android:layout_height="32dp"`
- `android:paddingTop="4dp"`
- `android:paddingBottom="4dp"`

## Verification

After all edits, run:

```bash
grep -r '"18sp"\|"24dp"' app/src/main/res/layout/
```

Expected: zero matches in the layout files that were edited.

Also run:
```bash
./gradlew test
```

And if device available:
```bash
./gradlew connectedAndroidTest
```

## Scenario to test manually

1. Open app → Dashboard → confirm denser nutrition rows and smaller title text
2. Tap a meal chip → MealDetailActivity → confirm tighter card padding
3. Tap a food item → FoodDetail → confirm label text is smaller, form is still usable
4. Navigate to Settings → confirm section spacing is tighter
5. Confirm all buttons are still tappable and labels are fully visible at 32dp height
