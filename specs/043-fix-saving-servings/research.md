# Research: Fix Saving Servings

## Decision 1: Root cause location

**Decision**: The bug exists in **two** activities — `FoodDetailActivity` (insert flow) and `EditEntryActivity` (edit flow).

**Rationale**: Both activities maintain a `double currentServings` field that is only updated via the +/– stepper buttons. Both call `updateNutrition()` / `displayEntryInfo()` which writes `currentServings` into the `editServings` EditText via `setText()`, but neither reads back from the EditText at save time. Consequently, when a user manually types a value into the EditText, `currentServings` still holds the original value and that stale value is what gets saved.

**Specifics**:
- `FoodDetailActivity:184` — `new FoodEntry(food.getName(), currentServings, ...)` ignores typed text
- `EditEntryActivity:156` — `repo.updateEntry(date, originalEntry, currentServings, ...)` ignores typed text

**Alternatives considered**: TextWatcher approach (sync `currentServings` on every keystroke). Rejected in favour of parse-at-save-time as the minimal, targeted fix with no side-effects on the nutrition preview update loop.

---

## Decision 2: Fix strategy — parse at save time

**Decision**: At save time in both activities, read the current text from `editServings`, parse it to `double`, validate >= 0.25, and use the parsed value instead of `currentServings`.

**Rationale**:
- Minimal diff — changes only the two save listeners, no new listener infrastructure
- No risk of introducing side effects in `updateNutrition()` (which also writes to `editServings`)
- Keeps existing stepper logic unchanged
- Consistent with the existing validation pattern already present elsewhere in the codebase

**Alternatives considered**: Adding a `TextWatcher` to keep `currentServings` in sync with the EditText at all times. This would also fix the nutrition-preview not updating on manual typing, but that is out of scope for this bug fix (YAGNI).

---

## Decision 3: Validation behavior when user types

**Decision**: Validation rules (>= 0.25, numeric) remain unchanged. An empty or non-numeric field shows an inline error via `editServings.setError(...)` and prevents save. A value below 0.25 likewise shows an error.

**Rationale**: The existing error string `R.string.error_invalid_serving` ("Serving amount must be at least 0.25") already covers this case. No new strings needed.
