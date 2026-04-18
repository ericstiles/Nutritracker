# Research: Dashboard Date Header (027)

## Question 1: How to dynamically set the app bar title in Android

**Decision**: Use `getSupportActionBar().setTitle(...)` inside `DashboardActivity`

**Rationale**:
- The manifest `android:label` is static — it cannot change at runtime
- `getSupportActionBar()` is already used in sibling activities (`FoodDetailActivity`, `AddFoodToListActivity`, etc.) to set titles and configure back navigation
- `DashboardActivity` extends `AppCompatActivity`, so `getSupportActionBar()` is available
- The right hook is `updateDateDisplay()` — it is already called on init, forward/back navigation, "Today" button, and calendar picker selection, covering all date-change paths

**Alternatives considered**:
- Custom toolbar widget: over-engineered for a label change
- Setting title in every call site individually: fragile, would miss future call sites

---

## Question 2: Date format for the header

**Decision**: `"MMM d"` format → "Apr 18"

**Rationale**:
- Matches the abbreviated month style used throughout the app
- Short enough to fit in the action bar without truncation on small screens
- Human-readable without being verbose ("April 18, 2026" would be too long)
- Consistent with the existing date navigation row which shows `selectedMonth + "/" + selectedDay`

**Alternatives considered**:
- `"M/d"` (e.g., "4/18"): mirrors the existing nav row but less readable in the title bar
- `"MMMM d, yyyy"` (e.g., "April 18, 2026"): too long for an action bar title
- `"EEE, MMM d"` (e.g., "Fri, Apr 18"): adds day-of-week which is useful but increases width

---

## Question 3: Date formatting utility

**Decision**: `java.text.SimpleDateFormat` with `Locale.getDefault()`

**Rationale**:
- `Calendar` is already imported and used in `DashboardActivity`
- `SimpleDateFormat` is part of the existing Java 8 (Android) stack — no new dependencies
- Creating a `Calendar` instance from `(selectedYear, selectedMonth - 1, selectedDay)` and formatting it is the idiomatic pattern already in use in this codebase

**Alternatives considered**:
- `java.time.LocalDate` (Java 8+ time API): requires `minSdk 26` or desugaring — not guaranteed by current build config
- `DateUtils.formatDateTime`: Android utility that respects locale, but `SimpleDateFormat` is simpler and already used in the repo
