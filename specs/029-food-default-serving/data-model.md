# Data Model: Food Default Serving Value

**Feature**: 029-food-default-serving
**Date**: 2026-04-19

---

## Modified Entity: NewFoodListEntry

Adds an optional `defaultServings` field. When the user leaves the Default Serving field blank, this defaults to the food's `servingSize`.

| Field | Type | Required | Source | Sheet Column |
|-------|------|----------|--------|--------------|
| name | String | Yes | User input | A |
| category | String | Yes | User input | B |
| servingSize | double | Yes | User input | C |
| **defaultServings** | **double** | **No (defaults to servingSize)** | **User input** | **D** |
| measurement | String | Yes | User input | E |
| calories | double | Yes | User input | F |
| fatCalories | double | Computed | totalFat × 9 | G |
| protein | double | Yes | User input | H |
| totalFat | double | Yes | User input | I |
| satFat | double | Yes | User input | J |
| netCarbs | double | Yes | User input | K |
| carbohydrates | double | Yes | User input | L |
| fiber | double | Yes | User input | M |
| sugar | double | Yes | User input | N |
| cholesterol | double | Yes | User input | O |
| sodium | double | Yes | User input | P |
| potassium | double | Yes | User input | Q |

**Validation rule**: `defaultServings` must be ≥ 0. If 0 or blank, use `servingSize` as the fallback when writing to col D.

---

## Existing Entity: Food (read-only, no changes)

`Food.defaultServings` is already populated from col D by `SheetsFoodRepository`. No changes needed.

| Field | Type | Sheet Column |
|-------|------|--------------|
| name | String | A |
| servingSize | double | C |
| defaultServings | double | D ← already mapped |
| servingUnit | String | E |
| calories | double | F |
| fatCalories | double | G |
| protein | double | H |
| fiber | double | M |
| carbs | double | K |
