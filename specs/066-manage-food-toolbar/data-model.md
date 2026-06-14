# Data Model: Green Toolbar with Back Navigation on Manage Food List Screen

**Feature**: 066-manage-food-toolbar
**Date**: 2026-06-13

## No Schema Changes

This feature adds no new SQLite tables, columns, SharedPreferences keys, layout files, string resources, or network calls. It is a two-line wiring change to an existing Activity.

---

## Modified Classes

### `ManageFoodListActivity` — modified

Add action bar up-button support:

```
ManageFoodListActivity
  - In onCreate():
      + getSupportActionBar().setDisplayHomeAsUpEnabled(true)  — enables back arrow
        (called if getSupportActionBar() != null)
  - New override onOptionsItemSelected(MenuItem item):
      + if item.getItemId() == android.R.id.home → finish(); return true
      + else → return super.onOptionsItemSelected(item)
```

Title is already provided by `android:label="Manage Food List"` in `AndroidManifest.xml` — no `setTitle()` call needed.

---

## No New Classes

No new classes, interfaces, test files, or layout files are added by this feature.

---

## Affected Call Sites

| File | Change |
|------|--------|
| `ManageFoodListActivity.java` | Add `setDisplayHomeAsUpEnabled(true)` in `onCreate()` + add `onOptionsItemSelected()` override |
