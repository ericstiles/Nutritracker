# Quickstart: Weight Graph Shows Full Date Range

**Feature**: 077-weight-graph-missing-dates

## Manual verification

1. Build and install the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
2. In the app, record weights on only 2 non-adjacent days within the last 7 days (e.g. today and 4 days ago), leaving the other 5 days blank.
3. Open the Weight Progress screen and select the **7-day** chip.
   - Expect: the x-axis spans all 7 days.
   - Expect: a point appears only on the 2 dates with recorded weights.
   - Expect: a straight line connects those 2 points, passing over the gap days (per FR-006).
4. Select the **30-day** chip, then the **90-day** chip with the same sparse data.
   - Expect: the axis spans the full 30/90 days each time.
   - Expect: date labels are thinned (not every day prints a label) but every day still has a reserved position (per FR-007).
5. Clear all weight data in the period and reselect each chip.
   - Expect: the chart still renders with the full date range and zero points (per FR-004) — it no longer disappears.
6. Record exactly one weight in the period and reselect each chip.
   - Expect: a single point renders with no connecting line (per FR-004a).
7. Record a weight on every day in the 7-day period.
   - Expect: the graph looks the same as before this change — a point on every date, connected by a line (Acceptance Scenario 4, regression check).

## Automated verification

```bash
JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew testDebugUnitTest
JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew jacocoCoverageVerification
```

Espresso instrumented tests (`WeightProgressActivityTest`) cover the chart-rendering assertions listed above that unit tests cannot reach (actual `LineChart` rendering, axis label text) — run via the project's standard instrumented test flow.
