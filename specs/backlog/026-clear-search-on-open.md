# Feature Specification: Clear Search Field on Page Open

> **Status:** Backlog
> **Created:** 2026-04-15
> **Priority:** medium

# Feature Specification: Clear Search Field on Page Open

**Feature Branch**: `018-clear-search-on-open`
**Created**: 2026-03-25
**Status**: Backlog
**Input**: User description: "When coming to the search page clear out the search entry text field."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Search field is empty when the search page opens (Priority: P1)

Each time the user navigates to the search page, the search text field is cleared so they start with a blank input rather than seeing a leftover query from a previous session.

**Why this priority**: Stale search text causes confusion — the user sees results from a prior query before they've typed anything. Clearing on open ensures a predictable, fresh starting state every time.

**Independent Test**: Perform a search, navigate away, return to the search page, and verify the search field is empty and no prior results are shown.

**Acceptance Scenarios**:

1. **Given** the user previously searched for "chicken" and navigated away, **When** the user opens the search page again, **Then** the search field is empty.
2. **Given** the search page opens, **When** the page is visible, **Then** no search results from a prior query are displayed.
3. **Given** the search page opens with a cleared field, **When** the user types a new query, **Then** results appear as normal.

---

## Implementation Notes

- In the search Activity or Fragment, clear the search `EditText` in `onResume()` (or `onStart()`) so it resets on every visit, not just the first.
- Also clear any displayed results list at the same point to avoid showing stale data.
