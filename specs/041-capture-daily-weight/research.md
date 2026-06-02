# Research: Capture Daily Weight

## Decision 1: No new dependencies

**Decision**: Use existing plain SQLite DAO pattern. No new libraries.

**Rationale**: `daily_snapshots` table and the migration runner already exist (feature 040). A new `DailySnapshotDao` follows the identical pattern used by `FoodEntryDao` and `WorkoutEntryDao`. There is no reason to introduce Room or any ORM.

**Alternatives considered**: Android Room — rejected; it would require migrating all existing DAOs and is out of scope.

---

## Decision 2: Inline weight row inside the nutrition card on the dashboard

**Decision**: Add a weight input row inside the existing `MaterialCardView` nutrition card in `activity_dashboard.xml`, directly below the `textDashCalorieTarget` row. The row contains a label, a decimal `EditText`, and a small "Save" button in a horizontal `LinearLayout`.

**Rationale**:
- The card already groups all daily stats. Weight belongs conceptually with the daily snapshot (same date context).
- Users open the dashboard once per day; the weight row is naturally visible without any extra navigation.
- Consistent with the "3 taps or fewer" success criterion — the field is visible immediately on the dashboard.
- The existing layout is a vertical `LinearLayout` root containing the card. Adding an inline row requires no structural change.

**UI sketch**:
```
┌──────────────────────────────────────────┐
│ Daily Target: 2,050 kcal                 │
│ Calories: 1,843                           │
│ Fat Cal:  620                             │
│ Protein:  142g (79%)                     │
│ Fiber:    24g (80%)                      │
│ ──────────────────────────────────────── │
│ Weight:  [  185.5  ]  [Save]             │
└──────────────────────────────────────────┘
```

**Alternatives considered**:
- Separate dedicated screen — rejected; too much friction for a single numeric field.
- Dialog launched from a button — rejected; the "3 taps" criterion becomes harder to satisfy and adds an extra interaction.
- Weight field above the calorie target row — rejected; calorie target is the primary planning metric and should stay at top.

---

## Decision 3: Save on explicit button tap, not on focus loss or keyboard dismiss

**Decision**: Weight is saved only when the user taps the "Save" button (or the IME action button on the keyboard, which maps to the same save action). Focus loss alone does not trigger a save.

**Rationale**:
- Navigating away by tapping a meal chip or a button should not silently save a half-typed value.
- The spec requires "user enters a numeric weight value and confirms" — an explicit save is the confirmation.
- Consistent with how the rest of the app works (buttons trigger actions, not implicit events).

**Alternatives considered**: Auto-save on focus loss — rejected; risk of saving partial/invalid input when user taps away without finishing.

---

## Decision 4: Clearing weight sets the `weight_lbs` column to NULL (not 0)

**Decision**: When the user clears the field and saves, `weight_lbs` is updated to `NULL`. A `NULL` row already exists if the date was never recorded; this upsert sets `weight_lbs = NULL` for an existing row.

**Rationale**: The spec is explicit that `NULL` means "not recorded", distinct from 0. The `daily_snapshots` schema permits `NULL` on all value columns. The DAO `saveWeight(date, null)` path deletes the weight or sets it to `NULL` depending on whether a full row exists.

**Implementation note**: Because `date` is the `PRIMARY KEY`, the upsert is `INSERT OR REPLACE` if no row exists, or a targeted `UPDATE SET weight_lbs = ?` if a row already exists. To avoid clobbering future columns (calorie_goal, etc.) on an existing row, the DAO MUST use `UPDATE` (not `INSERT OR REPLACE`) when a row already exists.

---

## Decision 5: Validation range 50–999 lbs enforced in the DAO's caller (Activity layer)

**Decision**: The `DailySnapshotDao` accepts any non-null `Double` for `weight_lbs` without range validation. Validation (50–999, non-negative, non-zero) is performed in `DashboardActivity` before calling the DAO.

**Rationale**: DAOs are thin data-access objects. Business rules belong in the layer that calls them. This is consistent with how `FoodEntryDao` works — it does no validation; validation happens in the Activity or Repository layer.

---

## Decision 6: Branch dependency on 040-daily-stats-snapshot

**Decision**: Feature 041 MUST be developed on top of the merged 040 branch. The `daily_snapshots` table and `V2DailySnapshot` migration must be present before this branch can be rebased to main.

**Action required**: Merge `040-daily-stats-snapshot` → `main` before merging `041-capture-daily-weight`.
