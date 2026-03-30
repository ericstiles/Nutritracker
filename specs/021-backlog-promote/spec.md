# Feature Specification: Backlog Promote

**Feature Branch**: `021-backlog-promote`
**Created**: 2026-03-30
**Status**: Draft
**Input**: User description: "Add a global speckit.promote skill and fix create-new-feature.sh to scan _backlog/ when auto-numbering. The promote skill reads a backlog spec from specs/_backlog/ and kicks off the full speckit pipeline pre-seeded with that content, creating a proper feature branch. The numbering fix ensures _backlog/ items are counted so branch numbers do not collide with existing backlog entries."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Promote a Backlog Item to a Full Spec (Priority: P1)

A developer has a backlog item they are ready to work on. Rather than copy-pasting its content manually into a new speckit command, they run `/speckit.promote` with the backlog item identifier. The tool reads the existing backlog spec, creates a proper feature branch with the next available number, and then feeds the backlog content to the speckit specify process — which expands the informal backlog description into a full, pipeline-ready spec using the standard spec template. The result is identical to having run `/speckit.specify` with the backlog text as the input prompt.

**Why this priority**: This is the core workflow being introduced. Without it, developers must manually bridge the gap between the backlog and the speckit pipeline, which is error-prone and repetitive.

**Independent Test**: Run `/speckit.promote 021-meal-add-food-flow` and verify a new feature branch is created with a spec pre-populated from the backlog item's content.

**Acceptance Scenarios**:

1. **Given** a backlog item exists at `specs/_backlog/021-meal-add-food-flow/spec.md`, **When** the user runs `/speckit.promote 021-meal-add-food-flow`, **Then** a new numbered feature branch is created and the backlog content is expanded into a full spec (equivalent to running `/speckit.specify` with the backlog text as input).
2. **Given** a promote command is run, **When** the feature branch is created, **Then** the branch number does not collide with any existing backlog entry or feature branch number.
3. **Given** a backlog item identifier that does not exist, **When** the user runs `/speckit.promote`, **Then** a clear error message is shown listing available backlog items.

---

### User Story 2 - Collision-Free Numbering (Priority: P2)

When the speckit tooling auto-assigns the next branch number, it accounts for all numbers already used — including those in the backlog directory — so no two specs or branches share the same number.

**Why this priority**: Number collisions cause confusion and broken references. The current script ignores the backlog directory entirely, making collisions inevitable as the backlog grows. Fixing numbering is independently useful even before the promote skill exists.

**Independent Test**: With backlog items numbered up to 023, run `create-new-feature.sh` and verify the assigned number is 024 or higher.

**Acceptance Scenarios**:

1. **Given** the highest number in `specs/_backlog/` is 023, **When** a new feature branch is created, **Then** the assigned number is at least 024.
2. **Given** backlog and active spec numbers overlap (e.g., both have a 020), **When** a new branch is created, **Then** the assigned number is one above the highest number found across all sources.

---

### Edge Cases

- What if a backlog item has no number prefix? The promote skill should still accept it and assign the next available number.
- What if two backlog items share the same number? The numbering fix should use the highest found and warn the user about the duplicate.
- What if the user runs promote on an item that has already been promoted? The tool should detect that a branch for that item already exists and warn the user rather than creating a duplicate.
- What if the backlog directory does not exist? The numbering fix should degrade gracefully — treat it as zero items and continue.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The feature numbering tool MUST scan the backlog directory in addition to active spec directories and git branches when determining the next available number.
- **FR-002**: The promote tool MUST accept a backlog item identifier (directory name or number prefix) as input.
- **FR-003**: The promote tool MUST read the content of the identified backlog spec and feed it into the speckit specify process, which expands the informal backlog description into a complete spec using the standard template — producing the same output as running `/speckit.specify` with the backlog text as the input.
- **FR-004**: The promote tool MUST create a new feature branch with a number that does not collide with any existing backlog entry, active spec, or git branch.
- **FR-005**: The promote tool MUST be available globally across all projects that use the speckit convention (a `.specify/` directory present).
- **FR-006**: The promote tool MUST display a clear error and list available backlog items when the specified item cannot be found.
- **FR-007**: The promote tool MUST warn the user if the backlog item appears to have already been promoted (a matching branch already exists).

### Assumptions

- The backlog directory follows the convention `specs/_backlog/<NNN>-<name>/spec.md`.
- The promote tool is a Claude Code skill installed globally in `~/.claude/`.
- The promote skill delegates branch creation and spec population to the existing `create-new-feature.sh` script.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Promoting a backlog item to a full feature spec requires no more than one command and zero manual copy-paste steps.
- **SC-002**: After the fix, zero branch number collisions occur between backlog items and newly created feature branches in any speckit project.
- **SC-003**: The promote command completes and opens the pipeline in under 10 seconds for any backlog item.
- **SC-004**: 100% of backlog directory numbers are considered when auto-assigning the next feature number.
