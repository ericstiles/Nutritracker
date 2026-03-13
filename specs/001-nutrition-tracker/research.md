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
| Meal category | `ChipGroup` with `Chip` per meal (Material Design, single-selection) |
| Insert action | `Button` |
| Settings (Sheet ID) | `EditText` in a settings `Activity` |

### ChipGroup for Meal Selection

Using `ChipGroup` with `setSingleSelection(true)` over `Spinner` or `RadioGroup` because:
- Better visual affordance for fixed set of 6 options
- Material Design compliant
- Supports horizontal scrolling via `HorizontalScrollView`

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

## Local Food List Caching

**Decision**: `SharedPreferences` with JSON serialization.
**Rationale**: Food list is a simple flat list of objects. No relational queries needed. SharedPreferences with Gson serialization is the simplest approach.
**Alternatives considered**: SQLite/Room (overkill for read-only list), file-based JSON (similar complexity, less Android-idiomatic).
