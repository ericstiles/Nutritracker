# spec-kit-backlog

A [Spec Kit](https://github.com/github/spec-kit) extension for managing a backlog of spec items.

## Overview

This extension adds a lightweight backlog workflow to your spec-driven development process:

- **Add** spec ideas to `specs/backlog/` before they're ready for implementation
- **List** what's waiting in the backlog
- **Promote** a backlog item to `specs/` when it's ready to be worked on

## Installation

```bash
specify extension add --dev /path/to/spec-kit-backlog
```

## Commands

### `/speckit.backlog.add [title]`

Creates a new item in `specs/backlog/`. Generates a structured markdown file with placeholders for overview, problem statement, proposed solution, and acceptance criteria.

```
/speckit.backlog.add user-authentication
/speckit.backlog.add "Payment Flow Redesign"
```

### `/speckit.backlog.list`

Lists all items currently in `specs/backlog/`, sorted by creation date.

```
/speckit.backlog.list
```

### `/speckit.backlog.promote [slug]`

Moves a spec item from `specs/backlog/{slug}.md` to `specs/{slug}.md` and updates its status to `Active`. If no slug is provided, shows available items to choose from.

```
/speckit.backlog.promote user-authentication
/speckit.backlog.promote
```

## Workflow

```
/speckit.backlog.add "My Feature"   →  specs/backlog/my-feature.md  (Status: Backlog)
     ↓  (edit the file, fill in details)
/speckit.backlog.promote my-feature →  specs/my-feature.md          (Status: Active)
     ↓
/speckit.tasks                      →  generate implementation tasks
```

## File Structure

```
specs/
├── backlog/
│   ├── my-feature.md       ← waiting items
│   └── another-idea.md
├── active-spec.md           ← promoted items
└── ...
```
