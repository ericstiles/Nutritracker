# Research: Compact Layout Padding Reduction

**Feature**: 028-meal-context-add-food | **Date**: 2026-04-18

## Decision 1: Edit XML attributes directly vs. extract dimension resources

**Decision**: Edit hardcoded dp/sp values directly in each layout file.

**Rationale**: The existing codebase uses hardcoded dp values throughout all layout files (no `@dimen/` resources). Introducing dimension resources now would be a larger refactor than the feature warrants, and mixing styles (some hardcoded, some via `@dimen/`) would be worse than staying consistent. The simpler approach wins (YAGNI).

**Alternatives considered**:
- Extract all targets to `res/values/dimens.xml` → Rejected: scope creep, inconsistent with existing style.
- Partial extraction (only the targets) → Rejected: creates inconsistency; future readers wouldn't know which values are "intentional" dimension resources vs. legacy hardcoded.

---

## Decision 2: Handling the 16dp → dual target ambiguity

**Decision**: Distinguish by visual role, not by value: inner padding on leaf containers (list items, cards) → 8dp; vertical margin between sibling section groups → 6dp.

**Rationale**: The spec defines two distinct targets for 16dp, differentiated by purpose. In Android XML, `android:padding` on a container whose children are content = card/item padding. `android:layout_marginTop/Bottom` between sibling ViewGroups in a vertical stack = section-group spacing.

**Affected files by role**:
- Card/item padding (→ 8dp): `item_food.xml`, `item_entry.xml`, `activity_meal_detail.xml` (card block), `activity_dashboard.xml` (nutrition card)
- Section-group spacing (→ 6dp): `activity_cleanup_confirm.xml` margins, `activity_settings.xml` margins, `activity_scan_label.xml` margins, `activity_add_food_to_list.xml` margin, `activity_sign_in.xml` margins

---

## Decision 3: apply 18sp → 15sp to title bar text

**Decision**: Yes — reduce `include_title_bar.xml` title text from 18sp to 15sp (per clarification Q1 on 2026-04-18).

**Rationale**: User explicitly confirmed all 18sp text is in scope, including headers and title bars.

**Risk note**: The title bar text is displayed prominently on every screen that includes `include_title_bar.xml`. At 15sp it will be noticeably smaller. This is acceptable per user decision.

---

## Decision 4: Button target — add explicit height vs. rely on minHeight

**Decision**: Set `android:layout_height="32dp"` and `android:paddingTop="4dp"` + `android:paddingBottom="4dp"` on action buttons, overriding Material defaults.

**Rationale**: Material button default minHeight is 36dp. To guarantee 32dp height, an explicit `layout_height` is required. The 4dp vertical padding is paired with this to keep text vertically centered. Where a button already has explicit padding attributes, those are overridden; where it uses style defaults, explicit values are added.

**Alternatives considered**:
- Custom button style in `res/values/styles.xml` → Useful for many buttons but adds a style artifact for a targeted pass. Deferred.

---

## Scope Summary

| Value | Count of occurrences | Action |
|---|---|---|
| `18sp` text | 6 files | → 15sp |
| `24dp` root padding | 1 file | → 8dp |
| `16dp` root/card padding | ~5 occurrences | → 8dp |
| `16dp` section margins | ~8 occurrences | → 6dp |
| `12dp` nutrition row margin | 1–2 occurrences | → 4dp |
| Button height/padding | TBD per file | → 32dp/4dp |
