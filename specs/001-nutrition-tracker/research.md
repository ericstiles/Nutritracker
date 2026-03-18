# Research: Nutrition Tracker

## Google Sheets API v4 on Android (Java)

**Decision**: Use Google API Client Library for Java with Google Sign-In for OAuth2.
**Rationale**: Official Google library with first-class Android support. Handles authentication, HTTP transport, and JSON serialization.
**Alternatives considered**: REST API direct calls (too low-level), third-party wrappers (unnecessary abstraction).

### Required Gradle Dependencies

```gradle
// Google Sign-In / OAuth2
implementation 'com.google.android.gms:play-services-auth:21.0.0'

// Google Sheets API Client
implementation 'com.google.api-client:google-api-client-android:2.4.0'
implementation 'com.google.apis:google-api-services-sheets:v4-rev20240319-2.0.0'
implementation 'com.google.http-client:google-http-client-gson:1.44.1'

// Android UI
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
```

### OAuth2 Scope

- Scope: `https://www.googleapis.com/auth/spreadsheets` (read + write)
- Flow: `GoogleSignInOptions` → `GoogleSignIn.getClient()` → `GoogleAccountCredential.usingOAuth2()`

### Tab Duplication (Base Tab → Daily Tab)

- API method: `DuplicateSheetRequest` within `spreadsheets().batchUpdate()`
- Requires `sourceSheetId` (numeric ID, not name)
- Sets `newSheetName` to date format `{month}/{day}`

## Minimum Android SDK

**Decision**: API 26 (Android 8.0)
**Rationale**: Google Sheets API client and Play Services Auth work with API 21+, but API 26 provides Java 8 language features natively and covers 95%+ of active devices.
**Alternatives considered**: API 21 (broader reach but older API surface), API 28 (unnecessarily restrictive).

## Android UI Components

**Decision**: Standard Android XML Layouts with Material Design components.

| Feature | Component |
|---------|-----------|
| Food search list | `RecyclerView` + `EditText` with `TextWatcher` |
| Nutrition display | `TextView` labels in a card layout |
| Serving stepper | Two `Button` (+/-) flanking an `EditText` (numberDecimal) |
| Meal category | `Chip` buttons in a 2×3 grid (Breakfast/Lunch/Dinner left, Snack 1/2/3 right), manual single-selection |
| Insert action | `Button` |
| Settings (Sheet ID) | `EditText` in a settings `Activity` |

### Chip Grid for Meal Selection

Using Material `Chip` buttons in a 2×3 grid layout (3 rows × 2 columns) with manual single-selection over `Spinner` or `RadioGroup` because:
- All 6 options visible at once without scrolling
- Left column: meals (Breakfast, Lunch, Dinner); right column: snacks (Snack 1, Snack 2, Snack 3)
- Material Design compliant
- Chips nested in `LinearLayout` rows inside a parent `LinearLayout` (not a `ChipGroup`, since `ChipGroup` only manages direct children for single-selection)

## Project Architecture

**Decision**: Package-by-layer with SOLID separation.
**Rationale**: Clean separation of UI (Activities/Adapters), business logic (Services), data access (Sheets API), and models. Aligns with constitution's SOLID mandate.

```
com.nutritrack.app/
├── ui/               # Activities, Fragments
├── adapter/          # RecyclerView adapters
├── model/            # Data classes (Food, FoodEntry)
├── service/          # Business logic (NutritionCalculator)
├── repository/       # Data access (SheetsRepository, FoodRepository)
└── util/             # Helpers
```

## MCP Google Sheets Server (Development/Testing)

**Reference**: `/Users/wilder/repo/mcp/mcp-google-sheets`
- Available MCP tools: `get_sheet_data`, `update_cells`, `add_rows`, `list_sheets`, `copy_sheet`, `rename_sheet`
- Can be used during development to inspect/validate sheet operations
- Not part of the Android app itself — the app uses Google Sheets API v4 directly

## OCR Nutrition Label Scanning (US7)

**Decision**: Google ML Kit Text Recognition (on-device, bundled model).
**Rationale**: On-device processing means no network required, no API costs, and fast processing. ML Kit is Google's official solution with first-class Android support. The bundled model variant includes the model in the APK (~8MB increase) but avoids the need for a Play Services download at runtime.
**Alternatives considered**: Tesseract OCR (requires native library setup, less accurate on mobile), Cloud Vision API (requires network, API costs), CameraX with ML Kit live analysis (more complex than needed — user just needs a single photo).

### Gradle Dependency

```gradle
// ML Kit Text Recognition (bundled model)
implementation 'com.google.mlkit:text-recognition:16.0.1'
```

### Image Capture Strategy

