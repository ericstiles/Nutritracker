# Research: Progress Visualization

## R1: Charting Library for Android

**Decision**: MPAndroidChart v3.1.0

**Rationale**: MPAndroidChart is the most widely used Android charting library (30k+ GitHub stars). It supports line charts with dual Y-axes, date-based X-axes, gap handling (skip null values), and custom styling — all required by this feature. It's Java-compatible, lightweight, and has a stable API.

**Alternatives considered**:
- **Canvas-drawn custom charts**: Full control but high implementation cost for features MPAndroidChart provides out of the box (gestures, formatting, animations). Rejected — YAGNI.
- **AnyChart**: Commercial license, heavier footprint. Rejected — overkill for simple line charts.
- **HelloCharts**: Simpler API but less maintained and fewer features (no dual Y-axis support out of the box). Rejected.

**Integration**:
```gradle
implementation 'com.github.PhilJay:MPAndroidChart:v3.1.0'
```
Requires adding `maven { url 'https://jitpack.io' }` to project-level `repositories` block.

## R2: Dual Y-Axis Handling for Weight + Nutrition

**Decision**: Not needed — weight and nutrition are separate screens per spec clarification.

**Rationale**: The original spec combined weight and calories on one chart with dual Y-axes. The clarification session split them into independent views. Each chart has a single Y-axis, simplifying the implementation.

## R3: Data Gap Handling in MPAndroidChart

**Decision**: Use `Entry` list with only dates that have data; MPAndroidChart connects them with lines, leaving visual gaps for missing dates.

**Rationale**: MPAndroidChart does not natively skip null points. The simplest approach is to only include `Entry` objects for dates with actual data. When using `LineDataSet`, setting `setDrawCircles(true)` and `setDrawValues(false)` makes data points visible while the connecting line naturally skips over gaps. The X-axis uses `IndexAxisValueFormatter` mapped to actual dates, not a continuous date range.

**Alternative considered**: Insert `Float.NaN` entries for missing dates. MPAndroidChart doesn't handle NaN gracefully — it can cause rendering issues. Rejected.

## R4: Date Range Query for Nutrition Totals

**Decision**: Add `getDailyTotalsForDateRange(String startDate, String endDate)` to `FoodEntryDao`.

**Rationale**: `FoodEntryDao.getDailyTotals(String date)` exists but only returns totals for a single date. Calling it in a loop for 90 dates would issue 90 separate queries. A single range query grouped by date is more efficient and simpler.

**SQL pattern**:
```sql
SELECT date,
  COALESCE(SUM(serving_count * calories), 0) AS calories,
  COALESCE(SUM(serving_count * protein), 0) AS protein,
  COALESCE(SUM(serving_count * carbohydrates), 0) AS carbs,
  COALESCE(SUM(serving_count * total_fat), 0) AS fat
FROM food_entries
WHERE date BETWEEN ? AND ?
GROUP BY date
ORDER BY date
```

This returns only dates that have entries (no false zeros for missing dates), aligning with FR-008.

## R5: Navigation Entry Points

**Decision**: Weight chip click → `WeightProgressActivity`. Nutrition card click → `NutritionTrendsActivity`.

**Rationale**: Per clarification, the weight chip (`chipWeight`) currently calls `launchWeightEntry()`. This needs to change to launch `WeightProgressActivity` instead. The nutrition totals `MaterialCardView` in the dashboard layout has no click listener today — adding one is straightforward.

**Impact on existing behavior**: The weight chip currently opens `WeightEntryActivity` directly. After this change, the weight chip opens `WeightProgressActivity`, which should provide a way to navigate to `WeightEntryActivity` (e.g., a FAB or "Log Weight" button on the progress screen). This preserves the existing weight entry workflow.

## R6: Date Range Selector UI Pattern

**Decision**: Material `ChipGroup` with 3 `Chip` elements (7d, 30d, 90d) at the top of each chart screen.

**Rationale**: Chips are already used extensively in the app (meal chips, workout chip). A horizontal `ChipGroup` with single selection mode provides a familiar, one-tap interaction. Matches SC-003 (switch with a single tap) and existing Material Design usage.
