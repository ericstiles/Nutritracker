# NutriTrack Wireframes

ASCII wireframes for all UI screens. Each frame represents a phone screen (~360×800dp).

---

## 1. Sign In

```
┌─────────────────────────────┐
│                             │
│                             │
│                             │
│                             │
│       NutriTrack            │
│       (bold, 32sp)          │
│                             │
│                             │
│                             │
│      ┌─────────────────┐    │
│      │  Sign in with   │    │
│      │     Google      │    │
│      └─────────────────┘    │
│                             │
│                             │
│                             │
│                             │
└─────────────────────────────┘
```

---

## 2. Dashboard

```
┌─────────────────────────────┐
│ NutriTrack          ⚙  ⋮   │  ← action bar (Settings, Sign Out)
├─────────────────────────────┤
│ NutriTrack                  │  ← title (24sp bold)
│                             │
│ ┌──────────┬──────────────┐ │  ← Daily / Weekly toggle
│ │  Daily   │    Weekly    │ │
│ └──────────┴──────────────┘ │
│                             │
│ ┌─────────────────────────┐ │  ← Nutrition card
│ │ Calories           0    │ │    (loading overlay appears
│ │ Fat Calories       0    │ │     here when fetching)
│ │ Protein         0g (0%) │ │
│ │ Fiber           0g (0%) │ │
│ └─────────────────────────┘ │
│                             │
│ ┌──────────┬──────────────┐ │  ← Meal quick-link chips
│ │Breakfast │   Snack 1    │ │
│ ├──────────┼──────────────┤ │
│ │  Lunch   │   Snack 2    │ │
│ ├──────────┼──────────────┤ │
│ │  Dinner  │   Snack 3    │ │
│ └──────────┴──────────────┘ │
│                             │
│  ◀  3/19  ▶  📅  [ Today ] │  ← Date selector row
│                             │
│                             │  ← spacer (pushes buttons down)
│                             │
│ ┌─────────────────────────┐ │
│ │       Add Food          │ │
│ ├─────────────────────────┤ │
│ │     Edit Entries        │ │  ← outlined
│ ├─────────────────────────┤ │
│ │     Add to List         │ │  ← outlined
│ └─────────────────────────┘ │
└─────────────────────────────┘
```

**Weekly view** — nutrition card shows totals + daily averages, weekly info label appears above the card.

---

## 3. Food Search  *(MainActivity)*

```
┌─────────────────────────────┐
│ 🔍 Search foods...          │  ← search field
│─────────────────────────────│
│ Chicken Breast              │  ← food list (RecyclerView)
│ Greek Yogurt                │
│ Oatmeal                     │
│ Eggs                        │
│ Almonds                     │
│ Brown Rice                  │
│ ...                         │
│                             │
│                             │
│                             │
│                             │
│                             │
│ ┌─────────────────────────┐ │
│ │         Cancel          │ │
│ └─────────────────────────┘ │
└─────────────────────────────┘
```

*Empty state:* "No foods found" message replaces list.
*Loading state:* "Loading foods…" message shown while fetching.
*Typing + Enter:* dialog asks to add as custom food.

---

## 4. Food Detail  *(FoodDetailActivity)*

```
┌─────────────────────────────┐
│ Chicken Breast              │  ← food name (24sp bold)
│ 1.0 serving per serving     │  ← serving unit (secondary)
│                             │
│ Servings  [−] [ 1.0 ] [+]  │  ← stepper
│                             │
│ ┌─────────────────────────┐ │  ← nutrition preview card
│ │ Calories           250  │ │
│ │ Fat Calories        45  │ │
│ │ Protein           30g   │ │
│ │ Fiber              0g   │ │
│ │ Carbs              0g   │ │
│ └─────────────────────────┘ │
│                             │
│ Meal                        │  ← meal label (bold)
│ ┌──────────┬──────────────┐ │
│ │Breakfast │   Snack 1    │ │  ← choice chips (one selectable)
│ ├──────────┼──────────────┤ │
│ │  Lunch ✓ │   Snack 2    │ │  ← checked = pre-selected or tapped
│ ├──────────┼──────────────┤ │
│ │  Dinner  │   Snack 3    │ │
│ └──────────┴──────────────┘ │
│                             │
│ ┌─────────────────────────┐ │
│ │         Insert          │ │
│ └─────────────────────────┘ │
│          Cancel             │  ← borderless
└─────────────────────────────┘
```

---

## 5. Edit Entries  *(EditEntriesActivity)*

```
┌─────────────────────────────┐
│ Entries — 3/19     [Cancel] │  ← title bar
│─────────────────────────────│
│ Chicken Breast · Lunch      │  ← entry row (tap to edit)
│ 1.0 srv · 250 cal           │
│─────────────────────────────│
│ Greek Yogurt · Breakfast    │
│ 2.0 srv · 180 cal           │
│─────────────────────────────│
│ Oatmeal · Breakfast         │
│ 1.0 srv · 150 cal           │
│─────────────────────────────│
│                             │
│                             │
│                             │
│                             │
└─────────────────────────────┘
```

*Empty state:* "No entries for this date" message.

---

## 6. Edit Entry  *(EditEntryActivity)*

