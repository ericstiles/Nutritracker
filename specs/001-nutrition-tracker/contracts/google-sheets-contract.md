# Google Sheets API Contract: Nutrition Tracker

## Overview

The app interacts with one Google Spreadsheet via the Sheets API v4.
The app performs 8 operations: authenticate, read food list, ensure daily tab exists, insert entry, add food to list, read entries, update entry, delete entry.
Additionally, the app uses ML Kit Text Recognition (on-device) for OCR — this does not involve Google Sheets.

## Operations

### 1. Read Food List

**When**: App launch (network available)
**API**: `spreadsheets.values.get`
**Target**: Tab named "List", all rows
**Reads**: Food Name, Serving Size, Serving Unit, Calories, Fat Calories, Protein (g), Fiber (g), Carbs (g)
**Result**: Cached locally via SharedPreferences + Gson

### 2. List Tabs

**When**: Before inserting an entry
**API**: `spreadsheets.get` (metadata only)
**Purpose**: Check if today's tab (e.g., `3/12`) already exists

### 3. Duplicate Base Tab and Reposition

**When**: Today's tab does not exist
**API**: `spreadsheets.batchUpdate` with `DuplicateSheetRequest` followed by `UpdateSheetPropertiesRequest`
**Source**: Tab named "Base" (identified by sheet name, resolved to numeric sheetId)
**New name**: `{month}/{day}` format (e.g., `3/12`)
**Reposition**: After duplication, move the new tab to the position immediately after the "Base" tab (baseIndex + 1) using `UpdateSheetPropertiesRequest` with `index` field
**Error**: If "Base" tab is missing, show user error

### 4. Insert Food Entry

**When**: User taps Insert button
**API**: `spreadsheets.values.update` or `spreadsheets.values.append`
**Target**: Today's daily tab, within the selected meal category section
**Writes**: Food name (column B) and actual serving count (column C)
**Row selection**: Find the meal category header row, insert in next available row within that section
**Section full**: If no empty rows remain before the next meal header, use `InsertDimensionRequest` to add a blank row, then `CopyPasteRequest` (PASTE_FORMULA) to copy formulas from the row above (columns D-P) into the new row

### 5. Add Food to List

**When**: User taps Save on Add Food to List screen
**API**: `spreadsheets.values.append`
**Target**: Tab named "List", append after last row
**Writes**: 16 columns (A-P): Food Name, Category, Serving, Measurement, Calories, Fat Calories (Total Fat × 9), Protein, Total Fat, Sat Fat, Net Carbs, Carbohydrates, Fiber, Sugar, Cholesterol, Sodium, Potassium
**Value input option**: `USER_ENTERED` (allows Sheets to interpret numbers correctly)
**Post-save**: Refresh local food list cache via `SheetsFoodRepository.refreshFoodList()`

### 6. Read Entries from Daily Tab

**When**: User taps "Edit Entries" button on dashboard
**API**: `spreadsheets.values.get`
**Target**: Daily tab for selected date (e.g., `3/17`), full range
**Reads**: All rows, scanning for meal category headers and extracting entries where column B is non-empty
**Result**: List of `SheetEntry` objects grouped by `MealCategory`, each with `rowIndex` for subsequent edits/deletes

### 7. Update Entry (Serving Count or Move Between Meals)

**When**: User saves an edited entry

**Serving count only (same meal)**:
**API**: `spreadsheets.values.update`
**Target**: Column C of the entry's row (e.g., `3/17!C15`)
**Writes**: New serving count value
**Value input option**: `USER_ENTERED`

**Meal category change**:
**API**: `spreadsheets.values.update` (clear old) + `spreadsheets.values.update` (write new)
**Step 1**: Clear columns B and C in the old row (e.g., `3/17!B15:C15`) with empty strings
**Step 2**: Find next empty row in target meal section, write food name (B) and serving count (C)
**Section full**: If target section is full, insert new row first (same as Operation 4 section-full logic)

### 8. Delete Entry

**When**: User swipes left on an entry
**API**: `spreadsheets.values.update`
**Target**: Columns B and C of the entry's row (e.g., `3/17!B15:C15`)
**Writes**: Empty strings (clears food name and serving count)
**Effect**: Row stays intact; sheet formulas in columns D-P zero out automatically

## Authentication

**Method**: Google Sign-In (OAuth2)
**Scope**: `https://www.googleapis.com/auth/spreadsheets`
**Credential**: `GoogleAccountCredential.usingOAuth2()` passed to Sheets service builder
**Persistence**: Google Sign-In persists across sessions automatically

## Error Handling

| Scenario | Behavior |
|----------|----------|
| No network | Show error, retain entry data for manual retry |
| Auth token expired | Prompt re-authentication, preserve entry data |
| "Base" tab missing | Show error: "A tab named 'base' is required" |
| Sheet structure unexpected | Show error identifying the issue |
| Duplicate insert (double-tap) | Disable Insert/Save button until operation completes |
| Duplicate food name in List | Warn user, allow save on confirmation |
