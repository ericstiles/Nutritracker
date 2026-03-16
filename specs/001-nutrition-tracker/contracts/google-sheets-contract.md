# Google Sheets API Contract: Nutrition Tracker

## Overview

The app interacts with one Google Spreadsheet via the Sheets API v4.
The app performs 5 operations: authenticate, read food list, ensure daily tab exists, insert entry, add food to list.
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
