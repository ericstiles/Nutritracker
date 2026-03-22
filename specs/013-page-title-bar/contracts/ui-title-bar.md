# UI Contract: include_title_bar

**Component**: `app/src/main/res/layout/include_title_bar.xml`
**Type**: Android layout include (reusable title bar row)
**Used by**: All 8 secondary activities

## Layout Structure

```
LinearLayout (horizontal, match_parent × wrap_content)
├── ImageButton  id=imgTitleBack    (back arrow, 48×48dp, @drawable/ic_chevron_left)
└── TextView     id=textTitleName   (page title, layout_weight=1, textSize=18sp, bold)
```

## View IDs

| ID | Type | Purpose |
|----|------|---------|
| `R.id.imgTitleBack` | ImageButton | Tapping navigates back (calls `finish()`) |
| `R.id.textTitleName` | TextView | Displays the current page name |

## Usage by Activity

| Activity | Page Title String | Title Source |
|----------|------------------|--------------|
| MealDetailActivity | Meal name (e.g., "Breakfast") | Dynamic — passed via Intent extra |
| EditEntriesActivity | "Edit Entries" | `R.string.edit_entries_title` |
| EditEntryActivity | "Edit Entry" | `R.string.edit_entries_title` (or new string) |
| FoodDetailActivity | Food name | Dynamic — passed via Intent extra |
| SettingsActivity | "Settings" | `R.string.settings_title` |
| AddFoodToListActivity | "Add Food to List" | `R.string.add_food_to_list_title` |
| CleanupConfirmActivity | "Clean Up Tabs" | `R.string.cleanup_title` |
| ScanLabelActivity | "Scan Label" | `R.string.scan_label_button` |

## Behavioral Contract

- `imgTitleBack.setOnClickListener(v -> finish())` is wired in every consuming Activity's `onCreate()`.
- `textTitleName` is set via `setText()` in every consuming Activity's `onCreate()`.
- The hardware/system back button continues to work via Android's default `Activity.onBackPressed()` behavior — no override needed.
- The action bar is hidden for all consuming activities via `AppTheme.NoActionBar` in `AndroidManifest.xml`.

## Padding / Sizing Contract

- Container: `paddingTop="4dp"`, `paddingBottom="4dp"`, `paddingStart="4dp"`, `paddingEnd="12dp"`
- `imgTitleBack`: 48×48dp (minimum touch target per Material guidelines)
- `textTitleName`: `textSize="18sp"`, `textStyle="bold"`
- Combined height: ≤56dp (standard Material toolbar height)

## ScanLabelActivity Override

For `ScanLabelActivity` only, the title bar is placed inside a `FrameLayout` root:
- `layout_gravity="top"` — floats the title bar at the top of the screen
- `imgTitleBack` uses `android:tint="@android:color/white"` (white icon on black background)
- `textTitleName` uses `android:textColor="@android:color/white"`
