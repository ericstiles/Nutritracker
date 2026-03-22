# 010 Fix Meal Nutrition — Backlog

**Status:** Parked — partially implemented in code, spec not fully written. Resume when ready.

## Summary

Fixes to per-meal nutrition calculation and display, including:
- Correct per-item nutrition totals using `rowIndex` key
- Reduce spacing on meal detail page
- Format nutrition values to one decimal place on dashboard and meal detail
- Meal detail nutrition refresh always re-reads food list from sheet data

## Notes

- Code fixes were shipped (see commits around `8c7f2dd`, `4d93fe1`, `4e461bf`) but a formal spec was never created
- When resuming: run `/speckit.specify` to write a proper spec, then proceed through the pipeline

## To Resume

1. Move this directory to `specs/010-fix-meal-nutrition/`
2. Run `/speckit.specify` to produce `spec.md`
3. Continue with `/speckit.plan`, `/speckit.tasks`, `/speckit.implement`
