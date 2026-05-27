# Research: Weekly Weight Loss Goal

**Branch**: `038-weight-loss-goal` | **Date**: 2026-05-26

## Summary

No external unknowns. All decisions are grounded in established nutrition science and the existing 037-tdee-body-stats implementation pattern.

---

## Decision 1: Calorie Deficit per Pound of Weekly Fat Loss

**Decision**: 3,500 kcal deficit = 1 lb of body fat; daily deficit = (lbs/week × 3,500) / 7.

| Weekly Goal | Calculation | Daily Deficit |
|-------------|-------------|--------------|
| 0 lb/wk | 0 | 0 kcal |
| 0.5 lb/wk | (0.5 × 3,500) / 7 | 250 kcal |
| 1.0 lb/wk | (1.0 × 3,500) / 7 | 500 kcal |
| 1.5 lb/wk | (1.5 × 3,500) / 7 | 750 kcal |
| 2.0 lb/wk | (2.0 × 3,500) / 7 | 1,000 kcal |

**Rationale**: The 3,500 kcal/lb equivalence is the widely used standard in nutrition guidance (Mayo Clinic, Academy of Nutrition and Dietetics). While newer research suggests the relationship is not perfectly linear across all individuals, it is the accepted practical approximation for a personal tracking app.

**Alternatives considered**: More complex Hallm equation-based adaptive models — rejected as unnecessary complexity for a personal tracking app; users who need clinical precision consult dietitians.

---

## Decision 2: Storage Pattern (SharedPreferences String)

**Decision**: Store the weight goal as a string constant (`MAINTAIN`, `LOSE_HALF`, `LOSE_ONE`, `LOSE_ONE_HALF`, `LOSE_TWO`) under key `body_weight_goal` in `nutritrack_settings`.

**Rationale**: Identical to the `body_activity_level` storage pattern established in 037. Consistent, no migration needed, readable in preference dumps.

**Alternatives considered**: Storing as an integer (deficit kcal directly) — rejected because string constants are self-documenting and match the existing spinner-value pattern.

---

## Decision 3: Backward Compatibility (Sentinel Value)

**Decision**: Absent or empty `body_weight_goal` → 0 kcal deficit (Maintain Weight). No migration code required.

**Rationale**: A missing preference defaults to the safe option (no calorie reduction). Existing users upgrading from 037 will see the same dashboard number they saw before — the feature is opt-in.

---

## Decision 4: No Calorie Floor

**Decision**: Display `TDEE − deficit` with no minimum floor, per user's explicit preference.

**Rationale**: User confirmed this during spec review. Adding a floor would require sex-based logic (1,200 for female, 1,500 for male) which adds complexity beyond scope.

---

## Decision 5: Deficit Lookup Location

**Decision**: Deficit lookup (string → int) lives in `SettingsActivity` as a static helper `getWeightGoalDeficit(Context)`, mirroring `getBodyActivityLevel()`.

**Rationale**: Keeps all preference I/O in one place. Dashboard reads it via the static getter — same pattern as all other body-stat getters.
