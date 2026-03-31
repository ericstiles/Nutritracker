# Feature Specification: speckit.merge Command

**Feature Branch**: `022-speckit-merge`
**Created**: 2026-03-31
**Status**: Draft
**Input**: User description: "speckit.merge command: After implementation is complete on a feature branch, commit any uncommitted changes, rebase the feature branch onto main, then fast-forward merge main to the branch tip and delete the feature branch — leaving main up to date and the branch cleaned up."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Clean Merge After Implementation (Priority: P1)

A developer has finished implementing a feature on its branch. They run `/speckit.merge` and the command automatically commits any remaining uncommitted changes, integrates the feature into main via rebase, advances main to the tip of the rebased branch, and removes the now-merged feature branch — all in a single step.

**Why this priority**: This is the core use case and the entire purpose of the command. Without this, the feature has no value.

**Independent Test**: Run `/speckit.merge` on a feature branch with staged or unstaged changes present, then verify main is at the feature tip and the feature branch no longer exists.

**Acceptance Scenarios**:

1. **Given** a feature branch with uncommitted changes, **When** `/speckit.merge` is invoked, **Then** all changes are committed before the merge sequence begins
2. **Given** a feature branch that is ahead of main, **When** `/speckit.merge` is invoked, **Then** the branch is rebased onto main and main is fast-forward merged to match the rebased tip
3. **Given** a successful merge, **When** `/speckit.merge` completes, **Then** the feature branch is deleted and the working directory is on main
4. **Given** a feature branch already up to date with main, **When** `/speckit.merge` is invoked, **Then** the command still fast-forwards main and deletes the branch cleanly

---

### User Story 2 — Conflict Detection and Safe Abort (Priority: P2)

During the rebase step, conflicts arise that cannot be resolved automatically. The command detects the conflict, aborts the rebase to restore the branch to its pre-merge state, and reports which files are in conflict so the developer can resolve them manually before retrying.

**Why this priority**: Without safe abort, a conflict leaves the repository in a mid-rebase state, which is disruptive and hard to recover from.

**Independent Test**: Introduce a deliberate conflict between main and the feature branch, run `/speckit.merge`, and verify the branch is restored to its original state with a clear conflict report.

**Acceptance Scenarios**:

1. **Given** a rebase conflict, **When** auto-resolution fails, **Then** the rebase is aborted and the branch is returned to its pre-merge state
2. **Given** an aborted merge, **When** the command exits, **Then** a clear message lists the conflicting files and instructs the developer to resolve them before retrying

---

### User Story 3 — Nothing to Commit Guard (Priority: P3)

When `/speckit.merge` is invoked and there are no uncommitted changes, the command skips the commit step silently and proceeds directly to the rebase and merge sequence without prompting the user.

**Why this priority**: Simplifies the happy path — a clean working directory is the most common state at end of implementation and should require no extra steps.

**Independent Test**: Run `/speckit.merge` on a branch with a clean working directory and verify the merge completes without any commit prompt or error.

**Acceptance Scenarios**:

1. **Given** a clean working directory with no uncommitted changes, **When** `/speckit.merge` is invoked, **Then** the commit step is skipped and the merge sequence proceeds immediately

---

### Edge Cases

- What happens when the working directory has no uncommitted changes — commit step is skipped silently
- What happens when main has diverged from the feature branch and a rebase conflict occurs — abort rebase, restore branch, report conflict files
- What happens when the feature branch has already been merged into main — command detects the branch is behind or at main and exits with a clear message
- What happens when the developer is not currently on a feature branch (e.g., on main itself) — command refuses to run and explains why
- What happens when the commit step produces an empty commit (nothing to stage) — skip the commit silently

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The command MUST detect and commit any uncommitted changes on the current feature branch before beginning the merge sequence
- **FR-002**: If there are no uncommitted changes, the command MUST skip the commit step without prompting or erroring
- **FR-003**: The command MUST rebase the feature branch onto main as the integration strategy
- **FR-004**: After a successful rebase, the command MUST fast-forward main to the rebased branch tip
- **FR-005**: After a successful merge, the command MUST delete the feature branch
- **FR-006**: After deletion, the command MUST leave the working directory on the main branch
- **FR-007**: If the rebase produces a conflict, the command MUST abort the rebase and restore the branch to its pre-merge state
- **FR-008**: On conflict abort, the command MUST report the conflicting files and instruct the developer to resolve them before retrying
- **FR-009**: The command MUST refuse to run when not on a feature branch (e.g., when already on main)
- **FR-010**: The command MUST produce a clear success summary showing: what was committed (if anything), that the rebase succeeded, that main was advanced, and that the branch was deleted

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A developer can go from a completed-implementation branch with uncommitted changes to a clean main in a single command invocation with no manual steps
- **SC-002**: 100% of conflict scenarios leave the repository in a clean, pre-merge state with no manual recovery required
- **SC-003**: The command completes the full commit-rebase-merge-delete sequence in under 30 seconds for a typical feature branch
- **SC-004**: Zero cases where main is left in a partial or broken state after a `/speckit.merge` invocation

## Assumptions

- The command runs in a git repository where `main` is the integration branch
- The developer is responsible for resolving any rebase conflicts manually; the command does not attempt conflict resolution
- The commit generated for uncommitted changes uses a conventional commit format consistent with the project's commit style
- Fast-forward merge is always safe after a successful rebase (no additional merge commit is created)
- Remote push is out of scope for this command — it handles local state only
