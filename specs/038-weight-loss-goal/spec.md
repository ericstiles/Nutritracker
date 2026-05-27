# Feature Specification: Weekly Weight Loss Goal

**Feature Branch**: `038-weight-loss-goal`
**Created**: 2026-05-26
**Status**: Draft
**Input**: User description: "Add a weekly weight loss goal selector to the Body Stats section in Settings."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Select Weight Loss Goal in Settings (Priority: P1)

A user who has already entered their body stats wants to indicate whether they are trying to maintain their current weight or lose weight at a specific weekly rate. They open Settings, find a new "Weight Goal" option below Activity Level, and pick from five increments. Their selection is remembered across app restarts.

**Why this priority**: Without this selector there is no way to express a deficit intent. All other behavior (dashboard display) depends on this value existing.

**Independent Test**: Open Settings → scroll to Body Stats → tap the Weight Goal spinner → choose "Lose 1 lb/wk" → tap Save → force-close the app → reopen Settings → confirm "Lose 1 lb/wk" is still selected.

**Acceptance Scenarios**:

1. **Given** the user opens Settings, **When** they scroll to the Body Stats section, **Then** a "Weight Goal" spinner is visible below the Activity Level spinner.
2. **Given** the Weight Goal spinner is open, **When** the user inspects the options, **Then** exactly five options are shown: Maintain Weight, Lose 0.5 lb/wk, Lose 1 lb/wk, Lose 1.5 lb/wk, Lose 2 lb/wk.
3. **Given** no goal has ever been saved, **When** the user opens Settings, **Then** the spinner defaults to "Maintain Weight".
4. **Given** the user selects "Lose 1 lb/wk" and taps Save, **When** they force-close and reopen the app, **Then** Settings shows "Lose 1 lb/wk" pre-selected.
5. **Given** the user changes from "Lose 1 lb/wk" back to "Maintain Weight" and saves, **When** they return to Settings, **Then** "Maintain Weight" is displayed.

---

### User Story 2 — Dashboard Reflects Adjusted Calorie Target (Priority: P2)

A user with body stats entered and a weight loss goal selected opens the Dashboard and sees a daily calorie target that already accounts for their deficit. The displayed number is TDEE minus the daily deficit corresponding to their weekly goal. If body stats are absent or incomplete, the target row remains hidden.

**Why this priority**: The dashboard display is the primary output of this feature — without US1 the selector does not exist, so US1 must come first.

**Independent Test**: Enter body stats (e.g., Male/35/185lbs/5ft11in/Moderately Active → TDEE ~2,784), select "Lose 1 lb/wk" (−500 kcal/day), save → open Dashboard → confirm target reads "2,284 kcal target".

**Acceptance Scenarios**:

1. **Given** body stats are complete and goal is "Maintain Weight", **When** the Dashboard loads, **Then** the target shown equals the raw TDEE (no reduction).
2. **Given** body stats are complete and goal is "Lose 0.5 lb/wk", **When** the Dashboard loads, **Then** the target equals TDEE minus 250 kcal.
3. **Given** body stats are complete and goal is "Lose 1 lb/wk", **When** the Dashboard loads, **Then** the target equals TDEE minus 500 kcal.
4. **Given** body stats are complete and goal is "Lose 1.5 lb/wk", **When** the Dashboard loads, **Then** the target equals TDEE minus 750 kcal.
5. **Given** body stats are complete and goal is "Lose 2 lb/wk", **When** the Dashboard loads, **Then** the target equals TDEE minus 1,000 kcal.
6. **Given** body stats are incomplete (any field absent), **When** the Dashboard loads, **Then** the target row is hidden regardless of the goal setting.
7. **Given** a goal is set and daily view is active, **When** the user switches to the weekly view, **Then** the target row is hidden (weekly view never shows a daily target).

---

### Edge Cases

- What happens when a user has a weight loss goal set but then clears their body stats? → Target row is hidden (TDEE = 0 guards this already).
- What if the computed net target is zero or negative (e.g., very low TDEE with a 2 lb/wk deficit)? → Display the exact math with no floor; users are responsible for consulting a healthcare provider.
- What if the user changes their weight loss goal but does not tap Save? → Change is discarded; previously saved goal remains active.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Settings MUST display a "Weight Goal" selector in the Body Stats section, positioned directly below the Activity Level selector.
- **FR-002**: The Weight Goal selector MUST offer exactly five options: Maintain Weight (0 kcal/day deficit), Lose 0.5 lb/wk (−250 kcal/day), Lose 1 lb/wk (−500 kcal/day), Lose 1.5 lb/wk (−750 kcal/day), Lose 2 lb/wk (−1,000 kcal/day).
- **FR-003**: When no weight goal has been previously saved, the selector MUST default to "Maintain Weight".
- **FR-004**: Tapping Save MUST persist the selected weight goal so it survives app restarts and is restored when Settings is reopened.
- **FR-005**: The Dashboard daily target MUST display the value of TDEE minus the daily deficit derived from the saved weight goal.
- **FR-006**: The Dashboard daily target row MUST remain hidden when body stats are incomplete.
- **FR-007**: The Dashboard daily target row MUST be hidden in the weekly view.
- **FR-008**: Changing the weight goal in Settings and saving MUST be reflected the next time the Dashboard loads.
- **FR-009**: No minimum calorie floor is enforced; the displayed value is the exact mathematical result.

### Key Entities

- **WeightGoal**: A user preference representing the desired weekly fat-loss rate. Five possible values with associated daily deficits: Maintain (0 kcal), Lose 0.5 lb/wk (250 kcal), Lose 1 lb/wk (500 kcal), Lose 1.5 lb/wk (750 kcal), Lose 2 lb/wk (1,000 kcal).
- **DailyCalorieTarget**: Derived display value on the Dashboard. Equals TDEE minus the daily deficit. Only shown when body stats are complete.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can open Settings, select a weight loss goal, save, and confirm the selection persists — all within 30 seconds.
- **SC-002**: After saving "Lose 1 lb/wk" with a known TDEE of 2,784 kcal, the Dashboard displays exactly "2,284 kcal target".
- **SC-003**: All five goal options produce the correct adjusted target on the Dashboard (verified per acceptance scenarios US2-1 through US2-5).
- **SC-004**: The target row is never visible when body stats are absent or when the weekly view is active (zero false-positive displays).
- **SC-005**: Existing users who have not selected a weight loss goal see no change in Dashboard behavior (Maintain Weight is the default).

## Assumptions

- Daily deficit increments are based on the widely accepted 3,500 kcal ≈ 1 lb of body fat equivalence.
- No minimum calorie floor is applied (user's explicit choice confirmed during spec review).
- The weight goal persists in the same settings store used by body stats.
- "Maintain Weight" is the correct default (confirmed during spec review).
- The Dashboard label format ("X kcal target") is unchanged; only the numeric value changes.
- No new third-party dependencies are introduced.
