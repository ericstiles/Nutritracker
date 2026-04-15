# Research: Fix Food Insert — Populate Default Column

**Branch**: `025-fix-food-default-col` | **Date**: 2026-04-14

## Findings

### Finding 1: Current column layout vs. new sheet layout

**Decision**: Insert `servingSize` at index 3 (column D) in `toRowValues()` and expand the Sheets append range from `"List!A:P"` to `"List!A:Q"`.

**Rationale**: The user added a "Default" column at sheet column D. All existing columns from D onward have shifted right by one. The app's `toRowValues()` still produces 16 values (A–P), so column D receives `measurement` instead of the expected `Default` value, and every column after that is off by one.

**Before** (16 values, misaligned with updated sheet):
| Index | Value written | Sheet column | Sheet expects |
|-------|--------------|--------------|---------------|
| 0 | name | A | Name ✓ |
| 1 | category | B | Category ✓ |
| 2 | servingSize | C | Serving ✓ |
| 3 | measurement | D | **Default** ✗ |
| 4 | calories | E | **Measurement** ✗ |
| … | … | … | off by 1 from D onward |

**After** (17 values, aligned with updated sheet):
| Index | Value written | Sheet column | Sheet expects |
|-------|--------------|--------------|---------------|
| 0 | name | A | Name ✓ |
| 1 | category | B | Category ✓ |
| 2 | servingSize | C | Serving ✓ |
| 3 | **servingSize** | D | **Default** ✓ |
| 4 | measurement | E | Measurement ✓ |
| 5 | calories | F | Calories ✓ |
| 6 | getFatCalories() | G | Fat Calories ✓ |
| 7 | protein | H | Protein ✓ |
| 8 | totalFat | I | Total Fat ✓ |
| 9 | satFat | J | Sat Fat ✓ |
| 10 | netCarbs | K | Net Carbs ✓ |
| 11 | carbohydrates | L | Carbohydrates ✓ |
| 12 | fiber | M | Fiber ✓ |
| 13 | sugar | N | Sugar ✓ |
| 14 | cholesterol | O | Cholesterol ✓ |
| 15 | sodium | P | Sodium ✓ |
| 16 | potassium | Q | Potassium ✓ |

**Alternatives considered**: Writing an empty string or 0 as Default — rejected per spec (must equal Serving value).

---

### Finding 2: No edit-food UI or update method exists

**Decision**: Scaffold an `updateFoodInList()` method in `SheetsEntryRepository` using the same 17-column row layout, but do NOT create an edit UI. The method will be available for a future edit feature.

**Rationale**: `SheetsEntryRepository.java` has no method to update an existing food row in the "List" tab. There is also no edit-food Activity. FR-002 (edit writes Default column) cannot be end-to-end tested without an edit UI. The safest scope for this fix is to implement the write method so the layer is correct, and defer the UI to a future spec.

**Alternatives considered**: Creating a full edit UI in this spec — rejected as scope creep beyond the user's stated bug fix intent.

---

### Finding 3: FoodListCache does not need manual changes

**Decision**: No changes to `FoodListCache.java`.

**Rationale**: After `addFoodToList()` succeeds, `AddFoodToListActivity` calls `foodRepository.refreshFoodList()`, which re-reads the sheet and persists the updated list via `FoodListCache.save()`. The cache is automatically consistent after a successful insert.

---

### Finding 4: `SheetsFoodRepository.parseRow()` must be verified

**Decision**: Read `SheetsFoodRepository.parseRow()` during implementation and verify it reads the Default column at the correct index (3) before returning a `Food` object. If it is reading at the old index, it must be updated.

**Rationale**: The agent research noted the `Food` model already has a `defaultServings` field. If `parseRow()` was already reading column D as Default (from a prior partial implementation), the indices may already be correct; if not, they need updating to match the new 17-column layout.

---

## Files to Change

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/model/NewFoodListEntry.java` | `toRowValues()`: insert `servingSize` at index 3 |
| `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` | `addFoodToList()`: range `"List!A:P"` → `"List!A:Q"`; add `updateFoodInList()` stub |
| `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java` | Verify/fix `parseRow()` column offsets for 17-column layout |
| `app/src/test/java/com/nutritrack/app/model/NewFoodListEntryTest.java` | Add/update unit tests for `toRowValues()` |
| `app/src/test/java/com/nutritrack/app/repository/SheetsEntryRepositoryTest.java` | Add unit test for `addFoodToList()` column count |