**Decision**: Use system camera Intent (`MediaStore.ACTION_IMAGE_CAPTURE`) for camera capture, and `ActivityResultContracts.PickVisualMedia` for gallery selection.
**Rationale**: System camera Intent is the simplest approach — no CameraX setup, no camera preview layout. The user just needs to snap a photo of a nutrition label. Gallery picker uses the modern photo picker API with automatic fallback.

### FileProvider Setup (Required for Camera on Android 7+)

Camera capture requires a content URI via FileProvider:
- Add `<provider>` to AndroidManifest.xml with `${applicationId}.fileprovider` authority
- Create `res/xml/file_paths.xml` with `<cache-path>` entry
- Create temp file in cache directory, get URI via `FileProvider.getUriForFile()`

### Permissions

- `CAMERA` permission required (request at runtime)
- No storage permission needed for gallery picker (PickVisualMedia handles it)

### OCR Processing Flow

1. `InputImage.fromFilePath(context, imageUri)` — create InputImage from captured/selected image
2. `TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)` — get recognizer
3. `recognizer.process(inputImage)` — returns `Task<Text>`
4. Parse `Text` → `TextBlock` → `Line` hierarchy to extract nutrition values

### Nutrition Label Parsing Strategy

**Decision**: Regex-based line parser targeting standard US nutrition facts labels.
**Rationale**: US nutrition labels follow a consistent format ("Calories 200", "Total Fat 8g", etc.). Regex matching per line is simple, testable, and handles common variations.

Key patterns to match:
- `Calories\s+(\d+)` → calories
- `Total Fat\s+(\d+\.?\d*)g` → totalFat
- `Saturated Fat\s+(\d+\.?\d*)g` → satFat
- `Protein\s+(\d+\.?\d*)g` → protein
- `Total Carbohydrate\s+(\d+\.?\d*)g` → carbohydrates
- `Dietary Fiber\s+(\d+\.?\d*)g` → fiber
- `(Total )?Sugars?\s+(\d+\.?\d*)g` → sugar
- `Cholesterol\s+(\d+\.?\d*)mg` → cholesterol
- `Sodium\s+(\d+\.?\d*)mg` → sodium
- `Potassium\s+(\d+\.?\d*)mg` → potassium
- `Serving [Ss]ize\s+(.+)` → serving info (split numeric + unit)

Common abbreviations to handle: Cal/Cals/Kcal, Tot. Fat, Sat. Fat, Chol., Sod.

### ScanLabelActivity Flow

1. User taps "Scan Label" on AddFoodToListActivity
2. ScanLabelActivity launches with camera/gallery chooser dialog
3. User captures or selects image
4. Activity shows image preview with spinner overlay
5. ML Kit processes image → NutritionLabelParser extracts values
6. Activity returns NutritionLabelData via Intent result
7. AddFoodToListActivity receives result and overwrites form fields

## Edit and Delete Entries (US8)

**Decision**: Dedicated Edit Entries screen accessed from dashboard, with RecyclerView + ItemTouchHelper for swipe-to-delete.
**Rationale**: RecyclerView with ItemTouchHelper.SimpleCallback provides built-in swipe gesture support. Cleaner than implementing custom touch listeners. Separating the entry list from the dashboard keeps the dashboard focused on totals.

### Reading Entries from Daily Tab

**Decision**: Read entire daily tab via `spreadsheets.values.get`, parse meal sections by scanning for meal header rows, extract entries where column B is non-empty.
**Rationale**: Reuses the same tab-reading pattern as getDailyTotals(). The sheet structure has well-defined meal category headers that serve as section delimiters.

### Swipe-to-Delete Implementation

**Decision**: `ItemTouchHelper.SimpleCallback` with `LEFT` swipe direction. On swipe, clear columns B and C via `spreadsheets.values.update` with empty strings.
**Rationale**: ItemTouchHelper is the standard Android approach for swipe gestures on RecyclerView. Clearing B and C (rather than deleting the row) preserves sheet structure and lets formulas zero out naturally.
**Alternatives considered**: Custom OnTouchListener (more complex, reinvents the wheel), row deletion via Sheets API DeleteDimensionRequest (would shift rows and break sheet formula references).

### Move Entry Between Meals

**Decision**: Clear columns B and C in old row, write to next empty row in target meal section. Insert new row only if target section is full (reuses FR-022 logic).
**Rationale**: Consistent with existing insert behavior. Avoids row deletion which could break formula references. The "clear + write" approach is a safe two-step operation.

### Update Serving Count

**Decision**: Direct `spreadsheets.values.update` on column C of the entry's row.
**Rationale**: Simplest possible operation — single cell update. Sheet formulas recalculate automatically.

## Local Food List Caching

**Decision**: `SharedPreferences` with JSON serialization.
**Rationale**: Food list is a simple flat list of objects. No relational queries needed. SharedPreferences with Gson serialization is the simplest approach.
**Alternatives considered**: SQLite/Room (overkill for read-only list), file-based JSON (similar complexity, less Android-idiomatic).
