# Quickstart: Weight Entry Screen (042)

## Setup

No new dependencies or migrations. All tests use the existing `SQLiteDatabase.create(null)` in-memory approach with `MigrationRunner.runMigrations(db)`.

Test runner:
```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
  ./gradlew testDebugUnitTest
```

---

## DAO Tests (DailySnapshotDaoTest — extend existing file)

### Scenario 1: getWeightsForDateRange returns empty map when no rows

```java
// Setup: no rows
Map<String, Double> result = dao.getWeightsForDateRange("2026-06-01", "2026-06-07");
assertThat(result).isEmpty();
```

### Scenario 2: getWeightsForDateRange excludes null-weight rows

```java
// Setup: row exists but weight is null
dao.saveWeight("2026-06-04", null);
Map<String, Double> result = dao.getWeightsForDateRange("2026-06-01", "2026-06-07");
assertThat(result).doesNotContainKey("2026-06-04");
```

### Scenario 3: getWeightsForDateRange returns only rows in range

```java
// Setup: one row in range, one outside
dao.saveWeight("2026-06-04", 185.0);
dao.saveWeight("2026-05-25", 180.0);  // outside range
Map<String, Double> result = dao.getWeightsForDateRange("2026-06-01", "2026-06-07");
assertThat(result).containsOnly(entry("2026-06-04", 185.0));
```

### Scenario 4: getWeightsForDateRange returns all matching rows

```java
// Setup: three rows in range
dao.saveWeight("2026-06-01", 180.0);
dao.saveWeight("2026-06-04", 185.0);
dao.saveWeight("2026-06-07", 190.0);
Map<String, Double> result = dao.getWeightsForDateRange("2026-06-01", "2026-06-07");
assertThat(result).hasSize(3);
assertThat(result.get("2026-06-04")).isEqualTo(185.0);
```

---

## Repository Tests (DailySnapshotRepositoryTest — extend existing file)

### Scenario 5: getWeightHistory returns exactly 7 items

```java
// Setup: one weight in the window
repository.saveWeightForDate("2026-06-04", 185.0);
List<WeightEntry> history = repository.getWeightHistory("2026-06-07");
assertThat(history).hasSize(7);
```

### Scenario 6: getWeightHistory is ordered most-recent-first

```java
repository.saveWeightForDate("2026-06-07", 190.0);
List<WeightEntry> history = repository.getWeightHistory("2026-06-07");
assertThat(history.get(0).date).isEqualTo("2026-06-07");
assertThat(history.get(6).date).isEqualTo("2026-06-01");
```

### Scenario 7: getWeightHistory null-fills dates with no entry

```java
repository.saveWeightForDate("2026-06-04", 185.0);
List<WeightEntry> history = repository.getWeightHistory("2026-06-07");
// 2026-06-05, 2026-06-06, 2026-06-07 have no entry
WeightEntry june7 = history.get(0); // most recent
assertThat(june7.date).isEqualTo("2026-06-07");
assertThat(june7.weightLbs).isNull();
WeightEntry june4 = history.stream().filter(e -> e.date.equals("2026-06-04")).findFirst().get();
assertThat(june4.weightLbs).isEqualTo(185.0);
```

### Scenario 8: getWeightHistory all-null when no entries exist

```java
List<WeightEntry> history = repository.getWeightHistory("2026-06-07");
assertThat(history).hasSize(7);
assertThat(history).allMatch(e -> e.weightLbs == null);
```

---

## UI Integration Scenarios

### SC-A: Record weight via chip

1. Launch app, navigate to today
2. Confirm weight label in nutrition card is blank
3. Tap "Weight" chip in chip row below meal chips
4. WeightEntryActivity opens; date shows today; input field is empty
5. Enter `185`
6. Tap Save
7. DashboardActivity returns; nutrition card shows "Weight: 185.0 lbs"

### SC-B: Pre-fill existing weight

1. Record a weight (SC-A)
2. Tap "Weight" chip again
3. Input field is pre-filled with `185.0`

### SC-C: Clear weight

1. Tap "Weight" chip; clear the input field
2. Tap Save
3. Dashboard weight label is blank; navigating away and back confirms blank

### SC-D: Validation

1. Tap "Weight" chip; enter `abc` → tap Save → error "Enter a valid number"; not saved
2. Clear; enter `100` → tap Save → error "Weight must be between 150 and 250 lbs"; not saved
3. Clear; enter `300` → tap Save → same range error; not saved

### SC-E: History table and average

1. Record 185 today, 183 yesterday, 181 two days ago
2. Tap "Weight" chip
3. Average shows `183.0 lbs`
4. Table shows 7 rows: 3 with weights, 4 with blank right column

### SC-F: Back button does not save

1. Tap "Weight" chip; change the weight value
2. Tap Android back button
3. Dashboard weight label is unchanged

### SC-G: Weekly view hides chip

1. Toggle to weekly view
2. "Weight" chip is not visible in the chip area

### SC-H: Past date

1. Navigate to a date 3 days ago
2. Tap "Weight" chip
3. WeightEntryActivity header shows the 3-days-ago date
4. History table shows 7 rows anchored to that date (not today)
