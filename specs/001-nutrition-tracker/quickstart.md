# Quickstart: Nutrition Tracker

## Prerequisites

- Android Studio (latest stable)
- Java 11+ (for build tooling)
- Google Cloud Platform project with Sheets API enabled
- Google account with a nutrition tracking spreadsheet
- Physical Android device or emulator (API 26+)

## Google Cloud Setup

1. Create a GCP project at https://console.cloud.google.com/
2. Enable the **Google Sheets API**
3. Configure **OAuth consent screen** (External, add your email as test user)
4. Create **OAuth 2.0 Client ID** (type: Android)
   - Package name: `com.nutritrack.app`
   - SHA-1 from your debug keystore:
     ```bash
     keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android
     ```
5. Note your OAuth Client ID

## Google Sheet Setup

Your spreadsheet must have:

1. **A food list tab** with columns: Food Name, Serving Size, Serving Unit, Calories, Fat Calories, Protein (g), Fiber (g), Carbs (g)
2. **A "Base" tab** that serves as a template for daily tabs, with:
   - Column headers matching the daily logging format
   - Pre-defined meal category sections: Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3
3. Note the **Spreadsheet ID** from the URL: `https://docs.google.com/spreadsheets/d/SPREADSHEET_ID/edit`

## Build & Run

```bash
# Clone the repository
git clone <repo-url> && cd nutrition-tracker

# Open in Android Studio
open -a "Android Studio" .

# Or build from command line
./gradlew assembleDebug
./gradlew installDebug
```

## First Launch

1. Open the app
2. Sign in with your Google account when prompted
3. Go to Settings and paste your Spreadsheet ID
4. The app will load the food list from your sheet
5. Search for a food, adjust servings, select a meal, and tap Insert

## Running Tests

```bash
# Unit tests
./gradlew test

# Instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest
```

## Validation Checklist

- [ ] Google Sign-In completes successfully
- [ ] Food list loads from the sheet's food list tab
- [ ] Search filters foods in real-time
- [ ] Serving stepper adjusts in 0.25 increments
- [ ] Nutrition preview (5 fields) updates when servings change
- [ ] Meal category selection works (6 options)
- [ ] Insert writes food name + serving count to correct daily tab
- [ ] Daily tab is created from "Base" if it doesn't exist
- [ ] App works offline with cached food list (search/select only)
- [ ] Error shown when Insert attempted offline
- [ ] New food can be added to "List" tab via Add Food to List screen
- [ ] Fat Calories auto-calculated from Total Fat × 9
- [ ] Newly added food appears in search results after save
- [ ] Validation prevents saving with empty name, category, or measurement
- [ ] "Scan Label" button opens camera/gallery chooser
- [ ] Camera capture of a nutrition label extracts values and pre-fills form
- [ ] Gallery image selection of a nutrition label extracts values and pre-fills form
- [ ] OCR pre-fill overwrites all existing field values
- [ ] All fields remain editable after OCR pre-fill
- [ ] Failed/unreadable OCR shows error message and leaves form unchanged
- [ ] Dismissing camera/gallery returns to form with no changes
- [ ] "Edit Entries" button on dashboard opens entry list for selected date
- [ ] Entries are grouped by meal category with correct food names and serving counts
- [ ] Tapping edit icon opens edit view with pre-filled serving count and current meal selected
- [ ] Changing serving count and saving updates column C in the sheet
- [ ] Changing meal category clears old row (B+C) and writes to target meal section
- [ ] Swiping left on an entry deletes it (clears columns B+C in sheet)
- [ ] Entry list refreshes after edit or delete
- [ ] Dashboard totals refresh when returning from Edit Entries screen
- [ ] Error shown when edit/delete attempted offline
