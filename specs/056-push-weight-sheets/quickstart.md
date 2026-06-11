# Quickstart: Push Daily Weight to Google Sheets

## Integration Scenarios

### Scenario 1 — New weight entry (no existing row for today)

**Setup**: "wt" tab has no row with today's date in column E.

**Steps**:
1. Open the app and navigate to the weight entry screen.
2. Enter a weight value (e.g., 183.5) and save.

**Expected**:
- Weight is saved locally.
- Within a few seconds, a row appears in the "wt" tab: column E = today's date (`yyyy-MM-dd`), column H = `183.5`.
- App shows: "Weight saved to Sheets" (or similar new-entry toast).

---

### Scenario 2 — Overwrite existing weight for today

**Setup**: "wt" tab already has a row where column E = today's date and column H = `180.0`.

**Steps**:
1. Open the app and navigate to the weight entry screen.
2. Enter a new weight value (e.g., 183.5) and save.

**Expected**:
- Weight is saved locally.
- The existing row's column H is updated to `183.5` — no new row is added.
- App shows a distinct message: "Weight updated in Sheets" (indicates overwrite, not new entry).

---

### Scenario 3 — Sync fails (not signed in)

**Setup**: User is not signed in to Google (credential is null).

**Steps**:
1. Save a weight.

**Expected**:
- Weight is saved locally without delay.
- App shows a brief informational message: "Sign in required to sync weight".
- No crash, no data loss.

---

### Scenario 4 — Sync fails (network error)

**Setup**: Device has no network connectivity.

**Steps**:
1. Save a weight.

**Expected**:
- Weight is saved locally.
- App shows: "Weight sync failed: [error message]".
- Local weight record is intact.

---

## Manual Verification Checklist

- [ ] New weight row appears in Sheets "wt" tab with correct date (col E) and weight (col H)
- [ ] Re-saving a weight for the same day overwrites column H — row count does not increase
- [ ] Overwrite shows a distinct toast message (different from the new-entry message)
- [ ] Columns A–D and F–G in the "wt" tab are not modified
- [ ] No crash when signed out
- [ ] No crash when network is unavailable