```
┌─────────────────────────────┐
│ Chicken Breast              │  ← food name (read-only, 24sp bold)
│                             │
│ Servings  [−] [ 1.0 ] [+]  │  ← stepper
│                             │
│ Meal                        │
│ ┌──────────┬──────────────┐ │
│ │Breakfast │   Snack 1    │ │
│ ├──────────┼──────────────┤ │
│ │  Lunch ✓ │   Snack 2    │ │  ← current meal pre-checked
│ ├──────────┼──────────────┤ │
│ │  Dinner  │   Snack 3    │ │
│ └──────────┴──────────────┘ │
│                             │
│ ┌─────────────────────────┐ │
│ │          Save           │ │
│ └─────────────────────────┘ │
│ ┌─────────────────────────┐ │
│ │    Delete this entry    │ │  ← destructive / outlined
│ └─────────────────────────┘ │
│          Cancel             │  ← borderless
└─────────────────────────────┘
```

---

## 7. Settings  *(SettingsActivity)*

```
┌─────────────────────────────┐
│ Settings                    │  ← title (24sp bold)
│                             │
│ ┌─────────────────────────┐ │
│ │ Spreadsheet ID          │ │  ← text input
│ └─────────────────────────┘ │
│ ┌─────────────────────────┐ │
│ │ Protein goal (g/day)    │ │  ← number input
│ └─────────────────────────┘ │
│ ┌─────────────────────────┐ │
│ │ Fiber goal (g/day)      │ │  ← number input
│ └─────────────────────────┘ │
│                             │
│ ─────────────────────────── │  ← divider
│                             │
│ ┌─────────────────────────┐ │
│ │ Number of oldest tabs   │ │  ← number input
│ │ to delete               │ │
│ └─────────────────────────┘ │
│ ┌─────────────────────────┐ │
│ │   Clean Up Old Tabs     │ │  ← outlined button
│ └─────────────────────────┘ │
│ ┌─────────────────────────┐ │
│ │          Save           │ │  ← filled button
│ └─────────────────────────┘ │
└─────────────────────────────┘
```

---

## 8. Cleanup Confirm  *(CleanupConfirmActivity)*

**Loading state:**
```
┌─────────────────────────────┐
│ Delete Tabs                 │  ← title (24sp bold)
│                             │
│                             │
│            ◌               │  ← spinner
│      Loading tabs…          │
│                             │
│                             │
└─────────────────────────────┘
```

**Preview state:**
```
┌─────────────────────────────┐
│ Delete Tabs                 │
│                             │
│ 4 tabs will be deleted:     │
│─────────────────────────────│
│ 3/1/25                      │  ← candidate list (RecyclerView)
│ 3/2/25                      │
│ 3/3/25                      │
│ 3/4/25                      │
│                             │
│                             │
│                 [Cancel] [Delete] │
└─────────────────────────────┘
```

**Result / Error state:**
```
┌─────────────────────────────┐
│ Delete Tabs                 │
│                             │
│ Deleted 4 tabs.             │  ← result summary (or error in red)
│                             │
│                             │
│                      [Done] │
└─────────────────────────────┘
```

---

## 9. Add Food to List  *(AddFoodToListActivity)*

```
┌─────────────────────────────┐
│ Add Food to List            │  ← title (24sp bold, scrollable)
│                             │
│ ┌─────────────────────────┐ │
│ │ Food name               │ │
│ └─────────────────────────┘ │
│ ┌─────────────────────────┐ │
│ │ Category                │ │
│ └─────────────────────────┘ │
│ ┌─────────────┐ ┌─────────┐ │
│ │ Serving size│ │  Unit   │ │
│ └─────────────┘ └─────────┘ │
│                             │
│ Nutrition                   │  ← section header (bold)
│ ┌─────────────────────────┐ │
│ │ Calories                │ │
│ └─────────────────────────┘ │
│ Fat calories (computed)     │
│ ┌─────────────────────────┐ │
│ │ Protein                 │ │
│ └─────────────────────────┘ │
│ ┌─────────────┐ ┌─────────┐ │
│ │ Total Fat   │ │ Sat Fat │ │
│ └─────────────┘ └─────────┘ │
│ ┌─────────────────────────┐ │
│ │ Carbohydrates           │ │
│ └─────────────────────────┘ │
│ ┌─────────────┐ ┌─────────┐ │
│ │   Fiber     │ │Net Carbs│ │
│ └─────────────┘ └─────────┘ │
│ ┌─────────────┐ ┌─────────┐ │
│ │   Sugar     │ │Cholest. │ │
│ └─────────────┘ └─────────┘ │
│ ┌─────────────┐ ┌─────────┐ │
│ │   Sodium    │ │Potassium│ │
│ └─────────────┘ └─────────┘ │
│ ┌─────────────────────────┐ │
│ │      Scan Label         │ │  ← outlined
│ └─────────────────────────┘ │
│ ┌─────────────────────────┐ │
│ │      Save Food          │ │  ← filled
│ └─────────────────────────┘ │
│ ┌─────────────────────────┐ │
│ │         Cancel          │ │  ← outlined
│ └─────────────────────────┘ │
└─────────────────────────────┘
```

---

## 10. Scan Label  *(ScanLabelActivity)*

```
┌─────────────────────────────┐
│                             │
│                             │
│  ░░░░░░░░░░░░░░░░░░░░░░░░  │
│  ░                        ░ │
│  ░    [ camera preview ]  ░ │  ← full-screen black background
│  ░                        ░ │    with live camera feed
│  ░░░░░░░░░░░░░░░░░░░░░░░░  │
│                             │
│           ◌                 │  ← spinner (while processing)
│    Processing label…        │  ← white text overlay
│                             │
│                             │
│        [ Retry ]            │  ← shown on scan failure
│                             │
└─────────────────────────────┘
```

*On success:* closes and populates Add Food to List fields.
*On failure:* shows Retry button.
*User cancels:* returns to Add Food to List.
