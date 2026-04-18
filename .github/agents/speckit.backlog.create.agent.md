---
description: Create a new item in the spec backlog
---


<!-- Extension: backlog -->
<!-- Config: .specify/extensions/backlog/ -->
# Backlog: Add Item

Create a new spec item in the project backlog. Backlog items are stored in `specs/backlog/` and represent future spec work that is not yet ready to be implemented.

## User Input

$ARGUMENTS

## Steps

### Step 1: Get the Title

Use `$ARGUMENTS` as the title if provided.

If `$ARGUMENTS` is empty, ask the user:

> What is the title for this backlog item? (e.g. "User Authentication", "Payment Flow Redesign")

### Step 2: Ask for a Description

Once you have the title, ask the user:

> Briefly describe this backlog item. What problem does it solve or what feature does it add?

Wait for the user's response before continuing. Use it to populate the **Overview** and **Problem Statement** sections of the file.

### Step 2b: Ask for Priority

Ask the user:

> What priority is this item? (high / medium / low) [default: medium]

If the user provides no answer or presses enter without input, use `medium`.

### Step 3: Slugify the Title

Convert the title to a filename slug:
- Lowercase all characters
- Replace spaces and underscores with hyphens
- Remove any characters that are not alphanumeric or hyphens
- Trim leading/trailing hyphens

Example: "User Authentication Flow" → `user-authentication-flow`

### Step 4: Ensure the Backlog Directory Exists

```bash
mkdir -p specs/backlog
```

### Step 5: Check for Conflicts

```bash
ls specs/backlog/
```

If a file named `{slug}.md` already exists in `specs/backlog/`, inform the user and stop:

> A backlog item named `{slug}` already exists at `specs/backlog/{slug}.md`. Choose a different name or edit the existing file.

### Step 6: Create the Backlog Item File

Create the file `specs/backlog/{slug}.md` using the title and description the user provided:

```markdown
# {Title}

> **Status:** Backlog
> **Created:** {today's date in YYYY-MM-DD}
> **Priority:** {priority from user}

## Overview

{description from user}

## Problem Statement

{problem statement derived from the user's description}

## Proposed Solution

<!-- High-level description of the solution or feature. -->

## Acceptance Criteria

- [ ] Criterion 1
- [ ] Criterion 2
- [ ] Criterion 3

## Notes

<!-- Any open questions, dependencies, or considerations. -->
```

### Step 7: Confirm

Report success to the user:

> ✅ Backlog item created: `specs/backlog/{slug}.md`
>
> Edit the file to fill in the remaining details. When ready to promote it to the spec folder, run:
> `/speckit.backlog.promote {slug}`