# Quickstart: Progress Visualization

## Prerequisites

- Android project builds successfully (`./gradlew assembleDebug`)
- Local SQLite database has weight entries in `daily_snapshots` and food entries in `food_entries`
- jenv configured with Java 17.0.19

## New Dependency

Add to `app/build.gradle`:

```gradle
implementation 'com.github.PhilJay:MPAndroidChart:v3.1.0'
```

Add to project-level `build.gradle` (or `settings.gradle` `dependencyResolutionManagement`):

```gradle
maven { url 'https://jitpack.io' }
```

## Key Files

| File | Purpose |
|------|---------|
| `WeightProgressActivity.java` | Weight trend line chart screen |
| `NutritionTrendsActivity.java` | Nutrition trends chart screen |
| `activity_weight_progress.xml` | Weight chart layout with ChipGroup + LineChart |
| `activity_nutrition_trends.xml` | Nutrition chart layout with ChipGroup + LineChart |
| `FoodEntryDao.getDailyTotalsForDateRange()` | New range query for nutrition data |

## Navigation

- **Weight chart**: Dashboard → tap weight chip → `WeightProgressActivity`
- **Nutrition chart**: Dashboard → tap nutrition totals card → `NutritionTrendsActivity`

## Testing

```bash
./gradlew testDebugUnitTest          # Unit + Robolectric tests
./gradlew jacocoCoverageVerification # Coverage gate (70% non-UI)
```
