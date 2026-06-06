# Quickstart: Google Sheets Sync (Push & Pull)

**Branch**: `047-sheets-sync`

## What this feature does

Adds two side-by-side buttons at the bottom of the daily dashboard:
- **Push**: Writes all local SQLite food entries for the displayed date to Google Sheets (deletes + recreates the tab)
- **Pull**: Reads all food entries from the Google Sheets tab for the displayed date and atomically replaces local SQLite entries

## Files changed

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` | Add `deleteAllForDate(String date)` |
| `app/src/main/java/com/nutritrack/app/repository/SqliteEntryRepository.java` | Add `replaceAllEntriesForDate(String date, List<FoodEntry> entries)` |
| `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` | Add `pushDayToSheets(String date, List<SheetEntry> entries)` |
| `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` | Add Push/Pull buttons + background thread handlers |
| `app/src/main/res/layout/activity_dashboard.xml` | Add two-column button row below totals section |
| `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java` | Unit test for `deleteAllForDate` |

## Implementation sketch

### 1. Layout — `activity_dashboard.xml`

Below the existing totals/chip section, add a `LinearLayout` with `horizontal` orientation and `weightSum="2"`:

```xml
<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:weightSum="2"
    android:padding="8dp">

    <Button
        android:id="@+id/btnPushToSheets"
        android:layout_width="0dp"
        android:layout_weight="1"
        android:layout_height="wrap_content"
        android:text="Push" />

    <Button
        android:id="@+id/btnPullFromSheets"
        android:layout_width="0dp"
        android:layout_weight="1"
        android:layout_height="wrap_content"
        android:text="Pull" />

</LinearLayout>
```

### 2. Push flow (`DashboardActivity`)

```java
btnPushToSheets.setOnClickListener(v -> {
    if (MainActivity.sharedCredential == null) {
        Toast.makeText(this, "Sign in required", Toast.LENGTH_SHORT).show();
        return;
    }
    setSyncButtonsEnabled(false);
    executor.execute(() -> {
        try {
            String date = getSelectedTabName();
            List<SheetEntry> entries = sqliteRepo.getEntries(date);
            SheetsEntryRepository sheetsRepo = new SheetsEntryRepository(this, MainActivity.sharedCredential);
            sheetsRepo.pushDayToSheets(date, entries);
            runOnUiThread(() -> {
                Toast.makeText(this, "Pushed to Sheets", Toast.LENGTH_SHORT).show();
                setSyncButtonsEnabled(true);
            });
        } catch (Exception e) {
            runOnUiThread(() -> {
                Toast.makeText(this, "Push failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                setSyncButtonsEnabled(true);
            });
        }
    });
});
```

### 3. Pull flow (`DashboardActivity`)

```java
btnPullFromSheets.setOnClickListener(v -> {
    if (MainActivity.sharedCredential == null) {
        Toast.makeText(this, "Sign in required", Toast.LENGTH_SHORT).show();
        return;
    }
    setSyncButtonsEnabled(false);
    executor.execute(() -> {
        try {
            String date = getSelectedTabName();
            SheetsEntryRepository sheetsRepo = new SheetsEntryRepository(this, MainActivity.sharedCredential);
            List<SheetEntry> sheetsEntries = sheetsRepo.getEntries(date);
            if (sheetsEntries.isEmpty()) {
                // Could be empty tab or missing tab — check tab exists separately if needed
                runOnUiThread(() -> {
                    Toast.makeText(this, "No data found for this date", Toast.LENGTH_SHORT).show();
                    setSyncButtonsEnabled(true);
                });
                return;
            }
            List<FoodEntry> foodEntries = new ArrayList<>();
            for (SheetEntry e : sheetsEntries) {
                foodEntries.add(new FoodEntry(e.getFoodName(), e.getServingCount(), e.getMealCategory()));
            }
            sqliteRepo.replaceAllEntriesForDate(date, foodEntries);
            runOnUiThread(() -> {
                loadDateIntoCache(date);  // refresh dashboard
                Toast.makeText(this, "Pulled from Sheets", Toast.LENGTH_SHORT).show();
                setSyncButtonsEnabled(true);
            });
        } catch (Exception e) {
            runOnUiThread(() -> {
                Toast.makeText(this, "Pull failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                setSyncButtonsEnabled(true);
            });
        }
    });
});
```

### 4. `SheetsEntryRepository.pushDayToSheets`

```java
public void pushDayToSheets(String date, List<SheetEntry> entries) throws Exception {
    Sheets sheetsService = buildSheetsService();
    String spreadsheetId = getSpreadsheetId();
    Spreadsheet spreadsheet = sheetsService.spreadsheets().get(spreadsheetId).execute();

    // Delete existing tab if present
    for (Sheet sheet : spreadsheet.getSheets()) {
        if (date.equals(sheet.getProperties().getTitle())) {
            deleteSheets(Collections.singletonList(new CleanupCandidate(
                    date,
                    sheet.getProperties().getSheetId(),
                    sheet.getProperties().getIndex())));
            break;
        }
    }

    // Create fresh Base copy
    ensureDailyTabExists(date);

    // Write entries
    for (SheetEntry entry : entries) {
        insertEntry(new FoodEntry(entry.getFoodName(), entry.getServingCount(), entry.getMealCategory()), date);
    }
}
```

### 5. `FoodEntryDao.deleteAllForDate`

```java
public void deleteAllForDate(String date) {
    db.delete("food_entries", "date = ?", new String[]{date});
}
```

### 6. `SqliteEntryRepository.replaceAllEntriesForDate`

```java
public void replaceAllEntriesForDate(String date, List<FoodEntry> entries) {
    foodEntryDao.replaceAll(date, entries);
}

// In FoodEntryDao:
public void replaceAll(String date, List<FoodEntry> entries) {
    db.beginTransaction();
    try {
        db.delete("food_entries", "date = ?", new String[]{date});
        for (FoodEntry e : entries) {
            insert(date, e.getFoodName(), e.getActualServings(), e.getMealCategory());
        }
        db.setTransactionSuccessful();
    } finally {
        db.endTransaction();
    }
}
```

## Verifying the change

1. Run `./gradlew test` — all unit tests pass (including new `deleteAllForDate` test)
2. Start emulator with Google account signed in
3. Log food entries for today
4. Tap **Push** → verify the Sheets tab for today is created/replaced with correct entries
5. Edit an entry in the spreadsheet directly
6. Tap **Pull** → verify local SQLite entries are replaced by the edited sheet data
7. Tap **Pull** on a date with no Sheets tab → verify "No data found" message and local entries unchanged
