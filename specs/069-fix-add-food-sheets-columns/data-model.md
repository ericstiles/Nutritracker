# Data Model: Fix Add Food to List Sheets Column Mapping

This feature introduces no new entities or schema changes. It documents and corrects the
mapping between the existing `NewFoodListEntry` / `Food` models and the "List" tab's
17-column layout in the Google Sheets spreadsheet.

## Entity: "List" Tab Row (Food List Entry)

Each row in the "List" tab represents one food's complete nutrition profile. Columns are
fixed-position (A through Q, 17 columns):

| Column | Field | Type | Source (write) | Target (read) |
|--------|-------|------|-----------------|----------------|
| A | Name | string | `NewFoodListEntry.getName()` | `Food` name |
| B | Category | string | `NewFoodListEntry.getCategory()` | *(not stored on `Food` — see Assumptions)* |
| C | Serving Size | number | `NewFoodListEntry.getServingSize()` | `Food` servingSize |
| D | Default Serving | number | `NewFoodListEntry.getServingSize()` (duplicated) | `Food` defaultServings |
| E | Measurement | string | `NewFoodListEntry.getMeasurement()` | `Food` servingUnit |
| F | Calories | number | `NewFoodListEntry.getCalories()` | `Food` calories |
| G | Fat Calories | number | computed: `totalFat * 9` | `Food` fatCalories |
| H | Protein | number | `NewFoodListEntry.getProtein()` | `Food` protein |
| I | Total Fat | number | `NewFoodListEntry.getTotalFat()` | `Food` totalFat |
| J | Saturated Fat | number | `NewFoodListEntry.getSatFat()` | `Food` satFat |
| K | Net Carbs | number | `NewFoodListEntry.getNetCarbs()` | `Food` carbs (net carbs) |
| L | Carbohydrates | number | `NewFoodListEntry.getCarbohydrates()` | `Food` carbohydrates |
| M | Fiber | number | `NewFoodListEntry.getFiber()` | `Food` fiber |
| N | Sugar | number | `NewFoodListEntry.getSugar()` | `Food` sugar |
| O | Cholesterol | number | `NewFoodListEntry.getCholesterol()` | `Food` cholesterol |
| P | Sodium | number | `NewFoodListEntry.getSodium()` | `Food` sodium |
| Q | Potassium | number | `NewFoodListEntry.getPotassium()` | `Food` potassium |

This layout already exists as `NewFoodListEntry.toRowValues()` (write side) and as the
sort range used by `sortFoodListByName()` (`setEndColumnIndex(17)`). No new layout is being
defined — this table documents the existing canonical layout so `addFoodToList()` and
`parseRow()`/`refreshFoodList()` can both be aligned to it.

## Validation Rules

- All numeric fields default to `0.0` when left blank on the "Add Food to List" form
  (existing `NewFoodListEntry` behavior, unchanged by this fix).
- Fat Calories (column G) is always derived from Total Fat (column I) via `totalFat * 9`;
  it is never independently entered.
- Serving Size (column C) and Default Serving (column D) always receive the same value on
  write (existing `toRowValues()` behavior, unchanged).

## Backward Compatibility — Legacy Rows

Rows written before this fix may have 9 or 10 columns in a different order (see
`research.md` Decision 3). `parseRow()` retains its existing offset-detection logic for
these legacy rows; this feature does not migrate or rewrite existing "List" tab rows.

## Assumptions

- **Category is not part of the `Food` domain model.** `Food` (model/Food.java) has no
  `category` field. FR-001 requires Category to be written to column B on save; FR-005/
  FR-006 (read-back round trip) apply only to the fields `Food` actually carries (total fat,
  saturated fat, net carbs, carbohydrates, sugar, cholesterol, sodium, potassium). Adding a
  `category` field to `Food` would be a larger model change than this bug fix requires and
  is out of scope.
