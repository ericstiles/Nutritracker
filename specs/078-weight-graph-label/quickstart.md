# Quickstart: Always Show Date Label for Recorded Weight Points

**Feature**: 078-weight-graph-label

## Manual verification

1. Build and install the debug APK:
   ```bash
   ./gradlew installDebug
   ```
2. In the app, record a weight on a day that will NOT land on the 30-day view's regular label interval (every 5th day back from today) — e.g. 2 days ago.
3. Open the Weight Progress screen and select the **30-day** chip.
   - Expect: the date label for that recorded day is visible, in addition to the regular every-5th-day labels.
   - Expect: days with no recorded weight and not on the interval still show no label (unchanged from 077).
4. Repeat with the **90-day** chip using a recorded day that isn't a multiple of 9 days back.
   - Expect: same forced-label behavior.
5. Select the **7-day** chip.
   - Expect: no visible change — every day already shows a label on this view.
6. Clear all weight data and reselect each chip.
   - Expect: only the regular thinned interval labels show, same as before this change.
7. Record a weight on a day that already coincides with a regular interval label.
   - Expect: that day's label still shows exactly once (no duplication/visual artifact).

## Automated verification

```bash
JAVA_HOME="$(jenv prefix 17)" ./gradlew testDebugUnitTest
JAVA_HOME="$(jenv prefix 17)" ./gradlew jacocoCoverageVerification
```
